package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatterySaver
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Launch
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hardware.PerformanceMode
import com.example.ui.theme.BackgroundPitchBlack
import com.example.ui.theme.HyperOsOrange
import com.example.ui.theme.NeonPinkContainer
import com.example.ui.theme.NeonPinkLight
import com.example.ui.theme.NeonPinkPrimary
import com.example.ui.theme.PerformanceBeastRed
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardBorder
import com.example.ui.theme.SurfaceObsidian
import com.example.ui.theme.TextPink
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.theme.TurboActiveGreen
import com.example.viewmodel.MainViewModel

@Composable
fun PerformanceHubScreen(
  viewModel: MainViewModel,
  modifier: Modifier = Modifier
) {
  val uiState by viewModel.uiState.collectAsState()
  val profile = uiState.deviceProfile

  LaunchedEffect(Unit) {
    viewModel.refreshHyperOsStatus()
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(BackgroundPitchBlack)
      .verticalScroll(rememberScrollState())
      .padding(16.dp)
  ) {
    // Header
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "داشبورد سخت‌افزار",
          color = TextPrimary,
          fontSize = 19.sp,
          fontWeight = FontWeight.Bold
        )
        Text(
          text = "پایش حافظه، مصرف CPU و وضعیت حرارتی گزارش‌شده توسط Android",
          color = TextSecondary,
          fontSize = 11.5.sp,
          lineHeight = 17.sp
        )
      }

      Spacer(modifier = Modifier.width(10.dp))

      Button(
        onClick = { viewModel.refreshHyperOsStatus() },
        colors = ButtonDefaults.buttonColors(containerColor = SurfaceCard),
        shape = RoundedCornerShape(12.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 8.dp)
      ) {
        Icon(Icons.Default.Refresh, contentDescription = null, tint = NeonPinkPrimary, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text("بروزرسانی", color = TextPrimary, fontSize = 11.sp)
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // Profile Card
    Card(
      modifier = Modifier.fillMaxWidth(),
      colors = CardDefaults.cardColors(containerColor = SurfaceCard),
      border = androidx.compose.foundation.BorderStroke(1.dp, HyperOsOrange.copy(alpha = 0.5f)),
      shape = RoundedCornerShape(14.dp)
    ) {
      Column(modifier = Modifier.padding(14.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(text = profile?.deviceModel ?: "Android device", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(6.dp))
              .background(HyperOsOrange.copy(alpha = 0.15f))
              .padding(horizontal = 8.dp, vertical = 2.dp)
          ) {
            Text(text = profile?.socName ?: "SoC نامشخص", color = HyperOsOrange, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold)
          }
        }

        Spacer(modifier = Modifier.height(8.dp))

        val vulkanStatus = when {
          profile == null -> "Vulkan نامشخص"
          profile.vulkanSupported -> "Vulkan اعلام‌شده توسط سیستم"
          else -> "Vulkan در مشخصات سیستم اعلام نشده"
        }
        val openClStatus = when (profile?.openClSupported) {
          true -> "OpenCL موجود"
          false -> "OpenCL موجود نیست"
          null -> "OpenCL نامشخص"
        }
        val accelerationStatus = "$vulkanStatus • $openClStatus"
        Text(
          text = "GPU: ${profile?.gpuModel ?: "نامشخص"} • $accelerationStatus",
          color = TextSecondary,
          fontSize = 11.5.sp
        )
        Text(
          text = "ABI: ${profile?.cpuArchitecture ?: "نامشخص"} • تعداد هسته‌های قابل‌استفاده: ${profile?.totalCores ?: "—"}",
          color = TextSecondary,
          fontSize = 11.5.sp
        )
        Text(text = "سیستم‌عامل: ${profile?.androidVersion ?: "نامشخص"} • نسخهٔ HyperOS: ${uiState.telemetry?.hyperOsVersion ?: "نامشخص"}", color = TextSecondary, fontSize = 11.5.sp)
      }
    }

    val tuning = uiState.deviceTuning
    if (tuning?.isTargetDevice == true) {
      Spacer(modifier = Modifier.height(14.dp))

      Card(
        modifier = Modifier
          .fillMaxWidth()
          .testTag("device_tuning_card"),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        border = androidx.compose.foundation.BorderStroke(1.dp, NeonPinkPrimary.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(14.dp)
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(NeonPinkPrimary.copy(alpha = 0.15f)),
              contentAlignment = Alignment.Center
            ) {
              Icon(Icons.Default.Speed, contentDescription = null, tint = NeonPinkPrimary, modifier = Modifier.size(19.dp))
            }
            Spacer(modifier = Modifier.width(9.dp))
            Column {
              Text(
                text = "تنظیم اختصاصی این گوشی",
                color = TextPrimary,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold
              )
              Text(
                text = tuning.deviceLabel,
                color = TextSecondary,
                fontSize = 10.5.sp
              )
            }
          }

          Spacer(modifier = Modifier.height(12.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            listOf(
              "تولید" to "${tuning.generationThreads} نخ",
              "پردازش پرامپت" to "${tuning.promptThreads} نخ",
              "Context" to "${tuning.contextTokens}"
            ).forEach { (label, value) ->
              Box(
                modifier = Modifier
                  .weight(1f)
                  .clip(RoundedCornerShape(8.dp))
                  .background(BackgroundPitchBlack)
                  .padding(horizontal = 7.dp, vertical = 8.dp)
              ) {
                Column {
                  Text(text = label, color = TextSecondary, fontSize = 9.5.sp)
                  Text(
                    text = value,
                    color = NeonPinkLight,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                  )
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          Text(
            text = tuning.recommendedModel,
            color = TextPrimary,
            fontSize = 11.5.sp,
            lineHeight = 17.sp
          )

          Spacer(modifier = Modifier.height(8.dp))

          tuning.notes.forEach { note ->
            Row(
              modifier = Modifier.padding(bottom = 4.dp),
              verticalAlignment = Alignment.Top
            ) {
              Text(text = "•", color = NeonPinkPrimary, fontSize = 12.sp)
              Spacer(modifier = Modifier.width(5.dp))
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
    }

    Spacer(modifier = Modifier.height(14.dp))

    // HyperOS Background Protection & Autostart Card
    val batteryExempt = uiState.isBatteryOptimizationIgnored
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .testTag("hyperos_protection_card"),
      colors = CardDefaults.cardColors(containerColor = SurfaceCard),
      border = androidx.compose.foundation.BorderStroke(
        1.dp,
        if (batteryExempt) TurboActiveGreen.copy(alpha = 0.6f) else HyperOsOrange.copy(alpha = 0.7f)
      ),
      shape = RoundedCornerShape(14.dp)
    ) {
      Column(modifier = Modifier.padding(14.dp)) {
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
              text = "پایداری پس‌زمینه HyperOS / شیائومی",
              color = TextPrimary,
              fontSize = 13.5.sp,
              fontWeight = FontWeight.Bold
            )
          }
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(6.dp))
              .background(
                if (batteryExempt) TurboActiveGreen.copy(alpha = 0.15f)
                else HyperOsOrange.copy(alpha = 0.18f)
              )
              .padding(horizontal = 8.dp, vertical = 3.dp)
          ) {
            Text(
              text = if (batteryExempt) "بدون محدودیت ✓" else "نیازمند تنظیم ⚠️",
              color = if (batteryExempt) TurboActiveGreen else HyperOsOrange,
              fontSize = 10.5.sp,
              fontWeight = FontWeight.Bold
            )
          }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
          text = if (batteryExempt) {
            "معافیت باتری اندروید فعال است و سرویس پیش‌زمینه (Foreground Service + WakeLock) حین استنتاج و بنچمارک روشن می‌ماند. در شیائومی، فعال‌بودن Autostart نیز از بستن برنامه در پاسخ‌های طولانی جلوگیری می‌کند."
          } else {
            "در HyperOS، مدیریت باتری می‌تواند پردازش مدل‌های محلی را حین پاسخ‌های طولانی کند یا متوقف کند. «بهینه‌سازی باتری» را روی «بدون محدودیت» بگذارید و Autostart را فعال کنید."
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
              containerColor = if (batteryExempt) SurfaceObsidian else HyperOsOrange
            ),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .weight(1f)
              .height(48.dp)
              .testTag("hyperos_battery_settings_button")
          ) {
            Icon(
              Icons.Default.Launch,
              contentDescription = null,
              tint = if (batteryExempt) HyperOsOrange else BackgroundPitchBlack,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "تنظیمات باتری",
              color = if (batteryExempt) TextPrimary else BackgroundPitchBlack,
              fontSize = 11.5.sp,
              fontWeight = FontWeight.Bold,
              maxLines = 1
            )
          }

          OutlinedButton(
            onClick = { viewModel.openHyperOsAutostartSettings() },
            border = androidx.compose.foundation.BorderStroke(1.dp, NeonPinkPrimary.copy(alpha = 0.6f)),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .weight(1f)
              .height(48.dp)
              .testTag("hyperos_autostart_settings_button")
          ) {
            Icon(
              Icons.Default.Launch,
              contentDescription = null,
              tint = NeonPinkLight,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "فعال‌سازی Autostart",
              color = NeonPinkLight,
              fontSize = 11.5.sp,
              fontWeight = FontWeight.Bold,
              maxLines = 1
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // Resource Guard Safety System Card
    val guardSnap = uiState.resourceSnapshot
    Card(
      modifier = Modifier.fillMaxWidth(),
      colors = CardDefaults.cardColors(containerColor = SurfaceCard),
      border = androidx.compose.foundation.BorderStroke(
        1.dp,
        if (guardSnap?.isAiExecutionAllowed == false) PerformanceBeastRed else TurboActiveGreen
      ),
      shape = RoundedCornerShape(14.dp)
    ) {
      Column(modifier = Modifier.padding(14.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(if (guardSnap?.isAiExecutionAllowed == false) PerformanceBeastRed else TurboActiveGreen)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "گارد ایمنی منابع (Resource Guard)",
              color = TextPrimary,
              fontSize = 13.5.sp,
              fontWeight = FontWeight.Bold
            )
          }

          val stateBadge = when {
            guardSnap?.isAiExecutionAllowed == false -> "توقف ایمن 🛑"
            guardSnap?.ramState == com.example.core.performance.GuardResourceState.CAUTION ||
              guardSnap?.thermalState == com.example.core.performance.GuardResourceState.CAUTION -> "احتیاط ⚠️"
            guardSnap == null -> "در حال اندازه‌گیری…"
            else -> "پایش فعال"
          }
          val badgeColor = when {
            guardSnap?.isAiExecutionAllowed == false -> PerformanceBeastRed
            guardSnap?.ramState == com.example.core.performance.GuardResourceState.CAUTION ||
              guardSnap?.thermalState == com.example.core.performance.GuardResourceState.CAUTION -> HyperOsOrange
            else -> TurboActiveGreen
          }
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(6.dp))
              .background(badgeColor.copy(alpha = 0.15f))
              .padding(horizontal = 8.dp, vertical = 2.dp)
          ) {
            Text(text = stateBadge, color = badgeColor, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
          text = if (guardSnap?.isAiExecutionAllowed == false) {
            "🛑 ${guardSnap.activeConstraintReason} — پس از بازگشت حافظه و وضعیت حرارتی به محدودهٔ ایمن، اجرا از سر گرفته می‌شود."
          } else {
            "پایش محافظه‌کارانه فعال است. بار CPU به‌تنهایی باعث توقف نمی‌شود؛ فشار حافظه یا هشدار حرارتی شدید، تولید را متوقف می‌کند."
          },
          color = if (guardSnap?.isAiExecutionAllowed == false) PerformanceBeastRed else TextSecondary,
          fontSize = 11.5.sp,
          lineHeight = 17.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Three independent resources
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          // 1. RAM Budget
          Box(
            modifier = Modifier
              .weight(1f)
              .clip(RoundedCornerShape(8.dp))
              .background(SurfaceObsidian)
              .padding(8.dp)
          ) {
            Column {
              Text(text = "فشار حافظهٔ سیستم", color = TextSecondary, fontSize = 10.sp)
              Text(
                text = "${guardSnap?.ramUsagePctOfBudget ?: 0}% / 80%",
                color = if ((guardSnap?.ramUsagePctOfBudget ?: 0) >= 80) PerformanceBeastRed else TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
              )
              Text(
                text = "${guardSnap?.appProcessPssMb ?: 0} / ${guardSnap?.safeAiRamBudgetMb ?: 0} MB",
                color = TextTertiary,
                fontSize = 9.5.sp
              )
            }
          }

          // 2. CPU Sustained
          Box(
            modifier = Modifier
              .weight(1f)
              .clip(RoundedCornerShape(8.dp))
              .background(SurfaceObsidian)
              .padding(8.dp)
          ) {
            Column {
              Text(text = "مصرف CPU اپ", color = TextSecondary, fontSize = 10.sp)
              Text(
                text = "${guardSnap?.cpuSustainedPct ?: 0}%",
                color = TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
              )
              Text(
                text = "از ظرفیت کل پردازنده؛ توقف ایجاد نمی‌کند",
                color = TextTertiary,
                fontSize = 9.5.sp
              )
            }
          }

          // 3. Thermal Status
          Box(
            modifier = Modifier
              .weight(1f)
              .clip(RoundedCornerShape(8.dp))
              .background(SurfaceObsidian)
              .padding(8.dp)
          ) {
            Column {
              Text(text = "دمای باتری", color = TextSecondary, fontSize = 10.sp)
              Text(
                text = guardSnap?.batteryTempCelsius?.let { "${it}°C" } ?: "—",
                color = if (guardSnap?.thermalState == com.example.core.performance.GuardResourceState.HARD_STOP) PerformanceBeastRed else TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
              )
              Text(
                text = guardSnap?.thermalSystemStatus?.take(16) ?: "وضعیت نامشخص",
                color = TextTertiary,
                fontSize = 9.5.sp
              )
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // RAM Gauges
    Text(text = "وضعیت حافظه موقت (RAM Telemetry):", color = TextPink, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
    Spacer(modifier = Modifier.height(6.dp))

    Card(
      modifier = Modifier.fillMaxWidth(),
      colors = CardDefaults.cardColors(containerColor = SurfaceCard),
      shape = RoundedCornerShape(12.dp)
    ) {
      Column(modifier = Modifier.padding(14.dp)) {
        val ramProfile = profile?.takeIf { it.totalRamGb > 0f }
        val hasRamProfile = ramProfile != null
        val usedPct = ramProfile?.let {
          (((it.totalRamGb - it.availRamGb) / it.totalRamGb) * 100).toInt().coerceIn(0, 100)
        } ?: 0
        val usedFraction = ramProfile?.let {
          ((it.totalRamGb - it.availRamGb) / it.totalRamGb).coerceIn(0f, 1f)
        } ?: 0f
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text(
            text = ramProfile?.let { "RAM آزاد: ${it.availRamGb} GB از ${it.totalRamGb} GB" } ?: "اطلاعات RAM در دسترس نیست",
            color = TextPrimary,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Medium
          )
          if (hasRamProfile) {
            Text(text = "$usedPct% اشغال شده", color = if (usedPct > 80) PerformanceBeastRed else TurboActiveGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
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
          Text(text = "حجم فایل مدل: ${uiState.textSlotModel.sizeFormatted}", color = TextTertiary, fontSize = 11.sp)
          Text(
            text = "KV: ${uiState.kvCacheInfoLabel} • قفل هسته: ${if (uiState.generationParams.bigCorePinning) "فعال" else "خاموش"}",
            color = TurboActiveGreen,
            fontSize = 10.5.sp
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // Thermals & Battery Row
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Card(
        modifier = Modifier.weight(1f),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        shape = RoundedCornerShape(12.dp)
      ) {
        Column(modifier = Modifier.padding(12.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Thermostat, contentDescription = null, tint = TurboActiveGreen, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = "دمای باتری", color = TextSecondary, fontSize = 12.sp)
          }
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = profile?.batteryTempCelsius?.let { "${it} °C" } ?: "نامشخص",
            color = TextPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
          )
          Text(text = profile?.thermalStatus ?: "وضعیت حرارتی نامشخص", color = TextSecondary, fontSize = 10.5.sp)
        }
      }

      Card(
        modifier = Modifier.weight(1f),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        shape = RoundedCornerShape(12.dp)
      ) {
        Column(modifier = Modifier.padding(12.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.BatteryChargingFull, contentDescription = null, tint = NeonPinkPrimary, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = "شارژ باتری", color = TextSecondary, fontSize = 12.sp)
          }
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = profile?.batteryLevel?.takeIf { it >= 0 }?.let { "$it%" } ?: "نامشخص",
            color = TextPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
          )
          Text(text = "بهینه‌ساز توان فعال", color = NeonPinkLight, fontSize = 10.5.sp)
        }
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // Profiles
    Text(text = "پروفایل عملکردی سخت‌افزار:", color = TextPink, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
    Spacer(modifier = Modifier.height(6.dp))

    PerformanceMode.entries.forEach { mode ->
      val isSelected = mode == uiState.performanceMode
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 4.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(if (isSelected) NeonPinkContainer else SurfaceCard)
          .border(1.dp, if (isSelected) NeonPinkPrimary else SurfaceCardBorder, RoundedCornerShape(10.dp))
          .clickable { viewModel.setPerformanceMode(mode) }
          .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Box(
          modifier = Modifier
            .size(10.dp)
            .clip(CircleShape)
            .background(
              when (mode) {
                PerformanceMode.HYPER_TURBO -> PerformanceBeastRed
                PerformanceMode.BALANCED -> TurboActiveGreen
                PerformanceMode.ECO_BATTERY -> HyperOsOrange
              }
            )
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(text = mode.title, color = if (isSelected) NeonPinkLight else TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
          Text(text = mode.description, color = TextSecondary, fontSize = 11.sp)
        }
      }
    }

    // Performance Advisor Insights (Technique 31)
    if (uiState.advisorInsights.isNotEmpty()) {
      Spacer(modifier = Modifier.height(14.dp))
      Text(text = "مشاور هوشمند کارایی (Performance Advisor):", color = TextPink, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
      Spacer(modifier = Modifier.height(6.dp))

      Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        border = androidx.compose.foundation.BorderStroke(1.dp, NeonPinkPrimary.copy(alpha = 0.4f)),
        shape = RoundedCornerShape(12.dp)
      ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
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

    Spacer(modifier = Modifier.height(16.dp))

    val bench = uiState.benchmarkState
    val canStartBenchmark = uiState.textSlotModel.isLoaded &&
      !uiState.isStreaming &&
      !uiState.isGeneratingImage &&
      !bench.isRunning

    if (bench.isRunning) {
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .padding(bottom = 10.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        border = androidx.compose.foundation.BorderStroke(1.dp, NeonPinkPrimary.copy(alpha = 0.6f)),
        shape = RoundedCornerShape(12.dp)
      ) {
        Column(modifier = Modifier.padding(12.dp)) {
          Text(
            text = bench.currentStepLabel ?: "در حال اجرای بنچمارک واقعی…",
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
    }

    if (bench.samples.isNotEmpty()) {
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .padding(bottom = 12.dp)
          .testTag("benchmark_results_card"),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        border = androidx.compose.foundation.BorderStroke(1.dp, TurboActiveGreen.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(14.dp)
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "نتایج واقعی بنچمارک ۲ تا ۶ نخ",
              color = TextPrimary,
              fontSize = 13.5.sp,
              fontWeight = FontWeight.Bold
            )
            if (bench.batteryTempStartCelsius != null && bench.batteryTempEndCelsius != null) {
              val delta = bench.batteryTempEndCelsius - bench.batteryTempStartCelsius
              Text(
                text = String.format(java.util.Locale.US, "دما: %.1f→%.1f°C (%+.1f°)", bench.batteryTempStartCelsius, bench.batteryTempEndCelsius, delta),
                color = if (delta >= 2.5f) HyperOsOrange else TextSecondary,
                fontSize = 10.5.sp
              )
            }
          }

          bench.samples.forEach { sample ->
            val isOptimal = bench.selection?.optimalGenThreads == sample.threads
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(if (isOptimal) TurboActiveGreen.copy(alpha = 0.12f) else SurfaceObsidian)
                .border(
                  1.dp,
                  if (isOptimal) TurboActiveGreen.copy(alpha = 0.7f) else SurfaceCardBorder,
                  RoundedCornerShape(8.dp)
                )
                .padding(horizontal = 10.dp, vertical = 8.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Text(
                    text = "${sample.threads} نخ",
                    color = TextPrimary,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold
                  )
                  if (isOptimal) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                      text = "بهینه ✓",
                      color = TurboActiveGreen,
                      fontSize = 10.5.sp,
                      fontWeight = FontWeight.Bold
                    )
                  }
                }
                Text(
                  text = String.format(
                    java.util.Locale.US,
                    "پرامپت (TTFT %d ms): %.1f t/s",
                    sample.promptMs,
                    sample.promptTokensPerSec
                  ),
                  color = TextSecondary,
                  fontSize = 10.5.sp
                )
              }

              Column(horizontalAlignment = Alignment.End) {
                Text(
                  text = String.format(java.util.Locale.US, "%.1f tok/s", sample.genTokensPerSec),
                  color = if (isOptimal) TurboActiveGreen else NeonPinkLight,
                  fontSize = 13.sp,
                  fontWeight = FontWeight.Bold
                )
                Text(
                  text = if (sample.kvQ8Active) "KV Q8_0" else "KV F16",
                  color = TextTertiary,
                  fontSize = 9.5.sp
                )
              }
            }
          }

          bench.selection?.let { sel ->
            Text(
              text = String.format(
                java.util.Locale.US,
                "تنظیم خودکار اعمال‌شده: %d نخ تولید (%.1f tok/s) • %d نخ پردازش پرامپت (%.1f tok/s) • پروفایل %s",
                sel.optimalGenThreads,
                sel.peakGenTokPerSec,
                sel.optimalPromptThreads,
                sel.peakPromptTokPerSec,
                sel.recommendedMode.title
              ),
              color = TurboActiveGreen,
              fontSize = 11.sp,
              lineHeight = 16.sp
            )
          }
          bench.errorMessage?.let { err ->
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Default.Warning, contentDescription = null, tint = HyperOsOrange, modifier = Modifier.size(14.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(text = err, color = HyperOsOrange, fontSize = 10.5.sp)
            }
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
      shape = RoundedCornerShape(12.dp),
      modifier = Modifier
        .fillMaxWidth()
        .height(50.dp)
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
          bench.isRunning -> "توقف بنچمارک"
          uiState.textSlotModel.isLoaded -> "بنچمارک واقعی ۲ تا ۶ نخ و تنظیم خودکار"
          else -> "برای بنچمارک واقعی ابتدا یک مدل GGUF بارگذاری کنید"
        },
        color = BackgroundPitchBlack,
        fontSize = 12.5.sp,
        fontWeight = FontWeight.Bold
      )
    }
  }
}
