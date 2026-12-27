package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PlayfairDisplayFontFamily

private val BrandRed = Color(0xFFFF5252)

/**
 * Brand lockup displaying "Astrolab" followed tightly by the capital letter "E"
 * enclosed inside a vibrant red triangle aligned on the same baseline as "Astrolab",
 * with the stylish red "Triangle of Life" slogan right-aligned flush to the right
 * edge of the triangle.
 */
@Composable
fun AstrolabTriangleBrandMark(
  textColor: Color = Color(0xFFFFF8EE),
  triangleColor: Color = BrandRed,
  triangleFillColor: Color = Color.Transparent,
  letterInTriangleColor: Color = Color.White,
  sloganColor: Color = BrandRed,
  wordFontSize: TextUnit = 26.sp,
  triangleSize: Dp = 32.dp,
  letterFontSize: TextUnit = 15.sp,
  sloganFontSize: TextUnit = 14.sp,
  horizontalAlignment: Alignment.Horizontal = Alignment.End,
  uppercaseWord: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val prefix = if (uppercaseWord) "ASTROLAB" else "Astrolab"
  val eLetter = "E"
  val slogan = "Triangle of Life"

  // IntrinsicSize.Max pins the Column width to the exact Astrolab + Triangle width
  // so right-aligning the slogan lines it up flush with the triangle's right edge.
  Column(
    modifier = modifier.width(IntrinsicSize.Max),
    horizontalAlignment = Alignment.End,
    verticalArrangement = Arrangement.spacedBy(0.dp),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Text(
        text = prefix,
        color = textColor,
        style = TextStyle(
          fontSize = wordFontSize,
          fontWeight = FontWeight.Bold,
          lineHeight = wordFontSize,
          letterSpacing = if (uppercaseWord) 0.7.sp else 0.sp,
          platformStyle = PlatformTextStyle(includeFontPadding = false),
        ),
        modifier = Modifier.alignByBaseline(),
      )
      Box(
        modifier = Modifier
          .size(triangleSize)
          .alignBy { it.measuredHeight },
        contentAlignment = Alignment.Center,
      ) {
        Canvas(modifier = Modifier.matchParentSize()) {
          val strokePx = 2.dp.toPx()
          val half = strokePx / 2f
          val path = Path().apply {
            moveTo(size.width * 0.5f, half)
            lineTo(size.width - half, size.height - half)
            lineTo(half, size.height - half)
            close()
          }
          if (triangleFillColor.alpha > 0f) {
            drawPath(path = path, color = triangleFillColor)
          }
          drawPath(
            path = path,
            color = triangleColor,
            style = Stroke(
              width = strokePx,
              cap = StrokeCap.Round,
              join = StrokeJoin.Round,
            ),
          )
        }
        Text(
          text = eLetter,
          color = letterInTriangleColor,
          style = TextStyle(
            fontSize = letterFontSize,
            fontWeight = FontWeight.ExtraBold,
            lineHeight = letterFontSize,
            platformStyle = PlatformTextStyle(includeFontPadding = false),
          ),
          textAlign = TextAlign.Center,
          modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(bottom = triangleSize * 0.14f),
        )
      }
    }
    Text(
      text = slogan,
      color = sloganColor,
      style = TextStyle(
        fontFamily = PlayfairDisplayFontFamily,
        fontSize = sloganFontSize,
        fontWeight = FontWeight.Bold,
        fontStyle = FontStyle.Italic,
        lineHeight = sloganFontSize * 1.1f,
        letterSpacing = 0.5.sp,
        platformStyle = PlatformTextStyle(includeFontPadding = false),
      ),
      textAlign = TextAlign.End,
      maxLines = 1,
      modifier = Modifier
        .fillMaxWidth()
        .offset(y = (-1).dp),
    )
  }
}
