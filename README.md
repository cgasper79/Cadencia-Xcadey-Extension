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

The project uses Gradle, Android SDK 36, Java 17, and the XCADEY SDK. Publish the XCADEY SDK to a local Maven repository first, as shown in `.github/workflows/apk.yml`. Then build a debug APK with `assembleDebug`, or configure the signing environment variables below and build a signed release APK with `assembleRelease`.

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
