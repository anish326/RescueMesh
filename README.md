![RescueMesh AI — Zero bars. One alert. How far could it travel?](docs/banner.svg)

<div align="center">

**Android 8+**　 •　 **v0.1**　 •　 **Offline demo**　 •　 **No account required**

<a href="https://github.com/anish326/RescueMesh/raw/refs/heads/main/downloads/RescueMesh-v0.1.apk"><img src="docs/download.svg" width="290" alt="Download RescueMesh v0.1 Android APK"></a>

[Install guide](#install)　·　[Play the drill](#the-15-second-challenge)　·　[Follow an alert](#the-mountain-pass)　·　[Under the hood](#inside-an-alert)　·　[Build it](#build-from-source)

</div>

> [!WARNING]
> **For practice only.** This prototype saves test alerts on your phone. It cannot detect a crash, contact another device or summon help. Never rely on it in an emergency.

## The mountain pass

It’s dusk. A car has gone off the road just beyond a bend. The nearest cell tower is on the other side of the ridge. A bus passes the bend, then climbs toward a town with coverage.

**What if the bus could carry an alert across that gap?**

That’s the idea behind RescueMesh. A nearby phone running the app could pick up a copy, hold it while offline and forward it when service returns. The first question we can test today is smaller. **Can the original phone hold on to the alert even after you close the app?**

## The 15-second challenge

[Install the demo](#install), open it while stationary and note the number beside **Offline queue**. You can also play along here by guessing each outcome before opening it.

![Illustrated app preview showing a test alert, the cancellation countdown and the saved queue entry](docs/drill.svg)

*Illustrated preview of the three steps. The sample ID and time are fictional.*

Tap **Simulate a crash**. The countdown starts. Pick your move.

<details>
<summary><strong>🟢 A · I’m OK! Cancel with a second to spare.</strong></summary>

**Queue change → 0**

Tap **I'm OK · Cancel test** before the countdown ends. You return to the home screen. The app stops the timer before it writes a record, so there’s nothing to delete.

Try waiting another few seconds. If a new entry appears after you cancelled, [report the bug](https://github.com/anish326/RescueMesh/issues/new).

</details>

<details>
<summary><strong>🟠 B · Hands off. Let all 15 seconds pass.</strong></summary>

**Queue change → +1**

Keep the app open until the timer finishes. Look for **Crash simulation** at the top of the queue and tap **View details**.

The app created a unique ID and saved the time. **Relay pending** and **No receipt** are expected. Nothing left the device.

</details>

<details>
<summary><strong>🔵 C · Skip the wait. Tap Save test now.</strong></summary>

**Queue change → +1 immediately**

The app stops the timer and saves one **Crash simulation**. Wait until the original countdown would have ended. You should still have just one new entry.

**Bonus question** — What if you choose **Save manual test alert** from the home screen instead? It also saves immediately, but the record is labelled **Manual test**.

</details>

### 🕵️ Bonus round — The disappearing signal

Use a spare test phone in airplane mode. Give yourself one point for each check.

| Points | Your move | What counts as a win |
| :---: | --- | --- |
| +1 | Save two manual test alerts in quick succession. | Both appear with different IDs. |
| +1 | Note the newest ID, close the app and reopen it. | The same ID and timestamp are still there. |
| +1 | Open **View details** and delete that test. | The other record stays put. |

**3/3?** You’ve tested unique IDs, offline storage and selective deletion. Remove any remaining test records through **View details → Delete test**, then restore connectivity.

<details>
<summary><strong>🧩 Plot twist — Does switching Wi-Fi back on send the queued alerts?</strong></summary>

**No.** Version 0.1 has no upload service or peer connection. Restoring connectivity leaves every saved test on the phone. A future version would need a working delivery path and a way to verify receipt.

</details>

## Beyond the bend

Here’s how the proposed network would handle that mountain road. Imagine each participating phone as a temporary mailbox.

```mermaid
sequenceDiagram
    participant A as Car phone
    participant B as Bus phone
    participant C as Server
    Note over A: Save alert locally (available today)
    Note over A,C: Proposed relay below
    A-->>B: Pass a copy over a nearby link
    Note over B: Carry it across the ridge
    B-->>C: Forward when online
    C-->>B: Return receipt for this ID
    B-->>A: Share receipt if a return path opens
```

<details>
<summary><strong>🚌 What if the bus never meets the car again?</strong></summary>

The server might receive the alert while the original phone still shows **pending**. A receipt needs its own route back. Another participating phone could carry it, or the original phone could check directly once it reconnects.

This is why a missing receipt alone can’t tell us whether delivery failed.

</details>

<details>
<summary><strong>🚙 What if three passing phones deliver the same alert?</strong></summary>

The proposed design would keep the original alert ID on every copy. The server could use that ID to recognise repeats and return the same receipt. Copies would also need an expiry time so old alerts stop circulating.

Today, the app generates the ID. Copying, expiry and server-side duplicate handling are future work.

</details>

<details>
<summary><strong>🤖 Where does AI fit in?</strong></summary>

The planned detector would look for motion and speed patterns that suggest a crash. A phone dropped onto a seat and a hard stop can both produce sudden movement, so a useful test would check how often the detector confuses them.

The countdown gives someone a chance to cancel a false alarm. In v0.1 you trigger it yourself. There is no trained model, background monitoring or sensor collection in this APK.

</details>

## Inside an alert

Open **View details** on any saved test. Here’s how to read it.

| What you see | What it means |
| --- | --- |
| **Crash simulation** or **Manual test** | Which action created the record. |
| **ID** | A random UUID. The queue shows its first eight characters so you can spot it quickly. |
| **Date and time** | When the app saved the record, displayed using the phone’s local time settings. |
| **Saved on this phone** | The app wrote the record to its local SQLite database. |
| **Relay pending** | The demo has no relay connection. It isn’t searching for nearby phones. |
| **No receipt** | No backend has acknowledged the alert. Even a future server receipt would only confirm delivery to the server. |

**Privacy check** — The database stores just three fields per test. The ID, save time and test type are stored locally. The status lines are fixed text in this version. The app requests no Android permissions.

## Where we’re headed

| Milestone | Progress | How we’d test it |
| --- | --- | --- |
| 01 · Preserve | 🟢 Available to try | Reopen the app offline and find the same alert. |
| 02 · Relay | ⚪ Planned | Two offline phones exchange a test record with the same ID. |
| 03 · Deliver | ⚪ Planned | A relay reconnects and the server records one incident despite duplicate copies. |
| 04 · Confirm | ⚪ Planned | The source matches a returned receipt to the right alert. |
| 05 · Detect | ⚪ Planned | Evaluate detection on labelled motion data and measure missed events and false alarms. |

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

---

<div align="center">

**Built by Code Alchemists**<br>
Saanvi Belede Naga · Erukulla Anish

[Back to the story ↑](#the-mountain-pass)　·　[Try another route](#the-15-second-challenge)　·　[Browse the code](app/src/main)

</div>
