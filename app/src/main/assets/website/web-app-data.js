/* Astrolab△E — Complete Domain Data, Engines & 100-Entry Seeder
 * Exact parity with Android Kotlin engines:
 * - SolutionPackages.kt (exact prices ₹200 / ₹400 / ₹1000 / ₹1800 / ₹3000)
 * - DiscountSchemeConfig.kt & DiscountClockManager.kt (2-stage 24h clock + Admin % toggle)
 * - GroupPromoterSystem.kt (Member 0%, Promoter 10%, Society Helper 20%, Life Changer 30%)
 * - FamilyPackageEngine.kt (5x 3M+ within 24h unlocks combined Family Kundli/Vastu + Bonus Palm)
 * - GiftBonusTicket.kt (GB-###-#### tickets with locked UPI ref)
 * - MasterDbTestDataSeeder.kt (Bhuvnesh Gupta 30%, Rajesh Malhotra 20%, Anita Kapoor 10%)
 */
(function (global) {
  "use strict";

  const OWNER_EMAIL = "888healthcaresystems@gmail.com";
  const GPAY_NUMBER = "9855892912";
  const UPI_ID = "888healthcaresystems@okicici";
  const SEED_STORAGE_KEY = "astrolabe_web_state_v2";
  const DAY_MS = 86400000;
  const HOUR_MS = 3600000;
  const MIN_PACKAGES_FOR_PROMOTER = 5;
  const SOCIETY_HELPER_THRESHOLD = 10;
  const LIFE_CHANGER_THRESHOLD = 30;
  const REQUIRED_SAVES_FOR_DISCOUNT = 5;
  const MAX_DISCOUNTED_PAYMENTS = 5;

  const DISCLAIMER_EN = "Disclaimer: This is a complementary gift coupon and can be cancelled or stopped without prior notice.";
  const DISCLAIMER_HI = "अस्वीकरण: यह एक मानार्थ (Complementary) गिफ्ट कूपन है और बिना पूर्व सूचना के रद्द या बंद किया जा सकता है।";

  const SOLUTION_PACKAGES = [
    { id: "starter", order: 1, title: "1. Starter Pack · 2 Weeks", shortTitle: "Starter · 2W", durationDays: 14, price: 200, priceLabel: "Rs 200", tagline: "Quick 14-day kickstart with Kundli, Vastu & daily Jaap guidance." },
    { id: "one_month", order: 2, title: "2. One Month Pack", shortTitle: "1 Month", durationDays: 28, price: 400, priceLabel: "Rs 400", tagline: "28-day lunar cycle alignment across all 9 planets & home zones." },
    { id: "three_months", order: 3, title: "3. Three Months Pack", shortTitle: "3 Months", durationDays: 84, price: 1000, priceLabel: "Rs 1000", tagline: "84-day deep transformation with Lal Kitab, Vastu & Jaap cycles." },
    { id: "six_months", order: 4, title: "4. Six Months Pack", shortTitle: "6 Months", durationDays: 168, price: 1800, priceLabel: "Rs 1800", tagline: "168-day sustained cosmic protection & periodic progress checks." },
    { id: "one_year", order: 5, title: "5. One Year Pack", shortTitle: "1 Year", durationDays: 365, price: 3000, priceLabel: "Rs 3000", tagline: "Full 365-day annual shield covering every transit & festival." }
  ];

  // Exact Java-style string hashCode for deterministic IDs matching Android
  function javaHash(str) {
    let h = 0;
    for (let i = 0; i < str.length; i++) {
      h = ((h << 5) - h + str.charCodeAt(i)) | 0;
    }
    return Math.abs(h);
  }

  function groupIdFromEmail(email) {
    const clean = String(email || "").trim().toLowerCase();
    if (!clean) return "GRP-UNASSIGNED";
    const hash = (javaHash(clean) % 9000) + 1000;
    const local = clean.split("@")[0].replace(/[^a-z0-9]/gi, "").toUpperCase();
    return `GRP-${local.slice(0, 3).padEnd(3, "G")}${hash}`;
  }

  function promoterIdForGroup(groupId) {
    const clean = String(groupId || "").trim().toUpperCase();
    if (!clean || clean === "GRP-UNASSIGNED") return "PRM-0000";
    const suffix = clean.replace(/^GRP-/, "").replace(/[^A-Z0-9]/g, "");
    const hash = (javaHash(`PROMOTER|${clean}`) % 900) + 100;
    return `PRM-${suffix.slice(0, 3).padEnd(3, "P")}${hash}`;
  }

  function isSchemeEligiblePkg(pkgId, durationDays) {
    const l = String(pkgId || "").toLowerCase();
    return l === "three_months" || l === "six_months" || l === "one_year" || Number(durationDays) >= 84;
  }

  function commissionPercentForSequence(seq) {
    if (seq <= 0) return 0;
    if (seq <= SOCIETY_HELPER_THRESHOLD) return 10;
    if (seq <= LIFE_CHANGER_THRESHOLD) return 20;
    return 30;
  }

  function rankForCounts(isQualified, refCount) {
    if (!isQualified) return { code: "MEMBER", titleEn: "Member", titleHi: "सदस्य", pct: 0, color: "#7D5A44" };
    if (refCount > LIFE_CHANGER_THRESHOLD) return { code: "LIFE_CHANGER", titleEn: "Life Changer", titleHi: "लाइफ चेंजर", pct: 30, color: "#1B8A4E" };
    if (refCount > SOCIETY_HELPER_THRESHOLD) return { code: "SOCIETY_HELPER", titleEn: "Society Helper", titleHi: "सोसाइटी हेल्पर", pct: 20, color: "#D97706" };
    return { code: "PROMOTER", titleEn: "Promoter", titleHi: "प्रमोटर", pct: 10, color: "#0288D1" };
  }

  function generateGiftCouponCode(promoterId, seq, entryKey) {
    const cp = String(promoterId || "").replace(/^PRM-/, "").replace(/[^A-Z0-9]/gi, "").slice(0, 4).padEnd(4, "A");
    const hash = (javaHash(`${promoterId}|${seq}|${entryKey}`) % 900) + 100;
    return `GFT-${cp}-${String(seq).padStart(2, "0")}${hash}`;
  }

  function buildReferenceLink(promoterId, senderName) {
    const cid = String(promoterId || "").trim().toUpperCase();
    const base = "https://gen-lang-client-0521164729.web.app/";
    return senderName ? `${base}?ref=${cid}&name=${encodeURIComponent(senderName.trim())}` : `${base}?ref=${cid}`;
  }

  function computeDiscountConfigActive(cfg, nowMillis) {
    if (!cfg || !cfg.isActive) return false;
    const now = nowMillis || Date.now();
    const startOk = !cfg.fromDateMillis || now >= cfg.fromDateMillis;
    const endOk = !cfg.toDateMillis || now <= (cfg.toDateMillis + DAY_MS - 1);
    return startOk && endOk;
  }

  function discountPrice(basePrice, pct) {
    const safe = Math.max(0, Math.min(95, Number(pct) || 0));
    return Math.floor((Number(basePrice) * (100 - safe)) / 100);
  }

  function evaluateDiscountClock(state, nowMillis) {
    const now = nowMillis || Date.now();
    const st = state || { firstSaveAtMillis: 0, savedCount: 0, unlocked: false, firstDiscountedPaymentAtMillis: 0, discountedPaymentsCount: 0 };
    if (st.unlocked) {
      if (st.discountedPaymentsCount >= MAX_DISCOUNTED_PAYMENTS) {
        return { phase: "COMPLETED_MAX_PAYMENTS", eligible: false, savedCount: st.savedCount, paidCount: st.discountedPaymentsCount, remMs: 0, label: "5/5 Discounted Orders Completed" };
      }
      if (!st.firstDiscountedPaymentAtMillis) {
        return { phase: "UNLOCKED_WAITING_FIRST_PAYMENT", eligible: true, savedCount: st.savedCount, paidCount: 0, remMs: DAY_MS, label: "UNLOCKED · 5 Discounted Orders Ready!" };
      }
      const rem = (st.firstDiscountedPaymentAtMillis + DAY_MS) - now;
      if (rem > 0) return { phase: "DISCOUNT_PAYMENT_WINDOW_ACTIVE", eligible: true, savedCount: st.savedCount, paidCount: st.discountedPaymentsCount, remMs: rem, label: `ACTIVE · ${MAX_DISCOUNTED_PAYMENTS - st.discountedPaymentsCount} Discounted Orders Left` };
      return { phase: "EXPIRED_PAYMENT_WINDOW", eligible: false, savedCount: st.savedCount, paidCount: st.discountedPaymentsCount, remMs: 0, label: "24h Payment Window Expired" };
    }
    if (!st.firstSaveAtMillis || !st.savedCount) {
      return { phase: "NOT_STARTED", eligible: false, savedCount: 0, paidCount: 0, remMs: DAY_MS, label: "Save 5 Kundli/Vastu inside 24h to unlock Discount!" };
    }
    const rem = (st.firstSaveAtMillis + DAY_MS) - now;
    if (rem > 0) return { phase: "COLLECTING_SAVES", eligible: false, savedCount: st.savedCount, paidCount: 0, remMs: rem, label: `${st.savedCount}/5 Saves Collected — ${5 - st.savedCount} left in 24h` };
    return { phase: "EXPIRED_SAVES_WINDOW", eligible: false, savedCount: 0, paidCount: 0, remMs: 0, label: "24h Save Window Expired — Start Fresh" };
  }

  function evaluateFamily5x3m(groupEntries) {
    const elig = groupEntries.filter((e) => Number(e.durationDays) >= 84).sort((a, b) => (a.registeredAtMillis || 0) - (b.registeredAtMillis || 0));
    let best = [];
    let left = 0;
    for (let right = 0; right < elig.length; right++) {
      while ((elig[right].registeredAtMillis || 0) - (elig[left].registeredAtMillis || 0) > DAY_MS) left++;
      if (right - left + 1 > best.length) best = elig.slice(left, right + 1);
    }
    return { isQualified: best.length >= 5, count: Math.min(5, best.length), qualifying: best.slice(0, 5) };
  }

  function computeAllGroupSummaries(entries, nowMillis) {
    const now = nowMillis || Date.now();
    const byGroup = new Map();
    entries.forEach((e) => {
      const gid = (e.groupId && String(e.groupId).trim().toUpperCase()) || groupIdFromEmail(e.groupEmail || e.ownerEmail || e.emailAddress);
      if (!byGroup.has(gid)) byGroup.set(gid, []);
      byGroup.get(gid).push(e);
    });

    const summaries = [];
    byGroup.forEach((gEntries, gid) => {
      const email = (gEntries.find((e) => e.groupEmail || e.ownerEmail || e.emailAddress) || {}).groupEmail
        || (gEntries[0] && (gEntries[0].ownerEmail || gEntries[0].emailAddress)) || "";
      const purchasedCount = gEntries.length;
      const threeMPlusCount = gEntries.filter((e) => isSchemeEligiblePkg(e.packageId, e.durationDays)).length;
      const family5 = evaluateFamily5x3m(gEntries);
      const isQualified = gid !== "GRP-UNASSIGNED" && (purchasedCount >= MIN_PACKAGES_FOR_PROMOTER || threeMPlusCount >= MIN_PACKAGES_FOR_PROMOTER);
      const promoterId = isQualified ? promoterIdForGroup(gid) : null;

      // Repeat history & testimonies
      const repeats = [];
      let hasRepeat3mAfterComplete = false;
      const byName = new Map();
      gEntries.forEach((e) => {
        const k = (e.recordKey || e.personName || "").trim().toUpperCase();
        if (!byName.has(k)) byName.set(k, []);
        byName.get(k).push(e);
      });
      byName.forEach((recs) => {
        const sorted = recs.sort((a, b) => (a.registeredAtMillis || 0) - (b.registeredAtMillis || 0));
        if (sorted.length >= 2) {
          for (let i = 1; i < sorted.length; i++) {
            const cur = sorted[i], prev = sorted[i - 1];
            const prevEnd = (prev.confirmedAtMillis || prev.registeredAtMillis || 0) + (Number(prev.durationDays) || 14) * DAY_MS;
            const is3m = isSchemeEligiblePkg(cur.packageId, cur.durationDays);
            if (prevEnd <= now && is3m) hasRepeat3mAfterComplete = true;
            repeats.push({ name: cur.personName, cycle: i + 1, prevPkg: prev.packageTitle, currPkg: cur.packageTitle, testimony: cur.testimony || "", is3m });
          }
        }
      });

      // Referred entries using this promoterId
      const referred = promoterId
        ? entries.filter((e) => String(e.promoterRef || "").trim().toUpperCase() === promoterId).sort((a, b) => (a.registeredAtMillis || 0) - (b.registeredAtMillis || 0))
        : [];
      let seq = 0;
      const referralRecords = referred.map((e) => {
        const elig = isSchemeEligiblePkg(e.packageId, e.durationDays);
        const s = elig ? ++seq : 0;
        const amt = Number(e.priceValue) || Number(String(e.priceLabel || "").replace(/\D/g, "")) || 0;
        const pct = elig ? commissionPercentForSequence(s) : 0;
        const bonusInr = elig ? Math.floor((amt * pct) / 100) : 0;
        const confirmed = Boolean(e.paymentConfirmed || e.confirmed);
        return {
          entryId: e.id, refereeName: e.personName, packageTitle: e.packageTitle, priceInr: amt,
          seq: s, pct, bonusInr, isEligible: elig, isConfirmed: confirmed,
          coupon: elig ? generateGiftCouponCode(promoterId, s, e.id) : "N/A",
          status: !elig ? "Ineligible (<3M)" : (confirmed ? "Coupon Active" : "Pending")
        };
      });

      const qualifiedRefCount = referralRecords.filter((r) => r.isEligible).length;
      const totalEarned = referralRecords.filter((r) => r.isEligible && r.isConfirmed).reduce((a, r) => a + r.bonusInr, 0);
      const pendingBonus = referralRecords.filter((r) => r.isEligible && !r.isConfirmed).reduce((a, r) => a + r.bonusInr, 0);
      const rank = rankForCounts(isQualified, qualifiedRefCount);
      const selfName = gEntries[0]?.personName || email.split("@")[0] || "Client";
      const rankUnlocked = isQualified && (hasRepeat3mAfterComplete || threeMPlusCount >= MIN_PACKAGES_FOR_PROMOTER || family5.isQualified);

      summaries.push({
        groupId: gid, email, selfName, purchasedCount, threeMPlusCount,
        isQualified, promoterId, rank, rankUnlocked,
        referenceLink: promoterId ? buildReferenceLink(promoterId, selfName) : null,
        qualifiedRefCount, totalEarned, pendingBonus,
        activeClocks: gEntries.filter((e) => e.confirmed && ((e.confirmedAtMillis || 0) + (Number(e.durationDays) || 14) * DAY_MS) > now).length,
        totalPaid: gEntries.filter((e) => e.paymentConfirmed || e.confirmed).reduce((a, e) => a + (Number(e.priceValue) || Number(String(e.priceLabel || "").replace(/\D/g, "")) || 0), 0),
        family5, repeats, referralRecords: referralRecords.reverse(),
        members: [...new Set(gEntries.map((e) => e.personName))]
      });
    });

    return summaries.sort((a, b) => (b.isQualified - a.isQualified) || (b.qualifiedRefCount - a.qualifiedRefCount) || (b.purchasedCount - a.purchasedCount));
  }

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

  const DEFAULT_VASTU_CATALOGUE = [
    { cat: "1. Pyramids & Yantras", items: [
      { sku: "PYR-01", name: "Copper Vastu Pyramid (3x3)", price: 450, qty: 24, zone: "Center / SW" },
      { sku: "PYR-02", name: "Brass Shree Yantra (Energized)", price: 850, qty: 16, zone: "NE / Altar" },
      { sku: "PYR-03", name: "Kuber Yantra Plate", price: 380, qty: 30, zone: "North" }
    ]},
    { cat: "2. Metal Strips & Helix", items: [
      { sku: "MTL-01", name: "Copper Helix Strip (Toilet Cut)", price: 520, qty: 42, zone: "SE" },
      { sku: "MTL-02", name: "Stainless Steel Strip (10 ft)", price: 390, qty: 35, zone: "West / NW" },
      { sku: "MTL-03", name: "Brass Floor Strip (10 ft)", price: 610, qty: 20, zone: "SW" },
      { sku: "MTL-04", name: "Aluminium Strip (Water Balance)", price: 340, qty: 28, zone: "North" }
    ]},
    { cat: "3. Swastiks & Door Frames", items: [
      { sku: "SWS-01", name: "Brass Gate Swastik Pair", price: 320, qty: 58, zone: "Main Entry" },
      { sku: "SWS-02", name: "Copper 3D Swastik Shield", price: 480, qty: 22, zone: "Main Entry" },
      { sku: "SWS-03", name: "Panchdhatu Toran Strip", price: 720, qty: 14, zone: "North / East" }
    ]},
    { cat: "4. Elemental Tapes (5 Colors)", items: [
      { sku: "TPE-01", name: "Blue Water Tape (2 inch)", price: 180, qty: 80, zone: "N / NE" },
      { sku: "TPE-02", name: "Green Air Tape (2 inch)", price: 180, qty: 75, zone: "E / ENE" },
      { sku: "TPE-03", name: "Red Fire Tape (2 inch)", price: 180, qty: 70, zone: "SE / S" },
      { sku: "TPE-04", name: "Yellow Earth Tape (2 inch)", price: 180, qty: 65, zone: "SW" },
      { sku: "TPE-05", name: "White Space Tape (2 inch)", price: 180, qty: 72, zone: "W / NW" }
    ]},
    { cat: "5. Crystals & Geodes", items: [
      { sku: "CRY-01", name: "Amethyst Geode Cluster", price: 1250, qty: 9, zone: "NE" },
      { sku: "CRY-02", name: "Rose Quartz Pair", price: 650, qty: 18, zone: "SW" },
      { sku: "CRY-03", name: "Citrine Wealth Tree", price: 890, qty: 12, zone: "SE / N" }
    ]},
    { cat: "6. Brass Animals & Idols", items: [
      { sku: "IDL-01", name: "Brass Kamdhenu Cow & Calf", price: 980, qty: 11, zone: "ESE" },
      { sku: "IDL-02", name: "Running Horses Frame (7)", price: 750, qty: 15, zone: "South" },
      { sku: "IDL-03", name: "Pair of Love Birds (Brass)", price: 640, qty: 17, zone: "SW" }
    ]},
    { cat: "7. Mirrors & Feng Shui", items: [
      { sku: "MRR-01", name: "Convex Bagua Mirror", price: 360, qty: 26, zone: "Exterior" },
      { sku: "MRR-02", name: "6-Rod Metal Wind Chime", price: 540, qty: 21, zone: "NW / W" }
    ]},
    { cat: "8. Sacred Salt & Camphor", items: [
      { sku: "SLT-01", name: "Himalayan Rock Salt Lamp", price: 780, qty: 19, zone: "SW / Bath" },
      { sku: "SLT-02", name: "Bhimseni Camphor Jar (250g)", price: 320, qty: 44, zone: "All Zones" }
    ]},
    { cat: "9. Havan & Samagri Kits", items: [
      { sku: "HVN-01", name: "Navgrah Special Havan Kit", price: 680, qty: 30, zone: "Center / NE" },
      { sku: "HVN-02", name: "Vastu Shanti Samagri Pack", price: 550, qty: 25, zone: "All Zones" }
    ]},
    { cat: "10. Rudraksha & Malas", items: [
      { sku: "RDR-01", name: "5-Mukhi Rudraksha Mala", price: 950, qty: 14, zone: "Personal" },
      { sku: "RDR-02", name: "Tulsi 108 Jaap Mala", price: 220, qty: 50, zone: "Personal" }
    ]},
    { cat: "11. Copper & Brass Vessels", items: [
      { sku: "COP-01", name: "Pure Copper Water Kalash", price: 490, qty: 29, zone: "NE / Altar" },
      { sku: "COP-02", name: "Brass Surya Arghya Lota", price: 420, qty: 31, zone: "East" }
    ]},
    { cat: "12. Gem & Bracelet Remedies", items: [
      { sku: "GEM-01", name: "7-Chakra Natural Bracelet", price: 590, qty: 23, zone: "Personal" },
      { sku: "GEM-02", name: "Pyrite Money Bracelet", price: 750, qty: 18, zone: "Personal" }
    ]},
    { cat: "13. Energy Enhancer Paintings", items: [
      { sku: "ART-01", name: "Green Forest Pathway Canvas", price: 920, qty: 12, zone: "N / NE" },
      { sku: "ART-02", name: "Golden Sunrise Canvas", price: 920, qty: 14, zone: "East" }
    ]}
  ];

  const PALM_DOT_NAMES = [
    "Index Base", "Index Middle", "Index Tip", "Middle Base", "Middle Middle", "Middle Tip",
    "Ring Base", "Ring Middle", "Ring Tip", "Little Base", "Little Middle", "Little Tip",
    "Thumb Lower", "Thumb Upper", "Thumb Tip", "Wrist 1st Bracelet", "+2 Fingers Above Wrist", "+4 Fingers Above Wrist"
  ];
  const PALM_DOT_COORDS = [
    [58.5,32.5],[59.0,24.5],[59.6,16.2],[49.3,30.5],[49.0,21.8],[48.6,13.2],
    [40.2,33.0],[39.6,25.2],[39.2,17.5],[31.5,39.5],[29.8,33.5],[28.5,27.0],
    [70.8,54.2],[75.2,47.8],[81.6,41.5],[49.6,72.2],[50.2,82.2],[50.8,92.2]
  ];

  const TAROT_DECK = [
    { name: "The Fool", nameHi: "द फूल (नई शुरुआत)", arcana: "Major 0", symbol: "🌟", meaning: "A leap of pure faith opens a fresh karmic road.", uprightEn: "New beginnings, innocent trust, fresh journey, unexpected opportunity.", uprightHi: "नई शुरुआत, निश्छल विश्वास, नई यात्रा और अनपेक्षित अवसर।", reversedEn: "Recklessness, skipping preparation, scattered direction.", reversedHi: "जल्दबाज़ी, बिना तैयारी निर्णय और दिशाहीनता।", remedy: "Pause 10 minutes before signing new commitments.", remedyEn: "Write down 3 practical steps before taking your leap.", remedyHi: "कोई बड़ा कदम उठाने से पहले 3 व्यावहारिक चरण लिखें।" },
    { name: "The Magician", nameHi: "द मैजिशियन (इच्छाशक्ति)", arcana: "Major I", symbol: "✨", meaning: "All four tools—mind, speech, action, devotion—are ready in your hands.", uprightEn: "Manifestation, resourcefulness, skill, focused intention.", uprightHi: "मन, वाणी, कर्म और श्रद्धा की पूर्ण शक्ति से लक्ष्य सिद्धि।", reversedEn: "Unfocused energy, delayed action, self-doubt.", reversedHi: "बिखरी ऊर्जा, टालमटोल और आत्म-संदेह।", remedy: "Write one clear 28-day goal and align actions daily.", remedyEn: "Write one clear 28-day goal and act on it every morning.", remedyHi: "एक स्पष्ट 28-दिवसीय लक्ष्य लिखें और प्रतिदिन सुबह उस पर कार्य करें।" },
    { name: "The High Priestess", nameHi: "द हाई प्रीस्टेस (अंतर्ज्ञान)", arcana: "Major II", symbol: "🌙", meaning: "Silence reveals truths that loud debate conceals.", uprightEn: "Deep intuition, inner wisdom, hidden truths surfacing calmly.", uprightHi: "गहरा अंतर्ज्ञान, आंतरिक विवेक और छुपी सच्चाई का शांत प्रकटीकरण।", reversedEn: "Ignoring gut instincts, overthinking external noise.", reversedHi: "अंतर्मन की अनदेखी और बाहरी शोर में उलझना।", remedy: "Spend 15 quiet minutes before sunrise without phone.", remedyEn: "Observe 15 minutes of screen-free silence near North-East.", remedyHi: "ईशान कोण में बिना फोन के 15 मिनट शांत ध्यान करें।" },
    { name: "The Empress", nameHi: "द एम्प्रेस (समृद्धि)", arcana: "Major III", symbol: "🌸", meaning: "Abundance, emotional harmony, creative growth, and nurturing home peace.", uprightEn: "Fertility, abundance, family warmth, creative blooming.", uprightHi: "समृद्धि, पारिवारिक स्नेह, रचनात्मक विकास और घर में शांति।", reversedEn: "Neglecting self-care, creative block, over-giving.", reversedHi: "स्वयं की उपेक्षा, रचनात्मक रुकावट और अत्यधिक थकान।", remedy: "Place fresh flowers in North-West or living area.", remedyEn: "Place fresh flowers in the living area and honor mother/elders.", remedyHi: "बैठक कक्ष में ताज़े फूल रखें और माता/बड़ों का सम्मान करें।" },
    { name: "The Emperor", nameHi: "द एम्परर (स्थिरता)", arcana: "Major IV", symbol: "👑", meaning: "Order, discipline, and steady leadership protect your house.", uprightEn: "Structure, authority, long-term stability, wise protection.", uprightHi: "अनुशासन, नेतृत्व, दीर्घकालिक स्थिरता और मजबूत सुरक्षा।", reversedEn: "Rigidity, anger under pressure, controlling habits.", reversedHi: "कठोरता, तनाव में क्रोध और नियंत्रण की अधिकता।", remedy: "Maintain a clean study/work desk facing East or North.", remedyEn: "Declutter your work desk and follow a fixed sleep schedule.", remedyHi: "कार्य मेज़ व्यवस्थित रखें और नियमित दिनचर्या अपनाएँ।" },
    { name: "The Hierophant", nameHi: "द हाइरोफैंट (गुरु मार्गदर्शन)", arcana: "Major V", symbol: "🪔", meaning: "Traditional wisdom, mentors, and honest vows steady the mind.", uprightEn: "Spiritual mentorship, sacred traditions, family blessings.", uprightHi: "आध्यात्मिक मार्गदर्शन, परंपरा का सम्मान और पारिवारिक आशीर्वाद।", reversedEn: "Blind rigidity, skipping ethical duties.", reversedHi: "अनावश्यक ज़िद और नैतिक कर्तव्यों की अनदेखी।", remedy: "Apply a small saffron/turmeric tilak on Thursdays.", remedyEn: "Seek advice from a trusted elder or mentor before deciding.", remedyHi: "गुरुवार को हल्दी/केसर तिलक लगाएँ और बड़ों से सलाह लें।" },
    { name: "The Lovers", nameHi: "द लवर्स (सद्भाव और चयन)", arcana: "Major VI", symbol: "💞", meaning: "Heart-aligned choices bring harmony in partnership and purpose.", uprightEn: "Soul harmony, honest commitment, aligned partnerships.", uprightHi: "रिश्तों में सामंजस्य, सच्चा विश्वास और सही जीवन-चयन।", reversedEn: "Miscommunication, torn priorities, imbalance.", reversedHi: "संवाद की कमी, उलझी प्राथमिकताएँ और असंतुलन।", remedy: "Speak with patience and gratitude to loved ones today.", remedyEn: "Listen fully before responding in close relationships.", remedyHi: "निकट संबंधों में प्रतिक्रिया से पहले पूरी बात शांति से सुनें।" },
    { name: "The Chariot", nameHi: "द चेरियट (विजय रथ)", arcana: "Major VII", symbol: "🏇", meaning: "Focused willpower overcomes scattered energy; travel or promotion favored.", uprightEn: "Determination, momentum, career victory, purposeful travel.", uprightHi: "दृढ़ इच्छाशक्ति, गति, करियर में विजय और शुभ यात्रा।", reversedEn: "Burnout, opposing impulses, delayed travel.", reversedHi: "थकान, परस्पर विरोधी विचार और यात्रा में देरी।", remedy: "Keep your East zone clutter-free for 7 days.", remedyEn: "Keep the East zone open and bright for 7 days.", remedyHi: "7 दिनों तक घर का पूर्व (East) भाग स्वच्छ व प्रकाशमान रखें।" },
    { name: "Strength", nameHi: "स्ट्रेंथ (आत्मबल)", arcana: "Major VIII", symbol: "🦁", meaning: "Gentle persistence conquers obstacles faster than anger or hurry.", uprightEn: "Courage, quiet resilience, compassion, inner mastery.", uprightHi: "साहस, शांत धैर्य, करुणा और स्वयं पर नियंत्रण।", reversedEn: "Self-doubt, impatience, emotional fatigue.", reversedHi: "आत्म-संदेह, अधीरता और भावनात्मक थकावट।", remedy: "Practice calm breath during tough family talks.", remedyEn: "Take 9 slow deep breaths before answering conflict.", remedyHi: "कठिन संवाद से पहले 9 गहरी शांत साँसें लें।" },
    { name: "The Hermit", nameHi: "द हर्मिट (आत्ममंथन)", arcana: "Major IX", symbol: "🕯️", meaning: "Pause for deep inner guidance before signing major commitments.", uprightEn: "Inner lantern, wise solitude, research, spiritual clarity.", uprightHi: "आंतरिक प्रकाश, शांत एकांत, गहन अध्ययन और आध्यात्मिक स्पष्टता।", reversedEn: "Over-isolation, avoiding necessary help.", reversedHi: "अत्यधिक अलगाव और आवश्यक सहायता से बचना।", remedy: "Spend 10 quiet minutes reviewing your true priority.", remedyEn: "Journal 3 honest lessons from the last month.", remedyHi: "पिछले महीने से सीखे 3 सच्चे सबक डायरी में लिखें।" },
    { name: "Wheel of Fortune", nameHi: "व्हील ऑफ फॉर्च्यून (भाग्य चक्र)", arcana: "Major X", symbol: "☸️", meaning: "A decisive cosmic turning point is arriving in finances and relationships.", uprightEn: "Positive turning point, auspicious timing, expansion.", uprightHi: "सकारात्मक मोड़, शुभ समय और प्रगति के नए द्वार।", reversedEn: "Temporary slowdown, resistance to change.", reversedHi: "अस्थायी ठहराव और बदलाव के प्रति झिझक।", remedy: "Complete 1 full mala (108) of calm Naam Jaap.", remedyEn: "Complete 108 Naam Jaap calmly and welcome timely change.", remedyHi: "शांत मन से 108 नाम जप पूरा करें और शुभ बदलाव स्वीकारें।" },
    { name: "Justice", nameHi: "जस्टिस (न्याय और संतुलन)", arcana: "Major XI", symbol: "⚖️", meaning: "Honest karmic balance brings fair resolution in legal or money matters.", uprightEn: "Fairness, truth revealed, balanced contracts, karmic reward.", uprightHi: "निष्पक्ष न्याय, सत्य की जीत, संतुलित समझौते और कर्म फल।", reversedEn: "Delay in clarity, unfair bias, loose documentation.", reversedHi: "स्पष्टता में देरी, पक्षपात और अधूरे कागज़ात।", remedy: "Review agreements and clear small pending dues.", remedyEn: "Settle small pending promises and document agreements clearly.", remedyHi: "छोटे बकाया वादे पूरे करें और सभी दस्तावेज़ स्पष्ट रखें।" },
    { name: "The Hanged Man", nameHi: "द हैंग्ड मैन (नया दृष्टिकोण)", arcana: "Major XII", symbol: "🔄", meaning: "Surrendering hurry shows a wiser angle hidden in plain sight.", uprightEn: "Fresh perspective, patience, willing pause before breakthrough.", uprightHi: "नया दृष्टिकोण, धैर्य और बड़ी सफलता से पहले का शांत विराम।", reversedEn: "Stuck stubbornness, needless sacrifice.", reversedHi: "व्यर्थ की ज़िद और अनावश्यक तनाव।", remedy: "Let go of forcing one timeline for 48 hours.", remedyEn: "Delay reactive decisions by 48 hours to see clearly.", remedyHi: "स्पष्ट दृष्टि के लिए तात्कालिक निर्णय 48 घंटे के लिए टालें।" },
    { name: "Death", nameHi: "डेथ (नव परिवर्तन)", arcana: "Major XIII", symbol: "🦋", meaning: "An old chapter gracefully closes so healthier energy can enter.", uprightEn: "Transformation, deep clearing, ending stagnant patterns.", uprightHi: "गहरा परिवर्तन, पुरानी रुकावटों का अंत और नवीन ऊर्जा का आगमन।", reversedEn: "Clinging to outdated habits, fear of renewal.", reversedHi: "पुरानी आदतों से चिपके रहना और नए बदलाव का डर।", remedy: "Donate unused clothes or items cleanly this week.", remedyEn: "Declutter and donate unused items to invite fresh energy.", remedyHi: "घर से अनुपयोगी वस्तुएँ हटाएँ व दान करें ताकि नई ऊर्जा आए।" },
    { name: "Temperance", nameHi: "टेम्परेंस (संयम और संतुलन)", arcana: "Major XIV", symbol: "🏺", meaning: "Balance between effort and patience heals money leaks and stress.", uprightEn: "Moderation, healing flow, steady harmony, patience.", uprightHi: "संतुलन, उपचार, धैर्य और शांतिपूर्ण प्रवाह।", reversedEn: "Excess, impatience, uneven energy spending.", reversedHi: "अति, अधीरता और असंतुलित ऊर्जा व्यय।", remedy: "Drink copper-vessel water calmly each morning.", remedyEn: "Keep meals, sleep, and spending gently balanced today.", remedyHi: "ताँबे के पात्र का जल पिएँ और भोजन-नींद-खर्च में संतुलन रखें।" },
    { name: "The Devil", nameHi: "द डेविल (मोह मुक्ति)", arcana: "Major XV", symbol: "⛓️", meaning: "Recognizing an unhelpful habit or attachment breaks its invisible chain.", uprightEn: "Awareness of unhealthy loops, temptation, material fixation.", uprightHi: "हानिकारक आदत की पहचान, प्रलोभन और भौतिक आसक्ति पर ध्यान।", reversedEn: "Breaking free, detox, reclaiming personal power.", reversedHi: "आसक्ति से मुक्ति, शुद्धि और आत्म-शक्ति की वापसी।", remedy: "Fast from one draining habit (scrolling/complaint) today.", remedyEn: "Replace one draining habit with 10 minutes of evening Jaap.", remedyHi: "एक नुकसानदेह आदत की जगह शाम को 10 मिनट नाम जप करें।" },
    { name: "The Tower", nameHi: "द टावर (अचानक जागरण)", arcana: "Major XVI", symbol: "⚡", meaning: "What shakes loose clears room for a stronger, truer foundation.", uprightEn: "Sudden breakthrough, truth clearing weak structures.", uprightHi: "अचानक जागरण और कमज़ोर नींव हटकर मज़बूत निर्माण।", reversedEn: "Avoiding necessary truth, lingering resistance.", reversedHi: "आवश्यक सत्य से बचना और पुराना तनाव ढोना।", remedy: "Light camphor at dusk to calm home vibration.", remedyEn: "Burn pure Bhimseni camphor at dusk and stay grounded.", remedyHi: "संध्या समय भीमसेनी कपूर जलाएँ और मन को स्थिर रखें।" },
    { name: "The Star", nameHi: "द स्टार (आशा और उपचार)", arcana: "Major XVII", symbol: "⭐", meaning: "Renewal of hope, spiritual healing, and silent divine protection.", uprightEn: "Hope renewed, serene faith, healing, quiet blessings.", uprightHi: "नई आशा, शांत श्रद्धा, उपचार और मौन ईश्वरीय कृपा।", reversedEn: "Temporary discouragement, forgetting past victories.", reversedHi: "अस्थायी निराशा और पिछली सफलताओं को भूलना।", remedy: "Light a ghee lamp facing North-East tonight.", remedyEn: "Light a ghee diya in North-East with a grateful wish.", remedyHi: "ईशान कोण में घी का दीपक जलाकर कृतज्ञता व्यक्त करें।" },
    { name: "The Moon", nameHi: "द मून (भावनात्मक स्पष्टता)", arcana: "Major XVIII", symbol: "🌕", meaning: "Dreams and emotions run deep; avoid rushing decisions in fog.", uprightEn: "Subconscious insight, vivid intuition, emotional waves.", uprightHi: "अवचेतन संकेत, गहरी अनुभूति और भावनात्मक संवेदनशीलता।", reversedEn: "Anxiety clearing, illusions dissolving into truth.", reversedHi: "चिंता का शमन और भ्रम के बादल छँटना।", remedy: "Drink water from a silver/glass cup and sleep early.", remedyEn: "Verify facts in daylight before reacting to fears.", remedyHi: "डर पर तुरंत प्रतिक्रिया न दें; चाँदी/काँच के गिलास से जल पिएँ।" },
    { name: "The Sun", nameHi: "द सन (सूर्य प्रकाश और विजय)", arcana: "Major XIX", symbol: "☀️", meaning: "Radiant clarity, family warmth, career recognition, and victory after delay.", uprightEn: "Joy, success, vitality, warmth, public appreciation.", uprightHi: "आनंद, सफलता, उत्तम स्वास्थ्य, मान-सम्मान और उज्ज्वल विजय।", reversedEn: "Delayed brightness, minor ego friction.", reversedHi: "सफलता में थोड़ी देरी और हल्का अहंकार टकराव।", remedy: "Offer water to Surya at sunrise & speak with gratitude.", remedyEn: "Offer morning water to Surya and celebrate small wins.", remedyHi: "प्रातः सूर्य को जल अर्पित करें और कृतज्ञता से बोलें।" },
    { name: "Judgement", nameHi: "जजमेंट (आत्म-जागृति)", arcana: "Major XX", symbol: "🎺", meaning: "A higher calling invites forgiveness, renewal, and purposeful action.", uprightEn: "Awakening, forgiving the past, rising to a clearer calling.", uprightHi: "आत्म-जागृति, अतीत को क्षमा और उच्च उद्देश्य की ओर कदम।", reversedEn: "Harsh self-criticism, hesitating to move on.", reversedHi: "स्वयं पर कठोर आलोचना और आगे बढ़ने में हिचकिचाहट।", remedy: "Forgive one old grudge mentally and release it.", remedyEn: "Release one old resentment to unlock fresh peace.", remedyHi: "एक पुरानी नाराज़गी को मन से क्षमा कर शांति आमंत्रित करें।" },
    { name: "The World", nameHi: "द वर्ल्ड (पूर्णता और सम्मान)", arcana: "Major XXI", symbol: "🌍", meaning: "Completion of a karmic chapter brings peace, closure, and elevation.", uprightEn: "Fulfillment, completion, harmony, long-term reward.", uprightHi: "पूर्णता, लक्ष्य सिद्धि, संतुलन और दीर्घकालिक सम्मान।", reversedEn: "One small loose end left before celebration.", reversedHi: "पूर्ण सफलता से पहले एक छोटा अधूरा कार्य शेष।", remedy: "Thank mentors and elders who carried you forward.", remedyEn: "Finish one small pending task and thank your guides.", remedyHi: "एक छोटा लंबित कार्य पूरा करें और मार्गदर्शकों को धन्यवाद दें।" }
  ];

  const DAILY_SUVICHAR = [
    { source: "Bhagavad Gita", ref: "Chapter 2 · Verse 47", en: "Perform your duty with steady heart, free from anxious attachment to outcomes.", hi: "कर्म करने में ही तुम्हारा अधिकार है, फल की चिंता से मुक्त होकर शांत मन से अपना कर्तव्य निभाओ।", author: "Bhagavad Gita (2.47)", quote: "Perform your duty with steady heart, free from anxious attachment to outcomes." },
    { source: "Ramayana", ref: "Sundara Kand", en: "Where truth, humility, and steady devotion dwell, every impossible ocean becomes a crossing.", hi: "जहाँ सत्य, विनम्रता और अडिग श्रद्धा होती है, वहाँ हर कठिन सागर सहज ही पार हो जाता है।", author: "Shri Ramcharitmanas", quote: "Where truth, humility, and steady devotion dwell, every impossible ocean becomes a crossing." },
    { source: "Guru Granth Sahib", ref: "Japji Sahib", en: "Conquer your restless mind first, and you quietly conquer the whole world.", hi: "मन जीते जग जीत — अपने चंचल मन को साधना ही सबसे बड़ी विजय है।", author: "Sri Guru Nanak Dev Ji", quote: "Conquer your restless mind first, and you quietly conquer the whole world." },
    { source: "Bible", ref: "Proverbs 3:5–6", en: "Trust with your whole heart, stay honest in every path, and your steps will be made straight.", hi: "पूरे हृदय से ईश्वर पर विश्वास रखें और सच्चे मार्ग पर चलें; आपके कदम स्वयं सही दिशा पाएँगे।", author: "Holy Bible · Proverbs 3:5–6", quote: "Trust with your whole heart, stay honest in every path, and your steps will be made straight." },
    { source: "Quran", ref: "Surah Ash-Sharh 94:6", en: "Surely with every hardship arrives quiet ease and fresh mercy.", hi: "निश्चय ही हर कठिनाई के बाद आसानी और नई रहमत का द्वार खुलता है।", author: "Holy Quran (94:6)", quote: "Surely with every hardship arrives quiet ease and fresh mercy." },
    { source: "Dhammapada", ref: "Verse 183", en: "Refrain from harm, cultivate quiet goodness, and purify the mind—this is lasting peace.", hi: "अहित से बचो, भलाई का अभ्यास करो और अपने मन को शुद्ध करो—यही स्थायी शांति है।", author: "Lord Buddha · Dhammapada", quote: "Refrain from harm, cultivate quiet goodness, and purify the mind—this is lasting peace." },
    { source: "Vastu Wisdom", ref: "Triangle of Life", en: "Clean your home's North-East and your mind's complaints — clarity enters both together.", hi: "घर का ईशान कोण और मन की शिकायतें साफ़ करें — दोनों में स्पष्टता एक साथ प्रवेश करती है।", author: "Astrolab△E · Vastu Sutras", quote: "Clean your home's North-East and your mind's complaints — clarity enters both together." },
    { source: "Bhagavad Gita", ref: "Chapter 6 · Verse 5", en: "Lift yourself by your own disciplined mind; do not let fear pull you downward.", hi: "अपने अनुशासित मन से स्वयं का उद्धार करो; भय को कभी अपने भीतर हावी न होने दो।", author: "Bhagavad Gita (6.5)", quote: "Lift yourself by your own disciplined mind; do not let fear pull you downward." },
    { source: "Guru Granth Sahib", ref: "Sukhmani Sahib", en: "Gratitude and service soften even the hardest karma into peaceful grace.", hi: "कृतज्ञता और निःस्वार्थ सेवा कठिनतम कर्मों को भी शांत कृपा में बदल देती है।", author: "Sri Guru Arjan Dev Ji", quote: "Gratitude and service soften even the hardest karma into peaceful grace." },
    { source: "Bible", ref: "Matthew 7:7", en: "Ask with sincerity, seek with patience, and knock with faith — doors open at the right hour.", hi: "सच्चे मन से माँगो, धैर्य से खोजो और विश्वास से दस्तक दो — सही समय पर द्वार अवश्य खुलेंगे।", author: "Holy Bible · Matthew 7:7", quote: "Ask with sincerity, seek with patience, and knock with faith — doors open at the right hour." },
    { source: "Quran", ref: "Surah Ar-Ra'd 13:28", en: "In calm remembrance of the Divine, restless hearts finally find deep stillness.", hi: "ईश्वर के शांत स्मरण में ही बेचैन हृदय को सच्चा सुकून मिलता है।", author: "Holy Quran (13:28)", quote: "In calm remembrance of the Divine, restless hearts finally find deep stillness." },
    { source: "Ramayana", ref: "Ayodhya Kand", en: "Sweet, truthful speech and care for parents multiply auspiciousness inside every home.", hi: "मधुर सत्य वाणी और माता-पिता की सेवा हर घर में शुभता को कई गुना बढ़ाती है।", author: "Shri Ramcharitmanas", quote: "Sweet, truthful speech and care for parents multiply auspiciousness inside every home." },
    { source: "Dhammapada", ref: "Verse 223", en: "Conquer anger with calm kindness; overcome bitterness with steady generosity.", hi: "क्रोध को शांति और दया से जीतो; कटुता को निरंतर उदारता से मिटाओ।", author: "Lord Buddha · Dhammapada", quote: "Conquer anger with calm kindness; overcome bitterness with steady generosity." },
    { source: "Vastu Wisdom", ref: "9-Planet Harmony", en: "Gratitude balances Saturn, calm speech honors Mercury, and kindness awakens Jupiter.", hi: "कृतज्ञता शनि को संतुलित करती है, शांत वाणी बुध को, और दया बृहस्पति को जाग्रत करती है।", author: "Astrolab△E · 9-Planet Harmony", quote: "Gratitude balances Saturn, calm speech honors Mercury, and kindness awakens Jupiter." }
  ];

  // Exact 8 quick cities from Android DailyPanchangScreen.kt
  const PANCHANG_CITIES = [
    { name: "New Delhi", state: "Delhi", srOffsetMin: 0, ssOffsetMin: 0 },
    { name: "Mumbai", state: "Maharashtra", srOffsetMin: 26, ssOffsetMin: 24 },
    { name: "Varanasi", state: "Uttar Pradesh", srOffsetMin: -22, ssOffsetMin: -24 },
    { name: "Jaipur", state: "Rajasthan", srOffsetMin: 9, ssOffsetMin: 10 },
    { name: "Kolkata", state: "West Bengal", srOffsetMin: -46, ssOffsetMin: -48 },
    { name: "Bengaluru", state: "Karnataka", srOffsetMin: 2, ssOffsetMin: 10 },
    { name: "Chennai", state: "Tamil Nadu", srOffsetMin: -10, ssOffsetMin: -2 },
    { name: "Amritsar", state: "Punjab", srOffsetMin: 14, ssOffsetMin: 11 }
  ];

  function fmtMinClock(totalMin) {
    const m = ((Math.round(totalMin) % 1440) + 1440) % 1440;
    const hh24 = Math.floor(m / 60), mm = m % 60;
    const ampm = hh24 >= 12 ? "PM" : "AM";
    const hh12 = hh24 % 12 || 12;
    return `${String(hh12).padStart(2, "0")}:${String(mm).padStart(2, "0")} ${ampm}`;
  }

  function getPanchangFor(cityName, dayOffset) {
    const city = PANCHANG_CITIES.find((c) => c.name === cityName) || PANCHANG_CITIES[0];
    const d = new Date(Date.now() + (Number(dayOffset) || 0) * DAY_MS);
    const dow = d.getDay();
    const dom = d.getDate();
    const mon = d.getMonth();
    const tithis = [
      "Pratipada","Dwitiya","Tritiya","Chaturthi","Panchami","Shashthi","Saptami","Ashtami",
      "Navami","Dashami","Ekadashi","Dwadashi","Trayodashi","Chaturdashi","Purnima / Amavasya"
    ];
    const paksha = ((Math.floor(d.getTime() / DAY_MS) + 11) % 30) < 15 ? "Shukla Paksha" : "Krishna Paksha";
    const tithiIdx = (Math.floor(d.getTime() / DAY_MS) + 11) % 15;
    const naks = [
      "Ashwini","Bharani","Krittika","Rohini","Mrigashira","Ardra","Punarvasu","Pushya","Ashlesha",
      "Magha","Purva Phalguni","Uttara Phalguni","Hasta","Chitra","Swati","Vishakha","Anuradha","Jyeshtha",
      "Mula","Purva Ashadha","Uttara Ashadha","Shravana","Dhanishta","Shatabhisha","Purva Bhadrapada","Uttara Bhadrapada","Revati"
    ];
    const yogas = ["Vishkambha","Priti","Ayushman","Saubhagya","Shobhana","Atiganda","Sukarma","Dhriti","Shula","Ganda","Vriddhi","Dhruva","Vyaghata","Harshana","Vajra","Siddhi","Vyatipata","Variyana","Parigha","Shiva","Siddha","Sadhya","Shubha","Shukla","Brahma","Indra","Vaidhriti"];
    const karanas = ["Bava","Balava","Kaulava","Taitila","Gara","Vanija","Vishti (Bhadra)"];
    const varas = ["Ravivar (Sun)","Somvar (Moon)","Mangalvar (Mars)","Budhvar (Mercury)","Guruvar (Jupiter)","Shukravar (Venus)","Shanivar (Saturn)"];
    const signs = ["Mesha (Aries)","Vrishabha (Taurus)","Mithuna (Gemini)","Karka (Cancer)","Simha (Leo)","Kanya (Virgo)","Tula (Libra)","Vrishchika (Scorpio)","Dhanu (Sagittarius)","Makara (Capricorn)","Kumbha (Aquarius)","Meena (Pisces)"];

    // Seasonal sunrise/sunset base around Delhi + city longitude offset
    const seasonShift = Math.round(Math.cos(((mon - 5) / 12) * Math.PI * 2) * 52);
    const srMin = 6 * 60 + 18 - seasonShift + city.srOffsetMin;
    const ssMin = 18 * 60 + 22 + seasonShift + city.ssOffsetMin;
    const daySpan = ssMin - srMin;
    const oct = daySpan / 8;
    const rahuOct = [7, 1, 6, 4, 5, 3, 2][dow];
    const yamaOct = [4, 3, 2, 1, 0, 6, 5][dow];
    const gulikaOct = [6, 5, 4, 3, 2, 1, 0][dow];
    const midday = (srMin + ssMin) / 2;

    return {
      cityName: city.name,
      cityState: city.state,
      dateStr: d.toLocaleDateString("en-IN", { weekday: "long", day: "numeric", month: "long", year: "numeric" }),
      vara: varas[dow],
      paksha,
      tithi: `${paksha.split(" ")[0]} ${tithis[tithiIdx]}`,
      nakshatra: naks[(dom + mon * 2 + 4) % naks.length],
      yoga: yogas[(dom * 2 + dow + mon) % yogas.length],
      karana: karanas[(dom + dow) % karanas.length],
      moonSign: signs[(Math.floor(d.getTime() / (DAY_MS * 2.25))) % 12],
      sunrise: fmtMinClock(srMin),
      sunset: fmtMinClock(ssMin),
      brahmaMuhurta: `${fmtMinClock(srMin - 96)} – ${fmtMinClock(srMin - 48)}`,
      abhijit: `${fmtMinClock(midday - 24)} – ${fmtMinClock(midday + 24)}`,
      rahuKaal: `${fmtMinClock(srMin + rahuOct * oct)} – ${fmtMinClock(srMin + (rahuOct + 1) * oct)}`,
      yamaganda: `${fmtMinClock(srMin + yamaOct * oct)} – ${fmtMinClock(srMin + (yamaOct + 1) * oct)}`,
      gulikaKaal: `${fmtMinClock(srMin + gulikaOct * oct)} – ${fmtMinClock(srMin + (gulikaOct + 1) * oct)}`,
      suvichar: DAILY_SUVICHAR[(dom + mon * 3 + Math.abs(Number(dayOffset) || 0)) % DAILY_SUVICHAR.length]
    };
  }

  function getTodayPanchang() {
    return getPanchangFor("New Delhi", 0);
  }

  function computeClientDurationStatus(entries, email, nowMillis) {
    const now = nowMillis || Date.now();
    const em = String(email || "").trim().toLowerCase();
    const mine = (entries || []).filter((e) => {
      const e1 = String(e.groupEmail || "").trim().toLowerCase();
      const e2 = String(e.ownerEmail || "").trim().toLowerCase();
      const e3 = String(e.emailAddress || "").trim().toLowerCase();
      return em && (e1 === em || e2 === em || e3 === em);
    });
    const confirmed = mine.filter((e) => e.confirmed && e.confirmedAtMillis);
    const active = confirmed.filter((e) => !e.reportsStopped && ((e.confirmedAtMillis + (Number(e.durationDays) || 14) * DAY_MS) > now));
    const expired = confirmed.filter((e) => e.reportsStopped || ((e.confirmedAtMillis + (Number(e.durationDays) || 14) * DAY_MS) <= now));
    return {
      totalPackages: mine.length,
      confirmedCount: confirmed.length,
      activeCount: active.length,
      expiredCount: expired.length,
      durationFinished: confirmed.length > 0 && active.length === 0,
      latestActiveEndMs: active.length ? Math.max(...active.map((e) => e.confirmedAtMillis + (Number(e.durationDays) || 14) * DAY_MS)) : 0
    };
  }

  function nextRankGoal(rankCode, refCount, ownCount) {
    if (rankCode === "MEMBER") {
      return { nextTitle: "Promoter (10%)", cur: ownCount, target: MIN_PACKAGES_FOR_PROMOTER, pct: Math.min(100, Math.round((ownCount / MIN_PACKAGES_FOR_PROMOTER) * 100)), hint: `${Math.max(0, MIN_PACKAGES_FOR_PROMOTER - ownCount)} more pack(s) to unlock Promoter ID (10%)` };
    }
    if (rankCode === "PROMOTER") {
      return { nextTitle: "Society Helper (20%)", cur: refCount, target: SOCIETY_HELPER_THRESHOLD + 1, pct: Math.min(100, Math.round((refCount / (SOCIETY_HELPER_THRESHOLD + 1)) * 100)), hint: `${Math.max(0, (SOCIETY_HELPER_THRESHOLD + 1) - refCount)} more 3M+ ref(s) to unlock 20%` };
    }
    if (rankCode === "SOCIETY_HELPER") {
      return { nextTitle: "Life Changer (30%)", cur: refCount, target: LIFE_CHANGER_THRESHOLD + 1, pct: Math.min(100, Math.round((refCount / (LIFE_CHANGER_THRESHOLD + 1)) * 100)), hint: `${Math.max(0, (LIFE_CHANGER_THRESHOLD + 1) - refCount)} more 3M+ ref(s) to unlock 30%` };
    }
    return { nextTitle: "Top Tier Unlocked!", cur: refCount, target: Math.max(31, refCount), pct: 100, hint: "Life Changer 30% · Maximum rank achieved!" };
  }

  function mulberry32(seed) {
    let a = seed >>> 0;
    return () => { a |= 0; a = (a + 0x6D2B79F5) | 0; let t = Math.imul(a ^ (a >>> 15), 1 | a); t = (t + Math.imul(t ^ (t >>> 7), 61 | t)) ^ t; return ((t ^ (t >>> 14)) >>> 0) / 4294967296; };
  }
  function sumDigits(n) {
    let x = Math.abs(Number(n) || 0);
    while (x > 9) { let s = 0; while (x > 0) { s += x % 10; x = Math.floor(x / 10); } x = s; }
    return x || 1;
  }

  const PLANETS = ["Sun","Moon","Mars","Mercury","Jupiter","Venus","Saturn","Rahu","Ketu"];
  const SIGNS = ["Aries","Taurus","Gemini","Cancer","Leo","Virgo","Libra","Scorpio","Sagittarius","Capricorn","Aquarius","Pisces"];
  const BHAVAS = ["Self & Vitality","Wealth & Family","Courage & Siblings","Home & Mother","Intelligence & Kids","Health & Debt","Marriage & Partner","Obstacles & Depth","Luck & Dharma","Career & Status","Gains & Network","Expenses & Moksha"];
  const NUM_MEAN = {
    1:{planet:"Sun",trait:"Leadership & Authority",remedy:"Offer water to rising Sun daily; wear clean copper/gold tone."},
    2:{planet:"Moon",trait:"Intuition & Harmony",remedy:"Drink water from silver/glass vessel; keep North clean."},
    3:{planet:"Jupiter",trait:"Wisdom & Expansion",remedy:"Apply saffron/turmeric tilak; honor teachers & elders."},
    4:{planet:"Rahu",trait:"Discipline & Order",remedy:"Declutter South-West storage; place a small wooden planter."},
    5:{planet:"Mercury",trait:"Balance & Stability",remedy:"Keep green aventurine or emerald tone in East/Center."},
    6:{planet:"Venus",trait:"Comfort & Family",remedy:"Keep home clean & fragrant; wear white on Fridays."},
    7:{planet:"Ketu",trait:"Research & Spirituality",remedy:"Practice 108 silent Naam Jaap; serve street dogs gently."},
    8:{planet:"Saturn",trait:"Persistence & Finance",remedy:"Light mustard oil diya Saturdays; support workers fairly."},
    9:{planet:"Mars",trait:"Courage & Energy",remedy:"Wear red thread on right wrist; stay calm under pressure."}
  };

  function buildLoShuReport(fullName, dobStr, mobileStr, gender) {
    const cleanDob = (dobStr || "1990-05-14").replace(/\D/g, "");
    const y = Number(cleanDob.slice(0, 4)) || 1990, m = Number(cleanDob.slice(4, 6)) || 5, d = Number(cleanDob.slice(6, 8)) || 14;
    const driver = sumDigits(d), conductor = sumDigits(`${d}${m}${y}`.split("").reduce((a, b) => a + Number(b), 0));
    const ySum = sumDigits(String(y).split("").reduce((a, b) => a + Number(b), 0));
    const kua = sumDigits(gender === "Female" ? ySum + 4 : (11 - ySum <= 0 ? 20 - ySum : 11 - ySum));
    const personalYear = sumDigits(d + m + sumDigits(new Date().getFullYear()));
    const counts = {1:0,2:0,3:0,4:0,5:0,6:0,7:0,8:0,9:0};
    `${String(d).padStart(2,"0")}${String(m).padStart(2,"0")}${y}`.split("").forEach((ch) => { const n = Number(ch); if (n >= 1 && n <= 9) counts[n]++; });
    counts[driver]++; counts[conductor]++;
    const missing = [1,2,3,4,5,6,7,8,9].filter((n) => counts[n] === 0);
    const planePct = (arr) => Math.round((arr.filter((n) => counts[n] > 0).length / 3) * 100);
    const planes = [
      {name:"Mental Plane (4-9-2)",pct:planePct([4,9,2])},{name:"Emotional Plane (3-5-7)",pct:planePct([3,5,7])},
      {name:"Practical Plane (8-1-6)",pct:planePct([8,1,6])},{name:"Thought Plane (4-3-8)",pct:planePct([4,3,8])},
      {name:"Will Plane (9-5-1)",pct:planePct([9,5,1])},{name:"Action Plane (2-7-6)",pct:planePct([2,7,6])},
      {name:"Golden Yog (4-5-6)",pct:planePct([4,5,6])},{name:"Silver Yog (2-5-8)",pct:planePct([2,5,8])}
    ];
    const mobDigits = String(mobileStr || GPAY_NUMBER).replace(/\D/g, "");
    const mobSum = sumDigits(mobDigits.split("").reduce((a, b) => a + Number(b), 0));
    const fMap = {1:[1,2,3,5,9],2:[1,2,3,5],3:[1,2,3,5,9],4:[1,5,6,7],5:[1,2,3,5,6],6:[4,5,6,7,8],7:[1,4,5,6],8:[3,5,6,7],9:[1,2,3,5,9]};
    const luckyNums = fMap[driver] || [1,5,6];
    const mobScore = luckyNums.includes(mobSum) ? 88 : (mobSum === 4 || mobSum === 8 ? 58 : 74);
    const chVal = {A:1,I:1,J:1,Q:1,Y:1,B:2,K:2,R:2,C:3,G:3,L:3,S:3,D:4,M:4,T:4,E:5,H:5,N:5,X:5,U:6,V:6,W:6,O:7,Z:7,F:8,P:8};
    const nameCompound = (fullName || "CLIENT").toUpperCase().split("").reduce((acc, ch) => acc + (chVal[ch] || 0), 0) || 23;
    const nameSingle = sumDigits(nameCompound);
    const synergyPct = Math.round(((luckyNums.includes(conductor) ? 90 : 66) + mobScore + (luckyNums.includes(nameSingle) ? 86 : 62)) / 3);
    return {
      fullName: fullName || "Client", dob: dobStr || "1990-05-14", gender: gender || "Male", mobile: mobDigits,
      driver, conductor, kua, personalYear, mobileTotal: mobSum, mobileScore: mobScore,
      nameCompound, nameSingle, synergyPct, counts, missing, planes, luckyNums,
      radar: [
        {axis:"Career",val:Math.min(98,45+counts[1]*22+counts[8]*18)},{axis:"Wealth",val:Math.min(98,42+counts[4]*20+counts[6]*22)},
        {axis:"Family",val:Math.min(98,48+counts[2]*24+counts[6]*16)},{axis:"Health",val:Math.min(98,52+counts[5]*24+counts[3]*16)},
        {axis:"Willpower",val:Math.min(98,46+counts[9]*22+counts[5]*18)},{axis:"Wisdom",val:Math.min(98,44+counts[3]*24+counts[7]*20)}
      ],
      nameSuggestions: [`${fullName} (Target Total ${luckyNums[0] === 1 ? 19 : luckyNums[0] === 5 ? 23 : 24})`, `${(fullName || "Client").split(" ")[0]}A ${(fullName || "K").split(" ").slice(1).join(" ")}`.trim() + " (Mercury Balance)", "Signature tilt upward 12° with dot underneath"],
      missingRemedies: missing.map((n) => ({num:n, ...NUM_MEAN[n]}))
    };
  }

  function buildKundliReport(fullName, dobStr, timeStr, placeStr, seedNum) {
    const rng = mulberry32(seedNum), ascIdx = Math.floor(rng() * 12), moonIdx = Math.floor(rng() * 12);
    const bhavas = BHAVAS.map((label, i) => {
      const score = Math.round(32 + rng() * 62);
      return { house: i + 1, label, sign: SIGNS[(ascIdx + i) % 12], score, planet: PLANETS[(i + ascIdx) % PLANETS.length], status: score >= 62 ? "Supportive" : (score < 46 ? "Weak / Red" : "Moderate") };
    });
    return {
      fullName, dob: dobStr, time: timeStr || "08:30 AM", place: placeStr || "Chandigarh",
      ascendant: SIGNS[ascIdx], moonSign: SIGNS[moonIdx],
      dasha: `${PLANETS[Math.floor(rng() * 9)]} Mahadasha · ${PLANETS[Math.floor(rng() * 9)]} Antardasha`,
      balancePct: Math.round(bhavas.reduce((a, b) => a + b.score, 0) / 12),
      supportiveCount: bhavas.filter((b) => b.score >= 60).length,
      challengeCount: bhavas.filter((b) => b.score < 50).length,
      sections: [
        {name:"Career & Finance (2,6,10,11)",pct:Math.round((bhavas[1].score+bhavas[5].score+bhavas[9].score+bhavas[10].score)/4)},
        {name:"Health & Vitality (1,6,8)",pct:Math.round((bhavas[0].score+bhavas[5].score+bhavas[7].score)/3)},
        {name:"Marriage & Family (2,4,7)",pct:Math.round((bhavas[1].score+bhavas[3].score+bhavas[6].score)/3)},
        {name:"Luck & Spirituality (5,9,12)",pct:Math.round((bhavas[4].score+bhavas[8].score+bhavas[11].score)/3)}
      ],
      bhavas,
      problems: bhavas.filter((b) => b.score < 52).slice(0, 4).map((b) => ({title:`House ${b.house} (${b.label}) · ${b.planet} in ${b.sign}`,detail:`Landlord–Tenant pressure creates periodic delays in ${b.label.toLowerCase()}.`})),
      strengths: bhavas.filter((b) => b.score >= 68).slice(0, 4).map((b) => ({title:`House ${b.house} (${b.label}) · Strong (${b.score}%)`,detail:"Supportive planetary aspect boosts steady progress."})),
      remedies: ["Daily 108 Naam Jaap using Natural-Hand 18-point method facing East/NE.", "Lal Kitab Upay: Donate yellow food on Thursday for Guru stability.", "Light mustard oil diya Saturday evening for Saturn debt relief.", "Offer water to rising Sun in a copper vessel after bath."]
    };
  }

  function buildVastuReport(fullName, city, entryDir, seedNum) {
    const rng = mulberry32(seedNum + 101);
    const radar = ["N","NE","E","SE","S","SW","W","NW"].map((dir) => ({dir, score: Math.round(35 + rng() * 60)}));
    const elements = [
      {name:"Water (N/NE/NNE)",pct:Math.round(40+rng()*55),color:"#0288D1"},
      {name:"Air (E/ENE/ESE)",pct:Math.round(42+rng()*52),color:"#2E7D32"},
      {name:"Fire (SE/S/SSE)",pct:Math.round(36+rng()*58),color:"#C62828"},
      {name:"Earth (SW/SSW)",pct:Math.round(38+rng()*56),color:"#D97706"},
      {name:"Space (W/NW/WNW)",pct:Math.round(45+rng()*50),color:"#5C3522"}
    ];
    const entryCode = ["N3","N4","E3","E4","SE2","S4","SW3","W4","NW2"][Math.floor(rng() * 9)];
    return {
      fullName, city: city || "Chandigarh", entryCode, entryDir: entryDir || "East",
      harmonyPct: Math.round(radar.reduce((a, b) => a + b.score, 0) / 8), radar, elements,
      auditedItems: [
        {room:"Main Entrance",zone:entryDir || "East (E3)",status:entryCode==="SE2"||entryCode==="SW3"?"Defect":"Balanced"},
        {room:"Kitchen Stove",zone:rng()>0.35?"SE (Agni)":"NE (Water Conflict)",status:rng()>0.35?"Balanced":"Defect"},
        {room:"Master Bedroom",zone:rng()>0.3?"SW (Stability)":"NW (Unstable)",status:rng()>0.3?"Balanced":"Defect"},
        {room:"Primary Toilet",zone:rng()>0.45?"SSW / WNW":"NE (Major Cut)",status:rng()>0.45?"Balanced":"Defect"},
        {room:"Mandir / Altar",zone:"NE (Ishaan)",status:"Balanced"}
      ],
      requiredItems: ["Brass Gate Swastik Pair (Main Entry Frame)","Copper Helix Strip (Toilet energy seal)","5-Element Balancing Tape Roll","Pure Brass Shree Yantra / Pyramid for NE"],
      vedicNote: "Keep Brahmasthan (center) open, clean, and well-lit without heavy storage.",
      mahavastuNote: `Entrance ${entryCode} aligned with color tape remedy; zero demolition required.`,
      fengShuiNote: "Place a 6-rod metal wind chime in NW to strengthen support flows."
    };
  }

  function buildPalmistryReport(fullName, handSide, seedNum) {
    const rng = mulberry32(seedNum + 211), jobPct = Math.round(28 + rng() * 44), bizPct = 100 - jobPct;
    return {
      fullName, handSide: handSide || "Right (Active)", jobPct, bizPct,
      careerVerdict: bizPct >= 55 ? "Strong Business / Independent Growth" : (jobPct >= 55 ? "Structured Job / Leadership Track" : "Hybrid Career + Side Venture"),
      marriageLines: rng() > 0.35 ? "1 Clear Deep Line (Stable Bond)" : "1 Secondary + 1 Deep Line (Delayed Stability)",
      childrenLines: `${1 + Math.floor(rng() * 3)} supportive vertical lines on Mercury mount`,
      wristBracelets: `${2 + Math.floor(rng() * 2)} intact Mani Bandha bracelets`,
      lines: [
        {name:"Life Line (Vitality)",pct:Math.round(52+rng()*42)},{name:"Head Line (Focus)",pct:Math.round(48+rng()*45)},
        {name:"Heart Line (Emotion)",pct:Math.round(46+rng()*46)},{name:"Fate Line (Career)",pct:Math.round(42+rng()*50)},
        {name:"Sun Line (Recognition)",pct:Math.round(35+rng()*55)}
      ],
      mounts: [
        {name:"Jupiter (Guru)",pct:Math.round(45+rng()*48)},{name:"Saturn (Shani)",pct:Math.round(42+rng()*46)},
        {name:"Apollo (Surya)",pct:Math.round(40+rng()*50)},{name:"Mercury (Budh)",pct:Math.round(44+rng()*48)},
        {name:"Venus (Shukra)",pct:Math.round(50+rng()*45)},{name:"Moon (Chandra)",pct:Math.round(42+rng()*48)}
      ],
      lalKitabNote: "Mercury mount links to House 3/7 speech & trade; Jupiter finger links to House 9 wisdom.",
      remedies: ["Wear a clean copper kada or practice wrist bracelet Jaap (points 16–18).","Keep nails trimmed & hands clean before evening lamp.","Avoid rash promises on Tuesdays & Saturdays."]
    };
  }

  // Exact Rank Achiever Names from MasterDbTestDataSeeder.kt + fresh pool to reach 100
  const REF_NAMES = [
    "Aarav Sharma","Priya Verma","Rakesh Jindal","Neha Malhotra","Vikram Kapoor",
    "Anjali Arora","Sandeep Mehta","Kavita Bansal","Deepak Mittal","Pooja Garg",
    "Amit Goel","Ritu Aggarwal","Manoj Khanna","Swati Sood","Rajesh Nair",
    "Nisha Sethi","Karan Bhatia","Meena Joshi","Suresh Chauhan","Divya Jain",
    "Harsh Tiwari","Shalini Kapoor","Gaurav Malhotra","Seema Bedi","Nitin Saxena",
    "Monika Grover","Ashok Sharma","Reema Arora","Tarun Gupta","Poonam Verma",
    "Vivek Bansal","Komal Mehta","Harpreet Singh","Gurpreet Kaur","Simran Gill",
    "Jaspreet Kaur","Manpreet Singh","Bhavna Desai","Jyoti Pandey","Tarun Tiwari",
    "Siddharth Nair","Tushar Chopra","Ramesh Iyer","Sunita Reddy","Sanjay Joshi"
  ];
  const CITIES = ["Chandigarh","Ludhiana, Punjab","Jalandhar, Punjab","Amritsar, Punjab","New Delhi","Noida, UP","Gurugram, Haryana","Jaipur, Rajasthan","Ahmedabad, Gujarat","Mumbai, Maharashtra","Pune, Maharashtra","Bengaluru, Karnataka"];
  const CONCERNS = ["Career growth delay & cashflow imbalance","Business expansion & staff stability","Marriage harmony & family peace","Health recovery & mental clarity","New home Vastu audit before shifting","Debt clearance & savings stability"];

  function seed100FreshEntries() {
    const now = Date.now();
    const entries = [], tickets = [], giftTickets = [], upiRecords = [], sharedCharts = [], lockedRefs = [];
    let idx = 1;

    const bEmail = "bhuvneshgupta19@gmail.com";
    const bGid = groupIdFromEmail(bEmail), bPrm = promoterIdForGroup(bGid);
    const rEmail = "rajesh.helper20@gmail.com";
    const rGid = groupIdFromEmail(rEmail), rPrm = promoterIdForGroup(rGid);
    const aEmail = "anita.promoter10@gmail.com";
    const aGid = groupIdFromEmail(aEmail), aPrm = promoterIdForGroup(aGid);

    function pushEntry(opts) {
      const pkg = SOLUTION_PACKAGES.find((p) => p.id === opts.pkgId) || SOLUTION_PACKAGES[2];
      const id = `SEED-${String(idx).padStart(3, "0")}`;
      const dob = opts.dob || `${1972 + (idx % 30)}-${String(1 + (idx % 12)).padStart(2, "0")}-${String(1 + ((idx * 3) % 28)).padStart(2, "0")}`;
      const city = opts.city || CITIES[idx % CITIES.length];
      const phone = opts.phone || `98${String(10000000 + idx * 7919).slice(0, 8)}`;
      const utr = opts.utr || `UPI41200${String(1000 + idx)}`;
      const e = {
        id, seeded: true,
        userId: opts.userId || `seed-uid-${idx}`,
        ownerEmail: opts.email,
        groupEmail: opts.groupEmail || opts.email,
        groupId: opts.groupId || groupIdFromEmail(opts.groupEmail || opts.email),
        promoterRef: opts.promoterRef || "SELF",
        referrerName: opts.referrerName || "",
        recordKey: opts.recordKey || `KUNDLI-NAME:${opts.name.toUpperCase()}`,
        testimony: opts.testimony || "",
        personName: opts.name,
        gender: opts.gender || (idx % 3 === 0 ? "Female" : "Male"),
        birthDate: dob, birthTime: opts.time || "09:30 AM", birthPlace: city,
        birthDetails: `${dob} · ${opts.time || "09:30 AM"} · ${city}`,
        packageId: pkg.id, packageTitle: pkg.title, priceValue: pkg.price, priceLabel: pkg.priceLabel, durationDays: pkg.durationDays,
        phoneNumber: phone, whatsappNumber: phone, emailAddress: opts.email,
        concernsSummary: opts.concerns || CONCERNS[idx % CONCERNS.length],
        notes: opts.notes || `Group ID: ${opts.groupId || groupIdFromEmail(opts.groupEmail || opts.email)}`,
        paymentReference: opts.paymentConfirmed === false ? (opts.pendingRef || "") : utr,
        gpayNumber: GPAY_NUMBER,
        paymentConfirmed: opts.paymentConfirmed !== false,
        paymentConfirmedAtMillis: opts.paymentConfirmed === false ? 0 : (opts.regAt || now - 10 * DAY_MS),
        confirmed: opts.confirmed !== false && opts.paymentConfirmed !== false,
        confirmedAtMillis: (opts.confirmed !== false && opts.paymentConfirmed !== false) ? (opts.confAt || opts.regAt || now - 8 * DAY_MS) : 0,
        registeredAtMillis: opts.regAt || now - 10 * DAY_MS,
        reportsStopped: Boolean(opts.reportsStopped),
        reports: {
          kundli: buildKundliReport(opts.name, dob, opts.time || "09:30 AM", city, idx * 17),
          vastu: buildVastuReport(opts.name, city, ["North (N3)","East (E3)","NE (NE2)","SE (SE2)","South (S4)","West (W4)"][idx % 6], idx * 23),
          palmistry: buildPalmistryReport(opts.name, idx % 3 === 0 ? "Left (Active)" : "Right (Active)", idx * 31),
          numerology: buildLoShuReport(opts.name, dob, phone, opts.gender || "Male")
        }
      };
      entries.push(e);
      if (e.paymentConfirmed && e.paymentReference) lockedRefs.push(e.paymentReference);
      idx++;
      return e;
    }

    // 1. TOP RANK ACHIEVER — Bhuvnesh Gupta (LIFE CHANGER · 30%!)
    // 6 own/family packages (Cycle 1 completed 120d ago -> Cycle 2 repeat 1Y WITH Testimony + 4 family 3M+ inside 24h)
    pushEntry({ name: "Bhuvnesh Gupta", email: bEmail, groupId: bGid, phone: "9876543210", dob: "1984-08-19", city: "Chandigarh", pkgId: "one_month", regAt: now - 120 * DAY_MS, confAt: now - 120 * DAY_MS, utr: "UPI4120000101", concerns: "Career stability & mental clarity" });
    pushEntry({ name: "Bhuvnesh Gupta", email: bEmail, groupId: bGid, phone: "9876543210", dob: "1984-08-19", city: "Chandigarh", pkgId: "one_year", regAt: now - 20 * DAY_MS, confAt: now - 20 * DAY_MS, utr: "UPI4120000102", testimony: "Feeling much calmer, debt pressure reduced and business cashflow improved significantly!" });
    ["Sunita Gupta","Rohan Gupta","Kavya Gupta","Gupta Residence (Vastu)","Gupta Office (Vastu)"].forEach((n, k) => {
      pushEntry({ name: n, email: bEmail, groupId: bGid, phone: "9876543210", city: "Chandigarh", pkgId: k >= 3 ? "six_months" : "three_months", regAt: now - (6 * HOUR_MS - k * 1800000), confAt: now - (5 * HOUR_MS - k * 1800000) });
    });
    // 32 qualified 3M+ referrals under Bhuvnesh (unlocks LIFE CHANGER 30%!)
    for (let k = 0; k < 32; k++) {
      const pId = k % 5 === 0 ? "one_year" : (k % 3 === 0 ? "six_months" : "three_months");
      const ageDays = 3 + (k * 2) % 45;
      pushEntry({ name: REF_NAMES[k], email: `ref.b${k + 1}@example.com`, groupId: groupIdFromEmail(`ref.b${k + 1}@example.com`), promoterRef: bPrm, referrerName: "Bhuvnesh Gupta", pkgId: pId, regAt: now - ageDays * DAY_MS, confAt: now - (ageDays - 0.5) * DAY_MS, paymentConfirmed: true, confirmed: k < 28 });
    }
    // 1 Starter ineligible referral under Bhuvnesh
    pushEntry({ name: "Karan Starter (Ineligible)", email: "starter.b@example.com", groupId: groupIdFromEmail("starter.b@example.com"), promoterRef: bPrm, referrerName: "Bhuvnesh Gupta", pkgId: "starter", regAt: now - 5 * DAY_MS, confAt: now - 4 * DAY_MS });

    // 2. MID-RANK ACHIEVER — Rajesh Malhotra (SOCIETY HELPER · 20%!)
    // 5 own/family 3M+ packages inside 24h (qualifies Family 5x3M+!)
    ["Rajesh Malhotra","Nidhi Malhotra","Aryan Malhotra","Meenakshi Malhotra","Malhotra Office (Vastu)"].forEach((n, k) => {
      pushEntry({ name: n, email: rEmail, groupId: rGid, phone: "9815503344", city: "Ludhiana, Punjab", pkgId: k === 0 ? "one_year" : "three_months", regAt: now - (14 * HOUR_MS - k * 1800000), confAt: now - (12 * HOUR_MS - k * 1800000) });
    });
    // 12 qualified 3M+ referrals under Rajesh (11–30 = SOCIETY HELPER 20%!)
    for (let k = 0; k < 12; k++) {
      pushEntry({ name: `${REF_NAMES[(k + 10) % REF_NAMES.length]} (R)`, email: `ref.r${k + 1}@example.com`, groupId: groupIdFromEmail(`ref.r${k + 1}@example.com`), promoterRef: rPrm, referrerName: "Rajesh Malhotra", pkgId: k % 4 === 0 ? "six_months" : "three_months", regAt: now - (10 + k) * DAY_MS, confAt: now - (9 + k) * DAY_MS });
    }

    // 3. PROMOTER RANK ACHIEVER — Anita Kapoor (PROMOTER · 10%!)
    ["Anita Kapoor","Ramesh Kapoor","Ishaan Kapoor","Kapoor Home (Vastu)","Shruti Kapoor"].forEach((n, k) => {
      pushEntry({ name: n, email: aEmail, groupId: aGid, phone: "9815501122", city: "Jalandhar, Punjab", pkgId: k === 0 ? "six_months" : "three_months", regAt: now - (45 - k) * DAY_MS, confAt: now - (44 - k) * DAY_MS });
    });
    // 6 qualified 3M+ referrals under Anita (0–10 = PROMOTER 10%!)
    for (let k = 0; k < 6; k++) {
      pushEntry({ name: `${REF_NAMES[(k + 22) % REF_NAMES.length]} (A)`, email: `ref.a${k + 1}@example.com`, groupId: groupIdFromEmail(`ref.a${k + 1}@example.com`), promoterRef: aPrm, referrerName: "Anita Kapoor", pkgId: "three_months", regAt: now - (15 + k) * DAY_MS, confAt: now - (14 + k) * DAY_MS });
    }

    // 4. Fill remaining entries to EXACTLY 100 (pending, paymentConfirmed, expired/completed clocks!)
    // Current count: 7+32+1 (40) + 5+12 (17) + 5+6 (11) = 68 entries -> add 32 more!
    for (let k = 0; k < 10; k++) {
      // Pending payment entries
      pushEntry({ name: `Pending ${REF_NAMES[k % REF_NAMES.length]}`, email: `pending${k + 1}@example.com`, pkgId: SOLUTION_PACKAGES[k % 5].id, paymentConfirmed: false, confirmed: false, pendingRef: k % 2 === 0 ? `UPIWAIT${100 + k}` : "", regAt: now - (k + 1) * HOUR_MS * 5 });
    }
    for (let k = 0; k < 10; k++) {
      // Payment Confirmed awaiting Order Confirm (yellow cards!)
      pushEntry({ name: `Paid ${REF_NAMES[(k + 12) % REF_NAMES.length]}`, email: `paid${k + 1}@example.com`, pkgId: SOLUTION_PACKAGES[(k + 1) % 5].id, paymentConfirmed: true, confirmed: false, regAt: now - (k + 1) * DAY_MS });
    }
    for (let k = 0; k < 12; k++) {
      // Completed Duration (EXPIRED Solution Clocks for Completed Duration Clients dialog!)
      const pkg = k % 2 === 0 ? SOLUTION_PACKAGES[0] : SOLUTION_PACKAGES[1];
      const backDays = pkg.durationDays + 3 + k;
      pushEntry({ name: `Completed ${REF_NAMES[(k + 25) % REF_NAMES.length]}`, email: `done${k + 1}@example.com`, pkgId: pkg.id, regAt: now - backDays * DAY_MS, confAt: now - backDays * DAY_MS, reportsStopped: k > 8 });
    }

    // Coherent UPI Mismatch / Joint Payment Tickets Pending (exact TicketsPendingDialog format)
    // Link first 3 tickets directly to Bhuvnesh, Rajesh & Anita so Client Status Boxes show live tickets!
    const linkedClients = [
      { name: "Bhuvnesh Gupta", email: bEmail, gid: bGid, phone: "9876543210", joint: true, amt: 500, rec: 300, status: "PARTIAL_BUNDLE", note: "5×₹100 Joint Payment bundle (3/5 paid)" },
      { name: "Rajesh Malhotra", email: rEmail, gid: rGid, phone: "9815503344", joint: false, amt: 1000, rec: 0, status: "PENDING", note: "Client entered UTR before statement upload" },
      { name: "Anita Kapoor", email: aEmail, gid: aGid, phone: "9815501122", joint: false, amt: 1000, rec: 1000, status: "CONFIRMED", note: "Verified & confirmed against GPay statement" }
    ];
    for (let t = 1; t <= 12; t++) {
      const lc = t <= 3 ? linkedClients[t - 1] : null;
      const isJoint = lc ? lc.joint : t <= 5;
      const status = lc ? lc.status : (t <= 7 ? "PENDING" : (t <= 9 ? "PARTIAL_BUNDLE" : "CONFIRMED"));
      const target = entries[67 + (t % 10)];
      const ownerEmail = lc ? lc.email : (target ? target.ownerEmail : "");
      tickets.push({
        id: `TKT-${String(t).padStart(3, "0")}`,
        ticketNumber: `UP-${100 + t}-${String(4000 + t * 31)}`,
        personName: lc ? lc.name : (isJoint ? `Joint Family Circle #${t}` : (target ? target.personName : `Client ${t}`)),
        clientEmail: ownerEmail,
        groupId: lc ? lc.gid : groupIdFromEmail(ownerEmail),
        category: t % 2 === 0 ? "Vastu" : "Astrology",
        phone: lc ? lc.phone : (target ? target.phoneNumber : "9855892912"),
        enteredUpiRef: `UPIWAIT${100 + t}`,
        expectedAmountInr: lc ? lc.amt : (isJoint ? 500 : (target ? target.priceValue : 400)),
        receivedAmountInr: lc ? lc.rec : (isJoint ? (t * 100) : (status === "CONFIRMED" ? (target?.priceValue || 400) : 0)),
        isJointPayment: isJoint,
        status,
        note: lc ? lc.note : (isJoint ? `5×₹100 Joint Payment bundle (${Math.min(5, t)}/5 paid)` : "Client entered UTR before statement upload"),
        createdAtMillis: now - t * HOUR_MS * 6
      });
    }

    // Gift Bonus Tickets (exact GiftBonusTicket.kt GB-###-#### format)
    const gbSpecs = [
      { name: "Bhuvnesh Gupta", gid: bGid, prm: bPrm, email: bEmail, phone: "9876543210", amt: 3200, upi: "bhuvnesh@okaxis", status: "PENDING", ref: "" },
      { name: "Bhuvnesh Gupta", gid: bGid, prm: bPrm, email: bEmail, phone: "9876543210", amt: 1800, upi: "bhuvnesh@okaxis", status: "RESOLVED", ref: "UPIGFT882101" },
      { name: "Rajesh Malhotra", gid: rGid, prm: rPrm, email: rEmail, phone: "9815503344", amt: 1400, upi: "rajesh@okicici", status: "PENDING", ref: "" },
      { name: "Anita Kapoor", gid: aGid, prm: aPrm, email: aEmail, phone: "9815501122", amt: 600, upi: "anita@oksbi", status: "RESOLVED", ref: "UPIGFT882204" }
    ];
    gbSpecs.forEach((g, i) => {
      giftTickets.push({
        id: `GFT-REQ-${i + 1}`,
        ticketNumber: `GB-00${i + 1}-${4100 + i * 77}`,
        clientName: g.name, groupId: g.gid, promoterId: g.prm,
        clientEmail: g.email, whatsappNumber: g.phone,
        requestedAmountInr: g.amt, couponCodesSummary: `${generateGiftCouponCode(g.prm, i + 1, i + 10)}, ...`,
        clientUpiId: g.upi, status: g.status, paymentUpiRefNo: g.ref,
        createdAtMillis: now - (i + 2) * DAY_MS,
        resolvedAtMillis: g.status === "RESOLVED" ? now - DAY_MS : null
      });
      if (g.ref) lockedRefs.push(g.ref);
    });

    // Manual UPI Records (matched + unmatched for live auto-match testing)
    entries.slice(0, 36).forEach((e, i) => {
      upiRecords.push({
        id: `UPI-${String(i + 1).padStart(3, "0")}`, seeded: true,
        referenceNumber: e.paymentReference || `UPI41200${1000 + i}`,
        payerName: e.personName, amountText: e.priceLabel,
        sourceFile: "GPay-Statement-Dec2026.pdf",
        notes: i < 30 ? "Auto-matched against Master DB" : "Pending manual verification",
        matched: i < 30, locked: i < 15, createdAtMillis: now - (i % 14) * DAY_MS
      });
    });

    // Shared Natal Charts (mix seen / new)
    entries.filter((_, i) => i % 4 === 0).slice(0, 25).forEach((e, i) => {
      sharedCharts.push({
        id: `CHT-${String(i + 1).padStart(3, "0")}`, seeded: true,
        personName: e.personName, ownerEmail: e.ownerEmail, birthDetails: e.birthDetails,
        ascendant: e.reports.kundli.ascendant, moonSign: e.reports.kundli.moonSign,
        seenByAdmin: i % 2 === 0, createdAtMillis: now - (i % 10) * DAY_MS
      });
    });

    const state = {
      seededAtMillis: now,
      entries,
      tickets,
      giftTickets,
      upiRecords,
      sharedCharts,
      lockedRefs: [...new Set(lockedRefs)],
      catalogue: JSON.parse(JSON.stringify(DEFAULT_VASTU_CATALOGUE)),
      discountConfig: {
        isActive: false,
        fromDateMillis: now,
        toDateMillis: now + 30 * DAY_MS,
        discountPercent: 50,
        activatedAtMillis: 0
      },
      discountClockState: {
        firstSaveAtMillis: now - 2 * HOUR_MS,
        savedCount: 3,
        unlocked: false,
        firstDiscountedPaymentAtMillis: 0,
        discountedPaymentsCount: 0
      }
    };
    saveAppState(state);
    return state;
  }

  function loadAppState() {
    try {
      const raw = global.localStorage.getItem(SEED_STORAGE_KEY);
      if (!raw) return null;
      const p = JSON.parse(raw);
      return p && typeof p === "object" ? p : null;
    } catch (_) { return null; }
  }
  function saveAppState(st) {
    try { global.localStorage.setItem(SEED_STORAGE_KEY, JSON.stringify(st)); } catch (_) {}
  }
  function clearSeededEntriesOnly() {
    const st = loadAppState();
    if (!st) return null;
    st.entries = [];
    st.tickets = [];
    st.giftTickets = [];
    st.upiRecords = [];
    st.sharedCharts = [];
    saveAppState(st);
    return st;
  }

  function formatCountdown(targetMillis, nowMillis) {
    const rem = targetMillis - (nowMillis || Date.now());
    const expired = rem <= 0, abs = Math.abs(rem);
    const days = Math.floor(abs / DAY_MS), hrs = Math.floor((abs % DAY_MS) / HOUR_MS);
    const mins = Math.floor((abs % HOUR_MS) / 60000), secs = Math.floor((abs % 60000) / 1000);
    const pad = (v) => String(v).padStart(2, "0");
    return { expired, text: `${days}d ${pad(hrs)}h ${pad(mins)}m ${pad(secs)}s`, hms: `${pad(Math.floor(abs / HOUR_MS))}:${pad(mins)}:${pad(secs)}`, remainingMs: rem };
  }

  global.AstrolabeData = {
    OWNER_EMAIL, GPAY_NUMBER, UPI_ID, DAY_MS, HOUR_MS,
    DISCLAIMER_EN, DISCLAIMER_HI,
    SOLUTION_PACKAGES, VASTU_16_ZONES, DEFAULT_VASTU_CATALOGUE,
    PALM_DOT_NAMES, PALM_DOT_COORDS, TAROT_DECK, DAILY_SUVICHAR, PANCHANG_CITIES,
    groupIdFromEmail, promoterIdForGroup, isSchemeEligiblePkg,
    commissionPercentForSequence, rankForCounts, generateGiftCouponCode, buildReferenceLink,
    computeDiscountConfigActive, discountPrice, evaluateDiscountClock,
    evaluateFamily5x3m, computeAllGroupSummaries, computeClientDurationStatus, nextRankGoal,
    getPanchangFor, getTodayPanchang, buildLoShuReport, buildKundliReport, buildVastuReport, buildPalmistryReport,
    seed100FreshEntries, loadAppState, saveAppState, clearSeededEntriesOnly, formatCountdown
  };
})(typeof window !== "undefined" ? window : globalThis);
