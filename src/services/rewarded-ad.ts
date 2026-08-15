import { useEffect, useReducer } from 'react';
import { Platform } from 'react-native';

import type { RewardedAd as RewardedAdInstance } from 'react-native-google-mobile-ads';

import { REWARDED_AD_UNIT_ID } from '@/constants/ads';

/**
 * Rewarded-ad service.
 *
 * One shared RewardedAd singleton for the whole app:
 * - preloads an ad ahead of time so "Watch Ad to Unlock" can show it instantly,
 * - guarantees a reward is only reported when the SDK fires EARNED_REWARD,
 * - prevents concurrent loads/shows,
 * - reloads the next ad automatically after an ad is consumed.
 *
 * The Google Mobile Ads SDK is a NATIVE module: it only exists in binaries
 * that compiled it in (a development build via `expo prebuild` / EAS, or a
 * release build). In Expo Go — or any build made before the SDK was added —
 * importing the package throws `'RNGoogleMobileAdsModule' could not be found`
 * at module evaluation. We therefore load the package lazily inside a guard
 * and degrade to `'unavailable'` instead of crashing the app.
 *
 * Consumers only need `preloadRewardedAd()` / `showRewardedAd()` and the
 * `useRewardedAdStatus()` hook. (Web builds use `rewarded-ad.web.ts` instead.)
 */

export type RewardedAdResult = 'reward' | 'dismissed' | 'failed' | 'unavailable';

const SUPPORTED = Platform.OS !== 'web';

// Type-only import — erased at compile time, so it never evaluates the native
// module. The runtime SDK is obtained lazily via `getSdk()` below.
type GmaSdk = typeof import('react-native-google-mobile-ads');

let sdk: GmaSdk | null = null;
let sdkUnavailable = false;

/** Loads the SDK once; returns null (cached) if the native module is missing. */
function getSdk(): GmaSdk | null {
  if (sdk !== null || sdkUnavailable || !SUPPORTED) return sdk;
  try {
    // Deliberately lazy: a static import evaluates the native module at load
    // time and crashes in binaries that don't include it (e.g. Expo Go).
    // eslint-disable-next-line @typescript-eslint/no-require-imports
    sdk = require('react-native-google-mobile-ads');
  } catch {
    // Native module not present (e.g. Expo Go) — stay functional, no ads.
    sdkUnavailable = true;
  }
  return sdk;
}

const delay = (ms: number) => new Promise<void>((resolve) => setTimeout(resolve, ms));
const LOAD_WAIT_MS = 15_000;

let initialized = false;
let ad: RewardedAdInstance | null = null;
let loaded = false;
let loading = false;
let showing = false;
let rewardEarned = false;
let pendingResolve: ((result: RewardedAdResult) => void) | null = null;
const listeners = new Set<() => void>();

function notify() {
  listeners.forEach((listener) => listener());
}

function subscribe(listener: () => void): () => void {
  listeners.add(listener);
  return () => listeners.delete(listener);
}

function ensureInitialized() {
  if (!SUPPORTED || initialized) return;
  const current = getSdk();
  if (!current) return;
  initialized = true;
  current
    .MobileAds()
    .initialize()
    .catch(() => {});
}

function getAd(): RewardedAdInstance | null {
  if (!SUPPORTED) return null;
  if (ad) return ad;
  const current = getSdk();
  if (!current) return null;

  ad = current.RewardedAd.createForAdRequest(REWARDED_AD_UNIT_ID, {
    // Simpler privacy posture for now; revisit with a full UMP consent flow
    // before enabling personalized ads.
    requestNonPersonalizedAdsOnly: true,
  });

  ad.addAdEventListener(current.RewardedAdEventType.LOADED, () => {
    loaded = true;
    loading = false;
    notify();
  });

  ad.addAdEventListener(current.RewardedAdEventType.EARNED_REWARD, () => {
    // The ONLY path that counts as an unlock — fired by the SDK when the user
    // completes the required ad interaction.
    rewardEarned = true;
  });

  ad.addAdEventListener(current.AdEventType.ERROR, () => {
    const wasShowing = showing;
    loaded = false;
    loading = false;
    showing = false;
    const resolve = pendingResolve;
    pendingResolve = null;
    if (wasShowing) resolve?.('failed');
    notify();
    // No auto-reload here: a failing load would otherwise loop. The next load
    // happens on the next explicit preload / Watch-Ad tap (or after a closed
    // ad), which keeps retries user-driven.
  });

  ad.addAdEventListener(current.AdEventType.CLOSED, () => {
    loaded = false;
    if (showing) {
      showing = false;
      const resolve = pendingResolve;
      pendingResolve = null;
      // Reward only if EARNED_REWARD fired before the ad closed.
      resolve?.(rewardEarned ? 'reward' : 'dismissed');
      rewardEarned = false;
      notify();
    }
    // Ad consumed — start loading the next one so the next tap is instant.
    reload();
  });

  return ad;
}

function reload() {
  if (!SUPPORTED || !ad || showing || loaded || loading) return;
  loading = true;
  notify();
  ad.load();
}

/** Starts loading the rewarded ad (no-op if one is already loading/loaded). */
export function preloadRewardedAd(): void {
  if (!SUPPORTED) return;
  ensureInitialized();
  const current = getAd();
  if (!current || loaded || loading) return;
  loading = true;
  notify();
  current.load();
}

/**
 * Shows the rewarded ad and resolves with the outcome.
 *
 * - `'reward'`     → the SDK fired EARNED_REWARD: the user may be unlocked.
 * - `'dismissed'`  → the ad closed without a reward: do NOT unlock.
 * - `'failed'`     → the ad could not be loaded/shown: do NOT unlock.
 * - `'unavailable'`→ ads are not supported here (web, or no native module).
 */
export async function showRewardedAd(): Promise<RewardedAdResult> {
  if (!SUPPORTED) return 'unavailable';
  const current = getAd();
  if (!current) return 'unavailable';
  if (showing) return 'failed';

  if (!loaded) {
    // Ad not ready yet — start a load and wait briefly for it.
    preloadRewardedAd();
    if (loading) {
      const deadline = Date.now() + LOAD_WAIT_MS;
      while (loading && !loaded && Date.now() < deadline) {
        await delay(200);
      }
    }
  }

  if (!loaded) return 'failed';

  showing = true;
  rewardEarned = false;
  notify();

  const outcome = new Promise<RewardedAdResult>((resolve) => {
    pendingResolve = resolve;
  });

  try {
    await current.show();
  } catch {
    // The ad could not be presented.
    showing = false;
    pendingResolve = null;
    loaded = false;
    notify();
    return 'failed';
  }

  // Resolves on CLOSED with 'reward' or 'dismissed'.
  return outcome;
}

/** Reactive status for UI: is an ad ready to show right now? */
export function useRewardedAdStatus(): { ready: boolean; loading: boolean; supported: boolean } {
  const [, forceUpdate] = useReducer((value: number) => value + 1, 0);

  useEffect(() => {
    preloadRewardedAd();
    return subscribe(forceUpdate);
  }, []);

  return { ready: loaded && !showing, loading: loading || showing, supported: SUPPORTED };
}
