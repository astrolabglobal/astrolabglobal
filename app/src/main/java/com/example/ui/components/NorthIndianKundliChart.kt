package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.astrology.AstroChart
import com.example.astrology.Interpretations
import com.example.astrology.Planet
import com.example.astrology.PlanetPosition
import com.example.astrology.ZodiacSign
import com.example.ui.theme.CelestialOutline
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.IndigoElevated
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.TrineTeal
import kotlin.math.abs

private data class HouseGeometry(
  val houseNumber: Int,
  val vertices: List<Offset>, // normalized 0..1
  val planetAnchor: Offset,   // normalized 0..1
  val rashiAnchor: Offset,    // normalized 0..1
  val isDiamond: Boolean,
)

private val NORTH_INDIAN_HOUSES = listOf(
  // H1 - Top Diamond (Lagna / Tanu Bhava)
  HouseGeometry(1, listOf(Offset(0.5f, 0f), Offset(0.75f, 0.25f), Offset(0.5f, 0.5f), Offset(0.25f, 0.25f)), Offset(0.50f, 0.245f), Offset(0.50f, 0.425f), true),
  // H2 - Top-Left Upper Triangle (Dhana)
  HouseGeometry(2, listOf(Offset(0f, 0f), Offset(0.5f, 0f), Offset(0.25f, 0.25f)), Offset(0.25f, 0.088f), Offset(0.25f, 0.205f), false),
  // H3 - Top-Left Lower Triangle (Sahaja)
  HouseGeometry(3, listOf(Offset(0f, 0f), Offset(0.25f, 0.25f), Offset(0f, 0.5f)), Offset(0.095f, 0.25f), Offset(0.205f, 0.25f), false),
  // H4 - Left Diamond (Sukha)
  HouseGeometry(4, listOf(Offset(0f, 0.5f), Offset(0.25f, 0.25f), Offset(0.5f, 0.5f), Offset(0.25f, 0.75f)), Offset(0.24f, 0.50f), Offset(0.425f, 0.50f), true),
  // H5 - Bottom-Left Upper Triangle (Putra)
  HouseGeometry(5, listOf(Offset(0f, 0.5f), Offset(0.25f, 0.75f), Offset(0f, 1f)), Offset(0.095f, 0.75f), Offset(0.205f, 0.75f), false),
  // H6 - Bottom-Left Lower Triangle (Ari)
  HouseGeometry(6, listOf(Offset(0f, 1f), Offset(0.25f, 0.75f), Offset(0.5f, 1f)), Offset(0.25f, 0.91f), Offset(0.25f, 0.795f), false),
  // H7 - Bottom Diamond (Kalatra)
  HouseGeometry(7, listOf(Offset(0.5f, 1f), Offset(0.25f, 0.75f), Offset(0.5f, 0.5f), Offset(0.75f, 0.75f)), Offset(0.50f, 0.755f), Offset(0.50f, 0.575f), true),
  // H8 - Bottom-Right Lower Triangle (Randhra)
  HouseGeometry(8, listOf(Offset(0.5f, 1f), Offset(0.75f, 0.75f), Offset(1f, 1f)), Offset(0.75f, 0.91f), Offset(0.75f, 0.795f), false),
  // H9 - Bottom-Right Upper Triangle (Dharma)
  HouseGeometry(9, listOf(Offset(1f, 1f), Offset(0.75f, 0.75f), Offset(1f, 0.5f)), Offset(0.905f, 0.75f), Offset(0.795f, 0.75f), false),
  // H10 - Right Diamond (Karma)
  HouseGeometry(10, listOf(Offset(1f, 0.5f), Offset(0.75f, 0.75f), Offset(0.5f, 0.5f), Offset(0.75f, 0.25f)), Offset(0.76f, 0.50f), Offset(0.575f, 0.50f), true),
  // H11 - Top-Right Lower Triangle (Labha)
  HouseGeometry(11, listOf(Offset(1f, 0.5f), Offset(0.75f, 0.25f), Offset(1f, 0f)), Offset(0.905f, 0.25f), Offset(0.795f, 0.25f), false),
  // H12 - Top-Right Upper Triangle (Vyaya)
  HouseGeometry(12, listOf(Offset(1f, 0f), Offset(0.75f, 0.25f), Offset(0.5f, 0f)), Offset(0.75f, 0.088f), Offset(0.75f, 0.205f), false),
)

/**
 * Authentic North Indian Diamond Kundli (Janam Kundali) chart rendered on Compose Canvas.
 * Houses remain fixed counter-clockwise starting from Lagna (House 1) at the top diamond.
 * Rashi numbers (1–12) rotate dynamically based on the chart's Ascendant (Lagna) sign.
 * Supports optional overlay chart (gold = primary/inner, jade green = secondary/outer) for Kundli Milan.
 */
@Composable
fun NorthIndianKundliChart(
  chart: AstroChart,
  modifier: Modifier = Modifier,
  overlayChart: AstroChart? = null,
  selectedHouse: Int? = null,
  selectedPlanet: Planet? = null,
  compact: Boolean = false,
  onHouseClick: ((Int, List<PlanetPosition>) -> Unit)? = null,
) {
  val lagnaSign = ZodiacSign.fromLongitude(chart.ascendant)
  val lagnaNum = lagnaSign.rashiNumber // 1..12

  val houseOccupants = remember(chart.planets) {
    chart.planets
      .filter { it.planet != Planet.ASCENDANT && it.planet != Planet.MIDHEAVEN }
      .groupBy { it.house }
  }

  val overlayOccupants = remember(overlayChart?.planets, lagnaNum) {
    if (overlayChart == null) emptyMap()
    else overlayChart.planets
      .filter { it.planet != Planet.ASCENDANT && it.planet != Planet.MIDHEAVEN }
      .groupBy { pos ->
        // Map overlay planet's sign into the primary chart's Lagna Rashi house frame
        ((pos.sign.rashiNumber - lagnaNum + 12) % 12) + 1
      }
  }

  val desc = if (overlayChart != null) {
    "North Indian dual Kundli comparing ${chart.meta.name} and ${overlayChart.meta.name}, Lagna ${lagnaSign.vedicName}"
  } else {
    "North Indian Kundli chart for ${chart.meta.name}, Lagna ${lagnaSign.vedicName} (${lagnaSign.displayName})"
  }

  Box(
    modifier = modifier
      .fillMaxWidth()
      .aspectRatio(1f)
      .semantics { contentDescription = desc }
  ) {
    Canvas(
      modifier = Modifier
        .fillMaxSize()
        .pointerInput(houseOccupants, onHouseClick) {
          if (onHouseClick == null) return@pointerInput
          detectTapGestures { tap ->
            val pad = size.width * 0.032f
            val innerSize = size.width - pad * 2f
            if (innerSize <= 0f) return@detectTapGestures
            val nx = (tap.x - pad) / innerSize
            val ny = (tap.y - pad) / innerSize
            if (nx in 0f..1f && ny in 0f..1f) {
              val hitHouse = NORTH_INDIAN_HOUSES.firstOrNull { house ->
                pointInPolygon(Offset(nx, ny), house.vertices)
              }
              if (hitHouse != null) {
                onHouseClick(hitHouse.houseNumber, houseOccupants[hitHouse.houseNumber].orEmpty())
              }
            }
          }
        }
    ) {
      val s = size.minDimension
      val outerPad = s * 0.016f
      val innerPad = s * 0.036f
      val innerW = s - innerPad * 2f
      val innerH = s - innerPad * 2f

      fun pt(norm: Offset): Offset = Offset(innerPad + norm.x * innerW, innerPad + norm.y * innerH)

      // Warm luminous Vedic parchment square background with soft golden radial sheen
      drawRect(
        brush = Brush.radialGradient(
          colors = listOf(Color(0xFFFFFDF8), Color(0xFFFFF3DC), IndigoElevated),
          center = Offset(s / 2f, s / 2f),
          radius = s * 0.78f,
        ),
        topLeft = Offset(outerPad, outerPad),
        size = Size(s - outerPad * 2f, s - outerPad * 2f),
      )

      // Highlight selected house or house containing selected planet
      val activeHighlightHouse = selectedHouse ?: selectedPlanet?.let { selP ->
        chart.planets.firstOrNull { it.planet == selP }?.house
      }

      // Subtle alternating emerald tint on Kendra houses (1,4,7,10)
      for (h in NORTH_INDIAN_HOUSES) {
        val isHighlighted = activeHighlightHouse == h.houseNumber
        if (h.isDiamond || isHighlighted) {
          val path = Path().apply {
            h.vertices.forEachIndexed { idx, v ->
              val p = pt(v)
              if (idx == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
            }
            close()
          }
          val fillColor = when {
            isHighlighted -> ChampagneGold.copy(alpha = 0.16f)
            h.houseNumber == 1 -> TrineTeal.copy(alpha = 0.11f)
            else -> TrineTeal.copy(alpha = 0.055f)
          }
          drawPath(path = path, color = fillColor)
        }
      }

      // Outer decorative double temple border
      drawRect(
        color = ChampagneGold.copy(alpha = 0.62f),
        topLeft = Offset(outerPad, outerPad),
        size = Size(s - outerPad * 2f, s - outerPad * 2f),
        style = Stroke(width = if (compact) 1.4f else 2.2f),
      )
      drawRect(
        color = ChampagneGold.copy(alpha = 0.85f),
        topLeft = Offset(innerPad, innerPad),
        size = Size(innerW, innerH),
        style = Stroke(width = if (compact) 1.6f else 2.4f),
      )

      // Subtle corner gold diamond ticks between outer and inner border
      val cornerPts = listOf(
        Offset(outerPad, outerPad),
        Offset(s - outerPad, outerPad),
        Offset(s - outerPad, s - outerPad),
        Offset(outerPad, s - outerPad),
      )
      for (cp in cornerPts) {
        drawCircle(color = ChampagneGold, radius = if (compact) 2f else 3f, center = cp)
      }

      // Two corner-to-corner diagonals
      val lineColor = ChampagneGold.copy(alpha = 0.78f)
      val strokeW = if (compact) 1.25f else 1.85f
      drawLine(lineColor, pt(Offset(0f, 0f)), pt(Offset(1f, 1f)), strokeWidth = strokeW)
      drawLine(lineColor, pt(Offset(1f, 0f)), pt(Offset(0f, 1f)), strokeWidth = strokeW)

      // Inscribed diamond connecting midpoints
      val diamondPath = Path().apply {
        val tm = pt(Offset(0.5f, 0f))
        val rm = pt(Offset(1f, 0.5f))
        val bm = pt(Offset(0.5f, 1f))
        val lm = pt(Offset(0f, 0.5f))
        moveTo(tm.x, tm.y)
        lineTo(rm.x, rm.y)
        lineTo(bm.x, bm.y)
        lineTo(lm.x, lm.y)
        close()
      }
      drawPath(diamondPath, color = lineColor, style = Stroke(width = strokeW))

      // Subtle inner lotus dot at center intersection
      drawCircle(color = TrineTeal.copy(alpha = 0.45f), radius = if (compact) 2.5f else 4f, center = pt(Offset(0.5f, 0.5f)))
      drawCircle(color = ChampagneGold.copy(alpha = 0.85f), radius = if (compact) 1.2f else 2f, center = pt(Offset(0.5f, 0.5f)))

      // Paints
      val rashiPaint = android.graphics.Paint().apply {
        isAntiAlias = true
        textAlign = android.graphics.Paint.Align.CENTER
        textSize = (s * (if (compact) 0.044f else 0.036f)).coerceIn(11f, 24f)
        color = android.graphics.Color.argb(235, 26, 92, 64) // Deep royal emerald
        isFakeBoldText = true
      }

      val lagnaTagPaint = android.graphics.Paint().apply {
        isAntiAlias = true
        textAlign = android.graphics.Paint.Align.CENTER
        textSize = (s * (if (compact) 0.03f else 0.025f)).coerceIn(9f, 16f)
        color = android.graphics.Color.argb(245, 156, 114, 34) // Warm antique temple gold
        letterSpacing = 0.08f
        isFakeBoldText = true
      }

      val planetPaint = android.graphics.Paint().apply {
        isAntiAlias = true
        textAlign = android.graphics.Paint.Align.CENTER
        isFakeBoldText = true
      }

      val degPaint = android.graphics.Paint().apply {
        isAntiAlias = true
        textAlign = android.graphics.Paint.Align.LEFT
        color = android.graphics.Color.argb(195, 66, 94, 80)
      }

      // Draw Rashi numbers & Grahas inside all 12 houses
      for (h in NORTH_INDIAN_HOUSES) {
        val rashiNum = ((lagnaNum - 1 + (h.houseNumber - 1)) % 12) + 1
        val rPos = pt(h.rashiAnchor)
        drawContext.canvas.nativeCanvas.drawText(
          rashiNum.toString(),
          rPos.x,
          rPos.y + rashiPaint.textSize * 0.34f,
          rashiPaint,
        )

        // Subtle "ASC / LAGNA" badge in House 1 top corner
        if (h.houseNumber == 1) {
          val lgPos = pt(Offset(0.50f, 0.072f))
          drawContext.canvas.nativeCanvas.drawText(
            if (compact) "LG" else "LAGNA",
            lgPos.x,
            lgPos.y + lagnaTagPaint.textSize * 0.3f,
            lagnaTagPaint,
          )
        }

        // Gather labels to display in this house
        val primaryList = houseOccupants[h.houseNumber].orEmpty()
        val secondaryList = overlayOccupants[h.houseNumber].orEmpty()

        data class DrawLabel(val code: String, val deg: String?, val color: Int, val isSelected: Boolean)
        val combined = mutableListOf<DrawLabel>()
        for (pos in primaryList) {
          val c = Color(Interpretations.planetColorHex(pos.planet))
          val retroMark = if (pos.isRetrograde) "℞" else ""
          val textColor = if (overlayChart != null) {
            android.graphics.Color.argb(255, 156, 102, 18) // Warm bronze-gold for Person A in overlay
          } else {
            android.graphics.Color.argb(
              255,
              (c.red * 255).toInt(),
              (c.green * 255).toInt(),
              (c.blue * 255).toInt(),
            )
          }
          combined.add(
            DrawLabel(
              code = "${pos.planet.kundliCode}$retroMark",
              deg = if (!compact && overlayChart == null) "${pos.degreeInt}°" else null,
              color = textColor,
              isSelected = selectedPlanet == pos.planet,
            )
          )
        }
        for (pos in secondaryList) {
          val retroMark = if (pos.isRetrograde) "℞" else ""
          combined.add(
            DrawLabel(
              code = "${pos.planet.kundliCode}$retroMark",
              deg = null,
              color = android.graphics.Color.argb(255, 20, 117, 75), // Deep jade green for Person B in overlay
              isSelected = false,
            )
          )
        }

        if (combined.isEmpty()) continue

        val anchor = pt(h.planetAnchor)
        val total = combined.size
        val cols = when {
          total == 1 -> 1
          !h.isDiamond && total >= 3 -> 2
          total >= 3 -> 2
          else -> if (h.isDiamond) 2 else 1
        }
        val rows = (total + cols - 1) / cols
        val baseSize = when {
          compact && total >= 4 -> s * 0.032f
          compact -> s * 0.039f
          total >= 5 -> s * 0.026f
          total >= 3 -> s * 0.030f
          else -> s * 0.034f
        }.coerceIn(10f, 22f)

        planetPaint.textSize = baseSize
        degPaint.textSize = (baseSize * 0.68f).coerceIn(8f, 13f)

        val cellW = if (cols == 2) {
          if (h.isDiamond) s * 0.105f else s * 0.072f
        } else 0f
        val rowH = baseSize * 1.28f

        val startY = anchor.y - ((rows - 1) * rowH) / 2f + baseSize * 0.34f
        // Nudge slightly away from border edges on triangle houses when showing multiple rows
        val edgeNudgeY = when (h.houseNumber) {
          2, 12 -> if (rows >= 2) s * 0.015f else 0f
          6, 8 -> if (rows >= 2) -s * 0.015f else 0f
          1 -> s * 0.015f
          else -> 0f
        }

        for (i in combined.indices) {
          val r = i / cols
          val c = i % cols
          val itemsInRow = if (r == rows - 1) total - r * cols else cols
          val offsetX = if (itemsInRow == 1) 0f else (c - 0.5f) * cellW
          val tx = anchor.x + offsetX
          val ty = startY + edgeNudgeY + r * rowH
          val item = combined[i]

          if (item.isSelected) {
            drawCircle(
              color = ChampagneGold.copy(alpha = 0.28f),
              radius = baseSize * 0.9f,
              center = Offset(tx, ty - baseSize * 0.32f),
            )
          }

          planetPaint.color = item.color
          val labelText = if (item.deg != null) "${item.code} ${item.deg}" else item.code
          drawContext.canvas.nativeCanvas.drawText(
            labelText,
            tx,
            ty,
            planetPaint,
          )
        }
      }
    }
  }
}

private fun pointInPolygon(pt: Offset, poly: List<Offset>): Boolean {
  var inside = false
  var j = poly.size - 1
  for (i in poly.indices) {
    val xi = poly[i].x; val yi = poly[i].y
    val xj = poly[j].x; val yj = poly[j].y
    val intersect = ((yi > pt.y) != (yj > pt.y)) &&
      (pt.x < (xj - xi) * (pt.y - yi) / (yj - yi + 1e-6f) + xi)
    if (intersect) inside = !inside
    j = i
  }
  return inside
}
