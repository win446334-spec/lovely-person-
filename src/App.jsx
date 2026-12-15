import React, { useEffect, useRef, useState } from "react";
import {
  ArrowRight,
  Cake,
  CheckCircle2,
  Flame,
  Gift,
  Hand,
  PartyPopper,
  RotateCcw,
  Sparkles,
  Wind
} from "lucide-react";
import { birthdayAudio } from "./audio/birthdayAudio.js";
import { BirthdayCake3D } from "./components/BirthdayCake3D.jsx";
import {
  ConfettiOverlay,
  FireworksCanvas,
  GlowingLightsArch,
  InteractiveBalloonsLayer,
  TwinklingStarsOverlay
} from "./components/CelebrationEffects.jsx";
import { GlowingGoldenNameText, GoldenPortraitFrame } from "./components/GoldenPortraitFrame.jsx";
import { MusicControlBar } from "./components/MusicControlBar.jsx";
import { SurprisePopupModal } from "./components/SurprisePopupModal.jsx";
import {
  BALLOON_POP_MESSAGES,
  BIRTHDAY_PERSON,
  SURPRISE_POPUPS
} from "./data/birthdayContent.js";

const STAGES = {
  OPENING: "opening",
  CAKE: "cake",
  SURPRISES: "surprises",
  FINALE: "finale"
};

export default function App() {
  const [stage, setStage] = useState(STAGES.OPENING);
  const [candlesLit, setCandlesLit] = useState(true);
  const [candlesBlownCelebrated, setCandlesBlownCelebrated] = useState(false);
  const [confettiTrigger, setConfettiTrigger] = useState(0);
  const [fireworkTrigger, setFireworkTrigger] = useState(0);
  const [poppedBalloonCount, setPoppedBalloonCount] = useState(0);
  const [balloonMessage, setBalloonMessage] = useState(null);
  const [activePopup, setActivePopup] = useState(null);
  const [revealedPopupIds, setRevealedPopupIds] = useState([]);
  const [isMusicPlaying, setIsMusicPlaying] = useState(false);
  const [isMusicMuted, setIsMusicMuted] = useState(false);
  const [musicVolume, setMusicVolume] = useState(0.75);

  const balloonTimerRef = useRef(null);
  const mainScrollRef = useRef(null);

  useEffect(() => {
    return () => {
      if (balloonTimerRef.current) clearTimeout(balloonTimerRef.current);
      birthdayAudio.release();
    };
  }, []);

  useEffect(() => {
    if (mainScrollRef.current) {
      mainScrollRef.current.scrollTo({ top: 0, behavior: "smooth" });
    }
    window.scrollTo({ top: 0, behavior: "smooth" });
  }, [stage]);

  const navigateToStage = (nextStage) => {
    if (nextStage === STAGES.FINALE && stage !== STAGES.FINALE) {
      birthdayAudio.playChime(musicVolume, isMusicMuted);
      setFireworkTrigger((t) => t + 1);
    }
    if (nextStage === STAGES.CAKE || nextStage === STAGES.FINALE) {
      setConfettiTrigger((t) => t + 1);
    }
    setStage(nextStage);
  };

  const handleOpenSurprise = async () => {
    const started = await birthdayAudio.startMusic(musicVolume, isMusicMuted);
    birthdayAudio.playChime(musicVolume, isMusicMuted);
    setIsMusicPlaying(started);
    setConfettiTrigger((t) => t + 1);
    setStage(STAGES.CAKE);
  };

  const handleBlowCandles = () => {
    if (!candlesLit) return;
    birthdayAudio.playChime(musicVolume, isMusicMuted);
    setCandlesLit(false);
    setCandlesBlownCelebrated(true);
    setConfettiTrigger((t) => t + 1);
  };

  const handleRelightCandles = () => {
    setCandlesLit(true);
    setCandlesBlownCelebrated(false);
  };

  const handleBalloonPopped = (balloonIdx) => {
    birthdayAudio.playBalloonPop(musicVolume, isMusicMuted);
    const msgIndex = (balloonIdx + poppedBalloonCount) % BALLOON_POP_MESSAGES.length;
    setPoppedBalloonCount((c) => c + 1);
    setBalloonMessage(BALLOON_POP_MESSAGES[msgIndex]);
    setConfettiTrigger((t) => t + 1);
    if (balloonTimerRef.current) clearTimeout(balloonTimerRef.current);
    balloonTimerRef.current = setTimeout(() => {
      setBalloonMessage(null);
    }, 3000);
  };

  const handleShowPopup = (popupId) => {
    const found = SURPRISE_POPUPS.find((p) => p.id === popupId);
    if (!found) return;
    birthdayAudio.playChime(musicVolume, isMusicMuted);
    setActivePopup(found);
    setRevealedPopupIds((prev) => (prev.includes(found.id) ? prev : [...prev, found.id]));
    setConfettiTrigger((t) => t + 1);
  };

  const handleShowNextPopup = () => {
    const unseen = SURPRISE_POPUPS.find((p) => !revealedPopupIds.includes(p.id));
    const next = unseen || SURPRISE_POPUPS[revealedPopupIds.length % SURPRISE_POPUPS.length];
    handleShowPopup(next.id);
  };

  const handleTriggerConfetti = () => {
    setConfettiTrigger((t) => t + 1);
  };

  const handleLaunchFireworks = () => {
    birthdayAudio.playChime(musicVolume, isMusicMuted);
    setFireworkTrigger((t) => t + 1);
    setConfettiTrigger((t) => t + 1);
  };

  const handleReplay = () => {
    setCandlesLit(true);
    setCandlesBlownCelebrated(false);
    setActivePopup(null);
    setBalloonMessage(null);
    setConfettiTrigger((t) => t + 1);
    setStage(STAGES.OPENING);
  };

  const handleToggleMusic = async () => {
    if (isMusicPlaying) {
      birthdayAudio.pauseMusic();
      setIsMusicPlaying(false);
    } else {
      const started = await birthdayAudio.startMusic(musicVolume, isMusicMuted);
      setIsMusicPlaying(started);
    }
  };

  const handleToggleMute = () => {
    const nextMuted = !isMusicMuted;
    birthdayAudio.updateVolume(musicVolume, nextMuted);
    setIsMusicMuted(nextMuted);
  };

  const handleVolumeChange = (nextVol) => {
    const clamped = Math.max(0, Math.min(1, nextVol));
    const nextMuted = clamped <= 0.01;
    birthdayAudio.updateVolume(clamped, nextMuted);
    setMusicVolume(clamped);
    setIsMusicMuted(nextMuted);
  };

  const isFinale = stage === STAGES.FINALE;

  return (
    <div className={`app-shell ${isFinale ? "theme-finale" : "theme-pastel"}`}>
      {!isFinale && (
        <div className="backdrop-layer" aria-hidden="true">
          <img
            src="/images/celebration_backdrop.jpg"
            alt=""
            className="backdrop-photo"
          />
          <div className="backdrop-gradient" />
          <TwinklingStarsOverlay darkBackdrop={false} />
        </div>
      )}

      {stage === STAGES.OPENING && (
        <InteractiveBalloonsLayer
          onBalloonPopped={handleBalloonPopped}
          balloonCount={7}
          interactive={false}
        />
      )}

      {isFinale && (
        <div className="finale-bg-layer" aria-hidden="true">
          <TwinklingStarsOverlay darkBackdrop={true} />
          <FireworksCanvas burstTrigger={fireworkTrigger} />
          <InteractiveBalloonsLayer
            onBalloonPopped={handleBalloonPopped}
            balloonCount={6}
            interactive={false}
          />
        </div>
      )}

      {stage !== STAGES.OPENING && (
        <header className="top-nav-header">
          <div className="brand-row">
            <Sparkles size={19} className={isFinale ? "icon-gold" : "icon-rose"} />
            <span className={`brand-title ${isFinale ? "text-pearl" : "text-plum"}`}>
              Birthday Magic Surprise
            </span>
          </div>

          <nav className={`pill-nav ${isFinale ? "pill-nav-dark" : "pill-nav-light"}`} aria-label="Birthday sections">
            <button
              type="button"
              onClick={() => navigateToStage(STAGES.CAKE)}
              className={`pill-tab ${stage === STAGES.CAKE ? "pill-tab-active" : ""}`}
              data-testid="nav-tab-cake"
            >
              <Cake size={16} />
              <span>Cake</span>
            </button>
            <button
              type="button"
              onClick={() => navigateToStage(STAGES.SURPRISES)}
              className={`pill-tab ${stage === STAGES.SURPRISES ? "pill-tab-active" : ""}`}
              data-testid="nav-tab-surprises"
            >
              <Gift size={16} />
              <span>Surprises</span>
            </button>
            <button
              type="button"
              onClick={() => navigateToStage(STAGES.FINALE)}
              className={`pill-tab ${stage === STAGES.FINALE ? "pill-tab-active" : ""}`}
              data-testid="nav-tab-finale"
            >
              <PartyPopper size={16} />
              <span>Finale</span>
            </button>
          </nav>
        </header>
      )}

      <main ref={mainScrollRef} className="main-stage-area">
        {stage === STAGES.OPENING && (
          <section className="opening-container" data-testid="opening-screen">
            <div className="opening-grid">
              <div className="opening-text-col">
                <div className="hero-pill">
                  <Sparkles size={15} className="icon-gold" />
                  <span>Birthday Magic Surprise 🎂</span>
                </div>

                <h1 className="hero-greeting">{BIRTHDAY_PERSON.greetingTitle}</h1>

                <div className="hero-name-wrap">
                  <GlowingGoldenNameText
                    text={`${BIRTHDAY_PERSON.name}! 🎂❤️`}
                    darkBackground={false}
                    fontSize="clamp(1.9rem, 6vw, 2.5rem)"
                  />
                </div>

                <p className="hero-blessing">{BIRTHDAY_PERSON.personalMessage}</p>

                <div className="opening-portrait-mobile">
                  <GoldenPortraitFrame recipientName={BIRTHDAY_PERSON.name} maxWidth={205} />
                </div>

                <button
                  type="button"
                  onClick={handleOpenSurprise}
                  className="btn-open-surprise"
                  data-testid="open-surprise-button"
                >
                  Open Your Birthday Surprise 🎁
                </button>

                <div className="opening-cake-mobile">
                  <BirthdayCake3D recipientName={BIRTHDAY_PERSON.name} candlesLit={true} compact />
                </div>
              </div>

              <div className="opening-visual-col-desktop">
                <GoldenPortraitFrame recipientName={BIRTHDAY_PERSON.name} maxWidth={255} />
                <BirthdayCake3D
                  recipientName={BIRTHDAY_PERSON.name}
                  candlesLit={true}
                  compact
                  showNameBanner={false}
                />
              </div>
            </div>
          </section>
        )}

        {stage === STAGES.CAKE && (
          <section className="stage-container" data-testid="cake-screen">
            <div className="two-col-grid">
              <div className="glass-card cake-card">
                <span className="card-kicker">{BIRTHDAY_PERSON.greetingTitle}</span>
                <div className="card-name-wrap">
                  <GlowingGoldenNameText
                    text={`${BIRTHDAY_PERSON.name}! 🎂❤️`}
                    fontSize="clamp(1.65rem, 5vw, 2.05rem)"
                  />
                </div>

                <BirthdayCake3D recipientName={BIRTHDAY_PERSON.name} candlesLit={candlesLit} />

                {candlesBlownCelebrated && (
                  <div className="candles-blown-banner" data-testid="candles-blown-banner">
                    🎉 Woohoo! All candles blown out — may every prayer & wish come true! ✨
                  </div>
                )}

                {candlesLit ? (
                  <button
                    type="button"
                    onClick={handleBlowCandles}
                    className="btn-primary-gradient"
                    data-testid="blow-candles-button"
                  >
                    <Wind size={19} />
                    <span>Blow the Candles</span>
                  </button>
                ) : (
                  <div className="dual-btn-row">
                    <button
                      type="button"
                      onClick={handleRelightCandles}
                      className="btn-outline"
                      data-testid="relight-candles-button"
                    >
                      <Flame size={18} className="icon-rose" />
                      <span>Relight</span>
                    </button>
                    <button
                      type="button"
                      onClick={handleTriggerConfetti}
                      className="btn-gold"
                      data-testid="confetti-burst-button"
                    >
                      <Sparkles size={18} />
                      <span>Confetti 🎊</span>
                    </button>
                  </div>
                )}
              </div>

              <div className="side-col">
                <GoldenPortraitFrame recipientName={BIRTHDAY_PERSON.name} maxWidth={220} />

                <div className="blessing-card">
                  <div className="blessing-banner">
                    <img
                      src="/images/gift_ribbon_banner.jpg"
                      alt="Birthday ribbon banner"
                      className="blessing-banner-img"
                    />
                    <div className="blessing-badge">
                      <Cake size={15} className="icon-rose" />
                      <span>Personal Birthday Blessing</span>
                    </div>
                  </div>

                  <div className="blessing-body">
                    <h2 className="blessing-script">
                      {BIRTHDAY_PERSON.greetingTitle} {BIRTHDAY_PERSON.name}! 🎂❤️
                    </h2>
                    <p className="blessing-text">{BIRTHDAY_PERSON.personalMessage}</p>
                    <p className="blessing-sender">— {BIRTHDAY_PERSON.senderName}</p>
                  </div>
                </div>

                <button
                  type="button"
                  onClick={() => navigateToStage(STAGES.SURPRISES)}
                  className="btn-rose"
                  data-testid="go-to-surprises-button"
                >
                  <span>Pop Balloons & Open Surprises 🎈</span>
                  <ArrowRight size={19} />
                </button>
              </div>
            </div>
          </section>
        )}

        {stage === STAGES.SURPRISES && (
          <section className="stage-container" data-testid="surprises-screen">
            <div className="two-col-grid">
              <div className="glass-card">
                <div className="card-header-row">
                  <div>
                    <h2 className="section-title">Pop the Balloons 🎈</h2>
                    <p className="section-subtitle">Tap any floating balloon for a surprise wish!</p>
                  </div>
                  <div className="pop-counter" data-testid="balloon-pop-counter">
                    Popped: {poppedBalloonCount}
                  </div>
                </div>

                <div className="balloon-arena">
                  <InteractiveBalloonsLayer
                    onBalloonPopped={handleBalloonPopped}
                    balloonCount={9}
                    interactive={true}
                  />
                  <div className="arena-hint">
                    <Hand size={15} />
                    <span>Tap a balloon!</span>
                  </div>
                  {balloonMessage && (
                    <div className="balloon-toast" data-testid="balloon-surprise-message">
                      {balloonMessage}
                    </div>
                  )}
                </div>

                <button
                  type="button"
                  onClick={handleTriggerConfetti}
                  className="btn-gold full-width"
                  data-testid="confetti-shower-button"
                >
                  <Sparkles size={18} />
                  <span>Launch Confetti Shower 🎊</span>
                </button>
              </div>

              <div className="side-col">
                <div className="glass-card">
                  <h2 className="section-title">Surprise Popups 🎁</h2>
                  <p className="section-subtitle">
                    Open all 5 magical birthday wishes ({revealedPopupIds.length}/5 opened)
                  </p>

                  <button
                    type="button"
                    onClick={handleShowNextPopup}
                    className="btn-royal full-width"
                    data-testid="reveal-next-surprise-button"
                  >
                    <Gift size={19} />
                    <span>Open Surprise Popup ✨</span>
                  </button>

                  <div className="popup-tiles-list">
                    {SURPRISE_POPUPS.map((popup) => {
                      const isRevealed = revealedPopupIds.includes(popup.id);
                      return (
                        <button
                          key={popup.id}
                          type="button"
                          onClick={() => handleShowPopup(popup.id)}
                          className={`popup-tile ${isRevealed ? "popup-tile-opened" : ""}`}
                          data-testid={`surprise-tile-${popup.id}`}
                        >
                          <span className={`tile-icon-circle ${isRevealed ? "tile-icon-opened" : ""}`}>
                            {isRevealed ? <CheckCircle2 size={20} /> : <Gift size={20} />}
                          </span>
                          <span className="tile-text-col">
                            <span className="tile-title">{popup.message}</span>
                            <span className="tile-sub">
                              {isRevealed
                                ? "Opened • Tap to view again"
                                : `Tap to open ${popup.badge}`}
                            </span>
                          </span>
                        </button>
                      );
                    })}
                  </div>
                </div>

                <button
                  type="button"
                  onClick={() => navigateToStage(STAGES.FINALE)}
                  className="btn-primary-gradient"
                  data-testid="go-to-finale-button"
                >
                  <span>Reveal Final Surprise 🎆</span>
                  <ArrowRight size={19} />
                </button>
              </div>
            </div>
          </section>
        )}

        {stage === STAGES.FINALE && (
          <section className="finale-container" data-testid="finale-screen">
            <GlowingLightsArch />

            <div className="finale-inner">
              <GoldenPortraitFrame
                recipientName={BIRTHDAY_PERSON.name}
                maxWidth={210}
                darkBackdrop={true}
              />

              <div className="finale-card" data-testid="finale-banner-card">
                <div className="finale-pill">
                  <Sparkles size={15} />
                  <span>Grand Birthday Finale</span>
                </div>

                <h2 className="finale-title" data-testid="finale-happy-birthday-text">
                  {BIRTHDAY_PERSON.greetingTitle.toUpperCase()}! 🎂❤️
                </h2>

                <div className="finale-name-wrap">
                  <GlowingGoldenNameText
                    text={BIRTHDAY_PERSON.name}
                    darkBackground={true}
                    fontSize="clamp(1.85rem, 5.5vw, 2.25rem)"
                  />
                </div>

                <p className="finale-message">{BIRTHDAY_PERSON.personalMessage}</p>
                <p className="finale-sender">— {BIRTHDAY_PERSON.senderName} 💖</p>
              </div>

              <button
                type="button"
                onClick={handleLaunchFireworks}
                className="btn-champagne full-width"
                data-testid="launch-fireworks-button"
              >
                <PartyPopper size={19} />
                <span>Launch More Golden Fireworks 🎆</span>
              </button>

              <div className="dual-btn-row">
                <button
                  type="button"
                  onClick={() => navigateToStage(STAGES.CAKE)}
                  className="btn-dark-outline"
                  data-testid="finale-back-to-cake-button"
                >
                  <Cake size={18} className="icon-pastel-pink" />
                  <span>Cake</span>
                </button>
                <button
                  type="button"
                  onClick={handleReplay}
                  className="btn-dark-outline"
                  data-testid="replay-celebration-button"
                >
                  <RotateCcw size={18} className="icon-gold" />
                  <span>Replay</span>
                </button>
              </div>
            </div>
          </section>
        )}
      </main>

      <MusicControlBar
        isPlaying={isMusicPlaying}
        isMuted={isMusicMuted}
        volume={musicVolume}
        onToggleMusic={handleToggleMusic}
        onToggleMute={handleToggleMute}
        onVolumeChange={handleVolumeChange}
      />

      <ConfettiOverlay burstTrigger={confettiTrigger} />

      <SurprisePopupModal
        popup={activePopup}
        recipientName={BIRTHDAY_PERSON.name}
        onNextSurprise={handleShowNextPopup}
        onDismiss={() => setActivePopup(null)}
      />
    </div>
  );
}
