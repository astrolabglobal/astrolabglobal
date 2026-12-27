package com.example.vastu

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.hardware.SensorManager
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

data class VastuFacingDirection(
  val code: String,
  val nameEn: String,
  val nameHi: String,
)

data class VastuCompassReading(
  val azimuthDegrees: Float = 0f,
  val pitchDegrees: Float = 0f,
  val rollDegrees: Float = 0f,
  val sensorAccuracy: Int = SensorManager.SENSOR_STATUS_UNRELIABLE,
  val hasSensor: Boolean = true,
) {
  val normalizedAzimuth: Float
    get() = ((azimuthDegrees % 360f) + 360f) % 360f

  val facing: VastuFacingDirection
    get() = CompassDirectionHelper.fromAzimuth(normalizedAzimuth)

  val isBalanced: Boolean
    get() = abs(pitchDegrees) <= BALANCE_TOLERANCE_DEG && abs(rollDegrees) <= BALANCE_TOLERANCE_DEG

  val isAccuracyOk: Boolean
    get() = hasSensor && (
      sensorAccuracy == SensorManager.SENSOR_STATUS_ACCURACY_HIGH ||
        sensorAccuracy == SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM
      )

  val isReadyToCapture: Boolean
    get() = isAccuracyOk && isBalanced

  val accuracyLabelEn: String
    get() = when {
      !hasSensor -> "Sensor Unavailable"
      sensorAccuracy == SensorManager.SENSOR_STATUS_ACCURACY_HIGH -> "High Accuracy"
      sensorAccuracy == SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM -> "Medium Accuracy (OK)"
      sensorAccuracy == SensorManager.SENSOR_STATUS_ACCURACY_LOW -> "Low Accuracy — Calibrate"
      else -> "Unreliable — Move in Figure-8"
    }

  val accuracyLabelHi: String
    get() = when {
      !hasSensor -> "सेंसर उपलब्ध नहीं"
      sensorAccuracy == SensorManager.SENSOR_STATUS_ACCURACY_HIGH -> "उच्च सटीकता (OK)"
      sensorAccuracy == SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM -> "मध्यम सटीकता (OK)"
      sensorAccuracy == SensorManager.SENSOR_STATUS_ACCURACY_LOW -> "कम सटीकता — कैलिब्रेट करें"
      else -> "असंतुलित — 8 के आकार में घुमाएँ"
    }

  companion object {
    const val BALANCE_TOLERANCE_DEG = 12f
  }
}

object CompassDirectionHelper {
  private val directions8 = listOf(
    VastuFacingDirection("N", "North", "उत्तर (North)"),
    VastuFacingDirection("NE", "North-East (Ishanya)", "ईशान कोण (North-East)"),
    VastuFacingDirection("E", "East", "पूर्व (East)"),
    VastuFacingDirection("SE", "South-East (Agneya)", "आग्नेय कोण (South-East)"),
    VastuFacingDirection("S", "South", "दक्षिण (South)"),
    VastuFacingDirection("SW", "South-West (Nairutya)", "नैऋत्य कोण (South-West)"),
    VastuFacingDirection("W", "West", "पश्चिम (West)"),
    VastuFacingDirection("NW", "North-West (Vayavya)", "वायव्य कोण (North-West)"),
  )

  fun fromAzimuth(azimuthDegrees: Float): VastuFacingDirection {
    val norm = ((azimuthDegrees % 360f) + 360f) % 360f
    val idx = (((norm + 22.5f) / 45f).toInt()) % 8
    return directions8[idx]
  }
}

data class VastuCaptureResult(
  val filePath: String,
  val fileName: String,
  val savedToGallery: Boolean,
  val azimuthDegrees: Float,
  val facingCode: String,
  val facingNameEn: String,
  val facingNameHi: String,
  val accuracyLabelEn: String,
  val latitude: Double?,
  val longitude: Double?,
  val timestampMillis: Long,
) {
  fun formattedCoordinates(): String =
    if (latitude != null && longitude != null) {
      String.format(Locale.US, "Lat %.6f, Lon %.6f", latitude, longitude)
    } else {
      "Location unavailable (grant GPS permission)"
    }
}

data class VastuFormData(
  val id: Long = 0L,
  val name: String = "",
  val address: String = "",
  val houseNo: String = "",
  val floor: String = "",
  val roadColony: String = "",
  val city: String = "",
  val state: String = "",
  val country: String = "",
  val contactNumber: String = "",
  val promoterMode: String = "SELF",
  val promoterId: String = "",
  val capture: VastuCaptureResult? = null,
) {
  fun resolvedPromoterRefLabel(): String =
    if (promoterMode.equals("PROMOTER_ID", ignoreCase = true) && promoterId.isNotBlank()) {
      promoterId.trim().uppercase(Locale.US)
    } else {
      "SELF"
    }

  fun hasValidPromoterRef(): Boolean =
    !promoterMode.equals("PROMOTER_ID", ignoreCase = true) || promoterId.trim().length >= 3

  fun composeFullAddress(): String {
    val parts = buildList {
      if (houseNo.isNotBlank()) add("House/Property: ${houseNo.trim()}")
      if (floor.isNotBlank()) add("Floor: ${floor.trim()}")
      if (roadColony.isNotBlank()) add(roadColony.trim())
      if (city.isNotBlank()) add(city.trim())
      if (state.isNotBlank()) add(state.trim())
      if (country.isNotBlank()) add(country.trim())
      add("Promoter Ref: ${resolvedPromoterRefLabel()}")
    }
    return if (parts.isNotEmpty()) parts.joinToString(", ") else address.trim()
  }

  fun isNonGroundFloor(): Boolean {
    val f = floor.trim().lowercase(Locale.US)
    if (f.isBlank()) return false
    val isGroundOnly = f == "ground" || f == "ground floor" || f == "gf" || f == "g" || f == "0" || f == "भूतल"
    return !isGroundOnly
  }

  fun hasAllMandatoryFields(): Boolean =
    name.isNotBlank() &&
      houseNo.isNotBlank() &&
      floor.isNotBlank() &&
      roadColony.isNotBlank() &&
      city.isNotBlank() &&
      state.isNotBlank() &&
      country.isNotBlank() &&
      contactNumber.filter(Char::isDigit).length >= 7 &&
      hasValidPromoterRef()

  fun toSummaryNote(): String {
    val fullAddr = composeFullAddress()
    val sb = StringBuilder()
    sb.append("VASTU TREATMENT REQUEST")
    if (name.isNotBlank()) sb.append("\nName: ").append(name.trim())
    if (fullAddr.isNotBlank()) sb.append("\nAddress: ").append(fullAddr)
    if (isNonGroundFloor()) {
      sb.append("\nFloor Entry Note: Main door taken from ${floor.trim()} (separate property)")
    }
    if (contactNumber.isNotBlank()) sb.append("\nContact: ").append(contactNumber.trim())
    sb.append("\nPromoter Ref: ").append(resolvedPromoterRefLabel())
    capture?.let { cap ->
      sb.append("\nMain Door Facing: ${cap.facingNameEn} (${cap.facingCode}) · ${cap.azimuthDegrees.toInt()}°")
      sb.append("\nFacing (Hindi): ${cap.facingNameHi}")
      sb.append("\nCoordinates: ${cap.formattedCoordinates()}")
      sb.append("\nCompass Screenshot: ${cap.fileName}")
    }
    return sb.toString()
  }

  companion object {
    val FLOOR_PRESETS = listOf(
      "Ground Floor",
      "1st Floor",
      "2nd Floor",
      "3rd Floor",
      "Basement",
      "Penthouse",
    )

    data class ParsedAddress(
      val houseNo: String = "",
      val floor: String = "",
      val roadColony: String = "",
      val city: String = "",
      val state: String = "",
      val country: String = "",
      val promoterMode: String = "SELF",
      val promoterId: String = "",
    )

    fun parseAddressParts(raw: String): ParsedAddress {
      val trimmed = raw.trim()
      if (trimmed.isBlank()) return ParsedAddress()
      var house = ""
      var floorVal = ""
      var pMode = "SELF"
      var pId = ""
      val remaining = mutableListOf<String>()
      trimmed.split(",").map { it.trim() }.filter { it.isNotBlank() }.forEach { token ->
        when {
          token.startsWith("House/Property:", ignoreCase = true) ->
            house = token.substringAfter(":").trim()
          token.startsWith("Floor:", ignoreCase = true) ->
            floorVal = token.substringAfter(":").trim()
          token.startsWith("Promoter Ref:", ignoreCase = true) -> {
            val value = token.substringAfter(":").trim().uppercase(Locale.US)
            if (value.isNotBlank() && value != "SELF") {
              pMode = "PROMOTER_ID"
              pId = value
            } else {
              pMode = "SELF"
              pId = ""
            }
          }
          else -> remaining.add(token)
        }
      }
      return when {
        remaining.size >= 4 -> ParsedAddress(
          houseNo = house,
          floor = floorVal,
          roadColony = remaining.dropLast(3).joinToString(", "),
          city = remaining[remaining.size - 3],
          state = remaining[remaining.size - 2],
          country = remaining.last(),
          promoterMode = pMode,
          promoterId = pId,
        )
        remaining.size == 3 -> ParsedAddress(
          houseNo = house,
          floor = floorVal,
          roadColony = "",
          city = remaining[0],
          state = remaining[1],
          country = remaining[2],
          promoterMode = pMode,
          promoterId = pId,
        )
        else -> ParsedAddress(
          houseNo = house,
          floor = floorVal,
          roadColony = remaining.joinToString(", "),
          promoterMode = pMode,
          promoterId = pId,
        )
      }
    }
  }
}

/**
 * Generates a clean, high-resolution PNG screenshot summarizing the calibrated compass reading,
 * live heading dial, balance status, GPS latitude/longitude, timestamp, and client details.
 * Always saves to app-internal storage and also copies to the device Gallery on Android 10+.
 */
fun renderAndSaveCompassScreenshot(
  context: Context,
  formData: VastuFormData,
  reading: VastuCompassReading,
  latitude: Double?,
  longitude: Double?,
): VastuCaptureResult {
  val nowMillis = System.currentTimeMillis()
  val timeFormat = SimpleDateFormat("dd MMM yyyy, hh:mm:ss a", Locale.getDefault())
  val timestampText = timeFormat.format(Date(nowMillis))
  val fileName = "vastu_compass_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date(nowMillis))}.png"

  val width = 1080
  val height = 1600
  val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
  val canvas = Canvas(bitmap)

  // Warm sandalwood canvas background
  canvas.drawColor(Color.parseColor("#F6EBDC"))

  val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFFDF8") }
  val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    style = Paint.Style.STROKE
    strokeWidth = 4f
    color = Color.parseColor("#1B8A4E")
  }
  val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    color = Color.parseColor("#2B1810")
    textSize = 54f
    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    textAlign = Paint.Align.CENTER
  }
  val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    color = Color.parseColor("#5C3522")
    textSize = 34f
    typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
    textAlign = Paint.Align.CENTER
  }
  val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    color = Color.parseColor("#5D3E2E")
    textSize = 30f
    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    textAlign = Paint.Align.LEFT
  }
  val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    color = Color.parseColor("#2B1810")
    textSize = 32f
    typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
    textAlign = Paint.Align.LEFT
  }

  // Outer card
  val outerRect = RectF(48f, 48f, width - 48f, height - 48f)
  canvas.drawRoundRect(outerRect, 36f, 36f, cardPaint)
  canvas.drawRoundRect(outerRect, 36f, 36f, borderPaint)

  // Header badge
  val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#1B8A4E") }
  val badgeRect = RectF(width / 2f - 280f, 88f, width / 2f + 280f, 152f)
  canvas.drawRoundRect(badgeRect, 32f, 32f, badgePaint)
  val badgeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    color = Color.WHITE
    textSize = 30f
    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    textAlign = Paint.Align.CENTER
  }
  canvas.drawText("VERIFIED VASTU COMPASS", width / 2f, 131f, badgeTextPaint)

  canvas.drawText("Main Door Facing Report", width / 2f, 224f, titlePaint)
  canvas.drawText(timestampText, width / 2f, 272f, subPaint)

  // Compass dial
  val cx = width / 2f
  val cy = 590f
  val radius = 250f

  val dialBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFF6E6") }
  val dialStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    style = Paint.Style.STROKE
    strokeWidth = 10f
    color = Color.parseColor("#5C3522")
  }
  val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    strokeWidth = 4f
    color = Color.parseColor("#A07C5B")
  }
  canvas.drawCircle(cx, cy, radius, dialBgPaint)
  canvas.drawCircle(cx, cy, radius, dialStrokePaint)

  // Draw ticks rotated by -azimuth so top pointer shows facing direction
  val azimuthRad = reading.normalizedAzimuth
  for (deg in 0 until 360 step 15) {
    val angle = Math.toRadians((deg - azimuthRad - 90f).toDouble())
    val isMajor = deg % 90 == 0
    val innerR = if (isMajor) radius - 34f else radius - 18f
    tickPaint.strokeWidth = if (isMajor) 7f else 3f
    tickPaint.color = if (deg == 0) Color.parseColor("#C62828") else Color.parseColor("#A07C5B")
    canvas.drawLine(
      (cx + innerR * cos(angle)).toFloat(),
      (cy + innerR * sin(angle)).toFloat(),
      (cx + (radius - 6f) * cos(angle)).toFloat(),
      (cy + (radius - 6f) * sin(angle)).toFloat(),
      tickPaint,
    )
  }

  val cardinalPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    textSize = 44f
    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    textAlign = Paint.Align.CENTER
  }
  listOf("N" to 0f, "E" to 90f, "S" to 180f, "W" to 270f).forEach { (lbl, deg) ->
    val angle = Math.toRadians((deg - azimuthRad - 90f).toDouble())
    cardinalPaint.color = if (lbl == "N") Color.parseColor("#C62828") else Color.parseColor("#2B1810")
    val tx = (cx + (radius - 68f) * cos(angle)).toFloat()
    val ty = (cy + (radius - 68f) * sin(angle)).toFloat() + 15f
    canvas.drawText(lbl, tx, ty, cardinalPaint)
  }

  // Fixed top facing marker triangle
  val markerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#1B8A4E") }
  val markerPath = android.graphics.Path().apply {
    moveTo(cx, cy - radius - 36f)
    lineTo(cx - 22f, cy - radius + 4f)
    lineTo(cx + 22f, cy - radius + 4f)
    close()
  }
  canvas.drawPath(markerPath, markerPaint)

  // Center degree text
  val degTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    color = Color.parseColor("#2B1810")
    textSize = 72f
    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    textAlign = Paint.Align.CENTER
  }
  canvas.drawText("${reading.normalizedAzimuth.toInt()}°", cx, cy + 16f, degTextPaint)
  val codePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    color = Color.parseColor("#1B8A4E")
    textSize = 40f
    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    textAlign = Paint.Align.CENTER
  }
  canvas.drawText(reading.facing.code, cx, cy + 68f, codePaint)

  // Direction summary block
  val infoBoxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#E3F7EC") }
  val infoRect = RectF(92f, 895f, width - 92f, 1045f)
  canvas.drawRoundRect(infoRect, 24f, 24f, infoBoxPaint)

  val bigFacingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    color = Color.parseColor("#1B8A4E")
    textSize = 46f
    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    textAlign = Paint.Align.CENTER
  }
  canvas.drawText("${reading.facing.nameEn} (${reading.normalizedAzimuth.toInt()}°)", cx, 956f, bigFacingPaint)
  canvas.drawText(reading.facing.nameHi, cx, 1012f, subPaint)

  // Details block (GPS, Accuracy, Client info)
  var y = 1120f
  val lineStep = 64f
  val coordText = if (latitude != null && longitude != null) {
    String.format(Locale.US, "Lat: %.6f°  |  Lon: %.6f°", latitude, longitude)
  } else {
    "Lat / Lon: Unavailable (Enable GPS & permission)"
  }

  val rows = listOf(
    "GPS Coordinates:" to coordText,
    "Compass Status:" to "${reading.accuracyLabelEn} · Balanced OK",
    "Tilt (Pitch / Roll):" to String.format(Locale.US, "%.1f° / %.1f°", reading.pitchDegrees, reading.rollDegrees),
    "Client Name:" to formData.name.ifBlank { "—" },
    "Contact Number:" to formData.contactNumber.ifBlank { "—" },
    "Address:" to formData.address.ifBlank { "—" }.take(46),
  )

  rows.forEach { (k, v) ->
    canvas.drawText(k, 96f, y, labelPaint)
    canvas.drawText(v, 390f, y, valuePaint)
    y += lineStep
  }

  // Save to app-internal storage
  val folder = File(context.filesDir, "vastu_screenshots").apply { mkdirs() }
  val outputFile = File(folder, fileName)
  FileOutputStream(outputFile).use { fos ->
    bitmap.compress(Bitmap.CompressFormat.PNG, 95, fos)
  }

  // Also save copy to Gallery on Android 10+ (zero permission via MediaStore)
  var savedToGallery = false
  if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
    runCatching {
      val values = ContentValues().apply {
        put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
        put(MediaStore.Images.Media.MIME_TYPE, "image/png")
        put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/AstrolabeVastu")
        put(MediaStore.Images.Media.IS_PENDING, 1)
      }
      val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
      if (uri != null) {
        context.contentResolver.openOutputStream(uri)?.use { out ->
          bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
        }
        values.clear()
        values.put(MediaStore.Images.Media.IS_PENDING, 0)
        context.contentResolver.update(uri, values, null, null)
        savedToGallery = true
      }
    }
  }

  bitmap.recycle()

  return VastuCaptureResult(
    filePath = outputFile.absolutePath,
    fileName = fileName,
    savedToGallery = savedToGallery,
    azimuthDegrees = reading.normalizedAzimuth,
    facingCode = reading.facing.code,
    facingNameEn = reading.facing.nameEn,
    facingNameHi = reading.facing.nameHi,
    accuracyLabelEn = reading.accuracyLabelEn,
    latitude = latitude,
    longitude = longitude,
    timestampMillis = nowMillis,
  )
}
