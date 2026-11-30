package com.omnicast.remote.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SettingsInputAntenna
import androidx.compose.material.icons.filled.Tv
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.omnicast.remote.data.OnnCodeDatabase
import com.omnicast.remote.model.OnnCodeBank
import com.omnicast.remote.model.OnnSeries
import com.omnicast.remote.model.OnnTvModel
import com.omnicast.remote.model.RemoteActionKey
import com.omnicast.remote.ui.theme.EmeraldLive
import com.omnicast.remote.ui.theme.MonoFontFamily
import com.omnicast.remote.ui.theme.SignalOrange
import com.omnicast.remote.viewmodel.OmniCastUiState
import com.omnicast.remote.viewmodel.OmniCastViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnnCodesScreen(
    uiState: OmniCastUiState,
    viewModel: OmniCastViewModel,
    onNavigateToRemote: () -> Unit,
    modifier: Modifier = Modifier
) {
    var search by remember { mutableStateOf("") }
    var selectedSeries by remember { mutableStateOf<OnnSeries?>(null) }
    var expandedBankId by remember { mutableStateOf<String?>(uiState.activeDevice.codeBankId) }

    val filteredBanks = remember(search, selectedSeries) {
        val q = search.trim().lowercase()
        OnnCodeDatabase.codeBanks.filter { bank ->
            val matchesSeries = selectedSeries == null || bank.series == selectedSeries
            val matchesSearch = q.isEmpty() ||
                bank.name.lowercase().contains(q) ||
                bank.description.lowercase().contains(q) ||
                bank.fourDigitCodes.any { it.contains(q) } ||
                bank.fiveDigitCodes.any { it.contains(q) } ||
                bank.customCode.lowercase().contains(q)
            matchesSeries && matchesSearch
        }
    }

    val filteredModels = remember(search, selectedSeries) {
        val q = search.trim().lowercase()
        OnnCodeDatabase.models.filter { m ->
            val matchesSeries = selectedSeries == null || m.series == selectedSeries
            val matchesSearch = q.isEmpty() ||
                m.modelNumber.lowercase().contains(q) ||
                m.name.lowercase().contains(q) ||
                m.primaryFourDigit.contains(q) ||
                m.primaryFiveDigit.contains(q)
            matchesSeries && matchesSearch
        }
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
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Book, contentDescription = null, tint = SignalOrange)
                        Text("Onn. Brand Preprogrammed Code Directory", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        text = "Complete 4-digit, 5-digit, NEC IR, Roku ECP, Vizio SmartCast, and Google TV keycodes for all Onn. Smart TVs. Active target: ${uiState.activeDevice.name}.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        placeholder = { Text("Search model (e.g. 55S4V1, 100012586, 1758, 1756)...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onn_search_input")
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChipSurface(
                            label = "All Series",
                            selected = selectedSeries == null,
                            onClick = { selectedSeries = null },
                            testTag = "series_chip_all"
                        )
                        OnnSeries.entries.forEach { series ->
                            FilterChipSurface(
                                label = series.label,
                                selected = selectedSeries == series,
                                onClick = { selectedSeries = series },
                                testTag = "series_chip_${series.name}"
                            )
                        }
                    }
                }
            }
        }

        items(filteredBanks, key = { it.id }) { bank ->
            CodeBankCard(
                bank = bank,
                isBound = uiState.activeDevice.codeBankId == bank.id,
                isExpanded = expandedBankId == bank.id,
                activeDeviceName = uiState.activeDevice.name,
                onToggleExpand = {
                    expandedBankId = if (expandedBankId == bank.id) null else bank.id
                },
                onBindToDevice = {
                    viewModel.assignCodeBank(uiState.activeDevice.id, bank.id)
                },
                onTestAction = { action, label ->
                    viewModel.dispatchRemoteAction(
                        action = action,
                        customLabel = "Code Test (${bank.fourDigitCodes.first()}): $label",
                        overrideCodeBankId = bank.id
                    )
                }
            )
        }

        item {
            Surface(
                modifier = Modifier.widthIn(max = 880.dp).fillMaxWidth(),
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
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Tv, contentDescription = null, tint = SignalOrange, modifier = Modifier.size(18.dp))
                            Text("Onn. TV & Streaming Model Lookup", style = MaterialTheme.typography.titleSmall)
                        }
                        Text(
                            text = "${filteredModels.size} models",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    filteredModels.forEach { model ->
                        ModelLookupRow(
                            model = model,
                            onApplyCode = {
                                viewModel.assignCodeBank(uiState.activeDevice.id, model.codeBankId)
                                onNavigateToRemote()
                            }
                        )
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun FilterChipSurface(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        modifier = Modifier
            .defaultMinSize(minHeight = 40.dp)
            .testTag(testTag)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = if (selected) SignalOrange else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, if (selected) SignalOrange else MaterialTheme.colorScheme.outline)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CodeBankCard(
    bank: OnnCodeBank,
    isBound: Boolean,
    isExpanded: Boolean,
    activeDeviceName: String,
    onToggleExpand: () -> Unit,
    onBindToDevice: () -> Unit,
    onTestAction: (RemoteActionKey, String) -> Unit
) {
    Surface(
        modifier = Modifier.widthIn(max = 880.dp).fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (isBound) SignalOrange.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = bank.series.label,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Text(
                            text = "${bank.protocol.wireId} · :${bank.defaultPort}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(bank.name, style = MaterialTheme.typography.titleMedium)
                    Text(bank.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                Spacer(Modifier.width(10.dp))

                Button(
                    onClick = onBindToDevice,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isBound) EmeraldLive else SignalOrange,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 44.dp)
                        .testTag("bind_bank_${bank.id}")
                ) {
                    if (isBound) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Active")
                    } else {
                        Text("Bind to TV")
                    }
                }
            }

            // 4-Digit / 5-Digit / NEC Header summary
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CodeSummaryBox(
                    title = "4-Digit Universal",
                    value = bank.fourDigitCodes.joinToString("  "),
                    modifier = Modifier.weight(1f)
                )
                CodeSummaryBox(
                    title = "5-Digit Setup",
                    value = bank.fiveDigitCodes.joinToString("  "),
                    modifier = Modifier.weight(1f)
                )
                CodeSummaryBox(
                    title = "NEC Header",
                    value = "${bank.customCode} (${bank.irProtocol})",
                    modifier = Modifier.weight(1f)
                )
            }

            // Test Actions + Expand Matrix
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { onTestAction(RemoteActionKey.Power, "Power") },
                    modifier = Modifier.defaultMinSize(minHeight = 42.dp).testTag("test_power_${bank.id}")
                ) {
                    Icon(Icons.Default.SettingsInputAntenna, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Test Power")
                }
                OutlinedButton(
                    onClick = { onTestAction(RemoteActionKey.VolumeUp, "Vol +") },
                    modifier = Modifier.defaultMinSize(minHeight = 42.dp)
                ) {
                    Text("Test Vol +")
                }
                OutlinedButton(
                    onClick = { onTestAction(RemoteActionKey.VolumeMute, "Mute") },
                    modifier = Modifier.defaultMinSize(minHeight = 42.dp)
                ) {
                    Text("Test Mute")
                }
                OutlinedButton(
                    onClick = onToggleExpand,
                    modifier = Modifier.defaultMinSize(minHeight = 42.dp).testTag("expand_matrix_${bank.id}")
                ) {
                    Text(if (isExpanded) "Hide Keymap" else "Keymap Matrix")
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            if (isBound) {
                Text(
                    text = "Currently bound to $activeDeviceName",
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldLive
                )
            }

            if (isExpanded) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text("Function", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1.2f))
                        Text("ECP / Android", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1.2f))
                        Text("NEC / SmartCast", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                    }
                    bank.commands.entries.take(18).forEach { (act, entry) ->
                        val def = OnnCodeDatabase.baseCommands[act]
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onTestAction(act, def?.label ?: act.name) }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = def?.label ?: act.name,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.weight(1.2f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = entry.ecpKey,
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1.2f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = entry.vizioKey?.let { "CS ${it.codeset}:${it.code}" } ?: entry.necHex,
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                color = SignalOrange,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun CodeSummaryBox(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(value, style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily), maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun ModelLookupRow(
    model: OnnTvModel,
    onApplyCode: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = model.modelNumber,
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                        color = SignalOrange
                    )
                    Text(
                        text = "${model.screenSize} · ${model.yearRange}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(model.name, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(
                    text = "4-Digit: ${model.primaryFourDigit}   ·   5-Digit: ${model.primaryFiveDigit}   ·   ${if (model.wifiCapable) "Wi-Fi + IR" else "IR Bridge"}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(8.dp))
            OutlinedButton(
                onClick = onApplyCode,
                modifier = Modifier
                    .defaultMinSize(minHeight = 42.dp)
                    .testTag("apply_model_${model.modelNumber}")
            ) {
                Text("Apply Code")
            }
        }
    }
}
