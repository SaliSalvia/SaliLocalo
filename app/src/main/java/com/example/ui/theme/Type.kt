package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

/**
 * Bundled Google Fonts (res/font/) supporting crisp bilingual Persian + English UI,
 * geometric tech display headings, and monospace code/telemetry readouts.
 */
val SaliUiFontFamily = FontFamily(
  Font(R.font.vazirmatn, FontWeight.Normal)
)

val SaliBrandFontFamily = FontFamily(
  Font(R.font.space_grotesk, FontWeight.Normal)
)

val SaliMonoFontFamily = FontFamily(
  Font(R.font.jetbrains_mono, FontWeight.Normal)
)

/**
 * Compact, high-legibility type scale tuned for Persian RTL and English LTR layouts.
 * Generous line heights keep multi-line Persian and mixed technical copy balanced.
 */
val Typography =
  Typography(
    displaySmall =
      TextStyle(
        fontFamily = SaliUiFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.2).sp
      ),
    headlineMedium =
      TextStyle(
        fontFamily = SaliUiFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 30.sp,
        letterSpacing = 0.sp
      ),
    titleLarge =
      TextStyle(
        fontFamily = SaliUiFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 26.sp,
        letterSpacing = 0.sp
      ),
    titleMedium =
      TextStyle(
        fontFamily = SaliUiFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.sp
      ),
    bodyLarge =
      TextStyle(
        fontFamily = SaliUiFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.sp
      ),
    bodyMedium =
      TextStyle(
        fontFamily = SaliUiFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 21.sp,
        letterSpacing = 0.sp
      ),
    bodySmall =
      TextStyle(
        fontFamily = SaliUiFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 11.5.sp,
        lineHeight = 17.sp,
        letterSpacing = 0.sp
      ),
    labelLarge =
      TextStyle(
        fontFamily = SaliUiFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.sp
      ),
    labelMedium =
      TextStyle(
        fontFamily = SaliUiFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.sp
      ),
    labelSmall =
      TextStyle(
        fontFamily = SaliUiFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.15.sp
      )
  )
