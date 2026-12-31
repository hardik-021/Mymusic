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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FolderOff
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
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
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt
import com.example.mymusic.PlayerUi
import com.example.mymusic.PlayerViewModel
import com.example.mymusic.Song
import com.example.mymusic.folderDisplayName
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

val LocalBottomContentPadding = compositionLocalOf { Dimens.ScreenBottomPadding }

fun Song.displayArtist(): String {
    val t = artist.trim()
    return if (t.isBlank() || t.equals("<unknown>", true) || t.equals("none", true) || t.equals("null", true)) {
        "Unknown artist"
    } else t
}

fun Song.displayAlbum(): String {
    val t = album.trim()
    return if (
        t.isBlank() ||
        t.equals("Unknown album", true) ||
        t.equals("<unknown>", true) ||
        t.equals("none", true) ||
        t.equals("null", true)
    ) {
        folderDisplayName(folder)
    } else t
}

fun Song.displaySubtitle(): String = "${displayArtist()} - ${displayAlbum()}"

fun fmtMonthDay(dateAddedSec: Long): String {
    if (dateAddedSec <= 0L) return ""
    return SimpleDateFormat("MM-dd", Locale.US).format(Date(dateAddedSec * 1000L))
}

@Composable
fun SkinThemeIcon(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(26.dp)
            .clip(AppShapes.Pill)
            .background(
                Brush.sweepGradient(
                    listOf(AppColors.SkinSwatchCyan, AppColors.SkinSwatchAmber, AppColors.SkinSwatchPink, AppColors.SkinSwatchCyan),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Default.Checkroom,
            contentDescription = "Themes & backgrounds",
            tint = AppColors.ScrubberPillContent,
            modifier = Modifier.size(16.dp),
        )
    }
}

@Composable
fun MainTopBar(
    showRecapPill: Boolean,
    needsAttention: Boolean,
    onMenu: () -> Unit,
    onRecap: () -> Unit,
    onThemes: () -> Unit,
    onSearch: () -> Unit,
    onSettings: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .height(Dimens.TopBarHeight)
            .padding(horizontal = Dimens.TopBarHorizontal),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LabeledIconButton(label = "Menu", onClick = onMenu) {
            Icon(Icons.Default.Menu, contentDescription = "Open menu")
        }
        if (showRecapPill) {
            Surface(
                onClick = onRecap,
                shape = AppShapes.Pill,
                color = Color.Transparent,
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            Brush.horizontalGradient(
                                listOf(AppColors.RecapGradientStart, AppColors.RecapGradientEnd),
                            ),
                        )
                        .padding(horizontal = Dimens.Space14, vertical = Dimens.Space8),
                ) {
                    Text(
                        text = "View Your Recap ✨",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = AppColors.OnOverlay,
                        maxLines = 1,
                    )
                }
            }
        }
        Spacer(Modifier.weight(1f))
        LabeledIconButton(label = "Skin theme", onClick = onThemes) {
            SkinThemeIcon()
        }
        LabeledIconButton(label = "Search", onClick = onSearch) {
            Icon(Icons.Default.Search, contentDescription = "Search")
        }
        LabeledIconButton(label = "Settings", onClick = onSettings) {
            Box {
                Icon(Icons.Outlined.Settings, contentDescription = "Settings")
                if (needsAttention) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(Dimens.BadgeDotSize)
                            .clip(AppShapes.Pill)
                            .background(AppColors.AlertBadgeRed),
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
            LabeledIconButton(label = "Back", onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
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
    onLongClick: (() -> Unit)? = null,
    isAudioPlaying: Boolean = playing,
    subtitle: String = song.displaySubtitle(),
    showQualityBadge: Boolean = true,
    showDateAdded: Boolean = true,
    selectionMode: Boolean = false,
    selected: Boolean = false,
    trailing: (@Composable () -> Unit)? = null,
) {
    val quality = if (showQualityBadge && trailing == null) rememberSongQuality(song) else null
    val dateStr = if (showDateAdded && trailing == null) remember(song.dateAdded) { fmtMonthDay(song.dateAdded) } else ""
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = Dimens.SongRowLargeHeight)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick ?: onMore,
            )
            .padding(
                start = Dimens.RowHorizontal,
                top = Dimens.RowVertical,
                bottom = Dimens.RowVertical,
                end = Dimens.RowEndPadding,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (selectionMode) {
            Checkbox(
                checked = selected,
                onCheckedChange = { onClick() },
            )
            Spacer(Modifier.width(Dimens.Space4))
        }
        Box(
            modifier = Modifier.size(Dimens.SongRowArtLarge),
            contentAlignment = Alignment.Center,
        ) {
            AlbumArt(
                song = song,
                version = artVersion,
                px = 160,
                modifier = Modifier.fillMaxSize(),
                corner = Dimens.SongRowArtCorner,
            )
            if (playing) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(androidx.compose.foundation.shape.RoundedCornerShape(Dimens.SongRowArtCorner))
                        .background(AppColors.Scrim.copy(alpha = 0.45f)),
                    contentAlignment = Alignment.Center,
                ) {
                    PlayingIndicator(active = isAudioPlaying)
                }
            }
        }
        Spacer(Modifier.width(Dimens.Space12))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Dimens.Space4)) {
            Text(
                text = song.title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.titleSmall.copy(fontSize = 17.sp, fontWeight = FontWeight.Medium),
                color = if (playing) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Dimens.Space6)) {
                Text(
                    text = subtitle,
                    modifier = Modifier.weight(1f, fill = false),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 14.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (quality != null) {
                    Surface(
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(Dimens.Space4),
                        color = Color.Transparent,
                        border = BorderStroke(Dimens.BorderHairline, MaterialTheme.colorScheme.outline),
                    ) {
                        Text(
                            text = quality,
                            modifier = Modifier.padding(horizontal = Dimens.Space4, vertical = 1.dp),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
        Spacer(Modifier.width(Dimens.Space8))
        if (trailing != null) {
            trailing()
        } else {
            if (dateStr.isNotEmpty()) {
                Text(
                    text = dateStr,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (favorite) {
                Spacer(Modifier.width(Dimens.Space4))
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = null,
                    modifier = Modifier.size(Dimens.FavoriteIconSize),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
            if (!selectionMode) {
                LabeledIconButton(label = "More", onClick = onMore) { Icon(Icons.Default.MoreVert, "More") }
            }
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
    selectionMode: Boolean = false,
    selectedIds: Set<Long> = emptySet(),
    onLongClick: ((Song) -> Unit)? = null,
    header: (@Composable () -> Unit)? = null,
    emptyContent: (@Composable () -> Unit)? = null,
    onPlay: (Int) -> Unit,
    onMore: (Song) -> Unit,
) {
    val keyFn: ((Int, Song) -> Any)? = if (keyed) ({ _, s -> s.id }) else null
    LazyColumn(
        state = state,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = LocalBottomContentPadding.current),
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
                    selectionMode = selectionMode,
                    selected = s.id in selectedIds,
                    onLongClick = onLongClick?.let { cb -> { cb(s) } },
                    onClick = { onPlay(i) },
                    onMore = { onMore(s) },
                )
            }
        }
    }
}

@Composable
fun FastScroller(
    listState: LazyListState,
    itemCount: Int,
    headerItems: Int = 1,
    letterForIndex: (Int) -> String,
    modifier: Modifier = Modifier,
) {
    if (itemCount < 4) return
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    var trackHeightPx by remember { mutableIntStateOf(0) }
    var dragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }

    val firstVisible by remember(listState, headerItems) {
        derivedStateOf { (listState.firstVisibleItemIndex - headerItems).coerceAtLeast(0) }
    }
    val thumbFraction = if (dragging) dragFraction
    else (firstVisible.toFloat() / (itemCount - 1).coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val targetIdx = (thumbFraction * (itemCount - 1)).roundToInt().coerceIn(0, itemCount - 1)
    val activeLetter = letterForIndex(targetIdx)

    fun jumpToY(y: Float) {
        val h = trackHeightPx.coerceAtLeast(1).toFloat()
        val f = (y / h).coerceIn(0f, 1f)
        dragFraction = f
        val idx = (f * (itemCount - 1)).roundToInt().coerceIn(0, itemCount - 1) + headerItems
        scope.launch { listState.scrollToItem(idx) }
    }

    Box(
        modifier = modifier
            .fillMaxHeight()
            .width(Dimens.FastScrollerWidth)
            .onSizeChanged { trackHeightPx = it.height }
            .pointerInput(itemCount, headerItems) {
                detectVerticalDragGestures(
                    onDragStart = { start -> dragging = true; jumpToY(start.y) },
                    onDragEnd = { dragging = false },
                    onDragCancel = { dragging = false },
                    onVerticalDrag = { change, _ -> change.consume(); jumpToY(change.position.y) },
                )
            }
            .pointerInput(itemCount, headerItems) {
                detectTapGestures { offset ->
                    dragging = true
                    jumpToY(offset.y)
                    scope.launch {
                        delay(450L)
                        dragging = false
                    }
                }
            },
        contentAlignment = Alignment.TopCenter,
    ) {
        val thumbSizePx = with(density) { 28.dp.toPx() }
        val usableH = (trackHeightPx - thumbSizePx).coerceAtLeast(0f)
        val thumbY = (usableH * thumbFraction).roundToInt()

        Box(
            modifier = Modifier
                .offset { IntOffset(0, thumbY) }
                .width(4.dp)
                .height(28.dp)
                .clip(AppShapes.Pill)
                .background(
                    if (dragging) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f),
                ),
        )

        if (dragging && activeLetter.isNotEmpty()) {
            val bubbleOffsetX = with(density) { (-68).dp.roundToPx() }
            val bubbleOffsetY = (thumbY - with(density) { 12.dp.roundToPx() }).coerceAtLeast(0)
            Popup(
                alignment = Alignment.TopStart,
                offset = IntOffset(bubbleOffsetX, bubbleOffsetY),
            ) {
                Surface(
                    modifier = Modifier.size(Dimens.FastScrollerBubbleSize),
                    shape = AppShapes.Pill,
                    color = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shadowElevation = Dimens.BottomNavElevation,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = activeLetter,
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MiniPlayer(
    song: Song,
    ui: PlayerUi,
    artVersion: Int,
    vm: PlayerViewModel,
    onOpen: () -> Unit,
    onQueue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var posMs by remember(song.id) { mutableLongStateOf(vm.positionMs()) }
    LaunchedEffect(song.id, ui.isPlaying, ui.durationMs, ui.index) {
        posMs = vm.positionMs()
        while (ui.isPlaying) {
            delay(400L)
            posMs = vm.positionMs()
        }
    }
    var rotationDeg by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(ui.isPlaying) {
        if (ui.isPlaying) {
            var last = withFrameNanos { it }
            while (true) {
                val now = withFrameNanos { it }
                rotationDeg = (rotationDeg + (now - last) / 1_000_000_000f * 24f) % 360f
                last = now
            }
        }
    }
    val progress = if (ui.durationMs > 0L) (posMs.toFloat() / ui.durationMs.toFloat()).coerceIn(0f, 1f) else 0f
    var dragTotalX by remember(song.id) { mutableFloatStateOf(0f) }
    val swipePx = with(LocalDensity.current) { Dimens.ArtSwipeThreshold.toPx() }
    val scheme = MaterialTheme.colorScheme
    val isDarkSurface = scheme.surfaceContainer.luminance() < 0.5f
    val glassTop = scheme.surfaceContainerHigh.copy(alpha = if (isDarkSurface) 0.84f else 0.90f)
    val glassBottom = scheme.surfaceContainer.copy(alpha = if (isDarkSurface) 0.92f else 0.82f)
    val glassHighlight = Color.White.copy(alpha = if (isDarkSurface) 0.08f else 0.40f)
    val borderColor = if (isDarkSurface) {
        Color.White.copy(alpha = 0.20f)
    } else {
        scheme.outline.copy(alpha = 0.26f)
    }
    val ringTrackColor = scheme.onSurface.copy(alpha = 0.14f)
    val ringProgressColor = scheme.primary
    val shadowColor = Color.Black.copy(alpha = if (isDarkSurface) 0.42f else 0.18f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = Dimens.Space12)
            .padding(bottom = Dimens.Space8),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    val radius = size.height / 2f
                    val cr = CornerRadius(radius, radius)
                    val pillPath = Path().apply {
                        addRoundRect(RoundRect(Rect(Offset.Zero, size), cr))
                    }
                    drawIntoCanvas { canvas ->
                        canvas.save()
                        canvas.clipPath(pillPath, ClipOp.Difference)
                        val frameworkPaint = Paint().asFrameworkPaint().apply {
                            isAntiAlias = true
                            color = shadowColor.toArgb()
                            maskFilter = android.graphics.BlurMaskFilter(
                                12.dp.toPx(),
                                android.graphics.BlurMaskFilter.Blur.NORMAL,
                            )
                        }
                        canvas.nativeCanvas.drawRoundRect(
                            0f,
                            4.dp.toPx(),
                            size.width,
                            size.height + 4.dp.toPx(),
                            radius,
                            radius,
                            frameworkPaint,
                        )
                        canvas.restore()
                    }
                }
                .clip(AppShapes.Pill)
                .clickable(onClick = onOpen)
                .pointerInput(song.id) {
                    detectHorizontalDragGestures(
                        onDragStart = { dragTotalX = 0f },
                        onDragEnd = {
                            if (dragTotalX <= -swipePx) vm.next()
                            else if (dragTotalX >= swipePx) vm.prev()
                            dragTotalX = 0f
                        },
                        onDragCancel = { dragTotalX = 0f },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            dragTotalX += dragAmount
                        },
                    )
                },
            shape = AppShapes.Pill,
            color = Color.Transparent,
            contentColor = scheme.onSurface,
            border = BorderStroke(Dimens.BorderHairline, borderColor),
            tonalElevation = Dimens.ElevationNone,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(glassTop, glassBottom)))
                    .background(Brush.verticalGradient(listOf(glassHighlight, Color.Transparent)))
                    .padding(start = Dimens.Space8, end = Dimens.Space6, top = Dimens.Space8, bottom = Dimens.Space8),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier.size(48.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(Modifier.fillMaxSize()) {
                        val strokePx = 2.5.dp.toPx()
                        val inset = strokePx / 2f
                        val arcSize = Size(size.width - strokePx, size.height - strokePx)
                        drawArc(
                            color = ringTrackColor,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(width = strokePx),
                        )
                        if (progress > 0f) {
                            drawArc(
                                color = ringProgressColor,
                                startAngle = -90f,
                                sweepAngle = 360f * progress,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = Stroke(width = strokePx, cap = StrokeCap.Round),
                            )
                        }
                    }
                    AlbumArt(
                        song = song,
                        version = artVersion,
                        px = 160,
                        modifier = Modifier.size(40.dp).rotate(rotationDeg),
                        corner = Dimens.CircleClipRadius,
                    )
                }
                Spacer(Modifier.width(Dimens.Space12))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = song.title,
                        maxLines = 1,
                        modifier = Modifier.basicMarquee(),
                        style = MaterialTheme.typography.titleSmall,
                        color = scheme.onSurface,
                    )
                    Text(
                        text = song.displayArtist(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.width(Dimens.Space6))
                val (miniPlayMod, triggerMiniPlay) = rememberButtonLabelAnchor(if (ui.isPlaying) "Pause" else "Play")
                Box(
                    modifier = Modifier.size(48.dp).then(miniPlayMod),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        onClick = {
                            triggerMiniPlay()
                            vm.togglePlay()
                        },
                        modifier = Modifier.size(38.dp),
                        shape = AppShapes.Pill,
                        color = scheme.primary,
                        contentColor = scheme.onPrimary,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (ui.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (ui.isPlaying) "Pause" else "Play",
                                modifier = Modifier.size(21.dp),
                            )
                        }
                    }
                }
                LabeledIconButton(label = "Queue", onClick = onQueue) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.QueueMusic,
                        contentDescription = "Queue",
                        tint = scheme.onSurface,
                    )
                }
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

private fun snapSliderValue(raw: Float, valueRange: ClosedFloatingPointRange<Float>, steps: Int): Float {
    val clamped = raw.coerceIn(valueRange.start, valueRange.endInclusive)
    if (steps <= 0) return clamped
    val span = (valueRange.endInclusive - valueRange.start).takeIf { it > 0f } ?: return clamped
    val intervals = steps + 1
    val stepIdx = (((clamped - valueRange.start) / span) * intervals).roundToInt().coerceIn(0, intervals)
    return (valueRange.start + (stepIdx.toFloat() / intervals) * span).coerceIn(valueRange.start, valueRange.endInclusive)
}

private fun hapticBucket(value: Float, valueRange: ClosedFloatingPointRange<Float>, steps: Int): Int {
    val span = (valueRange.endInclusive - valueRange.start).takeIf { it > 0f } ?: return 0
    if (steps > 0) {
        val intervals = steps + 1
        return (((value - valueRange.start) / span) * intervals).roundToInt()
    }
    return when {
        span >= 10f -> value.roundToInt()
        else -> (value * 20f).roundToInt()
    }
}

/** Shared minimal slider with a 4dp rounded track, 18dp thumb, halo on drag, optional ticks, and TalkBack/haptics. */
@Composable
fun AppSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    modifier: Modifier = Modifier,
    steps: Int = 0,
    enabled: Boolean = true,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    bubbleTextColor: Color = MaterialTheme.colorScheme.onPrimary,
    label: String? = null,
    formatValue: (Float) -> String = { "${it.roundToInt()}" },
    onValueChangeFinished: (() -> Unit)? = null,
) {
    val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(1e-5f)
    val clamped = value.coerceIn(valueRange.start, valueRange.endInclusive)
    val fraction = ((clamped - valueRange.start) / span).coerceIn(0f, 1f)

    var dragging by remember { mutableStateOf(false) }
    var trackWidthPx by remember { mutableIntStateOf(0) }
    var bubbleWidthPx by remember { mutableIntStateOf(0) }
    var bubbleHeightPx by remember { mutableIntStateOf(0) }
    var lastBucket by remember { mutableIntStateOf(-1) }

    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val latestOnChange by rememberUpdatedState(onValueChange)
    val latestOnFinished by rememberUpdatedState(onValueChangeFinished)
    val latestValue by rememberUpdatedState(clamped)

    val thumbRadiusPx = with(density) { (Dimens.SliderThumbSize / 2).toPx() }
    val gapPx = with(density) { Dimens.Space6.toPx() }
    val haloSize by animateDpAsState(
        targetValue = if (dragging) Dimens.SliderHaloDraggingSize else Dimens.SliderHaloRestingSize,
        animationSpec = tween(durationMillis = 150),
        label = "sliderHalo",
    )
    val activeTint = if (enabled) accentColor else MaterialTheme.colorScheme.onSurface.copy(alpha = Dimens.SliderTrackInactiveAlpha)
    val inactiveTint = MaterialTheme.colorScheme.onSurface.copy(alpha = Dimens.SliderTrackInactiveAlpha)

    fun mapOffsetToValue(x: Float): Float {
        val usable = (trackWidthPx.toFloat() - thumbRadiusPx * 2f).coerceAtLeast(1f)
        val f = ((x - thumbRadiusPx) / usable).coerceIn(0f, 1f)
        return snapSliderValue(valueRange.start + f * span, valueRange, steps)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = Dimens.SliderTouchHeight)
            .onSizeChanged { trackWidthPx = it.width }
            .semantics(mergeDescendants = true) {
                contentDescription = label ?: "Slider"
                stateDescription = formatValue(latestValue)
                progressBarRangeInfo = ProgressBarRangeInfo(latestValue, valueRange, steps)
                if (enabled) {
                    setProgress { target ->
                        val next = snapSliderValue(target, valueRange, steps)
                        latestOnChange(next)
                        latestOnFinished?.invoke()
                        true
                    }
                }
            }
            .pointerInput(enabled, valueRange, steps) {
                if (!enabled) return@pointerInput
                detectTapGestures { offset ->
                    val next = mapOffsetToValue(offset.x)
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    lastBucket = hapticBucket(next, valueRange, steps)
                    latestOnChange(next)
                    latestOnFinished?.invoke()
                }
            }
            .pointerInput(enabled, valueRange, steps) {
                if (!enabled) return@pointerInput
                var curX = 0f
                detectHorizontalDragGestures(
                    onDragStart = { start ->
                        dragging = true
                        curX = start.x
                        val next = mapOffsetToValue(curX)
                        lastBucket = hapticBucket(next, valueRange, steps)
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        latestOnChange(next)
                    },
                    onDragEnd = {
                        dragging = false
                        latestOnFinished?.invoke()
                    },
                    onDragCancel = {
                        dragging = false
                        latestOnFinished?.invoke()
                    },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        curX += dragAmount
                        val next = mapOffsetToValue(curX)
                        val bucket = hapticBucket(next, valueRange, steps)
                        if (bucket != lastBucket) {
                            lastBucket = bucket
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        latestOnChange(next)
                    },
                )
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        val usablePx = (trackWidthPx.toFloat() - thumbRadiusPx * 2f).coerceAtLeast(1f)
        val thumbCenterPx = thumbRadiusPx + usablePx * fraction

        // Track
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.SliderThumbSize / 2)
                .height(Dimens.SliderTrackHeight)
                .clip(AppShapes.Pill)
                .background(inactiveTint),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fraction)
                    .background(activeTint),
            )
            if (steps in 1..40) {
                val intervals = steps + 1
                for (s in 1 until intervals) {
                    val stepFraction = s.toFloat() / intervals.toFloat()
                    val stepX = (usablePx * stepFraction - with(density) { (Dimens.SliderTickSize / 2).toPx() }).roundToInt()
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .offset { IntOffset(stepX, 0) }
                            .size(Dimens.SliderTickSize)
                            .clip(AppShapes.Pill)
                            .background(
                                if (stepFraction <= fraction) bubbleTextColor.copy(alpha = 0.7f)
                                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f),
                            ),
                    )
                }
            }
        }

        // Translucent halo + 18dp thumb
        val haloHalfPx = with(density) { (haloSize / 2).toPx() }
        Box(
            modifier = Modifier
                .offset { IntOffset((thumbCenterPx - haloHalfPx).roundToInt(), 0) }
                .size(haloSize),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(AppShapes.Pill)
                    .background(activeTint.copy(alpha = Dimens.SliderHaloAlpha)),
            )
            Box(
                modifier = Modifier
                    .size(Dimens.SliderThumbSize)
                    .clip(AppShapes.Pill)
                    .background(activeTint),
            )
        }

        if (dragging && enabled) {
            val bubbleX = (thumbCenterPx - bubbleWidthPx / 2f).roundToInt()
                .coerceIn(0, (trackWidthPx - bubbleWidthPx).coerceAtLeast(0))
            val bubbleY = -(bubbleHeightPx + gapPx.roundToInt())
            Popup(
                alignment = Alignment.TopStart,
                offset = IntOffset(bubbleX, bubbleY),
            ) {
                Surface(
                    modifier = Modifier.onSizeChanged {
                        bubbleWidthPx = it.width
                        bubbleHeightPx = it.height
                    },
                    shape = AppShapes.Pill,
                    color = accentColor,
                    contentColor = bubbleTextColor,
                    shadowElevation = Dimens.ElevationLow,
                ) {
                    Text(
                        text = formatValue(clamped),
                        modifier = Modifier.padding(horizontal = Dimens.Space10, vertical = Dimens.Space4),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

/** Player scrubber: thin 4dp rounded track with a floating white pill thumb showing elapsed/total time. */
@Composable
fun TimeScrubber(
    value: Float,
    durationFloat: Float,
    elapsedLabel: String,
    totalLabel: String,
    dragging: Boolean,
    accentColor: Color,
    trackColor: Color,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
    modifier: Modifier = Modifier,
    pillBackgroundColor: Color = AppColors.ScrubberPillBackground,
    pillContentColor: Color = AppColors.ScrubberPillContent,
    pillBorderColor: Color = MaterialTheme.colorScheme.outlineVariant,
) {
    val safeDur = durationFloat.coerceAtLeast(1f)
    val clamped = value.coerceIn(0f, safeDur)
    val fraction = (clamped / safeDur).coerceIn(0f, 1f)

    var widthPx by remember { mutableIntStateOf(0) }
    var pillWidthPx by remember { mutableIntStateOf(0) }
    var lastSecond by remember { mutableIntStateOf(-1) }

    val haptic = LocalHapticFeedback.current
    val latestOnChange by rememberUpdatedState(onValueChange)
    val latestOnFinished by rememberUpdatedState(onValueChangeFinished)
    val latestValue by rememberUpdatedState(clamped)
    val pillScale by animateFloatAsState(
        targetValue = if (dragging) 1.06f else 1f,
        animationSpec = tween(durationMillis = 120),
        label = "scrubberPillScale",
    )

    fun mapOffset(x: Float): Float {
        val halfPill = pillWidthPx / 2f
        val usable = (widthPx.toFloat() - pillWidthPx.toFloat()).coerceAtLeast(1f)
        val f = ((x - halfPill) / usable).coerceIn(0f, 1f)
        return (f * safeDur).coerceIn(0f, safeDur)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = Dimens.SliderTouchHeight)
            .onSizeChanged { widthPx = it.width }
            .semantics(mergeDescendants = true) {
                contentDescription = "Seek position"
                stateDescription = "$elapsedLabel of $totalLabel"
                progressBarRangeInfo = ProgressBarRangeInfo(latestValue, 0f..safeDur)
                setProgress { target ->
                    latestOnChange(target.coerceIn(0f, safeDur))
                    latestOnFinished()
                    true
                }
            }
            .pointerInput(safeDur) {
                detectTapGestures { offset ->
                    val next = mapOffset(offset.x)
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    latestOnChange(next)
                    latestOnFinished()
                }
            }
            .pointerInput(safeDur) {
                var curX = 0f
                detectHorizontalDragGestures(
                    onDragStart = { start ->
                        curX = start.x
                        val next = mapOffset(curX)
                        lastSecond = (next / 1000f).toInt()
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        latestOnChange(next)
                    },
                    onDragEnd = { latestOnFinished() },
                    onDragCancel = { latestOnFinished() },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        curX += dragAmount
                        val next = mapOffset(curX)
                        val sec = (next / 1000f).toInt()
                        if (sec != lastSecond) {
                            lastSecond = sec
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        latestOnChange(next)
                    },
                )
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        val usablePx = (widthPx - pillWidthPx).coerceAtLeast(0)
        val pillX = (usablePx * fraction).roundToInt().coerceIn(0, usablePx)
        val fillFraction = if (widthPx > 0) ((pillX + pillWidthPx / 2f) / widthPx.toFloat()).coerceIn(0f, 1f) else fraction

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(Dimens.SliderTrackHeight)
                .clip(AppShapes.Pill)
                .background(trackColor.copy(alpha = Dimens.SliderTrackInactiveAlpha)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fillFraction)
                    .background(accentColor),
            )
        }

        Surface(
            modifier = Modifier
                .offset { IntOffset(pillX, 0) }
                .onSizeChanged { pillWidthPx = it.width }
                .graphicsLayer {
                    scaleX = pillScale
                    scaleY = pillScale
                },
            shape = AppShapes.Pill,
            color = pillBackgroundColor,
            contentColor = pillContentColor,
            border = BorderStroke(Dimens.BorderHairline, pillBorderColor),
            shadowElevation = Dimens.ElevationLow,
        ) {
            Text(
                text = "$elapsedLabel/$totalLabel",
                modifier = Modifier.padding(horizontal = Dimens.Space8, vertical = 3.dp),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum",
                ),
                maxLines = 1,
            )
        }
    }
}
