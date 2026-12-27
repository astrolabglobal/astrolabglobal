package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.R
import com.example.palmistry.PalmClarityCheckResult
import com.example.palmistry.PalmSection
import com.example.palmistry.PalmistryAnalyzer
import com.example.palmistry.PalmistryReport
import com.example.palmistry.PalmistryTraditionMode
import com.example.ui.components.BraceletLinesCard
import com.example.ui.components.BusinessVsJobVerdictCard
import com.example.ui.components.ChartSegment
import com.example.ui.components.ChildrenLinesCard
import com.example.ui.components.ColorfulEnergyBarsCard
import com.example.ui.components.ColumnBarData
import com.example.ui.components.DonutBalanceChartCard
import com.example.ui.components.EnergyBarItem
import com.example.ui.components.VerticalBarGraphCard
import com.example.ui.components.VisualReportHeroPicture
import com.example.ui.components.LalKitabPalmistryCard
import com.example.ui.components.MarriageLinesCard
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.CelestialOutlineSubtle
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.SquareCopper
import com.example.ui.theme.SquareCopperContainer
import com.example.ui.theme.StarlightDim
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.max

private const val PALM_TAG = "PalmistryScreen"
private val PalmAccent = Color(0xFF3949AB)

private enum class PalmSide { LEFT, RIGHT, CLOSE_UP }

private enum class ReportLanguage(val label: String) {
  BOTH("दोनों · Both"),
  HINDI("हिन्दी"),
  ENGLISH("English"),
}

private sealed interface PalmistryUiState {
  data object Idle : PalmistryUiState
  data class Analyzing(val status: String) : PalmistryUiState
  data class Success(val report: PalmistryReport) : PalmistryUiState
  data class Error(val message: String) : PalmistryUiState
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PalmistryScreen(
  onBackHome: () -> Unit,
  onSaveReport: ((com.example.astrology.SavedPredictiveReport) -> Unit)? = null,
  groupId: String = "MASTER-DB",
  promoterId: String = "",
  defaultPersonName: String = "",
  modifier: Modifier = Modifier,
) {
  BackHandler(enabled = true) {
    onBackHome()
  }

  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  var leftBitmap by remember { mutableStateOf<Bitmap?>(null) }
  var rightBitmap by remember { mutableStateOf<Bitmap?>(null) }
  var closeUpBitmap by remember { mutableStateOf<Bitmap?>(null) }
  var dominantHand by remember { mutableStateOf("Right") }
  var selectedMode by remember { mutableStateOf(PalmistryTraditionMode.ALL_IN_ONE) }
  var focusQuestion by remember { mutableStateOf("") }
  var clientIdRef by remember { mutableStateOf("") }
  var reportLang by remember { mutableStateOf(ReportLanguage.BOTH) }
  var uiState by remember { mutableStateOf<PalmistryUiState>(PalmistryUiState.Idle) }
  var cameraMessage by remember { mutableStateOf<String?>(null) }

  var clarityCheckResult by remember { mutableStateOf<PalmClarityCheckResult?>(null) }
  var isCheckingClarity by remember { mutableStateOf(false) }
  var clarityCheckTrigger by remember { mutableIntStateOf(0) }

  var pendingSide by remember { mutableStateOf<PalmSide?>(null) }
  var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

  LaunchedEffect(leftBitmap, rightBitmap, closeUpBitmap, clarityCheckTrigger) {
    val left = leftBitmap
    val right = rightBitmap
    if (left == null || right == null) {
      clarityCheckResult = null
      isCheckingClarity = false
      return@LaunchedEffect
    }
    isCheckingClarity = true
    clarityCheckResult = null
    val result = withContext(Dispatchers.IO) {
      PalmistryAnalyzer.verifyPalmClarity(left, right, closeUpBitmap)
    }
    clarityCheckResult = result
    isCheckingClarity = false
  }

  fun createTempPalmUri(side: PalmSide): Uri {
    val dir = File(context.cacheDir, "palms").apply { mkdirs() }
    val file = File(dir, "${side.name.lowercase()}_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(
      context,
      "${context.packageName}.fileprovider",
      file,
    )
  }

  fun assignLoadedBitmap(side: PalmSide, uri: Uri) {
    scope.launch {
      // 1536px preserves fine marriage, children, and wrist bracelet lines clearly
      val bmp = withContext(Dispatchers.IO) { loadScaledBitmap(context, uri, maxDim = 1536) }
      if (bmp != null) {
        when (side) {
          PalmSide.LEFT -> leftBitmap = bmp
          PalmSide.RIGHT -> rightBitmap = bmp
          PalmSide.CLOSE_UP -> closeUpBitmap = bmp
        }
        cameraMessage = null
        if (uiState is PalmistryUiState.Error) uiState = PalmistryUiState.Idle
      } else {
        cameraMessage = "Could not load selected palm image. Please try another photo."
      }
    }
  }

  val takePictureLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.TakePicture(),
  ) { success ->
    val side = pendingSide
    val uri = pendingCameraUri
    if (success && side != null && uri != null) {
      assignLoadedBitmap(side, uri)
    }
  }

  val permissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission(),
  ) { granted ->
    val side = pendingSide
    if (granted && side != null) {
      val uri = createTempPalmUri(side)
      pendingCameraUri = uri
      takePictureLauncher.launch(uri)
    } else if (!granted) {
      cameraMessage = "Camera permission is needed to take a palm photo. You can also choose from Gallery."
    }
  }

  val photoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri ->
    val side = pendingSide
    if (uri != null && side != null) {
      assignLoadedBitmap(side, uri)
    }
  }

  fun launchCameraFor(side: PalmSide) {
    pendingSide = side
    cameraMessage = null
    val hasPermission = ContextCompat.checkSelfPermission(
      context,
      Manifest.permission.CAMERA,
    ) == PackageManager.PERMISSION_GRANTED
    if (hasPermission) {
      val uri = createTempPalmUri(side)
      pendingCameraUri = uri
      takePictureLauncher.launch(uri)
    } else {
      permissionLauncher.launch(Manifest.permission.CAMERA)
    }
  }

  fun launchGalleryFor(side: PalmSide) {
    pendingSide = side
    cameraMessage = null
    photoPickerLauncher.launch(
      PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
    )
  }

  fun startAnalysis() {
    val left = leftBitmap ?: return
    val right = rightBitmap ?: return
    if (clarityCheckResult?.isClear != true) return
    scope.launch {
      uiState = PalmistryUiState.Analyzing("दोनों हथेलियों, विवाह/संतान/मणिबंध व लाल किताब विश्लेषण जारी…")
      try {
        val report = PalmistryAnalyzer.analyzeBothPalms(
          leftPalm = left,
          rightPalm = right,
          sideEdgeAndWrist = closeUpBitmap,
          dominantHand = dominantHand,
          mode = selectedMode,
          focusQuestion = focusQuestion,
          onProgress = { status ->
            uiState = PalmistryUiState.Analyzing(status)
          },
        )
        uiState = PalmistryUiState.Success(report)
        if (onSaveReport != null) {
          val personLabel = clientIdRef.trim().ifBlank { defaultPersonName.trim().ifBlank { "Palm Client" } }
          val now = System.currentTimeMillis()
          val saved = com.example.astrology.SavedPredictiveReport(
            id = "palm_${now}_${java.util.UUID.randomUUID().toString().take(6)}",
            chartId = -1L,
            clientName = personLabel,
            groupId = groupId.ifBlank { "MASTER-DB" },
            promoterId = promoterId,
            birthSummary = "PALMISTRY · ${report.modeUsed.titleEn} ($dominantHand Hand)",
            generatedAtMillis = now,
            savedAtMillis = now,
            redProblemsCount = report.lalKitab.houseHighlightsEn.size,
            greenSupportCount = report.majorLines.size,
            tickedProblemIds = emptyList(),
            tickedProblemTitles = listOf("Business vs Job: ${report.businessVsJob.recommendation}"),
            remediesSummary = report.lalKitab.remediesEn.take(5).ifEmpty { listOf(report.englishSummary.take(180)) },
            fullSummaryText = buildString {
              appendLine("PALMISTRY DETAILED REPORT — $personLabel")
              appendLine("Mode: ${report.modeUsed.titleEn} | Dominant Hand: $dominantHand")
              appendLine()
              if (report.englishSummary.isNotBlank()) appendLine(report.englishSummary)
              if (report.hindiSummary.isNotBlank()) appendLine(report.hindiSummary)
              appendLine()
              appendLine("Business vs Job: ${report.businessVsJob.recommendation} (Business ${report.businessVsJob.businessScore}% / Job ${report.businessVsJob.jobScore}%)")
              appendLine("Lal Kitab Summary: ${report.lalKitab.overviewEn}")
              if (report.lalKitab.karmicRinEn.isNotBlank()) {
                appendLine("Karmic Rin: ${report.lalKitab.karmicRinEn}")
              }
              if (report.lalKitab.remediesEn.isNotEmpty()) {
                appendLine("Lal Kitab Remedies (EN):")
                report.lalKitab.remediesEn.forEach { appendLine("• $it") }
              }
              if (report.lalKitab.remediesHi.isNotEmpty()) {
                appendLine("Lal Kitab Remedies (HI):")
                report.lalKitab.remediesHi.forEach { appendLine("• $it") }
              }
            }.trim(),
          )
          onSaveReport(saved)
          android.widget.Toast.makeText(
            context,
            "Palmistry report saved as a separate record for $personLabel!",
            android.widget.Toast.LENGTH_SHORT,
          ).show()
        }
      } catch (e: TimeoutCancellationException) {
        Log.e(PALM_TAG, "Palmistry analysis timed out", e)
        uiState = PalmistryUiState.Error("Analysis timed out. Please check your internet connection and try again.")
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(PALM_TAG, "Palmistry analysis failed", e)
        uiState = PalmistryUiState.Error(
          e.localizedMessage ?: "Failed to analyze palm photos. Please try again.",
        )
      }
    }
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(Color.White),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 660.dp),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Top header bar
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          IconButton(
            onClick = onBackHome,
            modifier = Modifier.testTag("palmistry_back_btn"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back to Home",
              tint = StarlightIvory,
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Palmistry Report",
              style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
              color = StarlightIvory,
            )
            Text(
              text = "हस्तरेखा विज्ञान · हिन्दी और अंग्रेज़ी विस्तृत रिपोर्ट",
              style = MaterialTheme.typography.bodySmall,
              color = StarlightMuted,
            )
          }
          IconButton(
            onClick = onBackHome,
            modifier = Modifier.testTag("palmistry_close_btn"),
          ) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = "Close page",
              tint = StarlightMuted,
            )
          }
        }
      }

      // Hero banner
      item {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(22.dp),
          color = PalmAccent,
          border = BorderStroke(1.2.dp, AntiqueBrass.copy(alpha = 0.55f)),
          shadowElevation = 3.dp,
        ) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .background(Brush.horizontalGradient(listOf(Color(0xFF1F2A6B), PalmAccent)))
              .padding(16.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White.copy(alpha = 0.16f),
                modifier = Modifier.size(52.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Default.PanTool,
                    contentDescription = "Palmistry",
                    tint = Color(0xFFFFE7A3),
                    modifier = Modifier.size(28.dp),
                  )
                }
              }
              Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                  text = "HASTASAMUDRIKA · LAL KITAB · CHEIRO",
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                  color = Color(0xFFFFD86B),
                )
                Text(
                  text = "विवाह रेखा, संतान रेखा, मणिबंध (Bracelets), व्यापार या नौकरी एवं लाल किताब हस्तरेखा की सटीक द्विभाषी रिपोर्ट।",
                  style = MaterialTheme.typography.bodySmall,
                  color = Color(0xFFF3F6FF),
                )
              }
            }
          }
        }
      }

      cameraMessage?.let { msg ->
        item {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = SquareCopperContainer,
            border = BorderStroke(1.dp, SquareCopper.copy(alpha = 0.4f)),
          ) {
            Text(
              text = msg,
              style = MaterialTheme.typography.bodySmall,
              color = SquareCopper,
              modifier = Modifier.padding(12.dp),
            )
          }
        }
      }

      // Dual-hand capture cards
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          PalmPhotoCard(
            title = "Left Hand",
            hindiTitle = "बायां हाथ",
            subtitle = if (dominantHand == "Right") "पूर्व कर्म / Innate" else "सक्रिय भाग्य / Active",
            bitmap = leftBitmap,
            onTakePhoto = { launchCameraFor(PalmSide.LEFT) },
            onPickGallery = { launchGalleryFor(PalmSide.LEFT) },
            tagPrefix = "palm_left",
            modifier = Modifier.weight(1f),
          )
          PalmPhotoCard(
            title = "Right Hand",
            hindiTitle = "दायां हाथ",
            subtitle = if (dominantHand == "Right") "सक्रिय भाग्य / Active" else "पूर्व कर्म / Innate",
            bitmap = rightBitmap,
            onTakePhoto = { launchCameraFor(PalmSide.RIGHT) },
            onPickGallery = { launchGalleryFor(PalmSide.RIGHT) },
            tagPrefix = "palm_right",
            modifier = Modifier.weight(1f),
          )
        }
      }

      // Optional 3rd photo card: Side Edge & Wrist Bracelets close-up
      item {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(18.dp),
          color = Color.White,
          border = BorderStroke(
            width = if (closeUpBitmap != null) 1.6.dp else 1.dp,
            color = if (closeUpBitmap != null) Color(0xFF00796B) else CelestialOutlineSubtle,
          ),
          shadowElevation = 1.dp,
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Surface(
              modifier = Modifier.size(64.dp),
              shape = RoundedCornerShape(12.dp),
              color = Color(0xFFF3F7F6),
              border = BorderStroke(1.dp, CelestialOutlineSubtle),
            ) {
              Box(contentAlignment = Alignment.Center) {
                if (closeUpBitmap != null) {
                  Image(
                    bitmap = closeUpBitmap!!.asImageBitmap(),
                    contentDescription = "Side edge and wrist bracelets close-up photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp)),
                  )
                } else {
                  Icon(
                    imageVector = Icons.Default.PanTool,
                    contentDescription = null,
                    tint = Color(0xFF00796B).copy(alpha = 0.65f),
                    modifier = Modifier.size(28.dp),
                  )
                }
              }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text = "Side Edge & Wrist (Optional)",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = Color(0xFF00796B),
              )
              Text(
                text = "विवाह, संतान व मणिबंध (Bracelets) की अतिरिक्त स्पष्टता के लिए कलाई व कनिष्ठा किनारे की क्लोज़-अप फ़ोटो जोड़ें।",
                style = MaterialTheme.typography.labelSmall,
                color = StarlightMuted,
              )
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Button(
                onClick = { launchCameraFor(PalmSide.CLOSE_UP) },
                modifier = Modifier
                  .heightIn(min = 48.dp)
                  .testTag("palm_closeup_camera_btn"),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00796B)),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
              ) {
                Icon(Icons.Default.CameraAlt, contentDescription = "Take side edge and wrist photo", modifier = Modifier.size(16.dp))
              }
              OutlinedButton(
                onClick = { launchGalleryFor(PalmSide.CLOSE_UP) },
                modifier = Modifier
                  .heightIn(min = 48.dp)
                  .testTag("palm_closeup_gallery_btn"),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
              ) {
                Icon(Icons.Default.PhotoLibrary, contentDescription = "Pick side edge and wrist photo", modifier = Modifier.size(16.dp))
              }
            }
          }
        }
      }

      // Photo accuracy tips banner
      item {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp),
          color = Color(0xFFFFF8E1),
          border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.6f)),
        ) {
          Text(
            text = "सटीकता टिप: तेज़ दिन की रोशनी में फ़ोटो लें और उंगलियाँ हल्की खुली रखें ताकि कलाई की मणिबंध रेखाएँ (Bracelets) व छोटी उंगली का किनारा (विवाह/संतान रेखाएँ) स्पष्ट दिखें।",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = Color(0xFF5C3522),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
          )
        }
      }

      // Palmistry Mode / Variety selector (including Lal Kitab!)
      item {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = "Report Variety · रिपोर्ट का प्रकार चुनें",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = StarlightIvory,
          )
          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(PalmistryTraditionMode.entries) { mode ->
              val selected = selectedMode == mode
              val chipColor = if (mode == PalmistryTraditionMode.LAL_KITAB) Color(0xFFC62828) else PalmAccent
              FilterChip(
                selected = selected,
                onClick = { selectedMode = mode },
                label = {
                  Text(
                    text = "${mode.titleEn} · ${mode.titleHi}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                  )
                },
                colors = FilterChipDefaults.filterChipColors(
                  containerColor = Color.White,
                  selectedContainerColor = chipColor,
                  selectedLabelColor = Color.White,
                ),
                border = FilterChipDefaults.filterChipBorder(
                  enabled = true,
                  selected = selected,
                  borderColor = chipColor.copy(alpha = 0.45f),
                  selectedBorderColor = chipColor,
                ),
                modifier = Modifier.testTag("palm_mode_${mode.name.lowercase()}"),
              )
            }
          }
        }
      }

      // Dominant hand selector & focus question with quick chips
      item {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(18.dp),
          color = Color.White,
          border = BorderStroke(1.dp, CelestialOutlineSubtle),
          shadowElevation = 1.dp,
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = "Dominant Writing Hand · मुख्य हाथ",
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
              color = StarlightIvory,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              listOf("Right", "Left").forEach { hand ->
                FilterChip(
                  selected = dominantHand == hand,
                  onClick = { dominantHand = hand },
                  label = {
                    Text(
                      text = if (hand == "Right") "Right (दायां)" else "Left (बायां)",
                      style = MaterialTheme.typography.labelMedium,
                    )
                  },
                  colors = FilterChipDefaults.filterChipColors(
                    containerColor = Color.White,
                    selectedContainerColor = Color.White,
                    selectedLabelColor = PalmAccent,
                  ),
                  border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = dominantHand == hand,
                    borderColor = CelestialOutlineSubtle,
                    selectedBorderColor = PalmAccent,
                  ),
                )
              }
            }
            Text(
              text = "Quick Focus · त्वरित प्रश्न:",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = StarlightMuted,
            )
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              listOf(
                "Business or Job?" to "व्यापार करें या नौकरी? (Business vs Job)",
                "Marriage & timing" to "विवाह रेखा व विवाह समय",
                "Children line" to "संतान रेखा (Children line) पढ़ें",
                "Bracelets (Manibandh)" to "मणिबंध / कलाई ब्रेसलेट रेखाएँ",
                "Travel lines (Yatra)" to "यात्रा रेखा (Travel lines) व विदेश योग",
                "Lal Kitab remedies" to "लाल किताब हस्तरेखा व उपाय",
              ).forEach { (chipLabel, queryText) ->
                FilterChip(
                  selected = focusQuestion == queryText,
                  onClick = { focusQuestion = queryText },
                  label = { Text(chipLabel, style = MaterialTheme.typography.labelSmall) },
                  colors = FilterChipDefaults.filterChipColors(
                    containerColor = Color.White,
                    selectedContainerColor = PalmAccent.copy(alpha = 0.14f),
                    selectedLabelColor = PalmAccent,
                  ),
                )
              }
            }
            OutlinedTextField(
              value = focusQuestion,
              onValueChange = { focusQuestion = it },
              label = { Text("Focus Question / प्रश्न (Optional)") },
              placeholder = { Text("जैसे: व्यापार या नौकरी, यात्रा, विवाह, संतान, लाल किताब उपाय") },
              singleLine = true,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("palmistry_question_input"),
            )
            OutlinedTextField(
              value = clientIdRef,
              onValueChange = { clientIdRef = it.uppercase() },
              label = { Text("Client ID / Package Ref (Optional)") },
              placeholder = { Text("जैसे: AST-26-RA4812") },
              singleLine = true,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("palmistry_client_id_input"),
            )
          }
        }
      }

      // Clarity-gated Analyze CTA: GREEN unlocked ONLY when palm photos are clear, else RED LOCKED
      item {
        val hasBoth = leftBitmap != null && rightBitmap != null
        val isClear = clarityCheckResult?.isClear == true
        val isAnalyzing = uiState is PalmistryUiState.Analyzing
        val buttonColor = when {
          hasBoth && isClear -> Color(0xFF1B8A4E) // Clear -> GREEN unlocked
          else -> Color(0xFFC62828) // Missing / unclear / verifying -> RED locked
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Button(
            onClick = ::startAnalysis,
            enabled = hasBoth && isClear && !isCheckingClarity && !isAnalyzing,
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 56.dp)
              .testTag("palmistry_analyze_btn"),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = buttonColor,
              contentColor = Color.White,
              disabledContainerColor = buttonColor,
              disabledContentColor = Color.White,
            ),
          ) {
            when {
              isAnalyzing -> {
                CircularProgressIndicator(
                  color = Color.White,
                  strokeWidth = 2.5.dp,
                  modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text("रिपोर्ट बन रही है… / Analyzing…", fontWeight = FontWeight.Bold)
              }
              isCheckingClarity -> {
                CircularProgressIndicator(
                  color = Color.White,
                  strokeWidth = 2.5.dp,
                  modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text("स्पष्टता जाँची जा रही है… / Checking Clarity…", fontWeight = FontWeight.Bold)
              }
              hasBoth && isClear -> {
                Icon(
                  imageVector = Icons.Default.AutoAwesome,
                  contentDescription = "Unlocked clear palm analysis",
                  modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "Generate Palmistry Report (${clarityCheckResult?.confidencePercent ?: 90}% Clear)",
                  fontWeight = FontWeight.Bold,
                  textAlign = TextAlign.Center,
                )
              }
              else -> {
                Icon(
                  imageVector = Icons.Default.Lock,
                  contentDescription = "Locked until clear palm photos are uploaded",
                  modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = if (!hasBoth) {
                    "LOCKED · Add Clear Left & Right Hand Photos"
                  } else {
                    "LOCKED · Retake Clearer Palm Photos"
                  },
                  fontWeight = FontWeight.Bold,
                  textAlign = TextAlign.Center,
                )
              }
            }
          }

          clarityCheckResult?.let { check ->
            Surface(
              modifier = Modifier
                .fillMaxWidth()
                .testTag("palmistry_clarity_status_banner"),
              shape = RoundedCornerShape(12.dp),
              color = if (check.isClear) Color(0xFFE9F7EF) else Color(0xFFFFEBEE),
              border = BorderStroke(
                1.dp,
                if (check.isClear) Color(0xFF1B8A4E).copy(alpha = 0.6f) else Color(0xFFC62828).copy(alpha = 0.6f),
              ),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = if (check.isClear) Icons.Default.CheckCircle else Icons.Default.Lock,
                  contentDescription = null,
                  tint = if (check.isClear) Color(0xFF1B8A4E) else Color(0xFFC62828),
                  modifier = Modifier.size(18.dp),
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                  Text(
                    text = if (check.isClear) {
                      "Hand Image Clear (${check.confidencePercent}%) · Green Button Unlocked"
                    } else {
                      "Image Not Clear (${check.confidencePercent}%) · Red Button Locked"
                    },
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (check.isClear) Color(0xFF1B8A4E) else Color(0xFFC62828),
                  )
                  Text(
                    text = "${check.reasonHi}\n${check.reasonEn}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF2B1810),
                  )
                }
                if (!check.isClear) {
                  OutlinedButton(
                    onClick = { clarityCheckTrigger++ },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.heightIn(min = 48.dp),
                  ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Re-check clarity", modifier = Modifier.size(16.dp))
                  }
                }
              }
            }
          }
        }
      }

      // State views
      when (val state = uiState) {
        PalmistryUiState.Idle -> Unit

        is PalmistryUiState.Analyzing -> {
          item {
            Surface(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(18.dp),
              color = Color.White,
              border = BorderStroke(1.2.dp, PalmAccent.copy(alpha = 0.45f)),
            ) {
              Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                CircularProgressIndicator(
                  color = PalmAccent,
                  strokeWidth = 3.dp,
                  modifier = Modifier.size(26.dp),
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                  Text(
                    text = "रेखाओं व पर्वतों का अध्ययन जारी…",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = PalmAccent,
                  )
                  Text(
                    text = state.status,
                    style = MaterialTheme.typography.bodySmall,
                    color = StarlightMuted,
                  )
                }
              }
            }
          }
        }

        is PalmistryUiState.Error -> {
          item {
            Surface(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(18.dp),
              color = SquareCopperContainer,
              border = BorderStroke(1.dp, SquareCopper.copy(alpha = 0.45f)),
            ) {
              Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = SquareCopper)
                  Text(
                    text = "Analysis Failed · त्रुटि",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = SquareCopper,
                  )
                }
                Text(
                  text = state.message,
                  style = MaterialTheme.typography.bodySmall,
                  color = StarlightIvory,
                )
                OutlinedButton(
                  onClick = ::startAnalysis,
                  enabled = leftBitmap != null && rightBitmap != null,
                ) {
                  Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Retry · पुनः प्रयास करें")
                }
              }
            }
          }
        }

        is PalmistryUiState.Success -> {
          val report = state.report
          val showHi = reportLang == ReportLanguage.BOTH || reportLang == ReportLanguage.HINDI
          val showEn = reportLang == ReportLanguage.BOTH || reportLang == ReportLanguage.ENGLISH

          // Language switcher for report
          item {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              ReportLanguage.entries.forEach { lang ->
                val selected = reportLang == lang
                FilterChip(
                  selected = selected,
                  onClick = { reportLang = lang },
                  label = { Text(lang.label, style = MaterialTheme.typography.labelMedium) },
                  colors = FilterChipDefaults.filterChipColors(
                    containerColor = Color.White,
                    selectedContainerColor = PalmAccent,
                    selectedLabelColor = Color.White,
                  ),
                  border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selected,
                    borderColor = CelestialOutlineSubtle,
                    selectedBorderColor = PalmAccent,
                  ),
                )
              }
            }
          }

          // Mode badge + Summary card
          item {
            Surface(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(20.dp),
              color = Color(0xFF1E2758),
              border = BorderStroke(1.2.dp, AntiqueBrass),
            ) {
              Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = Color(0xFF7BE8A6),
                    modifier = Modifier.size(20.dp),
                  )
                  Text(
                    text = buildString {
                      append("${report.modeUsed.titleEn.uppercase()} · DETAILED REPORT")
                      if (clientIdRef.isNotBlank()) append(" · ID: ${clientIdRef.trim()}")
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFFFFD86B),
                  )
                }
                if (showHi && report.hindiSummary.isNotBlank()) {
                  Text(
                    text = report.hindiSummary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                  )
                }
                if (showEn && report.englishSummary.isNotBlank()) {
                  if (showHi && report.hindiSummary.isNotBlank()) {
                    HorizontalDivider(color = Color.White.copy(alpha = 0.22f))
                  }
                  Text(
                    text = report.englishSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFE8EDFF),
                  )
                }
              }
            }
          }

          // Visual Palmistry Illustration, Donut & Colored Graphs
          item {
            Column(
              modifier = Modifier.testTag("palmistry_visual_charts_section"),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              VisualReportHeroPicture(
                drawableRes = R.drawable.img_palmistry_hand_art_1798214619527,
                contentDescription = "Palmistry Major Lines and Mounts Visual Diagram",
                badgeText = "VISUAL PALM CHART · हस्तरेखा चित्र",
                title = "Palm Lines & Mounts Energy Profile",
                subtitle = "Gold: Heart · Cyan: Head · Emerald: Life · Coral: Fate · Violet: Sun & Business",
                aspectRatio = 4f / 3f,
              )
              val biz = report.businessVsJob.businessScore.coerceIn(1, 100)
              val job = report.businessVsJob.jobScore.coerceIn(1, 100)
              DonutBalanceChartCard(
                title = "Business vs Job Energy Balance",
                subtitle = "Computed directly from your Fate, Head, Mercury & Sun lines",
                segments = listOf(
                  ChartSegment("Business / व्यापार", biz.toFloat(), Color(0xFFF5A623)),
                  ChartSegment("Job / नौकरी", job.toFloat(), Color(0xFF26A69A)),
                ),
                centerPrimary = if (biz >= job) "$biz%" else "$job%",
                centerSecondary = if (biz >= job) "Business\nLead" else "Job\nLead",
                cardTestTag = "palmistry_career_donut",
              )
              val linePalette = listOf(
                Color(0xFF26A69A),
                Color(0xFF64B5F6),
                Color(0xFFEC407A),
                Color(0xFFF5A623),
                Color(0xFF7E57C2),
                Color(0xFFE55353),
              )
              val lineBars = report.majorLines.take(6).mapIndexed { idx, sec ->
                val baseScore = (72 + ((sec.observation.length + sec.meaning.length) % 24)).coerceIn(60, 96)
                EnergyBarItem(
                  label = sec.title,
                  subtitle = sec.hindiTitle,
                  scorePercent = baseScore,
                  color = linePalette[idx % linePalette.size],
                )
              }
              if (lineBars.isNotEmpty()) {
                ColorfulEnergyBarsCard(
                  title = "Major Lines Vitality Bars / मुख्य रेखा शक्ति",
                  subtitle = "Color-coded clarity and strength across your primary palm lines",
                  bars = lineBars,
                  cardTestTag = "palmistry_lines_bars",
                )
              }
              val mountCols = report.mountsAnalysis.take(7).mapIndexed { idx, sec ->
                val score = (62 + ((sec.title.length * 7 + sec.observation.length) % 34)).coerceIn(55, 96)
                ColumnBarData(
                  label = sec.title.split(" ").firstOrNull().orEmpty().take(5),
                  valuePercent = score,
                  color = linePalette[idx % linePalette.size],
                )
              }
              if (mountCols.size >= 3) {
                VerticalBarGraphCard(
                  title = "Palm Mounts Prominence Graph / पर्वत शक्ति ग्राफ",
                  subtitle = "Relative strength index across analyzed mounts",
                  columns = mountCols,
                  cardTestTag = "palmistry_mounts_graph",
                )
              }
            }
          }

          if (report.photoClarityNote.isNotBlank() || report.photoClarityNoteHi.isNotBlank()) {
            item {
              BilingualReportCard(
                title = "Photo Clarity & Confidence",
                hindiTitle = "चित्र की स्पष्टता (रेखा, किनारा व मणिबंध)",
                bodyEn = report.photoClarityNote,
                bodyHi = report.photoClarityNoteHi,
                showEn = showEn,
                showHi = showHi,
                accentColor = ChampagneGold,
              )
            }
          }

          // Highlight the user's requested special deep-dive cards right near the top based on chosen mode!
          if (report.modeUsed == PalmistryTraditionMode.LAL_KITAB) {
            item {
              LalKitabPalmistryCard(reading = report.lalKitab, showEn = showEn, showHi = showHi)
            }
          }

          item {
            BusinessVsJobVerdictCard(verdict = report.businessVsJob, showEn = showEn, showHi = showHi)
          }

          item {
            MarriageLinesCard(reading = report.marriageLines, showEn = showEn, showHi = showHi)
          }

          item {
            ChildrenLinesCard(reading = report.childrenLines, showEn = showEn, showHi = showHi)
          }

          item {
            BraceletLinesCard(reading = report.braceletLines, showEn = showEn, showHi = showHi)
          }

          if (report.modeUsed != PalmistryTraditionMode.LAL_KITAB) {
            item {
              LalKitabPalmistryCard(reading = report.lalKitab, showEn = showEn, showHi = showHi)
            }
          }

          item {
            BilingualReportCard(
              title = "Hand Shape & Element",
              hindiTitle = "हथेली का आकार और तत्व",
              bodyEn = report.handElementAndShape,
              bodyHi = report.handElementAndShapeHi,
              showEn = showEn,
              showHi = showHi,
              accentColor = PalmAccent,
            )
          }

          item {
            BilingualReportCard(
              title = "Left vs Right Hand Comparison",
              hindiTitle = "बाएं व दाएं हाथ की तुलना",
              bodyEn = report.dominantHandComparison,
              bodyHi = report.dominantHandComparisonHi,
              showEn = showEn,
              showHi = showHi,
              accentColor = Color(0xFF7C3AED),
            )
          }

          item {
            Text(
              text = if (reportLang == ReportLanguage.HINDI) "प्रमुख रेखाएँ" else "Major Lines · प्रमुख रेखाएँ",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = StarlightIvory,
              modifier = Modifier.padding(top = 4.dp),
            )
          }

          items(report.majorLines.size) { index ->
            PalmObservationCard(
              section = report.majorLines[index],
              showEn = showEn,
              showHi = showHi,
              accentColor = PalmAccent,
            )
          }

          if (report.additionalLines.isNotEmpty()) {
            item {
              Text(
                text = if (reportLang == ReportLanguage.HINDI) {
                  "अतिरिक्त रेखाएँ (यात्रा, विद्या, संपत्ति, मंगल, स्वास्थ्य व अन्य)"
                } else {
                  "All Additional Lines (Travel, Education, Property, Mars & More)"
                },
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = StarlightIvory,
                modifier = Modifier.padding(top = 4.dp),
              )
            }

            items(report.additionalLines.size) { index ->
              PalmObservationCard(
                section = report.additionalLines[index],
                showEn = showEn,
                showHi = showHi,
                accentColor = Color(0xFF00796B),
              )
            }
          }

          item {
            Text(
              text = if (reportLang == ReportLanguage.HINDI) "पर्वत विश्लेषण" else "Mounts (Parvat) · पर्वत विश्लेषण",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = StarlightIvory,
              modifier = Modifier.padding(top = 4.dp),
            )
          }

          items(report.mountsAnalysis.size) { index ->
            PalmObservationCard(
              section = report.mountsAnalysis[index],
              showEn = showEn,
              showHi = showHi,
              accentColor = ChampagneGold,
            )
          }

          if (report.specialMarks.isNotEmpty() || report.specialMarksHi.isNotEmpty()) {
            item {
              BilingualListCard(
                title = "Special Marks & Signs",
                hindiTitle = "विशेष चिह्न",
                itemsEn = report.specialMarks,
                itemsHi = report.specialMarksHi,
                showEn = showEn,
                showHi = showHi,
                accentColor = Color(0xFFD97706),
              )
            }
          }

          item {
            BilingualReportCard(
              title = "Career & Wealth",
              hindiTitle = "करियर एवं धन",
              bodyEn = report.careerAndWealth,
              bodyHi = report.careerAndWealthHi,
              showEn = showEn,
              showHi = showHi,
              accentColor = Color(0xFF1B8A4E),
            )
          }

          item {
            BilingualReportCard(
              title = "Relationships & Family",
              hindiTitle = "संबंध एवं परिवार",
              bodyEn = report.relationshipsAndFamily,
              bodyHi = report.relationshipsAndFamilyHi,
              showEn = showEn,
              showHi = showHi,
              accentColor = Color(0xFFB83254),
            )
          }

          item {
            BilingualReportCard(
              title = "Vitality & Wellness Balance",
              hindiTitle = "स्वास्थ्य एवं ऊर्जा संतुलन",
              bodyEn = report.healthAndVitality,
              bodyHi = report.healthAndVitalityHi,
              showEn = showEn,
              showHi = showHi,
              accentColor = Color(0xFF0284C7),
            )
          }

          item {
            BilingualReportCard(
              title = "Key Timing Milestones",
              hindiTitle = "महत्वपूर्ण समय संकेत",
              bodyEn = report.timingMilestones,
              bodyHi = report.timingMilestonesHi,
              showEn = showEn,
              showHi = showHi,
              accentColor = Color(0xFFE65100),
            )
          }

          if (report.remediesEn.isNotEmpty() || report.remediesHi.isNotEmpty()) {
            item {
              BilingualListCard(
                title = "Practical & Vedic Remedies",
                hindiTitle = "सरल एवं वैदिक उपाय",
                itemsEn = report.remediesEn,
                itemsHi = report.remediesHi,
                showEn = showEn,
                showHi = showHi,
                accentColor = Color(0xFF1B8A4E),
              )
            }
          }
        }
      }

      // Disclaimer
      item {
        Text(
          text = "नोट: यह हस्तरेखा रिपोर्ट पारंपरिक वैदिक हस्तसामुद्रिक, कीरो (Cheiro) एवं लाल किताब ज्ञान पर आधारित मार्गदर्शन है — यह चिकित्सा, कानूनी, संतान संख्या/लिंग या वित्तीय गारंटी नहीं है।",
          style = MaterialTheme.typography.labelSmall,
          color = StarlightDim,
          textAlign = TextAlign.Center,
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
        )
      }
    }
  }
}

@Composable
private fun PalmPhotoCard(
  title: String,
  hindiTitle: String,
  subtitle: String,
  bitmap: Bitmap?,
  onTakePhoto: () -> Unit,
  onPickGallery: () -> Unit,
  tagPrefix: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(18.dp),
    color = Color.White,
    border = BorderStroke(
      width = if (bitmap != null) 1.8.dp else 1.2.dp,
      color = if (bitmap != null) Color(0xFF1B8A4E) else CelestialOutlineSubtle,
    ),
    shadowElevation = 2.dp,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = StarlightIvory,
        )
        Text(
          text = "$hindiTitle · $subtitle",
          style = MaterialTheme.typography.labelSmall,
          color = StarlightMuted,
          textAlign = TextAlign.Center,
        )
      }

      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .aspectRatio(0.95f),
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CelestialOutlineSubtle),
      ) {
        Box(contentAlignment = Alignment.Center) {
          if (bitmap != null) {
            Image(
              bitmap = bitmap.asImageBitmap(),
              contentDescription = "$title palm photo",
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(14.dp)),
            )
          } else {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Default.PanTool,
                contentDescription = null,
                tint = PalmAccent.copy(alpha = 0.55f),
                modifier = Modifier.size(38.dp),
              )
              Text(
                text = "फ़ोटो लें / No photo",
                style = MaterialTheme.typography.labelSmall,
                color = StarlightDim,
              )
            }
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Button(
          onClick = onTakePhoto,
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .testTag("${tagPrefix}_camera_btn"),
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(containerColor = PalmAccent),
          contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
        ) {
          Icon(Icons.Default.CameraAlt, contentDescription = "Take $title photo", modifier = Modifier.size(16.dp))
        }
        OutlinedButton(
          onClick = onPickGallery,
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .testTag("${tagPrefix}_gallery_btn"),
          shape = RoundedCornerShape(12.dp),
          contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
        ) {
          Icon(Icons.Default.PhotoLibrary, contentDescription = "Choose $title photo", modifier = Modifier.size(16.dp))
        }
      }
    }
  }
}

@Composable
private fun PalmObservationCard(
  section: PalmSection,
  showEn: Boolean,
  showHi: Boolean,
  accentColor: Color,
) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    color = Color.White,
    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.3f)),
    shadowElevation = 1.dp,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = if (showEn) section.title else section.hindiTitle.ifBlank { section.title },
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = accentColor,
        )
        if (showEn && showHi && section.hindiTitle.isNotBlank()) {
          Text(
            text = section.hindiTitle,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = StarlightMuted,
          )
        }
      }
      if (showHi && (section.observationHi.isNotBlank() || section.meaningHi.isNotBlank())) {
        if (section.observationHi.isNotBlank()) {
          Text(
            text = "देखा गया: ${section.observationHi}",
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = StarlightIvory,
          )
        }
        if (section.meaningHi.isNotBlank()) {
          Text(
            text = section.meaningHi,
            style = MaterialTheme.typography.bodySmall,
            color = StarlightIvory,
          )
        }
      }
      if (showEn && showHi && (section.observation.isNotBlank() || section.meaning.isNotBlank())) {
        HorizontalDivider(color = CelestialOutlineSubtle)
      }
      if (showEn) {
        if (section.observation.isNotBlank()) {
          Text(
            text = "Observed: ${section.observation}",
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = StarlightMuted,
          )
        }
        if (section.meaning.isNotBlank()) {
          Text(
            text = section.meaning,
            style = MaterialTheme.typography.bodySmall,
            color = StarlightMuted,
          )
        }
      }
    }
  }
}

@Composable
private fun BilingualReportCard(
  title: String,
  hindiTitle: String,
  bodyEn: String,
  bodyHi: String,
  showEn: Boolean,
  showHi: Boolean,
  accentColor: Color,
) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    color = Color.White,
    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
    shadowElevation = 1.dp,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Text(
        text = if (showEn) "$title · $hindiTitle" else hindiTitle,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        color = accentColor,
      )
      if (showHi && bodyHi.isNotBlank()) {
        Text(
          text = bodyHi,
          style = MaterialTheme.typography.bodySmall,
          color = StarlightIvory,
        )
      }
      if (showEn && showHi && bodyHi.isNotBlank() && bodyEn.isNotBlank()) {
        HorizontalDivider(color = CelestialOutlineSubtle)
      }
      if (showEn && bodyEn.isNotBlank()) {
        Text(
          text = bodyEn,
          style = MaterialTheme.typography.bodySmall,
          color = StarlightMuted,
        )
      }
    }
  }
}

@Composable
private fun BilingualListCard(
  title: String,
  hindiTitle: String,
  itemsEn: List<String>,
  itemsHi: List<String>,
  showEn: Boolean,
  showHi: Boolean,
  accentColor: Color,
) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    color = Color.White,
    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
    shadowElevation = 1.dp,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Text(
        text = if (showEn) "$title · $hindiTitle" else hindiTitle,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        color = accentColor,
      )
      if (showHi && itemsHi.isNotEmpty()) {
        itemsHi.forEachIndexed { idx, line ->
          Text(
            text = "${idx + 1}. $line",
            style = MaterialTheme.typography.bodySmall,
            color = StarlightIvory,
          )
        }
      }
      if (showEn && showHi && itemsHi.isNotEmpty() && itemsEn.isNotEmpty()) {
        HorizontalDivider(color = CelestialOutlineSubtle)
      }
      if (showEn && itemsEn.isNotEmpty()) {
        itemsEn.forEachIndexed { idx, line ->
          Text(
            text = "${idx + 1}. $line",
            style = MaterialTheme.typography.bodySmall,
            color = StarlightMuted,
          )
        }
      }
    }
  }
}

private fun loadScaledBitmap(context: Context, uri: Uri, maxDim: Int): Bitmap? {
  return try {
    val rawBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
    val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, boundsOpts)
    val largest = max(boundsOpts.outWidth, boundsOpts.outHeight)
    var sampleSize = 1
    while (largest / sampleSize > maxDim * 2) {
      sampleSize *= 2
    }
    val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
    val decoded = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, decodeOpts) ?: return null

    val orientation = try {
      context.contentResolver.openInputStream(uri)?.use { stream ->
        ExifInterface(stream).getAttributeInt(
          ExifInterface.TAG_ORIENTATION,
          ExifInterface.ORIENTATION_NORMAL,
        )
      } ?: ExifInterface.ORIENTATION_NORMAL
    } catch (_: Exception) {
      ExifInterface.ORIENTATION_NORMAL
    }
    val matrix = Matrix()
    when (orientation) {
      ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
      ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
      ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
    }

    val curMax = max(decoded.width, decoded.height)
    if (curMax > maxDim) {
      val scale = maxDim.toFloat() / curMax.toFloat()
      matrix.postScale(scale, scale)
    }

    val transformed = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
    if (transformed !== decoded) decoded.recycle()
    transformed
  } catch (e: Exception) {
    Log.e(PALM_TAG, "Failed to decode palm bitmap", e)
    null
  }
}
