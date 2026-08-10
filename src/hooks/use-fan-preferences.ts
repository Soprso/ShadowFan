import AsyncStorage from '@react-native-async-storage/async-storage';
import { useEffect, useState } from 'react';

import type { FanColorId } from '@/constants/fan-colors';
import type { AppTheme } from '@/constants/fan-theme';

const THEME_KEY = '@shadowfan/theme';
const COLOR_KEY = '@shadowfan/fan-color';

export function useFanPreferences() {
  const [theme, setTheme] = useState<AppTheme>('light');
  const [fanColor, setFanColor] = useState<FanColorId>('mint');
  const [ready, setReady] = useState(false);

  useEffect(() => {
    AsyncStorage.multiGet([THEME_KEY, COLOR_KEY]).then(([[, storedTheme], [, storedColor]]) => {
      if (storedTheme === 'light' || storedTheme === 'dark') setTheme(storedTheme);
      if (storedColor && ['ocean', 'mint', 'lavender', 'coral', 'yellow', 'rose', 'silver'].includes(storedColor)) {
        setFanColor(storedColor as FanColorId);
      }
      setReady(true);
    });
  }, []);

  useEffect(() => {
    if (ready) AsyncStorage.setItem(THEME_KEY, theme);
  }, [ready, theme]);

  useEffect(() => {
    if (ready) AsyncStorage.setItem(COLOR_KEY, fanColor);
  }, [fanColor, ready]);

  return { theme, setTheme, fanColor, setFanColor, ready };
}
