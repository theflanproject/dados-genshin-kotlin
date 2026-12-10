package com.flandemoras.dadosgenshin

import androidx.compose.ui.geometry.Rect
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TrayTest {
    @Test
    fun bagAndReserveUseCenteredRows() {
        val dice = dice(12, Zone.ROLL) + dice(8, Zone.KEEP)
        val bag = Tray(Rect(0f, 0f, 349f, 425f), Zone.ROLL, 42f)
        val reserve = Tray(Rect(0f, 439f, 349f, 630f), Zone.KEEP, 42f)

        assertRows(bag, dice, listOf(4, 4, 4))
        assertRows(reserve, dice, listOf(5, 3))
    }

    @Test
    fun narrowTraysKeepColumnsAndASwipeMargin() {
        for ((zone, columns) in listOf(Zone.ROLL to 4, Zone.KEEP to 5)) {
            val tray = Tray(Rect(10f, 0f, 130f, 75f), zone, 42f)
            val dice = dice(columns * 4, zone)
            val bottom = tray.minimumScroll(dice.size)
            assertTrue(bottom < 0f)
            assertEquals(0f, tray.minimumScroll(0), 0f)
            val placed = tray.place(dice, bottom - 100f)
            assertTrue(placed.all {
                it.bounds.left > tray.viewport.left && it.bounds.right < tray.viewport.right
            })
            assertEquals(tray.viewport.bottom - 8f, placed.last().bounds.bottom, .01f)
            assertEquals(columns, placed.count { it.center.y == placed.last().center.y })
        }
    }

    private fun assertRows(tray: Tray, dice: List<Die>, expected: List<Int>) {
        val placed = tray.place(dice, 0f)
        val rows = placed.groupBy { it.center.y }.values
        assertEquals(expected, rows.map { it.size })
        assertEquals(0f, tray.minimumScroll(placed.size), 0f)
        for (row in rows) {
            assertEquals(tray.viewport.center.x, (row.first().center.x + row.last().center.x) / 2, .01f)
        }
        assertTrue(placed.all {
            it.bounds.left > tray.viewport.left && it.bounds.right < tray.viewport.right &&
                it.bounds.top > tray.viewport.top && it.bounds.bottom < tray.viewport.bottom
        })
    }

    private fun dice(count: Int, zone: Zone): List<Die> =
        List(count) { Die(it, zone = zone, angle = 0) }
}
