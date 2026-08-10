import { Pressable, StyleSheet, View } from 'react-native';

import { fanPalettes, type FanColorId } from '@/constants/fan-colors';
import type { FanTheme } from '@/constants/fan-theme';

type FanColorPaletteProps = {
  selected: FanColorId;
  theme: FanTheme;
  onChange: (color: FanColorId) => void;
};

export function FanColorPalette({ selected, theme, onChange }: FanColorPaletteProps) {
  return (
    <View style={[styles.container, { backgroundColor: theme.swatchTrack }]} accessibilityLabel="Fan color">
      {Object.values(fanPalettes).map((palette) => {
        const active = palette.id === selected;
        return (
          <Pressable
            key={palette.id}
            accessibilityRole="button"
            accessibilityLabel={`Set fan color to ${palette.label}`}
            accessibilityState={{ selected: active }}
            onPress={() => onChange(palette.id)}
            style={({ pressed }) => [styles.touchTarget, active && styles.active, pressed && styles.pressed]}>
            <View style={[styles.swatch, { backgroundColor: palette.swatch }]} />
          </Pressable>
        );
      })}
    </View>
  );
}

const styles = StyleSheet.create({
  container: { flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between', alignSelf: 'stretch', padding: 6, borderRadius: 20 },
  touchTarget: { width: 31, height: 31, borderRadius: 16, alignItems: 'center', justifyContent: 'center', borderWidth: 2, borderColor: 'transparent' },
  active: { borderColor: '#FFFFFF', shadowColor: '#000000', shadowOpacity: 0.22, shadowRadius: 3, shadowOffset: { width: 0, height: 1 }, elevation: 3 },
  swatch: { width: 19, height: 19, borderRadius: 10 },
  pressed: { transform: [{ scale: 0.9 }] },
});
