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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.CelestialOutline
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.IndigoElevated
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.PaymentGreen
import com.example.ui.theme.SquareCopper
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted
import com.example.vastu.VastuItemType

enum class VastuCornerPreset(
  val code: String,
  val labelEn: String,
  val labelHi: String,
  val centerDegree: Float,
) {
  NE("NE", "North-East", "ईशान कोण", 45f),
  SE("SE", "South-East", "आग्नेय कोण", 135f),
  SW("SW", "South-West", "नैऋत्य कोण", 225f),
  NW("NW", "North-West", "वायव्य कोण", 315f),
}

/**
 * Interactive animated guide popup teaching the client how to identify:
 * 1. Corner Extended (कोना बढ़ा हुआ) — protrudes OUTSIDE the regular plot rectangle
 * 2. Corner Cut (कोना कटा हुआ) — notches/misses INSIDE the regular plot rectangle
 * Shows a live pulsing compass ray from plot center to the chosen corner (NE / SE / SW / NW)
 * and lets the client either apply that corner's degree directly or launch the live compass.
 */
@Composable
fun VastuCornerGuideDialog(
  initialType: VastuItemType,
  itemLabel: String,
  onUsePresetDegree: (corner: VastuCornerPreset) -> Unit,
  onOpenLiveCompass: () -> Unit,
  onDismiss: () -> Unit,
) {
  var previewExtended by remember(initialType) { mutableStateOf(initialType == VastuItemType.CORNER_EXTENDED) }
  var selectedCorner by remember { mutableStateOf(VastuCornerPreset.NE) }

  val transition = rememberInfiniteTransition(label = "corner_guide_anim")
  val pulse by transition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1500, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "corner_pulse",
  )

  val accentColor = if (previewExtended) Color(0xFF1565C0) else Color(0xFFC62828)
  val accentBg = if (previewExtended) Color(0xFFE3F2FD) else Color(0xFFFFEBEE)

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = MidnightSurface,
      border = BorderStroke(1.8.dp, ChampagneGold),
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 18.dp)
        .testTag("vastu_corner_guide_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.Top,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = "$itemLabel · Visual Guide",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = StarlightIvory,
            )
            Text(
              text = "कोना बढ़ा हुआ vs कोना कटा हुआ — एनिमेटेड कम्पास गाइड",
              style = MaterialTheme.typography.labelSmall,
              color = ChampagneGold,
            )
          }
          IconButton(
            onClick = onDismiss,
            modifier = Modifier.testTag("corner_guide_close_button"),
          ) {
            Icon(Icons.Default.Close, contentDescription = "Close corner guide", tint = StarlightMuted)
          }
        }

        // Toggle Extended vs Cut so client can clearly compare both shapes
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (previewExtended) Color(0xFF1565C0) else IndigoElevated,
            border = BorderStroke(1.2.dp, if (previewExtended) Color.White else CelestialOutline),
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .clip(RoundedCornerShape(10.dp))
              .clickable { previewExtended = true }
              .testTag("corner_guide_tab_extended"),
          ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
              Text(
                text = "1. Corner Extended\nकोना बढ़ा हुआ",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (previewExtended) Color.White else StarlightIvory,
                textAlign = TextAlign.Center,
              )
            }
          }
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (!previewExtended) Color(0xFFC62828) else IndigoElevated,
            border = BorderStroke(1.2.dp, if (!previewExtended) Color.White else CelestialOutline),
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .clip(RoundedCornerShape(10.dp))
              .clickable { previewExtended = false }
              .testTag("corner_guide_tab_cut"),
          ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
              Text(
                text = "2. Corner Cut\nकोना कटा हुआ",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (!previewExtended) Color.White else StarlightIvory,
                textAlign = TextAlign.Center,
              )
            }
          }
        }

        // Live animated plot + compass canvas
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = accentBg,
          border = BorderStroke(1.6.dp, accentColor),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("corner_guide_animation_canvas"),
        ) {
          Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            AnimatedPlotCornerCanvas(
              isExtended = previewExtended,
              corner = selectedCorner,
              pulse = pulse,
              modifier = Modifier
                .fillMaxWidth()
                .height(210.dp),
            )
            Text(
              text = if (previewExtended) {
                "Watch the blue protrusion push OUTWARD beyond the dotted normal rectangle boundary.\nदेखें: नीला भाग सामान्य चौकोर सीमा से बाहर की ओर बढ़ा हुआ है।"
              } else {
                "Watch the red hatched notch cut INWARD inside the dotted normal rectangle boundary.\nदेखें: लाल कटा हुआ भाग सामान्य चौकोर सीमा के अंदर से गायब है।"
              },
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
              color = accentColor,
              textAlign = TextAlign.Center,
            )
          }
        }

        // Interactive 4-corner compass chips
        Text(
          text = "Tap a corner to preview direction / दिशा देखने हेतु कोना चुनें:",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
          color = ChampagneGold,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          VastuCornerPreset.entries.forEach { preset ->
            val isSel = selectedCorner == preset
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = if (isSel) ChampagneGold else IndigoElevated,
              border = BorderStroke(1.dp, if (isSel) Color.White else CelestialOutline),
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable { selectedCorner = preset }
                .testTag("corner_preset_${preset.code}"),
            ) {
              Column(
                modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
              ) {
                Text(
                  text = preset.code,
                  style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                  color = if (isSel) Color.White else StarlightIvory,
                )
                Text(
                  text = "${preset.centerDegree.toInt()}°",
                  style = MaterialTheme.typography.labelSmall,
                  color = if (isSel) Color(0xFFFFF8E1) else StarlightMuted,
                )
              }
            }
          }
        }

        // Helpful status note for NE extension vs other extensions / cuts
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = if (previewExtended && selectedCorner == VastuCornerPreset.NE) Color(0xFFE8F5E9) else Color(0xFFFFF3E0),
          border = BorderStroke(
            1.dp,
            if (previewExtended && selectedCorner == VastuCornerPreset.NE) PaymentGreen else SquareCopper,
          ),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = when {
              previewExtended && selectedCorner == VastuCornerPreset.NE ->
                "NE (ईशान) Extended: Traditionally auspicious — brings clarity, wisdom & growth. (शुभ बढ़ोतरी)"
              previewExtended ->
                "${selectedCorner.code} (${selectedCorner.labelHi}) Extended: Causes zone imbalance — Vedic/MahaVastu/Feng Shui remedies will be generated."
              else ->
                "${selectedCorner.code} (${selectedCorner.labelHi}) Cut: Missing corner weakens this direction — virtual-extension remedies will be generated."
            },
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = if (previewExtended && selectedCorner == VastuCornerPreset.NE) Color(0xFF1B5E20) else Color(0xFF8D3B00),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
          )
        }

        // Actions
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Button(
            onClick = { onUsePresetDegree(selectedCorner) },
            colors = ButtonDefaults.buttonColors(containerColor = PaymentGreen, contentColor = Color.White),
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .testTag("corner_guide_use_preset_button"),
          ) {
            Text(
              text = "Use ${selectedCorner.code} (${selectedCorner.centerDegree.toInt()}°)",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              maxLines = 1,
            )
          }
          OutlinedButton(
            onClick = onOpenLiveCompass,
            border = BorderStroke(1.2.dp, ChampagneGold),
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .testTag("corner_guide_live_compass_button"),
          ) {
            Icon(Icons.Default.Explore, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.size(4.dp))
            Text(
              text = "Live Compass",
              color = StarlightIvory,
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun AnimatedPlotCornerCanvas(
  isExtended: Boolean,
  corner: VastuCornerPreset,
  pulse: Float,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f
    val rectW = w * 0.56f
    val rectH = h * 0.58f
    val left = cx - rectW / 2f
    val top = cy - rectH / 2f
    val right = cx + rectW / 2f
    val bottom = cy + rectH / 2f
    val bump = minOf(rectW, rectH) * 0.25f * (0.55f + 0.45f * kotlin.math.sin(pulse * Math.PI).toFloat())
    val cut = minOf(rectW, rectH) * 0.28f * (0.55f + 0.45f * kotlin.math.sin(pulse * Math.PI).toFloat())

    val labelPaint = android.graphics.Paint().apply {
      isAntiAlias = true
      textSize = 26f
      typeface = android.graphics.Typeface.DEFAULT_BOLD
      textAlign = android.graphics.Paint.Align.CENTER
      color = android.graphics.Color.rgb(30, 41, 59)
    }

    // Compass direction labels (North at top, East right, South bottom, West left)
    drawContext.canvas.nativeCanvas.drawText("N (0°)", cx, top - 16f, labelPaint)
    drawContext.canvas.nativeCanvas.drawText("S (180°)", cx, bottom + 30f, labelPaint)
    drawContext.canvas.nativeCanvas.drawText("W", left - 26f, cy + 8f, labelPaint)
    drawContext.canvas.nativeCanvas.drawText("E", right + 26f, cy + 8f, labelPaint)

    // Base house rectangle fill
    drawRect(
      color = Color(0xFFFFFDF7),
      topLeft = Offset(left, top),
      size = Size(rectW, rectH),
    )

    // Dotted normal rectangle reference boundary
    drawRect(
      color = Color(0xFF475569),
      topLeft = Offset(left, top),
      size = Size(rectW, rectH),
      style = Stroke(width = 3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)),
    )

    val cornerPt = when (corner) {
      VastuCornerPreset.NE -> Offset(right, top)
      VastuCornerPreset.SE -> Offset(right, bottom)
      VastuCornerPreset.SW -> Offset(left, bottom)
      VastuCornerPreset.NW -> Offset(left, top)
    }
    val dxSign = if (corner == VastuCornerPreset.NE || corner == VastuCornerPreset.SE) 1f else -1f
    val dySign = if (corner == VastuCornerPreset.NE || corner == VastuCornerPreset.NW) -1f else 1f

    if (isExtended) {
      // Animated outward protruding extension block
      val extPath = Path().apply {
        val anchorX = cornerPt.x - dxSign * (rectW * 0.28f)
        val anchorY = cornerPt.y - dySign * (rectH * 0.28f)
        moveTo(anchorX, cornerPt.y)
        lineTo(anchorX, cornerPt.y + dySign * bump)
        lineTo(cornerPt.x + dxSign * bump, cornerPt.y + dySign * bump)
        lineTo(cornerPt.x + dxSign * bump, anchorY)
        lineTo(cornerPt.x, anchorY)
        lineTo(cornerPt.x, cornerPt.y)
        close()
      }
      drawPath(extPath, color = Color(0xFF1E88E5).copy(alpha = 0.42f))
      drawPath(extPath, color = Color(0xFF0D47A1), style = Stroke(width = 4f))

      // Pulsing target ring at extended tip
      val tip = Offset(cornerPt.x + dxSign * bump, cornerPt.y + dySign * bump)
      drawCircle(
        color = Color(0xFF1565C0).copy(alpha = 0.35f * (1f - pulse)),
        radius = 12f + 22f * pulse,
        center = tip,
      )
      drawCircle(color = Color(0xFF0D47A1), radius = 7f, center = tip)

      // Arrow from plot center toward extended corner
      drawLine(
        color = Color(0xFF0D47A1),
        start = Offset(cx, cy),
        end = tip,
        strokeWidth = 4f,
        cap = StrokeCap.Round,
      )
    } else {
      // Animated missing/cut corner triangle sliced INWARD
      val p1 = Offset(cornerPt.x - dxSign * cut, cornerPt.y)
      val p2 = Offset(cornerPt.x, cornerPt.y - dySign * cut)
      val cutPath = Path().apply {
        moveTo(cornerPt.x, cornerPt.y)
        lineTo(p1.x, p1.y)
        lineTo(p2.x, p2.y)
        close()
      }
      drawPath(cutPath, color = Color(0xFFEF5350).copy(alpha = 0.48f))
      drawPath(
        cutPath,
        color = Color(0xFFB71C1C),
        style = Stroke(width = 4f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f), 0f)),
      )
      // Solid inner cut edge showing missing portion
      drawLine(
        color = Color(0xFFB71C1C),
        start = p1,
        end = p2,
        strokeWidth = 5f,
        cap = StrokeCap.Round,
      )

      val cutMid = Offset((p1.x + p2.x) / 2f, (p1.y + p2.y) / 2f)
      drawCircle(
        color = Color(0xFFC62828).copy(alpha = 0.38f * (1f - pulse)),
        radius = 12f + 22f * pulse,
        center = cutMid,
      )
      drawCircle(color = Color(0xFFB71C1C), radius = 7f, center = cutMid)

      // Arrow from plot center toward cut corner
      drawLine(
        color = Color(0xFFB71C1C),
        start = Offset(cx, cy),
        end = cutMid,
        strokeWidth = 4f,
        cap = StrokeCap.Round,
      )
    }

    // Center "Stand Here" dot
    drawCircle(color = Color(0xFF2E7D32), radius = 10f, center = Offset(cx, cy))
    drawCircle(color = Color.White, radius = 4f, center = Offset(cx, cy))
    val centerPaint = android.graphics.Paint().apply {
      isAntiAlias = true
      textSize = 20f
      typeface = android.graphics.Typeface.DEFAULT_BOLD
      textAlign = android.graphics.Paint.Align.CENTER
      color = android.graphics.Color.rgb(27, 94, 32)
    }
    drawContext.canvas.nativeCanvas.drawText("Center", cx, cy + 28f, centerPaint)
  }
}
