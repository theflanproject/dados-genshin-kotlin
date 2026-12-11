package com.flandemoras.dadosgenshin

import androidx.compose.ui.res.stringResource
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
private fun rememberCard(food: Food, thumbnail: Boolean): State<ImageBitmap?> {
    val context = LocalContext.current
    return produceState<ImageBitmap?>(null, food.id, thumbnail) {
        value = withContext(Dispatchers.IO) {
            val options = BitmapFactory.Options().apply { inSampleSize = if (thumbnail) 2 else 1 }
            context.assets.open("food/${food.id}.webp").use {
                BitmapFactory.decodeStream(it, null, options)?.asImageBitmap()
            }
        }
    }
}

@Composable
fun HarvestScreen(
    options: List<Food>, selected: Int, confirmed: Int, onDraw: () -> Unit,
    onSelect: (Int) -> Unit, onConfirm: () -> Unit, onOpen: (Int) -> Unit
) {
    val confirmedLabel = stringResource(R.string.card_confirmed)
    Column(Modifier.fillMaxSize().padding(horizontal = 22.dp)) {
        LazyColumn(
            Modifier.weight(1f).fillMaxWidth().selectableGroup(),
            contentPadding = PaddingValues(top = 18.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(options, key = Food::id) { food ->
                val chosen = food.id == selected
                val bitmap by rememberCard(food, thumbnail = true)
                val activeBrush = if (chosen) androidx.compose.ui.graphics.SolidColor(Color(0xff333658)) else Panel
                Box(
                    Modifier.fillMaxWidth().heightIn(min = 130.dp)
                        .framed(activeBrush, if (chosen) Gold else Rim, 16)
                ) {
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = 130.dp)
                            .selectable(chosen, role = Role.RadioButton, onClick = { onSelect(food.id) })
                            .semantics {
                                if (food.id == confirmed) stateDescription = confirmedLabel
                            }.padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.width(78.dp).height(110.dp), contentAlignment = Alignment.Center) {
                            bitmap?.let {
                                Image(it, null, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
                            }
                        }
                        Column(Modifier.weight(1f).padding(end = 20.dp)) {
                            Text(food.name, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(53.dp))
                        }
                    }
                    Control(R.drawable.control_expand, stringResource(R.string.show_food, food.name), { onOpen(food.id) },
                        Modifier.align(Alignment.BottomStart).padding(start = 100.dp, bottom = 10.dp))
                    Box(
                        Modifier.align(Alignment.TopEnd).padding(12.dp).size(23.dp)
                            .border(1.dp, if (chosen) Gold else Rim, CircleShape)
                            .background(if (chosen) Gold else Color.Transparent, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (chosen) Glyph(R.drawable.control_check, Modifier.size(14.dp), Ink)
                    }
                }
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 22.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Control(R.drawable.control_refresh, stringResource(R.string.food_draw), onDraw)
            GoldButton(
                R.drawable.control_check, if (confirmed != 0) stringResource(R.string.card_chosen) else stringResource(R.string.choose),
                onConfirm, Modifier.weight(1f), enabled = selected != 0 && confirmed != selected
            )
        }
    }
}

@Composable
fun CardViewer(food: Food) {
    val bitmap by rememberCard(food, thumbnail = false)
    var scale by rememberSaveable(food.id) { mutableFloatStateOf(1f) }
    var shift by remember(food.id) { mutableStateOf(Offset.Zero) }
    Column(
        Modifier.fillMaxSize().padding(horizontal = 22.dp).padding(top = 20.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BoxWithConstraints(
            Modifier.weight(1f).fillMaxWidth().clipToBounds(),
            contentAlignment = Alignment.Center
        ) {
            val image = bitmap
            if (image != null) {
                val ratio = image.width.toFloat() / image.height
                val frameWidth = minOf(maxWidth, maxHeight * ratio)
                val frameHeight = frameWidth / ratio
                val pixels = LocalDensity.current
                val imageSize = with(pixels) { Offset(frameWidth.toPx(), frameHeight.toPx()) }
                val viewport = with(pixels) { Offset(maxWidth.toPx(), maxHeight.toPx()) }

                Image(
                    image, stringResource(R.string.food_card, food.name),
                    Modifier.size(frameWidth, frameHeight).graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        translationX = shift.x
                        translationY = shift.y
                    },
                    contentScale = ContentScale.Fit
                )
                Box(
                    Modifier.matchParentSize().pointerInput(food.id, imageSize, viewport) {
                        detectTransformGestures { centroid, pan, zoom, _ ->
                            val next = (scale * zoom).coerceIn(1f, 4f)
                            val relative = centroid - viewport / 2f
                            val wanted = (shift - relative) * (next / scale) + relative + pan
                            val bounds = (imageSize * next - viewport) / 2f
                            shift = Offset(
                                wanted.x.coerceIn(-bounds.x.coerceAtLeast(0f), bounds.x.coerceAtLeast(0f)),
                                wanted.y.coerceIn(-bounds.y.coerceAtLeast(0f), bounds.y.coerceAtLeast(0f))
                            )
                            scale = next
                        }
                    }
                )
            } else {
                CircularProgressIndicator(Modifier.size(24.dp))
            }
        }
        Row(
            Modifier.width(168.dp).padding(vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            HorizontalDivider(Modifier.weight(1f), color = Rim)
            Star(Modifier.size(9.dp))
            HorizontalDivider(Modifier.weight(1f), color = Rim)
        }
        Control(R.drawable.control_expand, if (scale > 1f) stringResource(R.string.reset_zoom) else stringResource(R.string.zoom_card), {
            scale = if (scale > 1f) 1f else 2f
            shift = Offset.Zero
        })
    }
}

@Composable
fun ReactionsScreen() {
    var expanded by rememberSaveable { mutableStateOf<String?>(null) }
    var instructionsOpen by rememberSaveable { mutableStateOf(false) }
    val collapseState = stringResource(R.string.collapsed)
    val expandState = stringResource(R.string.expanded)
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 22.dp, end = 22.dp, top = 18.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "instructions") {
            Column(Modifier.fillMaxWidth().framed(radius = 14)) {
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        .clickable(role = Role.Button) { instructionsOpen = !instructionsOpen }
                        .semantics { stateDescription = if (instructionsOpen) expandState else collapseState }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stringResource(R.string.how_reactions), Modifier.weight(1f))
                    Glyph(R.drawable.control_chevron, Modifier.size(13.dp)
                        .rotate(if (instructionsOpen) 90f else 0f))
                }
                if (instructionsOpen) {
                    Text(stringResource(R.string.reaction_instructions), Modifier.padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                        style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        items(basicReactions, key = Reaction::name) { reaction ->
            val open = expanded == reaction.name
            val tint = reaction.elements.first().tint
            val label = stringResource(reaction.nameRes)
            val description = stringResource(reaction.effectRes)
            Column(Modifier.fillMaxWidth().framed(stroke = if (open) Lavender else Rim, radius = 14)) {
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 69.dp)
                        .clickable(role = Role.Button) { expanded = if (open) null else reaction.name }
                        .semantics { stateDescription = if (open) expandState else collapseState }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(Modifier.width(2.dp).height(34.dp).background(tint, CircleShape))
                    Column(Modifier.weight(1f)) {
                        Text(label, Modifier.semantics { heading() },
                            fontWeight = FontWeight.Bold, fontSize = 19.sp)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            for (element in reaction.elements) ElementChip(element)
                        }
                    }
                    if (reaction.bonus != 0) {
                        Text("+${reaction.bonus}", Modifier.background(tint, CircleShape)
                            .padding(horizontal = 9.dp, vertical = 2.dp),
                            color = Ink, style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold)
                    }
                    Glyph(R.drawable.control_chevron, Modifier.size(13.dp).rotate(if (open) 90f else 0f))
                }
                if (open) {
                    Column(Modifier.fillMaxWidth().padding(start = 20.dp, end = 14.dp, bottom = 13.dp)) {
                        HorizontalDivider(color = Rim)
                        Spacer(Modifier.height(9.dp))
                        if (reaction.appliedTo.isNotEmpty()) {
                            Text(stringResource(R.string.damage_to, reaction.appliedTo.joinToString(" / ") { it.label }),
                                color = Lavender, style = MaterialTheme.typography.labelMedium)
                            Spacer(Modifier.height(4.dp))
                        }
                        val rule = remember(description) {
                            buildAnnotatedString {
                                description.split('*').forEachIndexed { index, segment ->
                                    if (index % 2 == 0) append(segment)
                                    else withStyle(SpanStyle(fontStyle = FontStyle.Italic)) { append(segment) }
                                }
                            }
                        }
                        Text(rule, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun ElementChip(element: Face) {
    Row(
        Modifier.background(Ink.copy(alpha = .55f), CircleShape)
            .padding(horizontal = 6.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(painterResource(element.symbol), null, Modifier.size(12.dp))
        Text(element.label, color = element.tint, style = MaterialTheme.typography.bodySmall)
    }
}
