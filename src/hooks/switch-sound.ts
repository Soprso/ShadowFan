import { createAudioPlayer } from 'expo-audio';

const SWITCH_SOUND = require('@/assets/audio/switch.mp3');

let player: ReturnType<typeof createAudioPlayer> | null = null;

function getPlayer() {
  if (!player) {
    player = createAudioPlayer(SWITCH_SOUND);
  }
  return player;
}

/**
 * Plays the short UI switch sound immediately, restarting it from the beginning.
 * A single shared player is created lazily and reused for the whole app lifetime,
 * so rapid button presses restart the sound without allocating new players.
 */
export function playSwitchSound() {
  try {
    const audioPlayer = getPlayer();
    audioPlayer.seekTo(0).catch(() => {});
    audioPlayer.play();
  } catch {
    // UI feedback is non-critical; never let audio failures break button presses.
  }
}
