// SPDX-License-Identifier: AGPL-3.0-or-later
package de.freemapper.transfer

import org.json.JSONObject
import java.io.File
import java.io.InputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/** What a project folder holds that the desktop does not have. */
data class Status(
    /** The folder is gone. */
    val missing: Boolean = false,
    /** The paths to send, sorted. */
    val unsent: List<String> = emptyList(),
    /** Files the desktop does not take, such as an autosave of OOM. */
    val others: List<String> = emptyList(),
    /** Files that are there but cannot be read now. */
    val unreadable: List<String> = emptyList(),
    /** Maps the app knows that are not there: the person took them away, or Android did not list all. */
    val absent: List<String> = emptyList(),
) {
    /** Whether nothing gets lost with the folder. */
    val deletable
        get() = !missing && unsent.isEmpty() && others.isEmpty() && unreadable.isEmpty() && absent.isEmpty()
}

/** Hears how far a transfer is, in bytes. It may throw to stop it. */
fun interface Progress {
    fun at(
        done: Long,
        total: Long,
    )
}

/** Fetches projects into [folder] and sends back what changed there. */
class Transfer(
    private val folder: Folder,
    private val projects: Projects,
    /** For the ZIP file on its way. */
    private val temp: File,
    private val now: () -> Long = System::currentTimeMillis,
) {
    /** Fetches the project [info] of [desktop] into a new folder. What fails leaves no folder. */
    fun fetch(
        desktop: Desktop,
        info: Info,
        progress: Progress = Progress { _, _ -> },
    ): Project {
        clean()
        val target = freeName(info.name)
        val total = info.files.sumOf { it.size }
        var done = 0L
        projects.begin(target)
        try {
            for (file in info.files) {
                if (!reuse(info.id, file, target)) load(desktop, file, target) { progress.at(done + it, total) }
                done += file.size
                progress.at(done, total)
            }
            val files = info.files.associate { it.path to FileState(it.sha256) }
            val project = Project(target, info.id, info.name, now(), files)
            // From here on the folder stays: once a map has its name, the person can draw in it.
            projects.add(project)
            nameMaps(target)
            projects.end()
            return project
        } catch (e: TransferException) {
            if (projects.all.any { it.folder == target }) throw e
            try {
                folder.delete(target)
                projects.end()
            } catch (_: TransferException) {
                // Still named as unfinished, so the next clean() tries again. The first failure is the one to tell.
            }
            throw e
        }
    }

    /** Completes or removes what a fetch left when the app was ended meanwhile. */
    fun clean() {
        val left = projects.unfinished ?: return
        if (projects.all.any { it.folder == left }) {
            nameMaps(left)
        } else if (folder.files(left)?.none(::isMap) == true) {
            folder.delete(left)
        }
        projects.end()
    }

    /** Gives the fetched maps their names. Until then there is nothing to open in OOM. */
    private fun nameMaps(target: String) {
        for (path in folder.files(target).orEmpty()) {
            if (path.endsWith(PART) &&
                isMap(path.removeSuffix(PART))
            ) {
                folder.rename(target, path, path.removeSuffix(PART))
            }
        }
    }

    /** Throws when the folder cannot be reached. */
    fun reach() {
        folder.names()
    }

    fun status(project: Project): Status {
        val paths = folder.files(project.folder) ?: return Status(missing = true)
        val unreadable = mutableListOf<String>()
        val changed =
            paths.sorted().filter {
                try {
                    hash(project, it) != project.files[it]?.known
                } catch (e: TransferException) {
                    if (e.problem != Problem.NOT_READ) throw e
                    unreadable += it
                    false
                }
            }
        val (unsent, others) = changed.partition(::isAccepted)
        val absent = project.files.keys.filter { it !in paths && (isMap(it) || paths.isEmpty()) }
        return Status(unsent = unsent, others = others, unreadable = unreadable, absent = absent)
    }

    /** Sends the unsent files of [project]; null when there are none. What fails leaves them unsent. */
    fun send(
        desktop: Desktop,
        project: Project,
        progress: Progress = Progress { _, _ -> },
    ): Answer? {
        val info = desktop.info()
        if (info.id != project.id) throw TransferException(Problem.OTHER_PROJECT, info.name)
        val current = rebased(project, info)
        val status = status(current)
        status.unreadable.firstOrNull()?.let { throw TransferException(Problem.NOT_READ, it) }
        val paths = status.unsent
        if (paths.isEmpty()) return null
        try {
            val sent = pack(current, paths)
            val total = temp.length()
            var done = 0L
            val answer =
                desktop.send(temp) {
                    done += it
                    progress.at(done, total)
                }
            projects.update(current.copy(files = current.files + confirmed(current, sent, answer)))
            return answer
        } finally {
            temp.delete()
        }
    }

    /** Deletes the folder of [project] unless something in it would be lost; says whether it did. */
    fun delete(project: Project): Boolean {
        val status = status(project)
        if (!status.deletable && !status.missing) return false
        if (!status.missing) {
            // Reading all of it took a while. OOM may have saved meanwhile, so the maps are read once more.
            val paths = folder.files(project.folder).orEmpty()
            val changed =
                paths.any {
                    it !in project.files ||
                        (isMap(it) && hash(project, it) != project.files[it]?.known)
                }
            if (changed) return false
            folder.delete(project.folder)
        }
        projects.forget(project.folder)
        return true
    }

    /** Where the desktop has exactly what was sent, that is the new base, also when its answer got lost. */
    private fun rebased(
        project: Project,
        info: Info,
    ): Project {
        val theirs = info.files.associate { it.path to it.sha256 }
        val files =
            project.files.mapValues { (path, state) ->
                if (state.sent != null && theirs[path] == state.sent) FileState(state.sent) else state
            }
        return project.copy(files = files).also { if (it != project) projects.update(it) }
    }

    /** Writes [temp] and returns the SHA-256 of each file in it. */
    private fun pack(
        project: Project,
        paths: List<String>,
    ): Map<String, String> = orStop(Problem.NOT_WRITTEN) {
        ZipOutputStream(temp.outputStream().buffered()).use { zip ->
            val sent =
                paths.associateWith { path ->
                    zip.putNextEntry(ZipEntry(path))
                    folder.read(project.folder, path).use { copy(it, zip, path) }.also { zip.closeEntry() }
                }
            val bases = JSONObject()
            for (path in paths) project.files[path]?.base?.let { bases.put(path, it) }
            val header = JSONObject().put("protocol", PROTOCOL).put("project_id", project.id).put("bases", bases)
            zip.putNextEntry(ZipEntry("return.json"))
            zip.write(header.toString().toByteArray())
            zip.closeEntry()
            sent
        }
    }

    private fun confirmed(
        project: Project,
        sent: Map<String, String>,
        answer: Answer,
    ): Map<String, FileState> = sent
        .filterKeys { answer.waiting || it in answer.bases }
        .mapValues { (path, hash) -> FileState(answer.bases[path] ?: project.files[path]?.base, hash) }

    /** Copies [file] from an older folder of the project [id] if it still lies there unchanged. */
    private fun reuse(
        id: String,
        file: SharedFile,
        target: String,
    ): Boolean {
        val source =
            projects.all.firstOrNull { it.id == id && it.files[file.path]?.known == file.sha256 } ?: return false
        if (folder.files(source.folder)?.contains(file.path) != true) return false
        // The person may have changed it since; then the download writes over this copy.
        val copied = folder.read(source.folder, file.path).use { write(target, file.path, it, Problem.NOT_READ) }
        return copied == file.sha256
    }

    private fun load(
        desktop: Desktop,
        file: SharedFile,
        target: String,
        onBytes: (Long) -> Unit,
    ) {
        var size = 0L
        val hash =
            desktop.file(file.path) { from ->
                write(target, file.path, from, Problem.BROKEN) {
                    size += it
                    // More than announced would fill the tablet.
                    if (size > file.size) throw TransferException(Problem.CHECKSUM, file.path)
                    onBytes(size)
                }
            }
        if (size < file.size) throw TransferException(Problem.BROKEN, file.path)
        if (hash != file.sha256) throw TransferException(Problem.CHECKSUM, file.path)
    }

    private fun write(
        target: String,
        path: String,
        from: InputStream,
        readProblem: Problem,
        onBytes: (Int) -> Unit = {},
    ): String = orStop(Problem.NOT_WRITTEN, path) {
        folder.write(target, if (isMap(path)) path + PART else path).use { copy(from, it, path, readProblem, onBytes) }
    }

    private fun hash(
        project: Project,
        path: String,
    ) = folder.read(project.folder, path).use { copy(it, null, path) }

    /** [name] as a folder that does not exist yet: `school`, `school-2` and so on. */
    private fun freeName(name: String): String {
        val plain =
            name
                .replace(FORBIDDEN, "_")
                .trim()
                .trimStart('.')
                .ifEmpty { "project" }
        // The shared storage of Android does not tell upper from lower case.
        val taken = (folder.names() + projects.all.map { it.folder }).map(String::lowercase).toSet()
        return (sequenceOf(plain) + generateSequence(2) { it + 1 }.map { "$plain-$it" })
            .first { it.lowercase() !in taken }
    }

    private companion object {
        val FORBIDDEN = Regex("""[\\/:*?"<>|\p{Cntrl}]""")
        const val PART = ".part"
        val NOT_PLAIN = Regex("""\.\.|[\\/:\p{Cntrl}]""")
        val ACCEPTED = setOf("omap", "xmap", "ocd", "gpx", "png", "jpg", "pgw", "jgw")

        fun isMap(path: String) = '/' !in path && path.endsWith(".omap", ignoreCase = true)

        /** Whether the desktop takes [path] back; the same rule as there. */
        fun isAccepted(path: String): Boolean {
            val name = path.removePrefix("templates/")
            return !name.startsWith('.') && !NOT_PLAIN.containsMatchIn(name) &&
                name.substringAfterLast('.', "").lowercase() in ACCEPTED
        }
    }
}
