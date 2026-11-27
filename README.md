# BrainRot Counter 🧠

> **Mindful reel counter. Watch your brain transform as you scroll short videos.**  
> *For fun and awareness. Not a medical tool. Not affiliated with Instagram or Meta.*

---

## 1. Overview & Architecture

**BrainRot Counter** is an Android digital wellbeing utility crafted for mindful awareness of short-form video consumption. Whenever you watch Instagram Reels (`com.instagram.android`), a hospital-tag specimen pill floats gently at the top of your screen, displaying a live scroll count and an animated brain character that visually decays across 5 distinct stages as your scrolling increases:

1. **Fresh (0–49 reels):** Bright eyes exploring, cheerful smile, gentle breathing, occasional sparkle.
2. **Tired (50–149 reels):** Heavy drooping eyelids, flat mouth, paper bandage, slow yawn.
3. **Foggy (150–299 reels):** Swirling spiral pupils, sliding sweat drop, drifting fog wisps, coffee ring.
4. **Rotten (300–499 reels):** Slime green tint, dripping slime loop, mismatched bulging eyes, orbiting fly.
5. **Zombie (500+ reels):** Comical X-eyes, drooping tongue, stitched seam, slow clinical twitch.

The app also provides **"Watch Instead"** prescriptions — curated long-form educational topics that open directly in the YouTube app or browser.

### The "Brain Lab Report" Aesthetic
- **Warm Paper Canvas:** `#F2EBDD` (soft, eye-comfort paper background).
- **Physical Ink Typography:** `#2A2620` (dense, physical ink aesthetic).
- **Procedural Canvas Rendering:** Pure native `Path` and `Canvas` rendering engine (`BrainRenderer`), completely replacing third-party animation libraries (Lottie) for sub-millisecond drawing and zero memory leaks.
- **Custom Vector Ink Iconography:** Handcrafted 24dp ink-style vector icons (`InkIcons`) for navigation and content categories, replacing system emojis.
- **Ruled Specimen Cards:** Clean 1.5dp borders, ruled guide lines, laboratory rubber stamp badges.
- **Zero Distractions:** No neon, no glow, no glassmorphism, no bright notifications. Comfort rules: all animations $< 2$ Hz, 150–600ms, and freeze to a still pose when system reduce-animations is active.

---

## 2. Hard Privacy & Google Play Compliance Guarantees

| Constraint | Implementation & Verification |
|---|---|
| **Zero Internet Permission** | `android.permission.INTERNET` is **NOT declared** in `AndroidManifest.xml`. The app has no network client, no analytics, no ads, and no external telemetry. |
| **Zero Content Inspection** | The accessibility service **NEVER reads, inspects, logs, or stores text or contentDescription** (no usernames, captions, comments, or DMs). It inspects only technical view IDs, class names, bounding boxes, and scroll delta indices. |
| **Minimal Manifest Permissions** | Only `SYSTEM_ALERT_WINDOW`, `BIND_ACCESSIBILITY_SERVICE`, and `BIND_QUICK_SETTINGS_TILE` (plus `<queries>` for `com.google.android.youtube`). |
| **No Brand Misuse** | App title and launcher are strictly "BrainRot Counter" (never "Instagram"). In-app text contains required disclaimers. |
| **Payment & Banking Safety** | Dedicated "Pause Tracking" toggle and Android Quick Settings tile to remove the overlay and pause the accessibility service before opening Google Pay, PhonePe, Paytm, or banking apps. |
| **Android SDK Targets** | `minSdk = 26` (Android 8.0 Oreo), `compileSdk = 35`, `targetSdk = 35` (Google Play standard). |
| **R8 & ProGuard Optimization** | Full code minification and resource shrinking enabled in release builds. APK size: **~1.7 MB** (reduced with Lottie decommissioning). |

---

## 3. Feature Highlights

### ⏱️ Setup & Daily Limit Calibration
- **4-Step Focused Onboarding:** Welcome, Set Daily Limit, Prominent Statutory Disclosure, and Display Permission (strictly non-swipeable, back goes to previous step only).
- **Interactive Rotary Clay Dial:** Snap-to-10 precision, range 20–500, labels every 50, TalkBack accessibility, and quick pebble chips (50, 100, 150, 200).
- **Live Anticipated Fatigue Reaction:** Companion brain responds live with 300ms crossfade and rolling-digit odometer animation, showing projected brain state and estimated scrolling duration.
- **Privacy-First Calibration:** The only user-entered data stored by the app is the daily scroll limit. No intake questionnaires, surveys, or personal data are collected or stored.

### 📊 On-Device Lab Analytics (Room v2)
- **Dynamic Goal Ring:** Encircles the brain on Home with a real-time progress stroke that shifts color as fatigue accumulates.
- **Interactive Staggered Bar Chart:** 7-day and 30-day view with animated 600ms grow-in, dashed daily limit ruler line, and over-limit stamp markers.
- **24h × 7d Activity Dot Heatmap:** Clean dot-matrix canvas revealing hourly scroll density, peak scrolling hours, and late-night scrolling ratios.
- **Deterministic Local Insights:** Rule-based cards showing Peak Scroll Hour, Average Session Duration, and Reel Velocity (reels/min).
- **Data Export:** Generate clean CSV logs shared directly to the Android Share Sheet without external servers.

### 🎖️ Specimen Ranks & Logbook Achievements
- **5 Scientific Ranks:** Progress from *Lab Intern* to *Research Assistant*, *Staff Scientist*, *Senior Investigator*, and *Chief Pathologist* by maintaining streaks under your daily limit.
- **Authentic Rubber Stamp Badge:** High-contrast $-3^\circ$ tilted rubber stamp badge displayed on Home and Stats.
- **Specimen Logbook:** 9 local achievements (*First Sample*, *Clean Slate*, *Under Under*, *Golden Week*, *Night Owl Cured*, *Documentary Swap*, *Self-Aware*, *Lab Veteran*, *Zen Mode*) with interactive clinical protocol inspection dialogs.

---

## 4. Technical Stack & Module Architecture

```
brainrot-counter/
├── app/
│   ├── src/main/java/com/brainrotcounter/app/
│   │   ├── BrainRotApplication.kt          # Application class, initializes WorkManager & DI
│   │   ├── MainActivity.kt                 # Compose navigation host, handles overlay permissions
│   │   ├── di/
│   │   │   └── AppContainer.kt             # Lightweight, thread-safe manual dependency injection
│   │   ├── data/
│   │   │   ├── local/                      # Room database, DailyCountEntity, SessionEntity, HourlyCountEntity
│   │   │   ├── preferences/                # Jetpack DataStore Preferences (SettingsStore, QuizStore)
│   │   │   └── repository/                 # DailyCountRepository with hourly buckets & session tracking
│   │   ├── domain/
│   │   │   ├── BrainState.kt               # 5 brain state thresholds (Fresh, Tired, Foggy, Rotten, Zombie)
│   │   │   ├── SpecimenRank.kt             # 5 laboratory ranks based on streak milestones
│   │   │   ├── Achievement.kt              # 9 local achievements and inspection protocols
│   │   │   ├── DetectionConfig.kt          # Known pager view IDs, exclusion IDs, banking package list
│   │   │   ├── HealthCalculator.kt         # Health percentage & streak computation
│   │   │   ├── ReelCounter.kt              # Scroll-back suppression, settle detection, time fallback, session tracking
│   │   │   └── detection/
│   │   │       ├── AccessibleNode.kt       # Clean node abstraction & JVM-native NodeBounds
│   │   │       ├── ReelsScreenDetector.kt  # 4-layer detection engine with 250ms throttle
│   │   │       └── LearnedIdValidator.kt   # Self-learning layout ID promotion/demotion engine
│   │   ├── overlay/
│   │   │   ├── OverlayManager.kt           # WindowManager lifecycle, drag handling, position persistence
│   │   │   └── OverlayView.kt              # Lightweight Android View + BrainView (Zero Compose in WindowManager)
│   │   ├── service/
│   │   │   ├── ReelsAccessibilityService.kt # Accessibility event dispatcher and window monitor (pause-aware)
│   │   │   └── TrackingPauseTileService.kt # Android Quick Settings tile for 1-tap pause/resume
│   │   ├── worker/
│   │   │   └── MidnightRolloverWorker.kt   # Periodic WorkManager task ensuring 00:00 rollover
│   │   ├── ui/
│   │   │   ├── brain/                      # BrainRenderer, BrainView, BrainCharacter, BrainAnimationEngine
│   │   │   ├── components/                 # SpecimenCard, LabStampBadge, RubberStampBadge, InkIcons
│   │   │   ├── theme/                      # Typography, Color (Paper, Ink, LabGreen, StampRed, etc.)
│   │   │   ├── home/                       # Live count, living brain, dynamic goal ring, streak variations
│   │   │   ├── stats/                      # Staggered bar charts, 24x7 dot heatmap, local insights, achievements grid, CSV export
│   │   │   ├── watch/                      # "Watch Instead" prescription slips (deep-links to YouTube)
│   │   │   ├── settings/                   # Overlay size, opacity, daily limit adjustment, pause toggle, re-run quiz
│   │   │   ├── onboarding/                 # OpeningQuizFlow (6 questions + baseline slam) + plain Accessibility disclosure
│   │   │   └── debug/                      # Diagnostic Lab (EvidenceCaptureTool & BrainPreviewScreen)
│   │   └── util/
│   │       ├── DateUtils.kt                # ISO date formatting, epoch calculations
│   │       ├── IntentHelper.kt             # Safe YouTube intents, battery guides, settings
│   │       └── PermissionChecker.kt        # 3-state accessibility checker & overlay permission check
│   └── src/test/java/com/brainrotcounter/app/
│       ├── BrainRendererTest.kt            # Verifies theme colors, animation math, < 2 Hz loops, reduce-animations freeze
│       ├── AnalyticsTest.kt                # Verifies streaks, peak hours, late night ratios, average sessions
│       ├── AchievementsAndRanksTest.kt     # Verifies specimen ranks and 9 local achievements
│       ├── BrainStateTest.kt               # Verifies 5 state boundaries and decay logic
│       ├── HealthCalculatorTest.kt         # Verifies health score and streak calculation
│       ├── ReelCounterTest.kt              # Verifies index changes, scroll-backs, time fallback, session recording
│       ├── ReelsScreenDetectorTest.kt      # Verifies 4 detection layers, throttling, and exclusions
│       ├── LearnedIdValidatorTest.kt       # Verifies ID promotion, FIFO capping, and demotion
│       └── EvidenceCaptureToolTest.kt      # Verifies zero-text privacy invariants
```

---

## 5. Layered Reels Detection & Counting Engine

The detection and counting engine operates without root, without screen recording, and without reading user content.

### 4-Layer Detection Architecture (`ReelsScreenDetector`)
```
┌─────────────────────────────────────────────────────────────┐
│                   ReelsScreenDetector                       │
│  (Throttled: 250ms leading-edge + trailing run, depth ≤ 8)  │
└──────────────────────────────┬──────────────────────────────┘
                               │
        ┌───────────────────────┼───────────────────────┐
        ▼                       ▼                       ▼
┌──────────────┐        ┌──────────────┐        ┌──────────────┐
│   Layer 1    │        │   Layer 2    │        │   Layer 3    │
│  Known IDs   │  FAIL  │  Structural  │  FAIL  │ Learned IDs  │
│ (Confirmed   ├───────►│ Pager ≥ 85%  ├───────►│ (Promoted by ├───┐
│ in Config)   │        │ (Exclusions) │        │  Validator)  │   │
└──────────────┘        └──────────────┘        └──────────────┘   │
                                                                   │ FAIL
                                                                   ▼
                                                            ┌──────────────┐
                                                            │   Layer 4    │
                                                            │Time Fallback │
                                                            │ (+1 per 20s) │
                                                            └──────────────┘
```

1. **Layer 1 (Known IDs):** Checks the node tree for view IDs explicitly confirmed for Instagram Reels (e.g. `clips_viewer_view_pager`, `clips_video_container`). Must cover $\ge 70\%$ screen height and $\ge 80\%$ width.
2. **Layer 2 (Structural Pager):** Identifies visible, scrollable `ViewPager2` or `RecyclerView` nodes covering $\ge 85\%$ of screen area, while strictly excluding Home feed (`feed_tab`, `feed_recycler_view`) and Explore grids (`search_tab`).
3. **Layer 3 (Learned IDs):** Leverages layout IDs dynamically discovered and promoted on-device by `LearnedIdValidator`.
4. **Layer 4 (Fallback):** Inactivity time fallback (+1 count per 20 seconds of continuous presence in Reels).

### Counting Rules & Invariants (`ReelCounter`)
- **Primary Method (Scroll Indices):** Fires when `toIndex != fromIndex` on the Reels pager.
- **Scroll-Back Suppression:** Maintains `highestIndexInSession`. Swiping back up to a previously viewed reel does **not** increment the count.
- **Secondary Method (Settled Swipes):** When indices are unpopulated, counts +1 when scroll events settle with at least a 700 ms interval.
- **Session Tracking:** Records continuous viewing sessions into Room (`SessionEntity`) for analytics without logging content.
- **Background Protection:** Counting is automatically paused whenever the screen is turned off, the app leaves the foreground, or the user toggles Pause Tracking.

---

## 6. Building & Testing

### Running Unit Tests (JVM)
All 48 unit tests run purely on the local JVM without an emulator or device:
```bash
cd brainrot-counter
gradlew.bat testDebugUnitTest
```

### Building the Debug APK (Includes Diagnostic Evidence Lab & Brain Preview)
```bash
cd brainrot-counter
gradlew.bat assembleDebug
```
Output: `app/build/outputs/apk/debug/app-debug.apk`

### Building the Release APK (R8 Minified & Resource Shrunk)
```bash
cd brainrot-counter
gradlew.bat assembleRelease
```
Output: `app/build/outputs/apk/release/app-release.apk` (~1.7 MB)

---

## 7. License & Attribution

- **Application Code & Procedural Rendering:** Licensed under the Apache License, Version 2.0 / MIT License.
- **Fonts:**
  - *Zilla Slab:* SIL Open Font License 1.1 (Mozilla / Typotheque).
  - *Work Sans:* SIL Open Font License 1.1 (Wei Huang).
- **Libraries:**
  - *AndroidX & Jetpack Compose:* Apache License 2.0 (Google LLC).
  - *Room & DataStore:* Apache License 2.0 (Google LLC).
- Full attribution details are embedded directly in the app at [LICENSES.md](file:///c:/Users/ARMSS%20GROUPS/Documents/New%20folder/Habit-tracker-fitness-compete/brainrot-counter/app/src/main/assets/LICENSES.md).
