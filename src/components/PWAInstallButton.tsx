import { useState } from 'react';
import { Check, Copy, Download, Share, Smartphone, X } from 'lucide-react';
import { usePWAInstall } from '../hooks/usePWAInstall';

export function PWAInstallButton() {
  const { isInstallable, isInstalled, isIOS, isAndroid, install } = usePWAInstall();
  const [showGuideModal, setShowGuideModal] = useState(false);
  const [copiedUrl, setCopiedUrl] = useState(false);

  // Automatically suppress when running as an installed standalone app
  if (isInstalled) {
    return null;
  }

  // Show only when native install prompt is ready OR on mobile (Android / iOS)
  if (!isInstallable && !isAndroid && !isIOS) {
    return null;
  }

  const handleClick = () => {
    if (isInstallable) {
      void install();
    } else {
      setShowGuideModal(true);
    }
  };

  const handleCopyUrl = async () => {
    try {
      await navigator.clipboard.writeText(window.location.origin);
      setCopiedUrl(true);
      setTimeout(() => setCopiedUrl(false), 2000);
    } catch {
      // Clipboard API unavailable
    }
  };

  return (
    <>
      <button
        type="button"
        onClick={handleClick}
        className="inline-flex items-center gap-1.5 px-3 py-2 text-xs font-semibold rounded-lg border border-zinc-200 dark:border-white/15 bg-zinc-100 hover:bg-zinc-200 dark:bg-white/5 dark:hover:bg-white/10 text-zinc-900 dark:text-zinc-100 transition-colors whitespace-nowrap shrink-0 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-orange-500"
      >
        <Smartphone className="w-3.5 h-3.5 text-orange-500" />
        <span>Install App</span>
      </button>

      {showGuideModal && (
        <div
          className="fixed inset-0 z-50 flex items-center justify-center bg-black/70 backdrop-blur-sm p-4"
          role="dialog"
          aria-modal="true"
          aria-labelledby="pwa-install-dialog-title"
        >
          <div className="w-full max-w-md rounded-2xl border border-zinc-200 dark:border-white/10 bg-white dark:bg-[#13161B] p-5 shadow-2xl">
            <div className="flex items-start justify-between gap-3">
              <div className="flex items-center gap-2.5">
                <div className="w-9 h-9 rounded-xl bg-orange-500/15 text-orange-500 flex items-center justify-center shrink-0">
                  <Smartphone className="w-5 h-5" />
                </div>
                <div>
                  <h3
                    id="pwa-install-dialog-title"
                    className="font-display text-base font-semibold text-zinc-900 dark:text-zinc-100"
                  >
                    {isIOS ? 'Install on iPhone / iPad' : 'Install on Android'}
                  </h3>
                  <p className="text-xs text-zinc-500 dark:text-zinc-400">
                    Fullscreen home screen app with offline code banks
                  </p>
                </div>
              </div>
              <button
                type="button"
                onClick={() => setShowGuideModal(false)}
                aria-label="Close install guide"
                className="p-1.5 rounded-lg text-zinc-400 hover:text-zinc-600 dark:hover:text-zinc-200 hover:bg-zinc-100 dark:hover:bg-white/10"
              >
                <X className="w-4 h-4" />
              </button>
            </div>

            {isIOS ? (
              <div className="mt-4 space-y-2.5 text-xs text-zinc-600 dark:text-zinc-300 leading-relaxed">
                <p className="flex items-center gap-2">
                  <Share className="w-4 h-4 text-orange-500 shrink-0" />
                  <span>
                    1. Tap the <strong>Share</strong> button in Safari&apos;s toolbar.
                  </span>
                </p>
                <p>
                  2. Scroll down and tap <strong>Add to Home Screen</strong>.
                </p>
              </div>
            ) : (
              <div className="mt-4 space-y-3 text-xs text-zinc-600 dark:text-zinc-300 leading-relaxed">
                <div className="rounded-xl border border-zinc-200 dark:border-white/10 bg-zinc-50 dark:bg-[#0B0D10] p-3 space-y-1.5">
                  <p className="font-semibold text-zinc-900 dark:text-zinc-100">
                    Instant Home Screen Install (Chrome / Edge)
                  </p>
                  <p>
                    1. Open this app directly in <strong>Chrome for Android</strong> (not inside an embedded preview frame).
                  </p>
                  <p>
                    2. Tap the <strong>⋮</strong> browser menu and select <strong>Install app</strong> (or <strong>Add to Home screen</strong>).
                  </p>
                  <button
                    type="button"
                    onClick={() => void handleCopyUrl()}
                    className="mt-1.5 inline-flex items-center gap-1.5 px-2.5 py-1.5 rounded-lg bg-zinc-200/80 dark:bg-white/10 hover:bg-zinc-300 dark:hover:bg-white/15 text-[11px] font-medium text-zinc-800 dark:text-zinc-200"
                  >
                    {copiedUrl ? (
                      <>
                        <Check className="w-3.5 h-3.5 text-emerald-500" />
                        <span>Copied App URL</span>
                      </>
                    ) : (
                      <>
                        <Copy className="w-3.5 h-3.5" />
                        <span>Copy App URL for Chrome</span>
                      </>
                    )}
                  </button>
                </div>

                <div className="rounded-xl border border-zinc-200 dark:border-white/10 bg-zinc-50 dark:bg-[#0B0D10] p-3 space-y-2">
                  <p className="font-semibold text-zinc-900 dark:text-zinc-100">
                    Native Kotlin APK (LAN Wi-Fi + IR Blaster)
                  </p>
                  <p>
                    For direct local Wi-Fi mDNS discovery and built-in phone IR emitter control, download the preconfigured Android Studio / GitHub Actions APK project:
                  </p>
                  <a
                    href="/api/android/project-zip"
                    download="OmniCast-Onn-55S4V1-Android-APK-Project.zip"
                    className="w-full h-9 rounded-lg bg-orange-500 hover:bg-orange-600 text-white text-xs font-semibold inline-flex items-center justify-center gap-2 transition-colors"
                  >
                    <Download className="w-3.5 h-3.5" />
                    <span>Download Android APK Project (.zip)</span>
                  </a>
                </div>
              </div>
            )}

            <button
              type="button"
              onClick={() => setShowGuideModal(false)}
              className="mt-4 w-full h-9 rounded-xl bg-zinc-100 dark:bg-white/10 hover:bg-zinc-200 dark:hover:bg-white/15 text-xs font-semibold text-zinc-800 dark:text-zinc-200 transition-colors"
            >
              Done
            </button>
          </div>
        </div>
      )}
    </>
  );
}
