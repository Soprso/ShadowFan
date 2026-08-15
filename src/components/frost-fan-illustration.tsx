import { StyleSheet, View } from 'react-native';
import { useFrameCallback, useSharedValue } from 'react-native-reanimated';
import type { SharedValue } from 'react-native-reanimated';

import { FrostCage } from '@/components/frost-cage';
import { FrostSnowflakes, type SnowflakeSpec } from '@/components/frost-snowflakes';
import { resolveFrostColors } from '@/constants/frost';
import type { FanPalette } from '@/constants/fan-colors';
import type { FanTheme } from '@/constants/fan-theme';

type FrostFanIllustrationProps = {
  isOn: boolean;
  speed: number;
  effectiveVelocity: SharedValue<number>;
  palette: FanPalette;
  theme: FanTheme;
};

const SNOWFLAKES: SnowflakeSpec[] = [
  { angle: -170, offset: 0.0, size: 5, color: 0, sway: 7, swaySpeed: 0.9, spin: 0.6, rise: 1 },
  { angle: -140, offset: 0.13, size: 4, color: 2, sway: 9, swaySpeed: 0.7, spin: 0.8, rise: 0.7 },
  { angle: -112, offset: 0.3, size: 5, color: 1, sway: 6, swaySpeed: 1.1, spin: 0.5, rise: 1.3 },
  { angle: -86, offset: 0.05, size: 4, color: 3, sway: 8, swaySpeed: 0.8, spin: 1, rise: 0.9 },
  { angle: -58, offset: 0.42, size: 5, color: 1, sway: 7, swaySpeed: 1.0, spin: 0.7, rise: 1.1 },
  { angle: -30, offset: 0.18, size: 4, color: 0, sway: 10, swaySpeed: 0.6, spin: 0.9, rise: 0.8 },
  { angle: -4, offset: 0.55, size: 6, color: 1, sway: 6, swaySpeed: 0.9, spin: 0.5, rise: 1.4 },
  { angle: 24, offset: 0.34, size: 4, color: 3, sway: 9, swaySpeed: 0.7, spin: 0.8, rise: 0.9 },
  { angle: 52, offset: 0.68, size: 5, color: 2, sway: 7, swaySpeed: 1.1, spin: 0.6, rise: 1.2 },
  { angle: 82, offset: 0.22, size: 4, color: 0, sway: 8, swaySpeed: 0.8, spin: 0.9, rise: 0.7 },
  { angle: 110, offset: 0.5, size: 5, color: 1, sway: 6, swaySpeed: 0.9, spin: 0.7, rise: 1.0 },
  { angle: 138, offset: 0.08, size: 4, color: 2, sway: 10, swaySpeed: 0.7, spin: 0.8, rise: 0.8 },
  { angle: 162, offset: 0.75, size: 5, color: 3, sway: 7, swaySpeed: 1.0, spin: 0.6, rise: 1.1 },
  { angle: -150, offset: 0.6, size: 4, color: 0, sway: 8, swaySpeed: 0.8, spin: 1, rise: 0.9 },
];

// Snowflakes originate from the exact housing center: the housing (246px) is
// centered in the 292px-wide scene at left 23, top 0, so its center is x 146,
// y 123.
const SNOW_ORIGIN = { left: 146, top: 123 };

// Restrained cold glow behind the housing, centered on the housing center.
const GLOW_SIZE = 271;
const GLOW_LEFT = 146 - GLOW_SIZE / 2;
const GLOW_TOP = 123 - GLOW_SIZE / 2;

/**
 * The Frost Fan skin — a clean tabletop fan designed for cold airflow: a
 * frosted circular housing, a dark stationary grille, palette-colored blades
 * spinning around the exact center, a short neck and a rounded base. The
 * snowflake breeze drifts from the housing center, driven by the same shared
 * velocity as the classic and Furnace fans; snowflakes keep their fixed icy
 * colors.
 */
export function FrostFanIllustration({ isOn, speed, effectiveVelocity, palette, theme }: FrostFanIllustrationProps) {
  const rotation = useSharedValue(0);
  const snowPhase = useSharedValue(0);
  const colors = resolveFrostColors(palette);

  useFrameCallback((frame) => {
    const delta = frame.timeSincePreviousFrame ?? 0;
    rotation.value = (rotation.value + effectiveVelocity.value * (delta / 1000)) % 360;
    snowPhase.value = (snowPhase.value + effectiveVelocity.value * (delta / 1000) / 340) % 1;
  });

  return (
    <View style={styles.scene} accessible accessibilityLabel={isOn ? `Frost fan on, speed ${speed}` : 'Frost fan off'}>
      <View style={[styles.glow, { backgroundColor: colors.glow }]} />
      <FrostSnowflakes phase={snowPhase} velocity={effectiveVelocity} flakes={SNOWFLAKES} origin={SNOW_ORIGIN} />
      <View style={[styles.shadow, { backgroundColor: theme.shadow }]} />
      <FrostCage size={246} colors={colors} rotation={rotation} elevated />
    </View>
  );
}

const styles = StyleSheet.create({
  scene: { width: 292, height: 362, alignItems: 'center', justifyContent: 'flex-start' },
  glow: { position: 'absolute', left: GLOW_LEFT, top: GLOW_TOP, width: GLOW_SIZE, height: GLOW_SIZE, borderRadius: GLOW_SIZE / 2, opacity: 0.5 },
  shadow: { position: 'absolute', bottom: 0, width: 190, height: 22, borderRadius: 100, transform: [{ scaleX: 1.15 }] },
});
