package com.example.ui.components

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.astrology.GPAY_NUMBER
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
fun HomepagePendingUpiPopup(
  unverifiedTickets: List<UpiMismatchTicket>,
  isParentMode: Boolean,
  onOpenMasterDb: () -> Unit,
  onDismissForNow: () -> Unit,
) {
  if (unverifiedTickets.isEmpty()) return
  val context = LocalContext.current
  val hasPartial = unverifiedTickets.any { it.status == UpiTicketStatus.PARTIAL_BUNDLE }

  Dialog(
    onDismissRequest = { /* Locked against accidental outside tap / back press */ },
    properties = DialogProperties(
      usePlatformDefaultWidth = false,
      dismissOnBackPress = false,
      dismissOnClickOutside = false,
    ),
  ) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = MidnightSurface,
      border = BorderStroke(2.dp, if (hasPartial) ChampagneGold else SquareCopper),
      shadowElevation = 8.dp,
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 20.dp)
        .testTag("homepage_pending_upi_popup"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 18.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // Alert Header
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Box(
            modifier = Modifier
              .size(46.dp)
              .clip(CircleShape)
              .background(if (hasPartial) GoldContainer else PaymentYellowContainer)
              .border(
                width = 1.6.dp,
                color = if (hasPartial) ChampagneGold else SquareCopper,
                shape = CircleShape,
              ),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Default.WarningAmber,
              contentDescription = null,
              tint = if (hasPartial) ChampagneGold else SquareCopper,
              modifier = Modifier.size(26.dp),
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = when {
                unverifiedTickets.any { it.isJointPayment } && unverifiedTickets.any { !it.isJointPayment } ->
                  "Joint Payment & UPI Pending (${unverifiedTickets.size})"
                unverifiedTickets.any { it.isJointPayment } ->
                  "Joint Payment Report (${unverifiedTickets.size})"
                else ->
                  "UPI Ref No Not Matched (${unverifiedTickets.size})"
              },
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = SquareCopper,
            )
            Text(
              text = if (unverifiedTickets.any { it.isJointPayment }) {
                "संयुक्त भुगतान रिपोर्ट / UPI सत्यापन लंबित है"
              } else {
                "UPI रेफ़रेंस नंबर सत्यापन लंबित है"
              },
              style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
              color = PaymentYellowText,
            )
          }
        }

        // Scrollable list of unverified tickets (stays active until 100% verified from Master DB)
        LazyColumn(
          modifier = Modifier
            .fillMaxWidth()
            .weight(1f, fill = false),
          verticalArrangement = Arrangement.spacedBy(10.dp),
          contentPadding = PaddingValues(vertical = 2.dp),
        ) {
          items(unverifiedTickets, key = { it.ticketNumber }) { ticket ->
            val serialStr = String.format(Locale.US, "%03d", ticket.serialNumber)
            val isBundle = ticket.isJointPayment
            val totalSlots = ticket.effectiveRequiredSlots
            val totalAmt = ticket.effectiveTotalAmountInr
            val unitAmt = ticket.effectiveUnitAmountInr
            val matchedPct = ticket.matchPercent
            val pendingPct = (100 - matchedPct).coerceAtLeast(0)
            val matchedAmt = ticket.matchedBundleAmountInr
            val pendingAmt = ticket.pendingBundleAmountInr

            Surface(
              shape = RoundedCornerShape(16.dp),
              color = IndigoElevated,
              border = BorderStroke(
                width = 1.4.dp,
                color = if (isBundle) ChampagneGold else PaymentYellow,
              ),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("homepage_pending_ticket_${ticket.serialNumber}"),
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
                  Text(
                    text = "${ticket.ticketNumber} · #$serialStr",
                    fontFamily = JetBrainsMonoFamily,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = StarlightIvory,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                  )
                  Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isBundle) GoldContainer else PaymentYellowContainer,
                    border = BorderStroke(1.dp, if (isBundle) ChampagneGold else PaymentYellow),
                  ) {
                    Text(
                      text = if (isBundle) {
                        "${ticket.matchedSlotsCount}/$totalSlots MATCHED"
                      } else {
                        "NOT MATCHED"
                      },
                      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                      color = if (isBundle) ChampagneGold else PaymentYellowText,
                      modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    )
                  }
                }

                Text(
                  text = buildString {
                    append("UPI Ref: ${ticket.upiRefNumber}")
                    if (ticket.clientName.isNotBlank()) append(" · ${ticket.clientName}")
                  },
                  fontFamily = JetBrainsMonoFamily,
                  style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                  color = StarlightIvory,
                )

                if (ticket.isReconciled) {
                  Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = TrineTealContainer,
                    border = BorderStroke(1.dp, TrineTeal),
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                      Icon(
                        imageVector = Icons.Default.Sync,
                        contentDescription = null,
                        tint = TrineTeal,
                        modifier = Modifier.size(14.dp),
                      )
                      Text(
                        text = "Reconciled ↔ ${ticket.linkedTicketNumbers.joinToString(", ")}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = TrineTeal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }
                  }
                }

                if (isBundle) {
                  Text(
                    text = "Package: Rs $unitAmt · Received Amount: Rs $totalAmt",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = ChampagneGold,
                  )
                  // Progress Bar for Joint Payment (e.g. Rs 100 pack vs Rs 500 received)
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                  ) {
                    Text(
                      text = "Verified: $matchedPct% (Rs $matchedAmt / Rs $totalAmt)",
                      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                      color = PaymentGreen,
                    )
                    Text(
                      text = "Pending: $pendingPct% (Rs $pendingAmt)",
                      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                      color = SquareCopper,
                    )
                  }
                  LinearProgressIndicator(
                    progress = { ticket.matchProgressFraction },
                    modifier = Modifier
                      .fillMaxWidth()
                      .height(10.dp)
                      .clip(RoundedCornerShape(6.dp)),
                    color = PaymentGreen,
                    trackColor = PaymentYellowContainer,
                  )
                  // Visual slots (up to 5 per row)
                  (0 until totalSlots).toList().chunked(5).forEach { rowIndices ->
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                      rowIndices.forEach { slotIdx ->
                        val isDone = slotIdx < ticket.matchedSlotsCount
                        val cat = ticket.slotAssignments.getOrNull(slotIdx).orEmpty()
                        Surface(
                          shape = RoundedCornerShape(7.dp),
                          color = if (isDone) PaymentGreenContainer else PaymentYellowContainer,
                          border = BorderStroke(1.dp, if (isDone) PaymentGreen else PaymentYellow),
                          modifier = Modifier.weight(1f),
                        ) {
                          Column(
                            modifier = Modifier.padding(vertical = 4.dp, horizontal = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                          ) {
                            Text(
                              text = if (isDone) "✓ #${slotIdx + 1}" else "#${slotIdx + 1}",
                              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                              color = if (isDone) PaymentGreen else PaymentYellowText,
                            )
                            Text(
                              text = if (isDone && cat.isNotBlank()) cat else "₹$unitAmt",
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
                  Text(
                    text = "${ticket.matchedSlotsCount} of $totalSlots packages (Rs $matchedAmt) verified. Remaining Rs $pendingAmt must be verified from Master DB.",
                    style = MaterialTheme.typography.labelSmall,
                    color = StarlightMuted,
                  )
                } else {
                  Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = PaymentYellowContainer,
                    border = BorderStroke(1.dp, PaymentYellow.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Column(
                      modifier = Modifier.padding(10.dp),
                      verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                      Text(
                        text = "Amount: Rs ${ticket.amountLabel} · Package: ${ticket.packageTitle}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = StarlightIvory,
                      )
                      Text(
                        text = "Your UPI Ref No. is not yet updated in our records or you are filling wrong UPI Ref No. Please check and fill correct Ref No.",
                        style = MaterialTheme.typography.bodySmall,
                        color = StarlightIvory,
                      )
                      Text(
                        text = "आपका UPI रेफ़रेंस नंबर अभी हमारे रिकॉर्ड में अपडेट नहीं हुआ है या आप गलत UPI रेफ़रेंस नंबर भर रहे हैं। कृपया जाँच करें।",
                        style = MaterialTheme.typography.labelSmall,
                        color = PaymentYellowText,
                      )
                    }
                  }
                }
              }
            }
          }
        }

        HorizontalDivider(color = CelestialOutlineSubtle)

        // Bilingual persistence notice
        Text(
          text = "This popup stays active on the Homepage every time you open the app until the total amount is verified (100%) from My Master Database.\nजब तक मास्टर डेटाबेस से पूरी राशि सत्यापित नहीं हो जाती, यह पॉपअप हर बार ऐप खोलने पर दिखाई देता रहेगा।",
          style = MaterialTheme.typography.labelSmall,
          color = StarlightDim,
          textAlign = TextAlign.Center,
          modifier = Modifier.fillMaxWidth(),
        )

        // Action Buttons
        if (isParentMode) {
          Button(
            onClick = onOpenMasterDb,
            colors = ButtonDefaults.buttonColors(
              containerColor = ChampagneGold,
              contentColor = Color.White,
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 48.dp)
              .testTag("homepage_open_master_db_tickets_btn"),
          ) {
            Icon(Icons.Default.ConfirmationNumber, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Verify in Master DB · Tickets Pending",
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedButton(
            onClick = {
              val primary = unverifiedTickets.first()
              val msg = buildString {
                appendLine("Namaste, follow-up for pending UPI verification:")
                appendLine("Ticket: ${primary.ticketNumber}")
                appendLine("UPI Ref No: ${primary.upiRefNumber}")
                if (primary.isReconciled) {
                  appendLine("Reconciled with: ${primary.linkedTicketNumbers.joinToString(", ")}")
                }
                if (primary.isJointPayment) {
                  append("Amount: Rs ${primary.effectiveTotalAmountInr} (Verified ${primary.matchedSlotsCount}/${primary.effectiveRequiredSlots} = Rs ${primary.matchedBundleAmountInr}, Pending Rs ${primary.pendingBundleAmountInr})")
                } else {
                  append("Amount: Rs ${primary.amountLabel} (Verification pending)")
                }
              }
              launchWhatsApp(context, "91$GPAY_NUMBER", msg)
            },
            border = BorderStroke(1.2.dp, PaymentGreen),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .testTag("homepage_pending_whatsapp_btn"),
          ) {
            Icon(Icons.Default.Chat, contentDescription = null, tint = PaymentGreen, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("WhatsApp", color = PaymentGreen, style = MaterialTheme.typography.labelLarge)
          }

          Button(
            onClick = onDismissForNow,
            colors = ButtonDefaults.buttonColors(
              containerColor = SquareCopper,
              contentColor = Color.White,
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .testTag("homepage_upi_pending_continue_btn"),
          ) {
            Text(
              text = "OK, Continue",
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            )
          }
        }
      }
    }
  }
}
