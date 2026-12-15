![RescueMesh AI — When the signal drops, can the alert survive?](docs/banner.svg)

<div align="center">

**Android 8+** · **Offline prototype** · **Built by Code Alchemists**

<a href="https://github.com/anish326/RescueMesh/raw/refs/heads/main/downloads/RescueMesh-v0.1.apk"><img src="docs/download.svg" width="290" alt="Download RescueMesh v0.1 Android APK"></a>

[Install](#install) · [Try the demo](#try-the-demo) · [Explore the mesh](#explore-the-mesh) · [Build from source](#build-from-source)

</div>

> [!WARNING]
> **Test mode only.** RescueMesh v0.1 saves simulated alerts on your phone. It cannot detect a real crash, send an alert, or contact emergency services.

## Install

Open the [debug APK](downloads/RescueMesh-v0.1.apk) on an Android 8.0 or newer device and follow the Android installer prompts. Launch **RescueMesh** and look for **TEST MODE**.

<details>
<summary><strong>🔐 Verify your download</strong></summary>

Run this in PowerShell from the folder containing your download.

~~~powershell
Get-FileHash .\RescueMesh-v0.1.apk -Algorithm SHA256
~~~

The SHA-256 hash for the published APK is

~~~text
865ED9F3D93830E1DE280CCB1470208C970214340FE105B294F8272A0B78033F
~~~

</details>

## Try the demo

**Can an alert survive an app restart without internet?** Choose a test below. For the offline test, use a spare device in airplane mode.

<details open>
<summary><strong>📵 Test 1 · Save an alert offline</strong></summary>

1. Tap **Save manual test alert**.
2. Open **View details** and note the first eight characters of the alert ID.
3. Close and reopen RescueMesh. Find the same ID in **Offline queue**.

**Pass condition** — The timestamp and ID stay the same. The alert still says **Queued locally**.

</details>

<details>
<summary><strong>⏱️ Test 2 · Beat the 15-second countdown</strong></summary>

Note the queue count, tap **Simulate a crash**, then tap **I'm OK · Cancel test** before time runs out.

**Pass condition** — The queue count stays the same and no new alert appears.

</details>

<details>
<summary><strong>📥 Test 3 · Let the countdown finish</strong></summary>

Tap **Simulate a crash** and keep the app open for 15 seconds. Open the new **Crash simulation** entry.

**Pass condition** — One new entry appears with a unique ID, **Relay pending** and **No receipt**.

To clean up, open **View details** on each test and tap **Delete test**. Restore connectivity if you used airplane mode.

</details>

## Explore the mesh

The long-term goal is to let a nearby participating phone carry an alert until it finds a connection. **The current demo stops at local storage.**

```mermaid
flowchart TD
    A[Simulate a crash] --> B{Cancel within 15 seconds?}
    B -->|Yes| C[Discard test]
    B -->|No| D[(Offline queue)]
    E[Manual test] --> D
    D -. Planned .-> F[Nearby relay phone]
    F -. Internet available .-> G[Backend]
    G -. Receipt .-> H[Delivery status on source phone]
    classDef local fill:#b9f6e4,stroke:#087660,color:#092a31
    classDef future fill:#e9eef5,stroke:#64748b,color:#182b40
    class A,B,C,D,E local
    class F,G,H future
```

| Stage | Available in v0.1 | Planned |
| --- | --- | --- |
| Detect | Manual crash drill | On-device motion analysis and GPS |
| Preserve | SQLite queue with IDs and timestamps | Expiry and duplicate handling |
| Deliver | Inspect pending alerts | Bluetooth or Wi-Fi relay and backend upload |
| Confirm | Inspect receipt status | Return a backend acknowledgement to the sender |

A future receipt would confirm that the server received an alert. Emergency dispatch would require separate confirmation.

## Build from source

<details>
<summary><strong>🛠️ Windows setup and build commands</strong></summary>

Use PowerShell 7, JDK 17 on your PATH, and an Android SDK with platform 36 and Build Tools 36.0.0. Set ANDROID_HOME to your SDK directory.

~~~powershell
git clone https://github.com/anish326/RescueMesh.git
cd RescueMesh
./build.ps1
~~~

The [build script](build.ps1) signs and verifies the APK at **build/RescueMesh.apk**. Keep the generated debug key private. A build signed with a different key cannot update the installed APK in place. Uninstalling the app clears its local test history.

</details>

<details>
<summary><strong>🔎 Explore the source and privacy boundaries</strong></summary>

- [MainActivity.java](app/src/main/java/org/rescuemesh/app/MainActivity.java) handles the countdown, queue and alert details.
- [AndroidManifest.xml](app/src/main/AndroidManifest.xml) declares the launcher and requests no permissions.
- Each local record contains a random ID, creation time and test type. This version collects no location or sensor data.

</details>

Found a problem? [Open a GitHub issue](https://github.com/anish326/RescueMesh/issues/new) with your Android version, the test you ran, and what happened. Leave out personal details and real incident information.
