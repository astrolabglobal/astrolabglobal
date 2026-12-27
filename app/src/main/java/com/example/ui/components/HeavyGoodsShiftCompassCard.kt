package com.example.ui.components

import android.graphics.Paint
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.vastu.VastuAuditFinding
import com.example.vastu.WeakVastuAuditEngine
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

private val ShiftRed = Color(0xFFC62828)
private val ShiftGreen = Color(0xFF1B8A4E)
private val ShiftCardBg = Color(0xFFFFF8E1)
private val ShiftGoldBorder = Color(0xFFD4A017)

/**
 * Visual compass guide card for Heavy Goods placed in a wrong direction.
 * Draws a clear compass dial with a bold arrow pointing from the current wrong
 * degree to the ideal South-West (SW · 225°) placement, plus the 2-pc 9-Triangle Plate fallback.
 */
@Composable
fun HeavyGoodsShiftCompassCard(
  finding: VastuAuditFinding,
  modifier: Modifier = Modifier,
) {
  val targetDegree = 225f // SW - Best direction for Heavy Goods
  val plateColor = WeakVastuAuditEngine.colorForZone(finding.zone.code)

  Surface(
    shape = RoundedCornerShape(14.dp),
    color = ShiftCardBg,
    border = BorderStroke(1.5.dp, ShiftGoldBorder),
    modifier = modifier
      .fillMaxWidth()
      .testTag("heavy_goods_shift_compass_card"),
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Default.Explore,
          contentDescription = "Heavy goods shift compass arrow",
          tint = ShiftRed,
          modifier = Modifier.size(20.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Shift Heavy Goods → Best Direction (SW · 225°)",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = ShiftRed,
          )
          Text(
            text = "भारी सामान को ${finding.zone.code} (${finding.degree.toInt()}°) से दक्षिण-पश्चिम (SW · 225°) में शिफ्ट करें",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF5A3B00),
          )
        }
      }

      // Compass diagram with bold shifting arrow
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(210.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(Color(0xFFFAF3E0))
          .padding(6.dp),
        contentAlignment = Alignment.Center,
      ) {
        Canvas(
          modifier = Modifier
            .fillMaxWidth()
            .height(198.dp)
            .testTag("heavy_goods_compass_canvas"),
        ) {
          val cx = size.width / 2f
          val cy = size.height / 2f
          val radius = min(cx, cy) - 24.dp.toPx()

          // Outer & inner compass rings
          drawCircle(
            color = Color(0xFFFFFFFF),
            radius = radius,
            center = Offset(cx, cy),
          )
          drawCircle(
            color = ShiftGoldBorder,
            radius = radius,
            center = Offset(cx, cy),
            style = Stroke(width = 2.5.dp.toPx()),
          )
          drawCircle(
            color = Color(0xFFE0D2B0),
            radius = radius * 0.68f,
            center = Offset(cx, cy),
            style = Stroke(width = 1.dp.toPx()),
          )

          // Highlight SW auspicious wedge (213.75° to 236.25° -> expanded slightly for clarity)
          drawArc(
            color = ShiftGreen.copy(alpha = 0.22f),
            startAngle = 202.5f - 90f,
            sweepAngle = 45f,
            useCenter = true,
            topLeft = Offset(cx - radius, cy - radius),
            size = androidx.compose.ui.geometry.Size(radius * 2f, radius * 2f),
          )

          // Degree ticks & 8 compass labels
          val labels = listOf(
            0f to "N",
            45f to "NE",
            90f to "E",
            135f to "SE",
            180f to "S",
            225f to "SW",
            270f to "W",
            315f to "NW",
          )
          val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            textSize = 11.5.dp.toPx()
            isFakeBoldText = true
          }
          labels.forEach { (deg, lbl) ->
            val rad = (deg - 90f) * PI / 180.0
            val tx = cx + (radius + 14.dp.toPx()) * cos(rad).toFloat()
            val ty = cy + (radius + 14.dp.toPx()) * sin(rad).toFloat() + 4.dp.toPx()
            val tickStart = Offset(
              cx + (radius - 6.dp.toPx()) * cos(rad).toFloat(),
              cy + (radius - 6.dp.toPx()) * sin(rad).toFloat(),
            )
            val tickEnd = Offset(
              cx + radius * cos(rad).toFloat(),
              cy + radius * sin(rad).toFloat(),
            )
            drawLine(
              color = if (lbl == "SW") ShiftGreen else Color(0xFF7D6B4F),
              start = tickStart,
              end = tickEnd,
              strokeWidth = if (lbl == "SW") 3.dp.toPx() else 1.5.dp.toPx(),
            )
            textPaint.color = when (lbl) {
              "SW" -> android.graphics.Color.rgb(27, 138, 78)
              "N" -> android.graphics.Color.rgb(198, 40, 40)
              else -> android.graphics.Color.rgb(80, 62, 34)
            }
            drawContext.canvas.nativeCanvas.drawText(lbl, tx, ty, textPaint)
          }

          fun pointAt(deg: Float, dist: Float): Offset {
            val rad = (deg - 90f) * PI / 180.0
            return Offset(cx + dist * cos(rad).toFloat(), cy + dist * sin(rad).toFloat())
          }

          // Current wrong Heavy Goods position
          val fromPt = pointAt(finding.degree, radius * 0.72f)
          // Target best position SW 225°
          val toPt = pointAt(targetDegree, radius * 0.72f)

          // Pulsing-style target halo at SW
          drawCircle(
            color = ShiftGreen.copy(alpha = 0.25f),
            radius = 16.dp.toPx(),
            center = toPt,
          )
          drawCircle(
            color = ShiftGreen,
            radius = 8.dp.toPx(),
            center = toPt,
          )

          // Bold shifting arrow from wrong spot to SW
          val dx = toPt.x - fromPt.x
          val dy = toPt.y - fromPt.y
          val len = kotlin.math.sqrt(dx * dx + dy * dy)
          if (len > 20f) {
            val ux = dx / len
            val uy = dy / len
            val arrowStart = Offset(fromPt.x + ux * 10.dp.toPx(), fromPt.y + uy * 10.dp.toPx())
            val arrowEnd = Offset(toPt.x - ux * 11.dp.toPx(), toPt.y - uy * 11.dp.toPx())
            drawLine(
              color = ShiftGreen,
              start = arrowStart,
              end = arrowEnd,
              strokeWidth = 4.dp.toPx(),
              cap = StrokeCap.Round,
            )
            // Arrowhead
            val angle = atan2(dy, dx)
            val headLen = 13.dp.toPx()
            val headAngle = 0.48
            val left = Offset(
              arrowEnd.x - headLen * cos(angle - headAngle).toFloat(),
              arrowEnd.y - headLen * sin(angle - headAngle).toFloat(),
            )
            val right = Offset(
              arrowEnd.x - headLen * cos(angle + headAngle).toFloat(),
              arrowEnd.y - headLen * sin(angle + headAngle).toFloat(),
            )
            val path = Path().apply {
              moveTo(arrowEnd.x + ux * 3.dp.toPx(), arrowEnd.y + uy * 3.dp.toPx())
              lineTo(left.x, left.y)
              lineTo(right.x, right.y)
              close()
            }
            drawPath(path = path, color = ShiftGreen)
          }

          // Wrong current dot drawn on top
          drawCircle(
            color = ShiftRed.copy(alpha = 0.22f),
            radius = 14.dp.toPx(),
            center = fromPt,
          )
          drawCircle(
            color = ShiftRed,
            radius = 7.dp.toPx(),
            center = fromPt,
          )

          // Small labels inside canvas for Now & Shift Here
          val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            textSize = 9.5.dp.toPx()
            isFakeBoldText = true
          }
          badgePaint.color = android.graphics.Color.rgb(198, 40, 40)
          drawContext.canvas.nativeCanvas.drawText("NOW ${finding.zone.code}", fromPt.x, fromPt.y - 12.dp.toPx(), badgePaint)
          badgePaint.color = android.graphics.Color.rgb(27, 138, 78)
          drawContext.canvas.nativeCanvas.drawText("BEST SW", toPt.x, toPt.y + 18.dp.toPx(), badgePaint)
        }
      }

      // Legend row
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "● Wrong: ${finding.zone.code} (${finding.degree.toInt()}°)",
          fontFamily = JetBrainsMonoFamily,
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
          color = ShiftRed,
        )
        Text(
          text = "➜ Shift to: SW (225°) / S / W",
          fontFamily = JetBrainsMonoFamily,
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
          color = ShiftGreen,
        )
      }

      // Fallback instruction when shifting isn't possible
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFFFFEBEE),
        border = BorderStroke(1.dp, ShiftRed.copy(alpha = 0.65f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(9.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Default.WarningAmber,
            contentDescription = null,
            tint = ShiftRed,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = "If shifting is not possible: install 2 pcs of 9 Triangle Plate (3×3 in) — $plateColor color.\nयदि शिफ्ट करना संभव न हो तो: 2 नग 9 त्रिकोण प्लेट ($plateColor रंग) लगाएँ।",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = Color(0xFF6B1414),
          )
        }
      }
      Spacer(modifier = Modifier.height(1.dp))
    }
  }
}
