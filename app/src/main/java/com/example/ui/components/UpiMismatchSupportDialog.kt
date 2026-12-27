package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.astrology.GPAY_NUMBER
import com.example.astrology.RECIPIENT_UPI_ID
import com.example.ui.theme.CelestialOutline
import com.example.ui.theme.ChampagneGold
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
import java.util.Locale

private fun buildUpiTicketWhatsAppMessage(ticket: UpiMismatchTicket): String {
  val serialStr = String.format(Locale.US, "%03d", ticket.serialNumber)
  return buildString {
    appendLine("AstrolabE - UPI Payment Verification Ticket")
    appendLine("--------------------------------")
    appendLine("Ticket No: ${ticket.ticketNumber}")
    appendLine("Date & Time: ${ticket.dateTimeLabel}")
    appendLine("Serial No: #$serialStr")
    appendLine("Package: ${ticket.packageTitle} (${ticket.clientCategory})")
    if (ticket.clientName.isNotBlank()) appendLine("Client: ${ticket.clientName}")
    if (ticket.clientPhone.isNotBlank()) appendLine("Phone: ${ticket.clientPhone}")
    appendLine("Your UPI Ref No: ${ticket.upiRefNumber}")
    appendLine("Amount: Rs ${ticket.amountLabel}")
    appendLine("Paid To UPI: $RECIPIENT_UPI_ID ($GPAY_NUMBER)")
    appendLine("--------------------------------")
    append("Please verify and update in Master DB. Your issue will be resolved in next 24 hours after confirmation from us.")
  }
}

private fun copyTicketText(context: Context, label: String, text: String) {
  val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
  clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
  Toast.makeText(context, "Copied $label", Toast.LENGTH_SHORT).show()
}

@Composable
fun UpiMismatchSupportDialog(
  initialRefNumber: String,
  initialAmount: String,
  packageTitle: String,
  packageAmountInr: Int = 0,
  clientName: String = "",
  clientPhone: String = "",
  clientCategory: String = "Astro",
  clientLocationOrBirth: String = "",
  existingTicket: UpiMismatchTicket?,
  onRefNumberEdited: (String) -> Unit,
  onTicketGenerated: (UpiMismatchTicket) -> Unit,
  onDismissToEditRef: () -> Unit,
) {
  val context = LocalContext.current
  var ticketRefNo by remember { mutableStateOf(initialRefNumber) }
  var ticketAmount by remember { mutableStateOf(initialAmount) }
  var validationError by remember { mutableStateOf<String?>(null) }
  var activeTicket by remember(existingTicket) { mutableStateOf(existingTicket) }

  Dialog(
    onDismissRequest = onDismissToEditRef,
    properties = DialogProperties(
      usePlatformDefaultWidth = false,
      dismissOnBackPress = true,
      dismissOnClickOutside = false,
    ),
  ) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = MidnightSurface,
      border = BorderStroke(2.dp, if (activeTicket != null) PaymentGreen else SquareCopper),
      shadowElevation = 8.dp,
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 18.dp)
        .testTag("upi_mismatch_support_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 18.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // Header Row with Close cross button
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Box(
            modifier = Modifier
              .size(44.dp)
              .clip(CircleShape)
              .background(if (activeTicket != null) PaymentGreenContainer else PaymentYellowContainer)
              .border(
                width = 1.5.dp,
                color = if (activeTicket != null) PaymentGreen else SquareCopper,
                shape = CircleShape,
              ),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = if (activeTicket != null) Icons.Default.ConfirmationNumber else Icons.Default.WarningAmber,
              contentDescription = null,
              tint = if (activeTicket != null) PaymentGreen else SquareCopper,
              modifier = Modifier.size(24.dp),
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "UPI Ref No Not Matched",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = SquareCopper,
            )
            Text(
              text = "UPI रेफ़रेंस नंबर मिलान नहीं हुआ",
              style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
              color = PaymentYellowText,
            )
          }
          IconButton(
            onClick = onDismissToEditRef,
            modifier = Modifier.testTag("upi_mismatch_close_button"),
          ) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = "Close popup and edit UPI ref no",
              tint = StarlightMuted,
            )
          }
        }

        // Bilingual Notice Card
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = PaymentYellowContainer,
          border = BorderStroke(1.2.dp, PaymentYellow),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = "Your UPI Ref No. is not yet updated in our records or you are filling wrong UPI Ref No. Please check and fill correct Ref No.",
              style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
              color = StarlightIvory,
            )
            HorizontalDivider(color = PaymentYellow.copy(alpha = 0.45f))
            Text(
              text = "आपका UPI रेफ़रेंस नंबर अभी हमारे रिकॉर्ड में अपडेट नहीं हुआ है या आप गलत UPI रेफ़रेंस नंबर भर रहे हैं। कृपया जाँच करें और सही रेफ़रेंस नंबर भरें।",
              style = MaterialTheme.typography.bodyMedium,
              color = PaymentYellowText,
            )
          }
        }

        // Primary action to jump back and edit Ref No on the locked GPay awaiting page
        OutlinedButton(
          onClick = onDismissToEditRef,
          border = BorderStroke(1.2.dp, ChampagneGold),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("check_edit_ref_button"),
        ) {
          Icon(
            imageVector = Icons.Default.Edit,
            contentDescription = null,
            tint = ChampagneGold,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "Check & Edit Ref No",
            color = ChampagneGold,
            style = MaterialTheme.typography.labelLarge,
          )
        }

        // 2-Field WhatsApp Support Column
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = IndigoElevated,
          border = BorderStroke(1.2.dp, CelestialOutline),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("upi_whatsapp_support_section"),
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Default.Chat,
                contentDescription = null,
                tint = PaymentGreen,
                modifier = Modifier.size(20.dp),
              )
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "If still match not found, WhatsApp to $GPAY_NUMBER",
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                  color = StarlightIvory,
                )
                Text(
                  text = "यदि फिर भी मिलान न हो तो $GPAY_NUMBER पर व्हाट्सएप करें",
                  style = MaterialTheme.typography.bodySmall,
                  color = StarlightMuted,
                )
              }
            }

            // Field 1: Your UPI Ref No
            OutlinedTextField(
              value = ticketRefNo,
              onValueChange = {
                ticketRefNo = it
                onRefNumberEdited(it)
                validationError = null
              },
              label = { Text("1. Your UPI Ref No") },
              placeholder = { Text("e.g. 412345678901") },
              singleLine = true,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("ticket_upi_ref_input"),
              colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ChampagneGold,
                unfocusedBorderColor = CelestialOutline,
                focusedLabelColor = ChampagneGold,
                unfocusedLabelColor = StarlightMuted,
                focusedTextColor = StarlightIvory,
                unfocusedTextColor = StarlightIvory,
                cursorColor = ChampagneGold,
              ),
            )

            // Field 2: Amount
            OutlinedTextField(
              value = ticketAmount,
              onValueChange = {
                ticketAmount = it
                validationError = null
              },
              label = { Text("2. Amount (Rs)") },
              placeholder = { Text("Enter paid amount") },
              singleLine = true,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("ticket_amount_input"),
              colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ChampagneGold,
                unfocusedBorderColor = CelestialOutline,
                focusedLabelColor = ChampagneGold,
                unfocusedLabelColor = StarlightMuted,
                focusedTextColor = StarlightIvory,
                unfocusedTextColor = StarlightIvory,
                cursorColor = ChampagneGold,
              ),
            )

            if (validationError != null) {
              Text(
                text = validationError!!,
                style = MaterialTheme.typography.bodySmall,
                color = SquareCopper,
              )
            }

            // Send Button -> creates Ticket No + Date/Time + Serial No + opens WhatsApp to 9855892912
            Button(
              onClick = {
                val cleanRef = ticketRefNo.trim()
                val cleanAmt = ticketAmount.trim()
                when {
                  cleanRef.isEmpty() -> {
                    validationError = "Please enter your UPI Ref No. / कृपया अपना UPI रेफ़रेंस नंबर भरें।"
                  }
                  cleanAmt.isEmpty() -> {
                    validationError = "Please enter the paid Amount. / कृपया भुगतान की गई राशि भरें।"
                  }
                  else -> {
                    val created = UpiTicketStore.createAndSave(
                      context = context,
                      upiRefNumber = cleanRef,
                      amountLabel = cleanAmt,
                      packageTitle = packageTitle,
                      packageAmountInr = packageAmountInr,
                      clientName = clientName,
                      clientPhone = clientPhone,
                      clientCategory = clientCategory,
                      clientLocationOrBirth = clientLocationOrBirth,
                    )
                    activeTicket = created
                    onTicketGenerated(created)
                    val waMsg = buildUpiTicketWhatsAppMessage(created)
                    launchWhatsApp(context, "91$GPAY_NUMBER", waMsg)
                  }
                }
              },
              colors = ButtonDefaults.buttonColors(
                containerColor = PaymentGreen,
                contentColor = Color.White,
              ),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .testTag("send_upi_ticket_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.Send,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "Send",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              )
            }
          }
        }

        // Generated Ticket Card
        activeTicket?.let { ticket ->
          val serialFormatted = String.format(Locale.US, "%03d", ticket.serialNumber)
          val waMsg = buildUpiTicketWhatsAppMessage(ticket)

          Surface(
            shape = RoundedCornerShape(16.dp),
            color = PaymentGreenContainer,
            border = BorderStroke(1.6.dp, PaymentGreen),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("upi_ticket_confirmation_card"),
          ) {
            Column(
              modifier = Modifier.padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Default.CheckCircle,
                  contentDescription = null,
                  tint = PaymentGreen,
                  modifier = Modifier.size(22.dp),
                )
                Text(
                  text = "Support Ticket Created",
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                  color = PaymentGreen,
                )
              }

              TicketDetailRow(label = "Ticket No", value = ticket.ticketNumber, mono = true)
              TicketDetailRow(label = "Date & Time", value = ticket.dateTimeLabel)
              TicketDetailRow(label = "Serial No", value = "#$serialFormatted", mono = true)
              TicketDetailRow(label = "Your UPI Ref No", value = ticket.upiRefNumber, mono = true)
              TicketDetailRow(label = "Amount", value = "Rs ${ticket.amountLabel}")

              HorizontalDivider(color = PaymentGreen.copy(alpha = 0.35f))

              Text(
                text = "Your issue will be resolved in next 24 hours after confirmation from us.",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = PaymentGreen,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
              )
              Text(
                text = "हमारी पुष्टि के बाद आपकी समस्या का समाधान अगले 24 घंटों में कर दिया जाएगा।",
                style = MaterialTheme.typography.bodySmall,
                color = StarlightIvory,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
              )

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                OutlinedButton(
                  onClick = { copyTicketText(context, "Ticket ${ticket.ticketNumber}", waMsg) },
                  border = BorderStroke(1.dp, PaymentGreen),
                  shape = RoundedCornerShape(10.dp),
                  modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("copy_upi_ticket_button"),
                ) {
                  Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = null,
                    tint = PaymentGreen,
                    modifier = Modifier.size(16.dp),
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("Copy", color = PaymentGreen, style = MaterialTheme.typography.labelLarge)
                }
                Button(
                  onClick = { launchWhatsApp(context, "91$GPAY_NUMBER", waMsg) },
                  colors = ButtonDefaults.buttonColors(
                    containerColor = PaymentGreen,
                    contentColor = Color.White,
                  ),
                  shape = RoundedCornerShape(10.dp),
                  modifier = Modifier
                    .weight(1.3f)
                    .heightIn(min = 48.dp)
                    .testTag("resend_whatsapp_ticket_button"),
                ) {
                  Icon(
                    imageVector = Icons.Default.Chat,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("WhatsApp", style = MaterialTheme.typography.labelLarge)
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun TicketDetailRow(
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
      style = MaterialTheme.typography.labelMedium,
      color = StarlightMuted,
    )
    Text(
      text = value,
      fontFamily = if (mono) JetBrainsMonoFamily else null,
      style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
      color = StarlightIvory,
    )
  }
}
