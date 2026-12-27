package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import com.example.astrology.AdvancedKundliEngine
import com.example.astrology.AdvancedKundliPdfGenerator
import com.example.astrology.AdvancedKundliReport
import com.example.astrology.BirthChartMeta
import com.example.astrology.DocumentExportHelper
import com.example.astrology.SavedPredictiveReport
import com.example.astrology.SolutionClockCalculator
import com.example.data.WaitingListEntity
import com.example.ui.theme.CelestialOutline
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.IndigoElevated
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.PaymentGreen
import com.example.ui.theme.SquareCopper
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.TrineTeal

/**
 * Displays saved Weak Kundli, Weak Vastu, Palmistry & Numerology reports in Master DB or client record,
 * including client-ticked problems, suggested remedies, WhatsApp PDF sharing, and Advanced Kundli Report.
 * Download (Excel / Word / PDF) is enabled only when [allowDownload] is true (Master DB admin).
 */
@Composable
fun MasterDbPredictiveReportsDialog(
  reports: List<SavedPredictiveReport>,
  savedCharts: List<BirthChartMeta> = emptyList(),
  waitingListEntries: List<WaitingListEntity> = emptyList(),
  allowDownload: Boolean = true,
  isPackageDurationFinished: Boolean = false,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  var exportTarget by remember { mutableStateOf<SavedPredictiveReport?>(null) }
  var expandedReportIds by remember { mutableStateOf<Set<String>>(emptySet()) }
  var showDurationFinishedPopup by remember { mutableStateOf(false) }
  var advancedReportTarget by remember { mutableStateOf<Pair<AdvancedKundliReport, String>?>(null) }

  fun resolveChartForReport(r: SavedPredictiveReport): BirthChartMeta? {
    if (r.chartId > 0L) {
      savedCharts.firstOrNull { it.id == r.chartId }?.let { return it }
    }
    return savedCharts.firstOrNull {
      !it.isCurrentSky && it.name.equals(r.clientName, ignoreCase = true)
    } ?: savedCharts.firstOrNull { !it.isCurrentSky }
  }

  fun resolveWhatsappForReport(r: SavedPredictiveReport): String {
    val byChart = if (r.chartId > 0L) {
      waitingListEntries.firstOrNull { it.chartId == r.chartId }
    } else null
    val match = byChart ?: waitingListEntries.firstOrNull {
      it.personName.equals(r.clientName, ignoreCase = true)
    }
    return match?.whatsappNumber?.ifBlank { match.phoneNumber }.orEmpty()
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
        .testTag("master_db_predictive_reports_dialog"),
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
            Icon(Icons.Default.Insights, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(24.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Saved Kundli & Vastu Reports (${reports.size})",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = StarlightIvory,
              )
              Text(
                text = "ग्राहक द्वारा सेव की गई कुंडली व वास्तु विश्लेषण रिपोर्ट",
                style = MaterialTheme.typography.labelSmall,
                color = StarlightMuted,
              )
            }
          }
          IconButton(onClick = onDismiss) {
            Icon(Icons.Default.Close, contentDescription = "Close saved reports", tint = StarlightMuted)
          }
        }

        if (reports.isEmpty()) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = IndigoElevated,
            border = BorderStroke(1.dp, CelestialOutline),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = if (allowDownload) {
                "No saved reports yet. When a client saves a Kundli or Vastu problem report, it appears here with download options."
              } else {
                "No saved reports yet. Tap \"Click here to check\" under 1. Your Weak Kundli or 2. Your Weak Vastu to generate, view, and save your report."
              },
              style = MaterialTheme.typography.bodySmall,
              color = StarlightMuted,
              modifier = Modifier.padding(16.dp),
            )
          }
        } else {
          reports.forEach { r ->
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = IndigoElevated,
              border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f)),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                val isVastu = r.birthSummary.startsWith("VASTU", ignoreCase = true)
                val isPalmistry = r.birthSummary.startsWith("PALMISTRY", ignoreCase = true)
                val isNumerology = r.birthSummary.startsWith("NUMEROLOGY", ignoreCase = true)
                val isKundli = !isVastu && !isPalmistry && !isNumerology
                val badgeLabel = when {
                  isVastu -> "VASTU"
                  isPalmistry -> "PALMISTRY"
                  isNumerology -> "NUMEROLOGY"
                  else -> "KUNDLI"
                }
                val badgeColor = when {
                  isVastu -> PaymentGreen
                  isPalmistry -> Color(0xFF6A1B9A)
                  isNumerology -> Color(0xFF00796B)
                  else -> ChampagneGold
                }
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = r.clientName,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = StarlightIvory,
                    modifier = Modifier.weight(1f),
                  )
                  Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = badgeColor,
                  ) {
                    Text(
                      text = badgeLabel,
                      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                      color = Color.White,
                      modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                    )
                  }
                }
                Text(
                  text = "Group: ${r.groupId} · Promoter: ${r.promoterId.ifBlank { "N/A" }}",
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                  color = TrineTeal,
                )
                Text(
                  text = "${r.birthSummary} · Saved ${SolutionClockCalculator.formatDateTime(r.savedAtMillis)}",
                  style = MaterialTheme.typography.labelSmall,
                  color = StarlightMuted,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                  Text(
                    text = "Red Problems: ${r.redProblemsCount}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = SquareCopper,
                  )
                  Text(
                    text = "Green Support: ${r.greenSupportCount}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = PaymentGreen,
                  )
                }
                if (r.tickedProblemTitles.isNotEmpty()) {
                  HorizontalDivider(color = CelestialOutline.copy(alpha = 0.4f))
                  Text(
                    text = "Client-Ticked Problems (${r.tickedProblemTitles.size}):",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = ChampagneGold,
                  )
                  r.tickedProblemTitles.take(6).forEach { title ->
                    Text(
                      text = "✓ $title",
                      style = MaterialTheme.typography.labelSmall,
                      color = Color(0xFFFFAB91),
                    )
                  }
                }
                if (r.remediesSummary.isNotEmpty()) {
                  Text(
                    text = "Suggested Remedies:",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = PaymentGreen,
                  )
                  r.remediesSummary.take(4).forEach { rem ->
                    Text(
                      text = "• $rem",
                      style = MaterialTheme.typography.labelSmall,
                      color = StarlightMuted,
                    )
                  }
                }
                if (r.fullSummaryText.isNotBlank()) {
                  val isExpanded = r.id in expandedReportIds
                  OutlinedButton(
                    onClick = {
                      if (isPackageDurationFinished) {
                        showDurationFinishedPopup = true
                      } else {
                        expandedReportIds = if (isExpanded) expandedReportIds - r.id else expandedReportIds + r.id
                      }
                    },
                    border = BorderStroke(1.dp, if (isPackageDurationFinished) SquareCopper else TrineTeal.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier
                      .fillMaxWidth()
                      .heightIn(min = 48.dp)
                      .testTag("toggle_summary_predictive_report_${r.id}"),
                  ) {
                    Icon(
                      imageVector = when {
                        isPackageDurationFinished -> Icons.Default.Lock
                        isExpanded -> Icons.Default.ExpandLess
                        else -> Icons.Default.ExpandMore
                      },
                      contentDescription = null,
                      tint = if (isPackageDurationFinished) SquareCopper else TrineTeal,
                      modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.size(4.dp))
                    Text(
                      text = when {
                        isPackageDurationFinished -> "View Report (Package Duration Finished)"
                        isExpanded -> "Hide Full Report Summary"
                        else -> "View Full Report Summary"
                      },
                      style = MaterialTheme.typography.labelSmall,
                      color = if (isPackageDurationFinished) SquareCopper else TrineTeal,
                    )
                  }
                  if (isExpanded && !isPackageDurationFinished) {
                    Surface(
                      shape = RoundedCornerShape(10.dp),
                      color = MidnightSurface,
                      border = BorderStroke(1.dp, CelestialOutline.copy(alpha = 0.6f)),
                      modifier = Modifier.fillMaxWidth(),
                    ) {
                      Text(
                        text = r.fullSummaryText,
                        style = MaterialTheme.typography.bodySmall,
                        color = StarlightIvory,
                        modifier = Modifier.padding(10.dp),
                      )
                    }
                  }
                }
                if (allowDownload) {
                  if (isKundli) {
                    val targetChart = resolveChartForReport(r)
                    if (targetChart != null) {
                      Button(
                        onClick = {
                          val adv = AdvancedKundliEngine.generateReport(targetChart)
                          advancedReportTarget = adv to resolveWhatsappForReport(r)
                        },
                        colors = ButtonDefaults.buttonColors(
                          containerColor = Color(0xFF4A148C),
                          contentColor = Color.White,
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier
                          .fillMaxWidth()
                          .heightIn(min = 48.dp)
                          .testTag("open_advanced_kundli_report_${r.id}"),
                      ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.size(5.dp))
                        Text(
                          "Advanced Kundli Report (10Y KP · Shadbala · Lal Kitab)",
                          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                          maxLines = 1,
                        )
                      }
                    }
                  }
                  Button(
                    onClick = {
                      val waPhone = resolveWhatsappForReport(r)
                      val res = DocumentExportHelper.sharePdfOnWhatsApp(
                        context = context,
                        payload = DocumentExportHelper.buildPredictiveReportPayload(r),
                        whatsappPhone = waPhone,
                        messageText = "Namaste ${r.clientName}, please find your $badgeLabel report PDF attached from Astrolab△E. May God Bless You.",
                      )
                      if (res.isFailure) {
                        Toast.makeText(context, "Could not share PDF: ${res.exceptionOrNull()?.message}", Toast.LENGTH_SHORT).show()
                      }
                    },
                    colors = ButtonDefaults.buttonColors(
                      containerColor = PaymentGreen,
                      contentColor = Color.White,
                    ),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier
                      .fillMaxWidth()
                      .heightIn(min = 48.dp)
                      .testTag("send_whatsapp_pdf_${r.id}"),
                  ) {
                    Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.size(5.dp))
                    Text("Send by WhatsApp as PDF", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                  }
                  OutlinedButton(
                    onClick = { exportTarget = r },
                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier
                      .fillMaxWidth()
                      .heightIn(min = 48.dp)
                      .testTag("export_predictive_report_${r.id}"),
                  ) {
                    Icon(Icons.Default.Download, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.size(4.dp))
                    Text("Download (Excel / Word / PDF)", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                  }
                } else {
                  Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MidnightSurface,
                    border = BorderStroke(1.dp, CelestialOutline.copy(alpha = 0.5f)),
                    modifier = Modifier
                      .fillMaxWidth()
                      .testTag("download_locked_predictive_report_${r.id}"),
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      Icon(Icons.Default.Lock, contentDescription = "Download locked", tint = StarlightMuted, modifier = Modifier.size(16.dp))
                      Text(
                        text = "Download Locked · View & Save Only",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = StarlightMuted,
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
  }

  if (allowDownload) {
    exportTarget?.let { target ->
      val payload = remember(target) {
        DocumentExportHelper.buildPredictiveReportPayload(target)
      }
      ExportFormatDialog(
        dialogTitle = "Export Report · ${target.clientName}",
        payload = payload,
        onDismiss = { exportTarget = null },
      )
    }
  }

  if (showDurationFinishedPopup) {
    PackageDurationFinishedDialog(
      featureLabel = "Kundli / Vastu generated reports",
      onDismiss = { showDurationFinishedPopup = false },
    )
  }

  advancedReportTarget?.let { (advReport, waPhone) ->
    AdvancedKundliReportDialog(
      report = advReport,
      whatsappPhone = waPhone,
      onDismiss = { advancedReportTarget = null },
    )
  }
}
