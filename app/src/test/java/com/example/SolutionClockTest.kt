package com.example

import com.example.astrology.MILLIS_PER_DAY
import com.example.astrology.MILLIS_PER_HOUR
import com.example.astrology.MILLIS_PER_MINUTE
import com.example.astrology.MILLIS_PER_SECOND
import com.example.astrology.SOLUTION_PACKAGES
import com.example.astrology.SolutionClockCalculator
import com.example.data.WaitingListEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SolutionClockTest {

  @Test
  fun packageDurationsMatchExpectedSchedule() {
    val byId = SOLUTION_PACKAGES.associateBy { it.id }
    assertEquals(14, byId["starter"]?.durationDays)
    assertEquals(28, byId["one_month"]?.durationDays)
    assertEquals(84, byId["three_months"]?.durationDays)
    assertEquals(168, byId["six_months"]?.durationDays)
    assertEquals(365, byId["one_year"]?.durationDays)
  }

  @Test
  fun starterClockCountsDown14DaysAccurately() {
    val confirmedAt = 1_700_000_000_000L
    val now = confirmedAt + 2 * MILLIS_PER_HOUR + 15 * MILLIS_PER_MINUTE + 30 * MILLIS_PER_SECOND

    val snap = SolutionClockCalculator.snapshot(confirmedAt, durationDays = 14, nowMillis = now)

    assertFalse(snap.isCompleted)
    assertEquals(13L, snap.daysLeft)
    assertEquals(21L, snap.hoursLeft)
    assertEquals(44L, snap.minutesLeft)
    assertEquals(30L, snap.secondsLeft)
    assertEquals("13d 21h 44m 30s", snap.formattedCountdown)
  }

  @Test
  fun oneMonthClockMarksCompletedAfter28Days() {
    val confirmedAt = 1_700_000_000_000L
    val now = confirmedAt + 28 * MILLIS_PER_DAY + 5_000L

    val snap = SolutionClockCalculator.snapshot(confirmedAt, durationDays = 28, nowMillis = now)

    assertTrue(snap.isCompleted)
    assertEquals(0L, snap.remainingMillis)
    assertEquals(1f, snap.progress, 0.0001f)
    assertEquals("Completed", snap.compactCountdown)
  }

  @Test
  fun confirmationMessageIncludesCoreFieldsAndBlessing() {
    val entry = WaitingListEntity(
      id = 7L,
      chartId = 3L,
      personName = "Aarav Sharma",
      birthDetails = "15 Aug 1995, 08:30 · Jaipur",
      packageId = "one_month",
      packageTitle = "2. One Month Pack",
      priceLabel = "Rs 400",
      durationDays = 28,
      phoneNumber = "9876543210",
      whatsappNumber = "9876543210",
      emailAddress = "aarav@example.com",
      registeredAtMillis = 1_700_000_000_000L,
      isConfirmed = true,
      confirmedAtMillis = 1_700_003_600_000L,
      paymentConfirmed = true,
      paymentConfirmedAtMillis = 1_700_000_500_000L,
      paymentReference = "UTR123456",
      gpayNumber = "9855892912",
    )

    val message = SolutionClockCalculator.buildConfirmationMessage(entry)

    assertTrue(message.contains("Aarav Sharma"))
    assertTrue(message.contains("2. One Month Pack"))
    assertTrue(message.contains("28 days"))
    assertTrue(message.contains("9855892912"))
    assertTrue(message.contains("UTR123456"))
    assertTrue(message.contains("9 planets in 12 rashis"))
    assertTrue(message.contains("108 steps"))
    assertTrue(message.contains("May God Bless You"))
  }
}
