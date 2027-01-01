package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Custom cosmic signal illustration with animated 3-leg Triangle signal flow:
 * - Client (Raised-Hand Mobile) -> Our Tower: UR RECHARGE PLAN (emerald)
 * - Our Tower -> Satellite (God Help): OUR 3 TIER EFFECTIVE REMEDY (sky blue)
 * - Satellite (God Help) -> Client (Raised-Hand Mobile): POSITIVE CHANGES (gold)
 */
@Composable
fun GodAstrolabeHomeSignalBanner(
  modifier: Modifier = Modifier,
  testTag: String = "home_god_signal_banner_card",
) {
  val isPreview = LocalInspectionMode.current
  val fallbackPainter = if (isPreview) painterResource(id = R.drawable.img_god_astrolabe_home_signal) else null
  val infiniteTransition = rememberInfiniteTransition(label = "triangle_signal_flow")
  val flowPhase by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 2200, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "triangle_flow_phase",
  )

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .testTag(testTag),
    shape = RoundedCornerShape(20.dp),
    color = Color(0xFF0D213F),
    border = BorderStroke(1.8.dp, Color(0xFFFFD54F)),
    shadowElevation = 6.dp,
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      BoxWithConstraints(
        modifier = Modifier
          .fillMaxWidth()
          .aspectRatio(16f / 9f)
          .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
      ) {
        val w = maxWidth
        val h = maxHeight

        AsyncImage(
          model = R.drawable.img_god_astrolabe_home_signal,
          contentDescription = "Animated Triangle Signal Flow: Client sends UR RECHARGE PLAN to AstrolabE Tower, Tower sends OUR 3 TIER EFFECTIVE REMEDY to God Help Satellite, Satellite sends POSITIVE CHANGES to Client",
          contentScale = ContentScale.Crop,
          placeholder = fallbackPainter,
          error = fallbackPainter,
          modifier = Modifier.fillMaxSize(),
        )

        // Animated 3-leg Triangle signal flow overlay
        Canvas(modifier = Modifier.fillMaxSize()) {
          val towerTop = Offset(size.width * 0.26f, size.height * 0.34f)
          val satDish = Offset(size.width * 0.46f, size.height * 0.19f)
          val phoneTip = Offset(size.width * 0.55f, size.height * 0.50f)

          // Leg 1: Client (Mobile) -> Our Tower (UR RECHARGE PLAN, emerald)
          drawTriangleSignalLeg(
            start = phoneTip,
            end = towerTop,
            color = Color(0xFF34D399),
            phase = flowPhase,
          )
          // Leg 2: Our Tower -> Satellite (OUR 3 TIER EFFECTIVE REMEDY, sky blue)
          drawTriangleSignalLeg(
            start = towerTop,
            end = satDish,
            color = Color(0xFF38BDF8),
            phase = (flowPhase + 0.33f) % 1f,
          )
          // Leg 3: Satellite -> Client (Mobile) (POSITIVE CHANGES, gold)
          drawTriangleSignalLeg(
            start = satDish,
            end = phoneTip,
            color = Color(0xFFFFD54F),
            phase = (flowPhase + 0.66f) % 1f,
          )
        }

        // Crisp "✦ God Help ✦" badge placed on the RIGHT side of the satellite
        Box(
          modifier = Modifier
            .align(Alignment.TopEnd)
            .padding(top = h * 0.08f, end = w * 0.05f)
            .clip(RoundedCornerShape(999.dp))
            .background(
              Brush.horizontalGradient(
                listOf(
                  Color(0xFF0B1F44).copy(alpha = 0.90f),
                  Color(0xFF1A3A7A).copy(alpha = 0.95f),
                  Color(0xFF0B1F44).copy(alpha = 0.90f),
                ),
              ),
            )
            .border(1.4.dp, Color(0xFFFFF59D), RoundedCornerShape(999.dp))
            .padding(horizontal = 10.dp, vertical = 2.dp)
            .testTag("god_satellite_label"),
        ) {
          Text(
            text = "✦ God Help ✦",
            style = MaterialTheme.typography.labelSmall.copy(
              fontWeight = FontWeight.ExtraBold,
              letterSpacing = 0.8.sp,
              fontSize = 9.5.sp,
            ),
            color = Color(0xFFFFFDE7),
          )
        }

        // Crisp Astrolab△E logo badge mounted on the LEFT side of the tower
        Surface(
          color = Color(0xFF10203E).copy(alpha = 0.92f),
          shape = RoundedCornerShape(8.dp),
          border = BorderStroke(1.2.dp, Color(0xFFFFD54F)),
          modifier = Modifier
            .align(Alignment.CenterStart)
            .offset(x = w * 0.025f, y = h * 0.14f)
            .testTag("tower_astrolabe_logo_badge"),
        ) {
          AstrolabTriangleBrandMark(
            textColor = Color(0xFFFFF8EE),
            triangleColor = Color(0xFFFF4B45),
            letterInTriangleColor = Color.White,
            sloganColor = Color(0xFFFFD54F),
            wordFontSize = 9.sp,
            triangleSize = 12.dp,
            letterFontSize = 7.sp,
            sloganFontSize = 7.sp,
            uppercaseWord = true,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
          )
        }

        // Pill 1: Tower -> Satellite ("OUR 3 TIER EFFECTIVE REMEDY")
        TriangleLegPill(
          text = "▲ OUR 3 TIER EFFECTIVE REMEDY",
          borderColor = Color(0xFF38BDF8),
          textColor = Color(0xFFE0F2FE),
          modifier = Modifier
            .align(Alignment.TopStart)
            .offset(x = w * 0.12f, y = h * 0.12f),
        )

        // Pill 2: Client -> Tower ("UR RECHARGE PLAN")
        TriangleLegPill(
          text = "◀ UR RECHARGE PLAN",
          borderColor = Color(0xFF34D399),
          textColor = Color(0xFFD1FAE5),
          modifier = Modifier
            .align(Alignment.TopStart)
            .offset(x = w * 0.23f, y = h * 0.45f),
        )

        // Pill 3: Satellite -> Client ("POSITIVE CHANGES")
        TriangleLegPill(
          text = "▼ POSITIVE CHANGES",
          borderColor = Color(0xFFFFD54F),
          textColor = Color(0xFFFFF8E1),
          modifier = Modifier
            .align(Alignment.TopStart)
            .offset(x = w * 0.56f, y = h * 0.30f),
        )
      }

      // Wavy-road 2-line message ribbon cleanly anchored directly beneath the smiling home
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .background(
            Brush.horizontalGradient(
              listOf(
                Color(0xFF121E4A),
                Color(0xFF1E2E6F),
                Color(0xFF121E4A),
              ),
            ),
          )
          .border(
            BorderStroke(0.9.dp, Color(0xFFFFD54F).copy(alpha = 0.55f)),
            shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp),
          )
          .padding(horizontal = 14.dp, vertical = 10.dp)
          .testTag("god_signal_road_message"),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
          Text(
            text = "Recharge You / Your Family / Home Life",
            style = MaterialTheme.typography.titleSmall.copy(
              fontWeight = FontWeight.ExtraBold,
              letterSpacing = 0.3.sp,
            ),
            color = Color(0xFFFFE082),
            textAlign = TextAlign.Center,
          )
          Text(
            text = "With the Help of Astrolab△E Astro + Vastu + Jaap Remedies",
            style = MaterialTheme.typography.labelLarge.copy(
              fontWeight = FontWeight.Bold,
            ),
            color = Color.White,
            textAlign = TextAlign.Center,
          )
        }
      }
    }
  }
}

/**
 * Draws one directed leg of the Triangle signal flow:
 * - Soft glowing dashed track showing flow direction
 * - Two traveling bright signal streaks moving from start -> end
 * - Crisp directional arrowhead at the leg midpoint
 */
internal fun DrawScope.drawTriangleSignalLeg(
  start: Offset,
  end: Offset,
  color: Color,
  phase: Float,
) {
  val strokeScale = (size.width / 420f).coerceIn(0.8f, 2.2f)
  val glowWidth = 5.5f * strokeScale
  val coreWidth = 2.6f * strokeScale

  // Soft base glow
  drawLine(
    color = color.copy(alpha = 0.28f),
    start = start,
    end = end,
    strokeWidth = glowWidth,
    cap = StrokeCap.Round,
  )

  // Moving dashed signal rail
  val dashOn = 10f * strokeScale
  val dashOff = 8f * strokeScale
  val dashOffset = -phase * (dashOn + dashOff) * 3f
  drawLine(
    color = color.copy(alpha = 0.90f),
    start = start,
    end = end,
    strokeWidth = coreWidth,
    cap = StrokeCap.Round,
    pathEffect = PathEffect.dashPathEffect(floatArrayOf(dashOn, dashOff), dashOffset),
  )

  // Traveling bright energy streaks moving start -> end
  for (k in 0..1) {
    val t0 = ((phase + k * 0.5f) % 1f).coerceIn(0f, 0.80f)
    val t1 = (t0 + 0.20f).coerceAtMost(1f)
    val p0 = Offset(start.x + (end.x - start.x) * t0, start.y + (end.y - start.y) * t0)
    val p1 = Offset(start.x + (end.x - start.x) * t1, start.y + (end.y - start.y) * t1)
    drawLine(
      color = Color.White.copy(alpha = 0.92f),
      start = p0,
      end = p1,
      strokeWidth = 3.2f * strokeScale,
      cap = StrokeCap.Round,
    )
  }

  // Crisp directional arrowhead near 56% along the leg
  val arrowTip = Offset(
    start.x + (end.x - start.x) * 0.56f,
    start.y + (end.y - start.y) * 0.56f,
  )
  val angle = atan2(end.y - start.y, end.x - start.x)
  val arrowLen = 9f * strokeScale
  val spread = 0.52f
  val wing1 = Offset(
    arrowTip.x - arrowLen * cos(angle - spread),
    arrowTip.y - arrowLen * sin(angle - spread),
  )
  val wing2 = Offset(
    arrowTip.x - arrowLen * cos(angle + spread),
    arrowTip.y - arrowLen * sin(angle + spread),
  )
  val arrowPath = Path().apply {
    moveTo(arrowTip.x, arrowTip.y)
    lineTo(wing1.x, wing1.y)
    lineTo(wing2.x, wing2.y)
    close()
  }
  drawPath(path = arrowPath, color = color)
}

@Composable
internal fun TriangleLegPill(
  text: String,
  borderColor: Color,
  textColor: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = Color(0xD908142B),
    shape = RoundedCornerShape(999.dp),
    border = BorderStroke(1.dp, borderColor),
    modifier = modifier,
  ) {
    Text(
      text = text,
      color = textColor,
      fontSize = 6.8.sp,
      fontWeight = FontWeight.ExtraBold,
      letterSpacing = 0.25.sp,
      lineHeight = 8.sp,
      modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
    )
  }
}

