# Tavern Roulette (רולטת הטברנה) 🥃🎯

[![Download APK](https://img.shields.io/badge/Download-APK%20v1.0.0-00E676?style=for-the-badge&logo=android)](https://github.com/dor2500/tavern-roulette/releases/tag/v1.0.0)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.1.0-7F52FF?style=for-the-badge&logo=kotlin)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=for-the-badge)](https://developer.android.com/jetpack/compose)

A high-energy, underground tavern party game built in **Kotlin + Jetpack Compose + Canvas**, designed for groups of **2–8 friends** sitting around a table. Features tactile Shot-Revolver physics, procedural audio & haptics, **60 built-in Hebrew/English party prompts**, **local Wi-Fi/Hotspot QR multiplayer**, and **GitHub Releases OTA auto-updates**.

---

## Screenshots Preview

| Main Menu (תפריט ראשי) | Game Table (שולחן המשחק) | Host Table QR (אירוח שולחן) |
| :---: | :---: | :---: |
| ![Main Menu](screenshots/01_main_menu.jpg) | ![Game Table](screenshots/02_game_table.jpg) | ![Host Table QR](screenshots/03_qr_multiplayer.jpg) |

---

## Game Modes & Features

### 1. Underground Tavern Visuals & Procedural Audio
- **Dark Mahogany & Pub-Neon Theme:** Custom Jetpack Compose Canvas table with wood grain, spilled drink rings, tension-reactive neon rim glow, radial 2–8 player seats with animated shot glasses, and confetti bursts.
- **Tactile Shot-Revolver Cylinder:** Swipe-to-spin 6, 8, or 12-chamber cylinder with realistic angular velocity deceleration, chamber-snap ticks, and a **Hold-to-Pull Trigger** mechanic with escalating heartbeat haptics (`VibrationEffect`).
- **Out-of-the-Box Synthesized Audio:** Procedural 16-bit PCM WAV generation loaded into `SoundPool` for cylinder ticks, empty clicks, shot blasts, glass clinks, heartbeat, and celebration fanfare — **zero external MP3 dependencies**.

### 2. Three Party Game Modes
1. **Classic Party Roulette (רולטה קלאסית):** Spin the cylinder and pull the trigger. Live chambers trigger a drink penalty + dare; blank chambers pass the turn and raise the **Tension Multiplier**.
2. **Chaos Deck (חפיסת כאוס):** Combines the revolver with interactive Chaos Cards (*Reverse*, *Force Target*, *Peek Next Chamber*, *Golden Shield*, *Waterfall*, *King's Rule*, *Gift a Shot*).
3. **Custom House Rules (חוקי בית):** Customize cylinder chamber count (`6`, `8`, or `12`), loaded shot count, and add/delete custom dares persisted locally in Room.

### 3. 60 Built-In Bilingual Prompts (Hebrew RTL & English LTR)
Embedded in `app/src/main/assets/party_content.json`:
- **24 Live Chamber Penalties (עונשי כדור חי)** — Light, Party, and Hardcore drinking challenges & dares.
- **20 Chaos Action Cards (קלפי כאוס)** — Game-changing table modifiers and group rules.
- **16 Narrow Escape Bonuses (בונוסי ניצולת)** — Rewards when surviving high-tension pulls.
- Toggleable **Hebrew (RTL)** and **English (LTR)** UI in Settings.

### 4. Local Multi-Device Multiplayer (QR Code + WebSockets + NSD)
Play on **one phone (Pass & Play)** or connect **each friend's phone** over local Wi-Fi / Hotspot with zero cloud servers:
1. Tap **Host Table (אירוח שולחן)** to start the embedded **Ktor CIO WebSocket server**, broadcast via Android **NSD**, and display a scannable **ZXing QR Code** (`ws://<local-ip>:<port>/ws?room=<code>`).
2. Friends tap **Join Table (הצטרפות לשולחן)** to scan the QR code with **CameraX + ML Kit** (or select the auto-discovered table / enter IP + 4-digit room code manually).
3. Spins, trigger holds, hammer drops, and penalties synchronize in real time across all connected phones.

### 5. Session Leaderboard & WhatsApp/Telegram Share
- Tracks shots taken, narrow escapes, and crowns the **"Most Unlucky Player"** at the end of the session.
- Renders a high-res PNG summary card and shares it directly via `FileProvider` to WhatsApp, Telegram, or any app.

### 6. In-App OTA Auto-Updater (GitHub Releases)
- Queries `https://api.github.com/repos/{owner}/{repo}/releases/latest` (unauthenticated public REST API).
- Compares semantic versions, displays release notes, streams the `.apk` download with a progress bar, and launches the Android package installer (`FileProvider` + `REQUEST_INSTALL_PACKAGES`).

---

## Download & Install

1. Go to the [**Latest Release (`v1.0.0`)**](https://github.com/dor2500/tavern-roulette/releases/tag/v1.0.0).
2. Download **`TavernRoulette-v1.0.0.apk`** on your Android device (Android 8.0 / API 26+).
3. Open the downloaded `.apk` and allow installation from your browser/file manager.

---

## Build From Source

```bash
# Run unit tests
./gradlew testDebugUnitTest

# Build Debug APK
./gradlew assembleDebug

# Build Release APK (uses debug signing fallback if release keystore env vars are unset)
./gradlew assembleRelease
```

### Preview Screenshot Capture (ADB)
With an Android emulator or device connected via ADB:
```powershell
./scripts/capture_previews.ps1
```
Screenshots are saved to `/screenshots`.
