import { StyleSheet, View } from 'react-native';
import Animated, { useAnimatedStyle, useFrameCallback, useSharedValue } from 'react-native-reanimated';
import type { SharedValue } from 'react-native-reanimated';

import type { FanPalette } from '@/constants/fan-colors';
import type { FanTheme } from '@/constants/fan-theme';
import { FAN_SPEEDS } from '@/hooks/use-fan-physics';

type FanIllustrationProps = {
  isOn: boolean;
  speed: number;
  effectiveVelocity: SharedValue<number>;
  palette: FanPalette;
  theme: FanTheme;
};

const AIR_PARTICLES = [
  { angle: -156, offset: 0.0, length: 29, width: 4 }, { angle: -128, offset: 0.18, length: 43, width: 5 },
  { angle: -108, offset: 0.44, length: 31, width: 4 }, { angle: -72, offset: 0.12, length: 39, width: 4 },
  { angle: -48, offset: 0.56, length: 47, width: 5 }, { angle: -23, offset: 0.29, length: 28, width: 4 },
  { angle: 24, offset: 0.7, length: 42, width: 5 }, { angle: 52, offset: 0.37, length: 32, width: 4 },
  { angle: 112, offset: 0.63, length: 38, width: 4 }, { angle: 148, offset: 0.82, length: 27, width: 4 },
];

/** The original three-blade fan driven entirely by the shared UI-thread velocity. */
export function FanIllustration({ isOn, speed, effectiveVelocity, palette, theme }: FanIllustrationProps) {
  const rotation = useSharedValue(0);
  const breezePhase = useSharedValue(0);

  useFrameCallback((frame) => {
    const delta = frame.timeSincePreviousFrame ?? 0;
    rotation.value = (rotation.value + effectiveVelocity.value * (delta / 1000)) % 360;
    breezePhase.value = (breezePhase.value + effectiveVelocity.value * (delta / 1000) / 390) % 1;
  });

  const rotorStyle = useAnimatedStyle(() => ({ transform: [{ rotate: `${rotation.value}deg` }] }));

  return (
    <View style={styles.scene} accessible accessibilityLabel={isOn ? `Fan on, speed ${speed}` : 'Fan off'}>
      <View style={[styles.aura, { backgroundColor: theme.aura }]} />
      <BreezeEffect phase={breezePhase} velocity={effectiveVelocity} color={palette.air} />
      <View style={[styles.shadow, { backgroundColor: theme.shadow }]} />
      <View style={[styles.fanShell, { backgroundColor: theme.fanShell, borderColor: palette.rim }]}>
        <View style={[styles.innerRing, { backgroundColor: theme.fanInner, borderColor: theme.fanInnerBorder }]}>
          <Animated.View style={[styles.rotor, rotorStyle]}>
            <Blade rotation="0deg" color={palette.blade} />
            <Blade rotation="120deg" color={palette.blade} />
            <Blade rotation="240deg" color={palette.blade} />
          </Animated.View>
          <View style={[styles.hubOuter, { backgroundColor: palette.hub }]}><View style={[styles.hubInner, { backgroundColor: theme.fanShell }]} /></View>
        </View>
      </View>
      <View style={[styles.stem, { backgroundColor: palette.stem }]} />
      <View style={[styles.base, { backgroundColor: palette.base }]}><View style={styles.baseHighlight} /></View>
    </View>
  );
}

function BreezeEffect({ phase, velocity, color }: { phase: SharedValue<number>; velocity: SharedValue<number>; color: string }) {
  return <View pointerEvents="none" style={styles.breezeLayer}>{AIR_PARTICLES.map((particle) => <AirParticle key={`${particle.angle}-${particle.offset}`} particle={particle} phase={phase} velocity={velocity} color={color} />)}</View>;
}

function AirParticle({ particle, phase, velocity, color }: { particle: (typeof AIR_PARTICLES)[number]; phase: SharedValue<number>; velocity: SharedValue<number>; color: string }) {
  const radians = (particle.angle * Math.PI) / 180;
  const particleStyle = useAnimatedStyle(() => {
    const progress = (phase.value + particle.offset) % 1;
    const power = Math.min(velocity.value / FAN_SPEEDS[5], 1);
    const distance = 32 + progress * (78 + power * 72);
    return { opacity: power * Math.sin(Math.PI * progress) * 0.52, transform: [{ translateX: Math.cos(radians) * distance }, { translateY: Math.sin(radians) * distance }, { rotate: `${particle.angle}deg` }, { scaleX: 0.72 + power * 0.48 }] };
  });
  return <Animated.View style={[styles.airParticle, { width: particle.length, height: particle.width, backgroundColor: color }, particleStyle]} />;
}

function Blade({ rotation, color }: { rotation: string; color: string }) {
  return <View style={[styles.bladeAnchor, { transform: [{ rotate: rotation }] }]}><View style={[styles.blade, { backgroundColor: color }]} /></View>;
}

const styles = StyleSheet.create({
  scene: { width: 292, height: 362, alignItems: 'center', justifyContent: 'flex-start' },
  aura: { position: 'absolute', top: 8, width: 276, height: 276, borderRadius: 138 },
  breezeLayer: { position: 'absolute', top: 0, width: 292, height: 292, zIndex: 4 },
  airParticle: { position: 'absolute', left: 132, top: 141, borderRadius: 20 },
  shadow: { position: 'absolute', bottom: 0, width: 170, height: 22, borderRadius: 100, transform: [{ scaleX: 1.15 }] },
  fanShell: { width: 252, height: 252, borderRadius: 126, marginTop: 17, borderWidth: 9, alignItems: 'center', justifyContent: 'center', shadowColor: '#397365', shadowOpacity: 0.17, shadowRadius: 18, shadowOffset: { width: 0, height: 11 }, elevation: 8 },
  innerRing: { width: 218, height: 218, borderRadius: 109, overflow: 'hidden', borderWidth: 1, alignItems: 'center', justifyContent: 'center' },
  rotor: { position: 'absolute', width: 218, height: 218, borderRadius: 109 },
  bladeAnchor: { position: 'absolute', width: 218, height: 218, alignItems: 'center' },
  blade: { position: 'absolute', top: 12, width: 76, height: 118, borderTopLeftRadius: 56, borderTopRightRadius: 18, borderBottomRightRadius: 58, borderBottomLeftRadius: 18, transform: [{ rotate: '22deg' }], shadowColor: '#438E79', shadowOpacity: 0.16, shadowRadius: 5, shadowOffset: { width: 1, height: 4 } },
  hubOuter: { width: 48, height: 48, borderRadius: 24, alignItems: 'center', justifyContent: 'center', elevation: 4 },
  hubInner: { width: 18, height: 18, borderRadius: 9 },
  stem: { width: 32, height: 53, marginTop: -2, borderBottomLeftRadius: 8, borderBottomRightRadius: 8 },
  base: { width: 160, height: 40, marginTop: -1, borderRadius: 24, alignItems: 'center', overflow: 'hidden', elevation: 4 },
  baseHighlight: { width: 90, height: 9, borderRadius: 99, marginTop: 8, backgroundColor: 'rgba(255,255,255,0.43)' },
});
