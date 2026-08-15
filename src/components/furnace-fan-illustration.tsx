import { StyleSheet, View } from 'react-native';
import Animated, { useAnimatedStyle, useFrameCallback, useSharedValue } from 'react-native-reanimated';
import type { SharedValue } from 'react-native-reanimated';

import { FurnaceCage } from '@/components/furnace-cage';
import { resolveFurnaceColors } from '@/constants/furnace';
import type { FanPalette } from '@/constants/fan-colors';
import type { FanTheme } from '@/constants/fan-theme';
import { FAN_SPEEDS } from '@/hooks/use-fan-physics';

type FurnaceFanIllustrationProps = {
  isOn: boolean;
  speed: number;
  effectiveVelocity: SharedValue<number>;
  palette: FanPalette;
  theme: FanTheme;
};

/** Fixed fire/heat colors for the ember breeze — intentionally not palette-derived. */
const EMBER_COLORS = ['#FFC45E', '#FF9A3D', '#E85D2A', '#FFE0A0'] as const;

const EMBERS = [
  { angle: -168, offset: 0.0, size: 5, color: 0 },
  { angle: -138, offset: 0.16, size: 4, color: 2 },
  { angle: -112, offset: 0.34, size: 5, color: 1 },
  { angle: -84, offset: 0.07, size: 4, color: 3 },
  { angle: -58, offset: 0.46, size: 5, color: 1 },
  { angle: -32, offset: 0.21, size: 4, color: 0 },
  { angle: -8, offset: 0.6, size: 6, color: 1 },
  { angle: 20, offset: 0.37, size: 4, color: 3 },
  { angle: 46, offset: 0.73, size: 5, color: 2 },
  { angle: 76, offset: 0.27, size: 4, color: 0 },
  { angle: 106, offset: 0.55, size: 5, color: 1 },
  { angle: 142, offset: 0.1, size: 4, color: 2 },
  { angle: 176, offset: 0.43, size: 5, color: 0 },
  { angle: 156, offset: 0.78, size: 4, color: 3 },
];

// Embers originate from the exact cage center: cage (246px) is centered in the
// 292px-wide scene at left 23, top 0, so its center is at x 146, y 123.
const EMBER_ORIGIN = { left: 146, top: 123 };

/**
 * The Furnace Fan skin: a four-blade industrial ventilation fan behind a
 * rectangular metal safety cage. The whole fan is colored from the selected
 * palette; embers keep their fixed heat colors. The rotor spins around the
 * exact cage center, driven by the same shared velocity as the classic fan.
 */
export function FurnaceFanIllustration({ isOn, speed, effectiveVelocity, palette, theme }: FurnaceFanIllustrationProps) {
  const rotation = useSharedValue(0);
  const emberPhase = useSharedValue(0);
  const colors = resolveFurnaceColors(palette);

  useFrameCallback((frame) => {
    const delta = frame.timeSincePreviousFrame ?? 0;
    rotation.value = (rotation.value + effectiveVelocity.value * (delta / 1000)) % 360;
    emberPhase.value = (emberPhase.value + effectiveVelocity.value * (delta / 1000) / 390) % 1;
  });

  return (
    <View style={styles.scene} accessible accessibilityLabel={isOn ? `Furnace fan on, speed ${speed}` : 'Furnace fan off'}>
      <EmberEffect phase={emberPhase} velocity={effectiveVelocity} />
      <View style={[styles.shadow, { backgroundColor: theme.shadow }]} />
      <FurnaceCage size={246} colors={colors} rotation={rotation} elevated />
      <View style={[styles.stem, { backgroundColor: colors.stem }]} />
      <View style={[styles.base, { backgroundColor: colors.base }]}>
        <View style={[styles.baseHighlight, { backgroundColor: colors.highlight }]} />
      </View>
    </View>
  );
}

function EmberEffect({ phase, velocity }: { phase: SharedValue<number>; velocity: SharedValue<number> }) {
  return (
    <View pointerEvents="none" style={styles.emberLayer}>
      {EMBERS.map((ember, index) => (
        <Ember key={`${ember.angle}-${ember.offset}-${index}`} ember={ember} phase={phase} velocity={velocity} />
      ))}
    </View>
  );
}

function Ember({ ember, phase, velocity }: { ember: (typeof EMBERS)[number]; phase: SharedValue<number>; velocity: SharedValue<number> }) {
  const radians = (ember.angle * Math.PI) / 180;
  const emberStyle = useAnimatedStyle(() => {
    const progress = (phase.value + ember.offset) % 1;
    const power = Math.min(velocity.value / FAN_SPEEDS[5], 1);
    const outward = 30 + progress * (64 + power * 62);
    const rise = power * progress * 30;
    return {
      opacity: power * Math.sin(Math.PI * progress) * 0.85,
      transform: [
        { translateX: Math.cos(radians) * outward },
        { translateY: Math.sin(radians) * outward - rise },
        { scale: 0.75 + power * 0.5 },
      ],
    };
  });
  return (
    <Animated.View
      style={[
        styles.ember,
        { width: ember.size, height: ember.size, borderRadius: ember.size / 2, backgroundColor: EMBER_COLORS[ember.color] },
        emberStyle,
      ]}
    />
  );
}

const styles = StyleSheet.create({
  scene: { width: 292, height: 362, alignItems: 'center', justifyContent: 'flex-start' },
  emberLayer: { position: 'absolute', top: 0, width: 292, height: 292, zIndex: 4 },
  ember: { position: 'absolute', left: EMBER_ORIGIN.left, top: EMBER_ORIGIN.top },
  shadow: { position: 'absolute', bottom: 0, width: 170, height: 22, borderRadius: 100, transform: [{ scaleX: 1.15 }] },
  stem: { width: 34, height: 50, marginTop: -2, borderBottomLeftRadius: 7, borderBottomRightRadius: 7 },
  base: { width: 172, height: 34, marginTop: -1, borderRadius: 17, alignItems: 'center', overflow: 'hidden', elevation: 3 },
  baseHighlight: { width: 96, height: 7, borderRadius: 99, marginTop: 7 },
});
