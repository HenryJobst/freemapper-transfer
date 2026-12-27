// SPDX-License-Identifier: AGPL-3.0-or-later
package de.freemapper.transfer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ShareAddressTest {
    private val token = "0123456789abcdef0123456789abcdef"

    @Test fun scannedLinkHasToken() = assertEquals(
        ShareAddress("192.168.178.23", 8770, token),
        ShareAddress.parse(" http://192.168.178.23:8770/$token/\n"),
    )

    @Test fun typedAddressHasNoToken() {
        assertEquals(ShareAddress("192.168.178.23", 8770, null), ShareAddress.parse("192.168.178.23:8770"))
        assertEquals(ShareAddress("10.0.0.5", 80, null), ShareAddress.parse("http://10.0.0.5:80/"))
    }

    @Test fun localNetworksOnly() {
        for (host in listOf("10.1.2.3", "172.16.0.1", "172.31.0.1", "192.168.0.1", "169.254.1.1", "127.0.0.1")) {
            assertEquals(host, ShareAddress.parse("$host:8770")?.host)
        }
        for (host in listOf("8.8.8.8", "172.15.0.1", "172.32.0.1", "192.169.0.1", "192.168.1.256", "192.168.1")) {
            assertNull(host, ShareAddress.parse("$host:8770"))
        }
    }

    @Test fun otherTextIsRefused() {
        for (text in listOf(
            "",
            "https://example.org/",
            "http://192.168.1.2.evil.org:8770/",
            "http://a@192.168.1.2:8770/",
            "192.168.1.2",
            "192.168.1.2:0",
            "192.168.1.2:65536",
            "192.168.1.2:99999999999",
            "http://192.168.1.2:8770/abc/",
            "http://192.168.1.2:8770/$token/more",
        )) {
            assertNull(text, ShareAddress.parse(text))
        }
    }
}
