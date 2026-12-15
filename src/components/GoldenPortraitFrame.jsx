import React from "react";

export function GlowingGoldenNameText({
  text,
  className = "",
  darkBackground = false,
  fontSize = "clamp(1.75rem, 5vw, 2.3rem)"
}) {
  return (
    <span
      className={`golden-name-text ${darkBackground ? "golden-name-dark" : "golden-name-light"} ${className}`}
      style={{ fontSize }}
    >
      {text}
    </span>
  );
}

export function GoldenPortraitFrame({
  recipientName,
  maxWidth = 220,
  darkBackdrop = false
}) {
  return (
    <div
      className={`portrait-frame-outer ${darkBackdrop ? "portrait-frame-dark" : ""}`}
      style={{ maxWidth: `${maxWidth}px` }}
      data-testid="golden-portrait-frame"
    >
      <div className="portrait-frame-inner">
        <img
          src="/images/murshid_aniqa_portrait.png"
          alt={`Birthday portrait of ${recipientName}`}
          className="portrait-image"
          loading="eager"
          decoding="async"
        />
      </div>
    </div>
  );
}
