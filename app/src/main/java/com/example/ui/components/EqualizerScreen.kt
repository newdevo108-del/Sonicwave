package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AudioEffectsState
import com.example.data.model.EqConstants
import com.example.data.model.EqPreset
import com.example.data.model.ReverbPreset
import com.example.ui.theme.CharcoalBg
import com.example.ui.theme.CharcoalBorder
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.EqGold
import com.example.ui.theme.MetalDark
import com.example.ui.theme.MetalLight
import com.example.ui.theme.MetalMid
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.roundToInt

/**
 * Equalizer & Volume Booster screen matching Reference Images 1 & 2 (dark charcoal #18191C
 * with glowing gold #F1C40F sliders, custom rotary knobs, 2x3 reverb buttons, and dual L/R balance).
 */
@Composable
fun EqualizerScreen(
    effectsState: AudioEffectsState,
    allPresets: List<EqPreset>,
    customPresets: List<EqPreset>,
    onBack: () -> Unit,
    onEqEnabledChange: (Boolean) -> Unit,
    onSelectPreset: (EqPreset) -> Unit,
    onBandLevelChange: (Int, Float) -> Unit,
    onSaveCustomPreset: (String) -> Unit,
    onDeleteCustomPreset: (String) -> Unit,
    onBassBoostEnabledChange: (Boolean) -> Unit,
    onBassBoostStrengthChange: (Float) -> Unit,
    onVirtualizerEnabledChange: (Boolean) -> Unit,
    onVirtualizerStrengthChange: (Float) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onAmplifierEnabledChange: (Boolean) -> Unit,
    onAmplifierStrengthChange: (Float) -> Unit,
    onReverbPresetClick: (ReverbPreset) -> Unit,
    onBalanceEnabledChange: (Boolean) -> Unit,
    onLeftBalanceChange: (Float) -> Unit,
    onRightBalanceChange: (Float) -> Unit,
    onAntiClipLimiterChange: (Boolean) -> Unit,
    outputDetails: com.example.audio.OutputDeviceDetails,
    onAutoRouteOptChange: (Boolean) -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = EQ, 1 = VOL
    var showSaveDialog by remember { mutableStateOf(false) }
    var showManagePresetsDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CharcoalBg)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Top Header with EQ / VOL Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("eq_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = TextPrimary
                )
            }
            EqTopTab(
                label = stringResource(R.string.tab_eq),
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                modifier = Modifier
                    .weight(1f)
                    .testTag("eq_tab_eq")
            )
            EqTopTab(
                label = stringResource(R.string.tab_vol),
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                modifier = Modifier
                    .weight(1f)
                    .testTag("eq_tab_vol")
            )
            IconButton(onClick = { selectedTab = if (selectedTab == 0) 1 else 0 }) {
                Icon(
                    imageVector = Icons.Rounded.Equalizer,
                    contentDescription = null,
                    tint = TextPrimary
                )
            }
        }

        if (selectedTab == 0) {
            EqTabContent(
                effectsState = effectsState,
                allPresets = allPresets,
                onEqEnabledChange = onEqEnabledChange,
                onSelectPreset = onSelectPreset,
                onBandLevelChange = onBandLevelChange,
                onSavePresetClick = { showSaveDialog = true },
                onManagePresetsClick = { showManagePresetsDialog = true },
                onBassBoostEnabledChange = onBassBoostEnabledChange,
                onBassBoostStrengthChange = onBassBoostStrengthChange,
                onVirtualizerEnabledChange = onVirtualizerEnabledChange,
                onVirtualizerStrengthChange = onVirtualizerStrengthChange
            )
        } else {
            VolTabContent(
                effectsState = effectsState,
                onVolumeChange = onVolumeChange,
                onAmplifierEnabledChange = onAmplifierEnabledChange,
                onAmplifierStrengthChange = onAmplifierStrengthChange,
                onReverbPresetClick = onReverbPresetClick,
                onBalanceEnabledChange = onBalanceEnabledChange,
                onLeftBalanceChange = onLeftBalanceChange,
                onRightBalanceChange = onRightBalanceChange,
                onAntiClipLimiterChange = onAntiClipLimiterChange,
                outputDetails = outputDetails,
                onAutoRouteOptChange = onAutoRouteOptChange
            )
        }
    }

    if (showSaveDialog) {
        var presetName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            containerColor = CharcoalSurface,
            title = { Text("Save Custom EQ Preset", color = TextPrimary) },
            text = {
                OutlinedTextField(
                    value = presetName,
                    onValueChange = { presetName = it },
                    placeholder = { Text("e.g., Bass Studio", color = TextMuted) },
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
            },
            confirmButton = {
                Button(
                    enabled = presetName.isNotBlank(),
                    onClick = {
                        onSaveCustomPreset(presetName)
                        showSaveDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EqGold, contentColor = CharcoalBg)
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    if (showManagePresetsDialog) {
        AlertDialog(
            onDismissRequest = { showManagePresetsDialog = false },
            containerColor = CharcoalSurface,
            title = { Text("Custom Presets", color = TextPrimary) },
            text = {
                if (customPresets.isEmpty()) {
                    Text("No custom presets saved yet. Adjust sliders and tap the save icon.", color = TextSecondary)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        customPresets.forEach { preset ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(preset.name, color = TextPrimary)
                                TextButton(onClick = { onDeleteCustomPreset(preset.name) }) {
                                    Text("Delete", color = EqGold)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showManagePresetsDialog = false }) {
                    Text("Done", color = TextPrimary)
                }
            }
        )
    }
}

@Composable
private fun EqTopTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .height(54.dp)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = if (selected) EqGold else TextPrimary,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .height(2.5.dp)
                .background(if (selected) EqGold else Color.Transparent)
        )
    }
}

@Composable
private fun EqTabContent(
    effectsState: AudioEffectsState,
    allPresets: List<EqPreset>,
    onEqEnabledChange: (Boolean) -> Unit,
    onSelectPreset: (EqPreset) -> Unit,
    onBandLevelChange: (Int, Float) -> Unit,
    onSavePresetClick: () -> Unit,
    onManagePresetsClick: () -> Unit,
    onBassBoostEnabledChange: (Boolean) -> Unit,
    onBassBoostStrengthChange: (Float) -> Unit,
    onVirtualizerEnabledChange: (Boolean) -> Unit,
    onVirtualizerStrengthChange: (Float) -> Unit
) {
    var presetMenuExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 14.dp)
    ) {
        // Master EQ Toggle + Preset Dropdown Box
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "EQ",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.width(10.dp))
            StudioToggleSwitch(
                checked = effectsState.eqEnabled,
                onCheckedChange = onEqEnabledChange,
                label = "Master EQ",
                modifier = Modifier.testTag("eq_master_toggle")
            )
            Spacer(modifier = Modifier.width(14.dp))

            // Preset selector container: [Normal v | edit | save]
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(CharcoalSurface)
                    .border(1.dp, CharcoalBorder, RoundedCornerShape(8.dp)),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clickable { presetMenuExpanded = true }
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = effectsState.selectedPresetName,
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Select preset",
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    DropdownMenu(
                        expanded = presetMenuExpanded,
                        onDismissRequest = { presetMenuExpanded = false },
                        modifier = Modifier.background(CharcoalSurface)
                    ) {
                        allPresets.forEach { preset ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        preset.name + if (preset.isCustom) " ★" else "",
                                        color = if (preset.name == effectsState.selectedPresetName) EqGold else TextPrimary
                                    )
                                },
                                onClick = {
                                    onSelectPreset(preset)
                                    presetMenuExpanded = false
                                }
                            )
                        }
                    }
                }
                VerticalDivider(modifier = Modifier.height(24.dp), color = CharcoalBorder)
                IconButton(
                    onClick = onManagePresetsClick,
                    modifier = Modifier.testTag("eq_manage_presets_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = stringResource(R.string.cd_edit_preset),
                        tint = TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = onSavePresetClick,
                    modifier = Modifier.testTag("eq_save_preset_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Save,
                        contentDescription = stringResource(R.string.cd_save_preset),
                        tint = TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 10-Band Vertical Gold Faders
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            EqConstants.BAND_LABELS.forEachIndexed { idx, label ->
                val value = effectsState.bandLevelsDb.getOrElse(idx) { 0f }
                GoldVerticalFader(
                    valueDb = value,
                    enabled = effectsState.eqEnabled,
                    onValueChange = { newVal -> onBandLevelChange(idx, newVal) },
                    bandLabel = label,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Bottom Dual Rotary Knobs: Bass Boost & Virtualizer
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 18.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                StudioToggleSwitch(
                    checked = effectsState.bassBoostEnabled,
                    onCheckedChange = onBassBoostEnabledChange,
                    label = stringResource(R.string.label_bass_boost),
                    modifier = Modifier.testTag("bass_boost_toggle")
                )
                Spacer(modifier = Modifier.height(6.dp))
                RotaryKnob(
                    value = effectsState.bassBoostStrength,
                    enabled = effectsState.bassBoostEnabled,
                    label = stringResource(R.string.label_bass_boost),
                    onValueChange = onBassBoostStrengthChange
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                StudioToggleSwitch(
                    checked = effectsState.virtualizerEnabled,
                    onCheckedChange = onVirtualizerEnabledChange,
                    label = stringResource(R.string.label_virtualizer),
                    modifier = Modifier.testTag("virtualizer_toggle")
                )
                Spacer(modifier = Modifier.height(6.dp))
                RotaryKnob(
                    value = effectsState.virtualizerStrength,
                    enabled = effectsState.virtualizerEnabled,
                    label = stringResource(R.string.label_virtualizer),
                    onValueChange = onVirtualizerStrengthChange
                )
            }
        }
    }
}

@Composable
private fun VolTabContent(
    effectsState: AudioEffectsState,
    onVolumeChange: (Float) -> Unit,
    onAmplifierEnabledChange: (Boolean) -> Unit,
    onAmplifierStrengthChange: (Float) -> Unit,
    onReverbPresetClick: (ReverbPreset) -> Unit,
    onBalanceEnabledChange: (Boolean) -> Unit,
    onLeftBalanceChange: (Float) -> Unit,
    onRightBalanceChange: (Float) -> Unit,
    onAntiClipLimiterChange: (Boolean) -> Unit,
    outputDetails: com.example.audio.OutputDeviceDetails,
    onAutoRouteOptChange: (Boolean) -> Unit
) {
    val reverbRows = listOf(
        listOf(ReverbPreset.SMALL_ROOM, ReverbPreset.MIDDLE_ROOM, ReverbPreset.LARGE_ROOM),
        listOf(ReverbPreset.MEDIUM_HALL, ReverbPreset.LARGE_HALL, ReverbPreset.PLATE)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Hi-Fi Anti-Clip Limiter Card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(CharcoalSurface)
                .border(
                    width = 1.dp,
                    color = if (effectsState.antiClipLimiterEnabled) EqGold.copy(alpha = 0.5f) else CharcoalBorder,
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "HI-FI ANTI-CLIP LIMITER",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (effectsState.antiClipLimiterEnabled) EqGold else TextPrimary
                )
                Text(
                    text = "32-bit float headroom • Zero distortion",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
            StudioToggleSwitch(
                checked = effectsState.antiClipLimiterEnabled,
                onCheckedChange = onAntiClipLimiterChange,
                label = "Anti-Clip Limiter",
                modifier = Modifier.testTag("anti_clip_limiter_toggle")
            )
        }

        // Bluetooth & Headphone Auto Route Tuning Card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(CharcoalSurface)
                .border(
                    width = 1.dp,
                    color = if (effectsState.autoRouteOptimizationEnabled) com.example.ui.theme.SpeedGreen.copy(alpha = 0.45f) else CharcoalBorder,
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${outputDetails.route.displayName.uppercase()} TUNING",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (effectsState.autoRouteOptimizationEnabled) com.example.ui.theme.SpeedGreen else TextPrimary
                )
                Text(
                    text = "${outputDetails.route.tuningNote} (${outputDetails.route.limiterThresholdDb} dBFS)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
            StudioToggleSwitch(
                checked = effectsState.autoRouteOptimizationEnabled,
                onCheckedChange = onAutoRouteOptChange,
                label = "Auto Bluetooth and Headphone tuning",
                modifier = Modifier.testTag("auto_route_opt_toggle")
            )
        }
        // VOLUME section
        Column {
            Text(
                text = stringResource(R.string.label_volume),
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            val effectiveVol = if (effectsState.isMuted) 0f else effectsState.appVolume
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MetallicHorizontalSlider(
                    value = effectiveVol,
                    enabled = true,
                    onValueChange = onVolumeChange,
                    contentDesc = "Volume",
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "${(effectiveVol * 100).roundToInt()}%",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    textAlign = TextAlign.End,
                    modifier = Modifier.width(48.dp)
                )
            }
        }

        // AMPLIFIER (Loudness Enhancer) section
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.label_amplifier),
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
                StudioToggleSwitch(
                    checked = effectsState.amplifierEnabled,
                    onCheckedChange = onAmplifierEnabledChange,
                    label = "Amplifier",
                    modifier = Modifier.testTag("amp_toggle")
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MetallicHorizontalSlider(
                    value = effectsState.amplifierStrength,
                    enabled = effectsState.amplifierEnabled,
                    onValueChange = onAmplifierStrengthChange,
                    contentDesc = "Amplifier boost",
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "${(effectsState.amplifierStrength * 100).roundToInt()}%",
                    style = MaterialTheme.typography.titleSmall,
                    color = if (effectsState.amplifierEnabled) TextPrimary else TextMuted,
                    textAlign = TextAlign.End,
                    modifier = Modifier.width(48.dp)
                )
            }
        }

        // REVERB 2x3 metallic button grid
        Column {
            Text(
                text = stringResource(R.string.label_reverb),
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(14.dp))
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                reverbRows.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        row.forEach { preset ->
                            val selected = effectsState.reverbPreset == preset
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            if (selected) listOf(Color(0xFF3E351A), Color(0xFF211C0D))
                                            else listOf(MetalLight.copy(alpha = 0.4f), MetalMid, MetalDark)
                                        )
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (selected) EqGold else Color(0xFF3D4149),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable { onReverbPresetClick(preset) }
                                    .testTag("reverb_${preset.name.lowercase()}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = preset.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) EqGold else TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // SOUND BALANCE dual rotary knobs
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.label_sound_balance),
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
                StudioToggleSwitch(
                    checked = effectsState.balanceEnabled,
                    onCheckedChange = onBalanceEnabledChange,
                    label = "Sound Balance",
                    modifier = Modifier.testTag("balance_toggle")
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                RotaryKnob(
                    value = effectsState.leftBalance,
                    enabled = effectsState.balanceEnabled,
                    label = stringResource(R.string.label_left),
                    onValueChange = onLeftBalanceChange
                )
                RotaryKnob(
                    value = effectsState.rightBalance,
                    enabled = effectsState.balanceEnabled,
                    label = stringResource(R.string.label_right),
                    onValueChange = onRightBalanceChange
                )
            }
        }
    }
}
