package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CelestialOutline
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.IndigoElevated
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.PaymentGreen
import com.example.ui.theme.PaymentGreenContainer
import com.example.ui.theme.SquareCopper
import com.example.ui.theme.SquareCopperContainer
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.TrineTeal

/**
 * Compulsory Promoter ID selector shown on both Astro and Vastu forms.
 * - If user arrived via a referral link and is NOT yet a qualified Promoter ID receiver themselves,
 *   the sender's Name and Promoter ID are displayed by default and LOCKED (unchangeable).
 * - If user qualifies for BOTH Promoter ID + Reference Link, their own Promoter ID & Name are
 *   auto-filled and remain changeable for new packages.
 * - Otherwise offers two options: SELF or PROMOTER ID NUMBER (applicable on 3M, 6M, 1Y packages).
 */
@Composable
fun PromoterIdSelectorCard(
  mode: String, // "SELF" or "PROMOTER_ID"
  promoterId: String,
  onModeChange: (String) -> Unit,
  onPromoterIdChange: (String) -> Unit,
  enabled: Boolean = true,
  lockedSenderPromoterId: String? = null,
  lockedSenderName: String? = null,
  isAutoPrefilledChangeable: Boolean = false,
  autoPrefilledName: String? = null,
  tagPrefix: String = "promoter",
  modifier: Modifier = Modifier,
) {
  val isLockedToSender = !lockedSenderPromoterId.isNullOrBlank()
  val isPromoterIdMode = isLockedToSender || mode.equals("PROMOTER_ID", ignoreCase = true)

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .testTag("${tagPrefix}_selector_card"),
    shape = RoundedCornerShape(14.dp),
    color = if (isLockedToSender) SquareCopperContainer else IndigoElevated,
    border = BorderStroke(
      width = 1.2.dp,
      color = when {
        isLockedToSender -> SquareCopper.copy(alpha = 0.72f)
        isAutoPrefilledChangeable -> PaymentGreen.copy(alpha = 0.7f)
        else -> ChampagneGold.copy(alpha = 0.65f)
      },
    ),
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = if (isLockedToSender) Icons.Default.Lock else Icons.Default.Badge,
          contentDescription = if (isLockedToSender) "Locked to referral link sender" else null,
          tint = when {
            isLockedToSender -> SquareCopper
            isAutoPrefilledChangeable -> PaymentGreen
            else -> ChampagneGold
          },
          modifier = Modifier.size(20.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = if (isLockedToSender) {
              "Referrer Locked (Link Sender) / लिंक भेजने वाले से लॉक"
            } else {
              "Promoter ID Number * / प्रमोटर आईडी नंबर (अनिवार्य *)"
            },
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = when {
              isLockedToSender -> SquareCopper
              isAutoPrefilledChangeable -> PaymentGreen
              else -> ChampagneGold
            },
          )
          Text(
            text = if (isLockedToSender) {
              "Unchangeable until you qualify as a Promoter ID receiver yourself."
            } else {
              "Reference Scheme · Applicable on 3 Months, 6 Months & 1 Year packages (3 माह, 6 माह व 1 वर्ष पैकेज पर लागू)"
            },
            style = MaterialTheme.typography.labelSmall.copy(lineHeight = 15.sp),
            color = StarlightMuted,
          )
        }
      }

      if (isLockedToSender) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = MidnightSurface,
          border = BorderStroke(1.dp, SquareCopper.copy(alpha = 0.55f)),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("${tagPrefix}_locked_sender_banner"),
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Text(
              text = "Referrer Name: ${lockedSenderName.orEmpty().ifBlank { "Astrolabe Promoter" }}",
              style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
              color = StarlightIvory,
            )
            Text(
              text = "Promoter ID: ${lockedSenderPromoterId.orEmpty()}",
              fontFamily = JetBrainsMonoFamily,
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              color = SquareCopper,
            )
            Text(
              text = "Locked by referral link · आप स्वयं प्रमोटर बनने तक यह बदला नहीं जा सकता।",
              style = MaterialTheme.typography.labelSmall,
              color = StarlightMuted,
            )
          }
        }
      } else {
        if (isAutoPrefilledChangeable) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = PaymentGreenContainer,
            border = BorderStroke(1.dp, PaymentGreen.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = "Auto-filled (Changeable): ${autoPrefilledName.orEmpty().ifBlank { "Your Promoter ID" }} · $promoterId",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
              color = PaymentGreen,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          FilterChip(
            selected = !isPromoterIdMode,
            enabled = enabled,
            onClick = { onModeChange("SELF") },
            label = {
              Text(
                text = "Self / स्वयं",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              )
            },
            leadingIcon = {
              Icon(
                imageVector = if (!isPromoterIdMode) Icons.Default.CheckCircle else Icons.Default.Person,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
            },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = TrineTeal,
              selectedLabelColor = Color.White,
              selectedLeadingIconColor = Color.White,
            ),
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .testTag("${tagPrefix}_mode_self_chip"),
          )

          FilterChip(
            selected = isPromoterIdMode,
            enabled = enabled,
            onClick = { onModeChange("PROMOTER_ID") },
            label = {
              Text(
                text = "Promoter ID",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              )
            },
            leadingIcon = {
              Icon(
                imageVector = if (isPromoterIdMode) Icons.Default.CheckCircle else Icons.Default.Badge,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
            },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = ChampagneGold,
              selectedLabelColor = Color.White,
              selectedLeadingIconColor = Color.White,
            ),
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .testTag("${tagPrefix}_mode_id_chip"),
          )
        }

        if (isPromoterIdMode) {
          OutlinedTextField(
            value = promoterId,
            enabled = enabled,
            onValueChange = { raw ->
              val sanitized = raw.uppercase().filter { it.isLetterOrDigit() || it == '-' }.take(20)
              onPromoterIdChange(sanitized)
            },
            label = { Text("Enter Promoter ID * (e.g. PRM-ABC123)") },
            placeholder = { Text("PRM-XXXX") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = ChampagneGold,
              unfocusedBorderColor = CelestialOutline,
              focusedLabelColor = ChampagneGold,
              unfocusedLabelColor = StarlightMuted,
              focusedTextColor = StarlightIvory,
              unfocusedTextColor = StarlightIvory,
              cursorColor = ChampagneGold,
              focusedContainerColor = MidnightSurface,
              unfocusedContainerColor = MidnightSurface,
            ),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("${tagPrefix}_id_input"),
          )
          if (promoterId.trim().isEmpty()) {
            Text(
              text = "Compulsory: Please enter a valid Promoter ID or select Self.",
              style = MaterialTheme.typography.labelSmall,
              color = Color(0xFFC62828),
            )
          }
        }
      }
    }
  }
}

