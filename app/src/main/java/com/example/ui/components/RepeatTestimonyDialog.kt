package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.CelestialOutline
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.IndigoElevated
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.PaymentGreen
import com.example.ui.theme.PaymentGreenContainer
import com.example.ui.theme.SquareCopper
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.TrineTeal

private val FEELING_BETTER_AREAS = listOf(
  "Career / Job Growth" to "करियर / नौकरी",
  "Business / Income" to "व्यापार / आय",
  "Peace of Mind" to "मानसिक शांति",
  "Family Harmony" to "परिवार में सुख",
  "Health & Energy" to "स्वास्थ्य व ऊर्जा",
  "Debt Relief" to "कर्ज से राहत",
  "Confidence" to "आत्मविश्वास",
)

/**
 * Testimony pop-up triggered when a client repeats a 3 Months / 6 Months / 1 Year package
 * from the same Kundli or Vastu record after completing a previous cycle.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RepeatTestimonyDialog(
  personName: String,
  packageTitle: String,
  repeatCycle: Int,
  onSubmitTestimony: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  var selectedAreas by remember { mutableStateOf(setOf<String>()) }
  var experienceText by remember { mutableStateOf("") }
  var errorMsg by remember { mutableStateOf<String?>(null) }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(
      dismissOnBackPress = true,
      dismissOnClickOutside = false,
    ),
  ) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = MidnightSurface,
      border = BorderStroke(1.5.dp, ChampagneGold.copy(alpha = 0.7f)),
      tonalElevation = 4.dp,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("repeat_testimony_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Box(
          modifier = Modifier
            .size(52.dp)
            .clip(CircleShape)
            .background(PaymentGreenContainer),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Default.Favorite,
            contentDescription = null,
            tint = PaymentGreen,
            modifier = Modifier.size(26.dp),
          )
        }

        Surface(
          shape = RoundedCornerShape(16.dp),
          color = PaymentGreenContainer,
          border = BorderStroke(1.dp, PaymentGreen.copy(alpha = 0.5f)),
        ) {
          Text(
            text = "REPEAT CYCLE #$repeatCycle · $packageTitle",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = PaymentGreen,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }

        Text(
          text = "Share Your Testimony",
          style = MaterialTheme.typography.headlineMedium,
          color = StarlightIvory,
          textAlign = TextAlign.Center,
        )
        Text(
          text = "In what ways are you feeling better, $personName?\nआप किन-किन क्षेत्रों में बेहतर महसूस कर रहे हैं? अपना अनुभव साझा करें।",
          style = MaterialTheme.typography.bodySmall,
          color = StarlightMuted,
          textAlign = TextAlign.Center,
        )

        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = "Select positive changes you noticed:",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = ChampagneGold,
          )
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            FEELING_BETTER_AREAS.forEach { (en, hi) ->
              val selected = en in selectedAreas
              FilterChip(
                selected = selected,
                onClick = {
                  selectedAreas = if (selected) selectedAreas - en else selectedAreas + en
                  errorMsg = null
                },
                label = {
                  Text(
                    text = "$en · $hi",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                  )
                },
                leadingIcon = if (selected) {
                  {
                    Icon(
                      imageVector = Icons.Default.CheckCircle,
                      contentDescription = null,
                      modifier = Modifier.size(16.dp),
                    )
                  }
                } else null,
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = TrineTeal,
                  selectedLabelColor = Color.White,
                  selectedLeadingIconColor = Color.White,
                ),
                modifier = Modifier.heightIn(min = 48.dp),
              )
            }
          }
        }

        OutlinedTextField(
          value = experienceText,
          onValueChange = {
            experienceText = it
            errorMsg = null
          },
          label = { Text("Share your experience / अपना अनुभव लिखें") },
          placeholder = { Text("e.g. Better peace at home, improved job growth, less stress...") },
          minLines = 3,
          maxLines = 5,
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = ChampagneGold,
            unfocusedBorderColor = CelestialOutline,
            focusedLabelColor = ChampagneGold,
            unfocusedLabelColor = StarlightMuted,
            focusedTextColor = StarlightIvory,
            unfocusedTextColor = StarlightIvory,
            focusedContainerColor = IndigoElevated,
            unfocusedContainerColor = IndigoElevated,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("repeat_testimony_input"),
        )

        errorMsg?.let { msg ->
          Text(
            text = msg,
            style = MaterialTheme.typography.bodySmall,
            color = SquareCopper,
            textAlign = TextAlign.Center,
          )
        }

        Spacer(modifier = Modifier.height(2.dp))

        Button(
          onClick = {
            val cleanText = experienceText.trim()
            if (selectedAreas.isEmpty() && cleanText.isEmpty()) {
              errorMsg = "Please pick at least one area or share a short note about your experience."
              return@Button
            }
            val combined = buildString {
              if (selectedAreas.isNotEmpty()) {
                append("Areas: ")
                append(selectedAreas.joinToString(", "))
              }
              if (cleanText.isNotEmpty()) {
                if (isNotEmpty()) append(" | ")
                append(cleanText)
              }
            }
            onSubmitTestimony(combined)
          },
          colors = ButtonDefaults.buttonColors(
            containerColor = PaymentGreen,
            contentColor = Color.White,
          ),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .testTag("submit_testimony_button"),
        ) {
          Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.size(8.dp))
          Text(
            text = "Save Testimony & Shift to Master DB",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            textAlign = TextAlign.Center,
          )
        }

        TextButton(
          onClick = onDismiss,
          modifier = Modifier.heightIn(min = 48.dp),
        ) {
          Text("Back / वापस", color = StarlightMuted)
        }
      }
    }
  }
}
