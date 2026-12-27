package com.example.ui.components

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.astrology.AdvancedKundliEngine
import com.example.astrology.AdvancedKundliPdfGenerator
import com.example.astrology.AdvancedKundliReport
import com.example.astrology.DocumentExportHelper
import com.example.astrology.VimshottariDashaEngine
import com.example.ui.theme.CelestialOutline
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.IndigoElevated
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.TrineTeal
import java.util.Locale

private val AdvOkGreen = Color(0xFF1B8A4E)
private val AdvOkGreenBg = Color(0xFFE8F5E9)
private val AdvWarnRed = Color(0xFFC62828)
private val AdvWarnRedBg = Color(0xFFFFEBEE)

private enum class AdvLang(val label: String) {
  BOTH("EN + HI"),
  EN("English"),
  HI("हिंदी"),
}

@Composable
fun AdvancedKundliReportDialog(
  report: AdvancedKundliReport,
  whatsappPhone: String = "",
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  var activeTab by remember { mutableIntStateOf(0) }
  var lang by remember { mutableStateOf(AdvLang.BOTH) }
  var expandedPlanets by remember { mutableStateOf<Set<String>>(emptySet()) }
  var expandedAntars by remember { mutableStateOf<Set<Int>>(setOf(0)) }
  var expandedShukshmas by remember { mutableStateOf<Set<String>>(emptySet()) }
  var verifiedPalmSigns by remember { mutableStateOf<Set<String>>(emptySet()) }
  var selectedKpYear by remember(report.startYear) { mutableIntStateOf(report.startYear) }
  var selectedKpFormula by remember { mutableStateOf("ALL") }

  val showEn = lang == AdvLang.BOTH || lang == AdvLang.EN
  val showHi = lang == AdvLang.BOTH || lang == AdvLang.HI

  val savePdfLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("application/pdf"),
  ) { uri ->
    if (uri != null) {
      val bytes = AdvancedKundliPdfGenerator.buildPdfBytes(report)
      val res = DocumentExportHelper.writeToUri(context, uri, bytes)
      Toast.makeText(
        context,
        if (res.isSuccess) "Advanced Kundli PDF saved!" else "Save failed: ${res.exceptionOrNull()?.message}",
        Toast.LENGTH_SHORT,
      ).show()
    }
  }

  val tabs = listOf(
    "Charts",
    "Shadbala",
    "Ashtakvarga",
    "Planets 10Y",
    "Lal Kitab & Palm",
    "Dasha 10Y",
    "KP 120-Mo",
  )

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = MidnightSurface,
      border = BorderStroke(1.6.dp, ChampagneGold.copy(alpha = 0.8f)),
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 10.dp, vertical = 14.dp)
        .testTag("advanced_kundli_report_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        // Header
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.Top,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = "Advanced Kundli & 10-Year KP Report",
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
              color = StarlightIvory,
            )
            val dob = String.format(
              Locale.US,
              "%02d/%02d/%04d %02d:%02d",
              report.meta.day, report.meta.month, report.meta.year, report.meta.hour, report.meta.minute,
            )
            Text(
              text = "${report.meta.name} · $dob · ${report.meta.locationName}",
              style = MaterialTheme.typography.labelSmall,
              color = ChampagneGold,
            )
          }
          IconButton(
            onClick = onDismiss,
            modifier = Modifier.testTag("advanced_kundli_close_button"),
          ) {
            Icon(Icons.Default.Close, contentDescription = "Close Advanced Kundli Report", tint = StarlightMuted)
          }
        }

        // Language chips + PDF actions
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          AdvLang.entries.forEach { opt ->
            FilterChip(
              selected = lang == opt,
              onClick = { lang = opt },
              label = { Text(opt.label, maxLines = 1) },
              colors = FilterChipDefaults.filterChipColors(
                containerColor = IndigoElevated,
                selectedContainerColor = GoldContainer,
                selectedLabelColor = ChampagneGold,
              ),
              modifier = Modifier.heightIn(min = 48.dp),
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Button(
            onClick = {
              val pdf = AdvancedKundliPdfGenerator.buildPdfBytes(report)
              val safeName = report.meta.name.replace(Regex("[^A-Za-z0-9_-]+"), "_").ifBlank { "client" }
              val res = DocumentExportHelper.shareRawPdfOnWhatsApp(
                context = context,
                fileName = "Astrolabe_Advanced_Kundli_$safeName.pdf",
                pdfBytes = pdf,
                title = "Advanced Kundli Report — ${report.meta.name}",
                messageText = "Namaste ${report.meta.name}, please find your Advanced Kundli, Shadbala, Ashtakvarga, Lal Kitab & 10-Year KP Event Report PDF attached. May God Bless You.",
                whatsappPhone = whatsappPhone.ifBlank { report.meta.phoneNumber },
              )
              if (res.isFailure) {
                Toast.makeText(context, "Could not share PDF: ${res.exceptionOrNull()?.message}", Toast.LENGTH_SHORT).show()
              }
            },
            colors = ButtonDefaults.buttonColors(containerColor = AdvOkGreen, contentColor = Color.White),
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .testTag("advanced_kundli_whatsapp_pdf_button"),
          ) {
            Icon(Icons.Default.Chat, contentDescription = "Send PDF by WhatsApp", modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.size(5.dp))
            Text("Send WhatsApp PDF", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
          }
          OutlinedButton(
            onClick = {
              val safeName = report.meta.name.replace(Regex("[^A-Za-z0-9_-]+"), "_").ifBlank { "client" }
              savePdfLauncher.launch("Astrolabe_Advanced_Kundli_$safeName.pdf")
            },
            border = BorderStroke(1.dp, ChampagneGold),
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
            modifier = Modifier
              .weight(0.85f)
              .heightIn(min = 48.dp)
              .testTag("advanced_kundli_download_pdf_button"),
          ) {
            Icon(Icons.Default.Download, contentDescription = "Download PDF", tint = ChampagneGold, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.size(4.dp))
            Text("Save PDF", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = ChampagneGold, maxLines = 1)
          }
        }

        // Tab bar
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          tabs.forEachIndexed { idx, title ->
            FilterChip(
              selected = activeTab == idx,
              onClick = { activeTab = idx },
              label = { Text(title, maxLines = 1) },
              colors = FilterChipDefaults.filterChipColors(
                containerColor = IndigoElevated,
                labelColor = StarlightMuted,
                selectedContainerColor = ChampagneGold,
                selectedLabelColor = Color.White,
              ),
              modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("advanced_kundli_tab_$idx"),
            )
          }
        }

        when (activeTab) {
          // 0: Charts (North Indian + Western + Placidus Cusps)
          0 -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            VisualReportHeroPicture(
              drawableRes = R.drawable.img_rashi_chakra_attached,
              contentDescription = "Rashi Chakra Diagram",
              badgeText = "NORTH INDIAN & WESTERN CHARTS",
              title = "Sidereal Lahiri & Tropical Placidus",
              subtitle = "Complete Lagna, Western Wheel & 12 Placidus Cusp Sub-Lords",
              aspectRatio = 16f / 9f,
            )
            AdvSectionHeader("North Indian Style Kundli (Sidereal Lahiri)")
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = IndigoElevated,
              border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.6f)),
              modifier = Modifier.fillMaxWidth().padding(2.dp),
            ) {
              NorthIndianKundliChart(
                chart = report.siderealChart,
                modifier = Modifier.padding(10.dp).testTag("advanced_north_indian_chart"),
              )
            }
            AdvSectionHeader("Western Style Natal Wheel (Tropical)")
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = Color(0xFF1A2247),
              border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.6f)),
              modifier = Modifier.fillMaxWidth(),
            ) {
              NatalChartWheel(
                chart = report.westernChart,
                modifier = Modifier.padding(10.dp).testTag("advanced_western_chart"),
              )
            }
            AdvSectionHeader("Placidus House Cusps (KP Sub-Lords)")
            report.kpCusps.forEach { cusp ->
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = IndigoElevated,
                border = BorderStroke(0.8.dp, CelestialOutline),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.padding(9.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text("H${cusp.houseNumber}", fontFamily = JetBrainsMonoFamily, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = ChampagneGold)
                  Column(modifier = Modifier.weight(1f).padding(horizontal = 8.dp)) {
                    Text(cusp.rashiSub.formattedCompact(), style = MaterialTheme.typography.labelSmall, color = StarlightIvory)
                    Text("Significators: ${cusp.significators.joinToString(", ") { it.displayName.take(2) }}", style = MaterialTheme.typography.labelSmall, color = TrineTeal)
                  }
                  Text(String.format(Locale.US, "%.1f°", cusp.rashiSub.degreeInSign), fontFamily = JetBrainsMonoFamily, style = MaterialTheme.typography.labelSmall, color = StarlightMuted)
                }
              }
            }
          }

          // 1: Shadbala
          1 -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ShadbalaBarChartCard(entries = report.shadbala)
            AdvSectionHeader("6-Fold Shadbala Calculations & Interpretations")
            report.shadbala.forEach { s ->
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (s.isStrong) AdvOkGreenBg else AdvWarnRedBg,
                border = BorderStroke(1.dp, if (s.isStrong) AdvOkGreen else AdvWarnRed),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                  Text(
                    "#${s.rank} ${s.planet.displayName} (${s.planet.vedicName}) — ${String.format(Locale.US, "%.1f", s.totalVirupas)} Virupas (${String.format(Locale.US, "%.2f", s.totalRupas)} Rupas)",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = if (s.isStrong) AdvOkGreen else AdvWarnRed,
                  )
                  Text(
                    "Sthana ${s.sthanaBala.toInt()} · Dig ${s.digBala.toInt()} · Kala ${s.kalaBala.toInt()} · Chesta ${s.chestaBala.toInt()} · Naisargika ${s.naisargikaBala.toInt()} · Drik ${s.drikBala.toInt()}",
                    fontFamily = JetBrainsMonoFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF333333),
                  )
                  if (showEn) Text(s.interpretationEn, style = MaterialTheme.typography.bodySmall, color = Color(0xFF222222))
                  if (showHi) Text(s.interpretationHi, style = MaterialTheme.typography.bodySmall, color = Color(0xFF4A4A4A))
                }
              }
            }
          }

          // 2: Ashtakvarga
          2 -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            AshtakvargaSavChartCard(summary = report.ashtakvarga)
            AshtakvargaBavMatrixCard(summary = report.ashtakvarga)
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = IndigoElevated,
              border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.6f)),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Ashtakvarga Interpretation", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = ChampagneGold)
                if (showEn) Text(report.ashtakvarga.interpretationEn, style = MaterialTheme.typography.bodySmall, color = StarlightIvory)
                if (showHi) Text(report.ashtakvarga.interpretationHi, style = MaterialTheme.typography.bodySmall, color = StarlightMuted)
              }
            }
          }

          // 3: Planets (Rashi, Bhava, Nakshatra, Sub-Lord + Next 10Y)
          3 -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            VisualReportHeroPicture(
              drawableRes = R.drawable.img_nakshatra_108_steps_1797777538241,
              contentDescription = "Nakshatra 108 Steps",
              badgeText = "PLANET-WISE 10-YEAR FORECAST",
              title = "Rashi · Bhava · Nakshatra · Sub-Lord",
              subtitle = "Detailed planet-wise predictions for ${report.startYear}–${report.startYear + 10}",
              aspectRatio = 16f / 9f,
            )
            report.planetDetails.forEach { pd ->
              val key = pd.planet.name
              val isOpen = key in expandedPlanets
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = IndigoElevated,
                border = BorderStroke(1.dp, CelestialOutline),
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(12.dp))
                  .clickable { expandedPlanets = if (isOpen) expandedPlanets - key else expandedPlanets + key },
              ) {
                Column(modifier = Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("${pd.planet.glyph} ${pd.planet.displayName} — Placidus H${pd.placidusHouse} (${pd.dignityEn})", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = ChampagneGold, modifier = Modifier.weight(1f))
                    Icon(if (isOpen) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null, tint = ChampagneGold)
                  }
                  Text(pd.rashiSub.formattedCompact(), fontFamily = JetBrainsMonoFamily, style = MaterialTheme.typography.labelSmall, color = TrineTeal)
                  if (showEn) Text(pd.predictionEn, style = MaterialTheme.typography.bodySmall, color = StarlightIvory)
                  if (showHi) Text(pd.predictionHi, style = MaterialTheme.typography.bodySmall, color = StarlightMuted)
                  if (isOpen) {
                    HorizontalDivider(color = CelestialOutline.copy(alpha = 0.5f))
                    Text("Next 10 Years Planet Outlook:", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = ChampagneGold)
                    pd.nextTenYearsNotes.forEach { (yr, note) ->
                      Text("• $yr: $note", style = MaterialTheme.typography.labelSmall, color = StarlightIvory)
                    }
                  }
                }
              }
            }
          }

          // 4: Lal Kitab (Placidus Adjustment, Palm Verification Signs & Remedies)
          4 -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            VisualReportHeroPicture(
              drawableRes = R.drawable.img_palmistry_hand_art_1798214619527,
              contentDescription = "Lal Kitab Hasta Shastra Palm Art",
              badgeText = "LAL KITAB & HASTA SHASTRA",
              title = "Placidus Adjusted + Palm Verification",
              subtitle = "Tick each palm sign after inspecting the client's hand before giving remedies",
              aspectRatio = 16f / 9f,
            )
            AdvSectionHeader("Lal Kitab Planet Cards · Palm Signs & Bilingual Remedies")
            report.lalKitabEntries.forEach { lk ->
              val isChecked = lk.planet.name in verifiedPalmSigns
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (lk.isAfflicted) AdvWarnRedBg else AdvOkGreenBg,
                border = BorderStroke(1.2.dp, if (lk.isAfflicted) AdvWarnRed else AdvOkGreen),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  Text(
                    "${lk.planet.displayName} (${lk.planet.vedicName}) · Khana #${lk.placidusHouse} · Pakka Ghar #${lk.pakkaGhar} · ${lk.houseStatusEn}",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = if (lk.isAfflicted) AdvWarnRed else AdvOkGreen,
                  )
                  if (showEn) Text(lk.predictionEn, style = MaterialTheme.typography.bodySmall, color = Color(0xFF222222))
                  if (showHi) Text(lk.predictionHi, style = MaterialTheme.typography.bodySmall, color = Color(0xFF424242))
                  Row(
                    modifier = Modifier
                      .fillMaxWidth()
                      .clip(RoundedCornerShape(8.dp))
                      .background(Color.White.copy(alpha = 0.85f))
                      .clickable { verifiedPalmSigns = if (isChecked) verifiedPalmSigns - lk.planet.name else verifiedPalmSigns + lk.planet.name }
                      .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.Top,
                  ) {
                    Checkbox(
                      checked = isChecked,
                      onCheckedChange = { verifiedPalmSigns = if (isChecked) verifiedPalmSigns - lk.planet.name else verifiedPalmSigns + lk.planet.name },
                      colors = CheckboxDefaults.colors(checkedColor = AdvOkGreen),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                      Text("Verify on Palm (Hasta Shastra):", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color(0xFF4A148C))
                      if (showEn) Text(lk.palmVerifySignEn, style = MaterialTheme.typography.labelSmall, color = Color(0xFF222222))
                      if (showHi) Text(lk.palmVerifySignHi, style = MaterialTheme.typography.labelSmall, color = Color(0xFF444444))
                    }
                  }
                  if (showEn) Text("Remedy (EN): ${lk.remedyEn}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = Color(0xFF1B5E20))
                  if (showHi) Text("उपाय (HI): ${lk.remedyHi}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = Color(0xFF1B5E20))
                }
              }
            }
            AdvSectionHeader("Lal Kitab Rin (Ancestral / Karmic Debt Checks)")
            report.lalKitabRins.forEach { rin ->
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = IndigoElevated,
                border = BorderStroke(1.dp, ChampagneGold),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                  Text("${rin.titleEn} · ${rin.titleHi}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = ChampagneGold)
                  Text("Trigger: ${rin.triggerReason}", style = MaterialTheme.typography.labelSmall, color = StarlightMuted)
                  if (showEn) Text("Palm Check: ${rin.palmCheckEn}", style = MaterialTheme.typography.labelSmall, color = StarlightIvory)
                  if (showHi) Text("हथेली जाँच: ${rin.palmCheckHi}", style = MaterialTheme.typography.labelSmall, color = StarlightMuted)
                  if (showEn) Text("Remedy: ${rin.remedyEn}", style = MaterialTheme.typography.bodySmall, color = AdvOkGreen)
                  if (showHi) Text("उपाय: ${rin.remedyHi}", style = MaterialTheme.typography.bodySmall, color = AdvOkGreen)
                }
              }
            }
          }

          // 5: 10-Year Vimshottari Dasha (MD -> AD -> Shukshma -> Pran)
          5 -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            VisualReportHeroPicture(
              drawableRes = R.drawable.img_vimshottari_dasha_1797777536960,
              contentDescription = "Vimshottari Dasha Banner",
              badgeText = "10-YEAR VIMSHOTTARI DASHA",
              title = "Mahadasha → Antardasha → Shukshma → Pran",
              subtitle = "Rashi, Nakshatra, Sub-Lord basis with Lal Kitab remedies",
              aspectRatio = 16f / 9f,
            )
            DashaTenYearBarCard(antars = report.tenYearDashaAntars)
            report.tenYearDashaAntars.forEachIndexed { idx, ad ->
              val isOpen = idx in expandedAntars
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = IndigoElevated,
                border = BorderStroke(1.dp, Color(ad.antarLord.colorHex).copy(alpha = 0.7f)),
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(12.dp))
                  .clickable { expandedAntars = if (isOpen) expandedAntars - idx else expandedAntars + idx },
              ) {
                Column(modifier = Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(
                      "MD ${ad.mahaLord.displayName} → AD ${ad.antarLord.displayName}",
                      style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                      color = ChampagneGold,
                      modifier = Modifier.weight(1f),
                    )
                    Icon(if (isOpen) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null, tint = ChampagneGold)
                  }
                  Text(
                    "${VimshottariDashaEngine.formatDate(ad.startMillis)} – ${VimshottariDashaEngine.formatDate(ad.endMillis)}",
                    fontFamily = JetBrainsMonoFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = TrineTeal,
                  )
                  Text(ad.rashiSubSummary, style = MaterialTheme.typography.labelSmall, color = StarlightMuted)
                  if (showEn) Text(ad.predictionEn, style = MaterialTheme.typography.bodySmall, color = StarlightIvory)
                  if (showHi) Text(ad.predictionHi, style = MaterialTheme.typography.bodySmall, color = StarlightMuted)
                  if (showEn) Text("Lal Kitab Remedy: ${ad.lalKitabRemedyEn}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = AdvOkGreen)
                  if (showHi) Text("उपाय: ${ad.lalKitabRemedyHi}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = AdvOkGreen)

                  if (isOpen && ad.shukshmaPeriods.isNotEmpty()) {
                    HorizontalDivider(color = CelestialOutline.copy(alpha = 0.5f))
                    Text("Shukshma (PD) & Pran Dasha Levels:", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = ChampagneGold)
                    ad.shukshmaPeriods.forEachIndexed { sIdx, sh ->
                      val sKey = "${idx}_$sIdx"
                      val sOpen = sKey in expandedShukshmas
                      Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MidnightSurface,
                        border = BorderStroke(0.8.dp, CelestialOutline.copy(alpha = 0.6f)),
                        modifier = Modifier
                          .fillMaxWidth()
                          .clickable { expandedShukshmas = if (sOpen) expandedShukshmas - sKey else expandedShukshmas + sKey },
                      ) {
                        Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                          Text(
                            "• Shukshma ${sh.lord.displayName} (${VimshottariDashaEngine.formatDate(sh.startMillis)} – ${VimshottariDashaEngine.formatDate(sh.endMillis)})",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = StarlightIvory,
                          )
                          Text("  ${sh.rashiSubLine}", style = MaterialTheme.typography.labelSmall, color = TrineTeal)
                          if (sOpen && sh.pranPeriods.isNotEmpty()) {
                            sh.pranPeriods.forEach { pr ->
                              Text(
                                "    ◦ Pran ${pr.lord.displayName}: ${VimshottariDashaEngine.formatDateTimeShort(pr.startMillis)} (${pr.rashiSubLine})",
                                fontFamily = JetBrainsMonoFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = StarlightMuted,
                              )
                            }
                          } else {
                            Text("  Tap to view Pran Dasha (${sh.pranPeriods.size} levels)", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                          }
                        }
                      }
                    }
                  }
                }
              }
            }
          }

          // 6: KP 120-Month Event Predictive System
          6 -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            KpTenYearTimelineChartCard(monthlyEvents = report.kpMonthlyEvents)

            val years = remember(report.kpMonthlyEvents) {
              report.kpMonthlyEvents.map { it.year }.distinct().sorted()
            }
            AdvSectionHeader("Select Forecast Year (${years.size} Years / 120 Months)")
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              years.forEach { yr ->
                FilterChip(
                  selected = selectedKpYear == yr,
                  onClick = { selectedKpYear = yr },
                  label = { Text(yr.toString(), maxLines = 1) },
                  colors = FilterChipDefaults.filterChipColors(
                    containerColor = IndigoElevated,
                    selectedContainerColor = TrineTeal,
                    selectedLabelColor = Color.White,
                  ),
                  modifier = Modifier.heightIn(min = 48.dp).testTag("kp_year_chip_$yr"),
                )
              }
            }

            AdvSectionHeader("Filter by KP Event Formula")
            val formulaChips = listOf("ALL") + AdvancedKundliEngine.KP_EVENT_FORMULAS.map { it.code }
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              formulaChips.forEach { code ->
                FilterChip(
                  selected = selectedKpFormula == code,
                  onClick = { selectedKpFormula = code },
                  label = { Text(code, maxLines = 1) },
                  colors = FilterChipDefaults.filterChipColors(
                    containerColor = IndigoElevated,
                    selectedContainerColor = ChampagneGold,
                    selectedLabelColor = Color.White,
                  ),
                  modifier = Modifier.heightIn(min = 48.dp),
                )
              }
            }

            val filteredMonths = remember(report.kpMonthlyEvents, selectedKpYear, selectedKpFormula) {
              if (selectedKpFormula == "ALL") {
                report.kpMonthlyEvents.filter { it.year == selectedKpYear }
              } else {
                report.kpMonthlyEvents.filter { ev ->
                  ev.matchedFormulas.any { it.code == selectedKpFormula }
                }
              }
            }

            Text(
              text = "Showing ${filteredMonths.size} monthly prediction(s) · Formulas: 2-7-11 (Wealth/Marriage), 2-6-10-11 (Job), 2-7-10-11 (Business), 4-11-12 (Property), 2-5-11 (Children), 4-9-11 (Education), 3-9-12 (Foreign), 1-6-8-12 / 6-8-12 (Caution).",
              style = MaterialTheme.typography.labelSmall,
              color = StarlightMuted,
            )

            filteredMonths.forEach { ev ->
              val bg = if (ev.isCaution) AdvWarnRedBg else AdvOkGreenBg
              val fg = if (ev.isCaution) AdvWarnRed else AdvOkGreen
              Surface(
                shape = RoundedCornerShape(11.dp),
                color = bg,
                border = BorderStroke(1.dp, fg.copy(alpha = 0.8f)),
                modifier = Modifier.fillMaxWidth().testTag("kp_month_card_${ev.year}_${ev.month}"),
              ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(ev.monthLabel, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = fg)
                    Text("${ev.score}% · ${ev.matchedFormulas.first().code}", fontFamily = JetBrainsMonoFamily, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = fg)
                  }
                  Text(ev.primaryEventTitle, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = Color(0xFF222222))
                  if (showEn) Text(ev.predictionEn, style = MaterialTheme.typography.labelSmall, color = Color(0xFF333333))
                  if (showHi) Text(ev.predictionHi, style = MaterialTheme.typography.labelSmall, color = Color(0xFF4A4A4A))
                  Text(
                    "Active Placidus Houses: ${ev.activeHouses.sorted().joinToString(", ")}",
                    fontFamily = JetBrainsMonoFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = fg,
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

@Composable
private fun AdvSectionHeader(text: String) {
  Text(
    text = text,
    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
    color = ChampagneGold,
    modifier = Modifier.padding(top = 4.dp),
  )
}
