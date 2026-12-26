<p align="center">
  <img src="art/app-icon.svg" width="96" alt="Inhale – Exhale app icon: a breath wave with a progress dot" />
</p>

<h1 align="center">Inhale – Exhale</h1>

<p align="center">
  <b>A guided breathing app for Android and iOS that builds exercises from how you say you feel, using AI that runs on the device.</b><br/>
  Kotlin Multiplatform · Compose Multiplatform · Gemini Nano · Room · Koin
</p>

<p align="center">
  <img src="docs/ai-generate.gif" width="240" alt="Typing 'mind racing, need to sleep' generates a 4-7-8 breathing exercise that starts right away" />
  &nbsp;&nbsp;
  <img src="docs/breathing.gif" width="240" alt="A breathing session: the orb grows and shrinks with each breath while a dot follows the breath wave" />
  &nbsp;&nbsp;
  <img src="docs/progress.png" width="240" alt="Progress tab with a 6-day streak, a weekly bar chart, totals and recent sessions" />
</p>

Almost all of the code is shared between Android and iOS: UI, state, session logic, the database and the AI fallback chain. Only speech, haptics, file locations and the on-device model are platform-specific.

---

## Highlights

### ✨ AI exercise generator, on the device
Type how you feel ("mind racing, need to sleep") or tap a mood chip. You get a breathing exercise built for that mood, and it starts right away.

- On Android it runs **Gemini Nano** through the **ML Kit GenAI Prompt API**. Nothing leaves the phone, there is no API key, and it costs nothing.
- **It never leaves the user with nothing.** If the on-device model isn't available or returns bad output, a rule-based generator that matches mood keywords takes over, and the app says so.
- **The model's output is checked against safety limits** before it can become an exercise (see [below](#ai-generation-pipeline)).
- Generated exercises are saved and appear on Home marked with a ✨ icon.

### 💬 AI check-in after each session
When a session ends, the app asks how you feel now: calmer, about the same, still tense or tired.

- **Calmer** ends the session with a short note.
- Any other answer goes through the same AI chain as the mood prompt, along with the name of the exercise you just did. The app then suggests a different exercise and can start it with one tap.
- The follow-up text is built by `CheckIn`, a small pure function in `domain/checkin`. It has unit tests, including checks that each answer maps to the right mood category in the rule-based fallback.

### 🛠️ Build your own exercise
"Create your own" on Home opens a builder:

- Start from a preset (Box, 4-7-8, Coherent, Energize) or set inhale, hold, exhale, hold and the number of cycles yourself. A hold of 0 is skipped.
- A live card shows the breath wave and total length as you change values.
- Your exercises are stored in DataStore and listed first on Home. You can edit or delete them from the exercise screen.
- `CustomExercise` in the domain layer owns the limits (1–20 s per breath, up to 50 cycles), so the UI can't save an invalid exercise.

### ☁️ Exercises from a backend, offline-first
The exercise catalog lives in [`catalog/trainings.json`](catalog/trainings.json) and is served by GitHub, so it costs nothing to host. Pushing a change to that file updates the exercises in every installed app, with no new release.

- The app shows the cached catalog right away (or the copy bundled with the app on first launch), then refreshes in the background with **Ktor**.
- A download replaces the cache only if every exercise in it can be played, and only if its `version` isn't older than the cached one. Offline, server errors and bad JSON all leave the current catalog in place.
- Your own and AI-generated exercises stay on the device.

### 🔥 Progress and streaks
Every finished session is saved to a **Room** database (Room KMP, shared by Android and iOS). The Progress tab shows:

- the current streak, which survives until the day is over, so it doesn't reset in the morning before you've breathed
- a bar chart of the last 7 days
- total sessions, minutes and best streak
- recent sessions

Streaks are calculated by `HistoryStatsCalculator`, a pure function with no clock or database inside. That makes the edge cases easy to unit test: missed days, several sessions on one day, month boundaries and time zones.

### 🌊 Breath waves
Every exercise card draws its own rhythm as a curve on a Compose `Canvas`: rising for inhale, flat for hold, falling for exhale. You can see what Box Breathing (4·4·4·4) or 4‑7‑8 feels like before you start. During a session the same wave becomes a timeline, with a dot that follows your breath. The wave is also the app icon and the splash animation.

### 🫁 Breathing session
- A 3‑2‑1 countdown, then inhale, hold and exhale steps, with either a set number of cycles or infinite mode
- An animated orb, a ring showing session progress, and the seconds remaining
- Spoken cues through platform text-to-speech, plus light and firm haptics
- Survives rotation and other configuration changes, because the session is owned by the ViewModel
- Infinite-mode sessions, which never "complete", are still recorded when you leave

---

## Screenshots

<p align="center">
  <img src="docs/home.png" width="200" alt="Breathe tab: AI mood prompt, mood categories, the Create your own card and breath-wave exercise cards" />
  &nbsp;
  <img src="docs/builder.png" width="200" alt="Exercise builder: live breath-wave preview, presets and steppers for inhale, hold, exhale and cycles" />
  &nbsp;
  <img src="docs/check-in.png" width="200" alt="Check-in after a session: Well done, and four feeling tiles: Calmer, About the same, Still tense, Tired" />
  &nbsp;
  <img src="docs/check-in-suggestion.png" width="200" alt="Check-in suggestion: a Physiological Sigh card with a Start button" />
</p>

<p align="center">
  <img src="docs/exercise.png" width="200" alt="Exercise screen: breathing orb, progress ring and live breath wave" />
  &nbsp;
  <img src="docs/progress.png" width="200" alt="Progress tab: streak, weekly chart, stats and recent sessions" />
  &nbsp;
  <img src="docs/themes.png" width="200" alt="Theme picker with five color themes" />
</p>

---

## Architecture

The code is organized into `core`, `domain`, `data` and `feature` packages, with clear rules:

- **`feature` and `domain` never import `data`.** Features depend only on repository interfaces.
- **Features don't depend on each other.** Anything shared lives in `core`.
- **Only `app` sees everything.** It wires the Koin modules (one per area) and the navigation graph.

```mermaid
flowchart LR
    subgraph UI["feature/* (Compose + ViewModels)"]
        Home[HomeViewModel]
        Exercise[ExerciseViewModel]
        Progress[ProgressViewModel]
        Settings[SettingsViewModel]
        Builder[BuilderViewModel]
    end

    subgraph Domain["domain"]
        Repo[[TrainingsRepository<br/>SessionHistoryRepository<br/>PreferencesRepository]]
        Session[BreathingSession<br/>Flow&lt;SessionState&gt;]
        Stats[HistoryStatsCalculator]
    end

    subgraph Data["data"]
        Impl[Repository implementations]
        Local[(Bundled trainings JSON)]
        Remote[(catalog/trainings.json<br/>via Ktor)]
        Store[(DataStore<br/>preferences · cached catalog · generated and custom trainings)]
        Db[(Room<br/>completed sessions)]
        Gen[ExerciseGenerator chain]
    end

    subgraph Core["core (expect / actual)"]
        TTS[SpeechPlayer]
        CoreUi[Theme · BreathWave]
    end

    Nano["GeminiNanoExerciseGenerator<br/>(androidMain)"]

    Home --> Repo
    Exercise --> Session
    Exercise --> Repo
    Progress --> Repo
    Settings --> Repo
    Builder --> Repo
    Impl -. implements .-> Repo
    Impl --> Stats
    Impl --> Local
    Impl --> Remote
    Impl --> Store
    Impl --> Db
    Impl --> Gen
    Gen --> Nano
    Exercise --> TTS
    UI --> CoreUi
```

| Package | What it contains |
|---|---|
| `app/` | `App`, `navigation/` (NavHost, bottom bar, `TopLevelDestination` tabs) and `di/` (Koin startup and `expect val platformModule`) |
| `core/` | Shared, feature-agnostic code: `core/ui` (theme, `BreathWave`, `AmbientBackground`), `core/platform` (`expect`/`actual` speech, DataStore, keep-screen-on) and `core/coroutines` (`ApplicationScope`) |
| `domain/<area>/` | `trainings`, `history`, `preferences` and `checkin`: repository interfaces, `model/` and pure logic such as `HistoryStatsCalculator`, `CustomExercise` and `CheckIn`. `session/` holds `BreathingSession`, the session logic modeled as a cold `Flow<SessionState>` |
| `data/<area>/` | `*RepositoryImpl`, `di/`, `mapper/`, `source/local` (bundled JSON, DataStore, Room entity and DAO), `source/remote` (Ktor catalog download and validation) and the AI `source/generator` chain. `data/database` holds the shared `AppDatabase` |
| `feature/<screen>/` | `home`, `exercise`, `builder`, `progress`, `settings`, `tutorial`, `splash`: ViewModel and UI state, plus `di/`, `navigation/` (the screen's `@Serializable` route) and `ui/` |

### AI generation pipeline

```mermaid
flowchart TD
    Mood["User mood text<br/>(max 200 chars)"] --> Fallback[FallbackExerciseGenerator]
    Fallback -->|1st| Nano["Gemini Nano on the device<br/>(ML Kit Prompt API)"]
    Nano --> Parser{GeneratedTrainingParser<br/>valid?}
    Parser -->|yes| Save[(Saved to DataStore)]
    Parser -->|no / unavailable| Rules[RuleBasedExerciseGenerator<br/>keyword → proven pattern]
    Fallback -->|2nd| Rules
    Save --> Result[Exercise on screen]
    Rules --> Result
```

`GeneratedTrainingParser` treats model output as untrusted and enforces these limits:

| Rule | Limit |
|---|---|
| Step length | 1–10 s |
| Breath hold | ≤ 7 s |
| Steps per cycle | ≤ 6 |
| Cycles | ≤ 20 |
| Total session | ≤ 10 min |
| Structure | must contain both an inhale and an exhale |

Values outside these limits are clamped or rejected. A malformed response falls through to the rule-based generator.

### Recording a session
`ExerciseViewModel` counts the seconds of each breathing step the user fully completes. The session is saved when it completes, when the user restarts it, or when they leave the screen. Sessions under 30 seconds are ignored. The write runs in an app-wide `ApplicationScope`, because the ViewModel's own scope is already cancelled by the time `onCleared` runs.

---

## Tech stack

| | |
|---|---|
| Language | Kotlin 2.2 (Multiplatform: Android + iOS) |
| UI | Compose Multiplatform 1.9, Material 3, Canvas animations |
| Architecture | MVVM, separated domain and data layers, unidirectional state with `StateFlow` |
| Concurrency | Coroutines and Flow |
| DI | Koin 4 (`koin-compose-viewmodel`) |
| Navigation | Navigation Compose with type-safe `@Serializable` routes and a bottom bar |
| Networking | Ktor Client (OkHttp on Android, Darwin on iOS), static JSON catalog hosted on GitHub |
| Persistence | Room KMP (bundled SQLite), DataStore Preferences, kotlinx.serialization |
| Dates | kotlinx-datetime |
| AI | ML Kit GenAI Prompt API (Gemini Nano), with a rule-based fallback |
| Platform | Android TTS / `AVSpeechSynthesizer`, haptics, keep-screen-on |
| Testing | `kotlin.test`, `kotlinx-coroutines-test` (virtual time), Ktor `MockEngine` |

## Testing

There are 49 unit tests in `commonTest`, so they run once for every target:

- **`BreathingSessionTest`**: countdown, step order, cycle counting and completion, all checked on virtual time with `runTest`. The tests don't wait in real time.
- **`HistoryStatsCalculatorTest`**: current and best streaks, missed days, the "streak ended yesterday" case, several sessions on one day, month boundaries and time zones.
- **`ExerciseGeneratorTest`**: parser limits, the rule-based mood matching, and the fallback ordering.
- **`TrainingsRepositoryImplTest`**: the repository merges custom, generated and catalog trainings in that order, saves only AI results, and edits or deletes custom exercises in place. Catalog refresh: bundled copy until the first download, offline fallback, and rejecting empty, unplayable or older catalogs.
- **`TrainingsRemoteSourceTest`**: the Ktor source against `MockEngine`: parsing, unknown fields, HTTP errors and malformed JSON.
- **`CustomExerciseTest`**: step order, skipped holds, clamping to the limits and name handling.
- **`CheckInTest`**: the follow-up mood text for each answer and the category it maps to.

```bash
./gradlew :composeApp:testDebugUnitTest
```

## Getting started

**Android**
```bash
./gradlew :composeApp:installDebug
```
Requires minSdk 26. The on-device AI needs a device that supports Gemini Nano (for example, Pixel 9 or later). On other devices, including emulators, the app falls back to the rule-based generator automatically.

**iOS**
Open `iosApp/iosApp.xcodeproj` in Xcode and run it. Running on a physical device works with a free Apple ID (Personal Team signing). On iOS, exercises come from the rule-based generator.

## Roadmap

- [x] Session history and streaks
- [x] AI check-in after each session
- [x] Custom exercise builder
- [ ] Apple Foundation Models generator for iOS (on the device, free)
- [ ] GitHub Actions CI and APK releases
- [ ] Better landscape and tablet layouts

---

> ⚠️ **Not medical advice.** This app is for relaxation. Stop if you feel dizzy or uncomfortable.
