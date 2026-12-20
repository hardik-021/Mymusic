package com.example.mymusic.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FolderOff
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.sp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import com.example.mymusic.PlayerUi
import com.example.mymusic.PlayerViewModel
import com.example.mymusic.Song
import kotlinx.coroutines.delay

data class NavDestination(
    val screen: Screen,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector = icon,
)

val BottomNavDestinations = listOf(
    NavDestination(Screen.Home, "Home", Icons.Outlined.Home, Icons.Filled.Home),
    NavDestination(
        screen = Screen.Library,
        label = "Library",
        icon = Icons.Outlined.LibraryMusic,
        selectedIcon = Icons.Filled.LibraryMusic,
    ),
    NavDestination(Screen.Search, "Search", Icons.Default.Search),
    NavDestination(Screen.Transfer, "Transfer", Icons.Default.QrCode2),
    NavDestination(Screen.Settings, "Settings", Icons.Outlined.Settings, Icons.Filled.Settings),
)

@Composable
fun FloatingBottomNav(
    current: Screen,
    onSelect: (Screen) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.Card,
        color = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(Dimens.BorderHairline, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = Dimens.BottomNavElevation,
        tonalElevation = Dimens.ElevationNone,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(Dimens.BottomNavHeight)
                .padding(horizontal = Dimens.BottomNavInnerPadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BottomNavDestinations.forEach { dest ->
                val isSelected = current == dest.screen
                val indicatorWidth by animateDpAsState(
                    targetValue = if (isSelected) Dimens.BottomNavIndicatorWidth else Dimens.BottomNavIndicatorHeight,
                    animationSpec = tween(durationMillis = 200),
                    label = "navPillWidth",
                )
                val indicatorColor by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                    animationSpec = tween(durationMillis = 200),
                    label = "navPillColor",
                )
                val iconTint by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = tween(durationMillis = 200),
                    label = "navIconColor",
                )
                val labelColor by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = tween(durationMillis = 200),
                    label = "navLabelColor",
                )
                val interactionSource = remember { MutableInteractionSource() }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(AppShapes.Pill)
                        .semantics {
                            role = Role.Tab
                            selected = isSelected
                        }
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = { onSelect(dest.screen) },
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .width(indicatorWidth)
                            .height(Dimens.BottomNavIndicatorHeight)
                            .clip(AppShapes.Pill)
                            .background(indicatorColor),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (isSelected) dest.selectedIcon else dest.icon,
                            contentDescription = dest.label,
                            tint = iconTint,
                            modifier = Modifier.size(Dimens.BottomNavIconSize),
                        )
                    }
                    Spacer(Modifier.height(Dimens.Space2))
                    val labelFontSize = if (LocalDensity.current.fontScale > 1.15f) 10.sp else MaterialTheme.typography.labelSmall.fontSize
                    Text(
                        text = dest.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = labelFontSize),
                        color = labelColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
fun TopBar(
    title: String,
    onBack: (() -> Unit)?,
    largeTitle: Boolean = false,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Row(
        Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .height(Dimens.TopBarHeight)
            .padding(horizontal = Dimens.TopBarHorizontal),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
        } else {
            Spacer(Modifier.width(Dimens.Space12))
        }
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = if (largeTitle) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.titleLarge,
        )
        actions()
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    horizontalPadding: Dp = Dimens.ScreenHorizontal,
) {
    val endPad = if (actionLabel != null && onAction != null) Dimens.Space8 else horizontalPadding
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = horizontalPadding, end = endPad, top = Dimens.Space8, bottom = Dimens.Space4),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(actionLabel, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
fun SectionTitle(text: String) {
    SectionHeader(title = text)
}

@Composable
private fun Modifier.pressScale(interactionSource: MutableInteractionSource): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) Dimens.PressScaleDown else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "press_scale",
    )
    return this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

@Composable
fun PillButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: String? = null,
    icon: ImageVector? = null,
    iconDescription: String? = null,
    outlined: Boolean = false,
    enabled: Boolean = true,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val buttonModifier = modifier.pressScale(interactionSource)
    val buttonPadding = PaddingValues(horizontal = Dimens.Space14, vertical = Dimens.Space10)
    val content: @Composable RowScope.() -> Unit = {
        if (icon != null) {
            Icon(icon, contentDescription = iconDescription, modifier = Modifier.size(Dimens.SmallIconSize))
            if (text != null) Spacer(Modifier.width(Dimens.Space6))
        }
        if (text != null) {
            Text(text, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
    if (outlined) {
        OutlinedButton(
            onClick = onClick,
            modifier = buttonModifier,
            enabled = enabled,
            interactionSource = interactionSource,
            contentPadding = buttonPadding,
            shape = AppShapes.Pill,
            border = BorderStroke(Dimens.BorderHairline, MaterialTheme.colorScheme.outline),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
            content = content,
        )
    } else {
        Button(
            onClick = onClick,
            modifier = buttonModifier,
            enabled = enabled,
            interactionSource = interactionSource,
            contentPadding = buttonPadding,
            shape = AppShapes.Pill,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
            content = content,
        )
    }
}

@Composable
fun CircularPlayButton(
    playing: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = Dimens.PlayButtonSize,
    iconSize: Dp = Dimens.PlayButtonIcon,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        modifier = modifier.pressScale(interactionSource).size(size),
        interactionSource = interactionSource,
        shape = AppShapes.Pill,
        color = containerColor,
        contentColor = contentColor,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = if (playing) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = "Play/pause",
                modifier = Modifier.size(iconSize),
            )
        }
    }
}

@Composable
fun FloatingPill(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    borderColor: Color? = MaterialTheme.colorScheme.outlineVariant,
    tonalElevation: Dp = Dimens.ElevationLow,
    contentPadding: PaddingValues = PaddingValues(horizontal = Dimens.Space16, vertical = Dimens.Space8),
    content: @Composable RowScope.() -> Unit,
) {
    val border = borderColor?.let { BorderStroke(Dimens.BorderHairline, it) }
    val inner: @Composable () -> Unit = {
        Row(
            modifier = Modifier.padding(contentPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            content = content,
        )
    }
    if (onClick != null) {
        val interactionSource = remember { MutableInteractionSource() }
        Surface(
            onClick = onClick,
            modifier = modifier.pressScale(interactionSource),
            interactionSource = interactionSource,
            shape = AppShapes.Pill,
            color = containerColor,
            contentColor = contentColor,
            border = border,
            tonalElevation = tonalElevation,
            content = inner,
        )
    } else {
        Surface(
            modifier = modifier,
            shape = AppShapes.Pill,
            color = containerColor,
            contentColor = contentColor,
            border = border,
            tonalElevation = tonalElevation,
            content = inner,
        )
    }
}

@Composable
fun EmptyState(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(Dimens.EmptyPadding),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(Dimens.HeroIconSize),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(Dimens.Space12))
        }
        Text(
            text = text,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(Dimens.Space16))
            PillButton(onClick = onAction, text = actionLabel, outlined = true)
        }
    }
}

@Composable
fun NoPermissionState(
    onRequestPermission: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(Dimens.EmptyPadding),
        verticalArrangement = Arrangement.Center,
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
                imageVector = Icons.Default.FolderOff,
                contentDescription = null,
                modifier = Modifier.size(Dimens.NoPermissionIconSize),
                tint = MaterialTheme.colorScheme.primary,
            )
        }
        Spacer(Modifier.height(Dimens.Space20))
        Text(
            text = "Audio permission required",
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleLarge,
        )
        Spacer(Modifier.height(Dimens.Space8))
        Text(
            text = "MyMusic needs access to your audio files to scan and play songs stored on your device.",
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Dimens.Space24))
        PillButton(
            onClick = onRequestPermission,
            text = "Allow",
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(Dimens.Space10))
        PillButton(
            onClick = onOpenSettings,
            text = "Open app settings",
            outlined = true,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
fun LoadingState(
    modifier: Modifier = Modifier,
    message: String? = null,
    scrim: Boolean = false,
    compact: Boolean = false,
) {
    if (compact) {
        Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(
                modifier = Modifier.size(Dimens.SmallIconSize),
                strokeWidth = Dimens.ProgressStroke,
            )
            if (message != null) {
                Spacer(Modifier.width(Dimens.Space8))
                Text(message, style = MaterialTheme.typography.bodyMedium)
            }
        }
    } else {
        val bgColor = if (scrim) AppColors.Scrim.copy(alpha = Dimens.AlphaBusyDim) else Color.Transparent
        val fgColor = if (scrim) AppColors.OnOverlay else MaterialTheme.colorScheme.onSurface
        Surface(modifier = modifier.fillMaxSize(), color = bgColor, contentColor = fgColor) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                if (message != null) {
                    Spacer(Modifier.height(Dimens.Space12))
                    Text(message, style = MaterialTheme.typography.bodyMedium, color = fgColor)
                }
            }
        }
    }
}

@Composable
fun PlayingIndicator(
    active: Boolean,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
) {
    val heights: List<Float> = if (active) {
        val inf = rememberInfiniteTransition(label = "playingBars")
        val b1 by inf.animateFloat(
            initialValue = 0.28f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(tween(380), RepeatMode.Reverse),
            label = "b1",
        )
        val b2 by inf.animateFloat(
            initialValue = 0.95f,
            targetValue = 0.25f,
            animationSpec = infiniteRepeatable(tween(480), RepeatMode.Reverse),
            label = "b2",
        )
        val b3 by inf.animateFloat(
            initialValue = 0.40f,
            targetValue = 0.95f,
            animationSpec = infiniteRepeatable(tween(420), RepeatMode.Reverse),
            label = "b3",
        )
        listOf(b1, b2, b3)
    } else {
        listOf(0.38f, 0.72f, 0.48f)
    }

    Row(
        modifier = modifier.height(Dimens.EqualizerBarMaxHeight),
        horizontalArrangement = Arrangement.spacedBy(Dimens.EqualizerBarGap),
        verticalAlignment = Alignment.Bottom,
    ) {
        heights.forEach { frac ->
            Box(
                modifier = Modifier
                    .width(Dimens.EqualizerBarWidth)
                    .fillMaxHeight(frac)
                    .clip(AppShapes.Pill)
                    .background(color),
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SongRow(
    song: Song,
    playing: Boolean,
    artVersion: Int,
    favorite: Boolean = false,
    onClick: () -> Unit,
    onMore: () -> Unit,
    isAudioPlaying: Boolean = playing,
    subtitle: String = song.artist,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onMore)
            .padding(
                start = Dimens.RowHorizontal,
                top = Dimens.RowVertical,
                bottom = Dimens.RowVertical,
                end = Dimens.RowEndPadding,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AlbumArt(song, artVersion, 128, Modifier.size(Dimens.SongRowArt), corner = Dimens.CornerSmall)
        Spacer(Modifier.width(Dimens.Space12))
        Column(Modifier.weight(1f)) {
            Text(
                text = song.title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodyLarge,
                color = if (playing) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.width(Dimens.Space8))
        if (playing) {
            PlayingIndicator(active = isAudioPlaying)
            Spacer(Modifier.width(Dimens.Space8))
        }
        if (trailing != null) {
            trailing()
        } else {
            Text(
                text = fmtTime(song.durationMs),
                style = MaterialTheme.typography.labelSmall,
                color = if (playing) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (favorite) {
                Spacer(Modifier.width(Dimens.Space6))
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = null,
                    modifier = Modifier.size(Dimens.FavoriteIconSize),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
            IconButton(onClick = onMore) { Icon(Icons.Default.MoreVert, "More") }
        }
    }
}

/** A song list. [header] is shown above the first row. Set keyed=false when a song can appear twice (queue). */
@Composable
fun SongList(
    songs: List<Song>,
    current: Song?,
    artVersion: Int,
    favorites: Set<Long>,
    keyed: Boolean = true,
    isPlaying: Boolean = false,
    state: LazyListState = rememberLazyListState(),
    header: (@Composable () -> Unit)? = null,
    emptyContent: (@Composable () -> Unit)? = null,
    onPlay: (Int) -> Unit,
    onMore: (Song) -> Unit,
) {
    val keyFn: ((Int, Song) -> Any)? = if (keyed) ({ _, s -> s.id }) else null
    LazyColumn(
        state = state,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = Dimens.ListBottomPadding),
    ) {
        if (header != null) item(key = "list_header", contentType = "header") { header() }
        if (songs.isEmpty() && emptyContent != null) {
            item(key = "list_empty", contentType = "empty") { emptyContent() }
        } else {
            itemsIndexed(
                items = songs,
                key = keyFn,
                contentType = { _, _ -> "song" },
            ) { i, s ->
                val isCurrent = s.id == current?.id
                SongRow(
                    song = s,
                    playing = isCurrent,
                    isAudioPlaying = isCurrent && isPlaying,
                    artVersion = artVersion,
                    favorite = s.id in favorites,
                    onClick = { onPlay(i) },
                    onMore = { onMore(s) },
                )
            }
        }
    }
}

@Composable
fun MiniPlayer(
    song: Song,
    ui: PlayerUi,
    artVersion: Int,
    vm: PlayerViewModel,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var posMs by remember(song.id) { mutableLongStateOf(vm.positionMs()) }
    LaunchedEffect(song.id, ui.isPlaying) {
        posMs = vm.positionMs()
        while (ui.isPlaying) {
            delay(400L)
            posMs = vm.positionMs()
        }
    }
    val progress = if (ui.durationMs > 0L) (posMs.toFloat() / ui.durationMs.toFloat()).coerceIn(0f, 1f) else 0f

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.SmallCard,
        color = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(Dimens.BorderHairline, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = Dimens.MiniPlayerElevation,
        tonalElevation = Dimens.ElevationNone,
    ) {
        Column(Modifier.clickable(onClick = onOpen)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.MiniPlayerHorizontal, vertical = Dimens.MiniPlayerVertical),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AlbumArt(song, artVersion, 128, Modifier.size(Dimens.MiniPlayerArt), corner = Dimens.CornerSmall)
                Spacer(Modifier.width(Dimens.Space12))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = song.title,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        text = song.artist,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = vm::togglePlay) {
                    Icon(if (ui.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, "Play/pause")
                }
                IconButton(onClick = vm::next) { Icon(Icons.Default.SkipNext, "Next") }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dimens.MiniPlayerProgressHeight)
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = Dimens.AlphaSubtleTint)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(progress)
                        .background(MaterialTheme.colorScheme.primary),
                )
            }
        }
    }
}

@Composable
fun SheetActionRow(
    icon: ImageVector,
    label: String,
    enabled: Boolean = true,
    destructive: Boolean = false,
    accented: Boolean = false,
    onClick: () -> Unit,
) {
    val tint = when {
        destructive -> MaterialTheme.colorScheme.error
        accented -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val textColor = when {
        destructive -> MaterialTheme.colorScheme.error
        accented -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurface
    }
    val alpha = if (enabled) 1f else Dimens.AlphaSecondary
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = Dimens.ScreenHorizontal, vertical = Dimens.Space12),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = tint.copy(alpha = alpha))
        Spacer(Modifier.width(Dimens.Space16))
        Text(label, style = MaterialTheme.typography.bodyLarge, color = textColor.copy(alpha = alpha))
    }
}

@Composable
fun PromptDialog(
    title: String,
    initial: String,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var text by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = AppShapes.Card,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                singleLine = true,
                shape = AppShapes.SmallCard,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(text); onDismiss() }, enabled = text.isNotBlank()) {
                Text(confirmLabel)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

fun fmtTime(ms: Long): String {
    val s = ms / 1000
    return "%d:%02d".format(s / 60, s % 60)
}

fun fmtTotal(songs: List<Song>): String {
    val min = songs.sumOf { it.durationMs } / 60_000
    return if (min >= 60) "${min / 60} h ${min % 60} min" else "$min min"
}
