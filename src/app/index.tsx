import { useEffect, useState } from 'react';
import { Pressable, StatusBar, StyleSheet, Text, View } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import Animated, { interpolateColor, useAnimatedStyle, useSharedValue, withTiming } from 'react-native-reanimated';

import { FanColorPalette } from '@/components/fan-color-palette';
import { FanIllustration } from '@/components/fan-illustration';
import { SpeedSelector } from '@/components/speed-selector';
import { fanPalettes } from '@/constants/fan-colors';
import { fanThemes } from '@/constants/fan-theme';
import { useFanAudio } from '@/hooks/use-fan-audio';
import { useFanPhysics } from '@/hooks/use-fan-physics';
import { playSwitchSound } from '@/hooks/switch-sound';
import { useFanPreferences } from '@/hooks/use-fan-preferences';

export default function HomeScreen() {
  const [isOn, setIsOn] = useState(false);
  const [speed, setSpeed] = useState(2);
  const preferences = useFanPreferences();
  const theme = fanThemes[preferences.theme];
  const { effectiveVelocity } = useFanPhysics(isOn, speed);
  const themeProgress = useSharedValue(0);

  useEffect(() => {
    themeProgress.value = withTiming(preferences.theme === 'dark' ? 1 : 0, { duration: 260 });
  }, [preferences.theme, themeProgress]);

  useFanAudio(effectiveVelocity, isOn);

  const selectCustomColor = (color: keyof typeof fanPalettes) => {
    preferences.setFanColor(color);
  };

  const backgroundStyle = useAnimatedStyle(() => ({
    backgroundColor: interpolateColor(themeProgress.value, [0, 1], [fanThemes.light.background, fanThemes.dark.background]),
  }));

  return (
    <Animated.View style={[styles.screen, backgroundStyle]}>
      <StatusBar barStyle={preferences.theme === 'dark' ? 'light-content' : 'dark-content'} backgroundColor={theme.background} />
      <SafeAreaView style={styles.safeArea}>
        <View style={styles.stage}>
          <FanIllustration
            isOn={isOn}
            speed={speed}
            effectiveVelocity={effectiveVelocity}
            palette={fanPalettes[preferences.fanColor]}
            theme={theme}
          />
        </View>

        <View style={styles.controls}>
          <FanColorPalette selected={preferences.fanColor} theme={theme} onChange={selectCustomColor} />
          <SpeedSelector activeSpeed={speed} disabled={false} theme={theme} onChange={setSpeed} />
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
    </Animated.View>
  );
}

const styles = StyleSheet.create({
  screen: { flex: 1 },
  safeArea: { flex: 1, paddingHorizontal: 24, paddingVertical: 18 },
  stage: { flex: 1, alignItems: 'center', justifyContent: 'center', paddingTop: 18 },
  controls: { alignSelf: 'stretch', alignItems: 'center', gap: 16, paddingBottom: 8 },
  bottomControls: { width: '100%', flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between', marginTop: 3 },
  themeToggle: { width: 44, height: 44, borderRadius: 22, alignItems: 'center', justifyContent: 'center' },
  themeIcon: { fontSize: 23, lineHeight: 26, fontWeight: '500' },
  toggleSpacer: { width: 44 },
  powerButton: { width: 70, height: 70, borderRadius: 35, alignItems: 'center', justifyContent: 'center', shadowColor: '#000000', shadowOpacity: 0.16, shadowRadius: 10, shadowOffset: { width: 0, height: 6 }, elevation: 5 },
  powerIcon: { width: 22, height: 22, borderRadius: 11, borderWidth: 2.7, alignItems: 'center' },
  powerLine: { position: 'absolute', top: -6, width: 3, height: 12, borderRadius: 2 },
  pressed: { transform: [{ scale: 0.95 }], opacity: 0.9 },
});
