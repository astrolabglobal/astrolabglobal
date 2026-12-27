package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private enum class FaithTradition(
  val stepNumber: Int,
  val label: String,
  val chantEn: String,
  val chantHi: String,
  val bgColor: Color,
  val attireColor: Color,
  val accentColor: Color,
  val skinColor: Color,
) {
  HINDU(
    stepNumber = 1,
    label = "Hindu",
    chantEn = "\"Sita Ram · Sita Ram\"",
    chantHi = "\"सीता राम · सीता राम\"",
    bgColor = Color(0xFF8C2D00),
    attireColor = Color(0xFFFF7043),
    accentColor = Color(0xFFFFD54F),
    skinColor = Color(0xFFD99B6C),
  ),
  SIKH(
    stepNumber = 2,
    label = "Sikh",
    chantEn = "\"Waheguru · Waheguru\"",
    chantHi = "\"वाहेगुरु · वाहेगुरु\"",
    bgColor = Color(0xFF0D47A1),
    attireColor = Color(0xFF1E88E5),
    accentColor = Color(0xFFFFCA28),
    skinColor = Color(0xFFD79A6B),
  ),
  MUSLIM(
    stepNumber = 3,
    label = "Muslim",
    chantEn = "\"Allah · Allah\"",
    chantHi = "\"अल्लाह · अल्लाह\"",
    bgColor = Color(0xFF0B5D32),
    attireColor = Color(0xFF2E7D32),
    accentColor = Color(0xFFA5D6A7),
    skinColor = Color(0xFFD5986A),
  ),
  CHRISTIAN(
    stepNumber = 4,
    label = "Christian",
    chantEn = "\"Jesus save with Your blood · Jesus save with Your blood\"",
    chantHi = "\"यीशु अपने लहू से बचाएँ · यीशु अपने लहू से बचाएँ\"",
    bgColor = Color(0xFF4A148C),
    attireColor = Color(0xFF5C6BC0),
    accentColor = Color(0xFFFFE082),
    skinColor = Color(0xFFE0A87E),
  ),
}

/**
 * 4-Step Animated Naam Jaap visual showing a person from each faith (Hindu, Sikh, Muslim, Christian)
 * holding heavy Karma luggage on their head that VISUALLY SHRINKS as they chant.
 */
@Composable
fun KarmaJaapFourStepAnimationCard(
  modifier: Modifier = Modifier,
  onOpen108JaapTutorial: (() -> Unit)? = null,
  showOpen108Button: Boolean = true,
) {
  var currentStep by remember { mutableIntStateOf(0) }
  var replayToken by remember { mutableIntStateOf(0) }
  var show108TutorialDialog by remember { mutableStateOf(false) }

  val luggageScale = remember { Animatable(1f) }

  val auraTransition = rememberInfiniteTransition(label = "jaapAura")
  val floatOffset by auraTransition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1200, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "sparkRise",
  )
  val chantGlow by auraTransition.animateFloat(
    initialValue = 0.85f,
    targetValue = 1.0f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 700, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "bubbleGlow",
  )

  // Shrinking luggage animation + auto-advance through the 4 faith steps
  LaunchedEffect(currentStep, replayToken) {
    luggageScale.snapTo(1.0f)
    delay(400L)
    luggageScale.animateTo(
      targetValue = 0.22f,
      animationSpec = tween(durationMillis = 2_400, easing = FastOutSlowInEasing),
    )
    delay(1_300L)
    currentStep = (currentStep + 1) % FaithTradition.entries.size
  }

  val tradition = FaithTradition.entries[currentStep]
  val baggagePercent = (luggageScale.value * 100f).roundToInt().coerceIn(20, 100)

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .testTag("karma_jaap_four_step_animation"),
    shape = RoundedCornerShape(16.dp),
    color = tradition.bgColor,
    border = BorderStroke(1.3.dp, Color.White.copy(alpha = 0.78f)),
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      RedOnWhiteHeadingBox(
        titleEn = "Solution: Systematic Naam Jaap",
        titleHi = "समाधान: व्यवस्थित नाम जाप",
      )

      // Main animated scene
      AnimatedContent(
        targetState = tradition,
        transitionSpec = { fadeIn(tween(280)) togetherWith fadeOut(tween(220)) },
        label = "faithStepScene",
      ) { activeTradition ->
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(212.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
              Brush.verticalGradient(
                colors = listOf(
                  activeTradition.bgColor.copy(alpha = 0.92f),
                  Color(0xFF141B2D),
                ),
              ),
            ),
        ) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * 0.30f
            val floorY = h * 0.92f

            // Ground line
            drawRect(
              color = Color.Black.copy(alpha = 0.25f),
              topLeft = Offset(0f, floorY),
              size = Size(w, h - floorY),
            )

            // Radiant chanting aura behind person
            val auraRadius = 56.dp.toPx() * (1f + (1f - luggageScale.value) * 0.38f)
            drawCircle(
              brush = Brush.radialGradient(
                colors = listOf(
                  activeTradition.accentColor.copy(alpha = 0.45f * chantGlow),
                  Color.Transparent,
                ),
                center = Offset(cx, h * 0.56f),
                radius = auraRadius,
              ),
              radius = auraRadius,
              center = Offset(cx, h * 0.56f),
            )

            // Floating light sparks rising as chanting burns karma
            for (i in 0..7) {
              val progress = (floatOffset + i * 0.13f) % 1f
              val sx = cx + ((i % 2 * 2 - 1) * (14 + (i * 7) % 28)).dp.toPx()
              val sy = h * 0.72f - progress * h * 0.55f
              drawCircle(
                color = activeTradition.accentColor.copy(alpha = (1f - progress) * 0.85f),
                radius = (2.5f + (1f - progress) * 2.5f).dp.toPx(),
                center = Offset(sx, sy),
              )
            }

            // Person body (traditional attire)
            val shoulderY = h * 0.56f
            drawRoundRect(
              color = activeTradition.attireColor,
              topLeft = Offset(cx - 22.dp.toPx(), shoulderY),
              size = Size(44.dp.toPx(), floorY - shoulderY),
              cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
            )
            // Traditional stole / accent sash for Hindu / Christian
            if (activeTradition == FaithTradition.HINDU) {
              val shawl = Path().apply {
                moveTo(cx - 18.dp.toPx(), shoulderY + 4.dp.toPx())
                lineTo(cx + 16.dp.toPx(), floorY - 12.dp.toPx())
                lineTo(cx + 22.dp.toPx(), floorY - 12.dp.toPx())
                lineTo(cx - 10.dp.toPx(), shoulderY + 4.dp.toPx())
                close()
              }
              drawPath(shawl, color = activeTradition.accentColor.copy(alpha = 0.85f))
            } else if (activeTradition == FaithTradition.CHRISTIAN) {
              // Small golden cross pendant
              val crossY = shoulderY + 20.dp.toPx()
              drawLine(
                color = activeTradition.accentColor,
                start = Offset(cx, crossY - 7.dp.toPx()),
                end = Offset(cx, crossY + 9.dp.toPx()),
                strokeWidth = 2.6.dp.toPx(),
              )
              drawLine(
                color = activeTradition.accentColor,
                start = Offset(cx - 5.dp.toPx(), crossY - 2.dp.toPx()),
                end = Offset(cx + 5.dp.toPx(), crossY - 2.dp.toPx()),
                strokeWidth = 2.6.dp.toPx(),
              )
            }

            // Head
            val headCenter = Offset(cx, h * 0.45f)
            val headR = 16.dp.toPx()
            drawCircle(
              color = activeTradition.skinColor,
              radius = headR,
              center = headCenter,
            )

            // Traditional headwear / mark
            when (activeTradition) {
              FaithTradition.HINDU -> {
                // Hair cap
                drawArc(
                  color = Color(0xFF2B1B12),
                  startAngle = 180f,
                  sweepAngle = 180f,
                  useCenter = true,
                  topLeft = Offset(headCenter.x - headR, headCenter.y - headR),
                  size = Size(headR * 2, headR * 1.4f),
                )
                // Red Tilak on forehead
                drawRoundRect(
                  color = Color(0xFFD50000),
                  topLeft = Offset(headCenter.x - 1.5.dp.toPx(), headCenter.y - 7.dp.toPx()),
                  size = Size(3.dp.toPx(), 7.dp.toPx()),
                  cornerRadius = CornerRadius(2f, 2f),
                )
              }
              FaithTradition.SIKH -> {
                // Royal Sikh Dastar (Turban)
                drawOval(
                  color = Color(0xFF0D47A1),
                  topLeft = Offset(headCenter.x - 19.dp.toPx(), headCenter.y - 24.dp.toPx()),
                  size = Size(38.dp.toPx(), 24.dp.toPx()),
                )
                drawArc(
                  color = Color(0xFFFFD54F),
                  startAngle = 180f,
                  sweepAngle = 180f,
                  useCenter = false,
                  topLeft = Offset(headCenter.x - 17.dp.toPx(), headCenter.y - 16.dp.toPx()),
                  size = Size(34.dp.toPx(), 16.dp.toPx()),
                  style = Stroke(width = 2.dp.toPx()),
                )
                // Beard
                drawArc(
                  color = Color(0xFF2B1B12),
                  startAngle = 0f,
                  sweepAngle = 180f,
                  useCenter = true,
                  topLeft = Offset(headCenter.x - 13.dp.toPx(), headCenter.y + 1.dp.toPx()),
                  size = Size(26.dp.toPx(), 20.dp.toPx()),
                )
              }
              FaithTradition.MUSLIM -> {
                // White Islamic Topi (Cap)
                drawRoundRect(
                  color = Color.White,
                  topLeft = Offset(headCenter.x - 15.dp.toPx(), headCenter.y - 21.dp.toPx()),
                  size = Size(30.dp.toPx(), 13.dp.toPx()),
                  cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                )
                drawLine(
                  color = Color(0xFF2E7D32),
                  start = Offset(headCenter.x - 14.dp.toPx(), headCenter.y - 11.dp.toPx()),
                  end = Offset(headCenter.x + 14.dp.toPx(), headCenter.y - 11.dp.toPx()),
                  strokeWidth = 2.dp.toPx(),
                )
                // Neat beard
                drawArc(
                  color = Color(0xFF2B1B12),
                  startAngle = 10f,
                  sweepAngle = 160f,
                  useCenter = true,
                  topLeft = Offset(headCenter.x - 12.dp.toPx(), headCenter.y + 2.dp.toPx()),
                  size = Size(24.dp.toPx(), 17.dp.toPx()),
                )
              }
              FaithTradition.CHRISTIAN -> {
                // Neat hair
                drawArc(
                  color = Color(0xFF4E342E),
                  startAngle = 180f,
                  sweepAngle = 180f,
                  useCenter = true,
                  topLeft = Offset(headCenter.x - headR, headCenter.y - headR - 1.dp.toPx()),
                  size = Size(headR * 2, headR * 1.45f),
                )
              }
            }

            // Peaceful eyes + smile
            drawCircle(Color(0xFF2B1B12), radius = 1.8.dp.toPx(), center = Offset(headCenter.x - 5.dp.toPx(), headCenter.y - 1.dp.toPx()))
            drawCircle(Color(0xFF2B1B12), radius = 1.8.dp.toPx(), center = Offset(headCenter.x + 5.dp.toPx(), headCenter.y - 1.dp.toPx()))
            drawArc(
              color = Color(0xFF5D2A1A),
              startAngle = 15f,
              sweepAngle = 150f,
              useCenter = false,
              topLeft = Offset(headCenter.x - 5.dp.toPx(), headCenter.y + 2.dp.toPx()),
              size = Size(10.dp.toPx(), 6.dp.toPx()),
              style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round),
            )

            // Raised arms holding the head luggage
            val s = luggageScale.value
            val luggageBottomY = headCenter.y - 22.dp.toPx()
            drawLine(
              color = activeTradition.skinColor,
              start = Offset(cx - 20.dp.toPx(), shoulderY + 12.dp.toPx()),
              end = Offset(cx - (14f + 16f * s).dp.toPx(), luggageBottomY - 2.dp.toPx()),
              strokeWidth = 6.dp.toPx(),
              cap = StrokeCap.Round,
            )
            drawLine(
              color = activeTradition.skinColor,
              start = Offset(cx + 20.dp.toPx(), shoulderY + 12.dp.toPx()),
              end = Offset(cx + (14f + 16f * s).dp.toPx(), luggageBottomY - 2.dp.toPx()),
              strokeWidth = 6.dp.toPx(),
              cap = StrokeCap.Round,
            )

            // Shrinking heavy Karma luggage stacked on head
            val boxW = (84f * s).coerceAtLeast(20f).dp.toPx()
            val boxH = (50f * s).coerceAtLeast(13f).dp.toPx()
            val boxTop = luggageBottomY - boxH
            val boxLeft = cx - boxW / 2f

            // Bottom heavy trunk
            drawRoundRect(
              color = Color(0xFF6D4C41),
              topLeft = Offset(boxLeft, boxTop),
              size = Size(boxW, boxH),
              cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
            )
            drawRoundRect(
              color = Color(0xFF3E2723),
              topLeft = Offset(boxLeft, boxTop),
              size = Size(boxW, boxH),
              cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
              style = Stroke(width = 2.dp.toPx()),
            )
            // Top bundle tied with ropes
            val topW = boxW * 0.78f
            val topH = boxH * 0.55f
            drawRoundRect(
              color = Color(0xFF8D6E63),
              topLeft = Offset(cx - topW / 2f, boxTop - topH + 3.dp.toPx()),
              size = Size(topW, topH),
              cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx()),
            )
            // Vertical rope straps
            drawLine(
              color = Color(0xFFFFD54F),
              start = Offset(cx - boxW * 0.25f, boxTop - topH + 3.dp.toPx()),
              end = Offset(cx - boxW * 0.25f, boxTop + boxH),
              strokeWidth = 2.dp.toPx(),
            )
            drawLine(
              color = Color(0xFFFFD54F),
              start = Offset(cx + boxW * 0.25f, boxTop - topH + 3.dp.toPx()),
              end = Offset(cx + boxW * 0.25f, boxTop + boxH),
              strokeWidth = 2.dp.toPx(),
            )
          }

          // Right side: Speech / Chanting Bubble + Tradition label
          Column(
            modifier = Modifier
              .align(Alignment.CenterEnd)
              .fillMaxWidth(0.55f)
              .padding(end = 10.dp, top = 8.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(activeTradition.accentColor)
                .padding(horizontal = 10.dp, vertical = 3.dp),
            ) {
              Text(
                text = "Step ${activeTradition.stepNumber}: ${activeTradition.label} Attire",
                color = Color(0xFF1A1A1A),
                fontSize = 10.5.sp,
                fontWeight = FontWeight.ExtraBold,
              )
            }
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = Color.White,
              border = BorderStroke(1.5.dp, VividDarkRedStyle.HeadingRed),
              shadowElevation = 4.dp,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp),
              ) {
                Text(
                  text = activeTradition.chantEn,
                  style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                  color = VividDarkRedStyle.HeadingRed,
                  textAlign = TextAlign.Center,
                )
                Text(
                  text = activeTradition.chantHi,
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                  color = Color(0xFF4E342E),
                  textAlign = TextAlign.Center,
                )
              }
            }
            Text(
              text = if (baggagePercent <= 35) "Heavy luggage shrank! ✨" else "Chanting shrinks karma luggage...",
              color = Color.White,
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              textAlign = TextAlign.Center,
            )
          }
        }
      }

      // Live Shrinking Karma Baggage Progress Bar
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = "Heavy Karma Baggage Size",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
          )
          Text(
            text = "$baggagePercent%",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = if (baggagePercent <= 35) Color(0xFF69F0AE) else Color(0xFFFFD54F),
          )
        }
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(Color.Black.copy(alpha = 0.35f)),
        ) {
          Box(
            modifier = Modifier
              .fillMaxHeight()
              .fillMaxWidth(luggageScale.value.coerceIn(0.18f, 1f))
              .clip(RoundedCornerShape(6.dp))
              .background(
                if (baggagePercent <= 35) Color(0xFF00E676) else Color(0xFFFFAB40),
              ),
          )
        }
      }

      if (showOpen108Button) {
        Button(
          onClick = {
            if (onOpen108JaapTutorial != null) {
              onOpen108JaapTutorial()
            } else {
              show108TutorialDialog = true
            }
          },
          colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFFFFD54F),
            contentColor = Color(0xFF1A1000),
          ),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("karma_jaap_card_open_108_button"),
        ) {
          Icon(Icons.Default.TouchApp, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "Karma Jaap · 108 Hand-Count Tutorial",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
            textAlign = TextAlign.Center,
          )
        }
      }
    }
  }

  if (show108TutorialDialog) {
    Unique108JaapTutorialDialog(
      onDismiss = { show108TutorialDialog = false },
      onOpenKarmaJaap = { show108TutorialDialog = false },
    )
  }
}
