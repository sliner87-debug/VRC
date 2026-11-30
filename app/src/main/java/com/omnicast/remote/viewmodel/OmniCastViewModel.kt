package com.omnicast.remote.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.omnicast.remote.data.DefaultLayouts
import com.omnicast.remote.data.OmniCastRepository
import com.omnicast.remote.data.OnnCodeDatabase
import com.omnicast.remote.engine.TvStateEngine
import com.omnicast.remote.engine.VizioIrBlaster
import com.omnicast.remote.engine.VoiceCommandParser
import com.omnicast.remote.engine.WifiTvController
import com.omnicast.remote.model.ButtonAccent
import com.omnicast.remote.model.ChassisBackgroundTheme
import com.omnicast.remote.model.CommandLogEntry
import com.omnicast.remote.model.ConnectionTestResult
import com.omnicast.remote.model.DeviceStatus
import com.omnicast.remote.model.DiscoveredLanTv
import com.omnicast.remote.model.MacroStep
import com.omnicast.remote.model.OnnCodeBank
import com.omnicast.remote.model.ParsedVoiceCommand
import com.omnicast.remote.model.PendingPinSession
import com.omnicast.remote.model.RemoteActionKey
import com.omnicast.remote.model.RemoteLayoutProfile
import com.omnicast.remote.model.RemoteMacro
import com.omnicast.remote.model.RemoteViewMode
import com.omnicast.remote.model.RemoteWidgetItem
import com.omnicast.remote.model.SmartTvDevice
import com.omnicast.remote.model.SmartTvState
import com.omnicast.remote.model.TVBrand
import com.omnicast.remote.model.TVProtocol
import com.omnicast.remote.model.TransportKind
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class OmniCastUiState(
    val devices: List<SmartTvDevice> = DefaultLayouts.defaultDevices,
    val activeDeviceId: String = DefaultLayouts.defaultDevices.first().id,
    val layouts: List<RemoteLayoutProfile> = DefaultLayouts.presetLayouts,
    val macros: List<RemoteMacro> = DefaultLayouts.defaultMacros,
    val logs: List<CommandLogEntry> = emptyList(),
    val isDark: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val hasIrBlaster: Boolean = false,
    val preferIr: Boolean = false,
    val remoteMode: RemoteViewMode = RemoteViewMode.BUTTONS,
    val selectedWidgetId: String? = null,
    val gridWidgets: List<RemoteWidgetItem> = DefaultLayouts.defaultLazyGridKeys,
    val selectedGridWidgetId: String? = null,
    val isTransmitting: Boolean = false,
    val isScanning: Boolean = false,
    val discoveredDevices: List<DiscoveredLanTv> = emptyList(),
    val scanMessage: String? = null,
    val runningMacroId: String? = null,
    val runningStepIndex: Int? = null,
    val vizioAuthTokens: Map<String, String> = emptyMap(),
    val pendingPinSession: PendingPinSession? = null,
    val pinStatusByDevice: Map<String, String> = emptyMap(),
    val pinBusyDeviceId: String? = null,
    val pingBusyDeviceId: String? = null,
    val pingResultByDevice: Map<String, ConnectionTestResult> = emptyMap(),
    val isManualPinging: Boolean = false,
    val manualPingResult: ConnectionTestResult? = null,
    val isProbing: Boolean = false,
    val probeStatus: String? = null,
    val probedFriendlyName: String? = null,
    val probedModelName: String? = null,
    val voiceTranscript: String = "",
    val lastVoiceParsed: ParsedVoiceCommand? = null,
    val voiceError: String? = null,
    val pinnedMacroFeedback: String? = null
) {
    val activeDevice: SmartTvDevice
        get() = devices.find { it.id == activeDeviceId } ?: devices.first()

    val activeLayout: RemoteLayoutProfile
        get() = layouts.find { it.id == activeDevice.layoutId } ?: layouts.first()

    val activeCodeBank: OnnCodeBank
        get() = TvStateEngine.getCodeBankForDevice(activeDevice)
}

class OmniCastViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = OmniCastRepository(application)
    private val timeFormatter = SimpleDateFormat("HH:mm:ss", Locale.US)

    private val _uiState = MutableStateFlow(loadInitialState())
    val uiState: StateFlow<OmniCastUiState> = _uiState.asStateFlow()

    private fun loadInitialState(): OmniCastUiState {
        val devices = repo.loadDevices()
        val activeId = repo.loadActiveDeviceId(devices.first().id)
        val resolvedActiveId = if (devices.any { it.id == activeId }) activeId else devices.first().id
        return OmniCastUiState(
            devices = devices,
            activeDeviceId = resolvedActiveId,
            layouts = repo.loadLayouts(),
            macros = repo.loadMacros(),
            gridWidgets = repo.loadGridWidgets(),
            isDark = repo.loadIsDark(),
            hapticsEnabled = repo.loadHapticsEnabled(),
            hasIrBlaster = VizioIrBlaster.hasIrEmitter(getApplication()),
            vizioAuthTokens = repo.loadVizioTokens()
        )
    }

    private fun pulseEmitter() {
        _uiState.update { it.copy(isTransmitting = true) }
        viewModelScope.launch {
            delay(180L)
            _uiState.update { it.copy(isTransmitting = false) }
        }
    }

    fun toggleTheme() {
        val next = !_uiState.value.isDark
        repo.saveIsDark(next)
        _uiState.update { it.copy(isDark = next) }
    }

    fun toggleHaptics() {
        val next = !_uiState.value.hapticsEnabled
        repo.saveHapticsEnabled(next)
        _uiState.update { it.copy(hapticsEnabled = next) }
    }

    fun togglePreferIr() {
        _uiState.update { it.copy(preferIr = !it.preferIr) }
    }

    fun setRemoteMode(mode: RemoteViewMode) {
        _uiState.update {
            it.copy(
                remoteMode = mode,
                selectedWidgetId = if (mode == RemoteViewMode.CUSTOMIZE) it.selectedWidgetId else null
            )
        }
    }

    fun selectWidget(widgetId: String?) {
        _uiState.update { it.copy(selectedWidgetId = widgetId) }
    }

    fun selectDevice(deviceId: String) {
        repo.saveActiveDeviceId(deviceId)
        _uiState.update { it.copy(activeDeviceId = deviceId, selectedWidgetId = null) }
    }

    fun dispatchRemoteAction(
        action: RemoteActionKey,
        customLabel: String? = null,
        macroId: String? = null,
        overrideCodeBankId: String? = null
    ) {
        if (action == RemoteActionKey.MacroTrigger && macroId != null) {
            val macro = _uiState.value.macros.find { it.id == macroId }
            if (macro != null) {
                runMacroSequence(macro)
            }
            return
        }
        viewModelScope.launch {
            dispatchCommandInternal(
                targetDeviceId = _uiState.value.activeDevice.id,
                action = action,
                overrideCodeBankId = overrideCodeBankId,
                customLabel = customLabel
            )
        }
    }

    private suspend fun dispatchCommandInternal(
        targetDeviceId: String,
        action: RemoteActionKey,
        overrideCodeBankId: String? = null,
        customLabel: String? = null
    ) {
        val state = _uiState.value
        val device = state.devices.find { it.id == targetDeviceId } ?: state.devices.first()
        val resolved = TvStateEngine.resolveCommandPayload(action, device, overrideCodeBankId)
        val label = customLabel ?: resolved.label
        pulseEmitter()

        // Immediately update live TV display state
        val updatedDevices = _uiState.value.devices.map { d ->
            if (d.id == device.id) {
                d.copy(
                    state = TvStateEngine.applyActionToTvState(
                        prev = d.state,
                        action = action,
                        formattedCode = resolved.formattedCode,
                        actionLabel = label
                    )
                )
            } else d
        }
        repo.saveDevices(updatedDevices)
        _uiState.update { it.copy(devices = updatedDevices) }

        var transportKind = if (device.isVirtual) TransportKind.VIRTUAL_TV else TransportKind.WIFI_LAN
        var transportOk = true

        if (state.preferIr && state.hasIrBlaster) {
            transportKind = TransportKind.IR_BLASTER
            transportOk = VizioIrBlaster.transmitNecHex(getApplication(), resolved.necHex)
        } else if (!device.isVirtual) {
            val token = state.vizioAuthTokens[device.id]
            transportOk = WifiTvController.sendCommand(
                ip = device.ip,
                port = device.port,
                protocol = device.protocol,
                payload = resolved,
                authToken = token
            )
            if (!transportOk && state.hasIrBlaster) {
                val irFallback = VizioIrBlaster.transmitNecHex(getApplication(), resolved.necHex)
                if (irFallback) {
                    transportOk = true
                    transportKind = TransportKind.IR_BLASTER
                }
            }
        }

        val entry = CommandLogEntry(
            id = "log-${System.currentTimeMillis()}-${(1000..9999).random()}",
            timestamp = timeFormatter.format(Date()),
            deviceName = device.name,
            actionLabel = label,
            protocol = device.protocol.wireId,
            codePayload = resolved.formattedCode,
            transport = transportKind,
            ok = transportOk
        )
        _uiState.update { cur ->
            cur.copy(logs = (listOf(entry) + cur.logs).take(40))
        }
    }

    fun sendTextToTv(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        val device = _uiState.value.activeDevice
        pulseEmitter()

        viewModelScope.launch {
            val updatedDevices = _uiState.value.devices.map { d ->
                if (d.id == device.id) {
                    d.copy(
                        state = d.state.copy(
                            lastCommandLabel = "Text: \"$trimmed\"",
                            lastCodeSent = "ECP Lit_<chars> (${trimmed.take(40).length})",
                            osdNotice = "Typed \"$trimmed\""
                        )
                    )
                } else d
            }
            repo.saveDevices(updatedDevices)
            _uiState.update { it.copy(devices = updatedDevices) }

            val ok = if (device.isVirtual) true else {
                WifiTvController.sendText(device.ip, device.port, trimmed)
            }

            val entry = CommandLogEntry(
                id = "log-${System.currentTimeMillis()}",
                timestamp = timeFormatter.format(Date()),
                deviceName = device.name,
                actionLabel = "Keyboard: \"$trimmed\"",
                protocol = device.protocol.wireId,
                codePayload = "Lit_$trimmed",
                transport = if (device.isVirtual) TransportKind.VIRTUAL_TV else TransportKind.WIFI_LAN,
                ok = ok
            )
            _uiState.update { cur ->
                cur.copy(logs = (listOf(entry) + cur.logs).take(40))
            }
        }
    }

    fun updateVoiceTranscript(text: String) {
        _uiState.update { it.copy(voiceTranscript = text, voiceError = null) }
    }

    fun setVoiceError(error: String?) {
        _uiState.update { it.copy(voiceError = error) }
    }

    fun runVoiceCommand(phrase: String) {
        val parsed = VoiceCommandParser.parse(phrase)
        _uiState.update {
            it.copy(
                voiceTranscript = phrase,
                lastVoiceParsed = parsed,
                voiceError = null
            )
        }
        if (!parsed.matched) return
        viewModelScope.launch {
            val targetId = _uiState.value.activeDevice.id
            for (action in parsed.actions) {
                dispatchCommandInternal(targetId, action, customLabel = "Voice: ${parsed.summary}")
                delay(140L)
            }
            if (!parsed.textToSend.isNullOrBlank()) {
                sendTextToTv(parsed.textToSend)
            }
        }
    }

    fun scanLocalWifi() {
        if (_uiState.value.isScanning) return
        _uiState.update { it.copy(isScanning = true, scanMessage = null) }
        viewModelScope.launch {
            val found = WifiTvController.discoverLocalTvs(getApplication())
            val msg = if (found.isNotEmpty()) {
                "Discovered ${found.size} Smart TV(s) on your local Wi-Fi network."
            } else {
                "No SSDP/mDNS Smart TVs responded yet. Use \"Pair Smart TV by IP\" below or control the preloaded Onn. Sandbox TVs immediately."
            }
            _uiState.update {
                it.copy(
                    isScanning = false,
                    discoveredDevices = found,
                    scanMessage = msg
                )
            }
        }
    }

    fun runMacroSequence(macro: RemoteMacro) {
        if (_uiState.value.runningMacroId != null || macro.steps.isEmpty()) return
        val targetDeviceId = _uiState.value.activeDevice.id
        viewModelScope.launch {
            _uiState.update { it.copy(runningMacroId = macro.id) }
            macro.steps.forEachIndexed { idx, step ->
                _uiState.update { it.copy(runningStepIndex = idx) }
                dispatchCommandInternal(
                    targetDeviceId = targetDeviceId,
                    action = step.action,
                    customLabel = "${macro.name}: ${step.label}"
                )
                delay(step.delayMs)
            }
            _uiState.update { it.copy(runningMacroId = null, runningStepIndex = null) }
        }
    }

    // Layout Customizer Operations
    fun selectLayoutForActiveDevice(layoutId: String) {
        val activeId = _uiState.value.activeDevice.id
        val updated = _uiState.value.devices.map { d ->
            if (d.id == activeId) d.copy(layoutId = layoutId) else d
        }
        repo.saveDevices(updated)
        _uiState.update { it.copy(devices = updated, selectedWidgetId = null) }
    }

    fun duplicateActiveLayout() {
        val current = _uiState.value.activeLayout
        val cloned = current.copy(
            id = "layout-custom-${System.currentTimeMillis()}",
            name = "${current.name} Copy",
            isPreset = false,
            widgets = current.widgets.map { w ->
                w.copy(id = "${w.id}-${(1000..9999).random()}")
            }
        )
        val nextLayouts = _uiState.value.layouts + cloned
        val activeId = _uiState.value.activeDevice.id
        val nextDevices = _uiState.value.devices.map { d ->
            if (d.id == activeId) d.copy(layoutId = cloned.id) else d
        }
        repo.saveLayouts(nextLayouts)
        repo.saveDevices(nextDevices)
        _uiState.update {
            it.copy(
                layouts = nextLayouts,
                devices = nextDevices,
                remoteMode = RemoteViewMode.CUSTOMIZE,
                selectedWidgetId = null
            )
        }
    }

    fun resetActiveLayout() {
        val activeLayout = _uiState.value.activeLayout
        val preset = DefaultLayouts.presetLayouts.find { it.id == activeLayout.id } ?: return
        val nextLayouts = _uiState.value.layouts.map { if (it.id == activeLayout.id) preset else it }
        repo.saveLayouts(nextLayouts)
        _uiState.update { it.copy(layouts = nextLayouts, selectedWidgetId = null) }
    }

    fun renameActiveLayout(newName: String) {
        val trimmed = newName.trim()
        if (trimmed.isEmpty()) return
        val activeLayoutId = _uiState.value.activeLayout.id
        val nextLayouts = _uiState.value.layouts.map {
            if (it.id == activeLayoutId) it.copy(name = trimmed) else it
        }
        repo.saveLayouts(nextLayouts)
        _uiState.update { it.copy(layouts = nextLayouts) }
    }

    fun updateLayoutAppearance(
        chassisTheme: ChassisBackgroundTheme? = null,
        chassisAccentHex: String? = null
    ) {
        val activeLayoutId = _uiState.value.activeLayout.id
        val nextLayouts = _uiState.value.layouts.map { l ->
            if (l.id == activeLayoutId) {
                l.copy(
                    chassisTheme = chassisTheme ?: l.chassisTheme,
                    chassisAccentHex = chassisAccentHex ?: l.chassisAccentHex
                )
            } else l
        }
        repo.saveLayouts(nextLayouts)
        _uiState.update { it.copy(layouts = nextLayouts) }
    }

    fun addWidgetToActiveLayout(template: RemoteWidgetItem) {
        val created = template.copy(
            id = "w-${System.currentTimeMillis()}-${(1000..9999).random()}"
        )
        val activeLayoutId = _uiState.value.activeLayout.id
        val nextLayouts = _uiState.value.layouts.map { l ->
            if (l.id == activeLayoutId) l.copy(widgets = l.widgets + created) else l
        }
        repo.saveLayouts(nextLayouts)
        _uiState.update { it.copy(layouts = nextLayouts, selectedWidgetId = created.id) }
    }

    fun updateWidget(
        widgetId: String,
        label: String? = null,
        span: Int? = null,
        action: RemoteActionKey? = null,
        accent: ButtonAccent? = null
    ) {
        val activeLayoutId = _uiState.value.activeLayout.id
        val nextLayouts = _uiState.value.layouts.map { l ->
            if (l.id == activeLayoutId) {
                l.copy(
                    widgets = l.widgets.map { w ->
                        if (w.id == widgetId) {
                            w.copy(
                                label = label ?: w.label,
                                span = span ?: w.span,
                                action = action ?: w.action,
                                accent = accent ?: w.accent
                            )
                        } else w
                    }
                )
            } else l
        }
        repo.saveLayouts(nextLayouts)
        _uiState.update { it.copy(layouts = nextLayouts) }
    }

    fun moveWidget(widgetId: String, up: Boolean) {
        val activeLayoutId = _uiState.value.activeLayout.id
        val nextLayouts = _uiState.value.layouts.map { l ->
            if (l.id != activeLayoutId) return@map l
            val idx = l.widgets.indexOfFirst { it.id == widgetId }
            if (idx == -1) return@map l
            val target = if (up) idx - 1 else idx + 1
            if (target !in l.widgets.indices) return@map l
            val mutable = l.widgets.toMutableList()
            val item = mutable.removeAt(idx)
            mutable.add(target, item)
            l.copy(widgets = mutable)
        }
        repo.saveLayouts(nextLayouts)
        _uiState.update { it.copy(layouts = nextLayouts) }
    }

    fun removeWidget(widgetId: String) {
        val activeLayoutId = _uiState.value.activeLayout.id
        val nextLayouts = _uiState.value.layouts.map { l ->
            if (l.id == activeLayoutId) {
                l.copy(widgets = l.widgets.filterNot { it.id == widgetId })
            } else l
        }
        repo.saveLayouts(nextLayouts)
        _uiState.update {
            it.copy(
                layouts = nextLayouts,
                selectedWidgetId = if (it.selectedWidgetId == widgetId) null else it.selectedWidgetId
            )
        }
    }

    // Responsive Lazy Grid Remote Operations
    fun selectGridWidget(widgetId: String?) {
        _uiState.update { it.copy(selectedGridWidgetId = widgetId) }
    }

    fun addGridWidget(template: RemoteWidgetItem) {
        val created = template.copy(
            id = "grid-${System.currentTimeMillis()}-${(1000..9999).random()}",
            type = com.omnicast.remote.model.RemoteBlockType.BUTTON
        )
        val next = _uiState.value.gridWidgets + created
        repo.saveGridWidgets(next)
        _uiState.update { it.copy(gridWidgets = next, selectedGridWidgetId = created.id) }
    }

    fun updateGridWidget(
        widgetId: String,
        label: String? = null,
        span: Int? = null,
        action: RemoteActionKey? = null,
        accent: ButtonAccent? = null
    ) {
        val next = _uiState.value.gridWidgets.map { w ->
            if (w.id == widgetId) {
                w.copy(
                    label = label ?: w.label,
                    span = span ?: w.span,
                    action = action ?: w.action,
                    accent = accent ?: w.accent
                )
            } else w
        }
        repo.saveGridWidgets(next)
        _uiState.update { it.copy(gridWidgets = next) }
    }

    fun moveGridWidget(widgetId: String, delta: Int) {
        val current = _uiState.value.gridWidgets.toMutableList()
        val idx = current.indexOfFirst { it.id == widgetId }
        if (idx == -1) return
        val target = idx + delta
        if (target !in current.indices) return
        val item = current.removeAt(idx)
        current.add(target, item)
        repo.saveGridWidgets(current)
        _uiState.update { it.copy(gridWidgets = current) }
    }

    fun removeGridWidget(widgetId: String) {
        val next = _uiState.value.gridWidgets.filterNot { it.id == widgetId }
        repo.saveGridWidgets(next)
        _uiState.update {
            it.copy(
                gridWidgets = next,
                selectedGridWidgetId = if (it.selectedGridWidgetId == widgetId) null else it.selectedGridWidgetId
            )
        }
    }

    fun resetGridWidgets() {
        val defaults = DefaultLayouts.defaultLazyGridKeys
        repo.saveGridWidgets(defaults)
        _uiState.update { it.copy(gridWidgets = defaults, selectedGridWidgetId = null) }
    }

    // Device & Code Bank Operations
    fun assignCodeBank(deviceId: String, codeBankId: String) {
        val bank = OnnCodeDatabase.codeBanks.find { it.id == codeBankId }
        val nextDevices = _uiState.value.devices.map { d ->
            if (d.id == deviceId) {
                d.copy(
                    codeBankId = codeBankId,
                    protocol = bank?.protocol ?: d.protocol,
                    port = bank?.defaultPort ?: d.port,
                    state = d.state.copy(
                        lastCodeSent = bank?.let { "Bound ${it.name} (${it.fourDigitCodes.first()})" }
                            ?: d.state.lastCodeSent,
                        osdNotice = bank?.let { "Code Set: ${it.fourDigitCodes.first()}" }
                            ?: d.state.osdNotice
                    )
                )
            } else d
        }
        repo.saveDevices(nextDevices)
        _uiState.update { it.copy(devices = nextDevices) }
    }

    fun updateDevice(
        deviceId: String,
        ip: String? = null,
        port: Int? = null,
        protocol: TVProtocol? = null,
        codeBankId: String? = null,
        layoutId: String? = null,
        isVirtual: Boolean? = null,
        status: DeviceStatus? = null
    ) {
        val nextDevices = _uiState.value.devices.map { d ->
            if (d.id == deviceId) {
                d.copy(
                    ip = ip ?: d.ip,
                    port = port ?: d.port,
                    protocol = protocol ?: d.protocol,
                    codeBankId = codeBankId ?: d.codeBankId,
                    layoutId = layoutId ?: d.layoutId,
                    isVirtual = isVirtual ?: d.isVirtual,
                    status = status ?: d.status
                )
            } else d
        }
        repo.saveDevices(nextDevices)
        _uiState.update { it.copy(devices = nextDevices) }
    }

    fun addDevice(
        name: String,
        brand: TVBrand,
        model: String,
        ip: String,
        port: Int,
        protocol: TVProtocol,
        room: String,
        isVirtual: Boolean,
        codeBankId: String,
        layoutId: String? = null
    ) {
        val resolvedLayout = layoutId ?: if (protocol == TVProtocol.VIZIO_SMARTCAST) {
            "layout-onn-vizio-55s4v1"
        } else {
            _uiState.value.layouts.first().id
        }
        val created = SmartTvDevice(
            id = "dev-${System.currentTimeMillis()}",
            name = name.trim(),
            brand = brand,
            model = model.trim().ifEmpty { "${brand.label} Smart TV" },
            ip = ip.trim(),
            port = port,
            protocol = protocol,
            mac = "LAN",
            room = room.trim().ifEmpty { "Room" },
            isVirtual = isVirtual,
            status = DeviceStatus.CONNECTED,
            codeBankId = codeBankId,
            layoutId = resolvedLayout,
            state = SmartTvState(
                power = true,
                volume = 20,
                input = "Home",
                channel = 1,
                currentApp = "Home Screen",
                lastCommandLabel = "Paired",
                lastCodeSent = "${ip.trim()}:$port",
                osdNotice = "${name.trim()} Paired"
            )
        )
        val nextDevices = _uiState.value.devices + created
        repo.saveDevices(nextDevices)
        repo.saveActiveDeviceId(created.id)
        _uiState.update {
            it.copy(
                devices = nextDevices,
                activeDeviceId = created.id,
                probeStatus = "Device added and ready for control."
            )
        }
    }

    fun removeDevice(deviceId: String) {
        val current = _uiState.value.devices
        if (current.size <= 1) return
        val nextDevices = current.filterNot { it.id == deviceId }
        val nextActiveId = if (_uiState.value.activeDeviceId == deviceId) {
            nextDevices.first().id
        } else {
            _uiState.value.activeDeviceId
        }
        repo.saveDevices(nextDevices)
        repo.saveActiveDeviceId(nextActiveId)
        _uiState.update { it.copy(devices = nextDevices, activeDeviceId = nextActiveId) }
    }

    fun probeManualIp(ip: String, port: Int, protocol: TVProtocol) {
        if (_uiState.value.isProbing) return
        _uiState.update { it.copy(isProbing = true, probeStatus = null) }
        viewModelScope.launch {
            val res = WifiTvController.probeTvInfo(ip, port, protocol)
            val msg = if (res.reachable) {
                "Found ${res.friendlyName ?: res.modelName ?: "Smart TV"} over Wi-Fi${if (res.isOnn) " (Onn. Verified)" else ""}."
            } else {
                res.message ?: "TV did not respond on local Wi-Fi."
            }
            _uiState.update {
                it.copy(
                    isProbing = false,
                    probeStatus = msg,
                    probedFriendlyName = res.friendlyName,
                    probedModelName = res.modelName
                )
            }
        }
    }

    fun runDeviceConnectionTest(device: SmartTvDevice) {
        if (_uiState.value.pingBusyDeviceId != null) return
        _uiState.update { it.copy(pingBusyDeviceId = device.id) }
        viewModelScope.launch {
            val res = WifiTvController.pingTcpLatency(device.ip, device.port, attempts = 3)
            _uiState.update { cur ->
                cur.copy(
                    pingBusyDeviceId = null,
                    pingResultByDevice = cur.pingResultByDevice + (device.id to res)
                )
            }
        }
    }

    fun runManualConnectionTest(ip: String, port: Int) {
        if (_uiState.value.isManualPinging) return
        _uiState.update { it.copy(isManualPinging = true) }
        viewModelScope.launch {
            val res = WifiTvController.pingTcpLatency(ip, port, attempts = 3)
            _uiState.update { it.copy(isManualPinging = false, manualPingResult = res) }
        }
    }

    fun startVizioPairing(device: SmartTvDevice) {
        if (_uiState.value.pinBusyDeviceId != null) return
        _uiState.update { cur ->
            cur.copy(
                pinBusyDeviceId = device.id,
                pinStatusByDevice = cur.pinStatusByDevice + (device.id to "Requesting 4-digit PIN on TV screen...")
            )
        }
        viewModelScope.launch {
            val challenge = WifiTvController.startVizioPairing(device.ip, device.port)
            if (challenge.ok) {
                _uiState.update { cur ->
                    cur.copy(
                        pinBusyDeviceId = null,
                        pendingPinSession = PendingPinSession(
                            deviceId = device.id,
                            vizioDeviceId = challenge.deviceId,
                            pairingReqToken = challenge.pairingReqToken,
                            challengeType = challenge.challengeType
                        ),
                        pinStatusByDevice = cur.pinStatusByDevice + (device.id to "Check your Onn. 55S4V1 screen and enter the 4-digit PIN below.")
                    )
                }
            } else {
                _uiState.update { cur ->
                    cur.copy(
                        pinBusyDeviceId = null,
                        pinStatusByDevice = cur.pinStatusByDevice + (device.id to (challenge.error ?: "TV did not respond on port ${device.port}."))
                    )
                }
            }
        }
    }

    fun completeVizioPairing(device: SmartTvDevice, pin: String) {
        val pending = _uiState.value.pendingPinSession ?: return
        if (pending.deviceId != device.id) return
        _uiState.update { it.copy(pinBusyDeviceId = device.id) }
        viewModelScope.launch {
            val result = WifiTvController.completeVizioPairing(
                ip = device.ip,
                port = device.port,
                deviceId = pending.vizioDeviceId,
                pairingReqToken = pending.pairingReqToken,
                challengeType = pending.challengeType,
                pin = pin
            )
            if (result.ok && !result.authToken.isNullOrBlank()) {
                val nextTokens = _uiState.value.vizioAuthTokens + (device.id to result.authToken)
                repo.saveVizioTokens(nextTokens)
                val nextDevices = _uiState.value.devices.map { d ->
                    if (d.id == device.id) d.copy(isVirtual = false, status = DeviceStatus.CONNECTED) else d
                }
                repo.saveDevices(nextDevices)
                _uiState.update { cur ->
                    cur.copy(
                        pinBusyDeviceId = null,
                        pendingPinSession = null,
                        vizioAuthTokens = nextTokens,
                        devices = nextDevices,
                        pinStatusByDevice = cur.pinStatusByDevice + (device.id to "Paired over Wi-Fi SmartCast! Commands will now transmit live to your TV.")
                    )
                }
            } else {
                _uiState.update { cur ->
                    cur.copy(
                        pinBusyDeviceId = null,
                        pinStatusByDevice = cur.pinStatusByDevice + (device.id to (result.error ?: "PIN did not match. Try requesting a new PIN."))
                    )
                }
            }
        }
    }

    // Macro Operations
    fun saveMacro(macro: RemoteMacro) {
        val exists = _uiState.value.macros.any { it.id == macro.id }
        val nextMacros = if (exists) {
            _uiState.value.macros.map { if (it.id == macro.id) macro else it }
        } else {
            _uiState.value.macros + macro
        }
        repo.saveMacros(nextMacros)
        _uiState.update { it.copy(macros = nextMacros) }
    }

    fun createMacro(name: String, description: String): RemoteMacro? {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return null
        val created = RemoteMacro(
            id = "macro-${System.currentTimeMillis()}",
            name = cleanName,
            description = description.trim().ifEmpty { "Custom multi-step Smart TV sequence." },
            steps = listOf(
                MacroStep("step-${System.currentTimeMillis()}-1", RemoteActionKey.PowerOn, "Power On", 400L),
                MacroStep("step-${System.currentTimeMillis()}-2", RemoteActionKey.InputHDMI1, "HDMI 1", 350L)
            )
        )
        saveMacro(created)
        return created
    }

    fun deleteMacro(macroId: String) {
        if (_uiState.value.macros.size <= 1) return
        val nextMacros = _uiState.value.macros.filterNot { it.id == macroId }
        repo.saveMacros(nextMacros)
        _uiState.update { it.copy(macros = nextMacros) }
    }

    fun pinMacroToRemote(macro: RemoteMacro) {
        addWidgetToActiveLayout(
            RemoteWidgetItem(
                id = "",
                type = com.omnicast.remote.model.RemoteBlockType.BUTTON,
                label = macro.name,
                action = RemoteActionKey.MacroTrigger,
                macroId = macro.id,
                iconName = "Zap",
                span = 2,
                accent = ButtonAccent.PRIMARY,
                subLabel = "Macro · ${macro.steps.size} steps"
            )
        )
        _uiState.update { it.copy(pinnedMacroFeedback = "Added \"${macro.name}\" button to your active Remote layout.") }
        viewModelScope.launch {
            delay(3200L)
            _uiState.update { it.copy(pinnedMacroFeedback = null) }
        }
    }
}
