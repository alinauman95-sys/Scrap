package com.example

import android.graphics.Bitmap
import android.graphics.Color
import com.example.data.repository.IcDecoderEngine
import com.example.data.repository.IcScannerEngine
import com.example.data.repository.IcVisionAiOcrService
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import com.example.ui.components.CameraChipScannerDialog
import com.example.ui.theme.MyApplicationTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class IcOcrUpgradeTest {

    @Test
    fun multiLineBlockReconstruction_joinsWrappedIcCodesAndSpacedTokens() {
        // Samsung 2-line wrapped marking inside one TextBlock: "KM8V8" + "001JM-B813"
        val singleWrapped = IcScannerEngine.evaluateMultiLineOcrBlocks(
            blockLines = listOf(
                listOf("SAMSUNG", "KM8V8", "001JM-B813", "KOREA")
            ),
            memoryOnly = true
        )
        assertNotNull(singleWrapped)
        assertTrue(singleWrapped!!.contains("KM8V8001JM"))

        // Spaced hyphenated SanDisk token on same line: "SDINBDG4 64G"
        val spacedToken = IcScannerEngine.evaluateMultiLineOcrBlocks(
            blockLines = listOf(
                listOf("SanDisk SDINBDG4 64G CHINA")
            ),
            memoryOnly = true
        )
        assertNotNull(spacedToken)
        assertTrue(spacedToken!!.startsWith("SDINBDG4"))

        // Multi-chip board extraction across separate blocks (Storage + CPU)
        val boardChips = IcScannerEngine.evaluateAllMultiLineOcrBlocks(
            blockLines = listOf(
                listOf("SK hynix", "H9QT0G", "ECN6X145"),
                listOf("Qualcomm", "SM7325", "AB")
            ),
            memoryOnly = false
        )
        assertTrue(boardChips.any { it.startsWith("H9QT0GECN6") })
        assertTrue(boardChips.any { it.startsWith("SM7325") })
    }

    @Test
    fun laserAliasVariants_normalizeCommonEtchingLookalikes() {
        // S read as 5 on SanDisk & SK Hynix, 8 read as B on CXMT & Kioxia
        val sandiskAliases = IcDecoderEngine.buildLaserAliasVariants("5DINBDG4-64G")
        assertTrue(sandiskAliases.any { it.startsWith("SDINBDG4") })

        val hynixAliases = IcDecoderEngine.buildLaserAliasVariants("H2857Q302BMR")
        assertTrue(hynixAliases.any { it.startsWith("H28S7Q302BMR") })

        val kioxiaAliases = IcDecoderEngine.buildLaserAliasVariants("THG8MFT0T4LBAIR")
        assertTrue(kioxiaAliases.any { it.startsWith("THGBMFT0T4LBAIR") })

        val cxmtAliases = IcDecoderEngine.buildLaserAliasVariants("CXDB8CCAM")
        assertTrue(cxmtAliases.any { it.startsWith("CXDBBCCAM") })
    }

    @Test
    fun bitmapPreprocessing_upscalesSharpensAndRotatesCleanly() {
        val smallBmp = Bitmap.createBitmap(180, 120, Bitmap.Config.ARGB_8888)
        smallBmp.eraseColor(Color.DKGRAY)
        for (x in 40 until 140) {
            smallBmp.setPixel(x, 60, Color.WHITE)
        }

        val upscaled = IcScannerEngine.upscaleBitmapForOcrIfSmall(smallBmp, minTargetDim = 720, maxDim = 1440)
        assertTrue(upscaled !== smallBmp)
        assertTrue(upscaled.width >= 300)
        assertTrue(upscaled.height >= 200)

        val sharpened = IcScannerEngine.applyUnsharpLaserFilter(upscaled)
        assertEquals(upscaled.width, sharpened.width)
        assertEquals(upscaled.height, sharpened.height)

        val rotated90 = IcScannerEngine.rotateBitmapDegrees(sharpened, 90f)
        assertEquals(sharpened.height, rotated90.width)
        assertEquals(sharpened.width, rotated90.height)

        val rotated180 = IcScannerEngine.rotateBitmapDegrees(sharpened, 180f)
        assertEquals(sharpened.width, rotated180.width)
        assertEquals(sharpened.height, rotated180.height)

        rotated180.recycle()
        rotated90.recycle()
        sharpened.recycle()
        upscaled.recycle()
        smallBmp.recycle()
    }

    @Test
    fun visionOcrJsonParser_handlesMultiChipReadableUnreadableAndMalformed() {
        val validJson = """
            {
              "readable": true,
              "primaryPartNumber": "KM8V8 001JM-B813",
              "partNumbers": ["KM8V8001JM-B813", "SM7325"],
              "notes": "2-line laser print crisp after upscale"
            }
        """.trimIndent()
        val parsed = IcVisionAiOcrService.parseVisionOcrJson(validJson)
        assertNotNull(parsed)
        assertTrue(parsed!!.readable)
        assertEquals("KM8V8001JM-B813", parsed.primaryPartNumber)
        assertEquals(listOf("KM8V8001JM-B813", "SM7325"), parsed.partNumbers)

        val unreadable = IcVisionAiOcrService.parseVisionOcrJson(
            """{"readable": false, "primaryPartNumber": "", "partNumbers": [], "notes": "Surface badly scratched"}"""
        )
        assertNotNull(unreadable)
        assertFalse(unreadable!!.readable)
        assertTrue(unreadable.partNumbers.isEmpty())

        assertNull(IcVisionAiOcrService.parseVisionOcrJson("{invalid-json"))

        val oversized = IcVisionAiOcrService.parseVisionOcrJson(
            """{"readable": true, "primaryPartNumber": "KM8V8\n001JM-${"X".repeat(120)}", "partNumbers": [${(1..60).joinToString(",") { "\"KM8V8001J$it\"" }}], "notes": "Line1\nLine2"}"""
        )
        assertNotNull(oversized)
        assertTrue(oversized!!.primaryPartNumber.length <= 48)
        assertFalse(oversized.primaryPartNumber.contains("\n"))
        assertTrue(oversized.partNumbers.size <= 41)
        assertFalse(oversized.notes.contains("\n"))
    }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class CameraFastVerifyAndDialogTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun isExactDatabaseCode_distinguishesVerifiedChipsFromNoise() {
        assertTrue(IcScannerEngine.isExactDatabaseCode("KM3V6001CM-B705"))
        assertTrue(IcScannerEngine.isExactDatabaseCode("KM3V6001CM"))
        assertTrue(IcScannerEngine.isExactDatabaseCode("H9QT0GECN6X145"))
        assertFalse(IcScannerEngine.isExactDatabaseCode("RANDOM999XYZ"))
        assertFalse(IcScannerEngine.isExactDatabaseCode("   "))
    }

    @Test
    fun cameraChipScannerDialog_rendersPermissionPromptGracefully() {
        composeTestRule.setContent {
            MyApplicationTheme {
                CameraChipScannerDialog(
                    onDismiss = {},
                    onChipScanned = {},
                    isUrdu = false
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Camera Permission Required").assertIsDisplayed()
        composeTestRule.onNodeWithTag("grant_camera_permission_button").assertIsDisplayed()
    }
}

