package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.HomeWork
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import android.content.Intent
import com.example.ai.configureAppCheck
import com.example.astrology.BirthChartMeta
import com.example.astrology.BoundReferralLink
import com.example.astrology.ClientIdentityHelper
import com.example.astrology.FamilyPackageEngine
import com.example.astrology.GroupPromoterEngine
import com.example.astrology.PackageLockHelper
import com.example.astrology.SampleReportType
import com.example.astrology.WeakKundliPredictiveReport
import com.example.astrology.WeakKundliReportEngine
import com.example.cloud.CloudSyncRepository
import com.example.cloud.PARENT_ADMIN_EMAIL
import com.example.data.AstroDatabase
import com.example.data.AstroRepository
import com.example.data.SettingsDataStore
import com.example.ui.AstroViewModel
import com.example.ui.components.AccurateBirthRequiredDialog
import com.example.ui.components.AspectDetailSheet
import com.example.ui.components.AstrolabeGlobalTopBar
import com.example.ui.components.BirthChartEditorSheet
import com.example.ui.components.DiagnosisBottomSheet
import com.example.ui.components.DiagnosisStep
import com.example.ui.components.HomepagePendingUpiPopup
import com.example.ui.components.PlanetDetailSheet
import com.example.ui.components.PostSaveConsultationDialog
import com.example.ui.components.SampleReportPopupDialog
import com.example.ui.components.SettingsBottomSheet
import com.example.ui.components.UpiTicketStatus
import com.example.ui.components.UpiTicketStore
import com.example.ui.components.WeakKundliReportDialog
import com.example.ui.components.WeakVastuChecklistDialog
import com.example.ui.components.WeakVastuReportDialog
import com.example.ui.screens.AtlasScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ChakrasScreen
import com.example.ui.screens.ChartScreen
import com.example.ui.screens.DailyPanchangScreen
import com.example.ui.screens.FrontPageScreen
import com.example.ui.screens.JaapReligionScreen
import com.example.ui.screens.KundliDetailsScreen
import com.example.ui.screens.NumerologyScreen
import com.example.ui.screens.PalmistryScreen
import com.example.ui.screens.SuvicharScreen
import com.example.ui.screens.TarotScreen
import com.example.ui.screens.VastuCompassScreen
import com.example.ui.screens.VastuScienceScreen
import com.example.ui.screens.VastuTreatmentScreen
import com.example.ui.screens.VimshottariDashaScreen
import com.example.ui.screens.WaitingListScreen
import com.example.ui.screens.WebsiteScreen
import com.example.vastu.VastuCheckedItem
import com.example.vastu.VastuFormData
import com.example.vastu.WeakVastuAuditEngine
import com.example.vastu.WeakVastuAuditReport
import com.example.ui.screens.signOutFromGoogle
import com.example.ui.theme.AstrolabeTheme
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.StarlightDim
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.TrineTeal
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

private enum class AppSection {
  HOME,
  KUNDLI_DETAILS,
  KUNDLI,
  VASTU,
  VASTU_FORM,
  VASTU_COMPASS,
  JAAP,
  MASTER_DB,
  PALMISTRY,
  TAROT,
  PANCHANG,
  SUVICHAR,
  NUMEROLOGY,
  WEBSITE,
}

private enum class MainBottomTab(
  val label: String,
  val section: AppSection,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val tag: String,
) {
  HOME("Home", AppSection.HOME, Icons.Filled.Home, Icons.Outlined.Home, "main_tab_home"),
  KUNDLI("Kundli", AppSection.KUNDLI, Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "main_tab_kundli"),
  VASTU("Vastu", AppSection.VASTU, Icons.Filled.HomeWork, Icons.Outlined.HomeWork, "main_tab_vastu"),
  UTILITY("Utility", AppSection.HOME, Icons.Filled.Apps, Icons.Outlined.Apps, "main_tab_utility"),
  WHAT_HOW("What?How?", AppSection.HOME, Icons.Filled.PlayCircle, Icons.Outlined.PlayCircle, "main_tab_what_how"),
  MASTER_DB("Master DB", AppSection.MASTER_DB, Icons.Filled.Schedule, Icons.Outlined.Schedule, "nav_waiting"),
}

private enum class AstroDestination(
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val tag: String,
) {
  CHART("Kundli", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_chart"),
  CHAKRAS("7 Chakras %", Icons.Filled.Spa, Icons.Outlined.Spa, "nav_chakras"),
  DASHA("Dasha", Icons.Filled.Timeline, Icons.Outlined.Timeline, "nav_dasha"),
  ATLAS("Records", Icons.Filled.FolderOpen, Icons.Outlined.FolderOpen, "nav_records"),
}

class MainActivity : ComponentActivity() {
  private val pendingReferralLink = mutableStateOf<BoundReferralLink?>(null)
  private val pendingJaapSlot = mutableStateOf<com.example.jaap.JaapSlot?>(null)

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    configureAppCheck(this, intent)
    pendingReferralLink.value = parseReferralFromIntent(intent)
    pendingJaapSlot.value = com.example.jaap.JaapReminderHelper.parseJaapSlotFromIntent(intent)
    enableEdgeToEdge()

    val database = AstroDatabase.getInstance(applicationContext)
    val settingsStore = SettingsDataStore(applicationContext)
    val repository = AstroRepository(
      dao = database.birthChartDao(),
      waitingListDao = database.waitingListDao(),
      manualUpiRecordDao = database.manualUpiRecordDao(),
      uploadedPdfDao = database.uploadedPdfDao(),
      vastuRecordDao = database.vastuRecordDao(),
      settingsStore = settingsStore,
    )
    val firestoreDb = FirebaseFirestore.getInstance(getString(R.string.firestore_database_id))
    val cloudSync = CloudSyncRepository(firestoreDb)

    setContent {
      AstrolabeTheme {
        var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
        val incomingReferral by pendingReferralLink
        val incomingJaapSlot by pendingJaapSlot
        var showWebsiteHome by rememberSaveable { mutableStateOf(incomingJaapSlot == null) }
        LaunchedEffect(incomingJaapSlot) {
          if (incomingJaapSlot != null) {
            showWebsiteHome = false
          }
        }
        DisposableEffect(Unit) {
          val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
          }
          Firebase.auth.addAuthStateListener(listener)
          onDispose { Firebase.auth.removeAuthStateListener(listener) }
        }

        if (showWebsiteHome) {
          WebsiteScreen(
            isPrimaryHome = true,
            initialPage = "index.html",
            startInLiveMode = true,
            onOpenNativeApp = { showWebsiteHome = false },
          )
        } else {
          val user = currentUser
          if (user == null) {
            BackHandler { showWebsiteHome = true }
            AuthScreen(
              onAuthSuccess = { currentUser = Firebase.auth.currentUser },
            )
          } else {
            val uid = user.uid
            val email = user.email.orEmpty()
            val isParentMode = user.isEmailVerified &&
              email.equals(PARENT_ADMIN_EMAIL, ignoreCase = true)

          key(uid) {
            val vm: AstroViewModel = viewModel(
              key = uid,
              factory = AstroViewModel.factory(
                repository = repository,
                cloudSync = cloudSync,
                currentUserId = uid,
                currentUserEmail = email,
                isParentMode = isParentMode,
              ),
            )
            androidx.compose.runtime.LaunchedEffect(incomingReferral, uid) {
              val ref = incomingReferral
              if (ref != null) {
                vm.bindReferralLink(ref)
                pendingReferralLink.value = null
              }
            }
            AstrolabeApp(
              viewModel = vm,
              isParentMode = isParentMode,
              incomingJaapSlot = incomingJaapSlot,
              onConsumeJaapSlot = { pendingJaapSlot.value = null },
            )
            }
          }
        }
      }
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    parseReferralFromIntent(intent)?.let { parsed ->
      pendingReferralLink.value = parsed
    }
    com.example.jaap.JaapReminderHelper.parseJaapSlotFromIntent(intent)?.let { slot ->
      pendingJaapSlot.value = slot
    }
  }

  private fun parseReferralFromIntent(intent: Intent?): BoundReferralLink? {
    val dataStr = intent?.data?.toString() ?: return null
    return GroupPromoterEngine.parseReferralLink(dataStr)
  }
}

@Composable
private fun AstrolabeApp(
  viewModel: AstroViewModel,
  isParentMode: Boolean,
  incomingJaapSlot: com.example.jaap.JaapSlot? = null,
  onConsumeJaapSlot: () -> Unit = {},
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()

  // Master DB is strictly available ONLY in Parent Mode (admin account 888healthcaresystems@gmail.com)
  val mainTabs = remember(isParentMode) {
    if (isParentMode) {
      MainBottomTab.entries
    } else {
      MainBottomTab.entries.filter { it != MainBottomTab.MASTER_DB }
    }
  }
  val destinations = AstroDestination.entries
  var currentSectionName by rememberSaveable { mutableStateOf(AppSection.HOME.name) }
  val currentSection = AppSection.entries.firstOrNull { it.name == currentSectionName } ?: AppSection.HOME
  var currentTab by rememberSaveable { mutableIntStateOf(0) }
  var vastuFormData by remember { mutableStateOf(VastuFormData()) }
  LaunchedEffect(uiState.cloudMasterDbDocs, uiState.sharedCharts) {
    if (vastuFormData.name.isBlank() || vastuFormData.contactNumber.isBlank()) {
      val latestCloud = uiState.cloudMasterDbDocs.maxByOrNull { it.registeredAtMillis }
      val latestChart = uiState.sharedCharts.maxByOrNull { it.updatedAt?.seconds ?: 0L }
      val chartPhone = latestChart?.notes?.lines()
        ?.firstOrNull { it.trim().startsWith("WhatsApp Phone:", ignoreCase = true) }
        ?.substringAfter(":")
        ?.trim()
        .orEmpty()
      val fillName = latestCloud?.personName?.takeIf { it.isNotBlank() }
        ?: latestChart?.name?.takeIf { it.isNotBlank() }
        ?: ""
      val fillPhone = latestCloud?.whatsappNumber?.takeIf { it.isNotBlank() }
        ?: latestCloud?.phoneNumber?.takeIf { it.isNotBlank() }
        ?: chartPhone
      val fillCity = latestChart?.locationName?.substringBefore(",")?.trim().orEmpty()
      if (fillName.isNotBlank() || fillPhone.isNotBlank() || fillCity.isNotBlank()) {
        vastuFormData = vastuFormData.copy(
          name = vastuFormData.name.ifBlank { fillName },
          contactNumber = vastuFormData.contactNumber.ifBlank { fillPhone },
          city = vastuFormData.city.ifBlank { fillCity },
        )
      }
    }
  }
  var showVastuPackageSheet by remember { mutableStateOf(false) }
  var showWeakKundliEditor by remember { mutableStateOf(false) }
  var weakKundliEditorTarget by remember { mutableStateOf<BirthChartMeta?>(null) }
  var weakKundliReport by remember { mutableStateOf<WeakKundliPredictiveReport?>(null) }
  var inaccurateBirthChart by remember { mutableStateOf<BirthChartMeta?>(null) }
  var sampleReportPopupType by remember { mutableStateOf<SampleReportType?>(null) }
  var showWhatHowTutorial by remember { mutableStateOf(false) }
  var scrollToUtilitiesTrigger by remember { mutableIntStateOf(0) }
  val familyEligibility = remember(uiState.waitingListEntries, uiState.currentUserEmail, uiState.savedPredictiveReports) {
    FamilyPackageEngine.evaluateEligibility(
      entries = uiState.waitingListEntries,
      userEmail = uiState.currentUserEmail,
      savedReports = uiState.savedPredictiveReports,
    )
  }
  val prefsDataStore = remember(context) { com.example.data.SettingsDataStore(context.applicationContext) }
  val stoppedRemedyIds by prefsDataStore.stoppedRemedyEntryIdsFlow.collectAsState(initial = emptySet())
  val allJaapRecords by prefsDataStore.jaapRecordsFlow.collectAsState(initial = emptyList())
  val dailyJaapRemindersEnabled by prefsDataStore.dailyJaapRemindersEnabledFlow.collectAsState(initial = true)
  var activeJaapSlotFromDeepLink by remember { mutableStateOf<com.example.jaap.JaapSlot?>(null) }
  var durationFinishedFeature by remember { mutableStateOf<String?>(null) }
  val isClientDurationFinished = remember(
    isParentMode,
    uiState.waitingListEntries,
    uiState.currentUserEmail,
    stoppedRemedyIds,
  ) {
    !isParentMode && com.example.astrology.ClientDurationStatusHelper.isClientPackageDurationFinished(
      entries = uiState.waitingListEntries,
      userEmail = uiState.currentUserEmail,
      stoppedEntryIds = stoppedRemedyIds,
    )
  }
  val isClientDurationActive = remember(
    uiState.waitingListEntries,
    uiState.currentUserEmail,
    stoppedRemedyIds,
  ) {
    com.example.jaap.JaapReminderHelper.isClientDurationActive(
      entries = uiState.waitingListEntries,
      userEmail = uiState.currentUserEmail,
      stoppedEntryIds = stoppedRemedyIds,
    )
  }

  // Schedule daily 9:00 AM & 7:00 PM repeating Jaap link reminders automatically for activated duration clients
  LaunchedEffect(dailyJaapRemindersEnabled, isClientDurationActive) {
    com.example.jaap.JaapReminderHelper.scheduleDailyReminders(
      context = context.applicationContext,
      enabled = dailyJaapRemindersEnabled,
      isClientActive = isClientDurationActive,
    )
  }

  // Deep link jump straight into Jaap section when user taps a 9 AM / 7 PM notification
  LaunchedEffect(incomingJaapSlot) {
    if (incomingJaapSlot != null) {
      activeJaapSlotFromDeepLink = incomingJaapSlot
      currentSectionName = AppSection.JAAP.name
      onConsumeJaapSlot()
    }
  }
  val isQualifiedForActualReports = isParentMode || familyEligibility.isQualified || familyEligibility.isReportGenerated
  val openWeakKundliChecker: () -> Unit = {
    when {
      isQualifiedForActualReports -> {
        weakKundliEditorTarget = uiState.activeChartMeta.takeIf { !it.isCurrentSky && it.id > 0L }
        showWeakKundliEditor = true
      }
      isClientDurationFinished -> durationFinishedFeature = "Kundli generated reports"
      else -> sampleReportPopupType = SampleReportType.KUNDLI
    }
  }
  var showWeakVastuChecklist by remember { mutableStateOf(false) }
  var weakVastuItems by remember { mutableStateOf<List<VastuCheckedItem>>(emptyList()) }
  var weakVastuReport by remember { mutableStateOf<WeakVastuAuditReport?>(null) }
  val openWeakVastuChecker: () -> Unit = {
    when {
      isQualifiedForActualReports -> showWeakVastuChecklist = true
      isClientDurationFinished -> durationFinishedFeature = "Vastu generated reports"
      else -> sampleReportPopupType = SampleReportType.VASTU
    }
  }
  val openPalmistrySample: () -> Unit = {
    when {
      isQualifiedForActualReports -> currentSectionName = AppSection.PALMISTRY.name
      isClientDurationFinished -> durationFinishedFeature = "Palmistry"
      else -> sampleReportPopupType = SampleReportType.PALMISTRY
    }
  }
  val openNumerologySample: () -> Unit = {
    when {
      isQualifiedForActualReports -> currentSectionName = AppSection.NUMEROLOGY.name
      isClientDurationFinished -> durationFinishedFeature = "Numerology"
      else -> sampleReportPopupType = SampleReportType.NUMEROLOGY
    }
  }
  val openJaapSection: () -> Unit = {
    if (isClientDurationFinished) {
      durationFinishedFeature = "Daily Jaap"
    } else {
      currentSectionName = AppSection.JAAP.name
    }
  }

  // Persistent pending UPI tickets popup on Homepage (remains active until 100% verified from Master DB)
  val lifecycleOwner = LocalLifecycleOwner.current
  var unverifiedTickets by remember {
    mutableStateOf(
      UpiTicketStore.reconcileAll(context).first.filter { it.status != UpiTicketStatus.CONFIRMED },
    )
  }
  var showHomepagePendingPopup by remember { mutableStateOf(true) }

  LaunchedEffect(currentSection) {
    if (currentSection == AppSection.HOME) {
      val open = UpiTicketStore.reconcileAll(context).first.filter { it.status != UpiTicketStatus.CONFIRMED }
      unverifiedTickets = open
      if (open.isNotEmpty()) {
        showHomepagePendingPopup = true
      }
    }
  }

  DisposableEffect(lifecycleOwner, currentSection) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) {
        val open = UpiTicketStore.reconcileAll(context).first.filter { it.status != UpiTicketStatus.CONFIRMED }
        unverifiedTickets = open
        if (currentSection == AppSection.HOME && open.isNotEmpty()) {
          showHomepagePendingPopup = true
        }
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  LaunchedEffect(destinations.size) {
    if (currentTab >= destinations.size) currentTab = 0
  }

  val activeDestination = destinations.getOrElse(currentTab) { AstroDestination.CHART }

  val onSignOut: () -> Unit = {
    signOutFromGoogle(
      credentialManager = credentialManager,
      scope = scope,
    )
  }

  BackHandler(enabled = currentSection == AppSection.KUNDLI) {
    if (currentTab != 0) {
      currentTab = 0
    } else {
      currentSectionName = AppSection.HOME.name
    }
  }

  BackHandler(enabled = currentSection == AppSection.MASTER_DB) {
    currentSectionName = AppSection.HOME.name
  }

  if (currentSection != AppSection.KUNDLI) {
    val showMainBottomTabs = currentSection == AppSection.HOME ||
      currentSection == AppSection.KUNDLI_DETAILS ||
      currentSection == AppSection.VASTU ||
      currentSection == AppSection.JAAP ||
      currentSection == AppSection.MASTER_DB

    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = ObsidianNight,
      contentWindowInsets = WindowInsets.safeDrawing,
      bottomBar = {
        if (showMainBottomTabs) {
          Surface(
            color = MidnightSurface,
            shadowElevation = 6.dp,
          ) {
            Column(modifier = Modifier.navigationBarsPadding()) {
              HorizontalDivider(color = com.example.ui.theme.CelestialOutlineSubtle)
              NavigationBar(
                containerColor = MidnightSurface,
                tonalElevation = 0.dp,
                windowInsets = WindowInsets(0, 0, 0, 0),
                modifier = Modifier.padding(bottom = 8.dp),
              ) {
                mainTabs.forEach { tab ->
                  val selected = when (tab) {
                    MainBottomTab.UTILITY -> false
                    MainBottomTab.WHAT_HOW -> showWhatHowTutorial
                    else -> currentSection == tab.section && !showWhatHowTutorial
                  }
                  val badgeCount = if (tab == MainBottomTab.MASTER_DB) {
                    uiState.waitingListEntries.count { !it.isConfirmed }
                  } else {
                    0
                  }
                  NavigationBarItem(
                    selected = selected,
                    onClick = {
                      when (tab) {
                        MainBottomTab.UTILITY -> {
                          showWhatHowTutorial = false
                          currentSectionName = AppSection.HOME.name
                          scrollToUtilitiesTrigger += 1
                        }
                        MainBottomTab.WHAT_HOW -> {
                          showWhatHowTutorial = true
                        }
                        else -> {
                          showWhatHowTutorial = false
                          currentSectionName = tab.section.name
                        }
                      }
                    },
                    icon = {
                      BadgedBox(
                        badge = {
                          if (badgeCount > 0) {
                            Badge(containerColor = ChampagneGold, contentColor = Color.White) {
                              Text(badgeCount.toString())
                            }
                          }
                        },
                      ) {
                        Icon(
                          imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                          contentDescription = tab.label,
                        )
                      }
                    },
                    label = {
                      Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                          fontSize = if (mainTabs.size > 5) androidx.compose.ui.unit.TextUnit(9.5f, androidx.compose.ui.unit.TextUnitType.Sp) else MaterialTheme.typography.labelSmall.fontSize,
                        ),
                        maxLines = 1,
                        softWrap = false,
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
                    modifier = Modifier.testTag(tab.tag),
                  )
                }
              }
            }
          }
        }
      },
    ) { innerPadding ->
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
      ) {
        if (currentSection != AppSection.HOME) {
          AstrolabeGlobalTopBar()
        }
        Box(
          modifier = Modifier
            .weight(1f)
            .fillMaxSize(),
        ) {
          when (currentSection) {
          AppSection.HOME -> FrontPageScreen(
            uiState = uiState,
            onOpenKundli = {
              currentTab = 0
              currentSectionName = AppSection.KUNDLI.name
            },
            onOpenKundliTreatment = {
              currentTab = 0
              currentSectionName = AppSection.KUNDLI.name
            },
            onCheckWeakKundli = openWeakKundliChecker,
            onCheckWeakVastu = openWeakVastuChecker,
            onOpenVastu = { currentSectionName = AppSection.VASTU.name },
            onOpenJaap = openJaapSection,
            onOpenPalmistry = openPalmistrySample,
            onOpenTarot = { currentSectionName = AppSection.TAROT.name },
            onOpenPanchang = { currentSectionName = AppSection.PANCHANG.name },
            onOpenSuvichar = { currentSectionName = AppSection.SUVICHAR.name },
            onOpenNumerology = openNumerologySample,
            onOpenWebsite = { currentSectionName = AppSection.WEBSITE.name },
            onStartSolutionFlow = viewModel::openDiagnosisSheet,
            scrollToUtilitiesTrigger = scrollToUtilitiesTrigger,
            onSyncParentDb = viewModel::syncUserChartsToParentDb,
            onGenerateFamilyPackageReports = { elig ->
              val summary = GroupPromoterEngine.summaryForUser(
                entries = uiState.waitingListEntries,
                userEmail = uiState.currentUserEmail,
              )
              val kvReport = FamilyPackageEngine.buildFamilyKundliVastuReport(
                eligibility = elig,
                promoterId = summary.promoterId.orEmpty(),
              )
              val palmReport = FamilyPackageEngine.buildBonusPalmistryReport(
                eligibility = elig,
                promoterId = summary.promoterId.orEmpty(),
              )
              viewModel.savePredictiveReport(kvReport) {
                viewModel.savePredictiveReport(palmReport) {
                  android.widget.Toast.makeText(
                    context,
                    "Family Pack Kundli/Vastu Report + BONUS Palmistry Report generated & saved! 5 records unlocked.",
                    android.widget.Toast.LENGTH_LONG,
                  ).show()
                }
              }
            },
            onSubmitGiftBonusRequest = { name, groupId, promoterId, wa, amount, coupons, upi, note ->
              viewModel.submitGiftBonusTicket(
                clientName = name,
                groupId = groupId,
                promoterId = promoterId,
                whatsappNumber = wa,
                requestedAmountInr = amount,
                couponCodesSummary = coupons,
                clientUpiId = upi,
                clientNote = note,
              )
            },
            onSignOut = onSignOut,
          )
          AppSection.KUNDLI_DETAILS -> KundliDetailsScreen(
            onOpenKundliTreatment = {
              currentTab = 0
              currentSectionName = AppSection.KUNDLI.name
            },
            onCheckWeakKundli = openWeakKundliChecker,
            onCheckWeakVastu = openWeakVastuChecker,
            onBackHome = { currentSectionName = AppSection.HOME.name },
          )
          AppSection.VASTU -> VastuScienceScreen(
            onBackHome = { currentSectionName = AppSection.HOME.name },
            onOpenKundli = {
              currentTab = 0
              currentSectionName = AppSection.KUNDLI.name
            },
            onOpenJaap = openJaapSection,
            onOpenVastuTreatment = { currentSectionName = AppSection.VASTU_FORM.name },
          )
          AppSection.VASTU_FORM -> VastuTreatmentScreen(
            formData = vastuFormData,
            savedRecords = uiState.vastuRecords,
            waitingListEntries = uiState.waitingListEntries,
            currentUserEmail = uiState.currentUserEmail,
            boundReferralLink = uiState.boundReferralLink,
            onFormChange = { vastuFormData = it },
            onSaveRecord = { data, isNew ->
              viewModel.saveVastuRecord(data, countForDiscount = isNew) { savedId ->
                if (vastuFormData.id == data.id && vastuFormData.name == data.name) {
                  vastuFormData = vastuFormData.copy(id = savedId)
                }
              }
            },
            onDeleteRecord = { deletedId ->
              viewModel.deleteVastuRecord(deletedId)
              if (vastuFormData.id == deletedId) {
                vastuFormData = VastuFormData()
              }
            },
            onOpenCompass = { currentSectionName = AppSection.VASTU_COMPASS.name },
            onWantVastuRemedy = {
              val lock = PackageLockHelper.vastuLockForForm(
                vastuRecordId = vastuFormData.id,
                personName = vastuFormData.name,
                houseNo = vastuFormData.houseNo,
                contactNumber = vastuFormData.contactNumber,
                waitingListEntries = uiState.waitingListEntries,
                nowMillis = System.currentTimeMillis(),
              )
              if (lock == null) showVastuPackageSheet = true
            },
            onBack = { currentSectionName = AppSection.VASTU.name },
            onCloseHome = { currentSectionName = AppSection.HOME.name },
          )
          AppSection.VASTU_COMPASS -> VastuCompassScreen(
            formData = vastuFormData,
            waitingListEntries = uiState.waitingListEntries,
            onCaptureSaved = { cap ->
              val wasNewCapture = vastuFormData.capture == null
              val updatedForm = vastuFormData.copy(capture = cap)
              vastuFormData = updatedForm
              viewModel.saveVastuRecord(
                formData = updatedForm,
                countForDiscount = wasNewCapture && updatedForm.id == 0L,
              ) { savedId ->
                vastuFormData = updatedForm.copy(id = savedId)
              }
            },
            onWantVastuRemedy = {
              val lock = PackageLockHelper.vastuLockForForm(
                vastuRecordId = vastuFormData.id,
                personName = vastuFormData.name,
                houseNo = vastuFormData.houseNo,
                contactNumber = vastuFormData.contactNumber,
                waitingListEntries = uiState.waitingListEntries,
                nowMillis = System.currentTimeMillis(),
              )
              if (lock == null) showVastuPackageSheet = true
            },
            onBack = { currentSectionName = AppSection.VASTU_FORM.name },
            onCloseHome = { currentSectionName = AppSection.HOME.name },
          )
          AppSection.JAAP -> {
            val jaapSummary = GroupPromoterEngine.summaryForUser(
              entries = uiState.waitingListEntries,
              userEmail = uiState.currentUserEmail,
            )
            val visibleJaapRecords = remember(allJaapRecords, isParentMode, uiState.currentUserEmail) {
              if (isParentMode) {
                allJaapRecords
              } else {
                allJaapRecords.filter {
                  it.clientEmail.isBlank() || it.clientEmail.equals(uiState.currentUserEmail, ignoreCase = true)
                }
              }
            }
            JaapReligionScreen(
              onBackHome = { currentSectionName = AppSection.HOME.name },
              jaapRecords = visibleJaapRecords,
              isClientDurationActive = isClientDurationActive,
              isParentMode = isParentMode,
              remindersEnabled = dailyJaapRemindersEnabled,
              initialSlot = activeJaapSlotFromDeepLink,
              clientEmail = uiState.currentUserEmail,
              clientName = uiState.activeChartMeta.name.takeIf { !uiState.activeChartMeta.isCurrentSky }.orEmpty(),
              groupId = jaapSummary.groupId.ifBlank { "GENERAL" },
              onToggleReminders = { enabled ->
                scope.launch {
                  prefsDataStore.setDailyJaapRemindersEnabled(enabled)
                }
              },
              onSaveJaapRecord = { newRecord ->
                scope.launch {
                  val updated = (listOf(newRecord) + allJaapRecords)
                    .sortedByDescending { it.timestampMillis }
                    .take(500)
                  prefsDataStore.saveJaapRecords(updated)
                }
              },
              onDeleteJaapRecord = { recordId ->
                scope.launch {
                  val updated = allJaapRecords.filterNot { it.id == recordId }
                  prefsDataStore.saveJaapRecords(updated)
                }
              },
            )
          }
          AppSection.PALMISTRY -> {
            val palmSummary = GroupPromoterEngine.summaryForUser(
              entries = uiState.waitingListEntries,
              userEmail = uiState.currentUserEmail,
            )
            PalmistryScreen(
              onBackHome = { currentSectionName = AppSection.HOME.name },
              onSaveReport = if (isParentMode) { saved -> viewModel.savePredictiveReport(saved) } else null,
              groupId = palmSummary.groupId.ifBlank { "MASTER-DB" },
              promoterId = palmSummary.promoterId.orEmpty(),
              defaultPersonName = uiState.activeChartMeta.name.takeIf { !uiState.activeChartMeta.isCurrentSky }.orEmpty(),
            )
          }
          AppSection.TAROT -> TarotScreen(
            onBackHome = { currentSectionName = AppSection.HOME.name },
          )
          AppSection.PANCHANG -> DailyPanchangScreen(
            onBackHome = { currentSectionName = AppSection.HOME.name },
          )
          AppSection.SUVICHAR -> SuvicharScreen(
            onBackHome = { currentSectionName = AppSection.HOME.name },
          )
          AppSection.NUMEROLOGY -> {
            val numSummary = GroupPromoterEngine.summaryForUser(
              entries = uiState.waitingListEntries,
              userEmail = uiState.currentUserEmail,
            )
            NumerologyScreen(
              isAdminMode = isParentMode,
              initialName = uiState.activeChartMeta.name.takeIf { !uiState.activeChartMeta.isCurrentSky }.orEmpty(),
              initialDay = uiState.activeChartMeta.day.takeIf { !uiState.activeChartMeta.isCurrentSky && it in 1..31 } ?: 19,
              initialMonth = uiState.activeChartMeta.month.takeIf { !uiState.activeChartMeta.isCurrentSky && it in 1..12 } ?: 8,
              initialYear = uiState.activeChartMeta.year.takeIf { !uiState.activeChartMeta.isCurrentSky && it in 1900..2100 } ?: 1984,
              onSaveReport = if (isParentMode) { saved -> viewModel.savePredictiveReport(saved) } else null,
              groupId = numSummary.groupId.ifBlank { "MASTER-DB" },
              promoterId = numSummary.promoterId.orEmpty(),
              onBackHome = { currentSectionName = AppSection.HOME.name },
            )
          }
          AppSection.WEBSITE -> WebsiteScreen(
            onBackHome = { currentSectionName = AppSection.HOME.name },
          )
          AppSection.MASTER_DB -> if (isParentMode) {
            WaitingListScreen(
              uiState = uiState,
              onToggleConfirmed = { entry, checked, confirmedAt ->
                viewModel.setWaitingListConfirmation(entry.id, checked, confirmedAt)
              },
              onUploadPaymentPdf = viewModel::savePaymentPdf,
              onDeleteUploadedPdf = viewModel::deleteUploadedPdf,
              onConfirmPaymentFromPdf = viewModel::confirmPaymentFromPdf,
              onMarkPaymentDuplicate = viewModel::markPaymentDuplicate,
              onAddManualUpiRecord = viewModel::addManualUpiRecord,
              onDeleteManualUpiRecord = viewModel::deleteManualUpiRecord,
              onMatchManualRecords = viewModel::matchManualRecordsAgainstMasterDb,
              onUpdateContactDetails = viewModel::updateContactDetails,
              onSyncParentDb = viewModel::syncUserChartsToParentDb,
              onDeleteEntry = viewModel::deleteWaitingListEntry,
              onOpenKundli = { chartId ->
                viewModel.selectChart(chartId)
                currentTab = destinations.indexOf(AstroDestination.CHART).coerceAtLeast(0)
                currentSectionName = AppSection.KUNDLI.name
              },
              onExportBackupJson = viewModel::exportMasterDbBackupJson,
              onRestoreBackupJson = viewModel::restoreMasterDbFromBackupJson,
              onResolveGiftBonusTicket = viewModel::resolveGiftBonusTicket,
              onClearAndSeedTestData = viewModel::clearAndSeedFullTestData,
              onClearAllRecords = viewModel::clearAllMasterDbRecords,
              onCreateReconTestAndrToWeb = viewModel::createReconTestOnAndroid,
              onCheckReconTestWebToAndr = viewModel::checkReconTestFromWebOnAndroid,
              onOpenWebsite = { currentSectionName = AppSection.WEBSITE.name },
              onBackHome = { currentSectionName = AppSection.HOME.name },
            )
          } else {
            FrontPageScreen(
              uiState = uiState,
              onOpenKundli = {
                currentTab = 0
                currentSectionName = AppSection.KUNDLI.name
              },
              onOpenKundliTreatment = {
                currentTab = 0
                currentSectionName = AppSection.KUNDLI.name
              },
              onStartSolutionFlow = viewModel::openDiagnosisSheet,
              onCheckWeakKundli = openWeakKundliChecker,
              onCheckWeakVastu = openWeakVastuChecker,
              onOpenVastu = { currentSectionName = AppSection.VASTU.name },
              onOpenJaap = openJaapSection,
              onOpenPalmistry = openPalmistrySample,
              onOpenTarot = { currentSectionName = AppSection.TAROT.name },
              onOpenPanchang = { currentSectionName = AppSection.PANCHANG.name },
              onOpenSuvichar = { currentSectionName = AppSection.SUVICHAR.name },
              onOpenNumerology = openNumerologySample,
              onSyncParentDb = viewModel::syncUserChartsToParentDb,
              onSubmitGiftBonusRequest = { name, groupId, promoterId, wa, amount, coupons, upi, note ->
                viewModel.submitGiftBonusTicket(
                  clientName = name,
                  groupId = groupId,
                  promoterId = promoterId,
                  whatsappNumber = wa,
                  requestedAmountInr = amount,
                  couponCodesSummary = coupons,
                  clientUpiId = upi,
                  clientNote = note,
                )
              },
              onSignOut = onSignOut,
            )
          }
          AppSection.KUNDLI -> Unit
          }
          if (showWhatHowTutorial) {
            com.example.ui.components.HowItWorksTutorialDialog(
              onDismiss = { showWhatHowTutorial = false },
              onChoosePackage = {
                showWhatHowTutorial = false
                currentTab = 0
                currentSectionName = AppSection.KUNDLI.name
              },
            )
          }
        }
      }
    }

    if (showVastuPackageSheet) {
      DiagnosisBottomSheet(
        chart = uiState.activeChart,
        manualUpiRecords = uiState.manualUpiRecords,
        lockedUpiRefs = uiState.lockedUpiRefs,
        waitingListEntries = uiState.waitingListEntries,
        discountState = uiState.discountState,
        initialStep = DiagnosisStep.PACKAGES,
        initialNote = vastuFormData.toSummaryNote(),
        vastuRecordId = vastuFormData.id.takeIf { it > 0L } ?: -1L,
        vastuFormData = vastuFormData,
        currentUserEmail = uiState.currentUserEmail,
        boundReferralLink = uiState.boundReferralLink,
        onLockUpiRef = viewModel::lockUpiRef,
        onDiscountedPaymentUsed = viewModel::recordDiscountedPaymentCompleted,
        onAddWaitingEntry = { entry ->
          viewModel.addWaitingListEntry(entry)
          showVastuPackageSheet = false
          if (isParentMode) {
            currentSectionName = AppSection.MASTER_DB.name
          } else {
            currentTab = 0
            currentSectionName = AppSection.KUNDLI.name
          }
        },
        onDismiss = {
          showVastuPackageSheet = false
        },
      )
    }

    if (currentSection == AppSection.HOME && showHomepagePendingPopup && unverifiedTickets.isNotEmpty()) {
      HomepagePendingUpiPopup(
        unverifiedTickets = unverifiedTickets,
        isParentMode = isParentMode,
        onOpenMasterDb = {
          showHomepagePendingPopup = false
          currentSectionName = AppSection.MASTER_DB.name
        },
        onDismissForNow = {
          showHomepagePendingPopup = false
        },
      )
    }

    if (showWeakKundliEditor) {
      val mySummary = GroupPromoterEngine.summaryForUser(
        entries = uiState.waitingListEntries,
        userEmail = uiState.currentUserEmail,
      )
      val isLocked = GroupPromoterEngine.isLinkReceiverLocked(
        boundLink = uiState.boundReferralLink,
        isSelfQualifiedPromoter = mySummary.isQualifiedPromoter,
      )
      BirthChartEditorSheet(
        existing = weakKundliEditorTarget,
        lockedSenderPromoterId = if (isLocked) uiState.boundReferralLink?.senderPromoterId else null,
        lockedSenderName = if (isLocked) uiState.boundReferralLink?.senderName else null,
        autoFillPromoterId = if (!isLocked && mySummary.isFullyQualifiedPromoterWithLink) mySummary.promoterId else null,
        autoFillPromoterName = if (!isLocked && mySummary.isFullyQualifiedPromoterWithLink) mySummary.selfDisplayName else null,
        onSave = { meta ->
          showWeakKundliEditor = false
          weakKundliEditorTarget = null
          viewModel.saveBirthChart(meta, makeActive = true)
          viewModel.dismissPostSavePrompt()
          if (WeakKundliReportEngine.isBirthDataAccurate(meta)) {
            val generated = WeakKundliReportEngine.generateReport(meta)
            weakKundliReport = generated
            if (isParentMode) {
              val saved = WeakKundliReportEngine.buildSavedReportSummary(
                report = generated,
                groupId = mySummary.groupId.ifBlank { "MASTER-DB" },
                promoterId = mySummary.promoterId.orEmpty(),
                tickedIds = emptySet(),
              )
              viewModel.savePredictiveReport(saved)
              android.widget.Toast.makeText(
                context,
                "Weak Kundli report auto-saved as a separate record for ${generated.clientName}!",
                android.widget.Toast.LENGTH_SHORT,
              ).show()
            }
          } else {
            inaccurateBirthChart = meta
          }
        },
        onDismiss = {
          showWeakKundliEditor = false
          weakKundliEditorTarget = null
        },
      )
    }

    inaccurateBirthChart?.let { meta ->
      val accuracyLabel = ClientIdentityHelper.extractField(
        meta.notes,
        ClientIdentityHelper.BIRTH_ACCURACY_PREFIX,
      ).orEmpty().ifBlank { "Not confirmed as Accurate" }
      AccurateBirthRequiredDialog(
        personName = meta.name.ifBlank { "Client" },
        accuracyLabel = accuracyLabel,
        onEditBirthData = {
          inaccurateBirthChart = null
          weakKundliEditorTarget = meta
          showWeakKundliEditor = true
        },
        onDismiss = { inaccurateBirthChart = null },
      )
    }

    weakKundliReport?.let { report ->
      val mySummary = GroupPromoterEngine.summaryForUser(
        entries = uiState.waitingListEntries,
        userEmail = uiState.currentUserEmail,
      )
      WeakKundliReportDialog(
        report = report,
        groupId = mySummary.groupId,
        promoterId = mySummary.promoterId.orEmpty(),
        canSaveReport = true,
        canDownloadReport = isParentMode,
        isAlreadySaved = uiState.savedPredictiveReports.any { it.id == report.id },
        onSaveReport = { saved ->
          viewModel.savePredictiveReport(saved)
        },
        onEditBirthData = {
          val target = uiState.activeChartMeta.takeIf { !it.isCurrentSky && it.id > 0L }
          weakKundliReport = null
          weakKundliEditorTarget = target
          showWeakKundliEditor = true
        },
        onDismiss = { weakKundliReport = null },
      )
    }

    if (showWeakVastuChecklist) {
      WeakVastuChecklistDialog(
        initialItems = weakVastuItems,
        onGenerateReport = { items ->
          weakVastuItems = items
          showWeakVastuChecklist = false
          val mySummary = GroupPromoterEngine.summaryForUser(
            entries = uiState.waitingListEntries,
            userEmail = uiState.currentUserEmail,
          )
          val clientLabel = vastuFormData.name.ifBlank {
            mySummary.selfDisplayName.ifBlank {
              uiState.currentUserEmail.substringBefore("@").ifBlank { "Client" }
            }
          }
          val generatedVastu = WeakVastuAuditEngine.generateReport(
            items = items,
            clientName = clientLabel,
          )
          weakVastuReport = generatedVastu
          if (isParentMode) {
            val savedVastu = WeakVastuAuditEngine.buildSavedReportSummary(
              report = generatedVastu,
              groupId = mySummary.groupId.ifBlank { "MASTER-DB" },
              promoterId = mySummary.promoterId.orEmpty(),
              tickedIds = emptySet(),
            )
            viewModel.savePredictiveReport(savedVastu)
            android.widget.Toast.makeText(
              context,
              "Weak Vastu report auto-saved as a separate record for $clientLabel!",
              android.widget.Toast.LENGTH_SHORT,
            ).show()
          }
        },
        onDismiss = { showWeakVastuChecklist = false },
      )
    }

    weakVastuReport?.let { report ->
      val mySummary = GroupPromoterEngine.summaryForUser(
        entries = uiState.waitingListEntries,
        userEmail = uiState.currentUserEmail,
      )
      WeakVastuReportDialog(
        report = report,
        groupId = mySummary.groupId,
        promoterId = mySummary.promoterId.orEmpty(),
        canDownloadReport = isParentMode,
        isAlreadySaved = uiState.savedPredictiveReports.any { it.id == report.id },
        onSaveReport = { saved ->
          viewModel.savePredictiveReport(saved)
        },
        onEditChecklist = {
          weakVastuReport = null
          showWeakVastuChecklist = true
        },
        onDismiss = { weakVastuReport = null },
      )
    }

    sampleReportPopupType?.let { popupType ->
      SampleReportPopupDialog(
        type = popupType,
        isAdminMode = isParentMode,
        eligibility = familyEligibility,
        onOpenFullTool = {
          sampleReportPopupType = null
          when (popupType) {
            SampleReportType.KUNDLI -> {
              weakKundliEditorTarget = uiState.activeChartMeta.takeIf { !it.isCurrentSky && it.id > 0L }
              showWeakKundliEditor = true
            }
            SampleReportType.VASTU -> {
              showWeakVastuChecklist = true
            }
            SampleReportType.PALMISTRY -> {
              currentSectionName = AppSection.PALMISTRY.name
            }
            SampleReportType.NUMEROLOGY -> {
              currentSectionName = AppSection.NUMEROLOGY.name
            }
          }
        },
        onDismiss = { sampleReportPopupType = null },
      )
    }

    durationFinishedFeature?.let { feature ->
      com.example.ui.components.PackageDurationFinishedDialog(
        featureLabel = feature,
        onDismiss = { durationFinishedFeature = null },
      )
    }
    return
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useRail = maxWidth >= 720.dp

    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = ObsidianNight,
      contentWindowInsets = WindowInsets.safeDrawing,
      bottomBar = {
        if (!useRail) {
          NavigationBar(
            containerColor = MidnightSurface,
            tonalElevation = 0.dp,
          ) {
            destinations.forEachIndexed { idx, dest ->
              val selected = currentTab == idx
              val badgeCount = when (dest) {
                AstroDestination.ATLAS -> if (isParentMode) uiState.unseenUserChartsCount else 0
                else -> 0
              }
              val badgeColor = if (dest == AstroDestination.ATLAS) TrineTeal else ChampagneGold
              NavigationBarItem(
                selected = selected,
                onClick = { currentTab = idx },
                icon = {
                  BadgedBox(
                    badge = {
                      if (badgeCount > 0) {
                        Badge(containerColor = badgeColor, contentColor = Color.White) {
                          Text(badgeCount.toString())
                        }
                      }
                    },
                  ) {
                    Icon(
                      imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                      contentDescription = dest.label,
                    )
                  }
                },
                label = {
                  Text(
                    text = dest.label,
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
                modifier = Modifier.testTag(dest.tag),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
      ) {
        AstrolabeGlobalTopBar()
        Row(
          modifier = Modifier
            .weight(1f)
            .fillMaxSize(),
        ) {
        if (useRail) {
          NavigationRail(
            containerColor = MidnightSurface,
            modifier = Modifier.windowInsetsPadding(WindowInsets(0, 0, 0, 0)),
          ) {
            destinations.forEachIndexed { idx, dest ->
              val selected = currentTab == idx
              val badgeCount = when (dest) {
                AstroDestination.ATLAS -> if (isParentMode) uiState.unseenUserChartsCount else 0
                else -> 0
              }
              val badgeColor = if (dest == AstroDestination.ATLAS) TrineTeal else ChampagneGold
              NavigationRailItem(
                selected = selected,
                onClick = { currentTab = idx },
                icon = {
                  BadgedBox(
                    badge = {
                      if (badgeCount > 0) {
                        Badge(containerColor = badgeColor, contentColor = Color.White) {
                          Text(badgeCount.toString())
                        }
                      }
                    },
                  ) {
                    Icon(
                      imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                      contentDescription = dest.label,
                    )
                  }
                },
                label = {
                  Text(
                    text = dest.label,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                },
                colors = NavigationRailItemDefaults.colors(
                  selectedIconColor = ChampagneGold,
                  selectedTextColor = ChampagneGold,
                  indicatorColor = GoldContainer,
                  unselectedIconColor = StarlightDim,
                  unselectedTextColor = StarlightMuted,
                ),
                modifier = Modifier.testTag(dest.tag),
              )
            }
          }
        }

        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
          when (activeDestination) {
            AstroDestination.CHART -> ChartScreen(
              uiState = uiState,
              onSelectChart = viewModel::selectChart,
              onNewChart = viewModel::openNewChartEditor,
              onOpenSettings = { viewModel.setShowSettingsSheet(true) },
              onOpenDiagnosis = viewModel::openDiagnosisSheet,
              onPlanetClick = viewModel::openPlanetDetail,
              onAspectClick = viewModel::openAspectDetail,
              onSyncParentDb = viewModel::syncUserChartsToParentDb,
              onSignOut = onSignOut,
              onBackHome = { currentSectionName = AppSection.HOME.name },
            )
            AstroDestination.CHAKRAS -> ChakrasScreen(
              uiState = uiState,
              onSelectChart = viewModel::selectChart,
              onBackHome = { currentSectionName = AppSection.HOME.name },
            )
            AstroDestination.DASHA -> VimshottariDashaScreen(
              uiState = uiState,
              onSelectChart = viewModel::selectChart,
              onNewChart = viewModel::openNewChartEditor,
              onBackHome = { currentSectionName = AppSection.HOME.name },
            )
            AstroDestination.ATLAS -> AtlasScreen(
              uiState = uiState,
              onSearchChange = viewModel::updateSearchQuery,
              onOpenChart = { id ->
                viewModel.selectChart(id)
                currentTab = destinations.indexOf(AstroDestination.CHART).coerceAtLeast(0)
              },
              onNewChart = viewModel::openNewChartEditor,
              onEditChart = viewModel::openEditChartEditor,
              onDeleteChart = viewModel::deleteBirthChart,
              onOpenSettings = { viewModel.setShowSettingsSheet(true) },
              onSyncParentDb = viewModel::syncUserChartsToParentDb,
              onSignOut = onSignOut,
              onBackHome = { currentSectionName = AppSection.HOME.name },
            )
          }
        }
      }
      }
    }

    // Modal Bottom Sheets
    uiState.selectedPlanet?.let { pos ->
      PlanetDetailSheet(
        position = pos,
        onDismiss = viewModel::dismissDetailSheet,
      )
    }

    uiState.selectedAspect?.let { aspect ->
      AspectDetailSheet(
        aspect = aspect,
        onDismiss = viewModel::dismissDetailSheet,
      )
    }

    if (uiState.showChartEditor) {
      val mySummary = GroupPromoterEngine.summaryForUser(
        entries = uiState.waitingListEntries,
        userEmail = uiState.currentUserEmail,
      )
      val isLocked = GroupPromoterEngine.isLinkReceiverLocked(
        boundLink = uiState.boundReferralLink,
        isSelfQualifiedPromoter = mySummary.isQualifiedPromoter,
      )
      BirthChartEditorSheet(
        existing = uiState.editorTarget,
        lockedSenderPromoterId = if (isLocked) uiState.boundReferralLink?.senderPromoterId else null,
        lockedSenderName = if (isLocked) uiState.boundReferralLink?.senderName else null,
        autoFillPromoterId = if (!isLocked && mySummary.isFullyQualifiedPromoterWithLink) mySummary.promoterId else null,
        autoFillPromoterName = if (!isLocked && mySummary.isFullyQualifiedPromoterWithLink) mySummary.selfDisplayName else null,
        onSave = { meta -> viewModel.saveBirthChart(meta, makeActive = true) },
        onDismiss = viewModel::closeChartEditor,
      )
    }

    if (isParentMode && uiState.showSettingsSheet) {
      SettingsBottomSheet(
        settings = uiState.settings,
        onUpdate = viewModel::updateSettings,
        onDismiss = { viewModel.setShowSettingsSheet(false) },
      )
    }

    uiState.postSavePromptName?.let { savedName ->
      val activeKundliLock = PackageLockHelper.kundliLockForChart(
        chartId = uiState.activeChartMeta.id,
        isCurrentSky = uiState.activeChartMeta.isCurrentSky,
        waitingListEntries = uiState.waitingListEntries,
        nowMillis = System.currentTimeMillis(),
      )
      PostSaveConsultationDialog(
        personName = savedName,
        activeLock = activeKundliLock,
        onStartDiagnosis = viewModel::openDiagnosisSheet,
        onDismiss = viewModel::dismissPostSavePrompt,
      )
    }

    if (uiState.showDiagnosisSheet) {
      DiagnosisBottomSheet(
        chart = uiState.activeChart,
        manualUpiRecords = uiState.manualUpiRecords,
        lockedUpiRefs = uiState.lockedUpiRefs,
        waitingListEntries = uiState.waitingListEntries,
        discountState = uiState.discountState,
        currentUserEmail = uiState.currentUserEmail,
        boundReferralLink = uiState.boundReferralLink,
        onLockUpiRef = viewModel::lockUpiRef,
        onDiscountedPaymentUsed = viewModel::recordDiscountedPaymentCompleted,
        onAddWaitingEntry = { entry ->
          viewModel.addWaitingListEntry(entry)
          if (isParentMode) {
            currentSectionName = AppSection.MASTER_DB.name
          }
        },
        onDismiss = viewModel::closeDiagnosisSheet,
      )
    }
  }
}
