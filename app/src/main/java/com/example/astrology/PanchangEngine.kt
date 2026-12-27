package com.example.astrology

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

data class PanchangSlot(
  val title: String,
  val timeRange: String,
  val detail: String,
  val isAuspicious: Boolean,
)

data class PanchangReport(
  val dateLabel: String,
  val locationLabel: String,
  val varaEn: String,
  val varaHi: String,
  val varaLord: String,
  val pakshaEn: String,
  val pakshaHi: String,
  val samvatLabel: String,
  val tithiNameEn: String,
  val tithiNameHi: String,
  val tithiNumber: Int,
  val tithiProgressPct: Int,
  val tithiEndTime: String,
  val nakshatraEn: String,
  val nakshatraHi: String,
  val nakshatraPada: Int,
  val nakshatraLord: String,
  val nakshatraEndTime: String,
  val yogaEn: String,
  val yogaHi: String,
  val yogaEndTime: String,
  val karanaEn: String,
  val karanaHi: String,
  val karanaEndTime: String,
  val bhadraAlert: Boolean,
  val sunSign: String,
  val moonSign: String,
  val lunarIlluminationPct: Int,
  val sunrise: String,
  val sunset: String,
  val solarNoon: String,
  val dayDuration: String,
  val auspiciousSlots: List<PanchangSlot>,
  val inauspiciousSlots: List<PanchangSlot>,
  val choghadiyaDay: List<PanchangSlot>,
  val dishaShool: String,
  val dishaRemedy: String,
  val luckyColor: String,
  val mantra: String,
)

object PanchangEngine {

  private val TITHI_NAMES = listOf(
    "Pratipada" to "प्रतिपदा",
    "Dwitiya" to "द्वितीया",
    "Tritiya" to "तृतीया",
    "Chaturthi" to "चतुर्थी",
    "Panchami" to "पंचमी",
    "Shashthi" to "षष्ठी",
    "Saptami" to "सप्तमी",
    "Ashtami" to "अष्टमी",
    "Navami" to "नवमी",
    "Dashami" to "दशमी",
    "Ekadashi" to "एकादशी",
    "Dwadashi" to "द्वादशी",
    "Trayodashi" to "त्रयोदशी",
    "Chaturdashi" to "चतुर्दशी",
    "Purnima" to "पूर्णिमा",
    "Amavasya" to "अमावस्या",
  )

  private val YOGA_NAMES = listOf(
    "Vishkambha" to "विष्कम्भ",
    "Priti" to "प्रीति",
    "Ayushman" to "आयुष्मान",
    "Saubhagya" to "सौभाग्य",
    "Shobhana" to "शोभन",
    "Atiganda" to "अतिगण्ड",
    "Sukarma" to "सुकर्मा",
    "Dhriti" to "धृति",
    "Shula" to "शूल",
    "Ganda" to "गण्ड",
    "Vriddhi" to "वृद्धि",
    "Dhruva" to "ध्रुव",
    "Vyaghata" to "व्याघात",
    "Harshana" to "हर्षण",
    "Vajra" to "वज्र",
    "Siddhi" to "सिद्धि",
    "Vyatipata" to "व्यतीपात",
    "Variyan" to "वरीयान",
    "Parigha" to "परिघ",
    "Shiva" to "शिव",
    "Siddha" to "सिद्ध",
    "Sadhya" to "साध्य",
    "Shubha" to "शुभ",
    "Shukla" to "शुक्ल",
    "Brahma" to "ब्रह्म",
    "Indra" to "इन्द्र",
    "Vaidhriti" to "वैधृति",
  )

  private val MOVABLE_KARANAS = listOf(
    "Bava" to "बव",
    "Balava" to "बालव",
    "Kaulava" to "कौलव",
    "Taitila" to "तैतिल",
    "Garaja" to "गर",
    "Vanija" to "वणिज",
    "Vishti (Bhadra)" to "विष्टि (भद्रा)",
  )

  private val NAKSHATRA_HI = mapOf(
    Nakshatra.ASHWINI to "अश्विनी",
    Nakshatra.BHARANI to "भरणी",
    Nakshatra.KRITTIKA to "कृत्तिका",
    Nakshatra.ROHINI to "रोहिणी",
    Nakshatra.MRIGASHIRA to "मृगशिरा",
    Nakshatra.ARDRA to "आर्द्रा",
    Nakshatra.PUNARVASU to "पुनर्वसु",
    Nakshatra.PUSHYA to "पुष्य",
    Nakshatra.ASHLESHA to "आश्लेषा",
    Nakshatra.MAGHA to "मघा",
    Nakshatra.PURVA_PHALGUNI to "पूर्वाफाल्गुनी",
    Nakshatra.UTTARA_PHALGUNI to "उत्तराफाल्गुनी",
    Nakshatra.HASTA to "हस्त",
    Nakshatra.CHITRA to "चित्रा",
    Nakshatra.SWATI to "स्वाति",
    Nakshatra.VISHAKHA to "विशाखा",
    Nakshatra.ANURADHA to "अनुराधा",
    Nakshatra.JYESHTHA to "ज्येष्ठा",
    Nakshatra.MULA to "मूल",
    Nakshatra.PURVA_ASHADHA to "पूर्वाषाढ़ा",
    Nakshatra.UTTARA_ASHADHA to "उत्तराषाढ़ा",
    Nakshatra.SHRAVANA to "श्रवण",
    Nakshatra.DHANISHTA to "धनिष्ठा",
    Nakshatra.SHATABHISHA to "शतभिषा",
    Nakshatra.PURVA_BHADRAPADA to "पूर्वभाद्रपद",
    Nakshatra.UTTARA_BHADRAPADA to "उत्तरभाद्रपद",
    Nakshatra.REVATI to "रेवती",
  )

  private val MONTH_NAMES = listOf(
    "Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec",
  )

  fun calculate(
    year: Int,
    month: Int,
    day: Int,
    location: CityLocation = CityLocation("New Delhi", "Delhi (NCT)", 28.6139, 77.2090, 330),
  ): PanchangReport {
    val tz = TimeZone.getTimeZone("GMT+05:30")
    val cal = Calendar.getInstance(tz).apply {
      set(Calendar.YEAR, year)
      set(Calendar.MONTH, month - 1)
      set(Calendar.DAY_OF_MONTH, day)
      set(Calendar.HOUR_OF_DAY, 6)
      set(Calendar.MINUTE, 0)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
    }
    val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK) // 1=Sun..7=Sat

    // Sunrise / Sunset calculation (NOAA solar hour angle formula)
    val (sunriseMin, sunsetMin) = computeSunriseSunsetMinutes(
      year = year,
      month = month,
      day = day,
      latitude = location.latitude,
      longitude = location.longitude,
      utcOffsetMinutes = location.utcOffsetMinutes,
    )
    val solarNoonMin = (sunriseMin + sunsetMin) / 2.0
    val dayLenMin = (sunsetMin - sunriseMin).coerceAtLeast(360.0)

    // Evaluate planetary positions at local sunrise (traditional Vedic Udaya Tithi basis)
    val srHour = floor(sunriseMin / 60.0).toInt().coerceIn(0, 23)
    val srMinute = (sunriseMin % 60.0).toInt().coerceIn(0, 59)
    val settings = AstroSettings(zodiacSystem = ZodiacSystem.SIDEREAL)

    fun sunMoonAtOffsetMinutes(offsetMin: Double): Pair<Double, Double> {
      val totalMin = (sunriseMin + offsetMin).toInt()
      val dayDelta = if (totalMin >= 1440) totalMin / 1440 else if (totalMin < 0) -((-totalMin + 1439) / 1440) else 0
      val wrapped = ((totalMin % 1440) + 1440) % 1440
      val tempCal = Calendar.getInstance(tz).apply {
        set(year, month - 1, day, wrapped / 60, wrapped % 60, 0)
        add(Calendar.DAY_OF_MONTH, dayDelta)
      }
      val meta = BirthChartMeta(
        name = "Panchang",
        year = tempCal.get(Calendar.YEAR),
        month = tempCal.get(Calendar.MONTH) + 1,
        day = tempCal.get(Calendar.DAY_OF_MONTH),
        hour = tempCal.get(Calendar.HOUR_OF_DAY),
        minute = tempCal.get(Calendar.MINUTE),
        utcOffsetMinutes = location.utcOffsetMinutes,
        latitude = location.latitude,
        longitude = location.longitude,
        locationName = location.name,
      )
      val c = EphemerisEngine.calculateChart(meta, settings)
      val s = c.planets.first { it.planet == Planet.SUN }.longitude
      val m = c.planets.first { it.planet == Planet.MOON }.longitude
      return s to m
    }

    val srMeta = BirthChartMeta(
      name = "Panchang",
      year = year,
      month = month,
      day = day,
      hour = srHour,
      minute = srMinute,
      utcOffsetMinutes = location.utcOffsetMinutes,
      latitude = location.latitude,
      longitude = location.longitude,
      locationName = location.name,
    )
    val srChart = EphemerisEngine.calculateChart(srMeta, settings)
    val sunPos = srChart.planets.first { it.planet == Planet.SUN }
    val moonPos = srChart.planets.first { it.planet == Planet.MOON }

    val sunLon = sunPos.longitude
    val moonLon = moonPos.longitude

    // Tithi (each 12° of Moon - Sun elongation)
    val elong = normalize360(moonLon - sunLon)
    val tithiIdx0 = floor(elong / 12.0).toInt().coerceIn(0, 29)
    val tithiProg = (((elong % 12.0) / 12.0) * 100.0).toInt().coerceIn(0, 100)
    val isShukla = tithiIdx0 < 15
    val pakshaEn = if (isShukla) "Shukla Paksha" else "Krishna Paksha"
    val pakshaHi = if (isShukla) "शुक्ल पक्ष" else "कृष्ण पक्ष"
    val tithiInPaksha = tithiIdx0 % 15
    val (tithiEn, tithiHi) = when {
      tithiIdx0 == 14 -> TITHI_NAMES[14] // Purnima
      tithiIdx0 == 29 -> TITHI_NAMES[15] // Amavasya
      else -> TITHI_NAMES[tithiInPaksha]
    }
    val tithiEndMin = findBoundaryOffsetMinutes(
      startVal = elong,
      span = 12.0,
      extractor = { off -> val (s, m) = sunMoonAtOffsetMinutes(off); normalize360(m - s) },
    )

    // Nakshatra (each 13°20' = 360/27 of sidereal Moon)
    val nakSpan = 360.0 / 27.0
    val (nak, pada) = Nakshatra.fromLongitude(moonLon)
    val nakHi = NAKSHATRA_HI[nak].orEmpty()
    val nakEndMin = findBoundaryOffsetMinutes(
      startVal = moonLon,
      span = nakSpan,
      extractor = { off -> sunMoonAtOffsetMinutes(off).second },
    )

    // Yoga (each 13°20' of Sun + Moon)
    val yogaSum = normalize360(sunLon + moonLon)
    val yogaIdx = floor(yogaSum / nakSpan).toInt().coerceIn(0, 26)
    val (yogaEn, yogaHi) = YOGA_NAMES[yogaIdx]
    val yogaEndMin = findBoundaryOffsetMinutes(
      startVal = yogaSum,
      span = nakSpan,
      extractor = { off -> val (s, m) = sunMoonAtOffsetMinutes(off); normalize360(s + m) },
    )

    // Karana (half-tithi, 6° each, 0..59)
    val karanaIdx60 = floor(elong / 6.0).toInt().coerceIn(0, 59)
    val (karanaEn, karanaHi) = when (karanaIdx60) {
      0 -> "Kimstughna" to "किंस्तुघ्न"
      57 -> "Shakuni" to "शकुनि"
      58 -> "Chatushpada" to "चतुष्पाद"
      59 -> "Naga" to "नाग"
      else -> MOVABLE_KARANAS[(karanaIdx60 - 1) % 7]
    }
    val bhadraAlert = karanaEn.startsWith("Vishti")
    val karanaEndMin = findBoundaryOffsetMinutes(
      startVal = elong,
      span = 6.0,
      extractor = { off -> val (s, m) = sunMoonAtOffsetMinutes(off); normalize360(m - s) },
    )

    // Vara metadata
    val (varaEn, varaHi, varaLord, luckyColor, disha, remedy, mantra) = varaDetails(dayOfWeek)

    // Vikram Samvat / Shaka Samvat (approximate solar boundary at April)
    val vikramYear = if (month >= 4) year + 57 else year + 56
    val shakaYear = if (month >= 4) year - 78 else year - 79
    val samvatLabel = "Vikram Samvat $vikramYear · Shaka $shakaYear"

    // Day slots divided into 8 equal parts
    val part = dayLenMin / 8.0
    val rahuPart = when (dayOfWeek) {
      Calendar.SUNDAY -> 8
      Calendar.MONDAY -> 2
      Calendar.TUESDAY -> 7
      Calendar.WEDNESDAY -> 5
      Calendar.THURSDAY -> 6
      Calendar.FRIDAY -> 4
      else -> 3
    }
    val yamaPart = when (dayOfWeek) {
      Calendar.SUNDAY -> 5
      Calendar.MONDAY -> 4
      Calendar.TUESDAY -> 3
      Calendar.WEDNESDAY -> 2
      Calendar.THURSDAY -> 1
      Calendar.FRIDAY -> 7
      else -> 6
    }
    val gulikaPart = when (dayOfWeek) {
      Calendar.SUNDAY -> 7
      Calendar.MONDAY -> 6
      Calendar.TUESDAY -> 5
      Calendar.WEDNESDAY -> 4
      Calendar.THURSDAY -> 3
      Calendar.FRIDAY -> 2
      else -> 1
    }

    val auspicious = listOf(
      PanchangSlot(
        title = "Brahma Muhurta (ब्रह्म मुहूर्त)",
        timeRange = "${formatMin(sunriseMin - 96)} – ${formatMin(sunriseMin - 48)}",
        detail = "Best for meditation, jaap, study & spiritual practice.",
        isAuspicious = true,
      ),
      PanchangSlot(
        title = "Abhijit Muhurta (अभिजित् मुहूर्त)",
        timeRange = "${formatMin(solarNoonMin - 24)} – ${formatMin(solarNoonMin + 24)}",
        detail = "Highly auspicious midday window for important starts.",
        isAuspicious = true,
      ),
      PanchangSlot(
        title = "Vijaya Muhurta (विजय मुहूर्त)",
        timeRange = "${formatMin(sunriseMin + dayLenMin * 0.72)} – ${formatMin(sunriseMin + dayLenMin * 0.79)}",
        detail = "Supportive for negotiations, decisive actions & progress.",
        isAuspicious = true,
      ),
      PanchangSlot(
        title = "Godhuli Muhurta (गोधूलि मुहूर्त)",
        timeRange = "${formatMin(sunsetMin - 12)} – ${formatMin(sunsetMin + 12)}",
        detail = "Sacred dusk window for evening diya, aarti & gratitude.",
        isAuspicious = true,
      ),
    )

    val inauspicious = listOf(
      PanchangSlot(
        title = "Rahu Kaal (राहु काल)",
        timeRange = partRange(sunriseMin, part, rahuPart),
        detail = "Avoid new contracts, purchases & major beginnings.",
        isAuspicious = false,
      ),
      PanchangSlot(
        title = "Yamaganda Kaal (यमगण्ड)",
        timeRange = partRange(sunriseMin, part, yamaPart),
        detail = "Avoid long journeys & high-risk financial commitments.",
        isAuspicious = false,
      ),
      PanchangSlot(
        title = "Gulika Kaal (गुलिक काल)",
        timeRange = partRange(sunriseMin, part, gulikaPart),
        detail = "Neutral-cautious period; routine work is acceptable.",
        isAuspicious = false,
      ),
    )

    val choghadiyaDay = buildDayChoghadiya(dayOfWeek, sunriseMin, part)

    val durationHrs = floor(dayLenMin / 60.0).toInt()
    val durationMins = (dayLenMin % 60.0).toInt()

    return PanchangReport(
      dateLabel = "$day ${MONTH_NAMES.getOrElse(month - 1) { "" }} $year",
      locationLabel = "${location.name}, ${location.country}",
      varaEn = varaEn,
      varaHi = varaHi,
      varaLord = varaLord,
      pakshaEn = pakshaEn,
      pakshaHi = pakshaHi,
      samvatLabel = samvatLabel,
      tithiNameEn = tithiEn,
      tithiNameHi = tithiHi,
      tithiNumber = tithiIdx0 + 1,
      tithiProgressPct = tithiProg,
      tithiEndTime = formatEndOffset(sunriseMin, tithiEndMin),
      nakshatraEn = nak.displayName,
      nakshatraHi = nakHi,
      nakshatraPada = pada,
      nakshatraLord = nak.ruler,
      nakshatraEndTime = formatEndOffset(sunriseMin, nakEndMin),
      yogaEn = yogaEn,
      yogaHi = yogaHi,
      yogaEndTime = formatEndOffset(sunriseMin, yogaEndMin),
      karanaEn = karanaEn,
      karanaHi = karanaHi,
      karanaEndTime = formatEndOffset(sunriseMin, karanaEndMin),
      bhadraAlert = bhadraAlert,
      sunSign = sunPos.sign.displayName,
      moonSign = moonPos.sign.displayName,
      lunarIlluminationPct = srChart.lunarPhase.illuminationPercent,
      sunrise = formatMin(sunriseMin),
      sunset = formatMin(sunsetMin),
      solarNoon = formatMin(solarNoonMin),
      dayDuration = "${durationHrs}h ${durationMins}m",
      auspiciousSlots = auspicious,
      inauspiciousSlots = inauspicious,
      choghadiyaDay = choghadiyaDay,
      dishaShool = disha,
      dishaRemedy = remedy,
      luckyColor = luckyColor,
      mantra = mantra,
    )
  }

  private fun buildDayChoghadiya(dayOfWeek: Int, sunriseMin: Double, part: Double): List<PanchangSlot> {
    val cycle = listOf("Udveg", "Char", "Labh", "Amrit", "Kaal", "Shubh", "Rog")
    val startIdx = when (dayOfWeek) {
      Calendar.SUNDAY -> 0    // Udveg
      Calendar.MONDAY -> 3    // Amrit
      Calendar.TUESDAY -> 6   // Rog
      Calendar.WEDNESDAY -> 2 // Labh
      Calendar.THURSDAY -> 5  // Shubh
      Calendar.FRIDAY -> 1    // Char
      else -> 4               // Kaal
    }
    return (1..8).map { slot ->
      val name = cycle[(startIdx + slot - 1) % 7]
      val good = name in setOf("Amrit", "Shubh", "Labh", "Char")
      val desc = when (name) {
        "Amrit" -> "Best (सर्वोत्तम) — all auspicious work"
        "Shubh" -> "Good (शुभ) — ceremonies & learning"
        "Labh" -> "Gain (लाभ) — business & income"
        "Char" -> "Neutral-Good (चर) — travel & movement"
        "Udveg" -> "Restless (उद्वेग) — routine govt work"
        "Kaal" -> "Caution (काल) — avoid new starts"
        else -> "Weak (रोग) — rest & healing focus"
      }
      val hi = when (name) {
        "Amrit" -> "अमृत"
        "Shubh" -> "शुभ"
        "Labh" -> "लाभ"
        "Char" -> "चर"
        "Udveg" -> "उद्वेग"
        "Kaal" -> "काल"
        else -> "रोग"
      }
      PanchangSlot(
        title = "$name ($hi)",
        timeRange = partRange(sunriseMin, part, slot),
        detail = desc,
        isAuspicious = good,
      )
    }
  }

  private data class VaraInfo(
    val en: String,
    val hi: String,
    val lord: String,
    val color: String,
    val disha: String,
    val remedy: String,
    val mantra: String,
  )

  private fun varaDetails(dow: Int): VaraInfo = when (dow) {
    Calendar.SUNDAY -> VaraInfo("Sunday", "रविवार", "Surya (Sun)", "Orange / Gold", "West", "Eat pan/betel leaf or jaggery before travel", "Om Suryaya Namaha")
    Calendar.MONDAY -> VaraInfo("Monday", "सोमवार", "Chandra (Moon)", "White / Cream", "East", "Look into a mirror & take a sip of water", "Om Som Somaya Namaha")
    Calendar.TUESDAY -> VaraInfo("Tuesday", "मंगलवार", "Mangal (Mars)", "Red / Saffron", "North", "Have a little jaggery (gud) before leaving", "Om Angarakaya Namaha")
    Calendar.WEDNESDAY -> VaraInfo("Wednesday", "बुधवार", "Budh (Mercury)", "Emerald Green", "North", "Eat coriander seeds or sesame before travel", "Om Budhaya Namaha")
    Calendar.THURSDAY -> VaraInfo("Thursday", "गुरुवार", "Guru (Jupiter)", "Yellow / Ochre", "South", "Have curd (dahi) or cumin seeds before travel", "Om Brihaspataye Namaha")
    Calendar.FRIDAY -> VaraInfo("Friday", "शुक्रवार", "Shukra (Venus)", "White / Silver", "West", "Have barley or a spoon of curd before travel", "Om Shukraya Namaha")
    else -> VaraInfo("Saturday", "शनिवार", "Shani (Saturn)", "Navy / Charcoal", "East", "Have a small piece of ginger or urad dal", "Om Sham Shanicharaya Namaha")
  }

  private fun findBoundaryOffsetMinutes(
    startVal: Double,
    span: Double,
    extractor: (Double) -> Double,
  ): Double {
    val startIdx = floor(startVal / span).toInt()
    var step = 60.0
    var t = step
    while (t <= 2160.0) { // look ahead up to 36 hours
      val curIdx = floor(extractor(t) / span).toInt()
      if (curIdx != startIdx) {
        // Binary refine between t - step and t
        var lo = t - step
        var hi = t
        repeat(8) {
          val mid = (lo + hi) * 0.5
          if (floor(extractor(mid) / span).toInt() == startIdx) lo = mid else hi = mid
        }
        return hi
      }
      t += step
    }
    return 1440.0
  }

  private fun computeSunriseSunsetMinutes(
    year: Int,
    month: Int,
    day: Int,
    latitude: Double,
    longitude: Double,
    utcOffsetMinutes: Int,
  ): Pair<Double, Double> {
    val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
      set(year, month - 1, day, 12, 0, 0)
    }
    val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
    val gamma = 2.0 * PI / 365.0 * (dayOfYear - 1)
    val eqTime = 229.18 * (
      0.000075 +
        0.001868 * cos(gamma) -
        0.032077 * sin(gamma) -
        0.014615 * cos(2 * gamma) -
        0.040849 * sin(2 * gamma)
      )
    val decl = 0.006918 -
      0.399912 * cos(gamma) +
      0.070257 * sin(gamma) -
      0.006758 * cos(2 * gamma) +
      0.000907 * sin(2 * gamma) -
      0.002697 * cos(3 * gamma) +
      0.00148 * sin(3 * gamma)

    val latRad = latitude * PI / 180.0
    val cosHa = (cos(90.833 * PI / 180.0) / (cos(latRad) * cos(decl)) - tan(latRad) * tan(decl))
      .coerceIn(-0.999, 0.999)
    val haDeg = acos(cosHa) * 180.0 / PI

    val sunriseUtc = 720.0 - 4.0 * (longitude + haDeg) - eqTime
    val sunsetUtc = 720.0 - 4.0 * (longitude - haDeg) - eqTime
    return (sunriseUtc + utcOffsetMinutes) to (sunsetUtc + utcOffsetMinutes)
  }

  private fun partRange(sunriseMin: Double, part: Double, index1Based: Int): String {
    val s = sunriseMin + part * (index1Based - 1)
    val e = s + part
    return "${formatMin(s)} – ${formatMin(e)}"
  }

  private fun formatEndOffset(sunriseMin: Double, offsetFromSunriseMin: Double): String {
    val total = sunriseMin + offsetFromSunriseMin
    val isNextDay = total >= 1440.0
    val suffix = if (isNextDay) " (Next Day)" else ""
    return "Ends ${formatMin(total)}$suffix"
  }

  private fun formatMin(totalMinutes: Double): String {
    val rounded = ((totalMinutes.toInt() % 1440) + 1440) % 1440
    val h24 = rounded / 60
    val m = rounded % 60
    val ampm = if (h24 >= 12) "PM" else "AM"
    val h12 = when {
      h24 == 0 -> 12
      h24 > 12 -> h24 - 12
      else -> h24
    }
    return String.format("%02d:%02d %s", h12, m, ampm)
  }

  private fun normalize360(v: Double): Double {
    var x = v % 360.0
    if (x < 0) x += 360.0
    return x
  }
}
