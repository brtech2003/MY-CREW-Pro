package com.example.domain

import com.example.data.local.WordsLanguage

object IndianCurrency {

    fun formatRupees(amount: Long): String {
        val isNegative = amount < 0L
        val absValue = if (amount == Long.MIN_VALUE) Long.MAX_VALUE else kotlin.math.abs(amount)
        val formatted = formatIndianNumber(absValue)
        return if (isNegative) "-₹$formatted" else "₹$formatted"
    }

    fun formatIndianNumber(value: Long): String {
        val str = kotlin.math.abs(value).toString()
        if (str.length <= 3) return str
        val lastThree = str.substring(str.length - 3)
        var rest = str.substring(0, str.length - 3)
        val groups = ArrayList<String>()
        while (rest.length > 2) {
            groups.add(0, rest.substring(rest.length - 2))
            rest = rest.substring(0, rest.length - 2)
        }
        if (rest.isNotEmpty()) {
            groups.add(0, rest)
        }
        return "${groups.joinToString(",")},$lastThree"
    }

    fun amountToWords(amount: Long, language: String): String {
        return if (language == WordsLanguage.TELUGU) {
            toTeluguWords(amount)
        } else {
            toEnglishWords(amount)
        }
    }

    fun toEnglishWords(amount: Long): String {
        if (amount == 0L) return "Zero Rupees Only."
        val isNegative = amount < 0L
        val n = if (amount == Long.MIN_VALUE) Long.MAX_VALUE else kotlin.math.abs(amount)
        val words = convertEnglishIndian(n).trim()
        return if (isNegative) {
            "Minus $words Rupees Only."
        } else {
            "$words Rupees Only."
        }
    }

    fun toTeluguWords(amount: Long): String {
        if (amount == 0L) return "సున్నా రూపాయలు మాత్రమే."
        val isNegative = amount < 0L
        val n = if (amount == Long.MIN_VALUE) Long.MAX_VALUE else kotlin.math.abs(amount)
        val words = convertTeluguIndian(n).trim()
        return if (isNegative) {
            "మైనస్ $words రూపాయలు మాత్రమే."
        } else {
            "$words రూపాయలు మాత్రమే."
        }
    }

    private val enOnes = arrayOf(
        "", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine",
        "Ten", "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen",
        "Seventeen", "Eighteen", "Nineteen"
    )

    private val enTens = arrayOf(
        "", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety"
    )

    private fun englishTwoDigits(n: Int): String {
        return when {
            n == 0 -> ""
            n < 20 -> enOnes[n]
            else -> {
                val t = enTens[n / 10]
                val o = enOnes[n % 10]
                if (o.isEmpty()) t else "$t $o"
            }
        }
    }

    private fun englishBelowThousand(n: Int): String {
        val h = n / 100
        val rem = n % 100
        val parts = mutableListOf<String>()
        if (h > 0) parts.add("${enOnes[h]} Hundred")
        if (rem > 0) parts.add(englishTwoDigits(rem))
        return parts.joinToString(" ")
    }

    private fun convertEnglishIndian(number: Long): String {
        val parts = mutableListOf<String>()
        val crores = number / 10_000_000L
        val lakhs = (number / 100_000L) % 100L
        val thousands = (number / 1_000L) % 100L
        val remainder = (number % 1_000L).toInt()

        if (crores > 0L) {
            parts.add("${convertEnglishIndian(crores)} Crore")
        }
        if (lakhs > 0L) {
            parts.add("${englishTwoDigits(lakhs.toInt())} Lakh")
        }
        if (thousands > 0L) {
            parts.add("${englishTwoDigits(thousands.toInt())} Thousand")
        }
        if (remainder > 0) {
            parts.add(englishBelowThousand(remainder))
        }
        return parts.joinToString(" ")
    }

    private val teOnes = arrayOf(
        "", "ఒకటి", "రెండు", "మూడు", "నాలుగు", "ఐదు", "ఆరు", "ఏడు", "ఎనిమిది", "తొమ్మిది",
        "పది", "పదకొండు", "పన్నెండు", "పదమూడు", "పద్నాలుగు", "పదిహేను", "పదహారు",
        "పదిహేడు", "పద్దెనిమిది", "పంతొమ్మిది"
    )

    private val teTensExact = arrayOf(
        "", "", "ఇరవై", "ముప్పై", "నలభై", "యాభై", "అరవై", "డెబ్బై", "ఎనభై", "తొంభై"
    )

    private val teHundredsPrefix = arrayOf(
        "", "ఒక", "రెండు", "మూడు", "నాలుగు", "ఐదు", "ఆరు", "ఏడు", "ఎనిమిది", "తొమ్మిది"
    )

    private fun teluguOneToNinetyNine(n: Int): String {
        return when {
            n == 0 -> ""
            n < 20 -> teOnes[n]
            else -> {
                val t = teTensExact[n / 10]
                val o = teOnes[n % 10]
                if (o.isEmpty()) t else "$t $o"
            }
        }
    }

    private fun teluguModifier(n: Int): String {
        return if (n == 1) "ఒక" else teluguOneToNinetyNine(n)
    }

    private fun teluguBelowThousand(n: Int, hasRupeesSuffix: Boolean): String {
        val h = n / 100
        val rem = n % 100
        val parts = mutableListOf<String>()
        if (h > 0) {
            val hundredWord = when {
                h == 1 && rem == 0 -> "వంద"
                h == 1 && rem > 0 -> "నూట"
                rem == 0 -> "${teHundredsPrefix[h]} వందల"
                else -> "${teHundredsPrefix[h]} వందల"
            }
            if (h == 1 && rem == 0 && !hasRupeesSuffix) {
                parts.add("ఒక వంద")
            } else {
                parts.add(hundredWord)
            }
        }
        if (rem > 0) {
            parts.add(teluguOneToNinetyNine(rem))
        }
        return parts.joinToString(" ")
    }

    private fun convertTeluguIndian(number: Long): String {
        val parts = mutableListOf<String>()
        val crores = number / 10_000_000L
        val lakhs = (number / 100_000L) % 100L
        val thousands = (number / 1_000L) % 100L
        val remainder = (number % 1_000L).toInt()

        if (crores > 0L) {
            val cWord = if (crores == 1L) "ఒక కోటి" else "${convertTeluguIndian(crores)} కోట్ల"
            parts.add(cWord)
        }
        if (lakhs > 0L) {
            val lInt = lakhs.toInt()
            val lWord = when {
                lInt == 1 -> "ఒక లక్ష"
                else -> "${teluguOneToNinetyNine(lInt)} లక్షల"
            }
            parts.add(lWord)
        }
        if (thousands > 0L) {
            val tInt = thousands.toInt()
            val tWord = when {
                tInt == 1 && remainder == 0 -> "ఒక వెయ్యి"
                tInt == 1 -> "వెయ్యి"
                else -> "${teluguOneToNinetyNine(tInt)} వేల"
            }
            parts.add(tWord)
        }
        if (remainder > 0) {
            parts.add(teluguBelowThousand(remainder, hasRupeesSuffix = true))
        }
        return parts.joinToString(" ")
    }
}
