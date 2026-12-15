# RescueMesh Android 0.1

Local demo only. No emergency communication, sensor detection, GPS, peer relay or server connection.

Build on Windows using PowerShell 7, JDK 17 on PATH and ANDROID_HOME with platform android-36 and build-tools 36.0.0. Run ./build.ps1 from the repository root. The debug APK and local signing key are generated in build/. Keep that key private for upgrades.

Smoke test on Android 8 or later: simulate a crash and cancel before 15 seconds. Verify the queue is unchanged. Repeat and allow the timer to expire with the app open. Save a manual test in airplane mode. Reopen the app and check both entries, their unique IDs and pending status. Delete each using View details.
