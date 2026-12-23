package com.switchcontrol.app.ui.screens.smarthome

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Power
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.switchcontrol.app.domain.model.AppSettings
import com.switchcontrol.app.scanner.rememberSwitchScanner
import com.switchcontrol.app.smarthome.SmartDevice
import com.switchcontrol.app.smarthome.SmartHomeStatus
import com.switchcontrol.app.ui.components.AccessibleCard
import com.switchcontrol.app.ui.components.AccessibleTextField
import com.switchcontrol.app.ui.components.BigControlButton
import com.switchcontrol.app.ui.components.ScanStatusBar
import com.switchcontrol.app.ui.components.ScreenScaffold
import com.switchcontrol.app.ui.components.SectionCard
import com.switchcontrol.app.ui.components.SettingToggleRow
import com.switchcontrol.app.ui.components.StatusChip
import com.switchcontrol.app.ui.components.SwitchActionDialog
import com.switchcontrol.app.ui.settings.SettingsViewModel
import com.switchcontrol.app.ui.smarthome.SmartHomeViewModel
import com.switchcontrol.app.ui.theme.SuccessContainerLight
import com.switchcontrol.app.ui.theme.SuccessGreen
import com.switchcontrol.app.ui.theme.WarningAmber
import com.switchcontrol.app.ui.theme.WarningContainerLight

@Composable
fun SmartHomeScreen(
    settings: AppSettings,
    settingsViewModel: SettingsViewModel,
    onBack: () -> Unit
) {
    val viewModel: SmartHomeViewModel = viewModel()
    val devices by viewModel.devices.collectAsStateWithLifecycle()
    val status by viewModel.status.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()

    var url by remember(settings.smartHomeUrl) { mutableStateOf(settings.smartHomeUrl) }
    var token by remember(settings.smartHomeToken) { mutableStateOf(settings.smartHomeToken) }
    var demo by remember(settings.smartHomeDemoMode) { mutableStateOf(settings.smartHomeDemoMode) }
    var showConfig by remember { mutableStateOf(false) }
    var pendingDevice by remember { mutableStateOf<SmartDevice?>(null) }

    LifecycleResumeEffect(settings.smartHomeUrl, settings.smartHomeToken, settings.smartHomeDemoMode) {
        viewModel.refresh(settings)
        onPauseOrDispose { }
    }

    val scanner = rememberSwitchScanner(
        itemCount = devices.size,
        enabled = settings.appScanningEnabled && pendingDevice == null,
        settings = settings,
        labels = devices.map { it.name },
        onSelect = { index -> devices.getOrNull(index)?.let { pendingDevice = it } }
    )

    ScreenScaffold(title = "Smart home", onBack = onBack) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    when (val current = status) {
                        SmartHomeStatus.Demo -> StatusChip(
                            "Demo mode",
                            WarningContainerLight,
                            WarningAmber,
                            icon = Icons.Rounded.CloudOff
                        )

                        SmartHomeStatus.Connected -> StatusChip(
                            "Home Assistant",
                            SuccessContainerLight,
                            SuccessGreen,
                            icon = Icons.Rounded.CloudQueue
                        )

                        SmartHomeStatus.Loading -> StatusChip(
                            "Connecting…",
                            MaterialTheme.colorScheme.surfaceVariant,
                            MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        is SmartHomeStatus.Error -> StatusChip(
                            "Connection error",
                            MaterialTheme.colorScheme.errorContainer,
                            MaterialTheme.colorScheme.onErrorContainer,
                            icon = Icons.Rounded.CloudOff
                        )
                    }
                    if (demo) {
                        Text(
                            "Devices are simulated",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (message != null) {
                item {
                    SectionCard {
                        Text(message!!, style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(10.dp))
                        BigControlButton(
                            label = "Dismiss",
                            onClick = { viewModel.clearMessage() },
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (devices.isNotEmpty()) {
                item {
                    SectionCard(title = "Overview", icon = Icons.Rounded.Home) {
                        Text(
                            "${devices.size} devices · ${devices.count { it.isOn }} on",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            listOf("light" to "lights", "fan" to "fans", "climate" to "climate", "switch" to "plugs")
                                .joinToString(" · ") { (domain, label) ->
                                    "${devices.count { it.domain == domain }} $label"
                                },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            if (status == SmartHomeStatus.Demo) {
                                "All devices are simulated; no real home is controlled."
                            } else {
                                "Devices come from your Home Assistant server."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                item { ScanStatusBar(scanner = scanner, labels = devices.map { it.name }) }

                itemsIndexed(devices, key = { _, device -> device.entityId }) { index, device ->
                    AccessibleCard(
                        index = index,
                        scanner = scanner,
                        title = device.name,
                        subtitle = buildString {
                            append(if (device.simulated) "Simulated" else "Home Assistant")
                            append(" · ")
                            append(deviceTypeLabel(device.domain))
                            append(" · ")
                            append(device.state)
                        },
                        icon = iconFor(device),
                        onClick = { pendingDevice = device },
                        highlightedColor = if (device.isOn) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.primaryContainer
                        }
                    )
                }
            } else {
                item {
                    SectionCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (status == SmartHomeStatus.Loading) {
                                CircularProgressIndicator(modifier = Modifier.height(22.dp).padding(end = 10.dp), strokeWidth = 2.dp)
                            }
                            Text(
                                when (val current = status) {
                                    is SmartHomeStatus.Error -> current.message
                                    SmartHomeStatus.Loading -> "Contacting Home Assistant…"
                                    else -> "No devices yet. Press refresh."
                                },
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        BigControlButton(
                            label = "Refresh devices",
                            icon = Icons.Rounded.Refresh,
                            onClick = { viewModel.refresh(settings) }
                        )
                    }
                }
            }

            item {
                SectionCard(
                    title = "Connection",
                    subtitle = if (settings.smartHomeDemoMode) "Demo mode is on"
                    else if (settings.smartHomeUrl.isBlank()) "Not configured"
                    else settings.smartHomeUrl,
                    icon = Icons.Rounded.Settings
                ) {
                    SettingToggleRow(
                        title = "Demo mode",
                        checked = demo,
                        onCheckedChange = { demo = it },
                        description = "Simulated devices, nothing is sent to a real home"
                    )
                    Spacer(Modifier.height(8.dp))
                    BigControlButton(
                        label = if (showConfig) "Hide connection settings" else "Configure Home Assistant",
                        onClick = { showConfig = !showConfig },
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                    if (showConfig) {
                        Spacer(Modifier.height(14.dp))
                        AccessibleTextField(
                            value = url,
                            onValueChange = { url = it },
                            label = "Home Assistant address",
                            placeholder = "https://homeassistant.local:8123",
                            keyboardType = KeyboardType.Uri,
                            supportingText = "Use https whenever the server is reachable outside your home."
                        )
                        Spacer(Modifier.height(10.dp))
                        AccessibleTextField(
                            value = token,
                            onValueChange = { token = it },
                            label = "Long-lived access token",
                            password = true,
                            supportingText = "Create it in Home Assistant: Profile → Security. Stored only in this app's private storage."
                        )
                        Spacer(Modifier.height(12.dp))
                        BigControlButton(
                            label = "Save connection",
                            onClick = {
                                settingsViewModel.update {
                                    it.copy(
                                        smartHomeUrl = url.trim(),
                                        smartHomeToken = token.trim(),
                                        smartHomeDemoMode = demo
                                    )
                                }
                            }
                        )
                    }
                }
            }

            item {
                Text(
                    "Home Assistant integration uses its REST API directly from this phone. The token is kept in app-private DataStore; use a restricted, revocable token and HTTPS. Demo cards are clearly marked and never claim a real device changed.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    val device = pendingDevice
    if (device != null) {
        SwitchActionDialog(
            title = "${if (device.isOn) "Turn off" else "Turn on"} ${device.name}?",
            message = if (device.simulated) {
                "Simulated device - no real home is changed."
            } else {
                "This is sent to your Home Assistant server."
            },
            options = listOf("Cancel", if (device.isOn) "Turn off" else "Turn on"),
            settings = settings,
            onDismiss = { pendingDevice = null },
            onSelect = { index ->
                pendingDevice = null
                if (index == 1) viewModel.toggle(device, settings)
            }
        )
    }
}

private fun iconFor(device: SmartDevice) = when (device.domain) {
    "light" -> Icons.Rounded.Lightbulb
    "fan" -> Icons.Rounded.Air
    "climate" -> Icons.Rounded.AcUnit
    "switch" -> Icons.Rounded.Power
    else -> Icons.Rounded.Home
}

private fun deviceTypeLabel(domain: String): String = when (domain) {
    "light" -> "Light"
    "fan" -> "Fan"
    "climate" -> "Climate"
    "switch", "input_boolean" -> "Plug"
    else -> "Device"
}
