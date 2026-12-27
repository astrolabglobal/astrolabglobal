package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Location
import android.location.LocationManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.astrology.PackageLockHelper
import com.example.data.WaitingListEntity
import com.example.ui.components.PackageLockedActionButton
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
import com.example.ui.theme.SquareCopper
import com.example.ui.theme.SquareCopperContainer
import com.example.ui.theme.StarlightDim
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted
import com.example.vastu.VastuCaptureResult
import com.example.vastu.VastuCompassReading
import com.example.vastu.VastuFormData
import com.example.vastu.renderAndSaveCompassScreenshot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun VastuCompassScreen(
  formData: VastuFormData,
  waitingListEntries: List<WaitingListEntity> = emptyList(),
  onCaptureSaved: (VastuCaptureResult) -> Unit,
  onWantVastuRemedy: () -> Unit,
  onBack: () -> Unit,
  onCloseHome: () -> Unit = onBack,
  modifier: Modifier = Modifier,
) {
  BackHandler(enabled = true) {
    onBack()
  }

  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val nowMillis = rememberCurrentEpochMillis()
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

  var reading by remember { mutableStateOf(VastuCompassReading()) }
  var hasLocationPermission by remember {
    mutableStateOf(
      ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED,
    )
  }
  var latitude by remember { mutableStateOf<Double?>(formData.capture?.latitude) }
  var longitude by remember { mutableStateOf<Double?>(formData.capture?.longitude) }
  var locationStatus by remember { mutableStateOf("Fetching GPS coordinates…") }
  var isSaving by remember { mutableStateOf(false) }
  var savedCapture by remember { mutableStateOf(formData.capture) }

  fun fetchLastLocation() {
    if (!hasLocationPermission) {
      locationStatus = "Location permission needed for Lat/Lon"
      return
    }
    val loc = readBestLastKnownLocation(context)
    if (loc != null) {
      latitude = loc.latitude
      longitude = loc.longitude
      locationStatus = String.format(Locale.US, "Lat %.6f°  ·  Lon %.6f°", loc.latitude, loc.longitude)
    } else {
      locationStatus = "Turn on GPS outdoors to capture Lat/Lon"
    }
  }

  val locationPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestMultiplePermissions(),
  ) { result ->
    val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
      result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
    hasLocationPermission = granted
    if (granted) {
      fetchLastLocation()
    } else {
      locationStatus = "Location permission denied — Lat/Lon unavailable"
    }
  }

  LaunchedEffect(Unit) {
    if (hasLocationPermission) {
      fetchLastLocation()
    } else {
      locationPermissionLauncher.launch(
        arrayOf(
          Manifest.permission.ACCESS_FINE_LOCATION,
          Manifest.permission.ACCESS_COARSE_LOCATION,
        ),
      )
    }
  }

  // Register real hardware compass sensors
  DisposableEffect(context) {
    val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    val rotationSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    val accelSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    val magSensor = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

    val hasAnySensor = rotationSensor != null || (accelSensor != null && magSensor != null)
    if (!hasAnySensor) {
      reading = VastuCompassReading(hasSensor = false)
    }

    val gravity = FloatArray(3)
    val geomagnetic = FloatArray(3)
    var hasGravity = false
    var hasMag = false
    var smoothAzimuth = 0f
    var smoothInitialized = false
    val rotationMatrix = FloatArray(9)
    val orientation = FloatArray(3)
    var currentAccuracy = SensorManager.SENSOR_STATUS_UNRELIABLE

    fun emitOrientation(azimuthDeg: Float, pitchDeg: Float, rollDeg: Float, acc: Int) {
      val norm = ((azimuthDeg % 360f) + 360f) % 360f
      if (!smoothInitialized) {
        smoothAzimuth = norm
        smoothInitialized = true
      } else {
        var delta = norm - smoothAzimuth
        if (delta > 180f) delta -= 360f
        if (delta < -180f) delta += 360f
        smoothAzimuth = ((smoothAzimuth + delta * 0.2f) % 360f + 360f) % 360f
      }
      reading = VastuCompassReading(
        azimuthDegrees = smoothAzimuth,
        pitchDegrees = pitchDeg,
        rollDegrees = rollDeg,
        sensorAccuracy = acc,
        hasSensor = true,
      )
    }

    val listener = object : SensorEventListener {
      override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
          Sensor.TYPE_ROTATION_VECTOR -> {
            SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
            SensorManager.getOrientation(rotationMatrix, orientation)
            currentAccuracy = maxOf(currentAccuracy, event.accuracy)
            emitOrientation(
              azimuthDeg = Math.toDegrees(orientation[0].toDouble()).toFloat(),
              pitchDeg = Math.toDegrees(orientation[1].toDouble()).toFloat(),
              rollDeg = Math.toDegrees(orientation[2].toDouble()).toFloat(),
              acc = event.accuracy,
            )
          }
          Sensor.TYPE_ACCELEROMETER -> {
            System.arraycopy(event.values, 0, gravity, 0, 3)
            hasGravity = true
            if (hasMag && SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)) {
              SensorManager.getOrientation(rotationMatrix, orientation)
              emitOrientation(
                azimuthDeg = Math.toDegrees(orientation[0].toDouble()).toFloat(),
                pitchDeg = Math.toDegrees(orientation[1].toDouble()).toFloat(),
                rollDeg = Math.toDegrees(orientation[2].toDouble()).toFloat(),
                acc = currentAccuracy,
              )
            }
          }
          Sensor.TYPE_MAGNETIC_FIELD -> {
            System.arraycopy(event.values, 0, geomagnetic, 0, 3)
            hasMag = true
            currentAccuracy = event.accuracy
            if (hasGravity && SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)) {
              SensorManager.getOrientation(rotationMatrix, orientation)
              emitOrientation(
                azimuthDeg = Math.toDegrees(orientation[0].toDouble()).toFloat(),
                pitchDeg = Math.toDegrees(orientation[1].toDouble()).toFloat(),
                rollDeg = Math.toDegrees(orientation[2].toDouble()).toFloat(),
                acc = currentAccuracy,
              )
            }
          }
        }
      }

      override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) {
        if (sensor.type == Sensor.TYPE_MAGNETIC_FIELD || sensor.type == Sensor.TYPE_ROTATION_VECTOR) {
          currentAccuracy = accuracy
          reading = reading.copy(sensorAccuracy = accuracy)
        }
      }
    }

    if (rotationSensor != null) {
      sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
    } else if (accelSensor != null && magSensor != null) {
      sensorManager.registerListener(listener, accelSensor, SensorManager.SENSOR_DELAY_UI)
      sensorManager.registerListener(listener, magSensor, SensorManager.SENSOR_DELAY_UI)
    }

    onDispose {
      sensorManager.unregisterListener(listener)
    }
  }

  val capturedBitmap = remember(savedCapture?.filePath) {
    savedCapture?.filePath?.let { path ->
      val f = File(path)
      if (f.exists()) BitmapFactory.decodeFile(f.absolutePath)?.asImageBitmap() else null
    }
  }

  val isReady = reading.isReadyToCapture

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
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Header
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("compass_back_button"),
          ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ChampagneGold)
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Main Door Accurate Compass",
              style = MaterialTheme.typography.titleLarge,
              color = StarlightIvory,
            )
            Text(
              text = "मुख्य द्वार की सटीक दिशा — चरण-दर-चरण मार्गदर्शिका",
              style = MaterialTheme.typography.bodySmall,
              color = StarlightMuted,
            )
          }
          IconButton(
            onClick = onCloseHome,
            modifier = Modifier.testTag("compass_close_button"),
          ) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = "Close page",
              tint = StarlightMuted,
            )
          }
        }
      }

      // Picture-by-Picture Step 1
      item {
        CompassGuideStepCard(
          stepNumber = "1",
          imageRes = R.drawable.img_vastu_step1_entry_1797842658034,
          titleEn = "Go to Main Door Entry",
          titleHi = "मुख्य द्वार (मेन डोर एंट्री) पर जाएँ",
          descEn = "Walk to the main entrance door of your home or workplace where everyone enters.",
          descHi = "अपने घर या कार्यस्थल के मुख्य प्रवेश द्वार पर जाएँ।",
        )
      }

      // Picture-by-Picture Step 2
      item {
        CompassGuideStepCard(
          stepNumber = "2",
          imageRes = R.drawable.img_vastu_step2_gate_middle_1797842657570,
          titleEn = "Stand in Middle of Gate Facing Opposite Gate",
          titleHi = "गेट के बीचों-बीच खड़े होकर सामने वाले गेट की ओर मुँह करें",
          descEn = "Stand right at the center of the main door looking straight outward toward the opposite gate/road. Hold your phone flat horizontally at chest level.",
          descHi = "मुख्य गेट के बिल्कुल बीच में खड़े हों और सामने वाले गेट/सड़क की ओर सीधा देखें। फोन को छाती के पास बिल्कुल सीधा (समतल) पकड़ें।",
        )
      }

      // Picture-by-Picture Step 3
      item {
        CompassGuideStepCard(
          stepNumber = "3",
          imageRes = R.drawable.img_vastu_step3_balance_compass_1797842658743,
          titleEn = "Check Compass Accuracy & Balancing",
          titleHi = "कंपास की सटीकता (Accuracy) और संतुलन (Balancing) जाँचें",
          descEn = "Keep the phone flat until the spirit bubble stays inside the green center ring. If accuracy is Low/Unreliable, wave the phone gently in a figure-8 pattern away from metal objects.",
          descHi = "फोन को समतल रखें जब तक बबल हरे केंद्र में न आ जाए। यदि सटीकता कम हो, तो फोन को धातु से दूर रखकर '8' के आकार में घुमाएँ।",
        )
      }

      // Live Accurate Compass Dial + Balance Level + GPS Readout
      item {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(22.dp),
          color = MidnightSurface,
          border = BorderStroke(2.dp, if (isReady) PaymentGreen else SquareCopper),
          shadowElevation = 4.dp,
        ) {
          Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            LiveCompassDial(
              reading = reading,
              modifier = Modifier.size(230.dp),
            )

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(
                text = "${reading.normalizedAzimuth.toInt()}° · ${reading.facing.nameEn}",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = if (isReady) PaymentGreen else StarlightIvory,
                textAlign = TextAlign.Center,
              )
              Text(
                text = reading.facing.nameHi,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = ChampagneGold,
              )
            }

            // Accuracy & Balancing status pills
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              StatusBadgePill(
                label = "Accuracy\n${reading.accuracyLabelEn}",
                ok = reading.isAccuracyOk,
                modifier = Modifier.weight(1f),
              )
              StatusBadgePill(
                label = if (reading.isBalanced) {
                  "Balance OK\nPitch ${"%.0f".format(reading.pitchDegrees)}° · Roll ${"%.0f".format(reading.rollDegrees)}°"
                } else {
                  "Hold Flat\nPitch ${"%.0f".format(reading.pitchDegrees)}° · Roll ${"%.0f".format(reading.rollDegrees)}°"
                },
                ok = reading.isBalanced,
                modifier = Modifier.weight(1f),
              )
            }

            // GPS Coordinates readout
            Surface(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(12.dp),
              color = GoldContainer.copy(alpha = 0.55f),
              border = BorderStroke(1.dp, AntiqueBrass.copy(alpha = 0.45f)),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(Icons.Default.GpsFixed, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(18.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "GPS Longitude & Latitude",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = ChampagneGold,
                  )
                  Text(
                    text = locationStatus,
                    style = MaterialTheme.typography.bodySmall,
                    color = StarlightIvory,
                  )
                }
                OutlinedButton(
                  onClick = {
                    if (hasLocationPermission) fetchLastLocation()
                    else locationPermissionLauncher.launch(
                      arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION,
                      ),
                    )
                  },
                  modifier = Modifier.heightIn(min = 48.dp),
                  contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                  shape = RoundedCornerShape(10.dp),
                ) {
                  Text("Refresh", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                }
              }
            }

            if (!reading.hasSensor) {
              Text(
                text = "Note: This device does not expose magnetometer/rotation sensors, so compass accuracy cannot reach OK.",
                style = MaterialTheme.typography.labelSmall,
                color = SquareCopper,
                textAlign = TextAlign.Center,
              )
            }

            // Step 3/4: RED until Accuracy & Balance are OK, GREEN OK button when ready
            Button(
              onClick = {
                if (!isReady || isSaving) return@Button
                isSaving = true
                scope.launch {
                  val latestLoc = if (hasLocationPermission) readBestLastKnownLocation(context) else null
                  val lat = latestLoc?.latitude ?: latitude
                  val lon = latestLoc?.longitude ?: longitude
                  latitude = lat
                  longitude = lon
                  val saved = withContext(Dispatchers.IO) {
                    renderAndSaveCompassScreenshot(
                      context = context,
                      formData = formData,
                      reading = reading,
                      latitude = lat,
                      longitude = lon,
                    )
                  }
                  savedCapture = saved
                  onCaptureSaved(saved)
                  isSaving = false
                  Toast.makeText(
                    context,
                    if (saved.savedToGallery) {
                      "Compass screenshot saved with Lat/Lon to app & Gallery!"
                    } else {
                      "Compass screenshot saved with Lat/Lon!"
                    },
                    Toast.LENGTH_LONG,
                  ).show()
                }
              },
              enabled = isReady && !isSaving,
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 60.dp)
                .testTag("compass_ok_capture_button"),
              shape = RoundedCornerShape(14.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = if (isReady) PaymentGreen else SquareCopper,
                contentColor = Color.White,
                disabledContainerColor = SquareCopper,
                disabledContentColor = Color.White,
              ),
              elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp),
            ) {
              Icon(
                imageVector = if (isReady) Icons.Default.CameraAlt else Icons.Default.Warning,
                contentDescription = null,
                modifier = Modifier.size(22.dp),
              )
              Spacer(Modifier.width(8.dp))
              Text(
                text = when {
                  isSaving -> "Saving Screenshot… / स्क्रीनशॉट सेव हो रहा है…"
                  isReady -> "OK — Save Compass Screenshot\nओके — अक्षांश/देशांतर सहित स्क्रीनशॉट सेव करें"
                  else -> "NOT OK — Calibrate & Balance Phone\nअभी ठीक नहीं — सटीकता व संतुलन ठीक करें"
                },
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                textAlign = TextAlign.Center,
              )
            }
          }
        }
      }

      // Step 4: Saved screenshot preview + Step 5: "Yes, I Want Vastu Remedy"
      savedCapture?.let { cap ->
        item {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = PaymentGreenContainer,
            border = BorderStroke(1.5.dp, PaymentGreen),
          ) {
            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = PaymentGreen)
                Text(
                  text = "4. Screenshot Saved Successfully / स्क्रीनशॉट सेव हो गया",
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                  color = PaymentGreen,
                )
              }
              Text(
                text = "Facing: ${cap.facingNameEn} (${cap.azimuthDegrees.toInt()}°) · ${cap.facingNameHi}\n${cap.formattedCoordinates()}\nSaved: ${cap.fileName}" +
                  if (cap.savedToGallery) "\nAlso saved in Pictures/AstrolabeVastu" else "",
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                color = StarlightIvory,
              )
              if (capturedBitmap != null) {
                Image(
                  bitmap = capturedBitmap,
                  contentDescription = "Captured compass screenshot with longitude and latitude",
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .clip(RoundedCornerShape(14.dp)),
                  contentScale = ContentScale.Fit,
                )
              }
            }
          }
        }
      }

      // Step 5: Yes I Want Vastu Remedy button (links to Choose Your Package -> software)
      item {
        if (activeVastuPackageLock != null) {
          PackageLockedActionButton(
            titleEn = "5. Yes, I Want Vastu Remedy",
            titleHi = "हाँ, मुझे वास्तु उपाय चाहिए (पैकेज पूरा होने तक लॉक)",
            lock = activeVastuPackageLock,
            testTag = "yes_want_vastu_remedy_button",
          )
        } else {
          Button(
            onClick = onWantVastuRemedy,
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 58.dp)
              .testTag("yes_want_vastu_remedy_button"),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = ChampagneGold,
              contentColor = Color(0xFFFFF8EE),
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp),
          ) {
            Text(
              text = "5. Yes, I Want Vastu Remedy\nहाँ, मुझे वास्तु उपाय चाहिए (पैकेज चुनें)",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              textAlign = TextAlign.Center,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun CompassGuideStepCard(
  stepNumber: String,
  imageRes: Int,
  titleEn: String,
  titleHi: String,
  descEn: String,
  descHi: String,
) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    color = MidnightSurface,
    border = BorderStroke(1.dp, CelestialOutlineSubtle),
    shadowElevation = 2.dp,
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(175.dp),
      ) {
        Image(
          painter = painterResource(id = imageRes),
          contentDescription = titleEn,
          modifier = Modifier.fillMaxSize(),
          contentScale = ContentScale.Crop,
        )
        Surface(
          color = ChampagneGold,
          shape = CircleShape,
          modifier = Modifier
            .align(Alignment.TopStart)
            .padding(12.dp)
            .size(34.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Text(
              text = stepNumber,
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              color = Color.White,
            )
          }
        }
      }
      Column(
        modifier = Modifier.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = "Step $stepNumber: $titleEn",
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = StarlightIvory,
        )
        Text(
          text = "चरण $stepNumber: $titleHi",
          style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
          color = ChampagneGold,
        )
        Text(
          text = descEn,
          style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
          color = StarlightIvory,
        )
        Text(
          text = descHi,
          style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
          color = StarlightMuted,
        )
      }
    }
  }
}

@Composable
private fun LiveCompassDial(
  reading: VastuCompassReading,
  modifier: Modifier = Modifier,
) {
  val statusColor = if (reading.isReadyToCapture) PaymentGreen else SquareCopper
  Box(modifier = modifier, contentAlignment = Alignment.Center) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val cx = size.width / 2f
      val cy = size.height / 2f
      val r = (size.minDimension / 2f) - 14.dp.toPx()

      drawCircle(color = Color(0xFFFFF6E6), radius = r)
      drawCircle(color = Color(0xFF5C3522), radius = r, style = Stroke(width = 4.dp.toPx()))

      val az = reading.normalizedAzimuth
      for (deg in 0 until 360 step 15) {
        val angle = Math.toRadians((deg - az - 90f).toDouble())
        val major = deg % 90 == 0
        val innerR = if (major) r - 18.dp.toPx() else r - 9.dp.toPx()
        drawLine(
          color = if (deg == 0) SquareCopper else Color(0xFFA07C5B),
          start = Offset((cx + innerR * cos(angle)).toFloat(), (cy + innerR * sin(angle)).toFloat()),
          end = Offset((cx + r * cos(angle)).toFloat(), (cy + r * sin(angle)).toFloat()),
          strokeWidth = if (major) 3.dp.toPx() else 1.5.dp.toPx(),
          cap = StrokeCap.Round,
        )
      }

      // Fixed top pointer showing current facing direction
      val pointerPath = Path().apply {
        moveTo(cx, cy - r - 10.dp.toPx())
        lineTo(cx - 10.dp.toPx(), cy - r + 8.dp.toPx())
        lineTo(cx + 10.dp.toPx(), cy - r + 8.dp.toPx())
        close()
      }
      drawPath(pointerPath, color = statusColor)

      // Inner spirit bubble level ring
      val levelRadius = 38.dp.toPx()
      drawCircle(
        color = statusColor.copy(alpha = 0.14f),
        radius = levelRadius,
      )
      drawCircle(
        color = statusColor,
        radius = levelRadius,
        style = Stroke(width = 2.dp.toPx()),
      )
      val maxShift = levelRadius - 10.dp.toPx()
      val bx = (cx + (reading.rollDegrees / 25f).coerceIn(-1f, 1f) * maxShift)
      val by = (cy - (reading.pitchDegrees / 25f).coerceIn(-1f, 1f) * maxShift)
      drawCircle(
        color = statusColor,
        radius = 9.dp.toPx(),
        center = Offset(bx, by),
      )
    }
    Column(
      modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 30.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = reading.facing.code,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = statusColor,
      )
    }
  }
}

@Composable
private fun StatusBadgePill(
  label: String,
  ok: Boolean,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(12.dp),
    color = if (ok) PaymentGreenContainer else SquareCopperContainer,
    border = BorderStroke(1.dp, if (ok) PaymentGreen else SquareCopper),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, lineHeight = 15.sp),
      color = if (ok) PaymentGreen else SquareCopper,
      textAlign = TextAlign.Center,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
    )
  }
}

@SuppressLint("MissingPermission")
private fun readBestLastKnownLocation(context: Context): Location? {
  val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
  val providers = lm.getProviders(true)
  var best: Location? = null
  for (provider in providers) {
    val loc = runCatching { lm.getLastKnownLocation(provider) }.getOrNull() ?: continue
    if (best == null || loc.accuracy < best.accuracy) {
      best = loc
    }
  }
  return best
}
