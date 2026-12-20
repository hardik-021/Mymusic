# MyMusic

A personal, ad-free Material 3 music player (Kotlin, Jetpack Compose, Media3) featuring a Clean Dark Minimal default theme (`#1C1C1E` surfaces, `#2A2A2D` cards, deep green `#1F7A4D` accent, full Light mode support) plus embedded tag-level cover editing:

**Set cover = saved INSIDE the audio file.** Pick any image for a song (or a whole album). MyMusic writes it
into the file's own tags (ID3 `APIC` for MP3, `covr` for M4A, picture block for FLAC), so other music apps
that read embedded artwork show the same picture.

## What matches the original's structure
| Original (from its layouts/menus) | MyMusic |
|---|---|
| Main tabs: For you, Songs, Playlists, Albums, Artists, Folders, Genres | same tabs |
| For you: recent / most played shelves | Recently added, Most played, Recently played, Favorites |
| Playlists (add, rename, delete, backup) | create / rename / delete / add / remove, JSON backup & restore |
| Song "more" menu (play next, queue, playlist, album, artist, info, hide, delete, share, change cover, tag editor) | same menu |
| Search screen | Rounded search bar, filter chips (Songs, Albums, Artists, Playlists), recent searches, grouped results |
| Queue screen (clear, remove) | Queue (current track highlighted, drag handles to reorder, swipe to remove, clear) |
| Now playing: cover and record ("oval") styles, lyrics, themes | Edge-to-edge player with swipeable art/Vinyl disc, Palette tint, marquee title, synced Lyrics, landscape & compact phone layouts |
| Lock-screen player & notification controls | Media3 `MediaSession` with embedded cover art, play/pause/skip/seek, Favorite & Repeat/Shuffle controls |
| Home-screen widget | Home-screen player widget with cover art, song title, artist, and play/pause/next/previous controls |
| Equalizer v2, sleep timer, playing speed | Equalizer bottom pill + presets + bass boost + virtualizer, sleep timer, speed 0.5x-2x |
| Theme chooser / custom theme | Clean Dark & Light minimal themes (`#1F7A4D` accent), additional color palettes + custom background image (free, no VIP) |
| Monthly recap | Listening stats per month: cards with large numbers, progress rings, top songs, artists & albums |
| Badges | Listening achievements grid with locked/unlocked states, progress indicators, and persistent unlock dates |
| Phone-to-phone transfer | Share songs, playlists & favorites over Wi-Fi via QR code (`play-services-code-scanner`) or PIN |
| Ringtone setter | Set any song as default phone ringtone with `WRITE_SETTINGS` permission flow |
| Settings: scan, hidden files, excluded folders | min song length, excluded folders, hidden songs, refresh |
| Tag editor | title, artist, album, album artist, genre, year, track (saved in the file) |

Not included: ads, billing/VIP, analytics.

## Build the APK

**Option A, no computer (GitHub Actions)**
1. Create a GitHub repo and upload this folder's contents.
2. Open *Actions* -> *Build APK* -> *Run workflow*.
3. Download the `MyMusic-debug-apk` artifact, unzip, install `app-debug.apk`.

**Option B, Android Studio / CLI**: open the folder, let Gradle sync, or run:
```powershell
.\gradlew.bat assembleDebug lintDebug
```
Debug APK output: `app/build/outputs/apk/debug/app-debug.apk`.

Requires Android 11+ (API 30), because editing audio files needs `MediaStore.createWriteRequest`.

## Cover / tag writing: how it stays safe
1. Android shows its standard "allow MyMusic to modify these files?" dialog.
2. Per file: copy -> back up -> write tags with jaudiotagger -> copy back -> verify -> re-scan MediaStore.
3. On any error the original is restored from the backup.

Caveats: it really modifies your files (try one song first). Some apps cache artwork or prefer `folder.jpg`;
rescan that app. MP3, M4A/AAC and FLAC work best; WAV/OGG/Opus may fail (original left untouched).

## Status
Built and verified on the Android 14 (API 34) emulator (`MyMusic_API_34`) with dark/light modes, `fontScale = 1.3`, `360dp` narrow phone, large phone, foldable/tablet adaptive grids, and landscape layouts. Before/after UI comparison screenshots live in `screenshots/before/` and `screenshots/after/`.

## Origin
Structure and features were inferred from the original APK's manifest, layout/menu names and asset names
(`musicplayer.musicapps.music.mp3player` v4.6.0). No code, icons, images or strings were copied.
