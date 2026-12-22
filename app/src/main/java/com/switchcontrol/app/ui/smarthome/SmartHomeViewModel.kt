package com.switchcontrol.app.ui.smarthome

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.switchcontrol.app.domain.model.AppSettings
import com.switchcontrol.app.smarthome.SmartDevice
import com.switchcontrol.app.smarthome.SmartHomeRepository
import com.switchcontrol.app.utils.ServiceLocator
import kotlinx.coroutines.launch

class SmartHomeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: SmartHomeRepository = ServiceLocator.smartHomeRepository

    val devices = repository.devices
    val status = repository.status
    val message = repository.message

    fun refresh(settings: AppSettings) {
        viewModelScope.launch { repository.refresh(settings) }
    }

    fun toggle(device: SmartDevice, settings: AppSettings) {
        viewModelScope.launch { repository.toggle(device, settings) }
    }

    fun clearMessage() {
        repository.clearMessage()
    }
}
