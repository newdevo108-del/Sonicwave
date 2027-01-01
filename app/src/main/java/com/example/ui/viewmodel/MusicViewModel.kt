package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.AppContainer
import com.example.audio.AudioEffectsEngine
import com.example.audio.PlaybackService
import com.example.audio.PlayerState
import com.example.audio.VocalIsolationMode
import com.example.data.model.AlbumInfo
import com.example.data.model.ArtistInfo
import com.example.data.model.AudioEffectsState
import com.example.data.model.EqConstants
import com.example.data.model.EqPreset
import com.example.data.model.FolderInfo
import com.example.data.model.LibraryTab
import com.example.data.model.Playlist
import com.example.data.model.ReverbPreset
import com.example.data.model.Song
import com.example.data.model.SpeedPitchState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MusicUiState(
    val songs: List<Song> = emptyList(),
    val playlists: List<Playlist> = emptyList(),
    val albums: List<AlbumInfo> = emptyList(),
    val artists: List<ArtistInfo> = emptyList(),
    val folders: List<FolderInfo> = emptyList(),
    val customPresets: List<EqPreset> = emptyList(),
    val allPresets: List<EqPreset> = EqConstants.BUILT_IN_PRESETS,
    val selectedTab: LibraryTab = LibraryTab.SONGS,
    val searchQuery: String = "",
    val hiddenCount: Int = 0,
    val hasAudioPermission: Boolean = false,
    val showPermissionRationale: Boolean = true,
    val toastMessage: String? = null,
    val activeFilterTitle: String? = null,
    val activeFilterType: FilterType? = null
) {
    val filteredSongs: List<Song>
        get() = when (activeFilterType) {
            FilterType.ALBUM -> songs.filter { it.album == activeFilterTitle }
            FilterType.ARTIST -> songs.filter { it.artist == activeFilterTitle }
            FilterType.FOLDER -> songs.filter { it.folderPath == activeFilterTitle || it.folderName == activeFilterTitle }
            FilterType.PLAYLIST -> {
                val pid = activeFilterTitle?.toLongOrNull()
                val ids = playlists.find { it.id == pid }?.songIds?.toSet().orEmpty()
                songs.filter { it.id in ids }
            }
            FilterType.FAVORITES -> songs.filter { it.isFavorite }
            null -> songs
        }

    val searchResults: List<Song>
        get() {
            val q = searchQuery.trim().lowercase()
            if (q.isEmpty()) return songs
            return songs.filter {
                it.title.lowercase().contains(q) ||
                    it.artist.lowercase().contains(q) ||
                    it.album.lowercase().contains(q) ||
                    it.folderName.lowercase().contains(q)
            }
        }
}

enum class FilterType { ALBUM, ARTIST, FOLDER, PLAYLIST, FAVORITES }

class MusicViewModel(
    application: Application,
    private val container: AppContainer
) : AndroidViewModel(application) {

    private val repo = container.musicRepository
    private val prefs = container.prefsRepository
    private val player = container.playerController

    private val _selectedTab = MutableStateFlow(LibraryTab.SONGS)
    private val _searchQuery = MutableStateFlow("")
    private val _hasPermission = MutableStateFlow(false)
    private val _showRationale = MutableStateFlow(true)
    private val _toastMessage = MutableStateFlow<String?>(null)
    private val _filter = MutableStateFlow<Pair<FilterType?, String?>>(null to null)

    val playerState: StateFlow<PlayerState> = player.state

    val effectsState: StateFlow<AudioEffectsState> = prefs.effectsState
        .stateIn(viewModelScope, SharingStarted.Eagerly, AudioEffectsState())

    val speedPitchState: StateFlow<SpeedPitchState> = repo.speedPitchState
        .stateIn(viewModelScope, SharingStarted.Eagerly, SpeedPitchState())

    val backgroundPlaybackEnabled: StateFlow<Boolean> = prefs.backgroundPlaybackEnabled
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    val instrumentalEnabled: StateFlow<Boolean> = prefs.instrumentalEnabled
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    val vocalsEnabled: StateFlow<Boolean> = prefs.vocalsEnabled
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    private val libraryData = combine(
        repo.songs,
        repo.playlists,
        repo.customEqPresets,
        repo.hiddenCount
    ) { songs, playlists, customPresets, hiddenCount ->
        LibraryBundle(songs, playlists, customPresets, hiddenCount)
    }

    private val viewControls = combine(
        _selectedTab,
        _searchQuery,
        _hasPermission,
        _showRationale,
        _filter
    ) { tab, query, hasPerm, showRat, filter ->
        ControlsBundle(tab, query, hasPerm, showRat, filter)
    }

    val uiState: StateFlow<MusicUiState> = combine(
        libraryData,
        viewControls,
        _toastMessage
    ) { lib, ctrl, toast ->
        val albums = lib.songs
            .groupBy { it.album }
            .map { (name, tracks) ->
                AlbumInfo(
                    name = name,
                    artist = tracks.first().artist,
                    songCount = tracks.size,
                    artUri = tracks.firstOrNull { it.albumArtUri != null }?.albumArtUri,
                    fallbackArtRes = tracks.firstOrNull { it.fallbackArtRes != null }?.fallbackArtRes
                )
            }
            .sortedBy { it.name.lowercase() }

        val artists = lib.songs
            .groupBy { it.artist }
            .map { (name, tracks) ->
                ArtistInfo(
                    name = name,
                    songCount = tracks.size,
                    albumCount = tracks.map { it.album }.distinct().size,
                    artUri = tracks.firstOrNull { it.albumArtUri != null }?.albumArtUri,
                    fallbackArtRes = tracks.firstOrNull { it.fallbackArtRes != null }?.fallbackArtRes
                )
            }
            .sortedBy { it.name.lowercase() }

        val folders = lib.songs
            .groupBy { it.folderPath }
            .map { (path, tracks) ->
                FolderInfo(
                    name = tracks.first().folderName,
                    path = path,
                    songCount = tracks.size
                )
            }
            .sortedBy { it.name.lowercase() }

        val allPresets = EqConstants.BUILT_IN_PRESETS + lib.customPresets

        MusicUiState(
            songs = lib.songs,
            playlists = lib.playlists,
            albums = albums,
            artists = artists,
            folders = folders,
            customPresets = lib.customPresets,
            allPresets = allPresets,
            selectedTab = ctrl.tab,
            searchQuery = ctrl.query,
            hiddenCount = lib.hiddenCount,
            hasAudioPermission = ctrl.hasPermission,
            showPermissionRationale = ctrl.showRationale,
            toastMessage = toast,
            activeFilterType = ctrl.filter.first,
            activeFilterTitle = ctrl.filter.second
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MusicUiState())

    init {
        viewModelScope.launch {
            val dismissed = prefs.onboardingDismissed.first()
            _showRationale.value = !dismissed
            val shuffle = prefs.shuffleEnabled.first()
            player.setShuffleEnabled(shuffle)
        }
        viewModelScope.launch {
            prefs.effectsState.collect { player.applyEffectsState(it) }
        }
        viewModelScope.launch {
            combine(
                prefs.instrumentalEnabled,
                prefs.vocalsEnabled
            ) { instOn, vocalsOn ->
                when {
                    !instOn -> VocalIsolationMode.VOCALS_ONLY
                    !vocalsOn -> VocalIsolationMode.INSTRUMENTAL_ONLY
                    else -> VocalIsolationMode.FULL_MIX
                }
            }.collect { mode ->
                player.setVocalIsolationMode(mode)
            }
        }
        viewModelScope.launch {
            repo.speedPitchState.collect { player.applySpeedPitchState(it) }
        }
        viewModelScope.launch {
            repo.songs.collect { player.syncSongs(it) }
        }
        refreshLibrary()
    }

    fun onPermissionResult(granted: Boolean) {
        _hasPermission.value = granted
        _showRationale.value = false
        viewModelScope.launch {
            prefs.setOnboardingDismissed(true)
            refreshLibrary()
            if (granted) showMessage("Music library refreshed")
        }
    }

    fun continueWithBundledDemo() {
        _showRationale.value = false
        viewModelScope.launch {
            prefs.setOnboardingDismissed(true)
            repo.loadDemoTracks()
            showMessage("Loaded bundled studio sample tracks")
        }
    }

    fun refreshLibrary() {
        viewModelScope.launch {
            repo.refreshLibrary(includeDemoFallback = true)
        }
    }

    fun selectTab(tab: LibraryTab) {
        _selectedTab.value = tab
        if (tab != LibraryTab.SONGS) {
            _filter.value = null to null
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun openFilter(type: FilterType, value: String) {
        _filter.value = type to value
    }

    fun clearFilter() {
        _filter.value = null to null
    }

    fun playSong(song: Song, queue: List<Song>? = null) {
        player.playSong(song, queue)
    }

    fun togglePlayPause() = player.togglePlayPause()
    fun pause() = player.pause()
    fun seekTo(ms: Long) = player.seekTo(ms)
    fun seekBy(deltaMs: Long) = player.seekBy(deltaMs)
    fun skipNext() = player.skipNext()
    fun skipPrevious() = player.skipPrevious()
    fun moveQueueItem(from: Int, to: Int) = player.moveQueueItem(from, to)

    fun toggleShuffle() {
        val next = !player.state.value.shuffleEnabled
        player.setShuffleEnabled(next)
        viewModelScope.launch { prefs.setShuffleEnabled(next) }
    }

    fun setBackgroundPlaybackEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setBackgroundPlaybackEnabled(enabled)
            showMessage(
                if (enabled) "Play in background ON — continues when minimized"
                else "Play in background OFF — stops when app closes"
            )
        }
    }

    fun setInstrumentalEnabled(enabled: Boolean) {
        val nextMode = if (enabled) VocalIsolationMode.FULL_MIX else VocalIsolationMode.VOCALS_ONLY
        player.setVocalIsolationMode(nextMode)
        viewModelScope.launch {
            prefs.setInstrumentalEnabled(enabled)
            if (!enabled) prefs.setVocalsEnabled(true)
            val isStem = player.state.value.currentSong?.vocalsFilePath != null
            showMessage(
                if (enabled) "Instrumental ON — Full song restored"
                else if (isStem) "Instrumental OFF — Studio vocals only"
                else "Instrumental OFF — Instrumental removed (Vocals only)"
            )
        }
    }

    fun setVocalsEnabled(enabled: Boolean) {
        val nextMode = if (enabled) VocalIsolationMode.FULL_MIX else VocalIsolationMode.INSTRUMENTAL_ONLY
        player.setVocalIsolationMode(nextMode)
        viewModelScope.launch {
            if (!enabled) prefs.setInstrumentalEnabled(true)
            prefs.setVocalsEnabled(enabled)
            val isStem = player.state.value.currentSong?.instrumentalFilePath != null
            showMessage(
                if (enabled) "Vocals ON — Full song restored"
                else if (isStem) "Vocals OFF — Studio instrumental only"
                else "Vocals OFF — Vocals removed (Instrumental only)"
            )
        }
    }

    fun onAppBackgrounded() {
        if (!backgroundPlaybackEnabled.value) {
            player.pause(updateNotification = false)
            PlaybackService.stopService(getApplication())
        }
    }

    fun toggleFavorite(song: Song) {
        viewModelScope.launch {
            repo.toggleFavorite(song)
            showMessage(if (song.isFavorite) "Removed from Favorites" else "Added to Favorites")
        }
    }

    fun hideSong(song: Song) {
        viewModelScope.launch {
            repo.hideSong(song.id)
            if (player.state.value.currentSong?.id == song.id) {
                player.skipNext(autoPlay = false)
            }
            showMessage("Hidden \"${song.title}\" from library")
        }
    }

    fun unhideAllSongs() {
        viewModelScope.launch {
            repo.unhideAllSongs()
            showMessage("Restored hidden songs")
        }
    }

    fun deleteSong(song: Song) {
        viewModelScope.launch {
            if (!song.isDemoTrack) {
                runCatching {
                    getApplication<Application>().contentResolver.delete(Uri.parse(song.uriString), null, null)
                }
            } else {
                repo.hideSong(song.id)
            }
            repo.removeSongFromMemory(song.id)
            if (player.state.value.currentSong?.id == song.id) {
                player.skipNext(autoPlay = false)
            }
            showMessage("Deleted \"${song.title}\"")
        }
    }

    fun updateSongTags(songId: Long, title: String, artist: String, album: String) {
        viewModelScope.launch {
            repo.updateTags(songId, title, artist, album)
            showMessage("Audio tags saved")
        }
    }

    fun updateSongArtwork(songId: Long, uri: Uri) {
        viewModelScope.launch {
            val ok = repo.setCustomArtwork(songId, uri)
            showMessage(if (ok) "Cover artwork updated" else "Could not load selected image")
        }
    }

    fun createPlaylist(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repo.createPlaylist(name)
            showMessage("Playlist \"$name\" created")
        }
    }

    fun createPlaylistAndAdd(name: String, songId: Long) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val id = repo.createPlaylist(name)
            repo.addSongToPlaylist(id, songId)
            showMessage("Added to new playlist \"$name\"")
        }
    }

    fun deletePlaylist(playlistId: Long) {
        viewModelScope.launch {
            repo.deletePlaylist(playlistId)
            showMessage("Playlist deleted")
        }
    }

    fun addSongToPlaylist(playlistId: Long, songId: Long) {
        viewModelScope.launch {
            repo.addSongToPlaylist(playlistId, songId)
            showMessage("Added to playlist")
        }
    }

    fun startSleepTimer(minutes: Int) {
        player.startSleepTimer(minutes)
        showMessage(if (minutes > 0) "Sleep timer set for $minutes min" else "Sleep timer canceled")
    }

    fun setAsRingtone(song: Song): Boolean {
        val ctx = getApplication<Application>()
        if (!AudioEffectsEngine.canWriteSettings(ctx)) return false
        AudioEffectsEngine.setAsRingtone(ctx, song)
            .onSuccess { showMessage(it) }
            .onFailure { showMessage(it.message ?: "Failed to set ringtone") }
        return true
    }

    fun shareSong(song: Song) {
        player.shareSong(song)
    }

    // Audio Effects mutations
    private fun updateEffects(transform: (AudioEffectsState) -> AudioEffectsState) {
        val next = transform(effectsState.value)
        player.applyEffectsState(next)
        viewModelScope.launch { prefs.saveEffectsState(next) }
    }

    fun setEqEnabled(enabled: Boolean) = updateEffects { it.copy(eqEnabled = enabled) }

    fun selectPreset(preset: EqPreset) = updateEffects {
        it.copy(
            selectedPresetName = preset.name,
            bandLevelsDb = preset.bandLevelsDb,
            eqEnabled = true
        )
    }

    fun setBandLevel(bandIndex: Int, valueDb: Float) = updateEffects { state ->
        val updated = state.bandLevelsDb.toMutableList()
        if (bandIndex in updated.indices) {
            updated[bandIndex] = valueDb.coerceIn(-12f, 12f)
        }
        state.copy(
            bandLevelsDb = updated,
            selectedPresetName = "Custom",
            eqEnabled = true
        )
    }

    fun saveCustomPreset(name: String) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        val bands = effectsState.value.bandLevelsDb
        viewModelScope.launch {
            repo.saveCustomPreset(clean, bands)
            updateEffects { it.copy(selectedPresetName = clean) }
            showMessage("Saved preset \"$clean\"")
        }
    }

    fun deleteCustomPreset(name: String) {
        viewModelScope.launch {
            repo.deleteCustomPreset(name)
            val fallback = EqConstants.BUILT_IN_PRESETS.first()
            updateEffects { it.copy(selectedPresetName = fallback.name, bandLevelsDb = fallback.bandLevelsDb) }
            showMessage("Deleted preset \"$name\"")
        }
    }

    fun setBassBoostEnabled(enabled: Boolean) = updateEffects { it.copy(bassBoostEnabled = enabled) }
    fun setBassBoostStrength(value: Float) = updateEffects {
        it.copy(bassBoostStrength = value.coerceIn(0f, 1f), bassBoostEnabled = true)
    }

    fun setVirtualizerEnabled(enabled: Boolean) = updateEffects { it.copy(virtualizerEnabled = enabled) }
    fun setVirtualizerStrength(value: Float) = updateEffects {
        it.copy(virtualizerStrength = value.coerceIn(0f, 1f), virtualizerEnabled = true)
    }

    fun setAppVolume(value: Float) = updateEffects {
        it.copy(appVolume = value.coerceIn(0f, 1f), isMuted = value <= 0.001f)
    }

    fun toggleMute() = updateEffects {
        it.copy(isMuted = !it.isMuted)
    }

    fun setAmplifierEnabled(enabled: Boolean) = updateEffects { it.copy(amplifierEnabled = enabled) }
    fun setAmplifierStrength(value: Float) = updateEffects {
        it.copy(amplifierStrength = value.coerceIn(0f, 1f), amplifierEnabled = true)
    }

    fun setReverbPreset(preset: ReverbPreset) = updateEffects {
        val next = if (it.reverbPreset == preset) ReverbPreset.NONE else preset
        it.copy(reverbPreset = next)
    }

    fun setBalanceEnabled(enabled: Boolean) = updateEffects { it.copy(balanceEnabled = enabled) }
    fun setLeftBalance(value: Float) = updateEffects {
        it.copy(leftBalance = value.coerceIn(0f, 1f), balanceEnabled = true)
    }
    fun setRightBalance(value: Float) = updateEffects {
        it.copy(rightBalance = value.coerceIn(0f, 1f), balanceEnabled = true)
    }

    fun setAntiClipLimiterEnabled(enabled: Boolean) = updateEffects {
        it.copy(antiClipLimiterEnabled = enabled)
    }

    fun setAutoRouteOptimizationEnabled(enabled: Boolean) = updateEffects {
        it.copy(autoRouteOptimizationEnabled = enabled)
    }

    // Speed & Pitch mutations
    fun applyGlobalSpeedPitch(speed: Float, pitch: Float, excludeOwn: Boolean) {
        viewModelScope.launch {
            repo.saveGlobalSpeedPitch(speed.coerceIn(0.25f, 3.0f), pitch.coerceIn(0.5f, 2.0f), excludeOwn)
            showMessage("Speed %.2fx • Pitch %.2f".format(speed, pitch))
        }
    }

    fun applySongSpeedPitch(songId: Long, speed: Float, pitch: Float) {
        viewModelScope.launch {
            repo.saveSongSpeedPitch(songId, speed.coerceIn(0.25f, 3.0f), pitch.coerceIn(0.5f, 2.0f))
            showMessage("Track speed %.2fx • Pitch %.2f".format(speed, pitch))
        }
    }

    fun showMessage(msg: String) {
        _toastMessage.value = msg
    }

    fun clearMessage() {
        _toastMessage.value = null
    }

    private data class LibraryBundle(
        val songs: List<Song>,
        val playlists: List<Playlist>,
        val customPresets: List<EqPreset>,
        val hiddenCount: Int
    )

    private data class ControlsBundle(
        val tab: LibraryTab,
        val query: String,
        val hasPermission: Boolean,
        val showRationale: Boolean,
        val filter: Pair<FilterType?, String?>
    )

    class Factory(
        private val application: Application,
        private val container: AppContainer
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MusicViewModel(application, container) as T
        }
    }
}
