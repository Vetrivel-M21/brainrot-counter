# Privacy Policy for BrainRot Counter

**Effective Date:** November 24, 2026  
**Last Updated:** November 24, 2026  
**App Name:** BrainRot Counter  
**Package:** `com.brainrotcounter.app`  

---

## 1. Overview & Core Philosophy

**BrainRot Counter** is built around a strict, privacy-first architecture designed to empower digital wellness and habit awareness without compromising user confidentiality. 

**Core Guarantee:**  
- **Zero Internet Access:** BrainRot Counter does not declare, request, or possess the `android.permission.INTERNET` permission. The app has no network stack, cannot access the web, and cannot transmit or receive information from any remote server.
- **100% Local On-Device Processing:** All calculations, scroll counters, streak statistics, and preferences are stored exclusively on your local device.
- **Zero Content Inspection:** The app never reads, inspects, logs, stores, or transmits any personal content, captions, usernames, comments, direct messages, media, or `contentDescription` attributes from any application.

---

## 2. Information We Do NOT Collect

BrainRot Counter strictly prohibits the collection of personal or sensitive data:
- **No Personal Identifiers:** We do not collect names, email addresses, phone numbers, IP addresses, advertising IDs, or device hardware fingerprints.
- **No Account Information:** The app requires no user account, registration, login, or social media integration.
- **No Content or Text:** When detecting short-video scrolling, the accessibility service inspects only technical view layout hierarchies (view resource IDs, view bounding boxes, and scrollable flags). It **never reads or accesses any text or user content**.
- **No Location Data:** We do not access GPS, Wi-Fi location, or network location.
- **No Third-Party Analytics or Trackers:** BrainRot Counter contains **zero** third-party telemetry SDKs, ad networks, or analytical trackers (no Google Analytics, no Firebase, no Meta SDK).

---

## 3. On-Device Data Storage

The following data is stored locally in private application sandbox storage on your device:
- **Daily Scroll Counts & History:** Simple integer counters representing the number of short reels scrolled per calendar day (stored in a local Room database).
- **User-Entered Data (Daily Limit Only):** The only user-entered configuration in the entire application is your daily scroll limit (clamped between 20 and 500 reels), stored in local Android DataStore Preferences. No intake survey responses, questionnaires, or personal answers are collected, requested, or stored.
- **Display Preferences:** User-configured display settings (floating brain size, opacity, auto-start, detection mode) stored in local Android DataStore Preferences.
- **Learned Layout IDs:** Hashes or identifiers of UI layout containers verified on-device to survive platform updates, stored locally.

### Data Deletion
You maintain complete control over your data:
- You can permanently purge all stored counters, streaks, and preferences at any time by navigating to **Settings → Delete All My Data** within the application.
- Uninstalling the application immediately deletes all local databases and preferences from your device.

---

## 4. Android Accessibility Service Usage

BrainRot Counter utilizes the Android `AccessibilityService` API (`ReelsAccessibilityService`) for a specific, transparent purpose:
- **Purpose:** To detect when short-video reels are currently active in the foreground and calculate the scroll count of viewed reels.
- **Scope:** Restricted exclusively to the configured target package (`com.instagram.android`). The service ignores all other applications on your device.
- **Technical Implementation:**
  - `isAccessibilityTool="false"` is declared in the service configuration.
  - The service inspects only layout container resource IDs, view bounds, and scroll event indices (`fromIndex`, `toIndex`).
  - The service **strictly avoids reading any text nodes**, accessibility text, or accessibility content descriptions.
- **Control:** You can enable or disable the Accessibility Service at any time via your device's **System Settings → Accessibility → BrainRot Counter**.

---

## 5. Overlay Window Permission (`SYSTEM_ALERT_WINDOW`)

BrainRot Counter requests the "Display over other apps" (`SYSTEM_ALERT_WINDOW`) permission solely to present a floating specimen pill at the top of your screen showing your live daily count and animated brain state. The overlay:
- Does not monitor your keystrokes or touches outside of dragging the pill itself.
- Can be dragged, resized, made translucent, or completely hidden via in-app Settings while counting continues in the background.

---

## 6. External Links & "Watch Instead"

The "Watch Instead" feature suggests curated topics for deeper, longer-form content. When you select a topic, the app fires a standard Android intent to open the YouTube application or browser (`https://www.youtube.com`). BrainRot Counter does not embed a player, does not use YouTube API keys, and does not monitor your activity once you leave the app.

---

## 7. Medical Disclaimer & Affiliation Notice

> **IMPORTANT DISCLAIMER:**  
> **For fun and awareness. Not a medical tool.**  
> BrainRot Counter is a self-reflection habit tracker intended solely for entertainment, fun, and digital habit awareness. It is not intended to diagnose, treat, cure, or prevent any mental health disorder or medical condition.  
>  
> **Not affiliated with Instagram or Meta.**  
> BrainRot Counter is an independent utility developed for personal productivity and habit mindfulness. It is not sponsored, endorsed, or affiliated with Instagram, Meta Platforms, Inc., or any of their subsidiaries.

---

## 8. Changes to This Policy

Because BrainRot Counter has no network connection, updates to this policy will only occur via application updates published on Google Play.

---

## 9. Contact Us

If you have questions, feedback, or suggestions regarding this privacy policy or our on-device architecture, please contact us:
- **Developer / Project:** BrainRot Counter Open Source Project
- **Email:** armssinfotech@gmail.com (or submit an issue on our GitHub repository)
- **Ph.no:** 8438843818
