import { useRouter } from 'expo-router';
import { useState } from 'react';
import { Pressable, ScrollView, StatusBar, StyleSheet, Text, View } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';

import { BreezeComingSoon } from '@/components/shop/breeze-coming-soon';
import { ShopTabs, type ShopTab } from '@/components/shop/shop-tabs';
import { SkinCard } from '@/components/shop/skin-card';
import { fanThemes } from '@/constants/fan-theme';
import { fanSkins, resolveSkinPalette, SKIN_ORDER } from '@/constants/skins';
import { useFanPreferences } from '@/hooks/use-fan-preferences';
import { useSkin } from '@/hooks/use-skin';

export default function ShopScreen() {
  const router = useRouter();
  const preferences = useFanPreferences();
  const theme = fanThemes[preferences.theme];
  const { skinId, setSkin } = useSkin();
  const [tab, setTab] = useState<ShopTab>('skins');

  return (
    <View style={[styles.screen, { backgroundColor: theme.background }]}>
      <StatusBar
        barStyle={preferences.theme === 'dark' ? 'light-content' : 'dark-content'}
        backgroundColor={theme.background}
      />
      <SafeAreaView style={styles.safeArea}>
        <View style={styles.header}>
          <Pressable
            accessibilityRole="button"
            accessibilityLabel="Go back"
            onPress={() => router.back()}
            style={({ pressed }) => [styles.backButton, { backgroundColor: theme.control }, pressed && styles.pressed]}>
            <Text style={[styles.backIcon, { color: theme.controlText }]}>‹</Text>
          </Pressable>
          <Text style={[styles.title, { color: theme.controlText }]}>Fan Shop</Text>
          <View style={styles.headerSpacer} />
        </View>

        <ShopTabs active={tab} theme={theme} onChange={setTab} />

        {tab === 'skins' ? (
          <ScrollView
            style={styles.scroll}
            contentContainerStyle={styles.list}
            showsVerticalScrollIndicator={false}>
            {SKIN_ORDER.map((id) => {
              const skin = fanSkins[id];
              return (
                <SkinCard
                  key={skin.id}
                  skin={skin}
                  previewPalette={resolveSkinPalette(skin.id, preferences.fanColor)}
                  selected={skinId === skin.id}
                  theme={theme}
                  onApply={() => setSkin(skin.id)}
                />
              );
            })}
          </ScrollView>
        ) : (
          <BreezeComingSoon theme={theme} />
        )}
      </SafeAreaView>
    </View>
  );
}

const styles = StyleSheet.create({
  screen: { flex: 1 },
  safeArea: { flex: 1, paddingHorizontal: 24, paddingVertical: 18 },
  header: { flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between', height: 44, marginBottom: 16 },
  backButton: { width: 40, height: 40, borderRadius: 20, alignItems: 'center', justifyContent: 'center' },
  backIcon: { fontSize: 26, lineHeight: 28, fontWeight: '600' },
  title: { fontSize: 22, fontWeight: '800', letterSpacing: 0.3 },
  headerSpacer: { width: 40 },
  scroll: { flex: 1, marginTop: 16 },
  list: { gap: 12, paddingBottom: 24 },
  pressed: { transform: [{ scale: 0.95 }], opacity: 0.9 },
});
