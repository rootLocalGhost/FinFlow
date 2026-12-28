package com.rootlocalghost.finflow.security

import android.content.Context
import android.util.Base64
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplates
import com.google.crypto.tink.RegistryConfiguration
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.integration.android.AndroidKeysetManager
import java.security.GeneralSecurityException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.secureVaultDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "finflow_secure_vault"
)

data class GeminiKeyVaultStatus(
    val hasApiKey: Boolean = false,
    val maskedPreview: String = ""
)

/**
 * Hardware/Keystore-backed AEAD vault using Google Tink + Jetpack Preferences DataStore
 * to encrypt and store the user's personal Gemini API key strictly on-device.
 */
class TinkGeminiKeyVault(private val context: Context) {

    private object Keys {
        val ENCRYPTED_GEMINI_API_KEY = stringPreferencesKey("encrypted_gemini_api_key")
        val MASKED_PREVIEW = stringPreferencesKey("masked_gemini_key_preview")
    }

    private val associatedData = "finflow_byok_gemini_v1".toByteArray(Charsets.UTF_8)

    private val aeadLock = Any()
    @Volatile
    private var cachedAead: Aead? = null

    private fun getOrInitAead(): Aead {
        cachedAead?.let { return it }
        return synchronized(aeadLock) {
            cachedAead?.let { return it }
            AeadConfig.register()
            val keysetHandle = try {
                AndroidKeysetManager.Builder()
                    .withSharedPref(context, KEYSET_NAME, KEYSET_PREFS_FILE)
                    .withKeyTemplate(KeyTemplates.get("AES256_GCM"))
                    .withMasterKeyUri(MASTER_KEY_URI)
                    .build()
                    .keysetHandle
            } catch (_: Exception) {
                // If hardware keystore master key was invalidated across backup restore, reset keyset safely
                context.getSharedPreferences(KEYSET_PREFS_FILE, Context.MODE_PRIVATE)
                    .edit()
                    .clear()
                    .commit()
                AndroidKeysetManager.Builder()
                    .withSharedPref(context, KEYSET_NAME, KEYSET_PREFS_FILE)
                    .withKeyTemplate(KeyTemplates.get("AES256_GCM"))
                    .withMasterKeyUri(MASTER_KEY_URI)
                    .build()
                    .keysetHandle
            }
            keysetHandle.getPrimitive(RegistryConfiguration.get(), Aead::class.java).also {
                cachedAead = it
            }
        }
    }

    val keyStatusFlow: Flow<GeminiKeyVaultStatus> = context.secureVaultDataStore.data.map { prefs ->
        val encrypted = prefs[Keys.ENCRYPTED_GEMINI_API_KEY]
        val preview = prefs[Keys.MASKED_PREVIEW].orEmpty()
        GeminiKeyVaultStatus(
            hasApiKey = !encrypted.isNullOrBlank(),
            maskedPreview = preview
        )
    }

    suspend fun hasApiKey(): Boolean = withContext(Dispatchers.IO) {
        !getDecryptedApiKey().isNullOrBlank()
    }

    suspend fun saveApiKey(rawKey: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val clean = rawKey.trim()
            require(clean.length >= 12) { "Please enter a valid Google Gemini API key." }
            val aead = getOrInitAead()
            val ciphertext = aead.encrypt(clean.toByteArray(Charsets.UTF_8), associatedData)
            val encoded = Base64.encodeToString(ciphertext, Base64.NO_WRAP)
            val preview = buildMaskedPreview(clean)

            context.secureVaultDataStore.edit { prefs ->
                prefs[Keys.ENCRYPTED_GEMINI_API_KEY] = encoded
                prefs[Keys.MASKED_PREVIEW] = preview
            }
            preview
        }
    }

    suspend fun getDecryptedApiKey(): String? = withContext(Dispatchers.IO) {
        val prefs = context.secureVaultDataStore.data.first()
        val encoded = prefs[Keys.ENCRYPTED_GEMINI_API_KEY] ?: return@withContext null
        if (encoded.isBlank()) return@withContext null

        try {
            val aead = getOrInitAead()
            val ciphertext = Base64.decode(encoded, Base64.NO_WRAP)
            val plaintext = aead.decrypt(ciphertext, associatedData)
            String(plaintext, Charsets.UTF_8).trim().takeIf { it.isNotEmpty() }
        } catch (_: GeneralSecurityException) {
            // Clear only when the Keystore key or ciphertext is permanently invalid.
            clearApiKey()
            null
        } catch (_: IllegalArgumentException) {
            // Clear malformed Base64 payload.
            clearApiKey()
            null
        } catch (_: Exception) {
            // Preserve the stored key on transient I/O or system errors.
            null
        }
    }

    suspend fun clearApiKey() = withContext(Dispatchers.IO) {
        context.secureVaultDataStore.edit { prefs ->
            prefs.remove(Keys.ENCRYPTED_GEMINI_API_KEY)
            prefs.remove(Keys.MASKED_PREVIEW)
        }
    }

    companion object {
        private const val KEYSET_NAME = "finflow_tink_keyset"
        private const val KEYSET_PREFS_FILE = "finflow_tink_keyset_prefs"
        private const val MASTER_KEY_URI = "android-keystore://finflow_gemini_master_key"

        fun buildMaskedPreview(rawKey: String): String {
            val clean = rawKey.trim()
            if (clean.length <= 8) return "••••" + clean.takeLast(2)
            return "${clean.take(4)}••••••••${clean.takeLast(4)}"
        }
    }
}
