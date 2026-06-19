# NutriSnap (Android)

Android port of the NutriSnap iOS app, with full feature parity: snap a meal →
editable nutrition estimate → diary, goals, history, and recipe ideas.

Kotlin · Jetpack Compose · Material 3 · MVVM · Hilt · Room · Health Connect ·
Retrofit. Min SDK 26, target 35. English + Russian, light + dark.

> **You can build and run this on Windows for free** — Android Studio + the
> emulator (or your own Android phone over USB). No Mac required.

---

## Requirements

- **Android Studio** (Ladybug / 2024.2 or newer) with the Android SDK
- JDK 17 (bundled with Android Studio)
- An AI API key. The app ships wired to **Google Gemini**, which has a **free
  tier with no credit card** ([aistudio.google.com](https://aistudio.google.com)).
  Anthropic is supported as an alternative provider (see *Swap the AI provider*).

---

## Build & run

1. **Open the project** in Android Studio (`File → Open` → this folder). On
   first open, Android Studio downloads Gradle and generates the Gradle wrapper
   (`gradlew`, `gradle-wrapper.jar`) if they're missing, then syncs.
2. **Add your API key** to `local.properties` (the file Android Studio created
   in the project root — it already contains `sdk.dir`). Add a line:
   ```
   GEMINI_API_KEY=...
   ```
   (Or `ANTHROPIC_API_KEY=sk-ant-...` if you switch the provider.)
   `local.properties` is gitignored, so the key is never committed. Keys are
   injected into `BuildConfig` at build time.
3. **Run** — pick an emulator or a connected device and press ▶.

> The emulator has no real camera, so the **Snap → Take photo** flow falls back
> to the emulator's simulated camera; **Choose from library** works with any
> image you've added to the emulator. On a real device both work.

---

## Architecture

```
:app      Compose UI + ViewModels + Hilt + navigation
:data     Room, Health Connect, Retrofit (Gemini + Anthropic) — Android library
:domain   pure-Kotlin models, interfaces, GoalsCalculator — no Android deps,
          unit-tested, reusable by a future :wear module
```

- **UI / Domain / Data** are separated, mirroring the iOS app. ViewModels depend
  only on Domain interfaces (`AIProvider`, `DiaryRepository`, `HealthStore`,
  `SettingsRepository`), wired by Hilt.
- **Swap the AI provider:** implement `AIProvider` and change one `@Binds` in
  `data/.../di/DataBindsModule.kt`. Two impls are included:
  `GeminiProvider` (the active default — free tier, `gemini-2.5-flash`) and
  `AnthropicProvider` (Retrofit → Messages API, `output_config` JSON schema,
  default `claude-opus-4-8`). Both return the same JSON shape and reuse the same
  parser. Switch models in `GeminiProvider.kt` / `AnthropicBodies.kt`.
- **Health Connect is the source of truth** for nutrition, so a future Wear OS
  module reuses `:domain` + `:data`.

### Tests

```bash
./gradlew test          # or: bundle exec fastlane test
```

Covers Domain (goal math, macro totals) and the Service layer (AI-response
parsing, including failure cases) — no emulator needed.

---

## iOS → Android mapping

| iOS | Android |
|---|---|
| SwiftUI | Jetpack Compose |
| SwiftData | Room |
| UserDefaults | DataStore |
| HealthKit | Health Connect |
| `AIProvider`/`AnthropicProvider` (URLSession) | same interface, Retrofit impl |
| async/await | Coroutines + Flow |
| Swift Charts | hand-rolled Compose `Canvas` bar chart |
| `Localizable.strings` | `res/values*/strings.xml` |
| Fastlane (App Store) | Fastlane `supply` (Play Console) |

---

## Known version-sensitive spots

- **Health Connect** (`androidx.health.connect:connect-client`) is still in
  alpha and its API churns. If `NutritionRecord(...)` or `Metadata` fails to
  compile after a version bump, it's almost always a param/metadata rename — see
  `HealthConnectStore.kt` and the Health Connect release notes.
- **Dev-only TLS workaround.** `res/raw/proxy_ca.pem` (the Avast "Web/Mail
  Shield" root CA) and `res/xml/network_security_config.xml` exist only so the
  app's HTTPS calls work on a dev machine where Avast antivirus intercepts TLS.
  They are **not** needed in general and should be removed for a real release —
  delete the `<certificates src="@raw/proxy_ca" />` anchor (and the PEM), and the
  app will trust the normal system CAs.

---

## App icon

`res/mipmap-anydpi-v26/ic_launcher.xml` uses an adaptive icon with a
**placeholder** white glyph on green. Replace `ic_launcher_foreground.xml` (or
add real PNGs) before Google Play submission.

---

## Permissions

| Permission | Why | Handling |
|---|---|---|
| `CAMERA` | photograph meals | runtime request + denied dialog |
| `health.READ/WRITE_NUTRITION` | daily totals + cross-device sync | Health Connect permission flow; degrades gracefully if unavailable |

Photo-library access uses the Android **Photo Picker**, which needs no permission.

---

## Fastlane (Google Play)

Config in [`fastlane/`](fastlane). Install once: `bundle install`.

1. Create a **Play Console service account**, download its JSON key, and point
   `SUPPLY_JSON_KEY` at it (or drop it at `fastlane/play-service-account.json`).
2. Set up **app signing** — release builds must be signed. Easiest path: in
   Android Studio, *Build → Generate Signed Bundle*, create an upload keystore,
   and enroll in Play App Signing. (For CI, add a `signingConfig` reading a
   gitignored `keystore.properties` and wire it into the `release` build type.)

| Command | What it does |
|---|---|
| `bundle exec fastlane test` | Run unit tests |
| `bundle exec fastlane build` | Build a release AAB |
| `bundle exec fastlane beta` | Build + upload to the internal testing track |
| `bundle exec fastlane release` | Build + upload to production |

You'll need a **Google Play Developer account** (one-time $25) to publish.
