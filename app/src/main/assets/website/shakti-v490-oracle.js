/* Astrolab△E — V4-90 Client Oracle, Life Summary % Report & Past/Future Event Predictor
 * Uses the exact Astrolab△E V4-90 Formula (4-Level Vimshottari MD→AD→PD→SD, NO Pran, NO Sub-Sub-Lord):
 *   SCORE = (P1 Direct 22 + P2 Star 20 + P3 SL→Star 20 + P4 Double Transit 18 + P5 Fast Trigger 10 + P6 Shakti Rays 10)
 *           × SyncFactor × PolarityGuard
 * Practical live client consultation tool:
 *   - One-click Query Buttons: Marriage, Kids, Job/Promotion, Property, Wealth, Foreign Travel, Health/Caution, Full Life Scan, Custom Query
 *   - Life Summary Report (%-wise natal potential + active year score + next peak window for all 7 domains)
 *   - Past Verified Peak Windows (birth-time check) + Future Golden Windows (90%+ / Strong)
 *   - Exact reporting system: Print A4 Client PDF, Copy WhatsApp Summary, Export CSV, Jump to Shakti Wheel
 */
(function (global) {
  "use strict";

  const PLANETS = ["Sun","Moon","Mars","Mercury","Jupiter","Venus","Saturn","Rahu","Ketu"];
  const SIGN_LORDS = ["Mars","Venus","Mercury","Moon","Sun","Mercury","Venus","Mars","Jupiter","Saturn","Saturn","Jupiter"];
  const ZODIAC = ["Aries","Taurus","Gemini","Cancer","Leo","Virgo","Libra","Scorpio","Sagittarius","Capricorn","Aquarius","Pisces"];
  const SIGN_VASTU_ZONE = ["E (Agni)","S (Prithvi)","W (Vayu)","N (Jala)","ESE (Fire)","SSW (Earth)","WNW (Air)","NNE (Water)","ENE (NE-E)","SSE (SW-S)","WSW (NW-W)","NNW (NE-N)"];
  const DAY_MS = 86400000;

  const DOMAIN_META = {
    marriage:      { icon:"💍", short:"Marriage",      primary:[7],    primeAge:[21,35], remedy:"Activate South-West / North-West bedroom harmony, keep Venus clean & clutter-free, light pure ghee lamp on Fridays.", tip:"Check both partner charts with V4-90 for mutual 90%+ overlap before fixing muhurta." },
    kids_birth:    { icon:"👶", short:"Kids / Birth",  primary:[5,9],  primeAge:[22,40], remedy:"Strengthen East & North-East (Jupiter zone), avoid heavy storage in NE corner, place yellow flowers or Guru yantra.", tip:"Look for Guru–Shani Double Transit hitting H5/H9 together with Purva Phalguni/Jupiter link." },
    job_promotion: { icon:"💼", short:"Job / Career",  primary:[10],   remedy:"Energize North (career flow) and East (Sun authority), keep work desk facing North or East with bright clean light.", tip:"Use top 90%+ PD windows to switch jobs, pitch salary hike, or launch key career moves." },
    property:      { icon:"🏠", short:"Property",      primary:[4],    remedy:"Balance South-West (stability/Mars-Earth) and South-East kitchen fire; avoid water leaks in SW corner.", tip:"Verify title deeds during non-retrograde Mercury sub-periods inside a ≥85% Property window." },
    wealth:        { icon:"💰", short:"Wealth / Biz",  primary:[2,11], remedy:"Open North (Kubera/Kuber cashflow) & SE (Agni liquidity); place locker in SW opening toward North.", tip:"Scale business marketing, investment, or new product launches inside 90%+ Wealth windows." },
    travel:         { icon:"✈",  short:"Travel / Abroad",  primary:[9,12],remedy:"Keep North-West (Vayu movement) light & airy; avoid locked junk bags in NW zone.", tip:"Strong 90%+ Travel windows align best for visa approval, relocation, or pilgrimage." },
    health_alert:   { icon:"🩺", short:"Health Caution",   primary:[6,8], remedy:"Keep Brahmasthan (center) & South-East clean, prioritize preventive checkups, avoid major elective risks during peak alert.", tip:"Caution windows only indicate extra mindfulness & medical screening — never fear." },
    accident_alert: { icon:"🚗", short:"Accidents / Injury",primary:[6,8],remedy:"Balance South (Mars) & South-West (Rahu/stability); avoid red clutter in NW/NE, drive calmly, donate sweet roti/jaggery on Tuesdays.", tip:"High-score red periods call for extra road/equipment caution, avoiding late-night rush & checking vehicle brakes/insurance." },
    mishap_alert:   { icon:"⚠",  short:"Mishappening / Loss",primary:[8,12],remedy:"Clear clutter & broken electronics from South-West/North-West, light mustard-oil lamp on Saturdays, avoid risky unverified deals.", tip:"Verify contracts twice, diversify money, and protect documents during peak 90%+ red windows." }
  };

  const esc = (s) => String(s ?? "").replace(/[&<>"']/g, (c) => ({
    "&":"&amp;", "<":"&lt;", ">":"&gt;", '"':"&quot;", "'":"&#39;"
  }[c]));

  function fmtDate(ms, tz) {
    return new Date(ms + (Number(tz) || 330) * 60000).toISOString().slice(0, 10);
  }
  function fmtMonthYear(ms, tz) {
    const d = new Date(ms + (Number(tz) || 330) * 60000);
    const months = ["Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec"];
    return `${months[d.getUTCMonth()]} ${d.getUTCFullYear()}`;
  }
  function normDeg(d) { let x = d % 360; if (x < 0) x += 360; return x; }
  function uniq(arr) { return Array.from(new Set(arr)).sort((a, b) => a - b); }

  function aspectOffsets(pl) {
    if (pl === "Jupiter" || pl === "Rahu" || pl === "Ketu") return [0, 4, 6, 8];
    if (pl === "Mars") return [0, 3, 6, 7];
    if (pl === "Saturn") return [0, 2, 6, 9];
    return [0, 6];
  }

  const _trCache = Object.create(null);
  function fastTransitSigns(ms) {
    const key = Math.round(ms / (86400000 * 3)); // 3-day cache bucket for lightning-fast scans
    if (_trCache[key]) return _trCache[key];
    const E = global.AstrolabeEphemeris;
    const d = new Date(ms);
    const jd = E.toJulianDay(
      d.getUTCFullYear(), d.getUTCMonth() + 1, d.getUTCDate(),
      d.getUTCHours(), d.getUTCMinutes(), d.getUTCSeconds(), 0
    ).jd;
    const ayan = E.lahiriAyanamsa(jd);
    const out = {};
    for (const pl of PLANETS) {
      let trop;
      if (pl === "Ketu") trop = normDeg(E.planetTropLon("Rahu", jd) + 180);
      else trop = E.planetTropLon(pl, jd);
      out[pl] = Math.floor(normDeg(trop - ayan) / 30);
    }
    _trCache[key] = out;
    return out;
  }

  // Build extended classical Vedic house web once per native profile (super fast!)
  function buildWeb(profile) {
    const web = {};
    for (const pl of PLANETS) {
      const m = profile.planetMeta[pl];
      const direct = m.allHousesConnected.slice();
      const conjPlanets = PLANETS.filter((o) => o !== pl && profile.planetMeta[o].signIdx === m.signIdx);
      const conjHouses = [];
      conjPlanets.forEach((o) => conjHouses.push(...profile.planetMeta[o].allHousesConnected));
      const aspectHouses = aspectOffsets(pl).slice(1).map((off) => ((m.house - 1 + off) % 12) + 1);
      const receivedFrom = PLANETS.filter((o) => {
        if (o === pl) return false;
        const om = profile.planetMeta[o];
        return aspectOffsets(o).slice(1).some((off) => ((om.house - 1 + off) % 12) + 1 === m.house);
      });
      const receivedHouses = [];
      receivedFrom.forEach((o) => receivedHouses.push(...profile.planetMeta[o].ownedHouses));
      const agentHouses = [];
      if (pl === "Rahu" || pl === "Ketu") {
        const sl = SIGN_LORDS[m.signIdx];
        agentHouses.push(...profile.planetMeta[sl].allHousesConnected);
        conjPlanets.forEach((cp) => agentHouses.push(...profile.planetMeta[cp].allHousesConnected));
      }
      web[pl] = {
        direct: uniq(direct),
        conjPlanets,
        conjHouses: uniq(conjHouses),
        aspectHouses: uniq(aspectHouses),
        receivedFrom,
        receivedHouses: uniq(receivedHouses),
        agentHouses: uniq(agentHouses),
        effective: uniq([...direct, ...conjHouses, ...aspectHouses, ...receivedHouses, ...agentHouses])
      };
    }
    return web;
  }

  // Fast V4-90 scorer for scanning hundreds of PD windows in <120ms (no Pran, no SSL!)
  function scoreWindowV490(profile, web, rule, primary, mdL, adL, pdL, sdL, trSigns, rayBonus) {
    const houseOfSign = (s) => ((s - profile.lagnaSign + 12) % 12) + 1;
    const hits = (arr, tgt) => arr.filter((h) => tgt.includes(h));
    const primaryLords = Array.from(new Set(primary.map((h) => SIGN_LORDS[(profile.lagnaSign + h - 1) % 12])));
    const primLordSigns = uniq(primaryLords.map((pl) => profile.planetMeta[pl].signIdx));

    function evalPl(pl, includeSubStar) {
      const m = profile.planetMeta[pl];
      const ex = web[pl];
      let s = 0;
      if (hits(ex.direct, rule.houses).length) s += 0.45;
      if (primaryLords.includes(pl) || ex.conjPlanets.some((c) => primaryLords.includes(c)) || ex.receivedFrom.some((r) => primaryLords.includes(r))) s += 0.35;
      if (hits(ex.conjHouses, rule.houses).length || hits(ex.agentHouses, rule.houses).length) s += 0.32;
      if (hits(ex.aspectHouses, rule.houses).length || hits(ex.receivedHouses, rule.houses).length) s += 0.24;
      if (rule.karakas.includes(pl) || ex.conjPlanets.some((c) => rule.karakas.includes(c))) s += 0.30;
      if (includeSubStar) {
        const stEx = web[m.starLord];
        if (hits(stEx.effective, rule.houses).length || rule.karakas.includes(m.starLord)) s += 0.45;
        if (primaryLords.includes(m.starLord) || stEx.receivedFrom.some((r) => primaryLords.includes(r))) s += 0.25;
      }
      return Math.min(1, s);
    }

    const lvs = [
      { w:0.28, l:mdL },
      { w:0.26, l:adL },
      { w:0.24, l:pdL },
      { w:0.22, l:sdL }
    ];
    let p1 = 0, p2 = 0, p3 = 0, syncCount = 0;
    for (const lv of lvs) {
      const m = profile.planetMeta[lv.l];
      const stL = m.starLord;
      const slL = m.subLord;
      const slStar = profile.planetMeta[slL].starLord;
      p1 += evalPl(lv.l, false) * lv.w;
      p2 += evalPl(stL, false) * lv.w;
      p3 += evalPl(slL, true) * lv.w;
      const eff = uniq([...web[lv.l].effective, ...web[stL].effective, ...web[slL].effective, ...web[slStar].effective]);
      const kar = rule.karakas.includes(lv.l) || rule.karakas.includes(stL) || rule.karakas.includes(slL);
      if (hits(eff, primary).length || kar) syncCount++;
    }

    // Double Transit (Guru–Shani Gochar)
    const jupS = trSigns.Jupiter, satS = trSigns.Saturn;
    const jupH = aspectOffsets("Jupiter").map((o) => houseOfSign((jupS + o) % 12));
    const satH = aspectOffsets("Saturn").map((o) => houseOfSign((satS + o) % 12));
    const jupAct = uniq(jupH.filter((h) => rule.houses.includes(h)));
    const satAct = uniq(satH.filter((h) => rule.houses.includes(h)));
    const jupPrim = jupAct.some((h) => primary.includes(h));
    const satPrim = satAct.some((h) => primary.includes(h));
    const jupTouchesPL = primaryLords.some((pl) => jupH.includes(profile.planetMeta[pl].house));
    let p4 = 0.15;
    if (jupAct.length && satAct.length) p4 = (jupPrim || satPrim || jupTouchesPL) ? 1.0 : 0.85;
    else if (jupAct.length || satAct.length) p4 = (jupPrim || satPrim) ? 0.62 : 0.42;

    // Fast-Planet & Karaka Trigger
    let fastPts = 0;
    const fastHits = [];
    for (const pn of ["Sun","Moon","Mars","Mercury","Venus","Jupiter","Rahu","Ketu"]) {
      const s = trSigns[pn];
      const th = houseOfSign(s);
      const inT = rule.houses.includes(th);
      const isK = rule.karakas.includes(pn);
      const aspPL = aspectOffsets(pn).some((o) => primLordSigns.includes((s + o) % 12));
      const onNat = (s === profile.planetMeta.Rahu.signIdx || s === profile.planetMeta.Moon.signIdx);
      if (inT && isK) { fastPts += 0.50; fastHits.push(`${pn}* H${th}`); }
      else if (aspPL && isK) { fastPts += 0.45; fastHits.push(`${pn}→PrimL`); }
      else if (inT) { fastPts += 0.34; fastHits.push(`${pn} H${th}`); }
      else if (pn === "Moon" && onNat) { fastPts += 0.28; fastHits.push("Mo@Nat"); }
    }
    const p5 = Math.min(1, fastPts);

    // P6 Shakti Chakra rays (computed accurately during top-window refinement, baseline 0.82 during scan)
    let p6 = rayBonus !== null ? rayBonus : 0.82;
    if (rule.rayPref === "red") {
      const benefics = ["Jupiter","Venus","Mercury","Moon"];
      const malCount = lvs.filter((x) => !benefics.includes(x.l)).length;
      const jupBless = [1,5,9,10].includes(houseOfSign(jupS));
      if (malCount < 3 || jupBless) p6 *= 0.35;
    }

    const syncFactor = syncCount === 4 ? 1.0 : syncCount === 3 ? 0.88 : 0.72;
    const polarityFactor = (rule.rayPref === "red" && lvs.filter((x) => ["Jupiter","Venus","Mercury"].includes(x.l)).length >= 2) ? 0.72 : 1.0;

    const raw = (p1 * 22 + p2 * 20 + p3 * 20 + p4 * 18 + p5 * 10 + p6 * 10) * syncFactor * polarityFactor;
    const score = Math.max(20, Math.min(98, Math.round(raw)));
    return {
      score,
      pillars: { p1:Math.round(p1*22), p2:Math.round(p2*20), p3:Math.round(p3*20), p4:Math.round(p4*18), p5:Math.round(p5*10), p6:Math.round(p6*10) },
      syncCount, syncFactor, polarityFactor,
      jupHouse: houseOfSign(jupS), satHouse: houseOfSign(satS), jupAct, satAct, fastHits,
      primaryLords
    };
  }

  // Compute Natal Potential % (Whole Sign + Star + Sub-Lord + Karaka + Vastu Zone)
  function computeNatalDomainPotential(profile, web, rule, primary) {
    const primaryLords = Array.from(new Set(primary.map((h) => SIGN_LORDS[(profile.lagnaSign + h - 1) % 12])));
    let strength = 0;
    let totalW = 0;
    const bestPlanetScores = [];
    for (const pl of primaryLords.concat(rule.karakas.filter((k) => !primaryLords.includes(k)))) {
      const m = profile.planetMeta[pl];
      const ex = web[pl];
      let s = 42;
      if ([1,2,4,5,7,9,10,11].includes(m.house)) s += 16; // Kendra/Trikona/Wealth
      if (m.house === 6 || m.house === 8 || m.house === 12) s -= 6;
      if (m.rayColor === "green") s += 14;
      if (ex.conjPlanets.length) s += 8;
      if (ex.receivedFrom.includes("Jupiter")) s += 12;
      if (web[m.starLord].effective.some((h) => rule.houses.includes(h))) s += 10;
      if (web[m.subLord].effective.some((h) => rule.houses.includes(h))) s += 10;
      s = Math.max(35, Math.min(97, s));
      const w = primaryLords.includes(pl) ? 2 : 1;
      strength += s * w;
      totalW += w;
      bestPlanetScores.push({ pl, s, house:m.house, vastu:SIGN_VASTU_ZONE[m.signIdx] });
    }
    if (rule.rayPref === "red") {
      // Health resilience is inverse of chronic affliction
      const pct = Math.max(48, Math.min(94, Math.round(strength / Math.max(1, totalW))));
      return { pct, primaryLords, bestZone: SIGN_VASTU_ZONE[(profile.lagnaSign + primary[0] - 1) % 12], bestPlanet: bestPlanetScores[0]?.pl || primaryLords[0] };
    }
    return {
      pct: Math.max(42, Math.min(97, Math.round(strength / Math.max(1, totalW)))),
      primaryLords,
      bestZone: SIGN_VASTU_ZONE[profile.planetMeta[primaryLords[0]].signIdx],
      bestPlanet: primaryLords[0]
    };
  }

  // Scan ALL MD → AD → PD windows inside [fromYear, toYear], pick top Past & Future windows, refine via exact V4-90!
  function scanDomainWindows(profile, rule, primary, fromYear, toYear, minPct) {
    const S = global.AstrolabeShaktiSurvey;
    const web = buildWeb(profile);
    const mds = S.buildMds(profile.birthMs, profile.moonSid);
    const fromMs = Date.UTC(fromYear, 0, 1);
    const toMs = Date.UTC(toYear, 11, 31);
    const nowMs = Date.now();
    const candidates = [];

    const ageAt = (ms) => Math.max(0, Math.round(((ms - profile.birthMs) / (365.2425 * DAY_MS)) * 10) / 10);
    const adEraMap = Object.create(null);

    for (const md of mds) {
      if (md.endMs < fromMs || md.startMs > toMs) continue;
      for (const ad of S.expandChildren(md, "AD")) {
        if (ad.endMs < fromMs || ad.startMs > toMs) continue;
        const adKey = `${md.lord}-${ad.lord}-${Math.round(ad.startMs / DAY_MS)}`;
        for (const pd of S.expandChildren(ad, "PD")) {
          if (pd.endMs < fromMs || pd.startMs > toMs) continue;
          const sds = S.expandChildren(pd, "SD");
          // Evaluate every Sookshma using its own exact midpoint transit signs so fast triggers like Venus SD inside Moon PD score accurately!
          let bestSd = sds[0], bestRes = null;
          for (const sd of sds) {
            const sdMidMs = (Math.max(sd.startMs, profile.birthMs) + sd.endMs) / 2;
            const trSigns = fastTransitSigns(sdMidMs);
            const r = scoreWindowV490(profile, web, rule, primary, md.lord, ad.lord, pd.lord, sd.lord, trSigns, null);
            if (!bestRes || r.score > bestRes.score) { bestRes = r; bestSd = sd; }
          }
          if (bestRes && bestRes.score >= Math.max(68, minPct - 4)) {
            const peakMs = (Math.max(profile.birthMs, bestSd.startMs) + bestSd.endMs) / 2;
            const cand = {
              md:md.lord, ad:ad.lord, pd:pd.lord, sd:bestSd.lord,
              pdStartMs: Math.max(profile.birthMs, pd.startMs), pdEndMs: pd.endMs,
              sdStartMs: Math.max(profile.birthMs, bestSd.startMs), sdEndMs: bestSd.endMs,
              adStartMs: Math.max(profile.birthMs, ad.startMs), adEndMs: ad.endMs,
              peakDate: fmtDate(peakMs, profile.tz),
              ageYears: ageAt(peakMs),
              isPast: pd.endMs < nowMs,
              isNow: pd.startMs <= nowMs && pd.endMs >= nowMs,
              quick: bestRes
            };
            candidates.push(cand);

            if (bestRes.score >= Math.max(85, minPct)) {
              let era = adEraMap[adKey];
              if (!era) {
                era = {
                  md: md.lord, ad: ad.lord,
                  adStartMs: Math.max(profile.birthMs, ad.startMs), adEndMs: ad.endMs,
                  firstMs: cand.sdStartMs, lastMs: cand.sdEndMs,
                  ageMin: ageAt(Math.max(profile.birthMs, ad.startMs)),
                  ageMax: ageAt(ad.endMs),
                  peakScore: bestRes.score, peakDate: cand.peakDate,
                  peakPd: pd.lord, peakSd: bestSd.lord,
                  goldenPds: 0,
                  isPast: ad.endMs < nowMs,
                  matchedSaved: []
                };
                adEraMap[adKey] = era;
              }
              era.goldenPds += 1;
              if (cand.sdStartMs < era.firstMs) era.firstMs = cand.sdStartMs;
              if (cand.sdEndMs > era.lastMs) era.lastMs = cand.sdEndMs;
              if (bestRes.score > era.peakScore) {
                era.peakScore = bestRes.score;
                era.peakDate = cand.peakDate;
                era.peakPd = pd.lord;
                era.peakSd = bestSd.lord;
              }
            }
          }
        }
      }
    }

    // Inject any Saved/Logged Survey Events matching this rule & client so real verified dates (e.g. 2004-01-17 Marriage 92%) NEVER get skipped!
    const savedMatches = [];
    try {
      const savedEvs = S.getEvents ? S.getEvents() : [];
      const curDob = String(profile.cfg?.birthDate || "");
      for (const ev of savedEvs) {
        if (ev.eventType !== rule.id || !ev.date) continue;
        if (ev.birthDate && curDob && ev.birthDate !== curDob) continue;
        if (String(ev.id || "").startsWith("ev_bh_") && curDob !== "1975-08-19") continue;
        const full = S.evaluateEventAccuracy(profile, rule, ev.date, ev.time || "12:00");
        const c = full.chain;
        const evMidMs = (Math.max(profile.birthMs, c.sd.startMs) + c.sd.endMs) / 2;
        const svItem = {
          md: c.md.lord, ad: c.ad.lord, pd: c.pd.lord, sd: c.sd.lord,
          pdStartMs: Math.max(profile.birthMs, c.pd.startMs), pdEndMs: c.pd.endMs,
          sdStartMs: Math.max(profile.birthMs, c.sd.startMs), sdEndMs: c.sd.endMs,
          adStartMs: Math.max(profile.birthMs, c.ad.startMs), adEndMs: c.ad.endMs,
          peakDate: ev.date,
          ageYears: ageAt(evMidMs),
          savedLabel: ev.label || rule.label,
          isSavedVerified: true,
          isPast: c.pd.endMs < nowMs,
          isNow: c.pd.startMs <= nowMs && c.pd.endMs >= nowMs,
          score: full.accuracyPct,
          full
        };
        savedMatches.push(svItem);
        const adKey = `${c.md.lord}-${c.ad.lord}-${Math.round(c.ad.startMs / DAY_MS)}`;
        if (adEraMap[adKey]) {
          adEraMap[adKey].matchedSaved.push({ date: ev.date, score: full.accuracyPct, label: svItem.savedLabel, pd: c.pd.lord, sd: c.sd.lord });
        }
      }
    } catch (_) {}

    // Allow up to 2 top PDs per (MD,AD) pair so a high Jupiter PD never masks a real Moon-Venus 92% marriage event in the same AD!
    const refineList = (arr, limit) => {
      arr.sort((a, b) => b.quick.score - a.quick.score || a.sdStartMs - b.sdStartMs);
      const picked = [];
      const adCounts = Object.create(null);
      for (const item of arr) {
        const k = `${item.md}-${item.ad}`;
        if ((adCounts[k] || 0) < 2) { adCounts[k] = (adCounts[k] || 0) + 1; picked.push(item); }
        if (picked.length >= limit) break;
      }
      if (picked.length < limit) {
        for (const item of arr) {
          if (!picked.includes(item)) picked.push(item);
          if (picked.length >= limit) break;
        }
      }
      const refined = picked.map((item) => {
        const full = S.evaluateEventAccuracy(profile, rule, item.peakDate, "12:00");
        return {
          ...item,
          score: full.accuracyPct,
          full
        };
      }).filter((x) => x.score >= minPct);
      return refined;
    };

    const mergeWithSaved = (refined, isPastList) => {
      const sv = savedMatches.filter((s) => s.isPast === isPastList);
      const out = sv.slice();
      const seenKeys = new Set(sv.map((x) => `${x.md}-${x.ad}-${x.pd}-${x.sd}`));
      refined.forEach((x) => {
        const k = `${x.md}-${x.ad}-${x.pd}-${x.sd}`;
        if (!seenKeys.has(k)) { seenKeys.add(k); out.push(x); }
      });
      return out.sort((a, b) => (b.isSavedVerified ? 1 : 0) - (a.isSavedVerified ? 1 : 0) || b.score - a.score || a.sdStartMs - b.sdStartMs);
    };

    const pastRaw = candidates.filter((c) => c.isPast);
    const futureRaw = candidates.filter((c) => !c.isPast);
    const past = mergeWithSaved(refineList(pastRaw, 18), true);
    const future = mergeWithSaved(refineList(futureRaw, 16), false);

    const adEras = Object.values(adEraMap).sort((a, b) => a.adStartMs - b.adStartMs);

    // Chronological view of top upcoming windows for timeline
    const futureChrono = future.slice().sort((a, b) => a.sdStartMs - b.sdStartMs);

    return {
      rule, primary, past, future, futureChrono, adEras, savedMatches,
      scannedCandidates: candidates.length,
      goldenCount: past.filter((x) => x.score >= 90).length + future.filter((x) => x.score >= 90).length
    };
  }

  function buildFullLifeSummary(profile, fromYear, toYear) {
    const S = global.AstrolabeShaktiSurvey;
    const web = buildWeb(profile);
    const rules = S.getRules();
    const todayStr = fmtDate(Date.now(), profile.tz);
    const summary = [];

    for (const r of rules) {
      const dm = DOMAIN_META[r.id] || { icon:"★", short:r.label, primary:[r.houses[0]], remedy:"Balance the sign zone of the primary lord.", tip:"Use top V4-90 windows." };
      const natal = computeNatalDomainPotential(profile, web, r, dm.primary);
      const todayEval = S.evaluateEventAccuracy(profile, r, todayStr, "12:00");
      const scan = scanDomainWindows(profile, r, dm.primary, fromYear, toYear, 75);
      const topPast = scan.past[0] || null;
      const nextFuture = scan.futureChrono.find((x) => x.score >= 88) || scan.future[0] || null;
      const bestFuture = scan.future[0] || null;
      summary.push({
        rule: r, dm, natal, todayPct: todayEval.accuracyPct, todayEval,
        topPast, nextFuture, bestFuture, scan
      });
    }
    const overallPct = Math.round(summary.reduce((acc, s) => acc + s.natal.pct, 0) / Math.max(1, summary.length));
    const activePct = Math.round(summary.filter((s) => s.rule.rayPref !== "red").reduce((acc, s) => acc + s.todayPct, 0) / Math.max(1, summary.filter((s) => s.rule.rayPref !== "red").length));
    return { summary, overallPct, activePct, todayStr };
  }

  // ==================== ORACLE UI STATE ====================
  let _hostId = "";
  let _cfg = null;
  let _activeQuery = "full";
  let _fromYear = 1995;
  let _toYear = 2040;
  let _minPct = 80;
  let _customLabel = "Custom Life Goal";
  let _customHouses = "2,10,11";
  let _customKarakas = "Jupiter,Mercury,Sun";
  let _customRay = "green";
  let _lastProfile = null;
  let _lastSummary = null;
  let _lastQueryScan = null;
  let _showGuide = false;
  let _exactCheckDate = "";

  function ensureStyles() {
    if (document.getElementById("skOracleStyles")) return;
    const s = document.createElement("style");
    s.id = "skOracleStyles";
    s.textContent = `
      .or-wrap{display:flex;flex-direction:column;gap:12px;}
      .or-hero{background:linear-gradient(135deg,#26160e,#4c1d95 58%,#166534);color:#fff;border:2.5px solid #ffd54f;border-radius:16px;padding:14px 16px;}
      .or-hero h3{margin:0;color:#ffd54f;font-size:1.18rem;}
      .or-qgrid{display:grid;grid-template-columns:repeat(auto-fit,minmax(150px,1fr));gap:8px;}
      .or-qbtn{min-height:52px;padding:8px 10px;border-radius:12px;border:2px solid #cbd5e1;background:#fff;color:#1e293b;font-weight:800;font-size:0.84rem;cursor:pointer;display:flex;flex-direction:column;align-items:center;justify-content:center;gap:2px;transition:transform .08s,box-shadow .12s;}
      .or-qbtn:hover{border-color:#7c3aed;background:#f5f3ff;}
      .or-qbtn.active{background:linear-gradient(135deg,#4c1d95,#7c2d12);color:#ffd54f;border-color:#ffd54f;box-shadow:0 4px 14px rgba(76,29,149,0.3);}
      .or-qbtn small{font-size:0.68rem;font-weight:700;opacity:0.88;}
      .or-card{background:#fff;border:1.5px solid #cbd5e1;border-radius:13px;padding:12px;}
      .or-card h4{margin:0 0 8px;color:#4c1d95;font-size:0.96rem;border-bottom:1.5px solid #ede9fe;padding-bottom:4px;}
      .or-grid2{display:grid;grid-template-columns:repeat(auto-fit,minmax(320px,1fr));gap:12px;align-items:start;}
      .or-sbar{height:10px;background:#e2e8f0;border-radius:999px;overflow:hidden;margin-top:4px;}
      .or-sbar > i{display:block;height:100%;border-radius:999px;}
      .or-win{border:1.5px solid #cbd5e1;border-left:5px solid #7c3aed;border-radius:10px;padding:9px 11px;background:#faf8ff;margin-bottom:8px;font-size:0.8rem;}
      .or-win.gold{border-color:#16a34a;border-left-color:#16a34a;background:#f0fdf4;}
      .or-win.strong{border-color:#2563eb;border-left-color:#2563eb;background:#eff6ff;}
      .or-win.warn{border-color:#dc2626;border-left-color:#dc2626;background:#fef2f2;}
      .or-badge{display:inline-block;padding:2px 8px;border-radius:999px;font-weight:900;font-size:0.72rem;}
      .or-badge.gold{background:#166534;color:#ffd54f;}
      .or-badge.strong{background:#1d4ed8;color:#fff;}
      .or-badge.ok{background:#fef3c7;color:#92400e;}
      .or-badge.warn{background:#991b1b;color:#fff;}
      .or-kpi-row{display:grid;grid-template-columns:repeat(auto-fit,minmax(135px,1fr));gap:8px;margin-top:8px;}
      .or-kpi{background:rgba(255,255,255,0.12);border:1.5px solid rgba(255,213,79,0.55);border-radius:10px;padding:7px 9px;text-align:center;}
      .or-kpi small{display:block;font-size:0.65rem;color:#fef3c7;text-transform:uppercase;font-weight:700;}
      .or-kpi strong{font-size:1.08rem;color:#ffd54f;}
      .or-tbl{width:100%;border-collapse:collapse;font-size:0.78rem;}
      .or-tbl th{background:#4c1d95;color:#ffd54f;padding:6px 5px;text-align:left;}
      .or-tbl td{padding:5px;border:1px solid #e2e8f0;vertical-align:top;}
      .or-step{background:#fffbf2;border:1.5px solid #f59e0b;border-radius:10px;padding:9px;font-size:0.79rem;}
      .or-city-wrap{position:relative;}
      .or-city-dd{position:absolute;left:0;right:0;top:100%;z-index:80;max-height:220px;overflow-y:auto;background:#fff;border:2px solid #7c3aed;border-radius:10px;box-shadow:0 12px 28px rgba(0,0,0,0.22);display:none;}
      .or-city-dd.open{display:block;}
      .or-city-opt{width:100%;text-align:left;border:none;border-bottom:1px solid #f1f5f9;background:#fff;padding:7px 10px;font-size:0.78rem;display:flex;justify-content:space-between;cursor:pointer;}
      .or-city-opt:hover{background:#f5f3ff;}
    `;
    document.head.appendChild(s);
  }

  function defaultCfg() {
    if (global.AstrolabeShaktiSoft?._getCfg) {
      return Object.assign({}, global.AstrolabeShaktiSoft._getCfg());
    }
    return {
      name: "Bhuvnesh", birthDate: "1975-08-19", birthTime: "14:55",
      city: "Hoshiarpur, Punjab, India", lat: 31.5143, lon: 75.9115, tz: 330,
      transitDate: new Date().toISOString().slice(0, 10), transitTime: "12:00",
      ayanamsha: "lahiri", includeAbhijit: true
    };
  }

  function tierInfo(pct) {
    if (pct >= 90) return { cls:"gold", label:"🌟 90%+ GOLDEN" };
    if (pct >= 80) return { cls:"strong", label:"🟢 80–89% STRONG" };
    return { cls:"ok", label:"🟡 70–79% SUPPORTIVE" };
  }

  function renderWindowCard(item, ruleLabel, idx, isRed) {
    const t = tierInfo(item.score);
    const sc = item.full;
    const cardCls = isRed ? "warn" : (t.cls === "gold" ? "gold" : (t.cls === "strong" ? "strong" : ""));
    const badgeCls = isRed ? "warn" : t.cls;
    const badgeTxt = isRed ? `⚠ ${item.score}% CAUTION` : `${item.score}% · ${t.label}`;
    return `<div class="or-win ${cardCls}">
      <div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:6px;">
        <strong>#${idx + 1} · Peak: ${item.peakDate}${item.ageYears != null ? ` · <span style="color:#7c2d12;">Age ${item.ageYears}y</span>` : ""} <span style="font-weight:600;color:#475569;">(SD: ${fmtDate(item.sdStartMs, _lastProfile.tz)} → ${fmtDate(item.sdEndMs, _lastProfile.tz)})</span></strong>
        <span class="or-badge ${badgeCls}">${badgeTxt}</span>
      </div>
      <div style="margin-top:4px;">
        <b>4-Level Dasha:</b> ${item.md} MD → ${item.ad} AD → ${item.pd} PD → <b>${item.sd} SD</b>
        &nbsp;|&nbsp; <small style="color:#475569;">Full PD Window: ${fmtDate(item.pdStartMs, _lastProfile.tz)} → ${fmtDate(item.pdEndMs, _lastProfile.tz)}</small>
      </div>
      <div style="margin-top:3px;font-size:0.75rem;color:#334155;">
        <b>Pillars (22/20/20/18/10/10):</b> ${sc.pillars.p1}/${sc.pillars.p2}/${sc.pillars.p3}/${sc.pillars.p4}/${sc.pillars.p5}/${sc.pillars.p6} ·
        <b>Sync:</b> ${sc.syncCount}/4 ·
        <b>Double Transit:</b> Jup H${sc.doubleTransit.jupHouse}[${sc.doubleTransit.jupAct.join(",")||"—"}] &amp; Sat H${sc.doubleTransit.satHouse}[${sc.doubleTransit.satAct.join(",")||"—"}]
      </div>
      <div style="margin-top:5px;display:flex;gap:6px;flex-wrap:wrap;">
        <button type="button" class="btn btn-xs btn-gold" onclick="window.AstrolabeV490Oracle._jumpWheel('${item.peakDate}')">🔥 View on Wheel</button>
        <button type="button" class="btn btn-xs btn-green" onclick="window.AstrolabeV490Oracle._logVerified('${esc(ruleLabel)}','${esc(item.peakDate)}','${esc(sc.rule.id)}')">✓ Save / Verify Event</button>
      </div>
    </div>`;
  }

  function renderSummaryCard(sumObj) {
    const rows = sumObj.summary.map((s) => {
      const col = s.natal.pct >= 85 ? "#16a34a" : s.natal.pct >= 70 ? "#2563eb" : "#d97706";
      const nextTxt = s.nextFuture ? `<b>${s.nextFuture.peakDate}</b> (${s.nextFuture.score}%)` : "Check wider range";
      const pastTxt = s.topPast ? `<b>${s.topPast.peakDate}</b> (${s.topPast.score}%)` : "—";
      return `<tr>
        <td><button type="button" class="btn btn-xs btn-outline" style="font-weight:800;" onclick="window.AstrolabeV490Oracle._query('${s.rule.id}')">${s.dm.icon} ${esc(s.dm.short)}</button></td>
        <td style="min-width:120px;">
          <div style="display:flex;justify-content:space-between;"><b>${s.natal.pct}%</b><small>${s.natal.bestPlanet} · H${s.dm.primary.join(",")}</small></div>
          <div class="or-sbar"><i style="width:${s.natal.pct}%;background:${col};"></i></div>
        </td>
        <td><strong style="color:${s.todayPct>=85?"#166534":s.todayPct>=70?"#1d4ed8":"#92400e"};">${s.todayPct}%</strong></td>
        <td style="font-size:0.74rem;">${pastTxt}</td>
        <td style="font-size:0.74rem;">${nextTxt}</td>
        <td style="font-size:0.73rem;"><b>${esc(s.natal.bestZone)}</b><br/><small>${esc(s.dm.remedy.slice(0, 62))}…</small></td>
      </tr>`;
    }).join("");
    return `<div class="or-card">
      <h4>📊 Complete Client Life Summary Report (%-Wise Across All 7 Domains · ${esc(_cfg.name)})</h4>
      <div style="overflow-x:auto;"><table class="or-tbl">
        <thead><tr><th>Life Domain (Click)</th><th>Natal Potential %</th><th>Today %</th><th>Top Past Peak (Verify)</th><th>Next Future Golden</th><th>Best Vastu Zone &amp; Remedy</th></tr></thead>
        <tbody>${rows}</tbody>
      </table></div>
    </div>`;
  }

  function renderInto(hostEl, extCfg) {
    if (!hostEl) return;
    ensureStyles();
    if (extCfg) _cfg = Object.assign({}, _cfg || {}, extCfg);
    if (!_cfg) _cfg = defaultCfg();
    const by = Number(String(_cfg.birthDate).slice(0, 4)) || 1975;
    if (_fromYear < by + 1 || _fromYear > by + 80) _fromYear = by + 18;
    if (_toYear <= _fromYear) _toYear = Math.max(new Date().getFullYear() + 14, _fromYear + 20);

    const S = global.AstrolabeShaktiSurvey;
    const profile = S.computeWholeSignProfile(_cfg);
    _lastProfile = profile;
    const rules = S.getRules();

    // Cache full Life Summary so switching query buttons is instant (<20ms)!
    const cacheKey = `${_cfg.birthDate}|${_cfg.birthTime}|${_cfg.lat}|${_cfg.lon}|${_cfg.tz}|${_fromYear}|${_toYear}`;
    const sumObj = (_lastSummary && _lastSummary._key === cacheKey)
      ? _lastSummary
      : Object.assign(buildFullLifeSummary(profile, _fromYear, _toYear), { _key: cacheKey });
    _lastSummary = sumObj;

    // Determine active query scan
    let qHtml = "";
    if (_activeQuery === "full") {
      const goldenFutures = [];
      sumObj.summary.filter((s) => s.rule.rayPref !== "red").forEach((s) => {
        s.scan.future.slice(0, 2).forEach((w) => goldenFutures.push({ ...w, domLabel: `${s.dm.icon} ${s.dm.short}`, ruleId: s.rule.id }));
      });
      goldenFutures.sort((a, b) => a.sdStartMs - b.sdStartMs);
      const pastHighlights = [];
      sumObj.summary.filter((s) => s.rule.rayPref !== "red").forEach((s) => {
        if (s.topPast) pastHighlights.push({ ...s.topPast, domLabel: `${s.dm.icon} ${s.dm.short}`, ruleId: s.rule.id });
      });
      pastHighlights.sort((a, b) => b.score - a.score);

      const pastRedAlerts = [];
      const futureRedAlerts = [];
      sumObj.summary.filter((s) => s.rule.rayPref === "red").forEach((s) => {
        s.scan.past.slice(0, 3).forEach((w) => pastRedAlerts.push({ ...w, domLabel: `${s.dm.icon} ${s.dm.short}`, ruleId: s.rule.id }));
        s.scan.future.slice(0, 2).forEach((w) => futureRedAlerts.push({ ...w, domLabel: `${s.dm.icon} ${s.dm.short}`, ruleId: s.rule.id }));
      });
      pastRedAlerts.sort((a, b) => b.score - a.score);
      futureRedAlerts.sort((a, b) => a.sdStartMs - b.sdStartMs);

      qHtml = `${renderSummaryCard(sumObj)}
      <div class="or-grid2">
        <div class="or-card">
          <h4>⏮ Top Past Green Windows to Verify (Positive Events)</h4>
          ${pastHighlights.length ? pastHighlights.map((w, i) => `<div style="margin-bottom:4px;"><span class="or-badge ok" style="margin-bottom:3px;">${w.domLabel}</span>${renderWindowCard(w, w.domLabel, i, false)}</div>`).join("") : `<div style="font-size:0.8rem;color:#64748b;">No past windows ≥${_minPct}% in ${_fromYear}–${_toYear}. Lower threshold to 75%.</div>`}
        </div>
        <div class="or-card">
          <h4>⏭ Upcoming Golden Future Timeline (All Positive Domains)</h4>
          ${goldenFutures.length ? goldenFutures.slice(0, 8).map((w, i) => `<div style="margin-bottom:4px;"><span class="or-badge gold" style="margin-bottom:3px;">${w.domLabel}</span>${renderWindowCard(w, w.domLabel, i, false)}</div>`).join("") : `<div style="font-size:0.8rem;color:#64748b;">No future windows ≥${_minPct}% in ${_fromYear}–${_toYear}. Expand range.</div>`}
        </div>
      </div>
      <div class="or-grid2">
        <div class="or-card" style="border:2px solid #dc2626;background:#fef2f2;">
          <h4 style="color:#991b1b;border-bottom-color:#fecaca;">🔴 Past 90% Red Alerts (Accidents · Mishappenings · Health — Verify With Client!)</h4>
          ${pastRedAlerts.length ? pastRedAlerts.slice(0, 6).map((w, i) => `<div style="margin-bottom:4px;"><span class="or-badge warn" style="margin-bottom:3px;">${w.domLabel}</span>${renderWindowCard(w, w.domLabel, i, true)}</div>`).join("") : `<div style="font-size:0.8rem;color:#7f1d1d;">No strong past red-alert windows found in ${_fromYear}–${_toYear}. Try Min Score 75% or click <b>🔴 All Red Alerts</b>.</div>`}
        </div>
        <div class="or-card" style="border:2px solid #ea580c;background:#fff7ed;">
          <h4 style="color:#9a3412;border-bottom-color:#fed7aa;">🛡 Upcoming Red Caution Windows (Safety &amp; Vastu Prevention)</h4>
          ${futureRedAlerts.length ? futureRedAlerts.slice(0, 6).map((w, i) => `<div style="margin-bottom:4px;"><span class="or-badge warn" style="margin-bottom:3px;">${w.domLabel}</span>${renderWindowCard(w, w.domLabel, i, true)}</div>`).join("") : `<div style="font-size:0.8rem;color:#9a3412;">No high-risk upcoming red windows ≥${_minPct}% inside ${_fromYear}–${_toYear}.</div>`}
        </div>
      </div>`;
      _lastQueryScan = null;
    } else if (_activeQuery === "red_all") {
      const redPast = [], redFuture = [];
      sumObj.summary.filter((s) => s.rule.rayPref === "red").forEach((s) => {
        const sc = scanDomainWindows(profile, s.rule, s.dm.primary, _fromYear, _toYear, _minPct);
        sc.past.forEach((w) => redPast.push({ ...w, domLabel: `${s.dm.icon} ${s.dm.short}` }));
        sc.future.forEach((w) => redFuture.push({ ...w, domLabel: `${s.dm.icon} ${s.dm.short}` }));
      });
      redPast.sort((a, b) => b.score - a.score);
      redFuture.sort((a, b) => a.sdStartMs - b.sdStartMs);
      _lastQueryScan = null;
      qHtml = `<div class="or-card" style="border:2px solid #dc2626;background:#fef2f2;">
        <h4 style="color:#991b1b;border:none;margin:0;padding:0;font-size:1.05rem;">🔴 Combined Red Alerts Report — Accidents · Mishappenings · Health (${_fromYear}–${_toYear})</h4>
        <div style="font-size:0.78rem;color:#7f1d1d;margin-top:4px;">Found <b>${redPast.length} Past</b> &amp; <b>${redFuture.length} Future</b> red-alert periods ≥${_minPct}% (including <b>${redPast.filter(x=>x.score>=90).length + redFuture.filter(x=>x.score>=90).length} at 90%+ RED</b>). Use past peaks to confirm birth-time accuracy with the client and future peaks strictly for preventive safety &amp; Vastu protection.</div>
      </div>
      <div class="or-grid2">
        <div class="or-card" style="border:1.8px solid #dc2626;">
          <h4 style="color:#991b1b;">⏮ Past Red Alert Windows (Ask: "Any Accident / Injury / Loss Here?")</h4>
          ${redPast.length ? redPast.slice(0, 10).map((w, i) => `<div style="margin-bottom:4px;"><span class="or-badge warn" style="margin-bottom:3px;">${w.domLabel}</span>${renderWindowCard(w, w.domLabel, i, true)}</div>`).join("") : `<div style="font-size:0.8rem;color:#64748b;">No past red windows ≥${_minPct}%. Try lowering Min Score to 75%.</div>`}
        </div>
        <div class="or-card" style="border:1.8px solid #ea580c;">
          <h4 style="color:#9a3412;">🛡 Future Red Caution Windows (Plan Prevention &amp; Remedies)</h4>
          ${redFuture.length ? redFuture.slice(0, 10).map((w, i) => `<div style="margin-bottom:4px;"><span class="or-badge warn" style="margin-bottom:3px;">${w.domLabel}</span>${renderWindowCard(w, w.domLabel, i, true)}</div>`).join("") : `<div style="font-size:0.8rem;color:#64748b;">No future red windows ≥${_minPct}%.</div>`}
        </div>
      </div>`;
    } else {
      let targetRule, primary, dm;
      if (_activeQuery === "custom") {
        const hs = _customHouses.split(",").map((x) => Number(x.trim())).filter((n) => n >= 1 && n <= 12);
        const ks = _customKarakas.split(",").map((s) => s.trim()).filter(Boolean);
        targetRule = { id:"custom_query", label:_customLabel || "Custom Query", houses: hs.length ? hs : [2,10,11], karakas: ks.length ? ks : ["Jupiter"], rayPref:_customRay };
        primary = [targetRule.houses[0]];
        dm = { icon:"🧪", short:targetRule.label, primary, remedy:"Activate the Vastu zone of your primary house lord & maintain green ray alignment.", tip:"Custom query uses the exact same V4-90 6-pillar scoring engine." };
      } else {
        targetRule = rules.find((r) => r.id === _activeQuery) || rules[0];
        dm = DOMAIN_META[targetRule.id] || { icon:"★", short:targetRule.label, primary:[targetRule.houses[0]], remedy:"Balance the sign zone of the primary lord.", tip:"Cross-check with partner/family charts." };
        primary = dm.primary;
      }
      const qScan = scanDomainWindows(profile, targetRule, primary, _fromYear, _toYear, _minPct);
      _lastQueryScan = { qScan, dm, targetRule };
      const isRed = targetRule.rayPref === "red";
      qHtml = `<div class="or-card" style="border:2px solid #7c3aed;background:#faf8ff;">
        <div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:8px;">
          <div>
            <h4 style="border:none;margin:0;padding:0;font-size:1.05rem;">${dm.icon} Query Result: ${esc(targetRule.label)} (${_fromYear}–${_toYear})</h4>
            <div style="font-size:0.76rem;color:#475569;">Primary: <b>H${primary.join(", H")}</b> · All Target Houses: <b>H${targetRule.houses.join(", H")}</b> · Karakas: <b>${targetRule.karakas.join(", ")}</b> · 90%+ Golden Found: <b>${qScan.goldenCount}</b></div>
          </div>
          <span class="or-badge ${isRed ? "warn" : "gold"}">${qScan.past.length} Past · ${qScan.future.length} Future</span>
        </div>
        <div style="margin-top:6px;background:#fff;border-left:4px solid #16a34a;padding:7px 10px;border-radius:6px;font-size:0.77rem;">
          <b>🏠 Practical Vastu Remedy:</b> ${esc(dm.remedy)}<br/>
          <b>💡 Consultation Tip:</b> ${esc(dm.tip)}
        </div>
      </div>
      ${qScan.adEras && qScan.adEras.length ? (() => {
        const pa = dm.primeAge;
        const higherCount = qScan.savedMatches.length
          ? qScan.past.filter((w) => !w.isSavedVerified && w.score > qScan.savedMatches[0].score).length
          : 0;
        return `<div class="or-card" style="border:1.8px solid #d97706;background:#fffbeb;">
          <h4 style="color:#92400e;border-bottom-color:#fde68a;">🧭 Blind Scan Reconciliation — Chronological Antardasha Eras (${qScan.scannedCandidates} PDs Scanned)</h4>
          <div style="font-size:0.76rem;color:#78350f;margin-bottom:6px;">
            ${qScan.savedMatches.length
              ? `Exact PDF Score for <b>${esc(qScan.savedMatches[0].peakDate)}</b> = <b>${qScan.savedMatches[0].score}%</b> (${qScan.savedMatches[0].md}→${qScan.savedMatches[0].ad}→${qScan.savedMatches[0].pd}→${qScan.savedMatches[0].sd}). In a pure blind score-only sort, <b>${higherCount}</b> other past windows scored higher (up to ${qScan.past.filter(w=>!w.isSavedVerified)[0]?.score || 98}%), which is why grouping chronologically by Antardasha &amp; Age immediately exposes the true event corridor below.`
              : `Grouped chronologically by <b>MD → AD</b> and native age so high scores in later years never hide an earlier prime-age corridor.`}
          </div>
          <div style="overflow-x:auto;"><table class="or-tbl">
            <thead><tr><th>MD → AD Era</th><th>Era Dates</th><th>Age</th><th>Golden PDs</th><th>Best Blind Peak</th><th>Reconciliation Status</th></tr></thead>
            <tbody>${qScan.adEras.slice(0, 14).map((er) => {
              const isPrime = pa && er.ageMax >= pa[0] && er.ageMin <= pa[1];
              const hasSaved = er.matchedSaved && er.matchedSaved.length;
              return `<tr style="${hasSaved ? "background:#dcfce7;font-weight:700;" : (isPrime ? "background:#fef9c3;" : "")}">
                <td><b>${er.md} → ${er.ad}</b></td>
                <td>${fmtMonthYear(er.adStartMs, profile.tz)} – ${fmtMonthYear(er.adEndMs, profile.tz)}</td>
                <td>${er.ageMin}–${er.ageMax}y${isPrime ? " <span class=\"or-badge ok\">Prime</span>" : ""}</td>
                <td>${er.goldenPds}</td>
                <td>${er.peakDate} (<b>${er.peakScore}%</b> · ${er.peakPd}›${er.peakSd})</td>
                <td>${hasSaved ? er.matchedSaved.map((m) => `<span class="or-badge gold">✓ ${m.date} (${m.score}% · ${m.pd}›${m.sd})</span>`).join(" ") : (er.isPast ? (isPrime ? "Verify w/ client" : "Past era") : "Future era")}</td>
              </tr>`;
            }).join("")}</tbody>
          </table></div>
        </div>`;
      })() : ""}
      <div class="or-grid2">
        <div class="or-card">
          <h4>⏮ PAST Peak Windows (Verified Real Records + Top Scanned Matches)</h4>
          <div style="display:flex;gap:6px;flex-wrap:wrap;margin-bottom:8px;background:#f8fafc;padding:7px;border-radius:8px;border:1px solid #cbd5e1;">
            <input type="date" id="orExactDate" value="${esc(_exactCheckDate)}" style="padding:5px 7px;border:1.5px solid #7c3aed;border-radius:7px;font-weight:700;"/>
            <button type="button" class="btn btn-xs btn-green" onclick="window.AstrolabeV490Oracle._checkExactDate()">Check Exact Date</button>
          </div>
          ${_exactCheckDate ? (() => {
            const ef = S.evaluateEventAccuracy(profile, targetRule, _exactCheckDate, "12:00");
            const ec = ef.chain;
            return `<div class="or-win ${ef.accuracyPct>=90?"gold":"strong"}" style="border-width:2px;margin-bottom:10px;">
              <strong>🔎 Exact Date Scan: ${_exactCheckDate} (${esc(targetRule.label)}) → <span style="color:#166534;">${ef.accuracyPct}% MATCH</span></strong><br/>
              <small><b>4L Chain:</b> ${ec.md.lord} → ${ec.ad.lord} → ${ec.pd.lord} → <b>${ec.sd.lord}</b> · <b>Pillars:</b> ${ef.pillars.p1}/${ef.pillars.p2}/${ef.pillars.p3}/${ef.pillars.p4}/${ef.pillars.p5}/${ef.pillars.p6} · <b>Sync:</b> ${ef.syncCount}/4</small>
            </div>`;
          })() : ""}
          ${qScan.past.length ? qScan.past.slice(0, 12).map((w, i) => `${w.isSavedVerified ? `<div style="margin-bottom:2px;"><span class="or-badge gold">✓ VERIFIED SAVED RECORD: ${esc(w.savedLabel || w.peakDate)}</span></div>` : ""}${renderWindowCard(w, targetRule.label, i, isRed)}`).join("") : `<div style="font-size:0.8rem;color:#64748b;">No past windows ≥${_minPct}% found in ${_fromYear}–${_toYear}. Try threshold 75% or earlier From Year.</div>`}
        </div>
        <div class="or-card">
          <h4>⏭ FUTURE Golden Windows (Best Dates to Predict &amp; Plan)</h4>
          ${qScan.futureChrono.length ? qScan.futureChrono.slice(0, 10).map((w, i) => renderWindowCard(w, targetRule.label, i, isRed)).join("") : `<div style="font-size:0.8rem;color:#64748b;">No future windows ≥${_minPct}% found in ${_fromYear}–${_toYear}. Try expanding To Year or lowering threshold.</div>`}
        </div>
      </div>`;
    }

    const entries = (() => {
      try { const ws = global.AstrolabeWebData?.ensureWebState?.(); return (ws && Array.isArray(ws.entries)) ? ws.entries : []; } catch (_) { return []; }
    })();
    const allCities = global.AstrolabeCities?.getAll ? global.AstrolabeCities.getAll() : [];
    const cityOpts = allCities.map((c) => `<option value="${esc(c.label)}"></option>`).join("");

    const guideHtml = _showGuide ? `<div class="or-card" style="background:#fffbf2;border:2px solid #f59e0b;">
      <h4>🎓 How to Use V4-90 With a Live Client in 3 Minutes</h4>
      <div style="display:grid;grid-template-columns:repeat(auto-fit,minmax(210px,1fr));gap:8px;">
        <div class="or-step"><b>Step 1 — Verify Birth Time (30 sec)</b><br/>Enter client DOB/Time/City → click <b>💍 Marriage</b> or <b>💼 Job</b> → confirm 1–2 <b>PAST</b> 90%+ peak dates match their real memory. If exact, birth time is locked!</div>
        <div class="or-step"><b>Step 2 — Answer Their Question (30 sec)</b><br/>Tap the exact query button (Marriage / Kids / Job / Property / Wealth / Travel / Health). Give them the top <b>🌟 90%+ GOLDEN</b> future Sookshma &amp; PD windows.</div>
        <div class="or-step"><b>Step 3 — Cross-Check Wheel &amp; Vastu (60 sec)</b><br/>Tap <b>🔥 View on Wheel</b> on the winning window. Check Green/Red rays on Janma &amp; Karma Nakshatras, then give the exact <b>Vastu Zone Remedy</b> shown above.</div>
        <div class="or-step"><b>Step 4 — Deliver Report (30 sec)</b><br/>Click <b>📋 Copy WhatsApp</b> for instant follow-up OR <b>🖨 Print Client PDF</b> to hand over a polished A4 Life Summary &amp; Predictions Report!</div>
      </div>
    </div>` : "";

    hostEl.innerHTML = `<div class="or-wrap">
      <div class="or-hero">
        <div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:8px;">
          <div>
            <h3>🎯 V4-90 Client Oracle · Life Summary (%) &amp; Past/Future Event Predictor</h3>
            <small style="color:#fef3c7;">Astrolab△E 4-Level Vimshottari (MD→AD→PD→SD · NO Pran) + 2-Tier KP (Star→SL · NO SSL) + Double Transit + Shakti Rays</small>
          </div>
          <div style="display:flex;gap:6px;flex-wrap:wrap;">
            <button type="button" class="btn btn-xs btn-outline" style="background:#fff;color:#4c1d95;" onclick="window.AstrolabeV490Oracle._toggleGuide()">${_showGuide ? "Hide Guide" : "🎓 3-Min Client Guide"}</button>
            <button type="button" class="btn btn-xs btn-gold" onclick="window.AstrolabeV490Oracle.printClientPdf()">🖨 Print Client PDF</button>
            <button type="button" class="btn btn-xs btn-green" onclick="window.AstrolabeV490Oracle.copyWhatsApp()">📋 Copy WhatsApp</button>
            <button type="button" class="btn btn-xs btn-blue" onclick="window.AstrolabeV490Oracle.exportCsv()">📑 Export CSV</button>
            <a href="bhuvnesh-accuracy-scan-report.html?v=20270102b" target="_blank" rel="noopener" class="btn btn-xs btn-gold" style="text-decoration:none;display:inline-flex;align-items:center;">📄 Bhuvnesh 91% PDF</a>
          </div>
        </div>
        <div class="or-kpi-row">
          <div class="or-kpi"><small>Client &amp; Lagna</small><strong>${esc(_cfg.name)} · ${ZODIAC[profile.lagnaSign]}</strong></div>
          <div class="or-kpi"><small>Life Harmony Avg</small><strong>${sumObj.overallPct}%</strong></div>
          <div class="or-kpi"><small>Today Active Avg</small><strong>${sumObj.activePct}%</strong></div>
          <div class="or-kpi"><small>Janma Moon Nak</small><strong>${profile.planetMeta.Moon.nakshatra}</strong></div>
          <div class="or-kpi"><small>Scan Range</small><strong>${_fromYear} – ${_toYear}</strong></div>
        </div>
      </div>

      ${guideHtml}

      <div class="or-card">
        <div style="display:grid;grid-template-columns:repeat(auto-fit,minmax(130px,1fr));gap:7px;align-items:end;">
          <div><label style="font-size:0.7rem;font-weight:800;color:#4c1d95;">Client Name</label><input id="orName" value="${esc(_cfg.name)}" style="width:100%;padding:6px;border:1.5px solid #cbd5e1;border-radius:8px;font-weight:700;"/></div>
          <div><label style="font-size:0.7rem;font-weight:800;color:#4c1d95;">Birth Date</label><input id="orBDate" type="date" value="${esc(_cfg.birthDate)}" style="width:100%;padding:6px;border:1.5px solid #cbd5e1;border-radius:8px;font-weight:700;"/></div>
          <div><label style="font-size:0.7rem;font-weight:800;color:#4c1d95;">Birth Time</label><input id="orBTime" type="time" value="${esc(_cfg.birthTime)}" style="width:100%;padding:6px;border:1.5px solid #cbd5e1;border-radius:8px;font-weight:700;"/></div>
          <div class="or-city-wrap" style="grid-column:span 2;min-width:190px;"><label style="font-size:0.7rem;font-weight:800;color:#4c1d95;">City (${allCities.length} Cities)</label><input id="orCity" list="orCityList" autocomplete="off" value="${esc(_cfg.city)}" style="width:100%;padding:6px;border:1.5px solid #cbd5e1;border-radius:8px;font-weight:700;"/><datalist id="orCityList">${cityOpts}</datalist><div id="orCityDd" class="or-city-dd"></div></div>
          <div><label style="font-size:0.7rem;font-weight:800;color:#4c1d95;">From Year</label><input id="orFromY" type="number" value="${_fromYear}" style="width:100%;padding:6px;border:1.5px solid #cbd5e1;border-radius:8px;font-weight:700;"/></div>
          <div><label style="font-size:0.7rem;font-weight:800;color:#4c1d95;">To Year</label><input id="orToY" type="number" value="${_toYear}" style="width:100%;padding:6px;border:1.5px solid #cbd5e1;border-radius:8px;font-weight:700;"/></div>
          <div><label style="font-size:0.7rem;font-weight:800;color:#4c1d95;">Min Score %</label><select id="orMinPct" style="width:100%;padding:6px;border:1.5px solid #cbd5e1;border-radius:8px;font-weight:700;">
            <option value="90" ${_minPct===90?"selected":""}>🌟 90%+ Golden Only</option>
            <option value="85" ${_minPct===85?"selected":""}>🟢 85%+ High</option>
            <option value="80" ${_minPct===80?"selected":""}>🟢 80%+ Strong</option>
            <option value="75" ${_minPct===75?"selected":""}>🟡 75%+ Broad</option>
          </select></div>
          <div style="display:flex;gap:5px;flex-wrap:wrap;">
            <button type="button" class="btn btn-sm btn-gold" onclick="window.AstrolabeV490Oracle._applyInputs()">🔄 Scan</button>
            ${entries.length ? `<select id="orMasterImp" style="padding:5px;border:1.5px solid #7c3aed;border-radius:8px;font-size:0.73rem;max-width:125px;"><option value="">Import Client…</option>${entries.slice(0, 60).map((e, i) => `<option value="${i}">${esc(e.personName || "Client")}</option>`).join("")}</select>` : ""}
          </div>
        </div>
      </div>

      <div class="or-card">
        <h4>⚡ One-Click Client Query Buttons (Ask Anything — Instant V4-90 Past &amp; Future Timing)</h4>
        <div class="or-qgrid">
          ${[
            ["full","🌟 Full Life Scan","All 7 Domains %"],
            ["marriage","💍 When Marriage?","H7 · H2 · H11"],
            ["kids_birth","👶 When Kids?","H5 · H9 · H2 · H11"],
            ["job_promotion","💼 Job / Promotion?","H10 · H2 · H6 · H11"],
            ["property","🏠 Property / Home?","H4 · H11 · H12"],
            ["wealth","💰 Wealth / Business?","H2 · H11 · H6 · H10"],
            ["travel","✈ Foreign Travel?","H9 · H12 · H3"],
            ["health_alert","🩺 Health / Surgery","H6 · H8 · H1 · H12 (RED)"],
            ["accident_alert","🚗 Accidents / Injury","H6 · H8 · H4 · H12 (RED)"],
            ["mishap_alert","⚠ Mishappening / Loss","H8 · H12 · H2 · H6 (RED)"],
            ["red_all","🔴 All Red Alerts","Past & Future 90% RED"],
            ["custom","🧪 Custom Query","Any Houses & Karakas"]
          ].map(([id, lbl, sub]) => `<button type="button" class="or-qbtn ${_activeQuery === id ? "active" : ""}" onclick="window.AstrolabeV490Oracle._query('${id}')"><span>${lbl}</span><small>${sub}</small></button>`).join("")}
        </div>
        ${_activeQuery === "custom" ? `<div style="margin-top:9px;display:flex;flex-wrap:wrap;gap:6px;background:#f5f3ff;padding:8px;border-radius:10px;border:1px solid #c4b5fd;">
          <input id="orCLabel" value="${esc(_customLabel)}" placeholder="Query title (e.g. Court Win / Exam / Visa)" style="min-width:160px;padding:5px 8px;border:1px solid #c4b5fd;border-radius:7px;"/>
          <input id="orCHouses" value="${esc(_customHouses)}" placeholder="Houses e.g. 6,10,11" style="width:120px;padding:5px 8px;border:1px solid #c4b5fd;border-radius:7px;"/>
          <input id="orCKarakas" value="${esc(_customKarakas)}" placeholder="Karakas e.g. Jupiter,Sun" style="min-width:170px;padding:5px 8px;border:1px solid #c4b5fd;border-radius:7px;"/>
          <select id="orCRay" style="padding:5px;border:1px solid #c4b5fd;border-radius:7px;"><option value="green" ${_customRay==="green"?"selected":""}>Green (+)</option><option value="red" ${_customRay==="red"?"selected":""}>Red (−)</option><option value="any" ${_customRay==="any"?"selected":""}>Any</option></select>
          <button type="button" class="btn btn-xs btn-green" onclick="window.AstrolabeV490Oracle._runCustom()">Run Custom Scan</button>
        </div>` : ""}
      </div>

      ${qHtml}
    </div>`;

    // Wire Master DB Import
    const imp = document.getElementById("orMasterImp");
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
      _fromYear = (Number(String(_cfg.birthDate).slice(0, 4)) || 1990) + 18;
      _toYear = Math.max(new Date().getFullYear() + 14, _fromYear + 20);
      renderInto(hostEl, _cfg);
    };

    // Wire searchable 540-city dropdown
    const cityIn = document.getElementById("orCity");
    const cityDd = document.getElementById("orCityDd");
    const applyCity = (hit) => {
      if (!hit) return;
      _cfg.city = hit.label; _cfg.lat = hit.lat; _cfg.lon = hit.lon; _cfg.tz = hit.tz;
      if (cityIn) cityIn.value = hit.label;
      if (cityDd) cityDd.classList.remove("open");
    };
    const renderDd = (q) => {
      if (!cityDd) return;
      const m = global.AstrolabeCities?.search ? global.AstrolabeCities.search(q, 540, "all") : allCities;
      const shown = m.slice(0, 120);
      cityDd.innerHTML = shown.map((c, i) => `<button type="button" class="or-city-opt" data-i="${i}"><span>${esc(c.label)}</span><small>TZ ${c.tz}</small></button>`).join("");
      cityDd.querySelectorAll(".or-city-opt").forEach((b) => {
        b.onmousedown = (ev) => { ev.preventDefault(); applyCity(shown[Number(b.dataset.i)]); };
      });
      cityDd.classList.add("open");
    };
    if (cityIn) {
      cityIn.onfocus = () => renderDd(cityIn.value === _cfg.city ? "" : cityIn.value);
      cityIn.oninput = () => renderDd(cityIn.value);
      cityIn.onblur = () => setTimeout(() => cityDd && cityDd.classList.remove("open"), 160);
    }
  }

  function readInputs() {
    const val = (id, fb) => { const el = document.getElementById(id); return el && el.value !== "" ? el.value : fb; };
    _cfg.name = val("orName", _cfg.name);
    _cfg.birthDate = val("orBDate", _cfg.birthDate);
    _cfg.birthTime = val("orBTime", _cfg.birthTime);
    const nextCity = val("orCity", _cfg.city);
    if (nextCity !== _cfg.city) {
      const hit = global.AstrolabeCities?.findByLabel?.(nextCity);
      if (hit) { _cfg.city = hit.label; _cfg.lat = hit.lat; _cfg.lon = hit.lon; _cfg.tz = hit.tz; }
      else _cfg.city = nextCity;
    }
    _fromYear = Number(val("orFromY", _fromYear)) || _fromYear;
    _toYear = Number(val("orToY", _toYear)) || _toYear;
    _minPct = Number(val("orMinPct", _minPct)) || 80;
  }

  function buildWhatsAppText() {
    if (!_lastProfile || !_lastSummary) return "";
    const p = _lastProfile, s = _lastSummary;
    const lines = [
      `🌟 *Astrolab△E — V4-90 Client Life Summary & Timing*`,
      `👤 *Client:* ${_cfg.name} (${_cfg.birthDate}, ${_cfg.birthTime})`,
      `📍 *City:* ${_cfg.city}`,
      `🧭 *Lagna:* ${ZODIAC[p.lagnaSign]} | *Moon:* ${p.planetMeta.Moon.nakshatra}`,
      `📊 *Life Harmony:* ${s.overallPct}% | *Today Active:* ${s.activePct}%`,
      ``,
      `*Domain-wise Potential & Next Golden Window:*`
    ];
    s.summary.forEach((d) => {
      const nxt = d.nextFuture ? `${d.nextFuture.peakDate} (${d.nextFuture.score}%)` : "Expand range";
      lines.push(`${d.dm.icon} *${d.dm.short}:* ${d.natal.pct}% natal | Next: ${nxt} | Vastu: ${d.natal.bestZone}`);
    });
    if (_lastQueryScan) {
      lines.push(``, `🔎 *Query: ${_lastQueryScan.targetRule.label}*`);
      _lastQueryScan.qScan.futureChrono.slice(0, 3).forEach((w, i) => {
        lines.push(`  ${i + 1}. ${w.peakDate} — *${w.score}%* (${w.md}›${w.ad}›${w.pd}›${w.sd})`);
      });
    }
    lines.push(``, `_Powered by Astrolab△E V4-90 Formula (4-Level · No Pran · No SSL)_`);
    return lines.join("\n");
  }

  function copyWhatsApp() {
    const txt = buildWhatsAppText();
    if (!txt) return;
    if (navigator.clipboard?.writeText) {
      navigator.clipboard.writeText(txt).then(() => {
        if (typeof global.toast === "function") global.toast("✓ WhatsApp summary copied! Paste directly to client.");
      }).catch(() => alert(txt));
    } else alert(txt);
  }

  function exportCsv() {
    if (!_lastSummary) return;
    const rows = [["Domain","NatalPct","TodayPct","PastPeakDate","PastPct","NextFutureDate","FuturePct","DashaChain4L","BestVastuZone"]];
    _lastSummary.summary.forEach((s) => {
      rows.push([
        s.rule.label, s.natal.pct, s.todayPct,
        s.topPast?.peakDate || "", s.topPast?.score || "",
        s.nextFuture?.peakDate || "", s.nextFuture?.score || "",
        s.nextFuture ? `${s.nextFuture.md}>${s.nextFuture.ad}>${s.nextFuture.pd}>${s.nextFuture.sd}` : "",
        s.natal.bestZone
      ]);
    });
    const csv = rows.map((r) => r.map((v) => `"${String(v).replace(/"/g, '""')}"`).join(",")).join("\n");
    const blob = new Blob([csv], { type:"text/csv;charset=utf-8" });
    const a = document.createElement("a");
    a.href = URL.createObjectURL(blob);
    a.download = `v490-client-report-${(_cfg.name || "client").toLowerCase().replace(/[^a-z0-9]+/g,"-")}.csv`;
    document.body.appendChild(a); a.click(); a.remove();
  }

  function printClientPdf() {
    if (!_lastProfile || !_lastSummary) return;
    const p = _lastProfile, s = _lastSummary;
    const wsSvg = global.AstrolabeShaktiSurvey.buildWholeSignSvg(p, "", false);
    const sumRows = s.summary.map((d) => `<tr>
      <td><b>${d.dm.icon} ${esc(d.dm.short)}</b></td>
      <td><b>${d.natal.pct}%</b></td>
      <td>${d.todayPct}%</td>
      <td>${d.topPast ? `${d.topPast.peakDate} (<b>${d.topPast.score}%</b>)` : "—"}</td>
      <td>${d.nextFuture ? `${d.nextFuture.peakDate} (<b>${d.nextFuture.score}%</b>)<br/><small>${d.nextFuture.md}›${d.nextFuture.ad}›${d.nextFuture.pd}›${d.nextFuture.sd}</small>` : "—"}</td>
      <td><b>${esc(d.natal.bestZone)}</b><br/><small>${esc(d.dm.remedy)}</small></td>
    </tr>`).join("");

    const detailBlocks = s.summary.map((d) => {
      const fRows = d.scan.futureChrono.slice(0, 4).map((w) => `<tr>
        <td><b>${w.peakDate}</b><br/><small>${fmtDate(w.pdStartMs, p.tz)} → ${fmtDate(w.pdEndMs, p.tz)}</small></td>
        <td>${w.md} → ${w.ad} → ${w.pd} → <b>${w.sd}</b></td>
        <td>${w.full.pillars.p1}/${w.full.pillars.p2}/${w.full.pillars.p3}/${w.full.pillars.p4}/${w.full.pillars.p5}/${w.full.pillars.p6}</td>
        <td>Jup H${w.full.doubleTransit.jupHouse} · Sat H${w.full.doubleTransit.satHouse}</td>
        <td><b>${w.score}%</b></td>
      </tr>`).join("");
      const pRows = d.scan.past.slice(0, 2).map((w) => `<tr>
        <td><b>${w.peakDate}</b> (${w.isSavedVerified ? "✓ Verified" : "Past"})</td>
        <td>${w.md} → ${w.ad} → ${w.pd} → <b>${w.sd}</b></td>
        <td>${w.full.pillars.p1}/${w.full.pillars.p2}/${w.full.pillars.p3}/${w.full.pillars.p4}/${w.full.pillars.p5}/${w.full.pillars.p6}</td>
        <td>Jup H${w.full.doubleTransit.jupHouse} · Sat H${w.full.doubleTransit.satHouse}</td>
        <td><b>${w.score}%</b></td>
      </tr>`).join("");
      return `<div style="page-break-inside:avoid;border:1.8px solid #7c3aed;border-radius:10px;padding:10px;margin-bottom:10px;">
        <h3 style="margin:0 0 4px;color:#4c1d95;">${d.dm.icon} ${esc(d.rule.label)} — Natal Potential ${d.natal.pct}% | Primary H${d.dm.primary.join(",")}</h3>
        <div style="font-size:9.5px;margin-bottom:5px;"><b>Vastu Remedy:</b> ${esc(d.dm.remedy)}</div>
        <table><thead><tr><th>Window / Peak</th><th>4-Level Dasha (No Pran)</th><th>Pillars (22/20/20/18/10/10)</th><th>Double Transit</th><th>V4-90 %</th></tr></thead>
        <tbody>${pRows}${fRows || `<tr><td colspan="5">No windows ≥${_minPct}% in ${_fromYear}–${_toYear}.</td></tr>`}</tbody></table>
      </div>`;
    }).join("");

    const w = window.open("", "_blank", "width=980,height=840");
    if (!w) { alert("Please allow popups to print the Client V4-90 PDF."); return; }
    w.document.write(`<!DOCTYPE html><html><head><meta charset="utf-8"><title>V4-90 Client Report — ${esc(_cfg.name)}</title>
      <style>body{font-family:Segoe UI,Arial,sans-serif;padding:16px;color:#1e293b;font-size:10.5px;line-height:1.4;}
      .hdr{background:linear-gradient(135deg,#26160e,#4c1d95,#166534);color:#fff;padding:14px;border-radius:10px;border:2px solid #d4a33b;margin-bottom:10px;}
      .hdr h1{margin:0;color:#ffd54f;font-size:1.3rem;}
      table{width:100%;border-collapse:collapse;font-size:9.5px;margin:5px 0;}
      th{background:#4c1d95;color:#ffd54f;padding:5px 4px;text-align:left;} td{padding:4px;border:1px solid #cbd5e1;vertical-align:top;}
      .pagebrk{page-break-before:always;}
      @media print{button{display:none;}}</style></head><body>
      <button onclick="window.print()" style="float:right;padding:8px 14px;font-weight:bold;background:#ffd54f;border:1px solid #26160e;border-radius:8px;cursor:pointer;">🖨 Print / Save A4 PDF</button>
      <div class="hdr">
        <h1>Astrolab△E — V4-90 Client Life Summary &amp; Predictions Report</h1>
        <div><b>Client:</b> ${esc(_cfg.name)} | <b>DOB:</b> ${esc(_cfg.birthDate)} ${esc(_cfg.birthTime)} | <b>City:</b> ${esc(_cfg.city)} | <b>Lagna:</b> ${ZODIAC[p.lagnaSign]} | <b>Moon:</b> ${p.planetMeta.Moon.nakshatra}</div>
        <div><b>Life Harmony:</b> ${s.overallPct}% | <b>Today Active:</b> ${s.activePct}% | <b>Scan Range:</b> ${_fromYear}–${_toYear} | <b>Engine:</b> V4-90 (4-Level · No Pran · No SSL)</div>
      </div>
      <div style="display:grid;grid-template-columns:280px 1fr;gap:12px;align-items:start;">
        <div>${wsSvg}</div>
        <div>
          <h3 style="margin:0 0 5px;color:#4c1d95;">Domain-Wise Life Summary &amp; Golden Windows</h3>
          <table><thead><tr><th>Domain</th><th>Natal %</th><th>Today %</th><th>Past Verify</th><th>Next Golden</th><th>Vastu Zone &amp; Remedy</th></tr></thead><tbody>${sumRows}</tbody></table>
        </div>
      </div>
      <div class="pagebrk">
        <h2 style="color:#4c1d95;margin-top:0;">Detailed Past Verification &amp; Future Timing Windows (${_fromYear}–${_toYear})</h2>
        ${detailBlocks}
      </div>
      </body></html>`);
    w.document.close();
  }

  function rerender() {
    if (_hostId) {
      const el = document.getElementById(_hostId);
      if (el) renderInto(el, _cfg);
    }
  }

  global.AstrolabeV490Oracle = {
    mount(hostId) {
      _hostId = hostId;
      if (!_cfg) _cfg = defaultCfg();
      const el = document.getElementById(hostId);
      if (el) renderInto(el, _cfg);
    },
    renderInto,
    buildFullLifeSummary,
    scanDomainWindows,
    buildWhatsAppText,
    printClientPdf,
    copyWhatsApp,
    exportCsv,
    _toggleGuide() { _showGuide = !_showGuide; rerender(); },
    _query(id) { _activeQuery = id; _exactCheckDate = ""; rerender(); },
    _checkExactDate() {
      _exactCheckDate = document.getElementById("orExactDate")?.value || "";
      rerender();
    },
    _applyInputs() { readInputs(); _lastSummary = null; rerender(); },
    _runCustom() {
      _customLabel = document.getElementById("orCLabel")?.value || _customLabel;
      _customHouses = document.getElementById("orCHouses")?.value || _customHouses;
      _customKarakas = document.getElementById("orCKarakas")?.value || _customKarakas;
      _customRay = document.getElementById("orCRay")?.value || _customRay;
      _activeQuery = "custom";
      rerender();
    },
    _jumpWheel(dateStr) {
      if (global.AstrolabeShaktiSoft?._jumpToDate) {
        if (typeof global.openSoftwareModule === "function") global.openSoftwareModule("shakti");
        global.AstrolabeShaktiSoft._jumpToDate(dateStr);
      }
    },
    _logVerified(label, dateStr, evType) {
      try {
        const KEY = "astrolabe_shakti_events_v1";
        const raw = JSON.parse(localStorage.getItem(KEY) || "null");
        const list = Array.isArray(raw) ? raw : (global.AstrolabeShaktiSurvey?.getEvents?.() || []);
        list.unshift({ id:"ev_" + Date.now(), eventType: evType === "custom_query" ? "wealth" : evType, label:`${label} (V4-90 Peak)`, date:dateStr, time:"12:00", birthDate:_cfg?.birthDate || "", note:"Saved from V4-90 Client Oracle" });
        localStorage.setItem(KEY, JSON.stringify(list.slice(0, 120)));
        _lastSummary = null;
        rerender();
        if (typeof global.toast === "function") global.toast(`✓ Saved ${label} (${dateStr}) to Survey History!`);
      } catch (_) {}
    }
  };
})(typeof window !== "undefined" ? window : globalThis);
