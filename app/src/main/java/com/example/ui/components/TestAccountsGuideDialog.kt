package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.astrology.MasterDbTestDataSeeder
import com.example.astrology.TestAccountGuide
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.CelestialOutline
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.PaymentGreen
import com.example.ui.theme.PaymentGreenContainer
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.TrineTeal
import com.example.ui.theme.TrineTealContainer

/**
 * Admin-only modal listing all seeded test accounts, their Group IDs, Promoter IDs,
 * commission ranks, and one-tap Copy actions for fast manual verification.
 */
@Composable
fun TestAccountsGuideDialog(
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val accounts = remember { MasterDbTestDataSeeder.buildFullDataset().testAccounts }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = ObsidianNight,
      border = BorderStroke(1.2.dp, AntiqueBrass.copy(alpha = 0.7f)),
      tonalElevation = 8.dp,
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 24.dp)
        .testTag("test_accounts_guide_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(18.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f),
          ) {
            Icon(
              imageVector = Icons.Default.Badge,
              contentDescription = null,
              tint = ChampagneGold,
              modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
              Text(
                text = "Test Accounts Guide",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = StarlightIvory,
              )
              Text(
                text = "50 records · All ranks up to 30% Life Changer",
                style = MaterialTheme.typography.bodySmall,
                color = StarlightMuted,
              )
            }
          }
          IconButton(
            onClick = onDismiss,
            modifier = Modifier.testTag("close_test_accounts_dialog_button"),
          ) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = "Close test accounts guide",
              tint = StarlightMuted,
              modifier = Modifier.size(20.dp),
            )
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
          modifier = Modifier
            .fillMaxWidth()
            .weight(1f, fill = false)
            .heightIn(max = 460.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          items(accounts, key = { it.email }) { account ->
            TestAccountCard(
              account = account,
              onCopy = { label, value ->
                copyToClipboard(context, label, value)
              },
            )
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Button(
          onClick = onDismiss,
          colors = ButtonDefaults.buttonColors(
            containerColor = ChampagneGold,
            contentColor = ObsidianNight,
          ),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("done_test_accounts_dialog_button"),
        ) {
          Text("Done", fontWeight = FontWeight.SemiBold)
        }
      }
    }
  }
}

@Composable
private fun TestAccountCard(
  account: TestAccountGuide,
  onCopy: (label: String, value: String) -> Unit,
) {
  val isGoogleSignIn = account.signInType.contains("Google", ignoreCase = true)
  val badgeBg = if (isGoogleSignIn) PaymentGreenContainer else TrineTealContainer
  val badgeFg = if (isGoogleSignIn) PaymentGreen else TrineTeal

  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MidnightSurface,
    border = BorderStroke(1.dp, CelestialOutline.copy(alpha = 0.55f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = account.roleTitle,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = ChampagneGold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = badgeBg,
        ) {
          Text(
            text = account.signInType,
            style = MaterialTheme.typography.labelSmall,
            color = badgeFg,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }

      CopyableMetaRow(
        label = "Email",
        value = account.email,
        testTag = "copy_email_${account.email.substringBefore("@")}",
        onCopy = { onCopy("Email", account.email) },
      )

      if (account.groupId != "MASTER-ADMIN") {
        CopyableMetaRow(
          label = "Group ID",
          value = account.groupId,
          testTag = "copy_group_${account.email.substringBefore("@")}",
          onCopy = { onCopy("Group ID", account.groupId) },
        )
      }

      if (account.promoterId != "N/A") {
        CopyableMetaRow(
          label = "Promoter ID",
          value = account.promoterId,
          testTag = "copy_promoter_${account.email.substringBefore("@")}",
          onCopy = { onCopy("Promoter ID", account.promoterId) },
        )
      }

      Surface(
        shape = RoundedCornerShape(8.dp),
        color = GoldContainer.copy(alpha = 0.4f),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = account.rankLabel,
          style = MaterialTheme.typography.labelMedium,
          color = ChampagneGold,
          fontWeight = FontWeight.SemiBold,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
        )
      }

      Text(
        text = account.exploreHint,
        style = MaterialTheme.typography.bodySmall,
        color = StarlightMuted,
      )
    }
  }
}

@Composable
private fun CopyableMetaRow(
  label: String,
  value: String,
  testTag: String,
  onCopy: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = StarlightMuted,
      )
      Text(
        text = value,
        style = MaterialTheme.typography.bodyMedium,
        color = StarlightIvory,
        fontWeight = FontWeight.Medium,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
    IconButton(
      onClick = onCopy,
      modifier = Modifier.testTag(testTag),
    ) {
      Icon(
        imageVector = Icons.Default.ContentCopy,
        contentDescription = "Copy $label",
        tint = ChampagneGold,
        modifier = Modifier.size(18.dp),
      )
    }
  }
}

private fun copyToClipboard(context: Context, label: String, value: String) {
  val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
  if (clipboard != null) {
    clipboard.setPrimaryClip(ClipData.newPlainText(label, value))
    Toast.makeText(context, "$label copied: $value", Toast.LENGTH_SHORT).show()
  }
}
