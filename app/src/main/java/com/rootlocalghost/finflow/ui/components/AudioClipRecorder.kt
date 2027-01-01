package com.rootlocalghost.finflow.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaRecorder
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.rootlocalghost.finflow.domain.util.MultimodalMediaHelper
import kotlinx.coroutines.delay
import java.io.File

class AudioClipRecorderController(
    val isRecording: Boolean,
    val recordedSeconds: Int,
    val errorMessage: String?,
    val startRecording: () -> Unit,
    val stopAndSubmit: () -> Unit,
    val cancelRecording: () -> Unit,
    val clearError: () -> Unit
)

/**
 * In-app AAC/M4A voice recorder for sending raw audio directly to Gemini AI.
 * Does not use device speech-to-text services.
 */
@Composable
fun rememberAudioClipRecorder(
    maxDurationSeconds: Int = 120,
    onAudioCaptured: (file: File, durationSeconds: Int) -> Unit
): AudioClipRecorderController {
    val context = LocalContext.current
    val latestCallback by rememberUpdatedState(onAudioCaptured)

    var isRecording by remember { mutableStateOf(false) }
    var recordedSeconds by remember { mutableIntStateOf(0) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var mediaRecorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var activeFile by remember { mutableStateOf<File?>(null) }

    fun finishRecording(save: Boolean) {
        val recorder = mediaRecorder
        val file = activeFile
        val duration = recordedSeconds
        mediaRecorder = null
        activeFile = null
        isRecording = false
        recordedSeconds = 0

        if (recorder != null) {
            runCatching { recorder.stop() }
            runCatching { recorder.release() }
        }

        if (save && file != null && file.exists() && file.length() > 0L) {
            latestCallback(file, duration.coerceAtLeast(1))
        } else {
            file?.delete()
            if (save) {
                errorMessage = "Audio recording was empty. Try again."
            }
        }
    }

    fun startNow() {
        errorMessage = null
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
            activeFile = outputFile
            recordedSeconds = 0
            isRecording = true
        }.onFailure { err ->
            runCatching { recorder.release() }
            outputFile.delete()
            mediaRecorder = null
            activeFile = null
            isRecording = false
            errorMessage = err.localizedMessage ?: "Unable to start microphone recording."
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startNow()
        } else {
            errorMessage = "Microphone permission is required for voice prompts."
        }
    }

    LaunchedEffect(isRecording) {
        while (isRecording) {
            delay(1_000L)
            recordedSeconds++
            if (recordedSeconds >= maxDurationSeconds) {
                finishRecording(save = true)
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
            activeFile?.delete()
            activeFile = null
        }
    }

    return remember(isRecording, recordedSeconds, errorMessage) {
        AudioClipRecorderController(
            isRecording = isRecording,
            recordedSeconds = recordedSeconds,
            errorMessage = errorMessage,
            startRecording = {
                if (isRecording) {
                    finishRecording(save = true)
                } else {
                    val granted = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.RECORD_AUDIO
                    ) == PackageManager.PERMISSION_GRANTED
                    if (granted) {
                        startNow()
                    } else {
                        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                }
            },
            stopAndSubmit = { finishRecording(save = true) },
            cancelRecording = { finishRecording(save = false) },
            clearError = { errorMessage = null }
        )
    }
}
