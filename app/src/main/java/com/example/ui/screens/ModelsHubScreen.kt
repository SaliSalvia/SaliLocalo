package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.localization.AppLanguage
import com.example.core.localization.AppStrings
import com.example.core.model.ModelCapability
import com.example.core.model.ModelMetadata
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioPageFrame
import com.example.ui.components.StudioPillBadge
import com.example.ui.components.StudioSectionHeader
import com.example.ui.components.StudioStatTile
import com.example.ui.theme.AccentCyan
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
import com.example.ui.theme.TurboActiveGreen
import com.example.viewmodel.MainViewModel
import java.util.Locale

@Composable
fun ModelsHubScreen(
  viewModel: MainViewModel,
  modifier: Modifier = Modifier
) {
  val uiState by viewModel.uiState.collectAsState()
  val lang = uiState.appLanguage
  var selectedFilter by remember { mutableStateOf<ModelCapability?>(null) }

  val filePicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument()
  ) { uri: Uri? ->
    uri?.let { viewModel.attachFileUri(it) }
  }

  val mmprojPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument()
  ) { uri: Uri? ->
    uri?.let { viewModel.loadVisionProjectorFromUri(it, "mmproj.gguf") }
  }

  val filteredModels = remember(uiState.storedModels, selectedFilter) {
    if (selectedFilter == null) {
      uiState.storedModels
    } else {
      uiState.storedModels.filter { it.capabilities.contains(selectedFilter) }
    }
  }

  StudioPageFrame(modifier = modifier) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
      StudioSectionHeader(
        icon = Icons.Default.Memory,
        title = AppStrings.modelsTitle(lang),
        subtitle = AppStrings.modelsSubtitle(lang),
        accent = NeonPinkPrimary,
        trailing = {
          Button(
            onClick = { filePicker.launch(arrayOf("*/*")) },
            colors = ButtonDefaults.buttonColors(containerColor = NeonPinkPrimary),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            modifier = Modifier
              .heightIn(min = 48.dp)
              .testTag("import_model_hub_button")
          ) {
            Icon(Icons.Default.Add, contentDescription = null, tint = BackgroundPitchBlack, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(5.dp))
            Text(AppStrings.importModel(lang), color = BackgroundPitchBlack, fontSize = 12.sp, fontWeight = FontWeight.Bold)
          }
        }
      )

      Spacer(modifier = Modifier.height(12.dp))

      val loadedCount = uiState.storedModels.count { it.isLoaded }
      val freeRam = uiState.deviceProfile?.availRamGb
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        StudioStatTile(
          label = if (lang == AppLanguage.FA) "کل فهرست" else "Models",
          value = "${uiState.storedModels.size}",
          accent = NeonPinkPrimary,
          modifier = Modifier.weight(1f)
        )
        StudioStatTile(
          label = AppStrings.activeInRamBadge(lang),
          value = "$loadedCount",
          accent = TurboActiveGreen,
          modifier = Modifier.weight(1f)
        )
        StudioStatTile(
          label = AppStrings.ramBudget(lang),
          value = freeRam?.let { "$it GB" } ?: "—",
          accent = AccentCyan,
          modifier = Modifier.weight(1f)
        )
      }

      Spacer(modifier = Modifier.height(8.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = if (lang == AppLanguage.FA) "موتور اجرا: ${uiState.inferenceBackendLabel}" else "Runtime: ${uiState.inferenceBackendLabel}",
          color = TextTertiary,
          fontSize = 10.5.sp,
          fontFamily = SaliMonoFontFamily
        )
        StudioPillBadge(
          text = uiState.kvCacheInfoLabel,
          accent = TurboActiveGreen,
          monospace = true
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Vision projector controls
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        OutlinedButton(
          onClick = { mmprojPicker.launch(arrayOf("*/*")) },
          enabled = uiState.textSlotModel.isLoaded,
          shape = RoundedCornerShape(11.dp),
          border = BorderStroke(1.dp, TurboActiveGreen.copy(alpha = if (uiState.textSlotModel.isLoaded) 0.65f else 0.25f)),
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .testTag("import_mmproj_button")
        ) {
          Icon(Icons.Default.Image, contentDescription = null, tint = TurboActiveGreen, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = if (uiState.visionProjectorLabel == null) {
              AppStrings.importMmproj(lang)
            } else {
              if (lang == AppLanguage.FA) "تغییر mmproj" else "Replace mmproj"
            },
            color = TextPrimary,
            fontSize = 11.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
        if (uiState.visionProjectorLabel != null) {
          OutlinedButton(
            onClick = { viewModel.unloadVisionProjector() },
            shape = RoundedCornerShape(11.dp),
            border = BorderStroke(1.dp, PerformanceBeastRed.copy(alpha = 0.65f)),
            modifier = Modifier.heightIn(min = 48.dp)
          ) {
            Text(
              text = if (lang == AppLanguage.FA) "خروج mmproj" else "Unload",
              color = PerformanceBeastRed,
              fontSize = 11.5.sp
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = when {
          uiState.visionProjectorLabel != null -> if (lang == AppLanguage.FA) {
            "بینایی آماده است (${uiState.visionProjectorLabel}) — تصویر را در گفت‌وگو پیوست کنید."
          } else {
            "Vision ready (${uiState.visionProjectorLabel}) — attach an image in Chat."
          }
          uiState.textSlotModel.isLoaded -> if (lang == AppLanguage.FA) {
            "برای تحلیل عکس، فایل mmproj هم‌خانواده با مدل متنی را بارگذاری کنید."
          } else {
            "Load a matching mmproj GGUF file to enable offline vision queries."
          }
          else -> if (lang == AppLanguage.FA) {
            "برای بینایی، ابتدا مدل متنی GGUF و سپس پروژکتور mmproj را بارگذاری کنید."
          } else {
            "Load a text GGUF model first, then attach an mmproj vision projector."
          }
        },
        color = if (uiState.visionProjectorLabel != null) TurboActiveGreen else TextTertiary,
        fontSize = 10.5.sp
      )

      val loadPercent = uiState.modelLoadPercent
      if (loadPercent != null) {
        Spacer(modifier = Modifier.height(10.dp))
        StudioCard(borderColor = NeonPinkPrimary.copy(alpha = 0.55f), contentPadding = 12.dp) {
          Text(
            text = if (lang == AppLanguage.FA) "در حال نگاشت حافظه مدل: $loadPercent٪" else "Mapping GGUF weights: $loadPercent%",
            color = NeonPinkLight,
            fontSize = 11.5.sp,
            fontFamily = SaliMonoFontFamily
          )
          Spacer(modifier = Modifier.height(6.dp))
          LinearProgressIndicator(
            progress = { loadPercent / 100f },
            modifier = Modifier
              .fillMaxWidth()
              .height(6.dp)
              .clip(CircleShape)
              .testTag("model_load_progress"),
            color = NeonPinkPrimary,
            trackColor = SurfaceCardBorder
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Filter Chips with >= 38dp comfortable touch row
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        FilterChipItem(
          label = if (lang == AppLanguage.FA) "همه (${uiState.storedModels.size})" else "All (${uiState.storedModels.size})",
          isSelected = selectedFilter == null,
          onClick = { selectedFilter = null }
        )
        ModelCapability.entries.forEach { cap ->
          val count = uiState.storedModels.count { it.capabilities.contains(cap) }
          if (count > 0) {
            FilterChipItem(
              label = "${AppStrings.modelCapabilityLabel(cap, lang)} ($count)",
              isSelected = selectedFilter == cap,
              onClick = { selectedFilter = cap }
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        if (filteredModels.isEmpty()) {
          item(key = "empty_models") {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 36.dp, horizontal = 16.dp),
              horizontalAlignment = Alignment.CenterHorizontally
            ) {
              Box(
                modifier = Modifier
                  .size(56.dp)
                  .clip(CircleShape)
                  .background(NeonPinkPrimary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
              ) {
                Icon(Icons.Default.Memory, contentDescription = null, tint = NeonPinkPrimary, modifier = Modifier.size(26.dp))
              }
              Spacer(modifier = Modifier.height(12.dp))
              Text(
                text = if (lang == AppLanguage.FA) "مدلی با این فیلتر یافت نشد" else "No models match this filter",
                color = TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = if (lang == AppLanguage.FA) {
                  "فایل .gguf را از حافظهٔ گوشی انتخاب کنید تا با دسترسی دائمی ذخیره و با llama.cpp اجرا شود."
                } else {
                  "Pick a .gguf file from storage to persist URI access and run directly via llama.cpp."
                },
                color = TextSecondary,
                fontSize = 11.5.sp,
                lineHeight = 18.sp,
                textAlign = TextAlign.Center
              )
              Spacer(modifier = Modifier.height(12.dp))
              OutlinedButton(
                onClick = { filePicker.launch(arrayOf("*/*")) },
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, NeonPinkPrimary.copy(alpha = 0.6f)),
                modifier = Modifier.heightIn(min = 48.dp)
              ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = NeonPinkPrimary, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(AppStrings.importModel(lang), color = NeonPinkPrimary, fontSize = 12.sp)
              }
            }
          }
        }

        items(
          items = filteredModels,
          key = { it.id },
          contentType = { "model" }
        ) { model ->
          ModelCardItem(
            model = model,
            lang = lang,
            onLoad = {
              val primaryCap = when {
                model.capabilities.contains(ModelCapability.TEXT) -> ModelCapability.TEXT
                model.capabilities.contains(ModelCapability.CODE) -> ModelCapability.CODE
                else -> model.capabilities.firstOrNull() ?: ModelCapability.TEXT
              }
              viewModel.loadModelInRegistry(model.id, primaryCap)
            },
            onUnload = { viewModel.unloadModelInRegistry(model.id) },
            onRemove = if (!model.id.startsWith("preset_")) {
              { viewModel.removeImportedModel(model.id) }
            } else {
              null
            },
            modifier = Modifier.animateItem()
          )
        }
      }
    }
  }
}

@Composable
private fun FilterChipItem(
  label: String,
  isSelected: Boolean,
  onClick: () -> Unit
) {
  Box(
    modifier = Modifier
      .heightIn(min = 38.dp)
      .clip(RoundedCornerShape(999.dp))
      .background(if (isSelected) NeonPinkContainer else SurfaceCard)
      .border(1.dp, if (isSelected) NeonPinkPrimary else SurfaceCardBorder, RoundedCornerShape(999.dp))
      .clickable { onClick() }
      .padding(horizontal = 13.dp, vertical = 8.dp),
    contentAlignment = Alignment.Center
  ) {
    Text(
      text = label,
      color = if (isSelected) NeonPinkLight else TextSecondary,
      fontSize = 11.5.sp,
      fontWeight = FontWeight.SemiBold
    )
  }
}

@Composable
private fun ModelCardItem(
  model: ModelMetadata,
  lang: AppLanguage,
  onLoad: () -> Unit,
  onUnload: () -> Unit,
  onRemove: (() -> Unit)? = null,
  modifier: Modifier = Modifier
) {
  StudioCard(
    modifier = modifier,
    borderColor = if (model.isLoaded) NeonPinkPrimary else SurfaceCardBorder,
    cornerRadius = 16.dp,
    contentPadding = 14.dp
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Row(
        modifier = Modifier.weight(1f),
        verticalAlignment = Alignment.CenterVertically
      ) {
        StudioPillBadge(
          text = model.format.displayName,
          accent = NeonPinkPrimary,
          monospace = true
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = "${model.architecture} • ${model.parameterCount}",
          color = TextSecondary,
          fontSize = 11.sp,
          fontFamily = SaliMonoFontFamily,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }
      Spacer(modifier = Modifier.width(6.dp))

      if (model.isLoaded) {
        StudioPillBadge(
          text = AppStrings.activeInRamBadge(lang),
          accent = TurboActiveGreen,
          showDot = true
        )
      } else {
        Text(
          text = if (model.id.startsWith("preset_")) {
            if (lang == AppLanguage.FA) "کاتالوگ" else "Catalog"
          } else {
            if (lang == AppLanguage.FA) "ذخیره‌شده" else "Saved"
          },
          color = TextTertiary,
          fontSize = 10.5.sp
        )
      }
    }

    Spacer(modifier = Modifier.height(8.dp))

    Text(
      text = model.fileName,
      color = TextPrimary,
      fontSize = 14.sp,
      fontWeight = FontWeight.Bold
    )

    Spacer(modifier = Modifier.height(4.dp))

    Text(
      text = model.capabilities.joinToString("   ") { "#${AppStrings.modelCapabilityLabel(it, lang)}" },
      color = TextPink,
      fontSize = 10.5.sp,
      maxLines = 2,
      overflow = TextOverflow.Ellipsis
    )

    Spacer(modifier = Modifier.height(8.dp))

    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(
        text = "${AppStrings.quantType(lang)}: ${model.quantization} • ${AppStrings.contextLength(lang)}: ${model.contextLength}",
        color = TextSecondary,
        fontSize = 11.sp,
        fontFamily = SaliMonoFontFamily
      )
      Text(
        text = if (lang == AppLanguage.FA) {
          "حجم: ${model.fileSizeFormatted} • تخمین رم: ${model.estimatedMemoryMb} MB"
        } else {
          "Size: ${model.fileSizeFormatted} • Est RAM: ${model.estimatedMemoryMb} MB"
        },
        color = TextSecondary,
        fontSize = 11.sp,
        fontFamily = SaliMonoFontFamily
      )
    }

    Spacer(modifier = Modifier.height(6.dp))

    Text(
      text = "${AppStrings.compatibilityTitle(model.compatibility, lang)}: ${model.compatibilityReason}",
      color = Color(model.compatibility.colorHex),
      fontSize = 11.sp,
      lineHeight = 16.sp
    )

    Spacer(modifier = Modifier.height(10.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      if (model.benchmarkTokPerSec != null) {
        StudioPillBadge(
          text = String.format(Locale.US, "%.1f t/s", model.benchmarkTokPerSec),
          accent = NeonPinkLight,
          monospace = true
        )
      } else {
        Spacer(modifier = Modifier.width(1.dp))
      }

      Row(verticalAlignment = Alignment.CenterVertically) {
        if (onRemove != null) {
          IconButton(
            onClick = onRemove,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("delete_model_${model.id}")
          ) {
            Icon(
              Icons.Default.Delete,
              contentDescription = AppStrings.deleteModel(lang),
              tint = TextTertiary,
              modifier = Modifier.size(18.dp)
            )
          }
        }
        if (model.isLoaded) {
          OutlinedButton(
            onClick = onUnload,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, PerformanceBeastRed.copy(alpha = 0.6f)),
            modifier = Modifier.heightIn(min = 48.dp)
          ) {
            Icon(Icons.Default.PowerSettingsNew, contentDescription = null, tint = PerformanceBeastRed, modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.width(5.dp))
            Text(AppStrings.unloadFromRam(lang), color = PerformanceBeastRed, fontSize = 11.5.sp)
          }
        } else {
          Button(
            onClick = onLoad,
            colors = ButtonDefaults.buttonColors(containerColor = NeonPinkPrimary),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.heightIn(min = 48.dp)
          ) {
            Icon(Icons.Default.PlayArrow, contentDescription = null, tint = BackgroundPitchBlack, modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.width(5.dp))
            Text(AppStrings.loadToRam(lang), color = BackgroundPitchBlack, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}
