package com.example.astrology

import kotlin.math.floor

enum class Element(val displayName: String) {
  FIRE("Fire"),
  EARTH("Earth"),
  AIR("Air"),
  WATER("Water"),
}

enum class Modality(val displayName: String) {
  CARDINAL("Cardinal"),
  FIXED("Fixed"),
  MUTABLE("Mutable"),
}

enum class ZodiacSign(
  val displayName: String,
  val vedicName: String,
  val glyph: String,
  val shortName: String,
  val element: Element,
  val modality: Modality,
  val ruler: String,
  val dateRange: String,
  val keywords: String,
  val description: String,
) {
  ARIES(
    "Aries", "Mesha", "♈", "ARI", Element.FIRE, Modality.CARDINAL, "Mars (Mangal)", "Mar 21 – Apr 19",
    "Initiative · Courage · Vitality",
    "The spark of vernal fire. Mesha pioneers uncharted paths with direct instinct, raw momentum, and decisive willpower."
  ),
  TAURUS(
    "Taurus", "Vrishabha", "♉", "TAU", Element.EARTH, Modality.FIXED, "Venus (Shukra)", "Apr 20 – May 20",
    "Steadiness · Craft · Sensuality",
    "Rooted earth governed by Shukra. Vrishabha cultivates lasting beauty, physical resilience, patient rhythm, and tangible value."
  ),
  GEMINI(
    "Gemini", "Mithuna", "♊", "GEM", Element.AIR, Modality.MUTABLE, "Mercury (Budha)", "May 21 – Jun 20",
    "Curiosity · Language · Agility",
    "Quick-silver air weaving connections between ideas, voices, and perspectives with wit and restless intellectual grace."
  ),
  CANCER(
    "Cancer", "Karka", "♋", "CAN", Element.WATER, Modality.CARDINAL, "Moon (Chandra)", "Jun 21 – Jul 22",
    "Intuition · Care · Belonging",
    "Tidal cardinal water protecting the inner sanctum. Karka senses unspoken currents, nurtures memory, and builds safe harbor."
  ),
  LEO(
    "Leo", "Simha", "♌", "LEO", Element.FIRE, Modality.FIXED, "Sun (Surya)", "Jul 23 – Aug 22",
    "Radiance · Creation · Heart",
    "Sustained solar fire illuminating the center. Simha creates generously, leads with warmth, and honors authentic self-expression."
  ),
  VIRGO(
    "Virgo", "Kanya", "♍", "VIR", Element.EARTH, Modality.MUTABLE, "Mercury (Budha)", "Aug 23 – Sep 22",
    "Discernment · Craft · Service",
    "Refined earth tending to precision and wholeness. Kanya distills complexity into clear systems, healing detail, and quiet mastery."
  ),
  LIBRA(
    "Libra", "Tula", "♎", "LIB", Element.AIR, Modality.CARDINAL, "Venus (Shukra)", "Sep 23 – Oct 22",
    "Harmony · Dialogue · Proportion",
    "Poised air seeking resonance between self and other. Tula weighs nuance with aesthetic intelligence, fairness, and diplomacy."
  ),
  SCORPIO(
    "Scorpio", "Vrishchika", "♏", "SCO", Element.WATER, Modality.FIXED, "Mars (Mangal)", "Oct 23 – Nov 21",
    "Depth · Alchemy · Truth",
    "Still, concentrated water that transforms beneath the surface. Vrishchika penetrates illusion with piercing loyalty and regenerative power."
  ),
  SAGITTARIUS(
    "Sagittarius", "Dhanu", "♐", "SAG", Element.FIRE, Modality.MUTABLE, "Jupiter (Guru)", "Nov 22 – Dec 21",
    "Horizon · Dharma · Synthesis",
    "Restless fire aimed toward distant constellations. Dhanu searches for overarching meaning through wisdom, devotion, and truth."
  ),
  CAPRICORN(
    "Capricorn", "Makara", "♑", "CAP", Element.EARTH, Modality.CARDINAL, "Saturn (Shani)", "Dec 22 – Jan 19",
    "Architecture · Mastery · Time",
    "Strategic mountain earth built for endurance. Makara shapes vision into durable structure through discipline and patience."
  ),
  AQUARIUS(
    "Aquarius", "Kumbha", "♒", "AQU", Element.AIR, Modality.FIXED, "Saturn (Shani)", "Jan 20 – Feb 18",
    "Signal · Future · Collective",
    "Fixed air holding the blueprint of what comes next. Kumbha questions convention to liberate systems, intellect, and community."
  ),
  PISCES(
    "Pisces", "Meena", "♓", "PSC", Element.WATER, Modality.MUTABLE, "Jupiter (Guru)", "Feb 19 – Mar 20",
    "Imagination · Compassion · Moksha",
    "Oceanic water where boundaries dissolve into dream and empathy. Meena perceives subtle unity, music, and transcendent symbolism."
  );

  val rashiNumber: Int get() = ordinal + 1

  companion object {
    fun fromLongitude(lon: Double): ZodiacSign {
      val norm = normalizeDegrees(lon)
      return entries[(floor(norm / 30.0).toInt()) % 12]
    }
  }
}

enum class Nakshatra(val displayName: String, val ruler: String) {
  ASHWINI("Ashwini", "Ketu"),
  BHARANI("Bharani", "Venus"),
  KRITTIKA("Krittika", "Sun"),
  ROHINI("Rohini", "Moon"),
  MRIGASHIRA("Mrigashira", "Mars"),
  ARDRA("Ardra", "Rahu"),
  PUNARVASU("Punarvasu", "Jupiter"),
  PUSHYA("Pushya", "Saturn"),
  ASHLESHA("Ashlesha", "Mercury"),
  MAGHA("Magha", "Ketu"),
  PURVA_PHALGUNI("Purva Phalguni", "Venus"),
  UTTARA_PHALGUNI("Uttara Phalguni", "Sun"),
  HASTA("Hasta", "Moon"),
  CHITRA("Chitra", "Mars"),
  SWATI("Swati", "Rahu"),
  VISHAKHA("Vishakha", "Jupiter"),
  ANURADHA("Anuradha", "Saturn"),
  JYESHTHA("Jyeshtha", "Mercury"),
  MULA("Mula", "Ketu"),
  PURVA_ASHADHA("Purva Ashadha", "Venus"),
  UTTARA_ASHADHA("Uttara Ashadha", "Sun"),
  SHRAVANA("Shravana", "Moon"),
  DHANISHTA("Dhanishta", "Mars"),
  SHATABHISHA("Shatabhisha", "Rahu"),
  PURVA_BHADRAPADA("Purva Bhadrapada", "Jupiter"),
  UTTARA_BHADRAPADA("Uttara Bhadrapada", "Saturn"),
  REVATI("Revati", "Mercury");

  companion object {
    fun fromLongitude(lon: Double): Pair<Nakshatra, Int> {
      val norm = normalizeDegrees(lon)
      val span = 360.0 / 27.0 // 13°20'
      val idx = floor(norm / span).toInt().coerceIn(0, 26)
      val offsetInNak = norm - idx * span
      val pada = (floor(offsetInNak / (span / 4.0)).toInt() + 1).coerceIn(1, 4)
      return entries[idx] to pada
    }
  }
}

enum class Planet(
  val displayName: String,
  val vedicName: String,
  val glyph: String,
  val shortName: String,
  val kundliCode: String,
  val isMajor: Boolean = true,
  val category: String = "Graha",
  val archetype: String,
) {
  SUN("Sun", "Surya", "☉", "SUN", "Su", true, "Luminary", "Atman, core vitality, authority, and purpose"),
  MOON("Moon", "Chandra", "☽", "MON", "Mo", true, "Luminary", "Manas, emotional rhythm, instinct, and care"),
  MERCURY("Mercury", "Budha", "☿", "MER", "Me", true, "Personal", "Buddhi, intellect, speech, and discernment"),
  VENUS("Venus", "Shukra", "♀", "VEN", "Ve", true, "Personal", "Devotion, beauty, harmony, and relational grace"),
  MARS("Mars", "Mangal", "♂", "MAR", "Ma", true, "Personal", "Courage, kinetic will, vigor, and protection"),
  JUPITER("Jupiter", "Guru", "♃", "JUP", "Ju", true, "Social", "Wisdom, dharma, expansion, and grace"),
  SATURN("Saturn", "Shani", "♄", "SAT", "Sa", true, "Social", "Karma, patience, structure, and endurance"),
  NORTH_NODE("Rahu", "Rahu", "☊", "RAH", "Ra", false, "Shadow Graha", "Evolutionary pull, ambition, and worldly horizon"),
  SOUTH_NODE("Ketu", "Ketu", "☋", "KET", "Ke", false, "Shadow Graha", "Detachment, past mastery, insight, and moksha"),
  URANUS("Uranus", "Aruna", "♅", "URA", "Ur", true, "Outer", "Awakening, originality, disruption, and insight"),
  NEPTUNE("Neptune", "Varuna", "♆", "NEP", "Ne", true, "Outer", "Dream, dissolution, intuition, and devotion"),
  PLUTO("Pluto", "Yama", "♇", "PLU", "Pl", true, "Outer", "Transformation, depth, power, and rebirth"),
  CHIRON("Chiron", "Chiron", "⚷", "CHI", "Ch", false, "Centaur", "The core wound that becomes medicine"),
  ASCENDANT("Ascendant", "Lagna", "AC", "ASC", "Lg", false, "Angle", "Eastern horizon, physical self, and life trajectory"),
  MIDHEAVEN("Midheaven", "Madhya", "MC", "MC", "Mc", false, "Angle", "Zenith calling, public legacy, and karma summit"),
}

enum class AspectType(
  val displayName: String,
  val glyph: String,
  val angle: Double,
  val defaultOrb: Double,
  val nature: AspectNature,
  val summary: String,
) {
  CONJUNCTION("Conjunction", "☌", 0.0, 8.0, AspectNature.MAJOR_FUSION, "Yuti · Fuses graha drives into one intense focal point."),
  OPPOSITION("Opposition", "☍", 180.0, 8.0, AspectNature.TENSE, "Saptama Drishti · Mutual gaze demanding awareness and balance."),
  TRINE("Trine", "△", 120.0, 7.0, AspectNature.HARMONIOUS, "Trikona · Allows effortless dharmic flow and innate talent."),
  SQUARE("Square", "□", 90.0, 7.0, AspectNature.TENSE, "Kendra · Generates dynamic friction that compels action."),
  SEXTILE("Sextile", "⚹", 60.0, 5.0, AspectNature.HARMONIOUS, "Opens a responsive doorway of cooperation and skill."),
  QUINCUNX("Quincunx", "⚻", 150.0, 2.5, AspectNature.ADJUSTMENT, "Shadashtaka · Requires subtle calibration between unrelated signs."),
}

enum class AspectNature {
  HARMONIOUS,
  TENSE,
  MAJOR_FUSION,
  ADJUSTMENT,
}

enum class HouseSystem(val displayName: String, val subtitle: String) {
  WHOLE_SIGN("Whole Sign", "Classic Rashi Bhava · 1 sign per house"),
  EQUAL("Equal House", "30° slices measured from the Lagna"),
  PORPHYRY("Sripati / Porphyry", "Quadrant trisection between Lagna and MC"),
}

enum class ZodiacSystem(val displayName: String, val subtitle: String) {
  SIDEREAL("Sidereal (Lahiri)", "Vedic / Jyotish stellar ayanamsa"),
  TROPICAL("Tropical", "Seasonal equinox anchor (Western)"),
}

enum class OrbPreset(val displayName: String, val factor: Double, val subtitle: String) {
  TIGHT("Tight", 0.7, "Precision orbs (×0.7)"),
  STANDARD("Standard", 1.0, "Balanced classical orbs (×1.0)"),
  WIDE("Wide", 1.25, "Broad aspect detection (×1.25)"),
}

data class PlanetPosition(
  val planet: Planet,
  val longitude: Double,
  val speedPerDay: Double,
  val sign: ZodiacSign,
  val degreeInSign: Double,
  val house: Int,
  val nakshatra: Nakshatra = Nakshatra.fromLongitude(longitude).first,
  val pada: Int = Nakshatra.fromLongitude(longitude).second,
) {
  val isRetrograde: Boolean
    get() = speedPerDay < 0.0 &&
      planet != Planet.ASCENDANT &&
      planet != Planet.MIDHEAVEN &&
      planet != Planet.NORTH_NODE &&
      planet != Planet.SOUTH_NODE

  val degreeInt: Int get() = floor(degreeInSign).toInt()
  val minuteInt: Int get() = floor((degreeInSign - degreeInt) * 60.0).toInt().coerceIn(0, 59)

  fun formattedDegree(): String = "%02d° %02d'".format(degreeInt, minuteInt)
  fun formattedFull(): String = "${sign.glyph} ${sign.displayName} ${formattedDegree()}${if (isRetrograde) " ℞" else ""}"
  fun nakshatraLabel(): String = "${nakshatra.displayName} · Pada $pada"
}

data class HouseCusp(
  val houseNumber: Int,
  val cuspLongitude: Double,
  val sign: ZodiacSign,
  val degreeInSign: Double,
) {
  val degreeInt: Int get() = floor(degreeInSign).toInt()
  val minuteInt: Int get() = floor((degreeInSign - degreeInt) * 60.0).toInt().coerceIn(0, 59)
  fun formattedDegree(): String = "%02d° %02d'".format(degreeInt, minuteInt)
}

data class ChartAspect(
  val planetA: Planet,
  val planetB: Planet,
  val type: AspectType,
  val exactSeparation: Double,
  val orb: Double,
  val isApplying: Boolean,
  val isSynastry: Boolean = false,
  val labelA: String = planetA.displayName,
  val labelB: String = planetB.displayName,
) {
  fun formattedOrb(): String {
    val deg = floor(orb).toInt()
    val min = floor((orb - deg) * 60.0).toInt().coerceIn(0, 59)
    return "%d°%02d'".format(deg, min)
  }
}

data class LunarPhaseInfo(
  val phaseName: String,
  val tithiName: String,
  val glyph: String,
  val elongationDeg: Double,
  val illuminationFraction: Double,
  val moonAgeDays: Double,
  val description: String,
) {
  val illuminationPercent: Int get() = (illuminationFraction * 100.0).toInt().coerceIn(0, 100)
}

data class ElementBalance(
  val fire: Int,
  val earth: Int,
  val air: Int,
  val water: Int,
  val cardinal: Int,
  val fixed: Int,
  val mutable: Int,
) {
  val total: Int get() = (fire + earth + air + water).coerceAtLeast(1)
  val dominantElement: Element
    get() = listOf(
      Element.FIRE to fire,
      Element.EARTH to earth,
      Element.AIR to air,
      Element.WATER to water,
    ).maxBy { it.second }.first

  val dominantModality: Modality
    get() = listOf(
      Modality.CARDINAL to cardinal,
      Modality.FIXED to fixed,
      Modality.MUTABLE to mutable,
    ).maxBy { it.second }.first
}

data class BirthChartMeta(
  val id: Long = 0L,
  val name: String,
  val year: Int,
  val month: Int,
  val day: Int,
  val hour: Int,
  val minute: Int,
  val utcOffsetMinutes: Int,
  val latitude: Double,
  val longitude: Double,
  val locationName: String,
  val notes: String = "",
  val phoneNumber: String = "",
  val isCurrentSky: Boolean = false,
)

data class AstroChart(
  val meta: BirthChartMeta,
  val julianDay: Double,
  val zodiacSystem: ZodiacSystem,
  val houseSystem: HouseSystem,
  val ayanamsa: Double,
  val ascendant: Double,
  val midheaven: Double,
  val planets: List<PlanetPosition>,
  val houses: List<HouseCusp>,
  val aspects: List<ChartAspect>,
  val lunarPhase: LunarPhaseInfo,
  val balance: ElementBalance,
) {
  val sun: PlanetPosition? get() = planets.firstOrNull { it.planet == Planet.SUN }
  val moon: PlanetPosition? get() = planets.firstOrNull { it.planet == Planet.MOON }
  val rising: PlanetPosition? get() = planets.firstOrNull { it.planet == Planet.ASCENDANT }
  val mc: PlanetPosition? get() = planets.firstOrNull { it.planet == Planet.MIDHEAVEN }
}

data class SynastryResult(
  val chartA: AstroChart,
  val chartB: AstroChart,
  val aspects: List<ChartAspect>,
  val harmonyScore: Int,
  val chemistryScore: Int,
  val communicationScore: Int,
  val stabilityScore: Int,
  val summary: String,
)

data class CityLocation(
  val name: String,
  val country: String,
  val latitude: Double,
  val longitude: Double,
  val utcOffsetMinutes: Int,
) {
  val displayLabel: String get() = "$name, $country"
}

data class AstroSettings(
  val houseSystem: HouseSystem = HouseSystem.WHOLE_SIGN,
  val zodiacSystem: ZodiacSystem = ZodiacSystem.SIDEREAL,
  val orbPreset: OrbPreset = OrbPreset.STANDARD,
  val includeMinorAspects: Boolean = false,
  val showNodeAndChiron: Boolean = true,
)

fun normalizeDegrees(deg: Double): Double {
  val r = deg % 360.0
  return if (r < 0.0) r + 360.0 else r
}

fun shortestArc(a: Double, b: Double): Double {
  val d = kotlin.math.abs(normalizeDegrees(a) - normalizeDegrees(b))
  return if (d > 180.0) 360.0 - d else d
}
