package com.example.mymusic

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.media.MediaMetadataRetriever
import android.media.MediaScannerConnection
import android.net.Uri
import android.provider.MediaStore
import org.jaudiotagger.audio.AudioFileIO
import org.jaudiotagger.tag.FieldKey
import org.jaudiotagger.tag.images.ArtworkFactory
import java.io.ByteArrayOutputStream
import java.io.File
import kotlin.math.min

/** A null field means "leave unchanged"; a blank string means "clear it". */
class TagEdit(
    val title: String? = null,
    val artist: String? = null,
    val album: String? = null,
    val albumArtist: String? = null,
    val genre: String? = null,
    val year: String? = null,
    val track: String? = null,
    val cover: ByteArray? = null,
)

data class TagInfo(
    val title: String, val artist: String, val album: String,
    val albumArtist: String, val genre: String, val year: String, val track: String,
)

/**
 * Writes tags (and cover art) INTO the audio file itself, so every other player sees them.
 * Safety: the original is backed up first, the result is verified, and the original is
 * restored automatically if anything goes wrong.
 */
object TagWriter {

    fun readTags(ctx: Context, song: Song): TagInfo {
        val ext = song.displayName.substringAfterLast('.', "mp3").lowercase()
        val tmp = File(ctx.cacheDir, "tagread_${song.id}.$ext")
        val fallbackArtist = if (song.artist == "Unknown artist") "" else song.artist
        val fallbackAlbum = if (song.album == "Unknown album") "" else song.album
        try {
            ctx.contentResolver.openInputStream(song.uri)?.use { i -> tmp.outputStream().use { o -> i.copyTo(o) } }
            val tag = AudioFileIO.read(tmp).tag
            if (tag != null) {
                fun g(k: FieldKey) = runCatching { tag.getFirst(k) }.getOrNull()?.trim().orEmpty()
                return TagInfo(
                    title = g(FieldKey.TITLE).ifBlank { song.title },
                    artist = g(FieldKey.ARTIST).ifBlank { fallbackArtist },
                    album = g(FieldKey.ALBUM).ifBlank { fallbackAlbum },
                    albumArtist = g(FieldKey.ALBUM_ARTIST),
                    genre = g(FieldKey.GENRE),
                    year = g(FieldKey.YEAR),
                    track = g(FieldKey.TRACK),
                )
            }
        } catch (_: Exception) {
        } finally {
            tmp.delete()
        }

        val r = MediaMetadataRetriever()
        return try {
            r.setDataSource(ctx, song.uri)
            fun m(k: Int) = r.extractMetadata(k) ?: ""
            TagInfo(
                title = song.title,
                artist = fallbackArtist,
                album = fallbackAlbum,
                albumArtist = m(MediaMetadataRetriever.METADATA_KEY_ALBUMARTIST),
                genre = m(MediaMetadataRetriever.METADATA_KEY_GENRE),
                year = m(MediaMetadataRetriever.METADATA_KEY_YEAR).ifBlank {
                    m(MediaMetadataRetriever.METADATA_KEY_DATE).take(4).takeIf { it.length == 4 && it.all(Char::isDigit) } ?: ""
                },
                track = m(MediaMetadataRetriever.METADATA_KEY_CD_TRACK_NUMBER),
            )
        } catch (e: Exception) {
            TagInfo(song.title, fallbackArtist, fallbackAlbum, "", "", "", "")
        } finally {
            runCatching { r.release() }
        }
    }

    /** Decode the picked image, optionally center-crop to a square, downscale, JPEG-encode. */
    fun prepareJpeg(ctx: Context, image: Uri, square: Boolean, maxSide: Int = 1000): ByteArray =
        encode(decode(ctx, image, maxSide), square, maxSide)

    /** Same decode as a saved custom background (bigger, never cropped). */
    fun prepareBackground(ctx: Context, image: Uri): ByteArray = encode(decode(ctx, image, 1600), false, 1600)

    private fun decode(ctx: Context, image: Uri, maxSide: Int): Bitmap {
        val source = ImageDecoder.createSource(ctx.contentResolver, image)
        return ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            val shortSide = min(info.size.width, info.size.height)
            decoder.setTargetSampleSize(maxOf(1, shortSide / maxSide))
        }
    }

    private fun encode(bmp: Bitmap, square: Boolean, maxSide: Int): ByteArray {
        var out = bmp
        if (square) {
            val side = min(bmp.width, bmp.height)
            out = Bitmap.createBitmap(bmp, (bmp.width - side) / 2, (bmp.height - side) / 2, side, side)
        }
        val longSide = maxOf(out.width, out.height)
        if (longSide > maxSide) {
            val f = maxSide.toFloat() / longSide
            out = Bitmap.createScaledBitmap(out, (out.width * f).toInt(), (out.height * f).toInt(), true)
        }
        return ByteArrayOutputStream().also { out.compress(Bitmap.CompressFormat.JPEG, 92, it) }.toByteArray()
    }

    fun write(ctx: Context, song: Song, edit: TagEdit): Result<Unit> {
        val ext = song.displayName.substringAfterLast('.', "mp3").lowercase()
        val tmp = File(ctx.cacheDir, "embed").apply { mkdirs() }
        val work = File(tmp, "${song.id}.$ext")
        val art = File(tmp, "${song.id}_art.jpg")
        val backup = File(File(ctx.filesDir, "backups").apply { mkdirs() }, "${song.id}.$ext")
        var touchedOriginal = false
        var keepBackup = false
        return try {
            ctx.contentResolver.openInputStream(song.uri)!!.use { i -> work.outputStream().use { o -> i.copyTo(o) } }
            work.copyTo(backup, overwrite = true)

            val audio = AudioFileIO.read(work)
            val tag = audio.tagOrCreateAndSetDefault
            fun put(key: FieldKey, v: String?) {
                if (v == null) return
                if (v.isBlank()) tag.deleteField(key) else tag.setField(key, v.trim())
            }
            put(FieldKey.TITLE, edit.title)
            put(FieldKey.ARTIST, edit.artist)
            put(FieldKey.ALBUM, edit.album)
            put(FieldKey.ALBUM_ARTIST, edit.albumArtist)
            put(FieldKey.GENRE, edit.genre)
            put(FieldKey.YEAR, edit.year)
            put(FieldKey.TRACK, edit.track)
            if (edit.cover != null) {
                art.writeBytes(edit.cover)
                tag.deleteArtworkField()
                tag.setField(ArtworkFactory.createArtworkFromFile(art))
            }
            audio.commit()

            touchedOriginal = true
            writeBack(ctx, song.uri, work)
            check(verify(ctx, song.uri, edit.cover != null)) { "The file could not be verified after writing" }
            rescan(ctx, song.uri)
            Result.success(Unit)
        } catch (e: Exception) {
            if (touchedOriginal) {
                try {
                    writeBack(ctx, song.uri, backup)
                } catch (r: Exception) {
                    keepBackup = true
                    return Result.failure(IllegalStateException("Write failed and restore failed. Backup kept at ${backup.path}", e))
                }
            }
            Result.failure(e)
        } finally {
            work.delete(); art.delete()
            if (!keepBackup) backup.delete()
        }
    }

    private fun writeBack(ctx: Context, uri: Uri, from: File) {
        ctx.contentResolver.openOutputStream(uri, "wt")!!.use { out ->
            from.inputStream().use { it.copyTo(out) }
        }
    }

    private fun verify(ctx: Context, uri: Uri, expectCover: Boolean): Boolean {
        val r = MediaMetadataRetriever()
        return try {
            r.setDataSource(ctx, uri)
            if (expectCover) r.embeddedPicture != null
            else r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION) != null
        } catch (e: Exception) {
            false
        } finally {
            runCatching { r.release() }
        }
    }

    /** Ask MediaStore to re-read the file so other apps pick up the changes. */
    private fun rescan(ctx: Context, uri: Uri) {
        var path: String? = null
        ctx.contentResolver.query(uri, arrayOf(MediaStore.Audio.Media.DATA), null, null, null)?.use {
            if (it.moveToFirst()) path = it.getString(0)
        }
        path?.let { MediaScannerConnection.scanFile(ctx, arrayOf(it), null, null) }
    }
}
