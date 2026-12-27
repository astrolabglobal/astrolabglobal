import React, { useEffect, useState } from 'react';
import { Bell, CalendarPlus, RotateCcw, Hand } from 'lucide-react';
import { JAAP_HAND_POINTS } from '../data/utilitiesData';
import { downloadDailyJaapIcs, requestJaapNotificationPermission } from '../lib/icsReminder';

interface Props {
  lang: 'en' | 'hi';
}

const STORAGE_KEY = 'astrolabe_jaap_state_v1';

export const JaapTab: React.FC<Props> = ({ lang }) => {
  const isHi = lang === 'hi';
  const [count, setCount] = useState<number>(() => {
    try {
      const saved = JSON.parse(localStorage.getItem(STORAGE_KEY) || '{}');
      return typeof saved.count === 'number' ? saved.count : 0;
    } catch {
      return 0;
    }
  });
  const [totalSessions, setTotalSessions] = useState<number>(() => {
    try {
      const saved = JSON.parse(localStorage.getItem(STORAGE_KEY) || '{}');
      return typeof saved.totalSessions === 'number' ? saved.totalSessions : 0;
    } catch {
      return 0;
    }
  });
  const [notifStatus, setNotifStatus] = useState<string>('');

  useEffect(() => {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify({ count, totalSessions }));
    } catch {
      // ignore storage quota errors
    }
  }, [count, totalSessions]);

  const cycle = Math.min(3, Math.floor(count / 36) + 1);
  const inCycle = count % 36;
  const hand = inCycle < 18 ? (isHi ? 'दायाँ हाथ (Right)' : 'Right Hand') : isHi ? 'बायाँ हाथ (Left)' : 'Left Hand';
  const activeStep = (inCycle % 18) + 1;

  const increment = () => {
    if (navigator.vibrate) navigator.vibrate(18);
    if (count + 1 >= 108) {
      setCount(0);
      setTotalSessions((s) => s + 1);
    } else {
      setCount((c) => c + 1);
    }
  };

  return (
    <div>
      {/* Gurbani Anchor Quote */}
      <div className="card" style={{ background: 'linear-gradient(135deg,#fffaf0,#ffe7c2)', borderColor: '#d97706' }}>
        <div style={{ fontSize: '0.72rem', fontWeight: 800, color: '#5C3522' }}>
          {isHi ? 'श्री गुरु ग्रंथ साहिब जी' : 'Sri Guru Granth Sahib Ji'}
        </div>
        <div style={{ fontWeight: 900, fontSize: '1.05rem', color: '#2B1810', margin: '4px 0' }}>
          ਨਾਨਕ ਦੁਖੀਆ ਸਭੁ ਸੰਸਾਰੁ ॥ ਸੋ ਸੁਖੀਆ ਜਿਸੁ ਨਾਮੁ ਅਧਾਰੁ ॥
        </div>
        <div style={{ fontSize: '0.84rem', color: '#5D3E2E' }}>
          {isHi
            ? 'नानक दुखिया सब संसार, सो सुखिया जिस नाम अधार — सच्चा सुख ईश्वर के नाम-स्मरण में है।'
            : 'The whole world is troubled; truly peaceful is the one anchored in the Divine Name.'}
        </div>
      </div>

      {/* Interactive 108 Counter */}
      <div className="card" style={{ textAlign: 'center' }}>
        <h2 className="card-title">{isHi ? 'प्राकृतिक हाथ 108 नाम जाप' : 'Natural-Hand 108 Naam Jaap'}</h2>
        <p className="card-sub" style={{ marginBottom: 14 }}>
          {isHi
            ? '12 उँगलियों के पोर + 3 अंगूठे के भाग + 3 कलाई/बांह बिंदु = 18 प्रति हाथ × 2 हाथ × 3 चक्र = 108 जाप'
            : '12 finger phalanges + 3 thumb segments + 3 wrist/forearm points = 18/hand × 2 hands × 3 cycles = 108'}
        </p>

        <div className="jaap-counter-ring">
          <div className="mono" style={{ fontSize: '2.4rem', fontWeight: 900, color: 'var(--primary)', lineHeight: 1 }}>
            {count}
          </div>
          <div style={{ fontSize: '0.76rem', fontWeight: 700, color: 'var(--text-dim)', marginTop: 4 }}>/ 108</div>
        </div>

        <div style={{ display: 'flex', flexWrap: 'wrap', justifyContent: 'center', gap: 8, marginBottom: 14 }}>
          <span className="chip chip-gold">{isHi ? `चक्र ${cycle} / 3` : `Cycle ${cycle} / 3`}</span>
          <span className="chip chip-green">{hand}</span>
          <span className="chip">{isHi ? `कुल पूर्ण: ${totalSessions}` : `Completed: ${totalSessions}`}</span>
        </div>

        <div style={{ display: 'flex', justifyContent: 'center', gap: 10 }}>
          <button type="button" className="btn btn-primary" style={{ minWidth: 190 }} onClick={increment}>
            <Hand size={18} />
            {isHi ? `टैप करें (${activeStep}/18)` : `Tap Next Point (${activeStep}/18)`}
          </button>
          <button type="button" className="btn btn-outline" onClick={() => setCount(0)}>
            <RotateCcw size={16} />
            {isHi ? 'रीसेट' : 'Reset'}
          </button>
        </div>
      </div>

      {/* Natural Hand Reference Photo + 18-Step Grid */}
      <div className="card">
        <h3 className="card-title">{isHi ? '18-बिंदु प्राकृतिक हाथ मार्गदर्शिका' : '18-Point Natural Hand Guide'}</h3>
        <img
          src="/images/natural-palm-jaap.jpg"
          alt="Natural palm 18-point Naam Jaap guide"
          style={{ width: '100%', maxWidth: 380, margin: '8px auto 14px', display: 'block', borderRadius: 14, border: '1.5px solid var(--divider)' }}
        />
        <div className="grid-3" style={{ gap: 8 }}>
          {JAAP_HAND_POINTS.map((pt) => {
            const cls = pt.step === activeStep ? 'current' : pt.step < activeStep ? 'done' : '';
            return (
              <button
                key={pt.step}
                type="button"
                className={`hand-point-btn ${cls}`}
                onClick={() => setCount((cycle - 1) * 36 + (inCycle >= 18 ? 18 : 0) + (pt.step - 1))}
              >
                <div style={{ fontWeight: 900 }}>
                  {pt.step}. {isHi ? pt.labelHi : pt.labelEn}
                </div>
                <div style={{ fontSize: '0.68rem', opacity: 0.8 }}>{isHi ? pt.actionHi : pt.actionEn}</div>
              </button>
            );
          })}
        </div>
      </div>

      {/* iPhone & Web Daily 9 AM / 7 PM Reminders */}
      <div className="card">
        <h3 className="card-title">{isHi ? 'दैनिक 9:00 AM और 7:00 PM रिमाइंडर' : 'Daily 9:00 AM & 7:00 PM Reminders'}</h3>
        <p className="card-sub" style={{ marginBottom: 12 }}>
          {isHi
            ? 'iPhone Safari के लिए सबसे विश्वसनीय तरीका: नीचे से कैलेंडर रिमाइंडर (.ics) जोड़ें ताकि रोज़ सुबह 9 और शाम 7 बजे अलर्ट मिले।'
            : 'Best for iPhone Safari: download the .ics calendar alert for guaranteed daily 9:00 AM & 7:00 PM reminders, or enable browser notifications.'}
        </p>
        <div style={{ display: 'flex', flexWrap: 'wrap', gap: 10 }}>
          <button type="button" className="btn btn-saffron btn-sm" onClick={downloadDailyJaapIcs}>
            <CalendarPlus size={16} />
            {isHi ? 'iPhone कैलेंडर में जोड़ें (.ics)' : 'Add to iPhone Calendar (.ics)'}
          </button>
          <button
            type="button"
            className="btn btn-outline btn-sm"
            onClick={async () => {
              const res = await requestJaapNotificationPermission();
              setNotifStatus(
                res === 'granted'
                  ? isHi ? 'सूचनाएँ चालू हो गईं।' : 'Browser notifications enabled.'
                  : res === 'denied'
                    ? isHi ? 'सूचना अनुमति अस्वीकृत — .ics उपयोग करें।' : 'Permission denied — use .ics reminder instead.'
                    : isHi ? 'यह ब्राउज़र वेब नोटिफिकेशन सपोर्ट नहीं करता — .ics उपयोग करें।' : 'Not supported in this browser — use .ics reminder.'
              );
            }}
          >
            <Bell size={16} />
            {isHi ? 'ब्राउज़र अलर्ट चालू करें' : 'Enable Browser Alerts'}
          </button>
        </div>
        {notifStatus && <p style={{ fontSize: '0.8rem', color: 'var(--primary)', marginTop: 8 }}>{notifStatus}</p>}
      </div>
    </div>
  );
};
