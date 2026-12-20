package com.example.mymusic

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata

fun artUri(songId: Long, artVersion: Int = 0): Uri =
    Uri.parse("mymusic://art/$songId?v=$artVersion")

data class Song(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val albumId: Long,
    val durationMs: Long,
    val displayName: String,
    val uri: Uri,
    val dateAdded: Long,
    val folder: String,
) {
    fun toMediaItem(artVersion: Int = 0): MediaItem = MediaItem.Builder()
        .setMediaId(id.toString())
        .setUri(uri)
        .setMediaMetadata(
            MediaMetadata.Builder()
                .setTitle(title)
                .setArtist(artist)
                .setAlbumTitle(album)
                .setArtworkUri(artUri(id, artVersion))
                .build()
        )
        .build()
}

data class AlbumItem(val id: Long, val name: String, val artist: String, val songs: List<Song>)
data class ArtistItem(val name: String, val songs: List<Song>) {
    val albumCount: Int get() = songs.map { it.albumId }.distinct().size
}
data class FolderItem(val path: String, val name: String, val songs: List<Song>)
data class GenreItem(val name: String, val songs: List<Song>)

private fun clean(s: String?, fallback: String): String =
    if (s.isNullOrBlank() || s == "<unknown>") fallback else s

fun folderDisplayName(path: String): String =
    path.trimEnd('/').substringAfterLast('/').ifBlank { "Internal storage" }

object Library {
    fun load(ctx: Context, minDurationSec: Int): List<Song> {
        val base = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.DISPLAY_NAME,
            MediaStore.Audio.Media.DATE_ADDED,
            MediaStore.Audio.Media.RELATIVE_PATH,
        )
        val selection =
            "${MediaStore.Audio.Media.IS_MUSIC} != 0 AND ${MediaStore.Audio.Media.DURATION} >= ${minDurationSec * 1000}"
        val out = ArrayList<Song>()
        ctx.contentResolver.query(base, projection, selection, null, null)?.use { c ->
            val iId = c.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val iTitle = c.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val iArtist = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val iAlbum = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val iAlbumId = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
            val iDur = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val iName = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DISPLAY_NAME)
            val iAdded = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED)
            val iPath = c.getColumnIndexOrThrow(MediaStore.Audio.Media.RELATIVE_PATH)
            while (c.moveToNext()) {
                val id = c.getLong(iId)
                val name = c.getString(iName) ?: "track_$id.mp3"
                out += Song(
                    id = id,
                    title = clean(c.getString(iTitle), name.substringBeforeLast('.')),
                    artist = clean(c.getString(iArtist), "Unknown artist"),
                    album = clean(c.getString(iAlbum), "Unknown album"),
                    albumId = c.getLong(iAlbumId),
                    durationMs = c.getLong(iDur),
                    displayName = name,
                    uri = ContentUris.withAppendedId(base, id),
                    dateAdded = c.getLong(iAdded),
                    folder = c.getString(iPath) ?: "",
                )
            }
        }
        return out
    }

    /** genre name -> audio ids */
    fun loadGenres(ctx: Context): Map<String, List<Long>> {
        val out = LinkedHashMap<String, List<Long>>()
        val genres = MediaStore.Audio.Genres.EXTERNAL_CONTENT_URI
        ctx.contentResolver.query(
            genres,
            arrayOf(MediaStore.Audio.Genres._ID, MediaStore.Audio.Genres.NAME),
            null, null, MediaStore.Audio.Genres.NAME
        )?.use { c ->
            while (c.moveToNext()) {
                val gid = c.getLong(0)
                val name = c.getString(1)?.takeIf { it.isNotBlank() } ?: continue
                val ids = ArrayList<Long>()
                ctx.contentResolver.query(
                    MediaStore.Audio.Genres.Members.getContentUri("external", gid),
                    arrayOf(MediaStore.Audio.Genres.Members.AUDIO_ID), null, null, null
                )?.use { m -> while (m.moveToNext()) ids += m.getLong(0) }
                if (ids.isNotEmpty()) out[name] = ids
            }
        }
        return out
    }

    fun filterAndSort(all: List<Song>, hidden: Set<Long>, st: Settings): List<Song> {
        val cmp: Comparator<Song> = when (st.sortKey) {
            "artist" -> compareBy<Song, String>(String.CASE_INSENSITIVE_ORDER) { it.artist }
            "album" -> compareBy<Song, String>(String.CASE_INSENSITIVE_ORDER) { it.album }
            "added" -> compareBy<Song> { it.dateAdded }
            "duration" -> compareBy<Song> { it.durationMs }
            else -> compareBy<Song, String>(String.CASE_INSENSITIVE_ORDER) { it.title }
        }
        val list = all.filter { it.id !in hidden && it.folder !in st.excludedFolders }.sortedWith(cmp)
        return if (st.sortAsc) list else list.reversed()
    }
}
