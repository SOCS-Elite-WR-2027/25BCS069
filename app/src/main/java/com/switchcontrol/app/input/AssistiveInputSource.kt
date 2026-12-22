package com.switchcontrol.app.input

import kotlinx.coroutines.flow.StateFlow

/**
 * Integration point for specialised single-switch hardware.
 *
 * The phone has no way to sense breath or head taps by itself. A breath sensor
 * or head-tap device is usable only when it exposes itself as one of:
 *  - a HID keyboard over USB/Bluetooth (then it is already covered by
 *    [SwitchInputManager] and shows up as key events), or
 *  - an Android accessibility input that delivers key events, or
 *  - a vendor SDK with its own integration.
 *
 * Implement this interface for a vendor SDK and register it in
 * [InputSourceRegistry]; its commands are routed to the same scanner as every
 * other switch, so the rest of the app does not need to change.
 */
interface AssistiveInputSource {
    val id: String
    val label: String
    val isConnected: StateFlow<Boolean>

    /** Starts listening and forwards every activation to [onCommand]. */
    fun start(onCommand: (SwitchCommand) -> Unit)

    fun stop()
}

/** Registry for optional vendor input integrations. */
object InputSourceRegistry {

    private val sources = LinkedHashMap<String, AssistiveInputSource>()

    fun register(source: AssistiveInputSource) {
        sources[source.id] = source
    }

    fun unregister(id: String) {
        sources.remove(id)?.stop()
    }

    fun all(): List<AssistiveInputSource> = sources.values.toList()

    /**
     * A HID based breath/head-tap switch needs no vendor SDK: it is just a
     * keyboard. This helper describes that honestly in the UI.
     */
    fun hardwareNote(source: com.switchcontrol.app.domain.model.SwitchSource): String =
        if (source.requiresExternalHardware) {
            "This input requires compatible external hardware that presents itself as a keyboard/HID device. " +
                "Pair it in Android Bluetooth/USB settings, then press it here to test."
        } else {
            "Most switches present themselves as a keyboard. Press yours here to test it."
        }
}
