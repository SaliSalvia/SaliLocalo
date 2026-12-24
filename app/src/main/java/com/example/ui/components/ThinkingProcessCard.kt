package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.localization.AppLanguage
import com.example.core.localization.AppStrings
import com.example.ui.theme.EmberGlow
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.NeonPinkLight
import com.example.ui.theme.NeonPinkPrimary
import com.example.ui.theme.ReasoningBorder
import com.example.ui.theme.ReasoningBoxBg
import com.example.ui.theme.SaliMonoFontFamily
import com.example.ui.theme.SurfaceCardBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import java.util.Locale

@Composable
fun ThinkingProcessCard(
  thinkingText: String,
  isStreaming: Boolean,
  durationMs: Long,
  tokensPerSec: Float,
  currentLanguage: AppLanguage = AppLanguage.FA,
  modifier: Modifier = Modifier
) {
  var isExpanded by remember(isStreaming) {
    mutableStateOf(isStreaming)
  }

  val pulseAlpha = if (isStreaming) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val animatedAlpha by infiniteTransition.animateFloat(
      initialValue = 0.45f,
      targetValue = 1.0f,
      animationSpec = infiniteRepeatable(
        animation = tween(750, easing = FastOutSlowInEasing),
        repeatMode = RepeatMode.Reverse
      ),
      label = "pulseAlpha"
    )
    animatedAlpha
  } else {
    1f
  }

  val durationSeconds = remember(durationMs) {
    String.format(Locale.US, "%.1f", durationMs / 1000f)
  }
  val activeAccent = if (isStreaming) EmberOrange else NeonPinkPrimary

  Column(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(14.dp))
      .background(ReasoningBoxBg)
      .border(1.dp, if (isStreaming) EmberOrange.copy(alpha = 0.6f) else ReasoningBorder, RoundedCornerShape(14.dp))
      .padding(horizontal = 12.dp, vertical = 6.dp)
  ) {
    // Accessible >= 48dp header row
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 48.dp)
        .clickable { isExpanded = !isExpanded }
        .testTag("toggle_thinking_button"),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Row(
        modifier = Modifier.weight(1f),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Box(
          modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(activeAccent.copy(alpha = 0.16f)),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = if (isStreaming) Icons.Default.AutoAwesome else Icons.Default.Psychology,
            contentDescription = AppStrings.modelThinkingProcess(currentLanguage),
            tint = activeAccent,
            modifier = Modifier
              .size(16.dp)
              .then(if (isStreaming) Modifier.alpha(pulseAlpha) else Modifier)
          )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column {
          Text(
            text = if (isStreaming) {
              AppStrings.thinking(currentLanguage)
            } else {
              AppStrings.thinkingDuration(currentLanguage, durationSeconds)
            },
            color = if (isStreaming) EmberGlow else TextPrimary,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold
          )
          if (tokensPerSec > 0f) {
            val formattedTps = String.format(Locale.US, "%.1f", tokensPerSec)
            Text(
              text = AppStrings.tokensPerSec(currentLanguage, formattedTps),
              color = TextTertiary,
              fontSize = 10.5.sp,
              fontFamily = SaliMonoFontFamily,
              style = TextStyle(fontFeatureSettings = "tnum")
            )
          }
        }
      }

      Icon(
        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
        contentDescription = if (isExpanded) {
          AppStrings.clickToCollapseThinking(currentLanguage)
        } else {
          AppStrings.clickToExpandThinking(currentLanguage)
        },
        tint = TextSecondary,
        modifier = Modifier.size(20.dp)
      )
    }

    AnimatedVisibility(
      visible = isExpanded,
      enter = expandVertically() + fadeIn(),
      exit = shrinkVertically() + fadeOut()
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(bottom = 6.dp)
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(SurfaceCardBorder)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = thinkingText.ifEmpty {
            if (currentLanguage == AppLanguage.FA) "در حال جمع‌بندی استدلال‌ها..." else "Synthesizing reasoning steps..."
          },
          color = TextSecondary,
          fontSize = 12.sp,
          lineHeight = 19.sp,
          fontFamily = SaliMonoFontFamily,
          modifier = Modifier.padding(horizontal = 4.dp)
        )
      }
    }
  }
}
