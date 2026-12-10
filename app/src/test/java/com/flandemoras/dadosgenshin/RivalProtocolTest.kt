package com.flandemoras.dadosgenshin

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.EOFException
import java.io.IOException
import kotlin.random.Random
import org.junit.Assert.*
import org.junit.Test

class RivalProtocolTest {
    @Test fun wireContainsOnlyVersionAndTwoCounts() {
        val counts = RivalCounts(4, 2)
        val bytes = frame(counts)
        assertArrayEquals(byteArrayOf(1, 0, 0, 0, 4, 0, 0, 0, 2), bytes)
        assertEquals(counts, read(bytes))
    }

    @Test fun readsConsecutiveSnapshotsAndHandlesDisconnect() {
        val input = DataInputStream(ByteArrayInputStream(frame(RivalCounts(0, 1)) + frame(RivalCounts(1, 0))))
        assertEquals(RivalCounts(0, 1), RivalProtocol.LEGACY.read(input).counts)
        assertEquals(RivalCounts(1, 0), RivalProtocol.LEGACY.read(input).counts)
        assertThrows(EOFException::class.java) { RivalProtocol.LEGACY.read(input).counts }
    }

    @Test fun rejectsMalformedFramesWithoutAllocatingFromPeerValues() {
        val valid = frame(RivalCounts(3, 1))
        assertThrows(IOException::class.java) { read(valid.clone().apply { this[0] = 99 }) }
        assertThrows(EOFException::class.java) { read(valid.copyOf(8)) }
        assertThrows(IOException::class.java) { read(valid.clone().apply { this[1] = -1 }) }
        val overflow = ByteArrayOutputStream().also {
            val output = DataOutputStream(it)
            output.writeByte(1)
            output.writeInt(Int.MAX_VALUE)
            output.writeInt(1)
        }
        assertThrows(IOException::class.java) { read(overflow.toByteArray()) }
    }

    @Test fun projectionIgnoresFacesAnglesAndOrderAndTracksCommittedZoneChanges() {
        val board = Board().add().add().drop(1, Zone.KEEP)
        val counts = board.rivalCounts()
        assertEquals(RivalCounts(1, 1), counts)
        val altered = board.roll(Random(3)).tap(1)
        val reordered = altered.copy(dice = altered.dice.reversed())
        assertNotEquals(board, reordered)
        assertArrayEquals(frame(counts), frame(reordered.rivalCounts()))
        assertEquals(RivalCounts(0, 2), board.moveAll(Zone.ROLL).rivalCounts())
        assertEquals(RivalCounts(2, 0), board.drop(1, Zone.ROLL).rivalCounts())
        assertEquals(RivalCounts(0, 1), board.remove(held = false).rivalCounts())
        assertEquals(RivalCounts(0, 0), board.remove(held = true).rivalCounts())
    }

    @Test fun profileFramesExchangeInitialUpdatesAndAnonymousResetInBothDirections() {
        val host = RivalSnapshot(RivalCounts(4, 1), PlayerProfile("Lú 🌙", ProfileColor.LILAC))
        val guest = RivalSnapshot(RivalCounts(1, 3), PlayerProfile("蘭", ProfileColor.AQUA))
        val renamed = host.copy(profile = PlayerProfile("Alicia", host.profile.color))
        val recolored = guest.copy(profile = PlayerProfile(guest.profile.name, ProfileColor.GOLD))
        val movedDice = renamed.copy(counts = RivalCounts(2, 3))
        val anonymous = recolored.copy(profile = PlayerProfile())
        val hostFrames = profileFrames(host, renamed, movedDice)
        val guestFrames = profileFrames(guest, recolored, anonymous)
        assertArrayEquals(
            byteArrayOf(2, 0, 0, 0, 1, 0, 0, 0, 3, 2, 3) + "蘭".toByteArray(),
            profileFrames(guest)
        )
        for ((bytes, expected) in listOf(
            hostFrames to listOf(host, renamed, movedDice),
            guestFrames to listOf(guest, recolored, anonymous)
        )) {
            val input = DataInputStream(ByteArrayInputStream(bytes))
            for (snapshot in expected) assertEquals(snapshot, RivalProtocol.PROFILE.read(input))
            assertThrows(EOFException::class.java) { RivalProtocol.PROFILE.read(input) }
        }
    }

    @Test fun rejectsTruncatedOversizedAndMalformedProfileFrames() {
        val bytes = profileFrames(RivalSnapshot(RivalCounts(3, 1), PlayerProfile("Luz")))
        fun readProfile(frame: ByteArray) = RivalProtocol.PROFILE.read(DataInputStream(ByteArrayInputStream(frame)))
        assertThrows(EOFException::class.java) { readProfile(bytes.copyOf(bytes.size - 1)) }
        assertThrows(IOException::class.java) { readProfile(bytes.clone().apply { this[10] = 193.toByte() }) }
        assertThrows(IOException::class.java) { readProfile(bytes.clone().apply { this[11] = 0xC0.toByte() }) }
        assertThrows(IOException::class.java) { readProfile(frame(RivalCounts(0, 1))) }
        assertEquals(ProfileColor.IVORY, readProfile(bytes.clone().apply { this[9] = 99 }).profile.color)
    }

    @Test fun nicknameNormalizationKeepsGraphemesAndRemovesInvisibleControls() {
        val family = "👩‍👩‍👧‍👦"
        assertEquals("Áda $family", PlayerProfile(" A\u0301da\u202e $family\u0000 ").name)
        assertEquals("Rival", PlayerProfile("\u200d\u2066\u0301").label)
        assertEquals("𐐀".repeat(24), PlayerProfile("𐐀".repeat(25)).name)
        assertEquals(family.repeat(7), PlayerProfile(family.repeat(20)).name)
    }

    private fun profileFrames(vararg snapshots: RivalSnapshot): ByteArray = ByteArrayOutputStream().also {
        val output = DataOutputStream(it)
        for (snapshot in snapshots) RivalProtocol.PROFILE.write(output, snapshot)
    }.toByteArray()

    private fun frame(counts: RivalCounts): ByteArray = ByteArrayOutputStream().also {
        RivalProtocol.LEGACY.write(DataOutputStream(it), RivalSnapshot(counts, PlayerProfile("Privado", ProfileColor.PINK)))
    }.toByteArray()

    private fun read(bytes: ByteArray): RivalCounts =
        RivalProtocol.LEGACY.read(DataInputStream(ByteArrayInputStream(bytes))).counts
}
