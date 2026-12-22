package com.rootlocalghost.finflow.domain.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import android.util.Base64
import androidx.core.content.FileProvider
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.UUID

enum class AttachmentKind {
    IMAGE,
    AUDIO,
    DOCUMENT
}

data class PreparedChatAttachment(
    val id: String = UUID.randomUUID().toString(),
    val kind: AttachmentKind,
    val displayName: String,
    val mimeType: String,
    val base64Data: String,
    val rawByteSize: Long,
    val inlineTextPreview: String? = null
) {
    val isStatementLike: Boolean
        get() = kind == AttachmentKind.DOCUMENT && (
            mimeType.contains("csv", ignoreCase = true) ||
                mimeType.contains("pdf", ignoreCase = true) ||
                displayName.endsWith(".csv", ignoreCase = true) ||
                displayName.endsWith(".pdf", ignoreCase = true)
            )
}

object MultimodalMediaHelper {

    const val MAX_IMAGE_DIMENSION_PX = 1024
    const val MAX_IMAGE_ENCODED_BYTES = 4 * 1024 * 1024L
    const val MAX_MEDIA_RAW_BYTES = 12 * 1024 * 1024L

    fun validateAttachmentSizeBytes(sizeBytes: Long, isImage: Boolean): Boolean {
        if (sizeBytes <= 0L) return false
        val limit = if (isImage) MAX_IMAGE_ENCODED_BYTES else MAX_MEDIA_RAW_BYTES
        return sizeBytes <= limit
    }

    fun formatByteSize(bytes: Long): String {
        return when {
            bytes < 1024L -> "$bytes B"
            bytes < 1024L * 1024L -> "${(bytes / 1024L).coerceAtLeast(1L)} KB"
            else -> String.format(java.util.Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0))
        }
    }

    fun createTempCameraCaptureUri(context: Context): Uri {
        val dir = File(context.cacheDir, "captures").apply { mkdirs() }
        val file = File(dir, "finflow_capture_${System.currentTimeMillis()}.jpg")
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    fun createTempAudioFile(context: Context): File {
        val dir = File(context.cacheDir, "captures").apply { mkdirs() }
        return File(dir, "finflow_voice_${System.currentTimeMillis()}.m4a")
    }

    fun encodeImageUriToWebpBase64(
        context: Context,
        uri: Uri,
        maxDimensionPx: Int = MAX_IMAGE_DIMENSION_PX,
        quality: Int = 82
    ): Pair<String, Long> {
        val resolver = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, bounds)
        } ?: error("Unable to read selected image.")

        val maxDim = maxOf(bounds.outWidth, bounds.outHeight).coerceAtLeast(1)
        var sampleSize = 1
        while (maxDim / sampleSize > maxDimensionPx) {
            sampleSize *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        } ?: error("Could not decode selected image.")

        try {
            val scale = maxDimensionPx.toFloat() / maxOf(decoded.width, decoded.height).coerceAtLeast(1)
            val scaledBitmap = if (scale < 1f) {
                Bitmap.createScaledBitmap(
                    decoded,
                    (decoded.width * scale).toInt().coerceAtLeast(1),
                    (decoded.height * scale).toInt().coerceAtLeast(1),
                    true
                )
            } else {
                decoded
            }

            try {
                val compressFormat = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    Bitmap.CompressFormat.WEBP_LOSSY
                } else {
                    @Suppress("DEPRECATION")
                    Bitmap.CompressFormat.WEBP
                }

                var currentQuality = quality.coerceIn(50, 95)
                var bytes: ByteArray
                while (true) {
                    bytes = ByteArrayOutputStream().use { out ->
                        scaledBitmap.compress(compressFormat, currentQuality, out)
                        out.toByteArray()
                    }
                    if (bytes.size <= MAX_IMAGE_ENCODED_BYTES || currentQuality <= 45) {
                        break
                    }
                    currentQuality -= 15
                }

                require(validateAttachmentSizeBytes(bytes.size.toLong(), isImage = true)) {
                    "Image exceeds the ${formatByteSize(MAX_IMAGE_ENCODED_BYTES)} size limit."
                }
                val encoded = Base64.encodeToString(bytes, Base64.NO_WRAP)
                return encoded to bytes.size.toLong()
            } finally {
                if (scaledBitmap !== decoded) {
                    scaledBitmap.recycle()
                }
            }
        } finally {
            decoded.recycle()
        }
    }

    fun prepareImageAttachment(
        context: Context,
        uri: Uri,
        fallbackName: String = "Image.webp"
    ): Result<PreparedChatAttachment> = runCatching {
        val displayName = resolveDisplayName(context, uri) ?: fallbackName
        val (base64, byteSize) = encodeImageUriToWebpBase64(context, uri)
        PreparedChatAttachment(
            kind = AttachmentKind.IMAGE,
            displayName = displayName,
            mimeType = "image/webp",
            base64Data = base64,
            rawByteSize = byteSize
        )
    }

    fun prepareAudioFileAttachment(
        file: File,
        displayName: String = "Voice clip.m4a",
        mimeType: String = "audio/mp4"
    ): Result<PreparedChatAttachment> = runCatching {
        require(file.exists()) { "Recorded audio clip could not be read." }
        val bytes = file.readBytes()
        require(validateAttachmentSizeBytes(bytes.size.toLong(), isImage = false)) {
            "Audio exceeds the ${formatByteSize(MAX_MEDIA_RAW_BYTES)} size limit."
        }
        PreparedChatAttachment(
            kind = AttachmentKind.AUDIO,
            displayName = displayName,
            mimeType = mimeType,
            base64Data = Base64.encodeToString(bytes, Base64.NO_WRAP),
            rawByteSize = bytes.size.toLong()
        )
    }

    fun prepareMediaOrDocumentAttachment(
        context: Context,
        uri: Uri,
        kind: AttachmentKind
    ): Result<PreparedChatAttachment> = runCatching {
        val resolver = context.contentResolver
        val displayName = resolveDisplayName(context, uri) ?: when (kind) {
            AttachmentKind.IMAGE -> "Image"
            AttachmentKind.AUDIO -> "Audio clip"
            AttachmentKind.DOCUMENT -> "Statement"
        }
        val detectedMime = resolver.getType(uri)
            ?: inferMimeTypeFromName(displayName, kind)

        val bytes = resolver.openInputStream(uri)?.use { input ->
            val out = ByteArrayOutputStream()
            val buf = ByteArray(16 * 1024)
            var total = 0L
            while (true) {
                val read = input.read(buf)
                if (read <= 0) break
                total += read
                require(total <= MAX_MEDIA_RAW_BYTES) {
                    "Attachment exceeds ${formatByteSize(MAX_MEDIA_RAW_BYTES)} maximum size limit."
                }
                out.write(buf, 0, read)
            }
            out.toByteArray()
        } ?: error("Unable to open selected file.")

        require(bytes.isNotEmpty()) { "Selected file is empty." }

        val textPreview = if (
            kind == AttachmentKind.DOCUMENT &&
            (detectedMime.startsWith("text/") || displayName.endsWith(".csv", ignoreCase = true) || displayName.endsWith(".txt", ignoreCase = true))
        ) {
            bytes.toString(Charsets.UTF_8).take(24_000)
        } else {
            null
        }

        PreparedChatAttachment(
            kind = kind,
            displayName = displayName,
            mimeType = detectedMime,
            base64Data = Base64.encodeToString(bytes, Base64.NO_WRAP),
            rawByteSize = bytes.size.toLong(),
            inlineTextPreview = textPreview
        )
    }

    private fun resolveDisplayName(context: Context, uri: Uri): String? {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) cursor.getString(idx) else null
                    } else null
                }
        }.getOrNull() ?: uri.lastPathSegment?.substringAfterLast('/')
    }

    private fun inferMimeTypeFromName(name: String, kind: AttachmentKind): String {
        val lower = name.lowercase()
        return when {
            lower.endsWith(".pdf") -> "application/pdf"
            lower.endsWith(".csv") -> "text/csv"
            lower.endsWith(".txt") -> "text/plain"
            lower.endsWith(".mp3") -> "audio/mpeg"
            lower.endsWith(".m4a") -> "audio/mp4"
            lower.endsWith(".wav") -> "audio/wav"
            lower.endsWith(".ogg") -> "audio/ogg"
            kind == AttachmentKind.AUDIO -> "audio/mpeg"
            kind == AttachmentKind.IMAGE -> "image/webp"
            else -> "application/pdf"
        }
    }
}
