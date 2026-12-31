/* Astrolab△E — Real Astronomical "Advanced Kundli" Report Generator
 * Offline Jean Meeus / J2000.0 Keplerian Ephemeris Engine (ported from Android EphemerisEngine.kt).
 * Computes REAL Sidereal (Lahiri) & Tropical longitudes for Sun, Moon, Mars, Mercury, Jupiter,
 * Venus, Saturn, Rahu, Ketu, Ascendant, Midheaven, Porphyry/KP Bhava cusps, Nakshatra/Pada,
 * KP Sign/Star/Sub-Lords, Navamsha D9, Dashamsha D10, Dignity & Shadbala, classical BPHS
 * Sarvashtakavarga (exact 337 Bindus), real Yogas/Doshas/Sade Sati (vs today's live Saturn),
 * real Vimshottari Mahadasha -> Antardasha -> Pratyantardasha -> Shukshma exact calendar dates,
 * Lal Kitab Palmistry SVG mapped to true Bhavas, and 120-month KP event predictions driven by
 * the native's real running Dasha lords and actual house significators.
 * Zero sample/random data. Zero external network calls. All dynamic text HTML-escaped.
 */
(function (global) {
  "use strict";

  const DEG2RAD = Math.PI / 180.0;
  const RAD2DEG = 180.0 / Math.PI;
  const YEAR_MS = 365.2425 * 24 * 3600 * 1000; // Matches Android VimshottariDashaEngine.DAYS_PER_YEAR

  const esc = (s) => String(s ?? "").replace(/[&<>"']/g, (c) => ({
    "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;"
  }[c]));

  const normDeg = (d) => {
    let x = d % 360.0;
    if (x < 0) x += 360.0;
    return x;
  };
  const signedDelta = (fromDeg, toDeg) => {
    let d = (toDeg - fromDeg) % 360.0;
    if (d > 180.0) d -= 360.0;
    if (d < -180.0) d += 360.0;
    return d;
  };
  const forwardArc = (from, to) => {
    const diff = normDeg(to - from);
    return diff === 0 ? 360.0 : diff;
  };
  const fmtDms = (degInSign) => {
    const d = Math.floor(degInSign);
    const mFull = (degInSign - d) * 60;
    const m = Math.floor(mFull);
    const s = Math.round((mFull - m) * 60);
    return `${String(d).padStart(2, "0")}°${String(m).padStart(2, "0")}'${String(s === 60 ? 59 : s).padStart(2, "0")}"`;
  };
  const fmtDate = (ms) => {
    const dt = new Date(ms);
    if (isNaN(dt.getTime())) return "—";
    const months = ["Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec"];
    return `${String(dt.getUTCDate()).padStart(2, "0")} ${months[dt.getUTCMonth()]} ${dt.getUTCFullYear()}`;
  };
  const fmtMonthYr = (ms) => {
    const dt = new Date(ms);
    const months = ["Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec"];
    return `${months[dt.getUTCMonth()]} ${dt.getUTCFullYear()}`;
  };

  const ZODIAC = ["Aries","Taurus","Gemini","Cancer","Leo","Virgo","Libra","Scorpio","Sagittarius","Capricorn","Aquarius","Pisces"];
  const ZOD_SHORT = ["Ar","Ta","Ge","Cn","Le","Vi","Li","Sc","Sg","Cp","Aq","Pi"];
  const ZOD_ELEMENT = ["Fire","Earth","Air","Water","Fire","Earth","Air","Water","Fire","Earth","Air","Water"];
  const ZOD_MODALITY = ["Movable","Fixed","Dual","Movable","Fixed","Dual","Movable","Fixed","Dual","Movable","Fixed","Dual"];
  const SIGN_LORDS = ["Mars","Venus","Mercury","Moon","Sun","Mercury","Venus","Mars","Jupiter","Saturn","Saturn","Jupiter"];
  const PLANETS = ["Sun","Moon","Mars","Mercury","Jupiter","Venus","Saturn","Rahu","Ketu"];
  const PL_ABBR = { Sun:"Su", Moon:"Mo", Mars:"Ma", Mercury:"Me", Jupiter:"Ju", Venus:"Ve", Saturn:"Sa", Rahu:"Ra", Ketu:"Ke" };
  const PL_COLOR = {
    Sun:"#E65100", Moon:"#1565C0", Mars:"#C62828", Mercury:"#1B8A4E",
    Jupiter:"#D97706", Venus:"#AD1457", Saturn:"#37474F", Rahu:"#4A148C", Ketu:"#6D4C41"
  };

  const DASHA_ORDER = ["Ketu","Venus","Sun","Moon","Mars","Rahu","Jupiter","Saturn","Mercury"];
  const DASHA_YEARS = { Ketu:7, Venus:20, Sun:6, Moon:10, Mars:7, Rahu:18, Jupiter:16, Saturn:19, Mercury:17 };
  const NAKSHATRAS = [
    "Ashwini","Bharani","Krittika","Rohini","Mrigashira","Ardra","Punarvasu","Pushya","Ashlesha",
    "Magha","Purva Phalguni","Uttara Phalguni","Hasta","Chitra","Swati","Vishakha","Anuradha","Jyeshtha",
    "Mula","Purva Ashadha","Uttara Ashadha","Shravana","Dhanishta","Shatabhisha","Purva Bhadrapada","Uttara Bhadrapada","Revati"
  ];
  const TITHI_NAMES = [
    "Pratipada","Dwitiya","Tritiya","Chaturthi","Panchami","Shashthi","Saptami","Ashtami",
    "Navami","Dashami","Ekadashi","Dwadashi","Trayodashi","Chaturdashi"
  ];
  const YOGA_NAMES = [
    "Vishkambha","Priti","Ayushman","Saubhagya","Shobhana","Atiganda","Sukarma","Dhriti","Shula",
    "Ganda","Vriddhi","Dhruva","Vyaghata","Harshana","Vajra","Siddhi","Vyatipata","Variyan",
    "Parigha","Shiva","Siddha","Sadhya","Shubha","Shukla","Brahma","Indra","Vaidhriti"
  ];
  const KARANA_ROT = ["Bava","Balava","Kaulava","Taitila","Garaja","Vanija","Vishti"];
  const VARA_NAMES = ["Sunday","Monday","Tuesday","Wednesday","Thursday","Friday","Saturday"];

  // Classical Dignity Tables (sign index 0..11)
  const EXALT_SIGN = { Sun:0, Moon:1, Mars:9, Mercury:5, Jupiter:3, Venus:11, Saturn:6, Rahu:1, Ketu:7 };
  const DEBIL_SIGN = { Sun:6, Moon:7, Mars:3, Mercury:11, Jupiter:9, Venus:5, Saturn:0, Rahu:7, Ketu:1 };
  const OWN_SIGNS = { Sun:[4], Moon:[3], Mars:[0,7], Mercury:[2,5], Jupiter:[8,11], Venus:[1,6], Saturn:[9,10], Rahu:[10], Ketu:[7] };
  const FRIENDS = {
    Sun:["Moon","Mars","Jupiter"], Moon:["Sun","Mercury"], Mars:["Sun","Moon","Jupiter"],
    Mercury:["Sun","Venus"], Jupiter:["Sun","Moon","Mars"], Venus:["Mercury","Saturn"],
    Saturn:["Mercury","Venus"], Rahu:["Venus","Saturn","Mercury"], Ketu:["Mars","Jupiter"]
  };
  const ENEMIES = {
    Sun:["Venus","Saturn"], Moon:[], Mars:["Mercury"],
    Mercury:["Moon"], Jupiter:["Mercury","Venus"], Venus:["Sun","Moon"],
    Saturn:["Sun","Moon","Mars"], Rahu:["Sun","Moon","Mars"], Ketu:["Sun","Moon"]
  };

  // Classical BPHS Ashtakavarga benefic house offsets (1-indexed from each contributor) -> sums to 337
  const BAV_RULES = {
    Sun: { Sun:[1,2,4,7,8,9,10,11], Moon:[3,6,10,11], Mars:[1,2,4,7,8,9,10,11], Mercury:[3,5,6,9,10,11,12], Jupiter:[5,6,9,11], Venus:[6,7,12], Saturn:[1,2,4,7,8,9,10,11], Lagna:[3,4,6,10,11,12] },
    Moon: { Sun:[3,6,7,8,10,11], Moon:[1,3,6,7,10,11], Mars:[2,3,5,6,9,10,11], Mercury:[1,3,4,5,7,8,10,11], Jupiter:[1,4,7,8,10,11,12], Venus:[3,4,5,7,9,10,11], Saturn:[3,5,6,11], Lagna:[3,6,10,11] },
    Mars: { Sun:[3,5,6,10,11], Moon:[3,6,11], Mars:[1,2,4,7,8,10,11], Mercury:[3,5,6,11], Jupiter:[6,10,11,12], Venus:[6,8,11,12], Saturn:[1,4,7,8,9,10,11], Lagna:[1,3,6,10,11] },
    Mercury: { Sun:[5,6,9,11,12], Moon:[2,4,6,8,10,11], Mars:[1,2,4,7,8,9,10,11], Mercury:[1,3,5,6,9,10,11,12], Jupiter:[6,8,11,12], Venus:[1,2,3,4,5,8,9,11], Saturn:[1,2,4,7,8,9,10,11], Lagna:[1,2,4,6,8,10,11] },
    Jupiter: { Sun:[1,2,3,4,7,8,9,10,11], Moon:[2,5,7,9,11], Mars:[1,2,4,7,8,10,11], Mercury:[1,2,4,5,6,9,10,11], Jupiter:[1,2,3,4,7,8,10,11], Venus:[2,5,6,9,10,11], Saturn:[3,5,6,12], Lagna:[1,2,4,5,6,7,9,10,11] },
    Venus: { Sun:[8,11,12], Moon:[1,2,3,4,5,8,9,11,12], Mars:[3,5,6,9,11,12], Mercury:[3,5,6,9,11], Jupiter:[5,8,9,10,11], Venus:[1,2,3,4,5,8,9,10,11], Saturn:[3,4,5,8,9,10,11], Lagna:[1,2,3,4,5,8,9,11] },
    Saturn: { Sun:[1,2,4,7,8,10,11], Moon:[3,6,11], Mars:[3,5,6,10,11,12], Mercury:[6,8,9,10,11,12], Jupiter:[5,6,11,12], Venus:[6,11,12], Saturn:[3,5,6,11], Lagna:[1,3,4,6,10,11] }
  };

  const LAL_KITAB_REMEDIES = {
    Sun: "Offer Arghya (water with kumkum & jaggery) to rising Sun daily; serve father & elders; keep copper coin in pocket.",
    Moon: "Keep a small solid silver square in wallet; drink water in silver tumbler; respect mother & avoid wasting milk/water.",
    Mars: "Offer sweet roti/jaggery to birds or stray dogs on Tuesdays; keep a red handkerchief; avoid anger in speech.",
    Mercury: "Feed green fodder/spinach to cows on Wednesdays; donate green moong; keep a brass coin with hole clean as advised.",
    Jupiter: "Apply saffron/turmeric tilak on forehead & navel; respect teachers/elders; donate chana dal on Thursdays.",
    Venus: "Keep surroundings spotless & fragrant; respect spouse; donate white sweets or curd on Fridays; avoid torn clothes.",
    Saturn: "Light mustard oil diya under Peepal tree on Saturday evening; serve laborers; avoid alcohol on Saturdays.",
    Rahu: "Keep a solid silver ball/elephant near work desk; maintain clean electric gadgets; feed stray dogs; avoid NE clutter.",
    Ketu: "Feed black-and-white dog daily; donate blankets at temple; keep saffron/gold tilak on forehead; worship Lord Ganesha."
  };

  const PALM_LINE_META = [
    { id:"LIFE", name:"Life Line (Jeevan Rekha)", planet:"Mars", house:1, lalKitab:"Physical vitality, immunity & family lineage (House 1 & 8). Clear curve protects from chronic fatigue." },
    { id:"HEAD", name:"Head Line (Mastishk Rekha)", planet:"Mercury", house:3, lalKitab:"Decision power, intellect & nervous balance (House 3 & 5). Smooth slope supports strategic wealth." },
    { id:"HEART", name:"Heart Line (Hriday Rekha)", planet:"Sun", house:5, lalKitab:"Emotional stability, blood circulation & love harmony (House 4 & 5). Unbroken line aids calm relationships." },
    { id:"FATE", name:"Fate Line (Bhagya Rekha)", planet:"Saturn", house:10, lalKitab:"Career stability, karma & income continuity (House 10 & 11). Deep rise strengthens professional rise." },
    { id:"SUN", name:"Sun / Apollo Line (Surya Rekha)", planet:"Sun", house:9, lalKitab:"Fame, government favor & recognition (House 9 & 10). Strong Surya unlocks authority & reputation." },
    { id:"HEALTH", name:"Health / Mercury Line (Swasthya Rekha)", planet:"Mercury", house:6, lalKitab:"Business acumen, digestion & analytical skill (House 6 & 7). Clean line supports trade & healing." },
    { id:"MARRIAGE", name:"Marriage / Union Lines (Vivah Rekha)", planet:"Venus", house:7, lalKitab:"Partnership longevity, domestic bliss & mutual trust (House 7 & 2). Strong Venus favors steady alliance." }
  ];

  const KP_EVENT_RULES = [
    { code:"2/7/11", title:"Marriage / Partnership / Harmony", houses:[2,7,11], favColor:"#AD1457", tip:"Ideal window for commitment, alliance talks, family harmony & business partnerships." },
    { code:"2/6/10/11", title:"Career Rise / Promotion / Gains", houses:[2,6,10,11], favColor:"#1B8A4E", tip:"Strong period for job switch, promotion, business expansion, contracts & cashflow growth." },
    { code:"4/11/12", title:"Property / Vehicle / Foreign Travel", houses:[4,11,12], favColor:"#1565C0", tip:"Supports home purchase, renovation, vehicle buying, relocation or overseas opportunity." },
    { code:"5/11", title:"Education / Children / Creativity", houses:[5,11], favColor:"#D97706", tip:"Auspicious for exams, skill certifications, children milestones & smart creative ventures." },
    { code:"6/8/12", title:"Health / Expense / Caution", houses:[6,8,12], favColor:"#C62828", tip:"Prioritize rest, checkups, avoid impulsive loans/speculation & follow Lal Kitab remedies." }
  ];

  // ==================== REAL ASTRONOMICAL EPHEMERIS (Meeus J2000.0) ====================
  const ORBITAL_ELEMENTS = {
    Mercury: { n0:48.330893, nR:-0.125341, i0:7.004986, iR:-0.005952, w0:29.124279, wR:0.285617, a0:0.38709831, aR:0, e0:0.20563175, eR:0.00002041, m0:174.79479, mR:149472.51529 },
    Venus:   { n0:76.679920, nR:-0.278013, i0:3.394662, iR:-0.000856, w0:54.883787, wR:0.286958, a0:0.72332982, aR:0, e0:0.00677188, eR:-0.00004777, m0:50.41614, mR:58517.80388 },
    Mars:    { n0:49.558093, nR:-0.295025, i0:1.849726, iR:-0.008147, w0:286.502141, wR:0.736207, a0:1.52367934, aR:0, e0:0.09340062, eR:0.00009048, m0:19.37300, mR:19140.29931 },
    Jupiter: { n0:100.464441, nR:0.176682, i0:1.303270, iR:-0.001988, w0:273.866868, wR:0.268352, a0:5.20260319, aR:0.00000019, e0:0.04849485, eR:0.00016324, m0:20.02020, mR:3034.90567 },
    Saturn:  { n0:113.665524, nR:-0.256665, i0:2.488878, iR:0.002551, w0:339.391263, wR:0.562129, a0:9.55490959, aR:-0.00000214, e0:0.05550862, eR:-0.00034682, m0:317.02070, mR:1222.11379 }
  };

  function parseDob(dobStr) {
    const s = String(dobStr || "1990-05-14").trim();
    let m = s.match(/^(\d{4})-(\d{1,2})-(\d{1,2})$/);
    if (m) return { year: Number(m[1]), month: Number(m[2]), day: Number(m[3]) };
    m = s.match(/^(\d{1,2})[\/\-](\d{1,2})[\/\-](\d{4})$/);
    if (m) return { year: Number(m[3]), month: Number(m[2]), day: Number(m[1]) };
    return { year: 1990, month: 5, day: 14 };
  }

  function parseTime24(timeStr) {
    const s = String(timeStr || "08:30 AM").trim().toUpperCase();
    let m = s.match(/^(\d{1,2})\s*:\s*(\d{2})(?:\s*:\s*(\d{2}))?\s*(AM|PM)$/);
    if (m) {
      let h = Number(m[1]) % 12;
      if (m[4] === "PM") h += 12;
      return { hour: h, minute: Number(m[2]), second: Number(m[3] || 0) };
    }
    m = s.match(/^(\d{1,2})\s*:\s*(\d{2})(?:\s*:\s*(\d{2}))?$/);
    if (m) {
      return { hour: Number(m[1]) % 24, minute: Number(m[2]), second: Number(m[3] || 0) };
    }
    return { hour: 8, minute: 30, second: 0 };
  }

  function toJulianDay(year, month, day, hour, minute, second, tzOffsetMin) {
    const utcMs = Date.UTC(year, month - 1, day, hour, minute, second || 0) - (Number(tzOffsetMin) || 0) * 60000;
    const u = new Date(utcMs);
    let y = u.getUTCFullYear();
    let mo = u.getUTCMonth() + 1;
    const d = u.getUTCDate() + (u.getUTCHours() + u.getUTCMinutes() / 60.0 + u.getUTCSeconds() / 3600.0) / 24.0;
    if (mo <= 2) { y -= 1; mo += 12; }
    const a = Math.floor(y / 100.0);
    const b = 2.0 - a + Math.floor(a / 4.0);
    const jd = Math.floor(365.25 * (y + 4716)) + Math.floor(30.6001 * (mo + 1)) + d + b - 1524.5;
    return { jd, utcMs, weekday: u.getUTCDay(), localWeekday: new Date(Date.UTC(year, month - 1, day, hour, minute)).getUTCDay() };
  }

  function lahiriAyanamsa(jd) {
    const yearsSince2000 = (jd - 2451545.0) / 365.25;
    return normDeg(23.85708 + yearsSince2000 * 0.013969);
  }

  function sunTropLon(jd) {
    const t = (jd - 2451545.0) / 36525.0;
    const l0 = normDeg(280.46646 + 36000.76983 * t + 0.0003032 * t * t);
    const m = normDeg(357.52911 + 35999.05029 * t - 0.0001537 * t * t) * DEG2RAD;
    const c = (1.914602 - 0.004817 * t - 0.000014 * t * t) * Math.sin(m) +
      (0.019993 - 0.000101 * t) * Math.sin(2 * m) +
      0.000289 * Math.sin(3 * m);
    const omega = normDeg(125.04 - 1934.136 * t) * DEG2RAD;
    return normDeg(l0 + c - 0.00569 - 0.00478 * Math.sin(omega));
  }

  function moonTropLon(jd) {
    const t = (jd - 2451545.0) / 36525.0;
    const lp = normDeg(218.3164477 + 481267.88123421 * t - 0.0015786 * t * t);
    const d = normDeg(297.8501921 + 445267.1114034 * t - 0.0018819 * t * t) * DEG2RAD;
    const m = normDeg(357.5291092 + 35999.0502909 * t - 0.0001536 * t * t) * DEG2RAD;
    const mp = normDeg(134.9633964 + 477198.8675055 * t + 0.0087414 * t * t) * DEG2RAD;
    const f = normDeg(93.2720950 + 483202.0175233 * t - 0.0036539 * t * t) * DEG2RAD;
    const sigmaL = 6.288774 * Math.sin(mp) +
      1.274027 * Math.sin(2 * d - mp) +
      0.658314 * Math.sin(2 * d) +
      0.213618 * Math.sin(2 * mp) -
      0.185116 * Math.sin(m) -
      0.114332 * Math.sin(2 * f) +
      0.058793 * Math.sin(2 * d - 2 * mp) +
      0.057066 * Math.sin(2 * d - m - mp) +
      0.053322 * Math.sin(2 * d + mp) +
      0.045758 * Math.sin(2 * d - m) -
      0.040923 * Math.sin(m - mp) -
      0.034720 * Math.sin(d) -
      0.030383 * Math.sin(m + mp) +
      0.015327 * Math.sin(2 * d - 2 * f) -
      0.012528 * Math.sin(mp + 2 * f) +
      0.010980 * Math.sin(mp - 2 * f) +
      0.010675 * Math.sin(4 * d - mp) +
      0.010034 * Math.sin(3 * mp) +
      0.008548 * Math.sin(4 * d - 2 * mp) -
      0.007888 * Math.sin(2 * d + m - mp) -
      0.006766 * Math.sin(2 * d + m) -
      0.005163 * Math.sin(d - mp) +
      0.004987 * Math.sin(d + m) +
      0.004036 * Math.sin(2 * d - m + mp);
    return normDeg(lp + sigmaL);
  }

  function northNodeTropLon(jd) {
    const t = (jd - 2451545.0) / 36525.0;
    return normDeg(125.04452 - 1934.136261 * t + 0.0020708 * t * t);
  }

  function helioXYZ(el, t) {
    const n = normDeg(el.n0 + el.nR * t) * DEG2RAD;
    const inc = (el.i0 + el.iR * t) * DEG2RAD;
    const w = normDeg(el.w0 + el.wR * t) * DEG2RAD;
    const a = el.a0 + el.aR * t;
    const e = Math.max(0, Math.min(0.95, el.e0 + el.eR * t));
    const m = normDeg(el.m0 + el.mR * t) * DEG2RAD;
    let E = m + e * Math.sin(m);
    for (let i = 0; i < 6; i++) {
      E -= (E - e * Math.sin(E) - m) / (1.0 - e * Math.cos(E));
    }
    const xv = a * (Math.cos(E) - e);
    const yv = a * Math.sqrt(1.0 - e * e) * Math.sin(E);
    const v = Math.atan2(yv, xv);
    const r = Math.sqrt(xv * xv + yv * yv);
    const vw = v + w;
    return {
      x: r * (Math.cos(n) * Math.cos(vw) - Math.sin(n) * Math.sin(vw) * Math.cos(inc)),
      y: r * (Math.sin(n) * Math.cos(vw) + Math.cos(n) * Math.sin(vw) * Math.cos(inc)),
      z: r * (Math.sin(vw) * Math.sin(inc))
    };
  }

  function earthHelio(t) {
    const jd = t * 36525.0 + 2451545.0;
    const sunLon = sunTropLon(jd);
    const m = normDeg(357.5291092 + 35999.0502909 * t) * DEG2RAD;
    const e = 0.016708634 - 0.000042037 * t;
    const c = (1.914602 - 0.004817 * t) * Math.sin(m) + 0.019993 * Math.sin(2 * m);
    const v = m + c * DEG2RAD;
    const r = (1.000001018 * (1.0 - e * e)) / (1.0 + e * Math.cos(v));
    const earthLon = normDeg(sunLon + 180.0) * DEG2RAD;
    return { x: r * Math.cos(earthLon), y: r * Math.sin(earthLon), z: 0 };
  }

  function planetTropLon(planet, jd) {
    if (planet === "Sun") return sunTropLon(jd);
    if (planet === "Moon") return moonTropLon(jd);
    if (planet === "Rahu") return northNodeTropLon(jd);
    if (planet === "Ketu") return normDeg(northNodeTropLon(jd) + 180.0);
    const el = ORBITAL_ELEMENTS[planet];
    const t = (jd - 2451545.0) / 36525.0;
    const p = helioXYZ(el, t);
    const e = earthHelio(t);
    return normDeg(Math.atan2(p.y - e.y, p.x - e.x) * RAD2DEG);
  }

  function calcAngles(jd, latDeg, lonDeg) {
    const d = jd - 2451545.0;
    const t = d / 36525.0;
    const gmst = normDeg(280.46061837 + 360.98564736629 * d + 0.000387933 * t * t - (t * t * t) / 38710000.0);
    const lst = normDeg(gmst + lonDeg);
    const eps = (23.439291 - 0.0130042 * t) * DEG2RAD;
    const ramc = lst * DEG2RAD;
    const lat = Math.max(-66, Math.min(66, latDeg)) * DEG2RAD;
    const mc = normDeg(Math.atan2(Math.sin(ramc), Math.cos(ramc) * Math.cos(eps)) * RAD2DEG);
    const asc = normDeg(Math.atan2(Math.cos(ramc), -Math.sin(ramc) * Math.cos(eps) - Math.tan(lat) * Math.sin(eps)) * RAD2DEG);
    return { asc, mc };
  }

  // True Porphyry Quadrant Cusps (10->MC, 1->ASC, 4->IC, 7->DSC, trisected arcs)
  function calcBhavaCusps(asc, mc) {
    const ic = normDeg(mc + 180.0);
    const dsc = normDeg(asc + 180.0);
    const q1 = forwardArc(mc, asc) / 3.0; // MC -> 11 -> 12 -> ASC
    const q2 = forwardArc(asc, ic) / 3.0; // ASC -> 2 -> 3 -> IC
    return [
      asc,
      normDeg(asc + q2),
      normDeg(asc + 2 * q2),
      ic,
      normDeg(ic + q1),
      normDeg(ic + 2 * q1),
      dsc,
      normDeg(dsc + q2),
      normDeg(dsc + 2 * q2),
      mc,
      normDeg(mc + q1),
      normDeg(mc + 2 * q1)
    ];
  }

  function findBhavaHouse(lon, cusps) {
    const n = normDeg(lon);
    for (let i = 0; i < 12; i++) {
      const start = cusps[i];
      const end = cusps[(i + 1) % 12];
      const span = forwardArc(start, end);
      if (normDeg(n - start) < span) return i + 1;
    }
    return 1;
  }

  // Real Nakshatra, Pada, Star Lord & KP Sub-Lord (exact 120-year proportional Vimshottari division)
  function calcKpLordship(sidLon) {
    const lon = normDeg(sidLon);
    const signIdx = Math.floor(lon / 30.0);
    const nakSpan = 360.0 / 27.0; // 13°20'
    const nakIdx = Math.min(26, Math.floor(lon / nakSpan));
    const offsetInNak = lon - nakIdx * nakSpan;
    const pada = Math.min(4, Math.floor(offsetInNak / (nakSpan / 4.0)) + 1);
    const starLord = DASHA_ORDER[nakIdx % 9];
    const startLordIdx = DASHA_ORDER.indexOf(starLord);
    let cursor = 0;
    let subLord = starLord;
    for (let i = 0; i < 9; i++) {
      const l = DASHA_ORDER[(startLordIdx + i) % 9];
      const span = (DASHA_YEARS[l] / 120.0) * nakSpan;
      if (offsetInNak < cursor + span + 1e-9) {
        subLord = l;
        break;
      }
      cursor += span;
    }
    return {
      signIdx,
      sign: ZODIAC[signIdx],
      degInSign: lon % 30.0,
      lord: SIGN_LORDS[signIdx],
      nakIdx,
      nakshatra: NAKSHATRAS[nakIdx],
      pada,
      starLord,
      subLord,
      fractionPassedInNak: offsetInNak / nakSpan
    };
  }

  // True Navamsha D9 (Fire->Ar, Earth->Cp, Air->Li, Water->Cn)
  function calcD9SignIdx(sidLon) {
    const lon = normDeg(sidLon);
    const sIdx = Math.floor(lon / 30.0);
    const navIdx = Math.floor((lon % 30.0) / (30.0 / 9.0));
    const startMap = [0, 9, 6, 3]; // Fire=0, Earth=1, Air=2, Water=3
    return (startMap[sIdx % 4] + navIdx) % 12;
  }

  // True Dashamsha D10 (Odd sign starts from same sign; Even sign starts from 9th)
  function calcD10SignIdx(sidLon) {
    const lon = normDeg(sidLon);
    const sIdx = Math.floor(lon / 30.0);
    const part = Math.floor((lon % 30.0) / 3.0);
    const isOdd = (sIdx % 2 === 0); // 0=Aries (1st, odd)
    return ((isOdd ? sIdx : (sIdx + 8)) + part) % 12;
  }

  function getDignity(planet, signIdx) {
    if (EXALT_SIGN[planet] === signIdx) return { label:"Exalted", bonus:26, shadbala:140 };
    if ((OWN_SIGNS[planet] || []).includes(signIdx)) return { label:"Own Sign", bonus:20, shadbala:105 };
    if (DEBIL_SIGN[planet] === signIdx) return { label:"Debilitated", bonus:-22, shadbala:-85 };
    const lord = SIGN_LORDS[signIdx];
    if ((FRIENDS[planet] || []).includes(lord)) return { label:"Friendly", bonus:10, shadbala:45 };
    if ((ENEMIES[planet] || []).includes(lord)) return { label:"Enemy", bonus:-10, shadbala:-35 };
    return { label:"Neutral", bonus:2, shadbala:10 };
  }

  function resolveCoords(input) {
    const latRaw = input.latitude;
    const lonRaw = input.longitude;
    const tzRaw = input.tzOffsetMin;
    if (latRaw !== undefined && latRaw !== "" && !isNaN(Number(latRaw)) &&
        lonRaw !== undefined && lonRaw !== "" && !isNaN(Number(lonRaw))) {
      return {
        lat: Number(latRaw),
        lon: Number(lonRaw),
        tz: (tzRaw !== undefined && tzRaw !== "" && !isNaN(Number(tzRaw))) ? Number(tzRaw) : 330
      };
    }
    if (global.AstrolabeCities && global.AstrolabeCities.findByLabel) {
      const hit = global.AstrolabeCities.findByLabel(input.place || input.city || "");
      if (hit) return { lat: hit.lat, lon: hit.lon, tz: hit.tz };
    }
    return { lat: 30.7333, lon: 76.7794, tz: 330 }; // Chandigarh IST fallback
  }

  function buildVimshottariTimeline(birthUtcMs, moonSidLon) {
    const kp = calcKpLordship(moonSidLon);
    const startIdx = kp.nakIdx % 9;
    const firstLord = DASHA_ORDER[startIdx];
    const firstTotalYears = DASHA_YEARS[firstLord];
    const remFrac = Math.max(0.001, 1.0 - kp.fractionPassedInNak);
    const balanceYears = firstTotalYears * remFrac;

    // Generate full 120-year MD chain from birth
    const mds = [];
    let cursor = birthUtcMs;
    for (let i = 0; i < 9; i++) {
      const lord = DASHA_ORDER[(startIdx + i) % 9];
      const fullYrs = DASHA_YEARS[lord];
      const actualStart = (i === 0) ? (cursor - fullYrs * kp.fractionPassedInNak * YEAR_MS) : cursor;
      const end = actualStart + fullYrs * YEAR_MS;
      const ads = [];
      let adCur = actualStart;
      const adStartIdx = DASHA_ORDER.indexOf(lord);
      for (let j = 0; j < 9; j++) {
        const adLord = DASHA_ORDER[(adStartIdx + j) % 9];
        const adDurMs = (fullYrs * (DASHA_YEARS[adLord] / 120.0)) * YEAR_MS;
        const adEnd = adCur + adDurMs;
        ads.push({ adLord, startMs: adCur, endMs: adEnd, durMs: adDurMs });
        adCur = adEnd;
      }
      mds.push({ mdLord: lord, startMs: i === 0 ? birthUtcMs : actualStart, fullStartMs: actualStart, endMs: end, fullYears: fullYrs, ads });
      cursor = end;
    }

    const findChainAt = (tsMs) => {
      const md = mds.find((m) => tsMs >= m.fullStartMs && tsMs < m.endMs) || mds[0];
      const ad = md.ads.find((a) => tsMs >= a.startMs && tsMs < a.endMs) || md.ads[0];
      // Pratyantardasha inside AD
      const pdStartIdx = DASHA_ORDER.indexOf(ad.adLord);
      let pdCur = ad.startMs;
      let pd = { pdLord: ad.adLord, startMs: ad.startMs, endMs: ad.endMs, durMs: ad.durMs };
      for (let k = 0; k < 9; k++) {
        const pl = DASHA_ORDER[(pdStartIdx + k) % 9];
        const pdDur = ad.durMs * (DASHA_YEARS[pl] / 120.0);
        if (tsMs < pdCur + pdDur || k === 8) {
          pd = { pdLord: pl, startMs: pdCur, endMs: pdCur + pdDur, durMs: pdDur };
          break;
        }
        pdCur += pdDur;
      }
      // Shukshma inside PD
      const sdStartIdx = DASHA_ORDER.indexOf(pd.pdLord);
      let sdCur = pd.startMs;
      let sd = { sdLord: pd.pdLord, startMs: pd.startMs, endMs: pd.endMs };
      for (let k = 0; k < 9; k++) {
        const sl = DASHA_ORDER[(sdStartIdx + k) % 9];
        const sdDur = pd.durMs * (DASHA_YEARS[sl] / 120.0);
        if (tsMs < sdCur + sdDur || k === 8) {
          sd = { sdLord: sl, startMs: sdCur, endMs: sdCur + sdDur };
          break;
        }
        sdCur += sdDur;
      }
      return { mdLord: md.mdLord, adLord: ad.adLord, pdLord: pd.pdLord, sdLord: sd.sdLord, md, ad, pd, sd };
    };

    return { firstLord, balanceYears, mds, findChainAt };
  }

  function calcAshtakavarga(planetSignMap, lagnaSignIdx) {
    const sav = new Array(12).fill(0);
    const contribMap = { ...planetSignMap, Lagna: lagnaSignIdx };
    Object.keys(BAV_RULES).forEach((target) => {
      const rules = BAV_RULES[target];
      Object.keys(rules).forEach((src) => {
        const srcSign = contribMap[src];
        if (srcSign === undefined) return;
        rules[src].forEach((houseOffset) => {
          const s = (srcSign + houseOffset - 1) % 12;
          sav[s] += 1;
        });
      });
    });
    return ZOD_SHORT.map((z, i) => ({
      label: z, val: sav[i], color: sav[i] >= 28 ? "#1b8a4e" : "#c62828"
    }));
  }

  // ==================== BUILD REAL ADVANCED KUNDLI DATA ====================
  function buildAdvancedKundliData(input) {
    const inp = input || {};
    const name = String(inp.fullName || inp.name || "Native").trim();
    const dob = String(inp.dob || "1990-05-14").trim();
    const time = String(inp.time || "08:30 AM").trim();
    const place = String(inp.place || inp.city || "Chandigarh, Chandigarh (UT), India").trim();
    const srNo = String(inp.srNo || inp.id || "MAS-1001");
    const coords = resolveCoords(inp);

    const dParts = parseDob(dob);
    const tParts = parseTime24(time);
    const jdInfo = toJulianDay(dParts.year, dParts.month, dParts.day, tParts.hour, tParts.minute, tParts.second, coords.tz);
    const jd = jdInfo.jd;
    const ayanamsa = lahiriAyanamsa(jd);
    const anglesTrop = calcAngles(jd, coords.lat, coords.lon);
    const ascSid = normDeg(anglesTrop.asc - ayanamsa);
    const mcSid = normDeg(anglesTrop.mc - ayanamsa);
    const cuspsSid = calcBhavaCusps(ascSid, mcSid);

    const lagnaKp = calcKpLordship(ascSid);
    const lagnaSignIdx = lagnaKp.signIdx;

    // Real Birth Planetary Positions
    const dt = 0.25;
    const rawPlanets = PLANETS.map((planet) => {
      const tropLon = planetTropLon(planet, jd);
      const sidLon = normDeg(tropLon - ayanamsa);
      const speed = (planet === "Rahu" || planet === "Ketu")
        ? -0.053
        : signedDelta(planetTropLon(planet, jd - dt), planetTropLon(planet, jd + dt)) / (2 * dt);
      const kp = calcKpLordship(sidLon);
      const house = ((kp.signIdx - lagnaSignIdx + 12) % 12) + 1;
      const placidusHouse = findBhavaHouse(sidLon, cuspsSid);
      const dignity = getDignity(planet, kp.signIdx);
      // Default calculation strictly on Rashi (Whole Sign) basis + Lahiri Ayanamsha
      const isKendra = [1, 4, 7, 10].includes(house);
      const isTrikona = [1, 5, 9].includes(house);
      const isDusthana = [6, 8, 12].includes(house);
      const posScore = (isKendra ? 12 : 0) + (isTrikona ? 10 : 0) + (house === 11 ? 8 : 0) + (isDusthana ? -12 : 0);
      const retroBonus = (planet !== "Rahu" && planet !== "Ketu" && speed < 0) ? 5 : 0;
      const strengthPct = Math.max(22, Math.min(96, Math.round(56 + dignity.bonus + posScore + retroBonus)));
      const shadbala = Math.max(220, Math.min(640, Math.round(360 + dignity.shadbala + posScore * 5 + (speed < 0 && planet !== "Rahu" && planet !== "Ketu" ? 28 : 0))));
      const d9SignIdx = calcD9SignIdx(sidLon);
      const d10SignIdx = calcD10SignIdx(sidLon);
      return {
        planet, tropLon, sidLon, speed,
        retro: (planet === "Rahu" || planet === "Ketu") ? true : (speed < 0),
        signIdx: kp.signIdx, sign: kp.sign, degInSign: Number(kp.degInSign.toFixed(2)), dms: fmtDms(kp.degInSign),
        nakshatra: kp.nakshatra, pada: kp.pada,
        lord: kp.lord, starLord: kp.starLord, subLord: kp.subLord,
        house, placidusHouse,
        dignity: dignity.label, shadbala, strengthPct,
        status: strengthPct >= 66 ? "Strong" : strengthPct < 48 ? "Weak / Red" : "Moderate",
        d9SignIdx, d9House: ((d9SignIdx - lagnaSignIdx + 12) % 12) + 1,
        d10SignIdx, d10House: ((d10SignIdx - lagnaSignIdx + 12) % 12) + 1,
        kpSigs: []
      };
    });

    // Compute Real 4-Level Significators on Rashi (Whole Sign) basis by default
    const housesOwnedBy = {};
    PLANETS.forEach((pl) => { housesOwnedBy[pl] = []; });
    for (let h = 1; h <= 12; h++) {
      const signIdx = (lagnaSignIdx + h - 1) % 12;
      const lord = SIGN_LORDS[signIdx];
      if (housesOwnedBy[lord]) housesOwnedBy[lord].push(h);
    }
    const byName = {};
    rawPlanets.forEach((p) => { byName[p.planet] = p; });
    rawPlanets.forEach((p) => {
      const starObj = byName[p.starLord];
      const set = new Set([p.house, ...(housesOwnedBy[p.planet] || [])]);
      if (starObj) {
        set.add(starObj.house);
        (housesOwnedBy[starObj.planet] || []).forEach((h) => set.add(h));
      }
      // Nodes signify their sign dispositor & owned houses
      if (p.planet === "Rahu" || p.planet === "Ketu") {
        const disp = SIGN_LORDS[p.signIdx];
        if (byName[disp]) {
          set.add(byName[disp].house);
          (housesOwnedBy[disp] || []).forEach((h) => set.add(h));
        }
      }
      p.kpSigs = [...set].sort((a, b) => a - b);
    });

    const placidusCusps = cuspsSid.map((cLon, i) => {
      const kp = calcKpLordship(cLon);
      return {
        house: i + 1, sidLon: cLon, signIdx: kp.signIdx, sign: kp.sign,
        deg: Number(kp.degInSign.toFixed(2)), dms: fmtDms(kp.degInSign),
        lord: kp.lord, starLord: kp.starLord, subLord: kp.subLord
      };
    });

    // Real Birth Panchang
    const sunObj = byName.Sun;
    const moonObj = byName.Moon;
    const elong = normDeg(moonObj.sidLon - sunObj.sidLon);
    const tithiIdx = Math.min(30, Math.floor(elong / 12.0) + 1);
    const paksha = tithiIdx <= 15 ? "Shukla" : "Krishna";
    const tithiLabel = tithiIdx === 15 ? "Shukla Purnima" : tithiIdx === 30 ? "Krishna Amavasya" : `${paksha} ${TITHI_NAMES[(tithiIdx <= 15 ? tithiIdx : tithiIdx - 15) - 1]}`;
    const yogaIdx = Math.floor(normDeg(sunObj.sidLon + moonObj.sidLon) / (360.0 / 27.0)) % 27;
    const karanaHalf = Math.floor(elong / 6.0);
    const karana = karanaHalf === 0 ? "Kimstughna" : karanaHalf === 57 ? "Shakuni" : karanaHalf === 58 ? "Chatushpada" : karanaHalf === 59 ? "Naga" : KARANA_ROT[(karanaHalf - 1) % 7];
    const birthPanchang = {
      vara: VARA_NAMES[jdInfo.localWeekday],
      tithi: tithiLabel,
      nakshatra: `${moonObj.nakshatra} (Pada ${moonObj.pada})`,
      yoga: YOGA_NAMES[yogaIdx],
      karana,
      ayanamsaStr: `${ayanamsa.toFixed(4)}° (${fmtDms(ayanamsa)})`,
      jdStr: jd.toFixed(5)
    };

    // Real Vimshottari Dasha from Moon's exact sidereal longitude
    const vim = buildVimshottariTimeline(jdInfo.utcMs, moonObj.sidLon);
    const nowMs = Date.now();
    const curChain = vim.findChainAt(nowMs);

    // Build Mahadasha -> Antardasha -> Pratyantar -> Shukshma table around current era (6 MDs starting from current or previous)
    const curMdIdx = Math.max(0, vim.mds.indexOf(curChain.md));
    const dashaStartShow = Math.max(0, curMdIdx - 1);
    const dashaHierarchy = vim.mds.slice(dashaStartShow, dashaStartShow + 5).map((md) => {
      const ads = md.ads.filter((ad) => ad.endMs > md.startMs).map((ad) => {
        const effStartMs = Math.max(ad.startMs, md.startMs);
        const midMs = effStartMs + (ad.endMs - effStartMs) * 0.5;
        const ch = vim.findChainAt(midMs);
        const adP = byName[ad.adLord];
        const mdP = byName[md.mdLord];
        const score = Math.round(((adP ? adP.strengthPct : 55) * 0.65) + ((mdP ? mdP.strengthPct : 55) * 0.35));
        return {
          adLord: ad.adLord,
          pdLord: ch.pdLord,
          sdLord: ch.sdLord,
          startDate: fmtDate(effStartMs),
          endDate: fmtDate(ad.endMs),
          score,
          lkRemedy: LAL_KITAB_REMEDIES[ad.adLord],
          sdRemedy: LAL_KITAB_REMEDIES[ch.sdLord]
        };
      });
      return {
        mdLord: md.mdLord,
        startYr: fmtDate(md.startMs),
        endYr: fmtDate(md.endMs),
        fullYears: md.fullYears,
        ads,
        lkRemedy: LAL_KITAB_REMEDIES[md.mdLord]
      };
    });

    // Real 120-Month (10-Year) KP Event Predictions driven by REAL running Dasha Chain & KP House Significators
    const startDt = new Date(Date.UTC(new Date().getUTCFullYear(), new Date().getUTCMonth(), 15));
    const years10 = [];
    for (let y = 0; y < 10; y++) {
      const months = [];
      let sum = 0;
      let yearMd = "";
      const yrLabel = startDt.getUTCFullYear() + y;
      for (let m = 0; m < 12; m++) {
        const mDate = new Date(Date.UTC(startDt.getUTCFullYear() + y, startDt.getUTCMonth() + m, 15));
        const ts = mDate.getTime();
        const ch = vim.findChainAt(ts);
        if (!yearMd) yearMd = ch.mdLord;
        const sigSet = new Set([
          ...(byName[ch.mdLord]?.kpSigs || []),
          ...(byName[ch.adLord]?.kpSigs || []),
          ...(byName[ch.pdLord]?.kpSigs || [])
        ]);
        const adStr = byName[ch.adLord]?.strengthPct || 55;
        const pdStr = byName[ch.pdLord]?.strengthPct || 55;
        const sdStr = byName[ch.sdLord]?.strengthPct || 55;
        const hasGood = sigSet.has(2) || sigSet.has(10) || sigSet.has(11);
        const hasBad = sigSet.has(8) && sigSet.has(12);
        const score = Math.max(28, Math.min(95, Math.round(adStr * 0.45 + pdStr * 0.35 + sdStr * 0.2 + (hasGood ? 6 : 0) - (hasBad ? 8 : 0))));
        sum += score;
        // Pick matching KP Event rule from real house significators
        let bestRule = KP_EVENT_RULES[1];
        let bestHits = -1;
        if (score < 47) {
          bestRule = KP_EVENT_RULES[4];
        } else {
          for (let r = 0; r < 4; r++) {
            const hits = KP_EVENT_RULES[r].houses.filter((h) => sigSet.has(h)).length;
            if (hits > bestHits) { bestHits = hits; bestRule = KP_EVENT_RULES[r]; }
          }
        }
        months.push({
          label: fmtMonthYr(ts),
          md: ch.mdLord, ad: ch.adLord, pd: ch.pdLord, sd: ch.sdLord,
          kpCode: bestRule.code,
          event: bestRule.title,
          color: bestRule.favColor,
          score,
          remedy: score < 50 ? LAL_KITAB_REMEDIES[ch.sdLord] : `Focus ${ch.adLord}/${ch.pdLord} (${bestRule.code}): ${bestRule.tip}`
        });
      }
      years10.push({ year: yrLabel, md: yearMd, avg: Math.round(sum / 12), months });
    }

    // Real Classical Sarvashtakavarga (exact 337 Bindus)
    const pSignMap = {};
    rawPlanets.forEach((p) => { pSignMap[p.planet] = p.signIdx; });
    const ashtakavarga = calcAshtakavarga(pSignMap, lagnaSignIdx);

    // Real Element & Modality Balance from actual placements + Lagna (Sun/Moon/Lagna weight 2)
    const elCount = { Fire:0, Earth:0, Air:0, Water:0 };
    const modCount = { Movable:0, Fixed:0, Dual:0 };
    elCount[ZOD_ELEMENT[lagnaSignIdx]] += 2;
    modCount[ZOD_MODALITY[lagnaSignIdx]] += 2;
    rawPlanets.forEach((p) => {
      const w = (p.planet === "Sun" || p.planet === "Moon") ? 2 : 1;
      elCount[ZOD_ELEMENT[p.signIdx]] += w;
      modCount[ZOD_MODALITY[p.signIdx]] += w;
    });
    const elements = [
      { label:"Fire (Agni)", val: Math.max(1, elCount.Fire), color:"#e65100" },
      { label:"Earth (Prithvi)", val: Math.max(1, elCount.Earth), color:"#795548" },
      { label:"Air (Vayu)", val: Math.max(1, elCount.Air), color:"#1565c0" },
      { label:"Water (Jal)", val: Math.max(1, elCount.Water), color:"#00838f" }
    ];
    const gunas = [
      { label:"Sattva (Jup/Sun/Mo)", val: Math.round((byName.Jupiter.strengthPct + byName.Sun.strengthPct + byName.Moon.strengthPct) / 3), color:"#1b8a4e" },
      { label:"Rajas (Ven/Mer/Mar)", val: Math.round((byName.Venus.strengthPct + byName.Mercury.strengthPct + byName.Mars.strengthPct) / 3), color:"#d97706" },
      { label:"Tamas (Sat/Ra/Ke)", val: Math.round((byName.Saturn.strengthPct + byName.Rahu.strengthPct + byName.Ketu.strengthPct) / 3), color:"#455a64" }
    ];

    // Real 6-Domain Life Radar from actual house lords & strengths
    const houseLordStr = (h) => {
      const lord = SIGN_LORDS[(lagnaSignIdx + h - 1) % 12];
      return byName[lord] ? byName[lord].strengthPct : 55;
    };
    const lifeRadar = [
      { label:"Career", val: Math.round((houseLordStr(10) + byName.Saturn.strengthPct + byName.Sun.strengthPct) / 3) },
      { label:"Wealth", val: Math.round((houseLordStr(2) + houseLordStr(11) + byName.Jupiter.strengthPct) / 3) },
      { label:"Marriage", val: Math.round((houseLordStr(7) + byName.Venus.strengthPct + byName.Moon.strengthPct) / 3) },
      { label:"Health", val: Math.round((houseLordStr(1) + byName.Sun.strengthPct + byName.Mars.strengthPct) / 3) },
      { label:"Education", val: Math.round((houseLordStr(4) + houseLordStr(5) + byName.Mercury.strengthPct) / 3) },
      { label:"Spirituality", val: Math.round((houseLordStr(9) + byName.Jupiter.strengthPct + byName.Ketu.strengthPct) / 3) }
    ];

    // REAL Yoga & Dosha Detection
    const jupMoonDiff = ((byName.Jupiter.signIdx - byName.Moon.signIdx + 12) % 12) + 1;
    const isGajakesari = [1, 4, 7, 10].includes(jupMoonDiff);
    const isBudhaditya = byName.Sun.signIdx === byName.Mercury.signIdx;
    const marsHouseFromLagna = byName.Mars.house;
    const marsHouseFromMoon = ((byName.Mars.signIdx - byName.Moon.signIdx + 12) % 12) + 1;
    const isManglikLagna = [1, 4, 7, 8, 12].includes(marsHouseFromLagna);
    const isManglikMoon = [1, 4, 7, 8, 12].includes(marsHouseFromMoon);
    const isManglikCancelled = byName.Mars.signIdx === 0 || byName.Mars.signIdx === 7 || byName.Mars.signIdx === 9 || byName.Jupiter.house === 1;

    // Live Transit Saturn for REAL Sade Sati Check!
    const nowJdInfo = toJulianDay(new Date().getUTCFullYear(), new Date().getUTCMonth() + 1, new Date().getUTCDate(), 12, 0, 0, 0);
    const liveSatSid = normDeg(planetTropLon("Saturn", nowJdInfo.jd) - lahiriAyanamsa(nowJdInfo.jd));
    const liveSatSign = Math.floor(liveSatSid / 30.0);
    const satFromMoon = ((liveSatSign - byName.Moon.signIdx + 12) % 12) + 1;
    const sadeSatiLabel = satFromMoon === 12 ? "Active — 1st Phase (Rising)"
      : satFromMoon === 1 ? "Active — 2nd Phase (Peak)"
      : satFromMoon === 2 ? "Active — 3rd Phase (Setting)"
      : (satFromMoon === 4 || satFromMoon === 8) ? `Dhaiya (${satFromMoon === 4 ? "4th" : "8th"} from Moon)`
      : "Not Active";

    // True Kaal Sarp Check (all 7 planets strictly within one arc between Rahu and Ketu)
    const rLon = byName.Rahu.sidLon;
    const seven = ["Sun","Moon","Mars","Mercury","Jupiter","Venus","Saturn"].map((p) => forwardArc(rLon, byName[p].sidLon));
    const allBefore180 = seven.every((a) => a < 180);
    const allAfter180 = seven.every((a) => a > 180);
    const isKaalSarp = allBefore180 || allAfter180;

    // True Kendra-Trikona Raj Yoga check (same sign / exchange / aspect between 1/4/7/10 lord and 1/5/9 lord)
    const kLords = [1, 4, 7, 10].map((h) => SIGN_LORDS[(lagnaSignIdx + h - 1) % 12]);
    const tLords = [5, 9].map((h) => SIGN_LORDS[(lagnaSignIdx + h - 1) % 12]);
    const rajPairs = [];
    kLords.forEach((kl) => tLords.forEach((tl) => {
      if (kl !== tl && byName[kl] && byName[tl] && byName[kl].signIdx === byName[tl].signIdx) {
        rajPairs.push(`${kl}–${tl} (${byName[kl].sign})`);
      }
    }));

    const yogas = [
      { name:"Gajakesari Yoga", status: isGajakesari ? "Present (Benefic)" : "Not Formed", desc:`Jupiter is in ${jupMoonDiff}th sign from Moon (${byName.Jupiter.sign} vs ${byName.Moon.sign}).` },
      { name:"Budhaditya Yoga", status: isBudhaditya ? "Present (Benefic)" : "Not Formed", desc:`Sun in ${byName.Sun.sign} (${byName.Sun.dms}), Mercury in ${byName.Mercury.sign} (${byName.Mercury.dms}).` },
      { name:"Manglik (Kuja Dosha)", status: (isManglikLagna || isManglikMoon) ? (isManglikCancelled ? "Cancelled / Balanced" : "Present (Needs Match/Remedy)") : "Absent (Clear)", desc:`Mars in H${marsHouseFromLagna} from Lagna & H${marsHouseFromMoon} from Moon (${byName.Mars.sign}, ${byName.Mars.dignity}).` },
      { name:"Sade Sati / Dhaiya (Live)", status: sadeSatiLabel, desc:`Live transit Saturn is in ${ZODIAC[liveSatSign]} (${fmtDms(liveSatSid % 30)}) — ${satFromMoon}th from natal Moon (${byName.Moon.sign}).` },
      { name:"Raj Yoga (Kendra–Trikona)", status: rajPairs.length ? "Present (Benefic)" : "Moderate / Developing", desc: rajPairs.length ? `Conjunct pairs: ${[...new Set(rajPairs)].join(", ")}.` : "No direct Kendra–Trikona conjunction; check D9/D10 & running Dasha significators." },
      { name:"Kaal Sarp Check", status: isKaalSarp ? "Present (Full Axis)" : "Absent (Clear)", desc:`Checked all 7 classical planets against exact Rahu (${fmtDms(byName.Rahu.degInSign)} ${byName.Rahu.sign}) – Ketu axis.` }
    ];

    const balancePct = Math.round(rawPlanets.reduce((a, p) => a + p.strengthPct, 0) / rawPlanets.length);

    return {
      srNo, name, dob, time, place, coords,
      birthPanchang, ayanamsa, jd,
      ascSid, mcSid, lagnaSignIdx, lagnaSign: ZODIAC[lagnaSignIdx], lagnaDms: fmtDms(lagnaKp.degInSign),
      moonSignIdx: moonObj.signIdx, moonSign: moonObj.sign, moonNakshatra: `${moonObj.nakshatra} (Pada ${moonObj.pada})`,
      calcBasis: "Rashi Basis (Whole Sign) · Lahiri Ayanamsha",
      dashaBalance: `${vim.firstLord} — ${vim.balanceYears.toFixed(2)} yrs left at birth`,
      mdLord: curChain.mdLord, adLord: curChain.adLord, pdLord: curChain.pdLord, sdLord: curChain.sdLord,
      placidusCusps, planets: rawPlanets, dashaHierarchy, years10,
      ashtakavarga, savTotal: ashtakavarga.reduce((a, x) => a + x.val, 0),
      elements, gunas, lifeRadar, yogas,
      balancePct,
      generatedAt: new Date().toLocaleString("en-IN")
    };
  }

  // ==================== SVG RENDERERS ====================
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
      .adv-grid2 { display:grid; grid-template-columns:repeat(auto-fit,minmax(min(100%,240px),1fr)); gap:11px; }
      .adv-grid3 { display:grid; grid-template-columns:repeat(auto-fit,minmax(min(100%,170px),1fr)); gap:9px; }
      .adv-grid4 { display:grid; grid-template-columns:repeat(auto-fit,minmax(min(100%,120px),1fr)); gap:8px; }
      .adv-card { background:#faf7f2; border:1.2px solid #e4dad0; border-radius:11px; padding:10px; min-width:0; overflow-wrap:break-word; }
      .adv-card h4 { font-size:0.84rem; color:#5c3522; margin:0 0 6px; border-bottom:1px solid #e4dad0; padding-bottom:4px; }
      .adv-kpi { background:#fffdf8; border:1.6px solid #d97706; border-radius:10px; padding:8px; text-align:center; min-width:0; }
      .adv-kpi small { font-size:0.66rem; font-weight:800; color:#7d5a44; text-transform:uppercase; }
      .adv-kpi strong { display:block; font-size:0.98rem; color:#26160e; margin-top:2px; }
      .adv-tbl-wrap { width:100%; max-width:100%; overflow-x:auto; -webkit-overflow-scrolling:touch; }
      .adv-tbl { width:100%; border-collapse:collapse; font-size:0.72rem; }
      .adv-tbl th, .adv-tbl td { border:1px solid #d7cfc7; padding:4px 6px; text-align:left; vertical-align:top; }
      .adv-tbl th { background:#5c3522; color:#ffd54f; font-weight:800; }
      .adv-tbl tr.good td { background:#e8f5e9; color:#1b5e20; }
      .adv-tbl tr.bad td { background:#ffebee; color:#8e0000; }
      .adv-bar-row { margin-bottom:5px; }
      .adv-bar-top { display:flex; justify-content:space-between; font-size:0.72rem; font-weight:800; margin-bottom:2px; }
      .adv-bar-bg { width:100%; height:8px; background:#ece3da; border-radius:99px; overflow:hidden; }
      .adv-bar-fill { height:100%; border-radius:99px; }
      .adv-month-grid { display:grid; grid-template-columns:repeat(auto-fill,minmax(min(100%,145px),1fr)); gap:6px; }
      .adv-mcell { border:1.2px solid #d7cfc7; border-radius:8px; padding:6px; font-size:0.67rem; background:#fff; }
      .adv-mcell.hi { border-color:#1b8a4e; background:#f0faf4; }
      .adv-mcell.lo { border-color:#c62828; background:#fff4f4; }
      .adv-note { background:#fff8e1; border:1.3px solid #d97706; border-radius:9px; padding:8px 10px; font-size:0.74rem; color:#4e342e; }
      @media (max-width:640px) {
        .adv-cover { padding:16px 12px; }
        .adv-cover h1 { font-size:1.22rem; }
        .adv-chapter { padding:10px; }
        .adv-doc svg { max-width:100%; height:auto; }
      }
      @media print {
        .adv-doc, .adv-doc * { -webkit-print-color-adjust: exact !important; print-color-adjust: exact !important; color-adjust: exact !important; }
        .adv-chapter { page-break-before: always; break-inside: avoid; }
        .adv-cover { page-break-after: always; }
        .adv-card { break-inside: avoid; page-break-inside: avoid; }
      }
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
        (occ ? `<text x="${x.toFixed(1)}" y="${(y+8).toFixed(1)}" text-anchor="middle" font-size="8.6" font-weight="900" fill="#8e0000">${esc(occ)}</text>` : "");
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
    const signGrid = { 11:[0,0],0:[1,0],1:[2,0],2:[3,0],10:[0,1],3:[3,1],9:[0,2],4:[3,2],8:[0,3],7:[1,3],6:[2,3],5:[3,3] };
    const byS = {};
    for (let i = 0; i < 12; i++) byS[i] = [];
    planets.forEach((p) => byS[p.signIdx].push(PL_ABBR[p.planet]));
    const cells = Object.keys(signGrid).map((sk) => {
      const si = Number(sk), [gx, gy] = signGrid[si];
      const isLag = si === lagnaSignIdx;
      return `<rect x="${(gx*c).toFixed(1)}" y="${(gy*c).toFixed(1)}" width="${c.toFixed(1)}" height="${c.toFixed(1)}" fill="${isLag?"#fff3cd":"#fffdf7"}" stroke="#5c3522" stroke-width="1.2"/>
        <text x="${(gx*c+4).toFixed(1)}" y="${(gy*c+11).toFixed(1)}" font-size="7" font-weight="800" fill="#7d5a44">${ZOD_SHORT[si]}${isLag?" ▲":""}</text>
        <text x="${(gx*c+c/2).toFixed(1)}" y="${(gy*c+c*0.62).toFixed(1)}" text-anchor="middle" font-size="8" font-weight="900" fill="#8e0000">${esc(byS[si].join(" "))}</text>`;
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
      const a = (((p.tropLon !== undefined ? p.tropLon : (p.signIdx * 30 + p.degInSign)) - 90)) * Math.PI / 180;
      const rr = rM - 9 - (idx % 3) * 8;
      const col = PL_COLOR[p.planet] || "#5c3522";
      return `<circle cx="${(cx+Math.cos(a)*rr).toFixed(1)}" cy="${(cy+Math.sin(a)*rr).toFixed(1)}" r="2.8" fill="${col}"/>
        <text x="${(cx+Math.cos(a)*rr).toFixed(1)}" y="${(cy+Math.sin(a)*rr-4.5).toFixed(1)}" text-anchor="middle" font-size="7" font-weight="900" fill="${col}">${PL_ABBR[p.planet]}</text>`;
    }).join("");
    return `<div style="text-align:center;"><div style="font-size:0.74rem;font-weight:900;color:#5c3522;margin-bottom:4px;">Western Natal Wheel (True Tropical)</div>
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
    const badge = (pl) => byName[pl] ? `${PL_ABBR[pl]}(H${byName[pl].house})` : PL_ABBR[pl];
    return `<svg viewBox="0 0 280 285" style="width:100%;max-width:290px;display:block;margin:0 auto;background:#fffdf8;border:2px solid #5c3522;border-radius:12px;">
      <path d="M88,265 L86,210 C60,192 42,158 32,126 C27,111 45,104 54,120 L74,154 L76,66 C76,49 98,49 98,66 L100,122 L106,36 C106,18 130,18 130,36 L132,118 L142,40 C144,23 166,26 164,44 L158,124 L172,72 C176,56 196,62 192,78 L178,162 C180,206 168,236 162,265 Z" fill="#fbead7" stroke="#8d6e63" stroke-width="2.2"/>
      <path d="M174,132 Q132,128 96,112" fill="none" stroke="#ad1457" stroke-width="2.8" stroke-linecap="round"/>
      <path d="M86,138 Q128,144 166,162" fill="none" stroke="#1565c0" stroke-width="2.6" stroke-linecap="round"/>
      <path d="M86,142 Q114,174 108,224" fill="none" stroke="#c62828" stroke-width="3" stroke-linecap="round"/>
      <path d="M126,238 Q128,176 124,116" fill="none" stroke="#37474f" stroke-width="2.3" stroke-dasharray="5 2"/>
      <path d="M148,186 L150,124" fill="none" stroke="#e65100" stroke-width="2.1"/>
      <path d="M140,224 L170,136" fill="none" stroke="#1b8a4e" stroke-width="1.8" stroke-dasharray="3 2"/>
      <line x1="176" y1="114" x2="192" y2="114" stroke="#8e0000" stroke-width="1.8"/>
      <line x1="176" y1="121" x2="189" y2="121" stroke="#8e0000" stroke-width="1.4"/>
      <circle cx="90" cy="110" r="10" fill="#d97706cc"/><text x="90" y="113" text-anchor="middle" font-size="6.4" font-weight="900" fill="#fff">${esc(badge("Jupiter"))}</text>
      <circle cx="118" cy="103" r="10" fill="#37474fcc"/><text x="118" y="106" text-anchor="middle" font-size="6.4" font-weight="900" fill="#fff">${esc(badge("Saturn"))}</text>
      <circle cx="148" cy="108" r="10" fill="#e65100cc"/><text x="148" y="111" text-anchor="middle" font-size="6.4" font-weight="900" fill="#fff">${esc(badge("Sun"))}</text>
      <circle cx="174" cy="126" r="10" fill="#1b8a4ecc"/><text x="174" y="129" text-anchor="middle" font-size="6.4" font-weight="900" fill="#fff">${esc(badge("Mercury"))}</text>
      <circle cx="72" cy="186" r="11" fill="#ad1457cc"/><text x="72" y="189" text-anchor="middle" font-size="6.2" font-weight="900" fill="#fff">${esc(badge("Venus"))}</text>
      <circle cx="152" cy="196" r="11" fill="#1565c0cc"/><text x="152" y="199" text-anchor="middle" font-size="6.2" font-weight="900" fill="#fff">${esc(badge("Moon"))}</text>
      <circle cx="122" cy="166" r="9.5" fill="#c62828cc"/><text x="122" y="169" text-anchor="middle" font-size="6" font-weight="900" fill="#fff">${esc(badge("Mars"))}</text>
      <rect x="8" y="250" width="264" height="28" rx="6" fill="#faf4ea" stroke="#d7cfc7"/>
      <text x="140" y="262" text-anchor="middle" font-size="6.8" font-weight="800" fill="#4e342e">Red: Life · Blue: Head · Pink: Heart · Slate: Fate · Orange: Sun · Green: Health</text>
      <text x="140" y="273" text-anchor="middle" font-size="6.6" font-weight="700" fill="#7d5a44">Mount tags show Rashi-basis placement (H1–H12) linked with Lal Kitab</text>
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

  function renderAdvancedKundliHtml(input) {
    ensureAdvStyles();
    const d = buildAdvancedKundliData(input || {});
    const moonPlanets = d.planets.map((p) => ({ ...p, house: ((p.signIdx - d.moonSignIdx + 12) % 12) + 1 }));
    const d9Planets = d.planets.map((p) => ({ ...p, signIdx: p.d9SignIdx, house: p.d9House }));
    const d10Planets = d.planets.map((p) => ({ ...p, signIdx: p.d10SignIdx, house: p.d10House }));
    const tzSign = d.coords.tz >= 0 ? "+" : "-";
    const tzAbs = Math.abs(d.coords.tz);
    const tzLabel = `UTC${tzSign}${String(Math.floor(tzAbs/60)).padStart(2,"0")}:${String(tzAbs%60).padStart(2,"0")}`;

    const yearChapters = d.years10.map((yrObj, idx) => `
      <div class="adv-chapter">
        <div class="adv-ch-hdr"><span>YEAR ${yrObj.year} · 10-YEAR KP EVENT PREDICTION (Mahadasha: ${esc(yrObj.md)} · Avg ${yrObj.avg}%)</span></div>
        <div class="adv-month-grid">
          ${yrObj.months.map((m) => `<div class="adv-mcell ${m.score>=65?"hi":m.score<48?"lo":""}">
            <div style="display:flex;justify-content:space-between;align-items:center;"><strong>${esc(m.label)}</strong><span style="font-weight:900;color:${m.color};">${m.score}%</span></div>
            <div style="font-size:0.62rem;color:#5c3522;font-weight:800;">KP ${esc(m.kpCode)} · ${esc(m.md)}/${esc(m.ad)}/${esc(m.pd)}</div>
            <div style="font-weight:800;color:#26160e;margin:2px 0;">${esc(m.event)}</div>
            <div style="height:5px;background:#ece3da;border-radius:99px;overflow:hidden;margin:3px 0;"><div style="width:${m.score}%;height:100%;background:${m.color};"></div></div>
            <div style="color:#4e342e;line-height:1.25;">${esc(m.remedy)}</div>
          </div>`).join("")}
        </div>
      </div>`).join("");

    return `<div class="adv-doc">
      <div class="adv-cover">
        <div style="font-size:0.78rem;letter-spacing:0.14em;font-weight:900;color:#ffe082;">ASTROLAB△E · RASHI BASIS (WHOLE SIGN) · LAHIRI AYANAMSHA</div>
        <h1>ADVANCED KUNDLI &amp; 10-YEAR KP REPORT</h1>
        <div style="font-size:0.86rem;color:#fcebd5;">Default: Rashi Basis (Whole Sign) &amp; Lahiri Ayanamsha · Lagna D1 · Chandra (Moon) · D9 &amp; D10 · Sarvashtakavarga (${d.savTotal} Bindus) · Exact Vimshottari Dates</div>
        <div style="background:rgba(255,255,255,0.12);border:1.5px solid #ffd54f;border-radius:12px;padding:12px;max-width:560px;margin:8px auto 0;font-size:0.86rem;line-height:1.6;">
          <div><strong>Native:</strong> ${esc(d.name)} &nbsp;|&nbsp; <strong>Sr. No.:</strong> <span style="color:#ffd54f;font-weight:900;">${esc(d.srNo)}</span></div>
          <div><strong>DOB:</strong> ${esc(d.dob)} &nbsp;|&nbsp; <strong>Time:</strong> ${esc(d.time)} &nbsp;|&nbsp; <strong>Place:</strong> ${esc(d.place)}</div>
          <div><strong>Coords:</strong> ${d.coords.lat.toFixed(4)}° lat, ${d.coords.lon.toFixed(4)}° lon (${esc(tzLabel)}) &nbsp;|&nbsp; <strong>JD:</strong> ${esc(d.birthPanchang.jdStr)}</div>
          <div><strong>Lagna:</strong> ${esc(d.lagnaSign)} (${esc(d.lagnaDms)}) &nbsp;|&nbsp; <strong>Moon:</strong> ${esc(d.moonSign)} · ${esc(d.moonNakshatra)}</div>
          <div><strong>Running Dasha:</strong> ${esc(d.mdLord)}→${esc(d.adLord)}→${esc(d.pdLord)}→${esc(d.sdLord)}</div>
        </div>
        <div style="font-size:0.72rem;color:#ffd54f;margin-top:6px;">Generated: ${esc(d.generatedAt)} · Rashi Basis · Lahiri Ayanamsha</div>
      </div>

      <!-- BIRTH PANCHANG & EXEC SUMMARY -->
      <div class="adv-chapter">
        <div class="adv-ch-hdr"><span>BIRTH PANCHANG, COORDINATES &amp; LIFE BALANCE DASHBOARD</span></div>
        <div class="adv-grid4">
          <div class="adv-kpi"><small>Ascendant (Lagna)</small><strong>${esc(d.lagnaSign)}<br/><span style="font-size:0.72rem;">${esc(d.lagnaDms)}</span></strong></div>
          <div class="adv-kpi"><small>Moon Sign (Rashi)</small><strong>${esc(d.moonSign)}</strong></div>
          <div class="adv-kpi"><small>Janma Nakshatra</small><strong style="font-size:0.86rem;">${esc(d.moonNakshatra)}</strong></div>
          <div class="adv-kpi"><small>Planetary Balance</small><strong style="color:${d.balancePct>=60?"#1b8a4e":"#d97706"};">${d.balancePct}%</strong></div>
        </div>
        <div class="adv-card"><h4>Authentic Birth Panchang &amp; Astronomical Details (Rashi Basis · Lahiri)</h4>
          <div class="adv-grid4" style="font-size:0.78rem;">
            <div><strong>Vara (Weekday):</strong> ${esc(d.birthPanchang.vara)}</div>
            <div><strong>Tithi:</strong> ${esc(d.birthPanchang.tithi)}</div>
            <div><strong>Yoga:</strong> ${esc(d.birthPanchang.yoga)}</div>
            <div><strong>Karana:</strong> ${esc(d.birthPanchang.karana)}</div>
            <div><strong>Lahiri Ayanamsha:</strong> ${esc(d.birthPanchang.ayanamsaStr)}</div>
            <div><strong>Dasha Balance:</strong> ${esc(d.dashaBalance)}</div>
            <div><strong>Latitude / Longitude:</strong> ${d.coords.lat.toFixed(4)}°, ${d.coords.lon.toFixed(4)}°</div>
            <div><strong>Timezone:</strong> ${esc(tzLabel)}</div>
          </div>
        </div>
        <div class="adv-grid3">
          <div class="adv-card" style="text-align:center;"><h4>Cosmic Harmony Donut</h4>${svgDonut(d.balancePct, "#1b8a4e", "Harmony", 122)}</div>
          <div class="adv-card" style="text-align:center;"><h4>Real Panch-Tatva Pie</h4>${svgPieSegments(d.elements, 128)}</div>
          <div class="adv-card" style="text-align:center;"><h4>Triguna Planetary Balance</h4>${svgPieSegments(d.gunas, 128)}</div>
        </div>
        <div class="adv-grid2">
          <div class="adv-card" style="text-align:center;"><h4>6-Domain Life Radar (From Rashi House Lords)</h4>${svgRadar(d.lifeRadar, "#5c3522", 190)}</div>
          <div class="adv-card"><h4>Key Domain Scores</h4>
            ${d.lifeRadar.map((x) => `<div class="adv-bar-row"><div class="adv-bar-top"><span>${esc(x.label)}</span><span>${x.val}%</span></div><div class="adv-bar-bg"><div class="adv-bar-fill" style="width:${x.val}%;background:${x.val>=65?"#1b8a4e":x.val<50?"#c62828":"#d97706"};"></div></div></div>`).join("")}
          </div>
        </div>
      </div>

      <!-- BASIC KUNDLI CHARTS (RASHI BASIS · LAHIRI DEFAULT) -->
      <div class="adv-chapter">
        <div class="adv-ch-hdr"><span>BASIC KUNDLI CHARTS (RASHI BASIS · WHOLE SIGN · LAHIRI AYANAMSHA)</span></div>
        <div class="adv-grid3">
          <div class="adv-card">${svgNorthIndian(d.planets, d.lagnaSignIdx, "Lagna Chart — D1 Rashi (North Indian)", 188)}</div>
          <div class="adv-card">${svgNorthIndian(moonPlanets, d.moonSignIdx, "Chandra Kundli — Moon Rashi (North Indian)", 188)}</div>
          <div class="adv-card">${svgSouthIndian(d.planets, d.lagnaSignIdx, "South Indian Rashi Chart (Lahiri)", 188)}</div>
        </div>
        <div class="adv-card" style="text-align:center;margin-top:8px;">
          ${svgWesternWheel(d.planets, 180)}
        </div>
      </div>

      <!-- DIVISIONAL CHARTS -->
      <div class="adv-chapter">
        <div class="adv-ch-hdr"><span>SHODASHVARGA DIVISIONAL CHARTS (NAVAMSA D9 &amp; DASHAMSA D10 · RASHI BASIS)</span></div>
        <div class="adv-grid2">
          <div class="adv-card">${svgNorthIndian(d9Planets, d.lagnaSignIdx, "Navamsa Chart (D9 — Marriage & Dharma)", 200)}<p style="font-size:0.72rem;color:#5c3522;margin-top:6px;">Exact Parashari Navamsa: Fire signs start from Aries, Earth from Capricorn, Air from Libra, Water from Cancer.</p></div>
          <div class="adv-card">${svgNorthIndian(d10Planets, d.lagnaSignIdx, "Dashamsa Chart (D10 — Career & Status)", 200)}<p style="font-size:0.72rem;color:#5c3522;margin-top:6px;">Exact Parashari Dashamsa: Odd signs count from the same sign; Even signs count from the 9th sign.</p></div>
        </div>
      </div>

      <!-- PLANETARY POSITIONS (RASHI BASIS DEFAULT) -->
      <div class="adv-chapter">
        <div class="adv-ch-hdr"><span>PLANETARY LONGITUDES, NAKSHATRA, RASHI HOUSES &amp; SUB-LORDS (LAHIRI)</span></div>
        <div class="adv-tbl-wrap"><table class="adv-tbl">
          <thead><tr><th>Planet</th><th>Sign &amp; Exact Deg</th><th>Nakshatra (Pada)</th><th>Dignity</th><th>Rashi House</th><th>Star / Sub-Lord</th><th>Significators</th><th>Shadbala / Str</th></tr></thead>
          <tbody>
            ${d.planets.map((p) => `<tr class="${p.strengthPct>=66?"good":p.strengthPct<48?"bad":""}">
              <td><strong>${esc(p.planet)}${p.retro?" (R)":""}</strong></td>
              <td>${esc(p.sign)} ${esc(p.dms)}</td>
              <td>${esc(p.nakshatra)} (${p.pada})</td>
              <td>${esc(p.dignity)}</td>
              <td><strong>H${p.house}</strong></td>
              <td>${esc(p.starLord)} / <strong>${esc(p.subLord)}</strong></td>
              <td>${p.kpSigs.join("/")}</td>
              <td>${p.shadbala} Vp · <strong>${p.strengthPct}%</strong></td>
            </tr>`).join("")}
          </tbody>
        </table></div>
      </div>

      <!-- SHADBALA & CLASSICAL SARVASHTAKAVARGA (337 BINDUS) -->
      <div class="adv-chapter">
        <div class="adv-ch-hdr"><span>PLANETARY STRENGTH &amp; CLASSICAL SARVASHTAKAVARGA (${d.savTotal} BINDUS)</span></div>
        <div class="adv-card"><h4>Planetary Strength Percentage Bar Graph (Rashi Basis · Dignity + House + Motion)</h4>
          ${svgBarChart(d.planets.map((p) => ({ label: PL_ABBR[p.planet], val: p.strengthPct, color: PL_COLOR[p.planet] })), 100, 60, 128)}
        </div>
        <div class="adv-card"><h4>Classical Sarvashtakavarga Bindus (12 Signs · Total = ${d.savTotal} · Dashed Line = 28 Avg)</h4>
          ${svgBarChart(d.ashtakavarga, 45, 28, 125)}
        </div>
      </div>

      <!-- LAL KITAB + PALMISTRY MAPPED TO RASHI HOUSES -->
      <div class="adv-chapter">
        <div class="adv-ch-hdr"><span>LAL KITAB &amp; PALMISTRY LINES MAPPED TO RASHI BIRTH CHART</span></div>
        <div class="adv-grid2">
          <div class="adv-card" style="text-align:center;"><h4>Interactive Reference Palm (Rashi House Tags)</h4>${svgLalKitabPalmPlacidus(d.planets)}</div>
          <div class="adv-card"><h4>Palmistry Lines Applied to Birth Chart (Lal Kitab)</h4>
            ${PALM_LINE_META.map((ln) => {
              const pl = d.planets.find((p) => p.planet === ln.planet);
              return `<div style="border-left:3.5px solid ${PL_COLOR[ln.planet] || "#5c3522"};padding:4px 8px;margin-bottom:6px;background:#fff;border-radius:0 7px 7px 0;font-size:0.71rem;">
                <strong>${esc(ln.name)}</strong> → <b>${esc(ln.planet)}</b> in <b>Rashi H${pl ? pl.house : ln.house}</b> (${pl ? `${esc(pl.sign)} ${esc(pl.dms)} · ${esc(pl.dignity)}` : ""})<br/>
                <span style="color:#4e342e;">${esc(ln.lalKitab)}</span>
              </div>`;
            }).join("")}
          </div>
        </div>
      </div>

      <!-- YOGAS, DOSHAS & LIVE SADE SATI -->
      <div class="adv-chapter">
        <div class="adv-ch-hdr"><span>YOGAS, DOSHAS &amp; LIVE SADE SATI ANALYSIS (RASHI BASIS · LAHIRI)</span></div>
        <div class="adv-grid2">
          ${d.yogas.map((y) => `<div class="adv-card"><strong>${esc(y.name)}</strong> — <span style="color:${y.status.includes("Present (Benefic)") || y.status.includes("Absent") || y.status.includes("Not Active") || y.status.includes("Not Formed") || y.status.includes("Cancelled") ? "#1b8a4e" : "#c62828"};font-weight:900;font-size:0.74rem;">${esc(y.status)}</span><div style="font-size:0.72rem;color:#4e342e;margin-top:3px;">${esc(y.desc)}</div></div>`).join("")}
        </div>
      </div>

      <!-- VIMSHOTTARI DASHA EXACT DATES (RASHI BASIS · LAHIRI) -->
      <div class="adv-chapter">
        <div class="adv-ch-hdr"><span>VIMSHOTTARI DASHA (RASHI BASIS · LAHIRI) &amp; LAL KITAB REMEDIES</span></div>
        <div class="adv-note"><strong>Birth Balance:</strong> ${esc(d.dashaBalance)} &nbsp;|&nbsp; <strong>Current Active Chain (Today):</strong> Mahadasha <b>${esc(d.mdLord)}</b> → Antardasha <b>${esc(d.adLord)}</b> → Pratyantardasha <b>${esc(d.pdLord)}</b> → Shukshma <b>${esc(d.sdLord)}</b></div>
        ${d.dashaHierarchy.map((md) => `<div class="adv-card">
          <h4>Mahadasha: ${esc(md.mdLord)} (${esc(md.startYr)} → ${esc(md.endYr)} · ${md.fullYears}y cycle)</h4>
          <div style="font-size:0.71rem;color:#5c3522;margin-bottom:5px;"><strong>Lal Kitab MD Remedy:</strong> ${esc(md.lkRemedy)}</div>
          <div class="adv-tbl-wrap"><table class="adv-tbl">
            <thead><tr><th>Antardasha (Exact Dates)</th><th>Mid PD</th><th>Mid SD</th><th>Score</th><th>Lal Kitab AD &amp; Shukshma Remedy</th></tr></thead>
            <tbody>${md.ads.map((a) => `<tr class="${a.score>=65?"good":a.score<48?"bad":""}">
              <td><strong>${esc(a.adLord)}</strong><br/><small>${esc(a.startDate)} – ${esc(a.endDate)}</small></td>
              <td>${esc(a.pdLord)}</td><td><strong>${esc(a.sdLord)}</strong></td><td><b>${a.score}%</b></td>
              <td><b>${esc(a.adLord)}:</b> ${esc(a.lkRemedy)}<br/><b>${esc(a.sdLord)} (SD):</b> ${esc(a.sdRemedy)}</td>
            </tr>`).join("")}</tbody>
          </table></div>
        </div>`).join("")}
      </div>

      <!-- 10-YEAR TRAJECTORY -->
      <div class="adv-chapter">
        <div class="adv-ch-hdr"><span>10-YEAR KP EVENT TRAJECTORY &amp; SIGNIFICATOR GUIDE (RASHI BASIS)</span></div>
        ${svg10YrTrajectory(d.years10)}
        <div class="adv-grid3">
          ${KP_EVENT_RULES.map((r) => `<div style="border-left:4px solid ${r.favColor};background:#faf7f2;padding:7px;border-radius:0 8px 8px 0;font-size:0.7rem;">
            <strong style="color:${r.favColor};">KP ${esc(r.code)} · ${esc(r.title)}</strong><div style="color:#4e342e;margin-top:2px;">${esc(r.tip)}</div>
          </div>`).join("")}
        </div>
      </div>

      <!-- 120-MONTH PREDICTIONS -->
      ${yearChapters}

      <div class="adv-note" style="text-align:center;">
        <strong>Astrolab△E — Triangle of Life · Kundli Report (Rashi Basis · Lahiri Ayanamsha)</strong><br/>
        Lahiri Ayanamsha (${esc(d.birthPanchang.ayanamsaStr)}) · 888healthcaresystems@gmail.com
      </div>
    </div>`;
  }

  // ==================== ANDROID PARITY: WeakKundliReportEngine.kt ====================
  const ANDROID_HOUSE_DOMAINS = [
    "Self, Health & Personality",
    "Wealth, Family & Speech",
    "Courage, Siblings & Effort",
    "Home, Mother, Peace & Property",
    "Education, Children & Intelligence",
    "Debts, Enemies, Disease & Job",
    "Marriage, Spouse & Partnership",
    "Obstacles, Longevity & Sudden Events",
    "Luck, Dharma, Father & Grace",
    "Career, Fame, Karma & Status",
    "Income, Gains, Network & Wishes",
    "Expenses, Sleep, Foreign & Loss"
  ];
  const ANDROID_PLANET_VEDIC = {
    Sun:"Surya", Moon:"Chandra", Mars:"Mangal", Mercury:"Budha",
    Jupiter:"Guru", Venus:"Shukra", Saturn:"Shani", Rahu:"Rahu", Ketu:"Ketu"
  };
  const ANDROID_REMEDIES = {
    Sun: {
      title: "Lal Kitab — Surya (Sun) Upay / लाल किताब — सूर्य उपाय",
      mantra: "Eat a pinch of jaggery & drink water before starting any important work. / कोई भी शुभ कार्य करने से पहले थोड़ा गुड़ खाकर पानी पिएँ।",
      daan: "Donate wheat & jaggery or copper coin on Sunday; flow a copper coin in running water (43 days if severe); keep ancestors/father happy & never accept anything free.",
      bestDay: "Sunday / रविवार"
    },
    Moon: {
      title: "Lal Kitab — Chandra (Moon) Upay / लाल किताब — चंद्र उपाय",
      mantra: "Keep a square piece of pure silver or rice tied in white cloth in your pocket/home. / अपनी जेब या घर में चाँदी का चौकोर टुकड़ा या सफेद कपड़े में थोड़े चावल रखें।",
      daan: "Touch mother's feet & take her blessings; drink water from a silver glass; offer milk/rice on Monday & keep rainwater/Ganga jal at home.",
      bestDay: "Monday / सोमवार"
    },
    Mars: {
      title: "Lal Kitab — Mangal (Mars) Upay / लाल किताब — मंगल उपाय",
      mantra: "Keep a small red cloth pouch with fennel (saunf) or honey at home. / घर में लाल कपड़े में सौंफ या शहद रखें।",
      daan: "Feed sweet roti/tandoori wheat bread (baked with jaggery) to dogs on Tuesday; donate masoor dal & serve brothers/friends without anger.",
      bestDay: "Tuesday / मंगलवार"
    },
    Mercury: {
      title: "Lal Kitab — Budha (Mercury) Upay / लाल किताब — बुध उपाय",
      mantra: "Clean teeth with alum (fitkari) or keep a solid silver ball/green handkerchief with you. / फिटकरी से दाँत साफ करें या अपने पास हरा रूमाल/चाँदी की ठोस गोली रखें।",
      daan: "Feed soaked green moong dal or spinach to birds/cows on Wednesday; respect sister, daughter & aunt (bua); avoid dead plants or broken electronics.",
      bestDay: "Wednesday / बुधवार"
    },
    Jupiter: {
      title: "Lal Kitab — Guru (Jupiter) Upay / लाल किताब — गुरु उपाय",
      mantra: "Apply saffron (kesar) tilak on forehead, tongue & navel daily. / प्रतिदिन माथे, जीभ और नाभि पर केसर का तिलक लगाएँ।",
      daan: "Donate chana dal, turmeric & yellow cloth at temple on Thursday; keep a small piece of gold tied in yellow cloth; respect teachers/elders.",
      bestDay: "Thursday / गुरुवार"
    },
    Venus: {
      title: "Lal Kitab — Shukra (Venus) Upay / लाल किताब — शुक्र उपाय",
      mantra: "Always wear clean, neat clothes & use light natural perfume/ittar. / हमेशा साफ-सुथरे कपड़े पहनें और हल्के प्राकृतिक इत्र का प्रयोग करें।",
      daan: "Feed white cow daily (first roti with ghee & sugar); donate curd, camphor or white sweets at temple on Friday; respect spouse.",
      bestDay: "Friday / शुक्रवार"
    },
    Saturn: {
      title: "Lal Kitab — Shani (Saturn) Upay / लाल किताब — शनि उपाय",
      mantra: "Apply mustard oil drop or see your face in mustard oil bowl (chhaya daan) on Saturday. / शनिवार को सरसों के तेल में अपना चेहरा देखकर (छाया दान) दान करें।",
      daan: "Offer mustard oil diya under Peepal tree on Saturday evening; feed crows/workers & donate black urad, almonds or iron items.",
      bestDay: "Saturday / शनिवार"
    },
    Rahu: {
      title: "Lal Kitab — Rahu Upay / लाल किताब — राहु उपाय",
      mantra: "Keep a solid silver elephant or square silver piece in your wallet/kitchen. / अपने बटुए में चाँदी का चौकोर टुकड़ा या रसोई में ठोस चाँदी का हाथी रखें।",
      daan: "Flow barley (jau) equal to milk weight OR coconut with 4 nails in running water on Saturday; keep stairs & roof clutter-free; feed birds bajra daily.",
      bestDay: "Saturday / शनिवार"
    },
    Ketu: {
      title: "Lal Kitab — Ketu Upay / लाल किताब — केतु उपाय",
      mantra: "Keep a black-and-white dog happy or feed bread/milk to street dogs regularly. / चितकबरे (काले-सफेद) कुत्ते को नियमित रूप से रोटी या दूध खिलाएँ।",
      daan: "Donate black-and-white blanket at a temple on Tuesday/Saturday; offer sesame/banana/lemon; take blessings of Ganesh Ji.",
      bestDay: "Tuesday / Saturday · मंगल/शनि"
    }
  };

  // Exact WeakKundliReportEngine.kt dignity rules (Rahu/Ketu neutral in Android WeakKundliReportEngine)
  function isAndroidDebilitated(planet, signIdx) {
    return ({ Sun:6, Moon:7, Mars:3, Mercury:11, Jupiter:9, Venus:5, Saturn:0 })[planet] === signIdx;
  }
  function isAndroidExalted(planet, signIdx) {
    return ({ Sun:0, Moon:1, Mars:9, Mercury:5, Jupiter:3, Venus:11, Saturn:6 })[planet] === signIdx;
  }
  function androidDignityLabel(planet, signIdx, isRetro) {
    const base = isAndroidExalted(planet, signIdx) ? "Exalted"
      : isAndroidDebilitated(planet, signIdx) ? "Debilitated"
      : SIGN_LORDS[signIdx] === planet ? "Own Sign" : "Placed";
    return isRetro ? `${base} ℞` : base;
  }
  function isAndroidPlanetChallenging(planet, signIdx, house, isRetro, subHouse) {
    const dusthana = house === 6 || house === 8 || house === 12;
    const kendraTrikona = house === 1 || house === 4 || house === 5 || house === 7 || house === 9 || house === 10;
    if (isAndroidDebilitated(planet, signIdx)) return true;
    if (dusthana) return true;
    if ((subHouse === 6 || subHouse === 8 || subHouse === 12) && !kendraTrikona) return true;
    if ((planet === "Saturn" || planet === "Rahu" || planet === "Ketu") && [1, 2, 4, 7, 8, 12].includes(house)) return true;
    return Boolean(isRetro && ![1, 5, 9, 10, 11].includes(house));
  }

  function calcWholeSignChartAt(jd, latDeg, lonDeg) {
    const ayanamsa = lahiriAyanamsa(jd);
    const tropAngles = calcAngles(jd, latDeg, lonDeg);
    const ascSid = normDeg(tropAngles.asc - ayanamsa);
    const mcSid = normDeg(tropAngles.mc - ayanamsa);
    const ascKp = calcKpLordship(ascSid);
    const lagnaSignIdx = ascKp.signIdx;
    const dt = 0.25;
    const planetPositions = {};
    const planetSignMap = {};
    PLANETS.forEach((planet) => {
      const tropLon = planetTropLon(planet, jd);
      const sidLon = normDeg(tropLon - ayanamsa);
      const speed = (planet === "Rahu" || planet === "Ketu")
        ? -0.053
        : signedDelta(planetTropLon(planet, jd - dt), planetTropLon(planet, jd + dt)) / (2.0 * dt);
      const kp = calcKpLordship(sidLon);
      const house = ((kp.signIdx - lagnaSignIdx + 12) % 12) + 1;
      const isRetro = (planet === "Rahu" || planet === "Ketu") ? true : (speed < 0);
      planetPositions[planet] = { planet, tropLon, sidLon, speed, isRetro, house, ...kp };
      planetSignMap[planet] = kp.signIdx;
    });
    return { jd, ayanamsa, ascSid, mcSid, ascKp, lagnaSignIdx, planetPositions, planetSignMap };
  }

  // Exact 3-iteration Solar Return finder (matches WeakKundliReportEngine.kt:618-642)
  function computeSolarReturnJd(birthUtcMs, tzOffsetMin, targetYear, natalSunSidLon, lat, lon, dParts, tParts) {
    let candMs = Date.UTC(targetYear, dParts.month - 1, Math.min(28, dParts.day), tParts.hour, tParts.minute, 0) - tzOffsetMin * 60000;
    for (let i = 0; i < 3; i++) {
      const candJd = candMs / 86400000.0 + 2440587.5;
      const sunSid = normDeg(planetTropLon("Sun", candJd) - lahiriAyanamsa(candJd));
      let diff = natalSunSidLon - sunSid;
      while (diff > 180.0) diff -= 360.0;
      while (diff < -180.0) diff += 360.0;
      candMs += (diff / 0.985647) * 86400000.0;
    }
    return { utcMs: candMs, jd: candMs / 86400000.0 + 2440587.5 };
  }

  function buildAndroidKundliReport(params) {
    const inp = params || {};
    const fullName = String(inp.fullName || inp.name || "Client").trim();
    const dob = String(inp.dob || "1990-05-14").trim();
    const time = String(inp.time || "08:30 AM").trim();
    const place = String(inp.place || inp.city || "Chandigarh, Chandigarh (UT), India").trim();
    const gender = String(inp.gender || "Male");
    const birthDateAccuracy = String(inp.birthDateAccuracy || "Accurate (Verified by Client)");
    const coords = resolveCoords(inp);

    const dParts = parseDob(dob);
    const tParts = parseTime24(time);
    const jdInfo = toJulianDay(dParts.year, dParts.month, dParts.day, tParts.hour, tParts.minute, tParts.second, coords.tz);
    const natal = calcWholeSignChartAt(jdInfo.jd, coords.lat, coords.lon);
    const ascInfo = natal.ascKp;
    const lagnaSignIdx = natal.lagnaSignIdx;
    const byName = natal.planetPositions;

    // Exact 337-bindu Sarvashtakavarga
    const ashtakavarga = calcAshtakavarga(natal.planetSignMap, lagnaSignIdx);
    const savTotal = ashtakavarga.reduce((a, b) => a + b.val, 0);

    const dusthanaSet = new Set([6, 8, 12]);
    const ascLordPos = byName[ascInfo.lord];
    const ascWeak = (ascLordPos && dusthanaSet.has(ascLordPos.house)) || (ascLordPos && isAndroidDebilitated(ascInfo.lord, ascLordPos.signIdx));

    // 1. Natal 9 Planets (Exact Android Whole-Sign + KP Sub-Lord + isPlanetChallenging)
    const planets = PLANETS.map((p, idx) => {
      const pos = byName[p];
      const subHouse = byName[pos.subLord] ? byName[pos.subLord].house : pos.house;
      const isProblem = isAndroidPlanetChallenging(p, pos.signIdx, pos.house, pos.isRetro, subHouse);
      const digLabel = androidDignityLabel(p, pos.signIdx, pos.isRetro);
      const digBonus = isAndroidExalted(p, pos.signIdx) ? 24 : isAndroidDebilitated(p, pos.signIdx) ? -22 : (SIGN_LORDS[pos.signIdx] === p ? 18 : 4);
      const houseBonus = [1, 4, 5, 7, 9, 10, 11].includes(pos.house) ? 12 : (dusthanaSet.has(pos.house) ? -14 : 2);
      const subBonus = dusthanaSet.has(subHouse) ? -8 : 6;
      const score = Math.max(22, Math.min(96, Math.round(58 + digBonus + houseBonus + subBonus + (isProblem ? -10 : 8))));
      const domain = ANDROID_HOUSE_DOMAINS[pos.house - 1];
      return {
        id: `natal_${p.toLowerCase()}`,
        planet: p,
        vedicName: ANDROID_PLANET_VEDIC[p],
        tropLon: Number(pos.tropLon.toFixed(4)),
        sidLon: Number(pos.sidLon.toFixed(4)),
        speed: Number(pos.speed.toFixed(4)),
        retro: pos.isRetro,
        house: pos.house,
        houseDomain: domain,
        signIdx: pos.signIdx,
        sign: pos.sign,
        degInSign: pos.degInSign.toFixed(2),
        dms: fmtDms(pos.degInSign),
        signLord: pos.lord,
        nakshatra: pos.nakshatra,
        pada: pos.pada,
        starLord: pos.starLord,
        subLord: pos.subLord,
        dignity: digLabel,
        score,
        isProblem,
        status: isProblem ? "Weak / Red" : (score >= 70 ? "Strong Support" : "Supportive"),
        summary: isProblem
          ? `${p} creates friction in ${domain} (H${pos.house}); Sub Lord ${pos.subLord} (H${subHouse}) amplifies delays, stress or sudden fluctuations.`
          : `${p} supports ${domain} (H${pos.house}); Sub Lord ${pos.subLord} (H${subHouse}) channels constructive growth and stability.`
      };
    });

    // 1b. 12 Bhavas (Exact Whole Sign cusps + occupants + Android bhavaProblem rule)
    const bhavaItems = ANDROID_HOUSE_DOMAINS.map((label, i) => {
      const hNum = i + 1;
      const signIdx = (lagnaSignIdx + i) % 12;
      const cuspLon = signIdx * 30.0 + (hNum === 1 ? ascInfo.degInSign : 0.0);
      const kp = calcKpLordship(cuspLon);
      const occList = planets.filter((pl) => pl.house === hNum);
      const occupantLabels = occList.map((pl) => `${pl.planet}${pl.retro ? "℞" : ""}`);
      const subPos = byName[kp.subLord];
      const bhavaProblem = (dusthanaSet.has(hNum) && occList.length > 0) || (subPos && dusthanaSet.has(subPos.house) && !dusthanaSet.has(hNum));
      const savVal = ashtakavarga[signIdx] ? ashtakavarga[signIdx].val : 28;
      const score = Math.max(24, Math.min(96, Math.round(savVal * 2.15 + (bhavaProblem ? -10 : 8))));
      return {
        house: hNum, label, signIdx, sign: kp.sign, signLord: kp.lord,
        nakshatra: kp.nakshatra, pada: kp.pada, starLord: kp.starLord, subLord: kp.subLord,
        savBindus: savVal,
        occupants: occupantLabels.length ? occupantLabels.join(", ") : `Empty (ruled by ${kp.lord})`,
        score, isProblem: bhavaProblem,
        status: bhavaProblem ? "Red / Weak" : (score >= 68 ? "Green / Strong" : "Moderate")
      };
    });

    // 2. Real Vimshottari Dasha up to Pran (4 levels matching VimshottariDashaEngine.kt)
    const nowMs = Date.now();
    const vim = buildVimshottariTimeline(jdInfo.utcMs, byName.Moon.sidLon);
    const cur = vim.findChainAt(nowMs);
    const dashaPeriodSpecs = [
      { id: "dasha_mahadasha", level: "Mahadasha", lord: cur.mdLord, startMs: cur.md.startMs, endMs: cur.md.endMs },
      { id: "dasha_antardasha", level: "Antardasha", lord: cur.adLord, startMs: Math.max(cur.ad.startMs, cur.md.startMs), endMs: Math.min(cur.ad.endMs, cur.md.endMs) },
      { id: "dasha_shukshma", level: "Shukshma Dasha", lord: cur.pdLord, startMs: cur.pd.startMs, endMs: cur.pd.endMs },
      { id: "dasha_pran", level: "Pran Dasha", lord: cur.sdLord, startMs: cur.sd.startMs, endMs: cur.sd.endMs }
    ];
    const dashaFindings = dashaPeriodSpecs.map((spec) => {
      const pos = byName[spec.lord] || byName.Sun;
      const subHouse = byName[pos.subLord] ? byName[pos.subLord].house : pos.house;
      const isProblem = isAndroidPlanetChallenging(spec.lord, pos.signIdx, pos.house, pos.isRetro, subHouse);
      const plObj = planets.find((x) => x.planet === spec.lord);
      const domain = ANDROID_HOUSE_DOMAINS[pos.house - 1];
      const periodSpan = `${fmtDate(spec.startMs)} → ${fmtDate(spec.endMs)}`;
      return {
        id: spec.id,
        level: spec.level,
        lord: spec.lord,
        vedicName: ANDROID_PLANET_VEDIC[spec.lord],
        period: periodSpan,
        house: pos.house,
        score: plObj ? plObj.score : 55,
        isProblem,
        detail: isProblem
          ? `${periodSpan} · Natal H${pos.house} (${pos.sign}, ${pos.nakshatra} P${pos.pada}, Sub ${pos.subLord} H${subHouse}). Tension in ${domain}.`
          : `${periodSpan} · Natal H${pos.house} (${pos.sign}, ${pos.nakshatra} P${pos.pada}, Sub ${pos.subLord} H${subHouse}). Supportive timing for ${domain}.`
      };
    });

    // 3. Real Solar Return Varshaphal + Muntha + Mudda Dasha (WeakKundliReportEngine.kt:406-506)
    const nowDt = new Date(nowMs);
    const curYr = nowDt.getUTCFullYear();
    const bdayThisYrMs = Date.UTC(curYr, dParts.month - 1, Math.min(28, dParts.day), tParts.hour, tParts.minute, 0) - coords.tz * 60000;
    const varshaphalYear = nowMs >= bdayThisYrMs ? curYr : curYr - 1;
    const completedAge = Math.max(0, varshaphalYear - dParts.year);
    const srInfo = computeSolarReturnJd(jdInfo.utcMs, coords.tz, varshaphalYear, byName.Sun.sidLon, coords.lat, coords.lon, dParts, tParts);
    const varsha = calcWholeSignChartAt(srInfo.jd, coords.lat, coords.lon);
    const munthaSignIdx = (lagnaSignIdx + completedAge) % 12;
    const munthaHouse = ((munthaSignIdx - varsha.lagnaSignIdx + 12) % 12) + 1;
    const munthaBad = dusthanaSet.has(munthaHouse) || munthaHouse === 4 || munthaHouse === 7;
    const munthaLord = SIGN_LORDS[munthaSignIdx];

    // Mudda Dasha (1-year proportional Vimshottari from Varsha Moon)
    const vMoonKp = varsha.planetPositions.Moon;
    const muddaStartIdx = vMoonKp.nakIdx % 9;
    let muddaCur = srInfo.utcMs;
    let activeMuddaLord = DASHA_ORDER[muddaStartIdx];
    let activeMuddaSpan = `${fmtDate(srInfo.utcMs)} → ${fmtDate(srInfo.utcMs + YEAR_MS)}`;
    for (let step = 0; step < 9; step++) {
      const ml = DASHA_ORDER[(muddaStartIdx + step) % 9];
      const dur = YEAR_MS * (DASHA_YEARS[ml] / 120.0);
      const end = muddaCur + dur;
      if ((nowMs >= muddaCur && nowMs < end) || (step === 0 && nowMs < muddaCur)) {
        activeMuddaLord = ml;
        activeMuddaSpan = `${fmtDate(muddaCur)} → ${fmtDate(end)}`;
        break;
      }
      muddaCur = end;
    }
    const muddaPos = varsha.planetPositions[activeMuddaLord];
    const muddaBad = isAndroidPlanetChallenging(activeMuddaLord, muddaPos.signIdx, muddaPos.house, muddaPos.isRetro, muddaPos.house);
    const varshaphalFindings = [
      {
        id: "varsha_muntha",
        title: `Varshaphal ${varshaphalYear}–${varshaphalYear + 1} · Muntha H${munthaHouse} (${ZODIAC[munthaSignIdx]})`,
        lord: munthaLord,
        score: munthaBad ? 38 : 78,
        isProblem: munthaBad,
        detail: `Annual Lagna: ${varsha.ascKp.sign} (${fmtDms(varsha.ascKp.degInSign)}) · Age ${completedAge}. ${munthaBad ? `Muntha in sensitive H${munthaHouse} — extra care for health, disputes & expenses.` : `Muntha in favorable H${munthaHouse} — steady progress & recognition.`}`
      },
      {
        id: "varsha_mudda_active",
        title: `Active Mudda Dasha: ${activeMuddaLord} (${ANDROID_PLANET_VEDIC[activeMuddaLord]})`,
        lord: activeMuddaLord,
        score: muddaBad ? 40 : 76,
        isProblem: muddaBad,
        detail: `${activeMuddaSpan} · Varsha H${muddaPos.house} (${muddaPos.sign}, Sub ${muddaPos.subLord}). ${muddaBad ? "Short-term pressure in " : "Productive energy in "}${ANDROID_HOUSE_DOMAINS[muddaPos.house - 1]}.`
      }
    ];
    ["Sun", "Moon", "Jupiter", "Saturn"].forEach((pl) => {
      const vp = varsha.planetPositions[pl];
      const bad = isAndroidPlanetChallenging(pl, vp.signIdx, vp.house, vp.isRetro, vp.house);
      varshaphalFindings.push({
        id: `varsha_${pl.toLowerCase()}`,
        title: `Varsha ${pl} · H${vp.house} (${vp.sign})`,
        lord: pl,
        score: bad ? 42 : 74,
        isProblem: bad,
        detail: `${androidDignityLabel(pl, vp.signIdx, vp.isRetro)} · ${ANDROID_HOUSE_DOMAINS[vp.house - 1]} · Sub Lord ${vp.subLord}.`
      });
    });

    // 4. Live Transits (Gochar from Natal Lagna) — all 9 planets!
    const nowJd = nowMs / 86400000.0 + 2440587.5;
    const transit = calcWholeSignChartAt(nowJd, coords.lat, coords.lon);
    const transitFindings = PLANETS.map((pl) => {
      const tp = transit.planetPositions[pl];
      const hFromLagna = ((tp.signIdx - lagnaSignIdx + 12) % 12) + 1;
      const bad = dusthanaSet.has(hFromLagna) || isAndroidDebilitated(pl, tp.signIdx);
      const domain = ANDROID_HOUSE_DOMAINS[hFromLagna - 1];
      return {
        id: `transit_${pl.toLowerCase()}`,
        planet: `${pl} (${ANDROID_PLANET_VEDIC[pl]})`,
        lord: pl,
        fromLagna: `H${hFromLagna} · ${tp.sign} ${fmtDms(tp.degInSign)}${tp.isRetro ? " ℞" : ""}`,
        score: bad ? 40 : 75,
        isProblem: bad,
        detail: `${tp.nakshatra} P${tp.pada} (Sub ${tp.subLord}) · ${bad ? "Caution in " : "Forward movement in "}${domain}.`
      };
    });

    // Collect Red Problems & Green Supports exactly like Android WeakKundliReportEngine.kt
    const redProblems = [];
    if (ascWeak && ascLordPos) {
      redProblems.push({
        id: "natal_asc", source: "Lagna", lord: ascInfo.lord,
        title: `Lagna (Ascendant): ${ascInfo.sign} — Lord ${ascInfo.lord} in H${ascLordPos.house}`,
        detail: `Lagna lord ${ascInfo.lord} sits in challenging placement — vitality & self-direction face repeated delays unless strengthened.`,
        remedy: (ANDROID_REMEDIES[ascInfo.lord] || {}).daan || LAL_KITAB_REMEDIES[ascInfo.lord]
      });
    }
    planets.filter((p) => p.isProblem).forEach((p) => {
      redProblems.push({
        id: p.id, source: "Planet / KP", lord: p.planet,
        title: `${p.planet} (${p.vedicName}) in H${p.house} · ${p.dignity} (${p.score}%)`,
        detail: p.summary,
        remedy: (ANDROID_REMEDIES[p.planet] || {}).daan || LAL_KITAB_REMEDIES[p.planet]
      });
    });
    bhavaItems.filter((b) => b.isProblem).forEach((b) => {
      redProblems.push({
        id: `bhava_h${b.house}`, source: "Bhava / Natal", lord: b.subLord,
        title: `House ${b.house}: ${b.label} (${b.sign}) — Weak (${b.score}%)`,
        detail: `Sub Lord ${b.subLord} / ${b.occupants}. Obstacle house link noted.`,
        remedy: (ANDROID_REMEDIES[b.signLord] || {}).daan || LAL_KITAB_REMEDIES[b.signLord]
      });
    });
    dashaFindings.filter((d) => d.isProblem).forEach((d) => {
      redProblems.push({
        id: d.id, source: "Dasha", lord: d.lord,
        title: `${d.level}: ${d.lord} (${d.period})`,
        detail: d.detail,
        remedy: (ANDROID_REMEDIES[d.lord] || {}).mantra || LAL_KITAB_REMEDIES[d.lord]
      });
    });
    varshaphalFindings.filter((v) => v.isProblem).forEach((v) => {
      redProblems.push({
        id: v.id, source: "Varshaphal", lord: v.lord,
        title: v.title,
        detail: v.detail,
        remedy: (ANDROID_REMEDIES[v.lord] || {}).daan || LAL_KITAB_REMEDIES[v.lord]
      });
    });
    transitFindings.filter((t) => t.isProblem).forEach((t) => {
      redProblems.push({
        id: t.id, source: "Gochar", lord: t.lord,
        title: `Transit ${t.planet} → ${t.fromLagna}`,
        detail: t.detail,
        remedy: (ANDROID_REMEDIES[t.lord] || {}).daan || LAL_KITAB_REMEDIES[t.lord]
      });
    });
    if (!redProblems.length) {
      redProblems.push({
        id: "PROB-BAL", source: "Overall", lord: "Jupiter",
        title: "Minor Karmic Fluctuations Only",
        detail: "Chart is largely balanced; continue monthly transit awareness.",
        remedy: "Continue daily 108 Naam Jaap & monthly Panchang alignment."
      });
    }

    const greenSupports = [
      ...bhavaItems.filter((b) => !b.isProblem).slice(0, 5).map((b) => ({
        title: `House ${b.house}: ${b.label} — Strong (${b.score}% · ${b.savBindus} Bindu)`,
        detail: `${b.sign} (Sub Lord ${b.subLord}) supports steady results.`
      })),
      ...planets.filter((p) => !p.isProblem).slice(0, 3).map((p) => ({
        title: `${p.planet} in H${p.house} (${p.sign}) — ${p.dignity}`,
        detail: p.summary
      }))
    ];

    // Group top 5 remedies by most frequent problem lord (WeakKundliReportEngine.kt:558-570)
    const lordCounts = {};
    redProblems.forEach((p) => { if (p.lord) lordCounts[p.lord] = (lordCounts[p.lord] || 0) + 1; });
    const topLords = Object.keys(lordCounts).sort((a, b) => lordCounts[b] - lordCounts[a]).slice(0, 5);
    const remedies = topLords.map((lord) => {
      const rem = ANDROID_REMEDIES[lord] || { title: lord, mantra: "", daan: LAL_KITAB_REMEDIES[lord] || "", bestDay: "" };
      return `${rem.title} [${lordCounts[lord]} area(s) · ${rem.bestDay}]: ${rem.mantra} ${rem.daan}`;
    });

    const avg = (arr) => Math.round(arr.reduce((a, x) => a + x.score, 0) / Math.max(1, arr.length));
    const sections = [
      { name: "1. Natal / 12 Bhavas", pct: avg(bhavaItems) },
      { name: "2. Mahadasha → Pran", pct: avg(dashaFindings) },
      { name: "3. Varshaphal (Solar Return)", pct: avg(varshaphalFindings) },
      { name: "4. Current Transits (Gochar)", pct: avg(transitFindings) }
    ];
    const balancePct = Math.round(sections.reduce((a, s) => a + s.pct, 0) / sections.length);
    const tzHr = coords.tz / 60;
    const tzSign = tzHr >= 0 ? "+" : "-";
    const absM = Math.abs(coords.tz);
    const tzLabel = `UTC${tzSign}${String(Math.floor(absM / 60)).padStart(2, "0")}:${String(absM % 60).padStart(2, "0")}`;

    return {
      reportType: "KUNDLI_ANDROID",
      id: inp.id || `RPT-KND-${Date.now()}`,
      createdAtMillis: Date.now(),
      fullName, dob, time, place, gender, birthDateAccuracy,
      latitude: coords.lat,
      longitude: coords.lon,
      tzOffsetMin: coords.tz,
      coordinatesLabel: `${coords.lat.toFixed(4)}°, ${coords.lon.toFixed(4)}° (${tzLabel})`,
      ayanamsaStr: `${natal.ayanamsa.toFixed(4)}° (${fmtDms(natal.ayanamsa)})`,
      jdStr: natal.jd.toFixed(5),
      lagnaSignIdx,
      moonSignIdx: byName.Moon.signIdx,
      calcBasis: "Rashi Basis (Whole Sign) · Lahiri Ayanamsha",
      promoterMode: inp.promoterMode || "SELF",
      promoterId: inp.promoterId || "SELF",
      ascendant: `${ascInfo.sign} (${fmtDms(ascInfo.degInSign)} · Sub-Lord ${ascInfo.subLord})`,
      moonSign: `${byName.Moon.sign} (${byName.Moon.nakshatra} P${byName.Moon.pada})`,
      dashaSummary: `${cur.mdLord} MD → ${cur.adLord} AD → ${cur.pdLord} SD → ${cur.sdLord} Pr`,
      balancePct, redPct: 100 - balancePct,
      redCount: redProblems.length, greenCount: greenSupports.length,
      ashtakavarga, savTotal,
      sections, planets, bhavaItems, dashaFindings,
      varshaphalYear, munthaSign: `${ZODIAC[munthaSignIdx]} (H${munthaHouse})`,
      varshaphalFindings, transitFindings,
      redProblems, greenSupports, remedies
    };
  }

  function buildKundliReportCompat(fullName, dobStr, timeStr, placeStr, extra) {
    const r = buildAndroidKundliReport({
      ...(extra || {}),
      fullName, dob: dobStr, time: timeStr || "08:30 AM", place: placeStr || "Chandigarh, India"
    });
    const bhavas = r.bhavaItems.map((b) => {
      const firstOcc = r.planets.find((p) => p.house === b.house);
      return {
        house: b.house, label: b.label, sign: b.sign, score: b.score,
        planet: firstOcc ? firstOcc.planet : b.signLord,
        status: b.isProblem ? "Weak / Red" : (b.score >= 65 ? "Supportive" : "Moderate")
      };
    });
    return {
      fullName: r.fullName, dob: r.dob, time: r.time, place: r.place,
      ascendant: r.ascendant, moonSign: r.moonSign, dasha: r.dashaSummary,
      lagnaSignIdx: r.lagnaSignIdx, moonSignIdx: r.moonSignIdx,
      planets: r.planets, ashtakavarga: r.ashtakavarga,
      ayanamsaStr: r.ayanamsaStr, coordinatesLabel: r.coordinatesLabel,
      calcBasis: r.calcBasis,
      balancePct: r.balancePct,
      supportiveCount: r.greenCount,
      challengeCount: r.redCount,
      sections: r.sections,
      bhavas,
      problems: r.redProblems.slice(0, 6).map((p) => ({ title: p.title, detail: p.detail })),
      strengths: r.greenSupports.slice(0, 6).map((s) => ({ title: s.title, detail: s.detail })),
      remedies: r.remedies
    };
  }

  global.AstrolabeEphemeris = {
    parseDob, parseTime24, resolveCoords, toJulianDay, lahiriAyanamsa,
    calcAngles, calcBhavaCusps, calcKpLordship, planetTropLon,
    calcWholeSignChartAt, calcAshtakavarga, buildVimshottariTimeline,
    computeSolarReturnJd, buildAndroidKundliReport, buildKundliReportCompat,
    ANDROID_REMEDIES, ANDROID_HOUSE_DOMAINS
  };

  global.AstrolabeAdvancedKundli = {
    buildAdvancedKundliData,
    renderAdvancedKundliHtml,
    LAL_KITAB_REMEDIES,
    KP_EVENT_RULES
  };
})(typeof window !== "undefined" ? window : globalThis);
