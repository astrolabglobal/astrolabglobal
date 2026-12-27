package com.example.astrology

import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

enum class GiftBonusTicketStatus(val label: String) {
  PENDING("Pending"),
  RESOLVED("Resolved · Paid"),
}

data class GiftBonusTicket(
  val id: String = UUID.randomUUID().toString(),
  val ticketNumber: String,
  val clientName: String,
  val groupId: String,
  val promoterId: String,
  val clientEmail: String,
  val whatsappNumber: String,
  val requestedAmountInr: Int,
  val couponCodesSummary: String,
  val clientUpiId: String = "",
  val clientNote: String = "",
  val status: GiftBonusTicketStatus = GiftBonusTicketStatus.PENDING,
  val paymentUpiRefNo: String = "",
  val createdAtMillis: Long = System.currentTimeMillis(),
  val resolvedAtMillis: Long? = null,
) {
  fun toJson(): JSONObject = JSONObject().apply {
    put("id", id)
    put("ticketNumber", ticketNumber)
    put("clientName", clientName)
    put("groupId", groupId)
    put("promoterId", promoterId)
    put("clientEmail", clientEmail)
    put("whatsappNumber", whatsappNumber)
    put("requestedAmountInr", requestedAmountInr)
    put("couponCodesSummary", couponCodesSummary)
    put("clientUpiId", clientUpiId)
    put("clientNote", clientNote)
    put("status", status.name)
    put("paymentUpiRefNo", paymentUpiRefNo)
    put("createdAtMillis", createdAtMillis)
    if (resolvedAtMillis != null) put("resolvedAtMillis", resolvedAtMillis)
  }

  companion object {
    fun fromJson(obj: JSONObject): GiftBonusTicket {
      val statusRaw = obj.optString("status", GiftBonusTicketStatus.PENDING.name)
      val status = GiftBonusTicketStatus.entries.firstOrNull { it.name == statusRaw }
        ?: GiftBonusTicketStatus.PENDING
      val resolvedVal = if (obj.has("resolvedAtMillis") && !obj.isNull("resolvedAtMillis")) {
        obj.optLong("resolvedAtMillis").takeIf { it > 0L }
      } else {
        null
      }
      return GiftBonusTicket(
        id = obj.optString("id").ifBlank { UUID.randomUUID().toString() },
        ticketNumber = obj.optString("ticketNumber"),
        clientName = obj.optString("clientName"),
        groupId = obj.optString("groupId"),
        promoterId = obj.optString("promoterId"),
        clientEmail = obj.optString("clientEmail"),
        whatsappNumber = obj.optString("whatsappNumber"),
        requestedAmountInr = obj.optInt("requestedAmountInr", 0),
        couponCodesSummary = obj.optString("couponCodesSummary"),
        clientUpiId = obj.optString("clientUpiId"),
        clientNote = obj.optString("clientNote"),
        status = status,
        paymentUpiRefNo = obj.optString("paymentUpiRefNo"),
        createdAtMillis = obj.optLong("createdAtMillis", System.currentTimeMillis()),
        resolvedAtMillis = resolvedVal,
      )
    }

    fun generateTicketNumber(existingCount: Int, nowMillis: Long = System.currentTimeMillis()): String {
      val suffix = ((nowMillis / 1000L) % 10000L).toString().padStart(4, '0')
      val seq = (existingCount + 1).toString().padStart(3, '0')
      return "GB-$seq-$suffix"
    }

    fun encodeList(list: List<GiftBonusTicket>): String {
      val arr = JSONArray()
      list.forEach { arr.put(it.toJson()) }
      return arr.toString()
    }

    fun decodeList(raw: String): List<GiftBonusTicket> {
      if (raw.isBlank()) return emptyList()
      return try {
        val arr = JSONArray(raw)
        buildList(arr.length()) {
          for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            add(fromJson(obj))
          }
        }
      } catch (_: Exception) {
        emptyList()
      }
    }

    fun buildPaymentWhatsAppMessage(ticket: GiftBonusTicket): String = buildString {
      append("Namaste ${ticket.clientName},\n")
      append("Your Astrolab△E Gift Bonus Request (${ticket.ticketNumber}) has been RESOLVED & PAID!\n\n")
      append("• Promoter ID: ${ticket.promoterId.ifBlank { "N/A" }}\n")
      append("• Group ID: ${ticket.groupId.ifBlank { "N/A" }}\n")
      append("• Amount Paid: Rs ${ticket.requestedAmountInr}\n")
      append("• Payment UPI Ref No: ${ticket.paymentUpiRefNo}\n")
      if (ticket.couponCodesSummary.isNotBlank()) {
        append("• Coupons: ${ticket.couponCodesSummary}\n")
      }
      if (ticket.resolvedAtMillis != null) {
        append("• Paid On: ${SolutionClockCalculator.formatDateTime(ticket.resolvedAtMillis)}\n")
      }
      append("\nThis UPI Ref No has been locked in Master DB. Thank you for being a valued Astrolab△E Promoter! May God Bless You.")
    }
  }
}
