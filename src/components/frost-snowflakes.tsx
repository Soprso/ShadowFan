import { StyleSheet, View } from 'react-native';
import Animated, { useAnimatedStyle } from 'react-native-reanimated';
import type { SharedValue } from 'react-native-reanimated';

import { FAN_SPEEDS } from '@/hooks/use-fan-physics';

/** Fixed icy colors for the snowflake drift — intentionally not palette-derived. */
const SNOW_COLORS = ['#FFFFFF', '#E4F7FF', '#C9EEFF', '#ABE3FF'] as const;

export type SnowflakeSpec = {
  angle: number;
  offset: number;
  size: number;
  color: number;
  sway: number;
  swaySpeed: number;
  spin: number;
  rise: number;
};

type FrostSnowflakesProps = {
  /** Drift phase (0..1), advanced by the owner from the shared breeze velocity. */
  phase: SharedValue<number>;
  velocity: SharedValue<number>;
  flakes: SnowflakeSpec[];
  /** Center of the flake field (typically the fan's cage center). */
  origin: { left: number; top: number };
  /** Multiplies outward distance, sway and rise — smaller previews pass < 1. */
  distanceScale?: number;
};

/**
 * Lightweight snowflake drift for the Frost Fan. Flakes flow outward from the
 * cage center with a perpendicular sway, gentle rise and a twinkle spin,
 * driven by the shared breeze velocity — same pattern as the Furnace embers.
 * Shared by the home screen and the Shop card preview.
 */
export function FrostSnowflakes({ phase, velocity, flakes, origin, distanceScale = 1 }: FrostSnowflakesProps) {
  return (
    <View pointerEvents="none" style={[styles.layer, { left: origin.left, top: origin.top }]}>
      {flakes.map((flake, index) => (
        <Flake key={`${flake.angle}-${flake.offset}-${index}`} flake={flake} phase={phase} velocity={velocity} distanceScale={distanceScale} />
      ))}
    </View>
  );
}

function Flake({ flake, phase, velocity, distanceScale }: { flake: SnowflakeSpec; phase: SharedValue<number>; velocity: SharedValue<number>; distanceScale: number }) {
  const radians = (flake.angle * Math.PI) / 180;
  const perpendicular = radians + Math.PI / 2;
  const flakeStyle = useAnimatedStyle(() => {
    const progress = (phase.value + flake.offset) % 1;
    const power = Math.min(velocity.value / FAN_SPEEDS[5], 1);
    const distance = (26 + progress * (58 + power * 60)) * distanceScale;
    const sway = Math.sin(progress * Math.PI * 2 * flake.swaySpeed + flake.angle) * (5 + power * flake.sway * 1.6) * distanceScale;
    const rise = power * progress * 20 * flake.rise * distanceScale;
    return {
      opacity: power * Math.sin(Math.PI * progress) * 0.9,
      transform: [
        { translateX: Math.cos(radians) * distance + Math.cos(perpendicular) * sway },
        { translateY: Math.sin(radians) * distance + Math.sin(perpendicular) * sway - rise },
        { rotate: `${progress * 360 * flake.spin}deg` },
        { scale: 0.7 + power * 0.55 },
      ],
    };
  });
  return (
    <Animated.View
      style={[
        styles.flake,
        {
          width: flake.size,
          height: flake.size,
          borderRadius: flake.size * 0.2,
          backgroundColor: SNOW_COLORS[flake.color],
        },
        flakeStyle,
      ]}
    />
  );
}

const styles = StyleSheet.create({
  layer: { position: 'absolute', zIndex: 4 },
  flake: { position: 'absolute', left: 0, top: 0 },
});
