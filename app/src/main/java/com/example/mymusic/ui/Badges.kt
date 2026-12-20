package com.example.mymusic.ui

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.EmojiEvents, null, modifier = Modifier.size(34.dp))
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "$unlockedCount of $totalCount unlocked",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    "Earned automatically as you play music, explore artists, and build playlists",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                                )
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        LinearProgressIndicator(
                            progress = { overallProgress },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                        )
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = filter == "all",
                        onClick = { filter = "all" },
                        label = { Text("All ($totalCount)") },
                    )
                    FilterChip(
                        selected = filter == "unlocked",
                        onClick = { filter = "unlocked" },
                        label = { Text("Unlocked ($unlockedCount)") },
                    )
                    FilterChip(
                        selected = filter == "progress",
                        onClick = { filter = "progress" },
                        label = { Text("In progress (${totalCount - unlockedCount})") },
                    )
                }
            }

            if (shown.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            if (filter == "unlocked") "No badges unlocked yet. Start playing music to earn your first badge!"
                            else "You unlocked every badge!",
                            modifier = Modifier.padding(20.dp),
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
    val container = if (badge.unlocked) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
    }
    val content = if (badge.unlocked) {
        MaterialTheme.colorScheme.onSecondaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = container,
        contentColor = content,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        if (badge.unlocked) MaterialTheme.colorScheme.primary
                        else content.copy(alpha = 0.12f)
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = badgeIcon(badge.id),
                    contentDescription = null,
                    tint = if (badge.unlocked) MaterialTheme.colorScheme.onPrimary else content.copy(alpha = 0.7f),
                    modifier = Modifier.size(26.dp),
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        badge.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = if (badge.unlocked) Icons.Default.CheckCircle else Icons.Default.Lock,
                        contentDescription = if (badge.unlocked) "Unlocked" else "Locked",
                        tint = if (badge.unlocked) MaterialTheme.colorScheme.primary else content.copy(alpha = 0.5f),
                        modifier = Modifier.size(18.dp),
                    )
                }
                Text(
                    badge.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = content.copy(alpha = 0.82f),
                )
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { badge.fraction },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                )
                Spacer(Modifier.height(4.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        badge.progressText,
                        style = MaterialTheme.typography.labelSmall,
                        color = content.copy(alpha = 0.78f),
                    )
                    if (badge.unlocked) {
                        val dateText = badge.unlockedAtMs?.let { formatBadgeDate(it) }?.takeIf { it.isNotBlank() }
                        Text(
                            if (dateText != null) "Unlocked $dateText" else "Unlocked",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
    }
}
