# OmniCast Remote (Android)

Native Android (Kotlin + Jetpack Compose + Material 3) Universal Wi-Fi Smart TV Remote & Onn. Code Studio, rewritten from the original OmniCast Remote React/Express application.

## Features

- **Remote Studio (`RemoteScreen`)**:
  - Tactile 4-column customizable remote chassis (`Keys`, `Pad` swipe-gesture touchpad, and `Edit` block customizer)
  - 5 preset layouts (Onn. Powered by VIZIO 55S4V1, Onn. Roku TV Classic, Minimalist Streaming, Classic Cable/DVR, Dual-Screen Gamer) with clone, rename, reset, and `+ Add Control` palette
  - Chassis Palette with 6 accent presets + custom hex color and 6 chassis finish themes (`Auto Studio`, `Obsidian`, `Graphite`, `Midnight`, `Titanium`, `Ivory`)
  - Live TV Display State monitor, connected device switcher, Wi-Fi TV keyboard (`Lit_<char>`), hardware IR blaster (`ConsumerIrManager`) + haptic feedback toggles, natural-language Voice Command Studio, Quick Macros, and Signal History log
- **Onn. Code Directory (`OnnCodesScreen`)**:
  - 7 preprogrammed Onn. code banks (4-digit, 5-digit, NEC IR headers, Roku ECP, Vizio SmartCast, Google TV) with one-tap `Bind to TV`, live key testing, expandable keymap matrix, and 26 Onn. TV/streaming models lookup
- **Wi-Fi TV Manager (`DevicesScreen`)**:
  - Native Android LAN discovery (`NsdManager` `_viziocast._tcp.` + UDP SSDP `roku:ecp` / `dial:1`)
  - Real 3-attempt TCP latency/reachability diagnostics, Vizio SmartCast 2-step 4-digit PIN pairing, Sandbox vs Direct LAN mode switching, and manual IP pairing/probing
- **Macro Studio (`MacrosScreen`)**:
  - Multi-step TV automation sequences with editable step delays (`150ms`–`2500ms`), reordering, live execution highlighting, and one-tap pinning onto the remote chassis
