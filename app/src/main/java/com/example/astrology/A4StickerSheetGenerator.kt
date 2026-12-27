package com.example.astrology

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.data.VastuRecordEntity
import com.example.data.WaitingListEntity
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.Locale

enum class StickerFilter(val label: String) {
  ALL("All"),
  KUNDLI("Kundli"),
  VASTU("Vastu"),
}

enum class StickerExportFormat(
  val label: String,
  val extension: String,
  val mimeType: String,
) {
  JPEG("JPEG (.jpg)", "jpg", "image/jpeg"),
  PDF("PDF (.pdf)", "pdf", "application/pdf"),
  WORD("Word (.doc)", "doc", "application/msword"),
}

data class StickerLabelItem(
  val serialNo: Int,
  val isVastu: Boolean,
  val groupId: String,
  val confirmedAtMillis: Long,
  val personName: String,
  val ascRashiNakSublord: String = "",
  val address: String = "",
  val mainEntryGateDegree: String = "",
  val longLat: String = "",
)

/**
 * Generates A4 24-label (3 cols × 8 rows) sticker sheets in warm Tan color
 * for Kundli and Vastu records, sorted by Group User ID and Confirmed click timestamp.
 * Exports to JPEG image, PDF, and Word (.doc HTML).
 */
object A4StickerSheetGenerator {

  const val COLS = 3
  const val ROWS = 8
  const val LABELS_PER_PAGE = COLS * ROWS // 24 labels per A4 sheet

  private val TAN_BG = Color.parseColor("#D8B88C")
  private val TAN_BORDER = Color.parseColor("#7A5230")
  private val INK_DARK = Color.parseColor("#2B1810")
  private val INK_MUTED = Color.parseColor("#543822")
  private val HEADER_TAG_KUNDLI = Color.parseColor("#6D3B16")
  private val HEADER_TAG_VASTU = Color.parseColor("#2E5E4E")

  fun buildLabels(
    entries: List<WaitingListEntity>,
    savedCharts: List<BirthChartMeta>,
    vastuRecords: List<VastuRecordEntity>,
    filter: StickerFilter = StickerFilter.ALL,
  ): List<StickerLabelItem> {
    val siderealSettings = AstroSettings(
      houseSystem = HouseSystem.WHOLE_SIGN,
      zodiacSystem = ZodiacSystem.SIDEREAL,
    )

    val filtered = entries.filter { entry ->
      val isVastu = PackageLockHelper.isVastuEntry(entry)
      when (filter) {
        StickerFilter.ALL -> true
        StickerFilter.KUNDLI -> !isVastu
        StickerFilter.VASTU -> isVastu
      }
    }

    // Sort by Group User ID, then by time of confirmed button click (fallback registeredAtMillis)
    val sorted = filtered.sortedWith(
      compareBy<WaitingListEntity> { GroupPromoterEngine.resolveEntryGroupId(it) }
        .thenByDescending { it.isConfirmed }
        .thenBy { it.confirmedAtMillis ?: it.registeredAtMillis }
        .thenBy { it.id },
    )

    return sorted.mapIndexed { idx, entry ->
      val isVastu = PackageLockHelper.isVastuEntry(entry)
      val groupId = GroupPromoterEngine.resolveEntryGroupId(entry)
      val confirmedTime = entry.confirmedAtMillis ?: entry.registeredAtMillis

      if (isVastu) {
        val matchedVastu = vastuRecords.firstOrNull { entry.vastuRecordId > 0L && it.id == entry.vastuRecordId }
          ?: vastuRecords.firstOrNull { it.name.trim().equals(entry.personName.trim(), ignoreCase = true) }
        val address = matchedVastu?.address?.takeIf { it.isNotBlank() }
          ?: entry.birthDetails.ifBlank { "Address not recorded" }
        val gateDeg = if (matchedVastu != null && (matchedVastu.azimuthDegrees > 0f || matchedVastu.facingCode.isNotBlank())) {
          String.format(Locale.US, "%.1f° %s", matchedVastu.azimuthDegrees, matchedVastu.facingCode).trim()
        } else {
          Regex("""\d+(\.\d+)?°\s*[NESW]{1,3}""").find(entry.notes + " " + entry.birthDetails)?.value ?: "N/A"
        }
        val longLat = if (matchedVastu?.latitude != null && matchedVastu.longitude != null) {
          String.format(Locale.US, "%.4f, %.4f", matchedVastu.latitude, matchedVastu.longitude)
        } else {
          "N/A"
        }
        StickerLabelItem(
          serialNo = idx + 1,
          isVastu = true,
          groupId = groupId,
          confirmedAtMillis = confirmedTime,
          personName = entry.personName.ifBlank { "Client" },
          address = address,
          mainEntryGateDegree = gateDeg,
          longLat = longLat,
        )
      } else {
        val matchedChart = savedCharts.firstOrNull { entry.chartId > 0L && it.id == entry.chartId }
          ?: savedCharts.firstOrNull { it.name.trim().equals(entry.personName.trim(), ignoreCase = true) }
        val ascText = if (matchedChart != null && !matchedChart.isCurrentSky) {
          runCatching {
            val chart = EphemerisEngine.calculateChart(matchedChart, siderealSettings)
            val asc = WeakKundliReportEngine.decomposeLongitude(chart.ascendant)
            "${asc.rashi.vedicName} - ${asc.nakshatra.displayName} - ${asc.subLord.displayName}"
          }.getOrDefault("Ascendant unavailable")
        } else {
          "Birth chart not linked"
        }
        StickerLabelItem(
          serialNo = idx + 1,
          isVastu = false,
          groupId = groupId,
          confirmedAtMillis = confirmedTime,
          personName = entry.personName.ifBlank { "Client" },
          ascRashiNakSublord = ascText,
        )
      }
    }
  }

  /**
   * Computes the exact serial number (1-based) assigned to each record during A4 label creation,
   * sorted by Group User ID and Confirmed click timestamp.
   */
  fun labelSerialNumbersByEntryId(entries: List<WaitingListEntity>): Map<Long, Int> {
    val sorted = entries.sortedWith(
      compareBy<WaitingListEntity> { GroupPromoterEngine.resolveEntryGroupId(it) }
        .thenByDescending { it.isConfirmed }
        .thenBy { it.confirmedAtMillis ?: it.registeredAtMillis }
        .thenBy { it.id },
    )
    return buildMap {
      sorted.forEachIndexed { idx, entry ->
        put(entry.id, idx + 1)
      }
    }
  }

  fun chunkPages(labels: List<StickerLabelItem>): List<List<StickerLabelItem>> =
    if (labels.isEmpty()) listOf(emptyList()) else labels.chunked(LABELS_PER_PAGE)

  fun renderJpegPageBytes(
    pageLabels: List<StickerLabelItem>,
    pageIndex: Int,
    totalPages: Int,
  ): ByteArray {
    // Crisp A4 portrait bitmap (150 DPI equivalent: 1240 x 1754)
    val width = 1240
    val height = 1754
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    canvas.drawColor(Color.WHITE)

    drawPageOnCanvas(
      canvas = canvas,
      pageWidth = width.toFloat(),
      pageHeight = height.toFloat(),
      pageLabels = pageLabels,
      pageIndex = pageIndex,
      totalPages = totalPages,
      scale = width / 595f,
    )

    return ByteArrayOutputStream().use { bos ->
      bitmap.compress(Bitmap.CompressFormat.JPEG, 92, bos)
      bitmap.recycle()
      bos.toByteArray()
    }
  }

  fun renderPdfBytes(labels: List<StickerLabelItem>): ByteArray {
    val pages = chunkPages(labels)
    val doc = PdfDocument()
    val a4W = 595
    val a4H = 842

    pages.forEachIndexed { pageIndex, pageLabels ->
      val pageInfo = PdfDocument.PageInfo.Builder(a4W, a4H, pageIndex + 1).create()
      val page = doc.startPage(pageInfo)
      drawPageOnCanvas(
        canvas = page.canvas,
        pageWidth = a4W.toFloat(),
        pageHeight = a4H.toFloat(),
        pageLabels = pageLabels,
        pageIndex = pageIndex,
        totalPages = pages.size,
        scale = 1f,
      )
      doc.finishPage(page)
    }

    return ByteArrayOutputStream().use { bos ->
      doc.writeTo(bos)
      doc.close()
      bos.toByteArray()
    }
  }

  fun renderWordHtmlBytes(labels: List<StickerLabelItem>, filter: StickerFilter): ByteArray {
    val pages = chunkPages(labels)
    val html = buildString {
      append("<html><head><meta charset='UTF-8'/><style>")
      append("@page { size: A4 portrait; margin: 8mm; }")
      append("body { font-family: Arial, sans-serif; color: #2B1810; margin: 0; padding: 8px; }")
      append(".page-title { font-size: 11px; font-weight: bold; margin-bottom: 6px; color: #543822; }")
      append("table.sheet { width: 100%; border-collapse: separate; border-spacing: 5px; table-layout: fixed; page-break-after: always; }")
      append("td.sticker { background-color: #D8B88C; border: 1.5px solid #7A5230; border-radius: 5px; padding: 6px; height: 92px; vertical-align: top; font-size: 9px; line-height: 1.3; }")
      append("td.empty { background-color: #F6EFE6; border: 1px dashed #BFA587; height: 92px; }")
      append(".tag-k { display:inline-block; background:#6D3B16; color:#FFFFFF; font-size:7px; font-weight:bold; padding:1px 4px; border-radius:3px; }")
      append(".tag-v { display:inline-block; background:#2E5E4E; color:#FFFFFF; font-size:7px; font-weight:bold; padding:1px 4px; border-radius:3px; }")
      append(".name { font-size: 10px; font-weight: bold; color: #2B1810; margin-top: 3px; }")
      append(".meta { font-size: 8px; color: #543822; }")
      append("</style></head><body>")
      pages.forEachIndexed { pIdx, pageLabels ->
        append("<div class='page-title'>Astrolab△E — A4 24-Label Sticker Sheet (${filter.label}) · Page ${pIdx + 1}/${pages.size} · Sorted by Group ID & Confirmed Time</div>")
        append("<table class='sheet'>")
        for (r in 0 until ROWS) {
          append("<tr>")
          for (c in 0 until COLS) {
            val idx = r * COLS + c
            val item = pageLabels.getOrNull(idx)
            if (item == null) {
              append("<td class='empty'></td>")
            } else {
              val tagClass = if (item.isVastu) "tag-v" else "tag-k"
              val tagText = if (item.isVastu) "VASTU" else "KUNDLI"
              append("<td class='sticker'>")
              append("<div><span class='$tagClass'>$tagText</span> &nbsp;<b>Sr #${item.serialNo}</b> &nbsp;(${escapeHtml(item.groupId)})</div>")
              append("<div class='name'>${escapeHtml(item.personName)}</div>")
              if (item.isVastu) {
                append("<div><b>Addr:</b> ${escapeHtml(item.address.take(58))}</div>")
                append("<div><b>Gate:</b> ${escapeHtml(item.mainEntryGateDegree)} &nbsp;|&nbsp; <b>Lat/Lon:</b> ${escapeHtml(item.longLat)}</div>")
              } else {
                append("<div><b>Asc (Rashi-Nak-Sub):</b><br/>${escapeHtml(item.ascRashiNakSublord)}</div>")
              }
              append("<div class='meta'>Conf: ${escapeHtml(SolutionClockCalculator.formatDate(item.confirmedAtMillis))}</div>")
              append("</td>")
            }
          }
          append("</tr>")
        }
        append("</table>")
      }
      append("</body></html>")
    }
    return html.toByteArray(Charsets.UTF_8)
  }

  fun writeExportToCache(context: Context, fileName: String, bytes: ByteArray): File {
    val dir = File(context.cacheDir, "exports").apply { mkdirs() }
    return File(dir, fileName).apply { writeBytes(bytes) }
  }

  private fun drawPageOnCanvas(
    canvas: Canvas,
    pageWidth: Float,
    pageHeight: Float,
    pageLabels: List<StickerLabelItem>,
    pageIndex: Int,
    totalPages: Int,
    scale: Float,
  ) {
    val marginX = 18f * scale
    val headerH = 28f * scale
    val marginBottom = 16f * scale
    val gapX = 8f * scale
    val gapY = 7f * scale

    val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = INK_MUTED
      textSize = 9.5f * scale
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    canvas.drawText(
      "Astrolab△E — A4 24-Label Sticker Sheet · Page ${pageIndex + 1}/$totalPages (Sorted by Group ID & Confirmed Time)",
      marginX,
      18f * scale,
      headerPaint,
    )

    val gridW = pageWidth - marginX * 2f - gapX * (COLS - 1)
    val gridH = pageHeight - headerH - marginBottom - gapY * (ROWS - 1)
    val cellW = gridW / COLS
    val cellH = gridH / ROWS

    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = TAN_BG; style = Paint.Style.FILL }
    val emptyFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F5EDE2"); style = Paint.Style.FILL }
    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = TAN_BORDER
      style = Paint.Style.STROKE
      strokeWidth = 1.1f * scale
    }
    val tagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    val tagTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.WHITE
      textSize = 6.2f * scale
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val srPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = INK_DARK
      textSize = 7.4f * scale
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = INK_DARK
      textSize = 8.4f * scale
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = INK_DARK
      textSize = 6.8f * scale
    }
    val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = INK_MUTED
      textSize = 6.0f * scale
    }

    for (row in 0 until ROWS) {
      for (col in 0 until COLS) {
        val left = marginX + col * (cellW + gapX)
        val top = headerH + row * (cellH + gapY)
        val rect = RectF(left, top, left + cellW, top + cellH)
        val corner = 5f * scale
        val item = pageLabels.getOrNull(row * COLS + col)

        if (item == null) {
          canvas.drawRoundRect(rect, corner, corner, emptyFillPaint)
          canvas.drawRoundRect(rect, corner, corner, borderPaint)
          continue
        }

        canvas.drawRoundRect(rect, corner, corner, fillPaint)
        canvas.drawRoundRect(rect, corner, corner, borderPaint)

        val pad = 6f * scale
        // Type badge
        tagPaint.color = if (item.isVastu) HEADER_TAG_VASTU else HEADER_TAG_KUNDLI
        val tagRect = RectF(left + pad, top + pad, left + pad + 34f * scale, top + pad + 11f * scale)
        canvas.drawRoundRect(tagRect, 2.5f * scale, 2.5f * scale, tagPaint)
        canvas.drawText(if (item.isVastu) "VASTU" else "KUNDLI", tagRect.left + 4f * scale, tagRect.top + 8f * scale, tagTextPaint)

        // Sr No + Group ID
        canvas.drawText("Sr #${item.serialNo} · ${item.groupId}", tagRect.right + 5f * scale, top + pad + 8.5f * scale, srPaint)

        // Name
        val nameY = top + pad + 24f * scale
        canvas.drawText(item.personName.take(26), left + pad, nameY, namePaint)

        if (item.isVastu) {
          val addrLines = wrapText(item.address, 34, 2)
          var y = nameY + 11f * scale
          addrLines.forEachIndexed { i, line ->
            val prefix = if (i == 0) "Addr: " else ""
            canvas.drawText("$prefix$line", left + pad, y, bodyPaint)
            y += 9f * scale
          }
          canvas.drawText("Gate: ${item.mainEntryGateDegree.take(18)}", left + pad, y + 1f * scale, bodyPaint)
          canvas.drawText("Lat/Lon: ${item.longLat.take(24)}", left + pad, y + 10.5f * scale, bodyPaint)
        } else {
          canvas.drawText("Asc (Rashi - Nak - Sublord):", left + pad, nameY + 12f * scale, bodyPaint)
          val ascLines = wrapText(item.ascRashiNakSublord, 32, 2)
          var y = nameY + 22f * scale
          ascLines.forEach { line ->
            canvas.drawText(line, left + pad, y, srPaint)
            y += 10f * scale
          }
        }

        // Bottom confirmed date
        canvas.drawText(
          "Conf: ${SolutionClockCalculator.formatDate(item.confirmedAtMillis)}",
          left + pad,
          rect.bottom - 5f * scale,
          metaPaint,
        )
      }
    }
  }

  private fun wrapText(text: String, maxCharsPerLine: Int, maxLines: Int): List<String> {
    val clean = text.replace('\n', ' ').trim()
    if (clean.isEmpty()) return listOf("N/A")
    val words = clean.split(Regex("\\s+"))
    val lines = mutableListOf<String>()
    var current = StringBuilder()
    for (word in words) {
      if (current.isEmpty()) {
        current.append(word)
      } else if (current.length + 1 + word.length <= maxCharsPerLine) {
        current.append(' ').append(word)
      } else {
        lines.add(current.toString())
        if (lines.size == maxLines) {
          return lines.mapIndexed { idx, s -> if (idx == lines.lastIndex) s.take(maxCharsPerLine - 1) + "…" else s }
        }
        current = StringBuilder(word)
      }
    }
    if (current.isNotEmpty() && lines.size < maxLines) {
      lines.add(current.toString().take(maxCharsPerLine))
    }
    return lines
  }

  private fun escapeHtml(raw: String): String =
    raw.replace("&", "&amp;")
      .replace("<", "&lt;")
      .replace(">", "&gt;")
      .replace("\"", "&quot;")
}
