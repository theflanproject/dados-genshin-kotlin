package com.flandemoras.dadosgenshin

import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

internal val Ink = Color(0xff10132a)
internal val Gold = Color(0xffe6c691)
internal val Lavender = Color(0xffcbb9f2)
internal val Cream = Color(0xfffcf3e3)
internal val Muted = Color(0xffb0b7d0)
internal val Rim = Color(0xff585e84)
internal val Sky = Brush.verticalGradient(listOf(Color(0xff24274a), Color(0xff141831), Ink))
internal val Panel = Brush.verticalGradient(listOf(Color(0xff292e52), Color(0xff1d213d)))
internal val Gilt = Brush.linearGradient(listOf(Color(0xfff7e5b6), Color(0xffcfab72)))
private val GameFont = FontFamily(Font(R.font.hywenhei))

internal val Face.dieImage: Int get() = when (this) {
    Face.ANEMO -> R.drawable.dado_anemo
    Face.CRYO -> R.drawable.dado_cryo
    Face.DENDRO -> R.drawable.dado_dendro
    Face.ELECTRO -> R.drawable.dado_electro
    Face.GEO -> R.drawable.dado_geo
    Face.HYDRO -> R.drawable.dado_hydro
    Face.PYRO -> R.drawable.dado_pyro
    Face.OMNI -> R.drawable.dado_omni
}
internal val Face.symbol: Int get() = when (this) {
    Face.ANEMO -> R.drawable.simbolo_anemo
    Face.CRYO -> R.drawable.simbolo_cryo
    Face.DENDRO -> R.drawable.simbolo_dendro
    Face.ELECTRO -> R.drawable.simbolo_electro
    Face.GEO -> R.drawable.simbolo_geo
    Face.HYDRO -> R.drawable.simbolo_hydro
    Face.PYRO -> R.drawable.simbolo_pyro
    Face.OMNI -> R.drawable.simbolo_omni
}
internal val Face.tint: Color get() = when (this) {
    Face.ANEMO -> Color(0xff90e7cb)
    Face.CRYO -> Color(0xffaff6f4)
    Face.DENDRO -> Color(0xffcaea91)
    Face.ELECTRO -> Color(0xffd6a9ff)
    Face.GEO -> Color(0xffffd68b)
    Face.HYDRO -> Color(0xff96d5ff)
    Face.PYRO -> Color(0xffff998a)
    Face.OMNI -> Cream
}

@Composable
internal fun ObservatoryTheme(content: @Composable () -> Unit) {
    val base = Typography()
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Gold, onPrimary = Ink, background = Ink, surface = Ink,
            onSurface = Cream, onBackground = Cream, onSurfaceVariant = Muted
        ),
        typography = Typography(
            displayLarge = base.displayLarge.copy(fontFamily = GameFont),
            displayMedium = base.displayMedium.copy(fontFamily = GameFont),
            displaySmall = base.displaySmall.copy(fontFamily = GameFont),
            headlineLarge = base.headlineLarge.copy(fontFamily = GameFont),
            headlineMedium = base.headlineMedium.copy(fontFamily = GameFont),
            headlineSmall = base.headlineSmall.copy(fontFamily = GameFont),
            titleLarge = base.titleLarge.copy(fontFamily = GameFont),
            titleMedium = base.titleMedium.copy(fontFamily = GameFont),
            titleSmall = base.titleSmall.copy(fontFamily = GameFont),
            bodyLarge = base.bodyLarge.copy(fontFamily = GameFont),
            bodyMedium = base.bodyMedium.copy(fontFamily = GameFont),
            bodySmall = base.bodySmall.copy(fontFamily = GameFont),
            labelLarge = base.labelLarge.copy(fontFamily = GameFont),
            labelMedium = base.labelMedium.copy(fontFamily = GameFont),
            labelSmall = base.labelSmall.copy(fontFamily = GameFont)
        ),
        content = content
    )
}

internal fun Modifier.framed(brush: Brush = Panel, stroke: Color = Rim, radius: Int = 18): Modifier {
    val shape = RoundedCornerShape(radius.dp)
    return clip(shape).background(brush).border(1.dp, stroke, shape)
}

@Composable
internal fun Starfield() {
    val stars = remember {
        val random = Random(18)
        List(82) { Offset(random.nextFloat(), random.nextFloat()) to random.nextFloat() }
    }
    Canvas(Modifier.fillMaxSize().background(Sky)) {
        for ((point, strength) in stars) {
            drawCircle(Lavender.copy(alpha = .10f + strength * .15f), (.35f + strength * .65f).dp.toPx(),
                Offset(point.x * size.width, point.y * size.height))
        }
    }
}

private fun sparkle(center: Offset, radius: Float) = Path().apply {
    val (x, y) = center
    val neck = radius * .26f
    moveTo(x, y - radius)
    lineTo(x + neck, y - neck)
    lineTo(x + radius, y)
    lineTo(x + neck, y + neck)
    lineTo(x, y + radius)
    lineTo(x - neck, y + neck)
    lineTo(x - radius, y)
    lineTo(x - neck, y - neck)
    close()
}

@Composable
internal fun Star(modifier: Modifier = Modifier.size(14.dp)) {
    Canvas(modifier) { drawPath(sparkle(center, size.minDimension / 2), Gold) }
}

@Composable
internal fun Dial(modifier: Modifier, emblem: Boolean = false) {
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val radius = size.minDimension / 2 * .97f
            for (fraction in listOf(1f, .94f, .61f)) {
                drawCircle(Lavender.copy(alpha = .18f), radius * fraction, style = Stroke(1.dp.toPx()))
            }
            for (i in 0 until 32) {
                val angle = i * Math.PI / 16
                val direction = Offset(cos(angle).toFloat(), sin(angle).toFloat())
                drawLine(Lavender.copy(alpha = .24f), center + direction * radius * .97f,
                    center + direction * radius * if (i % 4 == 0) .90f else .94f)
            }
            drawPath(sparkle(center, radius * .45f), Color(0xff898dc3).copy(alpha = .38f))
        }
        if (emblem) {
            Icon(painterResource(Face.OMNI.symbol), null, Modifier.fillMaxSize(.30f), tint = Gold)
        }
    }
}

@Composable
internal fun Glyph(resource: Int, modifier: Modifier = Modifier.size(22.dp), tint: Color = Lavender) {
    Icon(painterResource(resource), null, modifier, tint = tint)
}

@Composable
internal fun Control(
    resource: Int, label: String, onClick: () -> Unit, modifier: Modifier = Modifier,
    enabled: Boolean = true, rotation: Float = 0f
) {
    Box(
        modifier.size(48.dp).framed(radius = 13)
            .semantics {
                contentDescription = label
                role = Role.Button
                if (!enabled) disabled()
            }
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Glyph(resource, Modifier.size(22.dp).rotate(rotation),
            if (enabled) Lavender else Muted.copy(alpha = .45f))
    }
}

@Composable
internal fun GoldButton(
    resource: Int, label: String, onClick: () -> Unit,
    modifier: Modifier = Modifier, enabled: Boolean = true
) {
    Box(
        modifier.heightIn(min = 50.dp).framed(if (enabled) Gilt else Panel, if (enabled) Gold else Rim, 13)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        val tint = if (enabled) Ink else Muted
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Glyph(resource, Modifier.size(18.dp), tint)
            Text(label, color = tint, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
internal fun ObservatoryHeader(title: String, close: Boolean = false, trailing: (@Composable () -> Unit)? = null, onAction: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 22.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Control(
                if (close) R.drawable.control_close else R.drawable.control_menu,
                if (close) stringResource(R.string.close_card) else stringResource(R.string.open_menu),
                onAction
            )
            Text(title, Modifier.weight(1f).semantics { heading() }, fontSize = 31.sp)
            if (trailing != null) trailing() else if (!close) Star()
        }
        HorizontalDivider(color = Rim)
    }
}
