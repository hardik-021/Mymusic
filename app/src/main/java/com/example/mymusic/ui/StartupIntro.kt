package com.example.mymusic.ui

import android.animation.ValueAnimator
import android.content.Context
import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mymusic.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

fun isReduceMotionEnabled(ctx: Context): Boolean {
    val scale = runCatching {
        Settings.Global.getFloat(ctx.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
    }.getOrDefault(1f)
    return scale <= 0f || !ValueAnimator.areAnimatorsEnabled()
}

@Composable
fun ColdStartIntro(
    splashExited: Boolean,
    onFinish: () -> Unit,
) {
    val logoScale = remember { Animatable(0.6f) }
    val logoAlpha = remember { Animatable(0f) }
    val ring1Progress = remember { Animatable(0f) }
    val ring2Progress = remember { Animatable(0f) }
    val barsAlpha = remember { Animatable(0f) }
    val titleAlpha = remember { Animatable(0f) }
    val titleOffsetDp = remember { Animatable(12f) }
    val creditAlpha = remember { Animatable(0f) }

    val eqTransition = rememberInfiniteTransition(label = "introEq")
    val bar1 by eqTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(260, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "eqBar1",
    )
    val bar2 by eqTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 0.30f,
        animationSpec = infiniteRepeatable(tween(310, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "eqBar2",
    )
    val bar3 by eqTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(tween(240, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "eqBar3",
    )

    LaunchedEffect(Unit) {
        // Wait until Compose commits its first frame, then wait for system splash exit
        // (with an 800ms post-frame fallback in case the launcher omits the exit callback).
        withFrameNanos { }
        withTimeoutOrNull(800L) {
            snapshotFlow { splashExited }.first { it }
        }

        // Hard cap: never let the visible Compose intro last longer than 1.5 s
        launch {
            delay(1500L)
            onFinish()
        }

        // (a) Logo circle springs in from 60% -> 100% with small overshoot
        launch { logoAlpha.animateTo(1f, tween(140)) }
        launch {
            logoScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            )
        }

        // (b) Two turquoise ripple rings expand and fade behind the logo
        launch {
            delay(40L)
            ring1Progress.animateTo(1f, tween(820, easing = FastOutSlowInEasing))
        }
        launch {
            delay(250L)
            ring2Progress.animateTo(1f, tween(820, easing = FastOutSlowInEasing))
        }

        // (c) Three equalizer bars appear under the logo
        launch {
            delay(100L)
            barsAlpha.animateTo(1f, tween(180))
        }

        // (d) "MyMusic" fades in and slides up 12dp
        launch {
            delay(130L)
            titleAlpha.animateTo(1f, tween(340))
        }
        launch {
            delay(130L)
            titleOffsetDp.animateTo(0f, tween(360, easing = FastOutSlowInEasing))
        }
        // Bottom credit fades in over 300ms starting at 200ms
        launch {
            delay(200L)
            creditAlpha.animateTo(1f, tween(300))
        }

        // (e) Hold ~1.05s + 250ms crossfade out = ~1.3s total
        delay(1050L)
        onFinish()
    }

    val ringColor = AppColors.DarkTurquoisePrimary
    val barColor = AppColors.DarkTurquoisePrimary
    val barHighlight = AppColors.DarkTurquoiseSoft

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.DarkBackground)
            .semantics { contentDescription = "MyMusic startup animation, tap to skip" }
            .pointerInput(Unit) { detectTapGestures { onFinish() } },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier.size(220.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val baseRadius = 56.dp.toPx()
                    val strokePx = 2.5.dp.toPx()
                    listOf(ring1Progress.value to 0.55f, ring2Progress.value to 0.42f).forEach { (p, peakAlpha) ->
                        if (p > 0f && p < 1f) {
                            val r = baseRadius * (1f + 0.9f * p)
                            val a = peakAlpha * (1f - p)
                            drawCircle(
                                color = ringColor.copy(alpha = a),
                                radius = r,
                                center = center,
                                style = Stroke(width = strokePx),
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .size(112.dp)
                        .scale(logoScale.value)
                        .alpha(logoAlpha.value)
                        .clip(CircleShape)
                        .background(AppColors.LogoCircleBackground),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_brand_logo),
                        contentDescription = "MyMusic logo",
                        modifier = Modifier.size(80.dp),
                        contentScale = ContentScale.Fit,
                    )
                }
            }

            Spacer(Modifier.height(4.dp))

            // (c) Three small dancing equalizer bars under the logo
            Canvas(
                modifier = Modifier
                    .width(28.dp)
                    .height(22.dp)
                    .alpha(barsAlpha.value),
            ) {
                val barWidth = 5.dp.toPx()
                val gap = (size.width - barWidth * 3f) / 2f
                val corner = CornerRadius(barWidth / 2f, barWidth / 2f)
                val fractions = listOf(bar1, bar2, bar3)
                fractions.forEachIndexed { idx, frac ->
                    val h = (size.height * frac).coerceAtLeast(barWidth)
                    val x = idx * (barWidth + gap)
                    val y = size.height - h
                    drawRoundRect(
                        color = if (idx == 1) barHighlight else barColor,
                        topLeft = Offset(x, y),
                        size = Size(barWidth, h),
                        cornerRadius = corner,
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // (d) "MyMusic" fades in and slides up 12dp
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.3).sp,
                ),
                color = Color.White,
                modifier = Modifier
                    .offset { IntOffset(0, titleOffsetDp.value.dp.roundToPx()) }
                    .alpha(titleAlpha.value),
            )
        }

        Text(
            text = stringResource(R.string.created_by_credit),
            fontSize = 13.sp,
            letterSpacing = 0.5.sp,
            color = Color.White.copy(alpha = 0.70f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 32.dp)
                .alpha(creditAlpha.value),
        )
    }
}
