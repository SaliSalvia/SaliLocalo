package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val AppShapes = Shapes(
  extraSmall = RoundedCornerShape(8.dp),
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(20.dp),
  extraLarge = RoundedCornerShape(28.dp)
)

private val SalviaVioletEmberColorScheme = darkColorScheme(
  primary = VioletPrimary,
  onPrimary = BackgroundPitchBlack,
  primaryContainer = VioletContainer,
  onPrimaryContainer = VioletLight,

  secondary = EmberOrange,
  onSecondary = BackgroundPitchBlack,
  secondaryContainer = EmberContainer,
  onSecondaryContainer = EmberGlow,

  tertiary = AccentPurple,
  onTertiary = BackgroundPitchBlack,

  background = BackgroundPitchBlack,
  onBackground = TextPrimary,

  surface = SurfaceObsidian,
  onSurface = TextPrimary,
  surfaceVariant = SurfaceObsidianElevated,
  onSurfaceVariant = TextSecondary,
  surfaceContainerLowest = BackgroundPitchBlack,
  surfaceContainerLow = SurfaceObsidian,
  surfaceContainer = SurfaceObsidianElevated,
  surfaceContainerHigh = SurfaceCard,
  surfaceContainerHighest = SurfaceCardAlt,

  outline = SurfaceCardBorder,
  outlineVariant = ReasoningBorder,

  error = PerformanceBeastRed,
  onError = TextPrimary,
  errorContainer = ColorErrorContainer,
  onErrorContainer = TextPrimary,

  surfaceTint = VioletPrimary
)

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true,
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit
) {
  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as? Activity)?.window
      if (window != null) {
        val insetsController = WindowCompat.getInsetsController(window, view)
        insetsController.isAppearanceLightStatusBars = false
        insetsController.isAppearanceLightNavigationBars = false
      }
    }
  }

  MaterialTheme(
    colorScheme = SalviaVioletEmberColorScheme,
    typography = Typography,
    shapes = AppShapes,
    content = content
  )
}
