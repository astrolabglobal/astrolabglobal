package com.example.ui.components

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Verified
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.astrology.FamilyPackageEligibility
import com.example.astrology.FamilyPackageEngine
import com.example.astrology.SampleReportType
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.CelestialOutline
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.IndigoElevated
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.PaymentGreen
import com.example.ui.theme.PaymentGreenContainer
import com.example.ui.theme.SquareCopper
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.TrineTeal

private val PdfPaperWhite = Color(0xFFFFFEFA)
private val PdfInkDark = Color(0xFF1F2433)
private val PdfInkMuted = Color(0xFF535B6E)
private val PdfCrimson = Color(0xFFC62828)
private val PdfBorderGray = Color(0xFFD5D9E2)
private val PdfSectionBg = Color(0xFFF3F5FA)
private val PdfGreenBg = Color(0xFFE8F5E9)
private val PdfGreenText = Color(0xFF1B5E20)
private val PdfRedBg = Color(0xFFFFEBEE)

/**
 * Bilingual realistic PDF "SAMPLE FILE" preview popup shown when a non-qualified user clicks
 * 1st pt (Weak Kundli), 2nd pt (Weak Vastu), Palmistry, or Numerology. Displays a formatted
 * document sheet mimicking an actually generated PDF output with prominent SAMPLE FILE header.
 * No download button is included.
 */
@Composable
fun SampleReportPopupDialog(
  type: SampleReportType,
  isAdminMode: Boolean,
  eligibility: FamilyPackageEligibility,
  onOpenFullTool: () -> Unit,
  onDismiss: () -> Unit,
) {
  val accentColor = when (type) {
    SampleReportType.KUNDLI -> ChampagneGold
    SampleReportType.VASTU -> TrineTeal
    SampleReportType.PALMISTRY -> Color(0xFF5C6BC0)
    SampleReportType.NUMEROLOGY -> Color(0xFF8E24AA)
  }
  val dialogTag = when (type) {
    SampleReportType.KUNDLI -> "sample_report_dialog_kundli"
    SampleReportType.VASTU -> "sample_report_dialog_vastu"
    SampleReportType.PALMISTRY -> "sample_report_dialog_palmistry"
    SampleReportType.NUMEROLOGY -> "sample_report_dialog_numerology"
  }
  val fileName = when (type) {
    SampleReportType.KUNDLI -> "SAMPLE_Weak_Kundli_Report.pdf"
    SampleReportType.VASTU -> "SAMPLE_Weak_Vastu_16_32_Audit.pdf"
    SampleReportType.PALMISTRY -> "SAMPLE_Palmistry_Lal_Kitab.pdf"
    SampleReportType.NUMEROLOGY -> "SAMPLE_Numerology_LoShu_Grid.pdf"
  }
  val headerIcon = when (type) {
    SampleReportType.PALMISTRY -> Icons.Default.PanTool
    SampleReportType.NUMEROLOGY -> Icons.Default.Calculate
    else -> Icons.Default.AutoAwesome
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = ObsidianNight,
      border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.85f)),
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 18.dp)
        .testTag(dialogTag),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        // Viewer chrome header bar
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = headerIcon,
              contentDescription = null,
              tint = accentColor,
              modifier = Modifier.size(22.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = type.titleEn,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = StarlightIvory,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = type.titleHi,
                style = MaterialTheme.typography.bodySmall,
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
          IconButton(
            onClick = onDismiss,
            modifier = Modifier.testTag("close_sample_report_button"),
          ) {
            Icon(Icons.Default.Close, contentDescription = "Close sample report", tint = StarlightMuted)
          }
        }

        // Eligibility lock notice banner
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = Color(0xFF3E2218),
          border = BorderStroke(1.2.dp, SquareCopper),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("sample_report_eligibility_banner"),
        ) {
          Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFFFFAB91), modifier = Modifier.size(16.dp))
              Text(
                text = "SAMPLE PREVIEW · Actual PDF Locked Until Qualified",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = Color(0xFFFFCCBC),
              )
            }
            Text(
              text = FamilyPackageEngine.ELIGIBILITY_MESSAGE_EN,
              style = MaterialTheme.typography.bodySmall,
              color = Color(0xFFFFE0D6),
            )
            Text(
              text = FamilyPackageEngine.ELIGIBILITY_MESSAGE_HI,
              style = MaterialTheme.typography.bodySmall,
              color = Color(0xFFFFCCBC),
            )
            Text(
              text = "Your Progress (3M+ within 24h): ${eligibility.bestWindowCount} / ${FamilyPackageEngine.REQUIRED_PACKAGE_COUNT} packages",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              color = if (eligibility.isQualified) PaymentGreen else ChampagneGold,
            )
          }
        }

        // Realistic generated PDF document viewer sheet
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = PdfPaperWhite,
          border = BorderStroke(1.5.dp, PdfBorderGray),
          shadowElevation = 6.dp,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("sample_pdf_document_sheet"),
        ) {
          Column(modifier = Modifier.fillMaxWidth()) {
            // Top PDF file toolbar strip
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF263238))
                .padding(horizontal = 10.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Surface(
                shape = RoundedCornerShape(5.dp),
                color = PdfCrimson,
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                  Icon(
                    imageVector = Icons.Default.PictureAsPdf,
                    contentDescription = "PDF file",
                    tint = Color.White,
                    modifier = Modifier.size(13.dp),
                  )
                  Text(
                    text = "PDF",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    fontFamily = JetBrainsMonoFamily,
                  )
                }
              }
              Text(
                text = fileName,
                fontFamily = JetBrainsMonoFamily,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
              )
              Text(
                text = "Pg 1",
                fontFamily = JetBrainsMonoFamily,
                fontSize = 10.sp,
                color = Color(0xFFB0BEC5),
              )
            }

            // Prominent "SAMPLE FILE" stamp heading directly on the document
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .background(PdfRedBg)
                .border(BorderStroke(1.dp, PdfCrimson.copy(alpha = 0.55f)))
                .padding(vertical = 7.dp, horizontal = 12.dp)
                .testTag("sample_pdf_file_heading"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = "★  SAMPLE FILE · नमूना फ़ाइल  ★",
                fontFamily = JetBrainsMonoFamily,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = PdfCrimson,
                letterSpacing = 1.1.sp,
                textAlign = TextAlign.Center,
              )
            }

            // White PDF page content body
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(9.dp),
            ) {
              // Official Astrolab△E PDF letterhead
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                AstrolabTriangleBrandMark(
                  textColor = Color(0xFF2B1810),
                  triangleColor = PdfCrimson,
                  letterInTriangleColor = Color.White,
                  sloganColor = Color(0xFF7B4A12),
                  wordFontSize = 16.sp,
                  triangleSize = 20.dp,
                  letterFontSize = 9.5.sp,
                  sloganFontSize = 9.sp,
                )
                Column(horizontalAlignment = Alignment.End) {
                  Text(
                    text = "REF: ASTRO-SAMPLE-001",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = PdfInkMuted,
                  )
                  Text(
                    text = "STATUS: DEMO OUTPUT",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = PdfCrimson,
                  )
                }
              }
              HorizontalDivider(color = accentColor, thickness = 1.5.dp)

              // Report document title & metadata strip
              PdfMetaBox(
                reportHeading = when (type) {
                  SampleReportType.KUNDLI -> "WEAK KUNDLI & REMEDIAL REPORT (SAMPLE)"
                  SampleReportType.VASTU -> "WEAK VASTU 16-DIRECTION & 32-ENTRY AUDIT (SAMPLE)"
                  SampleReportType.PALMISTRY -> "PALMISTRY & LAL KITAB HASTA SHASTRA REPORT (SAMPLE)"
                  SampleReportType.NUMEROLOGY -> "NUMEROLOGY, LIFE PATH & LO SHU GRID REPORT (SAMPLE)"
                },
                clientLine = "Client: Sample Family Record  |  Output: Generated PDF Format",
              )

              // Detailed formatted PDF body matching each report type
              when (type) {
                SampleReportType.KUNDLI -> KundliSamplePreviewBody()
                SampleReportType.VASTU -> VastuSamplePreviewBody()
                SampleReportType.PALMISTRY -> PalmistrySamplePreviewBody()
                SampleReportType.NUMEROLOGY -> NumerologySamplePreviewBody()
              }

              // PDF page footer
              HorizontalDivider(color = PdfBorderGray, thickness = 1.dp)
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "Astrolab△E Official Output · SAMPLE FILE",
                  fontSize = 8.5.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = PdfInkMuted,
                )
                Text(
                  text = "Page 1 of 4",
                  fontFamily = JetBrainsMonoFamily,
                  fontSize = 8.5.sp,
                  color = PdfInkMuted,
                )
              }
            }
          }
        }

        // Note: NO Download button here — strictly removed until qualified.
        HorizontalDivider(color = CelestialOutline.copy(alpha = 0.4f))

        if (isAdminMode || eligibility.isReportGenerated) {
          Button(
            onClick = onOpenFullTool,
            colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = ObsidianNight),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 48.dp)
              .testTag("sample_report_open_full_button"),
          ) {
            Icon(Icons.Default.Verified, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = if (isAdminMode) "Open Full Checker (Admin Mode)" else "Open Unlocked Full Checker",
              fontWeight = FontWeight.Bold,
            )
          }
        }

        OutlinedButton(
          onClick = onDismiss,
          border = BorderStroke(1.dp, AntiqueBrass.copy(alpha = 0.7f)),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("sample_report_close_footer_button"),
        ) {
          Text("Close Sample File", color = ChampagneGold, fontWeight = FontWeight.SemiBold)
        }
      }
    }
  }
}

@Composable
private fun PdfMetaBox(
  reportHeading: String,
  clientLine: String,
) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(8.dp))
      .background(PdfSectionBg)
      .border(1.dp, PdfBorderGray, RoundedCornerShape(8.dp))
      .padding(horizontal = 10.dp, vertical = 7.dp),
    verticalArrangement = Arrangement.spacedBy(2.dp),
  ) {
    Text(
      text = reportHeading,
      fontSize = 11.sp,
      fontWeight = FontWeight.ExtraBold,
      color = PdfInkDark,
    )
    Text(
      text = clientLine,
      fontSize = 9.5.sp,
      fontWeight = FontWeight.Medium,
      color = PdfInkMuted,
    )
  }
}

@Composable
private fun PdfTableRow(
  col1: String,
  col2: String,
  status: String,
  isGood: Boolean,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .background(if (isGood) PdfGreenBg else PdfRedBg)
      .padding(horizontal = 8.dp, vertical = 5.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(col1, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PdfInkDark)
      Text(col2, fontSize = 9.sp, color = PdfInkMuted)
    }
    Spacer(modifier = Modifier.width(6.dp))
    Text(
      text = status,
      fontFamily = JetBrainsMonoFamily,
      fontSize = 9.sp,
      fontWeight = FontWeight.ExtraBold,
      color = if (isGood) PdfGreenText else PdfCrimson,
    )
  }
}

@Composable
private fun KundliSamplePreviewBody() {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    PdfSectionCard(
      title = "1. 9 Planets · Bhavas · Nakshatra Sub-Lord Table",
      badge = "SAMPLE FILE",
    ) {
      PdfTableRow(
        col1 = "Jupiter (Guru) · 9th Bhava",
        col2 = "Rohini Nakshatra · Sub-Lord: Moon",
        status = "GREEN",
        isGood = true,
      )
      PdfTableRow(
        col1 = "Saturn (Shani) · 6th Bhava",
        col2 = "Pushya Nakshatra · Sub-Lord: Rahu",
        status = "RED",
        isGood = false,
      )
      PdfTableRow(
        col1 = "Rahu · 1st Bhava (Lagna)",
        col2 = "Ardra Nakshatra · Overthinking & swings",
        status = "RED",
        isGood = false,
      )
    }
    PdfTextSectionCard(
      title = "2. Vimshottari Dasha · Varshaphal · Transits",
      badge = "SAMPLE",
      lines = listOf(
        "• Current Dasha: Jupiter–Saturn–Mercury–Venus (Shukshma) — disciplined cashflow required.",
        "• Varshaphal Muntha in 8th House — avoid risky short-term debt this year.",
        "• Transit Saturn over 10th House — heavy effort followed by stable growth.",
      ),
    )
    PdfTextSectionCard(
      title = "3. Suggested Lal Kitab Remedies / लाल किताब उपाय",
      badge = "SAMPLE",
      lines = listOf(
        "• Shani (शनि): Shadow donation (chhaya daan) in mustard oil bowl on Saturday.",
        "• Rahu (राहु): Keep a solid square silver piece in wallet & feed birds bajra.",
      ),
    )
  }
}

@Composable
private fun VastuSamplePreviewBody() {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    PdfSectionCard(
      title = "1. 16 Directions & 32 Entry Compass Audit",
      badge = "SAMPLE FILE",
    ) {
      PdfTableRow(
        col1 = "Main Entry (182° · S5 Yama)",
        col2 = "Financial outflow & restlessness",
        status = "RED",
        isGood = false,
      )
      PdfTableRow(
        col1 = "Toilet Seat (42° · NE Ishanya)",
        col2 = "Clarity & health defect zone",
        status = "RED",
        isGood = false,
      )
      PdfTableRow(
        col1 = "Kitchen Burner (136° · SE Agneya)",
        col2 = "Optimal digestive & wealth fire",
        status = "GREEN",
        isGood = true,
      )
      PdfTableRow(
        col1 = "Bed Placement (224° · SW Nairutya)",
        col2 = "Deep rest & family stability",
        status = "GREEN",
        isGood = true,
      )
    }
    PdfTextSectionCard(
      title = "2. Remedies List (Vedic · MahaVastu · Feng Shui)",
      badge = "SAMPLE",
      lines = listOf(
        "• Entry S5: 2 pcs brass/copper Vastu strip + Virtual Entry Opener + Brass Swastik.",
        "• Toilet NE: 2 pcs 9-Triangle Pyramid plate (zone color) + Metal Helix.",
        "• Best Compass Zones → Entry: N4/E4 | Burner: SE/SSE | Toilet: SSW/WNW.",
      ),
    )
  }
}

@Composable
private fun PalmistrySamplePreviewBody() {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    PdfSectionCard(
      title = "1. Major Lines & Lal Kitab Khane 1–12 Mapping",
      badge = "SAMPLE FILE",
    ) {
      PdfTableRow(
        col1 = "Jupiter Mount (Khana 1 & 9)",
        col2 = "Raised mount · Leadership & blessings",
        status = "GREEN",
        isGood = true,
      )
      PdfTableRow(
        col1 = "Saturn Zone (Khana 8 & 10)",
        col2 = "Mild vertical break · Patience advised",
        status = "RED",
        isGood = false,
      )
      PdfTableRow(
        col1 = "Life & Heart Lines",
        col2 = "Steady arc wrapping Venus · Loyal bonds",
        status = "GREEN",
        isGood = true,
      )
    }
    PdfTextSectionCard(
      title = "2. Manibandh (Wrist Bracelets) & Remedies",
      badge = "SAMPLE",
      lines = listOf(
        "• 1st unbroken bracelet signals strong stamina; 2nd line shows steady income growth.",
        "• Remedy / उपाय: Saffron tilak on Thursday & water plants in North-East.",
      ),
    )
  }
}

@Composable
private fun NumerologySamplePreviewBody() {
  val loShuCells = listOf(
    listOf("4" to "✓", "9" to "✓", "2" to "—"),
    listOf("3" to "✓", "5" to "—", "7" to "✓"),
    listOf("8" to "✓", "1" to "✓", "6" to "✓"),
  )
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      PdfNumberBadge("DRIVER", "3", Color(0xFF6A1B9A), Modifier.weight(1f))
      PdfNumberBadge("CONDUCTOR", "6", Color(0xFF00695C), Modifier.weight(1f))
      PdfNumberBadge("KUA NO.", "8", Color(0xFFC62828), Modifier.weight(1f))
    }

    PdfSectionCard(
      title = "1. Sample Lo Shu Grid (3 × 3 Energy Matrix)",
      badge = "SAMPLE FILE",
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        loShuCells.forEach { row ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            row.forEach { (num, mark) ->
              val present = mark == "✓"
              Box(
                modifier = Modifier
                  .weight(1f)
                  .clip(RoundedCornerShape(6.dp))
                  .background(if (present) PdfGreenBg else PdfRedBg)
                  .border(1.dp, if (present) Color(0xFF81C784) else Color(0xFFEF9A9A), RoundedCornerShape(6.dp))
                  .padding(vertical = 7.dp),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = if (present) "$num  ✓" else "$num  (Missing)",
                  fontFamily = JetBrainsMonoFamily,
                  fontSize = 10.sp,
                  fontWeight = FontWeight.ExtraBold,
                  color = if (present) PdfGreenText else PdfCrimson,
                )
              }
            }
          }
        }
      }
    }

    PdfTextSectionCard(
      title = "2. Name, Mobile Number & Remedies Preview",
      badge = "SAMPLE",
      lines = listOf(
        "• Missing Numbers (2, 5): Emotional balance & stability remedies recommended.",
        "• Lucky Name Total: 23 / 32 / 41 (Mercury vibration) · Lucky Colors: Yellow & Green.",
        "• Mobile Ending Harmony: Prefer digits totaling 5 or 6; avoid 8–4 clashes.",
      ),
    )
  }
}

@Composable
private fun PdfNumberBadge(
  label: String,
  value: String,
  tint: Color,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .clip(RoundedCornerShape(8.dp))
      .background(tint.copy(alpha = 0.10f))
      .border(1.dp, tint.copy(alpha = 0.65f), RoundedCornerShape(8.dp))
      .padding(vertical = 6.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(label, fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = tint)
    Text(
      value,
      fontFamily = JetBrainsMonoFamily,
      fontSize = 16.sp,
      fontWeight = FontWeight.ExtraBold,
      color = PdfInkDark,
    )
  }
}

@Composable
private fun PdfSectionCard(
  title: String,
  badge: String,
  content: @Composable () -> Unit,
) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(10.dp))
      .border(1.dp, PdfBorderGray, RoundedCornerShape(10.dp))
      .background(PdfPaperWhite),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .background(PdfSectionBg)
        .padding(horizontal = 8.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = title,
        fontSize = 10.sp,
        fontWeight = FontWeight.ExtraBold,
        color = PdfInkDark,
        modifier = Modifier.weight(1f),
      )
      Spacer(modifier = Modifier.width(6.dp))
      Surface(shape = RoundedCornerShape(5.dp), color = PdfCrimson.copy(alpha = 0.12f)) {
        Text(
          text = badge,
          fontSize = 8.sp,
          fontWeight = FontWeight.ExtraBold,
          color = PdfCrimson,
          modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
        )
      }
    }
    Column(
      modifier = Modifier.padding(6.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      content()
    }
  }
}

@Composable
private fun PdfTextSectionCard(
  title: String,
  badge: String,
  lines: List<String>,
) {
  PdfSectionCard(title = title, badge = badge) {
    lines.forEach { line ->
      Text(
        text = line,
        fontSize = 9.5.sp,
        lineHeight = 13.5.sp,
        color = PdfInkDark,
        modifier = Modifier.padding(horizontal = 2.dp, vertical = 1.dp),
      )
    }
  }
}

/**
 * Compact card displayed inside the client Home Group ID card showing progress toward the
 * 5-package (3M+ within 24h) Family Pack. Locks the 5 records visually until the user clicks
 * "Generate Kundli / Vastu Report with Remedies (+ Bonus Palmistry)".
 */
@Composable
fun FamilyPackageGeneratorCard(
  eligibility: FamilyPackageEligibility,
  onGenerateReports: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val isLocked = eligibility.isRecordsLocked
  val isDone = eligibility.isReportGenerated
  val cardBg = when {
    isDone -> PaymentGreenContainer.copy(alpha = 0.8f)
    isLocked -> Color(0xFFFFF3E0)
    else -> IndigoElevated.copy(alpha = 0.08f)
  }
  val borderColor = when {
    isDone -> PaymentGreen
    isLocked -> SquareCopper
    else -> AntiqueBrass.copy(alpha = 0.6f)
  }

  Surface(
    shape = RoundedCornerShape(14.dp),
    color = cardBg,
    border = BorderStroke(1.2.dp, borderColor),
    modifier = modifier
      .fillMaxWidth()
      .testTag("family_package_card"),
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "Family Package (5 × 3M+ / 24h)",
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = Color(0xFF2B1810),
        )
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = when {
            isDone -> PaymentGreen
            isLocked -> SquareCopper
            else -> AntiqueBrass
          },
        ) {
          Text(
            text = when {
              isDone -> "UNLOCKED"
              isLocked -> "LOCKED"
              else -> "${eligibility.bestWindowCount}/5"
            },
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }
      }

      when {
        isLocked -> {
          Text(
            text = "5 qualifying packages detected within 24 hours! Record details are LOCKED until you generate the report.",
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = Color(0xFFBF360C),
          )
          eligibility.qualifyingEntries.forEachIndexed { idx, entry ->
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              modifier = Modifier.testTag("family_locked_record_$idx"),
            ) {
              Icon(Icons.Default.Lock, contentDescription = "Locked", tint = SquareCopper, modifier = Modifier.size(14.dp))
              Text(
                text = "Package #${idx + 1} · ${entry.packageTitle} (Locked until generated)",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF4E342E),
              )
            }
          }
          Button(
            onClick = onGenerateReports,
            colors = ButtonDefaults.buttonColors(containerColor = PaymentGreen, contentColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 48.dp)
              .testTag("generate_family_package_reports_button"),
          ) {
            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Generate Kundli/Vastu Report + Bonus Palmistry",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            )
          }
        }
        isDone -> {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Default.Verified, contentDescription = null, tint = PaymentGreen, modifier = Modifier.size(18.dp))
            Text(
              text = "Reports generated & saved! 5 Family Pack records unlocked + Bonus Palmistry Report saved.",
              style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
              color = Color(0xFF1B5E20),
            )
          }
        }
        else -> {
          Text(
            text = "Purchase 5 packages of 3 Months or above within 24 hours (${eligibility.bestWindowCount}/5) to unlock Full Kundli/Vastu Report with Remedies + BONUS Palmistry Report.",
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF5D4037),
          )
        }
      }
    }
  }
}
