package com.omnicast.remote.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.omnicast.remote.model.ParsedVoiceCommand
import com.omnicast.remote.ui.theme.AmberStandby
import com.omnicast.remote.ui.theme.EmeraldLive
import com.omnicast.remote.ui.theme.SignalOrange

private val SAMPLE_VOICE_COMMANDS = listOf(
    "Volume up",
    "Channel 24",
    "Switch to HDMI 1",
    "Open Netflix",
    "Mute",
    "Power off"
)

@Composable
fun VoiceControlCard(
    transcript: String,
    lastParsed: ParsedVoiceCommand?,
    voiceError: String?,
    onTranscriptChange: (String) -> Unit,
    onRunPhrase: (String) -> Unit,
    onVoiceError: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val voiceController = rememberVoiceCommandController(
        onTranscriptResult = onRunPhrase,
        onVoiceError = onVoiceError
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = null,
                            tint = SignalOrange,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Voice Remote Control",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Surface(
                        modifier = Modifier
                            .testTag("voice_mic_permission_badge")
                            .clickable(enabled = !voiceController.hasMicPermission) {
                                voiceController.requestPermissionOnly()
                            },
                        shape = RoundedCornerShape(8.dp),
                        color = if (voiceController.hasMicPermission) {
                            EmeraldLive.copy(alpha = 0.12f)
                        } else {
                            AmberStandby.copy(alpha = 0.12f)
                        },
                        border = BorderStroke(
                            1.dp,
                            if (voiceController.hasMicPermission) {
                                EmeraldLive.copy(alpha = 0.35f)
                            } else {
                                AmberStandby.copy(alpha = 0.4f)
                            }
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (voiceController.hasMicPermission) Icons.Default.CheckCircle else Icons.Default.MicOff,
                                contentDescription = null,
                                tint = if (voiceController.hasMicPermission) EmeraldLive else AmberStandby,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (voiceController.hasMicPermission) "Mic Permission Ready" else "Tap to Allow Mic",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (voiceController.hasMicPermission) EmeraldLive else AmberStandby
                            )
                        }
                    }
                }

                Spacer(Modifier.width(8.dp))

                Button(
                    onClick = voiceController.requestPermissionAndListen,
                    colors = ButtonDefaults.buttonColors(containerColor = SignalOrange),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("voice_speak_btn")
                ) {
                    Icon(Icons.Default.Mic, contentDescription = "Speak voice command", modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Speak")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = transcript,
                    onValueChange = onTranscriptChange,
                    placeholder = { Text("Say or type: \"Volume up\", \"Channel 12\"...") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("voice_transcript_input")
                )
                OutlinedButton(
                    onClick = { if (transcript.isNotBlank()) onRunPhrase(transcript) },
                    enabled = transcript.isNotBlank(),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("voice_run_btn")
                ) {
                    Text("Run")
                }
            }

            if (!voiceError.isNullOrBlank()) {
                Text(
                    text = voiceError,
                    style = MaterialTheme.typography.bodySmall,
                    color = AmberStandby
                )
            }

            if (lastParsed != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = if (lastParsed.matched) EmeraldLive.copy(alpha = 0.1f) else AmberStandby.copy(alpha = 0.1f),
                    border = BorderStroke(
                        1.dp,
                        if (lastParsed.matched) EmeraldLive.copy(alpha = 0.3f) else AmberStandby.copy(alpha = 0.3f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = lastParsed.summary,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (lastParsed.matched) EmeraldLive else AmberStandby,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (lastParsed.matched) {
                            Text(
                                text = lastParsed.actions.joinToString(" -> ") { it.name },
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldLive,
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                Text(
                    text = "Quick voice phrases",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SAMPLE_VOICE_COMMANDS.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pair.forEach { cmd ->
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 44.dp)
                                    .testTag("voice_chip_${cmd.lowercase().replace(" ", "_")}")
                                    .clickable { onRunPhrase(cmd) },
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Text(
                                    text = "\"$cmd\"",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
