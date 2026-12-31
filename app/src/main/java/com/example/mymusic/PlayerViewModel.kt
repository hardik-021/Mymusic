package com.example.mymusic

import android.app.Application
import android.content.ComponentName
import android.content.IntentSender
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

data class PlayerUi(
    val current: Song? = null,
    val isPlaying: Boolean = false,
    val durationMs: Long = 0L,
    val shuffle: Boolean = false,
    val repeat: Int = Player.REPEAT_MODE_OFF,
    val speed: Float = 1f,
    val queue: List<Song> = emptyList(),
    val index: Int = 0,
)

class PlayerViewModel(app: Application) : AndroidViewModel(app) {
    private val ctx get() = getApplication<Application>()
    val store = Store.get(app)

    // ---------------- library ----------------
    private val allSongs = MutableStateFlow<List<Song>>(emptyList())
    private val genreMap = MutableStateFlow<Map<String, List<Long>>>(emptyMap())
    private val byIdAll = MutableStateFlow<Map<Long, Song>>(emptyMap())

    val settings: StateFlow<Settings> = store.settings
    val playlists: StateFlow<List<Playlist>> = store.playlists
    val favorites: StateFlow<Set<Long>> = store.favorites

    val songs: StateFlow<List<Song>> = combine(allSongs, store.hidden, store.settings) { all, hidden, st ->
        Library.filterAndSort(all, hidden, st)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val hiddenSongs: StateFlow<List<Song>> = combine(allSongs, store.hidden) { all, hidden ->
        all.filter { it.id in hidden }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val folderChoices: StateFlow<List<FolderItem>> = allSongs.map { all ->
        all.groupBy { it.folder }.map { (p, s) -> FolderItem(p, folderDisplayName(p), s) }
            .sortedBy { it.name.lowercase() }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val albums: StateFlow<List<AlbumItem>> = songs.map { list ->
        list.groupBy { it.albumId }
            .map { (id, s) -> AlbumItem(id, s.first().album, s.first().artist, s) }
            .sortedBy { it.name.lowercase() }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val artists: StateFlow<List<ArtistItem>> = songs.map { list ->
        list.groupBy { it.artist }.map { (n, s) -> ArtistItem(n, s) }.sortedBy { it.name.lowercase() }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val folders: StateFlow<List<FolderItem>> = songs.map { list ->
        list.groupBy { it.folder }.map { (p, s) -> FolderItem(p, folderDisplayName(p), s) }
            .sortedBy { it.name.lowercase() }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val genres: StateFlow<List<GenreItem>> = combine(songs, genreMap) { list, g ->
        val byId = list.associateBy { it.id }
        g.mapNotNull { (name, ids) ->
            val s = ids.mapNotNull { byId[it] }
            if (s.isEmpty()) null else GenreItem(name, s)
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val favSongs: StateFlow<List<Song>> = combine(songs, store.favorites) { s, f -> s.filter { it.id in f } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val recentAdded: StateFlow<List<Song>> = songs.map { it.sortedByDescending { s -> s.dateAdded }.take(30) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val mostPlayed: StateFlow<List<Song>> = combine(songs, store.plays) { s, p ->
        s.filter { (p[it.id] ?: 0L) > 0L }.sortedByDescending { p[it.id] ?: 0L }.take(30)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val recentPlayed: StateFlow<List<Song>> = combine(songs, store.lastPlayed) { s, l ->
        s.filter { (l[it.id] ?: 0L) > 0L }.sortedByDescending { l[it.id] ?: 0L }.take(30)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val history: StateFlow<List<PlayEvent>> = store.history
    val monthlyTimeMs: StateFlow<Map<String, Long>> = store.monthlyTimeMs
    val recapMonths: StateFlow<List<String>> = combine(store.history, store.monthlyTimeMs) { h, t ->
        availableRecapMonths(h, t)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, listOf(currentMonthKey()))
    val currentMonthRecap: StateFlow<MonthlyRecap> = combine(store.history, store.monthlyTimeMs, byIdAll) { h, t, byId ->
        computeMonthlyRecap(currentMonthKey(), h, t, byId)
    }.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        MonthlyRecap(currentMonthKey(), formatMonthLabel(currentMonthKey()), 0, 0L, 0, 0, emptyList(), emptyList(), emptyList()),
    )

    val badges: StateFlow<List<BadgeProgress>> = combine(
        combine(store.history, store.monthlyTimeMs, store.favorites) { h, t, f -> Triple(h, t, f) },
        combine(store.playlists, byIdAll, store.unlockedBadges) { p, byId, u -> Triple(p, byId, u) },
    ) { (h, t, f), (p, byId, u) ->
        computeBadges(h, t, f, p, byId, u)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private var badgesSyncedOnce = false

    init {
        viewModelScope.launch {
            badges.collect { list ->
                if (list.isEmpty()) return@collect
                val newly = store.markBadgesUnlocked(list.filter { it.unlocked }.map { it.id })
                if (badgesSyncedOnce && newly.isNotEmpty()) {
                    val firstTitle = list.firstOrNull { it.id == newly.first() }?.title
                    if (firstTitle != null) _status.tryEmit("Badge unlocked: $firstTitle")
                }
                badgesSyncedOnce = true
            }
        }
    }

    fun flushListeningTime() {
        PlaybackService.active?.flushActiveListeningTime()
    }

    // ---------------- player ----------------
    private val _ui = MutableStateFlow(PlayerUi())
    val ui: StateFlow<PlayerUi> = _ui.asStateFlow()
    val sleepState: StateFlow<SleepTimerState> = PlaybackService.sleepState
    val sleepRemaining: StateFlow<Long?> = PlaybackService.sleepState.map {
        if (it.active) it.remainingMs else null
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)
    private var controller: MediaController? = null
    private var connecting = false
    private var pendingPlay: Pair<List<Song>, Int>? = null
    private var pendingShuffle: Boolean = false
    private var libraryLoadedOnce = false
    private var restoredOnce = false
    private var cachedQueue: List<Song> = emptyList()

    // ---------------- messages / dialogs ----------------
    private val _artVersion = MutableStateFlow(0)
    val artVersion: StateFlow<Int> = _artVersion.asStateFlow()
    private val _busy = MutableStateFlow<String?>(null)
    val busy: StateFlow<String?> = _busy.asStateFlow()
    private val _status = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val status: SharedFlow<String> = _status.asSharedFlow()
    private val _writeRequests = MutableSharedFlow<IntentSender>(extraBufferCapacity = 1)
    val writeRequests: SharedFlow<IntentSender> = _writeRequests.asSharedFlow()
    private var pendingAction: (() -> Unit)? = null

    private val listener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) =
            sync(events.contains(Player.EVENT_TIMELINE_CHANGED))

        override fun onPlayerError(error: PlaybackException) {
            _status.tryEmit("Couldn't play that audio file")
        }
    }

    fun ensureConnected() {
        if (controller != null || connecting) return
        connecting = true
        val token = SessionToken(ctx, ComponentName(ctx, PlaybackService::class.java))
        val future = MediaController.Builder(ctx, token).buildAsync()
        future.addListener({
            connecting = false
            try {
                controller = future.get().also { it.addListener(listener) }
                sync(true)
                val queuedPlay = pendingPlay
                val queuedShuffle = pendingShuffle
                if (queuedPlay != null) {
                    pendingPlay = null
                    pendingShuffle = false
                    restoredOnce = true
                    if (queuedShuffle) controller?.shuffleModeEnabled = true
                    play(queuedPlay.first, queuedPlay.second)
                } else {
                    maybeRestoreLastSession()
                }
            } catch (e: Exception) {
                _status.tryEmit("Couldn't start the player service")
            }
        }, ContextCompat.getMainExecutor(ctx))
    }

    private fun sync(rebuildQueue: Boolean = false) {
        val c = controller ?: return
        if (rebuildQueue) {
            cachedQueue = (0 until c.mediaItemCount).mapNotNull { i ->
                c.getMediaItemAt(i).mediaId.toLongOrNull()?.let { byIdAll.value[it] }
            }
        }
        val id = c.currentMediaItem?.mediaId?.toLongOrNull()
        _ui.value = PlayerUi(
            current = id?.let { byIdAll.value[it] },
            isPlaying = c.isPlaying,
            durationMs = c.duration.coerceAtLeast(0L),
            shuffle = c.shuffleModeEnabled,
            repeat = c.repeatMode,
            speed = c.playbackParameters.speed,
            queue = cachedQueue,
            index = c.currentMediaItemIndex,
        )
    }

    fun loadLibrary() {
        viewModelScope.launch {
            val minSec = store.settings.value.minDurationSec
            val (list, genres) = withContext(Dispatchers.IO) {
                Library.load(ctx, minSec) to runCatching { Library.loadGenres(ctx) }.getOrDefault(emptyMap())
            }
            allSongs.value = list
            byIdAll.value = list.associateBy { it.id }
            genreMap.value = genres
            libraryLoadedOnce = true
            sync(true)
            maybeRestoreLastSession()
        }
    }

    private fun songFileExists(song: Song): Boolean = runCatching {
        ctx.contentResolver.openAssetFileDescriptor(song.uri, "r")?.use { true } ?: false
    }.getOrDefault(false)

    private fun resolveRestoredIndex(queue: List<Song>, savedSongId: Long, savedIndex: Int): Int {
        if (savedIndex in queue.indices && queue[savedIndex].id == savedSongId) return savedIndex
        val matchingIndices = queue.indices.filter { queue[it].id == savedSongId }
        if (matchingIndices.isNotEmpty()) {
            return matchingIndices.minByOrNull { kotlin.math.abs(it - savedIndex) } ?: matchingIndices.first()
        }
        return savedIndex.coerceIn(0, queue.lastIndex)
    }

    private fun maybeRestoreLastSession() {
        val c = controller ?: return
        if (!libraryLoadedOnce || restoredOnce) return
        if (c.mediaItemCount > 0) {
            restoredOnce = true
            return
        }
        val snap = store.getPlaybackSnapshot()
        if (snap == null) {
            restoredOnce = true
            return
        }
        restoredOnce = true
        viewModelScope.launch {
            val byId = byIdAll.value
            val rawQueueIds = if (snap.queueIds.isNotEmpty()) snap.queueIds else listOf(snap.songId)
            val resolved = withContext(Dispatchers.IO) {
                val available = rawQueueIds.mapNotNull { id ->
                    byId[id]?.takeIf { songFileExists(it) }
                }
                if (available.isEmpty()) return@withContext null
                val targetIdx = resolveRestoredIndex(available, snap.songId, snap.queueIndex)
                val targetSong = available[targetIdx]
                val sameSong = targetSong.id == snap.songId
                val posMs = if (sameSong) {
                    snap.positionMs.coerceIn(0L, (targetSong.durationMs - 500L).coerceAtLeast(0L))
                } else {
                    0L
                }
                Triple(available, targetIdx, posMs)
            }
            if (resolved == null) {
                store.clearPlaybackSnapshot()
                sync(true)
                return@launch
            }
            if (controller !== c || c.mediaItemCount > 0) return@launch
            val (queue, idx, posMs) = resolved
            val av = _artVersion.value
            PlaybackService.suppressSnapshotSave = true
            PlaybackService.restoredSessionPendingResume = true
            c.playWhenReady = false
            c.setMediaItems(queue.map { it.toMediaItem(av) }, idx, posMs)
            if (!PlaybackService.userDisabledShuffleInSession) {
                c.shuffleModeEnabled = true
            }
            c.prepare()
            sync(true)
            delay(1500L)
            PlaybackService.suppressSnapshotSave = false
        }
    }

    fun saveSnapshotNow(syncWrite: Boolean = false) {
        val c = controller ?: return
        if (c.mediaItemCount == 0) return
        val item = c.currentMediaItem ?: return
        val id = item.mediaId.toLongOrNull() ?: return
        val title = item.mediaMetadata.title?.toString()?.takeIf { it.isNotBlank() } ?: "MyMusic"
        val artist = item.mediaMetadata.artist?.toString()?.takeIf { it.isNotBlank() } ?: "Unknown artist"
        val queueIds = ArrayList<Long>(c.mediaItemCount)
        for (i in 0 until c.mediaItemCount) {
            c.getMediaItemAt(i).mediaId.toLongOrNull()?.let { queueIds.add(it) }
        }
        if (queueIds.isEmpty()) return
        store.savePlaybackSnapshot(
            songId = id,
            title = title,
            artist = artist,
            positionMs = c.currentPosition.coerceAtLeast(0L),
            queueIds = queueIds,
            queueIndex = c.currentMediaItemIndex.coerceIn(0, queueIds.lastIndex),
            sync = syncWrite,
        )
    }

    // ---------------- transport ----------------
    fun play(list: List<Song>, index: Int) {
        if (list.isEmpty()) return
        val c = controller ?: run {
            pendingPlay = list to index
            ensureConnected()
            return
        }
        restoredOnce = true
        PlaybackService.suppressSnapshotSave = false
        PlaybackService.restoredSessionPendingResume = false
        val av = _artVersion.value
        c.playWhenReady = true
        c.setMediaItems(list.map { it.toMediaItem(av) }, index.coerceIn(0, list.lastIndex), 0L)
        c.prepare()
        c.play()
    }

    fun playShuffled(list: List<Song>) {
        if (list.isEmpty()) return
        PlaybackService.userDisabledShuffleInSession = false
        val c = controller
        if (c != null) {
            c.shuffleModeEnabled = true
            pendingShuffle = false
        } else {
            pendingShuffle = true
        }
        play(list, (list.indices).random())
    }

    fun togglePlay() {
        controller?.let {
            if (it.isPlaying) {
                it.pause()
            } else {
                if (it.playbackState == Player.STATE_IDLE) it.prepare()
                it.play()
            }
        }
    }
    fun next() { controller?.seekToNextMediaItem() }
    fun prev() { controller?.seekToPrevious() }
    fun seekTo(ms: Long) { controller?.seekTo(ms) }
    fun positionMs(): Long = controller?.currentPosition?.coerceAtLeast(0L) ?: 0L
    fun toggleShuffle() {
        controller?.let {
            val next = !it.shuffleModeEnabled
            it.shuffleModeEnabled = next
            PlaybackService.userDisabledShuffleInSession = !next
            PlaybackService.restoredSessionPendingResume = false
        }
    }
    fun setSpeed(speed: Float) { controller?.setPlaybackParameters(PlaybackParameters(speed, 1f)) }
    fun cycleRepeat() {
        val c = controller ?: return
        c.repeatMode = when (c.repeatMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }
    }

    // ---------------- queue ----------------
    fun playNext(song: Song) {
        val c = controller ?: return
        if (c.mediaItemCount == 0) play(listOf(song), 0)
        else { c.addMediaItem(c.currentMediaItemIndex + 1, song.toMediaItem(_artVersion.value)); _status.tryEmit("Will play next") }
    }

    fun addToQueue(song: Song) {
        val c = controller ?: return
        if (c.mediaItemCount == 0) play(listOf(song), 0)
        else { c.addMediaItem(song.toMediaItem(_artVersion.value)); _status.tryEmit("Added to queue") }
    }

    fun playQueueIndex(i: Int) {
        controller?.let { c ->
            if (i in 0 until c.mediaItemCount) {
                c.seekTo(i, 0L)
                c.prepare()
                c.play()
            }
        }
    }
    fun removeFromQueue(i: Int) {
        controller?.let { c ->
            if (i in 0 until c.mediaItemCount) c.removeMediaItem(i)
        }
    }
    fun moveInQueue(from: Int, to: Int) {
        val c = controller ?: return
        if (from in 0 until c.mediaItemCount && to in 0 until c.mediaItemCount && from != to) {
            c.moveMediaItem(from, to)
        }
    }
    fun clearQueue() {
        controller?.clearMediaItems()
        store.clearPlaybackSnapshot()
    }

    // ---------------- sleep timer ----------------
    fun setSleepTimer(minutes: Int?) {
        if (minutes == null || minutes <= 0) cancelSleepTimer()
        else startSleepTimerDuration(minutes * 60_000L)
    }

    fun startSleepTimerDuration(durationMs: Long) {
        if (durationMs <= 0L) {
            cancelSleepTimer()
            return
        }
        ensureConnected()
        PlaybackService.startDurationSleepTimer(durationMs)
    }

    fun startSleepTimerEndOfSong() {
        ensureConnected()
        PlaybackService.startSongEndSleepTimer()
    }

    fun cancelSleepTimer() {
        PlaybackService.cancelSleepTimer()
    }

    // ---------------- favorites / playlists / hidden ----------------
    fun toggleFavorite(id: Long) = store.toggleFavorite(id)
    fun hide(song: Song, quiet: Boolean = false) {
        store.hide(song.id)
        if (!quiet) _status.tryEmit("Song hidden. Unhide it in Settings.")
    }
    fun unhide(song: Song) = store.unhide(song.id)
    fun createPlaylist(name: String, songs: List<Song>) {
        if (name.isBlank()) return
        store.createPlaylist(name, songs.map { it.id })
        _status.tryEmit("Playlist created")
    }
    fun renamePlaylist(id: Long, name: String) { if (name.isNotBlank()) store.renamePlaylist(id, name) }
    fun deletePlaylist(id: Long) = store.deletePlaylist(id)
    fun addToPlaylist(playlistId: Long, songs: List<Song>) {
        store.addToPlaylist(playlistId, songs.map { it.id })
        _status.tryEmit("Added to playlist")
    }
    fun removeFromPlaylist(playlistId: Long, song: Song) = store.removeFromPlaylist(playlistId, song.id)

    // ---------------- settings ----------------
    fun updateSettings(f: (Settings) -> Settings) = store.updateSettings(f)
    fun setMinDuration(sec: Int) { store.updateSettings { it.copy(minDurationSec = sec) }; loadLibrary() }

    fun setCustomBackground(image: Uri) {
        viewModelScope.launch {
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    val bytes = TagWriter.prepareBackground(ctx, image)
                    File(ctx.filesDir, "custom_bg.jpg").writeBytes(bytes)
                }.isSuccess
            }
            if (ok) store.updateSettings { it.copy(bgVersion = it.bgVersion + 1) }
            else _status.tryEmit("Couldn't open that picture. Try another one.")
        }
    }

    fun notify(msg: String) {
        _status.tryEmit(msg)
    }

    fun setAsRingtone(song: Song) {
        viewModelScope.launch {
            val res = withContext(Dispatchers.IO) { RingtoneSetter.setAsRingtone(ctx, song) }
            res.onSuccess {
                _status.tryEmit("Ringtone set to ${song.title}")
            }.onFailure {
                _status.tryEmit("Couldn't set this song as your ringtone.")
            }
        }
    }

    fun exportBackup(uri: Uri) {
        viewModelScope.launch {
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    ctx.contentResolver.openOutputStream(uri, "wt")!!.use { it.write(store.exportJson().toByteArray()) }
                }.isSuccess
            }
            _status.tryEmit(if (ok) "Backup saved" else "Backup failed")
        }
    }

    fun importBackup(uri: Uri) {
        viewModelScope.launch {
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    val text = ctx.contentResolver.openInputStream(uri)!!.use { it.readBytes().decodeToString() }
                    store.importJson(text)
                }.isSuccess
            }
            if (ok) loadLibrary()
            _status.tryEmit(if (ok) "Backup restored" else "That file isn't a valid backup")
        }
    }

    // ---------------- editing files (tags, cover art, delete) ----------------
    /** Shows Android's "allow MyMusic to modify these files?" dialog, then runs [action]. */
    private fun requestWrite(targets: List<Song>, action: () -> Unit) {
        pendingAction = action
        val sender = MediaStore.createWriteRequest(ctx.contentResolver, targets.map { it.uri }).intentSender
        _writeRequests.tryEmit(sender)
    }

    fun requestDelete(targets: List<Song>) {
        val targetIds = targets.map { it.id }.toSet()
        val finishDelete: () -> Unit = {
            val c = controller
            if (c != null) {
                for (i in (c.mediaItemCount - 1) downTo 0) {
                    val mid = c.getMediaItemAt(i).mediaId.toLongOrNull()
                    if (mid != null && mid in targetIds) c.removeMediaItem(i)
                }
                sync(true)
            }
            loadLibrary()
            _status.tryEmit("Deleted")
        }
        if (Build.VERSION.SDK_INT >= 30) {
            pendingAction = finishDelete
            val sender = MediaStore.createDeleteRequest(ctx.contentResolver, targets.map { it.uri }).intentSender
            _writeRequests.tryEmit(sender)
        } else {
            viewModelScope.launch {
                withContext(Dispatchers.IO) {
                    targets.forEach { runCatching { ctx.contentResolver.delete(it.uri, null, null) } }
                }
                finishDelete()
            }
        }
    }

    fun onWriteResult(granted: Boolean) {
        val a = pendingAction
        pendingAction = null
        if (!granted) { _status.tryEmit("Cancelled. Nothing was changed."); return }
        a?.invoke()
    }

    fun saveCroppedSongCover(song: Song, jpeg: ByteArray) {
        viewModelScope.launch {
            _busy.value = "Saving cover…"
            val canEmbed = withContext(Dispatchers.IO) {
                runCatching { TagWriter.supportsEmbeddedCover(ctx, song) }.getOrDefault(false)
            }
            _busy.value = null
            if (canEmbed) {
                requestWrite(listOf(song)) { runEdit(listOf(song), TagEdit(cover = jpeg)) }
            } else {
                val ok = withContext(Dispatchers.IO) {
                    runCatching { com.example.mymusic.ui.ArtLoader.saveSongCover(ctx, song.id, jpeg) }.isSuccess
                }
                if (ok) {
                    refreshArtworkEverywhere(setOf(song.id), null)
                    _status.tryEmit("This audio file can't store embedded cover art — saved inside MyMusic only.")
                } else {
                    _status.tryEmit("Couldn't save cover: this file can't store cover art or is read-only.")
                }
            }
        }
    }

    fun saveCollectionCover(coverKey: String, jpeg: ByteArray) {
        viewModelScope.launch {
            val ok = withContext(Dispatchers.IO) {
                runCatching { com.example.mymusic.ui.ArtLoader.saveCollectionCover(ctx, coverKey, jpeg) }.isSuccess
            }
            if (ok) {
                _artVersion.value += 1
                PlaybackService.notifyLibraryChanged(ctx, _artVersion.value)
                _status.tryEmit("Cover saved")
            } else {
                _status.tryEmit("Couldn't save that cover.")
            }
        }
    }

    fun removeCollectionCover(coverKey: String) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                runCatching { com.example.mymusic.ui.ArtLoader.removeCollectionCover(ctx, coverKey) }
            }
            _artVersion.value += 1
            PlaybackService.notifyLibraryChanged(ctx, _artVersion.value)
            _status.tryEmit("Cover removed")
        }
    }

    fun editTags(song: Song, edit: TagEdit) {
        requestWrite(listOf(song)) { runEdit(listOf(song), edit) }
    }

    private fun refreshArtworkEverywhere(targetIds: Set<Long>, edit: TagEdit?) {
        targetIds.forEach { com.example.mymusic.ui.ArtLoader.evictSong(it) }
        val c = controller
        val curId = c?.currentMediaItem?.mediaId?.toLongOrNull()
        _artVersion.value += 1
        val av = _artVersion.value
        PlaybackService.artVersion = av
        if (c != null) {
            val curIdx = c.currentMediaItemIndex
            for (i in 0 until c.mediaItemCount) {
                val id = c.getMediaItemAt(i).mediaId.toLongOrNull() ?: continue
                if (id in targetIds) {
                    val base = byIdAll.value[id] ?: continue
                    val updated = if (edit != null) {
                        base.copy(
                            title = edit.title?.trim()?.ifBlank { base.displayName.substringBeforeLast('.') } ?: base.title,
                            artist = edit.artist?.trim()?.ifBlank { "Unknown artist" } ?: base.artist,
                            album = edit.album?.trim()?.ifBlank { "Unknown album" } ?: base.album,
                        )
                    } else base
                    if (id == curId) store.saveLastTrack(updated.id, updated.title, updated.artist)
                    if (i == curIdx) {
                        val pos = c.currentPosition.coerceAtLeast(0L)
                        val wasPlaying = c.isPlaying
                        c.replaceMediaItem(i, updated.toMediaItem(av))
                        c.seekTo(i, pos)
                        if (!wasPlaying) c.pause()
                    } else {
                        c.replaceMediaItem(i, updated.toMediaItem(av))
                    }
                }
            }
            sync(true)
        }
        PlaybackService.notifyLibraryChanged(ctx, av)
    }

    private fun runEdit(targets: List<Song>, edit: TagEdit) {
        viewModelScope.launch {
            val c = controller
            val curId = c?.currentMediaItem?.mediaId?.toLongOrNull()
            val resume = if (c != null && curId != null && targets.any { it.id == curId })
                Triple(c.currentMediaItemIndex, c.currentPosition, c.isPlaying) else null
            if (resume != null) c?.stop() // don't rewrite a file the player has open

            var okEmbedded = 0
            var okInApp = 0
            var failed = 0
            withContext(Dispatchers.IO) {
                targets.forEachIndexed { i, song ->
                    _busy.value = if (targets.size == 1) "Saving…" else "Saving ${i + 1}/${targets.size}…"
                    TagWriter.write(ctx, song, edit)
                        .onSuccess { outcome ->
                            if (outcome == CoverWriteOutcome.SAVED_IN_APP) okInApp++ else okEmbedded++
                        }
                        .onFailure { failed++ }
                }
            }
            _busy.value = null
            targets.forEach { com.example.mymusic.ui.ArtLoader.evictSong(it.id) }
            _artVersion.value += 1
            val av = _artVersion.value
            PlaybackService.artVersion = av
            if (resume != null && c != null) {
                val curSong = targets.firstOrNull { it.id == curId }?.let { s ->
                    s.copy(
                        title = edit.title?.trim()?.ifBlank { s.displayName.substringBeforeLast('.') } ?: s.title,
                        artist = edit.artist?.trim()?.ifBlank { "Unknown artist" } ?: s.artist,
                        album = edit.album?.trim()?.ifBlank { "Unknown album" } ?: s.album,
                    )
                }
                if (curSong != null && resume.first in 0 until c.mediaItemCount) {
                    store.saveLastTrack(curSong.id, curSong.title, curSong.artist)
                    c.replaceMediaItem(resume.first, curSong.toMediaItem(av))
                }
                c.prepare()
                c.seekTo(resume.first, resume.second)
                if (resume.third) c.play()
                sync(true)
            }
            PlaybackService.notifyLibraryChanged(ctx, av)
            val isCoverOnly = edit.cover != null && edit.title == null && edit.artist == null
            _status.tryEmit(
                when {
                    failed == 0 && okInApp > 0 -> "This audio file can't store embedded cover art — saved inside MyMusic only."
                    failed == 0 && isCoverOnly -> "Cover saved"
                    failed == 0 -> "Saved changes"
                    isCoverOnly -> "Couldn't save cover: this file can't store cover art or is read-only."
                    else -> "Couldn't save changes to this song file."
                }
            )
            delay(1200)
            loadLibrary()
            if (c != null) {
                val targetIds = targets.map { it.id }.toSet()
                val curIdx = c.currentMediaItemIndex
                for (i in 0 until c.mediaItemCount) {
                    if (i == curIdx && resume != null) continue
                    val id = c.getMediaItemAt(i).mediaId.toLongOrNull() ?: continue
                    if (id in targetIds) {
                        byIdAll.value[id]?.let { updated -> c.replaceMediaItem(i, updated.toMediaItem(av)) }
                    }
                }
            }
        }
    }

    override fun onCleared() {
        saveSnapshotNow(syncWrite = true)
        controller?.release()
        super.onCleared()
    }
}
