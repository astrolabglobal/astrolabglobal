package com.example.ui.components

import android.graphics.Paint
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.astrology.AshtakvargaSummary
import com.example.astrology.DashaAntarTenYearEntry
import com.example.astrology.KpMonthPrediction
import com.example.astrology.ShadbalaEntry
import com.example.astrology.ZodiacSign
import com.example.ui.theme.CelestialOutline
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.IndigoElevated
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted
import java.util.Locale

private val AdvGreen = Color(0xFF1B8A4E)
private val AdvAmber = Color(0xFFD98200)
private val AdvRed = Color(0xFFC62828)

@Composable
fun ShadbalaBarChartCard(
  entries: List<ShadbalaEntry>,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = IndigoElevated,
    border = BorderStroke(1.2.dp, ChampagneGold.copy(alpha = 0.65f)),
    modifier = modifier
      .fillMaxWidth()
      .testTag("advanced_shadbala_chart_card"),
  ) {
    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Text(
        text = "Shadbala Strength Graph (% of Required Rupas)",
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        color = ChampagneGold,
      )
      Text(
        text = "Green ≥ 100% (Strong) · Red < 100% (Needs Lal Kitab Support)",
        style = MaterialTheme.typography.labelSmall,
        color = StarlightMuted,
      )
      entries.forEach { s ->
        val barColor = if (s.isStrong) AdvGreen else AdvRed
        val frac = (s.strengthPercent / 150f).coerceIn(0.06f, 1f)
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = "#${s.rank} ${s.planet.displayName} (${s.planet.vedicName})",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = StarlightIvory,
            )
            Text(
              text = "${String.format(Locale.US, "%.2f", s.totalRupas)} / ${s.minRequiredRupas} R (${s.strengthPercent}%)",
              fontFamily = JetBrainsMonoFamily,
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = barColor,
            )
          }
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(10.dp)
              .clip(RoundedCornerShape(5.dp))
              .background(Color(0xFFE0E0E0)),
          ) {
            Box(
              modifier = Modifier
                .fillMaxWidth(frac)
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(barColor),
            )
          }
        }
      }
    }
  }
}

@Composable
fun AshtakvargaSavChartCard(
  summary: AshtakvargaSummary,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = IndigoElevated,
    border = BorderStroke(1.2.dp, ChampagneGold.copy(alpha = 0.65f)),
    modifier = modifier
      .fillMaxWidth()
      .testTag("advanced_ashtakvarga_chart_card"),
  ) {
    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Text(
        text = "Sarvashtakvarga 12-Sign Bindu Chart (Total = ${summary.sarvaTotal})",
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        color = ChampagneGold,
      )
      Text(
        text = "Green ≥ 30 (Very Strong) · Gold 25–29 (Balanced) · Red < 25 (Sensitive)",
        style = MaterialTheme.typography.labelSmall,
        color = StarlightMuted,
      )
      Canvas(
        modifier = Modifier
          .fillMaxWidth()
          .height(155.dp),
      ) {
        val maxVal = (summary.sarvaBySign.maxOrNull() ?: 36).coerceAtLeast(36).toFloat()
        val chartH = size.height - 34.dp.toPx()
        val slotW = size.width / 12f
        val lblPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          textAlign = Paint.Align.CENTER
          textSize = 9.dp.toPx()
          isFakeBoldText = true
          color = android.graphics.Color.rgb(60, 42, 10)
        }
        // Reference 28-bindu average line
        val avgY = 14.dp.toPx() + (chartH * (1f - 28f / maxVal))
        drawLine(
          color = Color(0xFF9E9E9E),
          start = Offset(0f, avgY),
          end = Offset(size.width, avgY),
          strokeWidth = 1.dp.toPx(),
        )
        summary.sarvaBySign.forEachIndexed { idx, bindu ->
          val bx = idx * slotW + 3.dp.toPx()
          val bw = (slotW - 6.dp.toPx()).coerceAtLeast(6f)
          val bh = (bindu / maxVal) * chartH
          val top = 14.dp.toPx() + (chartH - bh)
          val col = when {
            bindu >= 30 -> AdvGreen
            bindu >= 25 -> AdvAmber
            else -> AdvRed
          }
          drawRoundRect(
            color = col,
            topLeft = Offset(bx, top),
            size = Size(bw, bh),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
          )
          drawContext.canvas.nativeCanvas.drawText(bindu.toString(), bx + bw / 2f, top - 3.dp.toPx(), lblPaint)
          drawContext.canvas.nativeCanvas.drawText(
            ZodiacSign.entries[idx].shortName,
            bx + bw / 2f,
            size.height - 4.dp.toPx(),
            lblPaint,
          )
        }
      }
    }
  }
}

@Composable
fun AshtakvargaBavMatrixCard(
  summary: AshtakvargaSummary,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = Color(0xFFFFFCF5),
    border = BorderStroke(1.dp, CelestialOutline),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Text(
        text = "Bhinnashtakvarga (BAV) Heatmap Table",
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
        color = Color(0xFF3E2A00),
      )
      Column(modifier = Modifier.horizontalScroll(rememberScrollState())) {
        Row(modifier = Modifier.padding(bottom = 4.dp)) {
          Text("Pl.", modifier = Modifier.width(38.dp), style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color.Black)
          ZodiacSign.entries.forEach { z ->
            Text(z.shortName, modifier = Modifier.width(30.dp), style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color(0xFF5A4200))
          }
          Text("Sum", modifier = Modifier.width(34.dp), style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = AdvGreen)
        }
        summary.bhinnaTables.forEach { tbl ->
          Row(
            modifier = Modifier.padding(vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              tbl.planet.kundliCode,
              modifier = Modifier.width(38.dp),
              fontFamily = JetBrainsMonoFamily,
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = Color(0xFF4A148C),
            )
            tbl.bindusBySign.forEach { b ->
              val bg = when {
                b >= 5 -> Color(0xFFC8E6C9)
                b == 4 -> Color(0xFFFFF3CD)
                else -> Color(0xFFFFCDD2)
              }
              Box(
                modifier = Modifier
                  .width(28.dp)
                  .padding(end = 2.dp)
                  .clip(RoundedCornerShape(4.dp))
                  .background(bg)
                  .padding(vertical = 2.dp),
                contentAlignment = Alignment.Center,
              ) {
                Text(b.toString(), fontFamily = JetBrainsMonoFamily, style = MaterialTheme.typography.labelSmall, color = Color.Black)
              }
            }
            Text(
              tbl.total.toString(),
              modifier = Modifier.width(34.dp).padding(start = 4.dp),
              fontFamily = JetBrainsMonoFamily,
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = AdvGreen,
            )
          }
        }
      }
    }
  }
}

@Composable
fun DashaTenYearBarCard(
  antars: List<DashaAntarTenYearEntry>,
  modifier: Modifier = Modifier,
) {
  if (antars.isEmpty()) return
  val totalSpan = (antars.last().endMillis - antars.first().startMillis).coerceAtLeast(1L).toFloat()
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = IndigoElevated,
    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.65f)),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Text(
        text = "10-Year Vimshottari Timeline Strip (MD–AD)",
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        color = ChampagneGold,
      )
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .height(28.dp)
          .clip(RoundedCornerShape(8.dp)),
      ) {
        antars.forEach { ad ->
          val weight = ((ad.endMillis - ad.startMillis).coerceAtLeast(1L).toFloat() / totalSpan).coerceAtLeast(0.02f)
          Box(
            modifier = Modifier
              .weight(weight)
              .height(28.dp)
              .background(Color(ad.antarLord.colorHex))
              .padding(horizontal = 2.dp),
            contentAlignment = Alignment.Center,
          ) {
            if (weight >= 0.08f) {
              Text(
                text = ad.antarLord.displayName.take(2),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                maxLines = 1,
              )
            }
          }
        }
      }
      Text(
        text = "Tap any Antardasha card below to expand Shukshma (PD) and Pran Dasha levels with Lal Kitab remedies.",
        style = MaterialTheme.typography.labelSmall,
        color = StarlightMuted,
      )
    }
  }
}

@Composable
fun KpTenYearTimelineChartCard(
  monthlyEvents: List<KpMonthPrediction>,
  modifier: Modifier = Modifier,
) {
  val yearlyAverages = monthlyEvents
    .groupBy { it.year }
    .entries
    .sortedBy { it.key }
    .map { (yr, list) -> yr to list.map { it.score }.average().toInt() }

  Surface(
    shape = RoundedCornerShape(14.dp),
    color = IndigoElevated,
    border = BorderStroke(1.2.dp, ChampagneGold.copy(alpha = 0.65f)),
    modifier = modifier
      .fillMaxWidth()
      .testTag("advanced_kp_10yr_chart_card"),
  ) {
    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Text(
        text = "KP 10-Year Yearly Event Strength Graph",
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        color = ChampagneGold,
      )
      Text(
        text = "Combined score from Placidus cusps, Vimshottari MD–AD–PD, transits & KP event formulas",
        style = MaterialTheme.typography.labelSmall,
        color = StarlightMuted,
      )
      if (yearlyAverages.isNotEmpty()) {
        Canvas(
          modifier = Modifier
            .fillMaxWidth()
            .height(130.dp),
        ) {
          val w = size.width
          val h = size.height - 22.dp.toPx()
          val stepX = if (yearlyAverages.size > 1) (w - 28.dp.toPx()) / (yearlyAverages.size - 1) else 0f
          val path = Path()
          val lblPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            textSize = 8.5.dp.toPx()
            isFakeBoldText = true
            color = android.graphics.Color.rgb(60, 42, 10)
          }
          yearlyAverages.forEachIndexed { i, (yr, score) ->
            val px = 14.dp.toPx() + i * stepX
            val py = 12.dp.toPx() + h * (1f - (score.coerceIn(10, 100) / 100f))
            if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
            drawCircle(
              color = if (score >= 60) AdvGreen else if (score >= 46) AdvAmber else AdvRed,
              radius = 5.dp.toPx(),
              center = Offset(px, py),
            )
            drawContext.canvas.nativeCanvas.drawText("$score%", px, py - 8.dp.toPx(), lblPaint)
            drawContext.canvas.nativeCanvas.drawText(yr.toString().takeLast(2), px, size.height - 3.dp.toPx(), lblPaint)
          }
          drawPath(path = path, color = ChampagneGold, style = Stroke(width = 2.5.dp.toPx()))
        }
      }
    }
  }
}
