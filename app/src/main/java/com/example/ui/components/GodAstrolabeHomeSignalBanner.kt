package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R

/**
 * Custom cosmic signal illustration placed directly BEFORE "Our 5 Solution Packages" on the homepage:
 * - Smiling sun at top-left
 * - Sparkling white satellite labelled "GOD" at top heaven beaming signals down
 * - Mobile tower on left carrying the Astrolab△E logo beaming signals right to the family head's raised phone
 * - Smiling family standing in front of their smiling home
 * - Wavy road ribbon below displaying the exact 2-line recharge message
 */
@Composable
fun GodAstrolabeHomeSignalBanner(
  modifier: Modifier = Modifier,
  testTag: String = "home_god_signal_banner_card",
) {
  val isPreview = LocalInspectionMode.current
  val fallbackPainter = if (isPreview) painterResource(id = R.drawable.img_god_astrolabe_home_signal) else null

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .testTag(testTag),
    shape = RoundedCornerShape(20.dp),
    color = Color(0xFF0D213F),
    border = BorderStroke(1.8.dp, Color(0xFFFFD54F)),
    shadowElevation = 6.dp,
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      BoxWithConstraints(
        modifier = Modifier
          .fillMaxWidth()
          .aspectRatio(16f / 9f)
          .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
      ) {
        val w = maxWidth
        val h = maxHeight

        AsyncImage(
          model = R.drawable.img_god_astrolabe_home_signal,
          contentDescription = "Smiling sun, sparkling GOD satellite beaming cosmic signals to AstrolabE mobile tower, connecting to smiling family and home",
          contentScale = ContentScale.Crop,
          placeholder = fallbackPainter,
          error = fallbackPainter,
          modifier = Modifier.fillMaxSize(),
        )

        // Crisp sparkling "GOD" label docked neatly above/over the white satellite
        Box(
          modifier = Modifier
            .align(Alignment.TopCenter)
            .padding(top = h * 0.03f)
            .clip(RoundedCornerShape(999.dp))
            .background(
              Brush.horizontalGradient(
                listOf(
                  Color(0xFF0B1F44).copy(alpha = 0.88f),
                  Color(0xFF1A3A7A).copy(alpha = 0.92f),
                  Color(0xFF0B1F44).copy(alpha = 0.88f),
                ),
              ),
            )
            .border(1.4.dp, Color(0xFFFFF59D), RoundedCornerShape(999.dp))
            .padding(horizontal = 12.dp, vertical = 2.dp)
            .testTag("god_satellite_label"),
        ) {
          Text(
            text = "✦ GOD ✦",
            style = MaterialTheme.typography.labelSmall.copy(
              fontWeight = FontWeight.ExtraBold,
              letterSpacing = 1.6.sp,
            ),
            color = Color(0xFFFFFDE7),
          )
        }

        // Crisp Astrolab△E logo badge mounted beside/on the left mobile tower
        Surface(
          color = Color(0xFF10203E).copy(alpha = 0.90f),
          shape = RoundedCornerShape(8.dp),
          border = BorderStroke(1.2.dp, Color(0xFFFFD54F)),
          modifier = Modifier
            .align(Alignment.CenterStart)
            .offset(x = w * 0.03f, y = h * 0.14f)
            .testTag("tower_astrolabe_logo_badge"),
        ) {
          AstrolabTriangleBrandMark(
            textColor = Color(0xFFFFF8EE),
            triangleColor = Color(0xFFFF4B45),
            letterInTriangleColor = Color.White,
            sloganColor = Color(0xFFFFD54F),
            wordFontSize = 9.sp,
            triangleSize = 12.dp,
            letterFontSize = 7.sp,
            sloganFontSize = 7.sp,
            uppercaseWord = true,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
          )
        }
      }

      // Wavy-road 2-line message ribbon cleanly anchored directly beneath the smiling home
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .background(
            Brush.horizontalGradient(
              listOf(
                Color(0xFF121E4A),
                Color(0xFF1E2E6F),
                Color(0xFF121E4A),
              ),
            ),
          )
          .border(
            BorderStroke(0.9.dp, Color(0xFFFFD54F).copy(alpha = 0.55f)),
            shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp),
          )
          .padding(horizontal = 14.dp, vertical = 10.dp)
          .testTag("god_signal_road_message"),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
          Text(
            text = "Recharge You / Your Family / Home Life",
            style = MaterialTheme.typography.titleSmall.copy(
              fontWeight = FontWeight.ExtraBold,
              letterSpacing = 0.3.sp,
            ),
            color = Color(0xFFFFE082),
            textAlign = TextAlign.Center,
          )
          Text(
            text = "With the Help of Astrolab△E Astro + Vastu + Jaap Remedies",
            style = MaterialTheme.typography.labelLarge.copy(
              fontWeight = FontWeight.Bold,
            ),
            color = Color.White,
            textAlign = TextAlign.Center,
          )
        }
      }
    }
  }
}
