# Privacy, Security & Permissions

FinFlow is designed from the ground up as a **local-first, zero-telemetry** Android application licensed under the **GNU AGPL-3.0** and ready for distribution via **Orion Store** and **GitHub Releases**.

## Core Privacy Guarantees

1. **No Telemetry or Analytics**: FinFlow includes no Google Analytics, Firebase Analytics, Crashlytics, AdMob, or behavioral tracking libraries.
2. **Offline by Default**: Every core budgeting, wallet, ledger, analytics, recurring bill, debt, savings goal, AI profile/memory storage, and backup feature works 100% offline.
3. **Cloud Backup Disabled**: `android:allowBackup="false"` in `AndroidManifest.xml` prevents Android cloud backup from uploading financial records.
4. **No Account or Cloud Sync**: Your financial records never leave your device unless you explicitly export a backup file or invoke the optional BYOK Gemini AI features.
5. **Clean APK Dependency Info**: `dependenciesInfo.includeInApk` and `includeInBundle` are set to `false` in `app/build.gradle.kts`.
6. **Intent-Scoped AI Privacy**: `AiIntentRouter` ensures settings-only commands (such as switching theme mode) never read or send your financial ledger or profile to Gemini.

## Encryption & Access Control

### Tink + Android Keystore API Key Vault
When you choose to add a personal Gemini API key:
- `TinkGeminiKeyVault` initializes an `Aead` primitive (`AES256_GCM`) via `AndroidKeysetManager`.
- The keyset is protected by an Android Keystore master key (`android-keystore://finflow_gemini_master_key`).
- Stored keys are cleared **only** on `GeneralSecurityException` or `IllegalArgumentException`, never on transient exceptions.

### Biometric App Lock
- Implemented via `androidx.biometric.BiometricPrompt` (`BiometricHelper`).
- Supports `BIOMETRIC_STRONG` and device credential fallback when enabled in **Settings → Data & Lock**.

### Local Automatic Backups & Validation
- **Automatic Local Snapshots**: `LocalAutoBackupManager` writes checkpointed SQLite snapshots plus companion `.meta.json` files (preferences + AI history/memory) into app-private storage (`filesDir/auto_backups`), keeping the latest 7 backups automatically.
- **JSON Export/Import (`v8`)**: Uses Android's Storage Access Framework (`CreateDocument` / `OpenDocument`)—FinFlow does not request broad storage permissions.
- **SQLite Export/Import**: `SqliteBackupValidator` verifies SQLite header and required schema tables before restoring a database file.

## Complete Manifest Permission Audit

| Permission | Declared In | Usage & User Control |
| :--- | :--- | :--- |
| `android.permission.INTERNET` | `AndroidManifest.xml` | Used solely by `ByokGeminiClient` when the user explicitly configures a Gemini API key and sends a request or refreshes models. |
| `android.permission.POST_NOTIFICATIONS` | `AndroidManifest.xml` | Runtime-requested only when the user enables budget alerts or proactive reminders on Android 13+. |
| `android.permission.RECEIVE_BOOT_COMPLETED` | `AndroidManifest.xml` | `BootCompletedReceiver` restores scheduled reminders after device restart. |
| `android.permission.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` | `AndroidManifest.xml` | Optional user-triggered setting so OEM battery savers do not suppress reminder alarms. |
| `android.permission.USE_BIOMETRIC` | `AndroidManifest.xml` | Used only when the user enables Biometric Lock in Settings. |
| `android.permission.RECORD_AUDIO` | `AndroidManifest.xml` | Runtime-requested only when the user taps the microphone button for voice clips or quick transaction entry. |
