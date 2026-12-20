package com.example.mymusic.ui

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lyrics
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.TimerOff
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.media3.common.Player
import androidx.palette.graphics.Palette as AndroidPalette
import com.example.mymusic.EqEngine
import com.example.mymusic.LyricsStore
import com.example.mymusic.PlayerUi
import com.example.mymusic.PlayerViewModel
import com.example.mymusic.Settings
import com.example.mymusic.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.roundToInt

private const val EQ_PREFS = "eq"
private const val KEY_UI_PRESET = "ui_preset_name"

private fun readUiEqPreset(ctx: Context): String {
    val saved = ctx.getSharedPreferences(EQ_PREFS, Context.MODE_PRIVATE).getString(KEY_UI_PRESET, null)
    if (!saved.isNullOrBlank()) return saved
    val presets = EqEngine.presets()
    return presets.firstOrNull() ?: if (EqEngine.available) "Custom" else "Default"
}

private fun saveUiEqPreset(ctx: Context, label: String) {
    ctx.getSharedPreferences(EQ_PREFS, Context.MODE_PRIVATE).edit().putString(KEY_UI_PRESET, label).apply()
}

@Composable
private fun rememberArtTintColor(song: Song?, artVersion: Int): Color? {
    val bmp by rememberArt(song, artVersion, 128)
    var tint by remember(song?.id, artVersion) { mutableStateOf<Color?>(null) }
    LaunchedEffect(song?.id, artVersion, bmp) {
        val b = bmp
        tint = if (b == null) {
            null
        } else {
            withContext(Dispatchers.Default) {
                var copied: Bitmap? = null
                try {
                    val safe = if (b.config == Bitmap.Config.HARDWARE) {
                        b.copy(Bitmap.Config.ARGB_8888, false).also { copied = it }
                    } else {
                        b
                    }
                    if (safe == null) {
                        null
                    } else {
                        val p = AndroidPalette.from(safe).generate()
                        val swatch = p.vibrantSwatch ?: p.darkVibrantSwatch ?: p.mutedSwatch ?: p.dominantSwatch
                        swatch?.rgb?.let { Color(it) }
                    }
                } finally {
                    copied?.recycle()
                }
            }
        }
    }
    return tint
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
    onClose: () -> Unit,
) {
    val ctx = LocalContext.current
    val sleep by vm.sleepRemaining.collectAsState()
    val favs by vm.favorites.collectAsState()
    var pos by remember { mutableLongStateOf(0L) }
    var dragging by remember { mutableStateOf(false) }
    var drag by remember { mutableFloatStateOf(0f) }
    var showLyrics by rememberSaveable { mutableStateOf(false) }
    var showEq by rememberSaveable { mutableStateOf(false) }
    var showSleep by rememberSaveable { mutableStateOf(false) }
    var showSpeed by rememberSaveable { mutableStateOf(false) }
    var showOverflow by remember { mutableStateOf(false) }
    var eqEnabled by remember { mutableStateOf(EqEngine.enabled) }
    var eqPreset by remember { mutableStateOf(readUiEqPreset(ctx)) }

    val scope = rememberCoroutineScope()
    val offsetY = remember { Animatable(0f) }
    val density = LocalDensity.current
    val dismissThresholdPx = with(density) { Dimens.SwipeDismissThreshold.toPx() }
    val artSwipeThresholdPx = with(density) { Dimens.ArtSwipeThreshold.toPx() }

    LaunchedEffect(song.id) {
        while (true) {
            if (!dragging) pos = vm.positionMs()
            delay(400)
        }
    }

    LaunchedEffect(showEq, song.id, ui.isPlaying) {
        eqEnabled = EqEngine.enabled
        eqPreset = readUiEqPreset(ctx)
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

    val darkTheme = isDarkPalette(settings)
    val bgImage by rememberCustomBg(settings.bgVersion)
    val hasCustomBg = settings.playerBg == "image" && bgImage != null
    val artTint = rememberArtTintColor(song, artVersion)
    val baseBg = MaterialTheme.colorScheme.background
    val tintFraction = if (darkTheme) Dimens.PaletteTintDarkFraction else Dimens.PaletteTintLightFraction
    val tintedTarget = if (artTint != null) lerp(baseBg, artTint, tintFraction) else baseBg
    val surfaceBg by animateColorAsState(
        targetValue = if (hasCustomBg) AppColors.DarkBackground else tintedTarget,
        animationSpec = tween(durationMillis = 400),
        label = "nowPlayingBg",
    )

    val accent = MaterialTheme.colorScheme.primary
    val baseContent = if (hasCustomBg) AppColors.OnOverlay else MaterialTheme.colorScheme.onSurface
    val secondaryContent = if (hasCustomBg) AppColors.DarkTextSecondary else MaterialTheme.colorScheme.onSurfaceVariant

    val cfg = LocalConfiguration.current
    val isLandscape = cfg.screenWidthDp > cfg.screenHeightDp
    val isCompactHeight = cfg.screenHeightDp < 680 || isLandscape

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .offset { IntOffset(0, offsetY.value.roundToInt()) },
        color = surfaceBg,
    ) {
        var lastVerticalDy by remember { mutableFloatStateOf(0f) }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(dismissNestedScroll)
                .pointerInput(dismissThresholdPx) {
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
            if (hasCustomBg) {
                bgImage?.let {
                    Image(it.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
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
                        showOverflow = showOverflow,
                        speed = ui.speed,
                        onClose = onClose,
                        onToggleOverflow = { showOverflow = it },
                        onSpeed = { showOverflow = false; showSpeed = true },
                        onSetCover = { showOverflow = false; dialogs.startCover(song) },
                        onMore = { showOverflow = false; dialogs.more(song) },
                    )

                    val dur = maxOf(ui.durationMs, 1L)
                    val shownPos = if (dragging) drag.toLong() else pos.coerceAtMost(ui.durationMs.coerceAtLeast(0L))
                    val remainingMs = (ui.durationMs - shownPos).coerceAtLeast(0L)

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
                                playerStyle = settings.playerStyle,
                                showLyrics = showLyrics,
                                posMs = pos,
                                accent = accent,
                                swipeThresholdPx = artSwipeThresholdPx,
                                onNext = vm::next,
                                onPrev = vm::prev,
                                modifier = Modifier
                                    .weight(0.44f)
                                    .fillMaxHeight()
                                    .padding(vertical = Dimens.Space4),
                            )

                            Column(
                                modifier = Modifier
                                    .weight(0.56f)
                                    .fillMaxHeight()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(Dimens.Space6, Alignment.CenterVertically),
                            ) {
                                NowPlayingTrackHeader(
                                    song = song,
                                    isFavorite = song.id in favs,
                                    accent = accent,
                                    baseContent = baseContent,
                                    secondaryContent = secondaryContent,
                                    onToggleFavorite = { vm.toggleFavorite(song.id) },
                                    onAddToPlaylist = { dialogs.addTo = listOf(song) },
                                )
                                NowPlayingSeekBar(
                                    value = if (dragging) drag else pos.coerceAtMost(dur).toFloat(),
                                    durationFloat = dur.toFloat(),
                                    elapsedLabel = fmtTime(shownPos),
                                    remainingLabel = "-${fmtTime(remainingMs)}",
                                    dragging = dragging,
                                    accent = accent,
                                    secondaryContent = secondaryContent,
                                    onValueChange = { dragging = true; drag = it },
                                    onValueChangeFinished = {
                                        vm.seekTo(drag.toLong())
                                        pos = drag.toLong()
                                        dragging = false
                                    },
                                )
                                NowPlayingPrimaryControls(
                                    isPlaying = ui.isPlaying,
                                    compact = true,
                                    accent = accent,
                                    onPrev = vm::prev,
                                    onTogglePlay = vm::togglePlay,
                                    onNext = vm::next,
                                )
                                NowPlayingSecondaryRow(
                                    shuffle = ui.shuffle,
                                    repeat = ui.repeat,
                                    sleepRemaining = sleep,
                                    showLyrics = showLyrics,
                                    accent = accent,
                                    baseContent = baseContent,
                                    secondaryContent = secondaryContent,
                                    onToggleShuffle = vm::toggleShuffle,
                                    onCycleRepeat = vm::cycleRepeat,
                                    onSleep = { showSleep = true },
                                    onQueue = onQueue,
                                    onToggleLyrics = { showLyrics = !showLyrics },
                                )
                                EqualizerPill(
                                    presetName = eqPreset,
                                    enabled = eqEnabled,
                                    accent = accent,
                                    baseContent = baseContent,
                                    secondaryContent = secondaryContent,
                                    onOpen = { showEq = true },
                                    onToggle = { next ->
                                        eqEnabled = next
                                        EqEngine.enable(next)
                                    },
                                )
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(bottom = Dimens.Space10),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            NowPlayingMediaSlot(
                                song = song,
                                artVersion = artVersion,
                                isPlaying = ui.isPlaying,
                                playerStyle = settings.playerStyle,
                                showLyrics = showLyrics,
                                posMs = pos,
                                accent = accent,
                                swipeThresholdPx = artSwipeThresholdPx,
                                onNext = vm::next,
                                onPrev = vm::prev,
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
                                verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) Dimens.Space4 else Dimens.Space8),
                            ) {
                                NowPlayingTrackHeader(
                                    song = song,
                                    isFavorite = song.id in favs,
                                    accent = accent,
                                    baseContent = baseContent,
                                    secondaryContent = secondaryContent,
                                    onToggleFavorite = { vm.toggleFavorite(song.id) },
                                    onAddToPlaylist = { dialogs.addTo = listOf(song) },
                                )
                                NowPlayingSeekBar(
                                    value = if (dragging) drag else pos.coerceAtMost(dur).toFloat(),
                                    durationFloat = dur.toFloat(),
                                    elapsedLabel = fmtTime(shownPos),
                                    remainingLabel = "-${fmtTime(remainingMs)}",
                                    dragging = dragging,
                                    accent = accent,
                                    secondaryContent = secondaryContent,
                                    onValueChange = { dragging = true; drag = it },
                                    onValueChangeFinished = {
                                        vm.seekTo(drag.toLong())
                                        pos = drag.toLong()
                                        dragging = false
                                    },
                                )
                                NowPlayingPrimaryControls(
                                    isPlaying = ui.isPlaying,
                                    compact = isCompactHeight,
                                    accent = accent,
                                    onPrev = vm::prev,
                                    onTogglePlay = vm::togglePlay,
                                    onNext = vm::next,
                                )
                                NowPlayingSecondaryRow(
                                    shuffle = ui.shuffle,
                                    repeat = ui.repeat,
                                    sleepRemaining = sleep,
                                    showLyrics = showLyrics,
                                    accent = accent,
                                    baseContent = baseContent,
                                    secondaryContent = secondaryContent,
                                    onToggleShuffle = vm::toggleShuffle,
                                    onCycleRepeat = vm::cycleRepeat,
                                    onSleep = { showSleep = true },
                                    onQueue = onQueue,
                                    onToggleLyrics = { showLyrics = !showLyrics },
                                )
                                EqualizerPill(
                                    presetName = eqPreset,
                                    enabled = eqEnabled,
                                    accent = accent,
                                    baseContent = baseContent,
                                    secondaryContent = secondaryContent,
                                    onOpen = { showEq = true },
                                    onToggle = { next ->
                                        eqEnabled = next
                                        EqEngine.enable(next)
                                    },
                                )
                            }
                        }
                    }
                }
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
    if (showSpeed) SpeedDialog(ui.speed, vm::setSpeed) { showSpeed = false }
    if (showSleep) {
        SleepTimerSheet(
            sleepRemainingMs = sleep,
            onSelect = { mins -> vm.setSleepTimer(mins); showSleep = false },
            onDismiss = { showSleep = false },
        )
    }
}

@Composable
private fun NowPlayingTopBar(
    handleColor: Color,
    showOverflow: Boolean,
    speed: Float,
    onClose: () -> Unit,
    onToggleOverflow: (Boolean) -> Unit,
    onSpeed: () -> Unit,
    onSetCover: () -> Unit,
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
                .height(Dimens.NowPlayingTopBarHeight),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onClose) { Icon(Icons.Default.KeyboardArrowDown, "Close") }
            Text(
                text = "Now Playing",
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleSmall,
            )
            Box {
                IconButton(onClick = { onToggleOverflow(true) }) { Icon(Icons.Default.MoreVert, "More") }
                DropdownMenu(expanded = showOverflow, onDismissRequest = { onToggleOverflow(false) }) {
                    DropdownMenuItem(
                        text = { Text("Playback speed (${"%.2f".format(speed)}×)") },
                        onClick = onSpeed,
                    )
                    DropdownMenuItem(
                        text = { Text("Set cover (saved in the file)") },
                        onClick = onSetCover,
                    )
                    DropdownMenuItem(
                        text = { Text("More song options") },
                        onClick = onMore,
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
    playerStyle: String,
    showLyrics: Boolean,
    posMs: Long,
    accent: Color,
    swipeThresholdPx: Float,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val artOffsetX = remember { Animatable(0f) }
    var lastHorizontalDx by remember { mutableFloatStateOf(0f) }

    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        if (showLyrics) {
            LyricsPane(song, posMs, accent, Modifier.fillMaxSize())
        } else {
            val side = minOf(maxWidth, maxHeight)
            Box(
                modifier = Modifier
                    .size(side)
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
                    },
                contentAlignment = Alignment.Center,
            ) {
                AnimatedContent(
                    targetState = song.id to playerStyle,
                    transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(160)) },
                    label = "artTransition",
                ) { (_, style) ->
                    if (style == "vinyl") {
                        VinylPlayer(song, artVersion, isPlaying, Modifier.fillMaxSize())
                    } else {
                        AlbumArt(
                            song = song,
                            version = artVersion,
                            px = 900,
                            modifier = Modifier.fillMaxSize(),
                            corner = Dimens.CornerLarge,
                            placeholderIconSize = Dimens.ArtPlaceholderLargeIcon,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NowPlayingTrackHeader(
    song: Song,
    isFavorite: Boolean,
    accent: Color,
    baseContent: Color,
    secondaryContent: Color,
    onToggleFavorite: () -> Unit,
    onAddToPlaylist: () -> Unit,
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).padding(end = Dimens.Space8)) {
            Text(
                text = song.title,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                modifier = Modifier.basicMarquee(iterations = Int.MAX_VALUE),
            )
            Text(
                text = song.artist,
                style = MaterialTheme.typography.bodyMedium,
                color = secondaryContent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        IconButton(onClick = onToggleFavorite) {
            if (isFavorite) Icon(Icons.Default.Favorite, "Unfavorite", tint = accent)
            else Icon(Icons.Default.FavoriteBorder, "Favorite", tint = baseContent)
        }
        IconButton(onClick = onAddToPlaylist) {
            Icon(Icons.AutoMirrored.Filled.PlaylistAdd, "Add to playlist", tint = baseContent)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NowPlayingSeekBar(
    value: Float,
    durationFloat: Float,
    elapsedLabel: String,
    remainingLabel: String,
    dragging: Boolean,
    accent: Color,
    secondaryContent: Color,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
) {
    Column(Modifier.fillMaxWidth()) {
        Slider(
            value = value.coerceIn(0f, durationFloat),
            onValueChange = onValueChange,
            onValueChangeFinished = onValueChangeFinished,
            valueRange = 0f..durationFloat,
            modifier = Modifier.fillMaxWidth(),
            thumb = {
                val thumbSize = if (dragging) Dimens.SeekThumbDraggingSize else Dimens.SeekThumbSize
                Box(Modifier.size(Dimens.MediumIconSize), contentAlignment = Alignment.Center) {
                    Box(
                        Modifier
                            .size(thumbSize)
                            .clip(AppShapes.Pill)
                            .background(accent),
                    )
                }
            },
            track = { sliderState ->
                val fraction = (sliderState.value / durationFloat).coerceIn(0f, 1f)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(Dimens.SeekTrackHeight)
                        .clip(AppShapes.Pill)
                        .background(secondaryContent.copy(alpha = 0.25f)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(fraction)
                            .background(accent),
                    )
                }
            },
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(elapsedLabel, style = MaterialTheme.typography.labelSmall, color = secondaryContent)
            Text(remainingLabel, style = MaterialTheme.typography.labelSmall, color = secondaryContent)
        }
    }
}

@Composable
private fun NowPlayingPrimaryControls(
    isPlaying: Boolean,
    compact: Boolean,
    accent: Color,
    onPrev: () -> Unit,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Dimens.Space24, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onPrev) {
            Icon(Icons.Default.SkipPrevious, "Previous", Modifier.size(Dimens.SkipButtonIcon))
        }
        Box(
            modifier = Modifier
                .clip(AppShapes.Pill)
                .background(accent.copy(alpha = Dimens.PlayRingFillAlpha))
                .border(Dimens.BorderHairline, accent.copy(alpha = Dimens.PlayRingBorderAlpha), AppShapes.Pill)
                .padding(if (compact) Dimens.PlayRingCompactPadding else Dimens.PlayRingPadding),
            contentAlignment = Alignment.Center,
        ) {
            CircularPlayButton(
                playing = isPlaying,
                onClick = onTogglePlay,
                size = if (compact) Dimens.PlayButtonCompactSize else Dimens.PlayButtonSize,
                iconSize = if (compact) Dimens.PlayButtonCompactIcon else Dimens.PlayButtonIcon,
                containerColor = accent,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            )
        }
        IconButton(onClick = onNext) {
            Icon(Icons.Default.SkipNext, "Next", Modifier.size(Dimens.SkipButtonIcon))
        }
    }
}

@Composable
private fun NowPlayingSecondaryRow(
    shuffle: Boolean,
    repeat: Int,
    sleepRemaining: Long?,
    showLyrics: Boolean,
    accent: Color,
    baseContent: Color,
    secondaryContent: Color,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onSleep: () -> Unit,
    onQueue: () -> Unit,
    onToggleLyrics: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onToggleShuffle) {
            Icon(
                imageVector = Icons.Default.Shuffle,
                contentDescription = "Shuffle",
                tint = if (shuffle) accent else secondaryContent,
            )
        }
        IconButton(onClick = onCycleRepeat) {
            Icon(
                imageVector = if (repeat == Player.REPEAT_MODE_ONE) Icons.Default.RepeatOne else Icons.Default.Repeat,
                contentDescription = "Repeat",
                tint = if (repeat == Player.REPEAT_MODE_OFF) secondaryContent else accent,
            )
        }
        if (sleepRemaining == null) {
            IconButton(onClick = onSleep) {
                Icon(Icons.Default.Bedtime, "Sleep timer", tint = secondaryContent)
            }
        } else {
            TextButton(
                onClick = onSleep,
                colors = ButtonDefaults.textButtonColors(contentColor = accent),
                contentPadding = PaddingValues(horizontal = Dimens.Space8),
            ) {
                Icon(Icons.Default.Bedtime, "Sleep timer", modifier = Modifier.size(Dimens.SmallIconSize))
                Spacer(Modifier.width(Dimens.Space4))
                Text(fmtTime(sleepRemaining), style = MaterialTheme.typography.labelMedium)
            }
        }
        IconButton(onClick = onQueue) {
            Icon(Icons.AutoMirrored.Filled.QueueMusic, "Queue", tint = secondaryContent)
        }
        IconButton(onClick = onToggleLyrics) {
            Icon(
                imageVector = Icons.Default.Lyrics,
                contentDescription = "Lyrics",
                tint = if (showLyrics) accent else secondaryContent,
            )
        }
    }
}

@Composable
private fun EqualizerPill(
    presetName: String,
    enabled: Boolean,
    accent: Color,
    baseContent: Color,
    secondaryContent: Color,
    onOpen: () -> Unit,
    onToggle: (Boolean) -> Unit,
) {
    FloatingPill(
        modifier = Modifier.fillMaxWidth(),
        onClick = onOpen,
        contentPadding = PaddingValues(start = Dimens.Space16, end = Dimens.Space10, top = Dimens.Space2, bottom = Dimens.Space2),
    ) {
        Icon(
            imageVector = Icons.Default.Equalizer,
            contentDescription = "Equalizer",
            tint = if (enabled) accent else secondaryContent,
            modifier = Modifier.size(Dimens.MediumIconSize),
        )
        Spacer(Modifier.width(Dimens.Space10))
        Text(
            text = "Equalizer · $presetName",
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.labelLarge,
            color = baseContent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Switch(
            checked = enabled,
            onCheckedChange = onToggle,
        )
    }
}

// ------------------------------------------------------------------ vinyl style

@Composable
private fun VinylPlayer(song: Song, artVersion: Int, playing: Boolean, modifier: Modifier = Modifier) {
    var angle by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(playing) {
        if (playing) {
            var last = withFrameNanos { it }
            while (true) {
                val now = withFrameNanos { it }
                angle = (angle + (now - last) / 1_000_000_000f * 36f) % 360f // one turn per 10 s
                last = now
            }
        }
    }
    val needle by animateFloatAsState(
        if (playing) Dimens.VinylPlayAngleDeg else Dimens.VinylRestAngleDeg,
        label = "needle",
    )
    Box(modifier.aspectRatio(1f), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize(Dimens.VinylOuterScale)) {
            val r = size.minDimension / 2f
            drawCircle(AppColors.VinylDisc, radius = r)
            var ring = r * Dimens.VinylGrooveStartFactor
            while (ring < r * Dimens.VinylGrooveEndFactor) {
                drawCircle(
                    color = AppColors.VinylGroove,
                    radius = ring,
                    style = Stroke(width = Dimens.VinylGrooveStrokePx),
                )
                ring += r * Dimens.VinylGrooveStepFactor
            }
        }
        AlbumArt(
            song = song,
            version = artVersion,
            px = 600,
            modifier = Modifier.fillMaxSize(Dimens.VinylCenterArtScale).rotate(angle),
            corner = Dimens.CircleClipRadius,
            placeholderIconSize = Dimens.ArtPlaceholderLargeIcon,
        )
        Canvas(Modifier.fillMaxSize()) {
            val pivot = Offset(size.width * Dimens.VinylArmPivotX, size.height * Dimens.VinylArmPivotY)
            val tip = Offset(size.width * Dimens.VinylArmTipX, size.height * Dimens.VinylArmTipY)
            rotate(degrees = needle, pivot = pivot) {
                drawLine(AppColors.VinylArm, pivot, tip, strokeWidth = Dimens.VinylArmStrokePx, cap = StrokeCap.Round)
                drawCircle(AppColors.VinylPivot, radius = Dimens.VinylPivotRadiusPx, center = pivot)
                drawCircle(AppColors.VinylStylus, radius = Dimens.VinylStylusRadiusPx, center = tip)
            }
        }
    }
}

// ------------------------------------------------------------------ lyrics

@Composable
private fun LyricsPane(song: Song, posMs: Long, accent: Color, modifier: Modifier) {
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

    Surface(
        modifier = modifier,
        shape = AppShapes.Card,
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(Dimens.BorderHairline, MaterialTheme.colorScheme.outlineVariant),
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
                                .background(MaterialTheme.colorScheme.surfaceContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lyrics,
                                contentDescription = null,
                                modifier = Modifier.size(Dimens.HeroIconSize),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(Modifier.height(Dimens.Space14))
                        Text(
                            text = "No lyrics available",
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(Dimens.Space6))
                        Text(
                            text = "Import a .lrc or .txt file, or paste your own lyrics for this song.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                                    targetValue = if (isActive) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                                    else Color.Transparent,
                                    animationSpec = tween(durationMillis = 220),
                                    label = "lyricLineBg",
                                )
                                val textColor by animateColorAsState(
                                    targetValue = if (isActive) MaterialTheme.colorScheme.onSurface
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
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
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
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

// ------------------------------------------------------------------ equalizer & speed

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
                                Slider(
                                    value = levels[i],
                                    onValueChange = {
                                        levels[i] = it
                                        EqEngine.setBand(b.index, it.toInt())
                                        selectedPreset = "Custom"
                                        onStateChanged(enabled, "Custom")
                                    },
                                    valueRange = range.first.toFloat()..range.second.toFloat(),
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
                            Slider(value = bass, onValueChange = { bass = it; EqEngine.setBass(it.toInt()) }, valueRange = 0f..1000f)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Virtualizer", style = MaterialTheme.typography.labelMedium)
                                Text("${(virt / 10f).toInt()}%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                            Slider(value = virt, onValueChange = { virt = it; EqEngine.setVirtualizer(it.toInt()) }, valueRange = 0f..1000f)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SleepTimerSheet(
    sleepRemainingMs: Long?,
    onSelect: (Int?) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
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
                Icon(Icons.Default.Bedtime, null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(Dimens.Space10))
                Column(Modifier.weight(1f)) {
                    Text("Sleep timer", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = if (sleepRemainingMs != null) "Pauses playback in ${fmtTime(sleepRemainingMs)}" else "Stop playback automatically",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (sleepRemainingMs != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                TextButton(onClick = onDismiss) { Text("Close") }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = Dimens.Space8),
            ) {
                listOf<Pair<String, Int?>>("Off" to null, "15 minutes" to 15, "30 minutes" to 30, "45 minutes" to 45, "60 minutes" to 60)
                    .forEach { (label, mins) ->
                        val isOff = mins == null && sleepRemainingMs == null
                        SheetActionRow(
                            icon = when {
                                mins == null -> Icons.Default.TimerOff
                                else -> Icons.Default.Bedtime
                            },
                            label = label,
                            accented = isOff,
                            onClick = { onSelect(mins) },
                        )
                    }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SpeedDialog(current: Float, onSet: (Float) -> Unit, onDismiss: () -> Unit) {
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
                Slider(
                    value = v,
                    onValueChange = { v = (Math.round(it * 20f) / 20f); onSet(v) },
                    valueRange = 0.5f..2f,
                )
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Dimens.Space8, Alignment.CenterHorizontally),
                ) {
                    listOf(0.75f, 1f, 1.25f, 1.5f).forEach { s ->
                        val selected = kotlin.math.abs(v - s) < 0.01f
                        FilterChip(
                            selected = selected,
                            onClick = { v = s; onSet(s) },
                            label = { Text("${s}×", style = MaterialTheme.typography.labelLarge) },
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
