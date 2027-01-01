package com.example

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.LibraryTab
import com.example.data.model.Song
import com.example.ui.components.EqualizerScreen
import com.example.ui.components.LibraryScreen
import com.example.ui.components.NowPlayingScreen
import com.example.ui.components.PermissionRationaleScreen
import com.example.ui.components.SongOptionsBottomSheet
import com.example.ui.components.SpeedPitchDialog
import com.example.ui.theme.CharcoalBg
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.EqGold
import com.example.ui.theme.SonicWaveTheme
import com.example.ui.theme.TextPrimary
import com.example.ui.viewmodel.FilterType
import com.example.ui.viewmodel.MusicViewModel

private enum class AppScreen { LIBRARY, NOW_PLAYING, EQUALIZER }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as SonicWaveApplication
        setContent {
            SonicWaveTheme {
                val vm: MusicViewModel = viewModel(
                    factory = MusicViewModel.Factory(app, app.container)
                )
                SonicWaveRoot(viewModel = vm)
            }
        }
    }
}

@Composable
private fun SonicWaveRoot(viewModel: MusicViewModel) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val playerState by viewModel.playerState.collectAsStateWithLifecycle()
    val effectsState by viewModel.effectsState.collectAsStateWithLifecycle()
    val speedPitchState by viewModel.speedPitchState.collectAsStateWithLifecycle()
    val backgroundPlaybackEnabled by viewModel.backgroundPlaybackEnabled.collectAsStateWithLifecycle()
    val instrumentalEnabled by viewModel.instrumentalEnabled.collectAsStateWithLifecycle()
    val vocalsEnabled by viewModel.vocalsEnabled.collectAsStateWithLifecycle()

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP && (context as? Activity)?.isChangingConfigurations != true) {
                viewModel.onAppBackgrounded()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var currentScreen by remember { mutableStateOf(AppScreen.LIBRARY) }
    var eqReturnScreen by remember { mutableStateOf(AppScreen.NOW_PLAYING) }
    var optionsSong by remember { mutableStateOf<Song?>(null) }
    var pendingArtworkSongId by remember { mutableStateOf<Long?>(null) }
    var showSpeedPitchDialog by remember { mutableStateOf(false) }
    var speedPitchTargetSong by remember { mutableStateOf<Song?>(null) }
    var showOutputDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.toastMessage) {
        val msg = uiState.toastMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearMessage()
    }

    val audioPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_AUDIO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[audioPermission] == true
        viewModel.onPermissionResult(granted)
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val songId = pendingArtworkSongId
        if (uri != null && songId != null) {
            viewModel.updateSongArtwork(songId, uri)
        }
        pendingArtworkSongId = null
    }

    val requestAudioPermissions: () -> Unit = {
        val perms = buildList {
            add(audioPermission)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }.toTypedArray()
        val alreadyGranted = ContextCompat.checkSelfPermission(context, audioPermission) ==
            PackageManager.PERMISSION_GRANTED
        if (alreadyGranted) {
            viewModel.onPermissionResult(true)
        } else {
            permissionLauncher.launch(perms)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CharcoalBg)
    ) {
        if (uiState.showPermissionRationale) {
            PermissionRationaleScreen(
                onRequestPermission = requestAudioPermissions,
                onContinueWithDemo = { viewModel.continueWithBundledDemo() }
            )
        } else {
            Scaffold(
                containerColor = CharcoalBg,
                snackbarHost = {
                    SnackbarHost(snackbarHostState) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = CharcoalSurface,
                            contentColor = TextPrimary,
                            actionColor = EqGold
                        )
                    }
                }
            ) { _ ->
                AnimatedContent(
                    targetState = currentScreen,
                    transitionSpec = {
                        (fadeIn() + slideInVertically { it / 16 }) togetherWith
                            (fadeOut() + slideOutVertically { it / 16 })
                    },
                    label = "screen_transition"
                ) { screen ->
                    when (screen) {
                        AppScreen.LIBRARY -> LibraryScreen(
                            uiState = uiState,
                            playerState = playerState,
                            onSelectTab = viewModel::selectTab,
                            onSearchQueryChange = viewModel::setSearchQuery,
                            onSongClick = { song, queue ->
                                viewModel.playSong(song, queue)
                                currentScreen = AppScreen.NOW_PLAYING
                            },
                            onSongMoreClick = { song -> optionsSong = song },
                            onOpenNowPlaying = { currentScreen = AppScreen.NOW_PLAYING },
                            onOpenEqualizer = {
                                eqReturnScreen = AppScreen.LIBRARY
                                currentScreen = AppScreen.EQUALIZER
                            },
                            onTogglePlayPause = viewModel::togglePlayPause,
                            onSkipNext = viewModel::skipNext,
                            onRefreshLibrary = requestAudioPermissions,
                            onCreatePlaylist = viewModel::createPlaylist,
                            onDeletePlaylist = viewModel::deletePlaylist,
                            onOpenFilter = viewModel::openFilter,
                            onClearFilter = viewModel::clearFilter,
                            onUnhideAll = viewModel::unhideAllSongs
                        )

                        AppScreen.NOW_PLAYING -> NowPlayingScreen(
                            playerState = playerState,
                            effectsState = effectsState,
                            onBack = { currentScreen = AppScreen.LIBRARY },
                            onToggleFavorite = viewModel::toggleFavorite,
                            onOpenOptions = { song -> optionsSong = song },
                            onOpenSpeedPitch = {
                                speedPitchTargetSong = playerState.currentSong
                                showSpeedPitchDialog = true
                            },
                            onOpenEqualizer = {
                                eqReturnScreen = AppScreen.NOW_PLAYING
                                currentScreen = AppScreen.EQUALIZER
                            },
                            onToggleShuffle = viewModel::toggleShuffle,
                            onPrevious = viewModel::skipPrevious,
                            onTogglePlayPause = viewModel::togglePlayPause,
                            onNext = viewModel::skipNext,
                            onSeekTo = viewModel::seekTo,
                            onSeekBy = viewModel::seekBy,
                            onSelectQueueSong = { song -> viewModel.playSong(song) },
                            onMoveQueueItem = viewModel::moveQueueItem,
                            onAudioOutputClick = { showOutputDialog = true }
                        )

                        AppScreen.EQUALIZER -> EqualizerScreen(
                            effectsState = effectsState,
                            allPresets = uiState.allPresets,
                            customPresets = uiState.customPresets,
                            onBack = { currentScreen = eqReturnScreen },
                            onEqEnabledChange = viewModel::setEqEnabled,
                            onSelectPreset = viewModel::selectPreset,
                            onBandLevelChange = viewModel::setBandLevel,
                            onSaveCustomPreset = viewModel::saveCustomPreset,
                            onDeleteCustomPreset = viewModel::deleteCustomPreset,
                            onBassBoostEnabledChange = viewModel::setBassBoostEnabled,
                            onBassBoostStrengthChange = viewModel::setBassBoostStrength,
                            onVirtualizerEnabledChange = viewModel::setVirtualizerEnabled,
                            onVirtualizerStrengthChange = viewModel::setVirtualizerStrength,
                            onVolumeChange = viewModel::setAppVolume,
                            onAmplifierEnabledChange = viewModel::setAmplifierEnabled,
                            onAmplifierStrengthChange = viewModel::setAmplifierStrength,
                            onReverbPresetClick = viewModel::setReverbPreset,
                            onBalanceEnabledChange = viewModel::setBalanceEnabled,
                            onLeftBalanceChange = viewModel::setLeftBalance,
                            onRightBalanceChange = viewModel::setRightBalance,
                            onAntiClipLimiterChange = viewModel::setAntiClipLimiterEnabled,
                            outputDetails = playerState.outputDetails,
                            onAutoRouteOptChange = viewModel::setAutoRouteOptimizationEnabled
                        )
                    }
                }
            }
        }
    }

    if (showOutputDialog) {
        val details = playerState.outputDetails
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showOutputDialog = false },
            containerColor = CharcoalSurface,
            title = {
                androidx.compose.material3.Text(
                    "Audio Output Quality",
                    color = TextPrimary
                )
            },
            text = {
                androidx.compose.foundation.layout.Column {
                    androidx.compose.material3.Text(
                        "Device: ${details.deviceName}",
                        color = EqGold
                    )
                    androidx.compose.material3.Text(
                        "Route: ${details.route.displayName} • Max ${details.maxSampleRateHz / 1000} kHz",
                        color = TextPrimary
                    )
                    androidx.compose.material3.Text(
                        "DSP: ${playerState.dspEngineLabel}",
                        color = com.example.ui.theme.TextSecondary
                    )
                    androidx.compose.material3.Text(
                        "Profile: ${details.route.tuningNote} (${details.route.limiterThresholdDb} dBFS)",
                        color = com.example.ui.theme.SpeedGreen
                    )
                    androidx.compose.foundation.layout.Spacer(
                        modifier = androidx.compose.ui.Modifier.padding(top = 12.dp)
                    )
                    androidx.compose.foundation.layout.Row(
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                    ) {
                        androidx.compose.material3.Text(
                            "Auto BT & Headphone Tuning",
                            color = TextPrimary,
                            modifier = androidx.compose.ui.Modifier.weight(1f)
                        )
                        com.example.ui.components.StudioToggleSwitch(
                            checked = effectsState.autoRouteOptimizationEnabled,
                            onCheckedChange = viewModel::setAutoRouteOptimizationEnabled,
                            label = "Auto BT and Headphone Tuning"
                        )
                    }
                }
            },
            confirmButton = {
                androidx.compose.material3.Button(
                    onClick = {
                        showOutputDialog = false
                        runCatching {
                            context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
                        }
                    },
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = EqGold,
                        contentColor = CharcoalBg
                    )
                ) {
                    androidx.compose.material3.Text("Bluetooth Settings")
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { showOutputDialog = false }) {
                    androidx.compose.material3.Text("Close", color = com.example.ui.theme.TextSecondary)
                }
            }
        )
    }

    // Song Options Bottom Sheet (Reference Image 5)
    optionsSong?.let { song ->
        val (songSpeed, _) = speedPitchState.effectiveFor(song.id)
        SongOptionsBottomSheet(
            song = song,
            appVolume = effectsState.appVolume,
            isMuted = effectsState.isMuted,
            sleepTimerRemainingSec = playerState.sleepTimerRemainingSec,
            currentSpeed = songSpeed,
            instrumentalEnabled = instrumentalEnabled,
            vocalsEnabled = vocalsEnabled,
            backgroundPlaybackEnabled = backgroundPlaybackEnabled,
            playlists = uiState.playlists,
            onDismiss = { optionsSong = null },
            onShare = { viewModel.shareSong(song) },
            onEditTags = { title, artist, album ->
                viewModel.updateSongTags(song.id, title, artist, album)
            },
            onAddToPlaylist = { playlistId ->
                viewModel.addSongToPlaylist(playlistId, song.id)
            },
            onCreatePlaylistAndAdd = { name ->
                viewModel.createPlaylistAndAdd(name, song.id)
            },
            onViewArtist = {
                viewModel.selectTab(LibraryTab.SONGS)
                viewModel.openFilter(FilterType.ARTIST, song.artist)
                currentScreen = AppScreen.LIBRARY
            },
            onViewAlbum = {
                viewModel.selectTab(LibraryTab.SONGS)
                viewModel.openFilter(FilterType.ALBUM, song.album)
                currentScreen = AppScreen.LIBRARY
            },
            onPickArtwork = {
                pendingArtworkSongId = song.id
                photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onSetSleepTimer = viewModel::startSleepTimer,
            onSetRingtone = {
                val started = viewModel.setAsRingtone(song)
                if (!started && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS).apply {
                        data = Uri.parse("package:${context.packageName}")
                    }
                    runCatching { context.startActivity(intent) }
                    viewModel.showMessage("Grant 'Modify system settings' to set ringtone")
                }
            },
            onOpenSpeedPitch = {
                speedPitchTargetSong = song
                showSpeedPitchDialog = true
            },
            onInstrumentalChange = viewModel::setInstrumentalEnabled,
            onVocalsChange = viewModel::setVocalsEnabled,
            onBackgroundPlaybackChange = viewModel::setBackgroundPlaybackEnabled,
            onHide = { viewModel.hideSong(song) },
            onDelete = { viewModel.deleteSong(song) },
            onVolumeChange = viewModel::setAppVolume,
            onToggleMute = viewModel::toggleMute
        )
    }

    // Speed & Pitch Modal (Simple & Advanced modes)
    if (showSpeedPitchDialog) {
        val target = speedPitchTargetSong ?: playerState.currentSong
        val displayFileName = target?.filePath?.substringAfterLast('/') ?: target?.title
        SpeedPitchDialog(
            songId = target?.id,
            songFileName = displayFileName,
            speedPitchState = speedPitchState,
            onDismiss = {
                showSpeedPitchDialog = false
                speedPitchTargetSong = null
            },
            onApplyGlobal = viewModel::applyGlobalSpeedPitch,
            onApplyForSong = viewModel::applySongSpeedPitch
        )
    }
}
