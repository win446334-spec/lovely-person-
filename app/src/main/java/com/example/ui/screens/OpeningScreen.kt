package com.example.ui.screens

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.state.BirthdayUiState
import com.example.ui.components.BirthdayCake3D
import com.example.ui.components.GlowingGoldenNameText
import com.example.ui.components.GoldenBirthdayPortraitFrame
import com.example.ui.components.InteractiveBalloonsLayer
import com.example.ui.components.TwinklingStarsOverlay
import com.example.ui.theme.BirthdayMagicTheme
import com.example.ui.theme.BlushCream
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepPlum
import com.example.ui.theme.LavenderMistSurface
import com.example.ui.theme.MutedPlumInk
import com.example.ui.theme.PearlWhite
import com.example.ui.theme.RichGold
import com.example.ui.theme.RosePink
import com.example.ui.theme.RoyalAmethyst

@Composable
fun OpeningScreen(
    recipientName: String,
    greetingTitle: String,
    personalMessage: String,
    onOpenSurprise: () -> Unit,
    onBalloonPopped: (Int) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        // Dreamy pastel pink, lavender, gold & ivory backdrop
        Image(
            painter = painterResource(id = R.drawable.img_celebration_backdrop),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.55f)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            BlushCream.copy(alpha = 0.72f),
                            LavenderMistSurface.copy(alpha = 0.65f),
                            PearlWhite.copy(alpha = 0.82f)
                        )
                    )
                )
        )

        // Glowing stars & sparkles
        TwinklingStarsOverlay(darkBackdrop = false)

        // Floating balloons behind content (non-blocking so scrolling and CTA button respond immediately)
        InteractiveBalloonsLayer(
            onBalloonPopped = onBalloonPopped,
            balloonCount = 7,
            interactive = false
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(contentPadding)
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            val isWide = maxWidth >= 720.dp
            val scrollState = rememberScrollState()

            if (isWide) {
                Row(
                    modifier = Modifier
                        .widthIn(max = 1040.dp)
                        .fillMaxWidth()
                        .verticalScroll(scrollState)
                        .padding(vertical = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(28.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        GoldenBirthdayPortraitFrame(
                            recipientName = recipientName,
                            maxFrameWidth = 260.dp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        BirthdayCake3D(
                            recipientName = recipientName,
                            candlesLit = true,
                            cakeHeight = 195.dp,
                            showNameBanner = false
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1.1f),
                        horizontalAlignment = Alignment.Start
                    ) {
                        OpeningHeroHeader(
                            recipientName = recipientName,
                            greetingTitle = greetingTitle,
                            personalMessage = personalMessage,
                            alignCenter = false
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        OpenSurpriseButton(onOpenSurprise = onOpenSurprise)
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .widthIn(max = 520.dp)
                        .fillMaxWidth()
                        .verticalScroll(scrollState)
                        .padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    OpeningHeroHeader(
                        recipientName = recipientName,
                        greetingTitle = greetingTitle,
                        personalMessage = personalMessage,
                        alignCenter = true
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    GoldenBirthdayPortraitFrame(
                        recipientName = recipientName,
                        maxFrameWidth = 205.dp
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    OpenSurpriseButton(onOpenSurprise = onOpenSurprise)
                    Spacer(modifier = Modifier.height(14.dp))
                    BirthdayCake3D(
                        recipientName = recipientName,
                        candlesLit = true,
                        cakeHeight = 185.dp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun OpeningHeroHeader(
    recipientName: String,
    greetingTitle: String,
    personalMessage: String,
    alignCenter: Boolean
) {
    val textAlign = if (alignCenter) TextAlign.Center else TextAlign.Start

    Box(
        modifier = Modifier
            .background(
                brush = Brush.horizontalGradient(listOf(PearlWhite.copy(alpha = 0.9f), BlushCream)),
                shape = RoundedCornerShape(50)
            )
            .border(1.2.dp, RichGold.copy(alpha = 0.7f), RoundedCornerShape(50))
            .padding(horizontal = 16.dp, vertical = 7.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.AutoAwesome,
                contentDescription = null,
                tint = RichGold,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "Birthday Magic Surprise 🎂",
                style = MaterialTheme.typography.labelLarge.copy(
                    color = RoyalAmethyst,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }

    Spacer(modifier = Modifier.height(10.dp))

    Text(
        text = greetingTitle,
        style = MaterialTheme.typography.displaySmall.copy(
            color = DeepPlum,
            fontWeight = FontWeight.Bold
        ),
        textAlign = textAlign
    )

    GlowingGoldenNameText(
        text = "$recipientName! 🎂❤️",
        style = MaterialTheme.typography.displayLarge.copy(
            fontSize = 32.sp,
            lineHeight = 38.sp,
            fontWeight = FontWeight.Bold
        ),
        textAlign = textAlign,
        darkBackground = false,
        modifier = Modifier.testTag("opening_glowing_name")
    )

    Spacer(modifier = Modifier.height(6.dp))

    Text(
        text = personalMessage,
        style = MaterialTheme.typography.bodyLarge.copy(color = MutedPlumInk),
        textAlign = textAlign
    )
}

@Composable
private fun OpenSurpriseButton(
    onOpenSurprise: () -> Unit
) {
    Button(
        onClick = onOpenSurprise,
        colors = ButtonDefaults.buttonColors(
            containerColor = RosePink,
            contentColor = PearlWhite
        ),
        contentPadding = PaddingValues(0.dp),
        shape = RoundedCornerShape(30.dp),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 10.dp,
            pressedElevation = 4.dp
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .border(1.5.dp, ChampagneGold, RoundedCornerShape(30.dp))
            .testTag("open_surprise_button")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.horizontalGradient(listOf(RosePink, RoyalAmethyst, RosePink)),
                    shape = RoundedCornerShape(30.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Open Your Birthday Surprise 🎁",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = PearlWhite,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun OpeningScreenPreview() {
    BirthdayMagicTheme {
        OpeningScreen(
            recipientName = BirthdayUiState.DEFAULT_RECIPIENT_NAME,
            greetingTitle = BirthdayUiState.DEFAULT_GREETING_TITLE,
            personalMessage = BirthdayUiState.DEFAULT_PERSONAL_MESSAGE,
            onOpenSurprise = {},
            onBalloonPopped = {},
            contentPadding = PaddingValues(top = 24.dp, bottom = 92.dp)
        )
    }
}
