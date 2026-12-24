package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Launch
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatterySaver
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.localization.AppLanguage
import com.example.core.localization.AppStrings
import com.example.core.performance.GuardResourceState
import com.example.hardware.PerformanceMode
import com.example.hardware.ThreadBenchmarkSample
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioPageFrame
import com.example.ui.components.StudioPillBadge
import com.example.ui.components.StudioSectionHeader
import com.example.ui.components.StudioStatTile
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.BackgroundPitchBlack
import com.example.ui.theme.HyperOsOrange
import com.example.ui.theme.NeonPinkContainer
import com.example.ui.theme.NeonPinkLight
import com.example.ui.theme.NeonPinkPrimary
import com.example.ui.theme.PerformanceBeastRed
import com.example.ui.theme.SaliMonoFontFamily
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardBorder
import com.example.ui.theme.SurfaceObsidianElevated
import com.example.ui.theme.TextPink
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.theme.TurboActiveGreen
import com.example.viewmodel.MainViewModel
import java.util.Locale

@Composable
fun PerformanceHubScreen(
  viewModel: MainViewModel,
  modifier: Modifier = Modifier
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val lang = uiState.appLanguage
  val isFa = lang == AppLanguage.FA
  val profile = uiState.deviceProfile
  @Suppress("DEPRECATION")
  val clipboard = LocalClipboardManager.current
  val context = LocalContext.current

  LaunchedEffect(Unit) {
    viewModel.refreshHyperOsStatus()
  }

  StudioPageFrame(modifier = modifier) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      // Section Header + Accessible Copy Report & Refresh actions
      StudioSectionHeader(
        icon = Icons.Default.Speed,
        title = AppStrings.hardwareTitle(lang),
        subtitle = AppStrings.hardwareSubtitle(lang),
        accent = HyperOsOrange,
        trailing = {
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(
              onClick = {
                val report = buildString {
                  appendLine("Sali-Localo Hardware Diagnostics")
                  appendLine("Device: ${profile?.deviceModel ?: "Unknown"} (${profile?.socName ?: "Unknown SoC"})")
                  appendLine("Android: ${profile?.androidVersion ?: "Unknown"} | HyperOS: ${uiState.telemetry?.hyperOsVersion ?: "Unknown"}")
                  appendLine("RAM: ${profile?.availRamGb ?: 0f}/${profile?.totalRamGb ?: 0f} GB free | Budget: ${uiState.resourceSnapshot?.appProcessPssMb ?: 0}/${uiState.resourceSnapshot?.safeAiRamBudgetMb ?: 0} MB")
                  appendLine("Battery: ${profile?.batteryLevel ?: -1}% | ${profile?.batteryTempCelsius ?: 0f}°C (${profile?.thermalStatus ?: "Unknown"})")
                  appendLine("HyperOS Exemption: ${uiState.isBatteryOptimizationIgnored} | Mode: ${uiState.performanceMode.name}")
                  appendLine("Model: ${if (uiState.textSlotModel.isLoaded) uiState.textSlotModel.modelName else "None"} | KV: ${uiState.kvCacheInfoLabel}")
                  if (uiState.benchmarkState.samples.isNotEmpty()) {
                    appendLine("Benchmark:")
                    uiState.benchmarkState.samples.forEach { s ->
                      appendLine("  ${s.threads}T -> gen=${String.format(Locale.US, "%.1f", s.genTokensPerSec)} t/s, prefill=${String.format(Locale.US, "%.1f", s.promptTokensPerSec)} t/s, KV=${if (s.kvQ8Active) "Q8_0" else "F16"}")
                    }
                  }
                }
                clipboard.setText(AnnotatedString(report.trim()))
                Toast.makeText(
                  context,
                  if (isFa) "گزارش تشخیصی سخت‌افزار کپی شد" else "Diagnostics report copied",
                  Toast.LENGTH_SHORT
                ).show()
              },
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(12.dp))
                .background(SurfaceCard)
                .border(1.dp, SurfaceCardBorder, RoundedCornerShape(12.dp))
                .testTag("copy_diagnostics_button")
            ) {
              Icon(
                Icons.Default.ContentCopy,
                contentDescription = if (isFa) "کپی گزارش تشخیصی" else "Copy diagnostics report",
                tint = TextSecondary,
                modifier = Modifier.size(18.dp)
              )
            }

            Button(
              onClick = { viewModel.refreshHyperOsStatus() },
              colors = ButtonDefaults.buttonColors(containerColor = SurfaceCard),
              border = BorderStroke(1.dp, SurfaceCardBorder),
              shape = RoundedCornerShape(12.dp),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
              modifier = Modifier.heightIn(min = 48.dp)
            ) {
              Icon(
                Icons.Default.Refresh,
                contentDescription = if (isFa) "بروزرسانی آمار" else "Refresh telemetry",
                tint = NeonPinkPrimary,
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(5.dp))
              Text(
                text = if (isFa) "بروزرسانی" else "Refresh",
                color = TextPrimary,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold
              )
            }
          }
        }
      )

      // Device Hardware Profile Card
      StudioCard(borderColor = HyperOsOrange.copy(alpha = 0.5f)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = profile?.deviceModel ?: if (isFa) "دستگاه اندروید" else "Android device",
            color = TextPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
          )
          Spacer(modifier = Modifier.width(8.dp))
          StudioPillBadge(
            text = profile?.socName ?: if (isFa) "SoC نامشخص" else "Unknown SoC",
            accent = HyperOsOrange,
            monospace = true
          )
        }

        Spacer(modifier = Modifier.height(10.dp))

        val vulkanStatus = when {
          profile == null -> if (isFa) "Vulkan نامشخص" else "Vulkan unknown"
          profile.vulkanSupported -> if (isFa) "Vulkan اعلام‌شده توسط سیستم" else "Vulkan system-reported"
          else -> if (isFa) "Vulkan در مشخصات سیستم اعلام نشده" else "Vulkan not reported"
        }
        val openClStatus = when (profile?.openClSupported) {
          true -> if (isFa) "OpenCL موجود" else "OpenCL available"
          false -> if (isFa) "OpenCL موجود نیست" else "No OpenCL"
          null -> if (isFa) "OpenCL نامشخص" else "OpenCL unknown"
        }

        Text(
          text = "GPU: ${profile?.gpuModel ?: if (isFa) "نامشخص" else "Unknown"} • $vulkanStatus • $openClStatus",
          color = TextSecondary,
          fontSize = 11.5.sp,
          lineHeight = 17.sp
        )
        Text(
          text = if (isFa) {
            "ABI: ${profile?.cpuArchitecture ?: "نامشخص"} • هسته‌های فعال: ${profile?.totalCores ?: "—"}"
          } else {
            "ABI: ${profile?.cpuArchitecture ?: "Unknown"} • Available cores: ${profile?.totalCores ?: "—"}"
          },
          color = TextSecondary,
          fontSize = 11.5.sp,
          fontFamily = SaliMonoFontFamily
        )
        Text(
          text = if (isFa) {
            "اندروید: ${profile?.androidVersion ?: "نامشخص"} • HyperOS: ${uiState.telemetry?.hyperOsVersion ?: "نامشخص"}"
          } else {
            "Android: ${profile?.androidVersion ?: "Unknown"} • HyperOS: ${uiState.telemetry?.hyperOsVersion ?: "Unknown"}"
          },
          color = TextTertiary,
          fontSize = 11.sp
        )
      }

      // Xiaomi Device-Specific Tuning Profile
      val tuning = uiState.deviceTuning
      if (tuning?.isTargetDevice == true) {
        StudioCard(
          modifier = Modifier.testTag("device_tuning_card"),
          borderColor = NeonPinkPrimary.copy(alpha = 0.5f)
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(NeonPinkPrimary.copy(alpha = 0.15f)),
              contentAlignment = Alignment.Center
            ) {
              Icon(Icons.Default.Memory, contentDescription = null, tint = NeonPinkPrimary, modifier = Modifier.size(19.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = if (isFa) "تنظیم اختصاصی این گوشی" else "Device-Specific Tuning",
                color = TextPrimary,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold
              )
              Text(
                text = tuning.deviceLabel,
                color = TextSecondary,
                fontSize = 11.sp
              )
            }
          }

          Spacer(modifier = Modifier.height(12.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            StudioStatTile(
              label = if (isFa) "نخ تولید" else "Decode",
              value = if (isFa) "${tuning.generationThreads} نخ" else "${tuning.generationThreads} th",
              accent = NeonPinkLight,
              modifier = Modifier.weight(1f)
            )
            StudioStatTile(
              label = if (isFa) "نخ پرامپت" else "Prefill",
              value = if (isFa) "${tuning.promptThreads} نخ" else "${tuning.promptThreads} th",
              accent = AccentCyan,
              modifier = Modifier.weight(1f)
            )
            StudioStatTile(
              label = AppStrings.contextLength(lang),
              value = "${tuning.contextTokens}",
              accent = TurboActiveGreen,
              modifier = Modifier.weight(1f)
            )
          }

          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = tuning.recommendedModel,
            color = TextPrimary,
            fontSize = 11.5.sp,
            lineHeight = 17.sp
          )
          Spacer(modifier = Modifier.height(6.dp))
          tuning.notes.forEach { note ->
            Row(
              modifier = Modifier.padding(bottom = 4.dp),
              verticalAlignment = Alignment.Top
            ) {
              Text(text = "•", color = NeonPinkPrimary, fontSize = 12.sp)
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = note,
                color = TextTertiary,
                fontSize = 10.5.sp,
                lineHeight = 16.sp
              )
            }
          }
        }
      }

      // HyperOS Background Protection & Autostart Card
      val batteryExempt = uiState.isBatteryOptimizationIgnored
      StudioCard(
        modifier = Modifier.testTag("hyperos_protection_card"),
        borderColor = if (batteryExempt) TurboActiveGreen.copy(alpha = 0.6f) else HyperOsOrange.copy(alpha = 0.7f)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(
              imageVector = if (batteryExempt) Icons.Default.CheckCircle else Icons.Default.BatterySaver,
              contentDescription = null,
              tint = if (batteryExempt) TurboActiveGreen else HyperOsOrange,
              modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = AppStrings.hyperOsSectionTitle(lang),
              color = TextPrimary,
              fontSize = 13.5.sp,
              fontWeight = FontWeight.Bold
            )
          }
          Spacer(modifier = Modifier.width(8.dp))
          StudioPillBadge(
            text = if (batteryExempt) {
              if (isFa) "بدون محدودیت ✓" else "Unrestricted ✓"
            } else {
              if (isFa) "نیازمند تنظیم ⚠️" else "Restricted ⚠️"
            },
            accent = if (batteryExempt) TurboActiveGreen else HyperOsOrange
          )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
          text = when {
            batteryExempt && isFa ->
              "معافیت باتری اندروید فعال است و سرویس پیش‌زمینه (Foreground Service + WakeLock) حین استنتاج و بنچمارک روشن می‌ماند. فعال‌بودن Autostart نیز از بسته‌شدن پردازش در پاسخ‌های طولانی جلوگیری می‌کند."
            batteryExempt ->
              "Battery optimization exemption is active, keeping the inference Foreground Service and partial WakeLock alive. Enabling Xiaomi Autostart further protects long runs."
            isFa ->
              "در HyperOS، مدیریت باتری می‌تواند پردازش مدل‌های محلی را حین پاسخ‌های طولانی کند یا متوقف کند. بهینه‌سازی باتری را روی «بدون محدودیت» بگذارید و Autostart را فعال کنید."
            else ->
              "HyperOS battery savers may throttle or kill long local inference runs. Set Battery Saver to \"No restrictions\" and enable Autostart for stable execution."
          },
          color = TextSecondary,
          fontSize = 11.5.sp,
          lineHeight = 17.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Button(
            onClick = { viewModel.openHyperOsBatterySettings() },
            colors = ButtonDefaults.buttonColors(
              containerColor = if (batteryExempt) SurfaceObsidianElevated else HyperOsOrange
            ),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .testTag("hyperos_battery_settings_button")
          ) {
            Icon(
              Icons.AutoMirrored.Filled.Launch,
              contentDescription = null,
              tint = if (batteryExempt) HyperOsOrange else BackgroundPitchBlack,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = AppStrings.openBatterySettingsBtn(lang),
              color = if (batteryExempt) TextPrimary else BackgroundPitchBlack,
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }

          OutlinedButton(
            onClick = { viewModel.openHyperOsAutostartSettings() },
            border = BorderStroke(1.dp, NeonPinkPrimary.copy(alpha = 0.6f)),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .testTag("hyperos_autostart_settings_button")
          ) {
            Icon(
              Icons.AutoMirrored.Filled.Launch,
              contentDescription = null,
              tint = NeonPinkLight,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = AppStrings.openAutostartBtn(lang),
              color = NeonPinkLight,
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
        }
      }

      // Resource Guard Safety System Card
      val guardSnap = uiState.resourceSnapshot
      val guardStopped = guardSnap?.isAiExecutionAllowed == false
      val guardCaution = guardSnap?.ramState == GuardResourceState.CAUTION ||
        guardSnap?.thermalState == GuardResourceState.CAUTION
      StudioCard(
        borderColor = when {
          guardStopped -> PerformanceBeastRed
          guardCaution -> HyperOsOrange
          else -> TurboActiveGreen.copy(alpha = 0.65f)
        }
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Box(
              modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(if (guardStopped) PerformanceBeastRed else TurboActiveGreen)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = if (isFa) "گارد ایمنی منابع (Resource Guard)" else "Resource Safety Guard",
              color = TextPrimary,
              fontSize = 13.5.sp,
              fontWeight = FontWeight.Bold
            )
          }

          val stateBadge = when {
            guardStopped -> if (isFa) "توقف ایمن 🛑" else "Safe Stop 🛑"
            guardCaution -> if (isFa) "احتیاط ⚠️" else "Caution ⚠️"
            guardSnap == null -> if (isFa) "در حال سنجش…" else "Measuring…"
            else -> if (isFa) "پایش فعال" else "Guard Active"
          }
          val badgeColor = when {
            guardStopped -> PerformanceBeastRed
            guardCaution -> HyperOsOrange
            else -> TurboActiveGreen
          }
          StudioPillBadge(text = stateBadge, accent = badgeColor)
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
          text = when {
            guardStopped && isFa ->
              "🛑 ${guardSnap?.activeConstraintReason} — پس از بازگشت حافظه و دما به محدودهٔ ایمن، اجرا از سر گرفته می‌شود."
            guardStopped ->
              "🛑 ${guardSnap?.activeConstraintReason} — Execution will resume once memory and thermal headroom return to safe bounds."
            isFa ->
              "پایش محافظه‌کارانه فعال است. بار CPU به‌تنهایی باعث توقف نمی‌شود؛ فشار حافظه یا هشدار حرارتی شدید، تولید را متوقف می‌کند."
            else ->
              "Conservative monitoring active. High CPU alone never halts runs; only memory pressure or critical thermal warnings pause inference."
          },
          color = if (guardStopped) PerformanceBeastRed else TextSecondary,
          fontSize = 11.5.sp,
          lineHeight = 17.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          StudioStatTile(
            label = if (isFa) "فشار حافظه" else "RAM Budget",
            value = "${guardSnap?.ramUsagePctOfBudget ?: 0}%",
            accent = if ((guardSnap?.ramUsagePctOfBudget ?: 0) >= 80) PerformanceBeastRed else TextPrimary,
            subValue = "${guardSnap?.appProcessPssMb ?: 0}/${guardSnap?.safeAiRamBudgetMb ?: 0} MB",
            modifier = Modifier.weight(1f)
          )
          StudioStatTile(
            label = if (isFa) "مصرف CPU" else "App CPU",
            value = "${guardSnap?.cpuSustainedPct ?: 0}%",
            accent = AccentCyan,
            subValue = if (isFa) "بدون توقف خودکار" else "Non-blocking",
            modifier = Modifier.weight(1f)
          )
          StudioStatTile(
            label = AppStrings.temperatureShort(lang),
            value = guardSnap?.batteryTempCelsius?.let { "${it}°C" } ?: "—",
            accent = if (guardSnap?.thermalState == GuardResourceState.HARD_STOP) PerformanceBeastRed else TurboActiveGreen,
            subValue = when (guardSnap?.thermalState) {
              GuardResourceState.NORMAL -> if (isFa) "عادی" else "Normal"
              GuardResourceState.CAUTION -> if (isFa) "احتیاط" else "Caution"
              GuardResourceState.HARD_STOP -> if (isFa) "توقف ایمن" else "Hard stop"
              GuardResourceState.RESUMABLE -> if (isFa) "آماده ادامه" else "Resumable"
              null -> if (isFa) "نامشخص" else "Unknown"
            },
            modifier = Modifier.weight(1f)
          )
        }
      }

      // Live RAM Telemetry Card
      StudioCard {
        val ramProfile = profile?.takeIf { it.totalRamGb > 0f }
        val usedPct = ramProfile?.let {
          (((it.totalRamGb - it.availRamGb) / it.totalRamGb) * 100).toInt().coerceIn(0, 100)
        } ?: 0
        val usedFraction = ramProfile?.let {
          ((it.totalRamGb - it.availRamGb) / it.totalRamGb).coerceIn(0f, 1f)
        } ?: 0f

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = ramProfile?.let {
              if (isFa) "RAM آزاد: ${it.availRamGb} GB از ${it.totalRamGb} GB"
              else "Free RAM: ${it.availRamGb} GB / ${it.totalRamGb} GB"
            } ?: if (isFa) "اطلاعات RAM در دسترس نیست" else "RAM telemetry unavailable",
            color = TextPrimary,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = SaliMonoFontFamily
          )
          if (ramProfile != null) {
            Text(
              text = if (isFa) "$usedPct% مصرف" else "$usedPct% used",
              color = if (usedPct > 80) PerformanceBeastRed else TurboActiveGreen,
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              fontFamily = SaliMonoFontFamily
            )
          }
        }
        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
          progress = { usedFraction },
          modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(CircleShape),
          color = if (usedFraction > 0.8f) PerformanceBeastRed else NeonPinkPrimary,
          trackColor = SurfaceCardBorder
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text(
            text = if (isFa) "حجم مدل: ${uiState.textSlotModel.sizeFormatted}" else "Model size: ${uiState.textSlotModel.sizeFormatted}",
            color = TextTertiary,
            fontSize = 11.sp,
            fontFamily = SaliMonoFontFamily
          )
          Text(
            text = if (isFa) {
              "KV: ${uiState.kvCacheInfoLabel} • قفل هسته: ${if (uiState.generationParams.bigCorePinning) "فعال" else "خاموش"}"
            } else {
              "KV: ${uiState.kvCacheInfoLabel} • Big-core pin: ${if (uiState.generationParams.bigCorePinning) "On" else "Off"}"
            },
            color = TurboActiveGreen,
            fontSize = 10.5.sp,
            fontFamily = SaliMonoFontFamily
          )
        }
      }

      // Battery & Thermal Row
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        StudioCard(modifier = Modifier.weight(1f), contentPadding = 12.dp) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Thermostat, contentDescription = null, tint = TurboActiveGreen, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = if (isFa) "دمای باتری" else "Battery Temp", color = TextSecondary, fontSize = 12.sp)
          }
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = profile?.batteryTempCelsius?.let { "$it °C" } ?: if (isFa) "نامشخص" else "Unknown",
            color = TextPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = SaliMonoFontFamily,
            style = TextStyle(fontFeatureSettings = "tnum")
          )
          Text(
            text = profile?.thermalStatus ?: if (isFa) "وضعیت حرارتی نامشخص" else "Thermal status unknown",
            color = TextSecondary,
            fontSize = 10.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }

        StudioCard(modifier = Modifier.weight(1f), contentPadding = 12.dp) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.BatteryChargingFull, contentDescription = null, tint = NeonPinkPrimary, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = if (isFa) "شارژ باتری" else "Battery Level", color = TextSecondary, fontSize = 12.sp)
          }
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = profile?.batteryLevel?.takeIf { it >= 0 }?.let { "$it%" } ?: if (isFa) "نامشخص" else "Unknown",
            color = TextPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = SaliMonoFontFamily,
            style = TextStyle(fontFeatureSettings = "tnum")
          )
          Text(
            text = if (isFa) "کنترل توان فعال" else "Thermal governor active",
            color = NeonPinkLight,
            fontSize = 10.5.sp
          )
        }
      }

      // Performance Mode Selector
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = if (isFa) "پروفایل عملکردی سخت‌افزار" else "Hardware Inference Profile",
          color = TextPink,
          fontSize = 12.5.sp,
          fontWeight = FontWeight.Bold
        )

        PerformanceMode.entries.forEach { mode ->
          val isSelected = mode == uiState.performanceMode
          val modeColor = when (mode) {
            PerformanceMode.HYPER_TURBO -> PerformanceBeastRed
            PerformanceMode.BALANCED -> TurboActiveGreen
            PerformanceMode.ECO_BATTERY -> HyperOsOrange
          }
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 52.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(if (isSelected) NeonPinkContainer else SurfaceCard)
              .border(1.dp, if (isSelected) NeonPinkPrimary else SurfaceCardBorder, RoundedCornerShape(12.dp))
              .clickable { viewModel.setPerformanceMode(mode) }
              .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(
              modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(modeColor)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = AppStrings.performanceModeTitle(mode, lang),
                color = if (isSelected) NeonPinkLight else TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
              )
              Text(
                text = AppStrings.performanceModeDesc(mode, lang),
                color = TextSecondary,
                fontSize = 11.sp,
                lineHeight = 16.sp
              )
            }
          }
        }
      }

      // Performance Advisor Insights
      if (uiState.advisorInsights.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = if (isFa) "مشاور هوشمند کارایی (Performance Advisor)" else "Performance Advisor Insights",
            color = TextPink,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Bold
          )
          StudioCard(borderColor = NeonPinkPrimary.copy(alpha = 0.4f), contentPadding = 12.dp) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              uiState.advisorInsights.forEach { insight ->
                Text(
                  text = insight,
                  color = TextPrimary,
                  fontSize = 11.5.sp,
                  lineHeight = 17.sp
                )
              }
            }
          }
        }
      }

      // Benchmark Progress & Results
      val bench = uiState.benchmarkState
      val canStartBenchmark = uiState.textSlotModel.isLoaded &&
        !uiState.isStreaming &&
        !uiState.isGeneratingImage &&
        !bench.isRunning

      if (bench.isRunning) {
        StudioCard(borderColor = NeonPinkPrimary.copy(alpha = 0.65f), contentPadding = 12.dp) {
          Text(
            text = bench.currentStepLabel ?: if (isFa) "در حال اجرای بنچمارک واقعی…" else "Running live benchmark…",
            color = NeonPinkLight,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
          )
          Spacer(modifier = Modifier.height(8.dp))
          LinearProgressIndicator(
            modifier = Modifier
              .fillMaxWidth()
              .height(6.dp)
              .clip(CircleShape),
            color = NeonPinkPrimary,
            trackColor = SurfaceCardBorder
          )
        }
      }

      if (bench.samples.isNotEmpty()) {
        StudioCard(
          modifier = Modifier.testTag("benchmark_results_card"),
          borderColor = TurboActiveGreen.copy(alpha = 0.55f)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = AppStrings.benchmarkChartTitle(lang),
              color = TextPrimary,
              fontSize = 13.5.sp,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.weight(1f)
            )
            if (bench.batteryTempStartCelsius != null && bench.batteryTempEndCelsius != null) {
              val delta = bench.batteryTempEndCelsius - bench.batteryTempStartCelsius
              StudioPillBadge(
                text = String.format(Locale.US, "%.1f→%.1f°C (%+.1f°)", bench.batteryTempStartCelsius, bench.batteryTempEndCelsius, delta),
                accent = if (delta >= 2.5f) HyperOsOrange else TextSecondary,
                monospace = true
              )
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          // Visual Scaling Bars for 2..6 threads
          BenchmarkScalingChart(
            samples = bench.samples,
            optimalThreads = bench.selection?.optimalGenThreads,
            isFa = isFa
          )

          Spacer(modifier = Modifier.height(10.dp))

          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            bench.samples.forEach { sample ->
              val isOptimal = bench.selection?.optimalGenThreads == sample.threads
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(10.dp))
                  .background(if (isOptimal) TurboActiveGreen.copy(alpha = 0.12f) else SurfaceObsidianElevated)
                  .border(
                    1.dp,
                    if (isOptimal) TurboActiveGreen.copy(alpha = 0.7f) else SurfaceCardBorder,
                    RoundedCornerShape(10.dp)
                  )
                  .padding(horizontal = 10.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Column {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                      text = if (isFa) "${sample.threads} نخ" else "${sample.threads} threads",
                      color = TextPrimary,
                      fontSize = 12.5.sp,
                      fontWeight = FontWeight.Bold,
                      fontFamily = SaliMonoFontFamily
                    )
                    if (isOptimal) {
                      Spacer(modifier = Modifier.width(6.dp))
                      StudioPillBadge(
                        text = if (isFa) "بهینه ✓" else "Optimal ✓",
                        accent = TurboActiveGreen
                      )
                    }
                  }
                  Text(
                    text = String.format(
                      Locale.US,
                      if (isFa) "پرامپت (TTFT %d ms): %.1f t/s" else "Prefill (TTFT %d ms): %.1f t/s",
                      sample.promptMs,
                      sample.promptTokensPerSec
                    ),
                    color = TextSecondary,
                    fontSize = 10.5.sp,
                    fontFamily = SaliMonoFontFamily
                  )
                }

                Column(horizontalAlignment = Alignment.End) {
                  Text(
                    text = String.format(Locale.US, "%.1f tok/s", sample.genTokensPerSec),
                    color = if (isOptimal) TurboActiveGreen else NeonPinkLight,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = SaliMonoFontFamily,
                    style = TextStyle(fontFeatureSettings = "tnum")
                  )
                  Text(
                    text = if (sample.kvQ8Active) "KV Q8_0" else "KV F16",
                    color = TextTertiary,
                    fontSize = 9.5.sp,
                    fontFamily = SaliMonoFontFamily
                  )
                }
              }
            }
          }

          bench.selection?.let { sel ->
            Spacer(modifier = Modifier.height(10.dp))
            Text(
              text = String.format(
                Locale.US,
                if (isFa) {
                  "تنظیم خودکار اعمال‌شده: %d نخ تولید (%.1f tok/s) • %d نخ پردازش پرامپت (%.1f tok/s) • پروفایل %s"
                } else {
                  "Auto-applied: %d decode threads (%.1f tok/s) • %d prefill threads (%.1f tok/s) • %s"
                },
                sel.optimalGenThreads,
                sel.peakGenTokPerSec,
                sel.optimalPromptThreads,
                sel.peakPromptTokPerSec,
                AppStrings.performanceModeTitle(sel.recommendedMode, lang)
              ),
              color = TurboActiveGreen,
              fontSize = 11.sp,
              lineHeight = 16.sp
            )
          }

          bench.errorMessage?.let { err ->
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Default.Warning, contentDescription = null, tint = HyperOsOrange, modifier = Modifier.size(14.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(text = err, color = HyperOsOrange, fontSize = 10.5.sp)
            }
          }
        }
      }

      Button(
        onClick = {
          if (bench.isRunning) {
            viewModel.stopBenchmark()
          } else {
            viewModel.runOnDeviceBenchmark()
          }
        },
        enabled = bench.isRunning || canStartBenchmark,
        colors = ButtonDefaults.buttonColors(
          containerColor = if (bench.isRunning) PerformanceBeastRed else NeonPinkPrimary,
          disabledContainerColor = SurfaceCardBorder
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 52.dp)
          .testTag("run_benchmark_button")
      ) {
        Icon(
          imageVector = if (bench.isRunning) Icons.Default.Stop else Icons.Default.Speed,
          contentDescription = null,
          tint = BackgroundPitchBlack
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = when {
            bench.isRunning -> AppStrings.stopBenchmark(lang)
            uiState.textSlotModel.isLoaded -> AppStrings.runBenchmark(lang)
            isFa -> "برای بنچمارک واقعی ابتدا یک مدل GGUF بارگذاری کنید"
            else -> "Load a GGUF model first to run the live benchmark"
          },
          color = BackgroundPitchBlack,
          fontSize = 12.5.sp,
          fontWeight = FontWeight.Bold
        )
      }

      Spacer(modifier = Modifier.height(12.dp))
    }
  }
}

@Composable
private fun BenchmarkScalingChart(
  samples: List<ThreadBenchmarkSample>,
  optimalThreads: Int?,
  isFa: Boolean
) {
  val peakGen = samples.maxOfOrNull { it.genTokensPerSec }?.coerceAtLeast(1f) ?: 1f
  val peakPrompt = samples.maxOfOrNull { it.promptTokensPerSec }?.coerceAtLeast(1f) ?: 1f

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(12.dp))
      .background(BackgroundPitchBlack)
      .border(1.dp, SurfaceCardBorder, RoundedCornerShape(12.dp))
      .padding(10.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      ChartLegendItem(
        color = NeonPinkPrimary,
        label = if (isFa) "تولید (Decode)" else "Decode tok/s"
      )
      ChartLegendItem(
        color = AccentCyan,
        label = if (isFa) "پرامپت (Prefill)" else "Prefill tok/s"
      )
      ChartLegendItem(
        color = TurboActiveGreen,
        label = if (isFa) "نخ بهینه" else "Peak Optimal"
      )
    }

    samples.forEach { sample ->
      val isOptimal = sample.threads == optimalThreads
      val genFraction = (sample.genTokensPerSec / peakGen).coerceIn(0.05f, 1f)
      val promptFraction = (sample.promptTokensPerSec / peakPrompt).coerceIn(0.05f, 1f)

      Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Text(
            text = "${sample.threads}T",
            color = if (isOptimal) TurboActiveGreen else TextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = SaliMonoFontFamily,
            modifier = Modifier.width(26.dp)
          )
          Box(
            modifier = Modifier
              .weight(1f)
              .height(8.dp)
              .clip(CircleShape)
              .background(SurfaceObsidianElevated)
          ) {
            Box(
              modifier = Modifier
                .fillMaxWidth(genFraction)
                .height(8.dp)
                .clip(CircleShape)
                .background(if (isOptimal) TurboActiveGreen else NeonPinkPrimary)
            )
          }
          Text(
            text = String.format(Locale.US, "%.1f", sample.genTokensPerSec),
            color = if (isOptimal) TurboActiveGreen else NeonPinkLight,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = SaliMonoFontFamily,
            modifier = Modifier.width(38.dp)
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Spacer(modifier = Modifier.width(26.dp))
          Box(
            modifier = Modifier
              .weight(1f)
              .height(5.dp)
              .clip(CircleShape)
              .background(SurfaceObsidianElevated)
          ) {
            Box(
              modifier = Modifier
                .fillMaxWidth(promptFraction)
                .height(5.dp)
                .clip(CircleShape)
                .background(AccentCyan.copy(alpha = 0.85f))
            )
          }
          Text(
            text = String.format(Locale.US, "%.0f", sample.promptTokensPerSec),
            color = AccentCyan,
            fontSize = 9.5.sp,
            fontFamily = SaliMonoFontFamily,
            modifier = Modifier.width(38.dp)
          )
        }
      }
    }
  }
}

@Composable
private fun ChartLegendItem(color: androidx.compose.ui.graphics.Color, label: String) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Box(
      modifier = Modifier
        .size(7.dp)
        .clip(CircleShape)
        .background(color)
    )
    Spacer(modifier = Modifier.width(4.dp))
    Text(text = label, color = TextSecondary, fontSize = 10.sp)
  }
}
