// SPDX-License-Identifier: AGPL-3.0-or-later
package de.freemapper.transfer

import org.json.JSONException
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URI
import java.net.URLEncoder
import java.util.Locale

/** The version of `docs/transfer-protocol.md` in freemapper that this app speaks. */
const val PROTOCOL = 1

/** A file the desktop offers. */
data class SharedFile(
    val path: String,
    val size: Long,
    val sha256: String,
)

/** The project the desktop shares. */
data class Info(
    val id: String,
    val name: String,
    val files: List<SharedFile>,
)

/** What the desktop did with a return. */
data class Answer(
    /** It is kept, but a map run holds the project; the desktop applies it later. */
    val waiting: Boolean,
    /** One sentence per file, for the person. */
    val lines: List<String>,
    /** The new base per path; null where the desktop has another file. Empty while it waits. */
    val bases: Map<String, String?>,
)

/** Speaks to `freemapper share` at [address], which must have a token for everything but [exchange]. */
class Desktop(
    val address: ShareAddress,
) {
    /** Swaps the six digits the desktop shows for the address with its token. */
    fun exchange(code: String): Desktop {
        val body = JSONObject().put("code", code).toString().toByteArray()
        val connection =
            open("/code").apply {
                requestMethod = "POST"
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                setFixedLengthStreamingMode(body.size)
            }
        return connection.talk {
            orStop(Problem.NO_ANSWER) { outputStream.use { it.write(body) } }
            val token = json(200).optString("token")
            Desktop(ShareAddress.parse("$base/$token/") ?: throw TransferException(Problem.NO_ANSWER))
        }
    }

    fun info(): Info = open("/${address.token}/info").talk {
        val answer = json(200)
        val theirs = answer.optInt("protocol")
        if (theirs > PROTOCOL) throw TransferException(Problem.OLD_APP)
        if (theirs < PROTOCOL) throw TransferException(Problem.OLD_DESKTOP)
        understood {
            val project = answer.getJSONObject("project")
            val list = answer.getJSONArray("files")
            val files =
                List(list.length()) { list.getJSONObject(it) }.map {
                    val path = it.getString("path")
                    if (!isSafe(path)) throw TransferException(Problem.REFUSED, path)
                    SharedFile(path, it.getLong("size").coerceAtLeast(0), it.getString("sha256"))
                }
            Info(project.getString("id"), project.getString("name"), files)
        }
    }

    /** Gives the content of the shared file [path] to [use]. */
    fun <T> file(
        path: String,
        use: (InputStream) -> T,
    ): T {
        val encoded = path.split('/').joinToString("/") { URLEncoder.encode(it, "UTF-8").replace("+", "%20") }
        return open("/${address.token}/file/$encoded").talk {
            expect(200)
            use(orStop(Problem.BROKEN, path) { inputStream })
        }
    }

    /** Sends the ZIP file [zip] back. */
    fun send(
        zip: File,
        onBytes: (Int) -> Unit = {},
    ): Answer {
        val connection =
            open("/${address.token}/return").apply {
                requestMethod = "POST"
                doOutput = true
                readTimeout = APPLY_TIMEOUT
                setRequestProperty("Content-Type", "application/zip")
                setFixedLengthStreamingMode(zip.length())
            }
        return connection.talk {
            // What goes wrong on this way is the connection: the ZIP file is our own.
            try {
                zip.inputStream().use { from -> outputStream.use { copy(from, it, zip.name, onBytes = onBytes) } }
            } catch (e: IOException) {
                throw TransferException(Problem.NO_ANSWER, cause = e)
            } catch (e: TransferException) {
                throw if (e.problem == Problem.NOT_WRITTEN) TransferException(Problem.BROKEN, cause = e) else e
            }
            val answer = json(200, 202)
            understood {
                val lines = answer.getJSONArray("lines")
                val files = answer.optJSONArray("files")
                Answer(
                    waiting = answer.getString("state") == "waiting",
                    lines = List(lines.length()) { lines.getString(it) },
                    bases =
                        List(files?.length() ?: 0) { files!!.getJSONObject(it) }.associate {
                            it.getString("path") to if (it.isNull("new_base")) null else it.getString("new_base")
                        },
                )
            }
        }
    }

    private val base get() = "http://${address.host}:${address.port}"

    private fun open(path: String) = (URI(base + path).toURL().openConnection() as HttpURLConnection).apply {
        connectTimeout = CONNECT_TIMEOUT
        readTimeout = READ_TIMEOUT
        // Nothing may lead the app out of the local network.
        instanceFollowRedirects = false
        useCaches = false
        setRequestProperty("User-Agent", "freemapper-transfer")
        setRequestProperty("Accept-Language", Locale.getDefault().toLanguageTag())
    }

    @Volatile private var current: HttpURLConnection? = null

    /** Breaks off what is under way, from another thread. */
    fun stop() {
        current?.disconnect()
    }

    private inline fun <T> HttpURLConnection.talk(work: HttpURLConnection.() -> T): T = try {
        current = this
        work()
    } finally {
        current = null
        disconnect()
    }

    /** Reads the answer as JSON when its status is one of [good]. */
    private fun HttpURLConnection.json(vararg good: Int): JSONObject {
        expect(*good)
        val text = orStop(Problem.BROKEN) { inputStream.use { it.readBytes().decodeToString() } }
        return understood { JSONObject(text) }
    }

    private fun HttpURLConnection.expect(vararg good: Int) {
        val status = orStop(Problem.NO_ANSWER) { responseCode }
        if (status in good) return
        val text = orStop(Problem.BROKEN) { errorStream?.use { it.readBytes().decodeToString() }.orEmpty() }
        val said =
            try {
                JSONObject(text)
            } catch (_: JSONException) {
                JSONObject()
            }
        throw when {
            said.optString("code") == "wrong" -> TransferException(Problem.WRONG_CODE)
            said.optString("code") == "locked" -> TransferException(Problem.LOCKED)
            said.optString("code") == "other-project" -> TransferException(Problem.OTHER_PROJECT)
            said.has("error") -> TransferException(Problem.REFUSED, said.getString("error"))
            status == 404 -> TransferException(Problem.EXPIRED)
            else -> TransferException(Problem.REFUSED, "HTTP $status")
        }
    }

    private inline fun <T> understood(read: () -> T): T = try {
        read()
    } catch (e: JSONException) {
        throw TransferException(Problem.NO_ANSWER, cause = e)
    }

    private companion object {
        const val CONNECT_TIMEOUT = 5_000
        const val READ_TIMEOUT = 30_000

        /** The desktop compares the maps before it answers. */
        const val APPLY_TIMEOUT = 180_000

        /** Whether [path] stays inside the project folder. */
        fun isSafe(path: String) = '\\' !in path && path.split('/').none { it.isBlank() || it.startsWith('.') }
    }
}
