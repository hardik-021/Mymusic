package com.example.mymusic

import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

data class RankedSong(
    val song: Song?,
    val songId: Long,
    val title: String,
    val artist: String,
    val plays: Int,
)

data class RankedName(
    val name: String,
    val plays: Int,
    val uniqueSongs: Int,
    val albumId: Long = 0L,
)

data class MonthlyRecap(
    val monthKey: String,
    val label: String,
    val totalPlays: Int,
    val listenedMs: Long,
    val uniqueSongs: Int,
    val activeDays: Int,
    val topSongs: List<RankedSong>,
    val topArtists: List<RankedName>,
    val topAlbums: List<RankedName>,
)

fun currentMonthKey(): String = YearMonth.now().toString()

fun monthKeyFromMillis(tsMs: Long): String =
    Instant.ofEpochMilli(tsMs).atZone(ZoneId.systemDefault()).toLocalDate()
        .let { YearMonth.from(it).toString() }

fun formatMonthLabel(monthKey: String): String = runCatching {
    val ym = YearMonth.parse(monthKey)
    ym.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault()))
}.getOrDefault(monthKey)

fun availableRecapMonths(history: List<PlayEvent>, monthlyTimeMs: Map<String, Long>): List<String> {
    val set = LinkedHashSet<String>()
    history.forEach { set += monthKeyFromMillis(it.timestampMs) }
    monthlyTimeMs.forEach { (k, v) -> if (v > 0L) set += k }
    set += currentMonthKey()
    return set.sortedDescending()
}

fun formatDurationBrief(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    if (totalSec == 0L) return "0s"
    val h = totalSec / 3600L
    val m = (totalSec % 3600L) / 60L
    val s = totalSec % 60L
    return when {
        h > 0L && m > 0L -> "${h}h ${m}m"
        h > 0L -> "${h}h"
        m > 0L && s > 0L -> "${m}m ${s}s"
        m > 0L -> "${m}m"
        else -> "${s}s"
    }
}

fun computeMonthlyRecap(
    monthKey: String,
    history: List<PlayEvent>,
    monthlyTimeMs: Map<String, Long>,
    songsById: Map<Long, Song>,
): MonthlyRecap {
    val zone = ZoneId.systemDefault()
    val monthEvents = history.filter { monthKeyFromMillis(it.timestampMs) == monthKey }

    val songCounts = LinkedHashMap<Long, Int>()
    val fallbackMeta = HashMap<Long, Pair<String, String>>()
    val activeDaysSet = HashSet<Int>()

    monthEvents.forEach { ev ->
        songCounts[ev.songId] = (songCounts[ev.songId] ?: 0) + 1
        if (ev.title.isNotBlank() || ev.artist.isNotBlank()) {
            fallbackMeta[ev.songId] = ev.title to ev.artist
        }
        val day = Instant.ofEpochMilli(ev.timestampMs).atZone(zone).dayOfMonth
        activeDaysSet += day
    }

    val topSongs = songCounts.entries
        .sortedByDescending { it.value }
        .map { (id, count) ->
            val song = songsById[id]
            val meta = fallbackMeta[id]
            val title = song?.title ?: meta?.first?.takeIf { it.isNotBlank() } ?: "Track #$id"
            val artist = song?.artist ?: meta?.second?.takeIf { it.isNotBlank() } ?: "Unknown artist"
            RankedSong(song = song, songId = id, title = title, artist = artist, plays = count)
        }

    val artistCounts = LinkedHashMap<String, Int>()
    val artistSongs = LinkedHashMap<String, HashSet<Long>>()
    val albumCounts = LinkedHashMap<Pair<Long, String>, Int>()
    val albumSongs = LinkedHashMap<Pair<Long, String>, HashSet<Long>>()

    monthEvents.forEach { ev ->
        val song = songsById[ev.songId]
        val artist = (song?.artist ?: ev.artist).takeIf { it.isNotBlank() } ?: "Unknown artist"
        artistCounts[artist] = (artistCounts[artist] ?: 0) + 1
        artistSongs.getOrPut(artist) { HashSet() }.add(ev.songId)

        if (song != null) {
            val albumKey = song.albumId to song.album
            albumCounts[albumKey] = (albumCounts[albumKey] ?: 0) + 1
            albumSongs.getOrPut(albumKey) { HashSet() }.add(ev.songId)
        }
    }

    val topArtists = artistCounts.entries
        .sortedByDescending { it.value }
        .map { (name, count) ->
            RankedName(name = name, plays = count, uniqueSongs = artistSongs[name]?.size ?: 0)
        }

    val topAlbums = albumCounts.entries
        .sortedByDescending { it.value }
        .map { (key, count) ->
            RankedName(
                name = key.second,
                plays = count,
                uniqueSongs = albumSongs[key]?.size ?: 0,
                albumId = key.first,
            )
        }

    return MonthlyRecap(
        monthKey = monthKey,
        label = formatMonthLabel(monthKey),
        totalPlays = monthEvents.size,
        listenedMs = monthlyTimeMs[monthKey] ?: 0L,
        uniqueSongs = songCounts.size,
        activeDays = activeDaysSet.size,
        topSongs = topSongs,
        topArtists = topArtists,
        topAlbums = topAlbums,
    )
}
