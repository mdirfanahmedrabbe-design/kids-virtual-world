# Kids Virtual World — কিডস ভার্চুয়াল ওয়ার্ল্ড

A free, fully offline Android app for children. A cartoon village (রঙধনু গ্রাম / Rongdhonu Village) with
Tommy, Lily, Maya, Rocky, Dadi, Rahim Chacha, Benu and the Narrator lives through one step of a long
story every day: **1000 steps**, 4–6 scenes each, 20–25 minutes of story time per step.

- Bengali UI, English character speech, English subtitles, English learning line with a Bengali note.
- No accounts, no server, no paid API, no ads, no subscription, **no INTERNET permission**.
- One step unlocks per day. Missed days are caught up on the next launch and marked
  **"স্বয়ংক্রিয়ভাবে শেষ হয়েছে"** with their date. No step is lost and no step is duplicated.
- Every step is rendered off-screen into a 9:16 vertical MP4 (720×1280, H.264 + AAC, ~140 kbps video)
  with voices, subtitles, expressions, music and sound effects. Download copies it to
  `Downloads/KidsVirtualWorld`.

## Screens (Bengali)

| Tab | What it does |
| --- | --- |
| হোম | Today's step card (ধাপ ১২ / ১০০০), goal, learning point, watch button, movie progress, overall progress |
| গ্রাম | Animated village banner and the six places: বাড়ি, স্কুল, বাগান, পুকুর, বাজার, খেলার মাঠ |
| ভিডিও | "সব ভিডিও" gallery with thumbnail, date badge, size, download button, "সম্পন্ন করুন" for missed days |
| চরিত্র | The cast with drawn portraits, personality, voice settings and an English voice sample |
| সেটিংস | Voice on/off, speed (0.8× / 1.0× / 1.2×), catch-up on/off, storage used, app info |

## How the core works

| Part | Where |
| --- | --- |
| Cast, looks, voices | `world/Characters.kt`, `world/WorldData.kt` |
| Story world: 20 seasons × 50 days, 20 learning themes, narrator lines | `story/StoryContent.kt` |
| Deterministic 1000-step generator | `story/StepGenerator.kt` |
| Day math and catch-up plan | `sim/CalendarMath.kt`, `sim/CatchUpPlanner.kt` |
| Launch transition (idempotent: no lost or duplicate steps) | `sim/SimulationRules.kt` |
| Local storage (`state.json`, `steps/step_NNNN.json`, `movies/step_NNNN.mp4`) | `sim/WorldStore.kt` |
| Orchestration, movie queue | `sim/WorldEngine.kt` |
| 2D cartoon scene engine (code-drawn, flat colours, bold outlines) | `engine/ScenePainter.kt` |
| Generated music and sound effects | `engine/MusicSynth.kt`, `engine/LiveMusic.kt` |
| English TTS with per-character voice and emotion | `voice/VoiceMapper.kt`, `voice/TtsManager.kt` |
| WAV reader for TTS output | `voice/WavReader.kt` |
| MP4 recorder (MediaCodec + MediaMuxer) | `movie/MovieRecorder.kt`, `movie/YuvConverter.kt` |
| Save to Downloads/KidsVirtualWorld | `media/DownloadsExporter.kt` |

### Day 1 is the install day

`dayIndex = days since install + 1`, clamped to 1..1000. Steps are generated from the day number
alone, so step N is always the same story and can be rebuilt at any time.

### Voices

Each character has its own base pitch and rate (children higher, the narrator lowest). Emotions
(happy, surprised, sad, excited, scared, kind, calm) shift pitch and rate, the face and the body
motion. The narrator takes a second English voice when the phone has one installed, otherwise the
pitch difference keeps the voices apart. Text-to-speech is the phone's own engine: it needs no
internet once an English voice is installed.

## Build

```bash
gradle wrapper --gradle-version 8.11.1   # once, if gradlew is missing
./gradlew testDebugUnitTest assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

The Gradle wrapper files are not committed; CI regenerates them before building.

- Kotlin 2.0.21, AGP 8.7.3, Gradle 8.11.1, JDK 17
- minSdk 26, targetSdk 35, package `com.irfan.kidsvirtualworld`

CI (`.github/workflows/android.yml`) runs the unit tests, builds the debug APK on every push to
`main` and on `workflow_dispatch`, and publishes `app-debug.apk` to the `android-latest` release.

## Unit tests

- `StepGeneratorTest` — 1000 steps in order, 4–6 scenes, 20–25 minutes, all fields filled, deterministic, varied
- `CalendarMathTest` — day index, clamping, month/year/leap-year boundaries
- `CatchUpPlannerTest` — missed days, same-day relaunch, plan run twice (no duplicates), clock moved back, step 1000
- `SimulationRulesTest` — auto-finished missed days with dates, catch-up off/on, duplicates merged, story end
- `VoiceMapperTest` — per-character pitch, emotion → pitch/rate, narrator second voice selection
- `MusicSynthTest`, `WavReaderTest`, `YuvConverterTest`, `FormatsTest` — audio, WAV and colour helpers

## Owner

মালিক: মোঃ ইরফান আহমেদ রাব্বে (Md Irfan Ahmed Rabbe)

## License

MIT — see [LICENSE](LICENSE).
