package com.example.astrology

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

/**
 * Pure-Kotlin astronomical ephemeris engine based on Jean Meeus / J2000.0 Keplerian elements.
 * Computes solar, lunar, planetary longitudes, nodes, Chiron, retrograde velocity,
 * sidereal time, Ascendant, Midheaven, house cusps, aspects, and lunar phases offline.
 */
object EphemerisEngine {

  private const val DEG2RAD = PI / 180.0
  private const val RAD2DEG = 180.0 / PI

  fun currentSkyMeta(
    nowMillis: Long = System.currentTimeMillis(),
    latitude: Double = 51.4769,
    longitude: Double = -0.0005,
    locationName: String = "Greenwich, UK",
  ): BirthChartMeta {
    val tz = TimeZone.getDefault()
    val cal = Calendar.getInstance(tz).apply { timeInMillis = nowMillis }
    val offsetMinutes = tz.getOffset(nowMillis) / 60_000
    return BirthChartMeta(
      id = -1L,
      name = "Current Sky",
      year = cal.get(Calendar.YEAR),
      month = cal.get(Calendar.MONTH) + 1,
      day = cal.get(Calendar.DAY_OF_MONTH),
      hour = cal.get(Calendar.HOUR_OF_DAY),
      minute = cal.get(Calendar.MINUTE),
      utcOffsetMinutes = offsetMinutes,
      latitude = latitude,
      longitude = longitude,
      locationName = locationName,
      notes = "Live geocentric sky snapshot",
      isCurrentSky = true,
    )
  }

  fun calculateChart(
    meta: BirthChartMeta,
    settings: AstroSettings = AstroSettings(),
  ): AstroChart {
    val jd = toJulianDay(meta)
    val ayanamsa = if (settings.zodiacSystem == ZodiacSystem.SIDEREAL) {
      lahiriAyanamsa(jd)
    } else {
      0.0
    }

    val tropAngles = calculateAngles(jd, meta.latitude, meta.longitude)
    val asc = normalizeDegrees(tropAngles.first - ayanamsa)
    val mc = normalizeDegrees(tropAngles.second - ayanamsa)

    val cusps = calculateHouses(asc, mc, settings.houseSystem)

    val bodies = mutableListOf(
      Planet.SUN, Planet.MOON, Planet.MERCURY, Planet.VENUS, Planet.MARS,
      Planet.JUPITER, Planet.SATURN, Planet.URANUS, Planet.NEPTUNE, Planet.PLUTO,
    )
    if (settings.showNodeAndChiron) {
      bodies.add(Planet.NORTH_NODE)
      bodies.add(Planet.SOUTH_NODE)
      bodies.add(Planet.CHIRON)
    }

    val dt = 0.25
    val positions = bodies.map { planet ->
      val tropLon = tropicalLongitude(planet, jd)
      val lon = normalizeDegrees(tropLon - ayanamsa)
      val prev = tropicalLongitude(planet, jd - dt)
      val next = tropicalLongitude(planet, jd + dt)
      val diff = signedDelta(prev, next)
      val speed = diff / (2.0 * dt)
      val sign = ZodiacSign.fromLongitude(lon)
      val degInSign = normalizeDegrees(lon) % 30.0
      val house = findHouse(lon, cusps, settings.houseSystem)
      val (nak, pada) = Nakshatra.fromLongitude(lon)
      PlanetPosition(
        planet = planet,
        longitude = lon,
        speedPerDay = speed,
        sign = sign,
        degreeInSign = degInSign,
        house = house,
        nakshatra = nak,
        pada = pada,
      )
    }.toMutableList()

    positions.add(
      PlanetPosition(
        planet = Planet.ASCENDANT,
        longitude = asc,
        speedPerDay = 0.0,
        sign = ZodiacSign.fromLongitude(asc),
        degreeInSign = asc % 30.0,
        house = 1,
      )
    )
    positions.add(
      PlanetPosition(
        planet = Planet.MIDHEAVEN,
        longitude = mc,
        speedPerDay = 0.0,
        sign = ZodiacSign.fromLongitude(mc),
        degreeInSign = mc % 30.0,
        house = 10,
      )
    )

    val aspectBodies = positions.filter {
      it.planet.isMajor || it.planet == Planet.ASCENDANT || it.planet == Planet.MIDHEAVEN || it.planet == Planet.NORTH_NODE
    }
    val aspects = calculateAspects(
      positionsA = aspectBodies,
      positionsB = aspectBodies,
      isSynastry = false,
      orbFactor = settings.orbPreset.factor,
      includeMinor = settings.includeMinorAspects,
    )

    val sunLon = positions.first { it.planet == Planet.SUN }.longitude
    val moonLon = positions.first { it.planet == Planet.MOON }.longitude
    val lunarPhase = calculateLunarPhase(sunLon, moonLon)
    val balance = calculateElementBalance(positions)

    return AstroChart(
      meta = meta,
      julianDay = jd,
      zodiacSystem = settings.zodiacSystem,
      houseSystem = settings.houseSystem,
      ayanamsa = ayanamsa,
      ascendant = asc,
      midheaven = mc,
      planets = positions,
      houses = cusps,
      aspects = aspects,
      lunarPhase = lunarPhase,
      balance = balance,
    )
  }

  fun calculateSynastry(
    chartA: AstroChart,
    chartB: AstroChart,
    settings: AstroSettings = AstroSettings(),
  ): SynastryResult {
    val bodiesA = chartA.planets.filter {
      it.planet.isMajor || it.planet == Planet.ASCENDANT || it.planet == Planet.NORTH_NODE
    }
    val bodiesB = chartB.planets.filter {
      it.planet.isMajor || it.planet == Planet.ASCENDANT || it.planet == Planet.NORTH_NODE
    }
    val aspects = calculateAspects(
      positionsA = bodiesA,
      positionsB = bodiesB,
      isSynastry = true,
      orbFactor = settings.orbPreset.factor,
      includeMinor = settings.includeMinorAspects,
      labelPrefixA = chartA.meta.name.take(12),
      labelPrefixB = chartB.meta.name.take(12),
    )

    var harmonyWeighted = 62.0
    var chemistryWeighted = 58.0
    var commWeighted = 60.0
    var stabilityWeighted = 60.0

    for (aspect in aspects) {
      val tightness = (1.0 - (aspect.orb / (aspect.type.defaultOrb * settings.orbPreset.factor).coerceAtLeast(1.0)))
        .coerceIn(0.15, 1.0)
      val weight = tightness * when {
        aspect.planetA in listOf(Planet.SUN, Planet.MOON, Planet.VENUS, Planet.MARS, Planet.ASCENDANT) &&
          aspect.planetB in listOf(Planet.SUN, Planet.MOON, Planet.VENUS, Planet.MARS, Planet.ASCENDANT) -> 8.0
        else -> 3.5
      }
      val delta = when (aspect.type.nature) {
        AspectNature.HARMONIOUS -> weight * 1.15
        AspectNature.MAJOR_FUSION -> weight * 0.9
        AspectNature.TENSE -> -weight * 0.4
        AspectNature.ADJUSTMENT -> -weight * 0.15
      }
      harmonyWeighted += delta

      val pair = setOf(aspect.planetA, aspect.planetB)
      if (pair.contains(Planet.VENUS) || pair.contains(Planet.MARS) || pair.contains(Planet.PLUTO)) {
        chemistryWeighted += abs(weight) * (if (aspect.type.nature == AspectNature.TENSE) 0.85 else 1.0)
      }
      if (pair.contains(Planet.MERCURY) || pair.contains(Planet.JUPITER) || pair.contains(Planet.SUN)) {
        commWeighted += delta * 1.1
      }
      if (pair.contains(Planet.SATURN) || pair.contains(Planet.MOON) || pair.contains(Planet.NORTH_NODE)) {
        stabilityWeighted += if (aspect.type.nature == AspectNature.HARMONIOUS) weight * 1.25 else weight * 0.4
      }
    }

    val harmony = harmonyWeighted.toInt().coerceIn(32, 98)
    val chemistry = chemistryWeighted.toInt().coerceIn(35, 99)
    val communication = commWeighted.toInt().coerceIn(32, 98)
    val stability = stabilityWeighted.toInt().coerceIn(30, 97)

    val domA = chartA.balance.dominantElement
    val domB = chartB.balance.dominantElement
    val summary = buildSynastrySummary(domA, domB, harmony, aspects.size)

    return SynastryResult(
      chartA = chartA,
      chartB = chartB,
      aspects = aspects,
      harmonyScore = harmony,
      chemistryScore = chemistry,
      communicationScore = communication,
      stabilityScore = stability,
      summary = summary,
    )
  }

  private fun buildSynastrySummary(
    elA: Element,
    elB: Element,
    harmony: Int,
    aspectCount: Int,
  ): String {
    val pairNote = when {
      elA == elB -> "Both charts carry strong ${elA.displayName} emphasis, creating intuitive shorthand and mirrored rhythms."
      setOf(elA, elB) == setOf(Element.FIRE, Element.AIR) -> "Fire meets Air here—an energizing, idea-sparking exchange filled with momentum."
      setOf(elA, elB) == setOf(Element.EARTH, Element.WATER) -> "Earth and Water weave a grounding, quietly restorative bond rooted in loyalty."
      setOf(elA, elB) == setOf(Element.FIRE, Element.WATER) -> "Fire and Water generate steam, passion, and profound emotional awakening."
      setOf(elA, elB) == setOf(Element.AIR, Element.EARTH) -> "Air and Earth pair vision with architecture, turning concepts into lasting form."
      setOf(elA, elB) == setOf(Element.FIRE, Element.EARTH) -> "Fire brings spark while Earth lends endurance—balancing impulse with execution."
      else -> "Air and Water invite dialogue between reason and feeling across $aspectCount active contacts."
    }
    val toneNote = when {
      harmony >= 80 -> "Exceptionally fluid resonance across core luminaries and personal planets."
      harmony >= 65 -> "Supportive foundation with constructive tension that keeps both charts growing."
      else -> "Dynamic, catalytic interplay calling for conscious pacing and mutual curiosity."
    }
    return "$pairNote $toneNote"
  }

  fun calculateTransitAspectsToNatal(
    transitChart: AstroChart,
    natalChart: AstroChart,
    settings: AstroSettings = AstroSettings(),
  ): List<ChartAspect> {
    val transitBodies = transitChart.planets.filter { it.planet.isMajor || it.planet == Planet.NORTH_NODE }
    val natalBodies = natalChart.planets.filter {
      it.planet.isMajor || it.planet == Planet.ASCENDANT || it.planet == Planet.MIDHEAVEN
    }
    return calculateAspects(
      positionsA = transitBodies,
      positionsB = natalBodies,
      isSynastry = true,
      orbFactor = settings.orbPreset.factor,
      includeMinor = settings.includeMinorAspects,
      labelPrefixA = "Transit",
      labelPrefixB = "Natal",
    )
  }

  private fun calculateAspects(
    positionsA: List<PlanetPosition>,
    positionsB: List<PlanetPosition>,
    isSynastry: Boolean,
    orbFactor: Double,
    includeMinor: Boolean,
    labelPrefixA: String = "",
    labelPrefixB: String = "",
  ): List<ChartAspect> {
    val types = AspectType.entries.filter {
      includeMinor || it != AspectType.QUINCUNX
    }
    val results = mutableListOf<ChartAspect>()
    for (i in positionsA.indices) {
      val pA = positionsA[i]
      val startJ = if (isSynastry) 0 else i + 1
      for (j in startJ until positionsB.size) {
        val pB = positionsB[j]
        val sep = shortestArc(pA.longitude, pB.longitude)
        var bestMatch: ChartAspect? = null
        for (aspectType in types) {
          val maxOrb = aspectType.defaultOrb * orbFactor
          val orb = abs(sep - aspectType.angle)
          if (orb <= maxOrb) {
            val nextSep = shortestArc(
              pA.longitude + pA.speedPerDay * 0.1,
              pB.longitude + pB.speedPerDay * 0.1,
            )
            val nextOrb = abs(nextSep - aspectType.angle)
            val isApplying = nextOrb < orb
            val candidate = ChartAspect(
              planetA = pA.planet,
              planetB = pB.planet,
              type = aspectType,
              exactSeparation = sep,
              orb = orb,
              isApplying = isApplying,
              isSynastry = isSynastry,
              labelA = if (labelPrefixA.isNotEmpty()) "$labelPrefixA ${pA.planet.displayName}" else pA.planet.displayName,
              labelB = if (labelPrefixB.isNotEmpty()) "$labelPrefixB ${pB.planet.displayName}" else pB.planet.displayName,
            )
            if (bestMatch == null || candidate.orb < bestMatch.orb) {
              bestMatch = candidate
            }
          }
        }
        bestMatch?.let { results.add(it) }
      }
    }
    return results.sortedBy { it.orb }
  }

  fun toJulianDay(meta: BirthChartMeta): Double {
    val totalMinutes = meta.hour * 60 + meta.minute - meta.utcOffsetMinutes
    val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
      clear()
      set(meta.year, meta.month - 1, meta.day, 0, 0, 0)
      add(Calendar.MINUTE, totalMinutes)
    }
    var y = cal.get(Calendar.YEAR)
    var m = cal.get(Calendar.MONTH) + 1
    val d = cal.get(Calendar.DAY_OF_MONTH) +
      (cal.get(Calendar.HOUR_OF_DAY) + cal.get(Calendar.MINUTE) / 60.0 + cal.get(Calendar.SECOND) / 3600.0) / 24.0

    if (m <= 2) {
      y -= 1
      m += 12
    }
    val a = floor(y / 100.0)
    val b = 2.0 - a + floor(a / 4.0)
    return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + d + b - 1524.5
  }

  /**
   * Lahiri ayanamsa approximation (23°51'25.5" at J2000.0, precessing ~50.29"/year).
   */
  fun lahiriAyanamsa(jd: Double): Double {
    val yearsSince2000 = (jd - 2451545.0) / 365.25
    return normalizeDegrees(23.85708 + yearsSince2000 * 0.013969)
  }

  private fun calculateAngles(jd: Double, latDeg: Double, lonDeg: Double): Pair<Double, Double> {
    val d = jd - 2451545.0
    val t = d / 36525.0
    // Greenwich Mean Sidereal Time in degrees (Meeus eq. 12.4)
    val gmst = normalizeDegrees(
      280.46061837 + 360.98564736629 * d + 0.000387933 * t * t - (t * t * t) / 38710000.0
    )
    val lst = normalizeDegrees(gmst + lonDeg)
    val eps = (23.439291 - 0.0130042 * t) * DEG2RAD
    val ramc = lst * DEG2RAD
    val lat = latDeg.coerceIn(-66.0, 66.0) * DEG2RAD

    // Midheaven (MC)
    val mcRad = atan2(sin(ramc), cos(ramc) * cos(eps))
    val mc = normalizeDegrees(mcRad * RAD2DEG)

    // Ascendant (ASC)
    val ascRad = atan2(
      cos(ramc),
      -sin(ramc) * cos(eps) - tan(lat) * sin(eps)
    )
    val asc = normalizeDegrees(ascRad * RAD2DEG)

    return asc to mc
  }

  private fun calculateHouses(asc: Double, mc: Double, system: HouseSystem): List<HouseCusp> {
    val cuspsDeg = DoubleArray(12)
    when (system) {
      HouseSystem.WHOLE_SIGN -> {
        val startSignLon = floor(normalizeDegrees(asc) / 30.0) * 30.0
        for (i in 0 until 12) {
          cuspsDeg[i] = normalizeDegrees(startSignLon + i * 30.0)
        }
      }
      HouseSystem.EQUAL -> {
        for (i in 0 until 12) {
          cuspsDeg[i] = normalizeDegrees(asc + i * 30.0)
        }
      }
      HouseSystem.PORPHYRY -> {
        val ic = normalizeDegrees(mc + 180.0)
        val desc = normalizeDegrees(asc + 180.0)
        val q1 = forwardArc(mc, asc) / 3.0 // 10->11->12->1
        val q2 = forwardArc(asc, ic) / 3.0 // 1->2->3->4
        cuspsDeg[0] = asc
        cuspsDeg[1] = normalizeDegrees(asc + q2)
        cuspsDeg[2] = normalizeDegrees(asc + 2 * q2)
        cuspsDeg[3] = ic
        cuspsDeg[4] = normalizeDegrees(ic + q1)
        cuspsDeg[5] = normalizeDegrees(ic + 2 * q1)
        cuspsDeg[6] = desc
        cuspsDeg[7] = normalizeDegrees(desc + q2)
        cuspsDeg[8] = normalizeDegrees(desc + 2 * q2)
        cuspsDeg[9] = mc
        cuspsDeg[10] = normalizeDegrees(mc + q1)
        cuspsDeg[11] = normalizeDegrees(mc + 2 * q1)
      }
    }
    return cuspsDeg.mapIndexed { idx, deg ->
      HouseCusp(
        houseNumber = idx + 1,
        cuspLongitude = deg,
        sign = ZodiacSign.fromLongitude(deg),
        degreeInSign = deg % 30.0,
      )
    }
  }

  private fun forwardArc(from: Double, to: Double): Double {
    val diff = normalizeDegrees(to - from)
    return if (diff == 0.0) 360.0 else diff
  }

  private fun findHouse(lon: Double, cusps: List<HouseCusp>, system: HouseSystem): Int {
    val normLon = normalizeDegrees(lon)
    if (system == HouseSystem.WHOLE_SIGN) {
      val ascSignIdx = floor(cusps[0].cuspLongitude / 30.0).toInt()
      val planetSignIdx = floor(normLon / 30.0).toInt()
      return ((planetSignIdx - ascSignIdx + 12) % 12) + 1
    }
    for (i in 0 until 12) {
      val start = cusps[i].cuspLongitude
      val end = cusps[(i + 1) % 12].cuspLongitude
      val span = forwardArc(start, end)
      val offset = normalizeDegrees(normLon - start)
      if (offset < span) return i + 1
    }
    return 1
  }

  private fun calculateLunarPhase(sunLon: Double, moonLon: Double): LunarPhaseInfo {
    val elong = normalizeDegrees(moonLon - sunLon)
    val illum = (1.0 - cos(elong * DEG2RAD)) * 0.5
    val ageDays = (elong / 360.0) * 29.53059
    val tithiIndex = (floor(elong / 12.0).toInt() + 1).coerceIn(1, 30)
    val paksha = if (tithiIndex <= 15) "Shukla" else "Krishna"
    val tithiInPaksha = if (tithiIndex <= 15) tithiIndex else tithiIndex - 15
    val tithiNames = listOf(
      "Pratipada", "Dwitiya", "Tritiya", "Chaturthi", "Panchami",
      "Shashthi", "Saptami", "Ashtami", "Navami", "Dashami",
      "Ekadashi", "Dwadashi", "Trayodashi", "Chaturdashi",
    )
    val tithiLabel = when {
      tithiIndex == 15 -> "Shukla Purnima"
      tithiIndex == 30 -> "Krishna Amavasya"
      else -> "$paksha ${tithiNames[(tithiInPaksha - 1).coerceIn(0, 13)]}"
    }
    val (name, glyph, desc) = when {
      elong < 22.5 || elong >= 337.5 -> Triple(
        "New Moon", "🌑",
        "Seed-planting darkness. Ideal for setting quiet intentions and initiating a fresh cycle."
      )
      elong < 67.5 -> Triple(
        "Waxing Crescent", "🌒",
        "First silver sliver emerges. Tend fragile commitments and clarify emerging desires."
      )
      elong < 112.5 -> Triple(
        "First Quarter", "🌓",
        "Decisive square between Sun and Moon. Take concrete action and navigate creative tension."
      )
      elong < 157.5 -> Triple(
        "Waxing Gibbous", "🌔",
        "Momentum builds toward culmination. Refine craft, polish details, and prepare for visibility."
      )
      elong < 202.5 -> Triple(
        "Full Moon", "🌕",
        "Peak solar-lunar opposition. Emotions, insights, and efforts arrive at full illumination."
      )
      elong < 247.5 -> Triple(
        "Waning Gibbous", "🌖",
        "The harvest moon of sharing. Integrate lessons, teach, express gratitude, and reflect."
      )
      elong < 292.5 -> Triple(
        "Last Quarter", "🌗",
        "Release and recalibrate. Clear outdated structures before returning to stillness."
      )
      else -> Triple(
        "Waning Crescent", "🌘",
        "Balsamic quietude. Rest, dream deeply, and surrender what has completed its arc."
      )
    }
    return LunarPhaseInfo(
      phaseName = name,
      tithiName = tithiLabel,
      glyph = glyph,
      elongationDeg = elong,
      illuminationFraction = illum,
      moonAgeDays = ageDays,
      description = desc,
    )
  }

  private fun calculateElementBalance(positions: List<PlanetPosition>): ElementBalance {
    val counted = positions.filter { it.planet.isMajor || it.planet == Planet.ASCENDANT }
    var fire = 0; var earth = 0; var air = 0; var water = 0
    var cardinal = 0; var fixed = 0; var mutable = 0
    for (p in counted) {
      val weight = if (p.planet == Planet.SUN || p.planet == Planet.MOON || p.planet == Planet.ASCENDANT) 2 else 1
      when (p.sign.element) {
        Element.FIRE -> fire += weight
        Element.EARTH -> earth += weight
        Element.AIR -> air += weight
        Element.WATER -> water += weight
      }
      when (p.sign.modality) {
        Modality.CARDINAL -> cardinal += weight
        Modality.FIXED -> fixed += weight
        Modality.MUTABLE -> mutable += weight
      }
    }
    return ElementBalance(fire, earth, air, water, cardinal, fixed, mutable)
  }

  private fun signedDelta(fromDeg: Double, toDeg: Double): Double {
    var d = (toDeg - fromDeg) % 360.0
    if (d > 180.0) d -= 360.0
    if (d < -180.0) d += 360.0
    return d
  }

  // ---- Orbital Mechanics (J2000.0 Keplerian Elements) ----

  private data class OrbitalElements(
    val n0: Double, val nRate: Double, // Longitude of ascending node (deg, deg/century)
    val i0: Double, val iRate: Double, // Inclination
    val w0: Double, val wRate: Double, // Argument of perihelion
    val a0: Double, val aRate: Double, // Semi-major axis (AU)
    val e0: Double, val eRate: Double, // Eccentricity
    val m0: Double, val mRate: Double, // Mean anomaly
  )

  private data class Vec3(val x: Double, val y: Double, val z: Double)

  private fun helioEclipticXYZ(el: OrbitalElements, t: Double): Vec3 {
    val n = normalizeDegrees(el.n0 + el.nRate * t) * DEG2RAD
    val inc = (el.i0 + el.iRate * t) * DEG2RAD
    val w = normalizeDegrees(el.w0 + el.wRate * t) * DEG2RAD
    val a = el.a0 + el.aRate * t
    val e = (el.e0 + el.eRate * t).coerceIn(0.0, 0.95)
    val m = normalizeDegrees(el.m0 + el.mRate * t) * DEG2RAD

    // Solve Kepler's Equation E - e*sin(E) = M via Newton-Raphson
    var E = m + e * sin(m)
    repeat(6) {
      val f = E - e * sin(E) - m
      val fp = 1.0 - e * cos(E)
      E -= f / fp
    }

    val xv = a * (cos(E) - e)
    val yv = a * sqrt(1.0 - e * e) * sin(E)
    val v = atan2(yv, xv)
    val r = sqrt(xv * xv + yv * yv)

    val vw = v + w
    val xh = r * (cos(n) * cos(vw) - sin(n) * sin(vw) * cos(inc))
    val yh = r * (sin(n) * cos(vw) + cos(n) * sin(vw) * cos(inc))
    val zh = r * (sin(vw) * sin(inc))
    return Vec3(xh, yh, zh)
  }

  private fun earthHelio(t: Double): Vec3 {
    val sunLon = sunTropicalLongitude(t * 36525.0 + 2451545.0)
    val m = normalizeDegrees(357.5291092 + 35999.0502909 * t) * DEG2RAD
    val e = 0.016708634 - 0.000042037 * t
    val c = (1.914602 - 0.004817 * t) * sin(m) + 0.019993 * sin(2 * m)
    val v = m + c * DEG2RAD
    val r = (1.000001018 * (1.0 - e * e)) / (1.0 + e * cos(v))
    val earthLon = normalizeDegrees(sunLon + 180.0) * DEG2RAD
    return Vec3(r * cos(earthLon), r * sin(earthLon), 0.0)
  }

  private fun sunTropicalLongitude(jd: Double): Double {
    val t = (jd - 2451545.0) / 36525.0
    val l0 = normalizeDegrees(280.46646 + 36000.76983 * t + 0.0003032 * t * t)
    val m = normalizeDegrees(357.52911 + 35999.05029 * t - 0.0001537 * t * t) * DEG2RAD
    val c = (1.914602 - 0.004817 * t - 0.000014 * t * t) * sin(m) +
      (0.019993 - 0.000101 * t) * sin(2 * m) +
      0.000289 * sin(3 * m)
    val omega = normalizeDegrees(125.04 - 1934.136 * t) * DEG2RAD
    val trueLon = l0 + c
    val apparentLon = trueLon - 0.00569 - 0.00478 * sin(omega)
    return normalizeDegrees(apparentLon)
  }

  private fun moonTropicalLongitude(jd: Double): Double {
    val t = (jd - 2451545.0) / 36525.0
    val lp = normalizeDegrees(218.3164477 + 481267.88123421 * t - 0.0015786 * t * t)
    val d = normalizeDegrees(297.8501921 + 445267.1114034 * t - 0.0018819 * t * t) * DEG2RAD
    val m = normalizeDegrees(357.5291092 + 35999.0502909 * t - 0.0001536 * t * t) * DEG2RAD
    val mp = normalizeDegrees(134.9633964 + 477198.8675055 * t + 0.0087414 * t * t) * DEG2RAD
    val f = normalizeDegrees(93.2720950 + 483202.0175233 * t - 0.0036539 * t * t) * DEG2RAD

    // Major lunar periodic longitude terms (Meeus Ch. 47)
    val sigmaL = 6.288774 * sin(mp) +
      1.274027 * sin(2 * d - mp) +
      0.658314 * sin(2 * d) +
      0.213618 * sin(2 * mp) -
      0.185116 * sin(m) -
      0.114332 * sin(2 * f) +
      0.058793 * sin(2 * d - 2 * mp) +
      0.057066 * sin(2 * d - m - mp) +
      0.053322 * sin(2 * d + mp) +
      0.045758 * sin(2 * d - m) -
      0.040923 * sin(m - mp) -
      0.034720 * sin(d) -
      0.030383 * sin(m + mp) +
      0.015327 * sin(2 * d - 2 * f) -
      0.012528 * sin(mp + 2 * f) +
      0.010980 * sin(mp - 2 * f) +
      0.010675 * sin(4 * d - mp) +
      0.010034 * sin(3 * mp) +
      0.008548 * sin(4 * d - 2 * mp) -
      0.007888 * sin(2 * d + m - mp) -
      0.006766 * sin(2 * d + m) -
      0.005163 * sin(d - mp) +
      0.004987 * sin(d + m) +
      0.004036 * sin(2 * d - m + mp)

    return normalizeDegrees(lp + sigmaL)
  }

  private fun northNodeLongitude(jd: Double): Double {
    val t = (jd - 2451545.0) / 36525.0
    return normalizeDegrees(125.04452 - 1934.136261 * t + 0.0020708 * t * t)
  }

  private fun geocentricLonFromElements(el: OrbitalElements, jd: Double): Double {
    val t = (jd - 2451545.0) / 36525.0
    val p = helioEclipticXYZ(el, t)
    val e = earthHelio(t)
    val lonRad = atan2(p.y - e.y, p.x - e.x)
    return normalizeDegrees(lonRad * RAD2DEG)
  }

  private fun tropicalLongitude(planet: Planet, jd: Double): Double = when (planet) {
    Planet.SUN -> sunTropicalLongitude(jd)
    Planet.MOON -> moonTropicalLongitude(jd)
    Planet.MERCURY -> geocentricLonFromElements(MERCURY_EL, jd)
    Planet.VENUS -> geocentricLonFromElements(VENUS_EL, jd)
    Planet.MARS -> geocentricLonFromElements(MARS_EL, jd)
    Planet.JUPITER -> geocentricLonFromElements(JUPITER_EL, jd)
    Planet.SATURN -> geocentricLonFromElements(SATURN_EL, jd)
    Planet.URANUS -> geocentricLonFromElements(URANUS_EL, jd)
    Planet.NEPTUNE -> geocentricLonFromElements(NEPTUNE_EL, jd)
    Planet.PLUTO -> plutoApproxLongitude(jd)
    Planet.NORTH_NODE -> northNodeLongitude(jd)
    Planet.SOUTH_NODE -> normalizeDegrees(northNodeLongitude(jd) + 180.0)
    Planet.CHIRON -> geocentricLonFromElements(CHIRON_EL, jd)
    Planet.ASCENDANT, Planet.MIDHEAVEN -> 0.0
  }

  /**
   * High-accuracy J2000.0 Keplerian mean orbital elements (rates per Julian century).
   */
  private val MERCURY_EL = OrbitalElements(
    48.330893, -0.125341, 7.004986, -0.005952, 29.124279, 0.285617,
    0.38709831, 0.0, 0.20563175, 0.00002041, 174.79479, 149472.51529
  )
  private val VENUS_EL = OrbitalElements(
    76.679920, -0.278013, 3.394662, -0.000856, 54.883787, 0.286958,
    0.72332982, 0.0, 0.00677188, -0.00004777, 50.41614, 58517.80388
  )
  private val MARS_EL = OrbitalElements(
    49.558093, -0.295025, 1.849726, -0.008147, 286.502141, 0.736207,
    1.52367934, 0.0, 0.09340062, 0.00009048, 19.37300, 19140.29931
  )
  private val JUPITER_EL = OrbitalElements(
    100.464441, 0.176682, 1.303270, -0.001988, 273.866868, 0.268352,
    5.20260319, 0.00000019, 0.04849485, 0.00016324, 20.02020, 3034.90567
  )
  private val SATURN_EL = OrbitalElements(
    113.665524, -0.256665, 2.488878, 0.002551, 339.391263, 0.562129,
    9.55490959, -0.00000214, 0.05550862, -0.00034682, 317.02070, 1222.11379
  )
  private val URANUS_EL = OrbitalElements(
    74.005947, 0.074146, 0.773196, -0.001686, 96.998857, 0.365647,
    19.21844606, -0.00000004, 0.04629590, -0.00002734, 141.04980, 428.46699
  )
  private val NEPTUNE_EL = OrbitalElements(
    131.784057, -0.006165, 1.769952, 0.000226, 273.187043, -0.327298,
    30.11038687, -0.00000017, 0.00898809, 0.00000641, 256.22800, 218.48620
  )
  private val CHIRON_EL = OrbitalElements(
    209.39, 0.0, 6.93, 0.0, 339.60, 0.0,
    13.70, 0.0, 0.382, 0.0, 29.0, 714.0
  )

  private fun plutoApproxLongitude(jd: Double): Double {
    val t = (jd - 2451545.0) / 36525.0
    val el = OrbitalElements(
      110.299, -0.0118, 17.14175, 0.0, 113.834, 0.0,
      39.48168, 0.0, 0.248807, 0.0, 14.53, 145.2078
    )
    return geocentricLonFromElements(el, jd + t * 0.0)
  }

  val WORLD_CITIES = listOf(
    CityLocation("New York", "USA", 40.7128, -74.0060, -300),
    CityLocation("Los Angeles", "USA", 34.0522, -118.2437, -480),
    CityLocation("Chicago", "USA", 41.8781, -87.6298, -360),
    CityLocation("San Francisco", "USA", 37.7749, -122.4194, -480),
    CityLocation("Miami", "USA", 25.7617, -80.1918, -300),
    CityLocation("Toronto", "Canada", 43.6532, -79.3832, -300),
    CityLocation("Mexico City", "Mexico", 19.4326, -99.1332, -360),
    CityLocation("São Paulo", "Brazil", -23.5505, -46.6333, -180),
    CityLocation("Buenos Aires", "Argentina", -34.6037, -58.3816, -180),
    CityLocation("London", "UK", 51.5074, -0.1278, 0),
    CityLocation("Greenwich", "UK", 51.4769, -0.0005, 0),
    CityLocation("Paris", "France", 48.8566, 2.3522, 60),
    CityLocation("Berlin", "Germany", 52.5200, 13.4050, 60),
    CityLocation("Rome", "Italy", 41.9028, 12.4964, 60),
    CityLocation("Madrid", "Spain", 40.4168, -3.7038, 60),
    CityLocation("Amsterdam", "Netherlands", 52.3676, 4.9041, 60),
    CityLocation("Zurich", "Switzerland", 47.3769, 8.5417, 60),
    CityLocation("Athens", "Greece", 37.9838, 23.7275, 120),
    CityLocation("Istanbul", "Turkey", 41.0082, 28.9784, 180),
    CityLocation("Cairo", "Egypt", 30.0444, 31.2357, 120),
    CityLocation("Cape Town", "South Africa", -33.9249, 18.4241, 120),
    CityLocation("Dubai", "UAE", 25.2048, 55.2708, 240),
    CityLocation("Mumbai", "India", 19.0760, 72.8777, 330),
    CityLocation("New Delhi", "India", 28.6139, 77.2090, 330),
    CityLocation("Bengaluru", "India", 12.9716, 77.5946, 330),
    CityLocation("Bangkok", "Thailand", 13.7563, 100.5018, 420),
    CityLocation("Singapore", "Singapore", 1.3521, 103.8198, 480),
    CityLocation("Hong Kong", "China", 22.3193, 114.1694, 480),
    CityLocation("Beijing", "China", 39.9042, 116.4074, 480),
    CityLocation("Tokyo", "Japan", 35.6762, 139.6503, 540),
    CityLocation("Seoul", "South Korea", 37.5665, 126.9780, 540),
    CityLocation("Sydney", "Australia", -33.8688, 151.2093, 600),
    CityLocation("Melbourne", "Australia", -37.8136, 144.9631, 600),
    CityLocation("Auckland", "New Zealand", -36.8485, 174.7633, 720),
    CityLocation("Honolulu", "USA", 21.3069, -157.8583, -600),
  )
}
