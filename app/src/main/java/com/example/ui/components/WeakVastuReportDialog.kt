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
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Spa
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
import androidx.compose.runtime.collectAsState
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
import com.example.astrology.DocumentExportHelper
import com.example.astrology.SavedPredictiveReport
import com.example.ui.theme.CelestialOutline
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.IndigoElevated
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.StarlightDim
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.TrineTeal
import com.example.data.SettingsDataStore
import com.example.vastu.FavorableDirectionOption
import com.example.vastu.GateStatus
import com.example.vastu.VASTU_32_ENTRY_GATES
import com.example.vastu.VastuAuditFinding
import com.example.vastu.VastuCheckedItem
import com.example.vastu.VastuItemType
import com.example.vastu.VastuProductCatalogueDefaults
import com.example.vastu.WeakVastuAuditEngine
import com.example.vastu.WeakVastuAuditReport

private val VastuReportRed = Color(0xFFC62828)
private val VastuReportRedBg = Color(0xFFFFEBEE)
private val VastuReportGreen = Color(0xFF1B8A4E)
private val VastuReportGreenBg = Color(0xFFE8F5E9)

/**
 * Full 16-Direction & 32-Entry Vastu Audit Report dialog:
 * - Red vs Green summary with interactive checkboxes for matching problems
 * - Remedies according to Vedic Vastu, MahaVastu, AND Feng Shui
 * - Client can save & view clicked Vastu problem report; Download (Excel/Word/PDF) is restricted to Master DB admin.
 */
@Composable
fun WeakVastuReportDialog(
  report: WeakVastuAuditReport,
  groupId: String,
  promoterId: String,
  canDownloadReport: Boolean = false,
  isAlreadySaved: Boolean,
  onSaveReport: (SavedPredictiveReport) -> Unit,
  onEditChecklist: () -> Unit,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val settingsStore = remember(context) { SettingsDataStore(context.applicationContext) }
  val catalogueItems by settingsStore.vastuProductsCatalogueFlow.collectAsState(
    initial = remember { VastuProductCatalogueDefaults.buildDefaultCatalogue() },
  )
  val requiredProducts = remember(report.id, report.findings, report.recommendedProducts) {
    report.recommendedProducts.ifEmpty { WeakVastuAuditEngine.buildRequiredProductsList(report.findings) }
  }
  val heavyGoodsDefects = remember(report.id, report.findings) {
    report.redProblems.filter { it.type == VastuItemType.HEAVY_GOODS }
  }
  var activeTab by remember { mutableIntStateOf(0) }
  var tickedIds by remember(report.id) { mutableStateOf<Set<String>>(emptySet()) }
  var savedLocally by remember(report.id, isAlreadySaved) { mutableStateOf(isAlreadySaved) }
  var savedFavorableLocally by remember(report.id) { mutableStateOf(false) }
  var showExportDialog by remember { mutableStateOf(false) }
  var exportFavorableOnly by remember { mutableStateOf(false) }
  var compassGuideTarget by remember { mutableStateOf<Pair<VastuAuditFinding, FavorableDirectionOption>?>(null) }

  val targetForRemedies = remember(report.id, tickedIds) {
    val ticked = report.redProblems.filter { it.id in tickedIds }
    if (ticked.isNotEmpty()) ticked else report.redProblems
  }

  val tabs = listOf(
    "Summary / सारांश",
    "16 Directions · 16 दिशा",
    "32 Entry · 32 द्वार",
    "Remedies / उपाय",
    "Favorable Dir. / शुभ दिशा",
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
        .testTag("weak_vastu_report_dialog"),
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
              text = "Vastu 16-Zone & 32-Entry Report\nवास्तु 16-दिशा व 32-द्वार रिपोर्ट",
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
              color = StarlightIvory,
            )
            Text(
              text = "${report.clientName} · ${report.findings.size} items audited · Vedic · MahaVastu · Feng Shui",
              style = MaterialTheme.typography.labelSmall,
              color = ChampagneGold,
            )
          }
          IconButton(
            onClick = onDismiss,
            modifier = Modifier.testTag("weak_vastu_report_close_button"),
          ) {
            Icon(Icons.Default.Close, contentDescription = "Close Vastu report", tint = StarlightMuted)
          }
        }

        // Red vs Green Summary Banner
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Surface(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(12.dp),
            color = VastuReportRedBg,
            border = BorderStroke(1.2.dp, VastuReportRed),
          ) {
            Column(
              modifier = Modifier.padding(10.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = report.redProblems.size.toString(),
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = VastuReportRed,
              )
              Text(
                text = "Defects (Red) / दोष",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = VastuReportRed,
              )
            }
          }
          Surface(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(12.dp),
            color = VastuReportGreenBg,
            border = BorderStroke(1.2.dp, VastuReportGreen),
          ) {
            Column(
              modifier = Modifier.padding(10.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = report.greenSupport.size.toString(),
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = VastuReportGreen,
              )
              Text(
                text = "Balanced (Green) / शुभ",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = VastuReportGreen,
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
            FilterChip(
              selected = activeTab == idx,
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
                .testTag("weak_vastu_tab_$idx"),
            )
          }
        }

        when (activeTab) {
          0 -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            VisualReportHeroPicture(
              drawableRes = R.drawable.img_vastu_shakti_chakra_1797875958735,
              contentDescription = "Vastu 16-Zone Shakti Chakra Diagram",
              badgeText = "2. VASTU 16-ZONE & 32-ENTRY VISUALS",
              title = "Directional Energy & Panchtatva Audit",
              subtitle = "Vedic Vastu, MahaVastu & Feng Shui balance across all audited zones",
              aspectRatio = 16f / 9f,
            )
            DonutBalanceChartCard(
              title = "Zone Balance: Defects vs Balanced",
              subtitle = "${report.findings.size} total items checked on compass",
              segments = listOf(
                ChartSegment("Defects (Red) / दोष", report.redProblems.size.toFloat(), VastuReportRed),
                ChartSegment("Balanced (Green) / शुभ", report.greenSupport.size.toFloat(), VastuReportGreen),
              ),
              centerPrimary = "${ratioPercentVastu(report.greenSupport.size, report.findings.size)}%",
              centerSecondary = "Harmony\nScore",
              cardTestTag = "vastu_balance_donut",
            )
            val eightAxes = listOf(
              "N" to (337.5f..360f to 0f..22.5f),
              "NE" to (22.5f..67.5f to 22.5f..67.5f),
              "E" to (67.5f..112.5f to 67.5f..112.5f),
              "SE" to (112.5f..157.5f to 112.5f..157.5f),
              "S" to (157.5f..202.5f to 157.5f..202.5f),
              "SW" to (202.5f..247.5f to 202.5f..247.5f),
              "W" to (247.5f..292.5f to 247.5f..292.5f),
              "NW" to (292.5f..337.5f to 292.5f..337.5f),
            ).mapIndexed { idx, (label, ranges) ->
              val itemsInDir = report.findings.filter { f ->
                val d = ((f.degree % 360f) + 360f) % 360f
                d in ranges.first || d in ranges.second
              }
              val good = itemsInDir.count { !it.isProblem }
              val bad = itemsInDir.count { it.isProblem }
              val frac = when {
                itemsInDir.isEmpty() -> 0.72f
                bad > good -> 0.30f
                bad == good -> 0.56f
                else -> 0.92f
              }
              val col = listOf(
                Color(0xFF64B5F6), Color(0xFF26A69A), Color(0xFF66BB6A), Color(0xFFE55353),
                Color(0xFFEF5350), Color(0xFFFFC107), Color(0xFF90A4AE), Color(0xFF7E57C2),
              )[idx]
              RadarAxis(label = label, valueFraction = frac, color = col)
            }
            RadarBalanceChartCard(
              title = "8-Direction Energy Radar / दिशात्मक ऊर्जा चक्र",
              subtitle = "Red dips reveal zones needing immediate Vastu balance",
              axes = eightAxes,
              fillColor = TrineTeal,
              cardTestTag = "vastu_direction_radar",
            )
            ColorfulEnergyBarsCard(
              title = "Panchtatva 5-Element Balance / पंचतत्व संतुलन",
              subtitle = "Water, Air, Fire, Earth & Space zones mapped from your defects",
              bars = listOf(
                elementBar("Water (Jal / जल)", report.findings, listOf(315f..360f, 0f..33.75f), Color(0xFF42A5F5)),
                elementBar("Air (Vayu / वायु)", report.findings, listOf(33.75f..112.5f), Color(0xFF66BB6A)),
                elementBar("Fire (Agni / अग्नि)", report.findings, listOf(112.5f..168.75f), Color(0xFFE55353)),
                elementBar("Earth (Prithvi / पृथ्वी)", report.findings, listOf(168.75f..247.5f), Color(0xFFFFC107)),
                elementBar("Space (Akash / आकाश)", report.findings, listOf(247.5f..315f), Color(0xFFB39DDB)),
              ),
              cardTestTag = "vastu_panchtatva_bars",
            )

            VastuSectionTitle(
              "Tick Matching Problems (${tickedIds.size} selected)",
              "अपने घर/ऑफिस से मेल खाने वाले दोषों पर टिक (✓) करें",
            )
            if (report.redProblems.isEmpty()) {
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = VastuReportGreenBg,
                border = BorderStroke(1.dp, VastuReportGreen),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text(
                  text = "All audited items are balanced in auspicious Vastu zones!",
                  style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                  color = VastuReportGreen,
                  modifier = Modifier.padding(12.dp),
                )
              }
            } else {
              report.redProblems.forEach { item ->
                val checked = item.id in tickedIds
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = VastuReportRedBg,
                  border = BorderStroke(if (checked) 2.dp else 1.dp, VastuReportRed),
                  modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable {
                      tickedIds = if (checked) tickedIds - item.id else tickedIds + item.id
                      savedLocally = false
                    }
                    .testTag("vastu_problem_tick_${item.id}"),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.Top,
                  ) {
                    Checkbox(
                      checked = checked,
                      onCheckedChange = {
                        tickedIds = if (checked) tickedIds - item.id else tickedIds + item.id
                        savedLocally = false
                      },
                      colors = CheckboxDefaults.colors(
                        checkedColor = VastuReportRed,
                        uncheckedColor = VastuReportRed.copy(alpha = 0.7f),
                        checkmarkColor = Color.White,
                      ),
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                      Text(
                        text = "${item.itemLabel} · ${item.degree.toInt()}° (${item.zone.code}${item.entryGate?.let { g -> " · ${g.code}" }.orEmpty()})",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = VastuReportRed,
                      )
                      Text(
                        text = item.vedicOutput,
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 17.sp),
                        color = Color(0xFF4A1212),
                      )
                      Text(
                        text = "Accuracy: ${if (item.accuracyIsGreen) "GREEN" else "RED"} · ${item.statusTag}",
                        fontFamily = JetBrainsMonoFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF7B2424),
                      )
                    }
                  }
                }
              }
            }

            if (report.greenSupport.isNotEmpty()) {
              Spacer(modifier = Modifier.height(4.dp))
              VastuSectionTitle(
                "Balanced / Auspicious (${report.greenSupport.size})",
                "सकारात्मक और संतुलित वास्तु स्थिति (हरा रंग)",
              )
              report.greenSupport.forEach { item ->
                Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = VastuReportGreenBg,
                  border = BorderStroke(1.dp, VastuReportGreen.copy(alpha = 0.7f)),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Row(
                    modifier = Modifier.padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top,
                  ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = VastuReportGreen, modifier = Modifier.size(18.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                      Text(
                        text = "${item.itemLabel} · ${item.degree.toInt()}° (${item.zone.code}${item.entryGate?.let { g -> " · ${g.code}" }.orEmpty()})",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = VastuReportGreen,
                      )
                      Text(
                        text = item.vedicOutput,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF1B5E20),
                      )
                    }
                  }
                }
              }
            }

            if (heavyGoodsDefects.isNotEmpty()) {
              Spacer(modifier = Modifier.height(4.dp))
              heavyGoodsDefects.forEach { hg ->
                HeavyGoodsShiftCompassCard(finding = hg)
              }
            }

            Spacer(modifier = Modifier.height(4.dp))
            RequiredVastuProductsListCard(
              products = requiredProducts,
              catalogue = catalogueItems,
            )

            Spacer(modifier = Modifier.height(4.dp))
            VastuSectionTitle(
              if (tickedIds.isNotEmpty()) "Remedies for Ticked Problems" else "Suggested Remedies",
              "वैदिक वास्तु · महावास्तु · फेंग शुई उपाय",
            )
            targetForRemedies.take(6).forEach { f -> VastuRemedyTripleCard(f) }
          }

          1 -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            VastuSectionTitle(
              "16 Directions Analysis (Vedic & MahaVastu)",
              "16 दिशाओं के अनुसार विस्तृत परिणाम",
            )
            report.findings.forEach { f -> VastuFindingCard(f) }
          }

          2 -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            VastuSectionTitle(
              "32 Entry Pada Results",
              "32 मुख्य द्वार पद विश्लेषण (N1–N8, E1–E8, S1–S8, W1–W8)",
            )
            if (report.entryGateFindings.isEmpty()) {
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = IndigoElevated,
                border = BorderStroke(1.dp, CelestialOutline),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text(
                  text = "No entry gate was checked in this audit. Tap 'Edit Items' and add Main Entry or Other Entry Gate to see your exact 32-pada gate result.",
                  style = MaterialTheme.typography.bodySmall,
                  color = StarlightMuted,
                  modifier = Modifier.padding(12.dp),
                )
              }
            } else {
              report.entryGateFindings.forEach { f -> VastuFindingCard(f) }
            }
            val matchedCodes = report.entryGateFindings.mapNotNull { it.entryGate?.code }.toSet()
            Spacer(modifier = Modifier.height(4.dp))
            VastuSectionTitle("Complete 32 Pada Reference", "सभी 32 द्वार संदर्भ सूची")
            VASTU_32_ENTRY_GATES.forEach { g ->
              val isHit = g.code in matchedCodes
              val fg = when (g.status) {
                GateStatus.AUSPICIOUS -> VastuReportGreen
                GateStatus.MIXED -> ChampagneGold
                GateStatus.INAUSPICIOUS -> VastuReportRed
              }
              val bg = when {
                isHit && g.status == GateStatus.AUSPICIOUS -> VastuReportGreenBg
                isHit -> VastuReportRedBg
                else -> IndigoElevated
              }
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = bg,
                border = BorderStroke(if (isHit) 2.dp else 0.8.dp, if (isHit) fg else CelestialOutline.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(modifier = Modifier.padding(9.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                  Text(
                    text = "${if (isHit) "★ YOUR GATE · " else ""}${g.code} ${g.deityEn} (${g.deityHi}) · ${g.status.labelEn}",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = fg,
                  )
                  Text(
                    text = g.consequenceEn,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isHit) Color(0xFF222222) else StarlightMuted,
                  )
                }
              }
            }
          }

          3 -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (heavyGoodsDefects.isNotEmpty()) {
              heavyGoodsDefects.forEach { hg ->
                HeavyGoodsShiftCompassCard(finding = hg)
              }
            }
            RequiredVastuProductsListCard(
              products = requiredProducts,
              catalogue = catalogueItems,
            )
            VastuSectionTitle(
              "Vedic Vastu · MahaVastu · Feng Shui Remedies",
              "टिक की गई समस्याओं के अनुसार तीनों पद्धतियों के उपाय",
            )
            if (targetForRemedies.isEmpty()) {
              Text(
                text = "No defective items require remedies right now. / वर्तमान में कोई बड़ा दोष नहीं मिला।",
                style = MaterialTheme.typography.bodySmall,
                color = VastuReportGreen,
              )
            } else {
              targetForRemedies.forEach { f -> VastuRemedyTripleCard(f) }
            }
          }

          4 -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            VastuSectionTitle(
              "All Items Favorable Directions (Separate Report)",
              "सभी वस्तुओं की शुभ दिशाएँ व कम्पास डिग्री (अलग रिपोर्ट)",
            )
            report.findings.forEach { f ->
              val options = f.favorableOptions.ifEmpty { WeakVastuAuditEngine.favorableOptionsForType(f.type) }
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFFF6FBF8),
                border = BorderStroke(1.2.dp, VastuReportGreen.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(
                  modifier = Modifier.padding(12.dp),
                  verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Text(
                    text = "${f.itemLabel} (${f.type.titleHi}) · Current: ${f.degree.toInt()}° (${f.zone.code})",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = VastuReportGreen,
                  )
                  options.forEachIndexed { idx, opt ->
                    Surface(
                      shape = RoundedCornerShape(10.dp),
                      color = Color.White,
                      border = BorderStroke(1.dp, CelestialOutline),
                      modifier = Modifier.fillMaxWidth(),
                    ) {
                      Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                      ) {
                        Row(
                          modifier = Modifier.fillMaxWidth(),
                          verticalAlignment = Alignment.CenterVertically,
                          horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                          Column(modifier = Modifier.weight(1f)) {
                            Text(
                              text = "${idx + 1}. ${opt.labelEn} / ${opt.labelHi}",
                              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                              color = StarlightIvory,
                            )
                            Text(
                              text = "Compass Range / कम्पास डिग्री: ${opt.degreeRangeText}",
                              fontFamily = JetBrainsMonoFamily,
                              style = MaterialTheme.typography.labelSmall,
                              color = VastuReportGreen,
                            )
                          }
                          OutlinedButton(
                            onClick = { compassGuideTarget = f to opt },
                            border = BorderStroke(1.dp, ChampagneGold),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                              .heightIn(min = 48.dp)
                              .testTag("open_favorable_compass_${f.id}_$idx"),
                          ) {
                            Icon(Icons.Default.Explore, contentDescription = "Open compass for ${opt.labelEn}", tint = ChampagneGold, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("Compass", color = ChampagneGold, style = MaterialTheme.typography.labelSmall)
                          }
                        }
                        Text(text = opt.reasonEn, style = MaterialTheme.typography.labelSmall, color = StarlightIvory)
                        Text(text = opt.reasonHi, style = MaterialTheme.typography.labelSmall, color = StarlightMuted)
                      }
                    }
                  }
                }
              }
            }

            Button(
              onClick = {
                val sepReport = WeakVastuAuditEngine.buildFavorableDirectionsReportSummary(
                  report = report,
                  groupId = groupId,
                  promoterId = promoterId,
                )
                onSaveReport(sepReport)
                savedFavorableLocally = true
                Toast.makeText(
                  context,
                  "Separate Favorable Directions report saved! / शुभ दिशाओं की अलग रिपोर्ट सेव हो गई!",
                  Toast.LENGTH_SHORT,
                ).show()
              },
              enabled = !savedFavorableLocally,
              colors = ButtonDefaults.buttonColors(
                containerColor = if (savedFavorableLocally) VastuReportGreen else ChampagneGold,
                contentColor = Color.White,
                disabledContainerColor = VastuReportGreen.copy(alpha = 0.75f),
                disabledContentColor = Color.White,
              ),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("save_favorable_directions_report_button"),
            ) {
              Icon(
                imageVector = if (savedFavorableLocally) Icons.Default.BookmarkAdded else Icons.Default.Save,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.size(6.dp))
              Text(
                text = if (savedFavorableLocally) {
                  "Favorable Report Saved / शुभ दिशा रिपोर्ट सेव हो गई"
                } else {
                  "Save Separate Favorable Directions Report / अलग सेव करें"
                },
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }

            if (canDownloadReport) {
              Button(
                onClick = {
                  exportFavorableOnly = true
                  showExportDialog = true
                },
                colors = ButtonDefaults.buttonColors(
                  containerColor = TrineTeal,
                  contentColor = Color.White,
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .heightIn(min = 48.dp)
                  .testTag("download_favorable_directions_report_button"),
              ) {
                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.size(6.dp))
                Text(
                  text = "Download Favorable Directions (Excel / Word / PDF)",
                  style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }

        HorizontalDivider(color = CelestialOutline.copy(alpha = 0.5f))

        // Download lock notice for clients
        if (!canDownloadReport) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = VastuReportRedBg,
            border = BorderStroke(1.2.dp, VastuReportRed),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("weak_vastu_download_locked_notice"),
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(Icons.Default.Lock, contentDescription = "Download locked", tint = VastuReportRed, modifier = Modifier.size(18.dp))
              Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                  text = "View & Save Enabled · Download Locked / केवल देखें व सेव करें",
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                  color = VastuReportRed,
                )
                Text(
                  text = "You can view and save your clicked Vastu problem report to your record & Master DB. Downloading (Excel / Word / PDF) is restricted to Master DB only.\nआप रिपोर्ट देख व सेव कर सकते हैं; डाउनलोड केवल मास्टर डीबी से उपलब्ध है।",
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
            onClick = onEditChecklist,
            border = BorderStroke(1.dp, CelestialOutline),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .weight(0.9f)
              .heightIn(min = 48.dp),
          ) {
            Text("Edit Items", color = ChampagneGold, style = MaterialTheme.typography.labelMedium, maxLines = 1)
          }
          Button(
            onClick = {
              val saved = WeakVastuAuditEngine.buildSavedReportSummary(
                report = report,
                groupId = groupId,
                promoterId = promoterId,
                tickedIds = tickedIds,
              )
              onSaveReport(saved)
              savedLocally = true
              Toast.makeText(
                context,
                "Vastu report saved to your record & Master DB!",
                Toast.LENGTH_SHORT,
              ).show()
            },
            enabled = !savedLocally,
            colors = ButtonDefaults.buttonColors(
              containerColor = if (savedLocally) VastuReportGreen else ChampagneGold,
              contentColor = Color.White,
              disabledContainerColor = VastuReportGreen.copy(alpha = 0.75f),
              disabledContentColor = Color.White,
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .weight(1.3f)
              .heightIn(min = 48.dp)
              .testTag("save_weak_vastu_report_button"),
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
            onClick = {
              exportFavorableOnly = false
              showExportDialog = true
            },
            colors = ButtonDefaults.buttonColors(
              containerColor = TrineTeal,
              contentColor = Color.White,
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 48.dp)
              .testTag("download_weak_vastu_report_button"),
          ) {
            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.size(6.dp))
            Text(
              text = "Download Vastu Report (Excel / Word / PDF)",
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }
  }

  compassGuideTarget?.let { (finding, option) ->
    VastuItemCompassDialog(
      item = VastuCheckedItem(
        id = "${finding.id}_guide",
        type = finding.type,
        customLabel = "${finding.itemLabel} → ${option.labelEn} (${option.degreeRangeText})",
        degree = option.centerDegree,
        accuracyIsGreen = true,
        accuracyLabel = "Target: ${option.degreeRangeText}",
      ),
      onDegreeCaptured = { deg, isGreen, _ ->
        Toast.makeText(
          context,
          "${finding.itemLabel}: ${deg.toInt()}° captured (${if (isGreen) "GREEN" else "RED"}) · Target ${option.degreeRangeText}",
          Toast.LENGTH_SHORT,
        ).show()
        compassGuideTarget = null
      },
      onDismiss = { compassGuideTarget = null },
    )
  }

  if (canDownloadReport && showExportDialog) {
    val payload = remember(report.id, tickedIds, groupId, promoterId, exportFavorableOnly) {
      val saved = if (exportFavorableOnly) {
        WeakVastuAuditEngine.buildFavorableDirectionsReportSummary(
          report = report,
          groupId = groupId,
          promoterId = promoterId,
        )
      } else {
        WeakVastuAuditEngine.buildSavedReportSummary(
          report = report,
          groupId = groupId,
          promoterId = promoterId,
          tickedIds = tickedIds,
        )
      }
      DocumentExportHelper.buildPredictiveReportPayload(saved)
    }
    ExportFormatDialog(
      dialogTitle = if (exportFavorableOnly) "Download Favorable Directions Report" else "Download Weak Vastu Report",
      payload = payload,
      onDismiss = { showExportDialog = false },
    )
  }
}

@Composable
private fun VastuFindingCard(item: VastuAuditFinding) {
  val bg = if (item.isProblem) VastuReportRedBg else VastuReportGreenBg
  val fg = if (item.isProblem) VastuReportRed else VastuReportGreen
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
          text = item.itemLabel,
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
            text = if (item.isProblem) "DEFECT" else "BALANCED",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
          )
        }
      }
      Text(
        text = "${item.degree.toInt()}° · ${item.zone.code} (${item.zone.nameEn}) · ${item.zone.elementEn} · Compass: ${if (item.accuracyIsGreen) "GREEN" else "RED"}",
        fontFamily = JetBrainsMonoFamily,
        style = MaterialTheme.typography.labelSmall,
        color = fg,
      )
      Text(
        text = "Vedic: ${item.vedicOutput}",
        style = MaterialTheme.typography.bodySmall,
        color = Color(0xFF222222),
      )
      Text(
        text = "MahaVastu: ${item.mahaVastuOutput}",
        style = MaterialTheme.typography.bodySmall,
        color = Color(0xFF333333),
      )
    }
  }
}

@Composable
private fun VastuRemedyTripleCard(item: VastuAuditFinding) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = IndigoElevated,
    border = BorderStroke(1.2.dp, ChampagneGold.copy(alpha = 0.6f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Icon(Icons.Default.Spa, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(18.dp))
        Text(
          text = "${item.itemLabel} (${item.zone.code}${item.entryGate?.let { g -> " · ${g.code}" }.orEmpty()})",
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = ChampagneGold,
          modifier = Modifier.weight(1f),
        )
        Text(
          text = "${item.degree.toInt()}°",
          fontFamily = JetBrainsMonoFamily,
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
          color = TrineTeal,
        )
      }
      Text(
        text = "Vedic Vastu / वैदिक वास्तु: ${item.remedyVedic}",
        style = MaterialTheme.typography.bodySmall,
        color = StarlightIvory,
      )
      Text(
        text = "MahaVastu / महावास्तु: ${item.remedyMahaVastu}",
        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
        color = Color(0xFF9A5B00),
      )
      Text(
        text = "Feng Shui / फेंग शुई: ${item.remedyFengShui}",
        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
        color = Color(0xFF00695C),
      )
    }
  }
}

@Composable
private fun VastuSectionTitle(en: String, hi: String) {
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

private fun ratioPercentVastu(good: Int, total: Int): Int {
  if (total <= 0) return 75
  return ((good.toFloat() / total.toFloat()) * 100f).toInt().coerceIn(10, 100)
}

private fun elementBar(
  label: String,
  findings: List<VastuAuditFinding>,
  ranges: List<ClosedFloatingPointRange<Float>>,
  color: Color,
): EnergyBarItem {
  val inElem = findings.filter { f ->
    val d = ((f.degree % 360f) + 360f) % 360f
    ranges.any { d in it }
  }
  val bad = inElem.count { it.isProblem }
  val good = inElem.count { !it.isProblem }
  val pct = when {
    inElem.isEmpty() -> 78
    bad == 0 -> 94
    good == 0 -> 32
    else -> (52 + (good - bad) * 14).coerceIn(28, 92)
  }
  return EnergyBarItem(
    label = label,
    subtitle = if (inElem.isEmpty()) "No defects logged" else "$good balanced · $bad defect(s)",
    scorePercent = pct,
    color = color,
  )
}
