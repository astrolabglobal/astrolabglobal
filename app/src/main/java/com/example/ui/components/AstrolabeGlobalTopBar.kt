package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * High-contrast persistent top brand strip displaying the Astrolab△E logo
 * on every secondary page of the app so it is clearly legible on light themes.
 */
@Composable
fun AstrolabeGlobalTopBar(
  modifier: Modifier = Modifier,
) {
  Surface(
    color = Color(0xFF1F122E),
    shadowElevation = 5.dp,
    modifier = modifier
      .fillMaxWidth()
      .testTag("global_top_astrolabe_logo"),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .background(
            Brush.horizontalGradient(
              colors = listOf(
                Color(0xFF1F122E),
                Color(0xFF331847),
                Color(0xFF2B1810),
              ),
            ),
          )
          .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.Center,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          AstrolabTriangleBrandMark(
            textColor = Color(0xFFFFF8EE),
            triangleColor = Color(0xFFFF6E6A),
            triangleFillColor = Color(0xFFD32F2F),
            letterInTriangleColor = Color.White,
            sloganColor = Color(0xFFFFD54F),
            wordFontSize = 18.sp,
            triangleSize = 24.dp,
            letterFontSize = 12.sp,
            sloganFontSize = 11.sp,
            uppercaseWord = true,
          )
        }
      }
      HorizontalDivider(thickness = 1.5.dp, color = Color(0xFFFFD54F))
    }
  }
}
