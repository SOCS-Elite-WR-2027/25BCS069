package com.switchcontrol.app.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RouteTest {

    private val allRoutes = listOf(
        Route.Splash,
        Route.Onboarding,
        Route.Dashboard,
        Route.Calls,
        Route.Messages,
        Route.Media,
        Route.SmartHome,
        Route.Emergency,
        Route.Settings,
        Route.AccessibilitySetup,
        Route.SwitchConfig,
        Route.ScanControl,
        Route.ScanSpeed,
        Route.Appearance,
        Route.Help,
        Route.About
    )

    @Test
    fun `every destination has a unique path`() {
        assertEquals(allRoutes.size, allRoutes.map { it.path }.toSet().size)
    }

    @Test
    fun `paths are non blank and url safe`() {
        allRoutes.forEach { route ->
            assertTrue(route.path.isNotBlank())
            assertTrue(route.path.none { it == ' ' || it == '/' })
        }
    }
}
