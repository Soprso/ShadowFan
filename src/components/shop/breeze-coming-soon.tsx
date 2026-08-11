import { StyleSheet, Text, View } from 'react-native';

import type { FanTheme } from '@/constants/fan-theme';

type BreezeComingSoonProps = {
  theme: FanTheme;
};

/** Placeholder for the Breeze Animations section (feature not implemented yet). */
export function BreezeComingSoon({ theme }: BreezeComingSoonProps) {
  return (
    <View style={styles.container}>
      <View style={[styles.iconCircle, { backgroundColor: theme.control }]}>
        <Text style={[styles.icon, { color: theme.controlText }]}>🌀</Text>
      </View>
      <Text style={[styles.title, { color: theme.controlText }]}>Breeze Animations</Text>
      <View style={[styles.badge, { backgroundColor: theme.controlActive }]}>
        <Text style={styles.badgeText}>Coming soon</Text>
      </View>
      <Text style={[styles.description, { color: theme.controlText }]}>
        New ways to feel the wind are on the way. Check back soon!
      </Text>
    </View>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, alignItems: 'center', justifyContent: 'center', gap: 12, paddingHorizontal: 24 },
  iconCircle: { width: 72, height: 72, borderRadius: 36, alignItems: 'center', justifyContent: 'center' },
  icon: { fontSize: 30 },
  title: { fontSize: 20, fontWeight: '800' },
  badge: { paddingHorizontal: 14, paddingVertical: 5, borderRadius: 13 },
  badgeText: { color: '#FFFFFF', fontSize: 12, fontWeight: '700', letterSpacing: 0.5 },
  description: { fontSize: 14, textAlign: 'center', opacity: 0.72, maxWidth: 260, lineHeight: 20 },
});
