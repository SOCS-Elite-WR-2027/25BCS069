package com.switchcontrol.app.smarthome

import com.switchcontrol.app.domain.model.AppSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Connection state of the smart-home dashboard. */
sealed interface SmartHomeStatus {
    data object Demo : SmartHomeStatus
    data object Loading : SmartHomeStatus
    data object Connected : SmartHomeStatus
    data class Error(val message: String) : SmartHomeStatus
}

/**
 * Owns the smart-home device list. In demo mode (the default, and whenever no
 * server is configured) devices are simulated and every card is labelled as
 * such. With a configured Home Assistant server the list comes from its REST
 * API and a failed call clears the list instead of showing stale fake state.
 */
class SmartHomeRepository {

    private var demoDevices = listOf(
        SmartDevice("light.living_room", "Living room light", "light", "on", simulated = true),
        SmartDevice("light.bedroom", "Bedroom light", "light", "off", simulated = true),
        SmartDevice("fan.ceiling", "Ceiling fan", "fan", "off", simulated = true),
        SmartDevice("climate.ac", "Air conditioner", "climate", "off", simulated = true),
        SmartDevice("switch.smart_plug", "Smart plug", "switch", "on", simulated = true)
    )

    private val _devices = MutableStateFlow(demoDevices)
    val devices: StateFlow<List<SmartDevice>> = _devices.asStateFlow()

    private val _status = MutableStateFlow<SmartHomeStatus>(SmartHomeStatus.Demo)
    val status: StateFlow<SmartHomeStatus> = _status.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun isConfigured(settings: AppSettings): Boolean =
        settings.smartHomeUrl.isNotBlank() && settings.smartHomeToken.isNotBlank()

    suspend fun refresh(settings: AppSettings) {
        if (settings.smartHomeDemoMode || !isConfigured(settings)) {
            _devices.value = demoDevices
            _status.value = SmartHomeStatus.Demo
            return
        }
        _status.value = SmartHomeStatus.Loading
        val client = HomeAssistantClient(settings.smartHomeUrl, settings.smartHomeToken)
        client.fetchDevices()
            .onSuccess { fetched ->
                _devices.value = fetched
                _status.value = SmartHomeStatus.Connected
            }
            .onFailure { error ->
                _devices.value = emptyList()
                _status.value = SmartHomeStatus.Error(error.message ?: "Could not reach Home Assistant.")
            }
    }

    /** Toggles [device]; only claims success when the real call succeeded. */
    suspend fun toggle(device: SmartDevice, settings: AppSettings) {
        if (device.simulated) {
            demoDevices = demoDevices.map {
                if (it.entityId == device.entityId) {
                    it.copy(state = if (it.isOn) "off" else "on")
                } else {
                    it
                }
            }
            _devices.value = demoDevices
            _message.value = "Demo mode: \"${device.name}\" is simulated, nothing was sent to a real device."
            return
        }
        val client = HomeAssistantClient(settings.smartHomeUrl, settings.smartHomeToken)
        val service = HomeAssistantClient.serviceFor(device.domain, !device.isOn)
        client.callService(device.domain, service, device.entityId)
            .onSuccess {
                refresh(settings)
                _message.value = "${device.name}: ${if (device.isOn) "turning off" else "turning on"} sent to Home Assistant."
            }
            .onFailure { error ->
                _message.value = "Could not control ${device.name}: ${error.message}"
            }
    }

    fun clearMessage() {
        _message.value = null
    }
}
