package com.omnicast.remote.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.omnicast.remote.model.RemoteActionKey
import com.omnicast.remote.model.RemoteViewMode
import com.omnicast.remote.ui.components.LayoutStudioPanel
import com.omnicast.remote.ui.components.PaletteModalSheet
import com.omnicast.remote.ui.components.RemoteChassisCard
import com.omnicast.remote.ui.components.TvMonitorCard
import com.omnicast.remote.ui.components.VoiceControlCard
import com.omnicast.remote.ui.theme.AmberStandby
import com.omnicast.remote.ui.theme.EmeraldLive
import com.omnicast.remote.ui.theme.MonoFontFamily
import com.omnicast.remote.ui.theme.SignalOrange
import com.omnicast.remote.viewmodel.OmniCastUiState
import com.omnicast.remote.viewmodel.OmniCastViewModel

@Composable
fun RemoteScreen(
    uiState: OmniCastUiState,
    viewModel: OmniCastViewModel,
    onNavigateToOnnCodes: () -> Unit,
    onNavigateToDevices: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showPaletteModal by remember { mutableStateOf(false) }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWideStudio = maxWidth >= 880.dp

        if (isWideStudio) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.Top
            ) {
                // Left column: TV Monitor + Voice Control
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    TvMonitorCard(
                        devices = uiState.devices,
                        activeDevice = uiState.activeDevice,
                        activeCodeBank = uiState.activeCodeBank,
                        hasIrBlaster = uiState.hasIrBlaster,
                        preferIr = uiState.preferIr,
                        hapticsEnabled = uiState.hapticsEnabled,
                        onSelectDevice = viewModel::selectDevice,
                        onSendText = viewModel::sendTextToTv,
                        onOpenOnnCodes = onNavigateToOnnCodes,
                        onOpenDevices = onNavigateToDevices,
                        onTogglePreferIr = viewModel::togglePreferIr,
                        onToggleHaptics = viewModel::toggleHaptics
                    )
                    VoiceControlCard(
                        transcript = uiState.voiceTranscript,
                        lastParsed = uiState.lastVoiceParsed,
                        voiceError = uiState.voiceError,
                        onTranscriptChange = viewModel::updateVoiceTranscript,
                        onRunPhrase = viewModel::runVoiceCommand,
                        onVoiceError = viewModel::setVoiceError
                    )
                    Spacer(Modifier.height(16.dp))
                }

                // Center column: Tactile Remote Chassis
                Column(
                    modifier = Modifier
                        .widthIn(min = 340.dp, max = 420.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    RemoteChassisCard(
                        device = uiState.activeDevice,
                        layout = uiState.activeLayout,
                        macros = uiState.macros,
                        mode = uiState.remoteMode,
                        selectedWidgetId = uiState.selectedWidgetId,
                        isTransmitting = uiState.isTransmitting,
                        isAppDark = uiState.isDark,
                        hapticsEnabled = uiState.hapticsEnabled,
                        onModeChange = viewModel::setRemoteMode,
                        onDispatchAction = { action, label, macroId ->
                            viewModel.dispatchRemoteAction(action, label, macroId)
                        },
                        onSelectWidget = viewModel::selectWidget,
                        onMoveWidget = viewModel::moveWidget,
                        onRemoveWidget = viewModel::removeWidget,
                        onOpenPaletteModal = { showPaletteModal = true }
                    )
                    Spacer(Modifier.height(16.dp))
                }

                // Right column: Layout Studio + Palette + Quick Macros + Signal History
                Column(
                    modifier = Modifier
                        .weight(1.05f)
                        .verticalScroll(rememberScrollState())
                ) {
                    LayoutStudioPanel(
                        layouts = uiState.layouts,
                        activeLayout = uiState.activeLayout,
                        activeDevice = uiState.activeDevice,
                        activeCodeBank = uiState.activeCodeBank,
                        macros = uiState.macros,
                        mode = uiState.remoteMode,
                        selectedWidgetId = uiState.selectedWidgetId,
                        logs = uiState.logs,
                        isDark = uiState.isDark,
                        onToggleTheme = viewModel::toggleTheme,
                        onSelectLayout = viewModel::selectLayoutForActiveDevice,
                        onDuplicateLayout = viewModel::duplicateActiveLayout,
                        onResetLayout = viewModel::resetActiveLayout,
                        onRenameLayout = viewModel::renameActiveLayout,
                        onUpdateAppearance = viewModel::updateLayoutAppearance,
                        onAddWidget = viewModel::addWidgetToActiveLayout,
                        onUpdateWidget = viewModel::updateWidget,
                        onTriggerMacro = viewModel::runMacroSequence,
                        onToggleEditMode = {
                            viewModel.setRemoteMode(
                                if (uiState.remoteMode == RemoteViewMode.CUSTOMIZE) {
                                    RemoteViewMode.BUTTONS
                                } else {
                                    RemoteViewMode.CUSTOMIZE
                                }
                            )
                        }
                    )
                    Spacer(Modifier.height(16.dp))
                }
            }
        } else {
            // Compact Handheld Column: Compact TV OSD strip + Remote Chassis prominent + Studio & Voice panels
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                CompactTvOsdStrip(
                    uiState = uiState,
                    onSelectDevice = viewModel::selectDevice,
                    onPowerToggle = { viewModel.dispatchRemoteAction(RemoteActionKey.Power) }
                )

                RemoteChassisCard(
                    device = uiState.activeDevice,
                    layout = uiState.activeLayout,
                    macros = uiState.macros,
                    mode = uiState.remoteMode,
                    selectedWidgetId = uiState.selectedWidgetId,
                    isTransmitting = uiState.isTransmitting,
                    isAppDark = uiState.isDark,
                    hapticsEnabled = uiState.hapticsEnabled,
                    onModeChange = viewModel::setRemoteMode,
                    onDispatchAction = { action, label, macroId ->
                        viewModel.dispatchRemoteAction(action, label, macroId)
                    },
                    onSelectWidget = viewModel::selectWidget,
                    onMoveWidget = viewModel::moveWidget,
                    onRemoveWidget = viewModel::removeWidget,
                    onOpenPaletteModal = { showPaletteModal = true }
                )

                Column(
                    modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    TvMonitorCard(
                        devices = uiState.devices,
                        activeDevice = uiState.activeDevice,
                        activeCodeBank = uiState.activeCodeBank,
                        hasIrBlaster = uiState.hasIrBlaster,
                        preferIr = uiState.preferIr,
                        hapticsEnabled = uiState.hapticsEnabled,
                        onSelectDevice = viewModel::selectDevice,
                        onSendText = viewModel::sendTextToTv,
                        onOpenOnnCodes = onNavigateToOnnCodes,
                        onOpenDevices = onNavigateToDevices,
                        onTogglePreferIr = viewModel::togglePreferIr,
                        onToggleHaptics = viewModel::toggleHaptics
                    )

                    VoiceControlCard(
                        transcript = uiState.voiceTranscript,
                        lastParsed = uiState.lastVoiceParsed,
                        voiceError = uiState.voiceError,
                        onTranscriptChange = viewModel::updateVoiceTranscript,
                        onRunPhrase = viewModel::runVoiceCommand,
                        onVoiceError = viewModel::setVoiceError
                    )

                    LayoutStudioPanel(
                        layouts = uiState.layouts,
                        activeLayout = uiState.activeLayout,
                        activeDevice = uiState.activeDevice,
                        activeCodeBank = uiState.activeCodeBank,
                        macros = uiState.macros,
                        mode = uiState.remoteMode,
                        selectedWidgetId = uiState.selectedWidgetId,
                        logs = uiState.logs,
                        isDark = uiState.isDark,
                        onToggleTheme = viewModel::toggleTheme,
                        onSelectLayout = viewModel::selectLayoutForActiveDevice,
                        onDuplicateLayout = viewModel::duplicateActiveLayout,
                        onResetLayout = viewModel::resetActiveLayout,
                        onRenameLayout = viewModel::renameActiveLayout,
                        onUpdateAppearance = viewModel::updateLayoutAppearance,
                        onAddWidget = viewModel::addWidgetToActiveLayout,
                        onUpdateWidget = viewModel::updateWidget,
                        onTriggerMacro = viewModel::runMacroSequence,
                        onToggleEditMode = {
                            viewModel.setRemoteMode(
                                if (uiState.remoteMode == RemoteViewMode.CUSTOMIZE) {
                                    RemoteViewMode.BUTTONS
                                } else {
                                    RemoteViewMode.CUSTOMIZE
                                }
                            )
                        }
                    )
                }

                Spacer(Modifier.height(12.dp))
            }
        }
    }

    if (showPaletteModal) {
        PaletteModalSheet(
            macros = uiState.macros,
            onDismiss = { showPaletteModal = false },
            onAddWidget = viewModel::addWidgetToActiveLayout
        )
    }
}

@Composable
private fun CompactTvOsdStrip(
    uiState: OmniCastUiState,
    onSelectDevice: (String) -> Unit,
    onPowerToggle: () -> Unit
) {
    val active = uiState.activeDevice
    val tvState = active.state
    Surface(
        modifier = Modifier
            .widthIn(max = 600.dp)
            .fillMaxWidth(),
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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(if (tvState.power) EmeraldLive else AmberStandby)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = active.name,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${tvState.osdNotice} · Vol ${if (tvState.muted) "Mute" else tvState.volume} · ${tvState.input}",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Surface(
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("compact_power_btn")
                        .clickable(onClick = onPowerToggle),
                    shape = CircleShape,
                    color = if (tvState.power) SignalOrange.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, if (tvState.power) SignalOrange else MaterialTheme.colorScheme.outline)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.PowerSettingsNew,
                            contentDescription = "Quick power toggle",
                            tint = if (tvState.power) SignalOrange else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            if (uiState.devices.size > 1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    uiState.devices.take(3).forEach { dev ->
                        val isActive = dev.id == active.id
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onSelectDevice(dev.id) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isActive) SignalOrange else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = dev.name,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isActive) Color.White else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
