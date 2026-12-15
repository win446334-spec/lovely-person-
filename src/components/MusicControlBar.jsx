import React, { useState } from "react";
import { ChevronDown, ChevronUp, Music, Volume2, VolumeX } from "lucide-react";

export function MusicControlBar({
  isPlaying,
  isMuted,
  volume,
  onToggleMusic,
  onToggleMute,
  onVolumeChange
}) {
  const [volumeExpanded, setVolumeExpanded] = useState(false);

  return (
    <div className="music-bar-container">
      <div className="music-bar-card">
        <div className="music-bar-row">
          <button
            type="button"
            onClick={onToggleMusic}
            className={`music-toggle-btn ${isPlaying ? "music-on" : "music-off"}`}
            data-testid="music-play-pause-button"
            aria-label={isPlaying ? "Turn music off" : "Turn music on"}
          >
            {isPlaying ? <Music size={17} /> : <VolumeX size={17} />}
            <span>{isPlaying ? "Music ON" : "Music OFF"}</span>
          </button>

          <div className="music-info">
            <div className="music-title">Soft Piano Birthday</div>
            <div className="music-status-row">
              <div className={`eq-bars ${isPlaying && !isMuted ? "eq-active" : ""}`} aria-hidden="true">
                <span />
                <span />
                <span />
                <span />
                <span />
              </div>
              <span className="music-status-text">
                {!isPlaying
                  ? "Tap Music ON"
                  : isMuted
                    ? "Muted"
                    : `${Math.round(volume * 100)}%`}
              </span>
            </div>
          </div>

          <button
            type="button"
            onClick={onToggleMute}
            className={`icon-action-btn ${isMuted ? "is-muted" : ""}`}
            data-testid="music-mute-button"
            aria-label={isMuted ? "Unmute music" : "Mute music"}
          >
            {isMuted ? <VolumeX size={20} /> : <Volume2 size={20} />}
          </button>

          <button
            type="button"
            onClick={() => setVolumeExpanded((v) => !v)}
            className="icon-action-btn"
            data-testid="music-volume-expand-button"
            aria-label={volumeExpanded ? "Hide volume slider" : "Adjust volume"}
          >
            {volumeExpanded ? <ChevronDown size={20} /> : <ChevronUp size={20} />}
          </button>
        </div>

        {volumeExpanded && (
          <div className="music-volume-row">
            <span className="volume-label">Volume</span>
            <input
              type="range"
              min="0"
              max="1"
              step="0.01"
              value={isMuted ? 0 : volume}
              onChange={(e) => onVolumeChange(parseFloat(e.target.value))}
              className="volume-slider"
              aria-label="Birthday music volume"
              data-testid="music-volume-slider"
            />
            <span className="volume-percent">
              {Math.round((isMuted ? 0 : volume) * 100)}%
            </span>
          </div>
        )}
      </div>
    </div>
  );
}
