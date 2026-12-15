package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.audio.AndroidBirthdayAudioPlayer
import com.example.state.BirthdayMagicViewModel
import com.example.state.BirthdayUiState
import com.example.state.CelebrationStage
import com.example.ui.components.ConfettiAndSparklesOverlay
import com.example.ui.components.MusicControlBar
import com.example.ui.components.SurprisePopupModal
import com.example.ui.components.TwinklingStarsOverlay
import com.example.ui.screens.CakeCelebrationScreen
import com.example.ui.screens.FinaleScreen
import com.example.ui.screens.OpeningScreen
import com.example.ui.screens.SurprisesScreen
import com.example.ui.theme.BirthdayMagicTheme
import com.example.ui.theme.BlushCream
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepPlum
import com.example.ui.theme.IvoryWhite
import com.example.ui.theme.LavenderMistSurface
import com.example.ui.theme.MutedPlumInk
import com.example.ui.theme.PastelPink
import com.example.ui.theme.PearlWhite
import com.example.ui.theme.RosePink
import com.example.ui.theme.RoyalAmethyst

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BirthdayMagicTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {
    BirthdayMagicApp()
}

@Composable
fun BirthdayMagicApp(
    viewModel: BirthdayMagicViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                BirthdayMagicViewModel(
                    audioPlayer = AndroidBirthdayAudioPlayer(app)
                )
            }
        }
    )
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> viewModel.onAppBackgrounded()
                Lifecycle.Event.ON_START -> viewModel.onAppForegrounded()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    BackHandler(enabled = state.currentStage != CelebrationStage.OPENING) {
        val previous = when (state.currentStage) {
            CelebrationStage.FINALE -> CelebrationStage.SURPRISES
            CelebrationStage.SURPRISES -> CelebrationStage.CAKE
            CelebrationStage.CAKE -> CelebrationStage.OPENING
            CelebrationStage.OPENING -> CelebrationStage.OPENING
        }
        viewModel.navigateToStage(previous)
    }

    BirthdayMagicContent(
        state = state,
        onOpenSurprise = viewModel::openBirthdaySurprise,
        onSelectStage = viewModel::navigateToStage,
        onBlowCandles = viewModel::blowCandles,
        onRelightCandles = viewModel::relightCandles,
        onTriggerConfetti = viewModel::triggerConfettiExplosion,
        onBalloonPopped = viewModel::onBalloonPopped,
        onShowPopup = viewModel::showSurprisePopup,
        onShowNextPopup = viewModel::showNextSurprisePopup,
        onDismissPopup = viewModel::dismissSurprisePopup,
        onLaunchFireworks = viewModel::triggerFireworksBurst,
        onReplayAll = viewModel::replayCelebration,
        onTogglePlayPause = viewModel::togglePlayPause,
        onToggleMute = viewModel::toggleMute,
        onVolumeChange = viewModel::setMusicVolume
    )
}

@Composable
fun BirthdayMagicContent(
    state: BirthdayUiState,
    onOpenSurprise: () -> Unit,
    onSelectStage: (CelebrationStage) -> Unit,
    onBlowCandles: () -> Unit,
    onRelightCandles: () -> Unit,
    onTriggerConfetti: () -> Unit,
    onBalloonPopped: (Int) -> Unit,
    onShowPopup: (Int) -> Unit,
    onShowNextPopup: () -> Unit,
    onDismissPopup: () -> Unit,
    onLaunchFireworks: () -> Unit,
    onReplayAll: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onToggleMute: () -> Unit,
    onVolumeChange: (Float) -> Unit
) {
    val isFinale = state.currentStage == CelebrationStage.FINALE

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = IvoryWhite
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (state.currentStage == CelebrationStage.CAKE || state.currentStage == CelebrationStage.SURPRISES) {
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
                                    LavenderMistSurface.copy(alpha = 0.70f),
                                    PearlWhite.copy(alpha = 0.86f)
                                )
                            )
                        )
                )
                TwinklingStarsOverlay(darkBackdrop = false)
            }

            Column(modifier = Modifier.fillMaxSize()) {
                AnimatedVisibility(
                    visible = state.currentStage != CelebrationStage.OPENING,
                    enter = fadeIn() + slideInVertically { -it / 2 },
                    exit = fadeOut() + slideOutVertically { -it / 2 }
                ) {
                    CelebrationTopBar(
                        state = state,
                        isDarkSurface = isFinale,
                        onSelectStage = onSelectStage
                    )
                }

                Box(modifier = Modifier.weight(1f)) {
                    val stagePadding = PaddingValues(top = 6.dp, bottom = 96.dp)

                    AnimatedContent(
                        targetState = state.currentStage,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "stage_transition"
                    ) { stage ->
                        when (stage) {
                            CelebrationStage.OPENING -> {
                                OpeningScreen(
                                    recipientName = state.displayName,
                                    greetingTitle = state.displayGreetingTitle,
                                    personalMessage = state.personalMessage,
                                    onOpenSurprise = onOpenSurprise,
                                    onBalloonPopped = onBalloonPopped,
                                    contentPadding = PaddingValues(top = 8.dp, bottom = 96.dp)
                                )
                            }
                            CelebrationStage.CAKE -> {
                                CakeCelebrationScreen(
                                    state = state,
                                    onBlowCandles = onBlowCandles,
                                    onRelightCandles = onRelightCandles,
                                    onTriggerConfetti = onTriggerConfetti,
                                    onGoToSurprises = { onSelectStage(CelebrationStage.SURPRISES) },
                                    contentPadding = stagePadding
                                )
                            }
                            CelebrationStage.SURPRISES -> {
                                SurprisesScreen(
                                    state = state,
                                    onBalloonPopped = onBalloonPopped,
                                    onShowPopup = onShowPopup,
                                    onShowNextPopup = onShowNextPopup,
                                    onTriggerConfetti = onTriggerConfetti,
                                    onGoToFinale = { onSelectStage(CelebrationStage.FINALE) },
                                    contentPadding = stagePadding
                                )
                            }
                            CelebrationStage.FINALE -> {
                                FinaleScreen(
                                    state = state,
                                    onLaunchFireworks = onLaunchFireworks,
                                    onBalloonPopped = onBalloonPopped,
                                    onBackToCake = { onSelectStage(CelebrationStage.CAKE) },
                                    onReplayAll = onReplayAll,
                                    contentPadding = stagePadding
                                )
                            }
                        }
                    }
                }
            }

            MusicControlBar(
                isPlaying = state.isMusicPlaying,
                isMuted = state.isMusicMuted,
                volume = state.musicVolume,
                onTogglePlayPause = onTogglePlayPause,
                onToggleMute = onToggleMute,
                onVolumeChange = onVolumeChange,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            )

            ConfettiAndSparklesOverlay(burstTrigger = state.confettiBurstTrigger)

            state.activePopup?.let { popup ->
                SurprisePopupModal(
                    popup = popup,
                    recipientName = state.displayName,
                    onNextSurprise = onShowNextPopup,
                    onDismiss = onDismissPopup
                )
            }
        }
    }
}

@Composable
private fun CelebrationTopBar(
    state: BirthdayUiState,
    isDarkSurface: Boolean,
    onSelectStage: (CelebrationStage) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = 1040.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Filled.AutoAwesome,
                contentDescription = null,
                tint = if (isDarkSurface) ChampagneGold else RosePink,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text(
                text = "Birthday Magic Surprise",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = if (isDarkSurface) PearlWhite else DeepPlum,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Surface(
            shape = RoundedCornerShape(50),
            color = if (isDarkSurface) DeepPlum.copy(alpha = 0.72f) else PearlWhite.copy(alpha = 0.88f),
            shadowElevation = 4.dp,
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .border(
                    1.dp,
                    if (isDarkSurface) ChampagneGold.copy(alpha = 0.65f) else PastelPink,
                    RoundedCornerShape(50)
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                StagePillTab(
                    label = "Cake",
                    icon = Icons.Filled.Cake,
                    selected = state.currentStage == CelebrationStage.CAKE,
                    isDarkSurface = isDarkSurface,
                    onClick = { onSelectStage(CelebrationStage.CAKE) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("nav_tab_cake")
                )
                StagePillTab(
                    label = "Surprises",
                    icon = Icons.Filled.CardGiftcard,
                    selected = state.currentStage == CelebrationStage.SURPRISES,
                    isDarkSurface = isDarkSurface,
                    onClick = { onSelectStage(CelebrationStage.SURPRISES) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("nav_tab_surprises")
                )
                StagePillTab(
                    label = "Finale",
                    icon = Icons.Filled.Celebration,
                    selected = state.currentStage == CelebrationStage.FINALE,
                    isDarkSurface = isDarkSurface,
                    onClick = { onSelectStage(CelebrationStage.FINALE) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("nav_tab_finale")
                )
            }
        }
    }
}

@Composable
private fun StagePillTab(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    isDarkSurface: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgModifier = if (selected) {
        Modifier.background(
            Brush.horizontalGradient(listOf(RosePink, RoyalAmethyst)),
            RoundedCornerShape(50)
        )
    } else {
        Modifier.background(Color.Transparent, RoundedCornerShape(50))
    }
    val textColor = when {
        selected -> PearlWhite
        isDarkSurface -> ChampagneGold
        else -> MutedPlumInk
    }

    Row(
        modifier = modifier
            .height(40.dp)
            .clip(RoundedCornerShape(50))
            .then(bgModifier)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = textColor,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.size(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                color = textColor,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            maxLines = 1
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun BirthdayMagicOpeningPreview() {
    BirthdayMagicTheme {
        BirthdayMagicContent(
            state = BirthdayUiState(),
            onOpenSurprise = {},
            onSelectStage = {},
            onBlowCandles = {},
            onRelightCandles = {},
            onTriggerConfetti = {},
            onBalloonPopped = {},
            onShowPopup = {},
            onShowNextPopup = {},
            onDismissPopup = {},
            onLaunchFireworks = {},
            onReplayAll = {},
            onTogglePlayPause = {},
            onToggleMute = {},
            onVolumeChange = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun BirthdayMagicCakePreview() {
    BirthdayMagicTheme {
        BirthdayMagicContent(
            state = BirthdayUiState(currentStage = CelebrationStage.CAKE, isMusicPlaying = true),
            onOpenSurprise = {},
            onSelectStage = {},
            onBlowCandles = {},
            onRelightCandles = {},
            onTriggerConfetti = {},
            onBalloonPopped = {},
            onShowPopup = {},
            onShowNextPopup = {},
            onDismissPopup = {},
            onLaunchFireworks = {},
            onReplayAll = {},
            onTogglePlayPause = {},
            onToggleMute = {},
            onVolumeChange = {}
        )
    }
}
