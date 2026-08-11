import AsyncStorage from '@react-native-async-storage/async-storage';
import { createContext, useCallback, useContext, useEffect, useMemo, useState, type ReactNode } from 'react';

import { fanSkins, type SkinId } from '@/constants/skins';

const SKIN_KEY = '@shadowfan/skin';

type SkinContextValue = {
  skinId: SkinId;
  setSkin: (id: SkinId) => void;
  ready: boolean;
};

const SkinContext = createContext<SkinContextValue | null>(null);

/**
 * Provides the selected skin to the whole app (home screen + shop share one
 * source of truth, so applying a skin immediately updates the fan on return).
 */
export function SkinProvider({ children }: { children: ReactNode }) {
  const [skinId, setSkinId] = useState<SkinId>('classic');
  const [ready, setReady] = useState(false);

  useEffect(() => {
    AsyncStorage.getItem(SKIN_KEY)
      .then((stored) => {
        if (stored && stored in fanSkins) {
          setSkinId(stored as SkinId);
        }
      })
      .catch(() => {})
      .finally(() => setReady(true));
  }, []);

  const setSkin = useCallback(
    (id: SkinId) => {
      setSkinId(id);
      if (ready) AsyncStorage.setItem(SKIN_KEY, id).catch(() => {});
    },
    [ready],
  );

  const value = useMemo(() => ({ skinId, setSkin, ready }), [skinId, setSkin, ready]);

  return <SkinContext.Provider value={value}>{children}</SkinContext.Provider>;
}

export function useSkin(): SkinContextValue {
  const context = useContext(SkinContext);
  if (!context) {
    throw new Error('useSkin must be used within a SkinProvider');
  }
  return context;
}
