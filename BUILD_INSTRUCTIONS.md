# Build Instructions

## Requirements

- **JDK**: Java 11 or Java 17
- **Android SDK**: `compileSdk` 36, `minSdk` 24, `targetSdk` 36
- **Gradle**: Uses the pinned Gradle Wrapper (`gradle/wrapper/gradle-wrapper.properties`)
- **Network**: Maven Central and Google Maven repositories for resolving standard AndroidX and Kotlin dependencies on first build (no private repositories, no API keys, no paid SDKs required).

## Build Commands

### Linux / macOS

```bash
./gradlew assembleDebug
```

### Windows

```bat
gradlew.bat assembleDebug
```

The debug APK is generated at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Run Local JVM & Robolectric Tests

```bash
./gradlew :app:testDebugUnitTest
```
