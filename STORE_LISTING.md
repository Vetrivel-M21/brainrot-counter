# Google Play Store Listing & Compliance Package

**App Name:** BrainRot Counter  
**Package:** `com.brainrotcounter.app`  
**Category:** Productivity / Tools / Digital Wellbeing  
**Content Rating:** Everyone (PEGI 3 / USK 0)  

---

## 1. Store Metadata

### App Title (Max 30 characters)
```text
BrainRot Counter
```
*(Complies with Google Play policy: No trademarked names, no generic buzzwords, under 30 characters).*

### Short Description (Max 80 characters)
```text
Mindful reel counter. Watch your brain transform as you scroll short videos.
```
*(Length: 76 characters. Fun, kind, awareness-focused, zero medical claims, no brand names).*

---

## 2. Full Description (Markdown & Plain Text for Console)

```text
Ever catch yourself mindlessly swiping through short-form reels for hours? Meet BrainRot Counter — your playful, clinical-grade companion for digital habit awareness.

BrainRot Counter pins a tiny, paper-styled hospital specimen pill to the top of your screen whenever you watch short videos. Inside the pill lives your brain: a living character drawn directly in native code that starts out fresh and lively, but visibly tires, fogs up, and rots as your daily scroll count climbs!

🧠 HOW IT WORKS
• The Floating Specimen Pill: A lightweight, unobtrusive floating counter appears over reels to show your live count today.
• Living Code-Drawn Brain Character (5 Fatigue Stages):
   1. Fresh (0–49 reels): Bright eyes looking around, happy smile, gentle breathing, and occasional sparkle.
   2. Tired (50–149 reels): Heavy drooping eyelids, flat mouth, paper bandage, and slow yawn.
   3. Foggy (150–299 reels): Swirling spiral pupils, sliding sweat drop, drifting fog wisps, and coffee ring.
   4. Rotten (300–499 reels): Slime green tint, dripping slime loop, mismatched bulging eyes, and orbiting fly.
   5. Zombie (500+ reels): Comical X-eyes, drooping tongue, stitched seam, and slow clinical twitch!
• Calibrate Daily Limit: Dial in your personal daily ceiling (20 to 500 reels) using a tactile rotary clay dial with snap-to-10 accuracy, quick pebble presets, and TalkBack support. Your companion brain previews anticipated fatigue live.
• Specimen Ranks & Logbook Achievements: Earn 5 prestigious scientific ranks (from "Lab Intern" up to "Chief Pathologist") by maintaining streaks under your daily limit. Unlock 9 local achievements in the Specimen Logbook stamped with authentic ink.
• On-Device Lab Analytics:
   - Dynamic Goal Ring on Home that color-shifts as fatigue accumulates.
   - 7-day and 30-day interactive staggered bar charts with daily limit ruler lines and over-limit stamp markers.
   - 24-hour × 7-day activity dot heatmap revealing peak scrolling hours and nighttime habits.
   - Deterministic local insights: Peak Scroll Hour, Average Session Duration, and Reel Velocity.
   - Instant CSV export to the Android Share Sheet for your personal records.
• Banking & Payment Safety: Includes a "Pause Tracking" quick action and an Android Quick Settings tile to instantly pause tracking and dismiss the floating overlay with one tap before opening Google Pay, PhonePe, Paytm, or banking apps.
• Lab Prescriptions ("Watch Instead"): Got an urge to watch something? Swap mindless loops for enriching long-form video journeys on science, philosophy, coding, nature, and storytelling.

🔒 100% PRIVATE & OFFLINE (ZERO PERMISSIONS ABUSE)
Your privacy is sacred. BrainRot Counter is built with an ironclad privacy boundary:
• ZERO INTERNET PERMISSION: This app does not request or possess the internet permission (android.permission.INTERNET). It is physically incapable of transmitting data anywhere.
• ZERO CONTENT INSPECTION: The app NEVER reads, captures, stores, or logs usernames, captions, comments, DMs, or video content. It detects scrolling using structural layout containers and scroll delta indices only.
• NO ACCOUNTS OR TRACKING: No sign-ups, no ads, no third-party analytics SDKs. All your history stays strictly on your phone.

⚙️ HIGHLY CUSTOMIZABLE
• Drag your floating pill anywhere on screen.
• Adjust pill size (small 48dp, medium, large) and opacity (20% to 100%).
• Hide the pill completely while keeping your daily count rolling in the background.
• Pause tracking anytime via Quick Settings tile or in-app toggle.
• Change daily limit ceiling anytime in Settings.

---

IMPORTANT DISCLAIMERS:
• For fun and awareness. Not a medical tool: BrainRot Counter is an independent self-reflection habit tracker. It does not provide medical advice, diagnosis, or treatment.
• Not affiliated with Instagram or Meta: BrainRot Counter is an independent utility and is not endorsed, sponsored, or affiliated with Instagram, Meta Platforms, Inc., or YouTube.
```

---

## 3. Google Play Data Safety Declaration

> **User-Entered Data Note:** The only user-entered configuration in the entire application is the daily scroll limit. No personal information, survey responses, or questionnaires are requested or stored.

Use the following exact responses when filling out the Google Play Console **Data safety** questionnaire:

| Question | Value / Selection | Explanation |
|---|---|---|
| **Does your app collect or share any user data?** | **No** | The app does not declare `android.permission.INTERNET` and does not transmit or collect data off-device. |
| **Is all user data encrypted in transit?** | **N/A** | No data is collected or transmitted over any network. |
| **Can users request their data be deleted?** | **Yes** | Users can delete all history anytime via **Settings → Delete All My Data**, or by uninstalling. |
| **Does the app use third-party analytics/ads?** | **No** | Zero SDKs for analytics, ads, tracking, or telemetry. |

---

## 4. Accessibility Service Declaration (Google Play Review)

Under **Policy → Financial & Accessibility Declarations → Accessibility Service**:

### Purpose of Accessibility Service
```text
BrainRot Counter uses the Android AccessibilityService API (com.brainrotcounter.app.service.ReelsAccessibilityService) strictly to detect when the user is watching short-form reels in com.instagram.android and count vertical reel swipe transitions for the user's personal digital wellbeing awareness.
```

### Is this an accessibility tool designed specifically for people with disabilities?
- **Answer:** **No** (`isAccessibilityTool="false"`)

### How is the user informed before requesting permission?
```text
The app presents a transparent, explicit onboarding consent screen explaining that the Accessibility Service is used solely to detect the Reels screen container and count scroll events on com.instagram.android. It explicitly informs the user that:
1. No text, usernames, captions, comments, or personal messages are ever inspected or collected.
2. The app has no INTERNET permission and cannot transmit any data off the device.
3. The service can be turned off at any time in system settings or paused instantly via the Quick Settings tile.
```

### Technical Boundaries & Privacy Verification
```text
1. The service manifest declares isAccessibilityTool="false".
2. The service config filters exclusively to packageNames="com.instagram.android".
3. Event types are restricted to typeViewScrolled | typeWindowStateChanged | typeWindowContentChanged.
4. The service inspects only view resource IDs, class names, bounding boxes, and scroll delta indices (fromIndex, toIndex). It NEVER accesses text nodes or content descriptions.
5. All counting logic is computed locally on-device.
6. The service automatically ignores events and removes the overlay when paused or when non-target apps are active.
```

---

## 5. Demonstration Video Script for Google Play App Review

> **Note for App Submission:** Google Play requires a publicly accessible video link (e.g., unlisted YouTube link) demonstrating the Accessibility Service usage.

### Video Scene Breakdown (Duration: ~45 seconds)

| Time | Action | Voiceover / Text Overlay |
|---|---|---|
| **0:00 - 0:08** | Open **BrainRot Counter**. Complete the playful Medical Intake Form and arrive at the plain Accessibility Disclosure. Tap "Enable Accessibility Service". | *"BrainRot Counter uses Accessibility solely to detect short-video scrolling for mindful digital awareness."* |
| **0:08 - 0:15** | Redirected to Android Accessibility Settings. Toggle "BrainRot Counter" ON. Show Android confirmation dialog. | *"The user grants permission with clear disclosure. No text or private messages are ever read."* |
| **0:15 - 0:25** | Open Instagram and navigate to the Reels tab. The paper specimen pill appears at the top center with count `0` and a code-drawn Fresh living brain. | *"When the user enters Reels, the floating brain specimen pill appears with live scroll count."* |
| **0:25 - 0:35** | Swipe down through 3 reels. Observe count incrementing: `1`, `2`, `3` with a scale pulse micro-animation. | *"Each distinct reel swiped increments the count. Backwards swipes do not count."* |
| **0:35 - 0:40** | Pull down Android Quick Settings and tap the "Pause Tracking" tile. The overlay vanishes immediately. | *"Users can pause tracking instantly for banking and payment privacy."* |
| **0:40 - 0:45** | Open BrainRot Counter. Show updated Daily Count, dynamic goal ring, 24x7 dot heatmap, and Specimen Logbook achievements. | *"All data stays 100% private and on-device with zero internet access."* |
