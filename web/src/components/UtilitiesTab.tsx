import React, { useMemo, useState } from 'react';
import type { User } from 'firebase/auth';
import { Save, Shuffle, CheckCircle2, AlertTriangle } from 'lucide-react';
import { VASTU_CHECKLIST, SUVICHAR_LIST, MAJOR_ARCANA, RASHIS } from '../data/utilitiesData';
import { saveSharedChart, isFirebaseConfigured } from '../lib/firebase';

interface Props {
  lang: 'en' | 'hi';
  user: User | null;
}

type ToolKey = 'kundli' | 'vastu' | 'numerology' | 'panchang' | 'suvichar' | 'tarot' | 'palmistry';

const reduceDigit = (num: number): number => {
  let n = Math.abs(num);
  while (n > 9) n = String(n).split('').reduce((a, b) => a + Number(b), 0);
  return n || 1;
};

export const UtilitiesTab: React.FC<Props> = ({ lang, user }) => {
  const isHi = lang === 'hi';
  const [tool, setTool] = useState<ToolKey>('kundli');

  // Kundli state
  const [personName, setPersonName] = useState('');
  const [dob, setDob] = useState('1995-05-15');
  const [tob, setTob] = useState('08:30');
  const [place, setPlace] = useState('New Delhi');
  const [saveMsg, setSaveMsg] = useState('');

  // Vastu state
  const [checkedVastu, setCheckedVastu] = useState<Record<string, boolean>>({});

  // Numerology state
  const [numDob, setNumDob] = useState('1995-05-15');

  // Suvichar state
  const [quoteIdx, setQuoteIdx] = useState(0);

  // Tarot state
  const [drawn, setDrawn] = useState(() =>
    MAJOR_ARCANA.slice(0, 3).map((card, i) => ({ card, reversed: i === 1 }))
  );

  const kundliSummary = useMemo(() => {
    const [y, m, d] = dob.split('-').map(Number);
    const [hh, mm] = tob.split(':').map(Number);
    const lagnaIdx = (((m || 1) + (d || 1) + Math.floor((hh || 0) / 2)) % 12);
    const moonIdx = (((y || 2000) + (m || 1) * 3 + (d || 1)) % 12);
    const sunIdx = (((m || 1) + 8) % 12);
    return {
      lagna: RASHIS[lagnaIdx],
      moon: RASHIS[moonIdx],
      sun: RASHIS[sunIdx],
      y: y || 1995,
      m: m || 5,
      d: d || 15,
      hh: hh || 8,
      mm: mm || 30,
    };
  }, [dob, tob]);

  const numerology = useMemo(() => {
    const parts = numDob.split('-');
    const day = Number(parts[2] || 1);
    const digits = numDob.replace(/-/g, '').split('').map(Number).filter((n) => n > 0);
    const mulank = reduceDigit(day);
    const bhagyank = reduceDigit(digits.reduce((a, b) => a + b, 0));
    const counts: Record<number, string> = {};
    for (let i = 1; i <= 9; i++) {
      const c = digits.filter((n) => n === i).length;
      counts[i] = c > 0 ? String(i).repeat(c) : '—';
    }
    const missing = [1, 2, 3, 4, 5, 6, 7, 8, 9].filter((i) => !digits.includes(i));
    return { mulank, bhagyank, counts, missing };
  }, [numDob]);

  const panchang = useMemo(() => {
    const now = new Date();
    const dayNames = ['Sunday / रविवार', 'Monday / सोमवार', 'Tuesday / मंगलवार', 'Wednesday / बुधवार', 'Thursday / गुरुवार', 'Friday / शुक्रवार', 'Saturday / शनिवार'];
    const rahuKaal = ['04:30 – 06:00 PM', '07:30 – 09:00 AM', '03:00 – 04:30 PM', '12:00 – 01:30 PM', '01:30 – 03:00 PM', '10:30 – 12:00 PM', '09:00 – 10:30 AM'];
    const synodicDay = Math.floor((now.getTime() / 86400000 + 2440587.5 - 2451550.1) % 29.53);
    const tithi = ((synodicDay + 30) % 30) + 1;
    const paksha = tithi <= 15 ? (isHi ? 'शुक्ल पक्ष (Shukla)' : 'Shukla Paksha') : (isHi ? 'कृष्ण पक्ष (Krishna)' : 'Krishna Paksha');
    return {
      dateStr: now.toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' }),
      weekday: dayNames[now.getDay()],
      rahu: rahuKaal[now.getDay()],
      tithiNum: ((tithi - 1) % 15) + 1,
      paksha,
    };
  }, [isHi]);

  const handleSaveKundli = async () => {
    if (!personName.trim()) {
      setSaveMsg(isHi ? 'कृपया नाम दर्ज करें।' : 'Please enter a name.');
      return;
    }
    const localRecord = {
      name: personName.trim(),
      dob,
      tob,
      place,
      lagna: kundliSummary.lagna.en,
      moon: kundliSummary.moon.en,
    };
    try {
      const existing = JSON.parse(localStorage.getItem('astrolabe_local_charts') || '[]');
      localStorage.setItem('astrolabe_local_charts', JSON.stringify([localRecord, ...existing].slice(0, 20)));
    } catch {
      // ignore storage errors
    }

    if (user && isFirebaseConfigured) {
      try {
        await saveSharedChart(user, {
          localChartId: Date.now(),
          name: personName.trim(),
          year: kundliSummary.y,
          month: kundliSummary.m,
          day: kundliSummary.d,
          hour: kundliSummary.hh,
          minute: kundliSummary.mm,
          utcOffsetMinutes: 330,
          latitude: 28.6139,
          longitude: 77.209,
          locationName: place.trim() || 'India',
          notes: 'Created via iOS Web PWA',
        });
        setSaveMsg(isHi ? 'क्लाउड (Firebase) में सुरक्षित सहेजा गया!' : 'Saved & synced to Firebase Cloud!');
      } catch (err) {
        setSaveMsg(err instanceof Error ? err.message : 'Saved locally; cloud sync failed.');
      }
    } else {
      setSaveMsg(isHi ? 'डिवाइस में सहेजा गया। क्लाउड सिंक के लिए अकाउंट टैब से साइन-इन करें।' : 'Saved on device. Sign in under Account tab to sync with Android.');
    }
  };

  const tabs: { key: ToolKey; label: string }[] = [
    { key: 'kundli', label: isHi ? 'कुंडली' : 'Kundli' },
    { key: 'vastu', label: isHi ? 'वास्तु 16/32' : 'Vastu' },
    { key: 'numerology', label: isHi ? 'अंक ज्योतिष' : 'Numerology' },
    { key: 'panchang', label: isHi ? 'पंचांग' : 'Panchang' },
    { key: 'suvichar', label: isHi ? 'सुविचार' : 'Suvichar' },
    { key: 'tarot', label: isHi ? 'टैरो' : 'Tarot' },
    { key: 'palmistry', label: isHi ? 'हस्तरेखा' : 'Palmistry' },
  ];

  const defectCount = Object.values(checkedVastu).filter(Boolean).length;

  return (
    <div>
      {/* Horizontal Tool Switcher */}
      <div style={{ display: 'flex', gap: 8, overflowX: 'auto', paddingBottom: 8, marginBottom: 12 }}>
        {tabs.map((t) => (
          <button
            key={t.key}
            type="button"
            className={`btn btn-sm ${tool === t.key ? 'btn-primary' : 'btn-outline'}`}
            style={{ whiteSpace: 'nowrap', flexShrink: 0 }}
            onClick={() => setTool(t.key)}
          >
            {t.label}
          </button>
        ))}
      </div>

      {/* KUNDLI */}
      {tool === 'kundli' && (
        <div className="card">
          <h2 className="card-title">{isHi ? 'जन्म कुंडली एवं त्वरित चार्ट' : 'Birth Kundli & Quick Chart'}</h2>
          <p className="card-sub" style={{ marginBottom: 12 }}>
            {isHi ? 'Android ऐप के साथ सीधे सिंक होने वाला जन्म विवरण।' : 'Save charts here — signed-in accounts sync directly with the Android app.'}
          </p>
          <div className="grid-2">
            <div className="field">
              <label>{isHi ? 'नाम' : 'Full Name'}</label>
              <input value={personName} onChange={(e) => setPersonName(e.target.value)} placeholder="e.g., Aarav Sharma" />
            </div>
            <div className="field">
              <label>{isHi ? 'जन्म स्थान' : 'Birth Place'}</label>
              <input value={place} onChange={(e) => setPlace(e.target.value)} />
            </div>
            <div className="field">
              <label>{isHi ? 'जन्म तिथि' : 'Date of Birth'}</label>
              <input type="date" value={dob} onChange={(e) => setDob(e.target.value)} />
            </div>
            <div className="field">
              <label>{isHi ? 'जन्म समय' : 'Time of Birth'}</label>
              <input type="time" value={tob} onChange={(e) => setTob(e.target.value)} />
            </div>
          </div>

          <div style={{ display: 'flex', flexWrap: 'wrap', gap: 12, alignItems: 'center', margin: '8px 0 14px' }}>
            <svg viewBox="0 0 180 180" width="160" height="160" aria-label="North Indian Kundli Diamond Chart" style={{ border: '2px solid #D97706', borderRadius: 8, background: '#fffaf2' }}>
              <line x1="0" y1="0" x2="180" y2="180" stroke="#D97706" strokeWidth="1.5" />
              <line x1="180" y1="0" x2="0" y2="180" stroke="#D97706" strokeWidth="1.5" />
              <polygon points="90,0 180,90 90,180 0,90" fill="none" stroke="#5C3522" strokeWidth="1.8" />
              <text x="90" y="42" textAnchor="middle" fontSize="11" fontWeight="bold" fill="#5C3522">H1 · {kundliSummary.lagna.num}</text>
              <text x="90" y="56" textAnchor="middle" fontSize="10" fill="#E65100">Lagna</text>
              <text x="45" y="94" textAnchor="middle" fontSize="10" fontWeight="bold" fill="#3949AB">Mo {kundliSummary.moon.num}</text>
              <text x="135" y="94" textAnchor="middle" fontSize="10" fontWeight="bold" fill="#C62828">Su {kundliSummary.sun.num}</text>
              <text x="90" y="142" textAnchor="middle" fontSize="10" fill="#7D5A44">108 Padas</text>
            </svg>
            <div style={{ flex: 1, minWidth: 180 }}>
              <div style={{ marginBottom: 6 }}>
                <strong>{isHi ? 'लग्न:' : 'Lagna:'}</strong> {kundliSummary.lagna.en} ({kundliSummary.lagna.hi}) · {kundliSummary.lagna.lord}
              </div>
              <div style={{ marginBottom: 6 }}>
                <strong>{isHi ? 'चंद्र राशि:' : 'Moon Sign:'}</strong> {kundliSummary.moon.en} ({kundliSummary.moon.hi})
              </div>
              <div>
                <strong>{isHi ? 'सूर्य राशि:' : 'Sun Sign:'}</strong> {kundliSummary.sun.en} ({kundliSummary.sun.hi})
              </div>
              <p style={{ fontSize: '0.75rem', color: 'var(--text-dim)', marginTop: 8 }}>
                {isHi ? 'सटीक अंश, शडबल, अष्टकवर्ग व 10-वर्ष दशा पूर्ण रिपोर्ट पैकेज के साथ उपलब्ध है।' : 'Full precision ephemeris, Shadbala, Ashtakvarga & 10-year Dasha PDFs unlock with full reports.'}
              </p>
            </div>
          </div>

          <button type="button" className="btn btn-primary" onClick={handleSaveKundli}>
            <Save size={16} />
            {isHi ? 'कुंडली सहेजें व सिंक करें' : 'Save & Sync Chart'}
          </button>
          {saveMsg && <p style={{ fontSize: '0.84rem', color: 'var(--pay-green)', fontWeight: 700, marginTop: 8 }}>{saveMsg}</p>}
        </div>
      )}

      {/* VASTU */}
      {tool === 'vastu' && (
        <div className="card">
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: 8, marginBottom: 10 }}>
            <h2 className="card-title" style={{ margin: 0 }}>{isHi ? 'कमजोर वास्तु 16-दिशा जांच' : 'Weak Vastu 16-Zone Checklist'}</h2>
            <span className={`chip ${defectCount === 0 ? 'chip-green' : 'chip-red'}`}>
              {defectCount === 0 ? <CheckCircle2 size={13} /> : <AlertTriangle size={13} />}
              {defectCount === 0 ? (isHi ? 'कोई दोष चिन्हित नहीं' : 'All Balanced') : `${defectCount} ${isHi ? 'दोष चिन्हित' : 'Issues Marked'}`}
            </span>
          </div>
          <img
            src="/images/vastu-chakra.jpg"
            alt="16-zone Vastu Shakti Chakra"
            style={{ width: '100%', maxWidth: 320, margin: '8px auto 14px', display: 'block', borderRadius: 12, border: '1px solid var(--divider)' }}
          />
          {VASTU_CHECKLIST.map((item) => (
            <label
              key={item.id}
              style={{ display: 'flex', gap: 10, padding: '10px 12px', border: '1px solid var(--divider)', borderRadius: 12, marginBottom: 8, cursor: 'pointer', background: checkedVastu[item.id] ? 'var(--red-soft)' : '#fff' }}
            >
              <input
                type="checkbox"
                checked={Boolean(checkedVastu[item.id])}
                onChange={(e) => setCheckedVastu((prev) => ({ ...prev, [item.id]: e.target.checked }))}
                style={{ width: 20, height: 20, marginTop: 2 }}
              />
              <div>
                <div style={{ fontWeight: 700, fontSize: '0.88rem' }}>
                  {isHi ? item.labelHi : item.labelEn} <span className="chip" style={{ marginLeft: 4 }}>{item.zone}</span>
                </div>
                <div style={{ fontSize: '0.78rem', color: 'var(--text-muted)' }}>
                  {isHi ? item.guidanceHi : item.guidanceEn}
                </div>
              </div>
            </label>
          ))}
        </div>
      )}

      {/* NUMEROLOGY */}
      {tool === 'numerology' && (
        <div className="card">
          <h2 className="card-title">{isHi ? 'अंक ज्योतिष एवं लो-शु ग्रिड' : 'Numerology & 3×3 Lo Shu Grid'}</h2>
          <img
            src="/images/numerology-banner.jpg"
            alt="Numerology Lo Shu banner"
            style={{ width: '100%', maxWidth: 420, borderRadius: 12, margin: '6px 0 12px', display: 'block' }}
          />
          <div className="field" style={{ maxWidth: 260 }}>
            <label>{isHi ? 'जन्म तिथि चुनें' : 'Select Date of Birth'}</label>
            <input type="date" value={numDob} onChange={(e) => setNumDob(e.target.value)} />
          </div>
          <div style={{ display: 'flex', flexWrap: 'wrap', gap: 10, marginBottom: 10 }}>
            <span className="chip chip-gold">{isHi ? `मूलांक (Driver): ${numerology.mulank}` : `Driver (Mulank): ${numerology.mulank}`}</span>
            <span className="chip chip-green">{isHi ? `भाग्यांक (Destiny): ${numerology.bhagyank}` : `Destiny (Bhagyank): ${numerology.bhagyank}`}</span>
            <span className="chip chip-red">
              {isHi ? `अनुपस्थित अंक: ${numerology.missing.join(', ') || 'कोई नहीं'}` : `Missing: ${numerology.missing.join(', ') || 'None'}`}
            </span>
          </div>
          <div className="loshu-grid">
            {[4, 9, 2, 3, 5, 7, 8, 1, 6].map((n) => (
              <div key={n} className={`loshu-cell ${numerology.counts[n] === '—' ? 'missing' : ''}`}>
                {numerology.counts[n]}
              </div>
            ))}
          </div>
        </div>
      )}

      {/* PANCHANG */}
      {tool === 'panchang' && (
        <div className="card">
          <h2 className="card-title">{isHi ? 'आज का पंचांग' : 'Today’s Panchang'}</h2>
          <div className="grid-2" style={{ marginTop: 10 }}>
            <div className="pkg-card"><strong>{isHi ? 'दिनांक' : 'Date'}</strong><span>{panchang.dateStr}</span></div>
            <div className="pkg-card"><strong>{isHi ? 'वार' : 'Weekday'}</strong><span>{panchang.weekday}</span></div>
            <div className="pkg-card"><strong>{isHi ? 'पक्ष / तिथि' : 'Paksha / Tithi'}</strong><span>{panchang.paksha} · {panchang.tithiNum}</span></div>
            <div className="pkg-card"><strong>{isHi ? 'राहु काल' : 'Rahu Kaal'}</strong><span className="mono">{panchang.rahu}</span></div>
          </div>
        </div>
      )}

      {/* SUVICHAR */}
      {tool === 'suvichar' && (
        <div className="card" style={{ textAlign: 'center' }}>
          <span className="chip chip-gold">{isHi ? SUVICHAR_LIST[quoteIdx].sourceHi : SUVICHAR_LIST[quoteIdx].sourceEn}</span>
          <div style={{ fontSize: '1.2rem', fontWeight: 900, color: 'var(--primary)', margin: '14px 0 8px' }}>
            {SUVICHAR_LIST[quoteIdx].original}
          </div>
          <p style={{ fontSize: '0.94rem', color: 'var(--text-muted)', maxWidth: 540, margin: '0 auto 16px' }}>
            {isHi ? SUVICHAR_LIST[quoteIdx].hi : SUVICHAR_LIST[quoteIdx].en}
          </p>
          <button
            type="button"
            className="btn btn-primary btn-sm"
            onClick={() => setQuoteIdx((i) => (i + 1) % SUVICHAR_LIST.length)}
          >
            <Shuffle size={15} />
            {isHi ? 'अगला सुविचार' : 'Next Suvichar'}
          </button>
        </div>
      )}

      {/* TAROT */}
      {tool === 'tarot' && (
        <div className="card">
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 12 }}>
            <h2 className="card-title" style={{ margin: 0 }}>{isHi ? '3-कार्ड टैरो रीडिंग' : '3-Card Tarot Draw'}</h2>
            <button
              type="button"
              className="btn btn-saffron btn-sm"
              onClick={() => {
                const shuffled = [...MAJOR_ARCANA].sort(() => Math.random() - 0.5).slice(0, 3);
                setDrawn(shuffled.map((card) => ({ card, reversed: Math.random() < 0.3 })));
              }}
            >
              <Shuffle size={15} /> {isHi ? 'नए कार्ड निकालें' : 'Draw 3 Cards'}
            </button>
          </div>
          <div className="grid-3">
            {drawn.map(({ card, reversed }, idx) => (
              <div key={`${card.nameEn}-${idx}`} className="pkg-card" style={{ borderColor: reversed ? 'var(--red)' : 'var(--gold)' }}>
                <span className="chip">{['Past / भूत', 'Present / वर्तमान', 'Future / भविष्य'][idx]}</span>
                <div style={{ fontWeight: 900, fontSize: '1rem' }}>{isHi ? card.nameHi : card.nameEn}</div>
                <span className={`chip ${reversed ? 'chip-red' : 'chip-green'}`} style={{ width: 'fit-content' }}>
                  {reversed ? (isHi ? 'उल्टा' : 'Reversed') : (isHi ? 'सीधा' : 'Upright')}
                </span>
                <p style={{ fontSize: '0.82rem', color: 'var(--text-muted)', margin: 0 }}>
                  {reversed ? (isHi ? card.reversedHi : card.reversedEn) : (isHi ? card.uprightHi : card.uprightEn)}
                </p>
              </div>
            ))}
          </div>
        </div>
      )}

      {/* PALMISTRY */}
      {tool === 'palmistry' && (
        <div className="card">
          <h2 className="card-title">{isHi ? 'हस्तरेखा एवं 5 मुख्य पर्वत' : 'Palmistry & 5 Key Mounts'}</h2>
          <img
            src="/images/palmistry-hand.jpg"
            alt="Palmistry hand lines and mounts"
            style={{ width: '100%', maxWidth: 360, borderRadius: 12, display: 'block', margin: '8px auto 14px' }}
          />
          <div className="grid-2">
            {[
              ['Jupiter (गुरु)', isHi ? 'करियर, नेतृत्व व ज्ञान' : 'Career, leadership & wisdom'],
              ['Sun (सूर्य)', isHi ? 'यश, सम्मान व सफलता' : 'Respect, fame & success'],
              ['Mercury (बुध)', isHi ? 'व्यापार, वाणी व बुद्धि' : 'Business, speech & intellect'],
              ['Venus (शुक्र)', isHi ? 'पारिवारिक शांति व स्वास्थ्य' : 'Family peace & vitality'],
              ['Moon (चंद्र)', isHi ? 'मन की शांति व यात्रा' : 'Intuition, peace & travel'],
            ].map(([name, desc]) => (
              <div key={name} className="pkg-card">
                <strong>{name}</strong>
                <span style={{ fontSize: '0.82rem', color: 'var(--text-muted)' }}>{desc}</span>
              </div>
            ))}
          </div>
        </div>
      )}
    </div>
  );
};
