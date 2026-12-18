package com.example

import android.content.Context
import android.media.AudioManager
import androidx.test.core.app.ApplicationProvider
import com.example.ui.screens.PlayerVolumePreferences
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PlayerVolumePreferencesTest {

    private lateinit var context: Context
    private lateinit var audioManager: AudioManager

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences(PlayerVolumePreferences.PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
        audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        shadowOf(audioManager).setStreamMaxVolume(10)
    }

    @Test
    fun readEffectiveVolume_respectsLoweredSystemVolumeWithoutRaisingIt() {
        val prefs = context.getSharedPreferences(PlayerVolumePreferences.PREFS_NAME, Context.MODE_PRIVATE)
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, 3, 0)

        val effective = PlayerVolumePreferences.readEffectiveVolume(prefs, audioManager)

        assertEquals(0.3f, effective, 0.001f)
        assertEquals(3, audioManager.getStreamVolume(AudioManager.STREAM_MUSIC))
    }

    @Test
    fun applyLoweredVolume_persistsAcrossNextChannelOrMovie() {
        val prefs = context.getSharedPreferences(PlayerVolumePreferences.PREFS_NAME, Context.MODE_PRIVATE)
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, 10, 0)

        // User turns on 200% boost first, then lowers volume to 40%.
        PlayerVolumePreferences.applyAndPersistVolume(2.0f, prefs, audioManager)
        assertEquals(10, audioManager.getStreamVolume(AudioManager.STREAM_MUSIC))

        val applied = PlayerVolumePreferences.applyAndPersistVolume(0.4f, prefs, audioManager)
        assertEquals(0.4f, applied, 0.001f)
        assertEquals(4, audioManager.getStreamVolume(AudioManager.STREAM_MUSIC))
        assertEquals(0f, prefs.getFloat(PlayerVolumePreferences.KEY_BOOST_RATIO, -1f), 0.001f)

        // Switching to another channel or movie keeps volume at 40%.
        val nextChannelVolume = PlayerVolumePreferences.readEffectiveVolume(prefs, audioManager)
        assertEquals(0.4f, nextChannelVolume, 0.001f)
        assertEquals(4, audioManager.getStreamVolume(AudioManager.STREAM_MUSIC))
    }

    @Test
    fun hardwareVolumeDownAfterBoost_clearsBoostAndStaysLowered() {
        val prefs = context.getSharedPreferences(PlayerVolumePreferences.PREFS_NAME, Context.MODE_PRIVATE)
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, 10, 0)

        PlayerVolumePreferences.applyAndPersistVolume(1.8f, prefs, audioManager)
        // Still at max system volume -> boost is preserved across channels.
        assertEquals(1.8f, PlayerVolumePreferences.readEffectiveVolume(prefs, audioManager), 0.001f)

        // User presses hardware volume down to 2/10.
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, 2, 0)
        val afterHardwareLower = PlayerVolumePreferences.readEffectiveVolume(prefs, audioManager)
        assertEquals(0.2f, afterHardwareLower, 0.001f)
        assertEquals(0f, prefs.getFloat(PlayerVolumePreferences.KEY_BOOST_RATIO, -1f), 0.001f)

        // Even if user later raises system volume to 10/10, the cleared boost does not jump back to 180%.
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, 10, 0)
        assertEquals(1.0f, PlayerVolumePreferences.readEffectiveVolume(prefs, audioManager), 0.001f)
    }

    @Test
    fun muteVolume_staysMutedAcrossChannelSwitch() {
        val prefs = context.getSharedPreferences(PlayerVolumePreferences.PREFS_NAME, Context.MODE_PRIVATE)
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, 8, 0)

        PlayerVolumePreferences.applyAndPersistVolume(0f, prefs, audioManager)
        assertEquals(0, audioManager.getStreamVolume(AudioManager.STREAM_MUSIC))

        assertEquals(0f, PlayerVolumePreferences.readEffectiveVolume(prefs, audioManager), 0.001f)
    }
}
