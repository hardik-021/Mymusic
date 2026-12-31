package com.example.mymusic

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

data class Playlist(val id: Long, val name: String, val songIds: List<Long>)

data class LastTrack(val songId: Long, val title: String, val artist: String)

data class PlaybackSnapshot(
    val songId: Long,
    val positionMs: Long,
    val queueIds: List<Long>,
    val queueIndex: Int,
)

data class PlayEvent(val songId: Long, val timestampMs: Long, val title: String, val artist: String)

enum class PlayerStyle(val key: String, val label: String) {
    VINYL("vinyl", "Vinyl Classic"),
    RING("ring", "Sunset Ring"),
    LIGHT("light", "Frosted Light");

    companion object {
        fun fromKey(raw: String?): PlayerStyle = when (raw?.lowercase()) {
            "ring" -> RING
            "light" -> LIGHT
            else -> VINYL
        }
    }
}

fun normalizeThemeId(raw: String?): String = when (raw?.lowercase()) {
    "charcoal", "system", "dark", "auto", "sunset" -> "charcoal"
    "amoled", "mono" -> "amoled"
    "midnight_blue", "midnight", "ocean" -> "midnight_blue"
    "deep_purple", "grape" -> "deep_purple"
    "forest" -> "forest"
    "pure_white", "light", "paper" -> "pure_white"
    "cream" -> "cream"
    "sky_blue" -> "sky_blue"
    "mint" -> "mint"
    "rose" -> "rose"
    else -> "charcoal"
}

data class Settings(
    val themeId: String = "charcoal",
    val playerStyle: String = PlayerStyle.VINYL.key,   // vinyl | ring | light
    val playerBg: String = "blur",       // plain | blur | image
    val appBg: String = "none",          // none | image
    val dim: Float = 0.5f,
    val bgVersion: Int = 0,
    val sortKey: String = "title",       // title | artist | album | added | duration
    val sortAsc: Boolean = true,
    val minDurationSec: Int = 30,
    val excludedFolders: Set<String> = emptySet(),
    val keepScreenOn: Boolean = false,
)

/** Small JSON-in-SharedPreferences store: playlists, favorites, play stats, hidden songs, settings. */
class Store(ctx: Context) {
    companion object {
        @Volatile
        private var instance: Store? = null

        fun get(ctx: Context): Store = instance ?: synchronized(this) {
            instance ?: Store(ctx.applicationContext).also { instance = it }
        }
    }

    private val prefs = ctx.getSharedPreferences("store", Context.MODE_PRIVATE)

    private val _playlists = MutableStateFlow(loadPlaylists())
    val playlists: StateFlow<List<Playlist>> = _playlists.asStateFlow()
    private val _favorites = MutableStateFlow<Set<Long>>(loadIds("favorites"))
    val favorites: StateFlow<Set<Long>> = _favorites.asStateFlow()
    private val _hidden = MutableStateFlow<Set<Long>>(loadIds("hidden"))
    val hidden: StateFlow<Set<Long>> = _hidden.asStateFlow()
    private val _plays = MutableStateFlow(loadMap("plays"))
    val plays: StateFlow<Map<Long, Long>> = _plays.asStateFlow()
    private val _last = MutableStateFlow(loadMap("last"))
    val lastPlayed: StateFlow<Map<Long, Long>> = _last.asStateFlow()
    private val _history = MutableStateFlow(loadOrSeedHistory())
    val history: StateFlow<List<PlayEvent>> = _history.asStateFlow()
    private val _monthlyTimeMs = MutableStateFlow(loadStringLongMap("monthly_time_ms"))
    val monthlyTimeMs: StateFlow<Map<String, Long>> = _monthlyTimeMs.asStateFlow()
    private val _unlockedBadges = MutableStateFlow(loadStringLongMap("badges"))
    val unlockedBadges: StateFlow<Map<String, Long>> = _unlockedBadges.asStateFlow()
    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<Settings> = _settings.asStateFlow()

    // ---------- favorites / hidden / stats ----------
    fun toggleFavorite(id: Long) {
        val s = LinkedHashSet(_favorites.value)
        if (!s.add(id)) s.remove(id)
        _favorites.value = s
        saveIds("favorites", s)
    }

    @Synchronized
    fun addFavorites(ids: Collection<Long>) {
        if (ids.isEmpty()) return
        val s = LinkedHashSet(_favorites.value).apply { addAll(ids) }
        _favorites.value = s
        saveIds("favorites", s)
    }

    fun hide(id: Long) {
        _hidden.value = _hidden.value + id
        saveIds("hidden", _hidden.value)
    }

    fun unhide(id: Long) {
        _hidden.value = _hidden.value - id
        saveIds("hidden", _hidden.value)
    }

    @Synchronized
    fun recordPlay(id: Long, title: String = "", artist: String = "") {
        val now = System.currentTimeMillis()
        _plays.value = _plays.value + (id to ((_plays.value[id] ?: 0L) + 1L))
        _last.value = _last.value + (id to now)
        val updated = (_history.value + PlayEvent(id, now, title, artist)).takeLast(5000)
        _history.value = updated
        saveMap("plays", _plays.value)
        saveMap("last", _last.value)
        saveHistory(updated)
    }

    @Synchronized
    fun addListeningTime(deltaMs: Long, nowMs: Long = System.currentTimeMillis()) {
        if (deltaMs <= 0L) return
        val key = monthKeyFromMillis(nowMs)
        val next = _monthlyTimeMs.value + (key to ((_monthlyTimeMs.value[key] ?: 0L) + deltaMs))
        _monthlyTimeMs.value = next
        saveStringLongMap("monthly_time_ms", next)
    }

    @Synchronized
    fun markBadgesUnlocked(ids: Collection<String>, nowMs: Long = System.currentTimeMillis()): List<String> {
        if (ids.isEmpty()) return emptyList()
        val cur = _unlockedBadges.value
        val added = ids.filter { it !in cur }
        if (added.isEmpty()) return emptyList()
        val next = cur.toMutableMap().apply { added.forEach { put(it, nowMs) } }
        _unlockedBadges.value = next
        saveStringLongMap("badges", next)
        return added
    }

    fun saveLastTrack(id: Long, title: String, artist: String) {
        prefs.edit()
            .putLong("last_song_id", id)
            .putString("last_song_title", title)
            .putString("last_song_artist", artist)
            .apply()
    }

    fun savePlaybackSnapshot(
        songId: Long,
        title: String,
        artist: String,
        positionMs: Long,
        queueIds: List<Long>,
        queueIndex: Int,
        sync: Boolean = false,
    ) {
        val editor = prefs.edit()
            .putLong("last_song_id", songId)
            .putString("last_song_title", title)
            .putString("last_song_artist", artist)
            .putLong("last_position_ms", positionMs.coerceAtLeast(0L))
            .putString("last_queue_ids", JSONArray(queueIds).toString())
            .putInt("last_queue_index", queueIndex.coerceAtLeast(0))
        if (sync) editor.commit() else editor.apply()
    }

    fun clearPlaybackSnapshot() {
        prefs.edit()
            .remove("last_song_id")
            .remove("last_song_title")
            .remove("last_song_artist")
            .remove("last_position_ms")
            .remove("last_queue_ids")
            .remove("last_queue_index")
            .apply()
    }

    fun getPlaybackSnapshot(): PlaybackSnapshot? {
        val id = prefs.getLong("last_song_id", -1L)
        val queueIds = runCatching {
            val raw = prefs.getString("last_queue_ids", null) ?: return@runCatching emptyList()
            idsFromJsonList(JSONArray(raw))
        }.getOrDefault(emptyList())
        if (id <= 0L && queueIds.isEmpty()) return null
        val pos = prefs.getLong("last_position_ms", 0L).coerceAtLeast(0L)
        val idx = prefs.getInt("last_queue_index", 0).coerceAtLeast(0)
        return PlaybackSnapshot(songId = id, positionMs = pos, queueIds = queueIds, queueIndex = idx)
    }

    private fun idsFromJsonList(a: JSONArray): List<Long> {
        val out = ArrayList<Long>(a.length())
        for (i in 0 until a.length()) out.add(a.getLong(i))
        return out
    }

    fun getLastTrack(): LastTrack? {
        val id = prefs.getLong("last_song_id", -1L)
        if (id <= 0L) return null
        val title = prefs.getString("last_song_title", null)?.takeIf { it.isNotBlank() } ?: return null
        val artist = MusicWidgetProvider.sanitizeArtist(prefs.getString("last_song_artist", null))
        return LastTrack(id, title, artist)
    }

    // ---------- playlists ----------
    fun createPlaylist(name: String, songIds: List<Long>): Long {
        val id = System.currentTimeMillis()
        _playlists.value = _playlists.value + Playlist(id, name.trim(), songIds.distinct())
        savePlaylists()
        return id
    }

    fun renamePlaylist(id: Long, name: String) {
        _playlists.value = _playlists.value.map { if (it.id == id) it.copy(name = name.trim()) else it }
        savePlaylists()
    }

    @Synchronized
    fun mergeTransferredPlaylist(name: String, songIds: List<Long>) {
        val cleanName = name.trim()
        if (cleanName.isBlank() || songIds.isEmpty()) return
        val existing = _playlists.value.firstOrNull { it.name.equals(cleanName, ignoreCase = true) }
        if (existing != null) {
            addToPlaylist(existing.id, songIds)
        } else {
            createPlaylist(cleanName, songIds)
        }
    }

    fun deletePlaylist(id: Long) {
        _playlists.value = _playlists.value.filter { it.id != id }
        savePlaylists()
    }

    fun addToPlaylist(id: Long, songIds: List<Long>) {
        _playlists.value = _playlists.value.map {
            if (it.id == id) it.copy(songIds = (it.songIds + songIds).distinct()) else it
        }
        savePlaylists()
    }

    fun removeFromPlaylist(id: Long, songId: Long) {
        _playlists.value = _playlists.value.map {
            if (it.id == id) it.copy(songIds = it.songIds.filter { s -> s != songId }) else it
        }
        savePlaylists()
    }

    // ---------- settings ----------
    fun updateSettings(f: (Settings) -> Settings) {
        val next = f(_settings.value)
        _settings.value = next.copy(themeId = normalizeThemeId(next.themeId))
        prefs.edit().putString("settings", settingsToJson(_settings.value).toString()).apply()
    }

    // ---------- backup ----------
    fun exportJson(): String = JSONObject().apply {
        put("version", 1)
        put("playlists", playlistsToJson(_playlists.value))
        put("favorites", JSONArray(_favorites.value.toList()))
        put("hidden", JSONArray(_hidden.value.toList()))
        put("plays", JSONObject(_plays.value.mapKeys { it.key.toString() }))
        put("last", JSONObject(_last.value.mapKeys { it.key.toString() }))
        put("history", historyToJson(_history.value))
        put("monthly_time_ms", JSONObject(_monthlyTimeMs.value))
        put("badges", JSONObject(_unlockedBadges.value))
        put("settings", settingsToJson(_settings.value))
    }.toString(2)

    fun importJson(text: String) {
        val o = JSONObject(text)
        _playlists.value = playlistsFromJson(o.optJSONArray("playlists") ?: JSONArray())
        savePlaylists()
        _favorites.value = idsFromJson(o.optJSONArray("favorites"))
        saveIds("favorites", _favorites.value)
        _hidden.value = idsFromJson(o.optJSONArray("hidden"))
        saveIds("hidden", _hidden.value)
        _plays.value = mapFromJson(o.optJSONObject("plays"))
        saveMap("plays", _plays.value)
        _last.value = mapFromJson(o.optJSONObject("last"))
        saveMap("last", _last.value)
        o.optJSONArray("history")?.let {
            _history.value = historyFromJson(it).takeLast(5000)
            saveHistory(_history.value)
        }
        o.optJSONObject("monthly_time_ms")?.let {
            _monthlyTimeMs.value = stringLongMapFromJson(it)
            saveStringLongMap("monthly_time_ms", _monthlyTimeMs.value)
        }
        o.optJSONObject("badges")?.let {
            _unlockedBadges.value = stringLongMapFromJson(it)
            saveStringLongMap("badges", _unlockedBadges.value)
        }
        o.optJSONObject("settings")?.let { j ->
            _settings.value = settingsFromJson(j)
            prefs.edit().putString("settings", j.toString()).apply()
        }
    }

    // ---------- (de)serialization ----------
    private fun idsFromJson(a: JSONArray?): Set<Long> {
        val out = LinkedHashSet<Long>()
        if (a != null) {
            for (i in 0 until a.length()) out.add(a.getLong(i))
        }
        return out
    }

    private fun mapFromJson(o: JSONObject?): Map<Long, Long> {
        val out = HashMap<Long, Long>()
        if (o != null) {
            val it = o.keys()
            while (it.hasNext()) {
                val k = it.next()
                val id = k.toLongOrNull() ?: continue
                out[id] = o.getLong(k)
            }
        }
        return out
    }

    private fun loadIds(key: String): Set<Long> =
        runCatching { idsFromJson(JSONArray(prefs.getString(key, "[]") ?: "[]")) }.getOrDefault(emptySet())

    private fun saveIds(key: String, ids: Collection<Long>) {
        prefs.edit().putString(key, JSONArray(ids.toList()).toString()).apply()
    }

    private fun loadMap(key: String): Map<Long, Long> =
        runCatching { mapFromJson(JSONObject(prefs.getString(key, "{}") ?: "{}")) }.getOrDefault(emptyMap())

    private fun saveMap(key: String, m: Map<Long, Long>) {
        prefs.edit().putString(key, JSONObject(m.mapKeys { it.key.toString() }).toString()).apply()
    }

    private fun stringLongMapFromJson(o: JSONObject?): Map<String, Long> {
        val out = HashMap<String, Long>()
        if (o != null) {
            val it = o.keys()
            while (it.hasNext()) {
                val k = it.next()
                out[k] = o.getLong(k)
            }
        }
        return out
    }

    private fun loadStringLongMap(key: String): Map<String, Long> =
        runCatching { stringLongMapFromJson(JSONObject(prefs.getString(key, "{}") ?: "{}")) }.getOrDefault(emptyMap())

    private fun saveStringLongMap(key: String, m: Map<String, Long>) {
        prefs.edit().putString(key, JSONObject(m).toString()).apply()
    }

    private fun historyToJson(list: List<PlayEvent>): JSONArray = JSONArray().apply {
        list.forEach { e ->
            put(JSONArray().put(e.songId).put(e.timestampMs).put(e.title).put(e.artist))
        }
    }

    private fun historyFromJson(arr: JSONArray): List<PlayEvent> {
        val out = ArrayList<PlayEvent>(arr.length())
        for (i in 0 until arr.length()) {
            val row = arr.optJSONArray(i) ?: continue
            if (row.length() < 2) continue
            out += PlayEvent(
                songId = row.getLong(0),
                timestampMs = row.getLong(1),
                title = row.optString(2, ""),
                artist = row.optString(3, ""),
            )
        }
        return out
    }

    private fun loadOrSeedHistory(): List<PlayEvent> {
        val raw = prefs.getString("history", null)
        if (raw != null) {
            return runCatching { historyFromJson(JSONArray(raw)) }.getOrDefault(emptyList())
        }
        val seeded = ArrayList<PlayEvent>()
        _last.value.forEach { (id, ts) ->
            if (ts > 0L) {
                val count = (_plays.value[id] ?: 1L).coerceIn(1L, 100L).toInt()
                repeat(count) { seeded += PlayEvent(id, ts, "", "") }
            }
        }
        seeded.sortBy { it.timestampMs }
        val trimmed = seeded.takeLast(5000)
        if (trimmed.isNotEmpty()) saveHistory(trimmed)
        return trimmed
    }

    private fun saveHistory(list: List<PlayEvent>) {
        prefs.edit().putString("history", historyToJson(list).toString()).apply()
    }

    private fun playlistsToJson(list: List<Playlist>): JSONArray {
        val arr = JSONArray()
        list.forEach { p ->
            arr.put(JSONObject().put("id", p.id).put("name", p.name).put("songs", JSONArray(p.songIds)))
        }
        return arr
    }

    private fun playlistsFromJson(arr: JSONArray): List<Playlist> {
        val out = ArrayList<Playlist>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            out += Playlist(o.getLong("id"), o.getString("name"), idsFromJson(o.optJSONArray("songs")).toList())
        }
        return out
    }

    private fun loadPlaylists(): List<Playlist> =
        runCatching { playlistsFromJson(JSONArray(prefs.getString("playlists", "[]"))) }.getOrDefault(emptyList())

    private fun savePlaylists() {
        prefs.edit().putString("playlists", playlistsToJson(_playlists.value).toString()).apply()
    }

    private fun settingsToJson(s: Settings) = JSONObject()
        .put("themeId", s.themeId).put("playerStyle", s.playerStyle).put("playerBg", s.playerBg)
        .put("appBg", s.appBg).put("dim", s.dim.toDouble()).put("bgVersion", s.bgVersion)
        .put("sortKey", s.sortKey).put("sortAsc", s.sortAsc).put("minDurationSec", s.minDurationSec)
        .put("excludedFolders", JSONArray(s.excludedFolders.toList()))
        .put("keepScreenOn", s.keepScreenOn)

    private fun settingsFromJson(j: JSONObject): Settings {
        val d = Settings()
        val ex = HashSet<String>()
        j.optJSONArray("excludedFolders")?.let { a -> for (i in 0 until a.length()) ex.add(a.getString(i)) }
        return Settings(
            themeId = normalizeThemeId(j.optString("themeId", d.themeId)),
            playerStyle = j.optString("playerStyle", d.playerStyle),
            playerBg = j.optString("playerBg", d.playerBg),
            appBg = j.optString("appBg", d.appBg),
            dim = j.optDouble("dim", d.dim.toDouble()).toFloat(),
            bgVersion = j.optInt("bgVersion", d.bgVersion),
            sortKey = j.optString("sortKey", d.sortKey),
            sortAsc = j.optBoolean("sortAsc", d.sortAsc),
            minDurationSec = j.optInt("minDurationSec", d.minDurationSec),
            excludedFolders = ex,
            keepScreenOn = j.optBoolean("keepScreenOn", d.keepScreenOn),
        )
    }

    private fun loadSettings(): Settings =
        runCatching { settingsFromJson(JSONObject(prefs.getString("settings", "{}") ?: "{}")) }.getOrDefault(Settings())
}
