import { useState } from 'react';
import { Download, Smartphone, Vibrate, WifiOff } from 'lucide-react';
import { useOnlineStatus, usePWAInstall } from '../hooks/usePWAInstall';

interface AndroidInstallCardProps {
  hapticsEnabled: boolean;
  onToggleHaptics: () => void;
}

export function AndroidInstallCard({ hapticsEnabled, onToggleHaptics }: AndroidInstallCardProps) {
  const { isInstallable, isInstalled, isIOS, isAndroid, install } = usePWAInstall();
  const [showGuide, setShowGuide] = useState(false);

  return (
    <section className="rounded-2xl border border-zinc-200 dark:border-white/10 bg-white dark:bg-[#13161B] p-4">
      <div className="flex items-center justify-between gap-2 mb-2.5">
        <div className="flex items-center gap-2">
          <Smartphone className="w-4 h-4 text-orange-500" />
          <h2 className="font-display text-sm font-semibold text-zinc-900 dark:text-zinc-100">
            Android App & Haptics
          </h2>
        </div>
        {isInstalled && (
          <span className="text-xs font-medium text-emerald-600 dark:text-emerald-400">
            Installed on Device
          </span>
        )}
      </div>

      <div className="flex flex-col gap-2.5">
        <div className="flex items-center justify-between gap-3 py-1">
          <div className="flex items-center gap-2 text-xs text-zinc-600 dark:text-zinc-300">
            <Vibrate className="w-3.5 h-3.5 text-zinc-400" />
            <span>Tactile Vibration on Keypress</span>
          </div>
          <button
            type="button"
            role="switch"
            aria-checked={hapticsEnabled}
            onClick={onToggleHaptics}
            className={`px-3 py-1 rounded-lg text-xs font-semibold transition-colors ${
              hapticsEnabled
                ? 'bg-orange-500 text-white'
                : 'bg-zinc-100 dark:bg-white/10 text-zinc-600 dark:text-zinc-300'
            }`}
          >
            {hapticsEnabled ? 'On' : 'Off'}
          </button>
        </div>

        {!isInstalled && isInstallable && (
          <button
            type="button"
            onClick={() => void install()}
            className="w-full h-10 rounded-xl bg-orange-500 hover:bg-orange-600 text-white text-xs font-semibold inline-flex items-center justify-center gap-2 transition-colors"
          >
            <Smartphone className="w-3.5 h-3.5" />
            <span>Install App on Android Home Screen</span>
          </button>
        )}

        <a
          href="/api/android/project-zip"
          download="OmniCast-Onn-55S4V1-Android-APK-Project.zip"
          className={`w-full h-10 rounded-xl text-xs font-semibold inline-flex items-center justify-center gap-2 transition-colors ${
            !isInstalled && isInstallable
              ? 'border border-zinc-200 dark:border-white/10 bg-zinc-50 dark:bg-[#0E1116] hover:border-orange-500/50 text-zinc-800 dark:text-zinc-200'
              : 'bg-orange-500 hover:bg-orange-600 text-white'
          }`}
        >
          <Download className="w-3.5 h-3.5" />
          <span>Download Native Android APK Project (.zip)</span>
        </a>

        <p className="text-[11px] text-zinc-500 dark:text-zinc-400 leading-snug">
          Install instantly as a fullscreen Android PWA, or build the native Kotlin APK for <strong>Onn. 55S4V1 / W4K55M-1030</strong> (SmartCast PIN pairing, mDNS scan, &amp; IR blaster).
        </p>

        {!isInstalled && !isInstallable && (
          <>
            <button
              type="button"
              onClick={() => setShowGuide((v) => !v)}
              className="w-full h-9 rounded-xl border border-zinc-200 dark:border-white/10 bg-zinc-50 dark:bg-[#0E1116] hover:border-orange-500/50 text-xs font-medium text-zinc-800 dark:text-zinc-200 inline-flex items-center justify-center gap-2"
            >
              <Smartphone className="w-3.5 h-3.5 text-orange-500" />
              <span>
                {isIOS
                  ? 'Install on iPhone / iPad'
                  : isAndroid
                    ? 'Install on Android Home Screen & APK Guide'
                    : 'How to Install on Android & Build .APK'}
              </span>
            </button>

            {showGuide && (
              <div className="rounded-xl border border-zinc-200 dark:border-white/10 bg-zinc-50 dark:bg-[#0B0D10] p-3 text-xs text-zinc-600 dark:text-zinc-300 leading-relaxed space-y-2">
                {isIOS ? (
                  <p>
                    Tap <strong>Share</strong> in Safari, then choose <strong>Add to Home Screen</strong>.
                  </p>
                ) : (
                  <>
                    <p>
                      <strong>Option 1 — Instant Android App (Chrome):</strong> Open Chrome menu (<strong>⋮</strong>) on your Android phone and tap <strong>Install app</strong> (or <strong>Add to Home screen</strong>) for fullscreen offline control.
                    </p>
                    <p>
                      <strong>Option 2 — Build APK in Android Studio:</strong> Unzip the downloaded project, open the folder in Android Studio, and click <strong>Build → Generate APK</strong> (or run <code className="font-mono">gradle assembleDebug</code>).
                    </p>
                    <p>
                      <strong>Option 3 — Cloud APK Build (No Install):</strong> Upload the unzipped folder to a GitHub repo and run the included <strong>Build Android APK</strong> workflow under Actions to download <code className="font-mono">app-debug.apk</code>.
                    </p>
                  </>
                )}
              </div>
            )}
          </>
        )}
      </div>
    </section>
  );
}

export function OfflineIndicator() {
  const isOnline = useOnlineStatus();
  if (isOnline) return null;

  return (
    <div className="fixed bottom-16 md:bottom-4 left-4 z-50 flex items-center gap-2 rounded-lg bg-amber-600 px-3 py-2 text-xs font-semibold text-white shadow-lg">
      <WifiOff className="w-3.5 h-3.5 shrink-0" />
      <span>Offline Mode — Cached Onn codes & layouts active</span>
    </div>
  );
}
