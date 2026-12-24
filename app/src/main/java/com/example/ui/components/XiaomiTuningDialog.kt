package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Launch
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.localization.AppLanguage
import com.example.core.localization.AppStrings
import com.example.hardware.HardwareTelemetry
import com.example.hardware.PerformanceMode
import com.example.hardware.XiaomiOptimizer
import com.example.ui.theme.BackgroundPitchBlack
import com.example.ui.theme.HyperOsOrange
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
import com.example.ui.theme.TurboActiveGreen

@Composable
fun XiaomiTuningDialog(
  telemetry: HardwareTelemetry?,
  currentMode: PerformanceMode,
  onSelectMode: (PerformanceMode) -> Unit,
  onDismiss: () -> Unit,
  isBatteryOptimizationIgnored: Boolean = false,
  kvCacheLabel: String = "Q8_0 + Flash Attention",
  onOpenBatterySettings: () -> Unit = {},
  onOpenAutostartSettings: () -> Unit = {},
  currentLanguage: AppLanguage = AppLanguage.FA
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    confirmButton = {
      TextButton(onClick = onDismiss) {
        Text(
          text = if (currentLanguage == AppLanguage.FA) "تایید و بازگشت" else "Done",
          color = NeonPinkPrimary
        )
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
            imageVector = Icons.Default.Speed,
            contentDescription = null,
            tint = HyperOsOrange,
            modifier = Modifier.size(22.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = AppStrings.tuningBadgeLabel(currentLanguage),
            color = TextPrimary,
            fontSize = 16.sp,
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
        StudioCard(
          borderColor = HyperOsOrange.copy(alpha = 0.45f),
          contentPadding = 12.dp
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = telemetry?.brandName ?: "Xiaomi",
              color = HyperOsOrange,
              fontSize = 13.sp,
              fontWeight = FontWeight.Bold
            )
            StudioPillBadge(
              text = telemetry?.hyperOsVersion ?: "HyperOS",
              accent = HyperOsOrange,
              monospace = true
            )
          }

          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = telemetry?.deviceModel ?: "Android device",
            color = TextPrimary,
            fontSize = 14.5.sp,
            fontWeight = FontWeight.Bold
          )
          Text(
            text = XiaomiOptimizer.getChipsetRecommendation(currentLanguage),
            color = TextSecondary,
            fontSize = 11.sp,
            lineHeight = 16.sp
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = if (currentLanguage == AppLanguage.FA) {
              "کش KV: $kvCacheLabel • باتری HyperOS: ${if (isBatteryOptimizationIgnored) "بدون محدودیت ✓" else "محدود ⚠️"}"
            } else {
              "KV Cache: $kvCacheLabel • Battery: ${if (isBatteryOptimizationIgnored) "Unrestricted ✓" else "Restricted ⚠️"}"
            },
            color = if (isBatteryOptimizationIgnored) TurboActiveGreen else HyperOsOrange,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = SaliMonoFontFamily
          )
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (telemetry != null) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(SurfaceCard)
              .border(1.dp, SurfaceCardBorder, RoundedCornerShape(12.dp))
              .padding(10.dp)
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Text(AppStrings.freeRamShort(currentLanguage), color = TextSecondary, fontSize = 11.5.sp)
              Text(
                text = "${telemetry.availRamGb} / ${telemetry.totalRamGb} GB (${telemetry.ramUsagePercent}%)",
                color = if (telemetry.ramUsagePercent > 80) PerformanceBeastRed else TurboActiveGreen,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = SaliMonoFontFamily,
                style = TextStyle(fontFeatureSettings = "tnum")
              )
            }
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
              progress = { telemetry.ramUsagePercent / 100f },
              modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape),
              color = if (telemetry.ramUsagePercent > 80) PerformanceBeastRed else NeonPinkPrimary,
              trackColor = SurfaceCardBorder
            )
          }

          Spacer(modifier = Modifier.height(8.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            StudioStatTile(
              label = AppStrings.sustainedCpu(currentLanguage),
              value = "${telemetry.cpuCores} cores",
              accent = NeonPinkLight,
              subValue = if (telemetry.performanceCores > 0 && telemetry.efficiencyCores > 0) {
                "${telemetry.performanceCores}P + ${telemetry.efficiencyCores}E"
              } else null,
              modifier = Modifier.weight(1f)
            )
            StudioStatTile(
              label = AppStrings.thermalTemp(currentLanguage),
              value = telemetry.batteryTempCelsius?.let { "$it °C" } ?: "—",
              accent = TurboActiveGreen,
              subValue = telemetry.batteryLevel.takeIf { it >= 0 }?.let { "Bat: $it%" },
              modifier = Modifier.weight(1f)
            )
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
          text = if (currentLanguage == AppLanguage.FA) "پروفایل پردازشی:" else "Inference Profile:",
          color = TextPink,
          fontSize = 12.sp,
          fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(6.dp))

        PerformanceMode.entries.forEach { mode ->
          val isSelected = mode == currentMode
          val modeColor = when (mode) {
            PerformanceMode.HYPER_TURBO -> PerformanceBeastRed
            PerformanceMode.BALANCED -> TurboActiveGreen
            PerformanceMode.ECO_BATTERY -> HyperOsOrange
          }

          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 4.dp)
              .heightIn(min = 48.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(if (isSelected) NeonPinkContainer else SurfaceCard)
              .border(1.dp, if (isSelected) NeonPinkPrimary else SurfaceCardBorder, RoundedCornerShape(10.dp))
              .clickable { onSelectMode(mode) }
              .padding(12.dp)
              .testTag("mode_${mode.name.lowercase()}"),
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
                text = AppStrings.performanceModeTitle(mode, currentLanguage),
                color = if (isSelected) NeonPinkLight else TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
              )
              Text(
                text = AppStrings.performanceModeDesc(mode, currentLanguage),
                color = TextSecondary,
                fontSize = 10.5.sp,
                lineHeight = 15.sp
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          OutlinedButton(
            onClick = onOpenBatterySettings,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .testTag("dialog_hyperos_battery_button")
          ) {
            Icon(Icons.AutoMirrored.Filled.Launch, contentDescription = null, tint = HyperOsOrange, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(AppStrings.openBatterySettingsBtn(currentLanguage), color = TextPrimary, fontSize = 10.5.sp, maxLines = 1)
          }
          OutlinedButton(
            onClick = onOpenAutostartSettings,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .testTag("dialog_hyperos_autostart_button")
          ) {
            Icon(Icons.AutoMirrored.Filled.Launch, contentDescription = null, tint = NeonPinkLight, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(AppStrings.openAutostartBtn(currentLanguage), color = TextPrimary, fontSize = 10.5.sp, maxLines = 1)
          }
        }
      }
    },
    containerColor = BackgroundPitchBlack,
    shape = RoundedCornerShape(18.dp)
  )
}
