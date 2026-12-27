package com.example.astrology

import java.net.URLEncoder
import java.util.Locale

const val GPAY_PACKAGE_NAME = "com.google.android.apps.nbu.paisa.user"

enum class UpiPaymentStatus {
  SUCCESS,
  SUBMITTED,
  FAILURE,
  CANCELLED,
  UNKNOWN,
}

data class UpiPaymentResult(
  val status: UpiPaymentStatus,
  val txnId: String = "",
  val approvalRef: String = "",
  val rawResponse: String = "",
) {
  val referenceLabel: String
    get() = txnId.ifBlank { approvalRef }
}

/**
 * Builds standard NPCI UPI deep-link URIs and strictly parses activity results returned
 * by Google Pay / UPI apps. Does NOT allow self-confirmation without a real app response.
 */
object UpiPaymentHelper {
  private val UPI_ID_REGEX = Regex("^[A-Za-z0-9._-]{2,256}@[A-Za-z]{2,64}$")

  fun isValidUpiId(raw: String): Boolean {
    return UPI_ID_REGEX.matches(raw.trim())
  }

  fun buildUpiUriString(
    upiId: String,
    payeeName: String,
    amountInr: Int,
    note: String,
    txnRef: String,
  ): String {
    val cleanUpi = upiId.trim()
    val formattedAmount = String.format(Locale.US, "%d.00", amountInr.coerceAtLeast(1))
    val encName = enc(payeeName.trim().ifBlank { "Solution Service" })
    val encNote = enc(note.trim().ifBlank { "Solution Package" })
    val encRef = enc(txnRef.trim())
    return "upi://pay?pa=$cleanUpi&pn=$encName&tr=$encRef&tn=$encNote&am=$formattedAmount&cu=INR"
  }

  fun parseResponse(
    resultOk: Boolean,
    responseExtra: String?,
    fallbackStatusExtra: String? = null,
    fallbackTxnId: String? = null,
  ): UpiPaymentResult {
    val raw = responseExtra?.trim().orEmpty()
    val pairs = parseKeyValuePairs(raw)

    val statusStr = (
      pairs["status"]
        ?: fallbackStatusExtra?.trim()
        ?: ""
      ).uppercase(Locale.US)

    val txnId = pairs["txnid"].orEmpty().ifBlank { fallbackTxnId?.trim().orEmpty() }
    val approvalRef = pairs["approvalrefno"].orEmpty().ifBlank { pairs["txnref"].orEmpty() }

    val status = when {
      !resultOk && raw.isEmpty() && statusStr.isEmpty() -> UpiPaymentStatus.CANCELLED
      resultOk && statusStr == "SUCCESS" -> UpiPaymentStatus.SUCCESS
      statusStr == "SUBMITTED" || statusStr == "PENDING" -> UpiPaymentStatus.SUBMITTED
      statusStr == "FAILURE" || statusStr == "FAILED" -> UpiPaymentStatus.FAILURE
      !resultOk -> UpiPaymentStatus.CANCELLED
      else -> UpiPaymentStatus.UNKNOWN
    }

    return UpiPaymentResult(
      status = status,
      txnId = txnId,
      approvalRef = approvalRef,
      rawResponse = raw,
    )
  }

  private fun parseKeyValuePairs(raw: String): Map<String, String> {
    if (raw.isBlank()) return emptyMap()
    val map = mutableMapOf<String, String>()
    for (part in raw.split("&")) {
      val idx = part.indexOf('=')
      if (idx > 0) {
        val key = part.substring(0, idx).trim().lowercase(Locale.US)
        val value = part.substring(idx + 1).trim()
        map[key] = value
      }
    }
    return map
  }

  private fun enc(value: String): String = URLEncoder.encode(value, "UTF-8")
}
