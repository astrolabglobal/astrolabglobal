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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.astrology.DashaLevel
import com.example.astrology.DashaPeriod
import com.example.astrology.VimshottariDashaEngine
import com.example.ui.AstroUiState
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.CelestialOutline
import com.example.ui.theme.CelestialOutlineSubtle
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.IndigoCardHighest
import com.example.ui.theme.IndigoElevated
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.StarlightDim
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.TrineTeal
import com.example.ui.theme.TrineTealContainer

@Composable
fun VimshottariDashaScreen(
  uiState: AstroUiState,
  onSelectChart: (Long) -> Unit,
  onNewChart: () -> Unit,
  onBackHome: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val nowMillis = remember(uiState.transitEpochMillis) { System.currentTimeMillis() }
  val activeMeta = uiState.activeChartMeta
  val summary = remember(activeMeta) {
    VimshottariDashaEngine.calculate(activeMeta)
  }
  val activeChain = remember(summary, nowMillis) {
    VimshottariDashaEngine.activeChain(summary, nowMillis)
  }

  var viewLevel by remember(activeMeta.id) { mutableStateOf(DashaLevel.MAHADASHA) }
  var selectedMaha by remember(activeMeta.id) { mutableStateOf(activeChain.getOrNull(0)) }
  var selectedAntar by remember(activeMeta.id) { mutableStateOf(activeChain.getOrNull(1)) }
  var selectedShukshma by remember(activeMeta.id) { mutableStateOf(activeChain.getOrNull(2)) }

  val antardashas = remember(selectedMaha) {
    selectedMaha?.let { VimshottariDashaEngine.subPeriods(it, DashaLevel.ANTARDASHA) }.orEmpty()
  }
  val shukshmas = remember(selectedAntar) {
    selectedAntar?.let { VimshottariDashaEngine.subPeriods(it, DashaLevel.SHUKSHMA) }.orEmpty()
  }
  val prans = remember(selectedShukshma) {
    selectedShukshma?.let { VimshottariDashaEngine.subPeriods(it, DashaLevel.PRAN) }.orEmpty()
  }

  val displayedPeriods = when (viewLevel) {
    DashaLevel.MAHADASHA -> summary.mahadashas
    DashaLevel.ANTARDASHA -> antardashas
    DashaLevel.SHUKSHMA -> shukshmas
    DashaLevel.PRAN -> prans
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
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(modifier = Modifier.weight(1f)) {
            SectionHeader(
              title = "Vimshottari Dasha",
              subtitle = "120-year Parashari timeline · 4-level planetary hierarchy",
            )
          }
          IconButton(
            onClick = onBackHome,
            modifier = Modifier.testTag("dasha_close_button"),
          ) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = "Close page",
              tint = StarlightMuted,
            )
          }
        }
      }

      // Chart selector row
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          DashaChartDropdown(
            selected = activeMeta,
            options = chartChoices,
            onSelect = onSelectChart,
            modifier = Modifier.weight(1f),
          )
          Button(
            onClick = onNewChart,
            colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            modifier = Modifier
              .heightIn(min = 52.dp)
              .testTag("dasha_new_chart_button"),
          ) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.size(4.dp))
            Text("New", style = MaterialTheme.typography.labelLarge)
          }
        }
      }

      // Hero banner with Moon Nakshatra & Birth Dasha Balance
      item {
        Surface(
          shape = RoundedCornerShape(20.dp),
          border = BorderStroke(1.dp, AntiqueBrass.copy(alpha = 0.5f)),
          color = ChampagneGold,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Box(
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
              .padding(18.dp),
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Text(
                text = "JANMA NAKSHATRA · ${summary.moonNakshatra.displayName.uppercase()} PADA ${summary.moonPada}",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFFFCA28),
              )
              Text(
                text = "${summary.moonSign.glyph} ${summary.moonSign.vedicName} (${summary.moonSign.displayName})",
                style = MaterialTheme.typography.headlineMedium,
                color = Color(0xFFFFF8EE),
              )
              Text(
                text = "Birth Dasha Balance: ${summary.birthLord.displayName} (${summary.birthLord.vedicName}) · ${VimshottariDashaEngine.formatBalanceYears(summary.balanceYears)} remaining",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFFFB74D),
              )
              Text(
                text = "Cycle calculated from sidereal Lahiri Moon longitude %.2f°".format(summary.moonLongitude),
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFF3DFC4),
              )
            }
          }
        }
      }

      // Active Right Now 4-level Hierarchy Card (Owner -> GM -> Manager -> Worker)
      if (activeChain.isNotEmpty()) {
        item {
          Surface(
            shape = RoundedCornerShape(18.dp),
            color = MidnightSurface,
            border = BorderStroke(1.2.dp, TrineTeal.copy(alpha = 0.55f)),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("dasha_active_chain_card"),
          ) {
            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(Icons.Default.Schedule, contentDescription = null, tint = TrineTeal, modifier = Modifier.size(18.dp))
                Text(
                  text = "RUNNING NOW · ${activeChain.joinToString(" › ") { it.lord.displayName }}",
                  style = MaterialTheme.typography.labelLarge,
                  color = TrineTeal,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }

              activeChain.forEachIndexed { idx, period ->
                val progress = period.progressAt(nowMillis)
                val accent = Color(period.lord.colorHex)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                      Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = TrineTealContainer,
                      ) {
                        Text(
                          text = period.level.roleLabel,
                          style = MaterialTheme.typography.labelSmall,
                          color = TrineTeal,
                          fontWeight = FontWeight.Bold,
                          modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                      }
                      Text(
                        text = "${period.lord.glyph} ${period.lord.displayName} ${period.level.title}",
                        style = MaterialTheme.typography.labelLarge,
                        color = StarlightIvory,
                      )
                    }
                    Text(
                      text = "${(progress * 100).toInt()}%",
                      style = MaterialTheme.typography.labelSmall,
                      color = accent,
                      fontWeight = FontWeight.Bold,
                    )
                  }
                  Box(
                    modifier = Modifier
                      .fillMaxWidth()
                      .height(6.dp)
                      .clip(RoundedCornerShape(3.dp))
                      .background(IndigoElevated),
                  ) {
                    Box(
                      modifier = Modifier
                        .fillMaxWidth(progress.coerceAtLeast(0.02f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(3.dp))
                        .background(accent),
                    )
                  }
                  Text(
                    text = if (period.level == DashaLevel.PRAN) {
                      "${VimshottariDashaEngine.formatDateTimeShort(period.startMillis)} → ${VimshottariDashaEngine.formatDateTimeShort(period.endMillis)}"
                    } else {
                      "${VimshottariDashaEngine.formatDate(period.startMillis)} → ${VimshottariDashaEngine.formatDate(period.endMillis)}"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = StarlightMuted,
                  )
                }
                if (idx < activeChain.lastIndex) {
                  HorizontalDivider(color = CelestialOutlineSubtle)
                }
              }
            }
          }
        }
      }

      // Level selector tabs: Mahadasha | Antardasha | Shukshma | Pran
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          val tabs = listOf(
            DashaLevel.MAHADASHA to "Maha",
            DashaLevel.ANTARDASHA to "Antar",
            DashaLevel.SHUKSHMA to "Shukshma",
            DashaLevel.PRAN to "Pran",
          )
          tabs.forEach { (lvl, shortLabel) ->
            val selected = viewLevel == lvl
            Surface(
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable {
                  when (lvl) {
                    DashaLevel.MAHADASHA -> viewLevel = lvl
                    DashaLevel.ANTARDASHA -> {
                      if (selectedMaha == null) selectedMaha = activeChain.getOrNull(0)
                      viewLevel = lvl
                    }
                    DashaLevel.SHUKSHMA -> {
                      if (selectedMaha == null) selectedMaha = activeChain.getOrNull(0)
                      if (selectedAntar == null) selectedAntar = activeChain.getOrNull(1)
                      viewLevel = lvl
                    }
                    DashaLevel.PRAN -> {
                      if (selectedMaha == null) selectedMaha = activeChain.getOrNull(0)
                      if (selectedAntar == null) selectedAntar = activeChain.getOrNull(1)
                      if (selectedShukshma == null) selectedShukshma = activeChain.getOrNull(2)
                      viewLevel = lvl
                    }
                  }
                }
                .testTag("dasha_tab_${lvl.name.lowercase()}"),
              shape = RoundedCornerShape(12.dp),
              color = if (selected) ChampagneGold else IndigoElevated,
              border = BorderStroke(
                1.dp,
                if (selected) ChampagneGold else CelestialOutlineSubtle,
              ),
            ) {
              Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                Text(
                  text = shortLabel,
                  style = MaterialTheme.typography.labelMedium,
                  color = if (selected) Color.White else StarlightIvory,
                  fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                  maxLines = 1,
                )
              }
            }
          }
        }
      }

      // Context breadcrumb line showing selected parent path
      item {
        val breadcrumb = when (viewLevel) {
          DashaLevel.MAHADASHA -> "Showing 9 Mahadashas (Owner · 120 years) — tap any row to open Antardashas"
          DashaLevel.ANTARDASHA -> "Mahadasha: ${selectedMaha?.lord?.displayName ?: "—"} › Antardashas (General Manager)"
          DashaLevel.SHUKSHMA -> "${selectedMaha?.lord?.displayName ?: "—"} › ${selectedAntar?.lord?.displayName ?: "—"} › Shukshma Dashas (Manager)"
          DashaLevel.PRAN -> "${selectedMaha?.lord?.displayName ?: "—"} › ${selectedAntar?.lord?.displayName ?: "—"} › ${selectedShukshma?.lord?.displayName ?: "—"} › Pran Dashas (Worker)"
        }
        Text(
          text = breadcrumb,
          style = MaterialTheme.typography.labelSmall,
          color = StarlightMuted,
        )
      }

      itemsIndexed(displayedPeriods) { idx, period ->
        val isActive = period.isActiveAt(nowMillis)
        val isSelected = when (viewLevel) {
          DashaLevel.MAHADASHA -> selectedMaha?.lord == period.lord && selectedMaha?.startMillis == period.startMillis
          DashaLevel.ANTARDASHA -> selectedAntar?.lord == period.lord && selectedAntar?.startMillis == period.startMillis
          DashaLevel.SHUKSHMA -> selectedShukshma?.lord == period.lord && selectedShukshma?.startMillis == period.startMillis
          DashaLevel.PRAN -> false
        }
        DashaPeriodCard(
          index = idx + 1,
          period = period,
          isActiveNow = isActive,
          isSelected = isSelected,
          progress = if (isActive) period.progressAt(nowMillis) else 0f,
          showChevron = viewLevel != DashaLevel.PRAN,
          onClick = {
            when (viewLevel) {
              DashaLevel.MAHADASHA -> {
                selectedMaha = period
                val nextAntar = VimshottariDashaEngine.subPeriods(period, DashaLevel.ANTARDASHA)
                selectedAntar = nextAntar.firstOrNull { it.isActiveAt(nowMillis) } ?: nextAntar.firstOrNull()
                selectedShukshma = null
                viewLevel = DashaLevel.ANTARDASHA
              }
              DashaLevel.ANTARDASHA -> {
                selectedAntar = period
                val nextShukshma = VimshottariDashaEngine.subPeriods(period, DashaLevel.SHUKSHMA)
                selectedShukshma = nextShukshma.firstOrNull { it.isActiveAt(nowMillis) } ?: nextShukshma.firstOrNull()
                viewLevel = DashaLevel.SHUKSHMA
              }
              DashaLevel.SHUKSHMA -> {
                selectedShukshma = period
                viewLevel = DashaLevel.PRAN
              }
              DashaLevel.PRAN -> Unit
            }
          },
        )
      }

      item { Spacer(modifier = Modifier.height(10.dp)) }
    }
  }
}

@Composable
private fun DashaPeriodCard(
  index: Int,
  period: DashaPeriod,
  isActiveNow: Boolean,
  isSelected: Boolean,
  progress: Float,
  showChevron: Boolean,
  onClick: () -> Unit,
) {
  val accent = Color(period.lord.colorHex)
  val bgColor = when {
    isActiveNow -> TrineTealContainer
    isSelected -> GoldContainer
    else -> MidnightSurface
  }
  val borderColor = when {
    isActiveNow -> TrineTeal
    isSelected -> AntiqueBrass.copy(alpha = 0.7f)
    else -> CelestialOutlineSubtle
  }

  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 64.dp)
      .clip(RoundedCornerShape(14.dp))
      .clickable(enabled = showChevron, onClick = onClick)
      .testTag("dasha_row_${period.level.name.lowercase()}_$index"),
    shape = RoundedCornerShape(14.dp),
    color = bgColor,
    border = BorderStroke(if (isActiveNow) 1.5.dp else 1.dp, borderColor),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(accent.copy(alpha = 0.14f)),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = period.lord.glyph,
            style = MaterialTheme.typography.titleMedium,
            color = accent,
            fontWeight = FontWeight.Bold,
          )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = "${period.lord.displayName} (${period.lord.vedicName})",
              style = MaterialTheme.typography.titleSmall,
              color = StarlightIvory,
              fontWeight = FontWeight.SemiBold,
            )
            if (isActiveNow) {
              Surface(
                shape = RoundedCornerShape(6.dp),
                color = TrineTeal,
              ) {
                Text(
                  text = "ACTIVE",
                  style = MaterialTheme.typography.labelSmall,
                  color = Color.White,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                )
              }
            } else if (period.isBirthBalance) {
              Surface(
                shape = RoundedCornerShape(6.dp),
                color = AntiqueBrass.copy(alpha = 0.2f),
              ) {
                Text(
                  text = "BIRTH",
                  style = MaterialTheme.typography.labelSmall,
                  color = ChampagneGold,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                )
              }
            }
          }
          Text(
            text = if (period.level == DashaLevel.SHUKSHMA || period.level == DashaLevel.PRAN) {
              "${VimshottariDashaEngine.formatDateTimeShort(period.startMillis)} → ${VimshottariDashaEngine.formatDateTimeShort(period.endMillis)}"
            } else {
              "${VimshottariDashaEngine.formatDate(period.startMillis)} → ${VimshottariDashaEngine.formatDate(period.endMillis)}"
            },
            style = MaterialTheme.typography.labelSmall,
            color = StarlightMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Column(horizontalAlignment = Alignment.End) {
          Text(
            text = VimshottariDashaEngine.formatDuration(period),
            style = MaterialTheme.typography.labelMedium,
            color = ChampagneGold,
            fontWeight = FontWeight.Bold,
          )
          if (period.level == DashaLevel.MAHADASHA) {
            Text(
              text = "${period.lord.years} yrs",
              style = MaterialTheme.typography.labelSmall,
              color = StarlightDim,
            )
          }
        }
        if (showChevron) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = "Open sub-periods",
            tint = StarlightMuted,
            modifier = Modifier.size(20.dp),
          )
        }
      }
      if (isActiveNow) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(5.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(IndigoCardHighest),
        ) {
          Box(
            modifier = Modifier
              .fillMaxWidth(progress.coerceAtLeast(0.02f))
              .fillMaxHeight()
              .clip(RoundedCornerShape(3.dp))
              .background(TrineTeal),
          )
        }
      }
    }
  }
}

@Composable
private fun DashaChartDropdown(
  selected: BirthChartMeta,
  options: List<BirthChartMeta>,
  onSelect: (Long) -> Unit,
  modifier: Modifier = Modifier,
) {
  var expanded by remember { mutableStateOf(false) }

  Box(modifier = modifier) {
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 52.dp)
        .clip(RoundedCornerShape(12.dp))
        .clickable { expanded = true }
        .testTag("dasha_chart_selector"),
      color = IndigoElevated,
      shape = RoundedCornerShape(12.dp),
      border = BorderStroke(1.dp, CelestialOutline),
    ) {
      Column(
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(1.dp),
      ) {
        Text("SELECTED KUNDLI", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
        Text(
          text = selected.name,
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
