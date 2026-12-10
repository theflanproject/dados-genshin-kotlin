package com.flandemoras.dadosgenshin

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private const val PREVIEW_MS = 167L
private const val CLEAR_MS = 333L
private const val GAP = 14f
private const val CONTROLS_HEIGHT = 52f

private data class PlacedDie(val die: Die, val center: Offset, val edge: Float) {
    val bounds get() = Rect(center.x - edge / 2, center.y - edge / 2,
        center.x + edge / 2, center.y + edge / 2)
}

private class Tray(val area: Rect, val zone: Zone, headerHeight: Float) {
    val viewport = Rect(area.left, (area.top + headerHeight).coerceAtMost(area.bottom), area.right, area.bottom)
    private val edge = (area.width / 4.5f).coerceIn(48f, if (zone == Zone.ROLL) 76f else 62f)
    private val pitch = edge + 8f

    fun minimumScroll(count: Int): Float =
        (viewport.height - ((count + 2) / 3) * pitch - 8f).coerceAtMost(0f)

    fun place(dice: List<Die>, scroll: Float): List<PlacedDie> {
        val group = dice.filter { it.zone == zone }
        val displacement = scroll.coerceIn(minimumScroll(group.size), 0f)
        if (zone == Zone.ROLL && group.size <= 6 && viewport.height >= pitch * 2.5f) {
            val spread = (area.width * .32f).coerceAtMost(pitch * 1.6f)
            val center = viewport.center
            val points = when (group.size) {
                1 -> listOf(Offset(0f, -pitch))
                2 -> listOf(Offset(-spread, 0f), Offset(spread, 0f))
                else -> listOf(
                    Offset(-spread, -pitch * .75f), Offset(0f, -pitch * 1.02f),
                    Offset(spread, -pitch * .57f), Offset(-spread * .68f, pitch * .73f),
                    Offset(spread * .62f, pitch * .91f), Offset(0f, 0f)
                )
            }
            return group.mapIndexed { i, die -> PlacedDie(die, center + points[i], edge) }
        }
        val rows = (group.size + 2) / 3
        val top = viewport.top + ((viewport.height - rows * pitch) / 2).coerceAtLeast(4f)
        return group.mapIndexed { i, die ->
            val items = minOf(3, group.size - (i / 3) * 3)
            val x = area.center.x + (i % 3 - (items - 1) / 2f) * pitch
            PlacedDie(die, Offset(x, top + pitch * (i / 3 + .5f) + displacement), edge)
        }
    }
}

@Composable
fun DiceScreen(board: Board, onBoard: (Board) -> Unit, audio: DiceAudio) {
    val current by rememberUpdatedState(board)
    val update by rememberUpdatedState(onBoard)
    val scroll = remember { mutableStateMapOf(Zone.ROLL to 0f, Zone.KEEP to 0f) }
    var moving by remember { mutableStateOf<PlacedDie?>(null) }
    var preview by remember { mutableStateOf(false) }
    var clearing by remember { mutableStateOf(false) }

    fun remove(all: Boolean) {
        update(current.remove(all))
        audio.play(if (all) DiceSound.REMOVE else DiceSound.BUTTON)
    }
    fun add() {
        update(current.add())
        audio.play(DiceSound.BUTTON)
    }
    fun rollDice() {
        update(current.roll())
        audio.play(DiceSound.ROLL)
    }
    fun tap(die: Die) {
        update(current.tap(die.id))
        audio.play(DiceSound.FACE)
    }
    fun drop(die: Die, zone: Zone?) {
        update(current.drop(die.id, zone))
        audio.play(if (zone == null) DiceSound.REMOVE else DiceSound.FACE)
    }

    BoxWithConstraints(Modifier.fillMaxSize().padding(horizontal = 22.dp).padding(top = 18.dp, bottom = 20.dp)) {
        val width = maxWidth.value
        val height = maxHeight.value
        val density = LocalDensity.current
        val pixelsPerDp = density.density
        val headerHeight = with(density) { 18.sp.toDp().value } + 24f
        val controlsTop = (height - CONTROLS_HEIGHT).coerceAtLeast(0f)
        val sideBySide = height < 360f && width >= 450f
        val trayBottom = (controlsTop - GAP).coerceAtLeast(0f)
        val stackedHeight = (trayBottom - GAP).coerceAtLeast(0f)
        val minimumTray = minOf(headerHeight + 60f, stackedHeight / 2)
        val rollHeight = (stackedHeight * .70f).coerceIn(minimumTray, stackedHeight - minimumTray)
        val split = (width - GAP) * .62f
        val rollArea = if (sideBySide) Rect(0f, 0f, split, trayBottom)
            else Rect(0f, 0f, width, rollHeight)
        val keepArea = if (sideBySide) Rect(split + GAP, 0f, width, trayBottom)
            else Rect(0f, minOf(rollHeight + GAP, trayBottom), width, trayBottom)
        val roll = Tray(rollArea, Zone.ROLL, headerHeight)
        val keep = Tray(keepArea, Zone.KEEP, headerHeight)
        val trays = listOf(roll, keep)
        val rollButton = Rect(62f, controlsTop, width - 62f, controlsTop + CONTROLS_HEIGHT)
        val minus = Rect(0f, controlsTop, 52f, controlsTop + CONTROLS_HEIGHT)
        val plus = Rect(width - 52f, controlsTop, width, controlsTop + CONTROLS_HEIGHT)

        fun scrollTray(tray: Tray, delta: Float): Boolean {
            val before = scroll.getValue(tray.zone)
            val count = current.dice.count { it.zone == tray.zone }
            val after = (before + delta).coerceIn(tray.minimumScroll(count), 0f)
            scroll[tray.zone] = after
            return after != before
        }
        SideEffect {
            for (tray in trays) scrollTray(tray, 0f)
        }

        Box(Modifier.fillMaxSize().pointerInput(width, height, headerHeight, pixelsPerDp, audio) {
            awaitEachGesture {
                val down = awaitFirstDown()
                val start = down.position / pixelsPerDp
                val tray = trays.firstOrNull { start in it.viewport }
                val placed = tray?.place(current.dice, scroll.getValue(tray.zone))
                    ?.lastOrNull { start in it.bounds }
                val removing = start in minus
                val insideRoll = start in rollButton
                val adding = start in plus
                if (tray == null && !removing && !insideRoll && !adding) return@awaitEachGesture
                down.consume()
                var dragged = false
                var previous = start
                val hold = when {
                    placed != null -> PREVIEW_MS
                    removing -> CLEAR_MS
                    else -> null
                }
                try {
                    while (true) {
                        val event = if (hold != null && !preview && !clearing) {
                            val elapsed = android.os.SystemClock.uptimeMillis() - down.uptimeMillis
                            val remaining = hold - elapsed
                            if (remaining <= 0) null else withTimeoutOrNull(remaining) { awaitPointerEvent() }
                        } else awaitPointerEvent()
                        if (event == null) {
                            preview = placed != null
                            clearing = removing
                            continue
                        }
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (change.isConsumed) break
                        val point = change.position / pixelsPerDp
                        val delta = point - start
                        dragged = dragged || delta.getDistance() >= viewConfiguration.touchSlop / pixelsPerDp
                        if (dragged && placed != null) {
                            moving = placed.copy(center = placed.center + delta)
                            preview = true
                        } else if (dragged && tray != null) {
                            scrollTray(tray, point.y - previous.y)
                        }
                        previous = point
                        change.consume()
                        if (change.pressed) continue

                        when {
                            placed != null && dragged -> {
                                val center = placed.center + delta
                                val destination = when {
                                    point in rollButton || center in rollButton -> null
                                    point in keep.area || center in keep.area -> Zone.KEEP
                                    else -> Zone.ROLL
                                }
                                drop(placed.die, destination)
                            }
                            placed != null -> tap(placed.die)
                            removing && point in minus -> remove(change.uptimeMillis - down.uptimeMillis >= CLEAR_MS)
                            adding && point in plus -> add()
                            insideRoll && point in rollButton -> rollDice()
                        }
                        break
                    }
                } finally {
                    moving = null
                    preview = false
                    clearing = false
                }
            }
        }) {
            for (tray in trays) {
                val active = tray.place(board.dice, scroll.getValue(tray.zone))
                val isRoll = tray.zone == Zone.ROLL
                val brush = if (isRoll) Brush.radialGradient(
                    listOf(Color(0xff373c6d), Color(0xff252a53), Color(0xff1c2040))
                ) else Panel
                Box(tray.area.asModifier().framed(brush, radius = 22)) {
                    if (isRoll) {
                        Box(Modifier.fillMaxSize().padding(5.dp)
                            .border(1.dp, Color(0xff454b77), RoundedCornerShape(18.dp)))
                    }
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 17.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Glyph(if (isRoll) R.drawable.control_dice else R.drawable.control_reserve,
                            Modifier.size(19.dp), if (isRoll) Lavender else Face.ANEMO.tint)
                        Spacer(Modifier.width(8.dp))
                        Text(tray.zone.label, Modifier.weight(1f), fontFamily = Serif, fontSize = 18.sp)
                        Text(active.size.toString(), Modifier.background(Color(0xff44496f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 3.dp),
                            style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                }
                Box(
                    tray.viewport.asModifier().clipToBounds().semantics {
                        if (tray.minimumScroll(active.size) < 0f) {
                            verticalScrollAxisRange = ScrollAxisRange(
                                value = { -scroll.getValue(tray.zone) },
                                maxValue = { -tray.minimumScroll(active.size) }
                            )
                            scrollBy { _, y -> scrollTray(tray, -y) }
                        }
                    },
                    contentAlignment = Alignment.TopStart
                ) {
                    if (isRoll) {
                        Dial(Modifier.align(Alignment.Center).fillMaxSize(.79f).aspectRatio(1f))
                    }
                    for (item in active) {
                        if (item.die.id == moving?.die?.id || !item.bounds.overlaps(tray.viewport)) continue
                        val die = item.die
                        DieImage(item, item.bounds.translate(-tray.viewport.topLeft).asModifier().semantics {
                            contentDescription = "${die.zone.label}, ${die.face.label}"
                            role = Role.Button
                            onClick("Cambiar cara") { tap(die); true }
                            customActions = listOf(
                                CustomAccessibilityAction(
                                    if (isRoll) "Mover a reserva" else "Mover a tirada"
                                ) { drop(die, if (isRoll) Zone.KEEP else Zone.ROLL); true },
                                CustomAccessibilityAction("Borrar dado") { drop(die, null); true }
                            )
                        })
                    }
                }
            }
            Box(minus.asModifier().framed(stroke = if (clearing) Gold else Rim, radius = 13)
                .semantics {
                    role = Role.Button
                    contentDescription = "Quitar dado"
                    onClick { remove(false); true }
                    onLongClick("Borrar todos los dados") { remove(true); true }
                }, contentAlignment = Alignment.Center) {
                Glyph(if (clearing) R.drawable.control_close else R.drawable.control_minus)
            }
            Box(rollButton.asModifier().framed(Gilt, Gold, 13).semantics {
                role = Role.Button
                contentDescription = if (preview) "Soltar para borrar" else "Tirar dados"
                onClick { rollDice(); true }
            }, contentAlignment = Alignment.Center) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Glyph(if (preview) R.drawable.control_close else R.drawable.control_roll,
                        Modifier.size(19.dp), Ink)
                    Text(if (preview) "Borrar" else "Tirar", color = Ink,
                        style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                }
            }
            Box(plus.asModifier().framed(radius = 13).semantics {
                role = Role.Button
                contentDescription = "Añadir dado"
                onClick { add(); true }
            }, contentAlignment = Alignment.Center) { Glyph(R.drawable.control_plus) }
            moving?.let { DieImage(it, it.bounds.asModifier()) }
        }
    }
}

private fun Rect.asModifier(): Modifier =
    Modifier.offset(left.dp, top.dp).size(width.dp, height.dp)

@Composable
private fun DieImage(placed: PlacedDie, modifier: Modifier) {
    Box(modifier, contentAlignment = Alignment.Center) {
        Image(painterResource(placed.die.face.dieImage), null,
            Modifier.fillMaxSize().rotate(-placed.die.angle * .25f))
    }
}
