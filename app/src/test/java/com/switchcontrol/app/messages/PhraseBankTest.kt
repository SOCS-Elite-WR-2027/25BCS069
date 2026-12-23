package com.switchcontrol.app.messages

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PhraseBankTest {

    @Test
    fun `groups include the standard categories`() {
        val categories = PhraseBank.groups().map { it.category }

        assertTrue(PhraseCategory.GREETINGS in categories)
        assertTrue(PhraseCategory.HELP in categories)
        assertTrue(PhraseCategory.EMERGENCY in categories)
        assertTrue(PhraseCategory.DAILY_NEEDS in categories)
        assertFalse(PhraseCategory.MY_PHRASES in categories)
    }

    @Test
    fun `custom phrases get their own group`() {
        val groups = PhraseBank.groups(setOf("More water."))

        assertEquals(PhraseCategory.MY_PHRASES, groups.last().category)
        assertEquals(listOf("More water."), groups.last().phrases)
    }

    @Test
    fun `flattened phrases keep the group order used by the scanner`() {
        val custom = setOf("A", "B")
        assertEquals(
            PhraseBank.groups(custom).flatMap { it.phrases },
            PhraseBank.all(custom)
        )
    }
}
