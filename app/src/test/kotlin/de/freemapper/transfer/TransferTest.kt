// SPDX-License-Identifier: AGPL-3.0-or-later
package de.freemapper.transfer

import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class TransferTest {
    @get:Rule val temporary = TemporaryFolder()
    private val share = FakeShare()
    private val folder = MemoryFolder()
    private lateinit var projects: Projects
    private lateinit var transfer: Transfer

    @Before fun prepare() {
        share.files["Schule Süd.omap"] = "map 1".toByteArray()
        share.files["templates/Höhe 1 m.png"] = "relief".toByteArray()
        restart()
    }

    @After fun stop() = share.close()

    /** As after the app was ended and started again. */
    private fun restart() {
        projects = Projects(temporary.root.resolve("projects.json"))
        transfer = Transfer(folder, projects, temporary.root.resolve("return.zip"), now = { 1 })
    }

    private fun fetch() = transfer.fetch(share.desktop, share.desktop.info())

    private fun problem(work: () -> Unit) = assertThrows(TransferException::class.java, work).problem

    @Test fun fetchesEveryFileAndRemembersIt() {
        val project = fetch()
        assertEquals("Schule Süd", project.folder)
        assertEquals("map 1", folder["Schule Süd/Schule Süd.omap"])
        assertEquals("relief", folder["Schule Süd/templates/Höhe 1 m.png"])
        restart()
        assertEquals(listOf(project), projects.all)
        assertNull(projects.unfinished)
        assertTrue(transfer.status(project).deletable)
    }

    @Test fun mapsComeLast() {
        fetch()
        assertTrue(share.asked.last().endsWith(".omap"))
    }

    @Test fun aSecondFetchGetsAFolderOfItsOwnAndLoadsOnlyWhatChanged() {
        fetch()
        folder["Schule Süd/Schule Süd.omap"] = "drawn"
        share.files["Schule Süd.omap"] = "map 2".toByteArray()
        share.asked.clear()
        assertEquals("Schule Süd-2", fetch().folder)
        assertEquals("drawn", folder["Schule Süd/Schule Süd.omap"])
        assertEquals("map 2", folder["Schule Süd-2/Schule Süd.omap"])
        assertEquals("relief", folder["Schule Süd-2/templates/Höhe 1 m.png"])
        assertEquals(listOf("/info", "/file/Schule Süd.omap"), share.asked)
    }

    @Test fun aFileChangedOnTheTabletIsLoadedAgain() {
        fetch()
        folder["Schule Süd/Schule Süd.omap"] = "drawn"
        fetch()
        assertEquals("map 1", folder["Schule Süd-2/Schule Süd.omap"])
    }

    @Test fun aFolderOfTheSameNameInOtherCaseIsLeftAlone() {
        folder["schule süd/own.omap"] = "own"
        assertEquals("Schule Süd-2", fetch().folder)
    }

    @Test fun whatFailsLeavesNoFolder() {
        val map = "/file/Schule Süd.omap"
        share.instead = mapOf(map to (200 to "map X".toByteArray()))
        assertEquals(Problem.CHECKSUM, problem { fetch() })
        share.instead = mapOf(map to null)
        assertEquals(Problem.BROKEN, problem { fetch() })
        share.instead = mapOf(map to (404 to ByteArray(0)))
        assertEquals(Problem.EXPIRED, problem { fetch() })
        share.instead = emptyMap()
        folder.space = 8
        assertEquals(Problem.NOT_WRITTEN, problem { fetch() })
        folder.space = 1000
        val stop = Progress { _, _ -> throw TransferException(Problem.CANCELLED) }
        assertEquals(Problem.CANCELLED, problem { transfer.fetch(share.desktop, share.desktop.info(), stop) })
        assertTrue(folder.content.isEmpty())
        assertTrue(projects.all.isEmpty())
        assertNull(projects.unfinished)
    }

    @Test fun aFetchCutShortIsRemovedAtTheNextStart() {
        projects.begin("Schule Süd")
        folder["Schule Süd/templates/x.png"] = "half"
        restart()
        transfer.clean()
        assertTrue(folder.content.isEmpty())
        projects.begin("Schule Süd")
        folder["Schule Süd/x.omap"] = "perhaps drawn on"
        transfer.clean()
        assertEquals("perhaps drawn on", folder["Schule Süd/x.omap"])
        assertNull(projects.unfinished)
    }

    @Test fun sendsOnlyWhatChangedWithItsBase() {
        val project = fetch()
        folder["Schule Süd/Schule Süd.omap"] = "drawn"
        folder["Schule Süd/track.gpx"] = "track"
        folder["Schule Süd/Schule Süd.omap.autosave"] = "auto"
        assertEquals(
            Status(unsent = listOf("Schule Süd.omap", "track.gpx"), others = listOf("Schule Süd.omap.autosave")),
            transfer.status(project),
        )
        assertEquals(listOf("ok"), transfer.send(share.desktop, project)!!.lines)
        assertEquals(setOf("Schule Süd.omap", "track.gpx", "return.json"), share.returned.keys)
        val header = JSONObject(share.returned.getValue("return.json"))
        assertEquals(1, header.getInt("protocol"))
        assertEquals(share.id, header.getString("project_id"))
        val bases = header.getJSONObject("bases")
        assertEquals(listOf("Schule Süd.omap"), bases.keys().asSequence().toList())
        assertEquals(sha("map 1".toByteArray()), bases.getString("Schule Süd.omap"))
        assertEquals(emptyList<String>(), transfer.status(projects.all.single()).unsent)
        assertNull(transfer.send(share.desktop, projects.all.single()))
    }

    @Test fun aSecondReturnOnTheSameDayStillFits() {
        fetch()
        for (state in listOf("drawn", "drawn more")) {
            folder["Schule Süd/Schule Süd.omap"] = state
            folder["Schule Süd/track.gpx"] = state
            transfer.send(share.desktop, projects.all.single())
            assertEquals(state, share.files.getValue("Schule Süd.omap").decodeToString())
            assertEquals(state, share.files.getValue("track.gpx").decodeToString())
        }
    }

    @Test fun aConflictKeepsTheOldBaseAndCountsAsSent() {
        val project = fetch()
        folder["Schule Süd/Schule Süd.omap"] = "drawn"
        share.files["Schule Süd.omap"] = "changed on the desktop".toByteArray()
        transfer.send(share.desktop, project)
        assertEquals("changed on the desktop", share.files.getValue("Schule Süd.omap").decodeToString())
        val state =
            projects.all
                .single()
                .files
                .getValue("Schule Süd.omap")
        assertEquals(FileState(sha("map 1".toByteArray()), sha("drawn".toByteArray())), state)
        assertTrue(transfer.status(projects.all.single()).deletable)
    }

    @Test fun withoutAnAnswerFilesStayUnsentAndTheNextReturnFits() {
        val project = fetch()
        folder["Schule Süd/Schule Süd.omap"] = "drawn"
        share.instead = mapOf("/return" to (500 to """{"code":"failed","error":"no space"}""".toByteArray()))
        assertEquals(Problem.REFUSED, problem { transfer.send(share.desktop, project) })
        assertEquals(listOf("Schule Süd.omap"), transfer.status(projects.all.single()).unsent)
        share.instead = mapOf("/return" to null)
        assertThrows(TransferException::class.java) { transfer.send(share.desktop, project) }
        assertEquals(listOf("Schule Süd.omap"), transfer.status(projects.all.single()).unsent)
        assertFalse(temporary.root.resolve("return.zip").exists())
    }

    @Test fun aWaitingReturnCountsAsSentAndItsBaseFollows() {
        val project = fetch()
        folder["Schule Süd/Schule Süd.omap"] = "drawn"
        share.instead = mapOf("/return" to (202 to """{"state":"waiting","lines":["later"]}""".toByteArray()))
        assertTrue(transfer.send(share.desktop, project)!!.waiting)
        assertEquals(emptyList<String>(), transfer.status(projects.all.single()).unsent)
        share.instead = emptyMap()
        share.files["Schule Süd.omap"] = "drawn".toByteArray()
        folder["Schule Süd/Schule Süd.omap"] = "drawn more"
        transfer.send(share.desktop, projects.all.single())
        assertEquals("drawn more", share.files.getValue("Schule Süd.omap").decodeToString())
    }

    @Test fun anotherProjectIsNotTouched() {
        val project = fetch()
        folder["Schule Süd/Schule Süd.omap"] = "drawn"
        share.id = "b".repeat(32)
        assertEquals(Problem.OTHER_PROJECT, problem { transfer.send(share.desktop, project) })
        assertTrue("/return" !in share.asked)
    }

    @Test fun deletesOnlyWhatIsSafeOnTheDesktop() {
        val project = fetch()
        folder["Schule Süd/Schule Süd.omap"] = "drawn"
        assertFalse(transfer.delete(project))
        folder["Schule Süd/Schule Süd.omap"] = "map 1"
        folder["Schule Süd/photo.heic"] = "photo"
        assertFalse(transfer.delete(project))
        folder.content.remove("Schule Süd/photo.heic")
        assertTrue(transfer.delete(project))
        assertTrue(folder.content.isEmpty())
        assertTrue(projects.all.isEmpty())
    }

    @Test fun aFolderThatIsGoneIsForgotten() {
        val project = fetch()
        folder.content.clear()
        assertTrue(transfer.status(project).missing)
        assertTrue(transfer.delete(project))
        assertTrue(projects.all.isEmpty())
    }

    @Test fun aWithdrawnFolderSaysSo() {
        folder.granted = false
        assertEquals(Problem.NOT_GRANTED, problem { fetch() })
    }

    @Test fun anUnreadableStateIsKeptAside() {
        temporary.root.resolve("projects.json").writeText("{")
        restart()
        assertTrue(projects.all.isEmpty())
        assertEquals("{", temporary.root.resolve("projects.json.unreadable").readText())
    }
}
