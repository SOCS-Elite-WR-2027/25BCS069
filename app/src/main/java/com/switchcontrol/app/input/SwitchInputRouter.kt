package com.switchcontrol.app.input

import android.os.SystemClock
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Process-wide bus between switch input (accessibility key filter or the app
 * itself) and every scanning engine. Every input path funnels through here so
 * there is exactly one switch, no matter where the key event came from.
 */
object SwitchInputRouter {

    private val _commands = MutableSharedFlow<SwitchCommand>(
        extraBufferCapacity = 16,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val commands: SharedFlow<SwitchCommand> = _commands.asSharedFlow()

    private val _lastInput = MutableStateFlow<InputActivity?>(null)
    val lastInput: StateFlow<InputActivity?> = _lastInput.asStateFlow()

    private val activeScanners = java.util.concurrent.atomic.AtomicInteger(0)

    /**
     * True while a screen in the app runs its own scanning. The accessibility
     * service's global scanner checks this so one press is never handled twice.
     */
    val inAppScanActive: Boolean
        get() = activeScanners.get() > 0

    /** Registers a screen scanner; invoke the returned function when it leaves. */
    fun registerInAppScanner(): () -> Unit {
        activeScanners.incrementAndGet()
        return { activeScanners.updateAndGet { count -> (count - 1).coerceAtLeast(0) } }
    }

    fun emit(command: SwitchCommand) {
        _commands.tryEmit(command)
    }

    fun reportHardwareInput(sourceLabel: String, keyLabel: String) {
        _lastInput.value = InputActivity(
            sourceLabel = sourceLabel,
            keyLabel = keyLabel,
            atElapsedRealtime = SystemClock.elapsedRealtime()
        )
    }
}

/**
 * While the user is assigning a key in Switch Configuration the global switch
 * handler must not consume the key press, otherwise it could never be captured.
 */
object SwitchInputGate {
    @Volatile
    var captureSuspended: Boolean = false

    /**
     * True while a text field has focus. The switch key (often Space/Enter)
     * must reach the field so the user can actually type; scanning resumes
     * when the field loses focus.
     */
    @Volatile
    var textEntryActive: Boolean = false
}
