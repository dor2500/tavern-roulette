package com.tavernroulette.app.ui.strings

import com.tavernroulette.app.domain.model.AppLanguage
import com.tavernroulette.app.domain.model.DrinkIntensity
import com.tavernroulette.app.domain.model.GameMode

class TavernStrings(val lang: AppLanguage) {
    private val he: Boolean get() = lang == AppLanguage.HEBREW

    val appTitle get() = if (he) "רולטת הטברנה" else "Tavern Roulette"
    val appSubtitle get() = if (he) "משחק מסיבות לשולחן חברים" else "Underground Party Drinking Game"

    val passAndPlay get() = if (he) "משחק על מכשיר אחד" else "Pass & Play (1 Phone)"
    val hostTable get() = if (he) "אירוח שולחן (QR)" else "Host Table (QR)"
    val joinTable get() = if (he) "הצטרפות לשולחן" else "Join Table"
    val houseRules get() = if (he) "חוקי בית ואתגרים" else "House Rules & Dares"
    val settings get() = if (he) "הגדרות" else "Settings"
    val checkUpdates get() = if (he) "בדיקת עדכונים" else "Check for Updates"

    val playersTitle get() = if (he) "שחקנים בשולחן (2-8)" else "Players at the Table (2-8)"
    val playerNameHint get() = if (he) "שם השחקן" else "Player Name"
    val addPlayer get() = if (he) "הוסף שחקן" else "Add Player"
    val startParty get() = if (he) "התחל מסיבה!" else "Start Party!"
    val gameModeLabel get() = if (he) "מצב משחק" else "Game Mode"
    val intensityLabel get() = if (he) "עוצמת שתייה" else "Drink Intensity"

    fun modeName(mode: GameMode): String = when (mode) {
        GameMode.CLASSIC -> if (he) "רולטה קלאסית" else "Classic Roulette"
        GameMode.CHAOS_DECK -> if (he) "חפיסת כאוס" else "Chaos Deck"
        GameMode.CUSTOM_RULES -> if (he) "חוקי בית" else "Custom Rules"
    }

    fun intensityName(intensity: DrinkIntensity): String = when (intensity) {
        DrinkIntensity.LIGHT -> if (he) "קליל" else "Light"
        DrinkIntensity.PARTY -> if (he) "מסיבה" else "Party"
        DrinkIntensity.HARDCORE -> if (he) "הארדקור" else "Hardcore"
    }

    val roomCodeLabel get() = if (he) "קוד חדר" else "Room Code"
    val scanQrHint get() = if (he) "סרקו את קוד ה-QR מהטלפון המארח" else "Scan the QR code from the host phone"
    val manualJoinTitle get() = if (he) "או הצטרפות ידנית / רשת מקומית" else "Or Manual / Local Network Join"
    val ipAddressHint get() = if (he) "כתובת IP (למשל 192.168.1.10)" else "Host IP (e.g. 192.168.1.10)"
    val portHint get() = if (he) "פורט" else "Port"
    val connect get() = if (he) "התחבר" else "Connect"
    val waitingForHost get() = if (he) "ממתין למארח שיתחיל..." else "Waiting for host to start..."
    val connectedPlayers get() = if (he) "שחקנים מחוברים" else "Connected Players"

    val swipeToSpin get() = if (he) "החלק על התוף כדי לסובב" else "Swipe cylinder to spin"
    val holdTrigger get() = if (he) "החזק למשיכת ההדק" else "HOLD TO PULL TRIGGER"
    val drawChaosCard get() = if (he) "שלוף קלף כאוס" else "Draw Chaos Card"
    val tensionLabel get() = if (he) "מתח" else "Tension"
    val roundLabel get() = if (he) "סיבוב" else "Round"
    val nextTurn get() = if (he) "תור הבא" else "Next Turn"
    val endSession get() = if (he) "סיום ודירוג" else "Finish & Stats"
    val shieldBlocked get() = if (he) "מגן הזהב הציל אותך!" else "Golden Shield saved you!"
    val liveHitBanner get() = if (he) "בום! כדור חי!" else "BOOM! Live Chamber!"
    val emptyClickBanner get() = if (he) "קליק! ניצלת!" else "CLICK! Safe!"

    val leaderboardTitle get() = if (he) "סיכום המסיבה" else "Party Summary"
    val mostUnlucky get() = if (he) "הכי חסר מזל הערב" else "Most Unlucky Tonight"
    val shotsLabel get() = if (he) "שוטים" else "Shots"
    val escapesLabel get() = if (he) "ניצולות" else "Escapes"
    val shareResults get() = if (he) "שתף תוצאות לוואטסאפ" else "Share Results"
    val backToLobby get() = if (he) "חזרה לתפריט" else "Back to Menu"

    val chambersCountLabel get() = if (he) "מספר תאים בתוף" else "Cylinder Chambers"
    val loadedCountLabel get() = if (he) "כדורים חיים טעונים" else "Loaded Shot Chambers"
    val customDaresTitle get() = if (he) "אתגרים מותאמים אישית" else "Custom Dares"
    val dareTitleHint get() = if (he) "כותרת קצרה" else "Short Title"
    val dareTextHint get() = if (he) "תיאור האתגר או העונש" else "Dare or drink description"
    val addDare get() = if (he) "שמור אתגר" else "Save Dare"

    val languageLabel get() = if (he) "שפה / Language" else "Language / שפה"
    val soundLabel get() = if (he) "אפקטים קוליים" else "Sound Effects"
    val hapticsLabel get() = if (he) "רטט והדק" else "Haptic Feedback"
    val autoUpdateLabel get() = if (he) "בדיקת עדכונים בהפעלה" else "Check Updates on Launch"

    val updateAvailable get() = if (he) "עדכון חדש זמין!" else "Update Available!"
    val upToDate get() = if (he) "האפליקציה מעודכנת לגרסה האחרונה" else "You're on the latest version"
    val downloadAndInstall get() = if (he) "הורד והתקן" else "Download & Install"
    val later get() = if (he) "אחר כך" else "Later"
    val close get() = if (he) "סגור" else "Close"
}
