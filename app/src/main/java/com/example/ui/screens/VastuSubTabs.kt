package com.example.ui.screens

import android.graphics.BitmapFactory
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
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DoorFront
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.DoorFront
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.HomeWork
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.astrology.PackageLockHelper
import com.example.data.VastuRecordEntity
import com.example.data.WaitingListEntity
import com.example.ui.components.rememberCurrentEpochMillis
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.CelestialOutline
import com.example.ui.theme.CelestialOutlineSubtle
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.IndigoElevated
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.PaymentGreen
import com.example.ui.theme.PaymentGreenContainer
import com.example.ui.theme.PaymentYellow
import com.example.ui.theme.PaymentYellowContainer
import com.example.ui.theme.PaymentYellowText
import com.example.ui.theme.SquareCopper
import com.example.ui.theme.SquareCopperContainer
import com.example.ui.theme.StarlightDim
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.TrineTeal
import com.example.ui.theme.TrineTealContainer
import com.example.vastu.GateStatus
import com.example.vastu.VASTU_16_ZONES
import com.example.vastu.VASTU_32_ENTRY_GATES
import com.example.vastu.VASTU_45_DEVTAS
import com.example.vastu.VastuDevtaInfo
import com.example.vastu.VastuEntryGate
import com.example.vastu.VastuZoneInfo
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class VastuBottomTab(
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
) {
  VASTU("Vastu", Icons.Filled.HomeWork, Icons.Outlined.HomeWork, "vastu_tab_vastu"),
  TIPS("Tips", Icons.Filled.Lightbulb, Icons.Outlined.Lightbulb, "vastu_tab_tips"),
  GATES_32("32 Gates", Icons.Filled.DoorFront, Icons.Outlined.DoorFront, "vastu_tab_gates"),
  RECORDS("Records", Icons.Filled.FolderOpen, Icons.Outlined.FolderOpen, "vastu_tab_records"),
}

@Composable
fun VastuBottomNavBar(
  selectedTab: VastuBottomTab?,
  recordsCount: Int,
  onSelectTab: (VastuBottomTab) -> Unit,
) {
  Surface(
    color = MidnightSurface,
    shadowElevation = 6.dp,
  ) {
    Column {
      HorizontalDivider(color = CelestialOutlineSubtle)
      NavigationBar(
        containerColor = MidnightSurface,
        tonalElevation = 0.dp,
        windowInsets = WindowInsets(0, 0, 0, 0),
        modifier = Modifier.padding(bottom = 8.dp),
      ) {
    VastuBottomTab.entries.forEach { tab ->
      val selected = selectedTab == tab
      NavigationBarItem(
        selected = selected,
        onClick = { onSelectTab(tab) },
        icon = {
          if (tab == VastuBottomTab.RECORDS && recordsCount > 0) {
            BadgedBox(
              badge = {
                Badge(containerColor = TrineTeal, contentColor = Color.White) {
                  Text(recordsCount.toString())
                }
              },
            ) {
              Icon(
                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                contentDescription = tab.label,
              )
            }
          } else {
            Icon(
              imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
              contentDescription = tab.label,
            )
          }
        },
        label = {
          Text(
            text = if (tab == VastuBottomTab.GATES_32) "32 Entry Gates" else tab.label,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        },
        colors = NavigationBarItemDefaults.colors(
          selectedIconColor = ChampagneGold,
          selectedTextColor = ChampagneGold,
          indicatorColor = GoldContainer,
          unselectedIconColor = StarlightDim,
          unselectedTextColor = StarlightMuted,
        ),
        modifier = Modifier.testTag(tab.testTag),
      )
    }
      }
    }
  }
}

@Composable
fun VastuTipsTabContent(
  onClose: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  var subTab by remember { mutableIntStateOf(0) } // 0 = 16 Directions, 1 = 45 Devtas
  var searchQuery by remember { mutableStateOf("") }

  val filteredZones = remember(searchQuery) {
    val q = searchQuery.trim()
    if (q.isEmpty()) VASTU_16_ZONES
    else VASTU_16_ZONES.filter {
      it.code.contains(q, ignoreCase = true) ||
        it.nameEn.contains(q, ignoreCase = true) ||
        it.nameHi.contains(q, ignoreCase = true) ||
        it.attributeEn.contains(q, ignoreCase = true) ||
        it.attributeHi.contains(q, ignoreCase = true) ||
        it.elementEn.contains(q, ignoreCase = true)
    }
  }

  val filteredDevtas = remember(searchQuery) {
    val q = searchQuery.trim()
    if (q.isEmpty()) VASTU_45_DEVTAS
    else VASTU_45_DEVTAS.filter {
      it.nameEn.contains(q, ignoreCase = true) ||
        it.nameHi.contains(q, ignoreCase = true) ||
        it.zoneCode.contains(q, ignoreCase = true) ||
        it.ringEn.contains(q, ignoreCase = true) ||
        it.powerEn.contains(q, ignoreCase = true)
    }
  }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .widthIn(max = 660.dp),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          Text(
            text = "Vedic Vastu & MahaVastu Tips",
            style = MaterialTheme.typography.titleLarge,
            color = StarlightIvory,
          )
          Text(
            text = "वैदिक वास्तु व महावास्तु के अनुसार 16 दिशाएँ और 45 देवता",
            style = MaterialTheme.typography.bodySmall,
            color = ChampagneGold,
          )
        }
        if (onClose != null) {
          IconButton(
            onClick = onClose,
            modifier = Modifier.testTag("vastu_tips_close_button"),
          ) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = "Close page",
              tint = StarlightMuted,
            )
          }
        }
      }
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        val options = listOf("16 Directions / 16 दिशाएँ", "45 Devtas / 45 देवता")
        options.forEachIndexed { idx, label ->
          val selected = subTab == idx
          Surface(
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .clip(RoundedCornerShape(12.dp))
              .clickable { subTab = idx }
              .testTag(if (idx == 0) "vastu_tips_16_zones_btn" else "vastu_tips_45_devtas_btn"),
            color = if (selected) GoldContainer else IndigoElevated,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, if (selected) ChampagneGold else CelestialOutlineSubtle),
          ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
              Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) ChampagneGold else StarlightMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }
    }

    item {
      OutlinedTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        placeholder = {
          Text(
            if (subTab == 0) "Search direction (e.g. NE, Money, ईशान)..."
            else "Search devta (e.g. Brahma, Indra, कुबेर/सोम)...",
          )
        },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = StarlightMuted) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = ChampagneGold,
          unfocusedBorderColor = CelestialOutline,
          focusedContainerColor = MidnightSurface,
          unfocusedContainerColor = MidnightSurface,
          focusedTextColor = StarlightIvory,
          unfocusedTextColor = StarlightIvory,
        ),
      )
    }

    if (subTab == 0) {
      items(filteredZones, key = { it.code }) { zone ->
        VastuZoneTipCard(zone = zone)
      }
    } else {
      items(filteredDevtas, key = { it.number }) { devta ->
        VastuDevtaCard(devta = devta)
      }
    }
  }
}

@Composable
private fun VastuZoneTipCard(zone: VastuZoneInfo) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    color = MidnightSurface,
    border = BorderStroke(1.dp, CelestialOutlineSubtle),
    shadowElevation = 2.dp,
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Box(
          modifier = Modifier
            .size(46.dp)
            .clip(CircleShape)
            .background(GoldContainer),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = zone.code,
            style = MaterialTheme.typography.labelLarge,
            color = ChampagneGold,
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "${zone.nameEn} (${zone.nameHi})",
            style = MaterialTheme.typography.titleSmall,
            color = StarlightIvory,
          )
          Text(
            text = "${zone.degrees} · ${zone.elementEn} / ${zone.elementHi}",
            style = MaterialTheme.typography.labelSmall,
            color = StarlightDim,
          )
        }
      }
      Surface(
        shape = RoundedCornerShape(8.dp),
        color = TrineTealContainer,
      ) {
        Text(
          text = "Zone Focus: ${zone.attributeEn} · ${zone.attributeHi}",
          style = MaterialTheme.typography.labelSmall,
          color = TrineTeal,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
      }
      Text(
        text = "Colors / रंग: ${zone.colorsEn}",
        style = MaterialTheme.typography.labelSmall,
        color = AntiqueBrass,
      )
      Text(
        text = zone.tipEn,
        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
        color = StarlightIvory,
      )
      Text(
        text = zone.tipHi,
        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
        color = StarlightMuted,
      )
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = SquareCopperContainer,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = "Avoid / बचें: ${zone.avoidEn}\n${zone.avoidHi}",
          style = MaterialTheme.typography.labelSmall.copy(lineHeight = 16.sp),
          color = SquareCopper,
          modifier = Modifier.padding(8.dp),
        )
      }
    }
  }
}

@Composable
private fun VastuDevtaCard(devta: VastuDevtaInfo) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    color = MidnightSurface,
    border = BorderStroke(1.dp, AntiqueBrass.copy(alpha = 0.4f)),
    shadowElevation = 1.dp,
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Box(
          modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(ChampagneGold),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = devta.number.toString(),
            style = MaterialTheme.typography.labelMedium,
            color = Color.White,
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "${devta.nameEn} (${devta.nameHi})",
            style = MaterialTheme.typography.titleSmall,
            color = StarlightIvory,
          )
          Text(
            text = "${devta.ringEn} · ${devta.zoneCode} · ${devta.ringHi}",
            style = MaterialTheme.typography.labelSmall,
            color = ChampagneGold,
          )
        }
      }
      Text(
        text = "${devta.powerEn} / ${devta.powerHi}",
        style = MaterialTheme.typography.labelMedium,
        color = TrineTeal,
      )
      Text(
        text = devta.tipEn,
        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
        color = StarlightIvory,
      )
      Text(
        text = devta.tipHi,
        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
        color = StarlightMuted,
      )
    }
  }
}

@Composable
fun VastuEntryGatesTabContent(
  onClose: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  var selectedSide by remember { mutableStateOf("ALL") }

  val sides = listOf(
    "ALL" to "All 32",
    "N" to "North (N1–N8)",
    "E" to "East (E1–E8)",
    "S" to "South (S1–S8)",
    "W" to "West (W1–W8)",
  )

  val filteredGates = remember(selectedSide) {
    if (selectedSide == "ALL") VASTU_32_ENTRY_GATES
    else VASTU_32_ENTRY_GATES.filter { it.side == selectedSide }
  }

  val auspiciousCount = remember(filteredGates) { filteredGates.count { it.status == GateStatus.AUSPICIOUS } }
  val mixedCount = remember(filteredGates) { filteredGates.count { it.status == GateStatus.MIXED } }
  val inauspiciousCount = remember(filteredGates) { filteredGates.count { it.status == GateStatus.INAUSPICIOUS } }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .widthIn(max = 660.dp),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          Text(
            text = "32 Entry Gates & Consequences",
            style = MaterialTheme.typography.titleLarge,
            color = StarlightIvory,
          )
          Text(
            text = "32 मुख्य प्रवेश द्वारों के परिणाम (वैदिक वास्तु व महावास्तु)",
            style = MaterialTheme.typography.bodySmall,
            color = ChampagneGold,
          )
        }
        if (onClose != null) {
          IconButton(
            onClick = onClose,
            modifier = Modifier.testTag("vastu_gates_close_button"),
          ) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = "Close page",
              tint = StarlightMuted,
            )
          }
        }
      }
    }

    item {
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(sides) { (key, label) ->
          val selected = selectedSide == key
          FilterChip(
            selected = selected,
            onClick = { selectedSide = key },
            label = { Text(label, maxLines = 1) },
            colors = FilterChipDefaults.filterChipColors(
              containerColor = IndigoElevated,
              labelColor = StarlightMuted,
              selectedContainerColor = GoldContainer,
              selectedLabelColor = ChampagneGold,
            ),
            modifier = Modifier.heightIn(min = 48.dp),
          )
        }
      }
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        GateLegendPill("✓ $auspiciousCount Auspicious / शुभ", PaymentGreen, PaymentGreenContainer, Modifier.weight(1f))
        GateLegendPill("~ $mixedCount Mixed / मिश्रित", PaymentYellowText, PaymentYellowContainer, Modifier.weight(1f))
        GateLegendPill("! $inauspiciousCount Negative / अशुभ", SquareCopper, SquareCopperContainer, Modifier.weight(1f))
      }
    }

    items(filteredGates, key = { it.code }) { gate ->
      VastuEntryGateCard(gate = gate)
    }
  }
}

@Composable
private fun GateLegendPill(
  text: String,
  fg: Color,
  bg: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(10.dp),
    color = bg,
    border = BorderStroke(1.dp, fg.copy(alpha = 0.4f)),
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
      color = fg,
      maxLines = 2,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
    )
  }
}

@Composable
private fun VastuEntryGateCard(gate: VastuEntryGate) {
  val (fg, bg, border) = when (gate.status) {
    GateStatus.AUSPICIOUS -> Triple(PaymentGreen, PaymentGreenContainer, PaymentGreen.copy(alpha = 0.55f))
    GateStatus.MIXED -> Triple(PaymentYellowText, PaymentYellowContainer, PaymentYellow.copy(alpha = 0.65f))
    GateStatus.INAUSPICIOUS -> Triple(SquareCopper, SquareCopperContainer, SquareCopper.copy(alpha = 0.45f))
  }

  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    color = MidnightSurface,
    border = BorderStroke(1.2.dp, border),
    shadowElevation = 1.dp,
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Box(
          modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(bg),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = gate.code,
            style = MaterialTheme.typography.titleSmall,
            color = fg,
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "${gate.deityEn} · ${gate.deityHi}",
            style = MaterialTheme.typography.titleSmall,
            color = StarlightIvory,
          )
          Text(
            text = "${gate.status.labelEn} / ${gate.status.labelHi}",
            style = MaterialTheme.typography.labelSmall,
            color = fg,
          )
        }
      }
      Text(
        text = gate.consequenceEn,
        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
        color = StarlightIvory,
      )
      Text(
        text = gate.consequenceHi,
        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
        color = StarlightMuted,
      )
    }
  }
}

@Composable
fun VastuRecordsTabContent(
  records: List<VastuRecordEntity>,
  waitingListEntries: List<WaitingListEntity> = emptyList(),
  onAddNewRecord: () -> Unit,
  onLoadRecord: (VastuRecordEntity) -> Unit,
  onWantRemedyForRecord: (VastuRecordEntity) -> Unit,
  onDeleteRecord: (Long) -> Unit,
  onClose: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val dateFmt = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()) }
  val nowMillis = rememberCurrentEpochMillis()

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .widthIn(max = 660.dp),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Saved Vastu Records (${records.size})",
            style = MaterialTheme.typography.titleLarge,
            color = StarlightIvory,
          )
          Text(
            text = "सभी सहेजे गए वास्तु रिकॉर्ड",
            style = MaterialTheme.typography.bodySmall,
            color = ChampagneGold,
          )
        }
        Button(
          onClick = onAddNewRecord,
          colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Color.White),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag("vastu_records_add_new_btn"),
        ) {
          Icon(Icons.Default.Add, contentDescription = "Add new Vastu record", modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(4.dp))
          Text("New", style = MaterialTheme.typography.labelLarge)
        }
        if (onClose != null) {
          IconButton(
            onClick = onClose,
            modifier = Modifier.testTag("vastu_records_close_button"),
          ) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = "Close page",
              tint = StarlightMuted,
            )
          }
        }
      }
    }

    if (records.isEmpty()) {
      item {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(18.dp),
          color = MidnightSurface,
          border = BorderStroke(1.dp, CelestialOutlineSubtle),
        ) {
          Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = Icons.Default.FolderOpen,
              contentDescription = null,
              tint = ChampagneGold,
              modifier = Modifier.size(40.dp),
            )
            Text(
              text = "No Saved Vastu Records Yet",
              style = MaterialTheme.typography.titleMedium,
              color = StarlightIvory,
            )
            Text(
              text = "Tap the + button in the top-right corner of the Vastu Treatment Form to save multiple properties or clients.\nकई रिकॉर्ड जोड़ने के लिए फॉर्म में ऊपर दाईं ओर + बटन दबाएँ।",
              style = MaterialTheme.typography.bodySmall,
              color = StarlightMuted,
            )
            OutlinedButton(
              onClick = onAddNewRecord,
              border = BorderStroke(1.dp, ChampagneGold),
              modifier = Modifier.heightIn(min = 48.dp),
            ) {
              Text("Open Treatment Form / फॉर्म खोलें", color = ChampagneGold)
            }
          }
        }
      }
    } else {
      items(records, key = { it.id }) { record ->
        val linkedEntries = waitingListEntries.filter { it.vastuRecordId == record.id }
        val hasPaymentConfirmed = linkedEntries.any { it.paymentConfirmed }
        val hasTreatmentConfirmed = linkedEntries.any { it.isConfirmed }
        val recordPackageLock = remember(record.id, waitingListEntries, nowMillis) {
          PackageLockHelper.vastuLockForRecord(
            vastuRecordId = record.id,
            waitingListEntries = waitingListEntries,
            nowMillis = nowMillis,
          )
        }
        val thumb = remember(record.screenshotFilePath) {
          if (record.screenshotFilePath.isNotBlank()) {
            val f = File(record.screenshotFilePath)
            if (f.exists()) BitmapFactory.decodeFile(f.absolutePath)?.asImageBitmap() else null
          } else null
        }

        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .testTag("vastu_record_card_${record.id}"),
          shape = RoundedCornerShape(18.dp),
          color = MidnightSurface,
          border = BorderStroke(1.dp, CelestialOutline),
          shadowElevation = 2.dp,
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.Top,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                  text = record.name.ifBlank { "Unnamed Property" },
                  style = MaterialTheme.typography.titleMedium,
                  color = StarlightIvory,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = dateFmt.format(Date(record.createdAtMillis)),
                  style = MaterialTheme.typography.labelSmall,
                  color = StarlightDim,
                )
                if (record.contactNumber.isNotBlank()) {
                  Text(
                    text = "Phone: ${record.contactNumber}",
                    style = MaterialTheme.typography.bodySmall,
                    color = StarlightMuted,
                  )
                }
                if (record.address.isNotBlank()) {
                  Text(
                    text = record.address,
                    style = MaterialTheme.typography.bodySmall,
                    color = StarlightMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
              if (!hasTreatmentConfirmed) {
                IconButton(onClick = { onLoadRecord(record) }) {
                  Icon(Icons.Default.Edit, contentDescription = "Edit Vastu record", tint = ChampagneGold)
                }
              }
              if (!hasPaymentConfirmed) {
                IconButton(
                  onClick = { onDeleteRecord(record.id) },
                  modifier = Modifier.testTag("delete_vastu_record_${record.id}"),
                ) {
                  Icon(Icons.Default.Delete, contentDescription = "Delete Vastu record", tint = SquareCopper)
                }
              }
            }

            if (record.facingCode.isNotBlank()) {
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = PaymentGreenContainer,
                border = BorderStroke(1.dp, PaymentGreen.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
              ) {
                val coord = if (record.latitude != null && record.longitude != null) {
                  String.format(Locale.US, "\nLat %.6f, Lon %.6f", record.latitude, record.longitude)
                } else ""
                Text(
                  text = "Main Door: ${record.facingNameEn} (${record.azimuthDegrees.toInt()}°) · ${record.facingNameHi}$coord",
                  style = MaterialTheme.typography.labelSmall,
                  color = PaymentGreen,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
              }
            }

            if (thumb != null) {
              Image(
                bitmap = thumb,
                contentDescription = "Compass screenshot for ${record.name}",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                  .fillMaxWidth()
                  .height(150.dp)
                  .clip(RoundedCornerShape(12.dp)),
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              if (!hasTreatmentConfirmed) {
                OutlinedButton(
                  onClick = { onLoadRecord(record) },
                  modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp),
                  shape = RoundedCornerShape(12.dp),
                  border = BorderStroke(1.dp, CelestialOutline),
                ) {
                  Text("Open in Form", color = ChampagneGold, style = MaterialTheme.typography.labelMedium)
                }
              } else {
                Surface(
                  modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp),
                  shape = RoundedCornerShape(12.dp),
                  color = TrineTealContainer,
                  border = BorderStroke(1.dp, TrineTeal.copy(alpha = 0.5f)),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                  ) {
                    Icon(
                      imageVector = Icons.Default.Lock,
                      contentDescription = "Confirmed and locked",
                      tint = TrineTeal,
                      modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                      text = "Confirmed · Locked",
                      color = TrineTeal,
                      style = MaterialTheme.typography.labelMedium,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                }
              }
              if (recordPackageLock != null) {
                Surface(
                  modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("locked_vastu_remedy_${record.id}"),
                  shape = RoundedCornerShape(12.dp),
                  color = SquareCopperContainer,
                  border = BorderStroke(1.dp, SquareCopper.copy(alpha = 0.65f)),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                  ) {
                    Icon(
                      imageVector = Icons.Default.Lock,
                      contentDescription = "Remedy locked until ${recordPackageLock.unlockDateLabel}",
                      tint = SquareCopper,
                      modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(5.dp))
                    val compactLeft = if (recordPackageLock.clock.daysLeft >= 1L) {
                      "${recordPackageLock.clock.daysLeft}d left"
                    } else if (recordPackageLock.clock.hoursLeft >= 1L) {
                      "${recordPackageLock.clock.hoursLeft}h ${recordPackageLock.clock.minutesLeft}m left"
                    } else {
                      "${recordPackageLock.clock.minutesLeft}m ${recordPackageLock.clock.secondsLeft}s left"
                    }
                    Text(
                      text = "Locked · $compactLeft",
                      color = SquareCopper,
                      style = MaterialTheme.typography.labelMedium,
                      fontWeight = FontWeight.SemiBold,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                }
              } else {
                Button(
                  onClick = { onWantRemedyForRecord(record) },
                  modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp),
                  shape = RoundedCornerShape(12.dp),
                  colors = ButtonDefaults.buttonColors(containerColor = TrineTeal, contentColor = Color.White),
                ) {
                  Text("Get Remedy", style = MaterialTheme.typography.labelMedium)
                }
              }
            }
          }
        }
      }
    }
  }
}
