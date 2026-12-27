package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.PictureAsPdf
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.astrology.PdfStatementMatcher
import com.example.data.ManualUpiRecordEntity
import com.example.data.WaitingListEntity
import com.example.ui.theme.CelestialOutline
import com.example.ui.theme.CelestialOutlineSubtle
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

@Composable
fun ManualUpiRecordsDialog(
  sourcePdfName: String,
  records: List<ManualUpiRecordEntity>,
  entries: List<WaitingListEntity>,
  lockedUpiRefs: Set<String> = emptySet(),
  onAddRecord: (ManualUpiRecordEntity, onMatchedPurchasers: (List<String>) -> Unit) -> Unit,
  onDeleteRecord: (Long) -> Unit,
  onMatchAll: (onResult: (List<String>) -> Unit) -> Unit,
  onDismiss: () -> Unit,
) {
  var upiRefInput by remember { mutableStateOf("") }
  var amountInput by remember { mutableStateOf("") }
  var payerNameInput by remember { mutableStateOf("") }
  var dateNoteInput by remember { mutableStateOf("") }
  var errorText by remember { mutableStateOf<String?>(null) }
  var feedbackText by remember { mutableStateOf<String?>(null) }
  var feedbackPositive by remember { mutableStateOf(false) }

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
    properties = DialogProperties(
      dismissOnBackPress = true,
      dismissOnClickOutside = false,
    ),
  ) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = MidnightSurface,
      border = BorderStroke(1.5.dp, CelestialOutline),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("manual_upi_records_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = "Fill UPI Reference Records",
          style = MaterialTheme.typography.headlineMedium,
          color = StarlightIvory,
        )
        Text(
          text = "Enter UPI reference numbers manually from your GPay payment PDF. Any matching purchaser UPI reference will be confirmed and unlock Add Contact Details.",
          style = MaterialTheme.typography.bodySmall,
          color = StarlightMuted,
        )

        if (sourcePdfName.isNotBlank()) {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = IndigoElevated,
            border = BorderStroke(1.dp, CelestialOutlineSubtle),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(16.dp))
              Text(
                text = "PDF: $sourcePdfName",
                style = MaterialTheme.typography.labelSmall,
                color = ChampagneGold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }

        // Manual entry form
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = IndigoElevated,
          border = BorderStroke(1.dp, CelestialOutline),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = "Add Record From GPay Payment PDF",
              style = MaterialTheme.typography.labelLarge,
              color = ChampagneGold,
            )

            OutlinedTextField(
              value = upiRefInput,
              onValueChange = {
                upiRefInput = it
                errorText = null
              },
              label = { Text("UPI Reference Number *") },
              singleLine = true,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("manual_upi_ref_input"),
              colors = fieldColors,
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              OutlinedTextField(
                value = amountInput,
                onValueChange = { amountInput = it },
                label = { Text("Amount (Rs)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                  .weight(0.9f)
                  .testTag("manual_upi_amount_input"),
                colors = fieldColors,
              )
              OutlinedTextField(
                value = payerNameInput,
                onValueChange = { payerNameInput = it },
                label = { Text("Payer Name") },
                singleLine = true,
                modifier = Modifier
                  .weight(1.1f)
                  .testTag("manual_upi_payer_input"),
                colors = fieldColors,
              )
            }

            OutlinedTextField(
              value = dateNoteInput,
              onValueChange = { dateNoteInput = it },
              label = { Text("Payment Date / Note (optional)") },
              singleLine = true,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("manual_upi_date_input"),
              colors = fieldColors,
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
                val token = PdfStatementMatcher.extractReferenceToken(upiRefInput.trim())
                val normalized = PdfStatementMatcher.normalizeForSearch(token)
                if (normalized.length < 4) {
                  errorText = "Please enter a valid UPI Reference Number (at least 4 characters)."
                  return@Button
                }
                if (records.any { it.normalizedRef == normalized }) {
                  errorText = "This UPI Reference Number is already saved in manual records."
                  return@Button
                }
                val newRecord = ManualUpiRecordEntity(
                  upiReference = token,
                  normalizedRef = normalized,
                  payerName = payerNameInput.trim(),
                  amountLabel = amountInput.trim(),
                  paymentDate = dateNoteInput.trim(),
                  sourcePdfName = sourcePdfName.trim(),
                )
                onAddRecord(newRecord) { matchedNames ->
                  if (matchedNames.isNotEmpty()) {
                    feedbackPositive = true
                    feedbackText = "Match Found! Unlocked Add Contact Details for: ${matchedNames.joinToString(", ")}"
                  } else {
                    feedbackPositive = false
                    feedbackText = "Saved record $token. It will automatically match when a purchaser enters this UPI reference."
                  }
                }
                upiRefInput = ""
                amountInput = ""
                payerNameInput = ""
                dateNoteInput = ""
                errorText = null
              },
              colors = ButtonDefaults.buttonColors(
                containerColor = ChampagneGold,
                contentColor = Color.White,
              ),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("save_manual_upi_record_button"),
            ) {
              Icon(Icons.Default.AddCircleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.size(6.dp))
              Text("Save UPI Record", style = MaterialTheme.typography.labelLarge)
            }
          }
        }

        if (feedbackText != null) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (feedbackPositive) PaymentGreenContainer else PaymentYellowContainer,
            border = BorderStroke(1.2.dp, if (feedbackPositive) PaymentGreen else PaymentYellow),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = if (feedbackPositive) Icons.Default.CheckCircle else Icons.Default.FactCheck,
                contentDescription = null,
                tint = if (feedbackPositive) PaymentGreen else PaymentYellowText,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = feedbackText!!,
                style = MaterialTheme.typography.bodySmall,
                color = if (feedbackPositive) PaymentGreen else PaymentYellowText,
                fontWeight = FontWeight.SemiBold,
              )
            }
          }
        }

        if (records.isNotEmpty()) {
          OutlinedButton(
            onClick = {
              onMatchAll { matchedNames ->
                if (matchedNames.isNotEmpty()) {
                  feedbackPositive = true
                  feedbackText = "Match Found! Unlocked Add Contact Details for: ${matchedNames.joinToString(", ")}"
                } else {
                  feedbackPositive = false
                  feedbackText = "Checked all saved records — no new pending purchaser matches found."
                }
              }
            },
            border = BorderStroke(1.2.dp, PaymentGreen),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 48.dp)
              .testTag("match_manual_records_button"),
          ) {
            Icon(Icons.Default.FactCheck, contentDescription = null, tint = PaymentGreen, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.size(6.dp))
            Text("Match All With Purchasers", color = PaymentGreen, style = MaterialTheme.typography.labelLarge)
          }
        }

        HorizontalDivider(color = CelestialOutlineSubtle)

        Text(
          text = "Saved Manual Records (${records.size})",
          style = MaterialTheme.typography.titleSmall,
          color = StarlightIvory,
        )

        if (records.isEmpty()) {
          Text(
            text = "No manual UPI reference records added yet. Copy UPI reference numbers from your GPay PDF above.",
            style = MaterialTheme.typography.bodySmall,
            color = StarlightDim,
          )
        } else {
          records.forEach { rec ->
            val matchedEntry = entries.firstOrNull {
              PdfStatementMatcher.matchesReference(it.paymentReference, rec.upiReference)
            }
            val isMatched = matchedEntry != null
            val isLocked = PdfStatementMatcher.isRefLocked(rec.upiReference, lockedUpiRefs)
            val cardBg = when {
              isLocked -> IndigoElevated
              isMatched -> PaymentGreenContainer
              else -> IndigoElevated
            }
            val cardBorder = when {
              isLocked -> SquareCopper.copy(alpha = 0.7f)
              isMatched -> PaymentGreen
              else -> CelestialOutline
            }

            Surface(
              shape = RoundedCornerShape(12.dp),
              color = cardBg,
              border = BorderStroke(1.dp, cardBorder),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("manual_upi_record_card_${rec.id}"),
            ) {
              Row(
                modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                  Text(
                    text = rec.upiReference,
                    fontFamily = JetBrainsMonoFamily,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (isMatched) PaymentGreen else if (isLocked) SquareCopper else StarlightIvory,
                    fontWeight = FontWeight.Bold,
                  )
                  val metaParts = buildList {
                    if (rec.amountLabel.isNotBlank()) add("Rs ${rec.amountLabel}")
                    if (rec.payerName.isNotBlank()) add(rec.payerName)
                    if (rec.paymentDate.isNotBlank()) add(rec.paymentDate)
                  }
                  if (metaParts.isNotEmpty()) {
                    Text(
                      text = metaParts.joinToString(" · "),
                      style = MaterialTheme.typography.labelSmall,
                      color = StarlightMuted,
                    )
                  }
                  Text(
                    text = when {
                      isLocked && isMatched -> "LOCKED · USED (100% Matched · ${matchedEntry!!.personName})"
                      isLocked -> "LOCKED · USED (Excluded from further search)"
                      isMatched -> "Matched · ${matchedEntry!!.personName}"
                      else -> "Waiting for purchaser match"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = when {
                      isLocked -> SquareCopper
                      isMatched -> PaymentGreen
                      else -> PaymentYellowText
                    },
                    fontWeight = FontWeight.SemiBold,
                  )
                }
                IconButton(
                  onClick = { onDeleteRecord(rec.id) },
                  modifier = Modifier.testTag("delete_manual_upi_${rec.id}"),
                ) {
                  Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete UPI reference record",
                    tint = SquareCopper.copy(alpha = 0.85f),
                    modifier = Modifier.size(20.dp),
                  )
                }
              }
            }
          }
        }

        TextButton(
          onClick = onDismiss,
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        ) {
          Text("Close", color = ChampagneGold)
        }
      }
    }
  }
}

@Composable
fun EditContactDetailsDialog(
  entry: WaitingListEntity,
  onSave: (phone: String, whatsapp: String, email: String) -> Unit,
  onDismiss: () -> Unit,
) {
  var phone by remember(entry.id) { mutableStateOf(entry.phoneNumber) }
  var whatsapp by remember(entry.id) { mutableStateOf(entry.whatsappNumber) }
  var sameAsPhone by remember(entry.id) {
    mutableStateOf(entry.whatsappNumber.isBlank() || entry.whatsappNumber == entry.phoneNumber)
  }
  var email by remember(entry.id) { mutableStateOf(entry.emailAddress) }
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
    properties = DialogProperties(
      dismissOnBackPress = true,
      dismissOnClickOutside = false,
    ),
  ) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = MidnightSurface,
      border = BorderStroke(2.dp, PaymentGreen),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("edit_contact_details_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(Icons.Default.CheckCircle, contentDescription = null, tint = PaymentGreen, modifier = Modifier.size(22.dp))
          Text(
            text = "Add Contact Details",
            style = MaterialTheme.typography.headlineMedium,
            color = PaymentGreen,
          )
        }

        Text(
          text = "${entry.personName} · ${entry.packageTitle} (${entry.priceLabel})",
          style = MaterialTheme.typography.bodySmall,
          color = StarlightMuted,
        )

        OutlinedTextField(
          value = phone,
          onValueChange = {
            phone = it
            if (sameAsPhone) whatsapp = it
            errorText = null
          },
          label = { Text("Phone Number") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("contact_phone_input"),
          colors = fieldColors,
        )

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable {
              sameAsPhone = !sameAsPhone
              if (sameAsPhone) whatsapp = phone
            }
            .padding(horizontal = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Box(
            modifier = Modifier
              .size(22.dp)
              .clip(RoundedCornerShape(6.dp))
              .background(if (sameAsPhone) ChampagneGold else MidnightSurface)
              .border(1.2.dp, if (sameAsPhone) ChampagneGold else CelestialOutline, RoundedCornerShape(6.dp)),
            contentAlignment = Alignment.Center,
          ) {
            if (sameAsPhone) {
              Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
            }
          }
          Text(
            text = "WhatsApp number is same as phone number",
            style = MaterialTheme.typography.bodySmall,
            color = StarlightMuted,
          )
        }

        if (!sameAsPhone) {
          OutlinedTextField(
            value = whatsapp,
            onValueChange = {
              whatsapp = it
              errorText = null
            },
            label = { Text("WhatsApp Number") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("contact_whatsapp_input"),
            colors = fieldColors,
          )
        }

        OutlinedTextField(
          value = email,
          onValueChange = {
            email = it
            errorText = null
          },
          label = { Text("Email Address") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("contact_email_input"),
          colors = fieldColors,
        )

        if (errorText != null) {
          Text(text = errorText!!, style = MaterialTheme.typography.bodySmall, color = SquareCopper)
        }

        Button(
          onClick = {
            val cleanPhone = phone.trim()
            val cleanWa = if (sameAsPhone) cleanPhone else whatsapp.trim()
            val cleanEmail = email.trim()
            if (cleanPhone.isEmpty() && cleanWa.isEmpty() && cleanEmail.isEmpty()) {
              errorText = "Please enter at least a phone number, WhatsApp number, or email address."
              return@Button
            }
            onSave(cleanPhone, cleanWa, cleanEmail)
          },
          colors = ButtonDefaults.buttonColors(containerColor = PaymentGreen, contentColor = Color.White),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .testTag("save_contact_details_button"),
        ) {
          Text("Save Contact Details", style = MaterialTheme.typography.titleSmall)
        }

        TextButton(
          onClick = onDismiss,
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        ) {
          Text("Cancel", color = StarlightMuted)
        }
      }
    }
  }
}
