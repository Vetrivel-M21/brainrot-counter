# DESIGN.md — BrainRot Counter (`brainrot-counter`)

> **Scope:** `./brainrot-counter` (Android, Jetpack Compose, offline-only, zero `INTERNET` permission).  
> **Goal:** **Polish pass only** — preserve the existing **Clay Lab** identity (warm paper, ink, clay cards, rubber stamps, procedural brain) while bringing touch targets, TalkBack accessibility, 200% font scaling, Android platform polish, and Compose performance up to `mobile-design` standards.  
> **Constraints:** Do NOT touch detection, counting, accessibility service, Room, or DataStore logic. No dark neon, no glassmorphism, no gradients, no new palette, and zero `INTERNET` permission.

---

## 0. Baseline Audit (`mobile_audit.py` + Direct Kotlin Inspection)

- **Automated script baseline:** `python .agents/skills/mobile-design/scripts/mobile_audit.py ./brainrot-counter` reported `0 mobile files checked` (`STATUS: PASS`) because `mobile_audit.py` only parses `.tsx/.ts/.jsx/.js/.dart` and skips `.kt` files.
- **Direct Kotlin/Compose baseline findings:**
  1. **Touch Targets & TalkBack:** `ClaySwitch` (`54x32dp`), `ClayCheckbox` (`24dp`), and `ClaySlider` (`28dp` knob) lack `>= 48dp` touch hit areas and `toggleable` / `progressBarRangeInfo` + `setProgress` semantics; Brain hero lacks `contentDescription` / `stateDescription`; screen titles lack `heading()` semantics and cards lack `mergeDescendants = true`.
  2. **Text Scaling:** Inline `fontSize = N.sp` values bypass `ClayTheme` typography tokens; several text containers use fixed `.height(N.dp)` instead of `.heightIn(min = N.dp)` and risk clipping at `200%` font scale on `360dp` width.
  3. **Platform Polish:** No `LocalHapticFeedback` on interactive controls; no `androidx.core:core-splashscreen`; missing `android:enableOnBackInvokedCallback="true"` and `<monochrome>` adaptive launcher icon; dark muted text (`TextMutedNight #9E9384`) and small `LabGreen` / `StampRed` text fall short of `4.5:1` contrast.
  4. **Performance & Offline Fonts:** Uses `collectAsState()` instead of `collectAsStateWithLifecycle()`; `LazyColumn` items missing `key =`; uses Google Downloadable Fonts (`ui-text-google-fonts` + `font_certs.xml`) instead of bundled `res/font/` assets.

---

## 1. Existing "Clay Lab" Design Language (Preserved)

### Color Palette (`ui/theme/Color.kt`)
- **Light Paper & Clay:**
  - `PaperBackground`: `#F2EBDD`
  - `ClayCardPrimary`: `#EADFC9`
  - `ClayCardSecondary`: `#E3D5BA`
  - `InkText`: `#2A2620`
  - `InkTextMuted`: `#5C5449`
  - `ClayShadowColor`: `#5B4636`
  - `InkOutline`: `Color(0x992A2620)`
- **Night (Warm Charcoal):**
  - `BackgroundNight`: `#23201B`
  - `ClayCardNightPrimary`: `#3A342C`
  - `ClayCardNightSecondary`: `#2D2923`
  - `TextNight`: `#EADFC9`
  - `LineNight`: `#474036`
- **Brand, Stamps & Brain States:**
  - `LabGreen`: `#2E7D5B` (`LabGreenLight`: `#38966E`)
  - `StampRed`: `#C2402F` (`StampRedLight`: `#F7DFDB`)
  - `HighlighterYellow`: `#F2D45C`
  - Brain states: `ClayFresh` (`#F4A3B8`), `ClayTired` (`#E0B25A`), `ClayFoggy` (`#A9B0B8`), `ClayRotten` (`#8DB24A`), `ClayZombie` (`#B8473E`).

### Shapes (`ui/theme/Shape.kt`)
- `ClayCardRadius = 24.dp`, `ClayButtonRadius = 20.dp`, `ClayChipRadius = 16.dp`, `ClayInputRadius = 16.dp`, `ClayPillRadius = 999.dp`.

### Typography (`ui/theme/Type.kt`)
- `Fredoka` (headings & big numbers), `Work Sans` (body >= `16.sp`), `Caveat` (margin notes & stamp accents).

---

## 2. Planned Polish Changes (Phases 1–4)

### Phase 1 — Touch + TalkBack
- **Minimum 48dp Hit Areas:** Keep `ClaySwitch` (`54x32dp`), `ClayCheckbox` (`24dp`), and `ClaySlider` (`28dp` knob) visual sizes unchanged, while expanding interactive hit areas to `>= 48.dp`.
- **Semantics:**
  - `ClaySwitch` & `ClayCheckbox`: use `Modifier.toggleable(value = ..., role = Role.Switch / Role.Checkbox, ...)` so TalkBack announces on/off state.
  - `ClaySlider`: add `semantics { progressBarRangeInfo = ...; setProgress { ... } }` while preserving drag/tap & pressed feedback.
  - Brain hero (`BrainView`): add `contentDescription` / `stateDescription` (e.g. `"Brain: tired, 2h 14m today"`).
  - Decorative icons: set `contentDescription = null`.
  - Screen titles: add `semantics { heading() }`; cards: `semantics(mergeDescendants = true) {}` so each card focuses as one node.

### Phase 2 — Text Scaling (200% on 360dp)
- Centralize inline `fontSize = N.sp` values into `ClayTheme` / `Type.kt` typography tokens.
- Replace fixed `.height(N.dp)` on text-bearing containers with `.heightIn(min = N.dp)`.
- Add `maxLines` + `TextOverflow.Ellipsis` where text can overflow.
- Verify all screens at `fontScale = 2.0f` on `360dp` width without clipping.

### Phase 3 — Platform Polish
- **Haptics:** `LocalHapticFeedback` on switch toggle, dial snap, stamp press, and state change (light/medium only; skip when system touch feedback is disabled).
- **Splash Screen:** `androidx.core:core-splashscreen` with `PaperBackground` (`#F2EBDD`), switching cleanly to the app theme.
- **Manifest & Launcher:** Add `android:enableOnBackInvokedCallback="true"` and `<monochrome>` themed adaptive launcher icon.
- **Contrast Fixes (verified in `ClayTokensAndContrastTest`):**
  - `TextMutedNight`: `#9E9384` → `#B5AA99` (`>= 4.5:1` on `BackgroundNight` and `ClayCardNightPrimary`).
  - Small `LabGreen` text token: `#24694C` (`>= 4.5:1` on `PaperBackground` / `ClayCardPrimary`).
  - Small `StampRed` text token: `#A93526` (`>= 4.5:1` on `PaperBackground` / `ClayCardPrimary`).

### Phase 4 — Performance + Robustness
- Replace `collectAsState()` with `collectAsStateWithLifecycle()` (`androidx.lifecycle:lifecycle-runtime-compose`).
- Add stable `key =` to `LazyColumn` items.
- Evaluate Compose BOM update only if build & unit tests remain green.
- Bundle `Fredoka`, `Work Sans`, and `Caveat` `.ttf` files in `res/font/` and remove `ui-text-google-fonts` + `font_certs.xml`.

---

## 3. Done Criteria
- `.\gradlew.bat testDebugUnitTest` passes.
- Release APK remains ~2 MB.
- Zero `INTERNET` permission in `AndroidManifest.xml`.
- `mobile_audit.py` reports no critical issues and every interactive control is `>= 48dp`.
