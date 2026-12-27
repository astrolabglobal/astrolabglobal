package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.CelestialOutlineSubtle
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.IndigoElevated
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class EnergyBarItem(
  val label: String,
  val subtitle: String = "",
  val scorePercent: Int,
  val color: Color,
)

data class ChartSegment(
  val label: String,
  val value: Float,
  val color: Color,
)

data class ColumnBarData(
  val label: String,
  val valuePercent: Int,
  val color: Color,
)

data class RadarAxis(
  val label: String,
  val valueFraction: Float, // 0f..1f
  val color: Color,
)

/**
 * Reusable hero picture banner with Coil AsyncImage decoding, preview fallback, and scrim.
 */
@Composable
fun VisualReportHeroPicture(
  @DrawableRes drawableRes: Int,
  contentDescription: String,
  badgeText: String,
  title: String,
  subtitle: String,
  modifier: Modifier = Modifier,
  aspectRatio: Float = 16f / 9f,
) {
  val previewPainter = if (LocalInspectionMode.current) painterResource(drawableRes) else null
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = ObsidianNight,
    border = BorderStroke(1.2.dp, ChampagneGold.copy(alpha = 0.65f)),
    modifier = modifier.fillMaxWidth(),
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .aspectRatio(aspectRatio),
    ) {
      AsyncImage(
        model = drawableRes,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = ContentScale.Crop,
        modifier = Modifier.matchParentSize(),
      )
      Box(
        modifier = Modifier
          .matchParentSize()
          .background(
            Brush.verticalGradient(
              colors = listOf(
                Color.Black.copy(alpha = 0.12f),
                Color.Black.copy(alpha = 0.35f),
                Color(0xE60B0F26),
              ),
            ),
          ),
      )
      Column(
        modifier = Modifier
          .align(Alignment.BottomStart)
          .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        if (badgeText.isNotBlank()) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = ChampagneGold.copy(alpha = 0.92f),
          ) {
            Text(
              text = badgeText,
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
              color = ObsidianNight,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            )
          }
        }
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = Color.White,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = Color(0xFFE6EAF8),
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

/**
 * Multi-colored horizontal energy bar graph used across Numerology, Palmistry, Kundli & Vastu.
 */
@Composable
fun ColorfulEnergyBarsCard(
  title: String,
  subtitle: String,
  bars: List<EnergyBarItem>,
  modifier: Modifier = Modifier,
  cardTestTag: String = "energy_bars_card",
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MidnightSurface,
    border = BorderStroke(1.dp, CelestialOutlineSubtle),
    modifier = modifier
      .fillMaxWidth()
      .testTag(cardTestTag),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = StarlightIvory,
        )
        if (subtitle.isNotBlank()) {
          Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = StarlightMuted,
          )
        }
      }
      bars.forEach { bar ->
        val animatedFraction by animateFloatAsState(
          targetValue = (bar.scorePercent / 100f).coerceIn(0.04f, 1f),
          animationSpec = tween(durationMillis = 550),
          label = "bar_${bar.label}",
        )
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              modifier = Modifier.weight(1f),
            ) {
              Box(
                modifier = Modifier
                  .size(9.dp)
                  .clip(CircleShape)
                  .background(bar.color),
              )
              Text(
                text = bar.label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = StarlightIvory,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Text(
              text = "${bar.scorePercent}%",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              color = bar.color,
            )
          }
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(10.dp)
              .clip(RoundedCornerShape(6.dp))
              .background(IndigoElevated),
          ) {
            Box(
              modifier = Modifier
                .fillMaxWidth(animatedFraction)
                .height(10.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(
                  Brush.horizontalGradient(
                    colors = listOf(bar.color.copy(alpha = 0.78f), bar.color),
                  ),
                ),
            )
          }
          if (bar.subtitle.isNotBlank()) {
            Text(
              text = bar.subtitle,
              style = MaterialTheme.typography.labelSmall,
              color = StarlightMuted,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }
  }
}

/**
 * Multi-colored Canvas Donut Balance Chart with center KPI and color legend.
 */
@Composable
fun DonutBalanceChartCard(
  title: String,
  subtitle: String,
  segments: List<ChartSegment>,
  centerPrimary: String,
  centerSecondary: String,
  modifier: Modifier = Modifier,
  cardTestTag: String = "donut_chart_card",
) {
  val total = segments.sumOf { it.value.coerceAtLeast(0f).toDouble() }.toFloat().coerceAtLeast(0.001f)
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MidnightSurface,
    border = BorderStroke(1.dp, CelestialOutlineSubtle),
    modifier = modifier
      .fillMaxWidth()
      .testTag(cardTestTag),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = StarlightIvory,
        )
        if (subtitle.isNotBlank()) {
          Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = StarlightMuted,
          )
        }
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        Box(
          modifier = Modifier.size(124.dp),
          contentAlignment = Alignment.Center,
        ) {
          Canvas(modifier = Modifier.size(116.dp)) {
            val strokePx = 18.dp.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(size.width - strokePx, size.height - strokePx)
            // Background track
            drawArc(
              color = Color(0xFF283055),
              startAngle = 0f,
              sweepAngle = 360f,
              useCenter = false,
              topLeft = Offset(inset, inset),
              size = arcSize,
              style = Stroke(width = strokePx),
            )
            var startAngle = -90f
            segments.forEach { seg ->
              val v = seg.value.coerceAtLeast(0f)
              if (v > 0f) {
                val sweep = (v / total) * 360f
                drawArc(
                  color = seg.color,
                  startAngle = startAngle,
                  sweepAngle = (sweep - 2f).coerceAtLeast(1f),
                  useCenter = false,
                  topLeft = Offset(inset, inset),
                  size = arcSize,
                  style = Stroke(width = strokePx, cap = StrokeCap.Butt),
                )
                startAngle += sweep
              }
            }
          }
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = centerPrimary,
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
              color = StarlightIvory,
            )
            Text(
              text = centerSecondary,
              style = MaterialTheme.typography.labelSmall,
              color = StarlightMuted,
              textAlign = TextAlign.Center,
            )
          }
        }
        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          segments.forEach { seg ->
            val pct = ((seg.value / total) * 100f).toInt()
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Box(
                modifier = Modifier
                  .size(11.dp)
                  .clip(RoundedCornerShape(3.dp))
                  .background(seg.color),
              )
              Text(
                text = seg.label,
                style = MaterialTheme.typography.labelMedium,
                color = StarlightIvory,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = "$pct%",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = seg.color,
              )
            }
          }
        }
      }
    }
  }
}

/**
 * Multi-colored vertical column bar chart (e.g., 12 Bhavas, 1–9 Vibrations, Palm Mounts).
 */
@Composable
fun VerticalBarGraphCard(
  title: String,
  subtitle: String,
  columns: List<ColumnBarData>,
  modifier: Modifier = Modifier,
  cardTestTag: String = "vertical_bar_graph_card",
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MidnightSurface,
    border = BorderStroke(1.dp, CelestialOutlineSubtle),
    modifier = modifier
      .fillMaxWidth()
      .testTag(cardTestTag),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = StarlightIvory,
        )
        if (subtitle.isNotBlank()) {
          Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = StarlightMuted,
          )
        }
      }
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .height(142.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.Bottom,
      ) {
        columns.forEach { col ->
          val frac = (col.valuePercent / 100f).coerceIn(0.08f, 1f)
          Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Bottom,
          ) {
            Text(
              text = "${col.valuePercent}",
              style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
              color = col.color,
              maxLines = 1,
            )
            Spacer(modifier = Modifier.height(3.dp))
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height((92 * frac).dp)
                .clip(RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp))
                .background(
                  Brush.verticalGradient(
                    colors = listOf(col.color, col.color.copy(alpha = 0.55f)),
                  ),
                ),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = col.label,
              style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold),
              color = StarlightMuted,
              maxLines = 1,
              overflow = TextOverflow.Clip,
              textAlign = TextAlign.Center,
            )
          }
        }
      }
    }
  }
}

/**
 * Polar / Radar Spider Graph for 8-direction Vastu energy and 6-axis Numerology Life Balance.
 */
@Composable
fun RadarBalanceChartCard(
  title: String,
  subtitle: String,
  axes: List<RadarAxis>,
  fillColor: Color,
  modifier: Modifier = Modifier,
  cardTestTag: String = "radar_chart_card",
) {
  if (axes.size < 3) return
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MidnightSurface,
    border = BorderStroke(1.dp, CelestialOutlineSubtle),
    modifier = modifier
      .fillMaxWidth()
      .testTag(cardTestTag),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = StarlightIvory,
        )
        if (subtitle.isNotBlank()) {
          Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = StarlightMuted,
          )
        }
      }
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(210.dp),
        contentAlignment = Alignment.Center,
      ) {
        Canvas(modifier = Modifier.size(176.dp)) {
          val cx = size.width / 2f
          val cy = size.height / 2f
          val maxR = size.minDimension / 2f - 10.dp.toPx()
          val n = axes.size

          // Concentric grid rings
          listOf(0.25f, 0.5f, 0.75f, 1f).forEach { ring ->
            val rPath = Path()
            for (i in 0 until n) {
              val ang = -PI / 2.0 + (2.0 * PI * i / n)
              val x = cx + (maxR * ring * cos(ang)).toFloat()
              val y = cy + (maxR * ring * sin(ang)).toFloat()
              if (i == 0) rPath.moveTo(x, y) else rPath.lineTo(x, y)
            }
            rPath.close()
            drawPath(
              path = rPath,
              color = Color.White.copy(alpha = 0.14f),
              style = Stroke(width = 1.dp.toPx()),
            )
          }

          // Spokes
          for (i in 0 until n) {
            val ang = -PI / 2.0 + (2.0 * PI * i / n)
            val x = cx + (maxR * cos(ang)).toFloat()
            val y = cy + (maxR * sin(ang)).toFloat()
            drawLine(
              color = Color.White.copy(alpha = 0.16f),
              start = Offset(cx, cy),
              end = Offset(x, y),
              strokeWidth = 1.dp.toPx(),
            )
          }

          // Filled polygon
          val dataPath = Path()
          axes.forEachIndexed { i, axis ->
            val ang = -PI / 2.0 + (2.0 * PI * i / n)
            val r = maxR * axis.valueFraction.coerceIn(0.12f, 1f)
            val x = cx + (r * cos(ang)).toFloat()
            val y = cy + (r * sin(ang)).toFloat()
            if (i == 0) dataPath.moveTo(x, y) else dataPath.lineTo(x, y)
          }
          dataPath.close()
          drawPath(
            path = dataPath,
            color = fillColor.copy(alpha = 0.30f),
          )
          drawPath(
            path = dataPath,
            color = fillColor,
            style = Stroke(width = 2.4.dp.toPx()),
          )

          // Colored vertex dots
          axes.forEachIndexed { i, axis ->
            val ang = -PI / 2.0 + (2.0 * PI * i / n)
            val r = maxR * axis.valueFraction.coerceIn(0.12f, 1f)
            val x = cx + (r * cos(ang)).toFloat()
            val y = cy + (r * sin(ang)).toFloat()
            drawCircle(color = axis.color, radius = 4.5.dp.toPx(), center = Offset(x, y))
          }
        }
      }
      // Compact color-coded legend grid (2 per row)
      axes.chunked(2).forEach { pair ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          pair.forEach { axis ->
            Row(
              modifier = Modifier.weight(1f),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Box(
                modifier = Modifier
                  .size(8.dp)
                  .clip(CircleShape)
                  .background(axis.color),
              )
              Text(
                text = axis.label,
                style = MaterialTheme.typography.labelSmall,
                color = StarlightIvory,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
              )
              Text(
                text = "${(axis.valueFraction * 100).toInt()}%",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = axis.color,
              )
            }
          }
          if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
        }
      }
    }
  }
}
