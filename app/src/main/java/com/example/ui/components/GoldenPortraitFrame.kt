package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.BlushCream
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepBronzeGold
import com.example.ui.theme.IvoryWhite
import com.example.ui.theme.PearlWhite
import com.example.ui.theme.RichGold
import com.example.ui.theme.WarmAmberGold

@Composable
fun GlowingGoldenNameText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Center,
    darkBackground: Boolean = false
) {
    val transition = rememberInfiniteTransition(label = "golden_name_glow")
    val shimmerOffset by transition.animateFloat(
        initialValue = -160f,
        targetValue = 760f,
        animationSpec = infiniteRepeatable(
            animation = tween(3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "gold_shimmer"
    )

    val gradientColors = if (darkBackground) {
        listOf(RichGold, ChampagneGold, PearlWhite, ChampagneGold, RichGold)
    } else {
        listOf(DeepBronzeGold, RichGold, WarmAmberGold, ChampagneGold, RichGold, DeepBronzeGold)
    }

    val goldBrush = Brush.linearGradient(
        colors = gradientColors,
        start = Offset(shimmerOffset - 220f, 0f),
        end = Offset(shimmerOffset + 220f, 120f)
    )

    Text(
        text = text,
        style = style.copy(
            brush = goldBrush,
            shadow = Shadow(
                color = if (darkBackground) ChampagneGold.copy(alpha = 0.65f) else WarmAmberGold.copy(alpha = 0.40f),
                offset = Offset(0f, 2f),
                blurRadius = 12f
            )
        ),
        textAlign = textAlign,
        modifier = modifier
    )
}

@Composable
fun GoldenBirthdayPortraitFrame(
    recipientName: String,
    modifier: Modifier = Modifier,
    maxFrameWidth: Dp = 250.dp,
    darkBackdrop: Boolean = false
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .widthIn(max = maxFrameWidth)
            .fillMaxWidth()
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.90f)
                .shadow(
                    elevation = 16.dp,
                    shape = RoundedCornerShape(28.dp),
                    ambientColor = RichGold,
                    spotColor = WarmAmberGold
                )
                .clip(RoundedCornerShape(28.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(RichGold, ChampagneGold, WarmAmberGold, ChampagneGold, RichGold)
                    )
                )
                .padding(7.dp)
                .testTag("golden_portrait_frame")
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        if (darkBackdrop) {
                            Brush.verticalGradient(listOf(Color(0xFF2E0D3B), Color(0xFF421552)))
                        } else {
                            Brush.verticalGradient(listOf(IvoryWhite, BlushCream.copy(alpha = 0.7f)))
                        }
                    )
                    .border(1.5.dp, PearlWhite.copy(alpha = 0.8f), RoundedCornerShape(22.dp))
                    .padding(8.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_murshid_aniqa_portrait),
                    contentDescription = "Birthday portrait of $recipientName",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(16.dp))
                        .testTag("birthday_portrait_image")
                )
            }
        }
    }
}
