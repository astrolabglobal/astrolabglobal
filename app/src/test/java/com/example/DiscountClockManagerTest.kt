package com.example

import com.example.astrology.DISCOUNT_WINDOW_MILLIS
import com.example.astrology.DiscountClockCalculator
import com.example.astrology.DiscountPhase
import com.example.astrology.DiscountState
import com.example.astrology.SOLUTION_PACKAGES
import com.example.astrology.withFiftyPercentDiscount
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DiscountClockManagerTest {

  private val t0 = 1_700_000_000_000L

  @Test
  fun fiveSavesWithin24HoursUnlocksFiftyPercentDiscount() {
    var state = DiscountState()
    repeat(4) { i ->
      state = DiscountClockCalculator.onDataSaved(state, t0 + i * 60_000L)
      val snap = DiscountClockCalculator.evaluate(state, t0 + i * 60_000L)
      assertEquals(DiscountPhase.COLLECTING_SAVES, snap.phase)
      assertFalse(snap.isDiscountEligible)
      assertEquals(i + 1, snap.savedCount)
    }

    // 5th save inside 24h unlocks 50% OFF
    state = DiscountClockCalculator.onDataSaved(state, t0 + 5 * 60_000L)
    val unlocked = DiscountClockCalculator.evaluate(state, t0 + 5 * 60_000L)
    assertEquals(DiscountPhase.UNLOCKED_WAITING_FIRST_PAYMENT, unlocked.phase)
    assertTrue(unlocked.isDiscountEligible)
    assertEquals(5, unlocked.discountedPaymentsRemaining)
  }

  @Test
  fun expiredSaveWindowResetsOnNextSave() {
    var state = DiscountClockCalculator.onDataSaved(DiscountState(), t0)
    state = DiscountClockCalculator.onDataSaved(state, t0 + 1_000L)
    assertEquals(2, state.savedCount)

    val after24h = t0 + DISCOUNT_WINDOW_MILLIS + 1_000L
    val expired = DiscountClockCalculator.evaluate(state, after24h)
    assertEquals(DiscountPhase.EXPIRED_SAVES_WINDOW, expired.phase)
    assertFalse(expired.isDiscountEligible)

    state = DiscountClockCalculator.onDataSaved(state, after24h)
    val restarted = DiscountClockCalculator.evaluate(state, after24h)
    assertEquals(DiscountPhase.COLLECTING_SAVES, restarted.phase)
    assertEquals(1, restarted.savedCount)
  }

  @Test
  fun firstDiscountedPaymentStarts24HourWindowAndCapsAtFive() {
    var state = DiscountState(firstSaveAtMillis = t0, savedCount = 5, unlocked = true)
    val payStart = t0 + 3600_000L

    state = DiscountClockCalculator.onDiscountedPaymentCompleted(state, payStart)
    val snap1 = DiscountClockCalculator.evaluate(state, payStart + 10_000L)
    assertEquals(DiscountPhase.DISCOUNT_PAYMENT_WINDOW_ACTIVE, snap1.phase)
    assertTrue(snap1.isDiscountEligible)
    assertEquals(1, snap1.discountedPaymentsCount)
    assertEquals(4, snap1.discountedPaymentsRemaining)

    repeat(4) { i ->
      state = DiscountClockCalculator.onDiscountedPaymentCompleted(state, payStart + (i + 1) * 60_000L)
    }
    val completed = DiscountClockCalculator.evaluate(state, payStart + 5 * 60_000L)
    assertEquals(DiscountPhase.COMPLETED_MAX_PAYMENTS, completed.phase)
    assertFalse(completed.isDiscountEligible)
  }

  @Test
  fun paymentWindowExpiresAfter24HoursFromFirstDiscountedPayment() {
    var state = DiscountState(firstSaveAtMillis = t0, savedCount = 5, unlocked = true)
    val payStart = t0 + 2 * 3600_000L
    state = DiscountClockCalculator.onDiscountedPaymentCompleted(state, payStart)

    val expired = DiscountClockCalculator.evaluate(state, payStart + DISCOUNT_WINDOW_MILLIS + 1L)
    assertEquals(DiscountPhase.EXPIRED_PAYMENT_WINDOW, expired.phase)
    assertFalse(expired.isDiscountEligible)
  }

  @Test
  fun fiftyPercentDiscountHalvesAllPackagePrices() {
    val discounted = SOLUTION_PACKAGES.map { it.withFiftyPercentDiscount() }
    assertEquals(listOf(100, 200, 500, 900, 1500), discounted.map { it.amountInr })
    assertEquals(listOf("Rs 100", "Rs 200", "Rs 500", "Rs 900", "Rs 1500"), discounted.map { it.priceLabel })
  }
}

