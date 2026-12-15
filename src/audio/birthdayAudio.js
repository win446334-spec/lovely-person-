const MUSIC_SRC = "/audio/birthday_celebration.wav";
const CHIME_SRC = "/audio/celebration_chime.wav";
const POP_SRC = "/audio/balloon_pop.wav";

class WebBirthdayAudioManager {
  constructor() {
    this.bgAudio = null;
    this.chimeAudio = null;
    this.popAudio = null;
    this.volume = 0.75;
    this.muted = false;
  }

  _ensureBgAudio() {
    if (typeof window === "undefined") return null;
    if (!this.bgAudio) {
      const audio = new Audio(MUSIC_SRC);
      audio.loop = true;
      audio.preload = "auto";
      audio.playsInline = true;
      this.bgAudio = audio;
    }
    return this.bgAudio;
  }

  _applyVolume() {
    if (this.bgAudio) {
      const effective = this.muted ? 0 : this.volume;
      this.bgAudio.muted = this.muted;
      this.bgAudio.volume = Math.max(0, Math.min(1, effective));
    }
  }

  async startMusic(volume = this.volume, muted = this.muted) {
    this.volume = Math.max(0, Math.min(1, volume));
    this.muted = muted;
    const audio = this._ensureBgAudio();
    if (!audio) return false;
    this._applyVolume();
    try {
      const playPromise = audio.play();
      if (playPromise && typeof playPromise.then === "function") {
        await playPromise;
      }
      return true;
    } catch {
      return false;
    }
  }

  pauseMusic() {
    if (this.bgAudio && !this.bgAudio.paused) {
      this.bgAudio.pause();
    }
  }

  updateVolume(volume, muted) {
    this.volume = Math.max(0, Math.min(1, volume));
    this.muted = muted;
    this._applyVolume();
  }

  playChime(volume = this.volume, muted = this.muted) {
    if (typeof window === "undefined" || muted || volume <= 0.01) return;
    try {
      if (!this.chimeAudio) {
        this.chimeAudio = new Audio(CHIME_SRC);
        this.chimeAudio.preload = "auto";
      }
      this.chimeAudio.currentTime = 0;
      this.chimeAudio.volume = Math.max(0, Math.min(1, volume * 0.8));
      const p = this.chimeAudio.play();
      if (p && typeof p.catch === "function") p.catch(() => {});
    } catch {
      // Ignore autoplay restriction errors gracefully
    }
  }

  playBalloonPop(volume = this.volume, muted = this.muted) {
    if (typeof window === "undefined" || muted || volume <= 0.01) return;
    try {
      if (!this.popAudio) {
        this.popAudio = new Audio(POP_SRC);
        this.popAudio.preload = "auto";
      }
      this.popAudio.currentTime = 0;
      this.popAudio.volume = Math.max(0, Math.min(1, volume * 0.85));
      const p = this.popAudio.play();
      if (p && typeof p.catch === "function") p.catch(() => {});
    } catch {
      // Ignore playback errors gracefully
    }
  }

  release() {
    if (this.bgAudio) {
      this.bgAudio.pause();
      this.bgAudio.src = "";
      this.bgAudio = null;
    }
    this.chimeAudio = null;
    this.popAudio = null;
  }
}

export const birthdayAudio = new WebBirthdayAudioManager();
