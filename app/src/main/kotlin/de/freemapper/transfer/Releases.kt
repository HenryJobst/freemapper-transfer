// SPDX-License-Identifier: AGPL-3.0-or-later
package de.freemapper.transfer

import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI

/** Asks GitHub for the newest release of this app. It installs nothing. */
object Releases {
    const val HOME = "https://github.com/HenryJobst/freemapper-transfer"
    const val PAGE = "$HOME/releases/latest"
    private const val QUESTION = "https://api.github.com/repos/HenryJobst/freemapper-transfer/releases/latest"
    private const val TIMEOUT = 10_000

    /** The version of the newest release, or null without an answer. */
    fun newest(): String? = try {
        val connection = URI(QUESTION).toURL().openConnection() as HttpURLConnection
        connection.connectTimeout = TIMEOUT
        connection.readTimeout = TIMEOUT
        connection.setRequestProperty("User-Agent", "freemapper-transfer")
        connection.inputStream.use {
            JSONObject(
                it.readBytes().decodeToString(),
            ).getString("tag_name").removePrefix("v")
        }
    } catch (_: IOException) {
        null
    } catch (_: JSONException) {
        null
    }

    /** Whether [other] is a higher version than [own]; false for anything but three numbers. */
    fun isNewer(
        other: String,
        own: String,
    ): Boolean {
        val (theirs, ours) = listOf(other, own).map { it.split('.').mapNotNull(String::toIntOrNull) }
        if (theirs.size != 3 || ours.size != 3) return false
        val differing = theirs.zip(ours).firstOrNull { (a, b) -> a != b } ?: return false
        return differing.first > differing.second
    }
}
