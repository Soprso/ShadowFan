import { fanPalettes, type FanColorId, type FanPalette } from '@/constants/fan-colors';

/**
 * Fan skins.
 *
 * Skin definitions live here — separated from all Shop UI — so the Shop can be
 * extended (e.g. premium skins via Google Play Billing) without restructuring.
 *
 * Access is driven by `unlockType` + a persisted unlock state (see
 * `use-skin-unlocks`). Unlock logic stays separate from payment logic, so new
 * entitlement types (`purchase`, `subscription`, …) can be added without
 * touching the Shop UI.
 */
export type SkinId = 'classic' | 'furnace' | 'frost';

/** How a skin renders: the classic three-blade fan or a custom design. */
export type SkinVariant = 'classic' | 'furnace' | 'frost';

/** How a skin is granted. `purchase` is reserved for future monetization. */
export type UnlockType = 'free' | 'rewardedAd' | 'purchase';

export type SkinPalette = {
  swatch: string;
  blade: string;
  rim: string;
  hub: string;
  stem: string;
  base: string;
  air: string;
};

export type FanSkin = {
  id: SkinId;
  name: string;
  tagline: string;
  variant: SkinVariant;
  /**
   * Color configuration applied to the fan.
   * `null` = the fan follows the home color palette picker (Classic fan, and
   * the Furnace Fan's accent elements).
   */
  palette: SkinPalette | null;
  /** Operating sound, driven by the same breeze-level playback-rate logic. */
  audioSource: number;
  /** Subtle atmospheric Home-screen background behind the fan; `null` = none. */
  background: number | null;
  /**
   * Aspect ratio (width / height) of the background image, used to size the
   * full-width Home-screen band without cropping or distortion.
   */
  backgroundAspect: number | null;
  /**
   * How this skin is granted:
   * - `free`        → always available (the original FAN).
   * - `rewardedAd`  → unlocked once, by completing a rewarded ad.
   * - `purchase`    → reserved for future monetization.
   */
  unlockType: UnlockType;
};

export const fanSkins: Record<SkinId, FanSkin> = {
  classic: {
    id: 'classic',
    name: 'Classic',
    tagline: 'The original FAN look',
    variant: 'classic',
    palette: null,
    audioSource: require('@/assets/audio/fanlevel5.mp3'),
    background: null,
    backgroundAspect: null,
    unlockType: 'free',
  },
  furnace: {
    id: 'furnace',
    name: 'Furnace Fan',
    tagline: 'Industrial heat machine',
    variant: 'furnace',
    palette: null,
    audioSource: require('@/assets/audio/furnace.mp3'),
    background: require('@/assets/images/fire.png'),
    // fire.png is 740×329.
    backgroundAspect: 740 / 329,
    unlockType: 'rewardedAd',
  },
  frost: {
    id: 'frost',
    name: 'Frost Fan',
    tagline: 'Frozen air turbine',
    variant: 'frost',
    palette: null,
    audioSource: require('@/assets/audio/frost.mp3'),
    background: require('@/assets/images/frost.png'),
    // frost.png is 740×493.
    backgroundAspect: 740 / 493,
    unlockType: 'rewardedAd',
  },
};

/** Display order for the Shop. */
export const SKIN_ORDER: SkinId[] = ['classic', 'furnace', 'frost'];

/**
 * Resolves the full palette the fan should render with.
 * Skins with `palette: null` delegate to the home color palette picker;
 * other skins override all colors.
 */
export function resolveSkinPalette(skinId: SkinId, fanColor: FanColorId): FanPalette {
  const skin = fanSkins[skinId];
  if (!skin.palette) {
    return fanPalettes[fanColor];
  }
  return { id: fanColor, label: fanPalettes[fanColor].label, ...skin.palette };
}
