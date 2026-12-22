package com.switchcontrol.app.ui.screens.messages

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContactPhone
import androidx.compose.material.icons.rounded.Send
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.switchcontrol.app.calls.Contact
import com.switchcontrol.app.domain.model.AppSettings
import com.switchcontrol.app.messages.SmsThread
import com.switchcontrol.app.scanner.rememberSwitchScanner
import com.switchcontrol.app.ui.components.AccessibleCard
import com.switchcontrol.app.ui.components.AccessibleTextField
import com.switchcontrol.app.ui.components.BigControlButton
import com.switchcontrol.app.ui.components.LargeActionButton
import com.switchcontrol.app.ui.components.ScanStatusBar
import com.switchcontrol.app.ui.components.ScreenScaffold
import com.switchcontrol.app.ui.components.SectionCard
import com.switchcontrol.app.ui.components.SwitchActionDialog
import com.switchcontrol.app.ui.contacts.ContactsViewModel
import com.switchcontrol.app.ui.messages.MessagesViewModel
import com.switchcontrol.app.utils.ServiceLocator

@Composable
fun MessagesScreen(
    settings: AppSettings,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val viewModel: MessagesViewModel = viewModel()
    val contactsViewModel: ContactsViewModel = viewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val contactsState by contactsViewModel.state.collectAsStateWithLifecycle()

    var showPicker by remember { mutableStateOf(false) }
    var showConfirm by remember { mutableStateOf(false) }

    val contactsPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { contactsViewModel.refresh() }
    val smsPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }
    val readSmsPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> if (granted) viewModel.loadThreads() }

    LifecycleResumeEffect(Unit) {
        contactsViewModel.refresh()
        onPauseOrDispose { }
    }

    val actions = remember(viewModel.presets) {
        buildList {
            add("Choose recipient")
            viewModel.presets.forEach { add(it) }
            add("Send message")
        }
    }

    val scanner = rememberSwitchScanner(
        itemCount = actions.size,
        enabled = settings.appScanningEnabled && !showPicker && !showConfirm,
        settings = settings,
        labels = actions,
        onSelect = { index ->
            when {
                index == 0 -> {
                    if (contactsState.permissionGranted) showPicker = true
                }

                index in 1..viewModel.presets.size -> viewModel.setText(viewModel.presets[index - 1])

                index == actions.lastIndex -> {
                    if (state.recipientNumber.isBlank()) {
                        if (contactsState.permissionGranted) showPicker = true
                    } else {
                        showConfirm = true
                    }
                }
            }
        }
    )

    ScreenScaffold(title = "Messages", onBack = onBack) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ScanStatusBar(scanner = scanner, labels = actions)
            }

            item {
                AccessibleCard(
                    index = 0,
                    scanner = scanner,
                    title = "Recipient",
                    subtitle = when {
                        state.recipientNumber.isNotBlank() ->
                            listOf(state.recipientName, state.recipientNumber)
                                .filter { it.isNotBlank() }.joinToString(" · ")

                        contactsState.permissionGranted -> "Choose from your contacts"
                        else -> "Allow contacts access, or type a number below"
                    },
                    icon = Icons.Rounded.ContactPhone,
                    onClick = { if (contactsState.permissionGranted) showPicker = true }
                )
            }

            item {
                SectionCard(title = "Or type a number", icon = Icons.Rounded.Chat) {
                    AccessibleTextField(
                        value = state.recipientNumber,
                        onValueChange = { viewModel.setRecipient(it) },
                        label = "Phone number",
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.Phone
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (!contactsState.permissionGranted) {
                            BigControlButton(
                                label = "Allow contacts",
                                onClick = { contactsPermission.launch(Manifest.permission.READ_CONTACTS) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (!ServiceLocator.messagesRepository.canSendSms()) {
                            BigControlButton(
                                label = "Allow SMS",
                                onClick = { smsPermission.launch(Manifest.permission.SEND_SMS) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            viewModel.presets.forEachIndexed { presetIndex, preset ->
                item(key = "preset_$presetIndex") {
                    AccessibleCard(
                        index = presetIndex + 1,
                        scanner = scanner,
                        title = if (state.text == preset) "✓ $preset" else preset,
                        subtitle = "Preset message",
                        icon = if (state.text == preset) Icons.Rounded.CheckCircle else Icons.Rounded.Chat,
                        onClick = { viewModel.setText(preset) }
                    )
                }
            }

            item {
                SectionCard(title = "Custom message", icon = Icons.Rounded.Send) {
                    AccessibleTextField(
                        value = state.text,
                        onValueChange = { viewModel.setText(it) },
                        label = "Message",
                        singleLine = false,
                        supportingText = "While typing, the switch key types normally instead of scanning."
                    )
                }
            }

            item {
                LargeActionButton(
                    index = actions.lastIndex,
                    scanner = scanner,
                    label = if (state.sending) "Sending…" else "Send message",
                    subtitle = "Asks for confirmation first",
                    icon = Icons.Rounded.Send,
                    enabled = !state.sending,
                    onClick = {
                        if (state.recipientNumber.isBlank()) {
                            if (contactsState.permissionGranted) showPicker = true
                        } else {
                            showConfirm = true
                        }
                    }
                )
            }

            if (state.result != null) {
                item {
                    SectionCard {
                        Text(state.result!!, style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(10.dp))
                        BigControlButton(
                            label = "Dismiss",
                            onClick = { viewModel.clearResult() },
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                SectionCard(
                    title = "Recent conversations",
                    subtitle = "Reads received SMS when allowed",
                    icon = Icons.Rounded.Chat
                ) {
                    if (state.loadingThreads) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.height(20.dp).width(20.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(10.dp))
                            Text("Reading messages…", style = MaterialTheme.typography.bodySmall)
                        }
                    } else if (state.threads.isEmpty()) {
                        BigControlButton(
                            label = "Show recent conversations",
                            onClick = { readSmsPermission.launch(Manifest.permission.READ_SMS) },
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        )
                    } else {
                        state.threads.take(5).forEach { thread ->
                            val contact = contactsState.contacts.firstOrNull {
                                com.switchcontrol.app.calls.ContactsRepository.normalizeNumber(it.number) ==
                                    com.switchcontrol.app.calls.ContactsRepository.normalizeNumber(thread.address)
                            }
                            ThreadRow(
                                thread = thread,
                                contact = contact,
                                onClick = {
                                    viewModel.setRecipient(thread.address, contact?.name.orEmpty())
                                }
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    "Sending uses Android's SMS APIs and only reports success when the network accepts the message. Without the SMS permission your messaging app is opened instead.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    if (showPicker) {
        val contacts = contactsState.contacts.take(12)
        val options = contacts.map { "${it.name} · ${it.number}" } + "Cancel"
        SwitchActionDialog(
            title = "Choose recipient",
            message = if (contacts.isEmpty()) "No contacts found. Type a number on the previous screen."
            else "Press your switch when the right contact is highlighted.",
            options = options,
            settings = settings,
            onDismiss = { showPicker = false },
            onSelect = { index ->
                showPicker = false
                contacts.getOrNull(index)?.let { contact: Contact ->
                    viewModel.setRecipient(contact.number, contact.name)
                }
            }
        )
    }

    if (showConfirm) {
        SwitchActionDialog(
            title = "Send this message?",
            message = "To ${state.recipientName.ifBlank { state.recipientNumber }}: \"${state.text}\"",
            options = listOf("Cancel", "Send"),
            settings = settings,
            onDismiss = { showConfirm = false },
            onSelect = { index ->
                showConfirm = false
                if (index == 1) viewModel.send()
            }
        )
    }
}

@Composable
private fun ThreadRow(thread: SmsThread, contact: Contact?, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        androidx.compose.material3.Icon(
            Icons.Rounded.Chat,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.width(12.dp))
        androidx.compose.foundation.layout.Column(Modifier.weight(1f)) {
            Text(contact?.name ?: thread.address, style = MaterialTheme.typography.titleSmall)
            Text(
                thread.lastMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}
