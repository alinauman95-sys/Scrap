package com.example

import com.example.util.QuickAccessContract
import org.junit.Assert.assertEquals
import org.junit.Test

class QuickAccessExtractionTest {

    @Test
    fun extractBestIcCodeFromText_extractsPartNumberFromChatMessages() {
        assertEquals(
            "KMQE10013M-B318",
            QuickAccessContract.extractBestIcCodeFromText("Bhai ye KMQE10013M-B318 kitny gb hai?")
        )
        assertEquals(
            "KLUDG4U1EA",
            QuickAccessContract.extractBestIcCodeFromText("Check KLUDG4U1EA please")
        )
        assertEquals(
            "H9HQ54AECMMA",
            QuickAccessContract.extractBestIcCodeFromText("H9HQ54AECMMA")
        )
        assertEquals(
            "KM8V7001JM",
            QuickAccessContract.extractBestIcCodeFromText("rate of KM8V7001JM?")
        )
        assertEquals(
            "KMQE6",
            QuickAccessContract.extractBestIcCodeFromText("bhai check KMQE6")
        )
        assertEquals("", QuickAccessContract.extractBestIcCodeFromText("   "))
    }
}
