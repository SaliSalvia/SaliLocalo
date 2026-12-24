package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.core.localization.AppLanguage
import com.example.core.localization.AppStrings
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioPageFrame
import com.example.ui.components.StudioPillBadge
import com.example.ui.components.StudioSectionHeader
import com.example.ui.theme.BackgroundPitchBlack
import com.example.ui.theme.NeonPinkLight
import com.example.ui.theme.NeonPinkPrimary
import com.example.ui.theme.PerformanceBeastRed
import com.example.ui.theme.SaliMonoFontFamily
import com.example.ui.theme.SurfaceCardBorder
import com.example.ui.theme.SurfaceObsidianElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.theme.TurboActiveGreen
import com.example.viewmodel.MainViewModel
import java.util.Locale

@Composable
fun VoiceHubScreen(
  viewModel: MainViewModel,
  modifier: Modifier = Modifier
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val lang = uiState.appLanguage
  val context = LocalContext.current
  val clipboardManager = LocalClipboardManager.current

  var ttsInputText by remember(lang) {
    mutableStateOf(AppStrings.testTtsSample(lang))
  }

  val whisperModelPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument()
  ) { uri: Uri? ->
    uri?.let { viewModel.loadWhisperModelFromUri(it, "whisper-model.gguf") }
  }

  val audioPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument()
  ) { uri: Uri? ->
    uri?.let { viewModel.transcribeAudioUri(it, "audio") }
  }

  val micPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission()
  ) { granted ->
    if (granted) viewModel.startMicRecording()
  }

  StudioPageFrame(modifier = modifier) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
      StudioSectionHeader(
        icon = Icons.Default.Mic,
        title = AppStrings.voiceTitle(lang),
        subtitle = AppStrings.voiceSubtitle(lang),
        accent = TurboActiveGreen,
        trailing = {
          StudioPillBadge(
            text = AppStrings.offlineIndicatorBadge(lang),
            accent = TurboActiveGreen,
            showDot = true
          )
        }
      )

      Spacer(modifier = Modifier.height(14.dp))

      // Section 1: Text to Speech (TTS)
      StudioCard(borderColor = NeonPinkPrimary.copy(alpha = 0.4f)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, tint = NeonPinkPrimary, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = AppStrings.testTtsBtn(lang), color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
          }

          StudioPillBadge(text = "System TTS", accent = NeonPinkLight, monospace = true)
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
          value = ttsInputText,
          onValueChange = { ttsInputText = it },
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 104.dp)
            .testTag("tts_input_text"),
          shape = RoundedCornerShape(12.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = BackgroundPitchBlack,
            unfocusedContainerColor = BackgroundPitchBlack,
            focusedBorderColor = NeonPinkPrimary,
            unfocusedBorderColor = SurfaceCardBorder,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary
          )
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          Button(
            onClick = { viewModel.speakMessageText(ttsInputText) },
            colors = ButtonDefaults.buttonColors(containerColor = NeonPinkPrimary),
            shape = RoundedCornerShape(11.dp),
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .testTag("play_tts_button")
          ) {
            Icon(Icons.Default.PlayArrow, contentDescription = null, tint = BackgroundPitchBlack)
            Spacer(modifier = Modifier.width(6.dp))
            Text(AppStrings.readAloud(lang), color = BackgroundPitchBlack, fontSize = 13.sp, fontWeight = FontWeight.Bold)
          }

          Button(
            onClick = { viewModel.stopAudioPlayback() },
            colors = ButtonDefaults.buttonColors(containerColor = PerformanceBeastRed),
            shape = RoundedCornerShape(11.dp),
            modifier = Modifier.heightIn(min = 48.dp)
          ) {
            Icon(Icons.Default.Stop, contentDescription = null, tint = BackgroundPitchBlack)
            Spacer(modifier = Modifier.width(4.dp))
            Text(AppStrings.stop(lang), color = BackgroundPitchBlack, fontSize = 13.sp, fontWeight = FontWeight.Bold)
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
          text = "${AppStrings.ttsSpeedTitle(lang)}: ${String.format(Locale.US, "%.1f", uiState.ttsSpeed)}×",
          color = TextSecondary,
          fontSize = 11.5.sp,
          fontFamily = SaliMonoFontFamily
        )
        Slider(
          value = uiState.ttsSpeed,
          onValueChange = { viewModel.setTtsSpeed(it) },
          valueRange = 0.6f..1.4f,
          steps = 7,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("tts_speed_slider"),
          colors = SliderDefaults.colors(
            thumbColor = NeonPinkPrimary,
            activeTrackColor = NeonPinkPrimary,
            inactiveTrackColor = SurfaceCardBorder
          )
        )
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Section 2: Whisper STT
      StudioCard {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Mic, contentDescription = null, tint = TurboActiveGreen, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = AppStrings.voiceWhisperModelTitle(lang), color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
          }

          StudioPillBadge(
            text = uiState.asrModelLabel ?: if (lang == AppLanguage.FA) "بدون مدل" else "Unloaded",
            accent = if (uiState.asrModelLabel != null) TurboActiveGreen else TextTertiary,
            showDot = uiState.asrModelLabel != null
          )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
          text = if (lang == AppLanguage.FA) {
            "یک مدل Whisper با فرمت GGUF (مانند whisper-base یا whisper-small) انتخاب کنید تا رونویسی میکروفون و فایل صوتی فعال شود."
          } else {
            "Load a Whisper GGUF model (e.g. whisper-base or small) to transcribe audio files or live mic recordings."
          },
          color = TextSecondary,
          fontSize = 11.5.sp,
          lineHeight = 17.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
          onClick = { whisperModelPicker.launch(arrayOf("*/*")) },
          border = BorderStroke(1.dp, NeonPinkPrimary.copy(alpha = 0.55f)),
          shape = RoundedCornerShape(11.dp),
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("load_whisper_model_button")
        ) {
          Icon(Icons.Default.UploadFile, contentDescription = null, tint = NeonPinkLight)
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = if (uiState.asrModelLabel == null) AppStrings.importWhisperBtn(lang) else if (lang == AppLanguage.FA) "تغییر مدل Whisper" else "Replace Whisper Model",
            color = TextPrimary,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold
          )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
          onClick = { audioPicker.launch(arrayOf("audio/*")) },
          enabled = uiState.asrModelLabel != null && !uiState.isTranscribing,
          colors = ButtonDefaults.buttonColors(containerColor = SurfaceObsidianElevated),
          border = BorderStroke(1.dp, SurfaceCardBorder),
          shape = RoundedCornerShape(11.dp),
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("transcribe_audio_button")
        ) {
          Icon(Icons.Default.UploadFile, contentDescription = null, tint = NeonPinkLight)
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = if (uiState.isTranscribing) {
              if (lang == AppLanguage.FA) "در حال رونویسی…" else "Transcribing…"
            } else {
              AppStrings.transcribeFileBtn(lang)
            },
            color = TextPrimary,
            fontSize = 12.5.sp
          )
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (uiState.isRecordingMic) {
          Button(
            onClick = { viewModel.stopMicRecordingAndTranscribe() },
            colors = ButtonDefaults.buttonColors(containerColor = PerformanceBeastRed),
            shape = RoundedCornerShape(11.dp),
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 48.dp)
              .testTag("stop_mic_recording_button")
          ) {
            Icon(Icons.Default.Stop, contentDescription = null, tint = BackgroundPitchBlack)
            Spacer(modifier = Modifier.width(6.dp))
            Text(AppStrings.stopRecordingBtn(lang), color = BackgroundPitchBlack, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
          }
        } else {
          Button(
            onClick = {
              if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
              ) {
                viewModel.startMicRecording()
              } else {
                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
              }
            },
            enabled = uiState.asrModelLabel != null && !uiState.isTranscribing,
            colors = ButtonDefaults.buttonColors(containerColor = SurfaceObsidianElevated),
            border = BorderStroke(1.dp, SurfaceCardBorder),
            shape = RoundedCornerShape(11.dp),
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 48.dp)
              .testTag("start_mic_recording_button")
          ) {
            Icon(Icons.Default.Mic, contentDescription = null, tint = PerformanceBeastRed)
            Spacer(modifier = Modifier.width(8.dp))
            Text(AppStrings.startRecordingBtn(lang), color = TextPrimary, fontSize = 12.5.sp)
          }
        }

        if (uiState.isTranscribing) {
          Spacer(modifier = Modifier.height(8.dp))
          Button(
            onClick = { viewModel.cancelTranscription() },
            colors = ButtonDefaults.buttonColors(containerColor = PerformanceBeastRed),
            shape = RoundedCornerShape(11.dp),
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 48.dp)
              .testTag("cancel_transcription_button")
          ) {
            Icon(Icons.Default.Stop, contentDescription = null, tint = BackgroundPitchBlack)
            Spacer(modifier = Modifier.width(6.dp))
            Text(AppStrings.stop(lang), color = BackgroundPitchBlack, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
          }
        }

        val transcript = uiState.lastTranscription
        if (transcript != null) {
          Spacer(modifier = Modifier.height(14.dp))
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(BackgroundPitchBlack)
              .border(1.dp, NeonPinkPrimary.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
              .padding(12.dp)
              .testTag("transcription_result")
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = AppStrings.transcriptTitle(lang),
                color = NeonPinkLight,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
              )
              Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                  onClick = {
                    clipboardManager.setText(AnnotatedString(transcript))
                    Toast.makeText(context, AppStrings.copiedText(lang), Toast.LENGTH_SHORT).show()
                  },
                  modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                  Icon(Icons.Default.ContentCopy, contentDescription = AppStrings.copyText(lang), tint = TextSecondary, modifier = Modifier.size(16.dp))
                }
                IconButton(
                  onClick = { viewModel.dismissTranscription() },
                  modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                  Icon(Icons.Default.Close, contentDescription = AppStrings.closeDialogDesc(lang), tint = TextTertiary, modifier = Modifier.size(16.dp))
                }
              }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = transcript,
              color = TextPrimary,
              fontSize = 12.5.sp,
              lineHeight = 19.sp
            )

            Spacer(modifier = Modifier.height(10.dp))
            Button(
              onClick = { viewModel.sendTranscriptionToChat(transcript) },
              colors = ButtonDefaults.buttonColors(containerColor = NeonPinkPrimary),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("send_transcript_to_chat_button")
            ) {
              Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = BackgroundPitchBlack, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(AppStrings.sendToChatBtn(lang), color = BackgroundPitchBlack, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
            }
          }
        }
      }
      Spacer(modifier = Modifier.height(20.dp))
    }
  }
}
