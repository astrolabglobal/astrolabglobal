package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.JetBrainsMonoFamily
import kotlinx.coroutines.delay

/**
 * Pure data model for the unique 18-part per hand × 2 hands × 3 cycles = 108 chants Naam Jaap method:
 * - Parts 1..12: 4 fingers × 3 segments (pressed with SAME hand's thumb)
 * - Parts 13..15: Thumb × 3 segments (pressed with OTHER hand's thumb)
 * - Parts 16..18: 1st bracelet near palm, +2 fingers up, +4 fingers up toward shoulder (pressed with OTHER hand's thumb)
 */
enum class JaapHandSide(val labelEn: String, val labelHi: String) {
  LEFT("Left Hand", "बायाँ हाथ"),
  RIGHT("Right Hand", "दायाँ हाथ"),
}

enum class JaapPointGroup(val color: Color, val instructionEn: String, val instructionHi: String) {
  FINGERS_12(
    color = Color(0xFF0288D1),
    instructionEn = "Press with SAME hand's thumb",
    instructionHi = "उसी हाथ के अँगूठे से दबाएँ",
  ),
  THUMB_3(
    color = Color(0xFFEF6C00),
    instructionEn = "Press with OTHER hand's thumb",
    instructionHi = "दूसरे हाथ के अँगूठे से दबाएँ",
  ),
  WRIST_ARM_3(
    color = Color(0xFF1B8A4E),
    instructionEn = "Press with OTHER hand's thumb",
    instructionHi = "दूसरे हाथ के अँगूठे से दबाएँ",
  ),
}

data class JaapStepInfo(
  val chantNumber: Int, // 1..108
  val cycleNumber: Int, // 1..3
  val hand: JaapHandSide,
  val partOnHand: Int,  // 1..18
  val partNameEn: String,
  val partNameHi: String,
  val group: JaapPointGroup,
)

object Unique108JaapEngine {
  const val PARTS_PER_HAND = 18
  const val PARTS_BOTH_HANDS = 36
  const val CYCLES = 3
  const val TOTAL_CHANTS = 108

  private val PART_NAMES = listOf(
    "Index Base" to "तर्जनी निचला भाग",
    "Index Middle" to "तर्जनी मध्य भाग",
    "Index Tip" to "तर्जनी ऊपरी भाग",
    "Middle Base" to "मध्यमा निचला भाग",
    "Middle Middle" to "मध्यमा मध्य भाग",
    "Middle Tip" to "मध्यमा ऊपरी भाग",
    "Ring Base" to "अनामिका निचला भाग",
    "Ring Middle" to "अनामिका मध्य भाग",
    "Ring Tip" to "अनामिका ऊपरी भाग",
    "Little Base" to "कनिष्ठा निचला भाग",
    "Little Middle" to "कनिष्ठा मध्य भाग",
    "Little Tip" to "कनिष्ठा ऊपरी भाग",
    "Thumb Base" to "अँगूठा निचला भाग",
    "Thumb Middle" to "अँगूठा मध्य भाग",
    "Thumb Tip" to "अँगूठा ऊपरी भाग",
    "1st Bracelet (Wrist)" to "पहली कलाई रेखा (मणिबंध)",
    "+2 Fingers Up (Arm)" to "कंधे की ओर 2 उँगली ऊपर",
    "+4 Fingers Up (Arm)" to "और 2 उँगली ऊपर (कंधे की ओर)",
  )

  fun stepForChant(chantNumber: Int): JaapStepInfo {
    val safe = chantNumber.coerceIn(1, TOTAL_CHANTS)
    val zero = safe - 1
    val cycle = (zero / PARTS_BOTH_HANDS) + 1
    val inCycle = zero % PARTS_BOTH_HANDS
    val hand = if (inCycle < PARTS_PER_HAND) JaapHandSide.LEFT else JaapHandSide.RIGHT
    val part = (inCycle % PARTS_PER_HAND) + 1
    val (nameEn, nameHi) = PART_NAMES[part - 1]
    val group = when (part) {
      in 1..12 -> JaapPointGroup.FINGERS_12
      in 13..15 -> JaapPointGroup.THUMB_3
      else -> JaapPointGroup.WRIST_ARM_3
    }
    return JaapStepInfo(
      chantNumber = safe,
      cycleNumber = cycle,
      hand = hand,
      partOnHand = part,
      partNameEn = nameEn,
      partNameHi = nameHi,
      group = group,
    )
  }
}

private val GoldAccent = Color(0xFFFFD54F)
private val StageBg = Color(0xFF0C1226)
private val CardBg = Color(0xFF162040)

@Composable
fun Unique108JaapTutorialDialog(
  onDismiss: () -> Unit,
  onOpenGuidedJaap: (() -> Unit)? = null,
  showKarmaJaapButton: Boolean = true,
  onOpenKarmaJaap: (() -> Unit)? = null,
  onSaveChantRecord: ((Int) -> Unit)? = null,
) {
  var currentChant by remember { mutableIntStateOf(1) }
  var isPlaying by remember { mutableStateOf(true) }
  var speedMs by remember { mutableIntStateOf(1100) } // Slow=1700, Normal=1100, Fast=650
  var zoomActiveHand by remember { mutableStateOf(false) }
  var recordSavedOnce by remember { mutableStateOf(false) }
  var showKarmaJaapDialog by remember { mutableStateOf(false) }

  val step = remember(currentChant) { Unique108JaapEngine.stepForChant(currentChant) }

  LaunchedEffect(isPlaying, speedMs) {
    if (!isPlaying) return@LaunchedEffect
    while (isPlaying) {
      delay(speedMs.toLong())
      currentChant = if (currentChant >= Unique108JaapEngine.TOTAL_CHANTS) 1 else currentChant + 1
    }
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = StageBg,
      border = BorderStroke(1.8.dp, GoldAccent),
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 10.dp, vertical = 14.dp)
        .testTag("unique_108_jaap_tutorial_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        // Header
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(Icons.Default.SelfImprovement, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(22.dp))
            Column {
              Text(
                text = "Unique 108-Chant Hand Jaap",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = Color.White,
              )
              Text(
                text = "18 parts/hand × 2 = 36 × 3 cycles = 108 chants",
                style = MaterialTheme.typography.labelSmall,
                color = GoldAccent,
              )
            }
          }
          IconButton(
            onClick = onDismiss,
            modifier = Modifier.testTag("jaap_tutorial_close_button"),
          ) {
            Icon(Icons.Default.Close, contentDescription = "Close Jaap tutorial", tint = Color(0xFFB0BEC5))
          }
        }

        // Gurbani sacred quote box
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = Color(0xFF4A148C).copy(alpha = 0.65f),
          border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.75f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Text(
              text = "ਨਾਨਕ ਦੁਖੀਆ ਸਭੁ ਸੰਸਾਰੁ ॥ ਸੋ ਸੁਖੀਆ ਜਿਸੁ ਨਾਮੁ ਅਧਾਰੁ ॥",
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
              color = GoldAccent,
              textAlign = TextAlign.Center,
            )
            Text(
              text = "Nanak Dukhiya Sabh Sansaar, So Sukhiya Jis Naam Aadhaar",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
              color = Color.White,
              textAlign = TextAlign.Center,
            )
          }
        }

        // Progress + Cycle pill
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Chant $currentChant / 108",
              fontFamily = JetBrainsMonoFamily,
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
              color = Color(0xFF69F0AE),
              modifier = Modifier.testTag("jaap_tutorial_chant_counter"),
            )
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = GoldAccent.copy(alpha = 0.2f),
              border = BorderStroke(1.dp, GoldAccent),
            ) {
              Text(
                text = "Cycle ${step.cycleNumber} / 3",
                fontFamily = JetBrainsMonoFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = GoldAccent,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              )
            }
          }
          LinearProgressIndicator(
            progress = { currentChant / 108f },
            color = Color(0xFF69F0AE),
            trackColor = Color.White.copy(alpha = 0.16f),
            modifier = Modifier
              .fillMaxWidth()
              .height(7.dp)
              .clip(RoundedCornerShape(4.dp)),
          )
        }

        // Interactive Natural Both-Hands (or Zoomed Active Hand) + Wrist/Forearm 18+18=36 Points Diagram
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = CardBg,
          border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.5f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            // View mode switch: Both Natural Hands vs Active Natural Hand Zoom
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              FilterChip(
                selected = !zoomActiveHand,
                onClick = { zoomActiveHand = false },
                label = { Text("Both Natural Hands", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = GoldAccent,
                  selectedLabelColor = StageBg,
                  containerColor = StageBg,
                  labelColor = Color.White,
                ),
                modifier = Modifier
                  .heightIn(min = 48.dp)
                  .testTag("jaap_hands_both_chip"),
              )
              FilterChip(
                selected = zoomActiveHand,
                onClick = { zoomActiveHand = true },
                label = { Text("Zoom Active Hand", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = Color(0xFF00E676),
                  selectedLabelColor = StageBg,
                  containerColor = StageBg,
                  labelColor = Color.White,
                ),
                modifier = Modifier
                  .heightIn(min = 48.dp)
                  .testTag("jaap_hands_zoom_chip"),
              )
            }

            if (zoomActiveHand) {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("jaap_hands_18_points_canvas"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Text(
                  text = if (step.hand == JaapHandSide.LEFT) {
                    "NATURAL LEFT HAND (Parts 1–18)"
                  } else {
                    "NATURAL RIGHT HAND (Parts 19–36)"
                  },
                  fontSize = 11.sp,
                  fontWeight = FontWeight.ExtraBold,
                  color = GoldAccent,
                )
                NaturalPalm18PointsOverlay(
                  isLeftHand = step.hand == JaapHandSide.LEFT,
                  activePart = step.partOnHand,
                  labelOffset = if (step.hand == JaapHandSide.LEFT) 0 else 18,
                  isZoomed = true,
                  modifier = Modifier
                    .fillMaxWidth(0.76f)
                    .aspectRatio(NATURAL_HAND_ASPECT),
                )
              }
            } else {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("jaap_hands_18_points_canvas"),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(
                  modifier = Modifier.weight(1f),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Text(
                    text = "LEFT HAND (1–18)",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (step.hand == JaapHandSide.LEFT) GoldAccent else Color(0xFF90A4AE),
                  )
                  NaturalPalm18PointsOverlay(
                    isLeftHand = true,
                    activePart = if (step.hand == JaapHandSide.LEFT) step.partOnHand else -1,
                    labelOffset = 0,
                    isZoomed = false,
                    modifier = Modifier
                      .fillMaxWidth()
                      .aspectRatio(NATURAL_HAND_ASPECT),
                  )
                }
                Column(
                  modifier = Modifier.weight(1f),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Text(
                    text = "RIGHT HAND (19–36)",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (step.hand == JaapHandSide.RIGHT) GoldAccent else Color(0xFF90A4AE),
                  )
                  NaturalPalm18PointsOverlay(
                    isLeftHand = false,
                    activePart = if (step.hand == JaapHandSide.RIGHT) step.partOnHand else -1,
                    labelOffset = 18,
                    isZoomed = false,
                    modifier = Modifier
                      .fillMaxWidth()
                      .aspectRatio(NATURAL_HAND_ASPECT),
                  )
                }
              }
            }

            // Legend row
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            ) {
              LegendChip("1–12 Fingers (Same Thumb)", JaapPointGroup.FINGERS_12.color)
              LegendChip("13–15 Thumb (Other)", JaapPointGroup.THUMB_3.color)
              LegendChip("16–18 Wrist/Arm (Other)", JaapPointGroup.WRIST_ARM_3.color)
            }
          }
        }

        // Live Step Instruction Box
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = step.group.color.copy(alpha = 0.24f),
          border = BorderStroke(1.5.dp, step.group.color),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("jaap_tutorial_step_box"),
        ) {
          Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = "${step.hand.labelEn} · Part #${step.partOnHand} — ${step.partNameEn}",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
              color = GoldAccent,
            )
            Text(
              text = "${step.hand.labelHi} · भाग #${step.partOnHand} — ${step.partNameHi}",
              style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
              color = Color.White,
            )
            Text(
              text = "👉 ${step.group.instructionEn}  |  ${step.group.instructionHi}",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
              color = Color(0xFF69F0AE),
            )
          }
        }

        // Speed chips
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        ) {
          listOf("Slow" to 1700, "Normal" to 1100, "Fast" to 650).forEach { (label, ms) ->
            FilterChip(
              selected = speedMs == ms,
              onClick = { speedMs = ms },
              label = { Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = GoldAccent,
                selectedLabelColor = StageBg,
                containerColor = CardBg,
                labelColor = Color.White,
              ),
              modifier = Modifier.heightIn(min = 48.dp),
            )
          }
        }

        // Controls row
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          IconButton(
            onClick = {
              isPlaying = false
              currentChant = if (currentChant <= 1) 108 else currentChant - 1
            },
            modifier = Modifier.testTag("jaap_tutorial_prev_button"),
          ) {
            Icon(Icons.Default.SkipPrevious, contentDescription = "Previous step", tint = Color.White)
          }

          Button(
            onClick = { isPlaying = !isPlaying },
            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = StageBg),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            modifier = Modifier
              .heightIn(min = 48.dp)
              .testTag("jaap_tutorial_play_pause_button"),
          ) {
            Icon(if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(if (isPlaying) "Pause" else "Play", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
          }

          OutlinedButton(
            onClick = {
              isPlaying = false
              currentChant = if (currentChant >= 108) 1 else currentChant + 1
            },
            border = BorderStroke(1.2.dp, Color(0xFF69F0AE)),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
            modifier = Modifier
              .heightIn(min = 48.dp)
              .testTag("jaap_tutorial_tap_plus_one_button"),
          ) {
            Icon(Icons.Default.TouchApp, contentDescription = null, tint = Color(0xFF69F0AE), modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(3.dp))
            Text("+1", color = Color(0xFF69F0AE), fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
          }

          IconButton(
            onClick = {
              isPlaying = false
              currentChant = if (currentChant >= 108) 1 else currentChant + 1
            },
            modifier = Modifier.testTag("jaap_tutorial_next_button"),
          ) {
            Icon(Icons.Default.SkipNext, contentDescription = "Next step", tint = Color.White)
          }

          IconButton(
            onClick = {
              currentChant = 1
              isPlaying = true
            },
            modifier = Modifier.testTag("jaap_tutorial_reset_button"),
          ) {
            Icon(Icons.Default.Refresh, contentDescription = "Reset 108 counter", tint = GoldAccent)
          }
        }

        // Cross-links connecting 108 Hand-Count Tutorial <-> Save Record <-> Karma Jaap (4-Step) <-> Guided Jaap Video (with Audio)
        if (onSaveChantRecord != null || onOpenGuidedJaap != null || showKarmaJaapButton) {
          Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            if (onSaveChantRecord != null) {
              Button(
                onClick = {
                  onSaveChantRecord(currentChant)
                  recordSavedOnce = true
                },
                colors = ButtonDefaults.buttonColors(
                  containerColor = if (recordSavedOnce) Color(0xFF2E7D32) else Color(0xFF0288D1),
                  contentColor = Color.White,
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .heightIn(min = 48.dp)
                  .testTag("jaap_tutorial_save_record_button"),
              ) {
                Icon(Icons.Default.BookmarkAdded, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = if (recordSavedOnce) {
                    "Saved $currentChant Chants to Jaap Records ✓"
                  } else {
                    "Save This $currentChant-Chant Session in Jaap Records"
                  },
                  style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                )
              }
            }
            if (onOpenGuidedJaap != null) {
              Button(
                onClick = {
                  onDismiss()
                  onOpenGuidedJaap()
                },
                colors = ButtonDefaults.buttonColors(
                  containerColor = Color(0xFF1B8A4E),
                  contentColor = Color.White,
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .heightIn(min = 48.dp)
                  .testTag("jaap_tutorial_open_guided_button"),
              ) {
                Icon(Icons.Default.Videocam, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "Start Guided Jaap Video (Audio ON)",
                  style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                )
              }
            }

            if (showKarmaJaapButton) {
              OutlinedButton(
                onClick = {
                  if (onOpenKarmaJaap != null) {
                    onDismiss()
                    onOpenKarmaJaap()
                  } else {
                    showKarmaJaapDialog = true
                  }
                },
                border = BorderStroke(1.3.dp, GoldAccent),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .heightIn(min = 48.dp)
                  .testTag("jaap_tutorial_open_karma_button"),
              ) {
                Icon(Icons.Default.SelfImprovement, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "Karma Jaap (4-Step Animation)",
                  color = GoldAccent,
                  style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                )
              }
            }
          }
        }
      }
    }
  }

  if (showKarmaJaapDialog) {
    Dialog(
      onDismissRequest = { showKarmaJaapDialog = false },
      properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = StageBg,
        border = BorderStroke(1.6.dp, GoldAccent),
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 16.dp)
          .testTag("karma_jaap_connected_dialog"),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = "Karma Jaap Tutorial",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
              color = GoldAccent,
            )
            IconButton(
              onClick = { showKarmaJaapDialog = false },
              modifier = Modifier.testTag("karma_jaap_dialog_close_button"),
            ) {
              Icon(Icons.Default.Close, contentDescription = "Close Karma Jaap tutorial", tint = Color.White)
            }
          }
          KarmaJaapFourStepAnimationCard(
            showOpen108Button = false,
          )
          Button(
            onClick = { showKarmaJaapDialog = false },
            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = StageBg),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 48.dp)
              .testTag("karma_jaap_back_to_108_button"),
          ) {
            Text(
              text = "Back to 108 Hand-Count Tutorial",
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun LegendChip(text: String, color: Color) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(3.dp),
  ) {
    Box(
      modifier = Modifier
        .size(9.dp)
        .clip(RoundedCornerShape(3.dp))
        .background(color),
    )
    Text(text = text, fontSize = 8.5.sp, color = Color(0xFFE0E6F8))
  }
}

private const val NATURAL_HAND_ASPECT = 896f / 1200f

/**
 * Exact normalized (0..1) coordinates on the natural Left Hand palm photo (`img_natural_palm_jaap.jpg`, 896x1200).
 * For the Right Hand (horizontally mirrored `scaleX = -1f`), x becomes `(1f - x)`.
 */
private val LEFT_NATURAL_HAND_POINTS: List<Pair<Float, Float>> = listOf(
  // Index finger (1=Base, 2=Middle, 3=Tip)
  0.585f to 0.325f,
  0.590f to 0.245f,
  0.596f to 0.162f,
  // Middle finger (4=Base, 5=Middle, 6=Tip)
  0.493f to 0.305f,
  0.490f to 0.218f,
  0.486f to 0.132f,
  // Ring finger (7=Base, 8=Middle, 9=Tip)
  0.402f to 0.330f,
  0.396f to 0.252f,
  0.392f to 0.175f,
  // Little finger (10=Base, 11=Middle, 12=Tip)
  0.315f to 0.395f,
  0.298f to 0.335f,
  0.285f to 0.270f,
  // Thumb (13=Base, 14=Middle, 15=Tip)
  0.708f to 0.542f,
  0.752f to 0.478f,
  0.816f to 0.415f,
  // Wrist & Forearm toward shoulder (16=1st Bracelet, 17=+2 fingers up, 18=+4 fingers up)
  0.496f to 0.722f,
  0.502f to 0.822f,
  0.508f to 0.922f,
)

@Composable
private fun NaturalPalm18PointsOverlay(
  isLeftHand: Boolean,
  activePart: Int,
  labelOffset: Int,
  isZoomed: Boolean,
  modifier: Modifier = Modifier,
) {
  val previewPainter = if (LocalInspectionMode.current) {
    painterResource(R.drawable.img_natural_palm_jaap)
  } else {
    null
  }
  Box(
    modifier = modifier
      .clip(RoundedCornerShape(14.dp))
      .background(StageBg),
  ) {
    AsyncImage(
      model = R.drawable.img_natural_palm_jaap,
      contentDescription = if (isLeftHand) {
        "Natural open left hand palm with 18 Jaap touch points"
      } else {
        "Natural open right hand palm with 18 Jaap touch points"
      },
      placeholder = previewPainter,
      error = previewPainter,
      contentScale = ContentScale.Fit,
      modifier = Modifier
        .fillMaxSize()
        .graphicsLayer {
          scaleX = if (isLeftHand) 1f else -1f
        },
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
      drawNaturalHand18Markers(
        isLeftHand = isLeftHand,
        activePart = activePart,
        labelOffset = labelOffset,
        isZoomed = isZoomed,
      )
    }
  }
}

private fun DrawScope.drawNaturalHand18Markers(
  isLeftHand: Boolean,
  activePart: Int,
  labelOffset: Int,
  isZoomed: Boolean,
) {
  val baseRadius = (size.width * (if (isZoomed) 0.044f else 0.056f)).coerceAtLeast(8f)
  val txtPaint = android.graphics.Paint().apply {
    isAntiAlias = true
    textAlign = android.graphics.Paint.Align.CENTER
    textSize = baseRadius * 1.15f
    isFakeBoldText = true
  }
  val wristLblPaint = android.graphics.Paint().apply {
    isAntiAlias = true
    textSize = baseRadius * 0.92f
    isFakeBoldText = true
    color = android.graphics.Color.rgb(255, 224, 130)
    textAlign = if (isLeftHand) android.graphics.Paint.Align.RIGHT else android.graphics.Paint.Align.LEFT
  }
  val wristLabels = listOf("Wrist", "+2f", "+4f")

  // Faint bracelet guide lines across the natural wrist and forearm
  for (w in 0..2) {
    val (rawX, rawY) = LEFT_NATURAL_HAND_POINTS[15 + w]
    val cx = (if (isLeftHand) rawX else 1f - rawX) * size.width
    val cy = rawY * size.height
    val halfSpan = size.width * 0.14f
    drawLine(
      color = JaapPointGroup.WRIST_ARM_3.color.copy(alpha = 0.78f),
      start = Offset(cx - halfSpan, cy),
      end = Offset(cx + halfSpan, cy),
      strokeWidth = if (isZoomed) 3.5f else 2.2f,
    )
    val labelX = if (isLeftHand) cx - halfSpan - 6f else cx + halfSpan + 6f
    drawContext.canvas.nativeCanvas.drawText(wristLabels[w], labelX, cy + baseRadius * 0.34f, wristLblPaint)
  }

  // Draw all 18 points accurately placed on the natural hand photo
  LEFT_NATURAL_HAND_POINTS.forEachIndexed { idx, (rawX, rawY) ->
    val partNum = idx + 1
    val px = (if (isLeftHand) rawX else 1f - rawX) * size.width
    val py = rawY * size.height
    val isActive = partNum == activePart
    val groupColor = when (partNum) {
      in 1..12 -> JaapPointGroup.FINGERS_12.color
      in 13..15 -> JaapPointGroup.THUMB_3.color
      else -> JaapPointGroup.WRIST_ARM_3.color
    }

    if (isActive) {
      // Glowing double halo to clearly show exact spot to press with thumb
      drawCircle(
        color = Color(0xFF00E676).copy(alpha = 0.35f),
        radius = baseRadius * 2.0f,
        center = Offset(px, py),
      )
      drawCircle(
        color = GoldAccent,
        radius = baseRadius * 1.38f,
        center = Offset(px, py),
        style = Stroke(width = if (isZoomed) 4.2f else 3f),
      )
    }

    drawCircle(
      color = if (isActive) Color(0xFF00E676) else groupColor.copy(alpha = 0.88f),
      radius = if (isActive) baseRadius * 1.15f else baseRadius,
      center = Offset(px, py),
    )
    drawCircle(
      color = Color.White.copy(alpha = if (isActive) 0.95f else 0.72f),
      radius = if (isActive) baseRadius * 1.15f else baseRadius,
      center = Offset(px, py),
      style = Stroke(width = if (isActive) 2.2f else 1.2f),
    )

    txtPaint.color = if (isActive) android.graphics.Color.BLACK else android.graphics.Color.WHITE
    val displayNumber = if (isZoomed) partNum + labelOffset else partNum
    drawContext.canvas.nativeCanvas.drawText(
      displayNumber.toString(),
      px,
      py + txtPaint.textSize * 0.36f,
      txtPaint,
    )
  }
}
