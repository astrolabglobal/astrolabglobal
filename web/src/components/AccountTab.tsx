import React, { useEffect, useState } from 'react';
import type { User } from 'firebase/auth';
import { LogIn, LogOut, Cloud, ShieldCheck, Clock } from 'lucide-react';
import {
  isFirebaseConfigured,
  signInWithGoogleSmart,
  logoutUser,
  subscribeUserCharts,
  subscribeUserPackages,
  type SharedChartRecord,
  type MasterPackageRecord,
} from '../lib/firebase';

interface Props {
  lang: 'en' | 'hi';
  user: User | null;
}

export const AccountTab: React.FC<Props> = ({ lang, user }) => {
  const isHi = lang === 'hi';
  const [charts, setCharts] = useState<SharedChartRecord[]>([]);
  const [packages, setPackages] = useState<MasterPackageRecord[]>([]);
  const [error, setError] = useState('');
  const [now, setNow] = useState(Date.now());

  useEffect(() => {
    const id = window.setInterval(() => setNow(Date.now()), 1000);
    return () => window.clearInterval(id);
  }, []);

  useEffect(() => {
    if (!user || !isFirebaseConfigured) {
      setCharts([]);
      setPackages([]);
      return;
    }
    const unsub1 = subscribeUserCharts(user.uid, setCharts, setError);
    const unsub2 = subscribeUserPackages(user.uid, setPackages, setError);
    return () => {
      unsub1();
      unsub2();
    };
  }, [user]);

  const formatCountdown = (startMs: number, durationDays: number) => {
    const end = startMs + Math.max(1, durationDays) * 86400000;
    const rem = Math.max(0, end - now);
    if (rem === 0) return isHi ? 'पूर्ण' : 'Completed';
    const d = Math.floor(rem / 86400000);
    const h = Math.floor((rem % 86400000) / 3600000);
    const m = Math.floor((rem % 3600000) / 60000);
    const s = Math.floor((rem % 60000) / 1000);
    return `${d}d ${String(h).padStart(2, '0')}h ${String(m).padStart(2, '0')}m ${String(s).padStart(2, '0')}s`;
  };

  return (
    <div>
      <div className="card">
        <div style={{ display: 'flex', alignItems: 'center', gap: 10, marginBottom: 8 }}>
          <Cloud size={22} color="#5C3522" />
          <h2 className="card-title" style={{ margin: 0 }}>
            {isHi ? 'अकाउंट और क्लाउड सिंक' : 'Account & Cloud Sync'}
          </h2>
        </div>

        {!isFirebaseConfigured && (
          <div className="banner-ios" style={{ marginBottom: 12 }}>
            <div>
              <strong>{isHi ? 'Firebase सेटअप लंबित है' : 'Firebase Web Setup Pending'}:</strong>{' '}
              {isHi
                ? 'क्लाउड साइन-इन सक्षम करने के लिए GitHub Secrets में VITE_FIREBASE_API_KEY और VITE_FIREBASE_WEB_APP_ID जोड़ें।'
                : 'Add VITE_FIREBASE_API_KEY and VITE_FIREBASE_WEB_APP_ID in GitHub Secrets / .env to activate Google Sign-In & Firestore sync.'}
            </div>
          </div>
        )}

        {user ? (
          <div style={{ display: 'flex', flexWrap: 'wrap', justifyContent: 'space-between', alignItems: 'center', gap: 12 }}>
            <div>
              <div style={{ fontWeight: 800 }}>{user.displayName || 'Astrolabe User'}</div>
              <div style={{ fontSize: '0.84rem', color: 'var(--text-muted)' }}>{user.email}</div>
            </div>
            <button type="button" className="btn btn-outline btn-sm" onClick={logoutUser}>
              <LogOut size={15} /> {isHi ? 'साइन आउट' : 'Sign Out'}
            </button>
          </div>
        ) : (
          <button
            type="button"
            className="btn btn-primary"
            disabled={!isFirebaseConfigured}
            onClick={async () => {
              setError('');
              try {
                await signInWithGoogleSmart();
              } catch (e) {
                setError(e instanceof Error ? e.message : 'Sign-in failed.');
              }
            }}
          >
            <LogIn size={17} />
            {isHi ? 'Google से साइन इन करें' : 'Sign in with Google'}
          </button>
        )}

        {error && <p style={{ fontSize: '0.82rem', color: 'var(--red)', marginTop: 8 }}>{error}</p>}
      </div>

      {/* Synced Packages */}
      {user && (
        <div className="card">
          <div style={{ display: 'flex', alignItems: 'center', gap: 8, marginBottom: 10 }}>
            <Clock size={18} color="#D97706" />
            <h3 className="card-title" style={{ margin: 0 }}>{isHi ? 'आपके पैकेज व समाधान घड़ी' : 'Your Packages & Solution Clock'}</h3>
          </div>
          {packages.length === 0 ? (
            <p className="card-sub">{isHi ? 'अभी कोई सक्रिय पैकेज रिकॉर्ड नहीं है।' : 'No package records synced yet.'}</p>
          ) : (
            packages.map((pkg) => (
              <div key={pkg.id} className="pkg-card" style={{ marginBottom: 10, borderColor: pkg.paymentConfirmed ? 'var(--pay-green)' : 'var(--pay-yellow)' }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 8 }}>
                  <strong>{pkg.personName} · {pkg.packageTitle}</strong>
                  <span className={`chip ${pkg.paymentConfirmed ? 'chip-green' : 'chip-yellow'}`}>
                    {pkg.paymentConfirmed ? (isHi ? 'पुष्ट' : 'Confirmed') : (isHi ? 'प्रतीक्षित' : 'Pending')}
                  </span>
                </div>
                <div className="mono" style={{ fontSize: '0.9rem', fontWeight: 800, color: 'var(--primary)' }}>
                  {pkg.confirmed && pkg.confirmedAtMillis
                    ? formatCountdown(pkg.confirmedAtMillis, pkg.durationDays)
                    : isHi ? 'सक्रिय होने की प्रतीक्षा' : 'Awaiting activation'}
                </div>
              </div>
            ))
          )}
        </div>
      )}

      {/* Synced Charts */}
      {user && (
        <div className="card">
          <h3 className="card-title">{isHi ? 'सहेजी गई कुंडलियाँ (Android सिंक)' : 'Saved Kundlis (Synced with Android)'}</h3>
          {charts.length === 0 ? (
            <p className="card-sub">{isHi ? 'यूटिलिटी टैब से नई कुंडली सहेजें।' : 'Save a birth chart in the Utilities tab to sync it here.'}</p>
          ) : (
            charts.map((c) => (
              <div key={c.id} className="pkg-card" style={{ marginBottom: 8 }}>
                <strong>{c.name}</strong>
                <span style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>
                  {c.day}/{c.month}/{c.year} · {String(c.hour).padStart(2, '0')}:{String(c.minute).padStart(2, '0')} · {c.locationName}
                </span>
              </div>
            ))
          )}
        </div>
      )}

      {/* Legal & Play Console Trust Box */}
      <div className="card">
        <div style={{ display: 'flex', alignItems: 'center', gap: 8, marginBottom: 8 }}>
          <ShieldCheck size={18} color="#1B8A4E" />
          <h3 className="card-title" style={{ margin: 0 }}>{isHi ? 'गोपनीयता एवं सहायता' : 'Privacy & Legal'}</h3>
        </div>
        <div style={{ display: 'flex', flexWrap: 'wrap', gap: 10 }}>
          <a href="/privacy" className="btn btn-outline btn-sm">Privacy Policy</a>
          <a href="/terms" className="btn btn-outline btn-sm">Terms of Service</a>
          <a href="/delete-account" className="btn btn-outline btn-sm">Delete Account & Data</a>
        </div>
      </div>
    </div>
  );
};
