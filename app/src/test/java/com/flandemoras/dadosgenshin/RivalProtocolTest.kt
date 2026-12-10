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
        assertEquals(RivalCounts(0, 1), RivalProtocol.read(input))
        assertEquals(RivalCounts(1, 0), RivalProtocol.read(input))
        assertThrows(EOFException::class.java) { RivalProtocol.read(input) }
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

    private fun frame(counts: RivalCounts): ByteArray = ByteArrayOutputStream().also {
        RivalProtocol.write(DataOutputStream(it), counts)
    }.toByteArray()

    private fun read(bytes: ByteArray): RivalCounts =
        RivalProtocol.read(DataInputStream(ByteArrayInputStream(bytes)))
}
