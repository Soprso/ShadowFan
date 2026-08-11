import { Image } from 'expo-image';
import { StyleSheet, Text, View } from 'react-native';

// loading.png is 1536x1024 (landscape, transparent background).
const LOGO_ASPECT_RATIO = 1536 / 1024;

/**
 * Lightweight branded loading overlay.
 *
 * Matches the native splash background (#0A0C22) so the swap from the native
 * splash to this overlay is seamless. Shown only for a brief moment, then
 * faded out by the root layout.
 */
export function LoadingScreen() {
  return (
    <View style={styles.container} pointerEvents="none">
      <Image
        source={require('@/assets/images/loading.png')}
        style={styles.logo}
        contentFit="contain"
      />
      <Text style={styles.brand}>Shadow Studio Labs</Text>
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    position: 'absolute',
    top: 0,
    left: 0,
    right: 0,
    bottom: 0,
    backgroundColor: '#0A0C22',
    alignItems: 'center',
    justifyContent: 'center',
  },
  // Matches the native splash "imageWidth" (160dp) so the swap is seamless.
  logo: {
    width: 160,
    maxWidth: '100%',
    aspectRatio: LOGO_ASPECT_RATIO,
  },
  brand: {
    marginTop: 24,
    fontSize: 16,
    fontWeight: '600',
    letterSpacing: 3,
    color: '#E4E2F6',
    textAlign: 'center',
  },
});
