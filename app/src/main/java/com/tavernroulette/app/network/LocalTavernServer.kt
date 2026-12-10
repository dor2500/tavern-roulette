package com.tavernroulette.app.network

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import io.ktor.server.application.install
import io.ktor.server.cio.CIO
import io.ktor.server.engine.EmbeddedServer
import io.ktor.server.engine.embeddedServer
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import io.ktor.server.websocket.WebSockets
import io.ktor.server.websocket.webSocket
import io.ktor.websocket.Frame
import io.ktor.websocket.WebSocketSession
import io.ktor.websocket.readText
import io.ktor.websocket.send
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.net.Inet4Address
import java.net.NetworkInterface
import java.net.ServerSocket
import java.util.concurrent.CopyOnWriteArraySet

/**
 * Embedded Ktor CIO WebSocket server for Local Wi-Fi / Hotspot multiplayer.
 * Advertises the table via Android NSD so nearby phones can discover it automatically or scan its QR code.
 */
class LocalTavernServer(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var server: EmbeddedServer<*, *>? = null
    private val sessions = CopyOnWriteArraySet<WebSocketSession>()

    private val _incomingMessages = MutableSharedFlow<ClientMessage>(extraBufferCapacity = 32)
    val incomingMessages: SharedFlow<ClientMessage> = _incomingMessages.asSharedFlow()

    private var nsdManager: NsdManager? = null
    private var registrationListener: NsdManager.RegistrationListener? = null

    var activeRoomCode: String = ""
        private set
    var activePort: Int = 0
        private set
    var localIpAddress: String = ""
        private set

    val joinPayloadUrl: String
        get() = "ws://$localIpAddress:$activePort/ws?room=$activeRoomCode"

    fun start(roomCode: String, initialStateProvider: () -> com.tavernroulette.app.domain.model.TableState): String {
        stop()
        activeRoomCode = roomCode
        activePort = findFreePort()
        localIpAddress = resolveLocalIpv4()

        server = embeddedServer(CIO, port = activePort, host = "0.0.0.0") {
            install(WebSockets)
            routing {
                get("/health") {
                    call.respondText("OK:$activeRoomCode")
                }
                webSocket("/ws") {
                    val requestedRoom = call.request.queryParameters["room"]
                    if (requestedRoom != null && requestedRoom != activeRoomCode) {
                        send(Frame.Text(json.encodeToString<ServerMessage>(ServerMessage.RoomError("Invalid room code"))))
                        return@webSocket
                    }
                    sessions.add(this)
                    try {
                        // Send initial state immediately on connect
                        val initialMsg = json.encodeToString<ServerMessage>(
                            ServerMessage.StateSync(initialStateProvider())
                        )
                        send(Frame.Text(initialMsg))

                        for (frame in incoming) {
                            if (frame is Frame.Text) {
                                val text = frame.readText()
                                runCatching {
                                    json.decodeFromString<ClientMessage>(text)
                                }.onSuccess { msg ->
                                    _incomingMessages.tryEmit(msg)
                                }
                            }
                        }
                    } finally {
                        sessions.remove(this)
                    }
                }
            }
        }.start(wait = false)

        registerNsdService(activeRoomCode, activePort)
        return joinPayloadUrl
    }

    fun broadcastState(state: com.tavernroulette.app.domain.model.TableState) {
        val payload = json.encodeToString<ServerMessage>(ServerMessage.StateSync(state))
        scope.launch {
            sessions.forEach { session ->
                runCatching { session.send(payload) }
            }
        }
    }

    fun stop() {
        unregisterNsdService()
        sessions.clear()
        runCatching { server?.stop(200, 500) }
        server = null
    }

    fun destroy() {
        stop()
        scope.cancel()
    }

    private fun registerNsdService(roomCode: String, port: Int) {
        runCatching {
            val mgr = context.getSystemService(Context.NSD_SERVICE) as NsdManager
            nsdManager = mgr
            val info = NsdServiceInfo().apply {
                serviceName = "TavernRoulette-$roomCode"
                serviceType = "_tavernroulette._tcp."
                setPort(port)
            }
            val listener = object : NsdManager.RegistrationListener {
                override fun onServiceRegistered(nsdServiceInfo: NsdServiceInfo) = Unit
                override fun onRegistrationFailed(serviceInfo: NsdServiceInfo, errorCode: Int) = Unit
                override fun onServiceUnregistered(arg0: NsdServiceInfo) = Unit
                override fun onUnregistrationFailed(serviceInfo: NsdServiceInfo, errorCode: Int) = Unit
            }
            registrationListener = listener
            mgr.registerService(info, NsdManager.PROTOCOL_DNS_SD, listener)
        }
    }

    private fun unregisterNsdService() {
        runCatching {
            registrationListener?.let { listener ->
                nsdManager?.unregisterService(listener)
            }
        }
        registrationListener = null
    }

    private fun findFreePort(): Int = runCatching {
        ServerSocket(0).use { it.localPort }
    }.getOrDefault(8765)

    private fun resolveLocalIpv4(): String {
        return runCatching {
            val interfaces = NetworkInterface.getNetworkInterfaces()
            while (interfaces.hasMoreElements()) {
                val iface = interfaces.nextElement()
                if (!iface.isUp || iface.isLoopback) continue
                val addrs = iface.inetAddresses
                while (addrs.hasMoreElements()) {
                    val addr = addrs.nextElement()
                    if (addr is Inet4Address && !addr.isLoopbackAddress && addr.isSiteLocalAddress) {
                        return addr.hostAddress ?: continue
                    }
                }
            }
            "127.0.0.1"
        }.getOrDefault("127.0.0.1")
    }
}
