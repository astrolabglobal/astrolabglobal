package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.astrology.ChakraActivationCalculator
import com.example.astrology.ChakraResult
import com.example.ui.AstroUiState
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
import com.example.ui.theme.TrineTeal

@Composable
fun ChakrasScreen(
  uiState: AstroUiState,
  onSelectChart: (Long) -> Unit,
  onBackHome: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val report = remember(uiState.activeChart) {
    ChakraActivationCalculator.calculate(uiState.activeChart)
  }

  // Display top-to-bottom visually (Crown -> Root) OR Root -> Crown?
  // Crown (7) to Root (1) matches the human body chakra energy column!
  val displayOrder = remember(report.chakras) { report.chakras.sortedByDescending { it.index } }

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
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Header
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Box(
            modifier = Modifier
              .size(44.dp)
              .clip(CircleShape)
              .background(GoldContainer),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Default.Spa,
              contentDescription = "7 Chakras Activation",
              tint = ChampagneGold,
              modifier = Modifier.size(24.dp),
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "7 Chakras %",
              style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
              color = StarlightIvory,
            )
            Text(
              text = "कुंडली के अनुसार 7 चक्रों की सक्रियता (%)",
              style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
              color = ChampagneGold,
            )
          }
          IconButton(
            onClick = onBackHome,
            modifier = Modifier.testTag("chakras_close_button"),
          ) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = "Close page",
              tint = StarlightMuted,
            )
          }
        }
      }

      // Saved Kundli quick switcher (if user has saved charts)
      if (uiState.savedCharts.isNotEmpty()) {
        item {
          LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            item {
              val isCurrentSky = uiState.activeChartMeta.isCurrentSky
              FilterChip(
                selected = isCurrentSky,
                onClick = { onSelectChart(-1L) },
                label = { Text("Current Sky") },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = ChampagneGold,
                  selectedLabelColor = Color.White,
                ),
                modifier = Modifier.heightIn(min = 48.dp),
              )
            }
            items(uiState.savedCharts, key = { it.id }) { chartMeta ->
              val selected = uiState.activeChartMeta.id == chartMeta.id
              FilterChip(
                selected = selected,
                onClick = { onSelectChart(chartMeta.id) },
                label = { Text(chartMeta.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = ChampagneGold,
                  selectedLabelColor = Color.White,
                ),
                modifier = Modifier.heightIn(min = 48.dp),
              )
            }
          }
        }
      }

      // Overall Chakra Summary Card
      item {
        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .testTag("chakras_summary_card"),
          shape = RoundedCornerShape(22.dp),
          color = Color(0xFF2B1810),
          border = BorderStroke(1.4.dp, AntiqueBrass),
          shadowElevation = 4.dp,
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .background(
                Brush.verticalGradient(
                  colors = listOf(Color(0xFF3E2618), Color(0xFF24140C)),
                ),
              )
              .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = report.chartName,
                  style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                  color = Color(0xFFFFF8EE),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = "Overall Chakra Alignment · ${report.zodiacSystemLabel}",
                  style = MaterialTheme.typography.labelSmall,
                  color = Color(0xFFFFE7C2),
                )
              }
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = AntiqueBrass,
              ) {
                Text(
                  text = "${report.averagePercent}%",
                  style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                  color = Color(0xFFFFF8EE),
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                )
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              SummaryHighlightPill(
                label = "Strongest · सबसे प्रबल",
                value = "${report.strongestChakra.sanskritName} (${report.strongestChakra.activePercent}%)",
                accent = Color(0xFF6EE7B7),
                modifier = Modifier.weight(1f),
              )
              SummaryHighlightPill(
                label = "Needs Focus · ध्यान दें",
                value = "${report.weakestChakra.sanskritName} (${report.weakestChakra.activePercent}%)",
                accent = Color(0xFFFCD34D),
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }

      // 7 Chakra Cards (Crown 7 -> Root 1)
      items(displayOrder, key = { it.index }) { chakra ->
        ChakraPercentCard(chakra = chakra)
      }

      // Disclaimer note
      item {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(14.dp),
          color = IndigoElevated.copy(alpha = 0.7f),
          border = BorderStroke(1.dp, CelestialOutlineSubtle),
        ) {
          Text(
            text = "Note: Each chakra percentage is calculated dynamically from planetary dignity, house placement (Bhava), degree maturity, and aspects in the selected Kundli.\nनोट: प्रत्येक चक्र का प्रतिशत चयनित कुंडली के ग्रह बल, भाव स्थिति, अंश और दृष्टियों के आधार पर निकाला गया है।",
            style = MaterialTheme.typography.labelSmall.copy(lineHeight = 17.sp),
            color = StarlightMuted,
            modifier = Modifier.padding(12.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun SummaryHighlightPill(
  label: String,
  value: String,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(12.dp),
    color = Color(0x28FFFFFF),
    border = BorderStroke(0.8.dp, accent.copy(alpha = 0.6f)),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Text(
        text = label,
        fontSize = 9.5.sp,
        fontWeight = FontWeight.SemiBold,
        color = accent,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = value,
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
        color = Color(0xFFFFF8EE),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun ChakraPercentCard(chakra: ChakraResult) {
  val accent = Color(chakra.colorHex)
  val animatedFraction by animateFloatAsState(
    targetValue = (chakra.activePercent / 100f).coerceIn(0.05f, 1f),
    animationSpec = tween(durationMillis = 550),
    label = "chakra_bar_${chakra.index}",
  )

  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("chakra_card_${chakra.index}"),
    shape = RoundedCornerShape(18.dp),
    color = MidnightSurface,
    border = BorderStroke(1.2.dp, accent.copy(alpha = 0.42f)),
    shadowElevation = 2.dp,
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        // Color lotus number badge
        Box(
          modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(accent),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "${chakra.index}",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "${chakra.sanskritName} · ${chakra.englishName}",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = StarlightIvory,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = "${chakra.hindiName} · ${chakra.elementEn} (${chakra.elementHi}) · ${chakra.bijaMantra}",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = accent.copy(alpha = 0.14f),
          border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
        ) {
          Text(
            text = "${chakra.activePercent}%",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = accent,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }

      // Animated Activation Progress Bar
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(12.dp)
          .clip(RoundedCornerShape(50))
          .background(accent.copy(alpha = 0.14f)),
      ) {
        Box(
          modifier = Modifier
            .fillMaxHeight()
            .fillMaxWidth(animatedFraction)
            .clip(RoundedCornerShape(50))
            .background(
              Brush.horizontalGradient(
                colors = listOf(accent.copy(alpha = 0.78f), accent),
              ),
            ),
        )
      }

      // Status + ruling planetary positions
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "${chakra.statusEn} · ${chakra.statusHi}",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
          color = accent,
        )
      }

      Surface(
        shape = RoundedCornerShape(10.dp),
        color = IndigoElevated.copy(alpha = 0.65f),
        border = BorderStroke(0.8.dp, CelestialOutlineSubtle),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          Text(
            text = "Primary: ${chakra.primaryReason}",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = StarlightIvory,
          )
          Text(
            text = "Support: ${chakra.secondaryReason}",
            style = MaterialTheme.typography.labelSmall,
            color = StarlightMuted,
          )
        }
      }

      // Balancing Tip
      Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Icon(
          imageVector = Icons.Default.SelfImprovement,
          contentDescription = null,
          tint = TrineTeal,
          modifier = Modifier.size(16.dp).padding(top = 1.dp),
        )
        Text(
          text = "${chakra.balanceTipEn}\n${chakra.balanceTipHi}",
          style = MaterialTheme.typography.labelSmall.copy(lineHeight = 16.sp),
          color = StarlightMuted,
        )
      }
    }
  }
}
