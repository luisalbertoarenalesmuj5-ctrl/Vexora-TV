package com.example.ui.screens

import android.content.SharedPreferences
import android.media.AudioManager
import kotlin.math.roundToInt

/**
 * Keeps Vexora TV's player volume aligned with the user's real device volume
 * across channel and movie transitions without forcing volume back up to 200%.
 */
internal object PlayerVolumePreferences {
    const val PREFS_NAME = "vexora_prefs"
    const val KEY_BOOST_RATIO = "player_volume_boost_ratio"
    const val KEY_FIXED_VOLUME_LEVEL = "player_fixed_volume_level"

    fun readEffectiveVolume(
        prefs: SharedPreferences,
        audioManager: AudioManager?
    ): Float {
        if (audioManager == null) {
            return prefs.getFloat(KEY_FIXED_VOLUME_LEVEL, 1.0f).coerceIn(0f, 2f)
        }
        if (audioManager.isVolumeFixed) {
            return prefs.getFloat(KEY_FIXED_VOLUME_LEVEL, 1.0f).coerceIn(0f, 2f)
        }
        val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val currentVol = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).coerceIn(0, maxVol)
        val sysFraction = currentVol.toFloat() / maxVol.toFloat()
        if (currentVol < maxVol) {
            // User lowered device or in-player volume: never re-apply a stale boost above 100%.
            if (prefs.getFloat(KEY_BOOST_RATIO, 0f) > 0f) {
                prefs.edit().putFloat(KEY_BOOST_RATIO, 0f).apply()
            }
            return sysFraction
        }
        val savedBoost = prefs.getFloat(KEY_BOOST_RATIO, 0f).coerceIn(0f, 1f)
        return (1.0f + savedBoost).coerceIn(0f, 2f)
    }

    fun applyAndPersistVolume(
        target: Float,
        prefs: SharedPreferences,
        audioManager: AudioManager?
    ): Float {
        val clamped = target.coerceIn(0f, 2f)
        val systemFraction = clamped.coerceIn(0f, 1f)
        val boostRatio = (clamped - 1f).coerceIn(0f, 1f)
        val isFixed = audioManager == null || audioManager.isVolumeFixed

        if (!isFixed) {
            val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
            val streamVol = (systemFraction * maxVol).roundToInt().coerceIn(0, maxVol)
            runCatching {
                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, streamVol, 0)
            }
        }

        prefs.edit().apply {
            putFloat(KEY_BOOST_RATIO, boostRatio)
            if (isFixed) {
                putFloat(KEY_FIXED_VOLUME_LEVEL, clamped)
            }
            apply()
        }
        return clamped
    }
}
