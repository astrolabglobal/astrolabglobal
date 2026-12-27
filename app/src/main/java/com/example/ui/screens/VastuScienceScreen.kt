package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.AmethystGlow
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.CelestialOutline
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.TrineTeal

@Composable
fun VastuScienceScreen(
  onBackHome: () -> Unit,
  onOpenKundli: () -> Unit,
  onOpenJaap: () -> Unit,
  onOpenVastuTreatment: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  BackHandler(enabled = true) {
    onBackHome()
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
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Top navigation bar
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          IconButton(
            onClick = onBackHome,
            modifier = Modifier.testTag("vastu_back_home_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back to Home",
              tint = ChampagneGold,
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Your Vehicle (Vastu)",
              style = MaterialTheme.typography.headlineMedium,
              color = StarlightIvory,
            )
            Text(
              text = "आपका वाहन — वास्तु विज्ञान",
              style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
              color = ChampagneGold,
            )
          }
          IconButton(
            onClick = onBackHome,
            modifier = Modifier.testTag("vastu_close_button"),
          ) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = "Close page",
              tint = StarlightMuted,
            )
          }
        }
      }

      // 1st Box: Vastu Slogan Card (English + Hindi)
      item {
        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .testTag("vastu_slogan_card"),
          shape = RoundedCornerShape(24.dp),
          shadowElevation = 4.dp,
          color = Color(0xFF2B1810),
          border = BorderStroke(1.5.dp, AntiqueBrass),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .background(
                Brush.verticalGradient(
                  colors = listOf(Color(0xFF3E2618), Color(0xFF24140C)),
                ),
              )
              .padding(horizontal = 20.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Box(
              modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(AntiqueBrass.copy(alpha = 0.28f)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Default.FormatQuote,
                contentDescription = "Vastu slogan",
                tint = Color(0xFFFFD86B),
                modifier = Modifier.size(28.dp),
              )
            }
            Surface(
              color = TrineTeal,
              shape = RoundedCornerShape(50),
            ) {
              Text(
                text = "VASTU VIBES · वास्तु ऊर्जा",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = Color(0xFFFFF8EE),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
              )
            }
            Text(
              text = "\"First you build your home and workplace, and then your home and workplace build you — according to Vastu vibes.\"",
              style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                lineHeight = 28.sp,
              ),
              color = Color(0xFFFFF8EE),
              textAlign = TextAlign.Center,
            )
            Text(
              text = "\"पहले आप अपना घर और कार्यस्थल बनाते हैं, और फिर आपका घर और कार्यस्थल वास्तु ऊर्जा (वाइब्स) के अनुसार आपको बनाते हैं।\"",
              style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.SemiBold,
                lineHeight = 23.sp,
              ),
              color = Color(0xFFFFE7C2),
              textAlign = TextAlign.Center,
            )
          }
        }
      }

      // Prominent Vastu Treatment CTA button
      item {
        Button(
          onClick = onOpenVastuTreatment,
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .testTag("vastu_treatment_top_btn"),
          shape = RoundedCornerShape(16.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = TrineTeal,
            contentColor = Color(0xFFFFF8EE),
          ),
          elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp),
        ) {
          Icon(Icons.Default.HomeWork, contentDescription = null, modifier = Modifier.size(22.dp))
          Spacer(Modifier.width(10.dp))
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = "Vastu Treatment",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            )
            Text(
              text = "वास्तु उपचार (मुख्य द्वार कंपास जाँच)",
              style = MaterialTheme.typography.labelSmall,
              color = Color(0xFFFFE7C2),
            )
          }
        }
      }

      // Photo 1: Shakti Chakra (16 Directions & Panchtatva)
      item {
        VastuPhotoCard(
          badge = "PHOTO 1 · SHAKTI CHAKRA",
          titleEn = "Shakti Chakra (16 Directions)",
          titleHi = "शक्ति चक्र (16 दिशाएँ और पंचतत्व)",
          testTag = "vastu_photo_shakti_chakra",
        ) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .aspectRatio(1f)
              .clip(RoundedCornerShape(16.dp))
              .background(Color.White),
          ) {
            Image(
              painter = painterResource(id = R.drawable.img_vastu_shakti_chakra_1797875958735),
              contentDescription = "Vastu Shakti Chakra showing 16 directions and five elements",
              modifier = Modifier.fillMaxSize(),
              contentScale = ContentScale.Crop,
            )
            // Crisp cardinal & intercardinal badges
            VastuBadgeChip("N · उत्तर", Color(0xFF1D4ED8), Modifier.align(Alignment.TopCenter).padding(top = 6.dp))
            VastuBadgeChip("S · दक्षिण", Color(0xFFDC2626), Modifier.align(Alignment.BottomCenter).padding(bottom = 6.dp))
            VastuBadgeChip("E · पूर्व", Color(0xFF15803D), Modifier.align(Alignment.CenterEnd).padding(end = 4.dp))
            VastuBadgeChip("W · पश्चिम", Color(0xFF475569), Modifier.align(Alignment.CenterStart).padding(start = 4.dp))
            VastuBadgeChip("NW · वायव्य", Color(0xFF334155), Modifier.align(Alignment.TopStart).padding(start = 6.dp, top = 26.dp))
            VastuBadgeChip("NE · ईशान", Color(0xFF0369A1), Modifier.align(Alignment.TopEnd).padding(end = 6.dp, top = 26.dp))
            VastuBadgeChip("SW · नैऋत्य", Color(0xFFB45309), Modifier.align(Alignment.BottomStart).padding(start = 6.dp, bottom = 26.dp))
            VastuBadgeChip("SE · आग्नेय", Color(0xFFC2410C), Modifier.align(Alignment.BottomEnd).padding(end = 6.dp, bottom = 26.dp))
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            ElementPill("Water · जल", Color(0xFF1D4ED8), Modifier.weight(1f))
            ElementPill("Air · वायु", Color(0xFF15803D), Modifier.weight(1f))
            ElementPill("Fire · अग्नि", Color(0xFFDC2626), Modifier.weight(1f))
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            ElementPill("Earth · पृथ्वी", Color(0xFFB45309), Modifier.weight(1f))
            ElementPill("Space · आकाश", Color(0xFF475569), Modifier.weight(1f))
          }
        }
      }

      // Photo 2: 8 Directional Devtas (Ashtadikpala)
      item {
        VastuPhotoCard(
          badge = "PHOTO 2 · ASHTADIKPALA",
          titleEn = "8 Directional Devtas (Vastu Mandala)",
          titleHi = "8 दिशाओं के देवता (अष्टदिकपाल)",
          testTag = "vastu_photo_8_devtas",
        ) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .aspectRatio(1f)
              .clip(RoundedCornerShape(16.dp))
              .background(Color.White),
          ) {
            Image(
              painter = painterResource(id = R.drawable.img_vastu_8_devtas_1797875959103),
              contentDescription = "Vastu Purusha Mandala displaying the 8 directional deities Ashtadikpala",
              modifier = Modifier.fillMaxSize(),
              contentScale = ContentScale.Crop,
            )
            // Crisp labels around the 8 lotus medallions + central Brahmasthan
            VastuBadgeChip("N · Kubera (कुबेर)", Color(0xFF0F766E), Modifier.align(Alignment.TopCenter).padding(top = 8.dp))
            VastuBadgeChip("NE · Ishaan (ईशान)", Color(0xFF0369A1), Modifier.align(Alignment.TopEnd).padding(end = 6.dp, top = 34.dp))
            VastuBadgeChip("NW · Vayu (वायु)", Color(0xFF334155), Modifier.align(Alignment.TopStart).padding(start = 6.dp, top = 34.dp))
            VastuBadgeChip("E · Indra / Surya", Color(0xFFB45309), Modifier.align(Alignment.CenterEnd).padding(end = 4.dp))
            VastuBadgeChip("W · Varuna (वरुण)", Color(0xFF1D4ED8), Modifier.align(Alignment.CenterStart).padding(start = 4.dp))
            VastuBadgeChip("SE · Agni (अग्नि)", Color(0xFFC2410C), Modifier.align(Alignment.BottomEnd).padding(end = 6.dp, bottom = 34.dp))
            VastuBadgeChip("SW · Nairuti (नैऋत्य)", Color(0xFF7C2D12), Modifier.align(Alignment.BottomStart).padding(start = 6.dp, bottom = 34.dp))
            VastuBadgeChip("S · Yama (यम)", Color(0xFF991B1B), Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp))
          }

          Surface(
            shape = RoundedCornerShape(10.dp),
            color = GoldContainer.copy(alpha = 0.7f),
            border = BorderStroke(1.dp, AntiqueBrass.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = "Center: Brahmasthan (ब्रह्मस्थान) — Sacred open energy source",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              color = StarlightIvory,
              textAlign = TextAlign.Center,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            )
          }
        }
      }

      // Photo 3: Tirupati Balaji Mandir Vastu Plan
      item {
        VastuPhotoCard(
          badge = "PHOTO 3 · TEMPLE VASTU PLAN",
          titleEn = "Tirupati Balaji Mandir Vastu Plan",
          titleHi = "तिरुपति बालाजी मंदिर वास्तु योजना",
          testTag = "vastu_photo_tirupati_plan",
        ) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .aspectRatio(4f / 3f)
              .clip(RoundedCornerShape(16.dp))
              .background(Color.White),
          ) {
            Image(
              painter = painterResource(id = R.drawable.img_vastu_tirupati_plan_1797875959162),
              contentDescription = "Bird's-eye isometric Vastu site plan of Tirupati Balaji Mandir with Pushkarini water tank in North-East, East-facing gopuram, golden Vimana sanctum, and Seven Hills in South-West",
              modifier = Modifier.fillMaxSize(),
              contentScale = ContentScale.Crop,
            )
            VastuBadgeChip("NE · Pushkarini Tank", Color(0xFF0E7490), Modifier.align(Alignment.TopEnd).padding(end = 8.dp, top = 8.dp))
            VastuBadgeChip("Center · Golden Vimana", Color(0xFFB45309), Modifier.align(Alignment.CenterStart).padding(start = 10.dp))
            VastuBadgeChip("SW · Seven Hills", Color(0xFF15803D), Modifier.align(Alignment.BottomStart).padding(start = 8.dp, bottom = 8.dp))
            VastuBadgeChip("East · Main Gopuram", Color(0xFF7C2D12), Modifier.align(Alignment.BottomEnd).padding(end = 8.dp, bottom = 8.dp))
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            ElementPill("NE: Water · जल", Color(0xFF0E7490), Modifier.weight(1f))
            ElementPill("E: Sunrise Entry", Color(0xFFB45309), Modifier.weight(1f))
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            ElementPill("SW: High Hills · सुरक्षा", Color(0xFF15803D), Modifier.weight(1f))
            ElementPill("Center: Sanctum", Color(0xFF7C2D12), Modifier.weight(1f))
          }
        }
      }

      // Bottom quick actions
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Button(
            onClick = onOpenVastuTreatment,
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 56.dp)
              .testTag("vastu_treatment_bottom_btn"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = TrineTeal, contentColor = Color(0xFFFFF8EE)),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp),
          ) {
            Icon(Icons.Default.HomeWork, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text(
              text = "Vastu Treatment / वास्तु उपचार",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Button(
              onClick = onOpenKundli,
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 52.dp)
                .testTag("vastu_open_kundli_btn"),
              shape = RoundedCornerShape(14.dp),
              colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold),
            ) {
              Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text("Your Kundli\nआपकी कुंडली", style = MaterialTheme.typography.labelMedium)
            }
            Button(
              onClick = onOpenJaap,
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 52.dp)
                .testTag("vastu_open_jaap_btn"),
              shape = RoundedCornerShape(14.dp),
              colors = ButtonDefaults.buttonColors(containerColor = AmethystGlow),
            ) {
              Icon(Icons.Default.SelfImprovement, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text("Jaap Videos\nजाप वीडियो", style = MaterialTheme.typography.labelMedium)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun VastuPhotoCard(
  badge: String,
  titleEn: String,
  titleHi: String,
  testTag: String,
  content: @Composable () -> Unit,
) {
  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .testTag(testTag),
    shape = RoundedCornerShape(22.dp),
    color = MidnightSurface,
    border = BorderStroke(1.2.dp, CelestialOutline),
    shadowElevation = 3.dp,
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Surface(
          color = GoldContainer,
          shape = RoundedCornerShape(50),
          border = BorderStroke(0.8.dp, AntiqueBrass.copy(alpha = 0.5f)),
        ) {
          Text(
            text = badge,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = ChampagneGold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
          )
        }
        Text(
          text = titleEn,
          style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
          color = StarlightIvory,
        )
        Text(
          text = titleHi,
          style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
          color = ChampagneGold,
        )
      }
      content()
    }
  }
}

@Composable
private fun VastuBadgeChip(
  text: String,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(8.dp),
    color = Color(0xEB23160E),
    border = BorderStroke(1.dp, Color(0xFFFFF3DC).copy(alpha = 0.85f)),
    shadowElevation = 2.dp,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Box(
        modifier = Modifier
          .size(6.dp)
          .clip(CircleShape)
          .background(accent),
      )
      Text(
        text = text,
        color = Color(0xFFFFF8EE),
        fontSize = 9.sp,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun ElementPill(
  text: String,
  color: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(8.dp),
    color = color.copy(alpha = 0.12f),
    border = BorderStroke(0.8.dp, color.copy(alpha = 0.45f)),
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
      color = color,
      textAlign = TextAlign.Center,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
    )
  }
}
