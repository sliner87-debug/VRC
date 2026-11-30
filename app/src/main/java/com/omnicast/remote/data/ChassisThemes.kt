package com.omnicast.remote.data

import androidx.compose.ui.graphics.Color
import com.omnicast.remote.model.ChassisBackgroundTheme

data class ChassisAccentPreset(
    val id: String,
    val label: String,
    val hex: String,
    val color: Color
)

data class ChassisThemeColors(
    val id: ChassisBackgroundTheme,
    val label: String,
    val swatchPrimary: Color,
    val swatchSecondary: Color,
    val bodyBg: Color,
    val bodyBorder: Color,
    val headerBorder: Color,
    val titleText: Color,
    val mutedText: Color,
    val keyBg: Color,
    val keyText: Color,
    val keyBorder: Color,
    val dpadWellBg: Color,
    val dpadWellBorder: Color,
    val dpadWellIcon: Color,
    val tabContainerBg: Color,
    val tabActiveBg: Color,
    val tabActiveText: Color,
    val tabInactiveText: Color,
    val touchpadSurfaceBg: Color,
    val streamingKeyBg: Color,
    val streamingKeyText: Color,
    val mutedKeyBg: Color,
    val mutedKeyText: Color
)

data class ResolvedChassisAccent(
    val hex: String,
    val color: Color,
    val contrastText: Color,
    val softBg: Color,
    val softBorder: Color
)

object ChassisThemes {
    val accentPresets: List<ChassisAccentPreset> = listOf(
        ChassisAccentPreset("orange", "Signal Orange", "#F97316", Color(0xFFF97316)),
        ChassisAccentPreset("sky", "Electric Cyan", "#0EA5E9", Color(0xFF0EA5E9)),
        ChassisAccentPreset("emerald", "Matrix Green", "#10B981", Color(0xFF10B981)),
        ChassisAccentPreset("rose", "Crimson Glow", "#F43F5E", Color(0xFFF43F5E)),
        ChassisAccentPreset("amber", "Warm Amber", "#F59E0B", Color(0xFFF59E0B)),
        ChassisAccentPreset("indigo", "Cobalt Blue", "#6366F1", Color(0xFF6366F1))
    )

    fun resolveThemeColors(theme: ChassisBackgroundTheme, isAppDark: Boolean): ChassisThemeColors {
        return when (theme) {
            ChassisBackgroundTheme.STUDIO -> if (isAppDark) {
                obsidianTheme.copy(id = ChassisBackgroundTheme.STUDIO, label = "Auto Studio")
            } else {
                ChassisThemeColors(
                    id = ChassisBackgroundTheme.STUDIO,
                    label = "Auto Studio",
                    swatchPrimary = Color(0xFFF4F4F5),
                    swatchSecondary = Color(0xFF13161B),
                    bodyBg = Color.White,
                    bodyBorder = Color(0xFFD4D4D8),
                    headerBorder = Color(0xFFF4F4F5),
                    titleText = Color(0xFF52525B),
                    mutedText = Color(0xFF71717A),
                    keyBg = Color(0xFFF4F4F5),
                    keyText = Color(0xFF18181B),
                    keyBorder = Color(0xFFE4E4E7),
                    dpadWellBg = Color(0xFFF4F4F5),
                    dpadWellBorder = Color(0xFFE4E4E7),
                    dpadWellIcon = Color(0xFF3F3F46),
                    tabContainerBg = Color(0xFFF4F4F5),
                    tabActiveBg = Color.White,
                    tabActiveText = Color(0xFF18181B),
                    tabInactiveText = Color(0xFF71717A),
                    touchpadSurfaceBg = Color(0xFFF4F4F5),
                    streamingKeyBg = Color(0xFF18181B),
                    streamingKeyText = Color.White,
                    mutedKeyBg = Color(0xFFE4E4E7),
                    mutedKeyText = Color(0xFF3F3F46)
                )
            }
            ChassisBackgroundTheme.OBSIDIAN -> obsidianTheme
            ChassisBackgroundTheme.GRAPHITE -> ChassisThemeColors(
                id = ChassisBackgroundTheme.GRAPHITE,
                label = "Graphite",
                swatchPrimary = Color(0xFF222731),
                swatchSecondary = Color(0xFF222731),
                bodyBg = Color(0xFF222731),
                bodyBorder = Color(0x26FFFFFF),
                headerBorder = Color(0x1FFFFFFF),
                titleText = Color(0xFFE4E4E7),
                mutedText = Color(0xFFA1A1AA),
                keyBg = Color(0xFF2C3340),
                keyText = Color(0xFFF4F4F5),
                keyBorder = Color(0x1FFFFFFF),
                dpadWellBg = Color(0xFF1D222B),
                dpadWellBorder = Color(0x1FFFFFFF),
                dpadWellIcon = Color(0xFFE4E4E7),
                tabContainerBg = Color(0xFF171B22),
                tabActiveBg = Color(0xFF2C3340),
                tabActiveText = Color.White,
                tabInactiveText = Color(0xFFA1A1AA),
                touchpadSurfaceBg = Color(0xFF1A1E26),
                streamingKeyBg = Color(0xFF29303D),
                streamingKeyText = Color.White,
                mutedKeyBg = Color(0x14FFFFFF),
                mutedKeyText = Color(0xFFE4E4E7)
            )
            ChassisBackgroundTheme.MIDNIGHT -> ChassisThemeColors(
                id = ChassisBackgroundTheme.MIDNIGHT,
                label = "Midnight",
                swatchPrimary = Color(0xFF0F172A),
                swatchSecondary = Color(0xFF0F172A),
                bodyBg = Color(0xFF0F172A),
                bodyBorder = Color(0x99334155),
                headerBorder = Color(0x99334155),
                titleText = Color(0xFFCBD5E1),
                mutedText = Color(0xFF94A3B8),
                keyBg = Color(0xFF1E293B),
                keyText = Color(0xFFF1F5F9),
                keyBorder = Color(0xB3334155),
                dpadWellBg = Color(0xFF162033),
                dpadWellBorder = Color(0xB3334155),
                dpadWellIcon = Color(0xFFE2E8F0),
                tabContainerBg = Color(0xFF090E1A),
                tabActiveBg = Color(0xFF1E293B),
                tabActiveText = Color.White,
                tabInactiveText = Color(0xFF94A3B8),
                touchpadSurfaceBg = Color(0xFF0B1120),
                streamingKeyBg = Color(0xFF1A2438),
                streamingKeyText = Color.White,
                mutedKeyBg = Color(0xB31E293B),
                mutedKeyText = Color(0xFFCBD5E1)
            )
            ChassisBackgroundTheme.TITANIUM -> ChassisThemeColors(
                id = ChassisBackgroundTheme.TITANIUM,
                label = "Titanium",
                swatchPrimary = Color(0xFFE4E4E7),
                swatchSecondary = Color(0xFFE4E4E7),
                bodyBg = Color(0xFFE4E4E7),
                bodyBorder = Color(0xB3A1A1AA),
                headerBorder = Color(0xFFD4D4D8),
                titleText = Color(0xFF3F3F46),
                mutedText = Color(0xFF52525B),
                keyBg = Color(0xFFF4F4F5),
                keyText = Color(0xFF18181B),
                keyBorder = Color(0xFFD4D4D8),
                dpadWellBg = Color(0xFFD4D4D8),
                dpadWellBorder = Color(0x99A1A1AA),
                dpadWellIcon = Color(0xFF27272A),
                tabContainerBg = Color(0xCCD4D4D8),
                tabActiveBg = Color.White,
                tabActiveText = Color(0xFF18181B),
                tabInactiveText = Color(0xFF52525B),
                touchpadSurfaceBg = Color(0xFFD4D4D8),
                streamingKeyBg = Color(0xFF27272A),
                streamingKeyText = Color.White,
                mutedKeyBg = Color(0xCCD4D4D8),
                mutedKeyText = Color(0xFF27272A)
            )
            ChassisBackgroundTheme.IVORY -> ChassisThemeColors(
                id = ChassisBackgroundTheme.IVORY,
                label = "Ivory",
                swatchPrimary = Color(0xFFFAF9F6),
                swatchSecondary = Color(0xFFFAF9F6),
                bodyBg = Color(0xFFFAF9F6),
                bodyBorder = Color(0xFFD6D3D1),
                headerBorder = Color(0xFFE7E5E4),
                titleText = Color(0xFF44403C),
                mutedText = Color(0xFF78716C),
                keyBg = Color(0xFFF1EFEA),
                keyText = Color(0xFF1C1917),
                keyBorder = Color(0xCCD6D3D1),
                dpadWellBg = Color(0xFFEFECE6),
                dpadWellBorder = Color(0xFFD6D3D1),
                dpadWellIcon = Color(0xFF292524),
                tabContainerBg = Color(0xCCE7E5E4),
                tabActiveBg = Color.White,
                tabActiveText = Color(0xFF1C1917),
                tabInactiveText = Color(0xFF57534E),
                touchpadSurfaceBg = Color(0xFFEFECE6),
                streamingKeyBg = Color(0xFF1C1917),
                streamingKeyText = Color(0xFFFAFAF9),
                mutedKeyBg = Color(0xE6E7E5E4),
                mutedKeyText = Color(0xFF44403C)
            )
        }
    }

    private val obsidianTheme = ChassisThemeColors(
        id = ChassisBackgroundTheme.OBSIDIAN,
        label = "Obsidian",
        swatchPrimary = Color(0xFF13161B),
        swatchSecondary = Color(0xFF13161B),
        bodyBg = Color(0xFF13161B),
        bodyBorder = Color(0x1FFFFFFF),
        headerBorder = Color(0x1AFFFFFF),
        titleText = Color(0xFFD4D4D8),
        mutedText = Color(0xFFA1A1AA),
        keyBg = Color(0xFF1B2028),
        keyText = Color(0xFFF4F4F5),
        keyBorder = Color(0x1AFFFFFF),
        dpadWellBg = Color(0xFF1A1E26),
        dpadWellBorder = Color(0x1AFFFFFF),
        dpadWellIcon = Color(0xFFE4E4E7),
        tabContainerBg = Color(0xFF0B0D10),
        tabActiveBg = Color(0xFF1E232B),
        tabActiveText = Color.White,
        tabInactiveText = Color(0xFFA1A1AA),
        touchpadSurfaceBg = Color(0xFF0E1116),
        streamingKeyBg = Color(0xFF1E232B),
        streamingKeyText = Color.White,
        mutedKeyBg = Color(0x0FFFFFFF),
        mutedKeyText = Color(0xFFD4D4D8)
    )

    fun resolveAccent(hexInput: String?): ResolvedChassisAccent {
        val cleaned = hexInput?.trim().orEmpty()
        val preset = accentPresets.find {
            it.id.equals(cleaned, ignoreCase = true) || it.hex.equals(cleaned, ignoreCase = true)
        }
        val rawHex = when {
            preset != null -> preset.hex
            cleaned.matches(Regex("^#[0-9a-fA-F]{6}$")) -> cleaned.uppercase()
            else -> "#F97316"
        }
        val r = rawHex.substring(1, 3).toInt(16)
        val g = rawHex.substring(3, 5).toInt(16)
        val b = rawHex.substring(5, 7).toInt(16)
        val luminance = (0.2126 * r + 0.7152 * g + 0.0722 * b) / 255.0
        val contrastText = if (luminance > 0.62) Color(0xFF09090B) else Color.White
        val baseColor = Color(r, g, b)

        return ResolvedChassisAccent(
            hex = rawHex,
            color = baseColor,
            contrastText = contrastText,
            softBg = baseColor.copy(alpha = 0.14f),
            softBorder = baseColor.copy(alpha = 0.36f)
        )
    }
}
