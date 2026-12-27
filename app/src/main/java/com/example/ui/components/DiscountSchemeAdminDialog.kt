package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.astrology.DiscountSchemeConfig
import com.example.ui.theme.CelestialOutline
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.IndigoElevated
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.PaymentGreen
import com.example.ui.theme.PaymentGreenContainer
import com.example.ui.theme.SquareCopper
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted

/**
 * Admin Master DB dialog to activate or deactivate the Discount Scheme
 * with date range (From -> To) and discount percentage condition.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscountSchemeAdminDialog(
  currentConfig: DiscountSchemeConfig,
  onSaveConfig: (DiscountSchemeConfig) -> Unit,
  onDismiss: () -> Unit,
) {
  var fromMillis by remember(currentConfig) {
    mutableLongStateOf(
      if (currentConfig.fromDateMillis > 0L) currentConfig.fromDateMillis else System.currentTimeMillis(),
    )
  }
  var toMillis by remember(currentConfig) {
    mutableLongStateOf(
      if (currentConfig.toDateMillis > 0L) {
        currentConfig.toDateMillis
      } else {
        System.currentTimeMillis() + 30L * 24L * 60L * 60L * 1000L
      },
    )
  }
  var discountPercentText by remember(currentConfig) {
    mutableStateOf(currentConfig.safeDiscountPercent.toString())
  }
  var showFromPicker by remember { mutableStateOf(false) }
  var showToPicker by remember { mutableStateOf(false) }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = MidnightSurface,
      border = BorderStroke(1.6.dp, if (currentConfig.isActive) PaymentGreen else ChampagneGold),
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 24.dp)
        .testTag("discount_scheme_admin_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(Icons.Default.LocalOffer, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(24.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Discount Scheme Control",
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
              color = StarlightIvory,
            )
            Text(
              text = "छूट योजना सक्रिय / निष्क्रिय नियंत्रण",
              style = MaterialTheme.typography.labelSmall,
              color = StarlightMuted,
            )
          }
          IconButton(onClick = onDismiss) {
            Icon(Icons.Default.Close, contentDescription = "Close discount scheme", tint = StarlightMuted)
          }
        }

        // Live status pill
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = if (currentConfig.isActive) PaymentGreenContainer else IndigoElevated,
          border = BorderStroke(1.dp, if (currentConfig.isActive) PaymentGreen else CelestialOutline),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = currentConfig.statusSummary(),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = if (currentConfig.isActive) PaymentGreen else StarlightMuted,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
          )
        }

        Text(
          text = "Condition of Discount / छूट योजना की शर्त:",
          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
          color = ChampagneGold,
        )

        // From Date -> To Date
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedButton(
            onClick = { showFromPicker = true },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 52.dp)
              .testTag("discount_scheme_from_date_button"),
          ) {
            Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.size(4.dp))
            Column {
              Text("From", style = MaterialTheme.typography.labelSmall, color = StarlightMuted)
              Text(
                DiscountSchemeConfig.formatDate(fromMillis),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = StarlightIvory,
              )
            }
          }

          OutlinedButton(
            onClick = { showToPicker = true },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 52.dp)
              .testTag("discount_scheme_to_date_button"),
          ) {
            Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.size(4.dp))
            Column {
              Text("To", style = MaterialTheme.typography.labelSmall, color = StarlightMuted)
              Text(
                DiscountSchemeConfig.formatDate(toMillis),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = StarlightIvory,
              )
            }
          }
        }

        // Discount % condition
        OutlinedTextField(
          value = discountPercentText,
          onValueChange = { input -> discountPercentText = input.filter(Char::isDigit).take(2) },
          label = { Text("Discount % / छूट प्रतिशत (%)") },
          supportingText = { Text("Applied to package prices (1% – 95%)") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("discount_scheme_percent_input"),
        )

        // Activate & Deactivate Buttons
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Button(
            onClick = {
              val safePercent = discountPercentText.toIntOrNull()?.coerceIn(1, 95) ?: 50
              val safeFrom = minOf(fromMillis, toMillis)
              val safeTo = maxOf(fromMillis, toMillis)
              onSaveConfig(
                DiscountSchemeConfig(
                  isActive = true,
                  fromDateMillis = DiscountSchemeConfig.startOfDay(safeFrom),
                  toDateMillis = DiscountSchemeConfig.endOfDay(safeTo),
                  discountPercent = safePercent,
                  activatedAtMillis = System.currentTimeMillis(),
                ),
              )
            },
            colors = ButtonDefaults.buttonColors(containerColor = PaymentGreen, contentColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 50.dp)
              .testTag("discount_scheme_activate_button"),
          ) {
            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.size(6.dp))
            Text("Activate", fontWeight = FontWeight.Bold)
          }

          Button(
            onClick = {
              onSaveConfig(currentConfig.copy(isActive = false))
            },
            colors = ButtonDefaults.buttonColors(containerColor = SquareCopper, contentColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 50.dp)
              .testTag("discount_scheme_deactivate_button"),
          ) {
            Icon(Icons.Default.PauseCircle, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.size(6.dp))
            Text("Deactivate", fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }

  if (showFromPicker) {
    val state = rememberDatePickerState(initialSelectedDateMillis = fromMillis)
    DatePickerDialog(
      onDismissRequest = { showFromPicker = false },
      confirmButton = {
        TextButton(
          onClick = {
            state.selectedDateMillis?.let { fromMillis = it }
            showFromPicker = false
          },
        ) { Text("OK") }
      },
      dismissButton = {
        TextButton(onClick = { showFromPicker = false }) { Text("Cancel") }
      },
    ) {
      DatePicker(state = state)
    }
  }

  if (showToPicker) {
    val state = rememberDatePickerState(initialSelectedDateMillis = toMillis)
    DatePickerDialog(
      onDismissRequest = { showToPicker = false },
      confirmButton = {
        TextButton(
          onClick = {
            state.selectedDateMillis?.let { toMillis = it }
            showToPicker = false
          },
        ) { Text("OK") }
      },
      dismissButton = {
        TextButton(onClick = { showToPicker = false }) { Text("Cancel") }
      },
    ) {
      DatePicker(state = state)
    }
  }
}
