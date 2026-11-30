package com.omnicast.remote.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.omnicast.remote.data.OnnCodeDatabase
import com.omnicast.remote.model.ConnectionTestResult
import com.omnicast.remote.model.DeviceStatus
import com.omnicast.remote.model.DiscoveredLanTv
import com.omnicast.remote.model.PingSampleStatus
import com.omnicast.remote.model.RemoteLayoutProfile
import com.omnicast.remote.model.SmartTvDevice
import com.omnicast.remote.model.TVBrand
import com.omnicast.remote.model.TVProtocol
import com.omnicast.remote.ui.theme.AmberStandby
import com.omnicast.remote.ui.theme.CrimsonDanger
import com.omnicast.remote.ui.theme.EmeraldLive
import com.omnicast.remote.ui.theme.MonoFontFamily
import com.omnicast.remote.ui.theme.SignalOrange
import com.omnicast.remote.viewmodel.OmniCastUiState
import com.omnicast.remote.viewmodel.OmniCastViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DevicesScreen(
    uiState: OmniCastUiState,
    viewModel: OmniCastViewModel,
    onNavigateToRemote: () -> Unit,
    modifier: Modifier = Modifier
) {
    var name by remember { mutableStateOf("Onn. 55\" 4K TV") }
    var brand by remember { mutableStateOf(TVBrand.ONN) }
    var model by remember { mutableStateOf("55S4V1") }
    var ip by remember { mutableStateOf("192.168.1.45") }
    var portText by remember { mutableStateOf("7345") }
    var protocol by remember { mutableStateOf(TVProtocol.VIZIO_SMARTCAST) }
    var room by remember { mutableStateOf("Bedroom") }
    var codeBankId by remember { mutableStateOf("onn-vizio-os") }
    var isVirtual by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.probedFriendlyName, uiState.probedModelName) {
        uiState.probedFriendlyName?.let { name = it }
        uiState.probedModelName?.let { model = it }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(Modifier.height(4.dp))
            Surface(
                modifier = Modifier.widthIn(max = 880.dp).fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Wi-Fi Smart TV Manager", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Discover Onn. Powered by VIZIO, Roku TV, and Google TV sets on your LAN via SSDP & mDNS, test TCP reachability, and pair PIN auth.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = viewModel::scanLocalWifi,
                            enabled = !uiState.isScanning,
                            colors = ButtonDefaults.buttonColors(containerColor = SignalOrange),
                            modifier = Modifier.defaultMinSize(minHeight = 44.dp).testTag("devices_scan_btn")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (uiState.isScanning) "Scanning..." else "Scan Wi-Fi")
                        }
                    }

                    uiState.scanMessage?.let { msg ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    if (uiState.discoveredDevices.isNotEmpty()) {
                        Text("Discovered on Wi-Fi Network", style = MaterialTheme.typography.labelLarge)
                        uiState.discoveredDevices.forEach { d ->
                            DiscoveredDeviceRow(
                                discovered = d,
                                onPair = {
                                    val bankId = when (d.protocol) {
                                        TVProtocol.VIZIO_SMARTCAST -> "onn-vizio-os"
                                        TVProtocol.GOOGLE_TV -> "onn-google-tv"
                                        else -> "onn-roku-4k"
                                    }
                                    viewModel.addDevice(
                                        name = if (d.protocol == TVProtocol.VIZIO_SMARTCAST) "Onn. VIZIO SmartCast (${d.ip})" else "Discovered TV (${d.ip})",
                                        brand = TVBrand.ONN,
                                        model = d.server,
                                        ip = d.ip,
                                        port = d.port,
                                        protocol = d.protocol,
                                        room = "Discovered",
                                        isVirtual = false,
                                        codeBankId = bankId
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }

        items(uiState.devices, key = { it.id }) { dev ->
            PairedDeviceCard(
                device = dev,
                isActive = dev.id == uiState.activeDevice.id,
                canDelete = uiState.devices.size > 1,
                layouts = uiState.layouts,
                hasVizioToken = !uiState.vizioAuthTokens[dev.id].isNullOrBlank(),
                pendingPinActive = uiState.pendingPinSession?.deviceId == dev.id,
                pinStatus = uiState.pinStatusByDevice[dev.id],
                isPinBusy = uiState.pinBusyDeviceId == dev.id,
                isPingBusy = uiState.pingBusyDeviceId == dev.id,
                pingResult = uiState.pingResultByDevice[dev.id],
                onSelectControl = {
                    viewModel.selectDevice(dev.id)
                    onNavigateToRemote()
                },
                onDelete = { viewModel.removeDevice(dev.id) },
                onAssignCodeBank = { bankId -> viewModel.assignCodeBank(dev.id, bankId) },
                onAssignLayout = { layoutId -> viewModel.updateDevice(dev.id, layoutId = layoutId) },
                onUpdateIp = { newIp -> viewModel.updateDevice(dev.id, ip = newIp) },
                onToggleSandbox = { virtual ->
                    viewModel.updateDevice(
                        dev.id,
                        isVirtual = virtual,
                        status = if (virtual) DeviceStatus.CONNECTED else dev.status
                    )
                },
                onTestConnection = { viewModel.runDeviceConnectionTest(dev) },
                onStartPairing = { viewModel.startVizioPairing(dev) },
                onCompletePairing = { pin -> viewModel.completeVizioPairing(dev, pin) }
            )
        }

        // Manual Pair Smart TV by IP Address
        item {
            Surface(
                modifier = Modifier.widthIn(max = 880.dp).fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = SignalOrange)
                        Text("Pair Smart TV by IP Address", style = MaterialTheme.typography.titleMedium)
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = ip,
                            onValueChange = { ip = it },
                            label = { Text("TV IP Address") },
                            singleLine = true,
                            modifier = Modifier.weight(2f).testTag("manual_ip_input")
                        )
                        OutlinedTextField(
                            value = portText,
                            onValueChange = { portText = it.filter { c -> c.isDigit() } },
                            label = { Text("Port") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("manual_port_input")
                        )
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val port = portText.toIntOrNull() ?: protocol.defaultPort
                        OutlinedButton(
                            onClick = { viewModel.probeManualIp(ip, port, protocol) },
                            enabled = !uiState.isProbing && ip.isNotBlank(),
                            modifier = Modifier.defaultMinSize(minHeight = 44.dp).testTag("manual_probe_btn")
                        ) {
                            Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (uiState.isProbing) "Querying..." else "Query TV Info")
                        }
                        OutlinedButton(
                            onClick = { viewModel.runManualConnectionTest(ip, port) },
                            enabled = !uiState.isManualPinging && ip.isNotBlank(),
                            modifier = Modifier.defaultMinSize(minHeight = 44.dp).testTag("manual_ping_btn")
                        ) {
                            Icon(Icons.Default.NetworkCheck, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (uiState.isManualPinging) "Testing..." else "Connection Test")
                        }
                    }

                    uiState.probeStatus?.let { status ->
                        Text(status, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    uiState.manualPingResult?.let { ping ->
                        ConnectionTestBanner(ping)
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("TV Friendly Name") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = room,
                            onValueChange = { room = it },
                            label = { Text("Room") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        EnumDropdownSelector(
                            label = "Brand",
                            currentText = brand.label,
                            options = TVBrand.entries,
                            optionLabel = { it.label },
                            onSelect = { brand = it },
                            modifier = Modifier.weight(1f)
                        )
                        EnumDropdownSelector(
                            label = "Protocol",
                            currentText = protocol.displayName,
                            options = TVProtocol.entries,
                            optionLabel = { "${it.displayName} (:${it.defaultPort})" },
                            onSelect = { selectedProto ->
                                protocol = selectedProto
                                portText = selectedProto.defaultPort.toString()
                                codeBankId = when (selectedProto) {
                                    TVProtocol.VIZIO_SMARTCAST -> "onn-vizio-os"
                                    TVProtocol.GOOGLE_TV -> "onn-google-tv"
                                    TVProtocol.ONN_IR_BRIDGE -> "onn-uhd-led"
                                    else -> "onn-roku-4k"
                                }
                            },
                            modifier = Modifier.weight(1.4f)
                        )
                    }

                    EnumDropdownSelector(
                        label = "Onn. Preprogrammed Code Bank",
                        currentText = OnnCodeDatabase.codeBanks.find { it.id == codeBankId }?.name ?: codeBankId,
                        options = OnnCodeDatabase.codeBanks,
                        optionLabel = { "${it.name} (${it.fourDigitCodes.first()})" },
                        onSelect = { codeBankId = it.id },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { isVirtual = !isVirtual }
                    ) {
                        Checkbox(checked = isVirtual, onCheckedChange = { isVirtual = it })
                        Text(
                            text = "Enable Local Sandbox Mode (simulate responses when TV is offline)",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Button(
                        onClick = {
                            if (name.isNotBlank() && ip.isNotBlank()) {
                                viewModel.addDevice(
                                    name = name,
                                    brand = brand,
                                    model = model,
                                    ip = ip,
                                    port = portText.toIntOrNull() ?: protocol.defaultPort,
                                    protocol = protocol,
                                    room = room,
                                    isVirtual = isVirtual,
                                    codeBankId = codeBankId
                                )
                                onNavigateToRemote()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SignalOrange),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("save_connect_tv_btn")
                    ) {
                        Icon(Icons.Default.Wifi, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Save & Connect TV")
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun DiscoveredDeviceRow(
    discovered: DiscoveredLanTv,
    onPair: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, EmeraldLive.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("${discovered.ip}:${discovered.port}", style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily))
                Text("${discovered.protocol.displayName} · ${discovered.server}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Button(
                onClick = onPair,
                colors = ButtonDefaults.buttonColors(containerColor = SignalOrange),
                modifier = Modifier.defaultMinSize(minHeight = 40.dp)
            ) {
                Text("Pair")
            }
        }
    }
}

@Composable
private fun PairedDeviceCard(
    device: SmartTvDevice,
    isActive: Boolean,
    canDelete: Boolean,
    layouts: List<RemoteLayoutProfile>,
    hasVizioToken: Boolean,
    pendingPinActive: Boolean,
    pinStatus: String?,
    isPinBusy: Boolean,
    isPingBusy: Boolean,
    pingResult: ConnectionTestResult?,
    onSelectControl: () -> Unit,
    onDelete: () -> Unit,
    onAssignCodeBank: (String) -> Unit,
    onAssignLayout: (String) -> Unit,
    onUpdateIp: (String) -> Unit,
    onToggleSandbox: (Boolean) -> Unit,
    onTestConnection: () -> Unit,
    onStartPairing: () -> Unit,
    onCompletePairing: (String) -> Unit
) {
    var ipDraft by remember(device.id, device.ip) { mutableStateOf(device.ip) }
    var pinDraft by remember(device.id) { mutableStateOf("") }

    Surface(
        modifier = Modifier.widthIn(max = 880.dp).fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (isActive) SignalOrange.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isActive) SignalOrange else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.Tv,
                                contentDescription = null,
                                tint = if (isActive) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(device.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            text = "${device.room} · ${device.model} · ${device.ip}:${device.port}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(
                        onClick = onTestConnection,
                        enabled = !isPingBusy,
                        modifier = Modifier.defaultMinSize(minHeight = 40.dp).testTag("ping_device_${device.id}")
                    ) {
                        Icon(Icons.Default.NetworkCheck, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isPingBusy) "..." else "Test")
                    }

                    Button(
                        onClick = onSelectControl,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isActive) EmeraldLive else SignalOrange
                        ),
                        modifier = Modifier.defaultMinSize(minHeight = 40.dp)
                    ) {
                        Text(if (isActive) "Active" else "Control")
                    }

                    if (canDelete) {
                        IconButton(onClick = onDelete, modifier = Modifier.size(40.dp)) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete TV", tint = CrimsonDanger, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            if (pingResult != null) {
                ConnectionTestBanner(pingResult)
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                EnumDropdownSelector(
                    label = "Code Bank",
                    currentText = OnnCodeDatabase.codeBanks.find { it.id == device.codeBankId }?.name ?: device.codeBankId,
                    options = OnnCodeDatabase.codeBanks,
                    optionLabel = { "${it.name} (${it.fourDigitCodes.first()})" },
                    onSelect = { onAssignCodeBank(it.id) },
                    modifier = Modifier.weight(1f)
                )
                EnumDropdownSelector(
                    label = "Default Layout",
                    currentText = layouts.find { it.id == device.layoutId }?.name ?: device.layoutId,
                    options = layouts,
                    optionLabel = { it.name },
                    onSelect = { onAssignLayout(it.id) },
                    modifier = Modifier.weight(1f)
                )
            }

            if (device.protocol == TVProtocol.VIZIO_SMARTCAST) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.Pin, contentDescription = null, tint = SignalOrange, modifier = Modifier.size(16.dp))
                                Text("SmartCast LAN & PIN Pairing", style = MaterialTheme.typography.labelLarge)
                            }
                            Text(
                                text = when {
                                    hasVizioToken && !device.isVirtual -> "PIN Paired (Live)"
                                    device.isVirtual -> "Sandbox Mode"
                                    else -> "Needs PIN Pair"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (hasVizioToken && !device.isVirtual) EmeraldLive else AmberStandby
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = ipDraft,
                                onValueChange = {
                                    ipDraft = it
                                    onUpdateIp(it)
                                },
                                label = { Text("SmartCast IP") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedButton(
                                onClick = { onToggleSandbox(!device.isVirtual) },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                            ) {
                                Text(if (device.isVirtual) "Use Real Wi-Fi" else "Use Sandbox")
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = onStartPairing,
                                enabled = !isPinBusy,
                                colors = ButtonDefaults.buttonColors(containerColor = SignalOrange),
                                modifier = Modifier.defaultMinSize(minHeight = 44.dp).testTag("start_pin_${device.id}")
                            ) {
                                Text(if (isPinBusy) "Requesting..." else "1. Request TV PIN")
                            }

                            if (pendingPinActive) {
                                OutlinedTextField(
                                    value = pinDraft,
                                    onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) pinDraft = it },
                                    placeholder = { Text("4-digit PIN") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = { onCompletePairing(pinDraft) },
                                    enabled = pinDraft.length == 4 && !isPinBusy,
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldLive),
                                    modifier = Modifier.defaultMinSize(minHeight = 44.dp)
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("2. Pair")
                                }
                            }
                        }

                        pinStatus?.let { status ->
                            Text(status, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ConnectionTestBanner(result: ConnectionTestResult) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = if (result.ok) EmeraldLive.copy(alpha = 0.08f) else AmberStandby.copy(alpha = 0.09f),
        border = BorderStroke(1.dp, if (result.ok) EmeraldLive.copy(alpha = 0.4f) else AmberStandby.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (result.ok) "Reachable (${result.avgMs ?: "-"} ms avg)" else "Unreachable / Closed (${result.packetLossPct}% loss)",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (result.ok) EmeraldLive else AmberStandby
                )
                Text(
                    text = result.samples.joinToString(" · ") { s ->
                        val lat = s.latencyMs?.let { "${it.toInt()}ms" } ?: "-"
                        when (s.status) {
                            PingSampleStatus.OPEN -> "#${s.seq} OK $lat"
                            PingSampleStatus.REFUSED -> "#${s.seq} Refused"
                            PingSampleStatus.TIMEOUT -> "#${s.seq} Timeout"
                            PingSampleStatus.UNREACHABLE -> "#${s.seq} Unreachable"
                        }
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(result.diagnostic, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun <T> EnumDropdownSelector(
    label: String,
    currentText: String,
    options: List<T>,
    optionLabel: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
        ) {
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.Start) {
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(currentText, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(optionLabel(option), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}
