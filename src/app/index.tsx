import { Image } from 'expo-image';
import { useRouter } from 'expo-router';
import { SymbolView } from 'expo-symbols';
import { useEffect, useState } from 'react';
import { Pressable, StatusBar, StyleSheet, Text, useWindowDimensions, View, type LayoutChangeEvent } from 'react-native';
import { SafeAreaView, useSafeAreaInsets } from 'react-native-safe-area-context';
import Animated, { interpolateColor, useAnimatedStyle, useSharedValue, withTiming } from 'react-native-reanimated';

import { FanColorPalette } from '@/components/fan-color-palette';
import { FanIllustration } from '@/components/fan-illustration';
import { FrostFanIllustration } from '@/components/frost-fan-illustration';
import { FurnaceFanIllustration } from '@/components/furnace-fan-illustration';
import { SpeedSelector } from '@/components/speed-selector';
import { fanPalettes } from '@/constants/fan-colors';
import { fanThemes } from '@/constants/fan-theme';
import { fanSkins, resolveSkinPalette } from '@/constants/skins';
import { useFanAudio } from '@/hooks/use-fan-audio';
import { useFanPhysics } from '@/hooks/use-fan-physics';
import { useFanPreferences } from '@/hooks/use-fan-preferences';
import { useSkin } from '@/hooks/use-skin';
import { playSwitchSound } from '@/hooks/switch-sound';

// Intrinsic size of the fan artboard, shared by every illustration variant.
const FAN_BASE_WIDTH = 292;
const FAN_BASE_HEIGHT = 362;
// The fan never shrinks below this fraction of its natural size.
const FAN_MIN_SCALE = 0.6;
// Small bottom margin so the fan never touches the controls below it.
const FAN_BOTTOM_SPACE = 16;
// Horizontal breathing room so air particles don't clip the screen edges.
const FAN_WIDTH_PADDING = 12;
// Skin atmosphere: a subtle static background behind the fan, above the page
// background. The image spans the full device width and is muted by opacity
// plus a theme-background wash so it reads as atmosphere rather than a picture
// — the fan stays the visual focus.
const SKIN_BACKGROUND_OPACITY = 0.55;
// The theme-background wash mutes the image so its edges melt into the page
// background. Dark mode needs a lighter wash — a near-black wash would make
// the atmosphere imperceptible.
const SKIN_BACKGROUND_WASH_LIGHT = 0.68;
const SKIN_BACKGROUND_WASH_DARK = 0.5;
// The layer keeps clear of the top UI (Shop button zone) and the color palette.
const SKIN_BACKGROUND_TOP_INSET = 36;
const SKIN_BACKGROUND_BOTTOM_INSET = 8;

export default function HomeScreen() {
  const router = useRouter();
  const insets = useSafeAreaInsets();
  const { height: windowHeight } = useWindowDimensions();
  const [isOn, setIsOn] = useState(false);
  const [speed, setSpeed] = useState(2);
  const preferences = useFanPreferences();
  const { skinId } = useSkin();
  const activeSkin = fanSkins[skinId];
  const theme = fanThemes[preferences.theme];
  const { effectiveVelocity } = useFanPhysics(isOn, speed);
  const themeProgress = useSharedValue(0);

  // Measured size of the stage so the fan scales to whatever space remains
  // after the controls, on any device size or aspect ratio.
  const [stageSize, setStageSize] = useState<{ width: number; height: number } | null>(null);

  useEffect(() => {
    themeProgress.value = withTiming(preferences.theme === 'dark' ? 1 : 0, { duration: 260 });
  }, [preferences.theme, themeProgress]);

  useFanAudio(effectiveVelocity, isOn, activeSkin.audioSource);

  const selectCustomColor = (color: keyof typeof fanPalettes) => {
    preferences.setFanColor(color);
  };

  // First-frame estimate so the fan doesn't flash at full size before the
  // stage is measured; the measured value takes over immediately after.
  const guessScale = Math.max(
    FAN_MIN_SCALE,
    Math.min(1, (windowHeight - insets.top - insets.bottom - 320) / 420),
  );
  const fanScale = stageSize
    ? Math.max(
        FAN_MIN_SCALE,
        Math.min(
          1,
          (stageSize.height - FAN_BOTTOM_SPACE) / FAN_BASE_HEIGHT,
          (stageSize.width - FAN_WIDTH_PADDING) / FAN_BASE_WIDTH,
        ),
      )
    : guessScale;

  const onStageLayout = (event: LayoutChangeEvent) => {
    const { width, height } = event.nativeEvent.layout;
    setStageSize((current) =>
      current && Math.abs(current.width - width) < 1 && Math.abs(current.height - height) < 1
        ? current
        : { width, height },
    );
  };

  const backgroundStyle = useAnimatedStyle(() => ({
    backgroundColor: interpolateColor(themeProgress.value, [0, 1], [fanThemes.light.background, fanThemes.dark.background]),
  }));

  const fan = activeSkin.variant === 'furnace' ? (
    <FurnaceFanIllustration
      isOn={isOn}
      speed={speed}
      effectiveVelocity={effectiveVelocity}
      palette={resolveSkinPalette(skinId, preferences.fanColor)}
      theme={theme}
    />
  ) : activeSkin.variant === 'frost' ? (
    <FrostFanIllustration
      isOn={isOn}
      speed={speed}
      effectiveVelocity={effectiveVelocity}
      palette={resolveSkinPalette(skinId, preferences.fanColor)}
      theme={theme}
    />
  ) : (
    <FanIllustration
      isOn={isOn}
      speed={speed}
      effectiveVelocity={effectiveVelocity}
      palette={resolveSkinPalette(skinId, preferences.fanColor)}
      theme={theme}
    />
  );

  return (
    <Animated.View style={[styles.screen, backgroundStyle]}>
      <StatusBar barStyle={preferences.theme === 'dark' ? 'light-content' : 'dark-content'} backgroundColor={theme.background} />
      <SafeAreaView style={styles.safeArea}>
        <View style={styles.stage} onLayout={onStageLayout}>
          {activeSkin.background != null && (
            <View
              pointerEvents="none"
              style={[
                styles.skinBackground,
                // Escape the safe-area horizontal padding so the band spans the
                // full device width (the stage sits inside `paddingHorizontal: 24`).
                { left: -(insets.left + 24), right: -(insets.right + 24) },
              ]}>
              <View style={[styles.skinBackgroundBand, { aspectRatio: activeSkin.backgroundAspect ?? 1 }]}>
                <Image
                  source={activeSkin.background}
                  style={styles.skinBackgroundImage}
                  contentFit="contain"
                  accessibilityElementsHidden
                  importantForAccessibility="no-hide-descendants"
                />
                <View
                  style={[
                    styles.skinBackgroundWash,
                    {
                      backgroundColor: theme.background,
                      opacity: preferences.theme === 'dark' ? SKIN_BACKGROUND_WASH_DARK : SKIN_BACKGROUND_WASH_LIGHT,
                    },
                  ]}
                />
              </View>
            </View>
          )}
          <View style={[styles.fanFrame, { width: FAN_BASE_WIDTH * fanScale, height: FAN_BASE_HEIGHT * fanScale }]}>
            <View style={{ transform: [{ scale: fanScale }] }}>{fan}</View>
          </View>
        </View>

        <View style={styles.controls}>
          <FanColorPalette selected={preferences.fanColor} theme={theme} onChange={selectCustomColor} />
          <View style={styles.speedGroup}>
            <Text style={[styles.speedLabel, { color: theme.controlText }]}>Breeze Level</Text>
            <SpeedSelector activeSpeed={speed} disabled={false} theme={theme} onChange={setSpeed} />
          </View>
          <View style={styles.bottomControls}>
            <Pressable
              accessibilityRole="button"
              accessibilityLabel={`Switch to ${preferences.theme === 'light' ? 'dark' : 'light'} mode`}
              onPress={() => preferences.setTheme(preferences.theme === 'light' ? 'dark' : 'light')}
              style={({ pressed }) => [styles.themeToggle, { backgroundColor: theme.control }, pressed && styles.pressed]}>
              <Text style={[styles.themeIcon, { color: theme.controlText }]}>{preferences.theme === 'light' ? '☾' : '☀'}</Text>
            </Pressable>
            <Pressable
              accessibilityRole="button"
              accessibilityLabel={isOn ? 'Turn fan off' : 'Turn fan on'}
              accessibilityHint="Starts or stops the virtual fan"
              onPress={() => {
                playSwitchSound();
                setIsOn((current) => !current);
              }}
              style={({ pressed }) => [styles.powerButton, { backgroundColor: isOn ? theme.powerOn : theme.powerOff }, pressed && styles.pressed]}>
              <View style={[styles.powerIcon, { borderColor: isOn ? theme.iconOn : theme.iconOff }]}>
                <View style={[styles.powerLine, { backgroundColor: isOn ? theme.iconOn : theme.iconOff }]} />
              </View>
            </Pressable>
            <View style={styles.toggleSpacer} />
          </View>
        </View>
      </SafeAreaView>

      <Pressable
        accessibilityRole="button"
        accessibilityLabel="Open the fan shop"
        accessibilityHint="Opens the shop to customize the fan"
        hitSlop={8}
        onPress={() => router.push('/shop')}
        style={({ pressed }) => [
          styles.shopButton,
          { backgroundColor: theme.control, top: insets.top + 10, left: insets.left + 24 },
          pressed && styles.pressed,
        ]}>
        <SymbolView
          name={{ ios: 'paintpalette', android: 'palette', web: 'palette' }}
          tintColor={theme.controlText}
          size={17}
        />
        <Text style={[styles.shopButtonLabel, { color: theme.controlText }]}>Shop</Text>
      </Pressable>
    </Animated.View>
  );
}

const styles = StyleSheet.create({
  screen: { flex: 1 },
  safeArea: { flex: 1, paddingHorizontal: 24, paddingVertical: 18 },
  stage: { flex: 1, alignItems: 'center', justifyContent: 'center', paddingTop: 8 },
  // `overflow: hidden` keeps the band clipped to the safe region on any aspect
  // ratio (e.g. wide web windows where a landscape band could outgrow the stage).
  skinBackground: { position: 'absolute', top: SKIN_BACKGROUND_TOP_INSET, bottom: SKIN_BACKGROUND_BOTTOM_INSET, alignItems: 'center', justifyContent: 'center', overflow: 'hidden' },
  skinBackgroundBand: { width: '100%', overflow: 'hidden' },
  skinBackgroundImage: { position: 'absolute', top: 0, left: 0, right: 0, bottom: 0, opacity: SKIN_BACKGROUND_OPACITY },
  skinBackgroundWash: { position: 'absolute', top: 0, left: 0, right: 0, bottom: 0 },
  fanFrame: { alignItems: 'center', justifyContent: 'center' },
  controls: { alignSelf: 'stretch', alignItems: 'center', gap: 16, paddingBottom: 8 },
  speedGroup: { alignSelf: 'stretch', gap: 8 },
  speedLabel: { alignSelf: 'flex-start', marginLeft: 2, fontSize: 11, fontWeight: '700', letterSpacing: 1.4, textTransform: 'uppercase', opacity: 0.62 },
  bottomControls: { width: '100%', flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between', marginTop: 3 },
  themeToggle: { width: 44, height: 44, borderRadius: 22, alignItems: 'center', justifyContent: 'center' },
  themeIcon: { fontSize: 23, lineHeight: 26, fontWeight: '500' },
  toggleSpacer: { width: 44 },
  powerButton: { width: 70, height: 70, borderRadius: 35, alignItems: 'center', justifyContent: 'center', shadowColor: '#000000', shadowOpacity: 0.16, shadowRadius: 10, shadowOffset: { width: 0, height: 6 }, elevation: 5 },
  powerIcon: { width: 22, height: 22, borderRadius: 11, borderWidth: 2.7, alignItems: 'center' },
  powerLine: { position: 'absolute', top: -6, width: 3, height: 12, borderRadius: 2 },
  shopButton: {
    position: 'absolute',
    zIndex: 2,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'center',
    gap: 6,
    height: 40,
    paddingHorizontal: 14,
    borderRadius: 20,
    shadowColor: '#000000',
    shadowOpacity: 0.1,
    shadowRadius: 6,
    shadowOffset: { width: 0, height: 2 },
    elevation: 2,
  },
  shopButtonLabel: { fontSize: 13, fontWeight: '700', letterSpacing: 0.3 },
  pressed: { transform: [{ scale: 0.95 }], opacity: 0.9 },
});
