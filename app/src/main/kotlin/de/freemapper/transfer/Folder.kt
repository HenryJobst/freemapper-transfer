// SPDX-License-Identifier: AGPL-3.0-or-later
package de.freemapper.transfer

import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.security.MessageDigest

/** The folder `OOMapper` with one folder per project. Everything in it may throw a [TransferException]. */
interface Folder {
    /** The names of all files and folders right in it. */
    fun names(): Set<String>

    /** The paths of all files of [project], with `/`; null when there is no such folder. */
    fun files(project: String): List<String>?

    fun read(
        project: String,
        path: String,
    ): InputStream

    /** Makes the file, and the folders above it, or empties it. */
    fun write(
        project: String,
        path: String,
    ): OutputStream

    /** Gives the file [path] the name [name] in the same place. */
    fun rename(
        project: String,
        path: String,
        name: String,
    )

    fun delete(project: String)
}

/**
 * Copies [from] to [to] and returns the SHA-256 of what it copied. [readProblem] says what a failure of [from] means;
 * a failure of [to] is always [Problem.NOT_WRITTEN].
 */
internal fun copy(
    from: InputStream,
    to: OutputStream?,
    name: String,
    readProblem: Problem = Problem.NOT_READ,
    onBytes: (Int) -> Unit = {},
): String {
    val hash = MessageDigest.getInstance("SHA-256")
    val piece = ByteArray(64 * 1024)
    while (true) {
        val count = orStop(readProblem, name) { from.read(piece) }
        if (count < 0) return hash.digest().joinToString("") { "%02x".format(it) }
        hash.update(piece, 0, count)
        if (to != null) orStop(Problem.NOT_WRITTEN, name) { to.write(piece, 0, count) }
        onBytes(count)
    }
}

/** Runs [work] and turns an [IOException] into [problem]. */
internal inline fun <T> orStop(
    problem: Problem,
    detail: String? = null,
    work: () -> T,
): T = try {
    work()
} catch (e: IOException) {
    throw TransferException(problem, detail, e)
}
