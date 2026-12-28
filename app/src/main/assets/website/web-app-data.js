/* Astrolab△E — Shared Domain Data & Deterministic 100-Entry Seeder
 * Matches Android SolutionPackages.kt exactly (NO discount system).
 */
(function (global) {
  "use strict";

  const OWNER_EMAIL = "888healthcaresystems@gmail.com";
  const GPAY_NUMBER = "9855892912";
  const UPI_ID = "888healthcaresystems@okicici";
  const SEED_STORAGE_KEY = "astrolabe_web_seeded_v1";
  const DAY_MS = 86400000;

  // Exact official prices from app/src/main/java/com/example/astrology/SolutionPackages.kt
  const SOLUTION_PACKAGES = [
    { id: "starter", order: 1, title: "1. Starter Pack · 2 Weeks", shortTitle: "Starter · 2W", durationDays: 14, price: 200, priceLabel: "Rs 200", tagline: "Quick 14-day kickstart with Kundli, Vastu & daily Jaap guidance." },
    { id: "one_month", order: 2, title: "2. One Month Pack", shortTitle: "1 Month", durationDays: 28, price: 400, priceLabel: "Rs 400", tagline: "28-day lunar cycle alignment across all 9 planets & home zones." },
    { id: "three_months", order: 3, title: "3. Three Months Pack", shortTitle: "3 Months", durationDays: 84, price: 1000, priceLabel: "Rs 1000", tagline: "84-day deep transformation with Lal Kitab, Vastu & Jaap cycles." },
    { id: "six_months", order: 4, title: "4. Six Months Pack", shortTitle: "6 Months", durationDays: 168, price: 1800, priceLabel: "Rs 1800", tagline: "168-day sustained cosmic protection & periodic progress checks." },
    { id: "one_year", order: 5, title: "5. One Year Pack", shortTitle: "1 Year", durationDays: 365, price: 3000, priceLabel: "Rs 3000", tagline: "Full 365-day annual shield covering every transit & festival." }
  ];

  const VASTU_16_ZONES = [
    { code: "N", name: "North", deg: 0, element: "Water", deity: "Kuber", focus: "Money & Opportunities" },
    { code: "NNE", name: "North-North-East", deg: 22.5, element: "Water", deity: "Dhanvantri", focus: "Health & Immunity" },
    { code: "NE", name: "North-East", deg: 45, element: "Water", deity: "Shikhi / Ishaan", focus: "Clarity & Wisdom" },
    { code: "ENE", name: "East-North-East", deg: 67.5, element: "Air", deity: "Parjanya", focus: "Joy & Recreation" },
    { code: "E", name: "East", deg: 90, element: "Air", deity: "Indra / Surya", focus: "Social Connections" },
    { code: "ESE", name: "East-South-East", deg: 112.5, element: "Air", deity: "Bhrisha", focus: "Analysis & Anxiety" },
    { code: "SE", name: "South-East", deg: 135, element: "Fire", deity: "Agni", focus: "Cash Flow & Energy" },
    { code: "SSE", name: "South-South-East", deg: 157.5, element: "Fire", deity: "Pusha", focus: "Power & Confidence" },
    { code: "S", name: "South", deg: 180, element: "Fire", deity: "Yama", focus: "Fame & Relaxation" },
    { code: "SSW", name: "South-South-West", deg: 202.5, element: "Earth", deity: "Gandharva", focus: "Disposal & Expenditure" },
    { code: "SW", name: "South-West", deg: 225, element: "Earth", deity: "Pitru / Nairuti", focus: "Relationships & Skills" },
    { code: "WSW", name: "West-South-West", deg: 247.5, element: "Space", deity: "Pushpadant", focus: "Education & Savings" },
    { code: "W", name: "West", deg: 270, element: "Space", deity: "Varuna", focus: "Gains & Profits" },
    { code: "WNW", name: "West-North-West", deg: 292.5, element: "Space", deity: "Papyakshama", focus: "Detox & Depression" },
    { code: "NW", name: "North-West", deg: 315, element: "Space", deity: "Vayu", focus: "Support & Banking" },
    { code: "NNW", name: "North-North-West", deg: 337.5, element: "Water", deity: "Soma", focus: "Attraction & Harmony" }
  ];

  // 13 Vastu Catalogue Categories
  const VASTU_CATALOGUE = [
    { cat: "1. Pyramids & Yantras", skuPrefix: "PYR", items: [
      { sku: "PYR-01", name: "Copper Vastu Pyramid (3x3)", price: 450, qty: 24, zone: "Center / SW" },
      { sku: "PYR-02", name: "Brass Shree Yantra (Energized)", price: 850, qty: 16, zone: "NE / Altar" },
      { sku: "PYR-03", name: "Kuber Yantra Plate", price: 380, qty: 30, zone: "North" }
    ]},
    { cat: "2. Metal Strips & Helix", skuPrefix: "MTL", items: [
      { sku: "MTL-01", name: "Copper Helix Strip (Toilet Cut)", price: 520, qty: 42, zone: "SE" },
      { sku: "MTL-02", name: "Stainless Steel Strip (10 ft)", price: 390, qty: 35, zone: "West / NW" },
      { sku: "MTL-03", name: "Brass Floor Strip (10 ft)", price: 610, qty: 20, zone: "SW" },
      { sku: "MTL-04", name: "Aluminium Strip (Water Balance)", price: 340, qty: 28, zone: "North" }
    ]},
    { cat: "3. Swastiks & Door Frames", skuPrefix: "SWS", items: [
      { sku: "SWS-01", name: "Brass Gate Swastik Pair", price: 320, qty: 58, zone: "Main Entry" },
      { sku: "SWS-02", name: "Copper 3D Swastik Shield", price: 480, qty: 22, zone: "Main Entry" },
      { sku: "SWS-03", name: "Panchdhatu Toran Strip", price: 720, qty: 14, zone: "North / East" }
    ]},
    { cat: "4. Elemental Tapes (5 Colors)", skuPrefix: "TPE", items: [
      { sku: "TPE-01", name: "Blue Water Zone Tape (2 inch)", price: 180, qty: 80, zone: "N / NE" },
      { sku: "TPE-02", name: "Green Air Zone Tape (2 inch)", price: 180, qty: 75, zone: "E / ENE" },
      { sku: "TPE-03", name: "Red Fire Zone Tape (2 inch)", price: 180, qty: 70, zone: "SE / S" },
      { sku: "TPE-04", name: "Yellow Earth Zone Tape (2 inch)", price: 180, qty: 65, zone: "SW" },
      { sku: "TPE-05", name: "White Space Zone Tape (2 inch)", price: 180, qty: 72, zone: "W / NW" }
    ]},
    { cat: "5. Crystals & Geodes", skuPrefix: "CRY", items: [
      { sku: "CRY-01", name: "Amethyst Geode Cluster", price: 1250, qty: 9, zone: "NE" },
      { sku: "CRY-02", name: "Rose Quartz Pair (Love)", price: 650, qty: 18, zone: "SW" },
      { sku: "CRY-03", name: "Citrine Wealth Tree", price: 890, qty: 12, zone: "SE / N" }
    ]},
    { cat: "6. Brass Animals & Idols", skuPrefix: "IDL", items: [
      { sku: "IDL-01", name: "Brass Kamdhenu Cow & Calf", price: 980, qty: 11, zone: "ESE" },
      { sku: "IDL-02", name: "Running Horses Frame (7)", price: 750, qty: 15, zone: "South" },
      { sku: "IDL-03", name: "Pair of Love Birds (Brass)", price: 640, qty: 17, zone: "SW" }
    ]},
    { cat: "7. Mirrors & Feng Shui", skuPrefix: "MRR", items: [
      { sku: "MRR-01", name: "Convex Bagua Mirror", price: 360, qty: 26, zone: "Exterior" },
      { sku: "MRR-02", name: "6-Rod Metal Wind Chime", price: 540, qty: 21, zone: "NW / W" }
    ]},
    { cat: "8. Sacred Salt & Camphor", skuPrefix: "SLT", items: [
      { sku: "SLT-01", name: "Himalayan Rock Salt Lamp", price: 780, qty: 19, zone: "SW / Bathroom" },
      { sku: "SLT-02", name: "Bhimseni Camphor Jar (250g)", price: 320, qty: 44, zone: "All Zones" }
    ]},
    { cat: "9. Havan & Samagri Kits", skuPrefix: "HVN", items: [
      { sku: "HVN-01", name: "Navgrah Special Havan Kit", price: 680, qty: 30, zone: "Center / NE" },
      { sku: "HVN-02", name: "Vastu Shanti Samagri Pack", price: 550, qty: 25, zone: "All Zones" }
    ]},
    { cat: "10. Rudraksha & Malas", skuPrefix: "RDR", items: [
      { sku: "RDR-01", name: "5-Mukhi Nepali Rudraksha Mala", price: 950, qty: 14, zone: "Personal" },
      { sku: "RDR-02", name: "Tulsi 108 Jaap Mala", price: 220, qty: 50, zone: "Personal" }
    ]},
    { cat: "11. Copper & Brass Vessels", skuPrefix: "COP", items: [
      { sku: "COP-01", name: "Pure Copper Water Kalash", price: 490, qty: 29, zone: "NE / Altar" },
      { sku: "COP-02", name: "Brass Surya Arghya Lota", price: 420, qty: 31, zone: "East" }
    ]},
    { cat: "12. Gem & Bracelet Remedies", skuPrefix: "GEM", items: [
      { sku: "GEM-01", name: "7-Chakra Natural Bracelet", price: 590, qty: 23, zone: "Personal" },
      { sku: "GEM-02", name: "Pyrite Money Bracelet", price: 750, qty: 18, zone: "Personal" }
    ]},
    { cat: "13. Energy Enhancer Paintings", skuPrefix: "ART", items: [
      { sku: "ART-01", name: "Green Forest Pathway Canvas", price: 920, qty: 12, zone: "N / NE" },
      { sku: "ART-02", name: "Golden Sunrise Canvas", price: 920, qty: 14, zone: "East" }
    ]}
  ];

  const PALM_DOT_NAMES = [
    "Index Base", "Index Middle", "Index Tip",
    "Middle Base", "Middle Middle", "Middle Tip",
    "Ring Base", "Ring Middle", "Ring Tip",
    "Little Base", "Little Middle", "Little Tip",
    "Thumb Lower", "Thumb Upper", "Thumb Tip",
    "Wrist 1st Bracelet", "+2 Fingers Above Wrist", "+4 Fingers Above Wrist"
  ];
  // Exact normalized coords matching natural-palm-jaap.jpg / Unique108JaapTutorialDialog.kt
  const PALM_DOT_COORDS = [
    [58.5, 32.5], [59.0, 24.5], [59.6, 16.2],
    [49.3, 30.5], [49.0, 21.8], [48.6, 13.2],
    [40.2, 33.0], [39.6, 25.2], [39.2, 17.5],
    [31.5, 39.5], [29.8, 33.5], [28.5, 27.0],
    [70.8, 54.2], [75.2, 47.8], [81.6, 41.5],
    [49.6, 72.2], [50.2, 82.2], [50.8, 92.2]
  ];

  const TAROT_DECK = [
    { name: "The Sun", arcana: "Major XIX", meaning: "Radiant clarity, family warmth, career recognition, and victory after delay.", remedy: "Offer water to Surya at sunrise & speak with gratitude." },
    { name: "The Star", arcana: "Major XVII", meaning: "Renewal of hope, spiritual healing, and silent divine protection.", remedy: "Light a ghee lamp facing North-East tonight." },
    { name: "Wheel of Fortune", arcana: "Major X", meaning: "A decisive cosmic turning point is arriving in finances and relationships.", remedy: "Complete 1 full mala (108) of calm Naam Jaap." },
    { name: "The Chariot", arcana: "Major VII", meaning: "Focused willpower overcomes scattered energy; travel or promotion favored.", remedy: "Keep your East zone clutter-free for 7 days." },
    { name: "The Empress", arcana: "Major III", meaning: "Abundance, emotional harmony, creative growth, and nurturing home peace.", remedy: "Place fresh flowers in North-West or living area." },
    { name: "The Hermit", arcana: "Major IX", meaning: "Pause for deep inner guidance before signing major commitments.", remedy: "Spend 10 quiet minutes reviewing your true priority." },
    { name: "Temperance", arcana: "Major XIV", meaning: "Balance between effort and patience heals money leaks and stress.", remedy: "Mix copper-vessel water and drink calmly each morning." },
    { name: "The Magician", arcana: "Major I", meaning: "All four tools—mind, speech, action, devotion—are ready in your hands.", remedy: "Write one clear 28-day goal and align actions daily." },
    { name: "Strength", arcana: "Major VIII", meaning: "Gentle persistence conquers obstacles far faster than anger or hurry.", remedy: "Practice calm breath during tough family talks." },
    { name: "The World", arcana: "Major XXI", meaning: "Completion of a karmic chapter brings peace, closure, and elevation.", remedy: "Thank mentors and elders who carried you forward." }
  ];

  const DAILY_SUVICHAR = [
    { quote: "As planets turn through 108 steps, disciplined faith turns delays into silent victories.", author: "Astrolab△E Daily Wisdom" },
    { quote: "Clean your home's North-East and your mind's complaints — clarity enters both together.", author: "Vastu Sutras" },
    { quote: "Remedies plant the seed; daily Naam Jaap waters it until destiny blossoms.", author: "Triangle of Life" },
    { quote: "Do not fight a tough dasha with fear; steady harmony transforms every Landlord planet.", author: "Cosmic Science" },
    { quote: "Peace inside the family multiplies every blessing outside the doorstep.", author: "Ancient Proverb" },
    { quote: "Small daily discipline beats rare dramatic effort every single season.", author: "Astrolab△E Guidance" },
    { quote: "Gratitude balances Saturn, calm speech honors Mercury, and kindness awakens Jupiter.", author: "9-Planet Harmony" }
  ];

  const PANCHANG_DATA = {
    tithi: ["Shukla Dwitiya", "Shukla Panchami", "Shukla Saptami", "Shukla Ekadashi", "Krishna Tritiya", "Krishna Ashtami", "Purnima"],
    nakshatra: ["Rohini", "Pushya", "Ashwini", "Mrigashira", "Hasta", "Anuradha", "Shravana"],
    yoga: ["Siddha", "Shubha", "Amrit", "Sadhya", "Saubhagya", "Brahma", "Preeti"],
    vara: ["Ravivar (Sun)", "Somvar (Moon)", "Mangalvar (Mars)", "Budhvar (Mercury)", "Guruvar (Jupiter)", "Shukravar (Venus)", "Shanivar (Saturn)"],
    abhijit: "11:54 AM – 12:42 PM",
    rahuKaalByDay: ["04:30 – 06:00 PM", "07:30 – 09:00 AM", "03:00 – 04:30 PM", "12:00 – 01:30 PM", "01:30 – 03:00 PM", "10:30 – 12:00 PM", "09:00 – 10:30 AM"]
  };

  function getTodayPanchang() {
    const d = new Date();
    const dow = d.getDay();
    return {
      dateStr: d.toLocaleDateString("en-IN", { weekday: "long", day: "numeric", month: "long", year: "numeric" }),
      vara: PANCHANG_DATA.vara[dow],
      tithi: PANCHANG_DATA.tithi[(d.getDate() + dow) % PANCHANG_DATA.tithi.length],
      nakshatra: PANCHANG_DATA.nakshatra[(d.getDate() + d.getMonth()) % PANCHANG_DATA.nakshatra.length],
      yoga: PANCHANG_DATA.yoga[(d.getDate() * 2 + dow) % PANCHANG_DATA.yoga.length],
      sunrise: "06:18 AM",
      sunset: "06:26 PM",
      abhijit: PANCHANG_DATA.abhijit,
      rahuKaal: PANCHANG_DATA.rahuKaalByDay[dow],
      brahmaMuhurta: "04:42 AM – 05:30 AM",
      suvichar: DAILY_SUVICHAR[d.getDate() % DAILY_SUVICHAR.length]
    };
  }

  // Deterministic pseudo-random helper so every seeded report is coherent & reproducible
  function mulberry32(seed) {
    let a = seed >>> 0;
    return function () {
      a |= 0; a = (a + 0x6D2B79F5) | 0;
      let t = Math.imul(a ^ (a >>> 15), 1 | a);
      t = (t + Math.imul(t ^ (t >>> 7), 61 | t)) ^ t;
      return ((t ^ (t >>> 14)) >>> 0) / 4294967296;
    };
  }

  function sumDigits(n) {
    let x = Math.abs(Number(n) || 0);
    while (x > 9) {
      let s = 0;
      while (x > 0) { s += x % 10; x = Math.floor(x / 10); }
      x = s;
    }
    return x === 0 ? 1 : x;
  }

  const PLANET_LIST = ["Sun", "Moon", "Mars", "Mercury", "Jupiter", "Venus", "Saturn", "Rahu", "Ketu"];
  const SIGNS = ["Aries", "Taurus", "Gemini", "Cancer", "Leo", "Virgo", "Libra", "Scorpio", "Sagittarius", "Capricorn", "Aquarius", "Pisces"];

  const BHAVA_LABELS = [
    "Self & Vitality", "Wealth & Family", "Courage & Siblings", "Home & Mother",
    "Intelligence & Kids", "Health & Debt", "Marriage & Partner", "Obstacles & Depth",
    "Luck & Dharma", "Career & Status", "Gains & Network", "Expenses & Moksha"
  ];

  const NUMBER_MEANINGS = {
    1: { planet: "Sun", trait: "Leadership & Authority", remedy: "Offer water to rising Sun daily; wear clean copper/gold tone." },
    2: { planet: "Moon", trait: "Intuition & Harmony", remedy: "Drink water from silver/glass vessel; keep North clean." },
    3: { planet: "Jupiter", trait: "Wisdom & Expansion", remedy: "Apply saffron/turmeric tilak; honor teachers & elders." },
    4: { planet: "Rahu", trait: "Discipline & Order", remedy: "Declutter South-West storage; place a small wooden planter." },
    5: { planet: "Mercury", trait: "Balance & Stability", remedy: "Keep a green aventurine or emerald tone in East/Center." },
    6: { planet: "Venus", trait: "Comfort & Family", remedy: "Keep main home clean & fragrant; wear white on Fridays." },
    7: { planet: "Ketu", trait: "Research & Spirituality", remedy: "Practice 108 silent Naam Jaap; serve street dogs gently." },
    8: { planet: "Saturn", trait: "Persistence & Finance", remedy: "Light mustard oil diya Saturdays; help workers fairly." },
    9: { planet: "Mars", trait: "Courage & Energy", remedy: "Wear red thread on right wrist; stay calm under pressure." }
  };

  function buildLoShuReport(fullName, dobStr, mobileStr, gender) {
    const cleanDob = (dobStr || "1990-05-14").replace(/[^0-9]/g, "");
    const y = Number(cleanDob.slice(0, 4)) || 1990;
    const m = Number(cleanDob.slice(4, 6)) || 5;
    const d = Number(cleanDob.slice(6, 8)) || 14;
    const driver = sumDigits(d);
    const conductor = sumDigits(`${d}${m}${y}`.split("").reduce((a, b) => a + Number(b), 0));
    const ySum = sumDigits(String(y).split("").reduce((a, b) => a + Number(b), 0));
    const kuaRaw = gender === "Female" ? (ySum + 4) : (11 - ySum);
    const kua = sumDigits(kuaRaw <= 0 ? kuaRaw + 9 : kuaRaw);
    const curYear = new Date().getFullYear();
    const personalYear = sumDigits(d + m + sumDigits(curYear));

    const counts = { 1: 0, 2: 0, 3: 0, 4: 0, 5: 0, 6: 0, 7: 0, 8: 0, 9: 0 };
    `${String(d).padStart(2, "0")}${String(m).padStart(2, "0")}${y}`.split("").forEach((ch) => {
      const n = Number(ch);
      if (n >= 1 && n <= 9) counts[n]++;
    });
    counts[driver] = (counts[driver] || 0) + 1;
    counts[conductor] = (counts[conductor] || 0) + 1;

    const missing = [1, 2, 3, 4, 5, 6, 7, 8, 9].filter((n) => counts[n] === 0);
    const planes = [
      { name: "Mental Plane (4-9-2)", nums: [4, 9, 2], pct: Math.round(([4, 9, 2].filter((n) => counts[n] > 0).length / 3) * 100) },
      { name: "Emotional Plane (3-5-7)", nums: [3, 5, 7], pct: Math.round(([3, 5, 7].filter((n) => counts[n] > 0).length / 3) * 100) },
      { name: "Practical Plane (8-1-6)", nums: [8, 1, 6], pct: Math.round(([8, 1, 6].filter((n) => counts[n] > 0).length / 3) * 100) },
      { name: "Thought Plane (4-3-8)", nums: [4, 3, 8], pct: Math.round(([4, 3, 8].filter((n) => counts[n] > 0).length / 3) * 100) },
      { name: "Will Plane (9-5-1)", nums: [9, 5, 1], pct: Math.round(([9, 5, 1].filter((n) => counts[n] > 0).length / 3) * 100) },
      { name: "Action Plane (2-7-6)", nums: [2, 7, 6], pct: Math.round(([2, 7, 6].filter((n) => counts[n] > 0).length / 3) * 100) },
      { name: "Golden Yog (4-5-6)", nums: [4, 5, 6], pct: Math.round(([4, 5, 6].filter((n) => counts[n] > 0).length / 3) * 100) },
      { name: "Silver Yog (2-5-8)", nums: [2, 5, 8], pct: Math.round(([2, 5, 8].filter((n) => counts[n] > 0).length / 3) * 100) }
    ];

    const mobDigits = String(mobileStr || "9855892912").replace(/\D/g, "");
    const mobSum = sumDigits(mobDigits.split("").reduce((a, b) => a + Number(b), 0));
    const friendlyMap = { 1: [1,2,3,5,9], 2: [1,2,3,5], 3: [1,2,3,5,9], 4: [1,5,6,7], 5: [1,2,3,5,6], 6: [4,5,6,7,8], 7: [1,4,5,6], 8: [3,5,6,7], 9: [1,2,3,5,9] };
    const luckyNums = friendlyMap[driver] || [1, 5, 6];
    const mobScore = luckyNums.includes(mobSum) ? 88 : (mobSum === 4 || mobSum === 8 ? 58 : 74);

    // Chaldean-style name value
    const chVal = { A:1,I:1,J:1,Q:1,Y:1, B:2,K:2,R:2, C:3,G:3,L:3,S:3, D:4,M:4,T:4, E:5,H:5,N:5,X:5, U:6,V:6,W:6, O:7,Z:7, F:8,P:8 };
    const rawNameVal = (fullName || "CLIENT").toUpperCase().split("").reduce((acc, ch) => acc + (chVal[ch] || 0), 0);
    const nameCompound = rawNameVal || 23;
    const nameSingle = sumDigits(nameCompound);
    const synergyPct = Math.round(((luckyNums.includes(conductor) ? 90 : 66) + mobScore + (luckyNums.includes(nameSingle) ? 86 : 62)) / 3);

    return {
      fullName: fullName || "Client",
      dob: dobStr || "1990-05-14",
      gender: gender || "Male",
      mobile: mobDigits,
      driver, conductor, kua, personalYear,
      mobileTotal: mobSum, mobileScore: mobScore,
      nameCompound, nameSingle,
      synergyPct,
      counts, missing, planes, luckyNums,
      radar: [
        { axis: "Career", val: Math.min(98, 45 + counts[1] * 22 + counts[8] * 18) },
        { axis: "Wealth", val: Math.min(98, 42 + counts[4] * 20 + counts[6] * 22) },
        { axis: "Family", val: Math.min(98, 48 + counts[2] * 24 + counts[6] * 16) },
        { axis: "Health", val: Math.min(98, 52 + counts[5] * 24 + counts[3] * 16) },
        { axis: "Willpower", val: Math.min(98, 46 + counts[9] * 22 + counts[5] * 18) },
        { axis: "Wisdom", val: Math.min(98, 44 + counts[3] * 24 + counts[7] * 20) }
      ],
      nameSuggestions: [
        `${fullName} (Target Total ${luckyNums[0] === 1 ? 19 : luckyNums[0] === 5 ? 23 : 24})`,
        `${(fullName || "Client").split(" ")[0]}A ${(fullName || "K").split(" ").slice(1).join(" ")}`.trim() + ` (Mercury Balance)`,
        `Signature tilt upward 12° with dot underneath`
      ],
      missingRemedies: missing.map((n) => ({ num: n, planet: NUMBER_MEANINGS[n].planet, trait: NUMBER_MEANINGS[n].trait, remedy: NUMBER_MEANINGS[n].remedy }))
    };
  }

  function buildKundliReport(fullName, dobStr, timeStr, placeStr, seedNum) {
    const rng = mulberry32(seedNum);
    const ascIdx = Math.floor(rng() * 12);
    const moonIdx = Math.floor(rng() * 12);
    const bhavas = BHAVA_LABELS.map((label, i) => {
      const score = Math.round(32 + rng() * 62);
      return { house: i + 1, label, sign: SIGNS[(ascIdx + i) % 12], score, planet: PLANET_LIST[(i + ascIdx) % PLANET_LIST.length], status: score >= 62 ? "Supportive" : (score < 46 ? "Weak / Red" : "Moderate") };
    });
    const supportiveCount = bhavas.filter((b) => b.score >= 60).length;
    const challengeCount = bhavas.filter((b) => b.score < 50).length;
    const balancePct = Math.round(bhavas.reduce((a, b) => a + b.score, 0) / 12);
    const sections = [
      { name: "Career & Finance (2,6,10,11)", pct: Math.round((bhavas[1].score + bhavas[5].score + bhavas[9].score + bhavas[10].score) / 4) },
      { name: "Health & Vitality (1,6,8)", pct: Math.round((bhavas[0].score + bhavas[5].score + bhavas[7].score) / 3) },
      { name: "Marriage & Family (2,4,7)", pct: Math.round((bhavas[1].score + bhavas[3].score + bhavas[6].score) / 3) },
      { name: "Luck & Spirituality (5,9,12)", pct: Math.round((bhavas[4].score + bhavas[8].score + bhavas[11].score) / 3) }
    ];
    const problems = bhavas.filter((b) => b.score < 52).slice(0, 4).map((b) => ({
      title: `House ${b.house} (${b.label}) · ${b.planet} in ${b.sign}`,
      detail: `Landlord–Tenant pressure creates periodic delays in ${b.label.toLowerCase()}. Needs daily grounding.`
    }));
    const strengths = bhavas.filter((b) => b.score >= 68).slice(0, 4).map((b) => ({
      title: `House ${b.house} (${b.label}) · Strong (${b.score}%)`,
      detail: `Supportive planetary aspect boosts steady progress and protection here.`
    }));
    const remedies = [
      "Daily 108 Naam Jaap using Natural-Hand 18-point method facing East or North-East.",
      "Lal Kitab Upay: Keep a small copper coin in clean flowing water or donate yellow food on Thursday.",
      "Light mustard oil diya every Saturday evening for Saturn stability and debt relief.",
      "Offer fresh water to rising Sun in a copper vessel after bath for Lagna strength."
    ];
    return {
      fullName, dob: dobStr, time: timeStr || "08:30 AM", place: placeStr || "Ludhiana, Punjab",
      ascendant: SIGNS[ascIdx], moonSign: SIGNS[moonIdx],
      dasha: `${PLANET_LIST[Math.floor(rng() * 9)]} Mahadasha · ${PLANET_LIST[Math.floor(rng() * 9)]} Antardasha`,
      balancePct, supportiveCount, challengeCount,
      sections, bhavas, problems, strengths, remedies
    };
  }

  function buildVastuReport(fullName, city, entryDir, seedNum) {
    const rng = mulberry32(seedNum + 101);
    const dirs8 = ["N", "NE", "E", "SE", "S", "SW", "W", "NW"];
    const radar = dirs8.map((d) => ({ dir: d, score: Math.round(35 + rng() * 60) }));
    const elements = [
      { name: "Water (N/NE/NNE)", pct: Math.round(40 + rng() * 55), color: "#0288D1" },
      { name: "Air (E/ENE/ESE)", pct: Math.round(42 + rng() * 52), color: "#2E7D32" },
      { name: "Fire (SE/S/SSE)", pct: Math.round(36 + rng() * 58), color: "#C62828" },
      { name: "Earth (SW/SSW)", pct: Math.round(38 + rng() * 56), color: "#D97706" },
      { name: "Space (W/NW/WNW)", pct: Math.round(45 + rng() * 50), color: "#5C3522" }
    ];
    const harmonyPct = Math.round(radar.reduce((a, b) => a + b.score, 0) / radar.length);
    const entryCode = ["N3", "N4", "E3", "E4", "SE2", "S4", "SW3", "W4", "NW2"][Math.floor(rng() * 9)];
    const auditedItems = [
      { room: "Main Entrance", zone: entryDir || "East (E3)", status: entryCode.includes("S") && entryCode !== "S4" ? "Defect" : "Balanced" },
      { room: "Kitchen Stove", zone: rng() > 0.35 ? "SE (Agni)" : "NE (Water Conflict)", status: rng() > 0.35 ? "Balanced" : "Defect" },
      { room: "Master Bedroom", zone: rng() > 0.3 ? "SW (Stability)" : "NW (Unstable)", status: rng() > 0.3 ? "Balanced" : "Defect" },
      { room: "Primary Toilet", zone: rng() > 0.45 ? "SSW / WNW" : "NE (Major Cut)", status: rng() > 0.45 ? "Balanced" : "Defect" },
      { room: "Mandir / Altar", zone: "NE (Ishaan)", status: "Balanced" }
    ];
    const requiredItems = [
      "Brass Gate Swastik Pair (Main Entry Frame)",
      "Copper Helix Strip (Toilet energy seal)",
      "5-Element Balancing Tape Roll (matching weak zone)",
      "Pure Brass Shree Yantra / Pyramid for NE clarity"
    ];
    return {
      fullName, city: city || "Chandigarh",
      entryCode, entryDir: entryDir || "East",
      harmonyPct, radar, elements, auditedItems, requiredItems,
      vedicNote: "Keep Brahmasthan (center) open, clean, and well-lit without heavy storage.",
      mahavastuNote: `Entrance ${entryCode} aligned with color tape remedy; avoid structural demolition.`,
      fengShuiNote: "Place a 6-rod metal wind chime in NW to strengthen helpful banking/support flows."
    };
  }

  function buildPalmistryReport(fullName, handSide, seedNum) {
    const rng = mulberry32(seedNum + 211);
    const jobPct = Math.round(28 + rng() * 44);
    const bizPct = 100 - jobPct;
    const lines = [
      { name: "Life Line (Vitality)", pct: Math.round(52 + rng() * 42) },
      { name: "Head Line (Focus)", pct: Math.round(48 + rng() * 45) },
      { name: "Heart Line (Emotion)", pct: Math.round(46 + rng() * 46) },
      { name: "Fate Line (Career)", pct: Math.round(42 + rng() * 50) },
      { name: "Sun Line (Recognition)", pct: Math.round(35 + rng() * 55) }
    ];
    const mounts = [
      { name: "Jupiter (Guru)", pct: Math.round(45 + rng() * 48) },
      { name: "Saturn (Shani)", pct: Math.round(42 + rng() * 46) },
      { name: "Apollo (Surya)", pct: Math.round(40 + rng() * 50) },
      { name: "Mercury (Budh)", pct: Math.round(44 + rng() * 48) },
      { name: "Venus (Shukra)", pct: Math.round(50 + rng() * 45) },
      { name: "Moon (Chandra)", pct: Math.round(42 + rng() * 48) }
    ];
    return {
      fullName, handSide: handSide || "Right (Active)",
      jobPct, bizPct,
      careerVerdict: bizPct >= 55 ? "Strong Business / Independent Growth" : (jobPct >= 55 ? "Structured Job / Leadership Track" : "Hybrid Career + Side Venture"),
      marriageLines: rng() > 0.35 ? "1 Clear Deep Line (Stable Bond)" : "1 Secondary + 1 Deep Line (Delayed Stability)",
      childrenLines: `${1 + Math.floor(rng() * 3)} supportive vertical lines on Mercury mount`,
      wristBracelets: `${2 + Math.floor(rng() * 2)} intact Mani Bandha bracelets (strong health foundation)`,
      lines, mounts,
      lalKitabNote: "Mercury mount directly links to House 3/7 speech & trade; Jupiter finger links to House 9 wisdom.",
      remedies: [
        "Wear a clean copper kada or practice daily wrist bracelet Naam Jaap (points 16–18).",
        "Keep nails trimmed and hands clean before lighting the evening lamp.",
        "Avoid rash promises on Tuesdays & Saturdays to protect Fate Line flow."
      ]
    };
  }

  // Indian realistic names & cities for 100 coherent entries
  const FIRST_NAMES = ["Aarav","Vivaan","Aditya","Rohan","Karan","Priya","Ananya","Neha","Simran","Pooja","Rajesh","Suresh","Manoj","Deepak","Harpreet","Gurpreet","Kavita","Sunita","Meera","Vikram","Nikhil","Siddharth","Ritu","Komal","Anjali","Ashok","Ramesh","Sonia","Amit","Sanjay","Divya","Shreya","Tushar","Gaurav","Jaspreet","Manpreet","Bhavna","Jyoti","Tarun","Prakash"];
  const LAST_NAMES = ["Sharma","Verma","Gupta","Patel","Singh","Kaur","Malhotra","Kapoor","Agarwal","Jain","Mehta","Bansal","Arora","Chopra","Sethi","Khanna","Bhatia","Nair","Reddy","Iyer","Desai","Joshi","Tiwari","Mishra","Pandey"];
  const CITIES = ["Ludhiana, Punjab","Chandigarh","Jalandhar, Punjab","Amritsar, Punjab","New Delhi","Noida, UP","Gurugram, Haryana","Jaipur, Rajasthan","Ahmedabad, Gujarat","Mumbai, Maharashtra","Pune, Maharashtra","Bengaluru, Karnataka","Hyderabad, Telangana","Lucknow, UP","Indore, MP","Patiala, Punjab"];
  const CONCERNS_POOL = [
    "Career growth delay & business cash flow imbalance",
    "Marriage harmony & family communication stress",
    "Health recovery, sleep disturbance & low energy",
    "New home Vastu check before griha pravesh",
    "Debt clearance & steady savings stability",
    "Child education focus & overseas study timing",
    "Factory / shop expansion & staff retention",
    "Repeated unexpected expenses & peace of mind"
  ];
  const ENTRY_DIRS = ["North (N3)", "North-East (NE2)", "East (E3)", "East (E4)", "South-East (SE2)", "South (S4)", "West (W4)", "North-West (NW2)"];
  const GROUP_FAMILIES = [
    { id: "GRP-101", name: "Sharma Family Circle", promoter: "Rajesh Sharma", rank: "Gold Promoter" },
    { id: "GRP-102", name: "Punjab Traders Group", promoter: "Harpreet Singh", rank: "Silver Promoter" },
    { id: "GRP-103", name: "Verma Joint Family", promoter: "Suresh Verma", rank: "Life Changer" },
    { id: "GRP-104", name: "Delhi Friends Circle", promoter: "Priya Kapoor", rank: "Bronze Promoter" },
    { id: "GRP-105", name: "Ahmedabad Business Hub", promoter: "Karan Patel", rank: "Starter Promoter" }
  ];

  function seed100FreshEntries() {
    const now = Date.now();
    const rng = mulberry32(20261228);
    const entries = [];
    const tickets = [];
    const jointPayments = [];
    const giftTickets = [];
    const upiRecords = [];
    const sharedCharts = [];
    const groupsMap = {};

    GROUP_FAMILIES.forEach((g) => {
      groupsMap[g.id] = { ...g, memberIds: [], totalPaid: 0, activeClocks: 0 };
    });

    for (let i = 1; i <= 100; i++) {
      const fn = FIRST_NAMES[(i * 7 + Math.floor(rng() * 5)) % FIRST_NAMES.length];
      const ln = LAST_NAMES[(i * 5 + Math.floor(rng() * 7)) % LAST_NAMES.length];
      const fullName = `${fn} ${ln}`;
      const city = CITIES[i % CITIES.length];
      const pkg = SOLUTION_PACKAGES[i % SOLUTION_PACKAGES.length];
      const gender = i % 3 === 0 ? "Female" : "Male";
      const birthYear = 1968 + (i % 34);
      const birthMonth = String(1 + (i % 12)).padStart(2, "0");
      const birthDay = String(1 + ((i * 3) % 28)).padStart(2, "0");
      const dob = `${birthYear}-${birthMonth}-${birthDay}`;
      const birthTime = `${String(5 + (i % 14)).padStart(2, "0")}:${String((i * 11) % 60).padStart(2, "0")}`;
      const phone = `98${String(10000000 + i * 7919).slice(0, 8)}`;
      const email = `${fn.toLowerCase()}.${ln.toLowerCase()}${i}@example.com`;
      const utRef = `UTR2026${String(100000 + i * 317)}`;

      // Status distribution: 18 pending, 17 paymentConfirmed, 47 active confirmed (ticking clock!), 18 completed duration (expired clock!)
      let paymentConfirmed = false;
      let confirmed = false;
      let paymentConfirmedAtMillis = 0;
      let confirmedAtMillis = 0;
      let registeredAtMillis = now - Math.round((i * 0.6 + 1) * DAY_MS);

      if (i <= 18) {
        // Pending
      } else if (i <= 35) {
        // Payment Confirmed (awaiting Order Confirm to start Solution Clock)
        paymentConfirmed = true;
        paymentConfirmedAtMillis = now - Math.round((1 + (i % 4)) * DAY_MS);
      } else if (i <= 82) {
        // Active Confirmed — Live Ticking Solution Clock!
        paymentConfirmed = true;
        confirmed = true;
        const elapsedDays = Math.min(pkg.durationDays - 1, Math.max(0.2, ((i * 3) % Math.max(2, pkg.durationDays - 1))));
        confirmedAtMillis = now - Math.round(elapsedDays * DAY_MS);
        paymentConfirmedAtMillis = confirmedAtMillis - Math.round(0.4 * DAY_MS);
        registeredAtMillis = paymentConfirmedAtMillis - Math.round(0.5 * DAY_MS);
      } else {
        // Completed Duration — Expired Clock!
        paymentConfirmed = true;
        confirmed = true;
        const extraDays = 2 + (i % 12);
        confirmedAtMillis = now - (pkg.durationDays + extraDays) * DAY_MS;
        paymentConfirmedAtMillis = confirmedAtMillis - DAY_MS;
        registeredAtMillis = paymentConfirmedAtMillis - DAY_MS;
      }

      const grp = GROUP_FAMILIES[i % GROUP_FAMILIES.length];
      const entryDir = ENTRY_DIRS[i % ENTRY_DIRS.length];
      const id = `SEED-${String(i).padStart(3, "0")}`;

      const reports = {
        kundli: buildKundliReport(fullName, dob, birthTime, city, i * 17),
        vastu: buildVastuReport(fullName, city, entryDir, i * 23),
        palmistry: buildPalmistryReport(fullName, gender === "Female" ? "Left (Active)" : "Right (Active)", i * 31),
        numerology: buildLoShuReport(fullName, dob, phone, gender)
      };

      const entry = {
        id,
        seeded: true,
        userId: `seed-uid-${i}`,
        ownerEmail: email,
        personName: fullName,
        gender,
        birthDate: dob,
        birthTime,
        birthPlace: city,
        birthDetails: `${dob} ${birthTime} · ${city}`,
        packageId: pkg.id,
        packageTitle: pkg.title,
        priceValue: pkg.price,
        priceLabel: pkg.priceLabel,
        durationDays: pkg.durationDays,
        phoneNumber: phone,
        whatsappNumber: phone,
        emailAddress: email,
        concernsSummary: CONCERNS_POOL[i % CONCERNS_POOL.length],
        notes: `Group: ${grp.id} (${grp.name}) · Promoter: ${grp.promoter}`,
        groupId: grp.id,
        promoterName: grp.promoter,
        paymentReference: paymentConfirmed ? utRef : (i % 2 === 0 ? utRef : ""),
        gpayNumber: GPAY_NUMBER,
        paymentConfirmed,
        paymentConfirmedAtMillis,
        confirmed,
        confirmedAtMillis,
        registeredAtMillis,
        reportsStopped: i > 94,
        reports
      };
      entries.push(entry);

      groupsMap[grp.id].memberIds.push(id);
      if (paymentConfirmed) groupsMap[grp.id].totalPaid += pkg.price;
      if (confirmed && (confirmedAtMillis + pkg.durationDays * DAY_MS) > now) groupsMap[grp.id].activeClocks++;

      // Tickets Pending (~12)
      if (i % 8 === 0) {
        tickets.push({
          id: `TKT-${String(i).padStart(3, "0")}`,
          entryId: id,
          personName: fullName,
          packageTitle: pkg.title,
          type: i % 16 === 0 ? "Vastu Zone Review" : "Remedy Clarification",
          note: i % 16 === 0 ? "Client requested Kitchen & NE photo re-check." : "Question about daily 108 Naam Jaap timing.",
          status: i > 64 ? "Resolved" : "Pending",
          createdAtMillis: now - (i % 9) * DAY_MS
        });
      }

      // Joint Payments (~8 overpayment progress cases)
      if (i >= 19 && i <= 26) {
        const received = Math.round(pkg.price * (1.1 + (i % 3) * 0.25));
        jointPayments.push({
          id: `JNT-${String(i).padStart(3, "0")}`,
          entryId: id,
          personName: fullName,
          groupId: grp.id,
          packageLabel: `${pkg.shortTitle} (${pkg.priceLabel})`,
          expectedAmount: pkg.price,
          receivedAmount: received,
          overpaidPct: Math.min(200, Math.round((received / pkg.price) * 100)),
          utr: utRef,
          status: "Overpayment Pending Split"
        });
      }

      // Gift Bonus Tickets (~10)
      if (i % 10 === 5) {
        giftTickets.push({
          id: `GFT-${String(i).padStart(3, "0")}`,
          entryId: id,
          personName: fullName,
          rewardType: i % 20 === 5 ? "Extra 7 Days Blessing Check" : "Complimentary Vastu Mini-PDF",
          earnedVia: `Referral under ${grp.id}`,
          status: i > 55 ? "Delivered" : "Pending",
          createdAtMillis: now - (i % 7) * DAY_MS
        });
      }

      // Manual UPI Records (~45 matched + unmatched)
      if (i <= 45) {
        upiRecords.push({
          id: `UPI-${String(i).padStart(3, "0")}`,
          seeded: true,
          referenceNumber: utRef,
          payerName: fullName,
          amountText: pkg.priceLabel,
          sourceFile: "GPay-Statement-Dec2026.pdf",
          notes: i <= 35 ? "Auto-matched against Master DB" : "Uploaded statement entry (review)",
          matched: i <= 35,
          createdAtMillis: now - (i % 14) * DAY_MS
        });
      }

      // Shared Natal Charts (~25)
      if (i % 4 === 0) {
        sharedCharts.push({
          id: `CHT-${String(i).padStart(3, "0")}`,
          seeded: true,
          personName: fullName,
          ownerEmail: email,
          birthDetails: `${dob} ${birthTime} · ${city}`,
          ascendant: reports.kundli.ascendant,
          moonSign: reports.kundli.moonSign,
          seenByAdmin: i > 52,
          createdAtMillis: now - (i % 10) * DAY_MS
        });
      }
    }

    const bundle = {
      seededAtMillis: now,
      entries,
      tickets,
      jointPayments,
      giftTickets,
      groups: Object.values(groupsMap),
      upiRecords,
      sharedCharts
    };

    try {
      global.localStorage.setItem(SEED_STORAGE_KEY, JSON.stringify(bundle));
    } catch (e) {
      // ignore storage quota errors gracefully
    }
    return bundle;
  }

  function loadSeededData() {
    try {
      const raw = global.localStorage.getItem(SEED_STORAGE_KEY);
      if (!raw) return null;
      const parsed = JSON.parse(raw);
      return parsed && Array.isArray(parsed.entries) ? parsed : null;
    } catch (e) {
      return null;
    }
  }

  function saveSeededData(bundle) {
    try {
      global.localStorage.setItem(SEED_STORAGE_KEY, JSON.stringify(bundle));
    } catch (e) {
      // ignore
    }
  }

  function clearSeededData() {
    try {
      global.localStorage.removeItem(SEED_STORAGE_KEY);
    } catch (e) {
      // ignore
    }
  }

  function formatCountdown(targetMillis, nowMillis) {
    const rem = targetMillis - (nowMillis || Date.now());
    const expired = rem <= 0;
    const abs = Math.abs(rem);
    const days = Math.floor(abs / DAY_MS);
    const hrs = Math.floor((abs % DAY_MS) / 3600000);
    const mins = Math.floor((abs % 3600000) / 60000);
    const secs = Math.floor((abs % 60000) / 1000);
    const pad = (v) => String(v).padStart(2, "0");
    return {
      expired,
      text: `${days}d ${pad(hrs)}h ${pad(mins)}m ${pad(secs)}s`,
      remainingMs: rem
    };
  }

  global.AstrolabeData = {
    OWNER_EMAIL,
    GPAY_NUMBER,
    UPI_ID,
    DAY_MS,
    SOLUTION_PACKAGES,
    VASTU_16_ZONES,
    VASTU_CATALOGUE,
    PALM_DOT_NAMES,
    PALM_DOT_COORDS,
    TAROT_DECK,
    DAILY_SUVICHAR,
    getTodayPanchang,
    buildLoShuReport,
    buildKundliReport,
    buildVastuReport,
    buildPalmistryReport,
    seed100FreshEntries,
    loadSeededData,
    saveSeededData,
    clearSeededData,
    formatCountdown
  };
})(typeof window !== "undefined" ? window : globalThis);
