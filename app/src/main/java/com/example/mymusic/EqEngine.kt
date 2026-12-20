package com.example.mymusic

import android.content.Context
import android.content.SharedPreferences
import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.Virtualizer
import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi

/** Equalizer + bass boost + virtualizer bound to the ExoPlayer audio session (service and UI share this process). */
object EqEngine {
    data class Band(val index: Int, val centerHz: Int, val level: Int)

    private var eq: Equalizer? = null
    private var bass: BassBoost? = null
    private var virt: Virtualizer? = null
    private var prefs: SharedPreferences? = null

    var enabled: Boolean = false
        private set
    var bassStrength: Int = 0
        private set
    var virtStrength: Int = 0
        private set

    fun init(ctx: Context) {
        if (prefs != null) return
        val p = ctx.getSharedPreferences("eq", Context.MODE_PRIVATE)
        prefs = p
        enabled = p.getBoolean("enabled", false)
        bassStrength = p.getInt("bass", 0)
        virtStrength = p.getInt("virt", 0)
    }

    @OptIn(UnstableApi::class)
    fun attach(sessionId: Int) {
        runCatching { eq?.release() }
        runCatching { bass?.release() }
        runCatching { virt?.release() }
        eq = null; bass = null; virt = null
        if (sessionId == C.AUDIO_SESSION_ID_UNSET) return
        runCatching {
            val e = Equalizer(0, sessionId)
            for (b in 0 until e.numberOfBands.toInt()) {
                val saved = prefs?.getInt("band_$b", Int.MIN_VALUE) ?: Int.MIN_VALUE
                if (saved != Int.MIN_VALUE) e.setBandLevel(b.toShort(), saved.toShort())
            }
            e.setEnabled(enabled)
            eq = e
        }
        runCatching {
            val b = BassBoost(0, sessionId)
            if (b.strengthSupported) b.setStrength(bassStrength.toShort())
            b.setEnabled(enabled)
            bass = b
        }
        runCatching {
            val v = Virtualizer(0, sessionId)
            if (v.strengthSupported) v.setStrength(virtStrength.toShort())
            v.setEnabled(enabled)
            virt = v
        }
    }

    val available: Boolean get() = eq != null

    fun bands(): List<Band> {
        val e = eq ?: return emptyList()
        return (0 until e.numberOfBands.toInt()).map {
            Band(it, e.getCenterFreq(it.toShort()) / 1000, e.getBandLevel(it.toShort()).toInt())
        }
    }

    fun levelRange(): Pair<Int, Int> {
        val r = eq?.bandLevelRange ?: return 0 to 0
        return r[0].toInt() to r[1].toInt()
    }

    fun presets(): List<String> {
        val e = eq ?: return emptyList()
        return (0 until e.numberOfPresets.toInt()).map { e.getPresetName(it.toShort()) }
    }

    fun usePreset(index: Int) {
        val e = eq ?: return
        e.usePreset(index.toShort())
        for (b in 0 until e.numberOfBands.toInt()) {
            prefs?.edit()?.putInt("band_$b", e.getBandLevel(b.toShort()).toInt())?.apply()
        }
    }

    fun setBand(index: Int, level: Int) {
        eq?.setBandLevel(index.toShort(), level.toShort())
        prefs?.edit()?.putInt("band_$index", level)?.apply()
    }

    fun enable(value: Boolean) {
        enabled = value
        eq?.setEnabled(value)
        bass?.setEnabled(value)
        virt?.setEnabled(value)
        prefs?.edit()?.putBoolean("enabled", value)?.apply()
    }

    fun setBass(strength: Int) {
        bassStrength = strength
        runCatching { bass?.setStrength(strength.toShort()) }
        prefs?.edit()?.putInt("bass", strength)?.apply()
    }

    fun setVirtualizer(strength: Int) {
        virtStrength = strength
        runCatching { virt?.setStrength(strength.toShort()) }
        prefs?.edit()?.putInt("virt", strength)?.apply()
    }
}
