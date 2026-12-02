package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Dark Obsidian & Pitch Black Layered Surfaces
val BackgroundPitchBlack = Color(0xFF07070B)
val SurfaceObsidian = Color(0xFF0E1017)
val SurfaceObsidianElevated = Color(0xFF161925)
val SurfaceCard = Color(0xFF1B1E2D)
val SurfaceCardAlt = Color(0xFF212538)
val SurfaceCardBorder = Color(0xFF2B3046)
val SurfaceHighlightBorder = Color(0xFF3E4463)

// Electric Neon Pink / Cyber Fuchsia Accents
val NeonPinkPrimary = Color(0xFFFF2A85)
val NeonPinkSecondary = Color(0xFFFF5FA0)
val NeonPinkLight = Color(0xFFFF8EC2)
val NeonPinkContainer = Color(0xFF360B21)
val NeonPinkGlow = Color(0x38FF2A85)

// Secondary & Semantic Accents
val AccentPurple = Color(0xFFA855F7)
val AccentCyan = Color(0xFF22D3EE)
val AccentLimeGreen = Color(0xFF10B981)
val AccentAmber = Color(0xFFF59E0B)

// Typography & Text Shades
val TextPrimary = Color(0xFFF8FAFC)
val TextSecondary = Color(0xFFA3B1C6)
val TextTertiary = Color(0xFF6B7A93)
val TextPink = Color(0xFFFF7CA3)

// Code & Reasoning Box Colors
val ReasoningBoxBg = Color(0xFF10131E)
val ReasoningBorder = Color(0xFF262B42)
val CodeBlockBg = Color(0xFF0A0C12)
val CodeBlockHeaderBg = Color(0xFF141826)

// Xiaomi HyperOS Performance Colors
val HyperOsOrange = Color(0xFFFF7417)
val TurboActiveGreen = Color(0xFF10E88A)
val PerformanceBeastRed = Color(0xFFFF2E55)
val ColorErrorContainer = Color(0xFF3A1018)

// Cohesive Brushes for Atmospheric Polish
val BrandAccentBrush = Brush.linearGradient(
  colors = listOf(NeonPinkPrimary, AccentPurple)
)

val SurfaceHeroGradient = Brush.verticalGradient(
  colors = listOf(
    Color(0xFF181124),
    Color(0xFF11131E),
    SurfaceCard
  )
)

val CanvasAmbientGradient = Brush.verticalGradient(
  colors = listOf(
    Color(0xFF0D0A14),
    BackgroundPitchBlack,
    Color(0xFF060609)
  )
)
