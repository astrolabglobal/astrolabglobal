import React from 'react';
import { X, FileText } from 'lucide-react';
import type { SampleReportType } from '../data/packages';

interface Props {
  type: SampleReportType | null;
  lang: 'en' | 'hi';
  onClose: () => void;
}

const META: Record<SampleReportType, { file: string; titleEn: string; titleHi: string; rows: [string, string, string][] }> = {
  KUNDLI: {
    file: 'Astrolabe_Kundli_Sample_Report.pdf',
    titleEn: '1st Pt — Weak Kundli & 108-Step Diagnostic Report',
    titleHi: 'प्रथम बिंदु — कमजोर कुंडली एवं 108-चरण रिपोर्ट',
    rows: [
      ['Lagna / Ascendant', 'Virgo (14°22′) · Hasta-2', 'Moderate — Lord Mercury'],
      ['Moon (Chandra)', 'Capricorn (08°10′) · Uttara Ashadha', 'Needs Balance (Red -> Green)'],
      ['Saturn (Shani) Dasha', 'Sade Sati Phase · House 6', 'Remedy: Saturday lamp + Jaap'],
      ['KP 2-7-11 Significators', 'Wealth & Family Harmony', 'Favourable after 84-day cycle'],
    ],
  },
  VASTU: {
    file: 'Astrolabe_Vastu_16_32_Sample.pdf',
    titleEn: '2nd Pt — Weak Vastu 16-Zone & 32-Gate Audit',
    titleHi: 'द्वितीय बिंदु — कमजोर वास्तु 16-दिशा व 32-द्वार ऑडिट',
    rows: [
      ['Main Entry Gate', 'S3 / S4 Check (32 Padas)', 'Verified — Brass Swastika'],
      ['North / North-East', 'White Colour Balance', 'Recommended — Keep clutter-free'],
      ['Toilet Seat Zone', 'SW / NE Element Audit', 'Apply colour strip balancing'],
      ['Corner Cut / Extended', '16-Zone Floor Geometry', 'Metal pyramid correction'],
    ],
  },
  PALMISTRY: {
    file: 'Astrolabe_Palmistry_LalKitab_Sample.pdf',
    titleEn: 'Palmistry & Lal Kitab 5-Mount Report',
    titleHi: 'हस्तरेखा एवं लाल किताब 5-पर्वत रिपोर्ट',
    rows: [
      ['Jupiter Mount (Guru)', 'Career & Wisdom Flow', 'Strong — Thursday tilak'],
      ['Sun Mount (Surya)', 'Respect & Authority', 'Moderate — Morning water'],
      ['Mercury Mount (Budh)', 'Business & Speech', 'Active — Green fodder Wed'],
      ['Venus Mount (Shukra)', 'Family Peace & Health', 'Supportive — Cleanliness'],
    ],
  },
  NUMEROLOGY: {
    file: 'Astrolabe_Numerology_LoShu_Sample.pdf',
    titleEn: 'Numerology & 3×3 Lo Shu Grid Report',
    titleHi: 'अंक ज्योतिष एवं 3×3 लो-शु ग्रिड रिपोर्ट',
    rows: [
      ['Mulank (Driver No.)', '3 (Jupiter)', 'Leadership & Growth'],
      ['Bhagyank (Destiny No.)', '6 (Venus)', 'Family Harmony & Comfort'],
      ['Missing Numbers', '4, 8', 'Balance via Vastu & Remedies'],
      ['Lucky Colour / Day', 'Yellow / Thursday', 'High vibration alignment'],
    ],
  },
};

export const SamplePdfModal: React.FC<Props> = ({ type, lang, onClose }) => {
  if (!type) return null;
  const info = META[type];

  return (
    <div className="modal-backdrop" role="dialog" aria-modal="true" aria-label={info.file}>
      <div className="pdf-modal">
        <div className="pdf-toolbar">
          <div style={{ display: 'flex', alignItems: 'center', gap: 8, minWidth: 0 }}>
            <FileText size={18} />
            <span style={{ fontWeight: 700, fontSize: '0.84rem', overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
              {info.file}
            </span>
          </div>
          <button
            type="button"
            onClick={onClose}
            aria-label="Close sample preview"
            style={{ background: 'rgba(255,255,255,0.2)', border: 'none', color: '#fff', borderRadius: 8, width: 38, height: 38, display: 'flex', alignItems: 'center', justifyContent: 'center' }}
          >
            <X size={18} />
          </button>
        </div>

        <div className="pdf-sheet">
          <div className="pdf-stamp">★ SAMPLE FILE · नमूना फ़ाइल ★</div>
          <div style={{ borderBottom: '2px solid #5C3522', paddingBottom: 10, marginBottom: 12 }}>
            <div style={{ fontWeight: 900, fontSize: '1.1rem', color: '#5C3522' }}>ASTROLAB△E — TRIANGLE OF LIFE</div>
            <div style={{ fontWeight: 700, fontSize: '0.92rem', marginTop: 2 }}>
              {lang === 'hi' ? info.titleHi : info.titleEn}
            </div>
            <div style={{ fontSize: '0.75rem', color: '#6b7280', marginTop: 4 }}>
              {lang === 'hi'
                ? 'यह केवल एक नमूना फ़ाइल है। वास्तविक रिपोर्ट पात्र फैमिली पैकेज (3M+ / 5 पैकेज) सक्रिय होने पर तैयार होती है।'
                : 'Preview only. Actual personalized PDF reports unlock when your eligible 3M+ Family Package (5 packages) is active.'}
            </div>
          </div>

          <table className="pdf-table">
            <thead>
              <tr>
                <th>{lang === 'hi' ? 'पैरामीटर' : 'Parameter'}</th>
                <th>{lang === 'hi' ? 'नमूना रीडिंग' : 'Sample Reading'}</th>
                <th>{lang === 'hi' ? 'सुझाव / स्थिति' : 'Guidance / Status'}</th>
              </tr>
            </thead>
            <tbody>
              {info.rows.map(([k, v, g]) => (
                <tr key={k}>
                  <td style={{ fontWeight: 700 }}>{k}</td>
                  <td>{v}</td>
                  <td>{g}</td>
                </tr>
              ))}
            </tbody>
          </table>

          {type === 'NUMEROLOGY' && (
            <div style={{ marginTop: 14 }}>
              <div style={{ textAlign: 'center', fontWeight: 800, fontSize: '0.84rem', color: '#5C3522' }}>
                {lang === 'hi' ? 'नमूना 3×3 लो-शु ग्रिड' : 'Sample 3×3 Lo Shu Grid'}
              </div>
              <div className="loshu-grid">
                {['—', '9', '2', '3', '5', '7', '—', '1', '6'].map((val, idx) => (
                  <div key={idx} className={`loshu-cell ${val === '—' ? 'missing' : ''}`}>
                    {val}
                  </div>
                ))}
              </div>
            </div>
          )}

          <div style={{ marginTop: 14, paddingTop: 10, borderTop: '1px solid #e5e7eb', fontSize: '0.72rem', color: '#6b7280', textAlign: 'center' }}>
            Astrolab△E Sample Output Sheet · Non-downloadable preview · Contact WhatsApp +91 98558 92912
          </div>
        </div>
      </div>
    </div>
  );
};
