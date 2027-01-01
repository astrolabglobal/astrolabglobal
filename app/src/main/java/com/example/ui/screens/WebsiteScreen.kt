package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.view.ViewGroup
import android.webkit.GeolocationPermissions
import android.webkit.JavascriptInterface
import android.webkit.PermissionRequest
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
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
import androidx.core.content.ContextCompat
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
private const val LIVE_WEBSITE_BASE = "https://gen-lang-client-0521164729.web.app/"

private val OWN_WEB_HOSTS = setOf(
  "gen-lang-client-0521164729.web.app",
  "gen-lang-client-0521164729.firebaseapp.com",
  "astrolabglobal.com",
  "www.astrolabglobal.com",
)

private val BUNDLED_HTML_PAGES = setOf(
  "index.html",
  "admin.html",
  "compass-check.html",
  "palm-capture.html",
  "positive-rays-video.html",
  "positive-rays-poster.html",
  "satellite-tower-video.html",
  "triangle-flow-video.html",
  "why-remedy-video.html",
  "privacy.html",
  "terms.html",
  "delete-account.html",
)

private data class WebQuickPage(val label: String, val file: String)

private val WEB_QUICK_PAGES = listOf(
  WebQuickPage("Site", "index.html"),
  WebQuickPage("Portal", "admin.html"),
  WebQuickPage("Compass", "compass-check.html"),
  WebQuickPage("Palm", "palm-capture.html"),
)

private fun buildPageUrl(page: String, liveMode: Boolean): String {
  return if (liveMode) {
    val clean = if (page == "admin.html") "admin" else page
    "$LIVE_WEBSITE_BASE$clean?inApp=1"
  } else {
    "$WEBSITE_ASSET_DIR$page"
  }
}

private fun resolveOwnPageUrl(uri: Uri, liveMode: Boolean): String? {
  val host = uri.host.orEmpty().lowercase()
  if (host !in OWN_WEB_HOSTS) return null
  val rawPath = uri.path.orEmpty().trim('/')
  val mappedFile = when (rawPath) {
    "", "/" -> "index.html"
    "admin" -> "admin.html"
    "privacy" -> "privacy.html"
    "terms" -> "terms.html"
    "delete-account" -> "delete-account.html"
    else -> rawPath
  }
  if (mappedFile !in BUNDLED_HTML_PAGES) return null
  val rawQuery = uri.encodedQuery?.takeIf { it.isNotBlank() }
  val fragment = uri.encodedFragment?.takeIf { it.isNotBlank() }?.let { "#$it" }.orEmpty()
  return if (liveMode) {
    val query = if (rawQuery == null) {
      "?inApp=1"
    } else if (rawQuery.contains("inApp=1")) {
      "?$rawQuery"
    } else {
      "?$rawQuery&inApp=1"
    }
    "$LIVE_WEBSITE_BASE$mappedFile$query$fragment"
  } else {
    val query = if (rawQuery == null) "" else "?$rawQuery"
    "$WEBSITE_ASSET_DIR$mappedFile$query$fragment"
  }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebsiteScreen(
  onBackHome: (() -> Unit)? = null,
  onOpenNativeApp: (() -> Unit)? = null,
  initialPage: String = "index.html",
  startInLiveMode: Boolean = true,
  isPrimaryHome: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var activePage by remember(initialPage) { mutableStateOf(initialPage) }
  var isLiveMode by remember(startInLiveMode) { mutableStateOf(startInLiveMode) }
  var loadProgress by remember { mutableIntStateOf(0) }
  var webViewRef by remember { mutableStateOf<WebView?>(null) }
  var fileUploadCallback by remember { mutableStateOf<ValueCallback<Array<Uri>>?>(null) }
  var pendingGeoOrigin by remember { mutableStateOf<String?>(null) }
  var pendingGeoCallback by remember { mutableStateOf<GeolocationPermissions.Callback?>(null) }
  var pendingWebPermission by remember { mutableStateOf<PermissionRequest?>(null) }
  val latestIsLiveMode by rememberUpdatedState(isLiveMode)
  val latestOnOpenNativeApp by rememberUpdatedState(onOpenNativeApp)

  val isTrustedOrigin: (String?) -> Boolean = { origin ->
    val o = origin.orEmpty().lowercase()
    o.isBlank() ||
      o.startsWith("file://") ||
      o.startsWith("https://gen-lang-client-0521164729.web.app") ||
      o.startsWith("https://www.astrolabglobal.com") ||
      o.startsWith("https://astrolabglobal.com")
  }

  BackHandler(enabled = true) {
    val wv = webViewRef
    if (wv != null && wv.canGoBack()) {
      wv.goBack()
    } else if (onBackHome != null) {
      onBackHome()
    } else if (isPrimaryHome) {
      (context as? Activity)?.finish()
    }
  }

  val locationPermLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestMultiplePermissions(),
  ) { results ->
    val granted = results[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
      results[Manifest.permission.ACCESS_COARSE_LOCATION] == true
    pendingGeoCallback?.invoke(pendingGeoOrigin, granted, false)
    pendingGeoOrigin = null
    pendingGeoCallback = null
  }

  val cameraPermLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission(),
  ) { granted ->
    val req = pendingWebPermission
    pendingWebPermission = null
    if (req != null) {
      if (granted) req.grant(req.resources) else req.deny()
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
          "Website saved (index.html)!"
        } else {
          "Could not export website: ${result.exceptionOrNull()?.message}"
        },
        Toast.LENGTH_LONG,
      ).show()
    }
  }

  val loadTargetPage: (String, Boolean) -> Unit = { page, live ->
    activePage = page
    isLiveMode = live
    webViewRef?.loadUrl(buildPageUrl(page, live))
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(ObsidianNight)
      .windowInsetsPadding(WindowInsets.safeDrawing),
  ) {
    Surface(
      color = Color.White,
      shadowElevation = 2.dp,
    ) {
      Column {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 2.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          if (onBackHome != null) {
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
          } else {
            Spacer(modifier = Modifier.width(6.dp))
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
              .padding(start = 6.dp),
          ) {
            Text(
              text = "Astrolab△E",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              color = StarlightIvory,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = if (isLiveMode) "Auto Live · synced with website" else "Offline backup copy",
              style = MaterialTheme.typography.labelSmall,
              color = if (isLiveMode) PaymentGreen else StarlightMuted,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }

          IconButton(
            onClick = { webViewRef?.reload() },
            modifier = Modifier.testTag("website_reload_button"),
          ) {
            Icon(
              imageVector = Icons.Default.Refresh,
              contentDescription = "Reload page",
              tint = StarlightIvory,
            )
          }

          if (!isPrimaryHome) {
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

        // Single clean quick-switcher row matching finalized web pages
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 10.dp, vertical = 4.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          WEB_QUICK_PAGES.forEach { qp ->
            val selected = activePage == qp.file
            if (selected) {
              Button(
                onClick = { loadTargetPage(qp.file, isLiveMode) },
                colors = ButtonDefaults.buttonColors(
                  containerColor = Color(0xFF2B1810),
                  contentColor = Color(0xFFFFD54F),
                ),
                shape = RoundedCornerShape(999.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                modifier = Modifier
                  .heightIn(min = 48.dp)
                  .testTag("web_quick_${qp.file}"),
              ) {
                Text(
                  text = qp.label,
                  style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                  maxLines = 1,
                )
              }
            } else {
              OutlinedButton(
                onClick = { loadTargetPage(qp.file, if (qp.file == "admin.html") true else isLiveMode) },
                border = BorderStroke(1.2.dp, AntiqueBrass),
                shape = RoundedCornerShape(999.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                modifier = Modifier
                  .heightIn(min = 48.dp)
                  .testTag("web_quick_${qp.file}"),
              ) {
                Text(
                  text = qp.label,
                  style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                  color = Color(0xFF2B1810),
                  maxLines = 1,
                )
              }
            }
          }

          OutlinedButton(
            onClick = { loadTargetPage(activePage, !isLiveMode) },
            border = BorderStroke(1.2.dp, if (isLiveMode) PaymentGreen else AntiqueBrass),
            shape = RoundedCornerShape(999.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            modifier = Modifier
              .heightIn(min = 48.dp)
              .testTag("web_mode_toggle"),
          ) {
            Icon(
              imageVector = if (isLiveMode) Icons.Default.Cloud else Icons.Default.PhoneAndroid,
              contentDescription = null,
              tint = if (isLiveMode) PaymentGreen else Color(0xFF2B1810),
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = if (isLiveMode) "Live" else "Offline",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              color = if (isLiveMode) PaymentGreen else Color(0xFF2B1810),
              maxLines = 1,
            )
          }

          if (onOpenNativeApp != null) {
            OutlinedButton(
              onClick = onOpenNativeApp,
              border = BorderStroke(1.2.dp, ChampagneGold),
              shape = RoundedCornerShape(999.dp),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
              modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("web_open_native_tools"),
            ) {
              Icon(
                imageVector = Icons.Default.Apps,
                contentDescription = null,
                tint = Color(0xFF2B1810),
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "App Tools",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = Color(0xFF2B1810),
                maxLines = 1,
              )
            }
          }
        }

        if (loadProgress in 1..99) {
          LinearProgressIndicator(
            progress = { loadProgress / 100f },
            color = AntiqueBrass,
            trackColor = Color(0xFFF6F2EC),
            modifier = Modifier
              .fillMaxWidth()
              .height(2.dp),
          )
        } else {
          HorizontalDivider(color = CelestialOutlineSubtle)
        }
      }
    }

    Box(
      modifier = Modifier
        .fillMaxSize()
        .weight(1f),
    ) {
      AndroidView(
        modifier = Modifier
          .fillMaxSize()
          .testTag("website_webview"),
        factory = { ctx ->
          WebView(ctx).apply {
            webViewRef = this
            layoutParams = ViewGroup.LayoutParams(
              ViewGroup.LayoutParams.MATCH_PARENT,
              ViewGroup.LayoutParams.MATCH_PARENT,
            )
            settings.javaScriptEnabled = true
            settings.javaScriptCanOpenWindowsAutomatically = true
            settings.setSupportMultipleWindows(false)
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
            addJavascriptInterface(
              object {
                @JavascriptInterface
                fun openNativeApp() {
                  post { latestOnOpenNativeApp?.invoke() }
                }

                @JavascriptInterface
                fun openLivePortal() {
                  post {
                    activePage = "admin.html"
                    isLiveMode = true
                    loadUrl(buildPageUrl("admin.html", true))
                  }
                }
              },
              "AstrolabeAndroid",
            )

            webChromeClient = object : WebChromeClient() {
              override fun onProgressChanged(view: WebView?, newProgress: Int) {
                loadProgress = newProgress
              }

              override fun onGeolocationPermissionsShowPrompt(
                origin: String?,
                callback: GeolocationPermissions.Callback?,
              ) {
                if (!isTrustedOrigin(origin)) {
                  callback?.invoke(origin, false, false)
                  return
                }
                val hasFine = ContextCompat.checkSelfPermission(
                  ctx,
                  Manifest.permission.ACCESS_FINE_LOCATION,
                ) == PackageManager.PERMISSION_GRANTED
                val hasCoarse = ContextCompat.checkSelfPermission(
                  ctx,
                  Manifest.permission.ACCESS_COARSE_LOCATION,
                ) == PackageManager.PERMISSION_GRANTED
                if (hasFine || hasCoarse) {
                  callback?.invoke(origin, true, false)
                } else {
                  pendingGeoOrigin = origin
                  pendingGeoCallback = callback
                  locationPermLauncher.launch(
                    arrayOf(
                      Manifest.permission.ACCESS_FINE_LOCATION,
                      Manifest.permission.ACCESS_COARSE_LOCATION,
                    ),
                  )
                }
              }

              override fun onPermissionRequest(request: PermissionRequest?) {
                val req = request ?: return
                if (!isTrustedOrigin(req.origin?.toString())) {
                  req.deny()
                  return
                }
                val needsCamera = req.resources.contains(PermissionRequest.RESOURCE_VIDEO_CAPTURE)
                if (!needsCamera) {
                  req.grant(req.resources)
                  return
                }
                val hasCam = ContextCompat.checkSelfPermission(
                  ctx,
                  Manifest.permission.CAMERA,
                ) == PackageManager.PERMISSION_GRANTED
                if (hasCam) {
                  req.grant(req.resources)
                } else {
                  pendingWebPermission = req
                  cameraPermLauncher.launch(Manifest.permission.CAMERA)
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
              override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                super.onPageStarted(view, url, favicon)
                view?.evaluateJavascript("window.__ASTROLABE_IN_APP__=true;", null)
              }

              override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                loadProgress = 100
                view?.evaluateJavascript(
                  "window.__ASTROLABE_IN_APP__=true;var b=document.getElementById('jfOpenAndroidBanner');if(b)b.style.display='none';",
                  null,
                )
                val u = url.orEmpty().lowercase()
                when {
                  u.contains("compass-check") -> activePage = "compass-check.html"
                  u.contains("palm-capture") -> activePage = "palm-capture.html"
                  u.contains("admin") -> activePage = "admin.html"
                  u.contains("index.html") || u.endsWith("web.app/") || u.endsWith("web.app/?inapp=1") -> activePage = "index.html"
                }
              }

              override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: WebResourceError?,
              ) {
                super.onReceivedError(view, request, error)
                if (request?.isForMainFrame == true && latestIsLiveMode) {
                  isLiveMode = false
                  Toast.makeText(
                    ctx,
                    "Live website unavailable — opened Offline backup copy.",
                    Toast.LENGTH_SHORT,
                  ).show()
                  view?.loadUrl(buildPageUrl(activePage, false))
                }
              }

              override fun onReceivedHttpError(
                view: WebView?,
                request: WebResourceRequest?,
                errorResponse: WebResourceResponse?,
              ) {
                super.onReceivedHttpError(view, request, errorResponse)
                val code = errorResponse?.statusCode ?: 0
                if (request?.isForMainFrame == true && latestIsLiveMode && code >= 400) {
                  isLiveMode = false
                  Toast.makeText(
                    ctx,
                    "Live page not deployed yet ($code) — opened Offline backup copy.",
                    Toast.LENGTH_SHORT,
                  ).show()
                  view?.loadUrl(buildPageUrl(activePage, false))
                }
              }

              override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?,
              ): Boolean {
                val url = request?.url ?: return false
                val raw = url.toString()
                val scheme = url.scheme.orEmpty().lowercase()
                if (scheme == "file" && raw.startsWith(WEBSITE_ASSET_DIR)) {
                  return false
                }
                if (scheme == "astrolabe") {
                  val host = url.host.orEmpty().lowercase()
                  if (host == "jaap") {
                    latestOnOpenNativeApp?.invoke()
                  }
                  return true
                }
                if (scheme == "https" || scheme == "http") {
                  val mapped = resolveOwnPageUrl(url, latestIsLiveMode)
                  if (mapped != null) {
                    view?.loadUrl(mapped)
                    return true
                  }
                }
                runCatching {
                  ctx.startActivity(Intent(Intent.ACTION_VIEW, url))
                }.onFailure {
                  Toast.makeText(ctx, "No app found to open link.", Toast.LENGTH_SHORT).show()
                }
                return true
              }
            }

            loadUrl(buildPageUrl(initialPage, startInLiveMode))
          }
        },
      )
    }
  }
}
