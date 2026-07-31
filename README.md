# Tracer 7 Suspension

A small offline Android reference app for saving the current suspension settings of a Yamaha Tracer 7.

## Included screens

Swipe left or right between three pages:

1. Front fork rebound damping: **0–18 clicks**, standard **6**.
2. Rear shock spring preload: **positions 1–24**, standard **11**.
3. Rear shock rebound damping: **0–21 clicks**, standard **6**.

Each page shows the relevant adjuster image and manual instructions. The selected value is constrained to the manual's valid range and saved immediately on the phone.

## Download the APK

Open **Releases** on the right side of the repository and download `Tracer7Suspension.apk` from the latest release. GitHub Actions also keeps the APK as a workflow artifact.

## Build locally

Requirements: JDK 17, Android SDK 35, and Gradle 8.11.1.

```bash
gradle :app:assembleDebug
```

The APK is created at `app/build/outputs/apk/debug/app-debug.apk`.

## Safety and source

The numeric ranges and instructions were transcribed from the owner-manual pages supplied for this project. Verify that they match the exact motorcycle model and year before making changes. Stop gently at the adjuster's limit; never force an adjuster beyond its specified range.

Manual images and motorcycle-specific documentation remain copyright of their respective owner and are included only as in-app adjustment references.
