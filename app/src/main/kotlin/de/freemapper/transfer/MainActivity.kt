// SPDX-License-Identifier: AGPL-3.0-or-later
package de.freemapper.transfer

import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Color
import android.graphics.Rect
import android.os.Bundle
import android.provider.DocumentsContract
import android.text.format.Formatter
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.net.toUri
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.doOnNextLayout
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.zxing.client.android.Intents
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import de.freemapper.transfer.databinding.MainBinding
import de.freemapper.transfer.databinding.ProjectBinding

/** The one screen: the next step on top, the projects on this tablet below. */
class MainActivity : AppCompatActivity() {
    private lateinit var model: TransferModel
    private lateinit var views: MainBinding

    /** What the scanner or a button says, until the next work. */
    private var remark: String? = null

    /** What the rows of the projects show. */
    private var shownRows: List<Any?>? = null

    private val scan =
        registerForActivityResult(ScanContract()) { answer ->
            val address = answer.contents?.let(ShareAddress::parse)
            when {
                answer.contents == null -> say(getString(R.string.cancelled))
                address?.token == null -> say(getString(R.string.not_scanned))
                else -> start { model.connect(address) }
            }
        }

    private val pickFolder =
        registerForActivityResult(ActivityResultContracts.OpenDocumentTree()) { tree ->
            if (tree != null) model.grant(tree)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        super.onCreate(savedInstanceState)
        model = TransferModel.of(this)
        model.askForRelease()
        views = MainBinding.inflate(layoutInflater)
        setContentView(views.root)
        ViewCompat.setOnApplyWindowInsetsListener(views.root) { _, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            val keys = insets.getInsets(WindowInsetsCompat.Type.ime())
            views.head.updatePadding(left = bars.left, top = bars.top, right = bars.right)
            views.scroll.updatePadding(left = bars.left, right = bars.right, bottom = maxOf(bars.bottom, keys.bottom))
            // Only the next layout knows how much room the keyboard leaves.
            if (views.code.hasFocus()) views.scroll.doOnNextLayout { showCodeField() }
            insets
        }
        remark = savedInstanceState?.getString("remark")
        listen()
        model.screen.observe(this, ::show)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("remark", remark)
    }

    /** Also comes when Mapper stands beside this app on a split screen, where no other callback does. */
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) model.look()
    }

    private fun listen() {
        views.head.menu
            .findItem(R.id.releases)
            .isChecked = model.asksForReleases
        views.head.setOnMenuItemClickListener {
            if (it.itemId == R.id.releases) {
                it.isChecked = !it.isChecked
                model.asksForReleases = it.isChecked
            } else {
                browse(Releases.HOME)
            }
            true
        }
        views.newerOpen.setOnClickListener { browse(Releases.PAGE) }
        views.folderChoose.setOnClickListener {
            val storage = "com.android.externalstorage.documents"
            start { pickFolder.launch(DocumentsContract.buildDocumentUri(storage, "primary:${TransferModel.FOLDER}")) }
        }
        for (button in listOf(views.scan, views.scanSecond)) button.setOnClickListener { scan.launch(options()) }
        views.typeConnect.setOnClickListener { connectTyped() }
        views.code.setOnEditorActionListener { _, action, _ ->
            (action == EditorInfo.IME_ACTION_DONE).also { if (it) connectTyped() }
        }
        views.code.setOnFocusChangeListener { _, has -> if (has) showCodeField() }
        views.cancel.setOnClickListener { model.cancel() }
        views.sharedSecond.setOnClickListener { start(model::fetch) }
        views.disconnect.setOnClickListener { start(model::disconnect) }
        views.fetchedDone.setOnClickListener { start(model::disconnect) }
        views.openMapper.setOnClickListener { openMapper() }
        views.projectsMapper.setOnClickListener { openMapper() }
    }

    private fun options() = ScanOptions()
        .setCaptureActivity(ScanActivity::class.java)
        .setDesiredBarcodeFormats(ScanOptions.QR_CODE)
        .setPrompt(getString(R.string.scan_prompt))
        .setBeepEnabled(false)
        .setOrientationLocked(false)
        // Terminals draw the code light on dark: look for both.
        .addExtra(Intents.Scan.SCAN_TYPE, Intents.Scan.MIXED_SCAN)

    /** Keeps the field and its button above the keyboard. */
    private fun showCodeField() {
        views.scroll.post {
            val button = Rect(0, 0, views.typeConnect.width, views.typeConnect.height)
            views.scroll.offsetDescendantRectToMyCoords(views.typeConnect, button)
            // The view itself does not count its padding, and there the keyboard lies.
            val hidden = button.bottom - (views.scroll.scrollY + views.scroll.height - views.scroll.paddingBottom)
            if (hidden > 0) views.scroll.smoothScrollBy(0, hidden)
        }
    }

    private fun connectTyped() {
        val address = ShareAddress.parse(views.address.text.toString())
        val code =
            views.code.text
                .toString()
                .filter(Char::isDigit)
        views.addressBox.error = if (address == null) getString(R.string.not_typed) else null
        views.codeBox.error = if (code.length != CODE_DIGITS) getString(R.string.not_a_code) else null
        if (address == null || code.length != CODE_DIGITS) return
        // The keyboard would cover the answer.
        WindowCompat.getInsetsController(window, window.decorView).hide(WindowInsetsCompat.Type.ime())
        start { model.connect(address.copy(token = null), code) }
    }

    private fun askAndSend(folder: String) {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.send_question_title)
            .setMessage(R.string.send_question)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.send_now) { _, _ -> start { model.send(folder) } }
            .show()
    }

    private fun askAndDelete(folder: String) {
        MaterialAlertDialogBuilder(this)
            .setTitle(getString(R.string.delete_question_title, folder))
            .setMessage(R.string.delete_question)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.delete_now) { _, _ -> start { model.delete(folder) } }
            .show()
    }

    private fun openMapper() {
        val mapper = packageManager.getLaunchIntentForPackage("org.openorienteering.mapper")
        if (mapper == null) say(getString(R.string.no_mapper)) else startActivity(mapper)
    }

    private fun browse(page: String) = try {
        startActivity(Intent(Intent.ACTION_VIEW, page.toUri()))
    } catch (_: ActivityNotFoundException) {
        say(page)
    }

    /** Begins something new: the last remark is history. */
    private fun start(work: () -> Unit) {
        remark = null
        work()
    }

    private fun say(text: String) {
        remark = text
        model.screen.value?.let(::show)
    }

    private fun show(screen: Screen) {
        val outcome = screen.outcome
        val step =
            when {
                screen.work != null -> views.working
                !screen.granted -> views.folder
                outcome is Outcome.Fetched -> views.fetched
                screen.shared != null -> views.shared
                else -> views.connect
            }
        for (each in listOf(views.working, views.folder, views.fetched, views.shared, views.connect)) {
            each.isVisible = each === step
        }
        showWork(screen)
        if (outcome is Outcome.Fetched) views.fetchedTitle.text = getString(R.string.fetched_title, outcome.folder)
        screen.shared?.let { showShared(it, screen.projects) }
        val good = remark == null && outcome !is Outcome.Failed && outcome != Outcome.WrongFolder
        notice((remark ?: outcome?.let(::sentence)).takeIf { screen.work == null }, good)
        views.newer.isVisible = screen.newerRelease != null
        views.newerText.text = getString(R.string.newer_release, screen.newerRelease)
        showProjects(screen, step === views.connect)
        views.projectsMapper.isVisible = step !== views.fetched
    }

    /** Lists the projects. While nothing is connected, one with unsent files goes first: sending is the next step. */
    private fun showProjects(
        screen: Screen,
        free: Boolean,
    ) {
        val next = screen.projects.firstOrNull { (_, status) -> free && !status?.unsent.isNullOrEmpty() }?.first
        val order = if (next != null) listOf(views.projects, views.connect) else listOf(views.connect, views.projects)
        if (views.column.indexOfChild(order[0]) > views.column.indexOfChild(order[1])) {
            views.column.removeView(order[1])
            views.column.addView(order[1])
        }
        views.projects.isVisible = screen.granted && screen.projects.isNotEmpty()
        views.projectsRule.isVisible = next == null
        views.connectRule.isVisible = next != null
        views.scan.isVisible = next == null
        views.scanSecond.isVisible = next != null
        // Built again at every percent, the rows would lose the place of TalkBack.
        val rows = listOf(screen.projects, screen.work == null, next)
        if (rows == shownRows) return
        shownRows = rows
        views.projectRows.removeAllViews()
        for ((project, status) in screen.projects) {
            // Nobody looks at the files while a transfer runs, so nothing says then that they are safe.
            val sure = status?.takeUnless { screen.work != null && it.deletable }
            showProject(project.folder, sure, screen.work == null, isNext = project == next)
        }
    }

    private fun showWork(screen: Screen) {
        val keepOn = WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        if (screen.work != null) window.addFlags(keepOn) else window.clearFlags(keepOn)
        val text =
            when (screen.work ?: return) {
                Work.CONNECT -> R.string.working_connect
                Work.FETCH -> R.string.working_fetch
                Work.SEND -> R.string.working_send
            }
        // Set again, TalkBack would read it again.
        if (views.workingText.text != getString(text)) views.workingText.setText(text)
        views.cancel.isVisible = screen.work != Work.CONNECT && !screen.uploaded
        views.progress.run {
            // Material refuses to change to a counting bar while it is seen.
            val counts = screen.percent != null
            if (isIndeterminate == counts) {
                isVisible = false
                isIndeterminate = !counts
                isVisible = true
            }
            if (counts) setProgressCompat(screen.percent, true)
        }
    }

    private fun showShared(
        info: Info,
        projects: List<Pair<Project, Status?>>,
    ) {
        val unsent =
            projects.firstOrNull { (project, status) ->
                project.id == info.id &&
                    !status?.unsent.isNullOrEmpty()
            }
        val folder = unsent?.first?.folder
        val size = Formatter.formatShortFileSize(this, info.files.sumOf { it.size })
        val count = resources.getQuantityString(R.plurals.files, info.files.size, info.files.size)
        views.sharedTitle.text = info.name
        views.code.text?.clear()
        views.sharedText.text =
            listOfNotNull(
                getString(R.string.shared_text, count, size),
                folder?.let { getString(R.string.shared_unsent, it) },
            ).joinToString("\n")
        views.sharedFirst.setText(if (folder != null) R.string.send else R.string.fetch)
        views.sharedFirst.setOnClickListener { if (folder != null) askAndSend(folder) else start(model::fetch) }
        views.sharedSecond.isVisible = folder != null
    }

    private fun showProject(
        folder: String,
        status: Status?,
        idle: Boolean,
        isNext: Boolean,
    ) {
        val row = ProjectBinding.inflate(layoutInflater, views.projectRows, true)
        row.name.text = folder
        val lines =
            when {
                status == null -> {
                    listOf(getString(R.string.status_checking))
                }

                status.missing -> {
                    listOf(getString(R.string.status_missing))
                }

                status.deletable -> {
                    listOf(getString(R.string.status_safe))
                }

                else -> {
                    listOfNotNull(
                        status.unsent.ifEmpty { null }?.let { getString(R.string.status_unsent, it.joinToString()) },
                        status.unreadable.ifEmpty { null }?.let {
                            getString(R.string.status_unreadable, it.joinToString())
                        },
                        status.absent.ifEmpty { null }?.let { getString(R.string.status_absent, it.joinToString()) },
                        status.others.ifEmpty { null }?.let { getString(R.string.status_others, it.joinToString()) },
                    )
                }
            }
        row.status.text = lines.joinToString("\n")
        val safe = status?.deletable == true
        row.icon.isVisible = status != null
        row.icon.setImageResource(
            when {
                safe -> R.drawable.ic_done
                status?.unsent.isNullOrEmpty() -> R.drawable.ic_error
                else -> R.drawable.ic_unsent
            },
        )
        row.icon.setColorFilter(getColor(if (safe) R.color.info else R.color.error))
        val send = if (isNext) row.sendFirst else row.send
        row.sendFirst.isVisible = idle && isNext
        row.send.isVisible = idle && !isNext && !status?.unsent.isNullOrEmpty()
        send.setOnClickListener { askAndSend(folder) }
        row.delete.isVisible = idle && status != null && (status.deletable || status.missing)
        row.delete.setText(if (status?.missing == true) R.string.forget else R.string.delete)
        row.delete.setOnClickListener {
            if (status?.missing == true) start { model.delete(folder) } else askAndDelete(folder)
        }
        // TalkBack reads the buttons of many rows: say which one.
        send.contentDescription = "${getString(R.string.send)}, $folder"
        row.delete.contentDescription = "${row.delete.text}, $folder"
    }

    private fun sentence(outcome: Outcome): String? = when (outcome) {
        is Outcome.Fetched -> {
            null
        }

        is Outcome.Sent -> {
            if (outcome.waiting) {
                getString(R.string.sent_waiting)
            } else {
                (listOf(getString(R.string.sent)) + outcome.lines).joinToString("\n")
            }
        }

        Outcome.NothingToSend -> {
            getString(R.string.nothing_to_send)
        }

        Outcome.WrongFolder -> {
            getString(R.string.wrong_folder)
        }

        is Outcome.Failed -> {
            sentence(outcome.problem, outcome.detail ?: TransferModel.FOLDER)
        }
    }

    private fun sentence(
        problem: Problem,
        detail: String,
    ) = when (problem) {
        Problem.NO_ANSWER -> getString(R.string.problem_no_answer)
        Problem.BROKEN -> getString(R.string.problem_broken)
        Problem.CHECKSUM -> getString(R.string.problem_checksum, detail)
        Problem.EXPIRED -> getString(R.string.problem_expired)
        Problem.WRONG_CODE -> getString(R.string.problem_wrong_code)
        Problem.LOCKED -> getString(R.string.problem_locked)
        Problem.OLD_APP -> getString(R.string.problem_old_app)
        Problem.OLD_DESKTOP -> getString(R.string.problem_old_desktop)
        Problem.OTHER_PROJECT -> getString(R.string.problem_other_project, detail)
        Problem.REFUSED -> getString(R.string.problem_refused, detail)
        Problem.NOT_GRANTED -> getString(R.string.problem_not_granted)
        Problem.NOT_READ -> getString(R.string.problem_not_read, detail)
        Problem.LIST_LOST -> getString(R.string.problem_list_lost)
        Problem.NOT_WRITTEN -> getString(R.string.problem_not_written, detail)
        Problem.CANCELLED -> getString(R.string.problem_cancelled)
    }

    private fun notice(
        text: String?,
        good: Boolean,
    ) {
        views.notice.isVisible = text != null
        if (text == null || views.noticeText.text.toString() == text) return
        views.noticeText.text = text
        views.noticeIcon.setImageResource(if (good) R.drawable.ic_done else R.drawable.ic_error)
        views.noticeIcon.setColorFilter(getColor(if (good) R.color.info else R.color.error))
        views.scroll.smoothScrollTo(0, 0)
    }

    private companion object {
        const val CODE_DIGITS = 6
    }
}
