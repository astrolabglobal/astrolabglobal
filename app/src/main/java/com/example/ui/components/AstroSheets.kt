package com.example.ui.components

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import com.example.astrology.AstroSettings
import com.example.astrology.BirthChartMeta
import com.example.astrology.ChartAspect
import com.example.astrology.CityLocation
import com.example.astrology.ClientIdentityHelper
import com.example.astrology.EphemerisEngine
import com.example.astrology.HouseSystem
import com.example.astrology.IndiaCitiesDatabase
import com.example.astrology.Interpretations
import com.example.astrology.OrbPreset
import com.example.astrology.PlanetPosition
import com.example.astrology.ZodiacSystem
import com.example.ui.theme.CelestialOutline
import com.example.ui.theme.CelestialOutlineSubtle
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.IndigoElevated
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.SquareCopper
import com.example.ui.theme.SquareCopperContainer
import com.example.ui.theme.StarlightDim
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted
import java.io.File
import java.io.FileOutputStream
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlanetDetailSheet(
  position: PlanetPosition,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(
    skipPartiallyExpanded = true,
    confirmValueChange = { it != SheetValue.Hidden },
  )
  val pColor = Color(Interpretations.planetColorHex(position.planet))
  val elColor = elementColor(position.sign.element)
  val (houseTitle, houseDesc) = Interpretations.houseTheme(position.house)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    sheetGesturesEnabled = false,
    dragHandle = null,
    properties = ModalBottomSheetProperties(shouldDismissOnBackPress = true),
    containerColor = MidnightSurface,
    contentColor = StarlightIvory,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 22.dp)
        .padding(bottom = 24.dp)
        .navigationBarsPadding(),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Box(
          modifier = Modifier
            .size(54.dp)
            .clip(CircleShape)
            .background(pColor.copy(alpha = 0.16f))
            .border(1.4.dp, pColor.copy(alpha = 0.6f), CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = position.planet.glyph,
            color = pColor,
            fontSize = if (position.planet.glyph.length > 1) 16.sp else 26.sp,
            fontWeight = FontWeight.Bold,
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "${position.planet.vedicName} (${position.planet.displayName}) in ${position.sign.vedicName}",
            style = MaterialTheme.typography.headlineMedium,
            color = StarlightIvory,
          )
          Text(
            text = "${position.formattedDegree()} · Bhava ${position.house} · ${position.nakshatraLabel()}${if (position.isRetrograde) " · Vakri (R)" else ""}",
            style = MaterialTheme.typography.labelMedium,
            color = ChampagneGold,
          )
        }
        IconButton(onClick = onDismiss) {
          Icon(Icons.Default.Close, contentDescription = "Close planet details", tint = StarlightMuted)
        }
      }

      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        MetaTag("Rashi ${position.sign.rashiNumber}", elColor)
        MetaTag("Lord: ${position.nakshatra.ruler}", ChampagneGold)
        MetaTag(position.sign.modality.displayName, StarlightMuted)
        if (position.isRetrograde) {
          MetaTag("Retrograde ℞", SquareCopper)
        }
      }

      Surface(
        shape = RoundedCornerShape(16.dp),
        color = IndigoElevated,
        border = BorderStroke(1.dp, CelestialOutlineSubtle),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = position.planet.archetype,
            style = MaterialTheme.typography.titleSmall,
            color = ChampagneGold,
          )
          Text(
            text = Interpretations.planetInSignSummary(position),
            style = MaterialTheme.typography.bodyLarge,
            color = StarlightIvory.copy(alpha = 0.92f),
          )
        }
      }

      Surface(
        shape = RoundedCornerShape(16.dp),
        color = IndigoElevated.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, CelestialOutlineSubtle),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            text = houseTitle,
            style = MaterialTheme.typography.titleSmall,
            color = elColor,
          )
          Text(
            text = houseDesc,
            style = MaterialTheme.typography.bodyMedium,
            color = StarlightMuted,
          )
        }
      }

      if (position.speedPerDay != 0.0) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = "Ecliptic Longitude",
            style = MaterialTheme.typography.bodySmall,
            color = StarlightDim,
          )
          Text(
            text = "%.2f°  (%.2f°/day)".format(position.longitude, position.speedPerDay),
            style = MaterialTheme.typography.labelMedium,
            color = StarlightMuted,
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AspectDetailSheet(
  aspect: ChartAspect,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(
    skipPartiallyExpanded = true,
    confirmValueChange = { it != SheetValue.Hidden },
  )
  val aColor = aspectColor(aspect.type.nature)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    sheetGesturesEnabled = false,
    dragHandle = null,
    properties = ModalBottomSheetProperties(shouldDismissOnBackPress = true),
    containerColor = MidnightSurface,
    contentColor = StarlightIvory,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 22.dp)
        .padding(bottom = 24.dp)
        .navigationBarsPadding(),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Box(
          modifier = Modifier
            .size(52.dp)
            .clip(CircleShape)
            .background(aColor.copy(alpha = 0.16f))
            .border(1.4.dp, aColor.copy(alpha = 0.6f), CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          Text(text = aspect.type.glyph, color = aColor, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "${aspect.labelA} ${aspect.type.displayName} ${aspect.labelB}",
            style = MaterialTheme.typography.headlineMedium,
            color = StarlightIvory,
          )
          Text(
            text = "Exact ${aspect.type.angle.toInt()}° · Orb ${aspect.formattedOrb()} · ${if (aspect.isApplying) "Applying" else "Separating"}",
            style = MaterialTheme.typography.labelMedium,
            color = aColor,
          )
        }
        IconButton(onClick = onDismiss) {
          Icon(Icons.Default.Close, contentDescription = "Close aspect details", tint = StarlightMuted)
        }
      }

      Surface(
        shape = RoundedCornerShape(16.dp),
        color = IndigoElevated,
        border = BorderStroke(1.dp, aColor.copy(alpha = 0.3f)),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = aspect.type.summary,
            style = MaterialTheme.typography.titleSmall,
            color = aColor,
          )
          Text(
            text = Interpretations.aspectDelineation(aspect),
            style = MaterialTheme.typography.bodyLarge,
            color = StarlightIvory.copy(alpha = 0.92f),
          )
        }
      }
    }
  }
}

@Composable
private fun MetaTag(text: String, color: Color) {
  Box(
    modifier = Modifier
      .clip(RoundedCornerShape(8.dp))
      .background(color.copy(alpha = 0.14f))
      .border(0.8.dp, color.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
      .padding(horizontal = 9.dp, vertical = 4.dp),
  ) {
    Text(text = text, style = MaterialTheme.typography.labelSmall, color = color)
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BirthChartEditorSheet(
  existing: BirthChartMeta?,
  lockedSenderPromoterId: String? = null,
  lockedSenderName: String? = null,
  autoFillPromoterId: String? = null,
  autoFillPromoterName: String? = null,
  onSave: (BirthChartMeta) -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(
    skipPartiallyExpanded = true,
    confirmValueChange = { it != SheetValue.Hidden },
  )
  val now = remember { Calendar.getInstance() }

  var name by remember { mutableStateOf(existing?.name ?: "") }
  var phoneNumber by remember { mutableStateOf(existing?.phoneNumber ?: "") }
  var yearText by remember { mutableStateOf((existing?.year ?: 1995).toString()) }
  var monthText by remember { mutableStateOf((existing?.month ?: 6).toString()) }
  var dayText by remember { mutableStateOf((existing?.day ?: 15).toString()) }
  var hourText by remember { mutableStateOf((existing?.hour ?: 12).toString()) }
  var minuteText by remember { mutableStateOf((existing?.minute ?: 0).toString()) }
  var locationName by remember { mutableStateOf(existing?.locationName ?: "New Delhi, Delhi (NCT)") }
  var latitude by remember { mutableDoubleStateOf(existing?.latitude ?: 28.6139) }
  var longitude by remember { mutableDoubleStateOf(existing?.longitude ?: 77.2090) }
  var utcOffsetMin by remember { mutableIntStateOf(existing?.utcOffsetMinutes ?: 330) }
  var notes by remember { mutableStateOf(existing?.notes ?: "") }
  val initialPromoterRef = remember(existing?.notes, lockedSenderPromoterId, autoFillPromoterId) {
    when {
      !lockedSenderPromoterId.isNullOrBlank() -> lockedSenderPromoterId
      existing != null -> existing.notes.let { ClientIdentityHelper.extractField(it, ClientIdentityHelper.PROMOTER_REF_PREFIX) }.orEmpty()
      !autoFillPromoterId.isNullOrBlank() -> autoFillPromoterId
      else -> ""
    }
  }
  var promoterMode by remember(initialPromoterRef) {
    mutableStateOf(
      if (initialPromoterRef.isNotBlank() && !initialPromoterRef.equals("SELF", ignoreCase = true)) {
        "PROMOTER_ID"
      } else {
        "SELF"
      }
    )
  }
  var promoterIdInput by remember(initialPromoterRef) {
    mutableStateOf(
      if (initialPromoterRef.equals("SELF", ignoreCase = true)) "" else initialPromoterRef
    )
  }
  var showCityPicker by remember { mutableStateOf(false) }
  var cityScope by remember { mutableIntStateOf(0) } // 0 = India, 1 = World, 2 = Custom
  var selectedState by remember { mutableStateOf("All") }
  var cityQuery by remember { mutableStateOf("") }
  var customPlace by remember { mutableStateOf(locationName) }
  var customLatText by remember { mutableStateOf("%.4f".format(latitude)) }
  var customLonText by remember { mutableStateOf("%.4f".format(longitude)) }
  var customTzText by remember { mutableStateOf("%.1f".format(utcOffsetMin / 60.0)) }
  val context = LocalContext.current
  var errorMsg by remember { mutableStateOf<String?>(null) }

  // Birth accuracy confirmation dialog state
  var showAccuracyDialog by remember { mutableStateOf(false) }
  var accuracyStep by remember { mutableIntStateOf(0) } // 0=Main Question, 1=Nearby Time, 2=Month/Year Unsure Photo
  var pendingMeta by remember { mutableStateOf<BirthChartMeta?>(null) }
  var nearbyHourText by remember { mutableStateOf("12") }
  var nearbyMinuteText by remember { mutableStateOf("0") }
  var clientPhotoPath by remember {
    mutableStateOf(
      existing?.notes?.let { ClientIdentityHelper.extractField(it, ClientIdentityHelper.CLIENT_PHOTO_PREFIX) }.orEmpty()
    )
  }
  var pendingSelfieFile by remember { mutableStateOf<File?>(null) }
  var dialogError by remember { mutableStateOf<String?>(null) }

  val selfieLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.TakePicture(),
  ) { success ->
    val file = pendingSelfieFile
    if (success && file != null && file.exists()) {
      clientPhotoPath = file.absolutePath
      dialogError = null
    }
  }

  val cameraPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission(),
  ) { granted ->
    if (granted) {
      val file = createClientPhotoFile(context)
      pendingSelfieFile = file
      val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
      selfieLauncher.launch(uri)
    } else {
      dialogError = "Camera permission is required for selfie. You can also upload from Gallery."
    }
  }

  val galleryPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri: Uri? ->
    if (uri != null) {
      val copied = copyUriToClientPhotoFile(context, uri)
      if (copied != null) {
        clientPhotoPath = copied.absolutePath
        dialogError = null
      } else {
        dialogError = "Could not load selected image. Please try another photo."
      }
    }
  }

  val filteredCities = remember(cityQuery, cityScope, selectedState) {
    val source = if (cityScope == 0) {
      if (selectedState == "All") IndiaCitiesDatabase.CITIES
      else IndiaCitiesDatabase.CITIES.filter { it.country == selectedState }
    } else {
      EphemerisEngine.WORLD_CITIES
    }
    val q = cityQuery.trim()
    if (q.isEmpty()) source
    else source.filter {
      it.name.contains(q, ignoreCase = true) || it.country.contains(q, ignoreCase = true)
    }
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    sheetGesturesEnabled = false,
    dragHandle = null,
    properties = ModalBottomSheetProperties(shouldDismissOnBackPress = true),
    containerColor = MidnightSurface,
    contentColor = StarlightIvory,
  ) {
    if (showCityPicker) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(max = 580.dp)
          .padding(horizontal = 20.dp)
          .padding(bottom = 20.dp)
          .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text("Place of Birth", style = MaterialTheme.typography.headlineMedium, color = StarlightIvory)
            Text(
              text = "${IndiaCitiesDatabase.CITIES.size} Indian cities across all states & UTs",
              style = MaterialTheme.typography.bodySmall,
              color = StarlightMuted,
            )
          }
          IconButton(onClick = { showCityPicker = false }) {
            Icon(Icons.Default.Close, contentDescription = "Close city picker", tint = StarlightMuted)
          }
        }

        // Scope selector: India | World | Custom
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
          listOf("India", "World", "Custom").forEachIndexed { idx, label ->
            val selected = cityScope == idx
            FilterChip(
              selected = selected,
              onClick = { cityScope = idx },
              label = { Text(label) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = GoldContainer,
                selectedLabelColor = ChampagneGold,
              ),
              modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("city_scope_${label.lowercase()}"),
            )
          }
        }

        if (cityScope == 2) {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
              value = customPlace,
              onValueChange = { customPlace = it },
              label = { Text("Village / Town / City") },
              singleLine = true,
              modifier = Modifier.fillMaxWidth(),
              colors = astroTextFieldColors(),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              OutlinedTextField(
                value = customLatText,
                onValueChange = { customLatText = it },
                label = { Text("Latitude") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f),
                colors = astroTextFieldColors(),
              )
              OutlinedTextField(
                value = customLonText,
                onValueChange = { customLonText = it },
                label = { Text("Longitude") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f),
                colors = astroTextFieldColors(),
              )
            }
            OutlinedTextField(
              value = customTzText,
              onValueChange = { customTzText = it },
              label = { Text("UTC Offset Hours (e.g. 5.5 for IST)") },
              singleLine = true,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
              modifier = Modifier.fillMaxWidth(),
              colors = astroTextFieldColors(),
            )
            Button(
              onClick = {
                val lat = customLatText.toDoubleOrNull()?.coerceIn(-89.9, 89.9) ?: 28.6139
                val lon = customLonText.toDoubleOrNull()?.coerceIn(-180.0, 180.0) ?: 77.2090
                val tzH = customTzText.toDoubleOrNull()?.coerceIn(-12.0, 14.0) ?: 5.5
                locationName = customPlace.trim().ifEmpty { "Custom Location" }
                latitude = lat
                longitude = lon
                utcOffsetMin = (tzH * 60.0).toInt()
                showCityPicker = false
              },
              colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianNight),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp),
            ) {
              Text("Use Custom Coordinates", style = MaterialTheme.typography.titleSmall)
            }
          }
        } else {
          OutlinedTextField(
            value = cityQuery,
            onValueChange = { cityQuery = it },
            placeholder = {
              Text(if (cityScope == 0) "Search city or state (e.g. Jaipur, Bihar)..." else "Search world city or country...")
            },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("city_search_input"),
            colors = astroTextFieldColors(),
          )

          if (cityScope == 0) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              item {
                FilterChip(
                  selected = selectedState == "All",
                  onClick = { selectedState = "All" },
                  label = { Text("All States") },
                  colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = GoldContainer,
                    selectedLabelColor = ChampagneGold,
                  ),
                  modifier = Modifier.heightIn(min = 48.dp),
                )
              }
              items(IndiaCitiesDatabase.STATES) { state ->
                FilterChip(
                  selected = selectedState == state,
                  onClick = { selectedState = state },
                  label = { Text(state) },
                  colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = GoldContainer,
                    selectedLabelColor = ChampagneGold,
                  ),
                  modifier = Modifier.heightIn(min = 48.dp),
                )
              }
            }
          }

          LazyColumn(
            modifier = Modifier.weight(1f, fill = false),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            items(filteredCities, key = { "${it.name}_${it.country}" }) { city: CityLocation ->
              Surface(
                modifier = Modifier
                  .fillMaxWidth()
                  .heightIn(min = 54.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .clickable {
                    locationName = city.displayLabel
                    latitude = city.latitude
                    longitude = city.longitude
                    utcOffsetMin = city.utcOffsetMinutes
                    customPlace = city.displayLabel
                    customLatText = "%.4f".format(city.latitude)
                    customLonText = "%.4f".format(city.longitude)
                    customTzText = "%.1f".format(city.utcOffsetMinutes / 60.0)
                    showCityPicker = false
                  },
                color = IndigoElevated,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, CelestialOutlineSubtle),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(city.name, style = MaterialTheme.typography.titleSmall, color = StarlightIvory)
                    val latDir = if (city.latitude >= 0) "N" else "S"
                    val lonDir = if (city.longitude >= 0) "E" else "W"
                    Text(
                      "${city.country} · %.2f°$latDir, %.2f°$lonDir".format(
                        kotlin.math.abs(city.latitude),
                        kotlin.math.abs(city.longitude),
                      ),
                      style = MaterialTheme.typography.labelSmall,
                      color = StarlightMuted,
                    )
                  }
                  Text(
                    formatUtcOffset(city.utcOffsetMinutes),
                    style = MaterialTheme.typography.labelMedium,
                    color = ChampagneGold,
                  )
                }
              }
            }
          }
        }
      }
    } else {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 22.dp)
          .padding(bottom = 24.dp)
          .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = if (existing == null) "Cast Birth Chart" else "Edit Birth Chart",
            style = MaterialTheme.typography.headlineMedium,
            color = StarlightIvory,
          )
          IconButton(onClick = onDismiss) {
            Icon(Icons.Default.Close, contentDescription = "Close editor", tint = StarlightMuted)
          }
        }

        OutlinedTextField(
          value = name,
          onValueChange = { name = it; errorMsg = null },
          label = { Text("Name / Label") },
          placeholder = { Text("e.g. Natal Chart") },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("chart_name_input"),
          colors = astroTextFieldColors(),
        )

        OutlinedTextField(
          value = phoneNumber,
          onValueChange = { phoneNumber = it; errorMsg = null },
          label = { Text("Phone Number (WhatsApp) / फ़ोन नंबर (व्हाट्सएप)") },
          placeholder = { Text("e.g. +91 9876543210") },
          supportingText = {
            Text(
              text = "Must be active on WhatsApp · यह नंबर WhatsApp पर होना आवश्यक है",
              style = MaterialTheme.typography.labelSmall,
              color = ChampagneGold,
            )
          },
          leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = ChampagneGold) },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("chart_phone_input"),
          colors = astroTextFieldColors(),
        )

        Text("Birth Date", style = MaterialTheme.typography.labelLarge, color = ChampagneGold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = yearText,
            onValueChange = { yearText = it.filter(Char::isDigit).take(4) },
            label = { Text("Year") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(1.3f),
            colors = astroTextFieldColors(),
          )
          OutlinedTextField(
            value = monthText,
            onValueChange = { monthText = it.filter(Char::isDigit).take(2) },
            label = { Text("Month") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(1f),
            colors = astroTextFieldColors(),
          )
          OutlinedTextField(
            value = dayText,
            onValueChange = { dayText = it.filter(Char::isDigit).take(2) },
            label = { Text("Day") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(1f),
            colors = astroTextFieldColors(),
          )
        }

        Text("Birth Time (24h Local)", style = MaterialTheme.typography.labelLarge, color = ChampagneGold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = hourText,
            onValueChange = { hourText = it.filter(Char::isDigit).take(2) },
            label = { Text("Hour (0–23)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(1f),
            colors = astroTextFieldColors(),
          )
          OutlinedTextField(
            value = minuteText,
            onValueChange = { minuteText = it.filter(Char::isDigit).take(2) },
            label = { Text("Minute (0–59)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(1f),
            colors = astroTextFieldColors(),
          )
        }

        Text("Birth Location", style = MaterialTheme.typography.labelLarge, color = ChampagneGold)
        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { showCityPicker = true }
            .testTag("pick_city_button"),
          color = IndigoElevated,
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, CelestialOutline),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(Icons.Default.LocationOn, contentDescription = null, tint = ChampagneGold)
            Column(modifier = Modifier.weight(1f)) {
              Text(locationName, style = MaterialTheme.typography.titleSmall, color = StarlightIvory)
              Text(
                "%.2f°, %.2f° · ${formatUtcOffset(utcOffsetMin)}".format(latitude, longitude),
                style = MaterialTheme.typography.labelSmall,
                color = StarlightMuted,
              )
            }
            Text("Change", style = MaterialTheme.typography.labelLarge, color = ChampagneGold)
          }
        }

        PromoterIdSelectorCard(
          mode = promoterMode,
          promoterId = promoterIdInput,
          lockedSenderPromoterId = lockedSenderPromoterId,
          lockedSenderName = lockedSenderName,
          isAutoPrefilledChangeable = existing == null && lockedSenderPromoterId.isNullOrBlank() && !autoFillPromoterId.isNullOrBlank(),
          autoPrefilledName = autoFillPromoterName,
          tagPrefix = "astro_promoter",
          onModeChange = { mode ->
            promoterMode = mode
            if (mode == "SELF") promoterIdInput = ""
            errorMsg = null
          },
          onPromoterIdChange = { idVal ->
            promoterIdInput = idVal
            errorMsg = null
          },
        )

        OutlinedTextField(
          value = notes,
          onValueChange = { notes = it },
          label = { Text("Notes (optional)") },
          minLines = 2,
          maxLines = 3,
          modifier = Modifier.fillMaxWidth(),
          colors = astroTextFieldColors(),
        )

        if (errorMsg != null) {
          Text(errorMsg!!, style = MaterialTheme.typography.bodySmall, color = SquareCopper)
        }

        Spacer(modifier = Modifier.height(4.dp))
        Button(
          onClick = {
            val cleanName = name.trim()
            val cleanPhone = phoneNumber.trim()
            val y = yearText.toIntOrNull()
            val m = monthText.toIntOrNull()
            val d = dayText.toIntOrNull()
            val h = hourText.toIntOrNull()
            val min = minuteText.toIntOrNull()
            when {
              cleanName.isEmpty() -> errorMsg = "Please enter a name for this chart."
              cleanPhone.filter(Char::isDigit).length < 7 -> errorMsg = "Please enter a valid phone number (must be on WhatsApp)."
              y == null || y !in 1800..2150 -> errorMsg = "Enter a valid year between 1800 and 2150."
              m == null || m !in 1..12 -> errorMsg = "Month must be between 1 and 12."
              d == null || d !in 1..31 -> errorMsg = "Day must be between 1 and 31."
              h == null || h !in 0..23 -> errorMsg = "Hour must be between 0 and 23."
              min == null || min !in 0..59 -> errorMsg = "Minute must be between 0 and 59."
              promoterMode == "PROMOTER_ID" && promoterIdInput.trim().length < 3 ->
                errorMsg = "Please enter a valid Promoter ID or choose Self."
              else -> {
                val maxDay = Calendar.getInstance().apply {
                  clear()
                  set(y, m - 1, 1)
                }.getActualMaximum(Calendar.DAY_OF_MONTH)
                val safeDay = d.coerceAtMost(maxDay)
                val resolvedPromoterRef = when {
                  !lockedSenderPromoterId.isNullOrBlank() -> lockedSenderPromoterId.trim().uppercase()
                  promoterMode == "PROMOTER_ID" -> promoterIdInput.trim().uppercase()
                  else -> "SELF"
                }
                val notesWithPromoter = ClientIdentityHelper.appendPromoterRefToNotes(
                  existingNotes = notes.trim(),
                  promoterRef = resolvedPromoterRef,
                )
                pendingMeta = BirthChartMeta(
                  id = existing?.id ?: 0L,
                  name = cleanName,
                  year = y,
                  month = m,
                  day = safeDay,
                  hour = h,
                  minute = min,
                  utcOffsetMinutes = utcOffsetMin,
                  latitude = latitude,
                  longitude = longitude,
                  locationName = locationName,
                  notes = notesWithPromoter,
                  phoneNumber = cleanPhone,
                )
                nearbyHourText = h.toString()
                nearbyMinuteText = min.toString()
                accuracyStep = 0
                dialogError = null
                showAccuracyDialog = true
              }
            }
          },
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .testTag("save_chart_button"),
          colors = ButtonDefaults.buttonColors(
            containerColor = ChampagneGold,
            contentColor = ObsidianNight,
          ),
          shape = RoundedCornerShape(14.dp),
        ) {
          Text(
            text = if (existing == null) "Calculate & Save Chart" else "Update Chart",
            style = MaterialTheme.typography.titleMedium,
          )
        }
      }
    }
  }

  if (showAccuracyDialog && pendingMeta != null) {
    val draft = pendingMeta!!
    val previewBitmap = remember(clientPhotoPath) {
      if (clientPhotoPath.isNotBlank()) {
        val f = File(clientPhotoPath)
        if (f.exists()) BitmapFactory.decodeFile(f.absolutePath)?.asImageBitmap() else null
      } else null
    }

    AlertDialog(
      onDismissRequest = { showAccuracyDialog = false },
      containerColor = MidnightSurface,
      titleContentColor = StarlightIvory,
      textContentColor = StarlightIvory,
      title = {
        Text(
          text = when (accuracyStep) {
            1 -> "Birth Time Not Accurate / समय अनुमानित"
            2 -> "Upload Client Photo / फोटो अपलोड करें"
            else -> "Is Your Birth Date & Time Accurate?"
          },
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = ChampagneGold,
        )
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          when (accuracyStep) {
            0 -> {
              Text(
                text = "क्या आपकी जन्म तिथि (${draft.day}/${draft.month}/${draft.year}) और समय (%02d:%02d) बिल्कुल सही हैं?\n\nPlease confirm so it is recorded accurately in Master Database:".format(draft.hour, draft.minute),
                style = MaterialTheme.typography.bodySmall,
                color = StarlightIvory,
              )

              Button(
                onClick = {
                  val taggedNotes = ClientIdentityHelper.appendBirthAccuracyToNotes(
                    existingNotes = draft.notes,
                    accuracyLabel = "Accurate (Verified by Client)",
                    clientPhotoPath = clientPhotoPath.takeIf { it.isNotBlank() },
                  )
                  showAccuracyDialog = false
                  onSave(draft.copy(notes = taggedNotes))
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B8A4E), contentColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .heightIn(min = 48.dp)
                  .testTag("accuracy_confirm_exact_btn"),
              ) {
                Icon(Icons.Default.VerifiedUser, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(6.dp))
                Text("Yes, Accurate / हाँ, बिल्कुल सही है")
              }

              OutlinedButton(
                onClick = {
                  hourText = "12"
                  minuteText = "0"
                  val taggedNotes = ClientIdentityHelper.appendBirthAccuracyToNotes(
                    existingNotes = draft.notes,
                    accuracyLabel = "Time Not Accurate (Auto-filled 12:00 Noon)",
                    clientPhotoPath = clientPhotoPath.takeIf { it.isNotBlank() },
                  )
                  showAccuracyDialog = false
                  onSave(draft.copy(hour = 12, minute = 0, notes = taggedNotes))
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .heightIn(min = 48.dp)
                  .testTag("accuracy_fill_noon_btn"),
              ) {
                Icon(Icons.Default.Schedule, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(6.dp))
                Text("Time Not Sure → Fill 12:00 Noon", color = ChampagneGold)
              }

              OutlinedButton(
                onClick = {
                  dialogError = null
                  accuracyStep = 1
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .heightIn(min = 48.dp)
                  .testTag("accuracy_nearby_time_btn"),
              ) {
                Text("Time Not Sure → Enter Nearby Time", color = StarlightIvory)
              }

              Button(
                onClick = {
                  dialogError = null
                  accuracyStep = 2
                },
                colors = ButtonDefaults.buttonColors(containerColor = SquareCopper, contentColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .heightIn(min = 48.dp)
                  .testTag("accuracy_month_year_unsure_btn"),
              ) {
                Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(6.dp))
                Text("Month/Year Not Sure → Upload Photo")
              }
            }

            1 -> {
              Text(
                text = "कृपया लगभग/आस-पास का जन्म समय दर्ज करें या सीधे 12:00 दोपहर (Noon) भरें।",
                style = MaterialTheme.typography.bodySmall,
                color = StarlightMuted,
              )
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                  value = nearbyHourText,
                  onValueChange = { nearbyHourText = it.filter(Char::isDigit).take(2) },
                  label = { Text("Hour (0–23)") },
                  singleLine = true,
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                  modifier = Modifier.weight(1f),
                  colors = astroTextFieldColors(),
                )
                OutlinedTextField(
                  value = nearbyMinuteText,
                  onValueChange = { nearbyMinuteText = it.filter(Char::isDigit).take(2) },
                  label = { Text("Min (0–59)") },
                  singleLine = true,
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                  modifier = Modifier.weight(1f),
                  colors = astroTextFieldColors(),
                )
              }
              dialogError?.let {
                Text(it, style = MaterialTheme.typography.labelSmall, color = SquareCopper)
              }
              Button(
                onClick = {
                  val nh = nearbyHourText.toIntOrNull()
                  val nm = nearbyMinuteText.toIntOrNull()
                  if (nh == null || nh !in 0..23 || nm == null || nm !in 0..59) {
                    dialogError = "Enter a valid nearby time (Hour 0–23, Min 0–59)."
                    return@Button
                  }
                  hourText = nh.toString()
                  minuteText = nm.toString()
                  val formatted = "%02d:%02d".format(nh, nm)
                  val taggedNotes = ClientIdentityHelper.appendBirthAccuracyToNotes(
                    existingNotes = draft.notes,
                    accuracyLabel = "Time Approximate (Nearby ~$formatted)",
                    clientPhotoPath = clientPhotoPath.takeIf { it.isNotBlank() },
                  )
                  showAccuracyDialog = false
                  onSave(draft.copy(hour = nh, minute = nm, notes = taggedNotes))
                },
                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianNight),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .heightIn(min = 48.dp),
              ) {
                Text("Save Nearby Time / समय सेव करें")
              }
              OutlinedButton(
                onClick = { accuracyStep = 0 },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
              ) {
                Text("Back", color = StarlightMuted)
              }
            }

            2 -> {
              Text(
                text = "चूँकि जन्म माह या वर्ष निश्चित नहीं है, कृपया स्पष्ट चेहरा दिखाती अपनी सेल्फी लें या गैलरी से फोटो अपलोड करें। यह मास्टर डेटाबेस में भी दर्ज होगा।\n\nSince birth month/year is uncertain, please upload a clear face photo (Selfie or Gallery).",
                style = MaterialTheme.typography.bodySmall,
                color = StarlightMuted,
              )

              if (previewBitmap != null) {
                Image(
                  bitmap = previewBitmap,
                  contentDescription = "Uploaded client face photo",
                  contentScale = ContentScale.Crop,
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.2.dp, Color(0xFF1B8A4E), RoundedCornerShape(12.dp)),
                )
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Button(
                  onClick = {
                    val granted = ContextCompat.checkSelfPermission(
                      context,
                      Manifest.permission.CAMERA,
                    ) == PackageManager.PERMISSION_GRANTED
                    if (granted) {
                      val file = createClientPhotoFile(context)
                      pendingSelfieFile = file
                      val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                      selfieLauncher.launch(uri)
                    } else {
                      cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                  },
                  colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianNight),
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("accuracy_selfie_btn"),
                ) {
                  Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.size(4.dp))
                  Text("Selfie")
                }

                OutlinedButton(
                  onClick = {
                    galleryPickerLauncher.launch(
                      PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                  },
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("accuracy_gallery_btn"),
                ) {
                  Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.size(4.dp))
                  Text("Gallery", color = ChampagneGold)
                }
              }

              dialogError?.let {
                Text(it, style = MaterialTheme.typography.labelSmall, color = SquareCopper)
              }

              Button(
                onClick = {
                  val label = if (clientPhotoPath.isNotBlank()) {
                    "Month/Year Unsure (Client Photo Uploaded)"
                  } else {
                    "Month/Year Unsure (Photo Pending)"
                  }
                  val taggedNotes = ClientIdentityHelper.appendBirthAccuracyToNotes(
                    existingNotes = draft.notes,
                    accuracyLabel = label,
                    clientPhotoPath = clientPhotoPath.takeIf { it.isNotBlank() },
                  )
                  showAccuracyDialog = false
                  onSave(draft.copy(hour = 12, minute = 0, notes = taggedNotes))
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B8A4E), contentColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .heightIn(min = 48.dp)
                  .testTag("accuracy_save_unsure_btn"),
              ) {
                Text(
                  if (clientPhotoPath.isNotBlank()) "Save Chart with Client Photo" else "Save Chart (Remind for Photo)"
                )
              }

              OutlinedButton(
                onClick = { accuracyStep = 0 },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
              ) {
                Text("Back", color = StarlightMuted)
              }
            }
          }
        }
      },
      confirmButton = {},
      dismissButton = {
        OutlinedButton(onClick = { showAccuracyDialog = false }) {
          Text("Cancel", color = StarlightMuted)
        }
      },
    )
  }
}

private fun createClientPhotoFile(context: Context): File {
  val dir = File(context.filesDir, "client_photos").apply { mkdirs() }
  return File(dir, "client_${System.currentTimeMillis()}.jpg")
}

private fun copyUriToClientPhotoFile(context: Context, uri: Uri): File? {
  return runCatching {
    val dest = createClientPhotoFile(context)
    context.contentResolver.openInputStream(uri)?.use { input ->
      FileOutputStream(dest).use { output ->
        input.copyTo(output)
      }
    } ?: return null
    dest
  }.getOrNull()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsBottomSheet(
  settings: AstroSettings,
  onUpdate: (AstroSettings) -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(
    skipPartiallyExpanded = true,
    confirmValueChange = { it != SheetValue.Hidden },
  )

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    sheetGesturesEnabled = false,
    dragHandle = null,
    properties = ModalBottomSheetProperties(shouldDismissOnBackPress = true),
    containerColor = MidnightSurface,
    contentColor = StarlightIvory,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 22.dp)
        .padding(bottom = 26.dp)
        .navigationBarsPadding(),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Calculation Settings", style = MaterialTheme.typography.headlineMedium, color = StarlightIvory)
        IconButton(onClick = onDismiss) {
          Icon(Icons.Default.Close, contentDescription = "Close settings", tint = StarlightMuted)
        }
      }

      Text("Zodiac System", style = MaterialTheme.typography.labelLarge, color = ChampagneGold)
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        for (system in ZodiacSystem.entries) {
          val selected = settings.zodiacSystem == system
          FilterChip(
            selected = selected,
            onClick = { onUpdate(settings.copy(zodiacSystem = system)) },
            label = { Text(system.displayName) },
            leadingIcon = if (selected) {
              { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
            } else null,
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = GoldContainer,
              selectedLabelColor = ChampagneGold,
              selectedLeadingIconColor = ChampagneGold,
            ),
            modifier = Modifier.heightIn(min = 48.dp),
          )
        }
      }
      Text(settings.zodiacSystem.subtitle, style = MaterialTheme.typography.bodySmall, color = StarlightMuted)

      HorizontalDivider(color = CelestialOutlineSubtle)

      Text("House System", style = MaterialTheme.typography.labelLarge, color = ChampagneGold)
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        for (house in HouseSystem.entries) {
          val selected = settings.houseSystem == house
          Surface(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 52.dp)
              .clip(RoundedCornerShape(12.dp))
              .clickable { onUpdate(settings.copy(houseSystem = house)) },
            color = if (selected) GoldContainer else IndigoElevated,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, if (selected) ChampagneGold.copy(alpha = 0.6f) else CelestialOutlineSubtle),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(house.displayName, style = MaterialTheme.typography.titleSmall, color = if (selected) ChampagneGold else StarlightIvory)
                Text(house.subtitle, style = MaterialTheme.typography.bodySmall, color = StarlightMuted)
              }
              if (selected) {
                Icon(Icons.Default.Check, contentDescription = null, tint = ChampagneGold)
              }
            }
          }
        }
      }

      HorizontalDivider(color = CelestialOutlineSubtle)

      Text("Aspect Orbs", style = MaterialTheme.typography.labelLarge, color = ChampagneGold)
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        for (orb in OrbPreset.entries) {
          val selected = settings.orbPreset == orb
          FilterChip(
            selected = selected,
            onClick = { onUpdate(settings.copy(orbPreset = orb)) },
            label = { Text(orb.displayName) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = GoldContainer,
              selectedLabelColor = ChampagneGold,
            ),
            modifier = Modifier.heightIn(min = 48.dp),
          )
        }
      }

      HorizontalDivider(color = CelestialOutlineSubtle)

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 52.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text("Include Quincunx (150°)", style = MaterialTheme.typography.titleSmall, color = StarlightIvory)
          Text("Adds minor adjustment aspects", style = MaterialTheme.typography.bodySmall, color = StarlightMuted)
        }
        Switch(
          checked = settings.includeMinorAspects,
          onCheckedChange = { onUpdate(settings.copy(includeMinorAspects = it)) },
          colors = SwitchDefaults.colors(checkedThumbColor = ObsidianNight, checkedTrackColor = ChampagneGold),
        )
      }

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 52.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text("Show Rahu, Ketu & Chiron", style = MaterialTheme.typography.titleSmall, color = StarlightIvory)
          Text("Plot lunar nodes and centaur on the Kundli", style = MaterialTheme.typography.bodySmall, color = StarlightMuted)
        }
        Switch(
          checked = settings.showNodeAndChiron,
          onCheckedChange = { onUpdate(settings.copy(showNodeAndChiron = it)) },
          colors = SwitchDefaults.colors(checkedThumbColor = ObsidianNight, checkedTrackColor = ChampagneGold),
        )
      }
    }
  }
}

@Composable
private fun astroTextFieldColors() = OutlinedTextFieldDefaults.colors(
  focusedBorderColor = ChampagneGold,
  unfocusedBorderColor = CelestialOutline,
  focusedLabelColor = ChampagneGold,
  unfocusedLabelColor = StarlightMuted,
  focusedTextColor = StarlightIvory,
  unfocusedTextColor = StarlightIvory,
  cursorColor = ChampagneGold,
)

private fun formatUtcOffset(offsetMinutes: Int): String {
  val sign = if (offsetMinutes >= 0) "+" else "-"
  val absMin = kotlin.math.abs(offsetMinutes)
  val h = absMin / 60
  val m = absMin % 60
  return if (m == 0) "UTC$sign$h" else "UTC$sign$h:%02d".format(m)
}
