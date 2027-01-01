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
  const SEED_STORAGE_KEY = "astrolabe_web_state_v4";
  const LEGACY_STORAGE_KEYS = [
    "astrolabe_web_state_v1",
    "astrolabe_web_state_v2",
    "astrolabe_web_state_v3",
    "astrolabe_locked_ref",
    "astrolabe_locked_ref_name",
    "astrolabe_jaap_count",
    "astrolabe_jaap_malas"
  ];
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
    const liveBase = (global.location && /^https?:$/i.test(global.location.protocol))
      ? `${global.location.origin}/`
      : "https://gen-lang-client-0521164729.web.app/";
    return senderName ? `${liveBase}?ref=${cid}&name=${encodeURIComponent(senderName.trim())}` : `${liveBase}?ref=${cid}`;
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

  // Exact 16 MahaVastu & Vedic Vastu directional zones (VastuKnowledgeData.kt parity, EN + HI)
  const VASTU_16_ZONES = [
    { code: "N", deg: 0, degrees: "348.75° – 11.25°", name: "North", nameEn: "North", nameHi: "उत्तर", element: "Water (Jal)", elementEn: "Water (Jal)", elementHi: "जल तत्व", deity: "Kuber / Soma", focus: "Money & Opportunities", attributeEn: "Money & Opportunities", attributeHi: "धन और नए अवसर", colorsEn: "White, Green, Off-White", tipEn: "Keep light, clutter-free, and well-lit. Placing a money plant, fountain, or white/off-white vase boosts cash flow and new career/business opportunities.", tipHi: "इस दिशा को हल्का, साफ-सुथरा और रोशन रखें। यहाँ मनी प्लांट, छोटा फव्वारा या सफेद/ऑफ-व्हाइट फूलदान रखने से नए अवसर और धन प्रवाह बढ़ता है।", avoidEn: "Red/pink colors, kitchen stove, heavy storage, or toilet without white tape remedy.", avoidHi: "लाल/गुलाबी रंग, रसोई का चूल्हा, भारी सामान या बिना उपचार का शौचालय।" },
    { code: "NNE", deg: 22.5, degrees: "11.25° – 33.75°", name: "North-North-East", nameEn: "North-North-East", nameHi: "उत्तर-उत्तर-पूर्व", element: "Water (Jal)", elementEn: "Water (Jal)", elementHi: "जल तत्व", deity: "Dhanvantri / Bhujanga", focus: "Health & Immunity", attributeEn: "Health & Immunity", attributeHi: "स्वास्थ्य और रोग-प्रतिरोधक क्षमता", colorsEn: "White, Soft Green, Off-White", tipEn: "Ideal zone for keeping medicines, drinking water, and daily health routines to speed recovery and boost immunity.", tipHi: "दवाइयाँ, पीने का पानी और स्वास्थ्य से जुड़ी चीजें रखने के लिए सर्वोत्तम दिशा — इससे जल्दी आराम और अच्छी रोग-प्रतिरोधक क्षमता मिलती है।", avoidEn: "Dustbins, red color, fire elements, or cluttered store.", avoidHi: "कूड़ेदान, लाल रंग, अग्नि तत्व या अनावश्यक कबाड़।" },
    { code: "NE", deg: 45, degrees: "33.75° – 56.25°", name: "North-East (Ishanya)", nameEn: "North-East (Ishanya)", nameHi: "उत्तर-पूर्व (ईशान कोण)", element: "Water (Jal)", elementEn: "Water (Jal)", elementHi: "जल तत्व", deity: "Shikhi / Ishaan", focus: "Clarity, Wisdom & Mind", attributeEn: "Clarity, Wisdom & Mind", attributeHi: "मानसिक स्पष्टता, ज्ञान और आध्यात्म", colorsEn: "White, Pale Yellow, Cream", tipEn: "Best zone for puja room, meditation, and study. Keep it super clean, open, and filled with morning sunlight for calm decision-making.", tipHi: "पूजा घर, ध्यान और अध्ययन के लिए श्रेष्ठ दिशा। इसे अत्यंत स्वच्छ और खुला रखें — इससे मन शांत रहता है और सही निर्णय लेने की क्षमता बढ़ती है।", avoidEn: "Toilet, kitchen, heavy wardrobe, stairs, or red/black walls.", avoidHi: "शौचालय, रसोई, भारी अलमारी, सीढ़ियाँ या लाल/काला रंग।" },
    { code: "ENE", deg: 67.5, degrees: "56.25° – 78.75°", name: "East-North-East", nameEn: "East-North-East", nameHi: "पूर्व-उत्तर-पूर्व", element: "Air (Vayu)", elementEn: "Air (Vayu)", elementHi: "वायु तत्व", deity: "Parjanya", focus: "Fun, Recreation & Freshness", attributeEn: "Fun, Recreation & Freshness", attributeHi: "आनंद, ताज़गी और मनोरंजन", colorsEn: "Light Green, Aqua, White", tipEn: "Ideal for drawing room seating, indoor plants, or family relaxation to keep the home joyful and lively.", tipHi: "बैठक कक्ष, हरे पौधों और परिवार के विश्राम/मनोरंजन के लिए शुभ दिशा — इससे घर में खुशी और ताज़गी बनी रहती है।", avoidEn: "Clutter, unused broken items, dark gray/yellow tones, or toilets.", avoidHi: "कबाड़, टूटी-फूटी चीजें, गहरा धूसर/पीला रंग या शौचालय।" },
    { code: "E", deg: 90, degrees: "78.75° – 101.25°", name: "East", nameEn: "East", nameHi: "पूर्व", element: "Air (Vayu)", elementEn: "Air (Vayu)", elementHi: "वायु तत्व", deity: "Indra / Surya", focus: "Social Connections & Growth", attributeEn: "Social Connections & Growth", attributeHi: "सामाजिक संपर्क और उन्नति", colorsEn: "Green, Light Wood, Cream", tipEn: "Open windows in the morning for Surya rays. Placing a copper Sun (without rays if imbalanced) or green plants strengthens networking and recognition.", tipHi: "सुबह खिड़कियाँ खोलकर सूर्य की किरणें अंदर आने दें। ताँबे का सूर्य या हरे पौधे रखने से सामाजिक संपर्क, मान-सम्मान और सरकारी कार्यों में लाभ होता है।", avoidEn: "Toilet (weakens connections), yellow/metallic clutter, or blocked windows.", avoidHi: "शौचालय, पीला रंग, धातु का कबाड़ या बंद खिड़कियाँ।" },
    { code: "ESE", deg: 112.5, degrees: "101.25° – 123.75°", name: "East-South-East", nameEn: "East-South-East", nameHi: "पूर्व-दक्षिण-पूर्व", element: "Air (Vayu)", elementEn: "Air (Vayu)", elementHi: "वायु तत्व", deity: "Bhrisha / Satya", focus: "Churning & Analysis", attributeEn: "Churning & Analysis", attributeHi: "मंथन, चिंतन और विश्लेषण", colorsEn: "Soft Green, Brown, White", tipEn: "Great for washing machine, mixer/grinder, or analytical work. Avoid bedrooms here as excess churning causes anxiety and overthinking.", tipHi: "वॉशिंग मशीन, मिक्सर और विश्लेषण के कार्यों के लिए उपयुक्त दिशा। यहाँ शयनकक्ष से बचें क्योंकि इससे अधिक चिंता और अनिर्णय की स्थिति बन सकती है।", avoidEn: "Couple bedroom, temple, or safe/locker (causes mental tension and disputes).", avoidHi: "दंपति शयनकक्ष, मंदिर या तिजोरी।" },
    { code: "SE", deg: 135, degrees: "123.75° – 146.25°", name: "South-East (Agneya)", nameEn: "South-East (Agneya)", nameHi: "दक्षिण-पूर्व (आग्नेय कोण)", element: "Fire (Agni)", elementEn: "Fire (Agni)", elementHi: "अग्नि तत्व", deity: "Agni / Antariksha", focus: "Cash Liquidity & Fire Energy", attributeEn: "Cash Liquidity & Fire Energy", attributeHi: "नकदी प्रवाह और अग्नि ऊर्जा", colorsEn: "Red, Orange, Pink, Warm Beige", tipEn: "Best direction for kitchen stove, electrical panels, and inverter. A red bulb or warm lamp energizes cash liquidity and vitality.", tipHi: "रसोई का चूल्हा, बिजली के उपकरण और इन्वर्टर के लिए श्रेष्ठ दिशा। लाल बल्ब या गर्म रोशनी रखने से नकदी प्रवाह और ऊर्जा बनी रहती है।", avoidEn: "Blue/black colors, underground water tank, mirrors, or toilet.", avoidHi: "नीला/काला रंग, भूमिगत जल टंकी, बड़ा शीशा या शौचालय।" },
    { code: "SSE", deg: 157.5, degrees: "146.25° – 168.75°", name: "South-South-East", nameEn: "South-South-East", nameHi: "दक्षिण-दक्षिण-पूर्व", element: "Fire (Agni)", elementEn: "Fire (Agni)", elementHi: "अग्नि तत्व", deity: "Pusha / Vitatha", focus: "Power & Confidence", attributeEn: "Power & Confidence", attributeHi: "शक्ति, साहस और आत्मविश्वास", colorsEn: "Red, Peach, Pink, Soft Orange", tipEn: "Great for workout area, gym equipment, or kitchen. Keep it energized to boost courage, stamina, and willpower.", tipHi: "व्यायाम कक्ष या रसोई के लिए उपयोगी दिशा। इसे सक्रिय और स्वच्छ रखने से आत्मविश्वास, साहस और कार्यशक्ति बढ़ती है।", avoidEn: "Water features, dark blue/black colors, or dampness.", avoidHi: "जल तत्व, गहरा नीला/काला रंग या सीलन।" },
    { code: "S", deg: 180, degrees: "168.75° – 191.25°", name: "South", nameEn: "South", nameHi: "दक्षिण", element: "Fire (Agni)", elementEn: "Fire (Agni)", elementHi: "अग्नि तत्व", deity: "Yama / Grihakshata", focus: "Fame, Recognition & Relaxation", attributeEn: "Fame, Recognition & Relaxation", attributeHi: "यश, प्रसिद्धि और विश्राम", colorsEn: "Red, Terracotta, Warm Coral, Pink", tipEn: "Good for bedroom (head towards South) and displaying awards/certificates to earn fame, respect, and restful sleep.", tipHi: "दक्षिण की ओर सिर करके सोने से गहरी नींद और अच्छा स्वास्थ्य मिलता है। यहाँ पुरस्कार व प्रमाणपत्र लगाने से यश और प्रसिद्धि बढ़ती है।", avoidEn: "Blue mirrors, water fountains, or open underground tanks.", avoidHi: "नीला रंग, दर्पण, पानी का फव्वारा या भूमिगत जल टंकी।" },
    { code: "SSW", deg: 202.5, degrees: "191.25° – 213.75°", name: "South-South-West", nameEn: "South-South-West", nameHi: "दक्षिण-दक्षिण-पश्चिम", element: "Earth (Prithvi)", elementEn: "Earth (Prithvi)", elementHi: "पृथ्वी तत्व", deity: "Gandharva / Bhringraja", focus: "Disposal & Expenditure", attributeEn: "Disposal & Expenditure", attributeHi: "विसर्जन और व्यय", colorsEn: "Yellow, Beige, Light Ochre", tipEn: "Ideal zone for toilet and dustbin in MahaVastu — it safely disposes waste and negative thoughts without harming wealth or health.", tipHi: "महावास्तु के अनुसार शौचालय और कूड़ेदान के लिए सबसे उपयुक्त दिशा — यहाँ से अनावश्यक विचार और अपव्यय सुरक्षित रूप से विसर्जित हो जाते हैं।", avoidEn: "Safe/locker, puja room, bedroom, or important office files (causes losses/wastage).", avoidHi: "तिजोरी, पूजा घर, शयनकक्ष या महत्वपूर्ण कागजात।" },
    { code: "SW", deg: 225, degrees: "213.75° – 236.25°", name: "South-West (Nairutya)", nameEn: "South-West (Nairutya)", nameHi: "दक्षिण-पश्चिम (नैऋत्य कोण)", element: "Earth (Prithvi)", elementEn: "Earth (Prithvi)", elementHi: "पृथ्वी तत्व", deity: "Pitru / Nairuti", focus: "Stability, Skills & Relationships", attributeEn: "Stability, Skills & Relationships", attributeHi: "स्थिरता, कौशल और संबंध", colorsEn: "Yellow, Golden, Cream, Earthy Beige", tipEn: "Best for master bedroom, heavy furniture, and family portraits in golden frames to build strong relationships, skill mastery, and stability.", tipHi: "मुख्य शयनकक्ष, भारी फर्नीचर और सुनहरे फ्रेम में परिवार की तस्वीर के लिए सर्वोत्तम दिशा — इससे रिश्तों में मधुरता, स्थिरता और कौशल बढ़ता है।", avoidEn: "Toilets, green/red colors, plants, kitchens, or underground water pits.", avoidHi: "शौचालय, हरा/लाल रंग, पौधे, रसोई या पानी का गड्ढा।" },
    { code: "WSW", deg: 247.5, degrees: "236.25° – 258.75°", name: "West-South-West", nameEn: "West-South-West", nameHi: "पश्चिम-दक्षिण-पश्चिम", element: "Space (Akasha)", elementEn: "Space (Akasha)", elementHi: "आकाश तत्व", deity: "Dauvarika", focus: "Education, Knowledge & Savings", attributeEn: "Education, Knowledge & Savings", attributeHi: "शिक्षा, विद्या और बचत", colorsEn: "White, Light Yellow, Ivory, Grey", tipEn: "Ideal zone for children's study desk, books, and savings/locker to improve academic concentration and steady savings.", tipHi: "बच्चों की पढ़ाई की मेज, किताबें और बचत/तिजोरी रखने के लिए उत्तम दिशा — इससे एकाग्रता, ज्ञान और संचित धन में वृद्धि होती है।", avoidEn: "Toilet, dustbin, dark red/green shades, or clutter.", avoidHi: "शौचालय, कूड़ेदान, गहरा लाल/हरा रंग या अव्यवस्था।" },
    { code: "W", deg: 270, degrees: "258.75° – 281.25°", name: "West", nameEn: "West", nameHi: "पश्चिम", element: "Space (Akasha)", elementEn: "Space (Akasha)", elementHi: "आकाश तत्व", deity: "Varuna / Pushpadanta", focus: "Gains & Profits", attributeEn: "Gains & Profits", attributeHi: "लाभ, प्राप्तियाँ और सफलता", colorsEn: "White, Silver, Light Grey, Cream", tipEn: "Keep your safe, cash box, or business targets/wish list here to attract reliable profits and fulfillment of desires.", tipHi: "तिजोरी, गल्ला या अपने व्यापारिक लक्ष्य/इच्छा सूची यहाँ रखें — इससे स्थिर लाभ और इच्छाओं की पूर्ति होती है।", avoidEn: "Green color, plants, red fire elements, or cluttered toilet.", avoidHi: "हरा रंग, पौधे, लाल रंग/अग्नि तत्व या शौचालय।" },
    { code: "WNW", deg: 292.5, degrees: "281.25° – 303.75°", name: "West-North-West", nameEn: "West-North-West", nameHi: "पश्चिम-उत्तर-पश्चिम", element: "Space (Akasha)", elementEn: "Space (Akasha)", elementHi: "आकाश तत्व", deity: "Asura / Shosha", focus: "Detox & Emotional Release", attributeEn: "Detox & Emotional Release", attributeHi: "तनाव मुक्ति और विषाक्तता निवारण", colorsEn: "White, Soft Grey, Pastel Cream", tipEn: "Good zone for toilet or washing machine to release emotional stress and negativity. Avoid spending long hours sleeping here.", tipHi: "शौचालय या वॉशिंग मशीन के लिए उपयुक्त दिशा, ताकि मानसिक तनाव व नकारात्मकता दूर हो सके। यहाँ अधिक समय सोने से उदासी बढ़ सकती है।", avoidEn: "Bedroom, study room, or locker (may lead to depression or low energy).", avoidHi: "शयनकक्ष, अध्ययन कक्ष या तिजोरी।" },
    { code: "NW", deg: 315, degrees: "303.75° – 326.25°", name: "North-West (Vayavya)", nameEn: "North-West (Vayavya)", nameHi: "उत्तर-पश्चिम (वायव्य कोण)", element: "Space (Akasha)", elementEn: "Space (Akasha)", elementHi: "आकाश तत्व", deity: "Vayu / Papayakshma", focus: "Support & Banking", attributeEn: "Support & Banking", attributeHi: "सहयोग, बैंक कार्य और सहायता", colorsEn: "White, Silver, Metallic Grey", tipEn: "Place banking documents, loan papers, or guest room here. Keeping white/metallic décor brings timely help from banks, staff, and society.", tipHi: "बैंक के कागजात, अतिथि कक्ष और सफेद/सिल्वर सजावट के लिए उत्तम दिशा — इससे समाज, बैंक और सहयोगियों से समय पर मदद मिलती है।", avoidEn: "Green/red walls, stove/kitchen imbalance, or heavy clutter.", avoidHi: "हरा/लाल रंग, असंतुलित अग्नि या भारी कबाड़।" },
    { code: "NNW", deg: 337.5, degrees: "326.25° – 348.75°", name: "North-North-West", nameEn: "North-North-West", nameHi: "उत्तर-उत्तर-पश्चिम", element: "Water (Jal)", elementEn: "Water (Jal)", elementHi: "जल तत्व", deity: "Naga / Soma", focus: "Attraction & Vitality", attributeEn: "Attraction & Vitality", attributeHi: "आकर्षण, प्रेम और उत्साह", colorsEn: "White, Light Grey, Cream", tipEn: "Ideal zone for married couple's intimacy and enhancing charm/brand attraction for businesses. Keep fresh flowers or pleasant fragrance here.", tipHi: "दंपति के प्रेम संबंध और व्यापार में ग्राहकों के आकर्षण के लिए शुभ दिशा। यहाँ ताज़े फूल या हल्की सुगंध रखने से सकारात्मक ऊर्जा बढ़ती है।", avoidEn: "Heavy red/yellow clutter, toilets without white remedy, or broken items.", avoidHi: "भारी लाल/पीला सामान, बिना उपचार का शौचालय या टूटी वस्तुएँ।" }
  ];

  // All 45 Devtas of Vastu Purusha Mandala (VastuKnowledgeData.kt parity)
  const VASTU_45_DEVTAS = [
    { number: 1, nameEn: "Brahma", nameHi: "ब्रह्मा", ringEn: "Center (Brahmasthan)", ringHi: "केंद्र (ब्रह्मस्थान)", zoneCode: "Center", powerEn: "Creation & Pure Energy", powerHi: "सृजन एवं शुद्ध ऊर्जा", tipEn: "Keep the exact center open, bright, and pillar-free to let all 45 devtas receive balanced life force.", tipHi: "घर के ठीक केंद्र (ब्रह्मस्थान) को खुला, स्वच्छ और हल्का रखें ताकि सभी 45 देवताओं को संतुलित ऊर्जा मिले।" },
    { number: 2, nameEn: "Bhudhar", nameHi: "भूधर", ringEn: "Inner Ring", ringHi: "आंतरिक घेरा", zoneCode: "N", powerEn: "Foundation & Manifestation", powerHi: "स्थिर आधार और कार्यसिद्धि", tipEn: "Supports turning plans into real outcomes. Keep North-center free from heavy junk or pits.", tipHi: "योजनाओं को साकार करने की शक्ति देता है। उत्तर मध्य भाग में भारी कबाड़ या गड्ढा न रखें।" },
    { number: 3, nameEn: "Aryama", nameHi: "अर्यमा", ringEn: "Inner Ring", ringHi: "आंतरिक घेरा", zoneCode: "E", powerEn: "Social Links & Harmony", powerHi: "सामाजिक संबंध और सामंजस्य", tipEn: "Governs friendships, weddings, and alliances. Keep East-center bright and welcoming.", tipHi: "मित्रता, विवाह और साझेदारी को मजबूत करता है। पूर्व मध्य भाग को उज्ज्वल और खुला रखें।" },
    { number: 4, nameEn: "Vivaswan", nameHi: "विवस्वान", ringEn: "Inner Ring", ringHi: "आंतरिक घेरा", zoneCode: "S", powerEn: "Fame & Administration", powerHi: "यश, नेतृत्व और प्रशासन", tipEn: "Radiates authority and control over life. Avoid dampness or clutter in South-center.", tipHi: "नेतृत्व क्षमता और नियंत्रण बढ़ाता है। दक्षिण मध्य भाग में सीलन और अव्यवस्था से बचें।" },
    { number: 5, nameEn: "Mitra", nameHi: "मित्र", ringEn: "Inner Ring", ringHi: "आंतरिक घेरा", zoneCode: "W", powerEn: "Inspiration & Partnerships", powerHi: "प्रेरणा और सहयोग", tipEn: "Triggers helpful actions and trustworthy partnerships. Keep West-center balanced with white/ivory tones.", tipHi: "सकारात्मक प्रेरणा और विश्वसनीय सहयोग देता है। पश्चिम मध्य भाग को सफेद/क्रीम रंगों से संतुलित रखें।" },
    { number: 6, nameEn: "Apaha", nameHi: "आपः", ringEn: "Middle Ring", ringHi: "मध्यम घेरा", zoneCode: "NE", powerEn: "Immunity & Healing", powerHi: "रोग-निवारण और शुद्धता", tipEn: "Provides pure healing energy. Place clean drinking water or gentle light in NE inner corner.", tipHi: "शुद्ध स्वास्थ्यवर्धक ऊर्जा देता है। ईशान आंतरिक भाग में स्वच्छ जल या हल्का प्रकाश रखें।" },
    { number: 7, nameEn: "Apahavatsa", nameHi: "आपवत्स", ringEn: "Middle Ring", ringHi: "मध्यम घेरा", zoneCode: "NE", powerEn: "Carrying Nutrition & Flow", powerHi: "पोषण और प्रवाह", tipEn: "Helps nutrients, ideas, and medicines reach their goal. Never place garbage or red bulb here.", tipHi: "अच्छी ऊर्जा और औषधियों का सही प्रभाव बढ़ाता है। यहाँ कूड़ा या लाल बल्ब न रखें।" },
    { number: 8, nameEn: "Savita", nameHi: "सविता", ringEn: "Middle Ring", ringHi: "मध्यम घेरा", zoneCode: "SE", powerEn: "Spark of Action", powerHi: "कार्य प्रारंभ करने की ऊर्जा", tipEn: "Gives motivation to start projects. Maintain warm, tidy fire-zone balance.", tipHi: "नए कार्यों को शुरू करने का उत्साह देता है। आग्नेय आंतरिक क्षेत्र को साफ और संतुलित रखें।" },
    { number: 9, nameEn: "Savitra", nameHi: "सावित्र", ringEn: "Middle Ring", ringHi: "मध्यम घेरा", zoneCode: "SE", powerEn: "Cash Conversion & Yield", powerHi: "धन प्राप्ति और उत्पादन", tipEn: "Converts effort into liquid cash flow. Avoid blue/water seepage in inner SE.", tipHi: "मेहनत को धन प्रवाह में बदलता है। यहाँ नीला रंग या पानी का रिसाव न होने दें।" },
    { number: 10, nameEn: "Indra", nameHi: "इंद्र", ringEn: "Middle Ring", ringHi: "मध्यम घेरा", zoneCode: "SW", powerEn: "Mastery & Resource Growth", powerHi: "विस्तार और समृद्धि", tipEn: "Strengthens business growth and protection. Yellow/golden tones balance Indra.", tipHi: "व्यवसाय विस्तार और सुरक्षा बढ़ाता है। पीला व सुनहरा रंग इंद्र ऊर्जा को मजबूत करता है।" },
    { number: 11, nameEn: "Jaya", nameHi: "जय", ringEn: "Middle Ring", ringHi: "मध्यम घेरा", zoneCode: "SW", powerEn: "Victory & Tools", powerHi: "विजय और कौशल उपकरण", tipEn: "Grants success in competitions and legal matters. Keep office tools or skills items neatly placed.", tipHi: "प्रतियोगिता और कार्यों में विजय दिलाता है। अपने कार्य-उपकरण यहाँ व्यवस्थित रखें।" },
    { number: 12, nameEn: "Rudra", nameHi: "रुद्र", ringEn: "Middle Ring", ringHi: "मध्यम घेरा", zoneCode: "NW", powerEn: "Support & Stability of Mind", powerHi: "मानसिक संतुलन और प्रवाह", tipEn: "Ensures emotional release and smooth flow of support. Avoid red paint or blocked corners.", tipHi: "भावनात्मक तनाव कम करता है और सहयोग का प्रवाह बनाए रखता है। लाल रंग से बचें।" },
    { number: 13, nameEn: "Rajyakshma", nameHi: "राज्यक्ष्मा", ringEn: "Middle Ring", ringHi: "मध्यम घेरा", zoneCode: "NW", powerEn: "Retention & Strength", powerHi: "संचय और रक्षा शक्ति", tipEn: "Protects savings and inner strength when clean and balanced with light metallic shades.", tipHi: "बचत और आंतरिक शक्ति की रक्षा करता है। हल्के सफेद/सिल्वर रंग यहाँ शुभ होते हैं।" },
    { number: 14, nameEn: "Roga", nameHi: "रोग", ringEn: "Outer Ring (N1)", ringHi: "बाहरी घेरा (N1)", zoneCode: "NW", powerEn: "Weakness if entry", powerHi: "दोष होने पर कमजोरी/रोग", tipEn: "Avoid main gate or bedroom stress here; balance with mild silver/white.", tipHi: "यहाँ मुख्य द्वार से बचें; हल्के सफेद या सिल्वर रंग से संतुलन रखें।" },
    { number: 15, nameEn: "Naga", nameHi: "नाग", ringEn: "Outer Ring (N2)", ringHi: "बाहरी घेरा (N2)", zoneCode: "NNW", powerEn: "Desires & Fear", powerHi: "इच्छा और भय", tipEn: "Keep calm and clutter-free to prevent jealousy or hidden worries.", tipHi: "इसे स्वच्छ रखें ताकि ईर्ष्या या अनावश्यक भय दूर रहे।" },
    { number: 16, nameEn: "Mukhya", nameHi: "मुख्य", ringEn: "Outer Ring (N3)", ringHi: "बाहरी घेरा (N3)", zoneCode: "N", powerEn: "Chief Prosperity", powerHi: "प्रमुख समृद्धि", tipEn: "Auspicious entry zone! Keep clean and brightly lit for wealth and leadership.", tipHi: "अत्यंत शुभ प्रवेश द्वार! धन और नेतृत्व शक्ति के लिए स्वच्छ व रोशन रखें।" },
    { number: 17, nameEn: "Bhallat", nameHi: "भल्लाट", ringEn: "Outer Ring (N4)", ringHi: "बाहरी घेरा (N4)", zoneCode: "N", powerEn: "Abundance & Huge Wealth", powerHi: "प्रचुर धन और संपदा", tipEn: "Best North gate for inheritance, big wealth, and business expansion.", tipHi: "पैतृक लाभ, बड़े धन और व्यापार वृद्धि के लिए सर्वश्रेष्ठ उत्तर द्वार।" },
    { number: 18, nameEn: "Soma", nameHi: "सोम", ringEn: "Outer Ring (N5)", ringHi: "बाहरी घेरा (N5)", zoneCode: "N", powerEn: "Divine Wealth & Calm", powerHi: "दिव्य धन और शांति", tipEn: "Brings spiritual growth, peaceful mind, and steady prosperity.", tipHi: "मानसिक शांति, आध्यात्मिक उन्नति और स्थिर समृद्धि देता है।" },
    { number: 19, nameEn: "Bhujanga", nameHi: "भुजंग", ringEn: "Outer Ring (N6)", ringHi: "बाहरी घेरा (N6)", zoneCode: "NNE", powerEn: "Healing & Remedies", powerHi: "औषधि और रक्षा", tipEn: "Good for medicine storage when neat; avoid main entry to prevent misunderstandings.", tipHi: "दवाइयों हेतु अच्छा स्थान; मुख्य द्वार होने पर आपसी गलतफहमी से सावधान रहें।" },
    { number: 20, nameEn: "Aditi", nameHi: "अदिति", ringEn: "Outer Ring (N7)", ringHi: "बाहरी घेरा (N7)", zoneCode: "NNE", powerEn: "Security & Protection", powerHi: "सुरक्षा और संरक्षण", tipEn: "Mother of Devas — strengthens family bonding and inner safety.", tipHi: "परिवार में एकता, सुरक्षा और मानसिक संतुलन बढ़ाती है।" },
    { number: 21, nameEn: "Diti", nameHi: "दिति", ringEn: "Outer Ring (N8)", ringHi: "बाहरी घेरा (N8)", zoneCode: "NE", powerEn: "Vision & Foresight", powerHi: "दूरदृष्टि और स्पष्टता", tipEn: "Clear mind and future vision when open and clean; avoid heavy storage.", tipHi: "स्पष्ट सोच और दूरदृष्टि देता है; यहाँ भारी सामान न रखें।" },
    { number: 22, nameEn: "Shikhi", nameHi: "शिखी", ringEn: "Outer Ring (E1)", ringHi: "बाहरी घेरा (E1)", zoneCode: "NE", powerEn: "Fire of Knowledge", powerHi: "ज्ञान की ज्योति", tipEn: "Good for deep meditation and spiritual flame; avoid entry gate here.", tipHi: "ध्यान और साधना हेतु शुभ; यहाँ मुख्य द्वार बनाने से बचें।" },
    { number: 23, nameEn: "Parjanya", nameHi: "पर्जन्य", ringEn: "Outer Ring (E2)", ringHi: "बाहरी घेरा (E2)", zoneCode: "ENE", powerEn: "Rain of Prosperity", powerHi: "समृद्धि की वर्षा", tipEn: "Fosters nourishment and comfort; keep indoor plants fresh here.", tipHi: "सुख-सुविधा और ताज़गी लाता है; हरे पौधों के लिए उपयुक्त स्थान।" },
    { number: 24, nameEn: "Jayanta", nameHi: "जयंत", ringEn: "Outer Ring (E3)", ringHi: "बाहरी घेरा (E3)", zoneCode: "E", powerEn: "Victory & Success", powerHi: "विजय और सफलता", tipEn: "Highly auspicious East gate bringing steady progress and victories.", tipHi: "अत्यंत शुभ पूर्व द्वार — निरंतर सफलता और उन्नति देता है।" },
    { number: 25, nameEn: "Indra (Mahendra)", nameHi: "इंद्र (महेंद्र)", ringEn: "Outer Ring (E4)", ringHi: "बाहरी घेरा (E4)", zoneCode: "E", powerEn: "Authority & Government Favor", powerHi: "प्रतिष्ठा और राज-कृपा", tipEn: "Best East gate for networking with influential people and growth.", tipHi: "प्रभावशाली लोगों से संपर्क और उच्च पद प्राप्ति के लिए सर्वश्रेष्ठ पूर्व द्वार।" },
    { number: 26, nameEn: "Surya", nameHi: "सूर्य", ringEn: "Outer Ring (E5)", ringHi: "बाहरी घेरा (E5)", zoneCode: "E", powerEn: "Health, Vision & Energy", powerHi: "तेज, स्वास्थ्य और ऊर्जा", tipEn: "Strong sunlight and vitality. Avoid clutter or dark curtains here.", tipHi: "स्वास्थ्य और आत्मतेज बढ़ाता है। भारी पर्दों या अंधेरे से बचें।" },
    { number: 27, nameEn: "Satya", nameHi: "सत्य", ringEn: "Outer Ring (E6)", ringHi: "बाहरी घेरा (E6)", zoneCode: "ESE", powerEn: "Truth & Ethics", powerHi: "सत्य और विश्वास", tipEn: "Supports honesty; avoid main entry if it causes over-strict rigidity.", tipHi: "ईमानदारी और विश्वास को बल देता है; संतुलित रखें।" },
    { number: 28, nameEn: "Bhrisha", nameHi: "भृश", ringEn: "Outer Ring (E7)", ringHi: "बाहरी घेरा (E7)", zoneCode: "ESE", powerEn: "Churning Energy", powerHi: "मंथन ऊर्जा", tipEn: "Avoid bedroom and main gate here to prevent restlessness.", tipHi: "शयनकक्ष और मुख्य द्वार से बचें ताकि अनावश्यक बेचैनी न हो।" },
    { number: 29, nameEn: "Antariksha", nameHi: "अंतरिक्ष", ringEn: "Outer Ring (E8)", ringHi: "बाहरी घेरा (E8)", zoneCode: "SE", powerEn: "Space & Cosmic Link", powerHi: "अंतरिक्ष और विस्तार", tipEn: "Keep clean and uncluttered; avoid main door facing directly out here.", tipHi: "साफ और संतुलित रखें; यहाँ मुख्य द्वार टालें।" },
    { number: 30, nameEn: "Anila (Vayu)", nameHi: "अनिल (वायु)", ringEn: "Outer Ring (S1)", ringHi: "बाहरी घेरा (S1)", zoneCode: "SE", powerEn: "Movement & Wind", powerHi: "गति और वायु ऊर्जा", tipEn: "Supports kitchen energy; not recommended for main entry.", tipHi: "रसोई हेतु सहायक; मुख्य द्वार के लिए उपयुक्त नहीं।" },
    { number: 31, nameEn: "Pusha", nameHi: "पूषा", ringEn: "Outer Ring (S2)", ringHi: "बाहरी घेरा (S2)", zoneCode: "SSE", powerEn: "Nourishment & Growth", powerHi: "पोषण और प्रगति", tipEn: "Gives strength and helpful guidance for business tasks.", tipHi: "कार्य और व्यवसाय में पोषण व मार्गदर्शन देता है।" },
    { number: 32, nameEn: "Vitatha", nameHi: "वितथ", ringEn: "Outer Ring (S3)", ringHi: "बाहरी घेरा (S3)", zoneCode: "SSE", powerEn: "Ambition & Wealth Drive", powerHi: "धन कमाने की महत्वाकांक्षा", tipEn: "Positive South entry when balanced — brings immense wealth and ambition.", tipHi: "संतुलित होने पर शुभ दक्षिण द्वार — प्रचुर धन और प्रगति दिलाता है।" },
    { number: 33, nameEn: "Grihakshata", nameHi: "गृहक्षत", ringEn: "Outer Ring (S4)", ringHi: "बाहरी घेरा (S4)", zoneCode: "S", powerEn: "Prosperity & Home Strength", powerHi: "समृद्धि और गृह-शक्ति", tipEn: "Auspicious South entry supporting name, fame, and business stability.", tipHi: "शुभ दक्षिण द्वार — नाम, प्रसिद्धि और पारिवारिक स्थिरता बढ़ाता है।" },
    { number: 34, nameEn: "Yama", nameHi: "यम", ringEn: "Outer Ring (S5)", ringHi: "बाहरी घेरा (S5)", zoneCode: "S", powerEn: "Discipline & Order", powerHi: "अनुशासन और नियम", tipEn: "Brings strict discipline; avoid main entry without brass/copper strip remedy.", tipHi: "अनुशासन सिखाता है; मुख्य द्वार होने पर विशेषज्ञ वास्तु उपचार आवश्यक।" },
    { number: 35, nameEn: "Gandharva", nameHi: "गंधर्व", ringEn: "Outer Ring (S6)", ringHi: "बाहरी घेरा (S6)", zoneCode: "SSW", powerEn: "Arts & Performance", powerHi: "कला और संगीत", tipEn: "Supports creativity when calm, but avoid main gate to prevent drain of wealth.", tipHi: "कला के लिए अच्छा, पर मुख्य द्वार होने पर धन हानि से बचें।" },
    { number: 36, nameEn: "Bhringraja", nameHi: "भृंगराज", ringEn: "Outer Ring (S7)", ringHi: "बाहरी घेरा (S7)", zoneCode: "SSW", powerEn: "Extraction & Detox", powerHi: "विसर्जन और शुद्धि", tipEn: "Best used for disposal/toilet zone rather than living or entrance.", tipHi: "विसर्जन व शौचालय हेतु उपयुक्त, मुख्य द्वार के लिए अशुभ।" },
    { number: 37, nameEn: "Mriga", nameHi: "मृग", ringEn: "Outer Ring (S8)", ringHi: "बाहरी घेरा (S8)", zoneCode: "SW", powerEn: "Search & Curiosity", powerHi: "खोज और जिज्ञासा", tipEn: "Avoid main gate here so family energy stays stable and grounded.", tipHi: "यहाँ मुख्य द्वार से बचें ताकि परिवार में स्थिरता बनी रहे।" },
    { number: 38, nameEn: "Pitru", nameHi: "पितृ", ringEn: "Outer Ring (W1)", ringHi: "बाहरी घेरा (W1)", zoneCode: "SW", powerEn: "Ancestors & Roots", powerHi: "पूर्वज और वंश शक्ति", tipEn: "Honor ancestors with warm yellow/gold frame photos; avoid main door here.", tipHi: "पितरों की तस्वीर सुनहरे फ्रेम में रखें; यहाँ मुख्य द्वार न बनाएं।" },
    { number: 39, nameEn: "Dauvarika", nameHi: "दौवारिक", ringEn: "Outer Ring (W2)", ringHi: "बाहरी घेरा (W2)", zoneCode: "WSW", powerEn: "Guardian of Wisdom", powerHi: "विद्या का रक्षक", tipEn: "Supports learning and careful decisions; avoid unstable main gate.", tipHi: "शिक्षा और विवेक देता है; मुख्य द्वार से बचें।" },
    { number: 40, nameEn: "Sugriva", nameHi: "सुग्रीव", ringEn: "Outer Ring (W3)", ringHi: "बाहरी घेरा (W3)", zoneCode: "W", powerEn: "Gains & Friendship", powerHi: "लाभ और मैत्री", tipEn: "Very auspicious West gate — attracts steady profits and helpful friends.", tipHi: "अत्यंत शुभ पश्चिम द्वार — निरंतर लाभ और अच्छे मित्र देता है।" },
    { number: 41, nameEn: "Pushpadanta", nameHi: "पुष्पदंत", ringEn: "Outer Ring (W4)", ringHi: "बाहरी घेरा (W4)", zoneCode: "W", powerEn: "Fulfillment of Desires", powerHi: "मनोकामना पूर्ति", tipEn: "Best West entry for all-round wealth, profits, and success.", tipHi: "धन, लाभ और हर कार्य में सफलता के लिए सर्वश्रेष्ठ पश्चिम द्वार।" },
    { number: 42, nameEn: "Varuna", nameHi: "वरुण", ringEn: "Outer Ring (W5)", ringHi: "बाहरी घेरा (W5)", zoneCode: "W", powerEn: "Cosmic Law & Flow", powerHi: "नियम और विशालता", tipEn: "Encourages global thinking and stability; good for study and business.", tipHi: "व्यापक सोच और कार्य स्थिरता देता है; व्यापार हेतु शुभ।" },
    { number: 43, nameEn: "Asura", nameHi: "असुर", ringEn: "Outer Ring (W6)", ringHi: "बाहरी घेरा (W6)", zoneCode: "WNW", powerEn: "Release & Hidden Forces", powerHi: "मुक्ति और मानसिक शुद्धि", tipEn: "Keep clean and neutral; main entry here may raise anxiety.", tipHi: "स्वच्छ रखें; यहाँ मुख्य द्वार मानसिक तनाव बढ़ा सकता है।" },
    { number: 44, nameEn: "Shosha", nameHi: "शोष", ringEn: "Outer Ring (W7)", ringHi: "बाहरी घेरा (W7)", zoneCode: "WNW", powerEn: "Drying / Detoxification", powerHi: "शोषण और विषाक्तता मुक्ति", tipEn: "Works well for toilet/wash area; avoid sleeping or placing locker here.", tipHi: "शौचालय या धुलाई क्षेत्र हेतु ठीक; सोने या तिजोरी के लिए अनुपयुक्त।" },
    { number: 45, nameEn: "Papayakshma", nameHi: "पापयक्ष्मा", ringEn: "Outer Ring (W8)", ringHi: "बाहरी घेरा (W8)", zoneCode: "NW", powerEn: "Weakness if afflicted", powerHi: "दोष होने पर अवरोध", tipEn: "Keep clutter-free with bright white light so support flows freely.", tipHi: "साफ और रोशन रखें ताकि मानसिक और आर्थिक अवरोध न आएं।" }
  ];

  // Exact 4 corner presets (VastuCornerGuideDialog.kt parity)
  const VASTU_CORNER_PRESETS = [
    { code: "NE", labelEn: "North-East", labelHi: "ईशान कोण", centerDegree: 45 },
    { code: "SE", labelEn: "South-East", labelHi: "आग्नेय कोण", centerDegree: 135 },
    { code: "SW", labelEn: "South-West", labelHi: "नैऋत्य कोण", centerDegree: 225 },
    { code: "NW", labelEn: "North-West", labelHi: "वायव्य कोण", centerDegree: 315 }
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

  // Real-person photography mapped to each faith path (replaces digital silhouettes everywhere)
  const JAAP_REAL_PERSON_MEDIA = {
    HINDU:     { img: "images/jaap-person-hindu.jpg",     labelEn: "Hindu · Vedic Naam Jaap",        labelHi: "हिंदू · वैदिक नाम जाप",          mantra: "ॐ नमः शिवाय",                     speechEn: "Om Namah Shivaya. Chant calmly with your breath and touch each finger joint gently.", speechHi: "ॐ नमः शिवाय। शांत श्वास के साथ प्रत्येक उंगली के जोड़ पर जप करें।" },
    SIKH:      { img: "images/jaap-person-sikh.jpg",      labelEn: "Sikh · Waheguru Simran",         labelHi: "सिख · वाहेगुरु सिमरन",           mantra: "ਵਾਹਿਗੁਰੂ · सतनाम वाहेगुरु",        speechEn: "Satnam Waheguru. Breathe softly and remember the Wondrous Creator.",                   speechHi: "सतनाम वाहेगुरु। शांत श्वास के साथ सच्चे मन से सिमरन करें।" },
    MUSLIM:    { img: "images/jaap-person-muslim.jpg",    labelEn: "Muslim · Peaceful Zikr",         labelHi: "मुस्लिम · शांत ज़िक्र",          mantra: "अस्तग़फ़िरुल्लाह · सुब्हान अल्लाह", speechEn: "Astaghfirullah. Subhan Allah. Calm remembrance brings deep peace to the heart.",        speechHi: "अस्तग़फ़िरुल्लाह। सुब्हान अल्लाह। सच्चा ज़िक्र हृदय को शांति देता है।" },
    CHRISTIAN: { img: "images/jaap-person-christian.jpg", labelEn: "Christian · Grace & Peace",      labelHi: "ईसाई · कृपा व शांति प्रार्थना",  mantra: "Lord, fill my home with peace",   speechEn: "Lord, fill my heart and home with Your peace, wisdom, and steady grace.",              speechHi: "हे प्रभु, मेरे हृदय और घर को अपनी शांति, बुद्धि और कृपा से भर दें।" },
    OTHERS:    { img: "images/jaap-person-others.jpg",    labelEn: "Others · Positive Affirmations", labelHi: "अन्य · सकारात्मक विचार",         mantra: "I am calm, protected & abundant", speechEn: "I am calm, protected, grateful, and open to abundance today.",                         speechHi: "मैं शांत, सुरक्षित, कृतज्ञ और समृद्धि के लिए तैयार हूँ।" }
  };

  // Advanced Tarot Spreads (rendered as direct BUTTONS, not dropdown!)
  const TAROT_SPREADS = [
    { id: "single",   count: 1, labelEn: "1-Card Daily",         labelHi: "1 कार्ड · दैनिक",      icon: "☀",  positions: ["Today's Energy / आज की ऊर्जा"] },
    { id: "three",    count: 3, labelEn: "3-Card Past/Now/Next", labelHi: "3 कार्ड · त्रिकाल",     icon: "⏳", positions: ["Past / भूत", "Present / वर्तमान", "Future / भविष्य"] },
    { id: "yesno",    count: 3, labelEn: "Yes / No Oracle",      labelHi: "हाँ / नहीं उत्तर",      icon: "❓", positions: ["Core Energy / मुख्य ऊर्जा", "Hidden Factor / छुपा पक्ष", "Outcome Signal / परिणाम संकेत"] },
    { id: "love",     count: 3, labelEn: "Love & Family",        labelHi: "प्रेम व परिवार",        icon: "💞", positions: ["You / आप", "Partner or Family / साथी/परिवार", "Bond Path / संबंध दिशा"] },
    { id: "career",   count: 4, labelEn: "Career & Money",       labelHi: "करियर व धन",            icon: "💼", positions: ["Current Role / स्थिति", "Block / बाधा", "Action / कर्म", "Reward / फल"] },
    { id: "life5",    count: 5, labelEn: "5-Card Life Cross",    labelHi: "5 कार्ड · जीवन क्रॉस",  icon: "✝",  positions: ["Center / केंद्र", "Challenge / चुनौती", "Root / मूल", "Support / सहयोग", "Blessing / आशीर्वाद"] },
    { id: "chakra7",  count: 7, labelEn: "7-Chakra Alignment",   labelHi: "7 चक्र संतुलन",         icon: "🪷", positions: ["Root / मूलाधार", "Sacral / स्वाधिष्ठान", "Solar / मणिपुर", "Heart / अनाहत", "Throat / विशुद्ध", "Third Eye / आज्ञा", "Crown / सहस्रार"] }
  ];

  const TAROT_META_BY_IDX = [
    { element: "Air · वायु",   planet: "Uranus / Rahu",    timing: "1–3 Days",     yesNo: "Yes (Leap)" },
    { element: "Air · वायु",   planet: "Mercury · बुध",    timing: "This Week",    yesNo: "Strong Yes" },
    { element: "Water · जल",   planet: "Moon · चंद्र",     timing: "Next Full Moon", yesNo: "Wait & Observe" },
    { element: "Earth · पृथ्वी", planet: "Venus · शुक्र",  timing: "1–3 Months",   yesNo: "Strong Yes" },
    { element: "Fire · अग्नि", planet: "Mars · मंगल",      timing: "This Month",   yesNo: "Yes (Structure)" },
    { element: "Earth · पृथ्वी", planet: "Jupiter · गुरु", timing: "Thursday Cycle", yesNo: "Yes (Guidance)" },
    { element: "Air · वायु",   planet: "Mercury · बुध",    timing: "2–4 Weeks",    yesNo: "Yes (Aligned)" },
    { element: "Water · जल",   planet: "Moon · चंद्र",     timing: "7–21 Days",    yesNo: "Strong Yes" },
    { element: "Fire · अग्नि", planet: "Sun · सूर्य",      timing: "Steady Growth", yesNo: "Yes (Patience)" },
    { element: "Earth · पृथ्वी", planet: "Mercury · बुध",  timing: "2–6 Weeks",    yesNo: "Pause & Reflect" },
    { element: "Fire · अग्नि", planet: "Jupiter · गुरु",   timing: "Sudden Shift", yesNo: "Strong Yes" },
    { element: "Air · वायु",   planet: "Venus · शुक्र",    timing: "Legal / Fair Cycle", yesNo: "Balanced / Conditional" },
    { element: "Water · जल",   planet: "Saturn · शनि",    timing: "Delayed",      yesNo: "Wait / Pause" },
    { element: "Water · जल",   planet: "Mars / Ketu",      timing: "Transition",   yesNo: "No (Old Path Ends)" },
    { element: "Fire · अग्नि", planet: "Jupiter · गुरु",   timing: "1–2 Months",   yesNo: "Yes (Moderate)" },
    { element: "Earth · पृथ्वी", planet: "Saturn · शनि",  timing: "Heavy Cycle",  yesNo: "No (Release Habit)" },
    { element: "Fire · अग्नि", planet: "Mars · मंगल",      timing: "Abrupt Turn",  yesNo: "No (Reset First)" },
    { element: "Air · वायु",   planet: "Saturn / Moon",    timing: "Healing Phase", yesNo: "Strong Yes" },
    { element: "Water · जल",   planet: "Moon · चंद्र",     timing: "18–30 Days",   yesNo: "Unclear / Wait" },
    { element: "Fire · अग्नि", planet: "Sun · सूर्य",      timing: "Immediate",    yesNo: "Definite Yes ★" },
    { element: "Fire · अग्नि", planet: "Jupiter / Ketu",   timing: "Turning Point", yesNo: "Yes (Awaken)" },
    { element: "Earth · पृथ्वी", planet: "Saturn · शनि",  timing: "Cycle Complete", yesNo: "Definite Yes ★" }
  ];

  function getTarotCardMeta(cardIdx) {
    return TAROT_META_BY_IDX[cardIdx % TAROT_META_BY_IDX.length];
  }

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

  const TITHI_DEVTA_LIST = [
    { nameEn: "Agni Dev",     nameHi: "अग्नि देव",       jaapEn: "Om Agnaye Namah (108)",         jaapHi: "ॐ अग्नये नमः (108)",             faithKey: "HINDU" },
    { nameEn: "Brahma Dev",   nameHi: "ब्रह्मा देव",     jaapEn: "Om Brahmane Namah (108)",       jaapHi: "ॐ ब्रह्मणे नमः (108)",           faithKey: "HINDU" },
    { nameEn: "Maa Gauri",    nameHi: "माँ गौरी",        jaapEn: "Om Gauriye Namah (108)",        jaapHi: "ॐ गौर्यै नमः (108)",            faithKey: "HINDU" },
    { nameEn: "Shri Ganesha", nameHi: "श्री गणेश",       jaapEn: "Om Gam Ganapataye Namah (108)", jaapHi: "ॐ गं गणपतये नमः (108)",         faithKey: "HINDU" },
    { nameEn: "Naga Devta",   nameHi: "नाग देवता",       jaapEn: "Om Nagebhyo Namah (108)",       jaapHi: "ॐ नागेभ्यो नमः (108)",          faithKey: "HINDU" },
    { nameEn: "Kartikeya",    nameHi: "कार्तिकेय",       jaapEn: "Om Sharavanabhavaya Namah (108)", jaapHi: "ॐ शरवणभवाय नमः (108)",        faithKey: "HINDU" },
    { nameEn: "Surya Dev",    nameHi: "सूर्य देव",       jaapEn: "Om Suryaya Namah (108)",        jaapHi: "ॐ सूर्याय नमः (108)",           faithKey: "HINDU" },
    { nameEn: "Maa Durga",    nameHi: "माँ दुर्गा",      jaapEn: "Om Dum Durgayei Namah (108)",   jaapHi: "ॐ दुं दुर्गायै नमः (108)",      faithKey: "HINDU" },
    { nameEn: "Maa Ambika",   nameHi: "माँ अम्बिका",     jaapEn: "Om Ambikayei Namah (108)",      jaapHi: "ॐ अम्बिकायै नमः (108)",         faithKey: "HINDU" },
    { nameEn: "Yama / Dharma", nameHi: "धर्मराज",        jaapEn: "Om Dharmaya Namah (108)",       jaapHi: "ॐ धर्माय नमः (108)",            faithKey: "HINDU" },
    { nameEn: "Shri Vishnu",  nameHi: "श्री विष्णु",     jaapEn: "Om Namo Bhagavate Vasudevaya (108)", jaapHi: "ॐ नमो भगवते वासुदेवाय (108)", faithKey: "HINDU" },
    { nameEn: "Shri Hari",    nameHi: "श्री हरि",        jaapEn: "Om Namo Narayanaya (108)",      jaapHi: "ॐ नमो नारायणाय (108)",          faithKey: "HINDU" },
    { nameEn: "Lord Shiva",   nameHi: "भगवान शिव",       jaapEn: "Om Namah Shivaya (108)",        jaapHi: "ॐ नमः शिवाय (108)",             faithKey: "HINDU" },
    { nameEn: "Rudra / Kali", nameHi: "रुद्र / माँ काली", jaapEn: "Om Rudraya Namah (108)",       jaapHi: "ॐ रुद्राय नमः (108)",           faithKey: "HINDU" },
    { nameEn: "Chandra Dev (Purnima)", nameHi: "चंद्र देव (पूर्णिमा)", jaapEn: "Om Som Somaya Namah (108)", jaapHi: "ॐ सों सोमाय नमः (108)", faithKey: "HINDU" },
    { nameEn: "Pitru Devta (Amavasya)", nameHi: "पितृ देव (अमावस्या)", jaapEn: "Om Pitribhyo Namah (108)", jaapHi: "ॐ पितृभ्यो नमः (108)", faithKey: "HINDU" }
  ];

  const NAKSHATRA_DEVTA_LIST = [
    ["Ashwini Kumaras","अश्विनी कुमार","Ketu"], ["Yama Dev","यम देव","Venus"], ["Agni Dev","अग्नि देव","Sun"],
    ["Brahma / Prajapati","ब्रह्मा देव","Moon"], ["Soma (Moon)","सोम देव","Mars"], ["Rudra","रुद्र देव","Rahu"],
    ["Aditi","माँ अदिति","Jupiter"], ["Brihaspati","बृहस्पति देव","Saturn"], ["Sarpa Dev","सर्प देव","Mercury"],
    ["Pitris","पितृ गण","Ketu"], ["Bhaga Dev","भग देव","Venus"], ["Aryaman","अर्यमा","Sun"],
    ["Savitar (Sun)","सविता देव","Moon"], ["Vishvakarma","विश्वकर्मा","Mars"], ["Vayu Dev","वायु देव","Rahu"],
    ["Indragni","इंद्राग्नि","Jupiter"], ["Mitra Dev","मित्र देव","Saturn"], ["Indra Dev","इंद्र देव","Mercury"],
    ["Nirriti / Maa Kali","निरृति / काली","Ketu"], ["Apas (Water)","आपस देव","Venus"], ["Vishvadevas","विश्वदेव","Sun"],
    ["Shri Vishnu","श्री विष्णु","Moon"], ["Vasus (8)","अष्ट वसु","Mars"], ["Varuna Dev","वरुण देव","Rahu"],
    ["Aja Ekapada","अज एकपाद","Jupiter"], ["Ahirbudhnya","अहिर्बुध्न्य","Saturn"], ["Pushan","पूषा देव","Mercury"]
  ];

  const SUBLORD_DEVTA_MAP = {
    Sun:     { devEn: "Surya Dev",     devHi: "सूर्य देव",     jaapEn: "Om Hram Hrim Hraum Suryaya Namah (108)", jaapHi: "ॐ ह्रां ह्रीं ह्रौं सूर्याय नमः (108)" },
    Moon:    { devEn: "Chandra Dev",   devHi: "चंद्र देव",     jaapEn: "Om Shram Shrim Shraum Chandramase Namah (108)", jaapHi: "ॐ श्रां श्रीं श्रौं चंद्रमसे नमः (108)" },
    Mars:    { devEn: "Hanuman Ji",    devHi: "हनुमान जी",     jaapEn: "Om Kram Krim Kraum Bhaumaya Namah (108)", jaapHi: "ॐ क्रां क्रीं क्रौं भौमाय नमः (108)" },
    Mercury: { devEn: "Shri Ganesh / Vishnu", devHi: "श्री गणेश / विष्णु", jaapEn: "Om Bram Brim Braum Budhaya Namah (108)", jaapHi: "ॐ ब्रां ब्रीं ब्रौं बुधाय नमः (108)" },
    Jupiter: { devEn: "Guru Brihaspati", devHi: "गुरु बृहस्पति", jaapEn: "Om Gram Grim Graum Gurave Namah (108)", jaapHi: "ॐ ग्रां ग्रीं ग्रौं गुरवे नमः (108)" },
    Venus:   { devEn: "Maa Lakshmi",   devHi: "माँ लक्ष्मी",    jaapEn: "Om Dram Drim Draum Shukraya Namah (108)", jaapHi: "ॐ द्रां द्रीं द्रौं शुक्राय नमः (108)" },
    Saturn:  { devEn: "Shani Dev / Shiva", devHi: "शनि देव / शिव", jaapEn: "Om Pram Prim Praum Shanaishcharaya Namah (108)", jaapHi: "ॐ प्रां प्रीं प्रौं शनैश्चराय नमः (108)" },
    Rahu:    { devEn: "Maa Durga",     devHi: "माँ दुर्गा",     jaapEn: "Om Bhram Bhrim Bhraum Rahave Namah (108)", jaapHi: "ॐ भ्रां भ्रीं भ्रौं राहवे नमः (108)" },
    Ketu:    { devEn: "Lord Ganesha",  devHi: "श्री गणेश",     jaapEn: "Om Sram Srim Sraum Ketave Namah (108)", jaapHi: "ॐ स्रां स्रीं स्रौं केतवे नमः (108)" }
  };

  const VIM_ORDER_9 = [
    ["Ketu",7],["Venus",20],["Sun",6],["Moon",10],["Mars",7],["Rahu",18],["Jupiter",16],["Saturn",19],["Mercury",17]
  ];

  function kpSubLordFor(nakIdx, frac01) {
    const startIdx = nakIdx % 9;
    let rem = Math.max(0, Math.min(0.9999, frac01)) * 120;
    for (let k = 0; k < 9; k++) {
      const [lord, yrs] = VIM_ORDER_9[(startIdx + k) % 9];
      if (rem < yrs) return lord;
      rem -= yrs;
    }
    return VIM_ORDER_9[startIdx][0];
  }

  function renderGocharChartSvg(gocharPlanets, ascSignIdx) {
    const lagna = (Number.isFinite(ascSignIdx) ? ascSignIdx : 0) % 12;
    const shortSign = ["Ar","Ta","Ge","Ca","Le","Vi","Li","Sc","Sg","Cp","Aq","Pi"];
    const pShort = { Sun:"Su", Moon:"Mo", Mars:"Ma", Mercury:"Me", Jupiter:"Ju", Venus:"Ve", Saturn:"Sa", Rahu:"Ra", Ketu:"Ke" };
    const houseBuckets = Array.from({ length: 12 }, () => []);
    (gocharPlanets || []).forEach((p) => {
      const h = ((p.signIdx - lagna + 12) % 12);
      houseBuckets[h].push((pShort[p.planet] || p.planet.slice(0,2)) + (p.retro ? "*" : ""));
    });
    const pts = [
      [150,72],[76,40],[40,86],[76,150],[40,214],[76,260],
      [150,228],[224,260],[260,214],[224,150],[260,86],[224,40]
    ];
    let labels = "";
    for (let h = 0; h < 12; h++) {
      const [x, y] = pts[h];
      const signNum = ((lagna + h) % 12) + 1;
      const plist = houseBuckets[h].join(" ");
      labels += `<text x="${x}" y="${y - 9}" font-size="9" font-weight="800" fill="#8c5a00" text-anchor="middle">${signNum} ${shortSign[(lagna + h) % 12]}</text>`;
      if (plist) {
        labels += `<text x="${x}" y="${y + 7}" font-size="11" font-weight="900" fill="#c62828" text-anchor="middle">${plist}</text>`;
      }
    }
    return `<svg viewBox="0 0 300 300" style="width:100%;max-width:300px;background:#fffaf0;border:2px solid #d97706;border-radius:12px;display:block;margin:0 auto;">
      <rect x="6" y="6" width="288" height="288" fill="#fffdf7" stroke="#5c3522" stroke-width="2.2"/>
      <line x1="6" y1="6" x2="294" y2="294" stroke="#5c3522" stroke-width="1.5"/>
      <line x1="294" y1="6" x2="6" y2="294" stroke="#5c3522" stroke-width="1.5"/>
      <polygon points="150,6 294,150 150,294 6,150" fill="none" stroke="#d97706" stroke-width="2"/>
      ${labels}
    </svg>`;
  }

  function getSuvicharPage(pageOffset, sourceFilter) {
    const src = String(sourceFilter || "All");
    const pool = src === "All" ? DAILY_SUVICHAR : DAILY_SUVICHAR.filter((q) => q.source === src);
    const list = pool.length ? pool : DAILY_SUVICHAR;
    const nowDay = Math.floor(Date.now() / DAY_MS);
    const pageSize = 3;
    const start = ((nowDay * pageSize) + ((Number(pageOffset) || 0) * pageSize)) % list.length;
    const items = [];
    for (let i = 0; i < Math.min(pageSize, list.length); i++) {
      items.push(list[(start + i + list.length) % list.length]);
    }
    return { items, pageOffset: Number(pageOffset) || 0, total: list.length, pageSize };
  }

  function getPanchangFor(cityName, dayOffset) {
    const city = PANCHANG_CITIES.find((c) => c.name === cityName) || PANCHANG_CITIES[0];
    const d = new Date(Date.now() + (Number(dayOffset) || 0) * DAY_MS);
    const dow = d.getDay();
    const dom = d.getDate();
    const mon = d.getMonth();
    const jdDays = (d.getTime() / DAY_MS) + 2440587.5;
    const daysSinceJ2000 = jdDays - 2451545.0;
    const norm360 = (x) => ((x % 360) + 360) % 360;

    // Lahiri ayanamsa approximation (~24.22° in 2026)
    const ayan = 23.85 + (daysSinceJ2000 / 365.25) * 0.01397;
    // Mean sidereal planetary longitudes (astronomically anchored to J2000!)
    const sunTrop = norm360(280.460 + 0.9856474 * daysSinceJ2000 + 1.915 * Math.sin(norm360(357.528 + 0.9856003 * daysSinceJ2000) * Math.PI / 180));
    const moonTrop = norm360(218.316 + 13.176396 * daysSinceJ2000 + 6.289 * Math.sin(norm360(134.963 + 13.064993 * daysSinceJ2000) * Math.PI / 180));
    const sunLon = norm360(sunTrop - ayan);
    const moonLon = norm360(moonTrop - ayan);
    const marsLon = norm360(355.43 + 0.524033 * daysSinceJ2000 - ayan);
    const mercLon = norm360(sunLon + 18 * Math.sin(daysSinceJ2000 * 0.0542));
    const jupLon = norm360(34.35 + 0.083091 * daysSinceJ2000 - ayan);
    const venLon = norm360(sunLon + 32 * Math.sin(daysSinceJ2000 * 0.01076));
    const satLon = norm360(50.08 + 0.033459 * daysSinceJ2000 - ayan);
    const rahuLon = norm360(125.04 - 0.0529538 * daysSinceJ2000 - ayan);
    const ketuLon = norm360(rahuLon + 180);

    const tithis = [
      "Pratipada","Dwitiya","Tritiya","Chaturthi","Panchami","Shashthi","Saptami","Ashtami",
      "Navami","Dashami","Ekadashi","Dwadashi","Trayodashi","Chaturdashi","Purnima"
    ];
    const tithisHi = [
      "प्रतिपदा","द्वितीया","तृतीया","चतुर्थी","पंचमी","षष्ठी","सप्तमी","अष्टमी",
      "नवमी","दशमी","एकादशी","द्वादशी","त्रयोदशी","चतुर्दशी","पूर्णिमा"
    ];
    const elong = norm360(moonLon - sunLon);
    const tithiIdx30 = Math.floor(elong / 12); // 0..29
    const isShukla = tithiIdx30 < 15;
    const paksha = isShukla ? "Shukla Paksha" : "Krishna Paksha";
    const pakshaHi = isShukla ? "शुक्ल पक्ष" : "कृष्ण पक्ष";
    const tithiInPaksha = tithiIdx30 % 15;
    const tithiNameEn = tithiIdx30 === 14 ? "Purnima (Pooranmashi)" : tithiIdx30 === 29 ? "Amavasya" : tithis[tithiInPaksha];
    const tithiNameHi = tithiIdx30 === 14 ? "पूर्णिमा (पूरणमासी)" : tithiIdx30 === 29 ? "अमावस्या" : tithisHi[tithiInPaksha];
    const specialDays = [];
    if (tithiIdx30 === 14) specialDays.push("🌕 Pooranmashi / Purnima");
    if (tithiIdx30 === 29) specialDays.push("🌑 Amavasya");
    if (tithiInPaksha === 10) specialDays.push("🪔 Ekadashi Vrat");
    if (tithiInPaksha === 12) specialDays.push("🔱 Pradosh Vrat");
    if (tithiInPaksha === 3) specialDays.push("🐘 Chaturthi (Ganesh)");
    if (tithiInPaksha === 7) specialDays.push("⚔ Ashtami");

    const naks = [
      "Ashwini","Bharani","Krittika","Rohini","Mrigashira","Ardra","Punarvasu","Pushya","Ashlesha",
      "Magha","Purva Phalguni","Uttara Phalguni","Hasta","Chitra","Swati","Vishakha","Anuradha","Jyeshtha",
      "Mula","Purva Ashadha","Uttara Ashadha","Shravana","Dhanishta","Shatabhisha","Purva Bhadrapada","Uttara Bhadrapada","Revati"
    ];
    const yogas = ["Vishkambha","Priti","Ayushman","Saubhagya","Shobhana","Atiganda","Sukarma","Dhriti","Shula","Ganda","Vriddhi","Dhruva","Vyaghata","Harshana","Vajra","Siddhi","Vyatipata","Variyana","Parigha","Shiva","Siddha","Sadhya","Shubha","Shukla","Brahma","Indra","Vaidhriti"];
    const karanas = ["Bava","Balava","Kaulava","Taitila","Gara","Vanija","Vishti (Bhadra)"];
    const varas = ["Ravivar (Sun)","Somvar (Moon)","Mangalvar (Mars)","Budhvar (Mercury)","Guruvar (Jupiter)","Shukravar (Venus)","Shanivar (Saturn)"];
    const varaRemedies = [
      ["Offer water to Surya at sunrise & speak respectfully to father.", "प्रातः सूर्य को अर्घ्य दें और पिता/बड़ों का सम्मान करें।"],
      ["Offer milk/water to Shivling & keep silver near you.", "शिवलिंग पर जल/दूध चढ़ाएँ और मन को शांत रखें।"],
      ["Recite Hanuman Chalisa & donate red/orange lentils or jaggery.", "हनुमान चालीसा का पाठ करें व गुड़ या मसूर दान करें।"],
      ["Feed green fodder to cows & keep speech sweet and honest.", "गाय को हरा चारा खिलाएँ और वाणी मधुर रखें।"],
      ["Apply saffron/turmeric tilak & honor your guru/elders.", "हल्दी/केसर तिलक लगाएँ और गुरु/बड़ों का आशीर्वाद लें।"],
      ["Light a ghee diya & gift white sweets or perfume with gratitude.", "घी का दीपक जलाएँ और साफ़-सुथरे वस्त्र धारण करें।"],
      ["Light mustard-oil lamp under Peepal & help needy workers.", "पीपल के पास सरसों तेल का दीपक जलाएँ और ज़रूरतमंद की मदद करें।"]
    ];
    const signs = ["Mesha (Aries)","Vrishabha (Taurus)","Mithuna (Gemini)","Karka (Cancer)","Simha (Leo)","Kanya (Virgo)","Tula (Libra)","Vrishchika (Scorpio)","Dhanu (Sagittarius)","Makara (Capricorn)","Kumbha (Aquarius)","Meena (Pisces)"];

    const nakSpan = 360 / 27;
    const nakIdx = Math.floor(moonLon / nakSpan) % 27;
    const nakFrac = (moonLon % nakSpan) / nakSpan;
    const pada = Math.floor(nakFrac * 4) + 1;
    const nakDevtaInfo = NAKSHATRA_DEVTA_LIST[nakIdx];
    const nakLord = nakDevtaInfo[2];
    const subLord = kpSubLordFor(nakIdx, nakFrac);
    const subInfo = SUBLORD_DEVTA_MAP[subLord] || SUBLORD_DEVTA_MAP.Moon;
    const tithiDevta = TITHI_DEVTA_LIST[tithiIdx30 === 29 ? 15 : tithiInPaksha];
    const moonSignIdx = Math.floor(moonLon / 30) % 12;

    const yogaIdx = Math.floor(norm360(sunLon + moonLon) / nakSpan) % 27;
    const karanaIdx = Math.floor(elong / 6) % 7;

    // Gochar (9 planets relative to today's Moon Rashi)
    const rawPlanets = [
      ["Sun", sunLon, false], ["Moon", moonLon, false], ["Mars", marsLon, false],
      ["Mercury", mercLon, Math.cos(daysSinceJ2000 * 0.0542) < -0.25],
      ["Jupiter", jupLon, Math.cos(daysSinceJ2000 * 0.009) < -0.5],
      ["Venus", venLon, Math.cos(daysSinceJ2000 * 0.01076) < -0.6],
      ["Saturn", satLon, Math.cos(daysSinceJ2000 * 0.004) < -0.45],
      ["Rahu", rahuLon, true], ["Ketu", ketuLon, true]
    ];
    const gochar = rawPlanets.map(([planet, lon, retro]) => {
      const sIdx = Math.floor(lon / 30) % 12;
      const deg = (lon % 30).toFixed(1);
      const nIdx = Math.floor(lon / nakSpan) % 27;
      const houseFromMoon = ((sIdx - moonSignIdx + 12) % 12) + 1;
      const eff = [1,2,3,5,6,7,9,10,11].includes(houseFromMoon) ? "Supportive · शुभ" : "Caution · सावधानी";
      return { planet, signIdx: sIdx, sign: signs[sIdx], degree: deg, nakshatra: naks[nIdx], houseFromMoon, retro, effect: eff };
    });

    const seasonShift = Math.round(Math.cos(((mon - 5) / 12) * Math.PI * 2) * 52);
    const srMin = 6 * 60 + 18 - seasonShift + city.srOffsetMin;
    const ssMin = 18 * 60 + 22 + seasonShift + city.ssOffsetMin;
    const daySpan = ssMin - srMin;
    const oct = daySpan / 8;
    const rahuOct = [7, 1, 6, 4, 5, 3, 2][dow];
    const yamaOct = [4, 3, 2, 1, 0, 6, 5][dow];
    const gulikaOct = [6, 5, 4, 3, 2, 1, 0][dow];
    const midday = (srMin + ssMin) / 2;

    const threeDevtas = [
      { role: "Tithi Devta · तिथि देवता", nameEn: tithiDevta.nameEn, nameHi: tithiDevta.nameHi, jaapEn: tithiDevta.jaapEn, jaapHi: tithiDevta.jaapHi, faithKey: tithiDevta.faithKey || "HINDU" },
      { role: "Nakshatra Devta · नक्षत्र देवता", nameEn: nakDevtaInfo[0], nameHi: nakDevtaInfo[1], jaapEn: `Om ${nakLord}aya Namah · ${naks[nakIdx]} Devta (108)`, jaapHi: `ॐ ${nakDevtaInfo[1]} नमो नमः (108)`, faithKey: "HINDU" },
      { role: `Sub Lord Devta (${subLord}) · उप-स्वामी`, nameEn: subInfo.devEn, nameHi: subInfo.devHi, jaapEn: subInfo.jaapEn, jaapHi: subInfo.jaapHi, faithKey: "HINDU" }
    ];

    const todayRemedyEn = `${varaRemedies[dow][0]} Honor ${tithiDevta.nameEn} with 108 calm Naam Jaap (${tithiDevta.jaapEn}).`;
    const todayRemedyHi = `${varaRemedies[dow][1]} आज ${tithiDevta.nameHi} का ध्यान कर 108 बार जप करें (${tithiDevta.jaapHi})।`;

    return {
      cityName: city.name,
      cityState: city.state,
      dateStr: d.toLocaleDateString("en-IN", { weekday: "long", day: "numeric", month: "long", year: "numeric" }),
      vara: varas[dow],
      paksha, pakshaHi,
      tithiNumber: tithiIdx30 + 1,
      tithi: `${paksha.split(" ")[0]} ${tithiNameEn}`,
      tithiHi: `${pakshaHi} ${tithiNameHi}`,
      specialDays,
      isPurnima: tithiIdx30 === 14,
      isAmavasya: tithiIdx30 === 29,
      isEkadashi: tithiInPaksha === 10,
      nakshatra: naks[nakIdx],
      nakshatraLord: nakLord,
      pada,
      subLord,
      yoga: yogas[yogaIdx],
      karana: karanas[karanaIdx],
      moonSign: signs[moonSignIdx],
      moonSignIdx,
      sunSign: signs[Math.floor(sunLon / 30) % 12],
      gochar,
      tithiDevta,
      threeDevtas,
      todayRemedyEn,
      todayRemedyHi,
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
  // ================= ANDROID-PARITY RESEARCHED NUMEROLOGY ENGINE (EXACT NumerologyEngine.kt RULES) =================
  // Researched Planetary Mapping: 4 = Mars/Mangal (NOT Rahu!), 5 = Venus/Shukra (NOT Mercury!), 6 = Mercury/Budh (NOT Venus!), 9 = Rahu (NOT Mars!)
  const CHALDEAN_MAP = {
    A:1,I:1,J:1,Q:1,Y:1, B:2,K:2,R:2, C:3,G:3,L:3,S:3, D:4,M:4,T:4,
    E:5,H:5,N:5,X:5, U:6,V:6,W:6, O:7,Z:7, F:8,P:8
  };
  const PYTHAGOREAN_MAP = {
    A:1,J:1,S:1, B:2,K:2,T:2, C:3,L:3,U:3, D:4,M:4,V:4, E:5,N:5,W:5,
    F:6,O:6,X:6, G:7,P:7,Y:7, H:8,Q:8,Z:8, I:9,R:9
  };
  const BUSINESS_FOCUS_OPTIONS = [
    { id: "GENERAL", labelEn: "General / Trade", labelHi: "व्यापार / सामान्य", preferredTargets: [6, 5, 1, 3] },
    { id: "TECHNOLOGY", labelEn: "Tech / Digital / Global", labelHi: "टेक / डिजिटल / वैश्विक", preferredTargets: [9, 6, 1, 5] },
    { id: "PROPERTY", labelEn: "Real Estate / Infra / Land", labelHi: "प्रॉपर्टी / निर्माण", preferredTargets: [4, 8, 1, 3] },
    { id: "LUXURY_ARTS", labelEn: "Luxury / Fashion / Beauty", labelHi: "लग्जरी / कला / सौंदर्य", preferredTargets: [5, 3, 6, 1] },
    { id: "WELLNESS_EDU", labelEn: "Education / Healing / Advice", labelHi: "शिक्षा / स्वास्थ्य / परामर्श", preferredTargets: [3, 7, 2, 1] },
    { id: "FINANCE", labelEn: "Finance / Accounts / Law", labelHi: "वित्त / अकाउंट्स / कानून", preferredTargets: [6, 8, 3, 1] }
  ];
  const NUM_PROFILES = {
    1: {
      number: 1, planetEn: "Sun (Surya)", planetHi: "सूर्य (Sun)",
      titleEn: "Number 1 · Leadership & Authority", titleHi: "अंक 1 · नेतृत्व और तेज",
      archetypeEn: "Solar Vitality · Sovereign Drive", archetypeHi: "सूर्य ऊर्जा · आत्मविश्वास और नेतृत्व",
      luckyColor: "Gold / Saffron Orange", colorHex: "#F5A623",
      luckyDayEn: "Sunday", luckyDayHi: "रविवार", directionEn: "East (पूर्व)", elementEn: "Solar Fire",
      friendly: [1,2,3,4,6,9], neutral: [5,7], caution: [8],
      traitsEn: "Natural command, pioneering vision, strong willpower, self-respect, and ability to lift an entire family or enterprise.",
      traitsHi: "स्वाभाविक नेतृत्व, दूरदृष्टि, मजबूत इच्छाशक्ति और परिवार या संस्था को आगे बढ़ाने की क्षमता।",
      guidanceEn: "Build visible authority early. Keep commitments transparent, respect elders and mentors, and channel pride into generous leadership.",
      guidanceHi: "पारदर्शी कार्यशैली रखें, वरिष्ठों का सम्मान करें और अपने आत्मविश्वास को रचनात्मक नेतृत्व में बदलें।",
      missingRemedyEn: "Offer morning water in a copper vessel facing East (Sun Arghya), keep a warm golden accent in the East zone, and wear sunrise orange or copper. Donate wheat/jaggery on Sunday.",
      missingRemedyHi: "प्रातः पूर्व दिशा की ओर तांबे के लोटे से सूर्य को जल अर्पित करें, पूर्व दिशा में सुनहरा प्रकाश/रंग रखें और रविवार को गेहूँ या गुड़ दान करें।",
      repeatRemedyEn: "Practice humility before major decisions, pause 24 hours before reacting to criticism, and donate wheat or jaggery on Sunday.",
      repeatRemedyHi: "बड़े निर्णयों से पहले विनम्रता रखें, अहंकार से बचें और रविवार को गेहूँ या गुड़ का दान करें।",
      lalKitabRemedyEn: "Lal Kitab Upay: Drink water after eating a pinch of jaggery before important work; respect father/elders; offer Arghya in copper lota facing East.",
      lalKitabRemedyHi: "लाल किताब उपाय: महत्वपूर्ण कार्य से पहले थोड़ा गुड़ खाकर पानी पिएँ; पिता/बुजुर्गों का सम्मान करें और तांबे के लोटे से सूर्य को जल दें।",
      bestCareersEn: "Executive leadership, Government, Entrepreneurship, Medicine, Public Advisory",
      crystalMetalEn: "Gold / Copper / Ruby tone",
      monthPredEn: "Fresh starts, leadership recognition, promotions & authority decisions gain momentum.",
      monthPredHi: "नई शुरुआत, नेतृत्व में मान-सम्मान, पदोन्नति और महत्वपूर्ण निर्णयों के लिए उत्तम माह।"
    },
    2: {
      number: 2, planetEn: "Moon (Chandra)", planetHi: "चंद्र (Moon)",
      titleEn: "Number 2 · Intuition & Harmony", titleHi: "अंक 2 · अंतर्ज्ञान और सौहार्द",
      archetypeEn: "Lunar Flow · Emotional Intelligence", archetypeHi: "चंद्र ऊर्जा · संवेदनशीलता और संतुलन",
      luckyColor: "Pearl White / Soft Silver", colorHex: "#64B5F6",
      luckyDayEn: "Monday", luckyDayHi: "सोमवार", directionEn: "North-West (उत्तर-पश्चिम)", elementEn: "Pure Water",
      friendly: [1,2,3,5,6], neutral: [4,7], caution: [8,9],
      traitsEn: "Deep empathy, diplomatic grace, creative imagination, partnership magnetism, and acute reading of people.",
      traitsHi: "गहरी संवेदनशीलता, कूटनीतिक सूझबूझ, रचनात्मक कल्पना और लोगों के मन को समझने की शक्ति।",
      guidanceEn: "Pair intuition with written timelines so emotions never sway business deals. Stay hydrated and protect quiet evening rest.",
      guidanceHi: "अंतर्ज्ञान के साथ लिखित योजना रखें ताकि भावनाएँ वित्तीय निर्णयों को प्रभावित न करें।",
      missingRemedyEn: "Drink water from a silver glass or keep a solid square silver coin in your wallet, honor your mother/elders, and place a clean water bowl in the North-West.",
      missingRemedyHi: "चाँदी के गिलास में जल पिएँ, पर्स में चौकोर चाँदी रखें, माता/बुजुर्गों का आशीर्वाद लें और उत्तर-पश्चिम में स्वच्छ जल रखें।",
      repeatRemedyEn: "Avoid overthinking late at night, practice 10 minutes of rhythmic breathwork daily, and donate white rice or milk on Monday.",
      repeatRemedyHi: "रात्रि में अधिक चिंतन से बचें, प्राणायाम करें और सोमवार को सफेद चावल या दूध का दान करें।",
      lalKitabRemedyEn: "Lal Kitab Upay: Touch feet of mother daily; keep pure silver piece in wallet/North-West; donate milk or white rice at a shrine on Monday.",
      lalKitabRemedyHi: "लाल किताब उपाय: प्रतिदिन माता का आशीर्वाद लें; पर्स में चौकोर चाँदी रखें और सोमवार को दूध या सफेद चावल दान करें।",
      bestCareersEn: "Counselling, Hospitality, Healthcare, Design, HR, Water/Liquid Trade",
      crystalMetalEn: "Silver / Pearl / Moonstone tone",
      monthPredEn: "Partnerships, family bonding, diplomacy, and intuition peak. Avoid emotional financial commitments.",
      monthPredHi: "साझेदारी, पारिवारिक सौहार्द और अंतर्ज्ञान मजबूत रहेगा; भावनात्मक होकर बड़े वित्तीय फैसले न लें।"
    },
    3: {
      number: 3, planetEn: "Jupiter (Guru)", planetHi: "गुरु (Jupiter)",
      titleEn: "Number 3 · Wisdom & Expansion", titleHi: "अंक 3 · ज्ञान और विस्तार",
      archetypeEn: "Guru Wisdom · Dharma & Prosperity", archetypeHi: "गुरु ऊर्जा · विवेक, शिक्षा और उन्नति",
      luckyColor: "Saffron Yellow / Turmeric Gold", colorHex: "#FFC107",
      luckyDayEn: "Thursday", luckyDayHi: "गुरुवार", directionEn: "North-East (उत्तर-पूर्व)", elementEn: "Sacred Wood",
      friendly: [1,2,3,4,7,9], neutral: [5,6], caution: [8],
      traitsEn: "Expansive wisdom, ethical judgment, mentoring charisma, optimism, financial foresight, and respect across communities.",
      traitsHi: "व्यापक ज्ञान, नैतिक विवेक, मार्गदर्शन क्षमता, आशावाद और दीर्घकालिक समृद्धि।",
      guidanceEn: "Invest steadily in learning, certification, and ethical partnerships. Teaching others multiplies your own prosperity rapidly.",
      guidanceHi: "शिक्षा, नैतिक साझेदारी और दूसरों के मार्गदर्शन से आपका भाग्य तेजी से बढ़ता है।",
      missingRemedyEn: "Apply a subtle saffron/turmeric tilak on Thursdays, keep a yellow crystal/sacred text in the North-East, and study wisdom daily.",
      missingRemedyHi: "गुरुवार को केसर/हल्दी का तिलक लगाएँ, उत्तर-पूर्व दिशा में पीला रंग या पावन पुस्तक रखें और नियमित स्वाध्याय करें।",
      repeatRemedyEn: "Stay grounded on promises without over-committing; donate chana dal or yellow sweets on Thursday and honor teachers.",
      repeatRemedyHi: "अधिक वादों से बचें, गुरुजनों का सम्मान करें और गुरुवार को चना दाल या पीली मिठाई दान करें।",
      lalKitabRemedyEn: "Lal Kitab Upay: Saffron (kesar) tilak on forehead/navel/tongue; donate chana dal & turmeric on Thursday; water a Peepal tree.",
      lalKitabRemedyHi: "लाल किताब उपाय: गुरुवार को केसर का तिलक लगाएँ, चना दाल व हल्दी का दान करें और बड़ों/गुरुओं का सम्मान करें।",
      bestCareersEn: "Teaching, Consulting, Finance Advisory, Law, Spiritual Leadership, Publishing",
      crystalMetalEn: "Yellow Gold / Citrine / Yellow Sapphire tone",
      monthPredEn: "Growth, education, advisory income, good news in family & expansion opportunities shine.",
      monthPredHi: "ज्ञान, शिक्षा, परामर्श आय, परिवार में शुभ समाचार और व्यापार विस्तार के अच्छे योग।"
    },
    4: {
      number: 4, planetEn: "Mars (Mangal)", planetHi: "मंगल (Mars)",
      titleEn: "Number 4 · Mangal — Action, Drive & Courage", titleHi: "अंक 4 · मंगल — साहस, कर्म, भूमि और ऊर्जा",
      archetypeEn: "Mangal Active Fire · Strength & Precision", archetypeHi: "मंगल सक्रिय अग्नि ऊर्जा · दृढ़ता, भूमि और तकनीकी शक्ति",
      luckyColor: "Coral Red / Terracotta", colorHex: "#E55353",
      luckyDayEn: "Tuesday / Early Morning Power Window", luckyDayHi: "मंगलवार / प्रातः सक्रिय ऊर्जा समय", directionEn: "South (दक्षिण)", elementEn: "Active Fire",
      friendly: [1,2,3,6,7], neutral: [4,5], caution: [8,9],
      traitsEn: "Fearless execution, razor focus under pressure, natural command over physical assets, property, engineering, and crisis turnaround.",
      traitsHi: "निडर कार्यक्षमता, संकट में धैर्य, भूमि/प्रॉपर्टी एवं तकनीकी क्षेत्रों में दक्षता और तीव्र निर्णय शक्ति।",
      guidanceEn: "Direct strong Mangal energy into structured fitness, timely milestones, and courageous problem-solving. Calm speech multiplies your wins.",
      guidanceHi: "अपनी प्रबल मंगल ऊर्जा को नियमित व्यायाम, समयबद्ध लक्ष्य और शांत वाणी के साथ दिशा दें।",
      missingRemedyEn: "Keep a warm terracotta/copper decor piece in the South zone, wear a touch of coral or deep red in the morning, and do brisk sunrise walks. Offer sweet roti/masoor dal on Tuesday.",
      missingRemedyHi: "दक्षिण दिशा में तांबे या टेराकोटा की वस्तु रखें, प्रातः लाल/कोरल रंग व नियमित व्यायाम का प्रयोग करें और मंगलवार को मसूर दाल/मीठी रोटी दान करें।",
      repeatRemedyEn: "Cool excess impatience with 5 minutes of slow exhale breathing, avoid impulsive arguments, and donate red lentils (masoor dal) on Tuesday.",
      repeatRemedyHi: "जल्दबाजी व क्रोध पर नियंत्रण रखें, शांत श्वास अभ्यास करें और मंगलवार को मसूर दाल का दान करें।",
      lalKitabRemedyEn: "Lal Kitab Upay (Mangal): Distribute sweet tandoori roti/gur on Tuesday; carry a clean red handkerchief; respect brothers & avoid harsh speech.",
      lalKitabRemedyHi: "लाल किताब उपाय (मंगल): मंगलवार को मीठी रोटी/गुड़ बाँटें, लाल रूमाल साथ रखें, भाइयों का सम्मान करें और क्रोध से बचें।",
      bestCareersEn: "Real Estate, Engineering, Defense, Surgery, Manufacturing, Sports, Logistics",
      crystalMetalEn: "Copper / Terracotta / Red Coral tone",
      monthPredEn: "High Mangal action energy! Great for land/property deals, execution, sports & overcoming obstacles; avoid angry conflicts.",
      monthPredHi: "मंगल की सक्रिय ऊर्जा! प्रॉपर्टी/भूमि, तकनीकी कार्य व लक्ष्य पूर्ति के लिए शुभ; क्रोध और विवाद से बचें।"
    },
    5: {
      number: 5, planetEn: "Venus (Shukra)", planetHi: "शुक्र (Venus)",
      titleEn: "Number 5 · Shukra — Harmony, Luxury & Grace", titleHi: "अंक 5 · शुक्र — सौंदर्य, संतुलन और सुख-समृद्धि",
      archetypeEn: "Shukra Aesthetics · Heart & Comfort", archetypeHi: "शुक्र ऊर्जा · सौंदर्य, कला, आकर्षण और सुख-सुविधा",
      luckyColor: "Lotus Pink / Pure White", colorHex: "#EC407A",
      luckyDayEn: "Friday / Evening Harmony Window", luckyDayHi: "शुक्रवार / सांय सौहार्द एवं कला समय", directionEn: "South-East (दक्षिण-पूर्व)", elementEn: "Radiant Silk",
      friendly: [1,2,6,8,9], neutral: [3,4,5], caution: [7],
      traitsEn: "Magnetic charm, elevated taste, artistic fluency, relationship grace, hospitality talent, and natural pull toward comfort and fine quality.",
      traitsHi: "आकर्षक व्यक्तित्व, उच्च रुचि, कलात्मक समझ, मधुर संबंध और सुख-समृद्धि को आकर्षित करने की क्षमता।",
      guidanceEn: "Keep living and working spaces spotless, fragrant, and well-lit. Balance indulgence with disciplined long-term asset building.",
      guidanceHi: "घर और कार्यस्थल को स्वच्छ, सुगंधित और सुव्यवस्थित रखें; विलासिता के साथ बचत भी संतुलित रखें।",
      missingRemedyEn: "Place fresh white flowers or rose quartz in the South-East, use gentle natural fragrance (ittar), wear clean white/pink on Friday, and serve white sweets/curd.",
      missingRemedyHi: "दक्षिण-पूर्व में ताजे सफेद फूल या रोज क्वार्ट्ज रखें, सौम्य सुगंध (इत्र) लगाएँ और शुक्रवार को स्वच्छ सफेद/गुलाबी वस्त्र व दही/सफेद मिठाई दान करें।",
      repeatRemedyEn: "Avoid impulse luxury spending, maintain clear emotional boundaries, and donate white sweets or curd to needy families on Friday.",
      repeatRemedyHi: "अनावश्यक खर्च पर संयम रखें और शुक्रवार को सफेद मिठाई या दही का दान करें।",
      lalKitabRemedyEn: "Lal Kitab Upay (Shukra): Serve green fodder/chapati to cow on Friday; keep clean fragrant home & honor spouse/women; donate curd or kheer.",
      lalKitabRemedyHi: "लाल किताब उपाय (शुक्र): शुक्रवार को गाय की सेवा करें, घर स्वच्छ व सुगंधित रखें, जीवनसाथी का सम्मान करें और दही/खीर दान करें।",
      bestCareersEn: "Fashion, Luxury Retail, Interiors, Media, Hospitality, Automobiles, Beauty & Events",
      crystalMetalEn: "Silver / Rose Quartz / White Opal tone",
      monthPredEn: "Shukra brings comfort, love, artistic wins, vehicle/luxury upgrades & relationship harmony; control overspending.",
      monthPredHi: "शुक्र से सुख-सुविधा, प्रेम, सौंदर्य, वाहन/घर सजावट व संबंधों में मधुरता; अनावश्यक खर्च पर संयम रखें।"
    },
    6: {
      number: 6, planetEn: "Mercury (Budh)", planetHi: "बुध (Mercury)",
      titleEn: "Number 6 · Budh — Intellect, Trade & Speech", titleHi: "अंक 6 · बुध — बुद्धि, व्यापार और संवाद",
      archetypeEn: "Budh Analytical Clarity · Commerce & Wit", archetypeHi: "बुध ऊर्जा · तीव्र बुद्धि, संवाद कौशल, गणना और व्यापारिक समझ",
      luckyColor: "Emerald Green / Fresh Mint", colorHex: "#26A69A",
      luckyDayEn: "Wednesday / Mid-Day Clarity Window", luckyDayHi: "बुधवार / दोपहर निर्णय एवं व्यापार समय", directionEn: "North (उत्तर)", elementEn: "Living Breeze",
      friendly: [1,2,4,5,6,8,9], neutral: [3,7], caution: [],
      traitsEn: "Sharp calculation, persuasive communication, multi-tasking agility, commercial instinct, writing fluency, and fast negotiation skill.",
      traitsHi: "तेज गणना, प्रभावी संवाद, व्यापारिक सूझबूझ, लेखन क्षमता और त्वरित निर्णय कौशल।",
      guidanceEn: "Document every agreement cleanly, keep accounts reconciled weekly, and leverage writing, digital marketing, or advisory skills.",
      guidanceHi: "सभी अनुबंध लिखित रखें, सप्ताह में एक बार हिसाब जाँचें और संवाद/लेखन कौशल का लाभ उठाएँ।",
      missingRemedyEn: "Keep healthy green indoor plants in the North zone, write daily priorities in green ink, wear emerald green on Wednesday, and feed green moong/fodder.",
      missingRemedyHi: "उत्तर दिशा में हरे पौधे रखें, बुधवार को हरा रंग धारण करें, लक्ष्य लिखकर तय करें और हरी मूंग या गाय को हरा चारा दें।",
      repeatRemedyEn: "Pause mental chatter with journaling, finish one priority before opening three new ones, and donate green moong on Wednesday.",
      repeatRemedyHi: "एक समय में एक मुख्य कार्य पूरा करें और बुधवार को हरी मूंग या गाय को हरा चारा दें।",
      lalKitabRemedyEn: "Lal Kitab Upay (Budh): Feed soaked whole green moong to birds/cows on Wednesday; respect sister/daughter/aunt; keep North clean & green.",
      lalKitabRemedyHi: "लाल किताब उपाय (बुध): बुधवार को भिगोई साबुत हरी मूंग पक्षियों/गाय को दें; बहन-बेटी-बुआ का सम्मान करें और उत्तर दिशा हरी-भरी रखें।",
      bestCareersEn: "Business & Trading, Accounting, Software, Marketing, Journalism, Brokerage, Law",
      crystalMetalEn: "Green Aventurine / Emerald tone / Brass pen",
      monthPredEn: "Budh activates trade profits, smart contracts, travel, marketing & fast networking — ZERO caution conflicts!",
      monthPredHi: "बुध से व्यापारिक लाभ, नई डील, संवाद, मार्केटिंग और गणना में तेज उन्नति — कोई विरोधी अंक नहीं!"
    },
    7: {
      number: 7, planetEn: "Ketu", planetHi: "केतु (Ketu)",
      titleEn: "Number 7 · Research & Spiritual Insight", titleHi: "अंक 7 · शोध और आध्यात्मिक अंतर्दृष्टि",
      archetypeEn: "Ketu Depth · Intuition & Truth", archetypeHi: "केतु ऊर्जा · गूढ़ ज्ञान, ध्यान और अनुसंधान",
      luckyColor: "Smoky Grey / Mystic Violet", colorHex: "#7E57C2",
      luckyDayEn: "Thursday / Sunday", luckyDayHi: "गुरुवार / रविवार", directionEn: "NE / South-West", elementEn: "Ether Mist",
      friendly: [1,3,4,6,7], neutral: [2,8,9], caution: [5],
      traitsEn: "Deep investigative mind, quiet spiritual sensitivity, pattern recognition, loyalty to truth, and mastery in niche expertise.",
      traitsHi: "गहन शोध क्षमता, आध्यात्मिक संवेदनशीलता, सत्य के प्रति निष्ठा और विशेषज्ञता की शक्ति।",
      guidanceEn: "Trust verified data and inner stillness equally. Protect alone-time for deep work without completely isolating from family.",
      guidanceHi: "तथ्यों और अंतर्ज्ञान दोनों का संतुलन रखें और परिवार से जुड़े रहते हुए एकांत में गहरा अध्ययन करें।",
      missingRemedyEn: "Spend 10 minutes in silent morning meditation, hang a subtle metal wind chime near a window, and feed stray dogs with kindness weekly.",
      missingRemedyHi: "प्रातः 10 मिनट मौन ध्यान करें और सप्ताह में एक बार श्वान (कुत्ते) को भोजन दें।",
      repeatRemedyEn: "Guard against cynicism or over-withdrawal; ground yourself in physical routine, sunlight, and community service.",
      repeatRemedyHi: "अत्यधिक एकांत या संदेह से बचें और नियमित धूप, व्यायाम व सेवा कार्य अपनाएँ।",
      lalKitabRemedyEn: "Lal Kitab Upay (Ketu): Feed bread/biscuit to black-white street dogs; wear a clean gold/saffron ear or tilak cue; do silent 108 Naam Jaap.",
      lalKitabRemedyHi: "लाल किताब उपाय (केतु): काले-सफेद कुत्ते को रोटी खिलाएँ, नियमित 108 मौन नाम जाप करें और संदेह से बचें।",
      bestCareersEn: "Research, Analytics, Astrology/Vastu, Coding, Healing, Philosophy, Audit",
      crystalMetalEn: "Cat's Eye vibe / Amethyst / Silver",
      monthPredEn: "Research breakthroughs, astrology/spiritual insight, quiet review & healing. Avoid rushing risky speculative deals.",
      monthPredHi: "शोध, आध्यात्मिक अंतर्दृष्टि, अध्ययन और आत्म-समीक्षा का समय; जल्दबाजी में सट्टेबाजी से बचें।"
    },
    8: {
      number: 8, planetEn: "Saturn (Shani)", planetHi: "शनि (Saturn)",
      titleEn: "Number 8 · Karma, Discipline & Scale", titleHi: "अंक 8 · कर्म, अनुशासन और स्थायित्व",
      archetypeEn: "Shani Justice · Endurance & Empire", archetypeHi: "शनि ऊर्जा · न्याय, धैर्य और दीर्घकालिक सफलता",
      luckyColor: "Royal Navy / Midnight Indigo", colorHex: "#3949AB",
      luckyDayEn: "Saturday", luckyDayHi: "शनिवार", directionEn: "West (पश्चिम)", elementEn: "Deep Earth",
      friendly: [5,6,8,9], neutral: [7], caution: [1,2,3,4],
      traitsEn: "Unbreakable grit, fairness, organizational mastery, compounding wealth through patience, and capacity to govern huge responsibilities.",
      traitsHi: "अटूट धैर्य, न्यायप्रियता, प्रबंधन कौशल और समय के साथ स्थायी साम्राज्य बनाने की शक्ति।",
      guidanceEn: "Play the long game with spotless ethics. Never cut corners on taxes, staff wages, or promises—patience yields compounding rewards.",
      guidanceHi: "ईमानदारी, समयपालन और कर्मचारियों के सम्मान से दीर्घकालिक सफलता सुनिश्चित होती है।",
      missingRemedyEn: "Organize the West zone cleanly with zero clutter, follow a fixed wake-up schedule, and light a mustard oil diya facing West on Saturday evening.",
      missingRemedyHi: "पश्चिम दिशा को साफ-सुथरा रखें, नियमित दिनचर्या अपनाएँ और शनिवार शाम पश्चिम मुख सरसों तेल का दीपक जलाएँ।",
      repeatRemedyEn: "Soften perfectionism with warmth toward loved ones; serve underprivileged workers and donate black sesame or oil on Saturday.",
      repeatRemedyHi: "अत्यधिक कठोरता से बचें और शनिवार को जरूरतमंदों की सेवा या काले तिल/तेल का दान करें।",
      lalKitabRemedyEn: "Lal Kitab Upay (Shani): Light mustard oil diya Saturday evening; pay workers fairly & donate black til/urad; avoid alcohol & late-night anger.",
      lalKitabRemedyHi: "लाल किताब उपाय (शनि): शनिवार शाम सरसों तेल का दीपक जलाएँ, कर्मचारियों का सम्मान करें और काले तिल/उड़द दान करें।",
      bestCareersEn: "Corporate Governance, Law, Banking, Industry, Mining, Supply Chain, Infrastructure",
      crystalMetalEn: "Iron / Steel / Blue Sapphire tone",
      monthPredEn: "Shani rewards hard work, legal clarity, long-term assets & patience. Delays teach precision — stay ethical & steady.",
      monthPredHi: "शनि परिश्रम, न्याय, अनुशासन और स्थायी संपत्ति का फल देता है; देरी होने पर धैर्य व ईमानदारी रखें।"
    },
    9: {
      number: 9, planetEn: "Rahu", planetHi: "राहु (Rahu)",
      titleEn: "Number 9 · Rahu — Breakthrough & Global Scale", titleHi: "अंक 9 · राहु — नवाचार, विस्तार और प्रभाव",
      archetypeEn: "Rahu Magnetic Strategy · Bold Transformation", archetypeHi: "राहु ऊर्जा · तीव्र महत्वाकांक्षा, वैश्विक सोच और असाधारण परिवर्तन शक्ति",
      luckyColor: "Electric Indigo / Deep Cyan", colorHex: "#00ACC1",
      luckyDayEn: "Saturday / Twilight Focus Window", luckyDayHi: "संध्या ध्यान एवं योजना समय", directionEn: "South-West / North", elementEn: "Electric Sky",
      friendly: [1,3,5,6,8,9], neutral: [7], caution: [2,4],
      traitsEn: "Breakthrough ambition, magnetic public presence, comfort with cutting-edge technology, global thinking, and rapid reinvention.",
      traitsHi: "असाधारण महत्वाकांक्षा, आकर्षक जन-प्रभाव, आधुनिक तकनीक की समझ और त्वरित विस्तार क्षमता।",
      guidanceEn: "Pair bold innovation with strict financial verification and grounded mentors. Channel restlessness into scalable digital or global projects.",
      guidanceHi: "बड़े प्रयोगों के साथ वित्तीय जाँच और अनुभवी मार्गदर्शकों का साथ अवश्य रखें।",
      missingRemedyEn: "Keep a solid square silver piece in your wallet, declutter electronic cables in your workspace, and feed birds grains in the morning.",
      missingRemedyHi: "पर्स में चौकोर चाँदी का टुकड़ा रखें, कार्यस्थल की उलझी तारें व्यवस्थित रखें और पक्षियों को दाना डालें।",
      repeatRemedyEn: "Anchor ambitions in sleep hygiene and truth; avoid overnight hype traps and practice daily grounding silence with family.",
      repeatRemedyHi: "अफवाहों या शॉर्टकट से बचें, नियमित नींद रखें और परिवार के साथ शांत समय बिताएँ।",
      lalKitabRemedyEn: "Lal Kitab Upay (Rahu): Keep solid square silver in pocket; avoid clutter/broken electronics at home; feed birds/ants barley or grains; verify deals in writing.",
      lalKitabRemedyHi: "लाल किताब उपाय (राहु): जेब/पर्स में चौकोर चाँदी रखें, खराब इलेक्ट्रॉनिक्स/कबाड़ हटाएँ, पक्षियों को दाना डालें और हर डील लिखित जाँचकर करें।",
      bestCareersEn: "AI & Emerging Tech, Aviation, Foreign Trade, Media, Brand Strategy, Politics, Scale-ups",
      crystalMetalEn: "Silver / Hessonite tone / Labradorite",
      monthPredEn: "Rahu sparks bold innovation, foreign/digital growth & sudden breakthroughs. Double-check facts, papers & stay grounded.",
      monthPredHi: "राहु से अचानक उन्नति, विदेशी/डिजिटल अवसर व बड़ा विस्तार; अफवाहों से बचें और हर कागज की दोहरी जाँच करें।"
    }
  };
  const NUM_MEAN = Object.fromEntries(Object.keys(NUM_PROFILES).map((k) => {
    const p = NUM_PROFILES[k];
    return [k, { planet: p.planetEn, planetHi: p.planetHi, trait: p.titleEn.split("·")[1]?.trim() || p.archetypeEn, remedy: p.missingRemedyEn, remedyHi: p.missingRemedyHi, lalKitab: p.lalKitabRemedyEn, lalKitabHi: p.lalKitabRemedyHi }];
  }));

  function numCompatScore(a, b) {
    if (!a || !b) return 55;
    const pa = NUM_PROFILES[a] || NUM_PROFILES[1];
    const pb = NUM_PROFILES[b] || NUM_PROFILES[1];
    if (a === b) return 92;
    if (pa.friendly.includes(b) && pb.friendly.includes(a)) return 90;
    if (pa.friendly.includes(b) || pb.friendly.includes(a)) return 78;
    if (pa.caution.includes(b) && pb.caution.includes(a)) return 38;
    if (pa.caution.includes(b) || pb.caution.includes(a)) return 52;
    return 68;
  }

  function numRelationLabel(a, b) {
    const pa = NUM_PROFILES[a] || NUM_PROFILES[1];
    const pb = NUM_PROFILES[b] || NUM_PROFILES[1];
    if (a === b) return { key: "SELF", labelEn: "Same Energy (92%)", labelHi: "समान ऊर्जा", color: "#1b8a4e" };
    if (pa.friendly.includes(b) && pb.friendly.includes(a)) return { key: "FRIENDLY", labelEn: "Friendly (90%)", labelHi: "मित्र", color: "#1b8a4e" };
    if (pa.friendly.includes(b) || pb.friendly.includes(a)) return { key: "SUPPORTIVE", labelEn: "Supportive (78%)", labelHi: "सहयोगी", color: "#2e7d32" };
    if (pa.caution.includes(b) && pb.caution.includes(a)) return { key: "CONFLICT", labelEn: "Conflict! (38%)", labelHi: "तीव्र टकराव!", color: "#c62828" };
    if (pa.caution.includes(b) || pb.caution.includes(a)) return { key: "CAUTION", labelEn: "Caution / Friction (52%)", labelHi: "सावधानी / घर्षण", color: "#d97706" };
    return { key: "NEUTRAL", labelEn: "Neutral (68%)", labelHi: "सम / सामान्य", color: "#5c3522" };
  }

  function chaldeanCompound(name) {
    return String(name || "").toUpperCase().split("").reduce((acc, ch) => acc + (CHALDEAN_MAP[ch] || 0), 0);
  }
  function pythagoreanCompound(name) {
    return String(name || "").toUpperCase().split("").reduce((acc, ch) => acc + (PYTHAGOREAN_MAP[ch] || 0), 0);
  }
  function computeKua(year, gender) {
    const yrSum = sumDigits(String(year).split("").reduce((a, b) => a + Number(b), 0));
    const isFem = String(gender || "Male").toLowerCase().startsWith("f");
    let raw = isFem ? (yrSum + 4) : (11 - yrSum <= 0 ? 20 - yrSum : 11 - yrSum);
    let kua = sumDigits(raw);
    if (kua === 5) kua = isFem ? 8 : 2;
    return Math.max(1, Math.min(9, kua));
  }

  function evaluateCustomNameChoice(inputName, driver, conductor, missing, isBusiness, focusId, preferredTarget) {
    const clean = String(inputName || "").trim() || (isBusiness ? "Your Venture" : "Sample Client");
    const focus = BUSINESS_FOCUS_OPTIONS.find((f) => f.id === focusId) || BUSINESS_FOCUS_OPTIONS[0];
    const chComp = chaldeanCompound(clean);
    const chSingle = chComp > 0 ? sumDigits(chComp) : 1;
    const pyComp = pythagoreanCompound(clean);
    const pySingle = pyComp > 0 ? sumDigits(pyComp) : 1;
    const dRel = numRelationLabel(driver, chSingle);
    const cRel = numRelationLabel(conductor, chSingle);
    const baseCompat = Math.round((numCompatScore(chSingle, driver) + numCompatScore(chSingle, conductor)) / 2);
    const targetNum = Number(preferredTarget) >= 1 && Number(preferredTarget) <= 9 ? Number(preferredTarget) : 0;
    const targetBonus = targetNum ? (chSingle === targetNum ? 10 : (numCompatScore(chSingle, targetNum) >= 78 ? 4 : -8)) : 0;
    const focusBonus = (isBusiness && focus.preferredTargets.includes(chSingle)) ? 8 : 0;
    const missBonus = (missing || []).includes(chSingle) ? 6 : 0;
    const compat = Math.max(28, Math.min(99, baseCompat + targetBonus + focusBonus + missBonus));
    const p = NUM_PROFILES[chSingle] || NUM_PROFILES[1];

    const conflicts = [];
    if (dRel.key === "CONFLICT" || dRel.key === "CAUTION") conflicts.push(`Name #${chSingle} (${p.planetEn}) clashes with Driver #${driver} (${NUM_PROFILES[driver].planetEn}) — ${dRel.labelEn}`);
    if (cRel.key === "CONFLICT" || cRel.key === "CAUTION") conflicts.push(`Name #${chSingle} (${p.planetEn}) clashes with Conductor #${conductor} (${NUM_PROFILES[conductor].planetEn}) — ${cRel.labelEn}`);
    if (targetNum && chSingle !== targetNum) conflicts.push(`Chosen target is #${targetNum} (${NUM_PROFILES[targetNum].planetEn}); current spelling totals #${chSingle}.`);

    const label = isBusiness ? "Business Name" : "Personal Name";
    const verdictEn = compat >= 82
      ? `Strong ${label} vibration (${chComp} → ${chSingle} · ${p.planetEn})! Harmonizes wonderfully with Driver ${driver} & Conductor ${conductor}.`
      : (compat >= 66 ? `Balanced ${label} (${chComp} → ${chSingle} · ${p.planetEn}). Slight spelling adjustment can unlock higher synergy.`
        : `Conflict/Friction detected in ${label} (${chComp} → ${chSingle} · ${p.planetEn}). Adjust spelling toward a friendly total below.`);
    const verdictHi = compat >= 82
      ? `यह नाम (योग ${chComp} → ${chSingle} · ${p.planetHi}) आपके मूलांक ${driver} व भाग्यांक ${conductor} से उत्तम तालमेल रखता है।`
      : (compat >= 66 ? `यह संतुलित नाम है (${chComp} → ${chSingle}); हल्के स्पेलिंग सुधार से बेहतर परिणाम मिल सकते हैं।`
        : `इस नाम (${chSingle} · ${p.planetHi}) में टकराव/घर्षण है; नीचे दिए गए अनुकूल योग के अनुसार स्पेलिंग सुधारें।`);

    const baseTargets = targetNum
      ? [targetNum, ...NUM_PROFILES[driver].friendly.filter((n) => n !== targetNum && numCompatScore(n, conductor) >= 68)]
      : (isBusiness ? focus.preferredTargets : NUM_PROFILES[driver].friendly)
          .filter((n) => numCompatScore(n, conductor) >= 68);
    const targets = [...new Set(baseTargets.length ? baseTargets : [6, 5, 1, 3])].slice(0, 4);

    // Build ACTUAL Chaldean-verified spelling tweaks for the user's chosen name!
    const root = clean.split(/\s+/)[0] || clean;
    const rest = clean.split(/\s+/).slice(1).join(" ");
    const tweakPool = isBusiness
      ? ["", "A", "AA", "E", "I", "N", "S", "Global", "Core", "Edge", "Hub", "Works", "Pro", "Ventures", "Studios", "Crest"]
      : ["", "A", "AA", "E", "I", "EE", "H", "N", "R", "S", "Y", "V", "K"];
    const suggestions = [];
    const seenTitles = new Set([clean.toLowerCase()]);
    targets.forEach((t) => {
      let found = 0;
      const compoundPrefs = [14, 15, 19, 21, 23, 24, 32, 33, 37, 41, 42, 46, 50, 51, 55, 59].filter((c) => sumDigits(c) === t);
      for (const suf of tweakPool) {
        if (found >= 2) break;
        const candidate = isBusiness
          ? (suf.length > 2 ? `${clean} ${suf}` : `${root}${suf}${rest ? " " + rest : ""}`)
          : `${root}${suf}${rest ? " " + rest : ""}`;
        if (seenTitles.has(candidate.toLowerCase())) continue;
        const cSum = chaldeanCompound(candidate);
        const cRed = sumDigits(cSum);
        if (cRed === t) {
          seenTitles.add(candidate.toLowerCase());
          const sc = Math.max(78, Math.min(98, Math.round((numCompatScore(t, driver) + numCompatScore(t, conductor)) / 2 + ((missing || []).includes(t) ? 6 : 3))));
          suggestions.push({
            title: candidate,
            compoundValue: cSum,
            singleValue: cRed,
            planetEn: NUM_PROFILES[cRed].planetEn,
            planetHi: NUM_PROFILES[cRed].planetHi,
            matchScore: sc,
            noteEn: `Exact Chaldean ${cSum} → ${cRed} (${NUM_PROFILES[cRed].planetEn})${compoundPrefs.includes(cSum) ? " · Auspicious Compound ★" : ""}`
          });
          found++;
        }
      }
      if (found === 0) {
        const prefC = compoundPrefs[0] || (18 + t);
        suggestions.push({
          title: `${clean} (tune to total ${prefC})`,
          compoundValue: prefC,
          singleValue: t,
          planetEn: NUM_PROFILES[t].planetEn,
          planetHi: NUM_PROFILES[t].planetHi,
          matchScore: 84,
          noteEn: `Target ${prefC} → ${t} (${NUM_PROFILES[t].planetEn}) — add/adjust a letter summing to ${(t - chSingle + 9) % 9 || 9}`
        });
      }
    });

    return {
      inputName: clean, chaldeanCompound: chComp, chaldeanSingle: chSingle, pythagoreanCompound: pyComp, pythagoreanSingle: pySingle,
      planetEn: p.planetEn, planetHi: p.planetHi, driverRelation: dRel, conductorRelation: cRel,
      compatibilityPercent: compat, verdictEn, verdictHi, conflicts,
      targets,
      tipsEn: [
        `Chaldean Sound Total: ${chComp} → ${chSingle} (${p.planetEn}) | Pythagorean Rhythm: ${pyComp} → ${pySingle}`,
        `Optimal Target Totals: ${targets.map((n) => `#${n} (${NUM_PROFILES[n].planetEn.split(" ")[0]})`).join(", ")}`,
        (missing && missing.length) ? `Boosting missing Lo Shu number(s) ${missing.slice(0, 3).join(", ")} inside signature/tagline balances your grid.` : "Complete 1–9 grid — preserve your natural balance."
      ],
      suggestedPatterns: suggestions.slice(0, 6)
    };
  }

  function evaluateCustomMobileChoice(raw, driver, conductor, missing, preferredTarget, customPrefix) {
    const digits = String(raw || "").replace(/\D/g, "").slice(-10);
    const compound = digits.length ? digits.split("").reduce((a, b) => a + Number(b), 0) : 0;
    const single = compound > 0 ? sumDigits(compound) : 0;
    const lastFour = digits.length >= 4 ? digits.slice(-4).split("").reduce((a, b) => a + Number(b), 0) : compound;
    const lastFourSingle = lastFour > 0 ? sumDigits(lastFour) : 0;
    const targetNum = Number(preferredTarget) >= 1 && Number(preferredTarget) <= 9 ? Number(preferredTarget) : 0;

    const compatD = single ? numCompatScore(single, driver) : 60;
    const compatC = single ? numCompatScore(single, conductor) : 60;
    const missCovered = (missing || []).filter((m) => digits.includes(String(m)));
    const missBonus = Math.min(3, missCovered.length) * 4;
    const zeroPenalty = digits.endsWith("0") ? 12 : 0;
    const repeat888Penalty = (digits.includes("888") || digits.includes("444")) ? 8 : 0;
    const targetBonus = (targetNum && single) ? (single === targetNum ? 8 : (numCompatScore(single, targetNum) >= 78 ? 2 : -10)) : 0;
    const score = digits.length < 10
      ? 64
      : Math.max(25, Math.min(98, Math.round((compatD * 0.45 + compatC * 0.45) + missBonus - zeroPenalty - repeat888Penalty + targetBonus)));

    const dRel = single ? numRelationLabel(driver, single) : null;
    const cRel = single ? numRelationLabel(conductor, single) : null;
    const p = single ? (NUM_PROFILES[single] || NUM_PROFILES[1]) : null;
    const conflicts = [];
    if (dRel && (dRel.key === "CONFLICT" || dRel.key === "CAUTION")) conflicts.push(`Total #${single} (${p.planetEn}) clashes with Driver #${driver} (${NUM_PROFILES[driver].planetEn})`);
    if (cRel && (cRel.key === "CONFLICT" || cRel.key === "CAUTION")) conflicts.push(`Total #${single} (${p.planetEn}) clashes with Conductor #${conductor} (${NUM_PROFILES[conductor].planetEn})`);
    if (digits.endsWith("0")) conflicts.push("Ends with 0 (energy drain penalty −12%).");
    if (digits.includes("444")) conflicts.push("Contains 444 (excess Mangal heat/friction penalty −8%).");
    if (digits.includes("888")) conflicts.push("Contains 888 (heavy Shani delay penalty −8%).");
    if (targetNum && single && single !== targetNum) conflicts.push(`Your preferred target is #${targetNum} (${NUM_PROFILES[targetNum].planetEn}); this number totals #${single}.`);

    // Check internal adjacent pair conflicts (researched matrix!)
    const pairWarnings = [];
    for (let i = 0; i < digits.length - 1; i++) {
      const a = Number(digits[i]), b = Number(digits[i + 1]);
      if (a >= 1 && b >= 1 && a !== b && numRelationLabel(a, b).key === "CONFLICT") {
        pairWarnings.push(`${a}${b}`);
      }
    }
    if (pairWarnings.length) conflicts.push(`Adjacent harsh pair(s): ${[...new Set(pairWarnings)].slice(0, 4).join(", ")}`);

    const verdictEn = digits.length < 10
      ? `Enter a 10-digit mobile number to score it against Driver #${driver} & Conductor #${conductor}.`
      : (score >= 82 ? `Highly auspicious mobile vibration (${compound}→${single} · ${p.planetEn}) strongly supporting your Driver ${driver} & Conductor ${conductor}!`
        : (score >= 65 ? `Supportive balanced mobile (${compound}→${single} · ${p.planetEn}). Tuning last 4 digits unlocks stronger trade & harmony flow.`
          : `Conflict/Friction detected with total ${compound}→${single} (${p.planetEn}). Switching or adding a secondary SIM aligned below is advised.`));
    const verdictHi = digits.length < 10
      ? `अपने 10 अंकों के मोबाइल नंबर की जाँच करें या नीचे दिए गए शुभ सुझाव अपनाएँ।`
      : (score >= 82 ? `यह मोबाइल नंबर (योग ${compound}→${single} · ${p.planetHi}) आपके मूलांक ${driver} व भाग्यांक ${conductor} के लिए अत्यंत शुभ है।`
        : (score >= 65 ? `यह मध्यम व संतुलित नंबर है; अंतिम 4 अंकों में सुधार से लाभ बढ़ सकता है।`
          : `इस नंबर में ऊर्जा टकराव/घर्षण है; नीचे दिए गए अनुकूल योग वाला नंबर अपनाना बेहतर रहेगा।`));

    const highlights = [];
    if (digits.length) {
      highlights.push(`Compound Total: ${compound} → Core #${single} (${p.planetEn} · ${p.luckyColor})`);
      highlights.push(`Last 4 Digits Energy: ${lastFour} → #${lastFourSingle} (${NUM_PROFILES[lastFourSingle].planetEn})`);
      for (let d = 1; d <= 9; d++) {
        const c = digits.split("").filter((ch) => ch === String(d)).length;
        if (c >= 3) highlights.push(`Digit ${d} repeats ${c}× (${NUM_PROFILES[d].planetEn}) — balance energy`);
      }
      if (missCovered.length) highlights.push(`Fills Missing Lo Shu Grid Numbers: ${missCovered.join(", ")}`);
    }

    // Generate 6 lucky mobile suggestions honoring user's preferred prefix & target number!
    const cleanPref = String(customPrefix || "").replace(/\D/g, "").slice(0, 6);
    const prefPool = targetNum
      ? [targetNum, ...NUM_PROFILES[driver].friendly.filter((n) => n !== targetNum)]
      : [...new Set([...NUM_PROFILES[driver].friendly, ...NUM_PROFILES[conductor].friendly])];
    prefPool.sort((a, b) => (numCompatScore(b, driver) + numCompatScore(b, conductor)) - (numCompatScore(a, driver) + numCompatScore(a, conductor)));
    const targets = prefPool.slice(0, 4);
    const fillPool = [...new Set([...(missing || []), 6, 5, 1, 3])];
    const suggestions = [];
    targets.forEach((tgt, i) => {
      [0, 1].forEach((variant) => {
        if (suggestions.length >= 6) return;
        const a = fillPool[(i + variant) % fillPool.length];
        const b = fillPool[(i + variant + 1) % fillPool.length];
        const c = tgt;
        const d = ((a + b + c) % 9) || 9;
        const head = cleanPref || `9${Math.min(9, a + 1)}${b}${c}${tgt % 9 || 6}6`;
        const fillNeeded = Math.max(0, 10 - head.length);
        let tail = `${a}${b}${c}${d}${a}${c}`.slice(0, fillNeeded);
        while (tail.length < fillNeeded) tail += String(fillPool[tail.length % fillPool.length]);
        const partial = (head + tail).slice(0, 10);
        const pSum = partial.split("").reduce((acc, ch) => acc + Number(ch), 0);
        const delta = (tgt - sumDigits(pSum) + 9) % 9;
        let last = Number(partial[9]) + delta;
        if (last > 9) last -= 9;
        if (last === 0) last = 9;
        const finalNum = partial.slice(0, 9) + String(last);
        const fSum = finalNum.split("").reduce((acc, ch) => acc + Number(ch), 0);
        const fSingle = sumDigits(fSum);
        const mScore = Math.max(82, Math.min(98, Math.round((numCompatScore(fSingle, driver) + numCompatScore(fSingle, conductor)) / 2 + 6)));
        suggestions.push({
          sampleNumber: `${finalNum.slice(0, 5)}-${finalNum.slice(5)}`,
          rawDigits: finalNum,
          endingPattern: finalNum.slice(-4),
          compoundSum: fSum,
          singleSum: fSingle,
          planetEn: NUM_PROFILES[fSingle].planetEn,
          planetHi: NUM_PROFILES[fSingle].planetHi,
          matchScore: mScore,
          reasonEn: `Total ${fSum} → #${fSingle} (${NUM_PROFILES[fSingle].planetEn})`
        });
      });
    });

    return {
      rawNumber: raw || "", digitsOnly: digits, compoundTotal: compound, reducedTotal: single,
      lastFourTotal: lastFour, lastFourSingle, scorePercent: score,
      planetEn: p ? p.planetEn : "", planetHi: p ? p.planetHi : "",
      driverRelation: dRel, conductorRelation: cRel,
      verdictEn, verdictHi, conflicts, digitHighlightsEn: highlights, suggestedNumbers: suggestions
    };
  }

  const MONTH_SHORT = ["Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec"];
  const MONTH_HI = ["जनवरी","फ़रवरी","मार्च","अप्रैल","मई","जून","जुलाई","अगस्त","सितंबर","अक्टूबर","नवंबर","दिसंबर"];

  function buildNumerology10YearForecast(day, month, driver, conductor, startYear) {
    const sy = Number(startYear) || new Date().getFullYear();
    const years = [];
    for (let yOff = 0; yOff < 10; yOff++) {
      const yr = sy + yOff;
      const py = sumDigits(day + month + yr);
      const pyp = NUM_PROFILES[py] || NUM_PROFILES[1];
      const yScore = Math.round((numCompatScore(py, driver) + numCompatScore(py, conductor)) / 2);
      const yRel = numRelationLabel(driver, py);
      const months = [];
      for (let m = 1; m <= 12; m++) {
        const pm = sumDigits(py + m);
        const pmp = NUM_PROFILES[pm] || NUM_PROFILES[1];
        const mScore = Math.round((numCompatScore(pm, driver) + numCompatScore(pm, conductor)) / 2);
        const mStatus = mScore >= 78 ? "Favorable" : (mScore >= 60 ? "Balanced" : "Caution");
        const mStatusHi = mScore >= 78 ? "शुभ / अनुकूल" : (mScore >= 60 ? "संतुलित" : "सावधानी");
        months.push({
          monthIndex: m,
          monthLabel: `${MONTH_SHORT[m - 1]} ${yr}`,
          monthLabelHi: `${MONTH_HI[m - 1]} ${yr}`,
          personalMonth: pm,
          planetEn: pmp.planetEn,
          planetHi: pmp.planetHi,
          score: mScore,
          status: mStatus,
          statusHi: mStatusHi,
          colorHex: pmp.colorHex,
          predEn: pmp.monthPredEn,
          predHi: pmp.monthPredHi,
          remedyEn: pmp.lalKitabRemedyEn,
          remedyHi: pmp.lalKitabRemedyHi
        });
      }
      years.push({
        year: yr,
        personalYear: py,
        planetEn: pyp.planetEn,
        planetHi: pyp.planetHi,
        titleEn: pyp.titleEn,
        titleHi: pyp.titleHi,
        score: yScore,
        relation: yRel,
        colorHex: pyp.colorHex,
        luckyColor: pyp.luckyColor,
        directionEn: pyp.directionEn,
        guidanceEn: pyp.guidanceEn,
        guidanceHi: pyp.guidanceHi,
        remedyEn: pyp.lalKitabRemedyEn,
        remedyHi: pyp.lalKitabRemedyHi,
        months
      });
    }
    return years;
  }

  function buildLoShuReport(fullName, dobStr, mobileStr, gender, opts) {
    const o = opts || {};
    const cleanDob = (dobStr || "1990-05-14").replace(/\D/g, "");
    const y = Math.max(1900, Math.min(2100, Number(cleanDob.slice(0, 4)) || 1990));
    const m = Math.max(1, Math.min(12, Number(cleanDob.slice(4, 6)) || 5));
    const d = Math.max(1, Math.min(31, Number(cleanDob.slice(6, 8)) || 14));
    const startYear = Number(o.startYear) || new Date().getFullYear();

    const driver = sumDigits(d);
    const dobPadded = `${String(d).padStart(2, "0")}${String(m).padStart(2, "0")}${String(y).padStart(4, "0")}`;
    const conductor = sumDigits(dobPadded.split("").reduce((a, b) => a + Number(b), 0));
    const kua = computeKua(y, gender);
    const personalYear = sumDigits(d + m + startYear);

    // Exact Android Lo Shu counts: full DOB + Driver (only if day > 9 && day % 10 != 0) + Conductor + Kua!
    const counts = {1:0,2:0,3:0,4:0,5:0,6:0,7:0,8:0,9:0};
    dobPadded.split("").forEach((ch) => { const n = Number(ch); if (n >= 1 && n <= 9) counts[n]++; });
    if (d > 9 && d % 10 !== 0) counts[driver]++;
    counts[conductor]++;
    counts[kua]++;

    const present = [1,2,3,4,5,6,7,8,9].filter((n) => counts[n] > 0);
    const missing = [1,2,3,4,5,6,7,8,9].filter((n) => counts[n] === 0);
    const repeating = [1,2,3,4,5,6,7,8,9].filter((n) => counts[n] >= 2).map((n) => ({
      num: n, count: counts[n],
      planetEn: NUM_PROFILES[n].planetEn, planetHi: NUM_PROFILES[n].planetHi,
      remedyEn: NUM_PROFILES[n].repeatRemedyEn, remedyHi: NUM_PROFILES[n].repeatRemedyHi
    }));

    const energyScores = {};
    for (let n = 1; n <= 9; n++) {
      const c = counts[n];
      const base = c === 0 ? 18 : (c === 1 ? 74 : (c === 2 ? 92 : (c === 3 ? 84 : 68)));
      const bonus = (n === driver ? 10 : 0) + (n === conductor ? 10 : 0) + (n === kua ? 5 : 0);
      energyScores[n] = Math.max(15, Math.min(100, base + bonus));
    }

    const mkPlane = (name, nameHi, nums, meaningEn, meaningHi, color) => {
      const hit = nums.filter((n) => counts[n] > 0).length;
      const pct = hit === 3 ? 100 : (hit === 2 ? 68 : (hit === 1 ? 36 : 12));
      return { name, nameHi, nums, presentCount: hit, pct, meaningEn, meaningHi, color };
    };
    const planes = [
      mkPlane("Mental Plane (4-9-2)", "मानसिक तल (4-9-2)", [4,9,2], "Sharp strategy, memory, Mangal courage & Rahu breakthrough ideas.", "तीव्र स्मरण शक्ति, मंगल साहस और राहु नवाचार।", "#00ACC1"),
      mkPlane("Emotional Plane (3-5-7)", "भावनात्मक तल (3-5-7)", [3,5,7], "Guru wisdom, Shukra grace & Ketu intuition.", "गुरु विवेक, शुक्र सौंदर्य और केतु अंतर्ज्ञान।", "#EC407A"),
      mkPlane("Practical Plane (8-1-6)", "व्यावहारिक तल (8-1-6)", [8,1,6], "Shani discipline, Sun leadership & Budh trade execution.", "शनि अनुशासन, सूर्य नेतृत्व और बुध व्यापारिक दक्षता।", "#26A69A"),
      mkPlane("Thought Plane (4-3-8)", "विचार तल (4-3-8)", [4,3,8], "Mangal action planning, Guru wisdom & Shani endurance.", "मंगल साहसिक योजना, गुरु विवेक और शनि धैर्य।", "#FFC107"),
      mkPlane("Will Plane (9-5-1)", "संकल्प तल (9-5-1)", [9,5,1], "Rahu ambition, Shukra poise & Sun command.", "राहु महत्वाकांक्षा, शुक्र सौम्य प्रभाव और सूर्य संकल्प।", "#F5A623"),
      mkPlane("Action Plane (2-7-6)", "कर्म तल (2-7-6)", [2,7,6], "Moon sensing, Ketu depth & Budh swift trade action.", "चंद्र संवेदनशीलता, केतु शोध और बुध व्यापारिक गति।", "#7E57C2"),
      mkPlane("Golden Yog (4-5-6)", "स्वर्ण योग (4-5-6)", [4,5,6], "Mangal drive + Shukra luxury + Budh intellect for peak prosperity!", "मंगल साहस + शुक्र सुख-सुविधा + बुध व्यापारिक बुद्धि का महायोग!", "#D4AF37"),
      mkPlane("Silver Yog (2-5-8)", "रजत योग (2-5-8)", [2,5,8], "Property stability, Shukra harmony & Shani lasting reserves.", "स्थायी संपत्ति, संतुलन और बचत शक्ति।", "#64B5F6")
    ];

    const avgE = (a, b, c) => Math.round((energyScores[a] + energyScores[b] + energyScores[c]) / 3);
    const radar = [
      { axis: "Leadership", val: avgE(1, 4, 9) },
      { axis: "Wealth & Trade", val: avgE(6, 3, 8) },
      { axis: "Love & Harmony", val: avgE(5, 2, 6) },
      { axis: "Intuition", val: avgE(2, 7, 3) },
      { axis: "Vitality (Mangal)", val: avgE(4, 1, 9) },
      { axis: "Stability (Shani)", val: avgE(8, 2, 4) }
    ];

    const businessFocus = o.businessFocus || "GENERAL";
    const targetNumber = Number(o.targetNumber) || 0;
    const mobPrefix = o.mobilePrefix || "";
    const personalNameEval = evaluateCustomNameChoice(fullName || "Client", driver, conductor, missing, false, businessFocus, targetNumber);
    const businessNameEval = evaluateCustomNameChoice(o.businessName || "", driver, conductor, missing, true, businessFocus, targetNumber);
    const mobileEval = evaluateCustomMobileChoice(mobileStr || GPAY_NUMBER, driver, conductor, missing, targetNumber, mobPrefix);

    // Optional multiple custom choices passed by user to compare side-by-side!
    const customNameChoices = (Array.isArray(o.customNames) ? o.customNames : String(o.customNames || "").split(","))
      .map((s) => String(s || "").trim()).filter(Boolean)
      .map((nm) => evaluateCustomNameChoice(nm, driver, conductor, missing, false, businessFocus, targetNumber))
      .sort((a, b) => b.compatibilityPercent - a.compatibilityPercent);
    const customMobileChoices = (Array.isArray(o.customMobiles) ? o.customMobiles : String(o.customMobiles || "").split(","))
      .map((s) => String(s || "").replace(/\D/g, "")).filter((s) => s.length >= 4)
      .map((mb) => evaluateCustomMobileChoice(mb, driver, conductor, missing, targetNumber, mobPrefix))
      .sort((a, b) => b.scorePercent - a.scorePercent);

    // Bilingual Life Path Report (exact Android buildLifePathReport)
    const lp = conductor, dp = NUM_PROFILES[driver], cp = NUM_PROFILES[lp];
    const driverConductorHarmony = numCompatScore(driver, conductor);
    const phase1Num = sumDigits(m + d), phase2Num = sumDigits(d + y);
    const ageShift1 = Math.max(27, Math.min(35, 36 - lp)), ageShift2 = ageShift1 + 9;
    const lifePathWatchoutsEn = lp === 4
      ? ["Channel strong Mangal drive into clear milestones instead of hurried friction.", "Avoid impulsive decisions during high-stress deadlines; ground energy with physical discipline."]
      : lp === 5 ? ["Balance Shukra comfort & luxury taste with disciplined savings and written budgets.", "Keep clear boundaries in relationships so charm never blurs practical priorities."]
      : lp === 6 ? ["Avoid Budh mental overload from juggling too many parallel projects at once.", "Double-check written terms, figures, and contracts before final sign-off."]
      : lp === 9 ? ["Verify bold Rahu ideas with grounded mentors and transparent financial audits.", "Protect nightly rest and stay centered amid fast-moving digital or global change."]
      : [`Honor your caution/conflict numbers (${cp.caution.join(", ") || "None"}) by pausing before major commitments.`, `Stay balanced during Personal Year #${personalYear} with steady daily discipline.`];
    const lifePathWatchoutsHi = lp === 4
      ? ["अपनी प्रबल मंगल ऊर्जा को जल्दबाजी के बजाय स्पष्ट लक्ष्यों और नियमित अनुशासन में लगाएँ।", "दबाव में त्वरित विवाद या भावनात्मक निर्णय लेने से बचें।"]
      : lp === 5 ? ["शुक्र सुख-सुविधा और सौंदर्य के साथ नियमित बचत व लिखित बजट का संतुलन बनाए रखें।", "संबंधों में स्पष्ट सीमाएँ रखें ताकि व्यावहारिक लक्ष्य प्रभावित न हों।"]
      : lp === 6 ? ["बुध प्रभाव में एक साथ अनेक कार्य खोलकर मानसिक थकान से बचें; प्राथमिकता तय करें।", "किसी भी अनुबंध या वित्तीय सौदे पर हस्ताक्षर से पहले शर्तों की लिखित जाँच करें।"]
      : lp === 9 ? ["बड़े राहु नवाचार या विस्तार से पहले अनुभवी मार्गदर्शकों और वित्तीय आँकड़ों की पुष्टि करें।", "तेज बदलाव के बीच नियमित नींद और पारिवारिक शांत समय सुरक्षित रखें।"]
      : [`सावधानी/टकराव वाले अंकों (${cp.caution.join(", ") || "कोई नहीं"}) के समय बड़े निर्णयों में धैर्य रखें।`, `व्यक्तिगत वर्ष #${personalYear} में नियमित दिनचर्या बनाए रखें।`];
    const lifePath = {
      lifePathNumber: lp, driverNumber: driver,
      titleEn: `Life Path #${lp} · ${cp.planetEn}`, titleHi: `लाइफ पाथ #${lp} · ${cp.planetHi}`,
      purposeSummaryEn: cp.guidanceEn, purposeSummaryHi: cp.guidanceHi,
      luckyColorEn: cp.luckyColor, luckyDayEn: cp.luckyDayEn, luckyDayHi: cp.luckyDayHi,
      directionEn: cp.directionEn, elementEn: cp.elementEn, crystalMetalEn: cp.crystalMetalEn,
      friendly: cp.friendly, neutral: cp.neutral, caution: cp.caution,
      remedyEn: cp.missingRemedyEn, remedyHi: cp.missingRemedyHi,
      lalKitabRemedyEn: cp.lalKitabRemedyEn, lalKitabRemedyHi: cp.lalKitabRemedyHi,
      strengthsEn: [
        `Core Life Direction (#${lp} · ${cp.planetEn}): ${cp.traitsEn}`,
        `Inner Operating Style (Driver #${driver} · ${dp.planetEn}): ${dp.traitsEn}`,
        `Natural Career Domains: ${cp.bestCareersEn}`,
        `Driver–Conductor Synergy: ${driverConductorHarmony}% (${numRelationLabel(driver, conductor).labelEn})`
      ],
      strengthsHi: [
        `मुख्य जीवन दिशा (भाग्यांक #${lp} · ${cp.planetHi}): ${cp.traitsHi}`,
        `आंतरिक कार्यशैली (मूलांक #${driver} · ${dp.planetHi}): ${dp.traitsHi}`,
        `अनुकूल कार्य क्षेत्र: ${cp.bestCareersEn}`,
        `मूलांक–भाग्यांक तालमेल: ${driverConductorHarmony}% (${numRelationLabel(driver, conductor).labelHi})`
      ],
      watchoutsEn: lifePathWatchoutsEn, watchoutsHi: lifePathWatchoutsHi,
      phases: [
        { titleEn: `Foundation Phase (Birth – Age ${ageShift1})`, titleHi: `नींव काल (जन्म से ${ageShift1} वर्ष)`, num: phase1Num, planetEn: NUM_PROFILES[phase1Num].planetEn, focusEn: `${NUM_PROFILES[phase1Num].titleEn} — Skill building & identity shaping. Best day: ${NUM_PROFILES[phase1Num].luckyDayEn}.`, focusHi: `${NUM_PROFILES[phase1Num].titleHi} — कौशल विकास और पहचान निर्माण। उत्तम दिन: ${NUM_PROFILES[phase1Num].luckyDayHi}।`, color: NUM_PROFILES[phase1Num].colorHex },
        { titleEn: `Expansion Phase (Age ${ageShift1 + 1} – ${ageShift2})`, titleHi: `विस्तार काल (${ageShift1 + 1} से ${ageShift2} वर्ष)`, num: phase2Num, planetEn: NUM_PROFILES[phase2Num].planetEn, focusEn: `${NUM_PROFILES[phase2Num].titleEn} — Career acceleration & wealth compounding. Direction: ${NUM_PROFILES[phase2Num].directionEn}.`, focusHi: `${NUM_PROFILES[phase2Num].titleHi} — करियर विस्तार और संपत्ति निर्माण। अनुकूल दिशा: ${NUM_PROFILES[phase2Num].directionEn}।`, color: NUM_PROFILES[phase2Num].colorHex },
        { titleEn: `Mastery & Legacy Phase (Age ${ageShift2 + 1}+)`, titleHi: `सिद्धि व विरासत काल (${ageShift2 + 1}+ वर्ष)`, num: lp, planetEn: cp.planetEn, focusEn: `${cp.titleEn} — Fulfilling life purpose, mentoring & lasting peace. Tone: ${cp.crystalMetalEn}.`, focusHi: `${cp.titleHi} — वास्तविक जीवन उद्देश्य की पूर्ति, मार्गदर्शन व स्थायी शांति। सहायक तत्व: ${cp.crystalMetalEn}।`, color: cp.colorHex }
      ]
    };

    const tenYearForecast = buildNumerology10YearForecast(d, m, driver, conductor, startYear);
    const luckyNums = [...new Set([...dp.friendly, ...cp.friendly])].sort((a, b) => (numCompatScore(b, driver) + numCompatScore(b, conductor)) - (numCompatScore(a, driver) + numCompatScore(a, conductor)));
    const synergyPct = Math.round((driverConductorHarmony + mobileEval.scorePercent + personalNameEval.compatibilityPercent) / 3);
    const conflictsSummary = [...personalNameEval.conflicts, ...mobileEval.conflicts];
    if (numRelationLabel(driver, conductor).key === "CONFLICT" || numRelationLabel(driver, conductor).key === "CAUTION") {
      conflictsSummary.unshift(`Driver #${driver} (${dp.planetEn}) vs Conductor #${conductor} (${cp.planetEn}) — ${numRelationLabel(driver, conductor).labelEn}`);
    }

    return {
      fullName: fullName || "Client", businessName: o.businessName || "", businessFocus,
      dob: dobStr || "1990-05-14", gender: gender || "Male", mobile: mobileEval.digitsOnly,
      driver, conductor, kua, personalYear, driverConductorHarmony,
      driverProfile: dp, conductorProfile: cp, kuaProfile: NUM_PROFILES[kua],
      mobileTotal: mobileEval.reducedTotal, mobileCompound: mobileEval.compoundTotal, mobileScore: mobileEval.scorePercent,
      nameCompound: personalNameEval.chaldeanCompound, nameSingle: personalNameEval.chaldeanSingle,
      synergyPct, counts, present, missing, repeating, energyScores, planes, radar, luckyNums,
      cautionNums: [...new Set([...dp.caution, ...cp.caution])],
      conflictsSummary,
      personalNameEval, businessNameEval, mobileEval,
      customNameChoices, customMobileChoices,
      nameSuggestions: personalNameEval.suggestedPatterns.map((s) => `${s.title} — ${s.noteEn}`),
      missingRemedies: missing.map((n) => ({
        num: n, planet: NUM_PROFILES[n].planetEn, planetHi: NUM_PROFILES[n].planetHi,
        trait: NUM_PROFILES[n].titleEn.split("·")[1]?.trim() || "",
        remedy: NUM_PROFILES[n].missingRemedyEn, remedyHi: NUM_PROFILES[n].missingRemedyHi,
        lalKitab: NUM_PROFILES[n].lalKitabRemedyEn, lalKitabHi: NUM_PROFILES[n].lalKitabRemedyHi
      })),
      lifePath,
      tenYearForecast
    };
  }

  function buildKundliReport(fullName, dobStr, timeStr, placeStr, seedNum, extra) {
    if (global.AstrolabeEphemeris && global.AstrolabeEphemeris.buildKundliReportCompat) {
      return global.AstrolabeEphemeris.buildKundliReportCompat(fullName, dobStr, timeStr, placeStr, extra);
    }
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

  function buildPalmistryReport(fullName, handSide, seedNum, opts) {
    const o = opts && typeof opts === "object" ? opts : {};
    const rng = mulberry32((Number(seedNum) || 41) + 211);
    const pct = (min, span) => Math.round(min + rng() * span);
    const pick = (arr) => arr[Math.floor(rng() * arr.length) % arr.length];
    const modeUsed = String(o.modeUsed || o.variety || "ALL_IN_ONE").toUpperCase();
    const focus = String(o.focus || "Complete Life Reading");
    const lang = String(o.lang || "both").toLowerCase();
    const hasLeft = Boolean(o.hasLeft);
    const hasRight = Boolean(o.hasRight);
    const hasSide = Boolean(o.hasSide);

    const businessScore = pct(34, 48);
    const jobScore = Math.max(18, Math.min(92, 100 - businessScore + Math.round((rng() - 0.5) * 14)));
    const rec = Math.abs(businessScore - jobScore) <= 8
      ? "HYBRID"
      : (businessScore > jobScore ? "BUSINESS" : "JOB");

    const handElements = [
      {
        en: "Earth Hand (Square palm, short fingers) — Practical, grounded, persistent builder with strong sensory discipline and real-world execution.",
        hi: "पृथ्वी तत्व हथेली (चौकोर हथेली, छोटी उँगलियाँ) — व्यावहारिक, स्थिर, मेहनती और धरातल पर काम पूरा करने वाला व्यक्तित्व।"
      },
      {
        en: "Air Hand (Square palm, long fingers) — Analytical, articulate, curious thinker thriving in strategy, communication, and systems.",
        hi: "वायु तत्व हथेली (चौकोर हथेली, लंबी उँगलियाँ) — तार्किक, संवाद-निपुण, विश्लेषणात्मक और रणनीतिक सोच वाला स्वभाव।"
      },
      {
        en: "Fire Hand (Rectangular palm, short fingers) — Energetic, ambitious, intuitive initiator suited for leadership and rapid decision-making.",
        hi: "अग्नि तत्व हथेली (आयताकार हथेली, छोटी उँगलियाँ) — ऊर्जावान, महत्वाकांक्षी, नेतृत्व क्षमता और तीव्र निर्णय लेने वाला व्यक्तित्व।"
      },
      {
        en: "Water Hand (Rectangular palm, long fingers) — Creative, empathetic, deeply intuitive nature with strong healing and advisory instincts.",
        hi: "जल तत्व हथेली (आयताकार हथेली, लंबी उँगलियाँ) — संवेदनशील, रचनात्मक, तीव्र अंतर्ज्ञान और सेवा/परामर्श भावना वाला स्वभाव।"
      }
    ];
    const chosenEl = pick(handElements);

    const bestSectors = rec === "BUSINESS"
      ? {
          en: ["Trading & Distribution", "Consulting / Advisory", "Real Estate & Vastu", "Digital Commerce"],
          hi: ["व्यापार व वितरण", "परामर्श / सलाहकार सेवा", "रियल एस्टेट व वास्तु", "डिजिटल व्यवसाय"]
        }
      : (rec === "JOB"
          ? {
              en: ["Management & Operations", "Banking / Finance", "Government / Institutional Role", "Healthcare / Engineering"],
              hi: ["प्रबंधन व संचालन", "बैंकिंग / वित्त", "सरकारी / संस्थागत सेवा", "स्वास्थ्य / इंजीनियरिंग"]
            }
          : {
              en: ["Salaried Base + Side Venture", "Independent Practice", "Tech / Product Leadership", "Franchise or Teaching"],
              hi: ["नौकरी + साइड व्यवसाय", "स्वतंत्र प्रैक्टिस", "टेक / उत्पाद नेतृत्व", "फ्रेंचाइज़ी या शिक्षण"]
            });

    const lifePct = pct(58, 36), headPct = pct(54, 40), heartPct = pct(50, 42);
    const fatePct = pct(46, 46), sunPct = pct(42, 48), mercPct = pct(48, 44);
    const jupPct = pct(50, 44), satPct = pct(48, 44), apolloPct = pct(44, 48);
    const budhPct = pct(50, 42), uMarsPct = pct(48, 40), lMarsPct = pct(46, 42);
    const venusPct = pct(56, 38), moonPct = pct(46, 44), rahuPct = pct(42, 42);

    const marriageAge = pick(["25–28 yrs", "26–30 yrs", "27–31 yrs", "24–27 yrs"]);
    const marCount = rng() > 0.38 ? 1 : 2;
    const childCount = 1 + Math.floor(rng() * 3);
    const ringCount = rng() > 0.25 ? 3 : 4;

    return {
      id: `PALM-${Date.now()}-${Math.floor(rng() * 900 + 100)}`,
      reportType: "PALMISTRY_ANDROID",
      createdAtMillis: Date.now(),
      fullName,
      handSide: handSide || "Right (Active)",
      modeUsed,
      focus,
      lang,
      // Legacy compatibility
      jobPct: Math.round((jobScore / Math.max(1, jobScore + businessScore)) * 100),
      bizPct: Math.round((businessScore / Math.max(1, jobScore + businessScore)) * 100),
      careerVerdict: rec === "BUSINESS"
        ? "Strong Business / Independent Growth"
        : (rec === "JOB" ? "Structured Job / Leadership Track" : "Hybrid Career + Side Venture"),
      marriageLinesLegacy: marCount === 1 ? "1 Clear Deep Line (Stable Bond)" : "1 Secondary + 1 Deep Line (Delayed Stability)",
      childrenLinesLegacy: `${childCount} supportive vertical lines on Mercury mount`,
      wristBraceletsLegacy: `${ringCount} intact Mani Bandha bracelets`,
      lalKitabNote: "Mercury mount links to House 3/7 speech & trade; Jupiter finger links to House 9 wisdom.",
      remedies: [
        "Wear a clean copper kada or practice daily wrist bracelet Jaap (points 16–18).",
        "Keep nails trimmed and palms washed cleanly before lighting the evening lamp.",
        "Offer water to the rising Sun in a copper vessel for Apollo/Sun Line vitality."
      ],
      // Full Android PalmistryAnalyzer.kt parity
      photoClarityNoteEn: (hasLeft && hasRight)
        ? `Both Left & Right palm photos attached${hasSide ? " plus Side Edge / Wrist close-up" : ""}. Full comparative analysis applied.`
        : (hasLeft || hasRight
            ? "Single hand photo attached; upload both Left & Right palms plus Side Edge/Wrist for highest Vivah/Manibandh precision."
            : "Reference Samudrika guide mode active — attach clear daylight photos of Left, Right & Side Edge/Wrist for photo-verified checks."),
      photoClarityNoteHi: (hasLeft && hasRight)
        ? `बायाँ व दायाँ दोनों हाथ की फ़ोटो संलग्न हैं${hasSide ? " (साथ में किनारा / कलाई फ़ोटो भी)" : ""}। तुलनात्मक विश्लेषण पूर्ण।`
        : (hasLeft || hasRight
            ? "एक हाथ की फ़ोटो मिली है; विवाह व मणिबंध की सटीक जाँच हेतु दोनों हाथ व कलाई की साफ़ दिन की फ़ोटो जोड़ें।"
            : "संदर्भ सामुद्रिक मार्गदर्शक मोड सक्रिय — सटीक फ़ोटो सत्यापन हेतु बायाँ, दायाँ और किनारे/कलाई की स्पष्ट फ़ोटो अपलोड करें।"),
      handElementAndShapeEn: chosenEl.en,
      handElementAndShapeHi: chosenEl.hi,
      dominantHandComparisonEn: `Non-dominant palm shows inherited karmic potential while your active ${handSide || "Right (Active)"} hand shows self-made effort transforming destiny after age 28.`,
      dominantHandComparisonHi: `गैर-प्रमुख हथेली जन्मजात प्रारब्ध दर्शाती है, जबकि सक्रिय ${handSide || "Right (Active)"} हथेली आपके पुरुषार्थ और 28 वर्ष के बाद होने वाले उन्नति परिवर्तन को दिखाती है।`,
      businessVsJob: {
        recommendation: rec,
        businessScore,
        jobScore,
        headlineEn: rec === "BUSINESS"
          ? "Strong inclination toward independent enterprise, ownership & client-facing trade."
          : (rec === "JOB"
              ? "Strong inclination toward structured corporate, government, or institutional progression."
              : "Balanced dual signature — start with structured stability and scale a parallel venture."),
        headlineHi: rec === "BUSINESS"
          ? "स्वतंत्र व्यापार, स्वामित्व और ग्राहक-आधारित उद्यम के प्रबल योग।"
          : (rec === "JOB"
              ? "संगठित कॉर्पोरेट, सरकारी या संस्थागत नौकरी में स्थिर प्रगति के योग।"
              : "संतुलित दोहरा योग — नौकरी की स्थिरता के साथ समानांतर व्यवसाय विकसित करना श्रेष्ठ रहेगा।"),
        reasoningEn: `Evaluated via Mercury/Budh line (${mercPct}%), Sun/Apollo visibility (${sunPct}%), Money Triangle closure, thumb willpower vs logic ratio, and Fate line (${fatePct}%) origin.`,
        reasoningHi: `बुध रेखा (${mercPct}%), सूर्य रेखा (${sunPct}%), धन त्रिभुज की स्पष्टता, अंगूठे के इच्छाशक्ति-तर्क अनुपात और भाग्य रेखा (${fatePct}%) के उद्गम के आधार पर निर्णय।`,
        bestSectorsEn: bestSectors.en,
        bestSectorsHi: bestSectors.hi
      },
      majorLines: [
        {
          name: "Life Line (Vitality)", nameHi: "जीवन रेखा (आयु व प्राणशक्ति)", pct: lifePct,
          observationEn: lifePct >= 75 ? "Deep, curving generously around a well-padded Venus mount with minimal breaks." : "Steady arc with mild horizontal cross-lines near early-mid section.",
          observationHi: lifePct >= 75 ? "गहरी, सुडौल और शुक्र पर्वत को अच्छे से घेरती हुई स्पष्ट जीवन रेखा।" : "संतुलित घुमाव, प्रारंभिक-मध्य भाग में कुछ हल्की आड़ी चिंता रेखाएँ।",
          meaningEn: "Reflects core physical resilience, immunity, recovery speed, and domestic rootedness.",
          meaningHi: "शारीरिक ऊर्जा, रोग प्रतिरोधक क्षमता, स्वास्थ्य सुधार गति और पारिवारिक स्थिरता का संकेत।"
        },
        {
          name: "Head Line (Intellect & Focus)", nameHi: "मस्तिष्क रेखा (बुद्धि व निर्णय)", pct: headPct,
          observationEn: headPct >= 75 ? "Long, clean sweep with gentle creative dip toward upper Moon mount." : "Moderate straight path favoring practical problem-solving.",
          observationHi: headPct >= 75 ? "लंबी, स्पष्ट रेखा जो ऊपरी चंद्र पर्वत की ओर हल्का रचनात्मक झुकाव रखती है।" : "मध्यम व सीधी रेखा जो व्यावहारिक निर्णय क्षमता दर्शाती है।",
          meaningEn: "Governs analytical stamina, strategic memory, risk appetite, and career planning.",
          meaningHi: "विश्लेषणात्मक क्षमता, स्मरण शक्ति, जोखिम लेने की समझ और करियर योजना का नियंत्रण।"
        },
        {
          name: "Heart Line (Emotion & Bond)", nameHi: "हृदय रेखा (प्रेम व भावना)", pct: heartPct,
          observationEn: heartPct >= 72 ? "Clear arc rising smoothly between Saturn and Jupiter mounts." : "Steady curve ending below Saturn with guarded emotional tone.",
          observationHi: heartPct >= 72 ? "शनि और गुरु पर्वत के मध्य तक सुंदर व स्पष्ट झुकाव।" : "शनि के नीचे स्थिर समाप्ति, भावनात्मक रूप से संयत स्वभाव।",
          meaningEn: "Shows loyalty, empathy, expectation patterns in marriage, and cardiovascular rhythm.",
          meaningHi: "निष्ठा, संवेदना, दांपत्य अपेक्षाएँ और हृदय-मानसिक संतुलन को दर्शाती है।"
        },
        {
          name: "Fate Line (Career & Duty)", nameHi: "भाग्य रेखा (कर्म व करियर)", pct: fatePct,
          observationEn: fatePct >= 70 ? "Steady vertical ascent rising from lower plain toward Saturn mount with clear continuity." : "Shows a career shift mark around mid-plain indicating self-reinvention.",
          observationHi: fatePct >= 70 ? "निचले भाग से शनि पर्वत तक स्पष्ट व निरंतर ऊपर जाती हुई भाग्य रेखा।" : "मध्य भाग में दिशा परिवर्तन का चिह्न, जो करियर में नए मोड़ का संकेत है।",
          meaningEn: "Tracks professional momentum, duty fulfillment, income reliability, and timing of rises.",
          meaningHi: "पेशेवर गति, कर्तव्य निर्वहन, आय स्थिरता और जीवन में उन्नति के समय का सूचक।"
        },
        {
          name: "Sun Line (Fame & Recognition)", nameHi: "सूर्य रेखा (यश व प्रतिष्ठा)", pct: sunPct,
          observationEn: sunPct >= 68 ? "Distinct vertical ray below the ring finger boosting visibility." : "Subtle developing line beneath Apollo mount strengthened by disciplined effort.",
          observationHi: sunPct >= 68 ? "अनामिका के नीचे स्पष्ट खड़ी सूर्य रेखा जो सम्मान बढ़ाती है।" : "सूर्य पर्वत पर सूक्ष्म रेखा जो निरंतर प्रयास से प्रबल होती है।",
          meaningEn: "Signals social respect, brand credibility, creative fulfillment, and support from seniors.",
          meaningHi: "सामाजिक सम्मान, प्रतिष्ठा, रचनात्मक सफलता और वरिष्ठों के सहयोग का प्रतीक।"
        },
        {
          name: "Mercury Line (Health & Trade)", nameHi: "बुध / स्वास्थ्य रेखा (व्यापार व संवाद)", pct: mercPct,
          observationEn: mercPct >= 68 ? "Clean slender line aiming toward Mercury mount reinforcing the Money Triangle." : "Light broken segments reminding focus on gut rhythm and financial documentation.",
          observationHi: mercPct >= 68 ? "स्पष्ट पतली रेखा जो बुध पर्वत की ओर बढ़कर धन त्रिभुज को मजबूत करती है।" : "हल्के खंडित अंश — पाचन संतुलन और वित्तीय दस्तावेज़ों में सावधानी की सलाह।",
          meaningEn: "Connects speech, negotiation skill, cash-flow velocity, and nervous-system harmony.",
          meaningHi: "वाक्पटुता, संवाद, नकदी प्रवाह, व्यापारिक समझ और तंत्रिका तंत्र के संतुलन से जुड़ी है।"
        }
      ],
      additionalLines: [
        {
          name: "Travel Lines", nameHi: "यात्रा रेखाएँ", pct: pct(46, 46),
          observationEn: "2–3 fine horizontal lines on outer Moon percussion edge.",
          observationHi: "चंद्र पर्वत के बाहरी किनारे पर 2–3 सूक्ष्म आड़ी रेखाएँ।",
          meaningEn: "Indicates fruitful long-distance journeys, interstate relocation, or overseas business ties.",
          meaningHi: "लाभदायक लंबी यात्राओं, स्थान परिवर्तन या विदेशी/अंतरराज्यीय संपर्कों का संकेत।"
        },
        {
          name: "Intuition Line", nameHi: "अंतर्ज्ञान रेखा", pct: pct(44, 46),
          observationEn: "Faint curved arc along lower Moon-to-Mercury contour.",
          observationHi: "चंद्र से बुध की ओर हल्की अर्धचंद्राकार सूक्ष्म रेखा।",
          meaningEn: "Heightens gut instinct, foresight in people reading, and spiritual receptivity.",
          meaningHi: "पूर्वानुमान क्षमता, लोगों को समझने की शक्ति और आध्यात्मिक संवेदनशीलता।"
        },
        {
          name: "Mars / Guardian Line", nameHi: "मंगल / रक्षा रेखा", pct: pct(52, 42),
          observationEn: "Short inner parallel support running alongside the Life Line.",
          observationHi: "जीवन रेखा के समानांतर चलती सहायक मंगल/रक्षा रेखा।",
          meaningEn: "Acts as an energetic shield during stress, setbacks, and recovery periods.",
          meaningHi: "कठिन समय, तनाव और स्वास्थ्य सुधार के दौरान सुरक्षा कवच का कार्य करती है।"
        },
        {
          name: "Girdle of Venus", nameHi: "शुक्र वलय", pct: pct(40, 44),
          observationEn: "Partial broken arc between index/middle and ring/little fingers.",
          observationHi: "तर्जनी-मध्यमा व अनामिका-कनिष्ठिका के बीच आंशिक वलय।",
          meaningEn: "Adds artistic sensitivity and passion; channel energy through routine & meditation.",
          meaningHi: "कलात्मक संवेदनशीलता और रचनात्मक जोश; ध्यान व दिनचर्या से संतुलित रखें।"
        },
        {
          name: "Rahu / Stress Lines", nameHi: "राहु / चिंता रेखाएँ", pct: pct(35, 42),
          observationEn: "Fine diagonal cross-threads near the lower thumb plain.",
          observationHi: "अंगूठे के निचले भाग से निकलती हल्की आड़ी रेखाएँ।",
          meaningEn: "Marks temporary domestic worries or hurried decisions — calm significantly with regular Jaap.",
          meaningHi: "अल्पकालिक पारिवारिक चिंता या जल्दबाज़ी का संकेत — नियमित जाप से शीघ्र शांत।"
        }
      ],
      mounts: [
        { name: "Jupiter (Guru)", nameHi: "गुरु पर्वत", pct: jupPct, observationEn: "Balanced elevation beneath index finger.", observationHi: "तर्जनी के नीचे संतुलित उभार।", meaningEn: "Wisdom, ethics, teaching & leadership grace.", meaningHi: "ज्ञान, नैतिकता, शिक्षा व नेतृत्व क्षमता।" },
        { name: "Saturn (Shani)", nameHi: "शनि पर्वत", pct: satPct, observationEn: "Evenly firm below middle finger.", observationHi: "मध्यमा के नीचे स्थिर व समतल क्षेत्र।", meaningEn: "Discipline, patience, karma & long-term wealth.", meaningHi: "अनुशासन, धैर्य, कर्मफल व दीर्घकालिक स्थिरता।" },
        { name: "Apollo (Sun / Surya)", nameHi: "सूर्य पर्वत", pct: apolloPct, observationEn: "Clear sheen under ring finger.", observationHi: "अनामिका के नीचे स्पष्ट चमक।", meaningEn: "Recognition, vitality, confidence & authority.", meaningHi: "यश, आत्मविश्वास, प्रशासन व कलात्मक प्रतिभा।" },
        { name: "Mercury (Budh)", nameHi: "बुध पर्वत", pct: budhPct, observationEn: "Active pad beneath little finger.", observationHi: "कनिष्ठिका के नीचे सक्रिय उभार।", meaningEn: "Trade skill, speech, negotiation & quick wit.", meaningHi: "व्यापार, वाणी, संवाद व तीव्र बुद्धि।" },
        { name: "Upper Mars", nameHi: "ऊपरी मंगल", pct: uMarsPct, observationEn: "Steady firm edge under Mercury.", observationHi: "बुध के नीचे सुदृढ़ किनारा।", meaningEn: "Mental courage, endurance & composure.", meaningHi: "मानसिक साहस, सहनशक्ति व धैर्य।" },
        { name: "Lower Mars", nameHi: "निचला मंगल", pct: lMarsPct, observationEn: "Warm toned area near thumb base.", observationHi: "अंगूठे के पास ऊर्जावान क्षेत्र।", meaningEn: "Initiative, action drive & stamina.", meaningHi: "पहल शक्ति, कार्य-ऊर्जा व जुझारूपन।" },
        { name: "Venus (Shukra)", nameHi: "शुक्र पर्वत", pct: venusPct, observationEn: "Full, cushioned base around thumb.", observationHi: "अंगूठे के चारों ओर सुपुष्ट व कोमल उभार।", meaningEn: "Harmony, comfort, vitality & family warmth.", meaningHi: "प्रेम, सुख-सुविधा, सौंदर्य व पारिवारिक स्नेह।" },
        { name: "Moon (Chandra)", nameHi: "चंद्र पर्वत", pct: moonPct, observationEn: "Gentle contour opposite Venus.", observationHi: "शुक्र के सामने संतुलित उभार।", meaningEn: "Imagination, travel, intuition & emotional depth.", meaningHi: "कल्पनाशक्ति, यात्रा, अंतर्ज्ञान व मानसिक शांति।" },
        { name: "Rahu / Ketu Plain", nameHi: "राहु-केतु क्षेत्र", pct: rahuPct, observationEn: "Center plain & wrist base junction.", observationHi: "हथेली का मध्य भाग व मणिबंध आधार।", meaningEn: "Sudden breakthroughs, hidden reserves & karmic tests.", meaningHi: "अचानक अवसर, गुप्त क्षमता व कर्म परीक्षाएँ।" }
      ],
      marriageLines: {
        lineCountNoteEn: marCount === 1
          ? "1 primary clear horizontal Vivah Rekha visible on Mercury edge below little finger."
          : "1 deeper primary Vivah Rekha paired with 1 lighter early-affection line on Mercury edge.",
        lineCountNoteHi: marCount === 1
          ? "कनिष्ठिका के नीचे बुध किनारे पर 1 स्पष्ट व मुख्य विवाह रेखा दिखती है।"
          : "बुध किनारे पर 1 गहरी मुख्य विवाह रेखा और 1 हल्की पूर्व-परिचय रेखा दिखती है।",
        timingEstimateEn: `Estimated active union window around age ${marriageAge} based on relative height between Heart Line and little finger base.`,
        timingEstimateHi: `हृदय रेखा व कनिष्ठिका के आधार की दूरी के अनुसार संभावित अनुकूल समय लगभग ${marriageAge} आयु के बीच।`,
        qualityAndHarmonyEn: "Balanced straight trajectory without deep downward drooping suggests supportive companionship and mutual respect after open communication.",
        qualityAndHarmonyHi: "सीधी व संतुलित दिशा आपसी सम्मान, सहयोग और स्पष्ट संवाद से मधुर दांपत्य जीवन दर्शाती है।"
      },
      childrenLines: {
        countAndVisibilityEn: `Up to ${childCount} faint vertical Santan Rekha indications above the union line (note: fine vertical lines require close-up daylight photo; never read as exact fixed count or gender).`,
        countAndVisibilityHi: `विवाह रेखा के ऊपर लगभग ${childCount} सूक्ष्म खड़ी संतान रेखाओं के संकेत (नोट: ये रेखाएँ बहुत बारीक होती हैं और इन्हें निश्चित संख्या या लिंग का दावा न मानें)।`,
        vitalityAndBondEn: "Well-supported Venus base and clear Jupiter mount point toward caring parenting, pride in children's education, and strong family continuity.",
        vitalityAndBondHi: "सुदृढ़ शुक्र व स्पष्ट गुरु पर्वत बच्चों के प्रति स्नेह, शिक्षा में प्रगति और मधुर पारिवारिक संबंध दर्शाते हैं।"
      },
      braceletLines: {
        visibleRingsNoteEn: `${ringCount} wrist bracelet (Manibandh / Rascette) ring signatures assessed. Crop wrists fully inside frame for exact break/chain inspection.`,
        visibleRingsNoteHi: `कलाई पर ${ringCount} मणिबंध रेखाओं (Bracelet Rings) का आकलन किया गया है। सटीक जाँच हेतु पूरी कलाई फ़ोटो में स्पष्ट रखें।`,
        firstRingHealthEn: "1st Ring (Health & Vitality): Steady continuous flow supporting stamina, recovery, and reproductive vitality.",
        firstRingHealthHi: "प्रथम मणिबंध (स्वास्थ्य व ऊर्जा): सुदृढ़ और निरंतर प्रवाह, शारीरिक क्षमता व रोग-प्रतिरोध में सहायक।",
        secondRingWealthEn: "2nd Ring (Wealth & Stability): Balanced depth indicating gradual asset creation, home comfort, and dependable cash flow.",
        secondRingWealthHi: "द्वितीय मणिबंध (धन व समृद्धि): क्रमिक संपत्ति निर्माण, गृह सुख और स्थिर आय प्रवाह का संकेत।",
        thirdRingFameEn: "3rd Ring (Fame & Influence): Clean line supporting public goodwill, respected reputation, and network reach.",
        thirdRingFameHi: "तृतीय मणिबंध (यश व प्रभाव): सामाजिक सम्मान, विश्वसनीय प्रतिष्ठा और प्रभावी संपर्क क्षेत्र।",
        fourthRingBlessingEn: ringCount >= 4 ? "4th Ring (Rare Blessing): Auspicious extra longevity, spiritual protection, and generational grace." : "",
        fourthRingBlessingHi: ringCount >= 4 ? "चतुर्थ मणिबंध (विशेष कृपा): दीर्घायु, आध्यात्मिक सुरक्षा और कुल-कल्याण का दुर्लभ शुभ संकेत।" : ""
      },
      lalKitab: {
        overviewEn: "Per traditional Lal Kitab Hastarekha, the palm acts as a living Kundli: mounts represent planetary houses (Khane 1–12), cross-threads reveal temporary blockages, and gentle Upay harmonize the chart without fear.",
        overviewHi: "पारंपरिक लाल किताब हस्तरेखा के अनुसार हथेली स्वयं जीवित कुंडली है: पर्वत ग्रहों के पक्के खाने (1–12) दर्शाते हैं और सरल सात्विक उपाय बिना किसी भय के ग्रहों को अनुकूल बनाते हैं।",
        houseHighlightsEn: [
          `Jupiter Mount (Khana 2, 5, 9 · ${jupPct}%): Strong wisdom, family blessing & wealth retention base.`,
          `Saturn Mount (Khana 8, 10, 11 · ${satPct}%): Disciplined effort converts steadily into lasting career status.`,
          `Sun / Apollo Mount (Khana 1, 5 · ${sunPct}%): Self-esteem, father/mentor grace & authority recognition.`,
          `Mercury Mount (Khana 7, 12 · ${budhPct}%): Speech precision, smart trade & clear accounting lift gains.`,
          `Venus & Moon (Khana 4 & 7 · ${venusPct}%/${moonPct}%): Domestic comfort & peace rise when emotional rest is respected.`,
          `Rahu Plain & Ketu Wrist (Khana 12/Plain · ${rahuPct}%): Center plain clarifies with consistent morning routine & charity.`
        ],
        houseHighlightsHi: [
          `गुरु पर्वत (खाना 2, 5, 9 · ${jupPct}%): ज्ञान, पारिवारिक आशीर्वाद व धन संचय की मज़बूत नींव।`,
          `शनि पर्वत (खाना 8, 10, 11 · ${satPct}%): अनुशासित मेहनत से स्थायी करियर और लाभ प्राप्ति।`,
          `सूर्य पर्वत (खाना 1, 5 · ${sunPct}%): आत्मसम्मान, पिता/गुरु कृपा और शासन-मान्यता।`,
          `बुध पर्वत (खाना 7, 12 · ${budhPct}%): स्पष्ट वाणी, व्यापारिक सूझबूझ व सही हिसाब-किताब से वृद्धि।`,
          `शुक्र व चंद्र (खाना 4 व 7 · ${venusPct}%/${moonPct}%): मानसिक शांति व गृह सुख संतुलन से बढ़ते हैं।`,
          `राहु मध्य व केतु मणिबंध (${rahuPct}%): नियमित सुबह की दिनचर्या व दान से मध्य क्षेत्र स्वच्छ होता है।`
        ],
        karmicRinEn: "Mild diagonal Rahu threads suggest minor ancestral/social duty obligations (Pitru/Matru care). Fulfill with humility, elder respect, and simple service rather than expensive rituals.",
        karmicRinHi: "हल्की राहु रेखाएँ सामान्य पितृ/सामाजिक कर्तव्य (बड़ों का सम्मान व सेवा) की ओर संकेत करती हैं — किसी महँगे कर्मकांड के बजाय विनम्रता और सेवा से शुभ फल मिलता है।",
        remediesEn: [
          "Keep a small clean silver square or copper coin safely in your wallet (Moon/Mars balance).",
          "Offer fresh morning water to the Sun in a copper vessel and bow to elders before starting key work.",
          "Apply a tiny saffron/turmeric tilak on forehead/throat on Thursdays to energize Guru (Khana 2-5-9).",
          "Feed birds or stray dogs quietly on Saturdays/Wednesdays (Ketu & Budh harmony).",
          "Keep nails trimmed, palms clean, and avoid harsh speech before evening lamp lighting."
        ],
        remediesHi: [
          "पर्स या जेब में एक साफ़ छोटा चाँदी का चौकोर टुकड़ा या ताँबे का सिक्का रखें (चंद्र-मंगल संतुलन)।",
          "प्रातः ताँबे के लोटे से सूर्य देव को जल चढ़ाएँ और महत्वपूर्ण कार्य से पहले बड़ों का आशीर्वाद लें।",
          "गुरुवार को माथे या कंठ पर हल्का केसर/हल्दी तिलक लगाएँ (गुरु · खाना 2-5-9)।",
          "बुधवार/शनिवार को शांत मन से पक्षियों या कुत्ते को भोजन कराएँ (बुध-केतु शुद्धि)।",
          "नाखून स्वच्छ रखें, हाथ धोकर संध्या दीप प्रज्वलित करें और कटु वचनों से बचें।"
        ]
      },
      specialMarksEn: [
        "Money Triangle (Wealth retention potential via Fate + Head + Mercury)",
        "Protective parallel line near Life Line (Guardian energy)",
        "Upward offshoots from Life Line (Milestone growth bursts)",
        "Fine ring of discipline under Saturn finger"
      ],
      specialMarksHi: [
        "धन त्रिभुज संकेत (भाग्य + मस्तिष्क + बुध से धन संचय योग)",
        "जीवन रेखा के समीप सहायक रक्षा रेखा",
        "जीवन रेखा से ऊपर उठती उन्नति शाखाएँ",
        "शनि उँगली के नीचे अनुशासन रेखा"
      ],
      careerAndWealthEn: `Strongest momentum emerges when ${rec === "BUSINESS" ? "independent ownership and direct client relationships" : (rec === "JOB" ? "structured progression and senior trust" : "a stable base combines with an independent project")} are prioritized. Maintain written budgets and avoid impulsive Tuesday/Saturday commitments.`,
      careerAndWealthHi: `जब ${rec === "BUSINESS" ? "स्वतंत्र स्वामित्व व सीधे ग्राहक संबंधों" : (rec === "JOB" ? "व्यवस्थित प्रगति व वरिष्ठ विश्वास" : "स्थिर आधार के साथ स्वतंत्र परियोजना")} पर ध्यान दिया जाए तो श्रेष्ठ लाभ मिलता है। लिखित बजट रखें और आवेग में निर्णय न लें।`,
      relationshipsAndFamilyEn: "Heart Line depth and cushioned Venus Mount indicate loyal attachment and warmth. Clear expectations, patience during stress cycles, and shared family prayer protect harmony.",
      relationshipsAndFamilyHi: "गहरी हृदय रेखा और सुपुष्ट शुक्र पर्वत निष्ठा व स्नेह दर्शाते हैं। स्पष्ट संवाद, तनाव में धैर्य और सामूहिक प्रार्थना पारिवारिक समरसता बढ़ाती है।",
      healthAndVitalityEn: "Core vitality stays resilient. Protect sleep rhythm, stay well-hydrated, keep digestive routine light after sunset, and practice brisk morning walks plus 10 minutes of breathwork.",
      healthAndVitalityHi: "मूल जीवनशक्ति अच्छी है। नींद की नियमितता, पर्याप्त जल, सूर्यास्त के बाद हल्का भोजन, प्रातः तेज़ सैर और 10 मिनट प्राणायाम से ऊर्जा उत्तम रहेगी।",
      timingMilestonesEn: "Ages 21–28: Skill-building, early shifts & foundation · Ages 29–35: Career identity & key responsibility rise · Ages 36–45: Peak wealth consolidation & property stability · Ages 46–60+: Leadership, mentorship & steady authority.",
      timingMilestonesHi: "आयु 21–28: कौशल निर्माण व शुरुआती बदलाव · आयु 29–35: करियर पहचान व मुख्य ज़िम्मेदारियाँ · आयु 36–45: धन सुदृढ़ीकरण व संपत्ति स्थिरता · आयु 46–60+: नेतृत्व, मार्गदर्शन व स्थायी प्रतिष्ठा।",
      remediesEn: [
        "Practice Daily 2× 108 Jaap on the 18 Hand Points (9:00 AM & 7:00 PM) — activates wrist Manibandh points 16–18.",
        "Wear a clean copper kada (avoiding harsh chemicals) and keep hands moisturized and tidy.",
        "Pair this Palmistry report with your KP Kundli & 16-Zone Vastu Audit inside Triangle of Life for complete alignment."
      ],
      remediesHi: [
        "प्रतिदिन 2× 108 हस्त-जाप (18 बिंदुओं पर, सुबह 9 व शाम 7 बजे) करें — इससे मणिबंध बिंदु 16–18 सक्रिय होते हैं।",
        "साफ़ ताँबे का कड़ा पहनें और हाथों की स्वच्छता बनाए रखें।",
        "पूर्ण संतुलन हेतु इस हस्तरेखा रिपोर्ट को अपनी केपी कुंडली व 16-ज़ोन वास्तु ऑडिट से जोड़ें।"
      ],
      englishSummary: `${fullName} shows a ${rec === "BUSINESS" ? "strong entrepreneurial" : (rec === "JOB" ? "strong structured career" : "balanced hybrid")} palm signature (${businessScore}% Business / ${jobScore}% Job), solid Life Line (${lifePct}%), and clear Lal Kitab House 2-5-9-10-11 support when daily discipline and simple Satvik Upay are followed.`,
      hindiSummary: `${fullName} की हथेली ${rec === "BUSINESS" ? "स्वतंत्र व्यापारिक" : (rec === "JOB" ? "संगठित नौकरी" : "संतुलित दोहरे")} योग (${businessScore}% व्यापार / ${jobScore}% नौकरी), सुदृढ़ जीवन रेखा (${lifePct}%) तथा नियमित दिनचर्या व सरल लाल किताब उपायों से श्रेष्ठ उन्नति दर्शाती है।`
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
        srNo: opts.srNo || "",
        baseSrNo: opts.baseSrNo || 0,
        reservedSlots: Array.isArray(opts.reservedSlots) ? opts.reservedSlots : [],
        filledSlots: Array.isArray(opts.filledSlots) ? opts.filledSlots : [],
        pendingSlots: Array.isArray(opts.pendingSlots) ? opts.pendingSlots : [],
        registryCode: opts.registryCode || "",
        clock24hStartMillis: opts.clock24hStartMillis || 0,
        ticketNumber: opts.ticketNumber || "",
        clientType: opts.clientType || "NEW",
        packageMode: opts.packageMode || "INDIVIDUAL",
        kundliCount: Number.isFinite(opts.kundliCount) ? opts.kundliCount : 1,
        vastuCount: Number.isFinite(opts.vastuCount) ? opts.vastuCount : 0,
        totalPackages: Number.isFinite(opts.totalPackages) ? opts.totalPackages : 1,
        leadStage: opts.leadStage || (opts.confirmed === false ? (opts.paymentConfirmed === false ? "FRESHER" : "WAITING_PAID") : "CONFIRMED"),
        status: opts.status || (opts.confirmed === false ? (opts.paymentConfirmed === false ? "FRESHER" : "WAITING_PAID") : "CONFIRMED"),
        discoverySourceLabel: opts.discoverySourceLabel || "Direct / Self",
        refName: opts.refName || opts.referrerName || "SELF",
        refPhone: opts.refPhone || "SELF",
        phoneVerified: opts.phoneVerified !== false,
        testimonyBenefits: Array.isArray(opts.testimonyBenefits) ? opts.testimonyBenefits : [],
        paidAmountInr: Number.isFinite(opts.paidAmountInr) ? opts.paidAmountInr : (opts.paymentConfirmed === false ? 0 : pkg.price),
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

    // 4. Fill remaining 32 entries to EXACTLY 100 across EVERY pipeline DB tab!
    // Current count: 7+32+1 (40) + 5+12 (17) + 5+6 (11) = 68 entries -> add 32 more!
    const newRegistryDb = [];
    const repeatSameRecordsDb = [];
    const repeatConfirmedDb = [];
    const repeatChangesDb = { added: [], deleted: [], repeated: [] };
    const repeatPaidDb = [];
    const repeatRemedyWaitingDb = [];
    const editRequestedDb = [];
    const suvicharJaapDb = [];
    const masterRecordsDb = [];
    const myStrategiesDb = [];

    // 4a. Freshers (6 entries -> SOL-... tickets, awaiting payment)
    for (let k = 0; k < 6; k++) {
      const tNo = `SOL-201${k + 1}`;
      const nm = `Fresher ${REF_NAMES[k % REF_NAMES.length]}`;
      const em = `fresher${k + 1}@example.com`;
      const ph = `98220010${String(10 + k)}`;
      const pkg = SOLUTION_PACKAGES[k % 5];
      const frEntry = pushEntry({
        name: nm, email: em, phone: ph, pkgId: pkg.id,
        ticketNumber: tNo, clientType: "NEW", leadStage: "FRESHER", status: "FRESHER",
        discoverySourceLabel: k % 3 === 0 ? "Online Advertisement" : (k % 3 === 1 ? "Podcast / YouTube" : "Direct / Self"),
        refName: k % 3 === 2 ? "SELF" : "Bhuvnesh Gupta", refPhone: k % 3 === 2 ? "SELF" : "9876543210",
        paymentConfirmed: false, confirmed: false, pendingRef: "", regAt: now - (k + 1) * HOUR_MS * 3
      });
      tickets.push({
        id: `TKT-FR-${k + 1}`, ticketNumber: tNo, linkedEntryId: frEntry.id, clientType: "NEW", personName: nm, clientEmail: em,
        groupId: groupIdFromEmail(em), category: k % 2 === 0 ? "Astrology" : "Vastu",
        phone: ph, enteredUpiRef: "", expectedAmountInr: pkg.price, receivedAmountInr: 0,
        isJointPayment: false, isPublicSolutionTicket: true,
        discoverySourceLabel: k % 3 === 0 ? "Online Advertisement" : (k % 3 === 1 ? "Podcast / YouTube" : "Direct / Self"),
        status: "FRESHER", note: "Fresh website enquiry awaiting payment confirmation",
        createdAtMillis: now - (k + 1) * HOUR_MS * 3
      });
    }

    // 4b. New Paid / Waiting List Paid (6 entries -> UTR submitted, awaiting confirmation)
    for (let k = 0; k < 6; k++) {
      const tNo = `SOL-202${k + 1}`;
      const nm = `WaitingPaid ${REF_NAMES[(k + 6) % REF_NAMES.length]}`;
      const em = `newpaid${k + 1}@example.com`;
      const ph = `98220020${String(10 + k)}`;
      const pkg = SOLUTION_PACKAGES[(k + 1) % 5];
      const wpEntry = pushEntry({
        name: nm, email: em, phone: ph, pkgId: pkg.id,
        ticketNumber: tNo, clientType: "NEW", leadStage: "WAITING_PAID", status: "WAITING_PAID",
        paymentConfirmed: true, confirmed: false, utr: `UPINEWPAID${200 + k}`,
        regAt: now - (k + 2) * HOUR_MS * 4
      });
      tickets.push({
        id: `TKT-WP-${k + 1}`, ticketNumber: tNo, linkedEntryId: wpEntry.id, clientType: "NEW", personName: nm, clientEmail: em,
        groupId: groupIdFromEmail(em), category: k % 2 === 0 ? "Astrology" : "Vastu",
        phone: ph, enteredUpiRef: `UPINEWPAID${200 + k}`, expectedAmountInr: pkg.price, receivedAmountInr: pkg.price,
        isJointPayment: false, isPublicSolutionTicket: true, status: "WAITING_PAID",
        note: "UTR submitted — confirm payment to issue REG code & enable Register Yourself",
        createdAtMillis: now - (k + 2) * HOUR_MS * 4
      });
    }

    // 4c. New Registry DB (5 entries -> REG-XXXXXX + 24h clock + Sr. No. slots 101a..101e -> 102..105!)
    const regSpecs = [
      { name: "Suresh Family Group", base: 101, total: 5, k: 3, v: 2, pkg: "three_months", filled: 2, mode: "FAMILY", code: "REG-410101" },
      { name: "Pooja & Arjun Home", base: 102, total: 3, k: 2, v: 1, pkg: "six_months", filled: 1, mode: "FAMILY", code: "REG-410102" },
      { name: "Vikramaditya Rao", base: 103, total: 1, k: 1, v: 0, pkg: "one_month", filled: 0, mode: "INDIVIDUAL", code: "REG-410103" },
      { name: "Neha Kulkarni", base: 104, total: 2, k: 1, v: 1, pkg: "three_months", filled: 1, mode: "FAMILY", code: "REG-410104" },
      { name: "Harjeet Singh Gill", base: 105, total: 1, k: 0, v: 1, pkg: "one_year", filled: 0, mode: "INDIVIDUAL", code: "REG-410105" }
    ];
    regSpecs.forEach((rs, k) => {
      const slots = rs.total > 1 ? Array.from({ length: rs.total }, (_, i) => `${rs.base}${String.fromCharCode(97 + i)}`) : [String(rs.base)];
      const filled = slots.slice(0, rs.filled).map((sr, i) => ({ srNo: sr, kind: i < rs.k ? "KUNDLI" : "VASTU", name: `${rs.name} #${i + 1}`, atMillis: now - (i + 1) * HOUR_MS }));
      const pending = slots.slice(rs.filled);
      const pkg = SOLUTION_PACKAGES.find((p) => p.id === rs.pkg) || SOLUTION_PACKAGES[2];
      const em = `registry${k + 1}@example.com`;
      const ph = `98220030${String(10 + k)}`;
      const clockStart = now - (k * 2 + 1) * HOUR_MS;
      const e = pushEntry({
        name: rs.name, email: em, phone: ph, pkgId: rs.pkg, packageMode: rs.mode,
        srNo: slots.join(", "), baseSrNo: rs.base, reservedSlots: slots, filledSlots: filled, pendingSlots: pending,
        registryCode: rs.code, clock24hStartMillis: clockStart, ticketNumber: `SOL-203${k + 1}`,
        kundliCount: rs.k, vastuCount: rs.v, totalPackages: rs.total,
        leadStage: "NEW_REGISTRY", status: "NEW_REGISTRY",
        paymentConfirmed: true, confirmed: false, utr: `UPIREG${300 + k}`, paidAmountInr: pkg.price * rs.total,
        regAt: now - (k + 1) * 4 * HOUR_MS
      });
      newRegistryDb.push({
        id: `NREG-${k + 1}`, registryCode: rs.code, entryId: e.id, ticketNumber: e.ticketNumber,
        groupId: e.groupId, baseSrNo: rs.base, reservedSlots: slots, filledSlots: filled, pendingSlots: pending,
        personName: rs.name, phone: ph, linkedGmail: em, clock24hStartMillis: clockStart,
        packageTitle: pkg.title, packageTypeLabel: rs.k > 0 && rs.v > 0 ? "Kundli + Vastu" : (rs.v > 0 ? "Vastu" : "Kundli"),
        durationDays: pkg.durationDays, allFilled: pending.length === 0, status: "NEW_REGISTRY", createdAtMillis: e.registeredAtMillis
      });
    });

    // 4d. Repeat Registry — With No Changes (3 entries with Testimony & ticked benefits!)
    const repBenefits = [
      ["Increase positivity", "Improved family relations", "Mental peace & better sleep"],
      ["Job increment / promotion", "Business growth & cashflow"],
      ["Debt reduction", "Health recovery & vitality"]
    ];
    for (let k = 0; k < 3; k++) {
      const nm = ["Rajinder Sharma", "Deepika Bansal", "Anil Kumar Verma"][k];
      const em = `repeatsame${k + 1}@example.com`;
      const ph = `98220040${String(10 + k)}`;
      const pkg = SOLUTION_PACKAGES[k + 2];
      const sr = String(106 + k);
      const tNo = `REP-301${k + 1}`;
      const testi = ["Huge relief in business and family atmosphere!", "Got promotion within 2 months of remedies.", "Sleep and health noticeably improved."][k];
      const e = pushEntry({
        name: nm, email: em, phone: ph, pkgId: pkg.id, srNo: sr, reservedSlots: [sr],
        ticketNumber: tNo, clientType: "REPEAT",
        leadStage: k === 0 ? "REPEAT_CONFIRMED_PAYMENT" : "REPEAT_PAYMENT_TO_CONFIRM",
        status: k === 0 ? "REPEAT_CONFIRMED_PAYMENT" : "REPEAT_PAYMENT_TO_CONFIRM",
        testimony: testi, testimonyBenefits: repBenefits[k],
        paymentConfirmed: k === 0, confirmed: false, regAt: now - (k + 2) * DAY_MS
      });
      const rec = {
        id: `RSM-${k + 1}`, entryId: e.id, ticketNumber: tNo, groupId: e.groupId, srNo: sr,
        reservedSlots: [sr], personName: nm, phone: ph, packageTitle: pkg.title,
        kundliCount: 1, vastuCount: k % 2, durationDays: pkg.durationDays,
        amountInr: pkg.price * (1 + (k % 2)), testimony: testi, testimonyBenefits: repBenefits[k],
        status: e.status, memberRecords: [{ name: nm, kind: "KUNDLI" }], createdAtMillis: e.registeredAtMillis
      };
      repeatSameRecordsDb.push(rec);
      if (k === 0) repeatConfirmedDb.push({ ...rec });
      if (k > 0) {
        tickets.push({
          id: `TKT-REP-S${k}`, ticketNumber: tNo, linkedEntryId: e.id, clientType: "REPEAT",
          personName: nm, clientEmail: em, groupId: e.groupId, category: "Repeat · No Changes",
          phone: ph, enteredUpiRef: "", expectedAmountInr: rec.amountInr, receivedAmountInr: 0,
          isJointPayment: false, isPublicSolutionTicket: true, status: "REPEAT_PAYMENT_TO_CONFIRM",
          note: "Repeat client (same records) awaiting payment confirmation",
          createdAtMillis: e.registeredAtMillis
        });
      }
    }

    // 4e. Repeat Registry — With Changes (2 entries -> populates Added 101f/101g, Deleted 101c/101e, Repeated 101a/101b/101d!)
    const chgE1 = pushEntry({
      name: "Suresh Family (Repeat Changes)", email: "registry1@example.com", phone: "9822003010",
      pkgId: "three_months", packageMode: "FAMILY", srNo: "101a, 101b, 101d, 101f, 101g",
      baseSrNo: 101, reservedSlots: ["101a", "101b", "101d", "101f", "101g"],
      kundliCount: 4, vastuCount: 1, totalPackages: 5,
      ticketNumber: "REP-3021", clientType: "REPEAT",
      leadStage: "REPEAT_PAYMENT_TO_CONFIRM", status: "REPEAT_PAYMENT_TO_CONFIRM",
      testimony: "Family harmony improved — renewing 3 members and adding 2 new family charts.",
      testimonyBenefits: ["Improved family relations", "Increase positivity"],
      paymentConfirmed: false, confirmed: false, regAt: now - 1 * DAY_MS
    });
    tickets.push({
      id: "TKT-REP-C1", ticketNumber: "REP-3021", linkedEntryId: chgE1.id, clientType: "REPEAT",
      personName: chgE1.personName, clientEmail: chgE1.emailAddress, groupId: chgE1.groupId,
      category: "Repeat · With Changes", phone: chgE1.phoneNumber, enteredUpiRef: "",
      expectedAmountInr: 5000, receivedAmountInr: 0, isJointPayment: false, isPublicSolutionTicket: true,
      status: "REPEAT_PAYMENT_TO_CONFIRM", note: "Repeat family renewal with added 101f/101g & removed 101c/101e",
      createdAtMillis: chgE1.registeredAtMillis
    });
    const chgE2 = pushEntry({
      name: "Mehta Sons (Repeat Changes)", email: "repchange2@example.com", phone: "9822005012",
      pkgId: "six_months", packageMode: "FAMILY", srNo: "109a, 109c",
      baseSrNo: 109, reservedSlots: ["109a", "109c"],
      kundliCount: 1, vastuCount: 1, totalPackages: 2,
      ticketNumber: "REP-3022", clientType: "REPEAT",
      leadStage: "REPEAT_CONFIRMED_PAYMENT", status: "REPEAT_CONFIRMED_PAYMENT",
      testimony: "Shop Vastu brought steady walk-ins!", testimonyBenefits: ["Business growth & cashflow"],
      paymentConfirmed: true, confirmed: false, utr: "UPIREPCHG22", regAt: now - 2 * DAY_MS
    });
    repeatChangesDb.repeated.push(
      { srNo: "101a", personName: "Suresh Kumar", phone: "9822003010", groupId: chgE1.groupId, ticketNumber: "REP-3021", kind: "KUNDLI", packageTitle: "3 Months", durationDays: 84, status: "REPEATED" },
      { srNo: "101b", personName: "Kavita Devi", phone: "9822003010", groupId: chgE1.groupId, ticketNumber: "REP-3021", kind: "KUNDLI", packageTitle: "3 Months", durationDays: 84, status: "REPEATED" },
      { srNo: "101d", personName: "Suresh Home Vastu", phone: "9822003010", groupId: chgE1.groupId, ticketNumber: "REP-3021", kind: "VASTU", packageTitle: "3 Months", durationDays: 84, status: "REPEATED" },
      { srNo: "109a", personName: "Rakesh Mehta", phone: "9822005012", groupId: chgE2.groupId, ticketNumber: "REP-3022", kind: "KUNDLI", packageTitle: "6 Months", durationDays: 168, status: "REPEATED" }
    );
    repeatChangesDb.deleted.push(
      { srNo: "101c", personName: "Old Tenant Record", phone: "9822003010", groupId: chgE1.groupId, ticketNumber: "REP-3021", kind: "KUNDLI", packageTitle: "3 Months", durationDays: 84, status: "DELETED" },
      { srNo: "101e", personName: "Old Office Plot", phone: "9822003010", groupId: chgE1.groupId, ticketNumber: "REP-3021", kind: "VASTU", packageTitle: "3 Months", durationDays: 84, status: "DELETED" }
    );
    repeatChangesDb.added.push(
      { srNo: "101f", personName: "Aarav Kumar (New)", phone: "9822003010", groupId: chgE1.groupId, ticketNumber: "REP-3021", kind: "KUNDLI", packageTitle: "3 Months", durationDays: 84, status: "NEW_ADDED" },
      { srNo: "101g", personName: "Diya Kumar (New)", phone: "9822003010", groupId: chgE1.groupId, ticketNumber: "REP-3021", kind: "KUNDLI", packageTitle: "3 Months", durationDays: 84, status: "NEW_ADDED" },
      { srNo: "109c", personName: "Mehta Showroom Vastu (New)", phone: "9822005012", groupId: chgE2.groupId, ticketNumber: "REP-3022", kind: "VASTU", packageTitle: "6 Months", durationDays: 168, status: "NEW_ADDED" }
    );

    // 4f. Repeat Paid DB (2 entries -> payment confirmed, awaiting remaining slot fills)
    for (let k = 0; k < 2; k++) {
      const nm = ["Gaurav & Family (Repeat Paid)", "Sunita Arora (Repeat Paid)"][k];
      const em = `reppaid${k + 1}@example.com`;
      const ph = `98220060${String(10 + k)}`;
      const base = 110 + k;
      const slots = k === 0 ? [`${base}a`, `${base}b`] : [String(base)];
      const e = pushEntry({
        name: nm, email: em, phone: ph, pkgId: k === 0 ? "three_months" : "six_months",
        srNo: slots.join(", "), baseSrNo: base, reservedSlots: slots, pendingSlots: slots,
        registryCode: `REG-42020${k + 1}`, ticketNumber: `REP-303${k + 1}`, clientType: "REPEAT",
        leadStage: "REPEAT_PAID", status: "REPEAT_PAID",
        paymentConfirmed: true, confirmed: false, utr: `UPIREPPAID${k + 1}`,
        paidAmountInr: k === 0 ? 2000 : 1800, regAt: now - (k + 1) * 18 * HOUR_MS
      });
      repeatPaidDb.push({
        id: `RPD-SEED-${k + 1}`, entryId: e.id, registryCode: e.registryCode, ticketNumber: e.ticketNumber,
        groupId: e.groupId, baseSrNo: base, srNo: e.srNo, reservedSlots: slots, personName: nm, phone: ph,
        packageTitle: e.packageTitle, packageTypeLabel: k === 0 ? "Kundli + Vastu" : "Kundli",
        durationDays: e.durationDays, amountInr: e.paidAmountInr, createdAtMillis: e.registeredAtMillis
      });
    }

    // 4g. Repeat Remedy Waiting DB (2 entries -> all slots filled, ready to tick Start Remedy!)
    for (let k = 0; k < 2; k++) {
      const nm = ["Karanveer Gill (Waiting Remedy)", "Shalini Kapoor (Waiting Remedy)"][k];
      const em = `repwait${k + 1}@example.com`;
      const ph = `98220070${String(10 + k)}`;
      const base = 112 + k;
      const slots = k === 0 ? [`${base}a`, `${base}b`] : [String(base)];
      const filled = slots.map((sr, i) => ({ srNo: sr, kind: i === 0 ? "KUNDLI" : "VASTU", name: `${nm} #${i + 1}`, atMillis: now - HOUR_MS }));
      const e = pushEntry({
        name: nm, email: em, phone: ph, pkgId: k === 0 ? "one_year" : "three_months",
        srNo: slots.join(", "), baseSrNo: base, reservedSlots: slots, filledSlots: filled, pendingSlots: [],
        registryCode: `REG-43030${k + 1}`, ticketNumber: `REP-304${k + 1}`, clientType: "REPEAT",
        leadStage: "REPEAT_REMEDY_WAITING", status: "REPEAT_REMEDY_WAITING",
        paymentConfirmed: true, confirmed: false, utr: `UPIWAITREM${k + 1}`, regAt: now - (k + 1) * 10 * HOUR_MS
      });
      repeatRemedyWaitingDb.push({
        id: `RRW-SEED-${k + 1}`, entryId: e.id, ticketNumber: e.ticketNumber, groupId: e.groupId,
        srNo: e.srNo, personName: nm, phone: ph, packageTitle: e.packageTitle,
        packageTypeLabel: k === 0 ? "Kundli + Vastu" : "Kundli",
        durationDays: e.durationDays, filledSlots: filled,
        remedyStarted: false, remedyStartedAtMillis: 0, createdAtMillis: e.registeredAtMillis
      });
    }

    // 4h. Completed Duration — Not Repeated (6 entries -> expired & unrepeated!)
    for (let k = 0; k < 6; k++) {
      const pkg = k % 2 === 0 ? SOLUTION_PACKAGES[0] : SOLUTION_PACKAGES[1];
      const backDays = pkg.durationDays + 4 + k;
      pushEntry({
        name: `Completed ${REF_NAMES[(k + 25) % REF_NAMES.length]}`,
        email: `done${k + 1}@example.com`,
        srNo: String(114 + k),
        pkgId: pkg.id,
        regAt: now - backDays * DAY_MS,
        confAt: now - backDays * DAY_MS,
        reportsStopped: k >= 4
      });
    }

    // Edit Request Tickets DB (3 tickets: 2 OPEN, 1 APPROVED)
    editRequestedDb.push(
      { id: "EDREQ-1", ticketNumber: "EDT-101-4410", entryId: "SEED-081", srNo: "101a", requesterEmail: "registry1@example.com", requesterName: "Suresh Kumar", phone: "9822003010", reason: "Correct birth time from 09:30 AM to 09:12 AM for Sr. No. 101a.", status: "OPEN", ownerNote: "", createdAtMillis: now - 5 * HOUR_MS },
      { id: "EDREQ-2", ticketNumber: "EDT-102-4498", entryId: "SEED-083", srNo: "103", requesterEmail: "registry3@example.com", requesterName: "Vikramaditya Rao", phone: "9822003012", reason: "Spelling update in birth place: Hyderabad instead of Secunderabad.", status: "OPEN", ownerNote: "", createdAtMillis: now - 2 * HOUR_MS },
      { id: "EDREQ-3", ticketNumber: "EDT-103-4512", entryId: "SEED-002", srNo: "100", requesterEmail: bEmail, requesterName: "Bhuvnesh Gupta", phone: "9876543210", reason: "Updated main gate degree reading from 88° to 92° after compass calibration.", status: "APPROVED", ownerNote: "Verified & updated by Owner.", createdAtMillis: now - 2 * DAY_MS, resolvedAtMillis: now - DAY_MS }
    );

    // Daily Suvichar (9 AM) & Daily Jaap (9 AM / 7 PM) DB
    suvicharJaapDb.push(
      { ownerKey: bEmail, name: "Bhuvnesh Gupta", phone: "9876543210", email: bEmail, suvicharActive: true, suvicharDharma: "HINDU", suvicharTime: "09:00 AM", jaapActive: true, jaapReligion: "HINDU", jaapTimes: "09:00 AM & 07:00 PM", jaapTotalCounts: 2160, jaapLogs: [{ slot: "MORNING_9AM", count: 108, atMillis: now - 4 * HOUR_MS }, { slot: "EVENING_7PM", count: 108, atMillis: now - 16 * HOUR_MS }], pkgEndMillis: now + 345 * DAY_MS, updatedAtMillis: now - 4 * HOUR_MS },
      { ownerKey: rEmail, name: "Rajesh Malhotra", phone: "9815503344", email: rEmail, suvicharActive: true, suvicharDharma: "SIKH", suvicharTime: "09:00 AM", jaapActive: true, jaapReligion: "SIKH", jaapTimes: "09:00 AM & 07:00 PM", jaapTotalCounts: 1296, jaapLogs: [{ slot: "MORNING_9AM", count: 108, atMillis: now - 3 * HOUR_MS }], pkgEndMillis: now + 300 * DAY_MS, updatedAtMillis: now - 3 * HOUR_MS },
      { ownerKey: aEmail, name: "Anita Kapoor", phone: "9815501122", email: aEmail, suvicharActive: true, suvicharDharma: "ALL", suvicharTime: "09:00 AM", jaapActive: true, jaapReligion: "JAIN", jaapTimes: "09:00 AM & 07:00 PM", jaapTotalCounts: 864, jaapLogs: [{ slot: "EVENING_7PM", count: 108, atMillis: now - 18 * HOUR_MS }], pkgEndMillis: now + 120 * DAY_MS, updatedAtMillis: now - 18 * HOUR_MS },
      { ownerKey: "registry1@example.com", name: "Suresh Family Group", phone: "9822003010", email: "registry1@example.com", suvicharActive: true, suvicharDharma: "SECULAR", suvicharTime: "09:00 AM", jaapActive: false, jaapReligion: "HINDU", jaapTimes: "09:00 AM & 07:00 PM", jaapTotalCounts: 0, jaapLogs: [], pkgEndMillis: now + 80 * DAY_MS, updatedAtMillis: now - DAY_MS }
    );

    // Owner Unlimited Master Records DB (MAS-1001..1004 — all 4 sciences!)
    masterRecordsDb.push(
      { id: "MREC-1001", srNo: "MAS-1001", recordType: "KUNDLI", fullName: "Bhuvnesh Gupta", phone: "9876543210", dob: "1984-08-19", time: "09:30 AM", place: "Chandigarh, India", entryDegree: 90, gender: "Male", refName: "SELF", refPhone: "SELF", createdAtMillis: now - 6 * DAY_MS, updatedAtMillis: now - 6 * DAY_MS },
      { id: "MREC-1002", srNo: "MAS-1002", recordType: "VASTU", fullName: "Gupta Residence & Office", phone: "9876543210", dob: "1984-08-19", time: "09:30 AM", place: "Sector 17, Chandigarh", entryDegree: 92, gender: "Male", refName: "SELF", refPhone: "SELF", createdAtMillis: now - 5 * DAY_MS, updatedAtMillis: now - 5 * DAY_MS },
      { id: "MREC-1003", srNo: "MAS-1003", recordType: "PALMISTRY", fullName: "Rajesh Malhotra", phone: "9815503344", dob: "1979-11-04", time: "07:15 AM", place: "Ludhiana, Punjab", entryDegree: 18, gender: "Male", refName: "Bhuvnesh Gupta", refPhone: "9876543210", createdAtMillis: now - 4 * DAY_MS, updatedAtMillis: now - 4 * DAY_MS },
      { id: "MREC-1004", srNo: "MAS-1004", recordType: "NUMEROLOGY", fullName: "Anita Kapoor", phone: "9815501122", dob: "1988-03-27", time: "10:45 AM", place: "Jalandhar, Punjab", entryDegree: 270, gender: "Female", refName: "Bhuvnesh Gupta", refPhone: "9876543210", createdAtMillis: now - 3 * DAY_MS, updatedAtMillis: now - 3 * DAY_MS }
    );

    // Pre-seeded My Strategy Deployed DB (STR-1001..1004 — 1 deployed example for EACH of Kundli, Vastu, Palmistry, Numerology!)
    myStrategiesDb.push(
      {
        id: "STR-SEED-1001", srNo: "STR-1001", recordType: "KUNDLI",
        sourceId: "MREC-1001", sourceSrNo: "MAS-1001", sourceLabel: "Bhuvnesh Gupta (MAS-1001)",
        fullName: "Bhuvnesh Gupta", phone: "9876543210", dob: "1984-08-19", time: "09:30 AM", place: "Chandigarh, India", gender: "Male", entryDegree: 90,
        chartBasis: "KP New Ayanamsha (Krishnamurti Paddhati — Placidus Cusps)",
        referenceBook: "KP Reader Vol. I–VI + BPHS (Brihat Parashara Hora Shastra) + Lal Kitab 1952",
        predictionCommand: "Cross-check 2/6/10/11 cuspal sub-lords for business expansion windows and 7/11 for partnership stability over the next 24 months.",
        remediesCommand: "Prioritize non-gemstone Karma Alignment: 108 Naam Jaap at 9 AM/7 PM, Jupiter-Saturn Lal Kitab charity on Thursdays/Saturdays, and debt-release fasting.",
        createdAtMillis: now - 2 * DAY_MS
      },
      {
        id: "STR-SEED-1002", srNo: "STR-1002", recordType: "VASTU",
        sourceId: "MREC-1002", sourceSrNo: "MAS-1002", sourceLabel: "Gupta Residence & Office (MAS-1002)",
        fullName: "Gupta Residence & Office", phone: "9876543210", dob: "1984-08-19", time: "09:30 AM", place: "Sector 17, Chandigarh", gender: "Male", entryDegree: 92,
        chartBasis: "MahaVastu 16-Zone + 32 Entrance Pada Grid (True North)",
        referenceBook: "Mayamata + Samarangana Sutradhara + Vishwakarma Prakash",
        predictionCommand: "Evaluate E3/E4 main gate impact on social connectivity & government gains; flag toilet/burner clashes in NE, SE & SW zones.",
        remediesCommand: "Use zero-demolition brass/copper strips, color-tape elemental balancing, and shift cashbox to North (Kuber) zone.",
        createdAtMillis: now - 36 * HOUR_MS
      },
      {
        id: "STR-SEED-1003", srNo: "STR-1003", recordType: "PALMISTRY",
        sourceId: "MREC-1003", sourceSrNo: "MAS-1003", sourceLabel: "Rajesh Malhotra (MAS-1003)",
        fullName: "Rajesh Malhotra", phone: "9815503344", dob: "1979-11-04", time: "07:15 AM", place: "Ludhiana, Punjab", gender: "Male", entryDegree: 18,
        chartBasis: "Lal Kitab Hasta Rekha + Active/Passive Hand Planetary Mapping",
        referenceBook: "Hasta Samudrika Shastra + Cheiro's Language of the Hand",
        predictionCommand: "Inspect Fate Line breaks near Head Line intersection (age 38–46) alongside Sun Mount vertical rays for authority & income surges.",
        remediesCommand: "Assign 18-point finger-joint Jaap pressure therapy targeting Saturn/Sun phalanges daily plus silver ring consultation.",
        createdAtMillis: now - 24 * HOUR_MS
      },
      {
        id: "STR-SEED-1004", srNo: "STR-1004", recordType: "NUMEROLOGY",
        sourceId: "MREC-1004", sourceSrNo: "MAS-1004", sourceLabel: "Anita Kapoor (MAS-1004)",
        fullName: "Anita Kapoor", phone: "9815501122", dob: "1988-03-27", time: "10:45 AM", place: "Jalandhar, Punjab", gender: "Female", entryDegree: 270,
        chartBasis: "Lo Shu Grid (Chinese Magic Square) + Chaldean Compound Value",
        referenceBook: "Cheiro's Book of Numbers + Vedic Ank Jyotish Record Set",
        predictionCommand: "Audit missing 5/6/8 planes (Mental/Emotional/Practical) and check mobile total harmony against Mulank & Bhagyank.",
        remediesCommand: "Recommend element-coded mobile wallpaper, signature slope correction, and missing-number metal/crystal activation.",
        createdAtMillis: now - 12 * HOUR_MS
      }
    );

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
      uploadedPdfs: [],
      sharedCharts,
      lockedRefs: [...new Set(lockedRefs)],
      catalogue: JSON.parse(JSON.stringify(DEFAULT_VASTU_CATALOGUE)),
      vastuProductsCatalogue: buildDefaultAndroidVastuCatalogue(),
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
      },
      savedReports: [],
      jaapCommitment: {},
      jaapRecords: [],
      phoneAccounts: {},
      repeatSameRecordsDb,
      repeatConfirmedDb,
      promoterRegistry: {
        [bGid]: { promoterId: bPrm, email: bEmail, name: "Bhuvnesh Gupta", rank: "LIFE_CHANGER" },
        [rGid]: { promoterId: rPrm, email: rEmail, name: "Rajesh Malhotra", rank: "SOCIETY_HELPER" },
        [aGid]: { promoterId: aPrm, email: aEmail, name: "Anita Kapoor", rank: "PROMOTER" }
      },
      newRegistryDb,
      repeatChangesDb,
      repeatPaidDb,
      repeatRemedyWaitingDb,
      editRequestedDb,
      suvicharJaapDb,
      masterRecordsDb,
      myStrategiesDb,
      whatsappSettings: { enabled: true, autoLaunch: true },
      whatsappLogsDb: [
        {
          id: "WA-SEED-101",
          entryId: "SEED-081",
          ticketNumber: "SOL-2031",
          registryCode: "REG-410101",
          personName: "Suresh Family Group",
          phone: "9822003010",
          type: "PAYMENT_CONFIRMED_REG",
          message: "Namaste Suresh Family Group,\nYour payment for Astrolab△E (Ticket SOL-2031) — 3 Months is CONFIRMED! ✅\n• Assigned Sr. No. Slots: 101a, 101b, 101c, 101d, 101e\n• Your Registration Code: REG-410101\n• Please complete your remaining package details within 24 hours. Wait 1–3 days for remedy start. 🙏",
          waHref: "https://wa.me/919822003010?text=" + encodeURIComponent("Namaste Suresh Family Group,\nYour payment for Astrolab△E (Ticket SOL-2031) is CONFIRMED! Registration Code: REG-410101"),
          status: "SENT",
          createdAtMillis: now - 4 * HOUR_MS,
          sentAtMillis: now - 4 * HOUR_MS
        },
        {
          id: "WA-SEED-102",
          entryId: "SEED-082",
          ticketNumber: "SOL-2032",
          registryCode: "REG-410102",
          personName: "Pooja & Arjun Home",
          phone: "9822003011",
          type: "PAYMENT_CONFIRMED_REG",
          message: "Namaste Pooja & Arjun Home,\nYour payment for Astrolab△E (Ticket SOL-2032) — 6 Months is CONFIRMED! ✅\n• Assigned Sr. No. Slots: 102a, 102b, 102c\n• Your Registration Code: REG-410102",
          waHref: "https://wa.me/919822003011?text=" + encodeURIComponent("Namaste Pooja & Arjun Home,\nYour payment for Astrolab△E (Ticket SOL-2032) is CONFIRMED! Registration Code: REG-410102"),
          status: "READY",
          createdAtMillis: now - 90 * 60 * 1000,
          sentAtMillis: 0
        },
        {
          id: "WA-SEED-103",
          entryId: "SEED-002",
          ticketNumber: "",
          registryCode: "",
          personName: "Bhuvnesh Gupta",
          phone: "9876543210",
          type: "REMEDY_STARTED",
          message: "Namaste Bhuvnesh Gupta,\nYour Astrolab△E Remedy Process has STARTED! ✅\n• Your 365-day Solution Clock is now running.\n🌅 Daily 9:00 AM Suvichar & 📿 Daily Jaap (9 AM / 7 PM) links active.",
          waHref: "https://wa.me/919876543210?text=" + encodeURIComponent("Namaste Bhuvnesh Gupta,\nYour Astrolab△E Remedy Process has STARTED!"),
          status: "SENT",
          createdAtMillis: now - 2 * DAY_MS,
          sentAtMillis: now - 2 * DAY_MS
        }
      ],
      serialCounters: { nextBaseSrNo: 120, nextMasterSrNo: 1005, nextStrategySrNo: 1005 }
    };
    saveAppState(state);
    return state;
  }

  function purgeLegacyStorageKeys() {
    try {
      LEGACY_STORAGE_KEYS.forEach((k) => global.localStorage.removeItem(k));
    } catch (_) {}
  }

  function createCleanEmptyState() {
    const now = Date.now();
    return {
      seededAtMillis: 0,
      entries: [],
      tickets: [],
      giftTickets: [],
      upiRecords: [],
      uploadedPdfs: [],
      sharedCharts: [],
      lockedRefs: [],
      catalogue: JSON.parse(JSON.stringify(DEFAULT_VASTU_CATALOGUE)),
      vastuProductsCatalogue: buildDefaultAndroidVastuCatalogue(),
      discountConfig: {
        isActive: false,
        fromDateMillis: now,
        toDateMillis: now + 30 * DAY_MS,
        discountPercent: 50,
        activatedAtMillis: 0
      },
      discountClockState: {
        firstSaveAtMillis: 0,
        savedCount: 0,
        unlocked: false,
        firstDiscountedPaymentAtMillis: 0,
        discountedPaymentsCount: 0
      },
      savedReports: [],
      jaapCommitment: {},
      jaapRecords: [],
      phoneAccounts: {},
      repeatSameRecordsDb: [],
      repeatConfirmedDb: [],
      promoterRegistry: {},
      newRegistryDb: [],
      repeatChangesDb: { added: [], deleted: [], repeated: [] },
      repeatPaidDb: [],
      repeatRemedyWaitingDb: [],
      editRequestedDb: [],
      suvicharJaapDb: [],
      masterRecordsDb: [],
      myStrategiesDb: [],
      whatsappSettings: { enabled: true, autoLaunch: true },
      whatsappLogsDb: [],
      newQueryDb: [],
      newClientProblemDb: [],
      serialCounters: { nextBaseSrNo: 101, nextMasterSrNo: 1001, nextStrategySrNo: 1001 }
    };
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
  function clearAllLocalRecordsAndIds() {
    purgeLegacyStorageKeys();
    try { global.localStorage.removeItem(SEED_STORAGE_KEY); } catch (_) {}
    if (global.AstrolabePdfMatcher && typeof global.AstrolabePdfMatcher.clearAllPdfBlobs === "function") {
      try { global.AstrolabePdfMatcher.clearAllPdfBlobs(); } catch (_) {}
    }
    const clean = createCleanEmptyState();
    saveAppState(clean);
    return clean;
  }
  function clearSeededEntriesOnly() {
    return clearAllLocalRecordsAndIds();
  }

  function clearAllAndReseed100() {
    purgeLegacyStorageKeys();
    try { global.localStorage.removeItem(SEED_STORAGE_KEY); } catch (_) {}
    return seed100FreshEntries();
  }

  function formatCountdown(targetMillis, nowMillis) {
    const rem = targetMillis - (nowMillis || Date.now());
    const expired = rem <= 0, abs = Math.abs(rem);
    const days = Math.floor(abs / DAY_MS), hrs = Math.floor((abs % DAY_MS) / HOUR_MS);
    const mins = Math.floor((abs % HOUR_MS) / 60000), secs = Math.floor((abs % 60000) / 1000);
    const pad = (v) => String(v).padStart(2, "0");
    return { expired, text: `${days}d ${pad(hrs)}h ${pad(mins)}m ${pad(secs)}s`, hms: `${pad(Math.floor(abs / HOUR_MS))}:${pad(mins)}:${pad(secs)}`, remainingMs: rem };
  }

  // ================= ANDROID-PARITY KUNDLI (KP 4-PART), VASTU (27 ITEMS / 32 GATES) & JAAP (18 PARTS) =================

  const VASTU_FLOOR_PRESETS = ["Ground Floor", "1st Floor", "2nd Floor", "3rd Floor", "Basement", "Top / Penthouse"];

  // Exact 27 VastuItemType definitions from WeakVastuAuditEngine.kt
  const VASTU_ITEM_TYPES = [
    { id: "MAIN_ENTRY", titleEn: "Main Entry", titleHi: "मुख्य प्रवेश द्वार", guideNoteEn: "Stand INSIDE the home facing OUT toward the main gate and hold the phone flat.", guideNoteHi: "घर के अंदर खड़े होकर मुख्य द्वार की ओर मुंह करें और फोन को सीधा (फ्लैट) रखें।", isEntryGate: true, isRepeatable: false, idealZones: [], avoidZones: [] },
    { id: "OTHER_ENTRY", titleEn: "Other Entry Gate", titleHi: "अन्य प्रवेश द्वार", guideNoteEn: "Stand INSIDE facing OUT toward this secondary gate.", guideNoteHi: "अंदर से इस अन्य द्वार की ओर मुंह करके डिग्री लें।", isEntryGate: true, isRepeatable: true, idealZones: [], avoidZones: [] },
    { id: "BEDROOM", titleEn: "Bed", titleHi: "बेड (बिस्तर)", guideNoteEn: "", guideNoteHi: "", isEntryGate: false, isRepeatable: true, idealZones: ["SW","S","NW","W","NNW"], avoidZones: ["ESE","SSW","WNW","NE","SE"] },
    { id: "TOILET", titleEn: "Toilet Seat", titleHi: "टॉयलेट सीट", guideNoteEn: "Repeatable — add every toilet seat separately.", guideNoteHi: "हर टॉयलेट सीट की अलग-अलग डिग्री जोड़ें।", isEntryGate: false, isRepeatable: true, idealZones: ["SSW","WNW","ESE"], avoidZones: ["NE","NNE","N","SW","SE","E","WSW","W"] },
    { id: "BATHROOM_TAPS", titleEn: "Bathroom Taps", titleHi: "बाथरूम नल (पानी के स्रोत)", guideNoteEn: "", guideNoteHi: "", isEntryGate: false, isRepeatable: true, idealZones: ["N","NNE","NE","ENE","E","NW"], avoidZones: ["SE","SSE","S","SW"] },
    { id: "KITCHEN_TAPS", titleEn: "Kitchen Taps", titleHi: "रसोई के नल / सिंक", guideNoteEn: "", guideNoteHi: "", isEntryGate: false, isRepeatable: true, idealZones: ["N","NNE","NE","E","NW"], avoidZones: ["SE","SSE","S","SW"] },
    { id: "KITCHEN_BURNER", titleEn: "Kitchen Burner (Stove)", titleHi: "रसोई का चूल्हा / बर्नर", guideNoteEn: "", guideNoteHi: "", isEntryGate: false, isRepeatable: true, idealZones: ["SE","SSE","S","E"], avoidZones: ["N","NNE","NE","SW","WNW","SSW"] },
    { id: "MANDIR", titleEn: "Prayer Place / Mandir", titleHi: "पूजा स्थान / मंदिर", guideNoteEn: "", guideNoteHi: "", isEntryGate: false, isRepeatable: true, idealZones: ["NE","NNE","E","N","W"], avoidZones: ["SSW","SW","SE","WNW","ESE","S"] },
    { id: "INVERTER", titleEn: "Inverter", titleHi: "इन्वर्टर", guideNoteEn: "", guideNoteHi: "", isEntryGate: false, isRepeatable: true, idealZones: ["SE","SSE","S","NW"], avoidZones: ["NE","NNE","N","SW"] },
    { id: "WATER_TANK", titleEn: "Water Tank", titleHi: "पानी की टंकी", guideNoteEn: "Take compass reading from the GROUND FLOOR standing directly beneath/in line with the tank.", guideNoteHi: "भूतल (ग्राउंड फ्लोर) से टंकी की सही दिशा में खड़े होकर डिग्री लें।", isEntryGate: false, isRepeatable: true, idealZones: ["W","NW","SW","S","N","NE"], avoidZones: ["SE","SSE","ESE"] },
    { id: "GENERATOR", titleEn: "Generator", titleHi: "जनरेटर", guideNoteEn: "Take compass reading from the GROUND FLOOR facing the generator placement from center.", guideNoteHi: "भूतल (ग्राउंड फ्लोर) के केंद्र से जनरेटर की दिशा की डिग्री लें।", isEntryGate: false, isRepeatable: true, idealZones: ["SE","SSE","NW","S"], avoidZones: ["NE","NNE","N","SW","WSW"] },
    { id: "REFRIGERATOR", titleEn: "Refrigerator", titleHi: "रेफ्रिजरेटर (फ्रिज)", guideNoteEn: "", guideNoteHi: "", isEntryGate: false, isRepeatable: true, idealZones: ["SE","SSE","W","NW","S"], avoidZones: ["NE","NNE","SW"] },
    { id: "CLOTHES_PRESS", titleEn: "Clothes Press Area", titleHi: "कपड़े प्रेस करने की जगह", guideNoteEn: "", guideNoteHi: "", isEntryGate: false, isRepeatable: true, idealZones: ["SE","SSE","ESE","NW","W"], avoidZones: ["NE","NNE","SW"] },
    { id: "STUDY_TABLE", titleEn: "Study Table", titleHi: "अध्ययन मेज (स्टडी टेबल)", guideNoteEn: "", guideNoteHi: "", isEntryGate: false, isRepeatable: true, idealZones: ["WSW","NE","E","N","W"], avoidZones: ["SSW","WNW","ESE","SE"] },
    { id: "SERVANT_ROOM", titleEn: "Servant Room", titleHi: "नौकर कक्ष (सर्वेंट रूम)", guideNoteEn: "", guideNoteHi: "", isEntryGate: false, isRepeatable: true, idealZones: ["NW","SE","WNW","ENE"], avoidZones: ["SW","NE","NNE"] },
    { id: "GUEST_ROOM_TABLE", titleEn: "Guest Room Table", titleHi: "गेस्ट रूम टेबल", guideNoteEn: "", guideNoteHi: "", isEntryGate: false, isRepeatable: true, idealZones: ["NW","ENE","E","W"], avoidZones: ["SW","SSW","WNW"] },
    { id: "DINING_TABLE", titleEn: "Dining Table", titleHi: "डाइनिंग टेबल", guideNoteEn: "", guideNoteHi: "", isEntryGate: false, isRepeatable: true, idealZones: ["W","E","ENE","NW","S","SSE"], avoidZones: ["SSW","WNW","NE","SW"] },
    { id: "STORE", titleEn: "Store Room", titleHi: "स्टोर रूम", guideNoteEn: "", guideNoteHi: "", isEntryGate: false, isRepeatable: true, idealZones: ["SW","S","W","NW","SSW"], avoidZones: ["NE","NNE","N","E"] },
    { id: "PARKING", titleEn: "Parking Vehicle Place", titleHi: "वाहन पार्किंग स्थान", guideNoteEn: "", guideNoteHi: "", isEntryGate: false, isRepeatable: true, idealZones: ["NW","SE","ENE","E","N","W"], avoidZones: ["NE","SW","SSW"] },
    { id: "MEDICINES", titleEn: "Medicines Store Area", titleHi: "दवाइयाँ रखने का स्थान", guideNoteEn: "", guideNoteHi: "", isEntryGate: false, isRepeatable: true, idealZones: ["NNE","NE","N","E"], avoidZones: ["SSW","SW","SE","WNW","ESE"] },
    { id: "GYM", titleEn: "Gym / Workout Area", titleHi: "जिम / व्यायाम क्षेत्र", guideNoteEn: "", guideNoteHi: "", isEntryGate: false, isRepeatable: true, idealZones: ["SSE","S","SE","NW","W"], avoidZones: ["NE","NNE","SSW","WNW"] },
    { id: "HEAVY_GOODS", titleEn: "Heavy Goods", titleHi: "भारी सामान", guideNoteEn: "", guideNoteHi: "", isEntryGate: false, isRepeatable: true, idealZones: ["SW","S","W","SSW"], avoidZones: ["NE","NNE","N","ENE","E"] },
    { id: "MIRROR", titleEn: "Looking Mirror", titleHi: "दर्पण (शीशा)", guideNoteEn: "", guideNoteHi: "", isEntryGate: false, isRepeatable: true, idealZones: ["N","NNE","NE","E","ENE","NNW"], avoidZones: ["SE","SSE","S","SW","SSW"] },
    { id: "STAIRS", titleEn: "Stairs", titleHi: "सीढ़ियाँ (जीना)", guideNoteEn: "Select Clockwise or Anticlockwise ascending direction.", guideNoteHi: "सीढ़ियाँ ऊपर चढ़ते समय दक्षिणावर्त (Clockwise) या वामावर्त (Anticlockwise) चुनें।", isEntryGate: false, isRepeatable: true, idealZones: ["SW","S","W","SSE","NW"], avoidZones: ["NE","NNE","N","ENE"] },
    { id: "CORNER_EXTENDED", titleEn: "Corner Extended", titleHi: "कोना बढ़ा हुआ", guideNoteEn: "A corner protruding OUTSIDE your home's normal rectangle. Measure compass degree from center.", guideNoteHi: "घर की सामान्य चौकोर सीमा से बाहर निकला कोना। केंद्र से डिग्री लें।", isEntryGate: false, isRepeatable: true, idealZones: ["NE","NNE","ENE"], avoidZones: ["SE","SSE","SW","SSW","WSW","NW","WNW","NNW"] },
    { id: "CORNER_CUT", titleEn: "Corner Cut", titleHi: "कोना कटा हुआ", guideNoteEn: "A missing corner notched INSIDE your home's normal rectangle. Measure compass degree from center.", guideNoteHi: "घर की सामान्य चौकोर सीमा से अंदर कटा/गायब कोना। केंद्र से डिग्री लें।", isEntryGate: false, isRepeatable: true, idealZones: [], avoidZones: ["N","NNE","NE","ENE","E","ESE","SE","SSE","S","SSW","SW","WSW","W","WNW","NW","NNW"] },
    { id: "OTHER", titleEn: "Others", titleHi: "अन्य (कृपया लिखें)", guideNoteEn: "Specify the custom item name before entering its degree.", guideNoteHi: "डिग्री दर्ज करने से पहले वस्तु/स्थान का नाम लिखें।", isEntryGate: false, isRepeatable: true, idealZones: ["N","NE","E","SW","W","NW"], avoidZones: ["SSW","WNW","ESE"] }
  ];

  // Exact 32 Pada Main Entry Gates (VastuEntryGatesData.kt parity, 11.25° each):
  // North = 315°–45° (N1–N8), East = 45°–135° (E1–E8), South = 135°–225° (S1–S8), West = 225°–315° (W1–W8)
  const _VASTU_32_RAW = [
    // NORTH (N1–N8)
    ["N1", "N", "Roga", "रोग", "INAUSPICIOUS", "May trigger health setbacks, fatigue, sudden obstacles, or legal/conflict stress for residents.", "स्वास्थ्य समस्याएँ, थकान, अचानक रुकावटें या अनावश्यक विवाद/मुकदमों का सामना करना पड़ सकता है।"],
    ["N2", "N", "Naga", "नाग", "INAUSPICIOUS", "Creates jealousy from others, fear of enemies, and fluctuating mental peace.", "दूसरों से ईर्ष्या, शत्रु-भय और मानसिक शांति में उतार-चढ़ाव की संभावना बढ़ती है।"],
    ["N3", "N", "Mukhya", "मुख्य", "AUSPICIOUS", "Brings abundant wealth, high status, leadership, and strong growth in career and business.", "प्रचुर धन, उच्च प्रतिष्ठा, नेतृत्व क्षमता और करियर/व्यापार में मजबूत वृद्धि प्रदान करता है।"],
    ["N4", "N", "Bhallat", "भल्लाट", "AUSPICIOUS", "One of the best North gates — unlocks huge wealth, inherited gains, and lasting prosperity.", "सर्वश्रेष्ठ उत्तर द्वार — विशाल धन, पैतृक संपत्ति और दीर्घकालीन समृद्धि के द्वार खोलता है।"],
    ["N5", "N", "Soma", "सोम", "AUSPICIOUS", "Blessed by Lord Kubera/Soma — gives calm mind, spiritual inclination, and steady financial inflow.", "अत्यंत शुभ — शांत मन, धार्मिक/आध्यात्मिक रुझान और निरंतर धन प्रवाह देता है।"],
    ["N6", "N", "Bhujanga", "भुजंग", "INAUSPICIOUS", "May bring misunderstandings, family disputes, or lack of mutual trust over time.", "आपसी गलतफहमी, पारिवारिक मतभेद और विश्वास की कमी पैदा कर सकता है।"],
    ["N7", "N", "Aditi", "अदिति", "MIXED", "Protects family elders, yet unmarried daughters or youngsters may face marriage/decision delays.", "परिवार के बुजुर्गों के लिए सुरक्षित, पर विवाह या महत्वपूर्ण निर्णयों में देरी हो सकती है।"],
    ["N8", "N", "Diti", "दिति", "MIXED", "Can create high ambition and foresight, but if imbalanced may cause financial insecurity or rash spending.", "दूरदृष्टि और बड़ी सोच देता है, पर असंतुलित होने पर आर्थिक असुरक्षा या अधिक खर्च हो सकता है।"],
    // EAST (E1–E8)
    ["E1", "E", "Shikhi", "शिखी", "INAUSPICIOUS", "Associated with fire hazards, short tempers, sudden accidents, or loss of reputation.", "अग्नि भय, क्रोध में वृद्धि, अचानक दुर्घटना या मान-हानि की आशंका बढ़ाता है।"],
    ["E2", "E", "Parjanya", "पर्जन्य", "INAUSPICIOUS", "May increase unnecessary expenses, emotional worry, and slow progress in savings.", "अनावश्यक खर्चे, मानसिक चिंता और बचत में धीमी प्रगति का कारण बन सकता है।"],
    ["E3", "E", "Jayanta", "जयंत", "AUSPICIOUS", "Highly auspicious — attracts continuous victories, cash flow, recognition, and powerful networks.", "अत्यंत शुभ — निरंतर विजय, अच्छा धन प्रवाह, मान-सम्मान और लाभकारी संपर्क दिलाता है।"],
    ["E4", "E", "Indra (Mahendra)", "इंद्र (महेंद्र)", "AUSPICIOUS", "Best East gate for businesspeople and leaders — grants government favor, fame, and expansion.", "व्यापारियों व नेतृत्व के लिए सर्वश्रेष्ठ पूर्व द्वार — सरकारी लाभ, प्रसिद्धि और विस्तार देता है।"],
    ["E5", "E", "Surya", "सूर्य", "MIXED", "Strong energy and willpower, though excess aggression or ego clashes may disturb harmony.", "उच्च ऊर्जा व आत्मबल देता है, परंतु अधिक क्रोध या अहंकार से रिश्तों में तनाव हो सकता है।"],
    ["E6", "E", "Satya", "सत्य", "INAUSPICIOUS", "People may struggle to keep promises; unreliability or wasted effort can appear.", "वादे पूरे करने में कठिनाई, भरोसे की कमी और मेहनत के अनुरूप परिणाम न मिलने की स्थिति।"],
    ["E7", "E", "Bhrisha", "भृश", "INAUSPICIOUS", "Causes irritability, sharp speech, and frequent friction among family or colleagues.", "चिड़चिड़ापन, कड़वी वाणी और परिवार या सहकर्मियों से बार-बार अनबन होती है।"],
    ["E8", "E", "Antariksha", "अंतरिक्ष", "INAUSPICIOUS", "Linked to unexpected financial losses, theft risk, or sudden disruptions in plans.", "अचानक आर्थिक नुकसान, चोरी की आशंका या बनते कामों में बाधा आने का डर रहता है।"],
    // SOUTH (S1–S8)
    ["S1", "S", "Anila", "अनिल", "INAUSPICIOUS", "Negative effects especially on children's focus, health stability, and household calm.", "विशेषकर बच्चों की एकाग्रता, स्वास्थ्य और घर की शांति पर नकारात्मक प्रभाव डाल सकता है।"],
    ["S2", "S", "Pusha", "पूषा", "MIXED", "Helpful for employment/service growth, though may cause restlessness or family misunderstandings.", "नौकरीपेशा लोगों को सहयोग मिल सकता है, लेकिन पारिवारिक गलतफहमियों से सावधान रहें।"],
    ["S3", "S", "Vitatha", "वितथ", "AUSPICIOUS", "Very auspicious South gate — generates immense wealth, confidence, and strong business profit.", "अत्यंत शुभ दक्षिण द्वार — प्रचुर धन, आत्मविश्वास और मजबूत व्यापारिक लाभ देता है।"],
    ["S4", "S", "Grihakshata", "गृहक्षत", "AUSPICIOUS", "Blessed for prosperous living, fame, good children's progress, and lasting business stability.", "समृद्ध जीवन, प्रसिद्धि, संतान की उन्नति और व्यापारिक स्थिरता के लिए उत्तम दक्षिण द्वार।"],
    ["S5", "S", "Yama", "यम", "INAUSPICIOUS", "Increases debt pressure, obstacles, health fatigue, and lack of mental peace.", "कर्ज़ का दबाव, कार्यों में रुकावट, थकान और मानसिक अशांति बढ़ा सकता है।"],
    ["S6", "S", "Gandharva", "गंधर्व", "INAUSPICIOUS", "May cause heavy financial drain, poverty fear, and stalled income sources.", "भारी धन हानि, आय के स्रोतों में कमी और आर्थिक तंगी की स्थिति उत्पन्न कर सकता है।"],
    ["S7", "S", "Bhringraja", "भृंगराज", "INAUSPICIOUS", "Wastes efforts and hard work — money slips away despite sincere striving.", "कड़ी मेहनत के बाद भी उचित फल नहीं मिलता और धन टिक नहीं पाता।"],
    ["S8", "S", "Mriga", "मृग", "INAUSPICIOUS", "Disconnects family from social support and weakens stability and confidence.", "परिवार का सामाजिक सहयोग कम होता है और आत्मविश्वास व स्थिरता कमजोर पड़ती है।"],
    // WEST (W1–W8)
    ["W1", "W", "Pitru", "पितृ", "INAUSPICIOUS", "Associated with poor financial stability, weak longevity vibes, and lingering ancestral burdens.", "आर्थिक अस्थिरता, स्वास्थ्य चिंता और पुराने पारिवारिक/पैतृक तनाव का संकेत देता है।"],
    ["W2", "W", "Dauvarika", "दौवारिक", "INAUSPICIOUS", "Brings career instability, insecure relationships, and frequent changes without progress.", "करियर में अस्थिरता, संबंधों में असुरक्षा और बार-बार बदलाव के बावजूद धीमी प्रगति।"],
    ["W3", "W", "Sugriva", "सुग्रीव", "AUSPICIOUS", "Highly auspicious West gate — delivers strong profits, growth, and dependable friendships.", "अत्यंत शुभ पश्चिम द्वार — बढ़िया लाभ, तरक्की और विश्वसनीय मित्र/सहयोगी प्रदान करता है।"],
    ["W4", "W", "Pushpadanta", "पुष्पदंत", "AUSPICIOUS", "Best West gate — brings all-round prosperity, fulfillment of desires, and financial gains.", "सर्वश्रेष्ठ पश्चिम द्वार — हर प्रकार की समृद्धि, मनोकामना पूर्ति और आर्थिक लाभ दिलाता है।"],
    ["W5", "W", "Varuna", "वरुण", "MIXED", "Encourages deep thinking and ambition; over-expectation may bring stress if unchecked.", "बड़ी सोच और उच्च महत्वाकांक्षा देता है; अधिक अपेक्षाएँ तनाव का कारण बन सकती हैं।"],
    ["W6", "W", "Asura", "असुर", "INAUSPICIOUS", "Triggers depression, negative thinking, and unexpected failure in critical tasks.", "निराशा, नकारात्मक विचार और महत्वपूर्ण कार्यों में अचानक असफलता आ सकती है।"],
    ["W7", "W", "Shosha", "शोष", "INAUSPICIOUS", "Drains happiness and emotional energy, leaving residents feeling dissatisfied.", "सुख-संतोष और भावनात्मक ऊर्जा में कमी लाकर असंतोष पैदा कर सकता है।"],
    ["W8", "W", "Papayakshma", "पापयक्ष्मा", "INAUSPICIOUS", "May invite chronic fatigue, low immunity, and risky addictions or poor habits.", "लगातार थकान, कमजोर रोग-प्रतिरोधक क्षमता और बुरी आदतों/व्यसनों का जोखिम बढ़ाता है।"]
  ];
  const VASTU_32_GATES = _VASTU_32_RAW.map((row, idx) => {
    const startDeg = (((idx * 11.25 - 45) % 360) + 360) % 360;
    const endDeg = (((startDeg + 11.25) % 360) + 360) % 360;
    const centerDeg = (((startDeg + 5.625) % 360) + 360) % 360;
    const status = row[4];
    return {
      code: row[0], side: row[1], deity: row[2], deityEn: row[2], deityHi: row[3],
      status,
      statusLabelEn: status === "AUSPICIOUS" ? "Auspicious" : (status === "MIXED" ? "Mixed / Neutral" : "Inauspicious"),
      statusLabelHi: status === "AUSPICIOUS" ? "शुभ" : (status === "MIXED" ? "मिश्रित" : "अशुभ"),
      auspicious: status === "AUSPICIOUS",
      effect: row[5], consequenceEn: row[5], consequenceHi: row[6],
      startDeg, endDeg, centerDeg,
      degreeRange: `${startDeg.toFixed(1)}° – ${endDeg.toFixed(1)}°`
    };
  });

  // All 13 Android Vastu Product Categories (VastuProductCatalogue.kt parity)
  const VASTU_ANDROID_PRODUCT_CATEGORIES = [
    { id: "swastik_non_frame", titleEn: "Swastik (Non Frame)", titleHi: "स्वास्तिक (बिना फ्रेम)", specification: "Non-framed sacred energy symbol", varieties: ["Stainless Steel Swastik", "Brass Swastik", "Copper Swastik", "Aluminium Swastik"] },
    { id: "swastik_framed", titleEn: "Swastik (Framed)", titleHi: "स्वास्तिक (फ्रेम सहित)", specification: "Framed sacred energy symbol", varieties: ["Stainless Steel Swastik", "Brass Swastik", "Copper Swastik", "Aluminium Swastik"] },
    { id: "vastu_strips", titleEn: "Vastu Strips", titleHi: "वास्तु स्ट्रिप्स", specification: "Length 8 ft · Thickness 0.3 mm", varieties: ["Brass", "Copper", "Aluminium", "S.Steel", "Iron"] },
    { id: "vastu_wire", titleEn: "Vastu Wire", titleHi: "वास्तु वायर", specification: "Length 20 feet · Thickness 0.3 mm", varieties: ["Brass", "Copper", "Aluminium", "S.Steel", "Iron"] },
    { id: "energy_stud", titleEn: "Energy Stud", titleHi: "एनर्जी स्टड", specification: "16 mm · 1.5 inch", varieties: ["Brass", "Copper", "Aluminium", "S.Steel", "Iron"] },
    { id: "triangle_plate_9", titleEn: "9 Triangle Plate", titleHi: "9 त्रिकोण प्लेट", specification: "3 × 3 inches", varieties: ["Yellow", "Red", "White", "Green"] },
    { id: "triangle_pyramid_81_3x3", titleEn: "81 Triangle Pyramid (3×3)", titleHi: "81 त्रिकोण पिरामिड (3×3 इंच)", specification: "3 × 3 inches", varieties: ["Yellow", "Red", "White", "Green"] },
    { id: "triangle_pyramid_81_1x1", titleEn: "81 Triangle Pyramid (1×1)", titleHi: "81 त्रिकोण पिरामिड (1×1 इंच)", specification: "1 × 1 inches", varieties: ["Yellow", "Red", "White", "Green"] },
    { id: "metal_helix", titleEn: "Metal Helix", titleHi: "मेटल हेलिक्स", specification: "Directional metal energy balancer", varieties: ["Aluminium", "Brass", "Iron", "Copper", "Lead", "S.Steel"] },
    { id: "virtual_entry_opener", titleEn: "Virtual Entry Opener", titleHi: "वर्चुअल एंट्री ओपनर", specification: "Directional virtual gate energy plate", varieties: ["East E3-E4", "South S3-S4", "North N3-N4", "West W3-W4"] },
    { id: "metal_springs_3d", titleEn: "3D Energy Metal Springs", titleHi: "3D एनर्जी मेटल स्प्रिंग्स", specification: "Clockwise & Anticlockwise", varieties: ["Aluminium (Clockwise)", "Aluminium (Anticlockwise)", "Brass (Clockwise)", "Brass (Anticlockwise)", "Iron (Clockwise)", "Iron (Anticlockwise)", "Copper (Clockwise)", "Copper (Anticlockwise)", "Lead (Clockwise)", "Lead (Anticlockwise)", "S.Steel (Clockwise)", "S.Steel (Anticlockwise)"] },
    { id: "door_protector", titleEn: "Door Protector", titleHi: "डोर प्रोटेक्टर", specification: "Entry shield remedy", varieties: ["Southwest Entry Protector"] },
    { id: "digbandan_keelan", titleEn: "Digbandan Keelan", titleHi: "दिग्बंधन कीलन", specification: "1 Set of Four Pieces", varieties: ["1 Set of 4 Pieces"], description: "For nazar dosh, protection of area, removes black magic and outer vastu relief — to be installed at four corners of property." }
  ];

  function vastuProductSlug(input) {
    return String(input || "").toLowerCase().replace(/[^a-z0-9]+/g, "_").replace(/^_+|_+$/g, "");
  }

  function buildDefaultAndroidVastuCatalogue() {
    const out = [];
    VASTU_ANDROID_PRODUCT_CATEGORIES.forEach((cat) => {
      (cat.varieties || []).forEach((variety) => {
        out.push({
          id: `${cat.id}__${vastuProductSlug(variety)}`,
          categoryId: cat.id,
          categoryTitle: cat.titleEn,
          categoryTitleHi: cat.titleHi,
          specification: cat.specification || "",
          varietyLabel: variety,
          description: cat.description || "",
          priceInr: 0,
          quantity: 0,
          imagePath: ""
        });
      });
    });
    return out;
  }

  function mergeVastuCatalogueWithDefaults(savedList) {
    const defaults = buildDefaultAndroidVastuCatalogue();
    if (!Array.isArray(savedList) || !savedList.length) return defaults;
    const savedById = new Map();
    savedList.forEach((obj) => {
      if (!obj || typeof obj !== "object") return;
      const id = String(obj.id || "").trim();
      if (!id) return;
      savedById.set(id, {
        priceInr: Math.max(0, Math.round(Number(obj.priceInr) || 0)),
        quantity: Math.max(0, Math.round(Number(obj.quantity) || 0)),
        imagePath: typeof obj.imagePath === "string" ? obj.imagePath : ""
      });
    });
    return defaults.map((base) => {
      const saved = savedById.get(base.id);
      return saved ? { ...base, priceInr: saved.priceInr, quantity: saved.quantity, imagePath: saved.imagePath } : base;
    });
  }

  function vastuCatalogueStats(items) {
    const list = Array.isArray(items) ? items : [];
    const totalStock = list.reduce((s, it) => s + Math.max(0, Math.round(Number(it.quantity) || 0)), 0);
    const totalValueInr = list.reduce((s, it) => s + Math.max(0, Math.round(Number(it.priceInr) || 0)) * Math.max(0, Math.round(Number(it.quantity) || 0)), 0);
    const uploadedImages = list.filter((it) => it && typeof it.imagePath === "string" && it.imagePath.trim().length > 0).length;
    return {
      totalCategories: VASTU_ANDROID_PRODUCT_CATEGORIES.length,
      totalItems: list.length,
      totalStock,
      uploadedImages,
      totalValueInr
    };
  }

  function lookupVastuCatalogueItem(product, catalogue) {
    if (!product || !Array.isArray(catalogue) || !catalogue.length) return null;
    const catId = String(product.categoryId || "");
    const varLow = String(product.varietyLabel || "").trim().toLowerCase();
    const exact = catalogue.find((it) => it && it.categoryId === catId && String(it.varietyLabel || "").trim().toLowerCase() === varLow);
    if (exact && Number(exact.priceInr) > 0) return exact;
    if (catId === "swastik_non_frame") {
      const framed = catalogue.find((it) => it && it.categoryId === "swastik_framed" && String(it.varietyLabel || "").trim().toLowerCase() === varLow);
      if (framed && Number(framed.priceInr) > 0) return framed;
    }
    return exact || null;
  }

  const JAAP_18_PART_INFO = [
    { part: 1, en: "Index Base", hi: "तर्जनी निचला भाग", group: "FINGERS_12", color: "#0288D1", ruleEn: "Press with SAME hand's thumb", ruleHi: "उसी हाथ के अँगूठे से दबाएँ" },
    { part: 2, en: "Index Middle", hi: "तर्जनी मध्य भाग", group: "FINGERS_12", color: "#0288D1", ruleEn: "Press with SAME hand's thumb", ruleHi: "उसी हाथ के अँगूठे से दबाएँ" },
    { part: 3, en: "Index Tip", hi: "तर्जनी ऊपरी भाग", group: "FINGERS_12", color: "#0288D1", ruleEn: "Press with SAME hand's thumb", ruleHi: "उसी हाथ के अँगूठे से दबाएँ" },
    { part: 4, en: "Middle Base", hi: "मध्यमा निचला भाग", group: "FINGERS_12", color: "#0288D1", ruleEn: "Press with SAME hand's thumb", ruleHi: "उसी हाथ के अँगूठे से दबाएँ" },
    { part: 5, en: "Middle Middle", hi: "मध्यमा मध्य भाग", group: "FINGERS_12", color: "#0288D1", ruleEn: "Press with SAME hand's thumb", ruleHi: "उसी हाथ के अँगूठे से दबाएँ" },
    { part: 6, en: "Middle Tip", hi: "मध्यमा ऊपरी भाग", group: "FINGERS_12", color: "#0288D1", ruleEn: "Press with SAME hand's thumb", ruleHi: "उसी हाथ के अँगूठे से दबाएँ" },
    { part: 7, en: "Ring Base", hi: "अनामिका निचला भाग", group: "FINGERS_12", color: "#0288D1", ruleEn: "Press with SAME hand's thumb", ruleHi: "उसी हाथ के अँगूठे से दबाएँ" },
    { part: 8, en: "Ring Middle", hi: "अनामिका मध्य भाग", group: "FINGERS_12", color: "#0288D1", ruleEn: "Press with SAME hand's thumb", ruleHi: "उसी हाथ के अँगूठे से दबाएँ" },
    { part: 9, en: "Ring Tip", hi: "अनामिका ऊपरी भाग", group: "FINGERS_12", color: "#0288D1", ruleEn: "Press with SAME hand's thumb", ruleHi: "उसी हाथ के अँगूठे से दबाएँ" },
    { part: 10, en: "Little Base", hi: "कनिष्ठा निचला भाग", group: "FINGERS_12", color: "#0288D1", ruleEn: "Press with SAME hand's thumb", ruleHi: "उसी हाथ के अँगूठे से दबाएँ" },
    { part: 11, en: "Little Middle", hi: "कनिष्ठा मध्य भाग", group: "FINGERS_12", color: "#0288D1", ruleEn: "Press with SAME hand's thumb", ruleHi: "उसी हाथ के अँगूठे से दबाएँ" },
    { part: 12, en: "Little Tip", hi: "कनिष्ठा ऊपरी भाग", group: "FINGERS_12", color: "#0288D1", ruleEn: "Press with SAME hand's thumb", ruleHi: "उसी हाथ के अँगूठे से दबाएँ" },
    { part: 13, en: "Thumb Base", hi: "अँगूठा निचला भाग", group: "THUMB_3", color: "#EF6C00", ruleEn: "Press with OTHER hand's thumb", ruleHi: "दूसरे हाथ के अँगूठे से दबाएँ" },
    { part: 14, en: "Thumb Middle", hi: "अँगूठा मध्य भाग", group: "THUMB_3", color: "#EF6C00", ruleEn: "Press with OTHER hand's thumb", ruleHi: "दूसरे हाथ के अँगूठे से दबाएँ" },
    { part: 15, en: "Thumb Tip", hi: "अँगूठा ऊपरी भाग", group: "THUMB_3", color: "#EF6C00", ruleEn: "Press with OTHER hand's thumb", ruleHi: "दूसरे हाथ के अँगूठे से दबाएँ" },
    { part: 16, en: "1st Bracelet (Wrist)", hi: "पहली कलाई रेखा (मणिबंध)", group: "WRIST_ARM_3", color: "#1B8A4E", ruleEn: "Press with OTHER hand's thumb", ruleHi: "दूसरे हाथ के अँगूठे से दबाएँ" },
    { part: 17, en: "+2 Fingers Up (Arm)", hi: "कंधे की ओर 2 उँगली ऊपर", group: "WRIST_ARM_3", color: "#1B8A4E", ruleEn: "Press with OTHER hand's thumb", ruleHi: "दूसरे हाथ के अँगूठे से दबाएँ" },
    { part: 18, en: "+4 Fingers Up (Arm)", hi: "और 2 उँगली ऊपर (कंधे की ओर)", group: "WRIST_ARM_3", color: "#1B8A4E", ruleEn: "Press with OTHER hand's thumb", ruleHi: "दूसरे हाथ के अँगूठे से दबाएँ" }
  ];

  const JAAP_FAITH_MANTRAS = [
    { id: "hindu", label: "Hindu · Om Namah Shivaya / Hare Krishna / Gayatri" },
    { id: "sikh", label: "Sikh · Waheguru / Satnam Waheguru" },
    { id: "muslim", label: "Islam · SubhanAllah / Alhamdulillah / Ya Salaam" },
    { id: "christian", label: "Christian · Lord Have Mercy / Jesus Peace Be With Me" },
    { id: "buddhist", label: "Buddhist / Jain · Om Mani Padme Hum / Namokar Mantra" },
    { id: "universal", label: "Universal · Thank You Divine / Peace & Gratitude" }
  ];

  function normalizeDeg(d) {
    let x = Number(d) % 360;
    if (isNaN(x)) x = 0;
    return x < 0 ? x + 360 : x;
  }

  function zoneForDegree(deg) {
    const d = normalizeDeg(deg);
    const idx = Math.floor(((d + 11.25) % 360) / 22.5);
    return VASTU_16_ZONES[idx] || VASTU_16_ZONES[0];
  }

  function entryGateForDegree(deg) {
    // Exact WeakVastuAuditEngine.kt formula:
    // North = 315°–45° (N1–N8), East = 45°–135° (E1–E8), South = 135°–225° (S1–S8), West = 225°–315° (W1–W8)
    const d = normalizeDeg(deg);
    const shifted = (d + 45) % 360;
    const idx = Math.min(31, Math.max(0, Math.floor(shifted / 11.25)));
    return VASTU_32_GATES[idx] || VASTU_32_GATES[0];
  }

  // Exact KP Sub-Lord Nakshatras (27) & Vimshottari proportion
  const KP_NAKSHATRAS = [
    "Ashwini","Bharani","Krittika","Rohini","Mrigashira","Ardra","Punarvasu","Pushya","Ashlesha",
    "Magha","Purva Phalguni","Uttara Phalguni","Hasta","Chitra","Swati","Vishakha","Anuradha","Jyeshtha",
    "Mula","Purva Ashadha","Uttara Ashadha","Shravana","Dhanishta","Shatabhisha","Purva Bhadrapada","Uttara Bhadrapada","Revati"
  ];
  const VIM_ORDER = ["Ketu","Venus","Sun","Moon","Mars","Rahu","Jupiter","Saturn","Mercury"];
  const VIM_YEARS = { Ketu:7, Venus:20, Sun:6, Moon:10, Mars:7, Rahu:18, Jupiter:16, Saturn:19, Mercury:17 };
  const SIGN_LORDS = ["Mars","Venus","Mercury","Moon","Sun","Mercury","Venus","Mars","Jupiter","Saturn","Saturn","Jupiter"];

  function kpSubDetails(lonDeg) {
    const l = normalizeDeg(lonDeg);
    const signIdx = Math.floor(l / 30);
    const degInSign = l % 30;
    const nakSpan = 360 / 27;
    const nakIdx = Math.floor(l / nakSpan) % 27;
    const posInNak = l - nakIdx * nakSpan;
    const pada = Math.floor(posInNak / (nakSpan / 4)) + 1;
    const starLord = VIM_ORDER[nakIdx % 9];
    let acc = 0, subLord = starLord;
    for (let i = 0; i < 9; i++) {
      const lord = VIM_ORDER[(nakIdx + i) % 9];
      acc += (VIM_YEARS[lord] / 120) * nakSpan;
      if (posInNak <= acc + 1e-6) { subLord = lord; break; }
    }
    return { signIdx, sign: SIGNS[signIdx], degInSign: degInSign.toFixed(1), signLord: SIGN_LORDS[signIdx], nakshatra: KP_NAKSHATRAS[nakIdx], pada, starLord, subLord };
  }

  // Exact Android 4-Part KP Sub-Lord Predictive Report (WeakKundliReportEngine.kt + EphemerisEngine.kt parity)
  function buildAndroidKundliReport(params) {
    if (global.AstrolabeEphemeris && global.AstrolabeEphemeris.buildAndroidKundliReport) {
      return global.AstrolabeEphemeris.buildAndroidKundliReport(params || {});
    }
    const fullName = (params.fullName || "Client").trim();
    const dob = params.dob || "1990-05-14";
    const time = params.time || "08:30 AM";
    const place = params.place || "Chandigarh";
    const gender = params.gender || "Male";
    const birthDateAccuracy = params.birthDateAccuracy || "Accurate";
    const seedStr = `${fullName}|${dob}|${time}|${place}|${gender}`;
    const rng = mulberry32(javaHash(seedStr));
    const ascLon = rng() * 360;
    const ascInfo = kpSubDetails(ascLon);

    const planets = PLANETS.map((p, idx) => {
      const lon = normalizeDeg(ascLon + idx * 38.4 + rng() * 31);
      const kp = kpSubDetails(lon);
      const house = ((kp.signIdx - ascInfo.signIdx + 12) % 12) + 1;
      const score = Math.round(28 + rng() * 68);
      const isProblem = score < 50;
      const roleTag = isProblem ? "Needs Balance" : (score >= 68 ? "Strong Support" : "Moderate");
      return {
        id: `PL-${idx + 1}`, planet: p, house, houseDomain: BHAVAS[house - 1],
        sign: kp.sign, degInSign: kp.degInSign, signLord: kp.signLord,
        nakshatra: kp.nakshatra, pada: kp.pada, starLord: kp.starLord, subLord: kp.subLord,
        score, isProblem, status: roleTag,
        summary: isProblem
          ? `${p} in H${house} (${BHAVAS[house - 1]}) ruled by sub-lord ${kp.subLord} creates intermittent delays & pressure.`
          : `${p} in H${house} (${kp.sign}, Sub-Lord ${kp.subLord}) offers supportive foundation for ${BHAVAS[house - 1].toLowerCase()}.`
      };
    });

    const bhavaItems = BHAVAS.map((label, i) => {
      const cuspLon = normalizeDeg(ascLon + i * 30);
      const kp = kpSubDetails(cuspLon);
      const occupants = planets.filter((p) => p.house === i + 1).map((p) => p.planet);
      const score = Math.round(30 + rng() * 64);
      return {
        house: i + 1, label, sign: kp.sign, signLord: kp.signLord,
        nakshatra: kp.nakshatra, pada: kp.pada, starLord: kp.starLord, subLord: kp.subLord,
        occupants: occupants.length ? occupants.join(", ") : "Empty (ruled by " + kp.signLord + ")",
        score, isProblem: score < 50,
        status: score >= 65 ? "Green / Strong" : (score < 50 ? "Red / Weak" : "Moderate")
      };
    });

    // 2. Mahadasha -> Antardasha -> Shukshma
    const mLord = VIM_ORDER[Math.floor(rng() * 9)];
    const aLord = VIM_ORDER[Math.floor(rng() * 9)];
    const sLord = VIM_ORDER[Math.floor(rng() * 9)];
    const dashaFindings = [
      { id: "DS-1", level: "Mahadasha", lord: mLord, period: "Active Multi-Year Cycle", score: Math.round(35 + rng() * 58), isProblem: false, detail: `${mLord} Mahadasha sets the major karmic theme for career, family & mind.` },
      { id: "DS-2", level: "Antardasha", lord: aLord, period: "Active Sub-Period", score: Math.round(32 + rng() * 58), isProblem: false, detail: `${aLord} Antardasha triggers focused results in ${BHAVAS[(Math.floor(rng()*12))]}.` },
      { id: "DS-3", level: "Shukshma Dasha", lord: sLord, period: "Active Micro-Window", score: Math.round(30 + rng() * 60), isProblem: false, detail: `${sLord} Shukshma influences short-term decisions, mood & cash liquidity.` }
    ].map((d) => ({ ...d, isProblem: d.score < 50 }));

    // 3. Varshaphal (Solar Return, Muntha & Mudda Dasha)
    const birthYear = Number(String(dob).slice(0, 4)) || 1990;
    const varshaphalYear = new Date().getFullYear();
    const age = Math.max(1, varshaphalYear - birthYear);
    const munthaSignIdx = (ascInfo.signIdx + age) % 12;
    const munthaHouse = (age % 12) + 1;
    const varshaphalFindings = [
      { id: "VP-1", title: `Muntha in ${SIGNS[munthaSignIdx]} (House ${munthaHouse})`, score: Math.round(36 + rng() * 58), detail: `Annual theme highlights ${BHAVAS[munthaHouse - 1]} with focus on steady planning.` },
      { id: "VP-2", title: `Varshaphal Year Lord: ${SIGN_LORDS[munthaSignIdx]}`, score: Math.round(34 + rng() * 58), detail: `Solar Return year ${varshaphalYear} activates decisions linked to House ${munthaHouse}.` },
      { id: "VP-3", title: `Mudda Dasha: ${VIM_ORDER[(age + 2) % 9]} → ${VIM_ORDER[(age + 4) % 9]}`, score: Math.round(30 + rng() * 62), detail: `Next 90-day Mudda window urges disciplined spending and calm communication.` }
    ].map((v) => ({ ...v, isProblem: v.score < 50 }));

    // 4. Current Transits (Gochar from Lagna)
    const transitFindings = [
      { id: "TR-1", planet: "Saturn (Shani)", fromLagna: `House ${((Math.floor(rng()*12)) + 1)}`, score: Math.round(32 + rng() * 56), detail: "Tests patience, discipline, debt management & steady work ethic." },
      { id: "TR-2", planet: "Jupiter (Guru)", fromLagna: `House ${((Math.floor(rng()*12)) + 1)}`, score: Math.round(48 + rng() * 48), detail: "Brings mentors, family guidance, wisdom & recovery paths." },
      { id: "TR-3", planet: "Rahu–Ketu Axis", fromLagna: `H${((Math.floor(rng()*6)) + 1)} / H${((Math.floor(rng()*6)) + 7)}`, score: Math.round(28 + rng() * 55), detail: "Amplifies sudden desire, restlessness & karmic detachment lessons." },
      { id: "TR-4", planet: "Mars & Venus Gochar", fromLagna: `Active Aspect`, score: Math.round(40 + rng() * 52), detail: "Governs short-term cashflow, drive, and domestic harmony." }
    ].map((t) => ({ ...t, isProblem: t.score < 50 }));

    const redProblems = [];
    bhavaItems.filter((b) => b.isProblem).forEach((b) => {
      redProblems.push({
        id: `PROB-H${b.house}`, source: "Bhava / Natal",
        title: `House ${b.house}: ${b.label} (${b.sign}) — Weak (${b.score}%)`,
        detail: `Sub-Lord ${b.subLord} / ${b.occupants}. Pressure or delay noted in ${b.label.toLowerCase()}.`,
        remedy: `Balance ${b.signLord} with targeted Lal Kitab Upay & 108 daily Naam Jaap.`
      });
    });
    planets.filter((p) => p.isProblem).slice(0, 4).forEach((p) => {
      redProblems.push({
        id: `PROB-${p.planet}`, source: "Planet / KP",
        title: `${p.planet} in H${p.house} (${p.nakshatra} Pada ${p.pada}) — Weak (${p.score}%)`,
        detail: p.summary,
        remedy: `Strengthen ${p.planet} via weekly charity, sunrise copper water & disciplined routine.`
      });
    });
    if (dashaFindings.some((d) => d.isProblem)) {
      const df = dashaFindings.find((d) => d.isProblem);
      redProblems.push({ id: "PROB-DASHA", source: "Dasha", title: `${df.level}: ${df.lord} Pressure (${df.score}%)`, detail: df.detail, remedy: `Maintain consistency during ${df.lord} cycle with calm evening Jaap.` });
    }
    if (!redProblems.length) {
      redProblems.push({ id: "PROB-BAL", source: "Overall", title: "Minor Karmic Fluctuations Only", detail: "Chart is largely balanced; periodic transit caution advised.", remedy: "Continue daily 108 Naam Jaap & monthly Panchang alignment." });
    }

    const greenSupports = bhavaItems.filter((b) => b.score >= 62).slice(0, 5).map((b) => ({
      title: `House ${b.house}: ${b.label} — Strong (${b.score}%)`,
      detail: `${b.sign} (Sub-Lord ${b.subLord}) supports steady results.`
    }));

    const avg = (arr) => Math.round(arr.reduce((a, x) => a + x.score, 0) / Math.max(1, arr.length));
    const sections = [
      { name: "1. Natal / 12 Bhavas", pct: avg(bhavaItems) },
      { name: "2. Mahadasha / Antardasha", pct: avg(dashaFindings) },
      { name: "3. Varshaphal (Solar Return)", pct: avg(varshaphalFindings) },
      { name: "4. Current Transits (Gochar)", pct: avg(transitFindings) }
    ];
    const balancePct = Math.round(sections.reduce((a, s) => a + s.pct, 0) / sections.length);
    const remedies = [
      `Daily 108 Natural-Hand Naam Jaap (18 points × 2 hands × 3 cycles) for ${mLord}–${aLord} balance.`,
      `Offer water to the rising Sun in a copper vessel each morning to strengthen Lagna (${ascInfo.sign}).`,
      `Lal Kitab Upay: Keep a clean saffron/yellow cloth or donate chana dal on Thursdays for Guru stability.`,
      `Saturday evening: Light a mustard oil diya facing West to calm Saturn (${transitFindings[0].fromLagna}) pressure.`,
      `Respect parents & keep your home's North-East clean, bright & clutter-free for Moon/Jupiter grace.`
    ];

    return {
      reportType: "KUNDLI_ANDROID",
      id: `RPT-KND-${Date.now()}-${Math.floor(rng() * 900 + 100)}`,
      createdAtMillis: Date.now(),
      fullName, dob, time, place, gender, birthDateAccuracy,
      promoterMode: params.promoterMode || "SELF",
      promoterId: params.promoterId || "SELF",
      ascendant: `${ascInfo.sign} (${ascInfo.degInSign}° · Sub-Lord ${ascInfo.subLord})`,
      moonSign: `${planets[1].sign} (${planets[1].nakshatra} P${planets[1].pada})`,
      dashaSummary: `${mLord} MD → ${aLord} AD → ${sLord} SD`,
      balancePct, redPct: 100 - balancePct,
      redCount: redProblems.length, greenCount: greenSupports.length,
      sections, planets, bhavaItems, dashaFindings,
      varshaphalYear, munthaSign: `${SIGNS[munthaSignIdx]} (H${munthaHouse})`,
      varshaphalFindings, transitFindings,
      redProblems, greenSupports, remedies
    };
  }

  // ---- Exact Android WeakVastuAuditEngine.kt Helpers ----
  function vastuColorForZone(zoneCode) {
    const z = String(zoneCode || "").toUpperCase();
    if (["N", "NNE", "NNW", "NE"].includes(z)) return "White"; // NOT Blue (Android rule)
    if (["ENE", "E", "ESE"].includes(z)) return "Green";
    if (["SE", "SSE", "S"].includes(z)) return "Red";
    if (["SSW", "SW", "WSW"].includes(z)) return "Yellow";
    return "White"; // W, WNW, NW
  }

  function vastuMetalForZone(zoneCode) {
    const z = String(zoneCode || "").toUpperCase();
    if (["N", "NNE", "NNW", "NE"].includes(z)) return "Aluminium";
    if (["ENE", "E", "ESE"].includes(z)) return "S.Steel";
    if (["SE", "SSE", "S"].includes(z)) return "Copper";
    if (["SSW", "SW", "WSW"].includes(z)) return "Brass";
    return "Iron"; // W, WNW, NW
  }

  function vastuTapeForElement(elementEn) {
    const el = String(elementEn || "");
    if (el.startsWith("Water")) return "white (or aluminium)";
    if (el.startsWith("Air")) return "green (or stainless steel)";
    if (el.startsWith("Fire")) return "red (or copper)";
    if (el.startsWith("Earth")) return "yellow (or brass)";
    return "white (or iron)";
  }

  function vastuSwastikForSide(side) {
    const s = String(side || "").toUpperCase();
    if (s === "N") return "Aluminium Swastik";
    if (s === "E") return "Stainless Steel Swastik";
    if (s === "S") return "Copper Swastik";
    return "Brass Swastik";
  }

  function vastuVirtualOpenerForSide(side) {
    const s = String(side || "").toUpperCase();
    if (s === "N") return "North N3-N4";
    if (s === "E") return "East E3-E4";
    if (s === "S") return "South S3-S4";
    return "West W3-W4";
  }

  function vastuSideFromZone(zoneCode) {
    const z = String(zoneCode || "").toUpperCase();
    if (["NNW", "N", "NNE", "NE"].includes(z)) return "N";
    if (["ENE", "E", "ESE"].includes(z)) return "E";
    if (["SE", "SSE", "S", "SSW"].includes(z)) return "S";
    return "W";
  }

  function isVastuNonGroundFloor(floor) {
    const f = String(floor || "").trim().toLowerCase();
    if (!f) return false;
    return !["ground", "ground floor", "gf", "g", "0", "भूतल"].includes(f);
  }

  function isStrongVastuNegativity(f) {
    if (!f || !f.isProblem) return false;
    const z = String(f.zoneCode || "").toUpperCase();
    const t = f.typeId;
    if (t === "TOILET") return ["NE", "NNE", "N", "SW", "SE", "E"].includes(z);
    if (t === "HEAVY_GOODS") return ["N", "NNE", "NE", "ENE", "E"].includes(z);
    if (t === "KITCHEN_BURNER") return ["N", "NNE", "NE", "SW"].includes(z);
    if (t === "CORNER_CUT") return ["NE", "SW", "N", "SE"].includes(z);
    if (t === "MANDIR") return ["SSW", "SW", "WNW"].includes(z);
    if (t === "MAIN_ENTRY" || t === "OTHER_ENTRY") {
      return f.gateStatus === "INAUSPICIOUS" && ["S", "SSW", "SW", "SE", "WNW"].includes(z);
    }
    if (t === "STAIRS") {
      const def = VASTU_ITEM_TYPES.find((x) => x.id === "STAIRS");
      return ["NE", "NNE", "N"].includes(z) || (f.stairsDirection === "ANTICLOCKWISE" && def && def.avoidZones.includes(z));
    }
    return false;
  }

  function favorableOptionsForVastuType(typeId) {
    const def = VASTU_ITEM_TYPES.find((t) => t.id === typeId);
    if (!def) return [];
    if (def.isEntryGate) {
      return VASTU_32_GATES
        .filter((g) => g.status === "AUSPICIOUS")
        .map((g) => ({
          labelEn: `${g.code} · ${g.deityEn} (${g.side})`,
          labelHi: `${g.code} · ${g.deityHi} (${g.side})`,
          degreeRangeText: g.degreeRange,
          centerDegree: g.centerDeg,
          priorityRank: ["N4", "E4", "S4", "W4"].includes(g.code) ? 1 : 2,
          reasonEn: g.consequenceEn,
          reasonHi: g.consequenceHi
        }))
        .sort((a, b) => a.priorityRank - b.priorityRank);
    }
    return (def.idealZones || []).map((code, idx) => {
      const z = VASTU_16_ZONES.find((x) => x.code === code);
      if (!z) return null;
      return {
        labelEn: `${z.code} · ${z.nameEn}`,
        labelHi: `${z.code} · ${z.nameHi}`,
        degreeRangeText: z.degrees,
        centerDegree: z.deg,
        priorityRank: idx + 1,
        reasonEn: `${z.attributeEn} (${z.elementEn}) — ${z.tipEn}`,
        reasonHi: `${z.attributeHi} (${z.elementHi}) — ${z.tipHi}`
      };
    }).filter(Boolean);
  }

  function buildRequiredVastuProductsList(findings) {
    const items = [];
    (findings || []).filter((f) => f.isProblem).forEach((f) => {
      const zoneCode = f.zoneCode;
      const color = vastuColorForZone(zoneCode);
      const metal = vastuMetalForZone(zoneCode);
      const side = f.gateSide || vastuSideFromZone(zoneCode);
      const t = f.typeId;
      const titleHi = f.titleHi || t;

      if (t === "HEAVY_GOODS") {
        items.push({
          id: `heavy_${f.id}`, findingId: f.id, categoryId: "triangle_plate_9", categoryTitle: "9 Triangle Plate",
          productName: "9 Triangle Plate (3×3 in)", varietyLabel: color, quantity: 2, directionCode: zoneCode,
          reasonEn: `${f.itemLabel} in ${zoneCode} — first shift to SW (225°). If shifting is not possible, install 2 pcs of ${color} 9 Triangle Plate.`,
          reasonHi: `${zoneCode} में भारी सामान — पहले दक्षिण-पश्चिम (SW · 225°) में शिफ्ट करें। संभव न हो तो 2 नग ${color} 9 त्रिकोण प्लेट लगाएँ।`,
          optionNote: "Fallback if shifting is not possible", isFallbackIfCantShift: true, isUniversal: false, isStrongNegativity: false
        });
      } else if (["MIRROR", "INVERTER", "STUDY_TABLE", "PARKING"].includes(t)) {
        items.push({
          id: `plate1_${f.id}`, findingId: f.id, categoryId: "triangle_plate_9", categoryTitle: "9 Triangle Plate",
          productName: "9 Triangle Plate (3×3 in)", varietyLabel: color, quantity: 1, directionCode: zoneCode,
          reasonEn: `${f.itemLabel} in wrong zone ${zoneCode} — place 1 pc nearby in ${color} color.`,
          reasonHi: `गलत दिशा ${zoneCode} में ${titleHi} — पास में 1 नग ${color} 9 त्रिकोण प्लेट लगाएँ।`,
          optionNote: "", isFallbackIfCantShift: false, isUniversal: false, isStrongNegativity: false
        });
      } else if (["BATHROOM_TAPS", "KITCHEN_TAPS", "TOILET"].includes(t)) {
        items.push({
          id: `plate2_${f.id}`, findingId: f.id, categoryId: "triangle_plate_9", categoryTitle: "9 Triangle Plate",
          productName: "9 Triangle Plate (3×3 in)", varietyLabel: color, quantity: 2, directionCode: zoneCode,
          reasonEn: `${f.itemLabel} in wrong zone ${zoneCode} — install 2 pcs in ${color} color.`,
          reasonHi: `गलत दिशा ${zoneCode} में ${titleHi} — 2 नग ${color} 9 त्रिकोण प्लेट लगाएँ।`,
          optionNote: "", isFallbackIfCantShift: false, isUniversal: false, isStrongNegativity: false
        });
      } else if (["KITCHEN_BURNER", "BEDROOM"].includes(t)) {
        items.push({
          id: `plate4_${f.id}`, findingId: f.id, categoryId: "triangle_plate_9", categoryTitle: "9 Triangle Plate",
          productName: "9 Triangle Plate (3×3 in)", varietyLabel: color, quantity: 4, directionCode: zoneCode,
          reasonEn: `${f.itemLabel} in wrong zone ${zoneCode} — install 4 pcs in ${color} color.`,
          reasonHi: `गलत दिशा ${zoneCode} में ${titleHi} — 4 नग ${color} 9 त्रिकोण प्लेट लगाएँ।`,
          optionNote: "", isFallbackIfCantShift: false, isUniversal: false, isStrongNegativity: false
        });
      } else if (t === "MANDIR") {
        items.push({
          id: `pyr81_${f.id}`, findingId: f.id, categoryId: "triangle_pyramid_81_3x3", categoryTitle: "81 Triangle Pyramid (3×3)",
          productName: "81 Triangle Pyramid (3×3 in)", varietyLabel: color, quantity: 2, directionCode: zoneCode,
          reasonEn: `Wrong Puja / Mandir place in ${zoneCode} — place 2 pcs in ${color} color.`,
          reasonHi: `गलत दिशा ${zoneCode} में पूजा स्थान/मंदिर — 2 नग ${color} 81 त्रिकोण पिरामिड (3×3) लगाएँ।`,
          optionNote: "", isFallbackIfCantShift: false, isUniversal: false, isStrongNegativity: false
        });
      } else if (t === "MAIN_ENTRY" || t === "OTHER_ENTRY") {
        const sideMetal = side === "N" ? "Aluminium" : (side === "E" ? "S.Steel" : (side === "S" ? "Copper" : "Iron"));
        const openerVariety = vastuVirtualOpenerForSide(side);
        const pairedSwastik = vastuSwastikForSide(side);
        const gateRef = f.gateCode || zoneCode;
        items.push({
          id: `strip_${f.id}`, findingId: f.id, categoryId: "vastu_strips", categoryTitle: "Vastu Strips",
          productName: "Vastu Strips (8 ft · 0.3 mm)", varietyLabel: sideMetal, quantity: 2, directionCode: gateRef,
          reasonEn: `Defective ${f.itemLabel} (${gateRef}) — block using 2 pcs ${sideMetal} Vastu Strips.`,
          reasonHi: `दोषपूर्ण ${titleHi} (${gateRef}) — 2 नग ${sideMetal} वास्तु स्ट्रिप से ब्लॉक करें।`,
          optionNote: "", isFallbackIfCantShift: false, isUniversal: false, isStrongNegativity: false
        });
        items.push({
          id: `opener_${f.id}`, findingId: f.id, categoryId: "virtual_entry_opener", categoryTitle: "Virtual Entry Opener",
          productName: "Virtual Entry Opener", varietyLabel: openerVariety, quantity: 1, directionCode: openerVariety,
          reasonEn: `Open auspicious energy for defective ${f.itemLabel} (${gateRef}) paired with ${pairedSwastik}.`,
          reasonHi: `दोषपूर्ण द्वार (${gateRef}) हेतु ${openerVariety} वर्चुअल एंट्री ओपनर + ${pairedSwastik} लगाएँ।`,
          optionNote: `Pair with ${pairedSwastik} (Non-Frame or Framed)`, isFallbackIfCantShift: false, isUniversal: false, isStrongNegativity: false
        });
      } else if (t === "CORNER_CUT" || t === "CORNER_EXTENDED") {
        const defectLabel = t === "CORNER_CUT" ? "Corner Cut" : "Corner Extended";
        items.push({
          id: `wire_${f.id}`, findingId: f.id, categoryId: "vastu_wire", categoryTitle: "Vastu Wire",
          productName: "Vastu Wire (20 ft · 0.3 mm)", varietyLabel: metal, quantity: 1, directionCode: zoneCode,
          reasonEn: `${defectLabel} in ${zoneCode} — install 1 pc ${metal} Vastu Wire to balance boundary energy.`,
          reasonHi: `${zoneCode} में ${titleHi} — सीमा संतुलन के लिए 1 नग ${metal} वास्तु वायर लगाएँ।`,
          optionNote: "", isFallbackIfCantShift: false, isUniversal: false, isStrongNegativity: false
        });
      }

      if (isStrongVastuNegativity(f)) {
        items.push({
          id: `helix_${f.id}`, findingId: f.id, categoryId: "metal_helix", categoryTitle: "Metal Helix",
          productName: "Metal Helix", varietyLabel: metal, quantity: 1, directionCode: zoneCode,
          reasonEn: `Strong negativity (${f.itemLabel} in ${zoneCode}) — install 1 pc ${metal} Metal Helix.`,
          reasonHi: `गंभीर नकारात्मकता (${zoneCode} में ${titleHi}) — 1 नग ${metal} मेटल हेलिक्स लगाएँ।`,
          optionNote: "Strong negativity remedy (Metal Helix)", isFallbackIfCantShift: false, isUniversal: false, isStrongNegativity: true
        });
      }
    });

    // Universal recommendation for EVERY client: 4 Swastik for the 4 auspicious entry gate directions
    [
      ["N", "North N3-N4", "Aluminium Swastik"],
      ["E", "East E3-E4", "Stainless Steel Swastik"],
      ["S", "South S3-S4", "Copper Swastik"],
      ["W", "West W3-W4", "Brass Swastik"]
    ].forEach(([side, gateDir, variety]) => {
      items.push({
        id: `universal_swastik_${side}`, categoryId: "swastik_non_frame",
        categoryTitle: "Swastik (Non Frame / Framed)", productName: "Swastik — Auspicious Gate",
        varietyLabel: variety, quantity: 1, directionCode: gateDir,
        reasonEn: `Recommended for everyone at auspicious entry ${gateDir} (total 4 Swastiks for home).`,
        reasonHi: `सभी घरों के लिए शुभ द्वार ${gateDir} पर 1 स्वास्तिक (कुल 4 स्वास्तिक)।`,
        optionNote: "Both options available: Non-Frame & Framed",
        isFallbackIfCantShift: false, isUniversal: true, isStrongNegativity: false
      });
    });

    return items;
  }

  function _vastuGateRemedies(gate, zone) {
    if (gate.status === "AUSPICIOUS") {
      return [
        "Keep threshold clean, well-lit, and decorate with fresh mango-leaf toran or brass Swastika.",
        `Maintain open light energy in ${zone.code}; keep zone clutter-free for uninterrupted ${zone.attributeEn}.`,
        `Place a healthy green plant or welcome mat matching ${zone.elementEn} colors (${zone.colorsEn}).`
      ];
    }
    const stripColor = gate.side === "N" ? "white or aluminium" : (gate.side === "E" ? "green or stainless steel" : (gate.side === "S" ? "red/copper" : "white/iron"));
    const pairedSwastik = vastuSwastikForSide(gate.side);
    const openerVar = vastuVirtualOpenerForSide(gate.side);
    return [
      `Install 4 auspicious Swastiks (N3-N4 Aluminium, E3-E4 S.Steel, S3-S4 Copper, W3-W4 Brass — Non-Frame or Framed). For ${gate.code}, pair ${openerVar} Virtual Entry Opener with ${pairedSwastik}.`,
      `Apply 2 pcs ${stripColor} Vastu Strips (8 ft · 0.3 mm) under the door frame to block ${gate.code} ${gate.deityEn} without breaking walls.`,
      "Hang a small convex Bagua mirror outside or place a 6-rod metal wind chime / salt bowl by the doorway to deflect negative Chi."
    ];
  }

  function _vastuItemRemedies(def, zone, isProblem, antiClockwiseStairs) {
    if (!isProblem) {
      return [
        `Keep ${def.titleEn} neat, bright, and free of leakage or clutter to sustain Vedic harmony in ${zone.code}.`,
        `Reinforce with ${vastuColorForZone(zone.code)} accents (${zone.colorsEn}) aligned to ${zone.elementEn}.`,
        "Maintain smooth Chi circulation with fresh air, soft lighting, and balanced décor."
      ];
    }
    const tape = vastuTapeForElement(zone.elementEn);
    const plateColor = vastuColorForZone(zone.code);
    const wireMetal = vastuMetalForZone(zone.code);
    const t = def.id;
    let vedic;
    if (t === "TOILET") vedic = `Keep lid closed & door shut; install 2 pcs ${plateColor} 9 Triangle Plate (3×3) + rock salt bowl.`;
    else if (t === "MANDIR") vedic = `Place 2 pcs ${plateColor} 81 Triangle Pyramid (3×3); ensure idols face East or West and burn camphor daily.`;
    else if (t === "KITCHEN_BURNER") vedic = `Cook facing East; install 4 pcs ${plateColor} 9 Triangle Plate (3×3) to balance Fire in ${zone.code}.`;
    else if (t === "BATHROOM_TAPS" || t === "KITCHEN_TAPS") vedic = `Stop any dripping immediately and install 2 pcs ${plateColor} 9 Triangle Plate (3×3).`;
    else if (t === "BEDROOM") vedic = `Install 4 pcs ${plateColor} 9 Triangle Plate (3×3) under/near the Bed and avoid head toward North.`;
    else if (t === "WATER_TANK") vedic = `Keep tank tightly covered and leak-free; paint outer rim in ${plateColor}.`;
    else if (t === "MIRROR") vedic = `Install 1 pc ${plateColor} 9 Triangle Plate (3×3) nearby; cover mirror at night if facing bed.`;
    else if (t === "INVERTER") vedic = `Install 1 pc ${plateColor} 9 Triangle Plate (3×3) nearby to balance electrical fire energy.`;
    else if (t === "STUDY_TABLE" || t === "PARKING") vedic = `Install 1 pc ${plateColor} 9 Triangle Plate (3×3) in ${zone.code} to stabilize focus and movement.`;
    else if (t === "STAIRS") vedic = antiClockwiseStairs ? "Install a pair of copper pyramids or bright warm lamps at every turn to lift descending Prana." : "Keep stairs clean, brightly lit, and free from storage underneath.";
    else if (t === "HEAVY_GOODS") vedic = `Shift heavy goods to SW (225°) using the compass arrow guide. If not possible, install 2 pcs ${plateColor} 9 Triangle Plate (3×3).`;
    else if (t === "STORE") vedic = "Shift heaviest items toward SW/S/W; declutter unused broken objects immediately.";
    else if (t === "CORNER_EXTENDED") vedic = `Install 1 pc ${wireMetal} Vastu Wire (20 ft · 0.3 mm) along the ${zone.code} boundary line to square off excess corner.`;
    else if (t === "CORNER_CUT") vedic = `Install 1 pc ${wireMetal} Vastu Wire (20 ft · 0.3 mm) along the cut edge and keep ${zone.code} bright to restore missing energy.`;
    else vedic = `Keep ${def.titleEn} spotless and energized with a mild brass diya/lamp aligned to ${zone.code}.`;

    const hasHelix = (
      (t === "TOILET" && ["NE", "NNE", "N", "SW", "SE", "E"].includes(zone.code)) ||
      (t === "HEAVY_GOODS" && ["N", "NNE", "NE", "ENE", "E"].includes(zone.code)) ||
      (t === "KITCHEN_BURNER" && ["N", "NNE", "NE", "SW"].includes(zone.code)) ||
      (t === "CORNER_CUT" && ["NE", "SW", "N", "SE"].includes(zone.code))
    );
    const helixExtra = hasHelix ? ` Strong negativity detected: also add 1 pc ${wireMetal} Metal Helix.` : "";

    let maha;
    if (t === "TOILET") maha = `Apply a 3-sided ${tape} tape strip around the toilet seat base plus 2 pcs ${plateColor} 9 Triangle Plate.${helixExtra}`;
    else if (t === "KITCHEN_BURNER") maha = `Place 4 pcs ${plateColor} 9 Triangle Plate with a balancing stone slab beneath the burner.${helixExtra}`;
    else if (t === "STAIRS") maha = `Place a ${tape} balancing strip along the first & last riser and balance ${zone.code} using ${plateColor} tones.${helixExtra}`;
    else if (t === "BEDROOM") maha = `Balance Bed with 4 pcs ${plateColor} 9 Triangle Plate and accent wall in ${plateColor}/${wireMetal}.`;
    else if (t === "CORNER_EXTENDED") maha = `Use 1 pc ${wireMetal} Vastu Wire across the inner line to virtually cut off extended ${zone.code}.`;
    else if (t === "CORNER_CUT") maha = `Use 1 pc ${wireMetal} Vastu Wire along the cut edge and brighten ${zone.code} with ${plateColor} lighting.${helixExtra}`;
    else if (t === "HEAVY_GOODS") maha = `Shift toward SW (225°); if fixed, apply 2 pcs ${plateColor} 9 Triangle Plate.${helixExtra}`;
    else if (t === "MANDIR") maha = `Balance Mandir in ${zone.code} using 2 pcs ${plateColor} 81 Triangle Pyramid (3×3).`;
    else maha = `Use MahaVastu ${plateColor} color balancing (${zone.colorsEn}) and remove anti-element items (${zone.avoidEn}).${helixExtra}`;

    let fengShui;
    if (t === "TOILET") fengShui = "Keep wooden/ceramic jar with salt & lucky bamboo; hang a small faceted crystal sphere on frame.";
    else if (t === "MIRROR") fengShui = "Re-angle mirror to reflect light or plants; use Feng Shui oval wooden frame to soften sharp Chi.";
    else if (t === "STAIRS") fengShui = "Place a small upward-growing plant or warm uplight at the base and hang a faceted crystal at top landing.";
    else if (t === "KITCHEN_BURNER") fengShui = "Add a small wood element (herb pot) between sink and stove to harmonize Water & Fire.";
    else if (t === "INVERTER" || t === "GENERATOR") fengShui = "Place a grounded ceramic pot or smooth river stones nearby to absorb excess electromagnetic Sha Chi.";
    else if (t === "PARKING") fengShui = "Keep lighting strong and pathway clear; use earthy mats to stabilize incoming vehicle Chi.";
    else if (t === "CORNER_EXTENDED") fengShui = `Add balancing ${plateColor} planters or a faceted crystal sphere along the inner boundary to harmonize extended Chi.`;
    else if (t === "CORNER_CUT") fengShui = "Mount a mirror on the cut wall (virtually extending the space) with warm uplight and healthy greenery.";
    else fengShui = `Apply Five-Element Feng Shui cycle using ${plateColor} accents, soft lighting, and decluttering.`;

    return [vedic, maha, fengShui];
  }

  function _renumberVastuItems(rawItems) {
    const totalByKey = {};
    const keyOf = (it) => (it.typeId === "OTHER" ? `OTHER_${String(it.customLabel || "").trim().toLowerCase()}` : it.typeId);
    rawItems.forEach((it) => { const k = keyOf(it); totalByKey[k] = (totalByKey[k] || 0) + 1; });
    const seen = {};
    return rawItems.map((it) => {
      const k = keyOf(it);
      seen[k] = (seen[k] || 0) + 1;
      const finalNum = (totalByKey[k] || 0) > 1 ? seen[k] : 1;
      return { ...it, instanceNumber: finalNum };
    });
  }

  function _computeVastuCharts(findings) {
    const eightRanges = [
      { dir: "N", ranges: [[337.5, 360], [0, 22.5]], color: "#64B5F6" },
      { dir: "NE", ranges: [[22.5, 67.5]], color: "#26A69A" },
      { dir: "E", ranges: [[67.5, 112.5]], color: "#66BB6A" },
      { dir: "SE", ranges: [[112.5, 157.5]], color: "#E55353" },
      { dir: "S", ranges: [[157.5, 202.5]], color: "#EF5350" },
      { dir: "SW", ranges: [[202.5, 247.5]], color: "#FFC107" },
      { dir: "W", ranges: [[247.5, 292.5]], color: "#90A4AE" },
      { dir: "NW", ranges: [[292.5, 337.5]], color: "#7E57C2" }
    ];
    const radar = eightRanges.map((ax) => {
      const inDir = findings.filter((f) => {
        const d = normalizeDeg(f.degree);
        return ax.ranges.some(([lo, hi]) => d >= lo && d <= hi);
      });
      const good = inDir.filter((f) => !f.isProblem).length;
      const bad = inDir.filter((f) => f.isProblem).length;
      const pct = !inDir.length ? 72 : (bad > good ? 30 : (bad === good ? 56 : 92));
      return { dir: ax.dir, score: pct, color: ax.color };
    });
    const elemDefs = [
      { label: "Water (Jal / जल)", ranges: [[315, 360], [0, 33.75]], color: "#42A5F5" },
      { label: "Air (Vayu / वायु)", ranges: [[33.75, 112.5]], color: "#66BB6A" },
      { label: "Fire (Agni / अग्नि)", ranges: [[112.5, 168.75]], color: "#E55353" },
      { label: "Earth (Prithvi / पृथ्वी)", ranges: [[168.75, 247.5]], color: "#FFC107" },
      { label: "Space (Akash / आकाश)", ranges: [[247.5, 315]], color: "#B39DDB" }
    ];
    const panchtatvaBars = elemDefs.map((el) => {
      const inElem = findings.filter((f) => {
        const d = normalizeDeg(f.degree);
        return el.ranges.some(([lo, hi]) => d >= lo && d <= hi);
      });
      const bad = inElem.filter((f) => f.isProblem).length;
      const good = inElem.filter((f) => !f.isProblem).length;
      const pct = !inElem.length ? 78 : (bad === 0 ? 94 : (good === 0 ? 32 : Math.max(28, Math.min(92, 52 + (good - bad) * 14))));
      return { label: el.label, subtitle: !inElem.length ? "No defects logged" : `${good} balanced · ${bad} defect(s)`, scorePercent: pct, color: el.color };
    });
    return { radar, panchtatvaBars };
  }

  // Exact Android 16-Direction & 32-Entry Vastu Audit Engine (WeakVastuAuditEngine.kt parity)
  function buildAndroidVastuReport(formData, checkedItems) {
    const fd = formData || {};
    const cleanItems = (checkedItems || []).filter((it) => it && it.degree !== "" && it.degree !== null && !isNaN(Number(it.degree)));
    const seeded = cleanItems.length ? cleanItems : [{ typeId: "MAIN_ENTRY", customLabel: "", degree: 90, instanceNumber: 1, stairsDirection: "CLOCKWISE", accuracyIsGreen: true, accuracyLabel: "Manual Physical Compass (0–359°)" }];
    const items = _renumberVastuItems(seeded);
    const findings = [];
    const zoneStats = {};
    VASTU_16_ZONES.forEach((z) => { zoneStats[z.code] = { ...z, status: "Neutral", issues: [], balanced: [] }; });

    items.forEach((it, idx) => {
      const def = VASTU_ITEM_TYPES.find((t) => t.id === it.typeId) || VASTU_ITEM_TYPES[VASTU_ITEM_TYPES.length - 1];
      const deg = normalizeDeg(it.degree);
      const zone = zoneForDegree(deg);
      const gate = def.isEntryGate ? entryGateForDegree(deg) : null;
      const baseLabel = def.id === "OTHER" && it.customLabel ? String(it.customLabel).trim() : def.titleEn;
      const label = (it.instanceNumber > 1 || (def.isRepeatable && baseLabel.toLowerCase() === "toilet seat")) ? `${baseLabel} ${it.instanceNumber}` : baseLabel;
      const accIsGreen = it.accuracyIsGreen !== undefined ? Boolean(it.accuracyIsGreen) : true;
      const accLabel = it.accuracyLabel || (accIsGreen ? "Manual Physical Compass (0–359°)" : "RED · Low Accuracy");

      let isProblem = false;
      let statusTag = "OPTIMAL ZONE";
      let vedic = "";
      let vedicHi = "";
      let maha = "";
      let remedies = ["", "", ""];
      const favOptions = favorableOptionsForVastuType(def.id);

      if (gate) {
        const isBad = gate.status === "INAUSPICIOUS";
        const isMixed = gate.status === "MIXED";
        isProblem = isBad || isMixed;
        statusTag = gate.status === "AUSPICIOUS" ? "AUSPICIOUS GATE" : (isMixed ? "MIXED GATE" : "DEFECTIVE GATE");
        vedic = `${gate.code} ${gate.deityEn} (${gate.deityHi}): ${gate.consequenceEn}`;
        vedicHi = `हिंदी: ${gate.consequenceHi}`;
        maha = `Zone ${zone.code} (${zone.nameEn} / ${zone.nameHi} · ${zone.elementEn}): ${zone.attributeEn} / ${zone.attributeHi}. Gate: ${gate.code} (${gate.statusLabelEn} / ${gate.statusLabelHi}).`;
        remedies = _vastuGateRemedies(gate, zone);
      } else if (def.id === "STAIRS") {
        const anti = it.stairsDirection === "ANTICLOCKWISE";
        const zoneBad = def.avoidZones.includes(zone.code);
        isProblem = anti || zoneBad;
        statusTag = anti && zoneBad ? "HIGH DEFECT (ZONE + TURN)" : (anti ? "ANTICLOCKWISE DEFECT" : (zoneBad ? "ZONE DEFECT" : "BALANCED STAIRS"));
        const turnText = anti ? "Turn: Anticlockwise (Left Turn Ascending)." : "Turn: Clockwise (Right Turn Ascending).";
        vedic = `${turnText} ${anti ? "Anticlockwise stairs disturb Prana flow, causing career delays, fatigue, and family stress." : "Clockwise stairs support smooth ascending energy and steady progress."}${zoneBad ? ` Placed in ${zone.code} (${zone.nameEn}) — heavy stairs block ${zone.attributeEn}.` : ""}`;
        vedicHi = anti ? "वामावर्त (Anticlockwise) सीढ़ियाँ प्राण ऊर्जा में बाधा डालती हैं।" : "दक्षिणावर्त (Clockwise) सीढ़ियाँ शुभ प्रगति देती हैं।";
        maha = `16-Zone ${zone.code} (${zone.elementEn}): ${isProblem ? `Creates imbalance in ${zone.attributeEn}.` : `Supports stability and grounding in ${zone.attributeEn}.`}`;
        remedies = _vastuItemRemedies(def, zone, isProblem, anti);
      } else if (def.id === "CORNER_EXTENDED" || def.id === "CORNER_CUT") {
        const isExt = def.id === "CORNER_EXTENDED";
        const isAuspExt = isExt && def.idealZones.includes(zone.code);
        isProblem = !isAuspExt;
        statusTag = isAuspExt ? "AUSPICIOUS EXTENSION" : (isExt ? "EXTENSION DEFECT" : "CORNER CUT DEFECT");
        if (isAuspExt) {
          vedic = `Extended ${zone.nameEn} (${zone.code}) is auspicious in Vedic Vastu — enhances wisdom, clarity, prosperity, and divine blessings.`;
          vedicHi = `हिंदी: ${zone.nameHi} (${zone.code}) बढ़ा हुआ शुभ माना जाता है — ज्ञान, समृद्धि और सकारात्मक ऊर्जा बढ़ाता है।`;
        } else if (isExt) {
          vedic = `Extended ${zone.nameEn} (${zone.code}) creates excess ${zone.elementEn} energy and disturbs balance of ${zone.attributeEn}.`;
          vedicHi = `हिंदी: ${zone.nameHi} (${zone.code}) बढ़ा होने से ${zone.elementHi} तत्व असंतुलित होता है और ${zone.attributeHi} प्रभावित होता है।`;
        } else {
          vedic = `Cut/Missing ${zone.nameEn} (${zone.code}) weakens ${zone.elementEn} energy and creates deficiency in ${zone.attributeEn}.`;
          vedicHi = `हिंदी: ${zone.nameHi} (${zone.code}) कटा या गायब होने से ${zone.attributeHi} में कमी और बाधाएँ आती हैं।`;
        }
        maha = `MahaVastu Structural ${zone.code} (${zone.degrees}): ${zone.attributeEn} / ${zone.attributeHi} · Element: ${zone.elementEn} · Balancing colors: ${zone.colorsEn}.`;
        remedies = _vastuItemRemedies(def, zone, isProblem, false);
      } else {
        const isAvoid = def.avoidZones.includes(zone.code);
        const isIdeal = def.idealZones.includes(zone.code);
        isProblem = isAvoid || (!isIdeal && def.id !== "OTHER");
        statusTag = isAvoid ? "CRITICAL DEFECT" : (isIdeal ? "OPTIMAL ZONE" : "MILD IMBALANCE");
        if (isAvoid) {
          vedic = `${label} in ${zone.nameEn} (${zone.code}) clashes with ${zone.elementEn} and disturbs ${zone.attributeEn}.`;
          vedicHi = `हिंदी: ${zone.nameHi} (${zone.code}) में ${def.titleHi} होने से ${zone.attributeHi} प्रभावित होता है।`;
        } else if (isIdeal) {
          vedic = `${label} in ${zone.nameEn} (${zone.code}) harmonizes well with ${zone.elementEn}, enhancing ${zone.attributeEn}.`;
          vedicHi = `हिंदी: ${zone.nameHi} (${zone.code}) में ${def.titleHi} शुभ है और ${zone.attributeHi} बढ़ाता है।`;
        } else {
          vedic = `${label} in ${zone.nameEn} (${zone.code}) is neutral-to-weak; slight adjustment helps align ${zone.attributeEn}.`;
          vedicHi = `हिंदी: ${zone.nameHi} (${zone.code}) में स्थिति मध्यम है; छोटा संतुलन ${zone.attributeHi} सुधारेगा।`;
        }
        maha = `MahaVastu ${zone.code} (${zone.degrees}): ${zone.attributeEn} / ${zone.attributeHi} · Colors / रंग: ${zone.colorsEn}. ${isProblem ? `Avoid / बचें: ${zone.avoidEn} (${zone.avoidHi})` : `${zone.tipEn} | ${zone.tipHi}`}`;
        remedies = _vastuItemRemedies(def, zone, isProblem, false);
      }

      const fObj = {
        id: `VAF-${idx + 1}`, itemLabel: label, typeId: def.id, titleHi: def.titleHi,
        degree: Number(deg.toFixed(1)), accuracyIsGreen: accIsGreen, accuracyLabel: accLabel,
        zoneCode: zone.code, zoneName: zone.nameEn, zoneNameHi: zone.nameHi,
        element: zone.elementEn, elementHi: zone.elementHi, deity: zone.deity,
        focus: zone.attributeEn, focusHi: zone.attributeHi,
        gateCode: gate ? gate.code : "", gateSide: gate ? gate.side : "",
        gateDeity: gate ? gate.deityEn : "", gateDeityHi: gate ? gate.deityHi : "",
        gateStatus: gate ? gate.status : "", gateStatusLabel: gate ? gate.statusLabelEn : "",
        gateAuspicious: gate ? gate.status === "AUSPICIOUS" : null,
        stairsDirection: def.id === "STAIRS" ? (it.stairsDirection || "CLOCKWISE") : "",
        isProblem, statusTag,
        vedic, vedicHi, vedicFull: vedicHi ? `${vedic}\n${vedicHi}` : vedic,
        maha, fengShui: remedies[2],
        remedyVedic: remedies[0], remedyMahaVastu: remedies[1], remedyFengShui: remedies[2],
        favorableOptions: favOptions,
        favDirs: favOptions.slice(0, 4).map((o) => `${o.labelEn} [${o.degreeRangeText}]`)
      };
      fObj.isStrongNegativity = isStrongVastuNegativity(fObj);
      findings.push(fObj);

      if (zoneStats[zone.code]) {
        if (isProblem) { zoneStats[zone.code].status = "Defect"; zoneStats[zone.code].issues.push(label); }
        else { if (zoneStats[zone.code].status !== "Defect") zoneStats[zone.code].status = "Balanced"; zoneStats[zone.code].balanced.push(label); }
      }
    });

    const requiredProductsDetailed = buildRequiredVastuProductsList(findings);
    findings.forEach((f) => {
      f.recommendedProducts = requiredProductsDetailed.filter((p) => !p.isUniversal && (p.findingId === f.id || String(p.id || "").endsWith(`_${f.id}`)));
    });
    const requiredProducts = requiredProductsDetailed.map((p) => `${p.productName} · ${p.varietyLabel} × ${p.quantity} pc${p.quantity > 1 ? "s" : ""} (${p.directionCode})`);
    const { radar, panchtatvaBars } = _computeVastuCharts(findings);

    const redCount = findings.filter((f) => f.isProblem).length;
    const greenCount = findings.filter((f) => !f.isProblem).length;
    const harmonyPct = Math.round((greenCount / Math.max(1, findings.length)) * 100);
    const mainEntry = findings.find((f) => f.typeId === "MAIN_ENTRY") || findings[0];
    const heavyGoodsDefects = findings.filter((f) => f.isProblem && f.typeId === "HEAVY_GOODS");

    return {
      reportType: "VASTU_ANDROID",
      id: `RPT-VST-${Date.now()}-${Math.floor(Math.random() * 900 + 100)}`,
      createdAtMillis: Date.now(),
      fullName: String(fd.name || "Client").trim(),
      houseNo: String(fd.houseNo || "").trim(),
      floor: String(fd.floor || "Ground Floor").trim(),
      isNonGroundFloor: isVastuNonGroundFloor(fd.floor),
      roadColony: String(fd.roadColony || "").trim(),
      city: String(fd.city || "India").trim(),
      state: String(fd.state || "").trim(),
      country: String(fd.country || "India").trim(),
      contactNumber: String(fd.contactNumber || "").trim(),
      promoterMode: fd.promoterMode || "SELF",
      promoterId: fd.promoterId || "SELF",
      entryCode: mainEntry?.gateCode || "—",
      entryDir: mainEntry?.zoneName || "—",
      entryDegree: mainEntry?.degree ?? 0,
      entryGateStatus: mainEntry?.gateStatus || "",
      harmonyPct, redCount, greenCount,
      radar, panchtatvaBars,
      findings,
      pickedItems: items,
      heavyGoodsDefects,
      zones16: Object.values(zoneStats),
      gates32: VASTU_32_GATES.map((g) => ({
        ...g,
        isSelected: findings.some((f) => f.gateCode === g.code)
      })),
      requiredProductsDetailed,
      requiredProducts
    };
  }

  function buildFavorableDirectionsVastuReport(report) {
    const r = report || {};
    const lines = [
      "VASTU FAVORABLE DIRECTIONS & COMPASS DEGREE GUIDE / शुभ दिशाएँ एवं कम्पास डिग्री गाइड",
      `Client / ग्राहक: ${r.fullName || "Client"} | Promoter: ${r.promoterId || "SELF"}`,
      `Total Items Covered / कुल वस्तुएँ: ${(r.findings || []).length}`,
      ""
    ];
    (r.findings || []).forEach((f) => {
      const opts = (f.favorableOptions && f.favorableOptions.length) ? f.favorableOptions : favorableOptionsForVastuType(f.typeId);
      lines.push(`▶ ${f.itemLabel} (${f.titleHi || ""}) — Current / वर्तमान: ${Math.round(f.degree)}° (${f.zoneCode})`);
      if (f.typeId === "STAIRS") lines.push("   ★ Turn / मोड़: Clockwise (दक्षिणावर्त) ascending is auspicious / शुभ है।");
      opts.forEach((opt, i) => {
        lines.push(`   ${i + 1}. ${opt.labelEn} / ${opt.labelHi}  [${opt.degreeRangeText}]`);
        lines.push(`      • ${opt.reasonEn}`);
        lines.push(`      • ${opt.reasonHi}`);
      });
      lines.push("");
    });
    return {
      reportType: "VASTU_FAVORABLE",
      id: `${r.id || "RPT-VST"}_favorable`,
      createdAtMillis: Date.now(),
      fullName: `${r.fullName || "Client"} (Favorable Directions)`,
      city: r.city || "",
      contactNumber: r.contactNumber || "",
      promoterId: r.promoterId || "SELF",
      entryCode: r.entryCode || "—",
      entryDegree: r.entryDegree || 0,
      entryDir: r.entryDir || "—",
      harmonyPct: 100,
      redCount: 0,
      greenCount: (r.findings || []).reduce((acc, f) => acc + ((f.favorableOptions || []).length || favorableOptionsForVastuType(f.typeId).length), 0),
      findings: r.findings || [],
      fullSummaryText: lines.join("\n")
    };
  }


  /* =====================================================================
     PUBLIC WEBSITE SOLUTION TICKETS, DISCLAIMER & PAYMENT CONFIRMATION
     Synced directly with admin.html Master DB via astrolabe_web_state_v2
     ===================================================================== */
  const PUBLIC_LEAD_SOURCES = [
    { id: "ADV_ONLINE", labelEn: "Adv - Online", labelHi: "विज्ञापन - ऑनलाइन" },
    { id: "PODCAST", labelEn: "Podcast", labelHi: "पॉडकास्ट" },
    { id: "PERSON", labelEn: "Person (Reference)", labelHi: "व्यक्ति (संदर्भ नाम)" }
  ];

  // Exact bilingual copy matching Android PackageDisclaimerDialog.kt
  const ANDROID_DISCLAIMER_OPENING = {
    en: "We are not superstitious or making you like that. We will honestly improve your 9 planets and 12 rashis/bhavas pattern — but remember, I am not God. Yes, with the grace of God, this plan was designed and arrived at to help make decisions. Planets play a very important role in our life: just like sunlight coming from very far away affects our lives deeply, and the Sun in different zodiac signs gives different heat and day lengths, all other planets also impact us like sun rays. It is scientific.",
    hi: "हम अंधविश्वासी नहीं हैं और न ही आपको ऐसा बनाते हैं। हम पूरी ईमानदारी से आपके 9 ग्रहों और 12 राशियों/भावों के पैटर्न को बेहतर करेंगे — लेकिन याद रखें, मैं ईश्वर नहीं हूँ। हाँ, ईश्वर की कृपा से यह योजना बनी है और निर्णय लेने में सहायक है। ग्रह हमारे जीवन में बहुत महत्वपूर्ण भूमिका निभाते हैं: जैसे बहुत दूर से आने वाली सूर्य की किरणें हमारे जीवन को गहराई से प्रभावित करती हैं और अलग-अलग राशियों में सूर्य अलग गर्मी व दिन की लंबाई देता है, वैसे ही सभी अन्य ग्रह भी सूर्य की किरणों की तरह प्रभाव डालते हैं। यह वैज्ञानिक है।"
  };

  const ANDROID_DISCLAIMER_FACTORS = [
    {
      titleEn: "Environment (Current Market Status)",
      titleHi: "वातावरण (वर्तमान बाजार की स्थिति)",
      bodyEn: "If you are working with outdated products and services, then no better results will you get. For example, you opened a readymade store on that road where customer footfall is very low and already opened readymade stores are not profitable.",
      bodyHi: "यदि आप पुराने (आउटडेटेड) उत्पादों और सेवाओं के साथ काम कर रहे हैं, तो आपको बेहतर परिणाम नहीं मिलेंगे। उदाहरण के लिए, आपने ऐसी सड़क पर रेडीमेड कपड़ों की दुकान खोली है जहाँ ग्राहकों की आवाजाही बहुत कम है और पहले से खुली रेडीमेड दुकानें लाभ में नहीं चल रही हैं।",
      isWarning: true
    },
    {
      titleEn: "Scale (Your Current Earning Level)",
      titleHi: "पैमाना / स्तर (आपकी वर्तमान आय व स्थिति)",
      bodyEn: "Suppose you are doing a private job of ₹10,000 per month — these Kundli and Vastu remedies will not make you a crorepati suddenly; you can say that is impossible. Yes, but you can get a better job environment, better relations with your boss and colleagues, some small increment, job satisfaction, or better job options that you can experience with a long-time treatment package.",
      bodyHi: "मान लीजिए आप ₹10,000 प्रति माह की प्राइवेट नौकरी कर रहे हैं — तो ये कुंडली और वास्तु उपाय आपको अचानक करोड़पति नहीं बना देंगे; आप इसे असंभव कह सकते हैं। हाँ, लेकिन लंबे समय के ट्रीटमेंट पैकेज के साथ आप बेहतर कार्य वातावरण, बॉस और सहकर्मियों से अच्छे संबंध, कुछ वेतन वृद्धि (इंक्रीमेंट), नौकरी में संतुष्टि या बेहतर नौकरी के अवसर अवश्य अनुभव कर सकते हैं।",
      isWarning: true
    }
  ];

  const ANDROID_DISCLAIMER_NOTE = {
    titleEn: "NOTE (Environment & Scale)",
    titleHi: "महत्वपूर्ण नोट (वातावरण और पैमाना)",
    bodyEn: "If you are facing Environment and Scale problems, you will get small results with a long treatment package. You can say: if you are falling step by step, you will stop falling — and step by step, you will start rising.",
    bodyHi: "यदि आप वातावरण (Environment) और पैमाने/स्तर (Scale) की समस्या का सामना कर रहे हैं, तो लंबे समय के ट्रीटमेंट पैकेज से आपको छोटे-छोटे परंतु ठोस परिणाम मिलेंगे। सरल शब्दों में: यदि आप कदम-दर-कदम नीचे गिर रहे थे, तो पहले आपका गिरना रुकेगा — और फिर कदम-दर-कदम आप ऊपर उठना (प्रगति करना) शुरू करेंगे।"
  };

  const ANDROID_DISCLAIMER_NO_REFUND = {
    titleEn: "No Guarantee & Non-Refundable / कोई गारंटी नहीं व गैर-वापसी योग्य",
    bodyEn: "We do not guarantee any result arising during the treatment process, and the paid amount is non-refundable under any circumstances. That is why we recommend opting for the Starter Package first — and if after 14 days you are not sure, you can go for the Starter Package again or choose not to continue with our approach.",
    bodyHi: "उपचार प्रक्रिया के दौरान मिलने वाले किसी भी परिणाम की हम कोई गारंटी नहीं देते, और भुगतान की गई राशि किसी भी परिस्थिति में वापस (रिफंड) नहीं की जाएगी। इसीलिए हम पहले स्टार्टर पैक चुनने की सलाह देते हैं — और यदि 14 दिनों के बाद भी आप आश्वस्त न हों, तो आप चाहें तो फिर से स्टार्टर पैक चुन सकते हैं या हमारी पद्धति को छोड़ सकते हैं।"
  };

  const REPEAT_BENEFITS_LIST = [
    { id: "positivity", labelEn: "Increased Positivity", labelHi: "सकारात्मकता में वृद्धि" },
    { id: "family_relations", labelEn: "Improved Family Relations", labelHi: "पारिवारिक संबंधों में सुधार" },
    { id: "job_increment", labelEn: "Job Increment / Promotion", labelHi: "नौकरी में इंक्रीमेंट / पदोन्नति" },
    { id: "business_growth", labelEn: "Better Business & Cashflow", labelHi: "व्यापार और नकदी प्रवाह में सुधार" },
    { id: "mental_peace", labelEn: "Peace of Mind & Less Stress", labelHi: "मानसिक शांति व तनाव में कमी" },
    { id: "health_energy", labelEn: "Better Health & Sleep", labelHi: "बेहतर स्वास्थ्य व नींद" },
    { id: "work_env", labelEn: "Better Work Environment", labelHi: "बेहतर कार्य वातावरण" },
    { id: "debt_relief", labelEn: "Debt Relief & Savings", labelHi: "कर्ज से राहत व बचत में वृद्धि" }
  ];

  /* Exact Package Facility & Qualification Matrix:
     - Individual Starter (2W) or 1M  => NON-QUALIFIED (no commission, sample PDFs, Vastu main door only)
     - Family Starter (2W)              => NON-QUALIFIED (same as above)
     - Individual 3M / 6M / 1Y          => QUALIFIED (Promoter ID + commission + Surprise Popup + Full PDFs + 27 Vastu items)
     - Family 1M / 3M / 6M / 1Y         => QUALIFIED (Promoter ID + commission + Surprise Popup + Full PDFs + 27 Vastu items)
     - PDF Download                     => ONLY 1 Year Package (one_year)
  */
  function evaluatePackageFacilities(pkgId, packageMode) {
    const id = String(pkgId || "starter").toLowerCase();
    const isFamily = String(packageMode || "INDIVIDUAL").toUpperCase() === "FAMILY";
    const isOneYear = id === "one_year";
    const isThreeMPlus = id === "three_months" || id === "six_months" || id === "one_year";
    const isOneMPlus = id === "one_month" || isThreeMPlus;
    const isQualified = isFamily ? isOneMPlus : isThreeMPlus;
    return {
      pkgId: id,
      packageMode: isFamily ? "FAMILY" : "INDIVIDUAL",
      isFamily,
      isQualifiedPromoter: isQualified,
      showCommission: isQualified,
      canDownloadPdf: isOneYear,
      allowFullKundliPdf: isQualified,
      allowFullVastu27Items: true,
      allowFullPalmistryNumerology: isQualified,
      sampleOnlyMsgEn: "Only available for Individual 3 Months+ and Family 1 Month+ packages.",
      sampleOnlyMsgHi: "यह सुविधा केवल इंडिविजुअल 3 माह+ और फैमिली 1 माह+ पैकेज के लिए उपलब्ध है।",
      downloadOnlyMsgEn: "PDF download is available only for the 1 Year Package plan.",
      downloadOnlyMsgHi: "PDF डाउनलोड केवल 1 वर्ष (One Year) पैकेज प्लान के लिए उपलब्ध है।"
    };
  }

  function ensureWebState() {
    const existing = loadAppState();
    const now = Date.now();
    const st = existing && typeof existing === "object" ? existing : {
      seededAtMillis: 0,
      entries: [],
      tickets: [],
      giftTickets: [],
      upiRecords: [],
      uploadedPdfs: [],
      sharedCharts: [],
      lockedRefs: [],
      catalogue: JSON.parse(JSON.stringify(DEFAULT_VASTU_CATALOGUE)),
      vastuProductsCatalogue: buildDefaultAndroidVastuCatalogue(),
      discountConfig: {
        isActive: false,
        fromDateMillis: now,
        toDateMillis: now + 30 * DAY_MS,
        discountPercent: 50,
        activatedAtMillis: 0
      },
      discountClockState: {
        firstSaveAtMillis: 0,
        savedCount: 0,
        unlocked: false,
        firstDiscountedPaymentAtMillis: 0,
        discountedPaymentsCount: 0
      },
      savedReports: [],
      jaapCommitment: {},
      jaapRecords: [],
      phoneAccounts: {},
      repeatSameRecordsDb: [],
      repeatConfirmedDb: [],
      promoterRegistry: {},
      newRegistryDb: [],
      repeatChangesDb: { added: [], deleted: [], repeated: [] },
      repeatPaidDb: [],
      repeatRemedyWaitingDb: [],
      editRequestedDb: [],
      suvicharJaapDb: [],
      masterRecordsDb: [],
      myStrategiesDb: [],
      serialCounters: { nextBaseSrNo: 101, nextMasterSrNo: 1001, nextStrategySrNo: 1001 }
    };
    if (!Array.isArray(st.entries)) st.entries = [];
    if (!Array.isArray(st.tickets)) st.tickets = [];
    if (!Array.isArray(st.giftTickets)) st.giftTickets = [];
    if (!Array.isArray(st.upiRecords)) st.upiRecords = [];
    if (!Array.isArray(st.uploadedPdfs)) st.uploadedPdfs = [];
    if (!Array.isArray(st.sharedCharts)) st.sharedCharts = [];
    if (!Array.isArray(st.lockedRefs)) st.lockedRefs = [];
    if (!Array.isArray(st.savedReports)) st.savedReports = [];
    st.vastuProductsCatalogue = mergeVastuCatalogueWithDefaults(st.vastuProductsCatalogue);
    if (!st.jaapCommitment || typeof st.jaapCommitment !== "object") st.jaapCommitment = {};
    if (!Array.isArray(st.jaapRecords)) st.jaapRecords = [];
    if (!st.phoneAccounts || typeof st.phoneAccounts !== "object") st.phoneAccounts = {};
    if (!Array.isArray(st.repeatSameRecordsDb)) st.repeatSameRecordsDb = [];
    if (!Array.isArray(st.repeatConfirmedDb)) st.repeatConfirmedDb = [];
    if (!st.promoterRegistry || typeof st.promoterRegistry !== "object") st.promoterRegistry = {};
    if (!Array.isArray(st.newRegistryDb)) st.newRegistryDb = [];
    if (!st.repeatChangesDb || typeof st.repeatChangesDb !== "object") st.repeatChangesDb = { added: [], deleted: [], repeated: [] };
    if (!Array.isArray(st.repeatChangesDb.added)) st.repeatChangesDb.added = [];
    if (!Array.isArray(st.repeatChangesDb.deleted)) st.repeatChangesDb.deleted = [];
    if (!Array.isArray(st.repeatChangesDb.repeated)) st.repeatChangesDb.repeated = [];
    if (!Array.isArray(st.repeatPaidDb)) st.repeatPaidDb = [];
    if (!Array.isArray(st.repeatRemedyWaitingDb)) st.repeatRemedyWaitingDb = [];
    if (!Array.isArray(st.editRequestedDb)) st.editRequestedDb = [];
    if (!Array.isArray(st.suvicharJaapDb)) st.suvicharJaapDb = [];
    if (!Array.isArray(st.masterRecordsDb)) st.masterRecordsDb = [];
    if (!Array.isArray(st.myStrategiesDb)) st.myStrategiesDb = [];
    if (!st.whatsappSettings || typeof st.whatsappSettings !== "object") st.whatsappSettings = { enabled: true, autoLaunch: true };
    if (typeof st.whatsappSettings.enabled !== "boolean") st.whatsappSettings.enabled = true;
    if (typeof st.whatsappSettings.autoLaunch !== "boolean") st.whatsappSettings.autoLaunch = true;
    if (!Array.isArray(st.whatsappLogsDb)) st.whatsappLogsDb = [];
    if (!Array.isArray(st.newQueryDb)) st.newQueryDb = [];
    if (!Array.isArray(st.newClientProblemDb)) st.newClientProblemDb = [];
    if (!st.serialCounters || typeof st.serialCounters !== "object") st.serialCounters = { nextBaseSrNo: 101, nextMasterSrNo: 1001, nextStrategySrNo: 1001 };
    if (!Number.isFinite(st.serialCounters.nextBaseSrNo) || st.serialCounters.nextBaseSrNo < 101) st.serialCounters.nextBaseSrNo = 101;
    if (!Number.isFinite(st.serialCounters.nextMasterSrNo) || st.serialCounters.nextMasterSrNo < 1001) st.serialCounters.nextMasterSrNo = 1001;
    if (!Number.isFinite(st.serialCounters.nextStrategySrNo) || st.serialCounters.nextStrategySrNo < 1001) st.serialCounters.nextStrategySrNo = 1001;
    return st;
  }

  function normalizePhone10(raw) {
    const digits = String(raw || "").replace(/\D/g, "");
    return digits.length >= 10 ? digits.slice(-10) : digits;
  }

  // Deterministic salted non-plaintext hash for client-side phone verification
  function hashPhonePassword(phone10, password) {
    const s = `astrolabe::${phone10}::${String(password || "")}`;
    let h1 = 0xdeadbeef ^ s.length;
    let h2 = 0x41c6ce57 ^ s.length;
    for (let i = 0; i < s.length; i++) {
      const ch = s.charCodeAt(i);
      h1 = Math.imul(h1 ^ ch, 2654435761);
      h2 = Math.imul(h2 ^ ch, 1597334677);
    }
    h1 = Math.imul(h1 ^ (h1 >>> 16), 2246822507) ^ Math.imul(h2 ^ (h2 >>> 13), 3266489909);
    h2 = Math.imul(h2 ^ (h2 >>> 16), 2246822507) ^ Math.imul(h1 ^ (h1 >>> 13), 3266489909);
    return `h1:${(h2 >>> 0).toString(16).padStart(8, "0")}${(h1 >>> 0).toString(16).padStart(8, "0")}`;
  }

  function findGroupByIdOrPhone(queryRaw) {
    const clean = String(queryRaw || "").trim();
    if (!clean) return null;
    const upper = clean.toUpperCase();
    const ph10 = normalizePhone10(clean);
    const st = ensureWebState();

    const matched = st.entries.filter((e) => {
      if (String(e.groupId || "").trim().toUpperCase() === upper) return true;
      if (ph10.length === 10 && normalizePhone10(e.phoneNumber || e.whatsappNumber) === ph10) return true;
      return false;
    });
    if (!matched.length) return null;

    const latest = matched[0];
    const groupId = latest.groupId || groupIdFromEmail(latest.ownerEmail || `${normalizePhone10(latest.phoneNumber)}@whatsapp.astrolabe`);
    const phone = normalizePhone10(latest.phoneNumber || latest.whatsappNumber);
    // Build selectable member list (Sr No., Name, Type)
    const members = [];
    matched.forEach((e) => {
      if (Array.isArray(e.memberRecords) && e.memberRecords.length) {
        e.memberRecords.forEach((mr) => {
          members.push({ id: mr.id || `${e.id}-${members.length + 1}`, name: mr.name || e.personName, kind: mr.kind || "Kundli", packageTitle: e.packageBaseTitle || e.packageTitle });
        });
      } else {
        const kCnt = Math.max(0, Number(e.kundliCount ?? 1));
        const vCnt = Math.max(0, Number(e.vastuCount ?? 0));
        const total = Math.max(1, kCnt + vCnt);
        for (let i = 0; i < total; i++) {
          const kind = i < kCnt ? "Kundli" : "Vastu";
          const suffix = total > 1 ? ` (${kind} #${i < kCnt ? i + 1 : i - kCnt + 1})` : "";
          members.push({
            id: `${e.id}-m${i + 1}`,
            entryId: e.id,
            name: `${e.personName}${suffix}`,
            kind,
            packageTitle: e.packageBaseTitle || e.packageTitle
          });
        }
      }
    });
    // De-duplicate exact same member name+kind for clean Sr No list
    const unique = [];
    const seen = new Set();
    members.forEach((m) => {
      const key = `${m.name.toLowerCase()}|${m.kind}`;
      if (!seen.has(key)) { seen.add(key); unique.push({ ...m, srNo: unique.length + 1 }); }
    });

    return {
      groupId,
      phone,
      primaryName: latest.personName || "Client",
      lastPackageId: latest.packageId || "starter",
      lastPackageMode: latest.packageMode || "INDIVIDUAL",
      kundliCount: unique.filter((m) => m.kind === "Kundli").length,
      vastuCount: unique.filter((m) => m.kind === "Vastu").length,
      members: unique,
      entries: matched
    };
  }

  function verifyOrRegisterPhoneAccount(phoneRaw, password, mode, clientName) {
    const phone = normalizePhone10(phoneRaw);
    const pass = String(password || "");
    if (phone.length !== 10) return { ok: false, error: "Please enter a valid 10-digit WhatsApp mobile number." };
    if (pass.length < 4) return { ok: false, error: "Please enter a password (minimum 4 characters)." };

    const st = ensureWebState();
    const existing = st.phoneAccounts[phone];
    const hash = hashPhonePassword(phone, pass);
    const priorEntries = st.entries.filter((e) => normalizePhone10(e.phoneNumber || e.whatsappNumber) === phone);
    const priorTickets = st.tickets.filter((t) => normalizePhone10(t.phone) === phone);

    if (mode === "REPEAT") {
      if (existing && existing.passwordHash) {
        if (existing.passwordHash !== hash) {
          return { ok: false, error: "Incorrect password for this WhatsApp number." };
        }
        return { ok: true, verified: true, phone, name: existing.name || priorEntries[0]?.personName || "", priorEntries, priorTickets, message: "Phone verified! Previous record loaded." };
      }
      if (priorEntries.length > 0 || priorTickets.length > 0) {
        st.phoneAccounts[phone] = {
          phone,
          name: String(clientName || priorEntries[0]?.personName || "").trim(),
          passwordHash: hash,
          verifiedAtMillis: Date.now()
        };
        saveAppState(st);
        return { ok: true, verified: true, phone, name: st.phoneAccounts[phone].name, priorEntries, priorTickets, message: "Existing record found & password linked for verification!" };
      }
      return { ok: false, error: "No previous record found for this WhatsApp number. Please select 'New' to register." };
    }

    // NEW mode
    if (existing && existing.passwordHash) {
      if (existing.passwordHash !== hash) {
        return { ok: false, error: "This WhatsApp number is already registered with a different password. Switch to 'Repeat' or enter the matching password." };
      }
      return { ok: true, verified: true, phone, name: existing.name || String(clientName || "").trim(), priorEntries, priorTickets, message: "Phone verified with your existing password!" };
    }
    st.phoneAccounts[phone] = {
      phone,
      name: String(clientName || "").trim(),
      passwordHash: hash,
      verifiedAtMillis: Date.now()
    };
    saveAppState(st);
    return { ok: true, verified: true, phone, name: st.phoneAccounts[phone].name, priorEntries, priorTickets, message: "WhatsApp phone verified & secured with your password!" };
  }

  function calculatePublicPackageTotal(pkgId, packageMode, kundliCount, vastuCount) {
    const pkg = SOLUTION_PACKAGES.find((p) => p.id === pkgId) || SOLUTION_PACKAGES[0];
    const k = Math.max(0, Math.min(50, Math.floor(Number(kundliCount) || 0)));
    const v = Math.max(0, Math.min(50, Math.floor(Number(vastuCount) || 0)));
    const totalPackages = k + v;
    const isFamily = String(packageMode || "").toUpperCase() === "FAMILY";
    const unitPrice = isFamily ? Math.round(pkg.price * 0.5) : pkg.price;
    const totalAmount = unitPrice * totalPackages;
    return {
      pkg,
      isFamily,
      packageMode: isFamily ? "FAMILY" : "INDIVIDUAL",
      kundliCount: k,
      vastuCount: v,
      totalPackages,
      unitPrice,
      originalUnitPrice: pkg.price,
      totalAmount,
      priceLabel: `Rs ${totalAmount}`,
      facilities: evaluatePackageFacilities(pkg.id, isFamily ? "FAMILY" : "INDIVIDUAL")
    };
  }

  function createPublicSolutionTicket(payload) {
    const p = payload || {};
    const clientType = String(p.clientType || "NEW").toUpperCase() === "REPEAT" ? "REPEAT" : "NEW";
    const sourceObj = PUBLIC_LEAD_SOURCES.find((s) => s.id === p.sourceType) || PUBLIC_LEAD_SOURCES[0];
    const sourceType = sourceObj.id;
    const sourcePersonName = String(p.sourcePersonName || "").trim();
    const name = String(p.name || "").trim();
    const phone = normalizePhone10(p.phone);

    if (!name) return { ok: false, error: "Please enter your full name." };
    if (phone.length !== 10) return { ok: false, error: "Please enter a valid 10-digit WhatsApp mobile number." };
    if (clientType === "NEW" && sourceType === "PERSON" && !sourcePersonName) {
      return { ok: false, error: "Please enter the Person's Name who referred you." };
    }
    if (!p.disclaimerAccepted) {
      return { ok: false, error: "Please tick 'Yes, I understood disclaimer' to continue." };
    }

    const calc = calculatePublicPackageTotal(p.pkgId, p.packageMode, p.kundliCount, p.vastuCount);
    if (calc.totalPackages < 1) {
      return { ok: false, error: "Please select at least 1 package (Kundli or Vastu)." };
    }

    const st = ensureWebState();
    const now = Date.now();
    const seq = 101 + st.tickets.length + st.entries.filter((e) => e.source === "PUBLIC_WEBSITE").length;
    const prefix = clientType === "REPEAT" ? "REP" : "SOL";
    let ticketNumber = `${prefix}-${seq}-${Math.floor(1000 + Math.random() * 8999)}`;
    while (st.tickets.some((t) => String(t.ticketNumber || "").toUpperCase() === ticketNumber.toUpperCase())) {
      ticketNumber = `${prefix}-${seq}-${Math.floor(1000 + Math.random() * 8999)}`;
    }

    const entryId = `PUB-${now}-${Math.floor(100 + Math.random() * 899)}`;
    const ticketId = `TKT-PUB-${now}-${Math.floor(100 + Math.random() * 899)}`;
    const sourceLabel = clientType === "REPEAT"
      ? (p.repeatChanged ? "Repeat Client (Records Changed)" : "Repeat Client (Same Records)")
      : (sourceType === "PERSON" ? `Person: ${sourcePersonName}` : sourceObj.labelEn);
    const pkgSummary = `${calc.pkg.title} · ${calc.isFamily ? "Family Package (50% OFF)" : "Individual"} · ${calc.kundliCount} Kundli + ${calc.vastuCount} Vastu`;
    const pseudoEmail = `${phone}@whatsapp.astrolabe`;
    const groupId = String(p.groupId || "").trim().toUpperCase() || groupIdFromEmail(pseudoEmail);

    const facilities = calc.facilities;
    let issuedPromoterId = null;
    let referralLink = null;
    if (facilities.isQualifiedPromoter) {
      issuedPromoterId = promoterIdForGroup(groupId);
      referralLink = buildReferenceLink(issuedPromoterId, name);
      st.promoterRegistry[groupId] = {
        groupId,
        promoterId: issuedPromoterId,
        name,
        phone,
        pkgId: calc.pkg.id,
        packageMode: calc.packageMode,
        referenceLink: referralLink,
        qualifiedAtMillis: now
      };
    }

    const leadStage = clientType === "REPEAT" ? "REPEAT_PAYMENT_TO_CONFIRM" : "FRESHER";
    const memberRecords = Array.isArray(p.memberRecords) ? p.memberRecords : [];
    const testimony = String(p.testimony || "").trim();
    const testimonyBenefits = Array.isArray(p.testimonyBenefits) ? p.testimonyBenefits : [];

    const entry = {
      id: entryId,
      ticketNumber,
      seeded: false,
      source: "PUBLIC_WEBSITE",
      clientType,
      leadStage,
      status: leadStage,
      repeatChanged: clientType === "REPEAT" ? Boolean(p.repeatChanged) : false,
      repeatRemovedMemberIds: Array.isArray(p.repeatRemovedMemberIds) ? p.repeatRemovedMemberIds : [],
      memberRecords,
      testimony,
      testimonyBenefits,
      userId: `pub-${phone}`,
      ownerEmail: (String(p.email || "").trim().toLowerCase() || String(pseudoEmail || "").trim().toLowerCase()),
      groupEmail: (String(p.email || "").trim().toLowerCase() || String(pseudoEmail || "").trim().toLowerCase()),
      groupId,
      promoterId: issuedPromoterId || "",
      referenceLink: referralLink || "",
      promoterRef: (clientType === "NEW" && sourceType === "PERSON" && sourcePersonName) ? sourcePersonName : "SELF",
      referrerName: (clientType === "NEW" && sourceType === "PERSON") ? sourcePersonName : "",
      discoverySource: clientType === "REPEAT" ? "REPEAT" : sourceType,
      discoverySourceLabel: sourceLabel,
      discoveryPersonName: (clientType === "NEW" && sourceType === "PERSON") ? sourcePersonName : "",
      personName: name,
      phoneNumber: phone,
      whatsappNumber: phone,
      phoneVerified: true,
      emailAddress: String(p.email || "").trim().toLowerCase(),
      packageId: calc.pkg.id,
      packageTitle: pkgSummary,
      packageBaseTitle: calc.pkg.title,
      packageMode: calc.packageMode,
      kundliCount: calc.kundliCount,
      vastuCount: calc.vastuCount,
      totalPackages: calc.totalPackages,
      unitPrice: calc.unitPrice,
      priceValue: calc.totalAmount,
      priceLabel: calc.priceLabel,
      durationDays: calc.pkg.durationDays,
      birthDetails: `${clientType} · ${sourceLabel} · K:${calc.kundliCount} V:${calc.vastuCount}`,
      concernsSummary: String(p.concerns || `${calc.kundliCount} Kundli, ${calc.vastuCount} Vastu (${calc.packageMode})`).trim(),
      notes: `Public Website Ticket ${ticketNumber} · Source: ${sourceLabel} · GPay: ${GPAY_NUMBER} / ${UPI_ID}${issuedPromoterId ? ` · Promoter: ${issuedPromoterId}` : ""}`,
      paymentReference: "",
      gpayNumber: GPAY_NUMBER,
      upiId: UPI_ID,
      paymentConfirmed: false,
      paymentConfirmedAtMillis: 0,
      confirmed: false,
      confirmedAtMillis: 0,
      paidAmountInr: 0,
      paymentScreenshotDataUrl: "",
      paymentScreenshotName: "",
      disclaimerAccepted: true,
      disclaimerAcceptedAtMillis: now,
      registeredAtMillis: now
    };

    const ticket = {
      id: ticketId,
      ticketNumber,
      linkedEntryId: entryId,
      isPublicSolutionTicket: true,
      clientType,
      leadStage,
      status: leadStage,
      repeatChanged: entry.repeatChanged,
      testimony,
      testimonyBenefits,
      personName: name,
      clientEmail: String(p.email || pseudoEmail).trim(),
      groupId,
      promoterId: issuedPromoterId || "",
      category: calc.kundliCount > 0 && calc.vastuCount > 0 ? "Both Kundli + Vastu" : (calc.vastuCount > 0 ? "Vastu" : "Kundli"),
      phone,
      phoneVerified: true,
      discoverySource: entry.discoverySource,
      discoverySourceLabel: sourceLabel,
      discoveryPersonName: entry.discoveryPersonName,
      packageId: calc.pkg.id,
      packageTitle: calc.pkg.title,
      packageMode: calc.packageMode,
      kundliCount: calc.kundliCount,
      vastuCount: calc.vastuCount,
      totalPackages: calc.totalPackages,
      unitPrice: calc.unitPrice,
      enteredUpiRef: "",
      expectedAmountInr: calc.totalAmount,
      receivedAmountInr: 0,
      paymentScreenshotDataUrl: "",
      paymentScreenshotName: "",
      isJointPayment: false,
      note: `${clientType} · ${sourceLabel} · ${calc.isFamily ? "Family" : "Individual"} (${calc.kundliCount} Kundli, ${calc.vastuCount} Vastu)${testimony ? ` · Testimony submitted` : ""}`,
      disclaimerAccepted: true,
      disclaimerAcceptedAtMillis: now,
      createdAtMillis: now
    };

    if (!st.phoneAccounts[phone]) {
      st.phoneAccounts[phone] = { phone, name, passwordHash: "", verifiedAtMillis: now };
    } else if (!st.phoneAccounts[phone].name) {
      st.phoneAccounts[phone].name = name;
    }

    // Reserve serial numbers immediately: e.g. 5-person family pack -> 101a..101e; single -> 102
    let baseSrNo = 0;
    let reservedSlots = [];
    let repeatSlotMeta = null;
    if (clientType === "REPEAT" && p.repeatChanged) {
      const prevEntry = st.entries.find((e) => String(e.groupId || "").toUpperCase() === String(groupId).toUpperCase() && e.baseSrNo);
      baseSrNo = prevEntry ? Number(prevEntry.baseSrNo) : st.serialCounters.nextBaseSrNo++;
      const prevSlots = (prevEntry && Array.isArray(prevEntry.reservedSlots) && prevEntry.reservedSlots.length)
        ? prevEntry.reservedSlots
        : Array.from({ length: Math.max(1, (Array.isArray(p.deletedSlots) ? p.deletedSlots.length : 0) + (Array.isArray(p.repeatedSlots) ? p.repeatedSlots.length : 0)) }, (_, i) => `${baseSrNo}${letterForSlotIndex(i)}`);
      const delSet = new Set((Array.isArray(p.deletedSlots) ? p.deletedSlots : []).map((x) => String(x || "").trim()));
      const addCnt = Math.max(0, Number(p.addedNewCount) || 0);
      repeatSlotMeta = computeRepeatSlotAllocation(baseSrNo, prevSlots, [...delSet], addCnt);
      reservedSlots = [...repeatSlotMeta.repeated, ...repeatSlotMeta.added];
      entry.baseSrNo = baseSrNo;
      entry.srNo = reservedSlots.join(", ");
      entry.reservedSlots = reservedSlots;
      entry.filledSlots = [];
      entry.deletedSlots = repeatSlotMeta.deleted;
      entry.addedSlots = repeatSlotMeta.added;
      entry.repeatedSlots = repeatSlotMeta.repeated;
      const nowStamp = now;
      repeatSlotMeta.added.forEach((sl, idx) => st.repeatChangesDb.added.unshift({ id: `RADD-${nowStamp}-${idx}`, srNo: sl, baseSrNo, groupId, ticketNumber, personName: name, phone, packageTitle: pkgSummary, durationDays: calc.pkg.durationDays, kind: (Array.isArray(p.addedNames) && p.addedNames[idx]) ? p.addedNames[idx] : "New Member", status: "REPEAT_PAYMENT_TO_CONFIRM", createdAtMillis: nowStamp }));
      repeatSlotMeta.deleted.forEach((sl, idx) => st.repeatChangesDb.deleted.unshift({ id: `RDEL-${nowStamp}-${idx}`, srNo: sl, baseSrNo, groupId, ticketNumber, personName: name, phone, packageTitle: pkgSummary, durationDays: calc.pkg.durationDays, status: "DELETED", createdAtMillis: nowStamp }));
      repeatSlotMeta.repeated.forEach((sl, idx) => st.repeatChangesDb.repeated.unshift({ id: `RREP-${nowStamp}-${idx}`, srNo: sl, baseSrNo, groupId, ticketNumber, personName: name, phone, packageTitle: pkgSummary, durationDays: calc.pkg.durationDays, status: "REPEAT_PAYMENT_TO_CONFIRM", createdAtMillis: nowStamp }));
    } else {
      const prevSame = clientType === "REPEAT"
        ? st.entries.find((e) => String(e.groupId || "").toUpperCase() === String(groupId).toUpperCase() && e.baseSrNo)
        : null;
      baseSrNo = prevSame ? Number(prevSame.baseSrNo) : st.serialCounters.nextBaseSrNo++;
      reservedSlots = (prevSame && Array.isArray(prevSame.reservedSlots) && prevSame.reservedSlots.length === calc.totalPackages)
        ? [...prevSame.reservedSlots]
        : allotSerialSlots(baseSrNo, calc.totalPackages);
      entry.baseSrNo = baseSrNo;
      entry.srNo = reservedSlots[0] || String(baseSrNo);
      entry.reservedSlots = reservedSlots;
      entry.filledSlots = [];
      entry.deletedSlots = [];
      entry.addedSlots = [];
      entry.repeatedSlots = clientType === "REPEAT" ? [...reservedSlots] : [];
    }
    entry.refName = String(p.refName || ((clientType === "NEW" && sourceType === "PERSON") ? sourcePersonName : "SELF")).trim() || "SELF";
    entry.refPhone = String(p.refPhone || ((clientType === "NEW" && sourceType === "PERSON") ? String(p.sourcePersonPhone || "") : "SELF")).trim() || "SELF";
    ticket.baseSrNo = baseSrNo;
    ticket.srNo = entry.srNo;
    ticket.reservedSlots = reservedSlots;
    ticket.refName = entry.refName;
    ticket.refPhone = entry.refPhone;

    st.entries.unshift(entry);
    st.tickets.unshift(ticket);

    // If Repeat with SAME records (no changes), also record in dedicated Repeat Same Records DB
    if (clientType === "REPEAT" && !p.repeatChanged) {
      st.repeatSameRecordsDb.unshift({
        id: `RSAME-${now}-${Math.floor(100 + Math.random() * 899)}`,
        ticketNumber,
        linkedEntryId: entryId,
        groupId,
        baseSrNo,
        srNo: entry.srNo,
        reservedSlots,
        personName: name,
        phone,
        packageTitle: pkgSummary,
        durationDays: calc.pkg.durationDays,
        amountInr: calc.totalAmount,
        kundliCount: calc.kundliCount,
        vastuCount: calc.vastuCount,
        memberRecords,
        testimony,
        testimonyBenefits,
        status: "REPEAT_PAYMENT_TO_CONFIRM",
        createdAtMillis: now
      });
    }

    saveAppState(st);
    return {
      ok: true,
      ticketNumber,
      groupId,
      baseSrNo,
      srNo: entry.srNo,
      reservedSlots,
      repeatSlotMeta,
      entry,
      ticket,
      calc,
      facilities,
      issuedPromoterId,
      referralLink,
      gpayNumber: GPAY_NUMBER,
      upiId: UPI_ID
    };
  }

  function _ticketSummaryFrom(ticket, entry, fallbackKey) {
    return {
      ticketNumber: (ticket && ticket.ticketNumber) || (entry && entry.ticketNumber) || fallbackKey,
      groupId: (entry && entry.groupId) || (ticket && ticket.groupId) || "",
      personName: (entry && entry.personName) || (ticket && ticket.personName) || "",
      phone: (entry && (entry.phoneNumber || entry.whatsappNumber)) || (ticket && ticket.phone) || "",
      packageId: (entry && entry.packageId) || (ticket && ticket.packageId) || "starter",
      packageTitle: (entry && (entry.packageBaseTitle || entry.packageTitle)) || (ticket && ticket.packageTitle) || "",
      packageMode: (entry && entry.packageMode) || (ticket && ticket.packageMode) || "INDIVIDUAL",
      kundliCount: (entry && entry.kundliCount != null) ? entry.kundliCount : (ticket && ticket.kundliCount != null ? ticket.kundliCount : 0),
      vastuCount: (entry && entry.vastuCount != null) ? entry.vastuCount : (ticket && ticket.vastuCount != null ? ticket.vastuCount : 0),
      expectedAmountInr: Number((ticket && ticket.expectedAmountInr) || (entry && entry.priceValue) || 0),
      receivedAmountInr: Number((ticket && ticket.receivedAmountInr) || (entry && entry.paidAmountInr) || 0),
      leadStage: (entry && entry.leadStage) || (ticket && ticket.leadStage) || "FRESHER",
      status: (entry && entry.status) || (ticket && ticket.status) || "FRESHER",
      discoverySourceLabel: (entry && entry.discoverySourceLabel) || (ticket && ticket.discoverySourceLabel) || "",
      clientType: (entry && entry.clientType) || (ticket && ticket.clientType) || "NEW",
      promoterId: (entry && entry.promoterId) || (ticket && ticket.promoterId) || "",
      paymentUpiRef: (entry && entry.paymentReference) || (ticket && ticket.enteredUpiRef) || "",
      paymentScreenshotDataUrl: (entry && entry.paymentScreenshotDataUrl) || (ticket && ticket.paymentScreenshotDataUrl) || "",
      paymentScreenshotName: (entry && entry.paymentScreenshotName) || (ticket && ticket.paymentScreenshotName) || "",
      entry,
      ticket
    };
  }

  function findPublicTicketsByPhone(phoneRaw) {
    const ph10 = normalizePhone10(phoneRaw);
    if (ph10.length !== 10) return [];
    const st = ensureWebState();
    const out = [];
    const seen = new Set();
    st.tickets.forEach((t) => {
      if (normalizePhone10(t.phone) === ph10) {
        const key = String(t.ticketNumber || t.id).toUpperCase();
        if (!seen.has(key)) {
          seen.add(key);
          const entry = st.entries.find((e) => (t.linkedEntryId && e.id === t.linkedEntryId) || (e.ticketNumber && String(e.ticketNumber).toUpperCase() === key)) || null;
          out.push(_ticketSummaryFrom(t, entry, key));
        }
      }
    });
    st.entries.forEach((e) => {
      if (normalizePhone10(e.phoneNumber || e.whatsappNumber) === ph10 && e.ticketNumber) {
        const key = String(e.ticketNumber).toUpperCase();
        if (!seen.has(key)) {
          seen.add(key);
          out.push(_ticketSummaryFrom(null, e, key));
        }
      }
    });
    return out;
  }

  function findPublicTicket(ticketOrPhoneRaw) {
    const clean = String(ticketOrPhoneRaw || "").trim().toUpperCase();
    if (!clean) return null;
    const st = ensureWebState();
    const ticket = st.tickets.find((t) => String(t.ticketNumber || "").trim().toUpperCase() === clean) || null;
    const entry = st.entries.find((e) => String(e.ticketNumber || "").trim().toUpperCase() === clean || (ticket && ticket.linkedEntryId && e.id === ticket.linkedEntryId)) || null;
    if (ticket || entry) return _ticketSummaryFrom(ticket, entry, clean);
    // OR fallback: lookup by 10-digit verified WhatsApp phone
    const phList = findPublicTicketsByPhone(clean);
    return phList.length ? phList[0] : null;
  }

  function confirmPublicPaymentTicket(payload) {
    const p = payload || {};
    const clean = String(p.ticketNumber || "").trim().toUpperCase();
    const upiRef = String(p.upiRef || "").trim().toUpperCase();
    const screenshotDataUrl = String(p.screenshotDataUrl || "").trim();
    const screenshotName = String(p.screenshotName || "").trim();
    const amtRaw = Number(p.amountPaid);

    if (!clean) return { ok: false, error: "Please enter your Ticket Number or verified WhatsApp number." };
    if (!upiRef && !screenshotDataUrl) {
      return { ok: false, error: "Please enter your UPI Reference Number OR upload a Payment Screenshot image." };
    }

    const st = ensureWebState();
    const ticket = st.tickets.find((t) => String(t.ticketNumber || "").trim().toUpperCase() === clean);
    const entry = st.entries.find((e) => String(e.ticketNumber || "").trim().toUpperCase() === clean || (ticket && ticket.linkedEntryId && e.id === ticket.linkedEntryId));
    if (!ticket && !entry) {
      return { ok: false, error: `Ticket ${clean} not found. Please check the ticket number or verified WhatsApp number.` };
    }

    const isRepeat = (entry && (entry.clientType === "REPEAT" || entry.leadStage === "REPEAT_PAYMENT_TO_CONFIRM"))
      || (ticket && (ticket.clientType === "REPEAT" || ticket.leadStage === "REPEAT_PAYMENT_TO_CONFIRM"));
    const nextStage = isRepeat ? "REPEAT_CONFIRMED_PAYMENT" : "WAITING_PAID";
    const expectedAmt = Number((ticket && ticket.expectedAmountInr) || (entry && entry.priceValue) || 0);
    const paidAmt = amtRaw > 0 ? amtRaw : expectedAmt;
    if (upiRef && paidAmt <= 0) {
      return { ok: false, error: "Please enter the paid amount (Rs)." };
    }

    const now = Date.now();
    const stageLabel = isRepeat ? "Repeated Confirmed Payment DB" : "Waiting List Paid Client";
    if (entry) {
      entry.leadStage = nextStage;
      entry.status = nextStage;
      entry.paymentConfirmed = true;
      entry.paymentConfirmedAtMillis = now;
      entry.paymentSubmittedAtMillis = now;
      entry.confirmed = false;
      if (upiRef) entry.paymentReference = upiRef;
      entry.paidAmountInr = paidAmt;
      if (screenshotDataUrl) {
        entry.paymentScreenshotDataUrl = screenshotDataUrl;
        entry.paymentScreenshotName = screenshotName || "payment-screenshot.jpg";
      }
      entry.notes = `${entry.notes || ""} | Shifted to ${stageLabel} (${new Date(now).toLocaleDateString("en-IN")})${upiRef ? ` · UTR: ${upiRef}` : ""}${paidAmt ? ` · Paid Rs ${paidAmt}` : ""}${screenshotDataUrl ? " · Screenshot Attached" : ""}`;
    }

    if (ticket) {
      ticket.leadStage = nextStage;
      ticket.status = nextStage;
      if (upiRef) ticket.enteredUpiRef = upiRef;
      ticket.receivedAmountInr = paidAmt;
      ticket.paymentSubmittedAtMillis = now;
      if (screenshotDataUrl) {
        ticket.paymentScreenshotDataUrl = screenshotDataUrl;
        ticket.paymentScreenshotName = screenshotName || "payment-screenshot.jpg";
      }
      ticket.note = `${ticket.note || ""} · Shifted to ${stageLabel}${upiRef ? ` | UTR: ${upiRef}` : ""}${screenshotDataUrl ? " | Screenshot uploaded" : ""}`;
    }

    if (isRepeat) {
      const sameRec = st.repeatSameRecordsDb.find((r) => String(r.ticketNumber || "").toUpperCase() === clean);
      if (sameRec) sameRec.status = "REPEAT_CONFIRMED_PAYMENT";
      const existingConf = st.repeatConfirmedDb.find((r) => String(r.ticketNumber || "").toUpperCase() === clean);
      const confObj = {
        id: `RCONF-${now}-${Math.floor(100 + Math.random() * 899)}`,
        ticketNumber: clean,
        linkedEntryId: entry ? entry.id : "",
        groupId: (entry && entry.groupId) || (ticket && ticket.groupId) || "",
        personName: (entry && entry.personName) || (ticket && ticket.personName) || "",
        phone: (entry && (entry.phoneNumber || entry.whatsappNumber)) || (ticket && ticket.phone) || "",
        paidAmountInr: paidAmt,
        upiRef,
        hasScreenshot: Boolean(screenshotDataUrl),
        testimony: (entry && entry.testimony) || (ticket && ticket.testimony) || "",
        confirmedAtMillis: now
      };
      if (!existingConf) st.repeatConfirmedDb.unshift(confObj);
    }

    if (upiRef && !st.lockedRefs.includes(upiRef)) {
      st.lockedRefs.push(upiRef);
    }

    saveAppState(st);
    return {
      ok: true,
      ticketNumber: clean,
      isRepeat,
      stageLabel,
      entry,
      ticket,
      paidAmountInr: paidAmt,
      expectedAmountInr: expectedAmt,
      upiRef,
      hasScreenshot: Boolean(screenshotDataUrl),
      leadStage: nextStage
    };
  }

  function isEntryCompletedNotRepeated(entry, allEntriesList, nowMillis) {
    if (!entry || !entry.confirmed || !entry.confirmedAtMillis) return false;
    const now = nowMillis || Date.now();
    const endMs = entry.confirmedAtMillis + (Number(entry.durationDays) || 14) * DAY_MS;
    if (endMs > now) return false;
    const eTime = Number(entry.confirmedAtMillis || entry.registeredAtMillis || 0);
    const eGid = String(entry.groupId || "").trim().toUpperCase();
    const ePh = normalizePhone10(entry.phoneNumber || entry.whatsappNumber);
    const eName = String(entry.personName || "").trim().toLowerCase();
    const hasNewerRepeat = (allEntriesList || []).some((other) => {
      if (!other || other.id === entry.id) return false;
      const oTime = Number(other.registeredAtMillis || other.confirmedAtMillis || other.createdAtMillis || 0);
      if (oTime <= eTime) return false;
      const sameGroup = eGid && String(other.groupId || "").trim().toUpperCase() === eGid;
      const samePhone = ePh.length === 10 && normalizePhone10(other.phoneNumber || other.whatsappNumber) === ePh;
      const sameName = eName && String(other.personName || "").trim().toLowerCase() === eName;
      return sameGroup || samePhone || sameName;
    });
    return !hasNewerRepeat;
  }

  // ================= SERIAL NUMBER SLOT ENGINE (101a..101e, repeat 101f/101g, MAS-1001+) =================
  function letterForSlotIndex(idx) {
    let n = Math.max(0, Math.floor(Number(idx) || 0));
    let out = "";
    do {
      out = String.fromCharCode(97 + (n % 26)) + out;
      n = Math.floor(n / 26) - 1;
    } while (n >= 0);
    return out;
  }

  function slotIndexFromCode(code, baseSrNo) {
    const prefix = String(baseSrNo || "");
    const clean = String(code || "").trim().toLowerCase();
    if (!clean.startsWith(prefix)) return -1;
    const suffix = clean.slice(prefix.length).replace(/[^a-z]/g, "");
    if (!suffix) return 0;
    let val = 0;
    for (let i = 0; i < suffix.length; i++) {
      val = val * 26 + (suffix.charCodeAt(i) - 96);
    }
    return val - 1;
  }

  function allotSerialSlots(baseSrNo, count) {
    const n = Math.max(1, Number(count) || 1);
    if (n === 1) return [String(baseSrNo)];
    return Array.from({ length: n }, (_, i) => `${baseSrNo}${letterForSlotIndex(i)}`);
  }

  function computeRepeatSlotAllocation(baseSrNo, prevSlots, deletedSlots, addNewCount) {
    const base = Number(baseSrNo) || 101;
    const existing = (Array.isArray(prevSlots) && prevSlots.length) ? prevSlots.map((x) => String(x).trim()) : [`${base}a`];
    const delSet = new Set((Array.isArray(deletedSlots) ? deletedSlots : []).map((x) => String(x).trim().toLowerCase()));
    const repeated = [];
    const deleted = [];
    let maxIdx = -1;
    existing.forEach((sl) => {
      const idx = slotIndexFromCode(sl, base);
      if (idx > maxIdx) maxIdx = idx;
      if (delSet.has(sl.toLowerCase())) deleted.push(sl);
      else repeated.push(sl);
    });
    const added = [];
    const addN = Math.max(0, Number(addNewCount) || 0);
    for (let i = 0; i < addN; i++) {
      added.push(`${base}${letterForSlotIndex(maxIdx + 1 + i)}`);
    }
    return { baseSrNo: base, repeated, deleted, added, activeSlots: [...repeated, ...added] };
  }

  function nextMasterSrNo() {
    const st = ensureWebState();
    const num = st.serialCounters.nextMasterSrNo++;
    saveAppState(st);
    return `MAS-${num}`;
  }

  function nextClientBaseSrNo() {
    const st = ensureWebState();
    const num = st.serialCounters.nextBaseSrNo++;
    saveAppState(st);
    return num;
  }

  // Assign next available reserved slot (e.g. 101a, then 101b; retains 101c..101e!).
  // Automatically shifts entry to Repeat Remedy Waiting once all slots are filled.
  function assignNextReservedSlot(entryId, recordKind, recordName, reportId) {
    const st = ensureWebState();
    const entry = st.entries.find((e) => e.id === entryId);
    if (!entry) return { ok: false, error: "Entry not found." };
    if (!entry.baseSrNo) {
      entry.baseSrNo = st.serialCounters.nextBaseSrNo++;
    }
    if (!Array.isArray(entry.reservedSlots) || !entry.reservedSlots.length) {
      entry.reservedSlots = allotSerialSlots(entry.baseSrNo, entry.totalPackages || 1);
    }
    if (!Array.isArray(entry.filledSlots)) entry.filledSlots = [];
    const used = new Set(entry.filledSlots.map((f) => String(f.srNo || "")));
    const nextSlot = entry.reservedSlots.find((sl) => !used.has(sl));
    if (!nextSlot) {
      return { ok: false, error: "All reserved slots for this package are already filled.", allFilled: true };
    }
    const now = Date.now();
    const slotRec = { srNo: nextSlot, kind: recordKind || "KUNDLI", name: recordName || entry.personName, reportId: reportId || "", savedAtMillis: now };
    entry.filledSlots.push(slotRec);
    entry.pendingSlots = entry.reservedSlots.filter((sl) => !entry.filledSlots.some((f) => f.srNo === sl));
    entry.srNo = entry.filledSlots.map((f) => f.srNo).join(", ");
    let shiftedToWaiting = false;

    if (entry.pendingSlots.length === 0) {
      shiftedToWaiting = true;
      entry.allPackagesFilled = true;
      entry.leadStage = "REPEAT_REMEDY_WAITING";
      entry.status = "REPEAT_REMEDY_WAITING";
      const regRec = st.newRegistryDb.find((r) => r.entryId === entry.id);
      if (regRec) { regRec.allFilled = true; regRec.status = "REPEAT_REMEDY_WAITING"; regRec.pendingSlots = []; regRec.filledSlots = [...entry.filledSlots]; }
      if (!st.repeatRemedyWaitingDb.some((w) => w.entryId === entry.id)) {
        st.repeatRemedyWaitingDb.unshift({
          id: `RRW-${now}-${Math.floor(100 + Math.random() * 899)}`,
          entryId: entry.id,
          ticketNumber: entry.ticketNumber || "",
          groupId: entry.groupId || "",
          baseSrNo: entry.baseSrNo,
          srNo: entry.srNo,
          personName: entry.personName,
          phone: entry.phoneNumber || entry.whatsappNumber || "",
          email: entry.emailAddress || entry.ownerEmail || "",
          packageTitle: entry.packageTitle,
          packageTypeLabel: (entry.kundliCount > 0 && entry.vastuCount > 0) ? "Kundli + Vastu" : (entry.vastuCount > 0 ? "Vastu" : "Kundli"),
          durationDays: entry.durationDays || 14,
          filledSlots: [...entry.filledSlots],
          remedyStarted: false,
          remedyStartedAtMillis: 0,
          createdAtMillis: now
        });
      }
    } else {
      const regRec = st.newRegistryDb.find((r) => r.entryId === entry.id);
      if (regRec) { regRec.pendingSlots = [...entry.pendingSlots]; regRec.filledSlots = [...entry.filledSlots]; }
    }
    saveAppState(st);
    return { ok: true, assignedSrNo: nextSlot, filledSlots: entry.filledSlots, pendingSlots: entry.pendingSlots || [], allFilled: shiftedToWaiting, shiftedToWaiting };
  }

  // ================= REGISTRATION CODE (REG-XXXXXX) & 24-HOUR CLOCK ENGINE =================
  function issueRegistrationCode(entryId) {
    const st = ensureWebState();
    const e = st.entries.find((x) => x.id === entryId);
    if (!e || !e.paymentConfirmed) return null;
    if (!e.registryCode) {
      e.registryCode = `REG-${Math.floor(100000 + Math.random() * 899999)}`;
    }
    if (!e.baseSrNo) e.baseSrNo = st.serialCounters.nextBaseSrNo++;
    if (!Array.isArray(e.reservedSlots) || !e.reservedSlots.length) {
      e.reservedSlots = allotSerialSlots(e.baseSrNo, e.totalPackages || 1);
    }
    const now = Date.now();
    if (!e.registryIssuedAtMillis) e.registryIssuedAtMillis = now;
    const isRepeat = e.clientType === "REPEAT" || e.leadStage === "REPEAT_PAYMENT_TO_CONFIRM" || e.leadStage === "REPEAT_CONFIRMED_PAYMENT";
    if (!isRepeat) {
      e.leadStage = "NEW_REGISTRY";
      e.status = "NEW_REGISTRY";
    } else {
      e.leadStage = "REPEAT_PAID";
      e.status = "REPEAT_PAID";
      if (!st.repeatPaidDb.some((r) => r.entryId === e.id)) {
        st.repeatPaidDb.unshift({
          id: `RPD-${now}-${Math.floor(100 + Math.random() * 899)}`,
          entryId: e.id,
          registryCode: e.registryCode,
          ticketNumber: e.ticketNumber || "",
          groupId: e.groupId || "",
          baseSrNo: e.baseSrNo,
          srNo: e.srNo || e.reservedSlots.join(", "),
          reservedSlots: [...e.reservedSlots],
          personName: e.personName,
          phone: e.phoneNumber || e.whatsappNumber || "",
          packageTitle: e.packageTitle,
          packageTypeLabel: (e.kundliCount > 0 && e.vastuCount > 0) ? "Kundli + Vastu" : (e.vastuCount > 0 ? "Vastu" : "Kundli"),
          durationDays: e.durationDays || 14,
          amountInr: e.paidAmountInr || e.priceValue || 0,
          createdAtMillis: now
        });
      }
    }
    let regRec = st.newRegistryDb.find((r) => r.entryId === e.id);
    if (!regRec) {
      regRec = {
        id: `NREG-${now}-${Math.floor(100 + Math.random() * 899)}`,
        registryCode: e.registryCode,
        entryId: e.id,
        ticketNumber: e.ticketNumber || "",
        groupId: e.groupId || "",
        baseSrNo: e.baseSrNo,
        reservedSlots: [...e.reservedSlots],
        filledSlots: Array.isArray(e.filledSlots) ? [...e.filledSlots] : [],
        pendingSlots: [...e.reservedSlots],
        personName: e.personName,
        phone: e.phoneNumber || e.whatsappNumber || "",
        linkedGmail: "",
        clock24hStartMillis: 0,
        packageTitle: e.packageTitle,
        packageTypeLabel: (e.kundliCount > 0 && e.vastuCount > 0) ? "Kundli + Vastu" : (e.vastuCount > 0 ? "Vastu" : "Kundli"),
        durationDays: e.durationDays || 14,
        allFilled: false,
        status: isRepeat ? "REPEAT_PAID" : "NEW_REGISTRY",
        createdAtMillis: now
      };
      st.newRegistryDb.unshift(regRec);
    } else {
      regRec.registryCode = e.registryCode;
      if (!regRec.reservedSlots || !regRec.reservedSlots.length) regRec.reservedSlots = [...e.reservedSlots];
    }
    // Store the assigned registration code directly on any linked ticket as well
    if (Array.isArray(st.tickets)) {
      const tNoUp = String(e.ticketNumber || "").trim().toUpperCase();
      st.tickets.forEach((t) => {
        if ((t.linkedEntryId && t.linkedEntryId === e.id) || (tNoUp && String(t.ticketNumber || "").trim().toUpperCase() === tNoUp)) {
          t.registryCode = e.registryCode;
          t.baseSrNo = e.baseSrNo;
          t.reservedSlots = [...e.reservedSlots];
        }
      });
    }
    saveAppState(st);
    return regRec;
  }

  function lookupRegistrationCode(codeRaw) {
    const clean = String(codeRaw || "").trim().toUpperCase();
    if (!clean) return null;
    const st = ensureWebState();
    const reg = st.newRegistryDb.find((r) => String(r.registryCode || "").toUpperCase() === clean);
    if (reg) {
      const linked = st.entries.find((x) => x.id === reg.entryId);
      const eligibleToRegister = linked ? Boolean(linked.paymentConfirmed) : true;
      return { ...reg, eligibleToRegister };
    }
    const e = st.entries.find((x) => String(x.registryCode || "").toUpperCase() === clean);
    return e ? {
      registryCode: e.registryCode, entryId: e.id, personName: e.personName, phone: e.phoneNumber,
      packageTitle: e.packageTitle, reservedSlots: e.reservedSlots || [], filledSlots: e.filledSlots || [],
      durationDays: e.durationDays || 14, clock24hStartMillis: e.clock24hStartMillis || 0,
      eligibleToRegister: Boolean(e.paymentConfirmed)
    } : null;
  }

  function bindGmailToRegistrationCode(codeRaw, gmailRaw) {
    const clean = String(codeRaw || "").trim().toUpperCase();
    const gm = String(gmailRaw || "").trim().toLowerCase();
    if (!clean || !gm) return { ok: false, error: "Code and Gmail are required." };
    const st = ensureWebState();
    const reg = st.newRegistryDb.find((r) => String(r.registryCode || "").toUpperCase() === clean);
    if (!reg) return { ok: false, error: `Registration code ${clean} not found.` };
    const entry = st.entries.find((x) => x.id === reg.entryId);
    if (entry && !entry.paymentConfirmed) {
      return { ok: false, error: "Payment must be confirmed in Master DB before registering." };
    }
    const now = Date.now();
    reg.linkedGmail = gm;
    if (!reg.clock24hStartMillis) reg.clock24hStartMillis = now;
    if (entry) {
      entry.ownerEmail = gm;
      entry.groupEmail = gm;
      entry.emailAddress = gm;
      entry.linkedGmail = gm;
      entry.registeredViaCode = true;
      if (!entry.clock24hStartMillis) entry.clock24hStartMillis = now;
    }
    saveAppState(st);
    return { ok: true, reg };
  }

  // Single source of truth gating the "Confirm (Start Clock)" package activation button:
  // Step 1: Payment Confirmed -> unlocks Register Yourself (REG-XXXXXX)
  // Step 2: Client Registered -> unlocks saving Kundli/Vastu inside 24h window
  // Step 3: Kundli Saved -> unlocks Confirm (Package Activation & Solution Clock)
  function evaluateActivationEligibility(entry, stateOpt) {
    const st = stateOpt || ensureWebState();
    if (!entry) {
      return { paymentDone: false, registrationDone: false, kundliSaved: false, canConfirmActivation: false, registryCode: "", blockingReason: "Record not found." };
    }
    const regRec = (st.newRegistryDb || []).find((r) => r.entryId === entry.id || (entry.registryCode && r.registryCode === entry.registryCode));
    const paymentDone = Boolean(entry.paymentConfirmed);
    const registrationDone = Boolean(
      entry.confirmed ||
      entry.registeredViaCode ||
      entry.linkedGmail ||
      entry.clock24hStartMillis ||
      (regRec && regRec.linkedGmail)
    );
    const hasKundliSlot = (arr) => Array.isArray(arr) && arr.some((f) => String(f && f.kind || "").toUpperCase() === "KUNDLI");
    const emLow = String(entry.emailAddress || entry.ownerEmail || (regRec && regRec.linkedGmail) || "").trim().toLowerCase();
    const nmLow = String(entry.personName || "").trim().toLowerCase();
    const slotsSet = new Set((entry.reservedSlots || []).map((s) => String(s || "").toLowerCase()));
    const hasSavedKundliReport = Array.isArray(st.savedReports) && st.savedReports.some((sr) => {
      if (!sr || sr.reportType !== "KUNDLI_ANDROID") return false;
      if (sr.entryId && sr.entryId === entry.id) return true;
      if (sr.srNo && slotsSet.has(String(sr.srNo).toLowerCase())) return true;
      const srEm = String(sr.ownerEmail || "").trim().toLowerCase();
      if (emLow && srEm && srEm === emLow) return true;
      const srNm = String(sr.fullName || "").trim().toLowerCase();
      if (nmLow && srNm && srNm === nmLow) return true;
      return false;
    });
    const kundliSaved = Boolean(entry.confirmed || hasKundliSlot(entry.filledSlots) || (regRec && hasKundliSlot(regRec.filledSlots)) || hasSavedKundliReport);
    const registryCode = (regRec && regRec.registryCode) || entry.registryCode || "";
    const canConfirmActivation = Boolean(paymentDone && registrationDone && kundliSaved);
    let blockingReason = "Eligible to activate package & start Solution Clock.";
    if (!paymentDone) {
      blockingReason = "Step 1 pending: Confirm payment first so client becomes eligible to register himself (REG-XXXXXX).";
    } else if (!registrationDone) {
      blockingReason = `Step 2 pending: Client must register first using code ${registryCode || "REG-XXXXXX"} on the website.`;
    } else if (!kundliSaved) {
      blockingReason = "Step 3 pending: Client must save at least 1 Kundli after registration before activating package.";
    }
    return { paymentDone, registrationDone, kundliSaved, canConfirmActivation, registryCode, blockingReason };
  }

  function markRemedyStarted(waitingId) {
    const st = ensureWebState();
    const w = st.repeatRemedyWaitingDb.find((x) => x.id === waitingId || x.entryId === waitingId);
    if (!w) return { ok: false, error: "Waiting record not found." };
    const e = st.entries.find((x) => x.id === w.entryId);
    if (e) {
      const elig = evaluateActivationEligibility(e, st);
      if (!elig.canConfirmActivation) {
        return { ok: false, error: elig.blockingReason };
      }
    }
    const now = Date.now();
    w.remedyStarted = true;
    w.remedyStartedAtMillis = now;
    if (e) {
      e.confirmed = true;
      e.confirmedAtMillis = now;
      e.remedyStarted = true;
      e.remedyStartedAtMillis = now;
      e.leadStage = "CONFIRMED";
      e.status = "CONFIRMED";
    }
    saveAppState(st);
    return { ok: true, waiting: w, entry: e };
  }

  // ================= EDIT REQUEST TICKETS (CLIENT RECORDS LOCKED) =================
  function createEditRequestTicket(payload) {
    const p = payload || {};
    const reason = String(p.reason || "").trim();
    if (!reason) return { ok: false, error: "Please specify what you want to edit." };
    const st = ensureWebState();
    const now = Date.now();
    const rec = {
      id: `EDREQ-${now}-${Math.floor(100 + Math.random() * 899)}`,
      ticketNumber: `EDT-${101 + st.editRequestedDb.length}-${Math.floor(1000 + Math.random() * 8999)}`,
      entryId: p.entryId || "",
      srNo: p.srNo || "",
      requesterEmail: String(p.requesterEmail || "").trim().toLowerCase(),
      requesterName: String(p.requesterName || "Client").trim(),
      phone: normalizePhone10(p.phone || ""),
      reason,
      status: "OPEN",
      ownerNote: "",
      createdAtMillis: now
    };
    st.editRequestedDb.unshift(rec);
    saveAppState(st);
    return { ok: true, ticket: rec };
  }

  function resolveEditRequestTicket(ticketId, status, ownerNote) {
    const st = ensureWebState();
    const rec = st.editRequestedDb.find((x) => x.id === ticketId);
    if (!rec) return null;
    rec.status = status || "APPROVED";
    rec.ownerNote = String(ownerNote || "").trim();
    rec.resolvedAtMillis = Date.now();
    saveAppState(st);
    return rec;
  }

  // ================= DAILY SUVICHAR (9 AM) & DAILY JAAP (9 AM / 7 PM) =================
  const DHARMA_OPTIONS = [
    { id: "ALL", label: "All Dharmas (Universal)", icon: "🌍" },
    { id: "HINDU", label: "Hindu / Sanatan", icon: "🕉" },
    { id: "SIKH", label: "Sikh / Waheguru", icon: "☬" },
    { id: "JAIN", label: "Jain / Navkar", icon: "☸" },
    { id: "BUDDHIST", label: "Buddhist / Vipassana", icon: "🪷" },
    { id: "ISLAM", label: "Islam / Dua & Dhikr", icon: "☪" },
    { id: "CHRISTIAN", label: "Christian / Prayer", icon: "✝" },
    { id: "SECULAR", label: "Positive Affirmation", icon: "✨" }
  ];

  const SUVICHAR_BY_DHARMA = {
    ALL: "Har din ek nayi shuruaat hai — shanti, karm aur vishwas se har badha paar hoti hai. Every dawn brings fresh grace and quiet strength.",
    HINDU: "कर्मण्येवाधिकारस्ते मा फलेषु कदाचन — Shuddh karm aur bhakti se jeevan ke sabhi grah shubh fal dete hain.",
    SIKH: "Sarbat Da Bhala — Waheguru ke naam simran aur seva se chinta mit ti hai aur barkat aati hai.",
    JAIN: "Ahimsa Paramo Dharma — Kshama aur sanyam se aatma shuddh aur mann shaant rehta hai.",
    BUDDHIST: "Shanti tumhare bhitar hi hai — Sachet mann aur karuna se har dukh kam hota hai.",
    ISLAM: "Beshak mushkil ke saath aasani hai — Sabr, shukr aur sacchi dua se raaste khulte hain.",
    CHRISTIAN: "Faith moves mountains — Begin each morning with gratitude, love, and forgiving grace.",
    SECULAR: "Focused thoughts and consistent positive action transform energy, health, and abundance daily."
  };

  function toggleSuvicharSubscription(payload) {
    const p = payload || {};
    const key = String(p.ownerKey || p.phone || p.email || "guest").trim().toLowerCase();
    const st = ensureWebState();
    let rec = st.suvicharJaapDb.find((x) => x.ownerKey === key);
    if (!rec) {
      rec = {
        ownerKey: key, name: String(p.name || "Client").trim(), phone: normalizePhone10(p.phone || ""),
        email: String(p.email || "").trim().toLowerCase(),
        suvicharActive: false, suvicharDharma: "ALL", suvicharTime: "09:00 AM",
        jaapActive: false, jaapReligion: "HINDU", jaapTimes: "09:00 AM & 07:00 PM",
        jaapTotalCounts: 0, jaapLogs: [], pkgEndMillis: Number(p.pkgEndMillis) || 0,
        updatedAtMillis: Date.now()
      };
      st.suvicharJaapDb.unshift(rec);
    }
    if (typeof p.active === "boolean") rec.suvicharActive = p.active;
    if (p.dharma) rec.suvicharDharma = p.dharma;
    if (p.name) rec.name = p.name;
    if (p.phone) rec.phone = normalizePhone10(p.phone);
    if (p.email) rec.email = String(p.email).toLowerCase();
    if (p.pkgEndMillis) rec.pkgEndMillis = Number(p.pkgEndMillis);
    rec.updatedAtMillis = Date.now();
    saveAppState(st);
    return rec;
  }

  function toggleJaapSubscription(payload) {
    const p = payload || {};
    const key = String(p.ownerKey || p.phone || p.email || "guest").trim().toLowerCase();
    const st = ensureWebState();
    let rec = st.suvicharJaapDb.find((x) => x.ownerKey === key);
    if (!rec) {
      rec = {
        ownerKey: key, name: String(p.name || "Client").trim(), phone: normalizePhone10(p.phone || ""),
        email: String(p.email || "").trim().toLowerCase(),
        suvicharActive: false, suvicharDharma: "ALL", suvicharTime: "09:00 AM",
        jaapActive: false, jaapReligion: "HINDU", jaapTimes: "09:00 AM & 07:00 PM",
        jaapTotalCounts: 0, jaapLogs: [], pkgEndMillis: Number(p.pkgEndMillis) || 0,
        updatedAtMillis: Date.now()
      };
      st.suvicharJaapDb.unshift(rec);
    }
    if (typeof p.active === "boolean") rec.jaapActive = p.active;
    if (p.religion) rec.jaapReligion = p.religion;
    if (p.name) rec.name = p.name;
    if (p.phone) rec.phone = normalizePhone10(p.phone);
    if (p.email) rec.email = String(p.email).toLowerCase();
    if (p.pkgEndMillis) rec.pkgEndMillis = Number(p.pkgEndMillis);
    rec.updatedAtMillis = Date.now();
    saveAppState(st);
    return rec;
  }

  function recordJaapDailyCount(ownerKey, slot, count, pkgEndMillis) {
    const key = String(ownerKey || "guest").trim().toLowerCase();
    const now = Date.now();
    const st = ensureWebState();
    let rec = st.suvicharJaapDb.find((x) => x.ownerKey === key);
    if (!rec) {
      rec = { ownerKey: key, name: key, phone: "", email: "", suvicharActive: false, suvicharDharma: "ALL", suvicharTime: "09:00 AM", jaapActive: true, jaapReligion: "HINDU", jaapTimes: "09:00 AM & 07:00 PM", jaapTotalCounts: 0, jaapLogs: [], pkgEndMillis: Number(pkgEndMillis) || 0, updatedAtMillis: now };
      st.suvicharJaapDb.unshift(rec);
    }
    const endLimit = Number(pkgEndMillis || rec.pkgEndMillis || 0);
    if (endLimit > 0 && now > endLimit) {
      return { ok: false, error: "Package duration completed — Jaap logging is locked." };
    }
    const c = Math.max(1, Number(count) || 108);
    rec.jaapTotalCounts = (Number(rec.jaapTotalCounts) || 0) + c;
    rec.jaapLogs.unshift({ slot: slot || "MORNING_9AM", count: c, atMillis: now });
    rec.updatedAtMillis = now;
    saveAppState(st);
    return { ok: true, rec };
  }

  // ================= OWNER MASTER DB UNLIMITED RECORDS (MAS-1001, MAS-1002...) =================
  function saveMasterDirectRecord(recObj) {
    const st = ensureWebState();
    const existingIdx = recObj.id ? st.masterRecordsDb.findIndex((x) => x.id === recObj.id) : -1;
    const now = Date.now();
    if (existingIdx >= 0) {
      st.masterRecordsDb[existingIdx] = { ...st.masterRecordsDb[existingIdx], ...recObj, updatedAtMillis: now };
      saveAppState(st);
      return st.masterRecordsDb[existingIdx];
    }
    const srNo = `MAS-${st.serialCounters.nextMasterSrNo++}`;
    const full = {
      ...recObj,
      id: `MREC-${now}-${Math.floor(100 + Math.random() * 899)}`,
      srNo,
      createdAtMillis: now,
      updatedAtMillis: now
    };
    st.masterRecordsDb.unshift(full);
    saveAppState(st);
    return full;
  }

  // ================= MY STRATEGY ENGINE (SAVES AS NEW STR-1001+ RECORD; OLD RECORD UNTOUCHED) =================
  const STRATEGY_PRESETS = {
    KUNDLI: {
      chartBases: [
        "KP New Ayanamsha (Krishnamurti Paddhati — Placidus Cusps)",
        "Lahiri (Chitrapaksha) Sidereal — Whole Sign / Sripati",
        "Lal Kitab Varshphal & Fixed Aries Ascendant (Pakka Ghar)",
        "Raman Ayanamsha — Parashari Vimshottari",
        "Tropical Western Placidus + D9/D10 Harmonic Hybrid"
      ],
      referenceBooks: [
        "KP Reader Vol. I–VI + BPHS (Brihat Parashara Hora Shastra)",
        "Lal Kitab 1952 (Original Urdu/Hindi Grammar)",
        "Saravali + Phaladeepika + Uttara Kalamrita",
        "Jataka Parijata + Bhavartha Ratnakara",
        "Custom Internal Case Record Set (100 Verified Charts)"
      ],
      defaultPrediction: "Analyze house cusps, Mahadasha→Antardasha→Pratyantar triggers, and KP 2/6/10/11 (career), 2/7/11 (marriage), 4/11/12 (property), 5/11 (child), 6/8/12 (health) windows.",
      defaultRemedies: "Provide non-destructive Karma Alignment, 108 Naam Jaap timings, Lal Kitab planetary donations, and color/direction guidance."
    },
    VASTU: {
      chartBases: [
        "MahaVastu 16-Zone + 32 Entrance Pada Grid (True North)",
        "Vedic 8-Direction + 9×9 Paramashayika Mandala",
        "32-Gate Degree Precision Audit (Ground Floor Compass)",
        "5-Element (Panch-Tatva) Bar Chart Balancing"
      ],
      referenceBooks: [
        "Mayamata + Samarangana Sutradhara",
        "Vishwakarma Prakash + Manasara",
        "MahaVastu Field Record Set (Residential & Commercial)",
        "Custom Internal Case Record Set (Verified Degree Audits)"
      ],
      defaultPrediction: "Score main gate pada (N1–W8), check toilet/kitchen/mandir elemental clashes, and predict impact on cashflow, health & relationships.",
      defaultRemedies: "Recommend zero-demolition brass/copper/aluminum strips, color-tape cures, elemental crystals, and shiftable placement swaps."
    },
    PALMISTRY: {
      chartBases: [
        "Lal Kitab Hasta Rekha + Active/Passive Hand Planetary Mapping",
        "Traditional Vedic Samudrika Lakshan + Mount Strength",
        "Western Cheiro Hand Shape + Major/Minor Line Timing",
        "18-Point Finger Phalanx Pressure Map (Jaap Linked)"
      ],
      referenceBooks: [
        "Hasta Samudrika Shastra + Bhavishya Purana Excerpts",
        "Cheiro's Language of the Hand + Benham's Scientific Palmistry",
        "Lal Kitab Palm-to-Horoscope Correlation Records",
        "Custom Internal Case Record Set (Active Hand Scans)"
      ],
      defaultPrediction: "Cross-read Life, Head, Heart, Fate, and Sun lines with planetary mounts for career pivots, health resilience, and wealth age markers.",
      defaultRemedies: "Prescribe daily 18-point finger-joint Jaap activation, planetary color discipline, and karmic gratitude practices."
    },
    NUMEROLOGY: {
      chartBases: [
        "Lo Shu Grid (Chinese Magic Square) + Chaldean Compound Value",
        "Pythagorean Life Path + Expression / Soul Urge Grid",
        "Vedic Ank Jyotish (Mulank / Bhagyank / Kua Matrix)",
        "Mobile & Vehicle Vibration Compatibility Matrix"
      ],
      referenceBooks: [
        "Cheiro's Book of Numbers + Sepharial Kabala",
        "Vedic Ank Jyotish Classical Tables",
        "Chaldean Name-Number Correction Case Records",
        "Custom Internal Case Record Set (Business & Brand Names)"
      ],
      defaultPrediction: "Evaluate missing & repeating Lo Shu digits, 8 planes (Mental/Emotional/Practical/Will/Action), and mobile total harmony.",
      defaultRemedies: "Provide spelling alignment, signature energy flow, element-based wallpaper/color cues, and lucky day/date activation."
    }
  };

  function deployMyStrategy(payload) {
    const p = payload || {};
    const recordType = String(p.recordType || "KUNDLI").trim().toUpperCase();
    const st = ensureWebState();
    const now = Date.now();
    const srNo = `STR-${st.serialCounters.nextStrategySrNo++}`;
    // Clone source snapshot so original record is NEVER mutated
    const rec = {
      id: `STR-${now}-${Math.floor(100 + Math.random() * 899)}`,
      srNo,
      recordType,
      sourceId: String(p.sourceId || ""),
      sourceSrNo: String(p.sourceSrNo || ""),
      sourceLabel: String(p.sourceLabel || `${p.fullName || "Client"} (${p.sourceSrNo || "Original"})`),
      fullName: String(p.fullName || "Client").trim(),
      phone: String(p.phone || "").trim(),
      dob: String(p.dob || "1990-05-14").trim(),
      time: String(p.time || "09:30 AM").trim(),
      place: String(p.place || "Chandigarh, India").trim(),
      gender: String(p.gender || "Male").trim(),
      entryDegree: Number.isFinite(Number(p.entryDegree)) ? Number(p.entryDegree) : 90,
      chartBasis: String(p.chartBasis || "").trim() || (STRATEGY_PRESETS[recordType]?.chartBases[0] || "Standard Basis"),
      referenceBook: String(p.referenceBook || "").trim() || (STRATEGY_PRESETS[recordType]?.referenceBooks[0] || "Classical Texts"),
      predictionCommand: String(p.predictionCommand || "").trim() || (STRATEGY_PRESETS[recordType]?.defaultPrediction || ""),
      remediesCommand: String(p.remediesCommand || "").trim() || (STRATEGY_PRESETS[recordType]?.defaultRemedies || ""),
      createdAtMillis: now
    };
    st.myStrategiesDb.unshift(rec);
    saveAppState(st);
    return rec;
  }

  // ================= WHATSAPP ACTIVATION & OUTBOX ENGINE =================
  function buildWhatsAppHref(phoneRaw, msgText) {
    const cleanPh = normalizePhone10(phoneRaw);
    const enc = encodeURIComponent(String(msgText || ""));
    return cleanPh.length === 10
      ? `https://wa.me/91${cleanPh}?text=${enc}`
      : `https://wa.me/?text=${enc}`;
  }

  function toggleWhatsAppActive(enabled) {
    const st = ensureWebState();
    const val = Boolean(enabled);
    st.whatsappSettings = { enabled: val, autoLaunch: val };
    saveAppState(st);
    return st.whatsappSettings;
  }

  function logWhatsAppMessage(payload) {
    const p = payload || {};
    const st = ensureWebState();
    const now = Date.now();
    const phone = normalizePhone10(p.phone || "");
    const message = String(p.message || "");
    const waHref = p.waHref || buildWhatsAppHref(phone, message);
    const rec = {
      id: `WA-${now}-${Math.floor(100 + Math.random() * 899)}`,
      entryId: String(p.entryId || ""),
      ticketNumber: String(p.ticketNumber || ""),
      registryCode: String(p.registryCode || ""),
      personName: String(p.personName || "Client"),
      phone,
      type: String(p.type || "GENERAL_UPDATE"),
      message,
      waHref,
      status: p.status === "SENT" ? "SENT" : "READY",
      createdAtMillis: now,
      sentAtMillis: p.status === "SENT" ? now : 0
    };
    st.whatsappLogsDb.unshift(rec);
    if (st.whatsappLogsDb.length > 300) st.whatsappLogsDb.length = 300;
    saveAppState(st);
    return rec;
  }

  function markWhatsAppLogSent(logId) {
    const st = ensureWebState();
    const rec = st.whatsappLogsDb.find((x) => x.id === logId);
    if (!rec) return null;
    rec.status = "SENT";
    rec.sentAtMillis = Date.now();
    saveAppState(st);
    return rec;
  }

  function deleteWhatsAppLog(logId) {
    const st = ensureWebState();
    st.whatsappLogsDb = st.whatsappLogsDb.filter((x) => x.id !== logId);
    saveAppState(st);
    return true;
  }

  /* Separate databases for Public "Any Question" -> newQueryDb & Client "Any Problem" -> newClientProblemDb */
  function createNewQuery(payload) {
    const st = ensureWebState();
    const p = payload || {};
    const rec = {
      id: `qry_${Date.now()}_${Math.floor(Math.random() * 900 + 100)}`,
      ticketNo: `QRY-${String(Math.floor(100000 + Math.random() * 900000))}`,
      name: String(p.name || "").trim(),
      contactNumber: String(p.contactNumber || "").trim(),
      details: String(p.details || "").trim(),
      source: "PUBLIC_SITE",
      status: "OPEN",
      createdAtMillis: Date.now()
    };
    st.newQueryDb.unshift(rec);
    saveAppState(st);
    return rec;
  }

  function resolveNewQuery(id, status) {
    const st = ensureWebState();
    const rec = st.newQueryDb.find((x) => x.id === id);
    if (!rec) return null;
    rec.status = status || "RESOLVED";
    rec.resolvedAtMillis = Date.now();
    saveAppState(st);
    return rec;
  }

  function createNewClientProblem(payload) {
    const st = ensureWebState();
    const p = payload || {};
    const rec = {
      id: `prb_${Date.now()}_${Math.floor(Math.random() * 900 + 100)}`,
      ticketNo: `PRB-${String(Math.floor(100000 + Math.random() * 900000))}`,
      clientName: String(p.clientName || "").trim(),
      clientEmail: String(p.clientEmail || "").trim().toLowerCase(),
      groupId: String(p.groupId || "").trim(),
      phone: String(p.phone || "").trim(),
      details: String(p.details || "").trim(),
      source: "CLIENT_SITE",
      status: "OPEN",
      createdAtMillis: Date.now()
    };
    st.newClientProblemDb.unshift(rec);
    saveAppState(st);
    return rec;
  }

  function resolveNewClientProblem(id, status) {
    const st = ensureWebState();
    const rec = st.newClientProblemDb.find((x) => x.id === id);
    if (!rec) return null;
    rec.status = status || "RESOLVED";
    rec.resolvedAtMillis = Date.now();
    saveAppState(st);
    return rec;
  }

  global.AstrolabeData = {
    OWNER_EMAIL, GPAY_NUMBER, UPI_ID, DAY_MS, HOUR_MS,
    DISCLAIMER_EN, DISCLAIMER_HI,
    PUBLIC_LEAD_SOURCES, REPEAT_BENEFITS_LIST, ANDROID_DISCLAIMER_OPENING, ANDROID_DISCLAIMER_FACTORS, ANDROID_DISCLAIMER_NOTE, ANDROID_DISCLAIMER_NO_REFUND,
    SOLUTION_PACKAGES, VASTU_16_ZONES, VASTU_45_DEVTAS, VASTU_32_GATES, VASTU_ITEM_TYPES, VASTU_FLOOR_PRESETS, VASTU_CORNER_PRESETS, VASTU_ANDROID_PRODUCT_CATEGORIES,
    DEFAULT_VASTU_CATALOGUE, PALM_DOT_NAMES, PALM_DOT_COORDS,
    JAAP_18_PART_INFO, JAAP_FAITH_MANTRAS, JAAP_REAL_PERSON_MEDIA,
    TAROT_DECK, TAROT_SPREADS, getTarotCardMeta, DAILY_SUVICHAR, getSuvicharPage, PANCHANG_CITIES,
    DHARMA_OPTIONS, SUVICHAR_BY_DHARMA,
    STRATEGY_PRESETS,
    NUM_PROFILES, NUM_MEAN, BUSINESS_FOCUS_OPTIONS, CHALDEAN_MAP, PYTHAGOREAN_MAP,
    numCompatScore, numRelationLabel, chaldeanCompound, pythagoreanCompound, computeKua,
    evaluateCustomNameChoice, evaluateCustomMobileChoice, buildNumerology10YearForecast,
    groupIdFromEmail, promoterIdForGroup, isSchemeEligiblePkg,
    commissionPercentForSequence, rankForCounts, generateGiftCouponCode, buildReferenceLink,
    computeDiscountConfigActive, discountPrice, evaluateDiscountClock,
    evaluateFamily5x3m, computeAllGroupSummaries, computeClientDurationStatus, nextRankGoal,
    evaluatePackageFacilities,
    normalizeDeg, zoneForDegree, entryGateForDegree,
    vastuColorForZone, vastuMetalForZone, vastuTapeForElement, vastuSwastikForSide, vastuVirtualOpenerForSide, isVastuNonGroundFloor, isStrongVastuNegativity, favorableOptionsForVastuType, buildRequiredVastuProductsList, buildFavorableDirectionsVastuReport,
    buildDefaultAndroidVastuCatalogue, mergeVastuCatalogueWithDefaults, vastuCatalogueStats, lookupVastuCatalogueItem,
    getPanchangFor, getTodayPanchang, renderGocharChartSvg, buildLoShuReport, buildKundliReport, buildVastuReport, buildPalmistryReport,
    buildAndroidKundliReport, buildAndroidVastuReport,
    seed100FreshEntries, clearAllAndReseed100, loadAppState, saveAppState, ensureWebState,
    createCleanEmptyState, purgeLegacyStorageKeys, clearAllLocalRecordsAndIds, clearSeededEntriesOnly, formatCountdown,
    normalizePhone10, hashPhonePassword, findGroupByIdOrPhone, verifyOrRegisterPhoneAccount, calculatePublicPackageTotal,
    createPublicSolutionTicket, findPublicTicketsByPhone, findPublicTicket, confirmPublicPaymentTicket, isEntryCompletedNotRepeated,
    letterForSlotIndex, allotSerialSlots, computeRepeatSlotAllocation, nextMasterSrNo, nextClientBaseSrNo,
    assignNextReservedSlot, issueRegistrationCode, lookupRegistrationCode, bindGmailToRegistrationCode, evaluateActivationEligibility, markRemedyStarted,
    createEditRequestTicket, resolveEditRequestTicket,
    toggleSuvicharSubscription, toggleJaapSubscription, recordJaapDailyCount, saveMasterDirectRecord,
    deployMyStrategy,
    buildWhatsAppHref, toggleWhatsAppActive, logWhatsAppMessage, markWhatsAppLogSent, deleteWhatsAppLog,
    createNewQuery, resolveNewQuery, createNewClientProblem, resolveNewClientProblem
  };
})(typeof window !== "undefined" ? window : globalThis);
