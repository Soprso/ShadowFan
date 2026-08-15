import { useCallback, useEffect, useRef } from 'react';
import { useAudioPlayer } from 'expo-audio';
import { runOnJS, useAnimatedReaction, useSharedValue } from 'react-native-reanimated';
import type { SharedValue } from 'react-native-reanimated';

import { FAN_SPEEDS } from '@/hooks/use-fan-physics';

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

/**
 * Drives one local looping player from the same physical velocity used by the
 * visual fan. `audioSource` is the active skin's operating sound (e.g.
 * fanlevel5.mp3 or furnace.mp3); switching skins swaps the source — the hook
 * keeps exactly one player alive at a time.
 */
export function useFanAudio(effectiveVelocity: SharedValue<number>, isOn: boolean, audioSource: number) {
  const player = useAudioPlayer(audioSource);
  const playerRef = useRef(player);
  const isOnRef = useRef(isOn);
  const lastSentVelocity = useSharedValue(-1);

  useEffect(() => {
    playerRef.current = player;
  }, [player]);

  // Apply player configuration whenever the source or on-state changes. The
  // mutations go through `playerRef.current` (rather than the hook-returned
  // `player` directly) because the expo-audio player is a mutable handle whose
  // properties are the intended API — a ref keeps the mutations explicit.
  useEffect(() => {
    isOnRef.current = isOn;
    const activePlayer = playerRef.current;
    activePlayer.loop = true;
    activePlayer.shouldCorrectPitch = false;
    if (isOn) {
      const velocity = effectiveVelocity.value;
      activePlayer.volume = interpolate(velocity, VOLUMES);
      activePlayer.setPlaybackRate(interpolate(velocity, PLAYBACK_RATES));
      activePlayer.play();
    }
  }, [isOn, player, effectiveVelocity]);

  const applyEffectiveVelocity = useCallback((velocity: number) => {
    const activePlayer = playerRef.current;
    activePlayer.setPlaybackRate(interpolate(velocity, PLAYBACK_RATES));
    activePlayer.volume = interpolate(velocity, VOLUMES);

    if (!isOnRef.current && velocity < 2) activePlayer.pause();
  }, []);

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

  // Best-effort cleanup; useAudioPlayer releases the native player itself.
  useEffect(() => {
    return () => {
      try {
        playerRef.current.pause();
      } catch {
        // Player may already be released.
      }
    };
  }, []);
}
