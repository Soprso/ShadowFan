import { Pressable, StyleSheet, Text, View } from 'react-native';

import type { FanPalette } from '@/constants/fan-colors';
import type { FanTheme } from '@/constants/fan-theme';
import type { FanSkin } from '@/constants/skins';

import { SkinPreview } from '@/components/shop/skin-preview';

type SkinCardProps = {
  skin: FanSkin;
  previewPalette: FanPalette;
  selected: boolean;
  theme: FanTheme;
  onApply: () => void;
};

export function SkinCard({ skin, previewPalette, selected, theme, onApply }: SkinCardProps) {
  return (
    <View
      style={[
        styles.card,
        { backgroundColor: theme.control },
        selected ? { borderColor: theme.controlActive } : styles.cardIdle,
      ]}>
      <SkinPreview palette={previewPalette} />
      <View style={styles.info}>
        <Text style={[styles.name, { color: theme.controlText }]} numberOfLines={1}>
          {skin.name}
        </Text>
        <Text style={[styles.tagline, { color: theme.controlText }]} numberOfLines={1}>
          {skin.tagline}
        </Text>
      </View>
      <Pressable
        accessibilityRole="button"
        accessibilityLabel={selected ? `${skin.name} skin applied` : `Apply ${skin.name} skin`}
        accessibilityState={{ selected, disabled: selected }}
        disabled={selected}
        onPress={onApply}
        style={({ pressed }) => [
          styles.applyButton,
          selected ? { backgroundColor: theme.controlActive, borderColor: theme.controlActive } : { borderColor: theme.controlText },
          pressed && !selected && styles.pressed,
        ]}>
        <Text style={[styles.applyLabel, { color: selected ? '#FFFFFF' : theme.controlText }]}>
          {selected ? '✓ Applied' : 'Apply'}
        </Text>
      </Pressable>
    </View>
  );
}

const styles = StyleSheet.create({
  card: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 12,
    padding: 12,
    borderRadius: 18,
    borderWidth: 2,
  },
  cardIdle: { borderColor: 'transparent' },
  info: { flex: 1, gap: 2 },
  name: { fontSize: 16, fontWeight: '700' },
  tagline: { fontSize: 12, opacity: 0.72 },
  applyButton: {
    minWidth: 86,
    height: 36,
    borderRadius: 18,
    borderWidth: 1.5,
    alignItems: 'center',
    justifyContent: 'center',
    paddingHorizontal: 12,
  },
  applyLabel: { fontSize: 13, fontWeight: '700' },
  pressed: { transform: [{ scale: 0.95 }] },
});
