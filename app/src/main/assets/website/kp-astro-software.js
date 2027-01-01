/* Astrolab△E — Complete KP Astrology (Krishnamurti Paddhati) Software
 * Reuses offline Jean Meeus / J2000.0 ephemeris from window.AstrolabeEphemeris.
 * Features:
 *  - Natal KP Chart & KP Horary (Prashna 1–249 exact mathematically generated table)
 *  - True Iterative Placidus Cusps (plus Porphyry option), Mean/True Rahu-Ketu
 *  - Ayanamsha: KP New (Krishnamurti), KP Old, Lahiri (Chitrapaksha), B.V. Raman
 *  - 5-Fold Planet & Cusp Lordship: Sign -> Star -> Sub -> Sub-Sub (Sookshma)
 *  - Retrograde detection via numerical velocity (jd ± 0.05d)
 *  - Ruling Planets (RP) at judgment/live moment + Common/Strong RPs + Node Agents
 *  - 4-Level Significators (A, B, C, D) — Planet-wise & House-wise + Untenanted flags
 *  - Interactive Event Promise Verdict Engine (12 life queries via CSL)
 *  - Western KP Aspects (Planet–Planet & Planet–Cusp) with orb
 *  - Interactive South Indian & North Indian Diamond SVG Charts
 *  - 4-Level Vimshottari Dasha Drilldown (MD -> AD -> PD -> SD) with KP Houses
 *  - Load from Master DB Record, Save/Load Presets (localStorage), Printable A4 Report
 */
(function (global) {
  "use strict";

  const DEG2RAD = Math.PI / 180.0;
  const RAD2DEG = 180.0 / Math.PI;
  const YEAR_MS = 365.2425 * 24 * 3600 * 1000;
  const PRESET_KEY = "astrolabe_kp_software_presets_v1";

  const ZODIAC = ["Aries","Taurus","Gemini","Cancer","Leo","Virgo","Libra","Scorpio","Sagittarius","Capricorn","Aquarius","Pisces"];
  const ZOD_SHORT = ["Ar","Ta","Ge","Cn","Le","Vi","Li","Sc","Sg","Cp","Aq","Pi"];
  const SIGN_LORDS = ["Mars","Venus","Mercury","Moon","Sun","Mercury","Venus","Mars","Jupiter","Saturn","Saturn","Jupiter"];
  const PLANETS = ["Sun","Moon","Mars","Mercury","Jupiter","Venus","Saturn","Rahu","Ketu"];
  const PL_ABBR = { Sun:"Su", Moon:"Mo", Mars:"Ma", Mercury:"Me", Jupiter:"Ju", Venus:"Ve", Saturn:"Sa", Rahu:"Ra", Ketu:"Ke" };
  const PL_COLOR = {
    Sun:"#d9530f", Moon:"#1565c0", Mars:"#c62828", Mercury:"#15803d",
    Jupiter:"#b45309", Venus:"#ad1457", Saturn:"#334155", Rahu:"#5b21b6", Ketu:"#6d4c41"
  };
  const DASHA_ORDER = ["Ketu","Venus","Sun","Moon","Mars","Rahu","Jupiter","Saturn","Mercury"];
  const DASHA_YEARS = { Ketu:7, Venus:20, Sun:6, Moon:10, Mars:7, Rahu:18, Jupiter:16, Saturn:19, Mercury:17 };
  const VARA_LORDS = ["Sun","Moon","Mars","Mercury","Jupiter","Venus","Saturn"];
  const VARA_NAMES = ["Sunday","Monday","Tuesday","Wednesday","Thursday","Friday","Saturday"];
  const NAKSHATRAS = [
    "Ashwini","Bharani","Krittika","Rohini","Mrigashira","Ardra","Punarvasu","Pushya","Ashlesha",
    "Magha","Purva Phalguni","Uttara Phalguni","Hasta","Chitra","Swati","Vishakha","Anuradha","Jyeshtha",
    "Mula","Purva Ashadha","Uttara Ashadha","Shravana","Dhanishta","Shatabhisha","Purva Bhadrapada","Uttara Bhadrapada","Revati"
  ];
  const ROMAN = ["I","II","III","IV","V","VI","VII","VIII","IX","X","XI","XII"];
  const HOUSE_DOMAINS = [
    "Self, Body, Health, Longevity",
    "Wealth, Family, Speech, Maraka",
    "Siblings, Courage, Short Travel, Contracts",
    "Home, Mother, Property, Vehicles, Education",
    "Children, Romance, Speculation, Intellect",
    "Job/Service, Debt, Disease, Victory, Loans",
    "Marriage, Spouse, Business Partner, Maraka",
    "Obstacles, Surgery, Sudden Events, Inheritance",
    "Luck, Father, Higher Education, Long Travel",
    "Career, Status, Karma, Authority, Profession",
    "Gains, Fulfillment of Desires, Network, Recovery",
    "Expenses, Foreign Settlement, Loss, Hospital, Moksha"
  ];

  const KP_QUERIES = [
    { id:"marriage", label:"Marriage / Alliance", cusp:7, fav:[2,7,11], neg:[1,6,10,12], desc:"7th CSL signifying 2, 7, 11 promises marriage; 1, 6, 10 deny or delay." },
    { id:"job", label:"Job / Career Promotion", cusp:10, fav:[2,6,10,11], neg:[5,8,12], desc:"6th/10th CSL signifying 2, 6, 10, 11 promises employment, promotion & gains." },
    { id:"business", label:"Business / Trade Profit", cusp:7, fav:[2,7,10,11], neg:[5,8,12], desc:"7th/10th CSL signifying 2, 7, 10, 11 promises independent business & profit." },
    { id:"child", label:"Childbirth / Progeny", cusp:5, fav:[2,5,11], neg:[1,4,10], desc:"5th CSL signifying 2, 5, 11 promises childbirth; 1, 4, 10 cause denial/delay." },
    { id:"property", label:"Buy Property / Vehicle", cusp:4, fav:[4,11,12], neg:[3,8,10], desc:"4th CSL signifying 4, 11, 12 (invest) promises purchase of property or vehicle." },
    { id:"foreign", label:"Foreign Travel / Visa / PR", cusp:12, fav:[3,9,12], neg:[2,4,11], desc:"12th/9th CSL signifying 3, 9, 12 favors overseas travel, visa & settlement." },
    { id:"wealth", label:"Wealth / Money Gains", cusp:2, fav:[2,6,11], neg:[5,8,12], desc:"2nd/11th CSL signifying 2, 6, 11 promises financial gains & recovery of money." },
    { id:"education", label:"Higher Education / Exam", cusp:4, fav:[4,9,11], neg:[3,6,8,12], desc:"4th/9th CSL signifying 4, 9, 11 supports exam success & higher degrees." },
    { id:"litigation", label:"Court Case / Win Dispute", cusp:6, fav:[6,11], neg:[7,12], desc:"6th CSL signifying 6, 11 grants victory over opponent; 7, 12 favor opponent." },
    { id:"health", label:"Health Recovery / Healing", cusp:1, fav:[1,5,11], neg:[6,8,12], desc:"1st/11th CSL signifying 5, 11 indicates recovery; 6, 8, 12 prolong illness." },
    { id:"surgery", label:"Disease / Surgery Risk", cusp:6, fav:[6,8,12], neg:[1,5,11], desc:"6th/8th CSL signifying 6, 8, 12 warns of health strain or medical procedure." },
    { id:"lost", label:"Recovery of Lost Item", cusp:2, fav:[2,6,11], neg:[5,8,12], desc:"2nd/11th CSL signifying 2, 6, 11 indicates recovery of misplaced items." }
  ];

  const ASPECTS = [
    { name:"Conjunction", symbol:"☌", angle:0, color:"#b45309", nature:"Intense" },
    { name:"Sextile", symbol:"⚹", angle:60, color:"#15803d", nature:"Harmonious" },
    { name:"Square", symbol:"□", angle:90, color:"#c62828", nature:"Challenge" },
    { name:"Trine", symbol:"△", angle:120, color:"#0369a1", nature:"Benefic" },
    { name:"Opposition", symbol:"☍", angle:180, color:"#9333ea", nature:"Polarity" }
  ];

  const esc = (s) => String(s ?? "").replace(/[&<>"']/g, (c) => ({
    "&":"&amp;", "<":"&lt;", ">":"&gt;", '"':"&quot;", "'":"&#39;"
  }[c]));
  const normDeg = (d) => { let x = d % 360; if (x < 0) x += 360; return x; };
  const forwardArc = (a, b) => { const d = normDeg(b - a); return d === 0 ? 360 : d; };
  const fmtDms = (deg) => {
    const x = normDeg(deg);
    const d = Math.floor(x);
    const mf = (x - d) * 60;
    const m = Math.floor(mf);
    const s = Math.round((mf - m) * 60);
    return `${String(d).padStart(2,"0")}°${String(m).padStart(2,"0")}'${String(s === 60 ? 59 : s).padStart(2,"0")}"`;
  };
  const fmtShortDate = (ms) => {
    const dt = new Date(ms);
    if (isNaN(dt.getTime())) return "—";
    const mo = ["Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec"];
    return `${String(dt.getUTCDate()).padStart(2,"0")} ${mo[dt.getUTCMonth()]} ${dt.getUTCFullYear()}`;
  };

  function getAyanamsha(jd, mode) {
    const yrs2000 = (jd - 2451545.0) / 365.25;
    const lahiri = normDeg(23.85708 + yrs2000 * 0.013969);
    if (mode === "kp_new") return normDeg(23.85708 - 0.1003 + yrs2000 * 0.013969); // Krishnamurti New (~6' less than Lahiri)
    if (mode === "kp_old") return normDeg(23.85708 - 0.0955 + yrs2000 * 0.013969);
    if (mode === "raman") return normDeg(22.404 + yrs2000 * 0.013969);
    return lahiri;
  }

  // Exact True Node longitude (Meeus Ch. 47) vs Mean Node
  function trueNorthNodeTrop(jd) {
    const t = (jd - 2451545.0) / 36525.0;
    const omega = normDeg(125.0445479 - 1934.1362891 * t + 0.0020754 * t * t);
    const d = normDeg(297.8501921 + 445267.1114034 * t) * DEG2RAD;
    const m = normDeg(357.5291092 + 35999.0502909 * t) * DEG2RAD;
    const mp = normDeg(134.9633964 + 477198.8675055 * t) * DEG2RAD;
    const f = normDeg(93.2720950 + 483202.0175233 * t) * DEG2RAD;
    const corr = -1.4979 * Math.sin(2 * (d - f)) - 0.1500 * Math.sin(m) - 0.1226 * Math.sin(2 * d) +
      0.1176 * Math.sin(2 * f) - 0.0801 * Math.sin(2 * (mp - f));
    return normDeg(omega + corr);
  }
  function meanNorthNodeTrop(jd) {
    const t = (jd - 2451545.0) / 36525.0;
    return normDeg(125.04452 - 1934.136261 * t + 0.0020708 * t * t);
  }

  // Exact 5-fold KP Lordship: Sign -> Star -> Sub -> Sub-Sub (Sookshma)
  function calcKp5Fold(sidLon) {
    const lon = normDeg(sidLon);
    const signIdx = Math.floor(lon / 30.0);
    const nakSpan = 360.0 / 27.0;
    const nakIdx = Math.min(26, Math.floor(lon / nakSpan));
    const offsetInNak = lon - nakIdx * nakSpan;
    const pada = Math.min(4, Math.floor(offsetInNak / (nakSpan / 4.0)) + 1);
    const starLord = DASHA_ORDER[nakIdx % 9];

    const subSeqStart = DASHA_ORDER.indexOf(starLord);
    let cursor = 0, subLord = starLord, subSpan = nakSpan, offsetInSub = 0;
    for (let i = 0; i < 9; i++) {
      const l = DASHA_ORDER[(subSeqStart + i) % 9];
      const sp = (DASHA_YEARS[l] / 120.0) * nakSpan;
      if (offsetInNak < cursor + sp + 1e-11 || i === 8) {
        subLord = l; subSpan = sp; offsetInSub = Math.max(0, offsetInNak - cursor);
        break;
      }
      cursor += sp;
    }

    const ssSeqStart = DASHA_ORDER.indexOf(subLord);
    let ssCur = 0, subSubLord = subLord;
    for (let i = 0; i < 9; i++) {
      const l = DASHA_ORDER[(ssSeqStart + i) % 9];
      const sp = (DASHA_YEARS[l] / 120.0) * subSpan;
      if (offsetInSub < ssCur + sp + 1e-11 || i === 8) {
        subSubLord = l;
        break;
      }
      ssCur += sp;
    }

    return {
      lon, signIdx, sign: ZODIAC[signIdx], signShort: ZOD_SHORT[signIdx], degInSign: lon % 30.0,
      signLord: SIGN_LORDS[signIdx], nakIdx, nakshatra: NAKSHATRAS[nakIdx], pada,
      starLord, subLord, subSubLord,
      fracInNak: offsetInNak / nakSpan
    };
  }

  // Generate EXACT classical 249 KP Horary Sub-Lord table mathematically!
  let _kp249Cache = null;
  function getKp249Table() {
    if (_kp249Cache) return _kp249Cache;
    const nakSpan = 360.0 / 27.0;
    const rows = [];
    let num = 1;
    for (let n = 0; n < 27; n++) {
      const nakStart = n * nakSpan;
      const starLord = DASHA_ORDER[n % 9];
      const startIdx = DASHA_ORDER.indexOf(starLord);
      let cursor = nakStart;
      for (let i = 0; i < 9; i++) {
        const subLord = DASHA_ORDER[(startIdx + i) % 9];
        const span = (DASHA_YEARS[subLord] / 120.0) * nakSpan;
        const end = cursor + span;
        const sStart = Math.floor((cursor + 1e-9) / 30.0);
        const sEnd = Math.floor((end - 1e-9) / 30.0);
        if (sEnd > sStart) {
          const boundary = sEnd * 30.0;
          rows.push({ no: num++, start: cursor, end: boundary, signIdx: sStart, signLord: SIGN_LORDS[sStart], nakIdx: n, starLord, subLord });
          rows.push({ no: num++, start: boundary, end, signIdx: sEnd % 12, signLord: SIGN_LORDS[sEnd % 12], nakIdx: n, starLord, subLord });
        } else {
          rows.push({ no: num++, start: cursor, end, signIdx: sStart % 12, signLord: SIGN_LORDS[sStart % 12], nakIdx: n, starLord, subLord });
        }
        cursor = end;
      }
    }
    _kp249Cache = rows;
    return rows;
  }

  // True Iterative Placidus Quadrant House Cusps (tropical degrees)
  function calcPlacidusCusps(jd, latDeg, lonDeg) {
    const E = global.AstrolabeEphemeris;
    const { asc, mc } = E.calcAngles(jd, latDeg, lonDeg);
    const clampedLat = Math.max(-60, Math.min(60, latDeg));
    if (Math.abs(latDeg) > 60) return E.calcBhavaCusps(asc, mc);

    const d = jd - 2451545.0;
    const t = d / 36525.0;
    const gmst = normDeg(280.46061837 + 360.98564736629 * d + 0.000387933 * t * t);
    const ramc = normDeg(gmst + lonDeg);
    const eps = (23.439291 - 0.0130042 * t) * DEG2RAD;
    const latRad = clampedLat * DEG2RAD;

    const solveCusp = (raOffsetDeg, semiArcFactor, isUpper) => {
      let lambda = normDeg(mc + raOffsetDeg);
      for (let iter = 0; iter < 20; iter++) {
        const lRad = lambda * DEG2RAD;
        const sinDec = Math.sin(eps) * Math.sin(lRad);
        const tanDec = sinDec / Math.max(1e-6, Math.sqrt(Math.max(1e-6, 1 - sinDec * sinDec)));
        let x = -Math.tan(latRad) * tanDec;
        x = Math.max(-0.999, Math.min(0.999, x));
        const ad = Math.asin(x) * RAD2DEG;
        const f = semiArcFactor * (isUpper ? (90 + ad) : (90 - ad));
        const ra = normDeg(isUpper ? (ramc + f) : (ramc + 180 - f));
        const raRad = ra * DEG2RAD;
        const next = normDeg(Math.atan2(Math.sin(raRad), Math.cos(raRad) * Math.cos(eps)) * RAD2DEG);
        const diff = Math.abs(((next - lambda + 540) % 360) - 180);
        lambda = next;
        if (diff < 1e-4) break;
      }
      return lambda;
    };

    const c11 = solveCusp(30, 1 / 3, true);
    const c12 = solveCusp(60, 2 / 3, true);
    const c2 = solveCusp(120, 2 / 3, false);
    const c3 = solveCusp(150, 1 / 3, false);
    const ic = normDeg(mc + 180);
    const dsc = normDeg(asc + 180);

    // Ensure proper monotonic ordering; fallback to Porphyry if extreme latitude flips a cusp
    const cusps = [asc, c2, c3, ic, normDeg(c11 + 180), normDeg(c12 + 180), dsc, normDeg(c2 + 180), normDeg(c3 + 180), mc, c11, c12];
    const totalArc = cusps.reduce((sum, c, i) => sum + forwardArc(c, cusps[(i + 1) % 12]), 0);
    if (Math.abs(totalArc - 360) > 1.0) return E.calcBhavaCusps(asc, mc);
    return cusps;
  }

  function findHouse(lon, cusps) {
    const n = normDeg(lon);
    for (let i = 0; i < 12; i++) {
      const start = cusps[i];
      const end = cusps[(i + 1) % 12];
      if (normDeg(n - start) < forwardArc(start, end)) return i + 1;
    }
    return 1;
  }

  function getTropPlanet(planet, jd, nodeMode) {
    if (planet === "Rahu") return nodeMode === "true" ? trueNorthNodeTrop(jd) : meanNorthNodeTrop(jd);
    if (planet === "Ketu") return normDeg((nodeMode === "true" ? trueNorthNodeTrop(jd) : meanNorthNodeTrop(jd)) + 180);
    return global.AstrolabeEphemeris.planetTropLon(planet, jd);
  }

  // Compute complete KP Chart (Natal or Horary 1–249)
  function computeKpChart(cfg) {
    const E = global.AstrolabeEphemeris;
    const dob = E.parseDob(cfg.date);
    const tm = E.parseTime24(cfg.time);
    const coords = {
      lat: Number(cfg.lat) || 30.7333,
      lon: Number(cfg.lon) || 76.7794,
      tz: isNaN(Number(cfg.tz)) ? 330 : Number(cfg.tz)
    };
    const { jd, utcMs, localWeekday } = E.toJulianDay(dob.year, dob.month, dob.day, tm.hour, tm.minute, tm.second || 0, coords.tz);
    const ayan = getAyanamsha(jd, cfg.ayanamsha || "kp_new");
    const nodeMode = cfg.nodeMode || "mean";
    const houseSystem = cfg.houseSystem || "placidus";

    let tropCusps = houseSystem === "porphyry"
      ? (() => { const a = E.calcAngles(jd, coords.lat, coords.lon); return E.calcBhavaCusps(a.asc, a.mc); })()
      : calcPlacidusCusps(jd, coords.lat, coords.lon);
    let sidCusps = tropCusps.map((c) => normDeg(c - ayan));

    let horaryInfo = null;
    if (cfg.mode === "horary") {
      const num = Math.max(1, Math.min(249, Math.round(Number(cfg.horaryNo) || 1)));
      const entry = getKp249Table()[num - 1];
      const targetAsc = entry.start + Math.min(1e-5, (entry.end - entry.start) * 0.001);
      const delta = normDeg(targetAsc - sidCusps[0]);
      sidCusps = sidCusps.map((c) => normDeg(c + delta));
      horaryInfo = entry;
    }

    const cusps = sidCusps.map((lon, i) => ({
      house: i + 1,
      roman: ROMAN[i],
      domain: HOUSE_DOMAINS[i],
      ...calcKp5Fold(lon),
      occupants: []
    }));

    const planets = PLANETS.map((name) => {
      const trop = getTropPlanet(name, jd, nodeMode);
      const tropNext = getTropPlanet(name, jd + 0.05, nodeMode);
      const speed = ((tropNext - trop + 540) % 360) - 180;
      const isRetro = name === "Rahu" || name === "Ketu" ? true : (name === "Sun" || name === "Moon" ? false : speed < 0);
      const sid = normDeg(trop - ayan);
      const house = findHouse(sid, sidCusps);
      const kp = calcKp5Fold(sid);
      const ownedHouses = cusps.filter((c) => c.signLord === name).map((c) => c.house);
      return { name, abbr: PL_ABBR[name], color: PL_COLOR[name], isRetro, speedPerDay: speed * 20, house, ownedHouses, ...kp };
    });

    planets.forEach((p) => { cusps[p.house - 1].occupants.push(p.name); });

    const planetByName = {};
    planets.forEach((p) => { planetByName[p.name] = p; });

    // Check which planets are tenanted (someone else is in their star)
    const starTenantMap = {};
    PLANETS.forEach((n) => { starTenantMap[n] = []; });
    planets.forEach((p) => {
      if (p.starLord !== p.name) starTenantMap[p.starLord].push(p.name);
    });

    // Node representation (Rahu / Ketu represent conjoined planets, sign lord, aspecting planets)
    const nodeAgents = {};
    ["Rahu", "Ketu"].forEach((nd) => {
      const np = planetByName[nd];
      const agents = new Set([np.signLord]);
      planets.forEach((op) => {
        if (op.name === nd) return;
        if (op.signIdx === np.signIdx) agents.add(op.name);
        // Vedic 7th opposition + special aspects from Mars(4,8), Jupiter(5,9), Saturn(3,10)
        const dist = ((np.signIdx - op.signIdx + 12) % 12) + 1;
        if (dist === 7 || (op.name === "Mars" && (dist === 4 || dist === 8)) ||
            (op.name === "Jupiter" && (dist === 5 || dist === 9)) ||
            (op.name === "Saturn" && (dist === 3 || dist === 10))) {
          agents.add(op.name);
        }
      });
      nodeAgents[nd] = [...agents];
    });

    // 4-Level KP Significators (A, B, C, D) — Planet-wise AND House-wise
    const planetSig = {};
    planets.forEach((p) => {
      const sl = planetByName[p.starLord];
      const lvlA = sl ? [sl.house] : []; // House occupied by Star Lord (strongest)
      const lvlB = [p.house];            // House occupied by Planet itself
      const lvlC = sl ? [...sl.ownedHouses] : []; // Houses owned by Star Lord
      const lvlD = [...p.ownedHouses];   // Houses owned by Planet itself
      const all = [...new Set([...lvlA, ...lvlB, ...lvlC, ...lvlD])].sort((a, b) => a - b);
      planetSig[p.name] = {
        lvlA, lvlB, lvlC, lvlD, all,
        isUntenanted: starTenantMap[p.name].length === 0,
        tenants: starTenantMap[p.name],
        nodeAgents: nodeAgents[p.name] || []
      };
    });

    // House-wise Significators (A, B, C, D)
    const houseSig = cusps.map((c) => {
      const h = c.house;
      const lvlB = c.occupants.slice(); // Planets in house
      const lvlA = planets.filter((p) => lvlB.includes(p.starLord)).map((p) => p.name); // Planets in star of occupants
      const owner = c.signLord;
      const lvlD = [owner]; // Owner of house
      const lvlC = planets.filter((p) => p.starLord === owner).map((p) => p.name); // Planets in star of owner
      const combined = [...new Set([...lvlA, ...lvlB, ...lvlC, ...lvlD])];
      return { house: h, roman: c.roman, owner, lvlA, lvlB, lvlC, lvlD, combined };
    });

    // Ruling Planets at Judgment / RP Moment (defaults to now or chart moment)
    const rpDate = cfg.rpDate ? E.parseDob(cfg.rpDate) : dob;
    const rpTime = cfg.rpTime ? E.parseTime24(cfg.rpTime) : tm;
    const rpT = E.toJulianDay(rpDate.year, rpDate.month, rpDate.day, rpTime.hour, rpTime.minute, rpTime.second || 0, coords.tz);
    const rpAyan = getAyanamsha(rpT.jd, cfg.ayanamsha || "kp_new");
    const rpAscTrop = E.calcAngles(rpT.jd, coords.lat, coords.lon).asc;
    const rpMoonTrop = getTropPlanet("Moon", rpT.jd, nodeMode);
    const rpAscKp = calcKp5Fold(normDeg(rpAscTrop - rpAyan));
    const rpMoonKp = calcKp5Fold(normDeg(rpMoonTrop - rpAyan));
    const dayLord = VARA_LORDS[rpT.localWeekday];
    const rpAllRaw = [dayLord, rpAscKp.starLord, rpAscKp.signLord, rpAscKp.subLord, rpMoonKp.starLord, rpMoonKp.signLord, rpMoonKp.subLord];
    const rpCounts = {};
    rpAllRaw.forEach((x) => { rpCounts[x] = (rpCounts[x] || 0) + 1; });
    const rpUnique = [...new Set(rpAllRaw)];
    const rpStrong = rpUnique.filter((x) => rpCounts[x] >= 2);
    const rpNodes = [];
    ["Rahu", "Ketu"].forEach((nd) => {
      if (nodeAgents[nd].some((ag) => rpUnique.includes(ag))) rpNodes.push(nd);
    });

    // Western KP Aspects (Planet–Planet & Planet–Cusp)
    const orbMax = Math.max(1, Math.min(12, Number(cfg.orb) || 6));
    const ppAspects = [];
    for (let i = 0; i < planets.length; i++) {
      for (let j = i + 1; j < planets.length; j++) {
        const a = planets[i], b = planets[j];
        const diff = Math.min(normDeg(a.lon - b.lon), normDeg(b.lon - a.lon));
        for (const asp of ASPECTS) {
          const orb = Math.abs(diff - asp.angle);
          if (orb <= orbMax) {
            ppAspects.push({ p1: a.name, p2: b.name, aspect: asp.name, symbol: asp.symbol, color: asp.color, nature: asp.nature, orb });
          }
        }
      }
    }
    const pcAspects = [];
    planets.forEach((p) => {
      cusps.forEach((c) => {
        const diff = Math.min(normDeg(p.lon - c.lon), normDeg(c.lon - p.lon));
        for (const asp of ASPECTS) {
          const orb = Math.abs(diff - asp.angle);
          if (orb <= Math.min(orbMax, 5)) {
            pcAspects.push({ planet: p.name, house: c.house, roman: c.roman, aspect: asp.name, symbol: asp.symbol, color: asp.color, nature: asp.nature, orb });
          }
        }
      });
    });

    // Full 4-Level Vimshottari Timeline
    const dasha = E.buildVimshottariTimeline(utcMs, planetByName.Moon.lon);

    return {
      cfg, coords, jd, utcMs, localWeekday, ayanamsha: ayan, nodeMode, houseSystem,
      horaryInfo, cusps, planets, planetByName, planetSig, houseSig, nodeAgents,
      rulingPlanets: {
        dayName: VARA_NAMES[rpT.localWeekday], dayLord,
        asc: rpAscKp, moon: rpMoonKp, unique: rpUnique, strong: rpStrong, counts: rpCounts,
        nodesRepresenting: rpNodes, label: `${rpDate.year}-${String(rpDate.month).padStart(2,"0")}-${String(rpDate.day).padStart(2,"0")} ${rpTime.hour}:${String(rpTime.minute).padStart(2,"0")}`
      },
      ppAspects, pcAspects, dasha
    };
  }

  // Evaluate KP Event Promise for a query using Cusp Sub-Lord (CSL)
  function evaluateQuery(chart, q) {
    const cusp = chart.cusps[q.cusp - 1];
    const csl = cusp.subLord;
    const cslData = chart.planetSig[csl];
    const sl = chart.planetByName[csl].starLord;
    const slData = chart.planetSig[sl];
    const combined = [...new Set([...cslData.all, ...slData.all])].sort((a, b) => a - b);
    const favHit = combined.filter((h) => q.fav.includes(h));
    const negHit = combined.filter((h) => q.neg.includes(h));
    const starFav = slData.all.filter((h) => q.fav.includes(h));
    const starNeg = slData.all.filter((h) => q.neg.includes(h));
    const cslFav = cslData.lvlB.concat(cslData.lvlD).filter((h) => q.fav.includes(h));

    let verdict = "MIXED / CONDITIONAL";
    let color = "#b45309";
    let bg = "#fff8e1";
    const score = (favHit.length * 2 + starFav.length + cslFav.length) - (negHit.length * 1.5 + starNeg.length * 0.8);
    if (favHit.length >= 2 && negHit.length <= 1 && starFav.length >= 1) {
      verdict = "STRONG YES (PROMISED)"; color = "#0b5d32"; bg = "#e3f7ec";
    } else if (score >= 2 && favHit.length >= 1) {
      verdict = "YES (WITH EFFORT / TIMING)"; color = "#15803d"; bg = "#ecfdf5";
    } else if (negHit.length >= 2 && favHit.length === 0) {
      verdict = "NO / DENIED"; color = "#b91c1c"; bg = "#fef2f2";
    } else if (negHit.length > favHit.length) {
      verdict = "DELAYED / OBSTACLES"; color = "#c2410c"; bg = "#fff7ed";
    }
    // Check if Ruling Planets agree with Cusp Sub-Lord
    const rpMatch = chart.rulingPlanets.unique.includes(csl) || chart.rulingPlanets.unique.includes(sl);
    return { q, cusp, csl, starLord: sl, combined, favHit, negHit, verdict, color, bg, rpMatch, isUntenanted: cslData.isUntenanted };
  }

  // ==================== SVG CHARTS ====================
  function renderSouthIndianSvg(chart) {
    // Standard South Indian 4x4 grid mapping signIdx (0=Aries..11=Pisces) -> [col, row]
    const pos = [[1,0],[2,0],[3,0],[3,1],[3,2],[3,3],[2,3],[1,3],[0,3],[0,2],[0,1],[0,0]];
    const w = 440, h = 360, cw = w / 4, ch = h / 4;
    let cells = "";
    for (let s = 0; s < 12; s++) {
      const [col, row] = pos[s];
      const x = col * cw, y = row * ch;
      const isLag = chart.cusps[0].signIdx === s;
      const pList = chart.planets.filter((p) => p.signIdx === s);
      const cList = chart.cusps.filter((c) => c.signIdx === s);
      const pLines = pList.map((p) => `<tspan fill="${p.color}" font-weight="800">${p.abbr}${p.isRetro && p.name !== "Rahu" && p.name !== "Ketu" ? "℞" : ""} ${Math.floor(p.degInSign)}°</tspan>`).join(" ");
      const cLines = cList.map((c) => `${c.roman}:${Math.floor(c.degInSign)}°`).join(" ");
      cells += `<rect x="${x}" y="${y}" width="${cw}" height="${ch}" fill="${isLag ? "#fff7d6" : "#fffdf9"}" stroke="#5c3522" stroke-width="1.6"/>
        <text x="${x + 5}" y="${y + 13}" font-size="9.5" font-weight="800" fill="#7d5a44">${ZOD_SHORT[s]}${isLag ? " (Asc)" : ""}</text>
        <text x="${x + cw - 5}" y="${y + 13}" text-anchor="end" font-size="8.5" font-weight="700" fill="#9a3412">${esc(cLines)}</text>
        <foreignObject x="${x + 4}" y="${y + 18}" width="${cw - 8}" height="${ch - 22}">
          <div xmlns="http://www.w3.org/1999/xhtml" style="font-size:10px;line-height:1.28;display:flex;flex-wrap:wrap;gap:3px;">
            ${pList.map((p) => `<span style="color:${p.color};font-weight:800;background:#f8f4ee;padding:1px 4px;border-radius:4px;border:1px solid ${p.color}33;">${p.abbr}${p.isRetro && p.name !== "Rahu" && p.name !== "Ketu" ? "℞" : ""} ${Math.floor(p.degInSign)}°</span>`).join("")}
          </div>
        </foreignObject>`;
    }
    const modeLbl = chart.cfg.mode === "horary" ? `HORARY #${chart.horaryInfo.no}` : "NATAL KP";
    return `<svg viewBox="0 0 ${w} ${h}" style="width:100%;max-width:440px;height:auto;border-radius:10px;border:2px solid #26160e;background:#fff;">
      ${cells}
      <rect x="${cw}" y="${ch}" width="${cw * 2}" height="${ch * 2}" fill="#26160e" stroke="#d97706" stroke-width="1.8"/>
      <text x="${w / 2}" y="${h / 2 - 16}" text-anchor="middle" fill="#ffd54f" font-size="14" font-weight="900">KP ${modeLbl}</text>
      <text x="${w / 2}" y="${h / 2 + 2}" text-anchor="middle" fill="#fff" font-size="10.5" font-weight="700">${esc(chart.cfg.name || "Chart")}</text>
      <text x="${w / 2}" y="${h / 2 + 18}" text-anchor="middle" fill="#ffe082" font-size="9.5">${esc(chart.cfg.date)} · ${esc(chart.cfg.time)}</text>
      <text x="${w / 2}" y="${h / 2 + 33}" text-anchor="middle" fill="#cbd5e1" font-size="9">Ayan: ${chart.ayanamsha.toFixed(4)}° · ${chart.houseSystem.toUpperCase()}</text>
    </svg>`;
  }

  function renderNorthIndianSvg(chart) {
    const w = 420, h = 360;
    // House 1..12 label centers in North Indian diamond chart
    const centers = [
      [210, 88],[118, 42],[48, 92],[118, 180],[48, 268],[118, 318],
      [210, 270],[302, 318],[372, 268],[302, 180],[372, 92],[302, 42]
    ];
    let items = "";
    for (let i = 0; i < 12; i++) {
      const c = chart.cusps[i];
      const [cx, cy] = centers[i];
      const occ = chart.planets.filter((p) => p.house === i + 1);
      items += `<text x="${cx}" y="${cy - 12}" text-anchor="middle" font-size="9" font-weight="800" fill="#9a3412">${c.roman} · ${ZOD_SHORT[c.signIdx]} (${c.signIdx + 1})</text>`;
      if (occ.length) {
        const line1 = occ.slice(0, 3).map((p) => `${p.abbr}${p.isRetro && p.name !== "Rahu" && p.name !== "Ketu" ? "℞" : ""}`).join(" ");
        const line2 = occ.slice(3).map((p) => `${p.abbr}${p.isRetro && p.name !== "Rahu" && p.name !== "Ketu" ? "℞" : ""}`).join(" ");
        items += `<text x="${cx}" y="${cy + 3}" text-anchor="middle" font-size="11" font-weight="900" fill="#1e293b">${esc(line1)}</text>`;
        if (line2) items += `<text x="${cx}" y="${cy + 16}" text-anchor="middle" font-size="11" font-weight="900" fill="#1e293b">${esc(line2)}</text>`;
      }
    }
    return `<svg viewBox="0 0 ${w} ${h}" style="width:100%;max-width:420px;height:auto;border-radius:10px;border:2px solid #26160e;background:#fffdf9;">
      <rect x="6" y="6" width="${w - 12}" height="${h - 12}" fill="#fffdf9" stroke="#5c3522" stroke-width="2"/>
      <polygon points="${w/2},6 ${w-6},${h/2} ${w/2},${h-6} 6,${h/2}" fill="#fff8eb" stroke="#5c3522" stroke-width="1.6"/>
      <line x1="6" y1="6" x2="${w-6}" y2="${h-6}" stroke="#5c3522" stroke-width="1.5"/>
      <line x1="${w-6}" y1="6" x2="6" y2="${h-6}" stroke="#5c3522" stroke-width="1.5"/>
      ${items}
    </svg>`;
  }

  // ==================== UI STATE & CONTROLLER ====================
  let _hostId = null;
  let _activeSubTab = "overview";
  let _selectedQueryId = "marriage";
  let _expandedMdIdx = -1;
  let _expandedAdIdx = -1;
  let _lastChart = null;

  const nowParts = () => {
    const d = new Date();
    const pad = (n) => String(n).padStart(2, "0");
    return {
      date: `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`,
      time: `${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`
    };
  };

  let _cfg = {
    name: "Sample Native",
    mode: "natal",
    horaryNo: 108,
    question: "Will my desired goal succeed?",
    date: "1990-05-14",
    time: "08:30:00",
    city: "Chandigarh, Chandigarh, India",
    lat: 30.7333,
    lon: 76.7794,
    tz: 330,
    ayanamsha: "kp_new",
    houseSystem: "placidus",
    nodeMode: "mean",
    orb: 6,
    rpDate: nowParts().date,
    rpTime: nowParts().time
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
    if (document.getElementById("kpSoftStyles")) return;
    const st = document.createElement("style");
    st.id = "kpSoftStyles";
    st.textContent = `
      .kp-wrap{display:flex;flex-direction:column;gap:12px;}
      .kp-hdr{background:linear-gradient(135deg,#1e1b4b,#312e81 55%,#5c3522);color:#fff;padding:14px 16px;border-radius:14px;border:2px solid #ffd54f;}
      .kp-hdr h3{margin:0;color:#ffd54f;font-size:1.18rem;}
      .kp-form{display:grid;grid-template-columns:repeat(auto-fit,minmax(145px,1fr));gap:8px;background:#faf6f0;border:1.5px solid #d6c5b3;border-radius:12px;padding:12px;}
      .kp-fld{display:flex;flex-direction:column;gap:3px;}
      .kp-fld label{font-size:0.71rem;font-weight:800;color:#5c3522;text-transform:uppercase;letter-spacing:0.03em;}
      .kp-fld input,.kp-fld select{padding:7px 9px;border:1.5px solid #c4bdb6;border-radius:8px;font-size:0.84rem;background:#fff;color:#26160e;font-weight:700;}
      .kp-subtabs{display:flex;flex-wrap:wrap;gap:6px;border-bottom:2px solid #e5e1dc;padding-bottom:8px;}
      .kp-stab{min-height:38px;padding:6px 12px;border-radius:999px;border:1.5px solid #c4bdb6;background:#fff;color:#2b1810;font-size:0.8rem;font-weight:800;cursor:pointer;}
      .kp-stab.active{background:#312e81;border-color:#ffd54f;color:#ffd54f;}
      .kp-grid2{display:grid;grid-template-columns:repeat(auto-fit,minmax(300px,1fr));gap:12px;align-items:start;}
      .kp-card{background:#fff;border:1.5px solid #d6c5b3;border-radius:12px;padding:12px;}
      .kp-card h4{margin:0 0 8px 0;color:#26160e;font-size:0.95rem;border-bottom:1.5px solid #f0e8dd;padding-bottom:5px;}
      .kp-tbl-wrap{overflow-x:auto;}
      .kp-tbl{width:100%;border-collapse:collapse;font-size:0.78rem;}
      .kp-tbl th{background:#26160e;color:#ffd54f;padding:7px 6px;text-align:left;font-weight:800;white-space:nowrap;}
      .kp-tbl td{padding:6px 6px;border-bottom:1px solid #ece6de;vertical-align:top;}
      .kp-tbl tr:nth-child(even) td{background:#fcfaf7;}
      .kp-pill{display:inline-block;padding:2px 7px;border-radius:999px;font-size:0.72rem;font-weight:800;margin:1px;border:1px solid rgba(0,0,0,0.08);}
      .kp-badge-rp{background:#fef3c7;color:#92400e;border:1px solid #f59e0b;}
      .kp-badge-strong{background:#dcfce7;color:#166534;border:1px solid #16a34a;}
      .kp-verdict{border-radius:12px;padding:12px;border:2px solid;margin-top:8px;}
      .kp-dasha-row{border:1px solid #d6c5b3;border-radius:9px;margin-bottom:6px;overflow:hidden;}
      .kp-dasha-hd{display:flex;justify-content:space-between;align-items:center;padding:8px 10px;background:#f8f4ee;cursor:pointer;font-size:0.82rem;font-weight:800;}
      .kp-dasha-hd.cur{background:#dcfce7;border-left:5px solid #15803d;}
    `;
    document.head.appendChild(st);
  }

  function renderSubView(chart) {
    if (_activeSubTab === "overview") {
      const rp = chart.rulingPlanets;
      const qObj = KP_QUERIES.find((x) => x.id === _selectedQueryId) || KP_QUERIES[0];
      const ev = evaluateQuery(chart, qObj);
      return `<div class="kp-grid2">
        <div class="kp-card" style="text-align:center;">
          <h4>South Indian KP Chart (Rashi &amp; Cusps)</h4>
          ${renderSouthIndianSvg(chart)}
        </div>
        <div class="kp-card" style="text-align:center;">
          <h4>North Indian Diamond KP Chart</h4>
          ${renderNorthIndianSvg(chart)}
        </div>
      </div>
      <div class="kp-grid2">
        <div class="kp-card">
          <h4>⚡ Ruling Planets (RP) · ${esc(rp.label)}</h4>
          <table class="kp-tbl">
            <thead><tr><th>Factor</th><th>Sign Lord</th><th>Star Lord</th><th>Sub Lord</th></tr></thead>
            <tbody>
              <tr><td><strong>Day Lord (${esc(rp.dayName)})</strong></td><td colspan="3"><span class="kp-pill kp-badge-strong">${rp.dayLord}</span></td></tr>
              <tr><td><strong>Lagna (${rp.asc.signShort} ${fmtDms(rp.asc.degInSign)})</strong></td><td>${rp.asc.signLord}</td><td><b>${rp.asc.starLord}</b></td><td>${rp.asc.subLord}</td></tr>
              <tr><td><strong>Moon (${rp.moon.signShort} ${fmtDms(rp.moon.degInSign)})</strong></td><td>${rp.moon.signLord}</td><td><b>${rp.moon.starLord}</b></td><td>${rp.moon.subLord}</td></tr>
            </tbody>
          </table>
          <div style="margin-top:8px;font-size:0.8rem;">
            <strong>Strong / Repeated RPs (2+ hits):</strong> ${rp.strong.length ? rp.strong.map((x) => `<span class="kp-pill kp-badge-strong">${x} (${rp.counts[x]}×)</span>`).join("") : "None"}<br/>
            <strong>All Unique RPs:</strong> ${rp.unique.map((x) => `<span class="kp-pill kp-badge-rp">${x}</span>`).join("")}<br/>
            <strong>Nodes Representing RPs:</strong> ${rp.nodesRepresenting.length ? rp.nodesRepresenting.map((x) => `<span class="kp-pill" style="background:#ede9fe;color:#5b21b6;">${x}</span>`).join("") : "None"}
          </div>
          <div style="margin-top:8px;font-size:0.78rem;color:#5d3e2e;">
            <strong>Current Dasha Chain:</strong> ${esc(chart.dasha.current.mdLord)} MD → ${esc(chart.dasha.current.adLord)} AD → ${esc(chart.dasha.current.pdLord)} PD → ${esc(chart.dasha.current.sdLord)} SD
          </div>
        </div>
        <div class="kp-card">
          <h4>🎯 KP Event Promise Engine (Cusp Sub-Lord Verdict)</h4>
          <div style="display:flex;gap:6px;flex-wrap:wrap;align-items:center;">
            <select id="kpQuerySelect" style="flex:1;padding:7px 9px;border:1.5px solid #c4bdb6;border-radius:8px;font-weight:800;">
              ${KP_QUERIES.map((q) => `<option value="${q.id}" ${q.id === _selectedQueryId ? "selected" : ""}>${esc(q.label)} (Cusp ${q.cusp} · Fav: ${q.fav.join(",")})</option>`).join("")}
            </select>
          </div>
          <div class="kp-verdict" style="background:${ev.bg};border-color:${ev.color};">
            <div style="font-size:1.05rem;font-weight:900;color:${ev.color};">${ev.verdict}</div>
            <div style="font-size:0.8rem;margin-top:4px;"><strong>${esc(ev.q.desc)}</strong></div>
            <div style="font-size:0.8rem;margin-top:6px;">
              <strong>Primary Cusp ${ev.cusp.roman}:</strong> ${ev.cusp.sign} ${fmtDms(ev.cusp.degInSign)} ·
              <strong>CSL:</strong> <span class="kp-pill" style="background:#312e81;color:#ffd54f;">${ev.csl}</span> ·
              <strong>CSL's Star Lord:</strong> <span class="kp-pill kp-badge-rp">${ev.starLord}</span>
              ${ev.isUntenanted ? `<span class="kp-pill" style="background:#fce7f3;color:#9d174d;">Untenanted</span>` : ""}
              ${ev.rpMatch ? `<span class="kp-pill kp-badge-strong">✓ Agrees with RP</span>` : ""}
            </div>
            <div style="font-size:0.79rem;margin-top:5px;">
              <strong>Combined Houses:</strong> ${ev.combined.join(", ") || "—"}<br/>
              <strong style="color:#15803d;">Favorable Hit:</strong> ${ev.favHit.join(", ") || "None"} &nbsp;|&nbsp;
              <strong style="color:#b91c1c;">Negative Hit:</strong> ${ev.negHit.join(", ") || "None"}
            </div>
          </div>
        </div>
      </div>`;
    }

    if (_activeSubTab === "planets") {
      return `<div class="kp-card">
        <h4>🪐 5-Fold KP Planetary Positions (${chart.houseSystem.toUpperCase()} · Ayanamsha ${chart.ayanamsha.toFixed(4)}°)</h4>
        <div class="kp-tbl-wrap"><table class="kp-tbl">
          <thead><tr><th>Planet</th><th>Bhava</th><th>Sign &amp; DMS</th><th>Nakshatra (Pada)</th><th>Sign Lord</th><th>Star Lord</th><th>Sub Lord</th><th>Sub-Sub</th><th>Owns</th><th>Speed/d</th></tr></thead>
          <tbody>
            ${chart.planets.map((p) => {
              const s = chart.planetSig[p.name];
              return `<tr>
                <td><strong style="color:${p.color};">${p.name}${p.isRetro && p.name !== "Rahu" && p.name !== "Ketu" ? " ℞" : ""}</strong> ${s.isUntenanted ? `<span class="kp-pill" style="background:#fce7f3;color:#9d174d;font-size:0.65rem;">UT</span>` : ""}</td>
                <td><strong>H${p.house}</strong></td>
                <td>${p.signShort} ${fmtDms(p.degInSign)}</td>
                <td>${p.nakshatra} (P${p.pada})</td>
                <td>${p.signLord}</td>
                <td><b>${p.starLord}</b></td>
                <td><span class="kp-pill" style="background:#312e81;color:#ffd54f;">${p.subLord}</span></td>
                <td>${p.subSubLord}</td>
                <td>${p.ownedHouses.join(", ") || "—"}</td>
                <td>${p.speedPerDay.toFixed(2)}°</td>
              </tr>`;
            }).join("")}
          </tbody>
        </table></div>
        <div style="font-size:0.74rem;color:#6d4c41;margin-top:6px;"><strong>UT</strong> = Untenanted planet (no other planet occupies its Nakshatra, giving strong independent results). <strong>℞</strong> = Retrograde.</div>
      </div>`;
    }

    if (_activeSubTab === "cusps") {
      return `<div class="kp-card">
        <h4>🏛 12 Bhava Cusps (${chart.houseSystem.toUpperCase()}${chart.horaryInfo ? ` · Horary #${chart.horaryInfo.no}` : ""})</h4>
        <div class="kp-tbl-wrap"><table class="kp-tbl">
          <thead><tr><th>Cusp</th><th>Sign &amp; DMS</th><th>Nakshatra (Pada)</th><th>Sign Lord</th><th>Star Lord</th><th>Sub Lord (CSL)</th><th>Sub-Sub</th><th>Occupants</th><th>Domain</th></tr></thead>
          <tbody>
            ${chart.cusps.map((c) => `<tr>
              <td><strong>${c.roman} (H${c.house})</strong></td>
              <td>${c.signShort} ${fmtDms(c.degInSign)}</td>
              <td>${c.nakshatra} (P${c.pada})</td>
              <td>${c.signLord}</td>
              <td><b>${c.starLord}</b></td>
              <td><span class="kp-pill" style="background:#991b1b;color:#ffd54f;">${c.subLord}</span></td>
              <td>${c.subSubLord}</td>
              <td>${c.occupants.map((o) => PL_ABBR[o]).join(", ") || "Empty"}</td>
              <td style="font-size:0.72rem;color:#5d3e2e;">${esc(c.domain)}</td>
            </tr>`).join("")}
          </tbody>
        </table></div>
      </div>`;
    }

    if (_activeSubTab === "sigs") {
      return `<div class="kp-grid2">
        <div class="kp-card">
          <h4>🔗 Planet-Wise 4-Level Significators (A·B·C·D)</h4>
          <div class="kp-tbl-wrap"><table class="kp-tbl">
            <thead><tr><th>Planet</th><th>A (Star Occ)</th><th>B (Own Occ)</th><th>C (Star Own)</th><th>D (Own Hse)</th><th>All Houses</th></tr></thead>
            <tbody>
              ${chart.planets.map((p) => {
                const s = chart.planetSig[p.name];
                return `<tr>
                  <td><strong style="color:${p.color};">${p.name}</strong>${s.isUntenanted ? " *" : ""}</td>
                  <td><b>${s.lvlA.join(",") || "—"}</b></td>
                  <td><b>${s.lvlB.join(",") || "—"}</b></td>
                  <td>${s.lvlC.join(",") || "—"}</td>
                  <td>${s.lvlD.join(",") || "—"}</td>
                  <td><strong>${s.all.join(", ")}</strong></td>
                </tr>`;
              }).join("")}
            </tbody>
          </table></div>
          <div style="margin-top:8px;font-size:0.76rem;color:#5d3e2e;">
            <strong>Rahu Agents:</strong> ${chart.nodeAgents.Rahu.join(", ")} &nbsp;|&nbsp;
            <strong>Ketu Agents:</strong> ${chart.nodeAgents.Ketu.join(", ")}<br/>
            <em>* Untenanted planet — acts powerfully on its own occupied &amp; owned houses.</em>
          </div>
        </div>
        <div class="kp-card">
          <h4>🏠 House-Wise Significators (I–XII · Strongest First)</h4>
          <div class="kp-tbl-wrap"><table class="kp-tbl">
            <thead><tr><th>House</th><th>A (In Star of Occ)</th><th>B (Occupants)</th><th>C (In Star of Own)</th><th>D (Owner)</th></tr></thead>
            <tbody>
              ${chart.houseSig.map((hs) => `<tr>
                <td><strong>${hs.roman} (H${hs.house})</strong></td>
                <td><b>${hs.lvlA.map((x) => PL_ABBR[x]).join(", ") || "—"}</b></td>
                <td><b>${hs.lvlB.map((x) => PL_ABBR[x]).join(", ") || "—"}</b></td>
                <td>${hs.lvlC.map((x) => PL_ABBR[x]).join(", ") || "—"}</td>
                <td>${PL_ABBR[hs.owner]}</td>
              </tr>`).join("")}
            </tbody>
          </table></div>
        </div>
      </div>`;
    }

    if (_activeSubTab === "aspects") {
      return `<div class="kp-grid2">
        <div class="kp-card">
          <h4>✨ Planet-to-Planet Western Aspects (Orb ≤ ${esc(chart.cfg.orb)}°)</h4>
          <div class="kp-tbl-wrap"><table class="kp-tbl">
            <thead><tr><th>Planet 1</th><th>Aspect</th><th>Planet 2</th><th>Orb</th><th>Nature</th></tr></thead>
            <tbody>
              ${chart.ppAspects.length ? chart.ppAspects.map((a) => `<tr>
                <td><strong>${a.p1}</strong></td>
                <td><span style="color:${a.color};font-weight:900;">${a.symbol} ${a.aspect}</span></td>
                <td><strong>${a.p2}</strong></td>
                <td>${a.orb.toFixed(2)}°</td>
                <td>${a.nature}</td>
              </tr>`).join("") : `<tr><td colspan="5">No aspects within ${esc(chart.cfg.orb)}° orb.</td></tr>`}
            </tbody>
          </table></div>
        </div>
        <div class="kp-card">
          <h4>📐 Planet-to-Cusp Aspects (Orb ≤ ${Math.min(Number(chart.cfg.orb) || 6, 5)}°)</h4>
          <div class="kp-tbl-wrap"><table class="kp-tbl">
            <thead><tr><th>Planet</th><th>Aspect</th><th>Cusp</th><th>Orb</th><th>Nature</th></tr></thead>
            <tbody>
              ${chart.pcAspects.length ? chart.pcAspects.map((a) => `<tr>
                <td><strong>${a.planet}</strong></td>
                <td><span style="color:${a.color};font-weight:900;">${a.symbol} ${a.aspect}</span></td>
                <td><strong>${a.roman} (H${a.house})</strong></td>
                <td>${a.orb.toFixed(2)}°</td>
                <td>${a.nature}</td>
              </tr>`).join("") : `<tr><td colspan="5">No cusp aspects within orb.</td></tr>`}
            </tbody>
          </table></div>
        </div>
      </div>`;
    }

    if (_activeSubTab === "dasha") {
      const now = Date.now();
      const d = chart.dasha;
      return `<div class="kp-card">
        <h4>⏳ Interactive Vimshottari Dasha (Click Mahadasha → Antardasha → Pratyantardasha)</h4>
        <div style="background:#dcfce7;border:1.5px solid #16a34a;border-radius:10px;padding:8px 12px;font-size:0.82rem;margin-bottom:10px;">
          <strong>Running Now:</strong> ${esc(d.current.mdLord)} MD (${chart.planetSig[d.current.mdLord].all.join(",")}) →
          ${esc(d.current.adLord)} AD (${chart.planetSig[d.current.adLord].all.join(",")}) →
          ${esc(d.current.pdLord)} PD (${chart.planetSig[d.current.pdLord].all.join(",")}) →
          ${esc(d.current.sdLord)} SD (${chart.planetSig[d.current.sdLord].all.join(",")})
        </div>
        ${d.mds.map((md, mi) => {
          const isCurMd = now >= md.fullStartMs && now < md.endMs;
          const isOpen = _expandedMdIdx === mi || (_expandedMdIdx === -1 && isCurMd);
          const mdHouses = chart.planetSig[md.mdLord].all.join(", ");
          const adHtml = isOpen ? `<div style="padding:8px;background:#fff;">${md.ads.map((ad, ai) => {
            const isCurAd = now >= ad.startMs && now < ad.endMs;
            const adOpen = _expandedAdIdx === ai && isOpen && _expandedMdIdx === mi;
            const pdStartIdx = DASHA_ORDER.indexOf(ad.adLord);
            let pCur = ad.startMs;
            const pds = [];
            for (let k = 0; k < 9; k++) {
              const pl = DASHA_ORDER[(pdStartIdx + k) % 9];
              const pDur = ad.durMs * (DASHA_YEARS[pl] / 120.0);
              pds.push({ lord: pl, s: pCur, e: pCur + pDur });
              pCur += pDur;
            }
            return `<div style="border:1px solid #e5e1dc;border-radius:7px;margin-bottom:5px;overflow:hidden;">
              <div style="display:flex;justify-content:space-between;padding:6px 9px;background:${isCurAd ? "#fef9c3" : "#faf6f0"};cursor:pointer;font-size:0.78rem;font-weight:800;" onclick="window.AstrolabeKpSoft._toggleAd(${mi},${ai})">
                <span>${md.mdLord} – ${ad.adLord} <span style="color:#6d4c41;font-weight:600;">[Houses: ${chart.planetSig[ad.adLord].all.join(",")}]</span> ${isCurAd ? "★ NOW" : ""}</span>
                <span>${fmtShortDate(ad.startMs)} → ${fmtShortDate(ad.endMs)}</span>
              </div>
              ${adOpen ? `<div style="padding:6px;display:grid;grid-template-columns:repeat(auto-fit,minmax(195px,1fr));gap:4px;">
                ${pds.map((pd) => `<div style="padding:4px 7px;border-radius:5px;background:${now >= pd.s && now < pd.e ? "#dbeafe" : "#f8fafc"};font-size:0.72rem;border:1px solid #e2e8f0;">
                  <strong>${pd.lord}</strong> [H: ${chart.planetSig[pd.lord].all.join(",")}]<br/>${fmtShortDate(pd.s)} – ${fmtShortDate(pd.e)}
                </div>`).join("")}
              </div>` : ""}
            </div>`;
          }).join("")}</div>` : "";
          return `<div class="kp-dasha-row">
            <div class="kp-dasha-hd ${isCurMd ? "cur" : ""}" onclick="window.AstrolabeKpSoft._toggleMd(${mi})">
              <span>${isOpen ? "▼" : "▶"} ${md.mdLord} Mahadasha (${md.fullYears} yrs) · KP Houses: <strong>${mdHouses}</strong> ${isCurMd ? "★ ACTIVE" : ""}</span>
              <span>${fmtShortDate(md.startMs)} → ${fmtShortDate(md.endMs)}</span>
            </div>
            ${adHtml}
          </div>`;
        }).join("")}
      </div>`;
    }

    if (_activeSubTab === "horary249") {
      const tbl = getKp249Table();
      return `<div class="kp-card">
        <h4>🔢 Complete Classical KP 249 Sub-Lord Table (Click any # to run Horary immediately)</h4>
        <div class="kp-tbl-wrap" style="max-height:460px;overflow-y:auto;"><table class="kp-tbl">
          <thead><tr><th>#</th><th>Start</th><th>End</th><th>Sign</th><th>Sign Lord</th><th>Nakshatra</th><th>Star Lord</th><th>Sub Lord</th><th>Run</th></tr></thead>
          <tbody>
            ${tbl.map((r) => `<tr>
              <td><strong>${r.no}</strong></td>
              <td>${ZOD_SHORT[r.signIdx]} ${fmtDms(r.start % 30)}</td>
              <td>${ZOD_SHORT[r.signIdx]} ${fmtDms(r.end % 30 || 30)}</td>
              <td>${ZODIAC[r.signIdx]}</td>
              <td>${r.signLord}</td>
              <td>${NAKSHATRAS[r.nakIdx]}</td>
              <td>${r.starLord}</td>
              <td><strong>${r.subLord}</strong></td>
              <td><button type="button" class="btn btn-xs btn-gold" onclick="window.AstrolabeKpSoft._runHoraryNo(${r.no})">Cast</button></td>
            </tr>`).join("")}
          </tbody>
        </table></div>
      </div>`;
    }
    return "";
  }

  function render() {
    const host = document.getElementById(_hostId);
    if (!host) return;
    injectStyles();
    const chart = computeKpChart(_cfg);
    _lastChart = chart;
    const entries = getMasterEntries();
    const presets = getPresets();
    const cityOpts = (global.AstrolabeCities?.LIST || []).slice(0, 120).map((c) =>
      `<option value="${esc(c.label)}"></option>`).join("");

    host.innerHTML = `<div class="kp-wrap">
      <div class="kp-hdr">
        <div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:8px;">
          <div>
            <h3>🔭 KP Astrology Software (Krishnamurti Paddhati)</h3>
            <div style="font-size:0.78rem;color:#e0e7ff;">Placidus &amp; Porphyry Cusps · 249 Horary · 5-Fold Lordship · 4-Level Significators · Ruling Planets · Event Verdict · 4-Level Dasha</div>
          </div>
          <div style="display:flex;gap:6px;flex-wrap:wrap;">
            <button type="button" class="btn btn-xs btn-gold" onclick="window.AstrolabeKpSoft.savePreset()">💾 Save Chart</button>
            <button type="button" class="btn btn-xs btn-green" onclick="window.AstrolabeKpSoft.printReport()">🖨 Print A4 PDF</button>
          </div>
        </div>
      </div>

      <div style="display:flex;gap:8px;flex-wrap:wrap;align-items:center;background:#fffbf5;border:1px solid #d6c5b3;border-radius:10px;padding:8px 10px;">
        <button type="button" class="btn btn-xs ${_cfg.mode === "natal" ? "btn-brown" : "btn-outline"}" onclick="window.AstrolabeKpSoft._setMode('natal')">🌟 Natal KP Chart</button>
        <button type="button" class="btn btn-xs ${_cfg.mode === "horary" ? "btn-red" : "btn-outline"}" onclick="window.AstrolabeKpSoft._setMode('horary')">❓ Horary (Prashna 1–249)</button>
        ${entries.length ? `<select id="kpImportMaster" style="padding:5px 8px;border:1.5px solid #c4bdb6;border-radius:7px;font-size:0.76rem;max-width:240px;">
          <option value="">📥 Load Client from Master DB...</option>
          ${entries.slice(0, 60).map((e, i) => `<option value="${i}">${esc(e.personName || "Client")} (${esc(e.birthDate || "—")})</option>`).join("")}
        </select>` : ""}
        ${presets.length ? `<select id="kpLoadPreset" style="padding:5px 8px;border:1.5px solid #c4bdb6;border-radius:7px;font-size:0.76rem;max-width:210px;">
          <option value="">📂 Load Saved Chart (${presets.length})</option>
          ${presets.map((p, i) => `<option value="${i}">${esc(p.name)} (${p.mode === "horary" ? "#" + p.horaryNo : p.date})</option>`).join("")}
        </select>` : ""}
      </div>

      <div class="kp-form">
        <div class="kp-fld"><label>Native / Client Name</label><input id="kpName" value="${esc(_cfg.name)}" /></div>
        ${_cfg.mode === "horary" ? `
          <div class="kp-fld"><label>Horary Number (1–249)</label><input id="kpHoraryNo" type="number" min="1" max="249" value="${esc(_cfg.horaryNo)}" /></div>
          <div class="kp-fld" style="grid-column:span 2;"><label>Horary Question</label><input id="kpQuestion" value="${esc(_cfg.question)}" /></div>
        ` : ""}
        <div class="kp-fld"><label>${_cfg.mode === "horary" ? "Judgment Date" : "Birth Date"}</label><input id="kpDate" type="date" value="${esc(_cfg.date)}" /></div>
        <div class="kp-fld"><label>Time (HH:MM:SS)</label><input id="kpTime" type="time" step="1" value="${esc(_cfg.time)}" /></div>
        <div class="kp-fld"><label>City / Place</label><input id="kpCity" list="kpCityList" value="${esc(_cfg.city)}" placeholder="Type city..." /><datalist id="kpCityList">${cityOpts}</datalist></div>
        <div class="kp-fld"><label>Latitude</label><input id="kpLat" type="number" step="0.0001" value="${esc(_cfg.lat)}" /></div>
        <div class="kp-fld"><label>Longitude</label><input id="kpLon" type="number" step="0.0001" value="${esc(_cfg.lon)}" /></div>
        <div class="kp-fld"><label>TZ (Min, IST=330)</label><input id="kpTz" type="number" value="${esc(_cfg.tz)}" /></div>
        <div class="kp-fld"><label>Ayanamsha</label><select id="kpAyan">
          <option value="kp_new" ${_cfg.ayanamsha === "kp_new" ? "selected" : ""}>KP New (Krishnamurti)</option>
          <option value="kp_old" ${_cfg.ayanamsha === "kp_old" ? "selected" : ""}>KP Old</option>
          <option value="lahiri" ${_cfg.ayanamsha === "lahiri" ? "selected" : ""}>Lahiri (Chitrapaksha)</option>
          <option value="raman" ${_cfg.ayanamsha === "raman" ? "selected" : ""}>B.V. Raman</option>
        </select></div>
        <div class="kp-fld"><label>House System</label><select id="kpHouse">
          <option value="placidus" ${_cfg.houseSystem === "placidus" ? "selected" : ""}>Placidus (KP Std)</option>
          <option value="porphyry" ${_cfg.houseSystem === "porphyry" ? "selected" : ""}>Porphyry</option>
        </select></div>
        <div class="kp-fld"><label>Rahu / Ketu</label><select id="kpNode">
          <option value="mean" ${_cfg.nodeMode === "mean" ? "selected" : ""}>Mean Node (KP Std)</option>
          <option value="true" ${_cfg.nodeMode === "true" ? "selected" : ""}>True Node</option>
        </select></div>
        <div class="kp-fld"><label>RP Date (Live)</label><input id="kpRpDate" type="date" value="${esc(_cfg.rpDate)}" /></div>
        <div class="kp-fld"><label>RP Time (Live)</label><input id="kpRpTime" type="time" step="1" value="${esc(_cfg.rpTime)}" /></div>
        <div class="kp-fld" style="justify-content:flex-end;">
          <button type="button" class="btn btn-sm btn-gold" onclick="window.AstrolabeKpSoft.calculate()">⚡ Calculate KP Chart</button>
        </div>
        <div class="kp-fld" style="justify-content:flex-end;">
          <button type="button" class="btn btn-sm btn-outline" onclick="window.AstrolabeKpSoft.setRpNow()">🕒 Set RP to Now</button>
        </div>
      </div>

      <div class="kp-subtabs">
        ${[
          ["overview","📊 Charts & Ruling Planets"],
          ["planets","🪐 Planets (5-Fold)"],
          ["cusps","🏛 12 Bhava Cusps"],
          ["sigs","🔗 Significators (ABCD)"],
          ["aspects","✨ Aspects"],
          ["dasha","⏳ 4-Level Dasha"],
          ["horary249","🔢 249 Sub-Lord Table"]
        ].map(([id, lbl]) => `<button type="button" class="kp-stab ${_activeSubTab === id ? "active" : ""}" onclick="window.AstrolabeKpSoft._setSubTab('${id}')">${lbl}</button>`).join("")}
      </div>

      <div>${renderSubView(chart)}</div>
    </div>`;

    const qSel = document.getElementById("kpQuerySelect");
    if (qSel) qSel.onchange = (e) => { _selectedQueryId = e.target.value; render(); };
    const imp = document.getElementById("kpImportMaster");
    if (imp) imp.onchange = (e) => {
      const idx = Number(e.target.value);
      if (isNaN(idx) || e.target.value === "") return;
      const en = entries[idx];
      if (!en) return;
      _cfg.name = en.personName || "Client";
      _cfg.date = en.birthDate || _cfg.date;
      const tRaw = String(en.birthTime || "08:30 AM");
      const tp = global.AstrolabeEphemeris.parseTime24(tRaw);
      _cfg.time = `${String(tp.hour).padStart(2,"0")}:${String(tp.minute).padStart(2,"0")}:${String(tp.second || 0).padStart(2,"0")}`;
      _cfg.city = en.birthPlace || _cfg.city;
      const cr = global.AstrolabeEphemeris.resolveCoords({ place: _cfg.city, latitude: en.latitude, longitude: en.longitude, tzOffsetMin: en.tzOffsetMin });
      _cfg.lat = cr.lat; _cfg.lon = cr.lon; _cfg.tz = cr.tz;
      _cfg.mode = "natal";
      render();
    };
    const lp = document.getElementById("kpLoadPreset");
    if (lp) lp.onchange = (e) => {
      const idx = Number(e.target.value);
      if (isNaN(idx) || e.target.value === "") return;
      if (presets[idx]) { _cfg = Object.assign({}, _cfg, presets[idx]); render(); }
    };
    const cityIn = document.getElementById("kpCity");
    if (cityIn) cityIn.onchange = () => {
      const hit = global.AstrolabeCities?.findByLabel?.(cityIn.value);
      if (hit) {
        document.getElementById("kpLat").value = hit.lat;
        document.getElementById("kpLon").value = hit.lon;
        document.getElementById("kpTz").value = hit.tz;
      }
    };
  }

  function readInputs() {
    const val = (id, fb) => { const el = document.getElementById(id); return el ? el.value : fb; };
    _cfg.name = val("kpName", _cfg.name);
    if (_cfg.mode === "horary") {
      _cfg.horaryNo = Math.max(1, Math.min(249, Number(val("kpHoraryNo", _cfg.horaryNo)) || 1));
      _cfg.question = val("kpQuestion", _cfg.question);
    }
    _cfg.date = val("kpDate", _cfg.date);
    _cfg.time = val("kpTime", _cfg.time);
    _cfg.city = val("kpCity", _cfg.city);
    _cfg.lat = Number(val("kpLat", _cfg.lat));
    _cfg.lon = Number(val("kpLon", _cfg.lon));
    _cfg.tz = Number(val("kpTz", _cfg.tz));
    _cfg.ayanamsha = val("kpAyan", _cfg.ayanamsha);
    _cfg.houseSystem = val("kpHouse", _cfg.houseSystem);
    _cfg.nodeMode = val("kpNode", _cfg.nodeMode);
    _cfg.rpDate = val("kpRpDate", _cfg.rpDate);
    _cfg.rpTime = val("kpRpTime", _cfg.rpTime);
  }

  function printReport() {
    const c = _lastChart || computeKpChart(_cfg);
    const w = window.open("", "_blank", "width=980,height=780");
    if (!w) { alert("Please allow popups to print the KP Report."); return; }
    w.document.write(`<!DOCTYPE html><html><head><meta charset="utf-8"><title>KP Report - ${esc(c.cfg.name)}</title>
      <style>body{font-family:Segoe UI,Arial,sans-serif;padding:18px;color:#1e293b;font-size:12px;}
      h1{margin:0;color:#26160e;font-size:20px;} h2{margin:14px 0 6px;font-size:14px;border-bottom:2px solid #d97706;padding-bottom:3px;}
      table{width:100%;border-collapse:collapse;margin-bottom:10px;font-size:11px;}
      th{background:#26160e;color:#ffd54f;padding:5px;text-align:left;} td{padding:4px 5px;border:1px solid #cbd5e1;}
      .row{display:flex;gap:14px;align-items:flex-start;margin:10px 0;} @media print{button{display:none;}}</style></head><body>
      <button onclick="window.print()" style="float:right;padding:8px 14px;font-weight:bold;">🖨 Print / Save PDF</button>
      <h1>Astrolab△E — KP Astrology Report (${c.cfg.mode === "horary" ? "Horary #" + c.horaryInfo.no : "Natal"})</h1>
      <div><strong>Name:</strong> ${esc(c.cfg.name)} | <strong>Date:</strong> ${esc(c.cfg.date)} ${esc(c.cfg.time)} | <strong>Place:</strong> ${esc(c.cfg.city)} (${c.coords.lat.toFixed(4)}°, ${c.coords.lon.toFixed(4)}°)</div>
      <div><strong>Ayanamsha:</strong> ${c.cfg.ayanamsha.toUpperCase()} (${c.ayanamsha.toFixed(4)}°) | <strong>Houses:</strong> ${c.houseSystem.toUpperCase()} | <strong>Running Dasha:</strong> ${esc(c.dasha.current.mdLord)}-${esc(c.dasha.current.adLord)}-${esc(c.dasha.current.pdLord)}-${esc(c.dasha.current.sdLord)}</div>
      <div class="row">${renderSouthIndianSvg(c)}${renderNorthIndianSvg(c)}</div>
      <h2>Ruling Planets (${esc(c.rulingPlanets.label)})</h2>
      <div><strong>Day Lord:</strong> ${c.rulingPlanets.dayLord} | <strong>Strong:</strong> ${c.rulingPlanets.strong.join(", ") || "—"} | <strong>All:</strong> ${c.rulingPlanets.unique.join(", ")} | <strong>Nodes:</strong> ${c.rulingPlanets.nodesRepresenting.join(", ") || "—"}</div>
      <h2>Planets (5-Fold KP Table)</h2>
      <table><tr><th>Planet</th><th>Bhava</th><th>Sign &amp; DMS</th><th>Nakshatra</th><th>Sign</th><th>Star</th><th>Sub</th><th>Sub-Sub</th><th>Owns</th></tr>
      ${c.planets.map((p) => `<tr><td>${p.name}${p.isRetro && p.name !== "Rahu" && p.name !== "Ketu" ? " ℞" : ""}</td><td>H${p.house}</td><td>${p.signShort} ${fmtDms(p.degInSign)}</td><td>${p.nakshatra} P${p.pada}</td><td>${p.signLord}</td><td>${p.starLord}</td><td><b>${p.subLord}</b></td><td>${p.subSubLord}</td><td>${p.ownedHouses.join(",")}</td></tr>`).join("")}</table>
      <h2>12 Bhava Cusps</h2>
      <table><tr><th>Cusp</th><th>Sign &amp; DMS</th><th>Nakshatra</th><th>Sign</th><th>Star</th><th>Sub (CSL)</th><th>Sub-Sub</th><th>Occupants</th></tr>
      ${c.cusps.map((k) => `<tr><td>${k.roman}</td><td>${k.signShort} ${fmtDms(k.degInSign)}</td><td>${k.nakshatra} P${k.pada}</td><td>${k.signLord}</td><td>${k.starLord}</td><td><b>${k.subLord}</b></td><td>${k.subSubLord}</td><td>${k.occupants.join(",") || "—"}</td></tr>`).join("")}</table>
      <h2>House-Wise 4-Level Significators (A·B·C·D)</h2>
      <table><tr><th>House</th><th>A (Star of Occ)</th><th>B (Occupants)</th><th>C (Star of Owner)</th><th>D (Owner)</th></tr>
      ${c.houseSig.map((h) => `<tr><td>${h.roman}</td><td>${h.lvlA.join(", ") || "—"}</td><td>${h.lvlB.join(", ") || "—"}</td><td>${h.lvlC.join(", ") || "—"}</td><td>${h.owner}</td></tr>`).join("")}</table>
      </body></html>`);
    w.document.close();
  }

  global.AstrolabeKpSoft = {
    mount(hostId) { _hostId = hostId; render(); },
    calculate() { readInputs(); render(); },
    setRpNow() { const np = nowParts(); _cfg.rpDate = np.date; _cfg.rpTime = np.time; readInputs(); _cfg.rpDate = np.date; _cfg.rpTime = np.time; render(); },
    savePreset() {
      readInputs();
      const list = getPresets();
      list.unshift(Object.assign({}, _cfg, { savedAt: Date.now() }));
      savePresets(list);
      render();
      if (typeof global.toast === "function") global.toast("✓ Saved KP Chart preset!");
    },
    printReport,
    _setMode(m) { readInputs(); _cfg.mode = m; render(); },
    _setSubTab(t) { readInputs(); _activeSubTab = t; render(); },
    _runHoraryNo(n) { _cfg.mode = "horary"; _cfg.horaryNo = n; _activeSubTab = "overview"; render(); },
    _toggleMd(i) { _expandedMdIdx = (_expandedMdIdx === i ? -2 : i); _expandedAdIdx = -1; render(); },
    _toggleAd(mi, ai) { _expandedMdIdx = mi; _expandedAdIdx = (_expandedAdIdx === ai ? -1 : ai); render(); },
    getKp249Table,
    computeKpChart
  };
})(typeof window !== "undefined" ? window : globalThis);
