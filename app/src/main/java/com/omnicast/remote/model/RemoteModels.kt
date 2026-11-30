package com.omnicast.remote.model

import kotlinx.serialization.Serializable

@Serializable
enum class TVProtocol(
    val wireId: String,
    val displayName: String,
    val defaultPort: Int
) {
    VIZIO_SMARTCAST("vizio-smartcast", "Vizio SmartCast (Onn. Powered by VIZIO)", 7345),
    ROKU_ECP("roku-ecp", "Roku ECP (Onn. Roku TV)", 8060),
    GOOGLE_TV("google-tv", "Google TV / Android TV", 6466),
    ONN_IR_BRIDGE("onn-ir-bridge", "Onn. Wi-Fi IR Bridge", 8060),
    SAMSUNG_TIZEN("samsung-tizen", "Samsung Tizen WS", 8001),
    LG_WEBOS("lg-webos", "LG webOS SSAP", 3000),
    SONY_IRCC("sony-ircc", "Sony Bravia IRCC", 80)
}

@Serializable
enum class TVBrand(val label: String) {
    ONN("Onn."),
    VIZIO("Vizio"),
    SAMSUNG("Samsung"),
    LG("LG"),
    SONY("Sony"),
    TCL("TCL"),
    HISENSE("Hisense")
}

@Serializable
enum class RemoteActionKey {
    Power,
    PowerOn,
    PowerOff,
    VolumeUp,
    VolumeDown,
    VolumeMute,
    ChannelUp,
    ChannelDown,
    Up,
    Down,
    Left,
    Right,
    Select,
    Back,
    Home,
    Info,
    Play,
    Pause,
    Rev,
    Fwd,
    InstantReplay,
    InputHDMI1,
    InputHDMI2,
    InputHDMI3,
    InputAV1,
    InputTuner,
    InputCycle,
    Search,
    Backspace,
    Enter,
    ClosedCaptions,
    Sleep,
    PictureMode,
    AudioMode,
    Num0,
    Num1,
    Num2,
    Num3,
    Num4,
    Num5,
    Num6,
    Num7,
    Num8,
    Num9,
    AppNetflix,
    AppYouTube,
    AppPrime,
    AppDisney,
    AppHulu,
    AppMax,
    AppTubi,
    AppRokuChannel,
    AppWatchFree,
    MacroTrigger
}

enum class CommandCategory {
    POWER, NAV, AUDIO, MEDIA, INPUT, NUMPAD, APPS, SYSTEM
}

enum class OnnSeries(val label: String) {
    VIZIO_OS("Vizio OS"),
    ROKU_TV("Roku TV"),
    GOOGLE_TV("Google TV"),
    UHD_4K("4K UHD"),
    CLASSIC_LED("Classic LED"),
    AUDIO("Audio")
}

data class VizioSmartCastKey(
    val codeset: Int,
    val code: Int
)

data class VizioSmartCastAppConfig(
    val nameSpace: Int,
    val appId: String,
    val message: String? = null
)

data class OnnCommandDefinition(
    val action: RemoteActionKey,
    val label: String,
    val category: CommandCategory,
    val ecpKey: String,
    val androidKeyCode: String,
    val necHex: String,
    val vizioKey: VizioSmartCastKey? = null,
    val vizioAppConfig: VizioSmartCastAppConfig? = null
)

data class OnnBankCommandEntry(
    val ecpKey: String,
    val androidKeyCode: String,
    val necHex: String,
    val vizioKey: VizioSmartCastKey? = null,
    val vizioAppConfig: VizioSmartCastAppConfig? = null
)

data class OnnCodeBank(
    val id: String,
    val name: String,
    val series: OnnSeries,
    val protocol: TVProtocol,
    val defaultPort: Int,
    val fourDigitCodes: List<String>,
    val fiveDigitCodes: List<String>,
    val irProtocol: String,
    val customCode: String,
    val description: String,
    val commands: Map<RemoteActionKey, OnnBankCommandEntry>
)

data class OnnTvModel(
    val modelNumber: String,
    val name: String,
    val screenSize: String,
    val yearRange: String,
    val series: OnnSeries,
    val codeBankId: String,
    val primaryFourDigit: String,
    val primaryFiveDigit: String,
    val wifiCapable: Boolean
)

data class SmartTvApp(
    val id: String,
    val name: String,
    val action: RemoteActionKey,
    val rokuAppId: String,
    val accentColorHex: Long
)

@Serializable
enum class PictureMode(val label: String) {
    Standard("Standard"),
    Cinema("Cinema"),
    Vivid("Vivid"),
    Game("Game")
}

@Serializable
enum class DeviceStatus(val label: String) {
    CONNECTED("connected"),
    STANDBY("standby"),
    UNREACHABLE("unreachable")
}

@Serializable
data class SmartTvState(
    val power: Boolean = true,
    val volume: Int = 20,
    val muted: Boolean = false,
    val input: String = "Home",
    val channel: Int = 1,
    val currentApp: String = "Home Screen",
    val playing: Boolean = true,
    val captions: Boolean = false,
    val pictureMode: PictureMode = PictureMode.Standard,
    val sleepMinutes: Int = 0,
    val lastCommandLabel: String = "Ready",
    val lastCodeSent: String = "Ready",
    val osdNotice: String = "Connected"
)

@Serializable
data class SmartTvDevice(
    val id: String,
    val name: String,
    val brand: TVBrand,
    val model: String,
    val ip: String,
    val port: Int,
    val protocol: TVProtocol,
    val mac: String = "00:00:00:00:00:00",
    val room: String = "Living Room",
    val isVirtual: Boolean = false,
    val status: DeviceStatus = DeviceStatus.CONNECTED,
    val codeBankId: String = "onn-vizio-os",
    val layoutId: String = "layout-onn-vizio-55s4v1",
    val state: SmartTvState = SmartTvState()
)

@Serializable
enum class RemoteBlockType {
    BUTTON,
    DPAD,
    ROCKERS,
    TRANSPORT,
    NUMPAD,
    APP_ROW
}

@Serializable
enum class ButtonAccent(val label: String) {
    DEFAULT("Default"),
    PRIMARY("Primary"),
    DANGER("Danger"),
    MUTED("Muted"),
    STREAMING("Streaming")
}

@Serializable
data class RemoteWidgetItem(
    val id: String,
    val type: RemoteBlockType,
    val label: String,
    val action: RemoteActionKey? = null,
    val macroId: String? = null,
    val iconName: String? = null,
    val span: Int = 1,
    val accent: ButtonAccent = ButtonAccent.DEFAULT,
    val subLabel: String? = null,
    val apps: List<RemoteActionKey>? = null
)

@Serializable
enum class ChassisBackgroundTheme(val id: String, val label: String) {
    STUDIO("studio", "Auto Studio"),
    OBSIDIAN("obsidian", "Obsidian"),
    GRAPHITE("graphite", "Graphite"),
    MIDNIGHT("midnight", "Midnight"),
    TITANIUM("titanium", "Titanium"),
    IVORY("ivory", "Ivory")
}

@Serializable
data class RemoteLayoutProfile(
    val id: String,
    val name: String,
    val description: String,
    val columns: Int = 4,
    val isPreset: Boolean = false,
    val chassisTheme: ChassisBackgroundTheme = ChassisBackgroundTheme.STUDIO,
    val chassisAccentHex: String = "#F97316",
    val widgets: List<RemoteWidgetItem>
)

@Serializable
data class MacroStep(
    val id: String,
    val action: RemoteActionKey,
    val label: String,
    val delayMs: Long = 350L
)

@Serializable
data class RemoteMacro(
    val id: String,
    val name: String,
    val description: String,
    val steps: List<MacroStep>
)

enum class TransportKind(val label: String) {
    WIFI_LAN("wifi-lan"),
    VIRTUAL_TV("virtual-tv"),
    IR_BLASTER("ir-blaster")
}

data class CommandLogEntry(
    val id: String,
    val timestamp: String,
    val deviceName: String,
    val actionLabel: String,
    val protocol: String,
    val codePayload: String,
    val transport: TransportKind,
    val ok: Boolean
)

data class DiscoveredLanTv(
    val ip: String,
    val port: Int,
    val server: String,
    val protocol: TVProtocol
)

enum class PingSampleStatus(val label: String) {
    OPEN("open"),
    REFUSED("refused"),
    TIMEOUT("timeout"),
    UNREACHABLE("unreachable")
}

data class TcpPingSample(
    val seq: Int,
    val ok: Boolean,
    val hostReachable: Boolean,
    val portOpen: Boolean,
    val latencyMs: Double?,
    val status: PingSampleStatus
)

data class ConnectionTestResult(
    val ok: Boolean,
    val reachable: Boolean,
    val hostReachable: Boolean,
    val portOpen: Boolean,
    val ip: String,
    val port: Int,
    val attempts: Int,
    val received: Int,
    val packetLossPct: Int,
    val minMs: Double?,
    val avgMs: Double?,
    val maxMs: Double?,
    val samples: List<TcpPingSample>,
    val diagnostic: String
)

data class TvProbeResult(
    val ok: Boolean,
    val reachable: Boolean,
    val isOnn: Boolean = false,
    val modelName: String? = null,
    val friendlyName: String? = null,
    val message: String? = null
)

data class VizioPairingChallenge(
    val ok: Boolean,
    val deviceId: String = "omnicast_android_55s4v1",
    val pairingReqToken: Long = 0L,
    val challengeType: Int = 1,
    val error: String? = null
)

data class VizioPairingResult(
    val ok: Boolean,
    val authToken: String? = null,
    val error: String? = null
)

data class PendingPinSession(
    val deviceId: String,
    val vizioDeviceId: String,
    val pairingReqToken: Long,
    val challengeType: Int
)

data class ParsedVoiceCommand(
    val matched: Boolean,
    val transcript: String,
    val summary: String,
    val actions: List<RemoteActionKey>,
    val textToSend: String? = null
)

enum class RemoteViewMode(val label: String) {
    BUTTONS("Keys"),
    TOUCHPAD("Pad"),
    CUSTOMIZE("Edit")
}
