// SPDX-License-Identifier: AGPL-3.0-or-later
package de.freemapper.transfer

import android.content.ContentResolver
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.DocumentsContract.Document
import java.io.FileNotFoundException
import java.io.InputStream
import java.io.OutputStream

/** The folder [tree] the person granted through the Storage Access Framework. */
class GrantedFolder(
    private val resolver: ContentResolver,
    private val tree: Uri,
) : Folder {
    private class Entry(
        val name: String,
        val id: String,
        val isFolder: Boolean,
    )

    private val root = DocumentsContract.getTreeDocumentId(tree)

    override fun names() = entries(root).map { it.name }.toSet()

    override fun files(project: String) = find(root, project)?.takeIf { it.isFolder }?.let { files(it.id, "") }

    private fun files(
        folder: String,
        above: String,
    ): List<String> = entries(folder).flatMap {
        if (it.isFolder) files(it.id, "$above${it.name}/") else listOf(above + it.name)
    }

    override fun read(
        project: String,
        path: String,
    ): InputStream = guarded(Problem.NOT_READ, path) { resolver.openInputStream(document(idOf(project, path))) }
        ?: throw TransferException(Problem.NOT_READ, path)

    private fun idOf(
        project: String,
        path: String,
    ) = "$project/$path".split('/').fold(root) { above, name ->
        find(above, name)?.id ?: throw TransferException(Problem.NOT_READ, path)
    }

    override fun rename(
        project: String,
        path: String,
        name: String,
    ) {
        guarded(Problem.NOT_WRITTEN, name) {
            DocumentsContract.renameDocument(resolver, document(idOf(project, path)), name)
        }
        // Android may have made another name of it.
        if (path.substringBeforeLast('/', "").let { if (it.isEmpty()) name else "$it/$name" } !in
            files(project).orEmpty()
        ) {
            throw TransferException(Problem.NOT_WRITTEN, name)
        }
    }

    override fun write(
        project: String,
        path: String,
    ): OutputStream {
        val names = "$project/$path".split('/')
        val folder =
            names.dropLast(1).fold(root) { above, name ->
                find(above, name)?.id ?: create(above, name, Document.MIME_TYPE_DIR)
            }
        // With another type Android would add an extension of its own.
        val file = find(folder, names.last())?.id ?: create(folder, names.last(), "application/octet-stream")
        return guarded(Problem.NOT_WRITTEN, path) { resolver.openOutputStream(document(file), "wt") }
            ?: throw TransferException(Problem.NOT_WRITTEN, path)
    }

    override fun delete(project: String) {
        val entry = find(root, project) ?: return
        val done =
            guarded(Problem.NOT_WRITTEN, project) { DocumentsContract.deleteDocument(resolver, document(entry.id)) }
        if (!done) throw TransferException(Problem.NOT_WRITTEN, project)
    }

    private fun find(
        folder: String,
        name: String,
    ) = entries(folder).firstOrNull { it.name == name }

    private fun create(
        folder: String,
        name: String,
        type: String,
    ): String {
        val made =
            guarded(Problem.NOT_WRITTEN, name) {
                DocumentsContract.createDocument(resolver, document(folder), type, name)
            } ?: throw TransferException(Problem.NOT_WRITTEN, name)
        val id = DocumentsContract.getDocumentId(made)
        // Under another name OOM would not find a template.
        if (entries(folder).none { it.id == id && it.name == name }) throw TransferException(Problem.NOT_WRITTEN, name)
        return id
    }

    private fun entries(folder: String): List<Entry> = guarded(Problem.NOT_GRANTED, null) {
        val children = DocumentsContract.buildChildDocumentsUriUsingTree(tree, folder)
        val columns = arrayOf(Document.COLUMN_DISPLAY_NAME, Document.COLUMN_DOCUMENT_ID, Document.COLUMN_MIME_TYPE)
        resolver.query(children, columns, null, null, null)?.use {
            generateSequence { if (it.moveToNext()) it else null }
                .map { row -> Entry(row.getString(0), row.getString(1), row.getString(2) == Document.MIME_TYPE_DIR) }
                .toList()
        } ?: throw TransferException(Problem.NOT_GRANTED)
    }

    private fun document(id: String) = DocumentsContract.buildDocumentUriUsingTree(tree, id)

    /** Runs [work]; the storage of Android reports its failures in several ways. */
    private fun <T> guarded(
        problem: Problem,
        name: String?,
        work: () -> T,
    ): T = try {
        work()
    } catch (e: SecurityException) {
        throw TransferException(Problem.NOT_GRANTED, name, e)
    } catch (e: FileNotFoundException) {
        throw TransferException(problem, name, e)
    } catch (e: IllegalArgumentException) {
        throw TransferException(problem, name, e)
    } catch (e: IllegalStateException) {
        throw TransferException(problem, name, e)
    }
}
