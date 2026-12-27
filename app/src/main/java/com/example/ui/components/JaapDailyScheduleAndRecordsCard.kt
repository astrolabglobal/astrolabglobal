package com.example.ui.components

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.jaap.JaapReminderHelper
import com.example.jaap.JaapSessionRecord
import com.example.jaap.JaapSlot
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted

private val ActiveGreen = Color(0xFF1B8A4E)
private val ActiveGreenBright = Color(0xFF69F0AE)
private val SlotGold = Color(0xFFFFD54F)
private val SlotEvening = Color(0xFF90CAF9)

@Composable
fun JaapDailyReminderScheduleCard(
  isClientDurationActive: Boolean,
  isParentMode: Boolean,
  remindersEnabled: Boolean,
  activeSlot: JaapSlot,
  clientName: String,
  onSelectSlot: (JaapSlot) -> Unit,
  onToggleReminders: (Boolean) -> Unit,
  onOpenSlotSession: (JaapSlot) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val effectiveActive = isClientDurationActive || isParentMode

  val notifPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission(),
  ) { granted ->
    if (granted) {
      onToggleReminders(true)
      Toast.makeText(
        context,
        "Daily 9:00 AM & 7:00 PM Jaap link reminders activated!",
        Toast.LENGTH_SHORT,
      ).show()
    } else {
      Toast.makeText(
        context,
        "Notification permission denied. Enable notifications in Settings to receive 9 AM & 7 PM Jaap links.",
        Toast.LENGTH_LONG,
      ).show()
    }
  }

  val shareSlotLinkOnWhatsApp: (JaapSlot) -> Unit = { slot ->
    val msg = JaapReminderHelper.buildJaapWhatsAppShareMessage(clientName = clientName, slot = slot)
    val sendIntent = Intent(Intent.ACTION_VIEW).apply {
      data = Uri.parse("https://wa.me/?text=${Uri.encode(msg)}")
    }
    runCatching {
      context.startActivity(sendIntent)
    }.onFailure {
      val fallback = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, msg)
      }
      runCatching { context.startActivity(Intent.createChooser(fallback, "Share Jaap Link")) }
    }
  }

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .testTag("jaap_daily_reminder_card"),
    shape = RoundedCornerShape(18.dp),
    color = if (effectiveActive) Color(0xFF0E2A22) else MidnightSurface,
    border = BorderStroke(
      width = 1.5.dp,
      color = if (effectiveActive) ActiveGreenBright else SlotGold.copy(alpha = 0.55f),
    ),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = if (remindersEnabled && effectiveActive) Icons.Default.NotificationsActive else Icons.Default.Alarm,
            contentDescription = null,
            tint = if (effectiveActive) ActiveGreenBright else SlotGold,
            modifier = Modifier.size(22.dp),
          )
          Column {
            Text(
              text = "Daily Jaap Link · 9:00 AM & 7:00 PM",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
              color = StarlightIvory,
            )
            Text(
              text = if (isParentMode) {
                "Admin Mode · Preview & share daily client Jaap links"
              } else if (isClientDurationActive) {
                "ACTIVE package duration · Daily reminders scheduled"
              } else {
                "Activates automatically when your package duration is active"
              },
              style = MaterialTheme.typography.labelSmall,
              color = if (effectiveActive) ActiveGreenBright else SlotGold,
            )
          }
        }
        Switch(
          checked = remindersEnabled && effectiveActive,
          onCheckedChange = { checked ->
            if (!effectiveActive) {
              Toast.makeText(
                context,
                "Daily 9 AM & 7 PM Jaap links start automatically once your package duration is activated.",
                Toast.LENGTH_LONG,
              ).show()
              return@Switch
            }
            if (checked && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
              val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
              ) == PackageManager.PERMISSION_GRANTED
              if (!granted) {
                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                return@Switch
              }
            }
            onToggleReminders(checked)
          },
          colors = SwitchDefaults.colors(
            checkedThumbColor = Color.White,
            checkedTrackColor = ActiveGreen,
          ),
          modifier = Modifier.testTag("jaap_daily_reminder_switch"),
        )
      }

      if (!remindersEnabled && effectiveActive) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(Icons.Default.NotificationsOff, contentDescription = null, tint = SlotGold, modifier = Modifier.size(16.dp))
          Text(
            text = "Daily 9 AM & 7 PM alerts are currently paused. Toggle on above to resume.",
            style = MaterialTheme.typography.labelSmall,
            color = SlotGold,
          )
        }
      }

      // 9:00 AM & 7:00 PM direct slot buttons
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        JaapSlotActionButton(
          slot = JaapSlot.MORNING_9AM,
          selected = activeSlot == JaapSlot.MORNING_9AM,
          icon = { Icon(Icons.Default.WbSunny, contentDescription = null, modifier = Modifier.size(16.dp)) },
          accent = SlotGold,
          onClick = {
            onSelectSlot(JaapSlot.MORNING_9AM)
            onOpenSlotSession(JaapSlot.MORNING_9AM)
          },
          modifier = Modifier
            .weight(1f)
            .testTag("jaap_slot_9am_button"),
        )
        JaapSlotActionButton(
          slot = JaapSlot.EVENING_7PM,
          selected = activeSlot == JaapSlot.EVENING_7PM,
          icon = { Icon(Icons.Default.WbTwilight, contentDescription = null, modifier = Modifier.size(16.dp)) },
          accent = SlotEvening,
          onClick = {
            onSelectSlot(JaapSlot.EVENING_7PM)
            onOpenSlotSession(JaapSlot.EVENING_7PM)
          },
          modifier = Modifier
            .weight(1f)
            .testTag("jaap_slot_7pm_button"),
        )
      }

      // Share 9 AM / 7 PM Jaap Link via WhatsApp
      OutlinedButton(
        onClick = { shareSlotLinkOnWhatsApp(activeSlot.takeIf { it != JaapSlot.SELF_PRACTICE } ?: JaapSlot.MORNING_9AM) },
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, ActiveGreenBright.copy(alpha = 0.7f)),
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 48.dp)
          .testTag("jaap_share_daily_link_button"),
      ) {
        Icon(Icons.Default.Share, contentDescription = null, tint = ActiveGreenBright, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(
          text = "Share Daily Jaap Link (${if (activeSlot == JaapSlot.EVENING_7PM) "7:00 PM" else "9:00 AM"}) on WhatsApp",
          color = ActiveGreenBright,
          style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
          textAlign = TextAlign.Center,
        )
      }
    }
  }
}

@Composable
private fun JaapSlotActionButton(
  slot: JaapSlot,
  selected: Boolean,
  icon: @Composable () -> Unit,
  accent: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Button(
    onClick = onClick,
    colors = ButtonDefaults.buttonColors(
      containerColor = if (selected) accent else Color(0xFF1A2444),
      contentColor = if (selected) Color(0xFF0E1428) else accent,
    ),
    shape = RoundedCornerShape(12.dp),
    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
    modifier = modifier.heightIn(min = 48.dp),
  ) {
    icon()
    Spacer(Modifier.width(4.dp))
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text(
        text = if (slot == JaapSlot.MORNING_9AM) "9:00 AM Jaap" else "7:00 PM Jaap",
        fontSize = 11.sp,
        fontWeight = FontWeight.ExtraBold,
      )
      Text(
        text = slot.labelHi,
        fontSize = 9.sp,
      )
    }
  }
}

@Composable
fun JaapSavedRecordsSection(
  records: List<JaapSessionRecord>,
  onDeleteRecord: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val totalSessions = records.size
  val totalChants = records.sumOf { it.chantCount }
  val slot9AmCount = records.count { it.slot == JaapSlot.MORNING_9AM }
  val slot7PmCount = records.count { it.slot == JaapSlot.EVENING_7PM }

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .testTag("jaap_saved_records_section"),
    shape = RoundedCornerShape(18.dp),
    color = MidnightSurface,
    border = BorderStroke(1.3.dp, ChampagneGold.copy(alpha = 0.65f)),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(Icons.Default.History, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(20.dp))
        Column {
          Text(
            text = "Saved Jaap Records / आपका पूर्ण जाप रिकॉर्ड",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = StarlightIvory,
          )
          Text(
            text = "All 9:00 AM, 7:00 PM & 108 Hand-Count sessions saved here automatically",
            style = MaterialTheme.typography.labelSmall,
            color = StarlightMuted,
          )
        }
      }

      // Summary KPI row
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        JaapStatChip("Sessions", totalSessions.toString(), ChampagneGold, Modifier.weight(1f))
        JaapStatChip("Chants", totalChants.toString(), ActiveGreenBright, Modifier.weight(1f))
        JaapStatChip("9 AM", slot9AmCount.toString(), SlotGold, Modifier.weight(1f))
        JaapStatChip("7 PM", slot7PmCount.toString(), SlotEvening, Modifier.weight(1f))
      }

      if (records.isEmpty()) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = Color(0xFF141C3A),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "No Jaap sessions saved yet. Complete any Guided Jaap or tap 'Save' in the 108 Hand-Count tutorial to build your full record.",
            style = MaterialTheme.typography.bodySmall,
            color = StarlightMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(12.dp),
          )
        }
      } else {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          records.take(30).forEach { rec ->
            val badgeColor = when (rec.slot) {
              JaapSlot.MORNING_9AM -> SlotGold
              JaapSlot.EVENING_7PM -> SlotEvening
              JaapSlot.SELF_PRACTICE -> ActiveGreenBright
            }
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = Color(0xFF141C3A),
              border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.42f)),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("jaap_record_item_${rec.id}"),
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Default.CheckCircle,
                  contentDescription = null,
                  tint = if (rec.completed) ActiveGreenBright else SlotGold,
                  modifier = Modifier.size(18.dp),
                )
                Column(
                  modifier = Modifier.weight(1f),
                  verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Text(
                      text = rec.slot.labelEn,
                      fontSize = 10.sp,
                      fontWeight = FontWeight.ExtraBold,
                      color = badgeColor,
                    )
                    Text(
                      text = rec.religionName,
                      fontSize = 10.sp,
                      color = StarlightMuted,
                    )
                  }
                  Text(
                    text = rec.sessionTitle,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = StarlightIvory,
                  )
                  Text(
                    text = "${rec.formattedDateTime()} · ${rec.chantCount} chants · ${rec.formattedDuration()}",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 10.sp,
                    color = StarlightMuted,
                  )
                }
                IconButton(
                  onClick = { onDeleteRecord(rec.id) },
                  modifier = Modifier.testTag("delete_jaap_record_${rec.id}"),
                ) {
                  Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Delete Jaap record",
                    tint = StarlightMuted,
                    modifier = Modifier.size(18.dp),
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

@Composable
private fun JaapStatChip(
  label: String,
  value: String,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = Color(0xFF141C3A),
    border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = value,
        fontFamily = JetBrainsMonoFamily,
        fontSize = 14.sp,
        fontWeight = FontWeight.ExtraBold,
        color = accent,
      )
      Text(
        text = label,
        fontSize = 9.sp,
        color = StarlightMuted,
      )
    }
  }
}
