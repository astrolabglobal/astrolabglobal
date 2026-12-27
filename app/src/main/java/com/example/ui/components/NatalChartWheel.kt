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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.astrology.AspectNature
import com.example.astrology.AstroChart
import com.example.astrology.ChartAspect
import com.example.astrology.Element
import com.example.astrology.Interpretations
import com.example.astrology.Planet
import com.example.astrology.PlanetPosition
import com.example.astrology.ZodiacSign
import com.example.astrology.normalizeDegrees
import com.example.ui.theme.AmethystGlow
import com.example.ui.theme.CelestialOutline
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.IndigoElevated
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.SquareCopper
import com.example.ui.theme.StarlightDim
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.TrineTeal
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private const val DEG2RAD = (PI / 180.0).toFloat()

private data class PlacedPlanet(
  val position: PlanetPosition,
  val displayLon: Double,
  val screenPos: Offset,
)

/**
 * Interactive astronomical natal chart wheel (supports optional outer synastry ring).
 * Ecliptic longitudes are rotated so the Ascendant sits precisely on the left (9 o'clock),
 * moving counter-clockwise through the zodiac and houses in standard Western wheel convention.
 */
@Composable
fun NatalChartWheel(
  chart: AstroChart,
  modifier: Modifier = Modifier,
  outerChart: AstroChart? = null,
  interAspects: List<ChartAspect>? = null,
  selectedPlanet: Planet? = null,
  onPlanetClick: ((PlanetPosition) -> Unit)? = null,
) {
  val density = LocalDensity.current
  val wheelBodies = remember(chart.planets) {
    chart.planets.filter { it.planet != Planet.ASCENDANT && it.planet != Planet.MIDHEAVEN }
  }
  val outerBodies = remember(outerChart?.planets) {
    outerChart?.planets?.filter { it.planet != Planet.ASCENDANT && it.planet != Planet.MIDHEAVEN }.orEmpty()
  }
  val placedHitTargets = remember { mutableListOf<PlacedPlanet>() }
  val stars = remember {
    // Deterministic decorative background star specks inside the wheel
    List(42) { i ->
      val angle = (i * 137.508f) * DEG2RAD
      val rad = (0.15f + ((i * 29) % 78) / 100f * 0.42f)
      Triple(cos(angle) * rad, sin(angle) * rad, (i % 3 + 1) * 0.65f)
    }
  }

  val desc = if (outerChart != null) {
    "Synastry bi-wheel comparing ${chart.meta.name} and ${outerChart.meta.name}"
  } else {
    "Natal chart wheel for ${chart.meta.name}, rising ${chart.rising?.sign?.displayName ?: ""}, Sun ${chart.sun?.sign?.displayName ?: ""}, Moon ${chart.moon?.sign?.displayName ?: ""}"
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
        .pointerInput(wheelBodies, onPlanetClick) {
          if (onPlanetClick == null) return@pointerInput
          detectTapGestures { tap ->
            val closest = placedHitTargets.minByOrNull { hypot(it.screenPos.x - tap.x, it.screenPos.y - tap.y) }
            if (closest != null && hypot(closest.screenPos.x - tap.x, closest.screenPos.y - tap.y) <= with(density) { 26.dp.toPx() }) {
              onPlanetClick(closest.position)
            }
          }
        }
    ) {
      val cx = size.width / 2f
      val cy = size.height / 2f
      val center = Offset(cx, cy)
      val maxR = size.minDimension / 2f * 0.96f
      val ascLon = chart.ascendant

      val isBiWheel = outerChart != null
      val outerZodiacR = maxR
      val innerZodiacR = maxR * 0.84f
      val outerPlanetR = if (isBiWheel) maxR * 0.755f else maxR * 0.71f
      val midRingR = if (isBiWheel) maxR * 0.67f else maxR * 0.56f
      val innerPlanetR = if (isBiWheel) maxR * 0.575f else maxR * 0.71f
      val aspectRingR = if (isBiWheel) maxR * 0.47f else maxR * 0.53f

      // Subtle atmospheric backdrop disc
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(IndigoElevated.copy(alpha = 0.72f), MidnightSurface.copy(alpha = 0.92f), ObsidianNight),
          center = center,
          radius = maxR * 1.06f,
        ),
        radius = outerZodiacR,
        center = center,
      )

      // Ambient starfield inside inner aspect chamber
      for ((dx, dy, r) in stars) {
        drawCircle(
          color = StarlightIvory.copy(alpha = 0.14f + r * 0.08f),
          radius = r,
          center = Offset(cx + dx * aspectRingR * 1.9f, cy + dy * aspectRingR * 1.9f),
        )
      }

      // Outer Zodiac Ring
      drawCircle(
        color = ObsidianNight.copy(alpha = 0.72f),
        radius = outerZodiacR,
        center = center,
        style = Stroke(width = (outerZodiacR - innerZodiacR)),
      )
      drawCircle(color = ChampagneGold.copy(alpha = 0.55f), radius = outerZodiacR, center = center, style = Stroke(1.6f))
      drawCircle(color = ChampagneGold.copy(alpha = 0.42f), radius = innerZodiacR, center = center, style = Stroke(1.2f))

      // Subtle inner house/aspect rings
      if (isBiWheel) {
        drawCircle(color = TrineTeal.copy(alpha = 0.30f), radius = midRingR, center = center, style = Stroke(1f))
      }
      drawCircle(color = CelestialOutline.copy(alpha = 0.9f), radius = aspectRingR, center = center, style = Stroke(1.2f))
      drawCircle(color = CelestialOutline.copy(alpha = 0.4f), radius = aspectRingR * 0.35f, center = center, style = Stroke(0.75f))

      // 12 Zodiac segments, ticks, and glyphs
      val glyphSizePx = (maxR * 0.082f).coerceIn(18f, 38f)
      val zodiacPaint = android.graphics.Paint().apply {
        isAntiAlias = true
        textAlign = android.graphics.Paint.Align.CENTER
        textSize = glyphSizePx
      }

      for (sign in ZodiacSign.entries) {
        val startLon = sign.ordinal * 30.0
        val startAngle = lonToScreenAngle(startLon, ascLon)
        val midAngle = lonToScreenAngle(startLon + 15.0, ascLon)

        // Sector divider line
        val p1 = polarPoint(center, innerZodiacR, startAngle)
        val p2 = polarPoint(center, outerZodiacR, startAngle)
        drawLine(color = ChampagneGold.copy(alpha = 0.28f), start = p1, end = p2, strokeWidth = 1f)

        // Subtle 10° / 5° degree ticks inside zodiac rim
        for (deg in 5 until 30 step 5) {
          val tickAngle = lonToScreenAngle(startLon + deg, ascLon)
          val len = if (deg % 10 == 0) (outerZodiacR - innerZodiacR) * 0.22f else (outerZodiacR - innerZodiacR) * 0.12f
          drawLine(
            color = ChampagneGold.copy(alpha = if (deg % 10 == 0) 0.35f else 0.18f),
            start = polarPoint(center, innerZodiacR, tickAngle),
            end = polarPoint(center, innerZodiacR + len, tickAngle),
            strokeWidth = 0.9f,
          )
        }

        // Zodiac glyph centered in sector
        val gPos = polarPoint(center, (innerZodiacR + outerZodiacR) / 2f, midAngle)
        zodiacPaint.color = android.graphics.Color.argb(
          235,
          (elementColor(sign.element).red * 255).toInt(),
          (elementColor(sign.element).green * 255).toInt(),
          (elementColor(sign.element).blue * 255).toInt(),
        )
        drawContext.canvas.nativeCanvas.drawText(
          sign.glyph,
          gPos.x,
          gPos.y + glyphSizePx * 0.34f,
          zodiacPaint,
        )
      }

      // House cusps & Roman numerals
      val romans = listOf("I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X", "XI", "XII")
      val housePaint = android.graphics.Paint().apply {
        isAntiAlias = true
        textAlign = android.graphics.Paint.Align.CENTER
        textSize = (maxR * 0.048f).coerceIn(11f, 22f)
        color = android.graphics.Color.argb(215, 93, 62, 46)
        typeface = android.graphics.Typeface.SERIF
      }
      val angleLabelPaint = android.graphics.Paint().apply {
        isAntiAlias = true
        textAlign = android.graphics.Paint.Align.CENTER
        textSize = (maxR * 0.048f).coerceIn(11f, 20f)
        isFakeBoldText = true
        color = android.graphics.Color.argb(255, 92, 53, 34)
      }

      for (i in 0 until 12) {
        val cusp = chart.houses[i].cuspLongitude
        val nextCusp = chart.houses[(i + 1) % 12].cuspLongitude
        val isAxis = i == 0 || i == 3 || i == 6 || i == 9
        val angle = lonToScreenAngle(cusp, ascLon)

        drawLine(
          color = if (isAxis) ChampagneGold.copy(alpha = 0.72f) else CelestialOutline.copy(alpha = 0.55f),
          start = polarPoint(center, aspectRingR, angle),
          end = polarPoint(center, innerZodiacR, angle),
          strokeWidth = if (isAxis) 1.7f else 0.9f,
        )

        val span = normalizeDegrees(nextCusp - cusp).let { if (it == 0.0) 30.0 else it }
        val midHouseAngle = lonToScreenAngle(cusp + span / 2.0, ascLon)
        val labelR = if (isBiWheel) aspectRingR * 1.07f else aspectRingR * 1.095f
        val rPos = polarPoint(center, labelR, midHouseAngle)
        drawContext.canvas.nativeCanvas.drawText(
          romans[i],
          rPos.x,
          rPos.y + housePaint.textSize * 0.35f,
          housePaint,
        )
      }

      // Draw Ascendant / Descendant / MC / IC axis markers just outside inner chamber
      val axisMarkers = listOf(
        "AC" to ascLon,
        "DC" to normalizeDegrees(ascLon + 180.0),
        "MC" to chart.midheaven,
        "IC" to normalizeDegrees(chart.midheaven + 180.0),
      )
      for ((lbl, lon) in axisMarkers) {
        val a = lonToScreenAngle(lon, ascLon)
        val lp = polarPoint(center, outerZodiacR * 1.035f, a)
        drawContext.canvas.nativeCanvas.drawText(
          lbl,
          lp.x.coerceIn(angleLabelPaint.textSize * 0.8f, size.width - angleLabelPaint.textSize * 0.8f),
          (lp.y + angleLabelPaint.textSize * 0.32f).coerceIn(angleLabelPaint.textSize, size.height - 4f),
          angleLabelPaint,
        )
      }

      // Draw Aspect Web
      val aspectsToDraw = if (isBiWheel) interAspects.orEmpty() else chart.aspects
      val lookupA = wheelBodies.associateBy { it.planet }
      val lookupB = if (isBiWheel) outerBodies.associateBy { it.planet } else lookupA

      for (aspect in aspectsToDraw.take(28)) {
        val lonA = lookupA[aspect.planetA]?.longitude
          ?: if (aspect.planetA == Planet.ASCENDANT) chart.ascendant
          else if (aspect.planetA == Planet.MIDHEAVEN) chart.midheaven
          else null
        val lonB = lookupB[aspect.planetB]?.longitude
          ?: if (!isBiWheel && aspect.planetB == Planet.ASCENDANT) chart.ascendant
          else if (!isBiWheel && aspect.planetB == Planet.MIDHEAVEN) chart.midheaven
          else if (isBiWheel && aspect.planetB == Planet.ASCENDANT) outerChart!!.ascendant
          else null
        if (lonA == null || lonB == null) continue
        if (aspect.type.angle == 0.0 && !isBiWheel) continue // skip zero-length chord for same-wheel conjunction

        val pA = polarPoint(center, aspectRingR * 0.985f, lonToScreenAngle(lonA, ascLon))
        val pB = polarPoint(center, aspectRingR * 0.985f, lonToScreenAngle(lonB, ascLon))
        val alpha = (0.78f - (aspect.orb / 10.0).toFloat() * 0.45f).coerceIn(0.22f, 0.85f)
        val color = aspectColor(aspect.type.nature).copy(alpha = alpha)
        val strokeWidth = if (aspect.orb < 2.0) 1.8f else 1.1f
        val dash = if (aspect.type.nature == AspectNature.ADJUSTMENT) {
          PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
        } else null

        drawLine(
          color = color,
          start = pA,
          end = pB,
          strokeWidth = strokeWidth,
          cap = StrokeCap.Round,
          pathEffect = dash,
        )
      }

      // Compute anti-collision spread positions for inner (natal) planets
      val spreadInner = spreadAngles(wheelBodies, minSeparationDeg = if (isBiWheel) 13.0 else 11.5)
      placedHitTargets.clear()

      val planetPaint = android.graphics.Paint().apply {
        isAntiAlias = true
        textAlign = android.graphics.Paint.Align.CENTER
        textSize = (maxR * (if (isBiWheel) 0.068f else 0.082f)).coerceIn(15f, 34f)
        isFakeBoldText = true
      }

      // Draw inner planets
      for ((pos, dispLon) in spreadInner) {
        val exactAngle = lonToScreenAngle(pos.longitude, ascLon)
        val dispAngle = lonToScreenAngle(dispLon, ascLon)
        val ringAnchor = polarPoint(center, innerZodiacR, exactAngle)
        val innerAnchor = polarPoint(center, aspectRingR, exactAngle)
        val glyphPoint = polarPoint(center, innerPlanetR, dispAngle)
        placedHitTargets.add(PlacedPlanet(pos, dispLon, glyphPoint))

        val pColor = Color(Interpretations.planetColorHex(pos.planet))
        val isSelected = selectedPlanet == pos.planet

        // Connector tick from exact zodiac position to glyph
        if (!isBiWheel) {
          drawLine(
            color = pColor.copy(alpha = 0.55f),
            start = ringAnchor,
            end = polarPoint(center, innerZodiacR - (innerZodiacR - innerPlanetR) * 0.42f, exactAngle),
            strokeWidth = 1.2f,
          )
        }
        drawCircle(
          color = pColor.copy(alpha = 0.85f),
          radius = if (isSelected) 4.2f else 2.6f,
          center = innerAnchor,
        )

        // Selection halo or subtle backing disc
        drawCircle(
          color = if (isSelected) ChampagneGold.copy(alpha = 0.25f) else ObsidianNight.copy(alpha = 0.82f),
          radius = planetPaint.textSize * 0.66f,
          center = glyphPoint,
        )
        if (isSelected) {
          drawCircle(
            color = ChampagneGold,
            radius = planetPaint.textSize * 0.68f,
            center = glyphPoint,
            style = Stroke(1.6f),
          )
        }

        planetPaint.color = android.graphics.Color.argb(
          255,
          (pColor.red * 255).toInt(),
          (pColor.green * 255).toInt(),
          (pColor.blue * 255).toInt(),
        )
        drawContext.canvas.nativeCanvas.drawText(
          pos.planet.glyph,
          glyphPoint.x,
          glyphPoint.y + planetPaint.textSize * 0.34f,
          planetPaint,
        )

        if (pos.isRetrograde) {
          val rxPaint = android.graphics.Paint().apply {
            isAntiAlias = true
            textSize = planetPaint.textSize * 0.42f
            color = android.graphics.Color.argb(255, 198, 40, 40)
            textAlign = android.graphics.Paint.Align.LEFT
            isFakeBoldText = true
          }
          drawContext.canvas.nativeCanvas.drawText(
            "℞",
            glyphPoint.x + planetPaint.textSize * 0.36f,
            glyphPoint.y + planetPaint.textSize * 0.38f,
            rxPaint,
          )
        }
      }

      // Outer planets for Synastry Bi-Wheel
      if (isBiWheel) {
        val spreadOuter = spreadAngles(outerBodies, minSeparationDeg = 12.5)
        for ((pos, dispLon) in spreadOuter) {
          val exactAngle = lonToScreenAngle(pos.longitude, ascLon)
          val dispAngle = lonToScreenAngle(dispLon, ascLon)
          val glyphPoint = polarPoint(center, outerPlanetR, dispAngle)

          drawLine(
            color = TrineTeal.copy(alpha = 0.55f),
            start = polarPoint(center, innerZodiacR, exactAngle),
            end = polarPoint(center, innerZodiacR - 8f, exactAngle),
            strokeWidth = 1.2f,
          )
          drawCircle(
            color = ObsidianNight.copy(alpha = 0.85f),
            radius = planetPaint.textSize * 0.6f,
            center = glyphPoint,
          )
          drawCircle(
            color = TrineTeal.copy(alpha = 0.65f),
            radius = planetPaint.textSize * 0.6f,
            center = glyphPoint,
            style = Stroke(1f),
          )
          planetPaint.color = android.graphics.Color.argb(255, 111, 179, 168)
          drawContext.canvas.nativeCanvas.drawText(
            pos.planet.glyph,
            glyphPoint.x,
            glyphPoint.y + planetPaint.textSize * 0.34f,
            planetPaint,
          )
        }
      }
    }
  }
}

private fun lonToScreenAngle(lon: Double, ascLon: Double): Float {
  // ASC sits at 180° (left / 9 o'clock), zodiac progresses counter-clockwise on screen
  val rel = normalizeDegrees(lon - ascLon)
  return (180.0 - rel).toFloat()
}

private fun DrawScope.polarPoint(center: Offset, radius: Float, angleDeg: Float): Offset {
  val rad = angleDeg * DEG2RAD
  return Offset(center.x + radius * cos(rad), center.y + radius * sin(rad))
}

private fun spreadAngles(
  bodies: List<PlanetPosition>,
  minSeparationDeg: Double,
): List<Pair<PlanetPosition, Double>> {
  if (bodies.isEmpty()) return emptyList()
  val sorted = bodies.sortedBy { it.longitude }
  val angles = sorted.map { it.longitude }.toMutableList()
  repeat(6) {
    for (i in angles.indices) {
      val nextIdx = (i + 1) % angles.size
      val diff = if (nextIdx == 0) {
        normalizeDegrees(angles[nextIdx] + 360.0 - angles[i])
      } else {
        normalizeDegrees(angles[nextIdx] - angles[i])
      }
      if (diff < minSeparationDeg) {
        val push = (minSeparationDeg - diff) * 0.5
        angles[i] = normalizeDegrees(angles[i] - push)
        angles[nextIdx] = normalizeDegrees(angles[nextIdx] + push)
      }
    }
  }
  return sorted.mapIndexed { idx, pos -> pos to angles[idx] }
}

fun aspectColor(nature: AspectNature): Color = when (nature) {
  AspectNature.HARMONIOUS -> TrineTeal
  AspectNature.TENSE -> SquareCopper
  AspectNature.MAJOR_FUSION -> ChampagneGold
  AspectNature.ADJUSTMENT -> AmethystGlow
}

fun elementColor(element: Element): Color = Color(Interpretations.elementColorHex(element))

/**
 * Astronomical Moon Phase Disc rendered accurately from the Sun–Moon elongation angle.
 */
@Composable
fun LunarDiscCanvas(
  elongationDeg: Double,
  modifier: Modifier = Modifier,
) {
  Canvas(
    modifier = modifier.semantics {
      contentDescription = "Illuminated moon phase disc"
    }
  ) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val r = size.minDimension / 2f * 0.86f
    val center = Offset(cx, cy)

    // Soft halo glow
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(Color(0xFFFFF3D6).copy(alpha = 0.28f), Color.Transparent),
        center = center,
        radius = r * 1.38f,
      ),
      radius = r * 1.38f,
      center = center,
    )

    // Dark side base
    drawCircle(color = Color(0xFF331E14), radius = r, center = center)
    drawCircle(color = Color(0xFFD9B88C).copy(alpha = 0.45f), radius = r, center = center, style = Stroke(1.2f))

    // Illuminated portion via scanline horizontal spans for physically accurate terminator curve
    val elongRad = normalizeDegrees(elongationDeg) * (PI / 180.0)
    val waxing = normalizeDegrees(elongationDeg) <= 180.0
    val cosE = cos(elongRad)
    val steps = 64
    val lightColor = Color(0xFFFFF7E6)
    for (i in 0..steps) {
      val t = -1.0 + 2.0 * i / steps
      val y = (cy + r * t).toFloat()
      val edgeX = r * kotlin.math.sqrt((1.0 - t * t).coerceAtLeast(0.0)).toFloat()
      val terminatorX = (edgeX * cosE).toFloat()
      val startX: Float
      val endX: Float
      if (waxing) {
        startX = cx + terminatorX
        endX = cx + edgeX
      } else {
        startX = cx - edgeX
        endX = cx - terminatorX
      }
      if (endX > startX) {
        drawLine(
          color = lightColor.copy(alpha = 0.96f),
          start = Offset(startX, y),
          end = Offset(endX, y),
          strokeWidth = (size.height / steps) + 1.2f,
        )
      }
    }

    // Subtle rim shading for tactile sphere depth
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(Color.Transparent, Color(0xFF1F110A).copy(alpha = 0.30f)),
        center = Offset(cx - r * 0.22f, cy - r * 0.22f),
        radius = r * 1.25f,
      ),
      radius = r,
      center = center,
    )
    drawCircle(color = Color(0xFFFFCA28).copy(alpha = 0.45f), radius = r, center = center, style = Stroke(1.1f))
  }
}
