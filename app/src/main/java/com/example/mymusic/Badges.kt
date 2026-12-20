package com.example.mymusic

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

data class BadgeProgress(
    val id: String,
    val title: String,
    val description: String,
    val current: Long,
    val target: Long,
    val unlocked: Boolean,
    val unlockedAtMs: Long? = null,
    val progressText: String,
) {
    val fraction: Float
        get() = if (target <= 0L) 1f else (current.toFloat() / target.toFloat()).coerceIn(0f, 1f)
}

fun formatBadgeDate(ms: Long): String = runCatching {
    Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault()).toLocalDate()
        .format(DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.getDefault()))
}.getOrDefault("")

fun computeBadges(
    history: List<PlayEvent>,
    monthlyTimeMs: Map<String, Long>,
    favorites: Set<Long>,
    playlists: List<Playlist>,
    songsById: Map<Long, Song>,
    unlockedAt: Map<String, Long>,
): List<BadgeProgress> {
    val totalPlays = history.size.toLong()
    val uniqueSongs = history.mapTo(HashSet()) { it.songId }.size.toLong()
    val zone = ZoneId.systemDefault()
    val activeDays = history.mapTo(HashSet()) {
        Instant.ofEpochMilli(it.timestampMs).atZone(zone).toLocalDate()
    }.size.toLong()

    val artistCounts = HashMap<String, Long>()
    var nightPlays = 0L
    history.forEach { ev ->
        val artist = (songsById[ev.songId]?.artist ?: ev.artist).takeIf { it.isNotBlank() }
        if (artist != null) {
            artistCounts[artist] = (artistCounts[artist] ?: 0L) + 1L
        }
        val hour = Instant.ofEpochMilli(ev.timestampMs).atZone(zone).hour
        if (hour >= 22 || hour < 5) nightPlays++
    }
    val topArtistPlays = artistCounts.values.maxOrNull() ?: 0L
    val totalSeconds = (monthlyTimeMs.values.sum() / 1000L).coerceAtLeast(0L)
    val favCount = favorites.size.toLong()
    val playlistCount = playlists.size.toLong()

    fun countBadge(id: String, title: String, desc: String, cur: Long, target: Long): BadgeProgress {
        val ts = unlockedAt[id]
        val isUnlocked = ts != null || cur >= target
        val clamped = if (isUnlocked) target else cur.coerceIn(0L, target)
        return BadgeProgress(
            id = id,
            title = title,
            description = desc,
            current = clamped,
            target = target,
            unlocked = isUnlocked,
            unlockedAtMs = ts,
            progressText = "$clamped / $target",
        )
    }

    fun timeBadge(id: String, title: String, desc: String, targetSec: Long): BadgeProgress {
        val ts = unlockedAt[id]
        val isUnlocked = ts != null || totalSeconds >= targetSec
        val cur = if (isUnlocked) targetSec else totalSeconds.coerceIn(0L, targetSec)
        return BadgeProgress(
            id = id,
            title = title,
            description = desc,
            current = cur,
            target = targetSec,
            unlocked = isUnlocked,
            unlockedAtMs = ts,
            progressText = "${formatDurationBrief(cur * 1000L)} / ${formatDurationBrief(targetSec * 1000L)}",
        )
    }

    return listOf(
        countBadge("first_note", "First Note", "Play your first song", totalPlays, 1L),
        countBadge("on_repeat", "On Repeat", "Reach 10 total song plays", totalPlays, 10L),
        countBadge("dedicated", "Dedicated Listener", "Reach 50 total song plays", totalPlays, 50L),
        countBadge("century", "Century Club", "Reach 100 total song plays", totalPlays, 100L),
        countBadge("explorer", "Explorer", "Listen to 3 different songs", uniqueSongs, 3L),
        countBadge("crate_digger", "Crate Digger", "Listen to 15 different songs", uniqueSongs, 15L),
        countBadge("artist_fan", "Artist Fan", "Play any artist 15 times", topArtistPlays, 15L),
        timeBadge("warming_up", "Warming Up", "Listen for 10 minutes total", 600L),
        timeBadge("hour_club", "Hour Club", "Listen for 1 hour total", 3600L),
        countBadge("collector", "Heart Collector", "Add a song to Favorites", favCount, 1L),
        countBadge("curator", "Curator", "Create your first playlist", playlistCount, 1L),
        countBadge("steady_rhythm", "Steady Rhythm", "Listen on 3 different days", activeDays, 3L),
        countBadge("night_owl", "Night Owl", "Listen late at night (10 PM - 5 AM)", nightPlays, 1L),
    )
}
