package com.example.ui.screens

import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.astrology.BoundReferralLink
import com.example.astrology.GroupPromoterEngine
import com.example.astrology.LocationAutoFill
import com.example.astrology.PackageLockHelper
import com.example.data.VastuRecordEntity
import com.example.data.WaitingListEntity
import com.example.ui.components.PackageLockedActionButton
import com.example.ui.components.PromoterIdSelectorCard
import com.example.ui.components.rememberCurrentEpochMillis
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.CelestialOutline
import com.example.ui.theme.CelestialOutlineSubtle
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.PaymentGreen
import com.example.ui.theme.PaymentGreenContainer
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.TrineTeal
import com.example.vastu.VastuFormData
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VastuTreatmentScreen(
  formData: VastuFormData,
  savedRecords: List<VastuRecordEntity> = emptyList(),
  waitingListEntries: List<WaitingListEntity> = emptyList(),
  currentUserEmail: String = "",
  boundReferralLink: BoundReferralLink? = null,
  onFormChange: (VastuFormData) -> Unit,
  onSaveRecord: (VastuFormData, Boolean) -> Unit = { _, _ -> },
  onDeleteRecord: (Long) -> Unit = {},
  onOpenCompass: () -> Unit,
  onWantVastuRemedy: () -> Unit,
  onBack: () -> Unit,
  onCloseHome: () -> Unit = onBack,
  modifier: Modifier = Modifier,
) {
  val nowMillis = rememberCurrentEpochMillis()
  val myGroupSummary = remember(waitingListEntries, currentUserEmail, nowMillis) {
    GroupPromoterEngine.summaryForUser(waitingListEntries, currentUserEmail, nowMillis)
  }
  val isReceiverLocked = remember(boundReferralLink, myGroupSummary.isQualifiedPromoter) {
    GroupPromoterEngine.isLinkReceiverLocked(boundReferralLink, myGroupSummary.isQualifiedPromoter)
  }
  val lockedSenderPromoterId = if (isReceiverLocked) boundReferralLink?.senderPromoterId else null
  val lockedSenderName = if (isReceiverLocked) boundReferralLink?.senderName else null
  val autoFillPromoterId = if (!isReceiverLocked && myGroupSummary.isFullyQualifiedPromoterWithLink) myGroupSummary.promoterId else null
  val autoFillPromoterName = if (!isReceiverLocked && myGroupSummary.isFullyQualifiedPromoterWithLink) myGroupSummary.selfDisplayName else null

  val isCurrentRecordLocked = formData.id > 0L &&
    waitingListEntries.any { it.vastuRecordId == formData.id && it.isConfirmed }
  val activeVastuPackageLock = remember(
    formData.id,
    formData.name,
    formData.houseNo,
    formData.contactNumber,
    waitingListEntries,
    nowMillis,
  ) {
    PackageLockHelper.vastuLockForForm(
      vastuRecordId = formData.id,
      personName = formData.name,
      houseNo = formData.houseNo,
      contactNumber = formData.contactNumber,
      waitingListEntries = waitingListEntries,
      nowMillis = nowMillis,
    )
  }
  var activeSubTabName by rememberSaveable { mutableStateOf("FORM") }
  val activeBottomTab = when (activeSubTabName) {
    VastuBottomTab.TIPS.name -> VastuBottomTab.TIPS
    VastuBottomTab.GATES_32.name -> VastuBottomTab.GATES_32
    VastuBottomTab.RECORDS.name -> VastuBottomTab.RECORDS
    else -> null
  }

  BackHandler(enabled = true) {
    if (activeSubTabName != "FORM") {
      activeSubTabName = "FORM"
    } else {
      onBack()
    }
  }

  var validationError by remember { mutableStateOf<String?>(null) }
  var statusBanner by remember { mutableStateOf<String?>(null) }
  var showCitySuggestions by remember { mutableStateOf(false) }

  val citySuggestions = remember(formData.city) {
    LocationAutoFill.suggestions(formData.city, limit = 6)
  }

  fun validateMandatory(requireCompass: Boolean): String? = when {
    formData.name.isBlank() -> "Name is compulsory. / नाम भरना अनिवार्य है।"
    formData.houseNo.isBlank() -> "House / Property No. is compulsory. / मकान/प्रॉपर्टी नंबर अनिवार्य है।"
    formData.floor.isBlank() -> "Floor is compulsory (select preset or type custom floor/basement). / फ्लोर भरना अनिवार्य है।"
    formData.roadColony.isBlank() -> "Road / Colony / Apartment is compulsory. / सड़क / कॉलोनी / अपार्टमेंट अनिवार्य है।"
    formData.city.isBlank() -> "City is compulsory. / शहर भरना अनिवार्य है।"
    formData.state.isBlank() -> "State is compulsory. / राज्य भरना अनिवार्य है।"
    formData.country.isBlank() -> "Country is compulsory. / देश भरना अनिवार्य है।"
    formData.contactNumber.filter(Char::isDigit).length < 7 -> "Valid Contact Number is compulsory. / सही संपर्क नंबर अनिवार्य है।"
    !isReceiverLocked && !formData.hasValidPromoterRef() -> "Promoter ID is compulsory when Promoter ID option is selected. / प्रमोटर आईडी नंबर भरना अनिवार्य है।"
    requireCompass && formData.capture == null -> "Main Door Entry (Compass) is compulsory. / मुख्य द्वार दिशा (कंपास) अनिवार्य है।"
    else -> null
  }

  val fieldColors = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = ChampagneGold,
    unfocusedBorderColor = CelestialOutline,
    focusedLabelColor = ChampagneGold,
    unfocusedLabelColor = StarlightMuted,
    focusedTextColor = StarlightIvory,
    unfocusedTextColor = StarlightIvory,
    cursorColor = ChampagneGold,
    focusedContainerColor = MidnightSurface,
    unfocusedContainerColor = MidnightSurface,
  )

  val capturedBitmap = remember(formData.capture?.filePath) {
    formData.capture?.filePath?.let { path ->
      val f = File(path)
      if (f.exists()) BitmapFactory.decodeFile(f.absolutePath)?.asImageBitmap() else null
    }
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = ObsidianNight,
    bottomBar = {
      VastuBottomNavBar(
        selectedTab = activeBottomTab,
        recordsCount = savedRecords.size,
        onSelectTab = { tab ->
          when (tab) {
            VastuBottomTab.VASTU -> onBack()
            VastuBottomTab.TIPS -> activeSubTabName = VastuBottomTab.TIPS.name
            VastuBottomTab.GATES_32 -> activeSubTabName = VastuBottomTab.GATES_32.name
            VastuBottomTab.RECORDS -> activeSubTabName = VastuBottomTab.RECORDS.name
          }
        },
      )
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .background(ObsidianNight),
      contentAlignment = Alignment.TopCenter,
    ) {
      when (activeBottomTab) {
        VastuBottomTab.TIPS -> VastuTipsTabContent(onClose = onCloseHome)

        VastuBottomTab.GATES_32 -> VastuEntryGatesTabContent(onClose = onCloseHome)

        VastuBottomTab.RECORDS -> VastuRecordsTabContent(
          records = savedRecords,
          waitingListEntries = waitingListEntries,
          onAddNewRecord = {
            onFormChange(VastuFormData())
            validationError = null
            statusBanner = null
            activeSubTabName = "FORM"
          },
          onLoadRecord = { rec ->
            onFormChange(rec.toFormData())
            validationError = null
            statusBanner = "Loaded \"${rec.name}\" into form."
            activeSubTabName = "FORM"
          },
          onWantRemedyForRecord = { rec ->
            val recLock = PackageLockHelper.vastuLockForRecord(
              vastuRecordId = rec.id,
              waitingListEntries = waitingListEntries,
              nowMillis = nowMillis,
            )
            if (recLock == null) {
              onFormChange(rec.toFormData())
              onWantVastuRemedy()
            }
          },
          onDeleteRecord = onDeleteRecord,
          onClose = onCloseHome,
        )

        null, VastuBottomTab.VASTU -> {
          LazyColumn(
            modifier = Modifier
              .fillMaxSize()
              .widthIn(max = 640.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            item {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                IconButton(
                  onClick = onBack,
                  modifier = Modifier.testTag("vastu_form_back_button"),
                ) {
                  Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back to Vastu page",
                    tint = ChampagneGold,
                  )
                }
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "Vastu Treatment Form",
                    style = MaterialTheme.typography.titleLarge,
                    color = StarlightIvory,
                  )
                  Text(
                    text = "वास्तु उपचार विवरण फॉर्म",
                    style = MaterialTheme.typography.bodySmall,
                    color = StarlightMuted,
                  )
                }
                IconButton(
                  onClick = {
                    if (isCurrentRecordLocked) {
                      onFormChange(VastuFormData())
                      validationError = null
                      statusBanner = "Blank form ready for next record. / नया रिकॉर्ड भरें।"
                    } else if (formData.hasAllMandatoryFields() && formData.capture != null) {
                      val isNew = formData.id == 0L
                      onSaveRecord(formData.copy(address = formData.composeFullAddress()), isNew)
                      onFormChange(VastuFormData())
                      validationError = null
                      statusBanner = "Record saved! Blank form ready for next record. / रिकॉर्ड सेव हुआ, अगला रिकॉर्ड भरें।"
                    } else if (formData.name.isNotBlank() || formData.houseNo.isNotBlank() || formData.contactNumber.isNotBlank()) {
                      validationError = validateMandatory(requireCompass = true)
                    } else {
                      statusBanner = "Fill all compulsory fields + Main Door Compass to save a record. / सभी अनिवार्य विवरण व मुख्य द्वार दिशा भरें।"
                    }
                  },
                  modifier = Modifier.testTag("vastu_add_record_button"),
                ) {
                  Box(
                    modifier = Modifier
                      .size(34.dp)
                      .clip(CircleShape)
                      .background(ChampagneGold),
                    contentAlignment = Alignment.Center,
                  ) {
                    Icon(
                      imageVector = Icons.Default.Add,
                      contentDescription = "Add new Vastu record",
                      tint = Color.White,
                      modifier = Modifier.size(22.dp),
                    )
                  }
                }
                IconButton(
                  onClick = onCloseHome,
                  modifier = Modifier.testTag("vastu_form_close_button"),
                ) {
                  Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close page",
                    tint = StarlightMuted,
                  )
                }
              }
            }

            statusBanner?.let { msg ->
              item {
                Surface(
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("vastu_form_status_banner"),
                  shape = RoundedCornerShape(14.dp),
                  color = PaymentGreenContainer,
                  border = BorderStroke(1.dp, PaymentGreen),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = PaymentGreen, modifier = Modifier.size(20.dp))
                    Text(
                      text = msg,
                      style = MaterialTheme.typography.bodySmall,
                      color = PaymentGreen,
                      modifier = Modifier.weight(1f),
                    )
                  }
                }
              }
            }

            item {
              Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = GoldContainer.copy(alpha = 0.6f),
                border = BorderStroke(1.dp, AntiqueBrass.copy(alpha = 0.5f)),
              ) {
                Row(
                  modifier = Modifier.padding(14.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  Box(
                    modifier = Modifier
                      .size(42.dp)
                      .clip(CircleShape)
                      .background(TrineTeal),
                    contentAlignment = Alignment.Center,
                  ) {
                    Icon(
                      imageVector = Icons.Default.HomeWork,
                      contentDescription = null,
                      tint = Color(0xFFFFF8EE),
                      modifier = Modifier.size(22.dp),
                    )
                  }
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = "Enter details and tap + at top-right to save and add multiple records.",
                      style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold, lineHeight = 18.sp),
                      color = StarlightIvory,
                    )
                    Text(
                      text = "विवरण भरें और कई रिकॉर्ड जोड़ने के लिए ऊपर दाईं ओर + बटन दबाएँ।",
                      style = MaterialTheme.typography.labelSmall.copy(lineHeight = 16.sp),
                      color = StarlightMuted,
                    )
                  }
                }
              }
            }

            item {
              Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MidnightSurface,
                border = BorderStroke(1.dp, CelestialOutlineSubtle),
                shadowElevation = 2.dp,
              ) {
                Column(
                  modifier = Modifier.padding(16.dp),
                  verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                  OutlinedTextField(
                    value = formData.name,
                    enabled = !isCurrentRecordLocked,
                    onValueChange = {
                      validationError = null
                      onFormChange(formData.copy(name = it))
                    },
                    label = { Text("Name * / नाम *") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = ChampagneGold) },
                    singleLine = true,
                    modifier = Modifier
                      .fillMaxWidth()
                      .testTag("vastu_name_input"),
                    colors = fieldColors,
                  )

                  // Permanent bilingual multi-floor property note
                  Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFFFF8E1),
                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.7f)),
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                      verticalAlignment = Alignment.Top,
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                      Icon(
                        imageVector = Icons.Default.HomeWork,
                        contentDescription = null,
                        tint = Color(0xFF8D5524),
                        modifier = Modifier.size(18.dp),
                      )
                      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                          text = "Multi-Floor Rule: If you live in a 3-floor (or multi-floor) building, each floor is treated as a separate property.",
                          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, lineHeight = 16.sp),
                          color = Color(0xFF4E2A12),
                        )
                        Text(
                          text = "नोट: यदि आप 3 मंज़िला (या बहु-मंज़िला) भवन में रहते हैं, तो प्रत्येक मंज़िल को अलग प्रॉपर्टी माना जाएगा।",
                          style = MaterialTheme.typography.labelSmall.copy(lineHeight = 15.sp),
                          color = Color(0xFF6D401F),
                        )
                      }
                    }
                  }

                  Text(
                    text = "Property Address (All Fields Compulsory *) · पूरा पता अनिवार्य",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = ChampagneGold,
                  )

                  OutlinedTextField(
                    value = formData.houseNo,
                    enabled = !isCurrentRecordLocked,
                    onValueChange = {
                      validationError = null
                      val updated = formData.copy(houseNo = it)
                      onFormChange(updated.copy(address = updated.composeFullAddress()))
                    },
                    label = { Text("House / Property No. * / मकान या प्रॉपर्टी नं. *") },
                    placeholder = { Text("e.g. Plot 42 / Flat B-304") },
                    leadingIcon = { Icon(Icons.Default.HomeWork, contentDescription = null, tint = ChampagneGold) },
                    singleLine = true,
                    modifier = Modifier
                      .fillMaxWidth()
                      .testTag("vastu_house_no_input"),
                    colors = fieldColors,
                  )

                  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                      text = "Floor * / मंज़िल चुनें या लिखें *",
                      style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                      color = StarlightIvory,
                    )
                    FlowRow(
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                      verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                      VastuFormData.FLOOR_PRESETS.forEach { preset ->
                        val selected = formData.floor.equals(preset, ignoreCase = true)
                        FilterChip(
                          selected = selected,
                          enabled = !isCurrentRecordLocked,
                          onClick = {
                            validationError = null
                            val updated = formData.copy(floor = preset)
                            onFormChange(updated.copy(address = updated.composeFullAddress()))
                          },
                          label = { Text(preset, style = MaterialTheme.typography.labelSmall) },
                          colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ChampagneGold,
                            selectedLabelColor = Color.White,
                          ),
                          modifier = Modifier.testTag("vastu_floor_chip_${preset.lowercase().replace(" ", "_")}"),
                        )
                      }
                    }
                    OutlinedTextField(
                      value = formData.floor,
                      enabled = !isCurrentRecordLocked,
                      onValueChange = {
                        validationError = null
                        val updated = formData.copy(floor = it)
                        onFormChange(updated.copy(address = updated.composeFullAddress()))
                      },
                      label = { Text("Floor Name / Details * (e.g. Basement, 2nd Floor - Left)") },
                      singleLine = true,
                      modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vastu_floor_input"),
                      colors = fieldColors,
                    )
                  }

                  // Dynamic notification when any floor other than Ground Floor is chosen
                  if (formData.isNonGroundFloor()) {
                    Surface(
                      modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vastu_floor_entry_warning"),
                      shape = RoundedCornerShape(12.dp),
                      color = Color(0xFFFFEBEE),
                      border = BorderStroke(1.4.dp, Color(0xFFC62828)),
                    ) {
                      Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                      ) {
                        Icon(
                          imageVector = Icons.Default.WarningAmber,
                          contentDescription = "Main door floor notice",
                          tint = Color(0xFFC62828),
                          modifier = Modifier.size(20.dp),
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                          Text(
                            text = "IMPORTANT NOTICE: Main Door Entry will be taken from \"${formData.floor.trim()}\" — NOT from the main Ground Floor entry!",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, lineHeight = 16.sp),
                            color = Color(0xFFB71C1C),
                          )
                          Text(
                            text = "महत्वपूर्ण सूचना: आपके मुख्य द्वार की दिशा \"${formData.floor.trim()}\" के प्रवेश द्वार से ली जाएगी — भूतल (Ground Floor) के मुख्य गेट से नहीं।",
                            style = MaterialTheme.typography.labelSmall.copy(lineHeight = 15.sp),
                            color = Color(0xFF7F0000),
                          )
                        }
                      }
                    }
                  }

                  OutlinedTextField(
                    value = formData.roadColony,
                    enabled = !isCurrentRecordLocked,
                    onValueChange = {
                      validationError = null
                      val updated = formData.copy(roadColony = it)
                      onFormChange(updated.copy(address = updated.composeFullAddress()))
                    },
                    label = { Text("Road / Colony / Apartment * / सड़क, कॉलोनी या अपार्टमेंट *") },
                    leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null, tint = ChampagneGold) },
                    singleLine = true,
                    modifier = Modifier
                      .fillMaxWidth()
                      .testTag("vastu_road_colony_input"),
                    colors = fieldColors,
                  )

                  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                      value = formData.city,
                      enabled = !isCurrentRecordLocked,
                      onValueChange = { typedCity ->
                        validationError = null
                        showCitySuggestions = typedCity.trim().length >= 2
                        val match = LocationAutoFill.exactMatch(typedCity)
                        val updated = if (match != null) {
                          formData.copy(city = match.city, state = match.state, country = match.country)
                        } else {
                          formData.copy(city = typedCity)
                        }
                        onFormChange(updated.copy(address = updated.composeFullAddress()))
                      },
                      label = { Text("City * (Auto-fills State & Country) / शहर *") },
                      placeholder = { Text("e.g. Jaipur, Mumbai, New Delhi, London") },
                      singleLine = true,
                      modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vastu_city_input"),
                      colors = fieldColors,
                    )

                    if (!isCurrentRecordLocked && showCitySuggestions && citySuggestions.isNotEmpty()) {
                      FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                      ) {
                        citySuggestions.forEach { item ->
                          FilterChip(
                            selected = formData.city.equals(item.city, ignoreCase = true) &&
                              formData.state.equals(item.state, ignoreCase = true),
                            onClick = {
                              validationError = null
                              showCitySuggestions = false
                              val updated = formData.copy(
                                city = item.city,
                                state = item.state,
                                country = item.country,
                              )
                              onFormChange(updated.copy(address = updated.composeFullAddress()))
                            },
                            label = {
                              Text(
                                text = "${item.city} → ${item.state}",
                                style = MaterialTheme.typography.labelSmall,
                              )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                              selectedContainerColor = TrineTeal,
                              selectedLabelColor = Color.White,
                            ),
                          )
                        }
                      }
                    }
                  }

                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    OutlinedTextField(
                      value = formData.state,
                      enabled = !isCurrentRecordLocked,
                      onValueChange = {
                        validationError = null
                        val updated = formData.copy(state = it)
                        onFormChange(updated.copy(address = updated.composeFullAddress()))
                      },
                      label = { Text("State * / राज्य *") },
                      singleLine = true,
                      modifier = Modifier
                        .weight(1f)
                        .testTag("vastu_state_input"),
                      colors = fieldColors,
                    )
                    OutlinedTextField(
                      value = formData.country,
                      enabled = !isCurrentRecordLocked,
                      onValueChange = {
                        validationError = null
                        val updated = formData.copy(country = it)
                        onFormChange(updated.copy(address = updated.composeFullAddress()))
                      },
                      label = { Text("Country * / देश *") },
                      singleLine = true,
                      modifier = Modifier
                        .weight(1f)
                        .testTag("vastu_country_input"),
                      colors = fieldColors,
                    )
                  }

                  OutlinedTextField(
                    value = formData.contactNumber,
                    enabled = !isCurrentRecordLocked,
                    onValueChange = {
                      validationError = null
                      onFormChange(formData.copy(contactNumber = it))
                    },
                    label = { Text("Contact Number * / संपर्क नंबर *") },
                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = ChampagneGold) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier
                      .fillMaxWidth()
                      .testTag("vastu_contact_input"),
                    colors = fieldColors,
                  )

                  val effectivePromoterMode = when {
                    !lockedSenderPromoterId.isNullOrBlank() -> "PROMOTER_ID"
                    formData.id == 0L && formData.promoterId.isBlank() && !autoFillPromoterId.isNullOrBlank() -> "PROMOTER_ID"
                    else -> formData.promoterMode
                  }
                  val effectivePromoterId = when {
                    !lockedSenderPromoterId.isNullOrBlank() -> lockedSenderPromoterId
                    formData.id == 0L && formData.promoterId.isBlank() && !autoFillPromoterId.isNullOrBlank() -> autoFillPromoterId
                    else -> formData.promoterId
                  }
                  PromoterIdSelectorCard(
                    mode = effectivePromoterMode,
                    promoterId = effectivePromoterId,
                    enabled = !isCurrentRecordLocked,
                    lockedSenderPromoterId = lockedSenderPromoterId,
                    lockedSenderName = lockedSenderName,
                    isAutoPrefilledChangeable = formData.id == 0L && lockedSenderPromoterId.isNullOrBlank() && !autoFillPromoterId.isNullOrBlank(),
                    autoPrefilledName = autoFillPromoterName,
                    tagPrefix = "vastu_promoter",
                    onModeChange = { mode ->
                      validationError = null
                      val updated = if (mode == "SELF") {
                        formData.copy(promoterMode = "SELF", promoterId = "")
                      } else {
                        formData.copy(promoterMode = "PROMOTER_ID")
                      }
                      onFormChange(updated.copy(address = updated.composeFullAddress()))
                    },
                    onPromoterIdChange = { idVal ->
                      validationError = null
                      val updated = formData.copy(promoterId = idVal)
                      onFormChange(updated.copy(address = updated.composeFullAddress()))
                    },
                  )

                  validationError?.let { msg ->
                    Text(
                      text = msg,
                      style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                      color = Color(0xFFC62828),
                    )
                  }

                  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                      text = "Main Door Facing * / मुख्य द्वार की दिशा (अनिवार्य *)",
                      style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                      color = StarlightIvory,
                    )

                    Button(
                      enabled = !isCurrentRecordLocked,
                      onClick = {
                        val err = validateMandatory(requireCompass = false)
                        if (err != null) {
                          validationError = err
                        } else {
                          onOpenCompass()
                        }
                      },
                      modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 60.dp)
                        .testTag("vastu_main_door_facing_button"),
                      shape = RoundedCornerShape(14.dp),
                      colors = ButtonDefaults.buttonColors(
                        containerColor = if (formData.capture != null) PaymentGreen else TrineTeal,
                        contentColor = Color.White,
                      ),
                      elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp),
                    ) {
                      Icon(
                        imageVector = if (formData.capture != null) Icons.Default.CheckCircle else Icons.Default.Explore,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                      )
                      Spacer(Modifier.width(10.dp))
                      Column(modifier = Modifier.weight(1f)) {
                        Text(
                          text = if (formData.capture != null) {
                            "Main Door: ${formData.capture.facingNameEn} (${formData.capture.azimuthDegrees.toInt()}°)"
                          } else {
                            "Main Door Facing *"
                          },
                          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                          color = Color.White,
                        )
                        Text(
                          text = if (formData.capture != null) {
                            "${formData.capture.facingNameHi} · Tap to re-measure"
                          } else if (formData.isNonGroundFloor()) {
                            "Take from ${formData.floor.trim()} door (NOT ground floor)"
                          } else {
                            "मुख्य द्वार की दिशा (Open Accurate Compass)"
                          },
                          style = MaterialTheme.typography.labelSmall,
                          color = Color.White.copy(alpha = 0.9f),
                        )
                      }
                      Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                      )
                    }
                  }

                  if (!isCurrentRecordLocked) {
                    OutlinedButton(
                      onClick = {
                        val err = validateMandatory(requireCompass = true)
                        if (err != null) {
                          validationError = err
                        } else {
                          val isNew = formData.id == 0L
                          val savedMode = when {
                            !lockedSenderPromoterId.isNullOrBlank() -> "PROMOTER_ID"
                            isNew && formData.promoterId.isBlank() && !autoFillPromoterId.isNullOrBlank() -> "PROMOTER_ID"
                            else -> formData.promoterMode
                          }
                          val savedId = when {
                            !lockedSenderPromoterId.isNullOrBlank() -> lockedSenderPromoterId
                            isNew && formData.promoterId.isBlank() && !autoFillPromoterId.isNullOrBlank() -> autoFillPromoterId
                            else -> formData.promoterId
                          }
                          val toSave = formData.copy(
                            promoterMode = savedMode,
                            promoterId = savedId,
                            address = formData.composeFullAddress(),
                          )
                          onSaveRecord(toSave, isNew)
                          validationError = null
                          statusBanner = "Saved \"${formData.name.trim()}\" to Records tab. / रिकॉर्ड सहेजा गया।"
                        }
                      },
                      modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("vastu_save_record_button"),
                      shape = RoundedCornerShape(14.dp),
                      border = BorderStroke(1.2.dp, ChampagneGold),
                    ) {
                      Icon(Icons.Default.Save, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(18.dp))
                      Spacer(Modifier.width(8.dp))
                      Text(
                        text = if (formData.id > 0L) "Update Record / रिकॉर्ड अपडेट करें" else "Save Record / रिकॉर्ड सेव करें",
                        color = ChampagneGold,
                        style = MaterialTheme.typography.labelLarge,
                      )
                    }
                  } else {
                    Text(
                      text = "This record is confirmed and locked. Tap + at top-right to add a new record. / यह रिकॉर्ड कन्फर्म होकर लॉक है। नया रिकॉर्ड जोड़ने के लिए + दबाएँ।",
                      style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                      color = TrineTeal,
                    )
                  }
                }
              }
            }

            // Preview captured compass screenshot if already taken
            formData.capture?.let { cap ->
              item {
                Surface(
                  modifier = Modifier.fillMaxWidth(),
                  shape = RoundedCornerShape(20.dp),
                  color = PaymentGreenContainer,
                  border = BorderStroke(1.5.dp, PaymentGreen),
                ) {
                  Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                      Icon(Icons.Default.CheckCircle, contentDescription = null, tint = PaymentGreen)
                      Text(
                        text = "Compass Screenshot Saved / कंपास स्क्रीनशॉट सेव हुआ",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = PaymentGreen,
                      )
                    }
                    Text(
                      text = "${cap.facingNameEn} · ${cap.facingNameHi} · ${cap.azimuthDegrees.toInt()}°\n${cap.formattedCoordinates()}\nFile: ${cap.fileName}" +
                        if (cap.savedToGallery) " (also saved to Gallery)" else "",
                      style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                      color = StarlightIvory,
                    )
                    if (capturedBitmap != null) {
                      Image(
                        bitmap = capturedBitmap,
                        contentDescription = "Saved compass screenshot",
                        modifier = Modifier
                          .fillMaxWidth()
                          .height(220.dp)
                          .clip(RoundedCornerShape(14.dp)),
                        contentScale = ContentScale.Fit,
                      )
                    }
                    if (activeVastuPackageLock != null) {
                      PackageLockedActionButton(
                        titleEn = "Yes, I Want Vastu Remedy",
                        titleHi = "हाँ, मुझे वास्तु उपाय चाहिए (पैकेज पूरा होने तक लॉक)",
                        lock = activeVastuPackageLock,
                        testTag = "vastu_form_yes_remedy_btn",
                      )
                    } else {
                      Button(
                        onClick = onWantVastuRemedy,
                        modifier = Modifier
                          .fillMaxWidth()
                          .heightIn(min = 54.dp)
                          .testTag("vastu_form_yes_remedy_btn"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Color.White),
                      ) {
                        Text(
                          text = "Yes, I Want Vastu Remedy\nहाँ, मुझे वास्तु उपाय चाहिए",
                          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                          textAlign = TextAlign.Center,
                        )
                      }
                    }
                  }
                }
              }
            }

            item {
              OutlinedButton(
                onClick = onBack,
                modifier = Modifier
                  .fillMaxWidth()
                  .heightIn(min = 48.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, CelestialOutline),
              ) {
                Text("Back / वापस जाएँ", color = ChampagneGold, style = MaterialTheme.typography.labelLarge)
              }
            }
          }
        }
      }
    }
  }
}
