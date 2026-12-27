package com.example.ui.components

import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.astrology.DocumentExportHelper
import com.example.astrology.PdfStatementMatcher
import com.example.data.ManualUpiRecordEntity
import com.example.data.UploadedPdfEntity
import com.example.data.WaitingListEntity
import com.example.ui.theme.CelestialOutline
import com.example.ui.theme.CelestialOutlineSubtle
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.IndigoElevated
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.PaymentGreen
import com.example.ui.theme.PaymentGreenContainer
import com.example.ui.theme.PaymentYellow
import com.example.ui.theme.PaymentYellowContainer
import com.example.ui.theme.PaymentYellowText
import com.example.ui.theme.SquareCopper
import com.example.ui.theme.StarlightDim
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.TrineTeal
import com.example.ui.theme.TrineTealContainer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

@Composable
fun TicketsPendingDialog(
  tickets: List<UpiMismatchTicket>,
  manualUpiRecords: List<ManualUpiRecordEntity>,
  uploadedPdfs: List<UploadedPdfEntity>,
  waitingListEntries: List<WaitingListEntity>,
  onTicketsChanged: (List<UpiMismatchTicket>) -> Unit,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var filterIndex by remember { mutableIntStateOf(0) } // 0=Pending, 1=5×₹100, 2=Confirmed, 3=All
  var checkingTicketNo by remember { mutableStateOf<String?>(null) }
  var showExportDialog by remember { mutableStateOf(false) }

  val pendingCount = tickets.count { it.status == UpiTicketStatus.PENDING }
  val partialCount = tickets.count { it.status == UpiTicketStatus.PARTIAL_BUNDLE }
  val confirmedCount = tickets.count { it.status == UpiTicketStatus.CONFIRMED }

  val filteredTickets = remember(tickets, filterIndex) {
    when (filterIndex) {
      0 -> tickets.filter { it.status == UpiTicketStatus.PENDING || it.status == UpiTicketStatus.PARTIAL_BUNDLE }
      1 -> tickets.filter { it.isJointPayment }
      2 -> tickets.filter { it.status == UpiTicketStatus.CONFIRMED }
      else -> tickets
    }
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(
      usePlatformDefaultWidth = false,
      dismissOnBackPress = true,
      dismissOnClickOutside = false,
    ),
  ) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = MidnightSurface,
      border = BorderStroke(1.8.dp, ChampagneGold.copy(alpha = 0.7f)),
      shadowElevation = 8.dp,
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 20.dp)
        .testTag("tickets_pending_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        // Header with Close button
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Box(
            modifier = Modifier
              .size(42.dp)
              .clip(CircleShape)
              .background(GoldContainer)
              .border(1.4.dp, ChampagneGold, CircleShape),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Default.ConfirmationNumber,
              contentDescription = null,
              tint = ChampagneGold,
              modifier = Modifier.size(22.dp),
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Tickets Pending Verification",
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
              color = StarlightIvory,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "Pending: $pendingCount · Partial 5×₹100: $partialCount · Confirmed: $confirmedCount",
              style = MaterialTheme.typography.labelSmall,
              color = StarlightMuted,
            )
          }
          IconButton(
            onClick = {
              val (syncedList, count) = UpiTicketStore.reconcileAll(context)
              onTicketsChanged(syncedList)
              val msg = if (count > 0) {
                "Reconciled $count UPI Ref group${if (count == 1) "" else "s"} both ways!"
              } else {
                "All Ticket & Joint Payment records are already in sync."
              }
              Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier.testTag("tickets_pending_reconcile_button"),
          ) {
            Icon(
              imageVector = Icons.Default.Sync,
              contentDescription = "Reconcile ticket and joint payment records",
              tint = TrineTeal,
            )
          }
          IconButton(
            onClick = { showExportDialog = true },
            modifier = Modifier.testTag("export_tickets_pending_button"),
          ) {
            Icon(
              imageVector = Icons.Default.Download,
              contentDescription = "Export tickets pending report (PDF, Word, Excel)",
              tint = ChampagneGold,
            )
          }
          IconButton(
            onClick = onDismiss,
            modifier = Modifier.testTag("tickets_pending_close_button"),
          ) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = "Close tickets pending dialog",
              tint = StarlightMuted,
            )
          }
        }

        // Filter Chips
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          contentPadding = PaddingValues(vertical = 2.dp),
        ) {
          val tabs = listOf(
            0 to "Open (${pendingCount + partialCount})",
            1 to "Joint/5× (${tickets.count { it.isJointPayment }})",
            2 to "Confirmed ($confirmedCount)",
            3 to "All (${tickets.size})",
          )
          items(tabs) { (idx, label) ->
            FilterChip(
              selected = filterIndex == idx,
              onClick = { filterIndex = idx },
              label = { Text(label, style = MaterialTheme.typography.labelMedium) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = GoldContainer,
                selectedLabelColor = ChampagneGold,
                containerColor = IndigoElevated,
                labelColor = StarlightMuted,
              ),
              modifier = Modifier.heightIn(min = 48.dp),
            )
          }
        }

        // List of tickets
        if (filteredTickets.isEmpty()) {
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = IndigoElevated,
            border = BorderStroke(1.dp, CelestialOutlineSubtle),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(24.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = PaymentGreen,
                modifier = Modifier.size(32.dp),
              )
              Text(
                text = "No tickets in this view",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = StarlightIvory,
              )
              Text(
                text = "Client UPI mismatch tickets sent from the GPay confirmation popup appear here with full client info and verification controls.",
                style = MaterialTheme.typography.bodySmall,
                color = StarlightMuted,
                textAlign = TextAlign.Center,
              )
            }
          }
        } else {
          LazyColumn(
            modifier = Modifier
              .fillMaxWidth()
              .weight(1f, fill = false),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 6.dp),
          ) {
            items(filteredTickets, key = { it.ticketNumber }) { ticket ->
              val matchingMasterEntriesCount = remember(waitingListEntries, ticket.upiRefNumber) {
                waitingListEntries.count { entry ->
                  PdfStatementMatcher.matchesReference(entry.paymentReference, ticket.upiRefNumber)
                }
              }

              TicketPendingCard(
                ticket = ticket,
                matchingMasterDbCount = matchingMasterEntriesCount,
                isChecking = checkingTicketNo == ticket.ticketNumber,
                onConfirmPaymentClick = {
                  checkingTicketNo = ticket.ticketNumber
                  scope.launch {
                    val result = withContext(Dispatchers.IO) {
                      val pdfBytesList = mutableListOf<ByteArray>()
                      for (pdf in uploadedPdfs) {
                        try {
                          val uri = Uri.parse(pdf.uriString)
                          val bytes = if (uri.scheme == "file" && !uri.path.isNullOrBlank()) {
                            File(uri.path!!).takeIf { it.exists() }?.readBytes()
                          } else {
                            context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                          }
                          if (bytes != null && bytes.isNotEmpty()) {
                            pdfBytesList.add(bytes)
                          }
                        } catch (_: Exception) {
                          // Skip unreadable older PDF
                        }
                      }
                      val manualPairs = manualUpiRecords.map { it.upiReference to it.amountLabel }
                      PdfStatementMatcher.verifyTicketAgainstSources(
                        pdfBytesList = pdfBytesList,
                        manualRefsAndAmounts = manualPairs,
                        ticketUpiRef = ticket.upiRefNumber,
                        ticketAmountInr = ticket.ticketAmountInr,
                        singlePackageAmountInr = ticket.packageAmountInr,
                      )
                    }

                    val now = System.currentTimeMillis()
                    val updated = when {
                      !result.refMatchedAny -> {
                        ticket.copy(
                          lastCheckedNote = result.summaryMessage,
                        )
                      }
                      result.isFivePackageBundle -> {
                        val reqSlots = maxOf(ticket.effectiveRequiredSlots, DISCOUNTED_BUNDLE_SLOTS)
                        val seededSlots = maxOf(
                          ticket.matchedSlotsCount,
                          matchingMasterEntriesCount.coerceAtMost(reqSlots),
                          1,
                        ).coerceAtMost(reqSlots)
                        val assignments = ticket.slotAssignments.toMutableList()
                        while (assignments.size < seededSlots) {
                          assignments.add(ticket.clientCategory.ifBlank { "Astro" })
                        }
                        val allDone = seededSlots >= reqSlots
                        ticket.copy(
                          status = if (allDone) UpiTicketStatus.CONFIRMED else UpiTicketStatus.PARTIAL_BUNDLE,
                          matchedSource = result.matchSourceLabel,
                          matchedAmountInr = result.detectedAmountInr ?: DISCOUNTED_BUNDLE_TOTAL_INR,
                          requiredSlotsCount = reqSlots,
                          matchedSlotsCount = seededSlots,
                          slotAssignments = assignments,
                          lastCheckedNote = result.summaryMessage,
                          confirmedAtMillis = if (allDone) now else ticket.confirmedAtMillis,
                        )
                      }
                      result.singleAmountMatched -> {
                        ticket.copy(
                          status = UpiTicketStatus.CONFIRMED,
                          matchedSource = result.matchSourceLabel,
                          matchedAmountInr = result.detectedAmountInr ?: ticket.ticketAmountInr,
                          requiredSlotsCount = 1,
                          matchedSlotsCount = 1,
                          lastCheckedNote = result.summaryMessage,
                          confirmedAtMillis = now,
                        )
                      }
                      else -> {
                        ticket.copy(
                          status = UpiTicketStatus.PARTIAL_BUNDLE,
                          matchedSource = result.matchSourceLabel,
                          matchedAmountInr = result.detectedAmountInr ?: ticket.ticketAmountInr,
                          requiredSlotsCount = DISCOUNTED_BUNDLE_SLOTS,
                          matchedSlotsCount = maxOf(ticket.matchedSlotsCount, 1),
                          slotAssignments = if (ticket.slotAssignments.isEmpty()) {
                            listOf(ticket.clientCategory.ifBlank { "Astro" })
                          } else {
                            ticket.slotAssignments
                          },
                          lastCheckedNote = result.summaryMessage,
                        )
                      }
                    }

                    val nextList = UpiTicketStore.updateTicket(context, updated)
                    onTicketsChanged(nextList)
                    checkingTicketNo = null

                    val toastMsg = when {
                      !result.refMatchedAny -> "Not matched yet in GPay records or uploaded PDFs."
                      updated.status == UpiTicketStatus.CONFIRMED -> "Payment Confirmed! (${updated.matchedSource})"
                      else -> "UPI matched · ₹500 bundle detected (${updated.matchedSlotsCount}/5 matched)"
                    }
                    Toast.makeText(context, toastMsg, Toast.LENGTH_LONG).show()
                  }
                },
                onMatchNextBundleSlot = { chosenCategory ->
                  val reqSlots = ticket.effectiveRequiredSlots.coerceAtLeast(2)
                  val totalAmt = ticket.effectiveTotalAmountInr.takeIf { it > 0 } ?: DISCOUNTED_BUNDLE_TOTAL_INR
                  val unitAmt = ticket.effectiveUnitAmountInr
                  if (ticket.matchedSlotsCount < reqSlots) {
                    val newAssignments = ticket.slotAssignments.toMutableList().apply {
                      while (size < ticket.matchedSlotsCount) {
                        add(ticket.clientCategory.ifBlank { "Astro" })
                      }
                      add(chosenCategory)
                    }
                    val newCount = newAssignments.size.coerceAtMost(reqSlots)
                    val allDone = newCount >= reqSlots
                    val matchedAmt = if (allDone) totalAmt else (newCount * unitAmt).coerceAtMost(totalAmt)
                    val pendingAmt = (totalAmt - matchedAmt).coerceAtLeast(0)
                    val updated = ticket.copy(
                      status = if (allDone) UpiTicketStatus.CONFIRMED else UpiTicketStatus.PARTIAL_BUNDLE,
                      requiredSlotsCount = reqSlots,
                      matchedSlotsCount = newCount,
                      slotAssignments = newAssignments.take(reqSlots),
                      matchedAmountInr = totalAmt,
                      confirmedAtMillis = if (allDone) System.currentTimeMillis() else ticket.confirmedAtMillis,
                      lastCheckedNote = if (allDone) {
                        "All $reqSlots packages ($reqSlots × Rs $unitAmt = Rs $totalAmt) matched with UPI Ref ${ticket.upiRefNumber}."
                      } else {
                        "Matched $newCount of $reqSlots packages (Rs $matchedAmt / Rs $totalAmt) · Pending Rs $pendingAmt verification."
                      },
                    )
                    val nextList = UpiTicketStore.updateTicket(context, updated)
                    onTicketsChanged(nextList)
                  }
                },
                onReplyWhatsApp = {
                  val serialStr = String.format(Locale.US, "%03d", ticket.serialNumber)
                  val reqSlots = ticket.effectiveRequiredSlots
                  val totalAmt = ticket.effectiveTotalAmountInr
                  val statusLine = when (ticket.status) {
                    UpiTicketStatus.CONFIRMED -> "CONFIRMED (${ticket.matchedSource.ifBlank { "Verified" }})"
                    UpiTicketStatus.PARTIAL_BUNDLE -> "PARTIAL VERIFIED: ${ticket.matchedSlotsCount}/$reqSlots packages (Rs ${ticket.matchedBundleAmountInr}/Rs $totalAmt). Remaining ${reqSlots - ticket.matchedSlotsCount} packages (Rs ${ticket.pendingBundleAmountInr}) pending."
                    UpiTicketStatus.PENDING -> "Under Verification (will be resolved within 24 hours after confirmation)."
                  }
                  val msg = buildString {
                    appendLine("Namaste ${ticket.clientName.ifBlank { "Client" }},")
                    appendLine("Update for Ticket ${ticket.ticketNumber} (Serial #$serialStr)")
                    if (ticket.isReconciled) {
                      appendLine("Reconciled with: ${ticket.linkedTicketNumbers.joinToString(", ")}")
                    }
                    appendLine("UPI Ref No: ${ticket.upiRefNumber}")
                    appendLine("Amount: Rs ${if (ticket.isJointPayment) totalAmt.toString() else ticket.amountLabel}")
                    append("Status: $statusLine")
                  }
                  val phoneDigits = ticket.clientPhone.filter { it.isDigit() }
                  val waPhone = if (phoneDigits.length == 10) "91$phoneDigits" else phoneDigits
                  launchWhatsApp(context, waPhone, msg)
                },
                onDelete = {
                  val nextList = UpiTicketStore.deleteTicket(context, ticket.ticketNumber)
                  onTicketsChanged(nextList)
                  Toast.makeText(context, "Deleted ${ticket.ticketNumber}", Toast.LENGTH_SHORT).show()
                },
              )
            }
          }
        }
      }
    }
  }

  if (showExportDialog) {
    ExportFormatDialog(
      dialogTitle = "Export Tickets Pending",
      payload = remember(filteredTickets) {
        DocumentExportHelper.buildTicketsPendingPayload(filteredTickets)
      },
      onDismiss = { showExportDialog = false },
    )
  }
}

@Composable
private fun TicketPendingCard(
  ticket: UpiMismatchTicket,
  matchingMasterDbCount: Int,
  isChecking: Boolean,
  onConfirmPaymentClick: () -> Unit,
  onMatchNextBundleSlot: (category: String) -> Unit,
  onReplyWhatsApp: () -> Unit,
  onDelete: () -> Unit,
) {
  val serialStr = String.format(Locale.US, "%03d", ticket.serialNumber)
  var nextSlotCategory by remember(ticket.ticketNumber, ticket.matchedSlotsCount) {
    mutableStateOf(ticket.clientCategory.ifBlank { "Astro" })
  }

  val borderColor = when (ticket.status) {
    UpiTicketStatus.CONFIRMED -> PaymentGreen
    UpiTicketStatus.PARTIAL_BUNDLE -> ChampagneGold
    UpiTicketStatus.PENDING -> PaymentYellow
  }
  val badgeBg = when (ticket.status) {
    UpiTicketStatus.CONFIRMED -> PaymentGreenContainer
    UpiTicketStatus.PARTIAL_BUNDLE -> GoldContainer
    UpiTicketStatus.PENDING -> PaymentYellowContainer
  }
  val badgeColor = when (ticket.status) {
    UpiTicketStatus.CONFIRMED -> PaymentGreen
    UpiTicketStatus.PARTIAL_BUNDLE -> ChampagneGold
    UpiTicketStatus.PENDING -> PaymentYellowText
  }

  Surface(
    shape = RoundedCornerShape(18.dp),
    color = IndigoElevated,
    border = BorderStroke(1.6.dp, borderColor),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("ticket_card_${ticket.serialNumber}"),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // Top row: Ticket No + Status Badge + Delete
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "${ticket.ticketNumber} · #$serialStr",
            fontFamily = JetBrainsMonoFamily,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = StarlightIvory,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = ticket.dateTimeLabel,
            style = MaterialTheme.typography.labelSmall,
            color = StarlightMuted,
          )
        }
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = badgeBg,
          border = BorderStroke(1.dp, borderColor),
        ) {
          Text(
            text = if (ticket.status == UpiTicketStatus.PARTIAL_BUNDLE) {
              "PARTIAL · ${ticket.matchedSlotsCount}/${ticket.effectiveRequiredSlots}"
            } else {
              ticket.status.label
            },
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = badgeColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
        IconButton(
          onClick = onDelete,
          modifier = Modifier.testTag("delete_ticket_${ticket.serialNumber}"),
        ) {
          Icon(
            imageVector = Icons.Default.Delete,
            contentDescription = "Delete ticket ${ticket.ticketNumber}",
            tint = SquareCopper,
            modifier = Modifier.size(18.dp),
          )
        }
      }

      if (ticket.isReconciled) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = TrineTealContainer,
          border = BorderStroke(1.dp, TrineTeal),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("ticket_reconciled_badge_${ticket.serialNumber}"),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Default.Sync,
              contentDescription = null,
              tint = TrineTeal,
              modifier = Modifier.size(16.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Reconciled ↔ ${ticket.linkedTicketNumbers.joinToString(", ")}",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = TrineTeal,
              )
              if (ticket.lastReconciledSummary.isNotBlank()) {
                Text(
                  text = ticket.lastReconciledSummary,
                  style = MaterialTheme.typography.labelSmall,
                  color = StarlightIvory,
                )
              }
            }
          }
        }
      }

      // Client Info Box
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = MidnightSurface,
        border = BorderStroke(1.dp, CelestialOutlineSubtle),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(10.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "CLIENT INFO",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = ChampagneGold,
            )
            Surface(
              shape = RoundedCornerShape(6.dp),
              color = if (ticket.clientCategory.equals("Vastu", ignoreCase = true)) TrineTealContainer else GoldContainer,
            ) {
              Text(
                text = ticket.clientCategory.ifBlank { "Astro" },
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = if (ticket.clientCategory.equals("Vastu", ignoreCase = true)) TrineTeal else ChampagneGold,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
              )
            }
          }
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(Icons.Default.Person, contentDescription = null, tint = StarlightMuted, modifier = Modifier.size(15.dp))
            Text(
              text = ticket.clientName.ifBlank { "Name not provided" },
              style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
              color = StarlightIvory,
            )
          }
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(Icons.Default.Phone, contentDescription = null, tint = StarlightMuted, modifier = Modifier.size(15.dp))
            Text(
              text = ticket.clientPhone.ifBlank { "Contact not provided" },
              style = MaterialTheme.typography.bodySmall,
              color = StarlightMuted,
              modifier = Modifier.weight(1f),
            )
            if (ticket.clientPhone.isNotBlank()) {
              IconButton(
                onClick = onReplyWhatsApp,
                modifier = Modifier.testTag("ticket_whatsapp_reply_${ticket.serialNumber}"),
              ) {
                Icon(
                  imageVector = Icons.Default.Chat,
                  contentDescription = "Reply to client on WhatsApp",
                  tint = PaymentGreen,
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          }
          if (ticket.clientLocationOrBirth.isNotBlank()) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(Icons.Default.LocationOn, contentDescription = null, tint = StarlightMuted, modifier = Modifier.size(15.dp))
              Text(
                text = ticket.clientLocationOrBirth,
                style = MaterialTheme.typography.labelSmall,
                color = StarlightDim,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }

      // Ticket Payment Details
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        TicketInfoRow("UPI Ref No", ticket.upiRefNumber, mono = true)
        TicketInfoRow("Ticket Amount", "Rs ${ticket.amountLabel}")
        TicketInfoRow(
          "Package",
          if (ticket.packageAmountInr > 0) "${ticket.packageTitle} (Rs ${ticket.packageAmountInr})" else ticket.packageTitle,
        )
        if (ticket.matchedSource.isNotBlank()) {
          TicketInfoRow("Matched In", ticket.matchedSource)
        }
        if (matchingMasterDbCount > 0) {
          TicketInfoRow("Same Ref in Master DB", "$matchingMasterDbCount time${if (matchingMasterDbCount == 1) "" else "s"}")
        }
      }

      // Joint / Discounted Bundle Payment Bar & Pending Verification Section
      if (ticket.isJointPayment && (ticket.status == UpiTicketStatus.PARTIAL_BUNDLE || ticket.matchedSlotsCount > 0 || ticket.status == UpiTicketStatus.CONFIRMED)) {
        val totalSlots = ticket.effectiveRequiredSlots
        val totalAmt = ticket.effectiveTotalAmountInr
        val unitAmt = ticket.effectiveUnitAmountInr
        val matchedPct = ticket.matchPercent
        val pendingPct = (100 - matchedPct).coerceAtLeast(0)
        val matchedAmt = ticket.matchedBundleAmountInr
        val pendingAmt = ticket.pendingBundleAmountInr

        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MidnightSurface,
          border = BorderStroke(1.2.dp, if (ticket.status == UpiTicketStatus.CONFIRMED) PaymentGreen else ChampagneGold),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("bundle_progress_card_${ticket.serialNumber}"),
        ) {
          Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = "Joint / Bundle Rs $totalAmt · $totalSlots Packages × Rs $unitAmt (Vastu / Astro)",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              color = if (ticket.status == UpiTicketStatus.CONFIRMED) PaymentGreen else ChampagneGold,
            )

            // Payment Bar (% matched vs pending)
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = "Matched: $matchedPct% (Rs $matchedAmt)",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = PaymentGreen,
              )
              Text(
                text = "Pending Verification: $pendingPct% (Rs $pendingAmt)",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = if (pendingPct > 0) SquareCopper else StarlightDim,
              )
            }

            LinearProgressIndicator(
              progress = { ticket.matchProgressFraction },
              modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(6.dp))
                .testTag("bundle_progress_bar_${ticket.serialNumber}"),
              color = PaymentGreen,
              trackColor = PaymentYellowContainer,
            )

            // Slots Grid (5 per row)
            (0 until totalSlots).toList().chunked(5).forEach { rowIndices ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                rowIndices.forEach { slotIdx ->
                  val isDone = slotIdx < ticket.matchedSlotsCount
                  val label = ticket.slotAssignments.getOrNull(slotIdx).orEmpty()
                  Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isDone) PaymentGreenContainer else PaymentYellowContainer,
                    border = BorderStroke(
                      width = 1.dp,
                      color = if (isDone) PaymentGreen else PaymentYellow,
                    ),
                    modifier = Modifier.weight(1f),
                  ) {
                    Column(
                      modifier = Modifier.padding(vertical = 5.dp, horizontal = 2.dp),
                      horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                      Text(
                        text = if (isDone) "✓ #${slotIdx + 1}" else "#${slotIdx + 1}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (isDone) PaymentGreen else PaymentYellowText,
                      )
                      Text(
                        text = if (isDone && label.isNotBlank()) label else "Rs $unitAmt",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isDone) StarlightIvory else StarlightMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }
                  }
                }
                repeat(5 - rowIndices.size) {
                  Spacer(modifier = Modifier.weight(1f))
                }
              }
            }

            // Match next slot (Vastu or Astro)
            if (ticket.matchedSlotsCount < totalSlots) {
              HorizontalDivider(color = CelestialOutlineSubtle)
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                listOf("Vastu", "Astro").forEach { cat ->
                  FilterChip(
                    selected = nextSlotCategory == cat,
                    onClick = { nextSlotCategory = cat },
                    label = { Text(cat, style = MaterialTheme.typography.labelSmall) },
                    colors = FilterChipDefaults.filterChipColors(
                      selectedContainerColor = GoldContainer,
                      selectedLabelColor = ChampagneGold,
                      containerColor = IndigoElevated,
                      labelColor = StarlightMuted,
                    ),
                    modifier = Modifier.heightIn(min = 48.dp),
                  )
                }
                Button(
                  onClick = { onMatchNextBundleSlot(nextSlotCategory) },
                  colors = ButtonDefaults.buttonColors(
                    containerColor = TrineTeal,
                    contentColor = Color.White,
                  ),
                  shape = RoundedCornerShape(10.dp),
                  contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                  modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("match_bundle_slot_${ticket.serialNumber}"),
                ) {
                  Text(
                    text = "Match #${ticket.matchedSlotsCount + 1} (Rs $unitAmt)",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }
        }
      }

      if (ticket.lastCheckedNote.isNotBlank()) {
        Text(
          text = ticket.lastCheckedNote,
          style = MaterialTheme.typography.labelSmall,
          color = if (ticket.status == UpiTicketStatus.CONFIRMED) PaymentGreen else PaymentYellowText,
        )
      }

      // Primary Action: Confirm Payment
      if (ticket.status != UpiTicketStatus.CONFIRMED) {
        Button(
          onClick = onConfirmPaymentClick,
          enabled = !isChecking,
          colors = ButtonDefaults.buttonColors(
            containerColor = PaymentGreen,
            contentColor = Color.White,
          ),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("confirm_ticket_payment_${ticket.serialNumber}"),
        ) {
          if (isChecking) {
            CircularProgressIndicator(
              modifier = Modifier.size(16.dp),
              color = Color.White,
              strokeWidth = 2.dp,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Checking GPay & PDF…", style = MaterialTheme.typography.labelLarge)
          } else {
            Icon(Icons.Default.Verified, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = if (ticket.status == UpiTicketStatus.PARTIAL_BUNDLE) {
                "Re-check Payment (${ticket.matchedSlotsCount}/${ticket.effectiveRequiredSlots})"
              } else {
                "Confirm Payment"
              },
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            )
          }
        }
      } else {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = PaymentGreenContainer,
          border = BorderStroke(1.dp, PaymentGreen),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
          ) {
            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = PaymentGreen, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = if (ticket.isJointPayment) {
                "Confirmed · ${ticket.effectiveRequiredSlots}/${ticket.effectiveRequiredSlots} Packages (Rs ${ticket.effectiveTotalAmountInr} · 100%)"
              } else {
                "Payment Confirmed (100%)"
              },
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
              color = PaymentGreen,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun TicketInfoRow(
  label: String,
  value: String,
  mono: Boolean = false,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = StarlightMuted,
    )
    Text(
      text = value,
      fontFamily = if (mono) JetBrainsMonoFamily else null,
      style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
      color = StarlightIvory,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.padding(start = 8.dp),
    )
  }
}
