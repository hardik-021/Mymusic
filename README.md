<p align="center">
  <img src="design/export/ic_launcher_play_store_512.png" width="96" alt="MyMusic logo" />
</p>

<h1 align="center">MyMusic</h1>

<p align="center">A clean, offline-first Material 3 local music player for Android with embedded tag and cover art editing.</p>

<p align="center">
  <strong>Created by Hardik Nokam</strong> · <a href="https://github.com/hardik-021">https://github.com/hardik-021</a>
</p>

---

## Download

<p>
  <a href="https://github.com/hardik-021/Mymusic/releases/latest">
    <kbd>&nbsp;&nbsp;Download Latest Release&nbsp;&nbsp;</kbd>
  </a>
</p>

- **`arm64-v8a`:** for almost every phone from the last several years (smaller)
- **`universal`:** use only if the arm64 one says it is not compatible

**Verify your download:** `release/SHA256SUMS.txt` (and the release checksums asset) contains the SHA-256 checksums for each APK.

### Install steps
1. Open the [latest release](https://github.com/hardik-021/Mymusic/releases/latest) and download the APK for your device.
2. When Android prompts you, enable **Install unknown apps** for your browser or file manager.
3. Open the downloaded `.apk` and tap **Install**.

---

## Features

Verified offline capabilities (no ad SDKs, billing libraries, or analytics trackers in the build):

### Library & discovery
- **Songs, Playlists, Folders, Albums & Artists tabs** (with scrollable pager, sorting, and multi-select batch actions)
- **For You home** with Recently played, Most played, Recently added, Favorites, and Monthly Recap preview
- **Full-screen Search** across songs, albums, and artists with recent search history and filter chips

### Now Playing & audio
- **3 Now Playing styles** (**Vinyl Classic**, **Sunset Ring**, **Frosted Light**) and a live swipeable **Player theme** picker
- **Lyrics viewer** with embedded/LRC lookup and synced auto-scroll
- **Equalizer** presets, bass boost, and virtualizer
- **Sleep timer** countdown and **playback speed** control (`0.5x`–`2.0x`)
- **Volume boost** (`125%`–`200%` via `LoudnessEnhancer`) with hardware-synced volume slider

### Files & library tools
- **Embedded tag editor** for MP3 (ID3), MP4/M4A, FLAC, and Vorbis files
- **Change cover** saves album artwork directly inside the audio file
- **Set as ringtone** with the `WRITE_SETTINGS` permission flow
- **Hide songs** (with Undo) and **excluded folders** filtering
- **JSON backup & restore** for playlists, favorites, play counts, hidden songs, and settings

### System & extras
- **Lock-screen player & media notification controls** powered by Media3 `MediaSession`
- **Home-screen widgets** with cover art, track info, and playback controls
- **Monthly recap** statistics and top tracks
- **Listening badges** unlocked from playback milestones
- **Phone-to-phone transfer** over local Wi-Fi using QR code scanning or PIN
- **Custom background images** and **dark/light turquoise theme**

---

## Tech Stack

- **Language:** Kotlin (`2.0.21`)
- **UI:** Jetpack Compose (BOM `2024.12.01`), Material 3, Material Icons, `androidx.core:core-splashscreen`
- **Lifecycle & Core:** `androidx.core:core-ktx`, `androidx.activity:activity-compose`, `androidx.lifecycle:lifecycle-viewmodel-compose`, `androidx.lifecycle:lifecycle-runtime-compose`
- **Audio & Media:** AndroidX Media3 (`media3-common`, `media3-exoplayer`, `media3-session`), Android AudioFX (`Equalizer`, `BassBoost`, `Virtualizer`, `LoudnessEnhancer`)
- **Tags & Artwork:** `jaudiotagger` (`2.2.3`)
- **Transfer & QR:** Google Play Services Code Scanner (`play-services-code-scanner`), ZXing Core (`3.5.3`)

---

## Requirements

- **minSdk:** `30` (Android 11) — required for `MediaStore.createWriteRequest` when writing tags and cover art
- **targetSdk:** `35` (Android 15)

---

## Build from Source

- **JDK:** 17
- **Gradle:** 8.9 (wrapper included)
- **compileSdk:** 35

### Debug APK
```powershell
.\gradlew.bat assembleDebug
```
Output: `app/build/outputs/apk/debug/MyMusic-v<versionName>-<abi>-debug.apk`

### Signed Release APKs
Place a `keystore.properties` file at the project root pointing to your release keystore (not committed to git), then run:
```powershell
.\gradlew.bat assembleRelease
```
On macOS/Linux, use `./gradlew` instead of `.\gradlew.bat`.

---

## Permissions

| Permission | Purpose |
|---|---|
| `READ_MEDIA_AUDIO` | Scan and play local audio files on Android 13+ |
| `READ_EXTERNAL_STORAGE` (`maxSdkVersion="32"`) | Scan and play local audio files on Android 11–12L |
| `POST_NOTIFICATIONS` | Show the persistent Media3 playback notification |
| `FOREGROUND_SERVICE` | Keep audio playing reliably in the background |
| `FOREGROUND_SERVICE_MEDIA_PLAYBACK` | Declare media playback foreground service type on Android 14+ |
| `WAKE_LOCK` | Prevent CPU sleep interruption during audio playback |
| `INTERNET` | Transfer music/playlists directly between phones over local Wi-Fi |
| `ACCESS_NETWORK_STATE` | Check local network readiness for phone-to-phone transfer |
| `ACCESS_WIFI_STATE` | Discover local Wi-Fi address when hosting a QR/PIN transfer |
| `WRITE_SETTINGS` | Optional permission to set a song as the system default ringtone |

---

## Project Structure

- `app/src/main/java/com/example/mymusic/` — Core application & playback layer (`MainActivity`, `PlaybackService`, `PlayerViewModel`, `MusicWidgetProvider`, `Song`, `Store`, `EqEngine`, `Lyrics`, `TagWriter`, `Recap`, `Badges`, `TransferEngine`, `RingtoneSetter`)
- `app/src/main/java/com/example/mymusic/ui/` — Material 3 Compose design system (`Color`, `Type`, `Shape`, `Dimens`, `Theme`, `Components`), navigation & tabs (`Nav`, `Screens`, `Drawer`, `Home`, `Detail`, `QueueSearch`), Now Playing (`NowPlaying`, `NowPlayingStyles`, `NowPlayingMenu`), and feature screens (`Settings`, `AboutScreen`, `Recap`, `Badges`, `Transfer`, `Dialogs`, `StartupIntro`, `Art`)
- `app/src/main/res/` — Adaptive & monochrome launcher icons, splash screen theme, widget layouts & provider metadata, raw keep rules, and localized strings (`strings.xml`)
