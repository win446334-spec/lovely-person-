import React, { useEffect, useMemo, useRef, useState } from "react";

const STAR_SPECS = Array.from({ length: 18 }, (_, i) => ({
  id: i,
  left: `${8 + ((i * 53) % 86)}%`,
  top: `${6 + ((i * 37) % 84)}%`,
  size: 10 + (i % 4) * 4,
  delay: `${(i % 6) * 0.6}s`,
  duration: `${2.8 + (i % 4) * 0.6}s`
}));

export function TwinklingStarsOverlay({ darkBackdrop = false }) {
  return (
    <div className="stars-overlay" aria-hidden="true">
      {STAR_SPECS.map((s) => (
        <span
          key={s.id}
          className={`twinkle-star ${darkBackdrop ? "star-dark" : "star-light"}`}
          style={{
            left: s.left,
            top: s.top,
            width: `${s.size}px`,
            height: `${s.size}px`,
            animationDelay: s.delay,
            animationDuration: s.duration
          }}
        >
          ✦
        </span>
      ))}
    </div>
  );
}

const BALLOON_PALETTE = [
  { body: "#EC407A", highlight: "#F8BBD0" },
  { body: "#8E24AA", highlight: "#CE93D8" },
  { body: "#D4AF37", highlight: "#FFE082" },
  { body: "#F48FB1", highlight: "#FFFFFF" },
  { body: "#AB47BC", highlight: "#E1BEE7" },
  { body: "#FFB300", highlight: "#FFE082" }
];

export function InteractiveBalloonsLayer({
  onBalloonPopped,
  balloonCount = 7,
  interactive = true
}) {
  const balloons = useMemo(
    () =>
      Array.from({ length: balloonCount }, (_, idx) => {
        const colors = BALLOON_PALETTE[idx % BALLOON_PALETTE.length];
        return {
          id: idx,
          leftPercent: 8 + ((idx * 13 + 7) % 82),
          durationSec: 10 + (idx % 4) * 2.2,
          delaySec: -(idx * 1.9),
          scale: 0.88 + (idx % 3) * 0.1,
          body: colors.body,
          highlight: colors.highlight
        };
      }),
    [balloonCount]
  );

  const [poppedIds, setPoppedIds] = useState({});

  const handlePop = (id) => {
    if (!interactive || poppedIds[id]) return;
    setPoppedIds((prev) => ({ ...prev, [id]: true }));
    onBalloonPopped?.(id);
    setTimeout(() => {
      setPoppedIds((prev) => {
        const next = { ...prev };
        delete next[id];
        return next;
      });
    }, 650);
  };

  return (
    <div
      className={`balloons-layer ${interactive ? "balloons-interactive" : "balloons-decorative"}`}
      aria-hidden={!interactive}
      data-testid="interactive-balloons-layer"
    >
      {balloons.map((b) => {
        const isPopping = Boolean(poppedIds[b.id]);
        return (
          <button
            key={b.id}
            type="button"
            disabled={!interactive}
            onClick={() => handlePop(b.id)}
            aria-label={interactive ? `Pop birthday balloon ${b.id + 1}` : undefined}
            tabIndex={interactive ? 0 : -1}
            className={`floating-balloon ${isPopping ? "balloon-popping" : ""}`}
            style={{
              left: `${b.leftPercent}%`,
              animationDuration: `${b.durationSec}s`,
              animationDelay: `${b.delaySec}s`,
              transform: `scale(${b.scale})`
            }}
          >
            {isPopping ? (
              <span className="balloon-burst-ring" style={{ borderColor: b.body }}>
                ✨
              </span>
            ) : (
              <svg viewBox="0 0 60 110" className="balloon-svg">
                <path
                  d="M30 68 Q22 82 35 94 Q26 102 30 109"
                  fill="none"
                  stroke="rgba(255,255,255,0.85)"
                  strokeWidth="2"
                  strokeLinecap="round"
                />
                <polygon points="26,69 34,69 30,63" fill={b.body} />
                <ellipse cx="30" cy="34" rx="22" ry="29" fill={b.body} />
                <ellipse cx="25" cy="27" rx="14" ry="19" fill={b.highlight} opacity="0.42" />
                <ellipse cx="21" cy="21" rx="4.5" ry="7" fill="#FFFFFF" opacity="0.62" />
              </svg>
            )}
          </button>
        );
      })}
    </div>
  );
}

const CONFETTI_COLORS = [
  "#EC407A",
  "#F8BBD0",
  "#8E24AA",
  "#CE93D8",
  "#D4AF37",
  "#FFE082",
  "#FFFFFF",
  "#80CBC4",
  "#FF8A80",
  "#90CAF9"
];

export function ConfettiOverlay({ burstTrigger }) {
  const canvasRef = useRef(null);
  const particlesRef = useRef([]);
  const rafRef = useRef(null);
  const lastTriggerRef = useRef(0);

  useEffect(() => {
    if (!burstTrigger || burstTrigger === lastTriggerRef.current) return;
    lastTriggerRef.current = burstTrigger;

    const canvas = canvasRef.current;
    if (!canvas) return;
    const width = canvas.width || window.innerWidth;
    const height = canvas.height || window.innerHeight;

    for (let i = 0; i < 72; i += 1) {
      const angle = Math.random() * Math.PI * 2;
      const speed = 170 + Math.random() * 540;
      const originX = (i % 2 === 0 ? 0.5 : 0.25 + Math.random() * 0.5) * width;
      const originY = (i % 3 === 0 ? 0.42 : 0.28) * height;
      particlesRef.current.push({
        x: originX,
        y: originY,
        vx: Math.cos(angle) * speed,
        vy: Math.sin(angle) * speed - 320,
        w: 8 + Math.random() * 9,
        h: 5 + Math.random() * 7,
        color: CONFETTI_COLORS[i % CONFETTI_COLORS.length],
        rotation: Math.random() * Math.PI * 2,
        vRot: -5 + Math.random() * 10,
        life: 0,
        maxLife: 2.3 + Math.random() * 1.1,
        isCircle: i % 3 === 1
      });
    }
    if (particlesRef.current.length > 130) {
      particlesRef.current = particlesRef.current.slice(-130);
    }

    if (!rafRef.current) {
      let lastTime = performance.now();
      const tick = (now) => {
        const dt = Math.min(0.05, (now - lastTime) / 1000);
        lastTime = now;
        const c = canvasRef.current;
        if (!c) {
          rafRef.current = null;
          return;
        }
        const ctx = c.getContext("2d");
        ctx.clearRect(0, 0, c.width, c.height);

        const next = [];
        for (const p of particlesRef.current) {
          p.life += dt;
          if (p.life < p.maxLife) {
            p.vy += 500 * dt;
            p.vx *= 1 - 0.85 * dt;
            p.x += p.vx * dt;
            p.y += p.vy * dt;
            p.rotation += p.vRot * dt;
            const alpha = Math.max(0, 1 - Math.max(0, p.life - p.maxLife * 0.65) / (p.maxLife * 0.35));
            ctx.save();
            ctx.globalAlpha = alpha * 0.95;
            ctx.translate(p.x, p.y);
            ctx.rotate(p.rotation);
            ctx.fillStyle = p.color;
            if (p.isCircle) {
              ctx.beginPath();
              ctx.arc(0, 0, p.w * 0.42, 0, Math.PI * 2);
              ctx.fill();
            } else {
              ctx.fillRect(-p.w / 2, -p.h / 2, p.w, p.h);
            }
            ctx.restore();
            next.push(p);
          }
        }
        particlesRef.current = next;

        if (next.length > 0) {
          rafRef.current = requestAnimationFrame(tick);
        } else {
          ctx.clearRect(0, 0, c.width, c.height);
          rafRef.current = null;
        }
      };
      rafRef.current = requestAnimationFrame(tick);
    }
  }, [burstTrigger]);

  useEffect(() => {
    const updateSize = () => {
      const c = canvasRef.current;
      if (c) {
        c.width = window.innerWidth;
        c.height = window.innerHeight;
      }
    };
    updateSize();
    window.addEventListener("resize", updateSize);
    return () => {
      window.removeEventListener("resize", updateSize);
      if (rafRef.current) cancelAnimationFrame(rafRef.current);
    };
  }, []);

  return <canvas ref={canvasRef} className="confetti-canvas" aria-hidden="true" />;
}

const FIREWORK_PALETTE = ["#FFE082", "#D4AF37", "#FFB300", "#FFFFFF", "#EC407A", "#CE93D8"];

export function FireworksCanvas({ burstTrigger }) {
  const canvasRef = useRef(null);
  const rocketsRef = useRef([]);
  const sparksRef = useRef([]);

  const spawnWave = (count) => {
    for (let i = 0; i < count; i += 1) {
      if (rocketsRef.current.length < 5) {
        rocketsRef.current.push({
          xFrac: 0.15 + Math.random() * 0.7,
          yFrac: 0.96 + Math.random() * 0.1,
          targetYFrac: 0.16 + Math.random() * 0.28,
          vyFrac: 0.52 + Math.random() * 0.24,
          color: FIREWORK_PALETTE[i % FIREWORK_PALETTE.length]
        });
      }
    }
  };

  useEffect(() => {
    if (burstTrigger > 0) {
      spawnWave(4);
    }
  }, [burstTrigger]);

  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return undefined;

    const resize = () => {
      if (!canvas.parentElement) return;
      canvas.width = canvas.parentElement.clientWidth || window.innerWidth;
      canvas.height = canvas.parentElement.clientHeight || window.innerHeight;
    };
    resize();
    window.addEventListener("resize", resize);

    spawnWave(3);
    let lastTime = performance.now();
    let timer = 0;
    let rafId = 0;

    const loop = (now) => {
      const dt = Math.min(0.05, (now - lastTime) / 1000);
      lastTime = now;
      timer += dt;
      if (timer > 1.75) {
        timer = 0;
        spawnWave(2);
      }

      const w = canvas.width;
      const h = canvas.height;
      const ctx = canvas.getContext("2d");
      ctx.clearRect(0, 0, w, h);

      const nextRockets = [];
      for (const r of rocketsRef.current) {
        r.yFrac -= r.vyFrac * dt;
        if (r.yFrac <= r.targetYFrac) {
          const cx = r.xFrac * w;
          const cy = r.yFrac * h;
          const count = 28;
          for (let k = 0; k < count; k += 1) {
            const ang = (k / count) * Math.PI * 2 + Math.random() * 0.15;
            const spd = 100 + Math.random() * 220;
            sparksRef.current.push({
              x: cx,
              y: cy,
              vx: Math.cos(ang) * spd,
              vy: Math.sin(ang) * spd,
              color: k % 3 === 0 ? "#FFE082" : r.color,
              life: 0,
              maxLife: 1.2 + Math.random() * 0.6,
              radius: 3.2 + Math.random() * 2.8
            });
          }
          if (sparksRef.current.length > 110) {
            sparksRef.current = sparksRef.current.slice(-110);
          }
        } else {
          const rx = r.xFrac * w;
          const ry = r.yFrac * h;
          ctx.strokeStyle = r.color;
          ctx.lineWidth = 3.5;
          ctx.lineCap = "round";
          ctx.beginPath();
          ctx.moveTo(rx, ry);
          ctx.lineTo(rx, ry + 36);
          ctx.stroke();

          ctx.fillStyle = "#FFFFFF";
          ctx.beginPath();
          ctx.arc(rx, ry, 4.2, 0, Math.PI * 2);
          ctx.fill();
          nextRockets.push(r);
        }
      }
      rocketsRef.current = nextRockets;

      const nextSparks = [];
      for (const s of sparksRef.current) {
        s.life += dt;
        if (s.life < s.maxLife) {
          s.vy += 170 * dt;
          s.vx *= 1 - 1.35 * dt;
          s.vy *= 1 - 1.15 * dt;
          s.x += s.vx * dt;
          s.y += s.vy * dt;
          const alpha = Math.max(0, 1 - s.life / s.maxLife);

          ctx.fillStyle = s.color;
          ctx.globalAlpha = alpha * 0.42;
          ctx.beginPath();
          ctx.arc(s.x, s.y, s.radius * 2.1, 0, Math.PI * 2);
          ctx.fill();

          ctx.fillStyle = "#FFFFFF";
          ctx.globalAlpha = alpha;
          ctx.beginPath();
          ctx.arc(s.x, s.y, s.radius * 0.62, 0, Math.PI * 2);
          ctx.fill();
          ctx.globalAlpha = 1;
          nextSparks.push(s);
        }
      }
      sparksRef.current = nextSparks;

      rafId = requestAnimationFrame(loop);
    };

    rafId = requestAnimationFrame(loop);
    return () => {
      window.removeEventListener("resize", resize);
      cancelAnimationFrame(rafId);
    };
  }, []);

  return <canvas ref={canvasRef} className="fireworks-canvas" aria-hidden="true" />;
}

export function GlowingLightsArch() {
  const bulbs = ["#FFE082", "#F8BBD0", "#CE93D8", "#FFFFFF"];
  return (
    <div className="lights-arch" aria-hidden="true">
      <svg viewBox="0 0 400 54" className="lights-arch-svg" preserveAspectRatio="none">
        <path
          d="M 0 12 Q 100 42 200 18 Q 300 42 400 12"
          fill="none"
          stroke="rgba(255,224,130,0.58)"
          strokeWidth="2"
        />
        {Array.from({ length: 13 }, (_, i) => {
          const t = i / 12;
          const x = t * 400;
          const u = t <= 0.5 ? t * 2 : (t - 0.5) * 2;
          const y =
            t <= 0.5
              ? (1 - u) * (1 - u) * 12 + 2 * (1 - u) * u * 42 + u * u * 18
              : (1 - u) * (1 - u) * 18 + 2 * (1 - u) * u * 42 + u * u * 12;
          const color = bulbs[i % bulbs.length];
          return (
            <g key={i} className="fairy-bulb" style={{ animationDelay: `${i * 0.18}s` }}>
              <circle cx={x} cy={y + 5} r="10" fill={color} opacity="0.28" />
              <circle cx={x} cy={y + 5} r="4.5" fill={color} />
            </g>
          );
        })}
      </svg>
    </div>
  );
}
