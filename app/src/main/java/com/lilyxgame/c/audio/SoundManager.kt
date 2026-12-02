package com.lilyxgame.c.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool






enum class Sfx(val resName: String) {
    CLICK("sfx_click"),
    SELECT("sfx_select"),
    INVALID("sfx_invalid"),
    CHAIN("sfx_chain"),
    CASCADE("sfx_cascade"),
    SPECIAL_CREATE("sfx_special_create"),
    SPECIAL_BLAST("sfx_special_blast"),
    COMBO("sfx_combo"),
    OBSTACLE("sfx_obstacle"),
    ENVELOPE("sfx_envelope"),
    CHEST("sfx_chest"),
    VICTORY("sfx_victory"),
    DEFEAT("sfx_defeat"),
    ACHIEVEMENT("sfx_achievement"),
    SHOWTIME("sfx_showtime"),
    GIFT("sfx_gift"),
    STAR("sfx_star"),
    RANK_UP("sfx_rank_up"),
    SHUFFLE("sfx_shuffle")
}

class SoundManager(private val context: Context) {

    @Volatile
    var soundEnabled: Boolean = true

    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(6)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    private val loaded: Map<Sfx, Int> = buildMap {
        for (sfx in Sfx.entries) {
            val resId = context.resources.getIdentifier(sfx.resName, "raw", context.packageName)
            if (resId != 0) {
                runCatching { put(sfx, soundPool.load(context, resId, 1)) }
            }
        }
    }


    fun play(sfx: Sfx, volume: Float = 1f, pitch: Float = 1f) {
        if (!soundEnabled) return
        val id = loaded[sfx] ?: return
        runCatching {
            soundPool.play(id, volume, volume, 1, 0, pitch.coerceIn(0.5f, 2f))
        }
    }

    fun release() {
        runCatching { soundPool.release() }
    }
}


class MusicManager(private val context: Context) {

    private var player: MediaPlayer? = null
    private var enabled = true
    private var inForeground = false

    private val trackResId: Int by lazy {
        context.resources.getIdentifier("music_masquerade", "raw", context.packageName)
    }

    fun setEnabled(value: Boolean) {
        enabled = value
        sync()
    }

    fun onForeground() {
        inForeground = true
        sync()
    }

    fun onBackground() {
        inForeground = false
        sync()
    }

    private fun sync() {
        if (trackResId == 0) return
        runCatching {
            if (enabled && inForeground) {
                val p = player ?: MediaPlayer.create(context, trackResId)?.also {
                    it.isLooping = true
                    it.setVolume(0.6f, 0.6f)
                    player = it
                } ?: return
                if (!p.isPlaying) p.start()
            } else {
                player?.takeIf { it.isPlaying }?.pause()
            }
        }
    }

    fun release() {
        runCatching {
            player?.release()
            player = null
        }
    }
}
