# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.0.0] - 2026-12-21

### Added
- **Library & navigation:** Clean dark minimal Material 3 UI with turquoise accents (`#2EC4B6` dark / `#0E8F84` light), scrollable top tabs (`For you`, `Songs`, `Playlists`, `Folders`, `Albums`, `Artists`), 85% side drawer, and full-screen Search with recent search history and filter chips.
- **For You home & smart playlists:** Recently played, Most played, Recently added, Favorites, custom playlists, folder browser, albums grid, artists list, multi-select batch actions, and sorting sheet.
- **Now Playing styles & controls:** Three visual styles (**Vinyl Classic** with rotating disc and animated tonearm, **Sunset Ring** radial scrubber with queue thumbnail strip, **Frosted Light**) plus live swipeable Player Theme Picker, synced Lyrics view, Sleep timer, playback speed (`0.5x`–`2.0x`), 5-band Equalizer with bass boost & virtualizer, and hardware-synced Volume control with `LoudnessEnhancer` boost (`125%`–`200%`).
- **Audio tag & file tools:** Embedded ID3/MP4/FLAC tag editor, embedded album cover writer, system ringtone setter (`WRITE_SETTINGS`), hidden songs with Undo, excluded folders filter, and JSON backup & restore.
- **System integrations & extras:** Media3 `MediaSession` lock-screen player & notification controls, home-screen player widget with pin screen, cold-start splash & Compose animation, Monthly Recap, Listening Badges, Wi-Fi Phone-to-Phone Transfer via QR code (`play-services-code-scanner`) or PIN, custom background image support, and About screen.
- **Release packaging:** R8 code shrinking, resource shrinking (`keep.xml`), lossless WebP launcher/brand assets, English resource filtering, signed ABI-split release APKs (`MyMusic-v1.0.0-arm64-v8a.apk` & `MyMusic-v1.0.0-universal.apk`), and `SHA256SUMS.txt`.
