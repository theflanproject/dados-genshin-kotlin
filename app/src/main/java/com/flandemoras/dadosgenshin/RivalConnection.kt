package com.flandemoras.dadosgenshin

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.bluetooth.BluetoothServerSocket
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.selects.select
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
    data class Connected(val snapshot: RivalSnapshot) : RivalState
    data class Disconnected(val detail: String) : RivalState
}

private val SERVICE_UUID = mapOf(
    RivalProtocol.LEGACY to UUID.fromString("8c2416e9-ad5f-463c-9a50-652744198532"),
    RivalProtocol.PROFILE to UUID.fromString("f0af242e-2638-42e2-9f47-aa88250a3c66")
)

// Bluetooth close aborts the active blocking call. Track sockets from the moment they are created.
private class RivalSession : Closeable {
    private var closed = false
    private val resources = mutableSetOf<Closeable>()
    val approval = CompletableDeferred<Unit>()
    val outgoing = Channel<RivalSnapshot>(Channel.CONFLATED)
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
internal class RivalConnection(private val scope: CoroutineScope, initial: RivalSnapshot) {
    var state by mutableStateOf<RivalState>(RivalState.Idle)
        private set
    private var active: RivalSession? = null
    private var latest = initial

    fun updateCounts(counts: RivalCounts) = update(latest.copy(counts = counts))

    fun updateProfile(profile: PlayerProfile) = update(latest.copy(profile = profile))

    private fun update(snapshot: RivalSnapshot) {
        if (snapshot == latest) return
        latest = snapshot
        if (state is RivalState.Connected) active?.outgoing?.trySend(snapshot)
    }

    fun host(adapter: BluetoothAdapter) {
        start(RivalState.Hosting, 90_000, "Nadie se unió a la partida.") { session ->
            val (socket, protocol) = listen(session, adapter)
            val peer = withContext(Dispatchers.IO) { socket.remoteDevice.displayName() }
            state = RivalState.Approval(peer)
            arm(session, 30_000, "Venció el tiempo para aceptar al rival.")
            session.approval.await()
            state = RivalState.Connecting("Esperando los conteos del rival…")
            arm(session, 15_000, "El rival no envió sus conteos.")
            exchange(session, socket, protocol, host = true)
        }
    }

    fun join(device: BluetoothDevice) {
        start(RivalState.Connecting("Conectando con el anfitrión…"), 45_000,
            "Abre Crear partida en el otro dispositivo y vuelve a intentar.") { session ->
            val (socket, protocol) = withContext(Dispatchers.IO) {
                try {
                    connect(session, device, RivalProtocol.PROFILE) to RivalProtocol.PROFILE
                } catch (_: IOException) {
                    connect(session, device, RivalProtocol.LEGACY) to RivalProtocol.LEGACY
                }
            }
            state = RivalState.Connecting("Esperando que el anfitrión acepte…")
            arm(session, 40_000, "El anfitrión no aceptó a tiempo.")
            exchange(session, socket, protocol, host = false)
        }
    }

    private suspend fun listen(session: RivalSession, adapter: BluetoothAdapter) =
        withContext(Dispatchers.IO) {
            val listeners = mutableMapOf<RivalProtocol, BluetoothServerSocket>()
            try {
                for ((protocol, uuid) in SERVICE_UUID) {
                    val name = if (protocol == RivalProtocol.LEGACY) "Dice for Invokations" else "Dice for Invokations Perfil"
                    listeners[protocol] = session.track(adapter.listenUsingRfcommWithServiceRecord(name, uuid))
                }
                coroutineScope {
                    // Closing both listeners after one accepts also releases the other blocking accept.
                    val accepted = listeners.mapValues { (_, server) ->
                        async {
                            try {
                                Result.success(session.track(server.accept()))
                            } catch (error: IOException) {
                                Result.failure(error)
                            }
                        }
                    }
                    val (protocol, socket) = try {
                        val (firstProtocol, firstResult) = select {
                            for ((protocol, result) in accepted) {
                                result.onAwait { protocol to it }
                            }
                        }
                        if (firstResult.isSuccess) {
                            firstProtocol to firstResult.getOrThrow()
                        } else {
                            val other = accepted.entries.single { it.key != firstProtocol }
                            other.key to other.value.await().getOrThrow()
                        }
                    } finally {
                        listeners.values.forEach(session::release)
                    }
                    for ((other, result) in accepted) {
                        if (other != protocol) result.await().getOrNull()?.let(session::release)
                    }
                    if (socket.remoteDevice.bondState != BluetoothDevice.BOND_BONDED) {
                        throw IOException("El rival debe estar vinculado")
                    }
                    socket to protocol
                }
            } finally {
                listeners.values.forEach(session::release)
            }
        }

    private fun connect(session: RivalSession, device: BluetoothDevice, protocol: RivalProtocol): BluetoothSocket {
        val socket = session.track(device.createRfcommSocketToServiceRecord(SERVICE_UUID.getValue(protocol)))
        try {
            socket.connect()
            return socket
        } catch (error: IOException) {
            session.release(socket)
            throw error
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
        session: RivalSession, socket: BluetoothSocket, protocol: RivalProtocol, host: Boolean
    ): Unit = coroutineScope {
        val (input, output) = withContext(Dispatchers.IO) {
            DataInputStream(socket.inputStream) to DataOutputStream(socket.outputStream)
        }
        fun wire(snapshot: RivalSnapshot) =
            if (protocol == RivalProtocol.LEGACY) RivalSnapshot(snapshot.counts) else snapshot

        val initial = if (host) wire(latest) else null
        if (initial != null) {
            withContext(Dispatchers.IO) {
                protocol.write(output, initial)
                output.flush()
            }
        }
        val first = withContext(Dispatchers.IO) { protocol.read(input) }
        session.deadline?.cancel()
        state = RivalState.Connected(first)
        session.outgoing.trySend(latest)
        // If either direction fails, closing the socket also releases the other blocking direction.
        val writer = launch(Dispatchers.IO) {
            try {
                var sent = initial
                for (pending in session.outgoing) {
                    val snapshot = wire(pending)
                    if (snapshot == sent) continue
                    protocol.write(output, snapshot)
                    output.flush()
                    sent = snapshot
                }
            } catch (error: IOException) {
                session.release(socket)
                throw error
            }
        }
        try {
            while (true) {
                val snapshot = withContext(Dispatchers.IO) { protocol.read(input) }
                if ((state as? RivalState.Connected)?.snapshot != snapshot) state = RivalState.Connected(snapshot)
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
