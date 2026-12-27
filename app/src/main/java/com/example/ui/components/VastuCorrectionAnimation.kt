package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.atan2

private data class VastuSpotInfo(
  val id: Int,
  val labelEn: String,
  val labelHi: String,
  val xFraction: Float,
  val yFraction: Float,
)

private val VASTU_DEFECT_SPOTS = listOf(
  VastuSpotInfo(0, "Wrong Door Entry", "गलत मुख्य द्वार", 0.23f, 0.78f),
  VastuSpotInfo(1, "Wrong Kitchen", "गलत रसोई घर", 0.76f, 0.30f),
  VastuSpotInfo(2, "Wrong Toilet", "गलत शौचालय", 0.52f, 0.29f),
  VastuSpotInfo(3, "Wrong Bedroom", "गलत शयनकक्ष", 0.26f, 0.28f),
)

/**
 * Stepwise animated Vastu map showing:
 * 1) Wrong Door Entry (red spot) -> Astrolabe Protection fires -> turns green
 * 2) Wrong Kitchen (red spot) -> Astrolabe Protection fires -> turns green
 * 3) Wrong Toilet (red spot) -> Astrolabe Protection fires -> turns green
 * 4) Wrong Bedroom (red spot) -> Astrolabe Protection fires -> turns green
 * Auto-loops and supports tapping Replay.
 */
@Composable
fun VastuCorrectionAnimationCard(
  modifier: Modifier = Modifier,
) {
  // fixedCount = number of spots currently turned green (0..4)
  var fixedCount by remember { mutableIntStateOf(0) }
  var firingTargetIndex by remember { mutableIntStateOf(-1) }
  var cycleKey by remember { mutableIntStateOf(0) }

  val beamProgress = remember { Animatable(0f) }
  val impactBurst = remember { Animatable(0f) }

  val pulseTransition = rememberInfiniteTransition(label = "vastuPulse")
  val pulse by pulseTransition.animateFloat(
    initialValue = 0.78f,
    targetValue = 1.25f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 750, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "spotPulse",
  )

  LaunchedEffect(cycleKey) {
    while (true) {
      fixedCount = 0
      firingTargetIndex = -1
      beamProgress.snapTo(0f)
      impactBurst.snapTo(0f)
      delay(950L)

      for (target in VASTU_DEFECT_SPOTS.indices) {
        firingTargetIndex = target
        beamProgress.snapTo(0f)
        impactBurst.snapTo(0f)
        beamProgress.animateTo(1f, animationSpec = tween(durationMillis = 680, easing = LinearEasing))
        fixedCount = target + 1
        impactBurst.animateTo(1f, animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing))
        delay(850L)
      }

      firingTargetIndex = -1
      delay(2_200L)
    }
  }

  val statusTextEn = when {
    fixedCount == 0 && firingTargetIndex == -1 -> "Detecting 4 Red Vastu Defect Spots..."
    firingTargetIndex >= 0 && fixedCount <= firingTargetIndex -> "Astrolabe Protection → ${VASTU_DEFECT_SPOTS[firingTargetIndex].labelEn}"
    fixedCount == 1 -> "Step 1 Done: Door Entry Turned Green ✓"
    fixedCount == 2 -> "Step 2 Done: Kitchen Turned Green ✓"
    fixedCount == 3 -> "Step 3 Done: Toilet Turned Green ✓"
    fixedCount >= 4 -> "All 4 Spots Corrected to GREEN by Astrolabe Protection! ✓"
    else -> "Harmonizing Home & Office Vastu..."
  }
  val statusTextHi = when {
    fixedCount == 0 && firingTargetIndex == -1 -> "4 लाल वास्तु दोष चिह्न पहचाने जा रहे हैं..."
    firingTargetIndex >= 0 && fixedCount <= firingTargetIndex -> "एस्ट्रोलेब सुरक्षा उपचार → ${VASTU_DEFECT_SPOTS[firingTargetIndex].labelHi}"
    fixedCount == 1 -> "चरण 1 पूर्ण: मुख्य द्वार हरा हुआ ✓"
    fixedCount == 2 -> "चरण 2 पूर्ण: रसोई घर हरा हुआ ✓"
    fixedCount == 3 -> "चरण 3 पूर्ण: शौचालय हरा हुआ ✓"
    fixedCount >= 4 -> "एस्ट्रोलेब सुरक्षा द्वारा सभी 4 दोष हरे (संतुलित) हुए! ✓"
    else -> "घर और कार्यस्थल का वास्तु संतुलित हो रहा है..."
  }

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .testTag("vastu_correction_animation"),
    shape = RoundedCornerShape(16.dp),
    color = Color(0xFF0A1F38),
    border = BorderStroke(1.3.dp, Color.White.copy(alpha = 0.72f)),
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      RedOnWhiteHeadingBox(
        titleEn = "Solution: Astrolabe Protection",
        titleHi = "समाधान: एस्ट्रोलेब सुरक्षा",
      )

      // Live floorplan Canvas with Astrolabe Gun & stepwise laser beam
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .aspectRatio(16f / 10f)
          .clip(RoundedCornerShape(12.dp))
          .background(Color(0xFF0D2847)),
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val w = size.width
          val h = size.height

          // Blueprint grid
          val gridStep = w / 16f
          var gx = 0f
          while (gx < w) {
            drawLine(
              color = Color.White.copy(alpha = 0.06f),
              start = Offset(gx, 0f),
              end = Offset(gx, h),
              strokeWidth = 1f,
            )
            gx += gridStep
          }
          var gy = 0f
          while (gy < h) {
            drawLine(
              color = Color.White.copy(alpha = 0.06f),
              start = Offset(0f, gy),
              end = Offset(w, gy),
              strokeWidth = 1f,
            )
            gy += gridStep
          }

          // Outer house walls
          val left = w * 0.07f
          val top = h * 0.11f
          val houseW = w * 0.86f
          val houseH = h * 0.78f
          drawRoundRect(
            color = Color(0xFF163B63),
            topLeft = Offset(left, top),
            size = Size(houseW, houseH),
            cornerRadius = CornerRadius(10f, 10f),
          )
          drawRoundRect(
            color = Color(0xFFBFD7ED),
            topLeft = Offset(left, top),
            size = Size(houseW, houseH),
            cornerRadius = CornerRadius(10f, 10f),
            style = Stroke(width = 4.dp.toPx()),
          )

          // Interior partition walls (Bedroom NW, Toilet middle N, Kitchen NE, Hall bottom)
          drawLine(
            color = Color(0xFFBFD7ED).copy(alpha = 0.85f),
            start = Offset(w * 0.42f, top),
            end = Offset(w * 0.42f, h * 0.50f),
            strokeWidth = 2.6.dp.toPx(),
          )
          drawLine(
            color = Color(0xFFBFD7ED).copy(alpha = 0.85f),
            start = Offset(w * 0.62f, top),
            end = Offset(w * 0.62f, h * 0.50f),
            strokeWidth = 2.6.dp.toPx(),
          )
          drawLine(
            color = Color(0xFFBFD7ED).copy(alpha = 0.85f),
            start = Offset(left, h * 0.50f),
            end = Offset(w * 0.32f, h * 0.50f),
            strokeWidth = 2.6.dp.toPx(),
          )
          drawLine(
            color = Color(0xFFBFD7ED).copy(alpha = 0.85f),
            start = Offset(w * 0.68f, h * 0.50f),
            end = Offset(left + houseW, h * 0.50f),
            strokeWidth = 2.6.dp.toPx(),
          )

          // Small architectural symbols inside rooms
          // Bedroom bed fixture (NW - shifted to old toilet point)
          drawRoundRect(
            color = Color.White.copy(alpha = 0.22f),
            topLeft = Offset(w * 0.11f, h * 0.20f),
            size = Size(w * 0.10f, h * 0.18f),
            cornerRadius = CornerRadius(4f, 4f),
          )
          drawRoundRect(
            color = Color.White.copy(alpha = 0.32f),
            topLeft = Offset(w * 0.12f, h * 0.22f),
            size = Size(w * 0.08f, h * 0.045f),
            cornerRadius = CornerRadius(3f, 3f),
          )
          // Toilet fixture (Middle N - between Bedroom and Kitchen)
          drawOval(
            color = Color.White.copy(alpha = 0.25f),
            topLeft = Offset(w * 0.495f, h * 0.38f),
            size = Size(w * 0.05f, h * 0.09f),
          )
          // Kitchen stove burners (NE)
          drawRect(
            color = Color.White.copy(alpha = 0.22f),
            topLeft = Offset(w * 0.81f, h * 0.18f),
            size = Size(w * 0.08f, h * 0.18f),
          )
          // Main Door entry arc (SW)
          drawArc(
            color = Color(0xFFFFD54F).copy(alpha = 0.7f),
            startAngle = -90f,
            sweepAngle = 90f,
            useCenter = true,
            topLeft = Offset(w * 0.18f, h * 0.76f),
            size = Size(w * 0.10f, h * 0.16f),
            style = Stroke(width = 2.dp.toPx()),
          )

          // Astrolabe Protection turret position (bottom-right hub inside blueprint)
          val gunCenter = Offset(w * 0.80f, h * 0.75f)
          val activeTargetSpot = if (firingTargetIndex in VASTU_DEFECT_SPOTS.indices) {
            VASTU_DEFECT_SPOTS[firingTargetIndex]
          } else {
            VASTU_DEFECT_SPOTS[fixedCount.coerceAtMost(VASTU_DEFECT_SPOTS.lastIndex)]
          }
          val activeTargetOffset = Offset(w * activeTargetSpot.xFraction, h * activeTargetSpot.yFraction)
          val aimAngleRad = atan2(activeTargetOffset.y - gunCenter.y, activeTargetOffset.x - gunCenter.x)
          val aimAngleDeg = (aimAngleRad * 180.0 / PI).toFloat()

          // Draw 3 Vastu Defect / Corrected Spots
          VASTU_DEFECT_SPOTS.forEachIndexed { idx, spot ->
            val center = Offset(w * spot.xFraction, h * spot.yFraction)
            val isGreen = idx < fixedCount
            val baseColor = if (isGreen) Color(0xFF00E676) else Color(0xFFFF1744)
            val glowRadius = if (isGreen) {
              22.dp.toPx() * (if (idx == fixedCount - 1) 1.15f else 1f)
            } else {
              20.dp.toPx() * pulse
            }

            // Outer glowing halo
            drawCircle(
              brush = Brush.radialGradient(
                colors = listOf(baseColor.copy(alpha = 0.55f), Color.Transparent),
                center = center,
                radius = glowRadius * 1.45f,
              ),
              radius = glowRadius * 1.45f,
              center = center,
            )

            // Impact ripple ring when just turned green
            if (idx == fixedCount - 1 && impactBurst.value > 0f && impactBurst.value < 1f) {
              drawCircle(
                color = Color(0xFFA7F3D0).copy(alpha = 1f - impactBurst.value),
                radius = (18f + impactBurst.value * 44f).dp.toPx(),
                center = center,
                style = Stroke(width = 3.dp.toPx()),
              )
            }

            // Core spot circle
            drawCircle(
              color = baseColor,
              radius = 12.dp.toPx(),
              center = center,
            )
            drawCircle(
              color = Color.White,
              radius = 12.dp.toPx(),
              center = center,
              style = Stroke(width = 2.dp.toPx()),
            )

            if (isGreen) {
              // Crisp white checkmark
              val checkPath = Path().apply {
                moveTo(center.x - 5.dp.toPx(), center.y)
                lineTo(center.x - 1.dp.toPx(), center.y + 4.dp.toPx())
                lineTo(center.x + 6.dp.toPx(), center.y - 4.dp.toPx())
              }
              drawPath(
                path = checkPath,
                color = Color.White,
                style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round),
              )
            } else {
              // Alert dot inside red spot
              drawCircle(
                color = Color.White,
                radius = 3.dp.toPx(),
                center = center,
              )
            }
          }

          // Laser / Energy beam firing from Astrolabe gun to active spot
          if (firingTargetIndex in VASTU_DEFECT_SPOTS.indices && beamProgress.value > 0f && beamProgress.value < 1f) {
            val targetSpot = VASTU_DEFECT_SPOTS[firingTargetIndex]
            val target = Offset(w * targetSpot.xFraction, h * targetSpot.yFraction)
            val head = Offset(
              x = gunCenter.x + (target.x - gunCenter.x) * beamProgress.value,
              y = gunCenter.y + (target.y - gunCenter.y) * beamProgress.value,
            )
            drawLine(
              color = Color(0xFF69F0AE).copy(alpha = 0.5f),
              start = gunCenter,
              end = head,
              strokeWidth = 10.dp.toPx(),
              cap = StrokeCap.Round,
            )
            drawLine(
              color = Color(0xFFFFFFFF),
              start = gunCenter,
              end = head,
              strokeWidth = 3.5.dp.toPx(),
              cap = StrokeCap.Round,
            )
            drawCircle(
              color = Color(0xFFFFEA00),
              radius = 7.dp.toPx(),
              center = head,
            )
          }

          // Astrolabe Gun turret (rotating barrel + golden body)
          rotate(degrees = aimAngleDeg, pivot = gunCenter) {
            drawRoundRect(
              color = Color(0xFFFFD54F),
              topLeft = Offset(gunCenter.x, gunCenter.y - 5.dp.toPx()),
              size = Size(28.dp.toPx(), 10.dp.toPx()),
              cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
            )
            drawCircle(
              color = Color(0xFF00E676),
              radius = 4.dp.toPx(),
              center = Offset(gunCenter.x + 28.dp.toPx(), gunCenter.y),
            )
          }
          drawCircle(
            color = Color(0xFFC62828),
            radius = 16.dp.toPx(),
            center = gunCenter,
          )
          drawCircle(
            color = Color(0xFFFFD54F),
            radius = 16.dp.toPx(),
            center = gunCenter,
            style = Stroke(width = 2.6.dp.toPx()),
          )
          // Mini triangle symbol on Astrolabe Gun
          val tri = Path().apply {
            moveTo(gunCenter.x, gunCenter.y - 8.dp.toPx())
            lineTo(gunCenter.x - 7.dp.toPx(), gunCenter.y + 6.dp.toPx())
            lineTo(gunCenter.x + 7.dp.toPx(), gunCenter.y + 6.dp.toPx())
            close()
          }
          drawPath(tri, color = Color.White)
        }

        // Room & spot labels overlaid cleanly (Bedroom left, Toilet middle, Kitchen right)
        RoomSpotChip(
          text = "Bedroom",
          isGreen = 3 < fixedCount,
          modifier = Modifier
            .align(Alignment.TopStart)
            .padding(start = 26.dp, top = 8.dp),
        )
        RoomSpotChip(
          text = "Toilet",
          isGreen = 2 < fixedCount,
          modifier = Modifier
            .align(Alignment.TopCenter)
            .padding(top = 8.dp),
        )
        RoomSpotChip(
          text = "Kitchen",
          isGreen = 1 < fixedCount,
          modifier = Modifier
            .align(Alignment.TopEnd)
            .padding(end = 36.dp, top = 8.dp),
        )
        RoomSpotChip(
          text = "Main Door Entry",
          isGreen = 0 < fixedCount,
          modifier = Modifier
            .align(Alignment.BottomStart)
            .padding(start = 10.dp, bottom = 6.dp),
        )
        Box(
          modifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(end = 8.dp, bottom = 6.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFFC62828))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        ) {
          Text(
            text = "Astrolabe Protection",
            color = Color.White,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.ExtraBold,
          )
        }
      }

      // Live status banner
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (fixedCount >= 4) Color(0xFF0B5D32) else Color(0xFF1A237E),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = if (fixedCount >= 4) Icons.Default.CheckCircle else Icons.Default.PlayArrow,
            contentDescription = null,
            tint = if (fixedCount >= 4) Color(0xFF69F0AE) else Color(0xFFFFD54F),
            modifier = Modifier.size(20.dp),
          )
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = statusTextEn,
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              color = Color.White,
            )
            Text(
              text = statusTextHi,
              style = MaterialTheme.typography.labelSmall,
              color = Color(0xFFF5F5F5),
            )
          }
          Surface(
            shape = CircleShape,
            color = Color.White,
            modifier = Modifier
              .size(34.dp)
              .clip(CircleShape)
              .clickable { cycleKey++ },
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Default.Replay,
                contentDescription = "Replay Vastu animation",
                tint = VividDarkRedStyle.HeadingRed,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun RoomSpotChip(
  text: String,
  isGreen: Boolean,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .clip(RoundedCornerShape(8.dp))
      .background(if (isGreen) Color(0xFF0B5D32) else Color(0xFFC62828))
      .padding(horizontal = 7.dp, vertical = 2.dp),
  ) {
    Text(
      text = if (isGreen) "$text ✓" else text,
      color = Color.White,
      fontSize = 9.5.sp,
      fontWeight = FontWeight.Bold,
    )
  }
}
