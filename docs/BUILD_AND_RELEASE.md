# Build & Release Guide

## Toolchain Requirements

- **JDK**: 21 (Eclipse Temurin recommended)
- **Gradle**: 9.9.3 (via `./gradlew`)
- **Android Gradle Plugin**: 9.5.3
- **Compile / Target SDK**: 36 (`minSdk` 24)

## Local Development Builds

```bash
# Run all local JVM & Robolectric unit tests
./gradlew testDebugUnitTest --stacktrace

# Assemble debug APK
./gradlew assembleDebug --stacktrace
```

## Signed Release Builds

Release signing in `app/build.gradle.kts` reads credentials from environment variables so no secrets are ever committed to source control:

| Variable | Purpose | Default |
| :--- | :--- | :--- |
| `KEYSTORE_PATH` | Path to `.jks` / `.keystore` file | `${rootDir}/my-upload-key.jks` |
| `STORE_PASSWORD` | Keystore password | *(required)* |
| `KEY_ALIAS` | Key alias inside keystore | `upload` |
| `KEY_PASSWORD` | Key password | *(required)* |

```bash
export KEYSTORE_PATH=/path/to/FinFlow.keystore
export STORE_PASSWORD=your_store_password
export KEY_ALIAS=your_alias
export KEY_PASSWORD=your_key_password

./gradlew assembleRelease --stacktrace
```

## GitHub Actions Workflows

1. **CI Pipeline (`.github/workflows/ci.yml`)**
   - Triggers on pushes to `main`, `master`, `dev*`, pull requests to `main`/`master`, and manual `workflow_dispatch`.
   - Executes `./gradlew testDebugUnitTest --stacktrace` and `./gradlew assembleDebug --stacktrace`.
   - Uploads HTML/XML unit test results and the debug APK as workflow artifacts.

2. **Release Build Pipeline (`.github/workflows/release.yml`)**
   - Triggers on version tags matching `v*` (e.g., `v1.0.0`) or manual `workflow_dispatch`.
   - Requires repository secrets: `KEYSTORE_BASE64`, `STORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`.
   - Runs unit tests, decodes the keystore into `runner.temp` (and cleans it up unconditionally), builds the signed release APK, generates `SHA256SUMS.txt`, and publishes a GitHub Release with attached APK + checksums.

## Open-Source App Store Packaging (Orion Store / GitHub Releases)

- **GitHub Releases**: Tagging `v1.0.0` produces `FinFlow-v1.0.0-release.apk` and `SHA256SUMS.txt` for direct resolution by **Orion Store** (and Obtainium).
- **Package ID**: `com.aistudio.finflow.kxmpzq` (`versionCode = 1`, `versionName = "1.0.0"`).
- **Store Metadata**: Fastlane metadata lives in `fastlane/metadata/android/en-US/` (`title.txt`, `short_description.txt`, `full_description.txt`, `changelogs/1.txt`).
- **Clean APK**: `dependenciesInfo.includeInApk = false` is configured in `app/build.gradle.kts`.
