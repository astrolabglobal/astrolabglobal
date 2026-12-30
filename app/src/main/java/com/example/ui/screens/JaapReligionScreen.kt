package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.jaap.JaapSessionRecord
import com.example.jaap.JaapSlot
import com.example.ui.components.JaapDailyReminderScheduleCard
import com.example.ui.components.JaapSavedRecordsSection
import com.example.ui.theme.AmethystGlow
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.CelestialOutline
import com.example.ui.theme.CelestialOutlineSubtle
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.IndigoElevated
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.StarlightDim
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted
import kotlinx.coroutines.delay
import java.util.Calendar
import java.util.UUID

@Composable
fun JaapReligionScreen(
  onBackHome: () -> Unit,
  modifier: Modifier = Modifier,
  jaapRecords: List<JaapSessionRecord> = emptyList(),
  isClientDurationActive: Boolean = false,
  isParentMode: Boolean = false,
  remindersEnabled: Boolean = true,
  initialSlot: JaapSlot? = null,
  clientEmail: String = "",
  clientName: String = "",
  groupId: String = "",
  onToggleReminders: (Boolean) -> Unit = {},
  onSaveJaapRecord: (JaapSessionRecord) -> Unit = {},
  onDeleteJaapRecord: (String) -> Unit = {},
) {
  BackHandler(enabled = true) {
    onBackHome()
  }

  val context = LocalContext.current
  var selectedReligionName by rememberSaveable { mutableStateOf<String?>(null) }
  val selectedReligion = remember(selectedReligionName) {
    selectedReligionName?.let { name -> ReligionOption.entries.firstOrNull { it.name == name } }
  }
  var activeSlot by remember(initialSlot) {
    mutableStateOf(
      initialSlot ?: JaapSlot.autoForHour(Calendar.getInstance().get(Calendar.HOUR_OF_DAY)),
    )
  }
  var activeSession by remember { mutableStateOf<JaapVideoCategory?>(null) }
  var lastSession by remember { mutableStateOf<JaapVideoCategory?>(null) }
  var show108Tutorial by remember { mutableStateOf(false) }

  val filteredVideos = remember(selectedReligion) {
    if (selectedReligion == null) emptyList() else JaapVideoCatalog.forReligion(selectedReligion)
  }

  val buildAndSaveRecord: (
    sessionTitle: String,
    religionName: String,
    chantCount: Int,
    durationSeconds: Int,
    completed: Boolean,
    slotOverride: JaapSlot?,
  ) -> Unit = { title, religionName, chants, secs, completed, slotOverride ->
    val now = System.currentTimeMillis()
    val rec = JaapSessionRecord(
      id = UUID.randomUUID().toString(),
      clientEmail = clientEmail,
      clientName = clientName.ifBlank { clientEmail.substringBefore('@').ifBlank { "Client" } },
      groupId = groupId,
      dateIso = JaapSessionRecord.todayIso(now),
      timestampMillis = now,
      slot = slotOverride ?: activeSlot,
      religionName = religionName,
      sessionTitle = title,
      chantCount = chants,
      durationSeconds = secs,
      completed = completed,
    )
    onSaveJaapRecord(rec)
    Toast.makeText(
      context,
      "Saved in Jaap Records: $title (${rec.slot.labelEn})",
      Toast.LENGTH_SHORT,
    ).show()
  }

  val openYouTubeVideo: (JaapVideoCategory) -> Unit = { item ->
    runCatching {
      val intent = Intent(Intent.ACTION_VIEW, Uri.parse(item.youtubeSearchUrl))
      context.startActivity(intent)
    }.onFailure {
      Toast.makeText(
        context,
        "No browser or YouTube app available. Use the guided 2–3 min session inside the app.",
        Toast.LENGTH_LONG,
      ).show()
    }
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
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Header bar
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          IconButton(
            onClick = onBackHome,
            modifier = Modifier.testTag("jaap_back_home_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back to Front Page",
              tint = ChampagneGold,
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Burn Your Sanchit Paap Karmas (Jaap)",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = StarlightIvory,
            )
            Text(
              text = "अपने संचित पाप कर्म जलाएं (नाम जाप व सकारात्मक विचार)",
              style = MaterialTheme.typography.bodySmall,
              color = StarlightMuted,
            )
          }
          IconButton(
            onClick = onBackHome,
            modifier = Modifier.testTag("jaap_close_button"),
          ) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = "Close page",
              tint = StarlightMuted,
            )
          }
        }
      }

      // Daily 9:00 AM & 7:00 PM Jaap Link Reminders Card
      item {
        JaapDailyReminderScheduleCard(
          isClientDurationActive = isClientDurationActive,
          isParentMode = isParentMode,
          remindersEnabled = remindersEnabled,
          activeSlot = activeSlot,
          clientName = clientName,
          onSelectSlot = { activeSlot = it },
          onToggleReminders = onToggleReminders,
          onOpenSlotSession = { slot ->
            activeSlot = slot
            val target = lastSession
              ?: filteredVideos.firstOrNull()
              ?: JaapVideoCatalog.forReligion(selectedReligion ?: ReligionOption.HINDU).firstOrNull()
            activeSession = target
          },
        )
      }

      // Gurbani Quote + Unique 18-Part / 108-Chant Animated Hand Jaap Tutorial CTA
      item {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = Color(0xFF1A1038),
          border = BorderStroke(1.5.dp, Color(0xFFFFD54F)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = "ਨਾਨਕ ਦੁਖੀਆ ਸਭੁ ਸੰਸਾਰੁ ॥ ਸੋ ਸੁਖੀਆ ਜਿਸੁ ਨਾਮੁ ਅਧਾਰੁ ॥",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
              color = Color(0xFFFFD54F),
              textAlign = TextAlign.Center,
            )
            Text(
              text = "Nanak Dukhiya Sabh Sansaar, So Sukhiya Jis Naam Aadhaar",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
              color = Color.White,
              textAlign = TextAlign.Center,
            )
            Button(
              onClick = { show108Tutorial = true },
              colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFFFD54F),
                contentColor = Color(0xFF1A1000),
              ),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("jaap_open_108_tutorial_button"),
            ) {
              Icon(Icons.Default.TouchApp, contentDescription = null, modifier = Modifier.size(20.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "Unique 108-Chant Hand Jaap Tutorial (18 Parts/Hand)",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                textAlign = TextAlign.Center,
              )
            }
          }
        }
      }

      // Serene Banner
      item {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(24.dp),
          shadowElevation = 4.dp,
          color = ChampagneGold,
        ) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(190.dp),
          ) {
            Image(
              painter = painterResource(id = R.drawable.img_sacred_jaap_banner_1797840800514),
              contentDescription = "Sacred glowing lamp with concentric light ripples over calm water",
              modifier = Modifier.fillMaxSize(),
              contentScale = ContentScale.Crop,
            )
            Box(
              modifier = Modifier
                .fillMaxSize()
                .background(
                  Brush.verticalGradient(
                    colors = listOf(Color(0x282B1810), Color(0xDC2B1810)),
                  ),
                ),
            )
            Column(
              modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(18.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Surface(
                color = AmethystGlow,
                shape = RoundedCornerShape(50),
              ) {
                Text(
                  text = "2–3 MIN GUIDED & VIDEO SESSIONS",
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                  color = Color(0xFFFFF8EE),
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
              }
              Text(
                text = "Choose Your Religion / Path",
                style = MaterialTheme.typography.displaySmall,
                color = Color(0xFFFFF8EE),
              )
              Text(
                text = "अपना धर्म चुनें और 2–3 मिनट के जाप / सकारात्मक वीडियो देखें",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFFFE7C2),
              )
            }
          }
        }
      }

      // Question prompt
      item {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = "What is your religion?",
            style = MaterialTheme.typography.titleLarge,
            color = StarlightIvory,
          )
          Text(
            text = "आपका धर्म क्या है? (चुनें — उसी अनुसार 2–3 मिनट के वीडियो दिखेंगे)",
            style = MaterialTheme.typography.bodyMedium,
            color = StarlightMuted,
          )
        }
      }

      // 5 Religion options
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          ReligionOption.entries.forEach { option ->
            val selected = selectedReligion == option
            Surface(
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 60.dp)
                .clip(RoundedCornerShape(16.dp))
                .clickable { selectedReligionName = option.name }
                .testTag("religion_option_${option.name.lowercase()}"),
              shape = RoundedCornerShape(16.dp),
              color = if (selected) option.containerColor else MidnightSurface,
              border = BorderStroke(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) option.accentColor else CelestialOutlineSubtle,
              ),
              shadowElevation = if (selected) 3.dp else 1.dp,
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                val previewPainter = if (LocalInspectionMode.current) {
                  painterResource(option.personDrawableRes)
                } else null
                AsyncImage(
                  model = option.personDrawableRes,
                  contentDescription = "${option.labelEn} practitioner chanting peacefully",
                  placeholder = previewPainter,
                  error = previewPainter,
                  contentScale = ContentScale.Crop,
                  modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(14.dp)),
                )
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "${option.labelEn} / ${option.labelHi}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = StarlightIvory,
                  )
                  Text(
                    text = "${option.subtitleEn} · ${option.subtitleHi}",
                    style = MaterialTheme.typography.labelSmall,
                    color = StarlightMuted,
                  )
                }
                if (selected) {
                  Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Selected",
                    tint = option.accentColor,
                    modifier = Modifier.size(22.dp),
                  )
                }
              }
            }
          }
        }
      }

      // Dynamic video list header
      if (selectedReligion != null) {
        item {
          AnimatedVisibility(visible = true) {
            Column(
              modifier = Modifier.padding(top = 6.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              val isOthers = selectedReligion == ReligionOption.OTHERS
              Text(
                text = if (isOthers) {
                  "2–3 Min Positive Affirmation Videos"
                } else {
                  "2–3 Min ${selectedReligion.labelEn} Jaap Videos"
                },
                style = MaterialTheme.typography.titleLarge,
                color = StarlightIvory,
              )
              Text(
                text = if (isOthers) {
                  "सकारात्मक विचार (Positive Affirmations) के 2–3 मिनट के वीडियो और अभ्यास"
                } else {
                  "${selectedReligion.labelHi} धर्म के 2–3 मिनट के जाप वीडियो और निर्देशित अभ्यास"
                },
                style = MaterialTheme.typography.bodySmall,
                color = selectedReligion.accentColor,
              )
            }
          }
        }

        items(filteredVideos, key = { it.id }) { item ->
          JaapVideoCard(
            item = item,
            onStartGuided = { activeSession = item },
            onWatchYouTube = { openYouTubeVideo(item) },
          )
        }
      } else {
        item {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = IndigoElevated.copy(alpha = 0.7f),
            border = BorderStroke(1.dp, CelestialOutlineSubtle),
          ) {
            Row(
              modifier = Modifier.padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = Icons.Default.SelfImprovement,
                contentDescription = null,
                tint = ChampagneGold,
                modifier = Modifier.size(24.dp),
              )
              Text(
                text = "Tap any option above (1–5) to unlock 2–3 minute Jaap videos. If you select 'Others', positive affirmation videos will appear.\nऊपर 1–5 में से अपना विकल्प चुनें; 'अन्य' चुनने पर सकारात्मक विचार वीडियो दिखाई देंगे।",
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                color = StarlightMuted,
              )
            }
          }
        }
      }

      // Saved Full Jaap Record Log right inside the Jaap section
      item {
        JaapSavedRecordsSection(
          records = jaapRecords,
          onDeleteRecord = onDeleteJaapRecord,
        )
      }

      item {
        OutlinedButton(
          onClick = onBackHome,
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("jaap_return_front_btn"),
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, CelestialOutline),
        ) {
          Text(
            text = "Back to Front Page / मुख्य पृष्ठ पर वापस जाएं",
            color = ChampagneGold,
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }
    }
  }

  activeSession?.let { session ->
    GuidedJaapPlayerDialog(
      session = session,
      slot = activeSlot,
      onWatchYouTube = { openYouTubeVideo(session) },
      onSaveRecord = { chants, elapsedSecs, completed ->
        buildAndSaveRecord(
          session.titleEn,
          session.religion.labelEn,
          chants,
          elapsedSecs,
          completed,
          activeSlot,
        )
      },
      onOpen108Tutorial = {
        lastSession = session
        activeSession = null
        show108Tutorial = true
      },
      onDismiss = {
        lastSession = session
        activeSession = null
      },
    )
  }

  if (show108Tutorial) {
    com.example.ui.components.Unique108JaapTutorialDialog(
      onDismiss = { show108Tutorial = false },
      onSaveChantRecord = { chantCount ->
        buildAndSaveRecord(
          "108 Natural Hand-Count Naam Jaap",
          selectedReligion?.labelEn ?: "Universal",
          chantCount,
          chantCount * 2,
          chantCount >= 108,
          activeSlot,
        )
      },
      onOpenGuidedJaap = {
        show108Tutorial = false
        val target = lastSession
          ?: filteredVideos.firstOrNull()
          ?: JaapVideoCatalog.forReligion(selectedReligion ?: ReligionOption.HINDU).firstOrNull()
        activeSession = target
      },
    )
  }
}

@Composable
private fun JaapVideoCard(
  item: JaapVideoCategory,
  onStartGuided: () -> Unit,
  onWatchYouTube: () -> Unit,
) {
  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("jaap_video_card_${item.id}"),
    shape = RoundedCornerShape(20.dp),
    color = MidnightSurface,
    border = BorderStroke(1.2.dp, item.religion.accentColor.copy(alpha = 0.4f)),
    shadowElevation = 2.dp,
  ) {
    Column(
      modifier = Modifier.padding(15.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      val cardPreviewPainter = if (LocalInspectionMode.current) {
        painterResource(item.religion.personDrawableRes)
      } else null
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(145.dp)
          .clip(RoundedCornerShape(14.dp)),
      ) {
        AsyncImage(
          model = item.religion.personDrawableRes,
          contentDescription = "${item.religion.labelEn} real person performing ${item.titleEn}",
          placeholder = cardPreviewPainter,
          error = cardPreviewPainter,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Surface(
          color = Color(0xCC1B8A4E),
          shape = RoundedCornerShape(50),
          modifier = Modifier
            .align(Alignment.TopEnd)
            .padding(8.dp),
        ) {
          Text(
            text = "ACTIVE VOICE · REAL PERSON",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
            color = Color.White,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }
      }

      // Category & duration badges
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          color = item.religion.containerColor,
          shape = RoundedCornerShape(50),
        ) {
          Text(
            text = "${item.categoryBadgeEn} · ${item.categoryBadgeHi}",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = item.religion.accentColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
        Surface(
          color = GoldContainer,
          shape = RoundedCornerShape(50),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = Icons.Default.Timer,
              contentDescription = null,
              tint = ChampagneGold,
              modifier = Modifier.size(14.dp),
            )
            Text(
              text = item.durationLabel,
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = ChampagneGold,
            )
          }
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
          text = item.titleEn,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = StarlightIvory,
        )
        Text(
          text = item.titleHi,
          style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
          color = item.religion.accentColor,
        )
      }

      Text(
        text = item.descriptionEn,
        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
        color = StarlightIvory,
      )
      Text(
        text = item.descriptionHi,
        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
        color = StarlightMuted,
      )

      // Action buttons: Watch on YouTube + Guided In-App Player
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Button(
          onClick = onWatchYouTube,
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .testTag("watch_youtube_${item.id}"),
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(containerColor = item.religion.accentColor),
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
        ) {
          Icon(Icons.Default.Videocam, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(5.dp))
          Text(
            text = "Watch Video\nवीडियो देखें",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            textAlign = TextAlign.Center,
          )
          Spacer(Modifier.width(4.dp))
          Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
        }

        OutlinedButton(
          onClick = onStartGuided,
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .testTag("guided_timer_${item.id}"),
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.2.dp, item.religion.accentColor),
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
        ) {
          Icon(
            Icons.Default.PlayArrow,
            contentDescription = null,
            tint = item.religion.accentColor,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(4.dp))
          Text(
            text = "Start Guided\nअभ्यास शुरू करें",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = item.religion.accentColor,
            textAlign = TextAlign.Center,
          )
        }
      }
    }
  }
}

@Composable
private fun GuidedJaapPlayerDialog(
  session: JaapVideoCategory,
  slot: JaapSlot,
  onWatchYouTube: () -> Unit,
  onSaveRecord: (chantCount: Int, elapsedSeconds: Int, completed: Boolean) -> Unit,
  onOpen108Tutorial: () -> Unit,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val isPreview = LocalInspectionMode.current
  var remainingSeconds by remember(session.id) { mutableIntStateOf(session.durationSeconds) }
  var isRunning by remember(session.id) { mutableStateOf(true) }
  var isAudioEnabled by remember(session.id) { mutableStateOf(true) }
  var repeatCount by remember(session.id) { mutableIntStateOf(0) }
  var recordSaved by remember(session.id) { mutableStateOf(false) }
  var ttsReady by remember { mutableStateOf(false) }
  val ttsRef = remember { mutableStateOf<TextToSpeech?>(null) }

  val handStep = remember(repeatCount) {
    val chantNum = if (repeatCount <= 0) 1 else ((repeatCount - 1) % 108) + 1
    com.example.ui.components.Unique108JaapEngine.stepForChant(chantNum)
  }

  // Activate gentle chanting / guidance audio by default (safe across devices without TTS voices)
  DisposableEffect(isPreview) {
    if (!isPreview) {
      val engine = runCatching {
        TextToSpeech(context) { status ->
          ttsReady = (status == TextToSpeech.SUCCESS)
        }
      }.getOrNull()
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

  // Speak chant gently when opened and every 6 seconds while running & unmuted
  LaunchedEffect(session.id, isAudioEnabled, isRunning, ttsReady) {
    val tts = ttsRef.value
    if (tts == null || !isAudioEnabled || !isRunning || !ttsReady) {
      runCatching { tts?.stop() }
      return@LaunchedEffect
    }
    runCatching {
      val hiLocale = java.util.Locale.forLanguageTag("hi-IN")
      val res = tts.setLanguage(hiLocale)
      val useHi = (res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED)
      if (!useHi) {
        tts.setLanguage(java.util.Locale.forLanguageTag("en-IN"))
      }
      tts.setSpeechRate(0.86f)
      val speechLine = if (useHi) session.chantHindi.ifBlank { session.chantPrimary } else session.chantMeaningEn.ifBlank { session.titleEn }
      tts.speak("${session.titleEn}. $speechLine", TextToSpeech.QUEUE_FLUSH, null, "guided_jaap_${session.id}_start")
    }
    var beat = 1
    while (isRunning && isAudioEnabled) {
      delay(5_500L)
      if (!isRunning || !isAudioEnabled) break
      runCatching {
        val hiCheck = tts.voice?.locale?.language == "hi"
        val chantPhrase = if (hiCheck) session.chantHindi.ifBlank { session.chantPrimary } else session.chantMeaningEn.ifBlank { session.chantPrimary }
        tts.speak(chantPhrase, TextToSpeech.QUEUE_FLUSH, null, "guided_jaap_${session.id}_$beat")
      }
      beat += 1
    }
  }

  LaunchedEffect(isRunning, remainingSeconds) {
    if (isRunning && remainingSeconds > 0) {
      delay(1000L)
      remainingSeconds -= 1
      if (remainingSeconds == 0) {
        isRunning = false
        if (!recordSaved) {
          onSaveRecord(repeatCount.coerceAtLeast(1), session.durationSeconds, true)
          recordSaved = true
        }
      }
    }
  }

  val progress = (session.durationSeconds - remainingSeconds).toFloat() /
    session.durationSeconds.coerceAtLeast(1).toFloat()
  val mins = remainingSeconds / 60
  val secs = remainingSeconds % 60
  val formattedTime = "%02d:%02d".format(mins, secs)

  val infiniteTransition = rememberInfiniteTransition(label = "jaap_pulse")
  val pulse by infiniteTransition.animateFloat(
    initialValue = 0.9f,
    targetValue = 1.08f,
    animationSpec = infiniteRepeatable(
      animation = tween(2600, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "pulse_scale",
  )

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(
      usePlatformDefaultWidth = false,
      dismissOnBackPress = true,
      dismissOnClickOutside = false,
    ),
  ) {
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp)
        .widthIn(max = 520.dp),
      shape = RoundedCornerShape(24.dp),
      color = MidnightSurface,
      border = BorderStroke(1.5.dp, session.religion.accentColor),
      shadowElevation = 8.dp,
    ) {
      Column(
        modifier = Modifier
          .verticalScroll(rememberScrollState())
          .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = session.titleEn,
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = StarlightIvory,
            )
            Text(
              text = session.titleHi,
              style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
              color = session.religion.accentColor,
            )
          }
          IconButton(
            onClick = { isAudioEnabled = !isAudioEnabled },
            modifier = Modifier.testTag("guided_jaap_audio_toggle_button"),
          ) {
            Icon(
              imageVector = if (isAudioEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
              contentDescription = if (isAudioEnabled) "Mute chanting audio" else "Unmute chanting audio",
              tint = if (isAudioEnabled) Color(0xFF69F0AE) else StarlightMuted,
            )
          }
          IconButton(
            onClick = {
              runCatching { ttsRef.value?.stop() }
              onDismiss()
            },
          ) {
            Icon(Icons.Default.Close, contentDescription = "Close guided session", tint = StarlightMuted)
          }
        }

        // Real-Person Animated Jaap Stage with Active Voice Indicator
        val stagePreviewPainter = if (LocalInspectionMode.current) {
          painterResource(session.religion.personDrawableRes)
        } else null
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(210.dp)
            .clip(RoundedCornerShape(18.dp)),
        ) {
          AsyncImage(
            model = session.religion.personDrawableRes,
            contentDescription = "${session.religion.labelEn} practitioner chanting ${session.titleEn}",
            placeholder = stagePreviewPainter,
            error = stagePreviewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
              .fillMaxSize()
              .graphicsLayer {
                val scale = if (isRunning) pulse else 1f
                scaleX = scale
                scaleY = scale
              },
          )
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(
                Brush.verticalGradient(
                  listOf(Color(0x22000000), Color(0xBB1A0E08)),
                ),
              ),
          )
          Surface(
            color = if (isAudioEnabled && isRunning) Color(0xDD1B8A4E) else Color(0xCC5C3522),
            shape = RoundedCornerShape(50),
            modifier = Modifier
              .align(Alignment.TopStart)
              .padding(10.dp),
          ) {
            Text(
              text = if (isAudioEnabled && isRunning) "🔊 Active Voice ON · आवाज़ चालू" else "🔇 Voice Paused · आवाज़ बंद",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = Color.White,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
          Row(
            modifier = Modifier
              .align(Alignment.BottomCenter)
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column {
              Text(
                text = formattedTime,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = Color(0xFFFFD54F),
              )
              Text(
                text = if (remainingSeconds == 0) "Completed / पूर्ण" else if (isRunning) "Chant gently / शांत मन से" else "Paused / रुका हुआ",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
              )
            }
            Box(
              modifier = Modifier.size(64.dp),
              contentAlignment = Alignment.Center,
            ) {
              val accent = session.religion.accentColor
              Canvas(modifier = Modifier.fillMaxSize()) {
                val strokePx = 6.dp.toPx()
                val radius = (size.minDimension - strokePx) / 2f
                drawCircle(
                  color = Color.White.copy(alpha = 0.25f),
                  radius = radius,
                  style = Stroke(width = strokePx),
                )
                drawArc(
                  color = accent,
                  startAngle = -90f,
                  sweepAngle = 360f * progress,
                  useCenter = false,
                  style = Stroke(width = strokePx, cap = StrokeCap.Round),
                )
              }
              Text(
                text = "${(progress * 100).toInt()}%",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
              )
            }
          }
        }

        // Chant / Affirmation text
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(16.dp),
          color = session.religion.containerColor.copy(alpha = 0.7f),
          border = BorderStroke(1.dp, session.religion.accentColor.copy(alpha = 0.3f)),
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = session.chantPrimary,
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, lineHeight = 22.sp),
              color = StarlightIvory,
              textAlign = TextAlign.Center,
            )
            Text(
              text = session.chantHindi,
              style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
              color = StarlightMuted,
              textAlign = TextAlign.Center,
            )
            Text(
              text = session.chantMeaningEn,
              style = MaterialTheme.typography.labelSmall,
              color = StarlightDim,
              textAlign = TextAlign.Center,
            )
          }
        }

        // Tap-to-count Jaap counter + live 108-Hand-Count step sync
        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable { repeatCount += 1 }
            .testTag("jaap_counter_tap"),
          color = GoldContainer,
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, AntiqueBrass.copy(alpha = 0.5f)),
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
          ) {
            Row(
              horizontalArrangement = Arrangement.Center,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(Icons.Default.TouchApp, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(20.dp))
              Spacer(Modifier.width(8.dp))
              Text(
                text = "Tap to Count / गिनें: $repeatCount",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = ChampagneGold,
              )
            }
            Text(
              text = "${handStep.hand.labelEn} · Part #${handStep.partOnHand} (${handStep.partNameEn}) · Cycle ${handStep.cycleNumber}/3",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
              color = Color(0xFF69F0AE),
              textAlign = TextAlign.Center,
            )
          }
        }

        // Controls
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Button(
            onClick = {
              if (remainingSeconds == 0) {
                remainingSeconds = session.durationSeconds
                isRunning = true
              } else {
                isRunning = !isRunning
              }
            },
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = session.religion.accentColor),
          ) {
            Icon(
              imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
              contentDescription = null,
              modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
              text = when {
                remainingSeconds == 0 -> "Restart"
                isRunning -> "Pause"
                else -> "Resume"
              },
            )
          }
          OutlinedButton(
            onClick = {
              isRunning = false
              remainingSeconds = session.durationSeconds
              repeatCount = 0
            },
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, CelestialOutline),
          ) {
            Icon(Icons.Default.Refresh, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Reset", color = ChampagneGold)
          }
        }

        // Save current Jaap session directly into the client's full Jaap Record log
        Button(
          onClick = {
            val elapsed = (session.durationSeconds - remainingSeconds).coerceAtLeast(1)
            onSaveRecord(repeatCount.coerceAtLeast(1), elapsed, remainingSeconds == 0)
            recordSaved = true
          },
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("guided_jaap_save_record_button"),
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = if (recordSaved) Color(0xFF1B8A4E) else Color(0xFF0288D1),
            contentColor = Color.White,
          ),
        ) {
          Icon(Icons.Default.BookmarkAdded, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text(
            text = if (recordSaved) {
              "Saved in Jaap Records (${slot.labelEn}) ✓"
            } else {
              "Save Jaap Record (${slot.labelEn})"
            },
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
            textAlign = TextAlign.Center,
          )
        }

        // Direct link to play the connected 108 Hand-Count Naam Jaap Tutorial video
        Button(
          onClick = {
            runCatching { ttsRef.value?.stop() }
            onOpen108Tutorial()
          },
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("guided_jaap_open_108_tutorial_button"),
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFFFFD54F),
            contentColor = Color(0xFF1A1000),
          ),
        ) {
          Icon(Icons.Default.SelfImprovement, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text(
            text = "108 Hand-Count Naam Jaap Tutorial",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
            textAlign = TextAlign.Center,
          )
        }

        OutlinedButton(
          onClick = onWatchYouTube,
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, session.religion.accentColor.copy(alpha = 0.6f)),
        ) {
          Icon(Icons.Default.OpenInNew, contentDescription = null, tint = session.religion.accentColor, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(6.dp))
          Text(
            text = "Open 2–3 Min Video on YouTube / यूट्यूब वीडियो खोलें",
            color = session.religion.accentColor,
            style = MaterialTheme.typography.labelMedium,
          )
        }
      }
    }
  }
}
