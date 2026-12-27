package com.example.ui.components

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.astrology.BhavaPredictionItem
import com.example.astrology.DocumentExportHelper
import com.example.astrology.PredictiveFinding
import com.example.astrology.SavedPredictiveReport
import com.example.astrology.VedicRemedyItem
import com.example.astrology.WeakKundliPredictiveReport
import com.example.astrology.WeakKundliReportEngine
import com.example.ui.theme.CelestialOutline
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.IndigoElevated
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.PaymentGreen
import com.example.ui.theme.PaymentGreenContainer
import com.example.ui.theme.SquareCopper
import com.example.ui.theme.StarlightDim
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.TrineTeal

private val ProblemRed = Color(0xFFC62828)
private val ProblemRedBg = Color(0xFFFFEBEE)
private val SupportGreen = Color(0xFF1B8A4E)
private val SupportGreenBg = Color(0xFFE8F5E9)

/**
 * Full 4-part Weak Kundli Predictive Report dialog (Rashi, Nakshatra & KP Sub-Lord):
 * 1. Ascendant, 9 Planets & 12 Bhavas
 * 2. Mahadasha up to Shukshma
 * 3. Varshaphal (Solar Return, Muntha & Mudda Dasha)
 * 4. Transits from Lagna
 * Includes Collective Red vs Green summary, problem checkboxes, Vedic remedies, and
 * Save access for all clients, while Download (Excel / Word / PDF) is restricted to Master DB admin.
 */
@Composable
fun WeakKundliReportDialog(
  report: WeakKundliPredictiveReport,
  groupId: String,
  promoterId: String,
  canSaveReport: Boolean = true,
  canDownloadReport: Boolean = false,
  isAlreadySaved: Boolean,
  onSaveReport: (SavedPredictiveReport) -> Unit,
  onEditBirthData: () -> Unit,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  var activeTab by remember { mutableIntStateOf(0) }
  var tickedProblemIds by remember(report.id) { mutableStateOf<Set<String>>(emptySet()) }
  var savedLocally by remember(report.id, isAlreadySaved) { mutableStateOf(isAlreadySaved) }
  var showExportDialog by remember { mutableStateOf(false) }

  val targetProblemsForRemedies = remember(report.id, tickedProblemIds) {
    val ticked = report.redProblemFindings.filter { it.id in tickedProblemIds }
    if (ticked.isNotEmpty()) ticked else report.redProblemFindings
  }
  val dynamicRemedies = remember(targetProblemsForRemedies) {
    WeakKundliReportEngine.buildRemedies(targetProblemsForRemedies)
  }

  val tabs = listOf(
    "Summary / सारांश",
    "1. Natal/Bhava · लग्न/भाव",
    "2. Dasha · दशा",
    "3. Varshaphal · वर्षफल",
    "4. Transits · गोचर",
  )

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = MidnightSurface,
      border = BorderStroke(1.6.dp, ChampagneGold.copy(alpha = 0.75f)),
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 18.dp)
        .testTag("weak_kundli_report_dialog"),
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
          verticalAlignment = Alignment.Top,
        ) {
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = "Kundli Predictive Report\nकुंडली विश्लेषण रिपोर्ट",
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
              color = StarlightIvory,
            )
            Text(
              text = "${report.clientName} · ${report.birthSummary}",
              style = MaterialTheme.typography.labelSmall,
              color = ChampagneGold,
            )
            Text(
              text = "Rashi · Nakshatra · KP Sub-Lord · ${report.birthAccuracyNote}",
              style = MaterialTheme.typography.labelSmall,
              color = PaymentGreen,
            )
          }
          IconButton(
            onClick = onDismiss,
            modifier = Modifier.testTag("weak_kundli_report_close_button"),
          ) {
            Icon(Icons.Default.Close, contentDescription = "Close predictive report", tint = StarlightMuted)
          }
        }

        // Red vs Green Counter Banner
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Surface(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(12.dp),
            color = ProblemRedBg,
            border = BorderStroke(1.2.dp, ProblemRed),
          ) {
            Column(
              modifier = Modifier.padding(10.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = report.redProblemFindings.size.toString(),
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = ProblemRed,
              )
              Text(
                text = "Problems (Red) / समस्याएँ",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = ProblemRed,
              )
            }
          }
          Surface(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(12.dp),
            color = SupportGreenBg,
            border = BorderStroke(1.2.dp, SupportGreen),
          ) {
            Column(
              modifier = Modifier.padding(10.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = report.greenSupportFindings.size.toString(),
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = SupportGreen,
              )
              Text(
                text = "Supportive (Green) / शुभ",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = SupportGreen,
              )
            }
          }
        }

        // Horizontal Tabs
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          tabs.forEachIndexed { idx, label ->
            val selected = activeTab == idx
            FilterChip(
              selected = selected,
              onClick = { activeTab = idx },
              label = { Text(label, maxLines = 1) },
              colors = FilterChipDefaults.filterChipColors(
                containerColor = IndigoElevated,
                labelColor = StarlightMuted,
                selectedContainerColor = GoldContainer,
                selectedLabelColor = ChampagneGold,
              ),
              modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("weak_kundli_tab_$idx"),
            )
          }
        }

        when (activeTab) {
          0 -> SummaryReportTab(
            report = report,
            tickedIds = tickedProblemIds,
            onToggleTick = { id ->
              tickedProblemIds = if (id in tickedProblemIds) tickedProblemIds - id else tickedProblemIds + id
              savedLocally = false
            },
            remedies = dynamicRemedies,
          )
          1 -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionTitle("1. Ascendant & 9 Planets", "लग्न और 9 ग्रह (राशि, नक्षत्र, सब लॉर्ड)")
            report.natalFindings.forEach { FindingCard(it) }
            Spacer(modifier = Modifier.height(4.dp))
            SectionTitle("12 Bhavas (Houses)", "12 भाव विश्लेषण (राशि, नक्षत्र, सब लॉर्ड)")
            report.bhavaItems.forEach { BhavaCard(it) }
          }
          2 -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionTitle("2. Mahadasha up to Shukshma", "वर्तमान महादशा → अंतर्दशा → सूक्ष्म दशा")
            report.dashaFindings.forEach { FindingCard(it) }
          }
          3 -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionTitle(
              "3. Varshaphal (${report.varshaphalYear}–${report.varshaphalYear + 1})",
              "मुंथा: ${report.munthaSign.vedicName} · ग्रह व मुद्‍दा दशा",
            )
            report.varshaphalFindings.forEach { FindingCard(it) }
          }
          4 -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionTitle("4. Current Transits (Gochar from Lagna)", "लग्न से वर्तमान ग्रह गोचर")
            report.transitFindings.forEach { FindingCard(it) }
          }
        }

        HorizontalDivider(color = CelestialOutline.copy(alpha = 0.5f))

        // View & Save allowed for clients; Download restricted to Master DB
        if (!canDownloadReport) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = ProblemRedBg,
            border = BorderStroke(1.2.dp, ProblemRed),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("weak_kundli_download_locked_notice"),
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(Icons.Default.Lock, contentDescription = "Download locked", tint = ProblemRed, modifier = Modifier.size(18.dp))
              Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                  text = "View & Save Enabled · Download Locked / केवल देखें व सेव करें",
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                  color = ProblemRed,
                )
                Text(
                  text = "You can view and save your clicked Kundli problem report to your record & Master DB. Downloading (Excel / Word / PDF) is restricted to Master DB only.\nआप रिपोर्ट देख और सेव कर सकते हैं; डाउनलोड केवल मास्टर डीबी से उपलब्ध है।",
                  style = MaterialTheme.typography.labelSmall,
                  color = Color(0xFF5C1515),
                )
              }
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedButton(
            onClick = onEditBirthData,
            border = BorderStroke(1.dp, CelestialOutline),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .weight(0.9f)
              .heightIn(min = 48.dp),
          ) {
            Text("Edit Kundli", color = ChampagneGold, style = MaterialTheme.typography.labelMedium, maxLines = 1)
          }
          Button(
            onClick = {
              val saved = WeakKundliReportEngine.buildSavedReportSummary(
                report = report,
                groupId = groupId,
                promoterId = promoterId,
                tickedIds = tickedProblemIds,
              )
              onSaveReport(saved)
              savedLocally = true
              Toast.makeText(
                context,
                "Report saved to your record & Master DB!",
                Toast.LENGTH_SHORT,
              ).show()
            },
            enabled = canSaveReport && !savedLocally,
            colors = ButtonDefaults.buttonColors(
              containerColor = if (savedLocally) SupportGreen else ChampagneGold,
              contentColor = Color.White,
              disabledContainerColor = if (savedLocally) SupportGreen.copy(alpha = 0.7f) else IndigoElevated,
              disabledContentColor = if (savedLocally) Color.White else StarlightDim,
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .weight(1.3f)
              .heightIn(min = 48.dp)
              .testTag("save_weak_kundli_report_button"),
          ) {
            Icon(
              imageVector = if (savedLocally) Icons.Default.BookmarkAdded else Icons.Default.Save,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.size(6.dp))
            Text(
              text = if (savedLocally) "Saved to Record & DB" else "Save Report",
              style = MaterialTheme.typography.labelLarge,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        if (canDownloadReport) {
          Button(
            onClick = { showExportDialog = true },
            colors = ButtonDefaults.buttonColors(
              containerColor = TrineTeal,
              contentColor = Color.White,
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 48.dp)
              .testTag("download_weak_kundli_report_button"),
          ) {
            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.size(6.dp))
            Text(
              text = "Download Report (Excel / Word / PDF)",
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }
  }

  if (canDownloadReport && showExportDialog) {
    val payload = remember(report.id, tickedProblemIds, groupId, promoterId) {
      val saved = WeakKundliReportEngine.buildSavedReportSummary(
        report = report,
        groupId = groupId,
        promoterId = promoterId,
        tickedIds = tickedProblemIds,
      )
      DocumentExportHelper.buildPredictiveReportPayload(saved)
    }
    ExportFormatDialog(
      dialogTitle = "Download Weak Kundli Report",
      payload = payload,
      onDismiss = { showExportDialog = false },
    )
  }
}

@Composable
private fun SummaryReportTab(
  report: WeakKundliPredictiveReport,
  tickedIds: Set<String>,
  onToggleTick: (String) -> Unit,
  remedies: List<VedicRemedyItem>,
) {
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    // Visual Rashi Chakra banner, Donut Balance, 4-Section Bars & 12-Bhava Column Graph
    VisualReportHeroPicture(
      drawableRes = R.drawable.img_rashi_chakra_attached,
      contentDescription = "Vedic Rashi Chakra Celestial Wheel",
      badgeText = "1. KUNDLI VISUAL ANALYSIS",
      title = "Planetary & Bhava Strength Dashboard",
      subtitle = "Rashi, Nakshatra & Sub-Lord balance across Natal, Dasha, Varshaphal & Transits",
      aspectRatio = 16f / 9f,
    )
    val redCount = report.redProblemFindings.size
    val greenCount = report.greenSupportFindings.size
    DonutBalanceChartCard(
      title = "Chart Balance: Weak vs Supportive",
      subtitle = "Collective problem indicators vs green supportive placements",
      segments = listOf(
        ChartSegment("Problems (Red) / दोष", redCount.coerceAtLeast(0).toFloat(), ProblemRed),
        ChartSegment("Supportive (Green) / शुभ", greenCount.coerceAtLeast(1).toFloat(), SupportGreen),
      ),
      centerPrimary = "$greenCount/$redCount",
      centerSecondary = "Green /\nRed",
      cardTestTag = "kundli_balance_donut",
    )
    val sectionBars = listOf(
      EnergyBarItem(
        label = "1. Natal & 12 Bhavas",
        subtitle = "${report.natalFindings.count { !it.isProblem }} supportive · ${report.natalFindings.count { it.isProblem }} weak",
        scorePercent = ratioPercent(report.natalFindings.count { !it.isProblem }, report.natalFindings.size),
        color = Color(0xFFF5A623),
      ),
      EnergyBarItem(
        label = "2. Mahadasha / Shukshma",
        subtitle = "${report.dashaFindings.count { !it.isProblem }} supportive · ${report.dashaFindings.count { it.isProblem }} weak",
        scorePercent = ratioPercent(report.dashaFindings.count { !it.isProblem }, report.dashaFindings.size),
        color = Color(0xFF64B5F6),
      ),
      EnergyBarItem(
        label = "3. Varshaphal (${report.varshaphalYear})",
        subtitle = "${report.varshaphalFindings.count { !it.isProblem }} supportive · ${report.varshaphalFindings.count { it.isProblem }} weak",
        scorePercent = ratioPercent(report.varshaphalFindings.count { !it.isProblem }, report.varshaphalFindings.size),
        color = Color(0xFFEC407A),
      ),
      EnergyBarItem(
        label = "4. Current Transits (Gochar)",
        subtitle = "${report.transitFindings.count { !it.isProblem }} supportive · ${report.transitFindings.count { it.isProblem }} weak",
        scorePercent = ratioPercent(report.transitFindings.count { !it.isProblem }, report.transitFindings.size),
        color = Color(0xFF26A69A),
      ),
    )
    ColorfulEnergyBarsCard(
      title = "4-Section Kundli Energy Bars",
      subtitle = "Higher percentage = stronger supportive alignment in that layer",
      bars = sectionBars,
      cardTestTag = "kundli_section_bars",
    )
    if (report.bhavaItems.isNotEmpty()) {
      val bhavaColors = listOf(Color(0xFF26A69A), Color(0xFF64B5F6), Color(0xFFFFC107), Color(0xFF7E57C2))
      VerticalBarGraphCard(
        title = "12-Bhava House Strength Graph / 12 भाव शक्ति",
        subtitle = "Green/Teal = supportive · Coral/Red = needs Lal Kitab remedy",
        columns = report.bhavaItems.map { b ->
          val base = if (b.isProblem) 34 + (b.houseNumber % 3) * 6 else 74 + ((b.occupants.size * 6 + b.houseNumber) % 20)
          ColumnBarData(
            label = "H${b.houseNumber}",
            valuePercent = base.coerceIn(22, 98),
            color = if (b.isProblem) ProblemRed else bhavaColors[b.houseNumber % bhavaColors.size],
          )
        },
        cardTestTag = "kundli_bhava_graph",
      )
    }

    SectionTitle(
      "Tick Problems Matching Your Life (${tickedIds.size} selected)",
      "अपने जीवन से मेल खाने वाली समस्याओं पर टिक (✓) करें",
    )
    if (report.redProblemFindings.isEmpty()) {
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = SupportGreenBg,
        border = BorderStroke(1.dp, SupportGreen),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = "No major red afflictions detected in this chart snapshot.",
          style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
          color = SupportGreen,
          modifier = Modifier.padding(12.dp),
        )
      }
    } else {
      report.redProblemFindings.forEach { item ->
        val checked = item.id in tickedIds
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = ProblemRedBg,
          border = BorderStroke(if (checked) 2.dp else 1.dp, ProblemRed),
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onToggleTick(item.id) }
            .testTag("problem_tick_item_${item.id}"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.Top,
          ) {
            Checkbox(
              checked = checked,
              onCheckedChange = { onToggleTick(item.id) },
              colors = CheckboxDefaults.colors(
                checkedColor = ProblemRed,
                uncheckedColor = ProblemRed.copy(alpha = 0.7f),
                checkmarkColor = Color.White,
              ),
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text = "${item.section.titleEn.substringBefore(".")}. ${item.title}",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = ProblemRed,
              )
              Text(
                text = item.prediction,
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 17.sp),
                color = Color(0xFF4A1212),
              )
              Text(
                text = item.rashiSubLine,
                fontFamily = JetBrainsMonoFamily,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF7B2424),
              )
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(4.dp))
    SectionTitle(
      "Supportive Factors (${report.greenSupportFindings.size})",
      "सकारात्मक और मजबूत ग्रह स्थिति (हरा रंग)",
    )
    report.greenSupportFindings.forEach { item ->
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = SupportGreenBg,
        border = BorderStroke(1.dp, SupportGreen.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(10.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.Top,
        ) {
          Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SupportGreen, modifier = Modifier.size(18.dp))
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = item.title,
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              color = SupportGreen,
            )
            Text(
              text = item.prediction,
              style = MaterialTheme.typography.bodySmall,
              color = Color(0xFF1B5E20),
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(4.dp))
    SectionTitle(
      if (tickedIds.isNotEmpty()) "Suggested Lal Kitab Remedies (For Ticked Problems)" else "Suggested Lal Kitab Remedies",
      "समस्याओं के अनुसार लाल किताब उपाय",
    )
    remedies.forEach { remedy ->
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = IndigoElevated,
        border = BorderStroke(1.2.dp, ChampagneGold.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(Icons.Default.Spa, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(18.dp))
            Text(
              text = remedy.title,
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              color = ChampagneGold,
              modifier = Modifier.weight(1f),
            )
            Text(
              text = remedy.bestDay,
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = TrineTeal,
            )
          }
          if (remedy.reasonSummary.isNotBlank()) {
            Text(text = remedy.reasonSummary, style = MaterialTheme.typography.labelSmall, color = StarlightMuted)
          }
          Text(
            text = "Key Upay / मुख्य उपाय: ${remedy.mantra}",
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = StarlightIvory,
          )
          Text(
            text = "Lal Kitab Action / लाल किताब विधि: ${remedy.daanAndAction}",
            style = MaterialTheme.typography.bodySmall,
            color = StarlightMuted,
          )
        }
      }
    }
  }
}

@Composable
private fun FindingCard(item: PredictiveFinding) {
  val bg = if (item.isProblem) ProblemRedBg else SupportGreenBg
  val fg = if (item.isProblem) ProblemRed else SupportGreen
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = bg,
    border = BorderStroke(1.2.dp, fg.copy(alpha = 0.75f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(11.dp),
      verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = item.title,
          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
          color = fg,
          modifier = Modifier.weight(1f),
        )
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(fg)
            .padding(horizontal = 6.dp, vertical = 2.dp),
        ) {
          Text(
            text = if (item.isProblem) "PROBLEM" else "SUPPORT",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
          )
        }
      }
      Text(
        text = item.placementLine,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
        color = Color(0xFF333333),
      )
      Text(
        text = item.rashiSubLine,
        fontFamily = JetBrainsMonoFamily,
        style = MaterialTheme.typography.labelSmall,
        color = fg,
      )
      Text(
        text = item.prediction,
        style = MaterialTheme.typography.bodySmall,
        color = Color(0xFF222222),
      )
    }
  }
}

@Composable
private fun BhavaCard(item: BhavaPredictionItem) {
  val bg = if (item.isProblem) ProblemRedBg else SupportGreenBg
  val fg = if (item.isProblem) ProblemRed else SupportGreen
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = bg,
    border = BorderStroke(1.dp, fg.copy(alpha = 0.65f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(10.dp),
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Text(
        text = "Bhava ${item.houseNumber} · ${item.domain}",
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
        color = fg,
      )
      Text(
        text = item.rashiSub.formattedCompact(),
        fontFamily = JetBrainsMonoFamily,
        style = MaterialTheme.typography.labelSmall,
        color = fg,
      )
      if (item.occupants.isNotEmpty()) {
        Text(
          text = "Planets: ${item.occupants.joinToString(", ")}",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
          color = Color(0xFF333333),
        )
      }
      Text(
        text = item.summary,
        style = MaterialTheme.typography.bodySmall,
        color = Color(0xFF222222),
      )
    }
  }
}

@Composable
private fun SectionTitle(en: String, hi: String) {
  Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
    Text(
      text = en,
      style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
      color = ChampagneGold,
    )
    Text(
      text = hi,
      style = MaterialTheme.typography.labelSmall,
      color = StarlightMuted,
    )
  }
}

@Composable
fun AccurateBirthRequiredDialog(
  personName: String,
  accuracyLabel: String,
  onEditBirthData: () -> Unit,
  onDismiss: () -> Unit,
) {
  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = MidnightSurface,
      border = BorderStroke(1.5.dp, SquareCopper),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("accurate_birth_required_dialog"),
    ) {
      Column(
        modifier = Modifier.padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(Icons.Default.WarningAmber, contentDescription = null, tint = SquareCopper, modifier = Modifier.size(24.dp))
          Text(
            text = "Accurate Birth Data Required",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = SquareCopper,
          )
        }
        Text(
          text = "Predictive Rashi, Nakshatra & KP Sub-Lord reports for $personName can ONLY be generated with verified accurate birth date, time & place.\n\nCurrent status: ${accuracyLabel.ifBlank { "Not Verified" }}",
          style = MaterialTheme.typography.bodySmall,
          color = StarlightIvory,
        )
        Text(
          text = "सटीक जन्म तिथि, समय और स्थान (Yes, Accurate) होने पर ही यह रिपोर्ट तैयार की जाएगी।",
          style = MaterialTheme.typography.labelSmall,
          color = StarlightMuted,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedButton(
            onClick = onDismiss,
            border = BorderStroke(1.dp, CelestialOutline),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
          ) {
            Text("Close", color = StarlightMuted)
          }
          Button(
            onClick = onEditBirthData,
            colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Color.White),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.weight(1.2f).heightIn(min = 48.dp),
          ) {
            Text("Update Birth Data")
          }
        }
      }
    }
  }
}

private fun ratioPercent(good: Int, total: Int): Int {
  if (total <= 0) return 50
  return ((good.toFloat() / total.toFloat()) * 100f).toInt().coerceIn(12, 100)
}
