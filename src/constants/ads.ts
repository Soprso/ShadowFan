/**
 * Google AdMob — centralized configuration (single source of truth).
 *
 * Every AdMob identifier used at runtime lives in this file. No ad unit ID
 * should be hardcoded anywhere else in the app.
 *
 * ------------------------------------------------------------------
 * PRODUCTION (enabled — current state of this release)
 * ------------------------------------------------------------------
 * `USE_PRODUCTION_ADS` is `true`: the rewarded ad unit resolves to the
 * production Android ad unit (`REWARDED_AD_UNIT_ID_PRODUCTION`), so real,
 * paying impressions are served. This is the single switch that controls
 * which ad unit the app requests at runtime.
 *
 * ------------------------------------------------------------------
 * DEVELOPMENT / TESTING (how to switch back)
 * ------------------------------------------------------------------
 * To test ads without generating production impressions, set
 * `USE_PRODUCTION_ADS` to `false` below — the rewarded ad then resolves to
 * Google's official Android TEST ad unit (`REWARDED_AD_UNIT_ID_TEST`).
 * Everything else (the runtime service in `src/services/rewarded-ad.ts`)
 * is unchanged; only this flag flips test vs. real ads.
 *
 * The Android App ID in `app.json` (the `react-native-google-mobile-ads`
 * config plugin, `androidAppId`) is the production App ID
 * (`ca-app-pub-3016810609761058~8783929410`) — that ID is baked into the
 * native manifest at build time and is safe to ship in every build; it does
 * not serve ads by itself. Only the ad unit above decides test vs. real ads.
 *
 * The plugin's `iosAppId` currently uses Google's iOS TEST App ID
 * (`ca-app-pub-3940256099942544~1458002511`) until an iOS AdMob app exists.
 *
 * AdMob app:   FAN — Virtual Breeze
 * Android pkg: com.shadowstudiolabs.shadowfan
 */

/**
 * `true` = production ads (the final Google Play release).
 * `false` = Google's official test ad unit (development/testing only).
 */
export const USE_PRODUCTION_ADS = true;

/** Production AdMob App ID (Android). */
export const ADMOB_APP_ID_ANDROID_PRODUCTION = 'ca-app-pub-3016810609761058~8783929410';

/** Production Rewarded Ad Unit ID (Android). */
export const REWARDED_AD_UNIT_ID_PRODUCTION = 'ca-app-pub-3016810609761058/8024597694';

/** Google's official Android TEST Rewarded Ad Unit ID (dev/testing only). */
export const REWARDED_AD_UNIT_ID_TEST = 'ca-app-pub-3940256099942544/5224354917';

/** The rewarded ad unit used at runtime (production, unless the flag is flipped for testing). */
export const REWARDED_AD_UNIT_ID = USE_PRODUCTION_ADS
  ? REWARDED_AD_UNIT_ID_PRODUCTION
  : REWARDED_AD_UNIT_ID_TEST;
