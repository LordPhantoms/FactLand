package com.example.util

object PersianTextNormalizer {
    private val DIACRITICS_REGEX = Regex("[\u064B-\u065F\u0670\u06D6-\u06ED\u0640]")
    private val WHITESPACE_REGEX = Regex("\\s+")

    /**
     * Normalizes Persian and Arabic text for offline search:
     * - Unifies Arabic Yeh (ي, ى) to Persian Yeh (ی)
     * - Unifies Arabic Kaf (ك) to Persian Kaf (ک)
     * - Unifies Alef variants (أ, إ, آ, ٱ) -> ا for forgiving search
     * - Unifies Teh Marbuta (ة) -> ه and Waw with Hamza (ؤ) -> و
     * - Strips diacritics/tatweel
     * - Converts ZWNJ (\u200C) into standard space and collapses duplicate whitespace
     */
    fun normalize(input: String): String {
        if (input.isBlank()) return ""
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                '\u064A', '\u0649', '\u06D2' -> sb.append('\u06CC') // ي, ى -> ی
                '\u0643' -> sb.append('\u06A9') // ك -> ک
                '\u0623', '\u0625', '\u0622', '\u0671' -> sb.append('\u0627') // أ إ آ ٱ -> ا
                '\u0629' -> sb.append('\u0647') // ة -> ه
                '\u0624' -> sb.append('\u0648') // ؤ -> و
                '\u200C', '\u200B', '\u00A0' -> sb.append(' ') // ZWNJ / NBSP -> space
                in '\u0660'..'\u0669' -> sb.append(('0'.code + (ch.code - '\u0660'.code)).toChar())
                in '\u06F0'..'\u06F9' -> sb.append(('0'.code + (ch.code - '\u06F0'.code)).toChar())
                else -> sb.append(ch.lowercaseChar())
            }
        }
        val noDiacritics = DIACRITICS_REGEX.replace(sb.toString(), "")
        return WHITESPACE_REGEX.replace(noDiacritics, " ").trim()
    }

    fun compact(input: String): String = normalize(input).replace(" ", "")

    fun buildSearchBlob(vararg fields: String): String {
        val spaced = fields.joinToString(" ") { normalize(it) }
        val compacted = compact(spaced)
        return "$spaced $compacted".trim()
    }

    fun matches(normalizedBlob: String, query: String): Boolean {
        val normQuery = normalize(query)
        if (normQuery.isEmpty()) return true
        if (normalizedBlob.contains(normQuery)) return true
        val compactQuery = normQuery.replace(" ", "")
        return compactQuery.isNotEmpty() && normalizedBlob.contains(compactQuery)
    }

    fun toPersianDigits(number: Int): String = toPersianDigits(number.toString())

    fun toPersianDigits(input: String): String {
        val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(persianDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }
}
