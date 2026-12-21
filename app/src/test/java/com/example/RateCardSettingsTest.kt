package com.example

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.example.data.model.ScrapCategory
import com.example.data.model.ScrapRateItem
import com.example.ui.screens.RateItemCard
import com.example.ui.screens.formatRateValue
import com.example.ui.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h915dp")
class RateCardSettingsTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val sampleItem = ScrapRateItem(
        id = "test_board_1",
        name = "Test 5G Board",
        urduName = "ٹیسٹ 5 جی بورڈ",
        category = ScrapCategory.MOBILES,
        pricePkr = 18500.0,
        unit = "KG",
        changePkr = 250.0,
        lowRangePkr = 17000.0,
        highRangePkr = 20000.0,
        purityOrGrade = "Grade A",
        description = "Test board item"
    )

    @Test
    fun formatRateValueFormatsExactAndCompactNumbers() {
        assertEquals("18,500", formatRateValue(18500.0, compact = false))
        assertEquals("850", formatRateValue(850.0, compact = false))
        assertEquals("18.5k", formatRateValue(18500.0, compact = true))
        assertEquals("5k", formatRateValue(5000.0, compact = true))
        assertEquals("400k", formatRateValue(400000.0, compact = true))
        assertEquals("1.3M", formatRateValue(1250000.0, compact = true))
        assertEquals("850", formatRateValue(850.0, compact = true))
        assertEquals("0", formatRateValue(Double.NaN, compact = true))
    }

    @Test
    fun rateItemCardRespectsDefaultVisibleSettings() {
        composeTestRule.setContent {
            MyApplicationTheme {
                Surface(modifier = Modifier.fillMaxWidth()) {
                    RateItemCard(
                        item = sampleItem,
                        isAdminMode = false,
                        isFavorite = false,
                        showUrduSubtitles = true,
                        showPriceSpread = true,
                        compactNumbers = false,
                        hapticFeedbackEnabled = true,
                        onToggleFavorite = {},
                        onAddToCalc = {},
                        onInquire = {},
                        onEditRate = {}
                    )
                }
            }
        }

        composeTestRule.onNodeWithText("ٹیسٹ 5 جی بورڈ").assertIsDisplayed()
        composeTestRule.onNodeWithText("Rs. 18,500").assertIsDisplayed()
        composeTestRule.onNodeWithText("Range: Rs. 17,000 - 20,000").assertIsDisplayed()
    }

    @Test
    fun rateItemCardHidesUrduAndSpreadAndCompactsNumbersWhenConfigured() {
        composeTestRule.setContent {
            MyApplicationTheme {
                Surface(modifier = Modifier.fillMaxWidth()) {
                    RateItemCard(
                        item = sampleItem,
                        isAdminMode = false,
                        isFavorite = false,
                        showUrduSubtitles = false,
                        showPriceSpread = false,
                        compactNumbers = true,
                        hapticFeedbackEnabled = false,
                        onToggleFavorite = {},
                        onAddToCalc = {},
                        onInquire = {},
                        onEditRate = {}
                    )
                }
            }
        }

        composeTestRule.onNodeWithText("ٹیسٹ 5 جی بورڈ").assertDoesNotExist()
        composeTestRule.onNodeWithText("Rs. 18.5k").assertIsDisplayed()
        composeTestRule.onNodeWithText("Range:", substring = true).assertDoesNotExist()
    }
}
