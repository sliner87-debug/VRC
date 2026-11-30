package com.omnicast.remote.ui.components

import android.view.HapticFeedbackConstants
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeDown
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Speaker
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.omnicast.remote.data.ChassisThemeColors
import com.omnicast.remote.data.ChassisThemes
import com.omnicast.remote.data.OnnCodeDatabase
import com.omnicast.remote.data.ResolvedChassisAccent
import com.omnicast.remote.model.ButtonAccent
import com.omnicast.remote.model.RemoteActionKey
import com.omnicast.remote.model.RemoteBlockType
import com.omnicast.remote.model.RemoteLayoutProfile
import com.omnicast.remote.model.RemoteMacro
import com.omnicast.remote.model.RemoteViewMode
import com.omnicast.remote.model.RemoteWidgetItem
import com.omnicast.remote.model.SmartTvDevice
import com.omnicast.remote.ui.theme.MonoFontFamily
import kotlin.math.abs

@Composable
fun RemoteChassisCard(
    device: SmartTvDevice,
    layout: RemoteLayoutProfile,
    macros: List<RemoteMacro>,
    mode: RemoteViewMode,
    selectedWidgetId: String?,
    isTransmitting: Boolean,
    isAppDark: Boolean,
    hapticsEnabled: Boolean,
    onModeChange: (RemoteViewMode) -> Unit,
    onDispatchAction: (RemoteActionKey, String?, String?) -> Unit,
    onSelectWidget: (String) -> Unit,
    onMoveWidget: (String, Boolean) -> Unit,
    onRemoveWidget: (String) -> Unit,
    onOpenPaletteModal: () -> Unit,
    modifier: Modifier = Modifier
) {
    val view = LocalView.current
    val themeColors = remember(layout.chassisTheme, isAppDark) {
        ChassisThemes.resolveThemeColors(layout.chassisTheme, isAppDark)
    }
    val accent = remember(layout.chassisAccentHex) {
        ChassisThemes.resolveAccent(layout.chassisAccentHex)
    }
    var gestureFeedback by remember { mutableStateOf("Swipe to navigate · Tap to select") }

    fun triggerHaptic() {
        if (hapticsEnabled) {
            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        }
    }

    fun handleAction(action: RemoteActionKey, label: String? = null, macroId: String? = null) {
        triggerHaptic()
        onDispatchAction(action, label, macroId)
    }

    val ledColor by animateColorAsState(
        targetValue = if (isTransmitting) accent.color else themeColors.mutedText.copy(alpha = 0.45f),
        label = "emitterLed"
    )

    Surface(
        modifier = modifier
            .widthIn(max = 420.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(32.dp),
        color = themeColors.bodyBg,
        border = BorderStroke(1.dp, themeColors.bodyBorder),
        shadowElevation = 8.dp
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Emitter & Mode Switcher
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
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
                            .background(ledColor)
                    )
                    Text(
                        text = layout.name,
                        color = themeColors.titleText,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(themeColors.tabContainerBg)
                        .border(1.dp, themeColors.headerBorder, RoundedCornerShape(10.dp))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    RemoteViewMode.entries.forEach { tab ->
                        val selected = mode == tab
                        Box(
                            modifier = Modifier
                                .testTag("chassis_mode_${tab.name.lowercase()}")
                                .clip(RoundedCornerShape(7.dp))
                                .background(if (selected) themeColors.tabActiveBg else Color.Transparent)
                                .clickable { onModeChange(tab) }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tab.label,
                                color = if (selected) themeColors.tabActiveText else themeColors.tabInactiveText,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                            )
                        }
                    }
                }
            }

            if (mode == RemoteViewMode.TOUCHPAD) {
                TouchpadPanel(
                    device = device,
                    themeColors = themeColors,
                    accent = accent,
                    gestureFeedback = gestureFeedback,
                    onGestureFeedback = { gestureFeedback = it },
                    onAction = { act -> handleAction(act) }
                )
            } else {
                if (mode == RemoteViewMode.CUSTOMIZE) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(accent.softBg)
                            .border(1.dp, accent.softBorder, RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Tap any block to edit or reorder",
                            color = themeColors.titleText,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "+ Add Block",
                            color = accent.color,
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier
                                .testTag("chassis_add_block_inline")
                                .clickable { onOpenPaletteModal() }
                                .padding(start = 8.dp, top = 4.dp, bottom = 4.dp)
                        )
                    }
                }

                // Pack widgets into 4-column rows cleanly
                val rows = remember(layout.widgets) { packWidgetsIntoRows(layout.widgets) }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    rows.forEach { rowWidgets ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowWidgets.forEach { widget ->
                                val weightVal = widget.span.coerceIn(1, 4).toFloat()
                                val globalIdx = layout.widgets.indexOfFirst { it.id == widget.id }
                                Box(modifier = Modifier.weight(weightVal)) {
                                    WidgetBlockRenderer(
                                        widget = widget,
                                        index = globalIdx,
                                        totalCount = layout.widgets.size,
                                        device = device,
                                        macros = macros,
                                        isCustomize = mode == RemoteViewMode.CUSTOMIZE,
                                        isSelected = mode == RemoteViewMode.CUSTOMIZE && selectedWidgetId == widget.id,
                                        themeColors = themeColors,
                                        accent = accent,
                                        onSelectWidget = { onSelectWidget(widget.id) },
                                        onMoveUp = { onMoveWidget(widget.id, true) },
                                        onMoveDown = { onMoveWidget(widget.id, false) },
                                        onRemove = { onRemoveWidget(widget.id) },
                                        onDispatchAction = { act, lbl, mid -> handleAction(act, lbl, mid) }
                                    )
                                }
                            }
                            val usedSpan = rowWidgets.sumOf { it.span.coerceIn(1, 4) }
                            if (usedSpan < 4) {
                                Spacer(modifier = Modifier.weight((4 - usedSpan).toFloat()))
                            }
                        }
                    }
                }

                if (mode == RemoteViewMode.CUSTOMIZE) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("chassis_add_block_bottom")
                            .clickable { onOpenPaletteModal() },
                        shape = RoundedCornerShape(14.dp),
                        color = Color.Transparent,
                        border = BorderStroke(1.dp, accent.softBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = accent.color, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Add Button or Cluster",
                                color = themeColors.titleText,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun packWidgetsIntoRows(widgets: List<RemoteWidgetItem>): List<List<RemoteWidgetItem>> {
    val rows = mutableListOf<List<RemoteWidgetItem>>()
    var currentRow = mutableListOf<RemoteWidgetItem>()
    var currentSpan = 0
    for (w in widgets) {
        val s = w.span.coerceIn(1, 4)
        if (currentSpan + s > 4 && currentRow.isNotEmpty()) {
            rows.add(currentRow)
            currentRow = mutableListOf()
            currentSpan = 0
        }
        currentRow.add(w)
        currentSpan += s
        if (currentSpan >= 4) {
            rows.add(currentRow)
            currentRow = mutableListOf()
            currentSpan = 0
        }
    }
    if (currentRow.isNotEmpty()) rows.add(currentRow)
    return rows
}

@Composable
private fun TouchpadPanel(
    device: SmartTvDevice,
    themeColors: ChassisThemeColors,
    accent: ResolvedChassisAccent,
    gestureFeedback: String,
    onGestureFeedback: (String) -> Unit,
    onAction: (RemoteActionKey) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ChassisKeyButton(
                label = "Power",
                icon = Icons.Default.PowerSettingsNew,
                bg = Color(0x26EF4444),
                fg = Color(0xFFF87171),
                border = Color(0x40EF4444),
                modifier = Modifier.weight(1f).testTag("pad_power_btn"),
                onClick = { onAction(RemoteActionKey.Power) }
            )
            ChassisKeyButton(
                label = "Back",
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                bg = themeColors.keyBg,
                fg = themeColors.keyText,
                border = themeColors.keyBorder,
                modifier = Modifier.weight(1f).testTag("pad_back_btn"),
                onClick = { onAction(RemoteActionKey.Back) }
            )
            ChassisKeyButton(
                label = "Home",
                icon = Icons.Default.Home,
                bg = themeColors.keyBg,
                fg = themeColors.keyText,
                border = themeColors.keyBorder,
                modifier = Modifier.weight(1f).testTag("pad_home_btn"),
                onClick = { onAction(RemoteActionKey.Home) }
            )
        }

        // Capacitive Swipe Surface
        var dragX = 0f
        var dragY = 0f
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
                .testTag("touchpad_surface")
                .pointerInput(Unit) {
                    detectTapGestures {
                        onGestureFeedback("Tap → Select (OK)")
                        onAction(RemoteActionKey.Select)
                    }
                }
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = {
                            dragX = 0f
                            dragY = 0f
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            dragX += dragAmount.x
                            dragY += dragAmount.y
                        },
                        onDragEnd = {
                            val threshold = 36f
                            if (abs(dragX) < threshold && abs(dragY) < threshold) {
                                onGestureFeedback("Tap → Select (OK)")
                                onAction(RemoteActionKey.Select)
                            } else if (abs(dragX) > abs(dragY)) {
                                if (dragX > 0) {
                                    onGestureFeedback("Swipe Right → Nav Right")
                                    onAction(RemoteActionKey.Right)
                                } else {
                                    onGestureFeedback("Swipe Left → Nav Left")
                                    onAction(RemoteActionKey.Left)
                                }
                            } else {
                                if (dragY > 0) {
                                    onGestureFeedback("Swipe Down → Nav Down")
                                    onAction(RemoteActionKey.Down)
                                } else {
                                    onGestureFeedback("Swipe Up → Nav Up")
                                    onAction(RemoteActionKey.Up)
                                }
                            }
                        }
                    )
                },
            shape = RoundedCornerShape(20.dp),
            color = themeColors.touchpadSurfaceBg,
            border = BorderStroke(1.dp, themeColors.keyBorder)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .border(1.dp, themeColors.headerBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "OK",
                        color = themeColors.mutedText,
                        fontFamily = MonoFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = gestureFeedback,
                    color = themeColors.titleText,
                    style = MaterialTheme.typography.labelMedium
                )
                Text(
                    text = "Swipe 4 directions · Tap to select",
                    color = themeColors.mutedText,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ChassisKeyButton(
                label = "Vol -",
                icon = Icons.AutoMirrored.Filled.VolumeDown,
                bg = themeColors.keyBg,
                fg = themeColors.keyText,
                border = themeColors.keyBorder,
                modifier = Modifier.weight(1f).testTag("pad_voldn_btn"),
                onClick = { onAction(RemoteActionKey.VolumeDown) }
            )
            ChassisKeyButton(
                label = if (device.state.playing) "Pause" else "Play",
                icon = if (device.state.playing) Icons.Default.Pause else Icons.Default.PlayArrow,
                bg = accent.color,
                fg = accent.contrastText,
                border = Color.White.copy(alpha = 0.25f),
                modifier = Modifier.weight(1f).testTag("pad_play_btn"),
                onClick = { onAction(RemoteActionKey.Play) }
            )
            ChassisKeyButton(
                label = "Vol +",
                icon = Icons.AutoMirrored.Filled.VolumeUp,
                bg = themeColors.keyBg,
                fg = themeColors.keyText,
                border = themeColors.keyBorder,
                modifier = Modifier.weight(1f).testTag("pad_volup_btn"),
                onClick = { onAction(RemoteActionKey.VolumeUp) }
            )
        }
    }
}

@Composable
private fun WidgetBlockRenderer(
    widget: RemoteWidgetItem,
    index: Int,
    totalCount: Int,
    device: SmartTvDevice,
    macros: List<RemoteMacro>,
    isCustomize: Boolean,
    isSelected: Boolean,
    themeColors: ChassisThemeColors,
    accent: ResolvedChassisAccent,
    onSelectWidget: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onRemove: () -> Unit,
    onDispatchAction: (RemoteActionKey, String?, String?) -> Unit
) {
    val wrapperModifier = if (isCustomize) {
        Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (isSelected) accent.softBg else Color.Transparent)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) accent.color else themeColors.mutedText.copy(alpha = 0.35f),
                shape = RoundedCornerShape(14.dp)
            )
            .padding(4.dp)
    } else {
        Modifier
    }

    fun handleTap(action: RemoteActionKey?, label: String? = null, macroId: String? = null) {
        if (isCustomize) {
            onSelectWidget()
        } else if (action != null) {
            onDispatchAction(action, label, macroId)
        }
    }

    Box(modifier = wrapperModifier) {
        when (widget.type) {
            RemoteBlockType.DPAD -> {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(196.dp)
                            .clip(CircleShape)
                            .background(themeColors.dpadWellBg)
                            .border(1.dp, themeColors.dpadWellBorder, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        IconButton(
                            onClick = { handleTap(RemoteActionKey.Up) },
                            modifier = Modifier.align(Alignment.TopCenter).padding(top = 6.dp).size(48.dp).testTag("dpad_up")
                        ) {
                            Icon(Icons.Default.KeyboardArrowUp, "Navigate Up", tint = themeColors.dpadWellIcon)
                        }
                        IconButton(
                            onClick = { handleTap(RemoteActionKey.Down) },
                            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 6.dp).size(48.dp).testTag("dpad_down")
                        ) {
                            Icon(Icons.Default.KeyboardArrowDown, "Navigate Down", tint = themeColors.dpadWellIcon)
                        }
                        IconButton(
                            onClick = { handleTap(RemoteActionKey.Left) },
                            modifier = Modifier.align(Alignment.CenterStart).padding(start = 6.dp).size(48.dp).testTag("dpad_left")
                        ) {
                            Icon(Icons.Default.KeyboardArrowLeft, "Navigate Left", tint = themeColors.dpadWellIcon)
                        }
                        IconButton(
                            onClick = { handleTap(RemoteActionKey.Right) },
                            modifier = Modifier.align(Alignment.CenterEnd).padding(end = 6.dp).size(48.dp).testTag("dpad_right")
                        ) {
                            Icon(Icons.Default.KeyboardArrowRight, "Navigate Right", tint = themeColors.dpadWellIcon)
                        }
                        Surface(
                            modifier = Modifier
                                .size(74.dp)
                                .testTag("dpad_ok")
                                .clickable { handleTap(RemoteActionKey.Select) },
                            shape = CircleShape,
                            color = accent.color,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                            shadowElevation = 4.dp
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "OK",
                                    color = accent.contrastText,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            RemoteBlockType.ROCKERS -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Volume Rocker
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        color = themeColors.keyBg,
                        border = BorderStroke(1.dp, themeColors.keyBorder)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 46.dp)
                                    .testTag("rocker_vol_up")
                                    .clickable { handleTap(RemoteActionKey.VolumeUp) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Add, "Volume Up", tint = themeColors.keyText, modifier = Modifier.size(18.dp))
                            }
                            Text(
                                text = "VOL",
                                color = themeColors.mutedText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(0.5.dp, themeColors.headerBorder)
                                    .padding(vertical = 3.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 46.dp)
                                    .testTag("rocker_vol_down")
                                    .clickable { handleTap(RemoteActionKey.VolumeDown) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text("−", color = themeColors.keyText, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // Center Mute + 10s Replay
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ChassisKeyButton(
                            label = "Mute",
                            icon = Icons.AutoMirrored.Filled.VolumeOff,
                            bg = themeColors.keyBg,
                            fg = themeColors.keyText,
                            border = themeColors.keyBorder,
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 52.dp).testTag("rocker_mute"),
                            onClick = { handleTap(RemoteActionKey.VolumeMute) }
                        )
                        ChassisKeyButton(
                            label = "10s",
                            icon = Icons.Default.Replay10,
                            bg = themeColors.keyBg,
                            fg = themeColors.keyText,
                            border = themeColors.keyBorder,
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 52.dp).testTag("rocker_replay"),
                            onClick = { handleTap(RemoteActionKey.InstantReplay) }
                        )
                    }

                    // Channel Rocker
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        color = themeColors.keyBg,
                        border = BorderStroke(1.dp, themeColors.keyBorder)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 46.dp)
                                    .testTag("rocker_ch_up")
                                    .clickable { handleTap(RemoteActionKey.ChannelUp) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.KeyboardArrowUp, "Channel Up", tint = themeColors.keyText)
                            }
                            Text(
                                text = "CH",
                                color = themeColors.mutedText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(0.5.dp, themeColors.headerBorder)
                                    .padding(vertical = 3.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 46.dp)
                                    .testTag("rocker_ch_down")
                                    .clickable { handleTap(RemoteActionKey.ChannelDown) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.KeyboardArrowDown, "Channel Down", tint = themeColors.keyText)
                            }
                        }
                    }
                }
            }

            RemoteBlockType.TRANSPORT -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val items = listOf(
                        Triple(Icons.Default.Replay10, "Instant Replay", RemoteActionKey.InstantReplay),
                        Triple(Icons.Default.FastRewind, "Rewind", RemoteActionKey.Rev),
                        Triple(if (device.state.playing) Icons.Default.Pause else Icons.Default.PlayArrow, "Play or Pause", RemoteActionKey.Play),
                        Triple(Icons.Default.FastForward, "Fast Forward", RemoteActionKey.Fwd)
                    )
                    items.forEach { (icon, desc, action) ->
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("transport_${action.name.lowercase()}")
                                .clickable { handleTap(action) },
                            shape = RoundedCornerShape(12.dp),
                            color = themeColors.keyBg,
                            border = BorderStroke(1.dp, themeColors.keyBorder)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(icon, contentDescription = desc, tint = themeColors.keyText, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            RemoteBlockType.NUMPAD -> {
                val rows = listOf(
                    listOf("1" to RemoteActionKey.Num1, "2" to RemoteActionKey.Num2, "3" to RemoteActionKey.Num3),
                    listOf("4" to RemoteActionKey.Num4, "5" to RemoteActionKey.Num5, "6" to RemoteActionKey.Num6),
                    listOf("7" to RemoteActionKey.Num7, "8" to RemoteActionKey.Num8, "9" to RemoteActionKey.Num9),
                    listOf("Back" to RemoteActionKey.Back, "0" to RemoteActionKey.Num0, "Enter" to RemoteActionKey.Enter)
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    rows.forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            row.forEach { (lbl, act) ->
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 46.dp)
                                        .testTag("numpad_${lbl.lowercase()}")
                                        .clickable { handleTap(act) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = themeColors.keyBg,
                                    border = BorderStroke(1.dp, themeColors.keyBorder)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = lbl,
                                            color = themeColors.keyText,
                                            fontFamily = MonoFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            RemoteBlockType.APP_ROW -> {
                val appActions = widget.apps ?: listOf(
                    RemoteActionKey.AppNetflix,
                    RemoteActionKey.AppYouTube,
                    RemoteActionKey.AppPrime,
                    RemoteActionKey.AppDisney
                )
                val appRows = appActions.chunked(2)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    appRows.forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            pair.forEach { act ->
                                val meta = OnnCodeDatabase.smartTvApps.find { it.action == act }
                                if (meta != null) {
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 48.dp)
                                            .testTag("app_btn_${meta.id}")
                                            .clickable { handleTap(act) },
                                        shape = RoundedCornerShape(12.dp),
                                        color = themeColors.keyBg,
                                        border = BorderStroke(1.dp, themeColors.keyBorder)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = meta.name,
                                                color = themeColors.keyText,
                                                style = MaterialTheme.typography.labelLarge,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .size(10.dp)
                                                    .clip(RoundedCornerShape(3.dp))
                                                    .background(Color(meta.accentColorHex))
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            RemoteBlockType.BUTTON -> {
                val linkedMacro = widget.macroId?.let { id -> macros.find { it.id == id } }
                val label = linkedMacro?.name ?: widget.label
                val (bg, fg, border) = when (widget.accent) {
                    ButtonAccent.DANGER -> Triple(Color(0x26EF4444), Color(0xFFF87171), Color(0x40EF4444))
                    ButtonAccent.PRIMARY -> Triple(accent.color, accent.contrastText, Color.White.copy(alpha = 0.25f))
                    ButtonAccent.MUTED -> Triple(themeColors.mutedKeyBg, themeColors.mutedKeyText, themeColors.keyBorder)
                    ButtonAccent.STREAMING -> Triple(themeColors.streamingKeyBg, themeColors.streamingKeyText, themeColors.keyBorder)
                    ButtonAccent.DEFAULT -> Triple(themeColors.keyBg, themeColors.keyText, themeColors.keyBorder)
                }
                ChassisKeyButton(
                    label = label,
                    icon = iconForName(widget.iconName),
                    bg = bg,
                    fg = fg,
                    border = border,
                    modifier = Modifier.fillMaxWidth().testTag("remote_btn_${widget.id}"),
                    onClick = {
                        handleTap(
                            action = widget.action ?: if (linkedMacro != null) RemoteActionKey.MacroTrigger else RemoteActionKey.Home,
                            label = label,
                            macroId = widget.macroId
                        )
                    }
                )
            }
        }

        if (isCustomize) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xE618181B))
                    .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (index > 0) {
                    Icon(
                        Icons.Default.ArrowUpward,
                        contentDescription = "Move up",
                        tint = Color.White,
                        modifier = Modifier
                            .size(20.dp)
                            .clickable { onMoveUp() }
                            .padding(2.dp)
                    )
                }
                if (index < totalCount - 1) {
                    Icon(
                        Icons.Default.ArrowDownward,
                        contentDescription = "Move down",
                        tint = Color.White,
                        modifier = Modifier
                            .size(20.dp)
                            .clickable { onMoveDown() }
                            .padding(2.dp)
                    )
                }
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Remove ${widget.label}",
                    tint = Color(0xFFF87171),
                    modifier = Modifier
                        .size(20.dp)
                        .clickable { onRemove() }
                        .padding(2.dp)
                )
            }
        }
    }
}

@Composable
private fun ChassisKeyButton(
    label: String,
    icon: ImageVector,
    bg: Color,
    fg: Color,
    border: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = bg,
        border = BorderStroke(1.dp, border)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(5.dp))
            Text(
                text = label,
                color = fg,
                style = MaterialTheme.typography.labelLarge,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun iconForName(name: String?): ImageVector {
    return when (name) {
        "Power" -> Icons.Default.PowerSettingsNew
        "Home" -> Icons.Default.Home
        "VolumeX" -> Icons.AutoMirrored.Filled.VolumeOff
        "Volume1" -> Icons.AutoMirrored.Filled.VolumeDown
        "Volume2" -> Icons.AutoMirrored.Filled.VolumeUp
        "Monitor", "Tv" -> Icons.Default.Tv
        "ArrowLeft" -> Icons.AutoMirrored.Filled.ArrowBack
        "Asterisk" -> Icons.Default.MoreHoriz
        "Captions" -> Icons.Default.ClosedCaption
        "Moon" -> Icons.Default.NightsStay
        "Sliders" -> Icons.Default.Tune
        "Gamepad2" -> Icons.Default.Gamepad
        "Speaker" -> Icons.Default.Speaker
        "Play" -> Icons.Default.PlayArrow
        "RotateCcw" -> Icons.Default.Replay10
        "Search" -> Icons.Default.Search
        else -> Icons.Default.Bolt
    }
}
