package com.flandemoras.dadosgenshin

import java.io.File
import kotlin.random.Random
import org.junit.Assert.*
import org.junit.Test

class GameTest {
    @Test fun rollLeavesReserveIntactAndCanReachEightFaces() {
        val start = Board().add(Random(1)).add(Random(2)).tap(0).drop(0, Zone.KEEP)
        val reserved = start.dice.first()
        val random = Random(8)
        val observed = List(300) {
            val rolled = start.roll(random)
            assertEquals(reserved, rolled.dice.first())
            rolled.dice.last().face
        }
        assertEquals(Face.entries.toSet(), observed.toSet())
    }

    @Test fun addTapMoveAndRemoveRespectZones() {
        val start = Board().add().add().add()
        assertTrue(start.dice.all { it.face == Face.OMNI && it.zone == Zone.ROLL })
        val board = start.tap(2).drop(2, Zone.KEEP)
        assertEquals(Face.ANEMO, board.dice.last().face)
        assertEquals(listOf(0, 2), board.remove(false).dice.map(Die::id))
        val onlyReserve = board.remove(false).remove(false)
        assertEquals(onlyReserve, onlyReserve.remove(false))
        assertTrue(board.remove(true).dice.isEmpty())
        assertEquals(listOf(0, 1), board.drop(2, null).dice.map(Die::id))
        assertEquals(Zone.ROLL, board.drop(2, Zone.ROLL).dice.last().zone)
    }

    @Test fun bulkMoveAppendsToDestinationAndPreservesEveryDie() {
        val existing = listOf(Die(7, Face.CRYO, Zone.KEEP, 10), Die(9, Face.PYRO, Zone.KEEP, 3))
        val moving = listOf(Die(8, Face.PYRO, Zone.ROLL, 3), Die(10, Face.PYRO, Zone.ROLL, 3))
        val start = Board(listOf(existing[0], moving[0], existing[1], moving[1]), nextId = 11)
        val kept = start.moveAll(Zone.ROLL)
        assertEquals(existing + moving.map { it.copy(zone = Zone.KEEP) }, kept.dice)
        assertEquals(11, kept.nextId)
        assertSame(kept, kept.moveAll(Zone.ROLL))
        val returned = kept.moveAll(Zone.KEEP)
        assertEquals(kept.dice.map { it.copy(zone = Zone.ROLL) }, returned.dice)
        assertSame(returned, returned.moveAll(Zone.KEEP))
    }

    @Test fun catalogDrawsOnlyThreeDistinctCommonFoodsWithLocalCards() {
        val directory = File("src/main/assets")
        val catalog = File(directory, "foods.tsv").readLines().map {
            val (id, name) = it.split('\t')
            Food(id.toInt(), name)
        }
        assertEquals((333001..333020).toSet() + (333027..333031).toSet(), catalog.map(Food::id).toSet())
        assertEquals(25, catalog.size)
        assertTrue(catalog.all { File(directory, "food/${it.id}.webp").isFile })
        val random = Random(3)
        repeat(200) {
            val draw = drawFoods(catalog, random)
            assertEquals(3, draw.size)
            assertEquals(3, draw.map(Food::id).distinct().size)
            assertTrue(draw.all { it in catalog })
        }
    }
}
