package com.example.astrology

import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.Locale
import java.util.UUID
import kotlin.math.floor

/**
 * Krishnamurti Paddhati (KP) / Vedic Sub-Lord decomposition of a sidereal longitude.
 */
data class RashiNakshatraSubLord(
  val rashi: ZodiacSign,
  val rashiLord: DashaLord,
  val degreeInSign: Double,
  val nakshatra: Nakshatra,
  val pada: Int,
  val nakshatraLord: DashaLord,
  val subLord: DashaLord,
) {
  fun formattedCompact(): String =
    "${rashi.vedicName} (${rashiLord.displayName}) · ${nakshatra.displayName} P$pada (${nakshatraLord.displayName}) · Sub: ${subLord.displayName}"
}

enum class PredictionSection(val titleEn: String, val titleHi: String) {
  NATAL_PLANETS_BHAVAS("1. Ascendant, 9 Planets & 12 Bhavas", "1. लग्न, 9 ग्रह एवं 12 भाव"),
  DASHA_UPTO_SHUKSHMA("2. Mahadasha up to Shukshma", "2. महादशा से सूक्ष्म दशा तक"),
  VARSHAPHAL("3. Varshaphal (Annual Solar Return)", "3. वर्षफल (ग्रह व मुद्‍दा दशा)"),
  TRANSITS("4. Current Transits (from Lagna)", "4. वर्तमान गोचर (लग्न से)"),
}

data class PredictiveFinding(
  val id: String,
  val section: PredictionSection,
  val title: String,
  val placementLine: String,
  val rashiSubLine: String,
  val prediction: String,
  val isProblem: Boolean, // true = Red (problem/weak), false = Green (supportive/strong)
  val primaryLord: DashaLord,
  val remedyHint: String = "",
)

data class BhavaPredictionItem(
  val houseNumber: Int,
  val domain: String,
  val rashiSub: RashiNakshatraSubLord,
  val occupants: List<String>,
  val isProblem: Boolean,
  val summary: String,
)

data class VedicRemedyItem(
  val lord: DashaLord,
  val title: String,
  val mantra: String,
  val daanAndAction: String,
  val bestDay: String,
  val reasonSummary: String,
)

data class WeakKundliPredictiveReport(
  val id: String = UUID.randomUUID().toString(),
  val chartId: Long,
  val clientName: String,
  val birthSummary: String,
  val birthAccuracyNote: String,
  val generatedAtMillis: Long = System.currentTimeMillis(),
  val ascendantInfo: RashiNakshatraSubLord,
  val natalFindings: List<PredictiveFinding>,
  val bhavaItems: List<BhavaPredictionItem>,
  val dashaFindings: List<PredictiveFinding>,
  val varshaphalYear: Int,
  val munthaSign: ZodiacSign,
  val varshaphalFindings: List<PredictiveFinding>,
  val transitFindings: List<PredictiveFinding>,
  val suggestedRemedies: List<VedicRemedyItem>,
) {
  val allFindings: List<PredictiveFinding>
    get() = natalFindings + dashaFindings + varshaphalFindings + transitFindings

  val redProblemFindings: List<PredictiveFinding>
    get() = allFindings.filter { it.isProblem }

  val greenSupportFindings: List<PredictiveFinding>
    get() = allFindings.filter { !it.isProblem }
}

data class SavedPredictiveReport(
  val id: String,
  val chartId: Long,
  val clientName: String,
  val groupId: String,
  val promoterId: String,
  val birthSummary: String,
  val generatedAtMillis: Long,
  val savedAtMillis: Long = System.currentTimeMillis(),
  val redProblemsCount: Int,
  val greenSupportCount: Int,
  val tickedProblemIds: List<String>,
  val tickedProblemTitles: List<String>,
  val remediesSummary: List<String>,
  val fullSummaryText: String,
) {
  fun toJson(): JSONObject = JSONObject().apply {
    put("id", id)
    put("chartId", chartId)
    put("clientName", clientName)
    put("groupId", groupId)
    put("promoterId", promoterId)
    put("birthSummary", birthSummary)
    put("generatedAtMillis", generatedAtMillis)
    put("savedAtMillis", savedAtMillis)
    put("redProblemsCount", redProblemsCount)
    put("greenSupportCount", greenSupportCount)
    put("tickedProblemIds", JSONArray(tickedProblemIds))
    put("tickedProblemTitles", JSONArray(tickedProblemTitles))
    put("remediesSummary", JSONArray(remediesSummary))
    put("fullSummaryText", fullSummaryText)
  }

  companion object {
    fun fromJson(obj: JSONObject): SavedPredictiveReport {
      fun readList(key: String): List<String> {
        val arr = obj.optJSONArray(key) ?: return emptyList()
        return buildList(arr.length()) {
          for (i in 0 until arr.length()) {
            val s = arr.optString(i)
            if (s.isNotBlank()) add(s)
          }
        }
      }
      return SavedPredictiveReport(
        id = obj.optString("id").ifBlank { UUID.randomUUID().toString() },
        chartId = obj.optLong("chartId", -1L),
        clientName = obj.optString("clientName"),
        groupId = obj.optString("groupId"),
        promoterId = obj.optString("promoterId"),
        birthSummary = obj.optString("birthSummary"),
        generatedAtMillis = obj.optLong("generatedAtMillis", System.currentTimeMillis()),
        savedAtMillis = obj.optLong("savedAtMillis", System.currentTimeMillis()),
        redProblemsCount = obj.optInt("redProblemsCount", 0),
        greenSupportCount = obj.optInt("greenSupportCount", 0),
        tickedProblemIds = readList("tickedProblemIds"),
        tickedProblemTitles = readList("tickedProblemTitles"),
        remediesSummary = readList("remediesSummary"),
        fullSummaryText = obj.optString("fullSummaryText"),
      )
    }

    fun encodeList(list: List<SavedPredictiveReport>): String {
      val arr = JSONArray()
      list.forEach { arr.put(it.toJson()) }
      return arr.toString()
    }

    fun decodeList(raw: String): List<SavedPredictiveReport> {
      if (raw.isBlank()) return emptyList()
      return try {
        val arr = JSONArray(raw)
        buildList(arr.length()) {
          for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            add(fromJson(obj))
          }
        }
      } catch (_: Exception) {
        emptyList()
      }
    }
  }
}

/**
 * Deterministic offline Vedic + KP Sub-Lord predictive engine generating:
 * 1. Ascendant, 9 Planets & 12 Bhavas (Rashi, Nakshatra, Sub Lord)
 * 2. Mahadasha -> Antardasha -> Shukshma (Rashi, Nakshatra, Sub Lord)
 * 3. Varshaphal / Solar Return + Muntha + Mudda Dasha (Rashi, Nakshatra, Sub Lord)
 * 4. Current Transits relative to Natal Lagna (Rashi, Nakshatra, Sub Lord)
 * Plus Red vs Green problem classification and tailored Vedic remedies.
 */
object WeakKundliReportEngine {

  private val NAKSHATRA_SPAN_DEG = 360.0 / 27.0
  private val NINE_PLANETS = listOf(
    Planet.SUN, Planet.MOON, Planet.MARS, Planet.MERCURY,
    Planet.JUPITER, Planet.VENUS, Planet.SATURN, Planet.NORTH_NODE, Planet.SOUTH_NODE,
  )

  private val HOUSE_DOMAINS = mapOf(
    1 to "Self, Health & Personality",
    2 to "Wealth, Family & Speech",
    3 to "Courage, Siblings & Effort",
    4 to "Home, Mother, Peace & Property",
    5 to "Education, Children & Intelligence",
    6 to "Debts, Enemies, Disease & Job",
    7 to "Marriage, Spouse & Partnership",
    8 to "Obstacles, Longevity & Sudden Events",
    9 to "Luck, Dharma, Father & Grace",
    10 to "Career, Fame, Karma & Status",
    11 to "Income, Gains, Network & Wishes",
    12 to "Expenses, Sleep, Foreign & Loss",
  )

  private val DUSTHANA_HOUSES = setOf(6, 8, 12)
  private val KENDRA_TRIKONA = setOf(1, 4, 5, 7, 9, 10)

  fun isBirthDataAccurate(meta: BirthChartMeta): Boolean {
    if (meta.isCurrentSky || meta.id < 0L) return false
    val note = ClientIdentityHelper.extractField(meta.notes, ClientIdentityHelper.BIRTH_ACCURACY_PREFIX).orEmpty()
    return note.startsWith("Accurate", ignoreCase = true)
  }

  fun planetToDashaLord(planet: Planet): DashaLord = when (planet) {
    Planet.SUN -> DashaLord.SUN
    Planet.MOON -> DashaLord.MOON
    Planet.MARS -> DashaLord.MARS
    Planet.MERCURY -> DashaLord.MERCURY
    Planet.JUPITER -> DashaLord.JUPITER
    Planet.VENUS -> DashaLord.VENUS
    Planet.SATURN -> DashaLord.SATURN
    Planet.NORTH_NODE -> DashaLord.RAHU
    Planet.SOUTH_NODE -> DashaLord.KETU
    else -> DashaLord.SUN
  }

  fun dashaLordToPlanet(lord: DashaLord): Planet = when (lord) {
    DashaLord.SUN -> Planet.SUN
    DashaLord.MOON -> Planet.MOON
    DashaLord.MARS -> Planet.MARS
    DashaLord.MERCURY -> Planet.MERCURY
    DashaLord.JUPITER -> Planet.JUPITER
    DashaLord.VENUS -> Planet.VENUS
    DashaLord.SATURN -> Planet.SATURN
    DashaLord.RAHU -> Planet.NORTH_NODE
    DashaLord.KETU -> Planet.SOUTH_NODE
  }

  fun signLord(sign: ZodiacSign): DashaLord = when (sign) {
    ZodiacSign.ARIES, ZodiacSign.SCORPIO -> DashaLord.MARS
    ZodiacSign.TAURUS, ZodiacSign.LIBRA -> DashaLord.VENUS
    ZodiacSign.GEMINI, ZodiacSign.VIRGO -> DashaLord.MERCURY
    ZodiacSign.CANCER -> DashaLord.MOON
    ZodiacSign.LEO -> DashaLord.SUN
    ZodiacSign.SAGITTARIUS, ZodiacSign.PISCES -> DashaLord.JUPITER
    ZodiacSign.CAPRICORN, ZodiacSign.AQUARIUS -> DashaLord.SATURN
  }

  fun decomposeLongitude(lon: Double): RashiNakshatraSubLord {
    val norm = normalizeDegrees(lon)
    val sign = ZodiacSign.fromLongitude(norm)
    val degInSign = norm % 30.0
    val (nak, pada) = Nakshatra.fromLongitude(norm)
    val nakIndex = floor(norm / NAKSHATRA_SPAN_DEG).toInt().coerceIn(0, 26)
    val lords = DashaLord.entries
    val nakLordIdx = nakIndex % lords.size
    val nakLord = lords[nakLordIdx]

    // Exact KP Vimshottari Sub-Lord inside this Nakshatra
    val offsetInNak = norm - nakIndex * NAKSHATRA_SPAN_DEG
    var cursor = 0.0
    var subLord = nakLord
    for (step in lords.indices) {
      val candidate = lords[(nakLordIdx + step) % lords.size]
      val span = NAKSHATRA_SPAN_DEG * (candidate.years / VimshottariDashaEngine.TOTAL_CYCLE_YEARS)
      if (offsetInNak < cursor + span || step == lords.lastIndex) {
        subLord = candidate
        break
      }
      cursor += span
    }

    return RashiNakshatraSubLord(
      rashi = sign,
      rashiLord = signLord(sign),
      degreeInSign = degInSign,
      nakshatra = nak,
      pada = pada,
      nakshatraLord = nakLord,
      subLord = subLord,
    )
  }

  fun generateReport(
    meta: BirthChartMeta,
    nowMillis: Long = System.currentTimeMillis(),
  ): WeakKundliPredictiveReport {
    val siderealSettings = AstroSettings(
      houseSystem = HouseSystem.WHOLE_SIGN,
      zodiacSystem = ZodiacSystem.SIDEREAL,
    )
    val natalChart = EphemerisEngine.calculateChart(meta, siderealSettings)
    val ascDecomp = decomposeLongitude(natalChart.ascendant)
    val accuracyNote = ClientIdentityHelper.extractField(meta.notes, ClientIdentityHelper.BIRTH_ACCURACY_PREFIX)
      ?.takeIf { it.isNotBlank() } ?: "Accurate (Verified by Client)"

    val birthSummary = String.format(
      Locale.US,
      "%02d/%02d/%04d · %02d:%02d · %s",
      meta.day, meta.month, meta.year, meta.hour, meta.minute, meta.locationName,
    )

    // 1. Natal Ascendant + 9 Planets + 12 Bhavas
    val natalFindings = mutableListOf<PredictiveFinding>()
    val ascLordPos = natalChart.planets.firstOrNull { it.planet == dashaLordToPlanet(ascDecomp.rashiLord) }
    val ascWeak = ascLordPos?.house in DUSTHANA_HOUSES || isDebilitated(ascDecomp.rashiLord, ascLordPos?.sign)
    natalFindings.add(
      PredictiveFinding(
        id = "natal_asc",
        section = PredictionSection.NATAL_PLANETS_BHAVAS,
        title = "Lagna (Ascendant): ${ascDecomp.rashi.vedicName}",
        placementLine = "Lagna Lord ${ascDecomp.rashiLord.displayName} in House ${ascLordPos?.house ?: 1}",
        rashiSubLine = ascDecomp.formattedCompact(),
        prediction = if (ascWeak) {
          "Lagna lord ${ascDecomp.rashiLord.displayName} sits in challenging placement — vitality, confidence & self-direction face repeated delays unless strengthened."
        } else {
          "Lagna lord ${ascDecomp.rashiLord.displayName} is well-supported — strong resilience, self-drive & natural recovery power."
        },
        isProblem = ascWeak,
        primaryLord = ascDecomp.subLord,
        remedyHint = if (ascWeak) remedyForLord(ascDecomp.rashiLord).daanAndAction else "",
      ),
    )

    NINE_PLANETS.forEach { planet ->
      val pos = natalChart.planets.firstOrNull { it.planet == planet } ?: return@forEach
      val lord = planetToDashaLord(planet)
      val decomp = decomposeLongitude(pos.longitude)
      val subHouse = natalChart.planets.firstOrNull { it.planet == dashaLordToPlanet(decomp.subLord) }?.house ?: pos.house
      val problem = isPlanetChallenging(lord, pos.sign, pos.house, pos.isRetrograde, subHouse)
      val statusTag = dignityLabel(lord, pos.sign, pos.isRetrograde)
      val domain = HOUSE_DOMAINS[pos.house].orEmpty()
      natalFindings.add(
        PredictiveFinding(
          id = "natal_${lord.name.lowercase()}",
          section = PredictionSection.NATAL_PLANETS_BHAVAS,
          title = "${planet.displayName} (${planet.vedicName}) · H${pos.house} · $statusTag",
          placementLine = "${pos.sign.vedicName} ${pos.formattedDegree()} · $domain",
          rashiSubLine = decomp.formattedCompact(),
          prediction = if (problem) {
            "${planet.displayName} creates friction in $domain (H${pos.house}); Sub Lord ${decomp.subLord.displayName} (H$subHouse) amplifies delays, stress or sudden fluctuations."
          } else {
            "${planet.displayName} supports $domain (H${pos.house}); Sub Lord ${decomp.subLord.displayName} (H$subHouse) channels constructive growth and stability."
          },
          isProblem = problem,
          primaryLord = lord,
          remedyHint = if (problem) remedyForLord(lord).daanAndAction else "",
        ),
      )
    }

    val bhavaItems = (1..12).map { houseNum ->
      val cusp = natalChart.houses.firstOrNull { it.houseNumber == houseNum }
      val cuspLon = cusp?.cuspLongitude ?: normalizeDegrees(natalChart.ascendant + (houseNum - 1) * 30.0)
      val decomp = decomposeLongitude(cuspLon)
      val occupants = natalChart.planets.filter { it.planet in NINE_PLANETS && it.house == houseNum }
      val occupantLabels = occupants.map { "${it.planet.displayName}${if (it.isRetrograde) "℞" else ""}" }
      val subPos = natalChart.planets.firstOrNull { it.planet == dashaLordToPlanet(decomp.subLord) }
      val bhavaProblem = (houseNum in DUSTHANA_HOUSES && occupants.isNotEmpty()) ||
        (subPos != null && subPos.house in DUSTHANA_HOUSES && houseNum !in DUSTHANA_HOUSES)
      val domain = HOUSE_DOMAINS[houseNum].orEmpty()
      BhavaPredictionItem(
        houseNumber = houseNum,
        domain = domain,
        rashiSub = decomp,
        occupants = occupantLabels,
        isProblem = bhavaProblem,
        summary = if (bhavaProblem) {
          "Sub Lord ${decomp.subLord.displayName} (H${subPos?.house ?: houseNum}) links $domain to obstacle houses — needs remedies & discipline."
        } else {
          "Sub Lord ${decomp.subLord.displayName} supports steady results in $domain."
        },
      )
    }

    // 2. Mahadasha up to Shukshma (Rashi, Nakshatra, Sub Lord)
    val dashaSummary = VimshottariDashaEngine.calculate(meta)
    val activeChain = VimshottariDashaEngine.activeChain(dashaSummary, nowMillis)
    val dashaFindings = activeChain.take(3).map { period ->
      val pos = natalChart.planets.firstOrNull { it.planet == dashaLordToPlanet(period.lord) }
      val decomp = if (pos != null) decomposeLongitude(pos.longitude) else ascDecomp
      val subHouse = natalChart.planets.firstOrNull { it.planet == dashaLordToPlanet(decomp.subLord) }?.house ?: (pos?.house ?: 1)
      val house = pos?.house ?: 1
      val problem = isPlanetChallenging(period.lord, pos?.sign, house, pos?.isRetrograde == true, subHouse)
      val dateSpan = "${VimshottariDashaEngine.formatDate(period.startMillis)} → ${VimshottariDashaEngine.formatDate(period.endMillis)}"
      val domain = HOUSE_DOMAINS[house].orEmpty()
      PredictiveFinding(
        id = "dasha_${period.level.name.lowercase()}",
        section = PredictionSection.DASHA_UPTO_SHUKSHMA,
        title = "${period.level.title}: ${period.lord.displayName} (${period.lord.vedicName})",
        placementLine = "$dateSpan · Natal H$house",
        rashiSubLine = decomp.formattedCompact(),
        prediction = if (problem) {
          "${period.level.title} lord ${period.lord.displayName} activates tension around $domain; Sub Lord ${decomp.subLord.displayName} (H$subHouse) may trigger hurdles, anxiety or slow results."
        } else {
          "${period.level.title} lord ${period.lord.displayName} favors progress in $domain; Sub Lord ${decomp.subLord.displayName} (H$subHouse) unlocks supportive timing."
        },
        isProblem = problem,
        primaryLord = period.lord,
        remedyHint = if (problem) remedyForLord(period.lord).mantra else "",
      )
    }

    // 3. Varshaphal (Annual Solar Return + Muntha + Mudda Dasha)
    val nowCal = Calendar.getInstance().apply { timeInMillis = nowMillis }
    val currentYear = nowCal.get(Calendar.YEAR)
    val birthdayThisYear = Calendar.getInstance().apply {
      set(currentYear, (meta.month - 1).coerceIn(0, 11), meta.day.coerceIn(1, 28), meta.hour, meta.minute, 0)
    }
    val varshaYear = if (nowMillis >= birthdayThisYear.timeInMillis) currentYear else currentYear - 1
    val completedAge = (varshaYear - meta.year).coerceAtLeast(0)
    val natalSunLon = natalChart.sun?.longitude ?: 0.0
    val varshaMeta = computeSolarReturnMeta(meta, varshaYear, natalSunLon)
    val varshaChart = EphemerisEngine.calculateChart(varshaMeta, siderealSettings)
    val natalLagnaIdx = ascDecomp.rashi.ordinal
    val munthaSign = ZodiacSign.entries[(natalLagnaIdx + completedAge) % 12]
    val munthaHouse = ((munthaSign.ordinal - ZodiacSign.fromLongitude(varshaChart.ascendant).ordinal + 12) % 12) + 1
    val varshaAsc = decomposeLongitude(varshaChart.ascendant)
    val varshaFindings = mutableListOf<PredictiveFinding>()

    val munthaBad = munthaHouse in DUSTHANA_HOUSES || munthaHouse == 4 || munthaHouse == 7
    varshaFindings.add(
      PredictiveFinding(
        id = "varsha_muntha",
        section = PredictionSection.VARSHAPHAL,
        title = "Varshaphal $varshaYear–${varshaYear + 1} · Muntha H$munthaHouse (${munthaSign.vedicName})",
        placementLine = "Annual Lagna: ${varshaAsc.rashi.vedicName} · Age $completedAge",
        rashiSubLine = varshaAsc.formattedCompact(),
        prediction = if (munthaBad) {
          "Muntha falls in sensitive annual house H$munthaHouse — extra care needed for health, disputes, travel & avoidable losses this solar year."
        } else {
          "Muntha sits in favorable annual house H$munthaHouse — promotes recognition, support and steady progress throughout the year."
        },
        isProblem = munthaBad,
        primaryLord = signLord(munthaSign),
        remedyHint = if (munthaBad) remedyForLord(signLord(munthaSign)).daanAndAction else "",
      ),
    )

    // Mudda Dasha (annual 1-year Vimshottari proportional dasha from Varshaphal Moon)
    val varshaMoonLon = varshaChart.moon?.longitude ?: natalSunLon
    val varshaStartMs = VimshottariDashaEngine.birthMetaToEpochMillis(varshaMeta)
    val varshaMoonNakIdx = floor(normalizeDegrees(varshaMoonLon) / NAKSHATRA_SPAN_DEG).toInt().coerceIn(0, 26)
    val muddaLords = DashaLord.entries
    val muddaStartLordIdx = varshaMoonNakIdx % muddaLords.size
    val yearMs = (365.2425 * 86_400_000.0)
    var muddaCursor = varshaStartMs
    var activeMuddaLord = muddaLords[muddaStartLordIdx]
    var activeMuddaRange = ""
    for (step in muddaLords.indices) {
      val ml = muddaLords[(muddaStartLordIdx + step) % muddaLords.size]
      val dur = (yearMs * (ml.years / VimshottariDashaEngine.TOTAL_CYCLE_YEARS)).toLong()
      val end = muddaCursor + dur
      if (nowMillis in muddaCursor until end || (step == 0 && nowMillis < muddaCursor)) {
        activeMuddaLord = ml
        activeMuddaRange = "${VimshottariDashaEngine.formatDate(muddaCursor)} → ${VimshottariDashaEngine.formatDate(end)}"
        break
      }
      muddaCursor = end
    }
    val muddaPos = varshaChart.planets.firstOrNull { it.planet == dashaLordToPlanet(activeMuddaLord) }
    val muddaDecomp = if (muddaPos != null) decomposeLongitude(muddaPos.longitude) else varshaAsc
    val muddaBad = isPlanetChallenging(activeMuddaLord, muddaPos?.sign, muddaPos?.house ?: 1, muddaPos?.isRetrograde == true, muddaPos?.house ?: 1)
    varshaFindings.add(
      PredictiveFinding(
        id = "varsha_mudda_active",
        section = PredictionSection.VARSHAPHAL,
        title = "Active Mudda Dasha: ${activeMuddaLord.displayName} (${activeMuddaLord.vedicName})",
        placementLine = activeMuddaRange.ifBlank { "Solar Year $varshaYear" } + " · Varsha H${muddaPos?.house ?: 1}",
        rashiSubLine = muddaDecomp.formattedCompact(),
        prediction = if (muddaBad) {
          "Current annual Mudda Dasha of ${activeMuddaLord.displayName} signals short-term pressure in ${HOUSE_DOMAINS[muddaPos?.house ?: 1].orEmpty()}."
        } else {
          "Current annual Mudda Dasha of ${activeMuddaLord.displayName} brings productive energy to ${HOUSE_DOMAINS[muddaPos?.house ?: 1].orEmpty()}."
        },
        isProblem = muddaBad,
        primaryLord = activeMuddaLord,
        remedyHint = if (muddaBad) remedyForLord(activeMuddaLord).mantra else "",
      ),
    )

    // Key Varshaphal Planets (Sun, Moon, Jupiter, Saturn)
    listOf(Planet.SUN, Planet.MOON, Planet.JUPITER, Planet.SATURN).forEach { pl ->
      val vp = varshaChart.planets.firstOrNull { it.planet == pl } ?: return@forEach
      val lord = planetToDashaLord(pl)
      val dec = decomposeLongitude(vp.longitude)
      val bad = isPlanetChallenging(lord, vp.sign, vp.house, vp.isRetrograde, vp.house)
      varshaFindings.add(
        PredictiveFinding(
          id = "varsha_${lord.name.lowercase()}",
          section = PredictionSection.VARSHAPHAL,
          title = "Varsha ${pl.displayName} · H${vp.house} (${vp.sign.vedicName})",
          placementLine = "${dignityLabel(lord, vp.sign, vp.isRetrograde)} · ${HOUSE_DOMAINS[vp.house].orEmpty()}",
          rashiSubLine = dec.formattedCompact(),
          prediction = if (bad) {
            "In this solar year, ${pl.displayName} puts pressure on ${HOUSE_DOMAINS[vp.house].orEmpty()} under Sub Lord ${dec.subLord.displayName}."
          } else {
            "In this solar year, ${pl.displayName} uplifts ${HOUSE_DOMAINS[vp.house].orEmpty()} under Sub Lord ${dec.subLord.displayName}."
          },
          isProblem = bad,
          primaryLord = lord,
          remedyHint = if (bad) remedyForLord(lord).daanAndAction else "",
        ),
      )
    }

    // 4. Current Transits (Gochar) relative to Natal Lagna
    val transitChart = EphemerisEngine.calculateChart(
      meta = EphemerisEngine.currentSkyMeta(nowMillis),
      settings = siderealSettings,
    )
    val transitFindings = NINE_PLANETS.mapNotNull { pl ->
      val tp = transitChart.planets.firstOrNull { it.planet == pl } ?: return@mapNotNull null
      val lord = planetToDashaLord(pl)
      val dec = decomposeLongitude(tp.longitude)
      val houseFromLagna = ((tp.sign.ordinal - ascDecomp.rashi.ordinal + 12) % 12) + 1
      val bad = houseFromLagna in DUSTHANA_HOUSES || isDebilitated(lord, tp.sign)
      val domain = HOUSE_DOMAINS[houseFromLagna].orEmpty()
      PredictiveFinding(
        id = "transit_${lord.name.lowercase()}",
        section = PredictionSection.TRANSITS,
        title = "Transit ${pl.displayName} → H$houseFromLagna from Lagna",
        placementLine = "${tp.sign.vedicName} ${tp.formattedDegree()}${if (tp.isRetrograde) " ℞" else ""} · $domain",
        rashiSubLine = dec.formattedCompact(),
        prediction = if (bad) {
          "Transit ${pl.displayName} in H$houseFromLagna from Lagna activates caution in $domain (Sub Lord ${dec.subLord.displayName})."
        } else {
          "Transit ${pl.displayName} in H$houseFromLagna from Lagna brings forward movement in $domain (Sub Lord ${dec.subLord.displayName})."
        },
        isProblem = bad,
        primaryLord = lord,
        remedyHint = if (bad) remedyForLord(lord).daanAndAction else "",
      )
    }

    val allProblems = (natalFindings + dashaFindings + varshaFindings + transitFindings).filter { it.isProblem }
    val remedies = buildRemedies(allProblems)

    return WeakKundliPredictiveReport(
      chartId = meta.id,
      clientName = meta.name,
      birthSummary = birthSummary,
      birthAccuracyNote = accuracyNote,
      generatedAtMillis = nowMillis,
      ascendantInfo = ascDecomp,
      natalFindings = natalFindings,
      bhavaItems = bhavaItems,
      dashaFindings = dashaFindings,
      varshaphalYear = varshaYear,
      munthaSign = munthaSign,
      varshaphalFindings = varshaFindings,
      transitFindings = transitFindings,
      suggestedRemedies = remedies,
    )
  }

  fun buildRemedies(selectedProblems: List<PredictiveFinding>): List<VedicRemedyItem> {
    if (selectedProblems.isEmpty()) return emptyList()
    val counts = selectedProblems.groupingBy { it.primaryLord }.eachCount()
    return counts.entries
      .sortedByDescending { it.value }
      .take(5)
      .map { (lord, count) ->
        val base = remedyForLord(lord)
        base.copy(
          reasonSummary = "Addresses $count flagged area(s) ruled by ${lord.displayName} (${lord.vedicName}) / ${lord.vedicName} से जुड़े $count दोषों के लिए।",
        )
      }
  }

  fun buildSavedReportSummary(
    report: WeakKundliPredictiveReport,
    groupId: String,
    promoterId: String,
    tickedIds: Set<String>,
  ): SavedPredictiveReport {
    val tickedFindings = report.redProblemFindings.filter { it.id in tickedIds }
    val targetForRemedies = if (tickedFindings.isNotEmpty()) tickedFindings else report.redProblemFindings
    val remedies = buildRemedies(targetForRemedies)

    val summaryText = buildString {
      appendLine("ASTROLABLE — WEAK KUNDLI PREDICTIVE REPORT / कमजोर कुंडली विश्लेषण रिपोर्ट")
      appendLine("Client / ग्राहक: ${report.clientName} | Group: $groupId | Promoter: ${promoterId.ifBlank { "N/A" }}")
      appendLine("Birth / जन्म: ${report.birthSummary} (${report.birthAccuracyNote})")
      appendLine("Lagna / लग्न: ${report.ascendantInfo.formattedCompact()}")
      appendLine("Varshaphal Year / वर्षफल: ${report.varshaphalYear} | Muntha / मुंथा: ${report.munthaSign.vedicName}")
      appendLine("Problems (Red / समस्याएँ): ${report.redProblemFindings.size} | Supportive (Green / सकारात्मक): ${report.greenSupportFindings.size}")
      if (tickedFindings.isNotEmpty()) {
        appendLine("\nMATCHED PROBLEMS TICKED BY CLIENT / चुनी गई समस्याएँ (${tickedFindings.size}):")
        tickedFindings.forEach { appendLine("• [x] ${it.title} — ${it.prediction}") }
      }
      if (remedies.isNotEmpty()) {
        appendLine("\nSUGGESTED LAL KITAB REMEDIES / सुझाए गए लाल किताब उपाय:")
        remedies.forEach { r ->
          appendLine("• ${r.title}: ${r.mantra} | ${r.daanAndAction} (${r.bestDay})")
        }
      }
    }.trim()

    return SavedPredictiveReport(
      id = report.id,
      chartId = report.chartId,
      clientName = report.clientName,
      groupId = groupId,
      promoterId = promoterId,
      birthSummary = report.birthSummary,
      generatedAtMillis = report.generatedAtMillis,
      redProblemsCount = report.redProblemFindings.size,
      greenSupportCount = report.greenSupportFindings.size,
      tickedProblemIds = tickedFindings.map { it.id },
      tickedProblemTitles = tickedFindings.map { it.title },
      remediesSummary = remedies.map { "${it.title} (${it.bestDay}): ${it.daanAndAction}" },
      fullSummaryText = summaryText,
    )
  }

  private fun computeSolarReturnMeta(
    birthMeta: BirthChartMeta,
    targetYear: Int,
    natalSunLon: Double,
  ): BirthChartMeta {
    val sidereal = AstroSettings(zodiacSystem = ZodiacSystem.SIDEREAL)
    var candidate = birthMeta.copy(year = targetYear)
    repeat(3) {
      val sunLon = EphemerisEngine.calculateChart(candidate, sidereal).sun?.longitude ?: natalSunLon
      var diff = natalSunLon - sunLon
      while (diff > 180.0) diff -= 360.0
      while (diff < -180.0) diff += 360.0
      val shiftMs = (diff / 0.985647 * 86_400_000.0).toLong()
      val nextMs = VimshottariDashaEngine.birthMetaToEpochMillis(candidate) + shiftMs
      val cal = Calendar.getInstance().apply { timeInMillis = nextMs }
      candidate = candidate.copy(
        year = cal.get(Calendar.YEAR),
        month = cal.get(Calendar.MONTH) + 1,
        day = cal.get(Calendar.DAY_OF_MONTH),
        hour = cal.get(Calendar.HOUR_OF_DAY),
        minute = cal.get(Calendar.MINUTE),
      )
    }
    return candidate
  }

  private fun isPlanetChallenging(
    lord: DashaLord,
    sign: ZodiacSign?,
    house: Int,
    isRetrograde: Boolean,
    subHouse: Int,
  ): Boolean {
    if (isDebilitated(lord, sign)) return true
    if (house in DUSTHANA_HOUSES) return true
    if (subHouse in DUSTHANA_HOUSES && house !in KENDRA_TRIKONA) return true
    if (lord in setOf(DashaLord.SATURN, DashaLord.RAHU, DashaLord.KETU) && house in setOf(1, 2, 4, 7, 8, 12)) return true
    return isRetrograde && house !in setOf(1, 5, 9, 10, 11)
  }

  private fun isDebilitated(lord: DashaLord, sign: ZodiacSign?): Boolean = when (lord) {
    DashaLord.SUN -> sign == ZodiacSign.LIBRA
    DashaLord.MOON -> sign == ZodiacSign.SCORPIO
    DashaLord.MARS -> sign == ZodiacSign.CANCER
    DashaLord.MERCURY -> sign == ZodiacSign.PISCES
    DashaLord.JUPITER -> sign == ZodiacSign.CAPRICORN
    DashaLord.VENUS -> sign == ZodiacSign.VIRGO
    DashaLord.SATURN -> sign == ZodiacSign.ARIES
    DashaLord.RAHU, DashaLord.KETU -> false
  }

  private fun isExalted(lord: DashaLord, sign: ZodiacSign?): Boolean = when (lord) {
    DashaLord.SUN -> sign == ZodiacSign.ARIES
    DashaLord.MOON -> sign == ZodiacSign.TAURUS
    DashaLord.MARS -> sign == ZodiacSign.CAPRICORN
    DashaLord.MERCURY -> sign == ZodiacSign.VIRGO
    DashaLord.JUPITER -> sign == ZodiacSign.CANCER
    DashaLord.VENUS -> sign == ZodiacSign.PISCES
    DashaLord.SATURN -> sign == ZodiacSign.LIBRA
    DashaLord.RAHU, DashaLord.KETU -> false
  }

  private fun dignityLabel(lord: DashaLord, sign: ZodiacSign, isRetrograde: Boolean): String {
    val base = when {
      isExalted(lord, sign) -> "Exalted"
      isDebilitated(lord, sign) -> "Debilitated"
      signLord(sign) == lord -> "Own Sign"
      else -> "Placed"
    }
    return if (isRetrograde) "$base ℞" else base
  }

  fun remedyForLord(lord: DashaLord): VedicRemedyItem = when (lord) {
    DashaLord.SUN -> VedicRemedyItem(
      lord = lord,
      title = "Lal Kitab — Surya (Sun) Upay / लाल किताब — सूर्य उपाय",
      mantra = "Eat a pinch of jaggery & drink water before starting any important work. / कोई भी शुभ कार्य करने से पहले थोड़ा गुड़ खाकर पानी पिएँ।",
      daanAndAction = "Donate wheat & jaggery or copper coin on Sunday; flow a copper coin in running water (43 days if severe); keep ancestors/father happy & never accept anything free.\nरविवार को गेहूँ, गुड़ या ताँबे का सिक्का दान करें; बहते जल में ताँबे का सिक्का प्रवाहित करें; पिता/बड़ों का सम्मान करें और मुफ्त की वस्तु न लें।",
      bestDay = "Sunday / रविवार",
      reasonSummary = "",
    )
    DashaLord.MOON -> VedicRemedyItem(
      lord = lord,
      title = "Lal Kitab — Chandra (Moon) Upay / लाल किताब — चंद्र उपाय",
      mantra = "Keep a square piece of pure silver or rice tied in white cloth in your pocket/home. / अपनी जेब या घर में चाँदी का चौकोर टुकड़ा या सफेद कपड़े में थोड़े चावल रखें।",
      daanAndAction = "Touch mother's feet & take her blessings; drink water from a silver glass; offer milk/rice on Monday & keep rainwater/Ganga jal at home in a silver/glass vessel.\nमाँ के चरण स्पर्श करें; चाँदी के गिलास में पानी पिएँ; सोमवार को दूध/चावल दान करें और घर में वर्षा जल या गंगाजल रखें।",
      bestDay = "Monday / सोमवार",
      reasonSummary = "",
    )
    DashaLord.MARS -> VedicRemedyItem(
      lord = lord,
      title = "Lal Kitab — Mangal (Mars) Upay / लाल किताब — मंगल उपाय",
      mantra = "Keep a small red cloth pouch with fennel (saunf) or honey at home / घर में लाल कपड़े में सौंफ या शहद रखें।",
      daanAndAction = "Feed sweet roti/tandoori wheat bread (baked with jaggery) to dogs on Tuesday; keep ivory/white deer horn avoided; donate masoor dal & serve brothers/friends without anger.\nमंगलवार को गुड़ से बनी मीठी रोटी कुत्ते को खिलाएँ; लाल मसूर की दाल दान करें; भाइयों से अच्छे संबंध रखें और क्रोध से बचें।",
      bestDay = "Tuesday / मंगलवार",
      reasonSummary = "",
    )
    DashaLord.MERCURY -> VedicRemedyItem(
      lord = lord,
      title = "Lal Kitab — Budha (Mercury) Upay / लाल किताब — बुध उपाय",
      mantra = "Clean teeth with alum (fitkari) or keep a solid silver ball/green handkerchief with you. / फिटकरी से दाँत साफ करें या अपने पास हरा रूमाल/चाँदी की ठोस गोली रखें।",
      daanAndAction = "Feed soaked green moong dal or spinach to birds/cows on Wednesday; respect sister, daughter & aunt (bua); avoid keeping dead plants or broken electronics at home.\nबुधवार को भीगी हरी मूंग या पालक गाय/पक्षियों को खिलाएँ; बहन, बेटी व बुआ का सम्मान करें; घर में सूखे पौधे या खराब इलेक्ट्रॉनिक न रखें।",
      bestDay = "Wednesday / बुधवार",
      reasonSummary = "",
    )
    DashaLord.JUPITER -> VedicRemedyItem(
      lord = lord,
      title = "Lal Kitab — Guru (Jupiter) Upay / लाल किताब — गुरु उपाय",
      mantra = "Apply saffron (kesar) tilak on forehead, tongue & navel daily. / प्रतिदिन माथे, जीभ और नाभि पर केसर का तिलक लगाएँ।",
      daanAndAction = "Donate chana dal, turmeric & yellow cloth at temple on Thursday; keep a small piece of gold tied in yellow cloth; respect teachers/elders & avoid lying.\nगुरुवार को मंदिर में चना दाल, हल्दी व पीला कपड़ा दान करें; पीले कपड़े में थोड़ा सोना रखें; गुरु/बुजुर्गों का सम्मान करें।",
      bestDay = "Thursday / गुरुवार",
      reasonSummary = "",
    )
    DashaLord.VENUS -> VedicRemedyItem(
      lord = lord,
      title = "Lal Kitab — Shukra (Venus) Upay / लाल किताब — शुक्र उपाय",
      mantra = "Always wear clean, neat clothes & use light natural perfume/ittar. / हमेशा साफ-सुथरे कपड़े पहनें और हल्के प्राकृतिक इत्र का प्रयोग करें।",
      daanAndAction = "Feed white cow daily (first roti with ghee & sugar); donate curd, camphor or white sweets at temple on Friday; keep bedroom tidy & respect spouse.\nगाय को पहली रोटी घी व चीनी के साथ खिलाएँ; शुक्रवार को दही, कपूर या सफेद मिठाई मंदिर में दें; जीवनसाथी का सम्मान करें।",
      bestDay = "Friday / शुक्रवार",
      reasonSummary = "",
    )
    DashaLord.SATURN -> VedicRemedyItem(
      lord = lord,
      title = "Lal Kitab — Shani (Saturn) Upay / लाल किताब — शनि उपाय",
      mantra = "Apply mustard oil drop or see your face in mustard oil bowl (chhaya daan) on Saturday. / शनिवार को सरसों के तेल में अपना चेहरा देखकर (छाया दान) दान करें।",
      daanAndAction = "Offer mustard oil diya under Peepal tree on Saturday evening; feed crows/workers & donate black urad, almonds or iron items; avoid leather/alcohol excesses.\nशनिवार शाम पीपल के नीचे सरसों तेल का दीपक जलाएँ; कौवों व श्रमिकों की सेवा करें; काली उड़द, बादाम या लोहे की वस्तु दान करें।",
      bestDay = "Saturday / शनिवार",
      reasonSummary = "",
    )
    DashaLord.RAHU -> VedicRemedyItem(
      lord = lord,
      title = "Lal Kitab — Rahu Upay / लाल किताब — राहु उपाय",
      mantra = "Keep a solid silver elephant or square silver piece in your wallet/kitchen. / अपने बटुए में चाँदी का चौकोर टुकड़ा या रसोई में ठोस चाँदी का हाथी रखें।",
      daanAndAction = "Flow barley (jau) equal to milk weight OR coconut with 4 nails in running water on Saturday; keep stairs & roof clutter-free; feed birds with bajra daily.\nशनिवार को नारियल या जौ को बहते जल में प्रवाहित करें; छत व सीढ़ियाँ साफ रखें; प्रतिदिन पक्षियों को बाजरा डालें।",
      bestDay = "Saturday / शनिवार",
      reasonSummary = "",
    )
    DashaLord.KETU -> VedicRemedyItem(
      lord = lord,
      title = "Lal Kitab — Ketu Upay / लाल किताब — केतु उपाय",
      mantra = "Keep a black-and-white dog happy or feed bread/milk to street dogs regularly. / चितकबरे (काले-सफेद) कुत्ते को नियमित रूप से रोटी या दूध खिलाएँ।",
      daanAndAction = "Donate black-and-white blanket at a temple on Tuesday/Saturday; offer sour-sweet lemon or sesame/banana; take blessings of Ganesh Ji & keep clean ears/feet.\nमंगलवार/शनिवार को मंदिर में काला-सफेद कंबल दान करें; तिल, केला या नींबू का दान करें; भगवान गणेश जी की आराधना करें।",
      bestDay = "Tuesday / Saturday · मंगल/शनि",
      reasonSummary = "",
    )
  }
}
