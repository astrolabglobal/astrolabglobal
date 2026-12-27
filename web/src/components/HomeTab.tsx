import React from 'react';
import { PlayCircle, Hand, Compass, FileText, MessageCircle, Sparkles } from 'lucide-react';
import { SOLUTION_PACKAGES, buildWhatsAppLink, type SampleReportType } from '../data/packages';

interface Props {
  lang: 'en' | 'hi';
  onOpenTab: (tab: 'home' | 'tutorial' | 'jaap' | 'utilities' | 'account') => void;
  onOpenSample: (type: SampleReportType) => void;
}

export const HomeTab: React.FC<Props> = ({ lang, onOpenTab, onOpenSample }) => {
  const isHi = lang === 'hi';

  const sampleButtons: { type: SampleReportType; labelEn: string; labelHi: string; sub: string }[] = [
    { type: 'KUNDLI', labelEn: '1st Pt · Kundli Sample', labelHi: '1st Pt · कुंडली सैंपल', sub: 'PDF Preview' },
    { type: 'VASTU', labelEn: '2nd Pt · Vastu Sample', labelHi: '2nd Pt · वास्तु सैंपल', sub: 'PDF Preview' },
    { type: 'PALMISTRY', labelEn: 'Palmistry Sample', labelHi: 'हस्तरेखा सैंपल', sub: 'PDF Preview' },
    { type: 'NUMEROLOGY', labelEn: 'Numerology Sample', labelHi: 'अंक ज्योतिष सैंपल', sub: 'PDF + Lo Shu' },
  ];

  return (
    <div>
      {/* Hero Banner */}
      <section className="hero-card">
        <span className="hero-eyebrow">{isHi ? 'ज्योतिष + वास्तु + नाम जाप' : 'Astrology + Vastu + Jaap'}</span>
        <h1>{isHi ? 'Astrolab△E — जीवन का वैज्ञानिक त्रिभुज' : 'Astrolab△E — Triangle of Life'}</h1>
        <p>
          {isHi
            ? '108-चरणों का वैदिक विश्लेषण, 16-दिशात्मक वास्तु व 32 प्रवेश द्वार जांच, प्राकृतिक हाथ 108 नाम जाप ट्यूटोरियल और 12 भाषाओं में एनिमेटेड गाइड।'
            : '108-step Vedic astrology diagnostics, 16-zone Vastu & 32 entry gate checks, natural-hand 108 Naam Jaap guide, and 12-language animated tutorials.'}
        </p>
        <div className="hero-actions">
          <button type="button" className="btn btn-primary" onClick={() => onOpenTab('tutorial')}>
            <PlayCircle size={18} />
            {isHi ? 'यह कैसे काम करता है?' : 'How It Works Video'}
          </button>
          <button type="button" className="btn btn-saffron" onClick={() => onOpenTab('jaap')}>
            <Hand size={18} />
            {isHi ? '108 नाम जाप शुरू करें' : 'Start 108 Naam Jaap'}
          </button>
          <button type="button" className="btn btn-outline" onClick={() => onOpenTab('utilities')}>
            <Compass size={18} />
            {isHi ? 'यूटिलिटी टूल्स' : 'Open Utilities'}
          </button>
        </div>
      </section>

      {/* Good News Offer Box — seamless smiling thumbs-up image, NO circle border, NO extra bottom chips */}
      <section className="good-news-card" aria-label="Good News 50% Family Offer">
        <div className="good-news-badge">{isHi ? '★ शुभ समाचार · GOOD NEWS ★' : '★ GOOD NEWS · शुभ समाचार ★'}</div>
        <h2 className="good-news-title">
          {isHi
            ? '3 माह या उससे अधिक फैमिली पैकेज पर 50% की छूट + एक सरप्राइज़!'
            : 'Get 50% Discount + A Surprise on 3 Months or Above Family Package!'}
        </h2>
        <p className="good-news-copy">
          {isHi
            ? 'अपने परिवार के लिए 3 माह, 6 माह या 1 वर्ष का फैमिली पैकेज चुनें और तुरंत 50% छूट के साथ एक विशेष सरप्राइज़ उपहार पाएँ।'
            : 'Choose a 3 Months, 6 Months, or 1 Year family package today and unlock a 50% discount plus a special surprise waiting for you.'}
        </p>
        <img
          src="/images/good-news-thumbsup.jpg"
          alt="Smiling thumbs up celebration"
          className="good-news-thumbsup"
        />
      </section>

      {/* Sample Report PDF Preview Buttons */}
      <div className="section-heading">
        <h2>{isHi ? 'सैंपल PDF रिपोर्ट देखें' : 'Preview Sample PDF Reports'}</h2>
        <span className="chip chip-gold">
          <FileText size={13} /> {isHi ? 'नमूना फ़ाइल' : 'Sample File'}
        </span>
      </div>
      <div className="grid-4">
        {sampleButtons.map((btn) => (
          <button
            key={btn.type}
            type="button"
            className="card"
            style={{ marginBottom: 0, textAlign: 'left', padding: 14, borderColor: '#e5d4bf' }}
            onClick={() => onOpenSample(btn.type)}
          >
            <div style={{ fontWeight: 800, fontSize: '0.86rem', color: '#5C3522' }}>
              {isHi ? btn.labelHi : btn.labelEn}
            </div>
            <div style={{ fontSize: '0.72rem', color: '#7D5A44', marginTop: 4 }}>{btn.sub}</div>
          </button>
        ))}
      </div>

      {/* All 5 Recharge / Solution Packages */}
      <div className="section-heading">
        <h2>{isHi ? 'सभी 5 समाधान पैकेज' : 'All 5 Solution Packages'}</h2>
        <span className="chip chip-green">
          <Sparkles size={13} /> {isHi ? '2 सप्ताह से 1 वर्ष' : '2 Weeks to 1 Year'}
        </span>
      </div>
      <div className="grid-3">
        {SOLUTION_PACKAGES.map((pkg) => (
          <div key={pkg.id} className={`pkg-card ${pkg.familyOffer ? 'featured' : ''}`}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 6 }}>
              <span style={{ fontWeight: 800, fontSize: '0.94rem' }}>{isHi ? pkg.titleHi : pkg.titleEn}</span>
              {pkg.familyOffer && (
                <span className="chip chip-green">{isHi ? '50% ऑफर' : '50% Off'}</span>
              )}
              {pkg.recommended && !pkg.familyOffer && (
                <span className="chip chip-gold">{isHi ? 'लोकप्रिय' : 'Starter'}</span>
              )}
            </div>
            <div className="pkg-price">{pkg.priceLabel}</div>
            <div style={{ fontSize: '0.8rem', color: 'var(--text-dim)' }}>
              {isHi ? pkg.durationLabelHi : pkg.durationLabelEn}
            </div>
            <a
              href={buildWhatsAppLink(
                `Namaste Astrolabe Team, I want to start the ${pkg.titleEn} (${pkg.priceLabel})${pkg.familyOffer ? ' with the 50% Family Offer + Surprise' : ''}.`
              )}
              target="_blank"
              rel="noopener noreferrer"
              className="btn btn-green btn-sm"
              style={{ marginTop: 'auto' }}
            >
              <MessageCircle size={15} />
              {isHi ? 'WhatsApp पर बुक करें' : 'Book on WhatsApp'}
            </a>
          </div>
        ))}
      </div>
    </div>
  );
};
