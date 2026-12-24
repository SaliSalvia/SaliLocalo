package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.core.localization.AppLanguage
import com.example.core.localization.AppStrings
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioPageFrame
import com.example.ui.components.StudioPillBadge
import com.example.ui.components.StudioSectionHeader
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.BackgroundPitchBlack
import com.example.ui.theme.NeonPinkContainer
import com.example.ui.theme.NeonPinkLight
import com.example.ui.theme.NeonPinkPrimary
import com.example.ui.theme.PerformanceBeastRed
import com.example.ui.theme.SaliMonoFontFamily
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardBorder
import com.example.ui.theme.TextPink
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.viewmodel.MainViewModel
import java.io.File

@Composable
fun ImageHubScreen(
  viewModel: MainViewModel,
  modifier: Modifier = Modifier
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val lang = uiState.appLanguage
  val context = LocalContext.current

  var promptText by remember(lang) {
    mutableStateOf(
      if (lang == AppLanguage.FA) {
        "گوی هوشمند با نورپردازی بنفش ویولت و شعلهٔ نارنجی ذغالی روی پس‌زمینه مشکی کربنی"
      } else {
        "Electric violet and glowing ember geometric orb on carbon black"
      }
    )
  }
  var selectedStyle by remember { mutableStateOf("Violet & Ember") }
  var steps by remember { mutableFloatStateOf(15f) }

  val styles = listOf(
    "Violet & Ember",
    "Anime / Manga Style",
    "Photorealistic 8K",
    "Digital Art & 3D Render",
    "Isometric Vector"
  )

  StudioPageFrame(modifier = modifier) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
      StudioSectionHeader(
        icon = Icons.Default.Palette,
        title = AppStrings.imageTitle(lang),
        subtitle = AppStrings.imageSubtitle(lang),
        accent = NeonPinkPrimary,
        trailing = {
          StudioPillBadge(
            text = if (lang == AppLanguage.FA) "پیش‌نمایش" else "Preview",
            accent = AccentAmber
          )
        }
      )

      Spacer(modifier = Modifier.height(10.dp))

      StudioCard(
        borderColor = AccentAmber.copy(alpha = 0.4f),
        contentPadding = 11.dp
      ) {
        Text(
          text = AppStrings.imageNoticeBanner(lang),
          color = TextSecondary,
          fontSize = 11.sp,
          lineHeight = 16.sp
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      OutlinedTextField(
        value = promptText,
        onValueChange = { promptText = it },
        placeholder = { Text(AppStrings.imagePromptHint(lang), color = TextTertiary, fontSize = 13.sp) },
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 96.dp)
          .testTag("image_prompt_input"),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
          focusedContainerColor = SurfaceCard,
          unfocusedContainerColor = SurfaceCard,
          focusedBorderColor = NeonPinkPrimary,
          unfocusedBorderColor = SurfaceCardBorder,
          focusedTextColor = TextPrimary,
          unfocusedTextColor = TextPrimary
        ),
        maxLines = 3
      )

      Spacer(modifier = Modifier.height(14.dp))

      Text(text = AppStrings.imageStyleTitle(lang), color = TextPink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
      Spacer(modifier = Modifier.height(6.dp))
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        styles.forEach { style ->
          val isSelected = style == selectedStyle
          Box(
            modifier = Modifier
              .heightIn(min = 48.dp)
              .clip(RoundedCornerShape(999.dp))
              .background(if (isSelected) NeonPinkContainer else SurfaceCard)
              .border(1.dp, if (isSelected) NeonPinkPrimary else SurfaceCardBorder, RoundedCornerShape(999.dp))
              .clickable { selectedStyle = style }
              .padding(horizontal = 13.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = style,
              color = if (isSelected) NeonPinkLight else TextSecondary,
              fontSize = 11.5.sp,
              fontWeight = FontWeight.SemiBold
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Text(text = "${AppStrings.imageStepsLabel(lang)}: ${steps.toInt()}", color = TextSecondary, fontSize = 12.sp)
        Text(
          text = if (steps > 18) {
            if (lang == AppLanguage.FA) "جزئیات بیشتر" else "Higher detail"
          } else {
            if (lang == AppLanguage.FA) "سریع و سبک" else "Fast & crisp"
          },
          color = NeonPinkLight,
          fontSize = 11.sp
        )
      }
      Slider(
        value = steps,
        onValueChange = { steps = it },
        valueRange = 8f..30f,
        steps = 21,
        colors = SliderDefaults.colors(
          thumbColor = NeonPinkPrimary,
          activeTrackColor = NeonPinkPrimary,
          inactiveTrackColor = SurfaceCardBorder
        )
      )

      Spacer(modifier = Modifier.height(12.dp))

      if (uiState.isGeneratingImage) {
        StudioCard(borderColor = NeonPinkPrimary) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = NeonPinkPrimary, strokeWidth = 2.dp)
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = "${uiState.imageProgress?.step ?: 1} / ${uiState.imageProgress?.totalSteps ?: steps.toInt()}",
              color = NeonPinkLight,
              fontSize = 13.sp,
              fontFamily = SaliMonoFontFamily,
              fontWeight = FontWeight.Bold
            )
          }
          Spacer(modifier = Modifier.height(8.dp))
          Text(text = uiState.imageProgress?.currentStage ?: "", color = TextSecondary, fontSize = 11.5.sp)
          Spacer(modifier = Modifier.height(8.dp))
          LinearProgressIndicator(
            progress = { (uiState.imageProgress?.step?.toFloat() ?: 1f) / (uiState.imageProgress?.totalSteps?.toFloat() ?: steps) },
            modifier = Modifier
              .fillMaxWidth()
              .height(6.dp)
              .clip(CircleShape),
            color = NeonPinkPrimary,
            trackColor = SurfaceCardBorder
          )
          Spacer(modifier = Modifier.height(10.dp))
          Button(
            onClick = { viewModel.stopGeneration() },
            colors = ButtonDefaults.buttonColors(containerColor = PerformanceBeastRed),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 48.dp)
          ) {
            Icon(Icons.Default.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(AppStrings.stop(lang), fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
          }
        }
      } else {
        Button(
          onClick = {
            val activeSession = uiState.currentSession
            if (activeSession != null) {
              viewModel.executeOfflineImageGeneration(
                sessionId = activeSession.id,
                promptText = promptText,
                artStyle = selectedStyle,
                steps = steps.toInt()
              )
            } else {
              Toast.makeText(
                context,
                if (lang == AppLanguage.FA) "ابتدا یک گفت‌وگو ایجاد کنید" else "Create a chat session first",
                Toast.LENGTH_SHORT
              ).show()
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = NeonPinkPrimary),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("generate_image_hub_button")
        ) {
          Icon(Icons.Default.Brush, contentDescription = null, tint = BackgroundPitchBlack)
          Spacer(modifier = Modifier.width(8.dp))
          Text(AppStrings.generatePreviewAction(lang), color = BackgroundPitchBlack, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
      }

      Spacer(modifier = Modifier.height(20.dp))

      Text(text = AppStrings.galleryTitle(lang), color = TextSecondary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
      Spacer(modifier = Modifier.height(10.dp))

      val generatedMessages = remember(uiState.messages) {
        uiState.messages.filter { !it.imageResultUri.isNullOrEmpty() }.takeLast(4).reversed()
      }
      if (generatedMessages.isEmpty()) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceCard)
            .border(1.dp, SurfaceCardBorder, RoundedCornerShape(14.dp))
            .padding(16.dp),
          contentAlignment = Alignment.Center
        ) {
          Text(AppStrings.noImagesYet(lang), color = TextTertiary, fontSize = 12.sp)
        }
      } else {
        generatedMessages.forEach { msg ->
          val imageFile = remember(msg.imageResultUri) {
            msg.imageResultUri?.let { File(it) }?.takeIf { it.exists() }
          }
          if (imageFile != null) {
            val extractedPrompt = remember(msg.content) {
              val quoted = msg.content.substringAfter("\"", "").substringBeforeLast("\"", "")
              quoted.ifBlank { msg.content }
            }
            StudioCard(
              modifier = Modifier.padding(bottom = 12.dp),
              contentPadding = 0.dp
            ) {
              AsyncImage(
                model = imageFile,
                contentDescription = msg.content.take(40),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                  .fillMaxWidth()
                  .height(260.dp)
                  .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
              )
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = extractedPrompt.take(80),
                  color = TextPrimary,
                  fontSize = 12.sp,
                  modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                  modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(NeonPinkContainer)
                    .border(1.dp, NeonPinkPrimary.copy(alpha = 0.6f), RoundedCornerShape(999.dp))
                    .clickable {
                      promptText = extractedPrompt
                      Toast.makeText(
                        context,
                        if (lang == AppLanguage.FA) "پرامپت در کادر قرار گرفت" else "Prompt loaded",
                        Toast.LENGTH_SHORT
                      ).show()
                    }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                  contentAlignment = Alignment.Center
                ) {
                  Text(
                    text = if (lang == AppLanguage.FA) "استفاده مجدد" else "Reuse",
                    color = NeonPinkLight,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                  )
                }
              }
            }
          }
        }
      }
      Spacer(modifier = Modifier.height(20.dp))
    }
  }
}
