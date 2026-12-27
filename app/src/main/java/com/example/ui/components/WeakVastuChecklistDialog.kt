package com.example.ui.components

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.view.Surface
import android.widget.Toast
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Stairs
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.CelestialOutline
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.IndigoElevated
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.PaymentGreen
import com.example.ui.theme.SquareCopper
import com.example.ui.theme.StarlightDim
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.TrineTeal
import com.example.vastu.GateStatus
import com.example.vastu.StairsDirection
import com.example.vastu.VastuCheckedItem
import com.example.vastu.VastuItemType
import com.example.vastu.WeakVastuAuditEngine
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private val VastuRed = Color(0xFFC62828)
private val VastuRedBg = Color(0xFFFFEBEE)
private val VastuGreen = Color(0xFF1B8A4E)
private val VastuGreenBg = Color(0xFFE8F5E9)

/**
 * Main interactive popup for Weak Vastu check:
 * - Shows all 26 requested items (Main Entry, Other Entry Gate, Bedroom, Kitchen, Toilet, ... Stairs, Others)
 * - Supports repeating items automatically labeled as "Toilet 1", "Toilet 2", etc.
 * - Shows Stairs Clockwise / Anticlockwise animated guidance popup
 * - Shows "Please specify" popup for Others
 * - Opens live Green/Red accuracy Compass capture popup for each checked item
 */
@Composable
fun WeakVastuChecklistDialog(
  initialItems: List<VastuCheckedItem> = emptyList(),
  onGenerateReport: (List<VastuCheckedItem>) -> Unit,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  var checkedItems by remember {
    mutableStateOf(
      if (initialItems.isNotEmpty()) WeakVastuAuditEngine.renumberItems(initialItems) else emptyList(),
    )
  }
  var compassTarget by remember { mutableStateOf<VastuCheckedItem?>(null) }
  var pendingStairsItem by remember { mutableStateOf<VastuCheckedItem?>(null) }
  var pendingCornerGuideItem by remember { mutableStateOf<VastuCheckedItem?>(null) }
  var showOtherPopup by remember { mutableStateOf(false) }

  val measuredCount = checkedItems.count { it.degree != null }

  fun updateItem(updated: VastuCheckedItem) {
    checkedItems = WeakVastuAuditEngine.renumberItems(
      checkedItems.map { if (it.id == updated.id) updated else it },
    )
  }

  fun addItem(type: VastuItemType, customLabel: String = "") {
    if (!type.isRepeatable && checkedItems.any { it.type == type }) return
    val newItem = VastuCheckedItem(type = type, customLabel = customLabel)
    checkedItems = WeakVastuAuditEngine.renumberItems(checkedItems + newItem)
    if (type == VastuItemType.STAIRS) {
      pendingStairsItem = checkedItems.firstOrNull { it.id == newItem.id }
    } else if (type == VastuItemType.CORNER_EXTENDED || type == VastuItemType.CORNER_CUT) {
      pendingCornerGuideItem = checkedItems.firstOrNull { it.id == newItem.id }
    }
  }

  fun removeItem(id: String) {
    checkedItems = WeakVastuAuditEngine.renumberItems(checkedItems.filterNot { it.id == id })
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = MidnightSurface,
      border = BorderStroke(1.6.dp, ChampagneGold.copy(alpha = 0.75f)),
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 18.dp)
        .testTag("weak_vastu_checklist_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(max = 720.dp)
          .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        // Header
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Top,
        ) {
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = "Check Your Weak Vastu / कमजोर वास्तु जाँच",
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
              color = StarlightIvory,
            )
            Text(
              text = "Select items, take Green/Red accuracy compass degree, and generate 16-Direction & 32-Entry Report.\nवस्तुएँ चुनें, कम्पास से डिग्री लें और 16-दिशा व 32-द्वार रिपोर्ट बनाएं।",
              style = MaterialTheme.typography.labelSmall,
              color = StarlightMuted,
            )
          }
          IconButton(
            onClick = onDismiss,
            modifier = Modifier.testTag("weak_vastu_checklist_close_button"),
          ) {
            Icon(Icons.Default.Close, contentDescription = "Close checklist", tint = StarlightMuted)
          }
        }

        // Status pill
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = IndigoElevated,
          border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.45f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Checked: ${checkedItems.size} items · Measured: $measuredCount",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              color = ChampagneGold,
            )
            Text(
              text = if (measuredCount > 0) "Ready ✓" else "Add degree",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = if (measuredCount > 0) PaymentGreen else SquareCopper,
            )
          }
        }

        // Scrollable item list (includes Corner Extended & Corner Cut with animated guide)
        LazyColumn(
          modifier = Modifier
            .fillMaxWidth()
            .weight(1f),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(VastuItemType.entries, key = { it.name }) { itemType ->
            val matching = checkedItems.filter { it.type == itemType }
            val isChecked = matching.isNotEmpty()

            Surface(
              shape = RoundedCornerShape(14.dp),
              color = if (isChecked) Color(0xFFFFF8EC) else Color(0xFFF6F1E9),
              border = BorderStroke(
                width = if (isChecked) 1.6.dp else 1.dp,
                color = if (isChecked) ChampagneGold.copy(alpha = 0.85f) else CelestialOutline,
              ),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("vastu_type_card_${itemType.name}"),
            ) {
              Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("vastu_row_${itemType.name}")
                    .clickable {
                      if (itemType == VastuItemType.OTHER) {
                        showOtherPopup = true
                      } else if (!isChecked) {
                        addItem(itemType)
                      } else if (!itemType.isRepeatable) {
                        removeItem(matching.first().id)
                      }
                    },
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Checkbox(
                    checked = isChecked,
                    onCheckedChange = { wantChecked ->
                      when {
                        itemType == VastuItemType.OTHER -> showOtherPopup = true
                        wantChecked -> addItem(itemType)
                        else -> checkedItems = WeakVastuAuditEngine.renumberItems(
                          checkedItems.filterNot { it.type == itemType },
                        )
                      }
                    },
                    colors = CheckboxDefaults.colors(
                      checkedColor = ChampagneGold,
                      uncheckedColor = StarlightMuted,
                      checkmarkColor = Color.White,
                    ),
                  )
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = itemType.titleEn,
                      style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                      color = StarlightIvory,
                    )
                    Text(
                      text = itemType.titleHi,
                      style = MaterialTheme.typography.labelSmall,
                      color = StarlightMuted,
                    )
                  }
                  if (itemType.isRepeatable && (isChecked || itemType == VastuItemType.OTHER)) {
                    OutlinedButton(
                      onClick = {
                        if (itemType == VastuItemType.OTHER) {
                          showOtherPopup = true
                        } else {
                          addItem(itemType)
                        }
                      },
                      border = BorderStroke(1.dp, TrineTeal),
                      shape = RoundedCornerShape(8.dp),
                      contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                      modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("add_repeat_${itemType.name}"),
                    ) {
                      Icon(Icons.Default.Add, contentDescription = "Add another ${itemType.titleEn}", tint = TrineTeal, modifier = Modifier.size(16.dp))
                      Text("Add", color = TrineTeal, style = MaterialTheme.typography.labelSmall)
                    }
                  }
                }

                // Special inline guidance note for Main Entry, Water Tank, Generator, Stairs, Others
                if (itemType.guideNoteEn.isNotBlank() && isChecked) {
                  Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFFFF4E0),
                    border = BorderStroke(1.dp, Color(0xFFD97706)),
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                      verticalAlignment = Alignment.Top,
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      Icon(Icons.Default.Info, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(15.dp))
                      Text(
                        text = "${itemType.guideNoteEn}\n${itemType.guideNoteHi}",
                        style = MaterialTheme.typography.labelSmall.copy(lineHeight = 15.sp),
                        color = ChampagneGold,
                      )
                    }
                  }
                }

                // Each checked instance (supports Toilet 1, Toilet 2, ...)
                matching.forEach { instance ->
                  val zoneText = instance.degree?.let { d ->
                    val z = WeakVastuAuditEngine.zoneForDegree(d)
                    val gText = if (instance.type.isEntryGate) {
                      val g = WeakVastuAuditEngine.entryGateForDegree(d)
                      " · ${g.code} (${g.status.labelEn})"
                    } else ""
                    "${d.toInt()}° · ${z.code}$gText"
                  }
                  Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MidnightSurface,
                    border = BorderStroke(
                      1.dp,
                      when {
                        instance.degree == null -> SquareCopper.copy(alpha = 0.6f)
                        instance.accuracyIsGreen -> VastuGreen.copy(alpha = 0.8f)
                        else -> VastuRed.copy(alpha = 0.8f)
                      },
                    ),
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Column(
                      modifier = Modifier.padding(8.dp),
                      verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                      ) {
                        Column(modifier = Modifier.weight(1f)) {
                          Text(
                            text = instance.displayLabel,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = StarlightIvory,
                          )
                          if (zoneText != null) {
                            Text(
                              text = "$zoneText · ${if (instance.accuracyIsGreen) "GREEN Accurate" else "RED Low/Manual"}",
                              fontFamily = JetBrainsMonoFamily,
                              style = MaterialTheme.typography.labelSmall,
                              color = if (instance.accuracyIsGreen) PaymentGreen else SquareCopper,
                            )
                          } else {
                            Text(
                              text = "Degree not measured yet",
                              style = MaterialTheme.typography.labelSmall,
                              color = SquareCopper,
                            )
                          }
                        }
                        IconButton(
                          onClick = { removeItem(instance.id) },
                          modifier = Modifier.testTag("remove_vastu_item_${instance.id}"),
                        ) {
                          Icon(Icons.Default.Delete, contentDescription = "Remove ${instance.displayLabel}", tint = StarlightDim, modifier = Modifier.size(18.dp))
                        }
                      }

                      Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                      ) {
                        if (instance.type == VastuItemType.STAIRS) {
                          OutlinedButton(
                            onClick = { pendingStairsItem = instance },
                            border = BorderStroke(
                              1.dp,
                              when (instance.stairsDirection) {
                                StairsDirection.CLOCKWISE -> PaymentGreen
                                StairsDirection.ANTICLOCKWISE -> VastuRed
                                null -> SquareCopper
                              },
                            ),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier
                              .weight(1f)
                              .heightIn(min = 48.dp),
                          ) {
                            Icon(Icons.Default.Stairs, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.size(4.dp))
                            Text(
                              text = when (instance.stairsDirection) {
                                StairsDirection.CLOCKWISE -> "Clockwise"
                                StairsDirection.ANTICLOCKWISE -> "Anticlockwise"
                                null -> "Select Turn"
                              },
                              color = StarlightIvory,
                              style = MaterialTheme.typography.labelSmall,
                              maxLines = 1,
                            )
                          }
                        } else if (instance.type == VastuItemType.CORNER_EXTENDED || instance.type == VastuItemType.CORNER_CUT) {
                          OutlinedButton(
                            onClick = { pendingCornerGuideItem = instance },
                            border = BorderStroke(
                              1.dp,
                              if (instance.type == VastuItemType.CORNER_EXTENDED) Color(0xFF1565C0) else VastuRed,
                            ),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier
                              .weight(1f)
                              .heightIn(min = 48.dp)
                              .testTag("corner_guide_button_${instance.type.name}_${instance.instanceNumber}"),
                          ) {
                            Text(
                              text = "Animated Guide",
                              color = StarlightIvory,
                              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                              maxLines = 1,
                            )
                          }
                        }
                        Button(
                          onClick = { compassTarget = instance },
                          colors = ButtonDefaults.buttonColors(
                            containerColor = if (instance.degree != null && instance.accuracyIsGreen) VastuGreen else ChampagneGold,
                            contentColor = Color.White,
                          ),
                          shape = RoundedCornerShape(8.dp),
                          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                          modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("measure_degree_${instance.type.name}_${instance.instanceNumber}"),
                        ) {
                          Icon(Icons.Default.Explore, contentDescription = null, modifier = Modifier.size(16.dp))
                          Spacer(modifier = Modifier.size(4.dp))
                          Text(
                            text = if (instance.degree != null) "Re-measure" else "Compass Degree",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                          )
                        }
                      }
                    }
                  }
                }
              }
            }
          }
        }

        HorizontalDivider(color = CelestialOutline.copy(alpha = 0.5f))

        Button(
          onClick = {
            if (measuredCount == 0) {
              Toast.makeText(context, "Please check at least one item and capture its compass degree.", Toast.LENGTH_SHORT).show()
            } else {
              onGenerateReport(checkedItems.filter { it.degree != null })
            }
          },
          enabled = measuredCount > 0,
          colors = ButtonDefaults.buttonColors(
            containerColor = VastuGreen,
            contentColor = Color.White,
            disabledContainerColor = IndigoElevated,
            disabledContentColor = StarlightDim,
          ),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("generate_weak_vastu_report_button"),
        ) {
          Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.size(6.dp))
          Text(
            text = "Generate 16-Zone & 32-Entry Vastu Report ($measuredCount)",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
          )
        }
      }
    }
  }

  // Live Green/Red accuracy Compass capture popup
  compassTarget?.let { target ->
    VastuItemCompassDialog(
      item = target,
      onDegreeCaptured = { deg, isGreen, accLabel ->
        updateItem(
          target.copy(
            degree = deg,
            accuracyIsGreen = isGreen,
            accuracyLabel = accLabel,
          ),
        )
        compassTarget = null
      },
      onDismiss = { compassTarget = null },
    )
  }

  // Animated Stairs Clockwise / Anticlockwise popup
  pendingStairsItem?.let { stairsItem ->
    StairsDirectionPopup(
      itemLabel = stairsItem.displayLabel,
      currentSelection = stairsItem.stairsDirection,
      onSelect = { dir ->
        updateItem(stairsItem.copy(stairsDirection = dir))
        pendingStairsItem = null
      },
      onDismiss = { pendingStairsItem = null },
    )
  }

  // Animated Corner Extended / Corner Cut visual guide popup
  pendingCornerGuideItem?.let { cornerItem ->
    VastuCornerGuideDialog(
      initialType = cornerItem.type,
      itemLabel = cornerItem.displayLabel,
      onUsePresetDegree = { preset ->
        updateItem(
          cornerItem.copy(
            degree = preset.centerDegree,
            accuracyIsGreen = true,
            accuracyLabel = "Guide Preset (${preset.code})",
          ),
        )
        pendingCornerGuideItem = null
      },
      onOpenLiveCompass = {
        pendingCornerGuideItem = null
        compassTarget = cornerItem
      },
      onDismiss = { pendingCornerGuideItem = null },
    )
  }

  // Others "Please specify" popup
  if (showOtherPopup) {
    OtherVastuItemPopup(
      onAdd = { label ->
        addItem(VastuItemType.OTHER, customLabel = label)
        showOtherPopup = false
      },
      onDismiss = { showOtherPopup = false },
    )
  }
}

/**
 * Live SensorManager Compass capture popup showing:
 * - Green ring when High/Medium accuracy AND device is level (flat)
 * - Red ring when Low/Unreliable accuracy OR tilted
 * - Real-time 16-zone & (for entry gates) 32-pada result
 * - Optional manual degree entry if physical compass is already used
 */
@Composable
fun VastuItemCompassDialog(
  item: VastuCheckedItem,
  onDegreeCaptured: (degree: Float, isGreenAccuracy: Boolean, accuracyLabel: String) -> Unit,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val view = LocalView.current
  var azimuth by remember { mutableFloatStateOf(item.degree ?: 0f) }
  var pitch by remember { mutableFloatStateOf(0f) }
  var roll by remember { mutableFloatStateOf(0f) }
  var sensorAccuracy by remember { mutableIntStateOf(SensorManager.SENSOR_STATUS_UNRELIABLE) }
  var hasSensor by remember { mutableStateOf(true) }
  var manualInput by remember { mutableStateOf(item.degree?.toInt()?.toString().orEmpty()) }

  DisposableEffect(context, view) {
    val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    val rotationSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    val accelSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    val magSensor = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

    if (rotationSensor == null && (accelSensor == null || magSensor == null)) {
      hasSensor = false
      return@DisposableEffect onDispose {}
    }

    val rotationMatrix = FloatArray(9)
    val remappedMatrix = FloatArray(9)
    val orientation = FloatArray(3)
    val gravity = FloatArray(3)
    val geomagnetic = FloatArray(3)
    var hasGravity = false
    var hasMag = false

    val listener = object : SensorEventListener {
      override fun onSensorChanged(event: SensorEvent) {
        val updated = when (event.sensor.type) {
          Sensor.TYPE_ROTATION_VECTOR -> {
            SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
            true
          }
          Sensor.TYPE_ACCELEROMETER -> {
            System.arraycopy(event.values, 0, gravity, 0, 3)
            hasGravity = true
            hasMag && SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)
          }
          Sensor.TYPE_MAGNETIC_FIELD -> {
            System.arraycopy(event.values, 0, geomagnetic, 0, 3)
            hasMag = true
            hasGravity && SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)
          }
          else -> false
        }
        if (updated) {
          val rotation = view.display?.rotation ?: Surface.ROTATION_0
          val (axisX, axisY) = when (rotation) {
            Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
            Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
            Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
            else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
          }
          SensorManager.remapCoordinateSystem(rotationMatrix, axisX, axisY, remappedMatrix)
          SensorManager.getOrientation(remappedMatrix, orientation)
          azimuth = WeakVastuAuditEngine.normalizeDegree(Math.toDegrees(orientation[0].toDouble()).toFloat())
          pitch = Math.toDegrees(orientation[1].toDouble()).toFloat()
          roll = Math.toDegrees(orientation[2].toDouble()).toFloat()
        }
      }

      override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        if (sensor?.type == Sensor.TYPE_ROTATION_VECTOR || sensor?.type == Sensor.TYPE_MAGNETIC_FIELD) {
          sensorAccuracy = accuracy
        }
      }
    }

    if (rotationSensor != null) {
      sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
    } else {
      sensorManager.registerListener(listener, accelSensor, SensorManager.SENSOR_DELAY_UI)
      sensorManager.registerListener(listener, magSensor, SensorManager.SENSOR_DELAY_UI)
    }
    onDispose { sensorManager.unregisterListener(listener) }
  }

  val isBalanced = abs(pitch) <= 12f && abs(roll) <= 12f
  val isAccGood = hasSensor && (
    sensorAccuracy == SensorManager.SENSOR_STATUS_ACCURACY_HIGH ||
      sensorAccuracy == SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM
    )
  val isGreen = isAccGood && isBalanced
  val accLabel = when {
    !hasSensor -> "No Magnetometer (Use Manual Degree)"
    isGreen -> "GREEN · Accurate & Level"
    !isAccGood -> "RED · Low Accuracy (Move Phone in Figure-8)"
    else -> "RED · Keep Phone Flat (Tilt ${pitch.toInt()}°/${roll.toInt()}°)"
  }
  val liveZone = WeakVastuAuditEngine.zoneForDegree(azimuth)
  val liveGate = if (item.type.isEntryGate) WeakVastuAuditEngine.entryGateForDegree(azimuth) else null

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = MidnightSurface,
      border = BorderStroke(2.dp, if (isGreen) VastuGreen else VastuRed),
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp)
        .testTag("vastu_item_compass_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Compass · ${item.displayLabel}",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = StarlightIvory,
            )
            Text(
              text = item.type.titleHi,
              style = MaterialTheme.typography.labelSmall,
              color = StarlightMuted,
            )
          }
          IconButton(onClick = onDismiss) {
            Icon(Icons.Default.Close, contentDescription = "Close compass", tint = StarlightMuted)
          }
        }

        if (item.type.guideNoteEn.isNotBlank()) {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFFFFF4E0),
            border = BorderStroke(1.dp, Color(0xFFD97706)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = "${item.type.guideNoteEn}\n${item.type.guideNoteHi}",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
              color = ChampagneGold,
              modifier = Modifier.padding(10.dp),
            )
          }
        }

        // Green/Red Accuracy Status Banner
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = if (isGreen) VastuGreenBg else VastuRedBg,
          border = BorderStroke(1.4.dp, if (isGreen) VastuGreen else VastuRed),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = accLabel,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = if (isGreen) VastuGreen else VastuRed,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
          )
        }

        // Live Compass Ring Dial
        Box(
          modifier = Modifier.size(180.dp),
          contentAlignment = Alignment.Center,
        ) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.minDimension / 2f - 10.dp.toPx()
            val center = Offset(size.width / 2f, size.height / 2f)
            val ringColor = if (isGreen) VastuGreen else VastuRed
            drawCircle(color = Color(0xFFFFFBF2), radius = radius, center = center)
            drawCircle(color = ringColor, radius = radius, center = center, style = Stroke(width = 6.dp.toPx()))
            for (deg in 0 until 360 step 30) {
              val rad = Math.toRadians((deg - azimuth - 90f).toDouble())
              val inner = radius - if (deg % 90 == 0) 16.dp.toPx() else 9.dp.toPx()
              drawLine(
                color = if (deg == 0) VastuRed else StarlightMuted,
                start = Offset(center.x + (inner * cos(rad)).toFloat(), center.y + (inner * sin(rad)).toFloat()),
                end = Offset(center.x + ((radius - 3.dp.toPx()) * cos(rad)).toFloat(), center.y + ((radius - 3.dp.toPx()) * sin(rad)).toFloat()),
                strokeWidth = if (deg % 90 == 0) 3.dp.toPx() else 1.5.dp.toPx(),
                cap = StrokeCap.Round,
              )
            }
            // Fixed top pointer
            drawLine(
              color = ringColor,
              start = Offset(center.x, center.y - radius - 8.dp.toPx()),
              end = Offset(center.x, center.y - radius + 14.dp.toPx()),
              strokeWidth = 5.dp.toPx(),
              cap = StrokeCap.Round,
            )
          }
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = "${azimuth.toInt()}°",
              fontFamily = JetBrainsMonoFamily,
              style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
              color = StarlightIvory,
            )
            Text(
              text = "${liveZone.code} · ${liveZone.nameEn}",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = ChampagneGold,
              textAlign = TextAlign.Center,
            )
            liveGate?.let { g ->
              Text(
                text = "${g.code} ${g.deityEn}",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (g.status == GateStatus.AUSPICIOUS) PaymentGreen else SquareCopper,
              )
            }
          }
        }

        Button(
          onClick = {
            onDegreeCaptured(azimuth, isGreen, accLabel)
          },
          colors = ButtonDefaults.buttonColors(
            containerColor = if (isGreen) VastuGreen else VastuRed,
            contentColor = Color.White,
          ),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("capture_live_compass_degree_button"),
        ) {
          Text(
            text = if (isGreen) {
              "Save Accurate Reading (${azimuth.toInt()}° · GREEN)"
            } else {
              "Capture Anyway (${azimuth.toInt()}° · RED)"
            },
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
          )
        }

        HorizontalDivider(color = CelestialOutline.copy(alpha = 0.4f))

        // Manual compass degree entry fallback (e.g., from physical compass)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          OutlinedTextField(
            value = manualInput,
            onValueChange = { manualInput = it.filter { c -> c.isDigit() || c == '.' }.take(5) },
            label = { Text("Or enter degree (0–359°)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = ChampagneGold,
              unfocusedBorderColor = CelestialOutline,
              focusedTextColor = StarlightIvory,
              unfocusedTextColor = StarlightIvory,
            ),
            modifier = Modifier.weight(1f),
          )
          OutlinedButton(
            onClick = {
              val parsed = manualInput.toFloatOrNull()
              if (parsed == null || parsed < 0f || parsed >= 360f) {
                Toast.makeText(context, "Enter a valid degree from 0 to 359", Toast.LENGTH_SHORT).show()
              } else {
                onDegreeCaptured(parsed, true, "Manual Physical Compass (0–359°)")
              }
            },
            border = BorderStroke(1.dp, ChampagneGold),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.heightIn(min = 48.dp),
          ) {
            Text("Use", color = ChampagneGold)
          }
        }
      }
    }
  }
}

/**
 * Animated popup guiding the user to choose Clockwise vs Anticlockwise staircase rotation
 * while ascending from the lower floor to the upper floor.
 */
@Composable
fun StairsDirectionPopup(
  itemLabel: String,
  currentSelection: StairsDirection?,
  onSelect: (StairsDirection) -> Unit,
  onDismiss: () -> Unit,
) {
  val transition = rememberInfiniteTransition(label = "stairs_anim")
  val progress by transition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 2200, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "stairs_dot",
  )

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = MidnightSurface,
      border = BorderStroke(1.6.dp, ChampagneGold),
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp)
        .testTag("stairs_direction_popup"),
    ) {
      Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = "$itemLabel: Clockwise or Anticlockwise?",
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = StarlightIvory,
        )
        Text(
          text = "Imagine climbing UP from the bottom step to the top step. Watch the animated dot below and tap the matching turn:",
          style = MaterialTheme.typography.labelSmall,
          color = StarlightMuted,
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          StairsOptionCard(
            title = "Clockwise",
            subtitle = "Right Turn ↑ (Auspicious)",
            color = VastuGreen,
            bgColor = VastuGreenBg,
            clockwise = true,
            progress = progress,
            selected = currentSelection == StairsDirection.CLOCKWISE,
            onClick = { onSelect(StairsDirection.CLOCKWISE) },
            modifier = Modifier
              .weight(1f)
              .testTag("stairs_option_clockwise"),
          )
          StairsOptionCard(
            title = "Anticlockwise",
            subtitle = "Left Turn ↑ (Needs Remedy)",
            color = VastuRed,
            bgColor = VastuRedBg,
            clockwise = false,
            progress = progress,
            selected = currentSelection == StairsDirection.ANTICLOCKWISE,
            onClick = { onSelect(StairsDirection.ANTICLOCKWISE) },
            modifier = Modifier
              .weight(1f)
              .testTag("stairs_option_anticlockwise"),
          )
        }

        OutlinedButton(
          onClick = onDismiss,
          border = BorderStroke(1.dp, CelestialOutline),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        ) {
          Text("Cancel", color = StarlightMuted)
        }
      }
    }
  }
}

@Composable
private fun StairsOptionCard(
  title: String,
  subtitle: String,
  color: Color,
  bgColor: Color,
  clockwise: Boolean,
  progress: Float,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = bgColor,
    border = BorderStroke(if (selected) 2.5.dp else 1.2.dp, color),
    modifier = modifier
      .clip(RoundedCornerShape(14.dp))
      .clickable(onClick = onClick),
  ) {
    Column(
      modifier = Modifier.padding(10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Canvas(modifier = Modifier.size(96.dp)) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val r = size.minDimension / 2f - 10.dp.toPx()
        // Outer arc showing staircase curve
        val startAngle = 150f
        val sweep = if (clockwise) 240f else -240f
        drawArc(
          color = color.copy(alpha = 0.25f),
          startAngle = startAngle,
          sweepAngle = sweep,
          useCenter = false,
          topLeft = Offset(center.x - r, center.y - r),
          size = Size(r * 2f, r * 2f),
          style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round),
        )
        // Step ticks
        for (i in 0..8) {
          val t = i / 8f
          val a = Math.toRadians((startAngle + sweep * t).toDouble())
          val p1 = Offset(center.x + ((r - 7.dp.toPx()) * cos(a)).toFloat(), center.y + ((r - 7.dp.toPx()) * sin(a)).toFloat())
          val p2 = Offset(center.x + ((r + 7.dp.toPx()) * cos(a)).toFloat(), center.y + ((r + 7.dp.toPx()) * sin(a)).toFloat())
          drawLine(color = color.copy(alpha = 0.65f), start = p1, end = p2, strokeWidth = 2.dp.toPx())
        }
        // Moving dot climbing upward
        val dotAngle = (startAngle + sweep * progress) * (PI / 180.0)
        val dotPos = Offset(
          center.x + (r * cos(dotAngle)).toFloat(),
          center.y + (r * sin(dotAngle)).toFloat(),
        )
        drawCircle(color = color, radius = 7.dp.toPx(), center = dotPos)
        drawCircle(color = Color.White, radius = 3.dp.toPx(), center = dotPos)
      }
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
        color = color,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.labelSmall,
        color = color,
        textAlign = TextAlign.Center,
      )
    }
  }
}

@Composable
fun OtherVastuItemPopup(
  onAdd: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  var text by remember { mutableStateOf("") }
  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = MidnightSurface,
      border = BorderStroke(1.5.dp, ChampagneGold),
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 18.dp)
        .testTag("other_vastu_item_popup"),
    ) {
      Column(
        modifier = Modifier.padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = "Others — Please Specify",
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = StarlightIvory,
        )
        Text(
          text = "कृपया अन्य वस्तु या स्थान का नाम लिखें",
          style = MaterialTheme.typography.labelSmall,
          color = StarlightMuted,
        )
        OutlinedTextField(
          value = text,
          onValueChange = { text = it },
          label = { Text("Item name (e.g., Tank, Locker)", maxLines = 1) },
          singleLine = true,
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = ChampagneGold,
            unfocusedBorderColor = CelestialOutline,
            focusedTextColor = StarlightIvory,
            unfocusedTextColor = StarlightIvory,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("other_vastu_item_input"),
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedButton(
            onClick = onDismiss,
            border = BorderStroke(1.dp, CelestialOutline),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
          ) {
            Text("Cancel", color = StarlightMuted)
          }
          Button(
            onClick = { onAdd(text.trim()) },
            enabled = text.trim().length >= 2,
            colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Color.White),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .weight(1.2f)
              .heightIn(min = 48.dp)
              .testTag("other_vastu_item_add_button"),
          ) {
            Text("Add Item")
          }
        }
      }
    }
  }
}
