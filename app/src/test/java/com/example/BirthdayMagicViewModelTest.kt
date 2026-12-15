package com.example

import com.example.audio.BirthdayAudioPlayer
import com.example.state.BIRTHDAY_SURPRISE_POPUPS
import com.example.state.BirthdayMagicViewModel
import com.example.state.CelebrationStage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private class FakeBirthdayAudioPlayer : BirthdayAudioPlayer {
    var startCount = 0
    var pauseCount = 0
    var resumeCount = 0
    var popCount = 0
    var chimeCount = 0
    var lastVolume = 0f
    var lastMuted = false

    override fun startMusic(volume: Float, muted: Boolean) {
        startCount++
        lastVolume = volume
        lastMuted = muted
    }

    override fun pauseMusic() {
        pauseCount++
    }

    override fun resumeMusic(volume: Float, muted: Boolean) {
        resumeCount++
        lastVolume = volume
        lastMuted = muted
    }

    override fun updateVolume(volume: Float, muted: Boolean) {
        lastVolume = volume
        lastMuted = muted
    }

    override fun playBalloonPop(volume: Float, muted: Boolean) {
        popCount++
    }

    override fun playCelebrationChime(volume: Float, muted: Boolean) {
        chimeCount++
    }

    override fun release() = Unit
}

@OptIn(ExperimentalCoroutinesApi::class)
class BirthdayMagicViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `defaults are personalized for Murshid Aniqa and audio waits for user interaction`() = runTest {
        val audio = FakeBirthdayAudioPlayer()
        val vm = BirthdayMagicViewModel(audio)
        val state = vm.uiState.value

        assertEquals(CelebrationStage.OPENING, state.currentStage)
        assertEquals("Murshid Aniqa", state.displayName)
        assertEquals("Happy Birthday", state.displayGreetingTitle)
        assertTrue(state.personalMessage.contains("May Allah bless you"))
        assertTrue(state.personalMessage.endsWith("Ameen."))
        assertFalse(state.isMusicPlaying)
        assertFalse(state.hasStartedMusicOnce)
        assertEquals(0, audio.startCount)
    }

    @Test
    fun `opening surprise starts music and reveals cake with confetti`() = runTest {
        val audio = FakeBirthdayAudioPlayer()
        val vm = BirthdayMagicViewModel(audio)

        vm.openBirthdaySurprise()

        val state = vm.uiState.value
        assertEquals(CelebrationStage.CAKE, state.currentStage)
        assertTrue(state.isMusicPlaying)
        assertTrue(state.hasStartedMusicOnce)
        assertEquals(1, audio.startCount)
        assertEquals(1, audio.chimeCount)
        assertTrue(state.confettiBurstTrigger > 0)
    }

    @Test
    fun `navigating across cake surprises and finale updates stage and triggers finale fireworks`() = runTest {
        val audio = FakeBirthdayAudioPlayer()
        val vm = BirthdayMagicViewModel(audio)
        vm.openBirthdaySurprise()

        vm.navigateToStage(CelebrationStage.SURPRISES)
        assertEquals(CelebrationStage.SURPRISES, vm.uiState.value.currentStage)

        val prevFireworks = vm.uiState.value.fireworkTrigger
        vm.navigateToStage(CelebrationStage.FINALE)
        assertEquals(CelebrationStage.FINALE, vm.uiState.value.currentStage)
        assertEquals(prevFireworks + 1, vm.uiState.value.fireworkTrigger)
        assertEquals(2, audio.chimeCount)
    }

    @Test
    fun `blow candles extinguishes flames and relight restores them`() = runTest {
        val audio = FakeBirthdayAudioPlayer()
        val vm = BirthdayMagicViewModel(audio)
        vm.openBirthdaySurprise()
        val prevConfetti = vm.uiState.value.confettiBurstTrigger

        vm.blowCandles()
        advanceUntilIdle()

        val state = vm.uiState.value
        assertFalse(state.candlesLit)
        assertTrue(state.candlesBlownCelebrated)
        assertEquals(prevConfetti + 1, state.confettiBurstTrigger)

        vm.relightCandles()
        assertTrue(vm.uiState.value.candlesLit)
        assertFalse(vm.uiState.value.candlesBlownCelebrated)
    }

    @Test
    fun `balloon pop increments count and shows surprise message`() = runTest {
        val audio = FakeBirthdayAudioPlayer()
        val vm = BirthdayMagicViewModel(audio)

        vm.onBalloonPopped(2)

        val state = vm.uiState.value
        assertEquals(1, state.poppedBalloonCount)
        assertEquals(1, audio.popCount)
        assertNotNull(state.activeBalloonMessage)
    }

    @Test
    fun `all five required surprise popups are present and cycle properly`() = runTest {
        val expected = listOf(
            "Happy Birthday!",
            "You are Special!",
            "May All Your Wishes Come True!",
            "Sending You Lots of Happiness!",
            "Have a Wonderful Year Ahead!"
        )
        assertEquals(expected, BIRTHDAY_SURPRISE_POPUPS.map { it.message })

        val vm = BirthdayMagicViewModel(FakeBirthdayAudioPlayer())
        repeat(5) {
            vm.showNextSurprisePopup()
        }
        assertEquals(5, vm.uiState.value.revealedPopupIds.size)
        vm.dismissSurprisePopup()
        assertNull(vm.uiState.value.activePopup)
    }

    @Test
    fun `music ON OFF toggle, mute, and volume controls work cleanly`() = runTest {
        val audio = FakeBirthdayAudioPlayer()
        val vm = BirthdayMagicViewModel(audio)

        // Turning music ON from Opening screen before opening surprise works on user tap
        vm.togglePlayPause()
        assertTrue(vm.uiState.value.isMusicPlaying)
        assertTrue(vm.uiState.value.hasStartedMusicOnce)
        assertEquals(1, audio.resumeCount)

        // Turning music OFF pauses playback
        vm.togglePlayPause()
        assertFalse(vm.uiState.value.isMusicPlaying)
        assertEquals(1, audio.pauseCount)

        vm.toggleMute()
        assertTrue(vm.uiState.value.isMusicMuted)
        assertTrue(audio.lastMuted)

        vm.setMusicVolume(0.45f)
        assertEquals(0.45f, vm.uiState.value.musicVolume, 0.001f)
        assertFalse(vm.uiState.value.isMusicMuted)
    }

    @Test
    fun `fireworks, confetti, and replay update triggers and reset stage`() = runTest {
        val audio = FakeBirthdayAudioPlayer()
        val vm = BirthdayMagicViewModel(audio)
        vm.openBirthdaySurprise()
        vm.blowCandles()
        vm.navigateToStage(CelebrationStage.FINALE)

        val fwBefore = vm.uiState.value.fireworkTrigger
        val confBefore = vm.uiState.value.confettiBurstTrigger
        vm.triggerFireworksBurst()
        assertEquals(fwBefore + 1, vm.uiState.value.fireworkTrigger)
        assertEquals(confBefore + 1, vm.uiState.value.confettiBurstTrigger)

        vm.triggerConfettiExplosion()
        assertEquals(confBefore + 2, vm.uiState.value.confettiBurstTrigger)

        vm.replayCelebration()
        assertEquals(CelebrationStage.OPENING, vm.uiState.value.currentStage)
        assertTrue(vm.uiState.value.candlesLit)
        assertFalse(vm.uiState.value.candlesBlownCelebrated)
    }
}
