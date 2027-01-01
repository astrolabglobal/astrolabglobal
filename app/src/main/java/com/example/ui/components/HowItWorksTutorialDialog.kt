package com.example.ui.components

import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.astrology.SOLUTION_PACKAGES
import com.example.ui.theme.CelestialOutline
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val TICK_MS = 80L
private const val POST_SPEECH_PAUSE_MS = 600L

private fun buildSceneSpeechText(scene: TutorialSceneCopy): String = buildString {
  append(scene.title)
  append(". ")
  append(scene.subtitle)
  scene.bullets.forEach { bullet ->
    append(". ")
    append(bullet)
  }
  if (scene.footer.isNotBlank()) {
    append(". ")
    append(scene.footer)
  }
}

private fun estimateNarrationDurationMs(scene: TutorialSceneCopy): Long {
  val words = buildSceneSpeechText(scene)
    .trim()
    .split(Regex("\\s+"))
    .count { it.isNotBlank() }
  return (words * 460L).coerceIn(10_000L, 26_000L)
}

private val TutGreen = Color(0xFF1B8A4E)
private val TutGreenBright = Color(0xFF4CAF50)
private val TutRed = Color(0xFFC62828)
private val TutRedBright = Color(0xFFFF5252)
private val TutGold = Color(0xFFFFD54F)
private val TutAmber = Color(0xFFFFB300)
private val TutCyan = Color(0xFF4DD0E1)

private data class OrbitBody(
  val code: String,
  val color: Color,
  val radiusFraction: Float,
  val turnsPerScene: Float,
  val startDeg: Float,
)

private val ORBIT_BODIES = listOf(
  OrbitBody("Lg", Color(0xFFFFFFFF), 0.90f, 1.00f, 0f),
  OrbitBody("Mo", Color(0xFFE0F7FA), 0.80f, 0.72f, 38f),
  OrbitBody("Su", Color(0xFFFFB300), 0.71f, 0.38f, 95f),
  OrbitBody("Me", Color(0xFF81C784), 0.63f, 0.56f, 140f),
  OrbitBody("Ve", Color(0xFFF48FB1), 0.56f, 0.48f, 200f),
  OrbitBody("Ma", Color(0xFFFF7043), 0.49f, 0.32f, 255f),
  OrbitBody("Ju", Color(0xFFFFEE58), 0.42f, 0.20f, 305f),
  OrbitBody("Sa", Color(0xFF90CAF9), 0.35f, 0.14f, 165f),
  OrbitBody("Ra", Color(0xFFB39DDB), 0.28f, -0.18f, 60f),
  OrbitBody("Ke", Color(0xFFBCAAA4), 0.28f, -0.18f, 240f),
)

@Composable
fun HowItWorksTutorialDialog(
  onDismiss: () -> Unit,
  onChoosePackage: (() -> Unit)? = null,
) {
  val context = LocalContext.current
  val isPreview = LocalInspectionMode.current
  var selectedLanguage by remember { mutableStateOf(HowItWorksTutorialContent.DEFAULT_LANGUAGE) }
  var currentScene by remember { mutableIntStateOf(0) }
  var sceneProgress by remember { mutableFloatStateOf(0f) }
  var isPlaying by remember { mutableStateOf(false) }
  var isVoiceEnabled by remember { mutableStateOf(true) }

  val pack = remember(selectedLanguage) { HowItWorksTutorialContent.packFor(selectedLanguage) }
  val scene = pack.scenes[currentScene]
  val speechText = remember(scene) { buildSceneSpeechText(scene) }
  val estimatedDurationMs = remember(scene) { estimateNarrationDurationMs(scene) }
  val mainHandler = remember { Handler(Looper.getMainLooper()) }

  // Optional on-device TextToSpeech voiceover synced with scene transitions
  var ttsReady by remember { mutableStateOf(false) }
  var speechNonce by remember { mutableIntStateOf(0) }
  var activeUtteranceId by remember { mutableStateOf<String?>(null) }
  var completedUtteranceId by remember { mutableStateOf<String?>(null) }
  val ttsRef = remember { mutableStateOf<TextToSpeech?>(null) }

  DisposableEffect(isPreview) {
    if (!isPreview) {
      val engine = runCatching {
        TextToSpeech(context) { status ->
          mainHandler.post {
            ttsReady = (status == TextToSpeech.SUCCESS)
          }
        }
      }.getOrNull()
      engine?.setOnUtteranceProgressListener(
        object : UtteranceProgressListener() {
          override fun onStart(utteranceId: String?) = Unit

          override fun onDone(utteranceId: String?) {
            mainHandler.post {
              if (utteranceId != null) {
                completedUtteranceId = utteranceId
              }
            }
          }

          @Deprecated("Deprecated in Java")
          override fun onError(utteranceId: String?) {
            mainHandler.post {
              if (utteranceId != null) {
                completedUtteranceId = utteranceId
              }
            }
          }

          override fun onError(utteranceId: String?, errorCode: Int) {
            mainHandler.post {
              if (utteranceId != null) {
                completedUtteranceId = utteranceId
              }
            }
          }
        },
      )
      ttsRef.value = engine
    }
    onDispose {
      runCatching {
        ttsRef.value?.stop()
        ttsRef.value?.shutdown()
      }
      ttsRef.value = null
    }
  }

  // Trigger voiceover strictly aligned to the active scene and language
  LaunchedEffect(isVoiceEnabled, currentScene, selectedLanguage, isPlaying, ttsReady, speechNonce) {
    val tts = ttsRef.value
    if (tts == null || !isVoiceEnabled || !isPlaying || !ttsReady) {
      activeUtteranceId = null
      runCatching { tts?.stop() }
      return@LaunchedEffect
    }
    val uid = "tutorial_s${currentScene}_${selectedLanguage.code}_$speechNonce"
    completedUtteranceId = null
    activeUtteranceId = uid
    runCatching {
      tts.language = selectedLanguage.locale
      tts.speak(speechText, TextToSpeech.QUEUE_FLUSH, null, uid)
    }.onFailure {
      completedUtteranceId = uid
    }
  }

  // Scene progress & auto-advance loop locked to narration audio (or word-calibrated timer when muted)
  LaunchedEffect(isPlaying, currentScene, selectedLanguage, isVoiceEnabled, ttsReady, estimatedDurationMs) {
    if (!isPlaying) return@LaunchedEffect
    sceneProgress = 0f
    var elapsedMs = 0L
    val expectedUid = "tutorial_s${currentScene}_${selectedLanguage.code}_$speechNonce"
    val maxWaitMs = estimatedDurationMs + 12_000L

    while (isPlaying) {
      delay(TICK_MS)
      elapsedMs += TICK_MS

      val awaitingSpeech = isVoiceEnabled && ttsReady && ttsRef.value != null
      if (awaitingSpeech) {
        val speechFinished = completedUtteranceId == expectedUid && activeUtteranceId == expectedUid
        if (speechFinished) {
          sceneProgress = 1f
          delay(POST_SPEECH_PAUSE_MS)
          if (!isPlaying) break
          if (currentScene < HowItWorksTutorialContent.SCENE_COUNT - 1) {
            currentScene += 1
            speechNonce += 1
            sceneProgress = 0f
          } else {
            isPlaying = false
          }
          break
        }
        // Keep progress smooth up to 0.95 while narration is still speaking so audio never cuts off mid-sentence
        sceneProgress = (elapsedMs.toFloat() / estimatedDurationMs.toFloat()).coerceIn(0f, 0.95f)
        if (elapsedMs >= maxWaitMs) {
          sceneProgress = 1f
          if (currentScene < HowItWorksTutorialContent.SCENE_COUNT - 1) {
            currentScene += 1
            speechNonce += 1
            sceneProgress = 0f
          } else {
            isPlaying = false
          }
          break
        }
      } else {
        val next = (elapsedMs.toFloat() / estimatedDurationMs.toFloat()).coerceIn(0f, 1f)
        sceneProgress = next
        if (next >= 1f) {
          if (currentScene < HowItWorksTutorialContent.SCENE_COUNT - 1) {
            currentScene += 1
            speechNonce += 1
            sceneProgress = 0f
          } else {
            isPlaying = false
          }
          break
        }
      }
    }
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = ObsidianNight,
      border = BorderStroke(1.8.dp, ChampagneGold.copy(alpha = 0.88f)),
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 10.dp, vertical = 14.dp)
        .testTag("how_it_works_video_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        // Header row
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = TutGold, modifier = Modifier.size(18.dp))
              Text(
                text = pack.dialogTitle,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = StarlightIvory,
              )
            }
            Text(
              text = scene.badge,
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = ChampagneGold,
            )
          }
          IconButton(
            onClick = {
              runCatching { ttsRef.value?.stop() }
              onDismiss()
            },
            modifier = Modifier.testTag("tutorial_close_button"),
          ) {
            Icon(Icons.Default.Close, contentDescription = "Close tutorial video", tint = StarlightMuted)
          }
        }

        // Language selector bar (default Hindi)
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          TutorialLanguage.entries.forEach { lang ->
            val selected = lang == selectedLanguage
            FilterChip(
              selected = selected,
              onClick = {
                selectedLanguage = lang
                sceneProgress = 0f
                completedUtteranceId = null
                speechNonce += 1
              },
              label = {
                Text(
                  text = lang.nativeLabel,
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium),
                )
              },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = ChampagneGold,
                selectedLabelColor = ObsidianNight,
                containerColor = MidnightSurface,
                labelColor = StarlightIvory,
              ),
              modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("tutorial_lang_chip_${lang.code}"),
            )
          }
        }

        // 5-segment video timeline bar (tappable)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          repeat(HowItWorksTutorialContent.SCENE_COUNT) { idx ->
            val fill = when {
              idx < currentScene -> 1f
              idx == currentScene -> sceneProgress.coerceIn(0f, 1f)
              else -> 0f
            }
            Box(
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .clickable {
                  currentScene = idx
                  sceneProgress = 0f
                  completedUtteranceId = null
                  speechNonce += 1
                  isPlaying = true
                }
                .testTag("tutorial_scene_tab_$idx"),
              contentAlignment = Alignment.Center,
            ) {
              LinearProgressIndicator(
                progress = { fill },
                color = if (idx == currentScene) TutGold else ChampagneGold.copy(alpha = 0.78f),
                trackColor = CelestialOutline.copy(alpha = 0.35f),
                modifier = Modifier
                  .fillMaxWidth()
                  .height(6.dp)
                  .clip(RoundedCornerShape(3.dp)),
              )
            }
          }
        }

        // Animated Stage Frame with Center Blinking Play & Top-Right Stop/Play controls
        val playBlinkTransition = rememberInfiniteTransition(label = "tutorial_center_play_blink")
        val playBlinkScale by playBlinkTransition.animateFloat(
          initialValue = 1f,
          targetValue = 1.12f,
          animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 520),
            repeatMode = RepeatMode.Reverse,
          ),
          label = "tutorial_play_blink_scale",
        )
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = Color(0xFF0A0F24),
          border = BorderStroke(1.4.dp, ChampagneGold.copy(alpha = 0.65f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Box(modifier = Modifier.fillMaxWidth()) {
            AnimatedContent(
              targetState = currentScene,
              transitionSpec = {
                (fadeIn(tween(320)) + scaleIn(initialScale = 0.96f, animationSpec = tween(320))) togetherWith
                  fadeOut(tween(220))
              },
              label = "tutorial_scene_transition",
            ) { targetIdx ->
              when (targetIdx) {
                0 -> Scene1Zodiac108Canvas(progress = sceneProgress)
                1 -> Scene2ScientificTimingAndLandlord(pack = pack, progress = sceneProgress)
                2 -> Scene3AstrolabHeroEntry(progress = sceneProgress)
                3 -> Scene4GodSatelliteSignal(progress = sceneProgress)
                else -> Scene5RecommendedPlans(
                  selectedLanguage = selectedLanguage,
                  progress = sceneProgress,
                )
              }
            }
            if (!isPlaying) {
              Surface(
                onClick = { isPlaying = true },
                shape = CircleShape,
                color = TutGold,
                border = BorderStroke(3.dp, Color(0xFFFFF8E1)),
                shadowElevation = 10.dp,
                modifier = Modifier
                  .align(Alignment.Center)
                  .size(72.dp)
                  .graphicsLayer {
                    scaleX = playBlinkScale
                    scaleY = playBlinkScale
                  }
                  .testTag("tutorial_center_play_btn"),
              ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                  Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Play video",
                    tint = Color(0xFF1F1206),
                    modifier = Modifier.size(40.dp),
                  )
                }
              }
            }
            Surface(
              onClick = { isPlaying = !isPlaying },
              shape = CircleShape,
              color = if (isPlaying) Color(0xFFC62828) else Color(0xFF047857),
              border = BorderStroke(1.5.dp, Color(0xFFFFF3C4)),
              shadowElevation = 6.dp,
              modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp)
                .heightIn(min = 48.dp)
                .testTag("tutorial_top_right_toggle_btn"),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
              ) {
                Icon(
                  imageVector = if (isPlaying) Icons.Default.Stop else Icons.Default.PlayArrow,
                  contentDescription = if (isPlaying) "Stop video" else "Play video",
                  tint = Color.White,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = if (isPlaying) "Stop" else "Play",
                  color = Color.White,
                  style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                )
              }
            }
          }
        }

        // Narration subtitle box
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MidnightSurface,
          border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.45f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = scene.title,
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
              color = TutGold,
            )
            Text(
              text = scene.subtitle,
              style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
              color = StarlightIvory,
            )
            scene.bullets.forEach { b ->
              Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.Top,
              ) {
                Text("✦", color = TutGreenBright, fontSize = 11.sp)
                Text(
                  text = b,
                  style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium, lineHeight = 17.sp),
                  color = Color(0xFFE0E6F8),
                )
              }
            }
            if (scene.footer.isNotBlank()) {
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = TutRed.copy(alpha = 0.18f),
                border = BorderStroke(1.dp, TutGold.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text(
                  text = scene.footer,
                  style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                  color = TutGold,
                  textAlign = TextAlign.Center,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                )
              }
            }
          }
        }

        // Player Controls Row
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          IconButton(
            onClick = {
              currentScene = (currentScene - 1).coerceAtLeast(0)
              sceneProgress = 0f
              completedUtteranceId = null
              speechNonce += 1
              isPlaying = true
            },
            enabled = currentScene > 0,
            modifier = Modifier.testTag("tutorial_prev_button"),
          ) {
            Icon(
              Icons.Default.SkipPrevious,
              contentDescription = pack.prevLabel,
              tint = if (currentScene > 0) StarlightIvory else StarlightMuted.copy(alpha = 0.4f),
            )
          }

          Button(
            onClick = {
              if (!isPlaying && sceneProgress >= 1f && currentScene == HowItWorksTutorialContent.SCENE_COUNT - 1) {
                currentScene = 0
                sceneProgress = 0f
                isPlaying = true
              } else {
                isPlaying = !isPlaying
              }
            },
            colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianNight),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
            modifier = Modifier
              .heightIn(min = 48.dp)
              .testTag("tutorial_play_pause_button"),
          ) {
            Icon(
              imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
              contentDescription = null,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = when {
                isPlaying -> pack.pauseLabel
                sceneProgress >= 1f && currentScene == HowItWorksTutorialContent.SCENE_COUNT - 1 -> pack.replayLabel
                else -> pack.playLabel
              },
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
            )
          }

          IconButton(
            onClick = {
              if (currentScene < HowItWorksTutorialContent.SCENE_COUNT - 1) {
                currentScene += 1
                sceneProgress = 0f
                completedUtteranceId = null
                speechNonce += 1
                isPlaying = true
              }
            },
            enabled = currentScene < HowItWorksTutorialContent.SCENE_COUNT - 1,
            modifier = Modifier.testTag("tutorial_next_button"),
          ) {
            Icon(
              Icons.Default.SkipNext,
              contentDescription = pack.nextLabel,
              tint = if (currentScene < HowItWorksTutorialContent.SCENE_COUNT - 1) StarlightIvory else StarlightMuted.copy(alpha = 0.4f),
            )
          }

          IconButton(
            onClick = {
              currentScene = 0
              sceneProgress = 0f
              completedUtteranceId = null
              speechNonce += 1
              isPlaying = true
            },
            modifier = Modifier.testTag("tutorial_replay_button"),
          ) {
            Icon(Icons.Default.Replay, contentDescription = pack.replayLabel, tint = ChampagneGold)
          }

          IconButton(
            onClick = { isVoiceEnabled = !isVoiceEnabled },
            modifier = Modifier.testTag("tutorial_voice_toggle_button"),
          ) {
            Icon(
              imageVector = if (isVoiceEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
              contentDescription = if (isVoiceEnabled) pack.voiceOnLabel else pack.voiceOffLabel,
              tint = if (isVoiceEnabled) TutGreenBright else StarlightMuted,
            )
          }
        }

        // Direct CTA on Scene 5
        if (currentScene == HowItWorksTutorialContent.SCENE_COUNT - 1) {
          Button(
            onClick = {
              runCatching { ttsRef.value?.stop() }
              onDismiss()
              onChoosePackage?.invoke()
            },
            colors = ButtonDefaults.buttonColors(containerColor = TutGreen, contentColor = Color.White),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 48.dp)
              .testTag("tutorial_choose_package_cta"),
          ) {
            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = pack.ctaButton,
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun Scene1Zodiac108Canvas(progress: Float) {
  val activeStep = ((progress * 108f).toInt() % 108) + 1
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .height(270.dp)
      .testTag("tutorial_scene_0_zodiac_canvas"),
    contentAlignment = Alignment.Center,
  ) {
    Image(
      painter = painterResource(id = R.drawable.img_rashi_chakra_attached),
      contentDescription = "Zodiac 108 Steps",
      contentScale = ContentScale.Crop,
      modifier = Modifier
        .fillMaxSize()
        .alpha(0.22f),
    )
    Canvas(
      modifier = Modifier
        .fillMaxSize()
        .padding(12.dp),
    ) {
      val cx = size.width / 2f
      val cy = size.height / 2f
      val outerR = minOf(size.width, size.height) * 0.46f

      // Glowing outer halo
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(Color(0xFF311B92).copy(alpha = 0.55f), Color.Transparent),
          center = Offset(cx, cy),
          radius = outerR * 1.15f,
        ),
        radius = outerR * 1.15f,
        center = Offset(cx, cy),
      )

      // 108 exact step ticks (every 9th tick marks a Rashi boundary)
      for (i in 0 until 108) {
        val deg = i * (360f / 108f) - 90f
        val rad = deg * (PI / 180.0)
        val isRashi = i % 9 == 0
        val isActive = i == (activeStep - 1)
        val innerR = when {
          isActive -> outerR * 0.78f
          isRashi -> outerR * 0.86f
          else -> outerR * 0.93f
        }
        drawLine(
          color = when {
            isActive -> TutGreenBright
            isRashi -> TutGold
            else -> Color.White.copy(alpha = 0.36f)
          },
          start = Offset(cx + (cos(rad) * innerR).toFloat(), cy + (sin(rad) * innerR).toFloat()),
          end = Offset(cx + (cos(rad) * outerR).toFloat(), cy + (sin(rad) * outerR).toFloat()),
          strokeWidth = if (isActive) 5f else if (isRashi) 2.5f else 1.2f,
          cap = StrokeCap.Round,
        )
      }

      // Concentric zodiac rings
      drawCircle(color = TutGold.copy(alpha = 0.7f), radius = outerR, center = Offset(cx, cy), style = Stroke(width = 2.2f))
      drawCircle(color = Color.White.copy(alpha = 0.16f), radius = outerR * 0.72f, center = Offset(cx, cy), style = Stroke(width = 1f))
      drawCircle(color = Color.White.copy(alpha = 0.16f), radius = outerR * 0.48f, center = Offset(cx, cy), style = Stroke(width = 1f))

      // 9 planets + Lagna orbiting smoothly across 108 steps
      ORBIT_BODIES.forEach { body ->
        val angleDeg = body.startDeg + progress * 360f * body.turnsPerScene - 90f
        val rad = angleDeg * (PI / 180.0)
        val r = outerR * body.radiusFraction
        val px = cx + (cos(rad) * r).toFloat()
        val py = cy + (sin(rad) * r).toFloat()
        drawCircle(color = body.color.copy(alpha = 0.25f), radius = 14f, center = Offset(px, py))
        drawCircle(color = body.color, radius = if (body.code == "Lg") 9f else 7f, center = Offset(px, py))
      }
    }

    // Center badge showing live Step X / 108
    Surface(
      shape = CircleShape,
      color = ObsidianNight.copy(alpha = 0.9f),
      border = BorderStroke(1.5.dp, TutGold),
    ) {
      Column(
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Text("STEP", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = ChampagneGold)
        Text(
          text = "$activeStep / 108",
          fontFamily = JetBrainsMonoFamily,
          fontSize = 15.sp,
          fontWeight = FontWeight.ExtraBold,
          color = TutGreenBright,
        )
        Text("9 Planets + Lagna", fontSize = 8.sp, color = StarlightMuted)
      }
    }
  }
}

@Composable
private fun Scene2ScientificTimingAndLandlord(
  @Suppress("UNUSED_PARAMETER") pack: TutorialLanguagePack,
  progress: Float,
) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 10.dp, vertical = 12.dp)
      .testTag("tutorial_scene_1_timing_card"),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    // Large combined animated Zodiac wheel showing Lagna, Moon, and Sun moving together
    // and leaving red, yellow, and green dots randomly along their orbital paths
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = Color(0xFF0E1630),
      border = BorderStroke(1.3.dp, TutGold.copy(alpha = 0.65f)),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("tutorial_scene_1_zodiac_together"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(276.dp),
          contentAlignment = Alignment.Center,
        ) {
          Image(
            painter = painterResource(id = R.drawable.img_rashi_chakra_attached),
            contentDescription = "Big Zodiac wheel showing Lagna, Moon and Sun moving together",
            contentScale = ContentScale.Fit,
            modifier = Modifier
              .size(268.dp)
              .alpha(0.24f),
          )
          Canvas(
            modifier = Modifier.size(272.dp),
          ) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val outerR = minOf(size.width, size.height) * 0.46f

            // Outer glowing ring + 108-part tick marks (every 9th = Rashi boundary)
            drawCircle(
              color = TutGold.copy(alpha = 0.72f),
              radius = outerR,
              center = Offset(cx, cy),
              style = Stroke(width = 2.6f),
            )
            for (i in 0 until 108) {
              val deg = i * (360f / 108f) - 90f
              val rad = deg * (PI / 180.0)
              val isRashi = i % 9 == 0
              val innerR = if (isRashi) outerR * 0.87f else outerR * 0.94f
              drawLine(
                color = if (isRashi) TutGold else Color.White.copy(alpha = 0.30f),
                start = Offset(cx + (cos(rad) * innerR).toFloat(), cy + (sin(rad) * innerR).toFloat()),
                end = Offset(cx + (cos(rad) * outerR).toFloat(), cy + (sin(rad) * outerR).toFloat()),
                strokeWidth = if (isRashi) 2.4f else 1.1f,
              )
            }

            // Three concentric orbital tracks: Lagna (outermost/fastest), Moon (middle), Sun (inner/slowest)
            data class TrioBody(
              val trackIdx: Int,
              val code: String,
              val color: Color,
              val radiusFrac: Float,
              val speedTurns: Float,
              val startDeg: Float,
              val dotRadius: Float,
            )

            val trio = listOf(
              TrioBody(0, "Lg", TutCyan, 0.84f, 1.85f, 0f, 18f),
              TrioBody(1, "Mo", Color(0xFFB3E5FC), 0.62f, 1.05f, 115f, 17f),
              TrioBody(2, "Su", TutGold, 0.40f, 0.55f, 230f, 18f),
            )

            // Deterministic pseudo-random palette picking Red, Yellow, or Green per path step
            val rygPalette = listOf(
              Color(0xFFFF5252), // Red
              Color(0xFFFFD54F), // Yellow
              Color(0xFF00E676), // Green
            )

            val txtPaint = android.graphics.Paint().apply {
              isAntiAlias = true
              textAlign = android.graphics.Paint.Align.CENTER
              textSize = 24f
              isFakeBoldText = true
              color = android.graphics.Color.rgb(10, 15, 36)
            }

            trio.forEach { b ->
              val r = outerR * b.radiusFrac
              drawCircle(
                color = b.color.copy(alpha = 0.25f),
                radius = r,
                center = Offset(cx, cy),
                style = Stroke(width = 1.8f),
              )

              val traveledDeg = progress.coerceIn(0f, 1f) * 360f * b.speedTurns
              val headDeg = b.startDeg + traveledDeg - 90f

              // Stamp colorful Red / Yellow / Green dots along the path traveled by each body
              val stepDeg = 16f
              val minVisibleTrailDeg = 48f
              val activeSpan = traveledDeg.coerceAtLeast(minVisibleTrailDeg).coerceAtMost(344f)
              val dotCount = (activeSpan / stepDeg).toInt()
              for (k in 1..dotCount) {
                val dotDeg = headDeg - k * stepDeg
                val rad = dotDeg * (PI / 180.0)
                val dx = cx + (cos(rad) * r).toFloat()
                val dy = cy + (sin(rad) * r).toFloat()
                // Stable pseudo-random R/Y/G selection that moves cleanly with each orbital step
                val bucketIndex = ((dotDeg + 720f) / stepDeg).toInt()
                val hash = (b.trackIdx * 73 + bucketIndex * 37 + bucketIndex * bucketIndex * 11) and 0x7FFFFFFF
                val dotColor = rygPalette[hash % 3]
                val fade = (1f - (k.toFloat() / (dotCount + 2f)) * 0.45f).coerceIn(0.45f, 1f)
                drawCircle(
                  color = dotColor.copy(alpha = 0.28f * fade),
                  radius = 10.5f,
                  center = Offset(dx, dy),
                )
                drawCircle(
                  color = dotColor.copy(alpha = fade),
                  radius = 6.2f,
                  center = Offset(dx, dy),
                )
              }

              // Draw the moving celestial body itself with soft outer halo & label
              val rad = headDeg * (PI / 180.0)
              val px = cx + (cos(rad) * r).toFloat()
              val py = cy + (sin(rad) * r).toFloat()
              drawCircle(color = b.color.copy(alpha = 0.34f), radius = b.dotRadius + 9f, center = Offset(px, py))
              drawCircle(color = b.color, radius = b.dotRadius, center = Offset(px, py))
              drawCircle(
                color = Color.White.copy(alpha = 0.85f),
                radius = b.dotRadius,
                center = Offset(px, py),
                style = Stroke(width = 1.6f),
              )
              drawContext.canvas.nativeCanvas.drawText(b.code, px, py + 8.5f, txtPaint)
            }

            // Center 108 badge circle
            drawCircle(color = Color(0xFF141C3A), radius = outerR * 0.19f, center = Offset(cx, cy))
            drawCircle(color = TutGold.copy(alpha = 0.8f), radius = outerR * 0.19f, center = Offset(cx, cy), style = Stroke(width = 2f))
          }
          Text(
            text = "108",
            fontFamily = JetBrainsMonoFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            color = TutGold,
          )
        }

        // Compact legend under the large wheel
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
        ) {
          Text("● Lg (800s=1d)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TutCyan)
          Text("● Mo (400m=1m)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFB3E5FC))
          Text("● Su (80h=1y)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TutGold)
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
        ) {
          Text("● Negative / Red", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFF5252))
          Text("● Mixed / Yellow", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFD54F))
          Text("● Positive / Green", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF00E676))
        }
      }
    }
  }
}

private data class UniqueRemedyBox(
  val titleEn: String,
  val titleHi: String,
  val threshold: Float,
  val tag: String,
)

private val UNIQUE_REMEDY_BOXES = listOf(
  UniqueRemedyBox(
    titleEn = "Strong Adjustment of 9 Planets in 12 Rashis",
    titleHi = "12 राशियों में 9 ग्रहों का मजबूत समायोजन",
    threshold = 0.22f,
    tag = "tutorial_remedy_box_0",
  ),
  UniqueRemedyBox(
    titleEn = "Regular Group Jaap System",
    titleHi = "नियमित सामूहिक जाप प्रणाली",
    threshold = 0.42f,
    tag = "tutorial_remedy_box_1",
  ),
  UniqueRemedyBox(
    titleEn = "Group Havan System with Havan Samagris & Precious Metals",
    titleHi = "हवन सामग्री और बहुमूल्य धातुओं सहित सामूहिक हवन प्रणाली",
    threshold = 0.62f,
    tag = "tutorial_remedy_box_2",
  ),
  UniqueRemedyBox(
    titleEn = "16 Directional Vastu + 32 Types Entry Gates Correction",
    titleHi = "16 दिशात्मक वास्तु + 32 प्रकार के प्रवेश द्वार सुधार",
    threshold = 0.82f,
    tag = "tutorial_remedy_box_3",
  ),
)

@Composable
private fun Scene3AstrolabHeroEntry(progress: Float) {
  var entered by remember { mutableStateOf(false) }
  LaunchedEffect(Unit) {
    entered = true
  }
  val heroScale by animateFloatAsState(
    targetValue = if (entered) 1f else 0.42f,
    animationSpec = spring(dampingRatio = 0.46f, stiffness = Spring.StiffnessLow),
    label = "hero_logo_scale",
  )
  val heroAlpha by animateFloatAsState(
    targetValue = if (entered) 1f else 0f,
    animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
    label = "hero_logo_alpha",
  )
  val healedCount = ((progress * 120f).toInt()).coerceIn(0, 108)
  val spotlightSwing = sin(progress * 2f * PI * 2f).toFloat()

  Box(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 380.dp)
      .background(
        Brush.verticalGradient(
          colors = listOf(Color(0xFF0A0E24), Color(0xFF141132), Color(0xFF091322)),
        ),
      )
      .testTag("tutorial_scene_2_logo_entry"),
    contentAlignment = Alignment.Center,
  ) {
    // Dramatic animated golden stage spotlights, expanding shockwave halo & sparkles
    Canvas(modifier = Modifier.matchParentSize()) {
      val leftBase = size.width * (0.45f + spotlightSwing * 0.08f)
      val rightBase = size.width * (0.55f - spotlightSwing * 0.08f)

      val leftBeam = Path().apply {
        moveTo(0f, 0f)
        lineTo(leftBase + size.width * 0.24f, size.height)
        lineTo(leftBase - size.width * 0.20f, size.height)
        close()
      }
      val rightBeam = Path().apply {
        moveTo(size.width, 0f)
        lineTo(rightBase + size.width * 0.20f, size.height)
        lineTo(rightBase - size.width * 0.24f, size.height)
        close()
      }
      drawPath(
        path = leftBeam,
        brush = Brush.verticalGradient(listOf(TutGold.copy(alpha = 0.28f), Color.Transparent)),
      )
      drawPath(
        path = rightBeam,
        brush = Brush.verticalGradient(listOf(Color(0xFFFF7043).copy(alpha = 0.22f), Color.Transparent)),
      )

      // Hero spotlight halo centered behind Astrolab△E logo
      val logoCenter = Offset(size.width / 2f, 66.dp.toPx())
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(
            TutGold.copy(alpha = 0.34f),
            Color(0xFFFF5252).copy(alpha = 0.14f),
            Color.Transparent,
          ),
          center = logoCenter,
          radius = 128.dp.toPx(),
        ),
        radius = 128.dp.toPx(),
        center = logoCenter,
      )

      // Expanding concentric shockwave rings behind hero logo
      for (ringIdx in 0..1) {
        val waveP = (progress * 3.5f + ringIdx * 0.5f) % 1f
        val ringR = 24.dp.toPx() + waveP * 92.dp.toPx()
        drawCircle(
          color = (if (ringIdx == 0) TutGold else Color(0xFF00E676)).copy(alpha = (1f - waveP) * 0.52f),
          radius = ringR,
          center = logoCenter,
          style = Stroke(width = 2.6f),
        )
      }

      // Subtle twinkling star sparkles across the stage
      for (s in 0..11) {
        val sx = size.width * (((s * 37 + 13) % 94 + 3) / 100f)
        val sy = size.height * (((s * 29 + 7) % 42 + 4) / 100f)
        val twinkle = (0.35f + 0.65f * sin((progress * 6f + s * 0.7f) * PI).toFloat().coerceAtLeast(0f))
        drawCircle(
          color = (if (s % 3 == 0) TutGold else Color.White).copy(alpha = twinkle * 0.75f),
          radius = if (s % 4 == 0) 3.6f else 2.2f,
          center = Offset(sx, sy),
        )
      }
    }

    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 10.dp, vertical = 14.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(9.dp),
    ) {
      // Hero actor-entry Astrolab△E brand mark with scale, alpha & subtle lift
      Box(
        modifier = Modifier
          .padding(top = 4.dp)
          .graphicsLayer {
            val s = heroScale * (0.94f + 0.06f * progress.coerceAtMost(1f))
            scaleX = s
            scaleY = s
            alpha = heroAlpha
            translationY = (1f - heroAlpha) * 28f
          },
      ) {
        AstrolabTriangleBrandMark(
          textColor = Color(0xFFFFF8EE),
          triangleColor = TutRedBright,
          letterInTriangleColor = Color.White,
          sloganColor = TutGold,
          wordFontSize = 30.sp,
          triangleSize = 34.dp,
          letterFontSize = 16.sp,
          sloganFontSize = 12.sp,
        )
      }

      // Restored original 108-Homes Harmonizing Grid (12 × 9 cells sweeping Red -> Gold wave -> Bright Green)
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF0B1328).copy(alpha = 0.88f),
        border = BorderStroke(1.1.dp, TutGold.copy(alpha = 0.55f)),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("tutorial_scene_2_108_grid"),
      ) {
        Column(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
          Text(
            text = "108 Homes Harmonized: $healedCount / 108",
            fontSize = 10.5.sp,
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.ExtraBold,
            color = if (healedCount >= 108) Color(0xFF69F0AE) else TutGreenBright,
          )
          Canvas(
            modifier = Modifier
              .fillMaxWidth()
              .height(54.dp),
          ) {
            val cols = 18
            val rows = 6
            val gapX = 3.5.dp.toPx()
            val gapY = 3.dp.toPx()
            val cellW = (size.width - gapX * (cols - 1)) / cols
            val cellH = (size.height - gapY * (rows - 1)) / rows
            for (r in 0 until rows) {
              for (c in 0 until cols) {
                val idx = r * cols + c
                val cellColor = when {
                  idx < healedCount - 3 -> Color(0xFF00E676)
                  idx < healedCount -> TutGold
                  idx % 5 == 0 -> Color(0xFFFFB300).copy(alpha = 0.72f)
                  else -> Color(0xFFC62828).copy(alpha = 0.85f)
                }
                drawRoundRect(
                  color = cellColor,
                  topLeft = Offset(c * (cellW + gapX), r * (cellH + gapY)),
                  size = androidx.compose.ui.geometry.Size(cellW, cellH),
                  cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.5.dp.toPx(), 2.5.dp.toPx()),
                )
              }
            }
          }
        }
      }

      // Edited main heading above all 4 remedy boxes
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF0E1D3A),
        border = BorderStroke(1.8.dp, TutGold),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("tutorial_scene_2_unique_remedies_heading"),
      ) {
        Column(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          Text(
            text = "Our Unique Remedies System",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = TutGold,
            textAlign = TextAlign.Center,
          )
          Text(
            text = "हमारी विशेष उपाय प्रणाली",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
            textAlign = TextAlign.Center,
          )
        }
      }

      // Animated energy lines moving from "Our Unique Remedies System" down to Row 1 boxes + center trunk for Row 2
      Canvas(
        modifier = Modifier
          .fillMaxWidth()
          .height(28.dp),
      ) {
        val origin = Offset(size.width / 2f, 0f)
        val row1Targets = listOf(
          UNIQUE_REMEDY_BOXES[0] to Offset(size.width * 0.24f, size.height),
          UNIQUE_REMEDY_BOXES[1] to Offset(size.width * 0.76f, size.height),
        )
        // Center vertical trunk line feeding Row 2 boxes
        val trunkTarget = Offset(size.width / 2f, size.height)
        val trunkFraction = ((progress - 0.36f) / 0.14f).coerceIn(0f, 1f)
        drawLine(
          color = Color.White.copy(alpha = 0.14f),
          start = origin,
          end = trunkTarget,
          strokeWidth = 2f,
          cap = StrokeCap.Round,
        )
        if (trunkFraction > 0f) {
          val trunkTip = Offset(origin.x, origin.y + (trunkTarget.y - origin.y) * trunkFraction)
          drawLine(
            brush = Brush.verticalGradient(colors = listOf(TutGold, Color(0xFF00E676))),
            start = origin,
            end = trunkTip,
            strokeWidth = 4.6f,
            cap = StrokeCap.Round,
          )
        }

        row1Targets.forEach { (item, target) ->
          val startWindow = (item.threshold - 0.16f).coerceAtLeast(0f)
          val beamFraction = ((progress - startWindow) / 0.16f).coerceIn(0f, 1f)
          drawLine(
            color = Color.White.copy(alpha = 0.14f),
            start = origin,
            end = target,
            strokeWidth = 2f,
            cap = StrokeCap.Round,
          )
          if (beamFraction > 0f) {
            val tip = Offset(
              origin.x + (target.x - origin.x) * beamFraction,
              origin.y + (target.y - origin.y) * beamFraction,
            )
            drawLine(
              brush = Brush.linearGradient(
                colors = listOf(TutGold, Color(0xFF00E676)),
                start = origin,
                end = tip,
              ),
              start = origin,
              end = tip,
              strokeWidth = 4.6f,
              cap = StrokeCap.Round,
            )
            drawCircle(
              color = Color(0xFF00E676),
              radius = if (beamFraction >= 1f) 5.5f else 7.5f,
              center = tip,
            )
          }
        }
      }

      // 2x2 Edited Bilingual Remedy Boxes — each box turns bright GREEN when its energy line arrives
      val row1 = listOf(UNIQUE_REMEDY_BOXES[0], UNIQUE_REMEDY_BOXES[1])
      val row2 = listOf(UNIQUE_REMEDY_BOXES[2], UNIQUE_REMEDY_BOXES[3])

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        row1.forEach { box ->
          RemedyGreenTransformCard(
            box = box,
            isGreen = progress >= box.threshold,
            modifier = Modifier.weight(1f),
          )
        }
      }

      // Mid-row animated connector lines continuing downward to Row 2 boxes
      Canvas(
        modifier = Modifier
          .fillMaxWidth()
          .height(20.dp),
      ) {
        val leftX = size.width * 0.24f
        val rightX = size.width * 0.76f
        val midOrigin = Offset(size.width / 2f, 0f)
        val targets = listOf(
          UNIQUE_REMEDY_BOXES[2] to Offset(leftX, size.height),
          UNIQUE_REMEDY_BOXES[3] to Offset(rightX, size.height),
        )
        targets.forEach { (item, end) ->
          val startWindow = (item.threshold - 0.16f).coerceAtLeast(0f)
          val frac = ((progress - startWindow) / 0.16f).coerceIn(0f, 1f)
          drawLine(
            color = Color.White.copy(alpha = 0.12f),
            start = midOrigin,
            end = end,
            strokeWidth = 2f,
            cap = StrokeCap.Round,
          )
          if (frac > 0f) {
            val tip = Offset(
              midOrigin.x + (end.x - midOrigin.x) * frac,
              midOrigin.y + (end.y - midOrigin.y) * frac,
            )
            drawLine(
              color = Color(0xFF00E676),
              start = midOrigin,
              end = tip,
              strokeWidth = 4.2f,
              cap = StrokeCap.Round,
            )
            drawCircle(
              color = TutGold,
              radius = if (frac >= 1f) 4.5f else 6.5f,
              center = tip,
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        row2.forEach { box ->
          RemedyGreenTransformCard(
            box = box,
            isGreen = progress >= box.threshold,
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }
}

@Composable
private fun RemedyGreenTransformCard(
  box: UniqueRemedyBox,
  isGreen: Boolean,
  modifier: Modifier = Modifier,
) {
  val bgColor = if (isGreen) Color(0xFF0F6B3B) else Color(0xFF4A1818)
  val borderColor = if (isGreen) Color(0xFF00E676) else Color(0xFFFFAB40)
  val accentColor = if (isGreen) Color(0xFF69F0AE) else TutGold

  Surface(
    shape = RoundedCornerShape(12.dp),
    color = bgColor,
    border = BorderStroke(if (isGreen) 2.dp else 1.2.dp, borderColor),
    modifier = modifier
      .heightIn(min = 96.dp)
      .testTag(box.tag),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
    ) {
      Icon(
        imageVector = if (isGreen) Icons.Default.CheckCircle else Icons.Default.AutoAwesome,
        contentDescription = if (isGreen) "Activated green" else "Pending activation",
        tint = accentColor,
        modifier = Modifier.size(18.dp),
      )
      Text(
        text = box.titleEn,
        fontSize = 10.5.sp,
        lineHeight = 13.5.sp,
        fontWeight = FontWeight.ExtraBold,
        color = Color.White,
        textAlign = TextAlign.Center,
      )
      Text(
        text = box.titleHi,
        fontSize = 9.5.sp,
        lineHeight = 12.5.sp,
        fontWeight = FontWeight.SemiBold,
        color = if (isGreen) Color(0xFFD9FFE8) else Color(0xFFFFE0B2),
        textAlign = TextAlign.Center,
      )
    }
  }
}

@Composable
private fun Scene4GodSatelliteSignal(progress: Float) {
  // Full 1376x768 widescreen image fit without cropping with animated 3-leg Triangle signal flow
  BoxWithConstraints(
    modifier = Modifier
      .fillMaxWidth()
      .background(Color(0xFF0A1228))
      .aspectRatio(1376f / 768f)
      .testTag("tutorial_scene_3_signal_banner"),
  ) {
    val w = maxWidth
    val h = maxHeight

    Image(
      painter = painterResource(id = R.drawable.img_god_astrolabe_home_signal),
      contentDescription = "Happy Home Triangle Signal Flow: Client sends UR RECHARGE PLAN to AstrolabE Tower, Tower sends OUR 3 TIER EFFECTIVE REMEDY to God Help Satellite, Satellite sends POSITIVE CHANGES to Client",
      contentScale = ContentScale.Fit,
      modifier = Modifier.fillMaxSize(),
    )

    // Animated 3-leg Triangle signal flow overlay:
    // 1) Client (Mobile) -> Our Tower: UR RECHARGE PLAN (emerald)
    // 2) Our Tower -> Satellite (God Help): OUR 3 TIER EFFECTIVE REMEDY (sky blue)
    // 3) Satellite (God Help) -> Client (Mobile): POSITIVE CHANGES (gold)
    Canvas(modifier = Modifier.fillMaxSize()) {
      val sunCenter = Offset(size.width * 0.10f, size.height * 0.21f)
      val satDish = Offset(size.width * 0.46f, size.height * 0.19f)
      val towerTop = Offset(size.width * 0.26f, size.height * 0.34f)
      val phoneTip = Offset(size.width * 0.55f, size.height * 0.50f)

      val phase = (progress * 5f) % 1f
      val shimmer = 0.55f + 0.45f * sin(progress * 2f * PI * 4f).toFloat()

      // Soft twinkling sun rays (top-left, always visible)
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(TutGold.copy(alpha = 0.30f * shimmer), Color.Transparent),
          center = sunCenter,
          radius = size.width * 0.11f,
        ),
        radius = size.width * 0.11f,
        center = sunCenter,
      )

      // Satellite twinkle aura
      drawCircle(
        color = Color.White.copy(alpha = (1f - phase) * 0.72f),
        radius = 10f + phase * size.width * 0.05f,
        center = satDish,
        style = Stroke(width = 2.6f),
      )

      // Triangle Leg 1: Client (Mobile) -> Our Tower (emerald)
      drawTriangleSignalLeg(
        start = phoneTip,
        end = towerTop,
        color = Color(0xFF34D399),
        phase = phase,
      )

      // Triangle Leg 2: Our Tower -> Satellite (sky blue)
      drawTriangleSignalLeg(
        start = towerTop,
        end = satDish,
        color = Color(0xFF38BDF8),
        phase = (phase + 0.33f) % 1f,
      )

      // Triangle Leg 3: Satellite -> Client (gold)
      drawTriangleSignalLeg(
        start = satDish,
        end = phoneTip,
        color = Color(0xFFFFD54F),
        phase = (phase + 0.66f) % 1f,
      )

      // Soft pulsing reception wave arcs directly around the raised mobile phone
      for (waveIdx in 0..1) {
        val waveP = (phase + waveIdx * 0.5f) % 1f
        val r = 10f + waveP * size.width * 0.045f
        drawArc(
          color = Color(0xFFFFD54F).copy(alpha = (1f - waveP) * 0.88f),
          startAngle = 125f,
          sweepAngle = 110f,
          useCenter = false,
          topLeft = Offset(phoneTip.x - r, phoneTip.y - r),
          size = androidx.compose.ui.geometry.Size(r * 2f, r * 2f),
          style = Stroke(width = 3.2f, cap = StrokeCap.Round),
        )
      }
    }

    // "✦ God Help ✦" badge on right side of satellite
    Box(
      modifier = Modifier
        .align(Alignment.TopEnd)
        .padding(top = h * 0.08f, end = w * 0.05f)
        .clip(RoundedCornerShape(999.dp))
        .background(Color(0xE80B1F44))
        .padding(horizontal = 8.dp, vertical = 2.dp),
    ) {
      Text(
        text = "✦ God Help ✦",
        fontSize = 8.5.sp,
        fontWeight = FontWeight.ExtraBold,
        color = Color(0xFFFFFDE7),
      )
    }

    // "ASTROLAB△E" badge on left side of tower
    Surface(
      color = Color(0xE810203E),
      shape = RoundedCornerShape(7.dp),
      border = BorderStroke(1.dp, TutGold),
      modifier = Modifier
        .align(Alignment.CenterStart)
        .offset(x = w * 0.025f, y = h * 0.14f),
    ) {
      AstrolabTriangleBrandMark(
        textColor = Color(0xFFFFF8EE),
        triangleColor = TutRedBright,
        letterInTriangleColor = Color.White,
        sloganColor = TutGold,
        wordFontSize = 8.sp,
        triangleSize = 10.dp,
        letterFontSize = 6.sp,
        sloganFontSize = 6.sp,
        uppercaseWord = true,
        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
      )
    }

    // 3 Triangle Leg Labels
    TriangleLegPill(
      text = "▲ OUR 3 TIER EFFECTIVE REMEDY",
      borderColor = Color(0xFF38BDF8),
      textColor = Color(0xFFE0F2FE),
      modifier = Modifier
        .align(Alignment.TopStart)
        .offset(x = w * 0.11f, y = h * 0.11f),
    )
    TriangleLegPill(
      text = "◀ UR RECHARGE PLAN",
      borderColor = Color(0xFF34D399),
      textColor = Color(0xFFD1FAE5),
      modifier = Modifier
        .align(Alignment.TopStart)
        .offset(x = w * 0.22f, y = h * 0.45f),
    )
    TriangleLegPill(
      text = "▼ POSITIVE CHANGES",
      borderColor = Color(0xFFFFD54F),
      textColor = Color(0xFFFFF8E1),
      modifier = Modifier
        .align(Alignment.TopStart)
        .offset(x = w * 0.56f, y = h * 0.30f),
    )
  }
}

@Composable
private fun Scene5RecommendedPlans(
  selectedLanguage: TutorialLanguage,
  progress: Float,
) {
  val isHindi = selectedLanguage == TutorialLanguage.HI
  val accentConfigs = listOf(
    Triple(Color(0xFF0B5D32), TutGold, if (isHindi) "★ अनुशंसित" else "★ Recommended"),
    Triple(Color(0xFF102A43), TutCyan, null),
    Triple(Color(0xFF4A148C), ChampagneGold, if (isHindi) "★ लोकप्रिय" else "★ Recommended"),
    Triple(Color(0xFF1A237E), TutAmber, null),
    Triple(Color(0xFF5D3A00), TutGold, if (isHindi) "👑 सर्वोत्तम" else "👑 Best Value"),
  )

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 12.dp, vertical = 12.dp)
      .testTag("tutorial_scene_4_plans_card"),
    verticalArrangement = Arrangement.spacedBy(8.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    AstrolabTriangleBrandMark(
      textColor = Color(0xFFFFF8EE),
      triangleColor = TutRedBright,
      letterInTriangleColor = Color.White,
      sloganColor = TutGold,
      wordFontSize = 20.sp,
      triangleSize = 24.dp,
      letterFontSize = 11.sp,
      sloganFontSize = 10.sp,
    )

    SOLUTION_PACKAGES.forEachIndexed { idx, pkg ->
      val (bgColor, borderColor, badgeText) = accentConfigs.getOrElse(idx) {
        Triple(Color(0xFF1A2340), ChampagneGold, null)
      }
      val reveal = ((progress * 1.45f) - idx * 0.10f).coerceIn(0.35f, 1f)
      val primaryTitle = if (isHindi && pkg.titleHindi.isNotBlank()) pkg.titleHindi else pkg.title
      val secondaryTitle = if (isHindi) pkg.title else pkg.titleHindi
      val durationText = if (isHindi && pkg.durationLabelHindi.isNotBlank()) {
        pkg.durationLabelHindi
      } else {
        pkg.durationLabel
      }

      Surface(
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        border = BorderStroke(
          width = if (pkg.id == "starter" || pkg.id == "three_months" || pkg.id == "one_year") 1.5.dp else 1.dp,
          color = borderColor.copy(alpha = (0.55f + 0.45f * reveal).coerceIn(0.55f, 1f)),
        ),
        modifier = Modifier
          .fillMaxWidth()
          .alpha(0.75f + 0.25f * reveal)
          .testTag("tutorial_package_card_${pkg.id}"),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 11.dp, vertical = 9.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = primaryTitle,
                style = MaterialTheme.typography.titleSmall.copy(
                  fontWeight = FontWeight.ExtraBold,
                  fontSize = 13.sp,
                ),
                color = Color.White,
                modifier = Modifier.weight(1f, fill = false),
              )
              if (badgeText != null) {
                Surface(
                  shape = RoundedCornerShape(6.dp),
                  color = borderColor.copy(alpha = 0.22f),
                  border = BorderStroke(0.8.dp, borderColor),
                ) {
                  Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall.copy(
                      fontWeight = FontWeight.Bold,
                      fontSize = 9.sp,
                    ),
                    color = borderColor,
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                  )
                }
              }
            }
            if (secondaryTitle.isNotBlank()) {
              Text(
                text = secondaryTitle,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = Color(0xFFE6ECF8).copy(alpha = 0.88f),
              )
            }
            Text(
              text = durationText,
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Medium,
                fontSize = 10.5.sp,
              ),
              color = borderColor,
            )
          }

          Spacer(modifier = Modifier.width(8.dp))

          Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color.Black.copy(alpha = 0.30f),
            border = BorderStroke(1.dp, borderColor.copy(alpha = 0.85f)),
          ) {
            Text(
              text = pkg.priceLabel,
              style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.5.sp,
              ),
              color = TutGold,
              modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
            )
          }
        }
      }
    }
  }
}
