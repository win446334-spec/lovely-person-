package com.example.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.BirthdayAudioPlayer
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class CelebrationStage(val label: String) {
    OPENING("Welcome"),
    CAKE("Cake & Wish"),
    SURPRISES("Balloons & Popups"),
    FINALE("Final Surprise")
}

data class SurprisePopupData(
    val id: Int,
    val message: String,
    val subtitle: String,
    val badge: String
)

data class BalloonSurpriseMessage(
    val id: Long,
    val text: String
)

data class BirthdayUiState(
    val currentStage: CelebrationStage = CelebrationStage.OPENING,
    val recipientName: String = DEFAULT_RECIPIENT_NAME,
    val greetingTitle: String = DEFAULT_GREETING_TITLE,
    val personalMessage: String = DEFAULT_PERSONAL_MESSAGE,
    val senderName: String = DEFAULT_SENDER_NAME,
    val candlesLit: Boolean = true,
    val candlesBlownCelebrated: Boolean = false,
    val confettiBurstTrigger: Int = 0,
    val fireworkTrigger: Int = 0,
    val poppedBalloonCount: Int = 0,
    val activeBalloonMessage: BalloonSurpriseMessage? = null,
    val activePopup: SurprisePopupData? = null,
    val revealedPopupIds: Set<Int> = emptySet(),
    val hasStartedMusicOnce: Boolean = false,
    val isMusicPlaying: Boolean = false,
    val isMusicMuted: Boolean = false,
    val musicVolume: Float = 0.75f
) {
    val displayName: String
        get() = recipientName

    val displayGreetingTitle: String
        get() = greetingTitle

    companion object {
        const val DEFAULT_RECIPIENT_NAME = "Murshid Aniqa"
        const val DEFAULT_GREETING_TITLE = "Happy Birthday"
        const val DEFAULT_SENDER_NAME = "With heartfelt prayers & love"
        const val DEFAULT_PERSONAL_MESSAGE =
            "May Allah bless you with happiness, good health, peace, endless blessings and success. May your life always shine with happiness and beautiful moments. Ameen."
    }
}

val BIRTHDAY_SURPRISE_POPUPS = listOf(
    SurprisePopupData(
        id = 0,
        message = "Happy Birthday!",
        subtitle = "Today belongs completely to you—shine bright and celebrate every second!",
        badge = "Celebration Wish"
    ),
    SurprisePopupData(
        id = 1,
        message = "You are Special!",
        subtitle = "Your kindness, warmth, and smile make the world so much brighter.",
        badge = "Heartfelt Note"
    ),
    SurprisePopupData(
        id = 2,
        message = "May All Your Wishes Come True!",
        subtitle = "Close your eyes, make your biggest dream, and watch magic unfold.",
        badge = "Golden Star Wish"
    ),
    SurprisePopupData(
        id = 3,
        message = "Sending You Lots of Happiness!",
        subtitle = "May laughter, love, and sweet surprises surround you today and always.",
        badge = "Joyful Blessing"
    ),
    SurprisePopupData(
        id = 4,
        message = "Have a Wonderful Year Ahead!",
        subtitle = "Here is to new adventures, unforgettable memories, and endless blessings.",
        badge = "Year Ahead"
    )
)

private val BALLOON_POP_MESSAGES = listOf(
    "You deserve the sweetest celebration today! 🎀",
    "Sending you a shower of golden luck & love! ✨",
    "Keep shining, smiling, and dreaming big! 🌟",
    "Another year more wonderful than the last! 💖",
    "May today bring you endless smiles & cake! 🍰",
    "Cheers to laughter, magic, and happy memories! 🥂"
)

class BirthdayMagicViewModel(
    private val audioPlayer: BirthdayAudioPlayer
) : ViewModel() {

    private val _uiState = MutableStateFlow(BirthdayUiState())
    val uiState: StateFlow<BirthdayUiState> = _uiState.asStateFlow()

    private var balloonToastJob: Job? = null
    private var wasPlayingBeforeBackground = false

    fun openBirthdaySurprise() {
        val current = _uiState.value
        audioPlayer.startMusic(current.musicVolume, current.isMusicMuted)
        audioPlayer.playCelebrationChime(current.musicVolume, current.isMusicMuted)
        _uiState.update {
            it.copy(
                currentStage = CelebrationStage.CAKE,
                hasStartedMusicOnce = true,
                isMusicPlaying = true,
                confettiBurstTrigger = it.confettiBurstTrigger + 1
            )
        }
    }

    fun navigateToStage(stage: CelebrationStage) {
        val current = _uiState.value
        if (stage == CelebrationStage.FINALE && current.currentStage != CelebrationStage.FINALE) {
            audioPlayer.playCelebrationChime(current.musicVolume, current.isMusicMuted)
        }
        _uiState.update {
            it.copy(
                currentStage = stage,
                confettiBurstTrigger = if (stage == CelebrationStage.CAKE || stage == CelebrationStage.FINALE) {
                    it.confettiBurstTrigger + 1
                } else {
                    it.confettiBurstTrigger
                },
                fireworkTrigger = if (stage == CelebrationStage.FINALE) {
                    it.fireworkTrigger + 1
                } else {
                    it.fireworkTrigger
                }
            )
        }
    }

    fun blowCandles() {
        val current = _uiState.value
        if (!current.candlesLit) return
        audioPlayer.playCelebrationChime(current.musicVolume, current.isMusicMuted)
        _uiState.update {
            it.copy(
                candlesLit = false,
                candlesBlownCelebrated = true,
                confettiBurstTrigger = it.confettiBurstTrigger + 1
            )
        }
    }

    fun relightCandles() {
        _uiState.update {
            it.copy(
                candlesLit = true,
                candlesBlownCelebrated = false
            )
        }
    }

    fun onBalloonPopped(balloonIndex: Int) {
        val current = _uiState.value
        audioPlayer.playBalloonPop(current.musicVolume, current.isMusicMuted)
        val msg = BALLOON_POP_MESSAGES[(balloonIndex + current.poppedBalloonCount) % BALLOON_POP_MESSAGES.size]
        _uiState.update {
            it.copy(
                poppedBalloonCount = it.poppedBalloonCount + 1,
                activeBalloonMessage = BalloonSurpriseMessage(
                    id = System.nanoTime(),
                    text = msg
                ),
                confettiBurstTrigger = it.confettiBurstTrigger + 1
            )
        }
        balloonToastJob?.cancel()
        balloonToastJob = viewModelScope.launch {
            delay(3000L)
            _uiState.update { it.copy(activeBalloonMessage = null) }
        }
    }

    fun showSurprisePopup(popupId: Int) {
        val popup = BIRTHDAY_SURPRISE_POPUPS.firstOrNull { it.id == popupId } ?: return
        val current = _uiState.value
        audioPlayer.playCelebrationChime(current.musicVolume, current.isMusicMuted)
        _uiState.update {
            it.copy(
                activePopup = popup,
                revealedPopupIds = it.revealedPopupIds + popup.id,
                confettiBurstTrigger = it.confettiBurstTrigger + 1
            )
        }
    }

    fun showNextSurprisePopup() {
        val current = _uiState.value
        val next = BIRTHDAY_SURPRISE_POPUPS.firstOrNull { it.id !in current.revealedPopupIds }
            ?: BIRTHDAY_SURPRISE_POPUPS[(current.revealedPopupIds.size) % BIRTHDAY_SURPRISE_POPUPS.size]
        showSurprisePopup(next.id)
    }

    fun dismissSurprisePopup() {
        _uiState.update { it.copy(activePopup = null) }
    }

    fun triggerFireworksBurst() {
        val current = _uiState.value
        audioPlayer.playCelebrationChime(current.musicVolume, current.isMusicMuted)
        _uiState.update {
            it.copy(
                fireworkTrigger = it.fireworkTrigger + 1,
                confettiBurstTrigger = it.confettiBurstTrigger + 1
            )
        }
    }

    fun triggerConfettiExplosion() {
        _uiState.update { it.copy(confettiBurstTrigger = it.confettiBurstTrigger + 1) }
    }

    fun togglePlayPause() {
        val current = _uiState.value
        if (current.isMusicPlaying) {
            audioPlayer.pauseMusic()
            _uiState.update { it.copy(isMusicPlaying = false) }
        } else {
            audioPlayer.resumeMusic(current.musicVolume, current.isMusicMuted)
            _uiState.update {
                it.copy(
                    hasStartedMusicOnce = true,
                    isMusicPlaying = true
                )
            }
        }
    }

    fun toggleMute() {
        val current = _uiState.value
        val nextMuted = !current.isMusicMuted
        audioPlayer.updateVolume(current.musicVolume, nextMuted)
        _uiState.update { it.copy(isMusicMuted = nextMuted) }
    }

    fun setMusicVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        val nextMuted = clamped <= 0.01f
        audioPlayer.updateVolume(clamped, nextMuted)
        _uiState.update {
            it.copy(
                musicVolume = clamped,
                isMusicMuted = nextMuted
            )
        }
    }

    fun replayCelebration() {
        _uiState.update {
            it.copy(
                currentStage = CelebrationStage.OPENING,
                candlesLit = true,
                candlesBlownCelebrated = false,
                activePopup = null,
                activeBalloonMessage = null,
                confettiBurstTrigger = it.confettiBurstTrigger + 1
            )
        }
    }

    fun onAppBackgrounded() {
        val current = _uiState.value
        wasPlayingBeforeBackground = current.isMusicPlaying
        if (current.isMusicPlaying) {
            audioPlayer.pauseMusic()
            _uiState.update { it.copy(isMusicPlaying = false) }
        }
    }

    fun onAppForegrounded() {
        val current = _uiState.value
        if (wasPlayingBeforeBackground && current.hasStartedMusicOnce) {
            audioPlayer.resumeMusic(current.musicVolume, current.isMusicMuted)
            _uiState.update { it.copy(isMusicPlaying = true) }
        }
        wasPlayingBeforeBackground = false
    }

    override fun onCleared() {
        super.onCleared()
        audioPlayer.release()
    }
}
