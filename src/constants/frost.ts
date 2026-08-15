import type { FanPalette } from '@/constants/fan-colors';
import { shadeColor } from '@/constants/furnace';

/**
 * Frost Fan color system.
 *
 * Every Frost Fan element color is DERIVED from the user-selected palette so
 * the whole fan responds when the palette changes, while keeping a visual
 * hierarchy that matches the reference tabletop fan: a clean light frosted
 * shell, a dark protective grille, palette-colored blades, a mechanical hub
 * using the palette's dark accent, and a dark neck/base.
 * The Frost identity stays recognizable through the icy light tints (frost
 * edge highlight, ice nubs, cold glow) rather than heavy decoration.
 * Snowflake particles intentionally keep their own icy colors (not derived).
 */
export type FrostColors = {
  /** Frosted outer shell — light icy tint of the selected color. */
  shell: string;
  /** Thin plastic rim on the shell edge — slightly darker tint. */
  shellRim: string;
  /** Inner face (vent area) behind the grille. */
  face: string;
  /** Protective grille ring, spokes and concentric rings — dark shade. */
  grille: string;
  /** Fan blades — the selected palette color. */
  blade: string;
  /** Blade edge definition — darker shade. */
  bladeEdge: string;
  /** Accent ring around the hub — the palette's rim tone. */
  rim: string;
  /** Center hub cap — the palette's dark accent. */
  hub: string;
  /** Motor housing behind the hub cap. */
  motor: string;
  /** Inner motor ring — dark accent shade. */
  motorDark: string;
  /** Short neck / support column. */
  stem: string;
  /** Rounded tabletop base. */
  base: string;
  /** Hub anchor dot + base highlight — icy light tint. */
  highlight: string;
  /** Restrained cold glow behind the housing. */
  glow: string;
  /** Thin frost edge highlight inside the face. */
  frostRing: string;
  /** Ice buildup nubs along the lower face — pale icy tint. */
  crystal: string;
};

/** Derives the complete Frost Fan color set from the selected palette. */
export function resolveFrostColors(palette: FanPalette): FrostColors {
  return {
    shell: shadeColor(palette.blade, 0.78),
    shellRim: shadeColor(palette.blade, 0.3),
    face: shadeColor(palette.blade, 0.55),
    grille: shadeColor(palette.blade, -0.56),
    blade: palette.blade,
    bladeEdge: shadeColor(palette.blade, -0.24),
    rim: palette.rim,
    hub: palette.hub,
    motor: shadeColor(palette.hub, -0.28),
    motorDark: shadeColor(palette.hub, -0.52),
    stem: shadeColor(palette.blade, -0.5),
    base: shadeColor(palette.blade, -0.44),
    highlight: shadeColor(palette.blade, 0.52),
    glow: shadeColor(palette.blade, 0.88),
    frostRing: shadeColor(palette.blade, 0.6),
    crystal: shadeColor(palette.blade, 0.7),
  };
}
