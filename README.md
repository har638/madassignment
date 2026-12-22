# CS-330 Assignment 3: Android (Kotlin + XML)

One small app per question, all using the default Android Studio "new project" (Material 3) theme.

| Q | Module / APK    | What it shows                               | Screenshots  |
|---|-----------------|---------------------------------------------|--------------|
| 1 | `q1menu`        | Popup menu with a submenu                   | `q1-*.png`   |
| 2 | `q2list`        | Simple list using `ArrayAdapter`            | `q2-list.png`|
| 3 | `q3sharedprefs` | SharedPreferences Create/Read/Update/Delete | `q3-*.png`   |
| 4 | `q4lifecycle`   | Activity lifecycle, with `Log.d` in every callback (tag `Lifecycle`) | Your Logcat screenshot |
| 5 | `q5retrofit`    | Web service call with Retrofit (needs internet) | `q5-retrofit-users.png` |

- **Answers to hand-write:** [`MAD_Assignment3_Solution.pdf`](MAD_Assignment3_Solution.pdf)
- **Result screenshots:** [`screenshots/`](screenshots/), taken on an Android 15 emulator

## Download the APKs
1. Open the **Actions** tab → latest **Build APKs** run.
2. Under **Artifacts**, click `q1menu.apk`, `q2list.apk`, ... (you must be logged in to GitHub).
3. Install on your phone (allow "Install unknown apps" if asked).

## Run in Android Studio
Open this folder (Android Studio **Panda 2 / 2025.3.2 or newer**), then pick `q1menu`, `q2list`, etc.
from the run-configuration drop-down and press ▶.

## Logcat screenshot for Q4
1. Run `q4lifecycle` from Android Studio (or install the APK on a phone connected with USB debugging).
2. Open **Logcat** (View → Tool Windows → Logcat) and type `tag:Lifecycle` in the filter box.
3. Press Home, reopen the app, then rotate the phone. You'll see `onCreate`, `onStart`, `onResume`,
   `onPause`, `onStop`, `onRestart` and `onDestroy`.
