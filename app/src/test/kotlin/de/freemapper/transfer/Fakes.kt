// SPDX-License-Identifier: AGPL-3.0-or-later
package de.freemapper.transfer

import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.net.URLDecoder
import java.util.zip.ZipInputStream
import kotlin.concurrent.thread

const val TOKEN = "0123456789abcdef0123456789abcdef"

fun sha(content: ByteArray) = copy(ByteArrayInputStream(content), null, "")

/** The folder `OOMapper` in memory. */
class MemoryFolder : Folder {
    val content = sortedMapOf<String, ByteArray>()

    /** Bytes that still fit. */
    var space = Int.MAX_VALUE
    var granted = true
    var renames = true

    /** A file that cannot be read. */
    var locked: String? = null

    /** Runs when a file was read, as if OOM saved at that moment. */
    var onRead: (String) -> Unit = {}

    operator fun get(path: String) = content[path]?.decodeToString()

    operator fun set(
        path: String,
        text: String,
    ) {
        content[path] = text.toByteArray()
    }

    override fun names(): Set<String> {
        if (!granted) throw TransferException(Problem.NOT_GRANTED)
        return content.keys.map { it.substringBefore('/') }.toSet()
    }

    override fun files(project: String) = content.keys
        .filter { it.startsWith("$project/") }
        .map { it.removePrefix("$project/") }
        .ifEmpty { null }

    override fun read(
        project: String,
        path: String,
    ): InputStream {
        if (path == locked) throw TransferException(Problem.NOT_READ, path)
        return ByteArrayInputStream(content.getValue("$project/$path")).also { onRead(path) }
    }

    override fun write(
        project: String,
        path: String,
    ): OutputStream = object : ByteArrayOutputStream() {
        override fun write(
            bytes: ByteArray,
            from: Int,
            count: Int,
        ) {
            space -= count
            if (space < 0) throw IOException("No space left on device")
            super.write(bytes, from, count)
            content["$project/$path"] = toByteArray()
        }

        override fun close() {
            content["$project/$path"] = toByteArray()
        }
    }

    override fun rename(
        project: String,
        path: String,
        name: String,
    ) {
        if (!renames) throw TransferException(Problem.NOT_WRITTEN, name)
        content["$project/$name"] = content.remove("$project/$path")!!
    }

    override fun delete(project: String) {
        content.keys.removeAll { it.startsWith("$project/") }
    }
}

/** Answers like `freemapper share`, as far as the tests need it. */
class FakeShare : AutoCloseable {
    val files = sortedMapOf<String, ByteArray>()
    val asked = mutableListOf<String>()

    /** What the last return held. */
    val returned = sortedMapOf<String, String>()
    var id = "a".repeat(32)
    var protocol = 1

    /** Changes the answer to a path: status and body, or null to send only half of the file. */
    var instead: Map<String, Pair<Int, ByteArray>?> = emptyMap()
    private val socket = ServerSocket(0, 50, InetAddress.getByName("127.0.0.1"))
    val desktop = Desktop(ShareAddress("127.0.0.1", socket.localPort, TOKEN))

    private val server =
        thread(isDaemon = true) {
            while (!socket.isClosed) {
                try {
                    socket.accept().use(::answer)
                } catch (_: IOException) {
                    // The test is over or the client hung up.
                }
            }
        }

    private fun answer(client: Socket) {
        val input = DataInputStream(client.getInputStream().buffered())
        val head = generateSequence { line(input) }.takeWhile { it.isNotEmpty() }.toList()
        val path = URLDecoder.decode(head.first().split(' ')[1], "UTF-8").removePrefix("/$TOKEN")
        val length = head.firstOrNull { it.startsWith("Content-Length:", ignoreCase = true) }
        val body = ByteArray(length?.substringAfter(':')?.trim()?.toInt() ?: 0).also(input::readFully)
        synchronized(asked) { asked += path }
        val (status, content) = instead.getOrElse(path) { usual(path, body) } ?: (200 to usual(path, body).second)
        val half = path in instead && instead[path] == null
        client.getOutputStream().run {
            write("HTTP/1.1 $status X\r\nContent-Length: ${content.size}\r\nConnection: close\r\n\r\n".toByteArray())
            write(content, 0, if (half) content.size / 2 else content.size)
            flush()
        }
    }

    private fun line(input: DataInputStream) = generateSequence { input.read().toChar() }
        .takeWhile { it != '\n' && it != '\uffff' }
        .joinToString("")
        .trimEnd('\r')

    private fun usual(
        path: String,
        body: ByteArray,
    ): Pair<Int, ByteArray> = when {
        path == "/info" -> 200 to info()
        path == "/return" -> 200 to take(body)
        path.startsWith("/file/") -> 200 to files.getValue(path.removePrefix("/file/"))
        else -> 404 to ByteArray(0)
    }

    private fun info(): ByteArray {
        val list =
            files.map { (path, it) ->
                JSONObject().put("path", path).put("size", it.size).put("sha256", sha(it))
            }
        return JSONObject()
            .put("protocol", protocol)
            .put("program", "0.40.0")
            .put("files", JSONArray(list))
            .put("project", JSONObject().put("id", id).put("name", "Schule Süd"))
            .toString()
            .toByteArray()
    }

    private fun take(body: ByteArray): ByteArray {
        returned.clear()
        ZipInputStream(ByteArrayInputStream(body)).use { zip ->
            generateSequence { zip.nextEntry }.forEach { returned[it.name] = zip.readBytes().decodeToString() }
        }
        val bases = JSONObject(returned.getValue("return.json")).getJSONObject("bases")
        val outcome =
            (returned.keys - "return.json").map { path ->
                val content = returned.getValue(path).toByteArray()
                val fits = path !in files || bases.optString(path) == sha(files.getValue(path))
                if (fits) files[path] = content
                JSONObject().put("path", path).put("new_base", if (fits) sha(content) else JSONObject.NULL)
            }
        return JSONObject()
            .put(
                "state",
                "applied",
            ).put("lines", JSONArray(listOf("ok")))
            .put("files", JSONArray(outcome))
            .toString()
            .toByteArray()
    }

    /** Waits for the thread: until it is gone it can still take a connection and answer it. */
    override fun close() {
        socket.close()
        server.join()
    }
}
