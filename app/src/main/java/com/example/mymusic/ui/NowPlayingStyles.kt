package com.example.mymusic.ui

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.core.graphics.ColorUtils
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.mymusic.PlayerStyle
import com.example.mymusic.PlayerUi
import com.example.mymusic.Song
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

private fun buildThemeShirtVector(): ImageVector {
    val path1 = PathParser().parsePathString(
        "M20.38 3.46 16 2a4 4 0 0 1-8 0L3.62 3.46a2 2 0 0 0-1.34 2.23l.58 3.47a1 1 0 0 0 .99.84H6v8c0 1.1.9 2 2 2h4",
    ).toNodes()
    val path2 = PathParser().parsePathString(
        "M18 11.5V10h2.15a1 1 0 0 0 .99-.84l.58-3.47a2 2 0 0 0-1.34-2.23",
    ).toNodes()
    val path3 = PathParser().parsePathString(
        "M14 16h7m0 0-2.5-2.5M21 16l-2.5 2.5",
    ).toNodes()
    val path4 = PathParser().parsePathString(
        "M21 21h-7m0 0 2.5-2.5M14 21l2.5 2.5",
    ).toNodes()
    val whiteStroke = SolidColor(Color.White)
    return ImageVector.Builder(
        name = "ThemeShirt",
        defaultWidth = 28.dp,
        defaultHeight = 28.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        listOf(path1, path2, path3, path4).forEach { nodes ->
            addPath(
                pathData = nodes,
                fill = null,
                stroke = whiteStroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
        }
    }.build()
}

private fun clampDarkStop(color: Color, maxLuma: Float): Color {
    val hsl = FloatArray(3)
    ColorUtils.colorToHSL(color.toArgb(), hsl)
    hsl[1] = hsl[1].coerceAtLeast(0.22f)
    hsl[2] = hsl[2].coerceIn(0.08f, maxLuma)
    return Color(ColorUtils.HSLToColor(hsl))
}

private fun clampLightStop(color: Color, minLuma: Float): Color {
    val hsl = FloatArray(3)
    ColorUtils.colorToHSL(color.toArgb(), hsl)
    hsl[1] = hsl[1].coerceAtMost(0.42f)
    hsl[2] = hsl[2].coerceAtLeast(minLuma)
    return Color(ColorUtils.HSLToColor(hsl))
}

fun themeButtonGradientStops(palette: CoverPaletteColors?): Pair<Color, Color> {
    if (palette == null) return Color(0xFFC68E17) to Color(0xFFA87B2D)
    val c1 = if (palette.vibrant.luminance() > 0.34f) lerp(palette.vibrant, palette.dominant, 0.45f) else palette.vibrant
    val c2 = if (palette.dominant.luminance() > 0.28f) lerp(palette.dominant, palette.darkMuted, 0.50f) else palette.dominant
    return clampDarkStop(c1, 0.36f) to clampDarkStop(c2, 0.26f)
}

@Composable
fun NowPlayingThemeButton(
    coverPalette: CoverPaletteColors?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val vector = remember { buildThemeShirtVector() }
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val (targetStart, targetEnd) = themeButtonGradientStops(coverPalette)
    val animStart by animateColorAsState(
        targetValue = if (pressed) lerp(targetStart, Color.White, 0.18f) else targetStart,
        animationSpec = tween(durationMillis = if (pressed) 90 else 450),
        label = "themeBtnStart",
    )
    val animEnd by animateColorAsState(
        targetValue = if (pressed) lerp(targetEnd, Color.White, 0.18f) else targetEnd,
        animationSpec = tween(durationMillis = if (pressed) 90 else 450),
        label = "themeBtnEnd",
    )
    val (anchorMod, showLabel) = rememberButtonLabelAnchor("Player theme")
    val shape = RoundedCornerShape(14.dp)

    Box(
        modifier = modifier
            .size(56.dp)
            .then(anchorMod)
            .clip(shape)
            .drawBehind {
                // 145 deg linear gradient (CSS 0deg up, clockwise): dx = sin(145°), dy = -cos(145°)
                val rad = 145.0 * (PI / 180.0)
                val dx = sin(rad).toFloat()
                val dy = (-cos(rad)).toFloat()
                val halfDiag = hypot(size.width, size.height) / 2f
                val c = Offset(size.width / 2f, size.height / 2f)
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(animStart, animEnd),
                        start = Offset(c.x - dx * halfDiag, c.y - dy * halfDiag),
                        end = Offset(c.x + dx * halfDiag, c.y + dy * halfDiag),
                    ),
                )
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    showLabel()
                    onClick()
                },
            )
            .semantics { contentDescription = "Player theme" },
        contentAlignment = Alignment.Center,
    ) {
        Image(
            imageVector = vector,
            contentDescription = null,
            modifier = Modifier.size(28.dp),
        )
    }
}

private fun playerStyleBackgroundStops(style: PlayerStyle, palette: CoverPaletteColors?): List<Color> {
    if (palette == null) {
        return when (style) {
            PlayerStyle.VINYL -> listOf(
                AppColors.VinylGradient1,
                AppColors.VinylGradient2,
                AppColors.VinylGradient3,
                AppColors.VinylGradient4,
                AppColors.VinylGradient5,
            )
            PlayerStyle.RING -> listOf(
                AppColors.RingGradient1,
                AppColors.RingGradient2,
                AppColors.RingGradient3,
                AppColors.RingGradient4,
                AppColors.RingGradient4,
            )
            PlayerStyle.LIGHT -> listOf(
                AppColors.LightPlayerGradient1,
                AppColors.LightPlayerGradient2,
                AppColors.LightPlayerGradient3,
                AppColors.LightPlayerGradient3,
                AppColors.LightPlayerGradient3,
            )
        }
    }
    return when (style) {
        PlayerStyle.VINYL -> listOf(
            clampDarkStop(palette.dominant, 0.22f),
            clampDarkStop(lerp(palette.dominant, palette.vibrant, 0.35f), 0.28f),
            clampDarkStop(lerp(palette.vibrant, palette.lightVibrant, 0.25f), 0.34f),
            lerp(clampDarkStop(palette.darkMuted, 0.16f), AppColors.VinylGradient4, 0.45f),
            AppColors.VinylGradient5,
        )
        PlayerStyle.RING -> listOf(
            clampDarkStop(palette.darkMuted, 0.24f),
            clampDarkStop(palette.dominant, 0.28f),
            clampDarkStop(lerp(palette.vibrant, palette.lightVibrant, 0.30f), 0.34f),
            clampDarkStop(palette.darkMuted, 0.18f),
            clampDarkStop(palette.darkMuted, 0.15f),
        )
        PlayerStyle.LIGHT -> listOf(
            clampLightStop(lerp(AppColors.LightPlayerGradient1, palette.lightVibrant, 0.32f), 0.84f),
            clampLightStop(lerp(AppColors.LightPlayerGradient2, palette.vibrant, 0.18f), 0.90f),
            AppColors.LightPlayerGradient3,
            AppColors.LightPlayerGradient3,
            AppColors.LightPlayerGradient3,
        )
    }
}

@Composable
fun rememberAnimatedPlayerBrush(style: PlayerStyle, palette: CoverPaletteColors?): Brush {
    val stops = playerStyleBackgroundStops(style, palette)
    val c0 by animateColorAsState(stops[0], tween(550), label = "npBg0")
    val c1 by animateColorAsState(stops[1], tween(550), label = "npBg1")
    val c2 by animateColorAsState(stops[2], tween(550), label = "npBg2")
    val c3 by animateColorAsState(stops[3], tween(550), label = "npBg3")
    val c4 by animateColorAsState(stops[4], tween(550), label = "npBg4")
    return Brush.verticalGradient(listOf(c0, c1, c2, c3, c4))
}

fun playerStyleBackgroundBrush(style: PlayerStyle): Brush = Brush.verticalGradient(
    playerStyleBackgroundStops(style, palette = null),
)

/**
 * Shared artwork sizing helper for all 3 Now Playing visual styles.
 * Guarantees at least 240dp where space permits, while never overflowing
 * tight landscape panes or compact phones.
 */
fun computePlayerArtSide(
    screenWidth: Dp,
    availableHeightForArt: Dp,
    maxSlotWidth: Dp = screenWidth,
): Dp {
    val desired = minOf(screenWidth * 0.88f, availableHeightForArt * 0.96f)
        .coerceAtLeast(240.dp)
    val slotCap = minOf(maxSlotWidth, availableHeightForArt).coerceAtLeast(120.dp)
    return minOf(desired, slotCap)
}

@Composable
fun VinylClassicVisual(
    song: Song,
    artVersion: Int,
    playing: Boolean,
    artSide: Dp = Dimens.VinylDiscSize,
    modifier: Modifier = Modifier,
) {
    var angle by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(playing) {
        if (playing) {
            var last = withFrameNanos { it }
            while (true) {
                val now = withFrameNanos { it }
                // 360 degrees per 18 seconds = 20 deg/sec
                angle = (angle + (now - last) / 1_000_000_000f * 20f) % 360f
                last = now
            }
        }
    }
    val armSwing by animateFloatAsState(
        targetValue = if (playing) 1f else 0f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "vinylTonearm",
    )

    val discSize = artSide
    val labelSize = discSize * 0.67f
    val labelBorder = (labelSize * 0.030f).coerceAtLeast(3.dp)
    val spindleSize = (discSize * 0.051f).coerceAtLeast(10.dp)

    Box(
        modifier = modifier.size(discSize),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(discSize)
                .shadow(20.dp, CircleShape, clip = false)
                .graphicsLayer { rotationZ = angle },
            contentAlignment = Alignment.Center,
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val r = size.minDimension / 2f
                drawCircle(color = AppColors.VinylDiscRim, radius = r)
                drawCircle(color = AppColors.VinylDisc, radius = r * 0.96f)
                val grooveStroke = (r * 0.0042f).coerceAtLeast(1.1f)
                val startRing = r * 0.71f
                val endRing = r * 0.92f
                val ringCount = 6
                for (i in 0 until ringCount) {
                    val ring = startRing + (endRing - startRing) * (i / (ringCount - 1f))
                    drawCircle(
                        color = AppColors.VinylGroove,
                        radius = ring,
                        style = Stroke(width = grooveStroke),
                    )
                }
            }
            AlbumArt(
                song = song,
                version = artVersion,
                px = 800,
                modifier = Modifier
                    .size(labelSize)
                    .border(labelBorder, AppColors.VinylDisc, CircleShape),
                corner = Dimens.CircleClipRadius,
                placeholderIconSize = (labelSize * 0.36f).coerceAtLeast(32.dp),
            )
            // Center spindle hole
            Box(
                modifier = Modifier
                    .size(spindleSize)
                    .clip(CircleShape)
                    .background(AppColors.VinylDisc)
                    .border((discSize * 0.006f).coerceAtLeast(1.2.dp), Color.White.copy(alpha = 0.25f), CircleShape),
            )
        }

        // Tonearm overlay derived from disc diameter
        Canvas(Modifier.fillMaxSize()) {
            drawProportionalTonearm(discPx = size.minDimension, swingProgress = armSwing)
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawProportionalTonearm(
    discPx: Float,
    swingProgress: Float,
) {
    val discR = discPx / 2f
    val cx = size.width / 2f
    val cy = size.height / 2f
    val pivot = Offset(cx + discR * 0.82f, cy - discR * 0.82f)
    val armLength = discR * 1.18f
    val distPO = hypot(cx - pivot.x, cy - pivot.y)
    val angPO = atan2(cy - pivot.y, cx - pivot.x)
    val baseRad = (PI / 2.0).toFloat()

    fun angleDegForRadius(targetRadius: Float): Float {
        val cosD = ((distPO * distPO + armLength * armLength - targetRadius * targetRadius) /
            (2f * distPO * armLength)).coerceIn(-1f, 1f)
        val angRad = angPO - acos(cosD)
        return ((angRad - baseRad) * 180.0 / PI).toFloat()
    }

    val playDeg = angleDegForRadius(discR * 0.68f)
    val restDeg = angleDegForRadius(discR * 1.06f)
    val needleAngle = restDeg + (playDeg - restDeg) * swingProgress

    val tip0 = Offset(pivot.x, pivot.y + armLength)
    val elbow = Offset(pivot.x + discR * 0.10f, pivot.y + armLength * 0.56f)
    val armStroke = (discPx * 0.017f).coerceAtLeast(2.5f)
    val pivotR = (discPx * 0.050f).coerceAtLeast(6f)
    val cartW = (discPx * 0.068f).coerceAtLeast(8f)
    val cartH = (discPx * 0.034f).coerceAtLeast(4f)
    val cartCorner = cartH * 0.25f

    rotate(degrees = needleAngle, pivot = pivot) {
        val armPath = Path().apply {
            moveTo(pivot.x, pivot.y)
            quadraticTo(elbow.x, elbow.y, tip0.x, tip0.y)
        }
        drawPath(
            path = armPath,
            color = AppColors.VinylArm,
            style = Stroke(width = armStroke, cap = StrokeCap.Round),
        )
        drawCircle(color = AppColors.VinylPivot, radius = pivotR, center = pivot)
        drawCircle(
            color = AppColors.VinylPivotStroke,
            radius = pivotR,
            center = pivot,
            style = Stroke(width = (discPx * 0.0085f).coerceAtLeast(1.5f)),
        )
        drawCircle(color = AppColors.VinylPivotCenter, radius = discPx * 0.019f, center = pivot)
        drawRoundRect(
            color = AppColors.VinylStylus,
            topLeft = Offset(tip0.x - cartW * 0.55f, tip0.y - cartH * 0.5f),
            size = Size(cartW, cartH),
            cornerRadius = CornerRadius(cartCorner, cartCorner),
        )
    }
}

@Composable
fun SunsetRingVisual(
    song: Song,
    artVersion: Int,
    posMs: Long,
    durationMs: Long,
    artSide: Dp = Dimens.RingTrackSize,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val safeDur = durationMs.coerceAtLeast(1L)
    var dragging by remember { mutableStateOf(false) }
    var dragMs by remember { mutableLongStateOf(posMs) }
    val shownMs = if (dragging) dragMs else posMs.coerceIn(0L, safeDur)
    val fraction = (shownMs.toFloat() / safeDur.toFloat()).coerceIn(0f, 1f)
    val ringSize = artSide
    val artSize = ringSize * 0.77f
    val ringScale = (ringSize / 256.dp).coerceAtLeast(0.75f)
    val trackStroke = 3.dp * ringScale
    val progressStroke = 5.dp * ringScale
    val knobDiameter = 10.dp * ringScale
    val density = LocalDensity.current
    val timeFontSize = with(density) { (ringSize * 0.20f).toSp() }
    val haptic = LocalHapticFeedback.current
    var lastHapticSec by remember { mutableIntStateOf(-1) }

    fun angleToMs(offset: Offset, boxSize: Int): Long {
        val cx = boxSize / 2f
        val cy = boxSize / 2f
        var deg = Math.toDegrees(atan2((offset.y - cy).toDouble(), (offset.x - cx).toDouble())) + 90.0
        if (deg < 0.0) deg += 360.0
        return ((deg / 360.0) * safeDur).toLong().coerceIn(0L, safeDur)
    }

    Box(
        modifier = modifier
            .size(ringSize)
            .semantics { contentDescription = "Circular progress scrubber, ${fmtTime(shownMs)}" }
            .pointerInput(safeDur) {
                detectTapGestures { offset ->
                    val target = angleToMs(offset, size.width)
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSeek(target)
                }
            }
            .pointerInput(safeDur) {
                detectDragGestures(
                    onDragStart = { start ->
                        dragging = true
                        val target = angleToMs(start, size.width)
                        dragMs = target
                        lastHapticSec = (target / 1000L).toInt()
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    },
                    onDragEnd = {
                        onSeek(dragMs)
                        dragging = false
                    },
                    onDragCancel = { dragging = false },
                    onDrag = { change, _ ->
                        change.consume()
                        val target = angleToMs(change.position, size.width)
                        dragMs = target
                        val sec = (target / 1000L).toInt()
                        if (sec != lastHapticSec) {
                            lastHapticSec = sec
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        AlbumArt(
            song = song,
            version = artVersion,
            px = 800,
            modifier = Modifier
                .size(artSize)
                .shadow(18.dp, CircleShape),
            corner = Dimens.CircleClipRadius,
            placeholderIconSize = (artSize * 0.30f).coerceAtLeast(36.dp),
        )
        // Subtle scrim so white elapsed time stays readable over bright album covers
        Box(
            modifier = Modifier
                .size(artSize)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.24f)),
        )
        Canvas(Modifier.fillMaxSize()) {
            val knobR = knobDiameter.toPx() / 2f
            val outerGlowR = knobR * 2.4f
            val midGlowR = knobR * 1.6f
            val radius = (size.minDimension / 2f) - maxOf(15.dp.toPx() * ringScale, outerGlowR)
            val topLeft = Offset(size.width / 2f - radius, size.height / 2f - radius)
            val arcSize = Size(radius * 2f, radius * 2f)
            drawCircle(
                color = Color.White.copy(alpha = 0.28f),
                radius = radius,
                style = Stroke(width = trackStroke.toPx()),
            )
            drawArc(
                color = Color.White,
                startAngle = -90f,
                sweepAngle = 360f * fraction,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = progressStroke.toPx(), cap = StrokeCap.Round),
            )
            val rad = (fraction * 360.0 - 90.0) * (PI / 180.0)
            val knobCenter = Offset(
                x = size.width / 2f + (radius * cos(rad)).toFloat(),
                y = size.height / 2f + (radius * sin(rad)).toFloat(),
            )
            drawCircle(color = Color.White.copy(alpha = 0.24f), radius = outerGlowR, center = knobCenter)
            drawCircle(color = Color.White.copy(alpha = 0.45f), radius = midGlowR, center = knobCenter)
            drawCircle(color = Color.White, radius = knobR, center = knobCenter)
        }
        Text(
            text = fmtTime(shownMs),
            maxLines = 1,
            softWrap = false,
            style = MaterialTheme.typography.displaySmall.copy(
                fontSize = timeFontSize,
                fontWeight = FontWeight.ExtraBold,
                fontFeatureSettings = "tnum",
                shadow = Shadow(color = Color.Black.copy(alpha = 0.55f), blurRadius = 14f),
            ),
            color = Color.White,
        )
    }
}

@Composable
fun SunsetQueueStrip(
    queue: List<Song>,
    currentIndex: Int,
    artVersion: Int,
    onJump: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (queue.isEmpty()) return
    val count = minOf(5, queue.size)
    val start = (currentIndex - 2).coerceIn(0, (queue.size - count).coerceAtLeast(0))
    val end = (start + count).coerceAtMost(queue.size)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = Dimens.Space2),
        horizontalArrangement = Arrangement.spacedBy(Dimens.Space10, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for (idx in start until end) {
            val s = queue[idx]
            val active = idx == currentIndex
            val lift by animateDpAsState(if (active) (-6).dp else 0.dp, spring(stiffness = Spring.StiffnessMediumLow), label = "qLift")
            val thumbSize by animateDpAsState(if (active) 46.dp else 38.dp, spring(stiffness = Spring.StiffnessMediumLow), label = "qSize")
            Box(
                modifier = Modifier
                    .offset { IntOffset(0, lift.roundToPx()) }
                    .heightIn(min = 48.dp)
                    .clickable { onJump(idx) }
                    .semantics { contentDescription = "Jump to ${s.title}" },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(thumbSize)
                        .clip(RoundedCornerShape(10.dp))
                        .then(
                            if (active) Modifier.border(2.dp, Color.White, RoundedCornerShape(10.dp))
                            else Modifier.alpha(0.75f),
                        ),
                ) {
                    AlbumArt(
                        song = s,
                        version = artVersion,
                        px = 144,
                        modifier = Modifier.fillMaxSize(),
                        corner = 10.dp,
                    )
                }
            }
        }
    }
}

@Composable
fun FrostedLightVisual(
    song: Song,
    artVersion: Int,
    artSide: Dp = Dimens.LightArtSize,
    modifier: Modifier = Modifier,
) {
    val boxSize = artSide.coerceAtMost(400.dp)
    val shape = RoundedCornerShape(Dimens.CornerLarge)
    Surface(
        modifier = modifier.size(boxSize),
        shape = shape,
        color = Color.Transparent,
        border = BorderStroke(2.dp, Color.White.copy(alpha = 0.70f)),
        shadowElevation = 14.dp,
    ) {
        AlbumArt(
            song = song,
            version = artVersion,
            px = 900,
            modifier = Modifier.fillMaxSize(),
            corner = Dimens.CornerLarge,
            placeholderIconSize = (boxSize * 0.25f).coerceAtLeast(Dimens.ArtPlaceholderLargeIcon),
        )
    }
}

@Composable
fun NowPlayingThemePickerOverlay(
    song: Song,
    artVersion: Int,
    initialStyle: PlayerStyle,
    onDismiss: () -> Unit,
    onApply: (PlayerStyle) -> Unit,
) {
    BackHandler(onBack = onDismiss)
    SystemBarsEffect(darkBackground = true)

    val styles = PlayerStyle.entries
    var focusedIndex by remember(initialStyle) { mutableIntStateOf(styles.indexOf(initialStyle).coerceAtLeast(0)) }
    val focusedStyle = styles[focusedIndex]

    val backdropColors = when (focusedStyle) {
        PlayerStyle.VINYL -> listOf(AppColors.VinylGradient2, AppColors.VinylGradient1, AppColors.VinylGradient5)
        PlayerStyle.RING -> listOf(AppColors.RingGradient1, AppColors.RingGradient2, AppColors.RingGradient4)
        PlayerStyle.LIGHT -> listOf(AppColors.VinylGradient2, AppColors.VinylGradient1, AppColors.DarkBackground)
    }

    Box(Modifier.fillMaxSize().background(AppColors.VinylGradient5)) {
        // Blurred tinted backdrop on Android 12+, solid tint below Android 12
        val backdropModifier = Modifier
            .fillMaxSize()
            .background(Brush.radialGradient(colors = backdropColors, radius = 1400f))
        if (Build.VERSION.SDK_INT >= 31) {
            Box(backdropModifier.blur(Dimens.BlurRadius))
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.25f)))
        } else {
            Box(backdropModifier)
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.35f)))
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(bottom = Dimens.Space20),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dimens.TopBarHeight)
                    .padding(horizontal = Dimens.Space8),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LabeledIconButton(onClick = onDismiss, label = "Back") {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
                }
                Spacer(Modifier.width(Dimens.Space4))
                Text(
                    text = "Player theme",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                )
            }

            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .pointerInput(styles.size) {
                        var dragSum = 0f
                        detectHorizontalDragGestures(
                            onDragStart = { dragSum = 0f },
                            onDragEnd = {
                                if (dragSum < -80f) focusedIndex = (focusedIndex + 1) % styles.size
                                else if (dragSum > 80f) focusedIndex = (focusedIndex - 1 + styles.size) % styles.size
                            },
                            onHorizontalDrag = { change, amount ->
                                change.consume()
                                dragSum += amount
                            },
                        )
                    },
                contentAlignment = Alignment.Center,
            ) {
                val cardW = minOf(Dimens.ThemeCardWidth, maxWidth * 0.68f)
                val cardH = minOf(Dimens.ThemeCardHeight, maxHeight * 0.90f)
                val neighborOffDp = minOf(Dimens.ThemeNeighborOffset, maxWidth * 0.62f)
                val total = styles.size

                styles.forEachIndexed { idx, style ->
                    val rel = when {
                        idx == focusedIndex -> 0
                        idx == (focusedIndex - 1 + total) % total -> -1
                        else -> 1
                    }
                    val targetScale = if (rel == 0) 1f else Dimens.ThemeNeighborScale
                    val targetAlpha = if (rel == 0) 1f else Dimens.ThemeNeighborAlpha
                    val targetOffset = if (rel == 0) 0.dp else if (rel < 0) -neighborOffDp else neighborOffDp

                    val animScale by animateFloatAsState(targetScale, spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.85f), label = "cardScale")
                    val animAlpha by animateFloatAsState(targetAlpha, tween(220), label = "cardAlpha")
                    val animOffset by animateDpAsState(targetOffset, spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.85f), label = "cardOff")

                    ThemePreviewCard(
                        style = style,
                        song = song,
                        artVersion = artVersion,
                        focused = rel == 0,
                        modifier = Modifier
                            .zIndex(if (rel == 0) 2f else 1f)
                            .offset { IntOffset(animOffset.roundToPx(), 0) }
                            .size(width = cardW, height = cardH)
                            .graphicsLayer {
                                scaleX = animScale
                                scaleY = animScale
                                alpha = animAlpha
                            },
                        onClick = { focusedIndex = idx },
                    )
                }

                LabeledIconButton(
                    label = "Previous theme",
                    onClick = { focusedIndex = (focusedIndex - 1 + total) % total },
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = Dimens.Space8)
                        .zIndex(4f)
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.45f)),
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Previous theme", tint = Color.White)
                }
                LabeledIconButton(
                    label = "Next theme",
                    onClick = { focusedIndex = (focusedIndex + 1) % total },
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = Dimens.Space8)
                        .zIndex(4f)
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.45f)),
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Next theme", tint = Color.White)
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.ScreenHorizontal),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Dimens.Space10),
            ) {
                Text(
                    text = focusedStyle.label,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(Dimens.Space8),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    styles.forEachIndexed { idx, s ->
                        val active = idx == focusedIndex
                        Box(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(AppShapes.Pill)
                                .clickable { focusedIndex = idx }
                                .padding(horizontal = Dimens.Space4)
                                .semantics { contentDescription = s.label },
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .height(8.dp)
                                    .width(if (active) 24.dp else 8.dp)
                                    .clip(AppShapes.Pill)
                                    .background(if (active) AppColors.DarkTurquoisePrimary else Color.White.copy(alpha = 0.35f)),
                            )
                        }
                    }
                }
                Spacer(Modifier.height(Dimens.Space4))
                Button(
                    onClick = { onApply(focusedStyle) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = AppShapes.Pill,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AppColors.DarkTurquoisePrimary,
                        contentColor = AppColors.DarkTurquoiseOnPrimary,
                    ),
                    contentPadding = PaddingValues(vertical = Dimens.Space12),
                ) {
                    Text(
                        text = "APPLY",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun ThemePreviewCard(
    style: PlayerStyle,
    song: Song,
    artVersion: Int,
    focused: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val isLight = style == PlayerStyle.LIGHT
    val fg = if (isLight) AppColors.LightPlayerText else Color.White
    val borderColor = when {
        focused && isLight -> AppColors.LightTurquoisePrimary
        focused -> Color.White.copy(alpha = 0.55f)
        else -> Color.White.copy(alpha = 0.22f)
    }

    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(Dimens.ThemeCardCorner),
        color = Color.Transparent,
        border = BorderStroke(if (focused) 2.dp else 1.dp, borderColor),
        shadowElevation = if (focused) 16.dp else 6.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(playerStyleBackgroundBrush(style))
                .padding(Dimens.Space16),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Default.KeyboardArrowDown, null, tint = fg.copy(alpha = 0.85f), modifier = Modifier.size(16.dp))
                Text("Song  |  Lyrics", style = MaterialTheme.typography.labelSmall, color = fg.copy(alpha = 0.85f))
                Icon(Icons.Default.MoreVert, null, tint = fg.copy(alpha = 0.85f), modifier = Modifier.size(16.dp))
            }

            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                val previewArtSide = minOf(maxWidth * 0.96f, maxHeight * 0.94f)
                val density = LocalDensity.current
                when (style) {
                    PlayerStyle.VINYL -> {
                        val labelSize = previewArtSide * 0.67f
                        val labelBorder = (labelSize * 0.030f).coerceAtLeast(2.dp)
                        val spindleSize = (previewArtSide * 0.051f).coerceAtLeast(7.dp)
                        Box(
                            modifier = Modifier.size(previewArtSide),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(previewArtSide)
                                    .shadow(14.dp, CircleShape, clip = false),
                                contentAlignment = Alignment.Center,
                            ) {
                                Canvas(Modifier.fillMaxSize()) {
                                    val r = size.minDimension / 2f
                                    drawCircle(color = AppColors.VinylDiscRim, radius = r)
                                    drawCircle(color = AppColors.VinylDisc, radius = r * 0.96f)
                                    val grooveStroke = (r * 0.0042f).coerceAtLeast(1f)
                                    val startRing = r * 0.71f
                                    val endRing = r * 0.92f
                                    val ringCount = 6
                                    for (i in 0 until ringCount) {
                                        val ring = startRing + (endRing - startRing) * (i / (ringCount - 1f))
                                        drawCircle(
                                            color = AppColors.VinylGroove,
                                            radius = ring,
                                            style = Stroke(width = grooveStroke),
                                        )
                                    }
                                }
                                AlbumArt(
                                    song = song,
                                    version = artVersion,
                                    px = 400,
                                    modifier = Modifier
                                        .size(labelSize)
                                        .border(labelBorder, AppColors.VinylDisc, CircleShape),
                                    corner = Dimens.CircleClipRadius,
                                )
                                Box(
                                    modifier = Modifier
                                        .size(spindleSize)
                                        .clip(CircleShape)
                                        .background(AppColors.VinylDisc)
                                        .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape),
                                )
                            }
                            Canvas(Modifier.fillMaxSize()) {
                                drawProportionalTonearm(discPx = size.minDimension, swingProgress = 1f)
                            }
                        }
                    }
                    PlayerStyle.RING -> {
                        val ringScale = (previewArtSide / 256.dp).coerceAtLeast(0.55f)
                        val artSize = previewArtSide * 0.77f
                        val timeFontSize = with(density) { (previewArtSide * 0.20f).toSp() }
                        Box(
                            modifier = Modifier.size(previewArtSide),
                            contentAlignment = Alignment.Center,
                        ) {
                            AlbumArt(
                                song = song,
                                version = artVersion,
                                px = 400,
                                modifier = Modifier
                                    .size(artSize)
                                    .shadow(12.dp, CircleShape),
                                corner = Dimens.CircleClipRadius,
                            )
                            Box(
                                modifier = Modifier
                                    .size(artSize)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.24f)),
                            )
                            Canvas(Modifier.fillMaxSize()) {
                                val knobR = (5.dp * ringScale).toPx()
                                val r = (size.minDimension / 2f) - maxOf(15.dp.toPx() * ringScale, knobR * 2.4f)
                                drawCircle(Color.White.copy(alpha = 0.28f), radius = r, style = Stroke((3.dp * ringScale).toPx()))
                                drawArc(
                                    Color.White,
                                    startAngle = -90f,
                                    sweepAngle = 225f,
                                    useCenter = false,
                                    topLeft = Offset(size.width / 2f - r, size.height / 2f - r),
                                    size = Size(r * 2f, r * 2f),
                                    style = Stroke((5.dp * ringScale).toPx(), cap = StrokeCap.Round),
                                )
                                val rad = (225.0 - 90.0) * (PI / 180.0)
                                val kc = Offset(size.width / 2f + (r * cos(rad)).toFloat(), size.height / 2f + (r * sin(rad)).toFloat())
                                drawCircle(Color.White.copy(alpha = 0.24f), radius = knobR * 2.4f, center = kc)
                                drawCircle(Color.White.copy(alpha = 0.45f), radius = knobR * 1.6f, center = kc)
                                drawCircle(Color.White, radius = knobR, center = kc)
                            }
                            Text(
                                text = "1:24",
                                maxLines = 1,
                                softWrap = false,
                                style = MaterialTheme.typography.displaySmall.copy(
                                    fontSize = timeFontSize,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFeatureSettings = "tnum",
                                    shadow = Shadow(color = Color.Black.copy(alpha = 0.55f), blurRadius = 10f),
                                ),
                                color = Color.White,
                            )
                        }
                    }
                    PlayerStyle.LIGHT -> {
                        val previewCorner = (previewArtSide * (28f / 340f)).coerceIn(14.dp, 28.dp)
                        Box(
                            modifier = Modifier
                                .size(previewArtSide)
                                .shadow(12.dp, RoundedCornerShape(previewCorner))
                                .clip(RoundedCornerShape(previewCorner))
                                .border(2.dp, Color.White.copy(alpha = 0.70f), RoundedCornerShape(previewCorner)),
                        ) {
                            AlbumArt(
                                song = song,
                                version = artVersion,
                                px = 400,
                                modifier = Modifier.fillMaxSize(),
                                corner = previewCorner,
                            )
                        }
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Dimens.Space10),
            ) {
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = fg,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = song.displayArtist(),
                    style = MaterialTheme.typography.labelSmall,
                    color = fg.copy(alpha = 0.65f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val playFill = when (style) {
                    PlayerStyle.VINYL -> Color.White
                    PlayerStyle.RING -> Color.White.copy(alpha = 0.25f)
                    PlayerStyle.LIGHT -> AppColors.LightPlayerText
                }
                val playTint = when (style) {
                    PlayerStyle.VINYL -> AppColors.LightPlayerText
                    PlayerStyle.RING -> Color.White
                    PlayerStyle.LIGHT -> Color.White
                }
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(playFill)
                        .then(if (style == PlayerStyle.RING) Modifier.border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape) else Modifier),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Default.PlayArrow, null, tint = playTint, modifier = Modifier.size(22.dp))
                }
            }
        }
    }
}
