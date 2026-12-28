// SPDX-License-Identifier: AGPL-3.0-or-later
package de.freemapper.transfer

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReleasesTest {
    @Test fun comparesNumberByNumber() {
        assertTrue(Releases.isNewer("0.10.0", "0.9.9"))
        assertTrue(Releases.isNewer("1.0.0", "0.9.9"))
        assertFalse(Releases.isNewer("0.9.9", "0.10.0"))
        assertFalse(Releases.isNewer("0.1.0", "0.1.0"))
        assertFalse(Releases.isNewer("badge", "0.1.0"))
        assertFalse(Releases.isNewer("0.2.0-beta", "0.1.0"))
    }
}
