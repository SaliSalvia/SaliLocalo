package com.example.ui.components

import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.core.localization.AppLanguage
import com.example.core.localization.AppStrings
import com.example.core.translation.OfflineTranslator
import com.example.data.ChatMessageEntity
import com.example.ui.theme.BrandAccentBrush
import com.example.ui.theme.NeonPinkContainer
import com.example.ui.theme.NeonPinkLight
import com.example.ui.theme.NeonPinkPrimary
import com.example.ui.theme.SaliMonoFontFamily
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardBorder
import com.example.ui.theme.SurfaceHighlightBorder
import com.example.ui.theme.SurfaceObsidianElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TurboActiveGreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale

@Composable
fun MessageBubble(
  message: ChatMessageEntity,
  currentLanguage: AppLanguage = AppLanguage.FA,
  onInspectZip: ((String) -> Unit)? = null,
  modifier: Modifier = Modifier
) {
  val isUser = message.role == "user"
  val context = LocalContext.current
  val clipboardManager = LocalClipboardManager.current
  val haptic = LocalHapticFeedback.current
  val coroutineScope = rememberCoroutineScope()

  var isTranslating by remember { mutableStateOf(false) }
  var translatedPersianText by remember { mutableStateOf<String?>(null) }
  var showTranslation by remember { mutableStateOf(false) }
  var copiedMessage by remember { mutableStateOf(false) }

  LaunchedEffect(copiedMessage) {
    if (copiedMessage) {
      delay(1500)
      copiedMessage = false
    }
  }

  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 14.dp, vertical = 6.dp),
    horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
  ) {
    if (isUser) {
      val userBubbleShape = RoundedCornerShape(
        topStart = 18.dp,
        topEnd = 18.dp,
        bottomStart = 18.dp,
        bottomEnd = 5.dp
      )
      Column(
        modifier = Modifier
          .widthIn(max = 360.dp)
          .clip(userBubbleShape)
          .background(
            Brush.verticalGradient(
              colors = listOf(
                NeonPinkContainer,
                NeonPinkContainer.copy(alpha = 0.82f)
              )
            )
          )
          .border(
            1.dp,
            Brush.verticalGradient(
              colors = listOf(
                NeonPinkPrimary.copy(alpha = 0.58f),
                NeonPinkPrimary.copy(alpha = 0.24f)
              )
            ),
            userBubbleShape
          )
          .padding(horizontal = 14.dp, vertical = 10.dp)
      ) {
        if (!message.attachmentsJson.isNullOrEmpty()) {
          val parts = message.attachmentsJson.split(";")
          for (part in parts) {
            val tokens = part.split(":")
            if (tokens.size >= 2) {
              val cat = tokens[0]
              val name = tokens[1]
              val size = tokens.getOrNull(2) ?: ""
              Text(
                text = "[$cat] $name ($size)",
                color = NeonPinkPrimary,
                fontSize = 11.sp,
                fontFamily = SaliMonoFontFamily,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 4.dp)
              )
            }
          }
        }

        Text(
          text = message.content,
          color = TextPrimary,
          fontSize = 14.5.sp,
          lineHeight = 22.sp
        )
      }
    } else {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
      ) {
        Box(
          modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(SurfaceObsidianElevated)
            .border(1.dp, BrandAccentBrush, CircleShape),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.AutoAwesome,
            contentDescription = AppStrings.assistantRoleLabel(currentLanguage),
            tint = NeonPinkPrimary,
            modifier = Modifier.size(16.dp)
          )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column(
          modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(18.dp))
            .background(SurfaceCard.copy(alpha = 0.78f))
            .border(
              1.dp,
              Brush.verticalGradient(
                colors = listOf(
                  SurfaceHighlightBorder.copy(alpha = 0.85f),
                  SurfaceCardBorder.copy(alpha = 0.55f)
                )
              ),
              RoundedCornerShape(18.dp)
            )
            .padding(horizontal = 13.dp, vertical = 11.dp)
        ) {
          if (!message.thinkingContent.isNullOrEmpty()) {
            ThinkingProcessCard(
              thinkingText = message.thinkingContent,
              isStreaming = false,
              durationMs = message.thinkingDurationMs,
              tokensPerSec = message.tokensPerSecond,
              currentLanguage = currentLanguage,
              modifier = Modifier.padding(bottom = 10.dp)
            )
          }

          val generatedImage = remember(message.imageResultUri) {
            message.imageResultUri?.takeIf { it.isNotEmpty() }?.let { path ->
              File(path).takeIf { it.exists() }
            }
          }
          if (generatedImage != null) {
            AsyncImage(
              model = generatedImage,
              contentDescription = if (currentLanguage == AppLanguage.FA) "تصویر محلی تولیدشده" else "Locally rendered artwork",
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .clip(RoundedCornerShape(14.dp))
                .border(1.dp, NeonPinkPrimary.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
            )
            Spacer(modifier = Modifier.height(10.dp))
          }

          SelectionContainer {
            MarkdownContent(
              rawText = message.content,
              currentLanguage = currentLanguage
            )
          }

          // Footer Action Bar with full >= 48dp touch targets
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(top = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
          ) {
            IconButton(
              onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                clipboardManager.setText(AnnotatedString(message.content))
                copiedMessage = true
                Toast.makeText(
                  context,
                  if (currentLanguage == AppLanguage.FA) "متن در حافظه کپی شد" else "Copied to clipboard",
                  Toast.LENGTH_SHORT
                ).show()
              },
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("copy_message_button")
            ) {
              AnimatedContent(
                targetState = copiedMessage,
                transitionSpec = {
                  (fadeIn(tween(140)) + scaleIn(tween(140), initialScale = 0.75f)) togetherWith
                    (fadeOut(tween(100)) + scaleOut(tween(100), targetScale = 0.75f))
                },
                label = "copyMsgIcon"
              ) { isCopied ->
                Icon(
                  imageVector = if (isCopied) Icons.Default.Check else Icons.Default.ContentCopy,
                  contentDescription = AppStrings.copyText(currentLanguage),
                  tint = if (isCopied) TurboActiveGreen else TextSecondary,
                  modifier = Modifier.size(16.dp)
                )
              }
            }

            IconButton(
              onClick = {
                val sendIntent = Intent().apply {
                  action = Intent.ACTION_SEND
                  putExtra(Intent.EXTRA_TEXT, message.content)
                  type = "text/plain"
                }
                val title = if (currentLanguage == AppLanguage.FA) "اشتراک‌گذاری پاسخ" else "Share response"
                context.startActivity(Intent.createChooser(sendIntent, title))
              },
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("share_message_button")
            ) {
              Icon(
                imageVector = Icons.Default.Share,
                contentDescription = if (currentLanguage == AppLanguage.FA) "اشتراک‌گذاری" else "Share",
                tint = TextSecondary,
                modifier = Modifier.size(16.dp)
              )
            }

            Spacer(modifier = Modifier.width(4.dp))

            Surface(
              onClick = {
                if (translatedPersianText == null) {
                  coroutineScope.launch {
                    isTranslating = true
                    translatedPersianText = OfflineTranslator.translateToPersian(message.content)
                    isTranslating = false
                    showTranslation = true
                  }
                } else {
                  showTranslation = !showTranslation
                }
              },
              shape = RoundedCornerShape(999.dp),
              color = if (showTranslation) NeonPinkContainer else SurfaceObsidianElevated,
              border = BorderStroke(
                1.dp,
                if (currentLanguage == AppLanguage.EN || showTranslation) NeonPinkPrimary.copy(alpha = 0.7f) else SurfaceCardBorder
              ),
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .heightIn(min = 48.dp)
                .testTag("translate_to_persian_button")
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                if (isTranslating) {
                  CircularProgressIndicator(
                    color = NeonPinkPrimary,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(12.dp)
                  )
                  Spacer(modifier = Modifier.width(5.dp))
                  Text(
                    text = if (currentLanguage == AppLanguage.FA) "در حال ترجمه..." else "Translating...",
                    color = NeonPinkLight,
                    fontSize = 10.5.sp
                  )
                } else {
                  Icon(
                    imageVector = Icons.Default.Translate,
                    contentDescription = AppStrings.translateToPersian(currentLanguage),
                    tint = if (showTranslation || currentLanguage == AppLanguage.EN) NeonPinkPrimary else TextSecondary,
                    modifier = Modifier.size(13.dp)
                  )
                  Spacer(modifier = Modifier.width(5.dp))
                  Text(
                    text = if (showTranslation) {
                      if (currentLanguage == AppLanguage.FA) "بستن ترجمه" else "Hide FA"
                    } else {
                      if (currentLanguage == AppLanguage.FA) "ترجمه فارسی" else "Persian"
                    },
                    color = if (showTranslation || currentLanguage == AppLanguage.EN) NeonPinkLight else TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                  )
                }
              }
            }

            if (message.tokensPerSecond > 0f) {
              Spacer(modifier = Modifier.weight(1f))
              StudioPillBadge(
                text = String.format(Locale.US, "%.1f t/s", message.tokensPerSecond),
                accent = TurboActiveGreen,
                monospace = true
              )
            }
          }

          AnimatedVisibility(visible = showTranslation && !translatedPersianText.isNullOrEmpty()) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(top = 8.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(SurfaceObsidianElevated)
                  .border(1.dp, NeonPinkPrimary.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                  .padding(12.dp)
                  .testTag("translated_persian_card")
              ) {
                Column {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Text(
                      text = AppStrings.translationResultTitle(currentLanguage),
                      color = NeonPinkLight,
                      fontSize = 12.sp,
                      fontWeight = FontWeight.Bold
                    )
                    IconButton(
                      onClick = {
                        clipboardManager.setText(AnnotatedString(translatedPersianText ?: ""))
                        Toast.makeText(
                          context,
                          if (currentLanguage == AppLanguage.FA) "ترجمه کپی شد" else "Translation copied",
                          Toast.LENGTH_SHORT
                        ).show()
                      },
                      modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                      Icon(
                        Icons.Default.ContentCopy,
                        contentDescription = AppStrings.copyText(currentLanguage),
                        tint = TextSecondary,
                        modifier = Modifier.size(14.dp)
                      )
                    }
                  }
                  Text(
                    text = translatedPersianText ?: "",
                    color = TextPrimary,
                    fontSize = 13.5.sp,
                    lineHeight = 22.sp
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}
