/* Astrolab△E — Shakti Chakra Whole Sign Birth Chart, Vedic Vastu, 5-Level Vimshottari Dasha & Event Survey Module
 * Adds:
 *  - Whole Sign Birth Chart (D1 Rashi · Lahiri) SVG + Complete Sign/Vastu/Nak/Pada/Star/Sub-Lord/Sub-Sub-Lord table
 *  - Green/Red Ray Rules per planet & house (Benefic vs Malefic + SBC Vedha rays)
 *  - 5-Level Interactive Vimshottari Dasha Tree (MD → AD → PD → Sookshma → Pran) with clickable popup modal
 *  - Two Lookup Forms: (A) By Date -> Dasha & Chart, (B) By Dasha Chain (MD..Sookshma/Pran) -> Exact Dates & Chart
 *  - Editable Survey Conditions Engine (Marriage, Kids Birth, Job Promotion, Property, Wealth, Health, Travel, Custom)
 *  - Saved Events Survey Log (pre-seeded with Bhuvnesh 19-08-1975 14:55 Hoshiarpur + 3 events)
 *  - One-click Printable Multi-Page Accuracy Scan PDF for any native or Bhuvnesh's standalone PDF report
 */
(function (global) {
  "use strict";

  const RULES_KEY = "astrolabe_shakti_survey_rules_v1";
  const EVENTS_KEY = "astrolabe_shakti_events_v1";

  const DASHA_ORDER = ["Ketu","Venus","Sun","Moon","Mars","Rahu","Jupiter","Saturn","Mercury"];
  const DASHA_YEARS = { Ketu:7, Venus:20, Sun:6, Moon:10, Mars:7, Rahu:18, Jupiter:16, Saturn:19, Mercury:17 };
  const YEAR_MS = 365.2425 * 86400000;
  const PLANETS = ["Sun","Moon","Mars","Mercury","Jupiter","Venus","Saturn","Rahu","Ketu"];
  const PL_ABBR = { Sun:"Su", Moon:"Mo", Mars:"Ma", Mercury:"Me", Jupiter:"Ju", Venus:"Ve", Saturn:"Sa", Rahu:"Ra", Ketu:"Ke" };
  const ZODIAC = ["Aries","Taurus","Gemini","Cancer","Leo","Virgo","Libra","Scorpio","Sagittarius","Capricorn","Aquarius","Pisces"];
  const ZOD_SHORT = ["Ar","Ta","Ge","Cn","Le","Vi","Li","Sc","Sg","Cp","Aq","Pi"];
  const RASHI_NAMES = ["Mesh","Vrishabh","Mithun","Karka","Simha","Kanya","Tula","Vrischika","Dhanus","Makara","Kumbha","Meena"];
  const SIGN_LORDS = ["Mars","Venus","Mercury","Moon","Sun","Mercury","Venus","Mars","Jupiter","Saturn","Saturn","Jupiter"];
  const OWN_SIGNS = {
    Sun:[4], Moon:[3], Mars:[0,7], Mercury:[2,5], Jupiter:[8,11], Venus:[1,6], Saturn:[9,10], Rahu:[10], Ketu:[7]
  };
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

  // Vedic Vastu Direction & Element by Zodiac Sign (0=Aries .. 11=Pisces)
  const SIGN_VASTU = [
    { dir:"East (Agni/Fire)", elem:"Fire", zone:"E" },
    { dir:"South (Prithvi/Earth)", elem:"Earth", zone:"S" },
    { dir:"West (Vayu/Air)", elem:"Air", zone:"W" },
    { dir:"North (Jala/Water)", elem:"Water", zone:"N" },
    { dir:"East (Agni/Fire)", elem:"Fire", zone:"ESE" },
    { dir:"South (Prithvi/Earth)", elem:"Earth", zone:"SSW" },
    { dir:"West (Vayu/Air)", elem:"Air", zone:"WNW" },
    { dir:"North (Jala/Water)", elem:"Water", zone:"NNE" },
    { dir:"East (NE-E/Fire)", elem:"Fire", zone:"ENE" },
    { dir:"South (SW-S/Earth)", elem:"Earth", zone:"SSE" },
    { dir:"West (NW-W/Air)", elem:"Air", zone:"WSW" },
    { dir:"North (NE-N/Water)", elem:"Water", zone:"NNW" }
  ];

  // Classic South Indian / Square Grid positions for 12 signs (matches wheel inner 12 boxes!)
  const GRID_CELLS = [
    [0,0,11],[1,0,0],[2,0,1],[3,0,2],
    [3,1,3],[3,2,4],
    [3,3,5],[2,3,6],[1,3,7],[0,3,8],
    [0,2,9],[0,1,10]
  ];

  const DEFAULT_RULES = [
    { id:"marriage", label:"Marriage", houses:[2,7,11], karakas:["Venus","Jupiter","Moon"], rayPref:"green", requireSubLink:true },
    { id:"kids_birth", label:"Kids Birth", houses:[2,5,9,11], karakas:["Jupiter","Moon","Sun","Venus"], rayPref:"green", requireSubLink:true },
    { id:"job_promotion", label:"Job / Promotion", houses:[2,6,10,11], karakas:["Sun","Saturn","Jupiter","Mercury"], rayPref:"green", requireSubLink:true },
    { id:"property", label:"Property / Home", houses:[4,11,12], karakas:["Mars","Venus","Moon","Saturn"], rayPref:"green", requireSubLink:false },
    { id:"wealth", label:"Wealth / Business Gain", houses:[2,6,10,11], karakas:["Jupiter","Mercury","Venus"], rayPref:"green", requireSubLink:false },
    { id:"health_alert", label:"Health / Surgery / Alert", houses:[1,6,8,12], karakas:["Saturn","Mars","Rahu","Ketu"], rayPref:"red", requireSubLink:false },
    { id:"travel", label:"Foreign Travel / Shift", houses:[3,9,12], karakas:["Rahu","Moon","Venus"], rayPref:"any", requireSubLink:false }
  ];

  const BHUVNESH_SEED_EVENTS = [
    { id:"ev_bh_mar", eventType:"marriage", label:"Marriage (Bhuvnesh)", date:"2004-01-17", time:"12:00", note:"Bhuvnesh Marriage — accuracy verification seed" },
    { id:"ev_bh_son1", eventType:"kids_birth", label:"Son Born #1", date:"2005-03-03", time:"12:00", note:"First son born — accuracy verification seed" },
    { id:"ev_bh_son2", eventType:"kids_birth", label:"Son Born #2", date:"2011-07-29", time:"12:00", note:"Second son born — accuracy verification seed" }
  ];

  const esc = (s) => String(s ?? "").replace(/[&<>"']/g, (c) => ({
    "&":"&amp;", "<":"&lt;", ">":"&gt;", '"':"&quot;", "'":"&#39;"
  }[c]));
  const normDeg = (d) => { let x = d % 360; if (x < 0) x += 360; return x; };

  function fmtDateTime(ms, tzMin) {
    const d = new Date(ms + (Number(tzMin) || 330) * 60000);
    return d.toISOString().slice(0, 16).replace("T", " ");
  }
  function fmtDate(ms, tzMin) {
    const d = new Date(ms + (Number(tzMin) || 330) * 60000);
    return d.toISOString().slice(0, 10);
  }
  function fmtDms(deg) {
    const d = Math.floor(deg);
    const mF = (deg - d) * 60;
    const m = Math.floor(mF);
    const s = Math.round((mF - m) * 60);
    return `${String(d).padStart(2,"0")}°${String(m).padStart(2,"0")}'${String(s).padStart(2,"0")}"`;
  }

  // Exact 3-level KP Lordship (Star -> Sub -> Sub-Sub)
  function calcSubSub(sidLon) {
    const lon = normDeg(sidLon);
    const nakSpan = 360 / 27;
    const nakIdx = Math.min(26, Math.floor(lon / nakSpan));
    const off = lon - nakIdx * nakSpan;
    const pada = Math.min(4, Math.floor(off / (nakSpan / 4)) + 1);
    const signIdx = Math.floor(lon / 30);
    const starLord = DASHA_ORDER[nakIdx % 9];
    const sIdx = DASHA_ORDER.indexOf(starLord);
    let cur = 0, subLord = starLord, subOff = 0, subSpan = nakSpan;
    for (let i = 0; i < 9; i++) {
      const l = DASHA_ORDER[(sIdx + i) % 9];
      const sp = (DASHA_YEARS[l] / 120) * nakSpan;
      if (off < cur + sp + 1e-10) { subLord = l; subOff = Math.max(0, off - cur); subSpan = sp; break; }
      cur += sp;
    }
    const ssIdx = DASHA_ORDER.indexOf(subLord);
    let cur2 = 0, subSubLord = subLord;
    for (let i = 0; i < 9; i++) {
      const l = DASHA_ORDER[(ssIdx + i) % 9];
      const sp = (DASHA_YEARS[l] / 120) * subSpan;
      if (subOff < cur2 + sp + 1e-10) { subSubLord = l; break; }
      cur2 += sp;
    }
    return { signIdx, signLord: SIGN_LORDS[signIdx], nakIdx, pada, starLord, subLord, subSubLord, degInSign: lon % 30, fracInNak: off / nakSpan };
  }

  // Full Whole Sign Natal Snapshot + Owned Houses + Vastu + Ray Rules
  function computeWholeSignProfile(cfg) {
    const E = global.AstrolabeEphemeris;
    const [by, bm, bd] = String(cfg.birthDate || "1975-08-19").split("-").map(Number);
    const [bh, bmi] = String(cfg.birthTime || "14:55").split(":").map(Number);
    const tz = isNaN(Number(cfg.tz)) ? 330 : Number(cfg.tz);
    const lat = isNaN(Number(cfg.lat)) ? 31.5143 : Number(cfg.lat);
    const lon = isNaN(Number(cfg.lon)) ? 75.9115 : Number(cfg.lon);
    const bt = E.toJulianDay(by, bm, bd, bh || 0, bmi || 0, 0, tz);
    const birthMs = Date.UTC(by, (bm || 1) - 1, bd || 1, bh || 0, bmi || 0, 0) - tz * 60000;
    const ws = E.calcWholeSignChartAt(bt.jd, lat, lon);

    const lagnaSign = ws.lagnaSignIdx;
    const lagnaLord = SIGN_LORDS[lagnaSign];
    const ascExt = calcSubSub(ws.ascSid);

    // Waxing Moon at birth?
    const sunSid = ws.planetPositions.Sun.sidLon;
    const moonSid = ws.planetPositions.Moon.sidLon;
    const moonTithi = Math.floor(normDeg(moonSid - sunSid) / 12) + 1;
    const birthMoonBenefic = moonTithi <= 15;

    const getOwnedHouses = (planet) => {
      const owns = (OWN_SIGNS[planet] || []).map((sIdx) => ((sIdx - lagnaSign + 12) % 12) + 1);
      return [...new Set(owns)].sort((a, b) => a - b);
    };

    const planetMeta = {};
    PLANETS.forEach((p) => {
      const raw = ws.planetPositions[p];
      const ext = calcSubSub(raw.sidLon);
      const ownedHouses = getOwnedHouses(p);
      let nature = "malefic";
      if (p === "Jupiter" || p === "Venus" || p === "Mercury") nature = "benefic";
      if (p === "Moon") nature = birthMoonBenefic ? "benefic" : "malefic";
      const dusthana = [6, 8, 12].includes(raw.house);
      const rayColor = (nature === "benefic" && !dusthana) ? "green" : (nature === "malefic" && dusthana ? "red" : (nature === "benefic" ? "green" : "red"));
      const vastu = SIGN_VASTU[ext.signIdx];
      planetMeta[p] = {
        planet: p, abbr: PL_ABBR[p], house: raw.house, ownedHouses,
        signIdx: ext.signIdx, sign: ZODIAC[ext.signIdx], rashiName: RASHI_NAMES[ext.signIdx],
        signLord: ext.signLord, degInSign: ext.degInSign, sidLon: raw.sidLon,
        nakIdx: ext.nakIdx, nakshatra: raw.nakshatra, pada: ext.pada,
        starLord: ext.starLord, subLord: ext.subLord, subSubLord: ext.subSubLord,
        isRetro: raw.isRetro, nature, rayColor, vastu,
        allHousesConnected: [...new Set([raw.house, ...ownedHouses])].sort((a, b) => a - b)
      };
    });

    // Enrich each planet with 3-tier KP significator houses (Planet + Star Lord + Sub-Lord + Sub-Sub-Lord)
    PLANETS.forEach((p) => {
      const m = planetMeta[p];
      const starM = planetMeta[m.starLord];
      const subM = planetMeta[m.subLord];
      const subSubM = planetMeta[m.subSubLord];
      m.starHouses = starM ? starM.allHousesConnected : [];
      m.subHouses = subM ? subM.allHousesConnected : [];
      m.subSubHouses = subSubM ? subSubM.allHousesConnected : [];
      m.fullHouses = [...new Set([...m.allHousesConnected, ...m.starHouses, ...m.subHouses])].sort((a, b) => a - b);
    });

    return { cfg, birthMs, tz, ayanamsha: ws.ayanamsa, lagnaSign, lagnaLord, ascSid: ws.ascSid, ascExt, ascNak: ws.ascKp.nakshatra, moonSid, moonTithi, birthMoonBenefic, planetMeta };
  }

  // ==================== EXACT 5-LEVEL VIMSHOTTARI ENGINE ====================
  function buildMds(birthMs, moonSid) {
    const ext = calcSubSub(moonSid);
    const startIdx = ext.nakIdx % 9;
    const mds = [];
    let cur = birthMs;
    for (let i = 0; i < 9; i++) {
      const lord = DASHA_ORDER[(startIdx + i) % 9];
      const fullYrs = DASHA_YEARS[lord];
      const fullStartMs = (i === 0) ? (birthMs - fullYrs * ext.fracInNak * YEAR_MS) : cur;
      const endMs = fullStartMs + fullYrs * YEAR_MS;
      mds.push({ level:"MD", lord, startMs: i === 0 ? birthMs : fullStartMs, fullStartMs, endMs, durMs: endMs - fullStartMs });
      cur = endMs;
    }
    return mds;
  }

  function expandChildren(parent, childLevel) {
    const idx = DASHA_ORDER.indexOf(parent.lord);
    const baseStart = parent.fullStartMs !== undefined ? parent.fullStartMs : parent.startMs;
    const dur = parent.endMs - baseStart;
    const out = [];
    let cur = baseStart;
    for (let i = 0; i < 9; i++) {
      const lord = DASHA_ORDER[(idx + i) % 9];
      const cDur = dur * (DASHA_YEARS[lord] / 120);
      out.push({ level: childLevel, lord, startMs: cur, fullStartMs: cur, endMs: cur + cDur, durMs: cDur });
      cur += cDur;
    }
    return out;
  }

  function get5LevelChainAt(birthMs, moonSid, targetMs) {
    const mds = buildMds(birthMs, moonSid);
    const md = mds.find((m) => targetMs >= m.fullStartMs && targetMs < m.endMs) || mds[mds.length - 1];
    const ad = expandChildren(md, "AD").find((a) => targetMs >= a.startMs && targetMs < a.endMs) || expandChildren(md, "AD")[0];
    const pd = expandChildren(ad, "PD").find((p) => targetMs >= p.startMs && targetMs < p.endMs) || expandChildren(ad, "PD")[0];
    const sd = expandChildren(pd, "SD").find((s) => targetMs >= s.startMs && targetMs < s.endMs) || expandChildren(pd, "SD")[0];
    const pr = expandChildren(sd, "PR").find((r) => targetMs >= r.startMs && targetMs < r.endMs) || expandChildren(sd, "PR")[0];
    return { md, ad, pd, sd, pr };
  }

  function lookupByDashaSelection(birthMs, moonSid, mdL, adL, pdL, sdL, prL) {
    const mds = buildMds(birthMs, moonSid);
    const md = mds.find((m) => m.lord === mdL) || mds[0];
    if (!adL) return { md, ad:null, pd:null, sd:null, pr:null, target:md };
    const ad = expandChildren(md, "AD").find((a) => a.lord === adL);
    if (!ad) return { md, ad:null, pd:null, sd:null, pr:null, target:md };
    if (!pdL) return { md, ad, pd:null, sd:null, pr:null, target:ad };
    const pd = expandChildren(ad, "PD").find((p) => p.lord === pdL);
    if (!pd) return { md, ad, pd:null, sd:null, pr:null, target:ad };
    if (!sdL) return { md, ad, pd, sd:null, pr:null, target:pd };
    const sd = expandChildren(pd, "SD").find((s) => s.lord === sdL);
    if (!sd) return { md, ad, pd, sd:null, pr:null, target:pd };
    if (!prL) return { md, ad, pd, sd, pr:null, target:sd };
    const pr = expandChildren(sd, "PR").find((r) => r.lord === prL) || sd;
    return { md, ad, pd, sd, pr, target:pr };
  }

  // ==================== SURVEY RULES & EVENT ACCURACY SCORER ====================
  function getRules() {
    try {
      const raw = JSON.parse(localStorage.getItem(RULES_KEY) || "null");
      if (Array.isArray(raw) && raw.length) return raw;
    } catch (_) {}
    return DEFAULT_RULES.map((r) => Object.assign({}, r, { houses: r.houses.slice(), karakas: r.karakas.slice() }));
  }
  function saveRules(list) {
    try { localStorage.setItem(RULES_KEY, JSON.stringify(list)); } catch (_) {}
  }
  function getEvents() {
    try {
      const raw = JSON.parse(localStorage.getItem(EVENTS_KEY) || "null");
      if (Array.isArray(raw)) return raw;
    } catch (_) {}
    return BHUVNESH_SEED_EVENTS.slice();
  }
  function saveEvents(list) {
    try { localStorage.setItem(EVENTS_KEY, JSON.stringify(list.slice(0, 120))); } catch (_) {}
  }

  function evaluateEventAccuracy(profile, rule, eventDateStr, eventTimeStr) {
    const [ey, em, ed] = String(eventDateStr).split("-").map(Number);
    const [eh, emi] = String(eventTimeStr || "12:00").split(":").map(Number);
    const eventMs = Date.UTC(ey, (em || 1) - 1, ed || 1, eh || 12, emi || 0, 0) - profile.tz * 60000;
    const chain = get5LevelChainAt(profile.birthMs, profile.moonSid, eventMs);

    // Transit SBC light rays on that exact event date!
    let sbcSt = null;
    try {
      if (global.AstrolabeSbcSoft?.computeSbcState) {
        sbcSt = global.AstrolabeSbcSoft.computeSbcState({
          name: profile.cfg.name, birthDate: profile.cfg.birthDate, birthTime: profile.cfg.birthTime,
          tz: profile.tz, transitDate: eventDateStr, transitTime: eventTimeStr || "12:00",
          ayanamsha: profile.cfg.ayanamsha || "lahiri", includeAbhijit: profile.cfg.includeAbhijit !== false
        });
      }
    } catch (_) {}

    const levels = [
      { key:"MD", label:"Mahadasha", weight:24, node:chain.md },
      { key:"AD", label:"Antardasha", weight:22, node:chain.ad },
      { key:"PD", label:"Pratyantardasha", weight:18, node:chain.pd },
      { key:"SD", label:"Sookshma", weight:16, node:chain.sd },
      { key:"PR", label:"Pran", weight:10, node:chain.pr }
    ];

    let totalScore = 0;
    const details = levels.map((lv) => {
      const m = profile.planetMeta[lv.node.lord];
      const ownHits = m.allHousesConnected.filter((h) => rule.houses.includes(h));
      const starHits = m.starHouses.filter((h) => rule.houses.includes(h));
      const subHits = m.subHouses.filter((h) => rule.houses.includes(h));
      const subSubHits = m.subSubHouses.filter((h) => rule.houses.includes(h));
      const isKaraka = rule.karakas.includes(lv.node.lord) || rule.karakas.includes(m.starLord) || rule.karakas.includes(m.subLord) || rule.karakas.includes(m.subSubLord);

      let pts = 0;
      const reasons = [];
      if (ownHits.length) { pts += 0.30; reasons.push(`Occ/Own H${ownHits.join(",")}`); }
      if (starHits.length) { pts += 0.25; reasons.push(`Star ${m.starLord}→H${starHits.join(",")}`); }
      if (subHits.length) { pts += 0.25; reasons.push(`SL ${m.subLord}→H${subHits.join(",")}`); }
      if (subSubHits.length) { pts += 0.12; reasons.push(`SSL ${m.subSubLord}→H${subSubHits.join(",")}`); }
      if (isKaraka) { pts += 0.20; reasons.push("Karaka Link"); }
      if (rule.requireSubLink && !subHits.length && !subSubHits.length && !rule.karakas.includes(m.subLord)) {
        pts *= 0.80;
      }
      pts = Math.min(1, pts);
      totalScore += pts * lv.weight;

      return {
        level: lv.key, levelLabel: lv.label, lord: lv.node.lord,
        startStr: fmtDateTime(Math.max(profile.birthMs, lv.node.startMs), profile.tz),
        endStr: fmtDateTime(lv.node.endMs, profile.tz),
        meta: m, ownHits, starHits, subHits, subSubHits, isKaraka,
        levelPct: Math.round(pts * 100),
        reasons
      };
    });

    // Transit SBC Light Ray bonus (10 pts max)
    let transitBenefic = 0, transitMalefic = 0;
    let janmaRayNet = 0;
    if (sbcSt) {
      const keyPts = sbcSt.sensitiveNaks.filter((s) => [1, 2, 10, 16, 18, 25, 27].includes(s.offset));
      keyPts.forEach((s) => { transitBenefic += s.benefic; transitMalefic += s.malefic; });
      const janma = sbcSt.sensitiveNaks.find((s) => s.offset === 1);
      if (janma) janmaRayNet = janma.net;
      const rayMatch = rule.rayPref === "green"
        ? (transitBenefic >= transitMalefic ? 1.0 : 0.45)
        : (rule.rayPref === "red" ? (transitMalefic >= transitBenefic ? 1.0 : 0.45) : 0.8);
      totalScore += rayMatch * 10;
    } else {
      totalScore += 7;
    }

    const accuracyPct = Math.max(15, Math.min(99, Math.round(totalScore)));
    const rayStatus = transitBenefic >= transitMalefic ? "green" : "red";
    return { eventDateStr, eventTimeStr, rule, chain, details, accuracyPct, transitBenefic, transitMalefic, janmaRayNet, rayStatus, sbcSt };
  }

  // ==================== WHOLE SIGN BIRTH CHART SVG (Matches Wheel 12-Box Lord Colors!) ====================
  function buildWholeSignSvg(profile, highlightPlanet, compact) {
    const sz = compact ? 380 : 480;
    const cell = sz / 4;
    const bySign = {};
    for (let s = 0; s < 12; s++) bySign[s] = [];
    PLANETS.forEach((p) => bySign[profile.planetMeta[p].signIdx].push(profile.planetMeta[p]));

    const RASHI_BG = ["#DC2626","#D1D5DB","#22C55E","#FFFFFF","#F97316","#22C55E","#D1D5DB","#DC2626","#FACC15","#000000","#000000","#FACC15"];
    const RASHI_FG = ["#FFFFFF","#111111","#111111","#111111","#111111","#111111","#111111","#FFFFFF","#111111","#FFFFFF","#FFFFFF","#111111"];

    const cells = GRID_CELLS.map(([col, row, sIdx]) => {
      const x = col * cell, y = row * cell;
      const hNum = ((sIdx - profile.lagnaSign + 12) % 12) + 1;
      const isLagna = sIdx === profile.lagnaSign;
      const occ = bySign[sIdx] || [];
      const hasHl = highlightPlanet && occ.some((o) => o.planet === highlightPlanet);
      const chips = occ.map((o, idx) => {
        const pr = Math.floor(idx / 3), pc = idx % 3;
        const rowN = Math.min(3, occ.length - pr * 3);
        const cw = compact ? 27 : 33, ch = compact ? 18 : 22, gap = 3;
        const tw = rowN * cw + (rowN - 1) * gap;
        const cx = x + (cell - tw) / 2 + pc * (cw + gap);
        const cy = y + cell * 0.56 + pr * (ch + 3);
        const pst = PL_STYLE[o.planet];
        const isH = highlightPlanet === o.planet;
        const rayCol = o.rayColor === "green" ? "#16a34a" : "#dc2626";
        return `<rect x="${cx.toFixed(1)}" y="${cy.toFixed(1)}" width="${cw}" height="${ch}" rx="4" fill="${pst.bg}" stroke="${isH ? "#2563EB" : rayCol}" stroke-width="${isH ? 3 : 2}"/>
          <text x="${(cx + cw/2).toFixed(1)}" y="${(cy + ch/2).toFixed(1)}" font-family="DejaVu Sans,Arial,sans-serif" font-size="${compact ? 10 : 11.5}" font-weight="bold" fill="${pst.fg}" text-anchor="middle" dominant-baseline="central">${o.abbr}${o.isRetro && o.planet !== "Rahu" && o.planet !== "Ketu" ? "℞" : ""}</text>`;
      }).join("");

      return `<rect x="${x}" y="${y}" width="${cell}" height="${cell}" fill="${RASHI_BG[sIdx]}" stroke="${hasHl ? "#2563EB" : (isLagna ? "#F59E0B" : "#0F172A")}" stroke-width="${hasHl ? 4.5 : (isLagna ? 4 : 2.2)}"/>
        <text x="${x + 8}" y="${y + 15}" font-family="DejaVu Sans,Arial,sans-serif" font-size="${compact ? 11 : 12.5}" font-weight="bold" fill="${RASHI_FG[sIdx]}">H${hNum}${isLagna ? "★" : ""}</text>
        <text x="${x + cell - 7}" y="${y + 15}" font-family="DejaVu Sans,Arial,sans-serif" font-size="${compact ? 10.5 : 12}" font-weight="bold" fill="${RASHI_FG[sIdx]}" text-anchor="end">${sIdx + 1} ${ZOD_SHORT[sIdx]}</text>
        <text x="${x + cell/2}" y="${y + (compact ? 33 : 40)}" font-family="DejaVu Sans,Arial,sans-serif" font-size="${compact ? 11 : 13}" font-weight="bold" fill="${RASHI_FG[sIdx]}" text-anchor="middle">${RASHI_NAMES[sIdx]}</text>
        ${chips}`;
    }).join("");

    // White divider between black Saturn Makara (col 0, row 2) & Kumbha (col 0, row 1)
    const satLine = `<line x1="2" y1="${cell * 2}" x2="${cell - 2}" y2="${cell * 2}" stroke="#FFFFFF" stroke-width="2"/>`;

    return `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 ${sz} ${sz}" width="100%" style="max-width:${sz}px;display:block;margin:0 auto;border-radius:10px;background:#fff;">
      ${cells}${satLine}
      <rect x="${cell}" y="${cell}" width="${cell * 2}" height="${cell * 2}" fill="#FFFBEB" stroke="#0F172A" stroke-width="2.6"/>
      <text x="${sz/2}" y="${sz/2 - (compact ? 22 : 28)}" font-family="DejaVu Sans,Arial,sans-serif" font-size="${compact ? 14 : 17}" font-weight="bold" fill="#4c1d95" text-anchor="middle">WHOLE SIGN D1</text>
      <text x="${sz/2}" y="${sz/2 - (compact ? 2 : 4)}" font-family="DejaVu Sans,Arial,sans-serif" font-size="${compact ? 12 : 14}" font-weight="bold" fill="#1e293b" text-anchor="middle">${esc(profile.cfg.name)}</text>
      <text x="${sz/2}" y="${sz/2 + (compact ? 17 : 20)}" font-family="DejaVu Sans,Arial,sans-serif" font-size="${compact ? 11 : 12.5}" font-weight="bold" fill="#7c2d12" text-anchor="middle">Lagna: ${ZODIAC[profile.lagnaSign]} ${profile.ascExt.degInSign.toFixed(1)}°</text>
      <text x="${sz/2}" y="${sz/2 + (compact ? 35 : 40)}" font-family="DejaVu Sans,Arial,sans-serif" font-size="${compact ? 10 : 11.5}" fill="#475569" text-anchor="middle">Lahiri ${profile.ayanamsha.toFixed(3)}° · Vastu Rays</text>
    </svg>`;
  }

  // ==================== UI STATE ====================
  let _lastProfile = null;
  let _hostEl = null;
  let _lookupDate = new Date().toISOString().slice(0, 10);
  let _lookupTime = "12:00";
  let _selMd = "";
  let _selAd = "";
  let _selPd = "";
  let _selSd = "";
  let _selPr = "";
  let _expandMd = "";
  let _expandAd = "";
  let _expandPd = "";
  let _expandSd = "";
  let _newEvType = "marriage";
  let _newEvDate = "2004-01-17";
  let _newEvLabel = "";
  let _newEvNote = "";

  function ensureStyles() {
    if (document.getElementById("skSurveyStyles")) return;
    const s = document.createElement("style");
    s.id = "skSurveyStyles";
    s.textContent = `
      .sv-grid2{display:grid;grid-template-columns:repeat(auto-fit,minmax(310px,1fr));gap:12px;align-items:start;}
      .sv-card{background:#fff;border:1.5px solid #cbd5e1;border-radius:12px;padding:12px;}
      .sv-card h4{margin:0 0 8px;color:#4c1d95;font-size:0.93rem;border-bottom:1.5px solid #ede9fe;padding-bottom:4px;}
      .sv-dlink{background:none;border:none;color:#1d4ed8;text-decoration:underline;font-weight:800;cursor:pointer;padding:2px 4px;font-size:0.8rem;}
      .sv-dlink:hover{background:#eff6ff;border-radius:4px;}
      .sv-chip-g{display:inline-block;padding:2px 7px;border-radius:999px;background:#dcfce7;color:#166534;font-weight:800;font-size:0.72rem;}
      .sv-chip-r{display:inline-block;padding:2px 7px;border-radius:999px;background:#fee2e2;color:#991b1b;font-weight:800;font-size:0.72rem;}
      .sv-tree-row{display:flex;flex-wrap:wrap;align-items:center;gap:6px;padding:5px 8px;border-bottom:1px solid #f1f5f9;font-size:0.78rem;}
      .sv-modal-bg{position:fixed;inset:0;background:rgba(15,23,42,0.68);z-index:9999;display:flex;align-items:center;justify-content:center;padding:14px;}
      .sv-modal{background:#fff;border:2.5px solid #4c1d95;border-radius:16px;max-width:640px;width:100%;max-height:90vh;overflow-y:auto;padding:16px;box-shadow:0 24px 60px rgba(0,0,0,0.45);}
    `;
    document.head.appendChild(s);
  }

  function showDashaPopup(level, lord, startMs, endMs) {
    if (!_lastProfile) return;
    const old = document.getElementById("svDashaModalBg");
    if (old) old.remove();
    const p = _lastProfile;
    const m = p.planetMeta[lord];
    const startStr = fmtDateTime(Math.max(p.birthMs, startMs), p.tz);
    const endStr = fmtDateTime(endMs, p.tz);
    const midMs = (Math.max(p.birthMs, startMs) + endMs) / 2;
    const midDate = fmtDate(midMs, p.tz);
    const chain = get5LevelChainAt(p.birthMs, p.moonSid, midMs);
    const svg = buildWholeSignSvg(p, lord, true);
    const rules = getRules();
    const matchBadges = rules.slice(0, 5).map((r) => {
      const hit = m.fullHouses.filter((h) => r.houses.includes(h));
      return `<span class="${hit.length ? "sv-chip-g" : "sv-chip-r"}" style="margin:2px;">${esc(r.label)}: ${hit.length ? "H" + hit.join(",") : "—"}</span>`;
    }).join("");

    const div = document.createElement("div");
    div.id = "svDashaModalBg";
    div.className = "sv-modal-bg";
    div.onclick = (e) => { if (e.target === div) div.remove(); };
    div.innerHTML = `<div class="sv-modal">
      <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;margin-bottom:8px;">
        <h3 style="margin:0;color:#4c1d95;font-size:1.08rem;">${level} — ${lord} (${m.rayColor.toUpperCase()} RAY)</h3>
        <button type="button" class="btn btn-xs btn-red" onclick="document.getElementById('svDashaModalBg').remove()">✕ Close</button>
      </div>
      <div style="background:#f5f3ff;border:1.5px solid #c4b5fd;border-radius:10px;padding:8px 10px;font-size:0.81rem;margin-bottom:10px;">
        <strong>Started:</strong> ${startStr} &nbsp;→&nbsp; <strong>Ended:</strong> ${endStr}<br/>
        <strong>Full Chain at Midpoint:</strong> ${chain.md.lord} → ${chain.ad.lord} → ${chain.pd.lord} → ${chain.sd.lord} → ${chain.pr.lord}<br/>
        <strong>Sign / House / Vastu:</strong> ${m.signIdx + 1} ${m.rashiName} (H${m.house}) · ${m.vastu.dir}<br/>
        <strong>Nakshatra / SL / SSL:</strong> ${m.nakshatra} P${m.pada} · Star: <b>${m.starLord}</b> · Sub: <b>${m.subLord}</b> · Sub-Sub: <b>${m.subSubLord}</b><br/>
        <strong>Houses Connected (Occ/Own/Star/SL):</strong> H${m.fullHouses.join(", H")}
      </div>
      <div style="margin-bottom:10px;">${matchBadges}</div>
      <div>${svg}</div>
      <div style="display:flex;gap:8px;flex-wrap:wrap;justify-content:flex-end;margin-top:10px;">
        <button type="button" class="btn btn-sm btn-gold" onclick="document.getElementById('svDashaModalBg').remove();window.AstrolabeShaktiSoft?._jumpToDate('${midDate}')">🔥 Jump Shakti Wheel to ${midDate}</button>
        <button type="button" class="btn btn-sm btn-green" onclick="document.getElementById('svDashaModalBg').remove();window.AstrolabeShaktiSurvey._setLookupDate('${midDate}')">📅 Load in Date Form</button>
      </div>
    </div>`;
    document.body.appendChild(div);
  }

  function renderInto(container, cfg) {
    ensureStyles();
    _hostEl = container;
    const profile = computeWholeSignProfile(cfg);
    _lastProfile = profile;
    const mds = buildMds(profile.birthMs, profile.moonSid);
    if (!_selMd) _selMd = mds[0].lord;

    // 1. Whole Sign Chart & Vastu/KP/Ray table
    const wsSvg = buildWholeSignSvg(profile, _selMd || "", false);
    const pRows = PLANETS.map((pn) => {
      const m = profile.planetMeta[pn];
      const pst = PL_STYLE[pn];
      return `<tr>
        <td><span style="display:inline-block;padding:2px 7px;border-radius:5px;background:${pst.bg};color:${pst.fg};border:1px solid ${pst.stroke};font-weight:800;">${pn}${m.isRetro && pn !== "Rahu" && pn !== "Ketu" ? "℞" : ""}</span></td>
        <td><strong>H${m.house}</strong> (Owns ${m.ownedHouses.join(",") || "—"})</td>
        <td>${m.signIdx + 1} ${m.rashiName} ${fmtDms(m.degInSign)}</td>
        <td>${m.vastu.dir}</td>
        <td>${m.nakshatra} P${m.pada}</td>
        <td>${m.starLord} / <b>${m.subLord}</b> / ${m.subSubLord}</td>
        <td><span class="${m.rayColor === "green" ? "sv-chip-g" : "sv-chip-r"}">${m.rayColor === "green" ? "🟢 GREEN (+)" : "🔴 RED (−)"}</span></td>
      </tr>`;
    }).join("");

    // 2. Date Lookup Result
    const rules = getRules();
    const lookupRule = rules.find((r) => r.id === _newEvType) || rules[0];
    const dateEval = evaluateEventAccuracy(profile, lookupRule, _lookupDate, _lookupTime);

    // 3. Dasha Chain Lookup Result (MD -> AD -> PD -> SD -> PR)
    const dashaRes = lookupByDashaSelection(profile.birthMs, profile.moonSid, _selMd, _selAd, _selPd, _selSd, _selPr);
    const targetNode = dashaRes.target;
    const tMidDate = fmtDate((Math.max(profile.birthMs, targetNode.startMs) + targetNode.endMs) / 2, profile.tz);

    // 4. Interactive 5-Level Clickable Vimshottari Tree
    let treeHtml = mds.map((md) => {
      const isOpen = _expandMd === md.lord;
      let inner = "";
      if (isOpen) {
        inner = expandChildren(md, "AD").map((ad) => {
          const adOpen = _expandAd === `${md.lord}-${ad.lord}`;
          let pdHtml = "";
          if (adOpen) {
            pdHtml = expandChildren(ad, "PD").map((pd) => {
              const pdOpen = _expandPd === `${md.lord}-${ad.lord}-${pd.lord}`;
              let sdHtml = "";
              if (pdOpen) {
                sdHtml = expandChildren(pd, "SD").map((sd) => {
                  const sdOpen = _expandSd === `${md.lord}-${ad.lord}-${pd.lord}-${sd.lord}`;
                  let prHtml = "";
                  if (sdOpen) {
                    prHtml = `<div style="margin-left:20px;display:flex;flex-wrap:wrap;gap:4px;padding:4px 0;">` +
                      expandChildren(sd, "PR").map((pr) =>
                        `<button type="button" class="sv-dlink" style="font-size:0.72rem;background:#fef3c7;border-radius:5px;padding:2px 6px;" onclick="window.AstrolabeShaktiSurvey._popup('Pran','${pr.lord}',${pr.startMs},${pr.endMs})">${pr.lord} (${fmtDate(pr.startMs, profile.tz)})</button>`
                      ).join("") + `</div>`;
                  }
                  return `<div style="margin-left:18px;border-left:2px solid #e9d5ff;padding-left:6px;">
                    <div class="sv-tree-row">
                      <button type="button" class="btn btn-xs btn-outline" style="min-height:24px;padding:1px 6px;" onclick="window.AstrolabeShaktiSurvey._tog('SD','${md.lord}-${ad.lord}-${pd.lord}-${sd.lord}')">${sdOpen ? "−" : "+"}</button>
                      <strong>SD:</strong> <button type="button" class="sv-dlink" onclick="window.AstrolabeShaktiSurvey._popup('Sookshma','${sd.lord}',${sd.startMs},${sd.endMs})">${sd.lord}</button>
                      <small style="color:#64748b;">${fmtDateTime(sd.startMs, profile.tz)} → ${fmtDateTime(sd.endMs, profile.tz)}</small>
                    </div>${prHtml}
                  </div>`;
                }).join("");
              }
              return `<div style="margin-left:18px;border-left:2px solid #c4b5fd;padding-left:6px;">
                <div class="sv-tree-row">
                  <button type="button" class="btn btn-xs btn-outline" style="min-height:24px;padding:1px 6px;" onclick="window.AstrolabeShaktiSurvey._tog('PD','${md.lord}-${ad.lord}-${pd.lord}')">${pdOpen ? "−" : "+"}</button>
                  <strong>PD:</strong> <button type="button" class="sv-dlink" onclick="window.AstrolabeShaktiSurvey._popup('Pratyantardasha','${pd.lord}',${pd.startMs},${pd.endMs})">${pd.lord}</button>
                  <small style="color:#64748b;">${fmtDate(pd.startMs, profile.tz)} → ${fmtDate(pd.endMs, profile.tz)}</small>
                </div>${sdHtml}
              </div>`;
            }).join("");
          }
          return `<div style="margin-left:18px;border-left:2px solid #a78bfa;padding-left:6px;">
            <div class="sv-tree-row">
              <button type="button" class="btn btn-xs btn-outline" style="min-height:24px;padding:1px 6px;" onclick="window.AstrolabeShaktiSurvey._tog('AD','${md.lord}-${ad.lord}')">${adOpen ? "−" : "+"}</button>
              <strong>AD:</strong> <button type="button" class="sv-dlink" onclick="window.AstrolabeShaktiSurvey._popup('Antardasha','${ad.lord}',${ad.startMs},${ad.endMs})">${ad.lord}</button>
              <small style="color:#475569;">${fmtDate(ad.startMs, profile.tz)} → ${fmtDate(ad.endMs, profile.tz)}</small>
            </div>${pdHtml}
          </div>`;
        }).join("");
      }
      return `<div style="border:1px solid #e2e8f0;border-radius:8px;margin-bottom:5px;background:#fff;">
        <div class="sv-tree-row" style="background:${isOpen ? "#f5f3ff" : "#fff"};">
          <button type="button" class="btn btn-xs btn-outline" style="min-height:26px;padding:2px 7px;" onclick="window.AstrolabeShaktiSurvey._tog('MD','${md.lord}')">${isOpen ? "−" : "+"}</button>
          <strong>MD:</strong> <button type="button" class="sv-dlink" onclick="window.AstrolabeShaktiSurvey._popup('Mahadasha','${md.lord}',${md.startMs},${md.endMs})">${md.lord}</button>
          <span class="${profile.planetMeta[md.lord].rayColor === "green" ? "sv-chip-g" : "sv-chip-r"}">${profile.planetMeta[md.lord].rayColor.toUpperCase()}</span>
          <small style="color:#334155;">${fmtDate(Math.max(profile.birthMs, md.startMs), profile.tz)} → ${fmtDate(md.endMs, profile.tz)}</small>
        </div>${inner}
      </div>`;
    }).join("");

    // 5. Saved Events & Accuracy Scan Table
    const events = getEvents();
    const evRows = events.map((ev) => {
      const rObj = rules.find((r) => r.id === ev.eventType) || rules[0];
      const sc = evaluateEventAccuracy(profile, rObj, ev.date, ev.time || "12:00");
      const c = sc.chain;
      return `<tr>
        <td><strong>${esc(ev.label)}</strong><br/><small style="color:#64748b;">${esc(rObj.label)} · ${esc(ev.date)}</small></td>
        <td style="font-size:0.75rem;">
          <button type="button" class="sv-dlink" onclick="window.AstrolabeShaktiSurvey._popup('Mahadasha','${c.md.lord}',${c.md.startMs},${c.md.endMs})">${c.md.lord}</button> →
          <button type="button" class="sv-dlink" onclick="window.AstrolabeShaktiSurvey._popup('Antardasha','${c.ad.lord}',${c.ad.startMs},${c.ad.endMs})">${c.ad.lord}</button> →
          <button type="button" class="sv-dlink" onclick="window.AstrolabeShaktiSurvey._popup('Pratyantardasha','${c.pd.lord}',${c.pd.startMs},${c.pd.endMs})">${c.pd.lord}</button> →
          <button type="button" class="sv-dlink" onclick="window.AstrolabeShaktiSurvey._popup('Sookshma','${c.sd.lord}',${c.sd.startMs},${c.sd.endMs})">${c.sd.lord}</button> →
          <button type="button" class="sv-dlink" onclick="window.AstrolabeShaktiSurvey._popup('Pran','${c.pr.lord}',${c.pr.startMs},${c.pr.endMs})">${c.pr.lord}</button>
        </td>
        <td><span class="${sc.rayStatus === "green" ? "sv-chip-g" : "sv-chip-r"}">${sc.rayStatus.toUpperCase()} (+${sc.transitBenefic}/−${sc.transitMalefic})</span></td>
        <td><strong style="color:${sc.accuracyPct >= 70 ? "#166534" : sc.accuracyPct >= 50 ? "#b45309" : "#991b1b"};">${sc.accuracyPct}%</strong></td>
        <td style="white-space:nowrap;">
          <button type="button" class="btn btn-xs btn-gold" onclick="window.AstrolabeShaktiSoft?._jumpToDate('${ev.date}')">Wheel</button>
          <button type="button" class="btn btn-xs btn-red" onclick="window.AstrolabeShaktiSurvey._delEvent('${esc(ev.id)}')">✕</button>
        </td>
      </tr>`;
    }).join("");

    // 6. Rules Editor Rows
    const ruleRows = rules.map((r, idx) => `<tr>
      <td><strong>${esc(r.label)}</strong></td>
      <td><input value="${esc(r.houses.join(","))}" data-ridx="${idx}" class="sv-r-houses" style="width:95px;padding:3px 5px;border:1px solid #cbd5e1;border-radius:5px;font-size:0.75rem;"/></td>
      <td><input value="${esc(r.karakas.join(","))}" data-ridx="${idx}" class="sv-r-karakas" style="width:155px;padding:3px 5px;border:1px solid #cbd5e1;border-radius:5px;font-size:0.75rem;"/></td>
      <td><select data-ridx="${idx}" class="sv-r-ray" style="padding:3px;border:1px solid #cbd5e1;border-radius:5px;font-size:0.75rem;">
        <option value="green" ${r.rayPref==="green"?"selected":""}>Green (+)</option>
        <option value="red" ${r.rayPref==="red"?"selected":""}>Red (−)</option>
        <option value="any" ${r.rayPref==="any"?"selected":""}>Any</option>
      </select></td>
      <td><input type="checkbox" data-ridx="${idx}" class="sv-r-sub" ${r.requireSubLink?"checked":""}/></td>
    </tr>`).join("");

    const lordOpts = (sel, allowEmpty) => (allowEmpty ? `<option value="">— Any —</option>` : "") +
      DASHA_ORDER.map((l) => `<option value="${l}" ${l === sel ? "selected" : ""}>${l}</option>`).join("");

    container.innerHTML = `<div style="display:flex;flex-direction:column;gap:12px;">
      <div style="display:flex;flex-wrap:wrap;gap:8px;justify-content:space-between;align-items:center;background:#f5f3ff;border:2px solid #7c3aed;border-radius:12px;padding:10px 12px;">
        <div>
          <strong style="color:#4c1d95;font-size:0.96rem;">📜 Whole Sign Birth Chart · Vedic Vastu · 5-Level Vimshottari &amp; Event Accuracy Survey</strong>
          <div style="font-size:0.75rem;color:#475569;">Native: <b>${esc(cfg.name)}</b> · ${esc(cfg.birthDate)} ${esc(cfg.birthTime)} · ${esc(cfg.city)} · Lagna: <b>${ZODIAC[profile.lagnaSign]} ${fmtDms(profile.ascExt.degInSign)}</b> (${profile.ascNak} P${profile.ascExt.pada}, SL: ${profile.ascExt.subLord})</div>
        </div>
        <div style="display:flex;gap:6px;flex-wrap:wrap;">
          <a href="bhuvnesh-accuracy-scan-report.html?v=20270102" target="_blank" rel="noopener" class="btn btn-xs btn-gold" style="text-decoration:none;display:inline-flex;align-items:center;">📄 Bhuvnesh Accuracy PDF</a>
          <button type="button" class="btn btn-xs btn-green" onclick="window.AstrolabeShaktiSurvey.printSurveyPdf()">🖨 Print This Survey PDF</button>
        </div>
      </div>

      <div class="sv-grid2">
        <div class="sv-card">
          <h4>🧭 Whole Sign Birth Chart (D1 · Color-Coded by Lord)</h4>
          ${wsSvg}
        </div>
        <div class="sv-card">
          <h4>📊 Vedic Vastu · Sign · Nakshatra · Sub / Sub-Sub &amp; Ray Rules</h4>
          <div class="sk-tbl-wrap"><table class="sk-tbl">
            <thead><tr><th>Planet</th><th>House (Owns)</th><th>Sign &amp; Deg</th><th>Vastu Direction</th><th>Nak / Pada</th><th>Star / SL / SSL</th><th>Ray Rule</th></tr></thead>
            <tbody>${pRows}</tbody>
          </table></div>
          <div style="margin-top:6px;font-size:0.72rem;color:#475569;">Lagna Vastu: <b>${SIGN_VASTU[profile.lagnaSign].dir}</b> · Star: <b>${profile.ascExt.starLord}</b> · SL: <b>${profile.ascExt.subLord}</b> · SSL: <b>${profile.ascExt.subSubLord}</b> · Birth Moon: <b>${profile.birthMoonBenefic ? "Waxing (Shukla / Benefic Green)" : "Waning (Krishna / Malefic Red)"}</b></div>
        </div>
      </div>

      <div class="sv-grid2">
        <div class="sv-card">
          <h4>📅 Option A: Fill Date → Related 5-Level Vimshottari &amp; Chart</h4>
          <div style="display:flex;gap:6px;flex-wrap:wrap;margin-bottom:8px;">
            <input type="date" id="svLookupDate" value="${esc(_lookupDate)}" style="padding:6px 8px;border:1.5px solid #c4b5fd;border-radius:8px;font-weight:700;"/>
            <input type="time" id="svLookupTime" value="${esc(_lookupTime)}" style="padding:6px 8px;border:1.5px solid #c4b5fd;border-radius:8px;font-weight:700;"/>
            <select id="svLookupEvent" style="padding:6px 8px;border:1.5px solid #c4b5fd;border-radius:8px;font-weight:700;">
              ${rules.map((r) => `<option value="${esc(r.id)}" ${r.id === _newEvType ? "selected" : ""}>${esc(r.label)}</option>`).join("")}
            </select>
            <button type="button" class="btn btn-xs btn-green" onclick="window.AstrolabeShaktiSurvey._applyDateLookup()">Check Date</button>
          </div>
          <div style="background:#f8fafc;border:1px solid #cbd5e1;border-radius:10px;padding:8px;font-size:0.79rem;">
            <div><strong>Active Chain (${esc(_lookupDate)}):</strong>
              ${dateEval.details.map((d) => `<button type="button" class="sv-dlink" onclick="window.AstrolabeShaktiSurvey._popup('${d.levelLabel}','${d.lord}',${dateEval.chain[d.level.toLowerCase()].startMs},${dateEval.chain[d.level.toLowerCase()].endMs})">${d.level}:${d.lord}</button>`).join(" → ")}
            </div>
            <div style="margin-top:5px;">
              <strong>Condition Match (${esc(lookupRule.label)}):</strong> <strong style="color:${dateEval.accuracyPct >= 70 ? "#166534" : "#b45309"};">${dateEval.accuracyPct}%</strong> ·
              <span class="${dateEval.rayStatus === "green" ? "sv-chip-g" : "sv-chip-r"}">${dateEval.rayStatus.toUpperCase()} RAY (+${dateEval.transitBenefic}/−${dateEval.transitMalefic})</span>
              <button type="button" class="btn btn-xs btn-gold" style="margin-left:6px;" onclick="window.AstrolabeShaktiSoft?._jumpToDate('${_lookupDate}')">🔥 Wheel</button>
            </div>
            <div style="margin-top:6px;display:flex;flex-direction:column;gap:3px;font-size:0.74rem;">
              ${dateEval.details.map((d) => `<div><b>${d.level} ${d.lord}</b> (${d.startStr} → ${d.endStr}) — ${d.reasons.join(" · ") || "Indirect"} [<b>${d.levelPct}%</b>]</div>`).join("")}
            </div>
          </div>
        </div>

        <div class="sv-card">
          <h4>🔗 Option B: Fill Dasha Chain (Maha → Sookshma) → Exact Dates &amp; Chart</h4>
          <div style="display:grid;grid-template-columns:repeat(auto-fit,minmax(100px,1fr));gap:6px;margin-bottom:8px;">
            <div><small style="font-weight:800;color:#4c1d95;">Mahadasha</small><select id="svSelMd" style="width:100%;padding:5px;border:1.5px solid #c4b5fd;border-radius:7px;font-weight:700;">${lordOpts(_selMd, false)}</select></div>
            <div><small style="font-weight:800;color:#4c1d95;">Antardasha</small><select id="svSelAd" style="width:100%;padding:5px;border:1.5px solid #c4b5fd;border-radius:7px;font-weight:700;">${lordOpts(_selAd, true)}</select></div>
            <div><small style="font-weight:800;color:#4c1d95;">Pratyantar</small><select id="svSelPd" style="width:100%;padding:5px;border:1.5px solid #c4b5fd;border-radius:7px;font-weight:700;">${lordOpts(_selPd, true)}</select></div>
            <div><small style="font-weight:800;color:#4c1d95;">Sookshma</small><select id="svSelSd" style="width:100%;padding:5px;border:1.5px solid #c4b5fd;border-radius:7px;font-weight:700;">${lordOpts(_selSd, true)}</select></div>
            <div><small style="font-weight:800;color:#4c1d95;">Pran</small><select id="svSelPr" style="width:100%;padding:5px;border:1.5px solid #c4b5fd;border-radius:7px;font-weight:700;">${lordOpts(_selPr, true)}</select></div>
          </div>
          <div style="background:#fffbeb;border:1.5px solid #f59e0b;border-radius:10px;padding:9px;font-size:0.81rem;">
            <strong>Period Found:</strong> ${fmtDateTime(Math.max(profile.birthMs, targetNode.startMs), profile.tz)} → ${fmtDateTime(targetNode.endMs, profile.tz)}<br/>
            <strong>Active Planet:</strong> <button type="button" class="sv-dlink" onclick="window.AstrolabeShaktiSurvey._popup('${targetNode.level}','${targetNode.lord}',${targetNode.startMs},${targetNode.endMs})">${targetNode.lord} (View Chart Popup)</button>
            <button type="button" class="btn btn-xs btn-gold" style="margin-left:6px;" onclick="window.AstrolabeShaktiSoft?._jumpToDate('${tMidDate}')">🔥 Show on Wheel (${tMidDate})</button>
          </div>
        </div>
      </div>

      <div class="sv-card">
        <h4>🌲 Interactive 5-Level Vimshottari Dasha Tree (Click Any Dasha Link for Popup Chart &amp; Exact Dates)</h4>
        <div style="max-height:360px;overflow-y:auto;">${treeHtml}</div>
      </div>

      <div class="sv-card">
        <h4>📝 Event Logger &amp; Accuracy Survey History (Saved with Full Chart, Dasha &amp; Sub/Sub-Sub Snapshot)</h4>
        <div style="display:flex;gap:6px;flex-wrap:wrap;margin-bottom:8px;">
          <select id="svEvType" style="padding:6px;border:1.5px solid #c4b5fd;border-radius:8px;font-weight:700;">
            ${rules.map((r) => `<option value="${esc(r.id)}" ${r.id === _newEvType ? "selected" : ""}>${esc(r.label)}</option>`).join("")}
          </select>
          <input type="date" id="svEvDate" value="${esc(_newEvDate)}" style="padding:6px;border:1.5px solid #c4b5fd;border-radius:8px;font-weight:700;"/>
          <input id="svEvLabel" value="${esc(_newEvLabel)}" placeholder="Event title (e.g. Marriage / Promotion / Property)" style="flex:1;min-width:170px;padding:6px 8px;border:1.5px solid #c4b5fd;border-radius:8px;"/>
          <input id="svEvNote" value="${esc(_newEvNote)}" placeholder="Optional note" style="min-width:140px;padding:6px 8px;border:1.5px solid #c4b5fd;border-radius:8px;"/>
          <button type="button" class="btn btn-xs btn-green" onclick="window.AstrolabeShaktiSurvey._saveEvent()">💾 Save Event</button>
          <button type="button" class="btn btn-xs btn-outline" onclick="window.AstrolabeShaktiSurvey._exportCsv()">📑 Export CSV</button>
        </div>
        <div class="sk-tbl-wrap"><table class="sk-tbl">
          <thead><tr><th>Event &amp; Date</th><th>5-Level Vimshottari Chain (Clickable)</th><th>Light Ray</th><th>Match %</th><th>Actions</th></tr></thead>
          <tbody>${evRows}</tbody>
        </table></div>
      </div>

      <div class="sv-card">
        <h4>⚙ Survey Condition Rules (Feed Custom Houses, Karakas &amp; Ray Preference)</h4>
        <div class="sk-tbl-wrap"><table class="sk-tbl">
          <thead><tr><th>Condition Type</th><th>Houses (1–12)</th><th>Karaka Planets</th><th>Ray Rule</th><th>Sub-Lord Req</th></tr></thead>
          <tbody>${ruleRows}</tbody>
        </table></div>
        <div style="display:flex;gap:6px;flex-wrap:wrap;margin-top:8px;">
          <button type="button" class="btn btn-xs btn-green" onclick="window.AstrolabeShaktiSurvey._saveRules()">💾 Save Condition Rules</button>
          <input id="svNewRuleName" placeholder="New event type name..." style="padding:5px 8px;border:1.5px solid #cbd5e1;border-radius:7px;"/>
          <button type="button" class="btn btn-xs btn-gold" onclick="window.AstrolabeShaktiSurvey._addRule()">+ Add Rule</button>
        </div>
      </div>
    </div>`;

    // Wire Dasha dropdowns
    ["svSelMd","svSelAd","svSelPd","svSelSd","svSelPr"].forEach((id) => {
      const el = document.getElementById(id);
      if (el) el.onchange = () => {
        _selMd = document.getElementById("svSelMd")?.value || _selMd;
        _selAd = document.getElementById("svSelAd")?.value || "";
        _selPd = document.getElementById("svSelPd")?.value || "";
        _selSd = document.getElementById("svSelSd")?.value || "";
        _selPr = document.getElementById("svSelPr")?.value || "";
        renderInto(_hostEl, cfg);
      };
    });
  }

  function exportCsv() {
    if (!_lastProfile) return;
    const rules = getRules();
    const events = getEvents();
    const rows = [["Event","Type","Date","MD","AD","PD","SD","Pran","Ray","Benefic","Malefic","AccuracyPct"]];
    events.forEach((ev) => {
      const r = rules.find((x) => x.id === ev.eventType) || rules[0];
      const sc = evaluateEventAccuracy(_lastProfile, r, ev.date, ev.time || "12:00");
      rows.push([ev.label, r.label, ev.date, sc.chain.md.lord, sc.chain.ad.lord, sc.chain.pd.lord, sc.chain.sd.lord, sc.chain.pr.lord, sc.rayStatus, sc.transitBenefic, sc.transitMalefic, sc.accuracyPct]);
    });
    const csv = rows.map((r) => r.map((v) => `"${String(v).replace(/"/g, '""')}"`).join(",")).join("\n");
    const blob = new Blob([csv], { type:"text/csv;charset=utf-8" });
    const a = document.createElement("a");
    a.href = URL.createObjectURL(blob);
    a.download = `shakti-survey-${(_lastProfile.cfg.name || "native").toLowerCase().replace(/[^a-z0-9]+/g,"-")}.csv`;
    document.body.appendChild(a); a.click(); a.remove();
  }

  function printSurveyPdf() {
    if (!_lastProfile) return;
    const p = _lastProfile;
    const rules = getRules();
    const events = getEvents();
    const wsSvg = buildWholeSignSvg(p, "", false);
    const evBlocks = events.map((ev, idx) => {
      const r = rules.find((x) => x.id === ev.eventType) || rules[0];
      const sc = evaluateEventAccuracy(p, r, ev.date, ev.time || "12:00");
      return `<div style="page-break-inside:avoid;border:2px solid #7c3aed;border-radius:10px;padding:12px;margin-bottom:14px;">
        <h3 style="margin:0 0 6px;color:#4c1d95;">Event #${idx + 1}: ${esc(ev.label)} (${esc(r.label)}) — ${esc(ev.date)} | Match: ${sc.accuracyPct}% | Ray: ${sc.rayStatus.toUpperCase()}</h3>
        <table><thead><tr><th>Level</th><th>Planet</th><th>Start → End (IST)</th><th>Sign/H</th><th>Nak/SL/SSL</th><th>Reasons</th><th>%</th></tr></thead><tbody>
        ${sc.details.map((d) => `<tr><td><b>${d.level}</b></td><td>${d.lord}</td><td>${d.startStr} → ${d.endStr}</td><td>${d.meta.rashiName} H${d.meta.house}</td><td>${d.meta.nakshatra} / ${d.meta.subLord} / ${d.meta.subSubLord}</td><td>${esc(d.reasons.join(", ") || "—")}</td><td><b>${d.levelPct}%</b></td></tr>`).join("")}
        </tbody></table></div>`;
    }).join("");
    const w = window.open("", "_blank", "width=980,height=820");
    if (!w) { alert("Please allow popups to print the Survey PDF."); return; }
    w.document.write(`<!DOCTYPE html><html><head><meta charset="utf-8"><title>Shakti Survey PDF — ${esc(p.cfg.name)}</title>
      <style>body{font-family:Segoe UI,Arial,sans-serif;padding:18px;color:#1e293b;font-size:11px;}
      h1{margin:0;color:#4c1d95;} table{width:100%;border-collapse:collapse;font-size:10px;}
      th{background:#4c1d95;color:#ffd54f;padding:5px;text-align:left;} td{padding:4px;border:1px solid #cbd5e1;}
      @media print{button{display:none;}}</style></head><body>
      <button onclick="window.print()" style="float:right;padding:8px 14px;font-weight:bold;">🖨 Print / Save PDF</button>
      <h1>Astrolab△E — Shakti Chakra Event Accuracy Scan Report</h1>
      <p><b>Native:</b> ${esc(p.cfg.name)} | <b>DOB:</b> ${esc(p.cfg.birthDate)} ${esc(p.cfg.birthTime)} | <b>City:</b> ${esc(p.cfg.city)} | <b>Lagna:</b> ${ZODIAC[p.lagnaSign]} ${fmtDms(p.ascExt.degInSign)} | <b>Lahiri:</b> ${p.ayanamsha.toFixed(4)}°</p>
      <div style="max-width:420px;margin:10px auto;">${wsSvg}</div>
      ${evBlocks}
      </body></html>`);
    w.document.close();
  }

  global.AstrolabeShaktiSurvey = {
    renderInto,
    computeWholeSignProfile,
    buildWholeSignSvg,
    get5LevelChainAt,
    lookupByDashaSelection,
    evaluateEventAccuracy,
    buildMds,
    expandChildren,
    getRules,
    getEvents,
    printSurveyPdf,
    _popup: showDashaPopup,
    _exportCsv: exportCsv,
    _setLookupDate(d) { _lookupDate = d; if (_hostEl && _lastProfile) renderInto(_hostEl, _lastProfile.cfg); },
    _applyDateLookup() {
      _lookupDate = document.getElementById("svLookupDate")?.value || _lookupDate;
      _lookupTime = document.getElementById("svLookupTime")?.value || _lookupTime;
      _newEvType = document.getElementById("svLookupEvent")?.value || _newEvType;
      if (_hostEl && _lastProfile) renderInto(_hostEl, _lastProfile.cfg);
    },
    _tog(lvl, key) {
      if (lvl === "MD") { _expandMd = (_expandMd === key ? "" : key); _expandAd = _expandPd = _expandSd = ""; }
      else if (lvl === "AD") { _expandAd = (_expandAd === key ? "" : key); _expandPd = _expandSd = ""; }
      else if (lvl === "PD") { _expandPd = (_expandPd === key ? "" : key); _expandSd = ""; }
      else if (lvl === "SD") { _expandSd = (_expandSd === key ? "" : key); }
      if (_hostEl && _lastProfile) renderInto(_hostEl, _lastProfile.cfg);
    },
    _saveEvent() {
      const evType = document.getElementById("svEvType")?.value || "marriage";
      const date = document.getElementById("svEvDate")?.value || "";
      const label = (document.getElementById("svEvLabel")?.value || "").trim() || (getRules().find((r) => r.id === evType)?.label || "Event");
      const note = (document.getElementById("svEvNote")?.value || "").trim();
      if (!date) return;
      const list = getEvents();
      list.unshift({ id:"ev_" + Date.now(), eventType:evType, label, date, time:"12:00", note });
      saveEvents(list);
      _newEvLabel = ""; _newEvNote = "";
      if (_hostEl && _lastProfile) renderInto(_hostEl, _lastProfile.cfg);
      if (typeof global.toast === "function") global.toast("✓ Event saved with full Vimshottari & Sub-Lord snapshot!");
    },
    _delEvent(id) {
      saveEvents(getEvents().filter((e) => e.id !== id));
      if (_hostEl && _lastProfile) renderInto(_hostEl, _lastProfile.cfg);
    },
    _saveRules() {
      const rules = getRules();
      document.querySelectorAll(".sv-r-houses").forEach((el) => {
        const i = Number(el.dataset.ridx);
        if (rules[i]) rules[i].houses = el.value.split(",").map((n) => Number(n.trim())).filter((n) => n >= 1 && n <= 12);
      });
      document.querySelectorAll(".sv-r-karakas").forEach((el) => {
        const i = Number(el.dataset.ridx);
        if (rules[i]) rules[i].karakas = el.value.split(",").map((s) => s.trim()).filter(Boolean);
      });
      document.querySelectorAll(".sv-r-ray").forEach((el) => {
        const i = Number(el.dataset.ridx);
        if (rules[i]) rules[i].rayPref = el.value;
      });
      document.querySelectorAll(".sv-r-sub").forEach((el) => {
        const i = Number(el.dataset.ridx);
        if (rules[i]) rules[i].requireSubLink = !!el.checked;
      });
      saveRules(rules);
      if (_hostEl && _lastProfile) renderInto(_hostEl, _lastProfile.cfg);
      if (typeof global.toast === "function") global.toast("✓ Survey condition rules saved!");
    },
    _addRule() {
      const name = (document.getElementById("svNewRuleName")?.value || "").trim();
      if (!name) return;
      const list = getRules();
      list.push({ id:"custom_" + Date.now(), label:name, houses:[1,10,11], karakas:["Jupiter"], rayPref:"green", requireSubLink:false });
      saveRules(list);
      if (_hostEl && _lastProfile) renderInto(_hostEl, _lastProfile.cfg);
    }
  };
})(typeof window !== "undefined" ? window : globalThis);
