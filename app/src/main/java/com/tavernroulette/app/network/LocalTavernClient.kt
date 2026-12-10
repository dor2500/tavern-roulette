package com.tavernroulette.app.network

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.websocket.WebSockets
import io.ktor.client.plugins.websocket.webSocketSession
import io.ktor.websocket.Frame
import io.ktor.websocket.WebSocketSession
import io.ktor.websocket.close
import io.ktor.websocket.readText
import io.ktor.websocket.send
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Ktor CIO WebSocket client + Android NSD room discovery for joining a nearby table.
 */
class LocalTavernClient(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val httpClient = HttpClient(CIO) {
        install(WebSockets)
    }

    private var activeSession: WebSocketSession? = null
    private var readerJob: Job? = null

    private val _connectionState = MutableStateFlow(false)
    val connectionState: StateFlow<Boolean> = _connectionState.asStateFlow()

    private val _serverMessages = MutableSharedFlow<ServerMessage>(extraBufferCapacity = 32)
    val serverMessages: SharedFlow<ServerMessage> = _serverMessages.asSharedFlow()

    fun connect(wsUrl: String, joinMessage: ClientMessage.JoinRoom) {
        disconnect()
        readerJob = scope.launch {
            runCatching {
                val session = httpClient.webSocketSession(wsUrl)
                activeSession = session
                _connectionState.value = true
                session.send(json.encodeToString<ClientMessage>(joinMessage))

                for (frame in session.incoming) {
                    if (frame is Frame.Text) {
                        val text = frame.readText()
                        runCatching { json.decodeFromString<ServerMessage>(text) }
                            .onSuccess { _serverMessages.tryEmit(it) }
                    }
                }
            }.onFailure {
                _serverMessages.tryEmit(ServerMessage.RoomError(it.message ?: "Connection failed"))
            }
            _connectionState.value = false
        }
    }

    fun send(message: ClientMessage) {
        scope.launch {
            runCatching {
                activeSession?.send(json.encodeToString<ClientMessage>(message))
            }
        }
    }

    fun disconnect() {
        readerJob?.cancel()
        readerJob = null
        scope.launch {
            runCatching { activeSession?.close() }
            activeSession = null
            _connectionState.value = false
        }
    }

    fun destroy() {
        disconnect()
        httpClient.close()
        scope.cancel()
    }

    /**
     * Discovers Tavern Roulette tables on the local Wi-Fi / Hotspot via NsdManager.
     */
    fun discoverTables(): Flow<List<DiscoveredTable>> = callbackFlow {
        val nsd = context.getSystemService(Context.NSD_SERVICE) as NsdManager
        val discovered = linkedMapOf<String, DiscoveredTable>()

        val discoveryListener = object : NsdManager.DiscoveryListener {
            override fun onDiscoveryStarted(regType: String) = Unit
            override fun onDiscoveryStopped(serviceType: String) = Unit
            override fun onStartDiscoveryFailed(serviceType: String, errorCode: Int) = Unit
            override fun onStopDiscoveryFailed(serviceType: String, errorCode: Int) = Unit

            override fun onServiceLost(serviceInfo: NsdServiceInfo) {
                discovered.remove(serviceInfo.serviceName)
                trySend(discovered.values.toList())
            }

            override fun onServiceFound(serviceInfo: NsdServiceInfo) {
                if (!serviceInfo.serviceName.startsWith("TavernRoulette-")) return
                @Suppress("DEPRECATION")
                nsd.resolveService(serviceInfo, object : NsdManager.ResolveListener {
                    override fun onResolveFailed(si: NsdServiceInfo, errorCode: Int) = Unit
                    override fun onServiceResolved(resolved: NsdServiceInfo) {
                        @Suppress("DEPRECATION")
                        val hostIp = resolved.host?.hostAddress ?: return
                        val code = resolved.serviceName.removePrefix("TavernRoulette-")
                        discovered[resolved.serviceName] = DiscoveredTable(
                            serviceName = resolved.serviceName,
                            hostIp = hostIp,
                            port = resolved.port,
                            roomCode = code
                        )
                        trySend(discovered.values.toList())
                    }
                })
            }
        }

        runCatching {
            nsd.discoverServices("_tavernroulette._tcp.", NsdManager.PROTOCOL_DNS_SD, discoveryListener)
        }

        awaitClose {
            runCatching { nsd.stopServiceDiscovery(discoveryListener) }
        }
    }
}
