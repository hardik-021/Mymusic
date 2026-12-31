package com.example.mymusic.ui

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.media.MediaMetadataRetriever
import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.mymusic.EqEngine
import com.example.mymusic.PlayerViewModel
import com.example.mymusic.Settings
import com.example.mymusic.SleepTimerState
import com.example.mymusic.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NowPlayingMoreSheet(
    song: Song,
    artVersion: Int,
    speed: Float,
    sleepState: SleepTimerState,
    settings: Settings,
    eqPreset: String,
    eqEnabled: Boolean,
    vm: PlayerViewModel,
    dialogs: DialogState,
    onRestart: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    onOpenSpeed: () -> Unit,
    onGoToAlbum: (Long) -> Unit,
    onHideSong: (Song) -> Unit,
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit,
) {
    val ctx = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val sheetShape = RoundedCornerShape(topStart = Dimens.CornerLarge, topEnd = Dimens.CornerLarge)

    var bitrateKbps by remember(song.id) { mutableStateOf<Int?>(null) }
    LaunchedEffect(song.id) {
        bitrateKbps = withContext(Dispatchers.IO) {
            val r = MediaMetadataRetriever()
            try {
                r.setDataSource(ctx, song.uri)
                r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_BITRATE)
                    ?.toLongOrNull()
                    ?.let { if (it > 0L) (it / 1000L).toInt() else null }
            } catch (_: Exception) {
                null
            } finally {
                runCatching { r.release() }
            }
        }
    }

    var showDeleteConfirm by remember { mutableStateOf(false) }
    var pendingHighBoostPct by remember { mutableStateOf<Int?>(null) }
    var boostPct by remember { mutableIntStateOf(EqEngine.loudnessBoostPct) }

    // Volume bound to AudioManager.STREAM_MUSIC + hardware button sync
    val audioManager = remember { ctx.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    val maxVolume = remember(audioManager) { audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1) }
    var currentVolume by remember { mutableIntStateOf(audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)) }
    var isMuted by remember { mutableStateOf(audioManager.isStreamMute(AudioManager.STREAM_MUSIC) || currentVolume == 0) }
    var lastNonZeroVolume by remember { mutableIntStateOf(currentVolume.coerceAtLeast(1)) }

    DisposableEffect(audioManager) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                val vol = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
                val muted = audioManager.isStreamMute(AudioManager.STREAM_MUSIC) || vol == 0
                currentVolume = vol
                isMuted = muted
                if (vol > 0) lastNonZeroVolume = vol
            }
        }
        val filter = IntentFilter().apply {
            addAction("android.media.VOLUME_CHANGED_ACTION")
            addAction("android.media.STREAM_MUTE_CHANGED_ACTION")
        }
        ContextCompat.registerReceiver(ctx, receiver, filter, ContextCompat.RECEIVER_EXPORTED)
        onDispose { runCatching { ctx.unregisterReceiver(receiver) } }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = sheetShape,
        containerColor = Color.Transparent,
        contentColor = Color.White,
        scrimColor = Color.Black.copy(alpha = 0.56f),
        dragHandle = null,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(sheetShape)
                .background(
                    Brush.verticalGradient(
                        listOf(AppColors.GlassSheetTop, AppColors.GlassSheetBottom),
                    ),
                )
                .border(
                    BorderStroke(Dimens.BorderHairline, Color.White.copy(alpha = 0.14f)),
                    sheetShape,
                )
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.Space18, vertical = Dimens.Space12),
        ) {
            // Drag handle
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = Dimens.Space12)
                    .size(width = 40.dp, height = Dimens.DragHandleHeight)
                    .clip(AppShapes.Pill)
                    .background(Color.White.copy(alpha = 0.30f)),
            )

            // 1. Header: 48dp art, title, Artist • duration • bitrate, Info, Restart
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = Dimens.Space12),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AlbumArt(
                    song = song,
                    version = artVersion,
                    px = 144,
                    modifier = Modifier.size(Dimens.SearchThumbSize),
                    corner = 12.dp,
                )
                Spacer(Modifier.width(Dimens.Space12))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = song.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    val metaText = buildString {
                        append(song.displayArtist())
                        append(" • ")
                        append(fmtTime(song.durationMs))
                        bitrateKbps?.let { append(" • $it kbps") }
                    }
                    Text(
                        text = metaText,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.65f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(
                    onClick = {
                        onDismiss()
                        dialogs.info = song
                    },
                ) {
                    Icon(Icons.Default.Info, "Song info", tint = Color.White.copy(alpha = 0.85f))
                }
                IconButton(
                    onClick = {
                        onRestart()
                        onDismiss()
                    },
                ) {
                    Icon(Icons.Default.Replay, "Restart song", tint = Color.White.copy(alpha = 0.85f))
                }
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
            Spacer(Modifier.height(Dimens.Space14))

            // 2. 3x2 Action Grid
            Column(verticalArrangement = Arrangement.spacedBy(Dimens.Space10)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Dimens.Space10),
                ) {
                    GlassGridAction(
                        icon = Icons.Default.NotificationsActive,
                        label = "Set as ringtone",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onDismiss()
                            dialogs.triggerRingtone(song)
                        },
                    )
                    GlassGridAction(
                        icon = Icons.Default.Image,
                        label = "Change cover",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onDismiss()
                            dialogs.startCover(song)
                        },
                    )
                    GlassGridAction(
                        icon = Icons.Default.Edit,
                        label = "Edit tags",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onDismiss()
                            dialogs.tagEdit = song
                        },
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Dimens.Space10),
                ) {
                    GlassGridAction(
                        icon = Icons.Default.Album,
                        label = "Go to album",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onDismiss()
                            onGoToAlbum(song.albumId)
                        },
                    )
                    GlassGridAction(
                        icon = Icons.Default.VisibilityOff,
                        label = "Hide song",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onDismiss()
                            onHideSong(song)
                        },
                    )
                    GlassGridAction(
                        icon = Icons.Default.Delete,
                        label = "Delete",
                        modifier = Modifier.weight(1f),
                        onClick = { showDeleteConfirm = true },
                    )
                }
            }

            Spacer(Modifier.height(Dimens.Space14))
            HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
            Spacer(Modifier.height(Dimens.Space4))

            // 3. Rows
            GlassMenuRow(
                icon = Icons.AutoMirrored.Filled.PlaylistAdd,
                label = "Add to playlist",
                onClick = {
                    onDismiss()
                    dialogs.addTo = listOf(song)
                },
            )
            GlassMenuRow(
                icon = Icons.Default.Bedtime,
                label = "Sleep timer",
                trailingValue = when {
                    !sleepState.active -> "Off"
                    sleepState.stopAtSongEnd -> sleepState.remainingMs?.let { "Song end • ${fmtTime(it)}" } ?: "Song end"
                    else -> sleepState.remainingMs?.let(::fmtTime) ?: "On"
                },
                onClick = {
                    onDismiss()
                    onOpenSleepTimer()
                },
            )
            GlassMenuRow(
                icon = Icons.Default.Speed,
                label = "Speed",
                trailingValue = "${"%.2f".format(speed)}×",
                onClick = {
                    onDismiss()
                    onOpenSpeed()
                },
            )
            GlassMenuRow(
                icon = Icons.Default.Equalizer,
                label = "Playback settings",
                trailingValue = if (eqEnabled) eqPreset else "$eqPreset (Off)",
                onClick = {
                    onDismiss()
                    onOpenEqualizer()
                },
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clip(AppShapes.SmallCard)
                    .clickable {
                        vm.updateSettings { it.copy(keepScreenOn = !it.keepScreenOn) }
                    }
                    .padding(horizontal = Dimens.Space10, vertical = Dimens.Space6),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Default.LightMode,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.80f),
                    modifier = Modifier.size(Dimens.MediumIconSize),
                )
                Spacer(Modifier.width(Dimens.Space12))
                Text(
                    text = "Keep screen on",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = Color.White,
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = settings.keepScreenOn,
                    onCheckedChange = { next -> vm.updateSettings { it.copy(keepScreenOn = next) } },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = AppColors.DarkTurquoiseOnPrimary,
                        checkedTrackColor = AppColors.DarkTurquoisePrimary,
                    ),
                )
            }
            GlassMenuRow(
                icon = Icons.Default.Settings,
                label = "Settings",
                onClick = {
                    onDismiss()
                    onOpenSettings()
                },
            )

            Spacer(Modifier.height(Dimens.Space8))
            HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
            Spacer(Modifier.height(Dimens.Space10))

            // 4. Volume AppSlider + Mute icon + Boost Pills
            val displayVolPct = if (isMuted) 0 else ((currentVolume.toFloat() / maxVolume.toFloat()) * 100f).roundToInt()
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimens.Space8),
            ) {
                IconButton(
                    onClick = {
                        if (isMuted) {
                            audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_UNMUTE, 0)
                            val target = lastNonZeroVolume.coerceIn(1, maxVolume)
                            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
                            currentVolume = target
                            isMuted = false
                        } else {
                            if (currentVolume > 0) lastNonZeroVolume = currentVolume
                            audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_MUTE, 0)
                            currentVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
                            isMuted = true
                        }
                    },
                ) {
                    Icon(
                        imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = if (isMuted) "Unmute volume" else "Mute volume",
                        tint = AppColors.DarkTurquoisePrimary,
                    )
                }
                AppSlider(
                    value = if (isMuted) 0f else currentVolume.toFloat(),
                    onValueChange = { raw ->
                        val next = raw.roundToInt().coerceIn(0, maxVolume)
                        if (isMuted && next > 0) {
                            audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_UNMUTE, 0)
                        }
                        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, next, 0)
                        currentVolume = next
                        isMuted = next == 0
                        if (next > 0) lastNonZeroVolume = next
                    },
                    valueRange = 0f..maxVolume.toFloat(),
                    steps = (maxVolume - 1).coerceAtLeast(0),
                    accentColor = AppColors.DarkTurquoisePrimary,
                    bubbleTextColor = AppColors.DarkTurquoiseOnPrimary,
                    label = "Music volume",
                    formatValue = { "${((it / maxVolume.toFloat()) * 100f).roundToInt()}%" },
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "$displayVolPct%",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    modifier = Modifier.width(42.dp),
                    textAlign = TextAlign.End,
                )
            }

            Spacer(Modifier.height(Dimens.Space8))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Dimens.Space8),
            ) {
                listOf(125, 150, 175, 200).forEach { pct ->
                    val active = boostPct == pct
                    Surface(
                        onClick = {
                            if (active) {
                                EqEngine.setLoudnessBoost(100)
                                boostPct = 100
                                vm.notify("Volume boost off")
                            } else if (pct >= 150 && !EqEngine.boostWarningAck) {
                                pendingHighBoostPct = pct
                            } else {
                                EqEngine.setLoudnessBoost(pct)
                                boostPct = pct
                                vm.notify("Volume boost: $pct%")
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = if (active) AppColors.DarkTurquoisePrimary else AppColors.GlassTileSurface,
                        contentColor = if (active) AppColors.DarkTurquoiseOnPrimary else Color.White,
                        border = BorderStroke(
                            Dimens.BorderHairline,
                            if (active) AppColors.DarkTurquoisePrimary else Color.White.copy(alpha = 0.14f),
                        ),
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = Dimens.Space10)) {
                            Text(
                                text = "$pct%",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(Dimens.Space8))
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            shape = AppShapes.Card,
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            title = { Text("Delete song?", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    text = "Delete \"${song.title}\" from your device? It will also be removed from your queue and library.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDismiss()
                        vm.requestDelete(listOf(song))
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            },
        )
    }

    pendingHighBoostPct?.let { targetPct ->
        AlertDialog(
            onDismissRequest = { pendingHighBoostPct = null },
            shape = AppShapes.Card,
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            icon = {
                Icon(Icons.Default.Warning, null, tint = MaterialTheme.colorScheme.error)
            },
            title = { Text("High volume boost", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    text = "Boosting volume to $targetPct% or higher may distort audio or damage speakers and hearing. Use with care.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                PillButton(
                    onClick = {
                        EqEngine.markBoostWarningAcknowledged()
                        EqEngine.setLoudnessBoost(targetPct)
                        boostPct = targetPct
                        pendingHighBoostPct = null
                        vm.notify("Volume boost: $targetPct%")
                    },
                    text = "Enable",
                )
            },
            dismissButton = {
                TextButton(onClick = { pendingHighBoostPct = null }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun GlassGridAction(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 68.dp),
        shape = AppShapes.SmallCard,
        color = AppColors.GlassTileSurface,
        contentColor = Color.White,
        border = BorderStroke(Dimens.BorderHairline, AppColors.GlassTileBorder),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = Dimens.Space6, vertical = Dimens.Space10),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(Dimens.MediumIconSize))
            Spacer(Modifier.height(Dimens.Space6))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.92f),
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun GlassMenuRow(
    icon: ImageVector,
    label: String,
    trailingValue: String? = null,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(AppShapes.SmallCard)
            .clickable(onClick = onClick)
            .padding(horizontal = Dimens.Space10, vertical = Dimens.Space10),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.80f),
            modifier = Modifier.size(Dimens.MediumIconSize),
        )
        Spacer(Modifier.width(Dimens.Space12))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = Color.White,
            modifier = Modifier.weight(1f),
        )
        if (trailingValue != null) {
            Spacer(Modifier.width(Dimens.Space8))
            Text(
                text = trailingValue,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = AppColors.DarkTurquoiseSoft,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
