package com.example.ui.components

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Label
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import com.example.astrology.A4StickerSheetGenerator
import com.example.astrology.BirthChartMeta
import com.example.astrology.SolutionClockCalculator
import com.example.astrology.StickerExportFormat
import com.example.astrology.StickerFilter
import com.example.astrology.StickerLabelItem
import com.example.data.VastuRecordEntity
import com.example.data.WaitingListEntity
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val StickerTanFill = Color(0xFFD8B88C)
private val StickerTanBorder = Color(0xFF7A5230)
private val StickerInkDark = Color(0xFF2B1810)
private val StickerInkMuted = Color(0xFF543822)
private val StickerKundliBadge = Color(0xFF6D3B16)
private val StickerVastuBadge = Color(0xFF2E5E4E)

/**
 * Admin Master DB dialog displaying a live A4 24-label (3×8) tan sticker sheet
 * ordered by Group User ID and Confirmed click timestamp.
 * Exports directly as JPEG image, PDF, or Word (.doc HTML) via FileProvider.
 */
@Composable
fun A4StickerLabelDialog(
  entries: List<WaitingListEntity>,
  savedCharts: List<BirthChartMeta>,
  vastuRecords: List<VastuRecordEntity>,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var selectedFilter by remember { mutableStateOf(StickerFilter.ALL) }
  var pageIndex by remember { mutableIntStateOf(0) }
  var isExporting by remember { mutableStateOf(false) }

  val labels = remember(entries, savedCharts, vastuRecords, selectedFilter) {
    A4StickerSheetGenerator.buildLabels(entries, savedCharts, vastuRecords, selectedFilter)
  }
  val pages = remember(labels) { A4StickerSheetGenerator.chunkPages(labels) }
  val safePageIdx = pageIndex.coerceIn(0, (pages.size - 1).coerceAtLeast(0))
  val currentPageLabels = pages[safePageIdx]

  fun exportFormat(format: StickerExportFormat) {
    if (labels.isEmpty()) {
      Toast.makeText(context, "No records to export as labels.", Toast.LENGTH_SHORT).show()
      return
    }
    isExporting = true
    scope.launch {
      val result = withContext(Dispatchers.IO) {
        runCatching {
          val suffix = "${selectedFilter.label}_${System.currentTimeMillis()}"
          val bytes = when (format) {
            StickerExportFormat.JPEG -> A4StickerSheetGenerator.renderJpegPageBytes(
              currentPageLabels,
              safePageIdx,
              pages.size,
            )
            StickerExportFormat.PDF -> A4StickerSheetGenerator.renderPdfBytes(labels)
            StickerExportFormat.WORD -> A4StickerSheetGenerator.renderWordHtmlBytes(labels, selectedFilter)
          }
          val fileName = if (format == StickerExportFormat.JPEG) {
            "Astrolabe_A4_Labels_P${safePageIdx + 1}_$suffix.${format.extension}"
          } else {
            "Astrolabe_A4_Labels_$suffix.${format.extension}"
          }
          A4StickerSheetGenerator.writeExportToCache(context, fileName, bytes)
        }
      }
      isExporting = false
      result.onSuccess { file ->
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
          type = format.mimeType
          putExtra(Intent.EXTRA_STREAM, uri)
          addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        runCatching {
          context.startActivity(Intent.createChooser(shareIntent, "Save / Share ${format.label}"))
        }.onFailure {
          Toast.makeText(context, "Saved: ${file.name}", Toast.LENGTH_LONG).show()
        }
      }.onFailure { err ->
        Toast.makeText(context, "Export failed: ${err.message}", Toast.LENGTH_LONG).show()
      }
    }
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = MidnightSurface,
      border = BorderStroke(1.6.dp, StickerTanBorder),
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 18.dp)
        .testTag("a4_sticker_label_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(Icons.Default.Label, contentDescription = null, tint = StickerTanFill, modifier = Modifier.size(24.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "A4 24-Label Sticker Sheet",
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
              color = StarlightIvory,
            )
            Text(
              text = "${labels.size} labels · ${pages.size} A4 page(s) · Tan Color · Group ID & Confirmed Time",
              style = MaterialTheme.typography.labelSmall,
              color = StarlightMuted,
            )
          }
          IconButton(onClick = onDismiss) {
            Icon(Icons.Default.Close, contentDescription = "Close labels", tint = StarlightMuted)
          }
        }

        // Filter chips: All / Kundli / Vastu
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          StickerFilter.entries.forEach { filter ->
            FilterChip(
              selected = selectedFilter == filter,
              onClick = {
                selectedFilter = filter
                pageIndex = 0
              },
              label = { Text(filter.label, style = MaterialTheme.typography.labelMedium) },
              modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("sticker_filter_${filter.name.lowercase()}"),
            )
          }
        }

        // Download buttons: JPEG / PDF / Word
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          StickerExportFormat.entries.forEach { fmt ->
            Button(
              onClick = { exportFormat(fmt) },
              enabled = !isExporting,
              colors = ButtonDefaults.buttonColors(
                containerColor = StickerTanBorder,
                contentColor = Color.White,
              ),
              shape = RoundedCornerShape(10.dp),
              contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("sticker_export_${fmt.name.lowercase()}_button"),
            ) {
              Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(14.dp))
              Spacer(modifier = Modifier.size(3.dp))
              Text(fmt.label.substringBefore(" "), style = MaterialTheme.typography.labelMedium, maxLines = 1)
            }
          }
        }

        // Page navigation
        if (pages.size > 1) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            OutlinedButton(
              onClick = { pageIndex = (safePageIdx - 1).coerceAtLeast(0) },
              enabled = safePageIdx > 0,
              modifier = Modifier.heightIn(min = 48.dp),
            ) {
              Icon(Icons.Default.ChevronLeft, contentDescription = "Previous page")
              Text("Prev")
            }
            Text(
              text = "A4 Sheet ${safePageIdx + 1} / ${pages.size}",
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
              color = ChampagneGold,
            )
            OutlinedButton(
              onClick = { pageIndex = (safePageIdx + 1).coerceAtMost(pages.lastIndex) },
              enabled = safePageIdx < pages.lastIndex,
              modifier = Modifier.heightIn(min = 48.dp),
            ) {
              Text("Next")
              Icon(Icons.Default.ChevronRight, contentDescription = "Next page")
            }
          }
        }

        // Live Tan A4 3×8 (24-Label) Sheet Preview
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = Color.White,
          border = BorderStroke(1.2.dp, StickerTanBorder),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("a4_sticker_grid_preview"),
        ) {
          Column(
            modifier = Modifier.padding(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            for (r in 0 until A4StickerSheetGenerator.ROWS) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                for (c in 0 until A4StickerSheetGenerator.COLS) {
                  val item = currentPageLabels.getOrNull(r * A4StickerSheetGenerator.COLS + c)
                  TanStickerCell(
                    item = item,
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

@Composable
private fun TanStickerCell(
  item: StickerLabelItem?,
  modifier: Modifier = Modifier,
) {
  if (item == null) {
    Box(
      modifier = modifier
        .heightIn(min = 66.dp)
        .background(Color(0xFFF6EFE6), RoundedCornerShape(4.dp))
        .border(0.8.dp, Color(0xFFC5AE92), RoundedCornerShape(4.dp)),
    )
    return
  }

  Column(
    modifier = modifier
      .heightIn(min = 66.dp)
      .background(StickerTanFill, RoundedCornerShape(4.dp))
      .border(1.dp, StickerTanBorder, RoundedCornerShape(4.dp))
      .padding(4.dp),
    verticalArrangement = Arrangement.spacedBy(1.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = if (item.isVastu) "VASTU" else "KUNDLI",
        fontSize = 6.5.sp,
        fontWeight = FontWeight.ExtraBold,
        color = Color.White,
        modifier = Modifier
          .background(
            if (item.isVastu) StickerVastuBadge else StickerKundliBadge,
            RoundedCornerShape(2.dp),
          )
          .padding(horizontal = 3.dp, vertical = 1.dp),
      )
      Text(
        text = "#${item.serialNo}",
        fontSize = 7.sp,
        fontWeight = FontWeight.ExtraBold,
        color = StickerInkDark,
      )
    }
    Text(
      text = item.personName,
      fontSize = 7.8.sp,
      lineHeight = 9.sp,
      fontWeight = FontWeight.Bold,
      color = StickerInkDark,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
    if (item.isVastu) {
      Text(
        text = item.address,
        fontSize = 6.2.sp,
        lineHeight = 7.5.sp,
        color = StickerInkDark,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = "Gate: ${item.mainEntryGateDegree} | ${item.longLat}",
        fontSize = 5.8.sp,
        lineHeight = 7.sp,
        color = StickerInkMuted,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    } else {
      Text(
        text = "Asc: ${item.ascRashiNakSublord}",
        fontSize = 6.2.sp,
        lineHeight = 7.5.sp,
        color = StickerInkDark,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    }
    Text(
      text = "${item.groupId} · ${SolutionClockCalculator.formatDate(item.confirmedAtMillis)}",
      fontSize = 5.6.sp,
      lineHeight = 7.sp,
      color = StickerInkMuted,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}
