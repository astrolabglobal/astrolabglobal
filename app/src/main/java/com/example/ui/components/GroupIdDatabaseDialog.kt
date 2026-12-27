package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.astrology.DocumentExportHelper
import com.example.astrology.GroupPromoterEngine
import com.example.astrology.GroupPromoterSummary
import com.example.astrology.PromoterRank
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
 * Admin Master DB view for all Gmail Group IDs, Promoter qualification counts,
 * assigned Promoter IDs, ranks, referred packages, and gift coupon bonus totals.
 */
@Composable
fun GroupIdDatabaseDialog(
  groupSummaries: List<GroupPromoterSummary>,
  onDismiss: () -> Unit,
) {
  var query by remember { mutableStateOf("") }
  var showExportDialog by remember { mutableStateOf(false) }
  val filtered = remember(groupSummaries, query) {
    val q = query.trim()
    if (q.isEmpty()) groupSummaries
    else groupSummaries.filter { g ->
      g.groupId.contains(q, ignoreCase = true) ||
        g.email.contains(q, ignoreCase = true) ||
        (g.promoterId?.contains(q, ignoreCase = true) == true) ||
        g.rank.titleEn.contains(q, ignoreCase = true)
    }
  }

  val qualifiedCount = groupSummaries.count { it.isQualifiedPromoter }
  val totalBonus = groupSummaries.sumOf { it.totalBonusEarnedInr }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = MidnightSurface,
      border = BorderStroke(1.5.dp, Color(0xFF6A1B9A).copy(alpha = 0.75f)),
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 22.dp)
        .testTag("group_id_database_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp),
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
            Icon(
              imageVector = Icons.Default.Groups,
              contentDescription = null,
              tint = Color(0xFFAB47BC),
              modifier = Modifier.size(26.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Group ID & Promoter DB",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = StarlightIvory,
              )
              Text(
                text = "${groupSummaries.size} Groups · $qualifiedCount Qualified Promoters · Rs $totalBonus Active Bonus",
                style = MaterialTheme.typography.labelSmall,
                color = StarlightMuted,
              )
            }
          }
          IconButton(
            onClick = { showExportDialog = true },
            modifier = Modifier.testTag("export_group_id_db_button"),
          ) {
            Icon(Icons.Default.Download, contentDescription = "Download Group ID & Promoter DB", tint = ChampagneGold)
          }
          IconButton(
            onClick = onDismiss,
            modifier = Modifier.testTag("group_id_db_close_button"),
          ) {
            Icon(Icons.Default.Close, contentDescription = "Close Group ID DB", tint = StarlightMuted)
          }
        }

        OutlinedTextField(
          value = query,
          onValueChange = { query = it },
          placeholder = { Text("Search Group ID, Gmail, Promoter ID or Rank") },
          leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = ChampagneGold) },
          trailingIcon = if (query.isNotBlank()) {
            {
              IconButton(onClick = { query = "" }) {
                Icon(Icons.Default.Close, contentDescription = "Clear search", tint = StarlightMuted)
              }
            }
          } else null,
          singleLine = true,
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = ChampagneGold,
            unfocusedBorderColor = CelestialOutline,
            focusedTextColor = StarlightIvory,
            unfocusedTextColor = StarlightIvory,
            focusedContainerColor = IndigoElevated,
            unfocusedContainerColor = IndigoElevated,
          ),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("group_id_db_search_input"),
        )

        if (filtered.isEmpty()) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = IndigoElevated,
            border = BorderStroke(1.dp, CelestialOutline),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = "No Group IDs match your search.",
              style = MaterialTheme.typography.bodySmall,
              color = StarlightMuted,
              modifier = Modifier.padding(18.dp),
            )
          }
        } else {
          LazyColumn(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(max = 460.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            items(filtered, key = { it.groupId }) { summary ->
              GroupSummaryRowCard(summary = summary)
            }
          }
        }
      }
    }
  }

  if (showExportDialog) {
    val payload = remember(filtered) {
      DocumentExportHelper.buildGroupIdDatabasePayload(filtered)
    }
    ExportFormatDialog(
      dialogTitle = "Export Group ID & Promoter DB",
      payload = payload,
      onDismiss = { showExportDialog = false },
    )
  }
}

@Composable
private fun GroupSummaryRowCard(summary: GroupPromoterSummary) {
  val rankColor = when (summary.rank) {
    PromoterRank.LIFE_CHANGER -> Color(0xFF6A1B9A)
    PromoterRank.SOCIETY_HELPER -> TrineTeal
    PromoterRank.PROMOTER -> PaymentGreen
    PromoterRank.MEMBER -> ChampagneGold
  }

  Surface(
    shape = RoundedCornerShape(14.dp),
    color = if (summary.isQualifiedPromoter) PaymentGreenContainer else IndigoElevated,
    border = BorderStroke(
      1.2.dp,
      if (summary.isQualifiedPromoter) PaymentGreen.copy(alpha = 0.7f) else CelestialOutline,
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
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = summary.groupId,
            fontFamily = JetBrainsMonoFamily,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = if (summary.isQualifiedPromoter) PaymentGreen else ChampagneGold,
          )
          Text(
            text = summary.email.ifBlank { "No Gmail recorded" },
            style = MaterialTheme.typography.labelSmall,
            color = if (summary.isQualifiedPromoter) Color(0xFF2E5C38) else StarlightMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Surface(
          shape = RoundedCornerShape(8.dp),
          color = rankColor,
        ) {
          Text(
            text = if (summary.rank.commissionPercent > 0) {
              "${summary.rank.titleEn} · ${summary.rank.commissionPercent}%"
            } else {
              summary.rank.titleEn
            },
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }
      }

      if (summary.isQualifiedPromoter && summary.promoterId != null) {
        Text(
          text = "Promoter ID: ${summary.promoterId}",
          fontFamily = JetBrainsMonoFamily,
          style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
          color = PaymentGreen,
        )
        Text(
          text = "Group Pkgs: ${summary.purchasedUnderGroupCount} · Repeats: ${summary.repeatHistory.size} · Referred (3M/6M/1Y): ${summary.qualifiedReferredCount} · Active Bonus: Rs ${summary.totalBonusEarnedInr} · Pending: Rs ${summary.pendingBonusInr}",
          style = MaterialTheme.typography.labelSmall,
          color = Color(0xFF1B5E20),
        )
        Text(
          text = when {
            summary.isFamilyDirect3mPlusEligible -> "Status: ACTIVE · Family 3M+ (5 Pkgs) Direct Eligible · No Repeat Cycle Required"
            summary.isFullyQualifiedPromoterWithLink -> "Status: Rank Display ACTIVE · Reference Link ENABLED"
            summary.isRankDisplayVisible -> "Status: Rank Display ACTIVE · Need 5 Group Pkgs for Promoter Link"
            else -> "Status: Backend Tracking Only (Need 1st cycle + 3M+ repeat OR 5× 3M+ Family Pack direct)"
          },
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
          color = if (summary.isFullyQualifiedPromoterWithLink) PaymentGreen else Color(0xFF5D3E2E),
        )
      } else {
        Text(
          text = "Group Packages: ${summary.purchasedUnderGroupCount} / ${GroupPromoterEngine.MIN_PACKAGES_FOR_PROMOTER} to unlock Promoter ID",
          style = MaterialTheme.typography.labelSmall,
          color = StarlightMuted,
        )
        LinearProgressIndicator(
          progress = {
            (summary.purchasedUnderGroupCount.toFloat() / GroupPromoterEngine.MIN_PACKAGES_FOR_PROMOTER.toFloat())
              .coerceIn(0f, 1f)
          },
          color = ChampagneGold,
          trackColor = CelestialOutline.copy(alpha = 0.4f),
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 6.dp)
            .clip(RoundedCornerShape(4.dp)),
        )
      }
    }
  }
}
