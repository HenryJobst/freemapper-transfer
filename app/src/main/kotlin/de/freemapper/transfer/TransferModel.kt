// SPDX-License-Identifier: AGPL-3.0-or-later
package de.freemapper.transfer

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.core.content.edit
import androidx.core.net.toUri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.ThreadPoolExecutor
import java.util.concurrent.TimeUnit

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
)

/** Runs transfers one after the other, away from the screen, and outlives a turn of the tablet. */
class TransferModel(
    private val app: Application,
) : AndroidViewModel(app) {
    val screen = MutableLiveData(Screen())
    private val settings = app.getSharedPreferences("settings", 0)
    private val projects = Projects(app.filesDir.resolve("projects.json"))
    private val worker =
        ThreadPoolExecutor(
            1,
            1,
            0,
            TimeUnit.SECONDS,
            LinkedBlockingQueue(),
            // What comes after the end of the screen is of no use to anyone.
            ThreadPoolExecutor.DiscardPolicy(),
        )

    @Volatile private var cancelled = false

    /** Only the worker changes it. */
    private var state = Screen()
        set(value) {
            field = value
            screen.postValue(value)
        }

    var asksForReleases: Boolean
        get() = settings.getBoolean("releases", true)
        set(value) = settings.edit { putBoolean("releases", value) }

    init {
        worker.execute { transfer()?.let { attempt { it.clean() } } }
        look()
        askForRelease()
    }

    /** Takes the folder the person picked. */
    fun grant(tree: Uri) = worker.execute {
        if (tree.lastPathSegment?.substringAfterLast(':')?.substringAfterLast('/') != FOLDER) {
            state = state.copy(outcome = Outcome.WrongFolder)
            return@execute
        }
        val rights = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        app.contentResolver.takePersistableUriPermission(tree, rights)
        settings.edit { putString("folder", tree.toString()) }
        state = state.copy(outcome = null)
        refresh()
    }

    /** Connects to [address]; without a token it needs the [code]. */
    fun connect(
        address: ShareAddress,
        code: String? = null,
    ) = run(Work.CONNECT) {
        val desktop = Desktop(address).let { if (address.token == null) it.exchange(code.orEmpty()) else it }
        val info = desktop.info()
        remembered = desktop.address
        state = state.copy(shared = info)
    }

    fun disconnect() = worker.execute { state = state.copy(shared = null, outcome = null) }

    fun fetch() = run(Work.FETCH) {
        val desktop = desktop()
        val project = transfer()!!.fetch(desktop, desktop.info(), ::count)
        state = state.copy(shared = null, outcome = Outcome.Fetched(project.folder))
    }

    fun send(folder: String) = run(Work.SEND) {
        val project = projects.all.first { it.folder == folder }
        val answer = transfer()!!.send(desktop(), project, ::count)
        val outcome = answer?.let { Outcome.Sent(it.waiting, it.lines) } ?: Outcome.NothingToSend
        state = state.copy(shared = null, outcome = outcome)
    }

    fun delete(folder: String) = worker.execute {
        projects.all.firstOrNull { it.folder == folder }?.let { attempt { transfer()?.delete(it) } }
        refresh()
    }

    fun cancel() {
        cancelled = true
    }

    /** Looks what is unsent, for instance after the person came back from Mapper. */
    fun look() = worker.execute(::refresh)

    override fun onCleared() {
        cancelled = true
        worker.shutdown()
    }

    /** The desktop of the last connection. Its token is valid until the share ends. */
    private var remembered: ShareAddress?
        get() = settings.getString("desktop", null)?.let(ShareAddress::parse)
        set(value) = settings.edit { putString("desktop", value?.run { "http://$host:$port/$token/" }) }

    private fun desktop() = Desktop(remembered ?: throw TransferException(Problem.EXPIRED))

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
        cancelled = false
        worker.execute {
            state = state.copy(work = work, percent = null, outcome = null)
            attempt(steps)
            state = state.copy(work = null, percent = null)
            refresh()
        }
    }

    private fun attempt(steps: () -> Unit) = try {
        steps()
    } catch (e: TransferException) {
        // The address is of no use any more; the next step is to scan again.
        val lost = e.problem == Problem.EXPIRED || e.problem == Problem.NO_ANSWER
        state = state.copy(shared = state.shared.takeUnless { lost }, outcome = Outcome.Failed(e.problem, e.detail))
    }

    private fun count(
        done: Long,
        total: Long,
    ) {
        if (cancelled) throw TransferException(Problem.CANCELLED)
        val percent = if (total > 0) (done * 100 / total).toInt() else 100
        if (percent != state.percent) state = state.copy(percent = percent)
    }

    private fun refresh() {
        val transfer = transfer()
        val known = state.projects.associate { (project, status) -> project.folder to status }
        state = state.copy(granted = transfer != null, projects = projects.all.map { it to known[it.folder] })
        if (transfer != null) attempt { state = state.copy(projects = projects.all.map { it to transfer.status(it) }) }
    }

    private fun askForRelease() {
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
            if (Releases.isNewer(newest, own)) worker.execute { state = state.copy(newerRelease = newest) }
        }.start()
    }

    companion object {
        /** Where OOM looks for maps. */
        const val FOLDER = "OOMapper"
    }
}
