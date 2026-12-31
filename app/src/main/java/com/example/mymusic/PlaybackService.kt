package com.example.mymusic

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.provider.MediaStore
import androidx.annotation.OptIn
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.Timeline
import androidx.media3.common.util.BitmapLoader
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.CacheBitmapLoader
import androidx.media3.session.CommandButton
import androidx.media3.session.DefaultMediaNotificationProvider
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionResult
import com.example.mymusic.ui.ArtLoader
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.ListeningExecutorService
import com.google.common.util.concurrent.MoreExecutors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.Executors

data class SleepTimerState(
    val active: Boolean = false,
    val stopAtSongEnd: Boolean = false,
    val remainingMs: Long? = null,
)

class PlaybackService : MediaSessionService() {
    companion object {
        const val ACTION_FAVORITE = "com.example.mymusic.action.FAVORITE"
        const val ACTION_REPEAT = "com.example.mymusic.action.REPEAT"
        const val ACTION_SHUFFLE = "com.example.mymusic.action.SHUFFLE"
        const val EXTRA_OPEN_NOW_PLAYING = "open_now_playing"
        const val CHANNEL_ID = "mymusic_playback"
        const val NOTIF_ID = 1001

        @Volatile
        var active: PlaybackService? = null

        @Volatile
        var artVersion: Int = 0

        @Volatile
        var suppressSnapshotSave: Boolean = false

        @Volatile
        var restoredSessionPendingResume: Boolean = false

        @Volatile
        var userDisabledShuffleInSession: Boolean = false

        private val _sleepState = MutableStateFlow(SleepTimerState())
        val sleepState: StateFlow<SleepTimerState> = _sleepState.asStateFlow()

        @Volatile
        private var sleepDeadlineElapsedMs: Long? = null

        @Volatile
        private var sleepAtSongEnd: Boolean = false

        fun startDurationSleepTimer(durationMs: Long) {
            if (durationMs <= 0L) {
                cancelSleepTimer()
                return
            }
            sleepAtSongEnd = false
            val deadline = SystemClock.elapsedRealtime() + durationMs
            sleepDeadlineElapsedMs = deadline
            _sleepState.value = SleepTimerState(active = true, stopAtSongEnd = false, remainingMs = durationMs)
            active?.restartSleepTicker()
        }

        fun startSongEndSleepTimer() {
            sleepDeadlineElapsedMs = null
            sleepAtSongEnd = true
            val p = active?.session?.player
            val rem = if (p != null && p.duration > 0L) (p.duration - p.currentPosition).coerceAtLeast(0L) else null
            _sleepState.value = SleepTimerState(active = true, stopAtSongEnd = true, remainingMs = rem)
            active?.restartSleepTicker()
        }

        fun cancelSleepTimer() {
            sleepDeadlineElapsedMs = null
            sleepAtSongEnd = false
            _sleepState.value = SleepTimerState()
            active?.sleepTickerJob?.cancel()
            active?.sleepTickerJob = null
        }

        fun notifyLibraryChanged(ctx: Context, newArtVersion: Int) {
            artVersion = newArtVersion
            active?.syncWidget() ?: MusicWidgetProvider.refreshAll(ctx)
        }
    }

    private var session: MediaSession? = null
    private lateinit var store: Store
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var bitmapExecutor: ListeningExecutorService? = null
    private var loadJob: Job? = null
    private var widgetTickerJob: Job? = null
    private var sleepTickerJob: Job? = null
    private var playStartedAtElapsedMs: Long? = null

    @OptIn(UnstableApi::class)
    override fun onCreate() {
        super.onCreate()
        active = this
        EqEngine.init(applicationContext)
        store = Store.get(applicationContext)
        ensureChannel()

        setMediaNotificationProvider(
            DefaultMediaNotificationProvider.Builder(this)
                .setChannelId(CHANNEL_ID)
                .setNotificationId(NOTIF_ID)
                .build()
                .apply {
                    setSmallIcon(R.drawable.ic_notification)
                }
        )

        val player = ExoPlayer.Builder(this)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                    .build(),
                /* handleAudioFocus = */ true
            )
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_LOCAL)
            .build()

        player.addListener(object : Player.Listener {
            override fun onAudioSessionIdChanged(audioSessionId: Int) = EqEngine.attach(audioSessionId)
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY || playbackState == Player.STATE_ENDED) {
                    suppressSnapshotSave = false
                }
                if (playbackState == Player.STATE_ENDED && sleepAtSongEnd) {
                    triggerSongEndSleep(player)
                }
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                if (sleepAtSongEnd && (reason == Player.MEDIA_ITEM_TRANSITION_REASON_AUTO || reason == Player.MEDIA_ITEM_TRANSITION_REASON_REPEAT)) {
                    triggerSongEndSleep(player)
                }
                flushActiveListeningTime()
                mediaItem?.let { item ->
                    val id = item.mediaId.toLongOrNull()
                    if (id != null) {
                        val title = item.mediaMetadata.title?.toString()?.takeIf { it.isNotBlank() } ?: "MyMusic"
                        val artist = item.mediaMetadata.artist?.toString()?.takeIf { it.isNotBlank() } ?: "Unknown artist"
                        if (player.playWhenReady) {
                            store.recordPlay(id, title, artist)
                        }
                        if (!suppressSnapshotSave) {
                            saveCurrentSnapshot(player)
                        } else {
                            store.saveLastTrack(id, title, artist)
                        }
                    }
                }
                refreshButtons()
                syncWidget()
            }

            override fun onMediaMetadataChanged(mediaMetadata: MediaMetadata) {
                refreshButtons()
                syncWidget()
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                if (isPlaying) {
                    suppressSnapshotSave = false
                    if (restoredSessionPendingResume) {
                        restoredSessionPendingResume = false
                        if (!userDisabledShuffleInSession && !player.shuffleModeEnabled) {
                            player.shuffleModeEnabled = true
                        }
                    }
                    if (playStartedAtElapsedMs == null) {
                        playStartedAtElapsedMs = SystemClock.elapsedRealtime()
                    }
                    startWidgetTicker()
                } else {
                    flushActiveListeningTime()
                    playStartedAtElapsedMs = null
                    widgetTickerJob?.cancel()
                    widgetTickerJob = null
                    if (!suppressSnapshotSave) {
                        saveCurrentSnapshot(player)
                    }
                }
                syncWidget()
            }

            override fun onPositionDiscontinuity(
                oldPosition: Player.PositionInfo,
                newPosition: Player.PositionInfo,
                reason: Int,
            ) {
                if (sleepAtSongEnd && reason == Player.DISCONTINUITY_REASON_AUTO_TRANSITION) {
                    triggerSongEndSleep(player)
                }
                if (!suppressSnapshotSave && reason == Player.DISCONTINUITY_REASON_SEEK) {
                    saveCurrentSnapshot(player)
                }
            }

            override fun onTimelineChanged(timeline: Timeline, reason: Int) {
                if (!suppressSnapshotSave) {
                    saveCurrentSnapshot(player)
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                suppressSnapshotSave = false
                if (player.hasNextMediaItem()) {
                    player.seekToNextMediaItem()
                    if (player.playWhenReady) player.prepare()
                } else {
                    player.stop()
                }
            }

            override fun onRepeatModeChanged(repeatMode: Int) = refreshButtons()
            override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) = refreshButtons()
        })
        EqEngine.attach(player.audioSessionId)

        val openApp = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java)
                .putExtra(EXTRA_OPEN_NOW_PLAYING, true)
                .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val exec = MoreExecutors.listeningDecorator(Executors.newCachedThreadPool())
        bitmapExecutor = exec
        val bitmapLoader = CacheBitmapLoader(MediaArtBitmapLoader(applicationContext, exec))

        session = MediaSession.Builder(this, player)
            .setSessionActivity(openApp)
            .setBitmapLoader(bitmapLoader)
            .setCallback(sessionCallback)
            .setCustomLayout(buildButtons(player))
            .setMediaButtonPreferences(buildButtons(player))
            .build()

        serviceScope.launch {
            store.favorites.drop(1).collect { refreshButtons() }
        }
        if (sleepDeadlineElapsedMs != null || sleepAtSongEnd) {
            restartSleepTicker()
        }
    }

    private fun triggerSongEndSleep(player: Player) {
        if (!sleepAtSongEnd) return
        sleepAtSongEnd = false
        sleepDeadlineElapsedMs = null
        sleepTickerJob?.cancel()
        sleepTickerJob = null
        _sleepState.value = SleepTimerState()
        player.playWhenReady = false
        player.pause()
        syncWidget()
    }

    private fun restartSleepTicker() {
        sleepTickerJob?.cancel()
        if (sleepDeadlineElapsedMs == null && !sleepAtSongEnd) return
        sleepTickerJob = serviceScope.launch {
            while (isActive) {
                if (sleepAtSongEnd) {
                    val p = session?.player
                    val rem = if (p != null && p.duration > 0L) (p.duration - p.currentPosition).coerceAtLeast(0L) else null
                    _sleepState.value = SleepTimerState(active = true, stopAtSongEnd = true, remainingMs = rem)
                    delay(500L)
                } else {
                    val deadline = sleepDeadlineElapsedMs ?: break
                    val left = deadline - SystemClock.elapsedRealtime()
                    if (left <= 0L) {
                        sleepDeadlineElapsedMs = null
                        _sleepState.value = SleepTimerState()
                        session?.player?.let { p ->
                            p.playWhenReady = false
                            p.pause()
                        }
                        syncWidget()
                        break
                    }
                    _sleepState.value = SleepTimerState(active = true, stopAtSongEnd = false, remainingMs = left)
                    delay(minOf(500L, left))
                }
            }
        }
    }

    @OptIn(UnstableApi::class)
    private val sessionCallback = object : MediaSession.Callback {
        override fun onConnect(
            session: MediaSession,
            controller: MediaSession.ControllerInfo,
        ): MediaSession.ConnectionResult {
            val sessionCommands = MediaSession.ConnectionResult.DEFAULT_SESSION_COMMANDS.buildUpon()
                .add(SessionCommand(ACTION_FAVORITE, Bundle.EMPTY))
                .add(SessionCommand(ACTION_REPEAT, Bundle.EMPTY))
                .add(SessionCommand(ACTION_SHUFFLE, Bundle.EMPTY))
                .build()
            val buttons = buildButtons(session.player)
            return MediaSession.ConnectionResult.AcceptedResultBuilder(session)
                .setAvailableSessionCommands(sessionCommands)
                .setCustomLayout(buttons)
                .setMediaButtonPreferences(buttons)
                .build()
        }

        override fun onCustomCommand(
            session: MediaSession,
            controller: MediaSession.ControllerInfo,
            customCommand: SessionCommand,
            args: Bundle,
        ): ListenableFuture<SessionResult> {
            val player = session.player
            when (customCommand.customAction) {
                ACTION_FAVORITE -> {
                    player.currentMediaItem?.mediaId?.toLongOrNull()?.let { store.toggleFavorite(it) }
                }
                ACTION_REPEAT -> {
                    player.repeatMode = when (player.repeatMode) {
                        Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
                        Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
                        else -> Player.REPEAT_MODE_OFF
                    }
                }
                ACTION_SHUFFLE -> {
                    val next = !player.shuffleModeEnabled
                    player.shuffleModeEnabled = next
                    userDisabledShuffleInSession = !next
                    restoredSessionPendingResume = false
                }
                else -> return super.onCustomCommand(session, controller, customCommand, args)
            }
            refreshButtons()
            return Futures.immediateFuture(SessionResult(SessionResult.RESULT_SUCCESS))
        }
    }

    @OptIn(UnstableApi::class)
    private fun buildButtons(player: Player): List<CommandButton> {
        val currentId = player.currentMediaItem?.mediaId?.toLongOrNull()
        val isFav = currentId != null && currentId in store.favorites.value
        val favButton = CommandButton.Builder(
            if (isFav) CommandButton.ICON_HEART_FILLED else CommandButton.ICON_HEART_UNFILLED
        )
            .setDisplayName(if (isFav) "Remove from favorites" else "Add to favorites")
            .setSessionCommand(SessionCommand(ACTION_FAVORITE, Bundle.EMPTY))
            .setEnabled(currentId != null)
            .setSlots(CommandButton.SLOT_FORWARD_SECONDARY)
            .build()

        val (repIcon, repLabel) = when (player.repeatMode) {
            Player.REPEAT_MODE_ONE -> CommandButton.ICON_REPEAT_ONE to "Repeat one"
            Player.REPEAT_MODE_ALL -> CommandButton.ICON_REPEAT_ALL to "Repeat all"
            else -> CommandButton.ICON_REPEAT_OFF to "Repeat off"
        }
        val repeatButton = CommandButton.Builder(repIcon)
            .setDisplayName(repLabel)
            .setSessionCommand(SessionCommand(ACTION_REPEAT, Bundle.EMPTY))
            .setSlots(CommandButton.SLOT_BACK_SECONDARY)
            .build()

        val shuffleButton = CommandButton.Builder(
            if (player.shuffleModeEnabled) CommandButton.ICON_SHUFFLE_ON else CommandButton.ICON_SHUFFLE_OFF
        )
            .setDisplayName(if (player.shuffleModeEnabled) "Shuffle on" else "Shuffle off")
            .setSessionCommand(SessionCommand(ACTION_SHUFFLE, Bundle.EMPTY))
            .setSlots(CommandButton.SLOT_OVERFLOW)
            .build()

        return listOf(favButton, repeatButton, shuffleButton)
    }

    @OptIn(UnstableApi::class)
    private fun refreshButtons() {
        val s = session ?: return
        val buttons = buildButtons(s.player)
        s.setCustomLayout(buttons)
        s.setMediaButtonPreferences(buttons)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        if (action == MusicWidgetProvider.ACTION_PLAY_PAUSE ||
            action == MusicWidgetProvider.ACTION_NEXT ||
            action == MusicWidgetProvider.ACTION_PREV
        ) {
            val p = session?.player
            if (p == null || !p.isPlaying) {
                ensurePlaceholderForeground()
            }
            handleWidgetAction(action)
        }
        return super.onStartCommand(intent, flags, startId)
    }

    fun currentWidgetState(): MusicWidgetProvider.WidgetState? {
        val p = session?.player ?: return null
        val item = p.currentMediaItem ?: return null
        val id = item.mediaId.toLongOrNull() ?: return null
        val title = item.mediaMetadata.title?.toString()?.takeIf { it.isNotBlank() } ?: "MyMusic"
        val artist = MusicWidgetProvider.sanitizeArtist(item.mediaMetadata.artist?.toString())
        return MusicWidgetProvider.WidgetState(
            songId = id,
            title = title,
            artist = artist,
            isPlaying = p.isPlaying,
            artVersion = artVersion,
            positionMs = p.currentPosition.coerceAtLeast(0L),
            durationMs = p.duration.coerceAtLeast(0L),
        )
    }

    private fun startWidgetTicker() {
        widgetTickerJob?.cancel()
        widgetTickerJob = serviceScope.launch {
            while (isActive) {
                delay(2000L)
                val p = session?.player ?: break
                if (!p.isPlaying) break
                saveCurrentSnapshot(p)
                if (MusicWidgetProvider.hasActiveWidgets(this@PlaybackService)) {
                    syncWidget()
                }
            }
        }
    }

    fun saveCurrentSnapshot(player: Player? = session?.player, sync: Boolean = false) {
        val p = player ?: return
        if (p.mediaItemCount == 0) return
        val item = p.currentMediaItem ?: return
        val id = item.mediaId.toLongOrNull() ?: return
        val title = item.mediaMetadata.title?.toString()?.takeIf { it.isNotBlank() } ?: "MyMusic"
        val artist = item.mediaMetadata.artist?.toString()?.takeIf { it.isNotBlank() } ?: "Unknown artist"
        val queueIds = ArrayList<Long>(p.mediaItemCount)
        for (i in 0 until p.mediaItemCount) {
            p.getMediaItemAt(i).mediaId.toLongOrNull()?.let { queueIds.add(it) }
        }
        val pos = p.currentPosition.coerceAtLeast(0L)
        store.savePlaybackSnapshot(
            songId = id,
            title = title,
            artist = artist,
            positionMs = pos,
            queueIds = queueIds,
            queueIndex = p.currentMediaItemIndex.coerceIn(0, (queueIds.size - 1).coerceAtLeast(0)),
            sync = sync,
        )
    }

    fun syncWidget() {
        MusicWidgetProvider.refreshAll(this, currentWidgetState())
    }

    fun handleWidgetAction(action: String) {
        val p = session?.player ?: return
        if (p.mediaItemCount == 0) {
            val step = when (action) {
                MusicWidgetProvider.ACTION_NEXT -> 1
                MusicWidgetProvider.ACTION_PREV -> -1
                else -> 0
            }
            loadSavedAndPlay(step)
            return
        }
        when (action) {
            MusicWidgetProvider.ACTION_PLAY_PAUSE -> {
                if (p.isPlaying) {
                    p.pause()
                } else {
                    if (p.playbackState == Player.STATE_IDLE) p.prepare()
                    p.play()
                }
            }
            MusicWidgetProvider.ACTION_NEXT -> {
                if (p.hasNextMediaItem()) p.seekToNextMediaItem()
                else if (p.mediaItemCount > 1) p.seekTo(0, 0L)
            }
            MusicWidgetProvider.ACTION_PREV -> {
                if (p.hasPreviousMediaItem() || p.currentPosition > 3000L) {
                    p.seekToPrevious()
                } else if (p.mediaItemCount > 1) {
                    p.seekTo(p.mediaItemCount - 1, 0L)
                } else {
                    p.seekTo(0L)
                }
            }
        }
        syncWidget()
    }

    private fun loadSavedAndPlay(step: Int) {
        val perm = if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_AUDIO
        else Manifest.permission.READ_EXTERNAL_STORAGE
        if (ContextCompat.checkSelfPermission(this, perm) != PackageManager.PERMISSION_GRANTED) {
            ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
            stopSelf()
            return
        }
        if (loadJob?.isActive == true) return
        loadJob = serviceScope.launch {
            val st = store.settings.value
            val hidden = store.hidden.value
            val list = withContext(Dispatchers.IO) {
                Library.filterAndSort(Library.load(applicationContext, st.minDurationSec), hidden, st)
            }
            if (list.isEmpty()) {
                ServiceCompat.stopForeground(this@PlaybackService, ServiceCompat.STOP_FOREGROUND_REMOVE)
                stopSelf()
                return@launch
            }
            val snap = store.getPlaybackSnapshot()
            val lastId = snap?.songId ?: store.getLastTrack()?.songId
            val baseIdx = lastId?.let { id -> list.indexOfFirst { it.id == id } }?.takeIf { it >= 0 } ?: 0
            val idx = ((baseIdx + step) % list.size + list.size) % list.size
            val resumePos = if (step == 0 && snap != null && list[idx].id == snap.songId) {
                snap.positionMs.coerceIn(0L, (list[idx].durationMs - 500L).coerceAtLeast(0L))
            } else 0L
            val p = session?.player ?: return@launch
            val av = artVersion
            p.setMediaItems(list.map { it.toMediaItem(av) }, idx, resumePos)
            if (!userDisabledShuffleInSession) {
                p.shuffleModeEnabled = true
            }
            p.prepare()
            p.play()
            syncWidget()
        }
    }

    private fun ensureChannel() {
        val nm = getSystemService(NotificationManager::class.java) ?: return
        if (nm.getNotificationChannel(CHANNEL_ID) == null) {
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Playback", NotificationManager.IMPORTANCE_LOW)
            )
        }
    }

    private fun ensurePlaceholderForeground() {
        ensureChannel()
        val notif = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(getString(R.string.app_name))
            .setContentText("Starting playback…")
            .setOngoing(true)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .build()
        ServiceCompat.startForeground(
            this,
            NOTIF_ID,
            notif,
            ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK,
        )
    }

    fun flushActiveListeningTime() {
        val start = playStartedAtElapsedMs ?: return
        val now = SystemClock.elapsedRealtime()
        val delta = (now - start).coerceAtLeast(0L)
        if (delta > 0L) store.addListeningTime(delta)
        playStartedAtElapsedMs = if (session?.player?.isPlaying == true) now else null
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = session

    override fun onTaskRemoved(rootIntent: Intent?) {
        val p = session?.player
        if (p != null && p.mediaItemCount > 0 && !suppressSnapshotSave) {
            saveCurrentSnapshot(p, sync = true)
        }
        if (p == null || !p.playWhenReady || p.mediaItemCount == 0) stopSelf()
    }

    override fun onDestroy() {
        flushActiveListeningTime()
        playStartedAtElapsedMs = null
        val p = session?.player
        if (p != null && p.mediaItemCount > 0 && !suppressSnapshotSave) {
            saveCurrentSnapshot(p, sync = true)
        }
        val last = currentWidgetState()?.copy(isPlaying = false)
        if (active === this) active = null
        sleepTickerJob?.cancel()
        sleepTickerJob = null
        restoredSessionPendingResume = false
        userDisabledShuffleInSession = false
        widgetTickerJob?.cancel()
        widgetTickerJob = null
        serviceScope.cancel()
        bitmapExecutor?.shutdownNow()
        bitmapExecutor = null
        session?.run { player.release(); release() }
        session = null
        MusicWidgetProvider.refreshAll(this, last)
        super.onDestroy()
    }
}

@OptIn(UnstableApi::class)
private class MediaArtBitmapLoader(
    private val ctx: Context,
    private val executor: ListeningExecutorService,
) : BitmapLoader {
    override fun supportsMimeType(mimeType: String): Boolean = mimeType.startsWith("image/")

    override fun decodeBitmap(data: ByteArray): ListenableFuture<Bitmap> = executor.submit<Bitmap> {
        BitmapFactory.decodeByteArray(data, 0, data.size)
            ?: throw IllegalArgumentException("Could not decode bitmap")
    }

    override fun loadBitmap(uri: Uri): ListenableFuture<Bitmap> {
        if (uri.scheme == "mymusic" && uri.host == "art") {
            val songId = uri.lastPathSegment?.toLongOrNull()
                ?: return Futures.immediateFailedFuture(IllegalArgumentException("Invalid art uri: $uri"))
            val version = uri.getQueryParameter("v")?.toIntOrNull() ?: 0
            return executor.submit<Bitmap> {
                val mediaUri = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, songId)
                ArtLoader.load(ctx, songId, mediaUri, version, 512)
                    ?: throw IllegalStateException("No artwork for song $songId")
            }
        }
        return executor.submit<Bitmap> {
            ctx.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
                ?: throw IllegalStateException("Could not load bitmap from $uri")
        }
    }
}
