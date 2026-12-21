package com.example

import com.example.data.model.DecodedIcChip
import com.example.util.EarbudStealthSettings
import com.example.util.SpokenGbMatchKind
import com.example.util.SpokenIcCodeMatcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SpokenIcCodeMatcherTest {

    private val sampleCatalog = listOf(
        DecodedIcChip(
            partNumber = "KMQE60013M-B318",
            manufacturer = "Samsung",
            chipType = "eMCP 5.1",
            romCapacity = "16 GB",
            ramCapacity = "2 GB LPDDR3",
            bgaPackage = "BGA-221",
            scrapGrade = "16GB Tier",
            scrapValuePkr = 180.0,
            scrapRangePkr = "150 - 220",
            typicalPhones = "Legacy 4G",
            description = "16GB eMCP sample"
        ),
        DecodedIcChip(
            partNumber = "KMQE10013M-B318",
            manufacturer = "Samsung",
            chipType = "eMCP 5.1",
            romCapacity = "32 GB",
            ramCapacity = "2 GB LPDDR3",
            bgaPackage = "BGA-221",
            scrapGrade = "32GB Tier",
            scrapValuePkr = 320.0,
            scrapRangePkr = "280 - 380",
            typicalPhones = "Midrange 4G",
            description = "32GB eMCP sample"
        ),
        DecodedIcChip(
            partNumber = "KLUDG4U1EA-B0C1",
            manufacturer = "Samsung",
            chipType = "UFS 3.1",
            romCapacity = "128 GB",
            ramCapacity = "N/A",
            bgaPackage = "BGA-153",
            scrapGrade = "128GB UFS",
            scrapValuePkr = 1100.0,
            scrapRangePkr = "950 - 1300",
            typicalPhones = "Flagship 5G",
            description = "128GB UFS sample"
        ),
        DecodedIcChip(
            partNumber = "K3UH7H70MM-JGCJ",
            manufacturer = "Samsung",
            chipType = "LPDDR4X RAM",
            romCapacity = "N/A (Discrete RAM)",
            ramCapacity = "8 GB",
            bgaPackage = "BGA-200",
            scrapGrade = "RAM Only",
            scrapValuePkr = 0.0,
            scrapRangePkr = "Rs. 0",
            typicalPhones = "Discrete RAM",
            description = "Discrete RAM sample"
        )
    )

    @Test
    fun normalizeSpokenCode_handlesPhoneticLettersDigitsAndFillers() {
        assertEquals("KMQE6", SpokenIcCodeMatcher.normalizeSpokenCode("kay em cue ee six"))
        assertEquals("KM8V7", SpokenIcCodeMatcher.normalizeSpokenCode("check code K M eight V seven gb batao"))
        assertEquals("KLUDG4", SpokenIcCodeMatcher.normalizeSpokenCode("k l u d g for"))
        assertEquals("H9HQ", SpokenIcCodeMatcher.normalizeSpokenCode("aitch nine h cue"))
        assertEquals("B001", SpokenIcCodeMatcher.normalizeSpokenCode("bee double zero one"))
    }

    @Test
    fun resolveSpokenGb_exactPrefixAndDiscreetWhisperOutputs() {
        val exact = SpokenIcCodeMatcher.resolveSpokenGb("K L U D G 4 U 1 E A B 0 C 1", sampleCatalog)
        assertEquals(SpokenGbMatchKind.EXACT, exact.matchKind)
        assertEquals("128 GB", exact.headlineGb)
        assertEquals("128 GB", exact.whisperTextEn)
        assertFalse(exact.whisperTextEn.contains("Rs."))
        assertTrue(exact.fullTextEn.contains("Rs."))

        // Short unique prefix
        val uniquePrefix = SpokenIcCodeMatcher.resolveSpokenGb("kay el you dee", sampleCatalog)
        assertEquals(SpokenGbMatchKind.PREFIX_UNIQUE_GB, uniquePrefix.matchKind)
        assertEquals("128 GB", uniquePrefix.headlineGb)
        assertEquals(100, uniquePrefix.confidencePercent)

        // Short ambiguous prefix returns concise GB options
        val multiPrefix = SpokenIcCodeMatcher.resolveSpokenGb("k m q e", sampleCatalog)
        assertEquals(SpokenGbMatchKind.PREFIX_MULTI_GB, multiPrefix.matchKind)
        assertTrue(multiPrefix.gbOptions.contains("16 GB"))
        assertTrue(multiPrefix.gbOptions.contains("32 GB"))
        assertTrue(multiPrefix.whisperTextEn.contains("16 GB"))
        assertTrue(multiPrefix.whisperTextEn.contains("32 GB"))

        // Discrete RAM chip never quotes storage price
        val ramOnly = SpokenIcCodeMatcher.resolveSpokenGb("K3UH7", sampleCatalog)
        assertTrue(ramOnly.isRamOnly)
        assertEquals("RAM only, zero", ramOnly.whisperTextEn)
    }

    @Test
    fun stealthWakeWord_ignoresNormalConversationAndExtractsAfterWakeWord() {
        val settings = EarbudStealthSettings(
            wakeWordEnabled = true,
            wakeWord = "check",
            strictPrefixEnabled = true,
            silentOnFailEnabled = true,
            ultraShortWhisperEnabled = true
        )

        val chatter = SpokenIcCodeMatcher.resolveSpokenGb("bhai acha rate hai chaar piece hain", sampleCatalog, settings)
        assertEquals(SpokenGbMatchKind.IGNORED_CHATTER, chatter.matchKind)
        assertEquals("", chatter.whisperTextEn)

        val valid = SpokenIcCodeMatcher.resolveSpokenGb("bhai check KMQE6 please", sampleCatalog, settings)
        assertEquals(SpokenGbMatchKind.PREFIX_UNIQUE_GB, valid.matchKind)
        assertEquals("16", valid.whisperTextEn)
    }

    @Test
    fun stealthStrictPrefix_andSilentOnFail_suppressRandomWordsAndUnknownCodes() {
        val settings = EarbudStealthSettings(
            wakeWordEnabled = false,
            strictPrefixEnabled = true,
            silentOnFailEnabled = true,
            ultraShortWhisperEnabled = true
        )

        val randomUrdu = SpokenIcCodeMatcher.resolveSpokenGb("do hazaar", sampleCatalog, settings)
        assertEquals(SpokenGbMatchKind.IGNORED_CHATTER, randomUrdu.matchKind)
        assertEquals("", randomUrdu.whisperTextEn)

        val shortCode = SpokenIcCodeMatcher.resolveSpokenGb("KMQ", sampleCatalog, settings)
        assertEquals(SpokenGbMatchKind.IGNORED_CHATTER, shortCode.matchKind)

        val unknownPrefix = SpokenIcCodeMatcher.resolveSpokenGb("ZZZZ999", sampleCatalog, settings)
        assertEquals(SpokenGbMatchKind.IGNORED_CHATTER, unknownPrefix.matchKind)
        assertEquals("", unknownPrefix.whisperTextEn)

        val allowed = SpokenIcCodeMatcher.resolveSpokenGb("KLUDG4", sampleCatalog, settings)
        assertEquals(SpokenGbMatchKind.PREFIX_UNIQUE_GB, allowed.matchKind)
        assertEquals("128", allowed.whisperTextEn)
    }

    @Test
    fun stealthUltraShortWhisper_outputsDigitsAndZeroForRam() {
        val settings = EarbudStealthSettings(
            ultraShortWhisperEnabled = true
        )

        val storage128 = SpokenIcCodeMatcher.resolveSpokenGb("KLUDG4U1EA-B0C1", sampleCatalog, settings)
        assertEquals("128", storage128.whisperTextEn)
        assertEquals("128", storage128.whisperTextUr)

        val multi = SpokenIcCodeMatcher.resolveSpokenGb("KMQE", sampleCatalog, settings)
        assertEquals(SpokenGbMatchKind.PREFIX_MULTI_GB, multi.matchKind)
        assertEquals("16 or 32", multi.whisperTextEn)

        val ram = SpokenIcCodeMatcher.resolveSpokenGb("K3UH7", sampleCatalog, settings)
        assertEquals("zero", ram.whisperTextEn)
        assertEquals("zero", ram.whisperTextUr)
    }
}
