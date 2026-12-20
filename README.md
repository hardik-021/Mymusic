# MyMusic

A personal, ad-free music player (Kotlin, Jetpack Compose, Media3), rebuilt to follow the structure of the
original "Music Player" app you analysed, plus one extra feature:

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
| Search screen | Search (songs, albums, artists, playlists) |
| Queue screen (clear, remove) | Queue (play from here, move up/down, remove, clear) |
| Now playing: cover and record ("oval") styles, lyrics, themes | Cover and Vinyl styles, lyrics (LRC synced / plain / embedded), blurred or custom background |
| Lock-screen player & notification controls | Media3 `MediaSession` with embedded cover art, play/pause/skip/seek, Favorite & Repeat/Shuffle controls |
| Home-screen widget | Home-screen player widget with cover art, song title, artist, and play/pause/next/previous controls |
| Equalizer v2, sleep timer, playing speed | Equalizer with presets + bass boost + virtualizer, sleep timer, speed 0.5x-2x |
| Theme chooser / custom theme | 8 colour themes + dynamic colours + your own background image (free, no VIP) |
| Monthly recap | Listening stats per month: total plays, time listened, active days, top songs, artists & albums |
| Badges | Listening achievements with progress bars and persistent unlock dates |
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

**Option B, Android Studio**: open the folder, let Gradle sync, press Run.

Requires Android 11+ (API 30), because editing audio files needs `MediaStore.createWriteRequest`.

## Cover / tag writing: how it stays safe
1. Android shows its standard "allow MyMusic to modify these files?" dialog.
2. Per file: copy -> back up -> write tags with jaudiotagger -> copy back -> verify -> re-scan MediaStore.
3. On any error the original is restored from the backup.

Caveats: it really modifies your files (try one song first). Some apps cache artwork or prefer `folder.jpg`;
rescan that app. MP3, M4A/AAC and FLAC work best; WAV/OGG/Opus may fail (original left untouched).

## Status
Written without access to an Android compiler: the code passed a syntax check only. Expect to fix a few
compile errors on the first build; paste the Gradle error output and they can be fixed quickly.

## Origin
Structure and features were inferred from the original APK's manifest, layout/menu names and asset names
(`musicplayer.musicapps.music.mp3player` v4.6.0). No code, icons, images or strings were copied.
