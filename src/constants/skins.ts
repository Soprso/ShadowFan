import { fanPalettes, type FanPalette } from '@/constants/fan-colors';

export type SkinId =
  | 'ocean-breeze'
  | 'midnight'
  | 'lavender-dream'
  | 'sakura'
  | 'mint-breeze'
  | 'sunset'
  | 'neon-night'
  | 'arctic'
  | 'galaxy'
  | 'shadow-monarch';

export type FanSkin = {
  id: SkinId;
  name: string;
  description: string;
  price: number;
  isFree?: boolean;
  palette: FanPalette;
  previewBackground: string;
  bladeStyle: 'classic';
  breezeStyle: 'soft';
  particleStyle: 'stream';
  soundPack: 'default';
};

const palette = (id: FanPalette['id']) => fanPalettes[id];

export const fanSkins: readonly FanSkin[] = [
  { id: 'ocean-breeze', name: 'Ocean Breeze', description: 'Cool coastal blue.', price: 29, palette: palette('ocean'), previewBackground: '#E4F5FF', bladeStyle: 'classic', breezeStyle: 'soft', particleStyle: 'stream', soundPack: 'default' },
  { id: 'midnight', name: 'Midnight', description: 'Deep teal after dark.', price: 29, palette: { ...palette('ocean'), id: 'ocean', blade: '#466F80', rim: '#7392A0', hub: '#284B59', stem: '#7FA0AE', base: '#587F8F', air: '#EAFBFF' }, previewBackground: '#1D3038', bladeStyle: 'classic', breezeStyle: 'soft', particleStyle: 'stream', soundPack: 'default' },
  { id: 'lavender-dream', name: 'Lavender Dream', description: 'A quiet violet drift.', price: 29, palette: palette('lavender'), previewBackground: '#F3EDFF', bladeStyle: 'classic', breezeStyle: 'soft', particleStyle: 'stream', soundPack: 'default' },
  { id: 'sakura', name: 'Sakura', description: 'Soft petals in motion.', price: 39, palette: palette('rose'), previewBackground: '#FFF0F5', bladeStyle: 'classic', breezeStyle: 'soft', particleStyle: 'stream', soundPack: 'default' },
  { id: 'mint-breeze', name: 'Mint Breeze', description: 'The original ShadowFan.', price: 0, isFree: true, palette: palette('mint'), previewBackground: '#E7F8F0', bladeStyle: 'classic', breezeStyle: 'soft', particleStyle: 'stream', soundPack: 'default' },
  { id: 'sunset', name: 'Sunset', description: 'A warm coral glow.', price: 39, palette: palette('coral'), previewBackground: '#FFF0E9', bladeStyle: 'classic', breezeStyle: 'soft', particleStyle: 'stream', soundPack: 'default' },
  { id: 'neon-night', name: 'Neon Night', description: 'Electric color, calm mood.', price: 49, palette: { ...palette('lavender'), id: 'lavender', blade: '#8B6CE5', rim: '#B596FF', hub: '#6540C5', stem: '#A891ED', base: '#957AE5', air: '#F0E8FF' }, previewBackground: '#241E39', bladeStyle: 'classic', breezeStyle: 'soft', particleStyle: 'stream', soundPack: 'default' },
  { id: 'arctic', name: 'Arctic', description: 'Clean, crisp, silver air.', price: 49, palette: palette('silver'), previewBackground: '#EFF8FA', bladeStyle: 'classic', breezeStyle: 'soft', particleStyle: 'stream', soundPack: 'default' },
  { id: 'galaxy', name: 'Galaxy', description: 'A violet night sky.', price: 59, palette: { ...palette('lavender'), id: 'lavender', blade: '#775AAE', rim: '#A98FE5', hub: '#493174', stem: '#9E8BC5', base: '#8064B5', air: '#F0E8FF' }, previewBackground: '#201B35', bladeStyle: 'classic', breezeStyle: 'soft', particleStyle: 'stream', soundPack: 'default' },
  { id: 'shadow-monarch', name: 'Shadow Monarch', description: 'The darkest crown.', price: 79, palette: { ...palette('silver'), id: 'silver', blade: '#566368', rim: '#829195', hub: '#303B40', stem: '#718085', base: '#4C595E', air: '#EDF4F5' }, previewBackground: '#1C2528', bladeStyle: 'classic', breezeStyle: 'soft', particleStyle: 'stream', soundPack: 'default' },
];

export const DEFAULT_SKIN_ID: SkinId = 'mint-breeze';

export function getSkin(id: SkinId) {
  return fanSkins.find((skin) => skin.id === id) ?? fanSkins[4];
}
