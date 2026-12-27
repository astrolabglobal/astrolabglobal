package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.astrology.GroupPromoterSummary
import com.example.ui.theme.CelestialOutline
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.PaymentGreen
import com.example.ui.theme.SquareCopper
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted

/**
 * Client-side dialog launched from "Get Gift Bonus Request" inside Your Referral Records
 * to raise a ticket directly with My Master Database.
 */
@Composable
fun GiftBonusRequestDialog(
  summary: GroupPromoterSummary,
  onSubmit: (
    clientName: String,
    whatsappNumber: String,
    requestedAmountInr: Int,
    couponCodesSummary: String,
    clientUpiId: String,
    clientNote: String,
  ) -> Unit,
  onDismiss: () -> Unit,
) {
  val confirmedCoupons = remember(summary.referredRecords) {
    summary.referredRecords
      .filter { it.isSchemeEligible && it.isConfirmed }
      .map { it.giftCouponCode }
      .joinToString(", ")
  }
  var clientName by remember { mutableStateOf(summary.selfDisplayName) }
  var whatsapp by remember { mutableStateOf("") }
  var amountText by remember {
    mutableStateOf(summary.totalBonusEarnedInr.takeIf { it > 0 }?.toString().orEmpty())
  }
  var couponCodes by remember { mutableStateOf(confirmedCoupons) }
  var upiId by remember { mutableStateOf("") }
  var note by remember { mutableStateOf("") }
  var errorText by remember { mutableStateOf<String?>(null) }

  val fieldColors = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = ChampagneGold,
    unfocusedBorderColor = CelestialOutline,
    focusedLabelColor = ChampagneGold,
    unfocusedLabelColor = StarlightMuted,
    focusedTextColor = StarlightIvory,
    unfocusedTextColor = StarlightIvory,
    cursorColor = ChampagneGold,
  )

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(dismissOnBackPress = true, dismissOnClickOutside = false),
  ) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = MidnightSurface,
      border = BorderStroke(1.5.dp, PaymentGreen.copy(alpha = 0.7f)),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("gift_bonus_request_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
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
            Icon(Icons.Default.CardGiftcard, contentDescription = null, tint = PaymentGreen, modifier = Modifier.size(24.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Get Gift Bonus Request",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = StarlightIvory,
              )
              Text(
                text = "Master DB को गिफ्ट बोनस टिकट भेजें",
                style = MaterialTheme.typography.labelSmall,
                color = StarlightMuted,
              )
            }
          }
          IconButton(onClick = onDismiss) {
            Icon(Icons.Default.Close, contentDescription = "Close bonus request dialog", tint = StarlightMuted)
          }
        }

        Text(
          text = "Promoter ID: ${summary.promoterId ?: "Pending"} · Group ID: ${summary.groupId}",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
          color = ChampagneGold,
        )

        OutlinedTextField(
          value = clientName,
          onValueChange = {
            clientName = it
            errorText = null
          },
          label = { Text("Your Name *") },
          singleLine = true,
          colors = fieldColors,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("gift_bonus_name_input"),
        )

        OutlinedTextField(
          value = whatsapp,
          onValueChange = {
            whatsapp = it
            errorText = null
          },
          label = { Text("WhatsApp Number (for payment confirmation) *") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
          colors = fieldColors,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("gift_bonus_whatsapp_input"),
        )

        OutlinedTextField(
          value = amountText,
          onValueChange = {
            amountText = it.filter { ch -> ch.isDigit() }
            errorText = null
          },
          label = { Text("Requested Gift Bonus Amount (Rs) *") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          colors = fieldColors,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("gift_bonus_amount_input"),
        )

        OutlinedTextField(
          value = couponCodes,
          onValueChange = {
            couponCodes = it
            errorText = null
          },
          label = { Text("Gift Coupon Code(s)") },
          placeholder = { Text("e.g. AST-GFT-1009-...") },
          maxLines = 3,
          colors = fieldColors,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("gift_bonus_coupons_input"),
        )

        OutlinedTextField(
          value = upiId,
          onValueChange = { upiId = it },
          label = { Text("Your UPI ID (optional)") },
          singleLine = true,
          colors = fieldColors,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("gift_bonus_upi_input"),
        )

        OutlinedTextField(
          value = note,
          onValueChange = { note = it },
          label = { Text("Note / Remarks (optional)") },
          maxLines = 2,
          colors = fieldColors,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("gift_bonus_note_input"),
        )

        if (errorText != null) {
          Text(
            text = errorText!!,
            style = MaterialTheme.typography.bodySmall,
            color = SquareCopper,
          )
        }

        Button(
          onClick = {
            val cleanName = clientName.trim()
            val cleanWa = whatsapp.trim()
            val amount = amountText.trim().toIntOrNull() ?: 0
            when {
              cleanName.isBlank() -> errorText = "Please enter your name."
              cleanWa.length < 8 -> errorText = "Please enter a valid WhatsApp number."
              amount <= 0 -> errorText = "Please enter a valid bonus amount greater than 0."
              else -> onSubmit(cleanName, cleanWa, amount, couponCodes.trim(), upiId.trim(), note.trim())
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = PaymentGreen, contentColor = Color.White),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .testTag("submit_gift_bonus_request_button"),
        ) {
          Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.size(6.dp))
          Text("Submit Gift Bonus Ticket", style = MaterialTheme.typography.titleSmall)
        }
      }
    }
  }
}
