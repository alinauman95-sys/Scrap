package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingFlat
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import com.example.data.model.ChartTimeframe
import com.example.data.model.PriceTrendPoint
import com.example.data.model.ScrapCategory
import com.example.data.model.ScrapTrendSeries
import com.example.data.repository.PriceTrendRepository
import com.example.data.repository.ScrapRepository
import com.example.ui.components.MarketSignalAdvisorCard
import com.example.ui.components.RechartsPriceChart
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.FastMotion
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.RateDownRed
import com.example.ui.theme.RateUpGreen
import com.example.ui.viewmodel.ScrapViewModel
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

@Composable
fun TrendsScreen(
    viewModel: ScrapViewModel,
    modifier: Modifier = Modifier,
    initialCategory: ScrapCategory = ScrapCategory.MOBILES
) {
    val context = LocalContext.current
    val allRates by viewModel.allRates.collectAsState()
    val marketSignal by viewModel.marketSignal.collectAsState()
    val isRefreshingSignal by viewModel.isRefreshingMarketSignal.collectAsState()
    val isUrdu by viewModel.isUrdu.collectAsState()
    val isAdminMode by viewModel.isAdminMode.collectAsState()
    val dealerOwner1 by viewModel.dealerOwner1.collectAsState()
    val dealerPhone1 by viewModel.dealerPhone1.collectAsState()
    val dealerWhatsapp1 by viewModel.dealerWhatsapp1.collectAsState()
    val dealerOwner2 by viewModel.dealerOwner2.collectAsState()
    val dealerWhatsapp2 by viewModel.dealerWhatsapp2.collectAsState()
    val dealerOwner3 by viewModel.dealerOwner3.collectAsState()
    val dealerWhatsapp3 by viewModel.dealerWhatsapp3.collectAsState()
    var selectedCategory by remember { mutableStateOf(initialCategory) }
    var selectedTimeframe by remember { mutableStateOf(ChartTimeframe.THIRTY_DAYS) }

    androidx.compose.runtime.LaunchedEffect(initialCategory) {
        selectedCategory = initialCategory
    }

    androidx.compose.runtime.LaunchedEffect(Unit) {
        viewModel.refreshLiveMacroSignals(context, forceNetwork = false)
    }

    val benchmarkItems = remember(selectedCategory, allRates) {
        PriceTrendRepository.getBenchmarkDropdownOptions(selectedCategory)
    }

    var selectedItemId by remember(selectedCategory) {
        mutableStateOf(
            if (selectedCategory == ScrapCategory.ALL) PriceTrendRepository.COMPOSITE_INDEX_ID
            else benchmarkItems.firstOrNull()?.id
        )
    }

    val rawSeries = remember(selectedCategory, selectedItemId, allRates) {
        PriceTrendRepository.getTrendSeriesForCategory(selectedCategory, selectedItemId)
    }

    val displayedSeries = remember(rawSeries, selectedTimeframe) {
        PriceTrendRepository.filterSeriesByTimeframe(rawSeries, selectedTimeframe)
    }

    var showBenchmarkDropdown by remember { mutableStateOf(false) }
    var showHistoricalTable by remember { mutableStateOf(false) }

    val categoryColor = MaterialTheme.colorScheme.primary
    val trendLineColor = when {
        displayedSeries.netChangePkr > 0.0 -> RateUpGreen
        displayedSeries.netChangePkr < 0.0 -> RateDownRed
        else -> categoryColor
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .testTag("trends_screen_scroll"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Category Filter Chips + Quick Share
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ScrapCategory.values().forEach { cat ->
                        val isSelected = selectedCategory == cat
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                selectedCategory = cat
                            },
                            label = {
                                Text("${cat.iconEmoji} ${cat.displayName}", fontSize = 11.sp)
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = categoryColor.copy(alpha = 0.15f),
                                selectedLabelColor = categoryColor
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = {
                        val report = PriceTrendRepository.formatWhatsAppReport(displayedSeries, selectedTimeframe)
                        shareReportViaWhatsApp(context, report, dealerWhatsapp1)
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("share_trend_report_btn")
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share trend report",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // 3. Benchmark Item Selector & Timeframe Filter Pills (clean 2-row layout — no clipping on narrow phones)
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Full-width Benchmark Item dropdown
                Box(modifier = Modifier.fillMaxWidth()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { showBenchmarkDropdown = true }
                            .border(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.30f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .testTag("benchmark_item_selector")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = displayedSeries.itemName,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (isUrdu) {
                                    Text(
                                        text = displayedSeries.itemUrduName,
                                        fontSize = 10.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("▾", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = categoryColor)
                        }
                    }

                    DropdownMenu(
                        expanded = showBenchmarkDropdown,
                        onDismissRequest = { showBenchmarkDropdown = false }
                    ) {
                        benchmarkItems.forEach { item ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(item.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text(item.urduName, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                },
                                onClick = {
                                    selectedItemId = item.id
                                    showBenchmarkDropdown = false
                                },
                                trailingIcon = {
                                    if (selectedItemId == item.id) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = categoryColor,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            )
                        }
                    }
                }

                // Segmented Timeframe Selector (7D | 15D | 30D (Full))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ChartTimeframe.values().forEach { tf ->
                        val isSelected = selectedTimeframe == tf
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 40.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) categoryColor else Color.Transparent)
                                .clickable { selectedTimeframe = tf }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                .testTag("timeframe_${tf.days}d")
                        ) {
                            Text(
                                text = tf.label,
                                fontSize = 11.5.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // 3b. Early Rate Direction Advisor (Gold + USD/PKR + Mandi Breadth + Admin Signal)
        item {
            MarketSignalAdvisorCard(
                signal = marketSignal,
                isRefreshing = isRefreshingSignal,
                isUrdu = isUrdu,
                isAdmin = isAdminMode,
                onRefreshClick = {
                    viewModel.refreshLiveMacroSignals(context, forceNetwork = true)
                },
                onPublishAdminSignal = { outlook, reason ->
                    viewModel.publishAdminMarketSignal(context, outlook, reason)
                }
            )
        }

        // 4. Key Performance Metric Stat Cards (Latest, 30D High, 30D Low, 30D Change)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Card 1: Latest Rate & Net Change
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp)),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "LATEST RATE",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Rs.${"%,.0f".format(displayedSeries.currentPricePkr)}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        // Gain/Loss Badge
                        val isGain = displayedSeries.netChangePkr > 0.0
                        val isLoss = displayedSeries.netChangePkr < 0.0
                        val badgeColor = when {
                            isGain -> RateUpGreen
                            isLoss -> RateDownRed
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                        val pctSign = if (displayedSeries.netChangePercent > 0.0) "+" else ""
                        Surface(
                            color = badgeColor.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(6.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                badgeColor.copy(alpha = 0.45f)
                            )
                        ) {
                            Text(
                                text = "$pctSign${displayedSeries.netChangePercent}% (${PriceTrendRepository.formatSignedPkr(displayedSeries.netChangePkr)})",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = badgeColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                // Card 2: Period High & Low
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp)),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "${selectedTimeframe.label} RANGE",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("▲", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "High: Rs.${"%,.0f".format(displayedSeries.high30d)}",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("▼", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "Low: Rs.${"%,.0f".format(displayedSeries.low30d)}",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Avg: Rs.${"%,.0f".format(displayedSeries.average30d)}",
                            fontSize = 10.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // 5. The Main Interactive Recharts-Style Chart
        item {
            RechartsPriceChart(
                points = displayedSeries.points,
                unit = displayedSeries.unit,
                lineColor = trendLineColor
            )
        }

        // 6. Toggleable 30-Day Day-by-Day Historical Price Table
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clickable { showHistoricalTable = !showHistoricalTable },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = null,
                                tint = categoryColor,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Day-by-Day Price Log (${displayedSeries.points.size} Days)",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Text(
                            text = if (showHistoricalTable) "Hide ▲" else "View All ▼",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = categoryColor
                        )
                    }

                    AnimatedVisibility(
                        visible = showHistoricalTable,
                        enter = FastMotion.fastFadeScaleIn(),
                        exit = FastMotion.fastFadeScaleOut()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            // Table Header
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        color = MaterialTheme.colorScheme.surface,
                                        shape = RoundedCornerShape(6.dp)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("DATE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("RATE (PKR)", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("DAILY CHANGE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }

                            // Day rows (reversed so newest is on top)
                            displayedSeries.points.asReversed().forEach { pt ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = pt.dateStr,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        if (pt.note.isNotEmpty()) {
                                            Text(
                                                text = pt.note,
                                                fontSize = 9.5.sp,
                                                color = categoryColor
                                            )
                                        }
                                    }

                                    Text(
                                        text = "Rs. ${"%,.0f".format(pt.pricePkr)}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Black,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )

                                    val roundedDelta = pt.changeFromPrevPkr.roundToInt()
                                    val deltaText = when {
                                        roundedDelta > 0 -> "+${"%,d".format(roundedDelta)}"
                                        roundedDelta < 0 -> "-${"%,d".format(-roundedDelta)}"
                                        else -> "0"
                                    }
                                    val clr = when {
                                        roundedDelta > 0 -> RateUpGreen
                                        roundedDelta < 0 -> RateDownRed
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                    Surface(
                                        color = clr.copy(alpha = 0.12f),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = deltaText,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = clr,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 7. Live Trading Hotline with Ali Malik & Ali Shan
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                ) {
                    Text(
                        text = "LIVE MARKET SCRAP TRADING HOTLINE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = categoryColor,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = "Lock in your lot rates before daily mandi fluctuation:",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Call Partner 1
                        OutlinedButton(
                            onClick = {
                                val safePhone = com.example.util.InputSanitizer.sanitizeDialPhone(dealerPhone1)
                                if (safePhone.isNotBlank()) {
                                    try {
                                        val intent = Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", safePhone, null))
                                        context.startActivity(intent)
                                    } catch (_: Exception) {
                                        Toast.makeText(context, "Phone: $safePhone", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(dealerOwner1, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }

                        // WhatsApp Partner 2
                        Button(
                            onClick = {
                                val msg = "Assalam-o-Alaikum $dealerOwner2 Bhai, I am checking the ${selectedTimeframe.days}-day price trend for ${displayedSeries.itemName} (Rs. ${"%,.0f".format(displayedSeries.currentPricePkr)}). I have scrap lot available for sale."
                                openWhatsApp(context, dealerWhatsapp2, msg)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(dealerOwner2, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }

                        // WhatsApp Partner 3
                        Button(
                            onClick = {
                                val msg = "Assalam-o-Alaikum $dealerOwner3 Bhai, I am checking the ${selectedTimeframe.days}-day price trend for ${displayedSeries.itemName} (Rs. ${"%,.0f".format(displayedSeries.currentPricePkr)}). I have scrap lot available for sale."
                                openWhatsApp(context, dealerWhatsapp3, msg)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF0284C7),
                                contentColor = Color.White
                            )
                        ) {
                            Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(dealerOwner3, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

private fun shareReportViaWhatsApp(context: Context, report: String, phone: String) {
    try {
        val fallbackWa = ScrapRepository.dealerWhatsapp1.value.ifBlank { ScrapRepository.DEALER_WHATSAPP_1 }
        val safePhone = com.example.util.InputSanitizer.normalizeWhatsAppNumber(phone, fallbackWa)
        val encodedMsg = URLEncoder.encode(report, StandardCharsets.UTF_8.toString())
        val uri = Uri.parse("https://api.whatsapp.com/send?phone=$safePhone&text=$encodedMsg")
        val intent = Intent(Intent.ACTION_VIEW, uri)
        context.startActivity(intent)
    } catch (e: Exception) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, report)
        }
        runCatching {
            context.startActivity(Intent.createChooser(shareIntent, "Share Price Trend Report"))
        }.onFailure {
            Toast.makeText(context, "Unable to open share sheet", Toast.LENGTH_SHORT).show()
        }
    }
}

private fun openWhatsApp(context: Context, phone: String, message: String) {
    try {
        val safePhone = com.example.util.InputSanitizer.normalizeWhatsAppNumber(phone, ScrapRepository.DEALER_WHATSAPP_1)
        val encoded = URLEncoder.encode(message, StandardCharsets.UTF_8.toString())
        val uri = Uri.parse("https://api.whatsapp.com/send?phone=$safePhone&text=$encoded")
        val intent = Intent(Intent.ACTION_VIEW, uri)
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "WhatsApp not installed", Toast.LENGTH_SHORT).show()
    }
}
