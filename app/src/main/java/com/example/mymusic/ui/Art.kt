package com.example.mymusic.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.util.LruCache
import android.util.Size
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import com.example.mymusic.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.ConcurrentHashMap

/** Reads the artwork stored INSIDE the audio file (the same art other players see). */
object ArtLoader {
    private val cache = object : LruCache<String, Bitmap>(32 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap) = value.byteCount
    }

    fun load(ctx: Context, song: Song, version: Int, px: Int): Bitmap? =
        load(ctx, song.id, song.uri, version, px)

    fun load(ctx: Context, songId: Long, uri: Uri, version: Int, px: Int): Bitmap? {
        val key = "$songId:$version:$px"
        cache.get(key)?.let { return it }
        var bmp: Bitmap? = null
        val r = MediaMetadataRetriever()
        try {
            r.setDataSource(ctx, uri)
            val bytes = r.embeddedPicture
            if (bytes != null) bmp = decode(bytes, px)
        } catch (e: Exception) {
        } finally {
            runCatching { r.release() }
        }
        if (bmp == null) {
            bmp = runCatching { ctx.contentResolver.loadThumbnail(uri, Size(px, px), null) }.getOrNull()
        }
        bmp?.let { cache.put(key, it) }
        return bmp
    }

    fun loadCustomBackground(ctx: Context, version: Int): Bitmap? {
        val key = "bg:$version"
        cache.get(key)?.let { return it }
        val f = File(ctx.filesDir, "custom_bg.jpg")
        if (!f.exists()) return null
        val bmp = BitmapFactory.decodeFile(f.path)
        bmp?.let { cache.put(key, it) }
        return bmp
    }

    private fun decode(bytes: ByteArray, px: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        var sample = 1
        while (bounds.outWidth / (sample * 2) >= px && bounds.outHeight / (sample * 2) >= px) sample *= 2
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, BitmapFactory.Options().apply { inSampleSize = sample })
    }
}

@Composable
fun rememberArt(song: Song?, version: Int, px: Int): State<Bitmap?> {
    val ctx = LocalContext.current
    val state = remember(song?.id, version) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(song?.id, version) {
        state.value = if (song == null) null else withContext(Dispatchers.IO) { ArtLoader.load(ctx, song, version, px) }
    }
    return state
}

@Composable
fun rememberCustomBg(version: Int): State<Bitmap?> {
    val ctx = LocalContext.current
    val state = remember(version) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(version) {
        state.value = withContext(Dispatchers.IO) { ArtLoader.loadCustomBackground(ctx, version) }
    }
    return state
}

/** Rounded album/song artwork with a flat placeholder matching the theme surface. */
@Composable
fun AlbumArt(
    song: Song?,
    version: Int,
    px: Int,
    modifier: Modifier = Modifier,
    corner: Dp = Dimens.CornerLarge,
    placeholderIconSize: Dp = Dimens.ArtPlaceholderIcon,
    placeholderIcon: ImageVector = Icons.Default.MusicNote,
) {
    val bmp by rememberArt(song, version, px)
    Box(
        modifier
            .clip(RoundedCornerShape(corner))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center,
    ) {
        val b = bmp
        if (b != null) {
            Image(b.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        } else {
            Icon(
                imageVector = placeholderIcon,
                contentDescription = null,
                modifier = Modifier.size(placeholderIconSize),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * Collage artwork for playlists and collections: renders a 2x2 grid when 4+ tracks are present,
 * a single cover for 1..3 tracks, or a clean flat placeholder when empty.
 */
@Composable
fun PlaylistCollageArt(
    songs: List<Song>,
    version: Int,
    px: Int,
    modifier: Modifier = Modifier,
    corner: Dp = Dimens.CornerSmall,
    placeholderIcon: ImageVector = Icons.AutoMirrored.Filled.QueueMusic,
    placeholderIconSize: Dp = Dimens.ArtPlaceholderIcon,
) {
    val picks = remember(songs) {
        (songs.distinctBy { it.albumId } + songs).distinctBy { it.id }.take(4)
    }
    when {
        picks.isEmpty() -> {
            Box(
                modifier
                    .clip(RoundedCornerShape(corner))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = placeholderIcon,
                    contentDescription = null,
                    modifier = Modifier.size(placeholderIconSize),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        picks.size < 4 -> {
            AlbumArt(
                song = picks.first(),
                version = version,
                px = px,
                modifier = modifier,
                corner = corner,
                placeholderIconSize = placeholderIconSize,
                placeholderIcon = placeholderIcon,
            )
        }
        else -> {
            val cellPx = (px / 2).coerceAtLeast(64)
            Column(
                modifier = modifier
                    .clip(RoundedCornerShape(corner))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                verticalArrangement = Arrangement.spacedBy(Dimens.CollageGap),
            ) {
                for (row in 0..1) {
                    Row(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(Dimens.CollageGap),
                    ) {
                        for (col in 0..1) {
                            AlbumArt(
                                song = picks[row * 2 + col],
                                version = version,
                                px = cellPx,
                                modifier = Modifier.weight(1f).fillMaxHeight(),
                                corner = Dimens.ElevationNone,
                                placeholderIconSize = placeholderIconSize * 0.65f,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SongArt(
    song: Song?,
    version: Int,
    px: Int,
    modifier: Modifier = Modifier,
    corner: Dp = Dimens.CornerSmall,
) {
    AlbumArt(song = song, version = version, px = px, modifier = modifier, corner = corner)
}

/** Soft blurred version of the cover, used behind the player. */
@Composable
fun BlurredArt(song: Song?, version: Int, modifier: Modifier = Modifier) {
    val bmp by rememberArt(song, version, 96)
    val b = bmp
    if (b != null) {
        Image(b.asImageBitmap(), null, modifier.blur(Dimens.BlurRadius), contentScale = ContentScale.Crop)
    }
}

object SongQualityLoader {
    private val cache = ConcurrentHashMap<Long, String>()

    fun peek(song: Song): String? {
        cache[song.id]?.let { return it.ifEmpty { null } }
        val ext = song.displayName.substringAfterLast('.', "").lowercase()
        if (ext == "flac") {
            cache[song.id] = "FLAC"
            return "FLAC"
        }
        if (ext == "wav") {
            cache[song.id] = "WAV"
            return "WAV"
        }
        return null
    }

    fun load(ctx: Context, song: Song): String? {
        cache[song.id]?.let { return it.ifEmpty { null } }
        peek(song)?.let { return it }
        val r = MediaMetadataRetriever()
        val label = try {
            r.setDataSource(ctx, song.uri)
            val mime = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_MIMETYPE).orEmpty().lowercase()
            val bitrate = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_BITRATE)?.toIntOrNull() ?: 0
            when {
                mime.contains("flac") -> "FLAC"
                bitrate >= 300_000 -> "320K"
                bitrate >= 230_000 -> "256K"
                bitrate >= 175_000 -> "192K"
                bitrate >= 110_000 -> "128K"
                else -> ""
            }
        } catch (_: Throwable) {
            ""
        } finally {
            runCatching { r.release() }
        }
        cache[song.id] = label
        return label.ifEmpty { null }
    }
}

@Composable
fun rememberSongQuality(song: Song): String? {
    val ctx = LocalContext.current
    val state = remember(song.id) { mutableStateOf(SongQualityLoader.peek(song)) }
    LaunchedEffect(song.id) {
        if (state.value == null) {
            state.value = withContext(Dispatchers.IO) { SongQualityLoader.load(ctx, song) }
        }
    }
    return state.value
}
