package com.example.astrology

import java.util.Locale

const val REQUIRED_SAVES_FOR_DISCOUNT = 5
const val MAX_DISCOUNTED_PAYMENTS = 5
const val DISCOUNT_WINDOW_MILLIS = 24L * MILLIS_PER_HOUR
const val DISCOUNT_PERCENT = 50

data class DiscountState(
  val firstSaveAtMillis: Long = 0L,
  val savedCount: Int = 0,
  val unlocked: Boolean = false,
  val firstDiscountedPaymentAtMillis: Long = 0L,
  val discountedPaymentsCount: Int = 0,
)

enum class DiscountPhase {
  NOT_STARTED,
  COLLECTING_SAVES,
  UNLOCKED_WAITING_FIRST_PAYMENT,
  DISCOUNT_PAYMENT_WINDOW_ACTIVE,
  COMPLETED_MAX_PAYMENTS,
  EXPIRED_SAVES_WINDOW,
  EXPIRED_PAYMENT_WINDOW,
}

data class DiscountSnapshot(
  val phase: DiscountPhase,
  val isDiscountEligible: Boolean,
  val savedCount: Int,
  val savesRemaining: Int,
  val discountedPaymentsCount: Int,
  val discountedPaymentsRemaining: Int,
  val activeClockRemainingMillis: Long,
  val windowExpiresAtMillis: Long,
) {
  val formattedClock: String
    get() = formatHms(activeClockRemainingMillis)

  val saveProgress: Float
    get() = (savedCount.toFloat() / REQUIRED_SAVES_FOR_DISCOUNT.toFloat()).coerceIn(0f, 1f)

  val paymentProgress: Float
    get() = (discountedPaymentsCount.toFloat() / MAX_DISCOUNTED_PAYMENTS.toFloat()).coerceIn(0f, 1f)

  private fun formatHms(millis: Long): String {
    val rem = millis.coerceAtLeast(0L)
    val hours = rem / MILLIS_PER_HOUR
    val minutes = (rem % MILLIS_PER_HOUR) / MILLIS_PER_MINUTE
    val seconds = (rem % MILLIS_PER_MINUTE) / MILLIS_PER_SECOND
    return String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
  }
}

fun SolutionPackage.withPercentDiscount(percent: Int): SolutionPackage {
  val safePercent = percent.coerceIn(0, 95)
  val discountedAmount = (amountInr * (100 - safePercent)) / 100
  return copy(
    amountInr = discountedAmount,
    priceLabel = "Rs $discountedAmount",
  )
}

fun SolutionPackage.withFiftyPercentDiscount(): SolutionPackage =
  withPercentDiscount(DISCOUNT_PERCENT)

object DiscountClockCalculator {
  fun evaluate(state: DiscountState, nowMillis: Long): DiscountSnapshot {
    if (state.unlocked) {
      if (state.discountedPaymentsCount >= MAX_DISCOUNTED_PAYMENTS) {
        return DiscountSnapshot(
          phase = DiscountPhase.COMPLETED_MAX_PAYMENTS,
          isDiscountEligible = false,
          savedCount = state.savedCount.coerceAtLeast(REQUIRED_SAVES_FOR_DISCOUNT),
          savesRemaining = 0,
          discountedPaymentsCount = state.discountedPaymentsCount,
          discountedPaymentsRemaining = 0,
          activeClockRemainingMillis = 0L,
          windowExpiresAtMillis = 0L,
        )
      }

      if (state.firstDiscountedPaymentAtMillis <= 0L) {
        return DiscountSnapshot(
          phase = DiscountPhase.UNLOCKED_WAITING_FIRST_PAYMENT,
          isDiscountEligible = true,
          savedCount = state.savedCount.coerceAtLeast(REQUIRED_SAVES_FOR_DISCOUNT),
          savesRemaining = 0,
          discountedPaymentsCount = 0,
          discountedPaymentsRemaining = MAX_DISCOUNTED_PAYMENTS,
          activeClockRemainingMillis = DISCOUNT_WINDOW_MILLIS,
          windowExpiresAtMillis = 0L,
        )
      }

      val expiresAt = state.firstDiscountedPaymentAtMillis + DISCOUNT_WINDOW_MILLIS
      val remaining = (expiresAt - nowMillis).coerceAtLeast(0L)
      return if (remaining > 0L) {
        DiscountSnapshot(
          phase = DiscountPhase.DISCOUNT_PAYMENT_WINDOW_ACTIVE,
          isDiscountEligible = true,
          savedCount = state.savedCount.coerceAtLeast(REQUIRED_SAVES_FOR_DISCOUNT),
          savesRemaining = 0,
          discountedPaymentsCount = state.discountedPaymentsCount,
          discountedPaymentsRemaining = (MAX_DISCOUNTED_PAYMENTS - state.discountedPaymentsCount).coerceAtLeast(0),
          activeClockRemainingMillis = remaining,
          windowExpiresAtMillis = expiresAt,
        )
      } else {
        DiscountSnapshot(
          phase = DiscountPhase.EXPIRED_PAYMENT_WINDOW,
          isDiscountEligible = false,
          savedCount = state.savedCount.coerceAtLeast(REQUIRED_SAVES_FOR_DISCOUNT),
          savesRemaining = 0,
          discountedPaymentsCount = state.discountedPaymentsCount,
          discountedPaymentsRemaining = 0,
          activeClockRemainingMillis = 0L,
          windowExpiresAtMillis = expiresAt,
        )
      }
    }

    if (state.firstSaveAtMillis <= 0L || state.savedCount <= 0) {
      return DiscountSnapshot(
        phase = DiscountPhase.NOT_STARTED,
        isDiscountEligible = false,
        savedCount = 0,
        savesRemaining = REQUIRED_SAVES_FOR_DISCOUNT,
        discountedPaymentsCount = 0,
        discountedPaymentsRemaining = MAX_DISCOUNTED_PAYMENTS,
        activeClockRemainingMillis = DISCOUNT_WINDOW_MILLIS,
        windowExpiresAtMillis = 0L,
      )
    }

    val expiresAt = state.firstSaveAtMillis + DISCOUNT_WINDOW_MILLIS
    val remaining = (expiresAt - nowMillis).coerceAtLeast(0L)
    return if (remaining > 0L) {
      DiscountSnapshot(
        phase = DiscountPhase.COLLECTING_SAVES,
        isDiscountEligible = false,
        savedCount = state.savedCount,
        savesRemaining = (REQUIRED_SAVES_FOR_DISCOUNT - state.savedCount).coerceAtLeast(0),
        discountedPaymentsCount = 0,
        discountedPaymentsRemaining = MAX_DISCOUNTED_PAYMENTS,
        activeClockRemainingMillis = remaining,
        windowExpiresAtMillis = expiresAt,
      )
    } else {
      DiscountSnapshot(
        phase = DiscountPhase.EXPIRED_SAVES_WINDOW,
        isDiscountEligible = false,
        savedCount = 0,
        savesRemaining = REQUIRED_SAVES_FOR_DISCOUNT,
        discountedPaymentsCount = 0,
        discountedPaymentsRemaining = MAX_DISCOUNTED_PAYMENTS,
        activeClockRemainingMillis = 0L,
        windowExpiresAtMillis = expiresAt,
      )
    }
  }

  /**
   * Called whenever a user saves a new Kundli OR saves Vastu main door data.
   * Starts the 24-hour clock on the 1st save and unlocks 50% OFF after 5 saves inside 24h.
   */
  fun onDataSaved(state: DiscountState, nowMillis: Long): DiscountState {
    val current = evaluate(state, nowMillis)
    return when (current.phase) {
      DiscountPhase.UNLOCKED_WAITING_FIRST_PAYMENT,
      DiscountPhase.DISCOUNT_PAYMENT_WINDOW_ACTIVE,
      -> state

      DiscountPhase.COLLECTING_SAVES -> {
        val nextCount = state.savedCount + 1
        state.copy(
          savedCount = nextCount,
          unlocked = nextCount >= REQUIRED_SAVES_FOR_DISCOUNT,
        )
      }

      DiscountPhase.NOT_STARTED,
      DiscountPhase.EXPIRED_SAVES_WINDOW,
      DiscountPhase.EXPIRED_PAYMENT_WINDOW,
      DiscountPhase.COMPLETED_MAX_PAYMENTS,
      -> DiscountState(
        firstSaveAtMillis = nowMillis,
        savedCount = 1,
        unlocked = false,
        firstDiscountedPaymentAtMillis = 0L,
        discountedPaymentsCount = 0,
      )
    }
  }

  /**
   * Called when a package order is submitted while 50% discount eligibility is active.
   * Starts the Stage-2 24h payment clock on the 1st discounted payment and caps at 5 packages.
   */
  fun onDiscountedPaymentCompleted(state: DiscountState, nowMillis: Long): DiscountState {
    val current = evaluate(state, nowMillis)
    if (!current.isDiscountEligible) return state

    val startMillis = if (state.firstDiscountedPaymentAtMillis <= 0L) {
      nowMillis
    } else {
      state.firstDiscountedPaymentAtMillis
    }
    val nextPaidCount = (state.discountedPaymentsCount + 1).coerceAtMost(MAX_DISCOUNTED_PAYMENTS)
    return state.copy(
      firstDiscountedPaymentAtMillis = startMillis,
      discountedPaymentsCount = nextPaidCount,
    )
  }
}
