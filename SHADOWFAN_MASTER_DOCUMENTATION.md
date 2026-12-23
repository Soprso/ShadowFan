# ShadowFan — native Android handover

The manually approved native implementation lives in [`native/`](native/) on
`migration/native-kotlin`. Open that directory as the Android Studio project.
The original React Native/Expo application remains at the repository root and on
`master` at `7e305ee3ab80fb295758d7b1cd877bf4a78ff298`. The initial Kotlin port
was `246c67d`. The native app runs independently of Expo, Metro and JavaScript.

## Architecture and migration

Kotlin sources are in `native/app/src/main/java/com/shadowstudiolabs/shadowfan/`.
`MainActivity` hosts edge-to-edge Compose navigation between Home and the Shop.
`FanModel` exposes settings and playback state as flows. Preferences DataStore
stores theme, palette, selected skin and effect, and separate sets of unlocked IDs.
Keep IDs stable across releases; they are independent of R8 class names.

On first access, `LegacyStorage` reads `@shadowfan/` keys from AsyncStorage's
`RKStorage` SQLite database in read-only mode. It imports theme, fan color, skin
and unlocks, including a recognized previously selected skin. A failed import
does not commit the migration marker or delete the source. The startup error
screen offers a retry. Only a compatible in-place update can see the original
app's private data; isolated testing packages have separate storage.

## Interface and startup

`Studio.kt` supplies shared controls, Manrope typography, charcoal and pearl
themes and mint accents. Home combines the fan stage, selectable palettes,
power, five breeze levels, timer, Shop and a rating link to the production
listing. Manrope's SIL Open Font License is bundled in
`native/app/src/main/assets/licenses/Manrope-OFL.txt`.

`LaunchScreen.kt` draws the rotating metallic emblem, ambient glow, FAN /
VIRTUAL BREEZE title, tagline, progress and studio branding. Android supplies
the initial plain surface. Progress interpolates to completed milestones:
preferences/theme (25%), skin/palette (45%), unlocks/effect (65%), local audio
profile lookup (85%) and first Home layout (100%). The 1.82-second minimum
runs alongside initialization. “Ready to relax.” precedes a 250 ms fade into
Home. Navigation and ordinary resumes do not restart the cold-launch sequence.
Ads, network access and audio decoding are not startup prerequisites.

## Fan designs, animation and audio

The Canvas renderers and `AudioProfiles.kt` use the same six selections:

| Fan | Stable ID | Offline audio |
| --- | --- | --- |
| Classic | `classic` | `fanlevel5.mp3` — original fan |
| Furnace Fan | `furnace` | `furnace.mp3` — original Furnace |
| Frost Fan | `frost` | `frost.mp3` — original Frost |
| Cosmic Vortex | `cosmic_vortex` | `cosmic_vortex.ogg` — layered computer fan and resonance |
| Titanium Storm | `titanium_storm` | `titanium_storm.ogg` — industrial turbine and low harmonics |
| Infinity Air | `infinity_air` | `infinity_air.ogg` — smooth AC airflow with minimal pitch change |

`BreezeArt.kt` renders independently selected overlays. None and Gentle Breeze
are free; Firefly Night, Petal Drift, Snowfall, Ember Glow and Aurora Flow
are rewarded unlocks. Changing the overlay does not select another audio profile.

`Motion` and audio curves follow the same accelerating and decelerating motor
velocity. `FanLoop` keeps the original three MediaPlayer loops and uses
`StemPlayer` for the newer Vorbis recordings. An IO worker decodes each selected
recording into looping body and airflow AudioTracks with independent gains.
The engine ramps up over 320 ms and crossfades running skin changes over 950 ms
once prepared. Generation checks reject stale loads. Selection preserves power,
speed and timer; changing skin while off does not start playback.

The three new recordings are Freesound CC0 1.0 sources by Ezcah, kyles and
MATRIXXX_. See [audio provenance and processing](AUDIO_ASSET_LICENSES.md) and
`native/tools/render_audio.py` (Python, NumPy, SciPy and FFmpeg/libvorbis).
The original three MP3s and `switch_sound.mp3` are inherited assets; the CC0
notice does not cover them. Retain their original rights records separately.

## Timer, notifications and rewards

`FanPlayback` holds the session state. `FanService` owns audio focus, the
media-playback foreground notification, MediaSession and playback wake lock.
Audio continues when minimized or locked. The sleep timer uses a monotonic
deadline, attenuates both voices over the final ten seconds and stops at expiry.
Transient focus loss does not extend the deadline. Notification stop, permanent
focus loss, headphone disconnection and task removal end playback. A reboot or
process death does not restore the session. See [playback details](native/PLAYBACK.md).

`Rewards.kt` requests non-personalized Google Mobile Ads rewarded ads, caches
an ad for under an hour and grants the selected item once on the reward callback.
Dismissal alone does not grant access. Unlocks persist locally. Previously
unlocked content and core playback work offline; new ad rewards require an ad.

## Build variants and R8

Use the Gradle wrapper in `native/`. The approved build used JDK 21, Java/Kotlin
target 17, Kotlin 2.2.21, AGP 8.13.2, compile/target SDK 36 and minimum API 24.
Production identity: `com.shadowstudiolabs.shadowfan`.

| Variant | ID suffix | Optimization | Ads and signing |
| --- | --- | --- | --- |
| `debug` | `.debug` | No shrinking | Google test IDs, debug key |
| `optimized` | `.optimized` | Inherits release R8 settings | Google test IDs, debug key |
| `release` | none | R8 and resource shrinking | Production IDs, external upload signing required |

`app/build.gradle.kts` uses `proguard-android-optimize.txt` and
`app/proguard-rules.pro`. Manifest-generated rules protect the activity and
service. Dependency consumer rules cover ViewModel construction, SDK adapters
and AndroidX internals. Direct resource references preserve audio and fonts.
No package-wide keep or global optimization disable is required.

The approved Nothing A015 testing APK was 7.31 MiB. R8 8.13.19 renamed 146 of
148 mapped app classes and removed unused members. This is local evidence,
not a Play Console score. AGP flags integrated resource shrinking as experimental;
the AndroidX graphics path and DataStore shared-counter libraries were packaged
without additional symbol stripping. These are local build warnings.

### Crash mapping retention

Before cleaning or rebuilding, archive `native/app/build/outputs/mapping/<variant>/`
outside Git alongside the exact artifact, checksum, version code and source
commit. Preserve `mapping.txt` for Retrace and Play crash analysis, plus
`usage.txt`, `seeds.txt`, `configuration.txt` and `resources.txt` when generated.
The reviewed test APK and reports are archived locally under
`~/ShadowFan-artifacts/optimized/d737b2c2080cf924/`. Never use its mapping for
production. Retain and verify the matching mapping for each production upload.

## Outstanding release checks

1. **Play DEX warning:** the previous production release was reported at 0%
   obfuscation against a 25% minimum, deadline February 2027. Confirm the actual
   production artifact's score in Play Console; the test APK cannot settle it.
2. **Signing:** set `SHADOWFAN_SIGNING_DIR` to the private directory containing
   `upload.jks` and `signing.json` (fields `storePassword`, `keyAlias`, `keyPassword`)
   when running `:app:bundleRelease`. Without it the release is unsigned. Compare
   the bundle signer with Play's upload certificate, not the app signing certificate.
   Keep credentials, local SDK paths and build outputs outside Git.
3. **Versioning:** `2.0.0` (code `8`) follows production code `7`. Each future
   upload requires an unused, increasing version code across Play tracks.
4. **Media playback:** confirm the foreground-service declaration in Play Console
   and supply the user-started playback, background and notification-stop demo
   described in [PLAYBACK.md](native/PLAYBACK.md).

The optimized testing package is not a production submission. Its manual review
does not validate in-place migration from a Play-signed installation.
