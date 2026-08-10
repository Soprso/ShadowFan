import { useEffect } from 'react';
import { useFrameCallback, useSharedValue } from 'react-native-reanimated';
import type { SharedValue } from 'react-native-reanimated';

export const FAN_SPEEDS = [0, 520, 920, 1450, 2150, 3100] as const;

type FanPhysics = {
  effectiveVelocity: SharedValue<number>;
};

/** A continuously integrated velocity model, shared by every fan subsystem. */
export function useFanPhysics(isOn: boolean, speed: number): FanPhysics {
  const targetVelocity = useSharedValue(0);
  const effectiveVelocity = useSharedValue(0);

  useEffect(() => {
    targetVelocity.value = isOn ? FAN_SPEEDS[speed] : 0;
  }, [isOn, speed, targetVelocity]);

  useFrameCallback((frame) => {
    const deltaSeconds = Math.min((frame.timeSincePreviousFrame ?? 0) / 1000, 0.08);
    const difference = targetVelocity.value - effectiveVelocity.value;
    // A real target-speed system: the current velocity continuously converges on its target.
    const timeConstant = difference > 0 ? 0.72 : 1.18;
    const blend = 1 - Math.exp(-deltaSeconds / timeConstant);
    effectiveVelocity.value += difference * blend;

    if (Math.abs(difference) < 0.05) effectiveVelocity.value = targetVelocity.value;
  });

  return { effectiveVelocity };
}
