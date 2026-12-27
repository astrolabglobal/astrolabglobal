package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.astrology.ExportPayload
import com.example.astrology.SolutionClockCalculator
import com.example.numerology.BirthGender
import com.example.numerology.BusinessFocus
import com.example.numerology.MobileNumberEvaluation
import com.example.numerology.NameEvaluation
import com.example.numerology.NumerologyEngine
import com.example.numerology.NumerologyReport
import com.example.ui.components.ChartSegment
import com.example.ui.components.ColorfulEnergyBarsCard
import com.example.ui.components.ColumnBarData
import com.example.ui.components.DonutBalanceChartCard
import com.example.ui.components.EnergyBarItem
import com.example.ui.components.ExportFormatDialog
import com.example.ui.components.RadarAxis
import com.example.ui.components.RadarBalanceChartCard
import com.example.ui.components.VerticalBarGraphCard
import com.example.ui.components.VisualReportHeroPicture
import com.example.ui.theme.CelestialOutline
import com.example.ui.theme.CelestialOutlineSubtle
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.IndigoElevated
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.PaymentGreen
import com.example.ui.theme.SquareCopper
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.TrineTeal

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NumerologyScreen(
  isAdminMode: Boolean,
  initialName: String = "",
  initialDay: Int = 19,
  initialMonth: Int = 8,
  initialYear: Int = 1984,
  onSaveReport: ((com.example.astrology.SavedPredictiveReport) -> Unit)? = null,
  groupId: String = "MASTER-DB",
  promoterId: String = "",
  onBackHome: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(enabled = true) { onBackHome() }
  val context = LocalContext.current

  var fullName by remember { mutableStateOf(initialName.ifBlank { "Bhuvnesh Gupta" }) }
  var businessName by remember { mutableStateOf("Astrolab Ventures") }
  var businessFocus by remember { mutableStateOf(BusinessFocus.GENERAL) }
  var dayText by remember { mutableStateOf(initialDay.toString()) }
  var monthText by remember { mutableStateOf(initialMonth.toString()) }
  var yearText by remember { mutableStateOf(initialYear.toString()) }
  var gender by remember { mutableStateOf(BirthGender.MALE) }
  var mobileInput by remember { mutableStateOf("9876543210") }

  var report by remember {
    mutableStateOf(
      NumerologyEngine.analyze(
        fullName = initialName.ifBlank { "Bhuvnesh Gupta" },
        businessName = "Astrolab Ventures",
        businessFocus = BusinessFocus.GENERAL,
        day = initialDay,
        month = initialMonth,
        year = initialYear,
        gender = BirthGender.MALE,
        mobileNumber = "9876543210",
      ),
    )
  }
  var activeTab by remember { mutableIntStateOf(0) }
  var showExportDialog by remember { mutableStateOf(false) }

  val tabs = listOf(
    "Overview & Graphs",
    "Life Path",
    "Lo Shu Grid",
    "Remedies",
    "Mobile No.",
    "Name & Business",
  )

  fun copyText(label: String, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(context, "Copied $label!", Toast.LENGTH_SHORT).show()
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = ObsidianNight,
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(
              text = "Numerology & Lo Shu",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = StarlightIvory,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "अंक ज्योतिष, लो-शु ग्रिड, मोबाइल एवं नाम विज्ञान",
              style = MaterialTheme.typography.labelSmall,
              color = ChampagneGold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        },
        navigationIcon = {
          IconButton(
            onClick = onBackHome,
            modifier = Modifier.testTag("numerology_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back to Home",
              tint = StarlightIvory,
            )
          }
        },
        actions = {
          if (isAdminMode) {
            IconButton(
              onClick = { showExportDialog = true },
              modifier = Modifier.testTag("export_numerology_report_button"),
            ) {
              Icon(
                imageVector = Icons.Default.Download,
                contentDescription = "Export Numerology Report (PDF, Word, Excel)",
                tint = ChampagneGold,
              )
            }
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MidnightSurface),
      )
    },
  ) { innerPadding ->
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .testTag("numerology_screen"),
      contentPadding = PaddingValues(14.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Hero Picture Banner
      item {
        VisualReportHeroPicture(
          drawableRes = R.drawable.img_numerology_banner_1798214596044,
          contentDescription = "Sacred Lo Shu Grid and Numerology Banner",
          badgeText = "LO SHU · CHALDEAN · MOBILE & NAME",
          title = "In-Depth Number Vibration Report",
          subtitle = "Lo Shu 3×3 matrix, 8 Yoga planes, colored energy graphs, remedies & lucky suggestions",
        )
      }

      // Interactive Input Form Card
      item {
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = MidnightSurface,
          border = BorderStroke(1.2.dp, CelestialOutline),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = "Enter Birth, Name, Business & Mobile Details",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              color = ChampagneGold,
            )
            val fieldColors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = ChampagneGold,
              unfocusedBorderColor = CelestialOutlineSubtle,
              focusedTextColor = StarlightIvory,
              unfocusedTextColor = StarlightIvory,
              focusedLabelColor = ChampagneGold,
              unfocusedLabelColor = StarlightMuted,
            )
            OutlinedTextField(
              value = fullName,
              onValueChange = { fullName = it },
              label = { Text("Full Name / पूरा नाम") },
              singleLine = true,
              colors = fieldColors,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("numerology_name_input"),
            )
            OutlinedTextField(
              value = businessName,
              onValueChange = { businessName = it },
              label = { Text("Business / Brand Name (व्यापार नाम)") },
              singleLine = true,
              colors = fieldColors,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("numerology_business_input"),
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              OutlinedTextField(
                value = dayText,
                onValueChange = { dayText = it.filter(Char::isDigit).take(2) },
                label = { Text("DD") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = fieldColors,
                modifier = Modifier.weight(1f),
              )
              OutlinedTextField(
                value = monthText,
                onValueChange = { monthText = it.filter(Char::isDigit).take(2) },
                label = { Text("MM") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = fieldColors,
                modifier = Modifier.weight(1f),
              )
              OutlinedTextField(
                value = yearText,
                onValueChange = { yearText = it.filter(Char::isDigit).take(4) },
                label = { Text("YYYY") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = fieldColors,
                modifier = Modifier.weight(1.4f),
              )
            }
            OutlinedTextField(
              value = mobileInput,
              onValueChange = { mobileInput = it.filter(Char::isDigit).take(10) },
              label = { Text("10-Digit Mobile Number / मोबाइल नंबर") },
              singleLine = true,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
              colors = fieldColors,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("numerology_mobile_input"),
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              BirthGender.entries.forEach { g ->
                FilterChip(
                  selected = gender == g,
                  onClick = { gender = g },
                  label = { Text(g.label, style = MaterialTheme.typography.labelSmall) },
                  colors = FilterChipDefaults.filterChipColors(
                    containerColor = IndigoElevated,
                    labelColor = StarlightMuted,
                    selectedContainerColor = GoldContainer,
                    selectedLabelColor = ChampagneGold,
                  ),
                  modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp),
                )
              }
            }
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              BusinessFocus.entries.forEach { f ->
                FilterChip(
                  selected = businessFocus == f,
                  onClick = { businessFocus = f },
                  label = { Text(f.labelEn, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                  colors = FilterChipDefaults.filterChipColors(
                    containerColor = IndigoElevated,
                    labelColor = StarlightMuted,
                    selectedContainerColor = TrineTeal.copy(alpha = 0.28f),
                    selectedLabelColor = TrineTeal,
                  ),
                  modifier = Modifier.heightIn(min = 48.dp),
                )
              }
            }
            Button(
              onClick = {
                val d = dayText.toIntOrNull()?.coerceIn(1, 31) ?: 1
                val m = monthText.toIntOrNull()?.coerceIn(1, 12) ?: 1
                val y = yearText.toIntOrNull()?.coerceIn(1900, 2100) ?: 1990
                report = NumerologyEngine.analyze(
                  fullName = fullName,
                  businessName = businessName,
                  businessFocus = businessFocus,
                  day = d,
                  month = m,
                  year = y,
                  gender = gender,
                  mobileNumber = mobileInput,
                )
                if (onSaveReport != null) {
                  val r = report
                  val lp = NumerologyEngine.buildLifePathReport(r)
                  val now = System.currentTimeMillis()
                  val saved = com.example.astrology.SavedPredictiveReport(
                    id = "num_${now}_${java.util.UUID.randomUUID().toString().take(6)}",
                    chartId = -1L,
                    clientName = fullName.trim().ifBlank { "Numerology Client" },
                    groupId = groupId.ifBlank { "MASTER-DB" },
                    promoterId = promoterId,
                    birthSummary = "NUMEROLOGY · Life Path ${lp.lifePathNumber} · DOB $d/$m/$y",
                    generatedAtMillis = now,
                    savedAtMillis = now,
                    redProblemsCount = r.missingNumbers.size,
                    greenSupportCount = r.driverConductorHarmonyPercent,
                    tickedProblemIds = emptyList(),
                    tickedProblemTitles = listOf("Driver #${r.driverNumber} / Conductor #${r.conductorNumber} / Life Path #${lp.lifePathNumber}"),
                    remediesSummary = listOf(lp.lifePathRemedyEn, lp.lifePathRemedyHi).filter { it.isNotBlank() },
                    fullSummaryText = buildString {
                      appendLine("NUMEROLOGY DETAILED REPORT — ${fullName.ifBlank { "Client" }}")
                      appendLine("DOB: $d/$m/$y | Driver: ${r.driverNumber} | Conductor: ${r.conductorNumber} | Kua: ${r.kuaNumber} | Life Path: ${lp.lifePathNumber}")
                      appendLine("Personal Name: ${r.personalNameEval.inputName} (Compound ${r.personalNameEval.chaldeanCompound} → ${r.personalNameEval.chaldeanSingle})")
                      appendLine("Business Name: ${r.businessNameEval.inputName} (Compound ${r.businessNameEval.chaldeanCompound} → ${r.businessNameEval.chaldeanSingle})")
                      appendLine("Mobile: ${r.mobileEval.rawNumber} (Total ${r.mobileEval.compoundTotal} → ${r.mobileEval.reducedTotal})")
                      appendLine("Missing Numbers: ${r.missingNumbers.joinToString(", ").ifBlank { "None" }}")
                      appendLine("Life Path Remedy (EN): ${lp.lifePathRemedyEn}")
                      appendLine("Life Path Remedy (HI): ${lp.lifePathRemedyHi}")
                    }.trim(),
                  )
                  onSaveReport(saved)
                  Toast.makeText(context, "Numerology report saved as a separate record for ${saved.clientName}!", Toast.LENGTH_SHORT).show()
                } else {
                  Toast.makeText(context, "Detailed Numerology Report Generated!", Toast.LENGTH_SHORT).show()
                }
              },
              colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianNight),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("generate_numerology_report_button"),
            ) {
              Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "Generate Detailed Numerology Report",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
              )
            }
          }
        }
      }

      // Report Navigation Chips
      item {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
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
                .testTag("numerology_tab_$idx"),
            )
          }
        }
      }

      when (activeTab) {
        0 -> item { OverviewGraphsSection(report) }
        1 -> item { LifePathReportSection(report) }
        2 -> item { LoShuGridSection(report) }
        3 -> item { RemediesSection(report) }
        4 -> item { MobileSection(report.mobileEval, onCopy = ::copyText) }
        5 -> item { NameBusinessSection(report.personalNameEval, report.businessNameEval, onCopy = ::copyText) }
      }
    }
  }

  if (isAdminMode && showExportDialog) {
    val payload = remember(report) { buildNumerologyExportPayload(report) }
    ExportFormatDialog(
      dialogTitle = "Export Numerology Report",
      payload = payload,
      onDismiss = { showExportDialog = false },
    )
  }
}

@Composable
private fun OverviewGraphsSection(report: NumerologyReport) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    // 4 Core KPI Tiles
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      CoreNumberBadge("Driver", report.driverNumber, Color(0xFFF5A623), Modifier.weight(1f))
      CoreNumberBadge("Conductor", report.conductorNumber, Color(0xFF26A69A), Modifier.weight(1f))
      CoreNumberBadge("Kua", report.kuaNumber, Color(0xFF7E57C2), Modifier.weight(1f))
      CoreNumberBadge("Pers. Yr", report.personalYearNumber, Color(0xFFEC407A), Modifier.weight(1f))
    }

    // Executive Summary
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = MidnightSurface,
      border = BorderStroke(1.2.dp, ChampagneGold.copy(alpha = 0.6f)),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = "Executive Vibration Insight · ${report.fullName}",
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = ChampagneGold,
        )
        Text(text = report.executiveSummaryEn, style = MaterialTheme.typography.bodySmall, color = StarlightIvory)
        Text(text = report.executiveSummaryHi, style = MaterialTheme.typography.bodySmall, color = StarlightMuted)
        HorizontalDivider(color = CelestialOutlineSubtle)
        Text(
          text = report.luckySummaryLine,
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
          color = PaymentGreen,
        )
      }
    }

    // Vertical Bar Graph: 1..9 Vibration Spectrum
    VerticalBarGraphCard(
      title = "Numbers 1–9 Energy Spectrum Graph",
      subtitle = "Multi-colored strength index from your DOB, Driver, Conductor & Kua",
      columns = (1..9).map { n ->
        val p = NumerologyEngine.profileFor(n)
        ColumnBarData(
          label = "#$n",
          valuePercent = report.numberEnergyScores[n] ?: 18,
          color = Color(p.colorHex),
        )
      },
      cardTestTag = "numerology_spectrum_graph",
    )

    // Donut Harmony Chart
    DonutBalanceChartCard(
      title = "Core Synergy & Alignment Wheel",
      subtitle = "Driver-Conductor, Name, Business & Mobile compatibility comparison",
      segments = listOf(
        ChartSegment("Core Synergy", report.driverConductorHarmonyPercent.toFloat(), Color(0xFFF5A623)),
        ChartSegment("Personal Name", report.personalNameEval.compatibilityPercent.toFloat(), Color(0xFF26A69A)),
        ChartSegment("Business Name", report.businessNameEval.compatibilityPercent.toFloat(), Color(0xFFEC407A)),
        ChartSegment("Mobile Number", report.mobileEval.scorePercent.toFloat(), Color(0xFF64B5F6)),
      ),
      centerPrimary = "${((report.driverConductorHarmonyPercent + report.personalNameEval.compatibilityPercent + report.businessNameEval.compatibilityPercent + report.mobileEval.scorePercent) / 4)}%",
      centerSecondary = "Overall\nHarmony",
      cardTestTag = "numerology_harmony_donut",
    )

    // Radar Life Wheel
    RadarBalanceChartCard(
      title = "6-Axis Life Strength Radar",
      subtitle = "Leadership, Wealth, Love, Intuition, Vitality & Stability",
      axes = report.lifeAreas.map { area ->
        RadarAxis(
          label = area.labelEn,
          valueFraction = area.scorePercent / 100f,
          color = Color(area.colorHex),
        )
      },
      fillColor = ChampagneGold,
      cardTestTag = "numerology_life_radar",
    )

    // Core Profiles Quick Bar
    ColorfulEnergyBarsCard(
      title = "Driver & Conductor Core Traits",
      subtitle = "${NumerologyEngine.profileFor(report.driverNumber).luckyColorName} · ${NumerologyEngine.profileFor(report.conductorNumber).luckyColorName}",
      bars = listOf(
        EnergyBarItem(
          label = "Driver #${report.driverNumber} · ${NumerologyEngine.profileFor(report.driverNumber).archetypeEn}",
          subtitle = NumerologyEngine.profileFor(report.driverNumber).coreTraitsEn,
          scorePercent = report.numberEnergyScores[report.driverNumber] ?: 82,
          color = Color(NumerologyEngine.profileFor(report.driverNumber).colorHex),
        ),
        EnergyBarItem(
          label = "Conductor #${report.conductorNumber} · ${NumerologyEngine.profileFor(report.conductorNumber).archetypeEn}",
          subtitle = NumerologyEngine.profileFor(report.conductorNumber).coreTraitsEn,
          scorePercent = report.numberEnergyScores[report.conductorNumber] ?: 80,
          color = Color(NumerologyEngine.profileFor(report.conductorNumber).colorHex),
        ),
      ),
    )
  }
}

@Composable
private fun CoreNumberBadge(
  label: String,
  value: Int,
  color: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = color.copy(alpha = 0.14f),
    border = BorderStroke(1.3.dp, color),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = value.toString(),
        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
        color = color,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
        color = StarlightIvory,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun LoShuGridSection(report: NumerologyReport) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Surface(
      shape = RoundedCornerShape(18.dp),
      color = MidnightSurface,
      border = BorderStroke(1.4.dp, ChampagneGold.copy(alpha = 0.7f)),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("loshu_grid_card"),
    ) {
      Column(
        modifier = Modifier.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Icon(Icons.Default.GridView, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(20.dp))
          Text(
            text = "Lo Shu 3×3 Sacred Matrix (DOB + Driver + Conductor + Kua)",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = StarlightIvory,
          )
        }
        NumerologyEngine.LO_SHU_GRID_ORDER.chunked(3).forEach { rowNums ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            rowNums.forEach { num ->
              val count = report.loShuCounts[num] ?: 0
              val prof = NumerologyEngine.profileFor(num)
              val accent = Color(prof.colorHex)
              val isMissing = count == 0
              val isRepeated = count >= 2
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isMissing) Color(0xFF2D191B) else accent.copy(alpha = 0.16f),
                border = BorderStroke(
                  width = if (num == report.driverNumber || num == report.conductorNumber) 2.2.dp else 1.2.dp,
                  color = if (isMissing) SquareCopper.copy(alpha = 0.65f) else accent,
                ),
                modifier = Modifier
                  .weight(1f)
                  .height(92.dp)
                  .testTag("loshu_cell_$num"),
              ) {
                Column(
                  modifier = Modifier.padding(6.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.SpaceBetween,
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = prof.directionEn.take(2).uppercase(),
                      style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                      color = StarlightMuted,
                    )
                    if (isRepeated) {
                      Surface(shape = CircleShape, color = Color(0xFF7E57C2)) {
                        Text(
                          text = "${count}×",
                          style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                          color = Color.White,
                          modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                        )
                      }
                    }
                  }
                  Text(
                    text = if (isMissing) "—" else num.toString().repeat(count.coerceAtMost(4)),
                    fontFamily = JetBrainsMonoFamily,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = if (isMissing) SquareCopper else accent,
                    maxLines = 1,
                  )
                  Text(
                    text = if (isMissing) "Missing #$num" else prof.titleEn.substringAfter("·").trim().split(",").first(),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = if (isMissing) Color(0xFFFFAB91) else StarlightIvory,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                  )
                }
              }
            }
          }
        }
        Text(
          text = "Present: ${report.presentNumbers.joinToString(", ")}  |  Missing: ${if (report.missingNumbers.isEmpty()) "None!" else report.missingNumbers.joinToString(", ")}",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
          color = ChampagneGold,
        )
      }
    }

    // 8 Planes / Yogas Multi-Colored Bar Graph
    ColorfulEnergyBarsCard(
      title = "8 Lo Shu Planes & Yogas Strength Bars",
      subtitle = "Mental, Emotional, Practical, Thought, Will, Action, Golden (4-5-6) & Silver (2-5-8)",
      bars = report.planes.map { p ->
        EnergyBarItem(
          label = "${p.nameEn} (${p.numbers.joinToString("-")})",
          subtitle = "${p.presentCount}/3 active · ${p.meaningEn}",
          scorePercent = p.strengthPercent,
          color = Color(p.colorHex),
        )
      },
      cardTestTag = "loshu_planes_bars",
    )
  }
}

@Composable
private fun RemediesSection(report: NumerologyReport) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    // Missing Number Remedies
    Text(
      text = "Missing Number Remedies (${report.missingNumbers.size}) / लुप्त अंकों के उपाय",
      style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
      color = SquareCopper,
    )
    if (report.missingNumbers.isEmpty()) {
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = PaymentGreen.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, PaymentGreen),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = "Rare Complete Grid! All 9 vibrations are present — maintain balance with weekly meditation & charity.",
          style = MaterialTheme.typography.bodySmall,
          color = PaymentGreen,
          modifier = Modifier.padding(12.dp),
        )
      }
    } else {
      report.missingNumbers.forEach { num ->
        val p = NumerologyEngine.profileFor(num)
        val c = Color(p.colorHex)
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = MidnightSurface,
          border = BorderStroke(1.2.dp, c.copy(alpha = 0.8f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Missing #${p.number} · ${p.titleEn.substringAfter("·").trim()}",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = c,
              )
              Surface(shape = RoundedCornerShape(6.dp), color = c.copy(alpha = 0.2f)) {
                Text(
                  text = p.directionEn,
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                  color = c,
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                )
              }
            }
            Text(text = p.missingRemedyEn, style = MaterialTheme.typography.bodySmall, color = StarlightIvory)
            Text(text = p.missingRemedyHi, style = MaterialTheme.typography.bodySmall, color = StarlightMuted)
            Text(
              text = "Color: ${p.luckyColorName} · Timing: ${p.luckyDayEn} · Accent: ${p.crystalMetalEn}",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
              color = ChampagneGold,
            )
          }
        }
      }
    }

    // Repeating Number Balancing Remedies
    if (report.repeatingNumbers.isNotEmpty()) {
      Text(
        text = "Repeating Numbers Balance (${report.repeatingNumbers.size}) / पुनरावृत्त अंक संतुलन",
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        color = Color(0xFFB39DDB),
      )
      report.repeatingNumbers.forEach { (num, count) ->
        val p = NumerologyEngine.profileFor(num)
        val c = Color(p.colorHex)
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = IndigoElevated,
          border = BorderStroke(1.dp, c.copy(alpha = 0.65f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = "#$num appears ${count}× — ${p.titleHi}",
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
              color = c,
            )
            Text(text = p.repeatRemedyEn, style = MaterialTheme.typography.bodySmall, color = StarlightIvory)
            Text(text = p.repeatRemedyHi, style = MaterialTheme.typography.bodySmall, color = StarlightMuted)
          }
        }
      }
    }

    // Life Path Guidance Card
    val dProf = NumerologyEngine.profileFor(report.driverNumber)
    val cProf = NumerologyEngine.profileFor(report.conductorNumber)
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = GoldContainer.copy(alpha = 0.25f),
      border = BorderStroke(1.2.dp, ChampagneGold),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = "Core Life Path Guidance / मुख्य जीवन पथ मार्गदर्शन",
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = ChampagneGold,
        )
        Text(text = "Driver #${dProf.number}: ${dProf.lifePathGuidanceEn}", style = MaterialTheme.typography.bodySmall, color = StarlightIvory)
        Text(text = "Best Fields: ${dProf.bestCareersEn}", style = MaterialTheme.typography.labelSmall, color = PaymentGreen)
        HorizontalDivider(color = CelestialOutlineSubtle)
        Text(text = "Conductor #${cProf.number}: ${cProf.lifePathGuidanceEn}", style = MaterialTheme.typography.bodySmall, color = StarlightIvory)
        Text(text = "Best Fields: ${cProf.bestCareersEn}", style = MaterialTheme.typography.labelSmall, color = TrineTeal)
      }
    }
  }
}

@Composable
private fun MobileSection(
  mobile: MobileNumberEvaluation,
  onCopy: (String, String) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    DonutBalanceChartCard(
      title = "Current Mobile Compatibility",
      subtitle = if (mobile.digitsOnly.length == 10) mobile.digitsOnly else "Enter a 10-digit number above",
      segments = listOf(
        ChartSegment("Harmony", mobile.scorePercent.toFloat(), PaymentGreen),
        ChartSegment("Friction", (100 - mobile.scorePercent).coerceAtLeast(1).toFloat(), SquareCopper),
      ),
      centerPrimary = "${mobile.scorePercent}%",
      centerSecondary = "Total\n#${mobile.reducedTotal}",
      cardTestTag = "mobile_score_donut",
    )

    Surface(
      shape = RoundedCornerShape(16.dp),
      color = MidnightSurface,
      border = BorderStroke(1.dp, CelestialOutlineSubtle),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Icon(Icons.Default.PhoneAndroid, contentDescription = null, tint = TrineTeal, modifier = Modifier.size(18.dp))
          Text(
            text = "Mobile Diagnosis",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = StarlightIvory,
          )
        }
        Text(text = mobile.verdictEn, style = MaterialTheme.typography.bodySmall, color = StarlightIvory)
        Text(text = mobile.verdictHi, style = MaterialTheme.typography.bodySmall, color = StarlightMuted)
        mobile.digitHighlightsEn.forEach { tip ->
          Text(text = "• $tip", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
        }
      }
    }

    Text(
      text = "Suggested Lucky Mobile Numbers / शुभ मोबाइल नंबर सुझाव",
      style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
      color = ChampagneGold,
    )
    mobile.suggestedNumbers.forEach { s ->
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = MidnightSurface,
        border = BorderStroke(1.dp, TrineTeal.copy(alpha = 0.65f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = s.sampleNumber,
              fontFamily = JetBrainsMonoFamily,
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = StarlightIvory,
            )
            Text(
              text = "${s.reasonEn} · Match ${s.matchScore}%",
              style = MaterialTheme.typography.labelSmall,
              color = PaymentGreen,
            )
          }
          IconButton(onClick = { onCopy("Lucky Mobile", s.sampleNumber) }) {
            Icon(Icons.Default.ContentCopy, contentDescription = "Copy mobile suggestion", tint = ChampagneGold, modifier = Modifier.size(18.dp))
          }
        }
      }
    }
  }
}

@Composable
private fun NameBusinessSection(
  personal: NameEvaluation,
  business: NameEvaluation,
  onCopy: (String, String) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    ColorfulEnergyBarsCard(
      title = "Name & Brand Vibration Balance",
      subtitle = "Chaldean sound total tuned against your core Driver & Conductor",
      bars = listOf(
        EnergyBarItem(
          label = "Personal: ${personal.inputName} (${personal.chaldeanCompound}→${personal.chaldeanSingle})",
          subtitle = personal.verdictEn,
          scorePercent = personal.compatibilityPercent,
          color = Color(0xFF26A69A),
        ),
        EnergyBarItem(
          label = "Business: ${business.inputName} (${business.chaldeanCompound}→${business.chaldeanSingle})",
          subtitle = business.verdictEn,
          scorePercent = business.compatibilityPercent,
          color = Color(0xFFEC407A),
        ),
      ),
    )

    NameSuggestionBlock(
      heading = "Personal Name Spelling Suggestions / व्यक्तिगत नाम सुझाव",
      eval = personal,
      accent = Color(0xFF26A69A),
      onCopy = onCopy,
    )

    NameSuggestionBlock(
      heading = "Business Name Suggestions / व्यापार नाम सुझाव",
      eval = business,
      accent = Color(0xFFEC407A),
      onCopy = onCopy,
    )
  }
}

@Composable
private fun NameSuggestionBlock(
  heading: String,
  eval: NameEvaluation,
  accent: Color,
  onCopy: (String, String) -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MidnightSurface,
    border = BorderStroke(1.2.dp, accent.copy(alpha = 0.65f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(Icons.Default.BusinessCenter, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
        Text(
          text = heading,
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = accent,
        )
      }
      eval.tuningTipsEn.forEach { tip ->
        Text(text = "• $tip", style = MaterialTheme.typography.labelSmall, color = StarlightMuted)
      }
      eval.suggestedPatterns.forEach { s ->
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = IndigoElevated,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(Icons.Default.Verified, contentDescription = null, tint = PaymentGreen, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(text = s.title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = StarlightIvory)
              Text(text = s.noteEn, style = MaterialTheme.typography.labelSmall, color = StarlightMuted)
            }
            IconButton(onClick = { onCopy("Name Suggestion", s.title) }) {
              Icon(Icons.Default.ContentCopy, contentDescription = "Copy suggestion", tint = ChampagneGold, modifier = Modifier.size(18.dp))
            }
          }
        }
      }
    }
  }
}

@Composable
private fun LifePathReportSection(report: NumerologyReport) {
  val lp = remember(report) { NumerologyEngine.buildLifePathReport(report) }
  val accent = Color(lp.colorHex)

  Column(
    modifier = Modifier.testTag("numerology_life_path_section"),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // Hero Life Path Card
    Surface(
      shape = RoundedCornerShape(18.dp),
      color = MidnightSurface,
      border = BorderStroke(1.6.dp, accent),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          Box(
            modifier = Modifier
              .size(48.dp)
              .clip(CircleShape)
              .background(accent.copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = lp.lifePathNumber.toString(),
              style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
              color = accent,
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = lp.titleEn,
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = StarlightIvory,
            )
            Text(
              text = lp.titleHi,
              style = MaterialTheme.typography.labelMedium,
              color = accent,
            )
          }
        }
        Text(text = lp.purposeSummaryEn, style = MaterialTheme.typography.bodySmall, color = StarlightIvory)
        Text(text = lp.purposeSummaryHi, style = MaterialTheme.typography.bodySmall, color = StarlightMuted)
        HorizontalDivider(color = CelestialOutlineSubtle)
        Text(
          text = "Lucky Color: ${lp.luckyColorEn} · Best Direction: ${lp.luckyDirectionEn} · Timing Window: ${lp.luckyWindowEn}",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
          color = ChampagneGold,
        )
        Text(
          text = "शुभ समय: ${lp.luckyWindowHi} · सहायक तत्व: ${lp.crystalMetalEn} · मित्र अंक: ${lp.friendlyNumbers.joinToString(", ")}",
          style = MaterialTheme.typography.labelSmall,
          color = PaymentGreen,
        )
      }
    }

    // 3 Life Journey Phases
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = MidnightSurface,
      border = BorderStroke(1.2.dp, CelestialOutline),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = "3 Major Life Path Phases / जीवन के 3 मुख्य चरण",
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = ChampagneGold,
        )
        lp.phases.forEach { phase ->
          val phaseColor = Color(phase.colorHex)
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = IndigoElevated,
            border = BorderStroke(1.dp, phaseColor.copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(shape = CircleShape, color = phaseColor.copy(alpha = 0.25f)) {
                  Text(
                    text = "#${phase.dominantNumber}",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = phaseColor,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                  )
                }
                Column(modifier = Modifier.weight(1f)) {
                  Text(phase.titleEn, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = StarlightIvory)
                  Text(phase.titleHi, style = MaterialTheme.typography.labelSmall, color = phaseColor)
                }
              }
              Text(phase.focusEn, style = MaterialTheme.typography.bodySmall, color = StarlightIvory)
              Text(phase.focusHi, style = MaterialTheme.typography.bodySmall, color = StarlightMuted)
            }
          }
        }
      }
    }

    // Strengths & Watchouts
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = MidnightSurface,
      border = BorderStroke(1.2.dp, PaymentGreen.copy(alpha = 0.65f)),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = "Core Strengths / मुख्य शक्तियाँ",
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = PaymentGreen,
        )
        lp.strengthsEn.forEach { line ->
          Text("• $line", style = MaterialTheme.typography.bodySmall, color = StarlightIvory)
        }
        HorizontalDivider(color = CelestialOutlineSubtle)
        lp.strengthsHi.forEach { line ->
          Text("• $line", style = MaterialTheme.typography.bodySmall, color = StarlightMuted)
        }
      }
    }

    Surface(
      shape = RoundedCornerShape(16.dp),
      color = MidnightSurface,
      border = BorderStroke(1.2.dp, SquareCopper.copy(alpha = 0.7f)),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = "Growth Watchouts & Remedies / सावधानियाँ और उपाय",
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = SquareCopper,
        )
        lp.watchoutsEn.forEach { line ->
          Text("• $line", style = MaterialTheme.typography.bodySmall, color = StarlightIvory)
        }
        lp.watchoutsHi.forEach { line ->
          Text("• $line", style = MaterialTheme.typography.bodySmall, color = StarlightMuted)
        }
        HorizontalDivider(color = CelestialOutlineSubtle)
        Text("Life Path Remedy: ${lp.lifePathRemedyEn}", style = MaterialTheme.typography.bodySmall, color = ChampagneGold)
        Text(lp.lifePathRemedyHi, style = MaterialTheme.typography.bodySmall, color = StarlightMuted)
      }
    }

    // Current Personal Year Guidance
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = MidnightSurface,
      border = BorderStroke(1.2.dp, TrineTeal.copy(alpha = 0.7f)),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(lp.personalYearTitleEn, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = TrineTeal)
        Text(lp.personalYearGuidanceEn, style = MaterialTheme.typography.bodySmall, color = StarlightIvory)
        Text(lp.personalYearGuidanceHi, style = MaterialTheme.typography.bodySmall, color = StarlightMuted)
      }
    }
  }
}

private fun buildNumerologyExportPayload(report: NumerologyReport): ExportPayload {
  val lp = NumerologyEngine.buildLifePathReport(report)
  val remedyRows = report.missingNumbers.map { n ->
    val p = NumerologyEngine.profileFor(n)
    "Missing #$n (${p.directionEn})" to "${p.missingRemedyEn} | Color: ${p.luckyColorName} | Timing: ${p.luckyDayEn}"
  }
  return ExportPayload(
    baseFileName = "Astrolabe_Numerology_${report.fullName.replace(" ", "_")}",
    title = "Astrolab△E — Numerology, Life Path & Lo Shu Grid Report",
    subtitle = "${report.fullName} · DOB ${report.day}/${report.month}/${report.year} · Exported ${SolutionClockCalculator.formatDateTime(System.currentTimeMillis())}",
    sections = listOf(
      "Core Numbers" to listOf(
        "Driver (Mulank)" to report.driverNumber.toString(),
        "Conductor / Life Path (Bhagyank)" to report.conductorNumber.toString(),
        "Kua Number" to report.kuaNumber.toString(),
        "Personal Year" to report.personalYearNumber.toString(),
        "Core Synergy" to "${report.driverConductorHarmonyPercent}%",
        "Present Lo Shu Numbers" to report.presentNumbers.joinToString(", "),
        "Missing Lo Shu Numbers" to if (report.missingNumbers.isEmpty()) "None" else report.missingNumbers.joinToString(", "),
      ),
      "Life Path Report" to listOf(
        "Title" to lp.titleEn,
        "Guidance" to lp.purposeSummaryEn,
        "Timing Window" to lp.luckyWindowEn,
        "Life Path Remedy" to lp.lifePathRemedyEn,
      ),
      "Summary" to listOf(
        "English" to report.executiveSummaryEn,
        "Hindi" to report.executiveSummaryHi,
        "Lucky Line" to report.luckySummaryLine,
      ),
      "Missing Number Remedies" to remedyRows.ifEmpty { listOf("Status" to "Complete 9/9 grid.") },
      "Mobile & Name Evaluation" to listOf(
        "Current Mobile (${report.mobileEval.digitsOnly})" to "${report.mobileEval.scorePercent}% · ${report.mobileEval.verdictEn}",
        "Personal Name (${report.personalNameEval.inputName})" to "${report.personalNameEval.compatibilityPercent}% · Chaldean ${report.personalNameEval.chaldeanCompound}→${report.personalNameEval.chaldeanSingle}",
        "Business Name (${report.businessNameEval.inputName})" to "${report.businessNameEval.compatibilityPercent}% · Chaldean ${report.businessNameEval.chaldeanCompound}→${report.businessNameEval.chaldeanSingle}",
      ),
    ),
    tableTitle = "8 Lo Shu Planes & Yogas",
    tableHeaders = listOf("Plane", "Numbers", "Active", "Strength", "Insight"),
    tableRows = report.planes.map { p ->
      listOf(p.nameEn, p.numbers.joinToString("-"), "${p.presentCount}/3", "${p.strengthPercent}%", p.meaningEn)
    },
    footerNote = "Generated by Astrolab△E Numerology & Lo Shu Science.",
  )
}
