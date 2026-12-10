package com.flandemoras.dadosgenshin

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat

private enum class RivalAction { HOST, JOIN }

@SuppressLint("MissingPermission") // All actions check CONNECT before reading adapter or device information.
@Composable
internal fun RivalScreen(connection: RivalConnection, onProfile: () -> Unit, onDice: () -> Unit) {
    val context = LocalContext.current
    val adapter = remember(context) { context.getSystemService(BluetoothManager::class.java)?.adapter }
    var pending by remember { mutableStateOf<RivalAction?>(null) }
    var devices by remember { mutableStateOf<List<BluetoothDevice>?>(null) }
    var notice by remember { mutableStateOf<String?>(null) }
    var offerSettings by remember { mutableStateOf(false) }
    var enableBluetooth by remember { mutableStateOf(false) }

    fun allowed(): Boolean = Build.VERSION.SDK_INT < 31 ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) ==
            PackageManager.PERMISSION_GRANTED

    fun openSystem(intent: Intent) {
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            notice = "Abre Ajustes de Android para revisar Bluetooth y dispositivos cercanos."
        }
    }

    fun proceed(action: RivalAction) {
        notice = null
        offerSettings = false
        enableBluetooth = false
        if (adapter == null) {
            notice = "Este dispositivo no tiene Bluetooth."
            return
        }
        try {
            if (!adapter.isEnabled) {
                notice = "Bluetooth está apagado. Enciéndelo para jugar con un rival."
                enableBluetooth = true
                return
            }
            when (action) {
                RivalAction.HOST -> connection.host(adapter)
                RivalAction.JOIN -> devices = adapter.bondedDevices.sortedBy { it.displayName() }
            }
        } catch (_: SecurityException) {
            notice = "Concede el permiso de dispositivos cercanos para conectar con un rival."
            offerSettings = true
        }
    }

    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        val action = pending
        pending = null
        if (granted && action != null) proceed(action)
        else {
            notice = "Permiso denegado. Puedes jugar en solitario. Para conectar con un rival, concede Dispositivos cercanos."
            offerSettings = true
        }
    }

    fun begin(action: RivalAction) {
        if (allowed()) proceed(action)
        else if (Build.VERSION.SDK_INT >= 31 && pending == null) {
            pending = action
            permission.launch(Manifest.permission.BLUETOOTH_CONNECT)
        }
    }

    BackHandler(devices != null) { devices = null }
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(22.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { RivalButton("Configurar perfil", onProfile) }
        notice?.let { message ->
            item {
                RivalStatus(message)
                if (offerSettings) {
                    RivalButton("Permisos de la app") {
                        openSystem(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.fromParts("package", context.packageName, null)))
                    }
                }
                if (enableBluetooth) {
                    RivalButton("Encender Bluetooth") { openSystem(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)) }
                }
            }
        }
        val paired = devices
        if (paired != null) {
            item {
                RivalStatus(if (paired.isEmpty()) "Vincula el otro dispositivo en Ajustes de Bluetooth."
                    else "Elige el dispositivo que abrió Crear partida.")
            }
            items(paired, key = { it.address }) { peer ->
                val label = try {
                    peer.displayName()
                } catch (_: SecurityException) {
                    "Dispositivo Bluetooth"
                }
                RivalButton(label) {
                    devices = null
                    if (allowed()) connection.join(peer)
                    else begin(RivalAction.JOIN)
                }
            }
            item {
                RivalButton("Ajustes de Bluetooth") { openSystem(Intent(Settings.ACTION_BLUETOOTH_SETTINGS)) }
                RivalButton("Actualizar dispositivos") { begin(RivalAction.JOIN) }
                RivalButton("Cancelar") { devices = null }
            }
        } else {
            when (val state = connection.state) {
                RivalState.Idle, is RivalState.Disconnected -> {
                    if (state is RivalState.Disconnected) {
                        item { RivalStatus("Rival desconectado. ${state.detail}") }
                    }
                    item {
                        RivalStatus("Vinculen los dos dispositivos en Bluetooth. Uno crea la partida y el otro se une. Por Bluetooth se comparten el apodo, el color y los conteos de Bolsa y Reserva.")
                    }
                    item { GoldButton(R.drawable.control_plus, "Crear partida", { begin(RivalAction.HOST) }, Modifier.fillMaxWidth()) }
                    item { RivalButton("Unirse") { begin(RivalAction.JOIN) } }
                    item { RivalButton("Ajustes de Bluetooth") { openSystem(Intent(Settings.ACTION_BLUETOOTH_SETTINGS)) } }
                }
                RivalState.Hosting -> item {
                    RivalStatus("Esperando a un rival. En el otro dispositivo, elige Unirse.")
                    RivalButton("Cancelar") { connection.cancel() }
                }
                is RivalState.Approval -> item {
                    RivalStatus("${state.peer} quiere unirse.")
                    GoldButton(R.drawable.control_check, "Aceptar rival", connection::accept, Modifier.fillMaxWidth())
                    RivalButton("Rechazar rival") { connection.cancel() }
                }
                is RivalState.Connecting -> item {
                    RivalStatus(state.hint)
                    RivalButton("Cancelar") { connection.cancel() }
                }
                is RivalState.Connected -> item {
                    RivalStatus("Rival conectado")
                    ProfileName(state.snapshot.profile)
                    GoldButton(R.drawable.control_dice, "Volver a Dados", onDice, Modifier.fillMaxWidth())
                    RivalButton("Desconectar") { connection.cancel() }
                }
            }
        }
    }
}

@Composable
internal fun RivalHeader(state: RivalState, onClick: () -> Unit) {
    if (state !is RivalState.Connected && state !is RivalState.Disconnected) return
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 4.dp)
            .heightIn(min = 48.dp).framed(radius = 12)
            .clickable(role = Role.Button, onClickLabel = "Abrir Rival", onClick = onClick)
            .semantics { liveRegion = LiveRegionMode.Polite }
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        if (state is RivalState.Connected) {
            ProfileName(state.snapshot.profile)
            val counts = state.snapshot.counts
            Text("Bolsa ${counts.bag} · Reserva ${counts.reserve}",
                color = Lavender, style = MaterialTheme.typography.bodyMedium)
        } else {
            Text("Rival desconectado", color = Lavender, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun RivalButton(label: String, tap: () -> Unit) {
    OutlinedButton(tap, Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text(label) }
}

@Composable
private fun RivalStatus(label: String) {
    Text(label, Modifier.fillMaxWidth().padding(vertical = 8.dp)
        .semantics { liveRegion = LiveRegionMode.Polite },
        color = Cream, style = MaterialTheme.typography.bodyMedium)
}
