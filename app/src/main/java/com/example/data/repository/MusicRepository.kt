package com.example.data.repository

import android.content.Context
import android.net.Uri
import com.example.data.db.CustomEqPresetEntity
import com.example.data.db.FavoriteSongEntity
import com.example.data.db.HiddenSongEntity
import com.example.data.db.MusicDao
import com.example.data.db.PlaylistEntity
import com.example.data.db.PlaylistSongCrossRef
import com.example.data.db.SongSpeedPitchEntity
import com.example.data.db.SongTagOverrideEntity
import com.example.data.model.EqPreset
import com.example.data.model.Playlist
import com.example.data.model.Song
import com.example.data.model.SpeedPitchState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class MusicRepository(
    private val context: Context,
    private val dao: MusicDao,
    private val scanner: LocalAudioScanner,
    private val demoSynthesizer: DemoAudioSynthesizer,
    private val prefs: AudioPreferencesRepository
) {
    private val rawSongs = MutableStateFlow<List<Song>>(emptyList())

    val songs: Flow<List<Song>> = combine(
        rawSongs,
        dao.observeFavoriteIds(),
        dao.observeHiddenIds(),
        dao.observeTagOverrides()
    ) { baseSongs, favoriteIds, hiddenIds, overrides ->
        val favSet = favoriteIds.toSet()
        val hiddenSet = hiddenIds.toSet()
        val overrideMap = overrides.associateBy { it.songId }

        baseSongs.mapNotNull { song ->
            if (song.id in hiddenSet) return@mapNotNull null
            val ov = overrideMap[song.id]
            song.copy(
                title = ov?.title?.takeIf { it.isNotBlank() } ?: song.title,
                artist = ov?.artist?.takeIf { it.isNotBlank() } ?: song.artist,
                album = ov?.album?.takeIf { it.isNotBlank() } ?: song.album,
                albumArtUri = ov?.customArtPath?.let { path ->
                    if (File(path).exists()) Uri.fromFile(File(path)).toString() else song.albumArtUri
                } ?: song.albumArtUri,
                isFavorite = song.id in favSet,
                isHidden = false
            )
        }
    }

    val playlists: Flow<List<Playlist>> = combine(
        dao.observePlaylists(),
        dao.observeAllPlaylistRefs()
    ) { entities, refs ->
        val grouped = refs.groupBy { it.playlistId }
        entities.map { entity ->
            Playlist(
                id = entity.id,
                name = entity.name,
                songIds = grouped[entity.id]?.map { it.songId }.orEmpty(),
                createdAt = entity.createdAt
            )
        }
    }

    val customEqPresets: Flow<List<EqPreset>> = dao.observeCustomPresets().map { list ->
        list.map { entity ->
            val levels = entity.bandsCsv.split(",")
                .mapNotNull { it.toFloatOrNull() }
                .let { if (it.size == 10) it else List(10) { 0f } }
            EqPreset(name = entity.name, bandLevelsDb = levels, isCustom = true)
        }
    }

    val speedPitchState: Flow<SpeedPitchState> = combine(
        prefs.globalSpeed,
        prefs.globalPitch,
        prefs.excludeOwnSpeed,
        dao.observeSongSpeedPitch()
    ) { gSpeed, gPitch, excludeOwn, overrides ->
        SpeedPitchState(
            globalSpeed = gSpeed,
            globalPitch = gPitch,
            excludeFilesWithOwnSettings = excludeOwn,
            perSongOverrides = overrides.associate { it.songId to (it.speed to it.pitch) }
        )
    }

    val hiddenCount: Flow<Int> = dao.observeHiddenIds().map { it.size }

    suspend fun refreshLibrary(includeDemoFallback: Boolean = true): List<Song> {
        val deviceSongs = scanner.scanDeviceAudio()
        val finalSongs = if (deviceSongs.isNotEmpty()) {
            val stemDir = File(context.filesDir, "demo_tracks")
            val vocalsStem = File(stemDir, "tu_hi_bata_vocals.m4a")
            val instStem = File(stemDir, "tu_hi_bata_instrumental.m4a")
            val needsStems = deviceSongs.any { it.title.contains("tu hi bata", ignoreCase = true) }
            if (needsStems && (!vocalsStem.exists() || !instStem.exists())) {
                demoSynthesizer.ensureDemoTracks()
            }
            val vPath = vocalsStem.takeIf { it.exists() && it.length() > 1024L }?.absolutePath
            val iPath = instStem.takeIf { it.exists() && it.length() > 1024L }?.absolutePath
            deviceSongs.map { song ->
                if (song.title.contains("tu hi bata", ignoreCase = true) && vPath != null && iPath != null) {
                    song.copy(vocalsFilePath = vPath, instrumentalFilePath = iPath)
                } else {
                    song
                }
            }
        } else if (includeDemoFallback) {
            demoSynthesizer.ensureDemoTracks()
        } else {
            emptyList()
        }
        rawSongs.value = finalSongs
        return finalSongs
    }

    suspend fun loadDemoTracks() {
        val demos = demoSynthesizer.ensureDemoTracks()
        val existingIds = rawSongs.value.map { it.id }.toSet()
        rawSongs.value = rawSongs.value + demos.filter { it.id !in existingIds }
    }

    suspend fun toggleFavorite(song: Song) {
        if (song.isFavorite) {
            dao.removeFavorite(song.id)
        } else {
            dao.addFavorite(FavoriteSongEntity(song.id))
        }
    }

    suspend fun hideSong(songId: Long) {
        dao.hideSong(HiddenSongEntity(songId))
    }

    suspend fun unhideAllSongs() {
        dao.unhideAll()
    }

    suspend fun removeSongFromMemory(songId: Long) {
        rawSongs.value = rawSongs.value.filterNot { it.id == songId }
    }

    suspend fun updateTags(songId: Long, title: String, artist: String, album: String) {
        val existing = dao.getTagOverride(songId)
        dao.upsertTagOverride(
            SongTagOverrideEntity(
                songId = songId,
                title = title.trim(),
                artist = artist.trim(),
                album = album.trim(),
                customArtPath = existing?.customArtPath
            )
        )
    }

    suspend fun setCustomArtwork(songId: Long, sourceUri: Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            val artDir = File(context.filesDir, "custom_art").apply { mkdirs() }
            val destFile = File(artDir, "art_${songId}_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(destFile).use { output -> input.copyTo(output) }
            } ?: return@withContext false

            val existing = dao.getTagOverride(songId)
            dao.upsertTagOverride(
                SongTagOverrideEntity(
                    songId = songId,
                    title = existing?.title,
                    artist = existing?.artist,
                    album = existing?.album,
                    customArtPath = destFile.absolutePath
                )
            )
            true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun createPlaylist(name: String): Long {
        return dao.insertPlaylist(PlaylistEntity(name = name.trim()))
    }

    suspend fun deletePlaylist(playlistId: Long) {
        dao.clearPlaylistRefs(playlistId)
        dao.deletePlaylist(playlistId)
    }

    suspend fun addSongToPlaylist(playlistId: Long, songId: Long) {
        dao.addSongToPlaylist(PlaylistSongCrossRef(playlistId = playlistId, songId = songId))
    }

    suspend fun removeSongFromPlaylist(playlistId: Long, songId: Long) {
        dao.removeSongFromPlaylist(playlistId = playlistId, songId = songId)
    }

    suspend fun saveCustomPreset(name: String, bands: List<Float>) {
        dao.upsertCustomPreset(
            CustomEqPresetEntity(
                name = name.trim(),
                bandsCsv = bands.joinToString(",") { "%.2f".format(it) }
            )
        )
    }

    suspend fun deleteCustomPreset(name: String) {
        dao.deleteCustomPreset(name)
    }

    suspend fun saveGlobalSpeedPitch(speed: Float, pitch: Float, excludeOwn: Boolean) {
        prefs.saveGlobalSpeedPitch(speed, pitch, excludeOwn)
        if (!excludeOwn) {
            dao.clearAllSongSpeedPitch()
        }
    }

    suspend fun saveSongSpeedPitch(songId: Long, speed: Float, pitch: Float) {
        dao.upsertSongSpeedPitch(SongSpeedPitchEntity(songId, speed, pitch))
    }
}
