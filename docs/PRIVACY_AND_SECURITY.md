# Privacy, Security & Permissions

FinFlow is designed from the ground up as a **local-first, zero-telemetry** Android application ready for distribution via **Orion Store** and **GitHub Releases**.

## Core Privacy Guarantees

1. **No Telemetry or Analytics**: FinFlow includes no Google Analytics, Firebase Analytics, Crashlytics, AdMob, or behavioral tracking libraries.
2. **Offline by Default**: Every core budgeting, ledger, analytics, recurring bill, debt, savings goal, and backup feature works 100% offline.
3. **No Account or Cloud Sync**: Your financial records never leave your device unless you explicitly export a backup file or invoke the optional BYOK Gemini Coach.
4. **Clean APK Dependency Info**: `android.dependenciesInfo.includeInApk` is set to `false` in `app/build.gradle.kts`, preventing encrypted Google dependency metadata from being injected into release APKs.

## Encryption & Access Control

### Tink + Android Keystore API Key Vault
When you choose to add a personal Gemini API key:
- `TinkGeminiKeyVault` initializes an `Aead` primitive (`AES256_GCM`) via `AndroidKeysetManager`.
- The keyset is protected by an Android Keystore master key (`android-keystore://finflow_gemini_master_key`).
- The encrypted keyset preferences are isolated in dedicated private `SharedPreferences`.

### Biometric App Lock
- Implemented via `androidx.biometric.BiometricPrompt` (`BiometricHelper`).
- Supports `BIOMETRIC_STRONG` and device credential fallback on supported Android versions when enabled in **Settings → Data & Lock**.

### Backup Validation
- **JSON Export/Import**: Uses Android's Storage Access Framework (`CreateDocument` / `OpenDocument`)—FinFlow does not request broad `READ_EXTERNAL_STORAGE` or `MANAGE_EXTERNAL_STORAGE` permissions.
- **SQLite Export/Import**: `SqliteBackupValidator` verifies header and table structure before restoring a database file.

## Complete Manifest Permission Audit

| Permission | Declared In | Usage & User Control |
| :--- | :--- | :--- |
| `android.permission.INTERNET` | `AndroidManifest.xml` | Used solely by `ByokGeminiClient` when the user explicitly configures a Gemini API key and sends a request or refreshes models. |
| `android.permission.POST_NOTIFICATIONS` | `AndroidManifest.xml` | Runtime-requested only when the user enables budget alerts or daily reminders on Android 13+. |
| `android.permission.RECEIVE_BOOT_COMPLETED` | `AndroidManifest.xml` | `BootCompletedReceiver` restores scheduled reminders after device restart. |
| `android.permission.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` | `AndroidManifest.xml` | Optional user-triggered setting so OEM battery savers do not suppress reminder alarms. |
| `android.permission.USE_BIOMETRIC` | `AndroidManifest.xml` | Used only when the user enables Biometric Lock in Settings. |
| `android.permission.RECORD_AUDIO` | `AndroidManifest.xml` | Runtime-requested only when the user taps the microphone button for voice transaction entry or AI voice clips. |
