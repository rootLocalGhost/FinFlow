# FinFlow Agent Guide

This file stores durable engineering rules for AI coding agents that work in this repository.

## Language & Style
- Use **ASD-STE100 Simplified Technical English** in chat messages, comments, and docs.
- Write short, active, clear sentences.

## Build & Verification Rules
- Build **only** a release APK (`./gradlew assembleRelease`). Do not build an AAB.
- Manage app version only in the `AppVersion` block inside `app/build.gradle.kts`.
- Increment `AppVersion.CODE` for every release so in-place APK upgrades always succeed.
- Run one command to refresh and inspect dependencies:
  - Windows PowerShell: `.\scripts\update-deps.ps1`
  - Linux/macOS: `./scripts/update-deps.sh`

## Design System (Material 3 Expressive + Signature Lime)
- **Default Theme**: Signature Lime (`AccentPalette.SIGNATURE_LIME`). Dynamic colors are `false` by default.
- **Modes**: Support `Light`, `Dark`, `Black` (AMOLED `#000000`), and `System`.
- **Fonts (Offline-First)**: Keep `google_sans_rounded.ttf`, `plus_jakarta_sans.ttf`, `inter.ttf`, and `jetbrains_mono.ttf` bundled in `app/src/main/res/font/`. Keep `GOOGLE_SANS_FLEX` (Google Sans Rounded) as default and keep `SYSTEM_DEFAULT`.
- **Hero SVG**: Keep `docs/assets/finflow-hero.svg` clean, animated, and free of version labels.

## Security & Privacy Rules
- Keep `android:allowBackup="false"` in `AndroidManifest.xml`.
- Keep automatic local backups in app-private storage (`filesDir/auto_backups`) via `LocalAutoBackupManager` with automatic pruning (`MAX_BACKUPS_TO_KEEP = 7`).
- In `TinkGeminiKeyVault`, never wipe stored keys on generic transient exceptions; clear only on `GeneralSecurityException` or `IllegalArgumentException`.

## Git Workflow
- Use focused, granular conventional commits (`feat:`, `fix:`, `refactor:`, `chore:`, `docs:`, `style:`).
- Keep the working tree clean after verification.
