package com.omnicast.remote.engine

import com.omnicast.remote.data.OnnCodeDatabase
import com.omnicast.remote.model.ParsedVoiceCommand
import com.omnicast.remote.model.RemoteActionKey

object VoiceCommandParser {

    private val digitWords = mapOf(
        "zero" to "0",
        "one" to "1",
        "two" to "2",
        "three" to "3",
        "four" to "4",
        "five" to "5",
        "six" to "6",
        "seven" to "7",
        "eight" to "8",
        "nine" to "9"
    )

    private fun normalizeDigits(input: String): String {
        var out = input
        for ((word, digit) in digitWords) {
            out = out.replace(Regex("\\b$word\\b"), digit)
        }
        return out
    }

    fun parse(rawTranscript: String): ParsedVoiceCommand {
        val transcript = rawTranscript.trim()
        val text = normalizeDigits(
            transcript.lowercase()
                .replace(Regex("[^\\w\\s+]"), " ")
                .replace(Regex("\\s+"), " ")
                .trim()
        )

        if (text.isEmpty()) {
            return ParsedVoiceCommand(false, transcript, "No speech detected", emptyList())
        }

        if (Regex("\\b(power off|turn off|shut off|shut down|sleep tv)\\b").containsMatchIn(text)) {
            return ParsedVoiceCommand(true, transcript, "Power Off TV", listOf(RemoteActionKey.PowerOff))
        }
        if (Regex("\\b(power on|turn on|wake up|wake tv)\\b").containsMatchIn(text)) {
            return ParsedVoiceCommand(true, transcript, "Power On TV", listOf(RemoteActionKey.PowerOn))
        }
        if (Regex("\\bpower\\b").containsMatchIn(text)) {
            return ParsedVoiceCommand(true, transcript, "Toggle Power", listOf(RemoteActionKey.Power))
        }
        if (Regex("\\b(unmute|mute|silence|quiet)\\b").containsMatchIn(text)) {
            return ParsedVoiceCommand(true, transcript, "Toggle Audio Mute", listOf(RemoteActionKey.VolumeMute))
        }

        if (Regex("\\b(volume up|turn up|louder|increase volume|raise volume|vol up)\\b").containsMatchIn(text)) {
            val count = Regex("\\b(\\d+)\\b").find(text)?.groupValues?.get(1)?.toIntOrNull()?.coerceIn(1, 5) ?: 1
            return ParsedVoiceCommand(
                matched = true,
                transcript = transcript,
                summary = if (count > 1) "Volume Up (×$count)" else "Volume Up",
                actions = List(count) { RemoteActionKey.VolumeUp }
            )
        }

        if (Regex("\\b(volume down|turn down|quieter|lower volume|decrease volume|softer|vol down)\\b").containsMatchIn(text)) {
            val count = Regex("\\b(\\d+)\\b").find(text)?.groupValues?.get(1)?.toIntOrNull()?.coerceIn(1, 5) ?: 1
            return ParsedVoiceCommand(
                matched = true,
                transcript = transcript,
                summary = if (count > 1) "Volume Down (×$count)" else "Volume Down",
                actions = List(count) { RemoteActionKey.VolumeDown }
            )
        }

        if (Regex("\\b(channel up|next channel)\\b").containsMatchIn(text)) {
            return ParsedVoiceCommand(true, transcript, "Channel Up", listOf(RemoteActionKey.ChannelUp))
        }
        if (Regex("\\b(channel down|previous channel|prev channel)\\b").containsMatchIn(text)) {
            return ParsedVoiceCommand(true, transcript, "Channel Down", listOf(RemoteActionKey.ChannelDown))
        }
        val channelMatch = Regex("\\b(?:channel|tune to|go to channel)\\s+(\\d{1,3})\\b").find(text)
        if (channelMatch != null) {
            val ch = channelMatch.groupValues[1]
            val actions = ch.mapNotNull { digit ->
                RemoteActionKey.entries.find { it.name == "Num$digit" }
            } + RemoteActionKey.Enter
            return ParsedVoiceCommand(true, transcript, "Tune to Channel $ch", actions)
        }

        if (Regex("\\bhdmi\\s*1\\b").containsMatchIn(text)) {
            return ParsedVoiceCommand(true, transcript, "Switch to HDMI 1", listOf(RemoteActionKey.InputHDMI1))
        }
        if (Regex("\\bhdmi\\s*2\\b").containsMatchIn(text)) {
            return ParsedVoiceCommand(true, transcript, "Switch to HDMI 2", listOf(RemoteActionKey.InputHDMI2))
        }
        if (Regex("\\bhdmi\\s*3\\b|\\bearc\\b").containsMatchIn(text)) {
            return ParsedVoiceCommand(true, transcript, "Switch to HDMI 3", listOf(RemoteActionKey.InputHDMI3))
        }
        if (Regex("\\b(av in|av input|composite)\\b").containsMatchIn(text)) {
            return ParsedVoiceCommand(true, transcript, "Switch to AV Input", listOf(RemoteActionKey.InputAV1))
        }
        if (Regex("\\b(live tv|antenna|tuner)\\b").containsMatchIn(text)) {
            return ParsedVoiceCommand(true, transcript, "Switch to Live TV", listOf(RemoteActionKey.InputTuner))
        }
        if (Regex("\\b(switch input|change input|next input|source)\\b").containsMatchIn(text)) {
            return ParsedVoiceCommand(true, transcript, "Cycle TV Input", listOf(RemoteActionKey.InputCycle))
        }

        for (app in OnnCodeDatabase.smartTvApps) {
            val keyword = app.name.lowercase().replace("+", " plus")
            if (text.contains(app.name.lowercase()) || text.contains(keyword)) {
                return ParsedVoiceCommand(true, transcript, "Launch ${app.name}", listOf(app.action))
            }
        }
        if (Regex("\\b(watchfree|watch free)\\b").containsMatchIn(text)) {
            return ParsedVoiceCommand(true, transcript, "Launch WatchFree+", listOf(RemoteActionKey.AppWatchFree))
        }
        if (Regex("\\bprime\\b").containsMatchIn(text)) {
            return ParsedVoiceCommand(true, transcript, "Launch Prime Video", listOf(RemoteActionKey.AppPrime))
        }
        if (Regex("\\bdisney\\b").containsMatchIn(text)) {
            return ParsedVoiceCommand(true, transcript, "Launch Disney+", listOf(RemoteActionKey.AppDisney))
        }
        if (Regex("\\broku\\b").containsMatchIn(text)) {
            return ParsedVoiceCommand(true, transcript, "Launch Roku Channel", listOf(RemoteActionKey.AppRokuChannel))
        }

        val searchMatch = Regex("\\b(?:search for|search|type)\\s+(.+)$").find(text)
        if (searchMatch != null) {
            val query = searchMatch.groupValues[1].trim()
            if (query.isNotEmpty()) {
                return ParsedVoiceCommand(
                    matched = true,
                    transcript = transcript,
                    summary = "Search \"$query\"",
                    actions = listOf(RemoteActionKey.Search),
                    textToSend = query
                )
            }
        }

        if (Regex("\\b(pause|play|resume)\\b").containsMatchIn(text)) {
            return ParsedVoiceCommand(true, transcript, "Play / Pause", listOf(RemoteActionKey.Play))
        }
        if (Regex("\\b(rewind|go back)\\b").containsMatchIn(text)) {
            return ParsedVoiceCommand(true, transcript, "Rewind", listOf(RemoteActionKey.Rev))
        }
        if (Regex("\\b(fast forward|forward|skip ahead)\\b").containsMatchIn(text)) {
            return ParsedVoiceCommand(true, transcript, "Fast Forward", listOf(RemoteActionKey.Fwd))
        }
        if (Regex("\\b(replay|10 seconds)\\b").containsMatchIn(text)) {
            return ParsedVoiceCommand(true, transcript, "Instant Replay 10s", listOf(RemoteActionKey.InstantReplay))
        }
        if (Regex("\\bhome\\b").containsMatchIn(text)) {
            return ParsedVoiceCommand(true, transcript, "Go to Home", listOf(RemoteActionKey.Home))
        }
        if (Regex("\\bback\\b").containsMatchIn(text)) {
            return ParsedVoiceCommand(true, transcript, "Navigate Back", listOf(RemoteActionKey.Back))
        }
        if (Regex("\\b(select|ok|enter|confirm)\\b").containsMatchIn(text)) {
            return ParsedVoiceCommand(true, transcript, "Select / OK", listOf(RemoteActionKey.Select))
        }
        if (Regex("\\bup\\b").containsMatchIn(text)) {
            return ParsedVoiceCommand(true, transcript, "Navigate Up", listOf(RemoteActionKey.Up))
        }
        if (Regex("\\bdown\\b").containsMatchIn(text)) {
            return ParsedVoiceCommand(true, transcript, "Navigate Down", listOf(RemoteActionKey.Down))
        }
        if (Regex("\\bleft\\b").containsMatchIn(text)) {
            return ParsedVoiceCommand(true, transcript, "Navigate Left", listOf(RemoteActionKey.Left))
        }
        if (Regex("\\bright\\b").containsMatchIn(text)) {
            return ParsedVoiceCommand(true, transcript, "Navigate Right", listOf(RemoteActionKey.Right))
        }
        if (Regex("\\b(captions|subtitles|cc)\\b").containsMatchIn(text)) {
            return ParsedVoiceCommand(true, transcript, "Toggle Closed Captions", listOf(RemoteActionKey.ClosedCaptions))
        }
        if (Regex("\\b(picture mode|cinema mode|game mode|dolby vision)\\b").containsMatchIn(text)) {
            return ParsedVoiceCommand(true, transcript, "Cycle Picture Mode", listOf(RemoteActionKey.PictureMode))
        }
        if (Regex("\\b(audio mode|sound mode|dts)\\b").containsMatchIn(text)) {
            return ParsedVoiceCommand(true, transcript, "Cycle DTS:X Audio Mode", listOf(RemoteActionKey.AudioMode))
        }

        return ParsedVoiceCommand(
            matched = false,
            transcript = transcript,
            summary = "Unrecognized command: \"$transcript\"",
            actions = emptyList()
        )
    }
}
