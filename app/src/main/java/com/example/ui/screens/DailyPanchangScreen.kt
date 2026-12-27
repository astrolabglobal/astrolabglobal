package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.astrology.CityLocation
import com.example.astrology.IndiaCitiesDatabase
import com.example.astrology.PanchangEngine
import com.example.astrology.PanchangSlot
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.CelestialOutlineSubtle
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.PaymentGreen
import com.example.ui.theme.PaymentGreenContainer
import com.example.ui.theme.SquareCopper
import com.example.ui.theme.SquareCopperContainer
import com.example.ui.theme.StarlightDim
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.TrineTeal
import java.util.Calendar
import java.util.TimeZone

private val QuickPanchangCities = listOf("New Delhi", "Mumbai", "Varanasi", "Jaipur", "Kolkata", "Bengaluru", "Chennai", "Amritsar")

@Composable
fun DailyPanchangScreen(
  onBackHome: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(enabled = true) {
    onBackHome()
  }

  val cities = remember {
    QuickPanchangCities.mapNotNull { target ->
      IndiaCitiesDatabase.CITIES.firstOrNull { it.name.equals(target, ignoreCase = true) }
    }.ifEmpty { listOf(CityLocation("New Delhi", "Delhi (NCT)", 28.6139, 77.2090, 330)) }
  }

  var dayOffset by remember { mutableIntStateOf(0) }
  var selectedCity by remember { mutableStateOf(cities.first()) }

  val report = remember(dayOffset, selectedCity) {
    val cal = Calendar.getInstance(TimeZone.getTimeZone("GMT+05:30")).apply {
      add(Calendar.DAY_OF_MONTH, dayOffset)
    }
    PanchangEngine.calculate(
      year = cal.get(Calendar.YEAR),
      month = cal.get(Calendar.MONTH) + 1,
      day = cal.get(Calendar.DAY_OF_MONTH),
      location = selectedCity,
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
        .widthIn(max = 660.dp),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Top bar
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          IconButton(
            onClick = onBackHome,
            modifier = Modifier.testTag("panchang_back_btn"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back to Home",
              tint = StarlightIvory,
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Daily Panchang",
              style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
              color = StarlightIvory,
            )
            Text(
              text = "दैनिक पंचांग · Lahiri Sidereal (IST)",
              style = MaterialTheme.typography.bodySmall,
              color = StarlightMuted,
            )
          }
          if (dayOffset != 0) {
            TextButton(onClick = { dayOffset = 0 }) {
              Icon(Icons.Default.Today, contentDescription = null, modifier = Modifier.size(16.dp))
              Text("Today", modifier = Modifier.padding(start = 4.dp))
            }
          }
          IconButton(
            onClick = onBackHome,
            modifier = Modifier.testTag("panchang_close_btn"),
          ) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = "Close page",
              tint = StarlightMuted,
            )
          }
        }
      }

      // Date navigation bar
      item {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(16.dp),
          color = Color.White,
          border = BorderStroke(1.dp, CelestialOutlineSubtle),
          shadowElevation = 1.dp,
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            IconButton(
              onClick = { dayOffset -= 1 },
              modifier = Modifier.testTag("panchang_prev_day"),
            ) {
              Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous day")
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(
                text = "${report.dateLabel} · ${report.varaEn}",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = StarlightIvory,
              )
              Text(
                text = "${report.varaHi} · ${report.samvatLabel}",
                style = MaterialTheme.typography.labelSmall,
                color = StarlightMuted,
              )
            }
            IconButton(
              onClick = { dayOffset += 1 },
              modifier = Modifier.testTag("panchang_next_day"),
            ) {
              Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next day")
            }
          }
        }
      }

      // City selector row
      item {
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          item {
            Icon(
              imageVector = Icons.Default.LocationOn,
              contentDescription = "City",
              tint = TrineTeal,
              modifier = Modifier.size(18.dp),
            )
          }
          items(cities) { city ->
            val selected = city.name == selectedCity.name
            FilterChip(
              selected = selected,
              onClick = { selectedCity = city },
              label = { Text(city.name, style = MaterialTheme.typography.labelMedium) },
              colors = FilterChipDefaults.filterChipColors(
                containerColor = Color.White,
                selectedContainerColor = TrineTeal,
                selectedLabelColor = Color.White,
              ),
            )
          }
        }
      }

      // Hero Sunrise/Sunset & Paksha Card
      item {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(22.dp),
          color = Color(0xFF4B230E),
          border = BorderStroke(1.2.dp, AntiqueBrass),
          shadowElevation = 3.dp,
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .background(
                Brush.horizontalGradient(
                  listOf(Color(0xFF5D2A0C), Color(0xFFE65100)),
                ),
              )
              .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = "${report.pakshaEn} · ${report.pakshaHi}",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = Color(0xFFFFE7A3),
            )
            Text(
              text = "${report.tithiNameEn} (${report.tithiNameHi})",
              style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
              color = Color.White,
            )
            Text(
              text = "${report.tithiEndTime} · ${report.lunarIlluminationPct}% illuminated",
              style = MaterialTheme.typography.bodySmall,
              color = Color(0xFFFFF3E0),
            )
            HorizontalDivider(color = Color.White.copy(alpha = 0.25f))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                  Icon(Icons.Default.WbSunny, contentDescription = null, tint = Color(0xFFFFD86B), modifier = Modifier.size(16.dp))
                  Text("Sunrise (सूर्योदय)", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFFE7C2))
                }
                Text(report.sunrise, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
              }
              Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Day Length", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFFE7C2))
                Text(report.dayDuration, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
              }
              Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                  Text("Sunset (सूर्यास्त)", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFFE7C2))
                  Icon(Icons.Default.WbTwilight, contentDescription = null, tint = Color(0xFFFFD86B), modifier = Modifier.size(16.dp))
                }
                Text(report.sunset, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
              }
            }
          }
        }
      }

      if (report.bhadraAlert) {
        item {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = SquareCopperContainer,
            border = BorderStroke(1.dp, SquareCopper.copy(alpha = 0.45f)),
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(Icons.Default.WarningAmber, contentDescription = null, tint = SquareCopper)
              Text(
                text = "Bhadra (Vishti Karana) active today — defer new auspicious beginnings until ${report.karanaEndTime}.",
                style = MaterialTheme.typography.bodySmall,
                color = SquareCopper,
              )
            }
          }
        }
      }

      // 5 Limbs of Panchang (Pancha Anga)
      item {
        Text(
          text = "Panchang Limbs · पंचांग के 5 अंग",
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = StarlightIvory,
        )
      }

      item {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(18.dp),
          color = Color.White,
          border = BorderStroke(1.dp, CelestialOutlineSubtle),
          shadowElevation = 1.dp,
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            PanchangLimbRow("Tithi (तिथि)", "${report.tithiNameEn} · ${report.tithiNameHi}", "${report.tithiEndTime} (${report.tithiProgressPct}% elapsed)")
            HorizontalDivider(color = CelestialOutlineSubtle)
            PanchangLimbRow("Vara (वार)", "${report.varaEn} · ${report.varaHi}", "Lord: ${report.varaLord}")
            HorizontalDivider(color = CelestialOutlineSubtle)
            PanchangLimbRow("Nakshatra (नक्षत्र)", "${report.nakshatraEn} · ${report.nakshatraHi} (Pada ${report.nakshatraPada})", "${report.nakshatraEndTime} · Ruler: ${report.nakshatraLord}")
            HorizontalDivider(color = CelestialOutlineSubtle)
            PanchangLimbRow("Yoga (योग)", "${report.yogaEn} · ${report.yogaHi}", report.yogaEndTime)
            HorizontalDivider(color = CelestialOutlineSubtle)
            PanchangLimbRow("Karana (करण)", "${report.karanaEn} · ${report.karanaHi}", report.karanaEndTime)
            HorizontalDivider(color = CelestialOutlineSubtle)
            PanchangLimbRow("Sun & Moon Rashi", "Sun: ${report.sunSign} · Moon: ${report.moonSign}", "Solar Noon: ${report.solarNoon}")
          }
        }
      }

      // Auspicious timings
      item {
        Text(
          text = "Shubh Muhurta · शुभ मुहूर्त",
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = PaymentGreen,
        )
      }

      items(report.auspiciousSlots) { slot ->
        PanchangSlotCard(slot)
      }

      // Inauspicious timings
      item {
        Text(
          text = "Ashubh Kaal · अशुभ काल",
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = SquareCopper,
          modifier = Modifier.padding(top = 4.dp),
        )
      }

      items(report.inauspiciousSlots) { slot ->
        PanchangSlotCard(slot)
      }

      // Day Choghadiya
      item {
        Text(
          text = "Day Choghadiya · दिन चौघड़िया",
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = StarlightIvory,
          modifier = Modifier.padding(top = 4.dp),
        )
      }

      items(report.choghadiyaDay) { slot ->
        PanchangSlotCard(slot)
      }

      // Disha Shool & Daily Guidance
      item {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(18.dp),
          color = Color.White,
          border = BorderStroke(1.2.dp, ChampagneGold.copy(alpha = 0.35f)),
          shadowElevation = 1.dp,
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
              text = "Disha Shool & Daily Remedy · दिशा शूल",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              color = ChampagneGold,
            )
            Text(
              text = "Avoid long travel toward: ${report.dishaShool}",
              style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
              color = StarlightIvory,
            )
            Text(
              text = "Remedy: ${report.dishaRemedy}",
              style = MaterialTheme.typography.bodySmall,
              color = StarlightMuted,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = "Lucky Color: ${report.luckyColor} · Mantra: ${report.mantra}",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
              color = TrineTeal,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun PanchangLimbRow(
  label: String,
  value: String,
  subValue: String,
) {
  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Text(text = label, style = MaterialTheme.typography.labelSmall, color = StarlightDim)
    Text(text = value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = StarlightIvory)
    Text(text = subValue, style = MaterialTheme.typography.bodySmall, color = StarlightMuted)
  }
}

@Composable
private fun PanchangSlotCard(slot: PanchangSlot) {
  val accent = if (slot.isAuspicious) PaymentGreen else SquareCopper
  val bg = if (slot.isAuspicious) PaymentGreenContainer.copy(alpha = 0.55f) else SquareCopperContainer.copy(alpha = 0.55f)
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(14.dp),
    color = bg,
    border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = slot.title,
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = accent,
          modifier = Modifier.weight(1f),
        )
        Text(
          text = slot.timeRange,
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
          color = StarlightIvory,
        )
      }
      Text(
        text = slot.detail,
        style = MaterialTheme.typography.bodySmall,
        color = StarlightMuted,
      )
    }
  }
}
