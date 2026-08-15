# FAN — Android Production Release Report

**Date:** August 11, 2026
**Project:** ShadowFan → FAN (Expo SDK 57 / React Native)

---

## Summary

The app has been rebranded from **ShadowFan** to **FAN** with a new application icon
(`assets/images/fan-icon1.png`), and a new Android production AAB has been built and
verified with EAS Build. The Android package ID, EAS project identity, and all existing
app functionality were preserved.

---

## 1. Files Changed

| File | Change |
|---|---|
| `app.json` | `name` → `"FAN"`; `icon` → `./assets/images/fan-icon1.png`; adaptive icon updated to FAN branding |
| `assets/images/fan-icon-adaptive.png` | **New** — 1024×1024 derived adaptive-icon foreground: full propeller + "FAN" design fitted inside the Android adaptive-icon safe zone (66/108) on a dark `#181820` background. The original image was not modified. |
| `assets/images/fan-icon-monochrome.png` | **New** — 1024×1024 white silhouette for Android 13+ themed icons (replaces the Expo template logo). |

No app UI, hooks, or functionality were modified. Removed features (Shop, skin system,
loading video, subscriptions, accounts, MongoDB) were **not** reintroduced. `expo-audio`,
`expo-router`, and all existing plugins remain intact.

---

## 2. Final App Name

```
FAN
```

---

## 3. Final Android Package ID

```
com.shadowstudiolabs.shadowfan
```

Unchanged, as required — the app remains linked to the existing EAS project.

---

## 4. Icon Path

```
./assets/images/fan-icon1.png
```

- **File exists:** ✅ (1024×1536, 8-bit RGBA, non-interlaced)
- Original file was **not** moved, deleted, or modified.
- The image is a portrait (2:3) design (propeller + "FAN" text). Because Android
  adaptive icons are square with a circular/rounded mask over the central safe zone,
  a square-safe adaptive foreground was derived from the image (see adaptive icon
  section) so the full design remains visible on modern Android home screens.

---

## 5. Android Adaptive Icon

Previous configuration used the **Expo template defaults** (blue Expo logo + light blue
background). New configuration:

```json
"adaptiveIcon": {
  "backgroundColor": "#181820",
  "foregroundImage": "./assets/images/fan-icon-adaptive.png",
  "monochromeImage": "./assets/images/fan-icon-monochrome.png"
}
```

- `foregroundImage` — derived 1024×1024 asset with the full FAN design centered in the
  adaptive safe zone.
- `backgroundColor` — dark `#181820`, matching the icon's design background.
- `monochromeImage` — derived FAN silhouette for Android 13+ themed icons.
- The old Expo-template `backgroundImage` was removed (it would never be visible behind
  the opaque new foreground, and referenced stale template branding).

---

## 6. TypeScript Result

```
npx tsc --noEmit
```

**Result: ✅ PASS** (exit code 0, no errors)

---

## 7. Expo Config Result

```
npx expo config --type public
```

**Result: ✅ PASS** — config resolves cleanly:

- `name`: `FAN`
- `sdkVersion`: `57.0.0`
- `icon`: `./assets/images/fan-icon1.png`
- `android.package`: `com.shadowstudiolabs.shadowfan`
- `android.adaptiveIcon`: foreground/background/monochrome all resolve to the new assets
- `extra.eas.projectId`: `ca2cad1c-c335-4d34-b27c-6447dccf58e1` (unchanged)
- No icon warnings or errors.

---

## 8. Git Commit

```
301206b  Update FAN app branding and icon
```

- Exactly `git add app.json` + `git commit -m "Update FAN app branding and icon"` per the
  requested instruction.
- Note: the icon image files (`fan-icon1.png`, `fan-icon-adaptive.png`,
  `fan-icon-monochrome.png`, `fan-icon.png`) remain **untracked**. The EAS build still
  included them (EAS archives all non-gitignored files). Recommended follow-up: commit
  these assets for full reproducibility.

---

## 9. EAS Build Result

```
npx eas-cli@latest build --platform android --profile production
```

| Field | Value |
|---|---|
| **Status** | ✅ **finished** (success) |
| **Build ID** | `e46cf724-e0a7-4950-8b54-97ba2a4ab66d` |
| **Platform** | Android |
| **Profile** | production (store distribution) |
| **SDK Version** | 57.0.0 |
| **Version** | 1.0.0 |
| **Android versionCode** | **3** *(auto-incremented from 2 ✓)* |
| **Commit** | `301206b` (Update FAN app branding and icon) |
| **Started** | 8/11/2026, 10:03 AM |
| **Finished** | 8/11/2026, 10:16 AM |

**Build logs:**
https://expo.dev/accounts/rshadowmonarchs-team/projects/shadowfan/builds/e46cf724-e0a7-4950-8b54-97ba2a4ab66d

**Production AAB artifact:**
https://expo.dev/artifacts/eas/9JwYZngtuEsGTYosSo5XWYxLlXoSfGHK5QSYpgW0oNs.aab

> The app was **not** submitted to Google Play — the production AAB was created only,
> as requested.

---

## 10. Notes / Follow-ups

1. **Commit icon assets** — `fan-icon1.png`, `fan-icon-adaptive.png`,
   `fan-icon-monochrome.png` (and unused `fan-icon.png`) are untracked; committing them
   makes the repo fully reproducible.
2. **iOS icon** — still uses the Expo template liquid-glass icon (`./assets/expo.icon`).
   This build was Android-only; update before an iOS release.
3. **Google Play submission** — ready when needed (versionCode 3, AAB artifact above).
