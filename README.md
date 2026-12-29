# Cadence-Extension

**Cadence-Extension** is an Android ride extension for XCADEY bike computers. It shows live pedaling metrics and separates time spent pedaling from time spent coasting while a ride is in progress.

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

- An XCADEY bike computer running the XCADEY app
- Android with the XCADEY bike computer app installed
- Live ride data permission
- FIT permission
- A cadence and/or power source is recommended for accurate measurements

## Installation

### Download a prebuilt APK

1. Push this repository to GitHub.
2. Open the **Actions** tab.
3. Run or select the latest **APK** workflow.
4. Download the `pedaleo-apk` artifact.
5. Extract the APK and install it on the Android device.

Using ADB:

```bash
adb install -r *.apk
```

If Android reports a signature conflict, uninstall the previous version before installing the new one.

### Build locally

The project uses Gradle, Android SDK 36, Java 17, and the XCADEY SDK. The SDK source must be published to a local Maven repository before the Android app can be built.

The GitHub Actions workflow shows the complete build process:

1. Check out this repository.
2. Check out the XCADEY SDK at the commit used by the workflow.
3. Publish the SDK locally.
4. Build the debug APK with `assembleDebug`.

## Enable the extension

1. Open **Cadence-Extension** or **Pedaleo Real** on the Android device.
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
