# Tracer 7 Settings

A small offline Android reference app for saving the current suspension and tire-pressure settings of a Yamaha Tracer 7.

## Included screens

Swipe left or right between five pages:

1. Front fork rebound damping: **0–18 clicks**, standard **6**.
2. Rear shock spring preload: **positions 1–24**, standard **11**.
3. Rear shock rebound damping: **0–21 clicks**, standard **6**.
4. Front tire cold pressure: **225 kPa / 2.25 bar / 33 psi**.
5. Rear tire cold pressure: **250 kPa / 2.50 bar / 36 psi**.

Each page shows the relevant owner-manual image and instructions. Every selected value is saved immediately on the phone. Tire measurements can be recorded in 5 kPa (0.05 bar) steps; the recording slider is not an approved safe-pressure range.

## Download the APK

Open **Releases** on the right side of the repository and download `Tracer7Suspension.apk` from the latest release. GitHub Actions also keeps the APK as a workflow artifact.

## Build locally

Requirements: JDK 17, Android SDK 35, and Gradle 8.11.1.

```bash
gradle :app:assembleDebug
```

The APK is created at `app/build/outputs/apk/debug/app-debug.apk`.

## Safety and source

The numeric ranges and instructions were transcribed from the owner-manual pages supplied for this project. Verify that they match the exact motorcycle model and year before making changes. Stop gently at the suspension adjuster's limit; never force it beyond its specified range. Check tire pressure cold before every ride. The supplied manual gives the same pressure for one or two persons and a maximum vehicle load of 177 kg, including rider, passenger, cargo, and accessories.

Manual images and motorcycle-specific documentation remain copyright of their respective owner and are included only as in-app adjustment references.
