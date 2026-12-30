# Cadence-Extension

**Cadence-Extension** is an Android ride extension for XCADEY bike computers. It shows live pedaling metrics and separates time spent pedaling from time spent coasting while a ride is in progress. The Android application ID is `com.cgasper79.xcadey.cadencia`.

The extension provides:

- Pedaling percentage and total pedaling time
- Coasting percentage and total coasting time
- Current cadence
- Current and average speed
- Estimated average cadence
- Pedal stroke count
- Ride distance and elapsed time
- Automatic light and dark themes

## Requirements

- An XCADEY bike computer and the XCADEY bike computer Android app
- Android with the XCADEY bike computer app installed
- Live ride data permission
- FIT permission
- A cadence and/or power source is recommended for accurate measurements

## Installation

### Build and download a signed APK

1. Configure the signing secrets described below.
2. Open the repository's **Actions** tab and select **APK**.
3. Choose **Run workflow**. This workflow is manually triggered.
4. When the run succeeds, download the `pedaleo-apk` artifact and extract it.
5. Install the APK on the Android device.

Using ADB, from the directory containing the extracted APK:

```bash
adb install -r app-release.apk
```

The workflow builds a signed release APK. Its `versionCode` is generated from the GitHub Actions run number; the app's `versionName` is `1.0.0`. Keep using the same signing key for every update to an installed copy of the app. Android will reject an update signed with a different key; uninstalling first removes the app's local data.

### Build locally

The project uses Android Gradle Plugin 8.11.1, Gradle 8.13, Java 17, Android SDK 36, and the XCADEY SDK. This repository does not include a Gradle wrapper. The XCADEY SDK checkout provides the wrapper used for local builds and by GitHub Actions.

#### 1. Install the local prerequisites

- Install **Android Studio** and **Git**.
- In Android Studio's **SDK Manager**, install **Android SDK Platform 36** and the Android SDK build tools recommended by Android Studio.
- In **Settings/Preferences → Build, Execution, Deployment → Build Tools → Gradle**, set **Gradle JDK** to Android Studio's embedded JDK 17 (or another JDK 17 installation).
- Install Gradle 8.13 if you want Android Studio to sync the project directly. In the same Gradle settings, choose a local Gradle 8.13 installation because this repository has no wrapper.

#### 2. Clone the app and the matching XCADEY SDK

Clone both repositories into sibling folders. The SDK commit is pinned to the same revision used by the APK workflow:

```bash
mkdir -p ~/AndroidStudioProjects/cadencia-work
cd ~/AndroidStudioProjects/cadencia-work
git clone https://github.com/cgasper79/Cadencia-Xcadey-Extension.git
git clone https://github.com/XCADEY-Studio/xcadey-sdk.git sdk-src
cd sdk-src
git checkout 5d8cb8ff14b02817c9eb36572a5ce48ce0b500dc
./gradlew :sdk:publishReleasePublicationToDeveloperBundleRepository
```

The final command publishes the SDK to `sdk-src/sdk/build/developer-maven`. On Windows, use Git Bash for these commands, or run the equivalent commands in PowerShell with the SDK's `gradlew.bat`.

#### 3. Configure the local SDK repository path

Gradle needs the SDK repository path during project sync as well as builds. Add this property to your **user-level** Gradle properties file, not to a committed project file:

```properties
xcadeySdkRepository=/absolute/path/to/cadencia-work/sdk-src/sdk/build/developer-maven
```

On macOS/Linux the file is `~/.gradle/gradle.properties`; on Windows it is `%USERPROFILE%\.gradle\gradle.properties`. Replace the example with the absolute path on your machine. Create the `.gradle` directory and the file if they do not exist. Keep this local property file out of Git.

#### 4. Open and sync the app in Android Studio

1. In Android Studio, choose **Open** and select the `Cadencia-Xcadey-Extension` folder you cloned (the folder containing `settings.gradle.kts`).
2. If prompted to trust the project, trust it and allow Gradle sync to finish.
3. If Android Studio asks for a Gradle distribution, select the local Gradle 8.13 installation and confirm that **Gradle JDK** is set to Java 17.
4. If Android SDK 36 is missing, install it from the SDK Manager and run **Sync Project with Gradle Files** again.

#### 5. Build the APK

To create a debug APK in Android Studio, select **Build → Build Bundle(s) / APK(s) → Build APK(s)**. The output is `build/outputs/apk/debug/app-debug.apk`.

Alternatively, build from a terminal in the app project directory, replacing the SDK path with your local absolute path:

```bash
../sdk-src/gradlew -p "$PWD" \
  -PxcadeySdkRepository="$HOME/AndroidStudioProjects/cadencia-work/sdk-src/sdk/build/developer-maven" \
  assembleDebug
```

Install the debug APK on a connected device with:

```bash
adb install -r build/outputs/apk/debug/app-debug.apk
```

Debug builds use Android's debug signing key and are for local testing. To create a signed release APK, first create a release keystore and configure the four signing environment variables described below, then replace `assembleDebug` with `assembleRelease`. The release APK is written to `build/outputs/apk/release/`.

## Configure the signing key for GitHub Actions

Android signing uses a keystore file containing a private key and its certificate. Create a dedicated release keystore locally; `keytool` will prompt for passwords:

```bash
keytool -genkeypair -v \
  -keystore release-keystore.jks \
  -alias cadencia-release \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000
```

Back up the keystore and its passwords securely. Anyone with the keystore and passwords can sign app updates. Do not commit the keystore, put it in the repository, or share it publicly. Losing it means you cannot publish updates that Android accepts as updates to installations signed with that key.

Add these **repository secrets** under **Settings → Secrets and variables → Actions**:

| Secret | Value |
| --- | --- |
| `ANDROID_KEYSTORE_BASE64` | Base64-encoded contents of `release-keystore.jks` |
| `ANDROID_KEYSTORE_PASSWORD` | Keystore password |
| `ANDROID_KEY_ALIAS` | Alias used when creating the key (for example, `cadencia-release`) |
| `ANDROID_KEY_PASSWORD` | Password for the key |

Encode the keystore without adding line breaks, then paste the output as the secret value:

```bash
base64 -w 0 release-keystore.jks
```

On macOS, use `base64 < release-keystore.jks | tr -d '\n'`. Base64 is an encoding, not encryption; only store the result in GitHub Actions secrets, not in source files or workflow YAML. The workflow decodes it into a temporary runner file, uses the four secrets to sign the release APK, and removes the keystore file when the job finishes.

The Gradle release signing configuration reads `ANDROID_KEYSTORE_PATH`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, and `ANDROID_KEY_PASSWORD` from the environment. The GitHub Actions workflow sets these values from the secrets above. Setting secrets alone does not publish an APK: you must manually run the **APK** workflow.

For a local signed release build, set those four environment variables to point to your local keystore and use `assembleRelease`. Never put real passwords in committed files or share them in logs.

## Enable the extension

1. Open **Cadence-Extension** on the Android device.
2. Tap the button to open the XCADEY extension settings.
3. Enable the extension.
4. Grant both **Live Ride** and **FIT** permissions.

The extension does not accumulate ride time unless both required permissions are granted.

## Add the data field

1. Open **Data Pages** in the XCADEY app.
2. Select the **Pedaleo a pantalla completa** layout.
3. Add the **Eficiencia de pedaleo** field.

The data field scales automatically to fit the available screen area.

## How measurements work

The extension tracks elapsed time in the following categories:

- **Pedaling:** cadence is at least 20 RPM and power is not reported as zero.
- **Coasting:** the rider is moving above 0.8 m/s (about 3 km/h), but no effective pedaling is detected.
- **Stopped:** time below the minimum speed is not added to pedaling or coasting totals.

If cadence and power data are missing, the missing-data state is preserved. Estimated pedal strokes are calculated from cadence and pedaling time.

Time gaps longer than five seconds are ignored so that the tracker does not invent ride data after a disconnected sensor or interrupted metric stream.

## Project structure

- `src/main/java/com/example/pedaleo/RideExtension.java` - XCADEY extension and data-field rendering
- `src/main/java/com/example/pedaleo/Tracker.java` - Pedaling, coasting, and stroke calculations
- `src/main/java/com/example/pedaleo/SetupActivity.java` - Permission and extension settings launcher
- `src/main/res/xml/extension_info.xml` - XCADEY metadata, permissions, and field declarations
- `src/main/res/layout/field.xml` - Full-screen data-field layout
- `.github/workflows/apk.yml` - APK build workflow
