# Inhale – Exhale

**A guided breathing app for Android and iOS. It builds breathing exercises from how you say you feel, using AI that runs on the device.**

Built with **Kotlin Multiplatform** and **Compose Multiplatform**. Almost all of the code is shared: UI, state, session logic and data. Only speech, haptics, storage and the AI model are platform-specific.

<p align="center">
  <img src="docs/home.png" width="270" alt="Home screen with the AI mood prompt and breath-wave exercise cards" />
  &nbsp;&nbsp;&nbsp;
  <img src="docs/exercise.png" width="270" alt="Exercise screen with the breathing orb, progress ring and live breath wave" />
</p>

---

## Highlights

### ✨ AI exercise generator, on the device
Type how you feel ("can't sleep, mind is racing") or tap a mood chip. You get a breathing exercise built for that mood.

- On Android it runs **Gemini Nano** through the **ML Kit GenAI Prompt API**. Nothing leaves the phone, there is no API key, and it costs nothing.
- **It never leaves the user with nothing.** If the on-device model isn't available or returns bad output, a rule-based generator that matches mood keywords takes over.
- **The model's output is checked against safety limits** before it can become an exercise (see below).
- AI-generated exercises are saved with DataStore and appear on Home marked with a ✨ icon.

### 🌊 Breath waves
Every exercise card draws its own rhythm as a curve on a Compose `Canvas`: rising for inhale, flat for hold, falling for exhale. You can see what Box Breathing (4·4·4·4) or 4‑7‑8 feels like before you start. During a session the same wave becomes a timeline, with a dot that follows your breath.

### 🫁 Breathing session
- A 3‑2‑1 countdown, then inhale, hold and exhale steps, with either a set number of cycles or infinite mode
- An animated orb, a ring showing session progress, and the seconds remaining
- Spoken cues through platform text-to-speech, plus light and firm haptics
- Survives rotation and other configuration changes: the session is owned by the ViewModel

### 🎨 Theming
Each exercise has its own color theme, with an ambient animated background and color sets you can switch in Settings.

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
        Settings[SettingsViewModel]
    end

    subgraph Domain["domain"]
        Repo[[TrainingsRepository<br/>PreferencesRepository]]
        Session[BreathingSession<br/>Flow&lt;SessionState&gt;]
        Models[Training · GeneratedExercise]
    end

    subgraph Data["data"]
        Impl[TrainingsRepositoryImpl]
        Local[(Bundled trainings JSON)]
        Saved[(DataStore<br/>generated trainings)]
        Gen[ExerciseGenerator chain]
    end

    subgraph Core["core (expect / actual)"]
        TTS[SpeechPlayer]
        Store[DataStore factory]
        CoreUi[Theme · BreathWave]
    end

    Nano["GeminiNanoExerciseGenerator<br/>(androidMain)"]

    Home --> Repo
    Exercise --> Session
    Exercise --> Repo
    Settings --> Repo
    Impl -. implements .-> Repo
    Impl --> Local
    Impl --> Saved
    Impl --> Gen
    Gen --> Nano
    Exercise --> TTS
    Saved --> Store
    UI --> CoreUi
```

| Package | What it contains |
|---|---|
| `app/` | `App`, `navigation/AppNavigation` (NavHost), and `di/` (Koin startup and `expect val platformModule`) |
| `core/` | Shared, feature-agnostic code: `core/ui` (theme, `BreathWave`, `AmbientBackground`, shared UI models, utils) and `core/platform` (`expect`/`actual` speech, DataStore, keep-screen-on) |
| `domain/<area>/` | `trainings` and `preferences`: repository interfaces and `model/`; `session/` holds `BreathingSession`, the pure session logic modeled as a cold `Flow<SessionState>` |
| `data/<area>/` | `*RepositoryImpl`, `di/`, `mapper/`, `source/local` (bundled JSON, DataStore, `dto/`), and the AI `source/generator` chain |
| `feature/<screen>/` | `home`, `exercise`, `settings`, `tutorial`, `splash`: ViewModel and UI state, plus `di/`, `navigation/` (the screen's `@Serializable` route) and `ui/` |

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

---

## Tech stack

| | |
|---|---|
| Language | Kotlin 2.2 (Multiplatform: Android + iOS) |
| UI | Compose Multiplatform 1.9, Material 3, Canvas animations |
| Architecture | MVVM, separated domain and data layers, unidirectional state with `StateFlow` |
| Concurrency | Coroutines and Flow |
| DI | Koin 4 (`koin-compose-viewmodel`) |
| Navigation | Navigation Compose with type-safe `@Serializable` routes |
| Persistence | DataStore Preferences and kotlinx.serialization |
| AI | ML Kit GenAI Prompt API (Gemini Nano), with a rule-based fallback |
| Platform | Android TTS / `AVSpeechSynthesizer`, haptics, keep-screen-on |
| Testing | `kotlin.test`, `kotlinx-coroutines-test` (virtual time) |

## Testing

There are 20 unit tests in `commonTest`, so they run once for every target:

- **`BreathingSessionTest`**: countdown, step order, cycle counting and completion, all checked on virtual time with `runTest`. The tests don't wait in real time.
- **`ExerciseGeneratorTest`**: parser limits, the rule-based mood matching, and the fallback ordering.
- **`TrainingsRepositoryImplTest`**: the repository merges bundled and generated trainings and saves only AI results.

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

- [ ] Apple Foundation Models generator for iOS (on the device, free)
- [ ] Session history and streaks
- [ ] Better landscape and tablet layouts

---

> ⚠️ **Not medical advice.** This app is for relaxation. Stop if you feel dizzy or uncomfortable.
