package com.example.mymusic

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.media.MediaMetadataRetriever
import android.media.MediaScannerConnection
import android.net.Uri
import android.provider.MediaStore
import com.example.mymusic.ui.ArtLoader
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

enum class CoverWriteOutcome {
    EMBEDDED_IN_FILE,
    SAVED_IN_APP,
}

/**
 * Writes tags (and cover art) INTO the audio file itself when the format supports it,
 * detecting the real container format from the file's magic bytes rather than its filename.
 * If a format cannot hold embedded artwork, cover saves fall back to app-internal storage
 * without modifying the original song file.
 */
object TagWriter {

    private val embeddableFormats = setOf("mp3", "m4a", "flac", "ogg")

    /** Inspect the first bytes of [bytes] to determine the true container extension. */
    fun detectFormatFromHeader(bytes: ByteArray, len: Int): String? {
        if (len < 4) return null
        // ID3v2 header -> MP3
        if (bytes[0] == 'I'.code.toByte() && bytes[1] == 'D'.code.toByte() && bytes[2] == '3'.code.toByte()) {
            return "mp3"
        }
        // FLAC stream marker -> FLAC
        if (bytes[0] == 'f'.code.toByte() && bytes[1] == 'L'.code.toByte() && bytes[2] == 'a'.code.toByte() && bytes[3] == 'C'.code.toByte()) {
            return "flac"
        }
        // ISO BMFF / MP4 / M4A ("ftyp" at offset 4)
        if (len >= 8 && bytes[4] == 'f'.code.toByte() && bytes[5] == 't'.code.toByte() && bytes[6] == 'y'.code.toByte() && bytes[7] == 'p'.code.toByte()) {
            return "m4a"
        }
        // Ogg container ("OggS") -> check Opus vs Vorbis
        if (bytes[0] == 'O'.code.toByte() && bytes[1] == 'g'.code.toByte() && bytes[2] == 'g'.code.toByte() && bytes[3] == 'S'.code.toByte()) {
            val headText = String(bytes, 0, min(len, 64), Charsets.ISO_8859_1)
            return if (headText.contains("OpusHead")) "opus" else "ogg"
        }
        // RIFF / WAVE
        if (len >= 12 && bytes[0] == 'R'.code.toByte() && bytes[1] == 'I'.code.toByte() && bytes[2] == 'F'.code.toByte() && bytes[3] == 'F'.code.toByte() &&
            bytes[8] == 'W'.code.toByte() && bytes[9] == 'A'.code.toByte() && bytes[10] == 'V'.code.toByte() && bytes[11] == 'E'.code.toByte()
        ) {
            return "wav"
        }
        // EBML / WebM / Matroska (0x1A 0x45 0xDF 0xA3)
        if (bytes[0] == 0x1A.toByte() && bytes[1] == 0x45.toByte() && bytes[2] == 0xDF.toByte() && bytes[3] == 0xA3.toByte()) {
            return "webm"
        }
        // Raw ADTS AAC sync (0xFF 0xF0..F1 / 0xF8..F9 with layer bits == 0) vs MPEG Audio sync
        val b0 = bytes[0].toInt() and 0xFF
        val b1 = bytes[1].toInt() and 0xFF
        if (b0 == 0xFF && (b1 and 0xE0) == 0xE0) {
            val layerBits = (b1 ushr 1) and 0x03
            return if (layerBits == 0) "aac" else "mp3"
        }
        return null
    }

    private fun detectUriFormat(ctx: Context, uri: Uri): String? {
        val buf = ByteArray(128)
        val n = runCatching {
            ctx.contentResolver.openInputStream(uri)?.use { it.read(buf) } ?: 0
        }.getOrDefault(0)
        return detectFormatFromHeader(buf, n)
    }

    private fun detectFileFormat(file: File, fallbackName: String): String {
        val buf = ByteArray(128)
        val n = runCatching {
            file.inputStream().use { it.read(buf) }
        }.getOrDefault(0)
        return detectFormatFromHeader(buf, n)
            ?: fallbackName.substringAfterLast('.', "mp3").lowercase().ifBlank { "mp3" }
    }

    /** True when the file's real header indicates a format jaudiotagger can embed cover art into. */
    fun supportsEmbeddedCover(ctx: Context, song: Song): Boolean {
        val detected = detectUriFormat(ctx, song.uri)
            ?: song.displayName.substringAfterLast('.', "").lowercase()
        return detected in embeddableFormats
    }

    fun readTags(ctx: Context, song: Song): TagInfo {
        val tmpRaw = File(ctx.cacheDir, "tagread_${song.id}.raw")
        var tmpTyped: File? = null
        val fallbackArtist = if (song.artist == "Unknown artist") "" else song.artist
        val fallbackAlbum = if (song.album == "Unknown album") "" else song.album
        try {
            ctx.contentResolver.openInputStream(song.uri)?.use { i -> tmpRaw.outputStream().use { o -> i.copyTo(o) } }
            if (tmpRaw.length() > 0L) {
                val detected = detectFileFormat(tmpRaw, song.displayName)
                tmpTyped = File(ctx.cacheDir, "tagread_${song.id}.$detected").also {
                    if (it.exists()) it.delete()
                    tmpRaw.renameTo(it)
                }
                val tag = AudioFileIO.read(tmpTyped).tag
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
            }
        } catch (_: Exception) {
        } finally {
            tmpRaw.delete()
            tmpTyped?.delete()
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
        } catch (_: Exception) {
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

    fun write(ctx: Context, song: Song, edit: TagEdit): Result<CoverWriteOutcome> {
        val coverOnly = edit.cover != null &&
            edit.title == null && edit.artist == null && edit.album == null &&
            edit.albumArtist == null && edit.genre == null && edit.year == null && edit.track == null

        val tmp = File(ctx.cacheDir, "embed").apply { mkdirs() }
        val rawWork = File(tmp, "${song.id}.raw")
        var typedWork: File? = null
        val art = File(tmp, "${song.id}_art.jpg")
        var backup: File? = null
        var touchedOriginal = false
        var keepBackup = false

        return try {
            val inStream = ctx.contentResolver.openInputStream(song.uri)
                ?: throw IllegalStateException("Could not open song file")
            inStream.use { i -> rawWork.outputStream().use { o -> i.copyTo(o) } }
            val copiedBytes = rawWork.length()
            if (copiedBytes <= 0L) {
                if (coverOnly && edit.cover != null) {
                    ArtLoader.saveSongCover(ctx, song.id, edit.cover)
                    return Result.success(CoverWriteOutcome.SAVED_IN_APP)
                }
                throw IllegalStateException("Song file could not be read completely")
            }

            val detectedExt = detectFileFormat(rawWork, song.displayName)
            if (coverOnly && detectedExt !in embeddableFormats && edit.cover != null) {
                ArtLoader.saveSongCover(ctx, song.id, edit.cover)
                return Result.success(CoverWriteOutcome.SAVED_IN_APP)
            }

            val work = File(tmp, "${song.id}.$detectedExt").also {
                if (it.exists()) it.delete()
                if (!rawWork.renameTo(it)) {
                    rawWork.copyTo(it, overwrite = true)
                    rawWork.delete()
                }
            }
            typedWork = work
            val bkp = File(File(ctx.filesDir, "backups").apply { mkdirs() }, "${song.id}.$detectedExt")
            backup = bkp
            work.copyTo(bkp, overwrite = true)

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

            // Verify the tagged temp copy BEFORE overwriting the original audio file
            check(verifyFile(work, edit.cover != null)) {
                "Tagged copy failed audio header verification"
            }

            touchedOriginal = true
            writeBack(ctx, song.uri, work)
            check(verifyUri(ctx, song.uri, edit.cover != null)) {
                "Saved song could not be verified"
            }
            if (edit.cover != null) {
                ArtLoader.removeSongCover(ctx, song.id)
            }
            rescan(ctx, song.uri)
            Result.success(CoverWriteOutcome.EMBEDDED_IN_FILE)
        } catch (e: Exception) {
            if (touchedOriginal && backup != null) {
                try {
                    writeBack(ctx, song.uri, backup)
                } catch (_: Exception) {
                    keepBackup = true
                    return Result.failure(IllegalStateException("Could not save or restore file. Backup kept safely."))
                }
            }
            if (coverOnly && edit.cover != null && !touchedOriginal) {
                // Tagging failed before touching the original file: fall back to app-internal cover
                val saved = runCatching { ArtLoader.saveSongCover(ctx, song.id, edit.cover) }.isSuccess
                if (saved) return Result.success(CoverWriteOutcome.SAVED_IN_APP)
            }
            Result.failure(e)
        } finally {
            rawWork.delete()
            typedWork?.delete()
            art.delete()
            if (!keepBackup) backup?.delete()
        }
    }

    private fun writeBack(ctx: Context, uri: Uri, from: File) {
        ctx.contentResolver.openOutputStream(uri, "wt")!!.use { out ->
            from.inputStream().use { it.copyTo(out) }
        }
    }

    private fun verifyFile(file: File, expectCover: Boolean): Boolean {
        if (!file.exists() || file.length() <= 0L) return false
        val r = MediaMetadataRetriever()
        return try {
            r.setDataSource(file.absolutePath)
            val dur = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
            val hasMedia = dur > 0L || r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_MIMETYPE) != null
            if (!hasMedia) false else if (expectCover) r.embeddedPicture != null else true
        } catch (_: Exception) {
            false
        } finally {
            runCatching { r.release() }
        }
    }

    private fun verifyUri(ctx: Context, uri: Uri, expectCover: Boolean): Boolean {
        val r = MediaMetadataRetriever()
        return try {
            r.setDataSource(ctx, uri)
            if (expectCover) r.embeddedPicture != null
            else r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION) != null
        } catch (_: Exception) {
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
