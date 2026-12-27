package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AltRoute
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.astrology.DiscountSchemeConfig
import com.example.astrology.SOLUTION_PACKAGES
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Shared vivid dark card bases + white-base red heading palette used across:
 * 1. Home page "Your Problems & Regular Downfall Due to Main [Hand] Reasons"
 * 2. "You are getting results according to"
 * 3. "Choose Your Package"
 */
object VividDarkRedStyle {
  val HeadingRed = Color(0xFFC62828)
  val HeadingBg = Color(0xFFFFFFFF)
  val BodyWhite = Color(0xFFFFFFFF)
  val BodyWhiteSoft = Color(0xFFF5F5F5)

  val DeepIndigo = Color(0xFF1A237E)
  val DeepCrimson = Color(0xFF880E4F)
  val DeepEmerald = Color(0xFF0B5D32)
  val DeepSapphire = Color(0xFF01579B)
  val DeepBurntOrange = Color(0xFF9C3400)
  val DeepRoyalPurple = Color(0xFF4A148C)
  val DeepTeal = Color(0xFF004D40)

  val SubBoxDarkBlue = Color(0xFF0D47A1)
  val SubBoxDarkPlum = Color(0xFF6A1B9A)
}

/**
 * Crisp white-base heading pill/bar with bold red text.
 */
@Composable
fun RedOnWhiteHeadingBox(
  titleEn: String,
  titleHi: String = "",
  modifier: Modifier = Modifier,
  leadingContent: (@Composable () -> Unit)? = null,
  trailingContent: (@Composable () -> Unit)? = null,
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(12.dp),
    color = VividDarkRedStyle.HeadingBg,
    border = BorderStroke(1.4.dp, VividDarkRedStyle.HeadingRed),
    shadowElevation = 2.dp,
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 10.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      if (leadingContent != null) {
        leadingContent()
      }
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Text(
          text = titleEn,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
          color = VividDarkRedStyle.HeadingRed,
        )
        if (titleHi.isNotBlank()) {
          Text(
            text = titleHi,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = VividDarkRedStyle.HeadingRed,
          )
        }
      }
      if (trailingContent != null) {
        trailingContent()
      }
    }
  }
}

/**
 * Natural human open hand clearly showing 3 upright fingers (3).
 */
@Composable
fun OpenThreeFingerHandIcon(
  modifier: Modifier = Modifier,
  size: Dp = 40.dp,
) {
  val previewPainter = if (LocalInspectionMode.current) {
    painterResource(R.drawable.img_natural_three_fingers_hand_1798102212886)
  } else {
    null
  }
  AsyncImage(
    model = R.drawable.img_natural_three_fingers_hand_1798102212886,
    contentDescription = "Natural hand showing 3 fingers",
    placeholder = previewPainter,
    error = previewPainter,
    contentScale = ContentScale.Fit,
    modifier = modifier
      .size(size)
      .clip(RoundedCornerShape(8.dp)),
  )
}

@Composable
fun OpenFiveFingerHandIcon(
  modifier: Modifier = Modifier,
  size: Dp = 40.dp,
) {
  OpenThreeFingerHandIcon(modifier = modifier, size = size)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DownfallFiveReasonsSection(
  onOpenKundliTreatment: () -> Unit,
  onCheckWeakKundli: () -> Unit = onOpenKundliTreatment,
  onCheckWeakVastu: () -> Unit = {},
  onOpenJaap: () -> Unit = {},
  discountSchemeConfig: DiscountSchemeConfig = DiscountSchemeConfig(),
  modifier: Modifier = Modifier,
) {
  var showHowItWorksVideo by remember { mutableStateOf(false) }
  var showJaap108Tutorial by remember { mutableStateOf(false) }

  Column(
    modifier = modifier
      .fillMaxWidth()
      .testTag("downfall_five_reasons_section"),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // Main Heading (White base + Red text + Open Hand showing 4 fingers & thumb instead of number 5)
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .testTag("downfall_main_heading"),
      shape = RoundedCornerShape(16.dp),
      color = VividDarkRedStyle.HeadingBg,
      border = BorderStroke(2.dp, VividDarkRedStyle.HeadingRed),
      shadowElevation = 3.dp,
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        FlowRow(
          verticalArrangement = Arrangement.Center,
          horizontalArrangement = Arrangement.spacedBy(5.dp),
          itemVerticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Your Problems & Regular Downfall Due to Main",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
            color = VividDarkRedStyle.HeadingRed,
          )
          OpenThreeFingerHandIcon(size = 42.dp)
          Text(
            text = "Reasons",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
            color = VividDarkRedStyle.HeadingRed,
          )
        }
        FlowRow(
          verticalArrangement = Arrangement.Center,
          horizontalArrangement = Arrangement.spacedBy(5.dp),
          itemVerticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "आपकी समस्याएँ और लगातार गिरावट के मुख्य",
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            color = VividDarkRedStyle.HeadingRed,
          )
          OpenThreeFingerHandIcon(size = 34.dp)
          Text(
            text = "कारण",
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            color = VividDarkRedStyle.HeadingRed,
          )
        }
      }
    }

    // 1. Your Weak Kundli — single unified box: details a & b directly above Rashi Chakra picture
    val rashiPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_rashi_chakra_attached) else null
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .testTag("rashi_chakra_image_card"),
      shape = RoundedCornerShape(20.dp),
      color = VividDarkRedStyle.DeepIndigo,
      border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.4f)),
      shadowElevation = 4.dp,
    ) {
      Column(
        modifier = Modifier.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        RedOnWhiteHeadingBox(
          titleEn = "1. Your Weak Kundli",
          titleHi = "1. आपकी कमजोर कुंडली",
          leadingContent = {
            Box(
              modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(VividDarkRedStyle.DeepIndigo),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Default.Person,
                contentDescription = "Driver pillar",
                tint = Color.White,
                modifier = Modifier.size(22.dp),
              )
            }
          },
          trailingContent = {
            androidx.compose.material3.Button(
              onClick = onCheckWeakKundli,
              colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                containerColor = VividDarkRedStyle.HeadingRed,
                contentColor = Color.White,
              ),
              shape = RoundedCornerShape(10.dp),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
              modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("click_here_to_check_weak_kundli_button"),
            ) {
              Text(
                text = "Click here\nto check",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold, lineHeight = 14.sp),
                textAlign = TextAlign.Center,
              )
            }
          },
        )
        Text(
          text = "Your Kundli (9 Stars × 12 Rashis/Bhavas) — Sometimes we are very hard workers and still getting no result — here comes your astro remedy part where we are expert.",
          style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold, lineHeight = 19.sp),
          color = VividDarkRedStyle.BodyWhite,
        )
        Text(
          text = "आपकी कुंडली (9 ग्रह × 12 राशियां/भाव) — कभी-कभी हम बहुत कड़ी मेहनत करते हैं और फिर भी कोई परिणाम नहीं मिलता — यहीं से आपके ज्योतिषीय उपाय का भाग आता है, जिसमें हम विशेषज्ञ हैं।",
          style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
          color = VividDarkRedStyle.BodyWhiteSoft,
        )
        // Attached Rashi Chakra picture cleanly inside white frame
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .border(1.4.dp, VividDarkRedStyle.HeadingRed, RoundedCornerShape(12.dp))
            .padding(6.dp),
        ) {
          AsyncImage(
            model = R.drawable.img_rashi_chakra_attached,
            contentDescription = "Rashi Chakra wheel showing 12 zodiac signs, 27 nakshatras, and planetary rulers",
            placeholder = rashiPreview,
            error = rashiPreview,
            contentScale = ContentScale.Fit,
            modifier = Modifier
              .fillMaxWidth()
              .aspectRatio(1f),
          )
        }
      }
    }

    // AFTER Point 1: Heading "Solution" + 2 Persons under 50°C Sunlight / Umbrella = Astrolabe Protection + Red Note
    val sunPreview = if (LocalInspectionMode.current) {
      painterResource(R.drawable.img_sunlight_umbrella_protection_1798104294187)
    } else {
      null
    }
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .testTag("point_one_solution_card"),
      shape = RoundedCornerShape(18.dp),
      color = VividDarkRedStyle.DeepSapphire,
      border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.72f)),
      shadowElevation = 4.dp,
    ) {
      Column(
        modifier = Modifier.padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        RedOnWhiteHeadingBox(
          titleEn = "Solution: Astrolabe Protection",
          titleHi = "समाधान: एस्ट्रोलेब सुरक्षा",
        )
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(12.dp))
            .border(1.2.dp, Color.White.copy(alpha = 0.75f), RoundedCornerShape(12.dp)),
        ) {
          AsyncImage(
            model = R.drawable.img_sunlight_umbrella_protection_1798104294187,
            contentDescription = "Two persons under 50 degree sunlight: left uncomfortable without umbrella, right comfortable under umbrella representing Astrolabe protection",
            placeholder = sunPreview,
            error = sunPreview,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
          Box(
            modifier = Modifier
              .align(Alignment.BottomStart)
              .padding(start = 6.dp, bottom = 6.dp)
              .clip(RoundedCornerShape(8.dp))
              .background(Color(0xDDC62828))
              .padding(horizontal = 7.dp, vertical = 3.dp),
          ) {
            Text(
              text = "50°C Sun · Uncomfortable",
              color = Color.White,
              fontSize = 9.5.sp,
              fontWeight = FontWeight.ExtraBold,
            )
          }
          Box(
            modifier = Modifier
              .align(Alignment.TopEnd)
              .padding(end = 6.dp, top = 6.dp)
              .clip(RoundedCornerShape(8.dp))
              .background(Color(0xEE0B5D32))
              .border(1.dp, Color.White, RoundedCornerShape(8.dp))
              .padding(horizontal = 8.dp, vertical = 3.dp),
          ) {
            Text(
              text = "Umbrella = Astrolabe Protection",
              color = Color.White,
              fontSize = 9.5.sp,
              fontWeight = FontWeight.ExtraBold,
            )
          }
          Box(
            modifier = Modifier
              .align(Alignment.BottomEnd)
              .padding(end = 6.dp, bottom = 6.dp)
              .clip(RoundedCornerShape(8.dp))
              .background(Color(0xDD0B5D32))
              .padding(horizontal = 7.dp, vertical = 3.dp),
          ) {
            Text(
              text = "Same 50°C · Comfortable",
              color = Color.White,
              fontSize = 9.5.sp,
              fontWeight = FontWeight.ExtraBold,
            )
          }
        }
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp),
          color = Color.White,
          border = BorderStroke(1.6.dp, VividDarkRedStyle.HeadingRed),
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = "NOTE: Whether you belong to any religion, the Sun and all planets' vibes affect you — you have to admit it and seek a solution. Also, we are very expert in this.",
              style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.ExtraBold, lineHeight = 18.sp),
              color = VividDarkRedStyle.HeadingRed,
            )
            Text(
              text = "नोट: आप किसी भी धर्म से हों, सूर्य और सभी ग्रहों की तरंगें (ऊर्जा) आप पर प्रभाव डालती हैं — आपको यह स्वीकार करना होगा और समाधान खोजना होगा। हम इसमें अत्यंत विशेषज्ञ हैं।",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, lineHeight = 16.sp),
              color = VividDarkRedStyle.HeadingRed,
            )
          }
        }
      }
    }

    // 2. Your Weak Vastu — unified box: details ABOVE picture + Your Vehicle (Vastu) 1st box slogan along with picture
    val vastuPreview = if (LocalInspectionMode.current) {
      painterResource(R.drawable.img_vastu_energy_harmony_1798117494785)
    } else {
      null
    }
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .testTag("vastu_slogan_image_card"),
      shape = RoundedCornerShape(20.dp),
      color = VividDarkRedStyle.DeepCrimson,
      border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.72f)),
      shadowElevation = 4.dp,
    ) {
      Column(
        modifier = Modifier.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        RedOnWhiteHeadingBox(
          titleEn = "2. Your Weak Vastu of Home & Office/Factory",
          titleHi = "2. आपके घर और ऑफिस/फैक्ट्री का कमजोर वास्तु",
          leadingContent = {
            Box(
              modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(VividDarkRedStyle.DeepCrimson),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Default.DirectionsCar,
                contentDescription = "Your Weak Vastu of Home & Office/Factory",
                tint = Color.White,
                modifier = Modifier.size(21.dp),
              )
            }
          },
          trailingContent = {
            androidx.compose.material3.Button(
              onClick = onCheckWeakVastu,
              colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                containerColor = VividDarkRedStyle.HeadingRed,
                contentColor = Color.White,
              ),
              shape = RoundedCornerShape(10.dp),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
              modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("click_here_to_check_weak_vastu_button"),
            ) {
              Text(
                text = "Click here\nto check",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold, lineHeight = 14.sp),
                textAlign = TextAlign.Center,
              )
            }
          },
        )
        Text(
          text = "Now the driver is perfect, but the vehicle which brings the driver from one place to another is your Vastu part. Don't worry, we are expert in Vastu also.",
          style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
          color = VividDarkRedStyle.BodyWhite,
        )
        Text(
          text = "अब ड्राइवर तो बिल्कुल सही है, लेकिन जो वाहन ड्राइवर को एक स्थान से दूसरे स्थान तक ले जाता है, वह आपके घर/कार्यस्थल का वास्तु है। चिंता न करें, हम वास्तु में भी विशेषज्ञ हैं।",
          style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
          color = VividDarkRedStyle.BodyWhiteSoft,
        )
        AsyncImage(
          model = R.drawable.img_vastu_energy_harmony_1798117494785,
          contentDescription = "Isometric Vastu Purusha home cutaway showing harmonious five elements and golden energy flow",
          placeholder = vastuPreview,
          error = vastuPreview,
          contentScale = ContentScale.Crop,
          modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(12.dp)),
        )
        // 1st box details from "Your Vehicle (Vastu)" page along with picture
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp),
          color = Color.White,
          border = BorderStroke(1.5.dp, VividDarkRedStyle.HeadingRed),
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text(
              text = "\"First you build your home and workplace, and then your home and workplace build you — according to Vastu vibes.\"",
              style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.ExtraBold, lineHeight = 20.sp),
              color = VividDarkRedStyle.HeadingRed,
              textAlign = TextAlign.Center,
            )
            Text(
              text = "\"पहले आप अपना घर और कार्यस्थल बनाते हैं, और फिर आपका घर और कार्यस्थल वास्तु ऊर्जा (वाइब्स) के अनुसार आपको बनाते हैं।\"",
              style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, lineHeight = 18.sp),
              color = VividDarkRedStyle.HeadingRed,
              textAlign = TextAlign.Center,
            )
          }
        }
      }
    }

    // AFTER Point 2 explanation: Stepwise animated Vastu map (4 red spots -> green with Astrolabe Protection)
    VastuCorrectionAnimationCard()

    // 3. Your Karma Bandhan — unified box with Karma Bandhan luggage picture INSIDE (bigger callout font!)
    val karmaPreview = if (LocalInspectionMode.current) {
      painterResource(R.drawable.img_karma_luggage_person_1798104289795)
    } else {
      null
    }
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .testTag("karma_luggage_image_card"),
      shape = RoundedCornerShape(20.dp),
      color = VividDarkRedStyle.DeepRoyalPurple,
      border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.72f)),
      shadowElevation = 4.dp,
    ) {
      Column(
        modifier = Modifier.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        RedOnWhiteHeadingBox(
          titleEn = "3. Your Karma Bandhan (Paap Karmas — This Life & Last Lives)",
          titleHi = "3. आपका कर्म बंधन (पाप कर्म — इस जन्म और पूर्व जन्म के)",
          leadingContent = {
            Box(
              modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(VividDarkRedStyle.DeepRoyalPurple),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Default.AltRoute,
                contentDescription = "Your Karma Bandhan",
                tint = Color.White,
                modifier = Modifier.size(21.dp),
              )
            }
          },
        )
        Text(
          text = "Your sanchit paap karmas carry with you always, but they can be burnt also with true awareness, regret and naam jaap. We will suggest you according to your Kundali.",
          style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
          color = VividDarkRedStyle.BodyWhite,
        )
        Text(
          text = "आपके संचित पाप कर्म हमेशा आपके साथ चलते हैं, लेकिन सच्ची जागरूकता, पश्चाताप और नाम जाप से इन्हें जलाया (नष्ट किया) जा सकता है। हम आपकी कुंडली के अनुसार आपको सही जाप का सुझाव देंगे।",
          style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
          color = VividDarkRedStyle.BodyWhiteSoft,
        )
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(12.dp)),
        ) {
          AsyncImage(
            model = R.drawable.img_karma_luggage_person_1798104289795,
            contentDescription = "Person holding giant heavy luggage bundle on head symbolizing Karma Bandhan",
            placeholder = karmaPreview,
            error = karmaPreview,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
          Canvas(modifier = Modifier.fillMaxSize()) {
            val start = Offset(size.width * 0.58f, size.height * 0.34f)
            val end = Offset(size.width * 0.44f, size.height * 0.25f)
            drawLine(
              color = Color.Black.copy(alpha = 0.55f),
              start = start,
              end = end,
              strokeWidth = 5.dp.toPx(),
              cap = StrokeCap.Round,
            )
            drawLine(
              color = Color(0xFFFFD54F),
              start = start,
              end = end,
              strokeWidth = 3.dp.toPx(),
              cap = StrokeCap.Round,
            )
            val angle = atan2(end.y - start.y, end.x - start.x)
            val headLen = 11.dp.toPx()
            val p1 = Offset(end.x - headLen * cos(angle - 0.52f), end.y - headLen * sin(angle - 0.52f))
            val p2 = Offset(end.x - headLen * cos(angle + 0.52f), end.y - headLen * sin(angle + 0.52f))
            val arrowPath = Path().apply {
              moveTo(end.x, end.y)
              lineTo(p1.x, p1.y)
              lineTo(p2.x, p2.y)
              close()
            }
            drawPath(arrowPath, color = Color(0xFFFFD54F))
          }
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color.White,
            border = BorderStroke(1.6.dp, VividDarkRedStyle.HeadingRed),
            modifier = Modifier
              .align(Alignment.CenterEnd)
              .padding(end = 6.dp)
              .fillMaxWidth(0.45f),
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 9.dp, vertical = 8.dp),
              verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
              Text(
                text = "Karma Bandhan",
                color = VividDarkRedStyle.HeadingRed,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.ExtraBold,
              )
              Text(
                text = "Your this life & past life paap karmas",
                color = Color(0xFF4E342E),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 14.sp,
              )
              Text(
                text = "इस जन्म व पूर्व जन्म के पाप कर्म",
                color = VividDarkRedStyle.HeadingRed,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 13.sp,
              )
            }
          }
        }
      }
    }

    // AFTER Point 3 details: Animated Systematic Naam Jaap & Shrinking Luggage
    KarmaJaapFourStepAnimationCard()

    // Astrolabe Solution Note right after animation
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .testTag("daily_naam_jaap_note_card"),
      shape = RoundedCornerShape(16.dp),
      color = VividDarkRedStyle.DeepEmerald,
      border = BorderStroke(1.4.dp, Color.White.copy(alpha = 0.8f)),
      shadowElevation = 3.dp,
    ) {
      Column(
        modifier = Modifier.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        RedOnWhiteHeadingBox(
          titleEn = "Astrolabe Solution",
          titleHi = "एस्ट्रोलेब समाधान",
          leadingContent = {
            Box(
              modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(VividDarkRedStyle.DeepEmerald),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Default.NotificationsActive,
                contentDescription = "Astrolabe Solution",
                tint = Color.White,
                modifier = Modifier.size(18.dp),
              )
            }
          },
        )
        Text(
          text = "Astrolabe will daily send you your religion-related scientific Naam Jaap technique daily up to your package validity.",
          style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, lineHeight = 19.sp),
          color = VividDarkRedStyle.BodyWhite,
          textAlign = TextAlign.Start,
        )
        Text(
          text = "एस्ट्रोलेब आपके पैकेज की वैधता तक प्रतिदिन आपको आपके धर्म से जुड़ी वैज्ञानिक नाम जाप तकनीक भेजेगा।",
          style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
          color = VividDarkRedStyle.BodyWhiteSoft,
          textAlign = TextAlign.Start,
        )
        // Gurbani quote on Naam Jaap
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = Color(0xFF4A148C).copy(alpha = 0.72f),
          border = BorderStroke(1.2.dp, Color(0xFFFFD54F)),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("astrolabe_solution_gurbani_quote"),
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
          ) {
            Text(
              text = "ਨਾਨਕ ਦੁਖੀਆ ਸਭੁ ਸੰਸਾਰੁ ॥ ਸੋ ਸੁਖੀਆ ਜਿਸੁ ਨਾਮੁ ਅਧਾਰੁ ॥",
              style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.ExtraBold),
              color = Color(0xFFFFD54F),
              textAlign = TextAlign.Center,
            )
            Text(
              text = "Nanak Dukhiya Sabh Sansaar, So Sukhiya Jis Naam Aadhaar",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = Color.White,
              textAlign = TextAlign.Center,
            )
            Text(
              text = "All the world is in suffering; only the one supported by God's Naam is truly happy. · सारा संसार दुःखी है; वही सुखी है जिसे ईश्वर के नाम का आधार है।",
              style = MaterialTheme.typography.labelSmall,
              color = Color(0xFFFFF8E1),
              textAlign = TextAlign.Center,
            )
          }
        }
        // Karma Jaap buttons -> unique 108-chant tutorial + Daily Jaap page
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Button(
            onClick = { showJaap108Tutorial = true },
            colors = ButtonDefaults.buttonColors(
              containerColor = Color(0xFFFFD54F),
              contentColor = Color(0xFF1A1000),
            ),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .testTag("astrolabe_solution_karma_jaap_button"),
          ) {
            Text(
              text = "Karma Jaap (108 Tutorial)",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
              textAlign = TextAlign.Center,
            )
          }
          Button(
            onClick = onOpenJaap,
            colors = ButtonDefaults.buttonColors(
              containerColor = Color.White,
              contentColor = Color(0xFF0B5D32),
            ),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
            modifier = Modifier
              .heightIn(min = 48.dp)
              .testTag("astrolabe_solution_open_jaap_page_button"),
          ) {
            Text(
              text = "Jaap Page",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
            )
          }
        }
      }
    }

    // What We Are Offering Box — moved directly after 3rd point Astrolabe Solution details
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .testTag("conclusion_astrolabe_card"),
      shape = RoundedCornerShape(20.dp),
      color = VividDarkRedStyle.DeepIndigo,
      border = BorderStroke(1.6.dp, Color.White.copy(alpha = 0.85f)),
      shadowElevation = 5.dp,
    ) {
      Column(
        modifier = Modifier.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        RedOnWhiteHeadingBox(
          titleEn = "What We Are Offering\n(Rechargeable Effective Scientific Tested Remedy Packages in Astro & Vastu)",
          titleHi = "हम क्या प्रदान कर रहे हैं (ज्योतिष और वास्तु में रिचार्जेबल, प्रभावी, वैज्ञानिक व परखे हुए उपाय पैकेज)",
        )

        // Astrolab△E — Triangle of Life Brand Logo
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = Color(0xFF26160E),
          border = BorderStroke(1.4.dp, Color(0xFFFF4B45)),
          shadowElevation = 3.dp,
        ) {
          AstrolabTriangleBrandMark(
            textColor = Color(0xFFFFF8EE),
            triangleColor = Color(0xFFFF4B45),
            letterInTriangleColor = Color.White,
            sloganColor = Color(0xFFFF6E66),
            wordFontSize = 20.sp,
            triangleSize = 26.dp,
            letterFontSize = 13.sp,
            sloganFontSize = 12.sp,
            uppercaseWord = true,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
          )
        }

        Text(
          text = "Like you pay your electricity bill, your home / vehicle / personal loan instalment, recharge your mobile / TV connection, and pay monthly school / college fees — we introduced the time-based remedy Astrolab△E Triangle of Life (1-Astro, 2-Vastu, 3-Unique Naam Jaap technique) package for your growth in money, spiritual life, family relations, debt-free life, and removing stress, anxiety, and negativity in an honest way because:",
          style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
          color = VividDarkRedStyle.BodyWhite,
        )

        // Highlighted Motto Box: HONESTY IS THE BEST POLICY
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp),
          color = VividDarkRedStyle.HeadingBg,
          border = BorderStroke(1.8.dp, VividDarkRedStyle.HeadingRed),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 12.dp, vertical = 9.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Text(
              text = "HONESTY IS THE BEST POLICY",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
              color = VividDarkRedStyle.HeadingRed,
              textAlign = TextAlign.Center,
            )
            Text(
              text = "ईमानदारी ही सर्वोत्तम नीति है",
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
              color = VividDarkRedStyle.HeadingRed,
              textAlign = TextAlign.Center,
            )
          }
        }

        Text(
          text = "Astrolab△E is not God, but created with the blessing of the Ultimate — that's why it sounds good in today's context. We can't befool anyone, but with sincere effort we can attract masses to whom GOD will show and select the path — not everyone.",
          style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold, lineHeight = 19.sp),
          color = VividDarkRedStyle.BodyWhite,
        )

        HorizontalDivider(color = Color.White.copy(alpha = 0.35f))

        Text(
          text = "जिस प्रकार आप अपना बिजली का बिल भरते हैं, होम / वाहन / पर्सनल लोन की किस्त चुकाते हैं, मोबाइल / टीवी रिचार्ज कराते हैं और मासिक स्कूल / कॉलेज फीस देते हैं — उसी प्रकार हमने धन, आध्यात्मिक जीवन, पारिवारिक संबंधों में उन्नति, कर्ज-मुक्त जीवन और तनाव, चिंता व नकारात्मकता को दूर करने के लिए समय-आधारित समाधान पैकेज Astrolab△E — ट्रायंगल ऑफ लाइफ (1-ज्योतिष, 2-वास्तु, 3-अद्वितीय नाम जाप तकनीक) को ईमानदार तरीके से प्रस्तुत किया है, क्योंकि ईमानदारी ही सर्वोत्तम नीति है।",
          style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
          color = VividDarkRedStyle.BodyWhiteSoft,
        )
        Text(
          text = "Astrolab△E ईश्वर नहीं है, बल्कि परम शक्ति के आशीर्वाद से बनाया गया है — इसीलिए यह आज के समय में सही और सार्थक लगता है। हम किसी को धोखा नहीं दे सकते, लेकिन सच्चे और ईमानदार प्रयास से हम उन लोगों तक पहुँच सकते हैं जिन्हें ईश्वर स्वयं सही मार्ग दिखाएँगे और चुनेंगे — सभी को नहीं।",
          style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
          color = VividDarkRedStyle.BodyWhiteSoft,
        )

        // Final Blessing Box: MAY GOD BLESS YOU
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp),
          color = VividDarkRedStyle.HeadingBg,
          border = BorderStroke(1.8.dp, VividDarkRedStyle.HeadingRed),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Text(
              text = "MAY GOD BLESS YOU",
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
              color = VividDarkRedStyle.HeadingRed,
              textAlign = TextAlign.Center,
            )
            Text(
              text = "ईश्वर आपको आशीर्वाद दें",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              color = VividDarkRedStyle.HeadingRed,
              textAlign = TextAlign.Center,
            )
          }
        }
      }
    }

    // Custom cosmic signal illustration placed directly BEFORE "Our 5 Solution Packages"
    GodAstrolabeHomeSignalBanner(
      modifier = Modifier.fillMaxWidth(),
    )

    // 1. Copy of the 5 Packages Details (Text Only) directly after the cosmic signal banner
    val summaryColors = listOf(
      VividDarkRedStyle.DeepIndigo,
      VividDarkRedStyle.DeepCrimson,
      VividDarkRedStyle.DeepEmerald,
      VividDarkRedStyle.DeepSapphire,
      VividDarkRedStyle.DeepBurntOrange,
    )
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .testTag("homepage_packages_text_summary_card"),
      shape = RoundedCornerShape(20.dp),
      color = VividDarkRedStyle.DeepIndigo,
      border = BorderStroke(1.6.dp, Color.White.copy(alpha = 0.85f)),
      shadowElevation = 5.dp,
    ) {
      Column(
        modifier = Modifier.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        RedOnWhiteHeadingBox(
          titleEn = "Our 5 Solution Packages (Details Only)",
          titleHi = "हमारे 5 समाधान पैकेज (केवल विवरण)",
        )
        SOLUTION_PACKAGES.forEachIndexed { index, pkg ->
          val rowBg = summaryColors[index % summaryColors.size]
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = rowBg,
            border = BorderStroke(1.1.dp, Color.White.copy(alpha = 0.78f)),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
              ) {
                if (pkg.recommended) {
                  Box(
                    modifier = Modifier
                      .clip(RoundedCornerShape(6.dp))
                      .background(Color.White.copy(alpha = 0.22f))
                      .border(0.8.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                      .padding(horizontal = 8.dp, vertical = 2.dp),
                  ) {
                    Text(
                      text = "Suggested / सुझाया गया",
                      style = MaterialTheme.typography.labelSmall,
                      color = Color.White,
                      fontWeight = FontWeight.Bold,
                    )
                  }
                }
                Text(
                  text = pkg.title,
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                  color = VividDarkRedStyle.BodyWhite,
                )
                if (pkg.titleHindi.isNotBlank()) {
                  Text(
                    text = pkg.titleHindi,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = VividDarkRedStyle.BodyWhiteSoft,
                  )
                }
                Text(
                  text = if (pkg.durationLabelHindi.isNotBlank()) {
                    "${pkg.durationLabel} · ${pkg.durationLabelHindi}"
                  } else {
                    pkg.durationLabel
                  },
                  style = MaterialTheme.typography.bodySmall,
                  color = VividDarkRedStyle.BodyWhiteSoft,
                )
              }
              Text(
                text = pkg.priceLabel,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = VividDarkRedStyle.BodyWhite,
              )
            }
          }
        }
      }
    }

    // 2. Start Small box (moved from Choose Your Package to right after 5 packages details)
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = VividDarkRedStyle.DeepRoyalPurple,
      border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.75f)),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("homepage_start_small_card"),
    ) {
      Column(
        modifier = Modifier.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        RedOnWhiteHeadingBox(
          titleEn = "Start Small · Only Rs 200",
          titleHi = "छोटी शुरुआत · मात्र ₹200",
        )
        Text(
          text = "Don't worry — we are not asking you for a big amount. We just want Rs 200 for 2 weeks validity to experience the difference in your life pattern. If you experience betterment, you can continue with more packages.",
          style = MaterialTheme.typography.bodyMedium,
          color = VividDarkRedStyle.BodyWhite,
        )
        HorizontalDivider(color = Color.White.copy(alpha = 0.35f))
        Text(
          text = "चिंता न करें — हम आपसे कोई बड़ी राशि नहीं माँग रहे हैं। अपने जीवन में बदलाव अनुभव करने के लिए हम केवल 2 सप्ताह (14 दिन) की वैधता हेतु मात्र ₹200 चाहते हैं। यदि आपको सुधार का अनुभव हो, तो आप आगे के पैकेज जारी रख सकते हैं।",
          style = MaterialTheme.typography.bodySmall,
          color = VividDarkRedStyle.BodyWhiteSoft,
        )
      }
    }

    // 3. 50% Discount Scheme box (moved from Note box inside How It Works, placed after Start Small)
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = VividDarkRedStyle.DeepCrimson,
      border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.8f)),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("homepage_discount_scheme_card"),
    ) {
      Column(
        modifier = Modifier.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        val schemeActive = discountSchemeConfig.isCurrentlyEligible()
        val displayPct = if (discountSchemeConfig.isActive) discountSchemeConfig.safeDiscountPercent else 50
        RedOnWhiteHeadingBox(
          titleEn = "$displayPct% Discount Scheme",
          titleHi = "$displayPct% डिस्काउंट योजना",
        )
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = if (schemeActive) Color(0xFF1B5E20) else Color.White.copy(alpha = 0.16f),
          border = BorderStroke(1.2.dp, if (schemeActive) Color(0xFFA5D6A7) else Color.White.copy(alpha = 0.65f)),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("homepage_master_db_discount_details"),
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
          ) {
            if (discountSchemeConfig.isActive) {
              val fromTxt = DiscountSchemeConfig.formatDate(discountSchemeConfig.fromDateMillis)
              val toTxt = DiscountSchemeConfig.formatDate(discountSchemeConfig.toDateMillis)
              Text(
                text = if (schemeActive) {
                  "LIVE SCHEME · ${discountSchemeConfig.safeDiscountPercent}% OFF"
                } else {
                  "CONFIGURED SCHEME · ${discountSchemeConfig.safeDiscountPercent}% OFF (Outside Date Window)"
                },
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = Color.White,
              )
              Text(
                text = "Valid: $fromTxt to $toTxt",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = Color(0xFFFFF8E1),
              )
              Text(
                text = "मास्टर डेटाबेस योजना: ${discountSchemeConfig.safeDiscountPercent}% छूट · $fromTxt से $toTxt तक",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.94f),
              )
            } else {
              Text(
                text = "Scheme Status: Currently Inactive (Managed in Master DB)",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
              )
              Text(
                text = "छूट योजना की स्थिति: वर्तमान में निष्क्रिय (मास्टर डेटाबेस से नियंत्रित)",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.9f),
              )
            }
          }
        }
        Text(
          text = "Your Kundli chart alone is not responsible for your success. Your wife's chart, your kids' charts, your parents' charts, and your home/office Vastu all give collective results. For example, in your Kundli chart the 7th house represents your wife, and in your wife's chart the 7th house represents you — if your stars are giving good results but your wife's 7th house becomes very weak, it will surely adversely affect you, and vice versa. Similarly, even if your chart and all your family charts are all okay, if your home Vastu money direction is very weak, you will earn but money will not stay in your home — sudden expenses will come in some way and money will quickly go out from your home.",
          style = MaterialTheme.typography.bodySmall,
          color = VividDarkRedStyle.BodyWhite,
        )
        Text(
          text = "In a nutshell, your complete family plus your home/office Vastu treatment together will give a better overall result for your family. Since Rs 200 per person for 2 weeks is a bit expensive for the whole family, in consideration of this we introduced a very attractive discount system: if you purchase 5 or more packages, you will get a 50% discount per package.",
          style = MaterialTheme.typography.bodySmall,
          color = VividDarkRedStyle.BodyWhite,
          fontWeight = FontWeight.SemiBold,
        )
        Text(
          text = "This is our honest effort so everyone can achieve more in their lives and feel the power of Astrolab△E — Triangle of Life. I am sure with the grace of GOD, He will send and upgrade His creation He wants to — not everyone.",
          style = MaterialTheme.typography.bodySmall,
          color = VividDarkRedStyle.BodyWhite,
        )
        HorizontalDivider(color = Color.White.copy(alpha = 0.38f))
        Text(
          text = "आपकी सफलता के लिए केवल आपकी अकेली कुंडली जिम्मेदार नहीं होती। आपकी पत्नी की कुंडली, आपके बच्चों की कुंडली, माता-पिता की कुंडली और आपके घर/ऑफिस का वास्तु — ये सभी मिलकर सामूहिक परिणाम देते हैं। उदाहरण के लिए, आपकी कुंडली में 7वाँ भाव आपकी पत्नी को दर्शाता है और आपकी पत्नी की कुंडली में 7वाँ भाव आपको दर्शाता है — यदि आपके ग्रह अच्छे परिणाम दे रहे हैं लेकिन आपकी पत्नी का 7वाँ भाव बहुत कमजोर हो जाए, तो इसका सीधा प्रतिकूल प्रभाव आप पर पड़ेगा, और इसका उल्टा भी सच है। इसी प्रकार, यदि आपकी और आपके पूरे परिवार की कुंडलियाँ बिल्कुल ठीक हैं, लेकिन घर के वास्तु में धन की दिशा बहुत कमजोर है, तो आप कमाएँगे तो ज़रूर लेकिन पैसा घर में टिकेगा नहीं — किसी न किसी अचानक खर्च से धन तेजी से घर से बाहर निकल जाएगा।",
          style = MaterialTheme.typography.bodySmall,
          color = VividDarkRedStyle.BodyWhiteSoft,
        )
        Text(
          text = "संक्षेप में, आपके पूरे परिवार के साथ घर/ऑफिस के वास्तु का सामूहिक उपचार आपके परिवार के लिए कहीं बेहतर परिणाम देगा। हर व्यक्ति के लिए 2 सप्ताह हेतु ₹200 थोड़ा महंगा हो जाता है, इसलिए इसी बात को ध्यान में रखते हुए हमने एक आकर्षक डिस्काउंट सिस्टम शुरू किया है: यदि आप 5 या उससे अधिक पैकेज एक साथ लेते हैं, तो आपको प्रति पैकेज 50% की छूट मिलेगी।",
          style = MaterialTheme.typography.bodySmall,
          color = VividDarkRedStyle.BodyWhiteSoft,
          fontWeight = FontWeight.Medium,
        )
        Text(
          text = "यह हमारा ईमानदार प्रयास है ताकि हर कोई अपने जीवन में अधिक से अधिक हासिल कर सके और Astrolab△E — ट्रायंगल ऑफ लाइफ की शक्ति को महसूस कर सके। मुझे विश्वास है कि ईश्वर की कृपा से वे उसी को भेजेंगे और आगे बढ़ाएँगे जिसे वे चाहते हैं — सभी को नहीं।",
          style = MaterialTheme.typography.bodySmall,
          color = VividDarkRedStyle.BodyWhiteSoft,
        )
      }
    }

    // 4. How It Works box (moved after 50% Discount Scheme box with updated family package text)
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = VividDarkRedStyle.DeepTeal,
      border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.78f)),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("homepage_how_it_works_card"),
    ) {
      Column(
        modifier = Modifier.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        RedOnWhiteHeadingBox(
          titleEn = "How It Works",
          titleHi = "यह कैसे काम करता है",
        )
        Button(
          onClick = { showHowItWorksVideo = true },
          colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFFFFD54F),
            contentColor = Color(0xFF1A1000),
          ),
          shape = RoundedCornerShape(12.dp),
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("how_it_works_watch_video_button"),
        ) {
          Icon(
            imageVector = Icons.Default.PlayCircle,
            contentDescription = "Watch How It Works Animated Video",
            tint = Color(0xFFC62828),
            modifier = Modifier.size(22.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "How It Works — वीडियो देखें (108 Steps)",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
            textAlign = TextAlign.Center,
          )
        }
        Text(
          text = "We suggest you to go for 50% discounted family package (4 Kundli and 1 Vastu package). Before you were going for 1 person Rs 200, but now you are paying Rs 500 for 5 packages. When you pay for sample package Rs 500 by GPay & confirmed by us, our system will put you in waiting. When we do your solution of 9 planets in 12 rashis and 9 planets in 108 steps and Vastu treatment of your home, we will send you confirmation by SMS and WhatsApp number, and your time will start for 14 days. After completion of your time frame, your solution strategy will be finished by us. Carefully watch your 14 days solution time — after the solution days end, you will surely feel the difference. Rs 500 is a very nominal amount to check my research and solution with the grace of the Omnipresent.",
          style = MaterialTheme.typography.bodySmall,
          color = VividDarkRedStyle.BodyWhite,
        )
        Text(
          text = "हमारा सुझाव है कि आप 50% डिस्काउंटेड फैमिली पैकेज (4 कुंडली और 1 वास्तु पैकेज) चुनें। पहले आप 1 व्यक्ति के लिए ₹200 दे रहे थे, लेकिन अब आप 5 पैकेजों के लिए ₹500 का भुगतान कर रहे हैं। जब आप सैंपल पैकेज के लिए GPay द्वारा ₹500 का भुगतान करते हैं और हमारी ओर से इसकी पुष्टि हो जाती है, तो हमारा सिस्टम आपको प्रतीक्षा सूची (Waiting List) में जोड़ देता है। जब हम 12 राशियों में 9 ग्रहों और 108 कदमों में 9 ग्रहों का आपका समाधान तथा आपके घर के वास्तु का उपचार करते हैं, तो हम आपको SMS और WhatsApp नंबर पर पुष्टि (Confirmation) भेजते हैं और आपका 14 दिनों का समय शुरू हो जाता है। समय पूरा होने पर हमारी ओर से आपकी समाधान रणनीति पूरी कर दी जाती है। अपने 14 दिनों के समाधान समय को ध्यान से देखें — समाधान के दिन पूरे होने के बाद आपको निश्चित रूप से अंतर महसूस होगा। सर्वव्यापी ईश्वर की कृपा से मेरे शोध और समाधान को परखने के लिए ₹500 बहुत ही मामूली राशि है।",
          style = MaterialTheme.typography.bodySmall,
          color = VividDarkRedStyle.BodyWhiteSoft,
        )
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = VividDarkRedStyle.HeadingBg,
          border = BorderStroke(1.4.dp, VividDarkRedStyle.HeadingRed),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Text(
              text = "May God Bless You",
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
              color = VividDarkRedStyle.HeadingRed,
              textAlign = TextAlign.Center,
            )
            Text(
              text = "ईश्वर आपको आशीर्वाद दें",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              color = VividDarkRedStyle.HeadingRed,
              textAlign = TextAlign.Center,
            )
          }
        }
      }
    }

  }

  if (showHowItWorksVideo) {
    HowItWorksTutorialDialog(
      onDismiss = { showHowItWorksVideo = false },
      onChoosePackage = onOpenKundliTreatment,
    )
  }

  if (showJaap108Tutorial) {
    Unique108JaapTutorialDialog(
      onDismiss = { showJaap108Tutorial = false },
    )
  }
}

/**
 * Three Note Points (A, B, C) clubbed into ONE unified card before Daily Guidance & Sacred Sciences.
 * Each note heading uses a distinct accent color border/icon badge while keeping
 * a crisp WHITE heading base and bold RED text as requested.
 */
@Composable
fun DownfallNotesSection(
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier
      .fillMaxWidth()
      .testTag("downfall_notes_section"),
    shape = RoundedCornerShape(22.dp),
    color = VividDarkRedStyle.DeepIndigo,
    border = BorderStroke(1.6.dp, Color.White.copy(alpha = 0.72f)),
    shadowElevation = 5.dp,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Unified box title (white base, red text)
      RedOnWhiteHeadingBox(
        titleEn = "But Remember",
        titleHi = "परंतु याद रखें",
        leadingContent = {
          Box(
            modifier = Modifier
              .size(34.dp)
              .clip(CircleShape)
              .background(VividDarkRedStyle.DeepIndigo),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Default.Info,
              contentDescription = "But Remember",
              tint = Color.White,
              modifier = Modifier.size(19.dp),
            )
          }
        },
      )

      // Note A — Sapphire heading accent (White base, Red text)
      ClubbedNoteItem(
        accentColor = VividDarkRedStyle.DeepSapphire,
        icon = Icons.Default.Storefront,
        titleEn = "Note A. Environment (Current Market Status)",
        titleHi = "नोट A. वातावरण (वर्तमान बाजार की स्थिति)",
        bodyEn = "If you are working with outdated products and services, then no better results will you get. For example, you opened a readymade store on that road where customer footfall is very low and already opened readymade stores are not profitable.",
        bodyHi = "यदि आप पुराने (आउटडेटेड) उत्पादों और सेवाओं के साथ काम कर रहे हैं, तो आपको बेहतर परिणाम नहीं मिलेंगे। उदाहरण के लिए, आपने ऐसी सड़क पर रेडीमेड कपड़ों की दुकान खोली है जहाँ ग्राहकों की आवाजाही बहुत कम है और पहले से खुली रेडीमेड दुकानें लाभ में नहीं चल रही हैं।",
      )

      HorizontalDivider(color = Color.White.copy(alpha = 0.35f))

      // Note B — Emerald heading accent (White base, Red text)
      ClubbedNoteItem(
        accentColor = VividDarkRedStyle.DeepEmerald,
        icon = Icons.AutoMirrored.Filled.TrendingUp,
        titleEn = "Note B. Status & Mindset",
        titleHi = "नोट B. स्थिति और मानसिकता (स्टेटस और माइंडसेट)",
        bodyEn = "Suppose you are doing a private job of ₹10,000 per month — these Kundli and Vastu remedies will not make you a crorepati suddenly; you can say that is impossible. Yes, but you can get a better job environment, better relations with your boss and colleagues, some small increment, job satisfaction, or better job options that you can experience with a long-time treatment package.",
        bodyHi = "मान लीजिए आप ₹10,000 प्रति माह की प्राइवेट नौकरी कर रहे हैं — तो ये कुंडली और वास्तु उपाय आपको अचानक करोड़पति नहीं बना देंगे; आप इसे असंभव कह सकते हैं। हाँ, लेकिन लंबे समय के ट्रीटमेंट पैकेज के साथ आप बेहतर कार्य वातावरण, बॉस और सहकर्मियों से अच्छे संबंध, कुछ वेतन वृद्धि (इंक्रीमेंट), नौकरी में संतुष्टि या बेहतर नौकरी के अवसर अवश्य अनुभव कर सकते हैं।",
      )

      HorizontalDivider(color = Color.White.copy(alpha = 0.35f))

      // Note C — Burnt Orange heading accent (White base, Red text)
      ClubbedNoteItem(
        accentColor = VividDarkRedStyle.DeepBurntOrange,
        icon = Icons.Default.Info,
        titleEn = "Note C. Environment & Scale",
        titleHi = "नोट C. महत्वपूर्ण नोट (वातावरण और पैमाना)",
        bodyEn = "If you are facing Environment and Scale problems, you will get small results with a long treatment package. You can say: if you are falling step by step, you will stop falling — and step by step, you will start rising.",
        bodyHi = "यदि आप वातावरण (Environment) और पैमाने/स्तर (Scale) की समस्या का सामना कर रहे हैं, तो लंबे समय के ट्रीटमेंट पैकेज से आपको छोटे-छोटे परंतु ठोस परिणाम मिलेंगे। सरल शब्दों में: यदि आप कदम-दर-कदम नीचे गिर रहे थे, तो पहले आपका गिरना रुकेगा — और फिर कदम-दर-कदम आप ऊपर उठना (प्रगति करना) शुरू करेंगे।",
      )
    }
  }
}

@Composable
private fun ClubbedNoteItem(
  accentColor: Color,
  icon: ImageVector,
  titleEn: String,
  titleHi: String,
  bodyEn: String,
  bodyHi: String,
) {
  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(7.dp),
  ) {
    // Heading pill with distinct colored accent border & stripe, WHITE base, RED text
    Surface(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(12.dp),
      color = VividDarkRedStyle.HeadingBg,
      border = BorderStroke(2.2.dp, accentColor),
      shadowElevation = 2.dp,
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Box(
          modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(accentColor),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = icon,
            contentDescription = titleEn,
            tint = Color.White,
            modifier = Modifier.size(18.dp),
          )
        }
        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
          Text(
            text = titleEn,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = VividDarkRedStyle.HeadingRed,
          )
          Text(
            text = titleHi,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = VividDarkRedStyle.HeadingRed,
          )
        }
      }
    }
    Text(
      text = bodyEn,
      style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold, lineHeight = 19.sp),
      color = VividDarkRedStyle.BodyWhite,
    )
    Text(
      text = bodyHi,
      style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
      color = VividDarkRedStyle.BodyWhiteSoft,
    )
  }
}
