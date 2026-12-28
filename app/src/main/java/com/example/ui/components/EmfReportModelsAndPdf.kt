package com.example.ui.components

import android.content.ContentValues
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

data class EmfDropEvent(
  val secondMark: Int,
  val fromPercent: Int,
  val toPercent: Int,
  val dropDelta: Int,
  val microTesla: Float,
)

data class EmfSamplePoint(
  val secondOffset: Float,
  val microTesla: Float,
  val stabilityPercent: Int,
  val isPositive: Boolean,
)

data class EmfZoneScanReport(
  val zoneCode: String,
  val zoneNameEn: String,
  val zoneNameHi: String,
  val targetDegrees: Float,
  val averagePercent: Int,
  val greenTimePercent: Int,
  val redTimePercent: Int,
  val averageUt: Float,
  val minUt: Float,
  val maxUt: Float,
  val peakDeltaUt: Float,
  val isOverallPositive: Boolean,
  val scanDurationSec: Int,
  val samples: List<EmfSamplePoint>,
  val suddenDrops: List<EmfDropEvent>,
)

data class EmfPdfExportResult(
  val fileName: String,
  val savedToDownloads: Boolean,
  val shareUri: Uri,
)

/**
 * Evaluates a real hardware magnetometer reading (µT) against Earth's normal ambient band
 * (roughly 22–68 µT), deviation from room baseline, and short-window fluctuation.
 */
fun evaluateEmfReading(
  totalUt: Float,
  baselineUt: Float,
  jitterUt: Float,
): Pair<Int, Boolean> {
  val delta = abs(totalUt - baselineUt)
  val outsideEarthBand = when {
    totalUt < 22f -> (22f - totalUt) * 2.4f
    totalUt > 68f -> (totalUt - 68f) * 1.9f
    else -> 0f
  }
  val deltaPenalty = (delta - 4f).coerceAtLeast(0f) * 2.1f
  val jitterPenalty = (jitterUt - 1.5f).coerceAtLeast(0f) * 6.0f
  val score = (100f - outsideEarthBand - deltaPenalty - jitterPenalty).toInt().coerceIn(5, 100)
  val isPositive = score >= 60 && totalUt in 22f..68f && delta < 12f && jitterUt < 6f
  return score to isPositive
}

fun buildEmfZoneReport(
  zoneCode: String,
  zoneNameEn: String,
  zoneNameHi: String,
  targetDegrees: Float,
  baselineUt: Float,
  durationSec: Int,
  samples: List<EmfSamplePoint>,
  drops: List<EmfDropEvent>,
): EmfZoneScanReport {
  if (samples.isEmpty()) {
    return EmfZoneScanReport(
      zoneCode = zoneCode,
      zoneNameEn = zoneNameEn,
      zoneNameHi = zoneNameHi,
      targetDegrees = targetDegrees,
      averagePercent = 0,
      greenTimePercent = 0,
      redTimePercent = 100,
      averageUt = 0f,
      minUt = 0f,
      maxUt = 0f,
      peakDeltaUt = 0f,
      isOverallPositive = false,
      scanDurationSec = durationSec,
      samples = emptyList(),
      suddenDrops = drops,
    )
  }
  val avgPct = samples.map { it.stabilityPercent }.average().roundToInt().coerceIn(0, 100)
  val greenCount = samples.count { it.isPositive }
  val greenPct = ((greenCount * 100f) / samples.size).roundToInt().coerceIn(0, 100)
  val redPct = (100 - greenPct).coerceIn(0, 100)
  val avgUt = samples.map { it.microTesla }.average().toFloat()
  val minUt = samples.minOf { it.microTesla }
  val maxUt = samples.maxOf { it.microTesla }
  val peakDelta = samples.maxOf { abs(it.microTesla - baselineUt) }
  val isOverallPositive = avgPct >= 60 && greenPct >= 60

  return EmfZoneScanReport(
    zoneCode = zoneCode,
    zoneNameEn = zoneNameEn,
    zoneNameHi = zoneNameHi,
    targetDegrees = targetDegrees,
    averagePercent = avgPct,
    greenTimePercent = greenPct,
    redTimePercent = redPct,
    averageUt = avgUt,
    minUt = minUt,
    maxUt = maxUt,
    peakDeltaUt = peakDelta,
    isOverallPositive = isOverallPositive,
    scanDurationSec = durationSec,
    samples = samples,
    suddenDrops = drops,
  )
}

/**
 * Compresses arbitrary samples into exact [bucketCount] evenly spaced bars over [durationSec].
 */
fun bucketSamplesForBarChart(
  samples: List<EmfSamplePoint>,
  durationSec: Int,
  bucketCount: Int = 60,
): List<Pair<Int, Boolean>> {
  if (samples.isEmpty()) return emptyList()
  val safeDuration = durationSec.coerceAtLeast(1).toFloat()
  val buckets = Array(bucketCount) { mutableListOf<EmfSamplePoint>() }
  samples.forEach { sample ->
    val ratio = (sample.secondOffset / safeDuration).coerceIn(0f, 0.9999f)
    val idx = (ratio * bucketCount).toInt().coerceIn(0, bucketCount - 1)
    buckets[idx].add(sample)
  }
  val result = mutableListOf<Pair<Int, Boolean>>()
  var lastPct = samples.first().stabilityPercent
  var lastPos = samples.first().isPositive
  for (i in 0 until bucketCount) {
    val list = buckets[i]
    if (list.isNotEmpty()) {
      lastPct = list.map { it.stabilityPercent }.average().roundToInt().coerceIn(0, 100)
      lastPos = list.count { it.isPositive } * 2 >= list.size
    } else if (i > samples.last().secondOffset / safeDuration * bucketCount) {
      break
    }
    result.add(lastPct to lastPos)
  }
  return result
}

private fun buildInterpretationText(report: EmfZoneScanReport): String {
  val dropNote = when {
    report.suddenDrops.isEmpty() ->
      "No sudden dramatic drops occurred during this ${report.scanDurationSec}s window, indicating a steady magnetic environment."
    report.suddenDrops.size == 1 -> {
      val d = report.suddenDrops.first()
      "1 sudden drop was observed at ${d.secondMark}s (${d.fromPercent}% to ${d.toPercent}%, -${d.dropDelta}% at ${String.format(Locale.US, "%.1f", d.microTesla)} µT), which often corresponds to a brief switching load, moving metal object, or phone tilt near wiring."
    }
    else -> {
      val maxDrop = report.suddenDrops.maxByOrNull { it.dropDelta }!!
      "${report.suddenDrops.size} sudden drops were detected (largest: -${maxDrop.dropDelta}% at ${maxDrop.secondMark}s, reaching ${String.format(Locale.US, "%.1f", maxDrop.microTesla)} µT). Repeated sharp drops commonly occur near active power cables, appliances, motors, or steel reinforcement."
    }
  }
  val stabilityNote = when {
    report.greenTimePercent >= 80 -> "Overall POSITIVE (Green ${report.greenTimePercent}%): ambient magnetic field stayed calm and balanced."
    report.greenTimePercent >= 50 -> "Mixed reading (Green ${report.greenTimePercent}% / Red ${report.redTimePercent}%): moderate magnetic fluctuation present."
    else -> "Overall NEGATIVE (Red ${report.redTimePercent}%): sustained high EMF or magnetic anomaly detected in this zone."
  }
  return "$stabilityNote $dropNote"
}

/**
 * Generates a multi-page A4 PDF report with summary Pie Chart, 16-Zone Comparison Bar Chart,
 * per-zone 1-minute fluctuation bar charts, zone pie charts, sudden-drop tables, and plain-English analysis.
 */
fun exportEmfScanPdf(
  context: Context,
  baselineUt: Float,
  orderedReports: List<EmfZoneScanReport>,
): Result<EmfPdfExportResult> = runCatching {
  require(orderedReports.isNotEmpty()) { "Scan at least one zone before saving the PDF report." }

  val pageW = 595
  val pageH = 842
  val margin = 30f
  val contentW = pageW - margin * 2f
  val doc = PdfDocument()

  val greenColor = Color.parseColor("#1B8A4E")
  val greenSoft = Color.parseColor("#E3F7EC")
  val redColor = Color.parseColor("#C62828")
  val redSoft = Color.parseColor("#FFEBEE")
  val brownDark = Color.parseColor("#2B1810")
  val brownPrimary = Color.parseColor("#5C3522")
  val goldAccent = Color.parseColor("#D97706")
  val cardBg = Color.parseColor("#FAF7F3")
  val borderGray = Color.parseColor("#D5CEC7")
  val mutedText = Color.parseColor("#6D5547")

  val paint = Paint(Paint.ANTI_ALIAS_FLAG)
  val timestampText = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date())
  val fileStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
  val fileName = "Astrolabe_EMF_16Zone_$fileStamp.pdf"

  fun drawPieChart(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    radius: Float,
    greenPct: Int,
    redPct: Int,
  ) {
    val rect = RectF(cx - radius, cy - radius, cx + radius, cy + radius)
    val greenSweep = (greenPct / 100f) * 360f
    val redSweep = 360f - greenSweep
    paint.style = Paint.Style.FILL
    paint.color = greenColor
    if (greenSweep > 0f) {
      canvas.drawArc(rect, -90f, greenSweep, true, paint)
    }
    paint.color = redColor
    if (redSweep > 0f) {
      canvas.drawArc(rect, -90f + greenSweep, redSweep, true, paint)
    }
    // Inner donut cutout for modern clarity
    paint.color = Color.WHITE
    canvas.drawCircle(cx, cy, radius * 0.56f, paint)
    paint.color = brownDark
    paint.textAlign = Paint.Align.CENTER
    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    paint.textSize = radius * 0.34f
    canvas.drawText("$greenPct%", cx, cy + radius * 0.05f, paint)
    paint.color = mutedText
    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
    paint.textSize = radius * 0.19f
    canvas.drawText("Positive", cx, cy + radius * 0.28f, paint)
    paint.textAlign = Paint.Align.LEFT
  }

  // ---------------- PAGE 1: EXECUTIVE SUMMARY ----------------
  var pageNum = 1
  val page1 = doc.startPage(PdfDocument.PageInfo.Builder(pageW, pageH, pageNum).create())
  val c1 = page1.canvas

  // Header Banner
  paint.style = Paint.Style.FILL
  paint.color = brownDark
  c1.drawRoundRect(RectF(margin, 26f, pageW - margin, 106f), 12f, 12f, paint)
  paint.color = goldAccent
  paint.strokeWidth = 2f
  paint.style = Paint.Style.STROKE
  c1.drawRoundRect(RectF(margin, 26f, pageW - margin, 106f), 12f, 12f, paint)

  paint.style = Paint.Style.FILL
  paint.color = Color.parseColor("#FFD54F")
  paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
  paint.textSize = 18f
  c1.drawText("Astrolab△E — 16-Zone EMF Analysis Report", margin + 16f, 56f, paint)
  paint.color = Color.WHITE
  paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
  paint.textSize = 10.5f
  c1.drawText("Private 1-Minute Directional Magnetometer Survey  •  Generated: $timestampText", margin + 16f, 76f, paint)
  c1.drawText(String.format(Locale.US, "Room Baseline: %.1f µT  •  Zones Scanned: %d / 16", baselineUt, orderedReports.size), margin + 16f, 92f, paint)

  // Overall stats
  val allSamples = orderedReports.flatMap { it.samples }
  val overallAvgPct = orderedReports.map { it.averagePercent }.average().roundToInt()
  val overallGreenPct = if (allSamples.isNotEmpty()) {
    ((allSamples.count { it.isPositive } * 100f) / allSamples.size).roundToInt()
  } else {
    orderedReports.map { it.greenTimePercent }.average().roundToInt()
  }
  val overallRedPct = (100 - overallGreenPct).coerceIn(0, 100)
  val totalDrops = orderedReports.sumOf { it.suddenDrops.size }
  val positiveZones = orderedReports.count { it.isOverallPositive }
  val negativeZones = orderedReports.size - positiveZones

  // 4 Summary KPI Boxes
  val kpiTop = 122f
  val kpiGap = 8f
  val kpiW = (contentW - kpiGap * 3) / 4f
  val kpis = listOf(
    Triple("Overall Avg", "$overallAvgPct%", if (overallAvgPct >= 60) greenColor else redColor),
    Triple("Positive Zones", "$positiveZones", greenColor),
    Triple("Negative Zones", "$negativeZones", redColor),
    Triple("Sudden Drops", "$totalDrops", if (totalDrops > 0) redColor else greenColor),
  )
  kpis.forEachIndexed { idx, (label, value, color) ->
    val x0 = margin + idx * (kpiW + kpiGap)
    paint.style = Paint.Style.FILL
    paint.color = cardBg
    c1.drawRoundRect(RectF(x0, kpiTop, x0 + kpiW, kpiTop + 56f), 8f, 8f, paint)
    paint.style = Paint.Style.STROKE
    paint.color = color
    paint.strokeWidth = 1.4f
    c1.drawRoundRect(RectF(x0, kpiTop, x0 + kpiW, kpiTop + 56f), 8f, 8f, paint)
    paint.style = Paint.Style.FILL
    paint.color = color
    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    paint.textSize = 18f
    paint.textAlign = Paint.Align.CENTER
    c1.drawText(value, x0 + kpiW / 2f, kpiTop + 28f, paint)
    paint.color = mutedText
    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
    paint.textSize = 9.5f
    c1.drawText(label, x0 + kpiW / 2f, kpiTop + 45f, paint)
    paint.textAlign = Paint.Align.LEFT
  }

  // Overall Pie Chart Box
  val pieCardTop = 194f
  paint.style = Paint.Style.FILL
  paint.color = Color.WHITE
  c1.drawRoundRect(RectF(margin, pieCardTop, pageW - margin, pieCardTop + 148f), 10f, 10f, paint)
  paint.style = Paint.Style.STROKE
  paint.color = borderGray
  paint.strokeWidth = 1f
  c1.drawRoundRect(RectF(margin, pieCardTop, pageW - margin, pieCardTop + 148f), 10f, 10f, paint)

  paint.style = Paint.Style.FILL
  paint.color = brownDark
  paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
  paint.textSize = 12f
  c1.drawText("Overall Time Distribution — Positive vs Negative EMF (Pie Chart)", margin + 14f, pieCardTop + 22f, paint)

  drawPieChart(c1, margin + 88f, pieCardTop + 86f, 48f, overallGreenPct, overallRedPct)

  val legX = margin + 165f
  paint.color = greenColor
  c1.drawRoundRect(RectF(legX, pieCardTop + 56f, legX + 12f, pieCardTop + 68f), 3f, 3f, paint)
  paint.color = brownDark
  paint.textSize = 11f
  paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
  c1.drawText("POSITIVE (Green): $overallGreenPct% of scan time", legX + 18f, pieCardTop + 66f, paint)
  paint.color = mutedText
  paint.textSize = 9f
  paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
  c1.drawText("Calm ambient magnetic field (22–68 µT, low jitter, Δ < 12 µT)", legX + 18f, pieCardTop + 80f, paint)

  paint.color = redColor
  c1.drawRoundRect(RectF(legX, pieCardTop + 94f, legX + 12f, pieCardTop + 106f), 3f, 3f, paint)
  paint.color = brownDark
  paint.textSize = 11f
  paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
  c1.drawText("NEGATIVE (Red): $overallRedPct% of scan time", legX + 18f, pieCardTop + 104f, paint)
  paint.color = mutedText
  paint.textSize = 9f
  paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
  c1.drawText("High EMF deviation, spikes, or nearby electrical/metal anomaly", legX + 18f, pieCardTop + 118f, paint)

  // 16-Zone Comparison Bar Chart
  val barCardTop = 358f
  val barCardH = 228f
  paint.style = Paint.Style.FILL
  paint.color = Color.WHITE
  c1.drawRoundRect(RectF(margin, barCardTop, pageW - margin, barCardTop + barCardH), 10f, 10f, paint)
  paint.style = Paint.Style.STROKE
  paint.color = borderGray
  paint.strokeWidth = 1f
  c1.drawRoundRect(RectF(margin, barCardTop, pageW - margin, barCardTop + barCardH), 10f, 10f, paint)

  paint.style = Paint.Style.FILL
  paint.color = brownDark
  paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
  paint.textSize = 12f
  c1.drawText("Zone-by-Zone Average % Comparison (Bar Chart)", margin + 14f, barCardTop + 22f, paint)

  val plotLeft = margin + 36f
  val plotRight = pageW - margin - 14f
  val plotTop = barCardTop + 42f
  val plotBottom = barCardTop + barCardH - 34f
  val plotW = plotRight - plotLeft
  val plotH = plotBottom - plotTop

  // Horizontal grid lines (0%, 50%, 60% threshold, 100%)
  listOf(0, 25, 50, 75, 100).forEach { pct ->
    val y = plotBottom - (pct / 100f) * plotH
    paint.style = Paint.Style.STROKE
    paint.color = if (pct == 50) Color.parseColor("#D7C7BA") else Color.parseColor("#EEE9E4")
    paint.strokeWidth = 0.8f
    c1.drawLine(plotLeft, y, plotRight, y, paint)
    paint.style = Paint.Style.FILL
    paint.color = mutedText
    paint.textSize = 8f
    paint.textAlign = Paint.Align.RIGHT
    c1.drawText("$pct%", plotLeft - 4f, y + 3f, paint)
  }
  paint.textAlign = Paint.Align.LEFT

  val slotW = plotW / orderedReports.size.coerceAtLeast(1)
  val bw = (slotW * 0.62f).coerceIn(10f, 28f)
  orderedReports.forEachIndexed { idx, rec ->
    val cx = plotLeft + idx * slotW + slotW / 2f
    val bh = (rec.averagePercent / 100f) * plotH
    val top = plotBottom - bh
    paint.style = Paint.Style.FILL
    paint.color = if (rec.isOverallPositive) greenColor else redColor
    c1.drawRoundRect(RectF(cx - bw / 2f, top, cx + bw / 2f, plotBottom), 3f, 3f, paint)

    paint.textAlign = Paint.Align.CENTER
    paint.color = brownDark
    paint.textSize = 7.5f
    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    c1.drawText("${rec.averagePercent}%", cx, top - 3f, paint)
    c1.drawText(rec.zoneCode, cx, plotBottom + 11f, paint)
    if (rec.suddenDrops.isNotEmpty()) {
      paint.color = redColor
      paint.textSize = 6.5f
      c1.drawText("${rec.suddenDrops.size}d", cx, plotBottom + 20f, paint)
    }
  }
  paint.textAlign = Paint.Align.LEFT

  // Quick Zone Table on Page 1
  val tblTop = barCardTop + barCardH + 14f
  paint.style = Paint.Style.FILL
  paint.color = brownPrimary
  c1.drawRoundRect(RectF(margin, tblTop, pageW - margin, tblTop + 20f), 4f, 4f, paint)
  paint.color = Color.WHITE
  paint.textSize = 8.5f
  paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
  c1.drawText("Zone", margin + 8f, tblTop + 13f, paint)
  c1.drawText("Avg %", margin + 95f, tblTop + 13f, paint)
  c1.drawText("Green / Red", margin + 150f, tblTop + 13f, paint)
  c1.drawText("Avg µT", margin + 235f, tblTop + 13f, paint)
  c1.drawText("Range µT", margin + 295f, tblTop + 13f, paint)
  c1.drawText("Drops", margin + 385f, tblTop + 13f, paint)
  c1.drawText("Status", margin + 440f, tblTop + 13f, paint)

  var ty = tblTop + 22f
  orderedReports.take(10).forEachIndexed { idx, rec ->
    if (idx % 2 == 0) {
      paint.style = Paint.Style.FILL
      paint.color = Color.parseColor("#FAF8F5")
      c1.drawRect(margin, ty - 2f, pageW - margin, ty + 13f, paint)
    }
    paint.style = Paint.Style.FILL
    paint.textSize = 8.2f
    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    paint.color = brownDark
    c1.drawText("${rec.zoneCode} (${rec.zoneNameEn.take(9)})", margin + 8f, ty + 9f, paint)
    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
    c1.drawText("${rec.averagePercent}%", margin + 95f, ty + 9f, paint)
    c1.drawText("${rec.greenTimePercent}% / ${rec.redTimePercent}%", margin + 150f, ty + 9f, paint)
    c1.drawText(String.format(Locale.US, "%.1f", rec.averageUt), margin + 235f, ty + 9f, paint)
    c1.drawText(String.format(Locale.US, "%.1f–%.1f", rec.minUt, rec.maxUt), margin + 295f, ty + 9f, paint)
    c1.drawText("${rec.suddenDrops.size}", margin + 385f, ty + 9f, paint)
    paint.color = if (rec.isOverallPositive) greenColor else redColor
    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    c1.drawText(if (rec.isOverallPositive) "POSITIVE" else "NEGATIVE", margin + 440f, ty + 9f, paint)
    ty += 15f
  }

  // Disclaimer Footer on Page 1
  paint.style = Paint.Style.FILL
  paint.color = mutedText
  paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
  paint.textSize = 7.8f
  c1.drawText("Note: Readings reflect physical magnetic/EMF anomalies (µT) detected by the mobile magnetometer (wiring, motors, appliances, metal) — not spiritual energy.", margin, pageH - 22f, paint)
  doc.finishPage(page1)

  // ---------------- DETAIL PAGES (2 ZONES PER PAGE) ----------------
  orderedReports.chunked(2).forEach { pair ->
    pageNum++
    val pg = doc.startPage(PdfDocument.PageInfo.Builder(pageW, pageH, pageNum).create())
    val cv = pg.canvas

    paint.style = Paint.Style.FILL
    paint.color = brownDark
    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    paint.textSize = 11f
    cv.drawText("Astrolab△E — Detailed 1-Minute Zone Analysis  (Page $pageNum)", margin, 28f, paint)
    paint.style = Paint.Style.STROKE
    paint.color = goldAccent
    paint.strokeWidth = 1f
    cv.drawLine(margin, 34f, pageW - margin, 34f, paint)

    pair.forEachIndexed { slot, rec ->
      val top = if (slot == 0) 48f else 442f
      val boxH = 376f
      val accent = if (rec.isOverallPositive) greenColor else redColor
      val softBg = if (rec.isOverallPositive) greenSoft else redSoft

      paint.style = Paint.Style.FILL
      paint.color = Color.WHITE
      cv.drawRoundRect(RectF(margin, top, pageW - margin, top + boxH), 10f, 10f, paint)
      paint.style = Paint.Style.STROKE
      paint.color = accent
      paint.strokeWidth = 1.4f
      cv.drawRoundRect(RectF(margin, top, pageW - margin, top + boxH), 10f, 10f, paint)

      // Zone Header Strip
      paint.style = Paint.Style.FILL
      paint.color = softBg
      cv.drawRoundRect(RectF(margin + 1f, top + 1f, pageW - margin - 1f, top + 44f), 9f, 9f, paint)
      paint.color = brownDark
      paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      paint.textSize = 13f
      cv.drawText("${rec.zoneCode} · ${rec.zoneNameEn}  (${String.format(Locale.US, "%.0f°", rec.targetDegrees)})", margin + 12f, top + 20f, paint)
      paint.color = mutedText
      paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
      paint.textSize = 9f
      cv.drawText(String.format(Locale.US, "Duration: %ds  •  Avg: %.1f µT  •  Min–Max: %.1f–%.1f µT  •  Peak Δ: %.1f µT", rec.scanDurationSec, rec.averageUt, rec.minUt, rec.maxUt, rec.peakDeltaUt), margin + 12f, top + 36f, paint)

      // Status Pill
      paint.color = accent
      cv.drawRoundRect(RectF(pageW - margin - 122f, top + 10f, pageW - margin - 10f, top + 34f), 12f, 12f, paint)
      paint.color = Color.WHITE
      paint.textAlign = Paint.Align.CENTER
      paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      paint.textSize = 9.5f
      cv.drawText("${if (rec.isOverallPositive) "POSITIVE" else "NEGATIVE"} · ${rec.averagePercent}%", pageW - margin - 66f, top + 25f, paint)
      paint.textAlign = Paint.Align.LEFT

      // Left: 60-Second Fluctuation Bar Chart
      val chLeft = margin + 28f
      val chTop = top + 66f
      val chW = 355f
      val chH = 122f
      val chBottom = chTop + chH

      paint.color = brownDark
      paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      paint.textSize = 9.5f
      cv.drawText("1-Minute Fluctuation Bar Chart (Green = Positive / Red = Negative)", margin + 12f, top + 58f, paint)

      listOf(0, 50, 100).forEach { pct ->
        val y = chBottom - (pct / 100f) * chH
        paint.style = Paint.Style.STROKE
        paint.color = Color.parseColor("#E8E2DC")
        paint.strokeWidth = 0.7f
        cv.drawLine(chLeft, y, chLeft + chW, y, paint)
        paint.style = Paint.Style.FILL
        paint.color = mutedText
        paint.textSize = 7.2f
        paint.textAlign = Paint.Align.RIGHT
        cv.drawText("$pct%", chLeft - 3f, y + 2.5f, paint)
      }
      paint.textAlign = Paint.Align.LEFT

      val bars = bucketSamplesForBarChart(rec.samples, rec.scanDurationSec, 60)
      if (bars.isNotEmpty()) {
        val step = chW / 60f
        val barW = (step * 0.72f).coerceAtLeast(2.2f)
        bars.forEachIndexed { bi, (pct, isPos) ->
          val bx = chLeft + bi * step
          val bh = (pct / 100f) * chH
          paint.style = Paint.Style.FILL
          paint.color = if (isPos) greenColor else redColor
          cv.drawRect(bx, chBottom - bh, bx + barW, chBottom, paint)
        }
        // Sudden drop markers
        rec.suddenDrops.forEach { d ->
          val dx = chLeft + (d.secondMark.coerceIn(0, rec.scanDurationSec) / rec.scanDurationSec.coerceAtLeast(1).toFloat()) * chW
          paint.style = Paint.Style.STROKE
          paint.color = Color.parseColor("#7F0000")
          paint.strokeWidth = 1.2f
          cv.drawLine(dx, chTop, dx, chBottom, paint)
          paint.style = Paint.Style.FILL
          cv.drawCircle(dx, chTop + 4f, 2.8f, paint)
        }
      }
      paint.color = mutedText
      paint.textSize = 7.2f
      paint.textAlign = Paint.Align.CENTER
      listOf(0, 15, 30, 45, 60).forEach { s ->
        val tx = chLeft + (s / 60f) * chW
        cv.drawText("${s}s", tx, chBottom + 10f, paint)
      }
      paint.textAlign = Paint.Align.LEFT

      // Right: Zone Pie Chart
      val pieCx = pageW - margin - 68f
      val pieCy = top + 126f
      paint.color = brownDark
      paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      paint.textSize = 9.5f
      paint.textAlign = Paint.Align.CENTER
      cv.drawText("Green / Red Split", pieCx, top + 58f, paint)
      paint.textAlign = Paint.Align.LEFT
      drawPieChart(cv, pieCx, pieCy, 42f, rec.greenTimePercent, rec.redTimePercent)
      paint.textAlign = Paint.Align.CENTER
      paint.textSize = 8f
      paint.color = greenColor
      cv.drawText("Green: ${rec.greenTimePercent}%", pieCx, pieCy + 54f, paint)
      paint.color = redColor
      cv.drawText("Red: ${rec.redTimePercent}%", pieCx, pieCy + 65f, paint)
      paint.textAlign = Paint.Align.LEFT

      // Sudden Drops Section
      val dropTop = chBottom + 24f
      paint.color = brownDark
      paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      paint.textSize = 9.5f
      cv.drawText("Sudden Drops Detected (${rec.suddenDrops.size})", margin + 12f, dropTop, paint)

      if (rec.suddenDrops.isEmpty()) {
        paint.color = greenColor
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paint.textSize = 8.5f
        cv.drawText("✓ No sudden drops (≥ 12%) detected during this ${rec.scanDurationSec}-second scan.", margin + 12f, dropTop + 16f, paint)
      } else {
        val dtHeader = dropTop + 6f
        paint.style = Paint.Style.FILL
        paint.color = redSoft
        cv.drawRect(margin + 12f, dtHeader, pageW - margin - 12f, dtHeader + 16f, paint)
        paint.color = redColor
        paint.textSize = 8f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        cv.drawText("Time", margin + 18f, dtHeader + 11f, paint)
        cv.drawText("Before → After", margin + 88f, dtHeader + 11f, paint)
        cv.drawText("Drop Amount", margin + 210f, dtHeader + 11f, paint)
        cv.drawText("EMF Reading", margin + 320f, dtHeader + 11f, paint)

        var dy = dtHeader + 26f
        rec.suddenDrops.sortedByDescending { it.dropDelta }.take(5).forEach { d ->
          paint.color = brownDark
          paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
          paint.textSize = 8f
          cv.drawText("00:${d.secondMark.toString().padStart(2, '0')}s", margin + 18f, dy, paint)
          cv.drawText("${d.fromPercent}% → ${d.toPercent}%", margin + 88f, dy, paint)
          paint.color = redColor
          paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
          cv.drawText("-${d.dropDelta}%", margin + 210f, dy, paint)
          paint.color = brownDark
          paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
          cv.drawText(String.format(Locale.US, "%.1f µT", d.microTesla), margin + 320f, dy, paint)
          dy += 13f
        }
        if (rec.suddenDrops.size > 5) {
          paint.color = mutedText
          paint.textSize = 7.5f
          cv.drawText("+ ${rec.suddenDrops.size - 5} more minor drops recorded.", margin + 18f, dy, paint)
        }
      }

      // Explanation Box at bottom of zone card
      val expTop = top + boxH - 54f
      paint.style = Paint.Style.FILL
      paint.color = cardBg
      cv.drawRoundRect(RectF(margin + 12f, expTop, pageW - margin - 12f, top + boxH - 10f), 6f, 6f, paint)
      paint.color = brownDark
      paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
      paint.textSize = 8f
      val words = buildInterpretationText(rec).split(" ")
      var line = ""
      var ly = expTop + 14f
      val maxLineW = contentW - 38f
      words.forEach { w ->
        val candidate = if (line.isEmpty()) w else "$line $w"
        if (paint.measureText(candidate) > maxLineW) {
          cv.drawText(line, margin + 18f, ly, paint)
          line = w
          ly += 11f
        } else {
          line = candidate
        }
      }
      if (line.isNotEmpty() && ly < top + boxH - 12f) {
        cv.drawText(line, margin + 18f, ly, paint)
      }
    }

    doc.finishPage(pg)
  }

  // Save to cache/exports for FileProvider sharing
  val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
  val cacheFile = File(exportDir, fileName)
  FileOutputStream(cacheFile).use { fos -> doc.writeTo(fos) }

  // Also save copy to Downloads/Astrolabe via zero-permission MediaStore (API 29+)
  var savedToDownloads = false
  if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
    runCatching {
      val resolver = context.contentResolver
      val values = ContentValues().apply {
        put(MediaStore.Downloads.DISPLAY_NAME, fileName)
        put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
        put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/Astrolabe")
        put(MediaStore.Downloads.IS_PENDING, 1)
      }
      val dlUri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
      if (dlUri != null) {
        resolver.openOutputStream(dlUri)?.use { out ->
          cacheFile.inputStream().use { inp -> inp.copyTo(out) }
        }
        values.clear()
        values.put(MediaStore.Downloads.IS_PENDING, 0)
        resolver.update(dlUri, values, null, null)
        savedToDownloads = true
      }
    }
  }
  doc.close()

  val shareUri = FileProvider.getUriForFile(
    context,
    "${context.packageName}.fileprovider",
    cacheFile,
  )
  EmfPdfExportResult(
    fileName = fileName,
    savedToDownloads = savedToDownloads,
    shareUri = shareUri,
  )
}
