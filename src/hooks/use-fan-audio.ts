import { useCallback, useEffect, useRef } from 'react';
import { useAudioPlayer } from 'expo-audio';
import { runOnJS, useAnimatedReaction, useSharedValue } from 'react-native-reanimated';
import type { SharedValue } from 'react-native-reanimated';

import { FAN_SPEEDS } from '@/hooks/use-fan-physics';

const FAN_MASTER_RECORDING = require('@/assets/audio/fanlevel5.mp3');
const PLAYBACK_RATES = [0.55, 0.55, 0.7, 0.82, 0.92, 1] as const;
const VOLUMES = [0, 0.2, 0.31, 0.43, 0.56, 0.7] as const;

function interpolate(speed: number, values: readonly number[]) {
  const clamped = Math.max(0, Math.min(speed, FAN_SPEEDS[5]));
  for (let index = 1; index < FAN_SPEEDS.length; index += 1) {
    if (clamped <= FAN_SPEEDS[index]) {
      const range = FAN_SPEEDS[index] - FAN_SPEEDS[index - 1];
      const progress = range === 0 ? 0 : (clamped - FAN_SPEEDS[index - 1]) / range;
      return values[index - 1] + (values[index] - values[index - 1]) * progress;
    }
  }
  return values[values.length - 1];
}

/** Drives one local looping player from the same physical velocity used by the visual fan. */
export function useFanAudio(effectiveVelocity: SharedValue<number>, isOn: boolean) {
  const player = useAudioPlayer(FAN_MASTER_RECORDING);
  const isOnRef = useRef(isOn);
  const lastSentVelocity = useSharedValue(-1);

  useEffect(() => {
    isOnRef.current = isOn;
    if (isOn) {
      player.loop = true;
      player.play();
    }
  }, [isOn, player]);

  const applyEffectiveVelocity = useCallback((velocity: number) => {
    player.setPlaybackRate(interpolate(velocity, PLAYBACK_RATES));
    player.volume = interpolate(velocity, VOLUMES);

    if (!isOnRef.current && velocity < 2) player.pause();
  }, [player]);

  useAnimatedReaction(
    () => effectiveVelocity.value,
    (velocity) => {
      const shouldSend =
        Math.abs(velocity - lastSentVelocity.value) >= 18 ||
        (velocity < 2 && lastSentVelocity.value >= 2);
      if (shouldSend) {
        lastSentVelocity.value = velocity;
        runOnJS(applyEffectiveVelocity)(velocity);
      }
    },
  );

  useEffect(() => {
    player.loop = true;
    player.shouldCorrectPitch = false;
    player.volume = 0;
    player.setPlaybackRate(PLAYBACK_RATES[0]);

    return () => player.pause();
  }, [player]);
}
