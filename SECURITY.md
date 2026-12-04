# Security Policy

## Supported Versions

| Version | Supported |
| ------- | --------- |
| 1.0.x   | Yes       |

## Security Architecture Summary

- **Local-Only Financial Ledger**: All transactions, budgets, recurring bills, income schedules, and debts are stored locally in an Android Room SQLite database. FinFlow contains no analytics SDKs, ad networks, or telemetry servers.
- **Encrypted Credential Vault**: If you opt in to the Bring-Your-Own-Key (BYOK) Gemini Coach, your personal API key is encrypted at rest using **Google Tink AEAD (`AES256_GCM`)** backed by the **Android Keystore** hardware-backed master key when available.
- **Biometric App Lock**: Optional `BiometricPrompt` gate protects app access on launch.
- **Validated Backups**: SQLite database imports are verified by `SqliteBackupValidator` before replacing local data.

## Reporting a Vulnerability

If you discover a security vulnerability in FinFlow, please do **not** open a public GitHub issue with exploit details.

Instead:
1. Use GitHub's **Private Vulnerability Reporting** ("Security" tab -> "Report a vulnerability") on this repository, or
2. Contact the maintainer privately via GitHub (`@rootLocalGhost`) with steps to reproduce and impact details.

We will acknowledge reports promptly and release a patched version alongside an advisory once verified.
