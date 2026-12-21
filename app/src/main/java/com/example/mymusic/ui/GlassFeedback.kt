package com.example.mymusic.ui

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Stable
class ButtonLabelController {
    var activeLabel by mutableStateOf<String?>(null)
        private set
    var anchorBounds by mutableStateOf<Rect?>(null)
        private set
    var triggerSeq by mutableIntStateOf(0)
        private set

    fun show(label: String, bounds: Rect?) {
        if (label.isBlank() || bounds == null) return
        activeLabel = label
        anchorBounds = bounds
        triggerSeq++
    }

    fun clear() {
        activeLabel = null
        anchorBounds = null
    }
}

val LocalButtonLabelController = compositionLocalOf<ButtonLabelController?> { null }

/** Tracks a button's root bounds and returns a modifier + trigger callback that shows the 1s glass label. */
@Composable
fun rememberButtonLabelAnchor(label: String): Pair<Modifier, () -> Unit> {
    val controller = LocalButtonLabelController.current
    var bounds by remember { mutableStateOf<Rect?>(null) }
    val mod = Modifier.onGloballyPositioned { coords ->
        if (coords.isAttached) bounds = coords.boundsInRoot()
    }
    val trigger: () -> Unit = {
        controller?.show(label, bounds)
    }
    return mod to trigger
}

/** Icon-only button with guaranteed >= 48dp touch area and 1-second glassmorphism name label on tap. */
@Composable
fun LabeledIconButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: IconButtonColors = IconButtonDefaults.iconButtonColors(),
    content: @Composable () -> Unit,
) {
    val (anchorMod, showLabel) = rememberButtonLabelAnchor(label)
    IconButton(
        onClick = {
            showLabel()
            onClick()
        },
        modifier = modifier
            .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
            .then(anchorMod),
        enabled = enabled,
        colors = colors,
        content = content,
    )
}

/** Glassmorphism container surface with API 31+ blur backdrop and translucent fallback below API 31. */
@Composable
fun GlassContainer(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(20.dp),
    border: BorderStroke = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f)),
    content: @Composable () -> Unit,
) {
    val glassShape = shape
    val fillBrush = Brush.verticalGradient(
        listOf(
            Color(0xBB1F2A3A),
            Color(0xCC141C27),
        ),
    )
    Box(
        modifier = modifier
            .shadow(10.dp, glassShape, clip = false)
            .clip(glassShape)
            .border(border, glassShape),
    ) {
        val backdropModifier = Modifier
            .matchParentSize()
            .background(
                if (Build.VERSION.SDK_INT >= 31) {
                    Brush.verticalGradient(listOf(Color(0x9C1F2B3C), Color(0xB3131B26)))
                } else {
                    fillBrush
                },
            )
        if (Build.VERSION.SDK_INT >= 31) {
            Box(backdropModifier.blur(18.dp))
        } else {
            Box(backdropModifier)
        }
        content()
    }
}

/** In-app glassmorphism notice overlay anchored near the top so play controls are never covered. */
@Composable
fun GlassNoticeHost(
    hostState: SnackbarHostState,
    inNowPlaying: Boolean,
    modifier: Modifier = Modifier,
) {
    SnackbarHost(
        hostState = hostState,
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(
                top = if (inNowPlaying) 74.dp else 62.dp,
                start = Dimens.ScreenHorizontal,
                end = Dimens.ScreenHorizontal,
            ),
    ) { data ->
        GlassNoticeCard(data)
    }
}

@Composable
private fun GlassNoticeCard(data: SnackbarData) {
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        GlassContainer(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .height(IntrinsicSize.Min),
            shape = RoundedCornerShape(20.dp),
        ) {
            Row(
                modifier = Modifier
                    .padding(
                        start = Dimens.Space16,
                        end = if (data.visuals.actionLabel != null) Dimens.Space8 else Dimens.Space16,
                        top = Dimens.Space10,
                        bottom = Dimens.Space10,
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = data.visuals.message,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = Color.White,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                data.visuals.actionLabel?.let { label ->
                    Spacer(Modifier.width(Dimens.Space8))
                    TextButton(
                        onClick = { data.performAction() },
                        contentPadding = PaddingValues(horizontal = Dimens.Space10, vertical = 4.dp),
                    ) {
                        Text(
                            text = label,
                            color = AppColors.DarkTurquoisePrimary,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        )
                    }
                }
            }
        }
    }
}

/** Root-level non-blocking glassmorphism tooltip pill shown for 1s above (or below) tapped icon buttons. */
@Composable
fun ButtonLabelOverlay(controller: ButtonLabelController) {
    val label = controller.activeLabel
    val anchor = controller.anchorBounds
    val seq = controller.triggerSeq

    LaunchedEffect(seq) {
        if (seq > 0 && controller.activeLabel != null) {
            delay(1000L)
            controller.clear()
        }
    }

    var rootSize by remember { mutableStateOf(IntSize.Zero) }
    var pillSize by remember { mutableStateOf(IntSize.Zero) }
    val density = LocalDensity.current
    val statusTopPx = WindowInsets.statusBars.getTop(density)
    val padPx = with(density) { 10.dp.roundToPx() }
    val gapPx = with(density) { 8.dp.roundToPx() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onSizeChanged { rootSize = it },
    ) {
        AnimatedVisibility(
            visible = label != null && anchor != null,
            enter = fadeIn() + scaleIn(initialScale = 0.92f),
            exit = fadeOut() + scaleOut(targetScale = 0.94f),
        ) {
            if (label != null && anchor != null) {
                val w = pillSize.width
                val h = pillSize.height
                val x = if (rootSize.width > 0 && w > 0) {
                    (anchor.center.x - w / 2f).roundToInt().coerceIn(padPx, (rootSize.width - w - padPx).coerceAtLeast(padPx))
                } else {
                    padPx
                }
                val minTop = statusTopPx + padPx
                val aboveY = (anchor.top - h - gapPx).roundToInt()
                val y = if (aboveY >= minTop) {
                    aboveY
                } else {
                    val belowY = (anchor.bottom + gapPx).roundToInt()
                    if (rootSize.height > 0 && h > 0) {
                        belowY.coerceAtMost((rootSize.height - h - padPx).coerceAtLeast(minTop))
                    } else {
                        belowY
                    }
                }

                GlassContainer(
                    modifier = Modifier
                        .offset { IntOffset(x, y) }
                        .onSizeChanged { pillSize = it },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
        }
    }
}
