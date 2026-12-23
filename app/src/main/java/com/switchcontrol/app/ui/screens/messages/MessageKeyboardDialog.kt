package com.switchcontrol.app.ui.screens.messages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.window.Dialog
import com.switchcontrol.app.domain.model.AppSettings
import com.switchcontrol.app.messages.applyComposerKey
import com.switchcontrol.app.messages.composerActionKeys
import com.switchcontrol.app.messages.composerLetters
import com.switchcontrol.app.scanner.rememberSwitchScanner
import com.switchcontrol.app.ui.components.LargeActionButton
import com.switchcontrol.app.ui.components.ScanStatusBar
import com.switchcontrol.app.ui.theme.Elevation
import com.switchcontrol.app.ui.theme.Radius
import com.switchcontrol.app.ui.theme.Spacing

/**
 * On-screen keyboard driven entirely by the single-switch scanner. Letters are
 * laid out in a predictable A-Z grid of five columns so each key stays a large
 * target, with Shift, Space, Delete and Done below.
 */
@Composable
fun MessageKeyboardDialog(
    settings: AppSettings,
    text: String,
    onTextChange: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var shift by remember { mutableStateOf(false) }
    val keys = remember { composerLetters + composerActionKeys }

    fun press(key: String) {
        when (key) {
            "Shift" -> shift = !shift
            "Done" -> onDismiss()
            else -> {
                onTextChange(applyComposerKey(text, key, shift))
                if (shift && key != "Space" && key != "Delete") shift = false
            }
        }
    }

    val scanner = rememberSwitchScanner(
        itemCount = keys.size,
        enabled = true,
        settings = settings,
        labels = keys.map { key -> if (key == "Shift" && shift) "Shift on" else key },
        onSelect = { index -> keys.getOrNull(index)?.let(::press) }
    )

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(Radius.dialog),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = Elevation.dialog
        ) {
            Column(
                modifier = Modifier
                    .padding(Spacing.xl)
                    .verticalScroll(rememberScrollState())
            ) {
                Text("Message keyboard", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(Spacing.sm))
                Text(
                    text = text.ifBlank { "Message is empty" },
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (text.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant
                    else MaterialTheme.colorScheme.onSurface,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(Spacing.md))
                ScanStatusBar(scanner = scanner, labels = keys)
                Spacer(Modifier.height(Spacing.md))

                val rows = composerLetters.chunked(5) + listOf(composerActionKeys)
                var offset = 0
                rows.forEach { row ->
                    val start = offset
                    offset += row.size
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                    ) {
                        row.forEachIndexed { i, key ->
                            LargeActionButton(
                                index = start + i,
                                scanner = scanner,
                                label = when {
                                    key == "Shift" && shift -> "SHIFT"
                                    key.length == 1 && shift -> key.uppercase()
                                    else -> key
                                },
                                onClick = { press(key) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(5 - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                    Spacer(Modifier.height(Spacing.sm))
                }
            }
        }
    }
}
