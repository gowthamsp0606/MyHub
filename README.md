# MyHub

**A private, 100% offline personal life-management Android app** built with **Kotlin**, **Jetpack Compose**, **Material 3**, and **Room**.

MyHub brings tasks, habits, workouts, focus sessions, offline ambient soundscapes, notes, expenses, planning, digital wellbeing, home screen widgets, and analytics together into one fast, distraction-free hub — **with zero `INTERNET` permission**, no cloud sync, no ads, and no telemetry. All data stays locally on your device.

![Kotlin](https://img.shields.io/badge/Kotlin-2.3.20-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-BOM%202026.03.01-4285F4?logo=jetpackcompose&logoColor=white)
![Material 3](https://img.shields.io/badge/Material%203-Sage%20%26%20Emerald-2F8F6B)
![Room](https://img.shields.io/badge/Room-2.8.5%20(Schema%20v5)-4CAF50)
![Android](https://img.shields.io/badge/Min%20SDK-29%20%7C%20Target%20SDK-36-3DDC84?logo=android&logoColor=white)
![Offline](https://img.shields.io/badge/Network-100%25%20Offline%20(No%20INTERNET)-0B2A1F)

---

## Download APK

Get the optimized, R8-minified, resource-shrunk APK (~6.0 MB) directly from the latest GitHub Release:

- **[Download MyHub-final.apk (v1.0)](https://github.com/gowthamsp0606/MyHub/releases/download/v1.0/MyHub-final.apk)**
- Browse all releases: **[Releases Page](https://github.com/gowthamsp0606/MyHub/releases)**

> Built from the `perf` build variant (`isMinifyEnabled = true`, `isShrinkResources = true`, Android 10+ / API 29+). Sideload directly on your phone and follow the [Xiaomi / HyperOS / MIUI Device Setup](#xiaomi--hyperos--miui-device-setup) below for reliable alarms.

---

## Key Highlights

- **100% Offline by Design** — Does not declare `android.permission.INTERNET`. No analytics SDKs, no network libraries, no runtime font downloads.
- **Material 3 Expressive Design System** — Custom sage/emerald palette across Light, Dark, and true **AMOLED Black** (`#000000` background with `#0F1512` elevated cards), optional Material You dynamic color, and bundled **Plus Jakarta Sans** typography.
- **Battery-Killer Resilient** — Engineered for aggressive OEM task killers (Xiaomi HyperOS / MIUI, Redmi, Poco) with exact alarms (`AlarmManager`), `BOOT_COMPLETED` / `MY_PACKAGE_REPLACED` rescheduling, and an in-app reliability setup guide.
- **Safe Schema Migrations** — Room database (`exportSchema = true`, version `5`, 19 entities) with real incremental migrations (`1 → 2 → 3 → 4 → 5`) and automated Robolectric migration verification. No destructive fallbacks.
- **Global Crash Recovery** — Uncaught exceptions are captured locally so the app can recover with a themed error screen offering copy-to-clipboard and restart actions instead of silent crash loops.

---

## Features

### 1. Today Dashboard
- Time-of-day greeting, date header, daily reflection quote, and live day-progress bar.
- **1-Tap Quick Actions:** Add a task directly, log `+250 ml` water, jump to notes, or toggle offline ambient audio.
- **Live Filter Chips:** Filter dashboard cards by `All`, `Tasks`, `Habits`, `Gym`, or `Focus`.
- **Smart Hero Card:** Displays today's workout routine — or automatically switches to a live **Resume Workout** state when a session is active.
- **Daily Water & Mood Trackers:** Circular hydration progress ring (`+250 ml`, `+500 ml`, undo) and 1-tap 5-level emoji mood check-in.

### 2. Tasks & Smart Reminders
- Priority levels, categories, notes, and recurring schedules (Daily, Weekly, Monthly) that automatically schedule the next occurrence upon completion.
- Interactive filter pills (`All`, `Today`, `Pending`, `Overdue` with live counter badge, and `Completed`).
- Exact-alarm notifications (`POST_NOTIFICATIONS` + `SCHEDULE_EXACT_ALARM`) with **Done** and **Snooze 10 min** notification actions, plus automatic reboot rescheduling.
- Long-press launcher shortcuts for instant **New Task** and **New Note** creation.

### 3. Habits & Streaks
- Custom habits with icons, color tags, scheduled weekdays bitmask, and daily exact-alarm reminders.
- Computed streak engine (`HabitStreakCalculator`) supporting current streak, best streak, scheduled-day awareness, and optional weekly freeze-day protection.
- Calendar heatmap and completion progress rings synced to the Today dashboard.

### 4. Gym & Workout Tracker
- **81 bundled exercises** (`assets/exercises.json`) organized by muscle group and equipment, with search, muscle filters, and custom exercise creation.
- Workout routines (`Push/Pull/Legs`, `Upper/Lower`, etc.) with ordered exercises and target sets/reps.
- Live active workout logger with continuous Room persistence (survives process death), warm-up/set tracking, rest timer notifications with exact-alarm completion alerts, Epley estimated 1RM (`weight * (1 + reps / 30)`), PR tracking, volume stats, plate calculator, and body metric logs.

### 5. Focus (Pomodoro) & Offline Ambient Soundscapes
- Configurable Pomodoro countdown timer (`15m`, `25m`, `45m`, `60m`) with category tags (`Deep Work`, `Study`, `Coding`, `Reading`) and focus session logging.
- **Real-Time Synthesized Ambient Audio Engine (`AmbientSoundManager`):** Generates 5 loop-free offline soundscapes via `AudioTrack` PCM synthesis — no bundled audio bloat or internet required:
  - **Calm Rain & Drizzle**
  - **Deep Brown Noise**
  - **Rolling Ocean Surf**
  - **Cozy Campfire**
  - **432Hz Alpha Calm** (4 Hz binaural beat)
- Persistent floating mini-player above the bottom bar and expandable Now Playing dialog accessible from any screen.

### 6. Notes, Daily Journal, Expenses & Planning
- **Notes & Quick Capture:** Searchable, color-tagged notes with pin-to-top, undoable delete, and 1-tap conversion to tasks.
- **Daily Journal:** Private, searchable offline journal entries.
- **Expense Tracker:** Track spending in `₹ INR` across categories (`Food`, `Travel`, `Bills`, `Shop`, `Health`) with a monthly budget progress bar.
- **Planning & Schedules:** Event/exam countdowns with days-remaining badges and a weekly timetable view.

### 7. Digital Wellbeing, Reports, Widgets & Backup
- **Digital Wellbeing:** Uses Android `UsageStatsManager` (`queryEvents`) to calculate today's screen time, 7-day usage trends, and per-app breakdown with clear permission onboarding.
- **Analytics & Reports:** Weekly/monthly summaries across tasks, habits, workouts, hydration, expenses, and mood.
- **Home Screen Widgets:**
  - **MyHub Today Widget** (`TodaySummaryWidgetProvider`) — live summary of tasks, habits, and water intake.
  - **MyHub Quick Actions Widget** (`QuickAddWidgetProvider`) — 1-tap shortcuts to add a task, note, water, or expense.
- **100% Offline JSON Vault Backup:** Export and restore all database tables into a single versioned JSON file using Android's Storage Access Framework (no storage permissions required).

---

## Architecture & Tech Stack

MyHub follows **Single-Activity MVVM** with clean separation across UI, domain logic, repositories, and Room DAOs using **manual dependency injection** (`AppContainer`) for fast incremental builds.

| Layer / Component | Technology |
| :--- | :--- |
| **Language** | Kotlin `2.3.20` (JVM 17) |
| **UI Toolkit** | Jetpack Compose (`BOM 2026.03.01`), Material 3, Navigation Compose `2.8.9` |
| **Persistence** | Room `2.8.5` (KSP `2.3.13`), Jetpack DataStore Preferences `1.1.3` |
| **Concurrency** | Kotlin Coroutines & Flow (`StateFlow` + `stateIn(WhileSubscribed(5000))`) |
| **Typography** | Bundled Plus Jakarta Sans (`res/font/plus_jakarta_sans*.ttf`) |
| **Background / Alarms** | `AlarmManager` exact alarms, `BroadcastReceiver`, `AppWidgetProvider` |
| **Testing** | JUnit 4, `kotlinx-coroutines-test`, `androidx.room:room-testing`, Robolectric `4.14.1` |

### Project Structure

```text
app/src/main/kotlin/com/gowth/myhub/
├── backup/          # SAF JSON export/import vault (BackupManager)
├── data/
│   ├── database/    # AppDatabase (v5), DAOs, and migrations 1->2->3->4->5
│   ├── model/       # 19 Room entities (Task, Note, Habit, Gym, HubEntities)
│   ├── preferences/ # DataStore theme & appearance settings
│   └── repository/  # Repository interfaces & Room-backed implementations
├── di/              # Manual DI container (AppContainer)
├── domain/          # Pure logic (HabitStreakCalculator, GymMath)
├── music/           # Real-time PCM AmbientSoundManager & MusicManager
├── reminder/        # Exact-alarm schedulers, BootReceiver, notification action receivers
├── ui/              # Compose screens, ViewModels, shared design system components & theme
├── util/            # Global uncaught-exception handler (CrashHandler)
├── wellbeing/       # UsageStatsManager screen-time analytics (WellbeingManager)
└── widget/          # Home screen AppWidgetProviders (Today Summary & Quick Actions)
```

---

## Permissions Manifest Audit

MyHub strictly avoids `android.permission.INTERNET`. Every declared permission serves a local, on-device feature:

| Permission | Reason |
| :--- | :--- |
| `POST_NOTIFICATIONS` | Show task, habit, and workout rest-timer alerts on Android 13+ |
| `SCHEDULE_EXACT_ALARM` | Fire task, habit, and rest-timer alarms precisely at scheduled times |
| `RECEIVE_BOOT_COMPLETED` | Reschedule pending alarms after device reboot or app update |
| `VIBRATE` | Haptic feedback and alarm/rest-timer vibration |
| `PACKAGE_USAGE_STATS` | Optional user-granted permission for Digital Wellbeing screen-time analytics |

---

## Building & Running Locally

### Prerequisites
- JDK 17
- Android SDK (Platform 36 installed)

### Gradle Commands (Windows PowerShell)

```powershell
# Run all unit tests & Room database migration tests (v1 -> v5)
.\gradlew.bat test

# Build debug APK
.\gradlew.bat assembleDebug

# Build R8-minified, resource-shrunk performance APK (debug-signed for fast sideloading)
.\gradlew.bat assemblePerf
```

Output locations:
- Debug APK: `app\build\outputs\apk\debug\app-debug.apk`
- Perf APK: `app\build\outputs\apk\perf\app-perf.apk`

### Signed Release Builds

Release builds (`assembleRelease`) strictly require a release keystore and intentionally fail if signing configuration is missing (debug key fallback is disabled).

1. Generate a keystore once with `keytool`:
   ```powershell
   keytool -genkey -v -keystore release.jks -keyalg RSA -keysize 2048 -validity 10000 -alias myhub-release
   ```
2. Add your credentials to `local.properties` (git-ignored):
   ```properties
   KEYSTORE_PATH=release.jks
   KEYSTORE_PASSWORD=your_keystore_password
   KEY_ALIAS=myhub-release
   KEY_PASSWORD=your_key_password
   ```
3. Build the signed release APK:
   ```powershell
   .\gradlew.bat assembleRelease
   ```

#### GitHub Actions CI
The workflow at [.github/workflows/build-apk.yml](.github/workflows/build-apk.yml) runs unit tests and builds a signed release APK on pushes to `main`/`master`. Configure these 4 repository secrets under **Settings > Secrets and variables > Actions**:
- `RELEASE_KEYSTORE_BASE64`
- `RELEASE_KEYSTORE_PASSWORD`
- `RELEASE_KEY_ALIAS`
- `RELEASE_KEY_PASSWORD`

---

## Xiaomi / HyperOS / MIUI Device Setup

For reliable exact-alarm reminders on Xiaomi/Redmi/Poco devices:
1. Long-press the **MyHub** icon → **App Info** → enable **Autostart**.
2. Open **Battery Saver** → select **No restrictions**.
3. Open **Settings → Reminder Reliability** inside MyHub to grant exact-alarm and notification permissions or trigger a 10-second test reminder.
