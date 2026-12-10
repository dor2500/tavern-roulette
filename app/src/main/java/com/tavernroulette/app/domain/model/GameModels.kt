package com.tavernroulette.app.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class AppLanguage(val code: String, val isRtl: Boolean) {
    HEBREW("he", true),
    ENGLISH("en", false)
}

@Serializable
enum class GameMode {
    CLASSIC,
    CHAOS_DECK,
    CUSTOM_RULES
}

@Serializable
enum class DrinkIntensity(val multiplier: Int) {
    LIGHT(1),
    PARTY(2),
    HARDCORE(3)
}

@Serializable
enum class PlayerAvatar(val labelHe: String, val labelEn: String, val accentHex: Long) {
    BARTENDER("ברמן", "Bartender", 0xFFFFB300),
    VIKING("ויקינג", "Viking", 0xFFE53935),
    PIRATE("פיראט", "Pirate", 0xFF00E676),
    COWBOY("קאובוי", "Cowboy", 0xFFFF7043),
    JESTER("ליצן", "Jester", 0xFFAB47BC),
    CHEF("שף", "Chef", 0xFF29B6F6),
    ROCKSTAR("רוקסטאר", "Rockstar", 0xFFEC407A),
    ALCHEMIST("אלכימאי", "Alchemist", 0xFF26A69A)
}

@Serializable
enum class PromptCategory {
    LIVE_PENALTY,
    CHAOS_CARD,
    NARROW_ESCAPE
}

@Serializable
enum class ChamberOutcomeType {
    EMPTY_CLICK,
    SHOT_DRINK,
    DOUBLE_SHOT,
    WATERFALL,
    TRUTH_DARE,
    SHIELD_SKIP
}

@Serializable
data class PartyPrompt(
    val id: String,
    val category: PromptCategory,
    val actionType: String,
    val intensity: DrinkIntensity,
    val shots: Int,
    val titleHe: String,
    val titleEn: String,
    val textHe: String,
    val textEn: String,
    val isCustom: Boolean = false
) {
    fun localizedTitle(lang: AppLanguage): String = if (lang == AppLanguage.HEBREW) titleHe else titleEn
    fun localizedText(lang: AppLanguage): String = if (lang == AppLanguage.HEBREW) textHe else textEn
}

@Serializable
data class Player(
    val id: String,
    val name: String,
    val avatar: PlayerAvatar = PlayerAvatar.BARTENDER,
    val intensity: DrinkIntensity = DrinkIntensity.PARTY,
    val shotsTaken: Int = 0,
    val narrowEscapes: Int = 0,
    val hasShield: Boolean = false,
    val isHost: Boolean = false,
    val isConnected: Boolean = true
)

@Serializable
data class HouseRules(
    val chamberCount: Int = 6,
    val loadedCount: Int = 1,
    val chaosCardsEnabled: Boolean = true,
    val autoReSpinOnHit: Boolean = true
)

@Serializable
enum class TablePhase {
    LOBBY,
    READY_TO_SPIN,
    SPINNING,
    TRIGGER_ARMED,
    REVEALING,
    GAME_OVER
}

@Serializable
data class ActiveRule(
    val titleHe: String,
    val titleEn: String,
    val textHe: String,
    val textEn: String,
    val remainingRounds: Int
)

@Serializable
data class SpinTelemetry(
    val initialVelocityDegPerSec: Float = 0f,
    val targetAngleDeg: Float = 0f,
    val spinSequence: Int = 0
)

@Serializable
data class RoundResolution(
    val playerId: String,
    val chamberIndex: Int,
    val isLiveHit: Boolean,
    val outcomeType: ChamberOutcomeType,
    val prompt: PartyPrompt?,
    val shotsAdded: Int,
    val shieldUsed: Boolean = false,
    val timestampMs: Long = System.currentTimeMillis()
)

@Serializable
data class TableState(
    val roomCode: String = "",
    val isMultiplayer: Boolean = false,
    val gameMode: GameMode = GameMode.CLASSIC,
    val houseRules: HouseRules = HouseRules(),
    val players: List<Player> = emptyList(),
    val currentPlayerIndex: Int = 0,
    val turnDirection: Int = 1,
    val phase: TablePhase = TablePhase.LOBBY,
    val chambersLoaded: List<Boolean> = List(6) { it == 0 },
    val currentChamberIndex: Int = 0,
    val cylinderAngleDeg: Float = 0f,
    val spinTelemetry: SpinTelemetry = SpinTelemetry(),
    val tensionMultiplier: Int = 1,
    val roundCount: Int = 1,
    val activeRules: List<ActiveRule> = emptyList(),
    val lastResolution: RoundResolution? = null,
    val triggerProgress: Float = 0f
) {
    val currentPlayer: Player?
        get() = players.getOrNull(currentPlayerIndex)

    fun nextPlayerIndex(steps: Int = 1): Int {
        if (players.isEmpty()) return 0
        val size = players.size
        return ((currentPlayerIndex + turnDirection * steps) % size + size) % size
    }
}
