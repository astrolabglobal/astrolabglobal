package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.palmistry.BraceletLinesReading
import com.example.palmistry.BusinessVsJobVerdict
import com.example.palmistry.ChildrenLinesReading
import com.example.palmistry.LalKitabPalmistryReading
import com.example.palmistry.MarriageLinesReading
import com.example.ui.theme.CelestialOutlineSubtle
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BusinessVsJobVerdictCard(
  verdict: BusinessVsJobVerdict,
  showEn: Boolean,
  showHi: Boolean,
  modifier: Modifier = Modifier,
) {
  val (badgeText, badgeColor, badgeIcon) = when (verdict.recommendation.uppercase()) {
    "BUSINESS" -> Triple("BUSINESS RECOMMENDED · व्यापार श्रेष्ठ", Color(0xFF0B5D32), Icons.Default.BusinessCenter)
    "JOB" -> Triple("JOB RECOMMENDED · नौकरी श्रेष्ठ", Color(0xFF01579B), Icons.Default.Work)
    "HYBRID" -> Triple("JOB + BUSINESS / HYBRID · दोनों अनुकूल", Color(0xFF6A1B9A), Icons.Default.Verified)
    else -> Triple("NEEDS CLEARER PHOTO · स्पष्ट फ़ोटो आवश्यक", Color(0xFF9C3400), Icons.Default.Work)
  }

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(20.dp),
    color = Color.White,
    border = BorderStroke(1.8.dp, badgeColor.copy(alpha = 0.65f)),
    shadowElevation = 3.dp,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Box(
          modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(badgeColor),
          contentAlignment = Alignment.Center,
        ) {
          Icon(badgeIcon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = if (showEn) "Business vs Job Verdict · व्यापार या नौकरी" else "व्यापार या नौकरी निर्णय",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = badgeColor,
          )
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = badgeColor.copy(alpha = 0.12f),
          ) {
            Text(
              text = badgeText,
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
              color = badgeColor,
              modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
            )
          }
        }
      }

      // Score Bars
      ScoreBarRow(
        label = if (showHi && !showEn) "व्यापार अनुकूलता" else "Business / व्यापार",
        percent = verdict.businessScore,
        barColor = Color(0xFF0B5D32),
      )
      ScoreBarRow(
        label = if (showHi && !showEn) "नौकरी अनुकूलता" else "Job / नौकरी",
        percent = verdict.jobScore,
        barColor = Color(0xFF01579B),
      )

      if (showHi && verdict.headlineHi.isNotBlank()) {
        Text(
          text = verdict.headlineHi,
          style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
          color = StarlightIvory,
        )
      }
      if (showEn && verdict.headlineEn.isNotBlank()) {
        Text(
          text = verdict.headlineEn,
          style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
          color = StarlightMuted,
        )
      }

      HorizontalDivider(color = CelestialOutlineSubtle)

      if (showHi && verdict.reasoningHi.isNotBlank()) {
        Text(text = verdict.reasoningHi, style = MaterialTheme.typography.bodySmall, color = StarlightIvory)
      }
      if (showEn && verdict.reasoningEn.isNotBlank()) {
        Text(text = verdict.reasoningEn, style = MaterialTheme.typography.bodySmall, color = StarlightMuted)
      }

      val sectors = if (showHi && !showEn) verdict.bestSectorsHi else if (showEn && !showHi) verdict.bestSectorsEn else verdict.bestSectorsEn
      if (sectors.isNotEmpty()) {
        Text(
          text = if (showHi && !showEn) "सर्वश्रेष्ठ क्षेत्र:" else "Best Sectors · उपयुक्त क्षेत्र:",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
          color = badgeColor,
        )
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          sectors.forEachIndexed { idx, s ->
            val hiPair = verdict.bestSectorsHi.getOrNull(idx)
            val label = if (showEn && showHi && !hiPair.isNullOrBlank() && hiPair != s) "$s ($hiPair)" else s
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = badgeColor.copy(alpha = 0.08f),
              border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.35f)),
            ) {
              Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = StarlightIvory,
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ScoreBarRow(
  label: String,
  percent: Int,
  barColor: Color,
) {
  Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
        color = StarlightIvory,
      )
      Text(
        text = "$percent%",
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
        color = barColor,
      )
    }
    LinearProgressIndicator(
      progress = { (percent.coerceIn(0, 100)) / 100f },
      modifier = Modifier
        .fillMaxWidth()
        .height(8.dp)
        .clip(RoundedCornerShape(50)),
      color = barColor,
      trackColor = barColor.copy(alpha = 0.16f),
    )
  }
}

@Composable
fun MarriageLinesCard(
  reading: MarriageLinesReading,
  showEn: Boolean,
  showHi: Boolean,
  modifier: Modifier = Modifier,
) {
  val accent = Color(0xFFB83254)
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    color = Color.White,
    border = BorderStroke(1.4.dp, accent.copy(alpha = 0.45f)),
    shadowElevation = 2.dp,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
          modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(accent),
          contentAlignment = Alignment.Center,
        ) {
          Icon(Icons.Default.Favorite, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
        }
        Column {
          Text(
            text = if (showEn) "Marriage Lines (Vivah Rekha)" else "विवाह रेखा (Vivah Rekha)",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = accent,
          )
          if (showEn && showHi) {
            Text("विवाह व दांपत्य रेखा विश्लेषण", style = MaterialTheme.typography.labelSmall, color = StarlightMuted)
          }
        }
      }

      SubFieldBlock("Lines Seen · रेखा संख्या", reading.lineCountNoteEn, reading.lineCountNoteHi, showEn, showHi)
      HorizontalDivider(color = CelestialOutlineSubtle)
      SubFieldBlock("Timing · संभावित समय", reading.timingEstimateEn, reading.timingEstimateHi, showEn, showHi)
      HorizontalDivider(color = CelestialOutlineSubtle)
      SubFieldBlock("Harmony & Quality · गुण व सामंजस्य", reading.qualityAndHarmonyEn, reading.qualityAndHarmonyHi, showEn, showHi)
    }
  }
}

@Composable
fun ChildrenLinesCard(
  reading: ChildrenLinesReading,
  showEn: Boolean,
  showHi: Boolean,
  modifier: Modifier = Modifier,
) {
  val accent = Color(0xFF00796B)
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    color = Color.White,
    border = BorderStroke(1.4.dp, accent.copy(alpha = 0.45f)),
    shadowElevation = 2.dp,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
          modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(accent),
          contentAlignment = Alignment.Center,
        ) {
          Icon(Icons.Default.ChildCare, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
        }
        Column {
          Text(
            text = if (showEn) "Children Lines (Santan Rekha)" else "संतान रेखा (Santan Rekha)",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = accent,
          )
          if (showEn && showHi) {
            Text("संतान व पारिवारिक सुख संकेत", style = MaterialTheme.typography.labelSmall, color = StarlightMuted)
          }
        }
      }

      SubFieldBlock("Visibility & Lines · स्पष्टता व संकेत", reading.countAndVisibilityEn, reading.countAndVisibilityHi, showEn, showHi)
      HorizontalDivider(color = CelestialOutlineSubtle)
      SubFieldBlock("Vitality & Bond · ऊर्जा व संबंध", reading.vitalityAndBondEn, reading.vitalityAndBondHi, showEn, showHi)
    }
  }
}

@Composable
fun BraceletLinesCard(
  reading: BraceletLinesReading,
  showEn: Boolean,
  showHi: Boolean,
  modifier: Modifier = Modifier,
) {
  val accent = Color(0xFFD97706)
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    color = Color.White,
    border = BorderStroke(1.4.dp, accent.copy(alpha = 0.5f)),
    shadowElevation = 2.dp,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
          modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(accent),
          contentAlignment = Alignment.Center,
        ) {
          Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
        }
        Column {
          Text(
            text = if (showEn) "Wrist Bracelets (Manibandh / Rascettes)" else "मणिबंध रेखाएँ (Bracelets)",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = accent,
          )
          if (showEn && showHi) {
            Text("स्वास्थ्य, धन, यश और आयु की कलाई रेखाएँ", style = MaterialTheme.typography.labelSmall, color = StarlightMuted)
          }
        }
      }

      SubFieldBlock("Visible Rings · दृश्य वलय", reading.visibleRingsNoteEn, reading.visibleRingsNoteHi, showEn, showHi)
      RingBadgeRow("1st Ring · स्वास्थ्य व ऊर्जा", Color(0xFF0B5D32), reading.firstRingHealthEn, reading.firstRingHealthHi, showEn, showHi)
      RingBadgeRow("2nd Ring · धन व समृद्धि", Color(0xFFB45309), reading.secondRingWealthEn, reading.secondRingWealthHi, showEn, showHi)
      RingBadgeRow("3rd Ring · यश व प्रभाव", Color(0xFF1A237E), reading.thirdRingFameEn, reading.thirdRingFameHi, showEn, showHi)
      if (reading.fourthRingBlessingEn.isNotBlank() || reading.fourthRingBlessingHi.isNotBlank()) {
        RingBadgeRow("4th Ring · विशेष आयु व कृपा", Color(0xFF6A1B9A), reading.fourthRingBlessingEn, reading.fourthRingBlessingHi, showEn, showHi)
      }
    }
  }
}

@Composable
private fun RingBadgeRow(
  title: String,
  badgeColor: Color,
  en: String,
  hi: String,
  showEn: Boolean,
  showHi: Boolean,
) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(12.dp),
    color = badgeColor.copy(alpha = 0.06f),
    border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.25f)),
  ) {
    Column(
      modifier = Modifier.padding(10.dp),
      verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
        color = badgeColor,
      )
      if (showHi && hi.isNotBlank()) {
        Text(text = hi, style = MaterialTheme.typography.bodySmall, color = StarlightIvory)
      }
      if (showEn && en.isNotBlank()) {
        Text(text = en, style = MaterialTheme.typography.bodySmall, color = StarlightMuted)
      }
    }
  }
}

@Composable
fun LalKitabPalmistryCard(
  reading: LalKitabPalmistryReading,
  showEn: Boolean,
  showHi: Boolean,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(20.dp),
    color = Color(0xFF6E0D14),
    border = BorderStroke(1.8.dp, Color(0xFFFFD86B)),
    shadowElevation = 4.dp,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .background(
          Brush.verticalGradient(
            listOf(Color(0xFF7D1119), Color(0xFF4F090E)),
          ),
        )
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(1.5.dp, Color(0xFFC62828)),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Box(
            modifier = Modifier
              .size(34.dp)
              .clip(CircleShape)
              .background(Color(0xFFC62828)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(Icons.Default.MenuBook, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
          }
          Column {
            Text(
              text = "Lal Kitab Palmistry · लाल किताब हस्तरेखा",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
              color = Color(0xFFC62828),
            )
            Text(
              text = "हथेली में कुंडली के खाने, ऋण संकेत एवं सरल लाल किताब उपाय",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
              color = Color(0xFFC62828),
            )
          }
        }
      }

      if (showHi && reading.overviewHi.isNotBlank()) {
        Text(text = reading.overviewHi, style = MaterialTheme.typography.bodySmall, color = Color.White)
      }
      if (showEn && reading.overviewEn.isNotBlank()) {
        Text(text = reading.overviewEn, style = MaterialTheme.typography.bodySmall, color = Color(0xFFFDECEC))
      }

      // House Mappings (Khane 1-12 on palm)
      if (reading.houseHighlightsHi.isNotEmpty() || reading.houseHighlightsEn.isNotEmpty()) {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp),
          color = Color.White.copy(alpha = 0.12f),
          border = BorderStroke(1.dp, Color(0xFFFFD86B).copy(alpha = 0.45f)),
        ) {
          Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(
              text = if (showEn) "Palm House Map (Khane) · ग्रह व खाने" else "हथेली पर ग्रह व खाने",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              color = Color(0xFFFFD86B),
            )
            if (showHi) {
              reading.houseHighlightsHi.forEachIndexed { i, item ->
                Text(text = "• $item", style = MaterialTheme.typography.bodySmall, color = Color.White)
              }
            }
            if (showEn && showHi && reading.houseHighlightsHi.isNotEmpty() && reading.houseHighlightsEn.isNotEmpty()) {
              HorizontalDivider(color = Color.White.copy(alpha = 0.25f))
            }
            if (showEn) {
              reading.houseHighlightsEn.forEach { item ->
                Text(text = "• $item", style = MaterialTheme.typography.bodySmall, color = Color(0xFFFFF3E0))
              }
            }
          }
        }
      }

      // Karmic / Ancestral Rin
      if (reading.karmicRinEn.isNotBlank() || reading.karmicRinHi.isNotBlank()) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
          Text(
            text = if (showEn) "Karmic / Ancestral Rin Hints · ऋण संकेत" else "कर्म / पितृ ऋण संकेत",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = Color(0xFFFFD86B),
          )
          if (showHi && reading.karmicRinHi.isNotBlank()) {
            Text(text = reading.karmicRinHi, style = MaterialTheme.typography.bodySmall, color = Color.White)
          }
          if (showEn && reading.karmicRinEn.isNotBlank()) {
            Text(text = reading.karmicRinEn, style = MaterialTheme.typography.bodySmall, color = Color(0xFFFDECEC))
          }
        }
      }

      // Authentic Lal Kitab Upay / Remedies
      if (reading.remediesHi.isNotEmpty() || reading.remediesEn.isNotEmpty()) {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp),
          color = Color(0xFF0B5D32).copy(alpha = 0.85f),
          border = BorderStroke(1.dp, Color(0xFFFFD86B).copy(alpha = 0.55f)),
        ) {
          Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(
              text = if (showEn) "Traditional Lal Kitab Upay · लाल किताब उपाय" else "सरल लाल किताब उपाय (टोटके)",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              color = Color(0xFFFFE7A3),
            )
            if (showHi) {
              reading.remediesHi.forEachIndexed { idx, line ->
                Text(text = "${idx + 1}. $line", style = MaterialTheme.typography.bodySmall, color = Color.White)
              }
            }
            if (showEn && showHi && reading.remediesHi.isNotEmpty() && reading.remediesEn.isNotEmpty()) {
              HorizontalDivider(color = Color.White.copy(alpha = 0.25f))
            }
            if (showEn) {
              reading.remediesEn.forEachIndexed { idx, line ->
                Text(text = "${idx + 1}. $line", style = MaterialTheme.typography.bodySmall, color = Color(0xFFEAFBF0))
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SubFieldBlock(
  label: String,
  en: String,
  hi: String,
  showEn: Boolean,
  showHi: Boolean,
) {
  Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
      color = StarlightIvory,
    )
    if (showHi && hi.isNotBlank()) {
      Text(text = hi, style = MaterialTheme.typography.bodySmall, color = StarlightIvory)
    }
    if (showEn && en.isNotBlank()) {
      Text(text = en, style = MaterialTheme.typography.bodySmall, color = StarlightMuted)
    }
  }
}
