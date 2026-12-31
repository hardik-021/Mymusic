package com.example.mymusic.ui

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.snapping.SnapLayoutInfoProvider
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lyrics
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.Player
import com.example.mymusic.EqEngine
import com.example.mymusic.LyricsStore
import com.example.mymusic.PlayerStyle
import com.example.mymusic.PlayerUi
import com.example.mymusic.PlayerViewModel
import com.example.mymusic.Settings
import com.example.mymusic.SleepTimerState
import com.example.mymusic.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.roundToInt

private const val EQ_PREFS = "eq"
private const val KEY_UI_PRESET = "ui_preset_name"

fun readUiEqPreset(ctx: Context): String {
    val saved = ctx.getSharedPreferences(EQ_PREFS, Context.MODE_PRIVATE).getString(KEY_UI_PRESET, null)
    if (!saved.isNullOrBlank()) return saved
    val presets = EqEngine.presets()
    return presets.firstOrNull() ?: if (EqEngine.available) "Custom" else "Default"
}

private fun saveUiEqPreset(ctx: Context, label: String) {
    ctx.getSharedPreferences(EQ_PREFS, Context.MODE_PRIVATE).edit().putString(KEY_UI_PRESET, label).apply()
}

@Composable
fun NowPlaying(
    song: Song,
    ui: PlayerUi,
    artVersion: Int,
    settings: Settings,
    vm: PlayerViewModel,
    dialogs: DialogState,
    onQueue: () -> Unit,
    onGoToAlbum: (Long) -> Unit,
    onHideSong: (Song) -> Unit,
    onOpenSettings: () -> Unit,
    onClose: () -> Unit,
    onThemePickerVisibleChange: (Boolean) -> Unit = {},
) {
    val ctx = LocalContext.current
    val view = LocalView.current
    DisposableEffect(view, settings.keepScreenOn) {
        view.keepScreenOn = settings.keepScreenOn
        onDispose { view.keepScreenOn = false }
    }

    val sleepState by vm.sleepState.collectAsState()
    val sleep = if (sleepState.active) sleepState.remainingMs else null
    val favs by vm.favorites.collectAsState()
    var pos by remember { mutableLongStateOf(0L) }
    var dragging by remember { mutableStateOf(false) }
    var drag by remember { mutableFloatStateOf(0f) }
    var showLyrics by rememberSaveable { mutableStateOf(false) }
    var showThemePicker by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(showThemePicker) {
        onThemePickerVisibleChange(showThemePicker)
    }
    DisposableEffect(Unit) {
        onDispose { onThemePickerVisibleChange(false) }
    }
    var showMoreSheet by rememberSaveable { mutableStateOf(false) }
    var showEq by rememberSaveable { mutableStateOf(false) }
    var showSleep by rememberSaveable { mutableStateOf(false) }
    var showSpeed by rememberSaveable { mutableStateOf(false) }
    var eqEnabled by remember { mutableStateOf(EqEngine.enabled) }
    var eqPreset by remember { mutableStateOf(readUiEqPreset(ctx)) }

    LaunchedEffect(showEq, showMoreSheet, song.id, ui.isPlaying) {
        eqEnabled = EqEngine.enabled
        eqPreset = readUiEqPreset(ctx)
    }

    val style = PlayerStyle.fromKey(settings.playerStyle)
    val isLightStyle = style == PlayerStyle.LIGHT

    val scope = rememberCoroutineScope()
    val offsetY = remember { Animatable(0f) }
    val density = LocalDensity.current
    val dismissThresholdPx = with(density) { Dimens.SwipeDismissThreshold.toPx() }
    val artSwipeThresholdPx = with(density) { Dimens.ArtSwipeThreshold.toPx() }

    LaunchedEffect(song.id) {
        while (true) {
            if (!dragging) pos = vm.positionMs()
            delay(350)
        }
    }

    val dismissNestedScroll = remember(dismissThresholdPx) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (offsetY.value > 0f && available.y < 0f && source == NestedScrollSource.UserInput) {
                    val next = (offsetY.value + available.y).coerceAtLeast(0f)
                    val dy = next - offsetY.value
                    scope.launch { offsetY.snapTo(next) }
                    return Offset(0f, dy)
                }
                return Offset.Zero
            }

            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (available.y > 0f && source == NestedScrollSource.UserInput) {
                    scope.launch {
                        offsetY.snapTo((offsetY.value + available.y * Dimens.SwipeDampFactor).coerceAtLeast(0f))
                    }
                    return Offset(0f, available.y)
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (offsetY.value > 0f) {
                    if (offsetY.value >= dismissThresholdPx || available.y >= Dimens.SwipeDismissVelocityPx) {
                        onClose()
                    } else {
                        scope.launch { offsetY.animateTo(0f, spring(stiffness = Spring.StiffnessMediumLow)) }
                    }
                    return available
                }
                return Velocity.Zero
            }
        }
    }

    val bgImage by rememberCustomBg(settings.bgVersion)
    val hasCustomBg = settings.playerBg == "image" && bgImage != null
    val effectiveDark = !isLightStyle || hasCustomBg
    val baseContent = if (effectiveDark) Color.White else AppColors.LightPlayerText
    val secondaryContent = baseContent.copy(alpha = 0.65f)
    val accent = if (effectiveDark) AppColors.DarkTurquoisePrimary else AppColors.LightTurquoisePrimary
    val coverPalette by rememberCoverPalette(song, artVersion)
    val stylePalette = if (isLightStyle && settings.playerBg != "blur") null else coverPalette
    val dynamicBrush = rememberAnimatedPlayerBrush(style, stylePalette)

    val cfg = LocalConfiguration.current
    val isLandscape = cfg.screenWidthDp > cfg.screenHeightDp
    val isCompactHeight = cfg.screenHeightDp < 700 || isLandscape

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .offset { IntOffset(0, offsetY.value.roundToInt()) },
        color = Color.Transparent,
    ) {
        var lastVerticalDy by remember { mutableFloatStateOf(0f) }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(dismissNestedScroll)
                .pointerInput(dismissThresholdPx, showThemePicker) {
                    if (showThemePicker) return@pointerInput
                    detectVerticalDragGestures(
                        onDragStart = { lastVerticalDy = 0f },
                        onDragEnd = {
                            if (offsetY.value >= dismissThresholdPx || lastVerticalDy > 18f) {
                                onClose()
                            } else if (offsetY.value > 0f) {
                                scope.launch { offsetY.animateTo(0f, spring(stiffness = Spring.StiffnessMediumLow)) }
                            }
                        },
                        onDragCancel = {
                            scope.launch { offsetY.animateTo(0f, spring(stiffness = Spring.StiffnessMediumLow)) }
                        },
                        onVerticalDrag = { change, dragAmount ->
                            change.consume()
                            lastVerticalDy = dragAmount
                            scope.launch {
                                offsetY.snapTo((offsetY.value + dragAmount).coerceAtLeast(0f))
                            }
                        },
                    )
                },
        ) {
            // Animated cover-palette backdrop (colors only, never raw cover image)
            AnimatedContent(
                targetState = style to hasCustomBg,
                transitionSpec = { fadeIn(tween(260)) togetherWith fadeOut(tween(220)) },
                label = "playerStyleBg",
            ) { (_, customBg) ->
                if (customBg && bgImage != null) {
                    Box(Modifier.fillMaxSize()) {
                        Image(bgImage!!.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                        Box(
                            Modifier
                                .fillMaxSize()
                                .background(
                                    AppColors.Scrim.copy(
                                        alpha = settings.dim.coerceIn(Dimens.MinBackdropDim, Dimens.MaxBackdropDim),
                                    ),
                                ),
                        )
                    }
                } else {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .background(dynamicBrush),
                    )
                }
            }

            CompositionLocalProvider(LocalContentColor provides baseContent) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .displayCutoutPadding(),
                ) {
                    NowPlayingTopBar(
                        handleColor = baseContent.copy(alpha = Dimens.AlphaDragHandle),
                        baseContent = baseContent,
                        showLyrics = showLyrics,
                        onSelectLyrics = { showLyrics = it },
                        onClose = onClose,
                        onOpenThemePicker = { showThemePicker = true },
                        onMore = { showMoreSheet = true },
                    )

                    val dur = maxOf(ui.durationMs, 1L)
                    val shownPos = if (dragging) drag.toLong() else pos.coerceAtMost(ui.durationMs.coerceAtLeast(0L))

                    if (isLandscape) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(horizontal = Dimens.PlayerHorizontal, vertical = Dimens.Space4),
                            horizontalArrangement = Arrangement.spacedBy(Dimens.Space20),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            NowPlayingMediaSlot(
                                song = song,
                                artVersion = artVersion,
                                isPlaying = ui.isPlaying,
                                style = style,
                                showLyrics = showLyrics,
                                posMs = shownPos,
                                durationMs = dur,
                                queue = ui.queue,
                                currentIndex = ui.index,
                                accent = accent,
                                lightSurface = !effectiveDark,
                                swipeThresholdPx = artSwipeThresholdPx,
                                onNext = vm::next,
                                onPrev = vm::prev,
                                onSeek = { target ->
                                    vm.seekTo(target)
                                    pos = target
                                },
                                onJumpQueue = vm::playQueueIndex,
                                modifier = Modifier
                                    .weight(0.46f)
                                    .fillMaxHeight()
                                    .padding(vertical = Dimens.Space4),
                            )

                            Column(
                                modifier = Modifier
                                    .weight(0.54f)
                                    .fillMaxHeight()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(Dimens.Space8, Alignment.CenterVertically),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                NowPlayingTitleAndArtist(song, baseContent, secondaryContent)
                                NowPlayingActionIconRow(
                                    isFavorite = song.id in favs,
                                    sleepActive = sleepState.active,
                                    sleepRemaining = sleep,
                                    accent = accent,
                                    baseContent = baseContent,
                                    secondaryContent = secondaryContent,
                                    onToggleFavorite = { vm.toggleFavorite(song.id) },
                                    onAddToPlaylist = { dialogs.addTo = listOf(song) },
                                    onEqualizer = { showEq = true },
                                    onSleep = { showSleep = true },
                                    onQueue = onQueue,
                                )
                                if (style == PlayerStyle.RING) {
                                    SunsetQueueStrip(
                                        queue = ui.queue,
                                        currentIndex = ui.index,
                                        artVersion = artVersion,
                                        onJump = vm::playQueueIndex,
                                    )
                                } else {
                                    NowPlayingScrubRow(
                                        value = if (dragging) drag else pos.coerceAtMost(dur).toFloat(),
                                        durationFloat = dur.toFloat(),
                                        elapsedLabel = fmtTime(shownPos),
                                        totalLabel = fmtTime(ui.durationMs.coerceAtLeast(0L)),
                                        dragging = dragging,
                                        style = style,
                                        accent = accent,
                                        baseContent = baseContent,
                                        secondaryContent = secondaryContent,
                                        onStep = { deltaMs ->
                                            val target = (shownPos + deltaMs).coerceIn(0L, ui.durationMs.coerceAtLeast(0L))
                                            vm.seekTo(target)
                                            pos = target
                                        },
                                        onValueChange = { dragging = true; drag = it },
                                        onValueChangeFinished = {
                                            vm.seekTo(drag.toLong())
                                            pos = drag.toLong()
                                            dragging = false
                                        },
                                    )
                                }
                                NowPlayingTransportRow(
                                    isPlaying = ui.isPlaying,
                                    shuffle = ui.shuffle,
                                    repeat = ui.repeat,
                                    style = style,
                                    accent = accent,
                                    baseContent = baseContent,
                                    secondaryContent = secondaryContent,
                                    onToggleShuffle = vm::toggleShuffle,
                                    onPrev = vm::prev,
                                    onTogglePlay = vm::togglePlay,
                                    onNext = vm::next,
                                    onCycleRepeat = vm::cycleRepeat,
                                )
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(bottom = Dimens.Space14),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            NowPlayingMediaSlot(
                                song = song,
                                artVersion = artVersion,
                                isPlaying = ui.isPlaying,
                                style = style,
                                showLyrics = showLyrics,
                                posMs = shownPos,
                                durationMs = dur,
                                queue = ui.queue,
                                currentIndex = ui.index,
                                accent = accent,
                                lightSurface = !effectiveDark,
                                swipeThresholdPx = artSwipeThresholdPx,
                                onNext = vm::next,
                                onPrev = vm::prev,
                                onSeek = { target ->
                                    vm.seekTo(target)
                                    pos = target
                                },
                                onJumpQueue = vm::playQueueIndex,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .padding(horizontal = Dimens.PlayerHorizontal, vertical = Dimens.Space4),
                            )

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = Dimens.PlayerHorizontal),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) Dimens.Space8 else Dimens.Space12),
                            ) {
                                NowPlayingTitleAndArtist(song, baseContent, secondaryContent)
                                NowPlayingActionIconRow(
                                    isFavorite = song.id in favs,
                                    sleepActive = sleepState.active,
                                    sleepRemaining = sleep,
                                    accent = accent,
                                    baseContent = baseContent,
                                    secondaryContent = secondaryContent,
                                    onToggleFavorite = { vm.toggleFavorite(song.id) },
                                    onAddToPlaylist = { dialogs.addTo = listOf(song) },
                                    onEqualizer = { showEq = true },
                                    onSleep = { showSleep = true },
                                    onQueue = onQueue,
                                )
                                if (style == PlayerStyle.RING) {
                                    SunsetQueueStrip(
                                        queue = ui.queue,
                                        currentIndex = ui.index,
                                        artVersion = artVersion,
                                        onJump = vm::playQueueIndex,
                                    )
                                } else {
                                    NowPlayingScrubRow(
                                        value = if (dragging) drag else pos.coerceAtMost(dur).toFloat(),
                                        durationFloat = dur.toFloat(),
                                        elapsedLabel = fmtTime(shownPos),
                                        totalLabel = fmtTime(ui.durationMs.coerceAtLeast(0L)),
                                        dragging = dragging,
                                        style = style,
                                        accent = accent,
                                        baseContent = baseContent,
                                        secondaryContent = secondaryContent,
                                        onStep = { deltaMs ->
                                            val target = (shownPos + deltaMs).coerceIn(0L, ui.durationMs.coerceAtLeast(0L))
                                            vm.seekTo(target)
                                            pos = target
                                        },
                                        onValueChange = { dragging = true; drag = it },
                                        onValueChangeFinished = {
                                            vm.seekTo(drag.toLong())
                                            pos = drag.toLong()
                                            dragging = false
                                        },
                                    )
                                }
                                NowPlayingTransportRow(
                                    isPlaying = ui.isPlaying,
                                    shuffle = ui.shuffle,
                                    repeat = ui.repeat,
                                    style = style,
                                    accent = accent,
                                    baseContent = baseContent,
                                    secondaryContent = secondaryContent,
                                    onToggleShuffle = vm::toggleShuffle,
                                    onPrev = vm::prev,
                                    onTogglePlay = vm::togglePlay,
                                    onNext = vm::next,
                                    onCycleRepeat = vm::cycleRepeat,
                                )
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = showThemePicker,
                enter = fadeIn(tween(240)),
                exit = fadeOut(tween(200)),
            ) {
                NowPlayingThemePickerOverlay(
                    song = song,
                    artVersion = artVersion,
                    initialStyle = style,
                    onDismiss = { showThemePicker = false },
                    onApply = { picked ->
                        vm.updateSettings { it.copy(playerStyle = picked.key) }
                        showThemePicker = false
                        vm.notify("Player theme: ${picked.label}")
                    },
                )
            }
        }
    }

    if (showEq) {
        EqualizerDialog(
            onStateChanged = { enabled, label ->
                eqEnabled = enabled
                if (label != null) {
                    saveUiEqPreset(ctx, label)
                    eqPreset = label
                }
            },
            onDismiss = {
                eqEnabled = EqEngine.enabled
                eqPreset = readUiEqPreset(ctx)
                showEq = false
            },
        )
    }
    if (showSleep) {
        SleepTimerSheet(
            sleepState = sleepState,
            accentColor = accent,
            onAccentColor = if (effectiveDark) AppColors.DarkTurquoiseOnPrimary else Color.White,
            onStartDuration = { ms -> vm.startSleepTimerDuration(ms); showSleep = false },
            onStartSongEnd = { vm.startSleepTimerEndOfSong(); showSleep = false },
            onStopTimer = { vm.cancelSleepTimer(); showSleep = false },
            onDismiss = { showSleep = false },
        )
    }
    if (showSpeed) {
        SpeedDialog(current = ui.speed, onSet = vm::setSpeed, onDismiss = { showSpeed = false })
    }
    if (showMoreSheet) {
        NowPlayingMoreSheet(
            song = song,
            artVersion = artVersion,
            speed = ui.speed,
            sleepState = sleepState,
            settings = settings,
            eqPreset = eqPreset,
            eqEnabled = eqEnabled,
            vm = vm,
            dialogs = dialogs,
            onRestart = {
                vm.seekTo(0L)
                pos = 0L
                vm.notify("Restarted at 0:00")
            },
            onOpenEqualizer = { showEq = true },
            onOpenSleepTimer = { showSleep = true },
            onOpenSpeed = { showSpeed = true },
            onGoToAlbum = onGoToAlbum,
            onHideSong = onHideSong,
            onOpenSettings = onOpenSettings,
            onDismiss = { showMoreSheet = false },
        )
    }
}

@Composable
private fun NowPlayingTopBar(
    handleColor: Color,
    baseContent: Color,
    showLyrics: Boolean,
    onSelectLyrics: (Boolean) -> Unit,
    onClose: () -> Unit,
    onOpenThemePicker: () -> Unit,
    onMore: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.TopBarHorizontal),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(Dimens.Space6))
        Box(
            Modifier
                .size(width = Dimens.DragHandleWidth, height = Dimens.DragHandleHeight)
                .clip(AppShapes.Pill)
                .background(handleColor),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LabeledIconButton(
                label = "Collapse",
                onClick = onClose,
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = "Collapse Now Playing",
                    tint = baseContent,
                    modifier = Modifier.size(28.dp),
                )
            }

            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
            ) {
                Box(
                    modifier = Modifier
                        .heightIn(min = Dimens.SliderTouchHeight)
                        .clip(AppShapes.Pill)
                        .clickable { onSelectLyrics(false) }
                        .padding(horizontal = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Song",
                        maxLines = 1,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = if (!showLyrics) 20.sp else 18.sp,
                            fontWeight = if (!showLyrics) FontWeight.SemiBold else FontWeight.Medium,
                        ),
                        color = if (!showLyrics) baseContent else baseContent.copy(alpha = 0.60f),
                    )
                }
                Box(
                    Modifier
                        .width(1.dp)
                        .height(20.dp)
                        .background(baseContent.copy(alpha = 0.35f)),
                )
                Box(
                    modifier = Modifier
                        .heightIn(min = Dimens.SliderTouchHeight)
                        .clip(AppShapes.Pill)
                        .clickable { onSelectLyrics(true) }
                        .padding(horizontal = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Lyrics",
                        maxLines = 1,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = if (showLyrics) 20.sp else 18.sp,
                            fontWeight = if (showLyrics) FontWeight.SemiBold else FontWeight.Medium,
                        ),
                        color = if (showLyrics) baseContent else baseContent.copy(alpha = 0.60f),
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimens.Space4),
            ) {
                NowPlayingThemeButton(
                    tint = baseContent,
                    onClick = onOpenThemePicker,
                )
                LabeledIconButton(
                    label = "More options",
                    onClick = onMore,
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "More options",
                        tint = baseContent,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun NowPlayingMediaSlot(
    song: Song,
    artVersion: Int,
    isPlaying: Boolean,
    style: PlayerStyle,
    showLyrics: Boolean,
    posMs: Long,
    durationMs: Long,
    queue: List<Song>,
    currentIndex: Int,
    accent: Color,
    lightSurface: Boolean,
    swipeThresholdPx: Float,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onSeek: (Long) -> Unit,
    onJumpQueue: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val artOffsetX = remember { Animatable(0f) }
    var lastHorizontalDx by remember { mutableFloatStateOf(0f) }

    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        AnimatedContent(
            targetState = showLyrics,
            transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(180)) },
            label = "songOrLyrics",
        ) { lyricsActive ->
            if (lyricsActive) {
                LyricsPane(song, posMs, accent, lightSurface, Modifier.fillMaxSize())
            } else {
                val screenWidth = LocalConfiguration.current.screenWidthDp.dp
                val artSide = computePlayerArtSide(
                    screenWidth = screenWidth,
                    availableHeightForArt = maxHeight,
                    maxSlotWidth = maxWidth,
                )
                val swipeModifier = if (style == PlayerStyle.RING) {
                    Modifier
                } else {
                    Modifier
                        .graphicsLayer {
                            val dx = artOffsetX.value
                            translationX = dx
                            val progress = (abs(dx) / swipeThresholdPx).coerceIn(0f, 1f)
                            val s = 1f - progress * 0.05f
                            scaleX = s
                            scaleY = s
                            alpha = 1f - progress * 0.18f
                        }
                        .pointerInput(swipeThresholdPx) {
                            detectHorizontalDragGestures(
                                onDragStart = { lastHorizontalDx = 0f },
                                onDragEnd = {
                                    val dx = artOffsetX.value
                                    when {
                                        dx <= -swipeThresholdPx || lastHorizontalDx < -18f -> onNext()
                                        dx >= swipeThresholdPx || lastHorizontalDx > 18f -> onPrev()
                                    }
                                    scope.launch {
                                        artOffsetX.animateTo(0f, spring(stiffness = Spring.StiffnessMedium))
                                    }
                                },
                                onDragCancel = {
                                    scope.launch {
                                        artOffsetX.animateTo(0f, spring(stiffness = Spring.StiffnessMedium))
                                    }
                                },
                                onHorizontalDrag = { change, dragAmount ->
                                    change.consume()
                                    lastHorizontalDx = dragAmount
                                    scope.launch {
                                        artOffsetX.snapTo(artOffsetX.value + dragAmount)
                                    }
                                },
                            )
                        }
                }

                Box(
                    modifier = Modifier.fillMaxSize().then(swipeModifier),
                    contentAlignment = Alignment.Center,
                ) {
                    AnimatedContent(
                        targetState = style,
                        transitionSpec = { fadeIn(tween(260)) togetherWith fadeOut(tween(200)) },
                        label = "playerVisualStyle",
                    ) { targetStyle ->
                        when (targetStyle) {
                            PlayerStyle.VINYL -> VinylClassicVisual(
                                song = song,
                                artVersion = artVersion,
                                playing = isPlaying,
                                artSide = artSide,
                            )
                            PlayerStyle.RING -> SunsetRingVisual(
                                song = song,
                                artVersion = artVersion,
                                posMs = posMs,
                                durationMs = durationMs,
                                artSide = artSide,
                                onSeek = onSeek,
                            )
                            PlayerStyle.LIGHT -> FrostedLightVisual(
                                song = song,
                                artVersion = artVersion,
                                artSide = artSide,
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun Modifier.horizontalEdgeFade(fadeWidth: Dp = 24.dp): Modifier =
    graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        .drawWithContent {
            drawContent()
            if (size.width <= 0f) return@drawWithContent
            val fadePx = fadeWidth.toPx().coerceAtMost(size.width / 2f)
            val leftFraction = (fadePx / size.width).coerceIn(0f, 0.5f)
            val rightFraction = (1f - leftFraction).coerceIn(0.5f, 1f)
            drawRect(
                brush = Brush.horizontalGradient(
                    0f to Color.Transparent,
                    leftFraction to Color.Black,
                    rightFraction to Color.Black,
                    1f to Color.Transparent,
                ),
                size = Size(size.width, size.height),
                blendMode = BlendMode.DstIn,
            )
        }

@Composable
private fun MarqueeEdgeText(
    text: String,
    style: androidx.compose.ui.text.TextStyle,
    color: Color,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalEdgeFade(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = style,
            color = color,
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier.basicMarquee(iterations = Int.MAX_VALUE),
        )
    }
}

@Composable
private fun NowPlayingTitleAndArtist(
    song: Song,
    baseContent: Color,
    secondaryContent: Color,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        key(song.id) {
            MarqueeEdgeText(
                text = song.title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = baseContent,
            )
            Spacer(Modifier.height(Dimens.Space4))
            MarqueeEdgeText(
                text = song.displayArtist(),
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                color = secondaryContent,
            )
        }
    }
}

@Composable
private fun NowPlayingActionIconRow(
    isFavorite: Boolean,
    sleepActive: Boolean,
    sleepRemaining: Long?,
    accent: Color,
    baseContent: Color,
    secondaryContent: Color,
    onToggleFavorite: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onEqualizer: () -> Unit,
    onSleep: () -> Unit,
    onQueue: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LabeledIconButton(
            label = if (isFavorite) "Remove favorite" else "Favorite",
            onClick = onToggleFavorite,
        ) {
            Icon(
                imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = if (isFavorite) "Remove from favorites" else "Add to favorites",
                tint = if (isFavorite) AppColors.FavoriteHeart else baseContent.copy(alpha = 0.85f),
            )
        }
        LabeledIconButton(label = "Add to playlist", onClick = onAddToPlaylist) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.PlaylistAdd,
                contentDescription = "Add to playlist",
                tint = baseContent.copy(alpha = 0.85f),
            )
        }
        LabeledIconButton(label = "Equalizer", onClick = onEqualizer) {
            Icon(
                imageVector = Icons.Default.Equalizer,
                contentDescription = "Equalizer",
                tint = if (EqEngine.enabled) accent else baseContent.copy(alpha = 0.85f),
            )
        }
        LabeledIconButton(label = "Sleep timer", onClick = onSleep) {
            Icon(
                imageVector = Icons.Default.Bedtime,
                contentDescription = if (sleepActive) {
                    sleepRemaining?.let { "Sleep timer (${fmtTime(it)})" } ?: "Sleep timer active"
                } else {
                    "Sleep timer"
                },
                tint = if (sleepActive) accent else baseContent.copy(alpha = 0.85f),
            )
        }
        LabeledIconButton(label = "Queue", onClick = onQueue) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.QueueMusic,
                contentDescription = "Queue",
                tint = baseContent.copy(alpha = 0.85f),
            )
        }
    }
}

@Composable
private fun NowPlayingScrubRow(
    value: Float,
    durationFloat: Float,
    elapsedLabel: String,
    totalLabel: String,
    dragging: Boolean,
    style: PlayerStyle,
    accent: Color,
    baseContent: Color,
    secondaryContent: Color,
    onStep: (Long) -> Unit,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
) {
    val isLight = style == PlayerStyle.LIGHT
    val trackAccent = if (isLight) AppColors.LightPlayerText else accent
    val pillBg = if (isLight) AppColors.LightPlayerText else AppColors.ScrubberPillBackground
    val pillFg = if (isLight) Color.White else AppColors.ScrubberPillContent

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimens.Space6),
    ) {
        LabeledIconButton(label = "Back 10s", onClick = { onStep(-10_000L) }) {
            Icon(Icons.Default.Replay10, "Rewind 10 seconds", tint = baseContent.copy(alpha = 0.90f))
        }
        TimeScrubber(
            value = value,
            durationFloat = durationFloat,
            elapsedLabel = elapsedLabel,
            totalLabel = totalLabel,
            dragging = dragging,
            accentColor = trackAccent,
            trackColor = secondaryContent,
            onValueChange = onValueChange,
            onValueChangeFinished = onValueChangeFinished,
            modifier = Modifier.weight(1f),
            pillBackgroundColor = pillBg,
            pillContentColor = pillFg,
            pillBorderColor = baseContent.copy(alpha = 0.16f),
        )
        LabeledIconButton(label = "Forward 10s", onClick = { onStep(10_000L) }) {
            Icon(Icons.Default.Forward10, "Forward 10 seconds", tint = baseContent.copy(alpha = 0.90f))
        }
    }
}

@Composable
private fun NowPlayingTransportRow(
    isPlaying: Boolean,
    shuffle: Boolean,
    repeat: Int,
    style: PlayerStyle,
    accent: Color,
    baseContent: Color,
    secondaryContent: Color,
    onToggleShuffle: () -> Unit,
    onPrev: () -> Unit,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    onCycleRepeat: () -> Unit,
) {
    val playContainer = when (style) {
        PlayerStyle.VINYL -> Color.White
        PlayerStyle.RING -> Color.White.copy(alpha = 0.25f)
        PlayerStyle.LIGHT -> AppColors.LightPlayerText
    }
    val playContent = when (style) {
        PlayerStyle.VINYL -> AppColors.LightPlayerText
        PlayerStyle.RING -> Color.White
        PlayerStyle.LIGHT -> Color.White
    }
    val playBorder = when (style) {
        PlayerStyle.RING -> BorderStroke(1.5.dp, Color.White.copy(alpha = 0.35f))
        else -> null
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LabeledIconButton(label = "Shuffle", onClick = onToggleShuffle) {
            Icon(
                imageVector = Icons.Default.Shuffle,
                contentDescription = "Shuffle",
                tint = if (shuffle) accent else secondaryContent,
            )
        }
        LabeledIconButton(label = "Previous", onClick = onPrev) {
            Icon(
                imageVector = Icons.Default.SkipPrevious,
                contentDescription = "Previous",
                tint = baseContent,
                modifier = Modifier.size(Dimens.SkipButtonIcon),
            )
        }
        val (playAnchorMod, triggerPlayLabel) = rememberButtonLabelAnchor(if (isPlaying) "Pause" else "Play")
        Surface(
            onClick = {
                triggerPlayLabel()
                onTogglePlay()
            },
            modifier = Modifier.size(Dimens.PlayButtonSize).then(playAnchorMod),
            shape = CircleShape,
            color = playContainer,
            contentColor = playContent,
            border = playBorder,
            shadowElevation = if (style == PlayerStyle.RING) 0.dp else 8.dp,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    modifier = Modifier.size(Dimens.PlayButtonIcon),
                )
            }
        }
        LabeledIconButton(label = "Next", onClick = onNext) {
            Icon(
                imageVector = Icons.Default.SkipNext,
                contentDescription = "Next",
                tint = baseContent,
                modifier = Modifier.size(Dimens.SkipButtonIcon),
            )
        }
        LabeledIconButton(
            label = when (repeat) {
                Player.REPEAT_MODE_ONE -> "Repeat one"
                Player.REPEAT_MODE_ALL -> "Repeat all"
                else -> "Repeat"
            },
            onClick = onCycleRepeat,
        ) {
            Icon(
                imageVector = if (repeat == Player.REPEAT_MODE_ONE) Icons.Default.RepeatOne else Icons.Default.Repeat,
                contentDescription = "Repeat",
                tint = if (repeat == Player.REPEAT_MODE_OFF) secondaryContent else accent,
            )
        }
    }
}

// ------------------------------------------------------------------ lyrics

@Composable
private fun LyricsPane(
    song: Song,
    posMs: Long,
    accent: Color,
    lightSurface: Boolean,
    modifier: Modifier,
) {
    val ctx = LocalContext.current
    var reload by remember { mutableIntStateOf(0) }
    var editing by remember { mutableStateOf(false) }
    var loaded by remember(song.id, reload) { mutableStateOf<Pair<Boolean, String?>>(false to null) }
    LaunchedEffect(song.id, reload) {
        loaded = true to withContext(Dispatchers.IO) { LyricsStore.saved(ctx, song) ?: LyricsStore.readEmbedded(ctx, song) }
    }
    val text = loaded.second
    val lines = remember(text) { LyricsStore.parse(text ?: "") }
    val importer = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            val t = runCatching { ctx.contentResolver.openInputStream(uri)?.use { it.readBytes().decodeToString() } }.getOrNull()
            if (!t.isNullOrBlank()) { LyricsStore.save(ctx, song.id, t); reload++ }
        }
    }

    val panelBg = if (lightSurface) Color.White.copy(alpha = 0.65f) else Color.Black.copy(alpha = 0.28f)
    val panelFg = if (lightSurface) AppColors.LightPlayerText else Color.White
    val panelMuted = panelFg.copy(alpha = 0.65f)

    Surface(
        modifier = modifier,
        shape = AppShapes.Card,
        color = panelBg,
        contentColor = panelFg,
        border = BorderStroke(Dimens.BorderHairline, panelFg.copy(alpha = 0.14f)),
    ) {
        Column(Modifier.fillMaxSize()) {
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                when {
                    !loaded.first -> LoadingState(message = "Loading lyrics…")
                    text == null -> Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = Dimens.Space24),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(Dimens.NoPermissionIconBox)
                                .clip(AppShapes.Pill)
                                .background(panelFg.copy(alpha = 0.08f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lyrics,
                                contentDescription = null,
                                modifier = Modifier.size(Dimens.HeroIconSize),
                                tint = panelMuted,
                            )
                        }
                        Spacer(Modifier.height(Dimens.Space14))
                        Text("No lyrics available", style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(Dimens.Space6))
                        Text(
                            text = "Import a .lrc or .txt file, or paste your own lyrics for this song.",
                            style = MaterialTheme.typography.bodySmall,
                            color = panelMuted,
                            textAlign = TextAlign.Center,
                        )
                    }
                    lines.isNotEmpty() -> {
                        val idx = lines.indexOfLast { it.timeMs <= posMs }
                        val listState = rememberLazyListState()
                        val vPad = (maxHeight / 3).coerceAtLeast(Dimens.Space24)
                        LaunchedEffect(idx) {
                            if (idx >= 0) listState.animateScrollToItem(idx)
                        }
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            state = listState,
                            contentPadding = PaddingValues(horizontal = Dimens.Space14, vertical = vPad),
                            verticalArrangement = Arrangement.spacedBy(Dimens.Space8),
                        ) {
                            itemsIndexed(lines) { i, l ->
                                val isActive = i == idx
                                val bgColor by animateColorAsState(
                                    targetValue = if (isActive) accent.copy(alpha = 0.22f) else Color.Transparent,
                                    animationSpec = tween(durationMillis = 220),
                                    label = "lyricLineBg",
                                )
                                val textColor by animateColorAsState(
                                    targetValue = if (isActive) panelFg else panelMuted,
                                    animationSpec = tween(durationMillis = 220),
                                    label = "lyricLineColor",
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(AppShapes.SmallCard)
                                        .background(bgColor)
                                        .padding(horizontal = Dimens.Space12, vertical = Dimens.Space8),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = l.text.ifBlank { "♪" },
                                        textAlign = TextAlign.Center,
                                        style = if (isActive) {
                                            MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                                        } else {
                                            MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Normal)
                                        },
                                        color = textColor,
                                    )
                                }
                            }
                        }
                    }
                    else -> Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = Dimens.Space20, vertical = Dimens.Space24),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = text.orEmpty(),
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Normal),
                            color = panelFg,
                        )
                    }
                }
            }
            HorizontalDivider(color = panelFg.copy(alpha = 0.14f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.Space8, vertical = Dimens.Space2),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    onClick = { importer.launch(arrayOf("*/*")) },
                    colors = ButtonDefaults.textButtonColors(contentColor = accent),
                ) {
                    Icon(Icons.Default.UploadFile, null, modifier = Modifier.size(Dimens.SmallIconSize))
                    Spacer(Modifier.width(Dimens.Space6))
                    Text("Import file", style = MaterialTheme.typography.labelLarge)
                }
                Spacer(Modifier.width(Dimens.Space8))
                TextButton(
                    onClick = { editing = true },
                    colors = ButtonDefaults.textButtonColors(contentColor = accent),
                ) {
                    Icon(Icons.Default.Edit, null, modifier = Modifier.size(Dimens.SmallIconSize))
                    Spacer(Modifier.width(Dimens.Space6))
                    Text(if (text == null) "Paste" else "Edit", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }

    if (editing) {
        var draft by remember { mutableStateOf(text ?: "") }
        AlertDialog(
            onDismissRequest = { editing = false },
            shape = AppShapes.Card,
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            title = { Text("Lyrics", style = MaterialTheme.typography.titleLarge) },
            text = {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    shape = AppShapes.SmallCard,
                    modifier = Modifier.fillMaxWidth().height(Dimens.LyricsEditorHeight),
                    placeholder = { Text("Plain text, or timed lines like [01:23.45] words") },
                )
            },
            confirmButton = { TextButton(onClick = { LyricsStore.save(ctx, song.id, draft); reload++; editing = false }) { Text("Save") } },
            dismissButton = { TextButton(onClick = { editing = false }) { Text("Cancel") } },
        )
    }
}

// ------------------------------------------------------------------ equalizer, sleep & speed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EqualizerDialog(
    onStateChanged: (enabled: Boolean, presetLabel: String?) -> Unit = { _, _ -> },
    onDismiss: () -> Unit,
) {
    val ctx = LocalContext.current
    var enabled by remember { mutableStateOf(EqEngine.enabled) }
    var bass by remember { mutableFloatStateOf(EqEngine.bassStrength.toFloat()) }
    var virt by remember { mutableFloatStateOf(EqEngine.virtStrength.toFloat()) }
    val bands = remember { EqEngine.bands() }
    val presets = remember { EqEngine.presets() }
    val range = remember { EqEngine.levelRange() }
    val levels = remember { mutableStateListOf<Float>().apply { bands.forEach { add(it.level.toFloat()) } } }
    var selectedPreset by remember { mutableStateOf(readUiEqPreset(ctx)) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val chipColors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = MaterialTheme.colorScheme.primary,
        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = AppShapes.BottomSheet,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = Dimens.ScreenHorizontal, end = Dimens.Space8, bottom = Dimens.Space12),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Default.Equalizer, null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(Dimens.Space10))
                Column(Modifier.weight(1f)) {
                    Text("Equalizer", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = if (enabled) selectedPreset else "Off",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = enabled,
                    onCheckedChange = {
                        enabled = it
                        EqEngine.enable(it)
                        onStateChanged(it, null)
                    },
                )
                Spacer(Modifier.width(Dimens.Space4))
                TextButton(onClick = onDismiss) { Text("Done") }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            if (bands.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(Dimens.Space24),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Start playing a song first.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = Dimens.ScreenHorizontal, vertical = Dimens.Space12),
                    verticalArrangement = Arrangement.spacedBy(Dimens.Space12),
                ) {
                    if (presets.isNotEmpty()) {
                        Text("Presets", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(Dimens.Space8),
                        ) {
                            presets.forEachIndexed { i, name ->
                                val selected = selectedPreset.equals(name, ignoreCase = true)
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        EqEngine.usePreset(i)
                                        EqEngine.bands().forEachIndexed { b, band -> levels[b] = band.level.toFloat() }
                                        selectedPreset = name
                                        onStateChanged(enabled, name)
                                    },
                                    label = { Text(name, style = MaterialTheme.typography.labelMedium) },
                                    shape = AppShapes.Pill,
                                    colors = chipColors,
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = selected,
                                        borderColor = MaterialTheme.colorScheme.outlineVariant,
                                    ),
                                )
                            }
                        }
                    }

                    Surface(
                        shape = AppShapes.SmallCard,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = BorderStroke(Dimens.BorderHairline, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = Dimens.Space14, vertical = Dimens.Space12),
                            verticalArrangement = Arrangement.spacedBy(Dimens.Space4),
                        ) {
                            bands.forEachIndexed { i, b ->
                                val freq = if (b.centerHz >= 1000) "${b.centerHz / 1000} kHz" else "${b.centerHz} Hz"
                                val db = levels[i] / 100f
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(freq, style = MaterialTheme.typography.labelMedium)
                                    Text(
                                        text = "%+.1f dB".format(db),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                                AppSlider(
                                    value = levels[i],
                                    onValueChange = {
                                        levels[i] = it
                                        EqEngine.setBand(b.index, it.toInt())
                                        selectedPreset = "Custom"
                                        onStateChanged(enabled, "Custom")
                                    },
                                    valueRange = range.first.toFloat()..range.second.toFloat(),
                                    label = freq,
                                    formatValue = { "%+.1f dB".format(it / 100f) },
                                )
                            }
                        }
                    }

                    Surface(
                        shape = AppShapes.SmallCard,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = BorderStroke(Dimens.BorderHairline, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = Dimens.Space14, vertical = Dimens.Space12),
                            verticalArrangement = Arrangement.spacedBy(Dimens.Space4),
                        ) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Bass boost", style = MaterialTheme.typography.labelMedium)
                                Text("${(bass / 10f).toInt()}%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                            AppSlider(
                                value = bass,
                                onValueChange = { bass = it; EqEngine.setBass(it.toInt()) },
                                valueRange = 0f..1000f,
                                label = "Bass boost",
                                formatValue = { "${(it / 10f).toInt()}%" },
                            )
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Virtualizer", style = MaterialTheme.typography.labelMedium)
                                Text("${(virt / 10f).toInt()}%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                            AppSlider(
                                value = virt,
                                onValueChange = { virt = it; EqEngine.setVirtualizer(it.toInt()) },
                                valueRange = 0f..1000f,
                                label = "Virtualizer",
                                formatValue = { "${(it / 10f).toInt()}%" },
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun fmtSleepCountdown(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val h = totalSec / 3600L
    val m = (totalSec % 3600L) / 60L
    val s = totalSec % 60L
    return if (h > 0L) "%02d:%02d:%02d".format(h, m, s) else "%02d:%02d".format(m, s)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SleepTimerSheet(
    sleepState: SleepTimerState,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    onAccentColor: Color = MaterialTheme.colorScheme.onPrimary,
    onStartDuration: (Long) -> Unit,
    onStartSongEnd: () -> Unit,
    onStopTimer: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scheme = MaterialTheme.colorScheme
    val initialSeconds = remember {
        if (sleepState.active && !sleepState.stopAtSongEnd && (sleepState.remainingMs ?: 0L) > 0L) {
            ((sleepState.remainingMs ?: 0L) / 1000L).toInt().coerceIn(0, 23 * 3600 + 59 * 60 + 59)
        } else {
            15 * 60
        }
    }
    var hours by remember { mutableIntStateOf(initialSeconds / 3600) }
    var minutes by remember { mutableIntStateOf((initialSeconds % 3600) / 60) }
    var seconds by remember { mutableIntStateOf(initialSeconds % 60) }
    var stopAtSongEnd by remember { mutableStateOf(sleepState.active && sleepState.stopAtSongEnd) }
    var wheelSyncToken by remember { mutableIntStateOf(0) }

    val selectedTotalSec = hours * 3600L + minutes * 60L + seconds
    val canStart = stopAtSongEnd || selectedTotalSec > 0L

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = AppShapes.BottomSheet,
        containerColor = scheme.surfaceContainer,
        contentColor = scheme.onSurface,
        scrimColor = Color.Black.copy(alpha = 0.58f),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = Dimens.ScreenHorizontal)
                .padding(bottom = Dimens.Space18),
            verticalArrangement = Arrangement.spacedBy(Dimens.Space14),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Default.Bedtime, contentDescription = null, tint = accentColor)
                Spacer(Modifier.width(Dimens.Space10))
                Column(Modifier.weight(1f)) {
                    Text("Stop music after", style = MaterialTheme.typography.titleLarge)
                    if (!sleepState.active) {
                        Text(
                            text = "Choose duration or end of current song",
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                        )
                    }
                }
            }

            if (sleepState.active) {
                Surface(
                    shape = AppShapes.SmallCard,
                    color = accentColor.copy(alpha = 0.14f),
                    border = BorderStroke(Dimens.BorderHairline, accentColor.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(Dimens.Space14),
                        verticalArrangement = Arrangement.spacedBy(Dimens.Space10),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = if (sleepState.stopAtSongEnd) "Stopping at end of current song" else "Time remaining",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = accentColor,
                                )
                                val rem = sleepState.remainingMs
                                if (rem != null) {
                                    Text(
                                        text = if (sleepState.stopAtSongEnd) "Track ends in ${fmtSleepCountdown(rem)}" else fmtSleepCountdown(rem),
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontFeatureSettings = "tnum",
                                        ),
                                        color = scheme.onSurface,
                                    )
                                }
                            }
                            Button(
                                onClick = onStopTimer,
                                shape = AppShapes.Pill,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = scheme.error,
                                    contentColor = scheme.onError,
                                ),
                            ) {
                                Icon(Icons.Default.Stop, contentDescription = null, modifier = Modifier.size(Dimens.SmallIconSize))
                                Spacer(Modifier.width(Dimens.Space6))
                                Text("STOP TIMER", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }

            // Three looping/snapping scroll wheels: Hours : Minutes : Seconds
            Surface(
                shape = AppShapes.Card,
                color = scheme.surfaceContainerHigh,
                border = BorderStroke(Dimens.BorderHairline, scheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Dimens.Space12, vertical = Dimens.Space12),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    WheelNumberPicker(
                        value = hours,
                        count = 24,
                        label = "hr",
                        syncToken = wheelSyncToken,
                        accentColor = accentColor,
                        onValueChange = {
                            hours = it
                            if (stopAtSongEnd) stopAtSongEnd = false
                        },
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = ":",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = scheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = Dimens.Space14),
                    )
                    WheelNumberPicker(
                        value = minutes,
                        count = 60,
                        label = "min",
                        syncToken = wheelSyncToken,
                        accentColor = accentColor,
                        onValueChange = {
                            minutes = it
                            if (stopAtSongEnd) stopAtSongEnd = false
                        },
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = ":",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = scheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = Dimens.Space14),
                    )
                    WheelNumberPicker(
                        value = seconds,
                        count = 60,
                        label = "sec",
                        syncToken = wheelSyncToken,
                        accentColor = accentColor,
                        onValueChange = {
                            seconds = it
                            if (stopAtSongEnd) stopAtSongEnd = false
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Preset cards: 15m, 30m, 45m, 60m with alarm clock icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Dimens.Space8),
            ) {
                listOf(15, 30, 45, 60).forEach { mins ->
                    val targetSec = mins * 60L
                    val selected = !stopAtSongEnd && selectedTotalSec == targetSec
                    Surface(
                        onClick = {
                            stopAtSongEnd = false
                            hours = mins / 60
                            minutes = mins % 60
                            seconds = 0
                            wheelSyncToken++
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 56.dp),
                        shape = AppShapes.SmallCard,
                        color = if (selected) accentColor.copy(alpha = 0.16f) else scheme.surfaceContainerHigh,
                        contentColor = if (selected) accentColor else scheme.onSurface,
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else Dimens.BorderHairline,
                            color = if (selected) accentColor else scheme.outlineVariant,
                        ),
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = Dimens.Space10, horizontal = Dimens.Space4),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Default.Alarm,
                                contentDescription = null,
                                modifier = Modifier.size(Dimens.SmallIconSize),
                                tint = if (selected) accentColor else scheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(Dimens.Space4))
                            Text(
                                text = "${mins}m",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            )
                        }
                    }
                }
            }

            // Stop when current song ends option
            Surface(
                onClick = { stopAtSongEnd = !stopAtSongEnd },
                shape = AppShapes.SmallCard,
                color = if (stopAtSongEnd) accentColor.copy(alpha = 0.16f) else scheme.surfaceContainerHigh,
                contentColor = scheme.onSurface,
                border = BorderStroke(
                    width = if (stopAtSongEnd) 1.5.dp else Dimens.BorderHairline,
                    color = if (stopAtSongEnd) accentColor else scheme.outlineVariant,
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Dimens.Space14, vertical = Dimens.Space12),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = null,
                        tint = if (stopAtSongEnd) accentColor else scheme.onSurfaceVariant,
                        modifier = Modifier.size(Dimens.MediumIconSize),
                    )
                    Spacer(Modifier.width(Dimens.Space12))
                    Text(
                        text = "Stop when current song ends",
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (stopAtSongEnd) accentColor else scheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        imageVector = if (stopAtSongEnd) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                        contentDescription = if (stopAtSongEnd) "Selected" else "Not selected",
                        tint = if (stopAtSongEnd) accentColor else scheme.onSurfaceVariant,
                    )
                }
            }

            // CANCEL and START pill buttons above the navigation bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Dimens.Space12),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = AppShapes.Pill,
                    border = BorderStroke(Dimens.BorderHairline, scheme.outline),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = scheme.onSurface),
                ) {
                    Text("CANCEL", style = MaterialTheme.typography.labelLarge)
                }
                Button(
                    onClick = {
                        if (stopAtSongEnd) {
                            onStartSongEnd()
                        } else if (selectedTotalSec > 0L) {
                            onStartDuration(selectedTotalSec * 1000L)
                        }
                    },
                    enabled = canStart,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = AppShapes.Pill,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accentColor,
                        contentColor = onAccentColor,
                        disabledContainerColor = scheme.surfaceContainerHighest,
                        disabledContentColor = scheme.onSurfaceVariant.copy(alpha = 0.45f),
                    ),
                ) {
                    Text("START", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun WheelNumberPicker(
    value: Int,
    count: Int,
    label: String,
    syncToken: Int,
    accentColor: Color,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val itemHeight = 44.dp
    val totalLoops = 1000
    val virtualCount = count * totalLoops
    val midStart = count * (totalLoops / 2)
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val scheme = MaterialTheme.colorScheme
    val latestOnChange by rememberUpdatedState(onValueChange)
    val latestValue by rememberUpdatedState(value)

    val listState = rememberLazyListState(initialFirstVisibleItemIndex = midStart + value.coerceIn(0, count - 1))
    val snapLayoutInfoProvider = remember(listState) {
        SnapLayoutInfoProvider(listState, SnapPosition.Center)
    }
    val flingBehavior = rememberSnapFlingBehavior(snapLayoutInfoProvider)

    var lastCenteredVirtualIdx by remember { mutableIntStateOf(midStart + value.coerceIn(0, count - 1)) }
    var ignoreNextProgrammaticScroll by remember { mutableStateOf(false) }

    LaunchedEffect(syncToken) {
        if (syncToken > 0) {
            val targetMod = latestValue.coerceIn(0, count - 1)
            val baseBlock = (lastCenteredVirtualIdx / count) * count
            val candidates = listOf(baseBlock - count + targetMod, baseBlock + targetMod, baseBlock + count + targetMod)
            val nearest = candidates.minByOrNull { abs(it - lastCenteredVirtualIdx) } ?: (midStart + targetMod)
            ignoreNextProgrammaticScroll = true
            listState.animateScrollToItem(nearest.coerceIn(0, virtualCount - 1))
            lastCenteredVirtualIdx = nearest
            ignoreNextProgrammaticScroll = false
        }
    }

    LaunchedEffect(listState) {
        snapshotFlow {
            val info = listState.layoutInfo
            val center = (info.viewportStartOffset + info.viewportEndOffset) / 2
            info.visibleItemsInfo.minByOrNull { abs((it.offset + it.size / 2) - center) }?.index
        }
            .distinctUntilChanged()
            .collect { centeredIdx ->
                if (centeredIdx != null) {
                    lastCenteredVirtualIdx = centeredIdx
                    val modVal = ((centeredIdx % count) + count) % count
                    if (!ignoreNextProgrammaticScroll && modVal != latestValue) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        latestOnChange(modVal)
                    }
                }
            }
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = scheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Dimens.Space4))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(itemHeight * 3),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.Space6)
                    .height(itemHeight)
                    .clip(RoundedCornerShape(12.dp))
                    .background(scheme.surfaceContainer)
                    .border(Dimens.BorderHairline, accentColor.copy(alpha = 0.50f), RoundedCornerShape(12.dp)),
            )
            LazyColumn(
                state = listState,
                flingBehavior = flingBehavior,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = itemHeight),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                items(virtualCount) { index ->
                    val num = index % count
                    val isSelected = num == value && abs(index - lastCenteredVirtualIdx) <= 1
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(itemHeight)
                            .clickable {
                                scope.launch { listState.animateScrollToItem(index) }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "%02d".format(num),
                            style = if (isSelected) {
                                MaterialTheme.typography.headlineSmall.copy(
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum",
                                )
                            } else {
                                MaterialTheme.typography.titleMedium.copy(
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Medium,
                                    fontFeatureSettings = "tnum",
                                )
                            },
                            color = if (isSelected) scheme.onSurface else scheme.onSurfaceVariant.copy(alpha = 0.36f),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SpeedDialog(current: Float, onSet: (Float) -> Unit, onDismiss: () -> Unit) {
    var v by remember { mutableFloatStateOf(current) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val chipColors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = MaterialTheme.colorScheme.primary,
        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
    )
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = AppShapes.BottomSheet,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = Dimens.ScreenHorizontal, end = Dimens.Space8, bottom = Dimens.Space12),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Default.Speed, null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(Dimens.Space10))
                Column(Modifier.weight(1f)) {
                    Text("Playback speed", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "${"%.2f".format(v)}×",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                TextButton(onClick = onDismiss) { Text("Done") }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.ScreenHorizontal, vertical = Dimens.Space16),
                verticalArrangement = Arrangement.spacedBy(Dimens.Space12),
            ) {
                AppSlider(
                    value = v,
                    onValueChange = { v = (Math.round(it * 20f) / 20f); onSet(v) },
                    valueRange = 0.5f..2f,
                    steps = 29,
                    label = "Playback speed",
                    formatValue = { "${"%.2f".format(it)}×" },
                )
                FlowRow(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Dimens.Space6, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(Dimens.Space4),
                ) {
                    listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f).forEach { s ->
                        val selected = abs(v - s) < 0.01f
                        FilterChip(
                            selected = selected,
                            onClick = { v = s; onSet(s) },
                            label = { Text("${s}×", style = MaterialTheme.typography.labelMedium) },
                            shape = AppShapes.Pill,
                            colors = chipColors,
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = MaterialTheme.colorScheme.outlineVariant,
                            ),
                        )
                    }
                }
            }
        }
    }
}
