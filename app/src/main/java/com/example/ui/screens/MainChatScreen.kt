package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddComment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.core.localization.AppLanguage
import com.example.core.localization.AppStrings
import com.example.hardware.PerformanceMode
import com.example.ui.components.AttachedFileChip
import com.example.ui.components.MarkdownContent
import com.example.ui.components.MessageBubble
import com.example.ui.components.ModelManagerDialog
import com.example.ui.components.StudioPillBadge
import com.example.ui.components.ThinkingProcessCard
import com.example.ui.components.XiaomiTuningDialog
import com.example.ui.components.ZipViewerDialog
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentPurple
import com.example.ui.theme.BackgroundPitchBlack
import com.example.ui.theme.BrandAccentBrush
import com.example.ui.theme.CanvasAmbientGradient
import com.example.ui.theme.HyperOsOrange
import com.example.ui.theme.NeonPinkContainer
import com.example.ui.theme.NeonPinkLight
import com.example.ui.theme.NeonPinkPrimary
import com.example.ui.theme.PerformanceBeastRed
import com.example.ui.theme.SaliBrandFontFamily
import com.example.ui.theme.SaliMonoFontFamily
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardAlt
import com.example.ui.theme.SurfaceCardBorder
import com.example.ui.theme.SurfaceObsidian
import com.example.ui.theme.SurfaceObsidianElevated
import com.example.ui.theme.TextPink
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.theme.TurboActiveGreen
import com.example.viewmodel.AppScreen
import com.example.viewmodel.MainViewModel
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

@Composable
fun MainChatScreen(
  viewModel: MainViewModel,
  modifier: Modifier = Modifier
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val lang = uiState.appLanguage
  val isFa = lang == AppLanguage.FA
  val coroutineScope = rememberCoroutineScope()
  val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
  val listState = rememberLazyListState()
  val context = LocalContext.current
  val haptic = LocalHapticFeedback.current
  val snackbarHostState = remember { SnackbarHostState() }

  var inputText by remember { mutableStateOf("") }
  var isComposerFocused by remember { mutableStateOf(false) }
  var showAttachMenu by remember { mutableStateOf(false) }
  var ggufTargetSlot by remember { mutableStateOf("TEXT") }
  var searchQuery by remember { mutableStateOf("") }
  var showChatSearch by remember { mutableStateOf(false) }
  var notificationPromptAttempted by remember { mutableStateOf(false) }

  // Request Android 13+ notification permission gracefully so long foreground inference
  // shows a status notification with a one-tap Stop action (never blocks inference if denied).
  val notificationPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission()
  ) { _ ->
    notificationPromptAttempted = true
  }

  val submitMessage: () -> Unit = {
    val canSend = inputText.isNotBlank() || uiState.attachedFiles.isNotEmpty()
    if (canSend) {
      if (!notificationPromptAttempted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val granted = ContextCompat.checkSelfPermission(
          context,
          Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) {
          notificationPromptAttempted = true
          notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
      }
      haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
      viewModel.sendMessage(inputText)
      inputText = ""
    }
  }

  // Consume drafts forwarded from Voice Hub ("Send to Chat")
  LaunchedEffect(uiState.pendingChatDraft) {
    val draft = uiState.pendingChatDraft
    if (!draft.isNullOrBlank()) {
      inputText = if (inputText.isBlank()) draft else "$inputText\n$draft"
      viewModel.consumeChatDraft()
    }
  }

  // File pickers using Storage Access Framework (SAF)
  val filePicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument()
  ) { uri: Uri? ->
    uri?.let { viewModel.attachFileUri(it) }
  }

  val ggufPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument()
  ) { uri: Uri? ->
    uri?.let {
      if (ggufTargetSlot == "IMAGE") {
        viewModel.rejectImageModelImport()
      } else {
        viewModel.attachFileUri(it)
      }
    }
  }

  // Handle back button for drawer
  BackHandler(enabled = drawerState.isOpen) {
    coroutineScope.launch { drawerState.close() }
  }

  // Handle back button to return to CHAT screen from sub-screens
  BackHandler(enabled = !drawerState.isOpen && uiState.currentScreen != AppScreen.CHAT) {
    viewModel.switchScreen(AppScreen.CHAT)
  }

  val isNearBottom = {
    val info = listState.layoutInfo
    val lastVisible = info.visibleItemsInfo.lastOrNull()?.index ?: -1
    info.totalItemsCount == 0 || lastVisible < 0 || lastVisible >= info.totalItemsCount - 2
  }

  LaunchedEffect(uiState.currentScreen, uiState.messages.size, uiState.isStreaming) {
    if (uiState.currentScreen == AppScreen.CHAT && (uiState.messages.isNotEmpty() || uiState.isStreaming) && isNearBottom()) {
      delay(24)
      val target = listState.layoutInfo.totalItemsCount - 1
      if (target >= 0) listState.scrollToItem(target)
    }
  }

  LaunchedEffect(uiState.currentScreen) {
    if (uiState.currentScreen != AppScreen.CHAT) return@LaunchedEffect
    viewModel.liveStream
      .map { it.answer.length + it.thinking.length }
      .distinctUntilChanged()
      .collectLatest {
        delay(70)
        if (isNearBottom()) {
          val last = listState.layoutInfo.totalItemsCount - 1
          if (last >= 0) listState.scrollToItem(last)
        }
      }
  }

  val showScrollToBottom by remember {
    derivedStateOf {
      val info = listState.layoutInfo
      val lastVisible = info.visibleItemsInfo.lastOrNull()?.index ?: -1
      info.totalItemsCount > 0 && lastVisible >= 0 && lastVisible < info.totalItemsCount - 3
    }
  }

  LaunchedEffect(uiState.statusNotice) {
    uiState.statusNotice?.let { notice ->
      snackbarHostState.showSnackbar(notice)
      viewModel.dismissStatusNotice()
    }
  }

  ModalNavigationDrawer(
    drawerState = drawerState,
    drawerContent = {
      ModalDrawerSheet(
        drawerContainerColor = SurfaceObsidian,
        drawerContentColor = TextPrimary,
        modifier = Modifier.width(310.dp)
      ) {
        Column(
          modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp)
        ) {
          // Drawer Header
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(
              modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(BrandAccentBrush),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = BackgroundPitchBlack,
                modifier = Modifier.size(22.dp)
              )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = AppStrings.appTitle(lang),
                color = TextPrimary,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = SaliBrandFontFamily
              )
              Text(
                text = AppStrings.drawerHeaderSubtitle(lang),
                color = NeonPinkLight,
                fontSize = 11.sp
              )
            }
          }

          Spacer(modifier = Modifier.height(16.dp))

          // New Chat CTA
          Surface(
            onClick = {
              viewModel.createNewSession()
              viewModel.switchScreen(AppScreen.CHAT)
              coroutineScope.launch { drawerState.close() }
            },
            shape = RoundedCornerShape(14.dp),
            color = NeonPinkPrimary,
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 48.dp)
              .testTag("new_chat_button")
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(Icons.Default.AddComment, contentDescription = null, tint = BackgroundPitchBlack, modifier = Modifier.size(19.dp))
              Spacer(modifier = Modifier.width(10.dp))
              Text(
                text = AppStrings.newChat(lang),
                color = BackgroundPitchBlack,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold
              )
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          // Quick drawer pills: Turbo & Language
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Surface(
              onClick = { viewModel.toggleXiaomiTuning(true) },
              shape = RoundedCornerShape(12.dp),
              color = SurfaceCard,
              border = BorderStroke(1.dp, HyperOsOrange.copy(alpha = 0.4f)),
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("xiaomi_turbo_pill")
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
              ) {
                Box(
                  modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(
                      when (uiState.performanceMode) {
                        PerformanceMode.HYPER_TURBO -> PerformanceBeastRed
                        PerformanceMode.BALANCED -> TurboActiveGreen
                        PerformanceMode.ECO_BATTERY -> HyperOsOrange
                      }
                    )
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(Icons.Default.Speed, contentDescription = null, tint = HyperOsOrange, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = if (isFa) "توربو" else "Turbo",
                  color = HyperOsOrange,
                  fontSize = 11.5.sp,
                  fontWeight = FontWeight.Bold
                )
              }
            }

            Surface(
              onClick = { viewModel.toggleLanguage() },
              shape = RoundedCornerShape(12.dp),
              color = SurfaceCard,
              border = BorderStroke(1.dp, NeonPinkPrimary.copy(alpha = 0.35f)),
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("language_toggle_pill")
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
              ) {
                Text(
                  text = if (isFa) "🇮🇷" else "🇬🇧",
                  fontSize = 14.sp
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = if (isFa) "فارسی" else "English",
                  color = NeonPinkLight,
                  fontSize = 11.5.sp,
                  fontWeight = FontWeight.Bold
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(16.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(AppStrings.recentSessions(lang), color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Text(
              text = "${uiState.sessions.size}",
              color = TextTertiary,
              fontSize = 10.5.sp,
              fontFamily = SaliMonoFontFamily
            )
          }
          Spacer(modifier = Modifier.height(8.dp))

          // Sessions List
          LazyColumn(modifier = Modifier.weight(1f)) {
            items(uiState.sessions, key = { it.id }) { session ->
              val isSelected = session.id == uiState.currentSession?.id
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(vertical = 3.dp)
                  .heightIn(min = 48.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(if (isSelected) NeonPinkContainer.copy(alpha = 0.65f) else Color.Transparent)
                  .border(
                    1.dp,
                    if (isSelected) NeonPinkPrimary.copy(alpha = 0.45f) else Color.Transparent,
                    RoundedCornerShape(12.dp)
                  )
                  .clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    viewModel.selectSession(session)
                    viewModel.switchScreen(AppScreen.CHAT)
                    coroutineScope.launch { drawerState.close() }
                  }
                  .padding(start = 8.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Box(
                  modifier = Modifier
                    .width(3.dp)
                    .height(22.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (isSelected) BrandAccentBrush else SolidColor(Color.Transparent))
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = session.title,
                  color = if (isSelected) NeonPinkLight else TextSecondary,
                  fontSize = 13.sp,
                  fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.weight(1f)
                )
                if (uiState.sessions.size > 1) {
                  IconButton(
                    onClick = { viewModel.deleteSession(session.id) },
                    modifier = Modifier.minimumInteractiveComponentSize()
                  ) {
                    Icon(
                      Icons.Default.Delete,
                      contentDescription = if (isFa) "حذف گفت‌وگو" else "Delete chat session",
                      tint = TextTertiary,
                      modifier = Modifier.size(16.dp)
                    )
                  }
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(12.dp))

          // Drawer Footer Quick Specs
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(SurfaceCard)
              .border(1.dp, SurfaceCardBorder, RoundedCornerShape(12.dp))
              .padding(12.dp)
          ) {
            Column {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = uiState.deviceProfile?.deviceModel ?: if (isFa) "دستگاه اندروید" else "Android device",
                  color = HyperOsOrange,
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = uiState.deviceProfile?.androidVersion ?: if (isFa) "نامشخص" else "Unknown",
                  color = TextTertiary,
                  fontSize = 10.sp,
                  fontFamily = SaliMonoFontFamily
                )
              }
              Spacer(modifier = Modifier.height(6.dp))

              val totalRam = uiState.deviceProfile?.totalRamGb?.takeIf { it > 0f }
              if (totalRam != null) {
                val usedRam = (totalRam - (uiState.deviceProfile?.availRamGb ?: totalRam)).coerceAtLeast(0f)
                LinearProgressIndicator(
                  progress = { (usedRam / totalRam).coerceIn(0f, 1f) },
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp)),
                  color = if (usedRam / totalRam > 0.85f) PerformanceBeastRed else NeonPinkPrimary,
                  trackColor = SurfaceObsidianElevated
                )
                Spacer(modifier = Modifier.height(6.dp))
              }

              Text(
                text = uiState.deviceProfile?.let {
                  if (isFa) "RAM آزاد: ${it.availRamGb} / ${it.totalRamGb} GB"
                  else "Free RAM: ${it.availRamGb} / ${it.totalRamGb} GB"
                } ?: if (isFa) "RAM: در حال سنجش…" else "RAM: Measuring…",
                color = TextSecondary,
                fontSize = 11.sp,
                fontFamily = SaliMonoFontFamily
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = "SoC: ${uiState.deviceProfile?.socName ?: if (isFa) "نامشخص" else "Unknown"}",
                color = NeonPinkPrimary,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = SaliMonoFontFamily
              )
            }
          }
        }
      }
    }
  ) {
    Scaffold(
      modifier = modifier
        .fillMaxSize()
        .background(BackgroundPitchBlack),
      snackbarHost = {
        SnackbarHost(hostState = snackbarHostState) { data ->
          Snackbar(
            snackbarData = data,
            containerColor = SurfaceCardAlt,
            contentColor = TextPrimary,
            actionColor = NeonPinkPrimary,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.border(
              1.dp,
              NeonPinkPrimary.copy(alpha = 0.45f),
              RoundedCornerShape(14.dp)
            )
          )
        }
      },
      topBar = {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .background(SurfaceObsidian)
            .statusBarsPadding()
        ) {
          // Top Bar: menu drawer, brand mark, active model selector, search/export, new chat
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
          ) {
            IconButton(
              onClick = { coroutineScope.launch { drawerState.open() } },
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("drawer_menu_button")
            ) {
              Icon(
                Icons.Default.Menu,
                contentDescription = AppStrings.openDrawerDesc(lang),
                tint = TextSecondary,
                modifier = Modifier.size(22.dp)
              )
            }

            Box(
              modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(BrandAccentBrush),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                Icons.Default.AutoAwesome,
                contentDescription = AppStrings.appTitle(lang),
                tint = BackgroundPitchBlack,
                modifier = Modifier.size(18.dp)
              )
            }

            Spacer(modifier = Modifier.width(4.dp))

            // Active model selector pill (>= 48dp touch height)
            Row(
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(SurfaceObsidianElevated)
                .border(
                  1.dp,
                  if (uiState.textSlotModel.isLoaded) NeonPinkPrimary.copy(alpha = 0.38f) else SurfaceCardBorder,
                  RoundedCornerShape(14.dp)
                )
                .clickable { viewModel.toggleModelManager(true) }
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .testTag("model_selector_pill"),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Box(
                modifier = Modifier
                  .size(7.dp)
                  .clip(CircleShape)
                  .background(if (uiState.textSlotModel.isLoaded) TurboActiveGreen else AccentAmber)
              )
              Spacer(modifier = Modifier.width(7.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = if (uiState.textSlotModel.isLoaded) {
                    uiState.textSlotModel.modelName.take(22)
                  } else {
                    AppStrings.noModelLoadedBadge(lang)
                  },
                  color = TextPrimary,
                  fontSize = 11.5.sp,
                  fontWeight = FontWeight.SemiBold,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
                Text(
                  text = if (uiState.textSlotModel.isLoaded) {
                    "${uiState.textSlotModel.quantization} • ${uiState.textSlotModel.contextLength} ctx"
                  } else {
                    if (isFa) "برای انتخاب لمس کنید" else "Tap to choose model"
                  },
                  color = if (uiState.textSlotModel.isLoaded) NeonPinkLight else TextTertiary,
                  fontSize = 9.5.sp,
                  fontFamily = if (uiState.textSlotModel.isLoaded) SaliMonoFontFamily else null,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
              }
              Icon(
                Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = TextTertiary,
                modifier = Modifier.size(16.dp)
              )
            }

            if (uiState.currentScreen == AppScreen.CHAT) {
              IconButton(
                onClick = {
                  showChatSearch = !showChatSearch
                  if (!showChatSearch) searchQuery = ""
                },
                modifier = Modifier
                  .minimumInteractiveComponentSize()
                  .testTag("chat_search_toggle_button")
              ) {
                Icon(
                  Icons.Default.Search,
                  contentDescription = if (isFa) "جست‌وجو در گفت‌وگو" else "Search conversation",
                  tint = if (showChatSearch) NeonPinkPrimary else TextSecondary,
                  modifier = Modifier.size(20.dp)
                )
              }

              IconButton(
                onClick = {
                  val markdown = viewModel.exportSessionAsMarkdown()
                  val sendIntent = Intent().apply {
                    action = Intent.ACTION_SEND
                    putExtra(Intent.EXTRA_TEXT, markdown)
                    type = "text/markdown"
                  }
                  context.startActivity(
                    Intent.createChooser(sendIntent, AppStrings.exportMarkdown(lang))
                  )
                },
                modifier = Modifier
                  .minimumInteractiveComponentSize()
                  .testTag("export_session_button")
              ) {
                Icon(
                  Icons.Default.Share,
                  contentDescription = AppStrings.exportMarkdown(lang),
                  tint = TextSecondary,
                  modifier = Modifier.size(20.dp)
                )
              }
            }

            IconButton(
              onClick = {
                viewModel.createNewSession()
                viewModel.switchScreen(AppScreen.CHAT)
              },
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("top_new_chat_button")
            ) {
              Box(
                modifier = Modifier
                  .size(36.dp)
                  .clip(CircleShape)
                  .background(NeonPinkContainer)
                  .border(1.dp, NeonPinkPrimary.copy(alpha = 0.4f), CircleShape),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  Icons.Default.AddComment,
                  contentDescription = AppStrings.newChat(lang),
                  tint = NeonPinkPrimary,
                  modifier = Modifier.size(18.dp)
                )
              }
            }
          }

          // Top Hub Navigation Tabs (>= 48dp accessible touch height on row items)
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState())
              .padding(horizontal = 10.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            val tabs = listOf(
              Pair(AppScreen.CHAT, AppStrings.tabChat(lang)),
              Pair(AppScreen.MODELS, AppStrings.tabModels(lang)),
              Pair(AppScreen.FILES, AppStrings.tabFiles(lang)),
              Pair(AppScreen.IMAGE, AppStrings.tabImage(lang)),
              Pair(AppScreen.VOICE, AppStrings.tabVoice(lang)),
              Pair(AppScreen.PERFORMANCE, AppStrings.tabPerformance(lang)),
              Pair(AppScreen.SETTINGS, AppStrings.tabSettings(lang))
            )

            tabs.forEach { (screen, label) ->
              val isSelected = uiState.currentScreen == screen
              val background by animateColorAsState(
                targetValue = if (isSelected) NeonPinkContainer else Color.Transparent,
                animationSpec = tween(180),
                label = "tabBackground"
              )
              val foreground by animateColorAsState(
                targetValue = if (isSelected) NeonPinkLight else TextSecondary,
                animationSpec = tween(180),
                label = "tabForeground"
              )
              Row(
                modifier = Modifier
                  .heightIn(min = 48.dp)
                  .clip(RoundedCornerShape(13.dp))
                  .background(background)
                  .border(
                    1.dp,
                    if (isSelected) NeonPinkPrimary.copy(alpha = 0.85f) else SurfaceCardBorder,
                    RoundedCornerShape(13.dp)
                  )
                  .clickable {
                    if (!isSelected) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    viewModel.switchScreen(screen)
                  }
                  .padding(horizontal = 12.dp, vertical = 10.dp)
                  .testTag("nav_${screen.name.lowercase()}"),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Icon(
                  imageVector = screenIcon(screen),
                  contentDescription = null,
                  tint = foreground,
                  modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                  text = label,
                  color = foreground,
                  fontSize = 11.5.sp,
                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                )
                if (isSelected) {
                  Spacer(modifier = Modifier.width(5.dp))
                  Box(
                    modifier = Modifier
                      .size(5.dp)
                      .clip(CircleShape)
                      .background(HyperOsOrange)
                  )
                }
              }
            }
          }

          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(1.dp)
              .background(SurfaceCardBorder.copy(alpha = 0.55f))
          )
        }
      },
      bottomBar = {
        if (uiState.currentScreen == AppScreen.CHAT) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .background(SurfaceObsidian),
            contentAlignment = Alignment.Center
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 820.dp)
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
              // Resource Guard Alert Banner
              if (uiState.resourceSnapshot?.isAiExecutionAllowed == false) {
                Box(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(PerformanceBeastRed.copy(alpha = 0.2f))
                    .border(1.dp, PerformanceBeastRed, RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                  val reason = uiState.resourceSnapshot?.activeConstraintReason
                    ?: if (isFa) "فشار منابع" else "Resource limit"
                  Text(
                    text = if (isFa) {
                      "🛑 تولید متوقف شد: $reason. پس از بازگشت حافظه و وضعیت حرارتی به محدودهٔ ایمن ادامه دهید."
                    } else {
                      "🛑 Generation paused: $reason. Resume once memory and thermals return to safe bounds."
                    },
                    color = PerformanceBeastRed,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold
                  )
                }
              }

              // Intelligent Router Notice
              if (uiState.routerNotice != null) {
                Box(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(NeonPinkContainer)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                  Text(
                    text = "🎯 AI Router: ${uiState.routerNotice}",
                    color = NeonPinkLight,
                    fontSize = 11.sp
                  )
                }
              }

              // Attachment Preview Tray
              if (uiState.attachedFiles.isNotEmpty()) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(bottom = 8.dp),
                  horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                  uiState.attachedFiles.forEach { file ->
                    AttachedFileChip(
                      file = file,
                      onRemove = { viewModel.removeAttachedFile(file) },
                      onInspectZip = { viewModel.inspectZipDetail(file) },
                      currentLanguage = lang
                    )
                  }
                }
              }

              // Composer Row (all touch targets >= 48dp)
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Box {
                  IconButton(
                    onClick = { showAttachMenu = true },
                    modifier = Modifier
                      .size(48.dp)
                      .clip(CircleShape)
                      .background(SurfaceObsidianElevated)
                      .border(
                        1.dp,
                        if (uiState.attachedFiles.isNotEmpty()) HyperOsOrange.copy(alpha = 0.7f) else SurfaceCardBorder,
                        CircleShape
                      )
                      .testTag("attach_menu_button")
                  ) {
                    Icon(
                      imageVector = Icons.Default.Add,
                      contentDescription = AppStrings.attachFile(lang),
                      tint = if (uiState.attachedFiles.isNotEmpty()) HyperOsOrange else NeonPinkPrimary,
                      modifier = Modifier.size(21.dp)
                    )
                  }
                  if (uiState.attachedFiles.isNotEmpty()) {
                    Box(
                      modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 4.dp, end = 4.dp)
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(HyperOsOrange)
                        .border(1.5.dp, SurfaceObsidian, CircleShape)
                    )
                  }

                  DropdownMenu(
                    expanded = showAttachMenu,
                    onDismissRequest = { showAttachMenu = false },
                    modifier = Modifier.background(SurfaceObsidianElevated)
                  ) {
                    DropdownMenuItem(
                      text = {
                        Text(
                          text = if (isFa) "📦 فایل فشرده ZIP (پارس و RAG)" else "📦 ZIP Archive (Inspect & RAG)",
                          color = TextPrimary,
                          fontSize = 13.sp
                        )
                      },
                      leadingIcon = { Icon(Icons.Default.FolderZip, contentDescription = null, tint = NeonPinkPrimary) },
                      onClick = {
                        showAttachMenu = false
                        filePicker.launch(arrayOf("application/zip", "application/x-zip-compressed"))
                      }
                    )
                    DropdownMenuItem(
                      text = {
                        Text(
                          text = if (isFa) "🖼️ تصویر / عکس (تحلیل Vision)" else "🖼️ Image / Photo (Vision analysis)",
                          color = TextPrimary,
                          fontSize = 13.sp
                        )
                      },
                      leadingIcon = { Icon(Icons.Default.Image, contentDescription = null, tint = NeonPinkPrimary) },
                      onClick = {
                        showAttachMenu = false
                        filePicker.launch(arrayOf("image/*"))
                      }
                    )
                    DropdownMenuItem(
                      text = {
                        Text(
                          text = if (isFa) "📄 سند متنی، کد یا PDF" else "📄 Document, Source Code or PDF",
                          color = TextPrimary,
                          fontSize = 13.sp
                        )
                      },
                      leadingIcon = { Icon(Icons.Default.Description, contentDescription = null, tint = NeonPinkPrimary) },
                      onClick = {
                        showAttachMenu = false
                        filePicker.launch(arrayOf("text/*", "application/json", "application/pdf", "*/*"))
                      }
                    )
                    DropdownMenuItem(
                      text = {
                        Text(
                          text = if (isFa) "🧠 بارگذاری مدل هوش مصنوعی .gguf" else "🧠 Import AI Model (.gguf)",
                          color = TextPink,
                          fontSize = 13.sp
                        )
                      },
                      leadingIcon = { Icon(Icons.Default.Memory, contentDescription = null, tint = TextPink) },
                      onClick = {
                        showAttachMenu = false
                        ggufTargetSlot = "TEXT"
                        ggufPicker.launch(arrayOf("*/*"))
                      }
                    )
                  }
                }

                Spacer(modifier = Modifier.width(8.dp))

                val isComposerActive = isComposerFocused || inputText.isNotBlank()
                val inputBorderBrush = if (isComposerActive) {
                  BrandAccentBrush
                } else {
                  SolidColor(SurfaceCardBorder)
                }

                Box(
                  modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(SurfaceObsidianElevated)
                    .border(if (isComposerActive) 1.5.dp else 1.dp, inputBorderBrush, RoundedCornerShape(24.dp))
                    .padding(horizontal = 15.dp, vertical = 12.dp),
                  contentAlignment = Alignment.CenterStart
                ) {
                  if (inputText.isEmpty()) {
                    Text(
                      text = AppStrings.inputPlaceholder(lang),
                      color = TextTertiary,
                      fontSize = 13.sp,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis
                    )
                  }
                  BasicTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    modifier = Modifier
                      .fillMaxWidth()
                      .onFocusChanged { isComposerFocused = it.isFocused }
                      .testTag("chat_input_field"),
                    textStyle = TextStyle(
                      color = TextPrimary,
                      fontSize = 14.sp,
                      lineHeight = 21.sp
                    ),
                    cursorBrush = SolidColor(NeonPinkPrimary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { submitMessage() }),
                    maxLines = 5
                  )
                }

                Spacer(modifier = Modifier.width(8.dp))

                val isBusy = uiState.isStreaming || uiState.isGeneratingImage
                val canSend = inputText.isNotBlank() || uiState.attachedFiles.isNotEmpty()
                AnimatedContent(
                  targetState = isBusy,
                  transitionSpec = {
                    (fadeIn(tween(150)) + scaleIn(tween(150), initialScale = 0.82f)) togetherWith
                      (fadeOut(tween(120)) + scaleOut(tween(120), targetScale = 0.82f))
                  },
                  label = "composerActionButton"
                ) { busy ->
                  if (busy) {
                    IconButton(
                      onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.stopGeneration()
                      },
                      modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(HyperOsOrange)
                        .testTag("stop_generation_button")
                    ) {
                      Icon(
                        imageVector = Icons.Default.Stop,
                        contentDescription = AppStrings.stop(lang),
                        tint = BackgroundPitchBlack,
                        modifier = Modifier.size(21.dp)
                      )
                    }
                  } else {
                    IconButton(
                      onClick = submitMessage,
                      enabled = canSend,
                      modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(if (canSend) BrandAccentBrush else SolidColor(SurfaceCard))
                        .border(
                          1.dp,
                          if (canSend) NeonPinkLight.copy(alpha = 0.45f) else SurfaceCardBorder,
                          CircleShape
                        )
                        .testTag("send_button")
                    ) {
                      Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = AppStrings.send(lang),
                        tint = if (canSend) BackgroundPitchBlack else TextTertiary,
                        modifier = Modifier.size(20.dp)
                      )
                    }
                  }
                }
              }
            }
          }
        }
      }
    ) { innerPadding ->
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .background(CanvasAmbientGradient)
          .drawBehind {
            drawCircle(
              brush = Brush.radialGradient(
                colors = listOf(NeonPinkPrimary.copy(alpha = 0.11f), Color.Transparent),
                center = Offset(size.width * 0.2f, size.height * 0.12f),
                radius = size.maxDimension * 0.5f
              ),
              radius = size.maxDimension * 0.5f,
              center = Offset(size.width * 0.2f, size.height * 0.12f)
            )
            drawCircle(
              brush = Brush.radialGradient(
                colors = listOf(HyperOsOrange.copy(alpha = 0.08f), Color.Transparent),
                center = Offset(size.width * 0.85f, size.height * 0.82f),
                radius = size.maxDimension * 0.45f
              ),
              radius = size.maxDimension * 0.45f,
              center = Offset(size.width * 0.85f, size.height * 0.82f)
            )
          }
      ) {
        AnimatedContent(
          targetState = uiState.currentScreen,
          transitionSpec = {
            val dir = if (targetState.ordinal >= initialState.ordinal) 1 else -1
            val layoutSign = if (isFa) -dir else dir
            (fadeIn(tween(200)) + slideInHorizontally(tween(200)) { fullWidth -> (fullWidth / 14) * layoutSign }) togetherWith
              (fadeOut(tween(130)) + slideOutHorizontally(tween(130)) { fullWidth -> -(fullWidth / 18) * layoutSign })
          },
          label = "hubScreen"
        ) { screen ->
          when (screen) {
            AppScreen.MODELS -> ModelsHubScreen(viewModel = viewModel)
            AppScreen.FILES -> FilesRagScreen(viewModel = viewModel)
            AppScreen.IMAGE -> ImageHubScreen(viewModel = viewModel)
            AppScreen.VOICE -> VoiceHubScreen(viewModel = viewModel)
            AppScreen.PERFORMANCE -> PerformanceHubScreen(viewModel = viewModel)
            AppScreen.SETTINGS -> SettingsHubScreen(viewModel = viewModel)
            AppScreen.CHAT -> {
              if (uiState.messages.isEmpty() && !uiState.isStreaming && !uiState.isGeneratingImage) {
                Box(
                  modifier = Modifier.fillMaxSize(),
                  contentAlignment = Alignment.TopCenter
                ) {
                  Column(
                    modifier = Modifier
                      .fillMaxSize()
                      .widthIn(max = 720.dp)
                      .verticalScroll(rememberScrollState())
                      .padding(horizontal = 18.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Top
                  ) {
                    val heroPulse = rememberInfiniteTransition(label = "heroPulse")
                    val ringScale by heroPulse.animateFloat(
                      initialValue = 0.94f,
                      targetValue = 1.07f,
                      animationSpec = infiniteRepeatable(
                        animation = tween(2200, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                      ),
                      label = "heroRingScale"
                    )
                    Box(
                      modifier = Modifier
                        .size(96.dp)
                        .graphicsLayer {
                          scaleX = ringScale
                          scaleY = ringScale
                        }
                        .clip(CircleShape)
                        .background(
                          Brush.radialGradient(
                            colors = listOf(
                              HyperOsOrange.copy(alpha = 0.24f),
                              NeonPinkPrimary.copy(alpha = 0.28f),
                              Color.Transparent
                            )
                          )
                        ),
                      contentAlignment = Alignment.Center
                    ) {
                      Box(
                        modifier = Modifier
                          .size(66.dp)
                          .clip(CircleShape)
                          .background(BrandAccentBrush)
                          .border(1.dp, NeonPinkLight.copy(alpha = 0.65f), CircleShape),
                        contentAlignment = Alignment.Center
                      ) {
                        Icon(
                          imageVector = Icons.Default.AutoAwesome,
                          contentDescription = null,
                          tint = BackgroundPitchBlack,
                          modifier = Modifier.size(32.dp)
                        )
                      }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                      text = AppStrings.appTitle(lang),
                      color = TextPrimary,
                      fontSize = 24.sp,
                      fontWeight = FontWeight.Bold,
                      fontFamily = SaliBrandFontFamily,
                      letterSpacing = 0.3.sp
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                      text = AppStrings.appSubtitle(lang),
                      color = TextSecondary,
                      fontSize = 12.sp,
                      lineHeight = 18.sp,
                      textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Honest model readiness pill (>= 48dp height)
                    Surface(
                      onClick = { viewModel.switchScreen(AppScreen.MODELS) },
                      shape = RoundedCornerShape(14.dp),
                      color = if (uiState.textSlotModel.isLoaded) SurfaceCard else NeonPinkContainer,
                      border = BorderStroke(
                        1.dp,
                        if (uiState.textSlotModel.isLoaded) SurfaceCardBorder else NeonPinkPrimary.copy(alpha = 0.55f)
                      ),
                      modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                      Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                      ) {
                        Box(
                          modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(if (uiState.textSlotModel.isLoaded) TurboActiveGreen else AccentAmber)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                          text = if (uiState.textSlotModel.isLoaded) {
                            "${AppStrings.readyBadge(lang)}: ${uiState.textSlotModel.modelName.take(26)}"
                          } else {
                            if (isFa) "مدلی بارگذاری نشده — انتخاب مدل GGUF" else "No model loaded — Pick a GGUF model"
                          },
                          color = if (uiState.textSlotModel.isLoaded) TextPrimary else NeonPinkLight,
                          fontSize = 12.sp,
                          fontWeight = FontWeight.Medium,
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                          Icons.AutoMirrored.Filled.ArrowForward,
                          contentDescription = null,
                          tint = TextTertiary,
                          modifier = Modifier.size(15.dp)
                        )
                      }
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically
                    ) {
                      Text(
                        text = if (isFa) "شروع سریع" else "Quick start",
                        color = TextPrimary,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold
                      )
                      Text(
                        text = if (isFa) "آفلاین • خصوصی" else "Offline • Private",
                        color = TextTertiary,
                        fontSize = 10.5.sp
                      )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    val quickActions = if (isFa) listOf(
                      ChatSuggestion("گفت‌وگو با مدل محلی", "پرسش و پاسخ کاملاً آفلاین روی همین گوشی", "سلام! خودت را معرفی کن و بگو چه کارهایی می‌توانی آفلاین انجام دهی.", Icons.AutoMirrored.Filled.Chat, NeonPinkPrimary),
                      ChatSuggestion("تحلیل فایل و سورس‌کد", "ZIP، متن و PDF با بازیابی محلی RAG", "این فایل را بررسی و خلاصه کن", Icons.Default.FolderZip, AccentCyan),
                      ChatSuggestion("انتخاب مدل مناسب گوشی", "مدل‌های سبک و سریع GGUF", "", Icons.Default.Memory, AccentPurple, targetScreen = AppScreen.MODELS),
                      ChatSuggestion("وضعیت سخت‌افزار و HyperOS", "RAM، دما، بنچمارک و تنظیمات Turbo", "", Icons.Default.Speed, HyperOsOrange, opensTuning = true)
                    ) else listOf(
                      ChatSuggestion("Chat with a local model", "Private answers running entirely on this phone", "Hello! Introduce yourself and tell me what you can do offline.", Icons.AutoMirrored.Filled.Chat, NeonPinkPrimary),
                      ChatSuggestion("Inspect files and code", "ZIP, text and PDF with local RAG", "Please inspect and summarize this file", Icons.Default.FolderZip, AccentCyan),
                      ChatSuggestion("Choose the right model", "Fast, lightweight GGUF models", "", Icons.Default.Memory, AccentPurple, targetScreen = AppScreen.MODELS),
                      ChatSuggestion("Hardware status & HyperOS", "RAM, thermals, benchmark & Turbo", "", Icons.Default.Speed, HyperOsOrange, opensTuning = true)
                    )

                    Column(
                      modifier = Modifier.fillMaxWidth(),
                      verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                      quickActions.chunked(2).forEach { rowItems ->
                        Row(
                          modifier = Modifier.fillMaxWidth(),
                          horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                          rowItems.forEach { item ->
                            Surface(
                              onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                when {
                                  item.targetScreen != null -> viewModel.switchScreen(item.targetScreen)
                                  item.opensTuning -> viewModel.toggleXiaomiTuning(true)
                                  else -> inputText = item.prompt
                                }
                              },
                              shape = RoundedCornerShape(16.dp),
                              color = SurfaceCard.copy(alpha = 0.9f),
                              border = BorderStroke(
                                1.dp,
                                Brush.verticalGradient(
                                  colors = listOf(
                                    item.accent.copy(alpha = 0.35f),
                                    SurfaceCardBorder.copy(alpha = 0.7f)
                                  )
                                )
                              ),
                              modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 114.dp)
                            ) {
                              Column(
                                modifier = Modifier.padding(13.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                              ) {
                                Row(
                                  modifier = Modifier.fillMaxWidth(),
                                  horizontalArrangement = Arrangement.SpaceBetween,
                                  verticalAlignment = Alignment.CenterVertically
                                ) {
                                  Box(
                                    modifier = Modifier
                                      .size(36.dp)
                                      .clip(RoundedCornerShape(11.dp))
                                      .background(item.accent.copy(alpha = 0.14f))
                                      .border(1.dp, item.accent.copy(alpha = 0.28f), RoundedCornerShape(11.dp)),
                                    contentAlignment = Alignment.Center
                                  ) {
                                    Icon(
                                      imageVector = item.icon,
                                      contentDescription = null,
                                      tint = item.accent,
                                      modifier = Modifier.size(18.dp)
                                    )
                                  }
                                  Icon(
                                    Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = TextTertiary,
                                    modifier = Modifier.size(14.dp)
                                  )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Column {
                                  Text(
                                    text = item.title,
                                    color = TextPrimary,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                  )
                                  Spacer(modifier = Modifier.height(2.dp))
                                  Text(
                                    text = item.subtitle,
                                    color = TextSecondary,
                                    fontSize = 10.sp,
                                    lineHeight = 14.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                  )
                                }
                              }
                            }
                          }
                        }
                      }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                      text = if (isFa) {
                        "همهٔ مدل‌ها روی همین دستگاه اجرا می‌شوند؛ هیچ داده‌ای به اینترنت ارسال نمی‌شود."
                      } else {
                        "Every model runs locally on this device; zero data leaves your phone."
                      },
                      color = TextTertiary,
                      fontSize = 10.5.sp,
                      lineHeight = 16.sp,
                      textAlign = TextAlign.Center
                    )
                  }
                }
              } else {
                Box(
                  modifier = Modifier.fillMaxSize(),
                  contentAlignment = Alignment.TopCenter
                ) {
                  Column(
                    modifier = Modifier
                      .fillMaxSize()
                      .widthIn(max = 820.dp)
                  ) {
                    // In-conversation search field
                    AnimatedVisibility(visible = showChatSearch) {
                      OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                          Text(
                            text = if (isFa) "جست‌وجو در این گفت‌وگو…" else "Search in this conversation…",
                            color = TextTertiary,
                            fontSize = 12.sp
                          )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                          focusedContainerColor = BackgroundPitchBlack,
                          unfocusedContainerColor = BackgroundPitchBlack,
                          focusedBorderColor = NeonPinkPrimary,
                          unfocusedBorderColor = SurfaceCardBorder,
                          focusedTextColor = TextPrimary,
                          unfocusedTextColor = TextPrimary
                        ),
                        trailingIcon = {
                          if (searchQuery.isNotEmpty()) {
                            IconButton(
                              onClick = { searchQuery = "" },
                              modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                              Icon(
                                Icons.Default.Close,
                                contentDescription = if (isFa) "پاک کردن جستجو" else "Clear search",
                                tint = TextTertiary,
                                modifier = Modifier.size(16.dp)
                              )
                            }
                          }
                        },
                        modifier = Modifier
                          .fillMaxWidth()
                          .padding(horizontal = 14.dp, vertical = 6.dp)
                          .testTag("chat_search_field")
                      )
                    }

                    val filteredMessages = remember(uiState.messages, searchQuery) {
                      if (searchQuery.isBlank()) {
                        uiState.messages
                      } else {
                        uiState.messages.filter { msg ->
                          msg.content.contains(searchQuery, ignoreCase = true) ||
                            (msg.thinkingContent ?: "").contains(searchQuery, ignoreCase = true)
                        }
                      }
                    }

                    LazyColumn(
                      state = listState,
                      modifier = Modifier.fillMaxSize(),
                      contentPadding = PaddingValues(top = 10.dp, bottom = 72.dp)
                    ) {
                      items(
                        items = filteredMessages,
                        key = { it.id },
                        contentType = { "message" }
                      ) { msg ->
                        MessageBubble(
                          message = msg,
                          currentLanguage = lang,
                          onInspectZip = { zipName ->
                            val found = uiState.attachedFiles.find { it.fileName == zipName }
                            if (found != null) viewModel.inspectZipDetail(found)
                          },
                          modifier = Modifier.animateItem()
                        )
                      }

                      if (uiState.isGeneratingImage) {
                        item {
                          Box(
                            modifier = Modifier
                              .fillMaxWidth()
                              .padding(horizontal = 14.dp, vertical = 6.dp)
                              .clip(RoundedCornerShape(12.dp))
                              .background(SurfaceCard)
                              .border(1.dp, NeonPinkPrimary, RoundedCornerShape(12.dp))
                              .padding(12.dp)
                          ) {
                            Column {
                              Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = NeonPinkPrimary, strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                  text = if (isFa) {
                                    "تولید تصویر محلی (${uiState.imageProgress?.step ?: 1}/${uiState.imageProgress?.totalSteps ?: 15})..."
                                  } else {
                                    "Rendering procedural artwork (${uiState.imageProgress?.step ?: 1}/${uiState.imageProgress?.totalSteps ?: 15})..."
                                  },
                                  color = NeonPinkLight,
                                  fontSize = 12.5.sp,
                                  fontWeight = FontWeight.Bold
                                )
                              }
                              Spacer(modifier = Modifier.height(6.dp))
                              Text(
                                text = uiState.imageProgress?.currentStage ?: if (isFa) "در حال لایه‌چینی..." else "Composing layers...",
                                color = TextSecondary,
                                fontSize = 11.sp
                              )
                            }
                          }
                        }
                      }

                      if (uiState.isStreaming) {
                        item(key = "live_generation", contentType = "live") {
                          LiveGenerationItem(viewModel = viewModel, currentLanguage = lang)
                        }
                      }
                    }
                  }
                }
              }
            }
          }
        }

        AnimatedVisibility(
          visible = showScrollToBottom &&
            uiState.currentScreen == AppScreen.CHAT &&
            uiState.messages.isNotEmpty(),
          modifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(end = 16.dp, bottom = 12.dp),
          enter = fadeIn(tween(150)) + scaleIn(spring(stiffness = Spring.StiffnessMediumLow), initialScale = 0.72f),
          exit = fadeOut(tween(120)) + scaleOut(tween(120), targetScale = 0.72f)
        ) {
          SmallFloatingActionButton(
            onClick = {
              haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              coroutineScope.launch {
                val last = listState.layoutInfo.totalItemsCount - 1
                if (last >= 0) listState.animateScrollToItem(last)
              }
            },
            shape = CircleShape,
            containerColor = SurfaceCardAlt,
            contentColor = NeonPinkLight,
            modifier = Modifier
              .size(48.dp)
              .border(1.dp, BrandAccentBrush, CircleShape)
              .testTag("scroll_to_bottom_button")
          ) {
            Icon(
              Icons.Default.KeyboardArrowDown,
              contentDescription = if (isFa) "رفتن به آخرین پیام" else "Scroll to bottom"
            )
          }
        }
      }
    }
  }

  // Dialogs
  if (uiState.showModelManager) {
    ModelManagerDialog(
      textSlot = uiState.textSlotModel,
      imageSlot = uiState.imageSlotModel,
      onDismiss = { viewModel.toggleModelManager(false) },
      onPickGgufFile = { targetSlot ->
        ggufTargetSlot = targetSlot
        viewModel.toggleModelManager(false)
        ggufPicker.launch(arrayOf("*/*"))
      },
      onSelectTextPreset = { name, arch, quant, size ->
        viewModel.setPresetTextModel(name, arch, quant, size)
        viewModel.toggleModelManager(false)
      },
      onSelectImagePreset = { name, quant, size ->
        viewModel.setPresetImageModel(name, quant, size)
        viewModel.toggleModelManager(false)
      },
      currentLanguage = lang
    )
  }

  if (uiState.showXiaomiTuning) {
    XiaomiTuningDialog(
      telemetry = uiState.telemetry,
      currentMode = uiState.performanceMode,
      onSelectMode = { mode ->
        viewModel.setPerformanceMode(mode)
      },
      onDismiss = { viewModel.toggleXiaomiTuning(false) },
      isBatteryOptimizationIgnored = uiState.isBatteryOptimizationIgnored,
      kvCacheLabel = uiState.kvCacheInfoLabel,
      onOpenBatterySettings = { viewModel.openHyperOsBatterySettings() },
      onOpenAutostartSettings = { viewModel.openHyperOsAutostartSettings() },
      currentLanguage = lang
    )
  }

  uiState.activeZipDetail?.let { zipFile ->
    ZipViewerDialog(
      zipFile = zipFile,
      onDismiss = { viewModel.inspectZipDetail(null) },
      currentLanguage = lang
    )
  }
}

private data class ChatSuggestion(
  val title: String,
  val subtitle: String,
  val prompt: String,
  val icon: ImageVector,
  val accent: Color,
  val targetScreen: AppScreen? = null,
  val opensTuning: Boolean = false
)

/**
 * Isolated streaming composable. Only this subtree observes [MainViewModel.liveStream],
 * so token batches never recompose the app bar, drawer, tabs, composer or history.
 */
@Composable
private fun LiveGenerationItem(
  viewModel: MainViewModel,
  currentLanguage: AppLanguage
) {
  val live by viewModel.liveStream.collectAsStateWithLifecycle()
  val isFa = currentLanguage == AppLanguage.FA

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 14.dp, vertical = 6.dp)
  ) {
    Row(verticalAlignment = Alignment.Top) {
      val haloPulse = rememberInfiniteTransition(label = "streamHalo")
      val haloScale by haloPulse.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
          animation = tween(900, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse
        ),
        label = "streamHaloScale"
      )
      Box(contentAlignment = Alignment.Center) {
        Box(
          modifier = Modifier
            .size(36.dp)
            .graphicsLayer {
              scaleX = haloScale
              scaleY = haloScale
            }
            .clip(CircleShape)
            .background(
              Brush.radialGradient(
                colors = listOf(
                  HyperOsOrange.copy(alpha = 0.25f),
                  NeonPinkPrimary.copy(alpha = 0.2f),
                  Color.Transparent
                )
              )
            )
        )
        Box(
          modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(SurfaceObsidianElevated)
            .border(1.dp, BrandAccentBrush, CircleShape),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            Icons.Default.AutoAwesome,
            contentDescription = null,
            tint = NeonPinkPrimary,
            modifier = Modifier.size(16.dp)
          )
        }
      }

      Spacer(modifier = Modifier.width(10.dp))

      Column(modifier = Modifier.weight(1f)) {
        if (live.tokensPerSecond > 0f) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(bottom = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            StudioPillBadge(
              text = String.format(Locale.US, "%.1f tok/s", live.tokensPerSecond),
              accent = TurboActiveGreen,
              monospace = true
            )
            Text(
              text = if (isFa) "در حال تولید زنده…" else "Streaming live…",
              color = TextTertiary,
              fontSize = 10.5.sp
            )
          }
        }

        if (live.thinking.isNotEmpty()) {
          ThinkingProcessCard(
            thinkingText = live.thinking,
            isStreaming = live.answer.isEmpty(),
            durationMs = live.thinkingDurationMs,
            tokensPerSec = live.tokensPerSecond,
            currentLanguage = currentLanguage,
            modifier = Modifier.padding(bottom = 8.dp)
          )
        }

        if (live.answer.isNotEmpty()) {
          MarkdownContent(
            rawText = live.answer,
            trailingCaret = true,
            currentLanguage = currentLanguage
          )
        } else if (live.thinking.isEmpty()) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(
              modifier = Modifier.size(15.dp),
              color = NeonPinkPrimary,
              strokeWidth = 2.dp
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = if (isFa) "در حال آماده‌سازی مدل و context…" else "Preparing model and context…",
              color = TextSecondary,
              fontSize = 11.5.sp
            )
          }
        }
      }
    }
  }
}

private fun screenIcon(screen: AppScreen): ImageVector = when (screen) {
  AppScreen.CHAT -> Icons.AutoMirrored.Filled.Chat
  AppScreen.MODELS -> Icons.Default.Memory
  AppScreen.FILES -> Icons.Default.Folder
  AppScreen.IMAGE -> Icons.Default.Image
  AppScreen.VOICE -> Icons.Default.Mic
  AppScreen.PERFORMANCE -> Icons.Default.Speed
  AppScreen.SETTINGS -> Icons.Default.Settings
}
