package com.example.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AudioEffectsState
import com.example.data.model.EqConstants
import com.example.data.model.ReverbPreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sonicWaveDataStore by preferencesDataStore(name = "sonicwave_prefs")

class AudioPreferencesRepository(private val context: Context) {

    private object Keys {
        val EQ_ENABLED = booleanPreferencesKey("eq_enabled")
        val PRESET_NAME = stringPreferencesKey("eq_preset_name")
        val BANDS_CSV = stringPreferencesKey("eq_bands_csv")
        val BASS_ENABLED = booleanPreferencesKey("bass_enabled")
        val BASS_STRENGTH = floatPreferencesKey("bass_strength")
        val VIRT_ENABLED = booleanPreferencesKey("virt_enabled")
        val VIRT_STRENGTH = floatPreferencesKey("virt_strength")
        val APP_VOLUME = floatPreferencesKey("app_volume")
        val IS_MUTED = booleanPreferencesKey("is_muted")
        val AMP_ENABLED = booleanPreferencesKey("amp_enabled")
        val AMP_STRENGTH = floatPreferencesKey("amp_strength")
        val REVERB_PRESET = stringPreferencesKey("reverb_preset")
        val BALANCE_ENABLED = booleanPreferencesKey("balance_enabled")
        val LEFT_BALANCE = floatPreferencesKey("left_balance")
        val RIGHT_BALANCE = floatPreferencesKey("right_balance")
        val ANTI_CLIP_LIMITER = booleanPreferencesKey("anti_clip_limiter")
        val AUTO_ROUTE_OPT = booleanPreferencesKey("auto_route_opt")
        val GLOBAL_SPEED = floatPreferencesKey("global_speed")
        val GLOBAL_PITCH = floatPreferencesKey("global_pitch")
        val EXCLUDE_OWN_SPEED = booleanPreferencesKey("exclude_own_speed")
        val SHUFFLE_ENABLED = booleanPreferencesKey("shuffle_enabled")
        val BACKGROUND_PLAYBACK = booleanPreferencesKey("background_playback_enabled")
        val INSTRUMENTAL_ENABLED = booleanPreferencesKey("instrumental_enabled")
        val VOCALS_ENABLED = booleanPreferencesKey("vocals_enabled")
        val ONBOARDING_DISMISSED = booleanPreferencesKey("onboarding_dismissed")
    }

    val effectsState: Flow<AudioEffectsState> = context.sonicWaveDataStore.data.map { prefs ->
        val defaultBands = EqConstants.BUILT_IN_PRESETS.first().bandLevelsDb
        val parsedBands = prefs[Keys.BANDS_CSV]
            ?.split(",")
            ?.mapNotNull { it.toFloatOrNull() }
            ?.takeIf { it.size == 10 }
            ?: defaultBands

        val reverbName = prefs[Keys.REVERB_PRESET] ?: ReverbPreset.NONE.name
        val reverb = runCatching { ReverbPreset.valueOf(reverbName) }.getOrDefault(ReverbPreset.NONE)

        AudioEffectsState(
            eqEnabled = prefs[Keys.EQ_ENABLED] ?: true,
            selectedPresetName = prefs[Keys.PRESET_NAME] ?: "Normal",
            bandLevelsDb = parsedBands,
            bassBoostEnabled = prefs[Keys.BASS_ENABLED] ?: false,
            bassBoostStrength = prefs[Keys.BASS_STRENGTH] ?: 0f,
            virtualizerEnabled = prefs[Keys.VIRT_ENABLED] ?: false,
            virtualizerStrength = prefs[Keys.VIRT_STRENGTH] ?: 0f,
            appVolume = prefs[Keys.APP_VOLUME] ?: 0.85f,
            isMuted = prefs[Keys.IS_MUTED] ?: false,
            amplifierEnabled = prefs[Keys.AMP_ENABLED] ?: false,
            amplifierStrength = prefs[Keys.AMP_STRENGTH] ?: 0f,
            reverbPreset = reverb,
            balanceEnabled = prefs[Keys.BALANCE_ENABLED] ?: false,
            leftBalance = prefs[Keys.LEFT_BALANCE] ?: 1.0f,
            rightBalance = prefs[Keys.RIGHT_BALANCE] ?: 1.0f,
            antiClipLimiterEnabled = prefs[Keys.ANTI_CLIP_LIMITER] ?: true,
            autoRouteOptimizationEnabled = prefs[Keys.AUTO_ROUTE_OPT] ?: true
        )
    }

    val globalSpeed: Flow<Float> = context.sonicWaveDataStore.data.map { it[Keys.GLOBAL_SPEED] ?: 1.0f }
    val globalPitch: Flow<Float> = context.sonicWaveDataStore.data.map { it[Keys.GLOBAL_PITCH] ?: 1.0f }
    val excludeOwnSpeed: Flow<Boolean> = context.sonicWaveDataStore.data.map { it[Keys.EXCLUDE_OWN_SPEED] ?: true }
    val shuffleEnabled: Flow<Boolean> = context.sonicWaveDataStore.data.map { it[Keys.SHUFFLE_ENABLED] ?: false }
    val backgroundPlaybackEnabled: Flow<Boolean> = context.sonicWaveDataStore.data.map { it[Keys.BACKGROUND_PLAYBACK] ?: true }
    val instrumentalEnabled: Flow<Boolean> = context.sonicWaveDataStore.data.map { it[Keys.INSTRUMENTAL_ENABLED] ?: true }
    val vocalsEnabled: Flow<Boolean> = context.sonicWaveDataStore.data.map { it[Keys.VOCALS_ENABLED] ?: true }
    val onboardingDismissed: Flow<Boolean> = context.sonicWaveDataStore.data.map { it[Keys.ONBOARDING_DISMISSED] ?: false }

    suspend fun saveEffectsState(state: AudioEffectsState) {
        context.sonicWaveDataStore.edit { prefs ->
            prefs[Keys.EQ_ENABLED] = state.eqEnabled
            prefs[Keys.PRESET_NAME] = state.selectedPresetName
            prefs[Keys.BANDS_CSV] = state.bandLevelsDb.joinToString(",") { "%.2f".format(it) }
            prefs[Keys.BASS_ENABLED] = state.bassBoostEnabled
            prefs[Keys.BASS_STRENGTH] = state.bassBoostStrength
            prefs[Keys.VIRT_ENABLED] = state.virtualizerEnabled
            prefs[Keys.VIRT_STRENGTH] = state.virtualizerStrength
            prefs[Keys.APP_VOLUME] = state.appVolume
            prefs[Keys.IS_MUTED] = state.isMuted
            prefs[Keys.AMP_ENABLED] = state.amplifierEnabled
            prefs[Keys.AMP_STRENGTH] = state.amplifierStrength
            prefs[Keys.REVERB_PRESET] = state.reverbPreset.name
            prefs[Keys.BALANCE_ENABLED] = state.balanceEnabled
            prefs[Keys.LEFT_BALANCE] = state.leftBalance
            prefs[Keys.RIGHT_BALANCE] = state.rightBalance
            prefs[Keys.ANTI_CLIP_LIMITER] = state.antiClipLimiterEnabled
            prefs[Keys.AUTO_ROUTE_OPT] = state.autoRouteOptimizationEnabled
        }
    }

    suspend fun saveGlobalSpeedPitch(speed: Float, pitch: Float, excludeOwn: Boolean) {
        context.sonicWaveDataStore.edit { prefs ->
            prefs[Keys.GLOBAL_SPEED] = speed
            prefs[Keys.GLOBAL_PITCH] = pitch
            prefs[Keys.EXCLUDE_OWN_SPEED] = excludeOwn
        }
    }

    suspend fun setShuffleEnabled(enabled: Boolean) {
        context.sonicWaveDataStore.edit { prefs -> prefs[Keys.SHUFFLE_ENABLED] = enabled }
    }

    suspend fun setBackgroundPlaybackEnabled(enabled: Boolean) {
        context.sonicWaveDataStore.edit { prefs -> prefs[Keys.BACKGROUND_PLAYBACK] = enabled }
    }

    suspend fun setInstrumentalEnabled(enabled: Boolean) {
        context.sonicWaveDataStore.edit { prefs -> prefs[Keys.INSTRUMENTAL_ENABLED] = enabled }
    }

    suspend fun setVocalsEnabled(enabled: Boolean) {
        context.sonicWaveDataStore.edit { prefs -> prefs[Keys.VOCALS_ENABLED] = enabled }
    }

    suspend fun setOnboardingDismissed(dismissed: Boolean) {
        context.sonicWaveDataStore.edit { prefs -> prefs[Keys.ONBOARDING_DISMISSED] = dismissed }
    }
}
