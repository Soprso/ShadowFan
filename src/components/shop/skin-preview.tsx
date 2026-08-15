import { StyleSheet, View } from 'react-native';

import type { FanPalette } from '@/constants/fan-colors';

type SkinPreviewProps = {
  palette: FanPalette;
  /** Diameter in pixels. Defaults to 56. */
  size?: number;
};

/** Small static mini-fan preview colored by a skin's palette. */
export function SkinPreview({ palette, size = 56 }: SkinPreviewProps) {
  const radius = size / 2;
  const ringWidth = Math.max(2, Math.round(size * 0.05));
  const bladeWidth = Math.round(size * 0.18);
  const bladeHeight = Math.round(size * 0.46);
  const hubSize = Math.round(size * 0.29);
  const hubInnerSize = Math.round(size * 0.125);

  return (
    <View style={[styles.frame, { width: size, height: size, borderRadius: radius, backgroundColor: palette.air }]}>
      <View
        style={[
          styles.ring,
          { borderRadius: radius, borderWidth: ringWidth, borderColor: palette.rim },
        ]}
      />
      <View style={[styles.blades, { width: size, height: size }]}>
        <View
          style={[
            styles.blade,
            {
              left: (size - bladeWidth) / 2,
              top: (size - bladeHeight) / 2,
              width: bladeWidth,
              height: bladeHeight,
              borderRadius: Math.round(bladeWidth / 2),
              backgroundColor: palette.blade,
              transform: [{ rotate: '0deg' }],
            },
          ]}
        />
        <View
          style={[
            styles.blade,
            {
              left: (size - bladeWidth) / 2,
              top: (size - bladeHeight) / 2,
              width: bladeWidth,
              height: bladeHeight,
              borderRadius: Math.round(bladeWidth / 2),
              backgroundColor: palette.blade,
              transform: [{ rotate: '120deg' }],
            },
          ]}
        />
        <View
          style={[
            styles.blade,
            {
              left: (size - bladeWidth) / 2,
              top: (size - bladeHeight) / 2,
              width: bladeWidth,
              height: bladeHeight,
              borderRadius: Math.round(bladeWidth / 2),
              backgroundColor: palette.blade,
              transform: [{ rotate: '240deg' }],
            },
          ]}
        />
      </View>
      <View style={[styles.hubOuter, { width: hubSize, height: hubSize, borderRadius: hubSize / 2, backgroundColor: palette.hub }]}>
        <View style={[styles.hubInner, { width: hubInnerSize, height: hubInnerSize, borderRadius: hubInnerSize / 2, backgroundColor: palette.air }]} />
      </View>
    </View>
  );
}

const styles = StyleSheet.create({
  frame: { alignItems: 'center', justifyContent: 'center', overflow: 'hidden' },
  ring: { position: 'absolute', top: 0, left: 0, right: 0, bottom: 0 },
  blades: { position: 'absolute' },
  blade: { position: 'absolute' },
  hubOuter: { alignItems: 'center', justifyContent: 'center' },
  hubInner: {},
});
