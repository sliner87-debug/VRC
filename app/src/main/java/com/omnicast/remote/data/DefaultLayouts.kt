package com.omnicast.remote.data

import com.omnicast.remote.model.ButtonAccent
import com.omnicast.remote.model.ChassisBackgroundTheme
import com.omnicast.remote.model.DeviceStatus
import com.omnicast.remote.model.MacroStep
import com.omnicast.remote.model.PictureMode
import com.omnicast.remote.model.RemoteActionKey
import com.omnicast.remote.model.RemoteBlockType
import com.omnicast.remote.model.RemoteLayoutProfile
import com.omnicast.remote.model.RemoteMacro
import com.omnicast.remote.model.RemoteWidgetItem
import com.omnicast.remote.model.SmartTvDevice
import com.omnicast.remote.model.SmartTvState
import com.omnicast.remote.model.TVBrand
import com.omnicast.remote.model.TVProtocol

object DefaultLayouts {

    val presetLayouts: List<RemoteLayoutProfile> = listOf(
        RemoteLayoutProfile(
            id = "layout-onn-vizio-55s4v1",
            name = "Onn. VIZIO 55S4V1",
            description = "Preprogrammed Vizio OS remote for Onn. Powered by VIZIO 55\" 4K UHD (55S4V1 / W4K55M-1030) with Input, Vizio Home, WatchFree+, DTS:X, and Dolby Vision Picture controls.",
            columns = 4,
            isPreset = true,
            chassisTheme = ChassisBackgroundTheme.STUDIO,
            chassisAccentHex = "#F97316",
            widgets = listOf(
                RemoteWidgetItem("v-power", RemoteBlockType.BUTTON, "Power", RemoteActionKey.Power, iconName = "Power", span = 1, accent = ButtonAccent.DANGER),
                RemoteWidgetItem("v-input", RemoteBlockType.BUTTON, "Input", RemoteActionKey.InputCycle, iconName = "Tv", span = 1, accent = ButtonAccent.DEFAULT),
                RemoteWidgetItem("v-home", RemoteBlockType.BUTTON, "Home", RemoteActionKey.Home, iconName = "Home", span = 1, accent = ButtonAccent.PRIMARY),
                RemoteWidgetItem("v-mute", RemoteBlockType.BUTTON, "Mute", RemoteActionKey.VolumeMute, iconName = "VolumeX", span = 1, accent = ButtonAccent.MUTED),
                RemoteWidgetItem("v-hdmi1", RemoteBlockType.BUTTON, "HDMI 1", RemoteActionKey.InputHDMI1, iconName = "Monitor", span = 1, accent = ButtonAccent.DEFAULT),
                RemoteWidgetItem("v-hdmi2", RemoteBlockType.BUTTON, "HDMI 2", RemoteActionKey.InputHDMI2, iconName = "Monitor", span = 1, accent = ButtonAccent.DEFAULT),
                RemoteWidgetItem("v-hdmi3", RemoteBlockType.BUTTON, "eARC 3", RemoteActionKey.InputHDMI3, iconName = "Monitor", span = 1, accent = ButtonAccent.DEFAULT),
                RemoteWidgetItem("v-pic", RemoteBlockType.BUTTON, "Picture", RemoteActionKey.PictureMode, iconName = "Sliders", span = 1, accent = ButtonAccent.DEFAULT),
                RemoteWidgetItem("v-dpad", RemoteBlockType.DPAD, "Navigation Pad", span = 4),
                RemoteWidgetItem("v-back", RemoteBlockType.BUTTON, "Back", RemoteActionKey.Back, iconName = "ArrowLeft", span = 1, accent = ButtonAccent.DEFAULT),
                RemoteWidgetItem("v-menu", RemoteBlockType.BUTTON, "Menu", RemoteActionKey.Info, iconName = "Asterisk", span = 1, accent = ButtonAccent.DEFAULT),
                RemoteWidgetItem("v-cc", RemoteBlockType.BUTTON, "CC", RemoteActionKey.ClosedCaptions, iconName = "Captions", span = 1, accent = ButtonAccent.DEFAULT),
                RemoteWidgetItem("v-audio", RemoteBlockType.BUTTON, "DTS:X", RemoteActionKey.AudioMode, iconName = "Speaker", span = 1, accent = ButtonAccent.DEFAULT),
                RemoteWidgetItem("v-rockers", RemoteBlockType.ROCKERS, "Volume & Channel", span = 4),
                RemoteWidgetItem("v-transport", RemoteBlockType.TRANSPORT, "Playback Controls", span = 4),
                RemoteWidgetItem(
                    id = "v-apps",
                    type = RemoteBlockType.APP_ROW,
                    label = "Vizio OS Quick Apps",
                    span = 4,
                    apps = listOf(RemoteActionKey.AppWatchFree, RemoteActionKey.AppNetflix, RemoteActionKey.AppYouTube, RemoteActionKey.AppPrime)
                )
            )
        ),
        RemoteLayoutProfile(
            id = "layout-everyday",
            name = "Everyday Streaming",
            description = "Balanced layout for Onn. Roku & Google TV with quick navigation, volume rockers, and streaming keys.",
            columns = 4,
            isPreset = true,
            widgets = listOf(
                RemoteWidgetItem("w-power", RemoteBlockType.BUTTON, "Power", RemoteActionKey.Power, iconName = "Power", span = 1, accent = ButtonAccent.DANGER),
                RemoteWidgetItem("w-home", RemoteBlockType.BUTTON, "Home", RemoteActionKey.Home, iconName = "Home", span = 2, accent = ButtonAccent.DEFAULT),
                RemoteWidgetItem("w-mute", RemoteBlockType.BUTTON, "Mute", RemoteActionKey.VolumeMute, iconName = "VolumeX", span = 1, accent = ButtonAccent.MUTED),
                RemoteWidgetItem("w-hdmi1", RemoteBlockType.BUTTON, "HDMI 1", RemoteActionKey.InputHDMI1, iconName = "Monitor", span = 1, accent = ButtonAccent.DEFAULT),
                RemoteWidgetItem("w-hdmi2", RemoteBlockType.BUTTON, "HDMI 2", RemoteActionKey.InputHDMI2, iconName = "Monitor", span = 1, accent = ButtonAccent.DEFAULT),
                RemoteWidgetItem("w-back", RemoteBlockType.BUTTON, "Back", RemoteActionKey.Back, iconName = "ArrowLeft", span = 1, accent = ButtonAccent.DEFAULT),
                RemoteWidgetItem("w-info", RemoteBlockType.BUTTON, "Options", RemoteActionKey.Info, iconName = "Asterisk", span = 1, accent = ButtonAccent.DEFAULT),
                RemoteWidgetItem("w-dpad", RemoteBlockType.DPAD, "Navigation Pad", span = 4),
                RemoteWidgetItem("w-rockers", RemoteBlockType.ROCKERS, "Volume & Channel", span = 4),
                RemoteWidgetItem("w-transport", RemoteBlockType.TRANSPORT, "Playback Controls", span = 4),
                RemoteWidgetItem(
                    id = "w-apps",
                    type = RemoteBlockType.APP_ROW,
                    label = "Quick Apps",
                    span = 4,
                    apps = listOf(RemoteActionKey.AppNetflix, RemoteActionKey.AppYouTube, RemoteActionKey.AppPrime, RemoteActionKey.AppDisney)
                )
            )
        ),
        RemoteLayoutProfile(
            id = "layout-onn-classic",
            name = "Onn. Classic Full",
            description = "Complete physical replacement remote including 0–9 channel keypad, Sleep, Captions, and Inputs.",
            columns = 4,
            isPreset = true,
            widgets = listOf(
                RemoteWidgetItem("c-power", RemoteBlockType.BUTTON, "Power", RemoteActionKey.Power, iconName = "Power", span = 1, accent = ButtonAccent.DANGER),
                RemoteWidgetItem("c-source", RemoteBlockType.BUTTON, "Source", RemoteActionKey.InputCycle, iconName = "Tv", span = 1, accent = ButtonAccent.DEFAULT),
                RemoteWidgetItem("c-cc", RemoteBlockType.BUTTON, "CC", RemoteActionKey.ClosedCaptions, iconName = "Captions", span = 1, accent = ButtonAccent.DEFAULT),
                RemoteWidgetItem("c-sleep", RemoteBlockType.BUTTON, "Sleep", RemoteActionKey.Sleep, iconName = "Moon", span = 1, accent = ButtonAccent.DEFAULT),
                RemoteWidgetItem("c-numpad", RemoteBlockType.NUMPAD, "Number Keypad", span = 4),
                RemoteWidgetItem("c-rockers", RemoteBlockType.ROCKERS, "Volume & Channel", span = 4),
                RemoteWidgetItem("c-dpad", RemoteBlockType.DPAD, "Navigation Pad", span = 4),
                RemoteWidgetItem("c-back", RemoteBlockType.BUTTON, "Back", RemoteActionKey.Back, iconName = "ArrowLeft", span = 2, accent = ButtonAccent.DEFAULT),
                RemoteWidgetItem("c-home", RemoteBlockType.BUTTON, "Home", RemoteActionKey.Home, iconName = "Home", span = 2, accent = ButtonAccent.PRIMARY),
                RemoteWidgetItem("c-transport", RemoteBlockType.TRANSPORT, "Playback Controls", span = 4)
            )
        ),
        RemoteLayoutProfile(
            id = "layout-cinema",
            name = "Minimal Cinema",
            description = "Distraction-free layout for dark rooms focusing on D-Pad navigation, Volume, and Playback.",
            columns = 4,
            isPreset = true,
            widgets = listOf(
                RemoteWidgetItem("m-power", RemoteBlockType.BUTTON, "Power", RemoteActionKey.Power, iconName = "Power", span = 1, accent = ButtonAccent.DANGER),
                RemoteWidgetItem("m-pic", RemoteBlockType.BUTTON, "Picture", RemoteActionKey.PictureMode, iconName = "Sliders", span = 2, accent = ButtonAccent.DEFAULT),
                RemoteWidgetItem("m-mute", RemoteBlockType.BUTTON, "Mute", RemoteActionKey.VolumeMute, iconName = "VolumeX", span = 1, accent = ButtonAccent.MUTED),
                RemoteWidgetItem("m-dpad", RemoteBlockType.DPAD, "Navigation Pad", span = 4),
                RemoteWidgetItem("m-vol-dn", RemoteBlockType.BUTTON, "Vol -", RemoteActionKey.VolumeDown, iconName = "Volume1", span = 1, accent = ButtonAccent.DEFAULT),
                RemoteWidgetItem("m-play", RemoteBlockType.BUTTON, "Play / Pause", RemoteActionKey.Play, iconName = "Play", span = 2, accent = ButtonAccent.PRIMARY),
                RemoteWidgetItem("m-vol-up", RemoteBlockType.BUTTON, "Vol +", RemoteActionKey.VolumeUp, iconName = "Volume2", span = 1, accent = ButtonAccent.DEFAULT),
                RemoteWidgetItem("m-back", RemoteBlockType.BUTTON, "Back", RemoteActionKey.Back, iconName = "ArrowLeft", span = 2, accent = ButtonAccent.DEFAULT),
                RemoteWidgetItem("m-home", RemoteBlockType.BUTTON, "Home", RemoteActionKey.Home, iconName = "Home", span = 2, accent = ButtonAccent.DEFAULT)
            )
        ),
        RemoteLayoutProfile(
            id = "layout-gaming",
            name = "Gaming & Inputs",
            description = "Instant HDMI 1/2/3 switching, Picture Mode toggle, Audio Mute, and D-Pad.",
            columns = 4,
            isPreset = true,
            widgets = listOf(
                RemoteWidgetItem("g-power", RemoteBlockType.BUTTON, "Power", RemoteActionKey.Power, iconName = "Power", span = 1, accent = ButtonAccent.DANGER),
                RemoteWidgetItem("g-hdmi1", RemoteBlockType.BUTTON, "HDMI 1", RemoteActionKey.InputHDMI1, iconName = "Gamepad2", span = 1, accent = ButtonAccent.PRIMARY),
                RemoteWidgetItem("g-hdmi2", RemoteBlockType.BUTTON, "HDMI 2", RemoteActionKey.InputHDMI2, iconName = "Monitor", span = 1, accent = ButtonAccent.DEFAULT),
                RemoteWidgetItem("g-hdmi3", RemoteBlockType.BUTTON, "HDMI 3", RemoteActionKey.InputHDMI3, iconName = "Monitor", span = 1, accent = ButtonAccent.DEFAULT),
                RemoteWidgetItem("g-pic", RemoteBlockType.BUTTON, "Picture Mode", RemoteActionKey.PictureMode, iconName = "Sliders", span = 2, accent = ButtonAccent.DEFAULT),
                RemoteWidgetItem("g-audio", RemoteBlockType.BUTTON, "Audio Mode", RemoteActionKey.AudioMode, iconName = "Speaker", span = 2, accent = ButtonAccent.DEFAULT),
                RemoteWidgetItem("g-dpad", RemoteBlockType.DPAD, "Navigation Pad", span = 4),
                RemoteWidgetItem("g-vol-dn", RemoteBlockType.BUTTON, "Vol -", RemoteActionKey.VolumeDown, iconName = "Volume1", span = 1, accent = ButtonAccent.DEFAULT),
                RemoteWidgetItem("g-mute", RemoteBlockType.BUTTON, "Mute", RemoteActionKey.VolumeMute, iconName = "VolumeX", span = 2, accent = ButtonAccent.MUTED),
                RemoteWidgetItem("g-vol-up", RemoteBlockType.BUTTON, "Vol +", RemoteActionKey.VolumeUp, iconName = "Volume2", span = 1, accent = ButtonAccent.DEFAULT)
            )
        )
    )

    val buttonPalette: List<RemoteWidgetItem> = listOf(
        RemoteWidgetItem("tpl-dpad", RemoteBlockType.DPAD, "D-Pad Cluster", span = 4, subLabel = "4-way + OK ring"),
        RemoteWidgetItem("tpl-rockers", RemoteBlockType.ROCKERS, "Vol & Ch Rockers", span = 4, subLabel = "Dual vertical paddles"),
        RemoteWidgetItem("tpl-transport", RemoteBlockType.TRANSPORT, "Transport Bar", span = 4, subLabel = "Replay · Rev · Play · Fwd"),
        RemoteWidgetItem("tpl-numpad", RemoteBlockType.NUMPAD, "0–9 Numpad", span = 4, subLabel = "Direct channel entry"),
        RemoteWidgetItem("tpl-approw", RemoteBlockType.APP_ROW, "Vizio OS App Bar", span = 4, apps = listOf(RemoteActionKey.AppWatchFree, RemoteActionKey.AppNetflix, RemoteActionKey.AppYouTube, RemoteActionKey.AppPrime), subLabel = "4 app shortcuts"),
        RemoteWidgetItem("tpl-pwr", RemoteBlockType.BUTTON, "Power", RemoteActionKey.Power, iconName = "Power", span = 1, accent = ButtonAccent.DANGER),
        RemoteWidgetItem("tpl-home", RemoteBlockType.BUTTON, "Home", RemoteActionKey.Home, iconName = "Home", span = 2, accent = ButtonAccent.PRIMARY),
        RemoteWidgetItem("tpl-back", RemoteBlockType.BUTTON, "Back", RemoteActionKey.Back, iconName = "ArrowLeft", span = 1, accent = ButtonAccent.DEFAULT),
        RemoteWidgetItem("tpl-mute", RemoteBlockType.BUTTON, "Mute", RemoteActionKey.VolumeMute, iconName = "VolumeX", span = 1, accent = ButtonAccent.MUTED),
        RemoteWidgetItem("tpl-volup", RemoteBlockType.BUTTON, "Vol +", RemoteActionKey.VolumeUp, iconName = "Volume2", span = 1, accent = ButtonAccent.DEFAULT),
        RemoteWidgetItem("tpl-voldn", RemoteBlockType.BUTTON, "Vol -", RemoteActionKey.VolumeDown, iconName = "Volume1", span = 1, accent = ButtonAccent.DEFAULT),
        RemoteWidgetItem("tpl-input", RemoteBlockType.BUTTON, "Input", RemoteActionKey.InputCycle, iconName = "Tv", span = 1, accent = ButtonAccent.DEFAULT),
        RemoteWidgetItem("tpl-hdmi1", RemoteBlockType.BUTTON, "HDMI 1", RemoteActionKey.InputHDMI1, iconName = "Monitor", span = 1, accent = ButtonAccent.DEFAULT),
        RemoteWidgetItem("tpl-hdmi2", RemoteBlockType.BUTTON, "HDMI 2", RemoteActionKey.InputHDMI2, iconName = "Monitor", span = 1, accent = ButtonAccent.DEFAULT),
        RemoteWidgetItem("tpl-hdmi3", RemoteBlockType.BUTTON, "HDMI 3 (eARC)", RemoteActionKey.InputHDMI3, iconName = "Monitor", span = 1, accent = ButtonAccent.DEFAULT),
        RemoteWidgetItem("tpl-livetv", RemoteBlockType.BUTTON, "Live TV", RemoteActionKey.InputTuner, iconName = "Tv", span = 1, accent = ButtonAccent.DEFAULT),
        RemoteWidgetItem("tpl-menu", RemoteBlockType.BUTTON, "Menu", RemoteActionKey.Info, iconName = "Asterisk", span = 1, accent = ButtonAccent.DEFAULT),
        RemoteWidgetItem("tpl-cc", RemoteBlockType.BUTTON, "Captions", RemoteActionKey.ClosedCaptions, iconName = "Captions", span = 1, accent = ButtonAccent.DEFAULT),
        RemoteWidgetItem("tpl-sleep", RemoteBlockType.BUTTON, "Sleep Timer", RemoteActionKey.Sleep, iconName = "Moon", span = 1, accent = ButtonAccent.DEFAULT),
        RemoteWidgetItem("tpl-pic", RemoteBlockType.BUTTON, "Picture Mode", RemoteActionKey.PictureMode, iconName = "Sliders", span = 2, accent = ButtonAccent.DEFAULT),
        RemoteWidgetItem("tpl-audio", RemoteBlockType.BUTTON, "Audio / DTS:X", RemoteActionKey.AudioMode, iconName = "Speaker", span = 2, accent = ButtonAccent.DEFAULT),
        RemoteWidgetItem("tpl-wf", RemoteBlockType.BUTTON, "WatchFree+", RemoteActionKey.AppWatchFree, iconName = "Tv", span = 2, accent = ButtonAccent.STREAMING),
        RemoteWidgetItem("tpl-replay", RemoteBlockType.BUTTON, "Replay 10s", RemoteActionKey.InstantReplay, iconName = "RotateCcw", span = 1, accent = ButtonAccent.DEFAULT),
        RemoteWidgetItem("tpl-search", RemoteBlockType.BUTTON, "Search", RemoteActionKey.Search, iconName = "Search", span = 2, accent = ButtonAccent.DEFAULT),
        RemoteWidgetItem("tpl-netflix", RemoteBlockType.BUTTON, "Netflix", RemoteActionKey.AppNetflix, iconName = "Tv", span = 2, accent = ButtonAccent.STREAMING),
        RemoteWidgetItem("tpl-yt", RemoteBlockType.BUTTON, "YouTube", RemoteActionKey.AppYouTube, iconName = "Play", span = 2, accent = ButtonAccent.STREAMING)
    )

    val defaultLazyGridKeys: List<RemoteWidgetItem> = listOf(
        RemoteWidgetItem("grid-power", RemoteBlockType.BUTTON, "Power", RemoteActionKey.Power, iconName = "Power", span = 1, accent = ButtonAccent.DANGER, subLabel = "TV"),
        RemoteWidgetItem("grid-input", RemoteBlockType.BUTTON, "Input", RemoteActionKey.InputCycle, iconName = "Tv", span = 1, accent = ButtonAccent.DEFAULT, subLabel = "Source"),
        RemoteWidgetItem("grid-home", RemoteBlockType.BUTTON, "Home", RemoteActionKey.Home, iconName = "Home", span = 1, accent = ButtonAccent.PRIMARY, subLabel = "OS"),
        RemoteWidgetItem("grid-mute", RemoteBlockType.BUTTON, "Mute", RemoteActionKey.VolumeMute, iconName = "VolumeX", span = 1, accent = ButtonAccent.MUTED, subLabel = "Audio"),

        RemoteWidgetItem("grid-rev", RemoteBlockType.BUTTON, "Rewind", RemoteActionKey.Rev, iconName = "Rewind", span = 1, accent = ButtonAccent.DEFAULT),
        RemoteWidgetItem("grid-up", RemoteBlockType.BUTTON, "Up", RemoteActionKey.Up, iconName = "ArrowUp", span = 2, accent = ButtonAccent.PRIMARY, subLabel = "Nav"),
        RemoteWidgetItem("grid-menu", RemoteBlockType.BUTTON, "Menu", RemoteActionKey.Info, iconName = "Asterisk", span = 1, accent = ButtonAccent.DEFAULT, subLabel = "Options"),

        RemoteWidgetItem("grid-left", RemoteBlockType.BUTTON, "Left", RemoteActionKey.Left, iconName = "ArrowLeftNav", span = 1, accent = ButtonAccent.PRIMARY),
        RemoteWidgetItem("grid-ok", RemoteBlockType.BUTTON, "OK", RemoteActionKey.Select, iconName = "Select", span = 2, accent = ButtonAccent.PRIMARY, subLabel = "Select"),
        RemoteWidgetItem("grid-right", RemoteBlockType.BUTTON, "Right", RemoteActionKey.Right, iconName = "ArrowRightNav", span = 1, accent = ButtonAccent.PRIMARY),

        RemoteWidgetItem("grid-back", RemoteBlockType.BUTTON, "Back", RemoteActionKey.Back, iconName = "ArrowLeft", span = 1, accent = ButtonAccent.DEFAULT, subLabel = "Return"),
        RemoteWidgetItem("grid-down", RemoteBlockType.BUTTON, "Down", RemoteActionKey.Down, iconName = "ArrowDown", span = 2, accent = ButtonAccent.PRIMARY, subLabel = "Nav"),
        RemoteWidgetItem("grid-play", RemoteBlockType.BUTTON, "Play / Pause", RemoteActionKey.Play, iconName = "Play", span = 1, accent = ButtonAccent.DEFAULT),

        RemoteWidgetItem("grid-vol-up", RemoteBlockType.BUTTON, "Vol +", RemoteActionKey.VolumeUp, iconName = "Volume2", span = 1, accent = ButtonAccent.DEFAULT, subLabel = "Audio"),
        RemoteWidgetItem("grid-vol-dn", RemoteBlockType.BUTTON, "Vol -", RemoteActionKey.VolumeDown, iconName = "Volume1", span = 1, accent = ButtonAccent.DEFAULT, subLabel = "Audio"),
        RemoteWidgetItem("grid-ch-up", RemoteBlockType.BUTTON, "Ch +", RemoteActionKey.ChannelUp, iconName = "ChannelUp", span = 1, accent = ButtonAccent.DEFAULT, subLabel = "Tuner"),
        RemoteWidgetItem("grid-ch-dn", RemoteBlockType.BUTTON, "Ch -", RemoteActionKey.ChannelDown, iconName = "ChannelDown", span = 1, accent = ButtonAccent.DEFAULT, subLabel = "Tuner"),

        RemoteWidgetItem("grid-fwd", RemoteBlockType.BUTTON, "Fast Fwd", RemoteActionKey.Fwd, iconName = "FastForward", span = 1, accent = ButtonAccent.DEFAULT),
        RemoteWidgetItem("grid-hdmi1", RemoteBlockType.BUTTON, "HDMI 1", RemoteActionKey.InputHDMI1, iconName = "Monitor", span = 1, accent = ButtonAccent.DEFAULT),
        RemoteWidgetItem("grid-hdmi2", RemoteBlockType.BUTTON, "HDMI 2", RemoteActionKey.InputHDMI2, iconName = "Monitor", span = 1, accent = ButtonAccent.DEFAULT),
        RemoteWidgetItem("grid-search", RemoteBlockType.BUTTON, "Search", RemoteActionKey.Search, iconName = "Search", span = 1, accent = ButtonAccent.DEFAULT),

        RemoteWidgetItem("grid-num-1", RemoteBlockType.BUTTON, "1", RemoteActionKey.Num1, span = 1, accent = ButtonAccent.DEFAULT),
        RemoteWidgetItem("grid-num-2", RemoteBlockType.BUTTON, "2", RemoteActionKey.Num2, span = 1, accent = ButtonAccent.DEFAULT),
        RemoteWidgetItem("grid-num-3", RemoteBlockType.BUTTON, "3", RemoteActionKey.Num3, span = 1, accent = ButtonAccent.DEFAULT),
        RemoteWidgetItem("grid-num-4", RemoteBlockType.BUTTON, "4", RemoteActionKey.Num4, span = 1, accent = ButtonAccent.DEFAULT),
        RemoteWidgetItem("grid-num-5", RemoteBlockType.BUTTON, "5", RemoteActionKey.Num5, span = 1, accent = ButtonAccent.DEFAULT),
        RemoteWidgetItem("grid-num-6", RemoteBlockType.BUTTON, "6", RemoteActionKey.Num6, span = 1, accent = ButtonAccent.DEFAULT),
        RemoteWidgetItem("grid-num-7", RemoteBlockType.BUTTON, "7", RemoteActionKey.Num7, span = 1, accent = ButtonAccent.DEFAULT),
        RemoteWidgetItem("grid-num-8", RemoteBlockType.BUTTON, "8", RemoteActionKey.Num8, span = 1, accent = ButtonAccent.DEFAULT),
        RemoteWidgetItem("grid-num-9", RemoteBlockType.BUTTON, "9", RemoteActionKey.Num9, span = 1, accent = ButtonAccent.DEFAULT),
        RemoteWidgetItem("grid-num-0", RemoteBlockType.BUTTON, "0", RemoteActionKey.Num0, span = 1, accent = ButtonAccent.DEFAULT),
        RemoteWidgetItem("grid-netflix", RemoteBlockType.BUTTON, "Netflix", RemoteActionKey.AppNetflix, iconName = "Tv", span = 1, accent = ButtonAccent.STREAMING),
        RemoteWidgetItem("grid-youtube", RemoteBlockType.BUTTON, "YouTube", RemoteActionKey.AppYouTube, iconName = "Play", span = 1, accent = ButtonAccent.STREAMING)
    )

    val defaultDevices: List<SmartTvDevice> = listOf(
        SmartTvDevice(
            id = "dev-onn-55s4v1",
            name = "Onn. Powered by VIZIO 55\" 4K",
            brand = TVBrand.ONN,
            model = "55S4V1 / W4K55M-1030 (Vizio OS · Dolby Vision · DTS:X)",
            ip = "192.168.1.114",
            port = 7345,
            protocol = TVProtocol.VIZIO_SMARTCAST,
            mac = "A4:8D:3B:55:4V:01",
            room = "Living Room",
            isVirtual = true,
            status = DeviceStatus.CONNECTED,
            codeBankId = "onn-vizio-os",
            layoutId = "layout-onn-vizio-55s4v1",
            state = SmartTvState(
                power = true,
                volume = 24,
                muted = false,
                input = "Vizio Home",
                channel = 14,
                currentApp = "Vizio OS Home",
                playing = true,
                captions = false,
                pictureMode = PictureMode.Cinema,
                sleepMinutes = 0,
                lastCommandLabel = "Programmed",
                lastCodeSent = "SmartCast :7345 · Code 1758",
                osdNotice = "Onn. 55S4V1 (W4K55M-1030) · Ready"
            )
        ),
        SmartTvDevice(
            id = "dev-onn-living",
            name = "Onn. 55\" 4K Roku TV",
            brand = TVBrand.ONN,
            model = "100012587 (Roku TV)",
            ip = "192.168.1.118",
            port = 8060,
            protocol = TVProtocol.ROKU_ECP,
            mac = "B8:3E:59:A2:44:10",
            room = "Family Room",
            isVirtual = true,
            status = DeviceStatus.CONNECTED,
            codeBankId = "onn-roku-4k",
            layoutId = "layout-everyday",
            state = SmartTvState(
                power = true,
                volume = 20,
                muted = false,
                input = "Roku Home",
                channel = 14,
                currentApp = "Roku Home",
                playing = true,
                captions = false,
                pictureMode = PictureMode.Cinema,
                sleepMinutes = 0,
                lastCommandLabel = "Ready",
                lastCodeSent = "ECP:8060 · Code 1756",
                osdNotice = "Onn. Roku TV Connected over Wi-Fi"
            )
        ),
        SmartTvDevice(
            id = "dev-onn-bedroom",
            name = "Bedroom Onn. Google TV 4K Pro",
            brand = TVBrand.ONN,
            model = "100135728 (Google TV)",
            ip = "192.168.1.128",
            port = 6466,
            protocol = TVProtocol.GOOGLE_TV,
            mac = "D4:6A:91:19:7C:02",
            room = "Bedroom",
            isVirtual = true,
            status = DeviceStatus.CONNECTED,
            codeBankId = "onn-google-tv",
            layoutId = "layout-cinema",
            state = SmartTvState(
                power = true,
                volume = 18,
                muted = false,
                input = "Google TV",
                channel = 4,
                currentApp = "YouTube",
                playing = true,
                captions = true,
                pictureMode = PictureMode.Standard,
                sleepMinutes = 30,
                lastCommandLabel = "App Launched",
                lastCodeSent = "KEYCODE_HOME · Code 4398",
                osdNotice = "YouTube · 4K HDR"
            )
        ),
        SmartTvDevice(
            id = "dev-onn-den",
            name = "Den Onn. 32\" Classic HD",
            brand = TVBrand.ONN,
            model = "ONA19HO017 (IR Bridge)",
            ip = "192.168.1.142",
            port = 8060,
            protocol = TVProtocol.ONN_IR_BRIDGE,
            mac = "7C:2E:BD:51:08:9A",
            room = "Den",
            isVirtual = true,
            status = DeviceStatus.STANDBY,
            codeBankId = "onn-classic-lcd",
            layoutId = "layout-onn-classic",
            state = SmartTvState(
                power = false,
                volume = 15,
                muted = false,
                input = "HDMI 1",
                channel = 7,
                currentApp = "HDMI 1",
                playing = false,
                captions = false,
                pictureMode = PictureMode.Standard,
                sleepMinutes = 0,
                lastCommandLabel = "Standby",
                lastCodeSent = "NEC 0x04FB · Code 0017",
                osdNotice = "Standby Mode"
            )
        )
    )

    val defaultMacros: List<RemoteMacro> = listOf(
        RemoteMacro(
            id = "macro-movie",
            name = "Movie Night",
            description = "Wake TV, switch to Cinema picture mode, launch Netflix, and set comfortable evening volume.",
            steps = listOf(
                MacroStep("ms-1", RemoteActionKey.PowerOn, "Power On", 400L),
                MacroStep("ms-2", RemoteActionKey.PictureMode, "Cinema Picture", 350L),
                MacroStep("ms-3", RemoteActionKey.AppNetflix, "Launch Netflix", 500L)
            )
        ),
        RemoteMacro(
            id = "macro-console",
            name = "Console Gaming",
            description = "Switch directly to HDMI 1 and enable low-latency picture mode.",
            steps = listOf(
                MacroStep("ms-4", RemoteActionKey.PowerOn, "Power On", 350L),
                MacroStep("ms-5", RemoteActionKey.InputHDMI1, "Select HDMI 1", 300L),
                MacroStep("ms-6", RemoteActionKey.PictureMode, "Game Picture", 250L)
            )
        ),
        RemoteMacro(
            id = "macro-bedtime",
            name = "All Off & Sleep",
            description = "Mute audio and power off the active Smart TV cleanly.",
            steps = listOf(
                MacroStep("ms-7", RemoteActionKey.VolumeMute, "Mute Audio", 250L),
                MacroStep("ms-8", RemoteActionKey.PowerOff, "Power Off", 300L)
            )
        )
    )
}
