import React, { useEffect, useRef, useState } from 'react';
import { Play, Pause, ChevronLeft, ChevronRight, RotateCcw, Volume2, VolumeX } from 'lucide-react';
import { TUTORIAL_LANGUAGES } from '../data/tutorialContent';
import { SOLUTION_PACKAGES } from '../data/packages';

const PLANETS = ['Su', 'Mo', 'Ma', 'Me', 'Ju', 'Ve', 'Sa', 'Ra', 'Ke', 'Lg'];

export const TutorialTab: React.FC = () => {
  const [langCode, setLangCode] = useState('hi');
  const [sceneIdx, setSceneIdx] = useState(0);
  const [playing, setPlaying] = useState(false);
  const [voiceOn, setVoiceOn] = useState(true);
  const [activeRemedyCount, setActiveRemedyCount] = useState(0);
  const timerRef = useRef<number | null>(null);

  const pack = TUTORIAL_LANGUAGES.find((l) => l.code === langCode) || TUTORIAL_LANGUAGES[0];
  const scene = pack.scenes[sceneIdx];

  const speakCurrent = (text: string, bcp47: string) => {
    if (!voiceOn || typeof window === 'undefined' || !('speechSynthesis' in window)) return;
    try {
      window.speechSynthesis.cancel();
      const utter = new SpeechSynthesisUtterance(text);
      utter.lang = bcp47;
      utter.rate = 0.96;
      window.speechSynthesis.speak(utter);
    } catch {
      // Speech API optional on restricted browsers
    }
  };

  useEffect(() => {
    if (sceneIdx === 2) {
      setActiveRemedyCount(0);
      const timers = [1, 2, 3, 4].map((n) =>
        window.setTimeout(() => setActiveRemedyCount(n), n * 650)
      );
      return () => timers.forEach((t) => window.clearTimeout(t));
    }
    return undefined;
  }, [sceneIdx]);

  useEffect(() => {
    if (!playing) {
      if (timerRef.current) window.clearInterval(timerRef.current);
      return;
    }
    speakCurrent(`${scene.title}. ${scene.body}`, pack.bcp47);
    timerRef.current = window.setInterval(() => {
      setSceneIdx((prev) => {
        if (prev >= pack.scenes.length - 1) {
          setPlaying(false);
          return prev;
        }
        return prev + 1;
      });
    }, 9000);
    return () => {
      if (timerRef.current) window.clearInterval(timerRef.current);
    };
  }, [playing, sceneIdx, langCode, voiceOn]);

  useEffect(() => {
    return () => {
      if (typeof window !== 'undefined' && 'speechSynthesis' in window) {
        window.speechSynthesis.cancel();
      }
    };
  }, []);

  const stopSpeech = () => {
    if (typeof window !== 'undefined' && 'speechSynthesis' in window) {
      window.speechSynthesis.cancel();
    }
  };

  return (
    <div>
      <div className="card">
        <div style={{ display: 'flex', flexWrap: 'wrap', justifyContent: 'space-between', alignItems: 'center', gap: 10, marginBottom: 12 }}>
          <div>
            <h2 className="card-title" style={{ marginBottom: 2 }}>What? How? — Animated Tutorial</h2>
            <p className="card-sub">12 languages · Default Hindi · Voice synced narration</p>
          </div>
          <select
            value={langCode}
            aria-label="Tutorial language"
            onChange={(e) => {
              stopSpeech();
              setLangCode(e.target.value);
            }}
            style={{ minHeight: 42, borderRadius: 10, padding: '0 12px', border: '1.5px solid var(--outline)', fontWeight: 700, color: 'var(--primary)' }}
          >
            {TUTORIAL_LANGUAGES.map((l) => (
              <option key={l.code} value={l.code}>
                {l.label}
              </option>
            ))}
          </select>
        </div>

        {/* Scene Indicator Pills */}
        <div style={{ display: 'flex', gap: 6, marginBottom: 12 }}>
          {pack.scenes.map((_, idx) => (
            <button
              key={idx}
              type="button"
              onClick={() => {
                stopSpeech();
                setSceneIdx(idx);
              }}
              aria-label={`Scene ${idx + 1}`}
              style={{
                flex: 1,
                height: 8,
                borderRadius: 999,
                border: 'none',
                background: idx <= sceneIdx ? 'var(--gold)' : 'var(--divider)',
              }}
            />
          ))}
        </div>

        {/* Animated Stage */}
        <div className="tutorial-stage">
          <div style={{ fontSize: '0.72rem', fontWeight: 800, color: '#FFD54F', letterSpacing: '0.04em' }}>
            {scene.badge}
          </div>

          {/* Scene 1: 108-step Zodiac Wheel */}
          {sceneIdx === 0 && (
            <div style={{ display: 'flex', justifyContent: 'center', margin: '10px 0' }}>
              <svg viewBox="0 0 220 220" width="200" height="200" aria-label="108-step Zodiac animation">
                <circle cx="110" cy="110" r="95" fill="none" stroke="#FFD54F" strokeWidth="2" strokeDasharray="4 4" />
                <circle cx="110" cy="110" r="68" fill="none" stroke="rgba(255,255,255,0.28)" strokeWidth="1.5" />
                <g className="spin-slow" style={{ transformOrigin: '110px 110px' }}>
                  {PLANETS.map((p, i) => {
                    const angle = (i * 36 * Math.PI) / 180;
                    const x = 110 + 82 * Math.cos(angle);
                    const y = 110 + 82 * Math.sin(angle);
                    return (
                      <g key={p}>
                        <circle cx={x} cy={y} r="12" fill={i === 9 ? '#E65100' : '#3949AB'} stroke="#FFD54F" strokeWidth="1.5" />
                        <text x={x} y={y + 4} textAnchor="middle" fill="#fff" fontSize="9" fontWeight="bold">
                          {p}
                        </text>
                      </g>
                    );
                  })}
                </g>
                <text x="110" y="106" textAnchor="middle" fill="#FFD54F" fontSize="14" fontWeight="900">108 Steps</text>
                <text x="110" y="124" textAnchor="middle" fill="#fff" fontSize="10">12 Rashis × 9 Padas</text>
              </svg>
            </div>
          )}

          {/* Scene 2: Big Zodiac with Lagna / Moon / Sun timing + R/Y/G dots */}
          {sceneIdx === 1 && (
            <div style={{ display: 'flex', justifyContent: 'center', margin: '8px 0' }}>
              <svg viewBox="0 0 260 210" width="250" height="200" aria-label="Lagna Moon Sun timing diagram">
                <circle cx="130" cy="105" r="84" fill="none" stroke="#4ade80" strokeWidth="2.5" strokeDasharray="6 6" className="spin-slow" style={{ transformOrigin: '130px 105px' }} />
                <circle cx="130" cy="105" r="58" fill="none" stroke="#facc15" strokeWidth="2.5" strokeDasharray="5 5" className="spin-med" style={{ transformOrigin: '130px 105px' }} />
                <circle cx="130" cy="105" r="34" fill="none" stroke="#f87171" strokeWidth="2.5" />
                {[
                  [56, 70, '#ef4444'],
                  [202, 74, '#22c55e'],
                  [130, 22, '#facc15'],
                  [80, 165, '#22c55e'],
                  [188, 155, '#ef4444'],
                  [130, 188, '#facc15'],
                ].map(([cx, cy, fill], i) => (
                  <circle key={i} cx={cx as number} cy={cy as number} r="6" fill={fill as string} />
                ))}
                <text x="130" y="98" textAnchor="middle" fill="#FFD54F" fontSize="10" fontWeight="800">Lagna: 800s = 1D</text>
                <text x="130" y="112" textAnchor="middle" fill="#fff" fontSize="10" fontWeight="700">Moon: 400m = 1M</text>
                <text x="130" y="126" textAnchor="middle" fill="#fca5a5" fontSize="10" fontWeight="700">Sun: 80h = 1Y</text>
              </svg>
            </div>
          )}

          {/* Scene 3: Hero Entry + Edited Unique Remedies System */}
          {sceneIdx === 2 && (
            <div className="hero-entry" style={{ margin: '8px 0', textAlign: 'center' }}>
              <div style={{ fontWeight: 900, fontSize: '1.35rem', color: '#FFD54F', marginBottom: 4 }}>
                ASTROLAB△E
              </div>
              <div style={{ fontSize: '0.78rem', fontWeight: 800, marginBottom: 8, color: '#bbf7d0' }}>
                {pack.remediesHeading}
              </div>
              <div style={{ width: 2, height: 14, background: '#4ade80', margin: '0 auto 6px' }} />
              <div className="grid-2" style={{ gap: 8, textAlign: 'left' }}>
                {pack.remedyBoxes.map((label, idx) => (
                  <div key={label} className={`remedy-box ${activeRemedyCount > idx ? 'active' : ''}`}>
                    {activeRemedyCount > idx ? '✓ ' : '• '}
                    {label}
                  </div>
                ))}
              </div>
            </div>
          )}

          {/* Scene 4: Full Visible GOD Satellite Signal + Rays to Mobile */}
          {sceneIdx === 3 && (
            <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', margin: '8px 0', gap: 6 }}>
              <img
                src="/images/god-signal.jpg"
                alt="GOD helping satellite and Astrolab tower sending rays to happy family home"
                style={{ width: '100%', maxWidth: 360, borderRadius: 12, border: '1.5px solid #FFD54F', display: 'block' }}
              />
              <svg viewBox="0 0 320 26" width="320" height="26" aria-hidden="true">
                <line x1="30" y1="13" x2="290" y2="13" stroke="#FFD54F" strokeWidth="3" className="ray-flow" />
                <circle cx="292" cy="13" r="6" fill="#4ade80" />
              </svg>
            </div>
          )}

          {/* Scene 5: All 5 Packages (No folded hands emoji) */}
          {sceneIdx === 4 && (
            <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(118px, 1fr))', gap: 8, margin: '10px 0' }}>
              {SOLUTION_PACKAGES.map((pkg) => (
                <div
                  key={pkg.id}
                  style={{
                    background: 'rgba(255,255,255,0.1)',
                    border: `1.5px solid ${pkg.familyOffer ? '#4ade80' : '#FFD54F'}`,
                    borderRadius: 10,
                    padding: '8px 10px',
                    textAlign: 'center',
                  }}
                >
                  <div style={{ fontWeight: 800, fontSize: '0.72rem' }}>
                    {langCode === 'hi' ? pkg.titleHi : pkg.titleEn}
                  </div>
                  <div style={{ fontWeight: 900, fontSize: '1.05rem', color: '#FFD54F', marginTop: 2 }}>
                    {pkg.priceLabel}
                  </div>
                </div>
              ))}
            </div>
          )}

          <div>
            <h3 style={{ margin: '6px 0 4px', fontSize: '1.1rem', fontWeight: 900 }}>{scene.title}</h3>
            <p style={{ margin: 0, fontSize: '0.86rem', color: 'rgba(255,255,255,0.9)' }}>{scene.body}</p>
          </div>
        </div>

        {/* Playback Controls */}
        <div style={{ display: 'flex', flexWrap: 'wrap', gap: 8, justifyContent: 'space-between' }}>
          <div style={{ display: 'flex', gap: 8 }}>
            <button
              type="button"
              className="btn btn-outline btn-sm"
              disabled={sceneIdx === 0}
              onClick={() => {
                stopSpeech();
                setSceneIdx((i) => Math.max(0, i - 1));
              }}
            >
              <ChevronLeft size={16} /> {pack.prev}
            </button>
            <button
              type="button"
              className="btn btn-primary btn-sm"
              onClick={() => {
                if (playing) {
                  stopSpeech();
                  setPlaying(false);
                } else {
                  setPlaying(true);
                }
              }}
            >
              {playing ? <Pause size={16} /> : <Play size={16} />}
              {playing ? pack.pause : pack.play}
            </button>
            <button
              type="button"
              className="btn btn-outline btn-sm"
              disabled={sceneIdx === pack.scenes.length - 1}
              onClick={() => {
                stopSpeech();
                setSceneIdx((i) => Math.min(pack.scenes.length - 1, i + 1));
              }}
            >
              {pack.next} <ChevronRight size={16} />
            </button>
          </div>
          <div style={{ display: 'flex', gap: 8 }}>
            <button
              type="button"
              className="btn btn-outline btn-sm"
              onClick={() => {
                stopSpeech();
                setVoiceOn((v) => !v);
              }}
            >
              {voiceOn ? <Volume2 size={16} /> : <VolumeX size={16} />}
              {voiceOn ? pack.voiceOn : pack.voiceOff}
            </button>
            <button
              type="button"
              className="btn btn-saffron btn-sm"
              onClick={() => {
                stopSpeech();
                setSceneIdx(0);
                setPlaying(true);
              }}
            >
              <RotateCcw size={15} /> {pack.replay}
            </button>
          </div>
        </div>
      </div>
    </div>
  );
};
