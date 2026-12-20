package com.example.mymusic

import android.content.ContentValues
import android.content.Context
import android.media.RingtoneManager
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import android.provider.Settings

object RingtoneSetter {
    fun canWriteSettings(ctx: Context): Boolean = Settings.System.canWrite(ctx)

    fun setAsRingtone(ctx: Context, song: Song): Result<Uri> = runCatching {
        check(Settings.System.canWrite(ctx)) { "Modify system settings permission required" }
        runCatching {
            RingtoneManager.setActualDefaultRingtoneUri(ctx, RingtoneManager.TYPE_RINGTONE, song.uri)
            val actual = RingtoneManager.getActualDefaultRingtoneUri(ctx, RingtoneManager.TYPE_RINGTONE)
            if (actual == song.uri) return@runCatching song.uri
        }

        // Fallback: copy track into MediaStore Ringtones with IS_RINGTONE = 1
        val resolver = ctx.contentResolver
        val ext = song.displayName.substringAfterLast('.', "mp3").lowercase()
        val mime = when (ext) {
            "m4a", "aac", "mp4" -> "audio/mp4"
            "ogg", "oga" -> "audio/ogg"
            "wav" -> "audio/wav"
            "flac" -> "audio/flac"
            else -> "audio/mpeg"
        }
        val values = ContentValues().apply {
            put(MediaStore.Audio.Media.DISPLAY_NAME, "mymusic_${song.id}.$ext")
            put(MediaStore.Audio.Media.TITLE, song.title)
            put(MediaStore.Audio.Media.ARTIST, song.artist)
            put(MediaStore.Audio.Media.MIME_TYPE, mime)
            put(MediaStore.Audio.Media.IS_RINGTONE, 1)
            put(MediaStore.Audio.Media.IS_MUSIC, 0)
            put(MediaStore.Audio.Media.RELATIVE_PATH, Environment.DIRECTORY_RINGTONES)
            put(MediaStore.Audio.Media.IS_PENDING, 1)
        }
        val targetUri = resolver.insert(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, values)
            ?: throw IllegalStateException("Couldn't create ringtone entry")
        try {
            resolver.openInputStream(song.uri)?.use { input ->
                resolver.openOutputStream(targetUri)?.use { output ->
                    input.copyTo(output)
                } ?: throw IllegalStateException("Couldn't write ringtone file")
            } ?: throw IllegalStateException("Couldn't read audio file")
            resolver.update(targetUri, ContentValues().apply { put(MediaStore.Audio.Media.IS_PENDING, 0) }, null, null)
            RingtoneManager.setActualDefaultRingtoneUri(ctx, RingtoneManager.TYPE_RINGTONE, targetUri)
            targetUri
        } catch (t: Throwable) {
            runCatching { resolver.delete(targetUri, null, null) }
            throw t
        }
    }
}
