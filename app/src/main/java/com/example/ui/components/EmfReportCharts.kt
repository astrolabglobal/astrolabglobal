package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PaymentGreen
import com.example.ui.theme.SquareCopper
import com.example.ui.theme.StarlightDim
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun EmfGaugeMeter(
  scorePercent: Int,
  microTesla: Float,
  meterColor: Color,
  modifier: Modifier = Modifier,
) {
  val animatedSweep by animateFloatAsState(
    targetValue = (scorePercent / 100f).coerceIn(0f, 1f),
    animationSpec = spring(),
    label = "emfGaugeSweep",
  )

  Box(
    modifier = modifier
      .fillMaxWidth()
      .height(126.dp),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.size(width = 210.dp, height = 118.dp)) {
      val strokeW = 17.dp.toPx()
      val arcSize = Size(size.width - strokeW, size.width - strokeW)
      val topLeft = Offset(strokeW / 2f, strokeW / 2f)

      drawArc(
        color = Color.Black.copy(alpha = 0.10f),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = strokeW, cap = StrokeCap.Round),
      )
      drawArc(
        color = meterColor,
        startAngle = 180f,
        sweepAngle = 180f * animatedSweep,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = strokeW, cap = StrokeCap.Round),
      )

      val angleRad = Math.toRadians(180.0 + 180.0 * animatedSweep)
      val radius = (size.width - strokeW) / 2f
      val cx = size.width / 2f
      val cy = strokeW / 2f + radius
      val dotX = (cx + radius * cos(angleRad)).toFloat()
      val dotY = (cy + radius * sin(angleRad)).toFloat()
      drawCircle(color = Color.White, radius = 9.dp.toPx(), center = Offset(dotX, dotY))
      drawCircle(color = meterColor, radius = 5.5.dp.toPx(), center = Offset(dotX, dotY))
    }

    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.padding(top = 34.dp),
    ) {
      Text(
        text = "$scorePercent%",
        style = MaterialTheme.typography.headlineMedium.copy(
          fontFamily = JetBrainsMonoFamily,
          fontWeight = FontWeight.ExtraBold,
        ),
        color = meterColor,
      )
      Text(
        text = String.format(Locale.US, "%.1f µT", microTesla),
        style = MaterialTheme.typography.labelLarge.copy(
          fontFamily = JetBrainsMonoFamily,
          fontWeight = FontWeight.Bold,
        ),
        color = StarlightIvory,
      )
    }
  }
}

@Composable
fun EmfFluctuationBarChart(
  samples: List<EmfSamplePoint>,
  suddenDrops: List<EmfDropEvent>,
  durationSec: Int = 60,
  modifier: Modifier = Modifier,
) {
  val bars = bucketSamplesForBarChart(samples, durationSec, 60)

  Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(92.dp)
        .clip(RoundedCornerShape(8.dp))
        .background(Color(0xFFF9F7F4))
        .padding(horizontal = 6.dp, vertical = 6.dp),
    ) {
      Canvas(modifier = Modifier.fillMaxWidth().height(80.dp)) {
        val h = size.height
        val w = size.width

        // 50% & 100% guide lines
        listOf(0f, 0.5f, 1f).forEach { frac ->
          val y = h * (1f - frac)
          drawLine(
            color = Color.Black.copy(alpha = 0.08f),
            start = Offset(0f, y),
            end = Offset(w, y),
            strokeWidth = 1.dp.toPx(),
          )
        }

        if (bars.isNotEmpty()) {
          val slotW = w / 60f
          val barW = (slotW * 0.72f).coerceAtLeast(1.8.dp.toPx())
          bars.forEachIndexed { idx, (pct, isPos) ->
            val bh = (pct / 100f).coerceIn(0.04f, 1f) * h
            drawRoundRect(
              color = if (isPos) PaymentGreen else SquareCopper,
              topLeft = Offset(idx * slotW, h - bh),
              size = Size(barW, bh),
              cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx()),
            )
          }

          // Sudden drop vertical lines + top dot
          val safeDur = durationSec.coerceAtLeast(1).toFloat()
          suddenDrops.forEach { d ->
            val dx = ((d.secondMark / safeDur).coerceIn(0f, 1f)) * w
            drawLine(
              color = Color(0xFF7F0000),
              start = Offset(dx, 0f),
              end = Offset(dx, h),
              strokeWidth = 1.4.dp.toPx(),
            )
            drawCircle(
              color = Color(0xFF7F0000),
              radius = 3.dp.toPx(),
              center = Offset(dx, 3.dp.toPx()),
            )
          }
        }
      }
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      Text("0s", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontFamily = JetBrainsMonoFamily), color = StarlightDim)
      Text("15s", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontFamily = JetBrainsMonoFamily), color = StarlightDim)
      Text("30s", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontFamily = JetBrainsMonoFamily), color = StarlightDim)
      Text("45s", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontFamily = JetBrainsMonoFamily), color = StarlightDim)
      Text("${durationSec}s", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontFamily = JetBrainsMonoFamily), color = StarlightDim)
    }
  }
}

@Composable
fun EmfPositiveNegativePieChart(
  greenPercent: Int,
  redPercent: Int,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(14.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      modifier = Modifier.size(86.dp),
      contentAlignment = Alignment.Center,
    ) {
      Canvas(modifier = Modifier.size(82.dp)) {
        val strokeW = 14.dp.toPx()
        val rectSize = Size(size.width - strokeW, size.height - strokeW)
        val topLeft = Offset(strokeW / 2f, strokeW / 2f)
        val greenSweep = (greenPercent / 100f).coerceIn(0f, 1f) * 360f
        val redSweep = 360f - greenSweep

        if (greenSweep > 0f) {
          drawArc(
            color = PaymentGreen,
            startAngle = -90f,
            sweepAngle = greenSweep,
            useCenter = false,
            topLeft = topLeft,
            size = rectSize,
            style = Stroke(width = strokeW, cap = StrokeCap.Butt),
          )
        }
        if (redSweep > 0f) {
          drawArc(
            color = SquareCopper,
            startAngle = -90f + greenSweep,
            sweepAngle = redSweep,
            useCenter = false,
            topLeft = topLeft,
            size = rectSize,
            style = Stroke(width = strokeW, cap = StrokeCap.Butt),
          )
        }
      }
      Text(
        text = "$greenPercent%",
        style = MaterialTheme.typography.titleSmall.copy(
          fontFamily = JetBrainsMonoFamily,
          fontWeight = FontWeight.ExtraBold,
        ),
        color = if (greenPercent >= 60) PaymentGreen else SquareCopper,
      )
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(modifier = Modifier.size(10.dp).clip(RoundedCornerShape(3.dp)).background(PaymentGreen))
        Text(
          text = "Positive (Green): $greenPercent%",
          style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
          color = PaymentGreen,
        )
      }
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(modifier = Modifier.size(10.dp).clip(RoundedCornerShape(3.dp)).background(SquareCopper))
        Text(
          text = "Negative (Red): $redPercent%",
          style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
          color = SquareCopper,
        )
      }
      Text(
        text = "Share of the 1-minute reading spent in balanced vs anomaly zones.",
        style = MaterialTheme.typography.labelSmall,
        color = StarlightMuted,
      )
    }
  }
}
