import { useState } from 'react';
import { Modal, Pressable, ScrollView, StatusBar, StyleSheet, Text, View } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { router } from 'expo-router';

import type { FanSkin } from '@/constants/skins';
import { fanSkins } from '@/constants/skins';
import { fanThemes } from '@/constants/fan-theme';
import { useFanPreferences } from '@/hooks/use-fan-preferences';
import { useSkinOwnership } from '@/hooks/use-skin-ownership';

export default function ShopScreen() {
  const preferences = useFanPreferences();
  const ownership = useSkinOwnership();
  const [purchaseSkin, setPurchaseSkin] = useState<FanSkin | null>(null);
  const theme = fanThemes[preferences.theme];

  const demoPurchase = async () => {
    if (!purchaseSkin) return;
    await ownership.unlockSkin(purchaseSkin.id);
    setPurchaseSkin(null);
  };

  return (
    <View style={[styles.screen, { backgroundColor: theme.background }]}>
      <StatusBar barStyle={preferences.theme === 'dark' ? 'light-content' : 'dark-content'} backgroundColor={theme.background} />
      <SafeAreaView style={styles.safeArea}>
        <View style={styles.header}>
          <Pressable accessibilityRole="button" accessibilityLabel="Back to fan" onPress={() => router.back()} style={[styles.backButton, { backgroundColor: theme.control }]}>
            <Text style={[styles.backIcon, { color: theme.controlText }]}>‹</Text>
          </Pressable>
          <Text style={[styles.title, { color: theme.controlText }]}>Skins</Text>
          <View style={styles.headerSpacer} />
        </View>

        <ScrollView contentContainerStyle={styles.grid} showsVerticalScrollIndicator={false}>
          {fanSkins.map((skin) => {
            const owned = skin.isFree || ownership.ownedSkinIds.includes(skin.id);
            const current = ownership.selectedSkinId === skin.id;
            return (
              <View key={skin.id} style={[styles.card, { backgroundColor: theme.control }]}>
                <SkinPreview skin={skin} />
                <Text numberOfLines={1} style={[styles.skinName, { color: theme.controlText }]}>{skin.name}</Text>
                <Text numberOfLines={1} style={[styles.description, { color: theme.controlText }]}>{skin.description}</Text>
                <Text style={[styles.catalogPrice, { color: theme.controlText }]}>{skin.isFree ? 'Free' : `₹${skin.price}`}</Text>
                <SkinAction
                  skin={skin}
                  owned={owned}
                  current={current}
                  accent={skin.palette.swatch}
                  onUnlock={() => setPurchaseSkin(skin)}
                  onUse={() => ownership.selectSkin(skin.id)}
                />
              </View>
            );
          })}
        </ScrollView>
      </SafeAreaView>

      <Modal visible={purchaseSkin !== null} transparent animationType="fade" onRequestClose={() => setPurchaseSkin(null)}>
        <View style={styles.modalOverlay}>
          <View style={[styles.modal, { backgroundColor: theme.background }]}>
            <Text style={[styles.modalTitle, { color: theme.controlText }]}>Unlock {purchaseSkin?.name}?</Text>
            <Text style={[styles.modalPrice, { color: purchaseSkin?.palette.swatch }]}>₹{purchaseSkin?.price}</Text>
            <Text style={[styles.modalNote, { color: theme.controlText }]}>Demo purchase only. No payment will be collected.</Text>
            <View style={styles.modalActions}>
              <Pressable onPress={() => setPurchaseSkin(null)} style={[styles.dialogButton, { backgroundColor: theme.control }]}>
                <Text style={[styles.dialogText, { color: theme.controlText }]}>Cancel</Text>
              </Pressable>
              <Pressable onPress={demoPurchase} style={[styles.dialogButton, { backgroundColor: purchaseSkin?.palette.swatch }]}>
                <Text style={styles.purchaseText}>Demo Purchase</Text>
              </Pressable>
            </View>
          </View>
        </View>
      </Modal>
    </View>
  );
}

function SkinPreview({ skin }: { skin: FanSkin }) {
  return (
    <View style={[styles.preview, { backgroundColor: skin.previewBackground }]}>
      <View style={[styles.previewRing, { borderColor: skin.palette.rim }]}>
        <View style={[styles.previewBlade, styles.previewBladeOne, { backgroundColor: skin.palette.blade }]} />
        <View style={[styles.previewBlade, styles.previewBladeTwo, { backgroundColor: skin.palette.blade }]} />
        <View style={[styles.previewBlade, styles.previewBladeThree, { backgroundColor: skin.palette.blade }]} />
        <View style={[styles.previewHub, { backgroundColor: skin.palette.hub }]} />
      </View>
      <View style={[styles.previewStem, { backgroundColor: skin.palette.stem }]} />
      <View style={[styles.previewBase, { backgroundColor: skin.palette.base }]} />
    </View>
  );
}

type SkinActionProps = {
  skin: FanSkin;
  owned: boolean;
  current: boolean;
  accent: string;
  onUnlock: () => void;
  onUse: () => void;
};

function SkinAction({ skin, owned, current, accent, onUnlock, onUse }: SkinActionProps) {
  if (current) return <Text style={[styles.using, { color: accent }]}>Using ✓</Text>;
  if (owned) {
    return <Pressable onPress={onUse} style={[styles.action, { backgroundColor: accent }]}><Text style={styles.actionText}>Use</Text></Pressable>;
  }
  return (
    <Pressable onPress={onUnlock} style={styles.unlockRow}>
      <Text style={[styles.unlock, { color: accent }]}>Unlock</Text>
    </Pressable>
  );
}

const styles = StyleSheet.create({
  screen: { flex: 1 },
  safeArea: { flex: 1, paddingHorizontal: 20 },
  header: { height: 68, flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between' },
  backButton: { width: 38, height: 38, borderRadius: 19, alignItems: 'center', justifyContent: 'center' },
  backIcon: { fontSize: 30, lineHeight: 32, marginTop: -3 },
  title: { fontSize: 18, fontWeight: '800', letterSpacing: -0.2 },
  headerSpacer: { width: 38 },
  grid: { flexDirection: 'row', flexWrap: 'wrap', gap: 12, paddingBottom: 28 },
  card: { width: '48%', borderRadius: 20, padding: 10, minHeight: 214 },
  preview: { height: 113, borderRadius: 14, overflow: 'hidden', alignItems: 'center', paddingTop: 12 },
  previewRing: { width: 76, height: 76, borderRadius: 38, borderWidth: 5, backgroundColor: 'rgba(255,255,255,0.38)', alignItems: 'center', justifyContent: 'center' },
  previewBlade: { position: 'absolute', width: 21, height: 36, borderTopLeftRadius: 17, borderTopRightRadius: 5, borderBottomRightRadius: 17, borderBottomLeftRadius: 5 },
  previewBladeOne: { transform: [{ translateY: -16 }, { rotate: '20deg' }] },
  previewBladeTwo: { transform: [{ translateX: 14 }, { translateY: 8 }, { rotate: '140deg' }] },
  previewBladeThree: { transform: [{ translateX: -14 }, { translateY: 8 }, { rotate: '260deg' }] },
  previewHub: { width: 18, height: 18, borderRadius: 9 },
  previewStem: { width: 9, height: 12, marginTop: -2 },
  previewBase: { width: 52, height: 10, marginTop: -1, borderRadius: 8 },
  skinName: { fontSize: 14, fontWeight: '800', marginTop: 10 },
  description: { fontSize: 11, lineHeight: 15, opacity: 0.7, marginTop: 2, height: 30 },
  catalogPrice: { fontSize: 11, fontWeight: '800', opacity: 0.72, marginTop: 2 },
  using: { fontSize: 12, fontWeight: '800', marginTop: 'auto', paddingTop: 5 },
  action: { height: 31, borderRadius: 11, alignItems: 'center', justifyContent: 'center', marginTop: 'auto' },
  actionText: { color: '#FFFFFF', fontSize: 12, fontWeight: '800' },
  unlockRow: { flexDirection: 'row', justifyContent: 'flex-end', alignItems: 'center', marginTop: 'auto', paddingTop: 7 },
  unlock: { fontSize: 12, fontWeight: '800' },
  modalOverlay: { flex: 1, backgroundColor: 'rgba(0,0,0,0.38)', paddingHorizontal: 30, alignItems: 'center', justifyContent: 'center' },
  modal: { width: '100%', borderRadius: 24, padding: 24, alignItems: 'center' },
  modalTitle: { fontSize: 19, fontWeight: '800', textAlign: 'center' },
  modalPrice: { fontSize: 28, fontWeight: '800', marginTop: 8 },
  modalNote: { fontSize: 12, lineHeight: 17, textAlign: 'center', opacity: 0.75, marginTop: 9 },
  modalActions: { flexDirection: 'row', gap: 10, marginTop: 22, alignSelf: 'stretch' },
  dialogButton: { flex: 1, height: 44, borderRadius: 14, alignItems: 'center', justifyContent: 'center' },
  dialogText: { fontSize: 13, fontWeight: '800' },
  purchaseText: { color: '#FFFFFF', fontSize: 13, fontWeight: '800' },
});
