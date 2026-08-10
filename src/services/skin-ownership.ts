import AsyncStorage from '@react-native-async-storage/async-storage';

import { DEFAULT_SKIN_ID, type SkinId } from '@/constants/skins';

const OWNERSHIP_KEY = '@shadowfan/demo-skin-ownership';

export type SkinOwnershipState = {
  ownedSkinIds: SkinId[];
  selectedSkinId: SkinId;
};

export interface SkinOwnershipService {
  getState(): Promise<SkinOwnershipState>;
  unlockSkin(skinId: SkinId): Promise<SkinOwnershipState>;
  selectSkin(skinId: SkinId): Promise<SkinOwnershipState>;
}

/** Temporary demo-only ownership adapter. Replace this with Play Billing later. */
class DemoSkinOwnershipService implements SkinOwnershipService {
  async getState() {
    const stored = await AsyncStorage.getItem(OWNERSHIP_KEY);
    if (!stored) return { ownedSkinIds: [DEFAULT_SKIN_ID], selectedSkinId: DEFAULT_SKIN_ID };

    try {
      const state = JSON.parse(stored) as SkinOwnershipState;
      return {
        ownedSkinIds: Array.from(new Set([DEFAULT_SKIN_ID, ...(state.ownedSkinIds ?? [])])) as SkinId[],
        selectedSkinId: state.selectedSkinId ?? DEFAULT_SKIN_ID,
      };
    } catch {
      return { ownedSkinIds: [DEFAULT_SKIN_ID], selectedSkinId: DEFAULT_SKIN_ID };
    }
  }

  async unlockSkin(skinId: SkinId) {
    const state = await this.getState();
    const next = { ...state, ownedSkinIds: Array.from(new Set([...state.ownedSkinIds, skinId])) };
    await AsyncStorage.setItem(OWNERSHIP_KEY, JSON.stringify(next));
    return next;
  }

  async selectSkin(skinId: SkinId) {
    const state = await this.getState();
    if (!state.ownedSkinIds.includes(skinId)) return state;
    const next = { ...state, selectedSkinId: skinId };
    await AsyncStorage.setItem(OWNERSHIP_KEY, JSON.stringify(next));
    return next;
  }
}

export const skinOwnershipService: SkinOwnershipService = new DemoSkinOwnershipService();
