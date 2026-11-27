package com.example.ui.screens.assistant

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.domain.util.AttachmentKind
import com.example.domain.util.Formatters
import com.example.domain.util.MultimodalMediaHelper
import com.example.ui.components.rememberVoiceSpeechController
import kotlinx.coroutines.delay
import java.io.File

private val QuickCoachPrompts = listOf(
    "Which debt should I pay first?",
    "Review my monthly budgets",
    "Log 350 food lunch expense",
    "Draft a polite IOU reminder"
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AssistantScreen(
    chatViewModel: FinFlowChatViewModel,
    liveFinancialSnapshot: String,
    currencySymbol: String = "৳",
    bottomBarClearance: Dp = 0.dp,
    onOpenSettings: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val chatState by chatViewModel.uiState.collectAsStateWithLifecycle()
    var inputText by remember { mutableStateOf("") }
    var showAttachMenu by remember { mutableStateOf(false) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    // In-app MediaRecorder voice clip state
    var isRecordingAudio by remember { mutableStateOf(false) }
    var recordedSeconds by remember { mutableIntStateOf(0) }
    var activeAudioFile by remember { mutableStateOf<File?>(null) }
    var mediaRecorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var audioRecordError by remember { mutableStateOf<String?>(null) }

    val listState = rememberLazyListState()
    val isBusy = chatState.status is ChatStatus.Loading || chatState.status is ChatStatus.Streaming
    val canInteract = chatState.hasApiKey && !isBusy

    val speechController = rememberVoiceSpeechController(
        promptHint = "Speak a question or expense command"
    ) { spoken ->
        inputText = if (inputText.isBlank()) spoken else "$inputText $spoken"
    }

    val galleryPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            chatViewModel.attachImageFromUri(context, uri, fallbackName = "Gallery.webp")
        }
    }

    val cameraCaptureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        pendingCameraUri = null
        if (success && uri != null) {
            chatViewModel.attachImageFromUri(context, uri, fallbackName = "Camera.webp")
        }
    }

    val audioFilePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            chatViewModel.attachDocumentOrAudioUri(context, uri, AttachmentKind.AUDIO)
        }
    }

    val documentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            chatViewModel.attachDocumentOrAudioUri(context, uri, AttachmentKind.DOCUMENT)
        }
    }

    fun startAudioRecordingNow() {
        audioRecordError = null
        val outputFile = MultimodalMediaHelper.createTempAudioFile(context)
        val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }
        runCatching {
            recorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(96_000)
                setAudioSamplingRate(44_100)
                setOutputFile(outputFile.absolutePath)
                prepare()
                start()
            }
            mediaRecorder = recorder
            activeAudioFile = outputFile
            recordedSeconds = 0
            isRecordingAudio = true
        }.onFailure { err ->
            runCatching { recorder.release() }
            mediaRecorder = null
            activeAudioFile = null
            isRecordingAudio = false
            audioRecordError = err.localizedMessage ?: "Unable to start microphone recording."
        }
    }

    fun stopAudioRecordingAndFinish(save: Boolean, sendImmediately: Boolean = false) {
        val recorder = mediaRecorder
        val file = activeAudioFile
        val duration = recordedSeconds
        mediaRecorder = null
        activeAudioFile = null
        isRecordingAudio = false
        if (recorder != null) {
            runCatching { recorder.stop() }
            runCatching { recorder.release() }
        }
        if (save && file != null && file.exists() && file.length() > 0L) {
            if (sendImmediately) {
                chatViewModel.sendVoiceClip(
                    audioFile = file,
                    durationSeconds = duration,
                    liveFinancialSnapshot = liveFinancialSnapshot,
                    currencySymbol = currencySymbol
                )
            } else {
                chatViewModel.attachAudioFile(file)
            }
        } else {
            file?.delete()
        }
    }

    val audioRecordPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startAudioRecordingNow()
        } else {
            audioRecordError = "Microphone permission is required to record audio clips."
        }
    }

    LaunchedEffect(isRecordingAudio) {
        while (isRecordingAudio) {
            delay(1_000L)
            recordedSeconds++
            if (recordedSeconds >= 120) {
                stopAudioRecordingAndFinish(save = true, sendImmediately = true)
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            mediaRecorder?.let { rec ->
                runCatching { rec.stop() }
                runCatching { rec.release() }
            }
            mediaRecorder = null
        }
    }

    LaunchedEffect(chatState.messages.size, chatState.messages.lastOrNull()?.text?.length) {
        if (chatState.messages.isNotEmpty()) {
            listState.animateScrollToItem(chatState.messages.lastIndex)
        }
    }

    fun submitCurrentPrompt() {
        val trimmed = inputText.trim()
        if ((trimmed.isNotEmpty() || chatState.pendingAttachments.isNotEmpty()) && canInteract) {
            inputText = ""
            chatViewModel.sendMessage(
                userText = trimmed,
                liveFinancialSnapshot = liveFinancialSnapshot,
                currencySymbol = currencySymbol
            )
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .testTag("assistant_chat_screen"),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(top = 12.dp, bottom = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = "FinFlow Coach badge",
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.coach_title),
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (chatState.hasApiKey) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = MaterialTheme.colorScheme.tertiaryContainer
                                        ) {
                                            Text(
                                                text = chatState.selectedModelLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier
                                                    .widthIn(max = 150.dp)
                                                    .padding(horizontal = 7.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = if (chatState.hasApiKey) {
                                        stringResource(R.string.coach_subtitle_active)
                                    } else {
                                        stringResource(R.string.coach_subtitle_missing_key)
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        IconButton(
                            onClick = { chatViewModel.resetConversation() },
                            enabled = !isBusy,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("reset_chat_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Start new conversation"
                            )
                        }
                    }

                    if (!chatState.hasApiKey) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("coach_missing_key_banner")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Key,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    Text(
                                        text = stringResource(R.string.coach_missing_key_title),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                                Text(
                                    text = stringResource(R.string.coach_missing_key_desc),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Button(
                                    onClick = onOpenSettings,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("coach_configure_key_button")
                                ) {
                                    Text(stringResource(R.string.coach_configure_key_cta))
                                }
                            }
                        }
                    }
                }
            },
            bottomBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 16.dp)
                        .padding(bottom = bottomBarClearance + 6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Voice / audio error banner
                    val micErr = speechController.errorMessage ?: audioRecordError
                    if (micErr != null) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = micErr,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = {
                                        speechController.clearError()
                                        audioRecordError = null
                                    },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Dismiss microphone error",
                                        tint = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                }
                            }
                        }
                    }

                    // API Error Banner
                    val errStatus = chatState.status as? ChatStatus.Error
                    if (errStatus != null) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("chat_error_banner")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = errStatus.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { chatViewModel.clearError() },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Dismiss assistant error",
                                        tint = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Active Voice Clip Recording Strip
                    if (isRecordingAudio) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("audio_recording_banner")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.GraphicEq,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                    Text(
                                        text = "Listening (${recordedSeconds}s · English / বাংলা)…",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                                ) {
                                    OutlinedButton(
                                        onClick = { stopAudioRecordingAndFinish(save = false) }
                                    ) {
                                        Text(stringResource(R.string.coach_cancel_action_cta))
                                    }
                                    OutlinedButton(
                                        onClick = { stopAudioRecordingAndFinish(save = true, sendImmediately = false) },
                                        modifier = Modifier.testTag("stop_attach_audio_button")
                                    ) {
                                        Text("Attach")
                                    }
                                    Button(
                                        onClick = { stopAudioRecordingAndFinish(save = true, sendImmediately = true) },
                                        modifier = Modifier.testTag("stop_send_audio_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Stop,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Send")
                                    }
                                }
                            }
                        }
                    }

                    // Pending Attachment Chips Strip
                    if (chatState.pendingAttachments.isNotEmpty()) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("pending_attachments_strip")
                        ) {
                            items(chatState.pendingAttachments, key = { it.id }) { att ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.tertiaryContainer
                                ) {
                                    Row(
                                        modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = when (att.kind) {
                                                AttachmentKind.IMAGE -> Icons.Rounded.Image
                                                AttachmentKind.AUDIO -> Icons.Rounded.AudioFile
                                                AttachmentKind.DOCUMENT -> Icons.Rounded.Description
                                            },
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "${att.displayName} (${MultimodalMediaHelper.formatByteSize(att.rawByteSize)})",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.widthIn(max = 170.dp)
                                        )
                                        IconButton(
                                            onClick = { chatViewModel.removePendingAttachment(att.id) },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Remove attachment",
                                                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Gemini-Style Multimodal Input Bar
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        tonalElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box {
                                FilledTonalIconButton(
                                    onClick = { showAttachMenu = true },
                                    enabled = canInteract && !isRecordingAudio,
                                    shape = CircleShape,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("chat_attach_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = "Attach image, audio, or document"
                                    )
                                }

                                DropdownMenu(
                                    expanded = showAttachMenu,
                                    onDismissRequest = { showAttachMenu = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.coach_attach_camera)) },
                                        leadingIcon = { Icon(Icons.Rounded.PhotoCamera, contentDescription = null) },
                                        onClick = {
                                            showAttachMenu = false
                                            val uri = MultimodalMediaHelper.createTempCameraCaptureUri(context)
                                            pendingCameraUri = uri
                                            cameraCaptureLauncher.launch(uri)
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.coach_attach_gallery)) },
                                        leadingIcon = { Icon(Icons.Rounded.Image, contentDescription = null) },
                                        onClick = {
                                            showAttachMenu = false
                                            galleryPickerLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.coach_attach_audio_record)) },
                                        leadingIcon = { Icon(Icons.Rounded.GraphicEq, contentDescription = null) },
                                        onClick = {
                                            showAttachMenu = false
                                            val hasMic = ContextCompat.checkSelfPermission(
                                                context,
                                                Manifest.permission.RECORD_AUDIO
                                            ) == PackageManager.PERMISSION_GRANTED
                                            if (hasMic) {
                                                startAudioRecordingNow()
                                            } else {
                                                audioRecordPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                            }
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.coach_attach_audio_file)) },
                                        leadingIcon = { Icon(Icons.Rounded.AudioFile, contentDescription = null) },
                                        onClick = {
                                            showAttachMenu = false
                                            audioFilePickerLauncher.launch(arrayOf("audio/*"))
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.coach_attach_document)) },
                                        leadingIcon = { Icon(Icons.Rounded.Description, contentDescription = null) },
                                        onClick = {
                                            showAttachMenu = false
                                            documentPickerLauncher.launch(
                                                arrayOf(
                                                    "application/pdf",
                                                    "text/csv",
                                                    "text/comma-separated-values",
                                                    "text/plain"
                                                )
                                            )
                                        }
                                    )
                                }
                            }

                            val isMicBusyOrActive = isRecordingAudio || speechController.isListening
                            FilledTonalIconButton(
                                onClick = {
                                    if (chatState.hasApiKey) {
                                        if (isRecordingAudio) {
                                            stopAudioRecordingAndFinish(save = true, sendImmediately = true)
                                        } else {
                                            val hasMic = ContextCompat.checkSelfPermission(
                                                context,
                                                Manifest.permission.RECORD_AUDIO
                                            ) == PackageManager.PERMISSION_GRANTED
                                            if (hasMic) {
                                                startAudioRecordingNow()
                                            } else {
                                                audioRecordPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                            }
                                        }
                                    } else {
                                        speechController.startListening()
                                    }
                                },
                                enabled = canInteract || isRecordingAudio,
                                shape = CircleShape,
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = if (isMicBusyOrActive) {
                                        MaterialTheme.colorScheme.errorContainer
                                    } else {
                                        MaterialTheme.colorScheme.secondaryContainer
                                    },
                                    contentColor = if (isMicBusyOrActive) {
                                        MaterialTheme.colorScheme.onErrorContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSecondaryContainer
                                    }
                                ),
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("chat_voice_button")
                            ) {
                                Icon(
                                    imageVector = if (isMicBusyOrActive) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                    contentDescription = if (isMicBusyOrActive) "Stop and send voice message" else "Speak to FinFlow Coach"
                                )
                            }

                            OutlinedTextField(
                                value = inputText,
                                onValueChange = { if (it.length <= 1000) inputText = it },
                                enabled = chatState.hasApiKey && !isRecordingAudio,
                                placeholder = {
                                    Text(
                                        text = when {
                                            !chatState.hasApiKey -> "Configure Gemini key in Settings..."
                                            isRecordingAudio -> "Recording voice (${recordedSeconds}s)…"
                                            speechController.isListening -> stringResource(R.string.coach_input_listening)
                                            else -> stringResource(R.string.coach_input_placeholder)
                                        },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                },
                                maxLines = 4,
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                                ),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                keyboardActions = KeyboardActions(onSend = { submitCurrentPrompt() }),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("chat_input_field")
                            )

                            FilledIconButton(
                                onClick = { submitCurrentPrompt() },
                                enabled = (inputText.isNotBlank() || chatState.pendingAttachments.isNotEmpty()) && canInteract,
                                shape = CircleShape,
                                colors = IconButtonDefaults.filledIconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                    disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("chat_send_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Send,
                                    contentDescription = "Send message to FinFlow Coach",
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
                    .padding(horizontal = 16.dp)
            ) {
                // Quick Prompt Suggestion Chips
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(QuickCoachPrompts) { prompt ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (canInteract) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(enabled = canInteract) {
                                    chatViewModel.sendMessage(
                                        userText = prompt,
                                        liveFinancialSnapshot = liveFinancialSnapshot,
                                        currencySymbol = currencySymbol
                                    )
                                }
                                .testTag("coach_chip_${prompt.hashCode()}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = prompt,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Medium,
                                    color = if (canInteract) {
                                        MaterialTheme.colorScheme.onSecondaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Scrollable Multi-Turn Thread (resizes cleanly above IME)
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .testTag("chat_message_list"),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(chatState.messages, key = { it.id }) { msg ->
                        ChatMessageBubble(
                            message = msg,
                            isBusy = isBusy,
                            onConfirmTool = {
                                chatViewModel.confirmPendingToolAction(msg.id, currencySymbol)
                            },
                            onCancelTool = {
                                chatViewModel.cancelPendingToolAction(msg.id, currencySymbol)
                            },
                            onReopenStatementSheet = {
                                chatViewModel.reopenStatementImportSheet()
                            },
                            hasStatementDrafts = chatState.statementImportEntries.isNotEmpty(),
                            modifier = Modifier.animateItem(
                                fadeInSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                                placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec()
                            )
                        )
                    }

                    if (chatState.status is ChatStatus.Loading) {
                        item(key = "chat_loading_indicator") {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .padding(start = 6.dp, top = 4.dp)
                                    .semantics {
                                        contentDescription = "FinFlow Coach is analyzing your finances"
                                    }
                            ) {
                                LoadingIndicator(modifier = Modifier.size(32.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Analyzing your finances...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (chatState.isStatementSheetOpen && chatState.statementImportEntries.isNotEmpty()) {
        StatementImportReviewBottomSheet(
            entries = chatState.statementImportEntries,
            currencySymbol = currencySymbol,
            onToggleEntry = chatViewModel::toggleStatementEntrySelection,
            onImportSelected = chatViewModel::commitSelectedStatementEntries,
            onDismiss = chatViewModel::dismissStatementImportSheet
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChatMessageBubble(
    message: ChatMessage,
    isBusy: Boolean,
    onConfirmTool: () -> Unit,
    onCancelTool: () -> Unit,
    onReopenStatementSheet: () -> Unit,
    hasStatementDrafts: Boolean,
    modifier: Modifier = Modifier
) {
    if (message.text.isBlank() && message.isStreaming && message.pendingConfirmation == null) return

    val alignment = if (message.isUser) Alignment.CenterEnd else Alignment.CenterStart
    val containerColor = if (message.isUser) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val contentColor = if (message.isUser) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val bubbleShape = if (message.isUser) {
        RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 6.dp)
    } else {
        RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 6.dp, bottomEnd = 20.dp)
    }

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = alignment
    ) {
        Column(
            horizontalAlignment = if (message.isUser) Alignment.End else Alignment.Start,
            modifier = Modifier.widthIn(max = 540.dp)
        ) {
            if (message.attachments.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(bottom = 6.dp)
                ) {
                    message.attachments.forEach { att ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = when (att.kind) {
                                        AttachmentKind.IMAGE -> Icons.Rounded.Image
                                        AttachmentKind.AUDIO -> Icons.Rounded.AudioFile
                                        AttachmentKind.DOCUMENT -> Icons.Rounded.Description
                                    },
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "${att.displayName} · ${att.sizeLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            if (message.text.isNotBlank()) {
                Surface(
                    shape = bubbleShape,
                    color = containerColor,
                    tonalElevation = if (message.isUser) 2.dp else 1.dp,
                    modifier = Modifier.semantics {
                        contentDescription = if (message.isUser) {
                            "You said: ${message.text}"
                        } else {
                            "FinFlow Coach replied: ${message.text}"
                        }
                    }
                ) {
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyLarge,
                        color = contentColor,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }
            }

            // Confirmation-gated pending tool action card
            message.pendingConfirmation?.let { pending ->
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                    tonalElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tool_confirmation_card_${message.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.coach_confirm_action_title),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        pending.summaries.forEach { summary ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = summary.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (summary.detail.isNotBlank()) {
                                        Text(
                                            text = summary.detail,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        when (pending.status) {
                            ToolConfirmationStatus.PENDING -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = onCancelTool,
                                        enabled = !isBusy,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("cancel_tool_action_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Cancel,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(stringResource(R.string.coach_cancel_action_cta))
                                    }
                                    Button(
                                        onClick = onConfirmTool,
                                        enabled = !isBusy,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .weight(1.2f)
                                            .heightIn(min = 48.dp)
                                            .testTag("confirm_tool_action_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = stringResource(R.string.coach_confirm_action_cta),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            ToolConfirmationStatus.CONFIRMED -> {
                                Text(
                                    text = stringResource(R.string.coach_action_confirmed),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            ToolConfirmationStatus.CANCELLED -> {
                                Text(
                                    text = stringResource(R.string.coach_action_cancelled),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            if (message.executedActions.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    message.executedActions.forEach { badge ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            modifier = Modifier.then(
                                if (hasStatementDrafts && badge.contains("statement", ignoreCase = true)) {
                                    Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable(onClick = onReopenStatementSheet)
                                } else {
                                    Modifier
                                }
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = badge,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StatementImportReviewBottomSheet(
    entries: List<StatementImportEntry>,
    currencySymbol: String,
    onToggleEntry: (String) -> Unit,
    onImportSelected: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val selectedCount = entries.count { it.selected }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 20.dp)
                .testTag("statement_import_sheet"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.statement_import_title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = stringResource(R.string.statement_import_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(entries, key = { it.id }) { entry ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onToggleEntry(entry.id) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = entry.selected,
                                onCheckedChange = { onToggleEntry(entry.id) }
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${entry.categoryName} · ${entry.type.label}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (entry.note.isNotBlank()) {
                                    Text(
                                        text = entry.note,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Text(
                                text = Formatters.formatMoney(entry.amount, currencySymbol),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp)
                ) {
                    Text(stringResource(R.string.coach_cancel_action_cta))
                }
                Button(
                    onClick = onImportSelected,
                    enabled = selectedCount > 0,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .weight(1.4f)
                        .heightIn(min = 50.dp)
                        .testTag("commit_statement_import_button")
                ) {
                    Text(
                        text = stringResource(R.string.statement_import_cta, selectedCount),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
