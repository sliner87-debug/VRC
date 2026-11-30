package com.omnicast.remote.engine

import com.omnicast.remote.data.OnnCodeDatabase
import com.omnicast.remote.model.OnnCodeBank
import com.omnicast.remote.model.PictureMode
import com.omnicast.remote.model.RemoteActionKey
import com.omnicast.remote.model.SmartTvDevice
import com.omnicast.remote.model.SmartTvState
import com.omnicast.remote.model.TVProtocol
import com.omnicast.remote.model.VizioSmartCastAppConfig
import com.omnicast.remote.model.VizioSmartCastKey

data class ResolvedCommandPayload(
    val action: RemoteActionKey,
    val label: String,
    val ecpKey: String,
    val androidKeyCode: String,
    val necHex: String,
    val vizioKey: VizioSmartCastKey?,
    val vizioAppConfig: VizioSmartCastAppConfig?,
    val formattedCode: String
)

object TvStateEngine {

    private val pictureModes = listOf(
        PictureMode.Standard,
        PictureMode.Cinema,
        PictureMode.Vivid,
        PictureMode.Game
    )
    private val audioModes = listOf("DTS:X", "DTS Virtual:X", "Standard", "Movie")
    private val inputCycle = listOf("Vizio Home", "HDMI 1", "HDMI 2", "HDMI 3 (eARC)", "WatchFree+", "Live TV")
    private val sleepSteps = listOf(0, 15, 30, 60, 90, 120)

    fun getCodeBankForDevice(device: SmartTvDevice): OnnCodeBank {
        return OnnCodeDatabase.codeBanks.find { it.id == device.codeBankId }
            ?: OnnCodeDatabase.codeBanks.first()
    }

    fun getCodeBankById(codeBankId: String): OnnCodeBank {
        return OnnCodeDatabase.codeBanks.find { it.id == codeBankId }
            ?: OnnCodeDatabase.codeBanks.first()
    }

    fun resolveCommandPayload(
        action: RemoteActionKey,
        device: SmartTvDevice,
        overrideCodeBankId: String? = null
    ): ResolvedCommandPayload {
        val bank = if (overrideCodeBankId != null) {
            getCodeBankById(overrideCodeBankId)
        } else {
            getCodeBankForDevice(device)
        }
        val baseDef = OnnCodeDatabase.baseCommands[action]
            ?: OnnCodeDatabase.baseCommands.getValue(RemoteActionKey.Home)
        val bankCmd = bank.commands[action]

        val ecpKey = bankCmd?.ecpKey ?: baseDef.ecpKey
        val androidKeyCode = bankCmd?.androidKeyCode ?: baseDef.androidKeyCode
        val necHex = bankCmd?.necHex ?: baseDef.necHex
        val vizioKey = bankCmd?.vizioKey ?: baseDef.vizioKey
        val vizioAppConfig = bankCmd?.vizioAppConfig ?: baseDef.vizioAppConfig

        val formattedCode = when {
            device.protocol == TVProtocol.VIZIO_SMARTCAST || bank.protocol == TVProtocol.VIZIO_SMARTCAST -> {
                when {
                    vizioAppConfig != null ->
                        "SmartCast App:${vizioAppConfig.appId} (NS ${vizioAppConfig.nameSpace}) · $necHex"
                    vizioKey != null ->
                        "SmartCast CS:${vizioKey.codeset}/C:${vizioKey.code} · $necHex"
                    else ->
                        "Vizio NEC $necHex (${bank.fourDigitCodes.first()})"
                }
            }
            device.protocol == TVProtocol.ROKU_ECP -> "ECP /$ecpKey · $necHex"
            device.protocol == TVProtocol.GOOGLE_TV -> "$androidKeyCode · $necHex"
            else -> "NEC $necHex (${bank.fourDigitCodes.first()})"
        }

        return ResolvedCommandPayload(
            action = action,
            label = baseDef.label,
            ecpKey = ecpKey,
            androidKeyCode = androidKeyCode,
            necHex = necHex,
            vizioKey = vizioKey,
            vizioAppConfig = vizioAppConfig,
            formattedCode = formattedCode
        )
    }

    fun applyActionToTvState(
        prev: SmartTvState,
        action: RemoteActionKey,
        formattedCode: String,
        actionLabel: String
    ): SmartTvState {
        var next = prev.copy(
            lastCommandLabel = actionLabel,
            lastCodeSent = formattedCode
        )

        when (action) {
            RemoteActionKey.Power -> {
                val nowOn = !prev.power
                return next.copy(
                    power = nowOn,
                    osdNotice = if (nowOn) "Display Powered On" else "Standby Mode"
                )
            }
            RemoteActionKey.PowerOn -> {
                return next.copy(power = true, osdNotice = "Display Powered On")
            }
            RemoteActionKey.PowerOff -> {
                return next.copy(power = false, osdNotice = "Standby Mode")
            }
            else -> Unit
        }

        val isWakeKey = action.name.startsWith("App") ||
            action == RemoteActionKey.Home ||
            action.name.startsWith("Input")
        if (!prev.power && isWakeKey) {
            next = next.copy(power = true)
        }

        if (!next.power) {
            return next.copy(osdNotice = "TV in Standby — Press Power to Wake")
        }

        return when (action) {
            RemoteActionKey.VolumeUp -> {
                val vol = (prev.volume + 2).coerceAtMost(100)
                next.copy(muted = false, volume = vol, osdNotice = "Volume $vol")
            }
            RemoteActionKey.VolumeDown -> {
                val vol = (prev.volume - 2).coerceAtLeast(0)
                next.copy(muted = false, volume = vol, osdNotice = "Volume $vol")
            }
            RemoteActionKey.VolumeMute -> {
                val muted = !prev.muted
                next.copy(
                    muted = muted,
                    osdNotice = if (muted) "Audio Muted" else "Volume ${next.volume}"
                )
            }
            RemoteActionKey.ChannelUp -> {
                val ch = if (prev.channel >= 999) 1 else prev.channel + 1
                next.copy(
                    channel = ch,
                    input = "Live TV",
                    currentApp = "CH $ch",
                    osdNotice = "Channel $ch"
                )
            }
            RemoteActionKey.ChannelDown -> {
                val ch = if (prev.channel <= 1) 999 else prev.channel - 1
                next.copy(
                    channel = ch,
                    input = "Live TV",
                    currentApp = "CH $ch",
                    osdNotice = "Channel $ch"
                )
            }
            RemoteActionKey.Home -> next.copy(
                input = "Vizio Home",
                currentApp = "Vizio OS Home",
                osdNotice = "Home Launcher"
            )
            RemoteActionKey.Back -> next.copy(osdNotice = "Navigated Back")
            RemoteActionKey.Up,
            RemoteActionKey.Down,
            RemoteActionKey.Left,
            RemoteActionKey.Right,
            RemoteActionKey.Select -> next.copy(osdNotice = "$actionLabel · ${prev.currentApp}")
            RemoteActionKey.Play,
            RemoteActionKey.Pause -> {
                val playing = !prev.playing
                next.copy(
                    playing = playing,
                    osdNotice = if (playing) "Playback Resumed" else "Playback Paused"
                )
            }
            RemoteActionKey.Rev -> next.copy(osdNotice = "Rewinding 2x")
            RemoteActionKey.Fwd -> next.copy(osdNotice = "Fast Forward 2x")
            RemoteActionKey.InstantReplay -> next.copy(osdNotice = "Jumped Back 10s")
            RemoteActionKey.InputHDMI1 -> next.copy(
                input = "HDMI 1",
                currentApp = "HDMI 1",
                osdNotice = "Input: HDMI 1 (4K 60Hz)"
            )
            RemoteActionKey.InputHDMI2 -> next.copy(
                input = "HDMI 2",
                currentApp = "HDMI 2",
                osdNotice = "Input: HDMI 2 (4K 60Hz)"
            )
            RemoteActionKey.InputHDMI3 -> next.copy(
                input = "HDMI 3 (eARC)",
                currentApp = "HDMI 3 (eARC)",
                osdNotice = "Input: HDMI 3 (eARC)"
            )
            RemoteActionKey.InputAV1 -> next.copy(
                input = "AV In",
                currentApp = "AV In",
                osdNotice = "Input: AV Composite"
            )
            RemoteActionKey.InputTuner -> next.copy(
                input = "Live TV",
                currentApp = "CH ${prev.channel}",
                osdNotice = "Live TV · CH ${prev.channel}"
            )
            RemoteActionKey.InputCycle -> {
                val idx = inputCycle.indexOf(prev.input)
                val nextInput = inputCycle[(idx + 1) % inputCycle.size]
                next.copy(
                    input = nextInput,
                    currentApp = nextInput,
                    osdNotice = "Input: $nextInput"
                )
            }
            RemoteActionKey.ClosedCaptions -> {
                val cc = !prev.captions
                next.copy(
                    captions = cc,
                    osdNotice = if (cc) "Closed Captions: On" else "Closed Captions: Off"
                )
            }
            RemoteActionKey.PictureMode -> {
                val idx = pictureModes.indexOf(prev.pictureMode)
                val mode = pictureModes[(idx + 1) % pictureModes.size]
                next.copy(
                    pictureMode = mode,
                    osdNotice = "Picture Mode: ${mode.label} (Dolby Vision)"
                )
            }
            RemoteActionKey.AudioMode -> {
                val idx = audioModes.indexOfFirst { prev.osdNotice.contains(it) }
                val nextAudio = audioModes[(idx + 1) % audioModes.size]
                next.copy(osdNotice = "Audio Mode: $nextAudio")
            }
            RemoteActionKey.Sleep -> {
                val idx = sleepSteps.indexOf(prev.sleepMinutes)
                val mins = sleepSteps[(idx + 1) % sleepSteps.size]
                next.copy(
                    sleepMinutes = mins,
                    osdNotice = if (mins == 0) "Sleep Timer: Off" else "Sleep Timer: ${mins}m"
                )
            }
            RemoteActionKey.Search -> next.copy(osdNotice = "On-Screen Search Opened")
            else -> {
                if (action.name.startsWith("Num")) {
                    val digit = action.name.removePrefix("Num")
                    val combined = ("${prev.channel}".takeLast(2) + digit).toIntOrNull()
                        ?: digit.toIntOrNull()
                        ?: prev.channel
                    next.copy(
                        channel = combined,
                        input = "Live TV",
                        currentApp = "CH $combined",
                        osdNotice = "Tuned Channel $combined"
                    )
                } else {
                    val app = OnnCodeDatabase.smartTvApps.find { it.action == action }
                    if (app != null) {
                        next.copy(
                            currentApp = app.name,
                            input = if (app.name == "WatchFree+") "WatchFree+" else "Streaming",
                            playing = true,
                            osdNotice = "Launched ${app.name}"
                        )
                    } else {
                        next.copy(osdNotice = actionLabel)
                    }
                }
            }
        }
    }
}
