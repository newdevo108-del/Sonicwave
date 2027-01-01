package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.AddBox
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.Album
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.MicNone
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.MusicOff
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Playlist
import com.example.data.model.Song
import com.example.ui.theme.CharcoalBg
import com.example.ui.theme.CharcoalBorder
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.DangerRed
import com.example.ui.theme.EqGold
import com.example.ui.theme.SlateSheetBg
import com.example.ui.theme.SlateSheetBorder
import com.example.ui.theme.SpeedGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Dark slate-blue Song Options Bottom Sheet strictly matching Reference Image 5:
 * - Header: Song Title, Share icon, Edit Tags icon
 * - 2x4 Grid: Add to, Artist, Album, Artwork, Timer, Ringtone, Hide, Delete
 * - Bottom Volume slider (0%..100%) with mute toggle and gold track
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SongOptionsBottomSheet(
    song: Song,
    appVolume: Float,
    isMuted: Boolean,
    sleepTimerRemainingSec: Int?,
    currentSpeed: Float,
    instrumentalEnabled: Boolean,
    vocalsEnabled: Boolean,
    backgroundPlaybackEnabled: Boolean,
    playlists: List<Playlist>,
    onDismiss: () -> Unit,
    onShare: () -> Unit,
    onEditTags: (String, String, String) -> Unit,
    onAddToPlaylist: (Long) -> Unit,
    onCreatePlaylistAndAdd: (String) -> Unit,
    onViewArtist: () -> Unit,
    onViewAlbum: () -> Unit,
    onPickArtwork: () -> Unit,
    onSetSleepTimer: (Int) -> Unit,
    onSetRingtone: () -> Unit,
    onOpenSpeedPitch: () -> Unit,
    onInstrumentalChange: (Boolean) -> Unit,
    onVocalsChange: (Boolean) -> Unit,
    onBackgroundPlaybackChange: (Boolean) -> Unit,
    onHide: () -> Unit,
    onDelete: () -> Unit,
    onVolumeChange: (Float) -> Unit,
    onToggleMute: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showEditTagsDialog by remember { mutableStateOf(false) }
    var showAddToDialog by remember { mutableStateOf(false) }
    var showTimerDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SlateSheetBg,
        dragHandle = null,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(top = 18.dp, bottom = 14.dp)
        ) {
            // Header row: Song Title, Share, Edit Tags
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = {
                        onShare()
                        onDismiss()
                    },
                    modifier = Modifier.testTag("sheet_share_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = stringResource(R.string.cd_share),
                        tint = TextPrimary
                    )
                }
                IconButton(
                    onClick = { showEditTagsDialog = true },
                    modifier = Modifier.testTag("sheet_edit_tags_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = stringResource(R.string.cd_edit_tags),
                        tint = TextPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Row 1: Add to, Artist, Album, Artwork
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                SheetActionTile(Icons.Outlined.AddBox, stringResource(R.string.opt_add_to), Modifier.weight(1f)) {
                    showAddToDialog = true
                }
                SheetActionTile(Icons.Outlined.Person, stringResource(R.string.opt_artist), Modifier.weight(1f)) {
                    onViewArtist()
                    onDismiss()
                }
                SheetActionTile(Icons.Outlined.Album, stringResource(R.string.opt_album), Modifier.weight(1f)) {
                    onViewAlbum()
                    onDismiss()
                }
                SheetActionTile(Icons.Outlined.Image, stringResource(R.string.opt_artwork), Modifier.weight(1f)) {
                    onPickArtwork()
                    onDismiss()
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Row 2: Timer, Ringtone, Hide, Delete
            val timerLabel = sleepTimerRemainingSec?.let { "${it / 60}m ${it % 60}s" } ?: stringResource(R.string.opt_timer)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                SheetActionTile(Icons.Outlined.Alarm, timerLabel, Modifier.weight(1f), highlight = sleepTimerRemainingSec != null) {
                    showTimerDialog = true
                }
                SheetActionTile(Icons.Outlined.Notifications, stringResource(R.string.opt_ringtone), Modifier.weight(1f)) {
                    onSetRingtone()
                    onDismiss()
                }
                SheetActionTile(Icons.Outlined.MusicOff, stringResource(R.string.opt_hide), Modifier.weight(1f)) {
                    onHide()
                    onDismiss()
                }
                SheetActionTile(Icons.Outlined.Delete, stringResource(R.string.opt_delete), Modifier.weight(1f)) {
                    showDeleteConfirm = true
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Song Speed action bar inside three-dots menu
            val isSpeedCustom = abs(currentSpeed - 1.0f) > 0.01f
            val speedText = if (currentSpeed % 1.0f == 0f) {
                "${currentSpeed.toInt()}x"
            } else {
                "${"%.2f".format(currentSpeed).trimEnd('0').trimEnd('.')}x"
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SlateSheetBorder.copy(alpha = 0.45f))
                    .border(
                        width = 1.dp,
                        color = if (isSpeedCustom) SpeedGreen.copy(alpha = 0.7f) else SlateSheetBorder,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable {
                        onDismiss()
                        onOpenSpeedPitch()
                    }
                    .padding(horizontal = 14.dp, vertical = 12.dp)
                    .testTag("sheet_speed_button"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Speed,
                    contentDescription = stringResource(R.string.cd_speed_pitch),
                    tint = if (isSpeedCustom) SpeedGreen else TextPrimary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Speed",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = speedText,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isSpeedCustom) SpeedGreen else EqGold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (isSpeedCustom) SpeedGreen.copy(alpha = 0.16f) else EqGold.copy(alpha = 0.14f)
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Instrumental ON/OFF toggle — turning OFF removes instrumental sound (Vocals only)
            val hasStudioStems = song.vocalsFilePath != null && song.instrumentalFilePath != null
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (!instrumentalEnabled) SpeedGreen.copy(alpha = 0.14f)
                        else SlateSheetBorder.copy(alpha = 0.45f)
                    )
                    .border(
                        width = 1.dp,
                        color = if (!instrumentalEnabled) SpeedGreen.copy(alpha = 0.8f) else SlateSheetBorder,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable { onInstrumentalChange(!instrumentalEnabled) }
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .testTag("sheet_instrumental_row"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (instrumentalEnabled) Icons.Outlined.MusicNote else Icons.Outlined.MusicOff,
                    contentDescription = "Instrumental",
                    tint = if (instrumentalEnabled) EqGold else SpeedGreen,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Instrumental",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (hasStudioStems) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "HD Stem",
                                style = MaterialTheme.typography.labelSmall,
                                color = SpeedGreen,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(SpeedGreen.copy(alpha = 0.16f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = if (instrumentalEnabled) "Instrumental playing" else "Instrumental removed • Vocals only",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (instrumentalEnabled) TextSecondary else SpeedGreen,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                StudioToggleSwitch(
                    checked = instrumentalEnabled,
                    onCheckedChange = onInstrumentalChange,
                    label = "Instrumental",
                    modifier = Modifier.testTag("sheet_instrumental_toggle")
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Vocals ON/OFF toggle — turning OFF removes vocals sound (Instrumental only)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (!vocalsEnabled) SpeedGreen.copy(alpha = 0.14f)
                        else SlateSheetBorder.copy(alpha = 0.45f)
                    )
                    .border(
                        width = 1.dp,
                        color = if (!vocalsEnabled) SpeedGreen.copy(alpha = 0.8f) else SlateSheetBorder,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable { onVocalsChange(!vocalsEnabled) }
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .testTag("sheet_vocals_row"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (vocalsEnabled) Icons.Rounded.Mic else Icons.Outlined.MicNone,
                    contentDescription = "Vocals",
                    tint = if (vocalsEnabled) EqGold else SpeedGreen,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Vocals",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (hasStudioStems) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "HD Stem",
                                style = MaterialTheme.typography.labelSmall,
                                color = SpeedGreen,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(SpeedGreen.copy(alpha = 0.16f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = if (vocalsEnabled) "Vocals playing" else "Vocals removed • Instrumental only",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (vocalsEnabled) TextSecondary else SpeedGreen,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                StudioToggleSwitch(
                    checked = vocalsEnabled,
                    onCheckedChange = onVocalsChange,
                    label = "Vocals",
                    modifier = Modifier.testTag("sheet_vocals_toggle")
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Play in Background toggle (when minimizing/closing the app)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SlateSheetBorder.copy(alpha = 0.35f))
                    .border(
                        width = 1.dp,
                        color = if (backgroundPlaybackEnabled) EqGold.copy(alpha = 0.45f) else SlateSheetBorder,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable { onBackgroundPlaybackChange(!backgroundPlaybackEnabled) }
                    .padding(horizontal = 14.dp, vertical = 9.dp)
                    .testTag("sheet_background_music_row"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (backgroundPlaybackEnabled) Icons.Outlined.MusicNote else Icons.Outlined.MusicOff,
                    contentDescription = "Play in Background",
                    tint = if (backgroundPlaybackEnabled) EqGold else TextMuted,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Play in Background",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (backgroundPlaybackEnabled) "Continues when minimized" else "Stops when app closes",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (backgroundPlaybackEnabled) TextSecondary else DangerRed.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                StudioToggleSwitch(
                    checked = backgroundPlaybackEnabled,
                    onCheckedChange = onBackgroundPlaybackChange,
                    label = "Play in Background",
                    modifier = Modifier.testTag("sheet_background_music_toggle")
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = SlateSheetBorder)
            Spacer(modifier = Modifier.height(6.dp))

            // Bottom Volume Slider (0%..100%) — sleek slim gold track + round thumb
            val displayVol = if (isMuted) 0f else appVolume
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onToggleMute) {
                    Icon(
                        imageVector = if (isMuted || appVolume <= 0.01f) {
                            Icons.AutoMirrored.Rounded.VolumeOff
                        } else {
                            Icons.AutoMirrored.Rounded.VolumeUp
                        },
                        contentDescription = stringResource(R.string.cd_mute),
                        tint = TextPrimary
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .pointerInput(Unit) {
                            detectTapGestures { offset ->
                                onVolumeChange((offset.x / size.width.toFloat()).coerceIn(0f, 1f))
                            }
                        }
                        .pointerInput(Unit) {
                            detectDragGestures { change, _ ->
                                change.consume()
                                onVolumeChange((change.position.x / size.width.toFloat()).coerceIn(0f, 1f))
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxWidth().height(20.dp)) {
                        val trackH = 4.dp.toPx()
                        val thumbR = 7.dp.toPx()
                        val trackStart = thumbR
                        val trackW = (size.width - thumbR * 2f).coerceAtLeast(1f)
                        val cy = size.height / 2f
                        val cx = trackStart + displayVol.coerceIn(0f, 1f) * trackW

                        drawRoundRect(
                            color = SlateSheetBorder,
                            topLeft = Offset(trackStart, cy - trackH / 2f),
                            size = Size(trackW, trackH),
                            cornerRadius = CornerRadius(trackH / 2f)
                        )
                        drawRoundRect(
                            color = EqGold,
                            topLeft = Offset(trackStart, cy - trackH / 2f),
                            size = Size((cx - trackStart).coerceAtLeast(0f), trackH),
                            cornerRadius = CornerRadius(trackH / 2f)
                        )
                        drawCircle(
                            color = EqGold,
                            radius = thumbR,
                            center = Offset(cx, cy)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${(displayVol * 100).roundToInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextPrimary,
                    modifier = Modifier.width(42.dp)
                )
            }
        }
    }

    if (showEditTagsDialog) {
        var title by remember { mutableStateOf(song.title) }
        var artist by remember { mutableStateOf(song.artist) }
        var album by remember { mutableStateOf(song.album) }
        AlertDialog(
            onDismissRequest = { showEditTagsDialog = false },
            containerColor = CharcoalSurface,
            title = { Text("Edit Audio Tags", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    TagInput("Title", title) { title = it }
                    TagInput("Artist", artist) { artist = it }
                    TagInput("Album", album) { album = it }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onEditTags(title, artist, album)
                        showEditTagsDialog = false
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EqGold, contentColor = CharcoalBg)
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showEditTagsDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    if (showAddToDialog) {
        var newName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddToDialog = false },
            containerColor = CharcoalSurface,
            title = { Text("Add to Playlist", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    playlists.forEach { pl ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(SlateSheetBg.copy(alpha = 0.4f))
                                .clickable {
                                    onAddToPlaylist(pl.id)
                                    showAddToDialog = false
                                    onDismiss()
                                }
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(pl.name, color = TextPrimary)
                            Text("${pl.songIds.size}", color = TextMuted)
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    TagInput("Create new playlist", newName) { newName = it }
                }
            },
            confirmButton = {
                Button(
                    enabled = newName.isNotBlank(),
                    onClick = {
                        onCreatePlaylistAndAdd(newName)
                        showAddToDialog = false
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EqGold, contentColor = CharcoalBg)
                ) { Text("Create & Add") }
            },
            dismissButton = {
                TextButton(onClick = { showAddToDialog = false }) {
                    Text("Close", color = TextSecondary)
                }
            }
        )
    }

    if (showTimerDialog) {
        val options = listOf(0 to "Off", 5 to "5 min", 15 to "15 min", 30 to "30 min", 45 to "45 min", 60 to "60 min")
        AlertDialog(
            onDismissRequest = { showTimerDialog = false },
            containerColor = CharcoalSurface,
            title = { Text("Sleep Timer", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    options.forEach { (mins, label) ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(SlateSheetBg.copy(alpha = 0.35f))
                                .clickable {
                                    onSetSleepTimer(mins)
                                    showTimerDialog = false
                                    onDismiss()
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            Text(label, color = if (mins == 0) TextSecondary else TextPrimary)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showTimerDialog = false }) {
                    Text("Close", color = TextSecondary)
                }
            }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = CharcoalSurface,
            title = { Text("Delete Track?", color = TextPrimary) },
            text = {
                Text(
                    "Remove \"${song.title}\" from your device library?",
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDelete()
                        showDeleteConfirm = false
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed, contentColor = TextPrimary)
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun SheetActionTile(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (highlight) EqGold else TextPrimary,
            modifier = Modifier.size(26.dp)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = if (highlight) EqGold else TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun TagInput(label: String, value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = TextSecondary) },
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = EqGold,
            unfocusedBorderColor = CharcoalBorder,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            cursorColor = EqGold
        ),
        modifier = Modifier.fillMaxWidth()
    )
}
