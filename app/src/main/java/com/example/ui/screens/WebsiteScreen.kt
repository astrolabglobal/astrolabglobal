package com.example.ui.screens

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.webkit.GeolocationPermissions
import android.webkit.PermissionRequest
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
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

private const val WEBSITE_ASSET_DIR = "file:///android_asset/website/"

private data class WebQuickPage(val label: String, val file: String)

private val WEB_QUICK_PAGES = listOf(
  WebQuickPage("Public Site", "index.html"),
  WebQuickPage("Client Portal", "admin.html"),
  WebQuickPage("Compass", "compass-check.html"),
  WebQuickPage("Palm Cam", "palm-capture.html"),
)

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebsiteScreen(
  onBackHome: () -> Unit,
  initialPage: String = "index.html",
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var activePage by remember(initialPage) { mutableStateOf(initialPage) }
  var webViewRef by remember { mutableStateOf<WebView?>(null) }
  var fileUploadCallback by remember { mutableStateOf<ValueCallback<Array<Uri>>?>(null) }

  BackHandler {
    val wv = webViewRef
    if (wv != null && wv.canGoBack()) {
      wv.goBack()
    } else {
      onBackHome()
    }
  }

  val fileChooserLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.StartActivityForResult(),
  ) { result ->
    val callback = fileUploadCallback
    fileUploadCallback = null
    if (callback == null) return@rememberLauncherForActivityResult
    val uris: Array<Uri>? = if (result.resultCode == Activity.RESULT_OK) {
      val data = result.data
      when {
        data?.clipData != null -> Array(data.clipData!!.itemCount) { i ->
          data.clipData!!.getItemAt(i).uri
        }
        data?.data != null -> arrayOf(data.data!!)
        else -> null
      }
    } else {
      null
    }
    callback.onReceiveValue(uris)
  }

  val websiteBytes = remember(context) {
    runCatching {
      context.assets.open("website/index.html").use { it.readBytes() }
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
          "Website saved (index.html)! Upload to astrolabglobal.com or any web host."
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
    Surface(
      color = Color.White,
      shadowElevation = 2.dp,
    ) {
      Column {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          IconButton(
            onClick = {
              val wv = webViewRef
              if (wv != null && wv.canGoBack()) wv.goBack() else onBackHome()
            },
            modifier = Modifier.testTag("website_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back",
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
              text = "Astrolab△E Web Software",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              color = StarlightIvory,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "Same 8-step flow, videos, forms & sample PDFs",
              style = MaterialTheme.typography.labelSmall,
              color = StarlightMuted,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          IconButton(
            onClick = { exportHtmlLauncher.launch("astrolabe-website-index.html") },
            enabled = websiteBytes.isNotEmpty(),
            modifier = Modifier.testTag("website_export_html_button"),
          ) {
            Icon(
              imageVector = Icons.Default.Download,
              contentDescription = "Export Website HTML",
              tint = PaymentGreen,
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

        // Quick switcher matching all finalized web pages
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 10.dp, vertical = 6.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          WEB_QUICK_PAGES.forEach { qp ->
            val selected = activePage == qp.file
            if (selected) {
              Button(
                onClick = {
                  activePage = qp.file
                  webViewRef?.loadUrl("$WEBSITE_ASSET_DIR${qp.file}?inApp=1")
                },
                colors = ButtonDefaults.buttonColors(
                  containerColor = Color(0xFF2B1810),
                  contentColor = Color(0xFFFFD54F),
                ),
                shape = RoundedCornerShape(999.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                modifier = Modifier
                  .heightIn(min = 40.dp)
                  .testTag("web_quick_${qp.file}"),
              ) {
                Text(qp.label, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), maxLines = 1)
              }
            } else {
              OutlinedButton(
                onClick = {
                  activePage = qp.file
                  webViewRef?.loadUrl("$WEBSITE_ASSET_DIR${qp.file}?inApp=1")
                },
                border = BorderStroke(1.2.dp, AntiqueBrass),
                shape = RoundedCornerShape(999.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                modifier = Modifier
                  .heightIn(min = 40.dp)
                  .testTag("web_quick_${qp.file}"),
              ) {
                Text(qp.label, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = Color(0xFF2B1810), maxLines = 1)
              }
            }
          }
          Spacer(modifier = Modifier.size(2.dp))
        }
        HorizontalDivider(color = CelestialOutlineSubtle)
      }
    }

    AndroidView(
      modifier = Modifier
        .fillMaxSize()
        .weight(1f)
        .testTag("website_webview"),
      factory = { ctx ->
        WebView(ctx).apply {
          webViewRef = this
          settings.javaScriptEnabled = true
          settings.domStorageEnabled = true
          settings.databaseEnabled = true
          settings.allowFileAccess = true
          settings.allowContentAccess = true
          settings.mediaPlaybackRequiresUserGesture = false
          settings.useWideViewPort = true
          settings.loadWithOverviewMode = true
          settings.setSupportZoom(true)
          settings.builtInZoomControls = true
          settings.displayZoomControls = false
          settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
          settings.userAgentString = "${settings.userAgentString} AstrolabAndroidApp/1.0"

          webChromeClient = object : WebChromeClient() {
            override fun onGeolocationPermissionsShowPrompt(
              origin: String?,
              callback: GeolocationPermissions.Callback?,
            ) {
              val allowed = origin.isNullOrBlank() || origin.startsWith("file://")
              callback?.invoke(origin, allowed, false)
            }

            override fun onPermissionRequest(request: PermissionRequest?) {
              val origin = request?.origin?.toString().orEmpty()
              if (origin.startsWith("file://") || origin.isBlank()) {
                request?.grant(request.resources)
              } else {
                request?.deny()
              }
            }

            override fun onShowFileChooser(
              webView: WebView?,
              filePathCallback: ValueCallback<Array<Uri>>?,
              fileChooserParams: FileChooserParams?,
            ): Boolean {
              fileUploadCallback?.onReceiveValue(null)
              fileUploadCallback = filePathCallback
              val intent = runCatching { fileChooserParams?.createIntent() }.getOrNull()
                ?: Intent(Intent.ACTION_GET_CONTENT).apply {
                  addCategory(Intent.CATEGORY_OPENABLE)
                  type = "*/*"
                }
              return try {
                fileChooserLauncher.launch(intent)
                true
              } catch (_: Exception) {
                fileUploadCallback = null
                false
              }
            }
          }

          webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
              super.onPageFinished(view, url)
              view?.evaluateJavascript(
                "window.__ASTROLABE_IN_APP__=true;var b=document.getElementById('jfOpenAndroidBanner');if(b)b.style.display='none';",
                null,
              )
            }

            override fun shouldOverrideUrlLoading(
              view: WebView?,
              request: WebResourceRequest?,
            ): Boolean {
              val url = request?.url ?: return false
              val raw = url.toString()
              val scheme = url.scheme.orEmpty().lowercase()
              return if (scheme == "file" && raw.startsWith(WEBSITE_ASSET_DIR)) {
                false
              } else if (scheme == "astrolabe") {
                onBackHome()
                true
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

          loadUrl("$WEBSITE_ASSET_DIR$initialPage?inApp=1")
        }
      },
    )
  }
}
