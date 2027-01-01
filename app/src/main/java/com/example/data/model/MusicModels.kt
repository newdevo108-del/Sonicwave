package com.example.data.model

import android.media.audiofx.PresetReverb
import androidx.annotation.DrawableRes
import com.example.R

data class Song(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val folderName: String,
    val folderPath: String,
    val uriString: String,
    val durationMs: Long,
    val albumArtUri: String? = null,
    @DrawableRes val fallbackArtRes: Int? = null,
    val isFavorite: Boolean = false,
    val isHidden: Boolean = false,
    val isDemoTrack: Boolean = false,
    val dateAdded: Long = 0L,
    val sizeBytes: Long = 0L,
    val filePath: String? = null,
    val vocalsFilePath: String? = null,
    val instrumentalFilePath: String? = null
)

data class Playlist(
    val id: Long,
    val name: String,
    val songIds: List<Long>,
    val createdAt: Long
)

data class AlbumInfo(
    val name: String,
    val artist: String,
    val songCount: Int,
    val artUri: String?,
    @DrawableRes val fallbackArtRes: Int?
)

data class ArtistInfo(
    val name: String,
    val songCount: Int,
    val albumCount: Int,
    val artUri: String?,
    @DrawableRes val fallbackArtRes: Int?
)

data class FolderInfo(
    val name: String,
    val path: String,
    val songCount: Int
)

enum class ReverbPreset(val label: String, val fxValue: Short) {
    NONE("Off", PresetReverb.PRESET_NONE),
    SMALL_ROOM("Small Room", PresetReverb.PRESET_SMALLROOM),
    MIDDLE_ROOM("Middle Room", PresetReverb.PRESET_MEDIUMROOM),
    LARGE_ROOM("Large Room", PresetReverb.PRESET_LARGEROOM),
    MEDIUM_HALL("Medium Hall", PresetReverb.PRESET_MEDIUMHALL),
    LARGE_HALL("Large Hall", PresetReverb.PRESET_LARGEHALL),
    PLATE("Plate", PresetReverb.PRESET_PLATE)
}

data class EqPreset(
    val name: String,
    val bandLevelsDb: List<Float>, // 10 bands: -12f .. +12f
    val isCustom: Boolean = false
)

object EqConstants {
    val BAND_LABELS = listOf("31", "62", "125", "250", "500", "1k", "2k", "4k", "8k", "16k")
    val BAND_FREQUENCIES_HZ = listOf(31, 62, 125, 250, 500, 1000, 2000, 4000, 8000, 16000)

    val BUILT_IN_PRESETS = listOf(
        EqPreset("Normal", listOf(0.5f, 0f, 0f, -0.5f, 0f, 0f, 0.5f, 0.5f, 0.5f, 1.0f)),
        EqPreset("Classical", listOf(4f, 3f, 2f, 0f, -1f, -1f, 0f, 2f, 3f, 4f)),
        EqPreset("Dance", listOf(5f, 4f, 2f, 0f, 0f, -2f, -2f, 0f, 3f, 4f)),
        EqPreset("Flat", listOf(0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f)),
        EqPreset("Folk", listOf(2f, 1f, 0f, 1f, 2f, 1f, 0f, 1f, 2f, 1f)),
        EqPreset("Heavy Metal", listOf(4f, 3f, 1f, -2f, -2f, 0f, 3f, 5f, 5f, 4f)),
        EqPreset("Hip Hop", listOf(5f, 4f, 2f, 1f, -1f, -1f, 1f, 2f, 3f, 4f)),
        EqPreset("Jazz", listOf(3f, 2f, 1f, 2f, -1f, -1f, 0f, 2f, 3f, 3f)),
        EqPreset("Pop", listOf(-1f, 1f, 3f, 4f, 3f, 0f, -1f, 0f, 2f, 3f)),
        EqPreset("Rock", listOf(4f, 3f, 1f, -1f, -1f, 1f, 3f, 4f, 4f, 4f))
    )

    val QUICK_SPEEDS = listOf(0.5f, 0.75f, 0.9f, 1.0f, 1.25f, 1.5f, 2.0f)

    val DEMO_ARTWORKS = listOf(
        R.drawable.img_album_midnight_1798529248210,
        R.drawable.img_album_neon_echo_1798529247176,
        R.drawable.img_album_acoustic_1798529247874
    )
}

enum class AudioOutputRoute(val displayName: String, val limiterThresholdDb: Float, val tuningNote: String) {
    SPEAKER("Speaker", -0.5f, "Safe bass protection"),
    WIRED_HEADSET("Wired Headset", -0.8f, "Clean wide soundstage"),
    BLUETOOTH("Bluetooth HD", -1.2f, "Inter-sample BT clip guard"),
    USB_DAC("USB DAC", -0.8f, "Direct hi-fi headroom")
}

data class AudioEffectsState(
    val eqEnabled: Boolean = true,
    val selectedPresetName: String = "Normal",
    val bandLevelsDb: List<Float> = EqConstants.BUILT_IN_PRESETS.first().bandLevelsDb,
    val bassBoostEnabled: Boolean = false,
    val bassBoostStrength: Float = 0.0f, // 0..1
    val virtualizerEnabled: Boolean = false,
    val virtualizerStrength: Float = 0.0f, // 0..1
    val appVolume: Float = 0.8f, // 0..1
    val isMuted: Boolean = false,
    val amplifierEnabled: Boolean = false,
    val amplifierStrength: Float = 0.0f, // 0..1
    val reverbPreset: ReverbPreset = ReverbPreset.NONE,
    val balanceEnabled: Boolean = false,
    val leftBalance: Float = 1.0f, // 0..1
    val rightBalance: Float = 1.0f, // 0..1
    val antiClipLimiterEnabled: Boolean = true,
    val autoRouteOptimizationEnabled: Boolean = true
)

data class SpeedPitchState(
    val globalSpeed: Float = 1.0f,
    val globalPitch: Float = 1.0f,
    val excludeFilesWithOwnSettings: Boolean = true,
    val perSongOverrides: Map<Long, Pair<Float, Float>> = emptyMap()
) {
    fun effectiveFor(songId: Long?): Pair<Float, Float> {
        if (songId == null) return globalSpeed to globalPitch
        return perSongOverrides[songId] ?: (globalSpeed to globalPitch)
    }

    fun hasOwnSetting(songId: Long?): Boolean = songId != null && perSongOverrides.containsKey(songId)
}

enum class LibraryTab(val labelRes: Int) {
    SONGS(R.string.nav_songs),
    PLAYLISTS(R.string.nav_playlists),
    FOLDERS(R.string.nav_folders),
    ALBUMS(R.string.nav_albums),
    ARTISTS(R.string.nav_artists),
    SEARCH(R.string.nav_search)
}
