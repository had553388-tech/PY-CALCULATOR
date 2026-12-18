# PY CALCULATOR

A native Android scientific calculator by HAIDER TEAM.

## Platform
- Android phones (minimum Android 6.0 / API 23)
- Kotlin + Android SDK
- Offline operation; no network permission is requested
- Gradle build pipeline produces a debug APK

## Features implemented
- Dark navy and blue interface
- Basic arithmetic and scientific functions
- Trigonometric functions use degrees
- Constants: pi and e
- Factorial, square root, logarithms and inverse trigonometry
- Local calculation history saved on the device
- Tap a history item to reuse its expression
- Previous answer (Ans)

## Build
The GitHub Actions workflow `.github/workflows/build-android.yml` builds the APK with Gradle.
The debug APK is uploaded as the workflow artifact `PY-CALCULATOR-Android-APK`.

## Project layout
- `app/`: native Android application
- `app/src/main/java/com/haiderteam/pycalculator/`: Kotlin app and calculator engine
- `settings.gradle.kts`, `build.gradle.kts`: Gradle configuration

Legacy Python/Kivy files are retained in the repository for reference and are not used by the new native Android build.
