package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.DecodedIcChip
import com.example.data.repository.IcCatalogManager
import com.example.data.repository.IcDecoderEngine
import com.example.data.repository.IcDecoderIntelligence
import com.example.data.repository.IcMatchTier
import com.example.data.repository.IcOcrCorrectionStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class IcDecoderUpgradesAuditTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        IcDecoderEngine.initFromAssets(context)
        IcOcrCorrectionStore.clearInMemoryForTests()
    }

    @Test
    fun `feature 1 weighted fuzzy OCR matching catches smudged etched characters`() {
        val distLookalike = IcDecoderIntelligence.ocrEditDistance("KM8V8O01JM", "KM8V8001JM")
        assertTrue("Expected low lookalike cost, got $distLookalike", distLookalike <= 0.30)

        val distTransposed = IcDecoderIntelligence.ocrEditDistance("KMQE60013M", "KMQE60103M")
        assertTrue("Expected transposition cost <= 0.70, got $distTransposed", distTransposed <= 0.70)

        // Real middle-char lookalike substitution query against loaded DB
        val report = IcDecoderEngine.decodeDetailed("KM8V8O01JN-B813")
        assertEquals("KM8V8001JM-B813", report.primaryChip.partNumber)
        assertTrue(
            "Expected OCR_ALIAS or FUZZY_OCR, got ${report.matchTier}",
            report.matchTier == IcMatchTier.OCR_ALIAS || report.matchTier == IcMatchTier.FUZZY_OCR
        )
        assertTrue(report.confidencePercent >= 70)
    }

    @Test
    fun `feature 2 multi-line laser marking and PCB noise cleaner stitches wrapped codes`() {
        val noisyRaw = """
            SEC 2241 CHINA
            KM8V8001JM
            B813
        """.trimIndent()
        val cleaned = IcDecoderIntelligence.cleanLaserMarkingText(noisyRaw)
        assertEquals("KM8V8001JM-B813", cleaned.cleanedPartNumber)
        assertTrue(cleaned.stitchedMultiLine)
        assertTrue(cleaned.strippedNoiseTokens.any { it.contains("CHINA") })
        assertTrue(cleaned.strippedNoiseTokens.any { it.contains("SEC") })

        val report = IcDecoderEngine.decodeDetailed(noisyRaw)
        assertEquals("KM8V8001JM-B813", report.primaryChip.partNumber)
        assertEquals(IcMatchTier.EXACT_VERIFIED, report.matchTier)
        assertEquals(100, report.confidencePercent)
    }

    @Test
    fun `feature 3 factory date code and package suffix parser extracts YYWW year and week`() {
        val report = IcDecoderEngine.decodeDetailed("SEC 2241\nKM8V8001JM-B813")
        val info = report.dateAndSuffix
        assertNotNull(info)
        assertEquals(2022, info?.year)
        assertEquals(41, info?.week)
        assertEquals("B813", info?.suffixCode)
        assertNotNull(info?.suffixMeaning)
    }

    @Test
    fun `feature 4 confidence tier distinguishes exact partial estimate and unverified`() {
        val exact = IcDecoderEngine.decodeDetailed("KMRH60014A-B614")
        assertEquals(IcMatchTier.EXACT_VERIFIED, exact.matchTier)
        assertEquals(100, exact.confidencePercent)

        val partial = IcDecoderEngine.decodeDetailed("KMRH60")
        assertEquals(IcMatchTier.PREFIX_OR_PARTIAL, partial.matchTier)
        assertTrue(partial.confidencePercent in 70..95)

        val unverified = IcDecoderEngine.decodeDetailed("ZZQQ99XX88")
        assertEquals(IcMatchTier.UNVERIFIED, unverified.matchTier)
        assertTrue(unverified.confidencePercent <= 30)
    }

    @Test
    fun `feature 5 top-N candidate suggestions return multiple ranked options for partial input`() {
        val report = IcDecoderEngine.decodeDetailed("KMQE")
        assertTrue("Expected >= 2 candidates for KMQE, got ${report.candidates.size}", report.candidates.size >= 2)
        // Verify sorted descending by confidence
        for (i in 0 until report.candidates.size - 1) {
            assertTrue(report.candidates[i].confidencePercent >= report.candidates[i + 1].confidencePercent)
        }
    }

    @Test
    fun `feature 6 safety guards flag RAM-only chips, mismatched packages, and older lots`() {
        // RAM-only trap
        val ramReport = IcDecoderEngine.decodeDetailed("CXDBBCCAM-MK")
        assertTrue(ramReport.safetyAlerts.any { it.code == "RAM_ONLY" })

        // Unverified code alert
        val unverifiedReport = IcDecoderEngine.decodeDetailed("QQWWZZ1122")
        assertTrue(unverifiedReport.safetyAlerts.any { it.code == "UNVERIFIED" })

        // Contradictory 512GB inside legacy BGA-153 eMCP alert
        val fakeChip = DecodedIcChip(
            partNumber = "FAKE512EMCP",
            manufacturer = "Unknown",
            chipType = "eMCP (eMMC + LPDDR)",
            romCapacity = "512 GB",
            ramCapacity = "12 GB LPDDR5",
            bgaPackage = "BGA-153",
            scrapValuePkr = 7000.0,
            scrapRangePkr = "Rs. 6500 - Rs. 7500",
            scrapGrade = "Grade A+",
            typicalPhones = "Test",
            description = "Test"
        )
        val cleanedFake = IcDecoderIntelligence.cleanLaserMarkingText("FAKE512EMCP 1705")
        val alerts = IcDecoderIntelligence.analyzeSafetyAlerts(fakeChip, cleanedFake, IcMatchTier.ALGORITHMIC_ESTIMATE, 60)
        assertTrue("Expected PKG_MISMATCH alert", alerts.any { it.code == "PKG_MISMATCH" })
        assertTrue("Expected OLDER_LOT alert for 2017 date code", alerts.any { it.code == "OLDER_LOT" })
    }

    @Test
    fun `feature 7 self-learning OCR correction persists and resolves immediately`() {
        val saved = IcOcrCorrectionStore.saveCorrection(context, "ZZOCR99BAD", "KM8V8001JM-B813")
        assertNotNull(saved)

        // Simulate app restart reload
        IcOcrCorrectionStore.clearInMemoryForTests()
        IcOcrCorrectionStore.load(context)

        val resolved = IcDecoderEngine.decodeDetailed("ZZOCR99BAD")
        assertEquals("KM8V8001JM-B813", resolved.primaryChip.partNumber)
        assertEquals(IcMatchTier.SELF_LEARNED_ALIAS, resolved.matchTier)
        assertTrue(resolved.isSelfLearned)

        assertTrue(IcOcrCorrectionStore.removeCorrection(context, "ZZOCR99BAD"))
        assertNull(IcOcrCorrectionStore.resolveAlias("ZZOCR99BAD"))
    }

    @Test
    fun `feature 8 cross-reference lookup and side-by-side chip comparison work accurately`() {
        val base = IcDecoderEngine.decode("KM8V8001JM-B813")
        val catalog = IcDecoderEngine.getAllCatalogChips()
        val crossRefs = IcDecoderIntelligence.findCrossReferences(base, catalog, limit = 5)
        assertTrue("Expected cross-references for ${base.partNumber}", crossRefs.isNotEmpty())
        assertTrue(crossRefs.none { it.partNumber.equals(base.partNumber, ignoreCase = true) })

        val other = crossRefs.first()
        val cmp = IcDecoderIntelligence.compareChips(base, other)
        assertEquals(base.scrapValuePkr - other.scrapValuePkr, cmp.priceDiffPkr, 0.01)
        assertTrue(cmp.verdictEn.isNotBlank())
        assertTrue(cmp.verdictUr.isNotBlank())
    }

    @Test
    fun `feature 9 expanded budget brand and NVMe SSD algorithmic rules decode cleanly`() {
        val ymtc = IcDecoderEngine.decode("YMS1TB-NVME01")
        assertEquals("YMTC (Yangtze Memory)", ymtc.manufacturer)
        assertFalse(IcDecoderEngine.isUnverifiedChip(ymtc))

        val biwinRam = IcDecoderEngine.decode("BWD4GX8-LP4")
        assertEquals("BIWIN Storage", biwinRam.manufacturer)
        assertTrue(IcDecoderEngine.isDiscreteRamChip(biwinRam))

        val scyUfs = IcDecoderEngine.decode("U256G-X10")
        assertEquals("SCY", scyUfs.manufacturer)
        assertTrue(scyUfs.romCapacity.contains("256"))

        val kioxiaSsd = IcDecoderEngine.decode("KBG50ZNS512G")
        assertEquals("Kioxia", kioxiaSsd.manufacturer)
        assertTrue(kioxiaSsd.romCapacity.contains("512"))

        val hosin = IcDecoderEngine.decode("HG5E128G-B0")
        assertEquals("Hosin Global", hosin.manufacturer)
        assertTrue(hosin.romCapacity.contains("128"))

        val raysonRam = IcDecoderEngine.decode("RS4G-LP4X")
        assertEquals("Rayson", raysonRam.manufacturer)
        assertTrue(IcDecoderEngine.isDiscreteRamChip(raysonRam))
    }

    @Test
    fun `feature 10 brand shard asset loads automatically and JSON CSV import export round-trips`() {
        // Verify real shard asset loaded inside IcDecoderEngine.initFromAssets
        val shardChip = IcDecoderEngine.decodeDetailed("BWCT128G-C2M04")
        assertEquals(IcMatchTier.EXACT_VERIFIED, shardChip.matchTier)
        assertEquals("BIWIN Storage", shardChip.primaryChip.manufacturer)

        // CSV Import validation
        val csv = """
            partNumber,manufacturer,chipType,romCapacity,ramCapacity,bgaPackage,scrapValuePkr,typicalPhones
            AUDITTEST128,TestBrand,uMCP,128 GB,6 GB LPDDR4X,BGA-254,5700,Audit Phone
            ,BadRow,eMMC,64 GB,N/A,BGA-153,1000,Skip
        """.trimIndent()
        val csvResult = IcCatalogManager.parseAndValidateImport(csv)
        assertNull(csvResult.errorMessage)
        assertEquals(1, csvResult.importedChips.size)
        assertEquals(1, csvResult.skippedCount)

        // Brand-Sharded JSON export -> re-import round-trip
        val exported = IcCatalogManager.exportBrandShardedJson(csvResult.importedChips)
        assertTrue(exported.contains("malik_ic_brand_shards_v1"))
        val reimported = IcCatalogManager.parseAndValidateImport(exported)
        assertNull(reimported.errorMessage)
        assertEquals("Brand-Sharded JSON", reimported.formatDetected)
        assertEquals(1, reimported.importedChips.size)
        assertEquals("AUDITTEST128", reimported.importedChips[0].partNumber)
    }
}
