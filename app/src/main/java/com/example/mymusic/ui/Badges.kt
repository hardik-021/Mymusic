package com.example.mymusic.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.text.style.TextOverflow
import com.example.mymusic.BadgeProgress
import com.example.mymusic.PlayerViewModel
import com.example.mymusic.formatBadgeDate

private fun badgeIcon(id: String): ImageVector = when (id) {
    "first_note" -> Icons.Default.MusicNote
    "on_repeat" -> Icons.Default.Repeat
    "dedicated", "century" -> Icons.Default.EmojiEvents
    "explorer" -> Icons.Default.Explore
    "crate_digger" -> Icons.Default.LibraryMusic
    "artist_fan" -> Icons.Default.Person
    "warming_up", "hour_club" -> Icons.Default.Timer
    "collector" -> Icons.Default.Favorite
    "curator" -> Icons.AutoMirrored.Filled.QueueMusic
    "steady_rhythm" -> Icons.Default.CalendarMonth
    "night_owl" -> Icons.Default.NightsStay
    else -> Icons.Default.Album
}

@Composable
fun BadgesScreen(vm: PlayerViewModel, onBack: () -> Unit) {
    val badges by vm.badges.collectAsState()
    var filter by remember { mutableStateOf("all") } // all | unlocked | progress

    LaunchedEffect(Unit) { vm.flushListeningTime() }

    val unlockedCount = badges.count { it.unlocked }
    val totalCount = badges.size
    val overallProgress = if (totalCount == 0) 0f else unlockedCount.toFloat() / totalCount.toFloat()
    val shown = when (filter) {
        "unlocked" -> badges.filter { it.unlocked }
        "progress" -> badges.filter { !it.unlocked }
        else -> badges
    }

    Column(Modifier.fillMaxSize()) {
        TopBar("Listening badges", onBack)
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = Dimens.GridMinCellWidth),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = Dimens.ScreenHorizontal,
                end = Dimens.ScreenHorizontal,
                top = Dimens.Space4,
                bottom = LocalBottomContentPadding.current,
            ),
            horizontalArrangement = Arrangement.spacedBy(Dimens.Space12),
            verticalArrangement = Arrangement.spacedBy(Dimens.Space12),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }, key = "badges_summary") {
                Surface(
                    shape = AppShapes.Card,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    border = BorderStroke(Dimens.BorderHairline, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(Dimens.CardPaddingMedium)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(Dimens.BadgeRingSize),
                                contentAlignment = Alignment.Center,
                            ) {
                                CircularProgressIndicator(
                                    progress = { overallProgress },
                                    modifier = Modifier.fillMaxSize(),
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.outlineVariant,
                                    strokeWidth = Dimens.BadgeRingStroke,
                                    strokeCap = StrokeCap.Round,
                                )
                                Icon(
                                    imageVector = Icons.Default.EmojiEvents,
                                    contentDescription = null,
                                    modifier = Modifier.size(Dimens.BadgeIconSize),
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                            Spacer(Modifier.width(Dimens.Space14))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = "$unlockedCount of $totalCount unlocked",
                                    style = MaterialTheme.typography.titleLarge,
                                )
                                Spacer(Modifier.height(Dimens.Space2))
                                Text(
                                    text = "Earned automatically as you play music, explore artists, and build playlists",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Spacer(Modifier.height(Dimens.Space14))
                        LinearProgressIndicator(
                            progress = { overallProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(Dimens.ProgressHeight)
                                .clip(AppShapes.ProgressTrack),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.outlineVariant,
                        )
                    }
                }
            }

            item(span = { GridItemSpan(maxLineSpan) }, key = "badges_filters") {
                val chipColors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(Dimens.Space8),
                ) {
                    val chips = listOf(
                        "all" to "All ($totalCount)",
                        "unlocked" to "Unlocked ($unlockedCount)",
                        "progress" to "In progress (${totalCount - unlockedCount})",
                    )
                    chips.forEach { (id, label) ->
                        val selected = filter == id
                        FilterChip(
                            selected = selected,
                            onClick = { filter = id },
                            label = { Text(label, style = MaterialTheme.typography.labelLarge) },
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

            if (shown.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }, key = "badges_empty") {
                    Surface(
                        shape = AppShapes.Card,
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        border = BorderStroke(Dimens.BorderHairline, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = if (filter == "unlocked") "No badges unlocked yet. Start playing music to earn your first badge!"
                            else "You unlocked every badge!",
                            modifier = Modifier.padding(Dimens.CardPadding),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            } else {
                items(shown, key = { it.id }) { badge ->
                    BadgeCard(badge)
                }
            }
        }
    }
}

@Composable
private fun BadgeCard(badge: BadgeProgress) {
    val unlocked = badge.unlocked
    Surface(
        shape = AppShapes.Card,
        color = if (unlocked) MaterialTheme.colorScheme.surfaceContainer else MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = if (unlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
        border = BorderStroke(
            width = Dimens.BorderHairline,
            color = if (unlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimens.SmallCardPadding),
            verticalArrangement = Arrangement.spacedBy(Dimens.Space8),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .size(Dimens.BadgeIconBox)
                        .clip(AppShapes.Pill)
                        .background(
                            if (unlocked) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = badgeIcon(badge.id),
                        contentDescription = null,
                        tint = if (unlocked) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(Dimens.BadgeIconSize),
                    )
                }
                Icon(
                    imageVector = if (unlocked) Icons.Default.CheckCircle else Icons.Default.Lock,
                    contentDescription = if (unlocked) "Unlocked" else "Locked",
                    tint = if (unlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(Dimens.MediumIconSize),
                )
            }
            Text(
                text = badge.title,
                style = MaterialTheme.typography.titleSmall,
                color = if (unlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = badge.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            LinearProgressIndicator(
                progress = { badge.fraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dimens.ProgressSmallHeight)
                    .clip(AppShapes.ProgressTrackSmall),
                color = if (unlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                trackColor = MaterialTheme.colorScheme.outlineVariant,
            )
            val dateText = if (unlocked) badge.unlockedAtMs?.let { formatBadgeDate(it) }?.takeIf { it.isNotBlank() } else null
            Text(
                text = when {
                    unlocked && dateText != null -> "Unlocked $dateText"
                    unlocked -> "Unlocked"
                    else -> badge.progressText
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (unlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
