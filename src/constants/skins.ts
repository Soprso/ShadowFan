import { fanPalettes, type FanColorId, type FanPalette } from '@/constants/fan-colors';

/**
 * Fan skins.
 *
 * Skin definitions live here — separated from all Shop UI — so the Shop can be
 * extended (e.g. premium skins via Google Play Billing) without restructuring.
 *
 * Every skin is currently free and owned. Ownership/access logic stays separate
 * from payment logic: when monetization is added later, `price` and `isOwned`
 * can be driven by billing state without touching the Shop UI.
 */
export type SkinId = 'classic' | 'midnight' | 'lagoon' | 'neon' | 'sunset';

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
  /**
   * Color configuration applied to the entire fan.
   * `null` = Classic: the fan follows the home color palette picker.
   */
  palette: SkinPalette | null;
  // --- Monetization-ready fields (all free for now) ---
  isFree: boolean;
  isOwned: boolean;
  /** Price in a future currency; `null` until monetization is added. */
  price: number | null;
};

export const fanSkins: Record<SkinId, FanSkin> = {
  classic: {
    id: 'classic',
    name: 'Classic',
    tagline: 'The original FAN look',
    palette: null,
    isFree: true,
    isOwned: true,
    price: null,
  },
  midnight: {
    id: 'midnight',
    name: 'Midnight',
    tagline: 'Deep indigo night',
    palette: {
      swatch: '#4A5599',
      blade: '#4A5599',
      rim: '#6B76C4',
      hub: '#2E3566',
      stem: '#8B95D8',
      base: '#6772BE',
      air: '#E4E8FB',
    },
    isFree: true,
    isOwned: true,
    price: null,
  },
  lagoon: {
    id: 'lagoon',
    name: 'Lagoon',
    tagline: 'Tropical teal waters',
    palette: {
      swatch: '#19A89A',
      blade: '#19A89A',
      rim: '#4FC7BA',
      hub: '#0F7A70',
      stem: '#7FD9CF',
      base: '#35B5A8',
      air: '#E4F8F5',
    },
    isFree: true,
    isOwned: true,
    price: null,
  },
  neon: {
    id: 'neon',
    name: 'Neon',
    tagline: 'Electric purple energy',
    palette: {
      swatch: '#B14BFF',
      blade: '#B14BFF',
      rim: '#CE8CFF',
      hub: '#7A1FD1',
      stem: '#DFAFFF',
      base: '#C571FF',
      air: '#F7ECFF',
    },
    isFree: true,
    isOwned: true,
    price: null,
  },
  sunset: {
    id: 'sunset',
    name: 'Sunset',
    tagline: 'Warm evening glow',
    palette: {
      swatch: '#FF8A4C',
      blade: '#FF8A4C',
      rim: '#FFB185',
      hub: '#E2602F',
      stem: '#FFC9A3',
      base: '#FFA072',
      air: '#FFF3EB',
    },
    isFree: true,
    isOwned: true,
    price: null,
  },
};

/** Display order for the Shop. */
export const SKIN_ORDER: SkinId[] = ['classic', 'midnight', 'lagoon', 'neon', 'sunset'];

/**
 * Resolves the full palette the fan should render with.
 * Classic delegates to the home color palette; other skins override all colors.
 */
export function resolveSkinPalette(skinId: SkinId, fanColor: FanColorId): FanPalette {
  const skin = fanSkins[skinId];
  if (!skin.palette) {
    return fanPalettes[fanColor];
  }
  return { id: fanColor, label: fanPalettes[fanColor].label, ...skin.palette };
}
