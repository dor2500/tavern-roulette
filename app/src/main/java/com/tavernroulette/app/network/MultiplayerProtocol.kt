package com.tavernroulette.app.network

import com.tavernroulette.app.domain.model.DrinkIntensity
import com.tavernroulette.app.domain.model.PlayerAvatar
import com.tavernroulette.app.domain.model.TableState
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed class ClientMessage {
    @Serializable
    @SerialName("join")
    data class JoinRoom(
        val roomCode: String,
        val playerId: String,
        val playerName: String,
        val avatar: PlayerAvatar,
        val intensity: DrinkIntensity
    ) : ClientMessage()

    @Serializable
    @SerialName("spin")
    data class SpinCylinder(
        val playerId: String,
        val velocityDegPerSec: Float
    ) : ClientMessage()

    @Serializable
    @SerialName("trigger_progress")
    data class TriggerHold(
        val playerId: String,
        val progress: Float
    ) : ClientMessage()

    @Serializable
    @SerialName("pull_trigger")
    data class PullTrigger(
        val playerId: String
    ) : ClientMessage()

    @Serializable
    @SerialName("next_turn")
    data class AcknowledgeResolution(
        val playerId: String
    ) : ClientMessage()

    @Serializable
    @SerialName("draw_chaos")
    data class DrawChaosCard(
        val playerId: String
    ) : ClientMessage()
}

@Serializable
sealed class ServerMessage {
    @Serializable
    @SerialName("state_sync")
    data class StateSync(val state: TableState) : ServerMessage()

    @Serializable
    @SerialName("error")
    data class RoomError(val reason: String) : ServerMessage()

    @Serializable
    @SerialName("closed")
    data object RoomClosed : ServerMessage()
}

data class DiscoveredTable(
    val serviceName: String,
    val hostIp: String,
    val port: Int,
    val roomCode: String
) {
    val wsUrl: String get() = "ws://$hostIp:$port/ws?room=$roomCode"
}
