package com.flandemoras.dadosgenshin

import androidx.compose.ui.res.stringResource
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
            notice = context.getString(R.string.bt_open_android)
        }
    }

    fun proceed(action: RivalAction) {
        notice = null
        offerSettings = false
        enableBluetooth = false
        if (adapter == null) {
            notice = context.getString(R.string.bt_not_supported)
            return
        }
        try {
            if (!adapter.isEnabled) {
                notice = context.getString(R.string.bt_disabled)
                enableBluetooth = true
                return
            }
            when (action) {
                RivalAction.HOST -> connection.host(adapter)
                RivalAction.JOIN -> devices = adapter.bondedDevices.sortedBy { it.displayName(context.getString(R.string.bt_device)) }
            }
        } catch (_: SecurityException) {
            notice = context.getString(R.string.bt_grant_nearby)
            offerSettings = true
        }
    }

    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        val action = pending
        pending = null
        if (granted && action != null) proceed(action)
        else {
            notice = context.getString(R.string.bt_permission_denied)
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
        item { RivalButton(stringResource(R.string.profile_settings), onProfile) }
        notice?.let { message ->
            item {
                RivalStatus(message)
                if (offerSettings) {
                    RivalButton(stringResource(R.string.app_permissions)) {
                        openSystem(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.fromParts("package", context.packageName, null)))
                    }
                }
                if (enableBluetooth) {
                    RivalButton(stringResource(R.string.bt_turn_on)) { openSystem(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)) }
                }
            }
        }
        val paired = devices
        if (paired != null) {
            item {
                RivalStatus(if (paired.isEmpty()) stringResource(R.string.rival_pair)
                    else stringResource(R.string.rival_choose_host))
            }
            items(paired, key = { it.address }) { peer ->
                val fallback = stringResource(R.string.bt_device)
                val label = try {
                    peer.displayName(fallback)
                } catch (_: SecurityException) {
                    fallback
                }
                RivalButton(label) {
                    devices = null
                    if (allowed()) connection.join(peer)
                    else begin(RivalAction.JOIN)
                }
            }
            item {
                RivalButton(stringResource(R.string.bt_settings)) { openSystem(Intent(Settings.ACTION_BLUETOOTH_SETTINGS)) }
                RivalButton(stringResource(R.string.bt_refresh)) { begin(RivalAction.JOIN) }
                RivalButton(stringResource(R.string.cancel)) { devices = null }
            }
        } else {
            when (val state = connection.state) {
                RivalState.Idle, is RivalState.Disconnected -> {
                    if (state is RivalState.Disconnected) {
                        item { RivalStatus(stringResource(R.string.rival_disconnected_detail, stringResource(state.detail))) }
                    }
                    item {
                        RivalStatus(stringResource(R.string.rival_intro))
                    }
                    item { GoldButton(R.drawable.control_plus, stringResource(R.string.rival_create), { begin(RivalAction.HOST) }, Modifier.fillMaxWidth()) }
                    item { RivalButton(stringResource(R.string.rival_join)) { begin(RivalAction.JOIN) } }
                    item { RivalButton(stringResource(R.string.bt_settings)) { openSystem(Intent(Settings.ACTION_BLUETOOTH_SETTINGS)) } }
                }
                RivalState.Hosting -> item {
                    RivalStatus(stringResource(R.string.rival_wait))
                    RivalButton(stringResource(R.string.cancel)) { connection.cancel() }
                }
                is RivalState.Approval -> item {
                    RivalStatus(stringResource(R.string.rival_wants_join, state.peer.ifBlank { stringResource(R.string.bt_device) }))
                    GoldButton(R.drawable.control_check, stringResource(R.string.rival_accept), connection::accept, Modifier.fillMaxWidth())
                    RivalButton(stringResource(R.string.rival_reject)) { connection.cancel() }
                }
                is RivalState.Connecting -> item {
                    RivalStatus(stringResource(state.hint))
                    RivalButton(stringResource(R.string.cancel)) { connection.cancel() }
                }
                is RivalState.Connected -> item {
                    RivalStatus(stringResource(R.string.rival_connected))
                    ProfileName(state.snapshot.profile)
                    GoldButton(R.drawable.control_dice, stringResource(R.string.rival_back), onDice, Modifier.fillMaxWidth())
                    RivalButton(stringResource(R.string.rival_disconnect)) { connection.cancel() }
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
            .clickable(role = Role.Button, onClickLabel = stringResource(R.string.rival_open), onClick = onClick)
            .semantics { liveRegion = LiveRegionMode.Polite }
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        if (state is RivalState.Connected) {
            ProfileName(state.snapshot.profile)
            val counts = state.snapshot.counts
            Text(stringResource(R.string.rival_counts, counts.bag, counts.reserve),
                color = Lavender, style = MaterialTheme.typography.bodyMedium)
        } else {
            Text(stringResource(R.string.rival_disconnected), color = Lavender, style = MaterialTheme.typography.bodyMedium)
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
