package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Carbon & Charcoal Black Layered Surfaces
val BackgroundPitchBlack = Color(0xFF0A0A0F)
val SurfaceObsidian = Color(0xFF121218)
val SurfaceObsidianElevated = Color(0xFF1A1A23)
val SurfaceCard = Color(0xFF1F202B)
val SurfaceCardAlt = Color(0xFF282A38)
val SurfaceCardBorder = Color(0xFF333647)
val SurfaceHighlightBorder = Color(0xFF4C4F69)

// Semantic Violet & Ember Named Aliases
val CarbonBlack = BackgroundPitchBlack
val CharcoalSurface = SurfaceObsidian
val CharcoalElevated = SurfaceObsidianElevated
val SlateGraySurface = SurfaceCard
val SlateGrayBorder = SurfaceCardBorder
val VioletPrimary = Color(0xFF8B5CF6)
val VioletBright = Color(0xFFA78BFA)
val VioletLight = Color(0xFFC4B5FD)
val VioletContainer = Color(0xFF231742)
val EmberOrange = Color(0xFFFF6A1A)
val EmberGlow = Color(0xFFFB923C)
val EmberContainer = Color(0xFF381A0B)

// Primary Brand Accents (Mapped to Electric Violet Purple)
val NeonPinkPrimary = VioletPrimary
val NeonPinkSecondary = VioletBright
val NeonPinkLight = VioletLight
val NeonPinkContainer = VioletContainer
val NeonPinkGlow = Color(0x408B5CF6)

// Secondary & Semantic Accents
val AccentPurple = Color(0xFFA855F7)
val AccentCyan = Color(0xFF38BDF8)
val AccentLimeGreen = Color(0xFF10B981)
val AccentAmber = Color(0xFFF59E0B)

// Typography & Neutral Gray Shades
val TextPrimary = Color(0xFFF3F4F6)
val TextSecondary = Color(0xFFA1A7B5)
val TextTertiary = Color(0xFF6B7280)
val TextPink = Color(0xFFB794F4)

// Code & Reasoning Box Colors
val ReasoningBoxBg = Color(0xFF13131C)
val ReasoningBorder = Color(0xFF2D2E42)
val CodeBlockBg = Color(0xFF0C0C12)
val CodeBlockHeaderBg = Color(0xFF171722)

// Hardware & Glowing Ember Performance Colors
val HyperOsOrange = EmberOrange
val TurboActiveGreen = Color(0xFF10B981)
val PerformanceBeastRed = Color(0xFFEF4444)
val ColorErrorContainer = Color(0xFF3B1218)

// Cohesive Brushes for Atmospheric Polish
val BrandAccentBrush = Brush.linearGradient(
  colors = listOf(Color(0xFF7C3AED), VioletPrimary, EmberOrange)
)

val VioletEmberBrush = Brush.linearGradient(
  colors = listOf(VioletPrimary, EmberGlow)
)

val EmberAccentBrush = Brush.linearGradient(
  colors = listOf(EmberOrange, EmberGlow)
)

val SurfaceHeroGradient = Brush.verticalGradient(
  colors = listOf(
    Color(0xFF211834),
    Color(0xFF171721),
    SurfaceCard
  )
)

val CanvasAmbientGradient = Brush.verticalGradient(
  colors = listOf(
    Color(0xFF120E1D),
    BackgroundPitchBlack,
    Color(0xFF08080C)
  )
)
