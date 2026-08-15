import { Stack } from 'expo-router';
import * as SplashScreen from 'expo-splash-screen';
import { useEffect, useState } from 'react';
import { Animated, Platform, StyleSheet } from 'react-native';

import { LoadingScreen } from '@/components/loading-screen';
import { SkinUnlocksProvider } from '@/hooks/use-skin-unlocks';
import { SkinProvider } from '@/hooks/use-skin';

SplashScreen.preventAutoHideAsync();

export default function RootLayout() {
  // Animated.Value is stable for the component's lifetime; useState (lazy init)
  // avoids accessing a ref during render.
  const [overlayOpacity] = useState(() => new Animated.Value(1));
  const [overlayGone, setOverlayGone] = useState(false);

  useEffect(() => {
    // The native splash (solid dark background, matching the overlay) is hidden
    // as soon as the first React frame is committed, so the loading overlay is
    // already on screen and the swap is seamless.
    SplashScreen.hideAsync();

    const holdMs = 350;
    const fadeMs = 450;

    // Keep the branded loading moment brief, then fade it out gently.
    const fadeTimer = setTimeout(() => {
      Animated.timing(overlayOpacity, {
        toValue: 0,
        duration: fadeMs,
        useNativeDriver: Platform.OS !== 'web',
      }).start();
    }, holdMs);

    // Hard deadline: the overlay must never stay on screen, even if the
    // animation is interrupted.
    const removeTimer = setTimeout(() => setOverlayGone(true), holdMs + fadeMs);

    return () => {
      clearTimeout(fadeTimer);
      clearTimeout(removeTimer);
    };
  }, [overlayOpacity]);

  return (
    <SkinUnlocksProvider>
      <SkinProvider>
        {!overlayGone && (
          <Animated.View
            pointerEvents="none"
            style={[StyleSheet.absoluteFill, { opacity: overlayOpacity, zIndex: 1000 }]}
          >
            <LoadingScreen />
          </Animated.View>
        )}
        <Stack screenOptions={{ headerShown: false, animation: 'fade' }}>
          <Stack.Screen name="index" />
          <Stack.Screen name="shop" />
        </Stack>
      </SkinProvider>
    </SkinUnlocksProvider>
  );
}
