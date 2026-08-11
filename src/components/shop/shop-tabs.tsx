import { Pressable, StyleSheet, Text, View } from 'react-native';

import type { FanTheme } from '@/constants/fan-theme';

export type ShopTab = 'skins' | 'breeze';

type ShopTabsProps = {
  active: ShopTab;
  theme: FanTheme;
  onChange: (tab: ShopTab) => void;
};

const TABS: { id: ShopTab; label: string }[] = [
  { id: 'skins', label: 'Skins' },
  { id: 'breeze', label: 'Breeze Animations' },
];

export function ShopTabs({ active, theme, onChange }: ShopTabsProps) {
  return (
    <View style={[styles.track, { backgroundColor: theme.swatchTrack }]} accessibilityLabel="Shop sections">
      {TABS.map((tab) => {
        const isActive = tab.id === active;
        return (
          <Pressable
            key={tab.id}
            accessibilityRole="tab"
            accessibilityState={{ selected: isActive }}
            onPress={() => onChange(tab.id)}
            style={({ pressed }) => [styles.tab, isActive && { backgroundColor: theme.controlActive }, pressed && styles.pressed]}>
            <Text style={[styles.tabLabel, { color: isActive ? '#FFFFFF' : theme.controlText }]}>{tab.label}</Text>
          </Pressable>
        );
      })}
    </View>
  );
}

const styles = StyleSheet.create({
  track: { flexDirection: 'row', gap: 5, padding: 5, borderRadius: 20, alignSelf: 'stretch' },
  tab: { flex: 1, height: 40, borderRadius: 15, alignItems: 'center', justifyContent: 'center' },
  tabLabel: { fontSize: 14, fontWeight: '700' },
  pressed: { transform: [{ scale: 0.97 }], opacity: 0.9 },
});
