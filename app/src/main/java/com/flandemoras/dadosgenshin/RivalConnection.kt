package com.flandemoras.dadosgenshin

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import java.io.Closeable
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.IOException
import java.util.UUID

internal sealed interface RivalState {
    data object Idle : RivalState
    data object Hosting : RivalState
    data class Approval(val peer: String) : RivalState
    data class Connecting(val hint: String) : RivalState
    data class Connected(val peer: String, val counts: RivalCounts) : RivalState
    data class Disconnected(val detail: String) : RivalState
}

private val SERVICE_UUID: UUID = UUID.fromString("8c2416e9-ad5f-463c-9a50-652744198532")

// Bluetooth close aborts the active blocking call. Track sockets from the moment they are created.
private class RivalSession : Closeable {
    private var closed = false
    private val resources = mutableSetOf<Closeable>()
    val approval = CompletableDeferred<Unit>()
    val outgoing = Channel<RivalCounts>(Channel.CONFLATED)
    var deadline: Job? = null
    var job: Job? = null

    @Synchronized
    fun <T : Closeable> track(resource: T): T {
        if (closed) {
            resource.close()
            throw IOException("Sesión cancelada")
        }
        resources += resource
        return resource
    }

    @Synchronized
    fun release(resource: Closeable) {
        if (resources.remove(resource)) runCatching { resource.close() }
    }

    @Synchronized
    override fun close() {
        closed = true
        resources.forEach { runCatching { it.close() } }
        resources.clear()
        outgoing.close()
    }
}

@SuppressLint("MissingPermission") // The screen checks CONNECT before invoking Bluetooth methods.
internal class RivalConnection(private val scope: CoroutineScope, initial: RivalCounts) {
    var state by mutableStateOf<RivalState>(RivalState.Idle)
        private set
    private var active: RivalSession? = null
    private var latest = initial

    fun update(counts: RivalCounts) {
        if (counts == latest) return
        latest = counts
        if (state is RivalState.Connected) active?.outgoing?.trySend(counts)
    }

    fun host(adapter: BluetoothAdapter) {
        start(RivalState.Hosting, 90_000, "Nadie se unió a la partida.") { session ->
            val socket = withContext(Dispatchers.IO) {
                val server = session.track(adapter.listenUsingRfcommWithServiceRecord("Dice for Invokations", SERVICE_UUID))
                try {
                    val incoming = session.track(server.accept())
                    if (incoming.remoteDevice.bondState != BluetoothDevice.BOND_BONDED) {
                        throw IOException("El rival debe estar vinculado")
                    }
                    incoming
                } finally {
                    session.release(server)
                }
            }
            val peer = socket.remoteDevice.displayName()
            state = RivalState.Approval(peer)
            arm(session, 30_000, "Venció el tiempo para aceptar al rival.")
            session.approval.await()
            state = RivalState.Connecting("Esperando los conteos del rival…")
            arm(session, 15_000, "El rival no envió sus conteos.")
            exchange(session, socket, peer, host = true)
        }
    }

    fun join(device: BluetoothDevice) {
        start(RivalState.Connecting("Conectando con el anfitrión…"), 45_000,
            "Abre Crear partida en el otro dispositivo y vuelve a intentar.") { session ->
            val socket = withContext(Dispatchers.IO) {
                val connected = session.track(device.createRfcommSocketToServiceRecord(SERVICE_UUID))
                connected.connect()
                connected
            }
            state = RivalState.Connecting("Esperando que el anfitrión acepte…")
            arm(session, 40_000, "El anfitrión no aceptó a tiempo.")
            exchange(session, socket, device.displayName(), host = false)
        }
    }

    fun accept() {
        if (state is RivalState.Approval) active?.approval?.complete(Unit)
    }

    fun cancel() = finish(RivalState.Idle)

    fun cancelSetup() {
        if (active != null && state !is RivalState.Connected) cancel()
    }

    private fun start(
        initial: RivalState, timeout: Long, timeoutMessage: String,
        run: suspend (RivalSession) -> Unit
    ) {
        cancel()
        val session = RivalSession()
        active = session
        state = initial
        arm(session, timeout, timeoutMessage)
        session.job = scope.launch {
            try {
                run(session)
            } catch (error: CancellationException) {
                throw error
            } catch (_: SecurityException) {
                if (active === session) finish(RivalState.Disconnected("Revisa el permiso de dispositivos cercanos."))
            } catch (_: IOException) {
                if (active === session) {
                    val message = if (state is RivalState.Connected) "Se perdió el enlace Bluetooth."
                    else "No se completó la conexión. Revisa Bluetooth y vuelve a intentar."
                    finish(RivalState.Disconnected(message))
                }
            }
        }
    }

    private fun arm(session: RivalSession, timeout: Long, message: String) {
        session.deadline?.cancel()
        session.deadline = scope.launch {
            delay(timeout)
            if (active === session) finish(RivalState.Disconnected(message))
        }
    }

    private suspend fun exchange(
        session: RivalSession, socket: BluetoothSocket, peer: String, host: Boolean
    ): Unit = coroutineScope {
        val (input, output) = withContext(Dispatchers.IO) {
            DataInputStream(socket.inputStream) to DataOutputStream(socket.outputStream)
        }
        val initial = if (host) latest else null
        if (initial != null) {
            withContext(Dispatchers.IO) {
                RivalProtocol.write(output, initial)
                output.flush()
            }
        }
        val first = withContext(Dispatchers.IO) { RivalProtocol.read(input) }
        session.deadline?.cancel()
        state = RivalState.Connected(peer, first)
        session.outgoing.trySend(latest)
        // If either direction fails, closing the socket also releases the other blocking direction.
        val writer = launch(Dispatchers.IO) {
            try {
                var sent = initial
                for (counts in session.outgoing) {
                    if (counts == sent) continue
                    RivalProtocol.write(output, counts)
                    output.flush()
                    sent = counts
                }
            } catch (error: IOException) {
                session.release(socket)
                throw error
            }
        }
        try {
            while (true) {
                val counts = withContext(Dispatchers.IO) { RivalProtocol.read(input) }
                if ((state as? RivalState.Connected)?.counts != counts) state = RivalState.Connected(peer, counts)
            }
        } finally {
            session.release(socket)
            writer.cancel()
        }
    }

    private fun finish(next: RivalState) {
        val session = active
        active = null
        state = next
        session?.deadline?.cancel()
        session?.close()
        session?.job?.cancel()
    }
}

@SuppressLint("MissingPermission")
internal fun BluetoothDevice.displayName(): String = name?.takeIf(String::isNotBlank) ?: "Dispositivo Bluetooth"
