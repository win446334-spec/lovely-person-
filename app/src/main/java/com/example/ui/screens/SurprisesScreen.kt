package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.state.BIRTHDAY_SURPRISE_POPUPS
import com.example.state.BirthdayUiState
import com.example.state.SurprisePopupData
import com.example.ui.components.InteractiveBalloonsLayer
import com.example.ui.theme.BlushCream
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepPlum
import com.example.ui.theme.IvoryWhite
import com.example.ui.theme.LavenderMistSurface
import com.example.ui.theme.MutedPlumInk
import com.example.ui.theme.PastelPink
import com.example.ui.theme.PearlWhite
import com.example.ui.theme.RichGold
import com.example.ui.theme.RosePink
import com.example.ui.theme.RoyalAmethyst

@Composable
fun SurprisesScreen(
    state: BirthdayUiState,
    onBalloonPopped: (Int) -> Unit,
    onShowPopup: (Int) -> Unit,
    onShowNextPopup: () -> Unit,
    onTriggerConfetti: () -> Unit,
    onGoToFinale: () -> Unit,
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
                Column(modifier = Modifier.weight(1f)) {
                    BalloonPopPlaygroundCard(
                        state = state,
                        onBalloonPopped = onBalloonPopped,
                        onTriggerConfetti = onTriggerConfetti,
                        arenaHeight = 360.dp
                    )
                }
                Column(modifier = Modifier.weight(1.05f)) {
                    SurprisePopupsGallery(
                        state = state,
                        onShowPopup = onShowPopup,
                        onShowNextPopup = onShowNextPopup
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    GoToFinaleButton(onGoToFinale = onGoToFinale)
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
                BalloonPopPlaygroundCard(
                    state = state,
                    onBalloonPopped = onBalloonPopped,
                    onTriggerConfetti = onTriggerConfetti,
                    arenaHeight = 260.dp
                )
                Spacer(modifier = Modifier.height(16.dp))
                SurprisePopupsGallery(
                    state = state,
                    onShowPopup = onShowPopup,
                    onShowNextPopup = onShowNextPopup
                )
                Spacer(modifier = Modifier.height(16.dp))
                GoToFinaleButton(onGoToFinale = onGoToFinale)
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun BalloonPopPlaygroundCard(
    state: BirthdayUiState,
    onBalloonPopped: (Int) -> Unit,
    onTriggerConfetti: () -> Unit,
    arenaHeight: androidx.compose.ui.unit.Dp
) {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = PearlWhite.copy(alpha = 0.88f),
        shadowElevation = 10.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.5.dp,
                brush = Brush.linearGradient(listOf(PastelPink, ChampagneGold, LavenderMistSurface)),
                shape = RoundedCornerShape(28.dp)
            )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Pop the Balloons 🎈",
                        style = MaterialTheme.typography.headlineSmall.copy(color = DeepPlum)
                    )
                    Text(
                        text = "Tap any floating balloon for a surprise wish!",
                        style = MaterialTheme.typography.bodyMedium.copy(color = MutedPlumInk)
                    )
                }
                Box(
                    modifier = Modifier
                        .background(BlushCream, RoundedCornerShape(50))
                        .border(1.dp, ChampagneGold, RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Popped: ${state.poppedBalloonCount}",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = RosePink,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.testTag("balloon_pop_counter")
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(arenaHeight)
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(LavenderMistSurface, BlushCream, IvoryWhite)
                        )
                    )
                    .border(1.dp, PastelPink, RoundedCornerShape(22.dp))
            ) {
                InteractiveBalloonsLayer(
                    onBalloonPopped = onBalloonPopped,
                    balloonCount = 9
                )

                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 10.dp)
                        .background(PearlWhite.copy(alpha = 0.82f), RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.TouchApp,
                        contentDescription = null,
                        tint = RoyalAmethyst,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Tap a balloon!",
                        style = MaterialTheme.typography.labelMedium.copy(color = DeepPlum)
                    )
                }

                this@Column.AnimatedVisibility(
                    visible = state.activeBalloonMessage != null,
                    enter = fadeIn() + scaleIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(12.dp)
                ) {
                    state.activeBalloonMessage?.let { msg ->
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = DeepPlum.copy(alpha = 0.92f),
                            shadowElevation = 8.dp,
                            modifier = Modifier
                                .border(1.dp, ChampagneGold, RoundedCornerShape(20.dp))
                                .testTag("balloon_surprise_message")
                        ) {
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = PearlWhite,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onTriggerConfetti,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ChampagneGold,
                    contentColor = DeepPlum
                ),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("confetti_shower_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = "Launch Confetti Shower 🎊",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

@Composable
private fun SurprisePopupsGallery(
    state: BirthdayUiState,
    onShowPopup: (Int) -> Unit,
    onShowNextPopup: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = PearlWhite.copy(alpha = 0.92f),
        shadowElevation = 10.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.5.dp,
                brush = Brush.linearGradient(listOf(ChampagneGold, PastelPink)),
                shape = RoundedCornerShape(28.dp)
            )
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Surprise Popups 🎁",
                        style = MaterialTheme.typography.headlineSmall.copy(color = DeepPlum)
                    )
                    Text(
                        text = "Open all 5 magical birthday wishes (${state.revealedPopupIds.size}/5 opened)",
                        style = MaterialTheme.typography.bodyMedium.copy(color = MutedPlumInk)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onShowNextPopup,
                colors = ButtonDefaults.buttonColors(
                    containerColor = RoyalAmethyst,
                    contentColor = PearlWhite
                ),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("reveal_next_surprise_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.CardGiftcard,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = "Open Surprise Popup ✨",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = PearlWhite,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                BIRTHDAY_SURPRISE_POPUPS.forEach { popup ->
                    SurpriseGiftTile(
                        popup = popup,
                        isRevealed = popup.id in state.revealedPopupIds,
                        onClick = { onShowPopup(popup.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SurpriseGiftTile(
    popup: SurprisePopupData,
    isRevealed: Boolean,
    onClick: () -> Unit
) {
    val bgBrush = if (isRevealed) {
        Brush.horizontalGradient(listOf(BlushCream, LavenderMistSurface))
    } else {
        Brush.horizontalGradient(listOf(IvoryWhite, BlushCream.copy(alpha = 0.65f)))
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(bgBrush)
            .border(
                width = 1.dp,
                color = if (isRevealed) RichGold else PastelPink,
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("surprise_tile_${popup.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(if (isRevealed) RoyalAmethyst else RosePink),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isRevealed) Icons.Filled.CheckCircle else Icons.Filled.CardGiftcard,
                contentDescription = null,
                tint = PearlWhite,
                modifier = Modifier.size(22.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = popup.message,
                style = MaterialTheme.typography.titleMedium.copy(
                    color = DeepPlum,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = if (isRevealed) "Opened • Tap to view again" else "Tap to open ${popup.badge}",
                style = MaterialTheme.typography.bodyMedium.copy(color = MutedPlumInk)
            )
        }
    }
}

@Composable
private fun GoToFinaleButton(onGoToFinale: () -> Unit) {
    Button(
        onClick = onGoToFinale,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = PearlWhite
        ),
        contentPadding = PaddingValues(0.dp),
        shape = RoundedCornerShape(26.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(
                Brush.horizontalGradient(listOf(RosePink, RoyalAmethyst)),
                RoundedCornerShape(26.dp)
            )
            .border(1.5.dp, ChampagneGold, RoundedCornerShape(26.dp))
            .testTag("go_to_finale_button")
    ) {
        Text(
            text = "Reveal Final Surprise 🎆",
            style = MaterialTheme.typography.titleMedium.copy(
                color = PearlWhite,
                fontWeight = FontWeight.Bold
            )
        )
        Spacer(modifier = Modifier.size(8.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            tint = PearlWhite
        )
    }
}
