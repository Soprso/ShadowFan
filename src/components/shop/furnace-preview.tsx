import { useFrameCallback, useSharedValue } from 'react-native-reanimated';

import { FurnaceCage } from '@/components/furnace-cage';
import { resolveFurnaceColors } from '@/constants/furnace';
import type { FanPalette } from '@/constants/fan-colors';

type FurnacePreviewProps = {
  palette: FanPalette;
  /** Side length of the square cage preview, in pixels. Defaults to 80. */
  size?: number;
};

/**
 * Mini live Furnace Fan preview for the Shop card. Renders the exact same
 * FurnaceCage component (same four-blade geometry, cage and palette colors)
 * as the home screen, just smaller, with a gentle constant spin.
 */
export function FurnacePreview({ palette, size = 80 }: FurnacePreviewProps) {
  const rotation = useSharedValue(0);
  const colors = resolveFurnaceColors(palette);

  useFrameCallback((frame) => {
    rotation.value = (rotation.value + 70 * ((frame.timeSincePreviousFrame ?? 0) / 1000)) % 360;
  });

  return <FurnaceCage size={size} colors={colors} rotation={rotation} />;
}
