package com.example

import com.example.domain.DateUtils
import com.example.domain.IndianCurrency
import com.example.domain.SpeechNumberParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IndianCurrencyAndSpeechTest {

    @Test
    fun `indian rupee formatting matches lakh and crore grouping`() {
        assertEquals("₹0", IndianCurrency.formatRupees(0))
        assertEquals("₹950", IndianCurrency.formatRupees(950))
        assertEquals("₹25,000", IndianCurrency.formatRupees(25_000))
        assertEquals("₹1,50,000", IndianCurrency.formatRupees(150_000))
        assertEquals("₹12,34,56,789", IndianCurrency.formatRupees(123_456_789))
        assertEquals("-₹5,000", IndianCurrency.formatRupees(-5_000))
    }

    @Test
    fun `english amount in words matches PRD examples`() {
        assertEquals("Twenty Five Thousand Rupees Only.", IndianCurrency.toEnglishWords(25_000))
        assertEquals("One Lakh Fifty Thousand Rupees Only.", IndianCurrency.toEnglishWords(150_000))
        assertEquals("Zero Rupees Only.", IndianCurrency.toEnglishWords(0))
        assertEquals("One Crore Twenty Lakh Rupees Only.", IndianCurrency.toEnglishWords(12_000_000))
    }

    @Test
    fun `telugu amount in words matches PRD examples`() {
        assertEquals("ఇరవై ఐదు వేల రూపాయలు మాత్రమే.", IndianCurrency.toTeluguWords(25_000))
        assertEquals("ఒక లక్ష యాభై వేల రూపాయలు మాత్రమే.", IndianCurrency.toTeluguWords(150_000))
        assertEquals("సున్నా రూపాయలు మాత్రమే.", IndianCurrency.toTeluguWords(0))
    }

    @Test
    fun `speech number parser converts english and telugu spoken amounts`() {
        // English regression examples
        assertEquals(1_000L, SpeechNumberParser.parseSpokenAmount("One thousand"))
        assertEquals(5_000L, SpeechNumberParser.parseSpokenAmount("Five thousand"))
        assertEquals(12_000L, SpeechNumberParser.parseSpokenAmount("Twelve thousand"))
        assertEquals(25_000L, SpeechNumberParser.parseSpokenAmount("Twenty Five Thousand"))
        assertEquals(150_000L, SpeechNumberParser.parseSpokenAmount("One Lakh Fifty Thousand"))

        // Exact PRD Telugu examples
        assertEquals(25_000L, SpeechNumberParser.parseSpokenAmount("ఇరవై ఐదు వేలు"))
        assertEquals(10_000L, SpeechNumberParser.parseSpokenAmount("పది వేలు"))
        assertEquals(500L, SpeechNumberParser.parseSpokenAmount("ఐదు వందలు"))
        assertEquals(2_500L, SpeechNumberParser.parseSpokenAmount("రెండు వేల ఐదు వందలు"))
        assertEquals(30_000L, SpeechNumberParser.parseSpokenAmount("ముప్పై వేల రూపాయలు"))
        assertEquals(100_000L, SpeechNumberParser.parseSpokenAmount("లక్ష రూపాయలు"))
        assertEquals(50_000L, SpeechNumberParser.parseSpokenAmount("యాభై వేలు"))

        // Additional Telugu variations, sandhi & compounds
        assertEquals(1_000L, SpeechNumberParser.parseSpokenAmount("వెయ్యి"))
        assertEquals(5_000L, SpeechNumberParser.parseSpokenAmount("ఐదు వేలు"))
        assertEquals(100_000L, SpeechNumberParser.parseSpokenAmount("లక్ష"))
        assertEquals(150_000L, SpeechNumberParser.parseSpokenAmount("లక్ష యాభై వేలు"))
        assertEquals(150_000L, SpeechNumberParser.parseSpokenAmount("లక్షా యాభై వేలు"))
        assertEquals(150_000L, SpeechNumberParser.parseSpokenAmount("ఒక లక్ష యాభై వేలు"))
        assertEquals(50_000L, SpeechNumberParser.parseSpokenAmount("యాభైవేలు"))
        assertEquals(30_000L, SpeechNumberParser.parseSpokenAmount("ముప్పైవేలు"))
        assertEquals(500L, SpeechNumberParser.parseSpokenAmount("ఐదొందలు"))
        assertEquals(2_500L, SpeechNumberParser.parseSpokenAmount("రెండు వేలు మరియు ఐదు వందలు"))

        // Mixed Telugu-English and numeric strings
        assertEquals(25_000L, SpeechNumberParser.parseSpokenAmount("25 వేలు"))
        assertEquals(25_000L, SpeechNumberParser.parseSpokenAmount("25,000 రూపాయలు"))
        assertEquals(50_000L, SpeechNumberParser.parseSpokenAmount("₹50,000"))
        assertEquals(12_500L, SpeechNumberParser.parseSpokenAmount("12500"))
        assertEquals(12_500L, SpeechNumberParser.parseSpokenAmount("12 500"))
        assertEquals(250L, SpeechNumberParser.parseSpokenAmount("౨౫౦"))

        // Strict safety: unrecognized text or unrelated separate numbers must return null (never 0 or wrong sum)
        assertEquals(null, SpeechNumberParser.parseSpokenAmount(""))
        assertEquals(null, SpeechNumberParser.parseSpokenAmount("   "))
        assertEquals(null, SpeechNumberParser.parseSpokenAmount("hello world"))
        assertEquals(null, SpeechNumberParser.parseSpokenAmount("నమస్కారం"))
        assertEquals(null, SpeechNumberParser.parseSpokenAmount("2 5"))
        assertEquals(null, SpeechNumberParser.parseSpokenAmount("రెండు ఐదు"))
        assertEquals(null, SpeechNumberParser.parseSpokenAmount("500 fish"))
    }

    @Test
    fun `date and phone validation behave properly`() {
        assertTrue(DateUtils.isValidDateOrBlank(""))
        assertTrue(DateUtils.isValidDateOrBlank("25/12/2026"))
        assertFalse(DateUtils.isValidDateOrBlank("32/13/2026"))
        assertFalse(DateUtils.isValidDateOrBlank("2026-12-25"))
        assertTrue(DateUtils.isValidOptionalPhone(""))
        assertTrue(DateUtils.isValidOptionalPhone("9040721920"))
        assertFalse(DateUtils.isValidOptionalPhone("123"))
    }
}
