package com.tavernroulette.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tavernroulette.app.audio.ProceduralAudioEngine
import com.tavernroulette.app.data.local.AppPreferences
import com.tavernroulette.app.data.local.CustomDareEntity
import com.tavernroulette.app.data.local.TavernDatabase
import com.tavernroulette.app.data.local.UserSettings
import com.tavernroulette.app.data.repository.PartyContentRepository
import com.tavernroulette.app.domain.model.ActiveRule
import com.tavernroulette.app.domain.model.AppLanguage
import com.tavernroulette.app.domain.model.ChamberOutcomeType
import com.tavernroulette.app.domain.model.DrinkIntensity
import com.tavernroulette.app.domain.model.GameMode
import com.tavernroulette.app.domain.model.HouseRules
import com.tavernroulette.app.domain.model.PartyPrompt
import com.tavernroulette.app.domain.model.Player
import com.tavernroulette.app.domain.model.PlayerAvatar
import com.tavernroulette.app.domain.model.PromptCategory
import com.tavernroulette.app.domain.model.RoundResolution
import com.tavernroulette.app.domain.model.SpinTelemetry
import com.tavernroulette.app.domain.model.TablePhase
import com.tavernroulette.app.domain.model.TableState
import com.tavernroulette.app.domain.physics.CylinderPhysics
import com.tavernroulette.app.haptics.TavernHaptics
import com.tavernroulette.app.network.ClientMessage
import com.tavernroulette.app.network.DiscoveredTable
import com.tavernroulette.app.network.LocalTavernClient
import com.tavernroulette.app.network.LocalTavernServer
import com.tavernroulette.app.network.ServerMessage
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.abs
import kotlin.random.Random

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = AppPreferences(application)
    private val db = TavernDatabase.getInstance(application)
    private val repository = PartyContentRepository(application, db.customDareDao())
    private val audio = ProceduralAudioEngine(application)
    private val haptics = TavernHaptics(application)

    private val localServer = LocalTavernServer(application)
    private val localClient = LocalTavernClient(application)

    val userSettings: StateFlow<UserSettings> = prefs.settingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserSettings())

    val customDares: StateFlow<List<CustomDareEntity>> = repository.observeCustomDares()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _tableState = MutableStateFlow(
        TableState(
            players = listOf(
                Player(id = "p1", name = "Player 1", avatar = PlayerAvatar.BARTENDER, isHost = true),
                Player(id = "p2", name = "Player 2", avatar = PlayerAvatar.VIKING)
            )
        )
    )
    val tableState: StateFlow<TableState> = _tableState.asStateFlow()

    private val _hostQrPayload = MutableStateFlow<String?>(null)
    val hostQrPayload: StateFlow<String?> = _hostQrPayload.asStateFlow()

    private val _localPlayerId = MutableStateFlow(UUID.randomUUID().toString().take(8))
    val localPlayerId: StateFlow<String> = _localPlayerId.asStateFlow()

    private val _isClientMode = MutableStateFlow(false)
    val isClientMode: StateFlow<Boolean> = _isClientMode.asStateFlow()

    private val _networkError = MutableStateFlow<String?>(null)
    val networkError: StateFlow<String?> = _networkError.asStateFlow()

    private val _peekChamberIndex = MutableStateFlow<Int?>(null)
    val peekChamberIndex: StateFlow<Int?> = _peekChamberIndex.asStateFlow()

    private var spinJob: Job? = null
    private var triggerHoldJob: Job? = null

    init {
        viewModelScope.launch {
            userSettings.collect { s ->
                audio.isEnabled = s.soundEnabled
                haptics.isEnabled = s.hapticsEnabled
            }
        }
        observeMultiplayerServer()
        observeMultiplayerClient()
    }

    fun discoverNearbyTables(): Flow<List<DiscoveredTable>> = localClient.discoverTables()

    fun setLanguage(lang: AppLanguage) = viewModelScope.launch { prefs.setLanguage(lang) }
    fun setSoundEnabled(enabled: Boolean) = viewModelScope.launch { prefs.setSoundEnabled(enabled) }
    fun setHapticsEnabled(enabled: Boolean) = viewModelScope.launch { prefs.setHapticsEnabled(enabled) }
    fun setAutoCheckUpdates(enabled: Boolean) = viewModelScope.launch { prefs.setAutoCheckUpdates(enabled) }

    fun addCustomDare(title: String, text: String, shots: Int, intensity: DrinkIntensity) {
        if (title.isBlank() || text.isBlank()) return
        viewModelScope.launch { repository.addCustomDare(title, text, shots, intensity) }
    }

    fun deleteCustomDare(entity: CustomDareEntity) {
        viewModelScope.launch { repository.deleteCustomDare(entity) }
    }

    fun updateGameMode(mode: GameMode) {
        updateHostState {
            it.copy(
                gameMode = mode,
                houseRules = it.houseRules.copy(chaosCardsEnabled = mode != GameMode.CLASSIC)
            )
        }
    }

    fun updateHouseRules(chamberCount: Int, loadedCount: Int, chaosEnabled: Boolean) {
        val safeChambers = chamberCount.coerceIn(6, 12)
        val safeLoaded = loadedCount.coerceIn(1, safeChambers - 1)
        updateHostState {
            it.copy(
                houseRules = it.houseRules.copy(
                    chamberCount = safeChambers,
                    loadedCount = safeLoaded,
                    chaosCardsEnabled = chaosEnabled
                ),
                chambersLoaded = CylinderPhysics.generateChambers(safeChambers, safeLoaded)
            )
        }
    }

    fun addPlayer(name: String, avatar: PlayerAvatar, intensity: DrinkIntensity) {
        val clean = name.trim()
        if (clean.isEmpty() || _tableState.value.players.size >= 8) return
        updateHostState { state ->
            val newPlayer = Player(
                id = UUID.randomUUID().toString().take(8),
                name = clean,
                avatar = avatar,
                intensity = intensity
            )
            state.copy(players = state.players + newPlayer)
        }
    }

    fun removePlayer(playerId: String) {
        updateHostState { state ->
            if (state.players.size <= 2) return@updateHostState state
            state.copy(players = state.players.filterNot { it.id == playerId })
        }
    }

    fun startHostingTable(hostName: String, avatar: PlayerAvatar, intensity: DrinkIntensity) {
        _isClientMode.value = false
        val roomCode = (1000..9999).random().toString()
        val hostId = _localPlayerId.value
        val hostPlayer = Player(
            id = hostId,
            name = hostName.ifBlank { "Host" },
            avatar = avatar,
            intensity = intensity,
            isHost = true
        )
        _tableState.update {
            it.copy(
                roomCode = roomCode,
                isMultiplayer = true,
                players = listOf(hostPlayer),
                phase = TablePhase.LOBBY
            )
        }
        val payload = localServer.start(roomCode) { _tableState.value }
        _hostQrPayload.value = payload
        _networkError.value = null
    }

    fun joinTable(wsUrl: String, playerName: String, avatar: PlayerAvatar, intensity: DrinkIntensity) {
        _isClientMode.value = true
        _networkError.value = null
        val code = wsUrl.substringAfter("room=", "0000").take(4)
        localClient.connect(
            wsUrl = wsUrl,
            joinMessage = ClientMessage.JoinRoom(
                roomCode = code,
                playerId = _localPlayerId.value,
                playerName = playerName.ifBlank { "Guest" },
                avatar = avatar,
                intensity = intensity
            )
        )
    }

    fun leaveMultiplayer() {
        localServer.stop()
        localClient.disconnect()
        _hostQrPayload.value = null
        _isClientMode.value = false
        _networkError.value = null
        updateHostState { it.copy(isMultiplayer = false, roomCode = "", phase = TablePhase.LOBBY) }
    }

    fun startGame() {
        if (_isClientMode.value) return
        val rules = _tableState.value.houseRules
        updateHostState { state ->
            if (state.players.size < 2) return@updateHostState state
            state.copy(
                phase = TablePhase.READY_TO_SPIN,
                chambersLoaded = CylinderPhysics.generateChambers(rules.chamberCount, rules.loadedCount),
                currentPlayerIndex = 0,
                currentChamberIndex = 0,
                cylinderAngleDeg = 0f,
                tensionMultiplier = 1,
                roundCount = 1,
                activeRules = emptyList(),
                lastResolution = null,
                players = state.players.map {
                    it.copy(shotsTaken = 0, narrowEscapes = 0, hasShield = false)
                }
            )
        }
    }

    fun onSwipeSpin(velocityDegPerSec: Float) {
        val state = _tableState.value
        if (state.phase != TablePhase.READY_TO_SPIN && state.phase != TablePhase.TRIGGER_ARMED) return
        if (_isClientMode.value) {
            localClient.send(ClientMessage.SpinCylinder(_localPlayerId.value, velocityDegPerSec))
            return
        }
        executeSpin(velocityDegPerSec)
    }

    private fun executeSpin(velocityDegPerSec: Float) {
        val state = _tableState.value
        val (targetAngle, landedChamber) = CylinderPhysics.computeSpinTarget(
            currentAngleDeg = state.cylinderAngleDeg,
            velocityDegPerSec = velocityDegPerSec,
            chamberCount = state.houseRules.chamberCount
        )
        val seq = state.spinTelemetry.spinSequence + 1
        updateHostState {
            it.copy(
                phase = TablePhase.SPINNING,
                spinTelemetry = SpinTelemetry(velocityDegPerSec, targetAngle, seq),
                currentChamberIndex = landedChamber
            )
        }
        animateSpinLoop(startAngle = state.cylinderAngleDeg, targetAngle = targetAngle)
    }

    private fun animateSpinLoop(startAngle: Float, targetAngle: Float) {
        spinJob?.cancel()
        spinJob = viewModelScope.launch {
            val durationMs = 1500L
            val steps = 45
            val stepDelay = durationMs / steps
            val chamberStep = 360f / _tableState.value.houseRules.chamberCount
            var lastNotch = (startAngle / chamberStep).toInt()

            for (i in 1..steps) {
                val t = i.toFloat() / steps
                // Cubic ease-out deceleration
                val eased = 1f - (1f - t) * (1f - t) * (1f - t)
                val angle = startAngle + (targetAngle - startAngle) * eased
                val notch = (angle / chamberStep).toInt()
                if (notch != lastNotch) {
                    lastNotch = notch
                    audio.playTick(0.45f)
                    haptics.tick()
                }
                updateHostState { it.copy(cylinderAngleDeg = angle) }
                delay(stepDelay)
            }
            updateHostState {
                it.copy(
                    cylinderAngleDeg = targetAngle,
                    phase = TablePhase.TRIGGER_ARMED
                )
            }
        }
    }

    fun startTriggerHold() {
        val state = _tableState.value
        if (state.phase != TablePhase.TRIGGER_ARMED && state.phase != TablePhase.READY_TO_SPIN) return
        triggerHoldJob?.cancel()
        triggerHoldJob = viewModelScope.launch {
            var progress = 0f
            while (progress < 1f) {
                progress = (progress + 0.08f).coerceAtMost(1f)
                if (_isClientMode.value) {
                    localClient.send(ClientMessage.TriggerHold(_localPlayerId.value, progress))
                } else {
                    updateHostState { it.copy(triggerProgress = progress) }
                }
                audio.playHeartbeat(0.4f + progress * 0.6f)
                haptics.heartbeat(progress)
                delay(85L)
            }
            if (_isClientMode.value) {
                localClient.send(ClientMessage.PullTrigger(_localPlayerId.value))
            } else {
                resolveTriggerPull()
            }
        }
    }

    fun cancelTriggerHold() {
        triggerHoldJob?.cancel()
        if (_isClientMode.value) {
            localClient.send(ClientMessage.TriggerHold(_localPlayerId.value, 0f))
        } else {
            updateHostState { it.copy(triggerProgress = 0f) }
        }
    }

    private fun resolveTriggerPull() {
        viewModelScope.launch {
            val state = _tableState.value
            val currentPlayer = state.currentPlayer ?: return@launch
            val chamberIdx = state.currentChamberIndex
            val isLive = state.chambersLoaded.getOrElse(chamberIdx) { false }
            _peekChamberIndex.value = null

            if (isLive) {
                if (currentPlayer.hasShield) {
                    audio.playGlassClink()
                    haptics.emptyClick()
                    val updatedPlayers = state.players.map {
                        if (it.id == currentPlayer.id) it.copy(hasShield = false, narrowEscapes = it.narrowEscapes + 1) else it
                    }
                    updateHostState {
                        it.copy(
                            players = updatedPlayers,
                            phase = TablePhase.REVEALING,
                            triggerProgress = 0f,
                            lastResolution = RoundResolution(
                                playerId = currentPlayer.id,
                                chamberIndex = chamberIdx,
                                isLiveHit = true,
                                outcomeType = ChamberOutcomeType.SHIELD_SKIP,
                                prompt = null,
                                shotsAdded = 0,
                                shieldUsed = true
                            )
                        )
                    }
                    return@launch
                }

                audio.playShotBlast()
                haptics.shotBlast()
                val prompt = repository.drawPrompt(PromptCategory.LIVE_PENALTY, currentPlayer.intensity)
                val outcome = when (prompt.actionType) {
                    "DOUBLE_SHOT" -> ChamberOutcomeType.DOUBLE_SHOT
                    "WATERFALL" -> ChamberOutcomeType.WATERFALL
                    "TRUTH_OR_DARE" -> ChamberOutcomeType.TRUTH_DARE
                    else -> ChamberOutcomeType.SHOT_DRINK
                }
                val shots = (prompt.shots * state.tensionMultiplier).coerceAtMost(4)
                val updatedPlayers = state.players.map {
                    if (it.id == currentPlayer.id) it.copy(shotsTaken = it.shotsTaken + shots) else it
                }
                updateHostState {
                    it.copy(
                        players = updatedPlayers,
                        phase = TablePhase.REVEALING,
                        triggerProgress = 0f,
                        lastResolution = RoundResolution(
                            playerId = currentPlayer.id,
                            chamberIndex = chamberIdx,
                            isLiveHit = true,
                            outcomeType = outcome,
                            prompt = prompt,
                            shotsAdded = shots
                        )
                    )
                }
            } else {
                audio.playEmptyClick()
                haptics.emptyClick()
                val bonusPrompt = if (state.tensionMultiplier >= 2 || Random.nextFloat() < 0.45f) {
                    repository.drawPrompt(PromptCategory.NARROW_ESCAPE, currentPlayer.intensity)
                } else null
                val grantShield = bonusPrompt?.actionType == "GOLDEN_SHIELD"
                val updatedPlayers = state.players.map {
                    if (it.id == currentPlayer.id) {
                        it.copy(
                            narrowEscapes = it.narrowEscapes + 1,
                            hasShield = it.hasShield || grantShield
                        )
                    } else it
                }
                updateHostState {
                    it.copy(
                        players = updatedPlayers,
                        phase = TablePhase.REVEALING,
                        triggerProgress = 0f,
                        tensionMultiplier = (it.tensionMultiplier + 1).coerceAtMost(5),
                        lastResolution = RoundResolution(
                            playerId = currentPlayer.id,
                            chamberIndex = chamberIdx,
                            isLiveHit = false,
                            outcomeType = if (grantShield) ChamberOutcomeType.SHIELD_SKIP else ChamberOutcomeType.EMPTY_CLICK,
                            prompt = bonusPrompt,
                            shotsAdded = 0
                        )
                    )
                }
            }
        }
    }

    fun drawChaosCard() {
        if (_isClientMode.value) {
            localClient.send(ClientMessage.DrawChaosCard(_localPlayerId.value))
            return
        }
        executeChaosCard()
    }

    private fun executeChaosCard() {
        viewModelScope.launch {
            val state = _tableState.value
            val currentPlayer = state.currentPlayer ?: return@launch
            val card = repository.drawPrompt(PromptCategory.CHAOS_CARD, currentPlayer.intensity)
            audio.playFanfare()
            haptics.tick()

            var newDirection = state.turnDirection
            var players = state.players
            var rules = state.activeRules

            when (card.actionType) {
                "REVERSE" -> newDirection = -state.turnDirection
                "GOLDEN_SHIELD" -> {
                    players = players.map {
                        if (it.id == currentPlayer.id) it.copy(hasShield = true) else it
                    }
                }
                "KINGS_RULE" -> {
                    rules = rules + ActiveRule(
                        titleHe = card.titleHe,
                        titleEn = card.titleEn,
                        textHe = card.textHe,
                        textEn = card.textEn,
                        remainingRounds = 3
                    )
                }
                "PEEK_NEXT" -> {
                    val nextIdx = CylinderPhysics.nextChamber(state.currentChamberIndex, state.houseRules.chamberCount)
                    _peekChamberIndex.value = nextIdx
                }
            }

            updateHostState {
                it.copy(
                    turnDirection = newDirection,
                    players = players,
                    activeRules = rules,
                    phase = TablePhase.REVEALING,
                    lastResolution = RoundResolution(
                        playerId = currentPlayer.id,
                        chamberIndex = state.currentChamberIndex,
                        isLiveHit = false,
                        outcomeType = ChamberOutcomeType.TRUTH_DARE,
                        prompt = card,
                        shotsAdded = card.shots
                    )
                )
            }
        }
    }

    fun advanceTurn() {
        if (_isClientMode.value) {
            localClient.send(ClientMessage.AcknowledgeResolution(_localPlayerId.value))
            return
        }
        executeAdvanceTurn()
    }

    private fun executeAdvanceTurn() {
        updateHostState { state ->
            val wasHit = state.lastResolution?.isLiveHit == true && !(state.lastResolution?.shieldUsed ?: false)
            val rules = state.houseRules
            val newChambers = if (wasHit && rules.autoReSpinOnHit) {
                CylinderPhysics.generateChambers(rules.chamberCount, rules.loadedCount)
            } else {
                state.chambersLoaded
            }
            val nextChamber = CylinderPhysics.nextChamber(state.currentChamberIndex, rules.chamberCount)
            val nextAngle = CylinderPhysics.angleForChamber(nextChamber, rules.chamberCount)
            val tickedRules = state.activeRules
                .map { it.copy(remainingRounds = it.remainingRounds - 1) }
                .filter { it.remainingRounds > 0 }

            state.copy(
                currentPlayerIndex = state.nextPlayerIndex(1),
                currentChamberIndex = nextChamber,
                cylinderAngleDeg = nextAngle,
                chambersLoaded = newChambers,
                tensionMultiplier = if (wasHit) 1 else state.tensionMultiplier,
                roundCount = state.roundCount + 1,
                activeRules = tickedRules,
                phase = TablePhase.READY_TO_SPIN,
                lastResolution = null,
                triggerProgress = 0f
            )
        }
    }

    fun finishSession() {
        if (_isClientMode.value) return
        audio.playFanfare()
        updateHostState { it.copy(phase = TablePhase.GAME_OVER) }
    }

    fun resetToLobby() {
        if (_isClientMode.value) {
            leaveMultiplayer()
            return
        }
        updateHostState {
            it.copy(
                phase = TablePhase.LOBBY,
                lastResolution = null,
                roundCount = 1,
                tensionMultiplier = 1
            )
        }
    }

    private fun observeMultiplayerServer() {
        viewModelScope.launch {
            localServer.incomingMessages.collect { msg ->
                when (msg) {
                    is ClientMessage.JoinRoom -> {
                        if (msg.roomCode == _tableState.value.roomCode) {
                            updateHostState { state ->
                                if (state.players.any { it.id == msg.playerId } || state.players.size >= 8) {
                                    state
                                } else {
                                    state.copy(
                                        players = state.players + Player(
                                            id = msg.playerId,
                                            name = msg.playerName,
                                            avatar = msg.avatar,
                                            intensity = msg.intensity,
                                            isHost = false
                                        )
                                    )
                                }
                            }
                        }
                    }
                    is ClientMessage.SpinCylinder -> executeSpin(msg.velocityDegPerSec)
                    is ClientMessage.TriggerHold -> updateHostState { it.copy(triggerProgress = msg.progress) }
                    is ClientMessage.PullTrigger -> resolveTriggerPull()
                    is ClientMessage.AcknowledgeResolution -> executeAdvanceTurn()
                    is ClientMessage.DrawChaosCard -> executeChaosCard()
                }
            }
        }
    }

    private fun observeMultiplayerClient() {
        viewModelScope.launch {
            localClient.serverMessages.collect { msg ->
                when (msg) {
                    is ServerMessage.StateSync -> {
                        val prevSpin = _tableState.value.spinTelemetry.spinSequence
                        _tableState.value = msg.state
                        if (msg.state.spinTelemetry.spinSequence != prevSpin) {
                            audio.playTick(0.6f)
                            haptics.tick()
                        }
                        if (msg.state.phase == TablePhase.REVEALING && msg.state.lastResolution != null) {
                            if (msg.state.lastResolution.isLiveHit && !msg.state.lastResolution.shieldUsed) {
                                audio.playShotBlast()
                                haptics.shotBlast()
                            } else {
                                audio.playEmptyClick()
                                haptics.emptyClick()
                            }
                        }
                    }
                    is ServerMessage.RoomError -> _networkError.value = msg.reason
                    is ServerMessage.RoomClosed -> {
                        _networkError.value = "Host closed the table"
                        _isClientMode.value = false
                    }
                }
            }
        }
    }

    private fun updateHostState(transform: (TableState) -> TableState) {
        _tableState.update { current ->
            val updated = transform(current)
            if (updated.isMultiplayer && !_isClientMode.value) {
                localServer.broadcastState(updated)
            }
            updated
        }
    }

    override fun onCleared() {
        super.onCleared()
        localServer.destroy()
        localClient.destroy()
        audio.release()
    }
}
