package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.localization.AppLanguage
import com.example.core.localization.AppStrings
import com.example.gguf.LoadedSlotInfo
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.BackgroundPitchBlack
import com.example.ui.theme.NeonPinkContainer
import com.example.ui.theme.NeonPinkLight
import com.example.ui.theme.NeonPinkPrimary
import com.example.ui.theme.SaliMonoFontFamily
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardBorder
import com.example.ui.theme.SurfaceObsidianElevated
import com.example.ui.theme.TextPink
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TurboActiveGreen

@Composable
fun ModelManagerDialog(
  textSlot: LoadedSlotInfo,
  imageSlot: LoadedSlotInfo,
  onDismiss: () -> Unit,
  onPickGgufFile: (targetSlot: String) -> Unit,
  onSelectTextPreset: (name: String, arch: String, quant: String, size: String) -> Unit,
  onSelectImagePreset: (name: String, quant: String, size: String) -> Unit,
  currentLanguage: AppLanguage = AppLanguage.FA
) {
  var selectedTab by remember { mutableStateOf(0) }

  AlertDialog(
    onDismissRequest = onDismiss,
    confirmButton = {
      TextButton(onClick = onDismiss) {
        Text(AppStrings.closeDialogDesc(currentLanguage), color = NeonPinkPrimary)
      }
    },
    title = {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(
            imageVector = Icons.Default.Memory,
            contentDescription = null,
            tint = NeonPinkPrimary,
            modifier = Modifier.size(22.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = AppStrings.activeSlotsTitle(currentLanguage),
            color = TextPrimary,
            fontSize = 16.5.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
        IconButton(
          onClick = onDismiss,
          modifier = Modifier.minimumInteractiveComponentSize()
        ) {
          Icon(Icons.Default.Close, contentDescription = AppStrings.closeDialogDesc(currentLanguage), tint = TextSecondary)
        }
      }
    },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
      ) {
        Text(
          text = if (currentLanguage == AppLanguage.FA) {
            "مدل متنی GGUF به‌صورت واقعی با llama.cpp اجرا می‌شود. بخش تصویرساز در این نسخه فقط پیش‌نمایش رویه‌ای محلی است."
          } else {
            "Text/Vision GGUF runs natively on llama.cpp. The image slot is currently procedural preview only."
          },
          color = TextSecondary,
          fontSize = 12.sp,
          lineHeight = 18.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        TabRow(
          selectedTabIndex = selectedTab,
          containerColor = SurfaceObsidianElevated,
          contentColor = NeonPinkPrimary
        ) {
          Tab(
            selected = selectedTab == 0,
            onClick = { selectedTab = 0 },
            text = {
              Text(
                text = AppStrings.slotA(currentLanguage),
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
              )
            }
          )
          Tab(
            selected = selectedTab == 1,
            onClick = { selectedTab = 1 },
            text = {
              Text(
                text = AppStrings.slotB(currentLanguage),
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
              )
            }
          )
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (selectedTab == 0) {
          Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            border = BorderStroke(1.dp, if (textSlot.isLoaded) TurboActiveGreen.copy(alpha = 0.5f) else SurfaceCardBorder),
            shape = RoundedCornerShape(12.dp)
          ) {
            Column(modifier = Modifier.padding(14.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = if (currentLanguage == AppLanguage.FA) "اسلات متنی (llama.cpp)" else "Text Slot (llama.cpp)",
                  color = NeonPinkLight,
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold
                )
                StudioPillBadge(
                  text = if (textSlot.isLoaded) AppStrings.activeInRamBadge(currentLanguage) else AppStrings.noModelLoadedBadge(currentLanguage),
                  accent = if (textSlot.isLoaded) TurboActiveGreen else AccentAmber,
                  showDot = true
                )
              }

              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = textSlot.modelName,
                color = TextPrimary,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Bold
              )
              Text(
                text = "${textSlot.quantization} • ${textSlot.architecture} • ${textSlot.sizeFormatted}",
                color = TextSecondary,
                fontSize = 11.5.sp,
                fontFamily = SaliMonoFontFamily
              )
            }
          }

          Spacer(modifier = Modifier.height(12.dp))

          Button(
            onClick = { onPickGgufFile("TEXT") },
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 48.dp)
              .testTag("import_text_gguf_button"),
            colors = ButtonDefaults.buttonColors(containerColor = NeonPinkPrimary),
            shape = RoundedCornerShape(12.dp)
          ) {
            Icon(Icons.Default.Add, contentDescription = null, tint = BackgroundPitchBlack, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = if (currentLanguage == AppLanguage.FA) "انتخاب فایل .gguf از حافظه گوشی" else "Pick .gguf model file",
              color = BackgroundPitchBlack,
              fontSize = 13.sp,
              fontWeight = FontWeight.Bold
            )
          }

          Spacer(modifier = Modifier.height(14.dp))
          Text(
            text = AppStrings.catalogPresetsSection(currentLanguage),
            color = TextPink,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
          )
          Spacer(modifier = Modifier.height(6.dp))

          val textPresets = listOf(
            Triple("Qwen2.5-3B-Instruct (Helio Smooth)", "Q4_K_M", "1.9 GB"),
            Triple("Llama-3.2-3B-Instruct (Fast Mobile)", "Q4_K_M", "1.9 GB"),
            Triple("DeepSeek-R1-Distill-Qwen (7B)", "Q4_K_M", "4.2 GB"),
            Triple("Gemma-2-2B-IT (Ultra Lightweight)", "Q4_0", "1.4 GB"),
            Triple("Qwen2.5-7B-Instruct (8/12GB RAM)", "Q4_K_M", "4.4 GB")
          )

          for (p in textPresets) {
            val isCurrent = textSlot.isLoaded && textSlot.modelName.contains(p.first.substringBefore(" "))
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (isCurrent) NeonPinkContainer else SurfaceCard)
                .border(1.dp, if (isCurrent) NeonPinkPrimary else SurfaceCardBorder, RoundedCornerShape(10.dp))
                .clickable { onSelectTextPreset(p.first, "qwen2", p.second, p.third) }
                .padding(horizontal = 12.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(text = p.first, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                Text(text = "${p.second} • ${p.third}", color = TextSecondary, fontSize = 10.5.sp, fontFamily = SaliMonoFontFamily)
              }
              if (isCurrent) {
                Icon(Icons.Default.Check, contentDescription = null, tint = NeonPinkPrimary, modifier = Modifier.size(16.dp))
              }
            }
          }
        } else {
          Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            border = BorderStroke(1.dp, AccentAmber.copy(alpha = 0.5f)),
            shape = RoundedCornerShape(12.dp)
          ) {
            Column(modifier = Modifier.padding(14.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = AppStrings.slotB(currentLanguage),
                  color = NeonPinkLight,
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold
                )
                StudioPillBadge(
                  text = if (currentLanguage == AppLanguage.FA) "فقط پیش‌نمایش" else "Preview Only",
                  accent = AccentAmber
                )
              }

              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = imageSlot.modelName,
                color = TextPrimary,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Bold
              )
              Text(
                text = "${imageSlot.quantization} • ${imageSlot.sizeFormatted}",
                color = TextSecondary,
                fontSize = 11.5.sp,
                fontFamily = SaliMonoFontFamily
              )
            }
          }

          Spacer(modifier = Modifier.height(12.dp))

          Button(
            onClick = { onPickGgufFile("IMAGE") },
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 48.dp)
              .testTag("import_image_gguf_button"),
            colors = ButtonDefaults.buttonColors(containerColor = SurfaceObsidianElevated),
            border = BorderStroke(1.dp, NeonPinkPrimary.copy(alpha = 0.6f)),
            shape = RoundedCornerShape(12.dp)
          ) {
            Icon(Icons.Default.Add, contentDescription = null, tint = NeonPinkLight, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = if (currentLanguage == AppLanguage.FA) "بررسی سازگاری فایل تصویرساز" else "Check Image Model Compatibility",
              color = NeonPinkLight,
              fontSize = 12.5.sp,
              fontWeight = FontWeight.SemiBold
            )
          }

          Spacer(modifier = Modifier.height(14.dp))
          Text(
            text = if (currentLanguage == AppLanguage.FA) "مدل‌های کاتالوگ (غیرفعال در این نسخه):" else "Catalog entries (inactive in this build):",
            color = TextPink,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
          )
          Spacer(modifier = Modifier.height(6.dp))

          val imgPresets = listOf(
            Triple("StableDiffusion-GGUF / Neural Diffusion v2.1", "Q8_0", "1.8 GB"),
            Triple("SD-Turbo GGUF (Single Step Ultra Fast)", "Q4_K_M", "1.2 GB"),
            Triple("Flux-1-Schnell Mobile Edition", "Q4_0", "2.6 GB")
          )

          for (p in imgPresets) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(SurfaceCard)
                .border(1.dp, SurfaceCardBorder, RoundedCornerShape(10.dp))
                .clickable { onSelectImagePreset(p.first, p.second, p.third) }
                .padding(horizontal = 12.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Column {
                Text(text = p.first, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                Text(text = "${p.second} • ${p.third}", color = TextSecondary, fontSize = 10.5.sp, fontFamily = SaliMonoFontFamily)
              }
            }
          }
        }
      }
    },
    containerColor = BackgroundPitchBlack,
    shape = RoundedCornerShape(18.dp)
  )
}
