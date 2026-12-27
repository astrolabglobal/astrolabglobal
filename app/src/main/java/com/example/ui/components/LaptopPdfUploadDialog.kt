package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Laptop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.network.LaptopPdfUploadServer
import com.example.network.LaptopServerInfo
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.CelestialOutline
import com.example.ui.theme.CelestialOutlineSubtle
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.IndigoElevated
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.PaymentGreen
import com.example.ui.theme.PaymentGreenContainer
import com.example.ui.theme.SquareCopper
import com.example.ui.theme.StarlightDim
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.TrineTeal
import com.example.ui.theme.TrineTealContainer

/**
 * Dialog that exposes a temporary, PIN-protected local upload link so the Parent
 * admin can select and upload a Google Pay payment statement PDF directly from a
 * connected laptop (via Wi-Fi, USB tethering, or USB cable port forwarding) into
 * My Master Database.
 */
@Composable
fun LaptopPdfUploadDialog(
  onPdfUploaded: (uriString: String, displayName: String) -> Unit,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val mainHandler = remember { Handler(Looper.getMainLooper()) }
  var serverInfo by remember { mutableStateOf<LaptopServerInfo?>(null) }
  var serverError by remember { mutableStateOf<String?>(null) }
  var uploadedFiles by remember { mutableStateOf<List<String>>(emptyList()) }

  DisposableEffect(Unit) {
    val server = LaptopPdfUploadServer(
      context = context.applicationContext,
      onPdfUploaded = { uriString, displayName ->
        mainHandler.post {
          uploadedFiles = listOf(displayName) + uploadedFiles
          onPdfUploaded(uriString, displayName)
          Toast.makeText(
            context,
            "Laptop PDF received: $displayName",
            Toast.LENGTH_SHORT,
          ).show()
        }
      },
      onError = { msg ->
        mainHandler.post {
          serverError = msg
        }
      },
    )
    try {
      serverInfo = server.start(LaptopPdfUploadServer.DEFAULT_PORT)
    } catch (e: Exception) {
      serverError = e.message ?: "Could not start local laptop upload server."
    }
    onDispose {
      server.shutdown()
    }
  }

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
      border = BorderStroke(1.5.dp, ChampagneGold.copy(alpha = 0.65f)),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("laptop_pdf_upload_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Box(
              modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(GoldContainer),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Default.Laptop,
                contentDescription = null,
                tint = ChampagneGold,
                modifier = Modifier.size(22.dp),
              )
            }
            Column {
              Text(
                text = "Upload from Laptop",
                style = MaterialTheme.typography.titleMedium,
                color = StarlightIvory,
              )
              Text(
                text = "कनेक्टेड लैपटॉप से PDF अपलोड करें",
                style = MaterialTheme.typography.labelSmall,
                color = ChampagneGold,
                fontWeight = FontWeight.SemiBold,
              )
            }
          }
          IconButton(onClick = onDismiss) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = "Close laptop upload dialog",
              tint = StarlightMuted,
            )
          }
        }

        if (serverError != null && serverInfo == null) {
          Text(
            text = serverError!!,
            style = MaterialTheme.typography.bodySmall,
            color = SquareCopper,
          )
        }

        serverInfo?.let { info ->
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = TrineTealContainer,
            border = BorderStroke(1.dp, TrineTeal.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = "1. Open this address in your laptop browser / अपने लैपटॉप के ब्राउज़र में यह लिंक खोलें:",
                style = MaterialTheme.typography.labelSmall,
                color = StarlightIvory,
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = info.primaryUrl,
                  fontFamily = JetBrainsMonoFamily,
                  style = MaterialTheme.typography.titleSmall,
                  color = TrineTeal,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.weight(1f),
                )
                OutlinedButton(
                  onClick = { copyText(context, "Laptop Upload URL", info.primaryUrl) },
                  border = BorderStroke(1.dp, TrineTeal.copy(alpha = 0.6f)),
                  shape = RoundedCornerShape(10.dp),
                  modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("copy_laptop_url_button"),
                ) {
                  Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = "Copy upload URL",
                    tint = TrineTeal,
                    modifier = Modifier.size(16.dp),
                  )
                }
              }

              if (info.urls.size > 1) {
                Text(
                  text = "Other links: ${info.urls.drop(1).joinToString(" · ")}",
                  fontFamily = JetBrainsMonoFamily,
                  style = MaterialTheme.typography.labelSmall,
                  color = StarlightMuted,
                )
              }

              HorizontalDivider(color = TrineTeal.copy(alpha = 0.25f))

              Text(
                text = "2. Enter 6-digit Upload PIN / यह 6-अंकों का पिन डालें:",
                style = MaterialTheme.typography.labelSmall,
                color = StarlightIvory,
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = info.pin,
                  fontFamily = JetBrainsMonoFamily,
                  fontSize = 24.sp,
                  color = ChampagneGold,
                  fontWeight = FontWeight.Bold,
                  letterSpacing = 4.sp,
                  modifier = Modifier.weight(1f),
                )
                OutlinedButton(
                  onClick = { copyText(context, "Upload PIN", info.pin) },
                  border = BorderStroke(1.dp, AntiqueBrass.copy(alpha = 0.6f)),
                  shape = RoundedCornerShape(10.dp),
                  modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("copy_laptop_pin_button"),
                ) {
                  Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = "Copy upload PIN",
                    tint = ChampagneGold,
                    modifier = Modifier.size(16.dp),
                  )
                }
              }
            }
          }

          Surface(
            shape = RoundedCornerShape(12.dp),
            color = IndigoElevated,
            border = BorderStroke(1.dp, CelestialOutlineSubtle),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = "Connection Tips / कनेक्शन जानकारी",
                style = MaterialTheme.typography.labelMedium,
                color = ChampagneGold,
                fontWeight = FontWeight.SemiBold,
              )
              Text(
                text = "• Wi-Fi / Hotspot: Connect phone & laptop to the same Wi-Fi (or phone hotspot).",
                style = MaterialTheme.typography.labelSmall,
                color = StarlightMuted,
              )
              Text(
                text = "• USB Cable: Turn on USB Tethering and open the URL above, OR run:",
                style = MaterialTheme.typography.labelSmall,
                color = StarlightMuted,
              )
              Text(
                text = "adb forward tcp:${info.port} tcp:${info.port}  →  http://localhost:${info.port}",
                fontFamily = JetBrainsMonoFamily,
                style = MaterialTheme.typography.labelSmall,
                color = StarlightIvory,
              )
              Text(
                text = "• फ़ोन और लैपटॉप को एक ही Wi-Fi / USB टेदरिंग से जोड़ें, ऊपर दिया लिंक खोलें, पिन डालें और Google Pay PDF चुनकर अपलोड करें।",
                style = MaterialTheme.typography.labelSmall,
                color = StarlightDim,
              )
            }
          }
        }

        if (uploadedFiles.isNotEmpty()) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = PaymentGreenContainer,
            border = BorderStroke(1.2.dp, PaymentGreen),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Default.CheckCircle,
                  contentDescription = null,
                  tint = PaymentGreen,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = "Received from Laptop (${uploadedFiles.size})",
                  style = MaterialTheme.typography.labelMedium,
                  color = PaymentGreen,
                  fontWeight = FontWeight.Bold,
                )
              }
              uploadedFiles.forEach { fileName ->
                Text(
                  text = "✓ $fileName",
                  style = MaterialTheme.typography.bodySmall,
                  color = StarlightIvory,
                )
              }
            }
          }
        }

        Button(
          onClick = onDismiss,
          colors = ButtonDefaults.buttonColors(
            containerColor = ChampagneGold,
            contentColor = Color.White,
          ),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("done_laptop_upload_button"),
        ) {
          Text(
            text = if (uploadedFiles.isNotEmpty()) "Done / हो गया" else "Close Server / बंद करें",
            style = MaterialTheme.typography.labelLarge,
            textAlign = TextAlign.Center,
          )
        }
      }
    }
  }
}

private fun copyText(context: Context, label: String, value: String) {
  val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
  clipboard.setPrimaryClip(ClipData.newPlainText(label, value))
  Toast.makeText(context, "Copied $label", Toast.LENGTH_SHORT).show()
}
