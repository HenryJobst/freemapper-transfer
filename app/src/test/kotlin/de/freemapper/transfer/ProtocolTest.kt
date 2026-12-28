// SPDX-License-Identifier: AGPL-3.0-or-later
package de.freemapper.transfer

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class ProtocolTest {
    @get:Rule val temporary = TemporaryFolder()
    private val share = FakeShare()

    @After fun stop() = share.close()

    private fun problem(work: () -> Unit) = assertThrows(TransferException::class.java, work).problem

    private fun answering(
        path: String,
        status: Int,
        body: String,
    ) {
        share.instead = mapOf(path to (status to body.toByteArray()))
    }

    @Test fun saysWhichSideIsTooOld() {
        share.protocol = 2
        assertEquals(Problem.OLD_APP, problem { share.desktop.info() })
        share.protocol = 0
        assertEquals(Problem.OLD_DESKTOP, problem { share.desktop.info() })
    }

    @Test fun swapsTheCodeForTheToken() {
        answering("/code", 200, """{"token":"$TOKEN"}""")
        assertEquals(share.desktop.address, share.desktop.exchange("123456").address)
        answering("/code", 403, """{"code":"wrong","error":"no"}""")
        assertEquals(Problem.WRONG_CODE, problem { share.desktop.exchange("123456") })
        answering("/code", 429, """{"code":"locked","error":"no"}""")
        assertEquals(Problem.LOCKED, problem { share.desktop.exchange("123456") })
    }

    @Test fun anotherServerIsNoShare() {
        answering("/info", 200, "<html>")
        assertEquals(Problem.NO_ANSWER, problem { share.desktop.info() })
        answering("/info", 302, "")
        assertEquals(Problem.REFUSED, problem { share.desktop.info() })
        answering("/info", 404, "")
        assertEquals(Problem.EXPIRED, problem { share.desktop.info() })
        share.close()
        assertEquals(Problem.NO_ANSWER, problem { share.desktop.info() })
    }

    @Test fun pathsOutsideTheProjectAreRefused() {
        for (path in listOf("../x.omap", "/x.omap", "templates/../../x", ".x", "a\\b")) {
            share.files.clear()
            share.files[path] = ByteArray(1)
            assertEquals(path, Problem.REFUSED, problem { share.desktop.info() })
        }
    }

    /** The round trip with the real program, named in the environment. */
    @Test fun aRealShare() {
        val program = System.getenv("FREEMAPPER_PROGRAM")
        assumeTrue("FREEMAPPER_PROGRAM names no freemapper", program != null)
        val dir = temporary.newFolder("Schule Süd")
        dir.resolve("templates").mkdir()
        dir.resolve("freemapper.toml").writeText(File(System.getenv("FREEMAPPER_PROJECT")!!).readText())
        dir.resolve("Grün & 100 %.omap").writeText("map 1")
        dir.resolve("templates/Höhe #1.png").writeText("relief")
        val process =
            ProcessBuilder(program, "share", dir.path, "--no-browser", "--address", "127.0.0.1", "--lang", "en")
                .redirectErrorStream(true)
                .start()
        try {
            val lines = process.inputStream.bufferedReader()
            val (address, code) =
                generateSequence(lines::readLine)
                    .firstNotNullOf { Regex("""(127\.0\.0\.1:\d+), code (\d{6})""").find(it) }
                    .destructured
            val desktop = Desktop(ShareAddress.parse(address)!!).exchange(code)
            val folder = MemoryFolder()
            val projects = Projects(temporary.root.resolve("projects.json"))
            val transfer = Transfer(folder, projects, temporary.root.resolve("return.zip"))
            transfer.fetch(desktop, desktop.info())
            assertEquals("map 1", folder["Schule Süd/Grün & 100 %.omap"])
            assertEquals("relief", folder["Schule Süd/templates/Höhe #1.png"])

            folder["Schule Süd/Mein Weg.gpx"] = "<gpx/>"
            folder["Schule Süd/templates/Höhe #1.png"] = "drawn"
            val answer = transfer.send(desktop, projects.all.single())!!
            assertEquals(2, answer.lines.size)
            assertEquals("drawn", dir.resolve("templates/Höhe #1.png").readText())
            assertEquals("<gpx/>", dir.resolve("Mein Weg.gpx").readText())
            assertEquals(null, transfer.send(desktop, projects.all.single()))
        } finally {
            process.destroy()
        }
    }
}
