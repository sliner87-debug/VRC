package com.omnicast.remote.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.omnicast.remote.data.ChassisThemes
import com.omnicast.remote.data.DefaultLayouts
import com.omnicast.remote.data.OnnCodeDatabase
import com.omnicast.remote.model.ButtonAccent
import com.omnicast.remote.model.ChassisBackgroundTheme
import com.omnicast.remote.model.CommandLogEntry
import com.omnicast.remote.model.OnnCodeBank
import com.omnicast.remote.model.RemoteActionKey
import com.omnicast.remote.model.RemoteBlockType
import com.omnicast.remote.model.RemoteLayoutProfile
import com.omnicast.remote.model.RemoteMacro
import com.omnicast.remote.model.RemoteViewMode
import com.omnicast.remote.model.RemoteWidgetItem
import com.omnicast.remote.model.SmartTvDevice
import com.omnicast.remote.model.TransportKind
import com.omnicast.remote.ui.theme.AmberStandby
import com.omnicast.remote.ui.theme.EmeraldLive
import com.omnicast.remote.ui.theme.SignalOrange

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LayoutStudioPanel(
    layouts: List<RemoteLayoutProfile>,
    activeLayout: RemoteLayoutProfile,
    activeDevice: SmartTvDevice,
    activeCodeBank: OnnCodeBank,
    macros: List<RemoteMacro>,
    mode: RemoteViewMode,
    selectedWidgetId: String?,
    logs: List<CommandLogEntry>,
    isDark: Boolean,
    onToggleTheme: () -> Unit,
    onSelectLayout: (String) -> Unit,
    onDuplicateLayout: () -> Unit,
    onResetLayout: () -> Unit,
    onRenameLayout: (String) -> Unit,
    onUpdateAppearance: (ChassisBackgroundTheme?, String?) -> Unit,
    onAddWidget: (RemoteWidgetItem) -> Unit,
    onUpdateWidget: (String, String?, Int?, RemoteActionKey?, ButtonAccent?) -> Unit,
    onTriggerMacro: (RemoteMacro) -> Unit,
    onToggleEditMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    var editingName by remember { mutableStateOf(false) }
    var draftName by remember(activeLayout.id) { mutableStateOf(activeLayout.name) }
    var showCustomHexDialog by remember { mutableStateOf(false) }
    var customHexInput by remember(activeLayout.chassisAccentHex) { mutableStateOf(activeLayout.chassisAccentHex) }
    var paletteFilter by remember { mutableStateOf("all") }

    val selectedWidget = activeLayout.widgets.find { it.id == selectedWidgetId }
    val resolvedAccent = remember(activeLayout.chassisAccentHex) {
        ChassisThemes.resolveAccent(activeLayout.chassisAccentHex)
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Button Layout Studio Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Tune, contentDescription = null, tint = SignalOrange, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Button Layout Studio",
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onToggleTheme,
                            modifier = Modifier.size(40.dp).testTag("studio_theme_toggle")
                        ) {
                            Icon(
                                imageVector = if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = if (isDark) "Switch to light theme" else "Switch to dark theme",
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Button(
                            onClick = onToggleEditMode,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (mode == RemoteViewMode.CUSTOMIZE) SignalOrange else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (mode == RemoteViewMode.CUSTOMIZE) Color.White else MaterialTheme.colorScheme.onSurface
                            ),
                            modifier = Modifier.defaultMinSize(minHeight = 40.dp).testTag("studio_customize_btn")
                        ) {
                            Text(if (mode == RemoteViewMode.CUSTOMIZE) "Done Editing" else "Customize")
                        }
                    }
                }

                // Layout Profile Chips
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    layouts.forEach { prof ->
                        val active = prof.id == activeLayout.id
                        Surface(
                            modifier = Modifier
                                .testTag("layout_profile_${prof.id}")
                                .clickable {
                                    onSelectLayout(prof.id)
                                    draftName = prof.name
                                    editingName = false
                                },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = prof.name,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                if (editingName) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = draftName,
                            onValueChange = { draftName = it },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                if (draftName.isNotBlank()) onRenameLayout(draftName)
                                editingName = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SignalOrange)
                        ) {
                            Text("Save")
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Rename \"${activeLayout.name}\"",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    draftName = activeLayout.name
                                    editingName = true
                                }
                                .padding(vertical = 4.dp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.clickable { onDuplicateLayout() }.padding(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurface)
                                Spacer(Modifier.width(4.dp))
                                Text("Clone", style = MaterialTheme.typography.labelMedium)
                            }
                            Row(
                                modifier = Modifier.clickable { onResetLayout() }.padding(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurface)
                                Spacer(Modifier.width(4.dp))
                                Text("Reset", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }

        // Chassis Color Palette & Background Finish
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Palette, contentDescription = null, tint = SignalOrange, modifier = Modifier.size(18.dp))
                        Text("Chassis Palette", style = MaterialTheme.typography.titleSmall)
                    }
                    if (activeLayout.chassisTheme != ChassisBackgroundTheme.STUDIO || !resolvedAccent.hex.equals("#F97316", ignoreCase = true)) {
                        Text(
                            text = "Reset Colors",
                            style = MaterialTheme.typography.labelMedium,
                            color = SignalOrange,
                            modifier = Modifier.clickable {
                                onUpdateAppearance(ChassisBackgroundTheme.STUDIO, "#F97316")
                            }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Accent Color", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(resolvedAccent.hex, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ChassisThemes.accentPresets.forEach { preset ->
                        val selected = resolvedAccent.hex.equals(preset.hex, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(preset.color)
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.onSurface else Color.White.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .testTag("accent_swatch_${preset.id}")
                                .clickable { onUpdateAppearance(null, preset.hex) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(Icons.Default.Check, contentDescription = preset.label, tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(10.dp))
                            .clickable {
                                customHexInput = resolvedAccent.hex
                                showCustomHexDialog = true
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Custom accent hex", modifier = Modifier.size(16.dp))
                    }
                }

                Text("Chassis Finish", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                val themeChunks = ChassisBackgroundTheme.entries.chunked(3)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    themeChunks.forEach { rowThemes ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowThemes.forEach { themeOption ->
                                val previewColors = ChassisThemes.resolveThemeColors(themeOption, isDark)
                                val selected = activeLayout.chassisTheme == themeOption
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 42.dp)
                                        .testTag("chassis_theme_${themeOption.id}")
                                        .clickable { onUpdateAppearance(themeOption, null) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) SignalOrange.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(1.dp, if (selected) SignalOrange else MaterialTheme.colorScheme.outline)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(14.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    Brush.linearGradient(
                                                        listOf(previewColors.swatchPrimary, previewColors.swatchSecondary)
                                                    )
                                                )
                                                .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                                        )
                                        Text(
                                            text = themeOption.label,
                                            style = MaterialTheme.typography.bodySmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Selected Block Inspector (when customizing)
        if (mode == RemoteViewMode.CUSTOMIZE && selectedWidget != null) {
            SelectedWidgetInspectorCard(
                widget = selectedWidget,
                onUpdateWidget = onUpdateWidget
            )
        }

        if (mode == RemoteViewMode.CUSTOMIZE) {
            AddControlsPaletteCard(
                paletteFilter = paletteFilter,
                macros = macros,
                onFilterChange = { paletteFilter = it },
                onAddWidget = onAddWidget
            )
        } else {
            // Quick Scenes & Macros
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Quick Scenes & Macros", style = MaterialTheme.typography.titleSmall)
                    macros.forEach { macro ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("quick_macro_${macro.id}")
                                .clickable { onTriggerMacro(macro) },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(macro.name, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        text = macro.steps.joinToString(" → ") { it.label },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text("Run", style = MaterialTheme.typography.labelLarge, color = SignalOrange)
                            }
                        }
                    }
                }
            }

            // Signal History Log
            Surface(
                modifier = Modifier.fillMaxWidth(),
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
                        Text("Signal History", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "${activeDevice.protocol.wireId} · ${activeCodeBank.fourDigitCodes.first()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (logs.isEmpty()) {
                        Text(
                            text = "Press any remote key to transmit a Wi-Fi or Onn IR-bridge command.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            logs.take(8).forEach { entry ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(entry.actionLabel, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(entry.codePayload, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    Column(horizontalAlignment = Alignment.End, modifier = Modifier.padding(start = 8.dp)) {
                                        Text(entry.timestamp, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        val statusLabel = when {
                                            entry.transport == TransportKind.IR_BLASTER -> if (entry.ok) "IR Sent" else "IR Fail"
                                            entry.transport == TransportKind.WIFI_LAN -> if (entry.ok) "Wi-Fi OK" else "Local Timeout"
                                            else -> "Synced"
                                        }
                                        Text(
                                            text = statusLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (entry.ok) EmeraldLive else AmberStandby
                                        )
                                    }
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCustomHexDialog) {
        AlertDialog(
            onDismissRequest = { showCustomHexDialog = false },
            title = { Text("Custom Accent Hex Color") },
            text = {
                OutlinedTextField(
                    value = customHexInput,
                    onValueChange = { customHexInput = it },
                    label = { Text("Hex (e.g. #F97316)") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onUpdateAppearance(null, customHexInput)
                    showCustomHexDialog = false
                }) {
                    Text("Apply")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomHexDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun SelectedWidgetInspectorCard(
    widget: RemoteWidgetItem,
    onUpdateWidget: (String, String?, Int?, RemoteActionKey?, ButtonAccent?) -> Unit
) {
    var actionDropdownExpanded by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, SignalOrange.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Edit Selected Block", style = MaterialTheme.typography.titleSmall)

            OutlinedTextField(
                value = widget.label,
                onValueChange = { onUpdateWidget(widget.id, it, null, null, null) },
                label = { Text("Button Label") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text("Column Width (4-col grid)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                (1..4).forEach { spanVal ->
                    val selected = widget.span == spanVal
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 40.dp)
                            .clickable { onUpdateWidget(widget.id, null, spanVal, null, null) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) SignalOrange else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, if (selected) SignalOrange else MaterialTheme.colorScheme.outline)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                "${spanVal}x",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            if (widget.type == RemoteBlockType.BUTTON) {
                Text("Mapped TV Command", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Box {
                    val currentAct = widget.action ?: RemoteActionKey.Home
                    val currentDef = OnnCodeDatabase.baseCommands[currentAct]
                    OutlinedButton(
                        onClick = { actionDropdownExpanded = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "${currentDef?.label ?: currentAct.name} (${currentDef?.ecpKey ?: ""})",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    DropdownMenu(
                        expanded = actionDropdownExpanded,
                        onDismissRequest = { actionDropdownExpanded = false },
                        modifier = Modifier.heightIn(max = 300.dp)
                    ) {
                        RemoteActionKey.entries.forEach { key ->
                            val def = OnnCodeDatabase.baseCommands[key]
                            DropdownMenuItem(
                                text = { Text("${def?.label ?: key.name} (${def?.ecpKey ?: ""})") },
                                onClick = {
                                    onUpdateWidget(widget.id, null, null, key, null)
                                    actionDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                Text("Keycap Finish", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(ButtonAccent.DEFAULT, ButtonAccent.PRIMARY, ButtonAccent.DANGER, ButtonAccent.MUTED).forEach { acc ->
                        val selected = widget.accent == acc
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 40.dp)
                                .clickable { onUpdateWidget(widget.id, null, null, null, acc) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = acc.label,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (selected) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AddControlsPaletteCard(
    paletteFilter: String,
    macros: List<RemoteMacro>,
    onFilterChange: (String) -> Unit,
    onAddWidget: (RemoteWidgetItem) -> Unit
) {
    val filtered = remember(paletteFilter) {
        DefaultLayouts.buttonPalette.filter {
            when (paletteFilter) {
                "clusters" -> it.type != RemoteBlockType.BUTTON
                "keys" -> it.type == RemoteBlockType.BUTTON
                else -> true
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Add Controls", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("all" to "All", "clusters" to "Clusters", "keys" to "Keys").forEach { (id, lbl) ->
                        val active = paletteFilter == id
                        Surface(
                            modifier = Modifier.clickable { onFilterChange(id) },
                            shape = RoundedCornerShape(8.dp),
                            color = if (active) SignalOrange else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = lbl,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                filtered.chunked(2).forEach { pair ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        pair.forEach { item ->
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clickable { onAddWidget(item) },
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.label, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(
                                            text = item.subLabel ?: "${item.span} col",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Icon(Icons.Default.Add, contentDescription = null, tint = SignalOrange, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }

                macros.chunked(2).forEach { pair ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        pair.forEach { macro ->
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clickable {
                                        onAddWidget(
                                            RemoteWidgetItem(
                                                id = "",
                                                type = RemoteBlockType.BUTTON,
                                                label = macro.name,
                                                action = RemoteActionKey.MacroTrigger,
                                                macroId = macro.id,
                                                iconName = "Zap",
                                                span = 2,
                                                accent = ButtonAccent.PRIMARY,
                                                subLabel = "${macro.steps.size} steps"
                                            )
                                        )
                                    },
                                shape = RoundedCornerShape(12.dp),
                                color = SignalOrange.copy(alpha = 0.08f),
                                border = BorderStroke(1.dp, SignalOrange.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(macro.name, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(
                                            text = "Macro · ${macro.steps.size} steps",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = SignalOrange,
                                            maxLines = 1
                                        )
                                    }
                                    Icon(Icons.Default.Add, contentDescription = null, tint = SignalOrange, modifier = Modifier.size(16.dp))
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaletteModalSheet(
    macros: List<RemoteMacro>,
    onDismiss: () -> Unit,
    onAddWidget: (RemoteWidgetItem) -> Unit
) {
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
            Text("Add Control to Remote Layout", style = MaterialTheme.typography.titleMedium)
            LazyColumn(
                modifier = Modifier.heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(DefaultLayouts.buttonPalette.chunked(2)) { pair ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        pair.forEach { item ->
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 52.dp)
                                    .clickable {
                                        onAddWidget(item)
                                        onDismiss()
                                    },
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.label, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(
                                            item.subLabel ?: "${item.span} col",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                    Icon(Icons.Default.Add, contentDescription = null, tint = SignalOrange)
                                }
                            }
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }

                items(macros.chunked(2)) { pair ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        pair.forEach { macro ->
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 52.dp)
                                    .clickable {
                                        onAddWidget(
                                            RemoteWidgetItem(
                                                id = "",
                                                type = RemoteBlockType.BUTTON,
                                                label = macro.name,
                                                action = RemoteActionKey.MacroTrigger,
                                                macroId = macro.id,
                                                iconName = "Zap",
                                                span = 2,
                                                accent = ButtonAccent.PRIMARY,
                                                subLabel = "Macro · ${macro.steps.size} steps"
                                            )
                                        )
                                        onDismiss()
                                    },
                                shape = RoundedCornerShape(12.dp),
                                color = SignalOrange.copy(alpha = 0.08f),
                                border = BorderStroke(1.dp, SignalOrange.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(macro.name, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("Macro · ${macro.steps.size} steps", style = MaterialTheme.typography.bodySmall, color = SignalOrange)
                                    }
                                    Icon(Icons.Default.Add, contentDescription = null, tint = SignalOrange)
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
