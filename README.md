# Alpha Control

Android app built with Kotlin and Jetpack Compose.

## Implemented in v1.1
- Live local IPv4/gateway information from the connected Wi-Fi network.
- LAN reachability scan using ICMP reachability and common local service ports.
- Device IP display and MAC address lookup from Android's ARP cache when available.
- Open the router administration page in the browser.
- White and purple interface.

## Important limitations
A LAN scan only finds devices that respond to probes. It is not guaranteed to show every connected client, and Android may not expose every MAC address. Router-level pause, disconnect, and restore are not implemented: the exact Airtel router model and a supported management interface/API must first be identified and verified. Do not treat a discovered device as blocked.

Permanent blocking is out of scope. Future restrictions must be temporary and reversible with an explicit restore action.

## Build
GitHub Actions builds the debug APK as artifact **Alpha-Control-debug-APK**.

Application ID: `com.alpha.control`
Minimum Android: 8.0 (API 26)
