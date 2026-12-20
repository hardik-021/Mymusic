package com.example.mymusic

import android.content.Context
import org.jaudiotagger.audio.AudioFileIO
import org.jaudiotagger.tag.FieldKey
import java.io.File

data class LrcLine(val timeMs: Long, val text: String)

object LyricsStore {
    private val stamp = Regex("""\[(\d{1,3}):(\d{2})(?:[.:](\d{1,3}))?]""")

    private fun file(ctx: Context, id: Long) =
        File(File(ctx.filesDir, "lyrics").apply { mkdirs() }, "$id.txt")

    fun saved(ctx: Context, song: Song): String? =
        file(ctx, song.id).takeIf { it.exists() }?.readText()?.takeIf { it.isNotBlank() }

    fun save(ctx: Context, songId: Long, text: String) {
        if (text.isBlank()) file(ctx, songId).delete() else file(ctx, songId).writeText(text)
    }

    /** Lyrics stored in the audio file's tag (copies the file to cache once to read it). */
    fun readEmbedded(ctx: Context, song: Song): String? {
        val ext = song.displayName.substringAfterLast('.', "mp3").lowercase()
        val tmp = File(ctx.cacheDir, "lyr_${song.id}.$ext")
        return try {
            ctx.contentResolver.openInputStream(song.uri)?.use { i -> tmp.outputStream().use { o -> i.copyTo(o) } }
            AudioFileIO.read(tmp).tag?.getFirst(FieldKey.LYRICS)?.takeIf { it.isNotBlank() }
        } catch (e: Exception) {
            null
        } finally {
            tmp.delete()
        }
    }

    /** Parses "[mm:ss.xx] text" lines. Returns empty if the text has no timestamps. */
    fun parse(text: String): List<LrcLine> {
        val out = ArrayList<LrcLine>()
        for (raw in text.lines()) {
            val stamps = stamp.findAll(raw).toList()
            if (stamps.isEmpty()) continue
            val body = raw.substring(stamps.last().range.last + 1).trim()
            for (m in stamps) {
                val min = m.groupValues[1].toLong()
                val sec = m.groupValues[2].toLong()
                val frac = m.groupValues[3]
                val ms = if (frac.isEmpty()) 0L else frac.padEnd(3, '0').take(3).toLong()
                out += LrcLine(min * 60_000 + sec * 1000 + ms, body)
            }
        }
        return out.sortedBy { it.timeMs }
    }
}
