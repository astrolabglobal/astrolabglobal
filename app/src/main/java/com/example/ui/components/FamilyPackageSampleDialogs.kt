package com.example.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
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
import kotlinx.coroutines.launch

private val PdfPaperWhite = Color(0xFFFFFEFA)
private val PdfCrimson = Color(0xFFC62828)
private val PdfBorderGray = Color(0xFFD5D9E2)
private val PdfRedBg = Color(0xFFFFEBEE)

/**
 * Bilingual real multi-page PDF "SAMPLE FILE" preview popup shown when a non-qualified user clicks
 * Kundli, Vastu, Palmistry, or Numerology. Displays the exact newly uploaded sample PDF pages
 * rendered from `app/src/main/assets/website/images/<prefix>-sample-<page>.jpg`.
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
  val context = LocalContext.current
  val listState = rememberLazyListState()
  val scope = rememberCoroutineScope()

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
  val assetPrefix = when (type) {
    SampleReportType.KUNDLI -> "kundli"
    SampleReportType.VASTU -> "vastu"
    SampleReportType.PALMISTRY -> "palmistry"
    SampleReportType.NUMEROLOGY -> "numerology"
  }
  val pageCount = when (type) {
    SampleReportType.KUNDLI -> 6
    SampleReportType.VASTU -> 17
    SampleReportType.PALMISTRY -> 9
    SampleReportType.NUMEROLOGY -> 38
  }
  val fileName = when (type) {
    SampleReportType.KUNDLI -> "sample_kundli.pdf"
    SampleReportType.VASTU -> "sample_vastu.pdf"
    SampleReportType.PALMISTRY -> "samplepalmistry.pdf"
    SampleReportType.NUMEROLOGY -> "samplenumerology.pdf"
  }
  val headerIcon = when (type) {
    SampleReportType.PALMISTRY -> Icons.Default.PanTool
    SampleReportType.NUMEROLOGY -> Icons.Default.Calculate
    else -> Icons.Default.AutoAwesome
  }
  val pages = remember(assetPrefix, pageCount) { (1..pageCount).toList() }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = ObsidianNight,
      border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.85f)),
      modifier = Modifier
        .fillMaxWidth(0.95f)
        .heightIn(max = 760.dp)
        .padding(vertical = 12.dp)
        .testTag(dialogTag),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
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
                text = "${type.titleHi} · $pageCount Pages",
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
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFFFFAB91), modifier = Modifier.size(15.dp))
              Text(
                text = "SAMPLE PREVIEW · Actual PDF Locked Until Qualified",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = Color(0xFFFFCCBC),
              )
            }
            Text(
              text = "${FamilyPackageEngine.ELIGIBILITY_MESSAGE_EN} (${eligibility.bestWindowCount}/${FamilyPackageEngine.REQUIRED_PACKAGE_COUNT})",
              style = MaterialTheme.typography.bodySmall,
              fontSize = 11.sp,
              color = Color(0xFFFFE0D6),
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        // Real multi-page uploaded PDF viewer sheet
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = PdfPaperWhite,
          border = BorderStroke(1.5.dp, PdfBorderGray),
          shadowElevation = 6.dp,
          modifier = Modifier
            .fillMaxWidth()
            .weight(1f, fill = false)
            .heightIn(min = 240.dp, max = 460.dp)
            .testTag("sample_pdf_document_sheet"),
        ) {
          Column(modifier = Modifier.fillMaxSize()) {
            // Top PDF file toolbar strip
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF263238))
                .padding(horizontal = 10.dp, vertical = 7.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Surface(
                shape = RoundedCornerShape(5.dp),
                color = PdfCrimson,
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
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
                text = "$pageCount Pages",
                fontFamily = JetBrainsMonoFamily,
                fontSize = 10.sp,
                color = Color(0xFFB0BEC5),
              )
            }

            // Prominent "SAMPLE FILE" stamp heading
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .background(PdfRedBg)
                .border(BorderStroke(1.dp, PdfCrimson.copy(alpha = 0.55f)))
                .padding(vertical = 5.dp, horizontal = 10.dp)
                .testTag("sample_pdf_file_heading"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = "★  SAMPLE FILE · नमूना फ़ाइल  ★",
                fontFamily = JetBrainsMonoFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                color = PdfCrimson,
                letterSpacing = 0.8.sp,
                textAlign = TextAlign.Center,
              )
            }

            // Quick page-jump chips
            LazyRow(
              modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFF3EFE8))
                .padding(horizontal = 8.dp, vertical = 4.dp),
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              items(pages) { p ->
                Box(
                  contentAlignment = Alignment.Center,
                  modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.White)
                    .border(1.dp, Color(0xFFC4BDB6), RoundedCornerShape(8.dp))
                    .clickable { scope.launch { listState.animateScrollToItem(p - 1) } }
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                ) {
                  Text(
                    text = "$p",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2B1810),
                  )
                }
              }
            }

            // Scrollable rendered PDF pages
            LazyColumn(
              state = listState,
              modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color(0xFFEDE6DA)),
              contentPadding = PaddingValues(8.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              items(pages) { pageNum ->
                val bmp = remember(assetPrefix, pageNum) {
                  runCatching {
                    context.assets.open("website/images/$assetPrefix-sample-$pageNum.jpg").use {
                      BitmapFactory.decodeStream(it)?.asImageBitmap()
                    }
                  }.getOrNull()
                }
                Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = Color.White,
                  shadowElevation = 2.dp,
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (bmp != null) {
                      Image(
                        bitmap = bmp,
                        contentDescription = "${type.titleEn} page $pageNum",
                        contentScale = ContentScale.FillWidth,
                        modifier = Modifier.fillMaxWidth(),
                      )
                    } else {
                      Box(
                        modifier = Modifier
                          .fillMaxWidth()
                          .height(120.dp),
                        contentAlignment = Alignment.Center,
                      ) {
                        Text(
                          text = "Page $pageNum preview unavailable",
                          color = Color(0xFF6D4C41),
                          fontSize = 12.sp,
                        )
                      }
                    }
                    Text(
                      text = "Page $pageNum of $pageCount",
                      style = MaterialTheme.typography.labelSmall,
                      color = Color(0xFF6D4C41),
                      modifier = Modifier.padding(vertical = 4.dp),
                    )
                  }
                }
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
