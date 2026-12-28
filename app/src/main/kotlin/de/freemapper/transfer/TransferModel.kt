// SPDX-License-Identifier: AGPL-3.0-or-later
package de.freemapper.transfer

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.edit
import androidx.core.net.toUri
import androidx.lifecycle.MutableLiveData
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

/** What the app is busy with. */
enum class Work { CONNECT, FETCH, SEND }

/** What the last work came to. */
sealed interface Outcome {
    data class Fetched(
        val folder: String,
    ) : Outcome

    data class Sent(
        val waiting: Boolean,
        val lines: List<String>,
    ) : Outcome

    data object NothingToSend : Outcome

    data object WrongFolder : Outcome

    data class Failed(
        val problem: Problem,
        val detail: String?,
    ) : Outcome
}

/** Everything the screen shows. */
data class Screen(
    val granted: Boolean = false,
    /** The project on the desktop, once connected. */
    val shared: Info? = null,
    val work: Work? = null,
    /** Of 100; null while there is nothing to count. */
    val percent: Int? = null,
    val outcome: Outcome? = null,
    /** The projects on the tablet; a null status is not known yet. */
    val projects: List<Pair<Project, Status?>> = emptyList(),
    val newerRelease: String? = null,
) {
    /** All that is to be sent is on its way; only the answer is missing. */
    val uploaded get() = work == Work.SEND && percent == 100
}

/**
 * Runs transfers one after the other, away from the screen. There is one for the whole app: a transfer goes on when the
 * person leaves the screen, and two lists of projects would overwrite each other.
 */
class TransferModel private constructor(
    private val app: Context,
) {
    val screen = MutableLiveData(Screen())
    private val settings = app.getSharedPreferences("settings", 0)
    private val projects = Projects(app.filesDir.resolve("projects.json"))
    private val worker = Executors.newSingleThreadExecutor()

    /** Whether a transfer runs or waits for its turn; a second tap must not start another. */
    private val busy = AtomicBoolean()

    /** The desktop the running work talks to. */
    @Volatile private var talking: Desktop? = null

    @Volatile private var cancelled = false

    /** Whether a look is waiting for its turn; a second one would see the same. */
    private val looks = AtomicBoolean()

    private var state = Screen()

    /** Both the screen and the worker change it, so one after the other. */
    @Synchronized private fun change(to: Screen.() -> Screen) {
        state = state.to()
        screen.postValue(state)
    }

    var asksForReleases: Boolean
        get() = settings.getBoolean("releases", true)
        set(value) = settings.edit { putBoolean("releases", value) }

    init {
        if (projects.lost) change { copy(outcome = Outcome.Failed(Problem.LIST_LOST, null)) }
        worker.execute { transfer()?.let { attempt { it.clean() } } }
        look()
    }

    /** Takes the folder the person picked. */
    fun grant(tree: Uri) = worker.execute {
        if (tree.lastPathSegment?.substringAfterLast(':')?.substringAfterLast('/') != FOLDER) {
            change { copy(outcome = Outcome.WrongFolder) }
            return@execute
        }
        val rights = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        app.contentResolver.takePersistableUriPermission(tree, rights)
        settings.edit { putString("folder", tree.toString()) }
        change { copy(outcome = null) }
        refresh()
    }

    /** Connects to [address]; without a token it needs the [code]. */
    fun connect(
        address: ShareAddress,
        code: String? = null,
    ) = run(Work.CONNECT) {
        val first = Desktop(address)
        val desktop = if (address.token == null) first.exchange(code.orEmpty()) else first
        val info = desktop.info()
        remembered = desktop.address
        change { copy(shared = info) }
    }

    fun disconnect() = worker.execute { change { copy(shared = null, outcome = null) } }

    fun fetch() = run(Work.FETCH) {
        val desktop = desktop()
        val project = reached().fetch(desktop, desktop.info(), ::count)
        change { copy(shared = null, outcome = Outcome.Fetched(project.folder)) }
    }

    fun send(folder: String) = run(Work.SEND) {
        val project = projects.all.first { it.folder == folder }
        val answer = reached().send(desktop(), project, ::count)
        val outcome = answer?.let { Outcome.Sent(it.waiting, it.lines) } ?: Outcome.NothingToSend
        change { copy(shared = null, outcome = outcome) }
    }

    fun delete(folder: String) = worker.execute {
        projects.all.firstOrNull { it.folder == folder }?.let { attempt { transfer()?.delete(it) } }
        refresh()
    }

    fun cancel() {
        // Once all of it is with the desktop, it is too late to say that nothing happened.
        if (state.uploaded) return
        cancelled = true
        // A write that hangs does not look at the flag. Closing talks to the network, so not on this thread.
        talking?.let { Thread(it::stop).start() }
    }

    /** Looks what is unsent, for instance after the person came back from Mapper. */
    fun look() {
        if (looks.compareAndSet(false, true)) {
            worker.execute {
                looks.set(false)
                refresh()
            }
        }
    }

    /** The desktop of the last connection. Its token is valid until the share ends. */
    private var remembered: ShareAddress?
        get() = settings.getString("desktop", null)?.let(ShareAddress::parse)
        set(value) = settings.edit { putString("desktop", value?.run { "http://$host:$port/$token/" }) }

    private fun desktop() = Desktop(remembered ?: throw TransferException(Problem.EXPIRED)).also { talking = it }

    private fun reached() = transfer() ?: throw TransferException(Problem.NOT_GRANTED)

    private fun transfer(): Transfer? {
        val tree = settings.getString("folder", null)?.toUri() ?: return null
        val held = app.contentResolver.persistedUriPermissions.any { it.uri == tree && it.isWritePermission }
        if (!held) return null
        return Transfer(GrantedFolder(app.contentResolver, tree), projects, app.cacheDir.resolve("return.zip"))
    }

    private fun run(
        work: Work,
        steps: () -> Unit,
    ) {
        if (!busy.compareAndSet(false, true)) return
        cancelled = false
        change { copy(work = work, percent = null, outcome = null) }
        worker.execute {
            attempt(steps)
            talking = null
            // First what is unsent now: the old answer would still offer to send what was just sent.
            refresh()
            busy.set(false)
            change { copy(work = null, percent = null) }
        }
    }

    private fun attempt(steps: () -> Unit) = try {
        steps()
    } catch (e: TransferException) {
        // The address is of no use any more; the next step is to scan again.
        val problem = if (cancelled && !state.uploaded) Problem.CANCELLED else e.problem
        val lost = problem == Problem.EXPIRED || problem == Problem.NO_ANSWER
        change { copy(shared = shared.takeUnless { lost }, outcome = Outcome.Failed(problem, e.detail)) }
    }

    private fun count(
        done: Long,
        total: Long,
    ) {
        val percent = if (total > 0) (done * 100 / total).toInt() else 100
        val tooLate = state.work == Work.SEND && percent == 100
        if (cancelled && !tooLate) throw TransferException(Problem.CANCELLED)
        if (percent != state.percent) change { copy(percent = percent) }
    }

    private fun refresh() {
        val transfer = transfer()
        // "All of it is on the computer" may have become wrong; until that is known again nothing claims it.
        val known =
            state.projects.associate { (project, status) ->
                project.folder to
                    status?.takeUnless { it.deletable }
            }
        change { copy(projects = this@TransferModel.projects.all.map { it to known[it.folder] }) }
        val reached =
            try {
                transfer?.reach()
                transfer != null
            } catch (_: TransferException) {
                val first = state.outcome == null
                if (first) change { copy(outcome = Outcome.Failed(Problem.NOT_GRANTED, null)) }
                false
            }
        change {
            // The folder is there again: the sentence that it is missing goes.
            val solved = reached && !granted && (outcome as? Outcome.Failed)?.problem == Problem.NOT_GRANTED
            copy(granted = reached, outcome = outcome.takeUnless { solved })
        }
        if (!reached) return
        val all =
            projects.all.map {
                it to
                    try {
                        transfer?.status(it)
                    } catch (e: TransferException) {
                        Status(unreadable = listOf(e.detail ?: it.folder))
                    }
            }
        change { copy(projects = all) }
    }

    /** Asks GitHub for a newer release unless it did so today. */
    fun askForRelease() {
        val day = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis())
        val own =
            app.packageManager
                .getPackageInfo(app.packageName, 0)
                .versionName
                .orEmpty()
        // A thread of its own: without a network the answer takes its time.
        Thread {
            if (asksForReleases && settings.getLong("asked", 0) != day) {
                val newest = Releases.newest() ?: return@Thread
                settings.edit { putLong("asked", day).putString("newest", newest) }
            }
            val newest = settings.getString("newest", null) ?: return@Thread
            if (Releases.isNewer(newest, own)) change { copy(newerRelease = newest) }
        }.start()
    }

    companion object {
        /** Where OOM looks for maps. */
        const val FOLDER = "OOMapper"

        // It holds the application, which lives as long as the process.
        @SuppressLint("StaticFieldLeak")
        private var only: TransferModel? = null

        /** The one of this app. Only for the main thread. */
        fun of(context: Context) = only ?: TransferModel(context.applicationContext).also { only = it }
    }
}
