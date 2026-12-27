package com.example.astrology

import com.example.data.ManualUpiRecordEntity
import com.example.data.WaitingListEntity
import org.json.JSONArray
import org.json.JSONObject

data class MasterDbBackupPayload(
  val version: Int = 1,
  val exportedAtMillis: Long = System.currentTimeMillis(),
  val waitingListEntries: List<WaitingListEntity> = emptyList(),
  val manualUpiRecords: List<ManualUpiRecordEntity> = emptyList(),
  val giftBonusTickets: List<GiftBonusTicket> = emptyList(),
  val lockedUpiRefs: Set<String> = emptySet(),
  val savedPredictiveReports: List<SavedPredictiveReport> = emptyList(),
)

/**
 * Serializes and deserializes Master Database records (waiting list entries, manual UPI records,
 * gift bonus tickets, and locked UPI reference numbers) to/from a portable JSON backup file.
 */
object MasterDbBackupHelper {
  private const val BACKUP_FORMAT = "astrolabe_master_db_backup"
  private const val BACKUP_VERSION = 1

  fun exportToJson(
    entries: List<WaitingListEntity>,
    manualUpiRecords: List<ManualUpiRecordEntity>,
    giftBonusTickets: List<GiftBonusTicket>,
    lockedUpiRefs: Set<String>,
    savedPredictiveReports: List<SavedPredictiveReport> = emptyList(),
    nowMillis: Long = System.currentTimeMillis(),
  ): String {
    val root = JSONObject().apply {
      put("format", BACKUP_FORMAT)
      put("version", BACKUP_VERSION)
      put("exportedAtMillis", nowMillis)

      val entriesArr = JSONArray()
      entries.forEach { e ->
        entriesArr.put(
          JSONObject().apply {
            put("id", e.id)
            put("chartId", e.chartId)
            put("personName", e.personName)
            put("birthDetails", e.birthDetails)
            put("packageId", e.packageId)
            put("packageTitle", e.packageTitle)
            put("priceLabel", e.priceLabel)
            put("durationDays", e.durationDays)
            put("phoneNumber", e.phoneNumber)
            put("whatsappNumber", e.whatsappNumber)
            put("emailAddress", e.emailAddress)
            put("registeredAtMillis", e.registeredAtMillis)
            put("isConfirmed", e.isConfirmed)
            if (e.confirmedAtMillis != null) put("confirmedAtMillis", e.confirmedAtMillis)
            put("concernsSummary", e.concernsSummary)
            put("notes", e.notes)
            put("paymentConfirmed", e.paymentConfirmed)
            if (e.paymentConfirmedAtMillis != null) put("paymentConfirmedAtMillis", e.paymentConfirmedAtMillis)
            put("paymentReference", e.paymentReference)
            put("gpayNumber", e.gpayNumber)
            put("isDuplicateRef", e.isDuplicateRef)
            if (e.serialNumber != null) put("serialNumber", e.serialNumber)
            put("vastuRecordId", e.vastuRecordId)
          },
        )
      }
      put("waitingListEntries", entriesArr)

      val upiArr = JSONArray()
      manualUpiRecords.forEach { r ->
        upiArr.put(
          JSONObject().apply {
            put("id", r.id)
            put("upiReference", r.upiReference)
            put("normalizedRef", r.normalizedRef)
            put("payerName", r.payerName)
            put("amountLabel", r.amountLabel)
            put("paymentDate", r.paymentDate)
            put("notes", r.notes)
            put("sourcePdfName", r.sourcePdfName)
            put("createdAtMillis", r.createdAtMillis)
          },
        )
      }
      put("manualUpiRecords", upiArr)

      val ticketArr = JSONArray()
      giftBonusTickets.forEach { t -> ticketArr.put(t.toJson()) }
      put("giftBonusTickets", ticketArr)

      val lockedArr = JSONArray()
      lockedUpiRefs.sorted().forEach { lockedArr.put(it) }
      put("lockedUpiRefs", lockedArr)

      val reportsArr = JSONArray()
      savedPredictiveReports.forEach { reportsArr.put(it.toJson()) }
      put("savedPredictiveReports", reportsArr)
    }
    return root.toString(2)
  }

  fun parseFromJson(rawJson: String): Result<MasterDbBackupPayload> {
    if (rawJson.isBlank()) {
      return Result.failure(IllegalArgumentException("Backup file is empty."))
    }
    return try {
      val root = JSONObject(rawJson)
      val entries = mutableListOf<WaitingListEntity>()
      val entriesArr = root.optJSONArray("waitingListEntries") ?: JSONArray()
      for (i in 0 until entriesArr.length()) {
        val o = entriesArr.optJSONObject(i) ?: continue
        entries.add(
          WaitingListEntity(
            id = 0L, // Auto-generate new Room id on restore to avoid clobbering unrelated rows
            chartId = o.optLong("chartId", -1L),
            personName = o.optString("personName"),
            birthDetails = o.optString("birthDetails"),
            packageId = o.optString("packageId"),
            packageTitle = o.optString("packageTitle"),
            priceLabel = o.optString("priceLabel"),
            durationDays = o.optInt("durationDays", 0),
            phoneNumber = o.optString("phoneNumber"),
            whatsappNumber = o.optString("whatsappNumber"),
            emailAddress = o.optString("emailAddress"),
            registeredAtMillis = o.optLong("registeredAtMillis", System.currentTimeMillis()),
            isConfirmed = o.optBoolean("isConfirmed", false),
            confirmedAtMillis = if (o.has("confirmedAtMillis") && !o.isNull("confirmedAtMillis")) o.optLong("confirmedAtMillis") else null,
            concernsSummary = o.optString("concernsSummary"),
            notes = o.optString("notes"),
            paymentConfirmed = o.optBoolean("paymentConfirmed", false),
            paymentConfirmedAtMillis = if (o.has("paymentConfirmedAtMillis") && !o.isNull("paymentConfirmedAtMillis")) o.optLong("paymentConfirmedAtMillis") else null,
            paymentReference = o.optString("paymentReference"),
            gpayNumber = o.optString("gpayNumber", GPAY_NUMBER),
            isDuplicateRef = o.optBoolean("isDuplicateRef", false),
            serialNumber = if (o.has("serialNumber") && !o.isNull("serialNumber")) o.optInt("serialNumber") else null,
            vastuRecordId = o.optLong("vastuRecordId", -1L),
          ),
        )
      }

      val manualRecords = mutableListOf<ManualUpiRecordEntity>()
      val upiArr = root.optJSONArray("manualUpiRecords") ?: JSONArray()
      for (i in 0 until upiArr.length()) {
        val o = upiArr.optJSONObject(i) ?: continue
        val ref = o.optString("upiReference")
        if (ref.isBlank()) continue
        manualRecords.add(
          ManualUpiRecordEntity(
            id = 0L,
            upiReference = ref,
            normalizedRef = o.optString("normalizedRef").ifBlank {
              PdfStatementMatcher.normalizeForSearch(PdfStatementMatcher.extractReferenceToken(ref))
            },
            payerName = o.optString("payerName"),
            amountLabel = o.optString("amountLabel"),
            paymentDate = o.optString("paymentDate"),
            notes = o.optString("notes"),
            sourcePdfName = o.optString("sourcePdfName"),
            createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis()),
          ),
        )
      }

      val tickets = mutableListOf<GiftBonusTicket>()
      val ticketArr = root.optJSONArray("giftBonusTickets") ?: JSONArray()
      for (i in 0 until ticketArr.length()) {
        val o = ticketArr.optJSONObject(i) ?: continue
        tickets.add(GiftBonusTicket.fromJson(o))
      }

      val lockedRefs = mutableSetOf<String>()
      val lockedArr = root.optJSONArray("lockedUpiRefs") ?: JSONArray()
      for (i in 0 until lockedArr.length()) {
        val norm = PdfStatementMatcher.normalizeForSearch(
          PdfStatementMatcher.extractReferenceToken(lockedArr.optString(i)),
        )
        if (norm.length >= 4) lockedRefs.add(norm)
      }

      val reports = mutableListOf<SavedPredictiveReport>()
      val reportsArr = root.optJSONArray("savedPredictiveReports") ?: JSONArray()
      for (i in 0 until reportsArr.length()) {
        val o = reportsArr.optJSONObject(i) ?: continue
        reports.add(SavedPredictiveReport.fromJson(o))
      }

      Result.success(
        MasterDbBackupPayload(
          version = root.optInt("version", BACKUP_VERSION),
          exportedAtMillis = root.optLong("exportedAtMillis", System.currentTimeMillis()),
          waitingListEntries = entries,
          manualUpiRecords = manualRecords,
          giftBonusTickets = tickets,
          lockedUpiRefs = lockedRefs,
          savedPredictiveReports = reports,
        ),
      )
    } catch (e: Exception) {
      Result.failure(IllegalArgumentException("Invalid backup file format: ${e.message ?: "parse error"}"))
    }
  }
}
