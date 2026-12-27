package com.example.astrology

import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class DiscountSchemeConfig(
  val isActive: Boolean = false,
  val fromDateMillis: Long = 0L,
  val toDateMillis: Long = 0L,
  val discountPercent: Int = 50,
  val activatedAtMillis: Long = 0L,
) {
  val safeDiscountPercent: Int
    get() = discountPercent.coerceIn(1, 95)

  fun isCurrentlyEligible(nowMillis: Long = System.currentTimeMillis()): Boolean {
    if (!isActive) return false
    val startOk = fromDateMillis <= 0L || nowMillis >= startOfDay(fromDateMillis)
    val endOk = toDateMillis <= 0L || nowMillis <= endOfDay(toDateMillis)
    return startOk && endOk
  }

  fun statusSummary(nowMillis: Long = System.currentTimeMillis()): String {
    if (!isActive) return "Scheme Inactive"
    val fromLabel = if (fromDateMillis > 0L) formatDate(fromDateMillis) else "Now"
    val toLabel = if (toDateMillis > 0L) formatDate(toDateMillis) else "Open"
    val live = if (isCurrentlyEligible(nowMillis)) "ACTIVE" else "OUTSIDE DATE WINDOW"
    return "$live · ${safeDiscountPercent}% OFF · $fromLabel to $toLabel"
  }

  fun encode(): String = JSONObject().apply {
    put("isActive", isActive)
    put("fromDateMillis", fromDateMillis)
    put("toDateMillis", toDateMillis)
    put("discountPercent", safeDiscountPercent)
    put("activatedAtMillis", activatedAtMillis)
  }.toString()

  companion object {
    fun decode(raw: String): DiscountSchemeConfig {
      if (raw.isBlank()) return DiscountSchemeConfig()
      return runCatching {
        val obj = JSONObject(raw)
        DiscountSchemeConfig(
          isActive = obj.optBoolean("isActive", false),
          fromDateMillis = obj.optLong("fromDateMillis", 0L),
          toDateMillis = obj.optLong("toDateMillis", 0L),
          discountPercent = obj.optInt("discountPercent", 50).coerceIn(1, 95),
          activatedAtMillis = obj.optLong("activatedAtMillis", 0L),
        )
      }.getOrDefault(DiscountSchemeConfig())
    }

    fun formatDate(millis: Long): String {
      if (millis <= 0L) return "Select Date"
      return SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(millis))
    }

    fun startOfDay(millis: Long): Long {
      val cal = Calendar.getInstance().apply {
        timeInMillis = millis
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
      }
      return cal.timeInMillis
    }

    fun endOfDay(millis: Long): Long {
      val cal = Calendar.getInstance().apply {
        timeInMillis = millis
        set(Calendar.HOUR_OF_DAY, 23)
        set(Calendar.MINUTE, 59)
        set(Calendar.SECOND, 59)
        set(Calendar.MILLISECOND, 999)
      }
      return cal.timeInMillis
    }
  }
}
