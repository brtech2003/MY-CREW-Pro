package com.example.domain

/**
 * Reusable spoken number-to-numeric converter supporting digits, English number words,
 * Telugu digits, Telugu number words, sandhi/compound variants, and mixed Telugu-English
 * expressions using Indian numbering (Hundred, Thousand, Lakh, Crore).
 *
 * Strictly returns null (never silently 0) when input is blank or unrecognized.
 */
object SpeechNumberParser {

    fun parseSpokenAmount(rawText: String): Long? {
        if (rawText.isBlank()) return null

        // 1. Convert Telugu numerals (౦-౯) to ASCII digits
        val normalizedDigits = buildString {
            for (ch in rawText) {
                if (ch in '౦'..'౯') {
                    append(('0'.code + (ch.code - '౦'.code)).toChar())
                } else {
                    append(ch)
                }
            }
        }

        // 2. Remove currency words, filler words, and punctuation safely using word boundaries
        val cleaned = normalizedDigits
            .lowercase()
            .replace("₹", " ")
            .replace(Regex("""\brs\.?\b"""), " ")
            .replace(Regex("""\brupees?\b"""), " ")
            .replace(Regex("""\binr\b"""), " ")
            .replace(Regex("""\bonly\b"""), " ")
            .replace(Regex("""\band\b"""), " ")
            .replace("రూపాయలు", " ")
            .replace("రూపాయల", " ")
            .replace("రూపాయ", " ")
            .replace("రూపాయి", " ")
            .replace("మాత్రమే", " ")
            .replace("మరియు", " ")
            .replace(",", "")
            .replace(".", " ")
            .replace("-", " ")
            .replace(Regex("""[!?:"';()\[\]{}]"""), " ")
            .trim()

        if (cleaned.isEmpty()) return null

        // Pure numeric string?
        val rawTokens = cleaned.split(Regex("""\s+""")).filter { it.isNotBlank() }
        if (rawTokens.size == 1 && rawTokens[0].all(Char::isDigit)) {
            return rawTokens[0].toLongOrNull()
        }
        // Only merge spaced digits if it looks like digit grouping (e.g. "12 500"), not "2 5"
        if (rawTokens.all { it.all(Char::isDigit) } && rawTokens.size >= 2) {
            val isGrouped = rawTokens.drop(1).all { it.length == 2 || it.length == 3 }
            if (isGrouped) {
                return rawTokens.joinToString("").toLongOrNull()
            }
            return null
        }

        // 3. Tokenize and accumulate Indian scale math while avoiding merging unrelated values
        var total = 0L
        var current = 0L
        var lastKind = TokenKind.NONE
        var matchedAny = false

        for (token in rawTokens) {
            val asNumber = token.toLongOrNull()
            if (asNumber != null && asNumber >= 0L) {
                when {
                    lastKind == TokenKind.DIGIT -> return null // Do not sum two unrelated digit tokens
                    lastKind == TokenKind.TENS && asNumber in 1L..9L -> {
                        current += asNumber
                        lastKind = TokenKind.UNIT
                    }
                    current == 0L -> {
                        current = asNumber
                        lastKind = TokenKind.DIGIT
                    }
                    asNumber in 1L..99L && lastKind == TokenKind.HUNDRED -> {
                        current += asNumber
                        lastKind = TokenKind.DIGIT
                    }
                    else -> return null
                }
                matchedAny = true
                continue
            }

            val wordEntry = wordEntries[token]
            if (wordEntry != null) {
                val (wordVal, kind) = wordEntry
                when (kind) {
                    TokenKind.TENS -> {
                        if (lastKind == TokenKind.UNIT || lastKind == TokenKind.TENS || lastKind == TokenKind.DIGIT) {
                            return null
                        }
                        current += wordVal
                        lastKind = TokenKind.TENS
                    }
                    TokenKind.UNIT -> {
                        if (lastKind == TokenKind.UNIT || lastKind == TokenKind.DIGIT) {
                            return null
                        }
                        current += wordVal
                        lastKind = TokenKind.UNIT
                    }
                    TokenKind.COMPOUND_FULL -> {
                        if (current != 0L && lastKind != TokenKind.NONE && lastKind != TokenKind.SCALE) {
                            return null
                        }
                        total += wordVal
                        current = 0L
                        lastKind = TokenKind.SCALE
                    }
                    TokenKind.COMPOUND_HUNDRED -> {
                        if (current != 0L && lastKind != TokenKind.NONE && lastKind != TokenKind.SCALE) {
                            return null
                        }
                        current = wordVal
                        lastKind = TokenKind.HUNDRED
                    }
                    TokenKind.SCALE -> {
                        current += wordVal
                        lastKind = TokenKind.SCALE
                    }
                    else -> Unit
                }
                matchedAny = true
                continue
            }

            when (token) {
                "hundred", "hundreds", "వంద", "వందల", "వందలు", "నూరు", "నూట", "నూటా" -> {
                    current = if (current == 0L) 100L else current * 100L
                    lastKind = TokenKind.HUNDRED
                    matchedAny = true
                }
                "thousand", "thousands", "k", "వేయి", "వెయ్యి", "వెయ్యా", "వేల", "వేలు", "వేలా", "హజార్", "వెయి" -> {
                    total += (if (current == 0L) 1L else current) * 1_000L
                    current = 0L
                    lastKind = TokenKind.SCALE
                    matchedAny = true
                }
                "lakh", "lakhs", "lac", "lacs", "లక్ష", "లక్షా", "లక్షల", "లక్షలు" -> {
                    total += (if (current == 0L) 1L else current) * 100_000L
                    current = 0L
                    lastKind = TokenKind.SCALE
                    matchedAny = true
                }
                "crore", "crores", "కోటి", "కోటా", "కోట్ల", "కోట్లు" -> {
                    total += (if (current == 0L) 1L else current) * 10_000_000L
                    current = 0L
                    lastKind = TokenKind.SCALE
                    matchedAny = true
                }
                // Unknown word mixed with recognized amount tokens: fail safe instead of corrupting
                else -> return null
            }
        }

        if (!matchedAny) return null
        return (total + current).takeIf { it >= 0L }
    }

    private enum class TokenKind {
        NONE,
        UNIT,
        TENS,
        DIGIT,
        HUNDRED,
        SCALE,
        COMPOUND_HUNDRED,
        COMPOUND_FULL
    }

    private data class WordEntry(val value: Long, val kind: TokenKind)

    private val wordEntries: Map<String, WordEntry> = buildMap {
        // English units & teens
        put("zero", WordEntry(0L, TokenKind.UNIT))
        put("one", WordEntry(1L, TokenKind.UNIT))
        put("a", WordEntry(1L, TokenKind.UNIT))
        put("two", WordEntry(2L, TokenKind.UNIT))
        put("three", WordEntry(3L, TokenKind.UNIT))
        put("four", WordEntry(4L, TokenKind.UNIT))
        put("five", WordEntry(5L, TokenKind.UNIT))
        put("six", WordEntry(6L, TokenKind.UNIT))
        put("seven", WordEntry(7L, TokenKind.UNIT))
        put("eight", WordEntry(8L, TokenKind.UNIT))
        put("nine", WordEntry(9L, TokenKind.UNIT))
        put("ten", WordEntry(10L, TokenKind.UNIT))
        put("eleven", WordEntry(11L, TokenKind.UNIT))
        put("twelve", WordEntry(12L, TokenKind.UNIT))
        put("thirteen", WordEntry(13L, TokenKind.UNIT))
        put("fourteen", WordEntry(14L, TokenKind.UNIT))
        put("fifteen", WordEntry(15L, TokenKind.UNIT))
        put("sixteen", WordEntry(16L, TokenKind.UNIT))
        put("seventeen", WordEntry(17L, TokenKind.UNIT))
        put("eighteen", WordEntry(18L, TokenKind.UNIT))
        put("nineteen", WordEntry(19L, TokenKind.UNIT))
        // English tens
        put("twenty", WordEntry(20L, TokenKind.TENS))
        put("thirty", WordEntry(30L, TokenKind.TENS))
        put("forty", WordEntry(40L, TokenKind.TENS))
        put("fifty", WordEntry(50L, TokenKind.TENS))
        put("sixty", WordEntry(60L, TokenKind.TENS))
        put("seventy", WordEntry(70L, TokenKind.TENS))
        put("eighty", WordEntry(80L, TokenKind.TENS))
        put("ninety", WordEntry(90L, TokenKind.TENS))

        // Telugu units & teens
        put("సున్నా", WordEntry(0L, TokenKind.UNIT))
        put("ఒక", WordEntry(1L, TokenKind.UNIT))
        put("ఒక్క", WordEntry(1L, TokenKind.UNIT))
        put("ఒకటి", WordEntry(1L, TokenKind.UNIT))
        put("రెండు", WordEntry(2L, TokenKind.UNIT))
        put("మూడు", WordEntry(3L, TokenKind.UNIT))
        put("నాలుగు", WordEntry(4L, TokenKind.UNIT))
        put("ఐదు", WordEntry(5L, TokenKind.UNIT))
        put("ఆరు", WordEntry(6L, TokenKind.UNIT))
        put("ఏడు", WordEntry(7L, TokenKind.UNIT))
        put("ఎనిమిది", WordEntry(8L, TokenKind.UNIT))
        put("తొమ్మిది", WordEntry(9L, TokenKind.UNIT))
        put("పది", WordEntry(10L, TokenKind.UNIT))
        put("పదకొండు", WordEntry(11L, TokenKind.UNIT))
        put("పన్నెండు", WordEntry(12L, TokenKind.UNIT))
        put("పదమూడు", WordEntry(13L, TokenKind.UNIT))
        put("పద్నాలుగు", WordEntry(14L, TokenKind.UNIT))
        put("పదిహేను", WordEntry(15L, TokenKind.UNIT))
        put("పదహారు", WordEntry(16L, TokenKind.UNIT))
        put("పదిహేడు", WordEntry(17L, TokenKind.UNIT))
        put("పద్దెనిమిది", WordEntry(18L, TokenKind.UNIT))
        put("పంతొమ్మిది", WordEntry(19L, TokenKind.UNIT))

        // Telugu tens
        put("ఇరవై", WordEntry(20L, TokenKind.TENS))
        put("ముప్పై", WordEntry(30L, TokenKind.TENS))
        put("నలభై", WordEntry(40L, TokenKind.TENS))
        put("యాభై", WordEntry(50L, TokenKind.TENS))
        put("అరవై", WordEntry(60L, TokenKind.TENS))
        put("డెబ్బై", WordEntry(70L, TokenKind.TENS))
        put("ఎనభై", WordEntry(80L, TokenKind.TENS))
        put("తొంభై", WordEntry(90L, TokenKind.TENS))

        // Common Telugu spoken hundred compounds
        listOf("రెండువందల", "రెండువందలు", "రెండొందల", "రెండొందలు").forEach {
            put(it, WordEntry(200L, TokenKind.COMPOUND_HUNDRED))
        }
        listOf("మూడువందల", "మూడువందలు", "మూడొందల", "మూడొందలు").forEach {
            put(it, WordEntry(300L, TokenKind.COMPOUND_HUNDRED))
        }
        listOf("నాలుగువందల", "నాలుగువందలు", "నలుగొందల", "నలుగొందలు").forEach {
            put(it, WordEntry(400L, TokenKind.COMPOUND_HUNDRED))
        }
        listOf("ఐదువందల", "ఐదువందలు", "ఐదొందల", "ఐదొందలు").forEach {
            put(it, WordEntry(500L, TokenKind.COMPOUND_HUNDRED))
        }
        listOf("ఆరువందల", "ఆరువందలు", "ఆరొందల", "ఆరొందలు").forEach {
            put(it, WordEntry(600L, TokenKind.COMPOUND_HUNDRED))
        }
        listOf("ఏడువందల", "ఏడువందలు", "ఏడొందల", "ఏడొందలు").forEach {
            put(it, WordEntry(700L, TokenKind.COMPOUND_HUNDRED))
        }
        listOf("ఎనిమిదివందల", "ఎనిమిదివందలు", "ఎనిమిదొందల", "ఎనిమిదొందలు").forEach {
            put(it, WordEntry(800L, TokenKind.COMPOUND_HUNDRED))
        }
        listOf("తొమ్మిదివందల", "తొమ్మిదివందలు", "తొమ్మిదొందల", "తొమ్మిదొందలు").forEach {
            put(it, WordEntry(900L, TokenKind.COMPOUND_HUNDRED))
        }

        // Common Telugu STT merged thousand compounds
        listOf("ఒకవేయి", "ఒకవెయ్యి").forEach { put(it, WordEntry(1_000L, TokenKind.COMPOUND_FULL)) }
        listOf("రెండువేలు", "రెండువేల").forEach { put(it, WordEntry(2_000L, TokenKind.COMPOUND_FULL)) }
        listOf("మూడువేలు", "మూడువేల").forEach { put(it, WordEntry(3_000L, TokenKind.COMPOUND_FULL)) }
        listOf("నాలుగువేలు", "నాలుగువేల").forEach { put(it, WordEntry(4_000L, TokenKind.COMPOUND_FULL)) }
        listOf("ఐదువేలు", "ఐదువేల").forEach { put(it, WordEntry(5_000L, TokenKind.COMPOUND_FULL)) }
        listOf("ఆరువేలు", "ఆరువేల").forEach { put(it, WordEntry(6_000L, TokenKind.COMPOUND_FULL)) }
        listOf("ఏడువేలు", "ఏడువేల").forEach { put(it, WordEntry(7_000L, TokenKind.COMPOUND_FULL)) }
        listOf("ఎనిమిదివేలు", "ఎనిమిదివేల").forEach { put(it, WordEntry(8_000L, TokenKind.COMPOUND_FULL)) }
        listOf("తొమ్మిదివేలు", "తొమ్మిదివేల").forEach { put(it, WordEntry(9_000L, TokenKind.COMPOUND_FULL)) }
        listOf("పదివేలు", "పదివేల").forEach { put(it, WordEntry(10_000L, TokenKind.COMPOUND_FULL)) }
        listOf("ఇరవైవేలు", "ఇరవైవేల").forEach { put(it, WordEntry(20_000L, TokenKind.COMPOUND_FULL)) }
        listOf("ముప్పైవేలు", "ముప్పైవేల").forEach { put(it, WordEntry(30_000L, TokenKind.COMPOUND_FULL)) }
        listOf("నలభైవేలు", "నలభైవేల").forEach { put(it, WordEntry(40_000L, TokenKind.COMPOUND_FULL)) }
        listOf("యాభైవేలు", "యాభైవేల").forEach { put(it, WordEntry(50_000L, TokenKind.COMPOUND_FULL)) }
        listOf("అరవైవేలు", "అరవైవేల").forEach { put(it, WordEntry(60_000L, TokenKind.COMPOUND_FULL)) }
        listOf("డెబ్బైవేలు", "డెబ్బైవేల").forEach { put(it, WordEntry(70_000L, TokenKind.COMPOUND_FULL)) }
        listOf("ఎనభైవేలు", "ఎనభైవేల").forEach { put(it, WordEntry(80_000L, TokenKind.COMPOUND_FULL)) }
        listOf("తొంభైవేలు", "తొంభైవేల").forEach { put(it, WordEntry(90_000L, TokenKind.COMPOUND_FULL)) }
        put("వెయ్యినూట", WordEntry(1_100L, TokenKind.COMPOUND_HUNDRED))
    }
}
