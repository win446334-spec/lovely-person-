package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepPlum
import com.example.ui.theme.MutedPlumInk
import com.example.ui.theme.PastelPink
import com.example.ui.theme.PearlWhite
import com.example.ui.theme.RichGold
import com.example.ui.theme.RosePink
import com.example.ui.theme.RoyalAmethyst
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun MusicControlBar(
    isPlaying: Boolean,
    isMuted: Boolean,
    volume: Float,
    onTogglePlayPause: () -> Unit,
    onToggleMute: () -> Unit,
    onVolumeChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var volumeExpanded by remember { mutableStateOf(false) }

    val barPhase = if (isPlaying && !isMuted) {
        val transition = rememberInfiniteTransition(label = "music_bars")
        val animated by transition.animateFloat(
            initialValue = 0f,
            targetValue = 6.283f,
            animationSpec = infiniteRepeatable(
                animation = tween(1100, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "eq_phase"
        )
        animated
    } else {
        0f
    }

    Surface(
        modifier = modifier
            .widthIn(max = 520.dp)
            .fillMaxWidth()
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(listOf(PastelPink, ChampagneGold, PastelPink)),
                shape = RoundedCornerShape(24.dp)
            ),
        shape = RoundedCornerShape(24.dp),
        color = PearlWhite.copy(alpha = 0.94f),
        shadowElevation = 10.dp
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Explicit Music ON / OFF pill button
                Button(
                    onClick = onTogglePlayPause,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        contentColor = if (isPlaying) PearlWhite else DeepPlum
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .background(
                            brush = if (isPlaying) {
                                Brush.horizontalGradient(listOf(RosePink, RoyalAmethyst))
                            } else {
                                Brush.horizontalGradient(listOf(PastelPink.copy(alpha = 0.45f), ChampagneGold.copy(alpha = 0.45f)))
                            },
                            shape = RoundedCornerShape(24.dp)
                        )
                        .border(
                            width = 1.dp,
                            color = if (isPlaying) ChampagneGold else RosePink.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(24.dp)
                        )
                        .testTag("music_play_pause_button")
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Filled.MusicNote else Icons.Filled.MusicOff,
                        contentDescription = if (isPlaying) "Turn music off" else "Turn music on",
                        tint = if (isPlaying) PearlWhite else DeepPlum,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (isPlaying) "Music ON" else "Music OFF",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = if (isPlaying) PearlWhite else DeepPlum,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                }

                // Equalizer & Song Label
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Soft Piano Birthday",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = DeepPlum,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        repeat(5) { idx ->
                            val heightFrac = if (isPlaying && !isMuted) {
                                0.35f + 0.65f * ((sin(barPhase + idx * 0.9f) + 1f) / 2f)
                            } else {
                                0.25f
                            }
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .height((12 * heightFrac + 3).dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(if (isMuted || !isPlaying) MutedPlumInk.copy(alpha = 0.4f) else RosePink)
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = when {
                                !isPlaying -> "Tap Music ON"
                                isMuted -> "Muted"
                                else -> "${(volume * 100).roundToInt()}%"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MutedPlumInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Mute / Unmute button
                IconButton(
                    onClick = onToggleMute,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("music_mute_button")
                ) {
                    Icon(
                        imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = if (isMuted) "Unmute music" else "Mute music",
                        tint = if (isMuted) RosePink else DeepPlum
                    )
                }

                // Expand Volume Slider toggle
                IconButton(
                    onClick = { volumeExpanded = !volumeExpanded },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("music_volume_expand_button")
                ) {
                    Icon(
                        imageVector = if (volumeExpanded) Icons.Filled.ExpandMore else Icons.Filled.ExpandLess,
                        contentDescription = if (volumeExpanded) "Hide volume slider" else "Adjust volume",
                        tint = RoyalAmethyst
                    )
                }
            }

            AnimatedVisibility(visible = volumeExpanded) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, start = 4.dp, end = 4.dp)
                ) {
                    Text(
                        text = "Volume",
                        style = MaterialTheme.typography.labelMedium,
                        color = DeepPlum
                    )
                    Slider(
                        value = if (isMuted) 0f else volume,
                        onValueChange = onVolumeChange,
                        valueRange = 0f..1f,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("music_volume_slider")
                            .semantics { contentDescription = "Birthday music volume" },
                        colors = SliderDefaults.colors(
                            thumbColor = RichGold,
                            activeTrackColor = RosePink,
                            inactiveTrackColor = PastelPink.copy(alpha = 0.4f)
                        )
                    )
                    Text(
                        text = "${((if (isMuted) 0f else volume) * 100).roundToInt()}%",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = RoyalAmethyst
                    )
                }
            }
        }
    }
}
