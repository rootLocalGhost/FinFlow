package com.rootlocalghost.finflow.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.rootlocalghost.finflow.domain.model.Category
import com.rootlocalghost.finflow.domain.model.Transaction
import com.rootlocalghost.finflow.domain.model.TransactionType
import com.rootlocalghost.finflow.domain.util.CalculatorEngine
import com.rootlocalghost.finflow.domain.util.Formatters
import com.rootlocalghost.finflow.domain.util.MultimodalMediaHelper
import com.rootlocalghost.finflow.domain.util.ParsedReceiptTransaction
import com.rootlocalghost.finflow.domain.util.ParsedVoiceTransaction
import com.rootlocalghost.finflow.domain.util.VoiceTransactionParser
import com.rootlocalghost.finflow.ui.theme.LocalFinanceColors
import com.rootlocalghost.finflow.ui.theme.LocalNumericFontFamily
import com.rootlocalghost.finflow.ui.theme.resolvedAccentColor
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun QuickEntryBottomSheet(
    categories: List<Category>,
    currencySymbol: String,
    initialType: TransactionType,
    editingTransaction: Transaction?,
    onDismiss: () -> Unit,
    onSave: (
        id: Long,
        amount: Double,
        type: TransactionType,
        categoryId: Long,
        note: String,
        timestamp: Long,
        refundOfTransactionId: Long?,
        originalCurrencyCode: String?,
        originalAmount: Double?,
        exchangeRate: Double?
    ) -> Unit,
    onAddCustomCategory: (name: String, iconKey: String, colorHex: Long, type: TransactionType, onCreated: (Long) -> Unit) -> Unit,
    hasGeminiKey: Boolean = false,
    onParseVoiceSmart: (suspend (String) -> ParsedVoiceTransaction)? = null,
    onParseVoiceAudio: (suspend (File) -> Result<ParsedVoiceTransaction>)? = null,
    onScanReceipt: (suspend (Uri) -> Result<ParsedReceiptTransaction>)? = null,
    onOpenSettings: () -> Unit = {}
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val financeColors = LocalFinanceColors.current
    val numericFont = LocalNumericFontFamily.current

    var selectedType by remember(editingTransaction, initialType) {
        mutableStateOf(editingTransaction?.type ?: initialType)
    }
    var expression by remember(editingTransaction) {
        mutableStateOf(
            when {
                editingTransaction?.originalAmount != null -> CalculatorEngine.formatResult(editingTransaction.originalAmount)
                editingTransaction != null -> CalculatorEngine.formatResult(editingTransaction.amount)
                else -> "0"
            }
        )
    }
    var useForeignCurrency by remember(editingTransaction) {
        mutableStateOf(editingTransaction?.originalCurrencyCode != null)
    }
    var foreignCurrencyCode by remember(editingTransaction) {
        mutableStateOf(editingTransaction?.originalCurrencyCode ?: "USD")
    }
    var exchangeRateText by remember(editingTransaction) {
        mutableStateOf(
            editingTransaction?.exchangeRate?.let { CalculatorEngine.formatResult(it) } ?: "120"
        )
    }
    var showFxCurrencyMenu by remember { mutableStateOf(false) }
    var note by remember(editingTransaction) {
        mutableStateOf(editingTransaction?.note ?: "")
    }
    var timestamp by remember(editingTransaction) {
        mutableLongStateOf(editingTransaction?.timestamp ?: System.currentTimeMillis())
    }

    val filteredCategories = remember(categories, selectedType) {
        categories
            .filter { it.type == selectedType }
            .distinctBy { it.name.trim().lowercase() }
    }

    val scope = rememberCoroutineScope()
    var isVoiceParsing by remember { mutableStateOf(false) }
    var isReceiptScanning by remember { mutableStateOf(false) }
    var missingKeyPromptVisible by remember { mutableStateOf(false) }
    var voiceStatusBanner by remember { mutableStateOf<String?>(null) }

    var selectedCategoryId by remember(editingTransaction, selectedType, filteredCategories) {
        mutableLongStateOf(
            editingTransaction?.takeIf { it.type == selectedType }?.categoryId
                ?: filteredCategories.firstOrNull()?.id
                ?: 0L
        )
    }

    LaunchedEffect(filteredCategories) {
        if (filteredCategories.none { it.id == selectedCategoryId }) {
            selectedCategoryId = filteredCategories.firstOrNull()?.id ?: 0L
        }
    }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showNewCategoryDialog by remember { mutableStateOf(false) }

    val evaluatedAmount = remember(expression) { CalculatorEngine.evaluate(expression) ?: 0.0 }
    val hasOperator = remember(expression) { CalculatorEngine.hasExpression(expression) }

    val activeAccentColor by animateColorAsState(
        targetValue = when (selectedType) {
            TransactionType.EXPENSE -> financeColors.expense
            TransactionType.INCOME -> financeColors.income
            TransactionType.SAVINGS -> financeColors.savings
        },
        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
        label = "quick_entry_accent"
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = com.rootlocalghost.finflow.ui.theme.CornerExtraLargeIncreasedTopShape,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 18.dp)
                .testTag("quick_entry_sheet")
        ) {
            var isRecordingGeminiAudio by remember { mutableStateOf(false) }
            var recordedSeconds by remember { mutableIntStateOf(0) }
            var activeAudioFile by remember { mutableStateOf<File?>(null) }
            var mediaRecorder by remember { mutableStateOf<MediaRecorder?>(null) }
            var audioRecordError by remember { mutableStateOf<String?>(null) }

            fun applyParsedVoice(parsed: ParsedVoiceTransaction, fallbackSpoken: String = "") {
                selectedType = parsed.type
                if (parsed.amount != null && parsed.amount > 0.0) {
                    expression = CalculatorEngine.formatResult(parsed.amount)
                }
                if (parsed.categoryId != null) {
                    selectedCategoryId = parsed.categoryId
                }
                if (parsed.note.isNotBlank()) {
                    note = parsed.note
                }
                val transcriptText = parsed.transcript.ifBlank { fallbackSpoken }
                voiceStatusBanner = when {
                    parsed.amount != null && transcriptText.isNotBlank() ->
                        "Heard \"$transcriptText\" · review & save"
                    parsed.amount != null ->
                        "Pre-filled from voice · review & save"
                    transcriptText.isNotBlank() ->
                        "Heard \"$transcriptText\" · tap amount to finish"
                    else ->
                        "Couldn't detect an amount · try again"
                }
            }

            fun startGeminiAudioRecording() {
                audioRecordError = null
                missingKeyPromptVisible = false
                voiceStatusBanner = null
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
                    isRecordingGeminiAudio = true
                }.onFailure { err ->
                    runCatching { recorder.release() }
                    mediaRecorder = null
                    activeAudioFile = null
                    outputFile.delete()
                    isRecordingGeminiAudio = false
                    audioRecordError = err.localizedMessage ?: "Unable to start microphone recording."
                }
            }

            fun stopGeminiAudioRecording(parseAfterStop: Boolean) {
                val recorder = mediaRecorder
                val file = activeAudioFile
                mediaRecorder = null
                activeAudioFile = null
                isRecordingGeminiAudio = false
                if (recorder != null) {
                    runCatching { recorder.stop() }
                    runCatching { recorder.release() }
                }
                val parser = onParseVoiceAudio
                if (parseAfterStop && parser != null && file != null && file.exists() && file.length() > 0L) {
                    isVoiceParsing = true
                    voiceStatusBanner = "Analyzing voice with Gemini AI…"
                    scope.launch {
                        try {
                            parser(file)
                                .onSuccess { parsed -> applyParsedVoice(parsed) }
                                .onFailure { err ->
                                    voiceStatusBanner = err.localizedMessage ?: "Couldn't understand voice recording"
                                }
                        } finally {
                            file.delete()
                            isVoiceParsing = false
                        }
                    }
                } else {
                    file?.delete()
                }
            }

            val audioPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) { granted ->
                if (granted) {
                    startGeminiAudioRecording()
                } else {
                    audioRecordError = "Microphone permission is required for Gemini voice logging."
                }
            }

            LaunchedEffect(isRecordingGeminiAudio) {
                while (isRecordingGeminiAudio) {
                    delay(1_000L)
                    recordedSeconds++
                    if (recordedSeconds >= 30) {
                        stopGeminiAudioRecording(parseAfterStop = true)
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
                    activeAudioFile?.delete()
                    activeAudioFile = null
                }
            }

            val voiceController = rememberVoiceSpeechController(
                promptHint = "Say e.g. \"Spent 500 on groceries\""
            ) { spoken ->
                missingKeyPromptVisible = false
                audioRecordError = null
                voiceStatusBanner = "Heard: \"$spoken\""
                isVoiceParsing = true
                scope.launch {
                    val parsed = onParseVoiceSmart?.invoke(spoken)
                        ?: VoiceTransactionParser.parseSmart(spoken, categories)
                    isVoiceParsing = false
                    applyParsedVoice(parsed, spoken)
                }
            }

            val receiptPickerLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.PickVisualMedia()
            ) { pickedUri ->
                if (pickedUri != null && onScanReceipt != null) {
                    missingKeyPromptVisible = false
                    isReceiptScanning = true
                    voiceStatusBanner = "Scanning receipt with Gemini Vision…"
                    scope.launch {
                        onScanReceipt(pickedUri)
                            .onSuccess { parsed ->
                                selectedType = parsed.type
                                if (parsed.amount != null && parsed.amount > 0.0) {
                                    expression = CalculatorEngine.formatResult(parsed.amount)
                                }
                                if (parsed.categoryId != null) {
                                    selectedCategoryId = parsed.categoryId
                                }
                                if (parsed.note.isNotBlank()) {
                                    note = parsed.note
                                }
                                if (parsed.timestampMillis != null) {
                                    timestamp = parsed.timestampMillis
                                }
                                voiceStatusBanner = if (parsed.merchant.isNotBlank()) {
                                    "Scanned ${parsed.merchant} · review & save"
                                } else {
                                    "Pre-filled from receipt · review & save"
                                }
                            }
                            .onFailure { err ->
                                voiceStatusBanner = err.localizedMessage ?: "Couldn't read receipt photo"
                            }
                        isReceiptScanning = false
                    }
                }
            }

            val isMicActive = isRecordingGeminiAudio || voiceController.isListening

            // Expressive Connected ButtonGroup (Expense / Income / Savings) + Voice Mic + Receipt Scanner
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ExpressiveConnectedButtonGroup(
                    options = TransactionType.entries.map { it.label },
                    selectedIndex = TransactionType.entries.indexOf(selectedType),
                    onSelect = { idx -> selectedType = TransactionType.entries[idx] },
                    tagPrefix = "entry_type",
                    activeContainerColors = listOf(
                        financeColors.expense,
                        financeColors.income,
                        financeColors.savings
                    ),
                    modifier = Modifier.weight(1f)
                )

                FilledTonalIconButton(
                    onClick = {
                        if (hasGeminiKey && onParseVoiceAudio != null) {
                            if (isRecordingGeminiAudio) {
                                stopGeminiAudioRecording(parseAfterStop = true)
                            } else {
                                val hasMic = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (hasMic) {
                                    startGeminiAudioRecording()
                                } else {
                                    audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                        } else {
                            voiceController.startListening()
                        }
                    },
                    enabled = !isReceiptScanning && !isVoiceParsing,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = if (isMicActive) {
                            MaterialTheme.colorScheme.errorContainer
                        } else {
                            MaterialTheme.colorScheme.primaryContainer
                        },
                        contentColor = if (isMicActive) {
                            MaterialTheme.colorScheme.onErrorContainer
                        } else {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        }
                    ),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("voice_entry_mic_button")
                ) {
                    Icon(
                        imageVector = if (isMicActive) Icons.Rounded.Stop else Icons.Rounded.Mic,
                        contentDescription = if (isMicActive) "Stop voice recording" else "Voice log transaction"
                    )
                }

                if (onScanReceipt != null) {
                    FilledTonalIconButton(
                        onClick = {
                            if (!hasGeminiKey) {
                                missingKeyPromptVisible = true
                                voiceStatusBanner = "Add your personal Gemini API key in Settings to scan receipts."
                            } else {
                                missingKeyPromptVisible = false
                                receiptPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                        },
                        enabled = !isReceiptScanning && !isMicActive && !isVoiceParsing,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                        ),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("scan_receipt_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DocumentScanner,
                            contentDescription = "Scan receipt photo"
                        )
                    }
                }
            }

            val voiceError = audioRecordError ?: voiceController.errorMessage
            val voiceFeedback = voiceError ?: voiceStatusBanner
            if (isMicActive || isVoiceParsing || isReceiptScanning || voiceFeedback != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (voiceError != null || missingKeyPromptVisible) {
                        MaterialTheme.colorScheme.errorContainer
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (isMicActive || isVoiceParsing || isReceiptScanning) {
                            LoadingIndicator(modifier = Modifier.size(20.dp))
                        }
                        Text(
                            text = when {
                                isRecordingGeminiAudio ->
                                    "Listening (${recordedSeconds}s, বাংলা or English)… tap Stop when done"
                                voiceController.isListening ->
                                    "Listening… add Gemini key in Settings for Bangla AI voice"
                                isVoiceParsing -> "Understanding voice with Gemini AI…"
                                isReceiptScanning -> "Scanning receipt with Gemini Vision…"
                                else -> voiceFeedback.orEmpty()
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (voiceError != null || missingKeyPromptVisible) {
                                MaterialTheme.colorScheme.onErrorContainer
                            } else {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            },
                            modifier = Modifier.weight(1f)
                        )
                        if (isRecordingGeminiAudio) {
                            TextButton(
                                onClick = { stopGeminiAudioRecording(parseAfterStop = false) }
                            ) {
                                Text("Cancel")
                            }
                        } else if (missingKeyPromptVisible) {
                            TextButton(
                                onClick = {
                                    onDismiss()
                                    onOpenSettings()
                                }
                            ) {
                                Text("Settings")
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Amount & Calculator Expression Display
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = activeAccentColor.copy(alpha = 0.09f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    if (hasOperator) {
                        Text(
                            text = expression,
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = numericFont),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            onClick = { useForeignCurrency = !useForeignCurrency },
                            shape = CircleShape,
                            color = if (useForeignCurrency) activeAccentColor else MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = if (useForeignCurrency) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.testTag("toggle_fx_currency_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CurrencyExchange,
                                    contentDescription = "Foreign currency",
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (useForeignCurrency) foreignCurrencyCode else "FX",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.End
                        ) {
                            Text(
                                text = if (useForeignCurrency) foreignCurrencyCode else currencySymbol,
                                style = MaterialTheme.typography.headlineMedium.copy(fontFamily = numericFont),
                                color = activeAccentColor,
                                modifier = Modifier.padding(bottom = 4.dp, end = 6.dp)
                            )
                            Text(
                                text = if (hasOperator) {
                                    Formatters.formatMoney(evaluatedAmount, "").trim()
                                } else {
                                    expression
                                },
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontFamily = numericFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 38.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag("calculator_amount_display")
                            )
                        }
                    }

                    if (useForeignCurrency) {
                        val parsedRate = (exchangeRateText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
                        val converted = evaluatedAmount * parsedRate
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box {
                                ExpressiveDropdownTrigger(
                                    label = foreignCurrencyCode,
                                    expanded = showFxCurrencyMenu,
                                    onClick = { showFxCurrencyMenu = true }
                                )
                                ExpressiveDropdownMenu(
                                    expanded = showFxCurrencyMenu,
                                    onDismissRequest = { showFxCurrencyMenu = false }
                                ) {
                                    listOf("USD", "EUR", "GBP", "BDT", "INR", "JPY", "AUD", "CAD", "SGD", "AED").forEach { code ->
                                        ExpressiveDropdownMenuItem(
                                            text = code,
                                            selected = foreignCurrencyCode == code,
                                            onClick = {
                                                foreignCurrencyCode = code
                                                showFxCurrencyMenu = false
                                            }
                                        )
                                    }
                                }
                            }
                            OutlinedTextField(
                                value = exchangeRateText,
                                onValueChange = { exchangeRateText = it },
                                label = { Text("Rate (1 $foreignCurrencyCode = $currencySymbol)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Converted: ${Formatters.formatMoney(converted, currencySymbol)}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = activeAccentColor
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Category Horizontal Selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Category",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(
                    onClick = { showNewCategoryDialog = true },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                    modifier = Modifier.testTag("add_custom_category_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Custom")
                }
            }

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(filteredCategories, key = { it.id }) { category ->
                    val isSelected = category.id == selectedCategoryId
                    val catColor = category.resolvedAccentColor()
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (isSelected) {
                            catColor.copy(alpha = 0.2f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .then(
                                if (isSelected) {
                                    Modifier.border(1.75.dp, catColor, RoundedCornerShape(18.dp))
                                } else {
                                    Modifier
                                }
                            )
                            .clickable { selectedCategoryId = category.id }
                            .testTag("category_chip_${category.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = CategoryIconMapper.iconFor(category.iconKey),
                                contentDescription = null,
                                tint = catColor,
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(modifier = Modifier.width(7.dp))
                            Text(
                                text = category.name,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Date, Time & Optional Note Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { showDatePicker = true }
                        .testTag("pick_date_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarToday,
                            contentDescription = "Select date",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = Formatters.formatDateChip(timestamp),
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { showTimePicker = true }
                        .testTag("pick_time_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = "Select time",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = Formatters.formatTimeChip(timestamp),
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = note,
                onValueChange = { if (it.length <= 120) note = it },
                placeholder = { Text("Add a note (optional)") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.EditNote,
                        contentDescription = null
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("transaction_note_input")
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Built-in Tactile Calculator Keypad
            val keypadRows = listOf(
                listOf("7", "8", "9", "÷"),
                listOf("4", "5", "6", "×"),
                listOf("1", "2", "3", "-"),
                listOf(".", "0", "⌫", "+")
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                keypadRows.forEach { rowKeys ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowKeys.forEach { key ->
                            val isOperator = key in setOf("+", "-", "×", "÷")
                            val isBackspace = key == "⌫"
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = when {
                                    isOperator -> MaterialTheme.colorScheme.secondaryContainer
                                    isBackspace -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f)
                                    else -> MaterialTheme.colorScheme.surfaceContainerHigh
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable {
                                        expression = when {
                                            isBackspace -> CalculatorEngine.backspace(expression)
                                            isOperator -> CalculatorEngine.appendOperator(expression, key.first())
                                            else -> CalculatorEngine.appendDigit(expression, key.first())
                                        }
                                    }
                                    .testTag("keypad_key_$key")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (isBackspace) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                            contentDescription = "Backspace",
                                            tint = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    } else {
                                        Text(
                                            text = key,
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                fontFamily = numericFont,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = if (isOperator) {
                                                MaterialTheme.colorScheme.onSecondaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action Row: Clear / Equals / Save
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .height(56.dp)
                        .width(72.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { expression = "0" }
                        .testTag("keypad_clear_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "C",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (hasOperator) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        modifier = Modifier
                            .height(56.dp)
                            .width(72.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .clickable {
                                val res = CalculatorEngine.evaluate(expression) ?: 0.0
                                expression = CalculatorEngine.formatResult(res)
                            }
                            .testTag("keypad_equals_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "=",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }

                val fxRate = if (useForeignCurrency) (exchangeRateText.toDoubleOrNull() ?: 0.0) else 1.0
                val finalPrimaryAmount = if (useForeignCurrency) evaluatedAmount * fxRate else evaluatedAmount
                Button(
                    onClick = {
                        if (finalPrimaryAmount > 0.0 && selectedCategoryId != 0L) {
                            onSave(
                                editingTransaction?.id ?: 0L,
                                finalPrimaryAmount,
                                selectedType,
                                selectedCategoryId,
                                note,
                                timestamp,
                                editingTransaction?.refundOfTransactionId,
                                if (useForeignCurrency) foreignCurrencyCode else null,
                                if (useForeignCurrency) evaluatedAmount else null,
                                if (useForeignCurrency) fxRate else null
                            )
                        }
                    },
                    enabled = finalPrimaryAmount > 0.0 && selectedCategoryId != 0L,
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = activeAccentColor,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .testTag("save_transaction_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (editingTransaction == null) {
                            "Save ${selectedType.label}"
                        } else {
                            "Update Entry"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = timestamp)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val pickedUtc = datePickerState.selectedDateMillis
                        if (pickedUtc != null) {
                            val currentCal = Calendar.getInstance().apply { timeInMillis = timestamp }
                            val pickedCal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
                                timeInMillis = pickedUtc
                            }
                            currentCal.set(Calendar.YEAR, pickedCal.get(Calendar.YEAR))
                            currentCal.set(Calendar.MONTH, pickedCal.get(Calendar.MONTH))
                            currentCal.set(Calendar.DAY_OF_MONTH, pickedCal.get(Calendar.DAY_OF_MONTH))
                            timestamp = currentCal.timeInMillis
                        }
                        showDatePicker = false
                    }
                ) { Text("Done") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker) {
        val cal = remember(timestamp) { Calendar.getInstance().apply { timeInMillis = timestamp } }
        val timeState = rememberTimePickerState(
            initialHour = cal.get(Calendar.HOUR_OF_DAY),
            initialMinute = cal.get(Calendar.MINUTE),
            is24Hour = false
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Select Time") },
            text = { TimePicker(state = timeState) },
            confirmButton = {
                TextButton(
                    onClick = {
                        val updated = Calendar.getInstance().apply {
                            timeInMillis = timestamp
                            set(Calendar.HOUR_OF_DAY, timeState.hour)
                            set(Calendar.MINUTE, timeState.minute)
                        }
                        timestamp = updated.timeInMillis
                        showTimePicker = false
                    }
                ) { Text("Done") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Cancel") }
            }
        )
    }

    if (showNewCategoryDialog) {
        CreateCategoryDialog(
            type = selectedType,
            onDismiss = { showNewCategoryDialog = false },
            onCreate = { name, iconKey, colorHex ->
                onAddCustomCategory(name, iconKey, colorHex, selectedType) { newId ->
                    selectedCategoryId = newId
                }
                showNewCategoryDialog = false
            }
        )
    }
}

@Composable
private fun CreateCategoryDialog(
    type: TransactionType,
    onDismiss: () -> Unit,
    onCreate: (name: String, iconKey: String, colorHex: Long) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var selectedIcon by remember { mutableStateOf(CategoryIconMapper.availableIconKeys.first().first) }
    var selectedColor by remember { mutableLongStateOf(CategoryIconMapper.customCategoryColors.first()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New ${type.label} Category") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 24) name = it },
                    label = { Text("Category Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Accent Color", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CategoryIconMapper.customCategoryColors.forEach { hex ->
                        val active = hex == selectedColor
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(hex))
                                .then(
                                    if (active) {
                                        Modifier.border(2.5.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                    } else {
                                        Modifier
                                    }
                                )
                                .clickable { selectedColor = hex }
                        )
                    }
                }
                Text("Icon", style = MaterialTheme.typography.labelLarge)
                LazyVerticalGrid(
                    columns = GridCells.Fixed(6),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                ) {
                    items(CategoryIconMapper.availableIconKeys) { (key, icon) ->
                        val active = key == selectedIcon
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (active) Color(selectedColor).copy(alpha = 0.2f)
                                    else MaterialTheme.colorScheme.surfaceContainerHigh
                                )
                                .clickable { selectedIcon = key },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = key,
                                tint = if (active) Color(selectedColor) else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(name, selectedIcon, selectedColor) },
                enabled = name.trim().isNotEmpty()
            ) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
