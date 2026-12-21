package com.example.mymusic.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.example.mymusic.PlayerViewModel
import com.example.mymusic.computeMonthlyRecap
import com.example.mymusic.currentMonthKey
import com.example.mymusic.formatDurationBrief
import kotlinx.coroutines.delay

@Composable
fun RecapScreen(
    vm: PlayerViewModel,
    artVersion: Int,
    nav: (Screen) -> Unit,
    onBack: () -> Unit,
) {
    val months by vm.recapMonths.collectAsState()
    val history by vm.history.collectAsState()
    val monthlyTimeMs by vm.monthlyTimeMs.collectAsState()
    val songs by vm.songs.collectAsState()
    var selectedMonth by remember { mutableStateOf(currentMonthKey()) }

    LaunchedEffect(months) {
        if (selectedMonth !in months && months.isNotEmpty()) {
            selectedMonth = months.first()
        }
    }

    // Flush active playback duration on entry and periodically while viewing.
    LaunchedEffect(Unit) {
        while (true) {
            vm.flushListeningTime()
            delay(2000L)
        }
    }

    val songsById = remember(songs) { songs.associateBy { it.id } }
    val recap = remember(selectedMonth, history, monthlyTimeMs, songsById) {
        computeMonthlyRecap(selectedMonth, history, monthlyTimeMs, songsById)
    }
    val monthIdx = months.indexOf(selectedMonth).coerceAtLeast(0)

    val libraryGoal = songs.size.coerceAtLeast(1)
    val playsProgress = (recap.totalPlays / 100f).coerceIn(0f, 1f)
    val timeProgress = (recap.listenedMs / 3_600_000f).coerceIn(0f, 1f)
    val songsProgress = (recap.uniqueSongs.toFloat() / libraryGoal.toFloat()).coerceIn(0f, 1f)
    val daysProgress = (recap.activeDays / 30f).coerceIn(0f, 1f)

    Column(Modifier.fillMaxSize()) {
        TopBar("Monthly recap", onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = Dimens.ScreenHorizontal,
                end = Dimens.ScreenHorizontal,
                top = Dimens.Space4,
                bottom = LocalBottomContentPadding.current,
            ),
            verticalArrangement = Arrangement.spacedBy(Dimens.Space12),
        ) {
            item(key = "month_switcher") {
                Surface(
                    shape = AppShapes.Card,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(Dimens.BorderHairline, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = Dimens.Space6, vertical = Dimens.Space4),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        LabeledIconButton(
                            label = "Previous month",
                            onClick = { if (monthIdx + 1 < months.size) selectedMonth = months[monthIdx + 1] },
                            enabled = monthIdx + 1 < months.size,
                        ) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Previous month")
                        }
                        Text(
                            text = recap.label,
                            style = MaterialTheme.typography.titleLarge,
                        )
                        LabeledIconButton(
                            label = "Next month",
                            onClick = { if (monthIdx > 0) selectedMonth = months[monthIdx - 1] },
                            enabled = monthIdx > 0,
                        ) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Next month")
                        }
                    }
                }
            }

            item(key = "summary_grid") {
                Column(verticalArrangement = Arrangement.spacedBy(Dimens.Space12)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Dimens.Space12)) {
                        RecapRingStatCard(
                            label = "Plays",
                            value = recap.totalPlays.toString(),
                            subtitle = if (recap.totalPlays == 0) "No plays yet" else "100-play milestone",
                            progress = playsProgress,
                            icon = Icons.Default.PlayArrow,
                            modifier = Modifier.weight(1f),
                        )
                        RecapRingStatCard(
                            label = "Time listened",
                            value = formatDurationBrief(recap.listenedMs),
                            subtitle = "1h monthly goal",
                            progress = timeProgress,
                            icon = Icons.Default.Timer,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Dimens.Space12)) {
                        RecapRingStatCard(
                            label = "Songs played",
                            value = recap.uniqueSongs.toString(),
                            subtitle = "of ${songs.size} in library",
                            progress = songsProgress,
                            icon = Icons.Default.LibraryMusic,
                            modifier = Modifier.weight(1f),
                        )
                        RecapRingStatCard(
                            label = "Active days",
                            value = recap.activeDays.toString(),
                            subtitle = "of 30 days",
                            progress = daysProgress,
                            icon = Icons.Default.CalendarMonth,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            if (recap.totalPlays == 0) {
                item(key = "recap_empty") {
                    Surface(
                        shape = AppShapes.Card,
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(Dimens.BorderHairline, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(Dimens.CardPadding),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Icon(
                                imageVector = Icons.Default.BarChart,
                                contentDescription = null,
                                modifier = Modifier.size(Dimens.HeroIconSize),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(Dimens.Space8))
                            Text(
                                text = "No plays recorded for ${recap.label} yet.\nPlay some songs to build your monthly recap.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            )
                        }
                    }
                }
            } else {
                recap.topArtists.firstOrNull()?.let { lead ->
                    item(key = "top_artist_spotlight") {
                        Surface(
                            onClick = { nav(Screen.Detail("artist", lead.name)) },
                            shape = AppShapes.Card,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            border = BorderStroke(Dimens.BorderHairline, MaterialTheme.colorScheme.primary),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                Modifier.padding(horizontal = Dimens.CardPaddingCompact, vertical = Dimens.Space14),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    Modifier
                                        .size(Dimens.RecapIconBox)
                                        .clip(AppShapes.Pill)
                                        .background(MaterialTheme.colorScheme.primary),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                    )
                                }
                                Spacer(Modifier.width(Dimens.Space12))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        text = "Top artist of the month",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    Text(
                                        text = lead.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "${lead.plays} ${if (lead.plays == 1) "play" else "plays"} · ${lead.uniqueSongs} ${if (lead.uniqueSongs == 1) "song" else "songs"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }

                if (recap.topSongs.isNotEmpty()) {
                    item(key = "top_songs_hdr") {
                        SectionHeader("Top songs", horizontalPadding = Dimens.ElevationNone)
                    }
                    val topSongItems = recap.topSongs.take(10)
                    val playableList = topSongItems.mapNotNull { it.song }
                    itemsIndexed(topSongItems, key = { idx, e -> "ts_${idx}_${e.songId}" }) { idx, entry ->
                        Surface(
                            onClick = {
                                val s = entry.song ?: return@Surface
                                val playIdx = playableList.indexOfFirst { it.id == s.id }.coerceAtLeast(0)
                                vm.play(playableList, playIdx)
                            },
                            enabled = entry.song != null,
                            shape = AppShapes.SmallCard,
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(Dimens.BorderHairline, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = Dimens.Space12, vertical = Dimens.Space10),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "#${idx + 1}",
                                    modifier = Modifier.width(Dimens.RankColumnWidth),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                if (entry.song != null) {
                                    AlbumArt(entry.song, artVersion, 128, Modifier.size(Dimens.RecapSongArt), corner = Dimens.CornerSmall)
                                } else {
                                    Box(
                                        Modifier
                                            .size(Dimens.RecapSongArt)
                                            .clip(AppShapes.SmallCard)
                                            .background(MaterialTheme.colorScheme.surfaceVariant),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(Icons.Default.MusicNote, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                Spacer(Modifier.width(Dimens.Space12))
                                Column(Modifier.weight(1f)) {
                                    Text(entry.title, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyLarge)
                                    Text(
                                        text = entry.artist,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Spacer(Modifier.width(Dimens.Space8))
                                Text(
                                    text = "${entry.plays} ${if (entry.plays == 1) "play" else "plays"}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }

                if (recap.topArtists.isNotEmpty()) {
                    item(key = "top_artists_hdr") {
                        SectionHeader("Top artists", horizontalPadding = Dimens.ElevationNone)
                    }
                    itemsIndexed(recap.topArtists.take(8), key = { idx, a -> "ta_${idx}_${a.name}" }) { idx, artist ->
                        Surface(
                            onClick = { nav(Screen.Detail("artist", artist.name)) },
                            shape = AppShapes.SmallCard,
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(Dimens.BorderHairline, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = Dimens.Space12, vertical = Dimens.Space10),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "#${idx + 1}",
                                    modifier = Modifier.width(Dimens.RankColumnWidth),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Column(Modifier.weight(1f)) {
                                    Text(artist.name, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyLarge)
                                    Text(
                                        text = "${artist.uniqueSongs} ${if (artist.uniqueSongs == 1) "song" else "songs"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Text(
                                    text = "${artist.plays} ${if (artist.plays == 1) "play" else "plays"}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }

                if (recap.topAlbums.isNotEmpty()) {
                    item(key = "top_albums_hdr") {
                        SectionHeader("Top albums", horizontalPadding = Dimens.ElevationNone)
                    }
                    itemsIndexed(recap.topAlbums.take(8), key = { idx, a -> "tal_${idx}_${a.albumId}" }) { idx, album ->
                        Surface(
                            onClick = { nav(Screen.Detail("album", album.albumId.toString())) },
                            shape = AppShapes.SmallCard,
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(Dimens.BorderHairline, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = Dimens.Space12, vertical = Dimens.Space10),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "#${idx + 1}",
                                    modifier = Modifier.width(Dimens.RankColumnWidth),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Box(
                                    Modifier
                                        .size(Dimens.RecapAlbumBox)
                                        .clip(AppShapes.SmallCard)
                                        .background(MaterialTheme.colorScheme.surfaceVariant),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.Default.Album, null, modifier = Modifier.size(Dimens.MediumIconSize), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Spacer(Modifier.width(Dimens.Space12))
                                Column(Modifier.weight(1f)) {
                                    Text(album.name, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyLarge)
                                    Text(
                                        text = "${album.uniqueSongs} ${if (album.uniqueSongs == 1) "song" else "songs"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Text(
                                    text = "${album.plays} ${if (album.plays == 1) "play" else "plays"}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecapRingStatCard(
    label: String,
    value: String,
    subtitle: String,
    progress: Float,
    icon: ImageVector,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = AppShapes.Card,
        color = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(Dimens.BorderHairline, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(Dimens.CardPaddingCompact),
            verticalArrangement = Arrangement.spacedBy(Dimens.Space8),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier.size(Dimens.RecapRingSize),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(
                        progress = { progress.coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.outlineVariant,
                        strokeWidth = Dimens.RecapRingStroke,
                        strokeCap = StrokeCap.Round,
                    )
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(Dimens.MediumIconSize),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
                Text(
                    text = "${(progress.coerceIn(0f, 1f) * 100).toInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
