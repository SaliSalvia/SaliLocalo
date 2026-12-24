package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
import com.example.core.rag.RetrievalResult
import com.example.core.security.ZipSecurity
import com.example.files.FileCategory
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioEmptyState
import com.example.ui.components.StudioPageFrame
import com.example.ui.components.StudioPillBadge
import com.example.ui.components.StudioSectionHeader
import com.example.ui.components.StudioStatTile
import com.example.ui.theme.AccentCyan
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
import com.example.ui.theme.TextTertiary
import com.example.ui.theme.TurboActiveGreen
import com.example.viewmodel.MainViewModel
import java.util.Locale

@Composable
fun FilesRagScreen(
  viewModel: MainViewModel,
  modifier: Modifier = Modifier
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val lang = uiState.appLanguage
  var searchQuery by remember { mutableStateOf("") }

  val filePicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument()
  ) { uri: Uri? ->
    uri?.let { viewModel.attachFileUri(it) }
  }

  val maxUncompressedMb = (ZipSecurity.MAX_TOTAL_UNCOMPRESSED_BYTES / (1024L * 1024L)).toInt()
  val maxZipEntries = ZipSecurity.MAX_FILES_COUNT
  val maxSingleFileMb = (ZipSecurity.MAX_SINGLE_FILE_BYTES / (1024L * 1024L)).toInt()

  StudioPageFrame(modifier = modifier) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
      StudioSectionHeader(
        icon = Icons.Default.FolderZip,
        title = AppStrings.filesTitle(lang),
        subtitle = AppStrings.filesSubtitle(lang),
        accent = AccentCyan,
        trailing = {
          Button(
            onClick = { filePicker.launch(arrayOf("*/*")) },
            colors = ButtonDefaults.buttonColors(containerColor = NeonPinkPrimary),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            modifier = Modifier.heightIn(min = 48.dp)
          ) {
            Icon(Icons.Default.Add, contentDescription = null, tint = BackgroundPitchBlack, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(5.dp))
            Text(
              text = if (lang == AppLanguage.FA) "افزودن" else "Attach",
              color = BackgroundPitchBlack,
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold
            )
          }
        }
      )

      Spacer(modifier = Modifier.height(12.dp))

      // Local RAG Summary Box
      StudioCard(
        borderColor = NeonPinkPrimary.copy(alpha = 0.4f),
        contentPadding = 12.dp
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          StudioStatTile(
            label = AppStrings.indexedDocsLabel(lang),
            value = "${uiState.ragSummary.totalDocuments}",
            accent = NeonPinkLight,
            modifier = Modifier.weight(1f)
          )
          StudioStatTile(
            label = AppStrings.indexedChunksLabel(lang),
            value = "${uiState.ragSummary.totalChunks}",
            accent = AccentCyan,
            modifier = Modifier.weight(1f)
          )
          if (uiState.ragSummary.totalChunks > 0) {
            IconButton(
              onClick = { viewModel.clearRagIndex() },
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(CircleShape)
                .background(SurfaceObsidianElevated)
            ) {
              Icon(
                Icons.Default.CleaningServices,
                contentDescription = AppStrings.clearRagAction(lang),
                tint = TextSecondary,
                modifier = Modifier.size(18.dp)
              )
            }
          }
        }

        if (uiState.ragSummary.indexedDocumentNames.isNotEmpty()) {
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = (if (lang == AppLanguage.FA) "اسناد فعال: " else "Indexed: ") +
              uiState.ragSummary.indexedDocumentNames.joinToString(", "),
            color = TextTertiary,
            fontSize = 10.5.sp,
            fontFamily = SaliMonoFontFamily,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // RAG Search Field
      OutlinedTextField(
        value = searchQuery,
        onValueChange = {
          searchQuery = it
          if (it.trim().length >= 2) {
            viewModel.executeRagQuery(it)
          } else {
            viewModel.clearRagQuery()
          }
        },
        placeholder = { Text(AppStrings.searchRagPlaceholder(lang), color = TextTertiary, fontSize = 12.5.sp) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = NeonPinkPrimary) },
        trailingIcon = {
          if (searchQuery.isNotEmpty()) {
            IconButton(
              onClick = {
                searchQuery = ""
                viewModel.clearRagQuery()
              },
              modifier = Modifier.minimumInteractiveComponentSize()
            ) {
              Icon(
                Icons.Default.Close,
                contentDescription = AppStrings.clearRagAction(lang),
                tint = TextSecondary,
                modifier = Modifier.size(18.dp)
              )
            }
          }
        },
        modifier = Modifier
          .fillMaxWidth()
          .testTag("rag_search_field"),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
          focusedContainerColor = SurfaceCard,
          unfocusedContainerColor = SurfaceCard,
          focusedBorderColor = NeonPinkPrimary,
          unfocusedBorderColor = SurfaceCardBorder,
          focusedTextColor = TextPrimary,
          unfocusedTextColor = TextPrimary
        ),
        singleLine = true
      )

      Spacer(modifier = Modifier.height(12.dp))

      if (uiState.ragResults.isNotEmpty()) {
        val topScore = remember(uiState.ragResults) {
          uiState.ragResults.maxOfOrNull { it.similarityScore }?.coerceAtLeast(0.01f) ?: 1f
        }
        Text(
          text = "${AppStrings.ragResultsTitle(lang)} (BM25)",
          color = TextPink,
          fontSize = 12.5.sp,
          fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(bottom = 24.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          items(items = uiState.ragResults, key = { it.chunk.id }) { result ->
            RagResultItem(result = result, maxScore = topScore, lang = lang)
          }
        }
      } else {
        StudioCard(
          borderColor = TurboActiveGreen.copy(alpha = 0.45f),
          contentPadding = 13.dp
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Security, contentDescription = null, tint = TurboActiveGreen, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = AppStrings.zipBombGuardTitle(lang),
              color = TurboActiveGreen,
              fontSize = 13.sp,
              fontWeight = FontWeight.Bold
            )
          }
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = if (lang == AppLanguage.FA) {
              "• محافظت ضد Zip Slip: اعتبارسنجی مسیر کانونیکال بدون استخراج خودکار روی دیسک.\n" +
                "• سپر واقعی Zip Bomb: سقف بازگشایی حداکثر $maxUncompressedMb مگابایت ($maxSingleFileMb MB برای هر فایل) و $maxZipEntries ورودی.\n" +
                "• خوانش امن با Storage Access Framework بدون دسترسی سراسری به حافظه."
            } else {
              "• Zip Slip Guard: canonical path verification with zero disk extraction.\n" +
                "• Enforced Zip-Bomb Caps: $maxUncompressedMb MB total ($maxSingleFileMb MB per file) and $maxZipEntries entries max.\n" +
                "• Zero-permission SAF streaming directly into the local BM25 index."
            },
            color = TextSecondary,
            fontSize = 11.5.sp,
            lineHeight = 18.sp
          )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
          text = AppStrings.attachedFilesTitle(lang),
          color = TextSecondary,
          fontSize = 12.sp,
          fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (uiState.attachedFiles.isEmpty()) {
          StudioCard(contentPadding = 4.dp, cornerRadius = 16.dp) {
            StudioEmptyState(
              icon = Icons.Default.Description,
              title = if (lang == AppLanguage.FA) "هنوز فایلی اضافه نشده" else "No files attached yet",
              description = AppStrings.noAttachedFilesHint(lang),
              accent = AccentCyan
            )
          }
        } else {
          LazyColumn(
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            items(items = uiState.attachedFiles, key = { it.uri }) { file ->
              StudioCard(contentPadding = 10.dp, cornerRadius = 12.dp) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween
                ) {
                  Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Icon(
                      imageVector = if (file.category == FileCategory.ZIP) Icons.Default.FolderZip else Icons.Default.Description,
                      contentDescription = null,
                      tint = NeonPinkPrimary,
                      modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                      Text(
                        text = file.fileName,
                        color = TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                      )
                      Text(
                        text = "${file.sizeFormatted} • ${AppStrings.fileCategoryLabel(file.category, lang)}",
                        color = TextSecondary,
                        fontSize = 11.sp
                      )
                    }
                  }

                  Row(verticalAlignment = Alignment.CenterVertically) {
                    if (file.category == FileCategory.ZIP) {
                      OutlinedButton(
                        onClick = { viewModel.inspectZipDetail(file) },
                        border = BorderStroke(1.dp, NeonPinkPrimary.copy(alpha = 0.55f)),
                        shape = RoundedCornerShape(9.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                      ) {
                        Text(AppStrings.inspectZip(lang), color = NeonPinkLight, fontSize = 11.sp)
                      }
                      Spacer(modifier = Modifier.width(4.dp))
                    }
                    IconButton(
                      onClick = { viewModel.removeAttachedFile(file) },
                      modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                      Icon(
                        Icons.Default.Close,
                        contentDescription = if (lang == AppLanguage.FA) "حذف فایل" else "Remove file",
                        tint = TextTertiary,
                        modifier = Modifier.size(16.dp)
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
  }
}

@Composable
private fun RagResultItem(
  result: RetrievalResult,
  maxScore: Float,
  lang: AppLanguage
) {
  val relativePct = ((result.similarityScore / maxScore) * 100f).toInt().coerceIn(1, 100)
  StudioCard(cornerRadius = 12.dp, contentPadding = 12.dp) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = result.chunk.documentName,
        color = NeonPinkLight,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.weight(1f),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
      Spacer(modifier = Modifier.width(8.dp))
      StudioPillBadge(
        text = String.format(Locale.US, "BM25 %.2f (%d%%)", result.similarityScore, relativePct),
        accent = TurboActiveGreen,
        monospace = true
      )
    }
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = result.chunk.text,
      color = TextPrimary,
      fontSize = 12.sp,
      fontFamily = SaliMonoFontFamily,
      lineHeight = 18.sp
    )
  }
}
