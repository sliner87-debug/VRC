package com.omnicast.remote.ui.screens

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeDown
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Speaker
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.omnicast.remote.data.ChassisThemes
import com.omnicast.remote.data.DefaultLayouts
import com.omnicast.remote.data.OnnCodeDatabase
import com.omnicast.remote.model.ButtonAccent
import com.omnicast.remote.model.RemoteActionKey
import com.omnicast.remote.model.RemoteBlockType
import com.omnicast.remote.model.RemoteWidgetItem
import com.omnicast.remote.ui.components.rememberVoiceCommandController
import com.omnicast.remote.ui.theme.AmberStandby
import com.omnicast.remote.ui.theme.CrimsonDanger
import com.omnicast.remote.ui.theme.EmeraldLive
import com.omnicast.remote.ui.theme.MonoFontFamily
import com.omnicast.remote.ui.theme.SignalOrange
import com.omnicast.remote.viewmodel.OmniCastUiState
import com.omnicast.remote.viewmodel.OmniCastViewModel

private val GRID_VOICE_SHORTCUTS = listOf(
    "Volume up",
    "Volume down",
    "Channel 24",
    "Channel up",
    "Mute",
    "Open Netflix"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GridRemoteScreen(
    uiState: OmniCastUiState,
    viewModel: OmniCastViewModel,
    modifier: Modifier = Modifier
) {
    val view = LocalView.current
    var textInput by remember { mutableStateOf("") }
    var isCustomizeMode by remember { mutableStateOf(false) }
    var showAddKeySheet by remember { mutableStateOf(false) }

    val activeDevice = uiState.activeDevice
    val accent = remember(uiState.activeLayout.chassisAccentHex) {
        ChassisThemes.resolveAccent(uiState.activeLayout.chassisAccentHex)
    }
    val selectedWidget = uiState.gridWidgets.find { it.id == uiState.selectedGridWidgetId }

    val voiceController = rememberVoiceCommandController(
        onTranscriptResult = { phrase ->
            textInput = phrase
            viewModel.runVoiceCommand(phrase)
        },
        onVoiceError = viewModel::setVoiceError
    )

    fun performHaptic() {
        if (uiState.hapticsEnabled) {
            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val columnCount = when {
            maxWidth >= 900.dp -> 8
            maxWidth >= 600.dp -> 6
            else -> 4
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(columnCount),
            modifier = Modifier
                .fillMaxSize()
                .testTag("responsive_remote_lazy_grid"),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 1. Live TV Status & Voice Trigger Header
            item(
                key = "grid_header_voice_card",
                span = { GridItemSpan(columnCount) }
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(if (activeDevice.state.power) EmeraldLive else AmberStandby)
                                    )
                                    Text(
                                        text = activeDevice.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = "${activeDevice.state.osdNotice} · Vol ${if (activeDevice.state.muted) "Mute" else activeDevice.state.volume} · Ch ${activeDevice.state.channel}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Spacer(Modifier.width(8.dp))

                            Button(
                                onClick = voiceController.requestPermissionAndListen,
                                colors = ButtonDefaults.buttonColors(containerColor = accent.color),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("grid_voice_trigger_btn")
                            ) {
                                Icon(
                                    imageVector = if (voiceController.hasMicPermission) Icons.Default.Mic else Icons.Default.MicOff,
                                    contentDescription = "Trigger voice remote command",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(if (voiceController.hasMicPermission) "Voice" else "Allow Mic")
                            }
                        }

                        // Microphone permission & quick voice phrases row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                modifier = Modifier
                                    .testTag("grid_mic_status_chip")
                                    .clickable(enabled = !voiceController.hasMicPermission) {
                                        voiceController.requestPermissionOnly()
                                    },
                                shape = RoundedCornerShape(8.dp),
                                color = if (voiceController.hasMicPermission) EmeraldLive.copy(alpha = 0.12f) else AmberStandby.copy(alpha = 0.12f),
                                border = BorderStroke(
                                    1.dp,
                                    if (voiceController.hasMicPermission) EmeraldLive.copy(alpha = 0.4f) else AmberStandby.copy(alpha = 0.4f)
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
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
                                        text = if (voiceController.hasMicPermission) "Mic Active" else "Mic Needed",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (voiceController.hasMicPermission) EmeraldLive else AmberStandby
                                    )
                                }
                            }

                            GRID_VOICE_SHORTCUTS.forEach { phrase ->
                                Surface(
                                    modifier = Modifier
                                        .clickable {
                                            performHaptic()
                                            textInput = phrase
                                            viewModel.runVoiceCommand(phrase)
                                        },
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                ) {
                                    Text(
                                        text = "\"$phrase\"",
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }

                        if (!uiState.voiceError.isNullOrBlank()) {
                            Text(
                                text = uiState.voiceError,
                                style = MaterialTheme.typography.bodySmall,
                                color = AmberStandby
                            )
                        } else if (uiState.lastVoiceParsed != null) {
                            val parsed = uiState.lastVoiceParsed
                            Text(
                                text = parsed.summary,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (parsed.matched) EmeraldLive else AmberStandby,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // 2. Text Input Field for TV Keyboard & Natural-Language Commands
            item(
                key = "grid_text_input_card",
                span = { GridItemSpan(columnCount) }
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = textInput,
                                onValueChange = { textInput = it },
                                placeholder = { Text("Type TV text or command (e.g. Channel 12, Volume up)...") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                keyboardActions = KeyboardActions(
                                    onSend = {
                                        if (textInput.isNotBlank()) {
                                            performHaptic()
                                            viewModel.sendTextToTv(textInput)
                                            textInput = ""
                                        }
                                    }
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("grid_remote_text_input")
                            )

                            Button(
                                onClick = {
                                    if (textInput.isNotBlank()) {
                                        performHaptic()
                                        viewModel.sendTextToTv(textInput)
                                        textInput = ""
                                    }
                                },
                                enabled = textInput.isNotBlank(),
                                colors = ButtonDefaults.buttonColors(containerColor = accent.color),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("grid_send_text_btn")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send text to TV", modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Type")
                            }

                            OutlinedButton(
                                onClick = {
                                    if (textInput.isNotBlank()) {
                                        performHaptic()
                                        viewModel.runVoiceCommand(textInput)
                                    }
                                },
                                enabled = textInput.isNotBlank(),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("grid_run_cmd_btn")
                            ) {
                                Text("Cmd")
                            }
                        }
                    }
                }
            }

            // 3. Customization Controls Toolbar
            item(
                key = "grid_customize_toolbar",
                span = { GridItemSpan(columnCount) }
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${uiState.gridWidgets.size} Grid Keys · $columnCount Cols",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (isCustomizeMode) {
                                OutlinedButton(
                                    onClick = { showAddKeySheet = true },
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 40.dp)
                                        .testTag("grid_add_key_btn")
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Add Key")
                                }
                                OutlinedButton(
                                    onClick = {
                                        viewModel.resetGridWidgets()
                                        isCustomizeMode = false
                                    },
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 40.dp)
                                        .testTag("grid_reset_btn")
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(15.dp))
                                }
                            }
                            Button(
                                onClick = {
                                    isCustomizeMode = !isCustomizeMode
                                    if (!isCustomizeMode) viewModel.selectGridWidget(null)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isCustomizeMode) SignalOrange else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = if (isCustomizeMode) Color.White else MaterialTheme.colorScheme.onSurface
                                ),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 40.dp)
                                    .testTag("grid_customize_btn")
                            ) {
                                Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (isCustomizeMode) "Done" else "Customize")
                            }
                        }
                    }

                    if (isCustomizeMode && selectedWidget != null) {
                        GridKeyInspectorCard(
                            widget = selectedWidget,
                            maxColumns = columnCount,
                            canMoveLeft = uiState.gridWidgets.indexOfFirst { it.id == selectedWidget.id } > 0,
                            canMoveRight = uiState.gridWidgets.indexOfFirst { it.id == selectedWidget.id } in 0 until uiState.gridWidgets.lastIndex,
                            onUpdate = { label, span, action, acc ->
                                viewModel.updateGridWidget(selectedWidget.id, label, span, action, acc)
                            },
                            onMove = { delta -> viewModel.moveGridWidget(selectedWidget.id, delta) },
                            onDelete = { viewModel.removeGridWidget(selectedWidget.id) }
                        )
                    }
                }
            }

            // 4. Standard & Customized Remote Control Buttons inside LazyVerticalGrid
            itemsIndexed(
                items = uiState.gridWidgets,
                key = { _, item -> item.id },
                span = { _, item -> GridItemSpan(item.span.coerceIn(1, columnCount)) }
            ) { _, item ->
                val isSelected = isCustomizeMode && uiState.selectedGridWidgetId == item.id
                GridRemoteKeyTile(
                    item = item,
                    accentColor = accent.color,
                    isCustomizeMode = isCustomizeMode,
                    isSelected = isSelected,
                    onClick = {
                        performHaptic()
                        if (isCustomizeMode) {
                            viewModel.selectGridWidget(item.id)
                        } else {
                            item.action?.let { act ->
                                viewModel.dispatchRemoteAction(act, item.label, item.macroId)
                            }
                        }
                    }
                )
            }

            item(span = { GridItemSpan(columnCount) }) {
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showAddKeySheet) {
        AddGridKeyBottomSheet(
            onDismiss = { showAddKeySheet = false },
            onSelectKey = { item ->
                viewModel.addGridWidget(item)
                showAddKeySheet = false
            }
        )
    }
}

@Composable
private fun GridRemoteKeyTile(
    item: RemoteWidgetItem,
    accentColor: Color,
    isCustomizeMode: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val bgColor = when (item.accent) {
        ButtonAccent.DANGER -> CrimsonDanger.copy(alpha = 0.16f)
        ButtonAccent.PRIMARY -> accentColor.copy(alpha = 0.16f)
        ButtonAccent.MUTED -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)
        ButtonAccent.STREAMING -> MaterialTheme.colorScheme.surfaceVariant
        ButtonAccent.DEFAULT -> MaterialTheme.colorScheme.surface
    }

    val borderColor = when {
        isSelected -> SignalOrange
        isCustomizeMode -> SignalOrange.copy(alpha = 0.45f)
        item.accent == ButtonAccent.DANGER -> CrimsonDanger.copy(alpha = 0.45f)
        item.accent == ButtonAccent.PRIMARY -> accentColor.copy(alpha = 0.45f)
        else -> MaterialTheme.colorScheme.outline
    }

    val fgColor = when (item.accent) {
        ButtonAccent.DANGER -> CrimsonDanger
        ButtonAccent.PRIMARY -> accentColor
        ButtonAccent.MUTED -> MaterialTheme.colorScheme.onSurfaceVariant
        else -> MaterialTheme.colorScheme.onSurface
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 64.dp)
            .minimumInteractiveComponentSize()
            .testTag("grid_key_${item.id}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            val icon = resolveGridIcon(item.iconName, item.action)
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = item.label,
                    tint = fgColor,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.height(4.dp))
            }
            Text(
                text = item.label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = fgColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!item.subLabel.isNullOrBlank()) {
                Text(
                    text = item.subLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun GridKeyInspectorCard(
    widget: RemoteWidgetItem,
    maxColumns: Int,
    canMoveLeft: Boolean,
    canMoveRight: Boolean,
    onUpdate: (String?, Int?, RemoteActionKey?, ButtonAccent?) -> Unit,
    onMove: (Int) -> Unit,
    onDelete: () -> Unit
) {
    var actionMenuOpen by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, SignalOrange.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Customize Selected Key", style = MaterialTheme.typography.titleSmall)
                Row {
                    IconButton(onClick = { onMove(-1) }, enabled = canMoveLeft) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Move key earlier")
                    }
                    IconButton(onClick = { onMove(1) }, enabled = canMoveRight) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Move key later")
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete key", tint = CrimsonDanger)
                    }
                }
            }

            OutlinedTextField(
                value = widget.label,
                onValueChange = { onUpdate(it, null, null, null) },
                label = { Text("Key Label") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("grid_inspector_label")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                (1..4.coerceAtMost(maxColumns)).forEach { spanVal ->
                    val selected = widget.span == spanVal
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 40.dp)
                            .clickable { onUpdate(null, spanVal, null, null) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) SignalOrange else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, if (selected) SignalOrange else MaterialTheme.colorScheme.outline)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "${spanVal}x",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            Box {
                val curAct = widget.action ?: RemoteActionKey.Home
                val curDef = OnnCodeDatabase.baseCommands[curAct]
                OutlinedButton(
                    onClick = { actionMenuOpen = true },
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 46.dp)
                ) {
                    Text(
                        text = "Function: ${curDef?.label ?: curAct.name}",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
                DropdownMenu(
                    expanded = actionMenuOpen,
                    onDismissRequest = { actionMenuOpen = false },
                    modifier = Modifier.heightIn(max = 300.dp)
                ) {
                    RemoteActionKey.entries.filter { it != RemoteActionKey.MacroTrigger }.forEach { key ->
                        val def = OnnCodeDatabase.baseCommands[key]
                        DropdownMenuItem(
                            text = { Text("${def?.label ?: key.name} (${def?.ecpKey ?: ""})") },
                            onClick = {
                                onUpdate(null, null, key, null)
                                actionMenuOpen = false
                            }
                        )
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(ButtonAccent.DEFAULT, ButtonAccent.PRIMARY, ButtonAccent.DANGER, ButtonAccent.MUTED).forEach { acc ->
                    val selected = widget.accent == acc
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 40.dp)
                            .clickable { onUpdate(null, null, null, acc) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = acc.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddGridKeyBottomSheet(
    onDismiss: () -> Unit,
    onSelectKey: (RemoteWidgetItem) -> Unit
) {
    val candidates = remember {
        (DefaultLayouts.defaultLazyGridKeys + DefaultLayouts.buttonPalette.filter { it.type == RemoteBlockType.BUTTON })
            .distinctBy { it.action }
    }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Add Key to Grid Remote", style = MaterialTheme.typography.titleMedium)
            LazyColumn(
                modifier = Modifier.heightIn(max = 400.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(candidates.chunked(2)) { pair ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        pair.forEach { item ->
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 52.dp)
                                    .clickable { onSelectKey(item) },
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = item.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(Icons.Default.Add, contentDescription = null, tint = SignalOrange, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

private fun resolveGridIcon(iconName: String?, action: RemoteActionKey?): ImageVector? {
    return when (iconName) {
        "Power" -> Icons.Default.PowerSettingsNew
        "Home" -> Icons.Default.Home
        "ArrowLeft" -> Icons.AutoMirrored.Filled.ArrowBack
        "ArrowUp", "ChannelUp" -> Icons.Default.KeyboardArrowUp
        "ArrowDown", "ChannelDown" -> Icons.Default.KeyboardArrowDown
        "ArrowLeftNav" -> Icons.AutoMirrored.Filled.KeyboardArrowLeft
        "ArrowRightNav" -> Icons.AutoMirrored.Filled.KeyboardArrowRight
        "VolumeX" -> Icons.AutoMirrored.Filled.VolumeOff
        "Volume2" -> Icons.AutoMirrored.Filled.VolumeUp
        "Volume1" -> Icons.AutoMirrored.Filled.VolumeDown
        "Tv", "Monitor" -> Icons.Default.Tv
        "Asterisk", "Sliders" -> Icons.Default.MoreHoriz
        "Captions" -> Icons.Default.ClosedCaption
        "Moon" -> Icons.Default.NightsStay
        "Speaker" -> Icons.Default.Speaker
        "RotateCcw" -> Icons.Default.Replay10
        "Search" -> Icons.Default.Search
        "Play" -> Icons.Default.PlayArrow
        "Rewind" -> Icons.Default.FastRewind
        "FastForward" -> Icons.Default.FastForward
        "Zap" -> Icons.Default.Bolt
        "Select" -> null
        else -> when (action) {
            RemoteActionKey.Power, RemoteActionKey.PowerOn, RemoteActionKey.PowerOff -> Icons.Default.PowerSettingsNew
            RemoteActionKey.Home -> Icons.Default.Home
            RemoteActionKey.Back -> Icons.AutoMirrored.Filled.ArrowBack
            RemoteActionKey.Up, RemoteActionKey.ChannelUp -> Icons.Default.KeyboardArrowUp
            RemoteActionKey.Down, RemoteActionKey.ChannelDown -> Icons.Default.KeyboardArrowDown
            RemoteActionKey.Left -> Icons.AutoMirrored.Filled.KeyboardArrowLeft
            RemoteActionKey.Right -> Icons.AutoMirrored.Filled.KeyboardArrowRight
            RemoteActionKey.VolumeUp -> Icons.AutoMirrored.Filled.VolumeUp
            RemoteActionKey.VolumeDown -> Icons.AutoMirrored.Filled.VolumeDown
            RemoteActionKey.VolumeMute -> Icons.AutoMirrored.Filled.VolumeOff
            else -> null
        }
    }
}
