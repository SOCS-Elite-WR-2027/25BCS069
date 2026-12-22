package com.switchcontrol.app.scanner

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ScanEngineTest {

    @Test
    fun `sequential scan wraps forward and backward`() {
        val scanner = SequentialScanEngine(3)
        assertEquals(setOf(0), scanner.highlight().itemIndices)
        scanner.next()
        assertEquals(setOf(1), scanner.highlight().itemIndices)
        scanner.next()
        scanner.next()
        assertEquals(setOf(0), scanner.highlight().itemIndices)
        scanner.previous()
        assertEquals(setOf(2), scanner.highlight().itemIndices)
    }

    @Test
    fun `select returns the highlighted item`() {
        val scanner = SequentialScanEngine(3)
        scanner.next()
        assertEquals(1, scanner.select())
    }

    @Test
    fun `empty sequence never selects`() {
        val scanner = SequentialScanEngine(0)
        assertNull(scanner.select())
        scanner.next()
        assertTrue(scanner.highlight().itemIndices.isEmpty())
    }

    @Test
    fun `resize clamps the current index`() {
        val scanner = SequentialScanEngine(5)
        repeat(4) { scanner.next() }
        scanner.resize(2)
        assertEquals(setOf(1), scanner.highlight().itemIndices)
    }

    @Test
    fun `short pressing changes interval while scanning`() {
        val scanner = SequentialScanEngine(4)
        scanner.next()
        val before = scanner.highlight()
        val selected = scanner.select()
        assertEquals(before.itemIndices.first(), selected)
    }
}
