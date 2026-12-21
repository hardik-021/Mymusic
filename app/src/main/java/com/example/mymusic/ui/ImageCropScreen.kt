package com.example.mymusic.ui

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Full-screen edge-to-edge manual square image cropper rendered inside the main Activity window
 * so real system status/navigation bar insets always keep bottom controls above the nav bar.
 */
@Composable
fun ImageCropScreen(
    imageUri: Uri,
    title: String = "Crop cover",
    onCancel: () -> Unit,
    onSave: (ByteArray) -> Unit,
) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var baseBitmap by remember(imageUri) { mutableStateOf<Bitmap?>(null) }
    var loadFailed by remember(imageUri) { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }

    BackHandler(enabled = true) {
        if (!saving) onCancel()
    }

    LaunchedEffect(imageUri) {
        val loaded = withContext(Dispatchers.IO) {
            runCatching {
                val src = ImageDecoder.createSource(ctx.contentResolver, imageUri)
                ImageDecoder.decodeBitmap(src) { decoder, info, _ ->
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                    val longSide = max(info.size.width, info.size.height)
                    decoder.setTargetSampleSize(max(1, longSide / 1800))
                }
            }.getOrNull()
        }
        baseBitmap = loaded
        loadFailed = loaded == null
    }

    var rotationDeg by remember(imageUri) { mutableIntStateOf(0) }
    val rotatedBitmap = remember(baseBitmap, rotationDeg) {
        val bmp = baseBitmap ?: return@remember null
        if (rotationDeg == 0) bmp
        else {
            val m = Matrix().apply { postRotate(rotationDeg.toFloat()) }
            Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, m, true)
        }
    }

    var zoom by remember(imageUri, rotationDeg) { mutableFloatStateOf(1f) }
    var offsetX by remember(imageUri, rotationDeg) { mutableFloatStateOf(0f) }
    var offsetY by remember(imageUri, rotationDeg) { mutableFloatStateOf(0f) }
    var currentCropSidePx by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(Unit) { },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .displayCutoutPadding(),
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .padding(horizontal = Dimens.Space8),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LabeledIconButton(label = "Cancel", onClick = { if (!saving) onCancel() }) {
                    Icon(Icons.Default.Close, contentDescription = "Cancel", tint = Color.White)
                }
                Spacer(Modifier.width(Dimens.Space8))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    modifier = Modifier.weight(1f),
                )
                LabeledIconButton(
                    label = "Rotate",
                    onClick = { if (!saving) rotationDeg = (rotationDeg + 90) % 360 },
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.RotateRight,
                        contentDescription = "Rotate 90 degrees",
                        tint = Color.White,
                    )
                }
            }

            // Crop viewport
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clipToBounds(),
                contentAlignment = Alignment.Center,
            ) {
                val density = LocalDensity.current
                val maxW = with(density) { maxWidth.toPx() }
                val maxH = with(density) { maxHeight.toPx() }
                val cropSidePx = (min(maxW, maxH) * 0.84f).coerceAtLeast(1f)
                currentCropSidePx = cropSidePx

                val bmp = rotatedBitmap
                if (loadFailed) {
                    Text(
                        text = "Couldn't open that picture. Try another one.",
                        color = Color.White.copy(alpha = 0.8f),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                } else if (bmp == null) {
                    CircularProgressIndicator(color = AppColors.DarkTurquoisePrimary)
                } else {
                    val imgW = bmp.width.toFloat()
                    val imgH = bmp.height.toFloat()
                    val minScale = max(cropSidePx / imgW, cropSidePx / imgH)

                    fun clampOffsets(rawX: Float, rawY: Float, z: Float): Pair<Float, Float> {
                        val s = minScale * z
                        val maxDx = ((imgW * s - cropSidePx) / 2f).coerceAtLeast(0f)
                        val maxDy = ((imgH * s - cropSidePx) / 2f).coerceAtLeast(0f)
                        return rawX.coerceIn(-maxDx, maxDx) to rawY.coerceIn(-maxDy, maxDy)
                    }

                    val imageBitmap = remember(bmp) { bmp.asImageBitmap() }
                    val accent = AppColors.DarkTurquoisePrimary

                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(bmp, cropSidePx) {
                                detectTransformGestures { _, pan, zoomChange, _ ->
                                    val nextZoom = (zoom * zoomChange).coerceIn(1f, 5f)
                                    val (nx, ny) = clampOffsets(offsetX + pan.x, offsetY + pan.y, nextZoom)
                                    zoom = nextZoom
                                    offsetX = nx
                                    offsetY = ny
                                }
                            },
                    ) {
                        val totalScale = minScale * zoom
                        val drawW = imgW * totalScale
                        val drawH = imgH * totalScale
                        val left = size.width / 2f - drawW / 2f + offsetX
                        val top = size.height / 2f - drawH / 2f + offsetY
                        drawImage(
                            image = imageBitmap,
                            dstOffset = IntOffset(left.roundToInt(), top.roundToInt()),
                            dstSize = IntSize(drawW.roundToInt().coerceAtLeast(1), drawH.roundToInt().coerceAtLeast(1)),
                        )

                        // Dim ONLY the four bands outside the crop square (never covers the image inside)
                        val sqLeft = (size.width - cropSidePx) / 2f
                        val sqTop = (size.height - cropSidePx) / 2f
                        val sqRight = sqLeft + cropSidePx
                        val sqBottom = sqTop + cropSidePx
                        val scrim = Color.Black.copy(alpha = 0.62f)
                        if (sqTop > 0f) {
                            drawRect(color = scrim, topLeft = Offset.Zero, size = Size(size.width, sqTop))
                        }
                        if (sqBottom < size.height) {
                            drawRect(color = scrim, topLeft = Offset(0f, sqBottom), size = Size(size.width, size.height - sqBottom))
                        }
                        if (sqLeft > 0f) {
                            drawRect(color = scrim, topLeft = Offset(0f, sqTop), size = Size(sqLeft, cropSidePx))
                        }
                        if (sqRight < size.width) {
                            drawRect(color = scrim, topLeft = Offset(sqRight, sqTop), size = Size(size.width - sqRight, cropSidePx))
                        }

                        // Grid + square frame
                        drawRect(
                            color = Color.White.copy(alpha = 0.85f),
                            topLeft = Offset(sqLeft, sqTop),
                            size = Size(cropSidePx, cropSidePx),
                            style = Stroke(width = 1.5.dp.toPx()),
                        )
                        val third = cropSidePx / 3f
                        for (i in 1..2) {
                            drawLine(
                                color = Color.White.copy(alpha = 0.22f),
                                start = Offset(sqLeft + third * i, sqTop),
                                end = Offset(sqLeft + third * i, sqBottom),
                                strokeWidth = 1.dp.toPx(),
                            )
                            drawLine(
                                color = Color.White.copy(alpha = 0.22f),
                                start = Offset(sqLeft, sqTop + third * i),
                                end = Offset(sqRight, sqTop + third * i),
                                strokeWidth = 1.dp.toPx(),
                            )
                        }
                        // Corner accent ticks
                        val cornerLen = 22.dp.toPx()
                        val cornerStroke = 3.dp.toPx()
                        val corners = listOf(
                            Offset(sqLeft, sqTop) to Pair(Offset(cornerLen, 0f), Offset(0f, cornerLen)),
                            Offset(sqRight, sqTop) to Pair(Offset(-cornerLen, 0f), Offset(0f, cornerLen)),
                            Offset(sqLeft, sqBottom) to Pair(Offset(cornerLen, 0f), Offset(0f, -cornerLen)),
                            Offset(sqRight, sqBottom) to Pair(Offset(-cornerLen, 0f), Offset(0f, -cornerLen)),
                        )
                        corners.forEach { (pt, dirs) ->
                            drawLine(accent, pt, pt + dirs.first, strokeWidth = cornerStroke)
                            drawLine(accent, pt, pt + dirs.second, strokeWidth = cornerStroke)
                        }
                    }
                }
            }

            // Bottom Cancel / Save controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.ScreenHorizontal, vertical = Dimens.Space14),
                horizontalArrangement = Arrangement.spacedBy(Dimens.Space12, Alignment.End),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Drag & pinch to zoom",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.72f),
                    modifier = Modifier.weight(1f),
                )
                TextButton(
                    onClick = { if (!saving) onCancel() },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text("Cancel", color = Color.White)
                }
                PillButton(
                    onClick = {
                        val bmp = rotatedBitmap ?: return@PillButton
                        if (saving || currentCropSidePx <= 0f) return@PillButton
                        saving = true
                        val curZoom = zoom
                        val curDx = offsetX
                        val curDy = offsetY
                        val sidePx = currentCropSidePx
                        scope.launch {
                            val bytes = withContext(Dispatchers.IO) {
                                exportSquareCrop(bmp, sidePx, curZoom, curDx, curDy)
                            }
                            saving = false
                            onSave(bytes)
                        }
                    },
                    text = if (saving) "Saving…" else "Save",
                    enabled = rotatedBitmap != null && !saving,
                )
            }
        }
    }
}

private fun exportSquareCrop(
    rotatedBitmap: Bitmap,
    cropSidePx: Float,
    zoom: Float,
    offsetX: Float,
    offsetY: Float,
    outputSize: Int = 1000,
): ByteArray {
    val imgW = rotatedBitmap.width.toFloat()
    val imgH = rotatedBitmap.height.toFloat()
    val minScale = max(cropSidePx / imgW, cropSidePx / imgH)
    val totalScale = minScale * zoom

    val srcSide = cropSidePx / totalScale
    val maxSide = min(rotatedBitmap.width, rotatedBitmap.height).coerceAtLeast(1)
    val srcSidePx = srcSide.roundToInt().coerceIn(1, maxSide)
    val srcLeftPx = (imgW / 2f + (-cropSidePx / 2f - offsetX) / totalScale)
        .roundToInt()
        .coerceIn(0, (rotatedBitmap.width - srcSidePx).coerceAtLeast(0))
    val srcTopPx = (imgH / 2f + (-cropSidePx / 2f - offsetY) / totalScale)
        .roundToInt()
        .coerceIn(0, (rotatedBitmap.height - srcSidePx).coerceAtLeast(0))

    val targetSide = min(outputSize, srcSidePx.coerceAtLeast(256))
    val out = Bitmap.createBitmap(targetSide, targetSide, Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(out)
    val srcRect = Rect(srcLeftPx, srcTopPx, srcLeftPx + srcSidePx, srcTopPx + srcSidePx)
    val dstRect = RectF(0f, 0f, targetSide.toFloat(), targetSide.toFloat())
    canvas.drawBitmap(rotatedBitmap, srcRect, dstRect, Paint(Paint.FILTER_BITMAP_FLAG))
    return ByteArrayOutputStream().also { out.compress(Bitmap.CompressFormat.JPEG, 92, it) }.toByteArray()
}
