import { useCallback, useEffect, useState } from 'react';

import { DEFAULT_SKIN_ID, type SkinId } from '@/constants/skins';
import { skinOwnershipService } from '@/services/skin-ownership';

export function useSkinOwnership() {
  const [ownedSkinIds, setOwnedSkinIds] = useState<SkinId[]>([DEFAULT_SKIN_ID]);
  const [selectedSkinId, setSelectedSkinId] = useState<SkinId>(DEFAULT_SKIN_ID);
  const [ready, setReady] = useState(false);

  const refresh = useCallback(async () => {
    const state = await skinOwnershipService.getState();
      setOwnedSkinIds(state.ownedSkinIds);
      setSelectedSkinId(state.selectedSkinId);
      setReady(true);
  }, []);

  useEffect(() => {
    refresh();
  }, [refresh]);

  const unlockSkin = useCallback(async (skinId: SkinId) => {
    const state = await skinOwnershipService.unlockSkin(skinId);
    setOwnedSkinIds(state.ownedSkinIds);
    return state;
  }, []);

  const selectSkin = useCallback(async (skinId: SkinId) => {
    const state = await skinOwnershipService.selectSkin(skinId);
    setOwnedSkinIds(state.ownedSkinIds);
    setSelectedSkinId(state.selectedSkinId);
  }, []);

  return { ownedSkinIds, selectedSkinId, ready, unlockSkin, selectSkin, refresh };
}
