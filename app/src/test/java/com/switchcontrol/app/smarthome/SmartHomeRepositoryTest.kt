package com.switchcontrol.app.smarthome

import com.switchcontrol.app.domain.model.AppSettings
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SmartHomeRepositoryTest {

    @Test
    fun `demo refresh exposes labelled simulated devices`() = runTest {
        val repository = SmartHomeRepository()

        repository.refresh(AppSettings(smartHomeDemoMode = true))

        assertEquals(SmartHomeStatus.Demo, repository.status.value)
        assertTrue(repository.devices.value.isNotEmpty())
        assertTrue(repository.devices.value.all { it.simulated })
    }

    @Test
    fun `toggling a simulated device flips its state and says so`() = runTest {
        val repository = SmartHomeRepository()
        repository.refresh(AppSettings(smartHomeDemoMode = true))
        val light = repository.devices.value.first { it.domain == "light" }
        val wasOn = light.isOn

        repository.toggle(light, AppSettings(smartHomeDemoMode = true))

        val updated = repository.devices.value.first { it.entityId == light.entityId }
        assertEquals(!wasOn, updated.isOn)
        assertTrue(repository.message.value.orEmpty().contains("simulated"))
    }
}
