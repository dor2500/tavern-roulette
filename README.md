# Tavern Roulette (רולטת הטברנה)

[![Android CI/CD](https://img.shields.io/badge/Android-Target%20SDK%2035-00E676?logo=android)](.github/workflows/build-release.yml)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.1.0-7F52FF?logo=kotlin)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4)](https://developer.android.com/jetpack/compose)

A high-energy, underground tavern party game built in **Kotlin + Jetpack Compose + Canvas**, designed for groups of 2–8 friends around a table. Features tactile Shot-Revolver physics, procedural audio & haptics, 60 built-in Hebrew/English party prompts, local Wi-Fi/Hotspot QR multiplayer, and GitHub Releases OTA auto-updates.

---

## Key Features

- **Underground Tavern Visuals & Procedural Audio:**
  - Dark mahogany pub-table Canvas background with neon amber/crimson/emerald accents, radial 2–8 player seats, animated shot glasses, and confetti bursts.
  - Custom 6-to-12 chamber **Shot-Revolver Cylinder** with swipe-to-spin angular velocity physics and hold-to-pull trigger heartbeat haptics.
  - Procedural 16-bit PCM WAV synthesis (`SoundPool`) for cylinder ticks, empty clicks, shot blasts, glass clinks, heartbeat, and fanfare — zero external audio files required.
- **Single-Device & Local Multi-Device Multiplayer (QR Code):**
  - **Pass & Play:** 2–8 players on one phone.
  - **Host Table (אירוח שולחן):** Embedded Ktor CIO WebSocket server + Android NSD discovery + programmatic ZXing QR code (`ws://<local-ip>:<port>/ws?room=<code>`).
  - **Join Table (הצטרפות לשולחן):** Integrated CameraX + ML Kit QR scanner with NSD auto-discovery and manual IP/room-code fallback.
- **3 Game Modes & 60+ Bilingual Prompts:**
  - **Classic Party Roulette**, **Chaos Deck**, and **Custom House Rules** (6/8/12 chambers, custom loaded count, and Room-persisted custom dares).
  - `assets/party_content.json` includes 60 Hebrew & English prompts (`LIVE_PENALTY`, `CHAOS_CARD`, `NARROW_ESCAPE`).
  - Full **Hebrew (RTL)** and **English (LTR)** support.
- **Session Leaderboard & WhatsApp/Telegram Share:**
  - Tracks shots taken, narrow escapes, and crowns the "Most Unlucky Player", generating a shareable PNG summary card via `FileProvider`.
- **In-App OTA Auto-Updater:**
  - Queries the public GitHub Releases API (`https://api.github.com/repos/{owner}/{repo}/releases/latest`), compares semantic versions, downloads the `.apk` with a progress bar, and launches the Android package installer.

---

## Local Multiplayer QR Setup Guide

1. Connect all phones to the same Wi-Fi network or one phone's mobile hotspot.
2. On the host phone, tap **Host Table (אירוח שולחן)** to start the local WebSocket server and display the QR code.
3. On each friend's phone, tap **Join Table (הצטרפות לשולחן)** and scan the host's QR code (or tap the discovered room / enter IP + 4-digit room code).
4. Tap **Start Party!** on the host phone — all spins, trigger holds, and drink penalties synchronize in real time.

---

## Build & Test Instructions

```bash
# Run unit tests
./gradlew testDebugUnitTest

# Build Debug APK
./gradlew assembleDebug

# Build Release APK (uses debug signing fallback if release keystore env vars are unset)
./gradlew assembleRelease
```

### CI/CD Release Signing Secrets (Optional)
Configure these GitHub repository secrets to sign release APKs with your own upload/release keystore:
- `KEYSTORE_BASE64`
- `STORE_PASSWORD`
- `KEY_ALIAS`
- `KEY_PASSWORD`

If unset, `.github/workflows/build-release.yml` automatically falls back to a debug-signed release build so initial pushes always succeed.

### Preview Screenshot Capture
With an Android emulator or device connected via ADB:
```powershell
./scripts/capture_previews.ps1
```
Screenshots are saved to `/screenshots`.
