package com.switchcontrol.app.utils

import org.junit.Assert.assertEquals
import org.junit.Test

class FormattersTest {

    @Test
    fun `whole seconds are shown without decimals`() {
        assertEquals("1 s", formatSeconds(1_000))
        assertEquals("2 s", formatSeconds(2_000))
        assertEquals("5 s", formatSeconds(5_000))
    }

    @Test
    fun `partial seconds keep one decimal`() {
        assertEquals("1.5 s", formatSeconds(1_500))
        assertEquals("0.5 s", formatSeconds(500))
    }
}
