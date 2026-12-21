package com.example.mymusic

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Shader
import android.provider.MediaStore
import android.widget.RemoteViews
import androidx.core.content.ContextCompat
import com.example.mymusic.ui.ArtLoader
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.max

/** Home-screen 4x2 circular widget showing cover art, song info, progress bar, and playback controls. */
class MusicWidgetProvider : AppWidgetProvider() {

    data class WidgetState(
        val songId: Long,
        val title: String,
        val artist: String,
        val isPlaying: Boolean,
        val artVersion: Int = 0,
        val positionMs: Long = 0L,
        val durationMs: Long = 0L,
    )

    companion object {
        const val ACTION_PLAY_PAUSE = "com.example.mymusic.widget.PLAY_PAUSE"
        const val ACTION_NEXT = "com.example.mymusic.widget.NEXT"
        const val ACTION_PREV = "com.example.mymusic.widget.PREV"

        private val artExecutor = Executors.newSingleThreadExecutor()
        private val updateSeq = AtomicInteger(0)
        @Volatile
        private var cachedKey: String? = null
        @Volatile
        private var cachedCover: Bitmap? = null

        fun hasActiveWidgets(ctx: Context): Boolean {
            val appCtx = ctx.applicationContext
            val mgr = AppWidgetManager.getInstance(appCtx) ?: return false
            return mgr.getAppWidgetIds(ComponentName(appCtx, MusicWidgetProvider::class.java)).isNotEmpty()
        }

        fun sanitizeArtist(raw: String?): String {
            val t = raw?.trim().orEmpty()
            return if (t.isBlank() || t.equals("<unknown>", true) || t.equals("none", true) || t.equals("null", true)) {
                "Unknown artist"
            } else {
                t
            }
        }

        fun refreshAll(ctx: Context, state: WidgetState? = null) {
            val appCtx = ctx.applicationContext
            val mgr = AppWidgetManager.getInstance(appCtx)
            val ids = mgr.getAppWidgetIds(ComponentName(appCtx, MusicWidgetProvider::class.java))
            if (ids.isEmpty()) return
            refreshIds(appCtx, mgr, ids, state, pending = null)
        }

        private fun refreshIds(
            ctx: Context,
            mgr: AppWidgetManager,
            ids: IntArray,
            explicitState: WidgetState?,
            pending: PendingResult?,
        ) {
            val seq = updateSeq.incrementAndGet()
            val live = explicitState ?: PlaybackService.active?.currentWidgetState()
            val last = if (live == null) Store.get(ctx).getLastTrack() else null
            val artVersion = PlaybackService.artVersion
            val resolved = live ?: last?.let {
                WidgetState(it.songId, it.title, sanitizeArtist(it.artist), isPlaying = false, artVersion = artVersion)
            }

            val songId = resolved?.songId ?: -1L
            val hasLive = live != null
            val cacheKey = if (songId > 0L) "$songId:${resolved!!.artVersion}" else null
            val fastCover = if (cacheKey != null && cacheKey == cachedKey) cachedCover else null

            // Immediately update text, progress, and button states on main thread.
            mgr.updateAppWidget(ids, buildRemoteViews(ctx, resolved, fastCover, hasActiveSession = hasLive))

            if (songId <= 0L || fastCover != null) {
                pending?.finish()
                return
            }

            artExecutor.execute {
                try {
                    val mediaUri = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, songId)
                    val raw = runCatching { ArtLoader.load(ctx, songId, mediaUri, resolved!!.artVersion, 256) }.getOrNull()
                    val circled = raw?.let { runCatching { cropCircle(it, 256) }.getOrNull() }
                    cachedKey = cacheKey
                    cachedCover = circled
                    if (seq == updateSeq.get()) {
                        mgr.updateAppWidget(
                            ids,
                            buildRemoteViews(ctx, resolved, circled, hasActiveSession = hasLive),
                        )
                    }
                } finally {
                    pending?.finish()
                }
            }
        }

        private fun buildRemoteViews(
            ctx: Context,
            state: WidgetState?,
            cover: Bitmap?,
            hasActiveSession: Boolean,
        ): RemoteViews {
            val rv = RemoteViews(ctx.packageName, R.layout.widget_player)
            rv.setTextViewText(R.id.widget_title, state?.title ?: ctx.getString(R.string.widget_empty_title))
            rv.setTextViewText(
                R.id.widget_artist,
                if (state != null) sanitizeArtist(state.artist) else ctx.getString(R.string.widget_empty_subtitle),
            )

            val dur = state?.durationMs ?: 0L
            val pos = state?.positionMs ?: 0L
            val permille = if (dur > 0L) ((pos.toDouble() / dur.toDouble()) * 1000.0).toInt().coerceIn(0, 1000) else 0
            rv.setProgressBar(R.id.widget_progress, 1000, permille, false)

            val playing = state?.isPlaying == true
            rv.setImageViewResource(
                R.id.widget_play_pause,
                if (playing) R.drawable.ic_widget_pause else R.drawable.ic_widget_play,
            )
            rv.setContentDescription(
                R.id.widget_play_pause,
                ctx.getString(if (playing) R.string.widget_pause else R.string.widget_play),
            )

            if (cover != null) {
                rv.setImageViewBitmap(R.id.widget_cover, cover)
            } else {
                rv.setImageViewResource(R.id.widget_cover, R.drawable.ic_widget_placeholder)
            }

            val openIntent = Intent(ctx, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                if (hasActiveSession) putExtra(PlaybackService.EXTRA_OPEN_NOW_PLAYING, true)
            }
            val openPi = PendingIntent.getActivity(
                ctx,
                10,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            rv.setOnClickPendingIntent(R.id.widget_root, openPi)

            rv.setOnClickPendingIntent(R.id.widget_prev, actionPendingIntent(ctx, 11, ACTION_PREV))
            rv.setOnClickPendingIntent(R.id.widget_play_pause, actionPendingIntent(ctx, 12, ACTION_PLAY_PAUSE))
            rv.setOnClickPendingIntent(R.id.widget_next, actionPendingIntent(ctx, 13, ACTION_NEXT))
            return rv
        }

        private fun actionPendingIntent(ctx: Context, reqCode: Int, action: String): PendingIntent {
            val intent = Intent(ctx, MusicWidgetProvider::class.java)
                .setAction(action)
                .addFlags(Intent.FLAG_RECEIVER_FOREGROUND or Intent.FLAG_INCLUDE_STOPPED_PACKAGES)
            return PendingIntent.getBroadcast(
                ctx,
                reqCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        }

        private fun cropCircle(src: Bitmap, maxSizePx: Int): Bitmap {
            val sizePx = maxSizePx.coerceIn(1, 300)
            val out = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(out)
            val shader = BitmapShader(src, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
            val scale = max(sizePx.toFloat() / src.width.coerceAtLeast(1), sizePx.toFloat() / src.height.coerceAtLeast(1))
            val dx = (sizePx - src.width * scale) / 2f
            val dy = (sizePx - src.height * scale) / 2f
            val matrix = Matrix().apply {
                setScale(scale, scale)
                postTranslate(dx, dy)
            }
            shader.setLocalMatrix(matrix)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.shader = shader }
            val r = sizePx / 2f
            canvas.drawCircle(r, r, r, paint)
            return out
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        if (action == ACTION_PLAY_PAUSE || action == ACTION_NEXT || action == ACTION_PREV) {
            val svc = PlaybackService.active
            if (svc != null) {
                svc.handleWidgetAction(action)
            } else {
                ContextCompat.startForegroundService(
                    context.applicationContext,
                    Intent(context.applicationContext, PlaybackService::class.java).setAction(action),
                )
            }
            return
        }
        if (action == AppWidgetManager.ACTION_APPWIDGET_UPDATE || action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            val mgr = AppWidgetManager.getInstance(context)
            val ids = intent.getIntArrayExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS)
                ?: mgr.getAppWidgetIds(ComponentName(context, MusicWidgetProvider::class.java))
            if (ids.isNotEmpty()) {
                refreshIds(context.applicationContext, mgr, ids, explicitState = null, pending = goAsync())
            }
            return
        }
        super.onReceive(context, intent)
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        refreshIds(context.applicationContext, appWidgetManager, appWidgetIds, explicitState = null, pending = null)
    }
}
