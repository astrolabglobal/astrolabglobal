package com.example.ui.components

import android.annotation.SuppressLint
import android.content.Intent
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay

/**
 * Exact Android parity for the website's 8-step sequential blinking flow bar (journey-flow.js).
 */
@Composable
fun WebsiteParityFlowBar(
  onStep1ProblemReason: () -> Unit,
  onStep2WhyRemedy: () -> Unit = {},
  onStep2SolutionRemedy: () -> Unit,
  onStep3AboutUs: () -> Unit,
  onStep4Packages: () -> Unit,
  onStep5WantSolution: () -> Unit,
  onStep6Surprise: () -> Unit,
  onStep7Conclusion: () -> Unit,
  onStep8Disclaimer: () -> Unit,
  modifier: Modifier = Modifier,
) {
  data class FlowStep(
    val heading: String,
    val label: String,
    val startColor: Color,
    val endColor: Color,
    val textColor: Color = Color.White,
    val tag: String,
    val onClick: () -> Unit,
  )

  val steps = remember(
    onStep1ProblemReason,
    onStep2WhyRemedy,
    onStep2SolutionRemedy,
    onStep3AboutUs,
    onStep4Packages,
    onStep5WantSolution,
    onStep6Surprise,
    onStep7Conclusion,
    onStep8Disclaimer,
  ) {
    listOf(
      FlowStep("What We Offer", "1. Astrolabe", Color(0xFFC62828), Color(0xFFEF5350), Color.White, "flow_step_1", onStep1ProblemReason),
      FlowStep("Why Remedy · Why Recharge", "2. Why Family Package", Color(0xFF0284C7), Color(0xFF1D4ED8), Color.White, "flow_step_2_why", onStep2WhyRemedy),
      FlowStep("Our Unique System", "3. Solution Remedy", Color(0xFF6A1B9A), Color(0xFFAB47BC), Color.White, "flow_step_2", onStep2SolutionRemedy),
      FlowStep("We Are Expert", "4. About Us", Color(0xFF283593), Color(0xFF5C6BC0), Color.White, "flow_step_3", onStep3AboutUs),
      FlowStep("Life Changing Recharge Plans", "5. Our Packages", Color(0xFF00695C), Color(0xFF26A69A), Color.White, "flow_step_4", onStep4Packages),
      FlowStep("If U Now Ready to Better Life Press", "6. Yes, I Want Solution", Color(0xFF1B5E20), Color(0xFF43A047), Color.White, "flow_step_5", onStep5WantSolution),
      FlowStep("We Are Not Stopping Here", "7. Surprise", Color(0xFFE65100), Color(0xFFFFB300), Color(0xFF26160E), "flow_step_6", onStep6Surprise),
      FlowStep("Nanak Dukhiya Sabh Sansaar", "8. Conclusion", Color(0xFF4E342E), Color(0xFF8D6E63), Color.White, "flow_step_7", onStep7Conclusion),
      FlowStep("Important Terms", "9. Disclaimer", Color(0xFF37474F), Color(0xFF607D8B), Color.White, "flow_step_8", onStep8Disclaimer),
    )
  }

  var activeIdx by remember { mutableIntStateOf(0) }
  LaunchedEffect(steps.size) {
    while (true) {
      delay(1150L)
      activeIdx = (activeIdx + 1) % steps.size
    }
  }

  val pulseTransition = rememberInfiniteTransition(label = "flow_step_pulse")
  val pulseScale by pulseTransition.animateFloat(
    initialValue = 1f,
    targetValue = 1.045f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 480),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "flow_pulse_scale",
  )

  Column(
    modifier = modifier
      .fillMaxWidth()
      .background(
        Brush.verticalGradient(
          colors = listOf(Color(0xFF2B160D), Color(0xFF442314)),
        ),
      )
      .testTag("website_parity_flow_bar"),
  ) {
    HorizontalDivider(thickness = 2.dp, color = Color(0xFFFFD54F))
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState())
        .padding(horizontal = 8.dp, vertical = 8.dp),
      horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
      steps.forEachIndexed { idx, step ->
        val isActive = idx == activeIdx
        Surface(
          shape = RoundedCornerShape(11.dp),
          color = if (isActive) Color(0x38FFD54F) else Color(0x14FFF8EE),
          border = BorderStroke(
            width = if (isActive) 1.6.dp else 1.dp,
            color = if (isActive) Color(0xFFFFD54F) else Color(0x47FFD54F),
          ),
          modifier = Modifier.width(154.dp),
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 5.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text(
              text = step.heading,
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 10.sp,
                lineHeight = 12.sp,
              ),
              color = Color(0xFFFFE28A),
              textAlign = TextAlign.Center,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.heightIn(min = 24.dp),
            )
            Button(
              onClick = step.onClick,
              colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                contentColor = step.textColor,
              ),
              contentPadding = PaddingValues(0.dp),
              shape = RoundedCornerShape(9.dp),
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .scale(if (isActive) pulseScale else 1f)
                .background(
                  brush = Brush.linearGradient(colors = listOf(step.startColor, step.endColor)),
                  shape = RoundedCornerShape(9.dp),
                )
                .testTag(step.tag),
            ) {
              Text(
                text = step.label,
                style = MaterialTheme.typography.labelMedium.copy(
                  fontWeight = FontWeight.ExtraBold,
                  fontSize = 11.5.sp,
                  lineHeight = 14.sp,
                ),
                color = step.textColor,
                textAlign = TextAlign.Center,
                maxLines = 2,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
              )
            }
          }
        }
      }
    }
    HorizontalDivider(thickness = 2.dp, color = Color(0xFFFFD54F))
  }
}

/**
 * Full-screen embedded WebView modal to play the exact updated website videos
 * (positive-rays-video.html, triangle-flow-video.html) inside the Android app.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebsitePageOverlayDialog(
  title: String,
  assetFileName: String,
  onDismiss: () -> Unit,
) {
  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .background(Color(0xFF1F120C)),
    ) {
      Surface(
        color = Color(0xFF2B160D),
        shadowElevation = 4.dp,
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = Color(0xFFFFD54F),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          IconButton(
            onClick = onDismiss,
            modifier = Modifier.testTag("website_overlay_close_btn"),
          ) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = "Close",
              tint = Color.White,
            )
          }
        }
      }
      HorizontalDivider(thickness = 1.5.dp, color = Color(0xFFFFD54F))
      AndroidView(
        modifier = Modifier
          .fillMaxSize()
          .weight(1f)
          .testTag("website_overlay_webview"),
        factory = { ctx ->
          WebView(ctx).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.databaseEnabled = true
            settings.allowFileAccess = true
            settings.allowContentAccess = true
            settings.mediaPlaybackRequiresUserGesture = false
            settings.useWideViewPort = true
            settings.loadWithOverviewMode = true
            settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
            settings.userAgentString = "${settings.userAgentString} AstrolabAndroidApp/1.0"
            webChromeClient = WebChromeClient()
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
                return if (raw.startsWith("file:///android_asset/website/")) {
                  false
                } else {
                  runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, url)) }
                  true
                }
              }
            }
            settings.userAgentString = "${settings.userAgentString} AstrolabAndroidApp/1.0"
            loadUrl("file:///android_asset/website/$assetFileName")
          }
        },
      )
    }
  }
}
