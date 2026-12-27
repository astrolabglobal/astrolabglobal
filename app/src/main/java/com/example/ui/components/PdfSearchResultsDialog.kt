package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.astrology.PaymentMatchSource
import com.example.astrology.PdfMatchResult
import com.example.astrology.PdfStatementMatcher
import com.example.ui.theme.CelestialOutline
import com.example.ui.theme.CelestialOutlineSubtle
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.IndigoElevated
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.PaymentGreen
import com.example.ui.theme.PaymentGreenContainer
import com.example.ui.theme.PaymentYellow
import com.example.ui.theme.PaymentYellowContainer
import com.example.ui.theme.PaymentYellowText
import com.example.ui.theme.SquareCopper
import com.example.ui.theme.SquareCopperContainer
import com.example.ui.theme.StarlightDim
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.theme.TrineTeal
import com.example.ui.theme.TrineTealContainer

private data class MatchSourceStyle(
  val label: String,
  val background: Color,
  val accent: Color,
  val icon: ImageVector,
)

@Composable
fun PdfSearchResultsDialog(
  pdfName: String,
  result: PdfMatchResult,
  onDismiss: () -> Unit,
) {
  var manualQuery by remember { mutableStateOf("") }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(
      dismissOnBackPress = true,
      dismissOnClickOutside = false,
    ),
  ) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = MidnightSurface,
      border = BorderStroke(1.5.dp, CelestialOutline),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("pdf_search_results_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = "UPI Reference Search Results",
          style = MaterialTheme.typography.headlineMedium,
          color = StarlightIvory,
        )
        Text(
          text = "File: ${pdfName.ifBlank { "Payment PDF" }}",
          style = MaterialTheme.typography.labelSmall,
          color = ChampagneGold,
        )

        when (result) {
          is PdfMatchResult.Error -> {
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = PaymentYellowContainer,
              border = BorderStroke(1.dp, PaymentYellow),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top,
              ) {
                Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = SquareCopper, modifier = Modifier.size(18.dp))
                Text(result.message, style = MaterialTheme.typography.bodySmall, color = StarlightIvory)
              }
            }
          }

          is PdfMatchResult.Success -> {
            val matchedCount = result.items.count { it.matched }
            val duplicateCount = result.items.count { it.isDuplicate }
            val notFoundCount = result.items.count { !it.matched && !it.isDuplicate }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = PaymentGreenContainer,
                border = BorderStroke(1.dp, PaymentGreen.copy(alpha = 0.5f)),
                modifier = Modifier.weight(1f),
              ) {
                Column(modifier = Modifier.padding(10.dp)) {
                  Text(matchedCount.toString(), style = MaterialTheme.typography.titleLarge, color = PaymentGreen, fontWeight = FontWeight.Bold)
                  Text("Green", style = MaterialTheme.typography.labelSmall, color = StarlightMuted)
                }
              }
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = SquareCopperContainer,
                border = BorderStroke(1.dp, SquareCopper.copy(alpha = 0.5f)),
                modifier = Modifier.weight(1f),
              ) {
                Column(modifier = Modifier.padding(10.dp)) {
                  Text(duplicateCount.toString(), style = MaterialTheme.typography.titleLarge, color = SquareCopper, fontWeight = FontWeight.Bold)
                  Text("Red (Dup)", style = MaterialTheme.typography.labelSmall, color = StarlightMuted)
                }
              }
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = PaymentYellowContainer,
                border = BorderStroke(1.dp, PaymentYellow.copy(alpha = 0.5f)),
                modifier = Modifier.weight(1f),
              ) {
                Column(modifier = Modifier.padding(10.dp)) {
                  Text(notFoundCount.toString(), style = MaterialTheme.typography.titleLarge, color = PaymentYellowText, fontWeight = FontWeight.Bold)
                  Text("Not Found", style = MaterialTheme.typography.labelSmall, color = StarlightMuted)
                }
              }
            }

            if (result.newlyConfirmedCount > 0) {
              Text(
                text = "${result.newlyConfirmedCount} payment${if (result.newlyConfirmedCount == 1) "" else "s"} turned GREEN (first-come-first-served) and assigned serial number(s) starting from #1009.",
                style = MaterialTheme.typography.bodySmall,
                color = PaymentGreen,
                fontWeight = FontWeight.SemiBold,
              )
            }
            if (result.duplicateCount > 0) {
              Text(
                text = "${result.duplicateCount} duplicate UPI reference${if (result.duplicateCount == 1) "" else "s"} turned RED (already claimed first-come-first-served).",
                style = MaterialTheme.typography.bodySmall,
                color = SquareCopper,
                fontWeight = FontWeight.SemiBold,
              )
            }

            // Optional direct lookup inside this uploaded PDF
            OutlinedTextField(
              value = manualQuery,
              onValueChange = { manualQuery = it },
              label = { Text("Search any UPI Reference in PDF") },
              leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = ChampagneGold) },
              singleLine = true,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("pdf_manual_search_input"),
              colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ChampagneGold,
                unfocusedBorderColor = CelestialOutline,
                focusedLabelColor = ChampagneGold,
                unfocusedLabelColor = StarlightMuted,
                focusedTextColor = StarlightIvory,
                unfocusedTextColor = StarlightIvory,
                cursorColor = ChampagneGold,
              ),
            )
            if (manualQuery.trim().length >= 4) {
              val found = result.normalizedText.contains(PdfStatementMatcher.normalizeForSearch(manualQuery))
              Text(
                text = if (found) "FOUND inside PDF: ${manualQuery.trim()}" else "NOT FOUND inside PDF: ${manualQuery.trim()}",
                style = MaterialTheme.typography.labelMedium,
                color = if (found) PaymentGreen else SquareCopper,
                fontWeight = FontWeight.Bold,
              )
            }

            HorizontalDivider(color = CelestialOutlineSubtle)

            if (result.items.isEmpty()) {
              Text(
                text = "No Master DB records have a saved UPI Reference Number yet. Submit a UPI Reference Number from a package popup first, then search again.",
                style = MaterialTheme.typography.bodySmall,
                color = StarlightMuted,
              )
            } else {
              result.items.forEach { item ->
                val bg = when {
                  item.matched -> PaymentGreenContainer
                  item.isDuplicate -> SquareCopperContainer
                  else -> PaymentYellowContainer
                }
                val border = when {
                  item.matched -> PaymentGreen
                  item.isDuplicate -> SquareCopper
                  else -> PaymentYellow
                }
                val accent = when {
                  item.matched -> PaymentGreen
                  item.isDuplicate -> SquareCopper
                  else -> PaymentYellowText
                }
                val icon = when {
                  item.matched -> Icons.Default.CheckCircle
                  item.isDuplicate -> Icons.Default.Block
                  else -> Icons.Default.ErrorOutline
                }
                val badgeText = when {
                  item.matched && item.assignedSerialNumber != null -> "#${item.assignedSerialNumber} · Green"
                  item.matched -> "Matched"
                  item.isDuplicate -> "Duplicate · Red"
                  else -> "Not Found"
                }

                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = bg,
                  border = BorderStroke(1.dp, border),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Icon(
                      imageVector = icon,
                      contentDescription = null,
                      tint = accent,
                      modifier = Modifier.size(20.dp),
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                      Text(item.personName, style = MaterialTheme.typography.titleSmall, color = StarlightIvory)
                      Text("${item.packageTitle} · ${item.priceLabel}", style = MaterialTheme.typography.labelSmall, color = StarlightMuted)
                      Text(
                        text = item.referenceToken,
                        fontFamily = JetBrainsMonoFamily,
                        style = MaterialTheme.typography.labelMedium,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                      )
                      val sourceStyle = when {
                        item.matchSource == PaymentMatchSource.BOTH -> MatchSourceStyle(
                          label = "Manual Feed & PDF Uploaded File",
                          background = PaymentGreenContainer,
                          accent = PaymentGreen,
                          icon = Icons.Default.Verified,
                        )
                        item.matchSource == PaymentMatchSource.MANUAL_FEED -> MatchSourceStyle(
                          label = "Matched with Manual Feed Data",
                          background = TrineTealContainer,
                          accent = TrineTeal,
                          icon = Icons.Default.EditNote,
                        )
                        item.matchSource == PaymentMatchSource.PDF_UPLOAD -> MatchSourceStyle(
                          label = "Matched from PDF Uploaded File",
                          background = GoldContainer,
                          accent = ChampagneGold,
                          icon = Icons.Default.PictureAsPdf,
                        )
                        item.alreadyConfirmed -> MatchSourceStyle(
                          label = "Previously Confirmed",
                          background = IndigoElevated,
                          accent = StarlightMuted,
                          icon = Icons.Default.CheckCircle,
                        )
                        else -> MatchSourceStyle(
                          label = "Not Matched (Manual / PDF)",
                          background = IndigoElevated,
                          accent = StarlightDim,
                          icon = Icons.Default.ErrorOutline,
                        )
                      }
                      Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = sourceStyle.background,
                        border = BorderStroke(
                          0.8.dp,
                          sourceStyle.accent.copy(alpha = 0.5f),
                        ),
                        modifier = Modifier.testTag("match_source_${item.entryId}"),
                      ) {
                        Row(
                          modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                          verticalAlignment = Alignment.CenterVertically,
                          horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                          Icon(
                            imageVector = sourceStyle.icon,
                            contentDescription = null,
                            tint = sourceStyle.accent,
                            modifier = Modifier.size(13.dp),
                          )
                          Text(
                            text = sourceStyle.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = sourceStyle.accent,
                            fontWeight = FontWeight.SemiBold,
                          )
                        }
                      }
                    }
                    Text(
                      text = badgeText,
                      style = MaterialTheme.typography.labelSmall,
                      color = accent,
                      fontWeight = FontWeight.Bold,
                    )
                  }
                }
              }
            }
          }
        }

        Surface(
          shape = RoundedCornerShape(10.dp),
          color = IndigoElevated,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "Verification matches text extracted locally from your uploaded PDF statement. Always cross-check credit amounts in your bank account.",
            style = MaterialTheme.typography.labelSmall,
            color = StarlightDim,
            modifier = Modifier.padding(10.dp),
          )
        }

        TextButton(
          onClick = onDismiss,
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        ) {
          Text("Close", color = ChampagneGold)
        }
      }
    }
  }
}
