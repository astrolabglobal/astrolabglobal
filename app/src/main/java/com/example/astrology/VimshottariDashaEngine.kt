package com.example.astrology

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.floor

enum class DashaLord(
  val displayName: String,
  val vedicName: String,
  val glyph: String,
  val years: Int,
  val colorHex: Long,
) {
  KETU("Ketu", "Ketu", "☋", 7, 0xFF8C532E),
  VENUS("Venus", "Shukra", "♀", 20, 0xFFB83254),
  SUN("Sun", "Surya", "☉", 6, 0xFFD97706),
  MOON("Moon", "Chandra", "☽", 10, 0xFF3949AB),
  MARS("Mars", "Mangal", "♂", 7, 0xFFC62828),
  RAHU("Rahu", "Rahu", "☊", 18, 0xFF5C3522),
  JUPITER("Jupiter", "Guru", "♃", 16, 0xFFEF6C00),
  SATURN("Saturn", "Shani", "♄", 19, 0xFF4E342E),
  MERCURY("Mercury", "Budha", "☿", 17, 0xFF0284C7),
}

enum class DashaLevel(val title: String, val roleLabel: String) {
  MAHADASHA("Mahadasha", "Owner"),
  ANTARDASHA("Antardasha", "General Manager"),
  SHUKSHMA("Shukshma Dasha", "Manager"),
  PRAN("Pran Dasha", "Worker"),
}

data class DashaPeriod(
  val level: DashaLevel,
  val lord: DashaLord,
  val startMillis: Long,
  val endMillis: Long,
  /** Theoretical full unclipped start millis (differs from [startMillis] only for the birth-balance period). */
  val fullStartMillis: Long = startMillis,
  val fullEndMillis: Long = endMillis,
  val isBirthBalance: Boolean = false,
) {
  val durationDays: Double
    get() = ((endMillis - startMillis).coerceAtLeast(0L)) / VimshottariDashaEngine.MS_PER_DAY

  fun isActiveAt(nowMillis: Long): Boolean = nowMillis in startMillis until endMillis

  fun progressAt(nowMillis: Long): Float {
    val span = (endMillis - startMillis).coerceAtLeast(1L).toDouble()
    return ((nowMillis - startMillis).toDouble() / span).toFloat().coerceIn(0f, 1f)
  }
}

data class VimshottariChartSummary(
  val moonLongitude: Double,
  val moonSign: ZodiacSign,
  val moonNakshatra: Nakshatra,
  val moonPada: Int,
  val birthLord: DashaLord,
  val balanceYears: Double,
  val birthMillis: Long,
  val mahadashas: List<DashaPeriod>,
)

/**
 * Pure-Kotlin classical Vimshottari Dasha calculator (120-year Parashari cycle)
 * computing all 4 hierarchy levels:
 * Mahadasha (Owner) -> Antardasha (General Manager) -> Shukshma Dasha (Manager) -> Pran Dasha (Worker).
 */
object VimshottariDashaEngine {
  const val TOTAL_CYCLE_YEARS = 120.0
  const val DAYS_PER_YEAR = 365.2425
  const val MS_PER_DAY = 86_400_000.0
  const val MS_PER_YEAR = DAYS_PER_YEAR * MS_PER_DAY

  private val NAKSHATRA_SPAN_DEG = 360.0 / 27.0 // 13°20'

  fun calculate(meta: BirthChartMeta): VimshottariChartSummary {
    val siderealChart = EphemerisEngine.calculateChart(
      meta = meta,
      settings = AstroSettings(zodiacSystem = ZodiacSystem.SIDEREAL),
    )
    val moonPos = siderealChart.moon
      ?: throw IllegalStateException("Moon position unavailable for Vimshottari calculation")
    return calculateFromMoonLongitude(
      moonLongitude = moonPos.longitude,
      birthMillis = birthMetaToEpochMillis(meta),
    )
  }

  fun calculateFromMoonLongitude(
    moonLongitude: Double,
    birthMillis: Long,
  ): VimshottariChartSummary {
    val normLon = normalizeDegrees(moonLongitude)
    val moonSign = ZodiacSign.fromLongitude(normLon)
    val (nakshatra, pada) = Nakshatra.fromLongitude(normLon)

    val nakIndex = floor(normLon / NAKSHATRA_SPAN_DEG).toInt().coerceIn(0, 26)
    val offsetInNak = normLon - nakIndex * NAKSHATRA_SPAN_DEG
    val fractionElapsed = (offsetInNak / NAKSHATRA_SPAN_DEG).coerceIn(0.0, 1.0)

    val lords = DashaLord.entries
    val birthLordIndex = nakIndex % lords.size
    val birthLord = lords[birthLordIndex]

    val elapsedYears = fractionElapsed * birthLord.years
    val balanceYears = ((1.0 - fractionElapsed) * birthLord.years).coerceAtLeast(0.0)

    val firstFullStart = birthMillis - (elapsedYears * MS_PER_YEAR).toLong()
    val firstFullEnd = firstFullStart + (birthLord.years * MS_PER_YEAR).toLong()

    val mahadashas = mutableListOf<DashaPeriod>()
    mahadashas.add(
      DashaPeriod(
        level = DashaLevel.MAHADASHA,
        lord = birthLord,
        startMillis = birthMillis,
        endMillis = firstFullEnd,
        fullStartMillis = firstFullStart,
        fullEndMillis = firstFullEnd,
        isBirthBalance = true,
      )
    )

    var cursor = firstFullEnd
    for (step in 1 until lords.size) {
      val lord = lords[(birthLordIndex + step) % lords.size]
      val end = cursor + (lord.years * MS_PER_YEAR).toLong()
      mahadashas.add(
        DashaPeriod(
          level = DashaLevel.MAHADASHA,
          lord = lord,
          startMillis = cursor,
          endMillis = end,
          fullStartMillis = cursor,
          fullEndMillis = end,
          isBirthBalance = false,
        )
      )
      cursor = end
    }

    return VimshottariChartSummary(
      moonLongitude = normLon,
      moonSign = moonSign,
      moonNakshatra = nakshatra,
      moonPada = pada,
      birthLord = birthLord,
      balanceYears = balanceYears,
      birthMillis = birthMillis,
      mahadashas = mahadashas,
    )
  }

  /**
   * Computes the 9 sub-periods inside [parent] for the given [childLevel].
   * Uses the theoretical full parent span so birth-balance Mahadashas yield exact classical dates.
   */
  fun subPeriods(parent: DashaPeriod, childLevel: DashaLevel): List<DashaPeriod> {
    val lords = DashaLord.entries
    val startIdx = parent.lord.ordinal
    val fullSpan = (parent.fullEndMillis - parent.fullStartMillis).coerceAtLeast(1L).toDouble()
    val result = mutableListOf<DashaPeriod>()

    var cursor = parent.fullStartMillis
    for (i in lords.indices) {
      val childLord = lords[(startIdx + i) % lords.size]
      val childDuration = (fullSpan * (childLord.years / TOTAL_CYCLE_YEARS)).toLong()
      val childEnd = if (i == lords.lastIndex) parent.fullEndMillis else cursor + childDuration

      // Filter out sub-periods completely finished before the clipped birth start
      if (childEnd > parent.startMillis && cursor < parent.endMillis) {
        val clippedStart = maxOf(cursor, parent.startMillis)
        val clippedEnd = minOf(childEnd, parent.endMillis)
        result.add(
          DashaPeriod(
            level = childLevel,
            lord = childLord,
            startMillis = clippedStart,
            endMillis = clippedEnd,
            fullStartMillis = cursor,
            fullEndMillis = childEnd,
            isBirthBalance = clippedStart > cursor,
          )
        )
      }
      cursor = childEnd
    }
    return result
  }

  /**
   * Returns the active 4-level Dasha hierarchy chain [Mahadasha, Antardasha, Shukshma, Pran] at [nowMillis].
   */
  fun activeChain(summary: VimshottariChartSummary, nowMillis: Long): List<DashaPeriod> {
    val maha = summary.mahadashas.firstOrNull { it.isActiveAt(nowMillis) }
      ?: summary.mahadashas.firstOrNull()
      ?: return emptyList()
    val antar = subPeriods(maha, DashaLevel.ANTARDASHA).firstOrNull { it.isActiveAt(nowMillis) }
      ?: subPeriods(maha, DashaLevel.ANTARDASHA).firstOrNull()
      ?: return listOf(maha)
    val shukshma = subPeriods(antar, DashaLevel.SHUKSHMA).firstOrNull { it.isActiveAt(nowMillis) }
      ?: subPeriods(antar, DashaLevel.SHUKSHMA).firstOrNull()
      ?: return listOf(maha, antar)
    val pran = subPeriods(shukshma, DashaLevel.PRAN).firstOrNull { it.isActiveAt(nowMillis) }
      ?: subPeriods(shukshma, DashaLevel.PRAN).firstOrNull()
      ?: return listOf(maha, antar, shukshma)
    return listOf(maha, antar, shukshma, pran)
  }

  fun birthMetaToEpochMillis(meta: BirthChartMeta): Long {
    val sign = if (meta.utcOffsetMinutes >= 0) "+" else "-"
    val absMin = kotlin.math.abs(meta.utcOffsetMinutes)
    val tzId = String.format(Locale.US, "GMT%s%02d:%02d", sign, absMin / 60, absMin % 60)
    val cal = Calendar.getInstance(TimeZone.getTimeZone(tzId))
    cal.set(meta.year, (meta.month - 1).coerceIn(0, 11), meta.day.coerceIn(1, 31), meta.hour.coerceIn(0, 23), meta.minute.coerceIn(0, 59), 0)
    cal.set(Calendar.MILLISECOND, 0)
    return cal.timeInMillis
  }

  fun formatDate(millis: Long): String {
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.US)
    return sdf.format(Date(millis))
  }

  fun formatDateTimeShort(millis: Long): String {
    val sdf = SimpleDateFormat("dd MMM yy · HH:mm", Locale.US)
    return sdf.format(Date(millis))
  }

  fun formatBalanceYears(years: Double): String {
    val totalDays = (years * DAYS_PER_YEAR).toInt().coerceAtLeast(0)
    val y = totalDays / 365
    val remAfterY = totalDays % 365
    val m = remAfterY / 30
    val d = remAfterY % 30
    return "${y}y ${m}m ${d}d"
  }

  fun formatDuration(period: DashaPeriod): String {
    val days = period.durationDays
    return when {
      days >= 365.0 -> {
        val y = (days / DAYS_PER_YEAR).toInt()
        val m = ((days - y * DAYS_PER_YEAR) / 30.4375).toInt()
        if (m > 0) "${y}y ${m}m" else "${y}y"
      }
      days >= 30.0 -> {
        val m = (days / 30.4375).toInt()
        val d = (days - m * 30.4375).toInt().coerceAtLeast(0)
        if (d > 0) "${m}m ${d}d" else "${m}m"
      }
      days >= 1.0 -> {
        val d = days.toInt()
        val h = ((days - d) * 24.0).toInt()
        if (h > 0) "${d}d ${h}h" else "${d}d"
      }
      else -> {
        val h = (days * 24.0).toInt().coerceAtLeast(1)
        "${h}h"
      }
    }
  }
}
