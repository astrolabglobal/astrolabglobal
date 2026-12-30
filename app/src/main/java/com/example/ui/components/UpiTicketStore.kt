package com.example.ui.components

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val TICKET_PREFS_NAME = "astrolab_upi_tickets"
private const val TICKET_SERIAL_KEY = "last_serial_number"
private const val TICKET_LOG_KEY = "ticket_history_log"
private const val TICKET_JSON_KEY = "tickets_json_v2"

const val DISCOUNTED_BUNDLE_TOTAL_INR = 500
const val DISCOUNTED_BUNDLE_UNIT_INR = 100
const val DISCOUNTED_BUNDLE_SLOTS = 5

enum class UpiTicketStatus(val label: String) {
  PENDING("PENDING"),
  PARTIAL_BUNDLE("PARTIAL · 5×₹100"),
  CONFIRMED("CONFIRMED"),
}

fun parseUpiAmountInr(raw: String): Int? {
  val cleaned = raw.trim().replace(",", "")
  val match = Regex("(\\d{2,6})(?:\\.\\d{1,2})?").find(cleaned) ?: return null
  return match.groupValues[1].toIntOrNull()?.takeIf { it > 0 }
}

fun normalizeUpiRef(raw: String): String =
  raw.trim().uppercase(Locale.US).replace(Regex("[\\s\\u00A0]+"), "")

data class UpiMismatchTicket(
  val ticketNumber: String,
  val serialNumber: Int,
  val dateTimeLabel: String,
  val upiRefNumber: String,
  val amountLabel: String,
  val packageTitle: String,
  val packageAmountInr: Int = 0,
  val clientName: String = "",
  val clientPhone: String = "",
  val clientCategory: String = "Astro",
  val clientLocationOrBirth: String = "",
  val status: UpiTicketStatus = UpiTicketStatus.PENDING,
  val matchedSource: String = "",
  val matchedAmountInr: Int = 0,
  val matchedSlotsCount: Int = 0,
  val requiredSlotsCount: Int = 1,
  val slotAssignments: List<String> = emptyList(),
  val lastCheckedNote: String = "",
  val linkedTicketNumbers: List<String> = emptyList(),
  val reconciledAtMillis: Long? = null,
  val lastReconciledSummary: String = "",
  val createdAtMillis: Long = System.currentTimeMillis(),
  val confirmedAtMillis: Long? = null,
) {
  val ticketAmountInr: Int
    get() = parseUpiAmountInr(amountLabel) ?: 0

  val isJointPayment: Boolean
    get() = isDiscountedFiveBundle ||
      requiredSlotsCount >= 2 ||
      (matchedAmountInr > 0 && packageAmountInr > 0 && matchedAmountInr > packageAmountInr)

  val isDiscountedFiveBundle: Boolean
    get() = requiredSlotsCount == DISCOUNTED_BUNDLE_SLOTS ||
      status == UpiTicketStatus.PARTIAL_BUNDLE ||
      ticketAmountInr == DISCOUNTED_BUNDLE_TOTAL_INR ||
      matchedAmountInr == DISCOUNTED_BUNDLE_TOTAL_INR

  val effectiveRequiredSlots: Int
    get() = when {
      requiredSlotsCount >= 2 -> requiredSlotsCount
      matchedAmountInr == DISCOUNTED_BUNDLE_TOTAL_INR -> DISCOUNTED_BUNDLE_SLOTS
      matchedAmountInr > packageAmountInr && packageAmountInr > 0 ->
        (matchedAmountInr / packageAmountInr).coerceIn(2, 20)
      else -> 1
    }

  val effectiveTotalAmountInr: Int
    get() = when {
      matchedAmountInr > 0 -> matchedAmountInr
      isDiscountedFiveBundle -> DISCOUNTED_BUNDLE_TOTAL_INR
      else -> ticketAmountInr.coerceAtLeast(packageAmountInr)
    }

  val effectiveUnitAmountInr: Int
    get() = when {
      effectiveTotalAmountInr == DISCOUNTED_BUNDLE_TOTAL_INR && effectiveRequiredSlots == DISCOUNTED_BUNDLE_SLOTS ->
        DISCOUNTED_BUNDLE_UNIT_INR
      packageAmountInr > 0 && effectiveTotalAmountInr > packageAmountInr -> packageAmountInr
      effectiveRequiredSlots > 1 && effectiveTotalAmountInr > 0 ->
        (effectiveTotalAmountInr / effectiveRequiredSlots).coerceAtLeast(1)
      else -> DISCOUNTED_BUNDLE_UNIT_INR
    }

  val matchProgressFraction: Float
    get() = when {
      status == UpiTicketStatus.CONFIRMED -> 1f
      effectiveRequiredSlots > 1 -> (matchedSlotsCount.toFloat() / effectiveRequiredSlots.toFloat()).coerceIn(0f, 1f)
      else -> 0f
    }

  val matchPercent: Int
    get() = (matchProgressFraction * 100f).toInt().coerceIn(0, 100)

  val matchedBundleAmountInr: Int
    get() = if (isJointPayment) {
      if (status == UpiTicketStatus.CONFIRMED) {
        effectiveTotalAmountInr
      } else {
        (matchedSlotsCount.coerceIn(0, effectiveRequiredSlots) * effectiveUnitAmountInr)
          .coerceAtMost(effectiveTotalAmountInr)
      }
    } else if (status == UpiTicketStatus.CONFIRMED) {
      effectiveTotalAmountInr
    } else {
      0
    }

  val pendingBundleAmountInr: Int
    get() = if (status == UpiTicketStatus.CONFIRMED) {
      0
    } else {
      (effectiveTotalAmountInr - matchedBundleAmountInr).coerceAtLeast(0)
    }

  val isReconciled: Boolean
    get() = linkedTicketNumbers.isNotEmpty()
}

object UpiTicketStore {
  fun createAndSave(
    context: Context,
    upiRefNumber: String,
    amountLabel: String,
    packageTitle: String,
    packageAmountInr: Int,
    clientName: String,
    clientPhone: String,
    clientCategory: String,
    clientLocationOrBirth: String,
  ): UpiMismatchTicket {
    val prefs = context.getSharedPreferences(TICKET_PREFS_NAME, Context.MODE_PRIVATE)
    val nextSerial = prefs.getInt(TICKET_SERIAL_KEY, 0) + 1
    val now = Date()
    val compactDate = SimpleDateFormat("yyyyMMdd", Locale.US).format(now)
    val compactTime = SimpleDateFormat("HHmm", Locale.US).format(now)
    val displayDateTime = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(now)
    val serialFormatted = String.format(Locale.US, "%03d", nextSerial)
    val ticketNo = "TKT-$compactDate-$compactTime-$serialFormatted"

    val enteredAmt = amountLabel.filter { it.isDigit() }.toIntOrNull() ?: 0
    val isBundle = enteredAmt == DISCOUNTED_BUNDLE_TOTAL_INR

    val newTicket = UpiMismatchTicket(
      ticketNumber = ticketNo,
      serialNumber = nextSerial,
      dateTimeLabel = displayDateTime,
      upiRefNumber = upiRefNumber.trim(),
      amountLabel = amountLabel.trim(),
      packageTitle = packageTitle,
      packageAmountInr = packageAmountInr,
      clientName = clientName.trim(),
      clientPhone = clientPhone.trim(),
      clientCategory = clientCategory.ifBlank { "Astro" },
      clientLocationOrBirth = clientLocationOrBirth.trim(),
      status = UpiTicketStatus.PENDING,
      requiredSlotsCount = if (isBundle) DISCOUNTED_BUNDLE_SLOTS else 1,
      createdAtMillis = now.time,
    )

    val all = loadAll(context).toMutableList()
    all.add(0, newTicket)
    val normRef = normalizeUpiRef(upiRefNumber)
    if (normRef.isNotBlank()) {
      reconcileGroupInMemory(
        list = all,
        normRef = normRef,
        preferredSourceTicketNo = null,
        mergeUnlinkedSlots = false,
      )
    }
    saveAll(context, all)
    prefs.edit().putInt(TICKET_SERIAL_KEY, nextSerial).apply()
    return all.firstOrNull { it.ticketNumber == ticketNo } ?: newTicket
  }

  /**
   * Creates or updates a Joint Payment record when a client's matched UPI Ref No
   * has a received amount larger than one package (e.g., package Rs 100 vs received Rs 500 = 5 slots).
   *
   * Two-way reconciliation:
   * - If a mismatch ticket (TKT-...) already exists with the same UPI Ref No (e.g., 1/5 = Rs 100 verified,
   *   Rs 400 pending), this keeps the Ticket record and links a Joint Payment (JP-...) record to it.
   * - When [advanceSlotIfExisting] is true (verifying a new 2nd package of Rs 100), it advances the
   *   verified slot count (e.g., 1/5 -> 2/5 = Rs 200 verified, Rs 300 pending) and updates BOTH records.
   */
  fun upsertJointPaymentMatch(
    context: Context,
    upiRefNumber: String,
    packageAmountInr: Int,
    receivedAmountInr: Int,
    packageTitle: String,
    clientName: String,
    clientPhone: String,
    clientCategory: String,
    clientLocationOrBirth: String,
    sourceLabel: String = "GPay Payment Details",
    advanceSlotIfExisting: Boolean = true,
  ): UpiMismatchTicket {
    val normRef = normalizeUpiRef(upiRefNumber)
    val all = loadAll(context).toMutableList()
    val matchingAll = if (normRef.isNotBlank()) {
      all.filter { normalizeUpiRef(it.upiRefNumber) == normRef }
    } else {
      emptyList()
    }
    val existingJointIdx = if (normRef.isNotBlank()) {
      all.indexOfFirst {
        normalizeUpiRef(it.upiRefNumber) == normRef && it.ticketNumber.startsWith("JP-")
      }
    } else {
      -1
    }

    val totalSlots = when {
      receivedAmountInr == DISCOUNTED_BUNDLE_TOTAL_INR && packageAmountInr <= DISCOUNTED_BUNDLE_UNIT_INR ->
        DISCOUNTED_BUNDLE_SLOTS
      packageAmountInr > 0 && receivedAmountInr > packageAmountInr ->
        (receivedAmountInr / packageAmountInr).coerceIn(2, 20)
      else -> DISCOUNTED_BUNDLE_SLOTS
    }.let { computed ->
      maxOf(computed, matchingAll.maxOfOrNull { it.effectiveRequiredSlots } ?: 1)
    }
    val unitAmt = when {
      receivedAmountInr == DISCOUNTED_BUNDLE_TOTAL_INR && totalSlots == DISCOUNTED_BUNDLE_SLOTS ->
        DISCOUNTED_BUNDLE_UNIT_INR
      packageAmountInr > 0 -> packageAmountInr
      else -> (receivedAmountInr / totalSlots).coerceAtLeast(1)
    }

    val baselineRecord = matchingAll.maxByOrNull { it.matchedSlotsCount }
    val baseSlots = baselineRecord?.matchedSlotsCount ?: 0
    val baseAssignments = mutableListOf<String>().apply {
      baselineRecord?.slotAssignments?.let { addAll(it) }
      while (size < baseSlots) {
        add(baselineRecord?.clientCategory?.ifBlank { "Astro" } ?: "Astro")
      }
    }
    val cleanCat = clientCategory.ifBlank { "Astro" }
    val targetSlots: Int
    val targetAssignments = baseAssignments.toMutableList()

    if (matchingAll.isEmpty()) {
      targetSlots = 1
      targetAssignments.clear()
      targetAssignments.add(cleanCat)
    } else if (advanceSlotIfExisting && baseSlots < totalSlots) {
      targetSlots = (baseSlots + 1).coerceAtMost(totalSlots)
      targetAssignments.add(cleanCat)
    } else {
      targetSlots = maxOf(baseSlots, 1).coerceAtMost(totalSlots)
      if (targetAssignments.isEmpty()) {
        targetAssignments.add(cleanCat)
      }
      while (targetAssignments.size < targetSlots) {
        targetAssignments.add(cleanCat)
      }
    }

    val allDone = targetSlots >= totalSlots
    val matchedAmt = if (allDone) receivedAmountInr else (targetSlots * unitAmt).coerceAtMost(receivedAmountInr)
    val pendingAmt = (receivedAmountInr - matchedAmt).coerceAtLeast(0)
    val nowMillis = System.currentTimeMillis()
    val targetTicketNumber: String

    if (existingJointIdx >= 0) {
      val existing = all[existingJointIdx]
      targetTicketNumber = existing.ticketNumber
      val updatedJoint = existing.copy(
        packageAmountInr = if (packageAmountInr > 0) packageAmountInr else existing.packageAmountInr,
        matchedAmountInr = maxOf(existing.matchedAmountInr, receivedAmountInr),
        requiredSlotsCount = totalSlots,
        matchedSlotsCount = targetSlots,
        slotAssignments = targetAssignments.take(totalSlots),
        matchedSource = sourceLabel,
        clientName = existing.clientName.ifBlank { clientName.trim() },
        clientPhone = existing.clientPhone.ifBlank { clientPhone.trim() },
        clientLocationOrBirth = existing.clientLocationOrBirth.ifBlank { clientLocationOrBirth.trim() },
        status = if (allDone) UpiTicketStatus.CONFIRMED else UpiTicketStatus.PARTIAL_BUNDLE,
        confirmedAtMillis = if (allDone) existing.confirmedAtMillis ?: nowMillis else null,
        lastCheckedNote = if (allDone) {
          "Joint payment fully matched: $targetSlots/$totalSlots (Rs $receivedAmountInr · 100%)."
        } else {
          "Joint payment matched $targetSlots/$totalSlots (Rs $matchedAmt / Rs $receivedAmountInr) · Pending Rs $pendingAmt."
        },
      )
      all[existingJointIdx] = updatedJoint
    } else {
      val prefs = context.getSharedPreferences(TICKET_PREFS_NAME, Context.MODE_PRIVATE)
      val nextSerial = prefs.getInt(TICKET_SERIAL_KEY, 0) + 1
      val now = Date(nowMillis)
      val compactDate = SimpleDateFormat("yyyyMMdd", Locale.US).format(now)
      val compactTime = SimpleDateFormat("HHmm", Locale.US).format(now)
      val displayDateTime = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(now)
      val serialFormatted = String.format(Locale.US, "%03d", nextSerial)
      val ticketNo = "JP-$compactDate-$compactTime-$serialFormatted"
      targetTicketNumber = ticketNo

      val created = UpiMismatchTicket(
        ticketNumber = ticketNo,
        serialNumber = nextSerial,
        dateTimeLabel = displayDateTime,
        upiRefNumber = upiRefNumber.trim(),
        amountLabel = receivedAmountInr.toString(),
        packageTitle = packageTitle,
        packageAmountInr = packageAmountInr,
        clientName = clientName.trim(),
        clientPhone = clientPhone.trim(),
        clientCategory = cleanCat,
        clientLocationOrBirth = clientLocationOrBirth.trim(),
        status = if (allDone) UpiTicketStatus.CONFIRMED else UpiTicketStatus.PARTIAL_BUNDLE,
        matchedSource = sourceLabel,
        matchedAmountInr = receivedAmountInr,
        matchedSlotsCount = targetSlots,
        requiredSlotsCount = totalSlots,
        slotAssignments = targetAssignments.take(totalSlots),
        lastCheckedNote = if (allDone) {
          "Joint payment fully matched: $targetSlots/$totalSlots (Rs $receivedAmountInr · 100%)."
        } else {
          "Joint payment detected: Package Rs $unitAmt vs Received Rs $receivedAmountInr ($targetSlots/$totalSlots matched · Pending Rs $pendingAmt)."
        },
        createdAtMillis = nowMillis,
        confirmedAtMillis = if (allDone) nowMillis else null,
      )
      all.add(0, created)
      prefs.edit().putInt(TICKET_SERIAL_KEY, nextSerial).apply()
    }

    // Reconcile both ways with any Ticket (TKT-...) or other record sharing the same UPI Ref No
    if (normRef.isNotBlank()) {
      reconcileGroupInMemory(
        list = all,
        normRef = normRef,
        preferredSourceTicketNo = targetTicketNumber,
        mergeUnlinkedSlots = false,
      )
    }

    saveAll(context, all)
    return all.firstOrNull { it.ticketNumber == targetTicketNumber } ?: all.first()
  }

  /**
   * Reconciles all records sharing the same normalized UPI Ref No bidirectionally.
   * Unlinked records that each hold verified package slots (e.g., TKT has 1 slot & JP has 1 slot)
   * are combined safely once (1 + 1 = 2 -> Rs 200 verified / Rs 300 pending), and linked records
   * remain strictly idempotent thereafter.
   *
   * @return Pair(updated full ticket list, count of reconciled UPI reference groups)
   */
  fun reconcileAll(context: Context): Pair<List<UpiMismatchTicket>, Int> {
    val all = loadAll(context).toMutableList()
    val groupsByRef = all
      .filter { normalizeUpiRef(it.upiRefNumber).isNotBlank() }
      .groupBy { normalizeUpiRef(it.upiRefNumber) }
      .filterValues { it.size >= 2 }

    var reconciledGroups = 0
    for (normRef in groupsByRef.keys) {
      val changed = reconcileGroupInMemory(
        list = all,
        normRef = normRef,
        preferredSourceTicketNo = null,
        mergeUnlinkedSlots = true,
      )
      if (changed) reconciledGroups++
    }
    if (reconciledGroups > 0 || groupsByRef.isNotEmpty()) {
      saveAll(context, all)
    }
    return all to reconciledGroups
  }

  /**
   * Reconciles all records sharing [upiRefNumber] bidirectionally and persists the result.
   */
  fun reconcileByUpiRef(context: Context, upiRefNumber: String): List<UpiMismatchTicket> {
    val normRef = normalizeUpiRef(upiRefNumber)
    val all = loadAll(context).toMutableList()
    if (normRef.isNotBlank()) {
      reconcileGroupInMemory(
        list = all,
        normRef = normRef,
        preferredSourceTicketNo = null,
        mergeUnlinkedSlots = true,
      )
      saveAll(context, all)
    }
    return all
  }

  private fun reconcileGroupInMemory(
    list: MutableList<UpiMismatchTicket>,
    normRef: String,
    preferredSourceTicketNo: String?,
    mergeUnlinkedSlots: Boolean,
  ): Boolean {
    if (normRef.isBlank()) return false
    val indices = list.mapIndexedNotNull { idx, item ->
      if (normalizeUpiRef(item.upiRefNumber) == normRef) idx else null
    }
    if (indices.size < 2) return false

    val group = indices.map { list[it] }
    val now = System.currentTimeMillis()
    val anchor = preferredSourceTicketNo?.let { targetNo ->
      group.firstOrNull { it.ticketNumber == targetNo }
    } ?: group.maxWithOrNull(
      compareBy<UpiMismatchTicket> { it.matchedSlotsCount }
        .thenBy { it.matchedAmountInr }
        .thenBy { it.createdAtMillis },
    ) ?: group.first()

    val reconciledTotalAmt = group
      .mapNotNull { it.matchedAmountInr.takeIf { amt -> amt > 0 } }
      .maxOrNull()
      ?: group.maxOf { it.effectiveTotalAmountInr }

    val positivePackageAmounts = group.mapNotNull { it.packageAmountInr.takeIf { amt -> amt > 0 } }
    val reconciledUnitAmt = when {
      reconciledTotalAmt == DISCOUNTED_BUNDLE_TOTAL_INR &&
        (positivePackageAmounts.any { it == DISCOUNTED_BUNDLE_UNIT_INR } || group.any { it.isDiscountedFiveBundle }) ->
        DISCOUNTED_BUNDLE_UNIT_INR
      positivePackageAmounts.any { it < reconciledTotalAmt } ->
        positivePackageAmounts.filter { it < reconciledTotalAmt }.minOrNull() ?: DISCOUNTED_BUNDLE_UNIT_INR
      positivePackageAmounts.isNotEmpty() -> positivePackageAmounts.minOrNull() ?: DISCOUNTED_BUNDLE_UNIT_INR
      else -> group.minOf { it.effectiveUnitAmountInr }.coerceAtLeast(1)
    }

    val computedSlotsFromAmount = if (reconciledTotalAmt > reconciledUnitAmt && reconciledUnitAmt > 0) {
      (reconciledTotalAmt / reconciledUnitAmt).coerceIn(2, 20)
    } else {
      1
    }
    val reconciledRequiredSlots = maxOf(
      group.maxOf { it.effectiveRequiredSlots },
      computedSlotsFromAmount,
    )

    val mergedSlots = mutableListOf<String>().apply {
      addAll(anchor.slotAssignments)
      while (size < anchor.matchedSlotsCount) {
        add(anchor.clientCategory.ifBlank { "Astro" })
      }
    }

    for (sib in group) {
      if (sib.ticketNumber == anchor.ticketNumber) continue
      val sibSlotsList = sib.slotAssignments.toMutableList().apply {
        while (size < sib.matchedSlotsCount) {
          add(sib.clientCategory.ifBlank { "Astro" })
        }
      }
      val alreadyLinkedWithAnchor = anchor.linkedTicketNumbers.contains(sib.ticketNumber) ||
        sib.linkedTicketNumbers.contains(anchor.ticketNumber)

      if (mergeUnlinkedSlots && !alreadyLinkedWithAnchor && sibSlotsList.isNotEmpty() && mergedSlots.isNotEmpty()) {
        // Combine independent unlinked verifications once (e.g., 1st package on TKT + 2nd package on JP = 2/5)
        for (cat in sibSlotsList) {
          if (mergedSlots.size < reconciledRequiredSlots) {
            mergedSlots.add(cat)
          }
        }
      } else if (sibSlotsList.size > mergedSlots.size) {
        mergedSlots.clear()
        mergedSlots.addAll(sibSlotsList)
      }
    }

    val anyConfirmedSingle = group.any {
      it.status == UpiTicketStatus.CONFIRMED && reconciledRequiredSlots == 1
    }
    val finalSlotCount = if (anyConfirmedSingle) {
      reconciledRequiredSlots
    } else {
      mergedSlots.size.coerceIn(0, reconciledRequiredSlots)
    }
    val finalAssignments = mergedSlots.take(finalSlotCount)

    val hasAnyVerification = finalSlotCount > 0 ||
      group.any { it.matchedAmountInr > 0 || it.status != UpiTicketStatus.PENDING }
    val allDone = hasAnyVerification && finalSlotCount >= reconciledRequiredSlots
    val unifiedStatus = when {
      allDone -> UpiTicketStatus.CONFIRMED
      hasAnyVerification && (reconciledRequiredSlots >= 2 || finalSlotCount > 0) -> UpiTicketStatus.PARTIAL_BUNDLE
      else -> UpiTicketStatus.PENDING
    }

    val matchedAmt = when {
      allDone -> reconciledTotalAmt
      hasAnyVerification -> (finalSlotCount * reconciledUnitAmt).coerceAtMost(reconciledTotalAmt)
      else -> 0
    }
    val pendingAmt = if (allDone) 0 else (reconciledTotalAmt - matchedAmt).coerceAtLeast(0)
    val pct = when {
      allDone -> 100
      reconciledRequiredSlots > 0 -> ((finalSlotCount.toFloat() / reconciledRequiredSlots.toFloat()) * 100f).toInt().coerceIn(0, 100)
      else -> 0
    }

    val bestSource = anchor.matchedSource.ifBlank {
      group.firstOrNull { it.matchedSource.isNotBlank() }?.matchedSource.orEmpty()
    }
    val bestName = group.firstOrNull { it.clientName.isNotBlank() }?.clientName.orEmpty()
    val bestPhone = group.firstOrNull { it.clientPhone.isNotBlank() }?.clientPhone.orEmpty()
    val bestLocation = group.firstOrNull { it.clientLocationOrBirth.isNotBlank() }?.clientLocationOrBirth.orEmpty()

    var anyChanged = false
    for (idx in indices) {
      val current = list[idx]
      val siblings = group.map { it.ticketNumber }.filterNot { it == current.ticketNumber }
      val summary = if (hasAnyVerification) {
        "Reconciled ↔ ${siblings.joinToString(", ")} · $finalSlotCount/$reconciledRequiredSlots ($pct% · Rs $matchedAmt verified, Rs $pendingAmt pending)"
      } else {
        "Linked ↔ ${siblings.joinToString(", ")} · Awaiting verification (Rs $reconciledTotalAmt)"
      }
      val updated = current.copy(
        status = unifiedStatus,
        matchedSource = bestSource.ifBlank { current.matchedSource },
        matchedAmountInr = if (hasAnyVerification && reconciledTotalAmt > 0) reconciledTotalAmt else current.matchedAmountInr,
        packageAmountInr = if (current.packageAmountInr > 0) current.packageAmountInr else reconciledUnitAmt,
        requiredSlotsCount = reconciledRequiredSlots,
        matchedSlotsCount = finalSlotCount,
        slotAssignments = finalAssignments,
        clientName = current.clientName.ifBlank { bestName },
        clientPhone = current.clientPhone.ifBlank { bestPhone },
        clientLocationOrBirth = current.clientLocationOrBirth.ifBlank { bestLocation },
        linkedTicketNumbers = siblings,
        reconciledAtMillis = now,
        lastReconciledSummary = summary,
        lastCheckedNote = if (hasAnyVerification) {
          summary
        } else {
          current.lastCheckedNote.ifBlank { summary }
        },
        confirmedAtMillis = if (allDone) current.confirmedAtMillis ?: now else null,
      )
      if (updated != current) {
        list[idx] = updated
        anyChanged = true
      }
    }
    return anyChanged
  }

  fun loadAll(context: Context): List<UpiMismatchTicket> {
    val prefs = context.getSharedPreferences(TICKET_PREFS_NAME, Context.MODE_PRIVATE)
    val rawJson = prefs.getString(TICKET_JSON_KEY, null)
    if (!rawJson.isNullOrBlank()) {
      return runCatching {
        val arr = JSONArray(rawJson)
        buildList {
          for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val slotsArr = obj.optJSONArray("slotAssignments")
            val slots = buildList {
              if (slotsArr != null) {
                for (j in 0 until slotsArr.length()) {
                  val s = slotsArr.optString(j)
                  if (s.isNotBlank()) add(s)
                }
              }
            }
            val linkedArr = obj.optJSONArray("linkedTicketNumbers")
            val linked = buildList {
              if (linkedArr != null) {
                for (j in 0 until linkedArr.length()) {
                  val s = linkedArr.optString(j)
                  if (s.isNotBlank()) add(s)
                }
              }
            }
            val statusName = obj.optString("status", UpiTicketStatus.PENDING.name)
            val status = UpiTicketStatus.entries.firstOrNull { it.name == statusName } ?: UpiTicketStatus.PENDING
            add(
              UpiMismatchTicket(
                ticketNumber = obj.optString("ticketNumber"),
                serialNumber = obj.optInt("serialNumber"),
                dateTimeLabel = obj.optString("dateTimeLabel"),
                upiRefNumber = obj.optString("upiRefNumber"),
                amountLabel = obj.optString("amountLabel"),
                packageTitle = obj.optString("packageTitle"),
                packageAmountInr = obj.optInt("packageAmountInr", 0),
                clientName = obj.optString("clientName", ""),
                clientPhone = obj.optString("clientPhone", ""),
                clientCategory = obj.optString("clientCategory", "Astro"),
                clientLocationOrBirth = obj.optString("clientLocationOrBirth", ""),
                status = status,
                matchedSource = obj.optString("matchedSource", ""),
                matchedAmountInr = obj.optInt("matchedAmountInr", 0),
                matchedSlotsCount = obj.optInt("matchedSlotsCount", 0),
                requiredSlotsCount = obj.optInt("requiredSlotsCount", 1).coerceAtLeast(1),
                slotAssignments = slots,
                lastCheckedNote = obj.optString("lastCheckedNote", ""),
                linkedTicketNumbers = linked,
                reconciledAtMillis = if (obj.has("reconciledAtMillis") && !obj.isNull("reconciledAtMillis")) {
                  obj.optLong("reconciledAtMillis")
                } else {
                  null
                },
                lastReconciledSummary = obj.optString("lastReconciledSummary", ""),
                createdAtMillis = obj.optLong("createdAtMillis", System.currentTimeMillis()),
                confirmedAtMillis = if (obj.has("confirmedAtMillis") && !obj.isNull("confirmedAtMillis")) {
                  obj.optLong("confirmedAtMillis")
                } else {
                  null
                },
              ),
            )
          }
        }
      }.getOrDefault(emptyList())
    }

    // Legacy fallback: migrate older pipe-separated tickets if present
    val legacy = prefs.getString(TICKET_LOG_KEY, "").orEmpty()
    if (legacy.isBlank()) return emptyList()
    val migrated = legacy.lines().mapNotNull { line ->
      val parts = line.split("|")
      if (parts.size < 6) return@mapNotNull null
      UpiMismatchTicket(
        ticketNumber = parts[0],
        serialNumber = parts[2].toIntOrNull() ?: 0,
        dateTimeLabel = parts[1],
        upiRefNumber = parts[3],
        amountLabel = parts[4],
        packageTitle = parts[5],
      )
    }
    if (migrated.isNotEmpty()) {
      saveAll(context, migrated)
    }
    return migrated
  }

  fun updateTicket(context: Context, updated: UpiMismatchTicket): List<UpiMismatchTicket> {
    val all = loadAll(context).toMutableList()
    val idx = all.indexOfFirst { it.ticketNumber == updated.ticketNumber }
    if (idx >= 0) {
      all[idx] = updated
    } else {
      all.add(0, updated)
    }
    val normRef = normalizeUpiRef(updated.upiRefNumber)
    if (normRef.isNotBlank()) {
      reconcileGroupInMemory(
        list = all,
        normRef = normRef,
        preferredSourceTicketNo = updated.ticketNumber,
        mergeUnlinkedSlots = true,
      )
    }
    saveAll(context, all)
    return all
  }

  fun deleteTicket(context: Context, ticketNumber: String): List<UpiMismatchTicket> {
    val remaining = loadAll(context)
      .filterNot { it.ticketNumber == ticketNumber }
      .map { rec ->
        if (rec.linkedTicketNumbers.contains(ticketNumber)) {
          val updatedLinks = rec.linkedTicketNumbers.filterNot { it == ticketNumber }
          rec.copy(
            linkedTicketNumbers = updatedLinks,
            lastReconciledSummary = if (updatedLinks.isEmpty()) "" else rec.lastReconciledSummary,
          )
        } else {
          rec
        }
      }
    saveAll(context, remaining)
    return remaining
  }

  private fun saveAll(context: Context, tickets: List<UpiMismatchTicket>) {
    val arr = JSONArray()
    tickets.take(200).forEach { t ->
      val obj = JSONObject().apply {
        put("ticketNumber", t.ticketNumber)
        put("serialNumber", t.serialNumber)
        put("dateTimeLabel", t.dateTimeLabel)
        put("upiRefNumber", t.upiRefNumber)
        put("amountLabel", t.amountLabel)
        put("packageTitle", t.packageTitle)
        put("packageAmountInr", t.packageAmountInr)
        put("clientName", t.clientName)
        put("clientPhone", t.clientPhone)
        put("clientCategory", t.clientCategory)
        put("clientLocationOrBirth", t.clientLocationOrBirth)
        put("status", t.status.name)
        put("matchedSource", t.matchedSource)
        put("matchedAmountInr", t.matchedAmountInr)
        put("matchedSlotsCount", t.matchedSlotsCount)
        put("requiredSlotsCount", t.requiredSlotsCount)
        put("slotAssignments", JSONArray(t.slotAssignments))
        put("lastCheckedNote", t.lastCheckedNote)
        put("linkedTicketNumbers", JSONArray(t.linkedTicketNumbers))
        if (t.reconciledAtMillis != null) {
          put("reconciledAtMillis", t.reconciledAtMillis)
        }
        put("lastReconciledSummary", t.lastReconciledSummary)
        put("createdAtMillis", t.createdAtMillis)
        if (t.confirmedAtMillis != null) {
          put("confirmedAtMillis", t.confirmedAtMillis)
        }
      }
      arr.put(obj)
    }
    val prefs = context.getSharedPreferences(TICKET_PREFS_NAME, Context.MODE_PRIVATE)
    prefs.edit().putString(TICKET_JSON_KEY, arr.toString()).apply()
  }

  fun clearAll(context: Context) {
    val prefs = context.getSharedPreferences(TICKET_PREFS_NAME, Context.MODE_PRIVATE)
    prefs.edit()
      .remove(TICKET_JSON_KEY)
      .remove(TICKET_SERIAL_KEY)
      .remove(TICKET_LOG_KEY)
      .apply()
  }
}
