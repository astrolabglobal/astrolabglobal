import React, { useEffect, useState } from 'react';
import type { User } from 'firebase/auth';
import { Home, PlayCircle, Hand, Compass, UserCircle, Globe, RefreshCw, Share, X } from 'lucide-react';
import { subscribeAuth } from './lib/firebase';
import type { SampleReportType } from './data/packages';
import { HomeTab } from './components/HomeTab';
import { TutorialTab } from './components/TutorialTab';
import { JaapTab } from './components/JaapTab';
import { UtilitiesTab } from './components/UtilitiesTab';
import { AccountTab } from './components/AccountTab';
import { SamplePdfModal } from './components/SamplePdfModal';

type TabId = 'home' | 'tutorial' | 'jaap' | 'utilities' | 'account';

export const App: React.FC = () => {
  const [tab, setTab] = useState<TabId>('home');
  const [lang, setLang] = useState<'en' | 'hi'>('en');
  const [user, setUser] = useState<User | null>(null);
  const [sampleModal, setSampleModal] = useState<SampleReportType | null>(null);
  const [waitingWorker, setWaitingWorker] = useState<ServiceWorker | null>(null);
  const [showIosTip, setShowIosTip] = useState(false);

  useEffect(() => {
    return subscribeAuth(setUser);
  }, []);

  useEffect(() => {
    const isIos = /iPad|iPhone|iPod/.test(navigator.userAgent);
    const isStandalone =
      window.matchMedia('(display-mode: standalone)').matches ||
      Boolean((navigator as Navigator & { standalone?: boolean }).standalone);
    const dismissed = localStorage.getItem('astrolabe_ios_tip_dismissed') === '1';
    if (isIos && !isStandalone && !dismissed) {
      setShowIosTip(true);
    }
  }, []);

  useEffect(() => {
    if (!('serviceWorker' in navigator)) return;
    const onSwUpdate = (ev: Event) => {
      const worker = (ev as CustomEvent<ServiceWorker>).detail;
      if (worker) setWaitingWorker(worker);
    };
    window.addEventListener('astrolabe-sw-update', onSwUpdate);
    return () => window.removeEventListener('astrolabe-sw-update', onSwUpdate);
  }, []);

  const navItems: { id: TabId; labelEn: string; labelHi: string; Icon: React.FC<{ size?: number }> }[] = [
    { id: 'home', labelEn: 'Home', labelHi: 'होम', Icon: Home },
    { id: 'tutorial', labelEn: 'What? How?', labelHi: 'कैसे?', Icon: PlayCircle },
    { id: 'jaap', labelEn: 'Jaap', labelHi: 'जाप', Icon: Hand },
    { id: 'utilities', labelEn: 'Utilities', labelHi: 'टूल्स', Icon: Compass },
    { id: 'account', labelEn: 'Account', labelHi: 'अकाउंट', Icon: UserCircle },
  ];

  const handleApplyUpdate = () => {
    if (waitingWorker) {
      waitingWorker.postMessage({ type: 'SKIP_WAITING' });
    }
    window.location.reload();
  };

  return (
    <div className="app-shell">
      <header className="top-bar">
        <div className="brand-group">
          <img src="/images/app-icon.jpg" alt="Astrolab△E logo" className="brand-icon" />
          <div>
            <div className="brand-title">Astrolab△E</div>
            <div className="brand-sub">Triangle of Life · {user ? 'Synced' : 'Web App'}</div>
          </div>
        </div>
        <div className="top-actions">
          <button
            type="button"
            className="lang-toggle"
            onClick={() => setLang((l) => (l === 'en' ? 'hi' : 'en'))}
          >
            <Globe size={15} />
            {lang === 'en' ? 'हिंदी' : 'English'}
          </button>
        </div>
      </header>

      <div className="body-frame">
        {/* Desktop / Tablet Side Rail */}
        <nav className="side-rail" aria-label="Primary navigation">
          {navItems.map(({ id, labelEn, labelHi, Icon }) => (
            <button
              key={id}
              type="button"
              className={`nav-item ${tab === id ? 'active' : ''}`}
              onClick={() => setTab(id)}
            >
              <Icon size={20} />
              <span>{lang === 'hi' ? labelHi : labelEn}</span>
            </button>
          ))}
        </nav>

        <main className="main-content">
          {waitingWorker && (
            <div className="banner-update" role="status">
              <span>{lang === 'hi' ? 'नया अपडेट उपलब्ध है!' : 'A new update is ready!'}</span>
              <button type="button" className="btn btn-green btn-sm" onClick={handleApplyUpdate}>
                <RefreshCw size={14} /> {lang === 'hi' ? 'रीफ्रेश करें' : 'Refresh'}
              </button>
            </div>
          )}

          {showIosTip && (
            <div className="banner-ios">
              <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                <Share size={16} />
                <span>
                  {lang === 'hi'
                    ? 'iPhone ऐप जैसा अनुभव: Safari Share → Add to Home Screen दबाएँ।'
                    : 'Install on iPhone: tap Safari Share → Add to Home Screen.'}
                </span>
              </div>
              <button
                type="button"
                aria-label="Dismiss iPhone install tip"
                onClick={() => {
                  setShowIosTip(false);
                  localStorage.setItem('astrolabe_ios_tip_dismissed', '1');
                }}
                style={{ background: 'transparent', border: 'none', color: 'var(--primary)', padding: 6 }}
              >
                <X size={16} />
              </button>
            </div>
          )}

          {tab === 'home' && (
            <HomeTab
              lang={lang}
              onOpenTab={setTab}
              onOpenSample={setSampleModal}
            />
          )}
          {tab === 'tutorial' && <TutorialTab />}
          {tab === 'jaap' && <JaapTab lang={lang} />}
          {tab === 'utilities' && <UtilitiesTab lang={lang} user={user} />}
          {tab === 'account' && <AccountTab lang={lang} user={user} />}

          <footer className="app-footer">
            <div className="footer-links">
              <a href="/privacy">Privacy Policy</a>
              <a href="/terms">Terms</a>
              <a href="/delete-account">Delete Account</a>
            </div>
            <div>Astrolab△E — He is King and Kind · Contact: 888healthcaresystems@gmail.com</div>
          </footer>
        </main>
      </div>

      {/* Mobile / iPhone Bottom Navigation */}
      <nav className="bottom-nav" aria-label="Bottom navigation">
        {navItems.map(({ id, labelEn, labelHi, Icon }) => (
          <button
            key={id}
            type="button"
            className={`nav-item ${tab === id ? 'active' : ''}`}
            onClick={() => setTab(id)}
          >
            <Icon size={20} />
            <span>{lang === 'hi' ? labelHi : labelEn}</span>
          </button>
        ))}
      </nav>

      <SamplePdfModal type={sampleModal} lang={lang} onClose={() => setSampleModal(null)} />
    </div>
  );
};
