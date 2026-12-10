package com.flandemoras.dadosgenshin

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp

@Composable
internal fun CardTypeScreen() {
    var expanded by rememberSaveable { mutableStateOf<String?>(null) }
    val uriHandler = LocalUriHandler.current
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 22.dp, end = 22.dp, top = 18.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(cardGuide, key = CardGuideSection::id) { section ->
            GuidePanel(section.title, section.summary, expanded == section.id, {
                expanded = if (expanded == section.id) null else section.id
            }) {
                for (topic in section.topics) {
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(topic.title, Modifier.semantics { heading() },
                            color = Lavender, style = MaterialTheme.typography.titleSmall)
                        GuideText(topic.rule)
                        topic.example?.let { GuideText("Ejemplo · $it", secondary = true) }
                    }
                }
            }
        }
        item(key = "sources") {
            GuidePanel("Fuentes", null, expanded == "sources", {
                expanded = if (expanded == "sources") null else "sources"
            }) {
                Text("Terminología cotejada con las etiquetas del cliente y el catálogo de mesa.",
                    color = Muted, style = MaterialTheme.typography.bodyMedium)
                for (source in cardGuideSources) {
                    Text(source.title, Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        .clickable(role = Role.Button, onClickLabel = "Abrir fuente en el navegador") {
                            uriHandler.openUri(source.url)
                        }.padding(vertical = 12.dp),
                        color = Gold, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
private fun GuidePanel(
    title: String, summary: String?, open: Boolean, onToggle: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(Modifier.fillMaxWidth().framed(stroke = if (open) Lavender else Rim, radius = 14)) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 48.dp)
                .clickable(role = Role.Button, onClickLabel = if (open) "Plegar" else "Expandir", onClick = onToggle)
                .semantics {
                    heading()
                    stateDescription = if (open) "Expandida" else "Plegada"
                }.padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, color = Cream, style = MaterialTheme.typography.titleMedium)
                if (summary != null) Text(summary, color = Muted, style = MaterialTheme.typography.bodySmall)
            }
            Glyph(R.drawable.control_chevron, Modifier.size(13.dp).rotate(if (open) 90f else 0f))
        }
        if (open) {
            Column(
                Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                HorizontalDivider(color = Rim)
                content()
            }
        }
    }
}

@Composable
private fun GuideText(value: String, secondary: Boolean = false) {
    val annotated = remember(value) {
        buildAnnotatedString {
            value.split('*').forEachIndexed { index, segment ->
                if (index % 2 == 0) append(segment)
                else withStyle(SpanStyle(fontStyle = FontStyle.Italic)) { append(segment) }
            }
        }
    }
    Text(annotated, color = if (secondary) Muted else Cream, style = MaterialTheme.typography.bodyMedium)
}
