package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.os.SystemClock
import android.view.Display
import android.view.Surface
import android.view.WindowManager
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.CelestialOutline
import com.example.ui.theme.CelestialOutlineSubtle
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.PaymentGreen
import com.example.ui.theme.PaymentGreenContainer
import com.example.ui.theme.SquareCopper
import com.example.ui.theme.SquareCopperContainer
import com.example.ui.theme.StarlightDim
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted
import com.example.vastu.VASTU_16_ZONES
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.ArrayDeque
import java.util.Locale
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

private const val SCAN_DURATION_SECONDS = 60
private const val SAMPLE_INTERVAL_MS = 250L
private const val ALIGN_TOLERANCE_DEG = 12f
private const val SUDDEN_DROP_THRESHOLD_PCT = 12
private const val SUDDEN_DROP_COOLDOWN_SEC = 2.0f

private fun targetAngleForZoneIndex(index: Int): Float = (index * 22.5f) % 360f

private fun signedAngleDiff(targetDeg: Float, currentDeg: Float): Float {
  var diff = (targetDeg - currentDeg) % 360f
  if (diff > 180f) diff -= 360f
  if (diff < -180f) diff += 360f
  return diff
}

@Composable
fun EmfEnergyTestDialog(
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val view = LocalView.current
  val haptics = LocalHapticFeedback.current
  val scope = rememberCoroutineScope()
  val zones = remember { VASTU_16_ZONES }

  var selectedZoneIndex by remember { mutableIntStateOf(0) }
  var hasMagSensor by remember { mutableStateOf(true) }
  var hasHeadingSensor by remember { mutableStateOf(true) }
  var currentUt by remember { mutableFloatStateOf(0f) }
  var magX by remember { mutableFloatStateOf(0f) }
  var magY by remember { mutableFloatStateOf(0f) }
  var magZ by remember { mutableFloatStateOf(0f) }
  var jitterUt by remember { mutableFloatStateOf(0f) }
  var rawAzimuthDeg by remember { mutableFloatStateOf(0f) }
  var pitchDeg by remember { mutableFloatStateOf(0f) }
  var rollDeg by remember { mutableFloatStateOf(0f) }
  var headingOffsetDeg by remember { mutableFloatStateOf(0f) }
  var sensorAccuracy by remember { mutableIntStateOf(SensorManager.SENSOR_STATUS_UNRELIABLE) }
  var baselineUt by remember { mutableFloatStateOf(48f) }
  var baselineCaptured by remember { mutableStateOf(false) }

  // 1-minute timed scan state
  var autoStartOnAlign by remember { mutableStateOf(true) }
  var isScanning by remember { mutableStateOf(false) }
  var elapsedSecFloat by remember { mutableFloatStateOf(0f) }
  var alignHoldTicks by remember { mutableIntStateOf(0) }
  val liveSamples = remember { mutableStateListOf<EmfSamplePoint>() }
  val liveDrops = remember { mutableStateListOf<EmfDropEvent>() }
  val recordedReports = remember { mutableStateMapOf<String, EmfZoneScanReport>() }

  // PDF export state
  var isExportingPdf by remember { mutableStateOf(false) }
  var pdfStatusMessage by remember { mutableStateOf<String?>(null) }
  var lastExportedPdf by remember { mutableStateOf<EmfPdfExportResult?>(null) }

  // Keep screen awake whenever dialog is scanning for 1 minute
  DisposableEffect(view, isScanning) {
    val window = (view.parent as? DialogWindowProvider)?.window
    if (isScanning) {
      view.keepScreenOn = true
      window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    } else {
      view.keepScreenOn = false
      window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }
    onDispose {
      view.keepScreenOn = false
      window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }
  }

  // Improved hardware sensor fusion (SENSOR_DELAY_GAME + circular sin/cos adaptive smoothing + DisplayManager remapping)
  DisposableEffect(context) {
    val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    val displayManager = context.getSystemService(DisplayManager::class.java)
    val magSensor = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
    val rotationSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    val accelSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    hasMagSensor = magSensor != null
    hasHeadingSensor = rotationSensor != null || (accelSensor != null && magSensor != null)

    val gravity = FloatArray(3)
    val geomagnetic = FloatArray(3)
    var hasGravity = false
    var hasGeo = false
    val rawRotMatrix = FloatArray(9)
    val remappedMatrix = FloatArray(9)
    val orientation = FloatArray(3)
    val recentUtWindow = ArrayDeque<Float>(24)

    // Circular vector smoothing prevents 359° <-> 0° flicker and reduces jitter dramatically
    var smoothSin = 0.0
    var smoothCos = 1.0
    var smoothInit = false

    fun applyAzimuthFromRotationMatrix(src: FloatArray) {
      val rotation = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: Surface.ROTATION_0
      val (axisX, axisY) = when (rotation) {
        Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
        Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
        Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
        else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
      }
      SensorManager.remapCoordinateSystem(src, axisX, axisY, remappedMatrix)
      SensorManager.getOrientation(remappedMatrix, orientation)

      val rawDeg = ((Math.toDegrees(orientation[0].toDouble()).toFloat() % 360f) + 360f) % 360f
      pitchDeg = Math.toDegrees(orientation[1].toDouble()).toFloat()
      rollDeg = Math.toDegrees(orientation[2].toDouble()).toFloat()

      val rad = Math.toRadians(rawDeg.toDouble())
      if (!smoothInit) {
        smoothSin = sin(rad)
        smoothCos = cos(rad)
        smoothInit = true
      } else {
        val currentDeg = ((Math.toDegrees(atan2(smoothSin, smoothCos)).toFloat() % 360f) + 360f) % 360f
        val deltaAbs = abs(signedAngleDiff(rawDeg, currentDeg))
        // Adaptive smoothing: fast turn tracking, ultra-steady lock when holding aim
        val alpha = when {
          deltaAbs > 25f -> 0.45
          deltaAbs > 8f -> 0.24
          else -> 0.12
        }
        smoothSin = smoothSin * (1.0 - alpha) + sin(rad) * alpha
        smoothCos = smoothCos * (1.0 - alpha) + cos(rad) * alpha
      }
      rawAzimuthDeg = ((Math.toDegrees(atan2(smoothSin, smoothCos)).toFloat() % 360f) + 360f) % 360f
    }

    val listener = object : SensorEventListener {
      override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
          Sensor.TYPE_MAGNETIC_FIELD -> {
            val x = event.values[0]
            val y = event.values[1]
            val z = event.values[2]
            magX = x
            magY = y
            magZ = z
            val total = sqrt(x * x + y * y + z * z)
            currentUt = total
            if (event.accuracy > 0) sensorAccuracy = event.accuracy

            recentUtWindow.addLast(total)
            while (recentUtWindow.size > 20) recentUtWindow.removeFirst()
            if (recentUtWindow.size >= 3) {
              var minV = Float.MAX_VALUE
              var maxV = Float.MIN_VALUE
              for (v in recentUtWindow) {
                if (v < minV) minV = v
                if (v > maxV) maxV = v
              }
              jitterUt = maxV - minV
            }

            System.arraycopy(event.values, 0, geomagnetic, 0, 3)
            hasGeo = true
            if (rotationSensor == null && hasGravity && SensorManager.getRotationMatrix(rawRotMatrix, null, gravity, geomagnetic)) {
              applyAzimuthFromRotationMatrix(rawRotMatrix)
            }
          }
          Sensor.TYPE_ROTATION_VECTOR -> {
            SensorManager.getRotationMatrixFromVector(rawRotMatrix, event.values)
            if (event.accuracy > sensorAccuracy) sensorAccuracy = event.accuracy
            applyAzimuthFromRotationMatrix(rawRotMatrix)
          }
          Sensor.TYPE_ACCELEROMETER -> {
            System.arraycopy(event.values, 0, gravity, 0, 3)
            hasGravity = true
            if (rotationSensor == null && hasGeo && SensorManager.getRotationMatrix(rawRotMatrix, null, gravity, geomagnetic)) {
              applyAzimuthFromRotationMatrix(rawRotMatrix)
            }
          }
        }
      }

      override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        if (sensor?.type == Sensor.TYPE_MAGNETIC_FIELD || sensor?.type == Sensor.TYPE_ROTATION_VECTOR) {
          sensorAccuracy = accuracy
        }
      }
    }

    magSensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_GAME) }
    rotationSensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_GAME) }
    if (rotationSensor == null) {
      accelSensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_GAME) }
    }

    onDispose { sensorManager.unregisterListener(listener) }
  }

  val azimuthDeg = ((rawAzimuthDeg + headingOffsetDeg) % 360f + 360f) % 360f
  val isPhoneFlat = abs(pitchDeg) <= 28f && abs(rollDeg) <= 28f
  val activeZone = zones[selectedZoneIndex]
  val targetAngle = targetAngleForZoneIndex(selectedZoneIndex)
  val angleDiff = signedAngleDiff(targetAngle, azimuthDeg)
  val isAligned = hasHeadingSensor && abs(angleDiff) <= ALIGN_TOLERANCE_DEG
  val (liveScore, liveIsPositive) = evaluateEmfReading(currentUt, baselineUt, jitterUt)

  // Always-fresh refs for the 1-minute coroutine loop
  val currentUtRef by rememberUpdatedState(currentUt)
  val liveScoreRef by rememberUpdatedState(liveScore)
  val livePosRef by rememberUpdatedState(liveIsPositive)
  val baselineRef by rememberUpdatedState(baselineUt)

  fun finalizeAndSaveCurrentScan(elapsedSec: Int) {
    if (liveSamples.isNotEmpty()) {
      val report = buildEmfZoneReport(
        zoneCode = activeZone.code,
        zoneNameEn = activeZone.nameEn,
        zoneNameHi = activeZone.nameHi,
        targetDegrees = targetAngle,
        baselineUt = baselineUt,
        durationSec = elapsedSec.coerceAtLeast(1),
        samples = liveSamples.toList(),
        drops = liveDrops.toList(),
      )
      recordedReports[activeZone.code] = report
      haptics.performHapticFeedback(HapticFeedbackType.LongPress)
    }
    isScanning = false
  }

  fun startOneMinuteScan() {
    liveSamples.clear()
    liveDrops.clear()
    elapsedSecFloat = 0f
    alignHoldTicks = 0
    isScanning = true
    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
  }

  // Auto-start 1-minute clock when compass holds aligned & phone is flat (~1.2s steady)
  LaunchedEffect(isAligned, isPhoneFlat, isScanning, autoStartOnAlign, selectedZoneIndex, hasMagSensor) {
    if (!hasMagSensor || isScanning || !autoStartOnAlign || !isAligned || !isPhoneFlat) {
      alignHoldTicks = 0
      return@LaunchedEffect
    }
    if (recordedReports.containsKey(activeZone.code)) {
      alignHoldTicks = 0
      return@LaunchedEffect
    }
    while (alignHoldTicks < 5) {
      delay(250L)
      alignHoldTicks++
    }
    startOneMinuteScan()
  }

  // Real 60-second sampling loop + sudden drop detection
  LaunchedEffect(isScanning, selectedZoneIndex) {
    if (!isScanning) return@LaunchedEffect
    val startMs = SystemClock.elapsedRealtime()
    val rollingPct = ArrayDeque<Int>(8)
    var lastDropSec = -10f

    while (isScanning) {
      val elapsedSec = ((SystemClock.elapsedRealtime() - startMs) / 1000f).coerceAtMost(SCAN_DURATION_SECONDS.toFloat())
      elapsedSecFloat = elapsedSec

      val sUt = currentUtRef
      val sPct = liveScoreRef
      val sPos = livePosRef
      liveSamples.add(EmfSamplePoint(elapsedSec, sUt, sPct, sPos))

      if (rollingPct.size >= 4) {
        val avgPrev = rollingPct.average().toInt()
        val dropDelta = avgPrev - sPct
        if (dropDelta >= SUDDEN_DROP_THRESHOLD_PCT && (elapsedSec - lastDropSec) >= SUDDEN_DROP_COOLDOWN_SEC) {
          liveDrops.add(
            EmfDropEvent(
              secondMark = elapsedSec.toInt().coerceIn(0, SCAN_DURATION_SECONDS),
              fromPercent = avgPrev,
              toPercent = sPct,
              dropDelta = dropDelta,
              microTesla = sUt,
            ),
          )
          lastDropSec = elapsedSec
          haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
      }
      rollingPct.addLast(sPct)
      while (rollingPct.size > 6) rollingPct.removeFirst()

      if (elapsedSec >= SCAN_DURATION_SECONDS.toFloat()) {
        finalizeAndSaveCurrentScan(SCAN_DURATION_SECONDS)
        break
      }
      delay(SAMPLE_INTERVAL_MS)
    }
  }

  val meterColor by animateColorAsState(
    targetValue = if (liveIsPositive) PaymentGreen else SquareCopper,
    animationSpec = spring(),
    label = "emfDialogMeterColor",
  )

  val positiveZonesCount = recordedReports.values.count { it.isOverallPositive }
  val negativeZonesCount = recordedReports.values.count { !it.isOverallPositive }
  val activeReport = recordedReports[activeZone.code]
  val remainingSec = (SCAN_DURATION_SECONDS - elapsedSecFloat.toInt()).coerceIn(0, SCAN_DURATION_SECONDS)

  Dialog(
    onDismissRequest = {
      isScanning = false
      onDismiss()
    },
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = MidnightSurface,
      border = BorderStroke(1.5.dp, AntiqueBrass),
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 14.dp)
        .widthIn(max = 560.dp)
        .testTag("emf_energy_test_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        // Header
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f),
          ) {
            Box(
              modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(GoldContainer)
                .border(1.5.dp, AntiqueBrass, CircleShape),
              contentAlignment = Alignment.Center,
            ) {
              Icon(Icons.Default.Sensors, contentDescription = "EMF Sensor", tint = ChampagneGold, modifier = Modifier.size(22.dp))
            }
            Column {
              Text(
                text = "Test Energy · 16-Zone 1-Min EMF",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = StarlightIvory,
              )
              Text(
                text = "Private survey · Screen stays ON during 60s scan",
                style = MaterialTheme.typography.bodySmall,
                color = StarlightMuted,
              )
            }
          }
          IconButton(
            onClick = {
              isScanning = false
              onDismiss()
            },
            modifier = Modifier.testTag("emf_dialog_close_button"),
          ) {
            Icon(Icons.Default.Close, contentDescription = "Close Test Energy dialog", tint = StarlightMuted)
          }
        }

        // Concise physical EMF note
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = GoldContainer.copy(alpha = 0.6f),
          border = BorderStroke(1.dp, AntiqueBrass.copy(alpha = 0.55f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.Top,
          ) {
            Icon(Icons.Default.Info, contentDescription = null, tint = ChampagneGold, modifier = Modifier.padding(top = 2.dp).size(15.dp))
            Text(
              text = "Measures real physical magnetic/EMF anomalies (µT) from wiring, appliances, or metal. Green = balanced ambient EMF (Positive). Red = high anomaly (Negative).",
              style = MaterialTheme.typography.labelSmall,
              color = StarlightIvory,
            )
          }
        }

        if (!hasMagSensor) {
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = SquareCopperContainer,
            border = BorderStroke(1.2.dp, SquareCopper),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(14.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(Icons.Default.Warning, contentDescription = "No magnetometer", tint = SquareCopper, modifier = Modifier.size(30.dp))
              Text("Magnetometer Sensor Unavailable", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = SquareCopper)
              Text(
                "This phone does not have a TYPE_MAGNETIC_FIELD sensor, so live EMF scanning cannot run here.",
                style = MaterialTheme.typography.bodySmall,
                color = StarlightIvory,
                textAlign = TextAlign.Center,
              )
            }
          }
        } else {
          // Live Positive / Negative Meter & 1-Min Clock Card
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (liveIsPositive) PaymentGreenContainer.copy(alpha = 0.65f) else SquareCopperContainer.copy(alpha = 0.78f),
            border = BorderStroke(1.8.dp, meterColor),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(12.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(7.dp),
            ) {
              EmfGaugeMeter(scorePercent = liveScore, microTesla = currentUt, meterColor = meterColor)

              Surface(shape = RoundedCornerShape(999.dp), color = meterColor) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(
                    imageVector = if (liveIsPositive) Icons.Default.CheckCircle else Icons.Default.Warning,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(15.dp),
                  )
                  Text(
                    text = if (liveIsPositive) "POSITIVE · Balanced Low EMF" else "NEGATIVE · High EMF Anomaly",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color.White,
                  )
                }
              }

              // Axis & Delta telemetry
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(String.format(Locale.US, "Δ %.1f µT", currentUt - baselineUt), style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily), color = StarlightMuted)
                Text(String.format(Locale.US, "Fluct %.1f µT", jitterUt), style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily), color = StarlightMuted)
                Text(String.format(Locale.US, "X:%.0f Y:%.0f Z:%.0f", magX, magY, magZ), style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily), color = StarlightMuted)
              }

              // Baseline & Accuracy row
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                val accText = when (sensorAccuracy) {
                  SensorManager.SENSOR_STATUS_ACCURACY_HIGH -> "High"
                  SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM -> "Medium"
                  SensorManager.SENSOR_STATUS_ACCURACY_LOW -> "Low (wave ∞)"
                  else -> "Calibrating…"
                }
                Text(
                  text = if (baselineCaptured) {
                    String.format(Locale.US, "Base %.1f µT · Acc: %s", baselineUt, accText)
                  } else {
                    "Ref 22–68 µT · Acc: $accText"
                  },
                  style = MaterialTheme.typography.labelSmall,
                  color = StarlightDim,
                  modifier = Modifier.weight(1f),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                OutlinedButton(
                  onClick = {
                    if (currentUt > 5f) {
                      baselineUt = currentUt
                      baselineCaptured = true
                    }
                  },
                  contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                  border = BorderStroke(1.dp, ChampagneGold),
                  modifier = Modifier.heightIn(min = 48.dp).testTag("emf_set_baseline_button"),
                ) {
                  Text("Set Baseline", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = ChampagneGold)
                }
              }

              // Live 1-Minute Countdown + Fluctuation Graph while scanning
              if (isScanning) {
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = Color.White,
                  border = BorderStroke(1.2.dp, AntiqueBrass),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.Timer, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(18.dp))
                        Text(
                          text = "Scanning ${activeZone.code} · 00:${remainingSec.toString().padStart(2, '0')} left",
                          style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.ExtraBold),
                          color = StarlightIvory,
                        )
                      }
                      Text(
                        text = "${liveDrops.size} Drop${if (liveDrops.size == 1) "" else "s"}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (liveDrops.isNotEmpty()) SquareCopper else PaymentGreen,
                      )
                    }
                    LinearProgressIndicator(
                      progress = { (elapsedSecFloat / SCAN_DURATION_SECONDS).coerceIn(0f, 1f) },
                      color = meterColor,
                      trackColor = Color.Black.copy(alpha = 0.1f),
                      modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(999.dp)),
                    )
                    EmfFluctuationBarChart(samples = liveSamples, suddenDrops = liveDrops, durationSec = SCAN_DURATION_SECONDS)
                  }
                }
              }
            }
          }

          // Compass Guidance + Tilt Warning + Fine Calibration Card
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (isAligned && isPhoneFlat) PaymentGreenContainer else Color(0xFFF9F6F2),
            border = BorderStroke(1.4.dp, if (isAligned && isPhoneFlat) PaymentGreen else CelestialOutline),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
                  Icon(Icons.Default.Explore, contentDescription = null, tint = if (isAligned && isPhoneFlat) PaymentGreen else ChampagneGold, modifier = Modifier.size(20.dp))
                  Column {
                    Text("Zone ${selectedZoneIndex + 1}/16 · ${activeZone.code} (${activeZone.nameEn})", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = StarlightIvory)
                    Text("${activeZone.nameHi} · ${activeZone.degrees}", style = MaterialTheme.typography.labelSmall, color = StarlightMuted)
                  }
                }
                Surface(
                  shape = RoundedCornerShape(8.dp),
                  color = when {
                    !hasHeadingSensor -> ChampagneGold
                    !isPhoneFlat -> SquareCopper
                    isAligned -> PaymentGreen
                    else -> ChampagneGold
                  },
                ) {
                  Text(
                    text = when {
                      !hasHeadingSensor -> "Manual Aim"
                      !isPhoneFlat -> "Hold Flat!"
                      isAligned && alignHoldTicks > 0 && !isScanning -> "Lock ${alignHoldTicks}/5"
                      isAligned -> "Aligned ✓"
                      angleDiff > 0f -> String.format(Locale.US, "Turn R %.0f°", abs(angleDiff))
                      else -> String.format(Locale.US, "Turn L %.0f°", abs(angleDiff))
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                  )
                }
              }

              Text(
                text = String.format(Locale.US, "Target: %.1f° · Facing: %.1f° (Offset %+.0f°) · Tilt: %.0f°/%.0f°", targetAngle, azimuthDeg, headingOffsetDeg, pitchDeg, rollDeg),
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily, fontSize = 10.sp),
                color = StarlightMuted,
              )

              // Auto-start toggle + Compass offset fine tune
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                  Switch(
                    checked = autoStartOnAlign,
                    onCheckedChange = { autoStartOnAlign = it },
                    colors = SwitchDefaults.colors(checkedTrackColor = PaymentGreen),
                    modifier = Modifier.testTag("emf_auto_start_switch"),
                  )
                  Text("Auto 1-min on align", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = StarlightIvory)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                  OutlinedButton(
                    onClick = { headingOffsetDeg = (headingOffsetDeg - 2f).coerceIn(-30f, 30f) },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("emf_offset_minus_button"),
                  ) { Text("-2°", style = MaterialTheme.typography.labelSmall) }
                  OutlinedButton(
                    onClick = { headingOffsetDeg = (headingOffsetDeg + 2f).coerceIn(-30f, 30f) },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("emf_offset_plus_button"),
                  ) { Text("+2°", style = MaterialTheme.typography.labelSmall) }
                }
              }

              // Prev / Start or Stop 1-Min Scan / Next
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                OutlinedButton(
                  onClick = {
                    if (isScanning) finalizeAndSaveCurrentScan(elapsedSecFloat.toInt())
                    selectedZoneIndex = (selectedZoneIndex + 15) % 16
                  },
                  border = BorderStroke(1.dp, CelestialOutline),
                  contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                  modifier = Modifier.heightIn(min = 48.dp).testTag("emf_prev_zone_button"),
                ) {
                  Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Previous zone", modifier = Modifier.size(18.dp))
                }
                Button(
                  onClick = {
                    if (isScanning) {
                      finalizeAndSaveCurrentScan(elapsedSecFloat.toInt())
                    } else {
                      startOneMinuteScan()
                    }
                  },
                  colors = ButtonDefaults.buttonColors(
                    containerColor = if (isScanning) SquareCopper else PaymentGreen,
                    contentColor = Color.White,
                  ),
                  shape = RoundedCornerShape(12.dp),
                  contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                  modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("emf_record_zone_button"),
                ) {
                  Icon(
                    imageVector = if (isScanning) Icons.Default.Stop else Icons.Default.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(modifier = Modifier.size(4.dp))
                  Text(
                    text = if (isScanning) "Stop & Save (${remainingSec}s)" else "Start 1-Min ${activeZone.code} Scan",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                OutlinedButton(
                  onClick = {
                    if (isScanning) finalizeAndSaveCurrentScan(elapsedSecFloat.toInt())
                    selectedZoneIndex = (selectedZoneIndex + 1) % 16
                  },
                  border = BorderStroke(1.dp, CelestialOutline),
                  contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                  modifier = Modifier.heightIn(min = 48.dp).testTag("emf_next_zone_button"),
                ) {
                  Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Next zone", modifier = Modifier.size(18.dp))
                }
              }
            }
          }

          // Completed Zone Detailed Analysis (Bar Chart + Pie Chart + Sudden Drops)
          if (activeReport != null && !isScanning) {
            val repColor = if (activeReport.isOverallPositive) PaymentGreen else SquareCopper
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = Color.White,
              border = BorderStroke(1.5.dp, repColor),
              modifier = Modifier.fillMaxWidth().testTag("emf_zone_analysis_card"),
            ) {
              Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = "${activeReport.zoneCode} Analysis (${activeReport.scanDurationSec}s)",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = StarlightIvory,
                  )
                  Surface(shape = RoundedCornerShape(8.dp), color = repColor) {
                    Text(
                      text = "Avg ${activeReport.averagePercent}% · ${if (activeReport.isOverallPositive) "POSITIVE" else "NEGATIVE"}",
                      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                      color = Color.White,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                  }
                }

                Text(
                  text = String.format(Locale.US, "Avg %.1f µT · Range %.1f–%.1f µT · Peak Δ %.1f µT", activeReport.averageUt, activeReport.minUt, activeReport.maxUt, activeReport.peakDeltaUt),
                  style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                  color = StarlightMuted,
                )

                Text("1-Minute Fluctuation Bar Chart", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = StarlightIvory)
                EmfFluctuationBarChart(samples = activeReport.samples, suddenDrops = activeReport.suddenDrops, durationSec = activeReport.scanDurationSec)

                Text("Green / Red Time Split (Pie Chart)", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = StarlightIvory)
                EmfPositiveNegativePieChart(greenPercent = activeReport.greenTimePercent, redPercent = activeReport.redTimePercent)

                Text(
                  text = "Sudden Drops Detected (${activeReport.suddenDrops.size})",
                  style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                  color = if (activeReport.suddenDrops.isNotEmpty()) SquareCopper else PaymentGreen,
                )
                if (activeReport.suddenDrops.isEmpty()) {
                  Text("✓ Steady reading — no sudden drops ≥12% detected.", style = MaterialTheme.typography.labelSmall, color = PaymentGreen)
                } else {
                  activeReport.suddenDrops.forEach { d ->
                    Surface(
                      shape = RoundedCornerShape(8.dp),
                      color = SquareCopperContainer,
                      modifier = Modifier.fillMaxWidth(),
                    ) {
                      Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                      ) {
                        Text("00:${d.secondMark.toString().padStart(2, '0')}s", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold), color = StarlightIvory)
                        Text("${d.fromPercent}% → ${d.toPercent}% (-${d.dropDelta}%)", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = SquareCopper)
                        Text(String.format(Locale.US, "%.1f µT", d.microTesla), style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily), color = StarlightMuted)
                      }
                    }
                  }
                }
              }
            }
          }

          // 16-Zone Summary Grid
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("16-Zone Map (${recordedReports.size}/16)", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = StarlightIvory)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Text("● $positiveZonesCount Pos", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = PaymentGreen)
              Text("● $negativeZonesCount Neg", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = SquareCopper)
            }
          }

          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            zones.chunked(4).forEachIndexed { rowIdx, rowZones ->
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                rowZones.forEachIndexed { colIdx, zone ->
                  val idx = rowIdx * 4 + colIdx
                  val rec = recordedReports[zone.code]
                  val isCurrent = idx == selectedZoneIndex
                  val bgColor = when {
                    rec != null && rec.isOverallPositive -> PaymentGreenContainer
                    rec != null && !rec.isOverallPositive -> SquareCopperContainer
                    isCurrent -> GoldContainer
                    else -> Color(0xFFF6F4F1)
                  }
                  val borderColor = when {
                    isCurrent -> ChampagneGold
                    rec != null && rec.isOverallPositive -> PaymentGreen
                    rec != null && !rec.isOverallPositive -> SquareCopper
                    else -> CelestialOutlineSubtle
                  }
                  Box(
                    modifier = Modifier
                      .weight(1f)
                      .heightIn(min = 50.dp)
                      .clip(RoundedCornerShape(10.dp))
                      .background(bgColor)
                      .border(if (isCurrent) 2.dp else 1.dp, borderColor, RoundedCornerShape(10.dp))
                      .clickable {
                        if (isScanning && idx != selectedZoneIndex) {
                          finalizeAndSaveCurrentScan(elapsedSecFloat.toInt())
                        }
                        selectedZoneIndex = idx
                      }
                      .padding(vertical = 5.dp, horizontal = 3.dp)
                      .testTag("emf_zone_cell_${zone.code}"),
                    contentAlignment = Alignment.Center,
                  ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                      Text(
                        text = zone.code,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = when {
                          rec != null && rec.isOverallPositive -> PaymentGreen
                          rec != null && !rec.isOverallPositive -> SquareCopper
                          else -> StarlightIvory
                        },
                      )
                      Text(
                        text = if (rec != null) "${rec.averagePercent}%${if (rec.suddenDrops.isNotEmpty()) "·${rec.suddenDrops.size}d" else ""}" else String.format(Locale.US, "%.0f°", targetAngleForZoneIndex(idx)),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontFamily = JetBrainsMonoFamily),
                        color = StarlightMuted,
                        maxLines = 1,
                      )
                    }
                  }
                }
              }
            }
          }

          // PDF Export Status Banner
          pdfStatusMessage?.let { msg ->
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = PaymentGreenContainer,
              border = BorderStroke(1.dp, PaymentGreen),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(msg, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = PaymentGreen, modifier = Modifier.padding(9.dp))
            }
          }

          // Footer Actions: Reset + Save PDF + Share PDF
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
              onClick = {
                isScanning = false
                liveSamples.clear()
                liveDrops.clear()
                recordedReports.clear()
                selectedZoneIndex = 0
                baselineCaptured = false
                baselineUt = 48f
                pdfStatusMessage = null
                lastExportedPdf = null
              },
              border = BorderStroke(1.dp, CelestialOutline),
              contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
              modifier = Modifier.heightIn(min = 48.dp).testTag("emf_reset_scan_button"),
            ) {
              Icon(Icons.Default.Refresh, contentDescription = "Reset scan", modifier = Modifier.size(18.dp))
            }
            Button(
              onClick = {
                val ordered = zones.mapNotNull { recordedReports[it.code] }
                if (ordered.isEmpty()) return@Button
                isExportingPdf = true
                pdfStatusMessage = null
                scope.launch {
                  val res = withContext(Dispatchers.IO) {
                    exportEmfScanPdf(context, baselineUt, ordered)
                  }
                  isExportingPdf = false
                  res.onSuccess { exported ->
                    lastExportedPdf = exported
                    pdfStatusMessage = if (exported.savedToDownloads) {
                      "✓ PDF saved to Downloads/Astrolabe/${exported.fileName}"
                    } else {
                      "✓ PDF ready: ${exported.fileName} (tap Share PDF)"
                    }
                  }.onFailure { err ->
                    pdfStatusMessage = "PDF export failed: ${err.message}"
                  }
                }
              },
              enabled = recordedReports.isNotEmpty() && !isExportingPdf,
              colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Color.White),
              modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("emf_save_pdf_button"),
            ) {
              Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(17.dp))
              Spacer(modifier = Modifier.size(5.dp))
              Text(if (isExportingPdf) "Creating PDF…" else "Save PDF Report", style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (lastExportedPdf != null) {
              Button(
                onClick = {
                  val exported = lastExportedPdf ?: return@Button
                  val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/pdf"
                    putExtra(Intent.EXTRA_STREAM, exported.shareUri)
                    putExtra(Intent.EXTRA_SUBJECT, "Astrolab△E 16-Zone EMF Report")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                  }
                  runCatching {
                    context.startActivity(Intent.createChooser(shareIntent, "Open / Share EMF PDF"))
                  }
                },
                colors = ButtonDefaults.buttonColors(containerColor = PaymentGreen, contentColor = Color.White),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                modifier = Modifier.heightIn(min = 48.dp).testTag("emf_share_pdf_button"),
              ) {
                Icon(Icons.Default.Share, contentDescription = "Share PDF", modifier = Modifier.size(18.dp))
              }
            }
          }
        }
      }
    }
  }
}
