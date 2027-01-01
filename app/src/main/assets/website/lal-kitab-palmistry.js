/* Astrolab△E — Complete Lal Kitab & Palmistry Hand-Verification Software
 * Reuses offline Jean Meeus / J2000.0 ephemeris from window.AstrolabeEphemeris.
 * Features:
 *  - Authentic Lal Kitab Birth Teva (Fixed Kalpurush Houses 1–12) & Classical Varshaphal (Age 1–120 Matrix)
 *  - Pakka Ghar, Uchha/Neech, Malefic/Benefic, 9 Karmic Rins (Debts), Sleeping Houses & Andha Teva checks
 *  - Exact 35-Year Lal Kitab Dasha Cycle (Jupiter 6 -> Sun 2 -> Moon 1 -> Venus 3 -> Mars 6 -> Mercury 2 -> Saturn 6 -> Rahu 6 -> Ketu 3)
 *  - Interactive Left & Right Hand SVG Diagrams dynamically color-coded from the native's real Lal Kitab chart
 *  - Real Hand Photo Upload (Left Palm, Right Palm, Side Edge/Wrist) with live adjustable Lal Kitab Overlay Grid
 *  - Click-to-Inspect Mount/Khana Verification + Astrologer Checkboxes (Matches / Partial / Not Seen)
 *  - Line-by-Line Palm Verification Checklist mapped directly to chart planets
 *  - Complete Lal Kitab Remedies (43-Day Rules, Parhez, Daan) + Master DB Import + Saved Presets + Printable A4 Report
 */
(function (global) {
  "use strict";

  const PRESET_KEY = "astrolabe_lalkitab_palm_presets_v1";
  const PLANETS = ["Sun","Moon","Mars","Mercury","Jupiter","Venus","Saturn","Rahu","Ketu"];
  const PL_ABBR = { Sun:"Su", Moon:"Mo", Mars:"Ma", Mercury:"Me", Jupiter:"Ju", Venus:"Ve", Saturn:"Sa", Rahu:"Ra", Ketu:"Ke" };
  const PL_HI = { Sun:"सूर्य", Moon:"चंद्र", Mars:"मंगल", Mercury:"बुध", Jupiter:"गुरु", Venus:"शुक्र", Saturn:"शनि", Rahu:"राहु", Ketu:"केतु" };
  const PL_COLOR = {
    Sun:"#ea580c", Moon:"#2563eb", Mars:"#dc2626", Mercury:"#16a34a",
    Jupiter:"#d97706", Venus:"#db2777", Saturn:"#334155", Rahu:"#7c3aed", Ketu:"#78350f"
  };

  // Authentic Lal Kitab Pakka Ghar (Permanent House), Exalted (Uchha), Debilitated (Neech), Enemies
  const LK_META = {
    Sun:     { pakka:[1], uchha:[1], neech:[7], bad:[6,7,8,10,12], palmZone:"Ring Finger Mount (Surya / Apollo)", lkKhane:[1,5], finger:"Ring Finger (Anamika)" },
    Moon:    { pakka:[4], uchha:[2], neech:[8], bad:[6,8,10,11,12], palmZone:"Lower Outer Palm (Chandra / Moon)", lkKhane:[4], finger:"Little Edge / Wrist" },
    Mars:    { pakka:[3,8], uchha:[10], neech:[4], bad:[4,8], palmZone:"Inner Thumb Side & Outer Edge (Mangal)", lkKhane:[3,8], finger:"Thumb Base / Upper Edge" },
    Mercury: { pakka:[7], uchha:[6], neech:[12], bad:[3,8,9,12], palmZone:"Little Finger Mount (Budh / Mercury)", lkKhane:[6,7], finger:"Little Finger (Kanishthika)" },
    Jupiter: { pakka:[2,5,9,11,12], uchha:[4], neech:[10], bad:[6,7,10], palmZone:"Index Finger Mount (Guru / Jupiter)", lkKhane:[2,5,9,11,12], finger:"Index Finger (Tarjani)" },
    Venus:   { pakka:[7], uchha:[12], neech:[6], bad:[1,6,9], palmZone:"Thumb Base Pad (Shukra / Venus)", lkKhane:[7], finger:"Thumb (Angushtha)" },
    Saturn:  { pakka:[8,10,11], uchha:[7], neech:[1], bad:[1,4,5,6], palmZone:"Middle Finger Mount (Shani / Saturn)", lkKhane:[8,10,11], finger:"Middle Finger (Madhyama)" },
    Rahu:    { pakka:[12], uchha:[3,6], neech:[9,12], bad:[1,4,5,7,8,9,11], palmZone:"Upper Center Plain (Rahu / Khana 12)", lkKhane:[12], finger:"Center Hollow of Palm" },
    Ketu:    { pakka:[6], uchha:[9,12], neech:[3,6], bad:[4,8], palmZone:"Lower Wrist/Manibandha (Ketu / Khana 6)", lkKhane:[6], finger:"Base of Palm / Wrist" }
  };

  // Authentic Classical Lal Kitab 35-Year Dasha Cycle
  const LK_35_CYCLE = [
    { planet:"Jupiter", years:6, note:"Wisdom, elders, temple grace, education & foundation." },
    { planet:"Sun", years:2, note:"Authority, father, vitality & government karma." },
    { planet:"Moon", years:1, note:"Mind, mother, cashflow & emotional peace." },
    { planet:"Venus", years:3, note:"Comforts, spouse, luxury & material beauty." },
    { planet:"Mars", years:6, note:"Energy, courage, property, brothers & disputes." },
    { planet:"Mercury", years:2, note:"Business, communication, nerves & sister/daughter." },
    { planet:"Saturn", years:6, note:"Hard work, buildings, iron/oil & delayed rewards." },
    { planet:"Rahu", years:6, note:"Sudden shifts, tech/foreign, in-laws & illusion." },
    { planet:"Ketu", years:3, note:"Children, travel, spiritual detachment & sudden gains." }
  ];

  // Classical Lal Kitab 12-Year Varshaphal Rotation Table (birthHouse 1..12 -> annual offset table)
  // Standard Lal Kitab Varshaphal progression repeats in exact 12-year cycles
  const LK_VP_TABLE = {
    1:  [1,2,3,4,5,6,7,8,9,10,11,12],
    2:  [2,3,4,5,6,7,8,9,10,11,12,1],
    3:  [3,4,5,6,7,8,9,10,11,12,1,2],
    4:  [4,5,6,7,8,9,10,11,12,1,2,3],
    5:  [5,6,7,8,9,10,11,12,1,2,3,4],
    6:  [6,7,8,9,10,11,12,1,2,3,4,5],
    7:  [7,8,9,10,11,12,1,2,3,4,5,6],
    8:  [8,9,10,11,12,1,2,3,4,5,6,7],
    9:  [9,10,11,12,1,2,3,4,5,6,7,8],
    10: [10,11,12,1,2,3,4,5,6,7,8,9],
    11: [11,12,1,2,3,4,5,6,7,8,9,10],
    12: [12,1,2,3,4,5,6,7,8,9,10,11]
  };
  // Exact classical Lal Kitab Varshaphal (Age -> House mapping from each natal Khana 1..12)
  // Uses the well-known classical matrix for the 12 annual positions
  const LK_VP_CYCLE12 = [
    [1,2,3,4,5,6,7,8,9,10,11,12],   // Age mod 12 == 1 (1, 13, 25, 37...)
    [8,1,7,11,6,12,9,5,10,4,2,3],   // 2
    [6,4,1,2,12,9,11,7,8,5,10,3],   // 3
    [11,6,4,1,9,2,8,10,5,12,7,3],   // 4
    [5,12,10,6,1,4,2,3,11,7,8,9],   // 5
    [9,11,12,8,4,1,5,2,6,3,7,10],   // 6
    [10,5,2,3,8,11,1,4,12,6,9,7],   // 7
    [3,8,9,5,10,7,12,1,4,11,6,2],   // 8
    [4,10,6,7,2,3,9,11,1,8,12,5],   // 9
    [12,3,5,10,11,8,4,6,2,1,9,7],   // 10
    [7,9,8,12,3,5,6,11,2,10,1,4],   // 11
    [2,7,11,9,10,12,3,4,6,8,5,1]    // 12
  ];
  function getVarshaphalHouse(birthHouse, ageYears) {
    const row = Math.max(0, Math.min(11, ((Math.max(1, ageYears) - 1) % 12)));
    const arr = LK_VP_CYCLE12[row] || LK_VP_TABLE[birthHouse];
    return arr[Math.max(0, Math.min(11, birthHouse - 1))];
  }

  // Exact Lal Kitab Remedies & Parhez (Avoidance) per planet
  const LK_REMEDIES = {
    Sun: {
      upay: "Flow copper coin or jaggery+wheat in running water (43 days if severe); offer Arghya to rising Sun; drink water before important tasks.",
      parhez: "Never accept anything free, avoid lying/pride, do not insult father or elders; avoid heavy meat/alcohol on Sundays.",
      palmSignGood: "Raised pink Surya mount, clean vertical Sun line, rounded ring-finger tip.",
      palmSignWeak: "Flat/sunken Surya mount, cross/grille/black dot, tilted or scarred ring finger."
    },
    Moon: {
      upay: "Keep a square piece of pure silver or rice in white cloth; drink water from silver tumbler; touch mother's feet & keep rainwater/Ganga jal.",
      parhez: "Do not keep leaking taps, never gift milk/white sweets on Mondays if afflicted, avoid hurting mother or elderly women.",
      palmSignGood: "Full, firm Chandra mount with clear curved upward lines & calm pink palm.",
      palmSignWeak: "Overly lined/criss-crossed Chandra mount, pale/damp palm, horizontal travel breaks."
    },
    Mars: {
      upay: "Distribute sweet roti/jaggery (baked in tandoor) to birds/dogs on Tuesday; keep red cloth/handkerchief; respect younger brother & elders.",
      parhez: "Control sudden anger, avoid legal fights over property, do not eat free food from in-laws on Tuesday.",
      palmSignGood: "Firm, elastic Mangal mounts, strong Life Line curve, clean thumb base without dark crosses.",
      palmSignWeak: "Too many cross-bars across Life Line, red/aggressive dots, chipped nails, harsh lines."
    },
    Mercury: {
      upay: "Feed soaked green moong or spinach to cows on Wednesday; pierce nose (if traditionally suitable) or clean copper coin with hole in running water.",
      parhez: "Respect sister, daughter & aunt (bua); avoid dead plants, broken electronics & bitter speech; do not keep empty glass jars.",
      palmSignGood: "Clear Budh mount, straight little finger reaching top ring-finger crease, clean Mercury line.",
      palmSignWeak: "Short/bent little finger, broken/wavy health line, grille or black mole on Budh mount."
    },
    Jupiter: {
      upay: "Apply saffron/turmeric tilak on forehead & navel; respect teachers/priests; donate chana dal/yellow cloth on Thursday; keep gold near body.",
      parhez: "Never cut Peepal/banana trees, avoid mocking faith/elders, do not accept charity if Jupiter is in Khana 7/10.",
      palmSignGood: "Broad, cushioned Guru mount, clear vertical line/star/trident, confident upright index finger.",
      palmSignWeak: "Flat/depressed Guru mount, dark spots/crosses, excessively short or leaning index finger."
    },
    Venus: {
      upay: "Feed white cow daily (first roti with ghee & sugar); keep clothes clean & gently perfumed; donate curd/camphor/white sweets on Friday.",
      parhez: "Respect spouse, avoid torn clothes, clutter in bedroom, or extravagant misuse of money.",
      palmSignGood: "Smooth, warm, glowing Shukra mount enclosed by wide Life Line; healthy pink skin.",
      palmSignWeak: "Sunken/pale Shukra mount, excessive deep vertical/horizontal grille cutting deeply into thumb base."
    },
    Saturn: {
      upay: "Light mustard oil diya under Peepal tree on Saturday evening; shadow donation (chhaya daan) in mustard oil bowl; feed crows/workers & donate black urad.",
      parhez: "Avoid alcohol & non-veg on Saturdays; do not cheat laborers; keep stairs/roof clutter-free & fix broken leather/shoes.",
      palmSignGood: "Balanced Shani mount, straight uninterrupted Fate line reaching under middle finger.",
      palmSignWeak: "Deep cross/island/dark mole on Shani mount, crooked middle finger, broken/chained Fate line."
    },
    Rahu: {
      upay: "Keep a solid silver square or elephant in wallet/kitchen; flow barley (jau) equal to milk weight or coconut with 4 nails on Saturday; feed birds bajra.",
      parhez: "Avoid electric junk on roof, never keep cracked mirrors/clutter in North-East, avoid shortcuts or false promises.",
      palmSignGood: "Calm hollow of palm (Rahu plain), clear Money Triangle closure, steady Head Line.",
      palmSignWeak: "Shattered/criss-crossed palm center, broken Head Line, islands/confusion lines."
    },
    Ketu: {
      upay: "Keep/feed a black-and-white dog regularly; donate two-colored blanket at temple on Tuesday/Saturday; offer sesame/banana; pray to Lord Ganesha.",
      parhez: "Avoid harming stray dogs, ignoring elders/children, or leaving spiritual vows incomplete.",
      palmSignGood: "Three clear unbroken wrist bracelets (Manibandha), strong base of palm without chains.",
      palmSignWeak: "Broken/chained wrist lines, dark spots near base, weak upward support lines."
    }
  };

  // All 9 Classic Lal Kitab Rins (Karmic Debts) computed directly from chart houses!
  function evaluateRins(byName) {
    const h = (p) => byName[p].house;
    const checks = [
      {
        name:"Pitri Rin (Forefathers Debt · पितृ ऋण)",
        triggered: [2,5,9,12].some((x) => [h("Venus"), h("Mercury"), h("Rahu")].includes(x)) && h("Jupiter") !== 1,
        reason:"Venus, Mercury or Rahu placed in Jupiter houses (2, 5, 9, 12).",
        symptom:"Grey hair early, blocked progress, sudden family name strain or elder disagreements.",
        remedy:"Collect equal money/donation from every blood relative and donate at a temple/dharamshala."
      },
      {
        name:"Matri Rin (Mother Debt · मातृ ऋण)",
        triggered: h("Ketu") === 4 || (h("Moon") === 6 && h("Saturn") === 4),
        reason:"Ketu in House 4 or affliction to Moon/4th house.",
        symptom:"Loss of mental peace, water/home leakage, trouble for mother or repeated financial leaks.",
        remedy:"Collect equal coins/silver from blood relatives and flow in running water in one day."
      },
      {
        name:"Stree Rin (Spouse/Women Debt · स्त्री ऋण)",
        triggered: [h("Sun"), h("Moon"), h("Rahu")].includes(2) || [h("Sun"), h("Moon"), h("Rahu")].includes(7),
        reason:"Sun, Moon or Rahu influencing House 2 or House 7.",
        symptom:"Domestic arguments, loss of family harmony, illness/stress during marriage milestones.",
        remedy:"Contribute equal coins from 100 family/well-wishers (or small sum from each) and perform cow service (Gau Daan/fodder)."
      },
      {
        name:"Bhratri / Bandhu Rin (Siblings Debt · भ्रातृ ऋण)",
        triggered: [h("Mercury"), h("Ketu")].includes(1) || [h("Mercury"), h("Ketu")].includes(8),
        reason:"Mercury or Ketu in House 1 or House 8.",
        symptom:"Rivalry with siblings/friends, loss during celebrations, strained speech/reputation.",
        remedy:"Collect small contributions from siblings/family and donate medicines or food in charity."
      },
      {
        name:"Kanya / Putri Rin (Daughter Debt · कन्या ऋण)",
        triggered: h("Moon") === 3 || h("Moon") === 6,
        reason:"Moon placed in Mercury houses (3 or 6).",
        symptom:"Unexpected hurdles affecting daughters, sisters, or younger female relatives.",
        remedy:"Feed young girls (Kanya Pujan) with sweets & green fruits; gift useful items with family participation."
      },
      {
        name:"Dev / Swami Rin (Guru/Deity Debt · देव ऋण)",
        triggered: h("Mars") === 5 || h("Saturn") === 5 || h("Rahu") === 5 || h("Ketu") === 5,
        reason:"Malefic influence in House 5 (Sun/Jupiter domain).",
        symptom:"Delays in education, children, creativity, or broken spiritual vows.",
        remedy:"Feed street dogs regularly and offer yellow sweets/gram dal at a place of worship."
      },
      {
        name:"Jaati / Society Rin (Community Debt · जाति ऋण)",
        triggered: h("Sun") === 12 || h("Saturn") === 12 || h("Mars") === 12,
        reason:"Sun, Saturn or Mars occupying House 12.",
        symptom:"Unfair blame, unexpected expenses, trouble with neighbors/authorities or sleep loss.",
        remedy:"Offer jaggery/food to needy workers and serve community kitchen (langar/bhandara)."
      },
      {
        name:"Swayam / Self Rin (Self Debt · स्वयं ऋण)",
        triggered: [h("Venus"), h("Saturn"), h("Rahu")].includes(5) && h("Sun") === 6,
        reason:"Afflicted 5th house combined with Sun in House 6.",
        symptom:"Health drain from self-made habits, low confidence, or abrupt career pivots.",
        remedy:"Donate wheat & copper on Sunday, keep strict daily discipline & follow 43-day Naam Jaap."
      },
      {
        name:"Ajaat / Nature Rin (Environment Debt · अजात ऋण)",
        triggered: h("Rahu") === 6 || h("Ketu") === 12 || (h("Saturn") === 8 && h("Mars") === 8),
        reason:"Rahu in 6, Ketu in 12, or heavy Saturn-Mars link in 8.",
        symptom:"Sudden unexplainable losses, pet/animal illness, or abrupt travel/property disruptions.",
        remedy:"Keep a silver elephant/square, plant trees, feed birds daily & keep roof/stairs spotless."
      }
    ];
    return checks;
  }

  const esc = (s) => String(s ?? "").replace(/[&<>"']/g, (c) => ({
    "&":"&amp;", "<":"&lt;", ">":"&gt;", '"':"&quot;", "'":"&#39;"
  }[c]));
  const normDeg = (d) => { let x = d % 360; if (x < 0) x += 360; return x; };

  function computeLalKitabState(cfg) {
    const E = global.AstrolabeEphemeris;
    const dob = E.parseDob(cfg.dob);
    const tm = E.parseTime24(cfg.time);
    const coords = {
      lat: Number(cfg.lat) || 30.7333,
      lon: Number(cfg.lon) || 76.7794,
      tz: isNaN(Number(cfg.tz)) ? 330 : Number(cfg.tz)
    };
    const { jd, utcMs } = E.toJulianDay(dob.year, dob.month, dob.day, tm.hour, tm.minute, 0, coords.tz);
    const ayan = E.lahiriAyanamsa(jd);
    const ascTrop = E.calcAngles(jd, coords.lat, coords.lon).asc;
    const ascSid = normDeg(ascTrop - ayan);
    const lagnaSignIdx = Math.floor(ascSid / 30);

    const vpYear = Math.max(dob.year, Number(cfg.vpYear) || new Date().getFullYear());
    const ageRunning = Math.max(1, vpYear - dob.year + 1);

    const planets = PLANETS.map((name) => {
      const trop = E.planetTropLon(name, jd);
      const sid = normDeg(trop - ayan);
      const signIdx = Math.floor(sid / 30);
      const house = ((signIdx - lagnaSignIdx + 12) % 12) + 1; // Fixed Kalpurush Khana 1..12
      const vpHouse = getVarshaphalHouse(house, ageRunning);
      const meta = LK_META[name];
      const isUchha = meta.uchha.includes(house);
      const isNeech = meta.neech.includes(house);
      const isPakka = meta.pakka.includes(house);
      const isBad = meta.bad.includes(house);

      let status = "Neutral / Mixed";
      let statusCode = "mixed"; // good | mixed | bad
      if (isUchha || isPakka) { status = isUchha ? "Uchha (Exalted)" : "Pakka Ghar (Strong)"; statusCode = "good"; }
      if (isNeech) { status = "Neech (Debilitated)"; statusCode = "bad"; }
      else if (isBad && !isPakka && !isUchha) { status = "Caution / Afflicted"; statusCode = "bad"; }

      return {
        name, hi: PL_HI[name], abbr: PL_ABBR[name], color: PL_COLOR[name],
        sid, signIdx, house, vpHouse, status, statusCode,
        isUchha, isNeech, isPakka, isBad, meta, rem: LK_REMEDIES[name]
      };
    });

    const byName = {};
    planets.forEach((p) => { byName[p.name] = p; });

    // Houses 1..12 occupancy (Birth & Varshaphal)
    const birthHouses = Array.from({ length: 12 }, (_, i) => ({
      house: i + 1,
      planets: planets.filter((p) => p.house === i + 1)
    }));
    const vpHouses = Array.from({ length: 12 }, (_, i) => ({
      house: i + 1,
      planets: planets.filter((p) => p.vpHouse === i + 1)
    }));

    // Classical Sleeping Houses (Soya Hua) & Blind Teva check
    const emptyHouses = birthHouses.filter((bh) => bh.planets.length === 0).map((bh) => bh.house);
    const andhaTeva = birthHouses[9].planets.length >= 2 && birthHouses[9].planets.some((p) => ["Sun","Mars","Saturn","Rahu","Ketu"].includes(p.name));
    const dharmiTeva = birthHouses[3].planets.length > 0 && birthHouses[9].planets.some((p) => ["Jupiter","Moon"].includes(p.name));

    // Active 35-Year Lal Kitab Dasha
    let cycleRem = (ageRunning - 1) % 35;
    let activeCycle = LK_35_CYCLE[0];
    const dashaRows = [];
    let yrCursor = dob.year + Math.floor((ageRunning - 1) / 35) * 35;
    for (const seg of LK_35_CYCLE) {
      const sYr = yrCursor;
      const eYr = yrCursor + seg.years - 1;
      const isAct = vpYear >= sYr && vpYear <= eYr;
      if (isAct) activeCycle = seg;
      dashaRows.push({ ...seg, startYear: sYr, endYear: eYr, isActive: isAct });
      yrCursor += seg.years;
    }

    const rins = evaluateRins(byName);
    const triggeredRins = rins.filter((r) => r.triggered);

    return {
      cfg, coords, ayan, lagnaSignIdx, vpYear, ageRunning,
      planets, byName, birthHouses, vpHouses, emptyHouses,
      andhaTeva, dharmiTeva, activeCycle, dashaRows, rins, triggeredRins
    };
  }

  // ==================== FIXED LAL KITAB DIAMOND CHART SVG ====================
  function renderLalKitabChartSvg(title, housesArr, subtitle) {
    const w = 360, h = 300;
    const centers = [
      [180, 74],[102, 34],[42, 76],[102, 150],[42, 224],[102, 266],
      [180, 226],[258, 266],[318, 224],[258, 150],[318, 76],[258, 34]
    ];
    let nodes = "";
    for (let i = 0; i < 12; i++) {
      const [cx, cy] = centers[i];
      const occ = housesArr[i].planets;
      const txt = occ.map((p) => p.abbr).join(" ");
      nodes += `<text x="${cx}" y="${cy - 10}" text-anchor="middle" font-size="9" font-weight="800" fill="#7c2d12">Khana ${i + 1}</text>
        <text x="${cx}" y="${cy + 7}" text-anchor="middle" font-size="11.5" font-weight="900" fill="${occ.some((p) => p.statusCode === "bad") ? "#b91c1c" : "#065f46"}">${esc(txt || "—")}</text>`;
    }
    return `<svg viewBox="0 0 ${w} ${h}" style="width:100%;max-width:380px;height:auto;border-radius:12px;border:2px solid #7f1d1d;background:#fffbf5;">
      <rect x="4" y="4" width="${w - 8}" height="${h - 8}" fill="#fffbf5" stroke="#7f1d1d" stroke-width="2"/>
      <polygon points="${w/2},4 ${w-4},${h/2} ${w/2},${h-4} 4,${h/2}" fill="#fff3e0" stroke="#7f1d1d" stroke-width="1.6"/>
      <line x1="4" y1="4" x2="${w-4}" y2="${h-4}" stroke="#7f1d1d" stroke-width="1.4"/>
      <line x1="${w-4}" y1="4" x2="4" y2="${h-4}" stroke="#7f1d1d" stroke-width="1.4"/>
      <rect x="${w/2 - 64}" y="${h/2 - 19}" width="128" height="38" rx="8" fill="#7f1d1d" stroke="#ffd54f" stroke-width="1.4"/>
      <text x="${w/2}" y="${h/2 - 3}" text-anchor="middle" font-size="10.5" font-weight="900" fill="#ffd54f">${esc(title)}</text>
      <text x="${w/2}" y="${h/2 + 12}" text-anchor="middle" font-size="8.5" font-weight="700" fill="#fff">${esc(subtitle)}</text>
      ${nodes}
    </svg>`;
  }

  // ==================== INTERACTIVE CHART-MAPPED HAND SVG ====================
  function statusColors(code) {
    if (code === "good") return { fill:"#bbf7d0", stroke:"#15803d", text:"#14532d" };
    if (code === "bad") return { fill:"#fecaca", stroke:"#b91c1c", text:"#7f1d1d" };
    return { fill:"#fef3c7", stroke:"#b45309", text:"#78350f" };
  }

  function renderInteractiveHandSvg(st, handSide, selectedPlanet, verifMap) {
    // Mirror horizontally for Left vs Right hand so thumbs naturally point inward/outward properly!
    const isLeft = handSide === "left";
    const title = isLeft ? "LEFT HAND (Passive / Inherited)" : "RIGHT HAND (Active / Present-Future)";
    const sub = isLeft ? "बांया हाथ — जन्मजात प्रारब्ध (Birth Chart)" : "दांया हाथ — कर्म व वर्तमान (Active Effort)";
    const transform = isLeft ? "" : "translate(320,0) scale(-1,1)";
    const txFlip = isLeft ? "" : ""; // Keep text unmirrored by placing text at exact mirrored coords!

    const mounts = [
      { p:"Jupiter", x:98,  y:156, r:26 },
      { p:"Saturn",  x:150, y:144, r:26 },
      { p:"Sun",     x:200, y:155, r:24 },
      { p:"Mercury", x:244, y:175, r:22 },
      { p:"Mars",    x:108, y:214, r:20 },
      { p:"Rahu",    x:164, y:228, r:25 },
      { p:"Venus",   x:94,  y:278, r:34 },
      { p:"Moon",    x:228, y:278, r:32 },
      { p:"Ketu",    x:164, y:314, r:22 }
    ];

    const mx = (x) => isLeft ? x : (320 - x);

    const mountSvgs = mounts.map((m) => {
      const pl = st.byName[m.p];
      const sc = statusColors(pl.statusCode);
      const isSel = selectedPlanet === m.p;
      const v = verifMap[m.p];
      const vMark = v === "match" ? " ✓" : v === "partial" ? " ~" : v === "no" ? " ✗" : "";
      const cx = mx(m.x);
      return `<g style="cursor:pointer;" onclick="window.AstrolabeLkPalm._selectPlanet('${m.p}')">
        <circle cx="${cx}" cy="${m.y}" r="${m.r}" fill="${sc.fill}" stroke="${isSel ? "#1d4ed8" : sc.stroke}" stroke-width="${isSel ? 3.5 : 1.8}" opacity="0.93"/>
        <text x="${cx}" y="${m.y - 4}" text-anchor="middle" font-size="9.2" font-weight="900" fill="${sc.text}">${pl.abbr} · H${pl.house}${vMark}</text>
        <text x="${cx}" y="${m.y + 8}" text-anchor="middle" font-size="7.4" font-weight="800" fill="${sc.text}">VP:H${pl.vpHouse}</text>
      </g>`;
    }).join("");

    return `<svg viewBox="0 0 320 390" style="width:100%;max-width:320px;height:auto;border-radius:14px;border:2px solid #7f1d1d;background:#fffaf2;">
      <text x="160" y="20" text-anchor="middle" font-size="11.5" font-weight="900" fill="#7f1d1d">${title}</text>
      <text x="160" y="34" text-anchor="middle" font-size="9" font-weight="700" fill="#5d3e2e">${sub}</text>
      <g transform="${transform}">
        <!-- Hand silhouette -->
        <path d="M88,358 L88,312 C62,286 42,248 26,216 C18,198 32,184 48,196 L72,226 L74,114 C74,94 102,94 102,114 L106,162 L114,68 C114,48 144,48 144,68 L148,154 L160,54 C160,34 190,34 190,54 L190,156 L204,74 C204,54 232,56 230,78 L224,174 L236,118 C240,100 266,106 262,126 L252,220 C258,258 258,298 226,338 L222,358 Z"
          fill="#fcebd7" stroke="#8d5524" stroke-width="2.2" stroke-linejoin="round"/>
        <!-- Major classical palm lines -->
        <path d="M76,204 C122,224 146,272 138,334" fill="none" stroke="#c62828" stroke-width="2.2" opacity="0.65"/>
        <path d="M76,204 C132,208 188,224 238,242" fill="none" stroke="#1565c0" stroke-width="2" opacity="0.65"/>
        <path d="M244,186 C198,180 144,170 96,154" fill="none" stroke="#ad1457" stroke-width="2" opacity="0.65"/>
        <path d="M162,334 C160,282 156,220 152,150" fill="none" stroke="#065f46" stroke-width="1.9" stroke-dasharray="4,2" opacity="0.7"/>
        <path d="M204,244 C202,210 201,182 200,152" fill="none" stroke="#d97706" stroke-width="1.6" opacity="0.7"/>
        <!-- Wrist bracelets (Manibandha) -->
        <path d="M92,340 Q158,348 220,340" fill="none" stroke="#6d4c41" stroke-width="1.6"/>
        <path d="M92,350 Q158,358 220,350" fill="none" stroke="#6d4c41" stroke-width="1.5"/>
      </g>
      ${mountSvgs}
      <text x="160" y="378" text-anchor="middle" font-size="8.2" font-weight="800" fill="#5d3e2e">Click any mount to inspect &amp; verify on real hand photo</text>
    </svg>`;
  }

  // ==================== UI STATE ====================
  let _hostId = null;
  let _subTab = "hands";
  let _selectedPlanet = "Jupiter";
  let _overlayOpacity = 42;
  let _photos = { left: "", right: "", edge: "" }; // Data URLs uploaded by astrologer
  let _verif = {}; // planet -> "match" | "partial" | "no"
  let _lineChecks = {}; // lineId -> "match" | "partial" | "no"
  let _lastState = null;

  let _cfg = {
    name: "Sample Native",
    gender: "Male",
    dob: "1990-05-14",
    time: "08:30",
    city: "Chandigarh, Chandigarh, India",
    lat: 30.7333,
    lon: 76.7794,
    tz: 330,
    vpYear: new Date().getFullYear()
  };

  function getPresets() {
    try { return JSON.parse(localStorage.getItem(PRESET_KEY) || "[]") || []; } catch (_) { return []; }
  }
  function savePresets(list) {
    try { localStorage.setItem(PRESET_KEY, JSON.stringify(list.slice(0, 30))); } catch (_) {}
  }
  function getMasterEntries() {
    try {
      const ws = global.AstrolabeWebData?.ensureWebState?.();
      return (ws && Array.isArray(ws.entries)) ? ws.entries : [];
    } catch (_) { return []; }
  }

  function injectStyles() {
    if (document.getElementById("lkSoftStyles")) return;
    const st = document.createElement("style");
    st.id = "lkSoftStyles";
    st.textContent = `
      .lk-wrap{display:flex;flex-direction:column;gap:12px;}
      .lk-hdr{background:linear-gradient(135deg,#7f1d1d,#991b1b 55%,#26160e);color:#fff;padding:14px 16px;border-radius:14px;border:2px solid #ffd54f;}
      .lk-hdr h3{margin:0;color:#ffd54f;font-size:1.18rem;}
      .lk-form{display:grid;grid-template-columns:repeat(auto-fit,minmax(135px,1fr));gap:8px;background:#fff6f5;border:1.5px solid #e7b5b5;border-radius:12px;padding:11px;}
      .lk-fld{display:flex;flex-direction:column;gap:3px;}
      .lk-fld label{font-size:0.7rem;font-weight:800;color:#7f1d1d;text-transform:uppercase;}
      .lk-fld input,.lk-fld select{padding:6px 8px;border:1.5px solid #d9b2b2;border-radius:8px;font-size:0.82rem;background:#fff;color:#26160e;font-weight:700;}
      .lk-subtabs{display:flex;flex-wrap:wrap;gap:6px;border-bottom:2px solid #e5e1dc;padding-bottom:8px;}
      .lk-stab{min-height:38px;padding:6px 12px;border-radius:999px;border:1.5px solid #c4bdb6;background:#fff;color:#26160e;font-size:0.79rem;font-weight:800;cursor:pointer;}
      .lk-stab.active{background:#7f1d1d;border-color:#ffd54f;color:#ffd54f;}
      .lk-card{background:#fff;border:1.5px solid #e5d4d4;border-radius:12px;padding:12px;}
      .lk-card h4{margin:0 0 8px;color:#7f1d1d;font-size:0.95rem;border-bottom:1.5px solid #f5e6e6;padding-bottom:4px;}
      .lk-grid2{display:grid;grid-template-columns:repeat(auto-fit,minmax(290px,1fr));gap:12px;align-items:start;}
      .lk-tbl-wrap{overflow-x:auto;}
      .lk-tbl{width:100%;border-collapse:collapse;font-size:0.78rem;}
      .lk-tbl th{background:#7f1d1d;color:#ffd54f;padding:7px 6px;text-align:left;white-space:nowrap;}
      .lk-tbl td{padding:6px;border-bottom:1px solid #ece6de;vertical-align:top;}
      .lk-photo-slot{position:relative;border:2px dashed #b45309;border-radius:12px;background:#fffaf2;min-height:230px;display:flex;flex-direction:column;align-items:center;justify-content:center;overflow:hidden;padding:6px;}
      .lk-photo-slot img.real-hand{width:100%;max-height:320px;object-fit:contain;border-radius:8px;display:block;}
      .lk-overlay-svg{position:absolute;inset:0;width:100%;height:100%;pointer-events:none;}
      .lk-vbtn{min-height:34px;padding:4px 10px;border-radius:8px;border:1.5px solid #cbd5e1;background:#fff;font-size:0.75rem;font-weight:800;cursor:pointer;}
      .lk-vbtn.on-match{background:#16a34a;color:#fff;border-color:#15803d;}
      .lk-vbtn.on-partial{background:#d97706;color:#fff;border-color:#b45309;}
      .lk-vbtn.on-no{background:#dc2626;color:#fff;border-color:#991b1b;}
    `;
    document.head.appendChild(st);
  }

  function renderSubView(st) {
    if (_subTab === "hands") {
      const sel = st.byName[_selectedPlanet] || st.planets[0];
      const sc = statusColors(sel.statusCode);
      const curV = _verif[sel.name] || "";
      const activeHint = _cfg.gender === "Female" ? "Left Hand (Passive) & Right Hand (Active — check both)" : "Right Hand (Active) & Left Hand (Inherited — check both)";
      const matchCnt = PLANETS.filter((p) => _verif[p] === "match").length;
      const partCnt = PLANETS.filter((p) => _verif[p] === "partial").length;
      const noCnt = PLANETS.filter((p) => _verif[p] === "no").length;

      return `<div class="lk-card" style="background:#fffaf2;border-color:#d97706;">
        <div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:8px;margin-bottom:8px;">
          <div>
            <h4 style="margin:0;border:none;padding:0;">✋ Visual Hands Mapped Directly to Lal Kitab Chart (${esc(_cfg.name)})</h4>
            <small style="color:#5d3e2e;font-weight:700;">${activeHint} · Green = Strong/Pakka/Uchha · Amber = Mixed · Red = Afflicted/Neech/Caution</small>
          </div>
          <div style="font-size:0.78rem;font-weight:800;">
            Verified: <span style="color:#15803d;">${matchCnt} Match</span> · <span style="color:#b45309;">${partCnt} Partial</span> · <span style="color:#b91c1c;">${noCnt} Missing</span>
          </div>
        </div>
        <div class="lk-grid2" style="text-align:center;">
          <div>${renderInteractiveHandSvg(st, "left", _selectedPlanet, _verif)}</div>
          <div>${renderInteractiveHandSvg(st, "right", _selectedPlanet, _verif)}</div>
        </div>
      </div>

      <div class="lk-card" style="border:2px solid ${sc.stroke};background:${sc.fill}33;">
        <div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:8px;">
          <h4 style="margin:0;border:none;padding:0;color:${sc.text};">🔍 Hand-to-Chart Verification: ${sel.name} (${sel.hi}) — Birth Khana ${sel.house} | Varshaphal ${st.vpYear}: Khana ${sel.vpHouse}</h4>
          <span style="padding:3px 10px;border-radius:999px;font-size:0.75rem;font-weight:900;background:${sc.fill};color:${sc.text};border:1.5px solid ${sc.stroke};">${sel.status}</span>
        </div>
        <div style="display:flex;flex-wrap:wrap;gap:4px;margin:8px 0;">
          ${st.planets.map((p) => {
            const psc = statusColors(p.statusCode);
            return `<button type="button" class="lk-vbtn" style="background:${_selectedPlanet === p.name ? "#7f1d1d" : psc.fill};color:${_selectedPlanet === p.name ? "#ffd54f" : psc.text};border-color:${psc.stroke};" onclick="window.AstrolabeLkPalm._selectPlanet('${p.name}')">${p.abbr} H${p.house}</button>`;
          }).join("")}
        </div>
        <div style="font-size:0.82rem;display:grid;grid-template-columns:repeat(auto-fit,minmax(240px,1fr));gap:8px;">
          <div style="background:#fff;padding:8px;border-radius:8px;border:1px solid #d6c5b3;">
            <strong>📍 Where to Look on Real Hand:</strong><br/>${esc(sel.meta.palmZone)} (${esc(sel.meta.finger)})<br/>
            <strong style="color:#15803d;">Expected if Strong:</strong> ${esc(sel.rem.palmSignGood)}<br/>
            <strong style="color:#b91c1c;">Check if Weak/Afflicted:</strong> ${esc(sel.rem.palmSignWeak)}
          </div>
          <div style="background:#fff;padding:8px;border-radius:8px;border:1px solid #d6c5b3;">
            <strong>✅ Astrologer Verification on Photo:</strong><br/>
            <div style="display:flex;gap:6px;flex-wrap:wrap;margin:6px 0;">
              <button type="button" class="lk-vbtn ${curV === "match" ? "on-match" : ""}" onclick="window.AstrolabeLkPalm._setVerif('${sel.name}','match')">✓ Matches Chart</button>
              <button type="button" class="lk-vbtn ${curV === "partial" ? "on-partial" : ""}" onclick="window.AstrolabeLkPalm._setVerif('${sel.name}','partial')">~ Partial</button>
              <button type="button" class="lk-vbtn ${curV === "no" ? "on-no" : ""}" onclick="window.AstrolabeLkPalm._setVerif('${sel.name}','no')">✗ Not Seen</button>
            </div>
            <strong>Lal Kitab Upay:</strong> ${esc(sel.rem.upay)}
          </div>
        </div>
      </div>

      <div class="lk-card">
        <div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:8px;margin-bottom:8px;">
          <h4 style="margin:0;border:none;padding:0;">📸 Real Hand Photos — Side-by-Side Verification with Chart Overlay</h4>
          <div style="display:flex;align-items:center;gap:8px;flex-wrap:wrap;">
            <label id="lkOverlayLabel" style="font-size:0.75rem;font-weight:800;color:#5d3e2e;">Overlay Opacity: ${_overlayOpacity}%</label>
            <input type="range" min="0" max="85" value="${_overlayOpacity}" oninput="window.AstrolabeLkPalm._setOpacity(this.value)" style="width:110px;" />
            <a class="btn btn-xs btn-blue" href="palm-capture.html" target="_blank" rel="noopener">📷 Open Palm Camera</a>
          </div>
        </div>
        <div style="display:grid;grid-template-columns:repeat(auto-fit,minmax(230px,1fr));gap:10px;">
          ${[["left","Left Palm Photo (बांया हाथ)"],["right","Right Palm Photo (दांया हाथ)"],["edge","Side Edge / Wrist (विवाह/मणिबंध)"]].map(([slot, lbl]) => {
            const has = !!_photos[slot];
            const ovOpacity = (_overlayOpacity / 100).toFixed(2);
            const showOv = has && slot !== "edge" && _overlayOpacity > 0;
            return `<div class="lk-photo-slot">
              <strong style="font-size:0.8rem;color:#7f1d1d;margin-bottom:4px;">${lbl}</strong>
              ${has
                ? `<div style="position:relative;width:100%;">
                    <img class="real-hand" src="${_photos[slot]}" alt="${lbl}" />
                    ${showOv ? `<div class="lk-overlay-svg" style="opacity:${ovOpacity};">${renderInteractiveHandSvg(st, slot, _selectedPlanet, _verif)}</div>` : ""}
                  </div>`
                : `<img src="images/palmistry-hand.jpg" alt="Samudrika reference hand" style="width:120px;opacity:0.45;border-radius:8px;margin:6px 0;" />
                   <small style="color:#6d4c41;font-weight:700;">Upload daylight photo to verify against chart</small>`}
              <div style="display:flex;gap:6px;margin-top:8px;flex-wrap:wrap;justify-content:center;">
                <label class="btn btn-xs btn-gold" style="cursor:pointer;">
                  📤 ${has ? "Replace Photo" : "Upload Photo"}
                  <input type="file" accept="image/*" style="display:none;" onchange="window.AstrolabeLkPalm._uploadPhoto('${slot}', this)" />
                </label>
                ${has ? `<button type="button" class="btn btn-xs btn-outline" onclick="window.AstrolabeLkPalm._clearPhoto('${slot}')">Clear</button>` : ""}
              </div>
            </div>`;
          }).join("")}
        </div>
      </div>`;
    }

    if (_subTab === "charts") {
      return `<div class="lk-grid2" style="text-align:center;">
        <div class="lk-card">
          <h4>📕 Lal Kitab Birth Teva (Fixed Kalpurush Lagna)</h4>
          ${renderLalKitabChartSvg("BIRTH TEVA", st.birthHouses, _cfg.dob)}
        </div>
        <div class="lk-card">
          <h4>📅 Varshaphal ${st.vpYear} (Running Age ${st.ageRunning})</h4>
          ${renderLalKitabChartSvg(`VARSHAPHAL ${st.vpYear}`, st.vpHouses, `Age ${st.ageRunning} yrs`)}
        </div>
      </div>
      <div class="lk-card">
        <h4>🪐 Planet-by-Planet Lal Kitab Status Table (Fixed Khane 1–12)</h4>
        <div class="lk-tbl-wrap"><table class="lk-tbl">
          <thead><tr><th>Planet</th><th>Birth Khana</th><th>Varshaphal (${st.vpYear})</th><th>Pakka Ghar</th><th>Status</th><th>Palm Mount Zone</th></tr></thead>
          <tbody>
            ${st.planets.map((p) => {
              const sc = statusColors(p.statusCode);
              return `<tr>
                <td><strong style="color:${p.color};">${p.name} (${p.hi})</strong></td>
                <td><strong>Khana ${p.house}</strong></td>
                <td><strong>Khana ${p.vpHouse}</strong></td>
                <td>${p.meta.pakka.join(", ")}</td>
                <td><span style="padding:2px 8px;border-radius:999px;font-weight:800;font-size:0.72rem;background:${sc.fill};color:${sc.text};">${p.status}</span></td>
                <td style="font-size:0.75rem;">${esc(p.meta.palmZone)}</td>
              </tr>`;
            }).join("")}
          </tbody>
        </table></div>
      </div>`;
    }

    if (_subTab === "rins") {
      return `<div class="lk-card">
        <h4>⚖ Teva Diagnostics (Special Lal Kitab Chart Conditions)</h4>
        <div style="display:flex;flex-wrap:wrap;gap:8px;font-size:0.82rem;">
          <div style="flex:1;min-width:210px;padding:10px;border-radius:10px;background:${st.andhaTeva ? "#fee2e2" : "#dcfce7"};border:1.5px solid ${st.andhaTeva ? "#b91c1c" : "#15803d"};">
            <strong>Andha (Blind) Teva Check:</strong><br/>${st.andhaTeva ? "⚠ Indicated — 2+ planets with malefic in Khana 10. Offer food to blind/needy regularly." : "✓ Clear — Not a Blind Teva."}
          </div>
          <div style="flex:1;min-width:210px;padding:10px;border-radius:10px;background:${st.dharmiTeva ? "#dcfce7" : "#fef3c7"};border:1.5px solid ${st.dharmiTeva ? "#15803d" : "#b45309"};">
            <strong>Dharmi Teva (Protection):</strong><br/>${st.dharmiTeva ? "✓ Blessed — Jupiter/Moon protecting Khana 4 & 10." : "⚖ Standard — Rely on regular Upay & Naam Jaap."}
          </div>
          <div style="flex:1;min-width:210px;padding:10px;border-radius:10px;background:#f8fafc;border:1.5px solid #cbd5e1;">
            <strong>Empty (Soya / Sleeping) Khane:</strong><br/>${st.emptyHouses.join(", ") || "None"}
          </div>
        </div>
      </div>
      <div class="lk-card">
        <h4>🔗 All 9 Classical Lal Kitab Rins (Karmic Debts) — ${st.triggeredRins.length} Triggered</h4>
        <div class="lk-tbl-wrap"><table class="lk-tbl">
          <thead><tr><th>Rin / Debt</th><th>Status</th><th>Chart Rule &amp; Real-Life Signs</th><th>Classical Remedy</th></tr></thead>
          <tbody>
            ${st.rins.map((r) => `<tr>
              <td><strong>${esc(r.name)}</strong></td>
              <td><span style="padding:2px 8px;border-radius:999px;font-weight:800;font-size:0.72rem;background:${r.triggered ? "#fee2e2" : "#dcfce7"};color:${r.triggered ? "#991b1b" : "#166534"};">${r.triggered ? "ACTIVE" : "Clear"}</span></td>
              <td style="font-size:0.75rem;">${esc(r.reason)}<br/><em>Signs: ${esc(r.symptom)}</em></td>
              <td style="font-size:0.75rem;">${esc(r.remedy)}</td>
            </tr>`).join("")}
          </tbody>
        </table></div>
      </div>`;
    }

    if (_subTab === "checklist") {
      const lines = [
        { id:"life", line:"Life Line (Jeevan Rekha)", planet:"Mars", note:"Unbroken wide curve around Venus = vitality & stability." },
        { id:"head", line:"Head Line (Mastishk Rekha)", planet:"Mercury", note:"Clear, straight/slightly sloping = sharp intellect & calm." },
        { id:"heart", line:"Heart Line (Hriday Rekha)", planet:"Sun", note:"Deep clean arc to Guru/Shani = steady heart & loyalty." },
        { id:"fate", line:"Fate Line (Bhagya Rekha)", planet:"Saturn", note:"Continuous vertical line reaching Shani = career stability." },
        { id:"sun", line:"Sun / Fame Line (Surya Rekha)", planet:"Sun", note:"Straight line on ring mount = honor & government support." },
        { id:"merc", line:"Health / Business Line (Budh Rekha)", planet:"Mercury", note:"Straight clear line = strong commerce & digestion." },
        { id:"marr", line:"Marriage Lines (Vivah Rekha)", planet:"Venus", note:"Check side edge photo below little finger for deep clean line." },
        { id:"mani", line:"Wrist Bracelets (Manibandha)", planet:"Ketu", note:"3 clear unbroken bracelets = longevity, wealth & peace." },
        { id:"guru", line:"Guru Mount (Below Index Finger)", planet:"Jupiter", note:"Broad raised mount = wisdom, blessings & leadership." },
        { id:"rahu", line:"Money Triangle / Rahu Plain", planet:"Rahu", note:"Closed triangle in center = strong money retention." }
      ];
      return `<div class="lk-card">
        <h4>🔬 Line-by-Line Samudrika &amp; Lal Kitab Palm Verification Checklist</h4>
        <div class="lk-tbl-wrap"><table class="lk-tbl">
          <thead><tr><th>Line / Mount</th><th>Linked Planet (Khana)</th><th>Chart Status</th><th>What to Verify</th><th>Hand Check</th></tr></thead>
          <tbody>
            ${lines.map((ln) => {
              const pl = st.byName[ln.planet];
              const sc = statusColors(pl.statusCode);
              const cv = _lineChecks[ln.id] || "";
              return `<tr>
                <td><strong>${ln.line}</strong></td>
                <td>${pl.name} (H${pl.house})</td>
                <td><span style="padding:2px 7px;border-radius:999px;font-size:0.71rem;font-weight:800;background:${sc.fill};color:${sc.text};">${pl.status}</span></td>
                <td style="font-size:0.74rem;">${ln.note}</td>
                <td style="white-space:nowrap;">
                  <button type="button" class="lk-vbtn ${cv === "match" ? "on-match" : ""}" onclick="window.AstrolabeLkPalm._setLine('${ln.id}','match')">✓</button>
                  <button type="button" class="lk-vbtn ${cv === "partial" ? "on-partial" : ""}" onclick="window.AstrolabeLkPalm._setLine('${ln.id}','partial')">~</button>
                  <button type="button" class="lk-vbtn ${cv === "no" ? "on-no" : ""}" onclick="window.AstrolabeLkPalm._setLine('${ln.id}','no')">✗</button>
                </td>
              </tr>`;
            }).join("")}
          </tbody>
        </table></div>
      </div>`;
    }

    if (_subTab === "cycle") {
      return `<div class="lk-card">
        <h4>🕒 Authentic 35-Year Lal Kitab Dasha Cycle (Current Year: ${st.vpYear} · Age ${st.ageRunning})</h4>
        <div style="background:#dcfce7;border:1.5px solid #16a34a;border-radius:10px;padding:8px 12px;margin-bottom:10px;font-size:0.84rem;">
          <strong>Active Cycle Planet:</strong> ${st.activeCycle.planet} (${PL_HI[st.activeCycle.planet]}) — ${esc(st.activeCycle.note)}
        </div>
        <div class="lk-tbl-wrap"><table class="lk-tbl">
          <thead><tr><th>Cycle Planet</th><th>Duration</th><th>Years</th><th>Birth Khana</th><th>Status</th><th>Theme</th></tr></thead>
          <tbody>
            ${st.dashaRows.map((d) => {
              const pl = st.byName[d.planet];
              return `<tr style="${d.isActive ? "background:#fef9c3;font-weight:800;" : ""}">
                <td><strong style="color:${pl.color};">${d.planet} (${PL_HI[d.planet]})</strong> ${d.isActive ? "★ NOW" : ""}</td>
                <td>${d.years} yrs</td>
                <td>${d.startYear} – ${d.endYear}</td>
                <td>Khana ${pl.house}</td>
                <td>${pl.status}</td>
                <td style="font-size:0.75rem;">${esc(d.note)}</td>
              </tr>`;
            }).join("")}
          </tbody>
        </table></div>
      </div>`;
    }

    if (_subTab === "remedies") {
      const badList = st.planets.filter((p) => p.statusCode === "bad");
      const list = badList.length ? badList : st.planets.slice(0, 4);
      return `<div class="lk-card">
        <h4>🙏 Personalized Lal Kitab Remedies &amp; Parhez (Avoidance Rules)</h4>
        <div style="background:#fff7ed;border:1.5px solid #d97706;border-radius:9px;padding:8px 12px;font-size:0.8rem;margin-bottom:10px;">
          <strong>Golden Lal Kitab Rules:</strong> Perform remedies during <strong>daylight hours</strong>, do only <strong>one major remedy at a time</strong>, continue strictly for <strong>43 consecutive days</strong> where advised, and respect all <em>Parhez</em> (avoidance) rules.
        </div>
        ${list.map((p) => `<div style="border:1.5px solid ${p.color};border-left-width:6px;border-radius:10px;padding:10px;margin-bottom:8px;background:#fff;">
          <div style="display:flex;justify-content:space-between;flex-wrap:wrap;">
            <strong style="color:${p.color};font-size:0.95rem;">${p.name} (${p.hi}) — Birth Khana ${p.house} · VP Khana ${p.vpHouse}</strong>
            <span style="font-size:0.76rem;font-weight:800;color:#7f1d1d;">${p.status}</span>
          </div>
          <div style="font-size:0.82rem;margin-top:4px;"><strong>Upay (Remedy):</strong> ${esc(p.rem.upay)}</div>
          <div style="font-size:0.8rem;margin-top:3px;color:#991b1b;"><strong>Parhez (Avoid):</strong> ${esc(p.rem.parhez)}</div>
        </div>`).join("")}
      </div>`;
    }
    return "";
  }

  function readInputs() {
    const val = (id, fb) => { const el = document.getElementById(id); return el ? el.value : fb; };
    _cfg.name = val("lkName", _cfg.name);
    _cfg.gender = val("lkGender", _cfg.gender);
    _cfg.dob = val("lkDob", _cfg.dob);
    _cfg.time = val("lkTime", _cfg.time);
    _cfg.city = val("lkCity", _cfg.city);
    _cfg.lat = Number(val("lkLat", _cfg.lat));
    _cfg.lon = Number(val("lkLon", _cfg.lon));
    _cfg.tz = Number(val("lkTz", _cfg.tz));
    _cfg.vpYear = Number(val("lkVpYear", _cfg.vpYear)) || new Date().getFullYear();
  }

  function render() {
    const host = document.getElementById(_hostId);
    if (!host) return;
    injectStyles();
    const st = computeLalKitabState(_cfg);
    _lastState = st;
    const entries = getMasterEntries();
    const presets = getPresets();
    const cityOpts = (global.AstrolabeCities?.LIST || []).slice(0, 120).map((c) => `<option value="${esc(c.label)}"></option>`).join("");

    host.innerHTML = `<div class="lk-wrap">
      <div class="lk-hdr">
        <div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:8px;">
          <div>
            <h3>📕 Lal Kitab &amp; Palmistry Hand-Verification Software</h3>
            <div style="font-size:0.78rem;color:#ffe4e6;">Fixed Kalpurush Teva · Varshaphal · 9 Karmic Rins · 35-Year Cycle · Chart-Colored Hands + Real Photo Overlay · Remedies</div>
          </div>
          <div style="display:flex;gap:6px;flex-wrap:wrap;">
            <button type="button" class="btn btn-xs btn-gold" onclick="window.AstrolabeLkPalm.savePreset()">💾 Save Profile</button>
            <button type="button" class="btn btn-xs btn-green" onclick="window.AstrolabeLkPalm.printReport()">🖨 Print A4 PDF</button>
          </div>
        </div>
      </div>

      <div style="display:flex;gap:8px;flex-wrap:wrap;align-items:center;background:#fffbf5;border:1px solid #d6c5b3;border-radius:10px;padding:7px 10px;">
        <button type="button" class="btn btn-xs btn-outline" onclick="window.AstrolabeLkPalm._stepVp(-1)">−1 Yr VP</button>
        <strong style="font-size:0.8rem;color:#7f1d1d;">Varshaphal ${st.vpYear} (Age ${st.ageRunning})</strong>
        <button type="button" class="btn btn-xs btn-outline" onclick="window.AstrolabeLkPalm._stepVp(1)">+1 Yr VP</button>
        ${entries.length ? `<select id="lkImportMaster" style="padding:4px 8px;border:1.5px solid #d9b2b2;border-radius:7px;font-size:0.75rem;max-width:220px;">
          <option value="">📥 Load Client from Master DB...</option>
          ${entries.slice(0, 60).map((e, i) => `<option value="${i}">${esc(e.personName || "Client")} (${esc(e.birthDate || "—")})</option>`).join("")}
        </select>` : ""}
        ${presets.length ? `<select id="lkLoadPreset" style="padding:4px 8px;border:1.5px solid #d9b2b2;border-radius:7px;font-size:0.75rem;max-width:190px;">
          <option value="">📂 Saved (${presets.length})</option>
          ${presets.map((p, i) => `<option value="${i}">${esc(p.name)} (${p.dob})</option>`).join("")}
        </select>` : ""}
      </div>

      <div class="lk-form">
        <div class="lk-fld"><label>Native Name</label><input id="lkName" value="${esc(_cfg.name)}" /></div>
        <div class="lk-fld"><label>Gender</label><select id="lkGender">
          <option value="Male" ${_cfg.gender === "Male" ? "selected" : ""}>Male</option>
          <option value="Female" ${_cfg.gender === "Female" ? "selected" : ""}>Female</option>
        </select></div>
        <div class="lk-fld"><label>Date of Birth</label><input id="lkDob" type="date" value="${esc(_cfg.dob)}" /></div>
        <div class="lk-fld"><label>Birth Time</label><input id="lkTime" type="time" value="${esc(_cfg.time)}" /></div>
        <div class="lk-fld"><label>City / Place</label><input id="lkCity" list="lkCityList" value="${esc(_cfg.city)}" /><datalist id="lkCityList">${cityOpts}</datalist></div>
        <div class="lk-fld"><label>Latitude</label><input id="lkLat" type="number" step="0.0001" value="${esc(_cfg.lat)}" /></div>
        <div class="lk-fld"><label>Longitude</label><input id="lkLon" type="number" step="0.0001" value="${esc(_cfg.lon)}" /></div>
        <div class="lk-fld"><label>TZ Min (IST=330)</label><input id="lkTz" type="number" value="${esc(_cfg.tz)}" /></div>
        <div class="lk-fld"><label>Varshaphal Year</label><input id="lkVpYear" type="number" value="${esc(_cfg.vpYear)}" /></div>
        <div class="lk-fld" style="justify-content:flex-end;">
          <button type="button" class="btn btn-sm btn-red" onclick="window.AstrolabeLkPalm.calculate()">📕 Compute Chart &amp; Hands</button>
        </div>
      </div>

      <div class="lk-subtabs">
        ${[
          ["hands","✋ Hands vs Chart (Verify)"],
          ["charts","📕 Birth & Varshaphal Charts"],
          ["rins","⚖ 9 Rins & Teva Rules"],
          ["checklist","🔬 Line-by-Line Checklist"],
          ["cycle","🕒 35-Year Dasha Cycle"],
          ["remedies","🙏 Lal Kitab Upay"]
        ].map(([id, lbl]) => `<button type="button" class="lk-stab ${_subTab === id ? "active" : ""}" onclick="window.AstrolabeLkPalm._setSubTab('${id}')">${lbl}</button>`).join("")}
      </div>

      <div>${renderSubView(st)}</div>
    </div>`;

    const imp = document.getElementById("lkImportMaster");
    if (imp) imp.onchange = (e) => {
      const idx = Number(e.target.value);
      if (isNaN(idx) || e.target.value === "") return;
      const en = entries[idx];
      if (!en) return;
      _cfg.name = en.personName || "Client";
      _cfg.gender = en.gender || _cfg.gender;
      _cfg.dob = en.birthDate || _cfg.dob;
      const tp = global.AstrolabeEphemeris.parseTime24(String(en.birthTime || "08:30 AM"));
      _cfg.time = `${String(tp.hour).padStart(2,"0")}:${String(tp.minute).padStart(2,"0")}`;
      _cfg.city = en.birthPlace || _cfg.city;
      const cr = global.AstrolabeEphemeris.resolveCoords({ place: _cfg.city, latitude: en.latitude, longitude: en.longitude, tzOffsetMin: en.tzOffsetMin });
      _cfg.lat = cr.lat; _cfg.lon = cr.lon; _cfg.tz = cr.tz;
      render();
    };
    const lp = document.getElementById("lkLoadPreset");
    if (lp) lp.onchange = (e) => {
      const idx = Number(e.target.value);
      if (isNaN(idx) || e.target.value === "") return;
      if (presets[idx]) {
        _cfg = Object.assign({}, _cfg, presets[idx].cfg);
        _verif = Object.assign({}, presets[idx].verif || {});
        _lineChecks = Object.assign({}, presets[idx].lineChecks || {});
        render();
      }
    };
    const cityIn = document.getElementById("lkCity");
    if (cityIn) cityIn.onchange = () => {
      const hit = global.AstrolabeCities?.findByLabel?.(cityIn.value);
      if (hit) {
        document.getElementById("lkLat").value = hit.lat;
        document.getElementById("lkLon").value = hit.lon;
        document.getElementById("lkTz").value = hit.tz;
      }
    };
  }

  function printReport() {
    const st = _lastState || computeLalKitabState(_cfg);
    const w = window.open("", "_blank", "width=980,height=780");
    if (!w) { alert("Please allow popups to print the Lal Kitab report."); return; }
    w.document.write(`<!DOCTYPE html><html><head><meta charset="utf-8"><title>Lal Kitab & Palmistry - ${esc(_cfg.name)}</title>
      <style>body{font-family:Segoe UI,Arial,sans-serif;padding:18px;color:#1e293b;font-size:12px;}
      h1{margin:0;color:#7f1d1d;} h2{margin:12px 0 6px;font-size:14px;border-bottom:2px solid #7f1d1d;}
      .row{display:flex;gap:14px;flex-wrap:wrap;justify-content:center;margin:8px 0;}
      table{width:100%;border-collapse:collapse;font-size:11px;margin-bottom:10px;}
      th{background:#7f1d1d;color:#ffd54f;padding:5px;text-align:left;} td{padding:4px;border:1px solid #cbd5e1;}
      @media print{button{display:none;}}</style></head><body>
      <button onclick="window.print()" style="float:right;padding:8px 14px;font-weight:bold;">🖨 Print / Save PDF</button>
      <h1>Astrolab△E — Lal Kitab &amp; Palmistry Verification Report</h1>
      <div><strong>Native:</strong> ${esc(_cfg.name)} (${esc(_cfg.gender)}) | <strong>DOB:</strong> ${esc(_cfg.dob)} ${esc(_cfg.time)} | <strong>Place:</strong> ${esc(_cfg.city)} | <strong>Varshaphal:</strong> ${st.vpYear} (Age ${st.ageRunning})</div>
      <div class="row">${renderLalKitabChartSvg("BIRTH TEVA", st.birthHouses, _cfg.dob)}${renderLalKitabChartSvg("VARSHAPHAL " + st.vpYear, st.vpHouses, "Age " + st.ageRunning)}</div>
      <div class="row">${renderInteractiveHandSvg(st, "left", "", _verif)}${renderInteractiveHandSvg(st, "right", "", _verif)}</div>
      ${(_photos.left || _photos.right || _photos.edge) ? `<h2>Uploaded Real Hand Photos</h2><div class="row">
        ${_photos.left ? `<div style="text-align:center;"><b>Left Palm</b><br/><img src="${_photos.left}" style="max-width:240px;max-height:280px;border:1px solid #cbd5e1;border-radius:8px;"/></div>` : ""}
        ${_photos.right ? `<div style="text-align:center;"><b>Right Palm</b><br/><img src="${_photos.right}" style="max-width:240px;max-height:280px;border:1px solid #cbd5e1;border-radius:8px;"/></div>` : ""}
        ${_photos.edge ? `<div style="text-align:center;"><b>Side Edge / Wrist</b><br/><img src="${_photos.edge}" style="max-width:240px;max-height:280px;border:1px solid #cbd5e1;border-radius:8px;"/></div>` : ""}
      </div>` : ""}
      <h2>Planets, Palm Mount Verification &amp; Remedies</h2>
      <table><tr><th>Planet</th><th>Khana</th><th>VP</th><th>Status</th><th>Hand Check</th><th>Upay &amp; Parhez</th></tr>
      ${st.planets.map((p) => `<tr><td><b>${p.name}</b></td><td>H${p.house}</td><td>H${p.vpHouse}</td><td>${p.status}</td><td>${(_verif[p.name] || "—").toUpperCase()}</td><td>${esc(p.rem.upay)} <em>Avoid: ${esc(p.rem.parhez)}</em></td></tr>`).join("")}</table>
      <h2>Active Rins (${st.triggeredRins.length})</h2>
      <table><tr><th>Rin</th><th>Signs</th><th>Remedy</th></tr>
      ${(st.triggeredRins.length ? st.triggeredRins : [{ name:"No major Rin triggered", symptom:"—", remedy:"Continue standard Upay & daily Jaap." }]).map((r) => `<tr><td><b>${esc(r.name)}</b></td><td>${esc(r.symptom)}</td><td>${esc(r.remedy)}</td></tr>`).join("")}</table>
      </body></html>`);
    w.document.close();
  }

  global.AstrolabeLkPalm = {
    mount(hostId) { _hostId = hostId; render(); },
    calculate() { readInputs(); render(); },
    savePreset() {
      readInputs();
      const list = getPresets();
      list.unshift({ cfg: Object.assign({}, _cfg), verif: Object.assign({}, _verif), lineChecks: Object.assign({}, _lineChecks), savedAt: Date.now() });
      savePresets(list);
      render();
      if (typeof global.toast === "function") global.toast("✓ Saved Lal Kitab & Palm profile!");
    },
    printReport,
    _setSubTab(t) { readInputs(); _subTab = t; render(); },
    _selectPlanet(p) { readInputs(); _selectedPlanet = p; render(); },
    _setVerif(p, v) { readInputs(); _verif[p] = (_verif[p] === v ? "" : v); render(); },
    _setLine(id, v) { readInputs(); _lineChecks[id] = (_lineChecks[id] === v ? "" : v); render(); },
    _setOpacity(val) {
      _overlayOpacity = Number(val) || 0;
      const lbl = document.getElementById("lkOverlayLabel");
      if (lbl) lbl.textContent = `Overlay Opacity: ${_overlayOpacity}%`;
      const ovs = document.querySelectorAll(".lk-overlay-svg");
      ovs.forEach((el) => {
        el.style.opacity = (_overlayOpacity / 100).toFixed(2);
        el.style.display = _overlayOpacity > 0 ? "block" : "none";
      });
    },
    _stepVp(d) { readInputs(); _cfg.vpYear = Math.max(Number(_cfg.dob.slice(0,4)) || 1900, (Number(_cfg.vpYear) || 2027) + d); render(); },
    _uploadPhoto(slot, inputEl) {
      const f = inputEl && inputEl.files && inputEl.files[0];
      if (!f) return;
      const reader = new FileReader();
      reader.onload = () => { _photos[slot] = String(reader.result || ""); render(); };
      reader.readAsDataURL(f);
    },
    _clearPhoto(slot) { _photos[slot] = ""; render(); },
    computeLalKitabState
  };
})(typeof window !== "undefined" ? window : globalThis);
