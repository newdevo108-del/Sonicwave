package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.model.EqConstants
import com.example.data.model.SpeedPitchState
import com.example.ui.theme.CharcoalBorder
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.SpeedGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.abs

/**
 * Playback Speed & Pitch modal matching Reference Images 1 & 2 (dark modal #1E2023 with glowing
 * Neon Green #2ECC71 borders, Simple quick-select mode, and Advanced scope + Play speed + Pitch).
 */
@Composable
fun SpeedPitchDialog(
    songId: Long?,
    songFileName: String? = null,
    speedPitchState: SpeedPitchState,
    onDismiss: () -> Unit,
    onApplyGlobal: (Float, Float, Boolean) -> Unit,
    onApplyForSong: (Long, Float, Float) -> Unit
) {
    val initial = speedPitchState.effectiveFor(songId)
    var isAdvanced by remember { mutableStateOf(false) }
    var applyToAll by remember { mutableStateOf(!speedPitchState.hasOwnSetting(songId)) }
    var excludeOwnSettings by remember { mutableStateOf(speedPitchState.excludeFilesWithOwnSettings) }
    var speed by remember { mutableFloatStateOf(initial.first) }
    var pitch by remember { mutableFloatStateOf(initial.second) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(CharcoalSurface)
                .border(1.dp, CharcoalBorder, RoundedCornerShape(14.dp))
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (!isAdvanced) {
                    // SIMPLE MODE (Reference Image 4)
                    Text(
                        text = stringResource(R.string.label_play_speed),
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        modifier = Modifier.padding(bottom = 14.dp)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .border(1.dp, CharcoalBorder, RoundedCornerShape(6.dp))
                    ) {
                        EqConstants.QUICK_SPEEDS.forEach { preset ->
                            val selected = abs(speed - preset) < 0.02f
                            val label = if (preset % 1.0f == 0f) preset.toInt().toString() else {
                                preset.toString().trimEnd('0').trimEnd('.')
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .background(if (selected) Color(0xFF17271E) else Color.Transparent)
                                    .border(
                                        width = if (selected) 1.5.dp else 0.5.dp,
                                        color = if (selected) SpeedGreen else CharcoalBorder
                                    )
                                    .clickable { speed = preset }
                                    .testTag("speed_quick_$label"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) SpeedGreen else TextSecondary,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                } else {
                    // ADVANCED MODE (Reference Image 3)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                    ) {
                        ScopeButton(
                            text = stringResource(R.string.scope_all_files),
                            selected = applyToAll,
                            onClick = { applyToAll = true },
                            modifier = Modifier.weight(1f)
                        )
                        ScopeButton(
                            text = stringResource(R.string.scope_this_file),
                            selected = !applyToAll,
                            onClick = { applyToAll = false },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (applyToAll) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .border(1.dp, SpeedGreen, RoundedCornerShape(6.dp))
                                .clickable { excludeOwnSettings = !excludeOwnSettings }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (excludeOwnSettings) {
                                    stringResource(R.string.scope_exclude_note)
                                } else {
                                    stringResource(R.string.scope_override_note)
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = SpeedGreen,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = "Toggle scope option",
                                tint = SpeedGreen,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    } else if (!songFileName.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = songFileName,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline
                            ),
                            color = SpeedGreen,
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 2.dp, vertical = 2.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Play speed stepper + slider
                    AdvancedControlSection(
                        label = stringResource(R.string.label_play_speed),
                        value = speed,
                        range = 0.25f..3.00f,
                        step = 0.05f,
                        onValueChange = { speed = it }
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = CharcoalBorder)
                    Spacer(modifier = Modifier.height(14.dp))

                    // Pitch stepper + slider
                    AdvancedControlSection(
                        label = stringResource(R.string.label_pitch),
                        value = pitch,
                        range = 0.50f..2.00f,
                        step = 0.05f,
                        onValueChange = { pitch = it }
                    )

                    Spacer(modifier = Modifier.height(18.dp))
                }

                // Bottom Bar: Simple | Advanced | [Reset] | [Green Checkmark]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ModeTabButton(
                        text = stringResource(R.string.label_simple),
                        selected = !isAdvanced,
                        onClick = { isAdvanced = false },
                        modifier = Modifier.testTag("speed_tab_simple")
                    )
                    ModeTabButton(
                        text = stringResource(R.string.label_advanced),
                        selected = isAdvanced,
                        onClick = { isAdvanced = true },
                        modifier = Modifier.testTag("speed_tab_advanced")
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    if (isAdvanced) {
                        Box(
                            modifier = Modifier
                                .height(48.dp)
                                .width(54.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .border(1.dp, CharcoalBorder, RoundedCornerShape(6.dp))
                                .clickable {
                                    speed = 1.0f
                                    pitch = 1.0f
                                }
                                .testTag("speed_reset_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RestartAlt,
                                contentDescription = stringResource(R.string.cd_reset),
                                tint = TextPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .width(62.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF1A2A21))
                            .border(1.dp, SpeedGreen, RoundedCornerShape(6.dp))
                            .clickable {
                                if (!isAdvanced || applyToAll || songId == null) {
                                    onApplyGlobal(speed, pitch, excludeOwnSettings)
                                } else {
                                    onApplyForSong(songId, speed, pitch)
                                }
                                onDismiss()
                            }
                            .testTag("speed_confirm_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = stringResource(R.string.cd_confirm),
                            tint = SpeedGreen,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ScopeButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(48.dp)
            .background(if (selected) Color(0xFF17271E) else Color.Transparent)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) SpeedGreen else CharcoalBorder
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            color = if (selected) SpeedGreen else TextSecondary,
            maxLines = 1
        )
    }
}

@Composable
private fun ModeTabButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(if (selected) Color(0xFF17271E) else Color.Transparent)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) SpeedGreen else CharcoalBorder,
                shape = RoundedCornerShape(4.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) SpeedGreen else TextSecondary
        )
    }
}

@Composable
private fun AdvancedControlSection(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    step: Float,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = label, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(CharcoalElevated)
                    .border(1.dp, CharcoalBorder, RoundedCornerShape(6.dp))
                    .clickable { onValueChange((value - step).coerceIn(range)) },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Remove, contentDescription = "Decrease $label", tint = TextPrimary)
            }
            Column(
                modifier = Modifier.width(104.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "%.2f".format(value),
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(TextMuted)
                )
            }
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(CharcoalElevated)
                    .border(1.dp, CharcoalBorder, RoundedCornerShape(6.dp))
                    .clickable { onValueChange((value + step).coerceIn(range)) },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Increase $label", tint = TextPrimary)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = SpeedGreen,
                activeTrackColor = SpeedGreen,
                inactiveTrackColor = CharcoalBorder
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}
