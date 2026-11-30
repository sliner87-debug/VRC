package com.omnicast.remote.data

import com.omnicast.remote.model.CommandCategory
import com.omnicast.remote.model.OnnBankCommandEntry
import com.omnicast.remote.model.OnnCodeBank
import com.omnicast.remote.model.OnnCommandDefinition
import com.omnicast.remote.model.OnnSeries
import com.omnicast.remote.model.OnnTvModel
import com.omnicast.remote.model.RemoteActionKey
import com.omnicast.remote.model.SmartTvApp
import com.omnicast.remote.model.TVProtocol
import com.omnicast.remote.model.VizioSmartCastAppConfig
import com.omnicast.remote.model.VizioSmartCastKey

object OnnCodeDatabase {

    val smartTvApps: List<SmartTvApp> = listOf(
        SmartTvApp("watchfree", "WatchFree+", RemoteActionKey.AppWatchFree, "watchfree", 0xFFF97316),
        SmartTvApp("12", "Netflix", RemoteActionKey.AppNetflix, "12", 0xFFE50914),
        SmartTvApp("837", "YouTube", RemoteActionKey.AppYouTube, "837", 0xFFFF0000),
        SmartTvApp("13", "Prime Video", RemoteActionKey.AppPrime, "13", 0xFF00A8E1),
        SmartTvApp("291097", "Disney+", RemoteActionKey.AppDisney, "291097", 0xFF113CCF),
        SmartTvApp("2285", "Hulu", RemoteActionKey.AppHulu, "2285", 0xFF1CE783),
        SmartTvApp("61322", "Max", RemoteActionKey.AppMax, "61322", 0xFF002BE7),
        SmartTvApp("41468", "Tubi", RemoteActionKey.AppTubi, "41468", 0xFFFA382F),
        SmartTvApp("151908", "Roku Channel", RemoteActionKey.AppRokuChannel, "151908", 0xFF662D91)
    )

    val baseCommands: Map<RemoteActionKey, OnnCommandDefinition> = listOf(
        OnnCommandDefinition(RemoteActionKey.Power, "Power Toggle", CommandCategory.POWER, "Power", "KEYCODE_POWER", "0xE71010EF", VizioSmartCastKey(11, 2)),
        OnnCommandDefinition(RemoteActionKey.PowerOn, "Power On", CommandCategory.POWER, "PowerOn", "KEYCODE_WAKEUP", "0xE71012ED", VizioSmartCastKey(11, 1)),
        OnnCommandDefinition(RemoteActionKey.PowerOff, "Power Off", CommandCategory.POWER, "PowerOff", "KEYCODE_SLEEP", "0xE71014EB", VizioSmartCastKey(11, 0)),
        OnnCommandDefinition(RemoteActionKey.VolumeUp, "Volume +", CommandCategory.AUDIO, "VolumeUp", "KEYCODE_VOLUME_UP", "0xE71018E7", VizioSmartCastKey(5, 1)),
        OnnCommandDefinition(RemoteActionKey.VolumeDown, "Volume -", CommandCategory.AUDIO, "VolumeDown", "KEYCODE_VOLUME_DOWN", "0xE7101AE5", VizioSmartCastKey(5, 0)),
        OnnCommandDefinition(RemoteActionKey.VolumeMute, "Mute", CommandCategory.AUDIO, "VolumeMute", "KEYCODE_VOLUME_MUTE", "0xE7101CE3", VizioSmartCastKey(5, 4)),
        OnnCommandDefinition(RemoteActionKey.ChannelUp, "Channel +", CommandCategory.INPUT, "ChannelUp", "KEYCODE_CHANNEL_UP", "0xE71020DF", VizioSmartCastKey(8, 1)),
        OnnCommandDefinition(RemoteActionKey.ChannelDown, "Channel -", CommandCategory.INPUT, "ChannelDown", "KEYCODE_CHANNEL_DOWN", "0xE71022DD", VizioSmartCastKey(8, 0)),
        OnnCommandDefinition(RemoteActionKey.Up, "Up", CommandCategory.NAV, "Up", "KEYCODE_DPAD_UP", "0xE71040BF", VizioSmartCastKey(3, 8)),
        OnnCommandDefinition(RemoteActionKey.Down, "Down", CommandCategory.NAV, "Down", "KEYCODE_DPAD_DOWN", "0xE71042BD", VizioSmartCastKey(3, 0)),
        OnnCommandDefinition(RemoteActionKey.Left, "Left", CommandCategory.NAV, "Left", "KEYCODE_DPAD_LEFT", "0xE71044BB", VizioSmartCastKey(3, 1)),
        OnnCommandDefinition(RemoteActionKey.Right, "Right", CommandCategory.NAV, "Right", "KEYCODE_DPAD_RIGHT", "0xE71046B9", VizioSmartCastKey(3, 7)),
        OnnCommandDefinition(RemoteActionKey.Select, "OK / Select", CommandCategory.NAV, "Select", "KEYCODE_DPAD_CENTER", "0xE71048B7", VizioSmartCastKey(3, 2)),
        OnnCommandDefinition(RemoteActionKey.Back, "Back", CommandCategory.NAV, "Back", "KEYCODE_BACK", "0xE7104AB5", VizioSmartCastKey(4, 0)),
        OnnCommandDefinition(RemoteActionKey.Home, "Home", CommandCategory.NAV, "Home", "KEYCODE_HOME", "0xE7104CB3", VizioSmartCastKey(4, 3)),
        OnnCommandDefinition(RemoteActionKey.Info, "Menu / Options", CommandCategory.SYSTEM, "Info", "KEYCODE_MENU", "0xE71050AF", VizioSmartCastKey(4, 8)),
        OnnCommandDefinition(RemoteActionKey.Play, "Play / Pause", CommandCategory.MEDIA, "Play", "KEYCODE_MEDIA_PLAY_PAUSE", "0xE710609F", VizioSmartCastKey(2, 3)),
        OnnCommandDefinition(RemoteActionKey.Pause, "Pause", CommandCategory.MEDIA, "Play", "KEYCODE_MEDIA_PAUSE", "0xE710629D", VizioSmartCastKey(2, 2)),
        OnnCommandDefinition(RemoteActionKey.Rev, "Rewind", CommandCategory.MEDIA, "Rev", "KEYCODE_MEDIA_REWIND", "0xE710649B", VizioSmartCastKey(2, 1)),
        OnnCommandDefinition(RemoteActionKey.Fwd, "Fast Forward", CommandCategory.MEDIA, "Fwd", "KEYCODE_MEDIA_FAST_FORWARD", "0xE7106699", VizioSmartCastKey(2, 0)),
        OnnCommandDefinition(RemoteActionKey.InstantReplay, "Prev / Replay", CommandCategory.MEDIA, "InstantReplay", "KEYCODE_MEDIA_STEP_BACKWARD", "0xE7106897", VizioSmartCastKey(8, 2)),
        OnnCommandDefinition(RemoteActionKey.InputHDMI1, "HDMI 1", CommandCategory.INPUT, "InputHDMI1", "KEYCODE_TV_INPUT_HDMI_1", "0xE710708F", VizioSmartCastKey(7, 1)),
        OnnCommandDefinition(RemoteActionKey.InputHDMI2, "HDMI 2", CommandCategory.INPUT, "InputHDMI2", "KEYCODE_TV_INPUT_HDMI_2", "0xE710728D", VizioSmartCastKey(7, 1)),
        OnnCommandDefinition(RemoteActionKey.InputHDMI3, "HDMI 3 (eARC)", CommandCategory.INPUT, "InputHDMI3", "KEYCODE_TV_INPUT_HDMI_3", "0xE710748B", VizioSmartCastKey(7, 1)),
        OnnCommandDefinition(RemoteActionKey.InputAV1, "AV In", CommandCategory.INPUT, "InputAV1", "KEYCODE_TV_INPUT_COMPOSITE_1", "0xE7107689", VizioSmartCastKey(7, 1)),
        OnnCommandDefinition(RemoteActionKey.InputTuner, "Live TV", CommandCategory.INPUT, "InputTuner", "KEYCODE_TV", "0xE7107887", VizioSmartCastKey(7, 1)),
        OnnCommandDefinition(RemoteActionKey.InputCycle, "Input", CommandCategory.INPUT, "InputHDMI1", "KEYCODE_TV_INPUT", "0xE7107A85", VizioSmartCastKey(7, 1)),
        OnnCommandDefinition(RemoteActionKey.Search, "Search", CommandCategory.SYSTEM, "Search", "KEYCODE_SEARCH", "0xE710807F", VizioSmartCastKey(4, 3)),
        OnnCommandDefinition(RemoteActionKey.Backspace, "Backspace", CommandCategory.SYSTEM, "Backspace", "KEYCODE_DEL", "0xE710827D", VizioSmartCastKey(4, 0)),
        OnnCommandDefinition(RemoteActionKey.Enter, "Enter", CommandCategory.SYSTEM, "Enter", "KEYCODE_ENTER", "0xE710847B", VizioSmartCastKey(3, 2)),
        OnnCommandDefinition(RemoteActionKey.ClosedCaptions, "CC", CommandCategory.SYSTEM, "Info", "KEYCODE_CAPTIONS", "0xE7108679", VizioSmartCastKey(4, 4)),
        OnnCommandDefinition(RemoteActionKey.Sleep, "Sleep", CommandCategory.SYSTEM, "PowerOff", "KEYCODE_SLEEP", "0xE7108877", VizioSmartCastKey(11, 0)),
        OnnCommandDefinition(RemoteActionKey.PictureMode, "Picture", CommandCategory.SYSTEM, "Info", "KEYCODE_TV_PICTURE_MODE", "0xE7108A75", VizioSmartCastKey(6, 0)),
        OnnCommandDefinition(RemoteActionKey.AudioMode, "Audio / DTS:X", CommandCategory.AUDIO, "Info", "KEYCODE_TV_AUDIO_DESCRIPTION", "0xE7108C73", VizioSmartCastKey(6, 2)),
        OnnCommandDefinition(RemoteActionKey.Num0, "0", CommandCategory.NUMPAD, "Lit_0", "KEYCODE_0", "0xE710906F", VizioSmartCastKey(0, 48)),
        OnnCommandDefinition(RemoteActionKey.Num1, "1", CommandCategory.NUMPAD, "Lit_1", "KEYCODE_1", "0xE710926D", VizioSmartCastKey(0, 49)),
        OnnCommandDefinition(RemoteActionKey.Num2, "2", CommandCategory.NUMPAD, "Lit_2", "KEYCODE_2", "0xE710946B", VizioSmartCastKey(0, 50)),
        OnnCommandDefinition(RemoteActionKey.Num3, "3", CommandCategory.NUMPAD, "Lit_3", "KEYCODE_3", "0xE7109669", VizioSmartCastKey(0, 51)),
        OnnCommandDefinition(RemoteActionKey.Num4, "4", CommandCategory.NUMPAD, "Lit_4", "KEYCODE_4", "0xE7109867", VizioSmartCastKey(0, 52)),
        OnnCommandDefinition(RemoteActionKey.Num5, "5", CommandCategory.NUMPAD, "Lit_5", "KEYCODE_5", "0xE7109A65", VizioSmartCastKey(0, 53)),
        OnnCommandDefinition(RemoteActionKey.Num6, "6", CommandCategory.NUMPAD, "Lit_6", "KEYCODE_6", "0xE7109C63", VizioSmartCastKey(0, 54)),
        OnnCommandDefinition(RemoteActionKey.Num7, "7", CommandCategory.NUMPAD, "Lit_7", "KEYCODE_7", "0xE7109E61", VizioSmartCastKey(0, 55)),
        OnnCommandDefinition(RemoteActionKey.Num8, "8", CommandCategory.NUMPAD, "Lit_8", "KEYCODE_8", "0xE710A05F", VizioSmartCastKey(0, 56)),
        OnnCommandDefinition(RemoteActionKey.Num9, "9", CommandCategory.NUMPAD, "Lit_9", "KEYCODE_9", "0xE710A25D", VizioSmartCastKey(0, 57)),
        OnnCommandDefinition(RemoteActionKey.AppWatchFree, "WatchFree+", CommandCategory.APPS, "Home", "APP_WATCHFREE", "0x20DF52AD", VizioSmartCastKey(4, 3), VizioSmartCastAppConfig(2, "22")),
        OnnCommandDefinition(RemoteActionKey.AppNetflix, "Netflix", CommandCategory.APPS, "launch/12", "APP_NETFLIX", "0xE710B04F", VizioSmartCastKey(4, 3), VizioSmartCastAppConfig(3, "1")),
        OnnCommandDefinition(RemoteActionKey.AppYouTube, "YouTube", CommandCategory.APPS, "launch/837", "APP_YOUTUBE", "0xE710B24D", VizioSmartCastKey(4, 3), VizioSmartCastAppConfig(5, "1")),
        OnnCommandDefinition(RemoteActionKey.AppPrime, "Prime Video", CommandCategory.APPS, "launch/13", "APP_PRIME", "0xE710B44B", VizioSmartCastKey(4, 3), VizioSmartCastAppConfig(2, "4")),
        OnnCommandDefinition(RemoteActionKey.AppDisney, "Disney+", CommandCategory.APPS, "launch/291097", "APP_DISNEY", "0xE710B649", VizioSmartCastKey(4, 3), VizioSmartCastAppConfig(4, "75")),
        OnnCommandDefinition(RemoteActionKey.AppHulu, "Hulu", CommandCategory.APPS, "launch/2285", "APP_HULU", "0xE710B847", VizioSmartCastKey(4, 3), VizioSmartCastAppConfig(2, "3")),
        OnnCommandDefinition(RemoteActionKey.AppMax, "Max", CommandCategory.APPS, "launch/61322", "APP_MAX", "0xE710BA45", VizioSmartCastKey(4, 3), VizioSmartCastAppConfig(2, "42")),
        OnnCommandDefinition(RemoteActionKey.AppTubi, "Tubi", CommandCategory.APPS, "launch/41468", "APP_TUBI", "0xE710BC43", VizioSmartCastKey(4, 3), VizioSmartCastAppConfig(2, "24")),
        OnnCommandDefinition(RemoteActionKey.AppRokuChannel, "Roku Channel", CommandCategory.APPS, "launch/151908", "APP_ROKU", "0xE710BE41", VizioSmartCastKey(4, 3)),
        OnnCommandDefinition(RemoteActionKey.MacroTrigger, "Macro", CommandCategory.SYSTEM, "Macro", "MACRO", "0x00000000")
    ).associateBy { it.action }

    private val vizioNecOverrides: Map<RemoteActionKey, String> = mapOf(
        RemoteActionKey.Power to "0x20DF10EF",
        RemoteActionKey.PowerOn to "0x20DF23DC",
        RemoteActionKey.PowerOff to "0x20DFA35C",
        RemoteActionKey.VolumeUp to "0x20DF40BF",
        RemoteActionKey.VolumeDown to "0x20DFC03F",
        RemoteActionKey.VolumeMute to "0x20DF906F",
        RemoteActionKey.ChannelUp to "0x20DF00FF",
        RemoteActionKey.ChannelDown to "0x20DF807F",
        RemoteActionKey.Up to "0x20DF02FD",
        RemoteActionKey.Down to "0x20DF827D",
        RemoteActionKey.Left to "0x20DFE01F",
        RemoteActionKey.Right to "0x20DF609F",
        RemoteActionKey.Select to "0x20DF22DD",
        RemoteActionKey.Back to "0x20DF14EB",
        RemoteActionKey.Home to "0x20DF3EC1",
        RemoteActionKey.Info to "0x20DFC23D",
        RemoteActionKey.Play to "0x20DF0DF2",
        RemoteActionKey.Pause to "0x20DF5DA2",
        RemoteActionKey.Rev to "0x20DFF10E",
        RemoteActionKey.Fwd to "0x20DF718E",
        RemoteActionKey.InstantReplay to "0x20DF58A7",
        RemoteActionKey.InputCycle to "0x20DFD02F",
        RemoteActionKey.InputHDMI1 to "0x20DF738C",
        RemoteActionKey.InputHDMI2 to "0x20DF33CC",
        RemoteActionKey.InputHDMI3 to "0x20DF9768",
        RemoteActionKey.InputAV1 to "0x20DF5AA5",
        RemoteActionKey.InputTuner to "0x20DF6B94",
        RemoteActionKey.ClosedCaptions to "0x20DF9C63",
        RemoteActionKey.PictureMode to "0x20DFB24D",
        RemoteActionKey.AudioMode to "0x20DF7887",
        RemoteActionKey.Sleep to "0x20DF708F",
        RemoteActionKey.AppWatchFree to "0x20DF52AD"
    )

    private fun buildCommandMap(
        customPrefix: String,
        necOverrides: Map<RemoteActionKey, String> = emptyMap()
    ): Map<RemoteActionKey, OnnBankCommandEntry> {
        return baseCommands.mapValues { (key, def) ->
            OnnBankCommandEntry(
                ecpKey = def.ecpKey,
                androidKeyCode = def.androidKeyCode,
                necHex = necOverrides[key] ?: def.necHex.replace("0xE710", customPrefix),
                vizioKey = def.vizioKey,
                vizioAppConfig = def.vizioAppConfig
            )
        }
    }

    val codeBanks: List<OnnCodeBank> = listOf(
        OnnCodeBank(
            id = "onn-vizio-os",
            name = "Onn. Powered by VIZIO (55S4V1 / W4K55M-1030)",
            series = OnnSeries.VIZIO_OS,
            protocol = TVProtocol.VIZIO_SMARTCAST,
            defaultPort = 7345,
            fourDigitCodes = listOf("1758", "0178", "1756", "0885", "0117"),
            fiveDigitCodes = listOf("11758", "10178", "11756", "10885", "10117"),
            irProtocol = "Vizio SmartCast HTTPS :7345 + NEC",
            customCode = "0x20DF / 0x04FB",
            description = "Preprogrammed Wi-Fi SmartCast (Port 7345) & Vizio IR command set for Onn. \"Powered by VIZIO\" 4K UHD TVs (Model 55S4V1 / W4K55M-1030, SmartCast SCPL 3.7, Dolby Vision, DTS:X, WatchFree+, XRT290 keymap).",
            commands = buildCommandMap("0x20DF", vizioNecOverrides)
        ),
        OnnCodeBank(
            id = "onn-roku-4k",
            name = "Onn. Roku TV 4K / QLED / Mini-LED",
            series = OnnSeries.ROKU_TV,
            protocol = TVProtocol.ROKU_ECP,
            defaultPort = 8060,
            fourDigitCodes = listOf("1756", "1780", "1890", "3564", "2397"),
            fiveDigitCodes = listOf("11756", "11780", "11890", "13564", "12397"),
            irProtocol = "Roku ECP + NEC-x16",
            customCode = "0xE710",
            description = "Primary Wi-Fi ECP & IR code bank for 43\"–86\" Onn. 4K UHD, Frameless QLED, and Mini-LED Roku TVs.",
            commands = buildCommandMap("0xE710")
        ),
        OnnCodeBank(
            id = "onn-roku-hd",
            name = "Onn. Roku TV HD / FHD Compact",
            series = OnnSeries.ROKU_TV,
            protocol = TVProtocol.ROKU_ECP,
            defaultPort = 8060,
            fourDigitCodes = listOf("1756", "1755", "3636", "1709", "3095"),
            fiveDigitCodes = listOf("11756", "11755", "13636", "11709", "13095"),
            irProtocol = "Roku ECP + NEC-x16",
            customCode = "0xEA15",
            description = "Preprogrammed Wi-Fi ECP and IR-bridge codes for 24\", 32\", 40\", and 43\" 720p/1080p Onn. Roku TVs.",
            commands = buildCommandMap("0xEA15")
        ),
        OnnCodeBank(
            id = "onn-google-tv",
            name = "Onn. Google TV & 4K Pro Streaming",
            series = OnnSeries.GOOGLE_TV,
            protocol = TVProtocol.GOOGLE_TV,
            defaultPort = 6466,
            fourDigitCodes = listOf("4398", "3851", "2106", "1864"),
            fiveDigitCodes = listOf("14398", "13851", "12106", "11864"),
            irProtocol = "Android TV Remote v2 + HID",
            customCode = "0x40BF",
            description = "Full Wi-Fi keyevent & CEC control map for Onn. Google TV sets, 4K Pro Box, 4K Plus, and FHD Streaming Sticks.",
            commands = buildCommandMap("0x40BF")
        ),
        OnnCodeBank(
            id = "onn-uhd-led",
            name = "Onn. 4K UHD & Frameless LED (Non-Roku)",
            series = OnnSeries.UHD_4K,
            protocol = TVProtocol.ONN_IR_BRIDGE,
            defaultPort = 8060,
            fourDigitCodes = listOf("0463", "1463", "1314", "2429", "3217"),
            fiveDigitCodes = listOf("10463", "11463", "11314", "12429", "13217"),
            irProtocol = "NEC Standard + Wi-Fi IR Bridge",
            customCode = "0x20DF",
            description = "Standalone Onn. 4K UHD & LED panels using MStar/Realtek chassis boards and Wi-Fi IR bridge relays.",
            commands = buildCommandMap("0x20DF")
        ),
        OnnCodeBank(
            id = "onn-classic-lcd",
            name = "Onn. Classic LED / LCD (ONA Series)",
            series = OnnSeries.CLASSIC_LED,
            protocol = TVProtocol.ONN_IR_BRIDGE,
            defaultPort = 8060,
            fourDigitCodes = listOf("0017", "0171", "0178", "1147", "0885"),
            fiveDigitCodes = listOf("10017", "10171", "10178", "11147", "10885"),
            irProtocol = "NEC Legacy 38kHz",
            customCode = "0x04FB",
            description = "Legacy ONA19 / ONA24 / 100005xxx Onn. LCD and LED televisions controlled via Wi-Fi IR blaster or HDMI-CEC.",
            commands = buildCommandMap("0x04FB")
        ),
        OnnCodeBank(
            id = "onn-audio-cec",
            name = "Onn. Roku Soundbar & Home Theater",
            series = OnnSeries.AUDIO,
            protocol = TVProtocol.ROKU_ECP,
            defaultPort = 8060,
            fourDigitCodes = listOf("3180", "3564", "1756", "2429"),
            fiveDigitCodes = listOf("33180", "13564", "11756", "12429"),
            irProtocol = "Roku Audio ECP + HDMI-ARC CEC",
            customCode = "0xC43B",
            description = "Audio volume, mute, EQ presets, and subwoofer pairing codes for Onn. Roku Smart Soundbars and 5.1 systems.",
            commands = buildCommandMap("0xC43B")
        )
    )

    val models: List<OnnTvModel> = listOf(
        OnnTvModel("55S4V1 / W4K55M-1030", "Onn. Powered by VIZIO 55\" Class 4K UHD Smart TV (Dolby Vision · DTS:X · FW 86.920)", "55\"", "2025–2026", OnnSeries.VIZIO_OS, "onn-vizio-os", "1758", "11758", true),
        OnnTvModel("43S4V1", "Onn. Powered by VIZIO 43\" Class 4K UHD Smart TV", "43\"", "2025–2026", OnnSeries.VIZIO_OS, "onn-vizio-os", "1758", "11758", true),
        OnnTvModel("50S4V1", "Onn. Powered by VIZIO 50\" Class 4K UHD Smart TV", "50\"", "2025–2026", OnnSeries.VIZIO_OS, "onn-vizio-os", "1758", "11758", true),
        OnnTvModel("65S4V1", "Onn. Powered by VIZIO 65\" Class 4K UHD Smart TV", "65\"", "2025–2026", OnnSeries.VIZIO_OS, "onn-vizio-os", "1758", "11758", true),
        OnnTvModel("75S4V1", "Onn. Powered by VIZIO 75\" Class 4K UHD Smart TV", "75\"", "2025–2026", OnnSeries.VIZIO_OS, "onn-vizio-os", "1758", "11758", true),
        OnnTvModel("100012584", "Onn. 32\" Class HD 720p Roku Smart TV", "32\"", "2020–2025", OnnSeries.ROKU_TV, "onn-roku-hd", "1756", "11756", true),
        OnnTvModel("100012585", "Onn. 43\" Class FHD 1080p Roku Smart TV", "43\"", "2020–2025", OnnSeries.ROKU_TV, "onn-roku-hd", "1756", "11756", true),
        OnnTvModel("100012586", "Onn. 50\" Class 4K UHD Roku Smart TV", "50\"", "2020–2025", OnnSeries.ROKU_TV, "onn-roku-4k", "1756", "11756", true),
        OnnTvModel("100012587", "Onn. 55\" Class 4K UHD Roku Smart TV", "55\"", "2021–2025", OnnSeries.ROKU_TV, "onn-roku-4k", "1756", "11756", true),
        OnnTvModel("100018971", "Onn. 65\" Class 4K UHD Roku Smart TV", "65\"", "2021–2025", OnnSeries.ROKU_TV, "onn-roku-4k", "1780", "11780", true),
        OnnTvModel("100021258", "Onn. 70\" Class 4K Frameless Roku TV", "70\"", "2021–2025", OnnSeries.ROKU_TV, "onn-roku-4k", "1890", "11890", true),
        OnnTvModel("100024699", "Onn. 75\" Class 4K UHD Roku Smart TV", "75\"", "2022–2026", OnnSeries.ROKU_TV, "onn-roku-4k", "3564", "13564", true),
        OnnTvModel("100044717", "Onn. 50\" Class 4K QLED Roku Smart TV", "50\"", "2023–2026", OnnSeries.ROKU_TV, "onn-roku-4k", "1756", "11756", true),
        OnnTvModel("100068691", "Onn. 58\" Class 4K UHD Roku Smart TV", "58\"", "2023–2026", OnnSeries.ROKU_TV, "onn-roku-4k", "1780", "11780", true),
        OnnTvModel("100097128", "Onn. 65\" Class 4K Mini-LED Roku TV", "65\"", "2024–2026", OnnSeries.ROKU_TV, "onn-roku-4k", "1756", "11756", true),
        OnnTvModel("100125857", "Onn. 86\" Class 4K UHD Roku Smart TV", "86\"", "2024–2026", OnnSeries.ROKU_TV, "onn-roku-4k", "3564", "13564", true),
        OnnTvModel("100005844", "Onn. 24\" Class HD 720p Roku Smart TV", "24\"", "2019–2024", OnnSeries.ROKU_TV, "onn-roku-hd", "1755", "11755", true),
        OnnTvModel("100005396", "Onn. 40\" Class FHD 1080p Roku Smart TV", "40\"", "2019–2024", OnnSeries.ROKU_TV, "onn-roku-hd", "3636", "13636", true),
        OnnTvModel("100135728", "Onn. Google TV 4K Pro Streaming Box", "Box", "2024–2026", OnnSeries.GOOGLE_TV, "onn-google-tv", "4398", "14398", true),
        OnnTvModel("100026240", "Onn. Google TV 4K Streaming Box", "Box", "2023–2026", OnnSeries.GOOGLE_TV, "onn-google-tv", "3851", "13851", true),
        OnnTvModel("100110303", "Onn. Google TV 4K Plus", "Box", "2025–2026", OnnSeries.GOOGLE_TV, "onn-google-tv", "4398", "14398", true),
        OnnTvModel("100026242", "Onn. FHD Streaming Stick Google TV", "Stick", "2023–2025", OnnSeries.GOOGLE_TV, "onn-google-tv", "2106", "12106", true),
        OnnTvModel("ONA19TM003", "Onn. 50\" 4K UHD LED TV (Non-Roku)", "50\"", "2018–2022", OnnSeries.UHD_4K, "onn-uhd-led", "0463", "10463", false),
        OnnTvModel("ONA19HO017", "Onn. 32\" Class HD LED TV", "32\"", "2018–2022", OnnSeries.CLASSIC_LED, "onn-classic-lcd", "0017", "10017", false),
        OnnTvModel("ONA24HB19E01", "Onn. 24\" Class Slim LED TV", "24\"", "2018–2021", OnnSeries.CLASSIC_LED, "onn-classic-lcd", "0178", "10178", false),
        OnnTvModel("100020780", "Onn. 36\" 2.1 Roku Smart Soundbar", "36\" Bar", "2021–2025", OnnSeries.AUDIO, "onn-audio-cec", "3180", "33180", true)
    )
}
