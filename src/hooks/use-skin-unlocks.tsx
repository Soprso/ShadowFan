import AsyncStorage from '@react-native-async-storage/async-storage';
import { createContext, useCallback, useContext, useEffect, useMemo, useRef, useState, type ReactNode } from 'react';

import { fanSkins, type SkinId } from '@/constants/skins';

const UNLOCKED_SKINS_KEY = '@shadowfan/unlocked-skins';

type SkinUnlocksContextValue = {
  /** True once persisted unlocks have been loaded from storage. */
  ready: boolean;
  isUnlocked: (id: SkinId) => boolean;
  unlockSkin: (id: SkinId) => void;
};

const SkinUnlocksContext = createContext<SkinUnlocksContextValue | null>(null);

/**
 * Tracks which skins the user has unlocked and persists that state.
 *
 * The Classic skin is always unlocked. Rewarded-ad skins (Furnace, Frost) are
 * unlocked exactly once via `unlockSkin` and remain unlocked across app
 * restarts, skin switches, and shop visits.
 */
export function SkinUnlocksProvider({ children }: { children: ReactNode }) {
  const [unlocked, setUnlocked] = useState<ReadonlySet<SkinId>>(() => new Set<SkinId>(['classic']));
  const [ready, setReady] = useState(false);
  // Skips the redundant write-back right after the initial load.
  const firstPersistRef = useRef(true);

  // Load persisted unlocks on mount.
  useEffect(() => {
    AsyncStorage.getItem(UNLOCKED_SKINS_KEY)
      .then((raw) => {
        if (!raw) return;
        const parsed: unknown = JSON.parse(raw);
        if (Array.isArray(parsed)) {
          const ids = parsed.filter((id): id is SkinId => typeof id === 'string' && id in fanSkins);
          setUnlocked(new Set<SkinId>(['classic', ...ids]));
        }
      })
      .catch(() => {})
      .finally(() => setReady(true));
  }, []);

  // Persist changes (skipping the initial load's write-back).
  useEffect(() => {
    if (!ready) return;
    if (firstPersistRef.current) {
      firstPersistRef.current = false;
      return;
    }
    AsyncStorage.setItem(UNLOCKED_SKINS_KEY, JSON.stringify([...unlocked])).catch(() => {});
  }, [ready, unlocked]);

  const isUnlocked = useCallback((id: SkinId) => unlocked.has(id), [unlocked]);

  const unlockSkin = useCallback((id: SkinId) => {
    setUnlocked((prev) => (prev.has(id) ? prev : new Set<SkinId>(prev).add(id)));
  }, []);

  const value = useMemo(() => ({ ready, isUnlocked, unlockSkin }), [ready, isUnlocked, unlockSkin]);

  return <SkinUnlocksContext.Provider value={value}>{children}</SkinUnlocksContext.Provider>;
}

export function useSkinUnlocks(): SkinUnlocksContextValue {
  const context = useContext(SkinUnlocksContext);
  if (!context) {
    throw new Error('useSkinUnlocks must be used within a SkinUnlocksProvider');
  }
  return context;
}
