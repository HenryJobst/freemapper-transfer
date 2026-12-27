// SPDX-License-Identifier: AGPL-3.0-or-later
package de.freemapper.transfer

/** Where `freemapper share` listens. [token] is missing when the address was typed. */
data class ShareAddress(
    val host: String,
    val port: Int,
    val token: String?,
) {
    companion object {
        private val FORM = Regex("""(?:http://)?(\d{1,3}(?:\.\d{1,3}){3}):(\d{1,5})(?:/(?:([0-9a-f]{32})/?)?)?""")

        /** Reads a scanned link or a typed address; null unless it lies in a local network. */
        fun parse(text: String): ShareAddress? {
            val (host, port, token) = FORM.matchEntire(text.trim())?.destructured ?: return null
            val number = port.toInt()
            if (!isLocal(host.split('.').map(String::toInt)) || number !in 1..65535) return null
            return ShareAddress(host, number, token.ifEmpty { null })
        }

        private fun isLocal(ip: List<Int>) = ip.all { it <= 255 } &&
            when (ip[0]) {
                10, 127 -> true
                172 -> ip[1] in 16..31
                192 -> ip[1] == 168
                169 -> ip[1] == 254
                else -> false
            }
    }
}
