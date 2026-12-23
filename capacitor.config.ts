import type { CapacitorConfig } from '@capacitor/cli';

const config: CapacitorConfig = {
  appId: 'com.jenissimo.bottleship',
  appName: 'BottleShip',
  webDir: 'dist'
  server: {
    androidScheme: 'https',
    cleartext: true,
    hostname: 'bottleship.local',
  },
  android: {
    allowMixedContent: true,
    webContentsDebuggingEnabled: true,
  },
};

export default config;
