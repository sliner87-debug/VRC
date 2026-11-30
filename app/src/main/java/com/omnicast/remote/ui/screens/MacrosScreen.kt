package com.omnicast.remote.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.omnicast.remote.data.OnnCodeDatabase
import com.omnicast.remote.model.MacroStep
import com.omnicast.remote.model.RemoteActionKey
import com.omnicast.remote.model.RemoteMacro
import com.omnicast.remote.ui.theme.EmeraldLive
import com.omnicast.remote.ui.theme.MonoFontFamily
import com.omnicast.remote.ui.theme.SignalOrange
import com.omnicast.remote.viewmodel.OmniCastUiState
import com.omnicast.remote.viewmodel.OmniCastViewModel

private val QUICK_STEP_ACTIONS = listOf(
    RemoteActionKey.PowerOn to "Power On",
    RemoteActionKey.InputHDMI1 to "HDMI 1",
    RemoteActionKey.InputHDMI2 to "HDMI 2",
    RemoteActionKey.VolumeUp to "Vol +",
    RemoteActionKey.VolumeDown to "Vol -",
    RemoteActionKey.VolumeMute to "Mute",
    RemoteActionKey.Home to "Home",
    RemoteActionKey.AppNetflix to "Netflix",
    RemoteActionKey.AppYouTube to "YouTube",
    RemoteActionKey.Play to "Play/Pause",
    RemoteActionKey.Select to "OK"
)

private val STEP_DELAYS = listOf(150L, 300L, 450L, 700L, 1200L, 2500L)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MacrosScreen(
    uiState: OmniCastUiState,
    viewModel: OmniCastViewModel,
    modifier: Modifier = Modifier
) {
    var selectedMacroId by remember { mutableStateOf(uiState.macros.firstOrNull()?.id ?: "") }
    val selectedMacro = uiState.macros.find { it.id == selectedMacroId } ?: uiState.macros.firstOrNull()
    var newName by remember { mutableStateOf("") }
    var newDesc by remember { mutableStateOf("") }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 820.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            uiState.pinnedMacroFeedback?.let { feedback ->
                Surface(
                    modifier = Modifier.widthIn(max = 960.dp).fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = EmeraldLive.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, EmeraldLive.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = EmeraldLive, modifier = Modifier.size(18.dp))
                        Text(feedback, style = MaterialTheme.typography.bodySmall, color = EmeraldLive)
                    }
                }
            }

            if (isWide) {
                Row(
                    modifier = Modifier.widthIn(max = 1040.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        SavedMacrosListCard(
                            macros = uiState.macros,
                            selectedMacroId = selectedMacro?.id,
                            runningMacroId = uiState.runningMacroId,
                            onSelect = { selectedMacroId = it.id },
                            onRun = viewModel::runMacroSequence,
                            onPin = viewModel::pinMacroToRemote,
                            onDelete = { id ->
                                viewModel.deleteMacro(id)
                                if (selectedMacroId == id) {
                                    selectedMacroId = uiState.macros.firstOrNull { it.id != id }?.id ?: ""
                                }
                            }
                        )
                        CreateMacroCard(
                            newName = newName,
                            newDesc = newDesc,
                            onNameChange = { newName = it },
                            onDescChange = { newDesc = it },
                            onCreate = {
                                val created = viewModel.createMacro(newName, newDesc)
                                if (created != null) {
                                    selectedMacroId = created.id
                                    newName = ""
                                    newDesc = ""
                                }
                            }
                        )
                    }
                    if (selectedMacro != null) {
                        MacroSequenceEditorCard(
                            macro = selectedMacro,
                            activeDeviceName = uiState.activeDevice.name,
                            isRunningThis = uiState.runningMacroId == selectedMacro.id,
                            runningStepIndex = uiState.runningStepIndex,
                            onSaveMacro = viewModel::saveMacro,
                            onPinMacro = { viewModel.pinMacroToRemote(selectedMacro) },
                            onRunMacro = { viewModel.runMacroSequence(selectedMacro) },
                            modifier = Modifier.weight(1.3f)
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    SavedMacrosListCard(
                        macros = uiState.macros,
                        selectedMacroId = selectedMacro?.id,
                        runningMacroId = uiState.runningMacroId,
                        onSelect = { selectedMacroId = it.id },
                        onRun = viewModel::runMacroSequence,
                        onPin = viewModel::pinMacroToRemote,
                        onDelete = { id ->
                            viewModel.deleteMacro(id)
                            if (selectedMacroId == id) {
                                selectedMacroId = uiState.macros.firstOrNull { it.id != id }?.id ?: ""
                            }
                        }
                    )
                    if (selectedMacro != null) {
                        MacroSequenceEditorCard(
                            macro = selectedMacro,
                            activeDeviceName = uiState.activeDevice.name,
                            isRunningThis = uiState.runningMacroId == selectedMacro.id,
                            runningStepIndex = uiState.runningStepIndex,
                            onSaveMacro = viewModel::saveMacro,
                            onPinMacro = { viewModel.pinMacroToRemote(selectedMacro) },
                            onRunMacro = { viewModel.runMacroSequence(selectedMacro) }
                        )
                    }
                    CreateMacroCard(
                        newName = newName,
                        newDesc = newDesc,
                        onNameChange = { newName = it },
                        onDescChange = { newDesc = it },
                        onCreate = {
                            val created = viewModel.createMacro(newName, newDesc)
                            if (created != null) {
                                selectedMacroId = created.id
                                newName = ""
                                newDesc = ""
                            }
                        }
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
        }
    }
}

@Composable
private fun SavedMacrosListCard(
    macros: List<RemoteMacro>,
    selectedMacroId: String?,
    runningMacroId: String?,
    onSelect: (RemoteMacro) -> Unit,
    onRun: (RemoteMacro) -> Unit,
    onPin: (RemoteMacro) -> Unit,
    onDelete: (String) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Bolt, contentDescription = null, tint = SignalOrange)
                Text("Saved Automation Sequences", style = MaterialTheme.typography.titleMedium)
            }
            macros.forEach { macro ->
                val isSelected = macro.id == selectedMacroId
                val isRunning = macro.id == runningMacroId
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("macro_item_${macro.id}")
                        .clickable { onSelect(macro) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) SignalOrange.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, if (isSelected) SignalOrange else MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(macro.name, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                text = "${macro.steps.size} steps · ${macro.steps.joinToString(" → ") { it.label }}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { onPin(macro) }, modifier = Modifier.size(40.dp)) {
                                Icon(Icons.Default.PushPin, contentDescription = "Pin to remote", modifier = Modifier.size(16.dp))
                            }
                            Button(
                                onClick = { onRun(macro) },
                                enabled = runningMacroId == null,
                                colors = ButtonDefaults.buttonColors(containerColor = if (isRunning) EmeraldLive else SignalOrange),
                                modifier = Modifier.defaultMinSize(minHeight = 40.dp).testTag("run_macro_${macro.id}")
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (isRunning) "Running" else "Run")
                            }
                            if (macros.size > 1) {
                                IconButton(onClick = { onDelete(macro.id) }, modifier = Modifier.size(40.dp)) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete macro", modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateMacroCard(
    newName: String,
    newDesc: String,
    onNameChange: (String) -> Unit,
    onDescChange: (String) -> Unit,
    onCreate: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Create New Macro", style = MaterialTheme.typography.titleSmall)
            OutlinedTextField(
                value = newName,
                onValueChange = onNameChange,
                label = { Text("Macro Name (e.g. Friday Night Xbox)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("new_macro_name_input")
            )
            OutlinedTextField(
                value = newDesc,
                onValueChange = onDescChange,
                label = { Text("Description (optional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = onCreate,
                enabled = newName.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = SignalOrange),
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 46.dp).testTag("create_macro_btn")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Create Automation Macro")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MacroSequenceEditorCard(
    macro: RemoteMacro,
    activeDeviceName: String,
    isRunningThis: Boolean,
    runningStepIndex: Int?,
    onSaveMacro: (RemoteMacro) -> Unit,
    onPinMacro: () -> Unit,
    onRunMacro: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Step Sequence Editor", style = MaterialTheme.typography.titleMedium)
                    Text("Target TV: $activeDeviceName", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onPinMacro, modifier = Modifier.defaultMinSize(minHeight = 42.dp)) {
                        Icon(Icons.Default.PushPin, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Pin")
                    }
                    Button(
                        onClick = onRunMacro,
                        enabled = !isRunningThis,
                        colors = ButtonDefaults.buttonColors(containerColor = SignalOrange),
                        modifier = Modifier.defaultMinSize(minHeight = 42.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isRunningThis) "Running..." else "Test")
                    }
                }
            }

            OutlinedTextField(
                value = macro.name,
                onValueChange = { onSaveMacro(macro.copy(name = it)) },
                label = { Text("Sequence Title") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = macro.description,
                onValueChange = { onSaveMacro(macro.copy(description = it)) },
                label = { Text("Notes / Description") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            macro.steps.forEachIndexed { idx, step ->
                val isExecuting = isRunningThis && runningStepIndex == idx
                MacroStepRow(
                    index = idx,
                    total = macro.steps.size,
                    step = step,
                    isExecuting = isExecuting,
                    onUpdateStep = { updated ->
                        onSaveMacro(macro.copy(steps = macro.steps.map { if (it.id == step.id) updated else it }))
                    },
                    onMove = { up ->
                        val target = if (up) idx - 1 else idx + 1
                        if (target in macro.steps.indices) {
                            val list = macro.steps.toMutableList()
                            val item = list.removeAt(idx)
                            list.add(target, item)
                            onSaveMacro(macro.copy(steps = list))
                        }
                    },
                    onDelete = {
                        onSaveMacro(macro.copy(steps = macro.steps.filterNot { it.id == step.id }))
                    }
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Text("Append Action Step", style = MaterialTheme.typography.labelLarge)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QUICK_STEP_ACTIONS.forEach { (actionKey, label) ->
                    Surface(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 40.dp)
                            .clickable {
                                val nextStep = MacroStep(
                                    id = "step-${System.currentTimeMillis()}-${(100..999).random()}",
                                    action = actionKey,
                                    label = label,
                                    delayMs = 350L
                                )
                                onSaveMacro(macro.copy(steps = macro.steps + nextStep))
                            },
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = SignalOrange, modifier = Modifier.size(14.dp))
                            Text(label, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MacroStepRow(
    index: Int,
    total: Int,
    step: MacroStep,
    isExecuting: Boolean,
    onUpdateStep: (MacroStep) -> Unit,
    onMove: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    var actionMenuExpanded by remember { mutableStateOf(false) }
    var delayMenuExpanded by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = if (isExecuting) EmeraldLive.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, if (isExecuting) EmeraldLive else MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "${index + 1}.",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                color = if (isExecuting) EmeraldLive else MaterialTheme.colorScheme.onSurfaceVariant
            )

            Box(modifier = Modifier.weight(1.2f)) {
                OutlinedButton(
                    onClick = { actionMenuExpanded = true },
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 42.dp)
                ) {
                    Text(step.label, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                DropdownMenu(
                    expanded = actionMenuExpanded,
                    onDismissRequest = { actionMenuExpanded = false },
                    modifier = Modifier.heightIn(max = 280.dp)
                ) {
                    RemoteActionKey.entries.filter { it != RemoteActionKey.MacroTrigger }.forEach { key ->
                        val def = OnnCodeDatabase.baseCommands[key]
                        DropdownMenuItem(
                            text = { Text(def?.label ?: key.name) },
                            onClick = {
                                onUpdateStep(step.copy(action = key, label = def?.label ?: key.name))
                                actionMenuExpanded = false
                            }
                        )
                    }
                }
            }

            Box(modifier = Modifier.weight(0.8f)) {
                OutlinedButton(
                    onClick = { delayMenuExpanded = true },
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 42.dp)
                ) {
                    Text("${step.delayMs}ms", style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily))
                }
                DropdownMenu(
                    expanded = delayMenuExpanded,
                    onDismissRequest = { delayMenuExpanded = false }
                ) {
                    STEP_DELAYS.forEach { d ->
                        DropdownMenuItem(
                            text = { Text("Wait ${d}ms") },
                            onClick = {
                                onUpdateStep(step.copy(delayMs = d))
                                delayMenuExpanded = false
                            }
                        )
                    }
                }
            }

            IconButton(onClick = { onMove(true) }, enabled = index > 0, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Default.ArrowUpward, contentDescription = "Move step up", modifier = Modifier.size(16.dp))
            }
            IconButton(onClick = { onMove(false) }, enabled = index < total - 1, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Default.ArrowDownward, contentDescription = "Move step down", modifier = Modifier.size(16.dp))
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Default.Delete, contentDescription = "Delete step", modifier = Modifier.size(16.dp))
            }
        }
    }
}
