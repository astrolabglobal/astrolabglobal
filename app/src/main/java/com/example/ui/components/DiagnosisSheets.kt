package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import com.example.astrology.ClientIdentityHelper
import com.example.astrology.GroupPromoterEngine
import com.example.vastu.VastuFormData
import java.util.Locale
import kotlinx.coroutines.delay
import com.example.R
import com.example.astrology.AstroChart
import com.example.astrology.BoundReferralLink
import com.example.astrology.DiagnosisReport
import com.example.astrology.DiscountClockCalculator
import com.example.astrology.DiscountState
import com.example.astrology.withFiftyPercentDiscount
import com.example.astrology.withPercentDiscount
import com.example.astrology.GPAY_NUMBER
import com.example.astrology.KundliDiagnostics
import com.example.astrology.LifeConcern
import com.example.astrology.PackageLockStatus
import com.example.astrology.SOLUTION_PACKAGES
import com.example.astrology.SolutionClockCalculator
import com.example.astrology.SolutionPackage
import com.example.data.ManualUpiRecordEntity
import com.example.data.WaitingListEntity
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
import com.example.ui.theme.StarlightDim
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.TrineTeal
import com.example.ui.theme.TrineTealContainer

/**
 * Post-save pop-up shown immediately after saving a Kundli person to the database.
 * Emphasizes the diagnostic, doctor-like consultation approach with the primary CTA button
 * labeled "Reasons of your problems".
 */
@Composable
fun PostSaveConsultationDialog(
  personName: String,
  activeLock: PackageLockStatus? = null,
  onStartDiagnosis: () -> Unit,
  onDismiss: () -> Unit,
) {
  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(
      dismissOnBackPress = true,
      dismissOnClickOutside = false,
    ),
  ) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = MidnightSurface,
      border = BorderStroke(1.dp, CelestialOutline),
      tonalElevation = 2.dp,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("post_save_consultation_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 24.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier = Modifier
            .size(56.dp)
            .clip(CircleShape)
            .background(GoldContainer)
            .border(1.4.dp, ChampagneGold.copy(alpha = 0.45f), CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Default.MedicalServices,
            contentDescription = null,
            tint = ChampagneGold,
            modifier = Modifier.size(28.dp),
          )
        }

        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(TrineTealContainer)
            .padding(horizontal = 12.dp, vertical = 4.dp),
        ) {
          Text(
            text = "KUNDLI SAVED · ${personName.uppercase()}",
            style = MaterialTheme.typography.labelSmall,
            color = TrineTeal,
            fontWeight = FontWeight.SemiBold,
          )
        }

        Text(
          text = "Diagnose Before Treating",
          style = MaterialTheme.typography.headlineMedium,
          color = StarlightIvory,
          textAlign = TextAlign.Center,
        )
        Text(
          text = "उपचार से पहले सही जाँच (निदान)",
          style = MaterialTheme.typography.titleSmall,
          color = ChampagneGold,
          textAlign = TextAlign.Center,
          fontWeight = FontWeight.SemiBold,
        )

        Text(
          text = "We have a different approach in astro services — just like a doctor, we diagnose you before treating, and we have a very effective solution pattern.",
          style = MaterialTheme.typography.bodyMedium,
          color = StarlightMuted,
          textAlign = TextAlign.Center,
        )
        Text(
          text = "ज्योतिष सेवा में हमारा दृष्टिकोण अलग है — एक डॉक्टर की तरह हम उपचार से पहले आपकी समस्या का निदान करते हैं, और हमारे पास अत्यंत प्रभावी समाधान पद्धति है।",
          style = MaterialTheme.typography.bodySmall,
          color = StarlightIvory,
          textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(4.dp))

        if (activeLock != null) {
          PackageLockedActionButton(
            titleEn = "Reasons of your problems",
            titleHi = "आपकी समस्याओं के कारण (पैकेज पूरा होने तक लॉक)",
            lock = activeLock,
            testTag = "reasons_of_problems_button",
          )
        } else {
          Button(
            onClick = onStartDiagnosis,
            colors = ButtonDefaults.buttonColors(
              containerColor = ChampagneGold,
              contentColor = Color.White,
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 56.dp)
              .testTag("reasons_of_problems_button"),
          ) {
            Text(
              text = "Reasons of your problems\nआपकी समस्याओं के कारण",
              style = MaterialTheme.typography.titleSmall,
              textAlign = TextAlign.Center,
            )
          }
        }

        TextButton(
          onClick = onDismiss,
          modifier = Modifier.heightIn(min = 48.dp),
        ) {
          Text(
            text = "View Kundli First / पहले कुंडली देखें",
            style = MaterialTheme.typography.labelLarge,
            color = StarlightMuted,
          )
        }
      }
    }
  }
}

enum class DiagnosisStep {
  REPORT,
  SURE_SHOT_PACKAGE,
  PACKAGES,
  REGISTER_WAITING_LIST,
}

/**
 * Interactive Diagnostic & Solution Pattern sheet allowing users to select life concerns,
 * inspect a structured 3-step report derived from their saved Kundli, review the
 * Sure Shot Solution Package (108 combinations, Vimshottari Dasha roles, 108 Nakshatra steps),
 * choose one of the 5 packages, and save their registration to the Waiting List database.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiagnosisBottomSheet(
  chart: AstroChart,
  manualUpiRecords: List<ManualUpiRecordEntity> = emptyList(),
  lockedUpiRefs: Set<String> = emptySet(),
  waitingListEntries: List<WaitingListEntity> = emptyList(),
  discountState: DiscountState = DiscountState(),
  initialStep: DiagnosisStep = DiagnosisStep.SURE_SHOT_PACKAGE,
  initialNote: String = "",
  vastuRecordId: Long = -1L,
  vastuFormData: VastuFormData? = null,
  currentUserEmail: String = "",
  boundReferralLink: BoundReferralLink? = null,
  onLockUpiRef: (String) -> Unit = {},
  onDiscountedPaymentUsed: () -> Unit = {},
  onAddWaitingEntry: (WaitingListEntity) -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(
    skipPartiallyExpanded = true,
    confirmValueChange = { it != SheetValue.Hidden },
  )
  val sheetContext = LocalContext.current
  val sheetScope = rememberCoroutineScope()
  val schemeDataStore = remember(sheetContext) { com.example.data.SettingsDataStore(sheetContext.applicationContext) }
  val isVastuMode = vastuFormData != null ||
    vastuRecordId >= 0L ||
    initialNote.trimStart().startsWith("VASTU TREATMENT REQUEST")
  var step by remember(initialStep) { mutableStateOf(initialStep) }
  var selectedConcerns by remember { mutableStateOf(setOf(LifeConcern.CAREER)) }
  var problemNote by remember(initialNote) { mutableStateOf(initialNote) }
  var selectedPackage by remember { mutableStateOf(SOLUTION_PACKAGES.first()) }
  var selectedPackageIsDiscounted by remember { mutableStateOf(false) }
  var showDisclaimerDialog by remember { mutableStateOf(false) }
  var showGPayDialog by remember { mutableStateOf(false) }
  var isPaymentConfirmed by remember { mutableStateOf(false) }
  var confirmedPaymentRef by remember { mutableStateOf("") }
  var confirmedPaymentAtMillis by remember { mutableStateOf<Long?>(null) }
  var report by remember { mutableStateOf<DiagnosisReport?>(null) }

  val isPinnedVastuEntryPage = isVastuMode && step == DiagnosisStep.REGISTER_WAITING_LIST
  val isVividStyleStep = step == DiagnosisStep.SURE_SHOT_PACKAGE || step == DiagnosisStep.PACKAGES
  val sheetContainerColor = if (isVividStyleStep) Color(0xFF0A0F2C) else MidnightSurface

  val sharedSheetContent: @Composable () -> Unit = {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 18.dp, vertical = 14.dp)
        .padding(bottom = 18.dp)
        .navigationBarsPadding(),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      val headerTitle = when (step) {
        DiagnosisStep.REPORT -> "Diagnostic & Solution Plan"
        DiagnosisStep.SURE_SHOT_PACKAGE -> "You are getting results according to"
        DiagnosisStep.PACKAGES -> "Choose Your Package"
        DiagnosisStep.REGISTER_WAITING_LIST -> "My Master Database Entry"
      }

      if (isVividStyleStep) {
        val headerTitleHi = if (step == DiagnosisStep.SURE_SHOT_PACKAGE) {
          "आपको परिणाम इनके अनुसार मिल रहे हैं"
        } else {
          "अपना पैकेज चुनें"
        }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            RedOnWhiteHeadingBox(
              titleEn = headerTitle,
              titleHi = headerTitleHi,
              modifier = Modifier.weight(1f),
            )
            if (!isPinnedVastuEntryPage) {
              Surface(
                shape = CircleShape,
                color = VividDarkRedStyle.HeadingBg,
                border = BorderStroke(1.4.dp, VividDarkRedStyle.HeadingRed),
                modifier = Modifier.size(48.dp),
              ) {
                IconButton(
                  onClick = onDismiss,
                  modifier = Modifier
                    .fillMaxSize()
                    .testTag("close_diagnosis_button"),
                ) {
                  Icon(
                    Icons.Default.Close,
                    contentDescription = "Close diagnosis",
                    tint = VividDarkRedStyle.HeadingRed,
                  )
                }
              }
            }
          }
          if (step == DiagnosisStep.PACKAGES) {
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = VividDarkRedStyle.DeepIndigo,
              border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f)),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = "Kundli: ${chart.meta.name} · ${chart.zodiacSystem.displayName}",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
              )
            }
          }
        }
      } else {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = headerTitle,
              style = MaterialTheme.typography.headlineMedium,
              color = StarlightIvory,
            )
            Text(
              text = if (isVastuMode) {
                "Vastu Package · ${vastuFormData?.name?.takeIf { it.isNotBlank() } ?: "Purchaser"}"
              } else {
                "Kundli: ${chart.meta.name} · ${chart.zodiacSystem.displayName}"
              },
              style = MaterialTheme.typography.bodySmall,
              color = ChampagneGold,
            )
          }
          if (!isPinnedVastuEntryPage) {
            IconButton(
              onClick = onDismiss,
              modifier = Modifier.testTag("close_diagnosis_button"),
            ) {
              Icon(Icons.Default.Close, contentDescription = "Close diagnosis", tint = StarlightMuted)
            }
          }
        }
      }

      when (step) {
        DiagnosisStep.REPORT -> {
          val currentReport = report ?: KundliDiagnostics.generateReport(chart, selectedConcerns.toList(), problemNote)

          Surface(
            shape = RoundedCornerShape(14.dp),
            color = IndigoElevated,
            border = BorderStroke(1.dp, CelestialOutlineSubtle),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(
                text = "Lagna: ${currentReport.lagnaLabel}",
                style = MaterialTheme.typography.labelMedium,
                color = ChampagneGold,
              )
              Text(
                text = "Moon / Nakshatra: ${currentReport.moonLabel}",
                style = MaterialTheme.typography.labelMedium,
                color = StarlightMuted,
              )
              if (currentReport.userNote.isNotBlank()) {
                Text(
                  text = "Noted concern: \"${currentReport.userNote}\"",
                  style = MaterialTheme.typography.bodySmall,
                  color = StarlightDim,
                )
              }
            }
          }

          for (item in currentReport.items) {
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = IndigoElevated.copy(alpha = 0.72f),
              border = BorderStroke(1.dp, CelestialOutline),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Text(
                  text = item.concern.title,
                  style = MaterialTheme.typography.titleLarge,
                  color = ChampagneGold,
                )

                Text(
                  text = "1. Root Diagnosis (Kundli Reading)",
                  style = MaterialTheme.typography.titleSmall,
                  color = StarlightIvory,
                )
                item.primaryFindings.forEach { line ->
                  Text("• $line", style = MaterialTheme.typography.bodySmall, color = StarlightMuted)
                }

                HorizontalDivider(color = CelestialOutlineSubtle)

                Text(
                  text = "2. Pressure Factors to Address",
                  style = MaterialTheme.typography.titleSmall,
                  color = SquareCopper,
                )
                item.pressureFactors.forEach { line ->
                  Text("• $line", style = MaterialTheme.typography.bodySmall, color = StarlightMuted)
                }

                HorizontalDivider(color = CelestialOutlineSubtle)

                Text(
                  text = "3. Effective Solution Pattern",
                  style = MaterialTheme.typography.titleSmall,
                  color = TrineTeal,
                )
                item.actionSteps.forEachIndexed { idx, stepText ->
                  Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                      text = "Phase ${idx + 1}",
                      style = MaterialTheme.typography.labelSmall,
                      color = AntiqueBrass,
                      fontWeight = FontWeight.Bold,
                    )
                    Text(
                      text = stepText,
                      style = MaterialTheme.typography.bodySmall,
                      color = StarlightIvory,
                      modifier = Modifier.weight(1f),
                    )
                  }
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(4.dp))

          // Primary Sure Shot Solution Package button right with Choose Different Concerns
          Button(
            onClick = { step = DiagnosisStep.SURE_SHOT_PACKAGE },
            colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Color.White),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 52.dp)
              .testTag("sure_shot_package_button"),
          ) {
            Text(
              text = "Choose our sure shot solution package",
              style = MaterialTheme.typography.titleSmall,
              textAlign = TextAlign.Center,
            )
          }

          OutlinedButton(
            onClick = onDismiss,
            border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.6f)),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 50.dp),
          ) {
            Text("Close", color = ChampagneGold)
          }
        }

        DiagnosisStep.SURE_SHOT_PACKAGE -> {
          SureShotPackageContent(
            onYesIWantSolution = { step = DiagnosisStep.PACKAGES },
            onBack = onDismiss,
          )
        }

        DiagnosisStep.PACKAGES -> {
          PackagesContent(
            discountState = discountState,
            onSelectPackage = { pkg, discounted ->
              selectedPackage = if (discounted) pkg.withFiftyPercentDiscount() else pkg
              selectedPackageIsDiscounted = discounted
              showDisclaimerDialog = true
            },
            onBack = { step = DiagnosisStep.SURE_SHOT_PACKAGE },
          )
        }

        DiagnosisStep.REGISTER_WAITING_LIST -> {
          RegisterWaitingListContent(
            chart = chart,
            concerns = selectedConcerns.toList(),
            note = problemNote,
            vastuRecordId = vastuRecordId,
            vastuFormData = vastuFormData,
            currentUserEmail = currentUserEmail,
            waitingListEntries = waitingListEntries,
            boundReferralLink = boundReferralLink,
            selectedPackage = selectedPackage,
            paymentConfirmed = isPaymentConfirmed,
            paymentRef = confirmedPaymentRef,
            paymentConfirmedAtMillis = confirmedPaymentAtMillis,
            onBackToPackages = { step = DiagnosisStep.PACKAGES },
            onSubmit = { entry ->
              onAddWaitingEntry(entry)
              if (selectedPackageIsDiscounted) {
                onDiscountedPaymentUsed()
              }
              onDismiss()
            },
          )
        }
      }
    }
  }

  if (step == DiagnosisStep.PACKAGES) {
    // Open "Choose Your Package" from the TOP instead of the bottom
    var topSheetVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
      topSheetVisible = true
    }

    Dialog(
      onDismissRequest = onDismiss,
      properties = DialogProperties(
        usePlatformDefaultWidth = false,
        decorFitsSystemWindows = false,
        dismissOnBackPress = true,
        dismissOnClickOutside = false,
      ),
    ) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(Color.Black.copy(alpha = 0.62f)),
        contentAlignment = Alignment.TopCenter,
      ) {
        AnimatedVisibility(
          visible = topSheetVisible,
          enter = slideInVertically(
            animationSpec = tween(durationMillis = 320),
            initialOffsetY = { fullHeight -> -fullHeight },
          ) + fadeIn(animationSpec = tween(durationMillis = 220)),
          exit = slideOutVertically(
            animationSpec = tween(durationMillis = 240),
            targetOffsetY = { fullHeight -> -fullHeight },
          ) + fadeOut(animationSpec = tween(durationMillis = 180)),
        ) {
          Surface(
            modifier = Modifier
              .fillMaxWidth()
              .padding(bottom = 18.dp),
            shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
            color = sheetContainerColor,
            contentColor = Color.White,
            border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.3f)),
            shadowElevation = 12.dp,
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding(),
            ) {
              Box(modifier = Modifier.weight(1f, fill = false)) {
                sharedSheetContent()
              }
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(bottom = 10.dp),
                contentAlignment = Alignment.Center,
              ) {
                Box(
                  modifier = Modifier
                    .width(44.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color.White.copy(alpha = 0.55f)),
                )
              }
            }
          }
        }
      }
    }
  } else {
    ModalBottomSheet(
      onDismissRequest = {
        if (!isPinnedVastuEntryPage) {
          onDismiss()
        }
      },
      sheetState = sheetState,
      sheetGesturesEnabled = false,
      dragHandle = null,
      properties = ModalBottomSheetProperties(shouldDismissOnBackPress = !isPinnedVastuEntryPage),
      containerColor = sheetContainerColor,
      contentColor = if (isVividStyleStep) Color.White else StarlightIvory,
    ) {
      sharedSheetContent()
    }
  }

  if (showDisclaimerDialog) {
    PackageDisclaimerDialog(
      selectedPackage = selectedPackage,
      onAcceptAndContinue = {
        showDisclaimerDialog = false
        showGPayDialog = true
      },
      onDismiss = { showDisclaimerDialog = false },
    )
  }

  if (showGPayDialog) {
    val gpayClientName = if (isVastuMode) {
      vastuFormData?.name?.takeIf { it.isNotBlank() } ?: chart.meta.name
    } else {
      chart.meta.name
    }
    val gpayClientPhone = if (isVastuMode) {
      vastuFormData?.contactNumber?.takeIf { it.isNotBlank() } ?: chart.meta.phoneNumber
    } else {
      chart.meta.phoneNumber
    }
    val gpayClientCategory = if (isVastuMode) "Vastu" else "Astro"
    val gpayClientDetails = if (isVastuMode) {
      vastuFormData?.address?.takeIf { it.isNotBlank() }.orEmpty()
    } else {
      "${formatBirthDateTime(chart.meta)} · ${chart.meta.locationName}"
    }
    GPayPaymentDialog(
      selectedPackage = selectedPackage,
      manualUpiRecords = manualUpiRecords,
      lockedUpiRefs = lockedUpiRefs,
      clientName = gpayClientName,
      clientPhone = gpayClientPhone,
      clientCategory = gpayClientCategory,
      clientLocationOrBirth = gpayClientDetails,
      onLockUpiRef = onLockUpiRef,
      onContinueToMasterDb = { confirmed, ref, paidAt ->
        isPaymentConfirmed = confirmed
        confirmedPaymentRef = ref
        confirmedPaymentAtMillis = paidAt
        showGPayDialog = false
        step = DiagnosisStep.REGISTER_WAITING_LIST
      },
      onDismiss = { showGPayDialog = false },
    )
  }
}

@Composable
private fun SureShotPackageContent(
  onYesIWantSolution: () -> Unit,
  onBack: () -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    // Section A: 12 Rashis × 9 Planets = 108 Combinations
    PackageSectionCard(
      badge = "A",
      cardBg = VividDarkRedStyle.DeepIndigo,
      highlightBg = VividDarkRedStyle.SubBoxDarkBlue,
      title = "12 Rashis × 9 Planets = 108 Combinations",
      titleHindi = "12 राशियाँ × 9 ग्रह = 108 संयोजन",
      body = "When you are born, 9 planets and 12 rashis multiply — some planets sit in friends' rashis, some in neutral rashis, and some in unfriendly rashis. That is the base of sukh and dukh in your life.",
      bodyHindi = "जब आपका जन्म होता है, तो 9 ग्रह और 12 राशियाँ आपस में गुणा होकर 108 संयोजन बनाते हैं — कुछ ग्रह मित्र राशियों में, कुछ सम राशियों में और कुछ शत्रु राशियों में बैठते हैं। यही आपके जीवन के सुख और दुख का मूल आधार है।",
      highlight = "12 Rashis × 9 Planets = 108 combinations",
      highlightHindi = "12 राशियाँ × 9 ग्रह = 108 संयोजन",
      imageRes = R.drawable.img_combinations_108_1797777537004,
      imageDescription = "12 zodiac signs surrounding 9 planetary spheres representing 108 Vedic combinations",
    )

    // Section B: Vimshottari Dasha Hierarchy
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = VividDarkRedStyle.DeepCrimson,
      border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.72f)),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        RedOnWhiteHeadingBox(
          titleEn = "Vimshottari Dasha System",
          titleHi = "विंशोत्तरी दशा प्रणाली",
          leadingContent = { BadgeLetter("B") },
        )
        Image(
          painter = painterResource(id = R.drawable.img_vimshottari_dasha_1797777536960),
          contentDescription = "Four-tier cascading Vimshottari Dasha planetary hierarchy",
          contentScale = ContentScale.Crop,
          modifier = Modifier
            .fillMaxWidth()
            .height(146.dp)
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(12.dp)),
        )
        Text(
          text = "Your planets are triggered in Vimshottari Dasha systems:",
          style = MaterialTheme.typography.bodySmall,
          color = VividDarkRedStyle.BodyWhite,
        )
        Text(
          text = "आपके ग्रह विंशोत्तरी दशा प्रणाली में सक्रिय होते हैं:",
          style = MaterialTheme.typography.bodySmall,
          color = VividDarkRedStyle.BodyWhiteSoft,
        )

        val roles = listOf(
          Triple("1. Mahadasha Planet", "1. महादशा ग्रह", "Owner (मालिक)"),
          Triple("2. Antardasha Planet", "2. अंतर्दशा ग्रह", "General Manager (महाप्रबंधक)"),
          Triple("3. Shukashma Dasha Planet", "3. सूक्ष्म दशा ग्रह", "Manager (प्रबंधक)"),
          Triple("4. Pran Dasha Planet", "4. प्राण दशा ग्रह", "Worker (कार्यकर्ता)"),
        )
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = VividDarkRedStyle.SubBoxDarkBlue,
          border = BorderStroke(1.dp, Color.White.copy(alpha = 0.65f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            roles.forEachIndexed { idx, (dashaEn, dashaHi, role) ->
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = dashaEn,
                    style = MaterialTheme.typography.bodyMedium,
                    color = VividDarkRedStyle.BodyWhite,
                    fontWeight = FontWeight.SemiBold,
                  )
                  Text(
                    text = dashaHi,
                    style = MaterialTheme.typography.labelSmall,
                    color = VividDarkRedStyle.BodyWhiteSoft,
                  )
                }
                Text(
                  text = role,
                  style = MaterialTheme.typography.labelMedium,
                  color = VividDarkRedStyle.BodyWhite,
                  fontWeight = FontWeight.Bold,
                  textAlign = TextAlign.End,
                )
              }
              if (idx < roles.lastIndex) {
                HorizontalDivider(color = Color.White.copy(alpha = 0.35f))
              }
            }
          }
        }

        Text(
          text = "These 4 dasha planets play the most effective role in the results of your life.",
          style = MaterialTheme.typography.bodySmall,
          color = VividDarkRedStyle.BodyWhite,
        )
        Text(
          text = "ये 4 दशा ग्रह आपके जीवन के परिणामों में सबसे प्रभावी भूमिका निभाते हैं।",
          style = MaterialTheme.typography.bodySmall,
          color = VividDarkRedStyle.BodyWhiteSoft,
        )
      }
    }

    // Section C: 27 Nakshatras × 4 Padas = 108 Steps
    PackageSectionCard(
      badge = "C",
      cardBg = VividDarkRedStyle.DeepSapphire,
      highlightBg = VividDarkRedStyle.DeepRoyalPurple,
      title = "27 Nakshatras × 4 Padas = 108 Steps",
      titleHindi = "27 नक्षत्र × 4 चरण = 108 कदम",
      body = "Planets transit in 12 Rashis — going deeper, 27 nakshatras — going deeper still, 27 × 4 padas (steps) = 108 steps. These 9 stars in 108 step transits give positive and negative results.",
      bodyHindi = "ग्रह 12 राशियों में गोचर करते हैं — और गहराई में जाएँ तो 27 नक्षत्रों में — और भी गहराई में जाएँ तो 27 × 4 चरण (पद) = 108 कदमों में। इन 9 ग्रहों का 108 कदमों में गोचर सकारात्मक और नकारात्मक परिणाम देता है।",
      highlight = "27 × 4 padas (steps) = 108 steps",
      highlightHindi = "27 × 4 चरण (कदम) = 108 कदम",
      imageRes = R.drawable.img_nakshatra_108_steps_1797777538241,
      imageDescription = "27 constellation clusters rising across 4 concentric golden steps symbolizing 108 cosmic steps",
    )

    // Dr. Bhuvnesh Gupta Upgrade Card
    Surface(
      shape = RoundedCornerShape(18.dp),
      color = VividDarkRedStyle.DeepEmerald,
      border = BorderStroke(1.3.dp, Color.White.copy(alpha = 0.78f)),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        RedOnWhiteHeadingBox(
          titleEn = "Dr. Bhuvnesh Gupta · Research Method",
          titleHi = "डॉ. भुवनेश गुप्ता · शोध पद्धति",
          leadingContent = {
            Icon(
              imageVector = Icons.Default.Verified,
              contentDescription = null,
              tint = VividDarkRedStyle.HeadingRed,
              modifier = Modifier.size(22.dp),
            )
          },
        )
        Text(
          text = "What if we make your 108 combinations and 108 steps all positive in all aspects? It is possible now due to my (Dr. Bhuvnesh Gupta) years of research and thousands of applications.",
          style = MaterialTheme.typography.bodyMedium,
          color = VividDarkRedStyle.BodyWhite,
        )
        Text(
          text = "क्या हो यदि हम आपके सभी 108 संयोजनों और 108 कदमों को जीवन के हर क्षेत्र में सकारात्मक बना दें? मेरे (डॉ. भुवनेश गुप्ता) वर्षों के शोध और हजारों सफल प्रयोगों से अब यह संभव है।",
          style = MaterialTheme.typography.bodySmall,
          color = VividDarkRedStyle.BodyWhiteSoft,
        )
        Text(
          text = "If you want to upgrade your future, click the button below.",
          style = MaterialTheme.typography.bodySmall,
          color = VividDarkRedStyle.BodyWhite,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = "यदि आप अपना भविष्य बेहतर बनाना चाहते हैं, तो नीचे दिए गए बटन पर क्लिक करें।",
          style = MaterialTheme.typography.bodySmall,
          color = VividDarkRedStyle.BodyWhiteSoft,
          fontWeight = FontWeight.SemiBold,
        )
      }
    }

    Button(
      onClick = onYesIWantSolution,
      colors = ButtonDefaults.buttonColors(
        containerColor = VividDarkRedStyle.DeepBurntOrange,
        contentColor = Color.White,
      ),
      border = BorderStroke(1.5.dp, Color.White),
      shape = RoundedCornerShape(14.dp),
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 54.dp)
        .testTag("yes_i_want_solution_button"),
    ) {
      Text(
        text = "Yes, I want solution / हाँ, मुझे समाधान चाहिए",
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        color = Color.White,
        textAlign = TextAlign.Center,
      )
    }

    TextButton(
      onClick = onBack,
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 48.dp),
    ) {
      Text(
        text = "Back to Concerns / पीछे जाएँ",
        color = Color.White,
        fontWeight = FontWeight.SemiBold,
      )
    }
  }
}

@Composable
private fun PackageSectionCard(
  badge: String,
  cardBg: Color,
  highlightBg: Color,
  title: String,
  titleHindi: String,
  body: String,
  bodyHindi: String,
  highlight: String,
  highlightHindi: String,
  imageRes: Int? = null,
  imageDescription: String = "",
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = cardBg,
    border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.72f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      RedOnWhiteHeadingBox(
        titleEn = title,
        titleHi = titleHindi,
        leadingContent = { BadgeLetter(badge) },
      )
      if (imageRes != null) {
        Image(
          painter = painterResource(id = imageRes),
          contentDescription = imageDescription,
          contentScale = ContentScale.Crop,
          modifier = Modifier
            .fillMaxWidth()
            .height(146.dp)
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(12.dp)),
        )
      }
      Text(
        text = body,
        style = MaterialTheme.typography.bodySmall,
        color = VividDarkRedStyle.BodyWhite,
      )
      Text(
        text = bodyHindi,
        style = MaterialTheme.typography.bodySmall,
        color = VividDarkRedStyle.BodyWhiteSoft,
      )
      Column(
        modifier = Modifier
          .clip(RoundedCornerShape(10.dp))
          .background(highlightBg)
          .border(1.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
          .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Text(
          text = highlight,
          style = MaterialTheme.typography.labelMedium,
          color = VividDarkRedStyle.BodyWhite,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = highlightHindi,
          style = MaterialTheme.typography.labelSmall,
          color = VividDarkRedStyle.BodyWhiteSoft,
          fontWeight = FontWeight.SemiBold,
        )
      }
    }
  }
}

@Composable
private fun BadgeLetter(letter: String) {
  Box(
    modifier = Modifier
      .size(28.dp)
      .clip(CircleShape)
      .background(VividDarkRedStyle.HeadingRed),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = letter,
      style = MaterialTheme.typography.labelLarge,
      color = Color.White,
      fontWeight = FontWeight.ExtraBold,
    )
  }
}

@Composable
private fun PackagesContent(
  discountState: DiscountState = DiscountState(),
  onSelectPackage: (SolutionPackage, Boolean) -> Unit,
  onBack: () -> Unit,
) {
  var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
  LaunchedEffect(discountState) {
    while (true) {
      nowMillis = System.currentTimeMillis()
      delay(1_000L)
    }
  }
  val context = LocalContext.current
  val schemeStore = remember(context) { com.example.data.SettingsDataStore(context.applicationContext) }
  val adminScheme by schemeStore.discountSchemeConfigFlow.collectAsState(
    initial = com.example.astrology.DiscountSchemeConfig(),
  )
  val discountSnapshot = remember(discountState, nowMillis) {
    DiscountClockCalculator.evaluate(discountState, nowMillis)
  }
  val isAdminSchemeEligible = adminScheme.isCurrentlyEligible(nowMillis)
  val isDiscountEligible = discountSnapshot.isDiscountEligible || isAdminSchemeEligible
  val activeDiscountPercent = when {
    isAdminSchemeEligible -> adminScheme.safeDiscountPercent
    else -> 50
  }

  val packageColors = remember {
    listOf(
      VividDarkRedStyle.DeepIndigo,
      VividDarkRedStyle.DeepCrimson,
      VividDarkRedStyle.DeepEmerald,
      VividDarkRedStyle.DeepSapphire,
      VividDarkRedStyle.DeepBurntOrange,
    )
  }

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    DiscountClockBanner(discountState = discountState)
    if (isAdminSchemeEligible) {
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = PaymentGreen,
        border = BorderStroke(1.2.dp, Color.White),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("active_admin_discount_scheme_banner"),
      ) {
        Text(
          text = "${adminScheme.safeDiscountPercent}% Discount Scheme ACTIVE · Valid ${com.example.astrology.DiscountSchemeConfig.formatDate(adminScheme.fromDateMillis)} – ${com.example.astrology.DiscountSchemeConfig.formatDate(adminScheme.toDateMillis)}",
          style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
          color = Color.White,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        )
      }
    }

    // 5 Package Buttons
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
      SOLUTION_PACKAGES.forEachIndexed { index, pkg ->
        val isStarter = pkg.recommended
        val effectivePkg = if (isDiscountEligible) pkg.withPercentDiscount(activeDiscountPercent) else pkg
        val cardBg = packageColors[index % packageColors.size]
        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable { onSelectPackage(pkg, isDiscountEligible) }
            .testTag("package_${pkg.id}_button"),
          shape = RoundedCornerShape(14.dp),
          color = cardBg,
          border = BorderStroke(
            width = if (isStarter || isDiscountEligible) 2.dp else 1.2.dp,
            color = if (isDiscountEligible) Color(0xFF4ADE80) else Color.White.copy(alpha = 0.85f),
          ),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
              if (isStarter || isDiscountEligible) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                  if (isStarter) {
                    Box(
                      modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.White.copy(alpha = 0.22f))
                        .border(0.8.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                    ) {
                      Text(
                        text = "Suggested / सुझाया गया",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                      )
                    }
                  }
                  if (isDiscountEligible) {
                    Box(
                      modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(PaymentGreen)
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                    ) {
                      Text(
                        text = "50% OFF",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                      )
                    }
                  }
                }
              }
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = VividDarkRedStyle.HeadingBg,
                border = BorderStroke(1.dp, VividDarkRedStyle.HeadingRed),
              ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)) {
                  Text(
                    text = pkg.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = VividDarkRedStyle.HeadingRed,
                  )
                  if (pkg.titleHindi.isNotBlank()) {
                    Text(
                      text = pkg.titleHindi,
                      style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                      color = VividDarkRedStyle.HeadingRed,
                    )
                  }
                }
              }
              Text(
                text = if (pkg.durationLabelHindi.isNotBlank()) {
                  "${pkg.durationLabel} · ${pkg.durationLabelHindi}"
                } else {
                  pkg.durationLabel
                },
                style = MaterialTheme.typography.bodySmall,
                color = VividDarkRedStyle.BodyWhite,
                fontWeight = FontWeight.Medium,
              )
            }
            Column(horizontalAlignment = Alignment.End) {
              if (isDiscountEligible) {
                Text(
                  text = pkg.priceLabel,
                  style = MaterialTheme.typography.labelSmall.copy(textDecoration = TextDecoration.LineThrough),
                  color = Color.White.copy(alpha = 0.8f),
                )
                Text(
                  text = effectivePkg.priceLabel,
                  style = MaterialTheme.typography.titleMedium,
                  color = Color(0xFFA7F3D0),
                  fontWeight = FontWeight.ExtraBold,
                )
              } else {
                Text(
                  text = pkg.priceLabel,
                  style = MaterialTheme.typography.titleMedium,
                  color = VividDarkRedStyle.BodyWhite,
                  fontWeight = FontWeight.ExtraBold,
                )
              }
            }
          }
        }
      }
    }

    TextButton(
      onClick = onBack,
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 48.dp),
    ) {
      Text(
        text = "Back to Solution Overview / समाधान विवरण पर वापस जाएँ",
        color = Color.White,
        fontWeight = FontWeight.SemiBold,
        textAlign = TextAlign.Center,
      )
    }
  }
}

@Composable
private fun RegisterWaitingListContent(
  chart: AstroChart,
  concerns: List<LifeConcern>,
  note: String,
  vastuRecordId: Long = -1L,
  vastuFormData: VastuFormData? = null,
  currentUserEmail: String = "",
  waitingListEntries: List<WaitingListEntity> = emptyList(),
  boundReferralLink: BoundReferralLink? = null,
  selectedPackage: SolutionPackage,
  paymentConfirmed: Boolean,
  paymentRef: String,
  paymentConfirmedAtMillis: Long?,
  onBackToPackages: () -> Unit,
  onSubmit: (WaitingListEntity) -> Unit,
) {
  val registeredAtMillis = remember { System.currentTimeMillis() }
  val isVastuPackage = vastuFormData != null ||
    vastuRecordId >= 0L ||
    note.trimStart().startsWith("VASTU TREATMENT REQUEST")
  var showTestimonyDialog by remember { mutableStateOf(false) }
  var pendingEntryToSubmit by remember { mutableStateOf<WaitingListEntity?>(null) }
  val myGroupSummary = remember(waitingListEntries, currentUserEmail, registeredAtMillis) {
    GroupPromoterEngine.summaryForUser(
      entries = waitingListEntries,
      userEmail = currentUserEmail,
      nowMillis = registeredAtMillis,
    )
  }
  val isReceiverLocked = remember(boundReferralLink, myGroupSummary.isQualifiedPromoter) {
    GroupPromoterEngine.isLinkReceiverLocked(boundReferralLink, myGroupSummary.isQualifiedPromoter)
  }

  val defaultBirthDetails = remember(chart) {
    buildString {
      append(formatBirthDateTime(chart.meta))
      append(" · ")
      append(chart.meta.locationName)
      chart.rising?.let { append(" · Lagna: ${it.sign.vedicName}") }
      chart.moon?.let { append(" · Rashi: ${it.sign.vedicName} (${it.nakshatra.displayName})") }
    }
  }

  val defaultGateDegree = remember(vastuFormData) {
    vastuFormData?.capture?.let { cap ->
      "${cap.facingNameEn} (${cap.facingCode}) · ${cap.azimuthDegrees.toInt()}°"
    }.orEmpty()
  }
  val defaultLongitude = remember(vastuFormData) {
    vastuFormData?.capture?.longitude?.let { String.format(Locale.US, "%.6f", it) }.orEmpty()
  }
  val defaultLatitude = remember(vastuFormData) {
    vastuFormData?.capture?.latitude?.let { String.format(Locale.US, "%.6f", it) }.orEmpty()
  }

  val defaultName = remember(isVastuPackage, vastuFormData?.name, chart.meta.name) {
    if (isVastuPackage) {
      vastuFormData?.name?.trim().orEmpty()
    } else {
      chart.meta.name
    }
  }
  val defaultPhone = remember(isVastuPackage, vastuFormData?.contactNumber, chart.meta.phoneNumber) {
    if (isVastuPackage) {
      vastuFormData?.contactNumber?.trim().orEmpty()
    } else {
      chart.meta.phoneNumber.trim()
    }
  }

  var personName by remember(defaultName) { mutableStateOf(defaultName) }
  var birthDetails by remember(defaultBirthDetails) { mutableStateOf(defaultBirthDetails) }
  var vastuAddress by remember(vastuFormData) {
    mutableStateOf(
      vastuFormData?.composeFullAddress()
        ?.split(",")
        ?.map { it.trim() }
        ?.filterNot { it.startsWith("Promoter Ref:", ignoreCase = true) }
        ?.joinToString(", ")
        .orEmpty()
    )
  }
  var vastuGateDegree by remember(defaultGateDegree) { mutableStateOf(defaultGateDegree) }
  var vastuLongitude by remember(defaultLongitude) { mutableStateOf(defaultLongitude) }
  var vastuLatitude by remember(defaultLatitude) { mutableStateOf(defaultLatitude) }
  var phoneNumber by remember(defaultPhone) { mutableStateOf(defaultPhone) }
  var whatsappNumber by remember(defaultPhone) { mutableStateOf(defaultPhone) }
  var sameAsPhone by remember { mutableStateOf(true) }
  var emailAddress by remember { mutableStateOf("") }
  var errorText by remember { mutableStateOf<String?>(null) }
  var showPendingPayNowPopup by remember { mutableStateOf(false) }

  val fieldColors = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = ChampagneGold,
    unfocusedBorderColor = CelestialOutline,
    focusedLabelColor = ChampagneGold,
    unfocusedLabelColor = StarlightMuted,
    focusedTextColor = StarlightIvory,
    unfocusedTextColor = StarlightIvory,
    cursorColor = ChampagneGold,
  )

  val bannerBorder = if (paymentConfirmed) PaymentGreen else PaymentYellow
  val bannerBg = if (paymentConfirmed) PaymentGreenContainer else PaymentYellowContainer
  val bannerText = if (paymentConfirmed) PaymentGreen else PaymentYellowText

  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Surface(
      shape = RoundedCornerShape(14.dp),
      color = bannerBg,
      border = BorderStroke(1.8.dp, bannerBorder),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        modifier = Modifier.padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = if (paymentConfirmed) {
              "GPay Confirmed · $GPAY_NUMBER"
            } else {
              "Payment Pending · GPay $GPAY_NUMBER"
            },
            style = MaterialTheme.typography.labelSmall,
            color = bannerText,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = selectedPackage.title,
            style = MaterialTheme.typography.titleSmall,
            color = StarlightIvory,
          )
          Text(
            text = buildString {
              append("${selectedPackage.durationLabel} · Registered: ${SolutionClockCalculator.formatDateTime(registeredAtMillis)}")
              if (paymentRef.isNotBlank()) append(" · Txn: $paymentRef")
            },
            style = MaterialTheme.typography.labelSmall,
            color = StarlightMuted,
          )
        }
        Text(
          text = selectedPackage.priceLabel,
          style = MaterialTheme.typography.titleMedium,
          color = bannerText,
          fontWeight = FontWeight.Bold,
        )
      }
    }

    Text(
      text = if (paymentConfirmed) {
        "Google Pay confirmed this payment. Complete contact fields below to shift the record and Confirmed tick button into My Master Database."
      } else {
        "Saved as pending verification in My Master Database until Google Pay confirms payment to $GPAY_NUMBER. Complete contact fields below."
      },
      style = MaterialTheme.typography.bodySmall,
      color = StarlightMuted,
    )

    if (!paymentConfirmed) {
      Button(
        onClick = { showPendingPayNowPopup = true },
        colors = ButtonDefaults.buttonColors(
          containerColor = PaymentGreen,
          contentColor = Color.White,
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 48.dp)
          .testTag("waiting_list_pay_now_button"),
      ) {
        Text(
          text = "Pay Now · ${selectedPackage.priceLabel} (GPay / PhonePe / UPI)",
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        )
      }
    }

    OutlinedTextField(
      value = personName,
      onValueChange = {
        personName = it
        errorText = null
      },
      label = { Text(if (isVastuPackage) "Purchaser Name / नाम" else "Name") },
      singleLine = true,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("waiting_name_input"),
      colors = fieldColors,
    )

    if (isVastuPackage) {
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = IndigoElevated,
        border = BorderStroke(1.2.dp, ChampagneGold.copy(alpha = 0.55f)),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("vastu_details_section"),
      ) {
        Column(
          modifier = Modifier.padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
              text = "Vastu Details",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              color = ChampagneGold,
            )
            Text(
              text = "वास्तु विवरण (Address, Entry Gate Degree, Longitude, Latitude)",
              style = MaterialTheme.typography.labelSmall,
              color = StarlightMuted,
            )
          }

          OutlinedTextField(
            value = vastuAddress,
            onValueChange = { vastuAddress = it },
            label = { Text("Address / पता") },
            minLines = 2,
            maxLines = 3,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("waiting_vastu_address_input"),
            colors = fieldColors,
          )

          OutlinedTextField(
            value = vastuGateDegree,
            onValueChange = { vastuGateDegree = it },
            label = { Text("Entry Gate Degree / मुख्य द्वार डिग्री") },
            placeholder = { Text("e.g. North-East (NE) · 45°") },
            singleLine = true,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("waiting_vastu_gate_degree_input"),
            colors = fieldColors,
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedTextField(
              value = vastuLongitude,
              onValueChange = { vastuLongitude = it },
              label = { Text("Longitude") },
              placeholder = { Text("e.g. 77.2090") },
              singleLine = true,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
              modifier = Modifier
                .weight(1f)
                .testTag("waiting_vastu_longitude_input"),
              colors = fieldColors,
            )
            OutlinedTextField(
              value = vastuLatitude,
              onValueChange = { vastuLatitude = it },
              label = { Text("Latitude") },
              placeholder = { Text("e.g. 28.6139") },
              singleLine = true,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
              modifier = Modifier
                .weight(1f)
                .testTag("waiting_vastu_latitude_input"),
              colors = fieldColors,
            )
          }
        }
      }
    } else {
      OutlinedTextField(
        value = birthDetails,
        onValueChange = { birthDetails = it },
        label = { Text("Birth Details") },
        minLines = 2,
        maxLines = 3,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("waiting_birth_input"),
        colors = fieldColors,
      )
    }

    OutlinedTextField(
      value = phoneNumber,
      onValueChange = {
        phoneNumber = it
        if (sameAsPhone) whatsappNumber = it
        errorText = null
      },
      label = { Text(if (isVastuPackage) "Contact Number / संपर्क नंबर" else "Phone Number (WhatsApp)") },
      singleLine = true,
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("waiting_phone_input"),
      colors = fieldColors,
    )

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 48.dp)
        .clip(RoundedCornerShape(10.dp))
        .clickable {
          sameAsPhone = !sameAsPhone
          if (sameAsPhone) whatsappNumber = phoneNumber
        }
        .padding(horizontal = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Box(
        modifier = Modifier
          .size(22.dp)
          .clip(RoundedCornerShape(6.dp))
          .background(if (sameAsPhone) ChampagneGold else MidnightSurface)
          .border(1.2.dp, if (sameAsPhone) ChampagneGold else CelestialOutline, RoundedCornerShape(6.dp)),
        contentAlignment = Alignment.Center,
      ) {
        if (sameAsPhone) {
          Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
        }
      }
      Text(
        text = "WhatsApp number is same as phone number",
        style = MaterialTheme.typography.bodySmall,
        color = StarlightMuted,
      )
    }

    if (!sameAsPhone) {
      OutlinedTextField(
        value = whatsappNumber,
        onValueChange = {
          whatsappNumber = it
          errorText = null
        },
        label = { Text("WhatsApp Number") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("waiting_whatsapp_input"),
        colors = fieldColors,
      )
    }

    OutlinedTextField(
      value = emailAddress,
      onValueChange = {
        emailAddress = it
        errorText = null
      },
      label = { Text("Email Address") },
      singleLine = true,
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("waiting_email_input"),
      colors = fieldColors,
    )

    if (errorText != null) {
      Text(
        text = errorText!!,
        style = MaterialTheme.typography.bodySmall,
        color = SquareCopper,
      )
    }

    Button(
      onClick = {
        val cleanName = personName.trim()
        val cleanPhone = phoneNumber.trim()
        val cleanWa = if (sameAsPhone) cleanPhone else whatsappNumber.trim()
        val cleanEmail = emailAddress.trim()

        if (cleanName.isEmpty()) {
          errorText = "Please enter the person's name."
          return@Button
        }
        if (cleanPhone.isEmpty() && cleanWa.isEmpty() && cleanEmail.isEmpty()) {
          errorText = "Please enter at least a phone number, WhatsApp number, or email address."
          return@Button
        }

        val generatedClientId = ClientIdentityHelper.generateClientId(
          personName = cleanName,
          phoneNumber = cleanPhone,
          timestampMillis = registeredAtMillis,
        )
        val birthAccuracyFromChart = ClientIdentityHelper.extractField(
          chart.meta.notes,
          ClientIdentityHelper.BIRTH_ACCURACY_PREFIX,
        ).orEmpty()
        val clientPhotoFromChart = ClientIdentityHelper.extractField(
          chart.meta.notes,
          ClientIdentityHelper.CLIENT_PHOTO_PREFIX,
        ).orEmpty()

        val finalDetails = if (isVastuPackage) {
          buildString {
            append("Address: ")
            append(vastuAddress.trim().take(200).ifBlank { "Not provided" })
            if (vastuFormData?.isNonGroundFloor() == true) {
              append(" (Door from ${vastuFormData.floor.trim()})")
            }
            append("\nEntry Gate Degree: ")
            append(vastuGateDegree.trim().take(70).ifBlank { "Not captured" })
            append("\nLongitude: ")
            append(vastuLongitude.trim().take(24).ifBlank { "Not captured" })
            append("\nLatitude: ")
            append(vastuLatitude.trim().take(24).ifBlank { "Not captured" })
          }.take(395)
        } else {
          birthDetails.trim().ifBlank { defaultBirthDetails }.take(395)
        }
        val baseNotes = if (isVastuPackage) {
          buildString {
            append("VASTU TREATMENT REQUEST")
            if (cleanName.isNotBlank()) append("\nName: ").append(cleanName)
            if (vastuAddress.isNotBlank()) append("\nAddress: ").append(vastuAddress.trim())
            if (vastuFormData?.isNonGroundFloor() == true) {
              append("\nFloor Entry Note: Main door taken from ${vastuFormData.floor.trim()} (NOT Ground Floor)")
            }
            if (cleanPhone.isNotBlank()) append("\nContact: ").append(cleanPhone)
            if (vastuGateDegree.isNotBlank()) append("\nEntry Gate Degree: ").append(vastuGateDegree.trim())
            if (vastuLongitude.isNotBlank()) append("\nLongitude: ").append(vastuLongitude.trim())
            if (vastuLatitude.isNotBlank()) append("\nLatitude: ").append(vastuLatitude.trim())
            vastuFormData?.capture?.fileName?.takeIf { it.isNotBlank() }?.let {
              append("\nCompass Screenshot: ").append(it)
            }
          }
        } else {
          note.trim()
        }
        val resolvedGroupEmail = currentUserEmail.trim().lowercase(Locale.US).ifBlank {
          cleanEmail.lowercase(Locale.US)
        }
        val resolvedGroupId = GroupPromoterEngine.groupIdFromEmail(resolvedGroupEmail)
        val recordKey = GroupPromoterEngine.recordKeyForNewPurchase(
          isVastu = isVastuPackage,
          chartId = if (isVastuPackage || chart.meta.isCurrentSky) -1L else chart.meta.id,
          vastuRecordId = if (isVastuPackage) vastuRecordId else -1L,
          personName = cleanName,
        )
        val (priorRecordCount, hasCompletedPriorCycle) = GroupPromoterEngine.inspectPriorRecordHistory(
          recordKey = recordKey,
          allEntries = waitingListEntries,
          nowMillis = registeredAtMillis,
        )
        val isRepeatFromSameRecord = priorRecordCount > 0
        val repeatCycleNumber = priorRecordCount + 1
        val is3mPlusEligible = GroupPromoterEngine.isSchemeEligiblePackage(selectedPackage.id, selectedPackage.durationDays)

        val formPromoterRef = if (isVastuPackage) {
          vastuFormData?.resolvedPromoterRefLabel().orEmpty().ifBlank { "SELF" }
        } else {
          ClientIdentityHelper.extractField(
            chart.meta.notes,
            ClientIdentityHelper.PROMOTER_REF_PREFIX,
          )?.trim()?.uppercase(Locale.US).orEmpty().ifBlank { "SELF" }
        }
        // Referrer binding precedence:
        // 1) Link receiver not yet qualified as Promoter -> locked to link sender (unchangeable)
        // 2) Client fulfills BOTH Promoter ID + Reference Link -> counts under client's own ID if not explicitly set to someone else
        // 3) Otherwise use form selection
        val finalPromoterRef = when {
          isReceiverLocked && boundReferralLink != null -> boundReferralLink.senderPromoterId.trim().uppercase(Locale.US)
          myGroupSummary.isFullyQualifiedPromoterWithLink &&
            myGroupSummary.promoterId != null &&
            (formPromoterRef.isBlank() || formPromoterRef.equals("SELF", ignoreCase = true)) -> myGroupSummary.promoterId
          else -> formPromoterRef
        }
        val finalReferrerName = when {
          isReceiverLocked && boundReferralLink != null -> boundReferralLink.senderName.trim()
          myGroupSummary.isFullyQualifiedPromoterWithLink &&
            finalPromoterRef.equals(myGroupSummary.promoterId, ignoreCase = true) -> myGroupSummary.selfDisplayName
          else -> ""
        }
        val referrerColumnLabel = buildString {
          if (finalReferrerName.isNotBlank()) {
            append("$finalReferrerName ($finalPromoterRef)")
          } else {
            append(finalPromoterRef)
          }
          if (isRepeatFromSameRecord) append(" [Repeat #$repeatCycleNumber]")
          if (isReceiverLocked) append(" [Locked Link]")
        }
        val repeatPackageLabel = if (isRepeatFromSameRecord) {
          "Cycle #$repeatCycleNumber (Same Record)"
        } else {
          ""
        }

        val buildEntryWithTestimony: (String) -> WaitingListEntity = { testimonyText ->
          val finalNotes = ClientIdentityHelper.withClientMetadata(
            existingNotes = baseNotes,
            clientId = generatedClientId,
            packageTitle = "${selectedPackage.title} (${selectedPackage.durationDays}d · ${selectedPackage.priceLabel})",
            birthAccuracyNote = if (isVastuPackage) "" else birthAccuracyFromChart,
            clientPhotoPath = if (isVastuPackage) "" else clientPhotoFromChart,
            groupId = resolvedGroupId,
            groupEmail = resolvedGroupEmail,
            promoterRef = finalPromoterRef,
            referrerName = finalReferrerName,
            referrerColumn = referrerColumnLabel,
            repeatPackageLabel = repeatPackageLabel,
            recordKey = recordKey,
            testimony = testimonyText,
          )

          WaitingListEntity(
            chartId = if (isVastuPackage || chart.meta.isCurrentSky) -1L else chart.meta.id,
            vastuRecordId = if (isVastuPackage) vastuRecordId else -1L,
            personName = cleanName,
            birthDetails = finalDetails,
            packageId = selectedPackage.id,
            packageTitle = selectedPackage.title,
            priceLabel = selectedPackage.priceLabel,
            durationDays = selectedPackage.durationDays,
            phoneNumber = cleanPhone,
            whatsappNumber = cleanWa,
            emailAddress = cleanEmail,
            registeredAtMillis = registeredAtMillis,
            isConfirmed = false,
            confirmedAtMillis = null,
            concernsSummary = if (isVastuPackage) "Vastu Treatment" else concerns.joinToString(", ") { it.title },
            notes = finalNotes,
            paymentConfirmed = paymentConfirmed && paymentConfirmedAtMillis != null,
            paymentConfirmedAtMillis = if (paymentConfirmed) paymentConfirmedAtMillis else null,
            paymentReference = paymentRef,
            gpayNumber = GPAY_NUMBER,
          )
        }

        // Trigger Testimony popup when repeating a 3M / 6M / 1Y package from the same record after a completed cycle
        if (isRepeatFromSameRecord && hasCompletedPriorCycle && is3mPlusEligible) {
          pendingEntryToSubmit = buildEntryWithTestimony("")
          showTestimonyDialog = true
        } else {
          onSubmit(buildEntryWithTestimony(""))
        }
      },
      colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Color.White),
      shape = RoundedCornerShape(14.dp),
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 52.dp)
        .testTag("save_waiting_list_button"),
    ) {
      Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(modifier = Modifier.size(8.dp))
      Text("Shift to My Master Database", style = MaterialTheme.typography.titleSmall)
    }

    if (isVastuPackage) {
      Text(
        text = "This Vastu Details page stays here until you press \"Shift to My Master Database\".",
        style = MaterialTheme.typography.labelSmall,
        color = ChampagneGold,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
      )
    } else {
      TextButton(
        onClick = onBackToPackages,
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 48.dp),
      ) {
        Text("Change Package", color = StarlightMuted)
      }
    }

    Text(
      text = "May God Bless You",
      style = MaterialTheme.typography.titleMedium,
      color = AntiqueBrass,
      textAlign = TextAlign.Center,
      modifier = Modifier.fillMaxWidth(),
    )
  }

  if (showTestimonyDialog && pendingEntryToSubmit != null) {
    val baseEntry = pendingEntryToSubmit!!
    val cycleLabel = ClientIdentityHelper.extractField(baseEntry.notes, ClientIdentityHelper.REPEAT_PACKAGE_PREFIX).orEmpty()
    val cycleNum = Regex("#(\\d+)").find(cycleLabel)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 2
    RepeatTestimonyDialog(
      personName = baseEntry.personName,
      packageTitle = selectedPackage.title,
      repeatCycle = cycleNum,
      onSubmitTestimony = { testimony ->
        val updatedNotes = buildString {
          append(baseEntry.notes.trim())
          append("\n")
          append("${ClientIdentityHelper.TESTIMONY_PREFIX} ${testimony.replace("\n", " ").trim()}")
        }.take(980)
        showTestimonyDialog = false
        pendingEntryToSubmit = null
        onSubmit(baseEntry.copy(notes = updatedNotes))
      },
      onDismiss = {
        showTestimonyDialog = false
        pendingEntryToSubmit = null
      },
    )
  }

  if (showPendingPayNowPopup) {
    UpiPaymentAppsDialog(
      selectedPackage = selectedPackage,
      onDismiss = { showPendingPayNowPopup = false },
    )
  }
}
