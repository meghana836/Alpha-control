# Alpha Control

Android app foundation built with Kotlin and Jetpack Compose.

## Current status
- Premium white and purple Android interface.
- Network, Devices, Security, and Settings tabs.
- Airtel Xstream Fiber gateway details and reference device list.
- GitHub Actions workflow to build a debug APK.

## Important limitations
The device names shown in the app are reference entries from the user's router screenshots, not live-discovered devices. Router-level pause, disconnect, and restore operations are not implemented because the Airtel router management interface/API has not yet been verified. The app must not claim a device is blocked unless the router confirms the operation.

All future restrictions must be temporary and reversible, with a restore/reconnect control. Permanent blocking is out of scope.

## Build
Open this repository in Android Studio, or run the GitHub Actions workflow named **Build Android APK**. The debug APK is uploaded as the artifact **Alpha-Control-debug-APK** when the workflow succeeds.

Application ID: `com.alpha.control`
Minimum Android: 8.0 (API 26)
Target SDK: 35