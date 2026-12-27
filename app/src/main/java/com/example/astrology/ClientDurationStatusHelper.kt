package com.example.astrology

import com.example.data.WaitingListEntity

data class CompletedDurationClientItem(
  val entry: WaitingListEntity,
  val groupId: String,
  val startMillis: Long,
  val expiresAtMillis: Long,
  val isRemediesStopped: Boolean,
  val labelSerialNo: Int? = null,
)

/**
 * Time-based tracker for clients whose package duration has completed,
 * WhatsApp deactivation/stopped messages, and client-side feature gating.
 */
object ClientDurationStatusHelper {

  const val REMEDIES_STOPPED_BLESSING = "MAY GOD BLESS You,Your Family & Home in your future life"

  fun startMillisForEntry(entry: WaitingListEntity): Long =
    if (entry.isConfirmed && entry.confirmedAtMillis != null) {
      entry.confirmedAtMillis
    } else {
      entry.registeredAtMillis
    }

  fun expiresAtMillisForEntry(entry: WaitingListEntity): Long =
    startMillisForEntry(entry) + entry.durationDays.coerceAtLeast(1) * MILLIS_PER_DAY

  fun isEntryCompleted(entry: WaitingListEntity, nowMillis: Long): Boolean {
    val start = startMillisForEntry(entry)
    return SolutionClockCalculator.snapshot(start, entry.durationDays, nowMillis).isCompleted
  }

  /**
   * Time-based database of clients whose package duration has finished,
   * ordered by completion time (newest completed first), including the exact
   * serial number assigned during A4 label creation.
   */
  fun completedClientsForMasterDb(
    entries: List<WaitingListEntity>,
    stoppedEntryIds: Set<String>,
    nowMillis: Long = System.currentTimeMillis(),
  ): List<CompletedDurationClientItem> {
    val labelSerialMap = A4StickerSheetGenerator.labelSerialNumbersByEntryId(entries)
    return entries
      .filter { isEntryCompleted(it, nowMillis) || it.id.toString() in stoppedEntryIds }
      .map { entry ->
        val start = startMillisForEntry(entry)
        val expires = expiresAtMillisForEntry(entry)
        CompletedDurationClientItem(
          entry = entry,
          groupId = GroupPromoterEngine.resolveEntryGroupId(entry),
          startMillis = start,
          expiresAtMillis = expires,
          isRemediesStopped = entry.id.toString() in stoppedEntryIds,
          labelSerialNo = labelSerialMap[entry.id],
        )
      }
      .sortedByDescending { it.expiresAtMillis }
  }

  fun buildCompletedClientsExportPayload(items: List<CompletedDurationClientItem>): ExportPayload {
    val rows = items.map { item ->
      val serialText = item.labelSerialNo?.let { "#$it" } ?: "N/A"
      val statusText = if (item.isRemediesStopped) "REMEDIES STOPPED" else "DURATION ENDED"
      listOf(
        serialText,
        item.entry.personName.ifBlank { "Client" },
        item.groupId,
        item.entry.whatsappNumber.ifBlank { item.entry.phoneNumber }.ifBlank { "-" },
        "${item.entry.packageTitle} (${item.entry.durationDays}d)",
        SolutionClockCalculator.formatDateTime(item.expiresAtMillis),
        statusText,
      )
    }
    val stoppedCount = items.count { it.isRemediesStopped }
    return ExportPayload(
      baseFileName = "Astrolabe_Completed_Duration_Clients",
      title = "Astrolab△E — Completed Duration Clients",
      subtitle = "Total Exported: ${items.size} · Remedies Stopped: $stoppedCount · Exported ${SolutionClockCalculator.formatDateTime(System.currentTimeMillis())}",
      sections = listOf(
        "Summary" to listOf(
          "Selected / Exported Records" to items.size.toString(),
          "Remedies Stopped" to stoppedCount.toString(),
          "Pending Stop Action" to (items.size - stoppedCount).toString(),
          "Serial Number Basis" to "Matches A4 24-Label Sticker Sheet creation order",
        ),
      ),
      tableTitle = "Completed Duration Client List",
      tableHeaders = listOf("Label Sr.", "Name", "Group ID", "WhatsApp", "Package", "Completed On", "Status"),
      tableRows = rows,
      footerNote = "Note: Closing WhatsApp blessing text — $REMEDIES_STOPPED_BLESSING",
    )
  }

  /**
   * Returns true when this client has at least one completed/stopped package
   * and NO currently active (unexpired and non-stopped) package under their Group ID.
   */
  fun isClientPackageDurationFinished(
    entries: List<WaitingListEntity>,
    userEmail: String,
    stoppedEntryIds: Set<String>,
    nowMillis: Long = System.currentTimeMillis(),
  ): Boolean {
    val groupId = GroupPromoterEngine.groupIdFromEmail(userEmail)
    if (groupId == GroupPromoterEngine.UNASSIGNED_GROUP_ID) return false
    val mine = entries.filter { GroupPromoterEngine.resolveEntryGroupId(it).equals(groupId, ignoreCase = true) }
    if (mine.isEmpty()) return false
    val hasActivePackage = mine.any { entry ->
      !isEntryCompleted(entry, nowMillis) && entry.id.toString() !in stoppedEntryIds
    }
    if (hasActivePackage) return false
    return mine.any { entry ->
      isEntryCompleted(entry, nowMillis) || entry.id.toString() in stoppedEntryIds
    }
  }

  fun buildExpiryNoticeWhatsAppMessage(item: CompletedDurationClientItem): String = buildString {
    appendLine("Namaste ${item.entry.personName},")
    appendLine()
    appendLine("Your package (${item.entry.packageTitle}) duration completed on ${SolutionClockCalculator.formatDateTime(item.expiresAtMillis)}.")
    appendLine("Please note: in next 1-2 days your remedies will be deactivated.")
    appendLine("If you wish to continue your remedies, please renew your package in Astrolab△E.")
    appendLine()
    append("With warm regards,\nDr. Bhuvnesh Gupta")
  }

  fun buildRemediesStoppedWhatsAppMessage(item: CompletedDurationClientItem): String = buildString {
    appendLine("Namaste ${item.entry.personName},")
    appendLine()
    appendLine("Your package (${item.entry.packageTitle}) duration has completed and your remedies have now been stopped.")
    appendLine("Generated Kundli & Vastu reports, Daily Jaap, and Palmistry features are now deactivated for this completed package.")
    appendLine()
    append(REMEDIES_STOPPED_BLESSING)
  }
}
