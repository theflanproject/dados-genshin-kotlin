package com.flandemoras.dadosgenshin

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.edit

internal class PlayerProfileStore(context: Context) {
    private val preferences = context.getSharedPreferences("player_profile", Context.MODE_PRIVATE)

    fun read() = PlayerProfile(
        preferences.getString("nickname", "").orEmpty(),
        ProfileColor.fromId(preferences.getInt("color", ProfileColor.IVORY.id))
    )

    fun save(profile: PlayerProfile) {
        preferences.edit {
            putString("nickname", profile.name)
            putInt("color", profile.color.id)
        }
    }
}

@Composable
internal fun PlayerProfileDialog(profile: PlayerProfile, onDismiss: () -> Unit, onSave: (PlayerProfile) -> Unit) {
    var name by rememberSaveable { mutableStateOf(profile.name) }
    var colorId by rememberSaveable { mutableIntStateOf(profile.color.id) }
    val preview = remember(name, colorId) { PlayerProfile(name, ProfileColor.fromId(colorId)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Ink,
        title = { Text("Perfil de jugador") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    name,
                    { name = if (it.length <= 512) it else cleanNickname(it.take(512)) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Apodo") },
                    supportingText = { Text("Opcional · hasta 24 caracteres") },
                    textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = FontFamily.Default),
                    singleLine = true
                )
                Column(Modifier.selectableGroup()) {
                    for (color in ProfileColor.entries) {
                        val selected = color.id == colorId
                        Row(
                            Modifier.fillMaxWidth().heightIn(min = 48.dp)
                                .selectable(selected, role = Role.RadioButton) { colorId = color.id }
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            RadioButton(selected, onClick = null)
                            Text(color.label, color = Color(color.argb))
                        }
                    }
                }
                Text("Vista previa", color = Cream)
                ProfileName(preview)
            }
        },
        confirmButton = { TextButton({ onSave(preview) }) { Text("Guardar") } },
        dismissButton = { TextButton(onDismiss) { Text("Cancelar") } }
    )
}

@Composable
internal fun ProfileName(profile: PlayerProfile) {
    Text(
        profile.label,
        color = Color(profile.color.argb),
        style = MaterialTheme.typography.titleMedium.copy(fontFamily = FontFamily.Default),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}
