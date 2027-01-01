package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.BluetoothAudio
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Forward5
import androidx.compose.material.icons.rounded.Headset
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay5
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material.icons.rounded.Usb
import com.example.data.model.AudioOutputRoute
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.audio.PlayerState
import com.example.data.model.AudioEffectsState
import com.example.data.model.Song
import com.example.ui.theme.CharcoalBg
import com.example.ui.theme.CharcoalBorder
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.EqGold
import com.example.ui.theme.NowPlayingPlumBottom
import com.example.ui.theme.NowPlayingPlumTop
import com.example.ui.theme.SpeedGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Sleek Dark Mode Now Playing screen matching Reference Image 5 & 6 with:
 * - Dynamic blurred background derived from current song's Album Art
 * - Large rounded-square Album Artwork (swipeable pager for Art / Audio Info / Queue preview)
 * - Heart toggle, Audio Output indicator, Three-dot More Menu
 * - Crisp seekbar + Speed/Pitch shortcut button + timestamps
 * - Shuffle, Previous, Large Play/Pause, Next, Equalizer shortcut
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NowPlayingScreen(
    playerState: PlayerState,
    effectsState: AudioEffectsState,
    onBack: () -> Unit,
    onToggleFavorite: (Song) -> Unit,
    onOpenOptions: (Song) -> Unit,
    onOpenSpeedPitch: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onToggleShuffle: () -> Unit,
    onPrevious: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onSeekBy: (Long) -> Unit,
    onSelectQueueSong: (Song) -> Unit,
    onMoveQueueItem: (Int, Int) -> Unit,
    onAudioOutputClick: () -> Unit
) {
    BackHandler(onBack = onBack)

    val song = playerState.currentSong
    var showQueueSheet by remember { mutableStateOf(false) }
    val pagerState = rememberPagerState(pageCount = { 3 })

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(NowPlayingPlumTop, NowPlayingPlumBottom))
            )
    ) {
        // Dynamic blurred background from active album art
        val artModel: Any? = song?.albumArtUri ?: song?.fallbackArtRes
        if (artModel != null) {
            AsyncImage(
                model = artModel,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .blur(64.dp)
            )
        }
        // Rich atmospheric gradient scrim for high contrast text legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xBB19121B),
                            Color(0xAA261822),
                            Color(0xE6141117),
                            Color(0xFA110F14)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar: Back, Song Title & Artist, Queue button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("np_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = TextPrimary
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = song?.title ?: "No Track Selected",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = song?.artist ?: "",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = { showQueueSheet = true },
                    modifier = Modifier.testTag("np_queue_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                        contentDescription = stringResource(R.string.cd_queue),
                        tint = TextPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.weight(0.5f))

            // Swipeable Centerpiece (Artwork / Audio Specs / Up Next)
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
            ) { page ->
                when (page) {
                    0 -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(6.dp)
                                .shadow(24.dp, RoundedCornerShape(24.dp))
                                .clip(RoundedCornerShape(24.dp))
                        ) {
                            SongArtwork(
                                song = song,
                                cornerRadius = 24.dp,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                    1 -> {
                        // Audio Engine Spec Card
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(8.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(CharcoalSurface.copy(alpha = 0.85f))
                                .border(1.dp, CharcoalBorder, RoundedCornerShape(24.dp))
                                .padding(24.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text("AUDIO ENGINE", style = MaterialTheme.typography.labelLarge, color = EqGold)
                            Spacer(modifier = Modifier.height(14.dp))
                            SpecRow("Album", song?.album ?: "-")
                            SpecRow("Output", "${playerState.outputDetails.route.displayName} (${playerState.outputDetails.maxSampleRateHz / 1000} kHz)")
                            SpecRow("DSP Engine", playerState.dspEngineLabel)
                            val activeThresh = if (effectsState.autoRouteOptimizationEnabled) playerState.outputDetails.route.limiterThresholdDb else -0.5f
                            SpecRow("Peak Limiter", if (effectsState.antiClipLimiterEnabled) "ON ($activeThresh dBFS)" else "OFF")
                            SpecRow("EQ Preset", if (effectsState.eqEnabled) effectsState.selectedPresetName else "Bypassed")
                            SpecRow("Reverb", effectsState.reverbPreset.label)
                            SpecRow("Bass Boost", if (effectsState.bassBoostEnabled) "${(effectsState.bassBoostStrength * 100).toInt()}%" else "Off")
                            SpecRow("Speed / Pitch", "%.2fx / %.2f".format(playerState.activeSpeed, playerState.activePitch))
                        }
                    }
                    else -> {
                        // Up Next Quick Preview
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(8.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(CharcoalSurface.copy(alpha = 0.85f))
                                .border(1.dp, CharcoalBorder, RoundedCornerShape(24.dp))
                                .padding(18.dp)
                        ) {
                            Text("UP NEXT", style = MaterialTheme.typography.labelLarge, color = EqGold)
                            Spacer(modifier = Modifier.height(10.dp))
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                itemsIndexed(playerState.queue.take(6)) { _, item ->
                                    val isCurrent = item.id == song?.id
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (isCurrent) EqGold.copy(alpha = 0.14f) else Color.Transparent)
                                            .clickable { onSelectQueueSong(item) }
                                            .padding(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        SongArtwork(item, cornerRadius = 8.dp, modifier = Modifier.size(38.dp))
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                item.title,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = if (isCurrent) EqGold else TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                item.artist,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextSecondary,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // 3 Pager Indicator Dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(3) { idx ->
                    val dotColor by animateColorAsState(
                        if (pagerState.currentPage == idx) TextPrimary else TextMuted.copy(alpha = 0.5f),
                        label = "dot"
                    )
                    Box(
                        modifier = Modifier
                            .size(if (pagerState.currentPage == idx) 7.dp else 5.dp)
                            .clip(CircleShape)
                            .background(dotColor)
                    )
                }
            }

            Spacer(modifier = Modifier.weight(0.6f))

            val duration = playerState.durationMs.coerceAtLeast(1L)
            val progress = (playerState.positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
            val isSpeedModified = playerState.activeSpeed != 1.0f || playerState.activePitch != 1.0f

            if (playerState.sleepTimerRemainingSec != null) {
                val rem = playerState.sleepTimerRemainingSec
                Text(
                    text = "Timer ${rem / 60}:${"%02d".format(rem % 60)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = EqGold,
                    modifier = Modifier
                        .padding(bottom = 6.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(EqGold.copy(alpha = 0.14f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            // Action Row: Favorite Heart, Equalizer, Speed/Pitch, Audio Output, More Menu
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { song?.let(onToggleFavorite) },
                    modifier = Modifier.testTag("np_favorite_button")
                ) {
                    Icon(
                        imageVector = if (song?.isFavorite == true) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = stringResource(R.string.cd_favorite),
                        tint = if (song?.isFavorite == true) EqGold else TextPrimary,
                        modifier = Modifier.size(26.dp)
                    )
                }
                IconButton(
                    onClick = onOpenEqualizer,
                    modifier = Modifier.testTag("np_eq_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Equalizer,
                        contentDescription = stringResource(R.string.cd_equalizer),
                        tint = if (effectsState.eqEnabled) EqGold else TextPrimary,
                        modifier = Modifier.size(26.dp)
                    )
                }
                IconButton(
                    onClick = onOpenSpeedPitch,
                    modifier = Modifier.testTag("np_speed_button")
                ) {
                    Box(
                        modifier = Modifier
                            .border(
                                width = 1.2.dp,
                                color = if (isSpeedModified) SpeedGreen else TextPrimary,
                                shape = RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 5.dp, vertical = 3.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SlowMotionVideo,
                            contentDescription = stringResource(R.string.cd_speed_pitch),
                            tint = if (isSpeedModified) SpeedGreen else TextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                IconButton(
                    onClick = onAudioOutputClick,
                    modifier = Modifier.testTag("np_audio_output_button")
                ) {
                    val outRoute = playerState.outputDetails.route
                    val outIcon = when (outRoute) {
                        AudioOutputRoute.BLUETOOTH -> Icons.Rounded.BluetoothAudio
                        AudioOutputRoute.WIRED_HEADSET -> Icons.Rounded.Headset
                        AudioOutputRoute.USB_DAC -> Icons.Rounded.Usb
                        AudioOutputRoute.SPEAKER -> Icons.Rounded.Speaker
                    }
                    Icon(
                        imageVector = outIcon,
                        contentDescription = stringResource(R.string.cd_audio_output),
                        tint = if (outRoute != AudioOutputRoute.SPEAKER) SpeedGreen else TextPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }
                IconButton(
                    onClick = { song?.let(onOpenOptions) },
                    modifier = Modifier.testTag("np_more_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = stringResource(R.string.cd_more_options),
                        tint = TextPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            // Full-width Seekbar
            Slider(
                value = progress,
                onValueChange = { frac -> onSeekTo((frac * duration).toLong()) },
                colors = SliderDefaults.colors(
                    thumbColor = TextPrimary,
                    activeTrackColor = TextPrimary,
                    inactiveTrackColor = TextMuted.copy(alpha = 0.45f)
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // Time labels
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = formatTimeMs(playerState.positionMs),
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
                if (isSpeedModified) {
                    Text(
                        text = "%.2fx • P%.2f".format(playerState.activeSpeed, playerState.activePitch),
                        style = MaterialTheme.typography.labelSmall,
                        color = SpeedGreen
                    )
                }
                Text(
                    text = formatTimeMs(duration),
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Main Transport Controls Row: Shuffle, Prev, -5s, Play/Pause, +5s, Next
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 26.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onToggleShuffle,
                    modifier = Modifier.testTag("np_shuffle_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shuffle,
                        contentDescription = stringResource(R.string.cd_shuffle),
                        tint = if (playerState.shuffleEnabled) EqGold else TextPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                IconButton(
                    onClick = onPrevious,
                    modifier = Modifier.testTag("np_prev_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = stringResource(R.string.cd_previous),
                        tint = TextPrimary,
                        modifier = Modifier.size(32.dp)
                    )
                }
                IconButton(
                    onClick = { onSeekBy(-5_000L) },
                    modifier = Modifier.testTag("np_rewind_5_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Replay5,
                        contentDescription = "Rewind 5 seconds",
                        tint = TextPrimary,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onTogglePlayPause)
                        .testTag("np_play_pause_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (playerState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = stringResource(R.string.cd_play_pause),
                        tint = TextPrimary,
                        modifier = Modifier.size(48.dp)
                    )
                }
                IconButton(
                    onClick = { onSeekBy(5_000L) },
                    modifier = Modifier.testTag("np_forward_5_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Forward5,
                        contentDescription = "Forward 5 seconds",
                        tint = TextPrimary,
                        modifier = Modifier.size(28.dp)
                    )
                }
                IconButton(
                    onClick = onNext,
                    modifier = Modifier.testTag("np_next_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = stringResource(R.string.cd_next),
                        tint = TextPrimary,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }
    }

    if (showQueueSheet) {
        val queueSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showQueueSheet = false },
            sheetState = queueSheetState,
            containerColor = CharcoalSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    "Playback Queue (${playerState.queue.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = EqGold,
                    modifier = Modifier.padding(bottom = 10.dp)
                )
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    itemsIndexed(playerState.queue, key = { idx, item -> "${item.id}_$idx" }) { idx, item ->
                        val active = idx == playerState.currentIndex
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (active) CharcoalElevated else Color.Transparent)
                                .clickable {
                                    onSelectQueueSong(item)
                                    showQueueSheet = false
                                }
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SongArtwork(item, cornerRadius = 8.dp, modifier = Modifier.size(42.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    item.title,
                                    color = if (active) EqGold else TextPrimary,
                                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(item.artist, style = MaterialTheme.typography.bodyMedium, color = TextSecondary, maxLines = 1)
                            }
                            if (idx > 0) {
                                IconButton(onClick = { onMoveQueueItem(idx, idx - 1) }) {
                                    Icon(Icons.Rounded.ArrowUpward, contentDescription = "Move up", tint = TextSecondary, modifier = Modifier.size(18.dp))
                                }
                            }
                            if (idx < playerState.queue.lastIndex) {
                                IconButton(onClick = { onMoveQueueItem(idx, idx + 1) }) {
                                    Icon(Icons.Rounded.ArrowDownward, contentDescription = "Move down", tint = TextSecondary, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpecRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Text(
            value,
            style = MaterialTheme.typography.labelMedium,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
