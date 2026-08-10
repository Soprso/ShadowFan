export type FanColorId = 'ocean' | 'mint' | 'lavender' | 'coral' | 'yellow' | 'rose' | 'silver';

export type FanPalette = {
  id: FanColorId;
  label: string;
  swatch: string;
  blade: string;
  rim: string;
  hub: string;
  stem: string;
  base: string;
  air: string;
};

export const fanPalettes: Record<FanColorId, FanPalette> = {
  ocean: { id: 'ocean', label: 'Ocean Blue', swatch: '#5AA9D6', blade: '#62B4DE', rim: '#78C1E5', hub: '#398CB9', stem: '#8CC9E5', base: '#78BBDF', air: '#DDF5FF' },
  mint: { id: 'mint', label: 'Mint', swatch: '#71C8AE', blade: '#71C8AE', rim: '#8DD7C0', hub: '#4CA98D', stem: '#A7D8C8', base: '#8FCDB9', air: '#F1FFF8' },
  lavender: { id: 'lavender', label: 'Lavender', swatch: '#A995D7', blade: '#A995D7', rim: '#BDADE3', hub: '#8167B6', stem: '#C9BDE6', base: '#B8A9DF', air: '#F5F0FF' },
  coral: { id: 'coral', label: 'Coral', swatch: '#E38B7B', blade: '#E38B7B', rim: '#EEAE9F', hub: '#C86559', stem: '#F0B5A9', base: '#EAA092', air: '#FFF3F0' },
  yellow: { id: 'yellow', label: 'Warm Yellow', swatch: '#D9B65A', blade: '#D9B65A', rim: '#E8CF81', hub: '#B68B2F', stem: '#ECD898', base: '#E2C670', air: '#FFFBE9' },
  rose: { id: 'rose', label: 'Rose', swatch: '#D78AA8', blade: '#D78AA8', rim: '#E5A8BE', hub: '#B9587E', stem: '#E8B5C8', base: '#DE9CB7', air: '#FFF2F7' },
  silver: { id: 'silver', label: 'White Silver', swatch: '#B8C5C6', blade: '#BDCACA', rim: '#D6E0E0', hub: '#8E9E9F', stem: '#D9E2E1', base: '#C7D1D0', air: '#FFFFFF' },
};
