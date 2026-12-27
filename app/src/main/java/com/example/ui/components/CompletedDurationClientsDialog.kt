package com.example.ui.components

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.astrology.ClientDurationStatusHelper
import com.example.astrology.CompletedDurationClientItem
import com.example.astrology.SolutionClockCalculator
import com.example.ui.theme.CelestialOutline
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.IndigoElevated
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.PaymentGreen
import com.example.ui.theme.SquareCopper
import com.example.ui.theme.SquareCopperContainer
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted

/**
 * Time-based Master DB dialog listing clients whose package duration has completed,
 * showing the exact label creation serial number, checklist selection, PDF/Word/Excel export,
 * WhatsApp 1–2 day deactivation notice, and "Remedies Stopped" button
 * (ending WhatsApp message with "MAY GOD BLESS You,Your Family & Home in your future life").
 */
@Composable
fun CompletedDurationClientsDialog(
  items: List<CompletedDurationClientItem>,
  onMarkRemediesStopped: (CompletedDurationClientItem) -> Unit,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  var checkedIds by remember(items) { mutableStateOf<Set<Long>>(emptySet()) }
  var showExportDialog by remember { mutableStateOf(false) }
  val allChecked = items.isNotEmpty() && checkedIds.size == items.size
  val exportItems = remember(items, checkedIds) {
    if (checkedIds.isEmpty()) items else items.filter { it.entry.id in checkedIds }
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = MidnightSurface,
      border = BorderStroke(1.5.dp, SquareCopper.copy(alpha = 0.8f)),
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 22.dp)
        .testTag("completed_duration_clients_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(Icons.Default.EventBusy, contentDescription = null, tint = SquareCopper, modifier = Modifier.size(24.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Completed Duration Clients (${items.size})",
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
              color = StarlightIvory,
            )
            Text(
              text = "Label Sr. No. shown · Check records to download list or send WhatsApp notices",
              style = MaterialTheme.typography.labelSmall,
              color = StarlightMuted,
            )
          }
          IconButton(onClick = onDismiss) {
            Icon(Icons.Default.Close, contentDescription = "Close completed clients", tint = StarlightMuted)
          }
        }

        if (items.isNotEmpty()) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            TextButton(
              onClick = {
                checkedIds = if (allChecked) emptySet() else items.map { it.entry.id }.toSet()
              },
              modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("completed_clients_select_all_button"),
            ) {
              Text(
                text = if (allChecked) "Clear All" else "Select All (${items.size})",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = ChampagneGold,
              )
            }
            Button(
              onClick = { showExportDialog = true },
              colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Color(0xFF1F160C)),
              shape = RoundedCornerShape(10.dp),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
              modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("download_completed_clients_button"),
            ) {
              Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(17.dp))
              Spacer(modifier = Modifier.size(4.dp))
              Text(
                text = if (checkedIds.isEmpty()) "Download All (${items.size})" else "Download (${exportItems.size})",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              )
            }
          }
        }

        if (items.isEmpty()) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = IndigoElevated,
            border = BorderStroke(1.dp, CelestialOutline),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = "No clients have completed their package duration yet.",
              style = MaterialTheme.typography.bodySmall,
              color = StarlightMuted,
              modifier = Modifier.padding(16.dp),
            )
          }
        } else {
          LazyColumn(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(max = 500.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            items(items, key = { it.entry.id }) { item ->
              val waPhone = item.entry.whatsappNumber.ifBlank { item.entry.phoneNumber }
              val isChecked = item.entry.id in checkedIds
              val serialLabel = item.labelSerialNo?.let { "Label Sr #$it" } ?: "Sr #—"
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (item.isRemediesStopped) SquareCopperContainer else IndigoElevated,
                border = BorderStroke(
                  if (isChecked) 1.8.dp else 1.2.dp,
                  when {
                    isChecked -> PaymentGreen
                    item.isRemediesStopped -> SquareCopper
                    else -> ChampagneGold.copy(alpha = 0.6f)
                  },
                ),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("completed_client_row_${item.entry.id}"),
              ) {
                Column(
                  modifier = Modifier.padding(10.dp),
                  verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Checkbox(
                      checked = isChecked,
                      onCheckedChange = { checked ->
                        checkedIds = if (checked) checkedIds + item.entry.id else checkedIds - item.entry.id
                      },
                      colors = CheckboxDefaults.colors(
                        checkedColor = PaymentGreen,
                        uncheckedColor = ChampagneGold,
                      ),
                      modifier = Modifier.testTag("completed_client_checkbox_${item.entry.id}"),
                    )
                    Surface(
                      shape = RoundedCornerShape(6.dp),
                      color = Color(0xFF7A5230),
                      modifier = Modifier.testTag("completed_client_label_sr_${item.entry.id}"),
                    ) {
                      Text(
                        text = serialLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color(0xFFFFF3E0),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                      )
                    }
                    Text(
                      text = item.entry.personName,
                      style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                      color = StarlightIvory,
                      modifier = Modifier
                        .weight(1f)
                        .padding(start = 4.dp),
                    )
                    Surface(
                      shape = RoundedCornerShape(6.dp),
                      color = if (item.isRemediesStopped) SquareCopper else ChampagneGold,
                    ) {
                      Text(
                        text = if (item.isRemediesStopped) "REMEDIES STOPPED" else "DURATION ENDED",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                      )
                    }
                  }
                  Text(
                    text = "${item.groupId} · ${item.entry.packageTitle} (${item.entry.durationDays}d)",
                    style = MaterialTheme.typography.labelSmall,
                    color = ChampagneGold,
                  )
                  Text(
                    text = "Completed: ${SolutionClockCalculator.formatDateTime(item.expiresAtMillis)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = StarlightMuted,
                  )
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    OutlinedButton(
                      onClick = {
                        launchWhatsApp(
                          context,
                          waPhone,
                          ClientDurationStatusHelper.buildExpiryNoticeWhatsAppMessage(item),
                        )
                      },
                      border = BorderStroke(1.dp, PaymentGreen),
                      shape = RoundedCornerShape(10.dp),
                      contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                      modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("expiry_notice_wa_button_${item.entry.id}"),
                    ) {
                      Icon(Icons.Default.Chat, contentDescription = null, tint = PaymentGreen, modifier = Modifier.size(16.dp))
                      Spacer(modifier = Modifier.size(4.dp))
                      Text("WA: 1–2d Notice", style = MaterialTheme.typography.labelSmall, color = PaymentGreen, maxLines = 1)
                    }
                    Button(
                      onClick = {
                        onMarkRemediesStopped(item)
                        launchWhatsApp(
                          context,
                          waPhone,
                          ClientDurationStatusHelper.buildRemediesStoppedWhatsAppMessage(item),
                        )
                      },
                      colors = ButtonDefaults.buttonColors(
                        containerColor = SquareCopper,
                        contentColor = Color.White,
                      ),
                      shape = RoundedCornerShape(10.dp),
                      contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                      modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("remedies_stopped_button_${item.entry.id}"),
                    ) {
                      Icon(Icons.Default.Block, contentDescription = null, modifier = Modifier.size(16.dp))
                      Spacer(modifier = Modifier.size(4.dp))
                      Text("Remedies Stopped", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }

  if (showExportDialog) {
    val payload = remember(exportItems) {
      ClientDurationStatusHelper.buildCompletedClientsExportPayload(exportItems)
    }
    ExportFormatDialog(
      dialogTitle = "Download Completed Duration List",
      payload = payload,
      onDismiss = { showExportDialog = false },
    )
  }
}

/**
 * Reusable bilingual popup shown to a client when their package duration has finished
 * and they tap to view generated Kundli/Vastu reports, Daily Jaap, or Palmistry.
 */
@Composable
fun PackageDurationFinishedDialog(
  featureLabel: String = "Kundli / Vastu generated reports",
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = MidnightSurface,
    titleContentColor = StarlightIvory,
    textContentColor = StarlightMuted,
    modifier = Modifier.testTag("package_duration_finished_dialog"),
    icon = {
      Icon(
        imageVector = Icons.Default.Lock,
        contentDescription = "Package duration finished",
        tint = SquareCopper,
        modifier = Modifier.size(30.dp),
      )
    },
    title = {
      Text(
        text = "Your package duration is finished",
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "Your package duration is finished. Access to $featureLabel (as well as Daily Jaap and Palmistry) has been deactivated. You can still view your basic Kundli chart. Renew a package to reactivate.",
          style = MaterialTheme.typography.bodySmall,
          color = StarlightIvory,
        )
        Text(
          text = "आपके पैकेज की अवधि समाप्त हो गई है। $featureLabel (तथा दैनिक जाप और हस्तरेखा सुविधा) निष्क्रिय कर दी गई है। आप अपनी मूल कुंडली देख सकते हैं। पुनः सक्रिय करने के लिए पैकेज नवीनीकृत करें।",
          style = MaterialTheme.typography.bodySmall,
          color = StarlightMuted,
        )
      }
    },
    confirmButton = {
      Button(
        onClick = onDismiss,
        colors = ButtonDefaults.buttonColors(containerColor = SquareCopper, contentColor = Color.White),
        modifier = Modifier
          .heightIn(min = 48.dp)
          .testTag("package_duration_finished_ok_button"),
      ) {
        Text("OK / ठीक है")
      }
    },
  )
}
