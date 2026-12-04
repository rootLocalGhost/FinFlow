# Contributing to FinFlow

Thank you for helping improve FinFlow!

## Getting Started

1. Fork the repository and create a feature branch from `main`:
   ```bash
   git checkout -b feat/your-feature-name
   ```
2. Open the project in Android Studio (JDK 21, Gradle Wrapper).
3. Make focused, well-tested changes following the existing MVVM + Compose architecture.

## Code & Design Guidelines

- **Material 3 Expressive**: Reuse components and tokens from `ui/theme/` (`Color.kt`, `Shape.kt`, `Spacing.kt`, `Type.kt`) and `ui/components/ExpressiveControls.kt`.
- **Local-First & Privacy**: Do not introduce analytics, crash reporters, ad SDKs, or mandatory network calls.
- **Contrast & Accessibility**: Verify light, dark, and AMOLED themes plus harmonized category colors maintain readable contrast.
- **Strings & Resources**: Avoid hardcoded secrets or unused third-party config files.

## Verification Checklist

Before opening a pull request, ensure all checks pass locally:

```bash
./gradlew testDebugUnitTest --stacktrace
./gradlew assembleDebug --stacktrace
```

Add or update unit tests in `app/src/test/java/com/example/` for any new domain calculations, parsers, or repository logic.

## Pull Requests

- Use the repository Pull Request template and link any relevant issue.
- Keep commit messages clear (Conventional Commits such as `feat(dashboard): ...` or `fix(bills): ...` are encouraged).
