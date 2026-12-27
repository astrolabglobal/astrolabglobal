package com.example.astrology

import com.example.data.WaitingListEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

const val MILLIS_PER_SECOND = 1_000L
const val MILLIS_PER_MINUTE = 60L * MILLIS_PER_SECOND
const val MILLIS_PER_HOUR = 60L * MILLIS_PER_MINUTE
const val MILLIS_PER_DAY = 24L * MILLIS_PER_HOUR

data class SolutionPackage(
  val id: String,
  val title: String,
  val titleHindi: String = "",
  val durationDays: Int,
  val durationLabel: String,
  val durationLabelHindi: String = "",
  val priceLabel: String,
  val amountInr: Int,
  val recommended: Boolean = false,
)

val SOLUTION_PACKAGES = listOf(
  SolutionPackage(
    id = "starter",
    title = "1. Starter Pack · 2 Weeks",
    titleHindi = "1. स्टार्टर पैक · 2 सप्ताह",
    durationDays = 14,
    durationLabel = "14 days clock",
    durationLabelHindi = "14 दिनों की अवधि",
    priceLabel = "Rs 200",
    amountInr = 200,
    recommended = true,
  ),
  SolutionPackage(
    id = "one_month",
    title = "2. One Month Pack",
    titleHindi = "2. एक माह का पैक",
    durationDays = 28,
    durationLabel = "28 days clock",
    durationLabelHindi = "28 दिनों की अवधि",
    priceLabel = "Rs 400",
    amountInr = 400,
  ),
  SolutionPackage(
    id = "three_months",
    title = "3. Three Months Pack",
    titleHindi = "3. तीन माह का पैक",
    durationDays = 84,
    durationLabel = "84 days clock (3 × 28 days)",
    durationLabelHindi = "84 दिनों की अवधि (3 × 28 दिन)",
    priceLabel = "Rs 1000",
    amountInr = 1000,
  ),
  SolutionPackage(
    id = "six_months",
    title = "4. Six Months Pack",
    titleHindi = "4. छह माह का पैक",
    durationDays = 168,
    durationLabel = "168 days clock (6 × 28 days)",
    durationLabelHindi = "168 दिनों की अवधि (6 × 28 दिन)",
    priceLabel = "Rs 1800",
    amountInr = 1800,
  ),
  SolutionPackage(
    id = "one_year",
    title = "5. One Year Pack",
    titleHindi = "5. एक वर्ष का पैक",
    durationDays = 365,
    durationLabel = "365 days clock (1 year)",
    durationLabelHindi = "365 दिनों की अवधि (1 वर्ष)",
    priceLabel = "Rs 3000",
    amountInr = 3000,
  ),
)

data class SolutionClockSnapshot(
  val totalMillis: Long,
  val elapsedMillis: Long,
  val remainingMillis: Long,
  val expiresAtMillis: Long,
  val daysLeft: Long,
  val hoursLeft: Long,
  val minutesLeft: Long,
  val secondsLeft: Long,
  val progress: Float,
  val isCompleted: Boolean,
) {
  val formattedCountdown: String
    get() = if (isCompleted) {
      "00d 00h 00m 00s"
    } else {
      String.format(
        Locale.US,
        "%02dd %02dh %02dm %02ds",
        daysLeft,
        hoursLeft,
        minutesLeft,
        secondsLeft,
      )
    }

  val compactCountdown: String
    get() = if (isCompleted) {
      "Completed"
    } else {
      String.format(
        Locale.US,
        "%dd %02dh %02dm %02ds left",
        daysLeft,
        hoursLeft,
        minutesLeft,
        secondsLeft,
      )
    }
}

const val GPAY_NUMBER = "9855892912"
const val RECIPIENT_UPI_ID = "888healthcaresystems@okicici"

object SolutionClockCalculator {
  fun snapshot(
    confirmedAtMillis: Long,
    durationDays: Int,
    nowMillis: Long,
  ): SolutionClockSnapshot {
    val safeDays = durationDays.coerceAtLeast(1)
    val totalMillis = safeDays * MILLIS_PER_DAY
    val expiresAtMillis = confirmedAtMillis + totalMillis
    val elapsedMillis = (nowMillis - confirmedAtMillis).coerceIn(0L, totalMillis)
    val remainingMillis = (expiresAtMillis - nowMillis).coerceAtLeast(0L)
    val isCompleted = remainingMillis <= 0L

    val daysLeft = remainingMillis / MILLIS_PER_DAY
    val hoursLeft = (remainingMillis % MILLIS_PER_DAY) / MILLIS_PER_HOUR
    val minutesLeft = (remainingMillis % MILLIS_PER_HOUR) / MILLIS_PER_MINUTE
    val secondsLeft = (remainingMillis % MILLIS_PER_MINUTE) / MILLIS_PER_SECOND
    val progress = (elapsedMillis.toFloat() / totalMillis.toFloat()).coerceIn(0f, 1f)

    return SolutionClockSnapshot(
      totalMillis = totalMillis,
      elapsedMillis = elapsedMillis,
      remainingMillis = remainingMillis,
      expiresAtMillis = expiresAtMillis,
      daysLeft = daysLeft,
      hoursLeft = hoursLeft,
      minutesLeft = minutesLeft,
      secondsLeft = secondsLeft,
      progress = progress,
      isCompleted = isCompleted,
    )
  }

  fun formatDateTime(millis: Long): String {
    val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    return sdf.format(Date(millis))
  }

  fun formatDate(millis: Long): String {
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    return sdf.format(Date(millis))
  }

  fun buildConfirmationMessage(entry: WaitingListEntity): String {
    val startMillis = entry.confirmedAtMillis ?: System.currentTimeMillis()
    val endMillis = startMillis + entry.durationDays.coerceAtLeast(1) * MILLIS_PER_DAY
    return buildString {
      appendLine("Namaste ${entry.personName},")
      appendLine()
      appendLine("Your Sure Shot Solution Package (${entry.packageTitle} · ${entry.priceLabel}) has been CONFIRMED.")
      if (entry.paymentConfirmed) {
        val refPart = if (entry.paymentReference.isNotBlank()) " (${entry.paymentReference})" else ""
        appendLine("GPay Payment: Confirmed at $RECIPIENT_UPI_ID / ${entry.gpayNumber}$refPart")
      }
      appendLine()
      appendLine("Birth Details: ${entry.birthDetails}")
      if (entry.concernsSummary.isNotBlank()) {
        appendLine("Concerns: ${entry.concernsSummary}")
      }
      appendLine("Solution Scope: 9 planets in 12 rashis & 9 planets in 108 steps")
      appendLine("Start Time: ${formatDateTime(startMillis)}")
      appendLine("Completion Time: ${formatDateTime(endMillis)} (${entry.durationDays} days)")
      appendLine()
      appendLine("Your ${entry.durationDays}-day solution clock has started now. Carefully watch this time period — after completion you will surely feel the difference.")
      appendLine()
      appendLine("With the grace of the Omnipresent,")
      appendLine("Dr. Bhuvnesh Gupta")
      append("May God Bless You")
    }
  }
}

data class PackageLockStatus(
  val entry: WaitingListEntity,
  val startMillis: Long,
  val isConfirmedClock: Boolean,
  val clock: SolutionClockSnapshot,
) {
  val unlockDateTimeLabel: String
    get() = SolutionClockCalculator.formatDateTime(clock.expiresAtMillis)

  val unlockDateLabel: String
    get() = SolutionClockCalculator.formatDate(clock.expiresAtMillis)
}

object PackageLockHelper {
  fun isVastuEntry(entry: WaitingListEntity): Boolean =
    entry.vastuRecordId >= 0L ||
      entry.notes.trimStart().startsWith("VASTU TREATMENT REQUEST", ignoreCase = true) ||
      entry.concernsSummary.equals("Vastu Treatment", ignoreCase = true)

  fun kundliLockForChart(
    chartId: Long,
    isCurrentSky: Boolean,
    waitingListEntries: List<WaitingListEntity>,
    nowMillis: Long,
  ): PackageLockStatus? {
    if (isCurrentSky || chartId <= 0L) return null
    val matching = waitingListEntries.filter { !isVastuEntry(it) && it.chartId == chartId }
    return latestActiveLock(matching, nowMillis)
  }

  fun vastuLockForRecord(
    vastuRecordId: Long,
    waitingListEntries: List<WaitingListEntity>,
    nowMillis: Long,
  ): PackageLockStatus? {
    if (vastuRecordId <= 0L) return null
    val matching = waitingListEntries.filter { isVastuEntry(it) && it.vastuRecordId == vastuRecordId }
    return latestActiveLock(matching, nowMillis)
  }

  fun vastuLockForForm(
    vastuRecordId: Long,
    personName: String,
    houseNo: String,
    contactNumber: String,
    waitingListEntries: List<WaitingListEntity>,
    nowMillis: Long,
  ): PackageLockStatus? {
    val cleanName = personName.trim()
    val cleanHouseNo = houseNo.trim()
    val phoneDigits = contactNumber.filter(Char::isDigit)

    val matching = waitingListEntries.filter { entry ->
      if (!isVastuEntry(entry)) return@filter false
      if (vastuRecordId > 0L && entry.vastuRecordId == vastuRecordId) return@filter true
      if (vastuRecordId > 0L && entry.vastuRecordId > 0L) return@filter false
      if (cleanName.isBlank()) return@filter false
      if (!entry.personName.trim().equals(cleanName, ignoreCase = true)) return@filter false
      when {
        cleanHouseNo.isNotBlank() ->
          entry.birthDetails.contains(cleanHouseNo, ignoreCase = true) ||
            entry.notes.contains(cleanHouseNo, ignoreCase = true)
        phoneDigits.length >= 7 ->
          entry.phoneNumber.filter(Char::isDigit).endsWith(phoneDigits.takeLast(7))
        else -> true
      }
    }
    return latestActiveLock(matching, nowMillis)
  }

  private fun latestActiveLock(
    entries: List<WaitingListEntity>,
    nowMillis: Long,
  ): PackageLockStatus? {
    return entries
      .map { entry ->
        val confirmed = entry.isConfirmed && entry.confirmedAtMillis != null
        val startMillis = if (confirmed) entry.confirmedAtMillis!! else entry.registeredAtMillis
        val snapshot = SolutionClockCalculator.snapshot(
          confirmedAtMillis = startMillis,
          durationDays = entry.durationDays,
          nowMillis = nowMillis,
        )
        PackageLockStatus(
          entry = entry,
          startMillis = startMillis,
          isConfirmedClock = confirmed,
          clock = snapshot,
        )
      }
      .filter { !it.clock.isCompleted }
      .maxByOrNull { it.clock.expiresAtMillis }
  }
}

