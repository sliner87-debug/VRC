package com.omnicast.remote.data

import android.content.Context
import com.omnicast.remote.model.RemoteLayoutProfile
import com.omnicast.remote.model.RemoteMacro
import com.omnicast.remote.model.RemoteWidgetItem
import com.omnicast.remote.model.SmartTvDevice
import kotlinx.serialization.json.Json
import java.io.File

class OmniCastRepository(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val prefs = context.getSharedPreferences("omnicast_prefs_v2", Context.MODE_PRIVATE)
    private val devicesFile = File(context.filesDir, "omnicast_devices_v2.json")
    private val layoutsFile = File(context.filesDir, "omnicast_layouts_v2.json")
    private val macrosFile = File(context.filesDir, "omnicast_macros_v1.json")
    private val gridWidgetsFile = File(context.filesDir, "omnicast_grid_widgets_v1.json")

    fun loadDevices(): List<SmartTvDevice> {
        return try {
            if (devicesFile.exists()) {
                json.decodeFromString<List<SmartTvDevice>>(devicesFile.readText())
                    .ifEmpty { DefaultLayouts.defaultDevices }
            } else {
                DefaultLayouts.defaultDevices
            }
        } catch (_: Exception) {
            DefaultLayouts.defaultDevices
        }
    }

    fun saveDevices(devices: List<SmartTvDevice>) {
        try {
            devicesFile.writeText(json.encodeToString(devices))
        } catch (_: Exception) {
        }
    }

    fun loadActiveDeviceId(fallback: String): String {
        return prefs.getString("active_device_id", fallback) ?: fallback
    }

    fun saveActiveDeviceId(deviceId: String) {
        prefs.edit().putString("active_device_id", deviceId).apply()
    }

    fun loadLayouts(): List<RemoteLayoutProfile> {
        return try {
            if (layoutsFile.exists()) {
                json.decodeFromString<List<RemoteLayoutProfile>>(layoutsFile.readText())
                    .ifEmpty { DefaultLayouts.presetLayouts }
            } else {
                DefaultLayouts.presetLayouts
            }
        } catch (_: Exception) {
            DefaultLayouts.presetLayouts
        }
    }

    fun saveLayouts(layouts: List<RemoteLayoutProfile>) {
        try {
            layoutsFile.writeText(json.encodeToString(layouts))
        } catch (_: Exception) {
        }
    }

    fun loadMacros(): List<RemoteMacro> {
        return try {
            if (macrosFile.exists()) {
                json.decodeFromString<List<RemoteMacro>>(macrosFile.readText())
                    .ifEmpty { DefaultLayouts.defaultMacros }
            } else {
                DefaultLayouts.defaultMacros
            }
        } catch (_: Exception) {
            DefaultLayouts.defaultMacros
        }
    }

    fun saveMacros(macros: List<RemoteMacro>) {
        try {
            macrosFile.writeText(json.encodeToString(macros))
        } catch (_: Exception) {
        }
    }

    fun loadGridWidgets(): List<RemoteWidgetItem> {
        return try {
            if (gridWidgetsFile.exists()) {
                json.decodeFromString<List<RemoteWidgetItem>>(gridWidgetsFile.readText())
                    .ifEmpty { DefaultLayouts.defaultLazyGridKeys }
            } else {
                DefaultLayouts.defaultLazyGridKeys
            }
        } catch (_: Exception) {
            DefaultLayouts.defaultLazyGridKeys
        }
    }

    fun saveGridWidgets(widgets: List<RemoteWidgetItem>) {
        try {
            gridWidgetsFile.writeText(json.encodeToString(widgets))
        } catch (_: Exception) {
        }
    }

    fun loadIsDark(): Boolean = prefs.getBoolean("is_dark_theme", true)
    fun saveIsDark(isDark: Boolean) = prefs.edit().putBoolean("is_dark_theme", isDark).apply()

    fun loadHapticsEnabled(): Boolean = prefs.getBoolean("haptics_enabled", true)
    fun saveHapticsEnabled(enabled: Boolean) = prefs.edit().putBoolean("haptics_enabled", enabled).apply()

    fun loadVizioTokens(): Map<String, String> {
        return try {
            val raw = prefs.getString("vizio_tokens_map", null) ?: return emptyMap()
            json.decodeFromString<Map<String, String>>(raw)
        } catch (_: Exception) {
            emptyMap()
        }
    }

    fun saveVizioTokens(tokens: Map<String, String>) {
        try {
            prefs.edit().putString("vizio_tokens_map", json.encodeToString(tokens)).apply()
        } catch (_: Exception) {
        }
    }
}
