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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.mymusic.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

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

@Composable
fun SongArt(song: Song?, version: Int, px: Int, modifier: Modifier = Modifier, corner: Dp = 8.dp) {
    val bmp by rememberArt(song, version, px)
    Box(
        modifier.clip(RoundedCornerShape(corner)).background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        val b = bmp
        if (b != null) {
            Image(b.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        } else {
            Icon(Icons.Default.MusicNote, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** Soft blurred version of the cover, used behind the player. */
@Composable
fun BlurredArt(song: Song?, version: Int, modifier: Modifier = Modifier) {
    val bmp by rememberArt(song, version, 96)
    val b = bmp
    if (b != null) {
        Image(b.asImageBitmap(), null, modifier.blur(28.dp), contentScale = ContentScale.Crop)
    }
}
