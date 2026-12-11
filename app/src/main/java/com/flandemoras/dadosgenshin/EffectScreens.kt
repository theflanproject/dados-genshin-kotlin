package com.flandemoras.dadosgenshin

import androidx.compose.ui.res.stringResource
import android.graphics.BitmapFactory
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlin.math.roundToInt

@Composable
internal fun EffectList(catalog: EffectCatalog, onEffect: (Int) -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    val visible = catalog.effects.values.filter { effect ->
        val card = catalog.cards.getValue(effect.id)
        matchesTitle(query, effect.title, card.name, card.english)
    }
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth().padding(vertical = 10.dp),
            label = { Text(stringResource(R.string.effect_search)) }, singleLine = true)
        if (visible.isEmpty()) Text(stringResource(R.string.effect_no_matches), color = Muted)
        LazyVerticalGrid(GridCells.Adaptive(100.dp), Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(visible, key = { it.id }) { effect ->
                EffectTile(catalog.cards.getValue(effect.id), effect.title,
                    Modifier.clickable(role = Role.Button) { onEffect(effect.id) })
            }
        }
    }
}

@Composable
private fun CardImage(path: String, description: String?, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val image = remember(context, path) {
        context.assets.open("selector/$path").use { BitmapFactory.decodeStream(it).asImageBitmap() }
    }
    Image(image, description, modifier)
}

@Composable
private fun EffectTile(card: EffectCard, title: String? = null, modifier: Modifier = Modifier,
                       selected: Boolean = false) {
    Column(modifier.clip(RoundedCornerShape(12.dp))
        .framed(if (selected) SolidColor(Color(0xff42446e)) else Panel, if (selected) Gold else Rim, 12)
        .padding(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        CardImage(card.art, null, Modifier.fillMaxWidth().aspectRatio(.88f))
        Text(title ?: card.localizedName(stringResource(R.string.content_language)), Modifier.padding(top = 4.dp), style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
internal fun EffectSetup(
    effect: CardEffect, catalog: EffectCatalog, inputs: EffectInputs, onInputs: (EffectInputs) -> Unit,
    onStart: () -> Unit, onClose: () -> Unit
) {
    val locale = stringResource(R.string.content_language)
    val step = effect.steps.first()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        EffectHeading(effect.title, onClose)
        effect.note?.let { Text(it) }
        effect.steps.forEachIndexed { index, option ->
            option.condition?.let { condition ->
                EffectCheck(condition, index in inputs.criteria) {
                    onInputs(inputs.copy(criteria = inputs.criteria.toggle(index)))
                }
            }
        }
        if (step.preferAbsent) {
            step.pool.forEach { id ->
                EffectCheck(catalog.cards.getValue(id).localizedName(locale), id in inputs.present) {
                    onInputs(inputs.copy(present = inputs.present.toggle(id)))
                }
            }
        }
        when (step.selector) {
            "supportSlots" -> {
                NumberChoice(stringResource(R.string.own_slots), inputs.primary, (0..4).map(Int::toString)) {
                    onInputs(inputs.copy(primary = it))
                }
                NumberChoice(stringResource(R.string.rival_slots), inputs.rival, (0..4).map(Int::toString)) {
                    onInputs(inputs.copy(rival = it))
                }
            }
            "fungusExperience" -> NumberChoice(stringResource(R.string.adventure_experience), inputs.primary,
                listOf("0–3", "4–7", "8–11", "12+")) { onInputs(inputs.copy(primary = it)) }
            "collectibles" -> NumberChoice(stringResource(R.string.collectibles), inputs.primary,
                listOf("0", "1", "2")) { onInputs(inputs.copy(primary = it)) }
            "oceanidSkill" -> NumberChoice(stringResource(R.string.skill_mimics), inputs.primary - 1,
                listOf("1", "2")) { onInputs(inputs.copy(primary = it + 1)) }
        }
        GoldButton(R.drawable.control_check, stringResource(R.string.resolve), onStart, Modifier.fillMaxWidth())
    }
}

private fun Set<Int>.toggle(value: Int) = if (value in this) this - value else this + value

internal fun CardEffect.needsSetup() =
    steps.any { it.condition != null || it.preferAbsent || it.selector != null }

@Composable
private fun EffectCheck(label: String, checked: Boolean, onChange: () -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp)
        .selectable(checked, role = Role.Checkbox, onClick = onChange),
        verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked, onCheckedChange = null, modifier = Modifier.padding(horizontal = 12.dp))
        Text(label)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NumberChoice(label: String, current: Int, values: List<String>, onChange: (Int) -> Unit) {
    Column {
        Text(label)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            values.forEachIndexed { index, value ->
                FilterChip(index == current, { onChange(index) }, { Text(value) },
                    modifier = Modifier.heightIn(min = 48.dp))
            }
        }
    }
}

@Composable
private fun EffectHeading(title: String, onClose: () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, Modifier.weight(1f).semantics { heading() }, style = MaterialTheme.typography.titleLarge)
        Control(R.drawable.control_close, stringResource(R.string.close_effect), onClose)
    }
}

@Composable
internal fun EffectResolution(effect: CardEffect, run: EffectRun, catalog: EffectCatalog,
                              onToggle: (Int) -> Unit, onOpen: (Int) -> Unit, onConfirm: () -> Unit, onClose: () -> Unit) {
    val locale = stringResource(R.string.content_language)
    val offer = run.current
    val choosing = offer != null && offer.take > 0
    val rows = when {
        choosing -> listOf(EffectResult(offer.destination, offer.cards))
        run.complete -> run.results
        else -> run.offers.drop(run.index).map { EffectResult(it.destination, it.cards + it.additional) }
    }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        EffectHeading(effect.title, onClose)
        LazyVerticalGrid(GridCells.Adaptive(100.dp), Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (choosing) {
                item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {
                    Text(listOfNotNull(offer.label, stringResource(R.string.choose_count, offer.take), offer.destination.localizedTitle()).joinToString(" · "),
                        color = Gold)
                }
            }
            rows.forEach { result ->
                if (!choosing) {
                    item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {
                        Text(result.destination.localizedTitle(), color = Gold, modifier = Modifier.semantics { heading() })
                    }
                }
                itemsIndexed(result.cards) { index, id ->
                    val selected = choosing && index in run.selected
                    val card = catalog.cards.getValue(id)
                    EffectTile(card, modifier = if (choosing) {
                        Modifier.combinedClickable(
                            role = Role.RadioButton,
                            onLongClickLabel = stringResource(R.string.view_full_card),
                            onLongClick = if (card.full != null) ({ onOpen(id) }) else null,
                            onClick = { onToggle(index) }
                        ).semantics { this.selected = selected }
                    } else Modifier, selected = selected)
                }
            }
            if (choosing && offer.additional.isNotEmpty()) {
                item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {
                    Text(stringResource(R.string.also_summons, offer.additional.joinToString { catalog.cards.getValue(it).localizedName(locale) }))
                }
            }
            val notes = listOfNotNull(effect.note) + effect.steps.mapNotNull(EffectStep::note)
            notes.forEach { note ->
                item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) { Text(note) }
            }
            if (rows.isEmpty() && notes.isEmpty()) {
                item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {
                    Text(stringResource(R.string.effect_no_cards))
                }
            }
        }
        val label = when {
            choosing -> stringResource(R.string.choose)
            run.complete -> stringResource(R.string.done)
            rows.any { it.destination == Destination.HAND } -> stringResource(R.string.add)
            else -> stringResource(R.string.done)
        }
        GoldButton(R.drawable.control_check, label, onConfirm, Modifier.fillMaxWidth(),
            enabled = !choosing || run.selected.size == offer.take)
    }
}

private data class CardDrag(
    val instance: String,
    val card: EffectCard,
    val slotTopLeft: Offset,
    val grip: Offset,
    val size: IntSize,
    val pointer: Offset,
    val returning: Boolean = false
) {
    val topLeft: Offset get() = pointer - grip
}

@Composable
internal fun HandScreen(hand: List<HandCard>, catalog: EffectCatalog,
                        onOpen: (Int) -> Unit, onDiscard: (HandCard) -> Boolean) {
    val locale = stringResource(R.string.content_language)
    var target by remember { mutableStateOf(Rect.Zero) }
    var drag by remember { mutableStateOf<CardDrag?>(null) }
    var surfaceOrigin by remember { mutableStateOf(Offset.Zero) }
    val discard by rememberUpdatedState(onDiscard)
    val returnProgress = remember { Animatable(0f) }
    val returningCard = drag?.takeIf { it.returning }
    LaunchedEffect(returningCard) {
        if (returningCard != null) {
            returnProgress.animateTo(1f, tween(175))
            drag = null
            returnProgress.snapTo(0f)
        }
    }
    Box(Modifier.fillMaxSize().onGloballyPositioned { surfaceOrigin = it.localToRoot(Offset.Zero) }) {
        Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            LazyVerticalGrid(GridCells.Adaptive(100.dp), Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (hand.isEmpty()) {
                    item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {
                        Text(stringResource(R.string.hand_empty), color = Muted)
                    }
                }
                items(hand, key = HandCard::instance) { item ->
                    val card = catalog.cards.getValue(item.card)
                    var coordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
                    val discardLabel = stringResource(R.string.discard_card, card.localizedName(locale))
                    // Keep the original item in the grid until a discard commits.
                    EffectTile(card, modifier = Modifier
                        .onGloballyPositioned { coordinates = it }
                        .graphicsLayer { alpha = if (drag?.instance == item.instance) 0f else 1f }
                        .pointerInput(item.instance) {
                            detectDragGesturesAfterLongPress(
                                onDragStart = { point ->
                                    if (drag == null) coordinates?.takeIf { it.isAttached }?.let {
                                        val slot = it.localToRoot(Offset.Zero)
                                        val pointer = it.localToRoot(point)
                                        drag = CardDrag(item.instance, card, slot, pointer - slot, it.size, pointer)
                                    }
                                },
                                onDrag = { change, _ ->
                                    val activeDrag = drag
                                    if (activeDrag?.instance == item.instance && !activeDrag.returning) {
                                        coordinates?.takeIf { it.isAttached }?.let {
                                            drag = activeDrag.copy(pointer = it.localToRoot(change.position))
                                        }
                                        change.consume()
                                    }
                                },
                                onDragCancel = {
                                    drag?.takeIf { it.instance == item.instance }?.let {
                                        drag = it.copy(returning = true)
                                    }
                                },
                                onDragEnd = {
                                    drag?.takeIf { it.instance == item.instance && !it.returning }?.let {
                                        drag = if (target.contains(it.pointer) && discard(item)) null
                                        else it.copy(returning = true)
                                    }
                                }
                            )
                        }
                        .clickable(role = Role.Button) { onOpen(card.id) }
                        .semantics {
                            customActions = listOf(CustomAccessibilityAction(discardLabel) {
                                discard(item)
                            })
                        })
                }
            }
            val active = drag?.takeUnless { it.returning }?.pointer?.let(target::contains) == true
            Column(Modifier.fillMaxWidth().heightIn(min = 76.dp)
                .onGloballyPositioned { target = it.boundsInRoot() }
                .framed(SolidColor(if (active) Color(0xff703f53) else Color(0xff38283e)),
                    if (active) Gold else Color(0xffaa7489), 14)
                .semantics(mergeDescendants = true) {}.padding(10.dp),
                verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                Text(stringResource(R.string.discard_area), color = Cream, style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.discard_instruction), style = MaterialTheme.typography.labelMedium)
            }
        }
        drag?.let { dragged ->
            val density = LocalDensity.current
            val width = with(density) { dragged.size.width.toDp() }
            val height = with(density) { dragged.size.height.toDp() }
            EffectTile(dragged.card, modifier = Modifier
                .offset {
                    val topLeft = if (dragged.returning) {
                        lerp(dragged.topLeft, dragged.slotTopLeft, returnProgress.value)
                    } else dragged.topLeft
                    val offset = topLeft - surfaceOrigin
                    IntOffset(offset.x.roundToInt(), offset.y.roundToInt())
                }
                .requiredSize(width, height)
                .clearAndSetSemantics {})
        }
    }
}

@Composable
internal fun HandCardDialog(card: EffectCard, onClose: () -> Unit) {
    val path = card.full ?: return
    val context = LocalContext.current
    val image = remember(context, path) {
        context.assets.open("selector/$path").use { BitmapFactory.decodeStream(it).asImageBitmap() }
    }
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding()
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null,
                onClickLabel = stringResource(R.string.close_card), onClick = onClose),
            contentAlignment = Alignment.Center) {
            val ratio = image.width.toFloat() / image.height
            val width = minOf(maxWidth - 48.dp, (maxHeight - 48.dp) * ratio, 460.dp).coerceAtLeast(1.dp)
            var scale by remember { mutableFloatStateOf(1f) }
            var pan by remember { mutableStateOf(Offset.Zero) }
            Box(Modifier.width(width).aspectRatio(ratio).clip(RoundedCornerShape(8.dp))
                .background(Ink)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
                .pointerInput(card.id) {
                    detectTransformGestures { _, delta, zoom, _ ->
                        scale = (scale * zoom).coerceIn(1f, 3f)
                        val x = size.width * (scale - 1f) / 2f
                        val y = size.height * (scale - 1f) / 2f
                        pan = Offset((pan.x + delta.x).coerceIn(-x, x), (pan.y + delta.y).coerceIn(-y, y))
                    }
                }) {
                Image(image, card.localizedName(stringResource(R.string.content_language)), Modifier.fillMaxSize().graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    translationX = pan.x
                    translationY = pan.y
                })
            }
        }
    }
}

// The physical-card renders remain the original Spanish artwork; the catalog also has English names.
private fun EffectCard.localizedName(language: String): String =
    if (language == "es" || language == "pt") name else english.ifBlank { name }

@Composable
private fun Destination.localizedTitle(): String = stringResource(when (this) {
    Destination.HAND -> R.string.section_hand
    Destination.DECK -> R.string.destination_deck
    Destination.SUPPORT -> R.string.destination_support
    Destination.RIVAL_SUPPORT -> R.string.destination_rival_support
    Destination.SUMMON -> R.string.destination_summons
    Destination.ENEMY -> R.string.destination_enemy
})
