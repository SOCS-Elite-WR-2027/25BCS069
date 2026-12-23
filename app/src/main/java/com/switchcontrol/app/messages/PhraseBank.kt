package com.switchcontrol.app.messages

/** Categories used to group quick phrases. */
enum class PhraseCategory(val label: String) {
    GREETINGS("Greetings"),
    HELP("Help"),
    EMERGENCY("Emergency"),
    DAILY_NEEDS("Daily needs"),
    MY_PHRASES("My phrases")
}

data class PhraseGroup(
    val category: PhraseCategory,
    val phrases: List<String>
)

/**
 * Frequently used communication phrases, grouped so a single-switch user can
 * reach the right kind of sentence quickly. Custom phrases saved by the user
 * appear in their own group.
 */
/** Bounds that keep user-entered text from growing without limit. */
object TextLimits {
    const val MAX_DISPLAY_NAME = 60
    const val MAX_PHRASES = 50
    const val MAX_PHRASE_LENGTH = 200
}

object PhraseBank {

    val defaults: Map<PhraseCategory, List<String>> = linkedMapOf(
        PhraseCategory.GREETINGS to listOf(
            "Hello.",
            "Good morning.",
            "Thank you.",
            "Goodbye."
        ),
        PhraseCategory.HELP to listOf(
            "I need help.",
            "Please call me.",
            "I don't understand.",
            "Can you help me?"
        ),
        PhraseCategory.EMERGENCY to listOf(
            "I need medical help.",
            "Call 112.",
            "I am not safe."
        ),
        PhraseCategory.DAILY_NEEDS to listOf(
            "I am hungry.",
            "I am thirsty.",
            "I need the toilet.",
            "I am tired.",
            "Please turn off the light."
        )
    )

    fun groups(custom: Set<String> = emptySet()): List<PhraseGroup> = buildList {
        defaults.forEach { (category, phrases) -> add(PhraseGroup(category, phrases)) }
        val safeCustom = sanitize(custom)
        if (safeCustom.isNotEmpty()) {
            add(PhraseGroup(PhraseCategory.MY_PHRASES, safeCustom))
        }
    }

    /** Trims, drops blanks and enforces the storage limits. */
    fun sanitize(custom: Set<String>): List<String> =
        custom.asSequence()
            .map { it.trim().take(TextLimits.MAX_PHRASE_LENGTH) }
            .filter { it.isNotEmpty() }
            .distinct()
            .take(TextLimits.MAX_PHRASES)
            .sorted()
            .toList()

    /** Flattened phrase list; the index is the order used by the scanner. */
    fun all(custom: Set<String> = emptySet()): List<String> =
        groups(custom).flatMap { it.phrases }
}
