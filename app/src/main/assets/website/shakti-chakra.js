/* Astrolab△E — Shakti Chakra Software (Built on Sarva Bhadra Chakra Engine & Light Rules)
 * Replaces the 9x9 SBC grid with the custom Nakshatra–Hindi Mantra–Navamsha–Rashi Wheel.
 * Features:
 *  - Exact same SBC calculations, 28/27 Nakshatra mode, Benefic/Malefic nature & 3-direction Vedha Light Rules
 *  - Lord colors everywhere: Saturn=Black, Venus=Light Grey, Rahu/Ketu=No Color, Sun=Orange, Moon=White,
 *    Jupiter=Yellow, Mercury=Green, Mars=Red
 *  - 27 merged 4-pada Hindi (Devanagari) Mantras, short Nakshatra ring with big curved names, 108 exact Navamsha/Sub-Lord sectors
 *  - Maximized 12 Rashi circle ring & 12 inner 185x185 Rashi boxes with big Rashi numbers (1–12) + names
 *  - Planets placed directly on exact wheel degree/Nakshatra/Navamsha AND inside their inner Rashi boxes
 *  - Interactive glowing SVG Light Rays (Front/Sammukha solid, Left/Vama dashed, Right/Dakshina dotted; Green=+ / Red=-)
 *  - All 540 India & World cities searchable dropdown + full datalist
 *  - Quick Transit Stepper, Master DB Client Import, Saved Presets & Printable A4 PDF with Wheel
 */
(function (global) {
  "use strict";

  const PRESET_KEY = "astrolabe_shakti_software_presets_v1";
  const PLANETS = ["Sun","Moon","Mars","Mercury","Jupiter","Venus","Saturn","Rahu","Ketu"];
  const PL_ABBR = { Sun:"Su", Moon:"Mo", Mars:"Ma", Mercury:"Me", Jupiter:"Ju", Venus:"Ve", Saturn:"Sa", Rahu:"Ra", Ketu:"Ke" };
  const ZODIAC = ["Aries","Taurus","Gemini","Cancer","Leo","Virgo","Libra","Scorpio","Sagittarius","Capricorn","Aquarius","Pisces"];
  const ZOD_SHORT = ["Ar","Ta","Ge","Cn","Le","Vi","Li","Sc","Sg","Cp","Aq","Pi"];

  // Updated planet colors matching the wheel legend
  const PL_STYLE = {
    Sun:     { bg:"#F97316", fg:"#111111", stroke:"#0F172A" },
    Moon:    { bg:"#FFFFFF", fg:"#111111", stroke:"#0F172A" },
    Mars:    { bg:"#DC2626", fg:"#FFFFFF", stroke:"#0F172A" },
    Mercury: { bg:"#22C55E", fg:"#111111", stroke:"#0F172A" },
    Jupiter: { bg:"#FACC15", fg:"#111111", stroke:"#0F172A" },
    Venus:   { bg:"#D1D5DB", fg:"#111111", stroke:"#0F172A" },
    Saturn:  { bg:"#000000", fg:"#FFFFFF", stroke:"#E2E8F0" },
    Rahu:    { bg:"#FFFFFF", fg:"#111111", stroke:"#475569", dash:true },
    Ketu:    { bg:"#FFFFFF", fg:"#111111", stroke:"#475569", dash:true }
  };

  const SBC_REMEDIES = {
    Sun: "Offer water (Arghya) to rising Sun daily; respect father; avoid ego clashes & donate wheat/jaggery on Sunday.",
    Moon: "Keep a small solid silver piece; drink water in silver cup; respect mother & practice calm breathing on Monday.",
    Mars: "Avoid anger & rushed decisions; offer sweet roti/jaggery on Tuesday; recite Hanuman Chalisa.",
    Mercury: "Double-check contracts/documents; feed green fodder to cows & donate green moong on Wednesday.",
    Jupiter: "Honor elders/gurus; apply saffron/turmeric tilak & donate chana dal on Thursday.",
    Venus: "Keep living space clean & fragrant; respect spouse; donate white sweets on Friday.",
    Saturn: "Be patient & disciplined; light mustard oil diya under Peepal tree Saturday evening; serve workers.",
    Rahu: "Avoid rumors/shortcuts & North-East clutter; keep silver square/elephant & feed birds bajra.",
    Ketu: "Practice 108 Naam Jaap daily; feed black-and-white dog; offer prayers to Lord Ganesha."
  };

  // ==================== WHEEL CONSTANTS (Matches created nakshatra-rashi-wheel.svg) ====================
  const W = 1980, H = 1980;
  const CX = 990.0, CY = 990.0;
  const START_DEG = 240.0; // 0° Mesh (Ashvini Pada 1) at 11 o'clock
  const NAK_STEP = 360.0 / 27.0;
  const SUB_STEP = 360.0 / 108.0;

  const R_PLANET_BASE = 942.0;
  const R_LORD_OUT   = 888.0, R_LORD_IN   = 842.0;
  const R_MANTRA_OUT = 842.0, R_MANTRA_IN = 760.0;
  const R_NAK_OUT    = 760.0, R_NAK_IN    = 692.0;
  const R_NAV_OUT    = 692.0, R_NAV_IN    = 652.0;
  const R_SUB_OUT    = 652.0, R_SUB_IN    = 612.0;
  const R_RASHI_OUT  = 612.0, R_RASHI_IN  = 532.0;
  const R_RAY_ANCHOR = 532.0; // Rays & target markers anchor along Rashi/wheel inner edge

  const GRID_SIZE = 740.0;
  const CELL = GRID_SIZE / 4.0; // 185.0
  const GX0 = CX - GRID_SIZE / 2.0;
  const GY0 = CY - GRID_SIZE / 2.0;

  const LORDS = {
    Sy: ["Surya / Sun",     "#F97316", "#111111", "#0F172A"],
    Ch: ["Chandra / Moon",  "#FFFFFF", "#111111", "#0F172A"],
    Gu: ["Guru / Jupiter",  "#FACC15", "#111111", "#0F172A"],
    Ra: ["Rahu",            "#FFFFFF", "#111111", "#0F172A"],
    Bu: ["Budha / Mercury", "#22C55E", "#111111", "#0F172A"],
    Sk: ["Shukra / Venus",  "#D1D5DB", "#111111", "#0F172A"],
    Ke: ["Ketu",            "#FFFFFF", "#111111", "#0F172A"],
    Sa: ["Shani / Saturn",  "#000000", "#FFFFFF", "#94A3B8"],
    Ma: ["Mangala / Mars",  "#DC2626", "#FFFFFF", "#0F172A"]
  };

  const NAK_LORD_CYCLE = ["Ke","Sk","Sy","Ch","Ma","Ra","Gu","Sa","Bu"];
  const RASHI_LORDS = ["Ma","Sk","Bu","Ch","Sy","Bu","Sk","Ma","Gu","Sa","Sa","Gu"];
  const RASHI_NAMES = ["Mesh","Vrishabh","Mithun","Karka","Simha","Kanya","Tula","Vrischika","Dhanus","Makara","Kumbha","Meena"];

  const NAK27 = [
    ["Ashvini",         "ॐ अश्विनीभ्यां",     "नमः"],
    ["Bharani",         "ॐ यमाय",             "नमः"],
    ["Krittika",        "ॐ अग्नये",           "नमः"],
    ["Rohini",          "ॐ प्रजापतये",        "नमः"],
    ["Mrigashirsha",    "ॐ सोमाय",            "नमः"],
    ["Ardra",           "ॐ रुद्राय",          "नमः"],
    ["Punarvasu",       "ॐ अदितये",           "नमः"],
    ["Pushya",          "ॐ बृहस्पतये",        "नमः"],
    ["Ashlesha",        "ॐ सर्पेभ्यो",        "नमः"],
    ["Magha",           "ॐ पितृभ्यो",         "नमः"],
    ["Purva Phalguni",  "ॐ भगाय",             "नमः"],
    ["Uttara Phalguni", "ॐ अर्यम्णे",         "नमः"],
    ["Hasta",           "ॐ सवित्रे",          "नमः"],
    ["Chitra",          "ॐ त्वष्ट्रे",        "नमः"],
    ["Svati",           "ॐ वायवे",            "नमः"],
    ["Vishakha",        "ॐ इन्द्राग्निभ्यां", "नमः"],
    ["Anuradha",        "ॐ मित्राय",          "नमः"],
    ["Jyeshtha",        "ॐ इन्द्राय",         "नमः"],
    ["Mula",            "ॐ निरृतये",          "नमः"],
    ["Purva Ashadha",   "ॐ अद्भ्यो",          "नमः"],
    ["Uttara Ashadha",  "ॐ विश्वेदेवेभ्यो",   "नमः"],
    ["Shravana",        "ॐ विष्णवे",          "नमः"],
    ["Dhanishta",       "ॐ वसुभ्यो",          "नमः"],
    ["Shatabhisha",     "ॐ वरुणाय",           "नमः"],
    ["Purva Bhadra",    "ॐ अजैकपादाय",       "नमः"],
    ["Uttara Bhadra",   "ॐ अहिर्बुध्न्याय",   "नमः"],
    ["Revati",          "ॐ पूष्णे",           "नमः"]
  ];

  // Map 28-Nak SBC index -> 27-Nak wheel midpoint angle
  function nak28ToAngle(ni28) {
    if (ni28 === 21) return START_DEG + 278.7778; // Abhijit: 276°40' .. 280°53'20"
    const n27 = ni28 > 21 ? ni28 - 1 : ni28;
    return START_DEG + (n27 + 0.5) * NAK_STEP;
  }
  function nak28ToIdx27(ni28) {
    if (ni28 === 21) return 20; // Shares Uttara Ashadha P4 boundary on 27-Nak wheel
    return ni28 > 21 ? ni28 - 1 : ni28;
  }
  function idx27ToNak28(i27) {
    return i27 >= 21 ? i27 + 1 : i27;
  }

  const GRID_CELLS = [
    [0,0,11],[1,0,0],[2,0,1],[3,0,2],
    [3,1,3],[3,2,4],
    [3,3,5],[2,3,6],[1,3,7],[0,3,8],
    [0,2,9],[0,1,10]
  ];

  const FONT_LATIN = "DejaVu Sans, Noto Sans, Arial, sans-serif";
  const FONT_HINDI = "Noto Sans Devanagari, Kohinoor Devanagari, Nirmala UI, Mangal, DejaVu Sans, sans-serif";

  const esc = (s) => String(s ?? "").replace(/[&<>"']/g, (c) => ({
    "&":"&amp;", "<":"&lt;", ">":"&gt;", '"':"&quot;", "'":"&#39;"
  }[c]));
  const normDeg = (d) => { let x = d % 360; if (x < 0) x += 360; return x; };
  const rad = (deg) => deg * Math.PI / 180;
  const pt = (r, deg) => [CX + r * Math.cos(rad(deg)), CY + r * Math.sin(rad(deg))];
  const isBottom = (mid) => { const m = normDeg(mid); return m > 0 && m < 180; };

  function sectorPath(rOut, rIn, a0, a1) {
    const [x1,y1] = pt(rOut, a0), [x2,y2] = pt(rOut, a1);
    const [x3,y3] = pt(rIn, a1),  [x4,y4] = pt(rIn, a0);
    const lg = (a1 - a0) > 180 ? 1 : 0;
    return `M ${x1.toFixed(1)},${y1.toFixed(1)} A ${rOut.toFixed(1)},${rOut.toFixed(1)} 0 ${lg},1 ${x2.toFixed(1)},${y2.toFixed(1)} L ${x3.toFixed(1)},${y3.toFixed(1)} A ${rIn.toFixed(1)},${rIn.toFixed(1)} 0 ${lg},0 ${x4.toFixed(1)},${y4.toFixed(1)} Z`;
  }
  function arcPath(r, a0, a1, padDeg, rev) {
    const sa0 = a0 + padDeg, sa1 = a1 - padDeg;
    if (!rev) {
      const [x1,y1] = pt(r, sa0), [x2,y2] = pt(r, sa1);
      return `M ${x1.toFixed(1)},${y1.toFixed(1)} A ${r.toFixed(1)},${r.toFixed(1)} 0 0,1 ${x2.toFixed(1)},${y2.toFixed(1)}`;
    }
    const [x1,y1] = pt(r, sa1), [x2,y2] = pt(r, sa0);
    return `M ${x1.toFixed(1)},${y1.toFixed(1)} A ${r.toFixed(1)},${r.toFixed(1)} 0 0,0 ${x2.toFixed(1)},${y2.toFixed(1)}`;
  }
  function hindiUnits(text) {
    let u = 0, pv = false;
    for (const ch of text) {
      const cp = ch.codePointAt(0);
      if (ch === " ") { u += 0.32; pv = false; }
      else if (cp === 0x094D) { u -= 0.12; pv = true; }
      else if ([0x0902,0x0901,0x093C,0x0941,0x0942,0x0943,0x0944,0x0947,0x0948,0x0945].includes(cp)) u += 0.06;
      else if ([0x093E,0x093F,0x0940,0x094B,0x094C,0x0903].includes(cp)) u += 0.34;
      else if (ch === "ॐ") u += 1.0;
      else { u += pv ? 0.62 : 0.85; pv = false; }
    }
    return Math.max(1, u);
  }
  const fitLatin = (txt, r, span, maxFs, minFs, padPx, cf) =>
    Math.max(minFs, Math.min(maxFs, Math.round((((r * rad(span) - padPx) / (txt.length * cf)) * 10)) / 10));
  const fitHindi = (txt, r, span, maxFs, minFs, padPx, uf) =>
    Math.max(minFs, Math.min(maxFs, Math.round((((r * rad(span) - padPx) / (hindiUnits(txt) * uf)) * 10)) / 10));
  const textArc = (pid, txt, fs, fill, ff) =>
    `<text font-family="${ff}" font-size="${fs}" font-weight="bold" fill="${fill}" text-anchor="middle" dominant-baseline="central"><textPath href="#${pid}" xlink:href="#${pid}" startOffset="50%">${esc(txt)}</textPath></text>`;

  // ==================== BUILD INTERACTIVE SHAKTI CHAKRA SVG ====================
  function buildShaktiWheelSvg(st, opts) {
    const uid = opts.uid || "skw";
    const rayMode = opts.rayMode || "all";
    const selectedPlanet = opts.selectedPlanet || "";
    const selectedNak27 = (opts.selectedNak27 !== undefined && opts.selectedNak27 !== null) ? opts.selectedNak27 : -1;
    const selectedRashi = (opts.selectedRashi !== undefined && opts.selectedRashi !== null) ? opts.selectedRashi : -1;
    const interactive = opts.interactive !== false;

    const sensByNak28 = {};
    st.sensitiveNaks.forEach((s) => { sensByNak28[s.nakIdx] = s; });
    const janma27 = nak28ToIdx27(st.natal.janmaNak);
    const karmaSens = st.sensitiveNaks.find((s) => s.offset === 10);
    const vainSens = st.sensitiveNaks.find((s) => s.offset === 23);
    const karma27 = karmaSens ? nak28ToIdx27(karmaSens.nakIdx) : -1;
    const vain27 = vainSens ? nak28ToIdx27(vainSens.nakIdx) : -1;

    const defs = [];
    const out = [];
    defs.push(`<filter id="${uid}_glow" x="-30%" y="-30%" width="160%" height="160%"><feGaussianBlur stdDeviation="3.5" result="b"/><feMerge><feMergeNode in="b"/><feMergeNode in="SourceGraphic"/></feMerge></filter>`);

    out.push(`<rect x="0" y="0" width="${W}" height="${H}" fill="#FFFFFF"/>`);

    // Subtle outer planet orbit track
    out.push(`<circle cx="${CX}" cy="${CY}" r="${R_PLANET_BASE}" fill="none" stroke="#e2e8f0" stroke-width="2" stroke-dasharray="6,6"/>`);

    // 1. Ring 1: Nakshatra Lords
    const rLordMid = (R_LORD_OUT + R_LORD_IN) / 2;
    for (let i = 0; i < 27; i++) {
      const a0 = START_DEG + i * NAK_STEP, a1 = a0 + NAK_STEP, mid = (a0 + a1) / 2;
      const rev = isBottom(mid);
      const [lname, bg, fg, sk] = LORDS[NAK_LORD_CYCLE[i % 9]];
      const pid = `${uid}_l_${i}`;
      defs.push(`<path id="${pid}" d="${arcPath(rLordMid, a0, a1, 0.4, rev)}" fill="none"/>`);
      out.push(`<path d="${sectorPath(R_LORD_OUT, R_LORD_IN, a0, a1)}" fill="${bg}" stroke="${sk}" stroke-width="1.6"/>`);
      out.push(textArc(pid, lname, fitLatin(lname, rLordMid, NAK_STEP - 0.8, 18.5, 14, 14, 0.67), fg, FONT_LATIN));
    }

    // 2. Ring 2: Merged 4-pada Hindi Mantra
    const rMC = (R_MANTRA_OUT + R_MANTRA_IN) / 2;
    for (let i = 0; i < 27; i++) {
      const a0 = START_DEG + i * NAK_STEP, a1 = a0 + NAK_STEP, mid = (a0 + a1) / 2;
      const rev = isBottom(mid);
      const r1 = rev ? rMC - 19 : rMC + 19;
      const r2 = rev ? rMC + 19 : rMC - 19;
      const [, m1, m2] = NAK27[i];
      const bg = i % 2 === 0 ? "#FFFBEB" : "#FEF3C7";
      out.push(`<path d="${sectorPath(R_MANTRA_OUT, R_MANTRA_IN, a0, a1)}" fill="${bg}" stroke="#1F2937" stroke-width="1.6"/>`);
      defs.push(`<path id="${uid}_m1_${i}" d="${arcPath(r1, a0, a1, 0.35, rev)}" fill="none"/>`);
      defs.push(`<path id="${uid}_m2_${i}" d="${arcPath(r2, a0, a1, 0.35, rev)}" fill="none"/>`);
      out.push(textArc(`${uid}_m1_${i}`, m1, fitHindi(m1, r1, NAK_STEP - 0.7, 24.5, 18.5, 14, 1.18), "#7C2D12", FONT_HINDI));
      out.push(textArc(`${uid}_m2_${i}`, m2, 22.0, "#111827", FONT_HINDI));
    }

    // 3. Ring 3: Short Nakshatra Name ring (clickable, highlighted for Janma/Karma/Vainashika)
    const rNC = (R_NAK_OUT + R_NAK_IN) / 2;
    for (let i = 0; i < 27; i++) {
      const a0 = START_DEG + i * NAK_STEP, a1 = a0 + NAK_STEP, mid = (a0 + a1) / 2;
      const rev = isBottom(mid);
      const rTop = rev ? rNC - 15 : rNC + 15;
      const rBot = rev ? rNC + 15 : rNC - 15;
      const [nname] = NAK27[i];
      let bg = i % 2 === 0 ? "#FFFFFF" : "#F8FAFC";
      let sk = "#0F172A", sw = 1.6;
      if (i === janma27) { bg = "#FDE68A"; sk = "#B45309"; sw = 3.2; }
      else if (i === vain27) { bg = "#FECACA"; sk = "#B91C1C"; sw = 2.8; }
      else if (i === karma27) { bg = "#BBF7D0"; sk = "#15803D"; sw = 2.8; }
      if (i === selectedNak27) { sk = "#1D4ED8"; sw = 4.2; }
      const clk = interactive ? ` onclick="window.AstrolabeShaktiSoft._clickNak(${i})" style="cursor:pointer;"` : "";
      out.push(`<path d="${sectorPath(R_NAK_OUT, R_NAK_IN, a0, a1)}" fill="${bg}" stroke="${sk}" stroke-width="${sw}"${clk}/>`);
      defs.push(`<path id="${uid}_n1_${i}" d="${arcPath(rTop, a0, a1, 0.35, rev)}" fill="none"/>`);
      defs.push(`<path id="${uid}_n2_${i}" d="${arcPath(rBot, a0, a1, 0.35, rev)}" fill="none"/>`);
      const parts = nname.split(" ");
      if (parts.length === 2) {
        const l1 = `${i + 1} ${parts[0]}`, l2 = parts[1];
        out.push(textArc(`${uid}_n1_${i}`, l1, fitLatin(l1, rTop, NAK_STEP - 0.7, 20, 16.5, 14, 0.67), "#0F172A", FONT_LATIN));
        out.push(textArc(`${uid}_n2_${i}`, l2, fitLatin(l2, rBot, NAK_STEP - 0.7, 20, 16.5, 14, 0.67), "#0F172A", FONT_LATIN));
      } else {
        out.push(textArc(`${uid}_n1_${i}`, String(i + 1), 17.5, "#334155", FONT_LATIN));
        out.push(textArc(`${uid}_n2_${i}`, nname, fitLatin(nname, rBot, NAK_STEP - 0.7, 22.5, 17.5, 14, 0.67), "#0F172A", FONT_LATIN));
      }
    }

    // 4 & 5. Ring 4 (Navamsha 1..12) & Ring 5 (Sub-Lord) — Exact 108 aligned sectors
    const rNavMid = (R_NAV_OUT + R_NAV_IN) / 2;
    const rSubMid = (R_SUB_OUT + R_SUB_IN) / 2;
    for (let p = 0; p < 108; p++) {
      const a0 = START_DEG + p * SUB_STEP, a1 = a0 + SUB_STEP, mid = (a0 + a1) / 2;
      const nm = normDeg(mid);
      const rot = (nm >= 90 && nm < 270) ? nm + 180 : nm;
      const navNum = (p % 12) + 1;
      const lkey = RASHI_LORDS[navNum - 1];
      const [, bg, fg, sk] = LORDS[lkey];
      out.push(`<path d="${sectorPath(R_NAV_OUT, R_NAV_IN, a0, a1)}" fill="${bg}" stroke="${sk}" stroke-width="1.2"/>`);
      const [nx, ny] = pt(rNavMid, mid);
      out.push(`<text x="${nx.toFixed(1)}" y="${ny.toFixed(1)}" transform="rotate(${rot.toFixed(1)},${nx.toFixed(1)},${ny.toFixed(1)})" font-family="${FONT_LATIN}" font-size="16.5" font-weight="bold" fill="${fg}" text-anchor="middle" dominant-baseline="central">${navNum}</text>`);
      out.push(`<path d="${sectorPath(R_SUB_OUT, R_SUB_IN, a0, a1)}" fill="${bg}" stroke="${sk}" stroke-width="1.2"/>`);
      const [sx, sy] = pt(rSubMid, mid);
      out.push(`<text x="${sx.toFixed(1)}" y="${sy.toFixed(1)}" transform="rotate(${rot.toFixed(1)},${sx.toFixed(1)},${sy.toFixed(1)})" font-family="${FONT_LATIN}" font-size="15.5" font-weight="bold" fill="${fg}" text-anchor="middle" dominant-baseline="central">${lkey}</text>`);
    }

    // 6. Ring 6: HUGE 12 Rashi Circle boxes (clickable)
    const rRashiMid = (R_RASHI_OUT + R_RASHI_IN) / 2;
    for (let k = 0; k < 12; k++) {
      const a0 = START_DEG + k * 30, a1 = a0 + 30, mid = (a0 + a1) / 2;
      const rev = isBottom(mid);
      const [, bg, fg, sk] = LORDS[RASHI_LORDS[k]];
      const isJanmaR = k === st.natal.janmaRashi;
      const isSelR = k === selectedRashi;
      const clk = interactive ? ` onclick="window.AstrolabeShaktiSoft._clickRashi(${k})" style="cursor:pointer;"` : "";
      const pid = `${uid}_ra_${k}`;
      const label = `${k + 1}  ${RASHI_NAMES[k]}`;
      defs.push(`<path id="${pid}" d="${arcPath(rRashiMid, a0, a1, 0.6, rev)}" fill="none"/>`);
      out.push(`<path d="${sectorPath(R_RASHI_OUT, R_RASHI_IN, a0, a1)}" fill="${bg}" stroke="${isSelR ? "#1D4ED8" : (isJanmaR ? "#F59E0B" : sk)}" stroke-width="${isSelR ? 5 : (isJanmaR ? 4 : 2.6)}"${clk}/>`);
      out.push(textArc(pid, label, fitLatin(label, rRashiMid, 28.8, 35, 26, 18, 0.63), fg, FONT_LATIN));
      if (isJanmaR) {
        const [dx, dy] = pt(R_RASHI_IN + 12, mid);
        out.push(`<circle cx="${dx.toFixed(1)}" cy="${dy.toFixed(1)}" r="8" fill="#F59E0B" stroke="#111827" stroke-width="2"/>`);
      }
    }

    // Crisp radial alignment lines
    for (let i = 0; i < 27; i++) {
      const ang = START_DEG + i * NAK_STEP;
      const [x1,y1] = pt(R_LORD_OUT, ang), [x2,y2] = pt(R_SUB_IN, ang);
      out.push(`<line x1="${x1.toFixed(1)}" y1="${y1.toFixed(1)}" x2="${x2.toFixed(1)}" y2="${y2.toFixed(1)}" stroke="#0F172A" stroke-width="2.2"/>`);
    }
    for (let k = 0; k < 12; k++) {
      const ang = START_DEG + k * 30;
      const [x1,y1] = pt(R_LORD_OUT, ang), [x2,y2] = pt(R_RASHI_IN, ang);
      out.push(`<line x1="${x1.toFixed(1)}" y1="${y1.toFixed(1)}" x2="${x2.toFixed(1)}" y2="${y2.toFixed(1)}" stroke="#0F172A" stroke-width="3.6"/>`);
      if (k === 10) {
        const [b1,c1] = pt(R_RASHI_OUT, ang), [b2,c2] = pt(R_RASHI_IN, ang);
        out.push(`<line x1="${b1.toFixed(1)}" y1="${c1.toFixed(1)}" x2="${b2.toFixed(1)}" y2="${c2.toFixed(1)}" stroke="#FFFFFF" stroke-width="2.2"/>`);
      }
    }
    [[R_LORD_OUT,3.2],[R_MANTRA_OUT,2.2],[R_NAK_OUT,2.2],[R_NAV_OUT,2.4],[R_SUB_OUT,2.0],[R_RASHI_OUT,3.0],[R_RASHI_IN,3.2]]
      .forEach(([r,sw]) => out.push(`<circle cx="${CX}" cy="${CY}" r="${r}" fill="none" stroke="#0F172A" stroke-width="${sw}"/>`));

    // 7. Inner 12 Square Rashi Boxes (185x185) — BIG Rashi # + Name + Transit Planets in that Rashi!
    const planetsByRashi = {};
    st.transit.planets.forEach((p) => {
      if (!planetsByRashi[p.signIdx]) planetsByRashi[p.signIdx] = [];
      planetsByRashi[p.signIdx].push(p);
    });

    GRID_CELLS.forEach(([col, row, ridx]) => {
      const rx = GX0 + col * CELL, ry = GY0 + row * CELL;
      const [, bg, fg] = LORDS[RASHI_LORDS[ridx]];
      const isJanmaR = ridx === st.natal.janmaRashi;
      const isSelR = ridx === selectedRashi;
      const nfs = RASHI_NAMES[ridx].length >= 8 ? 25.5 : 29.0;
      const occ = planetsByRashi[ridx] || [];
      const clk = interactive ? ` onclick="window.AstrolabeShaktiSoft._clickRashi(${ridx})" style="cursor:pointer;"` : "";
      out.push(`<rect x="${rx.toFixed(1)}" y="${ry.toFixed(1)}" width="${CELL.toFixed(1)}" height="${CELL.toFixed(1)}" fill="${bg}" stroke="${isSelR ? "#1D4ED8" : (isJanmaR ? "#F59E0B" : "#0F172A")}" stroke-width="${isSelR ? 5.5 : (isJanmaR ? 4.5 : 3.0)}"${clk}/>`);
      const numY = occ.length ? ry + CELL * 0.27 : ry + CELL * 0.36;
      const nameY = occ.length ? ry + CELL * 0.54 : ry + CELL * 0.72;
      out.push(`<text x="${(rx + CELL / 2).toFixed(1)}" y="${numY.toFixed(1)}" font-family="${FONT_LATIN}" font-size="48" font-weight="bold" fill="${fg}" text-anchor="middle" dominant-baseline="central" pointer-events="none">${ridx + 1}</text>`);
      out.push(`<text x="${(rx + CELL / 2).toFixed(1)}" y="${nameY.toFixed(1)}" font-family="${FONT_LATIN}" font-size="${nfs}" font-weight="bold" fill="${fg}" text-anchor="middle" dominant-baseline="central" pointer-events="none">${esc(RASHI_NAMES[ridx])}</text>`);
      if (occ.length) {
        const perRow = 3;
        occ.forEach((p, idx) => {
          const pr = Math.floor(idx / perRow), pc = idx % perRow;
          const rowCount = Math.min(perRow, occ.length - pr * perRow);
          const chipW = 48, chipH = 26, gap = 5;
          const totalW = rowCount * chipW + (rowCount - 1) * gap;
          const cx0 = rx + (CELL - totalW) / 2 + pc * (chipW + gap);
          const cy0 = ry + CELL * 0.67 + pr * (chipH + 4);
          const pst = PL_STYLE[p.name];
          const lbl = p.abbr + (p.isRetro && p.name !== "Rahu" && p.name !== "Ketu" ? "℞" : "");
          const isSelP = selectedPlanet === p.name;
          const pClk = interactive ? ` onclick="event.stopPropagation();window.AstrolabeShaktiSoft._selectPlanet('${p.name}')" style="cursor:pointer;"` : "";
          out.push(`<g${pClk}><rect x="${cx0.toFixed(1)}" y="${cy0.toFixed(1)}" width="${chipW}" height="${chipH}" rx="6" fill="${pst.bg}" stroke="${isSelP ? "#2563EB" : pst.stroke}" stroke-width="${isSelP ? 3 : 1.8}" ${pst.dash ? 'stroke-dasharray="4,2"' : ""}/><text x="${(cx0 + chipW/2).toFixed(1)}" y="${(cy0 + chipH/2).toFixed(1)}" font-family="${FONT_LATIN}" font-size="14" font-weight="bold" fill="${pst.fg}" text-anchor="middle" dominant-baseline="central">${lbl}</text></g>`);
        });
      }
    });
    // Crisp white line between black Saturn Makara & Kumbha inner boxes
    out.push(`<line x1="${(GX0 + 2).toFixed(1)}" y1="${(GY0 + 2 * CELL).toFixed(1)}" x2="${(GX0 + CELL - 2).toFixed(1)}" y2="${(GY0 + 2 * CELL).toFixed(1)}" stroke="#FFFFFF" stroke-width="2.2"/>`);

    // 8. Center 2x2 blank box (kept clean for crossing Light Rays!)
    out.push(`<rect x="${(GX0 + CELL).toFixed(1)}" y="${(GY0 + CELL).toFixed(1)}" width="${(CELL * 2).toFixed(1)}" height="${(CELL * 2).toFixed(1)}" fill="#FFFFFF" stroke="#0F172A" stroke-width="3.2"/>`);

    // 9. Exact 3-Direction SBC Light / Vedha Rays rendered cleanly across the wheel!
    const activePlanets = selectedPlanet ? st.transit.planets.filter((p) => p.name === selectedPlanet) : st.transit.planets;
    if (rayMode !== "none") {
      const rayLayer = [];
      activePlanets.forEach((p) => {
        if (rayMode === "benefic" && p.nature !== "benefic") return;
        if (rayMode === "malefic" && p.nature !== "malefic") return;
        const originAng = START_DEG + p.sid;
        const [ox, oy] = pt(R_RAY_ANCHOR, originAng);
        const rayColor = p.nature === "benefic" ? "#16a34a" : "#dc2626";
        const baseOp = selectedPlanet ? 0.92 : 0.36;
        const baseW = selectedPlanet ? 4.2 : 2.2;
        ["front","left","right"].forEach((dir) => {
          const hits = p.rays[dir] || [];
          const nakHits = hits.filter((h) => h.cell.type === "nak");
          if (rayMode === "sensitive") {
            const hitsSens = nakHits.some((h) =>
              h.cell.nakIdx === st.natal.janmaNak || (sensByNak28[h.cell.nakIdx]?.weight >= 2)
            );
            if (!hitsSens) return;
          }
          const dash = dir === "front" ? "" : (dir === "left" ? 'stroke-dasharray="14,8"' : 'stroke-dasharray="5,6"');
          nakHits.forEach((h) => {
            const tAng = nak28ToAngle(h.cell.nakIdx);
            const [tx, ty] = pt(R_RAY_ANCHOR, tAng);
            rayLayer.push(`<line x1="${ox.toFixed(1)}" y1="${oy.toFixed(1)}" x2="${tx.toFixed(1)}" y2="${ty.toFixed(1)}" stroke="${rayColor}" stroke-width="${baseW}" stroke-opacity="${baseOp}" ${dash} ${selectedPlanet ? `filter="url(#${uid}_glow)"` : ""}/>`);
            if (selectedPlanet) {
              rayLayer.push(`<circle cx="${tx.toFixed(1)}" cy="${ty.toFixed(1)}" r="9" fill="${rayColor}" stroke="#FFFFFF" stroke-width="2.5"/>`);
            }
          });
        });
      });
      out.push(`<g pointer-events="none">${rayLayer.join("")}</g>`);
    }

    // 10. Planets placed directly on their EXACT sidereal degree around the wheel + radial leader pin!
    // Stagger badge radii when two planets lie within 8° of each other so zero overlap ever happens.
    const sorted = st.transit.planets.slice().sort((a, b) => a.sid - b.sid);
    const placed = [];
    sorted.forEach((p) => {
      const ang = START_DEG + p.sid;
      let lane = 0;
      for (let t = 0; t < 4; t++) {
        const clash = placed.some((q) => {
          const d = Math.min(Math.abs(q.sid - p.sid), 360 - Math.abs(q.sid - p.sid));
          return d < 9.5 && q.lane === t;
        });
        if (!clash) { lane = t; break; }
        lane = t + 1;
      }
      const rBadge = R_PLANET_BASE + (lane % 2 === 0 ? 0 : 34) * (lane === 0 ? 0 : (lane % 2 === 1 ? 1 : -0.78));
      placed.push({ p, sid: p.sid, ang, lane, rBadge });
    });

    placed.forEach(({ p, ang, rBadge }) => {
      const pst = PL_STYLE[p.name];
      const isSelP = selectedPlanet === p.name;
      const [px, py] = pt(R_LORD_OUT, ang);
      const [ix, iy] = pt(R_RASHI_IN, ang);
      const [bx, by] = pt(rBadge, ang);
      const degInSign = Math.floor(p.sid % 30);
      const retro = (p.isRetro && p.name !== "Rahu" && p.name !== "Ketu") ? "℞" : "";
      const pClk = interactive ? ` onclick="window.AstrolabeShaktiSoft._selectPlanet('${p.name}')" style="cursor:pointer;"` : "";
      const rayDot = p.nature === "benefic" ? "#16a34a" : "#dc2626";
      // Subtle degree pin line from outer badge right through Nakshatra/Mantra/Navamsha to exact Rashi edge
      out.push(`<line x1="${bx.toFixed(1)}" y1="${by.toFixed(1)}" x2="${px.toFixed(1)}" y2="${py.toFixed(1)}" stroke="${isSelP ? "#2563EB" : rayDot}" stroke-width="${isSelP ? 4 : 2.6}"/>`);
      if (isSelP) {
        out.push(`<line x1="${px.toFixed(1)}" y1="${py.toFixed(1)}" x2="${ix.toFixed(1)}" y2="${iy.toFixed(1)}" stroke="#2563EB" stroke-width="3.2" stroke-dasharray="8,5" pointer-events="none"/>`);
      }
      // Small exact degree dot right on inner Rashi ring edge
      out.push(`<circle cx="${ix.toFixed(1)}" cy="${iy.toFixed(1)}" r="${isSelP ? 10 : 7}" fill="${pst.bg}" stroke="${rayDot}" stroke-width="2.6" pointer-events="none"/>`);
      // Crisp outer planet badge (shows planet + exact degree in Rashi)
      out.push(`<g${pClk}>
        <circle cx="${bx.toFixed(1)}" cy="${by.toFixed(1)}" r="${isSelP ? 31 : 27}" fill="${pst.bg}" stroke="${isSelP ? "#2563EB" : rayDot}" stroke-width="${isSelP ? 5 : 3.5}" ${pst.dash ? 'stroke-dasharray="7,3"' : ""}/>
        <text x="${bx.toFixed(1)}" y="${(by - 6).toFixed(1)}" font-family="${FONT_LATIN}" font-size="16" font-weight="bold" fill="${pst.fg}" text-anchor="middle" dominant-baseline="central">${p.abbr}${retro}</text>
        <text x="${bx.toFixed(1)}" y="${(by + 11).toFixed(1)}" font-family="${FONT_LATIN}" font-size="11.5" font-weight="bold" fill="${pst.fg}" text-anchor="middle" dominant-baseline="central">${degInSign}°</text>
      </g>`);
    });

    return `<svg xmlns="http://www.w3.org/2000/svg" xmlns:xlink="http://www.w3.org/1999/xlink" viewBox="0 0 ${W} ${H}" width="100%" style="max-width:780px;height:auto;display:block;margin:0 auto;background:#fff;border-radius:12px;" role="img" aria-label="Shakti Chakra Live Wheel">
      <defs>${defs.join("")}</defs>
      ${out.join("")}
    </svg>`;
  }

  // ==================== UI STATE ====================
  let _hostId = null;
  let _subTab = "wheel";
  let _rayMode = "all"; // all | sensitive | benefic | malefic | none
  let _selectedPlanet = "";
  let _selectedNak27 = -1;
  let _selectedRashi = -1;
  let _customNameCheck = "";
  let _lastState = null;

  const todayStr = () => {
    const d = new Date();
    return `${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,"0")}-${String(d.getDate()).padStart(2,"0")}`;
  };
  const nowTimeStr = () => {
    const d = new Date();
    return `${String(d.getHours()).padStart(2,"0")}:${String(d.getMinutes()).padStart(2,"0")}`;
  };

  let _cfg = {
    name: "Bhuvnesh",
    birthDate: "1975-08-19",
    birthTime: "14:55",
    city: "Hoshiarpur, Punjab, India",
    lat: 31.5143,
    lon: 75.9115,
    tz: 330,
    transitDate: todayStr(),
    transitTime: nowTimeStr(),
    ayanamsha: "lahiri",
    includeAbhijit: true
  };

  function getPresets() {
    try { return JSON.parse(localStorage.getItem(PRESET_KEY) || "[]") || []; } catch (_) { return []; }
  }
  function savePresets(list) {
    try { localStorage.setItem(PRESET_KEY, JSON.stringify(list.slice(0, 40))); } catch (_) {}
  }
  function getMasterEntries() {
    try {
      const ws = global.AstrolabeWebData?.ensureWebState?.();
      return (ws && Array.isArray(ws.entries)) ? ws.entries : [];
    } catch (_) { return []; }
  }

  function injectStyles() {
    if (document.getElementById("shaktiSoftStyles")) return;
    const st = document.createElement("style");
    st.id = "shaktiSoftStyles";
    st.textContent = `
      .sk-wrap{display:flex;flex-direction:column;gap:12px;}
      .sk-hdr{background:linear-gradient(135deg,#4c1d95,#7c2d12 58%,#26160e);color:#fff;padding:14px 16px;border-radius:14px;border:2px solid #ffd54f;}
      .sk-hdr h3{margin:0;color:#ffd54f;font-size:1.18rem;}
      .sk-form{display:grid;grid-template-columns:repeat(auto-fit,minmax(140px,1fr));gap:8px;background:#fff8eb;border:1.5px solid #d4a33b;border-radius:12px;padding:11px;}
      .sk-fld{display:flex;flex-direction:column;gap:3px;}
      .sk-fld label{font-size:0.7rem;font-weight:800;color:#4c1d95;text-transform:uppercase;}
      .sk-fld input,.sk-fld select{padding:6px 8px;border:1.5px solid #c4b5fd;border-radius:8px;font-size:0.82rem;background:#fff;color:#26160e;font-weight:700;width:100%;box-sizing:border-box;}
      .sk-city-wrap{position:relative;grid-column:span 2;}
      @media(max-width:520px){.sk-city-wrap{grid-column:span 1;}}
      .sk-city-dd{position:absolute;top:calc(100% + 2px);left:0;right:0;max-height:240px;overflow-y:auto;background:#fff;border:2px solid #4c1d95;border-radius:10px;box-shadow:0 10px 24px rgba(0,0,0,0.22);z-index:60;display:none;}
      .sk-city-dd.open{display:block;}
      .sk-city-opt{display:flex;justify-content:space-between;align-items:center;gap:8px;width:100%;text-align:left;padding:8px 10px;border:none;border-bottom:1px solid #e5e7eb;background:#fff;color:#1e293b;font-size:0.8rem;font-weight:700;cursor:pointer;min-height:40px;}
      .sk-city-opt:hover,.sk-city-opt:focus{background:#f5f3ff;outline:none;}
      .sk-city-opt small{color:#6d28d9;font-weight:700;white-space:nowrap;font-size:0.7rem;}
      .sk-subtabs{display:flex;flex-wrap:wrap;gap:6px;border-bottom:2px solid #e5e1dc;padding-bottom:8px;}
      .sk-stab{min-height:38px;padding:6px 12px;border-radius:999px;border:1.5px solid #c4bdb6;background:#fff;color:#26160e;font-size:0.79rem;font-weight:800;cursor:pointer;}
      .sk-stab.active{background:#4c1d95;border-color:#ffd54f;color:#ffd54f;}
      .sk-board-wrap{width:100%;border:2.5px solid #26160e;border-radius:14px;overflow:hidden;background:#fff;padding:6px;box-sizing:border-box;}
      .sk-card{background:#fff;border:1.5px solid #cbd5e1;border-radius:12px;padding:12px;}
      .sk-card h4{margin:0 0 8px;color:#26160e;font-size:0.94rem;border-bottom:1.5px solid #f0e8dd;padding-bottom:4px;}
      .sk-tbl-wrap{overflow-x:auto;}
      .sk-tbl{width:100%;border-collapse:collapse;font-size:0.78rem;}
      .sk-tbl th{background:#4c1d95;color:#ffd54f;padding:7px 6px;text-align:left;white-space:nowrap;}
      .sk-tbl td{padding:6px;border-bottom:1px solid #e2e8f0;vertical-align:top;}
      .sk-grid2{display:grid;grid-template-columns:repeat(auto-fit,minmax(300px,1fr));gap:12px;align-items:start;}
    `;
    document.head.appendChild(st);
  }

  function renderWheelView(st) {
    const svg = buildShaktiWheelSvg(st, {
      uid: "skwLive",
      rayMode: _rayMode,
      selectedPlanet: _selectedPlanet,
      selectedNak27: _selectedNak27,
      selectedRashi: _selectedRashi,
      interactive: true
    });

    let inspector = "";
    if (_selectedPlanet) {
      const p = st.transit.planets.find((x) => x.name === _selectedPlanet);
      if (p) {
        const pst = PL_STYLE[p.name];
        const fmtDir = (arr) => arr.filter((h) => h.cell.type === "nak" || h.cell.type === "rashi" || h.cell.type === "swara" || h.cell.type === "akshara").map((h) => h.cell.full || h.cell.label).join(", ") || "—";
        const navIdx = Math.floor((p.sid % 360) / (360 / 108)) % 12;
        inspector = `<div class="sk-card" style="border-color:${p.nature === "benefic" ? "#16a34a" : "#dc2626"};">
          <h4><span style="display:inline-block;padding:2px 8px;border-radius:6px;background:${pst.bg};color:${pst.fg};border:1.5px solid ${pst.stroke};margin-right:6px;">${p.abbr}</span>${p.name}${p.isRetro && p.name !== "Rahu" && p.name !== "Ketu" ? " ℞ (Retrograde)" : " (Direct)"} · ${p.nature.toUpperCase()}</h4>
          <div style="font-size:0.81rem;line-height:1.55;">
            <strong>Transit Rashi:</strong> ${p.signIdx + 1} ${RASHI_NAMES[p.signIdx]} (${ZODIAC[p.signIdx]} ${(p.sid % 30).toFixed(2)}°) · <strong>Navamsha:</strong> ${navIdx + 1} ${RASHI_NAMES[navIdx]}<br/>
            <strong>Transit Nakshatra:</strong> ${p.nakName} · <strong>Ray Color:</strong> <span style="color:${p.nature === "benefic" ? "#15803d" : "#b91c1c"};font-weight:800;">${p.nature === "benefic" ? "Green (Benefic)" : "Red (Malefic)"}</span><br/>
            <strong>Front (Sammukha) Ray:</strong> ${fmtDir(p.rays.front)}<br/>
            <strong>Left (Vama) Ray:</strong> ${fmtDir(p.rays.left)}<br/>
            <strong>Right (Dakshina) Ray:</strong> ${fmtDir(p.rays.right)}
          </div>
          <button type="button" class="btn btn-xs btn-outline" style="margin-top:8px;" onclick="window.AstrolabeShaktiSoft._selectPlanet('')">Show All Planets</button>
        </div>`;
      }
    } else if (_selectedNak27 >= 0) {
      const ni28 = idx27ToNak28(_selectedNak27);
      const pos = global.AstrolabeSbcSoft?.SBC_GRID ? null : null;
      const sGrid = global.AstrolabeSbcSoft?.SBC_GRID;
      let cell = null;
      if (sGrid) {
        for (let r = 0; r < 9; r++) for (let c = 0; c < 9; c++) if (sGrid[r][c].type === "nak" && sGrid[r][c].nakIdx === ni28) cell = sGrid[r][c];
      }
      const hits = cell ? (st.incoming[`${cell.r},${cell.c}`] || []) : [];
      const [nname, m1, m2] = NAK27[_selectedNak27];
      const occ = st.transit.planets.filter((p) => nak28ToIdx27(p.nakIdx) === _selectedNak27);
      inspector = `<div class="sk-card">
        <h4>Nakshatra Inspector: ${_selectedNak27 + 1}. ${esc(nname)} — <span style="color:#7C2D12;">${esc(m1)} ${esc(m2)}</span></h4>
        <div style="font-size:0.8rem;margin-bottom:6px;"><strong>Transiting Here:</strong> ${occ.map((p) => p.name).join(", ") || "None"}</div>
        ${hits.length ? `<div style="display:flex;flex-wrap:wrap;gap:4px;">${hits.map((h) => `<span style="padding:3px 8px;border-radius:999px;font-size:0.75rem;font-weight:800;background:${h.nature === "benefic" ? "#dcfce7" : "#fee2e2"};color:${h.nature === "benefic" ? "#166534" : "#991b1b"};">${h.planet} (${h.dir})</span>`).join("")}</div>` : `<div style="font-size:0.8rem;color:#6d4c41;">No direct Vedha light ray hitting this Nakshatra on ${esc(_cfg.transitDate)}.</div>`}
      </div>`;
    } else if (_selectedRashi >= 0) {
      const sGrid = global.AstrolabeSbcSoft?.SBC_GRID;
      let cell = null;
      if (sGrid) {
        for (let r = 0; r < 9; r++) for (let c = 0; c < 9; c++) if (sGrid[r][c].type === "rashi" && sGrid[r][c].signIdx === _selectedRashi) cell = sGrid[r][c];
      }
      const hits = cell ? (st.incoming[`${cell.r},${cell.c}`] || []) : [];
      const occ = st.transit.planets.filter((p) => p.signIdx === _selectedRashi);
      const lkey = RASHI_LORDS[_selectedRashi];
      inspector = `<div class="sk-card">
        <h4>Rashi Inspector: ${_selectedRashi + 1} ${esc(RASHI_NAMES[_selectedRashi])} (${ZODIAC[_selectedRashi]}) — Lord: ${esc(LORDS[lkey][0])}</h4>
        <div style="font-size:0.8rem;margin-bottom:6px;"><strong>Planets in this Rashi:</strong> ${occ.map((p) => `${p.name} (${(p.sid % 30).toFixed(1)}°)`).join(", ") || "Empty"}</div>
        ${hits.length ? `<div style="display:flex;flex-wrap:wrap;gap:4px;">${hits.map((h) => `<span style="padding:3px 8px;border-radius:999px;font-size:0.75rem;font-weight:800;background:${h.nature === "benefic" ? "#dcfce7" : "#fee2e2"};color:${h.nature === "benefic" ? "#166534" : "#991b1b"};">${h.planet} (${h.dir})</span>`).join("")}</div>` : `<div style="font-size:0.8rem;color:#6d4c41;">No direct Vedha hitting this Rashi on ${esc(_cfg.transitDate)}.</div>`}
      </div>`;
    } else {
      inspector = `<div class="sk-card">
        <h4>Click Any Planet, Nakshatra, or Rashi Box to Inspect Light Rays</h4>
        <div style="font-size:0.78rem;color:#475569;line-height:1.6;">
          <span style="display:inline-block;width:12px;height:12px;background:#FDE68A;border:1px solid #B45309;vertical-align:middle;"></span> Janma Nakshatra &nbsp;
          <span style="display:inline-block;width:12px;height:12px;background:#BBF7D0;border:1px solid #15803D;vertical-align:middle;"></span> Karma (10th) &nbsp;
          <span style="display:inline-block;width:12px;height:12px;background:#FECACA;border:1px solid #B91C1C;vertical-align:middle;"></span> Vainashika (23rd) &nbsp;
          <span style="display:inline-block;width:11px;height:11px;border-radius:50%;background:#F59E0B;border:1px solid #111;vertical-align:middle;"></span> Janma Rashi<br/>
          <strong style="color:#15803d;">━━ Solid / Dashed Green Beam</strong> = Benefic Light Ray &nbsp;|&nbsp;
          <strong style="color:#b91c1c;">━━ Red Beam</strong> = Malefic Light Ray (Front = Solid · Left = Dashed · Right = Dotted)<br/>
          <strong>Lord Colors:</strong> Sy Orange · Ch White · Gu Yellow · Bu Green · Ma Red · Sk Light Grey · Sa Black · Ra/Ke No Color
        </div>
      </div>`;
    }

    return `<div style="display:flex;flex-wrap:wrap;gap:5px;justify-content:center;margin-bottom:8px;">
      ${[["all","All Rays"],["sensitive","My Sensitive Only"],["benefic","Benefic Only"],["malefic","Malefic Only"],["none","Hide Rays"]].map(([m, l]) =>
        `<button type="button" class="btn btn-xs ${_rayMode === m ? "btn-green" : "btn-outline"}" onclick="window.AstrolabeShaktiSoft._setRayMode('${m}')">${l}</button>`).join("")}
    </div>
    <div style="display:flex;flex-wrap:wrap;gap:5px;justify-content:center;margin-bottom:10px;">
      <button type="button" class="btn btn-xs ${!_selectedPlanet ? "btn-brown" : "btn-outline"}" onclick="window.AstrolabeShaktiSoft._selectPlanet('')">All Planets</button>
      ${st.transit.planets.map((p) => {
        const pst = PL_STYLE[p.name];
        const isSel = _selectedPlanet === p.name;
        const r = p.isRetro && p.name !== "Rahu" && p.name !== "Ketu" ? "℞" : "";
        return `<button type="button" class="btn btn-xs" style="background:${pst.bg};color:${pst.fg};border:${isSel ? "2.5px solid #2563EB" : `1.5px ${pst.dash ? "dashed" : "solid"} ${pst.stroke}`};box-shadow:${isSel ? "0 0 0 2px #93c5fd" : "none"};" onclick="window.AstrolabeShaktiSoft._selectPlanet('${p.name}')">${p.abbr}${r} (${p.nature === "benefic" ? "+" : "−"})</button>`;
      }).join("")}
    </div>
    <div class="sk-board-wrap">${svg}</div>
    <div style="margin-top:10px;">${inspector}</div>`;
  }

  function renderSubView(st) {
    if (_subTab === "wheel") return renderWheelView(st);
    if (_subTab === "survey") return `<div id="skSurveyHost"></div>`;
    if (_subTab === "oracle") return `<div id="skOracleHost"></div>`;
    if (_subTab === "linker") return `<div id="skLinkerHost"></div>`;

    if (_subTab === "sensitive") {
      return `<div class="sk-card">
        <h4>🎯 16 Sensitive Nakshatras &amp; Tara Bala Light Ray Analysis (from Janma: ${st.natal.janmaNakName})</h4>
        <div class="sk-tbl-wrap"><table class="sk-tbl">
          <thead><tr><th>#</th><th>Point Name</th><th>Nakshatra</th><th>Meaning</th><th>Benefic (+)</th><th>Malefic (−)</th><th>Score</th></tr></thead>
          <tbody>
            ${st.sensitiveNaks.map((s) => `<tr>
              <td><strong>${s.offset}</strong></td>
              <td><strong>${esc(s.name)}</strong></td>
              <td>${esc(s.nakName)} <small>(${esc(s.nakHi)})</small></td>
              <td style="font-size:0.74rem;color:#475569;">${esc(s.meaning)}</td>
              <td style="color:#15803d;font-weight:800;">${s.hits.filter((h) => h.nature === "benefic").map((h) => h.abbr).concat(s.occupants.filter((o) => o.nature === "benefic").map((o) => o.abbr + "*")).join(", ") || "—"}</td>
              <td style="color:#b91c1c;font-weight:800;">${s.hits.filter((h) => h.nature === "malefic").map((h) => h.abbr).concat(s.occupants.filter((o) => o.nature === "malefic").map((o) => o.abbr + "*")).join(", ") || "—"}</td>
              <td><span style="padding:2px 8px;border-radius:999px;font-weight:900;background:${s.score >= 60 ? "#dcfce7" : s.score < 45 ? "#fee2e2" : "#fef3c7"};color:${s.score >= 60 ? "#166534" : s.score < 45 ? "#991b1b" : "#92400e"};">${s.score}%</span></td>
            </tr>`).join("")}
          </tbody>
        </table></div>
        <div style="margin-top:8px;font-size:0.76rem;color:#475569;">* Planet is directly transiting/occupying that Nakshatra.</div>
      </div>`;
    }

    if (_subTab === "table") {
      const fmtTargets = (arr) => arr.filter((h) => h.cell.type === "nak" || h.cell.type === "rashi" || h.cell.type === "tithi").map((h) => h.cell.full || h.cell.label).join(", ") || "—";
      return `<div class="sk-card">
        <h4>📋 Planet-by-Planet Exact Light / Vedha Table (${esc(_cfg.transitDate)} ${esc(_cfg.transitTime)})</h4>
        <div class="sk-tbl-wrap"><table class="sk-tbl">
          <thead><tr><th>Planet</th><th>Transit Nakshatra</th><th>Rashi &amp; Deg</th><th>Motion / Nature</th><th>Front (Sammukha)</th><th>Left (Vama)</th><th>Right (Dakshina)</th></tr></thead>
          <tbody>
            ${st.transit.planets.map((p) => {
              const pst = PL_STYLE[p.name];
              return `<tr>
                <td><span style="display:inline-block;padding:2px 7px;border-radius:5px;background:${pst.bg};color:${pst.fg};border:1px solid ${pst.stroke};font-weight:800;">${p.name}</span></td>
                <td><strong>${p.nakName}</strong></td>
                <td>${p.signIdx + 1} ${RASHI_NAMES[p.signIdx]} (${(p.sid % 30).toFixed(1)}°)</td>
                <td>${p.isRetro && p.name !== "Rahu" && p.name !== "Ketu" ? "℞ Retro" : "Direct"} · <strong style="color:${p.nature === "benefic" ? "#15803d" : "#b91c1c"};">${p.nature}</strong></td>
                <td style="font-size:0.73rem;">${fmtTargets(p.rays.front)}</td>
                <td style="font-size:0.73rem;">${fmtTargets(p.rays.left)}</td>
                <td style="font-size:0.73rem;">${fmtTargets(p.rays.right)}</td>
              </tr>`;
            }).join("")}
          </tbody>
        </table></div>
      </div>`;
    }

    if (_subTab === "namecheck") {
      const checkStr = _customNameCheck || _cfg.name;
      const cell = findAksharaCellLocal(checkStr);
      const hits = cell ? (st.incoming[`${cell.r},${cell.c}`] || []) : [];
      const bCount = hits.filter((h) => h.nature === "benefic").length;
      const mCount = hits.filter((h) => h.nature === "malefic").length;
      return `<div class="sk-card">
        <h4>👤 Personal Name, Business Brand &amp; City Akshara (First Sound) Vedha Checker</h4>
        <div style="display:flex;gap:8px;flex-wrap:wrap;margin-bottom:10px;">
          <input id="skNameCheckInput" value="${esc(checkStr)}" placeholder="Type any name, brand, or city..." style="flex:1;min-width:200px;padding:8px 10px;border:1.5px solid #c4b5fd;border-radius:8px;font-weight:700;" />
          <button type="button" class="btn btn-sm btn-green" onclick="window.AstrolabeShaktiSoft._runNameCheck()">Check Sound Vedha</button>
        </div>
        <div style="background:${bCount >= mCount ? "#f0fdf4" : "#fef2f2"};border:2px solid ${bCount >= mCount ? "#16a34a" : "#dc2626"};border-radius:12px;padding:12px;">
          <div style="font-size:1rem;font-weight:900;color:#26160e;">"${esc(checkStr)}" → Mapped to Cell: <span style="color:#4c1d95;">${esc(cell?.label || "—")} (${esc(cell?.hi || "")})</span> [${cell?.type?.toUpperCase() || "—"}]</div>
          <div style="font-size:0.84rem;margin-top:6px;">
            <strong>Benefic Rays (${bCount}):</strong> ${hits.filter((h) => h.nature === "benefic").map((h) => `${h.planet} (${h.dir})`).join(", ") || "None"}<br/>
            <strong>Malefic Rays (${mCount}):</strong> ${hits.filter((h) => h.nature === "malefic").map((h) => `${h.planet} (${h.dir})`).join(", ") || "None"}
          </div>
          <div style="margin-top:8px;font-weight:800;color:${bCount >= mCount ? "#166534" : "#991b1b"};">
            ${bCount > mCount ? "✓ Auspicious Support — Good time for branding, launches & key agreements!" :
              mCount > bCount ? "⚠ Caution — Active malefic light ray on starting sound. Avoid risky commitments or perform remedies." :
              "⚖ Balanced — Mixed or neutral planetary rays on this name sound."}
          </div>
        </div>
      </div>`;
    }

    if (_subTab === "forecast") {
      const dm = st.domains;
      const malPlanets = [...new Set(st.sensitiveNaks.filter((s) => s.weight >= 2).flatMap((s) =>
        s.hits.filter((h) => h.nature === "malefic").map((h) => h.planet)))];
      const bar = (label, val) => `<div style="margin-bottom:8px;">
        <div style="display:flex;justify-content:space-between;font-size:0.82rem;font-weight:800;"><span>${label}</span><span>${val}%</span></div>
        <div style="height:10px;background:#e5e7eb;border-radius:999px;overflow:hidden;"><div style="height:100%;width:${val}%;background:${val >= 62 ? "#16a34a" : val < 45 ? "#dc2626" : "#d97706"};"></div></div>
      </div>`;
      return `<div class="sk-grid2">
        <div class="sk-card">
          <h4>📊 Transit Life Domain Harmony (${esc(_cfg.transitDate)})</h4>
          <div style="text-align:center;font-size:2.1rem;font-weight:900;color:${dm.overall >= 60 ? "#166534" : dm.overall < 45 ? "#991b1b" : "#b45309"};margin-bottom:8px;">${dm.overall}% Overall</div>
          ${bar("Career & Status (Karma / Sadhaka / Abhisheka)", dm.career)}
          ${bar("Health & Vitality (Janma / Vainashika / Vadha)", dm.health)}
          ${bar("Wealth & Trade (Sampat / Samudayika / Mitra)", dm.wealth)}
          ${bar("Mind & Relationships (Adhana / Manasa / Sanghatika)", dm.mind)}
        </div>
        <div class="sk-card">
          <h4>🙏 Active Shakti Chakra Protection &amp; Remedies</h4>
          ${malPlanets.length ? malPlanets.map((pl) => {
            const pst = PL_STYLE[pl];
            return `<div style="background:#fff7ed;border-left:4px solid ${pst.bg === "#FFFFFF" ? "#64748b" : pst.bg};padding:7px 9px;border-radius:6px;margin-bottom:6px;font-size:0.79rem;">
              <strong>${pl} Light Ray Remedy:</strong> ${esc(SBC_REMEDIES[pl])}
            </div>`;
          }).join("") : `<div style="background:#dcfce7;padding:10px;border-radius:8px;font-weight:800;color:#166534;">✓ No heavy malefic light ray on your primary sensitive Nakshatras today!</div>`}
        </div>
      </div>`;
    }
    return "";
  }

  function findAksharaCellLocal(nameStr) {
    const grid = global.AstrolabeSbcSoft?.SBC_GRID;
    if (!grid) return null;
    const raw = String(nameStr || "").trim().toLowerCase();
    if (!raw) return null;
    const ch = raw[0];
    const devaMap = {
      "अ":"a","आ":"aa","इ":"i","ई":"ii","उ":"u","ऊ":"uu","ऋ":"ri","ए":"e","ऐ":"ai","ओ":"o","औ":"au",
      "क":"k","ख":"kh","ग":"g","घ":"gh","च":"ch","छ":"chh","ज":"j","झ":"jh","ट":"t","ठ":"th",
      "ड":"d","ढ":"dh","त":"t","थ":"th","द":"d","ध":"dh","न":"n","प":"p","फ":"ph","ब":"b","भ":"bh",
      "म":"m","य":"y","र":"r","ल":"l","व":"v","श":"sh","ष":"sh","स":"s","ह":"h"
    };
    const candidates = [devaMap[ch] || raw.slice(0, 3), raw.slice(0, 2), raw[0]];
    for (const test of candidates) {
      for (let r = 0; r < 9; r++) {
        for (let c = 0; c < 9; c++) {
          const cell = grid[r][c];
          if ((cell.type === "akshara" || cell.type === "swara") && cell.keys && cell.keys.includes(test)) return cell;
        }
      }
    }
    return grid[1][2];
  }

  function shiftTransitDays(deltaDays) {
    const dt = new Date(`${_cfg.transitDate}T12:00:00`);
    if (isNaN(dt.getTime())) return;
    dt.setDate(dt.getDate() + deltaDays);
    _cfg.transitDate = `${dt.getFullYear()}-${String(dt.getMonth()+1).padStart(2,"0")}-${String(dt.getDate()).padStart(2,"0")}`;
    render();
  }

  function readInputs() {
    const val = (id, fb) => { const el = document.getElementById(id); return el ? el.value : fb; };
    _cfg.name = val("skName", _cfg.name);
    _cfg.birthDate = val("skBDate", _cfg.birthDate);
    _cfg.birthTime = val("skBTime", _cfg.birthTime);
    _cfg.city = val("skCity", _cfg.city);
    _cfg.tz = Number(val("skTz", _cfg.tz));
    _cfg.transitDate = val("skTDate", _cfg.transitDate);
    _cfg.transitTime = val("skTTime", _cfg.transitTime);
    _cfg.ayanamsha = val("skAyan", _cfg.ayanamsha);
    _cfg.includeAbhijit = val("skAbhijit", "1") === "1";
  }

  function render() {
    const host = document.getElementById(_hostId);
    if (!host) return;
    if (!global.AstrolabeSbcSoft?.computeSbcState) {
      host.innerHTML = `<div class="notice err">Sarva Bhadra Chakra engine is required for Shakti Chakra light rules. Please refresh the page.</div>`;
      return;
    }
    injectStyles();
    const st = global.AstrolabeSbcSoft.computeSbcState(_cfg);
    _lastState = st;
    const entries = getMasterEntries();
    const presets = getPresets();
    const allCities = global.AstrolabeCities?.LIST || [];
    const cityOpts = allCities.map((c) => `<option value="${esc(c.label)}"></option>`).join("");

    host.innerHTML = `<div class="sk-wrap">
      <div class="sk-hdr">
        <div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:8px;">
          <div>
            <h3>🔥 Shakti Chakra (शक्ति चक्र) — Live Wheel &amp; Light Rays Software</h3>
            <div style="font-size:0.78rem;color:#fef3c7;">Nakshatra–Hindi Mantra–Navamsha–Rashi Wheel · Live Transit Planet Pins · SBC Vedha Light Rules · Tara Bala · Name Sound Checker</div>
          </div>
          <div style="display:flex;gap:6px;flex-wrap:wrap;">
            <button type="button" class="btn btn-xs btn-gold" onclick="window.AstrolabeShaktiSoft.savePreset()">💾 Save Profile</button>
            <button type="button" class="btn btn-xs btn-brown" onclick="window.AstrolabeShaktiSoft.printReport()">🖨 Print A4 PDF</button>
          </div>
        </div>
      </div>

      <div style="display:flex;gap:8px;flex-wrap:wrap;align-items:center;background:#fffbf5;border:1px solid #d6c5b3;border-radius:10px;padding:7px 10px;">
        <strong style="font-size:0.76rem;color:#4c1d95;">Quick Transit Stepper:</strong>
        <button type="button" class="btn btn-xs btn-outline" onclick="window.AstrolabeShaktiSoft._shift(-30)">−1M</button>
        <button type="button" class="btn btn-xs btn-outline" onclick="window.AstrolabeShaktiSoft._shift(-7)">−7D</button>
        <button type="button" class="btn btn-xs btn-outline" onclick="window.AstrolabeShaktiSoft._shift(-1)">−1D</button>
        <button type="button" class="btn btn-xs btn-green" onclick="window.AstrolabeShaktiSoft.setTransitNow()">Today Live</button>
        <button type="button" class="btn btn-xs btn-outline" onclick="window.AstrolabeShaktiSoft._shift(1)">+1D</button>
        <button type="button" class="btn btn-xs btn-outline" onclick="window.AstrolabeShaktiSoft._shift(7)">+7D</button>
        <button type="button" class="btn btn-xs btn-outline" onclick="window.AstrolabeShaktiSoft._shift(30)">+1M</button>
        ${entries.length ? `<select id="skImportMaster" style="padding:4px 8px;border:1.5px solid #c4b5fd;border-radius:7px;font-size:0.75rem;max-width:210px;">
          <option value="">📥 Load Client from Master DB...</option>
          ${entries.slice(0, 60).map((e, i) => `<option value="${i}">${esc(e.personName || "Client")} (${esc(e.birthDate || "—")})</option>`).join("")}
        </select>` : ""}
        ${presets.length ? `<select id="skLoadPreset" style="padding:4px 8px;border:1.5px solid #c4b5fd;border-radius:7px;font-size:0.75rem;max-width:185px;">
          <option value="">📂 Saved (${presets.length})</option>
          ${presets.map((p, i) => `<option value="${i}">${esc(p.name)} (${p.birthDate})</option>`).join("")}
        </select>` : ""}
      </div>

      <div class="sk-form">
        <div class="sk-fld"><label>Native / Brand Name</label><input id="skName" value="${esc(_cfg.name)}" /></div>
        <div class="sk-fld"><label>Birth Date</label><input id="skBDate" type="date" value="${esc(_cfg.birthDate)}" /></div>
        <div class="sk-fld"><label>Birth Time</label><input id="skBTime" type="time" value="${esc(_cfg.birthTime)}" /></div>
        <div class="sk-fld sk-city-wrap"><label>City (${allCities.length} India &amp; World Cities)</label><input id="skCity" list="skCityList" autocomplete="off" value="${esc(_cfg.city)}" placeholder="Search any city..." /><datalist id="skCityList">${cityOpts}</datalist><div id="skCityDd" class="sk-city-dd"></div></div>
        <div class="sk-fld"><label>TZ Min (IST=330)</label><input id="skTz" type="number" value="${esc(_cfg.tz)}" /></div>
        <div class="sk-fld"><label>Transit Date</label><input id="skTDate" type="date" value="${esc(_cfg.transitDate)}" /></div>
        <div class="sk-fld"><label>Transit Time</label><input id="skTTime" type="time" value="${esc(_cfg.transitTime)}" /></div>
        <div class="sk-fld"><label>Ayanamsha</label><select id="skAyan">
          <option value="lahiri" ${_cfg.ayanamsha === "lahiri" ? "selected" : ""}>Lahiri</option>
          <option value="kp_new" ${_cfg.ayanamsha === "kp_new" ? "selected" : ""}>KP New</option>
          <option value="raman" ${_cfg.ayanamsha === "raman" ? "selected" : ""}>B.V. Raman</option>
        </select></div>
        <div class="sk-fld"><label>Nakshatra Mode</label><select id="skAbhijit">
          <option value="1" ${_cfg.includeAbhijit ? "selected" : ""}>28 Nakshatra (Abhijit)</option>
          <option value="0" ${!_cfg.includeAbhijit ? "selected" : ""}>27 Nakshatra</option>
        </select></div>
        <div class="sk-fld" style="justify-content:flex-end;">
          <button type="button" class="btn btn-sm btn-gold" onclick="window.AstrolabeShaktiSoft.calculate()">🔥 Compute Shakti Chakra</button>
        </div>
      </div>

      <div style="display:flex;flex-wrap:wrap;gap:8px;font-size:0.78rem;background:#f5f3ff;border:1.5px solid #7c3aed;border-radius:10px;padding:7px 12px;font-weight:700;color:#4c1d95;">
        <span>🌟 Janma Nakshatra: <strong>${st.natal.janmaNakName}</strong></span>
        <span>· Janma Rashi: <strong>${st.natal.janmaRashi + 1} ${RASHI_NAMES[st.natal.janmaRashi]}</strong></span>
        <span>· Name Sound: <strong>${esc(st.natal.nameCell?.label || "—")} (${esc(st.natal.nameCell?.hi || "")})</strong></span>
        <span>· Birth Tithi: <strong>${st.natal.janmaTithi.group.key} (#${st.natal.janmaTithi.tithiNum})</strong></span>
        <span>· Transit Day: <strong>${st.transit.varaName} · ${st.transit.tTithi.paksha} #${st.transit.tTithi.tithiNum}</strong></span>
        <span>· Harmony: <strong>${st.domains.overall}%</strong></span>
      </div>

      <div class="sk-subtabs">
        ${[
          ["wheel","🔥 Live Shakti Wheel & Rays"],
          ["oracle","🎯 V4-90 Client Oracle"],
          ["linker","🔗 4×3 Feeder & Linker"],
          ["survey","📜 Birth Chart · Dasha & Survey"],
          ["sensitive","🎯 16 Sensitive Points & Tara"],
          ["table","📋 Planet Light / Vedha Table"],
          ["namecheck","👤 Name / Sound Checker"],
          ["forecast","📊 Forecast & Remedies"]
        ].map(([id, lbl]) => `<button type="button" class="sk-stab ${_subTab === id ? "active" : ""}" onclick="window.AstrolabeShaktiSoft._setSubTab('${id}')">${lbl}</button>`).join("")}
      </div>

      <div>${renderSubView(st)}</div>
    </div>`;

    const imp = document.getElementById("skImportMaster");
    if (imp) imp.onchange = (e) => {
      const idx = Number(e.target.value);
      if (isNaN(idx) || e.target.value === "") return;
      const en = entries[idx];
      if (!en) return;
      _cfg.name = en.personName || "Client";
      _cfg.birthDate = en.birthDate || _cfg.birthDate;
      const tp = global.AstrolabeEphemeris.parseTime24(String(en.birthTime || "08:30 AM"));
      _cfg.birthTime = `${String(tp.hour).padStart(2,"0")}:${String(tp.minute).padStart(2,"0")}`;
      _cfg.city = en.birthPlace || _cfg.city;
      const cr = global.AstrolabeEphemeris.resolveCoords({ place: _cfg.city, latitude: en.latitude, longitude: en.longitude, tzOffsetMin: en.tzOffsetMin });
      _cfg.lat = cr.lat; _cfg.lon = cr.lon; _cfg.tz = cr.tz;
      render();
    };
    const lp = document.getElementById("skLoadPreset");
    if (lp) lp.onchange = (e) => {
      const idx = Number(e.target.value);
      if (isNaN(idx) || e.target.value === "") return;
      if (presets[idx]) { _cfg = Object.assign({}, _cfg, presets[idx]); render(); }
    };

    const cityIn = document.getElementById("skCity");
    const cityDd = document.getElementById("skCityDd");
    const applyCityHit = (hit) => {
      if (!hit) return;
      _cfg.city = hit.label; _cfg.lat = hit.lat; _cfg.lon = hit.lon; _cfg.tz = hit.tz;
      if (cityIn) cityIn.value = hit.label;
      const tzEl = document.getElementById("skTz");
      if (tzEl) tzEl.value = hit.tz;
      if (cityDd) cityDd.classList.remove("open");
    };
    const renderCityDd = (q) => {
      if (!cityDd) return;
      const matches = global.AstrolabeCities?.search
        ? global.AstrolabeCities.search(q, 540, "all")
        : allCities.filter((c) => c.label.toLowerCase().includes(String(q || "").toLowerCase()));
      const shown = matches.slice(0, 120);
      if (!shown.length) {
        cityDd.innerHTML = `<div style="padding:10px;font-size:0.78rem;color:#64748b;">No matching city found. You can still type custom name &amp; TZ.</div>`;
      } else {
        cityDd.innerHTML = shown.map((c, idx) => `<button type="button" class="sk-city-opt" data-idx="${idx}"><span>${esc(c.label)}</span><small>${global.AstrolabeCities?.formatTz ? global.AstrolabeCities.formatTz(c.tz) : "TZ " + c.tz}</small></button>`).join("")
          + (matches.length > shown.length ? `<div style="padding:6px 10px;font-size:0.72rem;color:#4c1d95;background:#f5f3ff;text-align:center;font-weight:700;">Showing top ${shown.length} of ${matches.length} — keep typing to narrow down.</div>` : "");
        cityDd.querySelectorAll(".sk-city-opt").forEach((btn) => {
          btn.onmousedown = (ev) => {
            ev.preventDefault();
            applyCityHit(shown[Number(btn.dataset.idx)]);
          };
        });
      }
      cityDd.classList.add("open");
    };
    if (cityIn) {
      cityIn.onfocus = () => renderCityDd(cityIn.value === _cfg.city ? "" : cityIn.value);
      cityIn.oninput = () => renderCityDd(cityIn.value);
      cityIn.onblur = () => setTimeout(() => cityDd && cityDd.classList.remove("open"), 160);
      cityIn.onchange = () => {
        const hit = global.AstrolabeCities?.findByLabel?.(cityIn.value);
        if (hit) applyCityHit(hit);
      };
    }

    if (_subTab === "survey" && global.AstrolabeShaktiSurvey?.renderInto) {
      const sHost = document.getElementById("skSurveyHost");
      if (sHost) global.AstrolabeShaktiSurvey.renderInto(sHost, _cfg);
    }
    if (_subTab === "oracle" && global.AstrolabeV490Oracle?.renderInto) {
      const oHost = document.getElementById("skOracleHost");
      if (oHost) global.AstrolabeV490Oracle.renderInto(oHost, _cfg);
    }
    if (_subTab === "linker" && global.AstrolabeShaktiLinker?.mount) {
      global.AstrolabeShaktiLinker.mount("skLinkerHost");
    }
  }

  function printReport() {
    const st = _lastState || global.AstrolabeSbcSoft?.computeSbcState?.(_cfg);
    if (!st) return;
    const wheelSvg = buildShaktiWheelSvg(st, { uid: "skwPrt", rayMode: _rayMode, selectedPlanet: _selectedPlanet, interactive: false });
    const w = window.open("", "_blank", "width=980,height=820");
    if (!w) { alert("Please allow popups to print the Shakti Chakra Report."); return; }
    w.document.write(`<!DOCTYPE html><html><head><meta charset="utf-8"><title>Shakti Chakra Report - ${esc(_cfg.name)}</title>
      <style>body{font-family:Segoe UI,Arial,sans-serif;padding:18px;color:#1e293b;font-size:12px;}
      h1{margin:0;color:#4c1d95;} h2{margin:12px 0 6px;font-size:14px;border-bottom:2px solid #7c3aed;}
      table{width:100%;border-collapse:collapse;font-size:11px;margin-bottom:10px;}
      th{background:#4c1d95;color:#ffd54f;padding:5px;text-align:left;} td{padding:4px;border:1px solid #cbd5e1;}
      .wheel-box{max-width:600px;margin:10px auto;}
      @media print{button{display:none;}}</style></head><body>
      <button onclick="window.print()" style="float:right;padding:8px 14px;font-weight:bold;">🖨 Print / Save PDF</button>
      <h1>Astrolab△E — Shakti Chakra Report</h1>
      <div><strong>Native:</strong> ${esc(_cfg.name)} | <strong>DOB:</strong> ${esc(_cfg.birthDate)} ${esc(_cfg.birthTime)} | <strong>City:</strong> ${esc(_cfg.city)} | <strong>Transit:</strong> ${esc(_cfg.transitDate)} ${esc(_cfg.transitTime)}</div>
      <div><strong>Janma Nakshatra:</strong> ${st.natal.janmaNakName} | <strong>Janma Rashi:</strong> ${st.natal.janmaRashi + 1} ${RASHI_NAMES[st.natal.janmaRashi]} | <strong>Harmony:</strong> ${st.domains.overall}%</div>
      <div class="wheel-box">${wheelSvg}</div>
      <h2>16 Sensitive Points Light / Vedha Analysis</h2>
      <table><tr><th>#</th><th>Point</th><th>Nakshatra</th><th>Benefic</th><th>Malefic</th><th>Score</th></tr>
      ${st.sensitiveNaks.map((s) => `<tr><td>${s.offset}</td><td>${esc(s.name)}</td><td>${esc(s.nakName)}</td><td>${s.hits.filter((h) => h.nature === "benefic").map((h) => h.abbr).join(",") || "—"}</td><td>${s.hits.filter((h) => h.nature === "malefic").map((h) => h.abbr).join(",") || "—"}</td><td>${s.score}%</td></tr>`).join("")}</table>
      </body></html>`);
    w.document.close();
  }

  global.AstrolabeShaktiSoft = {
    mount(hostId) { _hostId = hostId; render(); },
    calculate() { readInputs(); render(); },
    setTransitNow() { _cfg.transitDate = todayStr(); _cfg.transitTime = nowTimeStr(); render(); },
    savePreset() {
      readInputs();
      const list = getPresets();
      list.unshift(Object.assign({}, _cfg, { savedAt: Date.now() }));
      savePresets(list);
      render();
      if (typeof global.toast === "function") global.toast("✓ Saved Shakti Chakra Profile preset!");
    },
    printReport,
    _setSubTab(t) { readInputs(); _subTab = t; render(); },
    _setRayMode(m) { _rayMode = m; render(); },
    _selectPlanet(p) { _selectedPlanet = (_selectedPlanet === p ? "" : p); _selectedNak27 = -1; _selectedRashi = -1; render(); },
    _clickNak(i27) { _selectedNak27 = (_selectedNak27 === i27 ? -1 : i27); _selectedPlanet = ""; _selectedRashi = -1; render(); },
    _clickRashi(ridx) { _selectedRashi = (_selectedRashi === ridx ? -1 : ridx); _selectedPlanet = ""; _selectedNak27 = -1; render(); },
    _shift: shiftTransitDays,
    _runNameCheck() { const el = document.getElementById("skNameCheckInput"); _customNameCheck = el ? el.value : ""; render(); },
    _jumpToDate(dateStr) { if (dateStr) _cfg.transitDate = dateStr; _subTab = "wheel"; render(); },
    _getCfg() { return Object.assign({}, _cfg); },
    buildShaktiWheelSvg
  };
})(typeof window !== "undefined" ? window : globalThis);
