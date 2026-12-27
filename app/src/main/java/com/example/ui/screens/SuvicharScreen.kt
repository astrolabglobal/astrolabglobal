package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.example.R
import com.example.suvichar.SuvicharQuote
import com.example.suvichar.SuvicharRepository
import com.example.suvichar.SuvicharSource
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.CelestialOutlineSubtle
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.StarlightDim
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SuvicharScreen(
  onBackHome: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(enabled = true) {
    onBackHome()
  }

  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  var selectedSource by remember { mutableStateOf<SuvicharSource?>(null) }
  var dayShift by remember { mutableIntStateOf(0) }
  var epochDay by remember { mutableLongStateOf(SuvicharRepository.currentEpochDay()) }

  // Automatically detect when a new day starts while app is resumed
  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) {
        val latest = SuvicharRepository.currentEpochDay()
        if (latest != epochDay) {
          epochDay = latest
          dayShift = 0
        }
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  // Automatically advance to the next set of quotes at local midnight
  LaunchedEffect(epochDay) {
    delay(SuvicharRepository.millisUntilNextMidnight())
    epochDay = SuvicharRepository.currentEpochDay()
    dayShift = 0
  }

  val displayedDateLabel = remember(epochDay, dayShift) {
    val millis = (epochDay + dayShift) * 86_400_000L
    val fmt = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    fmt.format(Date(millis))
  }

  val quotesToShow = remember(selectedSource, epochDay, dayShift) {
    val effectiveDay = epochDay + dayShift
    val src = selectedSource
    if (src == null) {
      SuvicharRepository.dailyQuotesBySource(effectiveDay)
    } else {
      val list = SuvicharRepository.quotesFor(src)
      val shift = ((effectiveDay % list.size) + list.size).toInt() % list.size
      list.indices.map { idx -> list[(idx + shift) % list.size] }
    }
  }

  fun shareQuote(quote: SuvicharQuote) {
    val text = buildString {
      appendLine("✨ Today Suvichar · ${quote.source.title}")
      appendLine()
      appendLine(quote.originalText)
      appendLine()
      appendLine(quote.englishMeaning)
      appendLine()
      appendLine(quote.hindiReflection)
      appendLine()
      append("— ${quote.reference} · Astrolab△E\nTriangle of Life")
    }
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
      type = "text/plain"
      putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(sendIntent, "Share Suvichar"))
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(ObsidianNight),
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
            modifier = Modifier.testTag("suvichar_back_btn"),
          ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Home", tint = StarlightIvory)
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Today Suvichar",
              style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
              color = StarlightIvory,
            )
            Text(
              text = "आज का सुविचार · Daily Wisdom & Positive Affirmations",
              style = MaterialTheme.typography.bodySmall,
              color = StarlightMuted,
            )
          }
          IconButton(
            onClick = { dayShift += 1 },
            modifier = Modifier.testTag("suvichar_shuffle_btn"),
          ) {
            Icon(Icons.Default.Shuffle, contentDescription = "Next quotes", tint = Color(0xFF1B8A4E))
          }
          IconButton(
            onClick = onBackHome,
            modifier = Modifier.testTag("suvichar_close_btn"),
          ) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = "Close page",
              tint = StarlightMuted,
            )
          }
        }
      }

      // Hero banner: Gurbani Shabad (Aval Allah Noor Upaya) + small God is One interfaith photo
      item {
        val godIsOnePreview = if (LocalInspectionMode.current) {
          painterResource(R.drawable.img_god_is_one_symbols_1798118322985)
        } else {
          null
        }
        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .testTag("suvichar_gurbani_unity_card"),
          shape = RoundedCornerShape(22.dp),
          color = Color(0xFF145A32),
          border = BorderStroke(1.5.dp, AntiqueBrass),
          shadowElevation = 4.dp,
        ) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .background(Brush.horizontalGradient(listOf(Color(0xFF0A3A20), Color(0xFF1B7A43))))
              .padding(14.dp),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth(),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Surface(
                  shape = CircleShape,
                  border = BorderStroke(2.dp, Color(0xFFFFD86B)),
                  color = Color(0xFF0A3A20),
                  shadowElevation = 4.dp,
                  modifier = Modifier.size(72.dp),
                ) {
                  AsyncImage(
                    model = R.drawable.img_god_is_one_symbols_1798118322985,
                    contentDescription = "God is One emblem with Hindu Om, Sikh Khanda, Islamic Crescent and Star, and Christian Cross",
                    placeholder = godIsOnePreview,
                    error = godIsOnePreview,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                      .fillMaxSize()
                      .clip(CircleShape),
                  )
                }
                Column(
                  modifier = Modifier.weight(1f),
                  verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                  Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(8.dp),
                  ) {
                    Text(
                      text = "GOD IS ONE · एक ईश्वर · ਸ਼ਬਦ ਗੁਰਬਾਣੀ",
                      style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp,
                      ),
                      color = Color(0xFFC62828),
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                  }
                  Text(
                    text = "ਅਵਲਿ ਅਲਹ ਨੂਰੁ ਉਪਾਇਆ ਕੁਦਰਤਿ ਕੇ ਸਭ ਬੰਦੇ ॥\nਏਕ ਨੂਰ ਤੇ ਸਭੁ ਜਗੁ ਉਪਜਿਆ ਕਉਨ ਭਲੇ ਕੋ ਮੰਦੇ ॥",
                    style = MaterialTheme.typography.bodyMedium.copy(
                      fontWeight = FontWeight.Bold,
                      lineHeight = 20.sp,
                    ),
                    color = Color(0xFFFFE7A3),
                  )
                }
              }

              Text(
                text = "अवलि अलह नूरु उपाइआ कुदरति के सभ बंदे ॥ एक नूर ते सभु जगु उपजिआ कउन भले को मंदे ॥",
                style = MaterialTheme.typography.bodySmall.copy(
                  fontWeight = FontWeight.SemiBold,
                  lineHeight = 18.sp,
                ),
                color = Color.White,
              )

              Text(
                text = "“First, Allah created the Light; then, by His Creative Power, He made all mortal beings. From the One Light, the entire universe welled up. So who is good, and who is bad?”",
                style = MaterialTheme.typography.bodySmall.copy(
                  fontStyle = FontStyle.Italic,
                  lineHeight = 17.sp,
                ),
                color = Color(0xFFEAFBF0),
              )

              Text(
                text = "— Bhagat Kabir Ji · Sri Guru Granth Sahib Ji (Ang 1349–1350)",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = Color(0xFFFFD86B),
              )
            }
          }
        }
      }

      // Auto-change daily indicator pill
      item {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp),
          color = Color(0xFF1B8A4E).copy(alpha = 0.12f),
          border = BorderStroke(1.dp, Color(0xFF1B8A4E).copy(alpha = 0.4f)),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Default.Autorenew,
              contentDescription = "Auto-changes daily",
              tint = Color(0xFF1B8A4E),
              modifier = Modifier.size(18.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = if (dayShift == 0) {
                  "Today's Auto-Set · $displayedDateLabel"
                } else {
                  "Previewing Set +$dayShift · Auto-changes every day"
                },
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = Color(0xFF145A32),
              )
              Text(
                text = "Next set of quotes changes automatically every day · रोज़ अपने आप नए सुविचार बदलते हैं",
                style = MaterialTheme.typography.labelSmall,
                color = StarlightMuted,
              )
            }
          }
        }
      }

      // Source Filter Chips
      item {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          item {
            FilterChip(
              selected = selectedSource == null,
              onClick = { selectedSource = null },
              label = { Text("All 7 Today", style = MaterialTheme.typography.labelMedium) },
              colors = FilterChipDefaults.filterChipColors(
                containerColor = Color.White,
                selectedContainerColor = Color(0xFF1B8A4E),
                selectedLabelColor = Color.White,
              ),
            )
          }
          items(SuvicharSource.entries) { src ->
            val accent = Color(src.accentHex)
            FilterChip(
              selected = selectedSource == src,
              onClick = { selectedSource = src },
              label = { Text(src.title, style = MaterialTheme.typography.labelMedium) },
              colors = FilterChipDefaults.filterChipColors(
                containerColor = Color.White,
                selectedContainerColor = accent,
                selectedLabelColor = Color.White,
              ),
            )
          }
        }
      }

      // Quotes List
      items(quotesToShow) { quote ->
        SuvicharQuoteCard(
          quote = quote,
          onShare = { shareQuote(quote) },
        )
      }

      item {
        OutlinedButton(
          onClick = { dayShift += 1 },
          modifier = Modifier
            .fillMaxWidth()
            .testTag("suvichar_refresh_quotes_btn"),
          shape = RoundedCornerShape(14.dp),
        ) {
          Icon(Icons.Default.Shuffle, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.size(6.dp))
          Text("Preview Next Day's Quotes (Auto-Changes Daily)")
        }
      }
    }
  }
}

@Composable
private fun SuvicharQuoteCard(
  quote: SuvicharQuote,
  onShare: () -> Unit,
) {
  val accent = Color(quote.source.accentHex)
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(20.dp),
    color = Color.White,
    border = BorderStroke(1.3.dp, accent.copy(alpha = 0.4f)),
    shadowElevation = 2.dp,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Surface(
            color = accent.copy(alpha = 0.12f),
            shape = RoundedCornerShape(50),
          ) {
            Text(
              text = quote.source.title,
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = accent,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
            )
          }
          Spacer(modifier = Modifier.height(3.dp))
          Text(
            text = "${quote.source.hindiTitle} · ${quote.reference}",
            style = MaterialTheme.typography.labelSmall,
            color = StarlightDim,
          )
        }
        IconButton(onClick = onShare) {
          Icon(
            imageVector = Icons.Default.Share,
            contentDescription = "Share ${quote.source.title} quote",
            tint = accent,
          )
        }
      }
      Text(
        text = "“${quote.originalText}”",
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = StarlightIvory,
      )
      HorizontalDivider(color = CelestialOutlineSubtle)
      Text(
        text = quote.englishMeaning,
        style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
        color = StarlightMuted,
      )
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = accent.copy(alpha = 0.08f),
      ) {
        Text(
          text = quote.hindiReflection,
          style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
          color = StarlightIvory,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        )
      }
    }
  }
}
