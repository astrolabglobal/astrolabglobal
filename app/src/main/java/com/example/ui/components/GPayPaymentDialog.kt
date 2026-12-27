package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.astrology.GPAY_NUMBER
import com.example.astrology.PdfStatementMatcher
import com.example.astrology.RECIPIENT_UPI_ID
import com.example.astrology.SolutionPackage
import com.example.data.ManualUpiRecordEntity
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

/**
 * Payment dialog triggered when tapping any of the 5 packages.
 * Permanently fills the recipient GPay UPI ID: 888healthcaresystems@okicici (linked to 9855892912).
 * Starts with a YELLOW border and keeps "Add Contact Details" disabled until payment is
 * confirmed as received at 888healthcaresystems@okicici.
 * Shows the UPI Reference Number input box directly on the page.
 */
@Composable
fun GPayPaymentDialog(
  selectedPackage: SolutionPackage,
  manualUpiRecords: List<ManualUpiRecordEntity> = emptyList(),
  lockedUpiRefs: Set<String> = emptySet(),
  clientName: String = "",
  clientPhone: String = "",
  clientCategory: String = "Astro",
  clientLocationOrBirth: String = "",
  onLockUpiRef: (String) -> Unit = {},
  onContinueToMasterDb: (paymentConfirmed: Boolean, paymentRef: String, confirmedAtMillis: Long?) -> Unit,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current

  // Direct UPI Reference Number state
  var senderRefNumber by remember { mutableStateOf("") }
  var senderInfoError by remember { mutableStateOf<String?>(null) }
  var senderInfoSaved by remember { mutableStateOf(false) }
  var confirmedAtMillis by remember { mutableStateOf<Long?>(null) }
  var isMismatchLocked by remember { mutableStateOf(false) }
  var showMismatchPopup by remember { mutableStateOf(false) }
  var generatedTicket by remember { mutableStateOf<UpiMismatchTicket?>(null) }
  var jointPaymentTicket by remember { mutableStateOf<UpiMismatchTicket?>(null) }
  var lastJointRecordedNormRef by remember { mutableStateOf("") }
  var matchedInSessionRecord by remember { mutableStateOf<ManualUpiRecordEntity?>(null) }
  var showUpiAppsPopup by remember { mutableStateOf(false) }

  // Match purchaser's saved UPI reference against non-locked manual records entered in Master DB
  val matchedManualRecord = remember(senderRefNumber, senderInfoSaved, manualUpiRecords, lockedUpiRefs, matchedInSessionRecord) {
    if (!senderInfoSaved || senderRefNumber.isBlank()) {
      null
    } else if (matchedInSessionRecord != null && PdfStatementMatcher.matchesReference(senderRefNumber, matchedInSessionRecord!!.upiReference)) {
      matchedInSessionRecord
    } else if (PdfStatementMatcher.isRefLocked(senderRefNumber, lockedUpiRefs)) {
      null
    } else {
      manualUpiRecords.firstOrNull { record ->
        !PdfStatementMatcher.isRefLocked(record.upiReference, lockedUpiRefs) &&
          PdfStatementMatcher.matchesReference(senderRefNumber, record.upiReference)
      }
    }
  }
  val isPaymentConfirmed = matchedManualRecord != null

  val combinedReference = remember(senderRefNumber, senderInfoSaved) {
    if (senderInfoSaved && senderRefNumber.isNotBlank()) "Ref: ${senderRefNumber.trim()}" else ""
  }

  val borderColor by animateColorAsState(
    targetValue = if (isPaymentConfirmed) PaymentGreen else PaymentYellow,
    animationSpec = tween(durationMillis = 360),
    label = "gpay_border_color",
  )
  val bannerBg by animateColorAsState(
    targetValue = if (isPaymentConfirmed) PaymentGreenContainer else PaymentYellowContainer,
    animationSpec = tween(durationMillis = 360),
    label = "gpay_banner_bg",
  )
  val accentTextColor = if (isPaymentConfirmed) PaymentGreen else PaymentYellowText

  val canDismissDialog = !isMismatchLocked || isPaymentConfirmed || generatedTicket != null

  Dialog(
    onDismissRequest = {
      if (canDismissDialog) onDismiss()
    },
    properties = DialogProperties(
      usePlatformDefaultWidth = false,
      dismissOnBackPress = canDismissDialog,
      dismissOnClickOutside = false,
    ),
  ) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = MidnightSurface,
      border = BorderStroke(3.dp, borderColor),
      shadowElevation = 6.dp,
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 20.dp)
        .testTag(if (isPaymentConfirmed) "gpay_dialog_confirmed" else "gpay_dialog_pending"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(11.dp),
      ) {
        Box(
          modifier = Modifier
            .size(54.dp)
            .clip(CircleShape)
            .background(bannerBg)
            .border(2.dp, borderColor, CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = if (isPaymentConfirmed) Icons.Default.CheckCircle else Icons.Default.AccountBalanceWallet,
            contentDescription = null,
            tint = borderColor,
            modifier = Modifier.size(28.dp),
          )
        }

        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bannerBg)
            .border(1.dp, borderColor.copy(alpha = 0.65f), RoundedCornerShape(20.dp))
            .padding(horizontal = 12.dp, vertical = 5.dp),
        ) {
          Text(
            text = when {
              isPaymentConfirmed -> "PAYMENT CONFIRMED · $RECIPIENT_UPI_ID"
              isMismatchLocked -> "LOCKED · AWAITING GPAY CONFIRMATION"
              else -> "AWAITING GPAY CONFIRMATION"
            },
            style = MaterialTheme.typography.labelSmall,
            color = if (isMismatchLocked && !isPaymentConfirmed) SquareCopper else accentTextColor,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
          )
        }

        Text(
          text = if (isPaymentConfirmed) {
            "Payment Received · Confirmed"
          } else {
            "Pay GPay at $GPAY_NUMBER"
          },
          style = MaterialTheme.typography.headlineMedium,
          color = if (isPaymentConfirmed) PaymentGreen else StarlightIvory,
          textAlign = TextAlign.Center,
        )

        Text(
          text = "Personalized human astrology & Vastu consultation service · व्यक्तिगत ज्योतिष एवं वास्तु परामर्श सेवा",
          style = MaterialTheme.typography.bodySmall,
          color = StarlightMuted,
          textAlign = TextAlign.Center,
        )

        // Package summary strip
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = bannerBg,
          border = BorderStroke(1.2.dp, borderColor.copy(alpha = 0.55f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = selectedPackage.title,
                style = MaterialTheme.typography.titleSmall,
                color = StarlightIvory,
              )
              Text(
                text = selectedPackage.durationLabel,
                style = MaterialTheme.typography.bodySmall,
                color = StarlightMuted,
              )
            }
            Text(
              text = selectedPackage.priceLabel,
              style = MaterialTheme.typography.titleLarge,
              color = accentTextColor,
              fontWeight = FontWeight.Bold,
            )
          }
        }

        // Permanently filled Recipient GPay Number + UPI ID card
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = if (isPaymentConfirmed) PaymentGreenContainer else PaymentYellowContainer,
          border = BorderStroke(1.5.dp, borderColor),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Recipient GPay Number",
                  style = MaterialTheme.typography.labelSmall,
                  color = accentTextColor,
                )
                Text(
                  text = GPAY_NUMBER,
                  fontFamily = JetBrainsMonoFamily,
                  style = MaterialTheme.typography.titleMedium,
                  color = StarlightIvory,
                  fontWeight = FontWeight.Bold,
                )
              }
              OutlinedButton(
                onClick = { copyToClipboard(context, "GPay Number", GPAY_NUMBER) },
                border = BorderStroke(1.dp, borderColor),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                  .heightIn(min = 48.dp)
                  .testTag("copy_gpay_button"),
              ) {
                Icon(Icons.Default.ContentCopy, contentDescription = null, tint = accentTextColor, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.size(4.dp))
                Text("Copy", color = accentTextColor, style = MaterialTheme.typography.labelMedium)
              }
            }

            HorizontalDivider(color = borderColor.copy(alpha = 0.35f))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Recipient GPay UPI ID (Permanent)",
                  style = MaterialTheme.typography.labelSmall,
                  color = accentTextColor,
                )
                Text(
                  text = RECIPIENT_UPI_ID,
                  fontFamily = JetBrainsMonoFamily,
                  style = MaterialTheme.typography.bodySmall,
                  color = StarlightIvory,
                  fontWeight = FontWeight.Bold,
                )
              }
              OutlinedButton(
                onClick = { copyToClipboard(context, "UPI ID", RECIPIENT_UPI_ID) },
                border = BorderStroke(1.dp, borderColor),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                  .heightIn(min = 48.dp)
                  .testTag("copy_upi_id_button"),
              ) {
                Icon(Icons.Default.ContentCopy, contentDescription = null, tint = accentTextColor, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.size(4.dp))
                Text("Copy", color = accentTextColor, style = MaterialTheme.typography.labelMedium)
              }
            }
          }
        }

        if (!isPaymentConfirmed) {
          // Direct Pay Now button opening GPay / PhonePe / Paytm / BHIM / other UPI options popup
          Button(
            onClick = { showUpiAppsPopup = true },
            colors = ButtonDefaults.buttonColors(
              containerColor = PaymentGreen,
              contentColor = Color.White,
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 52.dp)
              .testTag("awaiting_gpay_pay_now_button"),
          ) {
            Icon(
              imageVector = Icons.Default.Payment,
              contentDescription = null,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text(
              text = "Pay Now · ${selectedPackage.priceLabel} (GPay / PhonePe / UPI)",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            )
          }

          // UPI Reference Number column shown directly on the page
          Text(
            text = "Please enter UPI reference number of your payment",
            style = MaterialTheme.typography.bodySmall,
            color = PaymentYellowText,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier
              .fillMaxWidth()
              .padding(top = 2.dp)
              .testTag("upi_reference_note"),
          )

          Surface(
            shape = RoundedCornerShape(14.dp),
            color = IndigoElevated,
            border = BorderStroke(1.2.dp, ChampagneGold.copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = "Enter the UPI Reference Number of your payment to $RECIPIENT_UPI_ID.",
                style = MaterialTheme.typography.labelSmall,
                color = StarlightMuted,
              )
              OutlinedTextField(
                value = senderRefNumber,
                onValueChange = {
                  senderRefNumber = it
                  senderInfoError = null
                  senderInfoSaved = false
                  matchedInSessionRecord = null
                },
                label = { Text("UPI Reference Number") },
                placeholder = { Text("e.g. 412345678901") },
                singleLine = true,
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("sender_upi_ref_input"),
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
              if (senderInfoError != null) {
                Text(
                  text = senderInfoError!!,
                  style = MaterialTheme.typography.bodySmall,
                  color = SquareCopper,
                )
              }
              Button(
                onClick = {
                  val cleanRef = senderRefNumber.trim()
                  if (cleanRef.isEmpty()) {
                    senderInfoError = "Please enter the UPI Reference Number of your payment."
                  } else if (PdfStatementMatcher.isRefLocked(cleanRef, lockedUpiRefs)) {
                    senderInfoSaved = false
                    confirmedAtMillis = null
                    senderInfoError = "This UPI Reference Number is already 100% matched and LOCKED. It cannot be used again."
                  } else {
                    senderInfoSaved = true
                    senderInfoError = null
                    val match = manualUpiRecords.firstOrNull { record ->
                      !PdfStatementMatcher.isRefLocked(record.upiReference, lockedUpiRefs) &&
                        PdfStatementMatcher.matchesReference(cleanRef, record.upiReference)
                    }
                    if (match != null) {
                      isMismatchLocked = false
                      showMismatchPopup = false
                      matchedInSessionRecord = match
                      confirmedAtMillis = System.currentTimeMillis()
                      onLockUpiRef(match.upiReference.ifBlank { cleanRef })
                      val receivedAmt = parseUpiAmountInr(match.amountLabel)
                      val pkgAmt = selectedPackage.amountInr
                      if (receivedAmt != null && pkgAmt > 0 && receivedAmt > pkgAmt) {
                        val refKey = match.upiReference.ifBlank { cleanRef }
                        val normKey = normalizeUpiRef(refKey)
                        val shouldAdvance = normKey != lastJointRecordedNormRef
                        val jp = UpiTicketStore.upsertJointPaymentMatch(
                          context = context,
                          upiRefNumber = refKey,
                          packageAmountInr = pkgAmt,
                          receivedAmountInr = receivedAmt,
                          packageTitle = selectedPackage.title,
                          clientName = clientName,
                          clientPhone = clientPhone,
                          clientCategory = clientCategory,
                          clientLocationOrBirth = clientLocationOrBirth,
                          sourceLabel = "GPay Payment Details",
                          advanceSlotIfExisting = shouldAdvance,
                        )
                        lastJointRecordedNormRef = normKey
                        jointPaymentTicket = jp
                        val syncSuffix = if (jp.isReconciled) {
                          " · Reconciled ↔ ${jp.linkedTicketNumbers.joinToString(", ")}"
                        } else {
                          ""
                        }
                        Toast.makeText(
                          context,
                          "Joint Payment (Rs $receivedAmt for Rs $pkgAmt pack) · ${jp.matchPercent}% matched$syncSuffix",
                          Toast.LENGTH_LONG,
                        ).show()
                      } else {
                        jointPaymentTicket = null
                        Toast.makeText(
                          context,
                          "Match Found! OK — Add Contact Details unlocked.",
                          Toast.LENGTH_SHORT,
                        ).show()
                      }
                    } else {
                      confirmedAtMillis = null
                      isMismatchLocked = true
                      showMismatchPopup = true
                    }
                  }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Color.White),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .heightIn(min = 48.dp)
                  .testTag("save_sender_info_button"),
              ) {
                Text("Verify & Save UPI Ref No", style = MaterialTheme.typography.labelLarge)
              }
            }
          }

          if (isMismatchLocked) {
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = PaymentYellowContainer,
              border = BorderStroke(1.5.dp, SquareCopper),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("gpay_mismatch_locked_banner"),
            ) {
              Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(
                    imageVector = Icons.Default.WarningAmber,
                    contentDescription = null,
                    tint = SquareCopper,
                    modifier = Modifier.size(20.dp),
                  )
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = "Page Locked · UPI Ref No Not Matched",
                      style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                      color = SquareCopper,
                    )
                    Text(
                      text = "Edit your UPI Ref No above and verify again, or send a support ticket on WhatsApp ($GPAY_NUMBER).",
                      style = MaterialTheme.typography.bodySmall,
                      color = StarlightIvory,
                    )
                  }
                }
                generatedTicket?.let { tkt ->
                  Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = PaymentGreenContainer,
                    border = BorderStroke(1.dp, PaymentGreen),
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Text(
                      text = "Ticket: ${tkt.ticketNumber} · Will be resolved in next 24 hours after confirmation.",
                      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                      color = PaymentGreen,
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                  }
                }
                Button(
                  onClick = { showMismatchPopup = true },
                  colors = ButtonDefaults.buttonColors(
                    containerColor = PaymentGreen,
                    contentColor = Color.White,
                  ),
                  shape = RoundedCornerShape(10.dp),
                  modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("reopen_mismatch_popup_button"),
                ) {
                  Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.size(6.dp))
                  Text("Mismatch Help / WhatsApp $GPAY_NUMBER", style = MaterialTheme.typography.labelLarge)
                }
              }
            }
          } else if (senderInfoSaved && combinedReference.isNotBlank()) {
            Text(
              text = "Attached: $combinedReference · Not matched yet in Master DB records",
              style = MaterialTheme.typography.labelSmall,
              color = PaymentYellowText,
              textAlign = TextAlign.Center,
            )
          }

          // Add Contact Details button — disabled until payment is received and confirmed from 888healthcaresystems@okicici
          Button(
            onClick = {
              onContinueToMasterDb(true, combinedReference, confirmedAtMillis ?: System.currentTimeMillis())
            },
            enabled = false,
            colors = ButtonDefaults.buttonColors(
              disabledContainerColor = IndigoElevated,
              disabledContentColor = StarlightDim,
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 50.dp)
              .testTag("add_contact_details_button"),
          ) {
            Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.size(6.dp))
            Text("Add Contact Details", style = MaterialTheme.typography.titleSmall)
          }

          Text(
            text = "Activates only after payment is received and confirmed from UPI $RECIPIENT_UPI_ID.",
            style = MaterialTheme.typography.labelSmall,
            color = StarlightDim,
            textAlign = TextAlign.Center,
          )

          if (canDismissDialog) {
            TextButton(
              onClick = onDismiss,
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
            ) {
              Text(
                text = if (generatedTicket != null) "Close (Ticket Sent)" else "Cancel",
                color = StarlightMuted,
              )
            }
          } else {
            Text(
              text = "Page locked until correct UPI Ref No is verified or WhatsApp ticket is sent.",
              style = MaterialTheme.typography.labelSmall,
              color = SquareCopper,
              textAlign = TextAlign.Center,
              modifier = Modifier.padding(top = 2.dp),
            )
          }
        } else {
          // Confirmed green state — Add Contact Details is now UNLOCKED
          Text(
            text = buildString {
              append("Match Found · OK! UPI Reference ")
              append(matchedManualRecord?.upiReference ?: senderRefNumber.trim())
              append(" matched the Master DB record from your GPay payment PDF")
              matchedManualRecord?.amountLabel?.takeIf { it.isNotBlank() }?.let {
                append(" (Rs $it)")
              }
              matchedManualRecord?.payerName?.takeIf { it.isNotBlank() }?.let {
                append(" · $it")
              }
              append(". Add Contact Details is now unlocked.")
            },
            style = MaterialTheme.typography.bodyMedium,
            color = StarlightIvory,
            textAlign = TextAlign.Center,
          )

          jointPaymentTicket?.let { jp ->
            val matchedPct = jp.matchPercent
            val pendingPct = (100 - matchedPct).coerceAtLeast(0)
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = PaymentYellowContainer,
              border = BorderStroke(1.4.dp, ChampagneGold),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("gpay_joint_payment_bar_card"),
            ) {
              Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Text(
                  text = "Joint Payment Report (${jp.matchedSlotsCount}/${jp.effectiveRequiredSlots} Packages)",
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                  color = ChampagneGold,
                )
                Text(
                  text = "Package: Rs ${jp.effectiveUnitAmountInr} · Received: Rs ${jp.effectiveTotalAmountInr} (${jp.ticketNumber})",
                  style = MaterialTheme.typography.labelSmall,
                  color = StarlightIvory,
                )
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Text(
                    text = "Matched: $matchedPct% (Rs ${jp.matchedBundleAmountInr})",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = PaymentGreen,
                  )
                  Text(
                    text = "Pending: $pendingPct% (Rs ${jp.pendingBundleAmountInr})",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = SquareCopper,
                  )
                }
                LinearProgressIndicator(
                  progress = { jp.matchProgressFraction },
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(6.dp)),
                  color = PaymentGreen,
                  trackColor = MidnightSurface,
                )
                if (jp.isReconciled) {
                  Text(
                    text = "Reconciled ↔ ${jp.linkedTicketNumbers.joinToString(", ")} · Both Ticket & Joint Payment records updated.",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = PaymentGreen,
                  )
                }
                Text(
                  text = "Saved to Master DB → Joint Payment and your Homepage popup until 100% verified.",
                  style = MaterialTheme.typography.labelSmall,
                  color = StarlightMuted,
                )
              }
            }
          }

          HorizontalDivider(color = CelestialOutlineSubtle)

          Text(
            text = "Verified against manual UPI reference records saved in My Master Database (GPay $GPAY_NUMBER / $RECIPIENT_UPI_ID). Always cross-check credit amounts in your bank account. May God Bless You.",
            style = MaterialTheme.typography.labelSmall,
            color = StarlightDim,
            textAlign = TextAlign.Center,
          )

          Button(
            onClick = {
              onContinueToMasterDb(
                true,
                combinedReference,
                confirmedAtMillis ?: System.currentTimeMillis(),
              )
            },
            colors = ButtonDefaults.buttonColors(
              containerColor = PaymentGreen,
              contentColor = Color.White,
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 52.dp)
              .testTag("add_contact_details_button"),
          ) {
            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.size(8.dp))
            Text("Add Contact Details", style = MaterialTheme.typography.titleSmall)
          }
        }
      }
    }
  }

  if (showMismatchPopup) {
    UpiMismatchSupportDialog(
      initialRefNumber = senderRefNumber,
      initialAmount = selectedPackage.amountInr.toString(),
      packageTitle = selectedPackage.title,
      packageAmountInr = selectedPackage.amountInr,
      clientName = clientName,
      clientPhone = clientPhone,
      clientCategory = clientCategory,
      clientLocationOrBirth = clientLocationOrBirth,
      existingTicket = generatedTicket,
      onRefNumberEdited = { updated ->
        senderRefNumber = updated
        senderInfoSaved = false
        senderInfoError = null
      },
      onTicketGenerated = { ticket ->
        generatedTicket = ticket
      },
      onDismissToEditRef = {
        showMismatchPopup = false
      },
    )
  }

  if (showUpiAppsPopup) {
    UpiPaymentAppsDialog(
      selectedPackage = selectedPackage,
      onDismiss = { showUpiAppsPopup = false },
    )
  }
}

private fun copyToClipboard(context: Context, label: String, value: String) {
  val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
  clipboard.setPrimaryClip(ClipData.newPlainText(label, value))
  Toast.makeText(context, "Copied $label: $value", Toast.LENGTH_SHORT).show()
}
