package com.flandemoras.dadosgenshin

import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import kotlin.math.min

private const val WIDTH = 1080f
private const val HEIGHT = 2400f
private const val DIE_SIZE = 235f
private const val DRAG_DISTANCE = 10f
private const val PREVIEW_MS = 167L
private const val CLEAR_MS = 333L
private const val SHAKE_MS = 200L
private val rollButton = Rect(420f, 2080f, 651f, 2307f)
private val addButton = Rect(748f, 2079f, 981f, 2310f)
private val removeButton = Rect(96f, 2080f, 325f, 2308f)

private fun Zone.dropArea() = when (this) {
    Zone.ROLL -> Rect(90f, 220f, 970f, 1220f)
    Zone.KEEP -> Rect(90f, 1460f, 970f, 2060f)
}

private fun Zone.viewport() = when (this) {
    Zone.ROLL -> Rect(48f, 154f, 1032f, 1300f)
    Zone.KEEP -> Rect(48f, 1380f, 1032f, 1984f)
}

private fun Zone.minimumScroll(count: Int): Float {
    val bottomAtTop = dropArea().top + (((count + 2) / 3) - 1) * 250f + DIE_SIZE / 2
    return min(0f, viewport().bottom - bottomAtTop - 8f)
}

private data class PlacedDie(val die: Die, val center: Offset) {
    val bounds get() = Rect(center.x - DIE_SIZE / 2, center.y - DIE_SIZE / 2,
        center.x + DIE_SIZE / 2, center.y + DIE_SIZE / 2)
}

private fun Zone.place(dice: List<Die>, scroll: Float): List<PlacedDie> {
    val group = dice.filter { it.zone == this }
    val area = dropArea()
    val rows = (group.size + 2) / 3
    val top = area.top + ((area.height - rows * 250f) / 2).coerceAtLeast(0f)
    return group.mapIndexed { index, die ->
        val row = index / 3
        val items = min(3, group.size - row * 3)
        val left = area.center.x - (items - 1) * 145f + (row % 2) * 43.5f
        PlacedDie(die, Offset(left + index % 3 * 290f, top + row * 250f + scroll))
    }
}

private val faceImages = mapOf(
    Face.ANEMO to R.drawable.spr_die_anemo, Face.CRYO to R.drawable.spr_die_cryo,
    Face.DENDRO to R.drawable.spr_die_dendro, Face.ELECTRO to R.drawable.spr_die_electro,
    Face.GEO to R.drawable.spr_die_geo, Face.HYDRO to R.drawable.spr_die_hydro,
    Face.PYRO to R.drawable.spr_die_pyro, Face.OMNI to R.drawable.spr_die_omni
)

@Composable
fun DiceScreen(board: Board, onBoard: (Board) -> Unit, audio: DiceAudio) {
    val current by rememberUpdatedState(board)
    val update by rememberUpdatedState(onBoard)
    val scroll = remember { mutableStateMapOf(Zone.ROLL to 0f, Zone.KEEP to 0f) }
    var moving by remember { mutableStateOf<PlacedDie?>(null) }
    var preview by remember { mutableStateOf(false) }
    var shaking by remember { mutableStateOf(false) }

    fun remove(held: Boolean) {
        update(current.remove(held))
        audio.play(if (held) DiceSound.REMOVE else DiceSound.BUTTON)
    }
    fun add() {
        update(current.add())
        audio.play(DiceSound.BUTTON)
    }
    fun roll() {
        update(current.roll())
        audio.play(DiceSound.ROLL)
    }
    fun tap(die: Die) {
        update(current.tap(die.id))
        audio.play(DiceSound.FACE)
    }
    fun positioned(zone: Zone): List<PlacedDie> {
        val count = current.dice.count { it.zone == zone }
        return zone.place(current.dice, scroll.getValue(zone).coerceIn(zone.minimumScroll(count), 0f))
    }

    SideEffect {
        for (zone in Zone.entries) {
            val minimum = zone.minimumScroll(board.dice.count { it.zone == zone })
            if (scroll.getValue(zone) < minimum) scroll[zone] = minimum
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val unit = minOf(maxWidth / WIDTH, maxHeight / HEIGHT)
        Box(
            Modifier.size(unit * WIDTH, unit * HEIGHT).clipToBounds().pointerInput(audio) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    val pixelsPerRoomUnit = size.width / WIDTH
                    val start = down.position / pixelsPerRoomUnit
                    val die = Zone.entries.asReversed().firstNotNullOfOrNull { zone ->
                        if (start in zone.viewport()) positioned(zone).lastOrNull { start in it.bounds }
                        else null
                    }
                    val scrollZone = Zone.entries.firstOrNull { start in it.viewport() }
                    val scrollOrigin = scrollZone?.let { scroll.getValue(it) } ?: 0f
                    val removing = die == null && start in removeButton
                    if (die == null && start in addButton) add()
                    if (die == null && start in rollButton) roll()
                    var dragged = false
                    down.consume()
                    try {
                        while (true) {
                            val delay = when {
                                die != null && !preview -> PREVIEW_MS
                                removing && !shaking -> SHAKE_MS
                                else -> null
                            }
                            val event = if (delay == null) awaitPointerEvent()
                            else {
                                val elapsed = android.os.SystemClock.uptimeMillis() - down.uptimeMillis
                                val remaining = delay - elapsed
                                if (remaining <= 0) null else withTimeoutOrNull(remaining) { awaitPointerEvent() }
                            }
                            if (event == null) {
                                if (die != null) preview = true
                                if (removing) shaking = true
                                continue
                            }
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (change.isConsumed) break
                            val point = change.position / pixelsPerRoomUnit
                            val delta = point - start
                            if (die != null && (dragged || delta.getDistance() > DRAG_DISTANCE)) {
                                dragged = true
                                moving = die.copy(center = die.center + delta)
                            } else if (die == null && scrollZone != null) {
                                val count = current.dice.count { it.zone == scrollZone }
                                scroll[scrollZone] = (scrollOrigin + delta.y)
                                    .coerceIn(scrollZone.minimumScroll(count), 0f)
                            }
                            change.consume()
                            if (!change.pressed) {
                                if (removing && point in removeButton) {
                                    remove(change.uptimeMillis - down.uptimeMillis >= CLEAR_MS)
                                }
                                if (die != null) {
                                    if (dragged) {
                                        val center = die.center + delta
                                        val zone = when {
                                            center in rollButton -> null
                                            center in Zone.KEEP.dropArea() -> Zone.KEEP
                                            else -> Zone.ROLL
                                        }
                                        update(current.drop(die.die.id, zone))
                                        audio.play(if (zone == null) DiceSound.REMOVE else DiceSound.FACE)
                                    } else {
                                        tap(die.die)
                                    }
                                }
                                break
                            }
                        }
                    } finally {
                        moving = null
                        preview = false
                        shaking = false
                    }
                }
            }
        ) {
            Sprite(R.drawable.bg_die, unit, Rect(0f, 0f, WIDTH, 1322f))
            Sprite(R.drawable.bg_keep, unit, Rect(0f, 1312f, WIDTH, 1992f))
            Sprite(R.drawable.bg_buttons, unit, Rect(0f, 1984f, WIDTH, HEIGHT))
            Sprite(R.drawable.spr_gui, unit, Rect(0f, 0f, WIDTH, HEIGHT))

            for (zone in Zone.entries) {
                val viewport = zone.viewport()
                val active = positioned(zone)
                Text(
                    "${zone.label} · ${active.size}",
                    Modifier.offset(unit * 86f, unit * (viewport.top - 62f)),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xffffe1a1),
                    fontSize = 15.sp
                )
                Box(roomRect(unit, viewport).clipToBounds()) {
                    for (placed in active) {
                        if (placed.die.id == moving?.die?.id) continue
                        val local = placed.bounds.translate(-viewport.topLeft)
                        if (!local.overlaps(Rect(Offset.Zero, viewport.size))) continue
                        DieSprite(placed.die, unit, local) { tap(placed.die) }
                    }
                }
            }
            Sprite(
                if (preview) R.drawable.spr_play_x else R.drawable.spr_play,
                unit, rollButton, label = if (preview) "Soltar para borrar" else "Tirar dados",
                alpha = if (preview && moving?.center?.let { it in rollButton } != true) .85f else 1f,
                action = ::roll
            )
            Sprite(R.drawable.spr_add, unit, addButton, label = "Añadir dado", action = ::add)
            val shakeOffset = if (shaking) rememberShake() else 0f
            Sprite(R.drawable.spr_remove, unit, removeButton.translate(Offset(shakeOffset, 0f)),
                label = "Quitar dado", action = { remove(false) }, longAction = { remove(true) })
            moving?.let { DieSprite(it.die, unit, it.bounds) }
        }
    }
}

@Composable
private fun rememberShake(): Float {
    var shift by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        val start = withFrameMillis { it }
        while (true) {
            withFrameMillis { shift = (kotlin.math.sin((it - start) * .3) * 4).toFloat() }
        }
    }
    return shift
}

@Composable
private fun DieSprite(die: Die, unit: Dp, bounds: Rect, action: (() -> Unit)? = null) {
    Sprite(faceImages.getValue(die.face), unit, bounds, label = "${die.zone.label}, ${die.face.label}",
        angle = die.angle.toFloat(), action = action)
}

private fun roomRect(unit: Dp, bounds: Rect): Modifier =
    Modifier.offset(unit * bounds.left, unit * bounds.top).size(unit * bounds.width, unit * bounds.height)

@Composable
private fun Sprite(
    resource: Int, unit: Dp, bounds: Rect, label: String? = null,
    angle: Float = 0f, alpha: Float = 1f,
    action: (() -> Unit)? = null, longAction: (() -> Unit)? = null
) {
    Image(
        painterResource(resource), null,
        roomRect(unit, bounds).semantics {
            if (label != null) contentDescription = label
            if (action != null) {
                role = Role.Button
                onClick { action(); true }
            }
            if (longAction != null) onLongClick("Borrar todos los dados") { longAction(); true }
        }.rotate(-angle),
        contentScale = ContentScale.FillBounds, alpha = alpha
    )
}
