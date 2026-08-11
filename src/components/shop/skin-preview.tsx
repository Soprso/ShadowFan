import { StyleSheet, View } from 'react-native';

import type { FanPalette } from '@/constants/fan-colors';

type SkinPreviewProps = {
  palette: FanPalette;
};

/** Small static mini-fan preview colored by a skin's palette. */
export function SkinPreview({ palette }: SkinPreviewProps) {
  return (
    <View style={[styles.frame, { backgroundColor: palette.air }]}>
      <View style={[styles.ring, { borderColor: palette.rim }]} />
      <View style={styles.blades}>
        <View style={[styles.blade, { backgroundColor: palette.blade, transform: [{ rotate: '0deg' }] }]} />
        <View style={[styles.blade, { backgroundColor: palette.blade, transform: [{ rotate: '120deg' }] }]} />
        <View style={[styles.blade, { backgroundColor: palette.blade, transform: [{ rotate: '240deg' }] }]} />
      </View>
      <View style={[styles.hubOuter, { backgroundColor: palette.hub }]}>
        <View style={[styles.hubInner, { backgroundColor: palette.air }]} />
      </View>
    </View>
  );
}

const styles = StyleSheet.create({
  frame: { width: 56, height: 56, borderRadius: 28, alignItems: 'center', justifyContent: 'center', overflow: 'hidden' },
  ring: { position: 'absolute', top: 0, left: 0, right: 0, bottom: 0, borderRadius: 28, borderWidth: 3 },
  blades: { position: 'absolute', width: 56, height: 56 },
  blade: { position: 'absolute', left: 23, top: 15, width: 10, height: 26, borderRadius: 5 },
  hubOuter: { width: 16, height: 16, borderRadius: 8, alignItems: 'center', justifyContent: 'center' },
  hubInner: { width: 7, height: 7, borderRadius: 4 },
});
