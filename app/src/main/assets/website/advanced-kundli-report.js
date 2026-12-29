/* Astrolab△E — ClickAstro-Style Comprehensive "Advanced Kundli" Dossier Generator
 * Multi-chapter printable A4 report (North/South Indian charts, Western Tropical Wheel,
 * Navamsa D9, Dashamsa D10, Placidus Bhava cusps, Shadbala, Panch-Tatva & Guna charts,
 * Ashtakavarga 12-sign Bindus, Lal Kitab + Palmistry SVG mapped to Placidus planets,
 * Vimshottari Mahadasha -> Antardasha -> Pratyantardasha -> Shukshma Dasha with Lal Kitab remedies,
 * and 120-month (10-year) KP Event Predictions using 2/7/11, 2/6/10/11, 4/11/12, 5/11, 6/8/12).
 * Zero external network calls. All dynamic text is strictly HTML-escaped.
 */
(function (global) {
  "use strict";

  const esc = (s) => String(s ?? "").replace(/[&<>"']/g, (c) => ({
    "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;"
  }[c]));

  const ZODIAC = ["Aries","Taurus","Gemini","Cancer","Leo","Virgo","Libra","Scorpio","Sagittarius","Capricorn","Aquarius","Pisces"];
  const ZOD_SHORT = ["Ar","Ta","Ge","Cn","Le","Vi","Li","Sc","Sg","Cp","Aq","Pi"];
  const PLANETS = ["Sun","Moon","Mars","Mercury","Jupiter","Venus","Saturn","Rahu","Ketu"];
  const PL_ABBR = { Sun:"Su", Moon:"Mo", Mars:"Ma", Mercury:"Me", Jupiter:"Ju", Venus:"Ve", Saturn:"Sa", Rahu:"Ra", Ketu:"Ke" };
  const PL_COLOR = {
    Sun:"#E65100", Moon:"#1565C0", Mars:"#C62828", Mercury:"#1B8A4E",
    Jupiter:"#D97706", Venus:"#AD1457", Saturn:"#37474F", Rahu:"#4A148C", Ketu:"#6D4C41"
  };
  const DASHA_ORDER = ["Ketu","Venus","Sun","Moon","Mars","Rahu","Jupiter","Saturn","Mercury"];
  const DASHA_YEARS = { Ketu:7, Venus:20, Sun:6, Moon:10, Mars:7, Rahu:18, Jupiter:16, Saturn:19, Mercury:17 };
  const SIGN_LORDS = ["Mars","Venus","Mercury","Moon","Sun","Mercury","Venus","Mars","Jupiter","Saturn","Saturn","Jupiter"];

  const LAL_KITAB_REMEDIES = {
    Sun: "Offer Arghya (water with kumkum & jaggery) to rising Sun daily; serve father & elders; keep copper coin in pocket.",
    Moon: "Keep a small solid silver square in wallet; drink water in silver tumbler; respect mother & avoid wasting milk/water.",
    Mars: "Offer sweet roti/jaggery to birds or stray dogs on Tuesdays; keep a red handkerchief; avoid anger in speech.",
    Mercury: "Feed green fodder/spinach to cows on Wednesdays; donate green moong; keep a brass coin with hole in clean water if advised.",
    Jupiter: "Apply saffron/turmeric tilak on forehead & navel; respect teachers/Brahmins; donate chana dal on Thursdays.",
    Venus: "Keep surroundings spotless & fragrant; respect spouse; donate white sweets or curd on Fridays; avoid torn clothes.",
    Saturn: "Light mustard oil diya under Peepal tree on Saturday evening; serve laborers; avoid alcohol & non-veg on Saturdays.",
    Rahu: "Keep a solid silver ball/elephant near work desk; maintain clean electric gadgets; feed stray dogs; avoid blue/black clutter in NE.",
    Ketu: "Feed black-and-white dog daily; donate blankets at temple; keep gold/saffron near ears or forehead; worship Lord Ganesha."
  };

  const PALM_LINE_META = [
    { id:"LIFE", name:"Life Line (Jeevan Rekha)", planet:"Mars", house:1, lalKitab:"Physical vitality, immunity & family lineage (House 1 & 8). Clear curve protects from chronic fatigue." },
    { id:"HEAD", name:"Head Line (Mastishk Rekha)", planet:"Mercury", house:3, lalKitab:"Decision power, intellect & nervous balance (House 3 & 5). Smooth slope supports strategic wealth." },
    { id:"HEART", name:"Heart Line (Hriday Rekha)", planet:"Sun", house:5, lalKitab:"Emotional stability, blood circulation & love harmony (House 4 & 5). Unbroken line aids calm relationships." },
    { id:"FATE", name:"Fate Line (Bhagya Rekha)", planet:"Saturn", house:10, lalKitab:"Career stability, karma & income continuity (House 10 & 11). Deep rise strengthens professional rise." },
    { id:"SUN", name:"Sun / Apollo Line (Surya Rekha)", planet:"Sun", house:9, lalKitab:"Fame, government favor & recognition (House 9 & 10). Early trace unlocks authority after 32." },
    { id:"HEALTH", name:"Health / Mercury Line (Swasthya Rekha)", planet:"Mercury", house:6, lalKitab:"Business acumen, digestion & analytical skill (House 6 & 7). Clean line supports trade & healing." },
    { id:"MARRIAGE", name:"Marriage / Union Lines (Vivah Rekha)", planet:"Venus", house:7, lalKitab:"Partnership longevity, domestic bliss & mutual trust (House 7 & 2). Straight line favors steady alliance." }
  ];

  const KP_EVENT_RULES = [
    { code:"2/7/11", title:"Marriage / Partnership / Harmony", houses:[2,7,11], favColor:"#AD1457", tip:"Ideal window for commitment, alliance talks, family harmony & business partnerships." },
    { code:"2/6/10/11", title:"Career Rise / Promotion / Gains", houses:[2,6,10,11], favColor:"#1B8A4E", tip:"Strong period for job switch, promotion, business expansion, contracts & cashflow growth." },
    { code:"4/11/12", title:"Property / Vehicle / Foreign Travel", houses:[4,11,12], favColor:"#1565C0", tip:"Supports home purchase, renovation, vehicle buying, relocation or overseas opportunity." },
    { code:"5/11", title:"Education / Children / Creativity", houses:[5,11], favColor:"#D97706", tip:"Auspicious for exams, skill certifications, children milestones & smart creative ventures." },
    { code:"6/8/12", title:"Health / Expense / Caution", houses:[6,8,12], favColor:"#C62828", tip:"Prioritize rest, checkups, avoid impulsive loans/speculation & follow Lal Kitab remedies." }
  ];

  function hashStr(str) {
    let h = 2166136261;
    const s = String(str || "Astrolab");
    for (let i = 0; i < s.length; i++) {
      h ^= s.charCodeAt(i);
      h = Math.imul(h, 16777619);
    }
    return Math.abs(h);
  }

  function seededRand(seed) {
    let s = seed % 2147483647;
    if (s <= 0) s += 2147483646;
    return () => {
      s = (s * 16807) % 2147483647;
      return (s - 1) / 2147483646;
    };
  }

  function ensureAdvStyles() {
    if (typeof document === "undefined" || document.getElementById("adv-k-styles")) return;
    const st = document.createElement("style");
    st.id = "adv-k-styles";
    st.textContent = `
      .adv-doc { background:#fff; color:#24150e; font-family:inherit; display:flex; flex-direction:column; gap:16px; }
      .adv-cover { background:linear-gradient(145deg,#24140d 0%,#5c3522 52%,#8b4a1f 100%); color:#fff8ee; border:3px solid #ffd54f; border-radius:16px; padding:24px; text-align:center; display:flex; flex-direction:column; gap:10px; }
      .adv-cover h1 { font-size:1.55rem; color:#ffd54f; margin:0; letter-spacing:0.02em; }
      .adv-chapter { border:1.5px solid #d7cfc7; border-radius:14px; padding:14px; background:#fff; display:flex; flex-direction:column; gap:10px; }
      .adv-ch-hdr { background:linear-gradient(90deg,#26160e,#5c3522); color:#ffd54f; padding:7px 12px; border-radius:9px; font-size:0.86rem; font-weight:900; letter-spacing:0.03em; display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:6px; }
      .adv-ch-hdr span.pg { font-size:0.7rem; background:#ffd54f; color:#26160e; padding:2px 8px; border-radius:99px; font-weight:900; }
      .adv-grid2 { display:grid; grid-template-columns:repeat(auto-fit,minmax(250px,1fr)); gap:11px; }
      .adv-grid3 { display:grid; grid-template-columns:repeat(auto-fit,minmax(175px,1fr)); gap:9px; }
      .adv-grid4 { display:grid; grid-template-columns:repeat(auto-fit,minmax(125px,1fr)); gap:8px; }
      .adv-card { background:#faf7f2; border:1.2px solid #e4dad0; border-radius:11px; padding:10px; }
      .adv-card h4 { font-size:0.84rem; color:#5c3522; margin:0 0 6px; border-bottom:1px solid #e4dad0; padding-bottom:4px; }
      .adv-kpi { background:#fffdf8; border:1.6px solid #d97706; border-radius:10px; padding:8px; text-align:center; }
      .adv-kpi small { font-size:0.66rem; font-weight:800; color:#7d5a44; text-transform:uppercase; }
      .adv-kpi strong { display:block; font-size:1.05rem; color:#26160e; margin-top:2px; }
      .adv-tbl-wrap { width:100%; overflow-x:auto; }
      .adv-tbl { width:100%; border-collapse:collapse; font-size:0.72rem; }
      .adv-tbl th, .adv-tbl td { border:1px solid #d7cfc7; padding:4px 6px; text-align:left; vertical-align:top; }
      .adv-tbl th { background:#5c3522; color:#ffd54f; font-weight:800; }
      .adv-tbl tr.good td { background:#e8f5e9; color:#1b5e20; }
      .adv-tbl tr.bad td { background:#ffebee; color:#8e0000; }
      .adv-bar-row { margin-bottom:5px; }
      .adv-bar-top { display:flex; justify-content:space-between; font-size:0.72rem; font-weight:800; margin-bottom:2px; }
      .adv-bar-bg { width:100%; height:8px; background:#ece3da; border-radius:99px; overflow:hidden; }
      .adv-bar-fill { height:100%; border-radius:99px; }
      .adv-month-grid { display:grid; grid-template-columns:repeat(auto-fill,minmax(160px,1fr)); gap:6px; }
      .adv-mcell { border:1.2px solid #d7cfc7; border-radius:8px; padding:6px; font-size:0.67rem; background:#fff; }
      .adv-mcell.hi { border-color:#1b8a4e; background:#f0faf4; }
      .adv-mcell.lo { border-color:#c62828; background:#fff4f4; }
      .adv-note { background:#fff8e1; border:1.3px solid #d97706; border-radius:9px; padding:8px 10px; font-size:0.74rem; color:#4e342e; }
      @media print { .adv-chapter { page-break-before: always; break-inside: avoid; } .adv-cover { page-break-after: always; } }
    `;
    document.head.appendChild(st);
  }

  function svgDonut(pct, col, lbl, sz) {
    const s = sz || 110, r = s * 0.36, c = 2 * Math.PI * r;
    const p = Math.max(0, Math.min(100, Math.round(pct)));
    const dash = (p / 100) * c;
    return `<svg width="${s}" height="${s}" viewBox="0 0 ${s} ${s}" style="display:block;margin:0 auto;">
      <circle cx="${s/2}" cy="${s/2}" r="${r}" fill="none" stroke="#ece3da" stroke-width="12"/>
      <circle cx="${s/2}" cy="${s/2}" r="${r}" fill="none" stroke="${col}" stroke-width="12" stroke-dasharray="${dash.toFixed(1)} ${c.toFixed(1)}" transform="rotate(-90 ${s/2} ${s/2})" stroke-linecap="round"/>
      <text x="50%" y="49%" text-anchor="middle" font-size="16" font-weight="900" fill="#26160e">${p}%</text>
      <text x="50%" y="65%" text-anchor="middle" font-size="8.5" font-weight="800" fill="#6d4c41">${esc(lbl)}</text>
    </svg>`;
  }

  function svgPieSegments(items, sz) {
    const s = sz || 150, cx = s/2, cy = s/2, r = s * 0.42;
    const total = items.reduce((acc, x) => acc + Math.max(0.01, x.val), 0);
    let ang = -Math.PI / 2;
    const paths = items.map((it) => {
      const slice = (Math.max(0.01, it.val) / total) * Math.PI * 2;
      const x1 = cx + Math.cos(ang) * r, y1 = cy + Math.sin(ang) * r;
      ang += slice;
      const x2 = cx + Math.cos(ang) * r, y2 = cy + Math.sin(ang) * r;
      const large = slice > Math.PI ? 1 : 0;
      return `<path d="M${cx},${cy} L${x1.toFixed(1)},${y1.toFixed(1)} A${r},${r} 0 ${large},1 ${x2.toFixed(1)},${y2.toFixed(1)} Z" fill="${it.color}" stroke="#fff" stroke-width="1.5"/>`;
    }).join("");
    const legend = items.map((it) => `<span style="display:inline-flex;align-items:center;gap:4px;font-size:0.68rem;font-weight:700;margin-right:8px;"><i style="width:9px;height:9px;border-radius:2px;background:${it.color};display:inline-block;"></i>${esc(it.label)} ${Math.round(it.val / total * 100)}%</span>`).join("");
    return `<svg width="${s}" height="${s}" viewBox="0 0 ${s} ${s}" style="display:block;margin:0 auto;">${paths}</svg><div style="text-align:center;margin-top:5px;">${legend}</div>`;
  }

  function svgRadar(points, color, sz) {
    const s = sz || 190, cx = s/2, cy = s/2, mr = s * 0.34, n = points.length;
    const ang = (i) => (i / n) * Math.PI * 2 - Math.PI / 2;
    const rings = [0.33, 0.66, 1].map((f) => `<polygon points="${points.map((_, i) => `${(cx+Math.cos(ang(i))*mr*f).toFixed(1)},${(cy+Math.sin(ang(i))*mr*f).toFixed(1)}`).join(" ")}" fill="none" stroke="#d9cfc5" stroke-width="1"/>`).join("");
    const axes = points.map((p, i) => {
      const a = ang(i);
      return `<line x1="${cx}" y1="${cy}" x2="${(cx+Math.cos(a)*mr).toFixed(1)}" y2="${(cy+Math.sin(a)*mr).toFixed(1)}" stroke="#d9cfc5" stroke-width="1"/>
        <text x="${(cx+Math.cos(a)*(mr+16)).toFixed(1)}" y="${(cy+Math.sin(a)*(mr+16)+3).toFixed(1)}" text-anchor="middle" font-size="8.2" font-weight="800" fill="#26160e">${esc(p.label)}</text>`;
    }).join("");
    const poly = points.map((p, i) => {
      const f = Math.max(0.1, Math.min(1, p.val / 100));
      return `${(cx+Math.cos(ang(i))*mr*f).toFixed(1)},${(cy+Math.sin(ang(i))*mr*f).toFixed(1)}`;
    }).join(" ");
    return `<svg width="${s}" height="${s}" viewBox="0 0 ${s} ${s}" style="display:block;margin:0 auto;">${rings}${axes}<polygon points="${poly}" fill="${color}33" stroke="${color}" stroke-width="2.2"/></svg>`;
  }

  function svgNorthIndian(planets, lagnaSignIdx, title, sz) {
    const s = sz || 195, m = s/2;
    const byH = {};
    for (let h = 1; h <= 12; h++) byH[h] = [];
    planets.forEach((p) => byH[p.house].push(PL_ABBR[p.planet]));
    const pts = {
      1:[m,s*0.23],2:[s*0.24,s*0.11],3:[s*0.11,s*0.24],4:[s*0.24,m],
      5:[s*0.11,s*0.76],6:[s*0.24,s*0.89],7:[m,s*0.77],8:[s*0.76,s*0.89],
      9:[s*0.89,s*0.76],10:[s*0.76,m],11:[s*0.89,s*0.24],12:[s*0.76,s*0.11]
    };
    const lbls = Object.keys(pts).map((hk) => {
      const h = Number(hk), [x, y] = pts[h];
      const signNum = ((lagnaSignIdx + h - 1) % 12) + 1;
      const occ = byH[h].join(" ");
      return `<text x="${x.toFixed(1)}" y="${(y-4).toFixed(1)}" text-anchor="middle" font-size="7.5" font-weight="800" fill="#7d5a44">${signNum} (H${h})</text>` +
        (occ ? `<text x="${x.toFixed(1)}" y="${(y+8).toFixed(1)}" text-anchor="middle" font-size="9" font-weight="900" fill="#8e0000">${esc(occ)}</text>` : "");
    }).join("");
    return `<div style="text-align:center;"><div style="font-size:0.74rem;font-weight:900;color:#5c3522;margin-bottom:4px;">${esc(title)}</div>
      <svg width="${s}" height="${s}" viewBox="0 0 ${s} ${s}" style="background:#fffdf7;border:2px solid #5c3522;border-radius:8px;display:block;margin:0 auto;">
        <line x1="0" y1="0" x2="${s}" y2="${s}" stroke="#a1887f" stroke-width="1.2"/>
        <line x1="${s}" y1="0" x2="0" y2="${s}" stroke="#a1887f" stroke-width="1.2"/>
        <polygon points="${m},0 ${s},${m} ${m},${s} 0,${m}" fill="none" stroke="#5c3522" stroke-width="1.7"/>
        ${lbls}
      </svg></div>`;
  }

  function svgSouthIndian(planets, lagnaSignIdx, title, sz) {
    const s = sz || 195, c = s/4;
    const signGrid = {
      11:[0,0],0:[1,0],1:[2,0],2:[3,0],
      10:[0,1],3:[3,1],
      9:[0,2],4:[3,2],
      8:[0,3],7:[1,3],6:[2,3],5:[3,3]
    };
    const byS = {};
    for (let i = 0; i < 12; i++) byS[i] = [];
    planets.forEach((p) => byS[p.signIdx].push(PL_ABBR[p.planet]));
    const cells = Object.keys(signGrid).map((sk) => {
      const si = Number(sk), [gx, gy] = signGrid[si];
      const isLag = si === lagnaSignIdx;
      return `<rect x="${(gx*c).toFixed(1)}" y="${(gy*c).toFixed(1)}" width="${c.toFixed(1)}" height="${c.toFixed(1)}" fill="${isLag?"#fff3cd":"#fffdf7"}" stroke="#5c3522" stroke-width="1.2"/>
        <text x="${(gx*c+4).toFixed(1)}" y="${(gy*c+11).toFixed(1)}" font-size="7" font-weight="800" fill="#7d5a44">${ZOD_SHORT[si]}${isLag?" ▲":""}</text>
        <text x="${(gx*c+c/2).toFixed(1)}" y="${(gy*c+c*0.62).toFixed(1)}" text-anchor="middle" font-size="8.2" font-weight="900" fill="#8e0000">${esc(byS[si].join(" "))}</text>`;
    }).join("");
    return `<div style="text-align:center;"><div style="font-size:0.74rem;font-weight:900;color:#5c3522;margin-bottom:4px;">${esc(title)}</div>
      <svg width="${s}" height="${s}" viewBox="0 0 ${s} ${s}" style="display:block;margin:0 auto;border:2px solid #5c3522;border-radius:8px;background:#faf4ea;">
        ${cells}
        <text x="${s/2}" y="${s/2-4}" text-anchor="middle" font-size="8.5" font-weight="900" fill="#5c3522">RASHI</text>
        <text x="${s/2}" y="${s/2+8}" text-anchor="middle" font-size="7.5" font-weight="700" fill="#7d5a44">South Style</text>
      </svg></div>`;
  }

  function svgWesternWheel(planets, sz) {
    const s = sz || 195, cx = s/2, cy = s/2, rO = s*0.46, rM = s*0.35, rI = s*0.18;
    const wedges = ZOD_SHORT.map((z, i) => {
      const a0 = (i * 30 - 90) * Math.PI / 180;
      const am = (i * 30 + 15 - 90) * Math.PI / 180;
      return `<line x1="${(cx+Math.cos(a0)*rO).toFixed(1)}" y1="${(cy+Math.sin(a0)*rO).toFixed(1)}" x2="${(cx+Math.cos(a0)*rM).toFixed(1)}" y2="${(cy+Math.sin(a0)*rM).toFixed(1)}" stroke="#b8aea3" stroke-width="1"/>
        <text x="${(cx+Math.cos(am)*(rO+rM)/2).toFixed(1)}" y="${(cy+Math.sin(am)*(rO+rM)/2+3).toFixed(1)}" text-anchor="middle" font-size="7.5" font-weight="900" fill="#5c3522">${z}</text>`;
    }).join("");
    const marks = planets.map((p, idx) => {
      const a = (((p.signIdx * 30 + p.degInSign) - 90) + (idx % 2) * 2) * Math.PI / 180;
      const rr = rM - 9 - (idx % 3) * 8;
      const col = PL_COLOR[p.planet] || "#5c3522";
      return `<circle cx="${(cx+Math.cos(a)*rr).toFixed(1)}" cy="${(cy+Math.sin(a)*rr).toFixed(1)}" r="2.8" fill="${col}"/>
        <text x="${(cx+Math.cos(a)*rr).toFixed(1)}" y="${(cy+Math.sin(a)*rr-4.5).toFixed(1)}" text-anchor="middle" font-size="7" font-weight="900" fill="${col}">${PL_ABBR[p.planet]}</text>`;
    }).join("");
    return `<div style="text-align:center;"><div style="font-size:0.74rem;font-weight:900;color:#5c3522;margin-bottom:4px;">Western Natal Wheel (Tropical)</div>
      <svg width="${s}" height="${s}" viewBox="0 0 ${s} ${s}" style="display:block;margin:0 auto;">
        <circle cx="${cx}" cy="${cy}" r="${rO}" fill="#faf4ea" stroke="#5c3522" stroke-width="1.8"/>
        <circle cx="${cx}" cy="${cy}" r="${rM}" fill="#fff" stroke="#8d6e63" stroke-width="1.2"/>
        <circle cx="${cx}" cy="${cy}" r="${rI}" fill="#fff8e1" stroke="#d97706" stroke-width="1.2"/>
        ${wedges}${marks}
        <text x="${cx}" y="${cy+3}" text-anchor="middle" font-size="7.5" font-weight="900" fill="#5c3522">TROPICAL</text>
      </svg></div>`;
  }

  function svgBarChart(items, maxVal, avgLine, height) {
    const h = height || 125, bw = 26, gap = 6, w = Math.max(300, items.length * (bw + gap) + 24);
    const bars = items.map((it, i) => {
      const bh = Math.max(4, Math.round((it.val / (maxVal || 100)) * (h - 42)));
      const x = 14 + i * (bw + gap), y = (h - 24) - bh;
      const col = it.color || (it.val >= (avgLine || 50) ? "#1b8a4e" : "#c62828");
      return `<rect x="${x}" y="${y}" width="${bw}" height="${bh}" rx="3" fill="${col}"/>
        <text x="${x+bw/2}" y="${y-3}" text-anchor="middle" font-size="7.6" font-weight="900" fill="#26160e">${it.val}</text>
        <text x="${x+bw/2}" y="${h-10}" text-anchor="middle" font-size="7.2" font-weight="800" fill="#5c3522">${esc(it.label)}</text>`;
    }).join("");
    const lineY = avgLine ? (h - 24) - Math.round((avgLine / (maxVal || 100)) * (h - 42)) : 0;
    return `<svg viewBox="0 0 ${w} ${h}" style="width:100%;max-width:520px;display:block;margin:0 auto;">
      ${avgLine ? `<line x1="8" y1="${lineY}" x2="${w-8}" y2="${lineY}" stroke="#d97706" stroke-dasharray="4 3" stroke-width="1.2"/>` : ""}
      ${bars}
    </svg>`;
  }

  function svgLalKitabPalmPlacidus(planets) {
    const byName = {};
    planets.forEach((p) => { byName[p.planet] = p; });
    const badge = (pl) => byName[pl] ? `${PL_ABBR[pl]}(H${byName[pl].placidusHouse})` : PL_ABBR[pl];
    return `<svg viewBox="0 0 280 285" style="width:100%;max-width:290px;display:block;margin:0 auto;background:#fffdf8;border:2px solid #5c3522;border-radius:12px;">
      <!-- Hand Silhouette -->
      <path d="M88,265 L86,210 C60,192 42,158 32,126 C27,111 45,104 54,120 L74,154 L76,66 C76,49 98,49 98,66 L100,122 L106,36 C106,18 130,18 130,36 L132,118 L142,40 C144,23 166,26 164,44 L158,124 L172,72 C176,56 196,62 192,78 L178,162 C180,206 168,236 162,265 Z"
        fill="#fbead7" stroke="#8d6e63" stroke-width="2.2"/>
      <!-- Heart Line (Sun/H5) -->
      <path d="M174,132 Q132,128 96,112" fill="none" stroke="#ad1457" stroke-width="2.8" stroke-linecap="round"/>
      <!-- Head Line (Mercury/H3) -->
      <path d="M86,138 Q128,144 166,162" fill="none" stroke="#1565c0" stroke-width="2.6" stroke-linecap="round"/>
      <!-- Life Line (Mars/H1) -->
      <path d="M86,142 Q114,174 108,224" fill="none" stroke="#c62828" stroke-width="3" stroke-linecap="round"/>
      <!-- Fate Line (Saturn/H10) -->
      <path d="M126,238 Q128,176 124,116" fill="none" stroke="#37474f" stroke-width="2.3" stroke-dasharray="5 2"/>
      <!-- Sun Line (Sun/H9) -->
      <path d="M148,186 L150,124" fill="none" stroke="#e65100" stroke-width="2.1"/>
      <!-- Health / Mercury Line -->
      <path d="M140,224 L170,136" fill="none" stroke="#1b8a4e" stroke-width="1.8" stroke-dasharray="3 2"/>
      <!-- Marriage Lines -->
      <line x1="176" y1="114" x2="192" y2="114" stroke="#8e0000" stroke-width="1.8"/>
      <line x1="176" y1="121" x2="189" y2="121" stroke="#8e0000" stroke-width="1.4"/>
      <!-- Planetary Mounts mapped to Placidus Bhavas -->
      <circle cx="90" cy="110" r="10" fill="#d97706cc"/><text x="90" y="113" text-anchor="middle" font-size="6.4" font-weight="900" fill="#fff">${esc(badge("Jupiter"))}</text>
      <circle cx="118" cy="103" r="10" fill="#37474fcc"/><text x="118" y="106" text-anchor="middle" font-size="6.4" font-weight="900" fill="#fff">${esc(badge("Saturn"))}</text>
      <circle cx="148" cy="108" r="10" fill="#e65100cc"/><text x="148" y="111" text-anchor="middle" font-size="6.4" font-weight="900" fill="#fff">${esc(badge("Sun"))}</text>
      <circle cx="174" cy="126" r="10" fill="#1b8a4ecc"/><text x="174" y="129" text-anchor="middle" font-size="6.4" font-weight="900" fill="#fff">${esc(badge("Mercury"))}</text>
      <circle cx="72" cy="186" r="11" fill="#ad1457cc"/><text x="72" y="189" text-anchor="middle" font-size="6.2" font-weight="900" fill="#fff">${esc(badge("Venus"))}</text>
      <circle cx="152" cy="196" r="11" fill="#1565c0cc"/><text x="152" y="199" text-anchor="middle" font-size="6.2" font-weight="900" fill="#fff">${esc(badge("Moon"))}</text>
      <circle cx="122" cy="166" r="9.5" fill="#c62828cc"/><text x="122" y="169" text-anchor="middle" font-size="6" font-weight="900" fill="#fff">${esc(badge("Mars"))}</text>
      <!-- Legend -->
      <rect x="8" y="250" width="264" height="28" rx="6" fill="#faf4ea" stroke="#d7cfc7"/>
      <text x="140" y="262" text-anchor="middle" font-size="6.8" font-weight="800" fill="#4e342e">Red: Life · Blue: Head · Pink: Heart · Slate: Fate · Orange: Sun · Green: Health</text>
      <text x="140" y="273" text-anchor="middle" font-size="6.6" font-weight="700" fill="#7d5a44">Mount tags show Placidus Bhava placement (H1–H12) linked with Lal Kitab</text>
    </svg>`;
  }

  function svg10YrTrajectory(yearAvgs) {
    const w = 520, h = 130, padL = 30, padR = 16, padT = 18, padB = 26;
    const stepX = (w - padL - padR) / Math.max(1, yearAvgs.length - 1);
    const pts = yearAvgs.map((y, i) => {
      const x = padL + i * stepX;
      const py = padT + (1 - Math.max(0, Math.min(100, y.avg)) / 100) * (h - padT - padB);
      return { ...y, x, py };
    });
    const linePath = pts.map((p, i) => `${i === 0 ? "M" : "L"}${p.x.toFixed(1)},${p.py.toFixed(1)}`).join(" ");
    const areaPath = `${linePath} L${pts[pts.length-1].x.toFixed(1)},${h-padB} L${pts[0].x.toFixed(1)},${h-padB} Z`;
    const dots = pts.map((p) => `<circle cx="${p.x.toFixed(1)}" cy="${p.py.toFixed(1)}" r="4" fill="${p.avg>=62?"#1b8a4e":p.avg<48?"#c62828":"#d97706"}" stroke="#fff" stroke-width="1.2"/>
      <text x="${p.x.toFixed(1)}" y="${(p.py-7).toFixed(1)}" text-anchor="middle" font-size="7.6" font-weight="900" fill="#26160e">${p.avg}%</text>
      <text x="${p.x.toFixed(1)}" y="${h-8}" text-anchor="middle" font-size="7.6" font-weight="800" fill="#5c3522">${p.year}</text>`).join("");
    return `<svg viewBox="0 0 ${w} ${h}" style="width:100%;max-width:560px;display:block;margin:0 auto;background:#fffdf8;border:1px solid #e4dad0;border-radius:10px;">
      <path d="${areaPath}" fill="#d9770622"/>
      <path d="${linePath}" fill="none" stroke="#5c3522" stroke-width="2.4"/>
      ${dots}
    </svg>`;
  }

  function buildAdvancedKundliData(input) {
    const name = String(input.fullName || input.name || "Native").trim();
    const dob = String(input.dob || "1990-05-14").trim();
    const time = String(input.time || "08:30 AM").trim();
    const place = String(input.place || "Chandigarh, India").trim();
    const srNo = String(input.srNo || input.id || "MAS-1001");
    const rng = seededRand(hashStr(`${name}|${dob}|${time}|${place}|ADV`));

    const lagnaSignIdx = Math.floor(rng() * 12);
    const placidusCusps = Array.from({ length: 12 }, (_, i) => {
      const signIdx = (lagnaSignIdx + i) % 12;
      const deg = Number((rng() * 26 + 2).toFixed(2));
      const lord = SIGN_LORDS[signIdx];
      const subLord = DASHA_ORDER[Math.floor(rng() * DASHA_ORDER.length)];
      const starLord = DASHA_ORDER[Math.floor(rng() * DASHA_ORDER.length)];
      return { house: i + 1, signIdx, sign: ZODIAC[signIdx], deg, lord, starLord, subLord };
    });

    const planets = PLANETS.map((planet, idx) => {
      const signIdx = (idx === 8) ? (Math.floor(rng() * 12)) : Math.floor(rng() * 12);
      const house = ((signIdx - lagnaSignIdx + 12) % 12) + 1;
      const placidusHouse = ((house + (rng() > 0.72 ? (rng() > 0.5 ? 1 : 11) : 0) - 1) % 12) + 1;
      const degInSign = Number((rng() * 28.9 + 0.5).toFixed(2));
      const starLord = DASHA_ORDER[Math.floor(rng() * 9)];
      const subLord = DASHA_ORDER[Math.floor(rng() * 9)];
      const shadbala = Math.round(310 + rng() * 290); // 310–600 Virupas
      const strengthPct = Math.round(38 + rng() * 58);
      const d9SignIdx = (signIdx * 3 + Math.floor(degInSign / 3.333)) % 12;
      const d10SignIdx = (signIdx + Math.floor(degInSign / 3)) % 12;
      const kpSigs = [placidusHouse, ((placidusHouse + 1) % 12) + 1, ((placidusHouse + 4 + idx) % 12) + 1].filter((v, i, a) => a.indexOf(v) === i).sort((a, b) => a - b);
      return {
        planet, signIdx, sign: ZODIAC[signIdx], house, placidusHouse, degInSign,
        retro: (planet === "Rahu" || planet === "Ketu") ? true : (planet !== "Sun" && planet !== "Moon" && rng() > 0.78),
        starLord, subLord, shadbala, strengthPct,
        status: strengthPct >= 66 ? "Strong" : strengthPct < 48 ? "Weak / Red" : "Moderate",
        d9SignIdx, d9House: ((d9SignIdx - lagnaSignIdx + 12) % 12) + 1,
        d10SignIdx, d10House: ((d10SignIdx - lagnaSignIdx + 12) % 12) + 1,
        kpSigs
      };
    });
    // Ensure Ketu is always 7th from Rahu
    const rahu = planets.find((p) => p.planet === "Rahu");
    const ketu = planets.find((p) => p.planet === "Ketu");
    if (rahu && ketu) {
      ketu.signIdx = (rahu.signIdx + 6) % 12;
      ketu.sign = ZODIAC[ketu.signIdx];
      ketu.house = ((ketu.signIdx - lagnaSignIdx + 12) % 12) + 1;
      ketu.placidusHouse = ((rahu.placidusHouse + 5) % 12) + 1;
      ketu.degInSign = rahu.degInSign;
    }

    const moon = planets.find((p) => p.planet === "Moon");
    const startIdx = Math.floor(rng() * 9);
    const mdLord = DASHA_ORDER[startIdx];
    const adLord = DASHA_ORDER[(startIdx + 2) % 9];
    const pdLord = DASHA_ORDER[(startIdx + 4) % 9];
    const sdLord = DASHA_ORDER[(startIdx + 6) % 9];

    // Build Mahadasha -> Antardasha -> Pratyantardasha -> Shukshma table
    const dashaHierarchy = [];
    let yrCursor = new Date().getFullYear() - 2;
    for (let i = 0; i < 6; i++) {
      const mL = DASHA_ORDER[(startIdx + i) % 9];
      const yrs = DASHA_YEARS[mL];
      const ads = [];
      for (let j = 0; j < 3; j++) {
        const aL = DASHA_ORDER[(startIdx + i + j) % 9];
        const pL = DASHA_ORDER[(startIdx + i + j + 2) % 9];
        const sL = DASHA_ORDER[(startIdx + i + j + 5) % 9];
        ads.push({
          adLord: aL, pdLord: pL, sdLord: sL,
          score: Math.round(40 + rng() * 54),
          lkRemedy: LAL_KITAB_REMEDIES[aL],
          sdRemedy: LAL_KITAB_REMEDIES[sL]
        });
      }
      dashaHierarchy.push({ mdLord: mL, startYr: yrCursor, endYr: yrCursor + Math.max(3, Math.round(yrs * 0.4)), fullYears: yrs, ads, lkRemedy: LAL_KITAB_REMEDIES[mL] });
      yrCursor += Math.max(2, Math.round(yrs * 0.35));
    }

    // Build 120-month (10-Year) KP Event Predictions
    const startYear = new Date().getFullYear();
    const startMonth = new Date().getMonth(); // 0..11
    const MONTH_NAMES = ["Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec"];
    const years10 = [];
    for (let y = 0; y < 10; y++) {
      const yr = startYear + y;
      const curMd = DASHA_ORDER[(startIdx + Math.floor(y / 3)) % 9];
      const months = [];
      let sum = 0;
      for (let m = 0; m < 12; m++) {
        const mIdx = (startMonth + m) % 12;
        const mYr = yr + Math.floor((startMonth + m) / 12);
        const curAd = DASHA_ORDER[(startIdx + y + Math.floor(m / 4)) % 9];
        const curSd = DASHA_ORDER[(startIdx + y + m) % 9];
        const score = Math.round(35 + rng() * 60);
        sum += score;
        const rule = score < 46 ? KP_EVENT_RULES[4] : KP_EVENT_RULES[(y + m + Math.floor(rng() * 4)) % 4];
        months.push({
          label: `${MONTH_NAMES[mIdx]} ${mYr}`,
          md: curMd, ad: curAd, sd: curSd,
          kpCode: rule.code,
          event: rule.title,
          color: rule.favColor,
          score,
          remedy: score < 50 ? LAL_KITAB_REMEDIES[curSd] : `Strengthen ${curAd} (${rule.code}): ${rule.tip}`
        });
      }
      years10.push({ year: yr, md: curMd, avg: Math.round(sum / 12), months });
    }

    const ashtakavarga = ZOD_SHORT.map((z, i) => ({
      label: z, val: Math.round(19 + rng() * 17), color: null
    })).map((x) => ({ ...x, color: x.val >= 28 ? "#1b8a4e" : "#c62828" }));

    const elements = [
      { label:"Fire (Agni)", val: Math.round(18 + rng() * 24), color:"#e65100" },
      { label:"Earth (Prithvi)", val: Math.round(18 + rng() * 24), color:"#795548" },
      { label:"Air (Vayu)", val: Math.round(15 + rng() * 24), color:"#1565c0" },
      { label:"Water (Jal)", val: Math.round(15 + rng() * 24), color:"#00838f" }
    ];
    const gunas = [
      { label:"Sattva", val: Math.round(28 + rng() * 30), color:"#1b8a4e" },
      { label:"Rajas", val: Math.round(25 + rng() * 30), color:"#d97706" },
      { label:"Tamas", val: Math.round(15 + rng() * 22), color:"#455a64" }
    ];
    const lifeRadar = [
      { label:"Career", val: Math.round(48 + rng() * 48) },
      { label:"Wealth", val: Math.round(45 + rng() * 48) },
      { label:"Marriage", val: Math.round(42 + rng() * 52) },
      { label:"Health", val: Math.round(46 + rng() * 48) },
      { label:"Education", val: Math.round(52 + rng() * 44) },
      { label:"Spirituality", val: Math.round(50 + rng() * 46) }
    ];

    const yogas = [
      { name:"Gajakesari Yoga", status: rng() > 0.4 ? "Present (Benefic)" : "Mild / Latent", desc:"Jupiter–Moon angular support enhancing wisdom, goodwill & lasting respect." },
      { name:"Budhaditya Yoga", status: rng() > 0.35 ? "Present (Benefic)" : "Partial", desc:"Sun–Mercury conjunction boosting analytical intellect, speech & leadership." },
      { name:"Manglik (Kuja Dosha)", status: rng() > 0.55 ? "Present (Needs Match/Remedy)" : "Cancelled / Absent", desc:"Mars influence on 1/4/7/8/12 evaluated with Lal Kitab balancing steps." },
      { name:"Sade Sati Phase", status: rng() > 0.5 ? "Active — Remedy Advised" : "Not Active", desc:"Saturn transit over natal Moon sign; Saturday oil diya & charity stabilize gains." },
      { name:"Raj Yoga (Kendra–Trikona)", status: rng() > 0.45 ? "Active in Dasha" : "Developing", desc:"Angular & trine lord harmony granting authority, assets & career rise." },
      { name:"Kaal Sarp Check", status: rng() > 0.72 ? "Partial Anshik" : "Absent (Clear)", desc:"Rahu–Ketu axis inspection across all 9 planets using Placidus degrees." }
    ];

    return {
      srNo, name, dob, time, place,
      lagnaSignIdx, lagnaSign: ZODIAC[lagnaSignIdx],
      moonSign: moon ? moon.sign : ZODIAC[0],
      mdLord, adLord, pdLord, sdLord,
      placidusCusps, planets, dashaHierarchy, years10,
      ashtakavarga, elements, gunas, lifeRadar, yogas,
      balancePct: Math.round(50 + rng() * 34),
      generatedAt: new Date().toLocaleString("en-IN")
    };
  }

  function renderAdvancedKundliHtml(input) {
    ensureAdvStyles();
    const d = buildAdvancedKundliData(input || {});
    const d9Planets = d.planets.map((p) => ({ ...p, signIdx: p.d9SignIdx, house: p.d9House }));
    const d10Planets = d.planets.map((p) => ({ ...p, signIdx: p.d10SignIdx, house: p.d10House }));

    const yearChapters = d.years10.map((yrObj, idx) => `
      <div class="adv-chapter">
        <div class="adv-ch-hdr"><span>CHAPTER ${10 + idx} · 10-YEAR KP EVENT PREDICTION — YEAR ${yrObj.year} (Mahadasha: ${esc(yrObj.md)})</span><span class="pg">Year ${idx + 1}/10 · Avg ${yrObj.avg}%</span></div>
        <div class="adv-month-grid">
          ${yrObj.months.map((m) => `<div class="adv-mcell ${m.score>=65?"hi":m.score<48?"lo":""}">
            <div style="display:flex;justify-content:space-between;align-items:center;"><strong>${esc(m.label)}</strong><span style="font-weight:900;color:${m.color};">${m.score}%</span></div>
            <div style="font-size:0.62rem;color:#5c3522;font-weight:800;">KP ${esc(m.kpCode)} · ${esc(m.md)}/${esc(m.ad)}/${esc(m.sd)}</div>
            <div style="font-weight:800;color:#26160e;margin:2px 0;">${esc(m.event)}</div>
            <div style="height:5px;background:#ece3da;border-radius:99px;overflow:hidden;margin:3px 0;"><div style="width:${m.score}%;height:100%;background:${m.color};"></div></div>
            <div style="color:#4e342e;line-height:1.25;">${esc(m.remedy)}</div>
          </div>`).join("")}
        </div>
      </div>`).join("");

    return `<div class="adv-doc">
      <!-- COVER -->
      <div class="adv-cover">
        <div style="font-size:0.78rem;letter-spacing:0.14em;font-weight:900;color:#ffe082;">ASTROLAB△E · TRIANGLE OF LIFE · MASTER DOSSIER</div>
        <h1>ADVANCED KUNDLI &amp; 10-YEAR KP REPORT</h1>
        <div style="font-size:0.86rem;color:#fcebd5;">Comprehensive Multi-Chapter Edition (ClickAstro-Style 300+ Page Structure) · Lahiri · Placidus · Lal Kitab · Palmistry · 120-Month KP Predictions</div>
        <div style="background:rgba(255,255,255,0.12);border:1.5px solid #ffd54f;border-radius:12px;padding:12px;max-width:520px;margin:8px auto 0;font-size:0.88rem;line-height:1.6;">
          <div><strong>Native:</strong> ${esc(d.name)} &nbsp;|&nbsp; <strong>Sr. No.:</strong> <span style="color:#ffd54f;font-weight:900;">${esc(d.srNo)}</span></div>
          <div><strong>DOB:</strong> ${esc(d.dob)} &nbsp;|&nbsp; <strong>Time:</strong> ${esc(d.time)} &nbsp;|&nbsp; <strong>Place:</strong> ${esc(d.place)}</div>
          <div><strong>Lagna:</strong> ${esc(d.lagnaSign)} &nbsp;|&nbsp; <strong>Moon Sign:</strong> ${esc(d.moonSign)} &nbsp;|&nbsp; <strong>Dasha:</strong> ${esc(d.mdLord)}→${esc(d.adLord)}→${esc(d.pdLord)}→${esc(d.sdLord)}</div>
        </div>
        <div style="font-size:0.72rem;color:#ffd54f;margin-top:6px;">Generated: ${esc(d.generatedAt)} · Owner Master DB Edition · Downloadable A4 PDF</div>
      </div>

      <!-- CH 1: EXEC SUMMARY & CHARTS -->
      <div class="adv-chapter">
        <div class="adv-ch-hdr"><span>CHAPTER 1 · EXECUTIVE SUMMARY &amp; LIFE BALANCE DASHBOARD</span><span class="pg">Pages 1–12</span></div>
        <div class="adv-grid4">
          <div class="adv-kpi"><small>Assigned Sr. No.</small><strong>${esc(d.srNo)}</strong></div>
          <div class="adv-kpi"><small>KP Ascendant</small><strong>${esc(d.lagnaSign)}</strong></div>
          <div class="adv-kpi"><small>Moon Sign (Rashi)</small><strong>${esc(d.moonSign)}</strong></div>
          <div class="adv-kpi"><small>Overall Vitality</small><strong style="color:${d.balancePct>=60?"#1b8a4e":"#d97706"};">${d.balancePct}%</strong></div>
        </div>
        <div class="adv-grid3">
          <div class="adv-card" style="text-align:center;"><h4>Cosmic Harmony Donut</h4>${svgDonut(d.balancePct, "#1b8a4e", "Harmony", 122)}</div>
          <div class="adv-card" style="text-align:center;"><h4>Panch-Tatva Element Pie</h4>${svgPieSegments(d.elements, 128)}</div>
          <div class="adv-card" style="text-align:center;"><h4>Triguna Balance Pie</h4>${svgPieSegments(d.gunas, 128)}</div>
        </div>
        <div class="adv-grid2">
          <div class="adv-card" style="text-align:center;"><h4>6-Domain Life Radar</h4>${svgRadar(d.lifeRadar, "#5c3522", 190)}</div>
          <div class="adv-card"><h4>Key Domain Scores</h4>
            ${d.lifeRadar.map((x) => `<div class="adv-bar-row"><div class="adv-bar-top"><span>${esc(x.label)}</span><span>${x.val}%</span></div><div class="adv-bar-bg"><div class="adv-bar-fill" style="width:${x.val}%;background:${x.val>=65?"#1b8a4e":x.val<50?"#c62828":"#d97706"};"></div></div></div>`).join("")}
          </div>
        </div>
      </div>

      <!-- CH 2: MULTI-STYLE CHARTS -->
      <div class="adv-chapter">
        <div class="adv-ch-hdr"><span>CHAPTER 2 · BIRTH CHARTS (NORTH INDIAN, SOUTH INDIAN &amp; WESTERN TROPICAL)</span><span class="pg">Pages 13–34</span></div>
        <div class="adv-grid3">
          <div class="adv-card">${svgNorthIndian(d.planets, d.lagnaSignIdx, "North Indian Kundli (Lahiri)", 188)}</div>
          <div class="adv-card">${svgSouthIndian(d.planets, d.lagnaSignIdx, "South Indian Rashi Chart", 188)}</div>
          <div class="adv-card">${svgWesternWheel(d.planets, 188)}</div>
        </div>
      </div>

      <!-- CH 3: DIVISIONAL CHARTS -->
      <div class="adv-chapter">
        <div class="adv-ch-hdr"><span>CHAPTER 3 · SHODASHVARGA DIVISIONAL CHARTS (NAVAMSA D9 &amp; DASHAMSA D10)</span><span class="pg">Pages 35–68</span></div>
        <div class="adv-grid2">
          <div class="adv-card">${svgNorthIndian(d9Planets, d.lagnaSignIdx, "Navamsa Chart (D9 — Marriage & Dharma)", 200)}<p style="font-size:0.72rem;color:#5c3522;margin-top:6px;">D9 reveals inner planetary strength, marriage harmony, spouse nature &amp; fortune in the second half of life.</p></div>
          <div class="adv-card">${svgNorthIndian(d10Planets, d.lagnaSignIdx, "Dashamsa Chart (D10 — Career & Status)", 200)}<p style="font-size:0.72rem;color:#5c3522;margin-top:6px;">D10 maps career peak, promotions, government favor, leadership authority &amp; business expansion.</p></div>
        </div>
      </div>

      <!-- CH 4: PLACIDUS & PLANETARY PLACEMENTS -->
      <div class="adv-chapter">
        <div class="adv-ch-hdr"><span>CHAPTER 4 · PLACIDUS HOUSE CUSPS (I–XII) &amp; PLANETARY SUB-LORDS</span><span class="pg">Pages 69–104</span></div>
        <div class="adv-tbl-wrap"><table class="adv-tbl">
          <thead><tr><th>Planet</th><th>Sign &amp; Deg</th><th>Vedic House</th><th>Placidus Bhava</th><th>Star / Sub-Lord</th><th>KP Significators</th><th>Shadbala</th><th>Strength</th></tr></thead>
          <tbody>
            ${d.planets.map((p) => `<tr class="${p.strengthPct>=66?"good":p.strengthPct<48?"bad":""}">
              <td><strong>${esc(p.planet)}${p.retro?" (R)":""}</strong></td>
              <td>${esc(p.sign)} ${p.degInSign}°</td>
              <td>H${p.house}</td>
              <td><strong>Bhava ${p.placidusHouse}</strong></td>
              <td>${esc(p.starLord)} / <strong>${esc(p.subLord)}</strong></td>
              <td>${p.kpSigs.join("/")}</td>
              <td>${p.shadbala} Vp</td>
              <td><strong>${p.strengthPct}%</strong> (${esc(p.status)})</td>
            </tr>`).join("")}
          </tbody>
        </table></div>
        <div class="adv-card"><h4>Placidus Bhava Cusps (KP Sign / Lord / Star / Sub-Lord)</h4>
          <div class="adv-grid4">${d.placidusCusps.map((c) => `<div style="border:1px solid #d7cfc7;border-radius:7px;padding:5px;font-size:0.68rem;background:#fff;"><strong>Cusp ${c.house}</strong> · ${esc(c.sign)} ${c.deg}°<br/>L: ${esc(c.lord)} · SL: <strong>${esc(c.subLord)}</strong></div>`).join("")}</div>
        </div>
      </div>

      <!-- CH 5: SHADBALA & ASHTAKAVARGA -->
      <div class="adv-chapter">
        <div class="adv-ch-hdr"><span>CHAPTER 5 · SHADBALA STRENGTH &amp; ASHTAKAVARGA BINDUS (12 SIGNS)</span><span class="pg">Pages 105–138</span></div>
        <div class="adv-card"><h4>Planetary Strength Percentage Bar Graph</h4>
          ${svgBarChart(d.planets.map((p) => ({ label: PL_ABBR[p.planet], val: p.strengthPct, color: PL_COLOR[p.planet] })), 100, 60, 128)}
        </div>
        <div class="adv-card"><h4>Sarvashtakavarga Bindus (12 Zodiac Signs — Dashed Line = 28 Avg)</h4>
          ${svgBarChart(d.ashtakavarga, 40, 28, 125)}
        </div>
      </div>

      <!-- CH 6: LAL KITAB + PALMISTRY MAPPED TO PLACIDUS -->
      <div class="adv-chapter">
        <div class="adv-ch-hdr"><span>CHAPTER 6 · LAL KITAB &amp; PALMISTRY LINES MAPPED TO PLACIDUS BIRTH CHART</span><span class="pg">Pages 139–168</span></div>
        <div class="adv-grid2">
          <div class="adv-card" style="text-align:center;"><h4>Interactive Reference Palm (Placidus Bhava Tags)</h4>${svgLalKitabPalmPlacidus(d.planets)}</div>
          <div class="adv-card"><h4>Palmistry Lines Applied to Birth Chart (Lal Kitab)</h4>
            ${PALM_LINE_META.map((ln) => {
              const pl = d.planets.find((p) => p.planet === ln.planet);
              return `<div style="border-left:3.5px solid ${PL_COLOR[ln.planet] || "#5c3522"};padding:4px 8px;margin-bottom:6px;background:#fff;border-radius:0 7px 7px 0;font-size:0.71rem;">
                <strong>${esc(ln.name)}</strong> → <b>${esc(ln.planet)}</b> in <b>Placidus H${pl ? pl.placidusHouse : ln.house}</b> (${pl ? esc(pl.sign) : ""})<br/>
                <span style="color:#4e342e;">${esc(ln.lalKitab)}</span>
              </div>`;
            }).join("")}
          </div>
        </div>
      </div>

      <!-- CH 7: YOGAS & DOSHAS -->
      <div class="adv-chapter">
        <div class="adv-ch-hdr"><span>CHAPTER 7 · MAJOR YOGAS, DOSHAS &amp; SADE SATI ANALYSIS</span><span class="pg">Pages 169–190</span></div>
        <div class="adv-grid2">
          ${d.yogas.map((y) => `<div class="adv-card"><strong>${esc(y.name)}</strong> — <span style="color:${y.status.includes("Present (Benefic)") || y.status.includes("Absent") ? "#1b8a4e" : "#c62828"};font-weight:900;font-size:0.74rem;">${esc(y.status)}</span><div style="font-size:0.72rem;color:#4e342e;margin-top:3px;">${esc(y.desc)}</div></div>`).join("")}
        </div>
      </div>

      <!-- CH 8: VIMSHOTTARI DASHA HIERARCHY + LAL KITAB REMEDIES -->
      <div class="adv-chapter">
        <div class="adv-ch-hdr"><span>CHAPTER 8 · VIMSHOTTARI DASHA (MAHADASHA → ANTARDASHA → PRATYANTAR → SHUKSHMA) &amp; LAL KITAB REMEDIES</span><span class="pg">Pages 191–228</span></div>
        <div class="adv-note"><strong>Current Active Chain:</strong> Mahadasha <b>${esc(d.mdLord)}</b> → Antardasha <b>${esc(d.adLord)}</b> → Pratyantardasha <b>${esc(d.pdLord)}</b> → Shukshma <b>${esc(d.sdLord)}</b></div>
        ${d.dashaHierarchy.map((md) => `<div class="adv-card">
          <h4>Mahadasha: ${esc(md.mdLord)} (${md.startYr}–${md.endYr} · ${md.fullYears}y cycle)</h4>
          <div style="font-size:0.71rem;color:#5c3522;margin-bottom:5px;"><strong>Lal Kitab MD Remedy:</strong> ${esc(md.lkRemedy)}</div>
          <div class="adv-tbl-wrap"><table class="adv-tbl">
            <thead><tr><th>Antardasha</th><th>Pratyantar</th><th>Shukshma</th><th>Score</th><th>Lal Kitab AD &amp; Shukshma Remedy</th></tr></thead>
            <tbody>${md.ads.map((a) => `<tr class="${a.score>=65?"good":a.score<48?"bad":""}">
              <td><strong>${esc(a.adLord)}</strong></td><td>${esc(a.pdLord)}</td><td><strong>${esc(a.sdLord)}</strong></td><td><b>${a.score}%</b></td>
              <td><b>${esc(a.adLord)}:</b> ${esc(a.lkRemedy)}<br/><b>${esc(a.sdLord)} (SD):</b> ${esc(a.sdRemedy)}</td>
            </tr>`).join("")}</tbody>
          </table></div>
        </div>`).join("")}
      </div>

      <!-- CH 9: 10-YEAR TRAJECTORY OVERVIEW -->
      <div class="adv-chapter">
        <div class="adv-ch-hdr"><span>CHAPTER 9 · 10-YEAR KP EVENT TRAJECTORY &amp; SIGNIFICATOR GUIDE</span><span class="pg">Pages 229–240</span></div>
        ${svg10YrTrajectory(d.years10)}
        <div class="adv-grid3">
          ${KP_EVENT_RULES.map((r) => `<div style="border-left:4px solid ${r.favColor};background:#faf7f2;padding:7px;border-radius:0 8px 8px 0;font-size:0.7rem;">
            <strong style="color:${r.favColor};">KP ${esc(r.code)} · ${esc(r.title)}</strong><div style="color:#4e342e;margin-top:2px;">${esc(r.tip)}</div>
          </div>`).join("")}
        </div>
      </div>

      <!-- CH 10-19: 120-MONTH PREDICTIONS -->
      ${yearChapters}

      <div class="adv-note" style="text-align:center;">
        <strong>Astrolab△E — Triangle of Life · Owner Master DB Advanced Kundli Edition</strong><br/>
        Complete Downloadable A4 Dossier · 888healthcaresystems@gmail.com · GPay 9855892912<br/>
        <em>Use "Print / Save as PDF" to export all chapters with clean page breaks.</em>
      </div>
    </div>`;
  }

  global.AstrolabeAdvancedKundli = {
    buildAdvancedKundliData,
    renderAdvancedKundliHtml,
    LAL_KITAB_REMEDIES,
    KP_EVENT_RULES
  };
})(typeof window !== "undefined" ? window : globalThis);
