# SmartAR Measure (Android starter project)

A camera-based manual calibration ruler for a broad range of Android phones. This is a starter implementation, not an Apple Measure-equivalent AR system.

## Build
1. Install Android Studio (current stable) and Android SDK 35.
2. Open this folder in Android Studio.
3. Allow Gradle sync to finish. Use JDK 17.
4. Connect an Android phone, enable USB debugging, and press Run.
5. To create an APK: Build > Build Bundle(s) / APK(s) > Build APK(s).

## How to use
1. Place a known-length reference (for example, a 10 cm ruler) on the same flat surface as the object.
2. Enter its length in centimetres.
3. Press Calibrate and tap the two ends of the reference.
4. Press Measure and tap the two ends of the target.
5. The app estimates the distance from pixel scale.

## Important limitations
- This implementation does not use ARCore or depth sensing. It is a 2D image-plane estimate.
- The calibration object and measured object must be on the same plane and at effectively the same camera distance. Perspective, lens distortion, camera movement, and inaccurate taps cause errors.
- It cannot reliably measure arbitrary 3D distances, room dimensions, height, or objects at different depths.
- Camera hardware and Android versions vary. Test on multiple devices before release.
- For a true AR mode, integrate ARCore as an optional feature and check Google's certified device list: https://developers.google.com/ar/devices

## Before publishing
Add privacy policy, app icon, screenshots, store listing, crash reporting, accessibility checks, device testing, and Play Console declarations. Do not advertise survey-grade or guaranteed accuracy.
