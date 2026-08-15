import { useRouter } from 'expo-router';
import { useCallback, useRef, useState } from 'react';
import { Pressable, ScrollView, StatusBar, StyleSheet, Text, View } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';

import { BreezeComingSoon } from '@/components/shop/breeze-coming-soon';
import { ShopTabs, type ShopTab } from '@/components/shop/shop-tabs';
import { SkinCard } from '@/components/shop/skin-card';
import { fanThemes } from '@/constants/fan-theme';
import { fanSkins, resolveSkinPalette, SKIN_ORDER, type SkinId } from '@/constants/skins';
import { useFanPreferences } from '@/hooks/use-fan-preferences';
import { useSkin } from '@/hooks/use-skin';
import { useSkinUnlocks } from '@/hooks/use-skin-unlocks';
import { showRewardedAd, useRewardedAdStatus } from '@/services/rewarded-ad';

export default function ShopScreen() {
  const router = useRouter();
  const preferences = useFanPreferences();
  const theme = fanThemes[preferences.theme];
  const { skinId, setSkin } = useSkin();
  const { isUnlocked, unlockSkin } = useSkinUnlocks();
  const { loading: adLoading } = useRewardedAdStatus();
  const [tab, setTab] = useState<ShopTab>('skins');
  const [busy, setBusy] = useState(false);
  const [errorSkin, setErrorSkin] = useState<SkinId | null>(null);
  // Ref guard so ultra-rapid double-taps can't start two ad flows.
  const busyRef = useRef(false);

  // Reward flow: unlock ONLY when the SDK reports the reward was earned.
  const handleWatchAd = useCallback(
    async (id: SkinId) => {
      if (busyRef.current) return;
      busyRef.current = true;
      setBusy(true);
      setErrorSkin(null);
      const result = await showRewardedAd();
      setBusy(false);
      busyRef.current = false;
      if (result === 'reward') {
        unlockSkin(id);
      } else if (result === 'failed' || result === 'unavailable') {
        setErrorSkin(id);
      }
      // 'dismissed' → ad closed early: card stays locked, nothing to do.
    },
    [unlockSkin],
  );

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
              const locked = skin.unlockType !== 'free' && !isUnlocked(skin.id);
              return (
                <SkinCard
                  key={skin.id}
                  skin={skin}
                  previewPalette={resolveSkinPalette(skin.id, preferences.fanColor)}
                  selected={skinId === skin.id}
                  locked={locked}
                  adLoading={adLoading || busy}
                  adError={errorSkin === skin.id}
                  theme={theme}
                  onApply={() => {
                    if (locked) return;
                    setSkin(skin.id);
                  }}
                  onWatchAd={() => handleWatchAd(skin.id)}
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
  list: { flexDirection: 'row', flexWrap: 'wrap', justifyContent: 'space-between', rowGap: 14, paddingBottom: 24 },
  pressed: { transform: [{ scale: 0.95 }], opacity: 0.9 },
});
