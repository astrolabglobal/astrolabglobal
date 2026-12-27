package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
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
import com.example.astrology.PackageLockStatus
import com.example.astrology.SolutionClockCalculator
import com.example.data.WaitingListEntity
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.CelestialOutline
import com.example.ui.theme.CelestialOutlineSubtle
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.IndigoElevated
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.SquareCopper
import com.example.ui.theme.SquareCopperContainer
import com.example.ui.theme.StarlightDim
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.TrineTeal
import com.example.ui.theme.TrineTealContainer
import kotlinx.coroutines.delay
import java.net.URLEncoder

/**
 * Produces the current epoch milliseconds ticking once per second while visible.
 */
@Composable
fun rememberCurrentEpochMillis(): Long {
  val now by produceState(initialValue = System.currentTimeMillis()) {
    while (true) {
      delay(1_000L)
      value = System.currentTimeMillis()
    }
  }
  return now
}

/**
 * Live ticking countdown clock banner for a confirmed solution package, linked to the Kundli.
 */
@Composable
fun LiveSolutionClockBanner(
  entry: WaitingListEntity,
  nowMillis: Long,
  compact: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val confirmedAt = entry.confirmedAtMillis ?: return
  val snap = SolutionClockCalculator.snapshot(confirmedAt, entry.durationDays, nowMillis)
  val accentColor = if (snap.isCompleted) AntiqueBrass else TrineTeal
  val bgColor = if (snap.isCompleted) GoldContainer else TrineTealContainer

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(if (compact) 10.dp else 14.dp),
    color = bgColor,
    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.4f)),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = if (compact) 10.dp else 14.dp, vertical = if (compact) 7.dp else 10.dp),
      verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(5.dp),
          modifier = Modifier.weight(1f),
        ) {
          Icon(
            imageVector = if (snap.isCompleted) Icons.Default.Verified else Icons.Default.Schedule,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(if (compact) 14.dp else 16.dp),
          )
          Text(
            text = if (snap.isCompleted) {
              "${entry.durationDays}d Solution Completed"
            } else {
              "${entry.durationDays}-Day Running Clock"
            },
            style = if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelMedium,
            color = accentColor,
            fontWeight = FontWeight.SemiBold,
          )
        }
        Text(
          text = if (compact) snap.compactCountdown else snap.formattedCountdown,
          fontFamily = JetBrainsMonoFamily,
          style = if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.titleSmall,
          color = accentColor,
          fontWeight = FontWeight.Bold,
        )
      }

      LinearProgressIndicator(
        progress = { snap.progress },
        modifier = Modifier
          .fillMaxWidth()
          .height(if (compact) 4.dp else 6.dp)
          .clip(RoundedCornerShape(4.dp)),
        color = accentColor,
        trackColor = MidnightSurface.copy(alpha = 0.65f),
      )

      if (!compact) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = "Start: ${SolutionClockCalculator.formatDate(confirmedAt)}",
            style = MaterialTheme.typography.labelSmall,
            color = StarlightMuted,
          )
          Text(
            text = "End: ${SolutionClockCalculator.formatDate(snap.expiresAtMillis)}",
            style = MaterialTheme.typography.labelSmall,
            color = StarlightMuted,
          )
        }
        if (snap.isCompleted) {
          Text(
            text = "Your ${entry.durationDays}-day solution window has ended — observe the difference.",
            style = MaterialTheme.typography.bodySmall,
            color = StarlightIvory,
          )
        }
      }
    }
  }
}

/**
 * Compact badge shown on saved Kundli cards when a package is registered and awaiting confirmation.
 */
@Composable
fun WaitingStatusBadge(
  entry: WaitingListEntity,
  modifier: Modifier = Modifier,
) {
  val paid = entry.paymentConfirmed
  Box(
    modifier = modifier
      .clip(RoundedCornerShape(8.dp))
      .background(if (paid) TrineTealContainer else GoldContainer)
      .padding(horizontal = 8.dp, vertical = 4.dp),
  ) {
    Text(
      text = if (paid) {
        "In Master DB · Paid ${entry.priceLabel} · Awaiting tick"
      } else {
        "Waiting confirmation · ${entry.durationDays}d pack (${entry.priceLabel})"
      },
      style = MaterialTheme.typography.labelSmall,
      color = if (paid) TrineTeal else AntiqueBrass,
      fontWeight = FontWeight.SemiBold,
    )
  }
}

/**
 * Locked replacement button shown for Kundli ("Reasons of your problems") and Vastu
 * ("Yes, I Want Vastu Remedy") once the client's data has shifted to My Master Database,
 * staying locked until the opted package duration completes.
 */
@Composable
fun PackageLockedActionButton(
  titleEn: String,
  titleHi: String,
  lock: PackageLockStatus,
  modifier: Modifier = Modifier,
  testTag: String? = null,
) {
  Surface(
    modifier = modifier
      .fillMaxWidth()
      .heightIn(min = 64.dp)
      .let { if (testTag != null) it.testTag(testTag) else it },
    shape = RoundedCornerShape(14.dp),
    color = SquareCopperContainer,
    border = BorderStroke(1.4.dp, SquareCopper.copy(alpha = 0.72f)),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Box(
          modifier = Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(SquareCopper.copy(alpha = 0.16f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Default.Lock,
            contentDescription = "Button locked until package completes",
            tint = SquareCopper,
            modifier = Modifier.size(18.dp),
          )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
          Text(
            text = "LOCKED · $titleEn",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = SquareCopper,
          )
          Text(
            text = titleHi,
            style = MaterialTheme.typography.labelSmall,
            color = StarlightIvory.copy(alpha = 0.9f),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "${lock.entry.packageTitle} (${lock.entry.durationDays}d)",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
          color = StarlightIvory,
          modifier = Modifier.weight(1f),
        )
        Text(
          text = lock.clock.compactCountdown,
          fontFamily = JetBrainsMonoFamily,
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
          color = SquareCopper,
        )
      }

      LinearProgressIndicator(
        progress = { lock.clock.progress },
        modifier = Modifier
          .fillMaxWidth()
          .height(5.dp)
          .clip(RoundedCornerShape(4.dp)),
        color = SquareCopper,
        trackColor = MidnightSurface.copy(alpha = 0.65f),
      )

      Text(
        text = if (lock.isConfirmedClock) {
          "Data in Master DB · Package active. Unlocks on ${lock.unlockDateTimeLabel}.\nपैकेज पूरा होने (${lock.unlockDateLabel}) तक यह बटन लॉक रहेगा।"
        } else {
          "Shifted to Master DB · Awaiting confirmation tick. Locked until ${lock.unlockDateTimeLabel}.\nडेटा मास्टर डेटाबेस में शिफ्ट हो गया है। पैकेज अवधि पूरी होने (${lock.unlockDateLabel}) तक यह बटन लॉक रहेगा।"
        },
        style = MaterialTheme.typography.labelSmall,
        color = StarlightMuted,
      )
    }
  }
}

/**
 * Dialog shown immediately when the practitioner ticks "Confirmed" on a Waiting List record.
 * Confirms that the running clock has started and provides one-tap Android intents to send the
 * pre-filled confirmation message via WhatsApp, SMS, and Email.
 */
@Composable
fun ConfirmationDispatchDialog(
  entry: WaitingListEntity,
  onDismiss: () -> Unit,
  context: Context,
) {
  val message = SolutionClockCalculator.buildConfirmationMessage(entry)
  val subject = "Solution Confirmed — ${entry.personName} (${entry.durationDays} Days)"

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
      border = BorderStroke(1.dp, CelestialOutline),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("confirmation_dispatch_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = "Confirmed · Clock Started",
          style = MaterialTheme.typography.headlineMedium,
          color = TrineTeal,
          textAlign = TextAlign.Center,
          modifier = Modifier.fillMaxWidth(),
        )
        Text(
          text = "${entry.personName}'s ${entry.durationDays}-day running clock (${entry.packageTitle}) has started. Send the confirmation message via WhatsApp, SMS, and Email below.",
          style = MaterialTheme.typography.bodySmall,
          color = StarlightMuted,
          textAlign = TextAlign.Center,
        )

        Surface(
          shape = RoundedCornerShape(12.dp),
          color = IndigoElevated,
          border = BorderStroke(1.dp, CelestialOutlineSubtle),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = StarlightIvory,
            maxLines = 8,
            modifier = Modifier.padding(12.dp),
          )
        }

        Button(
          onClick = { launchWhatsApp(context, entry.whatsappNumber.ifBlank { entry.phoneNumber }, message) },
          colors = ButtonDefaults.buttonColors(containerColor = TrineTeal, contentColor = Color.White),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("send_whatsapp_button"),
        ) {
          Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.size(8.dp))
          Text("Send WhatsApp Message")
        }

        Button(
          onClick = { launchSms(context, entry.phoneNumber.ifBlank { entry.whatsappNumber }, message) },
          colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Color.White),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("send_sms_button"),
        ) {
          Icon(Icons.AutoMirrored.Filled.Message, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.size(8.dp))
          Text("Send SMS / Text Message")
        }

        OutlinedButton(
          onClick = { launchEmail(context, entry.emailAddress, subject, message) },
          border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.65f)),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("send_email_button"),
        ) {
          Icon(Icons.Default.Email, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.size(8.dp))
          Text("Send Email Message", color = ChampagneGold)
        }

        TextButton(
          onClick = { launchShareAll(context, subject, message) },
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        ) {
          Icon(Icons.Default.Share, contentDescription = null, tint = StarlightMuted, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.size(6.dp))
          Text("Share via Other App", color = StarlightMuted)
        }

        HorizontalDivider(color = CelestialOutlineSubtle)

        Text(
          text = "Each button opens the app with the message pre-filled so you can send directly. May God Bless You.",
          style = MaterialTheme.typography.labelSmall,
          color = StarlightDim,
          textAlign = TextAlign.Center,
          modifier = Modifier.fillMaxWidth(),
        )

        TextButton(
          onClick = onDismiss,
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        ) {
          Text("Close", color = ChampagneGold)
        }
      }
    }
  }
}

fun launchWhatsApp(context: Context, rawPhone: String, message: String) {
  val digits = rawPhone.filter { it.isDigit() }
  val encoded = URLEncoder.encode(message, "UTF-8")
  val url = if (digits.isNotBlank()) {
    "https://wa.me/$digits?text=$encoded"
  } else {
    "https://api.whatsapp.com/send?text=$encoded"
  }
  val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
  try {
    context.startActivity(intent)
  } catch (_: Exception) {
    launchShareAll(context, "WhatsApp Confirmation", message)
  }
}

fun launchSms(context: Context, rawPhone: String, message: String) {
  val phone = rawPhone.trim().filter { it.isDigit() || it == '+' }
  val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$phone")).apply {
    putExtra("sms_body", message)
  }
  try {
    context.startActivity(intent)
  } catch (_: Exception) {
    Toast.makeText(context, "No SMS app found — opening share sheet", Toast.LENGTH_SHORT).show()
    launchShareAll(context, "SMS Confirmation", message)
  }
}

fun launchEmail(context: Context, email: String, subject: String, body: String) {
  val recipient = email.trim()
  val intent = Intent(Intent.ACTION_SENDTO).apply {
    data = Uri.parse("mailto:")
    if (recipient.isNotBlank()) {
      putExtra(Intent.EXTRA_EMAIL, arrayOf(recipient))
    }
    putExtra(Intent.EXTRA_SUBJECT, subject)
    putExtra(Intent.EXTRA_TEXT, body)
  }
  try {
    context.startActivity(intent)
  } catch (_: Exception) {
    Toast.makeText(context, "No email app found — opening share sheet", Toast.LENGTH_SHORT).show()
    launchShareAll(context, subject, body)
  }
}

fun launchShareAll(context: Context, subject: String, text: String) {
  val shareIntent = Intent(Intent.ACTION_SEND).apply {
    type = "text/plain"
    putExtra(Intent.EXTRA_SUBJECT, subject)
    putExtra(Intent.EXTRA_TEXT, text)
  }
  context.startActivity(Intent.createChooser(shareIntent, "Send Confirmation"))
}
