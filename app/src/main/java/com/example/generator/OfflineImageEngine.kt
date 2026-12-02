package com.example.generator

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import com.example.core.localization.AppLanguage
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import java.io.File
import java.io.FileOutputStream
import java.util.Random
import kotlin.coroutines.coroutineContext
import kotlin.math.cos
import kotlin.math.sin

data class GenerationProgress(
  val step: Int,
  val totalSteps: Int,
  val currentStage: String,
  val previewBitmap: Bitmap? = null
)

enum class ProceduralArtPalette(
  val bgColors: IntArray,
  val primaryGlow: Int,
  val secondaryGlow: Int,
  val strokePrimary: Int,
  val strokeSecondary: Int,
  val usesIsometricGrid: Boolean = false,
  val usesCelRings: Boolean = false
) {
  CYBERPUNK(
    bgColors = intArrayOf(
      Color.rgb(10, 10, 16),
      Color.rgb(38, 10, 32),
      Color.rgb(66, 8, 42),
      Color.rgb(6, 6, 10)
    ),
    primaryGlow = Color.argb(90, 255, 42, 133),
    secondaryGlow = Color.argb(60, 0, 229, 255),
    strokePrimary = Color.argb(175, 255, 60, 160),
    strokeSecondary = Color.argb(145, 0, 229, 255)
  ),
  ANIME_MANGA(
    bgColors = intArrayOf(
      Color.rgb(18, 12, 34),
      Color.rgb(52, 24, 68),
      Color.rgb(88, 36, 94),
      Color.rgb(14, 10, 24)
    ),
    primaryGlow = Color.argb(95, 255, 118, 188),
    secondaryGlow = Color.argb(65, 255, 210, 110),
    strokePrimary = Color.argb(180, 255, 190, 225),
    strokeSecondary = Color.argb(160, 140, 220, 255),
    usesCelRings = true
  ),
  PHOTOREALISTIC(
    bgColors = intArrayOf(
      Color.rgb(12, 18, 26),
      Color.rgb(24, 38, 52),
      Color.rgb(42, 32, 26),
      Color.rgb(10, 12, 16)
    ),
    primaryGlow = Color.argb(85, 255, 178, 102),
    secondaryGlow = Color.argb(60, 96, 178, 255),
    strokePrimary = Color.argb(150, 255, 200, 140),
    strokeSecondary = Color.argb(135, 130, 195, 255)
  ),
  DIGITAL_3D(
    bgColors = intArrayOf(
      Color.rgb(10, 16, 30),
      Color.rgb(18, 34, 68),
      Color.rgb(48, 20, 82),
      Color.rgb(8, 10, 20)
    ),
    primaryGlow = Color.argb(90, 138, 110, 255),
    secondaryGlow = Color.argb(70, 0, 230, 184),
    strokePrimary = Color.argb(165, 164, 138, 255),
    strokeSecondary = Color.argb(155, 42, 236, 198)
  ),
  ISOMETRIC_VECTOR(
    bgColors = intArrayOf(
      Color.rgb(8, 20, 24),
      Color.rgb(14, 38, 42),
      Color.rgb(22, 48, 44),
      Color.rgb(7, 14, 18)
    ),
    primaryGlow = Color.argb(85, 0, 229, 255),
    secondaryGlow = Color.argb(70, 255, 145, 0),
    strokePrimary = Color.argb(185, 0, 229, 255),
    strokeSecondary = Color.argb(165, 255, 171, 64),
    usesIsometricGrid = true
  );

  companion object {
    fun resolve(artStyle: String, prompt: String): ProceduralArtPalette {
      val s = artStyle.lowercase()
      val p = prompt.lowercase()
      return when {
        s.contains("anime") || s.contains("manga") || p.contains("انیمه") || p.contains("anime") -> ANIME_MANGA
        s.contains("photo") || s.contains("8k") || p.contains("واقع") || p.contains("photo") -> PHOTOREALISTIC
        s.contains("3d") || s.contains("digital") || p.contains("سه بعدی") || p.contains("3d") -> DIGITAL_3D
        s.contains("isometric") || s.contains("vector") || p.contains("ایزومتریک") || p.contains("vector") -> ISOMETRIC_VECTOR
        else -> CYBERPUNK
      }
    }
  }
}

object OfflineImageEngine {

  /**
   * Generates a lightweight procedural preview locally. This is not a diffusion model and does
   * not load the selected image-model slot.
   */
  suspend fun generateArtworkOffline(
    context: Context,
    prompt: String,
    artStyle: String = "Cyberpunk Dark Pink",
    steps: Int = 20,
    seed: Long = System.currentTimeMillis(),
    language: AppLanguage = AppLanguage.FA,
    onProgress: (GenerationProgress) -> Unit
  ): String {
    val safeSteps = steps.coerceIn(5, 50)
    val width = 768
    val height = 768
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val random = Random(seed xor prompt.hashCode().toLong() xor artStyle.hashCode().toLong())
    val palette = ProceduralArtPalette.resolve(artStyle, prompt)

    val stagePrep = if (language == AppLanguage.FA) "آماده‌سازی بوم تصویر محلی..." else "Preparing local preview canvas..."
    onProgress(GenerationProgress(1, safeSteps, stagePrep))
    delay(90)
    coroutineContext.ensureActive()

    // Base background gradient tailored to selected style
    val baseGrad = LinearGradient(
      0f, 0f, width.toFloat(), height.toFloat(),
      palette.bgColors,
      floatArrayOf(0f, 0.35f, 0.75f, 1f),
      Shader.TileMode.CLAMP
    )
    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), Paint().apply { shader = baseGrad })

    if (palette.usesIsometricGrid) {
      val gridPaint = Paint().apply {
        isAntiAlias = true
        style = Paint.Style.STROKE
        strokeWidth = 1.5f
        color = Color.argb(46, 0, 229, 255)
      }
      val spacing = 64f
      var x = -height.toFloat()
      while (x < width + height) {
        canvas.drawLine(x, 0f, x + height * 0.58f, height.toFloat(), gridPaint)
        canvas.drawLine(x + height * 0.58f, 0f, x, height.toFloat(), gridPaint)
        x += spacing
      }
    }

    val stages = if (language == AppLanguage.FA) {
      listOf(
        "ترسیم زمینهٔ گرادیانی...",
        "رسم خطوط و شکل‌های هندسی...",
        "ترکیب رنگ‌های انتخاب‌شده...",
        "تکمیل جزئیات گرافیکی...",
        "آماده‌سازی پیش‌نمایش..."
      )
    } else {
      listOf(
        "Rendering gradient backdrop...",
        "Drawing procedural geometry...",
        "Blending selected style palette...",
        "Refining visual layers...",
        "Finalizing local preview..."
      )
    }

    for (step in 2..safeSteps) {
      coroutineContext.ensureActive()
      val stageName = stages[(step - 2) % stages.size]
      delay(65)
      coroutineContext.ensureActive()

      val layerPaint = Paint().apply {
        isAntiAlias = true
        style = Paint.Style.FILL
      }

      val cx = width / 2f + (random.nextFloat() - 0.5f) * 180f
      val cy = height / 2f + (random.nextFloat() - 0.5f) * 180f
      val radius = 150f + (step * 6f)

      val glowShader = RadialGradient(
        cx, cy, radius,
        intArrayOf(
          palette.primaryGlow,
          palette.secondaryGlow,
          Color.TRANSPARENT
        ),
        floatArrayOf(0f, 0.55f, 1f),
        Shader.TileMode.CLAMP
      )
      layerPaint.shader = glowShader
      canvas.drawCircle(cx, cy, radius, layerPaint)

      val linePaint = Paint().apply {
        isAntiAlias = true
        style = Paint.Style.STROKE
        strokeWidth = if (palette.usesCelRings) 3.5f else 2f + (random.nextFloat() * 3.5f)
        color = if (random.nextBoolean()) palette.strokePrimary else palette.strokeSecondary
      }

      if (palette.usesIsometricGrid) {
        val boxW = 48f + random.nextFloat() * 88f
        val left = (cx - boxW / 2f).coerceIn(32f, width - boxW - 32f)
        val top = (cy - boxW / 2f).coerceIn(32f, height - boxW - 32f)
        canvas.drawRect(left, top, left + boxW, top + boxW, linePaint)
      } else {
        val path = Path()
        path.moveTo(random.nextFloat() * width, random.nextFloat() * height)
        for (k in 0..3) {
          path.quadTo(
            random.nextFloat() * width,
            random.nextFloat() * height,
            random.nextFloat() * width,
            random.nextFloat() * height
          )
        }
        canvas.drawPath(path, linePaint)
      }

      if (step % 4 == 0 || step == safeSteps) {
        onProgress(GenerationProgress(step, safeSteps, stageName, Bitmap.createBitmap(bitmap)))
      }
    }

    // Central focal orb / geometric motif
    val subjectPaint = Paint().apply {
      isAntiAlias = true
      style = Paint.Style.FILL
    }
    val coreGlow = RadialGradient(
      width / 2f, height / 2f, 220f,
      intArrayOf(
        Color.argb(235, 255, 255, 255),
        palette.primaryGlow,
        palette.secondaryGlow,
        Color.TRANSPARENT
      ),
      floatArrayOf(0f, 0.28f, 0.68f, 1f),
      Shader.TileMode.CLAMP
    )
    subjectPaint.shader = coreGlow
    canvas.drawCircle(width / 2f, height / 2f, 220f, subjectPaint)

    val ringPaint = Paint().apply {
      isAntiAlias = true
      style = Paint.Style.STROKE
      strokeWidth = if (palette.usesCelRings) 5f else 3.5f
      color = palette.strokePrimary
    }
    val ringNodes = if (palette.usesIsometricGrid) 6 else 12
    for (i in 0 until ringNodes) {
      val angle = (i * (360.0 / ringNodes)) * Math.PI / 180.0
      val rx = width / 2f + (142 * cos(angle)).toFloat()
      val ry = height / 2f + (142 * sin(angle)).toFloat()
      canvas.drawCircle(rx, ry, if (palette.usesCelRings) 20f else 15f, ringPaint)
    }

    val stageSave = if (language == AppLanguage.FA) "ذخیرهٔ تصویر محلی..." else "Saving local preview..."
    onProgress(GenerationProgress(safeSteps, safeSteps, stageSave))
    delay(80)
    coroutineContext.ensureActive()

    val outputFile = File(context.filesDir, "gen_ai_${System.currentTimeMillis()}.png")
    FileOutputStream(outputFile).use { out ->
      bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
    }

    return outputFile.absolutePath
  }
}
