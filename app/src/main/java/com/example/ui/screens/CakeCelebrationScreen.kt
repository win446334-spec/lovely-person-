package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.state.BirthdayUiState
import com.example.ui.components.BirthdayCake3D
import com.example.ui.components.GlowingGoldenNameText
import com.example.ui.components.GoldenBirthdayPortraitFrame
import com.example.ui.theme.BlushCream
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepPlum
import com.example.ui.theme.IvoryWhite
import com.example.ui.theme.LavenderMistSurface
import com.example.ui.theme.PacificoFamily
import com.example.ui.theme.PastelPink
import com.example.ui.theme.PearlWhite
import com.example.ui.theme.RichGold
import com.example.ui.theme.RosePink
import com.example.ui.theme.RoyalAmethyst

@Composable
fun CakeCelebrationScreen(
    state: BirthdayUiState,
    onBlowCandles: () -> Unit,
    onRelightCandles: () -> Unit,
    onTriggerConfetti: () -> Unit,
    onGoToSurprises: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(contentPadding)
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        val isWide = maxWidth >= 760.dp
        val scrollState = rememberScrollState()

        if (isWide) {
            Row(
                modifier = Modifier
                    .widthIn(max = 1040.dp)
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CakeSectionCard(
                        state = state,
                        onBlowCandles = onBlowCandles,
                        onRelightCandles = onRelightCandles,
                        onTriggerConfetti = onTriggerConfetti
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    GoldenBirthdayPortraitFrame(
                        recipientName = state.displayName,
                        maxFrameWidth = 220.dp
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    PersonalizedMessageCard(state = state)
                    Spacer(modifier = Modifier.height(16.dp))
                    NextToSurprisesButton(onGoToSurprises = onGoToSurprises)
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CakeSectionCard(
                    state = state,
                    onBlowCandles = onBlowCandles,
                    onRelightCandles = onRelightCandles,
                    onTriggerConfetti = onTriggerConfetti
                )
                Spacer(modifier = Modifier.height(16.dp))
                GoldenBirthdayPortraitFrame(
                    recipientName = state.displayName,
                    maxFrameWidth = 220.dp
                )
                Spacer(modifier = Modifier.height(16.dp))
                PersonalizedMessageCard(state = state)
                Spacer(modifier = Modifier.height(16.dp))
                NextToSurprisesButton(onGoToSurprises = onGoToSurprises)
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun CakeSectionCard(
    state: BirthdayUiState,
    onBlowCandles: () -> Unit,
    onRelightCandles: () -> Unit,
    onTriggerConfetti: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(30.dp),
        color = PearlWhite.copy(alpha = 0.90f),
        shadowElevation = 10.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.5.dp,
                brush = Brush.linearGradient(listOf(PastelPink, ChampagneGold, LavenderMistSurface)),
                shape = RoundedCornerShape(30.dp)
            )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = state.displayGreetingTitle,
                style = MaterialTheme.typography.titleLarge.copy(
                    color = RosePink,
                    fontWeight = FontWeight.SemiBold
                )
            )
            GlowingGoldenNameText(
                text = "${state.displayName}! 🎂❤️",
                style = MaterialTheme.typography.displayMedium.copy(
                    fontSize = 30.sp,
                    lineHeight = 36.sp,
                    fontWeight = FontWeight.Bold
                ),
                textAlign = TextAlign.Center,
                darkBackground = false,
                modifier = Modifier.testTag("cake_glowing_name")
            )

            Spacer(modifier = Modifier.height(8.dp))

            BirthdayCake3D(
                recipientName = state.displayName,
                candlesLit = state.candlesLit,
                cakeHeight = 275.dp
            )

            Spacer(modifier = Modifier.height(12.dp))

            AnimatedVisibility(
                visible = state.candlesBlownCelebrated,
                enter = fadeIn() + scaleIn()
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = BlushCream,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .border(1.dp, ChampagneGold, RoundedCornerShape(18.dp))
                        .testTag("candles_blown_banner")
                ) {
                    Text(
                        text = "🎉 Woohoo! All candles blown out — may every prayer & wish come true! ✨",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = DeepPlum,
                            fontWeight = FontWeight.SemiBold
                        ),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }

            if (state.candlesLit) {
                Button(
                    onClick = onBlowCandles,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        contentColor = PearlWhite
                    ),
                    contentPadding = PaddingValues(0.dp),
                    shape = RoundedCornerShape(26.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .shadow(8.dp, RoundedCornerShape(26.dp))
                        .background(
                            Brush.horizontalGradient(listOf(RoyalAmethyst, RosePink)),
                            RoundedCornerShape(26.dp)
                        )
                        .border(1.dp, ChampagneGold, RoundedCornerShape(26.dp))
                        .testTag("blow_candles_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Air,
                        contentDescription = null,
                        tint = PearlWhite,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = "Blow the Candles",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = PearlWhite,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onRelightCandles,
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("relight_candles_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocalFireDepartment,
                            contentDescription = null,
                            tint = RosePink,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Relight")
                    }
                    Button(
                        onClick = onTriggerConfetti,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RichGold,
                            contentColor = DeepPlum
                        ),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("confetti_burst_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Confetti 🎊")
                    }
                }
            }
        }
    }
}

@Composable
private fun PersonalizedMessageCard(state: BirthdayUiState) {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = IvoryWhite.copy(alpha = 0.94f),
        shadowElevation = 8.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.5.dp,
                brush = Brush.horizontalGradient(listOf(ChampagneGold, PastelPink)),
                shape = RoundedCornerShape(28.dp)
            )
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(86.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_gift_ribbon_banner),
                    contentDescription = "Personalized card ribbon banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .background(PearlWhite.copy(alpha = 0.88f), RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Cake,
                            contentDescription = null,
                            tint = RosePink,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Personal Birthday Blessing",
                            style = MaterialTheme.typography.labelLarge.copy(color = DeepPlum)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "${state.displayGreetingTitle} ${state.displayName}! 🎂❤️",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = PacificoFamily,
                        color = RoyalAmethyst,
                        fontWeight = FontWeight.Normal
                    ),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = state.personalMessage,
                    style = MaterialTheme.typography.bodyLarge.copy(color = DeepPlum),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "— ${state.senderName}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = RosePink,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }
        }
    }
}

@Composable
private fun NextToSurprisesButton(
    onGoToSurprises: () -> Unit
) {
    Button(
        onClick = onGoToSurprises,
        colors = ButtonDefaults.buttonColors(
            containerColor = RosePink,
            contentColor = PearlWhite
        ),
        shape = RoundedCornerShape(26.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .testTag("go_to_surprises_button")
    ) {
        Text(
            text = "Pop Balloons & Open Surprises 🎈",
            style = MaterialTheme.typography.titleMedium.copy(
                color = PearlWhite,
                fontWeight = FontWeight.Bold
            )
        )
        Spacer(modifier = Modifier.size(8.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null
        )
    }
}
