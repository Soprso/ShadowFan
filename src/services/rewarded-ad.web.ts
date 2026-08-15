/**
 * Web stub for the rewarded-ad service.
 *
 * Google Mobile Ads is a native-only SDK, so on web every operation degrades
 * gracefully to `'unavailable'` — the Shop keeps working and simply never
 * unlocks via ads on web.
 */

export type RewardedAdResult = 'reward' | 'dismissed' | 'failed' | 'unavailable';

/** No-op: rewarded ads are not supported on web. */
export function preloadRewardedAd(): void {}

/** Always reports that ads are unavailable on web. */
export async function showRewardedAd(): Promise<RewardedAdResult> {
  return 'unavailable';
}

/** Web has no ads: never ready, never loading. */
export function useRewardedAdStatus(): { ready: boolean; loading: boolean; supported: boolean } {
  return { ready: false, loading: false, supported: false };
}
