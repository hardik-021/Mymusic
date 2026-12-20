package com.example.mymusic.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lyrics
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import com.example.mymusic.EqEngine
import com.example.mymusic.LyricsStore
import com.example.mymusic.PlayerUi
import com.example.mymusic.PlayerViewModel
import com.example.mymusic.Settings
import com.example.mymusic.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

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
    val sleep by vm.sleepRemaining.collectAsState()
    val favs by vm.favorites.collectAsState()
    var pos by remember { mutableLongStateOf(0L) }
    var dragging by remember { mutableStateOf(false) }
    var drag by remember { mutableFloatStateOf(0f) }
    var showLyrics by remember { mutableStateOf(false) }
    var showEq by remember { mutableStateOf(false) }
    var showSleep by remember { mutableStateOf(false) }
    var showSpeed by remember { mutableStateOf(false) }

    LaunchedEffect(song.id) {
        while (true) {
            if (!dragging) pos = vm.positionMs()
            delay(400)
        }
    }

    val bgImage by rememberCustomBg(settings.bgVersion)
    val fancy = settings.playerBg != "plain"
    val rawPrimary = MaterialTheme.colorScheme.primary
    // Light-mode primary colors become too dark on the blurred/image dark overlay; lighten for legibility.
    val accent = if (fancy && rawPrimary.luminance() < 0.35f) lerp(rawPrimary, Color.White, 0.45f) else rawPrimary

    Surface(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize()) {
            when (settings.playerBg) {
                "blur" -> BlurredArt(song, artVersion, Modifier.fillMaxSize())
                "image" -> bgImage?.let {
                    androidx.compose.foundation.Image(it.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                }
            }
            if (fancy) Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = settings.dim.coerceIn(0.2f, 0.85f))))

            CompositionLocalProvider(LocalContentColor provides if (fancy) Color.White else MaterialTheme.colorScheme.onSurface) {
                val baseContent = LocalContentColor.current
                Column(
                    Modifier.systemBarsPadding().padding(horizontal = 24.dp).verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onClose) { Icon(Icons.Default.KeyboardArrowDown, "Close") }
                        Text("Now playing", Modifier.weight(1f), textAlign = TextAlign.Center, style = MaterialTheme.typography.titleSmall)
                        IconButton(onClick = onQueue) { Icon(Icons.AutoMirrored.Filled.QueueMusic, "Queue") }
                    }
                    Spacer(Modifier.height(8.dp))

                    if (showLyrics) {
                        LyricsPane(song, pos, accent, Modifier.fillMaxWidth().height(340.dp))
                    } else if (settings.playerStyle == "vinyl") {
                        VinylPlayer(song, artVersion, ui.isPlaying, Modifier.fillMaxWidth())
                    } else {
                        SongArt(song, artVersion, 900, Modifier.fillMaxWidth().aspectRatio(1f), corner = 24.dp)
                    }

                    Spacer(Modifier.height(20.dp))
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(song.title, style = MaterialTheme.typography.headlineSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text(song.artist, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        IconButton(onClick = { vm.toggleFavorite(song.id) }) {
                            if (song.id in favs) Icon(Icons.Default.Favorite, "Unfavorite", tint = accent)
                            else Icon(Icons.Default.FavoriteBorder, "Favorite")
                        }
                    }

                    val dur = maxOf(ui.durationMs, 1L)
                    val shownPos = if (dragging) drag.toLong() else pos.coerceAtMost(ui.durationMs.coerceAtLeast(0L))
                    Slider(
                        value = if (dragging) drag else pos.coerceAtMost(dur).toFloat(),
                        onValueChange = { dragging = true; drag = it },
                        onValueChangeFinished = { vm.seekTo(drag.toLong()); pos = drag.toLong(); dragging = false },
                        valueRange = 0f..dur.toFloat(),
                        colors = if (fancy) SliderDefaults.colors(thumbColor = accent, activeTrackColor = accent) else SliderDefaults.colors()
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(fmtTime(shownPos), style = MaterialTheme.typography.labelSmall)
                        Text(fmtTime(ui.durationMs), style = MaterialTheme.typography.labelSmall)
                    }

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = vm::toggleShuffle) {
                            Icon(Icons.Default.Shuffle, "Shuffle", tint = if (ui.shuffle) accent else baseContent.copy(alpha = 0.7f))
                        }
                        IconButton(onClick = vm::prev) { Icon(Icons.Default.SkipPrevious, "Previous", Modifier.size(36.dp)) }
                        FilledIconButton(onClick = vm::togglePlay, modifier = Modifier.size(72.dp)) {
                            Icon(if (ui.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, "Play/pause", Modifier.size(40.dp))
                        }
                        IconButton(onClick = vm::next) { Icon(Icons.Default.SkipNext, "Next", Modifier.size(36.dp)) }
                        IconButton(onClick = vm::cycleRepeat) {
                            Icon(
                                if (ui.repeat == Player.REPEAT_MODE_ONE) Icons.Default.RepeatOne else Icons.Default.Repeat, "Repeat",
                                tint = if (ui.repeat == Player.REPEAT_MODE_OFF) baseContent.copy(alpha = 0.7f) else accent
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { showLyrics = !showLyrics }) {
                            Icon(Icons.Default.Lyrics, "Lyrics", tint = if (showLyrics) accent else baseContent)
                        }
                        IconButton(onClick = { showEq = true }) { Icon(Icons.Default.Equalizer, "Equalizer") }
                        if (sleep == null) {
                            IconButton(onClick = { showSleep = true }) { Icon(Icons.Default.Timer, "Sleep timer", tint = baseContent) }
                        } else {
                            TextButton(
                                onClick = { showSleep = true },
                                colors = ButtonDefaults.textButtonColors(contentColor = accent)
                            ) {
                                Icon(Icons.Default.Timer, "Sleep timer")
                                Spacer(Modifier.width(4.dp))
                                Text(fmtTime(sleep ?: 0L))
                            }
                        }
                        IconButton(onClick = { showSpeed = true }) { Icon(Icons.Default.Speed, "Speed") }
                        IconButton(onClick = { dialogs.more(song) }) { Icon(Icons.Default.MoreVert, "More") }
                    }
                    Button(onClick = { dialogs.startCover(song) }, modifier = Modifier.fillMaxWidth()) {
                        Text("Set cover (saved in the file)")
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }

    if (showEq) EqualizerDialog { showEq = false }
    if (showSpeed) SpeedDialog(ui.speed, vm::setSpeed) { showSpeed = false }
    if (showSleep) {
        AlertDialog(
            onDismissRequest = { showSleep = false },
            title = { Text("Sleep timer") },
            text = {
                Column {
                    listOf<Pair<String, Int?>>("Off" to null, "15 minutes" to 15, "30 minutes" to 30, "45 minutes" to 45, "60 minutes" to 60)
                        .forEach { (label, mins) ->
                            TextButton(onClick = { vm.setSleepTimer(mins); showSleep = false }, modifier = Modifier.fillMaxWidth()) { Text(label) }
                        }
                }
            },
            confirmButton = {}
        )
    }
}

// ------------------------------------------------------------------ vinyl style

@Composable
private fun VinylPlayer(song: Song, artVersion: Int, playing: Boolean, modifier: Modifier = Modifier) {
    var angle by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(playing) {
        if (playing) {
            var last = androidx.compose.runtime.withFrameNanos { it }
            while (true) {
                val now = androidx.compose.runtime.withFrameNanos { it }
                angle = (angle + (now - last) / 1_000_000_000f * 36f) % 360f // one turn per 10 s
                last = now
            }
        }
    }
    val needle by animateFloatAsState(if (playing) 0f else -26f, label = "needle")
    Box(modifier.aspectRatio(1f), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize(0.92f)) {
            val r = size.minDimension / 2f
            drawCircle(Color(0xFF111111), radius = r)
            var ring = r * 0.54f
            while (ring < r * 0.97f) {
                drawCircle(Color.White.copy(alpha = 0.06f), radius = ring, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5f))
                ring += r * 0.05f
            }
        }
        SongArt(song, artVersion, 600, Modifier.fillMaxSize(0.46f).rotate(angle), corner = 400.dp)
        Canvas(Modifier.fillMaxSize()) {
            val pivot = Offset(size.width * 0.93f, size.height * 0.07f)
            rotate(degrees = needle, pivot = pivot) {
                drawLine(Color(0xFFCCCCCC), pivot, Offset(size.width * 0.66f, size.height * 0.50f), strokeWidth = 8f, cap = StrokeCap.Round)
                drawCircle(Color(0xFF999999), radius = 20f, center = pivot)
                drawCircle(Color(0xFFEEEEEE), radius = 12f, center = Offset(size.width * 0.66f, size.height * 0.50f))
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

    Column(modifier) {
        Box(Modifier.weight(1f).fillMaxWidth()) {
            when {
                !loaded.first -> Text("Loading…", Modifier.align(Alignment.Center))
                text == null -> Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("No lyrics for this song.")
                    Text("Import a .lrc or .txt file, or paste your own.", style = MaterialTheme.typography.bodySmall)
                }
                lines.isNotEmpty() -> {
                    val idx = lines.indexOfLast { it.timeMs <= posMs }
                    val listState = rememberLazyListState()
                    LaunchedEffect(idx) { if (idx >= 0) listState.animateScrollToItem((idx - 2).coerceAtLeast(0)) }
                    LazyColumn(Modifier.fillMaxSize(), state = listState) {
                        itemsIndexed(lines) { i, l ->
                            Text(
                                l.text.ifBlank { "♪" },
                                Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                textAlign = TextAlign.Center,
                                style = if (i == idx) MaterialTheme.typography.titleLarge else MaterialTheme.typography.bodyLarge,
                                fontWeight = if (i == idx) FontWeight.Bold else FontWeight.Normal,
                                color = if (i == idx) accent else LocalContentColor.current.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
                else -> Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                    Text(text.orEmpty(), Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            TextButton(onClick = { importer.launch(arrayOf("*/*")) }, colors = ButtonDefaults.textButtonColors(contentColor = accent)) { Text("Import file") }
            TextButton(onClick = { editing = true }, colors = ButtonDefaults.textButtonColors(contentColor = accent)) { Text(if (text == null) "Paste" else "Edit") }
        }
    }

    if (editing) {
        var draft by remember { mutableStateOf(text ?: "") }
        AlertDialog(
            onDismissRequest = { editing = false },
            title = { Text("Lyrics") },
            text = {
                OutlinedTextField(
                    draft, { draft = it },
                    modifier = Modifier.fillMaxWidth().height(260.dp),
                    placeholder = { Text("Plain text, or timed lines like [01:23.45] words") }
                )
            },
            confirmButton = { TextButton(onClick = { LyricsStore.save(ctx, song.id, draft); reload++; editing = false }) { Text("Save") } },
            dismissButton = { TextButton(onClick = { editing = false }) { Text("Cancel") } }
        )
    }
}

// ------------------------------------------------------------------ equalizer & speed

@Composable
fun EqualizerDialog(onDismiss: () -> Unit) {
    var enabled by remember { mutableStateOf(EqEngine.enabled) }
    var bass by remember { mutableFloatStateOf(EqEngine.bassStrength.toFloat()) }
    var virt by remember { mutableFloatStateOf(EqEngine.virtStrength.toFloat()) }
    val bands = remember { EqEngine.bands() }
    val presets = remember { EqEngine.presets() }
    val range = remember { EqEngine.levelRange() }
    val levels = remember { mutableStateListOf<Float>().apply { bands.forEach { add(it.level.toFloat()) } } }
    var presetMenu by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onDismiss) { Text("Done") } },
        title = { Text("Equalizer") },
        text = {
            if (bands.isEmpty()) {
                Text("Start playing a song first.")
            } else {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Enabled", Modifier.weight(1f))
                        Switch(enabled, { enabled = it; EqEngine.enable(it) })
                    }
                    if (presets.isNotEmpty()) {
                        Box {
                            OutlinedButton(onClick = { presetMenu = true }) { Text("Presets") }
                            androidx.compose.material3.DropdownMenu(expanded = presetMenu, onDismissRequest = { presetMenu = false }) {
                                presets.forEachIndexed { i, name ->
                                    androidx.compose.material3.DropdownMenuItem(
                                        text = { Text(name) },
                                        onClick = {
                                            EqEngine.usePreset(i)
                                            EqEngine.bands().forEachIndexed { b, band -> levels[b] = band.level.toFloat() }
                                            presetMenu = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                    bands.forEachIndexed { i, b ->
                        Text(
                            if (b.centerHz >= 1000) "${b.centerHz / 1000} kHz" else "${b.centerHz} Hz",
                            style = MaterialTheme.typography.labelMedium
                        )
                        Slider(
                            value = levels[i],
                            onValueChange = { levels[i] = it; EqEngine.setBand(b.index, it.toInt()) },
                            valueRange = range.first.toFloat()..range.second.toFloat()
                        )
                    }
                    Text("Bass boost", style = MaterialTheme.typography.labelMedium)
                    Slider(value = bass, onValueChange = { bass = it; EqEngine.setBass(it.toInt()) }, valueRange = 0f..1000f)
                    Text("Virtualizer", style = MaterialTheme.typography.labelMedium)
                    Slider(value = virt, onValueChange = { virt = it; EqEngine.setVirtualizer(it.toInt()) }, valueRange = 0f..1000f)
                }
            }
        }
    )
}

@Composable
private fun SpeedDialog(current: Float, onSet: (Float) -> Unit, onDismiss: () -> Unit) {
    var v by remember { mutableFloatStateOf(current) }
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onDismiss) { Text("Done") } },
        title = { Text("Playback speed: ${"%.2f".format(v)}×") },
        text = {
            Column {
                Slider(value = v, onValueChange = { v = (Math.round(it * 20f) / 20f); onSet(v) }, valueRange = 0.5f..2f)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    listOf(0.75f, 1f, 1.25f, 1.5f).forEach { s ->
                        TextButton(onClick = { v = s; onSet(s) }) { Text("${s}×") }
                    }
                }
            }
        }
    )
}
