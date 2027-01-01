package com.rootlocalghost.finflow.ui.screens.assistant

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Tune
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
import com.rootlocalghost.finflow.R
import com.rootlocalghost.finflow.domain.util.AttachmentKind
import com.rootlocalghost.finflow.domain.util.Formatters
import com.rootlocalghost.finflow.domain.util.MultimodalMediaHelper
import com.rootlocalghost.finflow.ui.components.rememberVoiceSpeechController
import kotlinx.coroutines.delay
import java.io.File

import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import com.rootlocalghost.finflow.ui.components.ExpressiveAnimatedCardSurface
import com.rootlocalghost.finflow.ui.components.ExpressiveBentoCard
import com.rootlocalghost.finflow.ui.components.ExpressiveButton
import com.rootlocalghost.finflow.ui.components.ExpressiveConnectedButtonGroup
import com.rootlocalghost.finflow.ui.components.ExpressiveDropdownMenu
import com.rootlocalghost.finflow.ui.components.ExpressiveDropdownMenuItem
import com.rootlocalghost.finflow.ui.components.ExpressiveMarkdownText
import com.rootlocalghost.finflow.ui.components.ExpressiveOutlinedButton
import com.rootlocalghost.finflow.ui.theme.ExpressiveBadgeBurst
import com.rootlocalghost.finflow.ui.theme.ExpressiveBadgeClover
import com.rootlocalghost.finflow.ui.theme.ExpressiveBadgeFlower
import com.rootlocalghost.finflow.ui.theme.ExpressiveBadgeHexScallop
import com.rootlocalghost.finflow.ui.theme.ExpressiveBadgeScallop
import com.rootlocalghost.finflow.ui.theme.FinFlowEmphasizedType

private data class PromptCategory(
    val label: String,
    val prompts: List<String>
)

private val ChatPromptCategories = listOf(
    PromptCategory("Visuals", listOf(
        "Show a flowchart of how to split my monthly income",
        "Estimate my real monthly income (exclude debt repayments)",
        "Compare my last 2 months in a table"
    )),
    PromptCategory("Log", listOf(
        "Log 350 food lunch expense",
        "Add 5000 salary income",
        "Record 1200 paid to Rahim"
    )),
    PromptCategory("Budgets", listOf(
        "Review my monthly budgets",
        "Set Food budget to 8000",
        "Where am I overspending?"
    )),
    PromptCategory("Debts", listOf(
        "Which debt should I pay first?",
        "Show overdue receivables",
        "Draft a polite IOU reminder"
    )),
    PromptCategory("Settings", listOf(
        "Switch to AMOLED dark mode",
        "Enable Smooth Motion display",
        "Set daily reminder at 9 PM"
    ))
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AssistantScreen(
    chatViewModel: FinFlowChatViewModel,
    liveFinancialSnapshot: String,
    currencySymbol: String = "৳",
    bottomBarClearance: Dp = 0.dp,
    onOpenSettings: () -> Unit = {},
    onOpenAiProfileMemory: () -> Unit = {},
    onCloseOverlay: (() -> Unit)? = null,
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
        if (chatState.voiceAutoSend && canInteract && spoken.isNotBlank()) {
            chatViewModel.sendMessage(
                userText = spoken,
                liveFinancialSnapshot = liveFinancialSnapshot,
                currencySymbol = currencySymbol
            )
        } else {
            inputText = if (inputText.isBlank()) spoken else "$inputText $spoken"
        }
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

    val chatBackdropColors = listOf(
        MaterialTheme.colorScheme.surfaceContainerLowest,
        androidx.compose.ui.graphics.lerp(
            MaterialTheme.colorScheme.surface,
            MaterialTheme.colorScheme.primaryContainer,
            0.08f
        ),
        MaterialTheme.colorScheme.surfaceContainerLowest
    )
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(androidx.compose.ui.graphics.Brush.verticalGradient(chatBackdropColors)),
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
                        .padding(horizontal = 14.dp)
                        .padding(top = 10.dp, bottom = 6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        tonalElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = ExpressiveBadgeScallop,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = "FinFlow AI",
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "FinFlow Coach",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        if (chatState.aiAutoExecuteTools) {
                                            Surface(
                                                shape = CircleShape,
                                                color = MaterialTheme.colorScheme.tertiaryContainer
                                            ) {
                                                Text(
                                                    text = "Auto-Run",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = if (chatState.hasApiKey) {
                                            chatState.selectedModelLabel
                                        } else {
                                            "Add Gemini API key in Settings"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                FilledTonalIconButton(
                                    onClick = onOpenAiProfileMemory,
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Psychology,
                                        contentDescription = "AI Profile & Memory",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                FilledTonalIconButton(
                                    onClick = onOpenSettings,
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Tune,
                                        contentDescription = "AI Settings",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                FilledTonalIconButton(
                                    onClick = { chatViewModel.resetConversation() },
                                    enabled = !isBusy,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .testTag("reset_chat_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = "New conversation",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                if (onCloseOverlay != null) {
                                    FilledTonalIconButton(
                                        onClick = onCloseOverlay,
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Close chat",
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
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

                    // Floating Expressive Pill Composer Bar (+, Text, Voice, Send all inside)
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        tonalElevation = 4.dp,
                        shadowElevation = 6.dp,
                        border = BorderStroke(
                            width = 1.2.dp,
                            brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                                    MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)
                                )
                            )
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box {
                                FilledTonalIconButton(
                                    onClick = { showAttachMenu = true },
                                    enabled = canInteract && !isRecordingAudio,
                                    shape = CircleShape,
                                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                        contentColor = MaterialTheme.colorScheme.onSurface
                                    ),
                                    modifier = Modifier
                                        .size(40.dp)
                                        .testTag("chat_attach_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = "Attach image, audio, or document",
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                ExpressiveDropdownMenu(
                                    expanded = showAttachMenu,
                                    onDismissRequest = { showAttachMenu = false }
                                ) {
                                    ExpressiveDropdownMenuItem(
                                        text = stringResource(R.string.coach_attach_camera),
                                        leadingIcon = Icons.Rounded.PhotoCamera,
                                        badgeShape = ExpressiveBadgeScallop,
                                        onClick = {
                                            showAttachMenu = false
                                            val uri = MultimodalMediaHelper.createTempCameraCaptureUri(context)
                                            pendingCameraUri = uri
                                            cameraCaptureLauncher.launch(uri)
                                        }
                                    )
                                    ExpressiveDropdownMenuItem(
                                        text = stringResource(R.string.coach_attach_gallery),
                                        leadingIcon = Icons.Rounded.Image,
                                        badgeShape = ExpressiveBadgeClover,
                                        onClick = {
                                            showAttachMenu = false
                                            galleryPickerLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        }
                                    )
                                    ExpressiveDropdownMenuItem(
                                        text = stringResource(R.string.coach_attach_audio_record),
                                        leadingIcon = Icons.Rounded.GraphicEq,
                                        badgeShape = ExpressiveBadgeBurst,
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
                                    ExpressiveDropdownMenuItem(
                                        text = stringResource(R.string.coach_attach_audio_file),
                                        leadingIcon = Icons.Rounded.AudioFile,
                                        badgeShape = ExpressiveBadgeFlower,
                                        onClick = {
                                            showAttachMenu = false
                                            audioFilePickerLauncher.launch(arrayOf("audio/*"))
                                        }
                                    )
                                    ExpressiveDropdownMenuItem(
                                        text = stringResource(R.string.coach_attach_document),
                                        leadingIcon = Icons.Rounded.Description,
                                        badgeShape = ExpressiveBadgeHexScallop,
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

                            TextField(
                                value = inputText,
                                onValueChange = { if (it.length <= 1000) inputText = it },
                                enabled = chatState.hasApiKey && !isRecordingAudio,
                                placeholder = {
                                    Text(
                                        text = when {
                                            !chatState.hasApiKey -> "Configure Gemini key..."
                                            isRecordingAudio -> "Listening (${recordedSeconds}s)…"
                                            else -> "Ask FinFlow Coach..."
                                        },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                },
                                maxLines = 4,
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    disabledContainerColor = Color.Transparent,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent,
                                    disabledIndicatorColor = Color.Transparent
                                ),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                keyboardActions = KeyboardActions(onSend = { submitCurrentPrompt() }),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("chat_input_field")
                            )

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
                                shape = if (isMicBusyOrActive) CircleShape else ExpressiveBadgeScallop,
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = if (isMicBusyOrActive) {
                                        MaterialTheme.colorScheme.errorContainer
                                    } else {
                                        MaterialTheme.colorScheme.tertiaryContainer
                                    },
                                    contentColor = if (isMicBusyOrActive) {
                                        MaterialTheme.colorScheme.onErrorContainer
                                    } else {
                                        MaterialTheme.colorScheme.onTertiaryContainer
                                    }
                                ),
                                modifier = Modifier
                                    .size(40.dp)
                                    .testTag("chat_voice_button")
                            ) {
                                Icon(
                                    imageVector = if (isMicBusyOrActive) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                    contentDescription = if (isMicBusyOrActive) "Stop and send voice to Gemini" else "Speak to Gemini in any language",
                                    modifier = Modifier.size(20.dp)
                                )
                            }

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
                                    .size(40.dp)
                                    .testTag("chat_send_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ArrowUpward,
                                    contentDescription = "Send",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            val isInitialEmptyState = chatState.messages.size <= 1 && chatState.status is ChatStatus.Idle
            var selectedPromptCatIdx by remember { mutableIntStateOf(0) }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
                    .padding(horizontal = 16.dp)
            ) {
                if (isInitialEmptyState) {
                    val infinite = rememberInfiniteTransition(label = "coach_emblem_anim")
                    val emblemRot by infinite.animateFloat(
                        initialValue = 0f,
                        targetValue = 360f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(durationMillis = 24000, easing = LinearEasing),
                            repeatMode = RepeatMode.Restart
                        ),
                        label = "coach_emblem_rot"
                    )
                    val emblemBreathe by infinite.animateFloat(
                        initialValue = 0.94f,
                        targetValue = 1.07f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(durationMillis = 3200),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "coach_emblem_breathe"
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        // Sculptural Centered M3 Expressive Emblem & Editorial Headline
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.size(96.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(96.dp)
                                        .graphicsLayer {
                                            rotationZ = emblemRot
                                            scaleX = emblemBreathe
                                            scaleY = emblemBreathe
                                        }
                                        .clip(ExpressiveBadgeBurst)
                                        .background(MaterialTheme.colorScheme.primaryContainer)
                                )
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(62.dp)
                                        .graphicsLayer {
                                            rotationZ = -emblemRot * 0.5f
                                        }
                                        .clip(ExpressiveBadgeScallop)
                                        .background(MaterialTheme.colorScheme.primary)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }

                            Text(
                                text = "How can I help?",
                                style = FinFlowEmphasizedType.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                        }

                        // 2x2 Expressive Bento Grid of Quick Actions with Animated Shape Backgrounds
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                ExpressiveBentoCard(
                                    title = "Quick Log",
                                    subtitle = "Expense or income",
                                    icon = Icons.Rounded.AccountBalanceWallet,
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    badgeShape = ExpressiveBadgeScallop,
                                    onClick = {
                                        if (canInteract) {
                                            chatViewModel.sendMessage(
                                                userText = "Log 350 food lunch expense",
                                                liveFinancialSnapshot = liveFinancialSnapshot,
                                                currencySymbol = currencySymbol
                                            )
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                ExpressiveBentoCard(
                                    title = "Budgets",
                                    subtitle = "Check monthly caps",
                                    icon = Icons.Rounded.Savings,
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                    badgeShape = ExpressiveBadgeClover,
                                    onClick = {
                                        if (canInteract) {
                                            chatViewModel.sendMessage(
                                                userText = "Review my monthly budgets",
                                                liveFinancialSnapshot = liveFinancialSnapshot,
                                                currencySymbol = currencySymbol
                                            )
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                ExpressiveBentoCard(
                                    title = "Debts",
                                    subtitle = "Payoff strategy",
                                    icon = Icons.Rounded.Payments,
                                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                                    badgeShape = ExpressiveBadgeBurst,
                                    onClick = {
                                        if (canInteract) {
                                            chatViewModel.sendMessage(
                                                userText = "Which debt should I pay first?",
                                                liveFinancialSnapshot = liveFinancialSnapshot,
                                                currencySymbol = currencySymbol
                                            )
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                ExpressiveBentoCard(
                                    title = "Insights",
                                    subtitle = "Spending trends",
                                    icon = Icons.Rounded.Insights,
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                    badgeShape = ExpressiveBadgeFlower,
                                    onClick = {
                                        if (canInteract) {
                                            chatViewModel.sendMessage(
                                                userText = "Where am I overspending?",
                                                liveFinancialSnapshot = liveFinancialSnapshot,
                                                currencySymbol = currencySymbol
                                            )
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        ExpressiveConnectedButtonGroup(
                            options = ChatPromptCategories.map { it.label },
                            selectedIndex = selectedPromptCatIdx,
                            onSelect = { selectedPromptCatIdx = it },
                            tagPrefix = "coach_cat"
                        )

                        val prompts = ChatPromptCategories[selectedPromptCatIdx].prompts
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            prompts.forEach { prompt ->
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    border = BorderStroke(
                                        1.dp,
                                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(20.dp))
                                        .clickable(enabled = canInteract) {
                                            chatViewModel.sendMessage(
                                                userText = prompt,
                                                liveFinancialSnapshot = liveFinancialSnapshot,
                                                currencySymbol = currencySymbol
                                            )
                                        }
                                        .testTag("coach_chip_${prompt.hashCode()}")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = prompt,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(30.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primaryContainer)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.NorthEast,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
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
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow
    }
    val contentColor = if (message.isUser) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val bubbleShape = if (message.isUser) {
        RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp, bottomStart = 22.dp, bottomEnd = 6.dp)
    } else {
        RoundedCornerShape(topStart = 6.dp, topEnd = 22.dp, bottomStart = 22.dp, bottomEnd = 22.dp)
    }

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = alignment
    ) {
        Column(
            horizontalAlignment = if (message.isUser) Alignment.End else Alignment.Start,
            modifier = Modifier.widthIn(max = 540.dp)
        ) {
            if (!message.isUser) {
                @Suppress("DEPRECATION")
                val clipboard = LocalClipboardManager.current
                var copiedMsg by remember(message.id) { mutableStateOf(false) }
                LaunchedEffect(copiedMsg) {
                    if (copiedMsg) {
                        delay(1600)
                        copiedMsg = false
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp, start = 2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(24.dp)
                                .clip(ExpressiveBadgeScallop)
                                .background(MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                        Text(
                            text = "FinFlow Coach",
                            style = FinFlowEmphasizedType.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (message.text.isNotBlank() && !message.isStreaming) {
                        Surface(
                            onClick = {
                                clipboard.setText(AnnotatedString(message.text))
                                copiedMsg = true
                            },
                            shape = CircleShape,
                            color = if (copiedMsg) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (copiedMsg) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                                    contentDescription = "Copy response",
                                    tint = if (copiedMsg) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = if (copiedMsg) "Copied" else "Copy",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (copiedMsg) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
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
                    border = if (!message.isUser) {
                        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                    } else null,
                    modifier = Modifier.semantics {
                        contentDescription = if (message.isUser) {
                            "You said: ${message.text}"
                        } else {
                            "FinFlow Coach replied: ${message.text}"
                        }
                    }
                ) {
                    if (message.isUser) {
                        Text(
                            text = message.text,
                            style = MaterialTheme.typography.bodyLarge,
                            color = contentColor,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                        )
                    } else {
                        ExpressiveMarkdownText(
                            markdown = message.text,
                            contentColor = contentColor,
                            baseTextStyle = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                        )
                    }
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
                                    ExpressiveOutlinedButton(
                                        onClick = onCancelTool,
                                        enabled = !isBusy,
                                        modifier = Modifier
                                            .weight(1f)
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
                                    ExpressiveButton(
                                        onClick = onConfirmTool,
                                        enabled = !isBusy,
                                        modifier = Modifier
                                            .weight(1.2f)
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

            if (!message.isUser && !message.metaBadge.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = message.metaBadge,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = com.rootlocalghost.finflow.ui.theme.JetBrainsMonoFamily
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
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
