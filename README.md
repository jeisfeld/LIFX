# LIFX

LifxTools is an Android app for discovering and controlling LIFX devices on the local network. It uses the LIFX LAN protocol over UDP for discovery and commands. [LIFX LAN protocol reference](https://lan.developer.lifx.com/docs/introduction)

## Build and test

Run these commands from the repository root with JDK 21 and Gradle 9.6.1. For the Android build, install Android SDK Platform 37, set `ANDROID_HOME` to the SDK directory, and accept the SDK licenses. You can also open `LifxTools` in Android Studio and configure the SDK there. The repository has Gradle wrapper scripts and properties, but the wrapper JAR is absent, so the commands below use an installed Gradle distribution.

```sh
gradle -p LifxTools :app:assembleDebug
gradle -p LifxTools :app:assembleRelease
gradle -p LifxTools :app:testDebugUnitTest
gradle -p LifxJava test
```

The debug APK is written to `LifxTools/app/build/outputs/apk/debug/`. Test reports are in `LifxTools/app/build/reports/tests/testDebugUnitTest/` and `LifxJava/build/reports/tests/test/`. Both suites run on the JVM without a device, emulator, or lights. The Android suite covers alarm timing and types, saved scene steps, preferences backup and restore, and serialization of device and animation data. Tests that use Android APIs run under Robolectric on API 35. The Java suite checks LAN packet encoding and decoding, product lookup, and extended multizone support.

Release builds use R8 to optimize, shrink, and obfuscate code and remove unused resources. The unsigned APK is in `LifxTools/app/build/outputs/apk/release/`. Keep the matching `LifxTools/app/build/outputs/mapping/release/mapping.txt` with each signed release so stack traces can be retraced. Test the signed release on a device with the local-network checks below and verify that navigation, saved presets, and animation dialogs still work.

For Google Play, build the release AAB with `gradle -p LifxTools :app:bundleRelease`. The bundle includes native function symbols when its native libraries provide them. Builds without native libraries have no native symbols to upload. To resolve a warning for an older version code, use symbols that match the native binaries in that exact release.

## Android app

- [MainActivity](LifxTools/app/src/main/java/de/jeisfeld/lifx/app/MainActivity.java) hosts navigation and requests local network access where required. On Android 17 (API 37) and later, LAN operations require the runtime `ACCESS_LOCAL_NETWORK` permission. The app checks it at UI and background service entry points.
- The `home` package contains the device list and view models. The `managedevices` package runs discovery and maintains the saved device registry, keyed by local IDs with a MAC address lookup. The registry persists device metadata, including the numeric product ID, through `PreferenceUtil` and Android shared preferences.
- The `storedcolors`, `scenes`, and `alarms` packages manage presets and sequences. `AlarmReceiver` schedules or dispatches alarm work, and `BootReceiver` restores schedules after boot or an app update. Alarm and animation execution use connected-device foreground services.
- The Android build includes the shared sources in `LifxJava/src` directly. The Android implementations of the `de.jeisfeld.lifx.os` adapters connect shared code to the app's logging, platform helpers, and device registry.

### Check on a local network

Install the debug APK on a phone on the same local network as a provisioned LIFX device. Grant local network access if prompted, run discovery in device management, and verify that the device appears with the expected product and controls. Try switching power and, for compatible lights, changing brightness and color. For a multizone or matrix light, try a zone or tile preset. Schedule a short alarm and verify its sequence with the app backgrounded. On API 37 or later, also verify discovery after denying and then granting local network access. If discovery returns no devices, check whether guest Wi-Fi or client isolation blocks UDP broadcasts to port 56700.

## LifxJava

The reusable Java code lives in [LifxJava/src](LifxJava/src). A desktop JVM build pairs it with the platform implementations in [LifxJava/srcWin](LifxJava/srcWin). Run `gradle -p LifxJava jar` to build `LifxJava/build/libs/LifxJava.jar` for another Java project. Run discovery and device commands off the UI thread in applications with a GUI, since the LAN calls wait for datagrams and may retry.

```java
import de.jeisfeld.lifx.lan.Device;
import de.jeisfeld.lifx.lan.LifxLan;

// In a method that handles or declares IOException
for (Device device : LifxLan.getInstance().getDevices(true)) {
    System.out.println(device.getTargetAddress() + " " + device.getProduct());
}
```

Discovery broadcasts `GetService` on UDP port 56700. Each `StateService` response provides the endpoint for a `GetVersion` request. The product capabilities in `StateVersion` select the `Device`, `Light`, `MultiZoneLight`, or `TileChain` implementation. `LifxLanConnection` handles datagrams and retries. The `lan.message` package encodes and decodes the 36-byte LAN header and message payloads in little-endian order. `lan.type.Color` represents hue, saturation, brightness, and Kelvin as the protocol's four 16-bit fields.

### Update the product catalog

[Product.java](LifxJava/src/de/jeisfeld/lifx/lan/type/Product.java) indexes LIFX vendor 1 products by numeric ID. Use `products.json` as catalog data and merge vendor defaults with each product's base features. Preserve existing enum names when display names change, since Java callers can reference the constants by name. A missing temperature range marks a non-light in this catalog and maps to zero Kelvin bounds. Unknown IDs return `Product.UNKNOWN`.

The enum exposes one temperature range per product, using the latest range from firmware upgrades where available. PIDs 32 and 38 retain their firmware build-date cutoff for extended multizone commands. Other products use the catalog's base extended multizone flag. The enum covers the capabilities used by the current Java model. Catalog fields such as uplight coordinates and individual relay support have no corresponding enum property.
