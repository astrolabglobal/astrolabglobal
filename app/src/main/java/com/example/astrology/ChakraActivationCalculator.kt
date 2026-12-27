package com.example.astrology

import kotlin.math.roundToInt

data class ChakraResult(
  val index: Int, // 1..7 (Root to Crown)
  val sanskritName: String,
  val englishName: String,
  val hindiName: String,
  val bijaMantra: String,
  val colorHex: Long,
  val elementEn: String,
  val elementHi: String,
  val primaryPlanet: Planet,
  val secondaryPlanet: Planet,
  val activePercent: Int,
  val statusEn: String,
  val statusHi: String,
  val primaryReason: String,
  val secondaryReason: String,
  val balanceTipEn: String,
  val balanceTipHi: String,
)

data class SevenChakrasReport(
  val chartName: String,
  val zodiacSystemLabel: String,
  val averagePercent: Int,
  val strongestChakra: ChakraResult,
  val weakestChakra: ChakraResult,
  val chakras: List<ChakraResult>,
)

object ChakraActivationCalculator {

  private data class ChakraSpec(
    val index: Int,
    val sanskritName: String,
    val englishName: String,
    val hindiName: String,
    val bijaMantra: String,
    val colorHex: Long,
    val elementEn: String,
    val elementHi: String,
    val primaryPlanet: Planet,
    val secondaryPlanet: Planet,
    val bonusHouses: Set<Int> = emptySet(),
    val balanceTipEn: String,
    val balanceTipHi: String,
  )

  private val specs = listOf(
    ChakraSpec(
      index = 1,
      sanskritName = "Muladhara",
      englishName = "Root Chakra",
      hindiName = "मूलाधार चक्र",
      bijaMantra = "LAM (लं)",
      colorHex = 0xFFC62828,
      elementEn = "Earth",
      elementHi = "पृथ्वी",
      primaryPlanet = Planet.MARS,
      secondaryPlanet = Planet.SATURN,
      bonusHouses = setOf(1, 2, 10),
      balanceTipEn = "Grounding walk, disciplined routine, chant LAM daily for stability & courage.",
      balanceTipHi = "नियमित दिनचर्या, धैर्य और स्थिरता के लिए 'लं' बीज मंत्र का जाप करें।",
    ),
    ChakraSpec(
      index = 2,
      sanskritName = "Svadhisthana",
      englishName = "Sacral Chakra",
      hindiName = "स्वाधिष्ठान चक्र",
      bijaMantra = "VAM (वं)",
      colorHex = 0xFFE65100,
      elementEn = "Water",
      elementHi = "जल",
      primaryPlanet = Planet.VENUS,
      secondaryPlanet = Planet.MOON,
      bonusHouses = setOf(2, 4, 7),
      balanceTipEn = "Hydration, creative expression, harmony in relationships, chant VAM.",
      balanceTipHi = "सृजनात्मक कार्य, मधुर संबंध और संतुलित भावनाओं के लिए 'वं' मंत्र जपें।",
    ),
    ChakraSpec(
      index = 3,
      sanskritName = "Manipura",
      englishName = "Solar Plexus Chakra",
      hindiName = "मणिपुर चक्र",
      bijaMantra = "RAM (रं)",
      colorHex = 0xFFD97706,
      elementEn = "Fire",
      elementHi = "अग्नि",
      primaryPlanet = Planet.SUN,
      secondaryPlanet = Planet.MARS,
      bonusHouses = setOf(1, 5, 10),
      balanceTipEn = "Morning sunlight, clear leadership & self-respect, chant RAM.",
      balanceTipHi = "प्रातः सूर्य दर्शन, आत्मविश्वास और ऊर्जा के लिए 'रं' मंत्र का जाप करें।",
    ),
    ChakraSpec(
      index = 4,
      sanskritName = "Anahata",
      englishName = "Heart Chakra",
      hindiName = "अनाहत चक्र",
      bijaMantra = "YAM (यं)",
      colorHex = 0xFF15803D,
      elementEn = "Air",
      elementHi = "वायु",
      primaryPlanet = Planet.MOON,
      secondaryPlanet = Planet.VENUS,
      bonusHouses = setOf(4, 5, 7, 11),
      balanceTipEn = "Practice forgiveness, deep breathing (Pranayama), and gratitude; chant YAM.",
      balanceTipHi = "क्षमा, प्राणायाम, प्रेम और कृतज्ञता के अभ्यास के साथ 'यं' का जाप करें।",
    ),
    ChakraSpec(
      index = 5,
      sanskritName = "Vishuddha",
      englishName = "Throat Chakra",
      hindiName = "विशुद्ध चक्र",
      bijaMantra = "HAM (हं)",
      colorHex = 0xFF0284C7,
      elementEn = "Ether / Space",
      elementHi = "आकाश",
      primaryPlanet = Planet.MERCURY,
      secondaryPlanet = Planet.JUPITER,
      bonusHouses = setOf(2, 3, 5, 11),
      balanceTipEn = "Speak truthfully & calmly, listen mindfully, chant HAM.",
      balanceTipHi = "सत्य व मधुर वाणी, संयमित संवाद और स्पष्टता के लिए 'हं' मंत्र जपें।",
    ),
    ChakraSpec(
      index = 6,
      sanskritName = "Ajna",
      englishName = "Third Eye Chakra",
      hindiName = "आज्ञा चक्र",
      bijaMantra = "OM (ॐ)",
      colorHex = 0xFF4338CA,
      elementEn = "Light / Mind",
      elementHi = "प्रकाश / मन",
      primaryPlanet = Planet.JUPITER,
      secondaryPlanet = Planet.MOON,
      bonusHouses = setOf(1, 5, 9, 12),
      balanceTipEn = "Focus meditation between eyebrows, study wisdom, chant OM.",
      balanceTipHi = "भ्रूमध्य ध्यान, स्वाध्याय और एकाग्रता के लिए 'ॐ' का शांत जाप करें।",
    ),
    ChakraSpec(
      index = 7,
      sanskritName = "Sahasrara",
      englishName = "Crown Chakra",
      hindiName = "सहस्रार चक्र",
      bijaMantra = "AUM / Silence",
      colorHex = 0xFF7E22CE,
      elementEn = "Cosmic",
      elementHi = "चेतना",
      primaryPlanet = Planet.SOUTH_NODE,
      secondaryPlanet = Planet.JUPITER,
      bonusHouses = setOf(9, 12),
      balanceTipEn = "Silent contemplation, surrender, selfless service & daily Naam Jaap.",
      balanceTipHi = "मौन ध्यान, समर्पण, निस्वार्थ सेवा और नियमित नाम जाप से जागृत करें।",
    ),
  )

  fun calculate(chart: AstroChart): SevenChakrasReport {
    val planetMap = chart.planets.associateBy { it.planet }
    val results = specs.map { spec ->
      val primaryPos = planetMap[spec.primaryPlanet]
      val secondaryPos = planetMap[spec.secondaryPlanet]

      val (pScore, pReason) = scorePlanet(
        planet = spec.primaryPlanet,
        pos = primaryPos,
        aspects = chart.aspects,
        bonusHouses = spec.bonusHouses,
        isMokshaChakra = spec.index >= 6,
      )
      val (sScore, sReason) = scorePlanet(
        planet = spec.secondaryPlanet,
        pos = secondaryPos,
        aspects = chart.aspects,
        bonusHouses = spec.bonusHouses,
        isMokshaChakra = spec.index >= 6,
      )

      val weighted = (0.65 * pScore + 0.35 * sScore).roundToInt().coerceIn(15, 98)
      val (statusEn, statusHi) = when {
        weighted >= 78 -> "Highly Active" to "अत्यधिक सक्रिय"
        weighted >= 58 -> "Balanced & Active" to "संतुलित व सक्रिय"
        weighted >= 40 -> "Moderate" to "मध्यम सक्रिय"
        else -> "Needs Activation" to "सक्रिय करने की आवश्यकता"
      }

      ChakraResult(
        index = spec.index,
        sanskritName = spec.sanskritName,
        englishName = spec.englishName,
        hindiName = spec.hindiName,
        bijaMantra = spec.bijaMantra,
        colorHex = spec.colorHex,
        elementEn = spec.elementEn,
        elementHi = spec.elementHi,
        primaryPlanet = spec.primaryPlanet,
        secondaryPlanet = spec.secondaryPlanet,
        activePercent = weighted,
        statusEn = statusEn,
        statusHi = statusHi,
        primaryReason = pReason,
        secondaryReason = sReason,
        balanceTipEn = spec.balanceTipEn,
        balanceTipHi = spec.balanceTipHi,
      )
    }

    val avg = if (results.isEmpty()) 50 else results.map { it.activePercent }.average().roundToInt()
    val strongest = results.maxBy { it.activePercent }
    val weakest = results.minBy { it.activePercent }

    return SevenChakrasReport(
      chartName = chart.meta.name,
      zodiacSystemLabel = chart.zodiacSystem.displayName,
      averagePercent = avg,
      strongestChakra = strongest,
      weakestChakra = weakest,
      chakras = results,
    )
  }

  private fun scorePlanet(
    planet: Planet,
    pos: PlanetPosition?,
    aspects: List<ChartAspect>,
    bonusHouses: Set<Int>,
    isMokshaChakra: Boolean,
  ): Pair<Double, String> {
    if (pos == null) return 52.0 to "${planet.vedicName}: N/A"

    var score = 52.0
    val dignityLabel = when {
      isExalted(planet, pos.sign) -> {
        score += 26.0
        "Exalted"
      }
      isOwnSign(planet, pos.sign) -> {
        score += 18.0
        "Own Sign"
      }
      isDebilitated(planet, pos.sign) -> {
        score -= 22.0
        "Debilitated"
      }
      isFriendlySign(planet, pos.sign) -> {
        score += 9.0
        "Friendly"
      }
      else -> "Neutral"
    }

    // House placement strength (Bhava Bala)
    score += when (pos.house) {
      1, 4, 7, 10 -> 12.0
      5, 9 -> 11.0
      3, 11 -> 7.0
      2 -> 5.0
      12 -> if (isMokshaChakra) 12.0 else -10.0
      8 -> if (isMokshaChakra) 4.0 else -10.0
      6 -> -9.0
      else -> 0.0
    }
    if (pos.house in bonusHouses) {
      score += 5.0
    }

    // Degree maturity (Avastha)
    val deg = pos.degreeInSign
    score += when {
      deg in 10.0..20.0 -> 5.0
      deg in 5.0..25.0 -> 2.0
      deg < 2.0 || deg > 28.0 -> -5.0
      else -> 0.0
    }

    // Retrograde intensity
    if (pos.isRetrograde) {
      score += 3.0
    }

    // Aspects
    var aspectBonus = 0.0
    for (asp in aspects) {
      if (asp.planetA != planet && asp.planetB != planet) continue
      val other = if (asp.planetA == planet) asp.planetB else asp.planetA
      aspectBonus += when (asp.type.nature) {
        AspectNature.HARMONIOUS -> 4.0
        AspectNature.MAJOR_FUSION -> if (other in setOf(Planet.JUPITER, Planet.VENUS, Planet.MOON, Planet.MERCURY)) 5.0 else -2.0
        AspectNature.TENSE -> -3.5
        AspectNature.ADJUSTMENT -> -1.5
      }
    }
    score += aspectBonus.coerceIn(-10.0, 12.0)

    val rxMark = if (pos.isRetrograde) " ℞" else ""
    val label = "${planet.vedicName} in ${pos.sign.vedicName} · H${pos.house} ($dignityLabel$rxMark)"
    return score.coerceIn(15.0, 98.0) to label
  }

  private fun isExalted(planet: Planet, sign: ZodiacSign): Boolean = when (planet) {
    Planet.SUN -> sign == ZodiacSign.ARIES
    Planet.MOON -> sign == ZodiacSign.TAURUS
    Planet.MARS -> sign == ZodiacSign.CAPRICORN
    Planet.MERCURY -> sign == ZodiacSign.VIRGO
    Planet.JUPITER -> sign == ZodiacSign.CANCER
    Planet.VENUS -> sign == ZodiacSign.PISCES
    Planet.SATURN -> sign == ZodiacSign.LIBRA
    Planet.NORTH_NODE -> sign == ZodiacSign.TAURUS || sign == ZodiacSign.GEMINI
    Planet.SOUTH_NODE -> sign == ZodiacSign.SCORPIO || sign == ZodiacSign.SAGITTARIUS
    else -> false
  }

  private fun isDebilitated(planet: Planet, sign: ZodiacSign): Boolean = when (planet) {
    Planet.SUN -> sign == ZodiacSign.LIBRA
    Planet.MOON -> sign == ZodiacSign.SCORPIO
    Planet.MARS -> sign == ZodiacSign.CANCER
    Planet.MERCURY -> sign == ZodiacSign.PISCES
    Planet.JUPITER -> sign == ZodiacSign.CAPRICORN
    Planet.VENUS -> sign == ZodiacSign.VIRGO
    Planet.SATURN -> sign == ZodiacSign.ARIES
    Planet.NORTH_NODE -> sign == ZodiacSign.SCORPIO || sign == ZodiacSign.SAGITTARIUS
    Planet.SOUTH_NODE -> sign == ZodiacSign.TAURUS || sign == ZodiacSign.GEMINI
    else -> false
  }

  private fun isOwnSign(planet: Planet, sign: ZodiacSign): Boolean = when (planet) {
    Planet.SUN -> sign == ZodiacSign.LEO
    Planet.MOON -> sign == ZodiacSign.CANCER
    Planet.MARS -> sign == ZodiacSign.ARIES || sign == ZodiacSign.SCORPIO
    Planet.MERCURY -> sign == ZodiacSign.GEMINI || sign == ZodiacSign.VIRGO
    Planet.JUPITER -> sign == ZodiacSign.SAGITTARIUS || sign == ZodiacSign.PISCES
    Planet.VENUS -> sign == ZodiacSign.TAURUS || sign == ZodiacSign.LIBRA
    Planet.SATURN -> sign == ZodiacSign.CAPRICORN || sign == ZodiacSign.AQUARIUS
    Planet.NORTH_NODE -> sign == ZodiacSign.AQUARIUS
    Planet.SOUTH_NODE -> sign == ZodiacSign.SCORPIO
    else -> false
  }

  private fun isFriendlySign(planet: Planet, sign: ZodiacSign): Boolean = when (planet) {
    Planet.SUN -> sign in setOf(ZodiacSign.CANCER, ZodiacSign.SCORPIO, ZodiacSign.SAGITTARIUS, ZodiacSign.PISCES)
    Planet.MOON -> sign in setOf(ZodiacSign.LEO, ZodiacSign.GEMINI, ZodiacSign.VIRGO)
    Planet.MARS -> sign in setOf(ZodiacSign.LEO, ZodiacSign.SAGITTARIUS, ZodiacSign.PISCES)
    Planet.MERCURY -> sign in setOf(ZodiacSign.LEO, ZodiacSign.TAURUS, ZodiacSign.LIBRA)
    Planet.JUPITER -> sign in setOf(ZodiacSign.ARIES, ZodiacSign.LEO, ZodiacSign.SCORPIO)
    Planet.VENUS -> sign in setOf(ZodiacSign.GEMINI, ZodiacSign.CAPRICORN, ZodiacSign.AQUARIUS)
    Planet.SATURN -> sign in setOf(ZodiacSign.TAURUS, ZodiacSign.GEMINI, ZodiacSign.VIRGO)
    else -> false
  }
}
