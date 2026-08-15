import { StyleSheet, View } from 'react-native';
import Animated, { useAnimatedStyle } from 'react-native-reanimated';
import type { SharedValue } from 'react-native-reanimated';

import type { FrostColors } from '@/constants/frost';

type FrostCageProps = {
  /** Diameter of the circular housing, in pixels. */
  size: number;
  colors: FrostColors;
  /** Current rotation in degrees; the five-blade rotor spins around the exact housing center. */
  rotation: SharedValue<number>;
  /** Adds the soft drop shadow used on the home screen. */
  elevated?: boolean;
};

type FrostGeometry = {
  totalH: number;
  shellBorder: number;
  faceInset: number;
  faceSize: number;
  frostRingSize: number;
  frostRingBorder: number;
  rotorSize: number;
  petalW: number;
  petalH: number;
  petalTop: number;
  pointH: number;
  lobeH: number;
  stemW: number;
  stemH: number;
  veinW: number;
  veinH: number;
  bladeBorder: number;
  grilleRingSize: number;
  grilleRingBorder: number;
  spokeW: number;
  spokeLen: number;
  ring1Size: number;
  ring1Border: number;
  ring2Size: number;
  ring2Border: number;
  motorSize: number;
  motorLeft: number;
  ringSize: number;
  ringBorder: number;
  capSize: number;
  dotSize: number;
  neckW: number;
  neckH: number;
  baseW: number;
  baseH: number;
  baseHlW: number;
  baseHlH: number;
  baseHlTop: number;
  nubY: number;
  nubR: number;
};

const SPOKE_ANGLES = [0, 45, 90, 135, 180, 225, 270, 315] as const;

/** Ice nubs along the lower face, as horizontal offsets (fractions of `size`). */
const NUB_OFFSETS = [-0.16, 0, 0.16] as const;

/**
 * Every dimension is computed from `size` so the home screen and the Shop card
 * render the exact same fan at different scales. The whole tabletop assembly
 * (housing + neck + base) is `size * 1.34` tall.
 *
 * Centering note: the shell is a BORDERLESS box, so every child is positioned
 * with plain `size / 2` coordinates relative to the shell's own box — the
 * rotor, the five blade anchors, the grille and the hub all share the exact
 * housing center. React Native rotates a view around its own center, so the
 * blade assembly rotates around that same center with no offset. The grille
 * (ring, full-diameter spokes, concentric rings) is deliberately rendered
 * AFTER the rotor as stationary siblings.
 */
function computeGeometry(size: number): FrostGeometry {
  const shellBorder = Math.max(2, Math.round(size * 0.02));
  const faceInset = Math.round(size * 0.09);
  const faceSize = size - 2 * faceInset;
  const frostRingSize = Math.round(size * 0.84);
  const frostRingBorder = Math.max(1, Math.round(size * 0.012));
  const rotorSize = Math.round(size * 0.75);
  // Five icy leaf-petal blades. Each petal is a pointed tip + rounded leaf
  // body + a narrow stem tapering toward the hub, with a frost vein down the
  // middle. `bladeReach` is the distance from the housing center to each
  // petal's midpoint, so the petals radiate from the exact center and their
  // tips land near the grille ring.
  const bladeReach = Math.round(size * 0.12);
  const petalW = Math.round(size * 0.146);
  const petalH = Math.round(size * 0.36);
  const petalTop = rotorSize / 2 - bladeReach - petalH / 2;
  const pointH = Math.round(size * 0.05);
  const lobeH = Math.round(size * 0.21);
  const stemH = petalH - pointH - lobeH;
  const stemW = Math.round(size * 0.081);
  const veinW = Math.max(2, Math.round(size * 0.012));
  const veinH = Math.max(4, lobeH - 6);
  const bladeBorder = Math.max(1, Math.round(size * 0.008));
  const grilleRingSize = Math.round(size * 0.76);
  const grilleRingBorder = Math.max(2, Math.round(size * 0.028));
  const spokeW = Math.max(2, Math.round(size * 0.015));
  // Full-diameter spokes (like a real grille): centered on the hub, reaching
  // the grille ring on both sides. The inner halves are hidden by the motor.
  const spokeLen = Math.round(size * 0.8);
  const ring1Size = Math.round(size * 0.54);
  const ring1Border = Math.max(1, Math.round(size * 0.012));
  const ring2Size = Math.round(size * 0.33);
  const ring2Border = Math.max(1, Math.round(size * 0.008));
  const motorSize = Math.round(size * 0.23);
  const motorLeft = (size - motorSize) / 2;
  const ringSize = Math.round(motorSize * 0.7);
  const ringBorder = Math.max(2, Math.round(size * 0.015));
  const capSize = Math.round(motorSize * 0.5);
  const dotSize = Math.max(2, Math.round(motorSize * 0.15));
  const neckW = Math.round(size * 0.26);
  const neckH = Math.round(size * 0.18);
  const baseW = Math.round(size * 0.72);
  const baseH = Math.round(size * 0.16);
  const baseHlW = Math.round(baseW * 0.56);
  const baseHlH = Math.max(2, Math.round(baseH * 0.28));
  const baseHlTop = Math.round(baseH * 0.16);
  const nubY = Math.round(size * 0.84);
  const nubR = Math.max(2, Math.round(size * 0.028));

  return {
    totalH: size + neckH + baseH,
    shellBorder,
    faceInset,
    faceSize,
    frostRingSize,
    frostRingBorder,
    rotorSize,
    petalW,
    petalH,
    petalTop,
    pointH,
    lobeH,
    stemW,
    stemH,
    veinW,
    veinH,
    bladeBorder,
    grilleRingSize,
    grilleRingBorder,
    spokeW,
    spokeLen,
    ring1Size,
    ring1Border,
    ring2Size,
    ring2Border,
    motorSize,
    motorLeft,
    ringSize,
    ringBorder,
    capSize,
    dotSize,
    neckW,
    neckH,
    baseW,
    baseH,
    baseHlW,
    baseHlH,
    baseHlTop,
    nubY,
    nubR,
  };
}

/**
 * The Frost Fan — a clean, modern tabletop fan designed for cold airflow:
 * a frosted circular housing, a dark protective grille that stays stationary
 * while the five palette-colored icy leaf-petal blades spin around the exact center, a simple
 * mechanical hub, a short neck and a rounded tabletop base, finished with a
 * restrained frost treatment (icy edge ring, small ice nubs, cool accents).
 * Shared by the home screen and the Shop card preview so they are the same fan.
 */
export function FrostCage({ size, colors, rotation, elevated = false }: FrostCageProps) {
  const g = computeGeometry(size);
  const rotorStyle = useAnimatedStyle(() => ({ transform: [{ rotate: `${rotation.value}deg` }] }));
  const hub = size / 2;

  return (
    <View style={[styles.body, { width: size, height: g.totalH }, elevated && styles.bodyShadow]}>
      {/* Circular frosted housing. Borderless shell so every child can be
          positioned with plain `size / 2` coordinates (no padding-box or
          nested-box offset) — this keeps the rotor axis exactly on the center. */}
      <View style={[styles.shell, { width: size, height: size, borderRadius: size / 2, backgroundColor: colors.shell }]}>
        {/* Thin plastic rim on the shell edge. */}
        <View
          style={[
            styles.rimRing,
            { left: 0, top: 0, width: size, height: size, borderRadius: size / 2, borderWidth: g.shellBorder, borderColor: colors.shellRim },
          ]}
        />
        {/* Inner face (vent area) — flat background layer only. */}
        <View
          style={[styles.face, { left: g.faceInset, top: g.faceInset, width: g.faceSize, height: g.faceSize, borderRadius: g.faceSize / 2, backgroundColor: colors.face }]}
        />
        {/* Thin frost edge highlight on the shell, just outside the face. */}
        <View
          style={[
            styles.frostRing,
            {
              left: (size - g.frostRingSize) / 2,
              top: (size - g.frostRingSize) / 2,
              width: g.frostRingSize,
              height: g.frostRingSize,
              borderRadius: g.frostRingSize / 2,
              borderWidth: g.frostRingBorder,
              borderColor: colors.frostRing,
            },
          ]}
        />

        {/* Rotor: five icy leaf-petal blades rotating around the exact housing center. */}
        <Animated.View
          style={[
            styles.rotor,
            { left: (size - g.rotorSize) / 2, top: (size - g.rotorSize) / 2, width: g.rotorSize, height: g.rotorSize },
            rotorStyle,
          ]}>
          {[0, 72, 144, 216, 288].map((degrees) => (
            <View
              key={degrees}
              style={[styles.anchor, { width: g.rotorSize, height: g.rotorSize, transform: [{ rotate: `${degrees}deg` }] }]}>
              <View style={[styles.petal, { left: (g.rotorSize - g.petalW) / 2, top: g.petalTop, width: g.petalW, height: g.petalH }]}>
                {/* Frosted point tip. */}
                <View
                  style={[
                    styles.petalPoint,
                    {
                      left: 0,
                      top: 0,
                      borderLeftWidth: g.petalW / 2,
                      borderRightWidth: g.petalW / 2,
                      borderTopWidth: g.pointH,
                      borderTopColor: colors.frostRing,
                    },
                  ]}
                />
                {/* Rounded leaf body. */}
                <View
                  style={[
                    styles.petalBody,
                    {
                      left: 0,
                      top: g.pointH,
                      width: g.petalW,
                      height: g.lobeH,
                      borderRadius: g.petalW / 2,
                      borderWidth: g.bladeBorder,
                      borderColor: colors.bladeEdge,
                      backgroundColor: colors.blade,
                    },
                  ]}
                />
                {/* Narrow stem tapering toward the hub. */}
                <View
                  style={[
                    styles.petalStem,
                    {
                      left: (g.petalW - g.stemW) / 2,
                      top: g.pointH + g.lobeH - 1,
                      width: g.stemW,
                      height: g.stemH,
                      borderBottomLeftRadius: g.stemW / 2,
                      borderBottomRightRadius: g.stemW / 2,
                      backgroundColor: colors.blade,
                    },
                  ]}
                />
                {/* Icy frost vein. */}
                <View
                  style={[
                    styles.petalVein,
                    {
                      left: (g.petalW - g.veinW) / 2,
                      top: g.pointH + 3,
                      width: g.veinW,
                      height: g.veinH,
                      borderRadius: g.veinW / 2,
                      backgroundColor: colors.highlight,
                    },
                  ]}
                />
              </View>
            </View>
          ))}
        </Animated.View>

        {/* Stationary protective grille: dark outer ring, full-diameter radial
            spokes, two concentric rings. All positioned on the shell center. */}
        <View
          style={[
            styles.grilleRing,
            {
              left: (size - g.grilleRingSize) / 2,
              top: (size - g.grilleRingSize) / 2,
              width: g.grilleRingSize,
              height: g.grilleRingSize,
              borderRadius: g.grilleRingSize / 2,
              borderWidth: g.grilleRingBorder,
              borderColor: colors.grille,
            },
          ]}
        />
        {SPOKE_ANGLES.map((angle) => (
          <View
            key={`spoke-${angle}`}
            style={[
              styles.spoke,
              {
                left: hub - g.spokeW / 2,
                top: hub - g.spokeLen / 2,
                width: g.spokeW,
                height: g.spokeLen,
                backgroundColor: colors.grille,
                transform: [{ rotate: `${angle}deg` }],
              },
            ]}
          />
        ))}
        <View
          style={[
            styles.grilleRing,
            {
              left: (size - g.ring1Size) / 2,
              top: (size - g.ring1Size) / 2,
              width: g.ring1Size,
              height: g.ring1Size,
              borderRadius: g.ring1Size / 2,
              borderWidth: g.ring1Border,
              borderColor: colors.grille,
            },
          ]}
        />
        <View
          style={[
            styles.grilleRing,
            {
              left: (size - g.ring2Size) / 2,
              top: (size - g.ring2Size) / 2,
              width: g.ring2Size,
              height: g.ring2Size,
              borderRadius: g.ring2Size / 2,
              borderWidth: g.ring2Border,
              borderColor: colors.grille,
            },
          ]}
        />

        {/* Clean mechanical hub — motor housing, single accent ring, cap and anchor dot. */}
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
            <View style={[styles.hubCap, { width: g.capSize, height: g.capSize, borderRadius: g.capSize / 2, backgroundColor: colors.hub }]}>
              <View style={[styles.hubDot, { width: g.dotSize, height: g.dotSize, borderRadius: g.dotSize / 2, backgroundColor: colors.highlight }]} />
            </View>
          </View>
        </View>

        {/* Restrained ice buildup along the lower face. */}
        {NUB_OFFSETS.map((offset, index) => (
          <View
            key={`nub-${index}`}
            style={[
              styles.nub,
              {
                left: hub + offset * size - g.nubR,
                top: g.nubY - g.nubR,
                width: g.nubR * 2,
                height: g.nubR * 2,
                borderRadius: g.nubR,
                backgroundColor: colors.crystal,
                borderWidth: Math.max(1, g.shellBorder - 1),
                borderColor: colors.shellRim,
              },
            ]}
          />
        ))}
      </View>

      {/* Short neck / support. */}
      <View
        style={[
          styles.neck,
          {
            left: (size - g.neckW) / 2,
            top: size - 1,
            width: g.neckW,
            height: g.neckH,
            borderBottomLeftRadius: Math.round(g.neckW * 0.22),
            borderBottomRightRadius: Math.round(g.neckW * 0.22),
            backgroundColor: colors.stem,
          },
        ]}
      />

      {/* Rounded tabletop base. */}
      <View
        style={[
          styles.base,
          {
            left: (size - g.baseW) / 2,
            top: size + g.neckH - 1,
            width: g.baseW,
            height: g.baseH,
            borderRadius: g.baseH / 2,
            backgroundColor: colors.base,
            alignItems: 'center',
            overflow: 'hidden',
          },
        ]}>
        <View
          style={[styles.baseHighlight, { width: g.baseHlW, height: g.baseHlH, marginTop: g.baseHlTop, borderRadius: g.baseHlH / 2, backgroundColor: colors.highlight }]}
        />
      </View>
    </View>
  );
}

const styles = StyleSheet.create({
  body: {},
  bodyShadow: {
    shadowColor: '#000000',
    shadowOpacity: 0.2,
    shadowRadius: 13,
    shadowOffset: { width: 0, height: 7 },
    elevation: 6,
  },
  shell: {},
  rimRing: { position: 'absolute' },
  face: { position: 'absolute' },
  frostRing: { position: 'absolute' },
  rotor: { position: 'absolute' },
  anchor: { position: 'absolute', left: 0, top: 0 },
  petal: { position: 'absolute' },
  petalPoint: { position: 'absolute', width: 0, height: 0, borderLeftColor: 'transparent', borderRightColor: 'transparent' },
  petalBody: { position: 'absolute' },
  petalStem: { position: 'absolute' },
  petalVein: { position: 'absolute' },
  grilleRing: { position: 'absolute' },
  spoke: { position: 'absolute' },
  motor: { position: 'absolute', alignItems: 'center', justifyContent: 'center', elevation: 3 },
  motorRing: { alignItems: 'center', justifyContent: 'center' },
  hubCap: { alignItems: 'center', justifyContent: 'center' },
  hubDot: {},
  nub: { position: 'absolute' },
  neck: { position: 'absolute' },
  base: { position: 'absolute' },
  baseHighlight: {},
});
