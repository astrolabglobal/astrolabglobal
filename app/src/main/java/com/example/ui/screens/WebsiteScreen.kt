package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Share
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.astrology.DocumentExportHelper
import com.example.astrology.GroupPromoterEngine
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.CelestialOutlineSubtle
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.PaymentGreen
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted

private const val WEBSITE_ASSET_PATH = "website/index.html"
private const val WEBSITE_ASSET_URL = "file:///android_asset/$WEBSITE_ASSET_PATH"

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebsiteScreen(
  onBackHome: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBackHome)

  val context = LocalContext.current
  val websiteBytes = remember(context) {
    runCatching {
      context.assets.open(WEBSITE_ASSET_PATH).use { it.readBytes() }
    }.getOrDefault(ByteArray(0))
  }

  val exportHtmlLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("text/html"),
  ) { uri: Uri? ->
    if (uri != null) {
      val result = DocumentExportHelper.writeToUri(context, uri, websiteBytes)
      Toast.makeText(
        context,
        if (result.isSuccess) {
          "Website saved (index.html)! Upload to Netlify, GitHub Pages, or any web host."
        } else {
          "Could not export website: ${result.exceptionOrNull()?.message}"
        },
        Toast.LENGTH_LONG,
      ).show()
    }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(ObsidianNight),
  ) {
    // Top Toolbar
    Surface(
      color = Color.White,
      shadowElevation = 2.dp,
    ) {
      Column {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          IconButton(
            onClick = onBackHome,
            modifier = Modifier.testTag("website_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back to Home",
              tint = StarlightIvory,
            )
          }
          Icon(
            imageVector = Icons.Default.Language,
            contentDescription = null,
            tint = AntiqueBrass,
            modifier = Modifier.size(20.dp),
          )
          Column(
            modifier = Modifier
              .weight(1f)
              .padding(start = 4.dp),
          ) {
            Text(
              text = "Official Website Preview",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              color = StarlightIvory,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "Astrolab△E · Bilingual EN + HI · 50% Family Offer",
              style = MaterialTheme.typography.labelSmall,
              color = StarlightMuted,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          IconButton(
            onClick = {
              val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "Astrolab△E — Triangle of Life")
                putExtra(
                  Intent.EXTRA_TEXT,
                  "Explore Astrolab△E (Triangle of Life) — Kundli, Lal Kitab, 16-Zone/32-Entry MahaVastu & Karma Jaap:\n${GroupPromoterEngine.REFERRAL_LINK_BASE_URL}",
                )
              }
              runCatching {
                context.startActivity(Intent.createChooser(shareIntent, "Share Astrolab△E"))
              }
            },
            modifier = Modifier.testTag("website_share_button"),
          ) {
            Icon(
              imageVector = Icons.Default.Share,
              contentDescription = "Share website link",
              tint = ChampagneGold,
            )
          }
        }

        // Export action strip
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 12.dp, bottom = 10.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Button(
            onClick = { exportHtmlLauncher.launch("astrolabe-website-index.html") },
            enabled = websiteBytes.isNotEmpty(),
            colors = ButtonDefaults.buttonColors(
              containerColor = PaymentGreen,
              contentColor = Color.White,
            ),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .testTag("website_export_html_button"),
          ) {
            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.size(6.dp))
            Text(
              text = "Download Website HTML",
              style = MaterialTheme.typography.labelLarge,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          OutlinedButton(
            onClick = {
              runCatching {
                context.startActivity(
                  Intent(Intent.ACTION_VIEW, Uri.parse(GroupPromoterEngine.REFERRAL_LINK_BASE_URL)),
                )
              }
            },
            border = BorderStroke(1.2.dp, AntiqueBrass),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            modifier = Modifier
              .heightIn(min = 48.dp)
              .testTag("website_open_app_link_button"),
          ) {
            Text(
              text = "Open App URL",
              style = MaterialTheme.typography.labelLarge,
              color = ChampagneGold,
              maxLines = 1,
            )
          }
        }
        HorizontalDivider(color = CelestialOutlineSubtle)
      }
    }

    // Embedded offline-safe WebView displaying the bundled responsive website
    AndroidView(
      modifier = Modifier
        .fillMaxSize()
        .weight(1f)
        .testTag("website_webview"),
      factory = { ctx ->
        WebView(ctx).apply {
          settings.javaScriptEnabled = true
          settings.domStorageEnabled = true
          settings.allowFileAccess = false
          settings.allowContentAccess = false
          settings.useWideViewPort = true
          settings.loadWithOverviewMode = true
          webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
              view: WebView?,
              request: WebResourceRequest?,
            ): Boolean {
              val url = request?.url ?: return false
              val scheme = url.scheme.orEmpty().lowercase()
              return if (scheme == "file" && url.toString().startsWith("file:///android_asset/website/")) {
                false
              } else {
                runCatching {
                  ctx.startActivity(Intent(Intent.ACTION_VIEW, url))
                }.onFailure {
                  Toast.makeText(ctx, "No app found to open link.", Toast.LENGTH_SHORT).show()
                }
                true
              }
            }
          }
          loadUrl(WEBSITE_ASSET_URL)
        }
      },
    )
  }
}
