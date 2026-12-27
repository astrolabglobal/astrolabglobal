package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.astrology.BirthChartMeta
import com.example.astrology.ZodiacSign
import com.example.ui.AstroUiState
import com.example.ui.components.AstrolabTriangleBrandMark
import com.example.ui.components.CelestialCard
import com.example.ui.components.LiveSolutionClockBanner
import com.example.ui.components.ParentUpdateAvailableBanner
import com.example.ui.components.RoleStatusBar
import com.example.ui.components.WaitingStatusBadge
import com.example.ui.components.elementColor
import com.example.ui.components.formatBirthDateTime
import com.example.ui.components.rememberCurrentEpochMillis
import com.example.ui.theme.CelestialOutline
import com.example.ui.theme.CelestialOutlineSubtle
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.IndigoElevated
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.SquareCopper
import com.example.ui.theme.StarlightDim
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted

@Composable
fun AtlasScreen(
  uiState: AstroUiState,
  onSearchChange: (String) -> Unit,
  onOpenChart: (Long) -> Unit,
  onNewChart: () -> Unit,
  onEditChart: (BirthChartMeta) -> Unit,
  onDeleteChart: (Long) -> Unit,
  onOpenSettings: () -> Unit,
  onSyncParentDb: () -> Unit = {},
  onSignOut: () -> Unit = {},
  onBackHome: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  var subTab by remember { mutableIntStateOf(0) }
  val nowMillis = rememberCurrentEpochMillis()
  val filteredCharts = remember(uiState.savedCharts, uiState.searchQuery) {
    val q = uiState.searchQuery.trim()
    if (q.isEmpty()) uiState.savedCharts
    else uiState.savedCharts.filter {
      it.name.contains(q, ignoreCase = true) || it.locationName.contains(q, ignoreCase = true)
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
        .widthIn(max = 640.dp),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(modifier = Modifier.weight(1f)) {
            RoleStatusBar(
              isParentMode = uiState.isParentMode,
              userEmail = uiState.currentUserEmail,
              onSignOut = onSignOut,
            )
          }
          IconButton(
            onClick = onBackHome,
            modifier = Modifier.testTag("atlas_close_button"),
          ) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = "Close page",
              tint = StarlightMuted,
            )
          }
        }
      }
      if (uiState.isParentMode) {
        item {
          ParentUpdateAvailableBanner(
            unseenCount = uiState.unseenUserChartsCount,
            totalSyncedCharts = uiState.sharedCharts.size,
            statusMessage = uiState.syncStatusMessage,
            onSyncNow = onSyncParentDb,
          )
        }
      }

      // Hero Observatory Banner
      item {
        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .height(148.dp),
          shape = RoundedCornerShape(22.dp),
          border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.28f)),
          color = IndigoElevated,
        ) {
          Box(modifier = Modifier.fillMaxSize()) {
            Image(
              painter = painterResource(id = R.drawable.img_celestial_banner_1797684061484),
              contentDescription = "Saved Kundli records banner",
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
            Box(
              modifier = Modifier
                .fillMaxSize()
                .background(
                  Brush.horizontalGradient(
                    listOf(
                      Color(0xFF2B1810).copy(alpha = 0.94f),
                      Color(0xFF5C3522).copy(alpha = 0.65f),
                    )
                  )
                ),
            )
            Column(
              modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(horizontal = 20.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = "KUNDLI RECORDS",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFFFCA28),
              )
              AstrolabTriangleBrandMark(
                textColor = Color(0xFFFFF8EE),
                triangleColor = Color(0xFFFF4B45),
                letterInTriangleColor = Color.White,
                sloganColor = Color(0xFFFF6E66),
                wordFontSize = 27.sp,
                triangleSize = 33.dp,
                letterFontSize = 15.5.sp,
                sloganFontSize = 15.5.sp,
              )
              Text(
                text = "${uiState.savedCharts.size} saved kundli${if (uiState.savedCharts.size == 1) "" else "s"} · ${uiState.settings.zodiacSystem.displayName}",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFF3DFC4),
              )
            }
            if (uiState.isParentMode) {
              IconButton(
                onClick = onOpenSettings,
                modifier = Modifier
                  .align(Alignment.TopEnd)
                  .padding(6.dp),
              ) {
                Icon(Icons.Default.Tune, contentDescription = "Calculation settings", tint = Color(0xFFFFCA28))
              }
            }
          }
        }
      }

      // Sub-tab switcher: Charts | Zodiac Guide
      item {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          val labels = listOf("Saved Charts", "Zodiac Guide")
          labels.forEachIndexed { idx, label ->
            val selected = subTab == idx
            Surface(
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable { subTab = idx },
              color = if (selected) GoldContainer else IndigoElevated,
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.dp, if (selected) ChampagneGold.copy(alpha = 0.65f) else CelestialOutlineSubtle),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text(
                  text = label,
                  style = MaterialTheme.typography.titleSmall,
                  color = if (selected) ChampagneGold else StarlightMuted,
                )
              }
            }
          }
        }
      }

      if (subTab == 0) {
        // Actions + Search
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            OutlinedTextField(
              value = uiState.searchQuery,
              onValueChange = onSearchChange,
              placeholder = { Text("Search saved charts...") },
              leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = StarlightMuted) },
              singleLine = true,
              modifier = Modifier.weight(1f),
              colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ChampagneGold,
                unfocusedBorderColor = CelestialOutline,
                focusedTextColor = StarlightIvory,
                unfocusedTextColor = StarlightIvory,
                cursorColor = ChampagneGold,
              ),
              shape = RoundedCornerShape(14.dp),
            )
            Button(
              onClick = onNewChart,
              colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianNight),
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .heightIn(min = 52.dp)
                .testTag("atlas_new_chart_button"),
            ) {
              Icon(Icons.Default.Add, contentDescription = "New chart")
            }
          }
        }

        if (filteredCharts.isEmpty()) {
          item {
            CelestialCard {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Text(
                  text = if (uiState.searchQuery.isNotBlank()) "No Matching Charts" else "Your Chart Archive Is Empty",
                  style = MaterialTheme.typography.titleLarge,
                  color = StarlightIvory,
                )
                Text(
                  text = if (uiState.searchQuery.isNotBlank()) {
                    "Try a different name or city filter."
                  } else {
                    "Save birth dates, exact times, and cities to revisit charts anytime or compare them in Synastry."
                  },
                  style = MaterialTheme.typography.bodySmall,
                  color = StarlightMuted,
                )
                if (uiState.searchQuery.isBlank()) {
                  OutlinedButton(
                    onClick = onNewChart,
                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.6f)),
                    modifier = Modifier.heightIn(min = 48.dp),
                  ) {
                    Text("Cast Birth Chart", color = ChampagneGold)
                  }
                }
              }
            }
          }
        } else {
          items(filteredCharts, key = { it.id }) { saved ->
            val isActive = uiState.activeChartMeta.id == saved.id
            val linkedEntries = uiState.waitingListEntries.filter { it.chartId == saved.id }
            val latestConfirmed = linkedEntries
              .filter { it.isConfirmed && it.confirmedAtMillis != null }
              .maxByOrNull { it.confirmedAtMillis ?: 0L }
            val latestPending = if (latestConfirmed == null) {
              linkedEntries.maxByOrNull { it.registeredAtMillis }
            } else null
            val hasPaymentConfirmed = linkedEntries.any { it.paymentConfirmed }
            val hasTreatmentConfirmed = linkedEntries.any { it.isConfirmed }

            Surface(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable { onOpenChart(saved.id) },
              color = if (isActive) GoldContainer.copy(alpha = 0.65f) else IndigoElevated,
              shape = RoundedCornerShape(16.dp),
              border = BorderStroke(
                1.dp,
                if (isActive) ChampagneGold.copy(alpha = 0.65f) else CelestialOutlineSubtle,
              ),
            ) {
              Column(
                modifier = Modifier.padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                      text = saved.name,
                      style = MaterialTheme.typography.titleMedium,
                      color = if (isActive) ChampagneGold else StarlightIvory,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      text = formatBirthDateTime(saved),
                      style = MaterialTheme.typography.labelSmall,
                      color = StarlightMuted,
                    )
                    Text(
                      text = saved.locationName,
                      style = MaterialTheme.typography.bodySmall,
                      color = StarlightDim,
                    )
                    if (saved.phoneNumber.isNotBlank()) {
                      Text(
                        text = "WhatsApp: ${saved.phoneNumber}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ChampagneGold,
                      )
                    }
                  }
                  if (!hasTreatmentConfirmed) {
                    IconButton(onClick = { onEditChart(saved) }) {
                      Icon(Icons.Default.Edit, contentDescription = "Edit chart", tint = StarlightMuted)
                    }
                  }
                  if (!hasPaymentConfirmed) {
                    IconButton(
                      onClick = { onDeleteChart(saved.id) },
                      modifier = Modifier.testTag("delete_chart_${saved.id}"),
                    ) {
                      Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete chart",
                        tint = SquareCopper.copy(alpha = 0.85f),
                      )
                    }
                  }
                }
                if (latestConfirmed != null) {
                  LiveSolutionClockBanner(
                    entry = latestConfirmed,
                    nowMillis = nowMillis,
                    compact = true,
                    modifier = Modifier.padding(end = 10.dp),
                  )
                } else if (latestPending != null) {
                  WaitingStatusBadge(entry = latestPending)
                }
              }
            }
          }
        }
      } else {
        // Zodiac Encyclopedia Guide
        items(ZodiacSign.entries) { sign ->
          val elColor = elementColor(sign.element)
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = IndigoElevated.copy(alpha = 0.82f),
            border = BorderStroke(1.dp, elColor.copy(alpha = 0.25f)),
          ) {
            Row(
              modifier = Modifier.padding(14.dp),
              verticalAlignment = Alignment.Top,
              horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              Box(
                modifier = Modifier
                  .size(46.dp)
                  .clip(CircleShape)
                  .background(elColor.copy(alpha = 0.14f))
                  .border(1.2.dp, elColor.copy(alpha = 0.55f), CircleShape),
                contentAlignment = Alignment.Center,
              ) {
                Text(text = sign.glyph, color = elColor, fontSize = 22.sp, fontWeight = FontWeight.Bold)
              }
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = "${sign.rashiNumber}. ${sign.vedicName} · ${sign.displayName}",
                    style = MaterialTheme.typography.titleMedium,
                    color = StarlightIvory,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(sign.dateRange, style = MaterialTheme.typography.labelSmall, color = elColor)
                }
                Text(
                  text = "${sign.element.displayName} · ${sign.modality.displayName} · Ruler: ${sign.ruler}",
                  style = MaterialTheme.typography.labelSmall,
                  color = ChampagneGold.copy(alpha = 0.9f),
                )
                Text(
                  text = sign.description,
                  style = MaterialTheme.typography.bodySmall,
                  color = StarlightMuted,
                )
              }
            }
          }
        }
      }

      item { Spacer(modifier = Modifier.height(8.dp)) }
    }
  }
}
