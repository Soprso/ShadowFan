import { StyleSheet, View } from 'react-native';
import Animated, { useAnimatedStyle } from 'react-native-reanimated';
import type { SharedValue } from 'react-native-reanimated';

import type { FurnaceColors } from '@/constants/furnace';

type FurnaceCageProps = {
  /** Side length of the square cage, in pixels. */
  size: number;
  colors: FurnaceColors;
  /** Current rotation in degrees; the four-blade rotor spins around the cage center. */
  rotation: SharedValue<number>;
  /** Adds the soft drop shadow used on the home screen. */
  elevated?: boolean;
};

type FurnaceGeometry = {
  frameBorder: number;
  frameRadius: number;
  rimRadius: number;
  rimBorder: number;
  rotorSize: number;
  rotorLeft: number;
  bladeWidth: number;
  bladeHeight: number;
  bladeLeft: number;
  bladeTop: number;
  bladeRadius: number;
  barWidth: number;
  barLeft1: number;
  barLeft2: number;
  motorSize: number;
  motorLeft: number;
  ringSize: number;
  ringBorder: number;
  centerSize: number;
};

/**
 * Every dimension is computed from `size` so the home screen and the Shop card
 * render the exact same fan at different scales. The rotor, the four blade
 * anchors and the hub all share the same center point (`size / 2`).
 */
function computeGeometry(size: number): FurnaceGeometry {
  const frameBorder = Math.max(3, Math.round(size * 0.041));
  const frameRadius = Math.round(size * 0.114);
  const rotorSize = size - 2 * frameBorder - 6;
  // Absolute positioning in RNW is relative to the padding box (inside the
  // border), so subtract the border to center the rotor on the frame center.
  const rotorLeft = Math.round((size - rotorSize) / 2 - frameBorder);
  const bladeWidth = Math.round(rotorSize * 0.27);
  const bladeHeight = Math.round(rotorSize * 0.45);
  const bladeReach = Math.round(rotorSize * 0.18);
  const bladeRadius = Math.max(4, Math.round(size * 0.055));
  const barWidth = Math.max(2, Math.round(size * 0.02));
  const quarter = Math.round(rotorSize * 0.25);
  const motorSize = Math.round(size * 0.244);
  const motorLeft = Math.round((size - motorSize) / 2 - frameBorder);

  return {
    frameBorder,
    frameRadius,
    rimRadius: Math.max(2, frameRadius - frameBorder),
    rimBorder: Math.max(1, Math.round(size * 0.01)),
    rotorSize,
    rotorLeft,
    bladeWidth,
    bladeHeight,
    // Blade centered horizontally on the rotor center; vertically offset so the
    // blade radiates outward from the exact center (the rotor center).
    bladeLeft: (rotorSize - bladeWidth) / 2,
    bladeTop: rotorSize / 2 - bladeReach - bladeHeight / 2,
    bladeRadius,
    barWidth,
    barLeft1: rotorLeft + quarter - Math.floor(barWidth / 2),
    barLeft2: rotorLeft + rotorSize - quarter - Math.floor(barWidth / 2),
    motorSize,
    motorLeft,
    ringSize: Math.round(motorSize * 0.57),
    ringBorder: Math.max(2, Math.round(size * 0.012)),
    centerSize: Math.round(motorSize * 0.27),
  };
}

/**
 * The Furnace Fan cage assembly: rectangular metal frame, accent rim, four
 * blades rotating around the exact center, grid bars and the central motor.
 * Shared by the home screen and the Shop card preview so they are the same fan.
 */
export function FurnaceCage({ size, colors, rotation, elevated = false }: FurnaceCageProps) {
  const g = computeGeometry(size);
  const rotorStyle = useAnimatedStyle(() => ({ transform: [{ rotate: `${rotation.value}deg` }] }));

  return (
    <View
      style={[
        styles.frame,
        { width: size, height: size, borderRadius: g.frameRadius, borderWidth: g.frameBorder, borderColor: colors.frame, backgroundColor: colors.vent },
        elevated && styles.frameShadow,
      ]}>
      <View
        style={[
          styles.accentRim,
          {
            top: g.frameBorder,
            left: g.frameBorder,
            right: g.frameBorder,
            bottom: g.frameBorder,
            borderRadius: g.rimRadius,
            borderWidth: g.rimBorder,
            borderColor: colors.rim,
          },
        ]}
      />
      <Animated.View
        style={[
          styles.rotor,
          { left: g.rotorLeft, top: g.rotorLeft, width: g.rotorSize, height: g.rotorSize },
          rotorStyle,
        ]}>
        {[0, 90, 180, 270].map((degrees) => (
          <View
            key={degrees}
            style={[styles.anchor, { width: g.rotorSize, height: g.rotorSize, transform: [{ rotate: `${degrees}deg` }] }]}>
            <View
              style={[
                styles.blade,
                { left: g.bladeLeft, top: g.bladeTop, width: g.bladeWidth, height: g.bladeHeight, borderRadius: g.bladeRadius, backgroundColor: colors.blade },
              ]}
            />
          </View>
        ))}
      </Animated.View>
      <View style={[styles.barV, { left: g.barLeft1, top: g.frameBorder, bottom: g.frameBorder, width: g.barWidth, backgroundColor: colors.bar }]} />
      <View style={[styles.barV, { left: g.barLeft2, top: g.frameBorder, bottom: g.frameBorder, width: g.barWidth, backgroundColor: colors.bar }]} />
      <View style={[styles.barH, { top: g.barLeft1, left: g.frameBorder, right: g.frameBorder, height: g.barWidth, backgroundColor: colors.bar }]} />
      <View style={[styles.barH, { top: g.barLeft2, left: g.frameBorder, right: g.frameBorder, height: g.barWidth, backgroundColor: colors.bar }]} />
      <View
        style={[
          styles.motor,
          { left: g.motorLeft, top: g.motorLeft, width: g.motorSize, height: g.motorSize, borderRadius: g.motorSize / 2, backgroundColor: colors.motor },
        ]}>
        <View
          style={[
            styles.motorRing,
            { width: g.ringSize, height: g.ringSize, borderRadius: g.ringSize / 2, borderWidth: g.ringBorder, borderColor: colors.rim, backgroundColor: colors.motorDark },
          ]}>
          <View style={[styles.motorCenter, { width: g.centerSize, height: g.centerSize, borderRadius: g.centerSize / 2, backgroundColor: colors.hub }]} />
        </View>
      </View>
    </View>
  );
}

const styles = StyleSheet.create({
  frame: {},
  frameShadow: {
    shadowColor: '#000000',
    shadowOpacity: 0.22,
    shadowRadius: 14,
    shadowOffset: { width: 0, height: 8 },
    elevation: 6,
  },
  accentRim: { position: 'absolute' },
  rotor: { position: 'absolute' },
  anchor: { position: 'absolute', left: 0, top: 0 },
  blade: { position: 'absolute' },
  barV: { position: 'absolute' },
  barH: { position: 'absolute' },
  motor: { position: 'absolute', alignItems: 'center', justifyContent: 'center', elevation: 3 },
  motorRing: { alignItems: 'center', justifyContent: 'center' },
  motorCenter: {},
});
