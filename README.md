# Krono

An all-round Pomodoro, focus, and ambient sound app for Android built with Kotlin and Jetpack Compose.

Krono brings flexible focus clocks, a built-in timebox task queue, streak-safe day scheduling, a circular activity calendar, and a real-time synthesized ambient sound mixer together in a single dark-first app.

## Screenshots

<p align="center">
  <img width="220" alt="Krono screenshot 1" src="https://github.com/user-attachments/assets/797308bd-d81e-4a10-975b-a1fbdbdffa88" />
  <img width="220" alt="Krono screenshot 2" src="https://github.com/user-attachments/assets/731bacb9-40dd-49a6-9258-029b4805c122" />
  <img width="220" alt="Krono screenshot 3" src="https://github.com/user-attachments/assets/d0573505-c4be-48eb-a417-ca193f8a46e2" />
</p>
<p align="center">
  <img width="220" alt="Krono screenshot 4" src="https://github.com/user-attachments/assets/025d9427-81e7-4da1-9cdf-8adf3873ffcd" />
  <img width="220" alt="Krono screenshot 5" src="https://github.com/user-attachments/assets/63e63ea9-f414-4ace-b411-2cfb22aae865" />
  <img width="220" alt="Krono screenshot 6" src="https://github.com/user-attachments/assets/5c1715d8-7c23-434e-b37b-79a206def20d" />
</p>

## What's Inside

### Flexible Focus Clocks
- **Timed Presets**: Switch between the **52/17 Rule**, **90/20 Ultradian** (with 20–30m rest options), **50/10 Method**, **Animedoro** (40–60m focus + a 20m break for one episode), and **Classic 25/5**.
- **Flowmodoro (Flowtime)**: Runs as a stopwatch. When you stop the clock, Krono divides your work time by 5 to calculate your earned break.
- **Timeboxing**: Sets a fixed limit for a single task and chimes as soon as time is up.
- **Full-Screen Clock Stage**: Tapping the mini clock on the Focus screen (or hitting Go on a task) expands it into a full-screen view with a rotating orbital ring, breathing glow, and a quick ambient audio toggle.

### Integrated Strict Task Queue
- The timeboxing task manager lives directly inside the **Focus** screen.
- Add tasks with a custom minute limit and category tag (`Deep Work`, `Coding`, `Study`, `Writing`, `Admin`), filter by `All`, `Pending`, or `Done`, and launch any task straight into the clock.

### Circular Activity Calendar & Streak-Safe Scheduling
- A compact weekly strip shows circular gold progress rings around each day reflecting logged activity.
- Expands into a full monthly circular heatmap where brighter gold indicates more focus time.
- Supports five scheduling modes with automatic protected rest days:
  - **5/2 Standard** — Active Monday–Friday; Saturday and Sunday are automatically shielded.
  - **1-On / 1-Off** — Alternate-day rhythm for heavy mental work or exam prep.
  - **3-1-3-1 Split** — Three focus days, one rest day, repeating.
  - **4-Day Workweek** — Mon–Thu active with a three-day protected weekend.
  - **Custom Quota** — Set a target number of active days out of 7; once met, the remaining days act as protected rest days.
- Protected rest days use a custom vector shield icon.

### Synthesized Ambient Sound Mixer
- Generated live with Android's `AudioTrack` API on background coroutines with no bundled MP3 files.
- Uses Paul Kellet pink noise, cascaded low-pass warmth filters, and soft `tanh` limiting for warm, comfortable playback.
- **12 channels**: Soft Rain, Heavy Rain, Distant Thunder, Ocean Surf, Night Breeze, Campfire, Brown Noise, Pink Noise, Box Fan, Night Train, Warm Drone, and Theta Sleep (110/114Hz).
- Includes 6 one-tap soundscapes, master volume, and a sleep timer with gradual fade-out.

### Profile, History & Navigation
- Starts empty with zero preloaded demo history.
- Tracks current streak, best streak, total hours, sessions, protected rest shields, XP/level, and a **14-day focus history** line chart with peak minutes.
- System back and swipe-back rewind step by step (`Clock Stage → Calendar → Focus Tab → Exit`).
- Uses a custom vector adaptive app icon (`ic_launcher_foreground.xml` / `ic_launcher_background.xml`) with Material You monochrome support.

## Project Structure

```text
krono-android/
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
├── .github/workflows/android-build.yml
└── app/
    ├── build.gradle.kts
    └── src/main/
        ├── AndroidManifest.xml
        ├── res/
        │   ├── drawable/
        │   │   ├── ic_launcher_background.xml
        │   │   └── ic_launcher_foreground.xml
        │   └── mipmap-anydpi-v26/
        │       ├── ic_launcher.xml
        │       └── ic_launcher_round.xml
        └── java/com/example/krono/
            ├── MainActivity.kt
            ├── data/KronoModels.kt
            ├── state/KronoViewModel.kt
            ├── audio/AmbientAudioEngine.kt
            └── ui/
                ├── theme/KronoTheme.kt
                ├── KronoApp.kt
                ├── components/
                │   ├── CommonControls.kt
                │   ├── CircularCalendar.kt
                │   └── ClockStageOverlay.kt
                └── screens/
                    ├── FocusScreen.kt
                    ├── SoundsScreen.kt
                    └── ProfileScreen.kt
```

## Tech Stack

- **Kotlin** & **Jetpack Compose** (Material 3)
- **Coroutines & StateFlow** for timer loops and state management
- **Android `AudioTrack`** for real-time synthesized ambient sound and end-of-session chimes
- **Custom Compose `Canvas`** for circular progress rings, the orbital clock stage, shield icons, and the 14-day history chart
- **GitHub Actions** for automated APK builds on every push
