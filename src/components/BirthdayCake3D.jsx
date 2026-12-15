import React, { useEffect, useState } from "react";

const CANDLE_SPECS = [
  { x: 116, yOffset: 3, color: "#EC407A", stripe: "#FFE082", delay: "0s" },
  { x: 138, yOffset: 5, color: "#8E24AA", stripe: "#FFFFFF", delay: "0.22s" },
  { x: 160, yOffset: 6, color: "#D4AF37", stripe: "#FFFFFF", delay: "0.41s" },
  { x: 182, yOffset: 5, color: "#EC407A", stripe: "#CE93D8", delay: "0.15s" },
  { x: 204, yOffset: 3, color: "#8E24AA", stripe: "#FFE082", delay: "0.33s" }
];

export function BirthdayCake3D({
  recipientName,
  candlesLit,
  compact = false,
  showNameBanner = true
}) {
  const [showSmoke, setShowSmoke] = useState(false);

  useEffect(() => {
    if (!candlesLit) {
      setShowSmoke(true);
      const timer = setTimeout(() => setShowSmoke(false), 1700);
      return () => clearTimeout(timer);
    }
    setShowSmoke(false);
    return undefined;
  }, [candlesLit]);

  return (
    <div
      className={`cake-stage-wrapper ${compact ? "cake-compact" : ""}`}
      data-testid="birthday-cake-3d"
    >
      {!candlesLit && (
        <div className="wish-banner" data-testid="make-a-wish-badge">
          ✨ Make a Wish! ✨
        </div>
      )}

      <svg
        viewBox="0 0 320 280"
        className="cake-svg"
        role="img"
        aria-label={`Three-tier birthday cake for ${recipientName} with glowing candles`}
      >
        <defs>
          <linearGradient id="goldStem" x1="0" y1="0" x2="1" y2="0">
            <stop offset="0%" stopColor="#C49A2C" />
            <stop offset="35%" stopColor="#FFE082" />
            <stop offset="65%" stopColor="#D4AF37" />
            <stop offset="100%" stopColor="#9E7714" />
          </linearGradient>
          <linearGradient id="goldPlate" x1="0" y1="0" x2="1" y2="0.4">
            <stop offset="0%" stopColor="#FFFFFF" />
            <stop offset="50%" stopColor="#FFE082" />
            <stop offset="100%" stopColor="#D4AF37" />
          </linearGradient>
          <linearGradient id="tier1Body" x1="0" y1="0" x2="1" y2="0">
            <stop offset="0%" stopColor="#B478D4" />
            <stop offset="32%" stopColor="#E3C2FA" />
            <stop offset="66%" stopColor="#CE93D8" />
            <stop offset="100%" stopColor="#9C59C4" />
          </linearGradient>
          <linearGradient id="tier2Body" x1="0" y1="0" x2="1" y2="0">
            <stop offset="0%" stopColor="#EB8BB0" />
            <stop offset="34%" stopColor="#FFD8E6" />
            <stop offset="68%" stopColor="#F8BBD0" />
            <stop offset="100%" stopColor="#D86B95" />
          </linearGradient>
          <linearGradient id="tier3Body" x1="0" y1="0" x2="1" y2="0">
            <stop offset="0%" stopColor="#EEDCC8" />
            <stop offset="36%" stopColor="#FFFFFF" />
            <stop offset="70%" stopColor="#FFFBF7" />
            <stop offset="100%" stopColor="#E3C9B2" />
          </linearGradient>
          <linearGradient id="goldRibbon" x1="0" y1="0" x2="1" y2="0">
            <stop offset="0%" stopColor="#D4AF37" />
            <stop offset="50%" stopColor="#FFE082" />
            <stop offset="100%" stopColor="#D4AF37" />
          </linearGradient>
          <radialGradient id="flameGlow" cx="50%" cy="50%" r="50%">
            <stop offset="0%" stopColor="rgba(255, 224, 130, 0.72)" />
            <stop offset="50%" stopColor="rgba(255, 152, 0, 0.28)" />
            <stop offset="100%" stopColor="rgba(255, 152, 0, 0)" />
          </radialGradient>
        </defs>

        {/* Pedestal shadow */}
        <ellipse cx="160" cy="256" rx="112" ry="12" fill="rgba(74, 21, 75, 0.16)" />

        {/* Pedestal stem & foot */}
        <rect x="138" y="232" width="44" height="22" fill="url(#goldStem)" />
        <ellipse cx="160" cy="253" rx="52" ry="8" fill="url(#goldPlate)" />

        {/* Pedestal plate */}
        <ellipse cx="160" cy="233" rx="115" ry="14" fill="#B38824" />
        <ellipse cx="160" cy="229" rx="115" ry="14" fill="url(#goldPlate)" />

        {/* Tier 1: Lavender Purple */}
        <ellipse cx="160" cy="227" rx="96" ry="12" fill="url(#tier1Body)" />
        <rect x="64" y="172" width="192" height="55" fill="url(#tier1Body)" />
        <ellipse cx="160" cy="172" rx="96" ry="11" fill="#EFDDFD" stroke="rgba(255,224,130,0.55)" strokeWidth="1.5" />
        <path
          d="M64 176 Q80 198 96 177 Q112 192 128 177 Q144 200 160 177 Q176 192 192 177 Q208 198 224 177 Q240 192 256 176 L256 172 Q160 185 64 172 Z"
          fill="rgba(255,255,255,0.92)"
        />
        {[0, 1, 2, 3, 4, 5, 6, 7, 8, 9].map((p) => {
          const t = p / 9;
          const px = 72 + 176 * t;
          const py = 228 + Math.sin(t * Math.PI) * 7;
          return <circle key={`p1-${p}`} cx={px} cy={py} r="3.4" fill="#FFE082" />;
        })}

        {/* Tier 2: Pastel Blush Pink */}
        <ellipse cx="160" cy="174" rx="74" ry="10" fill="url(#tier2Body)" />
        <rect x="86" y="126" width="148" height="48" fill="url(#tier2Body)" />
        <ellipse cx="160" cy="126" rx="74" ry="9" fill="#FFEBF2" stroke="rgba(255,255,255,0.65)" strokeWidth="1.5" />
        <path
          d="M86 129 Q98 147 111 130 Q123 142 135 130 Q148 148 160 130 Q172 142 185 130 Q197 147 210 130 Q222 142 234 129 L234 126 Q160 137 86 126 Z"
          fill="rgba(255,224,130,0.92)"
        />
        {[0, 1, 2, 3, 4, 5, 6, 7].map((p) => {
          const t = p / 7;
          const px = 94 + 132 * t;
          const py = 175 + Math.sin(t * Math.PI) * 6;
          return <circle key={`p2-${p}`} cx={px} cy={py} r="3.2" fill="#FFFFFF" />;
        })}

        {/* Tier 3: Ivory White + Gold Ribbon */}
        <ellipse cx="160" cy="128" rx="54" ry="8" fill="url(#tier3Body)" />
        <rect x="106" y="86" width="108" height="42" fill="url(#tier3Body)" />
        <ellipse cx="160" cy="86" rx="54" ry="7.5" fill="#FFFFFF" stroke="rgba(212,175,55,0.6)" strokeWidth="1.5" />
        <path
          d="M106 89 Q115 103 124 90 Q133 99 142 90 Q151 104 160 90 Q169 99 178 90 Q187 103 196 90 Q205 99 214 89 L214 86 Q160 95 106 86 Z"
          fill="rgba(248,187,208,0.94)"
        />
        <rect x="106" y="121" width="108" height="7" rx="3.5" fill="url(#goldRibbon)" />
        {[0, 1, 2, 3, 4, 5].map((p) => {
          const t = p / 5;
          const px = 113 + 94 * t;
          const py = 129 + Math.sin(t * Math.PI) * 5;
          return <circle key={`p3-${p}`} cx={px} cy={py} r="2.8" fill="#D4AF37" />;
        })}

        {/* 5 Candles */}
        {CANDLE_SPECS.map((candle, idx) => {
          const topY = 51 + candle.yOffset;
          const wickY = topY - 7;
          return (
            <g key={idx}>
              <rect
                x={candle.x - 4}
                y={topY}
                width="8"
                height="36"
                rx="3"
                fill={candle.color}
                stroke="rgba(255,255,255,0.65)"
                strokeWidth="0.8"
              />
              <line
                x1={candle.x - 3}
                y1={topY + 10}
                x2={candle.x + 3}
                y2={topY + 6}
                stroke={candle.stripe}
                strokeWidth="2"
                strokeLinecap="round"
              />
              <line
                x1={candle.x - 3}
                y1={topY + 20}
                x2={candle.x + 3}
                y2={topY + 16}
                stroke={candle.stripe}
                strokeWidth="2"
                strokeLinecap="round"
              />
              <line
                x1={candle.x - 3}
                y1={topY + 30}
                x2={candle.x + 3}
                y2={topY + 26}
                stroke={candle.stripe}
                strokeWidth="2"
                strokeLinecap="round"
              />
              <line
                x1={candle.x}
                y1={topY}
                x2={candle.x}
                y2={wickY}
                stroke="#4A154B"
                strokeWidth="1.8"
                strokeLinecap="round"
              />

              {candlesLit ? (
                <g
                  className="candle-flame-group"
                  style={{
                    transformOrigin: `${candle.x}px ${wickY}px`,
                    animationDelay: candle.delay
                  }}
                >
                  <circle cx={candle.x} cy={wickY - 10} r="17" fill="url(#flameGlow)" />
                  <path
                    d={`M ${candle.x} ${wickY} C ${candle.x - 7} ${wickY - 7}, ${candle.x - 4} ${wickY - 17}, ${candle.x} ${wickY - 21} C ${candle.x + 4} ${wickY - 17}, ${candle.x + 7} ${wickY - 7}, ${candle.x} ${wickY} Z`}
                    fill="#FF9800"
                  />
                  <path
                    d={`M ${candle.x} ${wickY - 2} C ${candle.x - 3.5} ${wickY - 7}, ${candle.x - 2} ${wickY - 13}, ${candle.x} ${wickY - 15.5} C ${candle.x + 2} ${wickY - 13}, ${candle.x + 3.5} ${wickY - 7}, ${candle.x} ${wickY - 2} Z`}
                    fill="#FFF59D"
                  />
                </g>
              ) : (
                showSmoke && (
                  <g className="candle-smoke" style={{ animationDelay: `${idx * 0.06}s` }}>
                    <circle cx={candle.x + 2} cy={wickY - 8} r="4.5" fill="rgba(220, 211, 230, 0.72)" />
                    <circle cx={candle.x - 2} cy={wickY - 16} r="3.2" fill="rgba(255, 255, 255, 0.65)" />
                  </g>
                )
              )}
            </g>
          );
        })}
      </svg>

      {showNameBanner && (
        <div className="cake-name-plaque" data-testid="cake-name-plaque">
          {recipientName}
        </div>
      )}
    </div>
  );
}
