package com.switchcontrol.app

import android.app.Application
import com.switchcontrol.app.service.NotificationHelper
import com.switchcontrol.app.utils.ServiceLocator

class SwitchControlApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        ServiceLocator.init(this)
        NotificationHelper.ensureChannel(this)
    }
}
