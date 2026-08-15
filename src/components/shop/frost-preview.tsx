import { View } from 'react-native';
import { useFrameCallback, useSharedValue } from 'react-native-reanimated';

import { FrostCage } from '@/components/frost-cage';
import { FrostSnowflakes, type SnowflakeSpec } from '@/components/frost-snowflakes';
import { resolveFrostColors } from '@/constants/frost';
import type { FanPalette } from '@/constants/fan-colors';
import { FAN_SPEEDS } from '@/hooks/use-fan-physics';

type FrostPreviewProps = {
  palette: FanPalette;
  /** Size of the square preview box, in pixels. Defaults to 80. */
  size?: number;
};

/** Eight small flakes tuned for the compact card — gentle constant drift. */
const PREVIEW_FLAKES: SnowflakeSpec[] = [
  { angle: -160, offset: 0.0, size: 4, color: 0, sway: 5, swaySpeed: 0.8, spin: 0.7, rise: 1 },
  { angle: -110, offset: 0.2, size: 3, color: 2, sway: 6, swaySpeed: 0.9, spin: 0.6, rise: 0.8 },
  { angle: -70, offset: 0.42, size: 4, color: 1, sway: 5, swaySpeed: 0.7, spin: 0.8, rise: 1.1 },
  { angle: -25, offset: 0.12, size: 3, color: 3, sway: 6, swaySpeed: 1.0, spin: 0.7, rise: 0.9 },
  { angle: 20, offset: 0.55, size: 4, color: 1, sway: 5, swaySpeed: 0.8, spin: 0.6, rise: 1.2 },
  { angle: 65, offset: 0.3, size: 3, color: 0, sway: 6, swaySpeed: 0.9, spin: 0.8, rise: 0.8 },
  { angle: 115, offset: 0.66, size: 4, color: 2, sway: 5, swaySpeed: 0.7, spin: 0.7, rise: 1 },
  { angle: 160, offset: 0.08, size: 3, color: 3, sway: 6, swaySpeed: 1.0, spin: 0.6, rise: 0.9 },
];

/**
 * Mini live Frost Fan preview for the Shop card. Renders the exact same
 * FrostCage tabletop assembly (same circular housing, stationary grille,
 * five-blade rotor and palette colors) as the home screen — sized so the whole
 * fan (housing + neck + base) fits the box — with a gentle constant spin and a
 * light snowflake drift, so the card shows the fan rotating and snow moving.
 */
export function FrostPreview({ palette, size = 80 }: FrostPreviewProps) {
  const rotation = useSharedValue(0);
  const snowPhase = useSharedValue(0);
  // Constant medium breeze so the card preview drifts snow regardless of the app state.
  const previewVelocity = useSharedValue<number>(FAN_SPEEDS[3]);
  const colors = resolveFrostColors(palette);
  // Housing diameter that makes the full assembly (size * 1.34 tall) fit the box.
  const bodySize = Math.round(size * 0.72);

  useFrameCallback((frame) => {
    const delta = frame.timeSincePreviousFrame ?? 0;
    rotation.value = (rotation.value + 70 * (delta / 1000)) % 360;
    snowPhase.value = (snowPhase.value + (delta / 1000) * 0.35) % 1;
  });

  return (
    <View style={{ width: size, height: size, alignItems: 'center', justifyContent: 'center' }}>
      <FrostSnowflakes
        phase={snowPhase}
        velocity={previewVelocity}
        flakes={PREVIEW_FLAKES}
        origin={{ left: size / 2, top: bodySize / 2 }}
        distanceScale={0.3}
      />
      <FrostCage size={bodySize} colors={colors} rotation={rotation} />
    </View>
  );
}
