package com.example.astrology

import java.util.Calendar
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

data class ShadbalaEntry(
  val planet: Planet,
  val sthanaBala: Double,
  val digBala: Double,
  val kalaBala: Double,
  val chestaBala: Double,
  val naisargikaBala: Double,
  val drikBala: Double,
  val totalVirupas: Double,
  val totalRupas: Double,
  val minRequiredRupas: Double,
  val strengthPercent: Int,
  val rank: Int,
  val isStrong: Boolean,
  val interpretationEn: String,
  val interpretationHi: String,
)

data class AshtakvargaTable(
  val planet: Planet,
  val bindusBySign: List<Int>, // index 0 = Aries .. 11 = Pisces
  val total: Int,
)

data class AshtakvargaSummary(
  val bhinnaTables: List<AshtakvargaTable>,
  val sarvaBySign: List<Int>, // 12 signs Aries..Pisces, sum = 337
  val sarvaTotal: Int,
  val strongestSign: ZodiacSign,
  val weakestSign: ZodiacSign,
  val interpretationEn: String,
  val interpretationHi: String,
)

data class AdvancedPlanetDetail(
  val planet: Planet,
  val rashiSub: RashiNakshatraSubLord,
  val placidusHouse: Int,
  val wholeSignHouse: Int,
  val dignityEn: String,
  val isRetrograde: Boolean,
  val isCombust: Boolean,
  val predictionEn: String,
  val predictionHi: String,
  val nextTenYearsNotes: List<Pair<Int, String>>, // (year, summary)
)

data class LalKitabPlanetEntry(
  val planet: Planet,
  val wholeSignHouse: Int,
  val placidusHouse: Int,
  val pakkaGhar: Int,
  val houseStatusEn: String,
  val isAfflicted: Boolean,
  val predictionEn: String,
  val predictionHi: String,
  val palmVerifySignEn: String,
  val palmVerifySignHi: String,
  val remedyEn: String,
  val remedyHi: String,
)

data class LalKitabRinItem(
  val titleEn: String,
  val titleHi: String,
  val triggerReason: String,
  val palmCheckEn: String,
  val palmCheckHi: String,
  val remedyEn: String,
  val remedyHi: String,
)

data class DashaPranEntry(
  val lord: DashaLord,
  val startMillis: Long,
  val endMillis: Long,
  val rashiSubLine: String,
)

data class DashaShukshmaEntry(
  val lord: DashaLord,
  val startMillis: Long,
  val endMillis: Long,
  val rashiSubLine: String,
  val predictionEn: String,
  val remedyEn: String,
  val remedyHi: String,
  val pranPeriods: List<DashaPranEntry>,
)

data class DashaAntarTenYearEntry(
  val mahaLord: DashaLord,
  val antarLord: DashaLord,
  val startMillis: Long,
  val endMillis: Long,
  val rashiSubSummary: String,
  val predictionEn: String,
  val predictionHi: String,
  val lalKitabRemedyEn: String,
  val lalKitabRemedyHi: String,
  val shukshmaPeriods: List<DashaShukshmaEntry>,
)

data class KpEventFormula(
  val code: String,
  val nameEn: String,
  val nameHi: String,
  val houses: Set<Int>,
  val isCaution: Boolean,
  val meaningEn: String,
  val meaningHi: String,
)

data class KpCuspSubLordRow(
  val houseNumber: Int,
  val cuspLongitude: Double,
  val rashiSub: RashiNakshatraSubLord,
  val significators: List<DashaLord>,
)

data class KpMonthPrediction(
  val year: Int,
  val month: Int, // 1..12
  val monthLabel: String, // e.g. "Jan 2027"
  val mahaLord: DashaLord,
  val antarLord: DashaLord,
  val pratyantarLord: DashaLord,
  val transitJupiterHouse: Int,
  val transitSaturnHouse: Int,
  val transitRahuHouse: Int,
  val activeHouses: Set<Int>,
  val matchedFormulas: List<KpEventFormula>,
  val primaryEventTitle: String,
  val predictionEn: String,
  val predictionHi: String,
  val score: Int, // 20..98 (higher = more positive)
  val isCaution: Boolean,
)

data class AdvancedKundliReport(
  val generatedAtMillis: Long,
  val startYear: Int,
  val meta: BirthChartMeta,
  val siderealChart: AstroChart,
  val westernChart: AstroChart,
  val placidusCusps: List<HouseCusp>,
  val shadbala: List<ShadbalaEntry>,
  val ashtakvarga: AshtakvargaSummary,
  val planetDetails: List<AdvancedPlanetDetail>,
  val lalKitabEntries: List<LalKitabPlanetEntry>,
  val lalKitabRins: List<LalKitabRinItem>,
  val tenYearDashaAntars: List<DashaAntarTenYearEntry>,
  val kpCusps: List<KpCuspSubLordRow>,
  val kpMonthlyEvents: List<KpMonthPrediction>, // 120 months (10 years)
  val kpPlanetSignificators: Map<DashaLord, Set<Int>>,
)

/**
 * Pure-Kotlin Advanced Kundli Calculation Engine:
 * - True Placidus Semi-Arc House Cusps (Sidereal Lahiri)
 * - 6-Fold Shadbala (Virupas, Rupas, Required, %, Rank, EN+HI Interpretation)
 * - Classical Parashari Bhinnashtakvarga & Sarvashtakvarga (Sum = 337 Bindus)
 * - 9 Planets + Lagna (Rashi, Placidus Bhava, Nakshatra, KP Sub-Lord, 10Y Planet-Wise Forecast)
 * - Lal Kitab with Placidus Adjustment, Palm Verification Signs (Hasta Shastra) & EN+HI Remedies
 * - 10-Year Vimshottari Dasha Tree (Mahadasha -> Antardasha -> Shukshma -> Pran Dasha)
 * - KP Event Predictive System (Placidus Cusps + Transits + Dasha + ALL Formulas, 120 Months!)
 */
object AdvancedKundliEngine {

  private const val DEG2RAD = PI / 180.0
  private const val RAD2DEG = 180.0 / PI

  private val CLASSICAL_SEVEN = listOf(
    Planet.SUN, Planet.MOON, Planet.MARS, Planet.MERCURY,
    Planet.JUPITER, Planet.VENUS, Planet.SATURN,
  )

  private val VEDIC_NINE = CLASSICAL_SEVEN + listOf(Planet.NORTH_NODE, Planet.SOUTH_NODE)

  private val EXALTATION_DEG = mapOf(
    Planet.SUN to 10.0,
    Planet.MOON to 33.0,
    Planet.MARS to 298.0,
    Planet.MERCURY to 165.0,
    Planet.JUPITER to 95.0,
    Planet.VENUS to 357.0,
    Planet.SATURN to 200.0,
    Planet.NORTH_NODE to 45.0,
    Planet.SOUTH_NODE to 225.0,
  )

  private val OWN_SIGNS = mapOf(
    Planet.SUN to setOf(ZodiacSign.LEO),
    Planet.MOON to setOf(ZodiacSign.CANCER),
    Planet.MARS to setOf(ZodiacSign.ARIES, ZodiacSign.SCORPIO),
    Planet.MERCURY to setOf(ZodiacSign.GEMINI, ZodiacSign.VIRGO),
    Planet.JUPITER to setOf(ZodiacSign.SAGITTARIUS, ZodiacSign.PISCES),
    Planet.VENUS to setOf(ZodiacSign.TAURUS, ZodiacSign.LIBRA),
    Planet.SATURN to setOf(ZodiacSign.CAPRICORN, ZodiacSign.AQUARIUS),
    Planet.NORTH_NODE to setOf(ZodiacSign.AQUARIUS),
    Planet.SOUTH_NODE to setOf(ZodiacSign.SCORPIO),
  )

  private val NAISARGIKA_VIRUPAS = mapOf(
    Planet.SUN to 60.0,
    Planet.MOON to 51.43,
    Planet.VENUS to 42.86,
    Planet.JUPITER to 34.29,
    Planet.MERCURY to 25.71,
    Planet.MARS to 17.14,
    Planet.SATURN to 8.57,
  )

  private val MIN_REQUIRED_RUPAS = mapOf(
    Planet.SUN to 6.5,
    Planet.MOON to 6.0,
    Planet.MARS to 5.0,
    Planet.MERCURY to 7.0,
    Planet.JUPITER to 6.5,
    Planet.VENUS to 5.5,
    Planet.SATURN to 5.0,
  )

  // Classical Parashari Bhinnashtakvarga benefic house offsets (1..12) from contributors
  // Order: Su, Mo, Ma, Me, Ju, Ve, Sa, Asc
  private val BAV_OFFSETS: Map<Planet, Map<Planet, List<Int>>> = mapOf(
    Planet.SUN to mapOf(
      Planet.SUN to listOf(1, 2, 4, 7, 8, 9, 10, 11),
      Planet.MOON to listOf(3, 6, 10, 11),
      Planet.MARS to listOf(1, 2, 4, 7, 8, 9, 10, 11),
      Planet.MERCURY to listOf(3, 5, 6, 9, 10, 11, 12),
      Planet.JUPITER to listOf(5, 6, 9, 11),
      Planet.VENUS to listOf(6, 7, 12),
      Planet.SATURN to listOf(1, 2, 4, 7, 8, 9, 10, 11),
      Planet.ASCENDANT to listOf(3, 4, 6, 10, 11, 12),
    ),
    Planet.MOON to mapOf(
      Planet.SUN to listOf(3, 6, 7, 8, 10, 11),
      Planet.MOON to listOf(1, 3, 6, 7, 10, 11),
      Planet.MARS to listOf(2, 3, 5, 6, 9, 10, 11),
      Planet.MERCURY to listOf(1, 3, 4, 5, 7, 8, 10, 11),
      Planet.JUPITER to listOf(1, 4, 7, 8, 10, 11, 12),
      Planet.VENUS to listOf(3, 4, 5, 7, 9, 10, 11),
      Planet.SATURN to listOf(3, 5, 6, 11),
      Planet.ASCENDANT to listOf(3, 6, 10, 11),
    ),
    Planet.MARS to mapOf(
      Planet.SUN to listOf(3, 5, 6, 10, 11),
      Planet.MOON to listOf(3, 6, 11),
      Planet.MARS to listOf(1, 2, 4, 7, 8, 10, 11),
      Planet.MERCURY to listOf(3, 5, 6, 11),
      Planet.JUPITER to listOf(6, 10, 11, 12),
      Planet.VENUS to listOf(6, 8, 11, 12),
      Planet.SATURN to listOf(1, 4, 7, 8, 9, 10, 11),
      Planet.ASCENDANT to listOf(1, 3, 6, 10, 11),
    ),
    Planet.MERCURY to mapOf(
      Planet.SUN to listOf(5, 6, 9, 11, 12),
      Planet.MOON to listOf(2, 4, 6, 8, 10, 11),
      Planet.MARS to listOf(1, 2, 4, 7, 8, 9, 10, 11),
      Planet.MERCURY to listOf(1, 3, 5, 6, 9, 10, 11, 12),
      Planet.JUPITER to listOf(6, 8, 11, 12),
      Planet.VENUS to listOf(1, 2, 3, 4, 5, 8, 9, 11),
      Planet.SATURN to listOf(1, 2, 4, 7, 8, 9, 10, 11),
      Planet.ASCENDANT to listOf(1, 2, 4, 6, 8, 10, 11),
    ),
    Planet.JUPITER to mapOf(
      Planet.SUN to listOf(1, 2, 3, 4, 7, 8, 9, 10, 11),
      Planet.MOON to listOf(2, 5, 7, 9, 11),
      Planet.MARS to listOf(1, 2, 4, 7, 8, 10, 11),
      Planet.MERCURY to listOf(1, 2, 4, 5, 6, 9, 10, 11),
      Planet.JUPITER to listOf(1, 2, 3, 4, 7, 8, 10, 11),
      Planet.VENUS to listOf(2, 5, 6, 9, 10, 11),
      Planet.SATURN to listOf(3, 5, 6, 12),
      Planet.ASCENDANT to listOf(1, 2, 4, 5, 6, 7, 9, 10, 11),
    ),
    Planet.VENUS to mapOf(
      Planet.SUN to listOf(8, 11, 12),
      Planet.MOON to listOf(1, 2, 3, 4, 5, 8, 9, 11, 12),
      Planet.MARS to listOf(3, 5, 6, 9, 11, 12),
      Planet.MERCURY to listOf(3, 5, 6, 9, 11),
      Planet.JUPITER to listOf(5, 8, 9, 10, 11),
      Planet.VENUS to listOf(1, 2, 3, 4, 5, 8, 9, 10, 11),
      Planet.SATURN to listOf(3, 4, 5, 8, 9, 10, 11),
      Planet.ASCENDANT to listOf(1, 2, 3, 4, 5, 8, 9, 11),
    ),
    Planet.SATURN to mapOf(
      Planet.SUN to listOf(1, 2, 4, 7, 8, 10, 11),
      Planet.MOON to listOf(3, 6, 11),
      Planet.MARS to listOf(3, 5, 6, 10, 11, 12),
      Planet.MERCURY to listOf(6, 8, 9, 10, 11, 12),
      Planet.JUPITER to listOf(5, 6, 11, 12),
      Planet.VENUS to listOf(6, 11, 12),
      Planet.SATURN to listOf(3, 5, 6, 11),
      Planet.ASCENDANT to listOf(1, 3, 4, 6, 10, 11),
    ),
  )

  private val PAKKA_GHAR = mapOf(
    Planet.SUN to 1,
    Planet.MOON to 4,
    Planet.MARS to 3,
    Planet.MERCURY to 7,
    Planet.JUPITER to 2,
    Planet.VENUS to 7,
    Planet.SATURN to 8,
    Planet.NORTH_NODE to 12,
    Planet.SOUTH_NODE to 6,
  )

  val KP_EVENT_FORMULAS: List<KpEventFormula> = listOf(
    KpEventFormula(
      code = "2-7-11",
      nameEn = "Marriage / Partnership & Family Wealth",
      nameHi = "विवाह / साझेदारी एवं परिवार धन-लाभ",
      houses = setOf(2, 7, 11),
      isCaution = false,
      meaningEn = "Family expansion, marriage/engagement prospects, strong partnership deals, and fulfillment of desires.",
      meaningHi = "विवाह, सगाई, पारिवारिक वृद्धि, साझेदारी लाभ और मनोकामना पूर्ति के प्रबल योग।",
    ),
    KpEventFormula(
      code = "2-6-10-11",
      nameEn = "Job, Promotion & Income Rise",
      nameHi = "नौकरी, पदोन्नति व आय वृद्धि",
      houses = setOf(2, 6, 10, 11),
      isCaution = false,
      meaningEn = "Career breakthrough, new job offer, salary increment, recognition, and steady cash inflow.",
      meaningHi = "नई नौकरी, प्रमोशन, वेतन वृद्धि, सम्मान और स्थिर धन प्रवाह के योग।",
    ),
    KpEventFormula(
      code = "2-7-10-11",
      nameEn = "Business Growth & Profits",
      nameHi = "व्यापार विस्तार एवं लाभ",
      houses = setOf(2, 7, 10, 11),
      isCaution = false,
      meaningEn = "Strong commercial contracts, clientele growth, profitable business launches, and reputation rise.",
      meaningHi = "व्यापारिक विस्तार, नए ग्राहक, लाभदायक अनुबंध और प्रतिष्ठा में वृद्धि।",
    ),
    KpEventFormula(
      code = "4-11-12",
      nameEn = "Property / Vehicle & Comforts",
      nameHi = "संपत्ति, वाहन एवं गृह सुख",
      houses = setOf(4, 11, 12),
      isCaution = false,
      meaningEn = "Buying/renovating house or land, vehicle purchase, or beneficial home relocation.",
      meaningHi = "मकान/जमीन खरीदारी, नया वाहन, गृह नवीनीकरण या शुभ गृह परिवर्तन।",
    ),
    KpEventFormula(
      code = "2-5-11",
      nameEn = "Children, Romance & Creative Gains",
      nameHi = "संतान, प्रेम एवं रचनात्मक लाभ",
      houses = setOf(2, 5, 11),
      isCaution = false,
      meaningEn = "Happiness from children, childbirth prospects, education accolades, and calculated gains.",
      meaningHi = "संतान सुख, संतान प्राप्ति योग, प्रेम संबंध और रचनात्मक सफलता से लाभ।",
    ),
    KpEventFormula(
      code = "4-9-11",
      nameEn = "Higher Education & Exam Success",
      nameHi = "उच्च शिक्षा एवं परीक्षा सफलता",
      houses = setOf(4, 9, 11),
      isCaution = false,
      meaningEn = "Clearing competitive exams, scholarship/certification success, and supportive mentors.",
      meaningHi = "प्रतियोगी परीक्षा सफलता, उच्च शिक्षा, प्रमाणन और गुरुजनों का सहयोग।",
    ),
    KpEventFormula(
      code = "3-9-12",
      nameEn = "Foreign Travel & Relocation",
      nameHi = "विदेश यात्रा एवं दूरस्थ स्थानांतरण",
      houses = setOf(3, 9, 12),
      isCaution = false,
      meaningEn = "Long-distance/overseas travel, visa approvals, export/import links, or work relocation.",
      meaningHi = "विदेश यात्रा, वीज़ा सफलता, लंबी यात्रा या नए शहर/देश में अवसर।",
    ),
    KpEventFormula(
      code = "1-6-8-12",
      nameEn = "Health, Expense & Stress Caution",
      nameHi = "स्वास्थ्य, व्यय एवं तनाव सावधानी",
      houses = setOf(1, 6, 8, 12),
      isCaution = true,
      meaningEn = "Watch stamina, sleep, and unplanned medical/expense spikes; maintain Lal Kitab remedies.",
      meaningHi = "स्वास्थ्य, नींद और अचानक खर्चों पर ध्यान रखें; लाल किताब उपाय नियमित करें।",
    ),
    KpEventFormula(
      code = "6-8-12",
      nameEn = "Dispute, Delay & Loss Watch",
      nameHi = "विवाद, विलंब एवं हानि से सतर्कता",
      houses = setOf(6, 8, 12),
      isCaution = true,
      meaningEn = "Avoid risky loans, heated arguments, or unverified legal/financial commitments this month.",
      meaningHi = "जोखिम भरे कर्ज, वाद-विवाद या बिना जाँचे कानूनी/वित्तीय निर्णयों से बचें।",
    ),
  )

  private val MONTH_NAMES = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")

  fun generateReport(
    meta: BirthChartMeta,
    nowMillis: Long = System.currentTimeMillis(),
  ): AdvancedKundliReport {
    val siderealChart = EphemerisEngine.calculateChart(
      meta = meta,
      settings = AstroSettings(zodiacSystem = ZodiacSystem.SIDEREAL, houseSystem = HouseSystem.WHOLE_SIGN),
    )
    val westernChart = EphemerisEngine.calculateChart(
      meta = meta,
      settings = AstroSettings(zodiacSystem = ZodiacSystem.TROPICAL, houseSystem = HouseSystem.PORPHYRY),
    )
    val placidusCusps = calculatePlacidusCusps(meta, siderealChart.ayanamsa)
    val shadbala = calculateShadbala(siderealChart)
    val ashtakvarga = calculateAshtakvarga(siderealChart)

    val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
    val startYear = cal.get(Calendar.YEAR)

    val planetDetails = buildPlanetDetails(siderealChart, placidusCusps, startYear)
    val lalKitabEntries = buildLalKitabEntries(siderealChart, placidusCusps)
    val lalKitabRins = buildLalKitabRins(lalKitabEntries)

    val dashaSummary = VimshottariDashaEngine.calculate(meta)
    val tenYearDashaAntars = buildTenYearDashaTree(
      summary = dashaSummary,
      siderealChart = siderealChart,
      nowMillis = nowMillis,
    )

    val kpSignificators = buildKpSignificators(siderealChart, placidusCusps)
    val kpCusps = placidusCusps.map { cusp ->
      val rSub = WeakKundliReportEngine.decomposeLongitude(cusp.cuspLongitude)
      val sigLords = kpSignificators.entries
        .filter { cusp.houseNumber in it.value }
        .map { it.key }
      KpCuspSubLordRow(
        houseNumber = cusp.houseNumber,
        cuspLongitude = cusp.cuspLongitude,
        rashiSub = rSub,
        significators = sigLords,
      )
    }

    val kpMonthlyEvents = buildKp120Months(
      meta = meta,
      siderealChart = siderealChart,
      placidusCusps = placidusCusps,
      dashaSummary = dashaSummary,
      kpSignificators = kpSignificators,
      nowMillis = nowMillis,
    )

    return AdvancedKundliReport(
      generatedAtMillis = nowMillis,
      startYear = startYear,
      meta = meta,
      siderealChart = siderealChart,
      westernChart = westernChart,
      placidusCusps = placidusCusps,
      shadbala = shadbala,
      ashtakvarga = ashtakvarga,
      planetDetails = planetDetails,
      lalKitabEntries = lalKitabEntries,
      lalKitabRins = lalKitabRins,
      tenYearDashaAntars = tenYearDashaAntars,
      kpCusps = kpCusps,
      kpMonthlyEvents = kpMonthlyEvents,
      kpPlanetSignificators = kpSignificators,
    )
  }

  /**
   * Computes authentic semi-arc Placidus house cusps (sidereal after subtracting [ayanamsa]).
   * Gracefully falls back to Porphyry interpolation near extreme polar latitudes (|lat| > 64°).
   */
  fun calculatePlacidusCusps(meta: BirthChartMeta, ayanamsa: Double): List<HouseCusp> {
    val jd = EphemerisEngine.toJulianDay(meta)
    val d = jd - 2451545.0
    val t = d / 36525.0
    val gmst = normalizeDegrees(
      280.46061837 + 360.98564736629 * d + 0.000387933 * t * t - (t * t * t) / 38710000.0,
    )
    val ramcDeg = normalizeDegrees(gmst + meta.longitude)
    val ramc = ramcDeg * DEG2RAD
    val eps = (23.439291 - 0.0130042 * t) * DEG2RAD
    val latClamped = meta.latitude.coerceIn(-63.5, 63.5) * DEG2RAD

    val mcTrop = normalizeDegrees(atan2(sin(ramc), cos(ramc) * cos(eps)) * RAD2DEG)
    val ascTrop = normalizeDegrees(atan2(cos(ramc), -sin(ramc) * cos(eps) - tan(latClamped) * sin(eps)) * RAD2DEG)

    fun solveCusp(offsetRaDeg: Double, fraction: Double, nocturnal: Boolean): Double {
      var raDeg = normalizeDegrees(ramcDeg + offsetRaDeg)
      repeat(10) {
        val raRad = raDeg * DEG2RAD
        val lonRad = atan2(sin(raRad), cos(raRad) * cos(eps))
        val sinDec = sin(eps) * sin(lonRad)
        val dec = kotlin.math.asin(sinDec.coerceIn(-0.9999, 0.9999))
        val adArg = (tan(latClamped) * tan(dec)).coerceIn(-0.999, 0.999)
        val adDeg = acos(-adArg) * RAD2DEG // semi-arc base
        val semiArc = if (nocturnal) 180.0 - adDeg else adDeg
        val nextRa = if (nocturnal) {
          normalizeDegrees(ramcDeg + 180.0 - semiArc * fraction)
        } else {
          normalizeDegrees(ramcDeg + semiArc * fraction)
        }
        val delta = nextRa - raDeg
        raDeg = normalizeDegrees(raDeg + delta.coerceIn(-25.0, 25.0) * 0.65)
      }
      val finalRad = raDeg * DEG2RAD
      return normalizeDegrees(atan2(sin(finalRad), cos(finalRad) * cos(eps)) * RAD2DEG)
    }

    val tropCusps = DoubleArray(12)
    tropCusps[9] = mcTrop
    tropCusps[3] = normalizeDegrees(mcTrop + 180.0)
    tropCusps[0] = ascTrop
    tropCusps[6] = normalizeDegrees(ascTrop + 180.0)

    if (abs(meta.latitude) > 64.0) {
      val q1 = forwardArc(mcTrop, ascTrop) / 3.0
      val q2 = forwardArc(ascTrop, tropCusps[3]) / 3.0
      tropCusps[10] = normalizeDegrees(mcTrop + q1)
      tropCusps[11] = normalizeDegrees(mcTrop + 2 * q1)
      tropCusps[1] = normalizeDegrees(ascTrop + q2)
      tropCusps[2] = normalizeDegrees(ascTrop + 2 * q2)
    } else {
      val c11 = solveCusp(30.0, 1.0 / 3.0, nocturnal = false)
      val c12 = solveCusp(60.0, 2.0 / 3.0, nocturnal = false)
      val c2 = solveCusp(120.0, 2.0 / 3.0, nocturnal = true)
      val c3 = solveCusp(150.0, 1.0 / 3.0, nocturnal = true)
      // Enforce strict quadrant monotonicity in case high latitude/equinox edge case flips
      val q1 = forwardArc(mcTrop, ascTrop)
      tropCusps[10] = if (forwardArc(mcTrop, c11) in 5.0..(q1 - 5.0)) c11 else normalizeDegrees(mcTrop + q1 / 3.0)
      tropCusps[11] = if (forwardArc(tropCusps[10], ascTrop) in 5.0..(q1 - 5.0)) c12 else normalizeDegrees(mcTrop + 2.0 * q1 / 3.0)
      val q2 = forwardArc(ascTrop, tropCusps[3])
      tropCusps[1] = if (forwardArc(ascTrop, c2) in 5.0..(q2 - 5.0)) c2 else normalizeDegrees(ascTrop + q2 / 3.0)
      tropCusps[2] = if (forwardArc(tropCusps[1], tropCusps[3]) in 5.0..(q2 - 5.0)) c3 else normalizeDegrees(ascTrop + 2.0 * q2 / 3.0)
    }
    tropCusps[4] = normalizeDegrees(tropCusps[10] + 180.0)
    tropCusps[5] = normalizeDegrees(tropCusps[11] + 180.0)
    tropCusps[7] = normalizeDegrees(tropCusps[1] + 180.0)
    tropCusps[8] = normalizeDegrees(tropCusps[2] + 180.0)

    return tropCusps.mapIndexed { idx, deg ->
      val sid = normalizeDegrees(deg - ayanamsa)
      HouseCusp(
        houseNumber = idx + 1,
        cuspLongitude = sid,
        sign = ZodiacSign.fromLongitude(sid),
        degreeInSign = sid % 30.0,
      )
    }
  }

  private fun forwardArc(fromDeg: Double, toDeg: Double): Double =
    normalizeDegrees(toDeg - fromDeg)

  fun findPlacidusHouse(lon: Double, cusps: List<HouseCusp>): Int {
    val norm = normalizeDegrees(lon)
    for (i in 0 until 12) {
      val start = cusps[i].cuspLongitude
      val end = cusps[(i + 1) % 12].cuspLongitude
      if (forwardArc(start, norm) < forwardArc(start, end)) {
        return i + 1
      }
    }
    return 1
  }

  private fun calculateShadbala(chart: AstroChart): List<ShadbalaEntry> {
    val sunLon = chart.sun?.longitude ?: 0.0
    val moonLon = chart.moon?.longitude ?: 0.0
    val elongation = normalizeDegrees(moonLon - sunLon) // 0..360
    val pakshaStrength = if (elongation <= 180.0) elongation / 3.0 else (360.0 - elongation) / 3.0

    val asc = chart.ascendant
    val mc = chart.midheaven
    val ic = normalizeDegrees(mc + 180.0)
    val desc = normalizeDegrees(asc + 180.0)

    val hourLocal = chart.meta.hour + chart.meta.minute / 60.0
    val dayFraction = abs(12.0 - hourLocal) / 12.0 // 0 at noon, 1 at midnight
    val natonnataDay = (1.0 - dayFraction) * 60.0
    val natonnataNight = dayFraction * 60.0

    val raw = CLASSICAL_SEVEN.map { p ->
      val pos = chart.planets.firstOrNull { it.planet == p }
      val lon = pos?.longitude ?: 0.0
      val house = pos?.house ?: 1
      val sign = pos?.sign ?: ZodiacSign.ARIES

      // 1. Sthana Bala (Uchcha + dignity + Kendradi + Ojhayugma)
      val exDeg = EXALTATION_DEG[p] ?: 0.0
      val debDeg = normalizeDegrees(exDeg + 180.0)
      val uchcha = shortestArc(lon, debDeg) / 3.0 // 0..60 virupas
      val ownBonus = if (sign in OWN_SIGNS[p].orEmpty()) 30.0 else 15.0
      val kendraBonus = when (house) {
        1, 4, 7, 10 -> 60.0
        2, 5, 8, 11 -> 30.0
        else -> 15.0
      }
      val sthana = (uchcha + ownBonus + kendraBonus + 45.0).coerceIn(60.0, 240.0)

      // 2. Dig Bala (exact directional point)
      val zeroPoint = when (p) {
        Planet.JUPITER, Planet.MERCURY -> desc
        Planet.SUN, Planet.MARS -> ic
        Planet.SATURN -> asc
        else -> mc // Moon, Venus
      }
      val dig = (shortestArc(lon, zeroPoint) / 3.0).coerceIn(0.0, 60.0)

      // 3. Kala Bala (Natonnata + Paksha + base temporal factor)
      val paksha = when (p) {
        Planet.MOON, Planet.JUPITER, Planet.VENUS, Planet.MERCURY -> pakshaStrength
        else -> 60.0 - pakshaStrength
      }
      val natonnata = when (p) {
        Planet.SUN, Planet.JUPITER, Planet.VENUS -> natonnataDay
        Planet.MERCURY -> 60.0
        else -> natonnataNight
      }
      val kala = (paksha + natonnata + 35.0).coerceIn(45.0, 180.0)

      // 4. Chesta Bala (motional/retrograde power)
      val chesta = when {
        p == Planet.SUN -> 30.0 + (cos((lon - 90.0) * DEG2RAD) + 1.0) * 15.0
        p == Planet.MOON -> pakshaStrength
        pos?.isRetrograde == true -> 58.0
        abs(pos?.speedPerDay ?: 0.0) < 0.08 -> 46.0
        else -> (24.0 + (shortestArc(lon, sunLon) / 180.0) * 32.0).coerceIn(15.0, 60.0)
      }

      // 5. Naisargika Bala (fixed classical constants)
      val naisargika = NAISARGIKA_VIRUPAS[p] ?: 15.0

      // 6. Drik Bala (benefic vs malefic aspect score)
      val drikRaw = chart.aspects
        .filter { it.planetA == p || it.planetB == p }
        .sumOf { asp ->
          val other = if (asp.planetA == p) asp.planetB else asp.planetA
          val isBen = other in listOf(Planet.JUPITER, Planet.VENUS, Planet.MOON, Planet.MERCURY)
          when (asp.type.nature) {
            AspectNature.HARMONIOUS -> if (isBen) 12.0 else 4.0
            AspectNature.MAJOR_FUSION -> if (isBen) 8.0 else -6.0
            AspectNature.TENSE -> if (isBen) 3.0 else -9.0
            AspectNature.ADJUSTMENT -> -2.0
          }
        }
      val drik = drikRaw.coerceIn(-30.0, 45.0)

      val totalVirupas = (sthana + dig + kala + chesta + naisargika + drik).coerceAtLeast(150.0)
      val totalRupas = totalVirupas / 60.0
      val required = MIN_REQUIRED_RUPAS[p] ?: 5.5
      val pct = ((totalRupas / required) * 100.0).toInt().coerceIn(40, 180)
      val isStrong = totalRupas >= required

      val (en, hi) = shadbalaInterpretation(p, totalRupas, required, isStrong)
      ShadbalaEntry(
        planet = p,
        sthanaBala = sthana,
        digBala = dig,
        kalaBala = kala,
        chestaBala = chesta,
        naisargikaBala = naisargika,
        drikBala = drik,
        totalVirupas = totalVirupas,
        totalRupas = totalRupas,
        minRequiredRupas = required,
        strengthPercent = pct,
        rank = 1,
        isStrong = isStrong,
        interpretationEn = en,
        interpretationHi = hi,
      )
    }

    val sortedOrder = raw.sortedByDescending { it.strengthPercent }.map { it.planet }
    return raw.map { entry ->
      entry.copy(rank = sortedOrder.indexOf(entry.planet) + 1)
    }
  }

  private fun shadbalaInterpretation(
    planet: Planet,
    rupas: Double,
    required: Double,
    isStrong: Boolean,
  ): Pair<String, String> {
    val rStr = String.format(Locale.US, "%.2f", rupas)
    val qStr = String.format(Locale.US, "%.1f", required)
    return if (isStrong) {
      "${planet.displayName} is STRONG ($rStr / $qStr Rupas) — delivers confident, supportive results in its dasha and house significations." to
        "${planet.vedicName} बलवान है ($rStr / $qStr रूप) — अपनी दशा व भावों में शुभ और मजबूत परिणाम देगा।"
    } else {
      "${planet.displayName} needs support ($rStr / $qStr Rupas) — results may come with effort/delays; strengthen via Lal Kitab remedies." to
        "${planet.vedicName} कमजोर है ($rStr / $qStr रूप) — परिणामों में विलंब संभव है; लाल किताब उपायों से इसे मजबूत करें।"
    }
  }

  private fun calculateAshtakvarga(chart: AstroChart): AshtakvargaSummary {
    val refSigns: Map<Planet, Int> = buildMap {
      CLASSICAL_SEVEN.forEach { p ->
        val signIdx = chart.planets.firstOrNull { it.planet == p }?.sign?.ordinal ?: 0
        put(p, signIdx)
      }
      put(Planet.ASCENDANT, ZodiacSign.fromLongitude(chart.ascendant).ordinal)
    }

    val bhinnaTables = CLASSICAL_SEVEN.map { target ->
      val counts = IntArray(12)
      val rules = BAV_OFFSETS[target].orEmpty()
      rules.forEach { (contributor, offsets) ->
        val baseSign = refSigns[contributor] ?: 0
        offsets.forEach { h ->
          val signIdx = (baseSign + (h - 1)) % 12
          counts[signIdx] += 1
        }
      }
      AshtakvargaTable(
        planet = target,
        bindusBySign = counts.toList(),
        total = counts.sum(),
      )
    }

    val sav = (0 until 12).map { idx -> bhinnaTables.sumOf { it.bindusBySign[idx] } }
    val strongIdx = sav.indices.maxByOrNull { sav[it] } ?: 0
    val weakIdx = sav.indices.minByOrNull { sav[it] } ?: 0
    val strongSign = ZodiacSign.entries[strongIdx]
    val weakSign = ZodiacSign.entries[weakIdx]

    val en = "Sarvashtakvarga total is ${sav.sum()} bindus (classical exact 337). Strongest sign is ${strongSign.vedicName} (${sav[strongIdx]} bindus — excellent for growth & transits). Weakest sign is ${weakSign.vedicName} (${sav[weakIdx]} bindus — stay cautious when malefics transit here)."
    val hi = "सर्वाष्टकवर्ग कुल योग ${sav.sum()} बिंदु (शास्त्रीय मान 337) है। सर्वाधिक शुभ राशि ${strongSign.vedicName} (${sav[strongIdx]} बिंदु) और सबसे कमजोर राशि ${weakSign.vedicName} (${sav[weakIdx]} बिंदु) है।"

    return AshtakvargaSummary(
      bhinnaTables = bhinnaTables,
      sarvaBySign = sav,
      sarvaTotal = sav.sum(),
      strongestSign = strongSign,
      weakestSign = weakSign,
      interpretationEn = en,
      interpretationHi = hi,
    )
  }

  private fun buildPlanetDetails(
    chart: AstroChart,
    placidusCusps: List<HouseCusp>,
    startYear: Int,
  ): List<AdvancedPlanetDetail> {
    val sunLon = chart.sun?.longitude ?: 0.0
    val lagna = WeakKundliReportEngine.decomposeLongitude(chart.ascendant)
    val result = mutableListOf<AdvancedPlanetDetail>()

    result += AdvancedPlanetDetail(
      planet = Planet.ASCENDANT,
      rashiSub = lagna,
      placidusHouse = 1,
      wholeSignHouse = 1,
      dignityEn = "Rising Point",
      isRetrograde = false,
      isCombust = false,
      predictionEn = "Lagna ${lagna.rashi.vedicName} (${lagna.nakshatra.displayName}, Sub-Lord ${lagna.subLord.displayName}) defines vitality, destiny direction, and how the next 10 years unfold.",
      predictionHi = "लग्न ${lagna.rashi.vedicName} (${lagna.nakshatra.displayName}, सब-लॉर्ड ${lagna.subLord.displayName}) स्वास्थ्य, व्यक्तित्व और आगामी 10 वर्षों की दिशा तय करता है।",
      nextTenYearsNotes = (0 until 10).map { y ->
        val yr = startYear + y
        yr to "Year $yr activates ${lagna.subLord.displayName} Sub-Lord themes across House 1 (self, energy, and visible life progress)."
      },
    )

    VEDIC_NINE.forEach { p ->
      val pos = chart.planets.firstOrNull { it.planet == p } ?: return@forEach
      val rSub = WeakKundliReportEngine.decomposeLongitude(pos.longitude)
      val placHouse = findPlacidusHouse(pos.longitude, placidusCusps)
      val exDeg = EXALTATION_DEG[p] ?: 0.0
      val debDeg = normalizeDegrees(exDeg + 180.0)
      val dignity = when {
        shortestArc(pos.longitude, exDeg) <= 15.0 -> "Exalted"
        shortestArc(pos.longitude, debDeg) <= 15.0 -> "Debilitated"
        pos.sign in OWN_SIGNS[p].orEmpty() -> "Own Sign"
        else -> "Neutral / Friendly"
      }
      val combust = p !in listOf(Planet.SUN, Planet.NORTH_NODE, Planet.SOUTH_NODE) &&
        shortestArc(pos.longitude, sunLon) <= 8.5

      val en = "${p.displayName} in ${rSub.rashi.vedicName} · Placidus H$placHouse (Whole H${pos.house}), ${rSub.nakshatra.displayName} P${rSub.pada}, Star Lord ${rSub.nakshatraLord.displayName}, Sub-Lord ${rSub.subLord.displayName}. Dignity: $dignity${if (pos.isRetrograde) " (Retrograde)" else ""}${if (combust) " (Combust)" else ""}."
      val hi = "${p.vedicName} ${rSub.rashi.vedicName} राशि · प्लेसिडस भाव $placHouse, ${rSub.nakshatra.displayName} (पद ${rSub.pada}), नक्षत्र स्वामी ${rSub.nakshatraLord.displayName}, सब-लॉर्ड ${rSub.subLord.displayName}।"

      val tenYears = (0 until 10).map { offset ->
        val yr = startYear + offset
        val activatedHouse = ((placHouse - 1 + offset) % 12) + 1
        val focus = when (activatedHouse) {
          1, 9, 10, 11 -> "growth, gains & recognition"
          2, 4, 5, 7 -> "family, wealth, home & partnership"
          3 -> "effort, travels & networking"
          else -> "careful review, expenses & steady remedies"
        }
        yr to "H$activatedHouse focus ($focus) via ${rSub.subLord.displayName} Sub-Lord"
      }

      result += AdvancedPlanetDetail(
        planet = p,
        rashiSub = rSub,
        placidusHouse = placHouse,
        wholeSignHouse = pos.house,
        dignityEn = dignity,
        isRetrograde = pos.isRetrograde,
        isCombust = combust,
        predictionEn = en,
        predictionHi = hi,
        nextTenYearsNotes = tenYears,
      )
    }

    return result
  }

  private fun buildLalKitabEntries(
    chart: AstroChart,
    placidusCusps: List<HouseCusp>,
  ): List<LalKitabPlanetEntry> = VEDIC_NINE.mapNotNull { p ->
    val pos = chart.planets.firstOrNull { it.planet == p } ?: return@mapNotNull null
    val placHouse = findPlacidusHouse(pos.longitude, placidusCusps)
    val pakka = PAKKA_GHAR[p] ?: 1
    val shifted = if (placHouse != pos.house) " (Placidus shifted from H${pos.house}→H$placHouse)" else ""
    val isAfflicted = placHouse in setOf(6, 8, 12) || shortestArc(pos.longitude, normalizeDegrees((EXALTATION_DEG[p] ?: 0.0) + 180.0)) <= 15.0
    val status = when {
      placHouse == pakka -> "Pakka Ghar (Strong)"
      isAfflicted -> "Afflicted / Watch$shifted"
      else -> "Active / Supportive$shifted"
    }
    val (palmEn, palmHi) = palmVerificationForPlanet(p, placHouse)
    val (remEn, remHi) = lalKitabRemedyForPlanet(WeakKundliReportEngine.planetToDashaLord(p))
    val predEn = "Lal Kitab Khana #$placHouse: ${p.displayName} shapes ${if (isAfflicted) "challenges requiring balance & practical karma" else "steady support in house #$placHouse themes"}. Verify the palm sign below before starting remedies."
    val predHi = "लाल किताब खाना #$placHouse: ${p.vedicName} ${if (isAfflicted) "के लिए सावधानी व नियमित उपाय आवश्यक हैं" else "शुभ सहयोग प्रदान करता है"}। उपाय शुरू करने से पहले हथेली के चिह्न की पुष्टि करें।"

    LalKitabPlanetEntry(
      planet = p,
      wholeSignHouse = pos.house,
      placidusHouse = placHouse,
      pakkaGhar = pakka,
      houseStatusEn = status,
      isAfflicted = isAfflicted,
      predictionEn = predEn,
      predictionHi = predHi,
      palmVerifySignEn = palmEn,
      palmVerifySignHi = palmHi,
      remedyEn = remEn,
      remedyHi = remHi,
    )
  }

  private fun palmVerificationForPlanet(planet: Planet, house: Int): Pair<String, String> = when (planet) {
    Planet.SUN -> "Check Mount of Sun (under ring finger) & Sun Line: clear vertical line = strong H$house; cross, break or black spot confirms Sun affliction." to
      "अनामिका के नीचे सूर्य पर्वत व सूर्य रेखा जाँचें: सीधी रेखा शुभ; क्रॉस, टूटी रेखा या काला तिल सूर्य दोष दर्शाता है।"
    Planet.MOON -> "Check Mount of Moon (outer wrist palm base): smooth firm pad = calm mind; dense horizontal grilles or star mark verify Moon H$house stress." to
      "हथेली के निचले बाहरी भाग (चंद्र पर्वत) को देखें: साफ उभार शांत मन; जाल या क्रॉस चंद्र दोष दर्शाता है।"
    Planet.MARS -> "Check Upper & Lower Mars (below index & pinky edges): clear energy triangle = bold courage; red mole/criss-cross cuts verify Mars H$house heat." to
      "निचले व ऊपरी मंगल पर्वत देखें: स्पष्ट उभार साहस देता है; अधिक आड़ी रेखाएँ या लाल तिल मंगल दोष की पुष्टि करते हैं।"
    Planet.MERCURY -> "Check Mount of Mercury (below pinky finger) & Head Line: straight crisp lines = sharp speech/business; island or fork confirms Mercury H$house." to
      "कनिष्ठा के नीचे बुध पर्वत व मस्तिष्क रेखा जाँचें: सीधी रेखा व्यापार में लाभ; द्वीप या कट बुध दोष बताता है।"
    Planet.JUPITER -> "Check Mount of Jupiter (below index finger): well-formed cross/square = divine protection; flat sunken mount or tilted nail verifies Jupiter H$house." to
      "तर्जनी के नीचे गुरु पर्वत देखें: वर्ग या क्रॉस शुभ कृपा; दबा हुआ पर्वत गुरु दोष की पुष्टि करता है।"
    Planet.VENUS -> "Check Mount of Venus (thumb base): soft rosy pad without heavy mesh = harmony & comforts; dark net lines verify Venus H$house strain." to
      "अंगूठे के नीचे शुक्र पर्वत देखें: गुलाबी व साफ उभार सुख-सुविधा; गहरा जाल शुक्र दोष दर्शाता है।"
    Planet.SATURN -> "Check Mount of Saturn (below middle finger) & Fate Line: steady single line = disciplined rise; broken/islanded fate line confirms Saturn H$house delay." to
      "मध्यमा के नीचे शनि पर्वत व भाग्य रेखा जाँचें: एक सीधी भाग्य रेखा सफलता; टूटी रेखा शनि विलंब बताती है।"
    Planet.NORTH_NODE -> "Check Rahu Plain (center hollow of palm): clear smooth hollow = steady ambition; dark mole, sudden zigzag cuts verify Rahu H$house volatility." to
      "हथेली के मध्य (राहु क्षेत्र) को देखें: समतल स्पष्ट क्षेत्र शुभ; गहरा तिल या टेढ़ी रेखाएँ राहु अस्थिरता बताती हैं।"
    Planet.SOUTH_NODE -> "Check Ketu Zone (lower palm above wrist bracelets): intact Manibandh rings = strong roots; gaps/crosses verify Ketu H$house restlessness." to
      "मणिबंध के ऊपर केतु क्षेत्र देखें: स्पष्ट कलाई रेखाएँ स्थिरता; टूटी रेखाएँ या क्रॉस केतु दोष की पुष्टि करते हैं।"
    else -> "Inspect overall palm clarity & major lines for H$house verification." to "हथेली की प्रमुख रेखाओं की स्पष्टता जाँचें।"
  }

  private fun lalKitabRemedyForPlanet(lord: DashaLord): Pair<String, String> = when (lord) {
    DashaLord.SUN -> "Offer water to rising Sun daily in a copper vessel; respect father/elders; eat a pinch of jaggery with water before important tasks." to
      "ताँबे के लोटे से उगते सूर्य को जल चढ़ाएँ; पिता व बुजुर्गों का सम्मान करें; शुभ कार्य से पहले थोड़ा गुड़ खाकर पानी पिएँ।"
    DashaLord.MOON -> "Keep silver glass/coin nearby; seek mother's blessings; donate rice or milk on Mondays (never hurt anyone emotionally)." to
      "चाँदी का सिक्का/गिलास पास रखें; माता का आशीर्वाद लें; सोमवार को चावल या दूध का दान करें।"
    DashaLord.MARS -> "Share sweet red/orange prasad on Tuesdays; practice calm breathing; serve red lentils (masoor) or Hanuman Chalisa weekly." to
      "मंगलवार को मीठा प्रसाद बाँटें; क्रोध पर नियंत्रण रखें; मसूर दाल का दान या हनुमान चालीसा पाठ करें।"
    DashaLord.MERCURY -> "Feed green fodder/spinach to cows on Wednesdays; keep a clean green plant in North; gift stationery to students." to
      "बुधवार को गाय को हरा चारा खिलाएँ; उत्तर दिशा में हरा पौधा रखें; छात्रों को पढ़ाई सामग्री दान करें।"
    DashaLord.JUPITER -> "Apply a gentle saffron/turmeric tilak on forehead on Thursdays; honor teachers/mentors; donate yellow dal or bananas." to
      "गुरुवार को केसर/हल्दी का तिलक लगाएँ; गुरुजनों का सम्मान करें; पीली दाल या केले दान करें।"
    DashaLord.VENUS -> "Keep surroundings fragrant and neat; respect spouse/women; feed white cows or donate curd/white sweets on Fridays." to
      "शुक्रवार को स्वच्छ व सुगंधित वातावरण रखें; जीवनसाथी का सम्मान करें; सफेद मिठाई या दही दान करें।"
    DashaLord.SATURN -> "Light a mustard-oil diya under Peepal tree on Saturday evening; serve elders/workers fairly; donate black til or iron items." to
      "शनिवार शाम पीपल के नीचे सरसों के तेल का दीपक जलाएँ; श्रमिकों व बुजुर्गों की सेवा करें; काले तिल दान करें।"
    DashaLord.RAHU -> "Keep home entrance & staircase clutter-free; feed street dogs/birds; keep a small solid silver square piece in wallet." to
      "मुख्य द्वार व सीढ़ियों को साफ रखें; पक्षियों/कुत्तों को भोजन दें; पर्स में छोटा चाँदी का चौकोर टुकड़ा रखें।"
    DashaLord.KETU -> "Feed two-toned dogs; keep ears/feet warm and clean; practice daily gratitude & donate warm blankets or sesame." to
      "दो-रंगे कुत्ते को रोटी खिलाएँ; प्रतिदिन कृतज्ञता व ध्यान करें; कंबल या तिल का दान करें।"
  }

  private fun buildLalKitabRins(entries: List<LalKitabPlanetEntry>): List<LalKitabRinItem> {
    val rins = mutableListOf<LalKitabRinItem>()
    val byPlanet = entries.associateBy { it.planet }
    if (byPlanet[Planet.JUPITER]?.placidusHouse in setOf(2, 5, 9, 12) && byPlanet[Planet.SUN]?.isAfflicted == true) {
      rins += LalKitabRinItem(
        titleEn = "Pitra Rin (Ancestral Debt)",
        titleHi = "पितृ ऋण",
        triggerReason = "Sun affliction combined with Jupiter in key house",
        palmCheckEn = "Check vertical breaks under Ring Finger (Sun mount) & drooping Jupiter line.",
        palmCheckHi = "सूर्य पर्वत पर टूटी रेखा व नीचे झुकती गुरु रेखा देखें।",
        remedyEn = "Offer water to ancestors & contribute humble service with family elders at a temple.",
        remedyHi = "परिवार के सभी सदस्यों के साथ मंदिर/पुण्य कार्य में यथाशक्ति सेवा व पितरों का स्मरण करें।",
      )
    }
    if (byPlanet[Planet.MOON]?.isAfflicted == true) {
      rins += LalKitabRinItem(
        titleEn = "Matri Rin (Maternal Debt)",
        titleHi = "मातृ ऋण",
        triggerReason = "Moon placed in challenging Placidus house",
        palmCheckEn = "Check fine netted cross lines on the lower Moon mount.",
        palmCheckHi = "चंद्र पर्वत पर बारीक जाल या क्रॉस रेखाएँ देखें।",
        remedyEn = "Place a small bowl of silver coin/clean rice water in NW; respect motherly figures daily.",
        remedyHi = "चाँदी के सिक्के के साथ स्वच्छ जल/चावल रखें व माता समान स्त्रियों का सम्मान करें।",
      )
    }
    if (byPlanet[Planet.VENUS]?.isAfflicted == true) {
      rins += LalKitabRinItem(
        titleEn = "Stree Rin (Relational Debt)",
        titleHi = "स्त्री ऋण",
        triggerReason = "Venus in challenging Placidus house",
        palmCheckEn = "Look for deep criss-cross grid on the Venus pad below the thumb.",
        palmCheckHi = "शुक्र पर्वत पर गहरी आड़ी-तिरछी जाल रेखाएँ जाँचें।",
        remedyEn = "Serve cows with green fodder/sweets and speak gently with spouse and women.",
        remedyHi = "गाय को हरा चारा या मीठा खिलाएँ तथा जीवनसाथी व महिलाओं से मधुर व्यवहार रखें।",
      )
    }
    if (rins.isEmpty()) {
      rins += LalKitabRinItem(
        titleEn = "Balanced Karma — No Severe Rin Flagged",
        titleHi = "संतुलित कर्म — कोई गंभीर ऋण नहीं",
        triggerReason = "Key Rin houses appear relatively supported",
        palmCheckEn = "Confirm palm mounts look smooth, rosy, and unscarred.",
        palmCheckHi = "पुष्टि करें कि हथेली के प्रमुख पर्वत साफ, गुलाबी व उभरे हुए हैं।",
        remedyEn = "Continue simple gratitude, daily Surya Arghya, and helping elders/animals.",
        remedyHi = "नियमित सूर्य अर्घ्य, बड़ों का सम्मान और जीव-सेवा जारी रखें।",
      )
    }
    return rins
  }

  private fun buildTenYearDashaTree(
    summary: VimshottariChartSummary,
    siderealChart: AstroChart,
    nowMillis: Long,
  ): List<DashaAntarTenYearEntry> {
    val windowEnd = nowMillis + (10.0 * VimshottariDashaEngine.MS_PER_YEAR).toLong()
    val result = mutableListOf<DashaAntarTenYearEntry>()

    val lordPosInfo = DashaLord.entries.associateWith { lord ->
      val planet = WeakKundliReportEngine.dashaLordToPlanet(lord)
      val lon = siderealChart.planets.firstOrNull { it.planet == planet }?.longitude ?: 0.0
      WeakKundliReportEngine.decomposeLongitude(lon)
    }

    summary.mahadashas.forEach { maha ->
      if (maha.endMillis <= nowMillis || maha.startMillis >= windowEnd) return@forEach
      val antars = VimshottariDashaEngine.subPeriods(maha, DashaLevel.ANTARDASHA)
      antars.forEach { antar ->
        if (antar.endMillis <= nowMillis || antar.startMillis >= windowEnd) return@forEach
        val aInfo = lordPosInfo[antar.lord]
        val mInfo = lordPosInfo[maha.lord]
        val (remEn, remHi) = lalKitabRemedyForPlanet(antar.lord)
        val rSubSummary = "MD ${maha.lord.displayName} (${mInfo?.rashi?.vedicName}/${mInfo?.nakshatra?.displayName}/Sub ${mInfo?.subLord?.displayName}) → AD ${antar.lord.displayName} (${aInfo?.rashi?.vedicName}/${aInfo?.nakshatra?.displayName}/Sub ${aInfo?.subLord?.displayName})"

        val shukshmas = VimshottariDashaEngine.subPeriods(antar, DashaLevel.SHUKSHMA)
          .filter { it.endMillis > nowMillis && it.startMillis < windowEnd }
          .map { sh ->
            val sInfo = lordPosInfo[sh.lord]
            val (sRemEn, sRemHi) = lalKitabRemedyForPlanet(sh.lord)
            val prans = VimshottariDashaEngine.subPeriods(sh, DashaLevel.PRAN)
              .take(9)
              .map { pr ->
                val pInfo = lordPosInfo[pr.lord]
                DashaPranEntry(
                  lord = pr.lord,
                  startMillis = pr.startMillis,
                  endMillis = pr.endMillis,
                  rashiSubLine = "${pInfo?.rashi?.vedicName.orEmpty()} · ${pInfo?.nakshatra?.displayName.orEmpty()} · Sub: ${pInfo?.subLord?.displayName.orEmpty()}",
                )
              }
            DashaShukshmaEntry(
              lord = sh.lord,
              startMillis = sh.startMillis,
              endMillis = sh.endMillis,
              rashiSubLine = "${sInfo?.rashi?.vedicName.orEmpty()} · ${sInfo?.nakshatra?.displayName.orEmpty()} · Sub: ${sInfo?.subLord?.displayName.orEmpty()}",
              predictionEn = "${sh.lord.displayName} Shukshma activates ${sInfo?.subLord?.displayName ?: sh.lord.displayName} Sub-Lord results.",
              remedyEn = sRemEn,
              remedyHi = sRemHi,
              pranPeriods = prans,
            )
          }

        result += DashaAntarTenYearEntry(
          mahaLord = maha.lord,
          antarLord = antar.lord,
          startMillis = maxOf(antar.startMillis, nowMillis),
          endMillis = minOf(antar.endMillis, windowEnd),
          rashiSubSummary = rSubSummary,
          predictionEn = "${maha.lord.displayName}–${antar.lord.displayName} brings ${aInfo?.rashi?.vedicName.orEmpty()} (${aInfo?.nakshatra?.displayName.orEmpty()}) themes driven by Sub-Lord ${aInfo?.subLord?.displayName.orEmpty()}.",
          predictionHi = "${maha.lord.vedicName}–${antar.lord.vedicName} अवधि में सब-लॉर्ड ${aInfo?.subLord?.vedicName.orEmpty()} और ${aInfo?.nakshatra?.displayName.orEmpty()} नक्षत्र के अनुसार फल मिलेंगे।",
          lalKitabRemedyEn = remEn,
          lalKitabRemedyHi = remHi,
          shukshmaPeriods = shukshmas,
        )
      }
    }
    return result
  }

  private fun buildKpSignificators(
    chart: AstroChart,
    placidusCusps: List<HouseCusp>,
  ): Map<DashaLord, Set<Int>> {
    val occupantsByLord = mutableMapOf<DashaLord, MutableSet<Int>>()
    val lordshipByLord = mutableMapOf<DashaLord, MutableSet<Int>>()
    val starLordByLord = mutableMapOf<DashaLord, DashaLord>()

    placidusCusps.forEach { cusp ->
      val owner = WeakKundliReportEngine.signLord(cusp.sign)
      lordshipByLord.getOrPut(owner) { mutableSetOf() }.add(cusp.houseNumber)
    }

    VEDIC_NINE.forEach { p ->
      val lord = WeakKundliReportEngine.planetToDashaLord(p)
      val pos = chart.planets.firstOrNull { it.planet == p } ?: return@forEach
      val h = findPlacidusHouse(pos.longitude, placidusCusps)
      occupantsByLord.getOrPut(lord) { mutableSetOf() }.add(h)
      val rSub = WeakKundliReportEngine.decomposeLongitude(pos.longitude)
      starLordByLord[lord] = rSub.nakshatraLord
    }

    // Classical 4-level KP Significators: StarLord's Occupied -> Own Occupied -> StarLord's Owned -> Own Owned
    return DashaLord.entries.associateWith { lord ->
      val star = starLordByLord[lord] ?: lord
      buildSet {
        addAll(occupantsByLord[star].orEmpty())
        addAll(occupantsByLord[lord].orEmpty())
        addAll(lordshipByLord[star].orEmpty())
        addAll(lordshipByLord[lord].orEmpty())
      }.ifEmpty { setOf(1) }
    }
  }

  private fun buildKp120Months(
    meta: BirthChartMeta,
    siderealChart: AstroChart,
    placidusCusps: List<HouseCusp>,
    dashaSummary: VimshottariChartSummary,
    kpSignificators: Map<DashaLord, Set<Int>>,
    nowMillis: Long,
  ): List<KpMonthPrediction> {
    val cal = Calendar.getInstance().apply {
      timeInMillis = nowMillis
      set(Calendar.DAY_OF_MONTH, 15)
      set(Calendar.HOUR_OF_DAY, 12)
      set(Calendar.MINUTE, 0)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
    }

    val months = mutableListOf<KpMonthPrediction>()
    repeat(120) {
      val yr = cal.get(Calendar.YEAR)
      val mo = cal.get(Calendar.MONTH) + 1
      val tMillis = cal.timeInMillis
      val label = "${MONTH_NAMES[mo - 1]} $yr"

      val chain = VimshottariDashaEngine.activeChain(dashaSummary, tMillis)
      val md = chain.getOrNull(0)?.lord ?: dashaSummary.birthLord
      val ad = chain.getOrNull(1)?.lord ?: md
      val pd = chain.getOrNull(2)?.lord ?: ad

      // Actual ephemeris transits for mid-month
      val transitMeta = meta.copy(
        id = -99L,
        name = "Transit",
        year = yr,
        month = mo,
        day = 15,
        hour = 12,
        minute = 0,
        isCurrentSky = true,
      )
      val tChart = EphemerisEngine.calculateChart(
        meta = transitMeta,
        settings = AstroSettings(zodiacSystem = ZodiacSystem.SIDEREAL, houseSystem = HouseSystem.WHOLE_SIGN),
      )
      val jupLon = tChart.planets.firstOrNull { it.planet == Planet.JUPITER }?.longitude ?: 0.0
      val satLon = tChart.planets.firstOrNull { it.planet == Planet.SATURN }?.longitude ?: 0.0
      val rahLon = tChart.planets.firstOrNull { it.planet == Planet.NORTH_NODE }?.longitude ?: 0.0
      val jupH = findPlacidusHouse(jupLon, placidusCusps)
      val satH = findPlacidusHouse(satLon, placidusCusps)
      val rahH = findPlacidusHouse(rahLon, placidusCusps)

      // Active houses = union of MD, AD, PD KP significators + Jupiter/Saturn transit triggers
      val activeHouses = buildSet {
        addAll(kpSignificators[md].orEmpty())
        addAll(kpSignificators[ad].orEmpty())
        addAll(kpSignificators[pd].orEmpty())
        add(jupH)
        add(satH)
      }

      // Match KP Event Formulas (at least 2/3 or 3/4 core houses present, requiring 11 for positive wealth/gain or 2+7 for 2-7-11)
      val matched = KP_EVENT_FORMULAS.filter { formula ->
        val hitCount = formula.houses.count { it in activeHouses }
        if (formula.isCaution) {
          hitCount >= 3 && (satH in setOf(1, 6, 8, 12) || rahH in setOf(1, 6, 8, 12))
        } else {
          hitCount >= formula.houses.size || (formula.houses.size == 4 && hitCount >= 3 && 11 in activeHouses)
        }
      }.ifEmpty {
        // Always assign closest primary theme
        val best = KP_EVENT_FORMULAS.maxByOrNull { f -> f.houses.count { it in activeHouses } }!!
        listOf(best)
      }

      val positiveHits = matched.count { !it.isCaution }
      val cautionHits = matched.count { it.isCaution }
      val rawScore = 58 + positiveHits * 11 - cautionHits * 14 + (if (11 in activeHouses) 6 else 0) + (if (jupH in setOf(1, 2, 5, 7, 9, 10, 11)) 5 else -2)
      val score = rawScore.coerceIn(22, 96)
      val isCaution = cautionHits > positiveHits || score < 46

      val top = matched.first()
      val formulasText = matched.joinToString(", ") { it.code }
      val predEn = "Dasha ${md.displayName}-${ad.displayName}-${pd.displayName} | Transits Ju H$jupH, Sa H$satH, Ra H$rahH | Formulas: $formulasText — ${top.meaningEn}"
      val predHi = "दशा ${md.vedicName}-${ad.vedicName}-${pd.vedicName} | गोचर गुरु H$jupH, शनि H$satH | सूत्र: $formulasText — ${top.meaningHi}"

      months += KpMonthPrediction(
        year = yr,
        month = mo,
        monthLabel = label,
        mahaLord = md,
        antarLord = ad,
        pratyantarLord = pd,
        transitJupiterHouse = jupH,
        transitSaturnHouse = satH,
        transitRahuHouse = rahH,
        activeHouses = activeHouses,
        matchedFormulas = matched,
        primaryEventTitle = "${top.code} · ${top.nameEn}",
        predictionEn = predEn,
        predictionHi = predHi,
        score = score,
        isCaution = isCaution,
      )

      cal.add(Calendar.MONTH, 1)
    }

    return months
  }
}
