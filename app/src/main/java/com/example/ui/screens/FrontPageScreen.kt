package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import coil.compose.AsyncImage
import com.example.astrology.ClientDurationStatusHelper
import com.example.astrology.DiscountSchemeConfig
import com.example.astrology.VastuWorkVideo
import com.example.data.SettingsDataStore
import com.example.ui.components.AboutMissionVisionSection
import com.example.ui.components.PackageDurationFinishedDialog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.astrology.GroupPromoterEngine
import com.example.astrology.PromoterRank
import com.example.ui.components.MasterDbPredictiveReportsDialog
import com.example.ui.components.ReferralRecordsDialog
import com.example.astrology.FamilyPackageEligibility
import com.example.astrology.FamilyPackageEngine
import com.example.ui.components.FamilyPackageGeneratorCard
import com.example.ui.components.RepeatPackageHistorySection
import com.example.ui.components.launchEmail
import com.example.ui.components.launchSms
import com.example.ui.components.launchWhatsApp
import com.example.ui.components.rememberCurrentEpochMillis
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PaymentGreen
import com.example.ui.theme.PaymentGreenContainer
import com.example.ui.theme.SquareCopper
import com.example.ui.theme.SquareCopperContainer
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import com.example.R
import com.example.ui.AstroUiState
import com.example.ui.components.AstrolabTriangleBrandMark
import com.example.ui.components.DiscountClockBanner
import com.example.ui.components.DownfallFiveReasonsSection
import com.example.ui.components.DownfallNotesSection
import com.example.ui.components.ExperiencedSafeHandsCard
import com.example.ui.components.FateMattersSeriouslyCard
import com.example.ui.components.ParentUpdateAvailableBanner
import com.example.ui.components.RoleStatusBar
import com.example.ui.theme.AmethystGlow
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted
import com.example.ui.components.AboutUsParityDialog
import com.example.ui.components.ConclusionVisionMissionDialog
import com.example.ui.components.DisclaimerListParityDialog
import com.example.ui.components.OfficialSamplePdfDialog
import com.example.ui.components.OfficialSamplePdfKind
import com.example.ui.components.PackagesAnalogyParityDialog
import com.example.ui.components.SurpriseDiscountParityDialog
import com.example.ui.components.WebsitePageOverlayDialog
import com.example.ui.components.WebsiteParityFlowBar
import com.example.ui.theme.TrineTeal

@Composable
fun FrontPageScreen(
  uiState: AstroUiState,
  onOpenKundli: () -> Unit,
  onOpenKundliTreatment: () -> Unit = onOpenKundli,
  onCheckWeakKundli: () -> Unit = onOpenKundliTreatment,
  onCheckWeakVastu: () -> Unit = {},
  onOpenVastu: () -> Unit,
  onOpenJaap: () -> Unit,
  onOpenPalmistry: () -> Unit = {},
  onOpenTarot: () -> Unit = {},
  onOpenPanchang: () -> Unit = {},
  onOpenSuvichar: () -> Unit = {},
  onOpenNumerology: () -> Unit = {},
  onOpenWebsite: () -> Unit = {},
  onStartSolutionFlow: () -> Unit = onOpenKundliTreatment,
  onSyncParentDb: () -> Unit = {},
  onGenerateFamilyPackageReports: (FamilyPackageEligibility) -> Unit = {},
  onSubmitGiftBonusRequest: (
    clientName: String,
    groupId: String,
    promoterId: String,
    whatsappNumber: String,
    requestedAmountInr: Int,
    couponCodesSummary: String,
    clientUpiId: String,
    clientNote: String,
  ) -> Unit = { _, _, _, _, _, _, _, _ -> },
  onSignOut: () -> Unit = {},
  scrollToUtilitiesTrigger: Int = 0,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val coroutineScope = rememberCoroutineScope()
  val lazyListState = androidx.compose.foundation.lazy.rememberLazyListState()
  androidx.compose.runtime.LaunchedEffect(scrollToUtilitiesTrigger) {
    if (scrollToUtilitiesTrigger > 0) {
      lazyListState.animateScrollToItem(7)
    }
  }
  val videoDataStore = remember(context) { SettingsDataStore(context.applicationContext) }
  val vastuWorkVideos by videoDataStore.vastuWorkVideosFlow.collectAsState(initial = emptyList())
  val discountSchemeConfig by videoDataStore.discountSchemeConfigFlow.collectAsState(initial = DiscountSchemeConfig())
  val stoppedRemedyIds by videoDataStore.stoppedRemedyEntryIdsFlow.collectAsState(initial = emptySet())
  val nowMillis = rememberCurrentEpochMillis()
  var showReferralRecordsDialog by remember { mutableStateOf(false) }
  var showSavedReportsDialog by remember { mutableStateOf(false) }
  var durationFinishedFeature by remember { mutableStateOf<String?>(null) }
  var overlayVideoPage by remember { mutableStateOf<Pair<String, String>?>(null) }
  var showAboutParity by remember { mutableStateOf(false) }
  var showPackagesParity by remember { mutableStateOf(false) }
  var showSurpriseParity by remember { mutableStateOf(false) }
  var activeOfficialPdf by remember { mutableStateOf<OfficialSamplePdfKind?>(null) }
  var showConclusionParity by remember { mutableStateOf(false) }
  var showDisclaimerParity by remember { mutableStateOf(false) }
  val isDurationFinished = remember(
    uiState.isParentMode,
    uiState.waitingListEntries,
    uiState.currentUserEmail,
    stoppedRemedyIds,
    nowMillis,
  ) {
    !uiState.isParentMode && ClientDurationStatusHelper.isClientPackageDurationFinished(
      entries = uiState.waitingListEntries,
      userEmail = uiState.currentUserEmail,
      stoppedEntryIds = stoppedRemedyIds,
      nowMillis = nowMillis,
    )
  }
  val myGroupSummary = remember(uiState.waitingListEntries, uiState.currentUserEmail, nowMillis) {
    GroupPromoterEngine.summaryForUser(
      entries = uiState.waitingListEntries,
      userEmail = uiState.currentUserEmail,
      nowMillis = nowMillis,
    )
  }
  val mySavedReports = remember(uiState.savedPredictiveReports, myGroupSummary.groupId, uiState.isParentMode) {
    if (uiState.isParentMode) {
      uiState.savedPredictiveReports
    } else {
      uiState.savedPredictiveReports.filter {
        it.groupId.equals(myGroupSummary.groupId, ignoreCase = true)
      }
    }
  }
  val familyEligibility = remember(uiState.waitingListEntries, uiState.currentUserEmail, uiState.savedPredictiveReports) {
    FamilyPackageEngine.evaluateEligibility(
      entries = uiState.waitingListEntries,
      userEmail = uiState.currentUserEmail,
      savedReports = uiState.savedPredictiveReports,
    )
  }
  val isReceiverLocked = remember(uiState.boundReferralLink, myGroupSummary.isQualifiedPromoter) {
    GroupPromoterEngine.isLinkReceiverLocked(
      boundLink = uiState.boundReferralLink,
      isSelfQualifiedPromoter = myGroupSummary.isQualifiedPromoter,
    )
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(ObsidianNight),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      state = lazyListState,
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 660.dp),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        RoleStatusBar(
          isParentMode = uiState.isParentMode,
          userEmail = uiState.currentUserEmail,
          onSignOut = onSignOut,
        )
      }

      // Exact Website 8-Step Sequential Blinking Flow Bar
      item {
        WebsiteParityFlowBar(
          onStep1ProblemReason = { overlayVideoPage = "What We Offer · 1. Astrolabe" to "triangle-flow-video.html" },
          onStep2WhyRemedy = { overlayVideoPage = "Why Remedy · Recharge · Family (42s)" to "why-remedy-video.html" },
          onStep2SolutionRemedy = { overlayVideoPage = "3. Solution Remedy" to "positive-rays-video.html" },
          onStep3AboutUs = { showAboutParity = true },
          onStep4Packages = { showPackagesParity = true },
          onStep5WantSolution = onStartSolutionFlow,
          onStep6Surprise = { showSurpriseParity = true },
          onStep7Conclusion = { showConclusionParity = true },
          onStep8Disclaimer = { showDisclaimerParity = true },
        )
      }

      // Hero banner card: Your Life Journey Success diagram (shifted to TOP of homepage)
      item {
        LifeJourneyTopBannerCard()
      }

      // Your Problems & Regular Downfall Due to Main [Natural Hand] Reasons
      item {
        DownfallFiveReasonsSection(
          onOpenKundliTreatment = onOpenKundliTreatment,
          onCheckWeakKundli = onCheckWeakKundli,
          onCheckWeakVastu = onCheckWeakVastu,
          onOpenJaap = {
            if (isDurationFinished) {
              durationFinishedFeature = "Daily Jaap"
            } else {
              onOpenJaap()
            }
          },
          discountSchemeConfig = discountSchemeConfig,
        )
      }

      // Interactive Triangle of Life Hub (3 buttons at triangle corners, title in center)
      item {
        TriangleOfLifeHub(
          onOpenKundli = onOpenKundli,
          onOpenVastu = onOpenVastu,
          onOpenJaap = {
            if (isDurationFinished) {
              durationFinishedFeature = "Daily Jaap"
            } else {
              onOpenJaap()
            }
          },
          isJaapDeactivated = isDurationFinished,
        )
      }

      // But Remember box (Note Points A, B, and C)
      item {
        DownfallNotesSection()
      }

      // Directly after But Remember: Don't Take Fate Part of Your Life Casually — Consider Seriously
      item {
        FateMattersSeriouslyCard()
      }

      // Directly after Fate Matters box: Don't Worry — You Are in Experienced Safe Hands (+ Vastu work videos)
      item {
        ExperiencedSafeHandsCard(
          videos = vastuWorkVideos,
          isParentMode = uiState.isParentMode,
          onUploadVideo = { uri, title, note ->
            coroutineScope.launch {
              val saved = withContext(Dispatchers.IO) {
                VastuWorkVideo.copyToInternalStorage(context.applicationContext, uri, title, note)
              }
              if (saved != null) {
                videoDataStore.saveVastuWorkVideos(listOf(saved) + vastuWorkVideos)
                Toast.makeText(context, "Vastu work video uploaded!", Toast.LENGTH_SHORT).show()
              } else {
                Toast.makeText(context, "Unable to read selected video.", Toast.LENGTH_SHORT).show()
              }
            }
          },
          onUploadMultipleVideos = { uris ->
            coroutineScope.launch {
              val savedList = withContext(Dispatchers.IO) {
                uris.mapNotNull { uri ->
                  val autoTitle = VastuWorkVideo.resolveDisplayName(context.applicationContext, uri)
                  VastuWorkVideo.copyToInternalStorage(context.applicationContext, uri, autoTitle, "")
                }
              }
              if (savedList.isNotEmpty()) {
                videoDataStore.saveVastuWorkVideos(savedList + vastuWorkVideos)
                Toast.makeText(context, "Uploaded ${savedList.size} Vastu video(s)!", Toast.LENGTH_SHORT).show()
              } else {
                Toast.makeText(context, "Unable to read selected videos.", Toast.LENGTH_SHORT).show()
              }
            }
          },
          onDeleteVideo = { video ->
            coroutineScope.launch {
              withContext(Dispatchers.IO) { VastuWorkVideo.deleteFile(video) }
              videoDataStore.saveVastuWorkVideos(vastuWorkVideos.filterNot { it.id == video.id })
              Toast.makeText(context, "Video removed.", Toast.LENGTH_SHORT).show()
            }
          },
        )
      }

      // Section label for the utility buttons — styled inside a dark bright-accented box with white text
      item {
        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp)
            .testTag("daily_guidance_heading_box"),
          shape = RoundedCornerShape(16.dp),
          color = Color(0xFF1A237E),
          border = BorderStroke(1.8.dp, Color(0xFFFFD54F)),
          shadowElevation = 5.dp,
        ) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .background(
                Brush.horizontalGradient(
                  colors = listOf(
                    Color(0xFF1A237E),
                    Color(0xFF0D47A1),
                    Color(0xFF00695C),
                  ),
                ),
              )
              .padding(horizontal = 16.dp, vertical = 14.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Box(
                modifier = Modifier
                  .size(40.dp)
                  .clip(CircleShape)
                  .background(Color.White.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Default.AutoAwesome,
                  contentDescription = "Utilities",
                  tint = Color.White,
                  modifier = Modifier.size(22.dp),
                )
              }
              Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
              ) {
                Text(
                  text = "Utilities",
                  style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                  color = Color.White,
                )
                Text(
                  text = "उपयोगिताएँ (Utilities)",
                  style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                  color = Color.White.copy(alpha = 0.94f),
                )
              }
            }
          }
        }
      }

      // 4 Square Homepage Buttons (2 x 2 grid)
      item {
        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            SquareHomeTile(
              icon = Icons.Default.PanTool,
              titleEn = "Palmistry",
              titleHi = if (isDurationFinished) "निष्क्रिय (Deactivated)" else "हस्तरेखा विज्ञान",
              subtitle = if (isDurationFinished) "Package duration finished" else "Both hands photo report",
              accentColor = if (isDurationFinished) Color(0xFF757575) else Color(0xFF3949AB),
              badgeBg = Color.White,
              testTag = "home_tile_palmistry",
              onClick = {
                if (isDurationFinished) {
                  durationFinishedFeature = "Palmistry"
                } else {
                  onOpenPalmistry()
                }
              },
              modifier = Modifier.weight(1f),
            )
            SquareHomeTile(
              icon = Icons.Default.Style,
              titleEn = "Tarot Card",
              titleHi = "टैरो कार्ड",
              subtitle = "78-card spread & reading",
              accentColor = AmethystGlow,
              badgeBg = Color.White,
              testTag = "home_tile_tarot",
              onClick = onOpenTarot,
              modifier = Modifier.weight(1f),
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            SquareHomeTile(
              icon = Icons.Default.WbSunny,
              titleEn = "Daily Panchang",
              titleHi = "दैनिक पंचांग",
              subtitle = "Tithi, Nakshatra & Muhurta",
              accentColor = TrineTeal,
              badgeBg = Color.White,
              testTag = "home_tile_panchang",
              onClick = onOpenPanchang,
              modifier = Modifier.weight(1f),
            )
            SquareHomeTile(
              icon = Icons.Default.MenuBook,
              titleEn = "Today Suvichar",
              titleHi = "आज का सुविचार",
              subtitle = "Gita, Ramayana, Bible & more",
              accentColor = Color(0xFF1B8A4E),
              badgeBg = Color.White,
              testTag = "home_tile_suvichar",
              onClick = onOpenSuvichar,
              modifier = Modifier.weight(1f),
            )
          }
          // Prominent Numerology & Life Path Report Button (high-contrast bright gold accent)
          Surface(
            onClick = onOpenNumerology,
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFFF5A623),
            border = BorderStroke(2.dp, Color.White),
            shadowElevation = 6.dp,
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 68.dp)
              .testTag("home_tile_numerology"),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .background(
                  Brush.horizontalGradient(
                    colors = listOf(Color(0xFF4A148C), Color(0xFF880E4F), Color(0xFFC62828)),
                  ),
                )
                .padding(horizontal = 16.dp, vertical = 14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Box(
                modifier = Modifier
                  .size(48.dp)
                  .clip(RoundedCornerShape(14.dp))
                  .background(Color.White),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Default.Calculate,
                  contentDescription = "Numerology, Life Path & Lo Shu Grid",
                  tint = Color(0xFFC62828),
                  modifier = Modifier.size(28.dp),
                )
              }
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                  text = "Numerology, Life Path & Lo Shu Grid",
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                  color = Color.White,
                )
                Text(
                  text = "अंक ज्योतिष · लाइफ पाथ रिपोर्ट, लो-शु ग्रिड, उपाय, मोबाइल व नाम सुझाव",
                  style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                  color = Color(0xFFFFF8E1),
                )
              }
            }
          }
        }
      }

      // Official Website Preview & Download HTML Card
      item {
        Surface(
          onClick = onOpenWebsite,
          shape = RoundedCornerShape(18.dp),
          color = Color.White,
          border = BorderStroke(1.5.dp, AntiqueBrass.copy(alpha = 0.75f)),
          shadowElevation = 2.dp,
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .testTag("home_official_website_card"),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Surface(
              shape = CircleShape,
              color = Color(0xFFFFE7C2),
              modifier = Modifier.size(44.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Default.Language,
                  contentDescription = "Official Website",
                  tint = ChampagneGold,
                  modifier = Modifier.size(24.dp),
                )
              }
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Official Website · Preview & Download HTML",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = StarlightIvory,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = "वेबसाइट देखें और डाउनलोड करें · Kundli, Vastu, Packages & Ranks",
                style = MaterialTheme.typography.labelSmall,
                color = StarlightMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }

      // Group ID & Promoter ID Card (shifted from top to bottom of homepage)
      item {
        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .testTag("home_group_promoter_card"),
          shape = RoundedCornerShape(18.dp),
          color = if (myGroupSummary.isQualifiedPromoter) PaymentGreenContainer else Color.White,
          border = BorderStroke(
            width = 1.5.dp,
            color = if (myGroupSummary.isQualifiedPromoter) PaymentGreen else AntiqueBrass.copy(alpha = 0.7f),
          ),
          shadowElevation = 2.dp,
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f),
              ) {
                Icon(
                  imageVector = if (myGroupSummary.isQualifiedPromoter) Icons.Default.WorkspacePremium else Icons.Default.Groups,
                  contentDescription = null,
                  tint = if (myGroupSummary.isQualifiedPromoter) PaymentGreen else ChampagneGold,
                  modifier = Modifier.size(20.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "Group ID: ${myGroupSummary.groupId}",
                    fontFamily = JetBrainsMonoFamily,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFF2B1810),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  if (uiState.currentUserEmail.isNotBlank()) {
                    Text(
                      text = uiState.currentUserEmail,
                      style = MaterialTheme.typography.labelSmall,
                      color = Color(0xFF6B4F3A),
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                }
              }

              // Rank display stays hidden in frontend until client completes 1st cycle & repeats 3M+ from same record
              if (myGroupSummary.isRankDisplayVisible) {
                Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = when (myGroupSummary.rank) {
                    PromoterRank.LIFE_CHANGER -> Color(0xFF6A1B9A)
                    PromoterRank.SOCIETY_HELPER -> TrineTeal
                    PromoterRank.PROMOTER -> PaymentGreen
                    PromoterRank.MEMBER -> ChampagneGold
                  },
                  modifier = Modifier.testTag("home_rank_badge"),
                ) {
                  Text(
                    text = if (myGroupSummary.rank.commissionPercent > 0) {
                      "${myGroupSummary.rank.titleEn} · ${myGroupSummary.rank.commissionPercent}%"
                    } else {
                      "Rank: ${myGroupSummary.rank.titleEn}"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                  )
                }
              }
            }

            // If user opened app via someone's referral link and isn't self-qualified yet, show locked referrer
            if (isReceiverLocked && uiState.boundReferralLink != null) {
              val bound = uiState.boundReferralLink
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = SquareCopperContainer,
                border = BorderStroke(1.dp, SquareCopper.copy(alpha = 0.6f)),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("home_bound_referrer_badge"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Locked referrer",
                    tint = SquareCopper,
                    modifier = Modifier.size(16.dp),
                  )
                  Text(
                    text = "Referred by: ${bound.senderName} (${bound.senderPromoterId}) · Locked until you become Promoter",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = SquareCopper,
                  )
                }
              }
            }

            if (myGroupSummary.isRankDisplayVisible && myGroupSummary.isQualifiedPromoter && myGroupSummary.promoterId != null) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "Promoter ID (प्रमोटर आईडी):",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF1B5E20),
                  )
                  Text(
                    text = myGroupSummary.promoterId,
                    fontFamily = JetBrainsMonoFamily,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = PaymentGreen,
                  )
                }
                OutlinedButton(
                  onClick = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("Promoter ID", myGroupSummary.promoterId))
                    Toast.makeText(context, "Copied Promoter ID: ${myGroupSummary.promoterId}", Toast.LENGTH_SHORT).show()
                  },
                  border = BorderStroke(1.dp, PaymentGreen),
                  shape = RoundedCornerShape(10.dp),
                  modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("home_copy_promoter_id_button"),
                ) {
                  Icon(Icons.Default.ContentCopy, contentDescription = null, tint = PaymentGreen, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.size(4.dp))
                  Text("Copy", color = PaymentGreen, style = MaterialTheme.typography.labelMedium)
                }
              }

              // Reference Link card (unlocked when BOTH Condition A: Promoter ID & Condition B: Repeat 3M+ are met)
              myGroupSummary.referenceLink?.let { refLink ->
                val shareMsg = buildString {
                  appendLine("Namaste! Experience Astrolab△E — Triangle of Life (Astro, Vastu & Naam Jaap).")
                  appendLine("Referred by: ${myGroupSummary.selfDisplayName} (Promoter ID: ${myGroupSummary.promoterId})")
                  append("Open & download using my reference link: $refLink")
                }
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = Color.White,
                  border = BorderStroke(1.2.dp, PaymentGreen.copy(alpha = 0.6f)),
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_reference_link_card"),
                ) {
                  Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      Icon(
                        imageVector = Icons.Default.Link,
                        contentDescription = null,
                        tint = PaymentGreen,
                        modifier = Modifier.size(18.dp),
                      )
                      Text(
                        text = "Your Software Reference Link / आपका रेफरेंस लिंक",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF1B5E20),
                      )
                    }
                    Text(
                      text = refLink,
                      fontFamily = JetBrainsMonoFamily,
                      style = MaterialTheme.typography.labelSmall,
                      color = Color(0xFF2B1810),
                      maxLines = 2,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      OutlinedButton(
                        onClick = {
                          val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                          clipboard.setPrimaryClip(ClipData.newPlainText("Astrolabe Reference Link", refLink))
                          Toast.makeText(context, "Reference link copied!", Toast.LENGTH_SHORT).show()
                        },
                        border = BorderStroke(1.dp, PaymentGreen),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                        modifier = Modifier
                          .weight(1f)
                          .heightIn(min = 48.dp)
                          .testTag("home_copy_ref_link_button"),
                      ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy link", tint = PaymentGreen, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.size(3.dp))
                        Text("Copy", color = PaymentGreen, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                      }
                      Button(
                        onClick = { launchWhatsApp(context, "", shareMsg) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B8A4E), contentColor = Color.White),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                        modifier = Modifier
                          .weight(1f)
                          .heightIn(min = 48.dp)
                          .testTag("home_share_ref_whatsapp_button"),
                      ) {
                        Icon(Icons.Default.Chat, contentDescription = "Share via WhatsApp", modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.size(3.dp))
                        Text("WA", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                      }
                      OutlinedButton(
                        onClick = { launchSms(context, "", shareMsg) },
                        border = BorderStroke(1.dp, TrineTeal),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                        modifier = Modifier
                          .weight(1f)
                          .heightIn(min = 48.dp)
                          .testTag("home_share_ref_sms_button"),
                      ) {
                        Icon(Icons.Default.Sms, contentDescription = "Share via SMS", tint = TrineTeal, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.size(3.dp))
                        Text("SMS", color = TrineTeal, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                      }
                      OutlinedButton(
                        onClick = { launchEmail(context, "", "Astrolabe Reference Link from ${myGroupSummary.selfDisplayName}", shareMsg) },
                        border = BorderStroke(1.dp, ChampagneGold),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                        modifier = Modifier
                          .weight(1f)
                          .heightIn(min = 48.dp)
                          .testTag("home_share_ref_email_button"),
                      ) {
                        Icon(Icons.Default.Email, contentDescription = "Share via Email", tint = ChampagneGold, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.size(3.dp))
                        Text("Mail", color = ChampagneGold, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                      }
                    }
                  }
                }
              }

              Button(
                onClick = { showReferralRecordsDialog = true },
                colors = ButtonDefaults.buttonColors(
                  containerColor = PaymentGreen,
                  contentColor = Color.White,
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .heightIn(min = 48.dp)
                  .testTag("home_your_referral_records_button"),
              ) {
                Icon(Icons.Default.CardGiftcard, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(6.dp))
                Text(
                  text = "Your Referral Records (${myGroupSummary.qualifiedReferredCount} · Rs ${myGroupSummary.totalBonusEarnedInr})",
                  style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                )
              }
            } else {
              Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                  text = if (myGroupSummary.isQualifiedPromoter && !myGroupSummary.isRankDisplayVisible) {
                    "Complete 1st package cycle & repeat a 3M/6M/1Y package from the same record to activate Rank Display & Reference Link."
                  } else {
                    "Packages under Group ID: ${myGroupSummary.purchasedUnderGroupCount} / ${GroupPromoterEngine.MIN_PACKAGES_FOR_PROMOTER} · Commission runs in backend & displays after repeating a 3M+ package from the same record."
                  },
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                  color = Color(0xFF5D3E2E),
                )
                LinearProgressIndicator(
                  progress = {
                    (myGroupSummary.purchasedUnderGroupCount.toFloat() / GroupPromoterEngine.MIN_PACKAGES_FOR_PROMOTER.toFloat())
                      .coerceIn(0f, 1f)
                  },
                  color = ChampagneGold,
                  trackColor = Color(0xFFEDE2D2),
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(4.dp)),
                )
              }
            }

            OutlinedButton(
              onClick = { showSavedReportsDialog = true },
              border = BorderStroke(1.dp, ChampagneGold),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("home_saved_kundli_reports_button"),
            ) {
              Icon(Icons.Default.Insights, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.size(6.dp))
              Text(
                text = "Saved Kundli, Vastu & Palmistry Reports (${mySavedReports.size})",
                color = Color(0xFF4E342E),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
              )
            }

            if (!uiState.isParentMode) {
              FamilyPackageGeneratorCard(
                eligibility = familyEligibility,
                onGenerateReports = { onGenerateFamilyPackageReports(familyEligibility) },
              )
            }
          }
        }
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

      // Repeat Package History from same record (bottom of Home Page)
      item {
        RepeatPackageHistorySection(repeatHistory = myGroupSummary.repeatHistory)
      }

      // About Us, Message (with Astrolab△E Logo), Vision & Mission cards at bottom of Homepage
      item {
        AboutMissionVisionSection()
      }

      // Good News: 3 Months+ Family Package 50% discount + surprise waiting (smiling thumbs-up cartoon)
      item {
        GoodNewsFamilyOfferCard()
      }
    }
  }

  if (showReferralRecordsDialog) {
    val myTickets = remember(uiState.giftBonusTickets, myGroupSummary.groupId, myGroupSummary.promoterId) {
      uiState.giftBonusTickets.filter { t ->
        t.groupId.equals(myGroupSummary.groupId, ignoreCase = true) ||
          (!myGroupSummary.promoterId.isNullOrBlank() && t.promoterId.equals(myGroupSummary.promoterId, ignoreCase = true))
      }
    }
    ReferralRecordsDialog(
      summary = myGroupSummary,
      clientTickets = myTickets,
      onSubmitGiftBonusRequest = { name, wa, amount, coupons, upi, note ->
        onSubmitGiftBonusRequest(
          name,
          myGroupSummary.groupId,
          myGroupSummary.promoterId.orEmpty(),
          wa,
          amount,
          coupons,
          upi,
          note,
        )
      },
      onDismiss = { showReferralRecordsDialog = false },
    )
  }

  if (showSavedReportsDialog) {
    MasterDbPredictiveReportsDialog(
      reports = mySavedReports,
      allowDownload = uiState.isParentMode,
      isPackageDurationFinished = isDurationFinished,
      onDismiss = { showSavedReportsDialog = false },
    )
  }

  durationFinishedFeature?.let { feature ->
    PackageDurationFinishedDialog(
      featureLabel = feature,
      onDismiss = { durationFinishedFeature = null },
    )
  }

  overlayVideoPage?.let { (title, file) ->
    WebsitePageOverlayDialog(
      title = title,
      assetFileName = file,
      onDismiss = { overlayVideoPage = null },
    )
  }

  if (showAboutParity) {
    AboutUsParityDialog(onDismiss = { showAboutParity = false })
  }

  if (showPackagesParity) {
    PackagesAnalogyParityDialog(
      onStartSolutionFlow = onStartSolutionFlow,
      onDismiss = { showPackagesParity = false },
    )
  }

  if (showSurpriseParity) {
    SurpriseDiscountParityDialog(
      onOpenSamplePdf = { kind ->
        showSurpriseParity = false
        activeOfficialPdf = kind
      },
      onDismiss = { showSurpriseParity = false },
    )
  }

  activeOfficialPdf?.let { kind ->
    OfficialSamplePdfDialog(
      kind = kind,
      onDismiss = { activeOfficialPdf = null },
    )
  }

  if (showConclusionParity) {
    ConclusionVisionMissionDialog(onDismiss = { showConclusionParity = false })
  }

  if (showDisclaimerParity) {
    DisclaimerListParityDialog(onDismiss = { showDisclaimerParity = false })
  }
}

@Composable
private fun LifeJourneyTopBannerCard() {
  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("home_life_journey_card"),
    shape = RoundedCornerShape(24.dp),
    shadowElevation = 4.dp,
    color = Color(0xFF2B1810),
    border = BorderStroke(1.2.dp, AntiqueBrass.copy(alpha = 0.65f)),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      // 16:9 labeled diagram: car shifted slightly back left on road; Road label sits clearly AFTER the car
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .aspectRatio(16f / 9f)
          .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
      ) {
        Image(
          painter = painterResource(id = R.drawable.img_life_journey_success_1797874036967),
          contentDescription = "Driver is Your Kundli, Your Vehicle is Vastu, Road is Your This Life / Past Karmas",
          modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
              // Seamless shift slightly left/back so more sunlit winding road opens up after the car
              scaleX = 1.09f
              scaleY = 1.09f
              translationX = -size.width * 0.045f
            },
          contentScale = ContentScale.Crop,
        )

        // Soft top scrim for crisp callout readability
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(74.dp)
            .align(Alignment.TopCenter)
            .background(
              Brush.verticalGradient(
                colors = listOf(Color(0x9920140E), Color.Transparent),
              ),
            ),
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
          val w = size.width
          val h = size.height

          fun drawLabeledArrow(
            start: Offset,
            end: Offset,
            color: Color,
          ) {
            drawLine(
              color = Color(0xCC1E120B),
              start = start,
              end = end,
              strokeWidth = 4.8.dp.toPx(),
              cap = StrokeCap.Round,
            )
            drawLine(
              color = color,
              start = start,
              end = end,
              strokeWidth = 2.6.dp.toPx(),
              cap = StrokeCap.Round,
            )

            val angle = atan2(end.y - start.y, end.x - start.x)
            val headLen = 10.dp.toPx()
            val spread = 0.52f
            val p1 = Offset(
              end.x - headLen * cos(angle - spread),
              end.y - headLen * sin(angle - spread),
            )
            val p2 = Offset(
              end.x - headLen * cos(angle + spread),
              end.y - headLen * sin(angle + spread),
            )
            val headPath = Path().apply {
              moveTo(end.x, end.y)
              lineTo(p1.x, p1.y)
              lineTo(p2.x, p2.y)
              close()
            }
            drawPath(
              path = headPath,
              color = Color(0xCC1E120B),
              style = Stroke(width = 2.4.dp.toPx()),
            )
            drawPath(path = headPath, color = color)
            drawCircle(color = Color(0xDD1E120B), radius = 5.dp.toPx(), center = end)
            drawCircle(color = color, radius = 3.2.dp.toPx(), center = end)
          }

          // 1. Arrow: Your Vehicle = Vastu (shifted car hood/body on left)
          drawLabeledArrow(
            start = Offset(w * 0.16f, h * 0.25f),
            end = Offset(w * 0.22f, h * 0.62f),
            color = Color(0xFF4BE0C8),
          )

          // 2. Arrow: Driver = Your Kundli (driver inside shifted car window)
          drawLabeledArrow(
            start = Offset(w * 0.45f, h * 0.20f),
            end = Offset(w * 0.45f, h * 0.46f),
            color = Color(0xFFFFD86B),
          )

          // 3. Arrow: Road = Your This Life / Past Karmas (winding road AFTER the car on right)
          drawLabeledArrow(
            start = Offset(w * 0.81f, h * 0.34f),
            end = Offset(w * 0.79f, h * 0.60f),
            color = Color(0xFFE7B8FF),
          )
        }

        // Label 1: Your Vehicle = Vastu
        DiagramCalloutPill(
          label = "Your Vehicle = Vastu",
          dotColor = Color(0xFF4BE0C8),
          modifier = Modifier
            .align(Alignment.TopStart)
            .padding(start = 6.dp, top = 12.dp),
        )

        // Label 2: Driver = Your Kundli
        DiagramCalloutPill(
          label = "Driver = Your Kundli",
          dotColor = Color(0xFFFFD86B),
          modifier = Modifier
            .align(Alignment.TopCenter)
            .padding(top = 6.dp, end = 24.dp),
        )

        // Label 3: Road = Your This Life / Past Karmas (positioned clearly AFTER the car)
        DiagramCalloutPill(
          label = "Road = Your This Life\n/ Past Karmas",
          dotColor = Color(0xFFE7B8FF),
          modifier = Modifier
            .align(Alignment.TopEnd)
            .padding(end = 6.dp, top = 14.dp),
        )
      }

      // Title footer below diagram (3 legend boxes removed per user request)
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .background(
            Brush.verticalGradient(
              colors = listOf(Color(0xFF3A2216), Color(0xFF26160E)),
            ),
          )
          .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        Surface(
          color = Color(0xFF26160E),
          border = BorderStroke(1.dp, Color(0xFFFF3B30).copy(alpha = 0.7f)),
          shape = RoundedCornerShape(12.dp),
        ) {
          AstrolabTriangleBrandMark(
            textColor = Color(0xFFFFF8EE),
            triangleColor = Color(0xFFFF4B45),
            letterInTriangleColor = Color.White,
            sloganColor = Color(0xFFFF6E66),
            wordFontSize = 13.sp,
            triangleSize = 19.dp,
            letterFontSize = 9.5.sp,
            sloganFontSize = 11.5.sp,
            uppercaseWord = true,
            modifier = Modifier.padding(start = 10.dp, end = 10.dp, top = 5.dp, bottom = 3.dp),
          )
        }
        Text(
          text = "Your Life Journey Success",
          style = MaterialTheme.typography.displayMedium,
          color = Color(0xFFFFF8EE),
        )
        Text(
          text = "आपकी जीवन यात्रा की सफलता का त्रिकोण",
          style = MaterialTheme.typography.titleMedium,
          color = Color(0xFFFFE7C2),
        )
      }
    }
  }
}

@Composable
private fun TriangleOfLifeHub(
  onOpenKundli: () -> Unit,
  onOpenVastu: () -> Unit,
  onOpenJaap: () -> Unit,
  isJaapDeactivated: Boolean = false,
) {
  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("triangle_of_life_hub"),
    shape = RoundedCornerShape(24.dp),
    color = Color.White,
    border = BorderStroke(1.5.dp, AntiqueBrass.copy(alpha = 0.65f)),
    shadowElevation = 3.dp,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .aspectRatio(1.06f),
      ) {
        // Golden Triangle wireframe connecting the 3 corner buttons + subtle inner triangle
        Canvas(modifier = Modifier.fillMaxSize()) {
          val top = Offset(size.width * 0.50f, size.height * 0.14f)
          val bottomLeft = Offset(size.width * 0.21f, size.height * 0.84f)
          val bottomRight = Offset(size.width * 0.79f, size.height * 0.84f)
          val centroid = Offset(
            (top.x + bottomLeft.x + bottomRight.x) / 3f,
            (top.y + bottomLeft.y + bottomRight.y) / 3f,
          )

          val trianglePath = Path().apply {
            moveTo(top.x, top.y)
            lineTo(bottomRight.x, bottomRight.y)
            lineTo(bottomLeft.x, bottomLeft.y)
            close()
          }

          drawPath(
            path = trianglePath,
            brush = Brush.verticalGradient(
              colors = listOf(
                Color(0x28C4912A),
                Color(0x1E0D7C6B),
              ),
              startY = top.y,
              endY = bottomLeft.y,
            ),
          )
          drawPath(
            path = trianglePath,
            color = AntiqueBrass,
            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
          )

          // Inner connecting lines radiating from center to each vertex
          drawLine(
            color = ChampagneGold.copy(alpha = 0.55f),
            start = centroid,
            end = top,
            strokeWidth = 1.8.dp.toPx(),
            cap = StrokeCap.Round,
          )
          drawLine(
            color = TrineTeal.copy(alpha = 0.55f),
            start = centroid,
            end = bottomLeft,
            strokeWidth = 1.8.dp.toPx(),
            cap = StrokeCap.Round,
          )
          drawLine(
            color = AmethystGlow.copy(alpha = 0.55f),
            start = centroid,
            end = bottomRight,
            strokeWidth = 1.8.dp.toPx(),
            cap = StrokeCap.Round,
          )
        }

        // Positioned center text medallion cleanly inside the triangle
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(top = 48.dp, bottom = 36.dp),
          contentAlignment = Alignment.Center,
        ) {
          Surface(
            shape = CircleShape,
            color = Color(0xFF2E1A11),
            border = BorderStroke(2.2.dp, AntiqueBrass),
            shadowElevation = 6.dp,
            modifier = Modifier
              .size(124.dp)
              .testTag("triangle_center_label"),
          ) {
            Column(
              modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Center,
            ) {
              AstrolabTriangleBrandMark(
                textColor = Color(0xFFFFF8EE),
                triangleColor = Color(0xFFFF4B45),
                letterInTriangleColor = Color.White,
                sloganColor = Color(0xFFFF6E66),
                wordFontSize = 13.sp,
                triangleSize = 20.dp,
                letterFontSize = 9.5.sp,
                sloganFontSize = 11.5.sp,
                horizontalAlignment = Alignment.CenterHorizontally,
                uppercaseWord = true,
              )
              Text(
                text = "जीवन का त्रिकोण",
                color = Color(0xFFFFE7C2),
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }

        // Vertex 1 (Top): Your Kundli
        TriangleCornerButton(
          icon = Icons.Default.AutoAwesome,
          titleEn = "Your Kundli",
          titleHi = "आपकी कुंडली",
          containerColor = ChampagneGold,
          accentTint = Color(0xFFFFE7A3),
          testTag = "front_btn_your_kundli",
          onClick = onOpenKundli,
          modifier = Modifier
            .align(Alignment.TopCenter)
            .widthIn(min = 132.dp, max = 160.dp),
        )

        // Vertex 2 (Bottom-Left): Your Vastu
        TriangleCornerButton(
          icon = Icons.Default.HomeWork,
          titleEn = "Your Vastu",
          titleHi = "आपका वास्तु",
          containerColor = TrineTeal,
          accentTint = Color(0xFFFFE7C2),
          testTag = "front_btn_your_vastu",
          onClick = onOpenVastu,
          modifier = Modifier
            .align(Alignment.BottomStart)
            .widthIn(min = 124.dp, max = 148.dp),
        )

        // Vertex 3 (Bottom-Right): Karma / Jaap
        TriangleCornerButton(
          icon = Icons.Default.SelfImprovement,
          titleEn = if (isJaapDeactivated) "Jaap (Off)" else "Karma (Jaap)",
          titleHi = if (isJaapDeactivated) "अवधि समाप्त" else "कर्म जाप",
          containerColor = if (isJaapDeactivated) Color(0xFF616161) else AmethystGlow,
          accentTint = Color(0xFFFCE4EC),
          testTag = "front_btn_burn_karmas_jaap",
          onClick = onOpenJaap,
          modifier = Modifier
            .align(Alignment.BottomEnd)
            .widthIn(min = 124.dp, max = 148.dp),
        )
      }

      Text(
        text = "Tap any corner of the triangle to begin · त्रिकोण का कोई भी कोना चुनें",
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
        color = StarlightMuted,
        textAlign = TextAlign.Center,
      )
    }
  }
}

@Composable
private fun TriangleCornerButton(
  icon: ImageVector,
  titleEn: String,
  titleHi: String,
  containerColor: Color,
  accentTint: Color,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Button(
    onClick = onClick,
    modifier = modifier
      .heightIn(min = 72.dp)
      .testTag(testTag),
    shape = RoundedCornerShape(18.dp),
    colors = ButtonDefaults.buttonColors(
      containerColor = containerColor,
      contentColor = Color(0xFFFFF8EE),
    ),
    border = BorderStroke(1.6.dp, Color(0xFFFFF8EE).copy(alpha = 0.85f)),
    elevation = ButtonDefaults.buttonElevation(defaultElevation = 5.dp, pressedElevation = 2.dp),
    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = titleEn,
        tint = accentTint,
        modifier = Modifier.size(22.dp),
      )
      Text(
        text = titleEn,
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
        color = Color(0xFFFFF8EE),
        textAlign = TextAlign.Center,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = titleHi,
        fontSize = 10.5.sp,
        fontWeight = FontWeight.SemiBold,
        color = accentTint,
        textAlign = TextAlign.Center,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun DiagramCalloutPill(
  label: String,
  dotColor: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(10.dp),
    color = Color(0xE021130C),
    border = BorderStroke(1.2.dp, dotColor),
    shadowElevation = 3.dp,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Box(
        modifier = Modifier
          .size(6.dp)
          .clip(CircleShape)
          .background(dotColor),
      )
      Text(
        text = label,
        color = Color(0xFFFFF8EE),
        fontSize = 9.5.sp,
        lineHeight = 11.sp,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        maxLines = 2,
      )
    }
  }
}

@Composable
private fun DiagramLegendChip(
  dotColor: Color,
  text: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(8.dp),
    color = Color(0x2EFFFFFF),
    border = BorderStroke(0.8.dp, dotColor.copy(alpha = 0.65f)),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Box(
        modifier = Modifier
          .size(8.dp)
          .clip(CircleShape)
          .background(dotColor),
      )
      Text(
        text = text,
        color = Color(0xFFFFF8EE),
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun SquareHomeTile(
  icon: ImageVector,
  titleEn: String,
  titleHi: String,
  subtitle: String,
  accentColor: Color,
  badgeBg: Color,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onClick,
    modifier = modifier
      .aspectRatio(1f)
      .testTag(testTag),
    shape = RoundedCornerShape(22.dp),
    color = Color.White,
    border = BorderStroke(1.6.dp, accentColor.copy(alpha = 0.45f)),
    shadowElevation = 3.dp,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(14.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = badgeBg,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.25f)),
        modifier = Modifier.size(56.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = icon,
            contentDescription = titleEn,
            tint = accentColor,
            modifier = Modifier.size(28.dp),
          )
        }
      }
      Spacer(modifier = Modifier.height(10.dp))
      Text(
        text = titleEn,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = StarlightIvory,
        textAlign = TextAlign.Center,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = titleHi,
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
        color = accentColor,
        textAlign = TextAlign.Center,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = subtitle,
        style = MaterialTheme.typography.labelSmall,
        color = StarlightMuted,
        textAlign = TextAlign.Center,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun GoodNewsFamilyOfferCard() {
  val thumbsUpPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_good_news_thumbsup) else null

  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("home_good_news_offer_card"),
    shape = RoundedCornerShape(22.dp),
    color = Color(0xFF191D6B),
    border = BorderStroke(2.dp, Color(0xFFFFD54F)),
    shadowElevation = 6.dp,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .background(
          Brush.linearGradient(
            colors = listOf(
              Color(0xFF171A6E),
              Color(0xFF1A237E),
              Color(0xFF3E1870),
            ),
          ),
        )
        .padding(horizontal = 14.dp, vertical = 14.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // Celebratory top pill badge
      Surface(
        shape = RoundedCornerShape(50),
        color = Color(0xFFFFD54F),
        border = BorderStroke(1.2.dp, Color.White),
      ) {
        Text(
          text = "★ GOOD NEWS · खुशखबरी ★",
          style = MaterialTheme.typography.labelLarge.copy(
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.8.sp,
          ),
          color = Color(0xFF2B1810),
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
        )
      }

      // Main visual row with smiling thumbs-up cartoon face (no circle border, no 2nd pic)
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        AsyncImage(
          model = R.drawable.img_good_news_thumbsup,
          contentDescription = "Smiling cartoon face raising thumb up",
          placeholder = thumbsUpPreview,
          error = thumbsUpPreview,
          contentScale = ContentScale.Fit,
          modifier = Modifier
            .size(86.dp)
            .testTag("good_news_thumbsup_image"),
        )

        Column(
          modifier = Modifier.weight(1f),
          horizontalAlignment = Alignment.Start,
          verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
          Text(
            text = "50% DISCOUNT",
            style = MaterialTheme.typography.titleLarge.copy(
              fontWeight = FontWeight.ExtraBold,
              fontSize = 23.sp,
            ),
            color = Color(0xFFFFD54F),
          )
          Text(
            text = "+ A Surprise Is Waiting For You!",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = Color(0xFF69F0AE),
          )
        }
      }

      // Bilingual offer description (last line highlight boxes removed as requested)
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.Black.copy(alpha = 0.28f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
          Text(
            text = "If you go for a 3 Months or above Family Package, you will get 50% discount plus a surprise is waiting for you!",
            style = MaterialTheme.typography.bodyMedium.copy(
              fontWeight = FontWeight.Bold,
              lineHeight = 19.sp,
            ),
            color = Color.White,
            textAlign = TextAlign.Center,
          )
          Text(
            text = "यदि आप 3 महीने या उससे अधिक का फैमिली पैकेज लेते हैं, तो आपको 50% की छूट के साथ एक खास सरप्राइज़ भी मिलेगा!",
            style = MaterialTheme.typography.bodySmall.copy(
              fontWeight = FontWeight.SemiBold,
              lineHeight = 18.sp,
            ),
            color = Color(0xFFFFF8E1),
            textAlign = TextAlign.Center,
          )
        }
      }
    }
  }
}


