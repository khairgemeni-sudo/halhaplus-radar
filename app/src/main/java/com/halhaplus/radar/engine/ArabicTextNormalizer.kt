package com.halhaplus.radar.engine

object ArabicTextNormalizer {

    private val DIACRITICS_REGEX = Regex("[\\u0610-\\u061A\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u0640]")
    private val MULTI_WHITESPACE_REGEX = Regex("\\s+")

    fun normalize(input: String): String {
        if (input.isBlank()) return ""
        val withoutDiacritics = DIACRITICS_REGEX.replace(input, "")
        val normalized = buildString(withoutDiacritics.length) {
            for (ch in withoutDiacritics) {
                when (ch) {
                    'أ', 'إ', 'آ', 'ٱ' -> append('ا')
                    'ة' -> append('ه')
                    'ى' -> append('ي')
                    else -> append(ch.lowercaseChar())
                }
            }
        }
        return MULTI_WHITESPACE_REGEX.replace(normalized, " ").trim()
    }

    fun splitTerms(raw: String): List<String> {
        if (raw.isBlank()) return emptyList()
        return raw.split(',', '،', '\n', ';', '؛')
            .map { it.trim() }
            .filter { it.isNotEmpty() }
    }
}
