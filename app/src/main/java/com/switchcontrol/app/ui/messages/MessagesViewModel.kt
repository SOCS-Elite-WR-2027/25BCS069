package com.switchcontrol.app.ui.messages

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.switchcontrol.app.messages.SendResult
import com.switchcontrol.app.messages.SmsThread
import com.switchcontrol.app.utils.ServiceLocator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MessagesUiState(
    val recipientNumber: String = "",
    val recipientName: String = "",
    val text: String = "",
    val threads: List<SmsThread> = emptyList(),
    val sending: Boolean = false,
    val loadingThreads: Boolean = false,
    val result: String? = null
)

class MessagesViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ServiceLocator.messagesRepository
    val presets: List<String> = repository.presets

    private val _state = MutableStateFlow(MessagesUiState(text = presets.first()))
    val state: StateFlow<MessagesUiState> = _state.asStateFlow()

    fun setRecipient(number: String, name: String = "") {
        _state.update { it.copy(recipientNumber = number, recipientName = name) }
    }

    fun setText(text: String) {
        _state.update { it.copy(text = text) }
    }

    fun clearResult() {
        _state.update { it.copy(result = null) }
    }

    fun send() {
        val snapshot = _state.value
        if (snapshot.sending) return
        viewModelScope.launch {
            _state.update { it.copy(sending = true, result = null) }
            val outcome = repository.send(snapshot.recipientNumber, snapshot.text)
            val message = when (outcome) {
                SendResult.Submitted ->
                    "Message submitted to the mobile network. Delivery depends on your carrier and signal."

                SendResult.OpenedMessagingApp ->
                    "Opened your messaging app with the message ready. Press send there to deliver it."

                is SendResult.Failed -> outcome.message
            }
            _state.update { it.copy(sending = false, result = message) }
        }
    }

    fun loadThreads() {
        viewModelScope.launch {
            _state.update { it.copy(loadingThreads = true, result = null) }
            val threads = runCatching { repository.loadRecentThreads() }.getOrDefault(emptyList())
            _state.update {
                it.copy(
                    loadingThreads = false,
                    threads = threads,
                    result = if (threads.isEmpty()) {
                        "No conversations could be read. Reading SMS may require granting permission or being the default messaging app."
                    } else {
                        null
                    }
                )
            }
        }
    }
}
