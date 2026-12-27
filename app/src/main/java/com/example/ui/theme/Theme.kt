package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val AstrolabeColorScheme = lightColorScheme(
  primary = ChampagneGold,
  onPrimary = Color.White,
  primaryContainer = GoldContainer,
  onPrimaryContainer = ChampagneGold,
  secondary = TrineTeal,
  onSecondary = Color.White,
  secondaryContainer = TrineTealContainer,
  onSecondaryContainer = TrineTeal,
  tertiary = AmethystGlow,
  onTertiary = Color.White,
  tertiaryContainer = AmethystContainer,
  onTertiaryContainer = AmethystGlow,
  background = ObsidianNight,
  onBackground = StarlightIvory,
  surface = MidnightSurface,
  onSurface = StarlightIvory,
  surfaceVariant = IndigoElevated,
  onSurfaceVariant = StarlightMuted,
  surfaceContainerLowest = MidnightSurface,
  surfaceContainerLow = ObsidianNight,
  surfaceContainer = IndigoElevated,
  surfaceContainerHigh = IndigoCardHighest,
  surfaceContainerHighest = IndigoCardHighest,
  outline = CelestialOutline,
  outlineVariant = CelestialOutlineSubtle,
  error = SquareCopper,
  onError = Color.White,
  errorContainer = SquareCopperContainer,
  onErrorContainer = SquareCopper,
)

private val AstrolabeShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(22.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun AstrolabeTheme(content: @Composable () -> Unit) {
  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as? Activity)?.window ?: return@SideEffect
      val insetsController = WindowCompat.getInsetsController(window, view)
      insetsController.isAppearanceLightStatusBars = true
      insetsController.isAppearanceLightNavigationBars = true
    }
  }
  MaterialTheme(
    colorScheme = AstrolabeColorScheme,
    typography = AstrolabeTypography,
    shapes = AstrolabeShapes,
    content = content,
  )
}
