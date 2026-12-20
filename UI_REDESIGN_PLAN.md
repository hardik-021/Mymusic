# MyMusic UI Redesign Plan & Pre-Redesign Audit

> **Checkpoint:** Commit `2378152` (`before UI redesign`) on branch `main` (following initial commit `c2e2d76`).  
> **Before Screenshots:** Captured across all main screens and dialogs on Android 14 emulator (`emulator-5554`) in `screenshots/before/`.

---

## 1. PROTECTED FILES — Media Notification, Lock-Screen Player & Home-Screen Widget

**Rule:** Never edit these files during the UI redesign, and preserve every public/internal contract referenced by them.

### 1.1 Media Notification & Lock-Screen Player (`Media3 MediaSession`)
| File | Role |
| :--- | :--- |
| `app/src/main/java/com/example/mymusic/PlaybackService.kt` | `MediaSessionService`, `ExoPlayer`, `MediaSession`, `DefaultMediaNotificationProvider`, custom notification/lock-screen buttons (`ACTION_FAVORITE`, `ACTION_REPEAT`, `ACTION_SHUFFLE`), `MediaArtBitmapLoader`, `ensureChannel()`, `ensurePlaceholderForeground()`, widget action handling (`syncWidget`, `handleWidgetAction`, `loadSavedAndPlay`). |
| `app/src/main/res/drawable/ic_notification.xml` | Small monochrome notification status-bar icon used by `DefaultMediaNotificationProvider` and placeholder foreground notification. |
| `app/src/main/java/com/example/mymusic/Song.kt` | `artUri()` and `Song.toMediaItem()` supplying title, artist, album, and `mymusic://art/...` URI to `MediaSession` lock-screen & notification metadata. |
| `app/src/main/java/com/example/mymusic/MainActivity.kt` | Handles `PlaybackService.EXTRA_OPEN_NOW_PLAYING` in `onCreate`/`onNewIntent` so tapping the notification or widget opens `NowPlaying` (`openNowPlaying` flow). *(Intent handling contract is protected.)* |
| `app/src/main/AndroidManifest.xml` | Registers `PlaybackService` (`foregroundServiceType="mediaPlayback"`), `MusicWidgetProvider` (`APPWIDGET_UPDATE`, `MY_PACKAGE_REPLACED`), and required permissions (`POST_NOTIFICATIONS`, `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_MEDIA_PLAYBACK`, `WAKE_LOCK`, etc.). |

### 1.2 Home-Screen Widget (`RemoteViews`)
| File | Role |
| :--- | :--- |
| `app/src/main/java/com/example/mymusic/MusicWidgetProvider.kt` | `AppWidgetProvider` managing `WidgetState`, async rounded cover loading, and `PendingIntent` bindings (`ACTION_PLAY_PAUSE`, `ACTION_NEXT`, `ACTION_PREV`, open app/NowPlaying). |
| `app/src/main/res/layout/widget_player.xml` | `RemoteViews` layout (`widget_root`, `widget_cover`, `widget_title`, `widget_artist`, `widget_prev`, `widget_play_pause`, `widget_next`). |
| `app/src/main/res/xml/music_widget_info.xml` | Pre-API-31 `appwidget-provider` configuration. |
| `app/src/main/res/xml-v31/music_widget_info.xml` | Android 12+ `appwidget-provider` configuration (`previewLayout`, `targetCellWidth/Height`). |
| `app/src/main/res/drawable/bg_widget.xml` | Widget rounded dark glass container background. |
| `app/src/main/res/drawable/bg_widget_icon_btn.xml` | Ripple oval background for prev/next widget buttons. |
| `app/src/main/res/drawable/bg_widget_play_btn.xml` | Oval accent background for widget play/pause button. |
| `app/src/main/res/drawable/ic_widget_placeholder.xml` | Default rounded cover placeholder for widget. |
| `app/src/main/res/drawable/ic_widget_play.xml` | Widget play icon vector. |
| `app/src/main/res/drawable/ic_widget_pause.xml` | Widget pause icon vector. |
| `app/src/main/res/drawable/ic_widget_prev.xml` | Widget previous-track icon vector. |
| `app/src/main/res/drawable/ic_widget_next.xml` | Widget next-track icon vector. |
| `app/src/main/res/values/strings.xml` | `widget_*` and `app_name` string resources used directly by `MusicWidgetProvider`, `widget_player.xml`, and `PlaybackService`. |

### 1.3 Shared Integration Boundary (Preserve Signatures & Behavior)
- `app/src/main/java/com/example/mymusic/ui/Art.kt` (`ArtLoader.load(ctx, songId, uri, version, px)`): **`ArtLoader` is called directly by both `PlaybackService.kt` (L443) and `MusicWidgetProvider.kt` (L87)**. Redesigning Compose composables (`SongArt`, `BlurredArt`) is safe, but **`ArtLoader` class/methods must remain unchanged**.
- `app/src/main/java/com/example/mymusic/PlayerViewModel.kt` & `Store.kt`: Keep `PlaybackService` binding, `PlaybackService.artVersion`, `PlaybackService.notifyLibraryChanged()`, `Store.getLastTrack()`, and `Settings` keys intact so lock-screen, notification, and widget stay synced.

---

## 2. UI Audit (Before Redesign)

### 2.1 Screens & Composables Inventory

| File | Composables & Helpers | Purpose |
| :--- | :--- | :--- |
| `ui/Screens.kt` | `App`, `Main` (private) | Root theme wrapper, custom app background image + dim scrim, audio permission gate, `Scaffold` with `SnackbarHost` & `MiniPlayer` `bottomBar`, route switcher, `NowPlaying` overlay, `DialogsHost`, full-screen busy overlay. |
| `ui/Home.kt` | `HomeScreen`, `ForYouTab`, `SongsTab`, `PlaylistsTab`, `AlbumsTab`, `ArtistsTab`, `FoldersTab`, `GenresTab`, `ListRow`, `LazyListScope.songSection` | Main tabbed hub (`MyMusic` top bar + `ScrollableTabRow` + `HorizontalPager`). |
| `ui/Detail.kt` | `DetailScreen` | Reusable detail screen for `album`, `artist`, `folder`, `genre`, `playlist`, `fav`, `recent_added`, `most_played`, `recent_played`. |
| `ui/QueueSearch.kt` | `QueueScreen`, `SearchScreen`, `SimpleRow` | Queue viewer/reordering (`Move up/down`, `Remove`, `Clear`) and live search across artists, albums, playlists, and songs. |
| `ui/NowPlaying.kt` | `NowPlaying`, `VinylPlayer`, `LyricsPane`, `EqualizerDialog`, `SpeedDialog` | Full-screen player overlay supporting cover/vinyl display, plain/blurred/custom backgrounds, seek slider, transport controls, lyrics viewer/importer/editor, 5-band EQ + bass/virtualizer dialog, sleep timer dialog, speed dialog, and per-file cover picker trigger. |
| `ui/Dialogs.kt` | `DialogsHost`, `Field` (private) | App-wide modal host: song context menu (`AlertDialog`), `WRITE_SETTINGS` ringtone permission dialog, add-to-playlist picker, new/rename playlist prompts, playlist options, song info sheet, ID3/Vorbis/MP4 tag editor, and cover scope dialog. |
| `ui/Settings.kt` | `SettingsScreen`, `ThemesScreen`, `SettingRow` | Settings hub (theme entry, min duration filter, excluded folders dialog, hidden songs dialog, rescan, transfer link, JSON backup/restore, about) and Theme/Background customizer. |
| `ui/Recap.kt` | `RecapScreen`, `StatTile` | Monthly listening recap with month switcher, 2x2 summary grid, top artist highlight, top songs/artists/albums leaderboards. |
| `ui/Badges.kt` | `BadgesScreen`, `BadgeCard`, `badgeIcon` | Achievement screen with summary progress card, `All`/`Unlocked`/`In progress` filter chips, and 13 badge cards. |
| `ui/Transfer.kt` | `TransferScreen` | Phone-to-phone Wi-Fi transfer UI with Send (`QrCode2` bitmap + 6-digit PIN + IP/port) and Receive (Google code scanner + manual host/port/PIN form). |
| `ui/Components.kt` | `TopBar`, `SectionTitle`, `EmptyState`, `SongRow`, `SongList`, `MiniPlayer`, `PromptDialog` | Shared navigation bar, headers, empty view, song list row/lazy list, bottom mini player, text-input dialog. |
| `ui/Art.kt` | `SongArt`, `BlurredArt`, `rememberArt`, `rememberCustomBg` | Async bitmap artwork & custom background loaders/composables (`ArtLoader` stays protected). |
| `ui/Theme.kt` | `MyMusicTheme`, `SystemBarsEffect`, `isDarkPalette` | Color scheme builder for 8 fixed palettes + system dynamic color, status/navigation bar appearance side-effect. |

### 2.2 Navigation Structure (`ui/Nav.kt` + `ui/Screens.kt`)
- **State-backed Stack (`Screens.kt` L114–138):** Uses `mutableStateListOf<Screen>(Screen.Home)` with lambdas `navigate: (Screen) -> Unit` (`showNow = false; stack.add(it)`) and `pop: () -> Unit` (`if (stack.size > 1) stack.removeAt(stack.lastIndex)`). No Navigation Compose dependency.
- **Routes (`ui/Nav.kt` L11–22):**
  1. `Screen.Home` (hosts 7-page `HorizontalPager` + `ScrollableTabRow`: `For you`, `Songs`, `Playlists`, `Albums`, `Artists`, `Folders`, `Genres`)
  2. `Screen.Detail(kind, key)` (`album`, `artist`, `folder`, `genre`, `playlist`, `fav`, `recent_added`, `most_played`, `recent_played`)
  3. `Screen.Search`
  4. `Screen.Queue`
  5. `Screen.Settings`
  6. `Screen.Themes`
  7. `Screen.Recap`
  8. `Screen.Badges`
  9. `Screen.Transfer`
- **Overlay Layer (`Screens.kt` L115, L172–176):** `NowPlaying` is not a `Screen` destination; it renders above `Scaffold` when `showNow && ui.current != null`, intercepts system back via `BackHandler(enabled = showNow)`, and can also be triggered externally via `MainActivity.openNowPlaying` (`EXTRA_OPEN_NOW_PLAYING`).
- **Modals:** Shared `DialogState` (`ui/Nav.kt` L25–41) rendered inside `DialogsHost` above `NowPlaying`, plus screen-local dialogs (`EqualizerDialog`, `SpeedDialog`, Sleep timer, Lyrics editor in `NowPlaying`; Excluded folders & Hidden songs in `SettingsScreen`).

### 2.3 Existing Theme Files
1. `app/src/main/java/com/example/mymusic/ui/Theme.kt`
   - Defines `Palette(id, name, dark, primary, background, surface)` and 8 built-in `Palettes`:
     - `midnight` (`#8AB4F8` / `#0F1115` / `#181B22`)
     - `ocean` (`#4DD0E1` / `#08171D` / `#0F2530`)
     - `sunset` (`#FF8A65` / `#1A0F0C` / `#2A1813`)
     - `forest` (`#81C784` / `#0C150D` / `#16241A`)
     - `grape` (`#BA8CFF` / `#140F1D` / `#1E1730`)
     - `rose` (`#FF80AB` / `#1C0D13` / `#2B141E`)
     - `mono` (`#EEEEEE` / `#000000` / `#121212`)
     - `paper` (light: `#2E5BFF` / `#F7F7FA` / `#FFFFFF`)
   - Supports `"system"` dynamic colors (`dynamicDarkColorScheme` / `dynamicLightColorScheme` on API 31+).
   - **Missing tokens:** No `Typography`, no `Shapes`, no semantic container/surface-elevation tiers (`surfaceContainer*`), and no centralized `Spacing`/`Dimens`/`Radius` objects. Uses default Material 3 typography and shapes everywhere.
2. `app/src/main/res/values/themes.xml`
   - Single resource style: `<style name="Theme.MyMusic" parent="android:Theme.Material.NoActionBar" />` (referenced by `AndroidManifest.xml`).

### 2.4 Hard-Coded Colors, Dimensions & Text Styles Inventory

*(Excludes protected widget XML drawables/layout listed in Section 1.)*

#### A. Hard-Coded Colors & Alpha Overlays (`ui/*.kt`)
- **`ui/Theme.kt`**:
  - L33–40: `Palettes` hex colors (`0xFF8AB4F8`, `0xFF0F1115`, `0xFF181B22`, `0xFF4DD0E1`, `0xFF08171D`, `0xFF0F2530`, `0xFFFF8A65`, `0xFF1A0F0C`, `0xFF2A1813`, `0xFF81C784`, `0xFF0C150D`, `0xFF16241A`, `0xFFBA8CFF`, `0xFF140F1D`, `0xFF1E1730`, `0xFFFF80AB`, `0xFF1C0D13`, `0xFF2B141E`, `0xFFEEEEEE`, `0xFF000000`, `0xFF121212`, `0xFF2E5BFF`, `0xFFF7F7FA`, `0xFFFFFFFF`).
  - L47–54 (dark): `onPrimary = Color.Black`, `onBackground = Color(0xFFECECEC)`, `onSurface = Color(0xFFECECEC)`, `surfaceVariant = lerp(p.surface, Color.White, 0.10f)`, `onSurfaceVariant = Color(0xFFB8B8C0)`.
  - L59–66 (light): `onPrimary = Color.White`, `onBackground = Color(0xFF1B1B1F)`, `onSurface = Color(0xFF1B1B1F)`, `surfaceVariant = Color(0xFFE6E6EC)`, `onSurfaceVariant = Color(0xFF55555E)`.
- **`ui/Screens.kt`**:
  - L71: `Color.White` (forced content color when `settings.appBg == "image"`).
  - L78: `Color.Black.copy(alpha = settings.dim)` (app wallpaper dim scrim).
  - L148: `Scaffold(containerColor = Color.Transparent)`.
  - L181, L185: `Color.Black.copy(alpha = 0.55f)` scrim & `Color.White` text for busy overlay.
- **`ui/Home.kt`**:
  - L86: `ScrollableTabRow(containerColor = Color.Transparent)`.
  - L169, L192: `secondaryContainer.copy(alpha = 0.88f)` & `onSecondaryContainer.copy(alpha = 0.82f)` (Recap banner).
  - L205, L223: `tertiaryContainer.copy(alpha = 0.88f)` & `onTertiaryContainer.copy(alpha = 0.82f)` (Badges banner).
- **`ui/NowPlaying.kt`**:
  - L131: `lerp(rawPrimary, Color.White, 0.45f)` when `rawPrimary.luminance() < 0.35f`.
  - L141, L143: `Color.Black.copy(alpha = settings.dim.coerceIn(0.2f, 0.85f))` and `Color.White` for fancy backgrounds.
  - L192, L202: `baseContent.copy(alpha = 0.7f)` for inactive Shuffle/Repeat icons.
  - L275, L278: Vinyl disc `Color(0xFF111111)` & groove rings `Color.White.copy(alpha = 0.06f)`.
  - L286–288: Vinyl tonearm `Color(0xFFCCCCCC)`, pivot `Color(0xFF999999)`, stylus `Color(0xFFEEEEEE)`.
  - L334: Lyrics inactive line `LocalContentColor.current.copy(alpha = 0.6f)`.
- **`ui/Components.kt` & `ui/QueueSearch.kt`**:
  - `Components.kt` L103 / `QueueSearch.kt` L69: `Color.Unspecified` for non-playing row title.
- **`ui/Recap.kt`**:
  - L146, L175, L185, L255, L297, L348, L369, L384: hard-coded `.copy(alpha = ...)` values (`0.72f`, `0.12f`, `0.78f`, `0.08f`).
- **`ui/Badges.kt`**:
  - L117, L154, L180, L204, L211, L230, L237, L249: hard-coded `.copy(alpha = ...)` values (`0.8f`, `0.72f`, `0.65f`, `0.12f`, `0.7f`, `0.5f`, `0.82f`, `0.78f`).
- **`ui/Transfer.kt`**:
  - L273: `Color.White` behind QR bitmap (intentional for QR contrast/scanning).
  - L225, L289, L305, L353, L402: `.copy(alpha = ...)` values (`0.8f`, `0.85f`, `0.72f`).

#### B. Hard-Coded Dimensions (`dp`, `px`, raw floats)
- **`ui/Screens.kt`**: `32.dp` empty/permission padding (L86), `16.dp` spacer (L91), `12.dp` spacer (L184).
- **`ui/Art.kt`**: default `corner: Dp = 8.dp` (`SongArt` L108), `blur(28.dp)` (`BlurredArt` L129).
- **`ui/Components.kt`**:
  - `TopBar`: `56.dp` height, `4.dp` horizontal padding, `12.dp` spacer (L53, L59).
  - `SectionTitle`: `16.dp` / `8.dp` padding (L72).
  - `EmptyState`: `32.dp` padding (L79).
  - `SongRow`: `16.dp`/`6.dp`/`4.dp` padding, `48.dp` art (`128px`), `12.dp` gap, `16.dp` favorite icon (L94–112).
  - `SongList`: `16.dp` bottom contentPadding (L131).
  - `MiniPlayer`: `3.dp` tonalElevation, `12.dp`/`8.dp` padding, `44.dp` art (`128px`), `12.dp` gap (L141–147).
- **`ui/Home.kt`**: `8.dp` ScrollableTabRow `edgePadding` (L85); `16.dp`/`8.dp`/`12.dp` section & row paddings; `120.dp` card width/art (`256px`), `12.dp` / `16.dp` card corners (L123–229); `48.dp` art/icon in `ListRow` (`8.dp` icon pad, L327–331); `2`-col grid with `12.dp` padding & gaps (`400px` art, `12.dp` corner, L347–356).
- **`ui/Detail.kt`**: `16.dp` header padding, `96.dp` cover (`256px`, `12.dp` corner), `16.dp` width spacer, `8.dp` gap/spacing (L78–84).
- **`ui/QueueSearch.kt`**: `48.dp` art (`128px`), `12.dp` spacer, `16.dp` bottom padding, `12.dp`/`4.dp` search box margin, `16.dp`/`10.dp` `SimpleRow` padding (L55–160).
- **`ui/NowPlaying.kt`**: `24.dp` horizontal screen padding (L146), `340.dp` lyrics box height (L157), `24.dp` cover corner (`900px`, L161), `20.dp`/`8.dp`/`16.dp`/`4.dp` spacers, `36.dp` skip icons, `72.dp` play FAB with `40.dp` icon (L194–198), `260.dp` lyrics editor height (L358); Vinyl canvas floats `0.92f`, `0.46f`, `corner = 400.dp` (`600px`), `1.5f` ring stroke, `8f` arm stroke, `20f`/`12f` radii (L273–288).
- **`ui/Dialogs.kt`**: `12.dp` menu row vertical padding, `16.dp` icon spacer (L135–139); `8.dp` field gap & info bottom pad (L226, L258); `12.dp` spacer (L300).
- **`ui/Settings.kt`**: `16.dp`/`14.dp`/`4.dp`/`32.dp`/`8.dp`/`6.dp`/`12.dp` paddings & gaps (L46–227); `56.dp` palette swatch outer circle, `3.dp`/`1.dp` border, `24.dp` inner dot (L187–193).
- **`ui/Recap.kt`**: `16.dp`/`4.dp`/`24.dp`/`14.dp`/`18.dp`/`12.dp`/`20.dp` paddings/radii; `44.dp`/`46.dp`/`40.dp` boxes with `12.dp`/`8.dp` corners; `30.dp` rank column width; `20.dp` album icon (L88–372).
- **`ui/Badges.kt`**: `16.dp`/`4.dp`/`24.dp`/`12.dp`/`20.dp`/`18.dp` card metrics; `34.dp` trophy icon; `8.dp` (`4.dp` corner) & `6.dp` (`3.dp` corner) progress bars; `48.dp` icon circle, `26.dp` badge glyph, `18.dp` lock/check icon (L94–244).
- **`ui/Transfer.kt`**: `16.dp`/`8.dp`/`14.dp`/`12.dp`/`20.dp`/`24.dp`/`10.dp` spacing/corners; `18.dp` chip/progress icon (`2.dp` stroke), `28.dp` header icon, `216.dp` QR box (`16.dp` corner, `10.dp` pad) (L204–409).

#### C. Hard-Coded Text Styles & Typography Overrides
- Zero custom `TextStyle(...)`, zero `.sp` overrides, and zero custom `FontFamily`/`Typography` definitions exist in Kotlin Compose files (every screen falls back to default Material 3 type scale).
- Explicit inline `fontWeight` overrides appear in:
  - `ui/Home.kt` L182, L218: `titleMedium` + `FontWeight.SemiBold`
  - `ui/NowPlaying.kt` L333: `FontWeight.Bold` vs `FontWeight.Normal` on lyrics lines
  - `ui/Recap.kt` L106, L128, L190: `FontWeight.SemiBold`; L232, L290, L331, L376: `FontWeight.Bold`
  - `ui/Badges.kt` L112, L221, L257: `FontWeight.Bold` / `FontWeight.SemiBold`
  - `ui/Transfer.kt` L234, L266, L284: `FontWeight.SemiBold` / `FontWeight.Bold`
- Unstyled `Text(...)` calls (relying on inherited `LocalTextStyle` instead of an explicit token): `Screens.kt` (L90, L98, L185), `Detail.kt` (L82), `QueueSearch.kt` (L50, L123), `Dialogs.kt` (L140, L154, L226, etc.), `Settings.kt` (L131, L151, etc.), `Transfer.kt` (L314, L397).

---

## 3. Before Screenshots Inventory (`screenshots/before/`)

All 20 baseline screenshots captured on `emulator-5554` (Android 14):
1. `01_home_for_you.png` — Home (`For you` tab with Recap & Badges cards, horizontal rails, MiniPlayer)
2. `02_home_songs.png` — Home (`Songs` tab with sort/shuffle header & song list)
3. `03_home_playlists.png` — Home (`Playlists` tab with smart + user playlists)
4. `04_home_albums.png` — Home (`Albums` 2-column grid)
5. `05_home_artists.png` — Home (`Artists` list)
6. `06_home_folders.png` — Home (`Folders` list)
7. `07_home_genres.png` — Home (`Genres` list)
8. `08_detail_album.png` — `DetailScreen` (album header, Play/Shuffle buttons, track list)
9. `09_search.png` — `SearchScreen` (query input & filtered results)
10. `10_now_playing_cover.png` — `NowPlaying` overlay (Cover mode, blurred backdrop)
11. `11_now_playing_lyrics.png` — `NowPlaying` overlay (Lyrics pane active)
12. `12_now_playing_vinyl.png` — `NowPlaying` overlay (Vinyl disc & tonearm mode)
13. `13_queue.png` — `QueueScreen`
14. `14_settings.png` — `SettingsScreen`
15. `15_themes.png` — `ThemesScreen`
16. `16_recap.png` — `RecapScreen`
17. `17_badges.png` — `BadgesScreen`
18. `18_transfer_send.png` — `TransferScreen` (Send mode: QR + PIN)
19. `19_transfer_receive.png` — `TransferScreen` (Receive mode: Google code scanner + manual fields)
20. `20_song_menu_dialog.png` — `DialogsHost` song options dialog

### Key Visual Pain Points Observed
- **Flat gray fallback on `NowPlaying` without cover art:** When a track has no embedded cover (`test_tone`), `"blur"` draws nothing behind `Color.Black.copy(alpha = dim)` on the light surface, producing a muddy flat `#808080` screen and a plain gray icon box.
- **Home tab crowding & rail tightness:** `ScrollableTabRow` clips tab names (`"Art"`), horizontal rails on `For you` lack breathing room above the `MiniPlayer`, and the top bar has no visual separation.
- **Inconsistent row & card styling:** Four separate row composables (`SongRow`, `ListRow`, `SimpleRow`, `SettingRow`) plus inline rows in `QueueScreen` and `RecapScreen`; inconsistent card radii (`14/16/20.dp`) and container alphas (`0.65f`–`0.88f`).
- **Dated `AlertDialog` song menu:** 13 stacked actions inside a tall rounded dialog rather than a scannable grouped bottom sheet.

---

## 4. Screen List & Redesign Targets

| # | Screen / Overlay | File | Redesign Direction |
| :--- | :--- | :--- | :--- |
| 1 | Permission Gate & App Shell | `ui/Screens.kt` | Cohesive onboarding permission card, animated route transitions, clean MiniPlayer dock spacing, styled busy indicator. |
| 2 | Home Hub (`For you`, `Songs`, `Playlists`, `Albums`, `Artists`, `Folders`, `Genres`) | `ui/Home.kt` | Refined top bar & pill/indicator tabs, cohesive hero cards for Recap & Badges, richer horizontal/grid cards with balanced vertical rhythm. |
| 3 | Collection Detail (`DetailScreen`) | `ui/Detail.kt` | Elevated hero header with artwork elevation/gradient scrim, unified Play/Shuffle pill CTA bar, cleaner track rows. |
| 4 | Search (`SearchScreen`) | `ui/QueueSearch.kt` | Pill search field with clear button (`Close`), grouped section cards/dividers, cleaner empty query prompt. |
| 5 | Up Next Queue (`QueueScreen`) | `ui/QueueSearch.kt` | Unified `SongRow`-style queue rows with current-track highlight badge, move/remove menu, and clear confirmation/affordance. |
| 6 | Now Playing (`NowPlaying`) | `ui/NowPlaying.kt` | Radial/ambient gradient fallback when artwork is absent, richer Cover elevation + Vinyl styling, refined scrubber/transport cluster & action toolbar, improved Lyrics surface. |
| 7 | Settings (`SettingsScreen`) | `ui/Settings.kt` | Grouped tonal section cards (`Surface` groups) instead of raw unbordered rows, clearer slider value pill and Backup/Restore card. |
| 8 | Themes & Backgrounds (`ThemesScreen`) | `ui/Settings.kt`, `ui/Theme.kt` | Clean palette swatch grid with check/selection ring, segmented pill selectors for player style/background/app background. |
| 9 | Monthly Recap (`RecapScreen`) | `ui/Recap.kt` | Elevated summary hero card, structured stat tiles, unified ranked list cards with top-artist spotlight. |
| 10 | Listening Badges (`BadgesScreen`) | `ui/Badges.kt` | Hero milestone progress card, unified filter chips, consistent badge tiles with crisp progress bars and unlock status pills. |
| 11 | Phone-to-Phone Transfer (`TransferScreen`) | `ui/Transfer.kt` | Clean mode selector, crisp QR card container with prominent PIN badge, grouped manual entry fields & status banner. |
| 12 | Modals & Song Menu (`DialogsHost`, `EqualizerDialog`, `SpeedDialog`) | `ui/Dialogs.kt`, `ui/NowPlaying.kt` | Cleaner `ModalBottomSheet` (or sectioned sheet) for the 13-action song menu, consistent dialog spacing & typography *(keeping all existing action labels/descriptions intact for usability & automated UI tests)*. |

---

## 5. Design Tokens & Reusable Components to Create

### 5.1 Design System Foundations (`ui/Theme.kt`, `ui/Tokens.kt` or `ui/ThemeTokens.kt`)
1. **`AppSpacing` / `AppRadius` / `AppElevation`:** Replace magic `.dp` literals (`4/8/12/16/20/24/32.dp`, corners `8/12/16/20/24.dp`, thumbnail sizes `44/48/56/96/120.dp`) with semantic tokens.
2. **`MyMusicTypography`:** Custom Material 3 `Typography` defining explicit hierarchy (display stats, screen titles, section headers, row titles/subtitles, numeric labels) so `Recap`, `Badges`, `NowPlaying`, and list screens stop overriding `FontWeight` inline.
3. **`MyMusicShapes`:** Unified Material 3 shape scale for small chips, medium cards, large hero surfaces, and dialogs.
4. **Surface Hierarchy Helpers:** Theme-aware tinted card colors & ambient dark backdrop gradient (preventing flat gray overlay on `NowPlaying` when no artwork is embedded).

### 5.2 Reusable UI Components (`ui/Components.kt` / `ui/Art.kt`)
1. **`AppTopBar` (upgraded `TopBar`):** Standardized height, consistent back-navigation touch target, optional subtitle/count, and subtle scrolled state contrast.
2. **`DockedMiniPlayer` (upgraded `MiniPlayer`):** Floating/tonal bar with subtle top border, thin playback progress strip, crisp cover frame, and responsive controls.
3. **`MediaListRow` (unifies `SongRow`, `ListRow`, `SimpleRow`, `QueueScreen` row, `SettingRow`):** Single flexible row component supporting leading cover/icon/badge slot, optional rank badge (`#1`), 1–2 line title/subtitle, active-playing tint, and custom trailing slot (`favorite` + `more`, chevron, count, or switch).
4. **`TonalSectionCard` & `HeroSummaryCard`:** Standardized elevated/tonal card containers replacing ad-hoc `.copy(alpha = 0.65f..0.88f)` `Surface` blocks across `ForYouTab`, `RecapScreen`, `BadgesScreen`, `TransferScreen`, and `SettingsScreen`.
5. **`StatTileCard`:** Generalized KPI tile extracted from `Recap.kt` (`StatTile`) for reuse in Recap stats and Transfers/Badges summaries.
6. **`ArtworkFrame` (upgraded `SongArt`):** Retains `ArtLoader` unchanged while upgrading missing-artwork placeholder visuals (tinted gradient/subtle surface with proportionally scaled `MusicNote` icon).
7. **`SectionHeader` (unifies `SectionTitle` + `ForYouTab` header):** Consistent horizontal header with optional `"See all"` action button or trailing count.
8. **`OptionChipGroup`:** Reusable chip row wrapping `FilterChip` selectors used in `ThemesScreen`, `BadgesScreen`, and `TransferScreen`.
9. **`LabeledActionSheet`:** Grouped modal sheet / dialog host helper to replace raw stacked `Row`/`TextButton` lists in `DialogsHost`.
