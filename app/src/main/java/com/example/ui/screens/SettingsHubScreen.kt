package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.AirplanemodeActive
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.localization.AppLanguage
import com.example.core.localization.AppStrings
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioPageFrame
import com.example.ui.components.StudioPillBadge
import com.example.ui.components.StudioSectionHeader
import com.example.ui.theme.BackgroundPitchBlack
import com.example.ui.theme.NeonPinkContainer
import com.example.ui.theme.NeonPinkLight
import com.example.ui.theme.NeonPinkPrimary
import com.example.ui.theme.SaliBrandFontFamily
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
fun SettingsHubScreen(
  viewModel: MainViewModel,
  modifier: Modifier = Modifier
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val lang = uiState.appLanguage
  val isFa = lang == AppLanguage.FA
  val context = LocalContext.current

  StudioPageFrame(modifier = modifier) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      StudioSectionHeader(
        icon = Icons.Default.Settings,
        title = AppStrings.settingsTitle(lang),
        subtitle = AppStrings.settingsSubtitle(lang),
        accent = NeonPinkPrimary
      )

      // Language Selection Card (Bilingual English & Persian)
      StudioCard(
        modifier = Modifier.testTag("language_settings_card"),
        borderColor = NeonPinkPrimary.copy(alpha = 0.5f)
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier
              .size(38.dp)
              .clip(CircleShape)
              .background(NeonPinkPrimary.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              Icons.Default.Translate,
              contentDescription = null,
              tint = NeonPinkPrimary,
              modifier = Modifier.size(20.dp)
            )
          }
          Spacer(modifier = Modifier.width(10.dp))
          Column {
            Text(
              text = AppStrings.languageSettingTitle(lang),
              color = TextPrimary,
              fontSize = 13.5.sp,
              fontWeight = FontWeight.Bold
            )
            Text(
              text = AppStrings.languageSettingSubtitle(lang),
              color = TextSecondary,
              fontSize = 11.sp
            )
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          val isFaSelected = lang == AppLanguage.FA
          Box(
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(if (isFaSelected) NeonPinkContainer else BackgroundPitchBlack)
              .border(
                1.dp,
                if (isFaSelected) NeonPinkPrimary else SurfaceCardBorder,
                RoundedCornerShape(10.dp)
              )
              .clickable {
                viewModel.setLanguage(AppLanguage.FA)
                Toast.makeText(context, "زبان به فارسی تغییر یافت", Toast.LENGTH_SHORT).show()
              }
              .padding(vertical = 10.dp, horizontal = 12.dp)
              .testTag("language_option_fa"),
            contentAlignment = Alignment.Center
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text("🇮🇷", fontSize = 16.sp)
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "فارسی (RTL)",
                color = if (isFaSelected) NeonPinkLight else TextSecondary,
                fontSize = 13.sp,
                fontWeight = if (isFaSelected) FontWeight.Bold else FontWeight.Normal
              )
            }
          }

          val isEnSelected = lang == AppLanguage.EN
          Box(
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(if (isEnSelected) NeonPinkContainer else BackgroundPitchBlack)
              .border(
                1.dp,
                if (isEnSelected) NeonPinkPrimary else SurfaceCardBorder,
                RoundedCornerShape(10.dp)
              )
              .clickable {
                viewModel.setLanguage(AppLanguage.EN)
                Toast.makeText(context, "Language switched to English", Toast.LENGTH_SHORT).show()
              }
              .padding(vertical = 10.dp, horizontal = 12.dp)
              .testTag("language_option_en"),
            contentAlignment = Alignment.Center
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text("🇬🇧", fontSize = 16.sp)
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "English (LTR)",
                color = if (isEnSelected) NeonPinkLight else TextSecondary,
                fontSize = 13.sp,
                fontWeight = if (isEnSelected) FontWeight.Bold else FontWeight.Normal
              )
            }
          }
        }
      }

      // Generation Parameters Card (real llama.cpp sampling knobs)
      val genParams = uiState.generationParams
      val isSimpleMode = uiState.userModeLevel == "SIMPLE"
      StudioCard(
        modifier = Modifier.testTag("generation_params_card"),
        borderColor = NeonPinkPrimary.copy(alpha = 0.5f)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(Icons.Default.Tune, contentDescription = null, tint = NeonPinkPrimary, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Column {
              Text(
                text = AppStrings.genParamsTitle(lang),
                color = TextPrimary,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold
              )
              Text(
                text = AppStrings.genParamsSubtitle(lang),
                color = TextSecondary,
                fontSize = 11.sp,
                lineHeight = 16.sp
              )
            }
          }
          Spacer(modifier = Modifier.width(8.dp))
          StudioPillBadge(
            text = when (uiState.userModeLevel) {
              "SIMPLE" -> if (isFa) "ساده" else "Simple"
              "ADVANCED" -> if (isFa) "پیشرفته" else "Advanced"
              else -> if (isFa) "متعادل" else "Balanced"
            },
            accent = if (uiState.userModeLevel == "ADVANCED") TurboActiveGreen else NeonPinkPrimary
          )
        }

        Spacer(modifier = Modifier.height(10.dp))

        ParamSlider(
          label = AppStrings.genTemperature(lang),
          valueText = String.format(Locale.US, "%.2f", genParams.temperature),
          value = genParams.temperature,
          range = 0f..2f,
          onValueChange = { viewModel.updateGenerationParams(genParams.copy(temperature = it)) }
        )
        if (!isSimpleMode) {
          ParamSlider(
            label = AppStrings.genTopP(lang),
            valueText = String.format(Locale.US, "%.2f", genParams.topP),
            value = genParams.topP,
            range = 0.05f..1f,
            onValueChange = { viewModel.updateGenerationParams(genParams.copy(topP = it)) }
          )
          ParamSlider(
            label = AppStrings.genTopK(lang),
            valueText = genParams.topK.toString(),
            value = genParams.topK.toFloat(),
            range = 0f..100f,
            steps = 99,
            onValueChange = { viewModel.updateGenerationParams(genParams.copy(topK = it.toInt())) }
          )
        }
        ParamSlider(
          label = AppStrings.genMaxTokens(lang),
          valueText = genParams.maxTokens.toString(),
          value = genParams.maxTokens.toFloat(),
          range = 16f..4096f,
          steps = 124,
          onValueChange = { viewModel.updateGenerationParams(genParams.copy(maxTokens = it.toInt())) }
        )
        if (!isSimpleMode) {
          ParamSlider(
            label = AppStrings.genRepeatPenalty(lang),
            valueText = String.format(Locale.US, "%.2f", genParams.repeatPenalty),
            value = genParams.repeatPenalty,
            range = 1f..2f,
            onValueChange = { viewModel.updateGenerationParams(genParams.copy(repeatPenalty = it)) }
          )
        }
        ParamSlider(
          label = AppStrings.genContext(lang),
          valueText = genParams.contextTokens.toString(),
          value = genParams.contextTokens.toFloat(),
          range = 512f..8192f,
          steps = 30,
          onValueChange = { viewModel.updateGenerationParams(genParams.copy(contextTokens = it.toInt())) }
        )
        ParamSlider(
          label = AppStrings.genThreads(lang),
          valueText = genParams.threads.toString(),
          value = genParams.threads.toFloat(),
          range = 1f..8f,
          steps = 6,
          onValueChange = { viewModel.updateGenerationParams(genParams.copy(threads = it.toInt())) }
        )
        if (!isSimpleMode) {
          ParamSlider(
            label = AppStrings.genPromptThreads(lang),
            valueText = genParams.promptThreads.toString(),
            value = genParams.promptThreads.toFloat(),
            range = 1f..8f,
            steps = 6,
            onValueChange = { viewModel.updateGenerationParams(genParams.copy(promptThreads = it.toInt())) }
          )

          Spacer(modifier = Modifier.height(6.dp))

          Row(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 48.dp)
              .padding(vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = AppStrings.genKvCacheQ8(lang),
              color = TextSecondary,
              fontSize = 11.5.sp,
              modifier = Modifier.weight(1f)
            )
            Switch(
              checked = genParams.kvCacheQuantized,
              onCheckedChange = { viewModel.updateGenerationParams(genParams.copy(kvCacheQuantized = it)) },
              colors = SwitchDefaults.colors(
                checkedThumbColor = BackgroundPitchBlack,
                checkedTrackColor = TurboActiveGreen,
                uncheckedThumbColor = TextTertiary,
                uncheckedTrackColor = SurfaceCardBorder
              ),
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("kv_cache_q8_switch")
            )
          }

          Row(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 48.dp)
              .padding(vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = AppStrings.genBigCorePinning(lang),
              color = TextSecondary,
              fontSize = 11.5.sp,
              modifier = Modifier.weight(1f)
            )
            Switch(
              checked = genParams.bigCorePinning,
              onCheckedChange = { viewModel.updateGenerationParams(genParams.copy(bigCorePinning = it)) },
              colors = SwitchDefaults.colors(
                checkedThumbColor = BackgroundPitchBlack,
                checkedTrackColor = NeonPinkPrimary,
                uncheckedThumbColor = TextTertiary,
                uncheckedTrackColor = SurfaceCardBorder
              ),
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("big_core_pinning_switch")
            )
          }
        } else {
          Spacer(modifier = Modifier.height(4.dp))
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(10.dp))
              .background(BackgroundPitchBlack)
              .border(1.dp, SurfaceCardBorder, RoundedCornerShape(10.dp))
              .padding(horizontal = 10.dp, vertical = 8.dp)
          ) {
            Text(
              text = if (isFa) {
                "حالت ساده فعال است (Top-p ${String.format(Locale.US, "%.2f", genParams.topP)} • KV Q8: ${if (genParams.kvCacheQuantized) "فعال" else "خاموش"} • قفل هسته: ${if (genParams.bigCorePinning) "فعال" else "خاموش"}). برای کنترل‌های دقیق‌تر، حالت متعادل یا پیشرفته را انتخاب کنید."
              } else {
                "Simple Mode active (Top-p ${String.format(Locale.US, "%.2f", genParams.topP)} • KV Q8: ${if (genParams.kvCacheQuantized) "On" else "Off"} • Pinning: ${if (genParams.bigCorePinning) "On" else "Off"}). Switch to Balanced or Advanced below for all knobs."
              },
              color = TextTertiary,
              fontSize = 10.5.sp,
              lineHeight = 15.sp
            )
          }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
          onClick = { viewModel.resetGenerationParams() },
          colors = ButtonDefaults.buttonColors(containerColor = BackgroundPitchBlack),
          border = BorderStroke(1.dp, SurfaceCardBorder),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("reset_generation_params")
        ) {
          Icon(Icons.Default.CleaningServices, contentDescription = null, tint = NeonPinkLight, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text(AppStrings.genReset(lang), color = TextPrimary, fontSize = 12.sp)
        }
      }

      // Offline Test UI Badge Card
      StudioCard(
        borderColor = if (uiState.airplaneModeTestEnabled) TurboActiveGreen else SurfaceCardBorder
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Box(
              modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(if (uiState.airplaneModeTestEnabled) TurboActiveGreen.copy(alpha = 0.2f) else NeonPinkPrimary.copy(alpha = 0.15f)),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                Icons.Default.AirplanemodeActive,
                contentDescription = null,
                tint = if (uiState.airplaneModeTestEnabled) TurboActiveGreen else NeonPinkPrimary,
                modifier = Modifier.size(20.dp)
              )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = AppStrings.airplaneModeTest(lang),
                color = TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
              )
              Text(
                text = when {
                  uiState.airplaneModeTestEnabled && isFa ->
                    "این فقط نشانگر رابط کاربری است؛ تنظیمات شبکه یا حالت هواپیمای سیستم را تغییر نمی‌دهد."
                  uiState.airplaneModeTestEnabled ->
                    "UI badge active only; system radio and airplane mode remain untouched."
                  isFa ->
                    "برای آزمون واقعی آفلاین، حالت هواپیما را از تنظیمات Android فعال و مدل را اجرا کنید."
                  else ->
                    "To verify zero-network execution, enable Airplane Mode in Android Settings and run a model."
                },
                color = TextSecondary,
                fontSize = 11.sp,
                lineHeight = 16.sp
              )
            }
          }

          Switch(
            checked = uiState.airplaneModeTestEnabled,
            onCheckedChange = { viewModel.toggleAirplaneModeTest() },
            colors = SwitchDefaults.colors(
              checkedThumbColor = BackgroundPitchBlack,
              checkedTrackColor = TurboActiveGreen,
              uncheckedThumbColor = TextTertiary,
              uncheckedTrackColor = SurfaceCardBorder
            ),
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("airplane_mode_switch")
          )
        }
      }

      // User Control Density
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = AppStrings.userLevel(lang),
          color = TextPink,
          fontSize = 12.5.sp,
          fontWeight = FontWeight.Bold
        )

        val userModes = if (isFa) {
          listOf(
            Triple("SIMPLE", "حالت ساده", "نمایش کنترل‌های پایه و وضعیت واقعی دستگاه."),
            Triple("BALANCED", "حالت متعادل (پیش‌فرض)", "پروفایل محافظه‌کارانهٔ مصرف و منابع برنامه."),
            Triple("ADVANCED", "حالت پیشرفته", "نمایش جزئیات بیشتر و کنترل پارامترهای فنی.")
          )
        } else {
          listOf(
            Triple("SIMPLE", "Simple Mode", "Essential controls and clean device status."),
            Triple("BALANCED", "Balanced Mode (Default)", "Conservative defaults tuned for daily mobile inference."),
            Triple("ADVANCED", "Advanced Mode", "Expose deeper hardware telemetry and tuning controls.")
          )
        }

        userModes.forEach { (modeKey, title, desc) ->
          val isSelected = uiState.userModeLevel == modeKey
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 52.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(if (isSelected) NeonPinkContainer else SurfaceCard)
              .border(1.dp, if (isSelected) NeonPinkPrimary else SurfaceCardBorder, RoundedCornerShape(12.dp))
              .clickable { viewModel.setUserModeLevel(modeKey) }
              .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = title,
                color = if (isSelected) NeonPinkLight else TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
              )
              Text(
                text = desc,
                color = TextSecondary,
                fontSize = 11.sp,
                lineHeight = 16.sp
              )
            }
            if (isSelected) {
              Spacer(modifier = Modifier.width(8.dp))
              StudioPillBadge(text = if (isFa) "فعال" else "Active", accent = NeonPinkPrimary)
            }
          }
        }
      }

      // Network Firewall / Local Privacy Card
      StudioCard(borderColor = TurboActiveGreen.copy(alpha = 0.5f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Default.Security, contentDescription = null, tint = TurboActiveGreen, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = AppStrings.securityGuaranteesTitle(lang),
            color = TurboActiveGreen,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
          )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = if (isFa) {
            "موتورهای استنتاج محلی هیچ‌گونه API راه دور، URL یا تله‌متری مخفی ندارند. داده‌های متنی، تصاویر و اسناد شما فقط در دیتابیس داخلی گوشی باقی می‌مانند."
          } else {
            "Local inference engines make zero remote API calls and collect no hidden telemetry. Your prompts, files, and chats stay strictly on your device."
          },
          color = TextSecondary,
          fontSize = 11.5.sp,
          lineHeight = 17.sp
        )
      }

      // Storage and Cache Cleanup
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = if (isFa) "مدیریت کش و حافظه" else "Cache & Index Maintenance",
          color = TextPink,
          fontSize = 12.5.sp,
          fontWeight = FontWeight.Bold
        )

        Button(
          onClick = {
            viewModel.clearRagIndex()
            Toast.makeText(
              context,
              if (isFa) "تمام فایل‌های موقت و ایندکس RAG پاک شدند" else "Temporary files and local RAG index cleared",
              Toast.LENGTH_SHORT
            ).show()
          },
          colors = ButtonDefaults.buttonColors(containerColor = SurfaceCard),
          border = BorderStroke(1.dp, SurfaceCardBorder),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
        ) {
          Icon(Icons.Default.CleaningServices, contentDescription = null, tint = NeonPinkLight, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text(AppStrings.clearCache(lang), color = TextPrimary, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
        }
      }

      // About Footer Card
      StudioCard(contentPadding = 12.dp) {
        Text(
          text = "Sali-Localo • ${if (isFa) "مدیریت مدل‌های محلی" else "Offline AI Workstation"}",
          color = TextPrimary,
          fontSize = 13.sp,
          fontWeight = FontWeight.Bold,
          fontFamily = SaliBrandFontFamily
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
          text = if (isFa) {
            "پروفایل سخت‌افزار از داده‌های واقعی گزارش‌شده توسط Android ساخته می‌شود و استنتاج به مدل GGUF بارگذاری‌شده وابسته است."
          } else {
            "Hardware telemetry reflects live Android readings, and inference depends on a valid local GGUF model."
          },
          color = TextSecondary,
          fontSize = 11.sp,
          lineHeight = 16.sp
        )
      }

      Spacer(modifier = Modifier.height(12.dp))
    }
  }
}

@Composable
private fun ParamSlider(
  label: String,
  valueText: String,
  value: Float,
  range: ClosedFloatingPointRange<Float>,
  onValueChange: (Float) -> Unit,
  steps: Int = 0
) {
  Column(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(text = label, color = TextSecondary, fontSize = 11.5.sp)
      Text(
        text = valueText,
        color = NeonPinkLight,
        fontSize = 11.5.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = SaliMonoFontFamily,
        style = TextStyle(fontFeatureSettings = "tnum")
      )
    }
    Slider(
      value = value,
      onValueChange = onValueChange,
      valueRange = range,
      steps = steps,
      colors = SliderDefaults.colors(
        thumbColor = NeonPinkPrimary,
        activeTrackColor = NeonPinkPrimary,
        inactiveTrackColor = SurfaceCardBorder
      ),
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 48.dp)
    )
  }
}
