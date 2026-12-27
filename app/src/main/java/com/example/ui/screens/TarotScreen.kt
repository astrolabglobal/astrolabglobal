package com.example.ui.screens

import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.tarot.TarotArcana
import com.example.tarot.TarotCard
import com.example.tarot.TarotDeckData
import com.example.tarot.TarotHindiData
import com.example.tarot.TarotSpread
import com.example.ui.theme.AmethystGlow
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.CelestialOutlineSubtle
import com.example.ui.theme.PaymentGreen
import com.example.ui.theme.SquareCopper
import com.example.ui.theme.SquareCopperContainer
import com.example.ui.theme.StarlightDim
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import java.security.SecureRandom

private const val TAROT_TAG = "TarotScreen"
private val TarotRandom = SecureRandom()

private enum class TarotReportLang(val label: String) {
  BOTH("दोनों · Both"),
  HINDI("हिन्दी"),
  ENGLISH("English"),
}

private data class DrawnTarotCard(
  val positionLabel: String,
  val card: TarotCard,
  val isReversed: Boolean,
  val isRevealed: Boolean,
)

private sealed interface TarotAiState {
  data object Idle : TarotAiState
  data object Loading : TarotAiState
  data class Streaming(val text: String) : TarotAiState
  data class Success(val text: String) : TarotAiState
  data class Error(val message: String) : TarotAiState
}

private fun tarotDrawableFor(arcana: TarotArcana): Int = when (arcana) {
  TarotArcana.MAJOR -> R.drawable.img_tarot_major_1797882177347
  TarotArcana.WANDS -> R.drawable.img_tarot_wands_1797882177586
  TarotArcana.CUPS -> R.drawable.img_tarot_cups_1797882178381
  TarotArcana.SWORDS -> R.drawable.img_tarot_swords_1797882201361
  TarotArcana.PENTACLES -> R.drawable.img_tarot_pentacles_1797882178633
}

private val tarotPrimaryModel: GenerativeModel by lazy {
  Firebase.ai.generativeModel(
    modelName = "gemini-4-hydrogen",
    generationConfig = generationConfig {
      thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.LOW }
    },
  )
}

private val tarotFallbackModel: GenerativeModel by lazy {
  Firebase.ai.generativeModel(
    modelName = "gemini-3.5-flash-lite",
    generationConfig = generationConfig {
      thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.MINIMAL }
    },
  )
}

private fun isTransientTarotError(e: Exception): Boolean {
  if (e is RequestTimeoutException || e is QuotaExceededException) return true
  if (e is ServerException) {
    val msg = e.message.orEmpty().lowercase()
    if ("app check" in msg || Regex("\\b(?:400|401|403)\\b").containsMatchIn(msg)) return false
    return Regex("\\b(?:429|503|504)\\b").containsMatchIn(msg) ||
      listOf("unavailable", "overloaded", "quota", "rate limit", "resource exhausted").any { it in msg }
  }
  return false
}

private fun drawSpread(spread: TarotSpread, allowReversals: Boolean): List<DrawnTarotCard> {
  val deck = TarotDeckData.ALL_78_CARDS.toMutableList()
  for (i in deck.lastIndex downTo 1) {
    val j = TarotRandom.nextInt(i + 1)
    val tmp = deck[i]
    deck[i] = deck[j]
    deck[j] = tmp
  }
  return spread.positions.mapIndexed { idx, pos ->
    DrawnTarotCard(
      positionLabel = pos,
      card = deck[idx],
      isReversed = allowReversals && TarotRandom.nextBoolean(),
      isRevealed = false,
    )
  }
}

@Composable
fun TarotScreen(
  onBackHome: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(enabled = true) {
    onBackHome()
  }

  val scope = rememberCoroutineScope()
  var selectedSpread by remember { mutableStateOf(TarotSpread.THREE_TIME) }
  var reportLang by remember { mutableStateOf(TarotReportLang.BOTH) }
  var allowReversals by remember { mutableStateOf(true) }
  var question by remember { mutableStateOf("") }
  val drawnCards = remember {
    mutableStateListOf<DrawnTarotCard>().apply {
      addAll(drawSpread(TarotSpread.THREE_TIME, true))
    }
  }
  var aiState by remember { mutableStateOf<TarotAiState>(TarotAiState.Idle) }

  fun reshuffle(spread: TarotSpread = selectedSpread) {
    drawnCards.clear()
    drawnCards.addAll(drawSpread(spread, allowReversals))
    aiState = TarotAiState.Idle
  }

  fun revealAll() {
    for (i in drawnCards.indices) {
      if (!drawnCards[i].isRevealed) {
        drawnCards[i] = drawnCards[i].copy(isRevealed = true)
      }
    }
  }

  fun runAiSynthesis() {
    revealAll()
    val cardsSummary = drawnCards.joinToString("\n") { d ->
      "- ${d.positionLabel}: ${d.card.name} (${d.card.hindiName}, ${if (d.isReversed) "Reversed / उल्टा" else "Upright / सीधा"}) — Keywords: ${d.card.keywords}"
    }
    val qLine = if (question.isNotBlank()) "Seeker's Question: \"${question.trim()}\"" else "Seeker asks for overall life guidance."
    val langInstruction = when (reportLang) {
      TarotReportLang.HINDI -> "Write the ENTIRE detailed reading ONLY in clear, natural Hindi (Devanagari script)."
      TarotReportLang.ENGLISH -> "Write the detailed reading in English, plus a short 2-3 sentence Hindi summary."
      TarotReportLang.BOTH -> "Write the complete detailed reading FIRST in clear, natural Hindi (Devanagari script), followed by the full English reading."
    }
    val prompt = """
      You are an experienced, accurate Rider-Waite-Smith Tarot reader.
      Spread: ${selectedSpread.title} (${selectedSpread.hindiTitle})
      $qLine
      Drawn Cards:
      $cardsSummary

      $langInstruction

      Cover these 3 sections clearly (empowering, grounded, non-fatalistic):
      1. Overall Theme & Card Interaction (कार्डों का संयुक्त संदेश)
      2. Position-by-Position Guidance (प्रत्येक स्थान का विश्लेषण)
      3. Practical Next Action Step (आगे का सही कदम)
    """.trimIndent()

    scope.launch {
      aiState = TarotAiState.Loading
      try {
        val text = try {
          withTimeout(25_000L) {
            val buf = StringBuilder()
            tarotPrimaryModel.generateContentStream(prompt).collect { chunk ->
              val d = chunk.text
              if (!d.isNullOrEmpty()) {
                buf.append(d)
                aiState = TarotAiState.Streaming(buf.toString())
              }
            }
            buf.toString()
          }
        } catch (e: TimeoutCancellationException) {
          currentCoroutineContext().ensureActive()
          Log.w(TAROT_TAG, "Primary tarot model timed out; falling back", e)
          withTimeout(35_000L) {
            val buf = StringBuilder()
            tarotFallbackModel.generateContentStream(prompt).collect { chunk ->
              val d = chunk.text
              if (!d.isNullOrEmpty()) {
                buf.append(d)
                aiState = TarotAiState.Streaming(buf.toString())
              }
            }
            buf.toString()
          }
        } catch (e: CancellationException) {
          throw e
        } catch (e: Exception) {
          if (!isTransientTarotError(e)) throw e
          Log.w(TAROT_TAG, "Primary tarot model hit transient error; falling back", e)
          withTimeout(35_000L) {
            val buf = StringBuilder()
            tarotFallbackModel.generateContentStream(prompt).collect { chunk ->
              val d = chunk.text
              if (!d.isNullOrEmpty()) {
                buf.append(d)
                aiState = TarotAiState.Streaming(buf.toString())
              }
            }
            buf.toString()
          }
        }
        if (text.isNotBlank()) {
          aiState = TarotAiState.Success(text)
        } else {
          aiState = TarotAiState.Error("Synthesis returned empty text. Please try again.")
        }
      } catch (e: TimeoutCancellationException) {
        aiState = TarotAiState.Error("Synthesis timed out. Please try again.")
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(TAROT_TAG, "Tarot synthesis failed", e)
        aiState = TarotAiState.Error(e.localizedMessage ?: "Failed to synthesize tarot spread.")
      }
    }
  }

  val revealedCount = drawnCards.count { it.isRevealed }
  val allRevealed = revealedCount == drawnCards.size
  val showHi = reportLang == TarotReportLang.BOTH || reportLang == TarotReportLang.HINDI
  val showEn = reportLang == TarotReportLang.BOTH || reportLang == TarotReportLang.ENGLISH

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(Color.White),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 660.dp),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Header
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          IconButton(
            onClick = onBackHome,
            modifier = Modifier.testTag("tarot_back_btn"),
          ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Home", tint = StarlightIvory)
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Tarot Card Reading",
              style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
              color = StarlightIvory,
            )
            Text(
              text = "टैरो कार्ड · चित्र सहित हिन्दी व अंग्रेज़ी रिपोर्ट (78 Cards)",
              style = MaterialTheme.typography.bodySmall,
              color = StarlightMuted,
            )
          }
          IconButton(
            onClick = onBackHome,
            modifier = Modifier.testTag("tarot_close_btn"),
          ) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = "Close page",
              tint = StarlightMuted,
            )
          }
        }
      }

      // Hero banner
      item {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(22.dp),
          color = Color(0xFF5D1831),
          border = BorderStroke(1.2.dp, AntiqueBrass),
          shadowElevation = 3.dp,
        ) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .background(Brush.horizontalGradient(listOf(Color(0xFF4A1328), AmethystGlow)))
              .padding(16.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White.copy(alpha = 0.16f),
                modifier = Modifier.size(52.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(Icons.Default.Style, contentDescription = null, tint = Color(0xFFFFD86B), modifier = Modifier.size(28.dp))
                }
              }
              Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                  text = "ILLUSTRATED 78-CARD DECK · हिन्दी + ENGLISH",
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                  color = Color(0xFFFFD86B),
                )
                Text(
                  text = "मन में प्रश्न रखें और हर कार्ड को टैप करके उसका सुंदर चित्र व हिन्दी-अंग्रेज़ी संदेश देखें।",
                  style = MaterialTheme.typography.bodySmall,
                  color = Color(0xFFFFF1F5),
                )
              }
            }
          }
        }
      }

      // Spread selector
      item {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(TarotSpread.entries) { spread ->
            val selected = spread == selectedSpread
            FilterChip(
              selected = selected,
              onClick = {
                selectedSpread = spread
                reshuffle(spread)
              },
              label = { Text(spread.title, style = MaterialTheme.typography.labelMedium) },
              colors = FilterChipDefaults.filterChipColors(
                containerColor = Color.White,
                selectedContainerColor = AmethystGlow,
                selectedLabelColor = Color.White,
              ),
              border = FilterChipDefaults.filterChipBorder(
                enabled = true,
                selected = selected,
                borderColor = CelestialOutlineSubtle,
                selectedBorderColor = AmethystGlow,
              ),
            )
          }
        }
      }

      // Language selector
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          TarotReportLang.entries.forEach { lang ->
            val selected = reportLang == lang
            FilterChip(
              selected = selected,
              onClick = { reportLang = lang },
              label = { Text(lang.label, style = MaterialTheme.typography.labelMedium) },
              colors = FilterChipDefaults.filterChipColors(
                containerColor = Color.White,
                selectedContainerColor = Color(0xFF4A1328),
                selectedLabelColor = Color.White,
              ),
              border = FilterChipDefaults.filterChipBorder(
                enabled = true,
                selected = selected,
                borderColor = CelestialOutlineSubtle,
                selectedBorderColor = Color(0xFF4A1328),
              ),
            )
          }
        }
      }

      // Question + Reversal toggle + Shuffle buttons
      item {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(18.dp),
          color = Color.White,
          border = BorderStroke(1.dp, CelestialOutlineSubtle),
          shadowElevation = 1.dp,
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            OutlinedTextField(
              value = question,
              onValueChange = { question = it },
              label = { Text("Your Question / आपका प्रश्न (Optional)") },
              placeholder = { Text("जैसे: करियर, विवाह या धन लाभ के बारे में") },
              singleLine = true,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("tarot_question_input"),
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column {
                Text("Include Reversed Cards", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = StarlightIvory)
                Text("उल्टे कार्ड (गहन अर्थ) शामिल करें", style = MaterialTheme.typography.labelSmall, color = StarlightDim)
              }
              Switch(
                checked = allowReversals,
                onCheckedChange = {
                  allowReversals = it
                  reshuffle()
                },
              )
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Button(
                onClick = { reshuffle() },
                modifier = Modifier
                  .weight(1f)
                  .heightIn(min = 48.dp)
                  .testTag("tarot_shuffle_btn"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AmethystGlow),
              ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Shuffle & Draw", fontWeight = FontWeight.Bold)
              }
              OutlinedButton(
                onClick = ::revealAll,
                enabled = !allRevealed,
                modifier = Modifier
                  .weight(1f)
                  .heightIn(min = 48.dp)
                  .testTag("tarot_flip_all_btn"),
                shape = RoundedCornerShape(12.dp),
              ) {
                Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Reveal All")
              }
            }
          }
        }
      }

      // Drawn cards with real Tarot pictures + Hindi/English readings
      itemsIndexed(drawnCards) { index, drawn ->
        TarotFlipCardItem(
          drawn = drawn,
          showHi = showHi,
          showEn = showEn,
          onToggleReveal = {
            drawnCards[index] = drawn.copy(isRevealed = !drawn.isRevealed)
          },
        )
      }

      // Optional Deep AI Synthesis
      item {
        val loading = aiState is TarotAiState.Loading || aiState is TarotAiState.Streaming
        Button(
          onClick = ::runAiSynthesis,
          enabled = !loading,
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .testTag("tarot_ai_synthesis_btn"),
          shape = RoundedCornerShape(14.dp),
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4A1328)),
        ) {
          if (loading) {
            CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("विस्तृत रिपोर्ट बन रही है…", fontWeight = FontWeight.Bold)
          } else {
            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color(0xFFFFD86B), modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Full Connected Report (हिन्दी + English)", fontWeight = FontWeight.Bold)
          }
        }
      }

      when (val st = aiState) {
        TarotAiState.Idle -> Unit
        TarotAiState.Loading -> Unit
        is TarotAiState.Streaming -> item { TarotSynthesisCard(st.text, isComplete = false) }
        is TarotAiState.Success -> item { TarotSynthesisCard(st.text, isComplete = true) }
        is TarotAiState.Error -> {
          item {
            Surface(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(16.dp),
              color = SquareCopperContainer,
              border = BorderStroke(1.dp, SquareCopper.copy(alpha = 0.4f)),
            ) {
              Text(
                text = st.message,
                style = MaterialTheme.typography.bodySmall,
                color = SquareCopper,
                modifier = Modifier.padding(14.dp),
              )
            }
          }
        }
      }

      item {
        Text(
          text = "नोट: टैरो रीडिंग आत्म-चिंतन एवं मार्गदर्शन के लिए पारंपरिक प्रतीकात्मक विश्लेषण है।",
          style = MaterialTheme.typography.labelSmall,
          color = StarlightDim,
          textAlign = TextAlign.Center,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    }
  }
}

@Composable
private fun TarotFlipCardItem(
  drawn: DrawnTarotCard,
  showHi: Boolean,
  showEn: Boolean,
  onToggleReveal: () -> Unit,
) {
  val rotation by animateFloatAsState(
    targetValue = if (drawn.isRevealed) 0f else 180f,
    animationSpec = tween(durationMillis = 360),
    label = "tarot_flip",
  )

  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .graphicsLayer {
        rotationY = if (rotation <= 90f) rotation else rotation - 180f
        cameraDistance = 12f * density
      }
      .clickable(onClick = onToggleReveal),
    shape = RoundedCornerShape(22.dp),
    color = Color.White,
    border = BorderStroke(
      width = 1.6.dp,
      color = if (!drawn.isRevealed) AntiqueBrass else if (drawn.isReversed) SquareCopper else AmethystGlow,
    ),
    shadowElevation = 3.dp,
  ) {
    if (!drawn.isRevealed) {
      // Face-down card with ornate generated Rider-Waite vintage card back
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(230.dp)
          .clip(RoundedCornerShape(22.dp)),
        contentAlignment = Alignment.Center,
      ) {
        Image(
          painter = painterResource(id = R.drawable.img_tarot_back_1797882176984),
          contentDescription = "Face-down Tarot Card Back",
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Surface(
          color = Color(0xD9310C1B),
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.2.dp, AntiqueBrass),
          modifier = Modifier.padding(horizontal = 24.dp),
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
          ) {
            Text(
              text = drawn.positionLabel.uppercase(),
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = Color(0xFFFFD86B),
              textAlign = TextAlign.Center,
            )
            Text(
              text = "Tap to Reveal Card · कार्ड खोलें",
              style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
              color = Color.White,
              textAlign = TextAlign.Center,
            )
          }
        }
      }
    } else {
      val card = drawn.card
      val hi = TarotHindiData.readingFor(card)
      val statusColor = if (drawn.isReversed) SquareCopper else PaymentGreen
      val statusLabel = when {
        drawn.isReversed && showHi && showEn -> "Reversed (उल्टा) · नहीं/सावधान"
        drawn.isReversed && showHi -> "उल्टा · उत्तर: ${hi.yesNoHi}"
        drawn.isReversed -> "Reversed · Yes/No: ${card.yesNoEnergy}"
        showHi && showEn -> "Upright (सीधा) · ${hi.yesNoHi} / ${card.yesNoEnergy}"
        showHi -> "सीधा · उत्तर: ${hi.yesNoHi}"
        else -> "Upright · Yes/No: ${card.yesNoEnergy}"
      }

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        // Position & orientation chips
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            color = Color.White,
            border = BorderStroke(1.dp, AmethystGlow.copy(alpha = 0.5f)),
            shape = RoundedCornerShape(50),
          ) {
            Text(
              text = drawn.positionLabel,
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = AmethystGlow,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
            )
          }
          Surface(
            color = Color.White,
            border = BorderStroke(1.dp, statusColor.copy(alpha = 0.6f)),
            shape = RoundedCornerShape(50),
          ) {
            Text(
              text = statusLabel,
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = statusColor,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
            )
          }
        }

        // Real Tarot Card Artwork + Side Header
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color.White,
            border = BorderStroke(1.5.dp, AntiqueBrass),
            shadowElevation = 2.dp,
            modifier = Modifier
              .width(114.dp)
              .aspectRatio(3f / 4f),
          ) {
            Box(modifier = Modifier.fillMaxSize()) {
              Image(
                painter = painterResource(id = tarotDrawableFor(card.arcana)),
                contentDescription = "${card.name} tarot card artwork",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                  .fillMaxSize()
                  .graphicsLayer {
                    rotationZ = if (drawn.isReversed) 180f else 0f
                  },
              )
              // Classic card numeral pill at top
              Surface(
                color = Color(0xE6FFFFFF),
                border = BorderStroke(0.8.dp, AntiqueBrass),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                  .align(Alignment.TopCenter)
                  .padding(top = 5.dp),
              ) {
                Text(
                  text = card.numberLabel,
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                  color = StarlightIvory,
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                )
              }
              // Card name plate at bottom
              Box(
                modifier = Modifier
                  .align(Alignment.BottomCenter)
                  .fillMaxWidth()
                  .background(Color(0xD92B1810))
                  .padding(horizontal = 4.dp, vertical = 3.dp),
              ) {
                Text(
                  text = card.name,
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                  color = Color(0xFFFFE7A3),
                  textAlign = TextAlign.Center,
                  maxLines = 1,
                  modifier = Modifier.fillMaxWidth(),
                )
              }
            }
          }

          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = card.name,
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = StarlightIvory,
            )
            Text(
              text = hi.titleHi,
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              color = AmethystGlow,
            )
            Text(
              text = "${card.arcana.displayName}\n${card.element} · ${card.zodiacOrPlanet}",
              style = MaterialTheme.typography.labelSmall,
              color = StarlightMuted,
            )
            Text(
              text = card.keywords,
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
              color = AntiqueBrass,
            )
          }
        }

        HorizontalDivider(color = CelestialOutlineSubtle)

        // Hindi Reading
        if (showHi) {
          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = "हिन्दी व्याख्या",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = AmethystGlow,
            )
            Text(
              text = if (drawn.isReversed) hi.reversedHi else hi.uprightHi,
              style = MaterialTheme.typography.bodyMedium,
              color = StarlightIvory,
            )
            Text(
              text = "प्रेम व संबंध: ${hi.loveHi}",
              style = MaterialTheme.typography.bodySmall,
              color = StarlightMuted,
            )
            Text(
              text = "करियर व धन: ${hi.careerHi}",
              style = MaterialTheme.typography.bodySmall,
              color = StarlightMuted,
            )
          }
        }

        if (showHi && showEn) {
          HorizontalDivider(color = CelestialOutlineSubtle)
        }

        // English Reading
        if (showEn) {
          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = "English Interpretation",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = StarlightDim,
            )
            Text(
              text = if (drawn.isReversed) card.reversedMeaning else card.uprightMeaning,
              style = MaterialTheme.typography.bodySmall,
              color = StarlightIvory,
            )
            Text(
              text = "Love: ${card.loveGuidance}",
              style = MaterialTheme.typography.bodySmall,
              color = StarlightMuted,
            )
            Text(
              text = "Career: ${card.careerGuidance}",
              style = MaterialTheme.typography.bodySmall,
              color = StarlightMuted,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun TarotSynthesisCard(text: String, isComplete: Boolean) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    color = Color.White,
    border = BorderStroke(1.3.dp, AntiqueBrass),
    shadowElevation = 2.dp,
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Text(
        text = if (isComplete) "पूर्ण टैरो रिपोर्ट · CONNECTED READING" else "रिपोर्ट तैयार हो रही है…",
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
        color = AmethystGlow,
      )
      Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = StarlightIvory,
      )
    }
  }
}
