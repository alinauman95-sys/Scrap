package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Customer
import com.example.data.model.CustomerItemRateRecord
import com.example.data.model.DecodedIcChip
import com.example.data.model.ScrapLotItem
import com.example.data.model.ScrapRateItem
import com.example.data.repository.IcDecoderEngine
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GlassCardBg
import com.example.ui.theme.GlassCardBorder
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonMint
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RateDownRed
import java.util.Locale

private fun normalizePosKey(name: String): String =
    name.trim().lowercase(Locale.ROOT).replace(Regex("\\s+"), " ")

@Composable
fun QuickBillSearchCard(
    query: String,
    onQueryChange: (String) -> Unit,
    mandiRates: List<ScrapRateItem>,
    rememberedItems: List<CustomerItemRateRecord>,
    selectedCustomer: Customer?,
    isAdminMode: Boolean,
    autoApplyLastRate: Boolean,
    onToggleAutoApplyLastRate: (Boolean) -> Unit,
    onAddRateItem: (ScrapRateItem) -> Unit,
    onAddRememberedCustomItem: (CustomerItemRateRecord) -> Unit,
    onAddCustomFromQuery: (String) -> Unit = {},
    icCatalog: List<DecodedIcChip> = emptyList(),
    onAddDecodedIc: (DecodedIcChip) -> Unit = {},
    onOpenIcCamera: () -> Unit = {},
    isUrdu: Boolean = false,
    modifier: Modifier = Modifier
) {
    val rememberedMap = remember(rememberedItems) {
        rememberedItems.associateBy { normalizePosKey(it.itemName) }
    }

    val matchingRates = remember(query, mandiRates) {
        val clean = query.trim().lowercase(Locale.ROOT)
        if (clean.isEmpty()) {
            emptyList()
        } else {
            mandiRates.filter {
                it.name.lowercase(Locale.ROOT).contains(clean) ||
                    it.urduName.lowercase(Locale.ROOT).contains(clean) ||
                    it.purityOrGrade.lowercase(Locale.ROOT).contains(clean)
            }.take(6)
        }
    }

    val matchingCustomRemembered = remember(query, rememberedItems, matchingRates) {
        val clean = query.trim().lowercase(Locale.ROOT)
        if (clean.isEmpty()) {
            emptyList()
        } else {
            val catalogKeys = matchingRates.map { normalizePosKey(it.name) }.toSet()
            rememberedItems.filter {
                it.itemName.lowercase(Locale.ROOT).contains(clean) &&
                    normalizePosKey(it.itemName) !in catalogKeys
            }.take(4)
        }
    }

    val matchingDecodedIcs = remember(query, icCatalog) {
        val raw = query.trim()
        val compact = raw.uppercase(Locale.ROOT).replace(" ", "")
        if (compact.length < 3) {
            emptyList()
        } else {
            val lower = raw.lowercase(Locale.ROOT)
            val results = LinkedHashMap<String, DecodedIcChip>()

            // Instant exact / heuristic decode (handles laser aliases & unknown JEDEC codes too)
            val exactDecoded = runCatching {
                IcDecoderEngine.applyLiveRates(IcDecoderEngine.decode(compact))
            }.getOrNull()
            if (exactDecoded != null &&
                exactDecoded.partNumber.isNotBlank() &&
                !IcDecoderEngine.isUnverifiedChip(exactDecoded)
            ) {
                results[exactDecoded.partNumber.uppercase(Locale.ROOT)] = exactDecoded
            }

            // Fast catalog substring match (part number, capacity, brand, or CXDB8 alias)
            val cxdbAlias = if (lower.startsWith("cxdb8")) "cxdbb" + lower.removePrefix("cxdb8") else null
            for (chip in icCatalog) {
                if (results.size >= 5) break
                val key = chip.partNumber.uppercase(Locale.ROOT)
                if (key in results) continue
                val matches = chip.partNumber.contains(lower, ignoreCase = true) ||
                    chip.manufacturer.contains(lower, ignoreCase = true) ||
                    chip.romCapacity.contains(lower, ignoreCase = true) ||
                    chip.ramCapacity.contains(lower, ignoreCase = true) ||
                    chip.chipType.contains(lower, ignoreCase = true) ||
                    (cxdbAlias != null && chip.partNumber.contains(cxdbAlias, ignoreCase = true))
                if (matches) {
                    results[key] = chip
                }
            }
            results.values.toList()
        }
    }

    val featuredQuickItems = remember(mandiRates) {
        mandiRates.filter { it.isFeatured || it.isHotDemand }.take(6).ifEmpty { mandiRates.take(6) }
    }

    Surface(
        color = GlassCardBg,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, GlassCardBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Bolt,
                        contentDescription = null,
                        tint = GoldAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Quick Bill (فوری بل)",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = PureWhite
                    )
                }

                if (isAdminMode && selectedCustomer != null) {
                    Surface(
                        color = if (autoApplyLastRate) CyberCyan.copy(alpha = 0.2f) else PureWhite.copy(alpha = 0.06f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(
                            1.dp,
                            if (autoApplyLastRate) CyberCyan else PureWhite.copy(alpha = 0.15f)
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onToggleAutoApplyLastRate(!autoApplyLastRate) }
                            .testTag("pos_auto_last_rate_toggle")
                    ) {
                        Text(
                            text = if (autoApplyLastRate) "📌 Last Rate: AUTO" else "📊 Mandi Rate",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (autoApplyLastRate) CyberCyan else PureWhite.copy(alpha = 0.7f),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = {
                    Text(
                        text = if (isUrdu) "بورڈ، آئی سی (KMQE, KM8V) یا کاپر تلاش کریں..."
                        else "Search board, IC (KMQE, KM8V), copper...",
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = NeonMint,
                        modifier = Modifier.size(18.dp)
                    )
                },
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (query.isNotEmpty()) {
                            IconButton(
                                onClick = { onQueryChange("") },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear search",
                                    tint = PureWhite.copy(alpha = 0.6f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = onOpenIcCamera,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("pos_quick_scan_ic_btn")
                        ) {
                            Surface(
                                color = EmeraldPrimary.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(9.dp),
                                border = BorderStroke(1.dp, NeonMint.copy(alpha = 0.65f)),
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CameraAlt,
                                    contentDescription = if (isUrdu) "کیمرہ سے آئی سی اسکین کریں" else "Scan IC with Camera",
                                    tint = NeonMint,
                                    modifier = Modifier.padding(7.dp)
                                )
                            }
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pos_quick_search_input")
            )

            // Customer's Remembered Frequent Items Strip (Admin Mode)
            if (isAdminMode && selectedCustomer != null && rememberedItems.isNotEmpty() && query.isBlank()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = null,
                            tint = CyberCyan,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${selectedCustomer.name} — Last Rates (پچھلے ریٹس)",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CyberCyan
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        rememberedItems.take(10).forEach { rec ->
                            Surface(
                                color = CyberCyan.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onAddRememberedCustomItem(rec) }
                                    .testTag("quick_customer_item_${rec.itemKey}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Add ${rec.itemName}",
                                        tint = NeonMint,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "${rec.itemName.take(22)} • Rs. ${rec.lastRatePkr.toInt()}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = PureWhite,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Search Results OR Top Featured Quick-Add Chips
            if (query.isNotBlank()) {
                val trimmedQuery = query.trim()
                val hasExactMatch = matchingRates.any { it.name.equals(trimmedQuery, ignoreCase = true) } ||
                    matchingCustomRemembered.any { it.itemName.equals(trimmedQuery, ignoreCase = true) } ||
                    matchingDecodedIcs.any { it.partNumber.equals(trimmedQuery, ignoreCase = true) }

                if (matchingRates.isEmpty() && matchingCustomRemembered.isEmpty() && matchingDecodedIcs.isEmpty()) {
                    Surface(
                        color = NeonMint.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, NeonMint.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onAddCustomFromQuery(trimmedQuery) }
                            .testTag("quick_search_add_custom_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Not in list — Add \"$trimmedQuery\"",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = PureWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                color = NeonMint,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "+ Custom",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.Black,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        // Verified IC Decoder Matches (1-tap straight into bill!)
                        if (matchingDecodedIcs.isNotEmpty()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(top = 2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Memory,
                                    contentDescription = null,
                                    tint = CyberCyan,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = if (isUrdu) "آئی سی ڈیکوڈر (${matchingDecodedIcs.size}) — 1 ٹیپ بل میں شامل"
                                    else "IC Decoder (${matchingDecodedIcs.size}) — Tap to add to bill",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CyberCyan
                                )
                            }
                            matchingDecodedIcs.forEachIndexed { idx, chip ->
                                val capLabel = IcDecoderEngine.getDisplayCapacityLabel(chip)
                                val isDiscreteRam = IcDecoderEngine.isDiscreteRamChip(chip)
                                val isUfs = !isDiscreteRam && chip.chipType.contains("UFS", ignoreCase = true)
                                val rememberedIc = rememberedMap[normalizePosKey("IC: ${chip.partNumber} ($capLabel)")]
                                val effectivePrice = if (autoApplyLastRate && rememberedIc != null) {
                                    rememberedIc.lastRatePkr
                                } else {
                                    chip.scrapValuePkr
                                }
                                val accentColor = when {
                                    isDiscreteRam -> PureWhite.copy(alpha = 0.5f)
                                    isUfs -> CyberCyan
                                    else -> NeonMint
                                }

                                Surface(
                                    color = accentColor.copy(alpha = 0.11f),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable(enabled = !isDiscreteRam && effectivePrice > 0.0) {
                                            onAddDecodedIc(chip)
                                        }
                                        .testTag(
                                            if (idx == 0) "pos_quick_ic_exact_match"
                                            else "pos_quick_ic_add_${chip.partNumber.lowercase(Locale.ROOT)}"
                                        )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                Text(
                                                    text = chip.partNumber,
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = PureWhite,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Surface(
                                                    color = accentColor.copy(alpha = 0.22f),
                                                    shape = RoundedCornerShape(4.dp)
                                                ) {
                                                    Text(
                                                        text = capLabel,
                                                        fontSize = 9.5.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = accentColor,
                                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = buildString {
                                                    append("${chip.manufacturer} • ${chip.chipType}")
                                                    if (isDiscreteRam) append(" • RAM Only")
                                                    else if (rememberedIc != null) append(" • 📌 Last Rs. ${rememberedIc.lastRatePkr.toInt()}")
                                                },
                                                fontSize = 10.sp,
                                                color = PureWhite.copy(alpha = 0.72f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Surface(
                                            color = if (isDiscreteRam || effectivePrice <= 0.0) {
                                                PureWhite.copy(alpha = 0.08f)
                                            } else {
                                                accentColor.copy(alpha = 0.22f)
                                            },
                                            shape = RoundedCornerShape(6.dp),
                                            border = BorderStroke(
                                                1.dp,
                                                if (isDiscreteRam || effectivePrice <= 0.0) {
                                                    PureWhite.copy(alpha = 0.2f)
                                                } else {
                                                    accentColor.copy(alpha = 0.65f)
                                                }
                                            )
                                        ) {
                                            Text(
                                                text = if (isDiscreteRam || effectivePrice <= 0.0) {
                                                    "RAM Rs. 0"
                                                } else {
                                                    "+ Rs. ${effectivePrice.toInt()}"
                                                },
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    fontFeatureSettings = "tnum"
                                                ),
                                                color = if (isDiscreteRam || effectivePrice <= 0.0) {
                                                    PureWhite.copy(alpha = 0.65f)
                                                } else {
                                                    accentColor
                                                },
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        matchingCustomRemembered.forEach { rec ->
                            Surface(
                                color = CyberCyan.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onAddRememberedCustomItem(rec) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = rec.itemName,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = PureWhite,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "📌 Customer Last Rate: Rs. ${rec.lastRatePkr.toInt()} / ${rec.unit}",
                                            fontSize = 10.5.sp,
                                            color = CyberCyan
                                        )
                                    }
                                    Surface(
                                        color = NeonMint,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = "+ Add",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.Black,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }

                        matchingRates.forEach { rateItem ->
                            val remembered = rememberedMap[normalizePosKey(rateItem.name)]
                            val displayPrice = if (autoApplyLastRate && remembered != null) {
                                remembered.lastRatePkr
                            } else {
                                rateItem.pricePkr
                            }
                            Surface(
                                color = PureWhite.copy(alpha = 0.05f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.1f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onAddRateItem(rateItem) }
                                    .testTag("quick_search_add_${rateItem.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = rateItem.name,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = PureWhite,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Mandi: Rs. ${rateItem.pricePkr.toInt()}/${rateItem.unit}",
                                                fontSize = 10.5.sp,
                                                color = PureWhite.copy(alpha = 0.65f)
                                            )
                                            if (remembered != null) {
                                                Text(
                                                    text = "📌 Last: Rs. ${remembered.lastRatePkr.toInt()}",
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = CyberCyan
                                                )
                                            }
                                        }
                                    }

                                    Surface(
                                        color = NeonMint.copy(alpha = 0.2f),
                                        shape = RoundedCornerShape(6.dp),
                                        border = BorderStroke(1.dp, NeonMint.copy(alpha = 0.55f))
                                    ) {
                                        Text(
                                            text = "+ Rs. ${displayPrice.toInt()}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = NeonMint,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                        if (!hasExactMatch) {
                            Surface(
                                color = PureWhite.copy(alpha = 0.04f),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, NeonMint.copy(alpha = 0.3f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onAddCustomFromQuery(trimmedQuery) }
                                    .testTag("quick_search_add_custom_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "+ Add Custom \"$trimmedQuery\"",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = NeonMint,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // Quick-Tap Popular Mandi Shortcuts
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    featuredQuickItems.forEach { item ->
                        val remembered = rememberedMap[normalizePosKey(item.name)]
                        val effectiveRate = if (autoApplyLastRate && remembered != null) {
                            remembered.lastRatePkr
                        } else {
                            item.pricePkr
                        }
                        Surface(
                            color = PureWhite.copy(alpha = 0.05f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(
                                1.dp,
                                if (remembered != null) CyberCyan.copy(alpha = 0.45f) else PureWhite.copy(alpha = 0.12f)
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onAddRateItem(item) }
                                .testTag("quick_popular_${item.id}")
                        ) {
                            Text(
                                text = "+ ${item.name.take(18)} • ${effectiveRate.toInt()}",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (remembered != null) CyberCyan else PureWhite.copy(alpha = 0.85f),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EditLotItemDialog(
    item: ScrapLotItem,
    customerLastRate: CustomerItemRateRecord?,
    mandiRatePkr: Double?,
    onSave: (unitPricePkr: Double, quantity: Double, deductionPercent: Double, unit: String) -> Unit,
    onDismiss: () -> Unit
) {
    var rateInput by remember(item.id) {
        mutableStateOf(
            if (item.unitPricePkr % 1.0 == 0.0) item.unitPricePkr.toInt().toString() else item.unitPricePkr.toString()
        )
    }
    var qtyInput by remember(item.id) {
        mutableStateOf(
            if (item.quantity % 1.0 == 0.0) item.quantity.toInt().toString() else item.quantity.toString()
        )
    }
    var unitInput by remember(item.id) { mutableStateOf(item.unit) }
    var dedInput by remember(item.id) {
        mutableStateOf(
            if (item.deductionPercent % 1.0 == 0.0) item.deductionPercent.toInt().toString() else item.deductionPercent.toString()
        )
    }

    val previewPrice = rateInput.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 } ?: item.unitPricePkr
    val previewQty = qtyInput.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 } ?: item.quantity
    val previewDed = (dedInput.toDoubleOrNull()?.takeIf { it.isFinite() } ?: 0.0).coerceIn(0.0, 90.0)
    val previewNet = (previewPrice * previewQty) * (1.0 - previewDed / 100.0)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            border = BorderStroke(1.dp, GlassCardBorder),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 500.dp)
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Edit Item: ${item.name.take(28)}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close Edit Item",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                HorizontalDivider()

                if (customerLastRate != null || (mandiRatePkr != null && mandiRatePkr > 0.0)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (customerLastRate != null) {
                            FilterChip(
                                selected = previewPrice.toInt() == customerLastRate.lastRatePkr.toInt(),
                                onClick = { rateInput = customerLastRate.lastRatePkr.toInt().toString() },
                                label = { Text("📌 Last: Rs. ${customerLastRate.lastRatePkr.toInt()}", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CyberCyan.copy(alpha = 0.22f),
                                    selectedLabelColor = CyberCyan
                                )
                            )
                        }
                        if (mandiRatePkr != null && mandiRatePkr > 0.0) {
                            FilterChip(
                                selected = previewPrice.toInt() == mandiRatePkr.toInt(),
                                onClick = { rateInput = mandiRatePkr.toInt().toString() },
                                label = { Text("📊 Mandi: Rs. ${mandiRatePkr.toInt()}", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonMint.copy(alpha = 0.2f),
                                    selectedLabelColor = NeonMint
                                )
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = rateInput,
                        onValueChange = { rateInput = it },
                        label = { Text("Rate (PKR)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1.2f)
                            .testTag("edit_item_rate_input")
                    )
                    OutlinedTextField(
                        value = unitInput,
                        onValueChange = { unitInput = it },
                        label = { Text("Unit") },
                        singleLine = true,
                        modifier = Modifier.weight(0.8f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = qtyInput,
                        onValueChange = { qtyInput = it },
                        label = { Text("Qty / Weight") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("edit_item_qty_input")
                    )
                    OutlinedTextField(
                        value = dedInput,
                        onValueChange = { dedInput = it },
                        label = { Text("Cut %") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("edit_item_deduction_input")
                    )
                }

                // Quick Qty & Cut Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    listOf(0.5, 1.0, 5.0, 10.0).forEach { addDelta ->
                        Surface(
                            color = PureWhite.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable {
                                    val base = qtyInput.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0
                                    val next = (base + addDelta).coerceIn(0.1, 100_000.0)
                                    qtyInput = if (next % 1.0 == 0.0) next.toInt().toString() else String.format(Locale.US, "%.2f", next).trimEnd('0').trimEnd('.')
                                }
                        ) {
                            Text(
                                text = "+${if (addDelta % 1.0 == 0.0) addDelta.toInt() else addDelta}",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = NeonMint,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                            )
                        }
                    }
                    listOf(0, 2, 5, 10).forEach { cutPct ->
                        Surface(
                            color = if (previewDed.toInt() == cutPct) RateDownRed.copy(alpha = 0.2f) else PureWhite.copy(alpha = 0.06f),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { dedInput = cutPct.toString() }
                        ) {
                            Text(
                                text = "${cutPct}% cut",
                                fontSize = 10.5.sp,
                                color = if (cutPct == 0) NeonMint else RateDownRed,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                Surface(
                    color = NeonMint.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Updated Net: Rs. ${previewNet.toInt()} PKR",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        color = NeonMint,
                        modifier = Modifier.padding(8.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val finalPrice = rateInput.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 } ?: item.unitPricePkr
                            val finalQty = qtyInput.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 } ?: item.quantity
                            val finalDed = (dedInput.toDoubleOrNull()?.takeIf { it.isFinite() } ?: 0.0).coerceIn(0.0, 90.0)
                            onSave(finalPrice, finalQty, finalDed, unitInput.ifBlank { item.unit })
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonMint, contentColor = Color.Black),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("save_edited_lot_item_btn")
                    ) {
                        Text("Update Item", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun KhataBakayaSummaryBanner(
    totalCustomers: Int,
    udhaarCustomersCount: Int,
    totalBakayaUdhaarPkr: Double,
    onlyUdhaarFilter: Boolean,
    onToggleUdhaarFilter: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (totalBakayaUdhaarPkr > 0) RateDownRed.copy(alpha = 0.12f) else NeonMint.copy(alpha = 0.1f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(
            1.dp,
            if (totalBakayaUdhaarPkr > 0) RateDownRed.copy(alpha = 0.45f) else NeonMint.copy(alpha = 0.4f)
        ),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "کل بقایا کھاتہ ادھار (Total Bakaya Udhaar)",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PureWhite.copy(alpha = 0.8f)
                    )
                    Text(
                        text = "Rs. ${java.text.NumberFormat.getNumberInstance(java.util.Locale.US).format(kotlin.math.round(totalBakayaUdhaarPkr).toLong())} PKR",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        color = if (totalBakayaUdhaarPkr > 0) RateDownRed else NeonMint,
                        modifier = Modifier.testTag("khata_total_bakaya_text")
                    )
                }
                Text(
                    text = "$udhaarCustomersCount Udhaar Parties",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoldAccent
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = !onlyUdhaarFilter,
                    onClick = { onToggleUdhaarFilter(false) },
                    label = { Text("All ($totalCustomers)", fontSize = 11.sp) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                )
                FilterChip(
                    selected = onlyUdhaarFilter,
                    onClick = { onToggleUdhaarFilter(true) },
                    label = { Text("Udhaar Bakaya ($udhaarCustomersCount)", fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = RateDownRed.copy(alpha = 0.25f),
                        selectedLabelColor = RateDownRed
                    ),
                    modifier = Modifier
                        .weight(1.3f)
                        .heightIn(min = 48.dp)
                        .testTag("khata_filter_udhaar_chip")
                )
            }
        }
    }
}
