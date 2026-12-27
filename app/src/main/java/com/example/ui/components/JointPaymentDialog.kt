package com.example.ui.components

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
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import com.example.astrology.PdfStatementMatcher
import com.example.data.WaitingListEntity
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
import java.util.Locale

@Composable
fun JointPaymentDialog(
  allTickets: List<UpiMismatchTicket>,
  waitingListEntries: List<WaitingListEntity>,
  onTicketsChanged: (List<UpiMismatchTicket>) -> Unit,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  var filterIndex by remember { mutableIntStateOf(0) } // 0=Active, 1=Completed, 2=All

  val jointRecords = remember(allTickets) {
    allTickets.filter { it.isJointPayment }
  }
  val activeCount = jointRecords.count { it.status != UpiTicketStatus.CONFIRMED }
  val completedCount = jointRecords.count { it.status == UpiTicketStatus.CONFIRMED }

  val filtered = remember(jointRecords, filterIndex) {
    when (filterIndex) {
      0 -> jointRecords.filter { it.status != UpiTicketStatus.CONFIRMED }
      1 -> jointRecords.filter { it.status == UpiTicketStatus.CONFIRMED }
      else -> jointRecords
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
      border = BorderStroke(1.8.dp, TrineTeal),
      shadowElevation = 8.dp,
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 20.dp)
        .testTag("joint_payment_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        // Header
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Box(
            modifier = Modifier
              .size(44.dp)
              .clip(CircleShape)
              .background(TrineTealContainer)
              .border(1.4.dp, TrineTeal, CircleShape),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Default.AccountBalanceWallet,
              contentDescription = null,
              tint = TrineTeal,
              modifier = Modifier.size(22.dp),
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Joint Payment Verification",
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
              color = StarlightIvory,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "Active: $activeCount · Completed (100%): $completedCount",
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
                "All Joint Payment & Ticket records are already in sync."
              }
              Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier.testTag("joint_payment_reconcile_button"),
          ) {
            Icon(
              imageVector = Icons.Default.Sync,
              contentDescription = "Reconcile joint payment and ticket records",
              tint = TrineTeal,
            )
          }
          IconButton(
            onClick = onDismiss,
            modifier = Modifier.testTag("joint_payment_close_button"),
          ) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = "Close joint payment dialog",
              tint = StarlightMuted,
            )
          }
        }

        // Filters
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          val tabs = listOf(
            0 to "Active ($activeCount)",
            1 to "Completed ($completedCount)",
            2 to "All (${jointRecords.size})",
          )
          items(tabs) { (idx, label) ->
            FilterChip(
              selected = filterIndex == idx,
              onClick = { filterIndex = idx },
              label = { Text(label, style = MaterialTheme.typography.labelMedium) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = TrineTealContainer,
                selectedLabelColor = TrineTeal,
                containerColor = IndigoElevated,
                labelColor = StarlightMuted,
              ),
              modifier = Modifier.heightIn(min = 48.dp),
            )
          }
        }

        if (filtered.isEmpty()) {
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
                text = "No joint payments in this view",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = StarlightIvory,
              )
              Text(
                text = "When a client's matched UPI Ref No has a larger received amount than one package (e.g., Rs 500 received for Rs 100 package), the percentage bar and slot tracker appear here and on the client Homepage popup.",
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
            items(filtered, key = { it.ticketNumber }) { jp ->
              val masterCount = remember(waitingListEntries, jp.upiRefNumber) {
                waitingListEntries.count { entry ->
                  PdfStatementMatcher.matchesReference(entry.paymentReference, jp.upiRefNumber)
                }
              }
              JointPaymentCard(
                ticket = jp,
                matchingMasterDbCount = masterCount,
                onMatchNextSlot = { chosenCat ->
                  val required = jp.effectiveRequiredSlots
                  if (jp.matchedSlotsCount < required) {
                    val updatedSlots = jp.slotAssignments.toMutableList().apply { add(chosenCat) }
                    val newCount = updatedSlots.size.coerceAtMost(required)
                    val allDone = newCount >= required
                    val totalAmt = jp.effectiveTotalAmountInr
                    val unitAmt = jp.effectiveUnitAmountInr
                    val matchedAmt = (newCount * unitAmt).coerceAtMost(totalAmt)
                    val pendingAmt = (totalAmt - matchedAmt).coerceAtLeast(0)
                    val updated = jp.copy(
                      status = if (allDone) UpiTicketStatus.CONFIRMED else UpiTicketStatus.PARTIAL_BUNDLE,
                      requiredSlotsCount = required,
                      matchedSlotsCount = newCount,
                      slotAssignments = updatedSlots,
                      matchedAmountInr = totalAmt,
                      confirmedAtMillis = if (allDone) System.currentTimeMillis() else jp.confirmedAtMillis,
                      lastCheckedNote = if (allDone) {
                        "Joint payment 100% matched: $newCount/$required packages (Rs $totalAmt)."
                      } else {
                        "Matched $newCount/$required packages (Rs $matchedAmt / Rs $totalAmt) · Pending Rs $pendingAmt."
                      },
                    )
                    onTicketsChanged(UpiTicketStore.updateTicket(context, updated))
                  }
                },
                onReplyWhatsApp = {
                  val serialStr = String.format(Locale.US, "%03d", jp.serialNumber)
                  val msg = buildString {
                    appendLine("Namaste ${jp.clientName.ifBlank { "Client" }},")
                    appendLine("Joint Payment Update · ${jp.ticketNumber} (#$serialStr)")
                    if (jp.isReconciled) {
                      appendLine("Reconciled with: ${jp.linkedTicketNumbers.joinToString(", ")}")
                    }
                    appendLine("UPI Ref No: ${jp.upiRefNumber}")
                    appendLine("Package Amount: Rs ${jp.effectiveUnitAmountInr} · Received: Rs ${jp.effectiveTotalAmountInr}")
                    append("Verified: ${jp.matchPercent}% (${jp.matchedSlotsCount}/${jp.effectiveRequiredSlots} packages · Rs ${jp.matchedBundleAmountInr}) | Pending: Rs ${jp.pendingBundleAmountInr}")
                  }
                  val digits = jp.clientPhone.filter { it.isDigit() }
                  val waPhone = if (digits.length == 10) "91$digits" else digits
                  launchWhatsApp(context, waPhone, msg)
                },
                onDelete = {
                  onTicketsChanged(UpiTicketStore.deleteTicket(context, jp.ticketNumber))
                  Toast.makeText(context, "Deleted ${jp.ticketNumber}", Toast.LENGTH_SHORT).show()
                },
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun JointPaymentCard(
  ticket: UpiMismatchTicket,
  matchingMasterDbCount: Int,
  onMatchNextSlot: (String) -> Unit,
  onReplyWhatsApp: () -> Unit,
  onDelete: () -> Unit,
) {
  val serialStr = String.format(Locale.US, "%03d", ticket.serialNumber)
  val totalSlots = ticket.effectiveRequiredSlots
  val totalAmt = ticket.effectiveTotalAmountInr
  val unitAmt = ticket.effectiveUnitAmountInr
  val matchedAmt = ticket.matchedBundleAmountInr
  val pendingAmt = ticket.pendingBundleAmountInr
  val matchedPct = ticket.matchPercent
  val pendingPct = (100 - matchedPct).coerceAtLeast(0)
  val isComplete = ticket.status == UpiTicketStatus.CONFIRMED || matchedPct >= 100

  var nextCategory by remember(ticket.ticketNumber, ticket.matchedSlotsCount) {
    mutableStateOf(ticket.clientCategory.ifBlank { "Astro" })
  }

  Surface(
    shape = RoundedCornerShape(18.dp),
    color = IndigoElevated,
    border = BorderStroke(1.6.dp, if (isComplete) PaymentGreen else TrineTeal),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("joint_payment_card_${ticket.serialNumber}"),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // Top row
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
          color = if (isComplete) PaymentGreenContainer else TrineTealContainer,
          border = BorderStroke(1.dp, if (isComplete) PaymentGreen else TrineTeal),
        ) {
          Text(
            text = if (isComplete) "100% DONE" else "$matchedPct% · ${ticket.matchedSlotsCount}/$totalSlots",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = if (isComplete) PaymentGreen else TrineTeal,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
        IconButton(
          onClick = onDelete,
          modifier = Modifier.testTag("delete_joint_payment_${ticket.serialNumber}"),
        ) {
          Icon(
            imageVector = Icons.Default.Delete,
            contentDescription = "Delete joint payment record",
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
            .testTag("joint_reconciled_badge_${ticket.serialNumber}"),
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

      // Percentage Bar Card
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = MidnightSurface,
        border = BorderStroke(1.2.dp, if (isComplete) PaymentGreen else ChampagneGold),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = "Matched: $matchedPct% (Rs $matchedAmt / Rs $totalAmt)",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = PaymentGreen,
            )
            Text(
              text = "Pending: $pendingPct% (Rs $pendingAmt)",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
              color = if (pendingPct > 0) SquareCopper else StarlightDim,
            )
          }

          LinearProgressIndicator(
            progress = { ticket.matchProgressFraction },
            modifier = Modifier
              .fillMaxWidth()
              .height(12.dp)
              .clip(RoundedCornerShape(6.dp))
              .testTag("joint_payment_progress_bar_${ticket.serialNumber}"),
            color = PaymentGreen,
            trackColor = PaymentYellowContainer,
          )

          // Package & Received amounts summary
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = "1 Package: Rs $unitAmt",
              style = MaterialTheme.typography.labelSmall,
              color = StarlightMuted,
            )
            Text(
              text = "Received UPI: Rs $totalAmt",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = ChampagneGold,
            )
            Text(
              text = "DB Refs: $matchingMasterDbCount",
              style = MaterialTheme.typography.labelSmall,
              color = StarlightMuted,
            )
          }

          // Slots row (shown up to 5 per row)
          ticket.slotAssignments.indices.plus(ticket.matchedSlotsCount until totalSlots).distinct()
            .chunked(5)
            .forEach { rowIndices ->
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
                    border = BorderStroke(1.dp, if (isDone) PaymentGreen else PaymentYellow),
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
                        text = if (isDone && label.isNotBlank()) label else "₹$unitAmt",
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

          if (!isComplete) {
            HorizontalDivider(color = CelestialOutlineSubtle)
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              listOf("Vastu", "Astro").forEach { cat ->
                FilterChip(
                  selected = nextCategory == cat,
                  onClick = { nextCategory = cat },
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
                onClick = { onMatchNextSlot(nextCategory) },
                colors = ButtonDefaults.buttonColors(
                  containerColor = TrineTeal,
                  contentColor = Color.White,
                ),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                modifier = Modifier
                  .weight(1f)
                  .heightIn(min = 48.dp)
                  .testTag("joint_payment_match_slot_${ticket.serialNumber}"),
              ) {
                Text(
                  text = "Match #${ticket.matchedSlotsCount + 1} (₹$unitAmt)",
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }
      }

      // Client info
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
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(Icons.Default.Person, contentDescription = null, tint = StarlightMuted, modifier = Modifier.size(15.dp))
            Text(
              text = ticket.clientName.ifBlank { "Client" },
              style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
              color = StarlightIvory,
              modifier = Modifier.weight(1f),
            )
            Text(
              text = ticket.upiRefNumber,
              fontFamily = JetBrainsMonoFamily,
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = ChampagneGold,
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
                modifier = Modifier.testTag("joint_payment_whatsapp_${ticket.serialNumber}"),
              ) {
                Icon(
                  imageVector = Icons.Default.Chat,
                  contentDescription = "Send joint payment report on WhatsApp",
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
    }
  }
}
