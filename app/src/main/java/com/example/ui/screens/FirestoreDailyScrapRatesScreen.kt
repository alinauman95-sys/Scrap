package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingFlat
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ScrapRateItem
import com.example.data.repository.FirestoreDailyRatesRepository
import com.example.data.repository.FirestoreRatesState
import com.example.data.repository.MobileComponentFilter
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GlassCardBg
import com.example.ui.theme.GlassCardBorder
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.NeonMint
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RateDownRed
import com.example.ui.theme.RateUpGreen
import com.example.ui.theme.TextMutedDark
import com.example.ui.viewmodel.RateSortOrder
import com.example.ui.viewmodel.ScrapViewModel

/**
 * Screen that fetches and displays the current daily scrap rates for various mobile components using Firestore.
 */
@Composable
fun FirestoreDailyScrapRatesScreen(
    viewModel: ScrapViewModel,
    onNavigateToCalculator: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        FirestoreDailyRatesComponent(
            viewModel = viewModel,
            onNavigateToCalculator = onNavigateToCalculator,
            modifier = Modifier.fillMaxSize()
        )
    }
}

/**
 * Embeddable Component that fetches and displays real-time Firestore daily scrap rates for mobile components.
 */
@Composable
fun FirestoreDailyRatesComponent(
    viewModel: ScrapViewModel,
    onNavigateToCalculator: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val ratesState by viewModel.firestoreRatesState.collectAsState()
    val isUrdu by viewModel.isUrdu.collectAsState()

    var selectedFilter by remember { mutableStateOf(MobileComponentFilter.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    var sortOrder by remember { mutableStateOf(RateSortOrder.PRICE_HIGH_LOW) }
    var showSortMenu by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 4.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 1. Cloud Connection Status & Refresh Header Bar
            item {
                FirestoreConnectionStatusBar(
                    state = ratesState,
                    onRefresh = {
                        viewModel.refreshFirestoreDailyRates(context)
                        Toast.makeText(context, "Fetching latest scrap rates from Firestore cloud...", Toast.LENGTH_SHORT).show()
                    }
                )
            }

            // 2. Summary Metrics Strip (Total Mobile Parts, Average Rate, Top Daily Gainer)
            if (ratesState is FirestoreRatesState.Success) {
                val success = ratesState as FirestoreRatesState.Success
                item {
                    FirestoreSummaryMetricsBar(
                        totalCount = success.totalCount,
                        avgPrice = success.averagePricePkr,
                        topGainer = success.topGainer
                    )
                }
            }

            // 3. Search Field & Sort Button
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text("Search mobile scrap boards, ICs, batteries...", fontSize = 12.sp, color = Color(0xFF64748B))
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = "Clear",
                                        tint = Color(0xFF64748B),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                            focusedIndicatorColor = EmeraldPrimary,
                            unfocusedIndicatorColor = MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("firestore_rates_search_input")
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    // Sort Button
                    Box {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { showSortMenu = true }
                                .testTag("firestore_rates_sort_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.FilterList,
                                    contentDescription = "Sort Rates",
                                    tint = EmeraldPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = showSortMenu,
                            onDismissRequest = { showSortMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Price: High to Low") },
                                onClick = {
                                    sortOrder = RateSortOrder.PRICE_HIGH_LOW
                                    showSortMenu = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Price: Low to High") },
                                onClick = {
                                    sortOrder = RateSortOrder.PRICE_LOW_HIGH
                                    showSortMenu = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Biggest Gain Today") },
                                onClick = {
                                    sortOrder = RateSortOrder.BIGGEST_GAIN
                                    showSortMenu = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Default Mandi Catalog") },
                                onClick = {
                                    sortOrder = RateSortOrder.DEFAULT
                                    showSortMenu = false
                                }
                            )
                        }
                    }
                }
            }

            // 4. Mobile Component Category Filter Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MobileComponentFilter.values().forEach { filter ->
                        val isSelected = selectedFilter == filter
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { selectedFilter = filter }
                                .testTag("mobile_filter_${filter.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(filter.emoji, fontSize = 12.sp)
                                Text(
                                    text = if (isUrdu) filter.urduName else filter.displayName,
                                    fontSize = 11.5.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // 5. Rates List Rendering based on Firestore State
            when (val state = ratesState) {
                is FirestoreRatesState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(
                                    color = EmeraldPrimary,
                                    strokeWidth = 3.dp,
                                    modifier = Modifier.size(36.dp)
                                )
                                Text(
                                    text = "Connecting to Firestore cloud rates...",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                is FirestoreRatesState.Error -> {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CloudOff,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = "Firestore Sync Notice",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onErrorContainer
                                        )
                                        Text(
                                            text = "Showing cached offline rates. Tap refresh to retry cloud stream.",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.85f)
                                        )
                                    }
                                }
                                OutlinedButton(
                                    onClick = { viewModel.refreshFirestoreDailyRates(context) },
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                                ) {
                                    Text("Retry", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    // Render cached items
                    val filtered = FirestoreDailyRatesRepository.filterMobileRates(
                        allRates = state.cachedRates,
                        filter = selectedFilter,
                        query = searchQuery
                    )
                    renderRatesItems(
                        items = filtered,
                        sortOrder = sortOrder,
                        viewModel = viewModel,
                        context = context,
                        onNavigateToCalculator = onNavigateToCalculator
                    )
                }

                is FirestoreRatesState.Success -> {
                    val filtered = FirestoreDailyRatesRepository.filterMobileRates(
                        allRates = state.rates,
                        filter = selectedFilter,
                        query = searchQuery
                    )

                    val sorted = when (sortOrder) {
                        RateSortOrder.PRICE_HIGH_LOW -> filtered.sortedByDescending { it.pricePkr }
                        RateSortOrder.PRICE_LOW_HIGH -> filtered.sortedBy { it.pricePkr }
                        RateSortOrder.BIGGEST_GAIN -> filtered.sortedByDescending { it.changePkr }
                        RateSortOrder.DEFAULT -> filtered
                    }

                    if (sorted.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 40.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No mobile scrap components found matching \"$searchQuery\"",
                                    fontSize = 12.sp,
                                    color = Color(0xFF64748B)
                                )
                            }
                        }
                    } else {
                        items(sorted, key = { it.id }) { item ->
                            MobileScrapRateCard(
                                item = item,
                                onAddToLot = {
                                    viewModel.addRateToLot(item, 1.0)
                                    Toast.makeText(context, "Added ${item.name} to POS Lot!", Toast.LENGTH_SHORT).show()
                                    onNavigateToCalculator()
                                },
                                onWhatsAppInquire = {
                                    val msg = "Assalam-o-Alaikum Malik Mobile IC Dealers,\n\nI am inquiring about the current Firestore scrap rate for:\n📱 *${item.name}* (${item.urduName})\n💰 Listed Rate: *Rs. ${item.pricePkr.toInt()} / ${item.unit}*\n🏷️ Purity: ${item.purityOrGrade}\n\nI have scrap pieces/lot ready for sale. Please confirm today's purchase quote."
                                    viewModel.contactPreferredDealerWhatsApp(context, msg)
                                }
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(70.dp))
            }
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.renderRatesItems(
    items: List<ScrapRateItem>,
    sortOrder: RateSortOrder,
    viewModel: ScrapViewModel,
    context: android.content.Context,
    onNavigateToCalculator: () -> Unit
) {
    val sorted = when (sortOrder) {
        RateSortOrder.PRICE_HIGH_LOW -> items.sortedByDescending { it.pricePkr }
        RateSortOrder.PRICE_LOW_HIGH -> items.sortedBy { it.pricePkr }
        RateSortOrder.BIGGEST_GAIN -> items.sortedByDescending { it.changePkr }
        RateSortOrder.DEFAULT -> items
    }

    items(sorted, key = { it.id }) { item ->
        MobileScrapRateCard(
            item = item,
            onAddToLot = {
                viewModel.addRateToLot(item, 1.0)
                Toast.makeText(context, "Added ${item.name} to POS Lot!", Toast.LENGTH_SHORT).show()
                onNavigateToCalculator()
            },
            onWhatsAppInquire = {
                val msg = "Assalam-o-Alaikum Malik Mobile IC Dealers,\n\nI am inquiring about the scrap rate for:\n📱 *${item.name}* (${item.urduName})\n💰 Rate: *Rs. ${item.pricePkr.toInt()} / ${item.unit}*\n\nPlease confirm today's purchase quotation."
                viewModel.contactPreferredDealerWhatsApp(context, msg)
            }
        )
    }
}

/**
 * Top Status Bar showing Firestore Connection, Last Updated Timestamp, and Quick Refresh
 */
@Composable
private fun FirestoreConnectionStatusBar(
    state: FirestoreRatesState,
    onRefresh: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(
                            when (state) {
                                is FirestoreRatesState.Success -> Color(0xFF10B981)
                                is FirestoreRatesState.Loading -> Color(0xFFF59E0B)
                                is FirestoreRatesState.Error -> Color(0xFFEF4444)
                            }
                        )
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "FIRESTORE CLOUD RATES",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = "LIVE",
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldPrimary,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                            )
                        }
                    }
                    Text(
                        text = when (state) {
                            is FirestoreRatesState.Success -> "Updated: ${state.lastUpdated} • Direct Pakpattan Mandi stream"
                            is FirestoreRatesState.Loading -> "Synchronizing collection /scrap_rates..."
                            is FirestoreRatesState.Error -> "Offline fallback mode"
                        },
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            IconButton(
                onClick = onRefresh,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("btn_refresh_firestore_rates")
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh Firestore Rates",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }
    }
}

/**
 * Summary metrics strip showing component stats
 */
@Composable
private fun FirestoreSummaryMetricsBar(
    totalCount: Int,
    avgPrice: Double,
    topGainer: ScrapRateItem?
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Total Components
        MetricCard(
            title = "MOBILE PARTS",
            value = "$totalCount Items",
            sub = "Tracked daily",
            accentColor = Color(0xFF0284C7),
            modifier = Modifier.weight(1f)
        )

        // Average Scrap Rate
        MetricCard(
            title = "AVG RATE",
            value = "Rs. ${avgPrice.toInt()}",
            sub = "Per piece/lot",
            accentColor = EmeraldPrimary,
            modifier = Modifier.weight(1f)
        )

        // Top Gainer
        MetricCard(
            title = "TOP GAINER",
            value = if (topGainer != null) "+Rs. ${topGainer.changePkr.toInt()}" else "Stable",
            sub = topGainer?.name?.take(10) ?: "Mandi steady",
            accentColor = Color(0xFF8B5CF6),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun MetricCard(
    title: String,
    value: String,
    sub: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = title,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = accentColor,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                fontSize = 13.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = sub,
                fontSize = 9.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Mobile Component Scrap Rate Item Card
 */
@Composable
fun MobileScrapRateCard(
    item: ScrapRateItem,
    onAddToLot: () -> Unit,
    onWhatsAppInquire: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isUp = item.changePkr > 0
    val isDown = item.changePkr < 0

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("firestore_rate_card_${item.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header Row: Category Badge + Hot Demand + Urdu Title
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = item.category.displayName,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    if (item.isHotDemand) {
                        Surface(
                            color = Color(0xFFDC2626).copy(alpha = 0.12f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "🔥 Hot Demand",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFDC2626),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Surface(
                        color = EmeraldPrimary.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = item.purityOrGrade,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = EmeraldPrimary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Text(
                    text = item.urduName,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Main Component Name
            Text(
                text = item.name,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Black,
                    fontSize = 14.5.sp
                ),
                color = MaterialTheme.colorScheme.onSurface
            )

            if (item.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = item.description,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Price Row: Big Price + Daily Mandi Fluctuation + Day Range
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left: Price
                Column {
                    Text(
                        text = "CURRENT MANDI RATE",
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        letterSpacing = 0.5.sp
                    )
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "Rs. ${item.pricePkr.toInt()}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = " / ${item.unit}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 2.dp, start = 2.dp)
                        )
                    }
                }

                // Right: Daily Trend + Range
                Column(horizontalAlignment = Alignment.End) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = when {
                                isUp -> Icons.AutoMirrored.Filled.TrendingUp
                                isDown -> Icons.AutoMirrored.Filled.TrendingDown
                                else -> Icons.AutoMirrored.Filled.TrendingFlat
                            },
                            contentDescription = null,
                            tint = when {
                                isUp -> RateUpGreen
                                isDown -> RateDownRed
                                else -> Color(0xFF64748B)
                            },
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = when {
                                isUp -> "+Rs. ${item.changePkr.toInt()}"
                                isDown -> "-Rs. ${Math.abs(item.changePkr).toInt()}"
                                else -> "Stable"
                            },
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Black,
                            color = when {
                                isUp -> RateUpGreen
                                isDown -> RateDownRed
                                else -> Color(0xFF64748B)
                            }
                        )
                    }
                    Text(
                        text = "Range: ${item.lowRangePkr.toInt()} - ${item.highRangePkr.toInt()}",
                        fontSize = 9.sp,
                        color = Color(0xFF64748B),
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Action Buttons: Add to Lot & WhatsApp Mandi Deal
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onAddToLot,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.AddShoppingCart,
                        contentDescription = "Add to Lot",
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add to Lot", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = onWhatsAppInquire,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldPrimary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.weight(1.2f)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Chat,
                        contentDescription = "WhatsApp Quote",
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("WhatsApp Deal", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
