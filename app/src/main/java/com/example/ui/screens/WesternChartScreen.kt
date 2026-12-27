package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.astrology.BirthChartMeta
import com.example.astrology.ChartAspect
import com.example.astrology.EphemerisEngine
import com.example.astrology.HouseSystem
import com.example.astrology.PlanetPosition
import com.example.astrology.ZodiacSystem
import com.example.ui.AstroUiState
import com.example.ui.components.AspectRowItem
import com.example.ui.components.CelestialCard
import com.example.ui.components.NatalChartWheel
import com.example.ui.components.PlanetRowItem
import com.example.ui.components.SectionHeader
import com.example.ui.components.formatBirthDateTime
import com.example.ui.theme.AirSkyBlue
import com.example.ui.theme.AmethystGlow
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.CelestialOutline
import com.example.ui.theme.CelestialOutlineSubtle
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EarthSage
import com.example.ui.theme.FireTerracotta
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.IndigoCardHighest
import com.example.ui.theme.IndigoElevated
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.StarlightDim
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.TrineTeal
import com.example.ui.theme.WaterIris

@Composable
fun WesternChartScreen(
  uiState: AstroUiState,
  onSelectChart: (Long) -> Unit,
  onPlanetClick: (PlanetPosition) -> Unit,
  onAspectClick: (ChartAspect) -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedHouseSystem by remember { mutableStateOf(HouseSystem.PORPHYRY) }
  val activeMeta = uiState.activeChartMeta
  val westernChart = remember(activeMeta, selectedHouseSystem, uiState.settings.orbPreset, uiState.settings.includeMinorAspects, uiState.settings.showNodeAndChiron) {
    EphemerisEngine.calculateChart(
      meta = activeMeta,
      settings = uiState.settings.copy(
        zodiacSystem = ZodiacSystem.TROPICAL,
        houseSystem = selectedHouseSystem,
      ),
    )
  }
  val chartChoices = remember(uiState.savedCharts, uiState.transitChart.meta) {
    listOf(uiState.transitChart.meta) + uiState.savedCharts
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
        .widthIn(max = 640.dp),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        SectionHeader(
          title = "Western Chart",
          subtitle = "Tropical Zodiac · ${selectedHouseSystem.displayName} Houses",
        )
      }

      // Chart selector dropdown
      item {
        WesternChartSelector(
          selected = activeMeta,
          options = chartChoices,
          onSelect = onSelectChart,
        )
      }

      // Tropical Big-Three hero banner
      item {
        Surface(
          shape = RoundedCornerShape(20.dp),
          border = BorderStroke(1.dp, AntiqueBrass.copy(alpha = 0.5f)),
          color = ChampagneGold,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .background(
                Brush.horizontalGradient(
                  listOf(
                    Color(0xFF2B1810),
                    Color(0xFF5C3522),
                  )
                )
              )
              .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "TROPICAL NATAL WHEEL",
                  style = MaterialTheme.typography.labelSmall,
                  color = Color(0xFFFFCA28),
                )
                Text(
                  text = activeMeta.name,
                  style = MaterialTheme.typography.headlineMedium,
                  color = Color(0xFFFFF8EE),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              Text(
                text = formatBirthDateTime(activeMeta),
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFF3DFC4),
              )
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              BigThreeBadge(
                label = "SUN",
                value = westernChart.sun?.let { "${it.sign.glyph} ${it.sign.displayName}" } ?: "—",
                modifier = Modifier.weight(1f),
              )
              BigThreeBadge(
                label = "MOON",
                value = westernChart.moon?.let { "${it.sign.glyph} ${it.sign.displayName}" } ?: "—",
                modifier = Modifier.weight(1f),
              )
              BigThreeBadge(
                label = "RISING",
                value = westernChart.rising?.let { "${it.sign.glyph} ${it.sign.displayName}" } ?: "—",
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }

      // House system switcher
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          val options = listOf(
            HouseSystem.PORPHYRY to "Porphyry",
            HouseSystem.EQUAL to "Equal",
            HouseSystem.WHOLE_SIGN to "Whole Sign",
          )
          options.forEach { (sys, label) ->
            val selected = selectedHouseSystem == sys
            Surface(
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable { selectedHouseSystem = sys }
                .testTag("western_house_${sys.name.lowercase()}"),
              shape = RoundedCornerShape(12.dp),
              color = if (selected) GoldContainer else IndigoElevated,
              border = BorderStroke(
                1.dp,
                if (selected) AntiqueBrass else CelestialOutlineSubtle,
              ),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text(
                  text = label,
                  style = MaterialTheme.typography.labelLarge,
                  color = if (selected) ChampagneGold else StarlightMuted,
                )
              }
            }
          }
        }
      }

      // Interactive Western Circular Natal Wheel
      item {
        Surface(
          shape = RoundedCornerShape(22.dp),
          color = MidnightSurface,
          border = BorderStroke(1.dp, CelestialOutline),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            NatalChartWheel(
              chart = westernChart,
              selectedPlanet = uiState.selectedPlanet?.planet,
              onPlanetClick = onPlanetClick,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("western_natal_wheel"),
            )
            Text(
              text = "Tap any planet glyph on the wheel to inspect sign, house & degree",
              style = MaterialTheme.typography.labelSmall,
              color = StarlightDim,
            )
          }
        }
      }

      // Elements & Modalities Balance Card
      item {
        val bal = westernChart.balance
        CelestialCard {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Element & Modality Balance",
                style = MaterialTheme.typography.titleMedium,
                color = StarlightIvory,
              )
              Text(
                text = "${bal.dominantElement.displayName} · ${bal.dominantModality.displayName}",
                style = MaterialTheme.typography.labelMedium,
                color = TrineTeal,
                fontWeight = FontWeight.Bold,
              )
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                BalanceBar("Fire", bal.fire, bal.total, FireTerracotta)
                BalanceBar("Earth", bal.earth, bal.total, EarthSage)
              }
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                BalanceBar("Air", bal.air, bal.total, AirSkyBlue)
                BalanceBar("Water", bal.water, bal.total, WaterIris)
              }
            }
            HorizontalDivider(color = CelestialOutlineSubtle)
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              ModalityPill("Cardinal", bal.cardinal, ChampagneGold, Modifier.weight(1f))
              ModalityPill("Fixed", bal.fixed, TrineTeal, Modifier.weight(1f))
              ModalityPill("Mutable", bal.mutable, AmethystGlow, Modifier.weight(1f))
            }
          }
        }
      }

      // Western Planetary Positions
      item {
        SectionHeader(
          title = "Planetary Placements",
          subtitle = "Tropical longitudes & houses · Tap to inspect",
        )
      }
      items(westernChart.planets) { pos ->
        PlanetRowItem(position = pos, onClick = { onPlanetClick(pos) })
      }

      // Major Aspects
      item {
        SectionHeader(
          title = "Major Aspects",
          subtitle = "Conjunction, Sextile, Square, Trine & Opposition",
        )
      }
      if (westernChart.aspects.isEmpty()) {
        item {
          CelestialCard {
            Text(
              text = "No aspects found within the current orb preset.",
              style = MaterialTheme.typography.bodyMedium,
              color = StarlightDim,
              modifier = Modifier.padding(16.dp),
            )
          }
        }
      } else {
        items(westernChart.aspects.take(24)) { aspect ->
          AspectRowItem(aspect = aspect, onClick = { onAspectClick(aspect) })
        }
      }

      item { Spacer(modifier = Modifier.height(10.dp)) }
    }
  }
}

@Composable
private fun BigThreeBadge(
  label: String,
  value: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(10.dp),
    color = Color.White.copy(alpha = 0.12f),
    border = BorderStroke(1.dp, Color(0xFFFFCA28).copy(alpha = 0.45f)),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(label, style = MaterialTheme.typography.labelSmall, color = Color(0xFFFFCA28))
      Text(
        text = value,
        style = MaterialTheme.typography.labelMedium,
        color = Color(0xFFFFF8EE),
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun BalanceBar(
  label: String,
  count: Int,
  total: Int,
  color: Color,
) {
  val frac = (count.toFloat() / total.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
  Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(label, style = MaterialTheme.typography.labelSmall, color = StarlightIvory)
      Text(count.toString(), style = MaterialTheme.typography.labelSmall, color = color, fontWeight = FontWeight.Bold)
    }
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(6.dp)
        .clip(RoundedCornerShape(3.dp))
        .background(IndigoCardHighest),
    ) {
      Box(
        modifier = Modifier
          .fillMaxWidth(frac.coerceAtLeast(if (count > 0) 0.08f else 0f))
          .fillMaxHeight()
          .clip(RoundedCornerShape(3.dp))
          .background(color),
      )
    }
  }
}

@Composable
private fun ModalityPill(
  label: String,
  count: Int,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(10.dp),
    color = IndigoElevated,
    border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(label, style = MaterialTheme.typography.labelSmall, color = StarlightMuted)
      Text(count.toString(), style = MaterialTheme.typography.titleSmall, color = accent, fontWeight = FontWeight.Bold)
    }
  }
}

@Composable
private fun WesternChartSelector(
  selected: BirthChartMeta,
  options: List<BirthChartMeta>,
  onSelect: (Long) -> Unit,
) {
  var expanded by remember { mutableStateOf(false) }

  Box(modifier = Modifier.fillMaxWidth()) {
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 52.dp)
        .clip(RoundedCornerShape(12.dp))
        .clickable { expanded = true }
        .testTag("western_chart_selector"),
      color = IndigoElevated,
      shape = RoundedCornerShape(12.dp),
      border = BorderStroke(1.dp, CelestialOutline),
    ) {
      Column(
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(1.dp),
      ) {
        Text("ACTIVE BIRTH CHART", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
        Text(
          text = "${selected.name} · ${selected.locationName}",
          style = MaterialTheme.typography.titleSmall,
          color = StarlightIvory,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
    DropdownMenu(
      expanded = expanded,
      onDismissRequest = { expanded = false },
      containerColor = MidnightSurface,
    ) {
      options.forEach { opt ->
        DropdownMenuItem(
          text = { Text(opt.name, color = StarlightIvory) },
          onClick = {
            onSelect(opt.id)
            expanded = false
          },
        )
      }
    }
  }
}
