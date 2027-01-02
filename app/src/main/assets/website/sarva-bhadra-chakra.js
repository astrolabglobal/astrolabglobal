/* Astrolab△E — Complete Sarva Bhadra Chakra (SBC) 9x9 Live Vedha Software
 * Reuses offline Jean Meeus / J2000.0 ephemeris from window.AstrolabeEphemeris.
 * Features:
 *  - Authentic 9x9 (81-cell) classical Sarva Bhadra Chakra grid
 *  - 28 Nakshatras (including Abhijit: 276°40' to 280°53'20"), 16 Swaras, 20 Aksharas, 12 Rashis, 5 Tithi Groups & 7 Varas
 *  - True geometric 3-direction Vedha rays (Sammukha/Front, Vama/Left, Dakshina/Right) rendered as interactive SVG lines
 *  - Direct vs Retrograde motion check + Waxing/Waning Moon benefic/malefic nature
 *  - Quick Transit Date Steppers (-1M, -7D, -1D, Live Today, +1D, +7D, +1M)
 *  - Full Tara Bala & Sensitive Point Analysis (Janma, Sampat..Parama Mitra, Karma 10, Sanghatika 16, Samudayika 18, Adhana 19, Vainashika 23, Manasa 25, Abhisheka 27)
 *  - Personal Name / Business / City Akshara (First Sound) Vedha Checker
 *  - Domain Harmony Gauges (Career, Health, Wealth, Mind/Relations) + Remedies
 *  - Load from Master DB, Save/Load Presets (localStorage), Printable A4 Report
 */
(function (global) {
  "use strict";

  const PRESET_KEY = "astrolabe_sbc_software_presets_v1";
  const PLANETS = ["Sun","Moon","Mars","Mercury","Jupiter","Venus","Saturn","Rahu","Ketu"];
  const PL_ABBR = { Sun:"Su", Moon:"Mo", Mars:"Ma", Mercury:"Me", Jupiter:"Ju", Venus:"Ve", Saturn:"Sa", Rahu:"Ra", Ketu:"Ke" };
  const PL_COLOR = {
    Sun:"#ea580c", Moon:"#2563eb", Mars:"#dc2626", Mercury:"#16a34a",
    Jupiter:"#ca8a04", Venus:"#db2777", Saturn:"#334155", Rahu:"#7c3aed", Ketu:"#78350f"
  };
  const ZODIAC = ["Aries","Taurus","Gemini","Cancer","Leo","Virgo","Libra","Scorpio","Sagittarius","Capricorn","Aquarius","Pisces"];
  const ZOD_HI = ["मेष","वृषभ","मिथुन","कर्क","सिंह","कन्या","तुला","वृश्चिक","धनु","मकर","कुंभ","मीन"];
  const ZOD_SHORT = ["Ar","Ta","Ge","Cn","Le","Vi","Li","Sc","Sg","Cp","Aq","Pi"];
  const VARA_NAMES = ["Sunday","Monday","Tuesday","Wednesday","Thursday","Friday","Saturday"];
  const VARA_HI = ["रविवार","सोमवार","मंगलवार","बुधवार","गुरुवार","शुक्रवार","शनिवार"];
  const VARA_LORD_NATURE = {
    Sunday:"malefic", Monday:"benefic", Tuesday:"malefic", Wednesday:"benefic",
    Thursday:"benefic", Friday:"benefic", Saturday:"malefic"
  };

  // 28 Classical Nakshatras (Abhijit inserted at index 21 between Uttara Ashadha & Shravana)
  const NAK28 = [
    { name:"Ashwini", short:"Ashw", hi:"अश्विनी", syll:["chu","che","cho","la"] },
    { name:"Bharani", short:"Bhar", hi:"भरणी", syll:["li","lu","le","lo"] },
    { name:"Krittika", short:"Krit", hi:"कृत्तिका", syll:["a","e","u","ea","i"] },
    { name:"Rohini", short:"Rohi", hi:"रोहिणी", syll:["o","va","vi","vu","wa","wi"] },
    { name:"Mrigashira", short:"Mrig", hi:"मृगशिरा", syll:["ve","vo","ka","ki","we","wo"] },
    { name:"Ardra", short:"Ardr", hi:"आर्द्रा", syll:["ku","gha","ng","na","chha","jha"] },
    { name:"Punarvasu", short:"Puna", hi:"पुनर्वसु", syll:["ke","ko","ha","hi"] },
    { name:"Pushya", short:"Push", hi:"पुष्य", syll:["hu","he","ho","da"] },
    { name:"Ashlesha", short:"Ashl", hi:"आश्लेषा", syll:["di","du","de","do"] },
    { name:"Magha", short:"Magh", hi:"मघा", syll:["ma","mi","mu","me"] },
    { name:"Purva Phalguni", short:"P.Ph", hi:"पू.फाल्गुनी", syll:["mo","ta","ti","tu"] },
    { name:"Uttara Phalguni", short:"U.Ph", hi:"उ.फाल्गुनी", syll:["te","to","pa","pi"] },
    { name:"Hasta", short:"Hast", hi:"हस्त", syll:["pu","sha","na","tha"] },
    { name:"Chitra", short:"Chit", hi:"चित्रा", syll:["pe","po","ra","ri"] },
    { name:"Swati", short:"Swat", hi:"स्वाति", syll:["ru","re","ro","ta"] },
    { name:"Vishakha", short:"Vish", hi:"विशाखा", syll:["ti","tu","te","to"] },
    { name:"Anuradha", short:"Anur", hi:"अनुराधा", syll:["na","ni","nu","ne"] },
    { name:"Jyeshtha", short:"Jyes", hi:"ज्येष्ठा", syll:["no","ya","yi","yu"] },
    { name:"Mula", short:"Mula", hi:"मूल", syll:["ye","yo","bha","bhi"] },
    { name:"Purva Ashadha", short:"P.As", hi:"पू.आषाढ़ा", syll:["bhu","dha","pha","dha"] },
    { name:"Uttara Ashadha", short:"U.As", hi:"उ.आषाढ़ा", syll:["bhe","bho","ja","ji"] },
    { name:"Abhijit", short:"Abhi", hi:"अभिजित", syll:["ju","je","jo","kha"] },
    { name:"Shravana", short:"Shra", hi:"श्रवण", syll:["khi","khu","khe","kho"] },
    { name:"Dhanishta", short:"Dhan", hi:"धनिष्ठा", syll:["ga","gi","gu","ge"] },
    { name:"Shatabhisha", short:"Shat", hi:"शतभिषा", syll:["go","sa","si","su"] },
    { name:"Purva Bhadrapada", short:"P.Bh", hi:"पू.भाद्रपद", syll:["se","so","da","di"] },
    { name:"Uttara Bhadrapada", short:"U.Bh", hi:"उ.भाद्रपद", syll:["du","tha","jha","na"] },
    { name:"Revati", short:"Reva", hi:"रेवती", syll:["de","do","cha","chi"] }
  ];

  const TITHI_GROUPS = [
    { key:"Nanda", label:"Nanda (नंदा)", tithis:[1,6,11,16,21,26], r:3, c:4 },
    { key:"Bhadra", label:"Bhadra (भद्रा)", tithis:[2,7,12,17,22,27], r:4, c:5 },
    { key:"Jaya", label:"Jaya (जया)", tithis:[3,8,13,18,23,28], r:5, c:4 },
    { key:"Rikta", label:"Rikta (रिक्ता)", tithis:[4,9,14,19,24,29], r:4, c:3 },
    { key:"Purna", label:"Purna (पूर्णा)", tithis:[5,10,15,20,25,30], r:4, c:4 }
  ];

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

  // Sensitive Nakshatras counted from Janma Nakshatra (1..28)
  const SPECIAL_POINTS = [
    { offset:1, name:"Janma (जन्म)", meaning:"Self, Body, Vitality & Overall Well-being", weight:3 },
    { offset:2, name:"Sampat (संपत्)", meaning:"Wealth, Savings & Financial Prosperity", weight:2 },
    { offset:3, name:"Vipat (विपत्)", meaning:"Accidents, Sudden Setbacks & Caution", weight:2 },
    { offset:4, name:"Kshema (क्षेम)", meaning:"Comfort, Security & Protection", weight:1.5 },
    { offset:5, name:"Pratyari (प्रत्यरि)", meaning:"Rivals, Obstacles & Opposition", weight:2 },
    { offset:6, name:"Sadhaka (साधक)", meaning:"Achievement, Success & Goals", weight:1.5 },
    { offset:7, name:"Vadha (वध)", meaning:"Severe Strain / Health & Danger Caution", weight:2.5 },
    { offset:8, name:"Mitra (मित्र)", meaning:"Friends, Support & Alliances", weight:1 },
    { offset:9, name:"Parama Mitra (परम मित्र)", meaning:"Supreme Help, Grace & Goodwill", weight:1 },
    { offset:10, name:"Karma (कर्म)", meaning:"Career, Profession, Status & Duty", weight:3 },
    { offset:16, name:"Sanghatika (संघातिका)", meaning:"Unity, Family Harmony & Partnerships", weight:2.5 },
    { offset:18, name:"Samudayika (समुदायिका)", meaning:"Community, Team, Network & Reputation", weight:2 },
    { offset:19, name:"Adhana (आधान)", meaning:"Mind, Emotions & New Beginnings", weight:1.8 },
    { offset:23, name:"Vainashika (वैनाशिका)", meaning:"Major Loss / Crisis Alert (Protect closely!)", weight:3 },
    { offset:25, name:"Manasa (मानस)", meaning:"Mental Peace, Stress & Decision Clarity", weight:2.5 },
    { offset:27, name:"Abhisheka (अभिषेक)", meaning:"Leadership, Crown, Honors & Promotion", weight:2 }
  ];

  // Build exact 9x9 (81-cell) classical Sarva Bhadra Chakra matrix
  function buildSbcGrid() {
    const grid = Array.from({ length: 9 }, (_, r) =>
      Array.from({ length: 9 }, (_, c) => ({ r, c, type:"empty", label:"", sub:"", hi:"", ref:null }))
    );

    const set = (r, c, obj) => { grid[r][c] = Object.assign({ r, c }, obj); };

    // 4 Corner Swaras (Vowels)
    set(0, 0, { type:"swara", label:"a", hi:"अ", sub:"Vowel (E-N)", keys:["a"] });
    set(0, 8, { type:"swara", label:"ā", hi:"आ", sub:"Vowel (E-S)", keys:["aa","ā"] });
    set(8, 8, { type:"swara", label:"i", hi:"इ", sub:"Vowel (W-S)", keys:["i","ee"] });
    set(8, 0, { type:"swara", label:"ī", hi:"ई", sub:"Vowel (W-N)", keys:["ii","ī"] });

    // Outer Ring: 28 Nakshatras clockwise (East top -> South right -> West bottom -> North left)
    // Krittika (idx 2) starts at (0,1)
    const nakSeqTop = [2,3,4,5,6,7,8];       // r=0, c=1..7
    const nakSeqRight = [9,10,11,12,13,14,15]; // c=8, r=1..7
    const nakSeqBot = [16,17,18,19,20,21,22];  // r=8, c=7..1
    const nakSeqLeft = [23,24,25,26,27,0,1];   // c=0, r=7..1

    nakSeqTop.forEach((ni, i) => set(0, 1 + i, { type:"nak", label:NAK28[ni].short, full:NAK28[ni].name, hi:NAK28[ni].hi, nakIdx:ni, side:"top" }));
    nakSeqRight.forEach((ni, i) => set(1 + i, 8, { type:"nak", label:NAK28[ni].short, full:NAK28[ni].name, hi:NAK28[ni].hi, nakIdx:ni, side:"right" }));
    nakSeqBot.forEach((ni, i) => set(8, 7 - i, { type:"nak", label:NAK28[ni].short, full:NAK28[ni].name, hi:NAK28[ni].hi, nakIdx:ni, side:"bottom" }));
    nakSeqLeft.forEach((ni, i) => set(7 - i, 0, { type:"nak", label:NAK28[ni].short, full:NAK28[ni].name, hi:NAK28[ni].hi, nakIdx:ni, side:"left" }));

    // Inner diagonal Swaras (12 vowels)
    set(1, 1, { type:"swara", label:"u", hi:"उ", keys:["u"] });
    set(2, 2, { type:"swara", label:"ū", hi:"ऊ", keys:["uu","oo","ū"] });
    set(3, 3, { type:"swara", label:"ṛ", hi:"ऋ", keys:["ri","ru","ṛ"] });
    set(5, 5, { type:"swara", label:"ṝ", hi:"ॠ", keys:["rri"] });
    set(6, 6, { type:"swara", label:"ḷ", hi:"लृ", keys:["lr"] });
    set(7, 7, { type:"swara", label:"ḹ", hi:"ॡ", keys:["llr"] });
    set(1, 7, { type:"swara", label:"e", hi:"ए", keys:["e"] });
    set(2, 6, { type:"swara", label:"ai", hi:"ऐ", keys:["ai"] });
    set(3, 5, { type:"swara", label:"o", hi:"ओ", keys:["o"] });
    set(5, 3, { type:"swara", label:"au", hi:"औ", keys:["au","ou"] });
    set(6, 2, { type:"swara", label:"aṁ", hi:"अं", keys:["am","an"] });
    set(7, 1, { type:"swara", label:"aḥ", hi:"अः", keys:["ah"] });

    // 2nd Ring: 20 Consonants (Aksharas) — grouped cleanly with full phonetic mappings
    const consTop = [
      { label:"v", hi:"व/ब", keys:["v","w","b","bh"] },
      { label:"k", hi:"क/ख", keys:["k","kh","q"] },
      { label:"h", hi:"ह", keys:["h"] },
      { label:"d", hi:"द/ड", keys:["d","dh"] },
      { label:"m", hi:"म", keys:["m"] }
    ];
    consTop.forEach((x, i) => set(1, 2 + i, { type:"akshara", ...x }));

    const consRight = [
      { label:"ṭ", hi:"ट/ठ", keys:["tt","t"] },
      { label:"p", hi:"प/फ", keys:["p","ph","f"] },
      { label:"r", hi:"र", keys:["r"] },
      { label:"t", hi:"त/थ", keys:["t","th"] },
      { label:"n", hi:"न/ण", keys:["n"] }
    ];
    consRight.forEach((x, i) => set(2 + i, 7, { type:"akshara", ...x }));

    const consBot = [
      { label:"y", hi:"य", keys:["y"] },
      { label:"bh", hi:"भ", keys:["bh"] },
      { label:"j", hi:"ज/झ", keys:["j","jh","z"] },
      { label:"kh", hi:"ख", keys:["kh"] },
      { label:"g", hi:"ग/घ", keys:["g","gh"] }
    ];
    consBot.forEach((x, i) => set(7, 6 - i, { type:"akshara", ...x }));

    const consLeft = [
      { label:"s", hi:"स/श/ष", keys:["s","sh"] },
      { label:"dh", hi:"ध/ढ", keys:["dh"] },
      { label:"ch", hi:"च/छ", keys:["ch","c","chh"] },
      { label:"l", hi:"ल", keys:["l"] },
      { label:"ng", hi:"ङ/ज्ञ", keys:["ng","gy"] }
    ];
    consLeft.forEach((x, i) => set(6 - i, 1, { type:"akshara", ...x }));

    // 3rd Ring: 12 Rashis (Zodiac Signs) — 3 per side
    // Top: Taurus (1), Gemini (2), Cancer (3)
    [1,2,3].forEach((si, i) => set(2, 3 + i, { type:"rashi", label:ZOD_SHORT[si], full:ZODIAC[si], hi:ZOD_HI[si], signIdx:si }));
    // Right: Leo (4), Virgo (5), Libra (6)
    [4,5,6].forEach((si, i) => set(3 + i, 6, { type:"rashi", label:ZOD_SHORT[si], full:ZODIAC[si], hi:ZOD_HI[si], signIdx:si }));
    // Bottom: Scorpio (7), Sagittarius (8), Capricorn (9)
    [7,8,9].forEach((si, i) => set(6, 5 - i, { type:"rashi", label:ZOD_SHORT[si], full:ZODIAC[si], hi:ZOD_HI[si], signIdx:si }));
    // Left: Aquarius (10), Pisces (11), Aries (0)
    [10,11,0].forEach((si, i) => set(5 - i, 2, { type:"rashi", label:ZOD_SHORT[si], full:ZODIAC[si], hi:ZOD_HI[si], signIdx:si }));

    // Inner Tithi Groups & Center Vara/Purna
    set(3, 4, { type:"tithi", label:"Nanda", hi:"नंदा (1,6,11)", tithiKey:"Nanda", sub:"Tue / Sun" });
    set(4, 5, { type:"tithi", label:"Bhadra", hi:"भद्रा (2,7,12)", tithiKey:"Bhadra", sub:"Mon / Wed" });
    set(5, 4, { type:"tithi", label:"Jaya", hi:"जया (3,8,13)", tithiKey:"Jaya", sub:"Thu" });
    set(4, 3, { type:"tithi", label:"Rikta", hi:"रिक्ता (4,9,14)", tithiKey:"Rikta", sub:"Fri / Sat" });
    set(4, 4, { type:"tithi", label:"Purna", hi:"पूर्णा (5,10,15)", tithiKey:"Purna", sub:"All Varas" });

    // Remaining 4 inner corner squares (3,4 already used) — Varas!
    set(3, 2, { r:3, c:2, ...grid[3][2] }); // kept as Aries
    // Actually (3,3),(3,5),(5,3),(5,5) are Swaras; (3,4),(4,5),(5,4),(4,3),(4,4) are Tithis — 100% of 81 cells assigned!
    return grid;
  }

  const SBC_GRID = buildSbcGrid();
  const NAK_CELL_MAP = {};
  for (let r = 0; r < 9; r++) {
    for (let c = 0; c < 9; c++) {
      if (SBC_GRID[r][c].type === "nak") NAK_CELL_MAP[SBC_GRID[r][c].nakIdx] = { r, c, side: SBC_GRID[r][c].side };
    }
  }

  // Exact 3-direction geometric Vedha rays from any outer Nakshatra cell!
  function castRay(r0, c0, dr, dc) {
    const hits = [];
    let r = r0 + dr, c = c0 + dc;
    while (r >= 0 && r <= 8 && c >= 0 && c <= 8) {
      hits.push({ r, c, cell: SBC_GRID[r][c] });
      r += dr; c += dc;
    }
    return hits;
  }

  function getVedhaRaysForNak(nakIdx) {
    const pos = NAK_CELL_MAP[nakIdx];
    if (!pos) return { front: [], left: [], right: [] };
    const { r, c, side } = pos;
    let fVec, lVec, rVec;
    if (side === "top") { fVec = [1, 0]; lVec = [1, 1]; rVec = [1, -1]; }
    else if (side === "bottom") { fVec = [-1, 0]; lVec = [-1, -1]; rVec = [-1, 1]; }
    else if (side === "right") { fVec = [0, -1]; lVec = [1, -1]; rVec = [-1, -1]; }
    else { fVec = [0, 1]; lVec = [-1, 1]; rVec = [1, 1]; }
    return {
      origin: { r, c },
      front: castRay(r, c, fVec[0], fVec[1]),
      left: castRay(r, c, lVec[0], lVec[1]),
      right: castRay(r, c, rVec[0], rVec[1])
    };
  }

  const esc = (s) => String(s ?? "").replace(/[&<>"']/g, (c) => ({
    "&":"&amp;", "<":"&lt;", ">":"&gt;", '"':"&quot;", "'":"&#39;"
  }[c]));
  const normDeg = (d) => { let x = d % 360; if (x < 0) x += 360; return x; };

  function getAyanamsha(jd, mode) {
    const yrs = (jd - 2451545.0) / 365.25;
    const lahiri = normDeg(23.85708 + yrs * 0.013969);
    if (mode === "kp_new") return normDeg(23.85708 - 0.1003 + yrs * 0.013969);
    if (mode === "raman") return normDeg(22.404 + yrs * 0.013969);
    return lahiri;
  }

  // Map sidereal longitude -> 28-Nakshatra index (including exact classical Abhijit 276°40' to 280°53'20")
  function lonToNak28(sidLon, includeAbhijit) {
    const lon = normDeg(sidLon);
    if (!includeAbhijit) {
      const n27 = Math.min(26, Math.floor(lon / (360 / 27)));
      return n27 >= 21 ? n27 + 1 : n27; // skip Abhijit (21)
    }
    const abStart = 276 + 40 / 60;         // 276°40'00"
    const abEnd = 280 + 53 / 60 + 20 / 3600; // 280°53'20"
    if (lon >= abStart && lon < abEnd) return 21; // Abhijit
    if (lon >= abEnd) {
      // Shravana starts at abEnd -> 293°20', then normal from 293°20' onward
      if (lon < 293 + 20 / 60) return 22;
      const n27 = Math.min(26, Math.floor(lon / (360 / 27)));
      return n27 + 1;
    }
    return Math.min(20, Math.floor(lon / (360 / 27)));
  }

  function findAksharaCell(nameStr) {
    const raw = String(nameStr || "").trim().toLowerCase();
    if (!raw) return null;
    // Check Devanagari vowel/consonant first
    const ch = raw[0];
    const devaMap = {
      "अ":"a","आ":"aa","इ":"i","ई":"ii","उ":"u","ऊ":"uu","ऋ":"ri","ए":"e","ऐ":"ai","ओ":"o","औ":"au",
      "क":"k","ख":"kh","ग":"g","घ":"gh","च":"ch","छ":"chh","ज":"j","झ":"jh","ट":"t","ठ":"th",
      "ड":"d","ढ":"dh","त":"t","थ":"th","द":"d","ध":"dh","न":"n","प":"p","फ":"ph","ब":"b","भ":"bh",
      "म":"m","य":"y","र":"r","ल":"l","व":"v","श":"sh","ष":"sh","स":"s","ह":"h"
    };
    let sound = devaMap[ch] || raw.slice(0, 3);
    // Try 2-letter consonant digraphs first
    const match2 = raw.slice(0, 2);
    const candidates = [sound, match2, raw[0]];
    for (const test of candidates) {
      for (let r = 0; r < 9; r++) {
        for (let c = 0; c < 9; c++) {
          const cell = SBC_GRID[r][c];
          if ((cell.type === "akshara" || cell.type === "swara") && cell.keys && cell.keys.includes(test)) {
            return cell;
          }
        }
      }
    }
    return SBC_GRID[1][2]; // fallback
  }

  function getTithiInfo(sunSid, moonSid) {
    const diff = normDeg(moonSid - sunSid);
    const tithiNum = Math.floor(diff / 12) + 1; // 1..30
    const isWaxing = tithiNum <= 15;
    const paksha = isWaxing ? "Shukla" : "Krishna";
    const grp = TITHI_GROUPS.find((g) => g.tithis.includes(tithiNum)) || TITHI_GROUPS[0];
    return { tithiNum, paksha, isWaxing, group: grp };
  }

  // ==================== FULL COMPUTE ====================
  function computeSbcState(cfg) {
    const E = global.AstrolabeEphemeris;
    const tz = isNaN(Number(cfg.tz)) ? 330 : Number(cfg.tz);
    const includeAbhijit = cfg.includeAbhijit !== false;

    // 1. Natal snapshot
    const bd = E.parseDob(cfg.birthDate);
    const bt = E.parseTime24(cfg.birthTime);
    const bT = E.toJulianDay(bd.year, bd.month, bd.day, bt.hour, bt.minute, bt.second || 0, tz);
    const bAyan = getAyanamsha(bT.jd, cfg.ayanamsha || "lahiri");
    const bSun = normDeg(E.planetTropLon("Sun", bT.jd) - bAyan);
    const bMoon = normDeg(E.planetTropLon("Moon", bT.jd) - bAyan);
    const janmaNak = lonToNak28(bMoon, includeAbhijit);
    const janmaRashi = Math.floor(bMoon / 30);
    const janmaTithi = getTithiInfo(bSun, bMoon);
    const janmaVara = bT.localWeekday;
    const nameCell = findAksharaCell(cfg.name);

    // 2. Transit snapshot
    const td = E.parseDob(cfg.transitDate);
    const tt = E.parseTime24(cfg.transitTime);
    const tT = E.toJulianDay(td.year, td.month, td.day, tt.hour, tt.minute, tt.second || 0, tz);
    const tAyan = getAyanamsha(tT.jd, cfg.ayanamsha || "lahiri");
    const tSun = normDeg(E.planetTropLon("Sun", tT.jd) - tAyan);
    const tMoon = normDeg(E.planetTropLon("Moon", tT.jd) - tAyan);
    const tTithi = getTithiInfo(tSun, tMoon);

    // Planet nature: Benefic vs Malefic (Waxing Moon benefic; Mercury paired near benefics/alone benefic)
    const transitPlanets = PLANETS.map((name) => {
      const trop = E.planetTropLon(name, tT.jd);
      const tropNext = E.planetTropLon(name, tT.jd + 0.1);
      const speed = ((tropNext - trop + 540) % 360) - 180;
      const isRetro = name === "Rahu" || name === "Ketu" ? true : (name === "Sun" || name === "Moon" ? false : speed < 0);
      const sid = normDeg(trop - tAyan);
      const nakIdx = lonToNak28(sid, includeAbhijit);
      const signIdx = Math.floor(sid / 30);
      let nature = "malefic";
      if (name === "Jupiter" || name === "Venus" || name === "Mercury") nature = "benefic";
      if (name === "Moon") nature = tTithi.isWaxing ? "benefic" : "malefic";
      const rays = getVedhaRaysForNak(nakIdx);
      return {
        name, abbr: PL_ABBR[name], color: PL_COLOR[name], sid, signIdx, nakIdx,
        nakName: NAK28[nakIdx].name, nakShort: NAK28[nakIdx].short,
        isRetro, speedPerDay: speed * 10, nature, rays,
        pos: NAK_CELL_MAP[nakIdx]
      };
    });

    // Build cell -> incoming Vedhas map
    const incoming = {}; // "r,c" -> array of { planet, abbr, nature, dir, color }
    const pushHit = (r, c, obj) => {
      const k = `${r},${c}`;
      if (!incoming[k]) incoming[k] = [];
      incoming[k].push(obj);
    };
    transitPlanets.forEach((p) => {
      ["front", "left", "right"].forEach((dir) => {
        p.rays[dir].forEach((hit) => {
          pushHit(hit.r, hit.c, { planet: p.name, abbr: p.abbr, nature: p.nature, dir, color: p.color, isRetro: p.isRetro });
        });
      });
    });

    // Evaluate all 16 sensitive Nakshatra points (Janma..Abhisheka)
    const sensitiveNaks = SPECIAL_POINTS.map((sp) => {
      const ni = (janmaNak + sp.offset - 1) % 28;
      const pos = NAK_CELL_MAP[ni];
      const hits = pos ? (incoming[`${pos.r},${pos.c}`] || []) : [];
      const occupants = transitPlanets.filter((p) => p.nakIdx === ni);
      const benefic = hits.filter((h) => h.nature === "benefic").length + occupants.filter((o) => o.nature === "benefic").length;
      const malefic = hits.filter((h) => h.nature === "malefic").length + occupants.filter((o) => o.nature === "malefic").length;
      const net = benefic - malefic;
      const score = Math.max(10, Math.min(98, 58 + net * 18));
      return { ...sp, nakIdx: ni, nakName: NAK28[ni].name, nakHi: NAK28[ni].hi, pos, hits, occupants, benefic, malefic, net, score };
    });

    // Also evaluate Personal Rashi, Akshara & Tithi Group
    let rashiCell = null;
    for (let r = 0; r < 9; r++) for (let c = 0; c < 9; c++) if (SBC_GRID[r][c].type === "rashi" && SBC_GRID[r][c].signIdx === janmaRashi) rashiCell = SBC_GRID[r][c];
    const rashiHits = rashiCell ? (incoming[`${rashiCell.r},${rashiCell.c}`] || []) : [];
    const nameHits = nameCell ? (incoming[`${nameCell.r},${nameCell.c}`] || []) : [];
    const tithiHits = incoming[`${janmaTithi.group.r},${janmaTithi.group.c}`] || [];

    const avgScores = (idxs) => {
      const items = sensitiveNaks.filter((x) => idxs.includes(x.offset));
      if (!items.length) return 60;
      return Math.round(items.reduce((a, b) => a + b.score, 0) / items.length);
    };
    const domains = {
      career: avgScores([10, 6, 27]),
      health: avgScores([1, 23, 7, 3]),
      wealth: avgScores([2, 18, 8]),
      mind: avgScores([19, 25, 16]),
      overall: 0
    };
    domains.overall = Math.round((domains.career + domains.health + domains.wealth + domains.mind) / 4);

    return {
      cfg, includeAbhijit,
      natal: {
        janmaNak, janmaNakName: NAK28[janmaNak].name, janmaRashi, janmaRashiName: ZODIAC[janmaRashi],
        janmaTithi, janmaVara, janmaVaraName: VARA_NAMES[janmaVara], nameCell
      },
      transit: { tTithi, varaName: VARA_NAMES[tT.localWeekday], varaHi: VARA_HI[tT.localWeekday], planets: transitPlanets },
      incoming, sensitiveNaks, rashiCell, rashiHits, nameHits, tithiHits, domains
    };
  }

  // ==================== UI STATE ====================
  let _hostId = null;
  let _subTab = "chakra";
  let _rayMode = "all"; // all | benefic | malefic | sensitive | none
  let _selectedPlanet = "";
  let _selectedCell = null; // {r,c}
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
    birthDate: "1990-05-14",
    birthTime: "08:30",
    city: "Chandigarh, Chandigarh, India",
    lat: 30.7333,
    lon: 76.7794,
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
    if (document.getElementById("sbcSoftStyles")) return;
    const st = document.createElement("style");
    st.id = "sbcSoftStyles";
    st.textContent = `
      .sbc-wrap{display:flex;flex-direction:column;gap:12px;}
      .sbc-hdr{background:linear-gradient(135deg,#064e3b,#0f766e 55%,#26160e);color:#fff;padding:14px 16px;border-radius:14px;border:2px solid #ffd54f;}
      .sbc-hdr h3{margin:0;color:#ffd54f;font-size:1.18rem;}
      .sbc-form{display:grid;grid-template-columns:repeat(auto-fit,minmax(140px,1fr));gap:8px;background:#f4faf7;border:1.5px solid #99d5c0;border-radius:12px;padding:11px;}
      .sbc-fld{display:flex;flex-direction:column;gap:3px;}
      .sbc-fld label{font-size:0.7rem;font-weight:800;color:#065f46;text-transform:uppercase;}
      .sbc-fld input,.sbc-fld select{padding:6px 8px;border:1.5px solid #a7d5c3;border-radius:8px;font-size:0.82rem;background:#fff;color:#26160e;font-weight:700;width:100%;box-sizing:border-box;}
      .sbc-city-wrap{position:relative;grid-column:span 2;}
      @media(max-width:520px){.sbc-city-wrap{grid-column:span 1;}}
      .sbc-city-dd{position:absolute;top:calc(100% + 2px);left:0;right:0;max-height:240px;overflow-y:auto;background:#fff;border:2px solid #065f46;border-radius:10px;box-shadow:0 10px 24px rgba(0,0,0,0.22);z-index:60;display:none;}
      .sbc-city-dd.open{display:block;}
      .sbc-city-opt{display:flex;justify-content:space-between;align-items:center;gap:8px;width:100%;text-align:left;padding:8px 10px;border:none;border-bottom:1px solid #e5e7eb;background:#fff;color:#1e293b;font-size:0.8rem;font-weight:700;cursor:pointer;min-height:40px;}
      .sbc-city-opt:hover,.sbc-city-opt:focus{background:#ecfdf5;outline:none;}
      .sbc-city-opt small{color:#047857;font-weight:700;white-space:nowrap;font-size:0.7rem;}
      .sbc-subtabs{display:flex;flex-wrap:wrap;gap:6px;border-bottom:2px solid #e5e1dc;padding-bottom:8px;}
      .sbc-stab{min-height:38px;padding:6px 12px;border-radius:999px;border:1.5px solid #c4bdb6;background:#fff;color:#26160e;font-size:0.79rem;font-weight:800;cursor:pointer;}
      .sbc-stab.active{background:#065f46;border-color:#ffd54f;color:#ffd54f;}
      .sbc-board-wrap{position:relative;width:100%;max-width:650px;margin:0 auto;border:2.5px solid #26160e;border-radius:12px;overflow:hidden;background:#fff;}
      .sbc-grid{display:grid;grid-template-columns:repeat(9,1fr);width:100%;aspect-ratio:1/1;position:relative;z-index:1;}
      .sbc-cell{border:1px solid #cbd5e1;display:flex;flex-direction:column;align-items:center;justify-content:center;padding:2px;text-align:center;position:relative;cursor:pointer;overflow:hidden;transition:transform 0.12s;}
      .sbc-cell:hover{box-shadow:inset 0 0 0 2px #d97706;z-index:5;}
      .sbc-cell.t-nak{background:#fff8eb;}
      .sbc-cell.t-swara{background:#fef2f2;}
      .sbc-cell.t-akshara{background:#f0fdf4;}
      .sbc-cell.t-rashi{background:#eff6ff;}
      .sbc-cell.t-tithi{background:#f5f3ff;}
      .sbc-cell.is-janma{background:#fde68a !important;box-shadow:inset 0 0 0 2.2px #b45309;}
      .sbc-cell.is-vainashika{background:#fecaca !important;box-shadow:inset 0 0 0 2px #b91c1c;}
      .sbc-cell.is-karma{background:#bbf7d0 !important;box-shadow:inset 0 0 0 2px #15803d;}
      .sbc-cell.is-sel{box-shadow:inset 0 0 0 3px #1d4ed8 !important;z-index:6;}
      .sbc-clbl{font-size:clamp(7.5px,1.5vw,10.5px);font-weight:900;line-height:1.05;color:#1e293b;}
      .sbc-chi{font-size:clamp(6.5px,1.25vw,9px);color:#5d3e2e;line-height:1.05;}
      .sbc-ptags{display:flex;flex-wrap:wrap;justify-content:center;gap:1px;margin-top:1px;}
      .sbc-ptag{font-size:clamp(6.5px,1.2vw,8.5px);font-weight:900;color:#fff;padding:0 3px;border-radius:3px;line-height:1.25;}
      .sbc-ray-svg{position:absolute;inset:0;width:100%;height:100%;pointer-events:none;z-index:4;}
      .sbc-card{background:#fff;border:1.5px solid #cbd5e1;border-radius:12px;padding:12px;}
      .sbc-card h4{margin:0 0 8px;color:#26160e;font-size:0.94rem;border-bottom:1.5px solid #f0e8dd;padding-bottom:4px;}
      .sbc-tbl-wrap{overflow-x:auto;}
      .sbc-tbl{width:100%;border-collapse:collapse;font-size:0.78rem;}
      .sbc-tbl th{background:#064e3b;color:#ffd54f;padding:7px 6px;text-align:left;white-space:nowrap;}
      .sbc-tbl td{padding:6px;border-bottom:1px solid #e2e8f0;vertical-align:top;}
      .sbc-grid2{display:grid;grid-template-columns:repeat(auto-fit,minmax(300px,1fr));gap:12px;align-items:start;}
    `;
    document.head.appendChild(st);
  }

  function renderChakraHtml(st) {
    const sensByNak = {};
    st.sensitiveNaks.forEach((s) => { sensByNak[s.nakIdx] = s; });

    // Build SVG Vedha lines
    const cellCenter = (r, c) => [((c + 0.5) / 9) * 100, ((r + 0.5) / 9) * 100];
    let linesSvg = "";
    const activePlanets = _selectedPlanet
      ? st.transit.planets.filter((p) => p.name === _selectedPlanet)
      : st.transit.planets;

    if (_rayMode !== "none") {
      activePlanets.forEach((p) => {
        if (_rayMode === "benefic" && p.nature !== "benefic") return;
        if (_rayMode === "malefic" && p.nature !== "malefic") return;
        const [x1, y1] = cellCenter(p.pos.r, p.pos.c);
        const stroke = p.nature === "benefic" ? "#059669" : "#dc2626";
        ["front", "left", "right"].forEach((dir) => {
          const hits = p.rays[dir];
          if (!hits.length) return;
          if (_rayMode === "sensitive") {
            const hitsSens = hits.some((h) =>
              (h.cell.type === "nak" && (h.cell.nakIdx === st.natal.janmaNak || sensByNak[h.cell.nakIdx]?.weight >= 2)) ||
              (h.cell.type === "rashi" && h.cell.signIdx === st.natal.janmaRashi) ||
              (st.natal.nameCell && h.r === st.natal.nameCell.r && h.c === st.natal.nameCell.c)
            );
            if (!hitsSens) return;
          }
          const last = hits[hits.length - 1];
          const [x2, y2] = cellCenter(last.r, last.c);
          const dash = dir === "front" ? "" : (dir === "left" ? "stroke-dasharray='1.6,1.1'" : "stroke-dasharray='0.8,0.8'");
          const opacity = _selectedPlanet ? "0.9" : "0.38";
          linesSvg += `<line x1="${x1}" y1="${y1}" x2="${x2}" y2="${y2}" stroke="${stroke}" stroke-width="${_selectedPlanet ? 0.75 : 0.42}" ${dash} opacity="${opacity}"/>`;
        });
      });
    }

    let cellsHtml = "";
    for (let r = 0; r < 9; r++) {
      for (let c = 0; c < 9; c++) {
        const cell = SBC_GRID[r][c];
        const cls = [`sbc-cell`, `t-${cell.type}`];
        if (cell.type === "nak" && cell.nakIdx === st.natal.janmaNak) cls.push("is-janma");
        else if (cell.type === "nak" && sensByNak[cell.nakIdx]?.offset === 23) cls.push("is-vainashika");
        else if (cell.type === "nak" && sensByNak[cell.nakIdx]?.offset === 10) cls.push("is-karma");
        if (_selectedCell && _selectedCell.r === r && _selectedCell.c === c) cls.push("is-sel");

        const pOcc = cell.type === "nak" ? st.transit.planets.filter((p) => p.nakIdx === cell.nakIdx) : [];
        const pTags = pOcc.map((p) => `<span class="sbc-ptag" style="background:${p.color};" title="${p.name} (${p.nature})">${p.abbr}${p.isRetro && p.name !== "Rahu" && p.name !== "Ketu" ? "℞" : ""}</span>`).join("");
        const tagBadge = (cell.type === "nak" && cell.nakIdx === st.natal.janmaNak) ? `<span style="font-size:6px;font-weight:900;color:#92400e;">JANMA</span>` :
          (cell.type === "nak" && sensByNak[cell.nakIdx]?.offset === 23) ? `<span style="font-size:6px;font-weight:900;color:#991b1b;">VAIN</span>` :
          (cell.type === "nak" && sensByNak[cell.nakIdx]?.offset === 10) ? `<span style="font-size:6px;font-weight:900;color:#166534;">KARMA</span>` : "";
        const nameMark = (st.natal.nameCell && st.natal.nameCell.r === r && st.natal.nameCell.c === c) ? `<span style="position:absolute;top:1px;right:2px;font-size:7px;">★</span>` : "";
        const rashiMark = (cell.type === "rashi" && cell.signIdx === st.natal.janmaRashi) ? `<span style="position:absolute;top:1px;left:2px;font-size:7px;color:#1d4ed8;">●</span>` : "";
        cellsHtml += `<div class="${cls.join(" ")}" onclick="window.AstrolabeSbcSoft._clickCell(${r},${c})">
          ${nameMark}${rashiMark}
          <div class="sbc-clbl">${esc(cell.label)}</div>
          <div class="sbc-chi">${esc(cell.hi || "")}</div>
          ${tagBadge}
          ${pTags ? `<div class="sbc-ptags">${pTags}</div>` : ""}
        </div>`;
      }
    }

    // Inspector for selected planet or cell
    let inspector = "";
    if (_selectedPlanet) {
      const p = st.transit.planets.find((x) => x.name === _selectedPlanet);
      if (p) {
        const fmtDir = (arr) => arr.filter((h) => h.cell.type === "nak" || h.cell.type === "rashi" || h.cell.type === "swara" || h.cell.type === "akshara").map((h) => `${h.cell.full || h.cell.label}`).join(", ") || "—";
        inspector = `<div class="sbc-card" style="border-color:${p.color};">
          <h4 style="color:${p.color};">${p.name}${p.isRetro && p.name !== "Rahu" && p.name !== "Ketu" ? " ℞ (Retrograde)" : " (Direct)"} · ${p.nature.toUpperCase()}</h4>
          <div style="font-size:0.8rem;">
            <strong>Transit Nakshatra:</strong> ${p.nakName} (${NAK28[p.nakIdx].hi}) · <strong>Sign:</strong> ${ZODIAC[p.signIdx]}<br/>
            <strong>Front (Sammukha) Vedha:</strong> ${fmtDir(p.rays.front)}<br/>
            <strong>Left (Vama) Vedha:</strong> ${fmtDir(p.rays.left)}<br/>
            <strong>Right (Dakshina) Vedha:</strong> ${fmtDir(p.rays.right)}
          </div>
          <button type="button" class="btn btn-xs btn-outline" style="margin-top:8px;" onclick="window.AstrolabeSbcSoft._selectPlanet('')">Show All Planets</button>
        </div>`;
      }
    } else if (_selectedCell) {
      const cell = SBC_GRID[_selectedCell.r][_selectedCell.c];
      const hits = st.incoming[`${cell.r},${cell.c}`] || [];
      inspector = `<div class="sbc-card">
        <h4>Cell Inspector: ${esc(cell.full || cell.label)} (${esc(cell.hi || "")}) — ${cell.type.toUpperCase()}</h4>
        ${hits.length ? `<div style="display:flex;flex-wrap:wrap;gap:4px;">${hits.map((h) => `<span style="padding:3px 7px;border-radius:999px;font-size:0.75rem;font-weight:800;background:${h.nature === "benefic" ? "#dcfce7" : "#fee2e2"};color:${h.nature === "benefic" ? "#166534" : "#991b1b"};">${h.planet} (${h.dir})</span>`).join("")}</div>` : `<div style="font-size:0.8rem;color:#6d4c41;">No direct Vedha hitting this cell on ${esc(_cfg.transitDate)}.</div>`}
      </div>`;
    } else {
      inspector = `<div class="sbc-card">
        <h4>Click Any Planet or Cell to Inspect Exact Vedha Rays</h4>
        <div style="font-size:0.78rem;color:#475569;">
          <span style="display:inline-block;width:12px;height:12px;background:#fde68a;border:1px solid #b45309;vertical-align:middle;"></span> Janma Nakshatra &nbsp;
          <span style="display:inline-block;width:12px;height:12px;background:#bbf7d0;border:1px solid #15803d;vertical-align:middle;"></span> Karma (10th) &nbsp;
          <span style="display:inline-block;width:12px;height:12px;background:#fecaca;border:1px solid #b91c1c;vertical-align:middle;"></span> Vainashika (23rd) &nbsp;
          ★ Name Akshara &nbsp; ● Janma Rashi
        </div>
        <div style="font-size:0.76rem;color:#475569;margin-top:6px;">
          <strong style="color:#059669;">━━ Solid/Dashed Green Ray</strong> = Benefic Vedha &nbsp;|&nbsp;
          <strong style="color:#dc2626;">━━ Red Ray</strong> = Malefic Vedha
        </div>
      </div>`;
    }

    return `<div style="display:flex;flex-wrap:wrap;gap:5px;justify-content:center;margin-bottom:8px;">
      ${[["all","All Rays"],["sensitive","My Sensitive Only"],["benefic","Benefic Only"],["malefic","Malefic Only"],["none","Hide Rays"]].map(([m, l]) =>
        `<button type="button" class="btn btn-xs ${_rayMode === m ? "btn-green" : "btn-outline"}" onclick="window.AstrolabeSbcSoft._setRayMode('${m}')">${l}</button>`).join("")}
    </div>
    <div style="display:flex;flex-wrap:wrap;gap:4px;justify-content:center;margin-bottom:10px;">
      <button type="button" class="btn btn-xs ${!_selectedPlanet ? "btn-brown" : "btn-outline"}" onclick="window.AstrolabeSbcSoft._selectPlanet('')">All Planets</button>
      ${st.transit.planets.map((p) => `<button type="button" class="btn btn-xs" style="background:${_selectedPlanet === p.name ? p.color : "#fff"};color:${_selectedPlanet === p.name ? "#fff" : p.color};border:1.5px solid ${p.color};" onclick="window.AstrolabeSbcSoft._selectPlanet('${p.name}')">${p.abbr}${p.isRetro && p.name !== "Rahu" && p.name !== "Ketu" ? "℞" : ""} (${p.nature === "benefic" ? "+" : "−"})</button>`).join("")}
    </div>
    <div class="sbc-board-wrap">
      <div class="sbc-grid">${cellsHtml}</div>
      <svg class="sbc-ray-svg" viewBox="0 0 100 100" preserveAspectRatio="none">${linesSvg}</svg>
    </div>
    <div style="margin-top:10px;">${inspector}</div>`;
  }

  function renderSubView(st) {
    if (_subTab === "chakra") return renderChakraHtml(st);

    if (_subTab === "sensitive") {
      return `<div class="sbc-card">
        <h4>🎯 16 Sensitive Nakshatras &amp; Tara Bala Vedha Analysis (from Janma: ${st.natal.janmaNakName})</h4>
        <div class="sbc-tbl-wrap"><table class="sbc-tbl">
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
      return `<div class="sbc-card">
        <h4>📋 Planet-by-Planet Exact Vedha Table (${esc(_cfg.transitDate)} ${esc(_cfg.transitTime)})</h4>
        <div class="sbc-tbl-wrap"><table class="sbc-tbl">
          <thead><tr><th>Planet</th><th>Transit Nakshatra</th><th>Sign</th><th>Motion / Nature</th><th>Front (Sammukha)</th><th>Left (Vama)</th><th>Right (Dakshina)</th></tr></thead>
          <tbody>
            ${st.transit.planets.map((p) => `<tr>
              <td><strong style="color:${p.color};">${p.name}</strong></td>
              <td><strong>${p.nakName}</strong> (${NAK28[p.nakIdx].hi})</td>
              <td>${ZOD_SHORT[p.signIdx]}</td>
              <td>${p.isRetro && p.name !== "Rahu" && p.name !== "Ketu" ? "℞ Retro" : "Direct"} · <strong style="color:${p.nature === "benefic" ? "#15803d" : "#b91c1c"};">${p.nature}</strong></td>
              <td style="font-size:0.73rem;">${fmtTargets(p.rays.front)}</td>
              <td style="font-size:0.73rem;">${fmtTargets(p.rays.left)}</td>
              <td style="font-size:0.73rem;">${fmtTargets(p.rays.right)}</td>
            </tr>`).join("")}
          </tbody>
        </table></div>
      </div>`;
    }

    if (_subTab === "namecheck") {
      const checkStr = _customNameCheck || _cfg.name;
      const cell = findAksharaCell(checkStr);
      const hits = cell ? (st.incoming[`${cell.r},${cell.c}`] || []) : [];
      const bCount = hits.filter((h) => h.nature === "benefic").length;
      const mCount = hits.filter((h) => h.nature === "malefic").length;
      return `<div class="sbc-card">
        <h4>👤 Personal Name, Business Brand &amp; City Akshara (First Sound) Vedha Checker</h4>
        <div style="display:flex;gap:8px;flex-wrap:wrap;margin-bottom:10px;">
          <input id="sbcNameCheckInput" value="${esc(checkStr)}" placeholder="Type any name, brand, or city..." style="flex:1;min-width:200px;padding:8px 10px;border:1.5px solid #a7d5c3;border-radius:8px;font-weight:700;" />
          <button type="button" class="btn btn-sm btn-green" onclick="window.AstrolabeSbcSoft._runNameCheck()">Check Sound Vedha</button>
        </div>
        <div style="background:${bCount >= mCount ? "#f0fdf4" : "#fef2f2"};border:2px solid ${bCount >= mCount ? "#16a34a" : "#dc2626"};border-radius:12px;padding:12px;">
          <div style="font-size:1rem;font-weight:900;color:#26160e;">"${esc(checkStr)}" → Mapped to Cell: <span style="color:#065f46;">${esc(cell?.label || "—")} (${esc(cell?.hi || "")})</span> [${cell?.type?.toUpperCase()}]</div>
          <div style="font-size:0.84rem;margin-top:6px;">
            <strong>Benefic Vedhas (${bCount}):</strong> ${hits.filter((h) => h.nature === "benefic").map((h) => `${h.planet} (${h.dir})`).join(", ") || "None"}<br/>
            <strong>Malefic Vedhas (${mCount}):</strong> ${hits.filter((h) => h.nature === "malefic").map((h) => `${h.planet} (${h.dir})`).join(", ") || "None"}
          </div>
          <div style="margin-top:8px;font-weight:800;color:${bCount >= mCount ? "#166534" : "#991b1b"};">
            ${bCount > mCount ? "✓ Auspicious Support — Good time for branding, launches & key agreements!" :
              mCount > bCount ? "⚠ Caution — Active malefic Vedha on starting sound. Avoid risky commitments or perform remedies." :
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
      return `<div class="sbc-grid2">
        <div class="sbc-card">
          <h4>📊 Transit Life Domain Harmony (${esc(_cfg.transitDate)})</h4>
          <div style="text-align:center;font-size:2.1rem;font-weight:900;color:${dm.overall >= 60 ? "#166534" : dm.overall < 45 ? "#991b1b" : "#b45309"};margin-bottom:8px;">${dm.overall}% Overall</div>
          ${bar("Career & Status (Karma / Sadhaka / Abhisheka)", dm.career)}
          ${bar("Health & Vitality (Janma / Vainashika / Vadha)", dm.health)}
          ${bar("Wealth & Trade (Sampat / Samudayika / Mitra)", dm.wealth)}
          ${bar("Mind & Relationships (Adhana / Manasa / Sanghatika)", dm.mind)}
        </div>
        <div class="sbc-card">
          <h4>🙏 Active SBC Protection &amp; Remedies</h4>
          ${malPlanets.length ? malPlanets.map((pl) => `<div style="background:#fff7ed;border-left:4px solid ${PL_COLOR[pl]};padding:7px 9px;border-radius:6px;margin-bottom:6px;font-size:0.79rem;">
            <strong style="color:${PL_COLOR[pl]};">${pl} Vedha Remedy:</strong> ${esc(SBC_REMEDIES[pl])}
          </div>`).join("") : `<div style="background:#dcfce7;padding:10px;border-radius:8px;font-weight:800;color:#166534;">✓ No heavy malefic Vedha on your primary sensitive Nakshatras today!</div>`}
        </div>
      </div>`;
    }
    return "";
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
    _cfg.name = val("sbcName", _cfg.name);
    _cfg.birthDate = val("sbcBDate", _cfg.birthDate);
    _cfg.birthTime = val("sbcBTime", _cfg.birthTime);
    _cfg.city = val("sbcCity", _cfg.city);
    _cfg.tz = Number(val("sbcTz", _cfg.tz));
    _cfg.transitDate = val("sbcTDate", _cfg.transitDate);
    _cfg.transitTime = val("sbcTTime", _cfg.transitTime);
    _cfg.ayanamsha = val("sbcAyan", _cfg.ayanamsha);
    _cfg.includeAbhijit = val("sbcAbhijit", "1") === "1";
  }

  function render() {
    const host = document.getElementById(_hostId);
    if (!host) return;
    injectStyles();
    const st = computeSbcState(_cfg);
    _lastState = st;
    const entries = getMasterEntries();
    const presets = getPresets();
    const allCities = global.AstrolabeCities?.LIST || [];
    const cityOpts = allCities.map((c) => `<option value="${esc(c.label)}"></option>`).join("");

    host.innerHTML = `<div class="sbc-wrap">
      <div class="sbc-hdr">
        <div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:8px;">
          <div>
            <h3>☸ Sarva Bhadra Chakra (सर्वतोभद्र चक्र) — Live 9×9 Vedha Software</h3>
            <div style="font-size:0.78rem;color:#d1fae5;">28 Nakshatras (Abhijit) · 16 Swaras · 20 Aksharas · 12 Rashis · Live SVG Vedha Rays · Tara Bala · Name Sound Checker</div>
          </div>
          <div style="display:flex;gap:6px;flex-wrap:wrap;">
            <button type="button" class="btn btn-xs btn-gold" onclick="window.AstrolabeSbcSoft.savePreset()">💾 Save Profile</button>
            <button type="button" class="btn btn-xs btn-brown" onclick="window.AstrolabeSbcSoft.printReport()">🖨 Print A4 PDF</button>
          </div>
        </div>
      </div>

      <div style="display:flex;gap:8px;flex-wrap:wrap;align-items:center;background:#fffbf5;border:1px solid #d6c5b3;border-radius:10px;padding:7px 10px;">
        <strong style="font-size:0.76rem;color:#065f46;">Quick Transit Stepper:</strong>
        <button type="button" class="btn btn-xs btn-outline" onclick="window.AstrolabeSbcSoft._shift(-30)">−1M</button>
        <button type="button" class="btn btn-xs btn-outline" onclick="window.AstrolabeSbcSoft._shift(-7)">−7D</button>
        <button type="button" class="btn btn-xs btn-outline" onclick="window.AstrolabeSbcSoft._shift(-1)">−1D</button>
        <button type="button" class="btn btn-xs btn-green" onclick="window.AstrolabeSbcSoft.setTransitNow()">Today Live</button>
        <button type="button" class="btn btn-xs btn-outline" onclick="window.AstrolabeSbcSoft._shift(1)">+1D</button>
        <button type="button" class="btn btn-xs btn-outline" onclick="window.AstrolabeSbcSoft._shift(7)">+7D</button>
        <button type="button" class="btn btn-xs btn-outline" onclick="window.AstrolabeSbcSoft._shift(30)">+1M</button>
        ${entries.length ? `<select id="sbcImportMaster" style="padding:4px 8px;border:1.5px solid #a7d5c3;border-radius:7px;font-size:0.75rem;max-width:210px;">
          <option value="">📥 Load Client from Master DB...</option>
          ${entries.slice(0, 60).map((e, i) => `<option value="${i}">${esc(e.personName || "Client")} (${esc(e.birthDate || "—")})</option>`).join("")}
        </select>` : ""}
        ${presets.length ? `<select id="sbcLoadPreset" style="padding:4px 8px;border:1.5px solid #a7d5c3;border-radius:7px;font-size:0.75rem;max-width:185px;">
          <option value="">📂 Saved (${presets.length})</option>
          ${presets.map((p, i) => `<option value="${i}">${esc(p.name)} (${p.birthDate})</option>`).join("")}
        </select>` : ""}
      </div>

      <div class="sbc-form">
        <div class="sbc-fld"><label>Native / Brand Name</label><input id="sbcName" value="${esc(_cfg.name)}" /></div>
        <div class="sbc-fld"><label>Birth Date</label><input id="sbcBDate" type="date" value="${esc(_cfg.birthDate)}" /></div>
        <div class="sbc-fld"><label>Birth Time</label><input id="sbcBTime" type="time" value="${esc(_cfg.birthTime)}" /></div>
        <div class="sbc-fld sbc-city-wrap"><label>City (${allCities.length} India &amp; World Cities)</label><input id="sbcCity" list="sbcCityList" autocomplete="off" value="${esc(_cfg.city)}" placeholder="Search any city..." /><datalist id="sbcCityList">${cityOpts}</datalist><div id="sbcCityDd" class="sbc-city-dd"></div></div>
        <div class="sbc-fld"><label>TZ Min (IST=330)</label><input id="sbcTz" type="number" value="${esc(_cfg.tz)}" /></div>
        <div class="sbc-fld"><label>Transit Date</label><input id="sbcTDate" type="date" value="${esc(_cfg.transitDate)}" /></div>
        <div class="sbc-fld"><label>Transit Time</label><input id="sbcTTime" type="time" value="${esc(_cfg.transitTime)}" /></div>
        <div class="sbc-fld"><label>Ayanamsha</label><select id="sbcAyan">
          <option value="lahiri" ${_cfg.ayanamsha === "lahiri" ? "selected" : ""}>Lahiri</option>
          <option value="kp_new" ${_cfg.ayanamsha === "kp_new" ? "selected" : ""}>KP New</option>
          <option value="raman" ${_cfg.ayanamsha === "raman" ? "selected" : ""}>B.V. Raman</option>
        </select></div>
        <div class="sbc-fld"><label>Nakshatra Mode</label><select id="sbcAbhijit">
          <option value="1" ${_cfg.includeAbhijit ? "selected" : ""}>28 Nakshatra (Abhijit)</option>
          <option value="0" ${!_cfg.includeAbhijit ? "selected" : ""}>27 Nakshatra</option>
        </select></div>
        <div class="sbc-fld" style="justify-content:flex-end;">
          <button type="button" class="btn btn-sm btn-green" onclick="window.AstrolabeSbcSoft.calculate()">☸ Compute SBC Chakra</button>
        </div>
      </div>

      <div style="display:flex;flex-wrap:wrap;gap:8px;font-size:0.78rem;background:#eefcf6;border:1.5px solid #10b981;border-radius:10px;padding:7px 12px;font-weight:700;color:#065f46;">
        <span>🌟 Janma Nakshatra: <strong>${st.natal.janmaNakName}</strong></span>
        <span>· Janma Rashi: <strong>${st.natal.janmaRashiName}</strong></span>
        <span>· Name Sound: <strong>${esc(st.natal.nameCell?.label || "—")} (${esc(st.natal.nameCell?.hi || "")})</strong></span>
        <span>· Birth Tithi: <strong>${st.natal.janmaTithi.group.key} (#${st.natal.janmaTithi.tithiNum})</strong></span>
        <span>· Transit Day: <strong>${st.transit.varaName} · ${st.transit.tTithi.paksha} #${st.transit.tTithi.tithiNum}</strong></span>
        <span>· Harmony: <strong>${st.domains.overall}%</strong></span>
      </div>

      <div class="sbc-subtabs">
        ${[
          ["chakra","☸ Live 9×9 Chakra & Rays"],
          ["sensitive","🎯 16 Sensitive Points & Tara"],
          ["table","📋 Planet Vedha Table"],
          ["namecheck","👤 Name / Sound Checker"],
          ["forecast","📊 Forecast & Remedies"]
        ].map(([id, lbl]) => `<button type="button" class="sbc-stab ${_subTab === id ? "active" : ""}" onclick="window.AstrolabeSbcSoft._setSubTab('${id}')">${lbl}</button>`).join("")}
      </div>

      <div>${renderSubView(st)}</div>
    </div>`;

    const imp = document.getElementById("sbcImportMaster");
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
    const lp = document.getElementById("sbcLoadPreset");
    if (lp) lp.onchange = (e) => {
      const idx = Number(e.target.value);
      if (isNaN(idx) || e.target.value === "") return;
      if (presets[idx]) { _cfg = Object.assign({}, _cfg, presets[idx]); render(); }
    };
    const cityIn = document.getElementById("sbcCity");
    const cityDd = document.getElementById("sbcCityDd");
    const applyCityHit = (hit) => {
      if (!hit) return;
      _cfg.city = hit.label;
      _cfg.lat = hit.lat;
      _cfg.lon = hit.lon;
      _cfg.tz = hit.tz;
      if (cityIn) cityIn.value = hit.label;
      const tzEl = document.getElementById("sbcTz");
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
        cityDd.innerHTML = shown.map((c, idx) => `<button type="button" class="sbc-city-opt" data-idx="${idx}"><span>${esc(c.label)}</span><small>${global.AstrolabeCities?.formatTz ? global.AstrolabeCities.formatTz(c.tz) : "TZ " + c.tz}</small></button>`).join("")
          + (matches.length > shown.length ? `<div style="padding:6px 10px;font-size:0.72rem;color:#065f46;background:#f0fdf4;text-align:center;font-weight:700;">Showing top ${shown.length} of ${matches.length} — keep typing to narrow down.</div>` : "");
        cityDd.querySelectorAll(".sbc-city-opt").forEach((btn) => {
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
  }

  function printReport() {
    const st = _lastState || computeSbcState(_cfg);
    const w = window.open("", "_blank", "width=980,height=780");
    if (!w) { alert("Please allow popups to print the SBC Report."); return; }
    w.document.write(`<!DOCTYPE html><html><head><meta charset="utf-8"><title>SBC Report - ${esc(_cfg.name)}</title>
      <style>body{font-family:Segoe UI,Arial,sans-serif;padding:18px;color:#1e293b;font-size:12px;}
      h1{margin:0;color:#064e3b;} h2{margin:12px 0 6px;font-size:14px;border-bottom:2px solid #10b981;}
      table{width:100%;border-collapse:collapse;font-size:11px;margin-bottom:10px;}
      th{background:#064e3b;color:#ffd54f;padding:5px;text-align:left;} td{padding:4px;border:1px solid #cbd5e1;}
      @media print{button{display:none;}}</style></head><body>
      <button onclick="window.print()" style="float:right;padding:8px 14px;font-weight:bold;">🖨 Print / Save PDF</button>
      <h1>Astrolab△E — Sarva Bhadra Chakra Report</h1>
      <div><strong>Native:</strong> ${esc(_cfg.name)} | <strong>DOB:</strong> ${esc(_cfg.birthDate)} ${esc(_cfg.birthTime)} | <strong>Transit:</strong> ${esc(_cfg.transitDate)} ${esc(_cfg.transitTime)}</div>
      <div><strong>Janma Nakshatra:</strong> ${st.natal.janmaNakName} | <strong>Janma Rashi:</strong> ${st.natal.janmaRashiName} | <strong>Harmony:</strong> ${st.domains.overall}% (Career ${st.domains.career}%, Health ${st.domains.health}%, Wealth ${st.domains.wealth}%, Mind ${st.domains.mind}%)</div>
      <h2>16 Sensitive Points Vedha Analysis</h2>
      <table><tr><th>#</th><th>Point</th><th>Nakshatra</th><th>Benefic</th><th>Malefic</th><th>Score</th></tr>
      ${st.sensitiveNaks.map((s) => `<tr><td>${s.offset}</td><td>${esc(s.name)}</td><td>${esc(s.nakName)}</td><td>${s.hits.filter((h) => h.nature === "benefic").map((h) => h.abbr).join(",") || "—"}</td><td>${s.hits.filter((h) => h.nature === "malefic").map((h) => h.abbr).join(",") || "—"}</td><td>${s.score}%</td></tr>`).join("")}</table>
      <h2>Planet-by-Planet Vedha Summary</h2>
      <table><tr><th>Planet</th><th>Nakshatra</th><th>Motion/Nature</th><th>Front</th><th>Left</th><th>Right</th></tr>
      ${st.transit.planets.map((p) => {
        const ft = (a) => a.filter((h) => h.cell.type === "nak" || h.cell.type === "rashi").map((h) => h.cell.full || h.cell.label).join(", ") || "—";
        return `<tr><td>${p.name}</td><td>${p.nakName}</td><td>${p.isRetro && p.name !== "Rahu" && p.name !== "Ketu" ? "Retro" : "Direct"} / ${p.nature}</td><td>${ft(p.rays.front)}</td><td>${ft(p.rays.left)}</td><td>${ft(p.rays.right)}</td></tr>`;
      }).join("")}</table>
      </body></html>`);
    w.document.close();
  }

  global.AstrolabeSbcSoft = {
    mount(hostId) { _hostId = hostId; render(); },
    calculate() { readInputs(); render(); },
    setTransitNow() { _cfg.transitDate = todayStr(); _cfg.transitTime = nowTimeStr(); render(); },
    savePreset() {
      readInputs();
      const list = getPresets();
      list.unshift(Object.assign({}, _cfg, { savedAt: Date.now() }));
      savePresets(list);
      render();
      if (typeof global.toast === "function") global.toast("✓ Saved SBC Profile preset!");
    },
    printReport,
    _setSubTab(t) { readInputs(); _subTab = t; render(); },
    _setRayMode(m) { _rayMode = m; render(); },
    _selectPlanet(p) { _selectedPlanet = (_selectedPlanet === p ? "" : p); _selectedCell = null; render(); },
    _clickCell(r, c) { _selectedCell = { r, c }; _selectedPlanet = ""; render(); },
    _shift: shiftTransitDays,
    _runNameCheck() { const el = document.getElementById("sbcNameCheckInput"); _customNameCheck = el ? el.value : ""; render(); },
    computeSbcState,
    SBC_GRID
  };
})(typeof window !== "undefined" ? window : globalThis);
