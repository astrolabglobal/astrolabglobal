package com.example.astrology

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import java.io.ByteArrayOutputStream
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Generates a rich multi-page PDF for the Advanced Kundli Report, complete with vector-drawn:
 * - North Indian Diamond Kundli Chart (Sidereal)
 * - Western Circular Natal Wheel (Tropical)
 * - Shadbala 6-Fold Strength Bar Chart
 * - Sarvashtakvarga 12-Sign Bindu Bar Chart
 * - Planet-Wise Rashi/Bhava/Nakshatra/Sub-Lord + 10-Year notes
 * - Lal Kitab (Placidus adjustment, Palm Verification Signs & Bilingual Remedies)
 * - 10-Year Vimshottari Dasha (Mahadasha -> Antardasha -> Shukshma -> Pran overview)
 * - 120-Month KP Event Predictive System (Placidus + Transits + Dasha + Event Formulas)
 */
object AdvancedKundliPdfGenerator {

  fun buildPdfBytes(report: AdvancedKundliReport): ByteArray {
    val pageW = 595
    val pageH = 842
    val margin = 32f
    val maxW = pageW - margin * 2f

    val doc = PdfDocument()
    var pageNum = 1
    var page = doc.startPage(PdfDocument.PageInfo.Builder(pageW, pageH, pageNum).create())
    var canvas = page.canvas
    var y = 38f

    val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.rgb(74, 20, 140)
      textSize = 15.5f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.rgb(80, 80, 80)
      textSize = 9f
    }
    val secPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.rgb(123, 91, 20)
      textSize = 11.5f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val boldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.rgb(25, 25, 25)
      textSize = 8.3f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.rgb(42, 42, 42)
      textSize = 8.0f
    }
    val greenPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.rgb(27, 138, 78)
      textSize = 8.0f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val redPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.rgb(198, 40, 40)
      textSize = 8.0f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val linePaint = Paint().apply {
      color = Color.rgb(212, 180, 106)
      strokeWidth = 1f
    }

    fun newPage() {
      doc.finishPage(page)
      pageNum += 1
      page = doc.startPage(PdfDocument.PageInfo.Builder(pageW, pageH, pageNum).create())
      canvas = page.canvas
      y = 36f
    }

    fun ensureSpace(needed: Float) {
      if (y + needed > pageH - 34f) newPage()
    }

    fun drawWrapped(text: String, paint: Paint, x: Float, width: Float, lineH: Float) {
      text.split("\n").forEach { para ->
        val words = para.split(Regex("\\s+")).filter { it.isNotBlank() }
        if (words.isEmpty()) {
          y += lineH * 0.45f
          return@forEach
        }
        var line = ""
        words.forEach { w ->
          val cand = if (line.isEmpty()) w else "$line $w"
          if (paint.measureText(cand) <= width) {
            line = cand
          } else {
            ensureSpace(lineH)
            canvas.drawText(line, x, y, paint)
            y += lineH
            line = w
          }
        }
        if (line.isNotEmpty()) {
          ensureSpace(lineH)
          canvas.drawText(line, x, y, paint)
          y += lineH
        }
      }
    }

    fun sectionHeader(title: String) {
      ensureSpace(24f)
      y += 4f
      canvas.drawText(title, margin, y, secPaint)
      y += 3f
      canvas.drawLine(margin, y, pageW - margin, y, linePaint)
      y += 12f
    }

    // PAGE 1: Header + North Indian & Western Charts + Shadbala Chart
    canvas.drawText("Astrolab△E — Advanced Kundli & 10-Year KP Report", margin, y, titlePaint)
    y += 14f
    val dob = String.format(Locale.US, "%02d/%02d/%04d %02d:%02d", report.meta.day, report.meta.month, report.meta.year, report.meta.hour, report.meta.minute)
    drawWrapped(
      "Client: ${report.meta.name} | DOB: $dob | Place: ${report.meta.locationName} | Forecast: ${report.startYear}–${report.startYear + 10}",
      subPaint,
      margin,
      maxW,
      11f,
    )
    canvas.drawLine(margin, y, pageW - margin, y, linePaint)
    y += 12f

    sectionHeader("1. Charts: North Indian Style (Sidereal) & Western Style (Tropical)")
    val chartSize = 232f
    drawNorthIndianChart(canvas, report.siderealChart, margin + 8f, y, chartSize)
    drawWesternChart(canvas, report.westernChart, margin + 278f, y, chartSize)
    canvas.drawText("North Indian Kundli (Lahiri)", margin + 58f, y + chartSize + 12f, boldPaint)
    canvas.drawText("Western Natal Wheel (Tropical)", margin + 328f, y + chartSize + 12f, boldPaint)
    y += chartSize + 24f

    sectionHeader("2. Shadbala 6-Fold Strength (% of Required Rupas)")
    drawShadbalaChart(canvas, report.shadbala, margin, y, maxW, 132f)
    y += 142f
    report.shadbala.forEach { s ->
      val p = if (s.isStrong) greenPaint else redPaint
      drawWrapped(
        "#${s.rank} ${s.planet.displayName}: ${String.format(Locale.US, "%.2f", s.totalRupas)} / ${s.minRequiredRupas} Rupas (${s.strengthPercent}%) — ${s.interpretationEn}",
        p,
        margin,
        maxW,
        10.5f,
      )
    }

    // PAGE 2+: Ashtakvarga Chart & Interpretations
    newPage()
    sectionHeader("3. Ashtakvarga (Sarvashtakvarga Total = ${report.ashtakvarga.sarvaTotal} Bindus)")
    drawSarvashtakvargaChart(canvas, report.ashtakvarga, margin, y, maxW, 145f)
    y += 155f
    drawWrapped(report.ashtakvarga.interpretationEn, bodyPaint, margin, maxW, 10.5f)
    drawWrapped(report.ashtakvarga.interpretationHi, subPaint, margin, maxW, 10.5f)
    y += 6f
    report.ashtakvarga.bhinnaTables.forEach { t ->
      val row = "${t.planet.shortName}: " + t.bindusBySign.joinToString(" ") + "  | Sum=${t.total}"
      drawWrapped(row, bodyPaint, margin, maxW, 10.5f)
    }

    sectionHeader("4. Planets: Rashi, Placidus Bhava, Nakshatra, Sub-Lord & 10-Year Notes")
    report.planetDetails.forEach { pd ->
      ensureSpace(26f)
      drawWrapped("${pd.planet.displayName} (H${pd.placidusHouse}) — ${pd.predictionEn}", boldPaint, margin, maxW, 10f)
      val yrPreview = pd.nextTenYearsNotes.take(5).joinToString(" · ") { "${it.first}: ${it.second.substringBefore(" via")}" }
      drawWrapped(yrPreview, bodyPaint, margin + 8f, maxW - 8f, 9.5f)
    }

    // Lal Kitab & Palm Verification Signs
    newPage()
    sectionHeader("5. Lal Kitab (Placidus Adjusted), Palm Verification Signs & Remedies (EN/HI)")
    report.lalKitabEntries.forEach { lk ->
      ensureSpace(44f)
      drawWrapped(
        "${lk.planet.displayName} · Khana #${lk.placidusHouse} (${lk.houseStatusEn})",
        if (lk.isAfflicted) redPaint else greenPaint,
        margin,
        maxW,
        10f,
      )
      drawWrapped("Verify on Palm: ${lk.palmVerifySignEn}", boldPaint, margin + 8f, maxW - 8f, 9.5f)
      drawWrapped("Remedy (EN): ${lk.remedyEn}", bodyPaint, margin + 8f, maxW - 8f, 9.5f)
      drawWrapped("उपाय (HI): ${lk.remedyHi}", subPaint, margin + 8f, maxW - 8f, 9.5f)
    }

    sectionHeader("Lal Kitab Rin (Karmic Debt) Checks")
    report.lalKitabRins.forEach { r ->
      ensureSpace(28f)
      drawWrapped("${r.titleEn} (${r.titleHi}) — ${r.triggerReason}", boldPaint, margin, maxW, 10f)
      drawWrapped("Palm: ${r.palmCheckEn} | Remedy: ${r.remedyEn}", bodyPaint, margin + 8f, maxW - 8f, 9.5f)
    }

    // 10-Year Vimshottari Dasha
    newPage()
    sectionHeader("6. 10-Year Vimshottari Dasha (Mahadasha → Antardasha → Shukshma → Pran)")
    report.tenYearDashaAntars.forEach { ad ->
      ensureSpace(32f)
      drawWrapped(
        "${ad.mahaLord.displayName}–${ad.antarLord.displayName} (${VimshottariDashaEngine.formatDate(ad.startMillis)} to ${VimshottariDashaEngine.formatDate(ad.endMillis)})",
        boldPaint,
        margin,
        maxW,
        10f,
      )
      drawWrapped(ad.rashiSubSummary, bodyPaint, margin + 6f, maxW - 6f, 9.5f)
      drawWrapped("Remedy: ${ad.lalKitabRemedyEn}", subPaint, margin + 6f, maxW - 6f, 9.2f)
    }

    // 120-Month KP Event Predictions
    newPage()
    sectionHeader("7. KP Event Predictive System — Month-Wise Next 10 Years (120 Months)")
    report.kpMonthlyEvents.forEach { ev ->
      ensureSpace(19f)
      val p = if (ev.isCaution) redPaint else greenPaint
      val codes = ev.matchedFormulas.joinToString(",") { it.code }
      val topFormula = ev.matchedFormulas.firstOrNull()?.nameEn ?: "Mixed Transit Influence"
      drawWrapped(
        "${ev.monthLabel} [${ev.score}%] (${ev.mahaLord.displayName}-${ev.antarLord.displayName}-${ev.pratyantarLord.displayName}) · Ju H${ev.transitJupiterHouse}, Sa H${ev.transitSaturnHouse} · [$codes] $topFormula",
        p,
        margin,
        maxW,
        9.4f,
      )
    }

    doc.finishPage(page)
    val bos = ByteArrayOutputStream()
    doc.writeTo(bos)
    doc.close()
    return bos.toByteArray()
  }

  private fun drawNorthIndianChart(canvas: Canvas, chart: AstroChart, x: Float, y: Float, size: Float) {
    val bgPaint = Paint().apply { color = Color.rgb(255, 250, 238) }
    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.rgb(180, 128, 22)
      style = Paint.Style.STROKE
      strokeWidth = 2f
    }
    val txtRashi = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.rgb(138, 90, 0)
      textSize = 9.5f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      textAlign = Paint.Align.CENTER
    }
    val txtPlanet = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.rgb(74, 20, 140)
      textSize = 8.5f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      textAlign = Paint.Align.CENTER
    }

    canvas.drawRect(x, y, x + size, y + size, bgPaint)
    canvas.drawRect(x, y, x + size, y + size, borderPaint)
    // Diagonals
    canvas.drawLine(x, y, x + size, y + size, borderPaint)
    canvas.drawLine(x + size, y, x, y + size, borderPaint)
    // Inner diamond
    val path = Path().apply {
      moveTo(x + size / 2f, y)
      lineTo(x + size, y + size / 2f)
      lineTo(x + size / 2f, y + size)
      lineTo(x, y + size / 2f)
      close()
    }
    canvas.drawPath(path, borderPaint)

    val lagnaNum = ZodiacSign.fromLongitude(chart.ascendant).rashiNumber
    val anchors = listOf(
      Pair(0.50f, 0.25f) to Pair(0.50f, 0.42f), // H1
      Pair(0.25f, 0.09f) to Pair(0.25f, 0.20f), // H2
      Pair(0.09f, 0.25f) to Pair(0.20f, 0.25f), // H3
      Pair(0.24f, 0.50f) to Pair(0.42f, 0.50f), // H4
      Pair(0.09f, 0.75f) to Pair(0.20f, 0.75f), // H5
      Pair(0.25f, 0.91f) to Pair(0.25f, 0.80f), // H6
      Pair(0.50f, 0.75f) to Pair(0.50f, 0.58f), // H7
      Pair(0.75f, 0.91f) to Pair(0.75f, 0.80f), // H8
      Pair(0.91f, 0.75f) to Pair(0.80f, 0.75f), // H9
      Pair(0.76f, 0.50f) to Pair(0.58f, 0.50f), // H10
      Pair(0.91f, 0.25f) to Pair(0.80f, 0.25f), // H11
      Pair(0.75f, 0.09f) to Pair(0.75f, 0.20f), // H12
    )
    val occ = chart.planets
      .filter { it.planet != Planet.ASCENDANT && it.planet != Planet.MIDHEAVEN }
      .groupBy { it.house }

    anchors.forEachIndexed { idx, (pPos, rPos) ->
      val h = idx + 1
      val rashi = ((lagnaNum + h - 2) % 12) + 1
      canvas.drawText(rashi.toString(), x + rPos.first * size, y + rPos.second * size + 3f, txtRashi)
      val list = occ[h].orEmpty().joinToString(" ") { it.planet.kundliCode }
      if (list.isNotEmpty()) {
        canvas.drawText(list, x + pPos.first * size, y + pPos.second * size + 3f, txtPlanet)
      }
    }
  }

  private fun drawWesternChart(canvas: Canvas, chart: AstroChart, x: Float, y: Float, size: Float) {
    val cx = x + size / 2f
    val cy = y + size / 2f
    val outerR = size * 0.48f
    val innerR = size * 0.34f
    val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.rgb(30, 39, 88)
      style = Paint.Style.FILL
    }
    val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.rgb(212, 175, 55)
      style = Paint.Style.STROKE
      strokeWidth = 1.6f
    }
    val lblPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.WHITE
      textSize = 7.5f
      textAlign = Paint.Align.CENTER
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }

    canvas.drawCircle(cx, cy, outerR, ringPaint)
    canvas.drawCircle(cx, cy, outerR, strokePaint)
    canvas.drawCircle(cx, cy, innerR, strokePaint)

    val asc = chart.ascendant
    for (i in 0 until 12) {
      val deg = i * 30.0
      val angle = (180.0 - normalizeDegrees(deg - asc)) * PI / 180.0
      canvas.drawLine(
        cx + innerR * cos(angle).toFloat(),
        cy + innerR * sin(angle).toFloat(),
        cx + outerR * cos(angle).toFloat(),
        cy + outerR * sin(angle).toFloat(),
        strokePaint,
      )
      val mid = (180.0 - normalizeDegrees(deg + 15.0 - asc)) * PI / 180.0
      val rTxt = (outerR + innerR) / 2f
      canvas.drawText(
        ZodiacSign.entries[i].shortName,
        cx + rTxt * cos(mid).toFloat(),
        cy + rTxt * sin(mid).toFloat() + 3f,
        lblPaint,
      )
    }

    val plPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.rgb(255, 224, 130)
      textSize = 7.2f
      textAlign = Paint.Align.CENTER
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    chart.planets
      .filter { it.planet.isMajor || it.planet == Planet.NORTH_NODE || it.planet == Planet.SOUTH_NODE }
      .forEachIndexed { i, p ->
        val angle = (180.0 - normalizeDegrees(p.longitude - asc)) * PI / 180.0
        val r = innerR * (0.80f - (i % 2) * 0.14f)
        canvas.drawText(
          p.planet.kundliCode,
          cx + r * cos(angle).toFloat(),
          cy + r * sin(angle).toFloat() + 2f,
          plPaint,
        )
      }
  }

  private fun drawShadbalaChart(
    canvas: Canvas,
    entries: List<ShadbalaEntry>,
    x: Float,
    y: Float,
    w: Float,
    h: Float,
  ) {
    val bg = Paint().apply { color = Color.rgb(248, 246, 255) }
    val border = Paint().apply { color = Color.rgb(200, 190, 220); style = Paint.Style.STROKE; strokeWidth = 1f }
    canvas.drawRect(x, y, x + w, y + h, bg)
    canvas.drawRect(x, y, x + w, y + h, border)

    val rowH = (h - 14f) / entries.size.coerceAtLeast(1)
    val labelW = 68f
    val barMaxW = w - labelW - 60f
    val lblPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; textSize = 8.5f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }
    val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.DKGRAY; textSize = 8f }

    entries.forEachIndexed { idx, s ->
      val ry = y + 10f + idx * rowH
      canvas.drawText(s.planet.displayName, x + 8f, ry + rowH * 0.55f, lblPaint)
      val frac = (s.strengthPercent / 150f).coerceIn(0.08f, 1f)
      val barPaint = Paint().apply {
        color = if (s.isStrong) Color.rgb(27, 138, 78) else Color.rgb(198, 40, 40)
      }
      canvas.drawRoundRect(
        RectF(x + labelW, ry + 2f, x + labelW + barMaxW * frac, ry + rowH - 4f),
        4f, 4f, barPaint,
      )
      canvas.drawText("${s.strengthPercent}%", x + labelW + barMaxW + 8f, ry + rowH * 0.55f, valPaint)
    }
  }

  private fun drawSarvashtakvargaChart(
    canvas: Canvas,
    sav: AshtakvargaSummary,
    x: Float,
    y: Float,
    w: Float,
    h: Float,
  ) {
    val bg = Paint().apply { color = Color.rgb(252, 249, 240) }
    val border = Paint().apply { color = Color.rgb(212, 180, 106); style = Paint.Style.STROKE; strokeWidth = 1f }
    canvas.drawRect(x, y, x + w, y + h, bg)
    canvas.drawRect(x, y, x + w, y + h, border)

    val maxBindu = (sav.sarvaBySign.maxOrNull() ?: 35).coerceAtLeast(35).toFloat()
    val slotW = (w - 24f) / 12f
    val chartH = h - 34f
    val lblPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; textSize = 7.5f; textAlign = Paint.Align.CENTER; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }

    sav.sarvaBySign.forEachIndexed { i, bindus ->
      val bx = x + 12f + i * slotW + 4f
      val bw = slotW - 8f
      val bh = (bindus / maxBindu) * chartH
      val top = y + 16f + (chartH - bh)
      val barPaint = Paint().apply {
        color = when {
          bindus >= 30 -> Color.rgb(27, 138, 78)
          bindus >= 25 -> Color.rgb(212, 150, 20)
          else -> Color.rgb(198, 40, 40)
        }
      }
      canvas.drawRoundRect(RectF(bx, top, bx + bw, y + 16f + chartH), 3f, 3f, barPaint)
      canvas.drawText(bindus.toString(), bx + bw / 2f, top - 3f, lblPaint)
      canvas.drawText(ZodiacSign.entries[i].shortName, bx + bw / 2f, y + h - 6f, lblPaint)
    }
  }
}
