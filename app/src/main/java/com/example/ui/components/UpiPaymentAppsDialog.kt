package com.example.ui.components

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.astrology.GPAY_NUMBER
import com.example.astrology.RECIPIENT_UPI_ID
import com.example.astrology.SolutionPackage
import com.example.ui.theme.CelestialOutline
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.IndigoElevated
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.PaymentGreen
import com.example.ui.theme.PaymentYellowText
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted

data class UpiPaymentAppOption(
  val id: String,
  val displayName: String,
  val subtitle: String,
  val badgeLetter: String,
  val badgeColor: Color,
  val packageName: String?,
  val testTag: String,
)

val UPI_PAYMENT_APP_OPTIONS: List<UpiPaymentAppOption> = listOf(
  UpiPaymentAppOption(
    id = "gpay",
    displayName = "Google Pay (GPay)",
    subtitle = "Fast UPI transfer via Google Pay",
    badgeLetter = "G",
    badgeColor = Color(0xFF1A73E8),
    packageName = "com.google.android.apps.nbu.paisa.user",
    testTag = "upi_option_gpay",
  ),
  UpiPaymentAppOption(
    id = "phonepe",
    displayName = "PhonePe",
    subtitle = "Pay directly via PhonePe UPI",
    badgeLetter = "Pe",
    badgeColor = Color(0xFF5F259F),
    packageName = "com.phonepe.app",
    testTag = "upi_option_phonepe",
  ),
  UpiPaymentAppOption(
    id = "paytm",
    displayName = "Paytm",
    subtitle = "Pay using Paytm UPI / Wallet",
    badgeLetter = "Pm",
    badgeColor = Color(0xFF00BAF2),
    packageName = "net.one97.paytm",
    testTag = "upi_option_paytm",
  ),
  UpiPaymentAppOption(
    id = "bhim",
    displayName = "BHIM UPI",
    subtitle = "Official NPCI BHIM UPI app",
    badgeLetter = "B",
    badgeColor = Color(0xFF00897B),
    packageName = "in.org.npci.upiapp",
    testTag = "upi_option_bhim",
  ),
  UpiPaymentAppOption(
    id = "amazonpay",
    displayName = "Amazon Pay",
    subtitle = "Pay with Amazon Pay UPI",
    badgeLetter = "A",
    badgeColor = Color(0xFFFF9900),
    packageName = "in.amazon.mShop.android.shopping",
    testTag = "upi_option_amazon_pay",
  ),
  UpiPaymentAppOption(
    id = "other_upi",
    displayName = "Other UPI App",
    subtitle = "Open any installed UPI app",
    badgeLetter = "U",
    badgeColor = Color(0xFF2E7D32),
    packageName = null,
    testTag = "upi_option_other_upi",
  ),
)

/**
 * Builds a standard NPCI UPI deep-link URI for the selected package payment.
 */
fun buildUpiPayUri(
  amountInr: Int,
  packageTitle: String,
  upiId: String = RECIPIENT_UPI_ID,
  payeeName: String = "AstrolabE",
): Uri {
  val safeAmount = amountInr.coerceAtLeast(1)
  val note = "AstrolabE ${packageTitle.take(40)}"
  return Uri.Builder()
    .scheme("upi")
    .authority("pay")
    .appendQueryParameter("pa", upiId)
    .appendQueryParameter("pn", payeeName)
    .appendQueryParameter("am", "$safeAmount.00")
    .appendQueryParameter("cu", "INR")
    .appendQueryParameter("tn", note)
    .build()
}

private fun launchUpiApp(
  context: Context,
  option: UpiPaymentAppOption,
  selectedPackage: SolutionPackage,
) {
  val uri = buildUpiPayUri(
    amountInr = selectedPackage.amountInr,
    packageTitle = selectedPackage.title,
  )
  if (option.packageName != null) {
    val targeted = Intent(Intent.ACTION_VIEW, uri).apply {
      setPackage(option.packageName)
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
      context.startActivity(targeted)
      return
    } catch (_: ActivityNotFoundException) {
      Toast.makeText(
        context,
        "${option.displayName} is not installed. Showing available UPI apps...",
        Toast.LENGTH_SHORT,
      ).show()
    }
  }
  val chooser = Intent.createChooser(
    Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
    "Pay ${selectedPackage.priceLabel} via UPI",
  ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
  try {
    context.startActivity(chooser)
  } catch (_: ActivityNotFoundException) {
    copyPaymentDetail(context, "UPI ID", RECIPIENT_UPI_ID)
    Toast.makeText(
      context,
      "No UPI app found on this device. UPI ID copied: $RECIPIENT_UPI_ID",
      Toast.LENGTH_LONG,
    ).show()
  }
}

private fun copyPaymentDetail(context: Context, label: String, value: String) {
  val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
  clipboard.setPrimaryClip(ClipData.newPlainText(label, value))
  Toast.makeText(context, "Copied $label: $value", Toast.LENGTH_SHORT).show()
}

/**
 * Popup dialog showing UPI payment app options (GPay, PhonePe, Paytm, BHIM, Amazon Pay, Other UPI)
 * triggered when the user taps "Pay Now" on the Awaiting GPay Confirmation screen.
 */
@Composable
fun UpiPaymentAppsDialog(
  selectedPackage: SolutionPackage,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = MidnightSurface,
      border = BorderStroke(1.8.dp, ChampagneGold),
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 24.dp)
        .testTag("upi_payment_apps_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Box(
            modifier = Modifier
              .size(40.dp)
              .clip(CircleShape)
              .background(PaymentGreen.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Default.Payment,
              contentDescription = "Choose UPI app",
              tint = PaymentGreen,
              modifier = Modifier.size(22.dp),
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Choose Payment App",
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
              color = StarlightIvory,
            )
            Text(
              text = "भुगतान ऐप चुनें · ${selectedPackage.priceLabel}",
              style = MaterialTheme.typography.labelMedium,
              color = PaymentYellowText,
              fontWeight = FontWeight.SemiBold,
            )
          }
          IconButton(
            onClick = onDismiss,
            modifier = Modifier.testTag("upi_payment_apps_close_button"),
          ) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = "Close payment options",
              tint = StarlightMuted,
            )
          }
        }

        // Recipient summary
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = IndigoElevated,
          border = BorderStroke(1.dp, CelestialOutline),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Text(
              text = "${selectedPackage.title} · ${selectedPackage.priceLabel}",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              color = ChampagneGold,
            )
            Text(
              text = "UPI ID: $RECIPIENT_UPI_ID  |  Phone: $GPAY_NUMBER",
              fontFamily = JetBrainsMonoFamily,
              style = MaterialTheme.typography.labelSmall,
              color = StarlightIvory,
            )
          }
        }

        UPI_PAYMENT_APP_OPTIONS.forEach { option ->
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = IndigoElevated,
            border = BorderStroke(1.dp, option.badgeColor.copy(alpha = 0.65f)),
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 56.dp)
              .clip(RoundedCornerShape(14.dp))
              .clickable {
                launchUpiApp(
                  context = context,
                  option = option,
                  selectedPackage = selectedPackage,
                )
              }
              .testTag(option.testTag),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Box(
                modifier = Modifier
                  .size(40.dp)
                  .clip(CircleShape)
                  .background(option.badgeColor),
                contentAlignment = Alignment.Center,
              ) {
                if (option.id == "other_upi") {
                  Icon(
                    imageVector = Icons.Default.AccountBalanceWallet,
                    contentDescription = option.displayName,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp),
                  )
                } else {
                  Text(
                    text = option.badgeLetter,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color.White,
                  )
                }
              }
              Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
              ) {
                Text(
                  text = option.displayName,
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                  color = StarlightIvory,
                )
                Text(
                  text = option.subtitle,
                  style = MaterialTheme.typography.labelSmall,
                  color = StarlightMuted,
                )
              }
              Icon(
                imageVector = Icons.Default.OpenInNew,
                contentDescription = "Open ${option.displayName}",
                tint = ChampagneGold,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }

        HorizontalDivider(color = CelestialOutline.copy(alpha = 0.5f))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedButton(
            onClick = { copyPaymentDetail(context, "UPI ID", RECIPIENT_UPI_ID) },
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .testTag("upi_popup_copy_id_button"),
          ) {
            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.size(5.dp))
            Text("Copy UPI ID", style = MaterialTheme.typography.labelMedium)
          }
          OutlinedButton(
            onClick = { copyPaymentDetail(context, "GPay Number", GPAY_NUMBER) },
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .testTag("upi_popup_copy_phone_button"),
          ) {
            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.size(5.dp))
            Text("Copy Number", style = MaterialTheme.typography.labelMedium)
          }
        }
      }
    }
  }
}
