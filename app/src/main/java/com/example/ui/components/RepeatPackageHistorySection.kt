package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.astrology.RepeatPackageRecord
import com.example.astrology.SolutionClockCalculator
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.CelestialOutline
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.IndigoElevated
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.PaymentGreen
import com.example.ui.theme.PaymentGreenContainer
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.TrineTeal

/**
 * Bottom-of-Home-Page section displaying a client's repeated packages from the same
 * Kundli or Vastu record (also synced & visible in Master DB).
 */
@Composable
fun RepeatPackageHistorySection(
  repeatHistory: List<RepeatPackageRecord>,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier
      .fillMaxWidth()
      .testTag("home_repeat_package_history_section"),
    shape = RoundedCornerShape(20.dp),
    color = MidnightSurface,
    border = BorderStroke(1.2.dp, AntiqueBrass.copy(alpha = 0.6f)),
    shadowElevation = 2.dp,
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Default.History,
          contentDescription = null,
          tint = ChampagneGold,
          modifier = Modifier.size(22.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Repeat Package History (Same Record)",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = StarlightIvory,
          )
          Text(
            text = "उसी रिकॉर्ड से दोहराए गए पैकेज का इतिहास (मास्टर डेटाबेस में भी दर्ज)",
            style = MaterialTheme.typography.labelSmall,
            color = StarlightMuted,
          )
        }
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = if (repeatHistory.isNotEmpty()) PaymentGreenContainer else IndigoElevated,
        ) {
          Text(
            text = "${repeatHistory.size}",
            fontFamily = JetBrainsMonoFamily,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = if (repeatHistory.isNotEmpty()) PaymentGreen else StarlightMuted,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }

      if (repeatHistory.isEmpty()) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = IndigoElevated,
          border = BorderStroke(1.dp, CelestialOutline),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "No repeat packages yet. When you complete your first package duration cycle and repeat a 3 Months / 6 Months / 1 Year package from the same Kundli or Vastu record, your repeat history, rank display, and testimony will appear here.",
            style = MaterialTheme.typography.bodySmall,
            color = StarlightMuted,
            modifier = Modifier.padding(12.dp),
          )
        }
      } else {
        repeatHistory.forEach { item ->
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = IndigoElevated,
            border = BorderStroke(
              width = 1.dp,
              color = if (item.isSchemeEligible3mPlus) PaymentGreen.copy(alpha = 0.65f) else CelestialOutline,
            ),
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
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                  modifier = Modifier.weight(1f),
                ) {
                  Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (item.isVastu) TrineTeal else ChampagneGold,
                  ) {
                    Text(
                      text = if (item.isVastu) "VASTU" else "KUNDLI",
                      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                      color = Color.White,
                      modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                  }
                  Text(
                    text = item.recordLabel,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = StarlightIvory,
                  )
                }
                Surface(
                  shape = RoundedCornerShape(8.dp),
                  color = PaymentGreenContainer,
                ) {
                  Text(
                    text = "Cycle #${item.repeatCycle}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = PaymentGreen,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                  )
                }
              }

              Text(
                text = "${item.entry.packageTitle} · ${item.entry.priceLabel} · ${SolutionClockCalculator.formatDate(item.entry.registeredAtMillis)}",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = ChampagneGold,
              )
              Text(
                text = "Previous: ${item.previousPackageTitle}",
                style = MaterialTheme.typography.labelSmall,
                color = StarlightMuted,
              )

              if (item.referrerId.isNotBlank()) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Icon(
                    imageVector = Icons.Default.Verified,
                    contentDescription = null,
                    tint = TrineTeal,
                    modifier = Modifier.size(14.dp),
                  )
                  val refDisplay = if (item.referrerName.isNotBlank()) {
                    "Referrer: ${item.referrerName} (${item.referrerId})"
                  } else {
                    "Referrer: ${item.referrerId}"
                  }
                  Text(
                    text = refDisplay,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = TrineTeal,
                  )
                }
              }

              if (item.testimony.isNotBlank()) {
                HorizontalDivider(color = CelestialOutline.copy(alpha = 0.5f))
                Row(
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                  verticalAlignment = Alignment.Top,
                ) {
                  Icon(
                    imageVector = Icons.Default.FormatQuote,
                    contentDescription = null,
                    tint = PaymentGreen,
                    modifier = Modifier.size(16.dp),
                  )
                  Text(
                    text = item.testimony,
                    style = MaterialTheme.typography.bodySmall,
                    color = StarlightIvory,
                    modifier = Modifier.weight(1f),
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}
