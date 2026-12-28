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
    { name: "The Sun", arcana: "Major XIX", meaning: "Radiant clarity, family warmth, career recognition, and victory after delay.", remedy: "Offer water to Surya at sunrise & speak with gratitude." },
    { name: "The Star", arcana: "Major XVII", meaning: "Renewal of hope, spiritual healing, and silent divine protection.", remedy: "Light a ghee lamp facing North-East tonight." },
    { name: "Wheel of Fortune", arcana: "Major X", meaning: "A decisive cosmic turning point is arriving in finances and relationships.", remedy: "Complete 1 full mala (108) of calm Naam Jaap." },
    { name: "The Chariot", arcana: "Major VII", meaning: "Focused willpower overcomes scattered energy; travel or promotion favored.", remedy: "Keep your East zone clutter-free for 7 days." },
    { name: "The Empress", arcana: "Major III", meaning: "Abundance, emotional harmony, creative growth, and nurturing home peace.", remedy: "Place fresh flowers in North-West or living area." },
    { name: "The Hermit", arcana: "Major IX", meaning: "Pause for deep inner guidance before signing major commitments.", remedy: "Spend 10 quiet minutes reviewing your true priority." },
    { name: "Temperance", arcana: "Major XIV", meaning: "Balance between effort and patience heals money leaks and stress.", remedy: "Drink copper-vessel water calmly each morning." },
    { name: "The Magician", arcana: "Major I", meaning: "All four tools—mind, speech, action, devotion—are ready in your hands.", remedy: "Write one clear 28-day goal and align actions daily." },
    { name: "Strength", arcana: "Major VIII", meaning: "Gentle persistence conquers obstacles faster than anger or hurry.", remedy: "Practice calm breath during tough family talks." },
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

  function getTodayPanchang() {
    const d = new Date(), dow = d.getDay();
    const tithis = ["Shukla Dwitiya","Shukla Panchami","Shukla Saptami","Shukla Ekadashi","Krishna Tritiya","Krishna Ashtami","Purnima"];
    const naks = ["Rohini","Pushya","Ashwini","Mrigashira","Hasta","Anuradha","Shravana"];
    const yogas = ["Siddha","Shubha","Amrit","Sadhya","Saubhagya","Brahma","Preeti"];
    const varas = ["Ravivar (Sun)","Somvar (Moon)","Mangalvar (Mars)","Budhvar (Mercury)","Guruvar (Jupiter)","Shukravar (Venus)","Shanivar (Saturn)"];
    const rahu = ["04:30 – 06:00 PM","07:30 – 09:00 AM","03:00 – 04:30 PM","12:00 – 01:30 PM","01:30 – 03:00 PM","10:30 – 12:00 PM","09:00 – 10:30 AM"];
    return {
      dateStr: d.toLocaleDateString("en-IN", { weekday: "long", day: "numeric", month: "long", year: "numeric" }),
      vara: varas[dow], tithi: tithis[(d.getDate() + dow) % tithis.length],
      nakshatra: naks[(d.getDate() + d.getMonth()) % naks.length], yoga: yogas[(d.getDate() * 2 + dow) % yogas.length],
      sunrise: "06:18 AM", sunset: "06:26 PM", abhijit: "11:54 AM – 12:42 PM", rahuKaal: rahu[dow],
      suvichar: DAILY_SUVICHAR[d.getDate() % DAILY_SUVICHAR.length]
    };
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
    for (let t = 1; t <= 12; t++) {
      const isJoint = t <= 5;
      const status = t <= 7 ? "PENDING" : (t <= 9 ? "PARTIAL_BUNDLE" : "CONFIRMED");
      const target = entries[67 + (t % 10)];
      tickets.push({
        id: `TKT-${String(t).padStart(3, "0")}`,
        ticketNumber: `UP-${100 + t}-${String(4000 + t * 31)}`,
        personName: isJoint ? `Joint Family Circle #${t}` : (target ? target.personName : `Client ${t}`),
        phone: target ? target.phoneNumber : "9855892912",
        enteredUpiRef: `UPIWAIT${100 + t}`,
        expectedAmountInr: isJoint ? 500 : (target ? target.priceValue : 400),
        receivedAmountInr: isJoint ? (t * 100) : (status === "CONFIRMED" ? (target?.priceValue || 400) : 0),
        isJointPayment: isJoint,
        status,
        note: isJoint ? `5×₹100 Joint Payment bundle (${Math.min(5, t)}/5 paid)` : "Client entered UTR before statement upload",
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
    PALM_DOT_NAMES, PALM_DOT_COORDS, TAROT_DECK, DAILY_SUVICHAR,
    groupIdFromEmail, promoterIdForGroup, isSchemeEligiblePkg,
    commissionPercentForSequence, rankForCounts, generateGiftCouponCode, buildReferenceLink,
    computeDiscountConfigActive, discountPrice, evaluateDiscountClock,
    evaluateFamily5x3m, computeAllGroupSummaries,
    getTodayPanchang, buildLoShuReport, buildKundliReport, buildVastuReport, buildPalmistryReport,
    seed100FreshEntries, loadAppState, saveAppState, clearSeededEntriesOnly, formatCountdown
  };
})(typeof window !== "undefined" ? window : globalThis);
