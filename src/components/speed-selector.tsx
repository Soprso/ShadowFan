import { Pressable, StyleSheet, Text, View } from 'react-native';
import type { FanTheme } from '@/constants/fan-theme';
import { playSwitchSound } from '@/hooks/switch-sound';

type SpeedSelectorProps = {
  activeSpeed: number;
  disabled: boolean;
  theme: FanTheme;
  onChange: (speed: number) => void;
};

export function SpeedSelector({ activeSpeed, disabled, theme, onChange }: SpeedSelectorProps) {
  return (
    <View style={[styles.container, disabled && styles.disabled]} accessibilityLabel="Fan speed">
      <View style={styles.buttons}>
        {[1, 2, 3, 4, 5].map((speed) => {
          const selected = activeSpeed === speed;
          return (
            <Pressable
              key={speed}
              accessibilityRole="button"
              accessibilityLabel={`Set speed ${speed}`}
              accessibilityState={{ selected, disabled }}
              disabled={disabled}
              onPress={() => {
                playSwitchSound();
                onChange(speed);
              }}
              style={({ pressed }) => [styles.button, { backgroundColor: theme.control }, selected && { backgroundColor: theme.controlActive }, pressed && !disabled && styles.pressed]}>
              <Text style={[styles.buttonText, { color: theme.controlText }, selected && styles.buttonTextSelected]}>{speed}</Text>
            </Pressable>
          );
        })}
      </View>
    </View>
  );
}

const styles = StyleSheet.create({
  container: { alignSelf: 'stretch' },
  disabled: { opacity: 0.46 },
  buttons: { flexDirection: 'row', justifyContent: 'space-between', gap: 9 },
  button: { flex: 1, height: 44, borderRadius: 15, alignItems: 'center', justifyContent: 'center' },
  buttonText: { fontSize: 16, fontWeight: '800' },
  buttonTextSelected: { color: '#FFFFFF' },
  pressed: { transform: [{ scale: 0.95 }] },
});
