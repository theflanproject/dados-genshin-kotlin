package com.flandemoras.dadosgenshin

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun HarvestScreen(options: List<Food>, selected: Int, onDraw: () -> Unit, onSelect: (Int) -> Unit) {
    var openCard by remember { mutableStateOf<Food?>(null) }
    LazyColumn(
        Modifier.fillMaxSize().selectableGroup(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Sortea tres comidas comunes y elige una.", style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(12.dp))
            Button(onClick = onDraw) { Text(if (options.isEmpty()) "Sortear comidas" else "Volver a sortear") }
        }
        items(options, key = Food::id) { food ->
            Surface(
                color = if (food.id == selected) MaterialTheme.colorScheme.secondaryContainer
                    else MaterialTheme.colorScheme.surface,
                shape = MaterialTheme.shapes.large,
                tonalElevation = 2.dp
            ) {
                Column(Modifier.fillMaxWidth().padding(12.dp)) {
                    Row(
                        Modifier.fillMaxWidth().selectable(
                            selected = food.id == selected,
                            onClick = { onSelect(food.id) },
                            role = Role.RadioButton
                        ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = food.id == selected, onClick = null)
                        Spacer(Modifier.width(8.dp))
                        Text(food.name, style = MaterialTheme.typography.titleMedium)
                    }
                    TextButton(onClick = { openCard = food }) { Text("Ver carta") }
                }
            }
        }
        options.firstOrNull { it.id == selected }?.let { choice ->
            item { Text("Elegiste ${choice.name}.", color = MaterialTheme.colorScheme.primary) }
        }
    }
    openCard?.let { food ->
        val context = LocalContext.current
        val bitmap by produceState<ImageBitmap?>(initialValue = null, key1 = food.id) {
            value = withContext(Dispatchers.IO) {
                context.assets.open("food/${food.id}.webp").use { BitmapFactory.decodeStream(it).asImageBitmap() }
            }
        }
        Dialog(onDismissRequest = { openCard = null }) {
            Surface(shape = MaterialTheme.shapes.large) {
                Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    bitmap?.let {
                        Image(it, "Carta de ${food.name}", Modifier.fillMaxWidth().heightIn(max = 500.dp))
                    } ?: CircularProgressIndicator()
                    TextButton(onClick = { openCard = null }) { Text("Cerrar carta") }
                }
            }
        }
    }
}

@Composable
fun ReactionsScreen() {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Reacciones básicas", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(8.dp))
            Text("Los bonos se aplican al daño que activa la reacción. Lleva los estados con contadores.")
        }
        items(basicReactions, key = Reaction::name) { reaction ->
            Column {
                Text(reaction.name, style = MaterialTheme.typography.titleLarge)
                Text(reaction.elements, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(4.dp))
                Text(reaction.effect)
                Spacer(Modifier.height(16.dp))
                HorizontalDivider()
            }
        }
        item {
            Text("Fuente local · Reacciones elementales · Guía de mesa",
                style = MaterialTheme.typography.labelMedium)
        }
    }
}
