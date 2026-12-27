package com.example.ui.components

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.astrology.DocumentExportHelper
import com.example.astrology.GiftBonusTicket
import com.example.astrology.GiftBonusTicketStatus
import com.example.astrology.PdfStatementMatcher
import com.example.astrology.SolutionClockCalculator
import com.example.ui.theme.CelestialOutline
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.IndigoElevated
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.PaymentGreen
import com.example.ui.theme.PaymentGreenContainer
import com.example.ui.theme.PaymentYellowContainer
import com.example.ui.theme.PaymentYellowText
import com.example.ui.theme.SquareCopper
import com.example.ui.theme.StarlightDim
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.TrineTeal

/**
 * Master DB dialog for resolving client Gift Bonus Request tickets.
 * When admin fills the Payment UPI Ref No and taps "Resolve & WhatsApp Client",
 * the ticket is marked RESOLVED, the UPI Ref No is locked against future searches,
 * and WhatsApp opens with a pre-filled payment confirmation message to the client.
 */
@Composable
fun GiftBonusTicketsDialog(
  tickets: List<GiftBonusTicket>,
  lockedUpiRefs: Set<String>,
  onResolveTicket: (ticketId: String, paymentUpiRefNo: String, onResolved: (GiftBonusTicket) -> Unit) -> Unit,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  var tabIndex by remember { mutableIntStateOf(0) } // 0 = Pending, 1 = Resolved, 2 = All
  var showExportDialog by remember { mutableStateOf(false) }
  val pendingCount = tickets.count { it.status == GiftBonusTicketStatus.PENDING }
  val resolvedCount = tickets.count { it.status == GiftBonusTicketStatus.RESOLVED }

  val filtered = remember(tickets, tabIndex) {
    when (tabIndex) {
      0 -> tickets.filter { it.status == GiftBonusTicketStatus.PENDING }
      1 -> tickets.filter { it.status == GiftBonusTicketStatus.RESOLVED }
      else -> tickets
    }
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = MidnightSurface,
      border = BorderStroke(1.5.dp, ChampagneGold.copy(alpha = 0.7f)),
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 22.dp)
        .testTag("gift_bonus_tickets_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f),
          ) {
            Icon(Icons.Default.CardGiftcard, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(24.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Gift Bonus Tickets",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = StarlightIvory,
              )
              Text(
                text = "UPI Ref भरकर Resolve करें और WhatsApp पर भेजें (UPI Ref Lock होगा)",
                style = MaterialTheme.typography.labelSmall,
                color = StarlightMuted,
              )
            }
          }
          IconButton(
            onClick = { showExportDialog = true },
            modifier = Modifier.testTag("export_gift_bonus_tickets_button"),
          ) {
            Icon(Icons.Default.Download, contentDescription = "Download Gift Bonus Tickets report", tint = ChampagneGold)
          }
          IconButton(onClick = onDismiss) {
            Icon(Icons.Default.Close, contentDescription = "Close gift bonus tickets", tint = StarlightMuted)
          }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          val tabs = listOf("Pending ($pendingCount)", "Resolved ($resolvedCount)", "All (${tickets.size})")
          tabs.forEachIndexed { idx, label ->
            val selected = tabIndex == idx
            FilterChip(
              selected = selected,
              onClick = { tabIndex = idx },
              label = { Text(label) },
              colors = FilterChipDefaults.filterChipColors(
                containerColor = IndigoElevated,
                labelColor = StarlightMuted,
                selectedContainerColor = GoldContainer,
                selectedLabelColor = ChampagneGold,
              ),
              modifier = Modifier.heightIn(min = 48.dp),
            )
          }
        }

        if (filtered.isEmpty()) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = IndigoElevated,
            border = BorderStroke(1.dp, CelestialOutline),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(18.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = if (tabIndex == 0) "No pending Gift Bonus tickets" else "No Gift Bonus tickets found",
                style = MaterialTheme.typography.titleSmall,
                color = StarlightIvory,
              )
              Text(
                text = "When clients tap Get Gift Bonus Request in Your Referral Records, their tickets appear here.",
                style = MaterialTheme.typography.bodySmall,
                color = StarlightMuted,
              )
            }
          }
        } else {
          filtered.forEach { ticket ->
            GiftBonusTicketAdminCard(
              ticket = ticket,
              lockedUpiRefs = lockedUpiRefs,
              onResolveAndWhatsApp = { refNo ->
                onResolveTicket(ticket.id, refNo) { resolved ->
                  val msg = GiftBonusTicket.buildPaymentWhatsAppMessage(resolved)
                  Toast.makeText(
                    context,
                    "Ticket ${resolved.ticketNumber} resolved · UPI Ref locked!",
                    Toast.LENGTH_SHORT,
                  ).show()
                  launchWhatsApp(context, resolved.whatsappNumber, msg)
                }
              },
              onResendWhatsApp = {
                val msg = GiftBonusTicket.buildPaymentWhatsAppMessage(ticket)
                launchWhatsApp(context, ticket.whatsappNumber, msg)
              },
            )
          }
        }
      }
    }
  }

  if (showExportDialog) {
    val payload = remember(tickets) {
      DocumentExportHelper.buildGiftBonusTicketsPayload(tickets)
    }
    ExportFormatDialog(
      dialogTitle = "Export Gift Bonus Tickets",
      payload = payload,
      onDismiss = { showExportDialog = false },
    )
  }
}

@Composable
private fun GiftBonusTicketAdminCard(
  ticket: GiftBonusTicket,
  lockedUpiRefs: Set<String>,
  onResolveAndWhatsApp: (String) -> Unit,
  onResendWhatsApp: () -> Unit,
) {
  val isResolved = ticket.status == GiftBonusTicketStatus.RESOLVED
  val isRefLocked = isResolved && PdfStatementMatcher.isRefLocked(ticket.paymentUpiRefNo, lockedUpiRefs)
  var refInput by remember(ticket.id) { mutableStateOf(ticket.paymentUpiRefNo) }
  var refError by remember(ticket.id) { mutableStateOf<String?>(null) }

  val borderColor = if (isResolved) PaymentGreen else ChampagneGold

  Surface(
    shape = RoundedCornerShape(14.dp),
    color = IndigoElevated,
    border = BorderStroke(1.2.dp, borderColor.copy(alpha = 0.65f)),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("gift_bonus_ticket_card_${ticket.ticketNumber}"),
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = ticket.ticketNumber,
          fontFamily = JetBrainsMonoFamily,
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = borderColor,
        )
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (isResolved) PaymentGreenContainer else PaymentYellowContainer)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        ) {
          Text(
            text = ticket.status.label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = if (isResolved) PaymentGreen else PaymentYellowText,
          )
        }
      }

      Text(
        text = "${ticket.clientName} · Rs ${ticket.requestedAmountInr}",
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        color = StarlightIvory,
      )
      Text(
        text = "Promoter: ${ticket.promoterId.ifBlank { "N/A" }} · Group: ${ticket.groupId.ifBlank { "N/A" }}",
        style = MaterialTheme.typography.labelSmall,
        color = StarlightMuted,
      )
      Text(
        text = "WhatsApp: ${ticket.whatsappNumber.ifBlank { "Not provided" }} · ${SolutionClockCalculator.formatDateTime(ticket.createdAtMillis)}",
        style = MaterialTheme.typography.labelSmall,
        color = StarlightMuted,
      )
      if (ticket.couponCodesSummary.isNotBlank()) {
        Text(
          text = "Coupons: ${ticket.couponCodesSummary}",
          fontFamily = JetBrainsMonoFamily,
          style = MaterialTheme.typography.labelSmall,
          color = TrineTeal,
        )
      }
      if (ticket.clientUpiId.isNotBlank()) {
        Text(
          text = "Client UPI ID: ${ticket.clientUpiId}",
          style = MaterialTheme.typography.labelSmall,
          color = ChampagneGold,
        )
      }
      if (ticket.clientNote.isNotBlank()) {
        Text(
          text = "Note: ${ticket.clientNote}",
          style = MaterialTheme.typography.bodySmall,
          color = StarlightDim,
        )
      }

      HorizontalDivider(color = CelestialOutline.copy(alpha = 0.45f))

      if (!isResolved) {
        OutlinedTextField(
          value = refInput,
          onValueChange = {
            refInput = it
            refError = null
          },
          label = { Text("Payment UPI Ref No *") },
          placeholder = { Text("Enter UPI Ref No paid to client") },
          singleLine = true,
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = PaymentGreen,
            unfocusedBorderColor = CelestialOutline,
            focusedLabelColor = PaymentGreen,
            unfocusedLabelColor = StarlightMuted,
            focusedTextColor = StarlightIvory,
            unfocusedTextColor = StarlightIvory,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("ticket_payment_upi_ref_input_${ticket.ticketNumber}"),
        )
        if (refError != null) {
          Text(text = refError!!, style = MaterialTheme.typography.bodySmall, color = SquareCopper)
        }
        Button(
          onClick = {
            val clean = refInput.trim()
            val norm = PdfStatementMatcher.normalizeForSearch(
              PdfStatementMatcher.extractReferenceToken(clean),
            )
            when {
              norm.length < 4 -> refError = "Please enter a valid UPI Ref No (min 4 characters)."
              norm in lockedUpiRefs -> refError = "This UPI Ref No is already LOCKED & used. Enter a unique Ref No."
              else -> onResolveAndWhatsApp(clean)
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = PaymentGreen, contentColor = Color.White),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("resolve_and_whatsapp_ticket_${ticket.ticketNumber}"),
        ) {
          Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.size(6.dp))
          Text("Resolve & WhatsApp Client", style = MaterialTheme.typography.labelLarge)
        }
      } else {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(Icons.Default.CheckCircle, contentDescription = null, tint = PaymentGreen, modifier = Modifier.size(16.dp))
              Text(
                text = "Paid Ref: ${ticket.paymentUpiRefNo}",
                fontFamily = JetBrainsMonoFamily,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = PaymentGreen,
              )
            }
            if (isRefLocked) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(Icons.Default.Lock, contentDescription = null, tint = SquareCopper, modifier = Modifier.size(13.dp))
                Text(
                  text = "UPI Ref Locked for further search",
                  style = MaterialTheme.typography.labelSmall,
                  color = SquareCopper,
                )
              }
            }
          }
          OutlinedButton(
            onClick = onResendWhatsApp,
            border = BorderStroke(1.dp, PaymentGreen.copy(alpha = 0.7f)),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.heightIn(min = 48.dp),
          ) {
            Icon(Icons.Default.Chat, contentDescription = null, tint = PaymentGreen, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.size(4.dp))
            Text("WhatsApp", color = PaymentGreen, style = MaterialTheme.typography.labelMedium)
          }
        }
      }
    }
  }
}
