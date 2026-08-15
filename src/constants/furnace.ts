import type { FanPalette } from '@/constants/fan-colors';

/**
 * Furnace Fan color system.
 *
 * Every Furnace Fan element color is DERIVED from the user-selected palette so
 * the whole fan responds when the palette changes, while keeping a visual
 * hierarchy: blades use the selected color, the cage/frame uses a darker shade,
 * the hub uses the palette's dark accent, and highlights use a lighter shade.
 * Fire/ember particles intentionally keep their own heat colors (not derived).
 */
export type FurnaceColors = {
  /** Outer cage frame. */
  frame: string;
  /** Cage grid bars. */
  bar: string;
  /** Dark background behind the rotor inside the cage. */
  vent: string;
  /** Fan blades — the selected palette color. */
  blade: string;
  /** Accent rim inside the cage + motor ring border — lighter palette tint. */
  rim: string;
  /** Motor center — the palette's dark accent. */
  hub: string;
  /** Central motor housing. */
  motor: string;
  /** Motor ring background. */
  motorDark: string;
  /** Stem / column. */
  stem: string;
  /** Base platform. */
  base: string;
  /** Base highlight. */
  highlight: string;
};

/** Linear shade: negative darkens toward black, positive lightens toward white. */
export function shadeColor(hex: string, factor: number): string {
  const value = hex.replace('#', '');
  const full = value.length === 3 ? value.split('').map((c) => c + c).join('') : value;
  const int = parseInt(full, 16);
  const target = factor < 0 ? 0 : 255;
  const amount = Math.abs(factor);
  const channel = (raw: number) => {
    const mixed = Math.round(raw + (target - raw) * amount);
    return Math.max(0, Math.min(255, mixed)).toString(16).padStart(2, '0');
  };
  return `#${channel((int >> 16) & 255)}${channel((int >> 8) & 255)}${channel(int & 255)}`;
}

/** Derives the complete Furnace Fan color set from the selected palette. */
export function resolveFurnaceColors(palette: FanPalette): FurnaceColors {
  return {
    frame: shadeColor(palette.blade, -0.42),
    bar: shadeColor(palette.blade, -0.22),
    vent: shadeColor(palette.hub, -0.58),
    blade: palette.blade,
    rim: palette.rim,
    hub: palette.hub,
    motor: shadeColor(palette.hub, -0.18),
    motorDark: shadeColor(palette.hub, -0.42),
    stem: shadeColor(palette.hub, -0.3),
    base: shadeColor(palette.blade, -0.32),
    highlight: shadeColor(palette.blade, 0.32),
  };
}
