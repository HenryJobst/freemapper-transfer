// SPDX-License-Identifier: AGPL-3.0-or-later
package de.freemapper.transfer

import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardCopyOption

/** What the app knows about one file on the tablet. */
data class FileState(
    /** The SHA-256 it had on the desktop when both sides last had the same; null for a file made on the tablet. */
    val base: String?,
    /** The SHA-256 of the content that was sent last. */
    val sent: String? = null,
) {
    /** The content that is safe on the desktop. */
    val known get() = sent ?: base
}

/** A project that was fetched into the folder [folder] of `OOMapper`. */
data class Project(
    val folder: String,
    val id: String,
    val name: String,
    /** When it was fetched, in milliseconds. */
    val fetched: Long,
    val files: Map<String, FileState>,
)

/** The fetched projects, stored in one JSON file of the app. */
class Projects(
    private val file: File,
) {
    /** Newest first. */
    var all: List<Project> = emptyList()
        private set

    /** The folder a fetch is writing. Still set at the next start when the app was ended meanwhile. */
    var unfinished: String? = null
        private set

    /** The list could not be read, so the app no longer knows the folders fetched before. */
    var lost = false
        private set

    init {
        if (file.exists()) {
            try {
                read(JSONObject(file.readText()))
            } catch (_: JSONException) {
                putAside()
            } catch (_: IOException) {
                putAside()
            }
        }
    }

    /** The maps lie in OOMapper and are not touched. Only the way back needs the browser then. */
    private fun putAside() {
        lost = true
        file.renameTo(File(file.path + ".unreadable"))
    }

    fun begin(folder: String) = store(all, folder)

    /** The unfinished folder is complete or gone. */
    fun end() = store(all, null)

    /** Lists [project], whose folder is still the unfinished one. */
    fun add(project: Project) = store(listOf(project) + all, unfinished)

    fun update(project: Project) = store(all.map { if (it.folder == project.folder) project else it }, unfinished)

    fun forget(folder: String) = store(all.filter { it.folder != folder }, unfinished)

    private fun store(
        projects: List<Project>,
        unfinished: String?,
    ) {
        val text =
            JSONObject()
                .put("version", 1)
                .put("unfinished", unfinished)
                .put("projects", JSONArray(projects.map(::toJson)))
                .toString()
        // Written beside and moved, so that a full disk or a crash leaves the old state.
        val fresh = File(file.path + ".new")
        orStop(Problem.NOT_WRITTEN, file.name) {
            fresh.outputStream().use {
                it.write(text.toByteArray())
                it.fd.sync()
            }
            Files.move(fresh.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING)
        }
        all = projects
        this.unfinished = unfinished
    }

    private fun toJson(project: Project) = JSONObject()
        .put("folder", project.folder)
        .put("id", project.id)
        .put("name", project.name)
        .put("fetched", project.fetched)
        .put(
            "files",
            JSONObject(
                project.files.mapValues { (_, it) ->
                    JSONObject().put("base", it.base).put("sent", it.sent)
                },
            ),
        )

    private fun read(stored: JSONObject) {
        val list = stored.getJSONArray("projects")
        all =
            List(list.length()) { list.getJSONObject(it) }.map { project ->
                val files = project.getJSONObject("files")
                Project(
                    folder = project.getString("folder"),
                    id = project.getString("id"),
                    name = project.getString("name"),
                    fetched = project.getLong("fetched"),
                    files =
                        files.keys().asSequence().associateWith {
                            val state = files.getJSONObject(it)
                            FileState(state.text("base"), state.text("sent"))
                        },
                )
            }
        unfinished = stored.text("unfinished")
    }

    private fun JSONObject.text(key: String) = if (isNull(key)) null else getString(key)
}
