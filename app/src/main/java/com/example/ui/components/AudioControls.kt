package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.Song
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.EqGold
import com.example.ui.theme.LedInactive
import com.example.ui.theme.MetalDark
import com.example.ui.theme.MetalLight
import com.example.ui.theme.MetalMid
import com.example.ui.theme.MetalRim
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TrackGrooveDark
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

fun formatTimeMs(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val min = totalSec / 60L
    val sec = totalSec % 60L
    return "%02d:%02d".format(min, sec)
}

@Composable
fun SongArtwork(
    song: Song?,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 14.dp,
    contentDescription: String? = song?.title
) {
    val model: Any? = song?.albumArtUri ?: song?.fallbackArtRes
    val previewPainter = if (LocalInspectionMode.current && song?.fallbackArtRes != null) {
        painterResource(song.fallbackArtRes)
    } else null

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(CharcoalElevated),
        contentAlignment = Alignment.Center
    ) {
        if (model != null) {
            AsyncImage(
                model = model,
                contentDescription = contentDescription,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.MusicNote,
                contentDescription = contentDescription,
                tint = EqGold.copy(alpha = 0.7f),
                modifier = Modifier.fillMaxSize(0.45f)
            )
        }
    }
}

/**
 * Hardware-style recessed toggle switch with glowing gold center dot matching EQ & VOL screenshots.
 */
@Composable
fun StudioToggleSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: String,
    modifier: Modifier = Modifier
) {
    val trackColor by animateColorAsState(
        targetValue = if (checked) EqGold else Color(0xFF393C43),
        animationSpec = spring(),
        label = "trackColor"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 2.dp,
        animationSpec = spring(),
        label = "thumbOffset"
    )

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .semantics { contentDescription = "$label toggle ${if (checked) "on" else "off"}" }
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(50.dp)
                .height(26.dp)
                .clip(CircleShape)
                .background(TrackGrooveDark)
                .border(1.dp, Color(0xFF282B31), CircleShape)
                .padding(2.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .background(trackColor)
            )
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(listOf(MetalLight, MetalDark))
                    )
                    .border(1.dp, MetalRim, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(if (checked) EqGold else Color(0xFF6B707A))
                )
            }
        }
    }
}

/**
 * Interactive 10-band vertical EQ fader matching Screenshot 3 (glowing gold fill bar + metallic slit thumb).
 */
@Composable
fun GoldVerticalFader(
    valueDb: Float,
    enabled: Boolean,
    onValueChange: (Float) -> Unit,
    bandLabel: String,
    modifier: Modifier = Modifier
) {
    val normalized = ((valueDb + 12f) / 24f).coerceIn(0f, 1f)
    val dbInt = valueDb.roundToInt()
    val dbText = if (dbInt > 0) "+$dbInt" else "$dbInt"

    Column(
        modifier = modifier.fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = dbText,
            style = MaterialTheme.typography.labelSmall,
            color = if (enabled && dbInt != 0) TextPrimary else TextMuted,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .width(34.dp)
                .semantics { contentDescription = "$bandLabel Hz band $dbInt decibels" }
                .pointerInput(enabled) {
                    detectTapGestures { offset ->
                        val fraction = (1f - (offset.y / size.height.toFloat())).coerceIn(0f, 1f)
                        onValueChange(fraction * 24f - 12f)
                    }
                }
                .pointerInput(enabled) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        val fraction = (1f - (change.position.y / size.height.toFloat())).coerceIn(0f, 1f)
                        onValueChange(fraction * 24f - 12f)
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val trackW = 6.dp.toPx()
                val padV = 14.dp.toPx()
                val trackTop = padV
                val trackBottom = size.height - padV
                val trackHeight = (trackBottom - trackTop).coerceAtLeast(1f)
                val centerX = size.width / 2f

                // Recessed dark track groove
                drawRoundRect(
                    color = TrackGrooveDark,
                    topLeft = Offset(centerX - trackW / 2f, trackTop),
                    size = Size(trackW, trackHeight),
                    cornerRadius = CornerRadius(trackW / 2f)
                )

                val thumbY = trackBottom - normalized * trackHeight

                // Glowing Gold fill from bottom up to thumb
                val fillColor = if (enabled) EqGold else MetalLight
                drawRoundRect(
                    color = fillColor,
                    topLeft = Offset(centerX - trackW / 2f, thumbY),
                    size = Size(trackW, (trackBottom - thumbY).coerceAtLeast(0f)),
                    cornerRadius = CornerRadius(trackW / 2f)
                )

                // Soft gold aura behind active bar
                if (enabled && normalized > 0.05f) {
                    drawRoundRect(
                        color = EqGold.copy(alpha = 0.22f),
                        topLeft = Offset(centerX - trackW * 1.1f, thumbY),
                        size = Size(trackW * 2.2f, (trackBottom - thumbY).coerceAtLeast(0f)),
                        cornerRadius = CornerRadius(trackW)
                    )
                }

                // Metallic rectangular fader cap with center gold slit
                val capW = 24.dp.toPx()
                val capH = 16.dp.toPx()
                val capLeft = centerX - capW / 2f
                val capTop = thumbY - capH / 2f

                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(MetalRim, MetalMid, MetalDark),
                        startY = capTop,
                        endY = capTop + capH
                    ),
                    topLeft = Offset(capLeft, capTop),
                    size = Size(capW, capH),
                    cornerRadius = CornerRadius(4.dp.toPx())
                )
                drawRoundRect(
                    color = Color(0xFF0E0F12),
                    topLeft = Offset(capLeft, capTop),
                    size = Size(capW, capH),
                    cornerRadius = CornerRadius(4.dp.toPx()),
                    style = Stroke(width = 1.dp.toPx())
                )
                // Gold indicator slit across fader cap
                drawLine(
                    color = if (enabled) EqGold else MetalLight,
                    start = Offset(capLeft + 4.dp.toPx(), thumbY),
                    end = Offset(capLeft + capW - 4.dp.toPx(), thumbY),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = bandLabel,
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
            maxLines = 1
        )
    }
}

/**
 * Metallic horizontal slider matching VOL tab's VOLUME & AMPLIFIER sliders.
 */
@Composable
fun MetallicHorizontalSlider(
    value: Float,
    enabled: Boolean,
    onValueChange: (Float) -> Unit,
    contentDesc: String,
    modifier: Modifier = Modifier
) {
    val clamped = value.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .height(48.dp)
            .semantics { contentDescription = "$contentDesc ${(clamped * 100).roundToInt()} percent" }
            .pointerInput(enabled) {
                detectTapGestures { offset ->
                    val fraction = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                    onValueChange(fraction)
                }
            }
            .pointerInput(enabled) {
                detectDragGestures { change, _ ->
                    change.consume()
                    val fraction = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                    onValueChange(fraction)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val padH = 12.dp.toPx()
            val trackH = 6.dp.toPx()
            val trackW = (size.width - padH * 2f).coerceAtLeast(1f)
            val centerY = size.height / 2f
            val thumbX = padH + clamped * trackW

            drawRoundRect(
                color = TrackGrooveDark,
                topLeft = Offset(padH, centerY - trackH / 2f),
                size = Size(trackW, trackH),
                cornerRadius = CornerRadius(trackH / 2f)
            )
            drawRoundRect(
                color = if (enabled) EqGold else MetalLight,
                topLeft = Offset(padH, centerY - trackH / 2f),
                size = Size((thumbX - padH).coerceAtLeast(0f), trackH),
                cornerRadius = CornerRadius(trackH / 2f)
            )

            // Metallic upright rectangular thumb
            val thumbW = 18.dp.toPx()
            val thumbH = 26.dp.toPx()
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(MetalDark, MetalLight, MetalMid),
                    startX = thumbX - thumbW / 2f,
                    endX = thumbX + thumbW / 2f
                ),
                topLeft = Offset(thumbX - thumbW / 2f, centerY - thumbH / 2f),
                size = Size(thumbW, thumbH),
                cornerRadius = CornerRadius(4.dp.toPx())
            )
            drawRoundRect(
                color = Color(0xFF0A0B0D),
                topLeft = Offset(thumbX - thumbW / 2f, centerY - thumbH / 2f),
                size = Size(thumbW, thumbH),
                cornerRadius = CornerRadius(4.dp.toPx()),
                style = Stroke(width = 1.dp.toPx())
            )
            // Vertical glowing slit
            drawLine(
                color = if (enabled) EqGold else Color(0xFF5D626D),
                start = Offset(thumbX, centerY - thumbH * 0.28f),
                end = Offset(thumbX, centerY + thumbH * 0.28f),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

/**
 * Custom-painted interactive rotary knob with horseshoe LED indicator ring matching
 * Bass Boost, Virtualizer, Left Balance, and Right Balance dials in Reference Images 1 & 2.
 */
@Composable
fun RotaryKnob(
    value: Float,
    enabled: Boolean,
    label: String,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    sizeDp: Dp = 118.dp
) {
    val clamped = value.coerceIn(0f, 1f)
    var currentValue by remember(clamped) { mutableFloatStateOf(clamped) }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(sizeDp)
                .semantics { contentDescription = "$label knob ${(clamped * 100).roundToInt()} percent" }
                .pointerInput(enabled) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        val delta = (-dragAmount.y + dragAmount.x * 0.6f) / 220f
                        currentValue = (currentValue + delta).coerceIn(0f, 1f)
                        onValueChange(currentValue)
                    }
                }
                .pointerInput(enabled) {
                    detectTapGestures { offset ->
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val angle = Math.toDegrees(kotlin.math.atan2((offset.y - cy).toDouble(), (offset.x - cx).toDouble()))
                        val shifted = ((angle - 135.0) + 360.0) % 360.0
                        if (shifted <= 270.0) {
                            currentValue = (shifted / 270.0).toFloat().coerceIn(0f, 1f)
                            onValueChange(currentValue)
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val ledRadius = size.minDimension * 0.45f
                val dotCount = 17
                val startDeg = 135f
                val sweepDeg = 270f

                // Outer LED indicator dots arc
                for (i in 0 until dotCount) {
                    val frac = i.toFloat() / (dotCount - 1)
                    val angleRad = ((startDeg + frac * sweepDeg) * PI / 180.0)
                    val dx = center.x + (cos(angleRad) * ledRadius).toFloat()
                    val dy = center.y + (sin(angleRad) * ledRadius).toFloat()
                    val lit = enabled && frac <= clamped && clamped > 0.01f
                    if (lit) {
                        drawCircle(
                            color = EqGold.copy(alpha = 0.28f),
                            radius = 6.dp.toPx(),
                            center = Offset(dx, dy)
                        )
                    }
                    drawCircle(
                        color = if (lit) EqGold else LedInactive,
                        radius = 3.dp.toPx(),
                        center = Offset(dx, dy)
                    )
                }

                val knobRadius = size.minDimension * 0.34f
                // Deep bevel drop shadow ring
                drawCircle(
                    color = TrackGrooveDark,
                    radius = knobRadius + 4.dp.toPx(),
                    center = center
                )
                // Brushed metallic outer rim
                drawCircle(
                    brush = Brush.linearGradient(
                        colors = listOf(MetalRim, MetalDark, MetalLight),
                        start = Offset(center.x - knobRadius, center.y - knobRadius),
                        end = Offset(center.x + knobRadius, center.y + knobRadius)
                    ),
                    radius = knobRadius + 1.dp.toPx(),
                    center = center
                )
                // Inner rotating dial face
                val dialAngle = startDeg + clamped * sweepDeg - 90f
                rotate(degrees = dialAngle, pivot = center) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(MetalLight.copy(alpha = 0.85f), MetalMid, MetalDark),
                            center = Offset(center.x - knobRadius * 0.2f, center.y - knobRadius * 0.2f),
                            radius = knobRadius * 1.1f
                        ),
                        radius = knobRadius * 0.9f,
                        center = center
                    )
                    // Recessed sculpted ergonomic ridge
                    drawRoundRect(
                        color = Color(0xFF1F2126),
                        topLeft = Offset(center.x - knobRadius * 0.22f, center.y - knobRadius * 0.72f),
                        size = Size(knobRadius * 0.44f, knobRadius * 1.44f),
                        cornerRadius = CornerRadius(knobRadius * 0.22f)
                    )
                    drawRoundRect(
                        color = MetalRim.copy(alpha = 0.28f),
                        topLeft = Offset(center.x - knobRadius * 0.22f, center.y - knobRadius * 0.72f),
                        size = Size(knobRadius * 0.44f, knobRadius * 1.44f),
                        cornerRadius = CornerRadius(knobRadius * 0.22f),
                        style = Stroke(width = 1.dp.toPx())
                    )
                    // Indicator dimple dot near the top of the dial
                    val dotY = center.y + knobRadius * 0.52f
                    drawCircle(
                        color = if (enabled) EqGold else Color(0xFF5A5F69),
                        radius = 4.dp.toPx(),
                        center = Offset(center.x, dotY)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = if (enabled) TextPrimary else TextMuted
        )
        Text(
            text = "${(clamped * 100).roundToInt()}%",
            style = MaterialTheme.typography.labelSmall,
            color = if (enabled) EqGold else TextMuted
        )
    }
}
