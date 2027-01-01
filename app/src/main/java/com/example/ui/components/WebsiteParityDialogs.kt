package com.example.ui.components

import android.graphics.BitmapFactory
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay

enum class OfficialSamplePdfKind(val prefix: String, val pageCount: Int, val title: String) {
  KUNDLI("kundli", 6, "Sample Kundli PDF (6 Pages)"),
  VASTU("vastu", 17, "Sample Vastu PDF (17 Pages)"),
  PALMISTRY("palmistry", 9, "Sample Palmistry PDF (9 Pages)"),
  NUMEROLOGY("numerology", 38, "Sample Numerology PDF (38 Pages)"),
}

@Composable
private fun ParityModalFrame(
  title: String,
  onDismiss: () -> Unit,
  content: @Composable () -> Unit,
) {
  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      shape = RoundedCornerShape(18.dp),
      color = Color(0xFFFFFBF4),
      border = BorderStroke(2.dp, Color(0xFFFFD54F)),
      modifier = Modifier
        .fillMaxWidth(0.95f)
        .heightIn(max = 720.dp),
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .background(Brush.horizontalGradient(listOf(Color(0xFF2B160D), Color(0xFF5C3522))))
            .padding(horizontal = 14.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = Color(0xFFFFD54F),
            modifier = Modifier.weight(1f),
          )
          IconButton(onClick = onDismiss) {
            Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
          }
        }
        HorizontalDivider(thickness = 1.5.dp, color = Color(0xFFFFD54F))
        Box(modifier = Modifier.weight(1f, fill = false)) {
          content()
        }
      }
    }
  }
}

@Composable
fun AboutUsParityDialog(
  onDismiss: () -> Unit,
) {
  ParityModalFrame(title = "3. About Us · हमारे बारे में", onDismiss = onDismiss) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF1A237E),
        border = BorderStroke(1.4.dp, Color(0xFFFFD54F)),
      ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text("Dr. Bhuvnesh Gupta — Gold Medalist in Astro & Vastu", color = Color(0xFFFFD54F), fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
          Text("Founder of Unique Rechargeable System · Founder of Unique 108 Remedy System", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
          Text("अनोखे रिचार्जेबल सिस्टम के संस्थापक · अनोखे 108 उपाय सिस्टम के संस्थापक", color = Color(0xFFFFE28A), fontSize = 11.5.sp)
        }
      }

      Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF4A148C),
        border = BorderStroke(1.4.dp, Color(0xFFFFD54F)),
      ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text("🩺 Dr. Bhuvnesh Gupta as Doctor — MD (Naturopathy) · 20 Years Experience", color = Color(0xFFFFD54F), fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp)
          Text(
            "God made Dr. Gupta to serve society as a doctor, occult science was his passion that became profession. In short he is already doing remedies as doctor to remove major diseases. In vastu showing his doctor nature i.e. concerned more with treatment rather to go around seeking problems and frightened persons.",
            color = Color.White,
            fontSize = 12.sp,
            lineHeight = 17.sp,
          )
          Text(
            "ईश्वर ने डॉ. भुवनेश गुप्ता को एक चिकित्सक के रूप में समाज की सेवा करने के लिए बनाया; गूढ़ विज्ञान उनका जुनून था जो उनका पेशा बन गया। वास्तु में भी उनका चिकित्सकीय स्वभाव झलकता है — केवल समस्याएँ खोजने और लोगों को डराने के बजाय वास्तविक उपचार (समाधान) पर ध्यान केंद्रित करते हैं।",
            color = Color(0xFFFFE28A),
            fontSize = 11.sp,
            lineHeight = 16.sp,
          )
        }
      }

      Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFFFFF3E0),
        border = BorderStroke(1.4.dp, Color(0xFFEF6C00)),
      ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text("🏛 Dr. Bhuvnesh Gupta — Vastu Projects & Patient Testimonials", color = Color(0xFF5C2A12), fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
          Text(
            "All Vastu project videos and patient testimonials are protected (view-only, non-downloadable for clients). Master Admin can upload and manage them in the portal.",
            color = Color(0xFF4E342E),
            fontSize = 11.5.sp,
          )
        }
      }
    }
  }
}

@Composable
fun PackagesAnalogyParityDialog(
  onStartSolutionFlow: () -> Unit,
  onDismiss: () -> Unit,
) {
  ParityModalFrame(title = "4. Our Packages · Life Changing Recharge Plans", onDismiss = onDismiss) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF0B5D32),
        border = BorderStroke(1.6.dp, Color(0xFFFFD54F)),
      ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            "Just Like Your Jio / Airtel Monthly Recharge — Recharge Your Life Energy!",
            color = Color(0xFFFFD54F),
            fontWeight = FontWeight.ExtraBold,
            fontSize = 14.sp,
          )
          Text(
            "Like you regularly recharge your Jio / Airtel mobile & TV connection, pay your electricity bill, loan instalments, and monthly school fees — we created time-based Astrolab△E Rechargeable Remedy Packages (1. Astro + 2. Vastu + 3. Unique Scientific Naam Jaap) so your positive planetary & Vastu signal stays continuously active.",
            color = Color.White,
            fontSize = 12.sp,
            lineHeight = 17.sp,
          )
          Text(
            "जिस प्रकार आप हर महीने अपना Jio / Airtel मोबाइल व टीवी रिचार्ज भरते हैं — उसी प्रकार सकारात्मक ग्रह व वास्तु सिग्नल सक्रिय रखने के लिए हमने समय-आधारित रिचार्जेबल समाधान पैकेज बनाए हैं।",
            color = Color(0xFFFFE28A),
            fontSize = 11.sp,
          )
          GodAstrolabeHomeSignalBanner(
            testTag = "packages_dialog_triangle_signal_banner",
          )
        }
      }

      Button(
        onClick = {
          onDismiss()
          onStartSolutionFlow()
        },
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B5E20), contentColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 50.dp)
          .testTag("packages_yes_want_solution_btn"),
      ) {
        Text("5. Yes, I Want Solution →", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
      }
    }
  }
}

@Composable
fun SurpriseDiscountParityDialog(
  onOpenSamplePdf: (OfficialSamplePdfKind) -> Unit,
  onOpenUtilities: () -> Unit = {},
  onDismiss: () -> Unit,
) {
  val items = remember {
    listOf(
      Triple(OfficialSamplePdfKind.KUNDLI, "1. Your Kundli PDF with Remedies", Color(0xFFB71C1C)),
      Triple(OfficialSamplePdfKind.VASTU, "2. Your Vastu PDF with Remedies", Color(0xFF00695C)),
      Triple(OfficialSamplePdfKind.PALMISTRY, "3. Your Palmistry PDF with Remedies", Color(0xFF283593)),
      Triple(OfficialSamplePdfKind.NUMEROLOGY, "4. Your Numerology PDF with Remedies", Color(0xFF6A1B9A)),
    )
  }
  var blinkIdx by remember { mutableIntStateOf(0) }
  LaunchedEffect(Unit) {
    while (true) {
      delay(1000L)
      blinkIdx = (blinkIdx + 1) % items.size
    }
  }
  val pulse = rememberInfiniteTransition(label = "surp_pulse").animateFloat(
    initialValue = 1f,
    targetValue = 1.04f,
    animationSpec = infiniteRepeatable(tween(450), RepeatMode.Reverse),
    label = "surp_scale",
  )

  ParityModalFrame(title = "🎁 5. Surprise Gifts — 50% Discount Card & Utilities", onDismiss = onDismiss) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFFE65100),
        border = BorderStroke(2.dp, Color(0xFFFFD54F)),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(14.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text("WE ARE NOT STOPPING HERE · SURPRISE OFFER", color = Color(0xFFFFF3C4), fontWeight = FontWeight.Bold, fontSize = 11.sp)
          Text("50% DISCOUNT CARD", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp)
          Text("Preview your 4 official sample diagnostic PDF reports with remedies!", color = Color(0xFFFFF8E1), fontSize = 12.sp, textAlign = TextAlign.Center)
        }
      }

      items.forEachIndexed { idx, (kind, label, bg) ->
        val active = idx == blinkIdx
        Button(
          onClick = { onOpenSamplePdf(kind) },
          colors = ButtonDefaults.buttonColors(containerColor = bg, contentColor = Color.White),
          border = if (active) BorderStroke(2.5.dp, Color(0xFFFFD54F)) else null,
          shape = RoundedCornerShape(12.dp),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .scale(if (active) pulse.value else 1f)
            .testTag("surprise_pdf_btn_${kind.prefix}"),
        ) {
          Text("📄 $label", fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp)
        }
      }

      Button(
        onClick = {
          onDismiss()
          onOpenUtilities()
        },
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D47A1), contentColor = Color.White),
        border = BorderStroke(2.dp, Color(0xFFFFD54F)),
        shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 52.dp)
          .testTag("surprise_open_utilities_btn"),
      ) {
        Text(
          text = "🧰 Open Utilities (Palmistry, Tarot, Panchang, Numerology & Suvichar) →",
          fontWeight = FontWeight.ExtraBold,
          fontSize = 13.sp,
          textAlign = TextAlign.Center,
        )
      }

      Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFFFFF3E0),
        border = BorderStroke(1.6.dp, Color(0xFFEF6C00)),
      ) {
        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            "⭐ Note: If you follow these simple remedies with our remedies, results will be double or threefold.",
            color = Color(0xFF4E2A17),
            fontWeight = FontWeight.ExtraBold,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
          )
          Text(
            "नोट: यदि आप हमारे उपायों के साथ इन सरल उपायों का पालन करते हैं, तो परिणाम दोगुने या तिगुने हो सकते हैं।",
            color = Color(0xFF6D4C41),
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
          )
        }
      }
    }
  }
}

@Composable
fun OfficialSamplePdfDialog(
  kind: OfficialSamplePdfKind,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val pages = remember(kind) { (1..kind.pageCount).toList() }

  ParityModalFrame(title = "📄 ${kind.title}", onDismiss = onDismiss) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .background(Color(0xFFEDE6DA)),
      contentPadding = PaddingValues(10.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      items(pages) { pageNum ->
        val bmp = remember(kind, pageNum) {
          runCatching {
            context.assets.open("website/images/${kind.prefix}-sample-$pageNum.jpg").use {
              BitmapFactory.decodeStream(it)?.asImageBitmap()
            }
          }.getOrNull()
        }
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = Color.White,
          shadowElevation = 3.dp,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (bmp != null) {
              Image(
                bitmap = bmp,
                contentDescription = "${kind.title} page $pageNum",
                contentScale = ContentScale.FillWidth,
                modifier = Modifier.fillMaxWidth(),
              )
            }
            Text(
              text = "Page $pageNum of ${kind.pageCount}",
              style = MaterialTheme.typography.labelSmall,
              color = Color(0xFF6D4C41),
              modifier = Modifier.padding(vertical = 4.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
fun ConclusionVisionMissionDialog(onDismiss: () -> Unit) {
  ParityModalFrame(title = "🙏 7. Conclusion · Vision & Mission", onDismiss = onDismiss) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF2B160D),
        border = BorderStroke(1.8.dp, Color(0xFFFFD54F)),
      ) {
        Column(
          modifier = Modifier.padding(14.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            "ਨਾਨਕ ਦੁਖੀਆ ਸਭੁ ਸੰਸਾਰੁ ॥\nਸੋ ਸੁਖੀਆ ਜਿਸੁ ਨਾਮੁ ਅਧਾਰੁ ॥",
            color = Color(0xFFFFD54F),
            fontWeight = FontWeight.ExtraBold,
            fontSize = 18.sp,
            textAlign = TextAlign.Center,
            lineHeight = 25.sp,
          )
          Text(
            "By only Naam Jaap you can be saved and away from dukh — and imagine with the blend of Kundli and Vastu remedies, your life which continuously is going down step by step will stop and now will start going up step by step.",
            color = Color(0xFFFFF8EE),
            fontSize = 12.5.sp,
            textAlign = TextAlign.Center,
            lineHeight = 18.sp,
          )
          Text(
            "केवल नाम जाप से ही आप दुखों से दूर और सुरक्षित रह सकते हैं — और कल्पना कीजिए कि कुंडली और वास्तु उपायों के संगम से, आपका जीवन जो लगातार नीचे जा रहा था, वह पहले रुकेगा और अब कदम-दर-कदम ऊपर उठना शुरू करेगा।",
            color = Color(0xFFFFE0B2),
            fontSize = 11.5.sp,
            textAlign = TextAlign.Center,
            lineHeight = 17.sp,
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = Color(0xFF004D40),
          border = BorderStroke(1.4.dp, Color(0xFFFFD54F)),
          modifier = Modifier.weight(1f),
        ) {
          Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text("👁 Vision · दृष्टिकोण", color = Color(0xFFFFD54F), fontWeight = FontWeight.ExtraBold, fontSize = 12.5.sp)
            Text(
              "We are seeing mankind improving dramatically with unique, exclusive, effective life recharge package plans — spreading widely and positively.",
              color = Color.White,
              fontSize = 11.sp,
              lineHeight = 15.sp,
            )
          }
        }
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = Color(0xFF4A148C),
          border = BorderStroke(1.4.dp, Color(0xFFFFD54F)),
          modifier = Modifier.weight(1f),
        ) {
          Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text("🚩 Mission · मिशन", color = Color(0xFFFFD54F), fontWeight = FontWeight.ExtraBold, fontSize = 12.5.sp)
            Text(
              "We are sons of GOD. Our mission is to make you delighted in all aspects — prosperity, abundance, happiness, and peace regardless of religion, caste, or background.",
              color = Color.White,
              fontSize = 11.sp,
              lineHeight = 15.sp,
            )
          }
        }
      }
    }
  }
}

@Composable
fun DisclaimerListParityDialog(onDismiss: () -> Unit) {
  val items = remember {
    listOf(
      "1. Scientific Perspective & Honesty" to "We are not superstitious or making you like that. We honestly try to improve your 9 planets and 12 rashis pattern — but remember, I am not God. Planets impact us like sun rays; this plan helps make informed decisions.",
      "2. Environment & Scale Note" to "If you are facing Environment (current market status) and Scale (current earning level) problems, you will get small but steady results with a long treatment package. Falling step by step stops first, then rising begins step by step.",
      "3. No Guarantee & Non-Refundable / गैर-वापसी योग्य" to "We do not guarantee any specific outcome arising during the treatment process, and paid amounts are non-refundable under any circumstances. We recommend starting with the Starter Package first.",
      "4. Traditional Guidance Notice" to "Astrolab△E services are rooted in traditional Vedic astrology, MahaVastu, and spiritual Jaap practices for personal guidance and well-being. They are NOT a substitute for medical, legal, financial, or psychological advice.",
    )
  }
  ParityModalFrame(title = "📜 8. Disclaimer List · अस्वीकरण सूची", onDismiss = onDismiss) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      items.forEachIndexed { idx, (heading, body) ->
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = if (idx % 2 == 0) Color(0xFFE0F2F1) else Color(0xFFFFF8EB),
          border = BorderStroke(1.2.dp, if (idx % 2 == 0) Color(0xFF00695C) else Color(0xFFC62828)),
        ) {
          Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(heading, fontWeight = FontWeight.ExtraBold, color = Color(0xFF2B160D), fontSize = 12.5.sp)
            Text(body, color = Color(0xFF4E342E), fontSize = 11.5.sp, lineHeight = 16.sp)
          }
        }
      }
    }
  }
}
