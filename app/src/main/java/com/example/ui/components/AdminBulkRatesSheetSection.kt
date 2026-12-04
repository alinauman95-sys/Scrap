package com.example.ui.components

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ScrapCategory
import com.example.data.model.ScrapRateItem
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.FastMotion
import com.example.ui.viewmodel.ScrapViewModel
import kotlin.math.abs
import kotlin.math.roundToInt

private fun formatEditablePrice(price: Double): String {
    return if (abs(price - price.roundToInt().toDouble()) < 0.05) {
        price.roundToInt().toString()
    } else {
        String.format(java.util.Locale.US, "%.1f", price)
    }
}

@Composable
fun AdminBulkRatesSheetSection(
    viewModel: ScrapViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val allRates by viewModel.allRates.collectAsState()
    val isUrdu by viewModel.isUrdu.collectAsState()
    val marketSignal by viewModel.marketSignal.collectAsState()
    val isRefreshingSignal by viewModel.isRefreshingMarketSignal.collectAsState()

    androidx.compose.runtime.LaunchedEffect(Unit) {
        viewModel.refreshLiveMacroSignals(context, forceNetwork = false)
    }

    var searchQuery by remember { mutableStateOf("") }
    var selectedCat by remember { mutableStateOf(ScrapCategory.ALL) }

    // Draft prices keyed by item.id (only populated / updated when Admin types into a row)
    val draftTextById = remember { mutableStateMapOf<String, String>() }

    val filteredRates = remember(allRates, searchQuery, selectedCat) {
        val q = searchQuery.trim().lowercase()
        allRates.filter { item ->
            val matchCat = selectedCat == ScrapCategory.ALL || item.category == selectedCat
            val matchQuery = q.isEmpty() ||
                item.name.lowercase().contains(q) ||
                item.urduName.lowercase().contains(q) ||
                item.purityOrGrade.lowercase().contains(q)
            matchCat && matchQuery
        }
    }

    // Calculate valid modified entries + invalid rows
    val pendingUpdates = mutableMapOf<String, Double>()
    val invalidIds = mutableSetOf<String>()
    allRates.forEach { item ->
        val draft = draftTextById[item.id] ?: return@forEach
        val trimmed = draft.trim()
        val originalStr = formatEditablePrice(item.pricePkr)
        if (trimmed == originalStr) return@forEach

        val parsed = trimmed.toDoubleOrNull()
        if (parsed == null || !parsed.isFinite() || parsed <= 0.0 || parsed > 100_000_000.0) {
            invalidIds.add(item.id)
        } else if (abs(parsed - item.pricePkr) >= 0.05) {
            pendingUpdates[item.id] = parsed
        }
    }

    val changedCount = pendingUpdates.size
    val hasErrors = invalidIds.isNotEmpty()

    fun saveAllPending() {
        focusManager.clearFocus()
        if (hasErrors) {
            Toast.makeText(
                context,
                if (isUrdu) "براہ کرم سرخ باکس میں درست قیمت درج کریں" else "Please fix invalid price entries highlighted in red",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        if (changedCount == 0) {
            Toast.makeText(
                context,
                if (isUrdu) "ابھی تک کسی آئٹم کا ریٹ تبدیل نہیں کیا گیا" else "No rate changes to save yet",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        val count = viewModel.bulkUpdateAllRates(context, pendingUpdates)
        if (count > 0) {
            draftTextById.clear()
            Toast.makeText(
                context,
                if (isUrdu) "$count آئٹمز کے ریٹس ایک ساتھ اپڈیٹ اور کلاؤڈ پر شائع ہو گئے!" else "Updated & synced $count item rates to Cloud!",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("admin_bulk_rates_sheet")
    ) {
        // Top Control Panel
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 3.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.EditNote,
                            contentDescription = null,
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text(
                                text = if (isUrdu) "ایک ہی صفحے پر تمام ریٹس بدلیں" else "1-Page All Rates Editor",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isUrdu) "جتنے چاہیں ریٹس لکھیں اور آخر میں Save All دبائیں" else "Edit multiple prices directly, then save all in 1 tap",
                                fontSize = 10.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (changedCount > 0) EmeraldPrimary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = if (changedCount > 0) "$changedCount Edited" else "${allRates.size} Items",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (changedCount > 0) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                // Compact Leading Signal Strip (Gold + USD + Outlook) for Admin before setting rates
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("bulk_macro_signal_strip")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 10.dp, end = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val macro = marketSignal.macroQuote
                        val goldSummary = if (macro.goldOzUsd != null) {
                            "Gold $${"%,.0f".format(macro.goldOzUsd)}"
                        } else {
                            "Tola ${(macro.estimatedGoldTolaPkr / 1000.0).roundToInt()}k"
                        }
                        val usdSummary = macro.usdPkrRate?.let { "USD ${"%.1f".format(it)}" } ?: "USD --"
                        Text(
                            text = "${marketSignal.outlook.shortBadge} • $goldSummary | $usdSummary",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { viewModel.refreshLiveMacroSignals(context, forceNetwork = true) },
                            enabled = !isRefreshingSignal,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("bulk_refresh_macro_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Refresh Gold & USD",
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }

                // Search + Save Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                if (isUrdu) "آئٹم تلاش کریں..." else "Filter items (EMCP, Board...)",
                                fontSize = 12.sp
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear search", modifier = Modifier.size(16.dp))
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("bulk_rates_search_input")
                    )

                    if (changedCount > 0 || hasErrors) {
                        OutlinedButton(
                            onClick = {
                                focusManager.clearFocus()
                                draftTextById.clear()
                            },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("bulk_reset_edits_btn")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "Reset edits", modifier = Modifier.size(16.dp))
                        }
                    }
                }

                // Category Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ScrapCategory.values().forEach { cat ->
                        val isSelected = selectedCat == cat
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedCat = cat },
                            label = { Text("${cat.iconEmoji} ${cat.displayName}", fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldPrimary,
                                selectedLabelColor = Color.White
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = if (isSelected) EmeraldPrimary else MaterialTheme.colorScheme.outline
                            )
                        )
                    }
                }
            }
        }

        // Scrollable Sheet of All Items
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("bulk_rates_list"),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filteredRates, key = { it.id }) { item ->
                val currentText = draftTextById[item.id] ?: formatEditablePrice(item.pricePkr)
                val isModified = pendingUpdates.containsKey(item.id)
                val isInvalid = invalidIds.contains(item.id)
                val newPrice = pendingUpdates[item.id]

                BulkRateRowCard(
                    item = item,
                    priceText = currentText,
                    newPrice = newPrice,
                    isModified = isModified,
                    isInvalid = isInvalid,
                    isUrdu = isUrdu,
                    onPriceChange = { raw ->
                        val filtered = buildString {
                            var dotSeen = false
                            for (ch in raw) {
                                if (ch.isDigit()) {
                                    append(ch)
                                } else if (ch == '.' && !dotSeen) {
                                    dotSeen = true
                                    append(ch)
                                }
                            }
                        }.take(10)
                        draftTextById[item.id] = filtered
                    },
                    onRevert = {
                        draftTextById.remove(item.id)
                    }
                )
            }

            item {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        // Bottom Sticky Save Bar
        AnimatedVisibility(
            visible = changedCount > 0 || hasErrors,
            enter = FastMotion.fastFadeSlideIn(offsetDivisor = 2, fromTop = false),
            exit = FastMotion.fastFadeSlideOut(offsetDivisor = 2, toTop = false)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp,
                shadowElevation = 8.dp,
                border = BorderStroke(1.dp, if (hasErrors) MaterialTheme.colorScheme.error else EmeraldPrimary.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (hasErrors) {
                                if (isUrdu) "${invalidIds.size} آئٹمز کی قیمت غلط ہے" else "${invalidIds.size} invalid price entry"
                            } else {
                                if (isUrdu) "$changedCount آئٹمز تبدیل ہو چکے ہیں" else "$changedCount rate(s) ready to publish"
                            },
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (hasErrors) MaterialTheme.colorScheme.error else EmeraldPrimary
                        )
                        Text(
                            text = if (isUrdu) "محفوظ کرنے پر کسٹمرز کو فوراً لائیو ریٹس نظر آئیں گے" else "Syncs immediately to all customers",
                            fontSize = 10.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Button(
                        onClick = { saveAllPending() },
                        enabled = !hasErrors && changedCount > 0,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldPrimary,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("bulk_save_all_rates_btn")
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isUrdu) "سب محفوظ کریں ($changedCount)" else "Save All ($changedCount)",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BulkRateRowCard(
    item: ScrapRateItem,
    priceText: String,
    newPrice: Double?,
    isModified: Boolean,
    isInvalid: Boolean,
    isUrdu: Boolean,
    onPriceChange: (String) -> Unit,
    onRevert: () -> Unit
) {
    val borderColor = when {
        isInvalid -> MaterialTheme.colorScheme.error
        isModified -> EmeraldPrimary
        else -> MaterialTheme.colorScheme.outlineVariant
    }
    val containerColor = when {
        isInvalid -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f)
        isModified -> EmeraldPrimary.copy(alpha = 0.08f)
        else -> MaterialTheme.colorScheme.surface
    }

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(if (isModified || isInvalid) 1.5.dp else 1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("bulk_rate_row_${item.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = item.name,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (item.urduName.isNotBlank()) {
                    Text(
                        text = item.urduName,
                        fontSize = 11.sp,
                        color = EmeraldPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${item.category.iconEmoji} / ${item.unit}",
                        fontSize = 10.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "• Old: Rs. ${"%,.0f".format(item.pricePkr)}",
                        fontSize = 10.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (isModified && newPrice != null) {
                    val diff = newPrice - item.pricePkr
                    val diffPositive = diff >= 0
                    val diffColor = if (diffPositive) EmeraldPrimary else MaterialTheme.colorScheme.error
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = diffColor.copy(alpha = 0.14f),
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        Text(
                            text = "${if (diffPositive) "+" else ""}Rs. ${"%,.0f".format(diff)}",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = diffColor,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                } else if (isInvalid) {
                    Text(
                        text = if (isUrdu) "درست رقم لکھیں (> 0)" else "Enter valid price (> 0)",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                OutlinedTextField(
                    value = priceText,
                    onValueChange = onPriceChange,
                    prefix = {
                        Text(
                            text = "Rs.",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    singleLine = true,
                    isError = isInvalid,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier
                        .width(122.dp)
                        .testTag("bulk_price_input_${item.id}")
                )

                if (isModified || isInvalid) {
                    IconButton(
                        onClick = onRevert,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("bulk_revert_${item.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Undo item change",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
