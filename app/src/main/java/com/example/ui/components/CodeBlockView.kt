package com.example.ui.components

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.localization.AppLanguage
import com.example.core.localization.AppStrings
import com.example.ui.theme.CodeBlockBg
import com.example.ui.theme.CodeBlockHeaderBg
import com.example.ui.theme.NeonPinkPrimary
import com.example.ui.theme.SaliMonoFontFamily
import com.example.ui.theme.SurfaceCardBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TurboActiveGreen
import kotlinx.coroutines.delay

@Composable
fun CodeBlockView(
  code: String,
  language: String = "code",
  currentLanguage: AppLanguage = AppLanguage.FA,
  modifier: Modifier = Modifier
) {
  val clipboardManager = LocalClipboardManager.current
  val context = LocalContext.current
  val haptic = LocalHapticFeedback.current
  var copied by remember { mutableStateOf(false) }

  LaunchedEffect(copied) {
    if (copied) {
      delay(1500)
      copied = false
    }
  }

  Column(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(12.dp))
      .background(CodeBlockBg)
      .border(1.dp, SurfaceCardBorder, RoundedCornerShape(12.dp))
  ) {
    // Header Bar
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .background(CodeBlockHeaderBg)
        .padding(start = 12.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Default.Terminal,
          contentDescription = null,
          tint = NeonPinkPrimary,
          modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = language.ifEmpty { "source" },
          color = TextSecondary,
          fontSize = 11.5.sp,
          fontWeight = FontWeight.Medium,
          fontFamily = SaliMonoFontFamily
        )
      }

      IconButton(
        onClick = {
          haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
          clipboardManager.setText(AnnotatedString(code))
          copied = true
          val msg = if (currentLanguage == AppLanguage.FA) "کد در حافظه کپی شد" else "Code copied"
          Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        },
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .testTag("copy_code_button")
      ) {
        AnimatedContent(
          targetState = copied,
          transitionSpec = {
            (fadeIn(tween(140)) + scaleIn(tween(140), initialScale = 0.75f)) togetherWith
              (fadeOut(tween(100)) + scaleOut(tween(100), targetScale = 0.75f))
          },
          label = "copyCodeIcon"
        ) { isCopied ->
          Icon(
            imageVector = if (isCopied) Icons.Default.Check else Icons.Default.ContentCopy,
            contentDescription = AppStrings.copyText(currentLanguage),
            tint = if (isCopied) TurboActiveGreen else TextSecondary,
            modifier = Modifier.size(16.dp)
          )
        }
      }
    }

    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(1.dp)
        .background(SurfaceCardBorder.copy(alpha = 0.65f))
    )

    // Code Content
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState())
        .padding(14.dp)
    ) {
      SelectionContainer {
        Text(
          text = code,
          color = TextPrimary,
          fontSize = 12.5.sp,
          lineHeight = 19.sp,
          fontFamily = SaliMonoFontFamily
        )
      }
    }
  }
}
