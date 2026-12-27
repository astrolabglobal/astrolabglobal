package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import android.widget.Toast
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.example.astrology.DocumentExportHelper
import com.example.astrology.GiftBonusTicket
import com.example.astrology.GiftBonusTicketStatus
import com.example.astrology.GroupPromoterEngine
import com.example.astrology.GroupPromoterSummary
import com.example.astrology.PromoterRank
import com.example.astrology.ReferralRecordItem
import com.example.astrology.SolutionClockCalculator
import com.example.ui.theme.CelestialOutline
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.IndigoElevated
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.PaymentGreen
import com.example.ui.theme.PaymentGreenContainer
import com.example.ui.theme.PaymentYellowContainer
import com.example.ui.theme.PaymentYellowText
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.TrineTeal

/**
 * Displays a qualified Promoter's referral records, commission slab progress,
 * unique gift coupon bonus details, and mandatory red disclaimer notice.
 */
@Composable
fun ReferralRecordsDialog(
  summary: GroupPromoterSummary,
  clientTickets: List<GiftBonusTicket> = emptyList(),
  onSubmitGiftBonusRequest: (
    clientName: String,
    whatsappNumber: String,
    requestedAmountInr: Int,
    couponCodesSummary: String,
    clientUpiId: String,
    clientNote: String,
  ) -> Unit = { _, _, _, _, _, _ -> },
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  var showExportDialog by remember { mutableStateOf(false) }
  var showBonusRequestDialog by remember { mutableStateOf(false) }
  val rankColor = when (summary.rank) {
    PromoterRank.LIFE_CHANGER -> Color(0xFF6A1B9A)
    PromoterRank.SOCIETY_HELPER -> TrineTeal
    PromoterRank.PROMOTER -> PaymentGreen
    PromoterRank.MEMBER -> ChampagneGold
  }

  val nextTierLabel: String
  val nextTierProgress: Float
  when {
    summary.qualifiedReferredCount < GroupPromoterEngine.SOCIETY_HELPER_THRESHOLD -> {
      nextTierLabel = "${summary.qualifiedReferredCount} / ${GroupPromoterEngine.SOCIETY_HELPER_THRESHOLD} referred packages to reach Society Helper (20%)"
      nextTierProgress = summary.qualifiedReferredCount.toFloat() / GroupPromoterEngine.SOCIETY_HELPER_THRESHOLD.toFloat()
    }
    summary.qualifiedReferredCount < GroupPromoterEngine.LIFE_CHANGER_THRESHOLD -> {
      nextTierLabel = "${summary.qualifiedReferredCount} / ${GroupPromoterEngine.LIFE_CHANGER_THRESHOLD} referred packages to reach Life Changer (30%)"
      nextTierProgress = summary.qualifiedReferredCount.toFloat() / GroupPromoterEngine.LIFE_CHANGER_THRESHOLD.toFloat()
    }
    else -> {
      nextTierLabel = "Highest Rank Achieved: Life Changer (30% Unlimited Gift Coupon Bonus)"
      nextTierProgress = 1f
    }
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = MidnightSurface,
      border = BorderStroke(1.5.dp, rankColor.copy(alpha = 0.7f)),
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 22.dp)
        .testTag("referral_records_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // Header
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
            Icon(
              imageVector = Icons.Default.WorkspacePremium,
              contentDescription = null,
              tint = rankColor,
              modifier = Modifier.size(26.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Your Referral Records",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = StarlightIvory,
              )
              Text(
                text = "आपके रेफरल रिकॉर्ड और गिफ्ट कूपन बोनस",
                style = MaterialTheme.typography.labelSmall,
                color = StarlightMuted,
              )
            }
          }
          IconButton(
            onClick = onDismiss,
            modifier = Modifier.testTag("referral_records_close_button"),
          ) {
            Icon(Icons.Default.Close, contentDescription = "Close referral records", tint = StarlightMuted)
          }
        }

        // Identity & Rank Summary Card
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = PaymentGreenContainer,
          border = BorderStroke(1.dp, PaymentGreen.copy(alpha = 0.6f)),
          modifier = Modifier.fillMaxWidth(),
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
              Column {
                Text(
                  text = "Promoter ID: ${summary.promoterId ?: "Pending"}",
                  fontFamily = JetBrainsMonoFamily,
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                  color = PaymentGreen,
                )
                Text(
                  text = "Group ID: ${summary.groupId}",
                  fontFamily = JetBrainsMonoFamily,
                  style = MaterialTheme.typography.labelSmall,
                  color = Color(0xFF2E5C38),
                )
              }
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = rankColor,
              ) {
                Text(
                  text = "${summary.rank.titleEn} · ${summary.rank.commissionPercent}%",
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                  color = Color.White,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
              }
            }
            Text(
              text = nextTierLabel,
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
              color = Color(0xFF1B5E20),
            )
            LinearProgressIndicator(
              progress = { nextTierProgress.coerceIn(0f, 1f) },
              color = rankColor,
              trackColor = Color.White,
              modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(4.dp)),
            )
          }
        }

        // Totals Row
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          ReferralStatTile(
            label = "Referred (3M/6M/1Y)",
            value = summary.qualifiedReferredCount.toString(),
            accent = ChampagneGold,
            modifier = Modifier.weight(1f),
          )
          ReferralStatTile(
            label = "Active Gift Bonus",
            value = "Rs ${summary.totalBonusEarnedInr}",
            accent = PaymentGreen,
            modifier = Modifier.weight(1f),
          )
          ReferralStatTile(
            label = "Pending Bonus",
            value = "Rs ${summary.pendingBonusInr}",
            accent = PaymentYellowText,
            modifier = Modifier.weight(1f),
          )
        }

        // Actions: Download Commission Report (Excel/Word/PDF) + Get Gift Bonus Request
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedButton(
            onClick = { showExportDialog = true },
            border = BorderStroke(1.2.dp, ChampagneGold.copy(alpha = 0.8f)),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .testTag("download_commission_report_button"),
          ) {
            Icon(Icons.Default.Download, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.size(4.dp))
            Text(
              text = "Download Report",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = ChampagneGold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          Button(
            onClick = { showBonusRequestDialog = true },
            colors = ButtonDefaults.buttonColors(containerColor = PaymentGreen, contentColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .testTag("get_gift_bonus_request_button"),
          ) {
            Icon(Icons.Default.CardGiftcard, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.size(4.dp))
            Text(
              text = "Get Gift Bonus Request",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        // Client's submitted Gift Bonus Tickets
        if (clientTickets.isNotEmpty()) {
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = IndigoElevated,
            border = BorderStroke(1.dp, TrineTeal.copy(alpha = 0.55f)),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("client_gift_bonus_tickets_section"),
          ) {
            Column(
              modifier = Modifier.padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = "Your Gift Bonus Tickets (${clientTickets.size})",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = TrineTeal,
              )
              clientTickets.forEach { tkt ->
                val isResolved = tkt.status == GiftBonusTicketStatus.RESOLVED
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = "${tkt.ticketNumber} · Rs ${tkt.requestedAmountInr}",
                      fontFamily = JetBrainsMonoFamily,
                      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                      color = StarlightIvory,
                    )
                    Text(
                      text = if (isResolved && tkt.paymentUpiRefNo.isNotBlank()) {
                        "Paid · UPI Ref: ${tkt.paymentUpiRefNo}"
                      } else {
                        "Submitted ${SolutionClockCalculator.formatDate(tkt.createdAtMillis)}"
                      },
                      style = MaterialTheme.typography.labelSmall,
                      color = if (isResolved) PaymentGreen else StarlightMuted,
                    )
                  }
                  Box(
                    modifier = Modifier
                      .clip(RoundedCornerShape(8.dp))
                      .background(if (isResolved) PaymentGreenContainer else PaymentYellowContainer)
                      .padding(horizontal = 8.dp, vertical = 3.dp),
                  ) {
                    Text(
                      text = tkt.status.label,
                      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                      color = if (isResolved) PaymentGreen else PaymentYellowText,
                    )
                  }
                }
              }
            }
          }
        }

        // Commission Structure Slabs
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = IndigoElevated,
          border = BorderStroke(1.dp, CelestialOutline),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = "Commission Structure (Gift Coupon Bonus)",
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
              color = ChampagneGold,
            )
            TierRow("1st – 10th Referred Pkg", "Promoter", "10% Gift Coupon")
            HorizontalDivider(color = CelestialOutline.copy(alpha = 0.5f))
            TierRow("11th – 30th Referred Pkg", "Society Helper", "20% Gift Coupon")
            HorizontalDivider(color = CelestialOutline.copy(alpha = 0.5f))
            TierRow("31st+ Referred Pkg (Endless)", "Life Changer", "30% Gift Coupon")
          }
        }

        // Referred Packages List
        Text(
          text = "Referred Packages History (${summary.referredRecords.size})",
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = StarlightIvory,
        )

        if (summary.referredRecords.isEmpty()) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = IndigoElevated,
            border = BorderStroke(1.dp, CelestialOutline),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(16.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = Icons.Default.CardGiftcard,
                contentDescription = null,
                tint = ChampagneGold.copy(alpha = 0.8f),
                modifier = Modifier.size(28.dp),
              )
              Text(
                text = "No referred packages yet",
                style = MaterialTheme.typography.titleSmall,
                color = StarlightIvory,
              )
              Text(
                text = "Share your Promoter ID (${summary.promoterId}) for 3 Months, 6 Months, and 1 Year packages to earn gift coupon bonuses.",
                style = MaterialTheme.typography.bodySmall,
                color = StarlightMuted,
              )
            }
          }
        } else {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            summary.referredRecords.forEach { item ->
              ReferralRecordRowCard(item = item)
            }
          }
        }

        Spacer(modifier = Modifier.height(2.dp))

        // Mandatory Red Disclaimer Notice
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = Color(0xFFFFEBEE),
          border = BorderStroke(1.6.dp, Color(0xFFC62828)),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("referral_disclaimer_red_box"),
        ) {
          Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Default.WarningAmber,
              contentDescription = "Disclaimer",
              tint = Color(0xFFC62828),
              modifier = Modifier.size(20.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(
                text = GroupPromoterEngine.DISCLAIMER_ENGLISH,
                style = MaterialTheme.typography.labelSmall.copy(
                  fontWeight = FontWeight.Bold,
                  lineHeight = 16.sp,
                ),
                color = Color(0xFFB71C1C),
              )
              Text(
                text = GroupPromoterEngine.DISCLAIMER_HINDI,
                style = MaterialTheme.typography.labelSmall.copy(lineHeight = 15.sp),
                color = Color(0xFF7F0000),
              )
            }
          }
        }
      }
    }
  }

  if (showExportDialog) {
    val payload = remember(summary, clientTickets) {
      DocumentExportHelper.buildCommissionReportPayload(summary, clientTickets)
    }
    ExportFormatDialog(
      dialogTitle = "Download Commission Report",
      payload = payload,
      onDismiss = { showExportDialog = false },
    )
  }

  if (showBonusRequestDialog) {
    GiftBonusRequestDialog(
      summary = summary,
      onSubmit = { name, wa, amount, coupons, upi, note ->
        onSubmitGiftBonusRequest(name, wa, amount, coupons, upi, note)
        showBonusRequestDialog = false
        Toast.makeText(context, "Gift Bonus Request ticket sent to Master DB!", Toast.LENGTH_SHORT).show()
      },
      onDismiss = { showBonusRequestDialog = false },
    )
  }
}

@Composable
private fun ReferralStatTile(
  label: String,
  value: String,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(12.dp),
    color = IndigoElevated,
    border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Text(
        text = value,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        color = accent,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = StarlightMuted,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun TierRow(range: String, rank: String, pct: String) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 3.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1.3f)) {
      Text(range, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = StarlightIvory)
      Text(rank, style = MaterialTheme.typography.labelSmall, color = StarlightMuted)
    }
    Text(
      text = pct,
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
      color = PaymentGreen,
    )
  }
}

@Composable
private fun ReferralRecordRowCard(item: ReferralRecordItem) {
  val statusBg = when {
    !item.isSchemeEligible -> Color(0xFFEEEEEE)
    item.isConfirmed -> PaymentGreenContainer
    else -> PaymentYellowContainer
  }
  val statusFg = when {
    !item.isSchemeEligible -> Color(0xFF616161)
    item.isConfirmed -> PaymentGreen
    else -> PaymentYellowText
  }

  Surface(
    shape = RoundedCornerShape(12.dp),
    color = IndigoElevated,
    border = BorderStroke(1.dp, statusFg.copy(alpha = 0.45f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = if (item.referralSequence > 0) "#${item.referralSequence} · ${item.refereeName}" else item.refereeName,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = StarlightIvory,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = "Client ID: ${item.clientId} · ${SolutionClockCalculator.formatDate(item.registeredAtMillis)}",
            style = MaterialTheme.typography.labelSmall,
            color = StarlightMuted,
          )
        }
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(statusBg)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        ) {
          Text(
            text = item.statusLabel,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = statusFg,
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "${item.packageTitle} (Rs ${item.packagePriceInr})",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
          color = ChampagneGold,
          modifier = Modifier.weight(1f),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = if (item.isSchemeEligible) "${item.commissionPercent}% → Rs ${item.bonusAmountInr}" else "Rs 0",
          style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
          color = if (item.isSchemeEligible) PaymentGreen else StarlightMuted,
        )
      }

      if (item.isSchemeEligible) {
        Text(
          text = "Gift Coupon: ${item.giftCouponCode}",
          fontFamily = JetBrainsMonoFamily,
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
          color = TrineTeal,
        )
      }
    }
  }
}
