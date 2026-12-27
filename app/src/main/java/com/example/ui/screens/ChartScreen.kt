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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.astrology.BirthChartMeta
import com.example.astrology.ChartAspect
import com.example.astrology.PackageLockHelper
import com.example.astrology.Planet
import com.example.astrology.PlanetPosition
import com.example.ui.AstroUiState
import com.example.ui.components.AspectRowItem
import com.example.ui.components.BigThreePill
import com.example.ui.components.CelestialCard
import com.example.ui.components.ElementBalanceCard
import com.example.ui.components.HouseRowItem
import com.example.ui.components.LiveSolutionClockBanner
import com.example.ui.components.NorthIndianKundliChart
import com.example.ui.components.PackageLockedActionButton
import com.example.ui.components.ParentUpdateAvailableBanner
import com.example.ui.components.PlanetRowItem
import com.example.ui.components.RoleStatusBar
import com.example.ui.components.WaitingStatusBadge
import com.example.ui.components.formatBirthDateTime
import com.example.ui.components.rememberCurrentEpochMillis
import com.example.ui.theme.AmethystGlow
import com.example.ui.theme.CelestialOutlineSubtle
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.IndigoElevated
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.StarlightDim
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted

@Composable
fun ChartScreen(
  uiState: AstroUiState,
  onSelectChart: (Long) -> Unit,
  onNewChart: () -> Unit,
  onOpenSettings: () -> Unit,
  onOpenDiagnosis: () -> Unit,
  onPlanetClick: (PlanetPosition) -> Unit,
  onAspectClick: (ChartAspect) -> Unit,
  onSyncParentDb: () -> Unit = {},
  onSignOut: () -> Unit = {},
  onBackHome: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val chart = uiState.activeChart
  val meta = uiState.activeChartMeta
  val nowMillis = rememberCurrentEpochMillis()
  var selectedTab by remember { mutableIntStateOf(0) }
  var selectedHouse by remember { mutableIntStateOf(0) }
  val tabs = listOf(
    "Grahas\nग्रह",
    "Bhavas\nभाव",
    "Drishti\nदृष्टि",
    "Elements\nतत्व",
  )
  val activeLinkedEntries = remember(uiState.waitingListEntries, meta.id, meta.isCurrentSky) {
    if (meta.isCurrentSky) emptyList()
    else uiState.waitingListEntries.filter { it.chartId == meta.id }
  }
  val activeConfirmedEntry = activeLinkedEntries
    .filter { it.isConfirmed && it.confirmedAtMillis != null }
    .maxByOrNull { it.confirmedAtMillis ?: 0L }
  val activePendingEntry = if (activeConfirmedEntry == null) {
    activeLinkedEntries.maxByOrNull { it.registeredAtMillis }
  } else null
  val activeKundliPackageLock = remember(uiState.waitingListEntries, meta.id, meta.isCurrentSky, nowMillis) {
    PackageLockHelper.kundliLockForChart(
      chartId = meta.id,
      isCurrentSky = meta.isCurrentSky,
      waitingListEntries = uiState.waitingListEntries,
      nowMillis = nowMillis,
    )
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
      // Role mode & live Parent update indicator
      item {
        RoleStatusBar(
          isParentMode = uiState.isParentMode,
          userEmail = uiState.currentUserEmail,
          onSignOut = onSignOut,
        )
      }
      if (uiState.isParentMode && uiState.unseenUserChartsCount > 0) {
        item {
          ParentUpdateAvailableBanner(
            unseenCount = uiState.unseenUserChartsCount,
            totalSyncedCharts = uiState.sharedCharts.size,
            statusMessage = uiState.syncStatusMessage,
            onSyncNow = onSyncParentDb,
          )
        }
      }

      // Header bar
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          if (onBackHome != null) {
            IconButton(
              onClick = onBackHome,
              modifier = Modifier.testTag("chart_back_home_button"),
            ) {
              Icon(
                imageVector = Icons.Default.Home,
                contentDescription = "Back to Front Page",
                tint = ChampagneGold,
              )
            }
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = meta.name,
              style = MaterialTheme.typography.displayMedium,
              color = StarlightIvory,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "${formatBirthDateTime(meta)} · ${meta.locationName}",
              style = MaterialTheme.typography.bodySmall,
              color = StarlightMuted,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          Row {
            IconButton(
              onClick = onNewChart,
              modifier = Modifier.testTag("add_chart_button"),
            ) {
              Icon(Icons.Default.Add, contentDescription = "Cast new birth chart", tint = ChampagneGold)
            }
            if (uiState.isParentMode) {
              IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.testTag("open_settings_button"),
              ) {
                Icon(Icons.Default.Tune, contentDescription = "Calculation settings", tint = StarlightMuted)
              }
            }
            if (onBackHome != null) {
              IconButton(
                onClick = onBackHome,
                modifier = Modifier.testTag("chart_close_button"),
              ) {
                Icon(Icons.Default.Close, contentDescription = "Close page", tint = StarlightMuted)
              }
            }
          }
        }
      }

      // Profile switcher row
      item {
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          item {
            ChartPill(
              label = "Current Sky / वर्तमान आकाश",
              selected = meta.isCurrentSky,
              onClick = { onSelectChart(-1L) },
            )
          }
          items(uiState.savedCharts, key = { it.id }) { saved: BirthChartMeta ->
            ChartPill(
              label = saved.name,
              selected = meta.id == saved.id,
              onClick = { onSelectChart(saved.id) },
            )
          }
        }
      }

      // Live running solution clock or waiting status for the concerned Kundli
      if (activeConfirmedEntry != null) {
        item {
          LiveSolutionClockBanner(
            entry = activeConfirmedEntry,
            nowMillis = nowMillis,
          )
        }
      } else if (activePendingEntry != null) {
        item {
          WaitingStatusBadge(entry = activePendingEntry)
        }
      }

      // System badge line
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "North Indian Kundli · ${chart.zodiacSystem.displayName}",
              style = MaterialTheme.typography.labelSmall,
              color = ChampagneGold.copy(alpha = 0.95f),
            )
            Text(
              text = "उत्तर भारतीय कुंडली",
              style = MaterialTheme.typography.labelSmall,
              color = StarlightMuted,
            )
          }
          Column(horizontalAlignment = Alignment.End) {
            Text(
              text = "Tap any house to inspect",
              style = MaterialTheme.typography.labelSmall,
              color = StarlightDim,
            )
            Text(
              text = "भाव देखने हेतु टैप करें",
              style = MaterialTheme.typography.labelSmall,
              color = StarlightDim,
            )
          }
        }
      }

      // Authentic North Indian Diamond Kundli Chart
      item {
        NorthIndianKundliChart(
          chart = chart,
          selectedHouse = if (selectedHouse > 0) selectedHouse else null,
          selectedPlanet = uiState.selectedPlanet?.planet,
          onHouseClick = { houseNum, occupants ->
            selectedHouse = if (selectedHouse == houseNum) 0 else houseNum
            if (occupants.size == 1) {
              onPlanetClick(occupants.first())
            }
          },
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        )
      }

      // Selected house quick pill readout when tapped
      if (selectedHouse > 0) {
        item {
          val cusp = chart.houses.firstOrNull { it.houseNumber == selectedHouse }
          val occupants = chart.planets.filter {
            it.house == selectedHouse && it.planet != Planet.ASCENDANT && it.planet != Planet.MIDHEAVEN
          }
          if (cusp != null) {
            Surface(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(14.dp),
              color = GoldContainer.copy(alpha = 0.55f),
              border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.45f)),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "Bhava $selectedHouse · ${cusp.sign.vedicName} (Rashi ${cusp.sign.rashiNumber}) · भाव $selectedHouse",
                    style = MaterialTheme.typography.titleSmall,
                    color = ChampagneGold,
                  )
                  Text(
                    text = if (occupants.isEmpty()) "Empty bhava (खाली भाव) · Lord / स्वामी: ${cusp.sign.ruler}"
                    else occupants.joinToString(" · ") { "${it.planet.kundliCode} ${it.degreeInt}°" },
                    style = MaterialTheme.typography.bodySmall,
                    color = StarlightMuted,
                  )
                }
                if (occupants.isNotEmpty()) {
                  Text(
                    text = "View / देखें ›",
                    style = MaterialTheme.typography.labelLarge,
                    color = ChampagneGold,
                    modifier = Modifier
                      .heightIn(min = 48.dp)
                      .clip(RoundedCornerShape(8.dp))
                      .clickable { onPlanetClick(occupants.first()) }
                      .padding(horizontal = 10.dp, vertical = 12.dp),
                  )
                }
              }
            }
          }
        }
      }

      // Vedic Big Three: Lagna, Rashi (Moon), Surya (Sun)
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          chart.rising?.let { asc ->
            BigThreePill(
              label = "Lagna / लग्न",
              glyph = "Lg",
              signName = asc.sign.vedicName,
              degreeText = "Rashi ${asc.sign.rashiNumber} · ${asc.degreeInt}°",
              accent = AmethystGlow,
              modifier = Modifier.weight(1f),
              onClick = { onPlanetClick(asc) },
            )
          }
          chart.moon?.let { moon ->
            BigThreePill(
              label = "Rashi / राशि",
              glyph = "Mo",
              signName = moon.sign.vedicName,
              degreeText = moon.nakshatra.displayName,
              accent = StarlightIvory,
              modifier = Modifier.weight(1f),
              onClick = { onPlanetClick(moon) },
            )
          }
          chart.sun?.let { sun ->
            BigThreePill(
              label = "Surya / सूर्य",
              glyph = "Su",
              signName = sun.sign.vedicName,
              degreeText = "Rashi ${sun.sign.rashiNumber} · ${sun.degreeInt}°",
              accent = ChampagneGold,
              modifier = Modifier.weight(1f),
              onClick = { onPlanetClick(sun) },
            )
          }
        }
      }

      // Consultation CTA for saved Kundli person (or Cast CTA if none saved yet)
      if (!meta.isCurrentSky) {
        item {
          CelestialCard(borderColor = ChampagneGold.copy(alpha = 0.35f)) {
            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = "Diagnose Before Treating",
                style = MaterialTheme.typography.titleLarge,
                color = ChampagneGold,
              )
              Text(
                text = "उपचार से पहले सही जाँच (निदान)",
                style = MaterialTheme.typography.titleSmall,
                color = StarlightIvory,
              )
              Text(
                text = "We have a different approach in astro services — just like a doctor, we diagnose you before treating, and we have a very effective solution pattern.",
                style = MaterialTheme.typography.bodySmall,
                color = StarlightMuted,
              )
              Text(
                text = "ज्योतिष सेवा में हमारा दृष्टिकोण अलग है — एक डॉक्टर की तरह हम उपचार से पहले आपकी समस्या का निदान करते हैं, और हमारे पास अत्यंत प्रभावी समाधान पद्धति है।",
                style = MaterialTheme.typography.bodySmall,
                color = StarlightIvory,
              )
              if (activeKundliPackageLock != null) {
                PackageLockedActionButton(
                  titleEn = "Reasons of your problems",
                  titleHi = "आपकी समस्याओं के कारण (पैकेज पूरा होने तक लॉक)",
                  lock = activeKundliPackageLock,
                  testTag = "chart_reasons_of_problems_button",
                )
              } else {
                Button(
                  onClick = onOpenDiagnosis,
                  colors = ButtonDefaults.buttonColors(
                    containerColor = ChampagneGold,
                    contentColor = androidx.compose.ui.graphics.Color.White,
                  ),
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("chart_reasons_of_problems_button"),
                ) {
                  Text(
                    text = "Reasons of your problems\nआपकी समस्याओं के कारण",
                    style = MaterialTheme.typography.labelLarge,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                  )
                }
              }
            }
          }
        }
      } else if (uiState.savedCharts.isEmpty()) {
        item {
          CelestialCard(borderColor = ChampagneGold.copy(alpha = 0.35f)) {
            Row(
              modifier = Modifier.padding(16.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                  text = "Cast Your Natal Chart",
                  style = MaterialTheme.typography.titleLarge,
                  color = ChampagneGold,
                )
                Text(
                  text = "अपनी जन्म कुंडली बनाएँ",
                  style = MaterialTheme.typography.labelMedium,
                  color = StarlightIvory,
                )
                Text(
                  text = "You are viewing the live sky. Enter birth date, time, and city to save your personal chart.\nवर्तमान आकाश दिख रहा है। अपनी कुंडली सहेजने के लिए जन्म तिथि, समय व स्थान दर्ज करें।",
                  style = MaterialTheme.typography.bodySmall,
                  color = StarlightMuted,
                )
              }
              Button(
                onClick = onNewChart,
                colors = ButtonDefaults.buttonColors(
                  containerColor = ChampagneGold,
                  contentColor = androidx.compose.ui.graphics.Color.White,
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .heightIn(min = 48.dp)
                  .testTag("cta_cast_chart"),
              ) {
                Text("Cast\nबनाएँ", style = MaterialTheme.typography.labelLarge, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
              }
            }
          }
        }
      }

      // Detail Tabs
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          tabs.forEachIndexed { idx, title ->
            val selected = selectedTab == idx
            Surface(
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable { selectedTab = idx },
              color = if (selected) GoldContainer else IndigoElevated,
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(
                1.dp,
                if (selected) ChampagneGold.copy(alpha = 0.65f) else CelestialOutlineSubtle,
              ),
            ) {
              Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)) {
                Text(
                  text = title,
                  style = MaterialTheme.typography.labelSmall,
                  color = if (selected) ChampagneGold else StarlightMuted,
                  textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                  maxLines = 2,
                )
              }
            }
          }
        }
      }

      // Tab Content
      when (selectedTab) {
        0 -> {
          items(chart.planets, key = { it.planet.name }) { pos ->
            PlanetRowItem(position = pos, onClick = { onPlanetClick(pos) })
          }
        }
        1 -> {
          items(chart.houses, key = { it.houseNumber }) { cusp ->
            val occupants = chart.planets.filter {
              it.house == cusp.houseNumber && it.planet != Planet.ASCENDANT && it.planet != Planet.MIDHEAVEN
            }
            HouseRowItem(cusp = cusp, occupants = occupants)
          }
        }
        2 -> {
          if (chart.aspects.isEmpty()) {
            item {
              CelestialCard {
                Text(
                  text = "No aspects found within the current orb preset. Try switching to Wide orbs in Settings.\nवर्तमान ऑर्ब सेटिंग में कोई दृष्टि नहीं मिली। सेटिंग्स में जाकर Wide orbs चुनें।",
                  style = MaterialTheme.typography.bodyMedium,
                  color = StarlightMuted,
                  modifier = Modifier.padding(16.dp),
                )
              }
            }
          } else {
            items(chart.aspects) { aspect ->
              AspectRowItem(aspect = aspect, onClick = { onAspectClick(aspect) })
            }
          }
        }
        else -> {
          item {
            ElementBalanceCard(balance = chart.balance)
          }
        }
      }

      item { Spacer(modifier = Modifier.height(8.dp)) }
    }
  }
}

@Composable
private fun ChartPill(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
) {
  FilterChip(
    selected = selected,
    onClick = onClick,
    label = {
      Text(
        text = label,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    },
    colors = FilterChipDefaults.filterChipColors(
      containerColor = IndigoElevated,
      labelColor = StarlightMuted,
      selectedContainerColor = GoldContainer,
      selectedLabelColor = ChampagneGold,
    ),
    border = FilterChipDefaults.filterChipBorder(
      enabled = true,
      selected = selected,
      borderColor = CelestialOutlineSubtle,
      selectedBorderColor = ChampagneGold.copy(alpha = 0.6f),
    ),
    modifier = Modifier.heightIn(min = 48.dp),
  )
}
