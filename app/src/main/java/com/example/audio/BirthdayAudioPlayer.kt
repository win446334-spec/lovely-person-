package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import android.os.Handler
import android.os.HandlerThread
import com.example.R

interface BirthdayAudioPlayer {
    fun startMusic(volume: Float, muted: Boolean)
    fun pauseMusic()
    fun resumeMusic(volume: Float, muted: Boolean)
    fun updateVolume(volume: Float, muted: Boolean)
    fun playBalloonPop(volume: Float, muted: Boolean)
    fun playCelebrationChime(volume: Float, muted: Boolean)
    fun release()
}

class AndroidBirthdayAudioPlayer(
    context: Context
) : BirthdayAudioPlayer {

    private val appContext = context.applicationContext
    private val audioThread = HandlerThread("BirthdayAudioThread").apply { start() }
    private val audioHandler = Handler(audioThread.looper)
    private val lock = Any()

    private var mediaPlayer: MediaPlayer? = null
    private var isPrepared = false
    private var isPreparing = false
    private var pendingStart = false
    private var released = false
    private var desiredVolume = 0.75f
    private var desiredMuted = false

    private var soundPool: SoundPool? = null
    private var popSoundId: Int = 0
    private var chimeSoundId: Int = 0
    @Volatile private var popLoaded = false
    @Volatile private var chimeLoaded = false

    init {
        audioHandler.post {
            initSoundPool()
            prepareMediaPlayerAsync()
        }
    }

    private fun initSoundPool() {
        synchronized(lock) {
            if (released) return
        }
        runCatching {
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            val pool = SoundPool.Builder()
                .setMaxStreams(4)
                .setAudioAttributes(attrs)
                .build()
                .apply {
                    setOnLoadCompleteListener { _, sampleId, status ->
                        if (status == 0) {
                            if (sampleId == popSoundId) popLoaded = true
                            if (sampleId == chimeSoundId) chimeLoaded = true
                        }
                    }
                    popSoundId = load(appContext, R.raw.balloon_pop, 1)
                    chimeSoundId = load(appContext, R.raw.celebration_chime, 1)
                }
            synchronized(lock) {
                if (released) {
                    pool.release()
                } else {
                    soundPool = pool
                }
            }
        }
    }

    private fun prepareMediaPlayerAsync() {
        synchronized(lock) {
            if (released || isPrepared || isPreparing) return
            isPreparing = true
        }
        runCatching {
            val afd = appContext.resources.openRawResourceFd(R.raw.birthday_celebration)
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                isLooping = true
                setOnPreparedListener { mp ->
                    synchronized(lock) {
                        isPreparing = false
                        if (released) {
                            runCatching { mp.release() }
                            return@setOnPreparedListener
                        }
                        isPrepared = true
                        runCatching { mp.isLooping = true }
                        val eff = if (desiredMuted) 0f else desiredVolume.coerceIn(0f, 1f)
                        runCatching { mp.setVolume(eff, eff) }
                        if (pendingStart) {
                            pendingStart = false
                            runCatching {
                                if (!mp.isPlaying) mp.start()
                            }
                        }
                    }
                }
                setOnErrorListener { mp, _, _ ->
                    synchronized(lock) {
                        isPreparing = false
                        isPrepared = false
                        pendingStart = false
                        runCatching { mp.release() }
                        if (mediaPlayer === mp) mediaPlayer = null
                    }
                    true
                }
                prepareAsync()
            }
            synchronized(lock) {
                if (released) {
                    runCatching { player.release() }
                } else {
                    mediaPlayer = player
                }
            }
        }.onFailure {
            synchronized(lock) { isPreparing = false }
        }
    }

    override fun startMusic(volume: Float, muted: Boolean) {
        synchronized(lock) {
            if (released) return
            desiredVolume = volume.coerceIn(0f, 1f)
            desiredMuted = muted
            pendingStart = true
        }
        audioHandler.post {
            synchronized(lock) {
                if (released || !pendingStart) return@post
                val eff = if (desiredMuted) 0f else desiredVolume
                val player = mediaPlayer
                if (player != null && isPrepared) {
                    pendingStart = false
                    runCatching {
                        player.isLooping = true
                        player.setVolume(eff, eff)
                        if (!player.isPlaying) {
                            player.start()
                        }
                    }
                } else if (!isPreparing) {
                    prepareMediaPlayerAsync()
                }
            }
        }
    }

    override fun pauseMusic() {
        synchronized(lock) {
            pendingStart = false
        }
        audioHandler.post {
            synchronized(lock) {
                val player = mediaPlayer ?: return@post
                if (isPrepared) {
                    runCatching {
                        if (player.isPlaying) {
                            player.pause()
                        }
                    }
                }
            }
        }
    }

    override fun resumeMusic(volume: Float, muted: Boolean) {
        startMusic(volume, muted)
    }

    override fun updateVolume(volume: Float, muted: Boolean) {
        synchronized(lock) {
            desiredVolume = volume.coerceIn(0f, 1f)
            desiredMuted = muted
        }
        audioHandler.post {
            synchronized(lock) {
                val eff = if (desiredMuted) 0f else desiredVolume
                val player = mediaPlayer
                if (player != null && isPrepared) {
                    runCatching { player.setVolume(eff, eff) }
                }
            }
        }
    }

    override fun playBalloonPop(volume: Float, muted: Boolean) {
        if (released || muted || volume <= 0.01f || !popLoaded) return
        audioHandler.post {
            val pool = synchronized(lock) { if (released) null else soundPool } ?: return@post
            runCatching {
                val v = (volume * 0.85f).coerceIn(0f, 1f)
                pool.play(popSoundId, v, v, 1, 0, 1.0f)
            }
        }
    }

    override fun playCelebrationChime(volume: Float, muted: Boolean) {
        if (released || muted || volume <= 0.01f || !chimeLoaded) return
        audioHandler.post {
            val pool = synchronized(lock) { if (released) null else soundPool } ?: return@post
            runCatching {
                val v = (volume * 0.8f).coerceIn(0f, 1f)
                pool.play(chimeSoundId, v, v, 1, 0, 1.0f)
            }
        }
    }

    override fun release() {
        synchronized(lock) {
            released = true
            pendingStart = false
        }
        audioHandler.post {
            synchronized(lock) {
                isPrepared = false
                isPreparing = false
                runCatching {
                    mediaPlayer?.let {
                        if (it.isPlaying) it.stop()
                        it.release()
                    }
                }
                mediaPlayer = null
                runCatching { soundPool?.release() }
                soundPool = null
            }
            audioThread.quitSafely()
        }
    }
}
