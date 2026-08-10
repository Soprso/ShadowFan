export type AppTheme = 'light' | 'dark';

export const fanThemes = {
  light: {
    background: '#F7FBF8',
    control: '#E8F4EE',
    controlText: '#5D8376',
    controlActive: '#54AD91',
    powerOff: '#315F51',
    powerOn: '#E5F5EC',
    iconOn: '#427D68',
    iconOff: '#FFFFFF',
    fanShell: '#FBFFFC',
    fanRing: '#C4E5D9',
    fanInner: '#ECF8F2',
    fanInnerBorder: '#D7EEE4',
    aura: '#DDF3EA',
    shadow: 'rgba(39, 76, 66, 0.14)',
    swatchTrack: '#E8F4EE',
  },
  dark: {
    background: '#13211D',
    control: '#22352F',
    controlText: '#B7D5C8',
    controlActive: '#5A9A84',
    powerOff: '#C3E3D5',
    powerOn: '#29453B',
    iconOn: '#D2F2E4',
    iconOff: '#183128',
    fanShell: '#263A33',
    fanRing: '#42685B',
    fanInner: '#1E302A',
    fanInnerBorder: '#36584C',
    aura: '#1B332B',
    shadow: 'rgba(0, 0, 0, 0.32)',
    swatchTrack: '#22352F',
  },
} as const;

export type FanTheme = (typeof fanThemes)[AppTheme];
