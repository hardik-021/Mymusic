package com.example.mymusic

import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.ByteArrayOutputStream
import java.io.Closeable
import java.io.DataInputStream
import java.io.DataOutputStream
import java.net.Inet4Address
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.Socket
import java.security.SecureRandom
import java.util.Collections

data class TransferEndpoint(val host: String, val port: Int, val pin: String)

data class TransferSummary(
    val songsImported: Int,
    val songsSkipped: Int,
    val playlistsMerged: Int,
    val favoritesAdded: Int,
)

object TransferEngine {

    fun generatePin(): String = (100000 + SecureRandom().nextInt(900000)).toString()

    fun findLocalIp(): String {
        val candidates = ArrayList<Pair<Int, String>>()
        runCatching {
            val ifaces = Collections.list(NetworkInterface.getNetworkInterfaces())
            for (iface in ifaces) {
                if (!iface.isUp || iface.isLoopback) continue
                val name = iface.name.lowercase()
                val prio = when {
                    name.startsWith("wlan") || name.startsWith("ap") -> 0
                    name.startsWith("eth") -> 1
                    else -> 2
                }
                for (addr in Collections.list(iface.inetAddresses)) {
                    if (addr is Inet4Address && !addr.isLoopbackAddress) {
                        val ip = addr.hostAddress ?: continue
                        candidates += (if (addr.isSiteLocalAddress) prio else prio + 10) to ip
                    }
                }
            }
        }
        return candidates.minByOrNull { it.first }?.second ?: "127.0.0.1"
    }

    fun buildQrPayload(ip: String, port: Int, pin: String): String =
        "mymusic://transfer?ip=$ip&port=$port&pin=$pin"

    fun parseQrPayload(raw: String): TransferEndpoint? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null
        if (trimmed.startsWith("mymusic://", ignoreCase = true)) {
            val uri = Uri.parse(trimmed)
            val ip = uri.getQueryParameter("ip")?.trim().orEmpty()
            val port = uri.getQueryParameter("port")?.toIntOrNull() ?: return null
            val pin = uri.getQueryParameter("pin")?.trim().orEmpty()
            if (ip.isBlank() || port !in 1..65535 || pin.isBlank()) return null
            return TransferEndpoint(ip, port, pin)
        }
        if (trimmed.startsWith("{")) {
            return runCatching {
                val o = JSONObject(trimmed)
                val ip = o.getString("ip").trim()
                val port = o.getInt("port")
                val pin = o.getString("pin").trim()
                if (ip.isBlank() || port !in 1..65535 || pin.isBlank()) null
                else TransferEndpoint(ip, port, pin)
            }.getOrNull()
        }
        return null
    }

    fun generateQrBitmap(payload: String, sizePx: Int = 512): Bitmap? = runCatching {
        val hints = mapOf(EncodeHintType.MARGIN to 1)
        val matrix = QRCodeWriter().encode(payload, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
        val pixels = IntArray(sizePx * sizePx)
        for (y in 0 until sizePx) {
            val rowOffset = y * sizePx
            for (x in 0 until sizePx) {
                pixels[rowOffset + x] = if (matrix.get(x, y)) Color.BLACK else Color.WHITE
            }
        }
        Bitmap.createBitmap(pixels, sizePx, sizePx, Bitmap.Config.ARGB_8888)
    }.getOrNull()

    private fun songKey(song: Song): String =
        "${song.displayName.lowercase()}|${song.title.lowercase()}|${song.artist.lowercase()}|${song.durationMs}"

    private fun guessMimeType(name: String): String = when (name.substringAfterLast('.', "").lowercase()) {
        "mp3" -> "audio/mpeg"
        "m4a", "mp4", "aac" -> "audio/mp4"
        "flac" -> "audio/flac"
        "ogg", "oga" -> "audio/ogg"
        "opus" -> "audio/opus"
        "wav" -> "audio/wav"
        else -> "audio/*"
    }

    private fun readUtf8Line(input: BufferedInputStream): String {
        val buf = ByteArrayOutputStream()
        while (true) {
            val b = input.read()
            if (b == -1 || b == '\n'.code) break
            if (b != '\r'.code && buf.size() < 4096) buf.write(b)
        }
        return buf.toByteArray().decodeToString()
    }

    class SenderServer(
        private val ctx: Context,
        private val songs: List<Song>,
        private val playlists: List<Playlist>,
        private val favorites: Set<Long>,
        private val includeAudio: Boolean,
        val pin: String = generatePin(),
        private val onStatus: (String) -> Unit,
    ) : Closeable {
        private val server = ServerSocket(0)
        val port: Int get() = server.localPort
        @Volatile
        private var closed = false
        private val thread = Thread({ serveLoop() }, "MyMusic-TransferServer")

        fun start() {
            thread.start()
        }

        private fun serveLoop() {
            while (!closed) {
                val client = try {
                    server.accept()
                } catch (_: Exception) {
                    break
                }
                handleClient(client)
            }
        }

        private fun handleClient(socket: Socket) {
            socket.use { s ->
                runCatching {
                    s.soTimeout = 30_000
                    val bis = BufferedInputStream(s.getInputStream())
                    val out = DataOutputStream(BufferedOutputStream(s.getOutputStream()))

                    val hello = readUtf8Line(bis).trim()
                    val parts = hello.split(' ', limit = 2)
                    if (parts.size != 2 || parts[0] != "MYMUSIC1" || parts[1].trim() != pin) {
                        out.write("ERR Invalid PIN\n".toByteArray())
                        out.flush()
                        onStatus("Rejected connection (wrong PIN)")
                        return
                    }

                    onStatus("Paired! Preparing transfer…")
                    out.write("OK\n".toByteArray())

                    val byId = songs.associateBy { it.id }
                    val metaJson = JSONObject().apply {
                        put("includeAudio", includeAudio)
                        put(
                            "songs",
                            JSONArray().apply {
                                songs.forEach { song ->
                                    put(
                                        JSONObject()
                                            .put("key", songKey(song))
                                            .put("title", song.title)
                                            .put("artist", song.artist)
                                            .put("album", song.album)
                                            .put("displayName", song.displayName)
                                            .put("durationMs", song.durationMs)
                                            .put("mimeType", guessMimeType(song.displayName)),
                                    )
                                }
                            },
                        )
                        put(
                            "playlists",
                            JSONArray().apply {
                                playlists.forEach { pl ->
                                    val keys = JSONArray().apply {
                                        pl.songIds.mapNotNull { byId[it] }.forEach { put(songKey(it)) }
                                    }
                                    if (keys.length() > 0) {
                                        put(JSONObject().put("name", pl.name).put("songKeys", keys))
                                    }
                                }
                            },
                        )
                        put(
                            "favoriteKeys",
                            JSONArray().apply {
                                favorites.mapNotNull { byId[it] }.forEach { put(songKey(it)) }
                            },
                        )
                    }.toString().toByteArray(Charsets.UTF_8)

                    out.writeInt(metaJson.size)
                    out.write(metaJson)

                    if (includeAudio) {
                        val buf = ByteArray(64 * 1024)
                        songs.forEachIndexed { idx, song ->
                            onStatus("Sending ${idx + 1}/${songs.size}: ${song.title}")
                            val input = runCatching { ctx.contentResolver.openInputStream(song.uri) }.getOrNull()
                            if (input == null) {
                                out.writeInt(-1)
                            } else {
                                input.use { stream ->
                                    while (true) {
                                        val read = stream.read(buf)
                                        if (read <= 0) break
                                        out.writeInt(read)
                                        out.write(buf, 0, read)
                                    }
                                    out.writeInt(0)
                                }
                            }
                        }
                    }
                    out.flush()
                    // Wait briefly for client ACK before closing so receiver reads final bytes cleanly.
                    runCatching { readUtf8Line(bis) }
                    onStatus("Sent ${songs.size} songs and ${playlists.size} playlists")
                }.onFailure { err ->
                    onStatus("Transfer error: ${err.message ?: err.javaClass.simpleName}")
                }
            }
        }

        override fun close() {
            closed = true
            runCatching { server.close() }
        }
    }

    suspend fun receiveFrom(
        ctx: Context,
        host: String,
        port: Int,
        pin: String,
        existingSongs: List<Song>,
        store: Store,
        onProgress: (String) -> Unit,
    ): Result<TransferSummary> = withContext(Dispatchers.IO) {
        runCatching {
            onProgress("Connecting to $host:$port…")
            Socket().use { socket ->
                socket.soTimeout = 30_000
                socket.connect(InetSocketAddress(host.trim(), port), 8_000)

                val bis = BufferedInputStream(socket.getInputStream())
                val out = BufferedOutputStream(socket.getOutputStream())
                out.write("MYMUSIC1 ${pin.trim()}\n".toByteArray(Charsets.UTF_8))
                out.flush()

                val reply = readUtf8Line(bis).trim()
                if (!reply.startsWith("OK")) {
                    val reason = reply.removePrefix("ERR").trim().ifBlank { "Connection rejected" }
                    throw IllegalStateException(reason)
                }

                val dis = DataInputStream(bis)
                val metaLen = dis.readInt()
                require(metaLen in 1..20_000_000) { "Invalid transfer metadata size" }
                val metaBytes = ByteArray(metaLen)
                dis.readFully(metaBytes)
                val meta = JSONObject(metaBytes.decodeToString())

                val includeAudio = meta.optBoolean("includeAudio", false)
                val songArr = meta.optJSONArray("songs") ?: JSONArray()

                val byKey = existingSongs.associateBy { songKey(it) }.toMutableMap()
                val byName = existingSongs.associateBy { it.displayName.lowercase() }.toMutableMap()
                val mappedIds = HashMap<String, Long>()
                var imported = 0
                var skipped = 0

                val buf = ByteArray(64 * 1024)
                for (i in 0 until songArr.length()) {
                    val obj = songArr.getJSONObject(i)
                    val key = obj.getString("key")
                    val title = obj.optString("title", "Track")
                    val artist = obj.optString("artist", "Unknown artist")
                    val album = obj.optString("album", "MyMusic Transfer")
                    val displayName = obj.optString("displayName", "track_$i.mp3")
                    val mime = obj.optString("mimeType", guessMimeType(displayName))

                    val existing = byKey[key] ?: byName[displayName.lowercase()]
                    if (!includeAudio) {
                        if (existing != null) mappedIds[key] = existing.id
                        continue
                    }

                    onProgress("Receiving ${i + 1}/${songArr.length()}: $title")
                    if (existing != null) {
                        // Drain audio stream for this item cleanly without duplicating local file.
                        drainAudioChunks(dis, buf)
                        mappedIds[key] = existing.id
                        skipped++
                    } else {
                        val newId = saveReceivedSong(ctx, dis, buf, displayName, mime, title, artist, album)
                        if (newId != null) {
                            mappedIds[key] = newId
                            imported++
                        }
                    }
                }

                val favArr = meta.optJSONArray("favoriteKeys") ?: JSONArray()
                val favIds = ArrayList<Long>()
                for (i in 0 until favArr.length()) {
                    mappedIds[favArr.getString(i)]?.let { favIds += it }
                }
                store.addFavorites(favIds)

                var plCount = 0
                val plArr = meta.optJSONArray("playlists") ?: JSONArray()
                for (i in 0 until plArr.length()) {
                    val pl = plArr.getJSONObject(i)
                    val name = pl.optString("name", "").trim()
                    val keys = pl.optJSONArray("songKeys") ?: JSONArray()
                    val ids = ArrayList<Long>()
                    for (j in 0 until keys.length()) {
                        mappedIds[keys.getString(j)]?.let { ids += it }
                    }
                    if (name.isNotBlank() && ids.isNotEmpty()) {
                        store.mergeTransferredPlaylist(name, ids)
                        plCount++
                    }
                }

                runCatching {
                    out.write("ACK\n".toByteArray(Charsets.UTF_8))
                    out.flush()
                }
                TransferSummary(imported, skipped, plCount, favIds.size)
            }
        }
    }

    private fun drainAudioChunks(dis: DataInputStream, buf: ByteArray) {
        while (true) {
            val len = dis.readInt()
            if (len <= 0) break
            var rem = len
            while (rem > 0) {
                val n = dis.read(buf, 0, minOf(rem, buf.size))
                if (n < 0) throw IllegalStateException("Unexpected end of stream")
                rem -= n
            }
        }
    }

    private fun saveReceivedSong(
        ctx: Context,
        dis: DataInputStream,
        buf: ByteArray,
        displayName: String,
        mime: String,
        title: String,
        artist: String,
        album: String,
    ): Long? {
        val values = ContentValues().apply {
            put(MediaStore.Audio.Media.DISPLAY_NAME, displayName)
            put(MediaStore.Audio.Media.MIME_TYPE, mime)
            put(MediaStore.Audio.Media.TITLE, title)
            put(MediaStore.Audio.Media.ARTIST, artist)
            put(MediaStore.Audio.Media.ALBUM, album)
            put(MediaStore.Audio.Media.IS_MUSIC, 1)
            put(MediaStore.Audio.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MUSIC}/MyMusic")
            put(MediaStore.Audio.Media.IS_PENDING, 1)
        }
        val resolver = ctx.contentResolver
        val uri = resolver.insert(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, values) ?: run {
            drainAudioChunks(dis, buf)
            return null
        }

        return try {
            var firstLen = dis.readInt()
            if (firstLen < 0) {
                resolver.delete(uri, null, null)
                return null
            }
            resolver.openOutputStream(uri)?.use { os ->
                while (firstLen > 0) {
                    var rem = firstLen
                    while (rem > 0) {
                        val n = dis.read(buf, 0, minOf(rem, buf.size))
                        if (n < 0) throw IllegalStateException("Unexpected end of audio stream")
                        os.write(buf, 0, n)
                        rem -= n
                    }
                    firstLen = dis.readInt()
                }
            } ?: run {
                drainAudioChunks(dis, buf)
                resolver.delete(uri, null, null)
                return null
            }
            resolver.update(uri, ContentValues().apply { put(MediaStore.Audio.Media.IS_PENDING, 0) }, null, null)
            ContentUris.parseId(uri)
        } catch (t: Throwable) {
            runCatching { resolver.delete(uri, null, null) }
            throw t
        }
    }
}
