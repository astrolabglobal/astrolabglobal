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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CelestialOutline
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.IndigoElevated
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.TrineTeal
import com.example.ui.theme.TrineTealContainer

@Composable
fun RoleStatusBar(
  isParentMode: Boolean,
  userEmail: String,
  onSignOut: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val bg = if (isParentMode) TrineTealContainer else IndigoElevated
  val border = if (isParentMode) TrineTeal.copy(alpha = 0.55f) else CelestialOutline
  val accent = if (isParentMode) TrineTeal else ChampagneGold

  Surface(
    shape = RoundedCornerShape(14.dp),
    color = bg,
    border = BorderStroke(1.dp, border),
    modifier = modifier
      .fillMaxWidth()
      .testTag(if (isParentMode) "role_banner_parent" else "role_banner_user"),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 12.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Icon(
        imageVector = if (isParentMode) Icons.Default.AdminPanelSettings else Icons.Default.Person,
        contentDescription = null,
        tint = accent,
        modifier = Modifier.size(18.dp),
      )
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = if (isParentMode) "Parent Software · पेरेंट सॉफ्टवेयर" else "User Software · यूज़र सॉफ्टवेयर",
          style = MaterialTheme.typography.labelMedium,
          color = accent,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        if (userEmail.isNotBlank()) {
          Text(
            text = userEmail,
            style = MaterialTheme.typography.labelSmall,
            color = StarlightMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
      IconButton(
        onClick = onSignOut,
        modifier = Modifier.testTag("sign_out_button"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.Logout,
          contentDescription = "Sign out and switch account",
          tint = StarlightMuted,
          modifier = Modifier.size(20.dp),
        )
      }
    }
  }
}

@Composable
fun ParentUpdateAvailableBanner(
  unseenCount: Int,
  totalSyncedCharts: Int,
  statusMessage: String?,
  onSyncNow: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val hasUpdates = unseenCount > 0
  val bg = if (hasUpdates) TrineTealContainer else IndigoElevated
  val border = if (hasUpdates) TrineTeal else CelestialOutline

  Surface(
    shape = RoundedCornerShape(14.dp),
    color = bg,
    border = BorderStroke(if (hasUpdates) 1.6.dp else 1.dp, border),
    modifier = modifier
      .fillMaxWidth()
      .testTag("parent_sync_banner"),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(
        imageVector = Icons.Default.CloudDownload,
        contentDescription = null,
        tint = if (hasUpdates) TrineTeal else ChampagneGold,
        modifier = Modifier.size(22.dp),
      )
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = if (hasUpdates) {
            "Update Active · $unseenCount New Chart${if (unseenCount == 1) "" else "s"} · नई कुंडली"
          } else {
            "Parent Cloud Sync ($totalSyncedCharts synced) · क्लाउड सिंक"
          },
          style = MaterialTheme.typography.titleSmall,
          color = if (hasUpdates) TrineTeal else StarlightIvory,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = statusMessage ?: if (hasUpdates) {
            "Tap Update to save all new user natal charts. / नई कुंडलियाँ सहेजने के लिए अपडेट दबाएँ।"
          } else {
            "All user charts are up to date. / सभी कुंडलियाँ अपडेट हैं।"
          },
          style = MaterialTheme.typography.labelSmall,
          color = StarlightMuted,
        )
      }
      Button(
        onClick = onSyncNow,
        enabled = hasUpdates,
        colors = ButtonDefaults.buttonColors(
          containerColor = TrineTeal,
          contentColor = Color.White,
          disabledContainerColor = CelestialOutline.copy(alpha = 0.35f),
          disabledContentColor = StarlightMuted,
        ),
        shape = RoundedCornerShape(10.dp),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        modifier = Modifier
          .heightIn(min = 48.dp)
          .testTag("parent_update_now_button"),
      ) {
        Text(
          text = if (hasUpdates) "Update\nअपडेट" else "Synced\nसिंक",
          style = MaterialTheme.typography.labelMedium,
          maxLines = 2,
          textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
      }
    }
  }
}
