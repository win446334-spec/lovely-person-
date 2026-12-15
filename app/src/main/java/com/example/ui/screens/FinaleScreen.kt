package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.state.BirthdayUiState
import com.example.ui.components.FireworksCanvas
import com.example.ui.components.GlowingGoldenNameText
import com.example.ui.components.GlowingLightsArch
import com.example.ui.components.GoldenBirthdayPortraitFrame
import com.example.ui.components.InteractiveBalloonsLayer
import com.example.ui.components.TwinklingStarsOverlay
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepPlum
import com.example.ui.theme.LavenderPurple
import com.example.ui.theme.PacificoFamily
import com.example.ui.theme.PastelPink
import com.example.ui.theme.PearlWhite
import com.example.ui.theme.RichGold
import com.example.ui.theme.RosePink
import com.example.ui.theme.TwilightViolet
import com.example.ui.theme.VelvetNight

@Composable
fun FinaleScreen(
    state: BirthdayUiState,
    onLaunchFireworks: () -> Unit,
    onBalloonPopped: (Int) -> Unit,
    onBackToCake: () -> Unit,
    onReplayAll: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val glowTransition = rememberInfiniteTransition(label = "finale_glow")
    val titleScale by glowTransition.animateFloat(
        initialValue = 0.97f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "finale_title_scale"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(VelvetNight, TwilightViolet, DeepPlum)
                )
            )
    ) {
        TwinklingStarsOverlay(darkBackdrop = true)

        FireworksCanvas(burstTrigger = state.fireworkTrigger)

        InteractiveBalloonsLayer(
            onBalloonPopped = onBalloonPopped,
            balloonCount = 6,
            interactive = false
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            GlowingLightsArch()

            Spacer(modifier = Modifier.height(10.dp))

            Column(
                modifier = Modifier
                    .widthIn(max = 580.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                GoldenBirthdayPortraitFrame(
                    recipientName = state.displayName,
                    maxFrameWidth = 210.dp,
                    darkBackdrop = true
                )
                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    shape = RoundedCornerShape(32.dp),
                    color = DeepPlum.copy(alpha = 0.78f),
                    shadowElevation = 20.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 2.dp,
                            brush = Brush.linearGradient(
                                listOf(ChampagneGold, RosePink, LavenderPurple, ChampagneGold)
                            ),
                            shape = RoundedCornerShape(32.dp)
                        )
                        .testTag("finale_banner_card")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 26.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .background(
                                    Brush.horizontalGradient(listOf(RosePink, RichGold)),
                                    RoundedCornerShape(50)
                                )
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = PearlWhite,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Grand Birthday Finale",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = PearlWhite,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "${state.displayGreetingTitle.uppercase()}! 🎂❤️",
                            style = MaterialTheme.typography.displayMedium.copy(
                                color = ChampagneGold,
                                fontSize = 32.sp,
                                lineHeight = 38.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .scale(titleScale)
                                .testTag("finale_happy_birthday_text")
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        GlowingGoldenNameText(
                            text = state.displayName,
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontFamily = PacificoFamily,
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Normal
                            ),
                            textAlign = TextAlign.Center,
                            darkBackground = true,
                            modifier = Modifier.testTag("finale_glowing_name")
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = state.personalMessage,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                color = PearlWhite.copy(alpha = 0.94f)
                            ),
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "— ${state.senderName} 💖",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = ChampagneGold,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = onLaunchFireworks,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        contentColor = DeepPlum
                    ),
                    contentPadding = PaddingValues(0.dp),
                    shape = RoundedCornerShape(26.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .background(
                            Brush.horizontalGradient(listOf(ChampagneGold, PastelPink, ChampagneGold)),
                            RoundedCornerShape(26.dp)
                        )
                        .testTag("launch_fireworks_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Celebration,
                        contentDescription = null,
                        tint = DeepPlum,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = "Launch More Golden Fireworks 🎆",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = DeepPlum,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onBackToCake,
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("finale_back_to_cake_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Cake,
                            contentDescription = null,
                            tint = PastelPink,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(5.dp))
                        Text("Cake", color = PearlWhite)
                    }

                    OutlinedButton(
                        onClick = onReplayAll,
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("replay_celebration_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = null,
                            tint = ChampagneGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(5.dp))
                        Text("Replay", color = PearlWhite)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
