import { Pressable, StyleSheet, Text, View } from 'react-native';

import type { FanPalette } from '@/constants/fan-colors';
import type { FanTheme } from '@/constants/fan-theme';
import type { FanSkin } from '@/constants/skins';

import { FrostPreview } from '@/components/shop/frost-preview';
import { FurnacePreview } from '@/components/shop/furnace-preview';
import { SkinPreview } from '@/components/shop/skin-preview';

type SkinCardProps = {
  skin: FanSkin;
  previewPalette: FanPalette;
  selected: boolean;
  /** True when the skin requires a rewarded-ad unlock that the user hasn't earned. */
  locked: boolean;
  /** An ad is currently loading/showing — the Watch Ad button must not be tapped. */
  adLoading: boolean;
  /** The last watch attempt for this card failed (ad unavailable). */
  adError: boolean;
  theme: FanTheme;
  onApply: () => void;
  onWatchAd: () => void;
};

/** Vertical skin card for the 2-column grid: preview, name, and action button. */
export function SkinCard({
  skin,
  previewPalette,
  selected,
  locked,
  adLoading,
  adError,
  theme,
  onApply,
  onWatchAd,
}: SkinCardProps) {
  const watchDisabled = adLoading;

  return (
    <View
      style={[
        styles.card,
        { backgroundColor: theme.control },
        selected ? { borderColor: theme.controlActive } : styles.cardIdle,
      ]}>
      {skin.variant === 'furnace' ? (
        <FurnacePreview palette={previewPalette} size={80} />
      ) : skin.variant === 'frost' ? (
        <FrostPreview palette={previewPalette} size={80} />
      ) : (
        <SkinPreview palette={previewPalette} size={80} />
      )}
      <Text style={[styles.name, { color: theme.controlText }]} numberOfLines={1}>
        {skin.name}
      </Text>

      {locked ? (
        <>
          <Text style={[styles.status, { color: theme.controlText }]} numberOfLines={1}>
            🔒 Locked
          </Text>
          <Pressable
            accessibilityRole="button"
            accessibilityLabel={`Watch a short ad to unlock ${skin.name}`}
            accessibilityState={{ disabled: watchDisabled }}
            disabled={watchDisabled}
            onPress={onWatchAd}
            style={({ pressed }) => [
              styles.actionButton,
              { borderColor: theme.controlText },
              pressed && !watchDisabled && styles.pressed,
            ]}>
            <Text style={[styles.actionLabel, { color: theme.controlText }]}>
              {adLoading ? 'Loading ad…' : 'Watch Ad to Unlock'}
            </Text>
          </Pressable>
          {adError && (
            <Text style={[styles.error, { color: theme.controlText }]}>
              {'Ad isn\'t available right now. Please try again.'}
            </Text>
          )}
        </>
      ) : (
        <>
          {skin.unlockType !== 'free' && (
            <Text style={[styles.status, { color: theme.controlText }]} numberOfLines={1}>
              ✓ Unlocked
            </Text>
          )}
          <Pressable
            accessibilityRole="button"
            accessibilityLabel={selected ? `${skin.name} skin applied` : `Apply ${skin.name} skin`}
            accessibilityState={{ selected, disabled: selected }}
            disabled={selected}
            onPress={onApply}
            style={({ pressed }) => [
              styles.actionButton,
              selected
                ? { backgroundColor: theme.controlActive, borderColor: theme.controlActive }
                : { borderColor: theme.controlText },
              pressed && !selected && styles.pressed,
            ]}>
            <Text style={[styles.actionLabel, { color: selected ? '#FFFFFF' : theme.controlText }]}>
              {selected ? '✓ Applied' : 'Apply'}
            </Text>
          </Pressable>
        </>
      )}
    </View>
  );
}

const styles = StyleSheet.create({
  card: {
    width: '48%',
    alignItems: 'center',
    gap: 8,
    padding: 14,
    borderRadius: 18,
    borderWidth: 2,
  },
  cardIdle: { borderColor: 'transparent' },
  name: { fontSize: 15, fontWeight: '700', textAlign: 'center' },
  status: { fontSize: 12, opacity: 0.62 },
  actionButton: {
    alignSelf: 'stretch',
    height: 36,
    borderRadius: 18,
    borderWidth: 1.5,
    alignItems: 'center',
    justifyContent: 'center',
    paddingHorizontal: 8,
  },
  actionLabel: { fontSize: 13, fontWeight: '700', textAlign: 'center' },
  error: { fontSize: 11, lineHeight: 14, textAlign: 'center', opacity: 0.72 },
  pressed: { transform: [{ scale: 0.95 }] },
});
