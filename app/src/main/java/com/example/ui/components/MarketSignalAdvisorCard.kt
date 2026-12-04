package com.example.ui.components

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingFlat
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MarketForecastSignal
import com.example.data.model.MarketOutlookLevel
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.FastMotion
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.RateDownRed
import com.example.ui.theme.RateUpGreen
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MarketSignalAdvisorCard(
    signal: MarketForecastSignal,
    isRefreshing: Boolean,
    isUrdu: Boolean,
    isAdmin: Boolean = false,
    onRefreshClick: () -> Unit,
    onPublishAdminSignal: ((MarketOutlookLevel, String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showReasons by remember { mutableStateOf(true) }
    var showAdminPublisher by remember { mutableStateOf(false) }
    var chosenOutlook by remember(signal.outlook) { mutableStateOf(signal.outlook) }
    var adminCustomNote by remember { mutableStateOf("") }

    val targetAccent = when (signal.outlook) {
        MarketOutlookLevel.STRONG_UP, MarketOutlookLevel.SLIGHT_UP -> RateUpGreen
        MarketOutlookLevel.STRONG_DOWN, MarketOutlookLevel.SLIGHT_DOWN -> RateDownRed
        MarketOutlookLevel.STABLE -> GoldAccent
    }
    val accentColor by animateColorAsState(
        targetValue = targetAccent,
        animationSpec = FastMotion.easeOutEnter(150),
        label = "signal_accent"
    )

    val outlookIcon = when (signal.outlook) {
        MarketOutlookLevel.STRONG_UP, MarketOutlookLevel.SLIGHT_UP -> Icons.AutoMirrored.Filled.TrendingUp
        MarketOutlookLevel.STRONG_DOWN, MarketOutlookLevel.SLIGHT_DOWN -> Icons.Default.TrendingDown
        MarketOutlookLevel.STABLE -> Icons.Default.TrendingFlat
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.55f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("market_signal_advisor_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            accentColor.copy(alpha = 0.11f),
                            MaterialTheme.colorScheme.surface
                        )
                    )
                )
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header Row: Outlook Badge + Refresh Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(accentColor.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = outlookIcon,
                            contentDescription = signal.outlook.labelEn,
                            tint = accentColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (isUrdu) "مارکیٹ پیشگی اشارہ" else "EARLY RATE SIGNAL",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                color = accentColor,
                                letterSpacing = 0.6.sp
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = accentColor
                            ) {
                                Text(
                                    text = signal.outlook.shortBadge,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = if (isUrdu) signal.outlook.labelUr else "${signal.outlook.labelEn} • ${signal.outlook.labelUr}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                IconButton(
                    onClick = onRefreshClick,
                    enabled = !isRefreshing,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("refresh_market_signal_btn")
                ) {
                    if (isRefreshing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = accentColor
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh Live Gold & USD Signals",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // 3 Leading Macro + Mandi Tiles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val macro = signal.macroQuote
                SignalMiniTile(
                    title = if (isUrdu) "سونا (Gold)" else "GOLD (XAU)",
                    value = if (macro.goldOzUsd != null) {
                        "$${"%,.0f".format(macro.goldOzUsd)}/oz"
                    } else {
                        "Rs.${"%,.0f".format(macro.estimatedGoldTolaPkr / 1000.0)}k/T"
                    },
                    sub = if (macro.goldOzUsd != null) {
                        "Tola ~${"%,.0f".format(macro.estimatedGoldTolaPkr / 1000.0)}k"
                    } else {
                        if (isUrdu) "مقامی تولہ" else "Local Tola"
                    },
                    accent = GoldAccent,
                    modifier = Modifier.weight(1f)
                )

                SignalMiniTile(
                    title = if (isUrdu) "ڈالر (USD)" else "USD -> PKR",
                    value = if (macro.usdPkrRate != null) {
                        "Rs. ${"%.1f".format(macro.usdPkrRate)}"
                    } else {
                        "—"
                    },
                    sub = when {
                        macro.usdPkrRate == null -> if (isUrdu) "ریفریش کریں" else "Tap Refresh"
                        macro.usdDeltaPkr > 0.05 -> "+${"%.2f".format(macro.usdDeltaPkr)} ▲"
                        macro.usdDeltaPkr < -0.05 -> "${"%.2f".format(macro.usdDeltaPkr)} ▼"
                        else -> if (isUrdu) "مستحکم" else "Steady"
                    },
                    accent = if (macro.usdDeltaPkr > 0.05) RateUpGreen else if (macro.usdDeltaPkr < -0.05) RateDownRed else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )

                SignalMiniTile(
                    title = if (isUrdu) "بورڈز رفتار" else "MANDI BREADTH",
                    value = "${signal.upItemsCount}▲ / ${signal.downItemsCount}▼",
                    sub = "${if (signal.mobileBoardsAvgChangePct >= 0) "+" else ""}${"%.1f".format(signal.mobileBoardsAvgChangePct)}%",
                    accent = if (signal.upItemsCount > signal.downItemsCount) RateUpGreen else if (signal.downItemsCount > signal.upItemsCount) RateDownRed else EmeraldPrimary,
                    modifier = Modifier.weight(1f)
                )
            }

            // Expand/Collapse Why & Advice
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { showReasons = !showReasons }
                    .padding(vertical = 4.dp, horizontal = 4.dp)
                    .testTag("toggle_signal_details_btn"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (isUrdu) "وجہ اور مشورہ (کیوں اوپر یا نیچے؟)" else "Why Rates Move Next (Signals & Advice)",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Icon(
                    imageVector = if (showReasons) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = "Toggle signal reasons",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }

            AnimatedVisibility(
                visible = showReasons,
                enter = FastMotion.fastFadeScaleIn(),
                exit = FastMotion.fastFadeScaleOut()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .padding(10.dp)
                ) {
                    Text(
                        text = "• ${if (isUrdu) signal.goldSignalTextUr else signal.goldSignalTextEn}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "• ${if (isUrdu) signal.usdSignalTextUr else signal.usdSignalTextEn}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "• ${if (isUrdu) signal.boardSignalTextUr else signal.boardSignalTextEn}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(2.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = accentColor.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = if (isUrdu) signal.actionHintUr else "${signal.actionHintEn}\n${signal.actionHintUr}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 16.sp,
                            modifier = Modifier.padding(8.dp)
                        )
                    }

                    val updatedStr = if (signal.macroQuote.fetchedAtMillis > 0L) {
                        val fmt = SimpleDateFormat("dd MMM hh:mm a", Locale.US)
                        val prefix = if (signal.macroQuote.isLiveOnline) "Live FX/Gold" else "Cached FX/Gold"
                        "$prefix: ${fmt.format(Date(signal.macroQuote.fetchedAtMillis))}"
                    } else {
                        if (isUrdu) "آن لائن ہو کر اوپر ریفریش دبائیں (مفت لائیو سونا و ڈالر)" else "Tap Refresh online for live Gold & USD feed (100% Free)"
                    }
                    Text(
                        text = "$updatedStr • Guidance only — confirm bulk rates on call.",
                        fontSize = 9.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Optional Admin Broadcast Signal Publisher
            if (isAdmin && onPublishAdminSignal != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = EmeraldPrimary.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showAdminPublisher = !showAdminPublisher },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.Campaign, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
                                Text(
                                    text = if (isUrdu) "کسٹمرز کو مارکیٹ سگنل بھیجیں (Admin)" else "Broadcast Market Signal to Customers",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldPrimary
                                )
                            }
                            Icon(
                                imageVector = if (showAdminPublisher) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = "Toggle Admin Publisher",
                                tint = EmeraldPrimary
                            )
                        }

                        AnimatedVisibility(
                            visible = showAdminPublisher,
                            enter = FastMotion.fastFadeScaleIn(),
                            exit = FastMotion.fastFadeScaleOut()
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf(
                                        MarketOutlookLevel.STRONG_UP,
                                        MarketOutlookLevel.STABLE,
                                        MarketOutlookLevel.STRONG_DOWN
                                    ).forEach { level ->
                                        val selected = chosenOutlook == level
                                        FilterChip(
                                            selected = selected,
                                            onClick = { chosenOutlook = level },
                                            label = { Text(level.shortBadge, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = EmeraldPrimary,
                                                selectedLabelColor = Color.White
                                            ),
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }

                                OutlinedTextField(
                                    value = adminCustomNote,
                                    onValueChange = { adminCustomNote = it },
                                    label = {
                                        Text(
                                            if (isUrdu) "وجہ لکھیں (مثلاً: سونا و چین کی خریداری تیز)" else "Reason (e.g. Gold up / China buying active)",
                                            fontSize = 11.sp
                                        )
                                    },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Button(
                                    onClick = {
                                        onPublishAdminSignal(chosenOutlook, adminCustomNote)
                                        Toast.makeText(
                                            context,
                                            if (isUrdu) "مارکیٹ سگنل تمام کسٹمرز کو شائع ہو گیا!" else "Market signal published live to all customers!",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = EmeraldPrimary,
                                        contentColor = Color.White
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("admin_publish_signal_btn")
                                ) {
                                    Icon(Icons.Default.Campaign, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isUrdu) "تمام کسٹمرز کو سگنل بھیجیں" else "Publish Live Market Signal",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SignalMiniTile(
    title: String,
    value: String,
    sub: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.30f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = sub,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
